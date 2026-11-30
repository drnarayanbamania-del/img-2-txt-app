# Project Memory

Running notes for this repository so a future session (human or agent) can pick up without re-discovering everything. Update the dated sections when something material changes.

## What this repo is

Android app **BAMANIA'S WRITING TO TEXT** — handwriting OCR / text extraction (ML Kit + Gemini, translate, flip books, JSON backup, UPI) — plus the static download page that ships it.

| Part | Path | Notes |
|---|---|---|
| Android app source | `android/` | Gradle module, `applicationId` `com.handwritingocr` |
| Reference Android project | `android-reference/` | Older/reference copy, not built for release |
| CI | `.github/workflows/android.yml` | Builds the release APKs |
| Download page | `public/index.html` + `public/qr-download.png` | Single static page, no JS deps, Hinglish copy |
| Cloudflare Worker | `worker.js` | Static only: `return env.ASSETS.fetch(request)` |
| Sites deploy manifest | `deploy.json` | `entrypoint`/module `worker.js`, `assetsDirectory` `./public`, compatibilityDate `2026-11-29` |

## Release facts (verified from the shipped APKs)

- Package / app id: `com.handwritingocr`; app class `HandwritingApp`; launcher activity `com.handwritingocr.MainActivity` (exported).
- Version: `versionName` 0.1.0, `versionCode` 23. `minSdk` 24, `targetSdk` 35, `compileSdk` 35.
- Permissions: CAMERA, INTERNET, ACCESS_NETWORK_STATE, BILLING.
- FileProvider authority: `com.handwritingocr.fileprovider`.
- Signing cert SHA-256: `31223a2726135687bcd78b7dda5933a425dc495467223a67bb86ca2529a8acf7` (subject `O=BAMANIA'S WRITING TO TEXT, CN=Narayan Singh Bamania`, alias `handwriting`).
- Libraries seen in dex: ML Kit, Gemini, translate, flip books, JSON backup, UPI, Play Billing 7.1.1.

### APK download artifacts

Both are hosted on catbox (the page cannot host them — Sites asset size limit), so **the filename people get is the catbox slug, not a friendly name**:

| Build | URL | Filename after download | Size | SHA-256 |
|---|---|---|---|---|
| arm64-v8a | `https://files.catbox.moe/cg0evt.apk` | `cg0evt.apk` | 17,168,835 B | `da33ca6f…d7e73a` |
| universal (arm64-v8a + armeabi-v7a) | `https://files.catbox.moe/g99u37.apk` | `g99u37.apk` | 27,032,446 B | `925a4ef1…5f7f7` |

Gotchas found the hard way:

- catbox sends **no `Content-Disposition`**, so the browser names the file from the URL path (`cg0evt.apk`). Any command that mentions a different filename fails on copy-paste — the page's `adb install` and `sha256sum` therefore use `cg0evt.apk`.
- `HEAD` on catbox returns `Content-Length: 0`; real size comes from a ranged `GET` (`Content-Range: bytes 0-0/<size>`).
- arm64 and universal are the same package signed with the same key, so switching between them keeps app data.

## Download site (Freebuff Sites)

- Site: *BAMANIA'S WRITING TO TEXT — Download*, id `7f3c1e42-9a58-4b6d-8c21-5de94b0a1f36`.
- Production: `https://bamania-s-writing-to-text-download-55a5w2.freebuff.site` (env `01e1546d-d855-4316-a6ba-fedb8d4f0951`) — **published**.
- Preview: `https://bamania-s-writing-to-text-download-55a5w2-preview.freebuff.site` (env `723551a3-4802-4898-ab22-2d03a22a28d1`) — **published**.
- No bindings, no secrets, no D1/R2, no auth: pure static assets.
- Deploy command (from the repo root, via the Sites tooling): manifest `deploy.json`, environment `preview` or `production`. Deploying does not republish an unpublished environment; publishing is a separate explicit step.

## Change log

### 2026-11-30 — page correctness pass

- ADB launch line used a package that does not exist (`com.handwritingtotext/...`); now `adb shell am start -W -n com.handwritingocr/.MainActivity`.
- Install + hash commands now use the real downloaded name (`adb install -r cg0evt.apk`, `sha256sum cg0evt.apk`); an interim `mv` rename step was removed to keep the card to three commands.
- The displayed phone URL and `public/qr-download.png` pointed at the **preview** domain; both now point at production. QR is 600×600, EC level M, margin 2, black on white, 4,568 bytes.
- Committed as `3186196` and pushed to `main`; production and preview redeployed and both verified byte-identical to the repo (`index.html` `44c2edcd…`, `qr-download.png` `9334ce63…`).

## Open items / known issues

- **Play Billing is dead on a sideloaded APK.** The app declares `com.android.vending.BILLING` and ships Play Billing 7.1.1, which cannot work outside a Play install; the purchase path will fail for everyone using this download page.
- **Download durability relies on catbox**, a free anonymous file host — links can expire. Worth mirroring the APKs somewhere controlled.
- Page has no copy-to-clipboard buttons for the SHA-256 values, and the downloaded filename (`cg0evt.apk`) does not look like the product.

## Conventions

- Page copy is Hinglish (Roman Hindi + English technical terms); keep that tone in edits.
- The page is one self-contained `public/index.html` with inline CSS — no build step, no framework.
- Verify page/QR changes by fetching the live URL and comparing SHA-256 against the repo files.
