// Pro subscription verifier for BAMANIA'S WRITING TO TEXT.
//
// The APK cannot sell anything itself (Play Billing needs a Play install), so Pro is a
// monthly subscription paid over UPI:
//
//   1. the buyer pays Rs 350 to the app's UPI ID and sends the UPI reference (UTR),
//   2. the owner checks the bank statement and approves that claim here (admin key),
//   3. this Worker mints an ECDSA-signed subscription token; the app verifies the signature
//      offline and keeps Pro only until the signed expiry date.
//
// Because only this Worker holds the signing key, editing the app's local settings cannot
// create or extend a subscription: an edited token fails signature verification.

const PLAN = "pro-monthly";
const PRICE_INR = 350;
const PERIOD_DAYS = 30;
const DEVICE_RE = /^[A-Za-z0-9_-]{8,64}$/;
const UTR_RE = /^[A-Za-z0-9]{8,30}$/;

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") return new Response(null, { headers: cors() });

    try {
      if (url.pathname === "/api/health") {
        return json({ ok: true, plan: PLAN, priceInr: PRICE_INR, periodDays: PERIOD_DAYS });
      }

      await ensureSchema(env);

      if (url.pathname === "/api/claim" && request.method === "POST") {
        return await claim(request, env);
      }
      if (url.pathname === "/api/subscription" && request.method === "GET") {
        const device = url.searchParams.get("deviceId") ?? "";
        if (!DEVICE_RE.test(device)) return json({ error: "A valid deviceId is required." }, 400);
        return json(await subscriptionFor(env, device));
      }
      if (url.pathname === "/api/subscription/cancel" && request.method === "POST") {
        return await cancel(request, env);
      }
      if (url.pathname === "/api/admin/pending" && request.method === "GET") {
        if (!isAdmin(request, env)) return json({ error: "Admin key required." }, 403);
        const { results } = await env.DB.prepare(
          "SELECT id, device_id, utr, amount, status, created_at FROM claims " +
            "WHERE status = 'pending' ORDER BY created_at ASC LIMIT 50",
        ).all();
        return json({ claims: results ?? [] });
      }
      if (url.pathname === "/api/admin/approve" && request.method === "POST") {
        return await approve(request, env);
      }
      if (url.pathname === "/api/admin/reject" && request.method === "POST") {
        return await reject(request, env);
      }

      // Everything that is not an API route is the static page in public/.
      if (!url.pathname.startsWith("/api/") && env.ASSETS) {
        return await env.ASSETS.fetch(request);
      }

      return json({ error: "Not found." }, 404);
    } catch (error) {
      return json({ error: error instanceof Error ? error.message : String(error) }, 500);
    }
  },
};

async function claim(request, env) {
  const body = await request.json().catch(() => ({}));
  const device = String(body.deviceId ?? "").trim();
  const utr = String(body.utr ?? "").trim().replace(/\s+/g, "").toUpperCase();

  if (!DEVICE_RE.test(device)) return json({ error: "A valid deviceId is required." }, 400);
  if (!UTR_RE.test(utr)) {
    return json({ error: "The UPI reference (UTR) looks wrong; it is 8-30 letters or digits." }, 400);
  }

  const existing = await env.DB.prepare("SELECT id, status, device_id FROM claims WHERE utr = ?")
    .bind(utr)
    .first();
  if (existing) {
    if (existing.device_id === device && existing.status === "pending") {
      return json({ status: "pending", claimId: existing.id, alreadyReported: true });
    }
    return json({ error: "That UPI reference was already used." }, 409);
  }

  const now = Date.now();
  const inserted = await env.DB.prepare(
    "INSERT INTO claims (device_id, utr, amount, status, created_at) VALUES (?, ?, ?, 'pending', ?)",
  )
    .bind(device, utr, PRICE_INR, now)
    .run();

  await env.DB.prepare(
    "INSERT INTO subscriptions (device_id, status, auto_renew, last_utr, updated_at) " +
      "VALUES (?, 'none', 0, ?, ?) ON CONFLICT(device_id) DO UPDATE SET last_utr = excluded.last_utr, updated_at = excluded.updated_at",
  )
    .bind(device, utr, now)
    .run();

  return json({
    status: "pending",
    claimId: inserted.meta?.last_row_id ?? null,
    amountInr: PRICE_INR,
    note: "Payment reported. Pro unlocks after the owner checks the UPI reference.",
  });
}

async function cancel(request, env) {
  const body = await request.json().catch(() => ({}));
  const device = String(body.deviceId ?? "").trim();
  if (!DEVICE_RE.test(device)) return json({ error: "A valid deviceId is required." }, 400);

  const row = await env.DB.prepare("SELECT * FROM subscriptions WHERE device_id = ?").bind(device).first();
  if (!row) return json({ status: "none", autoRenew: false, note: "No subscription on this device." });

  const now = Date.now();
  await env.DB.prepare(
    "UPDATE subscriptions SET auto_renew = 0, cancelled_at = ?, updated_at = ? WHERE device_id = ?",
  )
    .bind(now, now, device)
    .run();

  // Access is not taken away early: the subscription simply ends at its expiry date.
  return json(await subscriptionFor(env, device));
}

async function approve(request, env) {
  if (!isAdmin(request, env)) return json({ error: "Admin key required." }, 403);

  const body = await request.json().catch(() => ({}));
  const claimId = Number(body.claimId ?? 0);
  const months = Math.max(1, Math.min(12, Number(body.months ?? 1) || 1));
  if (!claimId) return json({ error: "claimId is required." }, 400);

  const claimRow = await env.DB.prepare("SELECT * FROM claims WHERE id = ?").bind(claimId).first();
  if (!claimRow) return json({ error: "No such claim." }, 404);
  if (claimRow.status !== "pending") return json({ error: `That claim is already ${claimRow.status}.` }, 409);

  const now = Date.now();
  const device = claimRow.device_id;
  const current = await env.DB.prepare("SELECT * FROM subscriptions WHERE device_id = ?").bind(device).first();

  const startAt = current?.start_at && current.expires_at > now ? current.start_at : now;
  const base = current?.expires_at && current.expires_at > now ? current.expires_at : now;
  const expiresAt = base + months * PERIOD_DAYS * 24 * 60 * 60 * 1000;

  await env.DB.prepare(
    "INSERT INTO subscriptions (device_id, status, start_at, expires_at, auto_renew, cancelled_at, updated_at) " +
      "VALUES (?, 'active', ?, ?, 1, NULL, ?) " +
      "ON CONFLICT(device_id) DO UPDATE SET status = 'active', start_at = excluded.start_at, " +
      "expires_at = excluded.expires_at, auto_renew = 1, cancelled_at = NULL, updated_at = excluded.updated_at",
  )
    .bind(device, startAt, expiresAt, now)
    .run();

  await env.DB.prepare("UPDATE claims SET status = 'approved', decided_at = ? WHERE id = ?")
    .bind(now, claimId)
    .run();

  return json(await subscriptionFor(env, device));
}

async function reject(request, env) {
  if (!isAdmin(request, env)) return json({ error: "Admin key required." }, 403);
  const body = await request.json().catch(() => ({}));
  const claimId = Number(body.claimId ?? 0);
  if (!claimId) return json({ error: "claimId is required." }, 400);

  const claimRow = await env.DB.prepare("SELECT * FROM claims WHERE id = ?").bind(claimId).first();
  if (!claimRow) return json({ error: "No such claim." }, 404);
  if (claimRow.status !== "pending") return json({ error: `That claim is already ${claimRow.status}.` }, 409);

  await env.DB.prepare("UPDATE claims SET status = 'rejected', decided_at = ? WHERE id = ?")
    .bind(Date.now(), claimId)
    .run();
  return json({ status: "rejected", claimId });
}

async function subscriptionFor(env, device) {
  const row = await env.DB.prepare("SELECT * FROM subscriptions WHERE device_id = ?").bind(device).first();
  const now = Date.now();
  const pending = await env.DB.prepare(
    "SELECT id, utr, created_at FROM claims WHERE device_id = ? AND status = 'pending' ORDER BY created_at DESC LIMIT 1",
  )
    .bind(device)
    .first();

  if (!row || !row.expires_at) {
    return {
      status: "none",
      plan: PLAN,
      priceInr: PRICE_INR,
      pendingClaim: pending ? { claimId: pending.id, utr: pending.utr, createdAt: pending.created_at } : null,
    };
  }

  const active = now < row.expires_at;
  const payload = {
    v: 1,
    device,
    plan: PLAN,
    status: active ? "active" : "expired",
    startAt: row.start_at ?? now,
    expiresAt: row.expires_at,
    autoRenew: Boolean(row.auto_renew),
    cancelledAt: row.cancelled_at ?? null,
    issuedAt: now,
  };

  return {
    status: payload.status,
    plan: PLAN,
    priceInr: PRICE_INR,
    startAt: payload.startAt,
    expiresAt: payload.expiresAt,
    autoRenew: payload.autoRenew,
    cancelledAt: payload.cancelledAt,
    pendingClaim: pending ? { claimId: pending.id, utr: pending.utr, createdAt: pending.created_at } : null,
    token: await signToken(env, payload),
  };
}

let cachedKey = null;

async function signToken(env, payload) {
  cachedKey ??= await crypto.subtle.importKey(
    "pkcs8",
    b64ToBytes(env.SIGNING_KEY_PKCS8),
    { name: "ECDSA", namedCurve: "P-256" },
    false,
    ["sign"],
  );
  const body = b64url(new TextEncoder().encode(JSON.stringify(payload)));
  const raw = new Uint8Array(
    await crypto.subtle.sign({ name: "ECDSA", hash: "SHA-256" }, cachedKey, new TextEncoder().encode(body)),
  );
  return `v1.${body}.${b64url(rawToDer(raw))}`;
}

function isAdmin(request, env) {
  const given = request.headers.get("x-admin-key") ?? "";
  const expected = env.ADMIN_KEY ?? "";
  if (!expected || given.length !== expected.length) return false;
  let diff = 0;
  for (let i = 0; i < expected.length; i++) diff |= given.charCodeAt(i) ^ expected.charCodeAt(i);
  return diff === 0;
}

async function ensureSchema(env) {
  await env.DB.batch([
    env.DB.prepare(
      "CREATE TABLE IF NOT EXISTS subscriptions (" +
        "device_id TEXT PRIMARY KEY, status TEXT NOT NULL DEFAULT 'none', start_at INTEGER, " +
        "expires_at INTEGER, auto_renew INTEGER NOT NULL DEFAULT 0, cancelled_at INTEGER, " +
        "last_utr TEXT, updated_at INTEGER NOT NULL)",
    ),
    env.DB.prepare(
      "CREATE TABLE IF NOT EXISTS claims (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT, device_id TEXT NOT NULL, utr TEXT NOT NULL UNIQUE, " +
        "amount INTEGER NOT NULL, status TEXT NOT NULL DEFAULT 'pending', created_at INTEGER NOT NULL, " +
        "decided_at INTEGER)",
    ),
    env.DB.prepare("CREATE INDEX IF NOT EXISTS claims_by_device ON claims (device_id, status)"),
  ]);
}

// ECDSA from WebCrypto is r||s; Java/Android expect DER, so the token carries DER bytes.
function rawToDer(raw) {
  const half = raw.length / 2;
  const r = trimLeadingZeros(raw.slice(0, half));
  const s = trimLeadingZeros(raw.slice(half));
  const rInt = encodeInteger(r);
  const sInt = encodeInteger(s);
  return Uint8Array.from([0x30, rInt.length + sInt.length, ...rInt, ...sInt]);
}

function trimLeadingZeros(bytes) {
  let i = 0;
  while (i < bytes.length - 1 && bytes[i] === 0) i++;
  return bytes.slice(i);
}

function encodeInteger(bytes) {
  const body = bytes[0] & 0x80 ? Uint8Array.from([0, ...bytes]) : bytes;
  return Uint8Array.from([0x02, body.length, ...body]);
}

function b64ToBytes(value) {
  const binary = atob(value.replace(/\s+/g, ""));
  return Uint8Array.from(binary, (c) => c.charCodeAt(0));
}

function b64url(bytes) {
  let binary = "";
  for (const byte of bytes) binary += String.fromCharCode(byte);
  return btoa(binary).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

function cors() {
  return {
    "access-control-allow-origin": "*",
    "access-control-allow-methods": "GET, POST, OPTIONS",
    "access-control-allow-headers": "content-type, x-admin-key",
  };
}

function json(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store", ...cors() },
  });
}