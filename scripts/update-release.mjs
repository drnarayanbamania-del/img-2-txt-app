#!/usr/bin/env node
/**
 * Publish a new build on the download page in one command.
 *
 *   node scripts/update-release.mjs <arm64.apk> <universal.apk> --version v0.2.0 [--build 24]
 *
 * Options:
 *   --version vX.Y.Z   release tag (the "v" is optional)
 *   --build N          build number shown in the badge; omitted = badge without one
 *   --html PATH        page to rewrite (default: public/index.html)
 *   --dry-run          print what would change, write nothing
 *   --verify           download the assets the page links to and check their real
 *                      sizes and SHA-256 against the page; also fetch the deployed
 *                      page and qr-download.png and compare them with the repo
 *                      files; edits nothing
 *   --preview          compare the preview deployment instead of production
 *   --url URL          compare a specific deployment (default: production)
 *
 * The two inputs are the signed builds, in that order: the arm64-v8a-only APK
 * first, the universal (armeabi-v7a + arm64-v8a) APK second. Files are published
 * under the canonical names below, so upload them to the GitHub release with
 * those names. Every size, hash, URL and filename on the page is rewritten from
 * the actual files; if the page no longer matches the expected markup the script
 * fails instead of writing a half-updated page.
 *
 * Runs on Node 18+ and on Bun.
 */

import { createHash } from 'node:crypto';
import { readFileSync, statSync, writeFileSync } from 'node:fs';
import { basename, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const PRODUCTION_URL = 'https://bamania-s-writing-to-text-download-55a5w2.freebuff.site/';
const PREVIEW_URL = 'https://bamania-s-writing-to-text-download-55a5w2-preview.freebuff.site/';

const USAGE = `Usage: node scripts/update-release.mjs <arm64.apk> <universal.apk> --version vX.Y.Z [--build N] [--html public/index.html] [--dry-run]
       node scripts/update-release.mjs --verify [--preview] [--html public/index.html] [--url https://…]`;

function fail(message) {
  console.error(`error: ${message}`);
  process.exit(1);
}

function warn(message) {
  console.warn(`warning: ${message}`);
}

// ---- arguments ------------------------------------------------------------

const files = [];
const opts = { version: null, build: null, html: 'public/index.html', url: PRODUCTION_URL, urlGiven: false, preview: false, dryRun: false, verify: false };

for (let i = 0; i < process.argv.length - 2; i++) {
  const arg = process.argv[i + 2];
  if (arg === '--version' || arg === '-v') opts.version = process.argv[i++ + 3] ?? null;
  else if (arg === '--build') opts.build = process.argv[i++ + 3] ?? null;
  else if (arg === '--html') opts.html = process.argv[i++ + 3] ?? null;
  else if (arg === '--url') {
    opts.url = process.argv[i++ + 3] ?? null;
    opts.urlGiven = true;
  } else if (arg === '--preview') opts.preview = true;
  else if (arg === '--dry-run') opts.dryRun = true;
  else if (arg === '--verify') opts.verify = true;
  else if (arg === '--help' || arg === '-h') {
    console.log(USAGE);
    process.exit(0);
  } else if (arg.startsWith('-')) fail(`unknown option ${arg}`);
  else files.push(arg);
}

if (opts.preview && opts.urlGiven) fail('use either --preview or --url, not both');
if (opts.preview) opts.url = PREVIEW_URL;

if (opts.verify) {
  if (files.length) fail(`--verify takes no APK paths\n${USAGE}`);
  if (opts.version) warn('--version is ignored in --verify mode; the page decides which release to check');
  process.exit((await verifyPage()) > 0 ? 1 : 0);
}

if (files.length !== 2) fail(`need exactly two APK paths (arm64 first, universal second)\n${USAGE}`);
if (opts.preview) warn('--preview only affects --verify; update mode ignores it');
if (opts.urlGiven) warn('--url only affects --verify; update mode ignores it');

if (!opts.version) fail(`--version is required, e.g. --version v0.2.0\n${USAGE}`);
if (!/^v?\d+(\.\d+){1,3}$/.test(opts.version)) fail(`--version must look like v0.2.0, got "${opts.version}"`);
if (opts.build !== null && !/^\d+$/.test(opts.build)) fail(`--build must be a whole number, got "${opts.build}"`);

const version = opts.version.replace(/^v/, '');
const tag = `v${version}`;
const build = opts.build;

// ---- read the builds ------------------------------------------------------

function inspect(path, variant) {
  let stat;
  try {
    stat = statSync(path);
  } catch {
    return fail(`cannot read ${path}`);
  }
  if (!stat.isFile()) fail(`${path} is not a file`);

  const bytes = readFileSync(path);
  if (bytes.length < 4 || bytes[0] !== 0x50 || bytes[1] !== 0x4b) {
    fail(`${path} does not look like an APK (no ZIP header)`);
  }

  const text = bytes.toString('latin1');
  return {
    path,
    size: bytes.length,
    sha256: createHash('sha256').update(bytes).digest('hex'),
    name: `handwriting-ocr-${version}-mlkit-${variant}.apk`,
    hasArm64: text.includes('lib/arm64-v8a/'),
    hasArmV7: text.includes('lib/armeabi-v7a/'),
    hasX86: text.includes('lib/x86/'),
  };
}

const arm64 = inspect(files[0], 'arm64-v8a');
const universal = inspect(files[1], 'universal');

if (!arm64.hasArm64) fail(`${arm64.path} has no lib/arm64-v8a/ — is it really the arm64 build?`);
if (arm64.hasArmV7) fail(`${arm64.path} also ships lib/armeabi-v7a/ — arguments are probably swapped (arm64 first, universal second)`);
if (!universal.hasArmV7) warn(`${universal.path} has no lib/armeabi-v7a/ — the "universal" download will not run on 32-bit phones`);
if (!universal.hasArm64) warn(`${universal.path} has no lib/arm64-v8a/`);

for (const [file, target] of [[arm64, arm64.name], [universal, universal.name]]) {
  if (basename(file.path) !== target) {
    console.log(`note: ${basename(file.path)} is published on the page as ${target}`);
  }
}

// ---- rewrite the page -----------------------------------------------------

let html;
try {
  html = readFileSync(opts.html, 'utf8');
} catch {
  fail(`cannot read ${opts.html}`);
}

const changes = [];

function replaceAll(label, from, to, expected) {
  if (!from) fail(`missing ${label} pattern`);
  const parts = html.split(from);
  const count = parts.length - 1;
  if (count < 1) fail(`could not find ${label} ("${from}") in ${opts.html}`);
  if (expected !== undefined && count !== expected) {
    fail(`expected ${expected} × ${label} in ${opts.html}, found ${count} — page markup changed`);
  }
  html = parts.join(to);
  changes.push(`${label}: ${count}×`);
}

function replaceMatches(label, regex, expected, build) {
  const found = html.match(regex) ?? [];
  if (found.length !== expected) {
    fail(`expected ${expected} × ${label} in ${opts.html}, found ${found.length} — page markup changed`);
  }
  let index = 0;
  html = html.replace(regex, (...args) => build(args, index++));
  changes.push(`${label}: ${found.length}×`);
}

const oldArmName = (html.match(/handwriting-ocr-[0-9][\w.\-]*-mlkit-arm64-v8a\.apk/) ?? [])[0];
const oldUniversalName = (html.match(/handwriting-ocr-[0-9][\w.\-]*-mlkit-universal\.apk/) ?? [])[0];
const oldVersion = (html.match(/releases\/tag\/v(\d+(?:\.\d+)+)/) ?? [])[1];
if (!oldArmName || !oldUniversalName) fail(`could not find the current APK filenames in ${opts.html}`);

// Release tag first: the version also appears inside the old filenames.
if (oldVersion && oldVersion !== version) {
  replaceAll('release download URL', `releases/download/v${oldVersion}/`, `releases/download/${tag}/`, 2);
  replaceAll('release tag link', `releases/tag/v${oldVersion}`, `releases/tag/${tag}`, 1);
  replaceAll('release link label', `GitHub Release v${oldVersion}`, `GitHub Release ${tag}`, 1);
}

replaceAll('arm64 filename', oldArmName, arm64.name);
replaceAll('universal filename', oldUniversalName, universal.name);

replaceMatches(
  'version badge',
  /<span class="badge">[^<]*<\/span>/g,
  1,
  () => `<span class="badge">signed release build · ${tag}${build ? ` (build ${build})` : ''}</span>`,
);

function fmtBytes(n) {
  return n.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
}
replaceMatches('size line', /\d{1,3}(?:,\d{3})* bytes \([\d.]+ MB\)/g, 2, ([whole], index) => {
  const apk = index === 0 ? arm64 : universal;
  return `${fmtBytes(apk.size)} bytes (${(apk.size / 1048576).toFixed(1)} MB)`;
});

replaceMatches(
  'SHA-256 line',
  /<span class="hash">sha256 [0-9a-f]{64}<\/span>((?:[\s\S]{0,400}?)data-copy=")[0-9a-f]{64}(")/g,
  2,
  ([, before, after], index) => {
    const apk = index === 0 ? arm64 : universal;
    return `<span class="hash">sha256 ${apk.sha256}</span>${before}${apk.sha256}${after}`;
  },
);

if (!opts.dryRun) writeFileSync(opts.html, html);

// ---- report ---------------------------------------------------------------

const rows = [
  ['arm64-v8a', arm64],
  ['universal', universal],
];
const labelWidth = Math.max(...rows.map(([, apk]) => apk.name.length));

console.log(`\n${tag}${build ? ` (build ${build})` : ''}\n`);
for (const [variant, apk] of rows) {
  console.log(`${apk.name.padEnd(labelWidth)}  ${fmtBytes(apk.size).padStart(11)} bytes  ${(apk.size / 1048576).toFixed(1).padStart(6)} MB`);
  console.log(`${''.padEnd(labelWidth)}  sha256 ${apk.sha256}`);
  console.log();
}

console.log(`${opts.html}${opts.dryRun ? ' (dry run — not written)' : ' updated'}`);
for (const change of changes) console.log(`  ${change}`);

console.log(`\nUpload both files to the GitHub release ${tag} with exactly these names:`);
console.log(`  ${arm64.name}`);
console.log(`  ${universal.name}`);

// ---- verify mode ----------------------------------------------------------

/**
 * Reads the two download options off the page, downloads what they link to and
 * compares the real byte count and SHA-256 with what the page claims. Never
 * writes. Returns the number of problems found.
 */
async function verifyPage() {
  let source;
  try {
    source = readFileSync(opts.html);
  } catch {
    fail(`cannot read ${opts.html}`);
  }
  const html = source.toString('utf8');

  const badge = (html.match(/<span class="badge">([^<]*)<\/span>/) ?? [])[1];
  const pageVersion = (badge?.match(/v(\d+(?:\.\d+)+)/) ?? [])[1];
  if (!pageVersion) fail(`could not read the version badge in ${opts.html}`);

  const blocks = html.split('<div class="opt">');
  if (blocks.length !== 3) fail(`expected 2 download options in ${opts.html}, found ${blocks.length - 1}`);

  const entries = [['arm64', blocks[1]], ['universal', blocks[2]]].map(([variant, block]) => {
    const name = (block.match(/<span class="hash">(handwriting[^<]*\.apk)<\/span>/) ?? [])[1];
    const size = block.match(/(\d{1,3}(?:,\d{3})*) bytes \(([\d.]+) MB\)/) ?? [];
    const hash = (block.match(/<span class="hash">sha256 ([0-9a-f]{64})<\/span>/) ?? [])[1];
    const copy = (block.match(/data-copy="([0-9a-f]{64})"/) ?? [])[1];
    const href = (block.match(/<a class="dl[^"]*" href="([^"]+)"/) ?? [])[1];
    if (!name || !size[1] || !hash || !copy || !href) {
      fail(`could not read the ${variant} download option in ${opts.html}`);
    }
    return {
      variant,
      name,
      bytes: Number(size[1].replace(/,/g, '')),
      mb: size[2],
      hash,
      copy,
      href,
      tag: (href.match(/releases\/download\/(v[^/]+)\//) ?? [])[1],
    };
  });

  let problems = 0;

  const target = opts.preview ? 'preview' : opts.urlGiven ? 'custom deployment' : 'production';
  console.log(`\n${opts.html} shows ${badge}`);
  console.log(`comparing with ${target}: ${opts.url}`);

  const tags = [...new Set(entries.map((entry) => entry.tag))];
  if (tags.length === 1 && tags[0] === `v${pageVersion}`) {
    console.log(`release tag ok: both links point at ${tags[0]}`);
  } else {
    problems++;
    console.log(`release tag MISMATCH — badge says v${pageVersion}, links point at ${tags.map((t) => t ?? 'no release URL').join(', ')}`);
  }

  for (const entry of entries) {
    console.log(`\n${entry.variant}  ${entry.name}`);
    console.log(`  ${entry.href}`);

    let response;
    try {
      response = await fetch(entry.href, { redirect: 'follow' });
    } catch (error) {
      problems++;
      console.log(`  download FAILED — ${error.message}`);
      continue;
    }
    if (!response.ok) {
      problems++;
      console.log(`  download FAILED — HTTP ${response.status}`);
      continue;
    }

    const bytes = new Uint8Array(await response.arrayBuffer());
    const actualHash = createHash('sha256').update(bytes).digest('hex');
    const actualMb = (bytes.length / 1048576).toFixed(1);
    const sizeOk = bytes.length === entry.bytes && actualMb === entry.mb;

    console.log(`  HTTP ${response.status} · ${fmtBytes(bytes.length)} bytes (${actualMb} MB)`);
    if (sizeOk) {
      console.log(`  size   ok (page: ${fmtBytes(entry.bytes)} bytes, ${entry.mb} MB)`);
    } else {
      problems++;
      console.log(`  size   MISMATCH — page: ${fmtBytes(entry.bytes)} bytes (${entry.mb} MB), asset: ${fmtBytes(bytes.length)} bytes (${actualMb} MB)`);
    }

    if (entry.hash !== entry.copy) {
      problems++;
      console.log(`  sha256 MISMATCH — the copy button holds a different hash (${entry.copy})`);
    }
    if (actualHash === entry.hash) {
      console.log(`  sha256 ok (${actualHash})`);
    } else {
      problems++;
      console.log('  sha256 MISMATCH');
      console.log(`    page   ${entry.hash}`);
      console.log(`    asset  ${actualHash}`);
    }
  }

  problems += await checkDeployment(source);

  console.log('');
  if (problems === 0) console.log(`no problems — the deployed files and both release assets match ${opts.html}`);
  else console.log(`${problems} problem${problems === 1 ? '' : 's'} found — nothing was changed`);
  return problems;
}

/**
 * Compares every file the deployment serves with its copy in the repo: the page
 * and the QR image. Returns the number of problems found.
 */
async function checkDeployment(pageBytes) {
  const repoRoot = fileURLToPath(new URL('..', import.meta.url));
  const deployed = (path) => new URL(path, opts.url.endsWith('/') ? opts.url : `${opts.url}/`).href;

  let problems = 0;
  problems += await checkDeployedFile('deployed page', opts.html, pageBytes, opts.url);
  problems += await checkDeployedFile('qr-download.png', join(repoRoot, 'public', 'qr-download.png'), null, deployed('qr-download.png'));
  return problems;
}

/**
 * Fetches one deployed URL and compares it byte for byte with a local file.
 */
async function checkDeployedFile(label, localPath, localBytes, url) {
  if (!localBytes) {
    try {
      localBytes = readFileSync(localPath);
    } catch {
      fail(`cannot read ${localPath}`);
    }
  }

  const localHash = createHash('sha256').update(localBytes).digest('hex');
  console.log(`\n${label}  ${url}`);

  let response;
  try {
    response = await fetch(url, { headers: { 'cache-control': 'no-cache', pragma: 'no-cache' } });
  } catch (error) {
    console.log(`  download FAILED — ${error.message}`);
    return 1;
  }

  if (!response.ok) {
    console.log(`  download FAILED — HTTP ${response.status}`);
    return 1;
  }

  const live = new Uint8Array(await response.arrayBuffer());
  const liveHash = createHash('sha256').update(live).digest('hex');
  let problems = 0;

  console.log(`  HTTP ${response.status} · ${fmtBytes(live.length)} bytes`);
  if (live.length === localBytes.length) {
    console.log(`  size   ok (${fmtBytes(localBytes.length)} bytes)`);
  } else {
    problems++;
    console.log(`  size   MISMATCH — repo: ${fmtBytes(localBytes.length)} bytes, deployed: ${fmtBytes(live.length)} bytes`);
  }

  if (liveHash === localHash) {
    console.log(`  sha256 ok (${liveHash})`);
  } else {
    problems++;
    console.log(`  sha256 MISMATCH — the deployed ${label} is not this file (deploy missing or stale)`);
    console.log(`    repo  ${localHash}`);
    console.log(`    live  ${liveHash}`);
  }

  return problems;
}
