#!/usr/bin/env node
/**
 * Patches the admin PIN inside a signed APK's classes.dex and repacks the APK.
 *
 *   bun scripts/patch-admin-pin.mjs <input.apk> --to 141279 [--from 246810] [--out out/patched.apk]
 *
 * The DEX string is replaced in place (the new PIN must be the same length),
 * then the DEX SHA-1 signature and adler32 checksum are recomputed. The APK is
 * rebuilt with every other entry copied verbatim (same compressed bytes, CRC,
 * name, time, attributes) and all stored entries 4-byte aligned, native
 * libraries 4096-byte aligned. The result is parsed back and checked in memory
 * before anything is written, so a failed check leaves no file behind.
 *
 * The output is NOT signed. Signing with the release key is the only thing
 * left, and it must be the same key the current APK was signed with:
 *
 *   apksigner sign --ks release.jks --ks-key-alias handwriting \
 *     --ks-pass file:keystore.pass --out <final>.apk <patched>.apk
 *
 * Until then the file cannot be installed.
 */

import { createHash } from 'node:crypto';
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname } from 'node:path';
import { deflateRawSync, inflateRawSync } from 'node:zlib';

const USAGE = 'Usage: bun scripts/patch-admin-pin.mjs <input.apk> --to 141279 [--from 246810] [--out out/patched.apk]';

function fail(message) {
  console.error(`error: ${message}`);
  process.exit(1);
}

// ---- arguments ------------------------------------------------------------

let input = null;
const opts = { from: '246810', to: null, out: null };

for (let i = 0; i < process.argv.length - 2; i++) {
  const arg = process.argv[i + 2];
  if (arg === '--from') opts.from = process.argv[i++ + 3] ?? null;
  else if (arg === '--to') opts.to = process.argv[i++ + 3] ?? null;
  else if (arg === '--out') opts.out = process.argv[i++ + 3] ?? null;
  else if (arg === '--help' || arg === '-h') {
    console.log(USAGE);
    process.exit(0);
  } else if (arg.startsWith('-')) fail(`unknown option ${arg}`);
  else if (input) fail(`unexpected argument ${arg}`);
  else input = arg;
}

if (!input) fail(USAGE);
if (!opts.to) fail(`--to is required, e.g. --to 141279\n${USAGE}`);
if (!/^\d{4,12}$/.test(opts.from) || !/^\d{4,12}$/.test(opts.to)) fail('both PINs must be plain digits');
if (opts.from.length !== opts.to.length) {
  fail(`the new PIN must be the same length as the old one (${opts.from.length} digits) — the dex string cannot move`);
}
if (!opts.out) opts.out = `${input.replace(/\.apk$/i, '')}-pin${opts.to}-unsigned.apk`;

// ---- checksums ------------------------------------------------------------

const CRC_TABLE = (() => {
  const table = new Uint32Array(256);
  for (let i = 0; i < 256; i++) {
    let c = i;
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    table[i] = c >>> 0;
  }
  return table;
})();

function crc32(bytes) {
  let c = 0xffffffff;
  for (const byte of bytes) c = CRC_TABLE[(c ^ byte) & 0xff] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
}

function adler32(bytes) {
  let a = 1;
  let b = 0;
  for (const byte of bytes) {
    a = (a + byte) % 65521;
    b = (b + a) % 65521;
  }
  return ((b << 16) | a) >>> 0;
}

function sha256(bytes) {
  return createHash('sha256').update(bytes).digest('hex');
}

// ---- ZIP ------------------------------------------------------------------

// Extra fields other than zipalign's alignment field (0xd935) are kept as-is.
function stripPadding(extra) {
  const kept = [];
  let p = 0;
  while (p + 4 <= extra.length) {
    const id = extra.readUInt16LE(p);
    const size = extra.readUInt16LE(p + 2);
    if (p + 4 + size > extra.length) fail('corrupt ZIP extra field');
    if (id !== 0xd935) kept.push(extra.subarray(p, p + 4 + size));
    p += 4 + size;
  }
  if (p !== extra.length) fail('trailing bytes in a ZIP extra field');
  return Buffer.concat(kept);
}

function parseZip(buf) {
  if (buf.length < 22) fail('file is too small to be a ZIP');
  let eocd = -1;
  for (let i = buf.length - 22; i >= Math.max(0, buf.length - 22 - 0xffff); i--) {
    if (buf.readUInt32LE(i) === 0x06054b50) {
      eocd = i;
      break;
    }
  }
  if (eocd < 0) fail('not a ZIP file (no end-of-central-directory record)');

  const count = buf.readUInt16LE(eocd + 10);
  const directorySize = buf.readUInt32LE(eocd + 12);
  const directoryOffset = buf.readUInt32LE(eocd + 16);
  const commentLength = buf.readUInt16LE(eocd + 20);
  if (count === 0xffff || directorySize === 0xffffffff || directoryOffset === 0xffffffff) fail('ZIP64 APKs are not supported');
  if (eocd + 22 + commentLength > buf.length) fail('ZIP comment runs past the end of the file');
  if (directoryOffset + directorySize > buf.length) fail('central directory is outside the file');

  const entries = [];
  let p = directoryOffset;

  for (let n = 0; n < count; n++) {
    if (p + 46 > buf.length || buf.readUInt32LE(p) !== 0x02014b50) fail('corrupt central directory');

    const flags = buf.readUInt16LE(p + 8);
    if (flags & 0x0001) fail('encrypted entries are not supported');

    const nameLength = buf.readUInt16LE(p + 28);
    const extraLength = buf.readUInt16LE(p + 30);
    const commentLen = buf.readUInt16LE(p + 32);
    const localOffset = buf.readUInt32LE(p + 42);
    const name = buf.toString('utf8', p + 46, p + 46 + nameLength);

    const csize = buf.readUInt32LE(p + 20);
    const usize = buf.readUInt32LE(p + 24);
    if (csize === 0xffffffff || usize === 0xffffffff || localOffset === 0xffffffff) {
      fail(`${name}: ZIP64 entries are not supported`);
    }

    if (localOffset + 30 > buf.length || buf.readUInt32LE(localOffset) !== 0x04034b50) {
      fail(`${name}: corrupt local header`);
    }
    const localNameLength = buf.readUInt16LE(localOffset + 26);
    const localExtraLength = buf.readUInt16LE(localOffset + 28);
    const dataOffset = localOffset + 30 + localNameLength + localExtraLength;
    if (dataOffset + csize > buf.length) fail(`${name}: entry data is outside the file`);

    entries.push({
      name,
      method: buf.readUInt16LE(p + 10),
      flags,
      time: buf.readUInt16LE(p + 12),
      date: buf.readUInt16LE(p + 14),
      crc: buf.readUInt32LE(p + 16),
      usize,
      extAttr: buf.readUInt32LE(p + 38),
      versionMadeBy: buf.readUInt16LE(p + 4),
      localExtra: buf.subarray(localOffset + 30 + localNameLength, dataOffset),
      centralExtra: buf.subarray(p + 46 + nameLength, p + 46 + nameLength + extraLength),
      dataOffset,
      raw: buf.subarray(dataOffset, dataOffset + csize),
    });

    p += 46 + nameLength + extraLength + commentLen;
  }

  if (p > directoryOffset + directorySize) fail('central directory entries run past their declared size');

  return { entries, comment: buf.subarray(eocd + 22, eocd + 22 + commentLength) };
}

function entryBytes(entry) {
  if (entry.method === 0) return entry.raw;
  if (entry.method === 8) return inflateRawSync(entry.raw);
  fail(`${entry.name}: unsupported compression method ${entry.method}`);
}

function buildZip(entries, comment) {
  const parts = [];
  const central = [];
  let offset = 0;

  for (const entry of entries) {
    const name = Buffer.from(entry.name, 'utf8');
    const extra = stripPadding(entry.localExtra);
    const align = entry.name.endsWith('.so') ? 4096 : 4;

    // Only stored entries need their data aligned; zipalign pads the extra field.
    let paddingLength = 0;
    if (entry.method === 0) {
      paddingLength = (align - ((offset + 30 + name.length + extra.length) % align)) % align;
      if (paddingLength !== 0 && paddingLength < 6) paddingLength += align;
    }
    const pad = Buffer.alloc(paddingLength);
    if (paddingLength > 0) {
      pad.writeUInt16LE(0xd935, 0);
      pad.writeUInt16LE(paddingLength - 4, 2);
      if (paddingLength >= 6) pad.writeUInt16LE(align, 4);
    }
    const fullExtra = Buffer.concat([extra, pad]);

    const header = Buffer.alloc(30);
    header.writeUInt32LE(0x04034b50, 0);
    header.writeUInt16LE(20, 4);
    header.writeUInt16LE(entry.flags & ~0x0008, 6); // sizes are known, no data descriptor
    header.writeUInt16LE(entry.method, 8);
    header.writeUInt16LE(entry.time, 10);
    header.writeUInt16LE(entry.date, 12);
    header.writeUInt32LE(entry.crc, 14);
    header.writeUInt32LE(entry.raw.length, 18);
    header.writeUInt32LE(entry.usize, 22);
    header.writeUInt16LE(name.length, 26);
    header.writeUInt16LE(fullExtra.length, 28);

    central.push({ entry, name, extra: stripPadding(entry.centralExtra), offset });
    parts.push(header, name, fullExtra, entry.raw);
    offset += 30 + name.length + fullExtra.length + entry.raw.length;
  }

  const directoryStart = offset;
  for (const item of central) {
    const { entry, name, extra, offset: localOffset } = item;
    const header = Buffer.alloc(46);
    header.writeUInt32LE(0x02014b50, 0);
    header.writeUInt16LE(entry.versionMadeBy || 20, 4);
    header.writeUInt16LE(20, 6);
    header.writeUInt16LE(entry.flags & ~0x0008, 8);
    header.writeUInt16LE(entry.method, 10);
    header.writeUInt16LE(entry.time, 12);
    header.writeUInt16LE(entry.date, 14);
    header.writeUInt32LE(entry.crc, 16);
    header.writeUInt32LE(entry.raw.length, 20);
    header.writeUInt32LE(entry.usize, 24);
    header.writeUInt16LE(name.length, 28);
    header.writeUInt16LE(extra.length, 30);
    header.writeUInt16LE(0, 32); // comment
    header.writeUInt16LE(0, 34); // disk
    header.writeUInt16LE(0, 36); // internal attributes
    header.writeUInt32LE(entry.extAttr, 38);
    header.writeUInt32LE(localOffset, 42);

    parts.push(header, name, extra);
    offset += 46 + name.length + extra.length;
  }

  const directorySize = offset - directoryStart;
  const eocd = Buffer.alloc(22 + comment.length);
  eocd.writeUInt32LE(0x06054b50, 0);
  eocd.writeUInt16LE(0, 4);
  eocd.writeUInt16LE(0, 6);
  eocd.writeUInt16LE(central.length, 8);
  eocd.writeUInt16LE(central.length, 10);
  eocd.writeUInt32LE(directorySize, 12);
  eocd.writeUInt32LE(directoryStart, 16);
  eocd.writeUInt16LE(comment.length, 20);
  comment.copy(eocd, 22);

  parts.push(eocd);
  return Buffer.concat(parts);
}

// ---- patch ----------------------------------------------------------------

const apk = readFileSync(input);
const { entries, comment } = parseZip(apk);

const dexEntry = entries.find((entry) => entry.name === 'classes.dex');
if (!dexEntry) fail(`${input} has no classes.dex`);

// Android 11+ refuses to install an APK whose resources.arsc is compressed.
const arsc = entries.find((entry) => entry.name === 'resources.arsc');
if (arsc && arsc.method !== 0) fail('resources.arsc is compressed in the input APK — it must be stored');

const dex = entryBytes(dexEntry);
if (dex.toString('latin1', 0, 4) !== 'dex\n') fail('classes.dex does not start with the dex magic');
if (dex.readUInt32LE(32) !== dex.length) fail('classes.dex header file_size does not match its length');

const from = Buffer.from(opts.from, 'ascii');
const to = Buffer.from(opts.to, 'ascii');
const at = dex.indexOf(from);
if (at < 0) {
  if (dex.indexOf(to) >= 0) fail(`this APK already contains ${opts.to} — nothing to do`);
  fail(`"${opts.from}" is not in classes.dex — nothing to change`);
}
if (dex.indexOf(from, at + 1) >= 0) {
  fail(`"${opts.from}" appears more than once in classes.dex — refusing to guess which is the PIN`);
}

const patched = Buffer.from(dex);
to.copy(patched, at);

// The checksum covers the signature bytes, so the signature is written first.
createHash('sha1').update(patched.subarray(32)).digest().copy(patched, 12);
patched.writeUInt32LE(adler32(patched.subarray(12)), 8);

dexEntry.raw = deflateRawSync(patched, { level: 9 });
dexEntry.usize = patched.length;
dexEntry.crc = crc32(patched);

const output = buildZip(entries, comment);

// ---- verify in memory before writing anything -----------------------------

const rebuilt = parseZip(output);
if (rebuilt.entries.length !== entries.length) fail('entry count changed');

const originalByName = new Map(entries.map((entry) => [entry.name, entry]));
let unchanged = 0;

for (const entry of rebuilt.entries) {
  const original = originalByName.get(entry.name);
  if (!original) fail(`unexpected entry ${entry.name} in the rebuilt APK`);

  if (entry.method !== original.method) fail(`${entry.name}: compression method changed`);
  if (entry.crc !== original.crc || entry.usize !== original.usize) fail(`${entry.name}: metadata changed`);
  if (entry.name === 'classes.dex') continue;

  if (!entry.raw.equals(original.raw)) fail(`${entry.name}: data changed`);
  unchanged++;

  if (entry.method === 0) {
    const align = entry.name.endsWith('.so') ? 4096 : 4;
    if (entry.dataOffset % align !== 0) fail(`${entry.name}: data is not ${align}-byte aligned`);
  }
}

const dexAfter = entryBytes(rebuilt.entries.find((entry) => entry.name === 'classes.dex'));
if (!dexAfter.equals(patched)) fail('patched classes.dex does not round-trip through the rebuilt ZIP');
if (dexAfter.indexOf(to) < 0) fail('new PIN missing from the rebuilt APK');
if (dexAfter.indexOf(from) >= 0) fail('old PIN still present in the rebuilt APK');
if (!createHash('sha1').update(dexAfter.subarray(32)).digest().equals(dexAfter.subarray(12, 32))) {
  fail('dex signature does not verify in the rebuilt APK');
}
if (dexAfter.readUInt32LE(8) !== adler32(dexAfter.subarray(12))) fail('dex checksum does not verify in the rebuilt APK');

mkdirSync(dirname(opts.out), { recursive: true });
writeFileSync(opts.out, output);

// ---- report ---------------------------------------------------------------

const size = (n) => `${n.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')} bytes`;
console.log(`\n${input} → ${opts.out}`);
console.log(`  ${opts.from} → ${opts.to} at byte ${at} of classes.dex`);
console.log(`  dex signature + checksum valid · ${unchanged} other entries byte-identical and aligned`);
console.log(`  size: ${size(output.length)} (${size(apk.length)} before) · sha256 ${sha256(output)}`);
console.log(`\nNot signed yet. Sign with the release key, then install:\n`);
console.log('  apksigner sign --ks <release.jks> --ks-key-alias handwriting \\');
console.log(`    --ks-pass file:keystore.pass --out handwriting-ocr-signed.apk ${opts.out}`);
console.log('  apksigner verify --print-certs handwriting-ocr-signed.apk');
