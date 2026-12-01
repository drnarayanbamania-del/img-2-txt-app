# Project Memory

Running notes for this repository so a future session (human or agent) can pick up without re-discovering everything. Update the dated sections when something material changes.

## What this repo is

Android app **BAMANIA'S WRITING TO TEXT** — handwriting OCR / text extraction (ML Kit + Gemini, translate, flip books, JSON backup, UPI) — plus the static download page that ships it.

| Part | Path | Notes |
|---|---|---|
| Android app source | `android/` | Gradle module, `applicationId` `com.handwritingtotext`, namespace `com.handwritingtotext.aitricker` — a reconstruction, **not** the code that produced the released APK (see below) |
| Reference Android project | `android-reference/` | Older/reference copy, not built for release |
| CI | `.github/workflows/android.yml` | Builds the debug APK and runs unit tests |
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

### APK hosting — GitHub Release `v0.1.0`

Both builds are assets of GitHub Release **v0.1.0** (release id `462987724`, tag `v0.1.0` on `main`), so the downloads are permanent, controlled storage and land with real filenames.

Base URL: `https://github.com/drnarayanbamania-del/img-2-txt-app/releases/download/v0.1.0/`

| Build | Asset / downloaded filename | ABIs | Size | SHA-256 |
|---|---|---|---|---|
| arm64 | `handwriting-ocr-0.1.0-mlkit-arm64-v8a.apk` | arm64-v8a | 17,168,835 B | `da33ca6f95f4b12c87e87726e772dd096aea9bf83c3c6d119d76f64abcd7e73a` |
| universal | `handwriting-ocr-0.1.0-mlkit-universal.apk` | arm64-v8a, armeabi-v7a | 27,032,446 B | `925a4ef169273d57e224655b21f83baf5e05ef6e953b91c38c8654b2f59955f7` |

Verified 2026-11-30: each release URL returns `200` with `Content-Type: application/vnd.android.package-archive`, `Content-Disposition: attachment; filename=<asset name>` and a body whose SHA-256 equals the table above, byte-identical to the originals.

Notes:

- The two builds share the same package and signing key, so installing one over the other keeps app data.
- The page itself cannot host the APKs (Sites asset size limit); the release is what makes the links durable.
- Preferred upload route: GitHub's own asset upload against the release (`POST https://uploads.github.com/repos/<owner>/<repo>/releases/<id>/assets?name=<file>`), because the Freebuff GitHub integration's asset uploader only accepts files staged inside its own session. `gh` is not installed on this machine; `git credential fill` supplies a working token for the user `drnarayanbamania-del`.
- **Historical:** the APKs were previously on catbox (`files.catbox.moe/cg0evt.apk`, `g99u37.apk`) — a free anonymous host with expiring links, and those slugs were what people ended up with as filenames. Do not reintroduce catbox links.

### The `android/` module is not the shipped app — verified 2026-11-30

Downloaded the universal release asset (SHA-256 `925a4ef1…`) and inspected its single `classes.dex`:

| String | In shipped dex | In `android/` source |
|---|---|---|
| `com/handwritingtotext` | 0 | `applicationId` |
| `aitricker` | 0 | namespace |
| `ImageEncoder`, `ScanRepository`, `HomeViewModel` | 0 / 0 / 0 | present |
| `com/handwritingocr` | present (`HandwritingApp`, `MainActivity`, `data/local`, `data/remote`, `ui/scan`) | absent |
| `ocrScan` / `ocrStatus` / `verifyPurchase` | 0 / 0 / 0 | the six Retrofit endpoints |
| Gemini remote models (`data/remote/GeminiRequest`, etc.) | present | absent |
| `generativelanguage.googleapis.com` | present | absent |
| `TextRecognition` (ML Kit on-device) | present | absent |
| `BillingClient` / `com/android/billingclient` | present | absent |

The shipped OCR is ML Kit text recognition plus Gemini calls straight from the app; the reconstruction is a Retrofit client for a JSON backend that the shipped build never contacts. Consequences:

- No fix in `android/` — EXIF handling, language selection, base URL, App Check — can change what the distributed APK does.
- App-level bug reports (OCR, billing) need that build's real source, or evidence gathered from the installed app/runtime.
- `android/` has never been compiled on this machine either: no JDK, no Android SDK, so `JAVA_HOME`/`ANDROID_HOME` are unset and the wrapper has not been run.

## Download site (Freebuff Sites)

- Site: *BAMANIA'S WRITING TO TEXT — Download*, id `7f3c1e42-9a58-4b6d-8c21-5de94b0a1f36`.
- Production: `https://bamania-s-writing-to-text-download-55a5w2.freebuff.site` (env `01e1546d-d855-4316-a6ba-fedb8d4f0951`) — **published**.
- Preview: `https://bamania-s-writing-to-text-download-55a5w2-preview.freebuff.site` (env `723551a3-4802-4898-ab22-2d03a22a28d1`) — **published**.
- No bindings, no secrets, no D1/R2, no auth: pure static assets.
- Deploy command (from the repo root, via the Sites tooling): manifest `deploy.json`, environment `preview` or `production`. Deploying does not republish an unpublished environment; publishing is a separate explicit step.

## Change log

### 2026-12-01 — verifier published to production, APK rebuilt against it

Production environment of site `3c9b7a52-8e14-4f6d-9b27-5a1c0e7d4f83`: D1 `DB` created
(`42909df1-47fe-47ba-8e5e-4541ed04ab87`), the **same** `SIGNING_KEY_PKCS8` and `ADMIN_KEY` set
as preview (so the public key already inside the APK still verifies production tokens),
deployed and published → `https://bamania-s-writing-to-text-pro-verifier-37xk54.freebuff.site`.

Checked live: health `{priceInr:350, periodDays:30}`; `/` now serves the page (the worker got
an `env.ASSETS.fetch` fallback instead of a JSON 404); claim → pending; approve → active for
exactly 30.00 days; token verifies with `server/.secrets/signing-public.txt` and fails after
editing `expiresAt`; wrong `x-admin-key` → 403; cancel → `autoRenew false` with the expiry kept.
Note: `$(cat server/.secrets/admin-key.txt)` can carry a stray CR in Git Bash — use
`tr -d '\r\n'` or the header silently fails the length check.

The build default `PRO_API_BASE_URL` is the production origin now, and the release workflow
has a `proApiBaseUrl` input (validated as an https origin) that is passed to tests and the
assemble. Run `46716775040` → success; release `pro-subscription-2026-12-01-350` (pre-release)
holds the APK, 43,081,721 B, sha256 `0452d1be025cb8f8050034303347893cb01558441f4af4a8ec2a9593e2cbe546`
(matches the downloaded file); its `BuildConfig` has `PRO_API_BASE_URL` = the production URL,
`PRO_PRICE_INR = "350"`, `PRO_UPI_ID = "drnarayanbamania-2@oksbi"`. The production D1 holds
one test claim (`proddevice0001`, UTR `PROD123456789`, approved to 2026-12-31) — harmless, but
there is no delete endpoint, so it stays until the database is reset.

### 2026-12-01 — subscription APK published from Actions (`subscription-2026-12-01-350`)

First CI run of the subscription build failed on every Robolectric test: `MavenArtifactFetcher`
could not download `android-all` (FileNotFoundException/404). The release workflow now caches
`~/.m2/repository` (`robolectric-${{ runner.os }}-4.14.1-sdk34-v1`, like `android.yml`) and
retries the test step once; the re-run went green. Commit `a508fd4`.

Run `46715329518` (#3) → success. Release `subscription-2026-12-01-350` (pre-release) holds
`handwriting-to-text-0.1.0-debug-arm64-v8a.apk`, 43,081,721 B, sha256
`199ecba15f0cb0df43a2c4ad0d266a29a2d8d29db38e2d03c9564dbbbf56ab50`; the downloaded file matched
the asset digest, and jadx on its `classes9.dex` shows `PRO_UPI_ID = "drnarayanbamania-2@oksbi"`,
`PRO_PRICE_INR = "350"`, `PRO_API_BASE_URL = "https://bamania-s-writing-to-text-pro-verifier-37xk54-preview.freebuff.site"`.
The same dex has `SubscriptionVerifier` and **no** `ProPurchaseRepository`, so the old PIN
unlock is really gone from the published build.

That build pointed at the **preview** verifier and was superseded the same day by
`pro-subscription-2026-12-01-350` (production URL). The preview D1 still holds the two curl
test rows (`testdevice0001` approved, `testdevice0002` claim rejected as duplicate).

### 2026-12-01 — Pro is a server-verified Rs 350/month subscription

The one-time local unlock was replaced, because "I have paid" + a PIN is still a local
setting: anyone who edited the store (or knew the PIN) had Pro.

**Verifier service** (`server/`, Sites site `3c9b7a52-8e14-4f6d-9b27-5a1c0e7d4f83`, preview
`https://bamania-s-writing-to-text-pro-verifier-37xk54-preview.freebuff.site`, D1 binding
`DB`):

- `POST /api/claim` {deviceId, utr} records the UPI reference (8-30 alnum, unique across the
  database) as `pending`; nothing is unlocked by it.
- `GET /api/subscription?deviceId=` returns the status plus a signed token
  `v1.<base64url payload>.<base64url DER signature>` (ECDSA P-256, payload `{v,device,plan,
  status,startAt,expiresAt,autoRenew,cancelledAt,issuedAt}`).
- `POST /api/subscription/cancel` turns `auto_renew` off and keeps access to the expiry.
- Admin-only (`x-admin-key`): `/api/admin/pending`, `/api/admin/approve` (extends from
  `max(now, current expiry)` by 30 days per month), `/api/admin/reject`.
- Secrets: `SIGNING_KEY_PKCS8` (private key, only on the server) and `ADMIN_KEY`; the local
  copies live in `server/.secrets/` which is gitignored. The public key (SPKI base64) is baked
  into `SubscriptionVerifier.PUBLIC_KEY_SPKI_BASE64` — it can only verify.
- Schema is created on demand (`ensureSchema`), so no manual D1 migration step.

**App** (`core/subscription/`): `SubscriptionVerifier` (hand-rolled base64 that accepts both
standard and URL-safe alphabets — the public key is standard base64, the token is URL-safe),
`SubscriptionState` (`isProAt(now)` is the only gate), `HttpSubscriptionApi`, `SubscriptionStore`
(Android ID + the token only), `SubscriptionRepository` (restore → verify → expiry). The UI now
shows plan status, start/expiry, renewal on/off, a UTR field for "I have paid", refresh and
cancel-renewal; the admin-PIN unlock and `ProPurchaseRepository`/`ProStore` are gone.

Verified: **181 unit tests, 0 failures** (`SubscriptionVerifierTest` 8: valid, other device,
edited expiry, foreign key, foreign plan, expiry-before-start, malformed, empty key;
`SubscriptionRepositoryTest` 12: fresh install, active, expiry, restart, edited stored token,
offline refresh keeps last plan, expiry closes through offline, claim is only pending, bad UTR,
cancel keeps access, foreign-device token, days-left). Server checked live with curl: health,
claim → pending, admin list, approve → 30.00 days from a fresh start, signature verifies in
Node and a one-year-edited payload fails, cancel → `autoRenew false` with access kept, wrong
admin key → 403, duplicate UTR → 409. Not verified: the APK on a phone (no device attached),
and the app against the live verifier end to end.

### 2026-12-01 — first configured CI build (UPI + Rs 350) works

Ran **Android release APK** through `workflow_dispatch` on `main` (`c41b98a`) with
`abiFilter=arm64-v8a`, `tag=ci-2026-12-01-pro-upi`, `prerelease=true`,
`proUpiId=drnarayanbamania-2@oksbi`, `proPriceInr=350`.

- Run `46709491148` (#1) → **completed success**; all steps green, including the new "Check the
  Pro inputs", unit tests and assemble. Release `ci-2026-12-01-pro-upi` (id `465165746`) holds
  `handwriting-to-text-0.1.0-debug-arm64-v8a.apk`, 43,061,941 B, sha256
  `6101c9f67f1d6c4788ecd234d6f395a289f59655cfc69f4abef77130a10914f0`; the downloaded file's hash
  matched GitHub's `digest`.
- The downloaded APK really is configured: jadx on `classes9.dex` shows
  `BuildConfig.PRO_UPI_ID = "drnarayanbamania-2@oksbi"` and `PRO_PRICE_INR = "350"`; the dex
  string table carries the ID once. Package `com.handwritingtotext` 0.1.0 (23), minSdk 24.
- CI's APK is ~3.4 MB smaller than the same build made here (43.06 vs 46.52 MB) although the
  entry list (577) and the uncompressed total (62,054,734 vs 62,054,918 B) are the same — only
  the deflate/zip output differs between the two environments, not the content.
- The git credential token has the `workflow` scope, so dispatching from this machine works
  (`POST /actions/workflows/release.yml/dispatches`, body `{ref, inputs}`).

Not verified: the APK on a phone (no device attached), and that a UPI app opens the
`upi://pay?pa=drnarayanbamania-2%40oksbi&am=350` link.

### 2026-12-01 — release workflow takes the Pro UPI ID and price

`.github/workflows/release.yml` gained two dispatch inputs so a configured APK can be built in
Actions, not just locally:

- `proUpiId` (default `SET-YOUR-UPI-ID@bank`) and `proPriceInr` (default `149`), both `type:
  string`, exported as `PRO_UPI_ID` / `PRO_PRICE_INR` job env.
- A "Check the Pro inputs" step rejects a blank ID and any price that is not `^[1-9][0-9]*(\.[0-9]{1,2})?$`
  (so `0` and `12.345` fail), and writes the Pro card's state (placeholder = pay buttons hidden,
  or the ID + price) to the job summary before the long build starts.
- Both the unit-test step and `assembleDebug` pass `-PproUpiId="$PRO_UPI_ID"
  -PproPriceInr="$PRO_PRICE_INR"`, so the tests run against the values that are compiled in.

Verified: `bun out/apk/check-workflows.mjs` — both workflows parse, both now list the new
inputs (`release.yml`: `abiFilter, tag, prerelease, proUpiId, proPriceInr`) and every `run:`
block passes `bash -n`. Not verified: an actual Actions run (no runner here), so the workflow's
runtime behaviour and the release upload are still unexercised.

### 2026-12-01 — Pro UPI ID and price come from the build

The Pro card never showed a pay button because the UPI ID was the placeholder compiled into
`ProPurchaseRepository`. Both values are now Gradle properties compiled into `BuildConfig`:

- `app/build.gradle.kts`: `-PproUpiId=` → `BuildConfig.PRO_UPI_ID`, `-PproPriceInr=` →
  `BuildConfig.PRO_PRICE_INR`; missing/blank falls back to `SET-YOUR-UPI-ID@bank` and `149`.
  Values are escaped into Kotlin string literals, and `buildFeatures.buildConfig = true` is set
  explicitly. `BuildConfig` lives in the **namespace** (`com.handwritingtotext.aitricker`), not
  the applicationId — importing `com.handwritingtotext.BuildConfig` does not resolve.
- `AppContainer` passes both into `ProPurchaseRepository`, which gained
  `priceInRupees` (`DEFAULT_PRICE_INR = "149"`) and hands it to `UpiLink.build`; `UpiLink` no
  longer owns the price (`amountInRupees` defaults to null = let the UPI app ask) and
  `UpiLink.PRO_PRICE_INR` is gone. `HomeScreen`/`ProCard` take the price as `proPriceInr`
  instead of reading a constant.

Verified: `:app:testDebugUnitTest` → **180 tests, 0 failures** with no properties (defaults
`SET-YOUR-UPI-ID@bank` / `149` in the generated `BuildConfig.java`) and again with
`-PproUpiId=owner@okaxis -PproPriceInr=299.50` (`299.50` / `owner@okaxis` in `BuildConfig.java`),
so `ProConfigTest` passes for both shapes. Defaults were regenerated afterwards so the
workspace is back to the placeholder build. Not verified on a device: nothing changed in the
UI logic, so the earlier device checks (Get Pro card, I have paid persistence, wrong PIN,
141279 → 20-page limit) still have to be run when a phone is attached.

### 2026-12-01 — Pro unlock without Play Billing

The sideloaded build could not sell anything: Play Billing 7.1.1 needs a Play install, so the
purchase path fails for everyone who installs from the download page. `android/` now has a
local paid tier in `core/entitlement/`:

- `Plan` + `ProPolicy` (pure): free = 5 pages per batch and single-scan PDF; Pro = 20 pages
  and folder PDF. `HomeViewModel.scanBatch` refuses an over-limit batch with the policy
  message, `exportFolderPdf` opens the Pro card instead of exporting, and the photo picker is
  launched with `ProPolicy.batchLimit(plan)`; the batch hint shows the current limit.
- `ProStore` / `SharedPreferencesProStore`: two values in the app's private prefs
  (`pro_entitlement`), so the unlocked plan and "I have paid" survive a restart.
- `UpiLink`: builds `upi://pay?pa=…&pn=…&cu=INR&am=…&tn=…` with its own RFC 3986 encoder
  (spaces as `%20`, Devanagari as UTF-8 bytes). `PRO_PRICE_INR` is a placeholder ₹149.
- `ProPurchaseRepository`: `reportPayment()` (the first timestamp wins, a repeat tap does not
  overwrite it), `unlockWithPin()` (trimmed exact match against `ADMIN_PIN = "141279"`, the
  same PIN the distributed build reads; success clears the payment claim), `ALREADY_PRO` on a
  second unlock, `WRONG_PIN` changes nothing. `upiConfigured` hides the pay buttons while the
  UPI ID is still the `SET-YOUR-UPI-ID@bank` placeholder — the owner must set it.
- UI: a plan card with "Get Pro" on the home screen, an inline Pro card (UPI ID + copy,
  "Open UPI app" which falls back to copying the ID when no UPI app answers, "I have paid",
  a 6-digit PIN field with a numeric keyboard, wrong-PIN error), and the batch hint follows
  the plan.

Verified: `:app:testDebugUnitTest` → **173 tests, 0 failures** (new: `ProPolicyTest` 6,
`UpiLinkTest` 7, `ProPurchaseRepositoryTest` 13, `SharedPreferencesProStoreTest` 4).
Not verified without a device: the Compose plan/Pro cards' rendering, that a real UPI app
opens the link, and that the fallback copies the ID on a phone with no UPI app. Design
limits: the admin PIN is a shared secret in the APK (not a licence server), the UPI ID and
price are placeholders, and no payment receipt is checked — the PIN is the confirmation.

### 2026-11-30 — on-device translation (ML Kit)

`com.google.mlkit:translate:17.0.3` added (minSdk 23, module is 24). Structure chosen so the
logic is testable on the JVM and only the native part is device-only:

- `core/translate/TranslationLanguage.kt` — `TranslationLanguages.SUPPORTED`, 25 BCP-47
  codes with labels (the 20 the Play listing names plus id/th/vi/pl/uk);
  `defaultTargetFor` suggests `hi` and never the source; `sourceFor` normalises a stored
  scan language (`en-US` → `en`, unknown → `en`). No ML Kit types, so plain JUnit covers it.
- `core/translate/TranslationEngine.kt` — the seam (`prepare`, `translate`, `release`).
- `core/translate/MlKitTranslationEngine.kt` — `Translation.getClient` per language pair,
  `Tasks.await(downloadModelIfNeeded())` once, then `translate`; the client is closed when
  the pair changes or `release()` runs; download failure becomes
  `IOException("The language pack could not be downloaded.")`.
- `data/repository/TranslateRepository.kt` — validates text/target, falls back to English
  as source, returns `unchanged` when source == target, wraps engine failures in
  `TranslationException`.
- UI: language picker (dropdown) in the recognised-text card, progress spinner while
  translating, translated text with copy/share, note that the first use of a language needs
  one download. `HomeViewModel.translateTo` keeps translation errors separate from the
  generic message, and `onCleared()` releases the ML Kit client.

Verified: `:app:compileDebugKotlin` and the full unit suite pass, including new
`TranslationLanguagesTest` (catalog size/uniqueness/listing languages/fallbacks) and
`TranslateRepositoryTest` (prepare-then-translate, unsupported target, blank text,
same-language short-circuit, trimmed input, download failure, generic error, release).

Not verified without a device/emulator: that ML Kit actually downloads a model, that a
second translation works with the network off, real translation quality, and the picker's
rendering. `TranslateLanguage` accepts the bare BCP-47 codes used here (the docs pass
`TranslateLanguage.ENGLISH` etc., which are those same strings), so no `fromLanguageTag`
conversion is needed.

### 2026-11-30 — language identification feeds the translation source and picker

`com.google.mlkit:language-id:17.0.6` added (bundled model, ~900 KB, minSdk 23 — no
download, works offline immediately; the Play-Services variant would need the
`com.google.mlkit.vision.DEPENDENCIES=langid` meta-data).

- `core/translate/LanguageIdentifier.kt` seam + `MlKitLanguageIdentifier` (default
  confidence threshold 0.5, `und` mapped to null, 30 s timeout, `close()` on release).
- `TranslationLanguages.matchSupported(tag)`: `hi`, `hi-IN`, `HI`, `en_US` → supported code;
  `und`, unsupported tags and blanks → null. `sourceFor` now just delegates to it.
- `TranslateRepository.detect(text)`: trims, identifies, maps to a supported code, swallows
  detector failures (detection must never break a scan). It now takes
  `(engine, identifier)`; `release()` frees both ML Kit clients.
- `HomeViewModel`: new `detectedLanguage` in the state; detection runs after OCR and after
  an edit is saved; the picker's default becomes `defaultTargetFor(detected)` (Hindi unless
  the text is Hindi); `translateTo` uses `detectedLanguage ?: draftLanguage` as the source.
- UI: "Detected language: X" line above the picker ("not detected" when ML Kit returns
  und/unsupported). Batch pages still have no draft, so nothing is detected for them.

- Gotcha hit on the way: creating the ML Kit client in `MlKitLanguageIdentifier`'s
  constructor made every Robolectric test crash (`IllegalStateException: MlKitContext has
  not been initialized`) because `AppContainer` is built in `Application.onCreate`. The
  client is now created lazily on first `identify()`; keep it that way for any new ML Kit
  client.

Verified: full unit suite passes, 58 tests / 0 failures (new cases: tag matching incl.
region/underscore/`und`, `detect` mapping, unsupported and undetermined results, swallowed
detection failure, blank text never sent, detected language used as the translation
source, both clients released).
Not verified without a device: that ML Kit actually identifies a real Hindi/English page,
what confidence real handwriting produces, and the UI line's rendering.

### 2026-11-30 — detection stored per scan (schema 5→6)

Language identification now runs inside the save paths, not only for the editor's draft:

- `ScanEntity.detectedLanguage` (nullable) → `AppDatabase` **version 6**, new
  `MIGRATION_5_6` = `ALTER TABLE scans ADD COLUMN detectedLanguage TEXT`, registered in
  `build()`. The database is now one version ahead of the released 0.1.0 build, which is fine
  because both share the same package and cannot be installed side by side; the released
  build's 1→5 migrations are untouched.
- `core/translate/LanguageDetector` (`fun interface`, one `detect(text)` method) is what the
  repositories take, so they stay independent of ML Kit and are testable with a lambda.
  `TranslateRepository` implements it (`detect` is now an override).
- `ScanRepository.recognize` detects once and stores it; `updateText` detects again so an
  edit that changes the language is reflected; `BatchRepository` detects **per page** and
  stores it on that page's scan, so a mixed English/Hindi batch keeps both.
- `FolderSummary.languageCodes` — `GROUP_CONCAT(DISTINCT COALESCE(s3.detectedLanguage,
  s3.language))` over the folder's live pages — shown by the folder row as
  "Hindi, English"; scan rows show the page's own language next to the word count.
  `BackupRepository` exports/imports the new field.
- `HomeViewModel` now reads the stored value from the saved entity instead of running its
  own detection, so the editor and the list can never disagree.

Verified: full unit suite green — 67 tests (new: per-page batch detection, mixed languages,
undetected page still saved, scan stores detection, undetected stored as null, edit
re-detects, backup round trip keeps it, folder summary aggregates distinct languages and
falls back to `language`, and `MigrationTest` which builds a real version-5 database and
runs `MIGRATION_5_6` against it, asserting the column appears, old rows survive with a null
value and the column accepts a write). Not verified without a device: ML Kit's real
accuracy/confidence on handwritten pages and how the new language line renders.

### 2026-11-30 — on-device OCR debug APK published (pre-release)

`debug-2026-11-30-ondevice` (release id 463748099), pre-release, asset
`handwriting-to-text-0.1.0-debug-arm64-v8a.apk`: 46,519,518 bytes, sha256
`16dbd19c88a9e313df2c13fd3becfde60dc9212c4892c7d50bc7e8377b239a07`. Built locally with
`assembleDebug -PabiFilter=arm64-v8a`, badging `com.handwritingtotext` 0.1.0 (23),
`native-code: 'arm64-v8a'`, signed with the same debug key as the earlier debug release
(SHA-256 `9246af75…e2cd`), so it updates that install in place. Re-downloaded from the
release and the hash matched. `out/apk/publish-ondevice.mjs` recreates it; the notes say
what is new (offline OCR, merged Hindi + English, ` | ` row/column layout, four-rotation
retry). The shipped `v0.1.0` release and `debug-2026-11-30` were left untouched; the site
page still links the old build, which is as it was.

**Asset replaced** after the layout and rotation work: same tag, same name, new bytes —
46,519,518 bytes, sha256
`966b5656916648644fcfedd34c596b6346f6a40d389983e76d40c9e5da08f368`, same package/version
and the same debug key `9246af75…`, so it updates that install in place. Confirmed the new
dex contains `RotationPolicy`/`LayoutFormatter`/`postRotate`, re-downloaded the asset and the
hash matched.

**Replaced again** with the rotation fast path: same tag/name, 46,519,518 bytes, sha256
`f88ff47eea5215dc67f00d6d6ae56f55feeebc796f29b698cd9741d697e7f98d`; dex contains
`isConfident`/`FALLBACK_ROTATIONS`/`CONFIDENT_MIN_RATIO`, re-downloaded hash matched, notes
updated to describe the fast path.

### 2026-12-01 — golden page test for paragraph + table together

`GoldenPageTest` composes one whole page exactly as `MlKitOcrEngine` would receive it — two
`RecognizedBlock`s per recogniser, lines with boxes and elements — through `OcrPageMapper` and
`PageComposer`, and asserts the saved string. The page has two Hindi paragraphs, a 2-column
table (`Item | Qty`, `Pen | 3`, `Book | 1`) and an English paragraph, all on a 24 px line
height, so the paragraph threshold is 19.2 px. The table's rows sit 44 px apart — more than
the threshold — which pins down the rule that a multi-cell row never gets a blank line, while
the gap between the Hindi paragraphs (110 px) does produce one. One Hindi line (`कुल`) shares
its box with a Latin line that only the Latin model read (`500 rupees`), so the merger's
`fillGaps` folding runs for real: the saved line is `कुल 500 rupees`, and the Latin copy is
dropped instead of printed twice. Nothing is stubbed, so the merger, `fillGaps`,
`DevanagariText.normalize` and the layout are all exercised in one assertion. `:app:testDebugUnitTest` -> **143 tests, 0 failures**. README
updated; no code changed, so the published APK asset was left as it was.

### 2026-12-01 — paragraph breaks in the saved layout

`LayoutFormatter` produced rows and `" | "` cells but every break was a single `\n`, so a
multi-paragraph page looked like one block of lines. `toText` now inserts a blank line when

- the vertical gap between two single-cell rows is at least `PARAGRAPH_GAP` (0.8) x the
  page's median line height (median, so one big title cannot skew it), or
- the two rows are a new ML Kit block **of the same recogniser** (`OcrLine.block`).

`OcrLine` gained `block` (filled by `OcrPageMapper` from the block index) and `source`
(`SOURCE_LATIN`/`SOURCE_DEVANAGARI`, tagged in `ScriptMerger.mergeLines`). The two models
number blocks independently, so a cross-model block change is ignored; without that guard a
merged Hindi+English page would have gained blank lines between its own lines. Table rows
(multi-cell) never get blank lines, and box-less lines have no gap to compare, so they stay.

Tests: `LayoutFormatterTest` gained paragraph gap, normal spacing, block change, cross-source
block change and far-apart table rows; `OcrPageMapperTest` checks block indices survive the
mapping; `MergedScanPipelineTest` adds a saved page
`पहला पैराग्राफ\n\nदूसरा पैराग्राफ`. Two `ScriptMergerTest` fixtures used 80-170 px gaps between
adjacent lines (now a paragraph by definition); their tops were tightened to real line spacing
so the merge/layout expectations stayed the same. `:app:testDebugUnitTest` -> **142 tests, 0
failures**. README updated; APK rebuilt and the `debug-2026-11-30-ondevice` asset replaced.

### 2026-12-01 — fewer wrong readings: rotation stability and junk-line removal

Two ways the saved text was weaker than it could be, both fixed in pure Kotlin with tests:

- `RotationPolicy.bestOf` used to take the highest character score outright, so a tilted pass
  that happened to read two extra characters replaced a perfectly good upright reading with a
  misread. It now keeps the upright candidate unless another angle finds at least
  `ROTATION_IMPROVEMENT_CHARS` (8) more readable characters **and** `ROTATION_IMPROVEMENT_RATIO`
  (1.2x) more; when the upright pass is below `CONFIDENT_MIN_CHARACTERS` it is not trusted, so
  any better angle still wins. Ties and blank readings behave as before.
- `LayoutFormatter.toRows` now drops lines that hold no letter or digit at all, so the `| |` a
table gutter leaves behind, a lone `—·` or a page rule no longer becomes a saved line. Digits
and Devanagari count as text, so `१२३` and `कुल` survive.

Tests: 6 new cases (`RotationPolicyTest`: small-gain kept, clear-gain switched, short upright
loses, blank upright lets the tilt win; `LayoutFormatterTest`: punctuation-only line dropped,
digits/Devanagari kept). `:app:testDebugUnitTest` -> **135 tests, 0 failures**. README updated;
APK rebuilt and the `debug-2026-11-30-ondevice` asset replaced.

### 2026-12-01 — the recogniser-to-page mapping is a pure, tested function

Last untested step gone: the engine's own `Text`/`elements` → `OcrPage` conversion needed ML Kit
objects, so no unit test reached it. It is now `core/ocr/OcrPageMapper.toPage(blocks)` over plain
`RecognizedBlock`/`RecognizedLine`/`RecognizedElement`/`TextBox` data; a missing line or element
box still becomes a zero-sized box at (0, 0), which the merger already treats as "no geometry".
`MlKitOcrEngine.toPage` only copies ML Kit's fields into those types (`Rect.toTextBox`), keeping
`readPage` → `PageComposer` unchanged.

`test/.../core/ocr/OcrPageMapperTest` (7 cases, no Robolectric): line text and box survive;
elements become the line's words with their left/right in order; blocks and lines are flattened
in order; a box-less line/element gets no geometry and keeps its text; null/empty blocks are an
empty page; and one fake mixed page (Latin `कुल 500 rupees`, Devanagari `कुल`) mapped then
composed by `PageComposer` saves `कुल 500 rupees` with the `hi` hint. `:app:testDebugUnitTest` →
**129 tests, 0 failures**. APK rebuilt and the `debug-2026-11-30-ondevice` asset replaced
(sha256 `0c0fd6b4a9f6b7c187f613c2c3295482083330495215f4038940e64c24be6f4e`).

### 2026-11-30 — pipeline test for the saved text (no production change)

`ScriptMerger`/`DevanagariText` were tested on their own and the repositories with a fake that
returned a finished string, so nothing checked the text that actually reaches the database.
`core/ocr/PageComposer` is now the single composition step — `compose` (merge, trim, language
hint, null when nothing was read) and `require` (same, throwing `OcrEngineException` with
`NO_TEXT_MESSAGE`). `MlKitOcrEngine.readPage` calls `compose` and gives up with the same
constant; the fake calls `require`.

`test/.../data/repository/MergingOcrEngine.kt` is an `OcrEngine` queued with `(latin, deva)`
`OcrPage`s (lines **and** words with boxes) and composing them with `PageComposer` — the real
one, not a copy; `MergedScanPipelineTest` (Robolectric, in-memory Room) then asserts on
what `ScanRepository.recognize` and `BatchRepository.scanBatch` store: `Total 500 कुल` (Latin
words folded into a letter-split Hindi line) plus a Latin-only row below it, title/counts
built from that text, `hi` language hint and per-page `hi` detection, a split Hindi word saved
rejoined (`न म स ् त े` → `नमस्ते`), real words left alone (`हम ने कहा`), and both pages of a
batch keeping their own text/order/language, plus a page with nothing readable failing with
`PageComposer.NO_TEXT_MESSAGE` instead of saving blank text. What stays engine-side is only
the `Text`/`elements` → `OcrPage` mapping, which needs ML Kit objects a unit test cannot
build. `:app:testDebugUnitTest` → **122 tests, 0 failures**. APK rebuilt and the
`debug-2026-11-30-ondevice` asset replaced (sha256
`1bfe0f939765dd96e2b1a9b4878404a03b8cbb3e562f3fe2d30533a4660d674a`, re-download matched).

### 2026-11-30 — mixed-line OCR: word-level fill and Devanagari repair

Two accuracy gaps in the on-device path, both pure Kotlin and unit-tested:

- `ScriptMerger.fillGaps(latinLine, devanagariLine)`: a mostly-Hindi line comes back from the
  Devanagari model with its English words missing (or as junk), and the old line-level merge
  then threw the Latin line away because its box overlapped. Now `OcrLine` carries
  `words: List<OcrWord>` (from ML Kit's `line.elements`, left/right boxes) and the Latin
  words are folded into the Hindi line in x order where it has a gap; a word the Hindi line
  already covers (30% box overlap of the shorter word) is skipped, so a fully-read line is
  not duplicated, and a Hindi word the Latin model read as Latin junk is not added back.
- `DevanagariText.normalize`, two passes: first every matra/virama/nukta/joiner is put back
  on the character before it (`क ा म` → `का म`); then a line whose letters were all split
  apart is rejoined (`का म` → `काम`). The second pass is deliberately narrow — it only runs
  when **every** Devanagari token on the line is one letter plus marks (real Hindi words are
  two or more letters) **and** at least one token ends in a matra/virama (a bare-consonant
  line like `क ख ग`, or `क, ख, ग`, is a written list and stays). So `हम ने कहा`,
  `मेरा नाम राम है`, `क ख ग` and `क, ख, ग` are untouched, while `क ा म` → `काम`,
  `न म स ् त े` → `नमस्ते`, `र ु प य े` → `रुपये`. A line with a mix (e.g. `क ा म आज`) keeps
  its spaces on purpose. Whitespace runs collapse, blank lines drop, line breaks stay single.
  Applied to every line on the way out of `ScriptMerger.mergeLines`, so `|` layout keeps the
  repaired text.
- `ScriptMerger.fillGaps` skips a Latin word whose element has no bounding box
  (`right <= left`, which is how ML Kit reports left/right 0). Such a word cannot be placed,
  and sorting it by `left` used to put it at the start of the line — `Stray Total 500 कुल`
  instead of `Total 500 कुल`.
- `MlKitOcrEngine.toPage` fills `words` from `line.elements`; nothing else in the engine
  changed.

Verified: `:app:testDebugUnitTest` → **116 tests, 0 failures** (new: 7 merge/fill cases and
15 `DevanagariTextTest` cases; first-run failures were wrong expectations in the tests —
matra joining does not merge two letters, and a merge that keeps less than half the longer
single result still falls back, as the released app's guard demands). The box-less-word case
fails without the skip, so it guards the fix rather than describing existing behaviour. APK
rebuilt (46,519,518 B, sha256
`2b50a68aba62af05d0a122b769d46e28018d34829ad805cdba61bc08d4a42196`, replacing
`11445e02…`) and the `debug-2026-11-30-ondevice` asset replaced again; the re-download
matched. A plain GitHub download URL can briefly serve the previous bytes from an edge cache
— append a query string when checking a just-replaced asset. Not verifiable here: whether
real mixed pages now keep their English words (no device, no photos).

### 2026-11-30 — OCR moved on device (backend and apiBaseUrl removed)

Scanning no longer calls a server. `core/ocr/` holds the pipeline:

- `MlKitOcrEngine` runs both bundled models (`com.google.mlkit:text-recognition:16.0.1`
  and `text-recognition-devanagari:16.0.1`) on the same `InputImage`, clients created
  lazily, 60 s timeout per read; a page that fails both reads throws `OcrEngineException`.
- `ScriptMerger` (pure Kotlin, `ScriptMergerTest`) rebuilds the page the way the released
  app's `j3/j` did: Devanagari lines that contain Devanagari + Latin lines that contain
  none, dropped Latin copies overlapping a Devanagari line, sorted by top/left, accepted
  only when `merged * 2 >= max(latin, deva)`; otherwise the longer single result wins.
  `hintLanguage` gives `hi` when the page has Devanagari, else `en`. `mergeLines` returns
  the ordered lines so the layout step can see their boxes.
- `RotationPolicy` (pure Kotlin, `RotationPolicyTest`) picks the angle. Fast path: the page
  is read upright first and, when that reading is confident (`>= 8` readable characters and
  `>= 60%` of the visible characters), it is kept and nothing else is tried — one pass for a
  normal page instead of four. A weak upright reading tries `FALLBACK_ROTATIONS`
  (`90, 180, 270`) and the most readable reading wins, ties to the less rotated one (the
  released app's `j3/o.b` retry). `score` counts letters, digits **and combining marks** —
  matras are not letters, so counting only letters made every Hindi page look weak and
  always rotate. Worst case stays 4 rotations × 2 models.
- `LayoutFormatter` (pure Kotlin, `LayoutFormatterTest`) keeps the page's shape: lines whose
  vertical bands overlap by at least half the shorter height are one visual row, each row is
  ordered left to right, cells are joined with ` | ` and rows with a newline. A line with no
  box keeps its own row. This is the released app's prompt rule ("keep each row on its own
  line and separate that row's cells with \" | \"") applied to ML Kit's boxes, so tables and
  two-column pages no longer flatten into paragraphs.
- `ScanRepository`/`BatchRepository` take an `OcrEngine` and a `loadBitmap` seam; the batch
  reads one page at a time and keeps per-page text/language. `ImageEncoder` now returns a
  scaled `Bitmap` instead of base64.

Deleted: `core/network/` (Retrofit service, client, App Check, request/response models),
`core/device/DeviceIdStore`, `ApiContractTest`, the usage card and the PDF allowance call.
`build.gradle.kts` lost `-PapiBaseUrl`, `API_BASE_URL`, `HAS_GOOGLE_SERVICES`,
google-services, Retrofit/OkHttp and Firebase App Check; Gson stays for backups. Both
workflows lost the `apiBaseUrl` input and validation step; the release workflow only asks
for `abiFilter`, `tag`, `prerelease`.

Verified: `:app:testDebugUnitTest` → 90 tests, 0 failures (11 merge cases, 9 layout cases and
8 rotation cases, and the repository/batch tests cover the mixed page and the reader's
failure path instead of the old HTTP fakes);
`:app:assembleDebug -PabiFilter=arm64-v8a` → `app-debug.apk` 46,519,518 B (grew from ~30 MB
because both OCR models are bundled). Not verifiable here: real recognition quality, the
merge, the row/column layout on a photographed table, the rotation choice on real photos,
and whether ML Kit reads a rotated photo at all — no device.

### 2026-11-30 — the OCR backend host is not recoverable from this repo (checked)

Searched for the backend host so `apiBaseUrl` could be filled in. **It is not here, and the
distributed APK never had it:**

- `out/handwriting-ocr-0.1.0-mlkit-universal.apk` → `classes.dex` has no `cloudfunctions`,
  `firebaseapp`, `run.app`, `functions.net`, `onrender`, `herokuapp`, `workers.dev`,
  `execute-api` string, no `AIza…` API key, no `us-central1`/`asia-south1` region literal, no
  `X-Firebase-AppCheck` or `PROJECT_ID`/`BASE_URL` constant. The only non-Google URLs in it
  are `https://generativelanguage.googleapis.com/` (Gemini, set in `d3/f`), the ML Kit
  translate download hosts, issuetracker/gson links and `play.google.com`.
- `resources.arsc`, the extracted APK tree and the manifest carry no `https://` string, no
  `google_app_id`, no project id, no App Check meta-data. There is no `google-services.json`
  in the repo either.
- The six JSON endpoints the reconstruction models (`ocrScan`, `ocrStatus`, `batchScan`,
  `flipBookCreate`, `pdfExport`, `verifyPurchase`) appear **0 times** in that dex; they belong
  to the *other* build, the Play app `com.handwritingtotext.aitricker`, whose decompile
  `android-reference/README.md` says was exported to `Desktop/HandwritingOCR-Decompiled`
  (outside this repo; only 24 files were copied here and none contain a host).
- No host in any repo file or in git history (`git log -S` for `cloudfunctions`/`apiBaseUrl`
  finds only the placeholder plumbing and the App Check commit).

Consequence: `apiBaseUrl` has to come from outside the repo — the real backend, or the Play
app's traffic. The shipped `com.handwritingocr` APK does OCR on device (ML Kit) plus Gemini,
so it needs no host; only this reconstruction's `/ocrScan` path does.

### 2026-11-30 — release workflow takes the OCR backend host

`.github/workflows/release.yml` (**Android release APK**) is new. `.github/workflows/android.yml`
already had an `apiBaseUrl` input, but it only produced a CI artifact (needs a GitHub login,
zipped). The release workflow builds the APK with the host baked in and publishes it as a
release asset, so the downloaded file can scan.

Inputs: `apiBaseUrl` (required), `abiFilter` (`arm64-v8a` default, or `universal`), `tag`
(default `debug-latest`, created when missing), `prerelease` (default true). Steps: SDK
install, URL normalisation/validation (adds the trailing slash Retrofit needs, rejects
non-http(s) and any `example.com` host so a placeholder build cannot be published), unit
tests, `assembleDebug -PapiBaseUrl=… [-PabiFilter=…]`, stage as
`handwriting-to-text-0.1.0-debug[-<abi>].apk`, `gh release create/upload --clobber`, and the
SHA-256 goes to the job summary. `permissions: contents: write`; the host is not put in the
public notes.

The runner's debug key is cached (`android-debug-keystore-v1`) so successive CI builds update
in place; it still differs from the local machine's debug key, so a local debug build must be
uninstalled before installing a CI one.

Verified locally (Actions cannot run here): both workflow files parse (Bun YAML) and every
`run:` block passes `bash -n` (`out/apk/check-workflows.mjs`); the URL rules were exercised
(`https://api.myserver.in/ocr` → `…/ocr/` OK, `https://ocr.example.com/` rejected,
`ftp://host` rejected, `http://192.168.1.5:8080` OK); and
`assembleDebug -PapiBaseUrl=https://demo.example.org/ocr/ -PabiFilter=arm64-v8a` produced an
APK whose `BuildConfig.API_BASE_URL` is exactly that URL. Not verified: a real Actions run,
`gh release` behaviour on the runner, and the APK against a live backend (host still unknown).

### 2026-11-30 — debug APK published for phone testing

Built the `android/` reconstruction with the SDK in `out/tools/sdk`:
`./gradlew --no-daemon :app:assembleDebug` (3m 37s, needs `JAVA_HOME` and `local.properties`
with a forward-slash `sdk.dir`). Output: 79,760,003 bytes.

- Package `com.handwritingtotext`, `versionCode` 23, `versionName` 0.1.0, minSdk 24,
  targetSdk 35, `INTERNET` only (no CAMERA — capture goes through `ACTION_IMAGE_CAPTURE`).
- Signed with the machine's **Android debug key**
  (`SHA-256 9246af759dcdf471cc5952cc928867f37c57f4caa3b2709eede2b30677e6e2cd`), so only a build
  from this machine can update it. It installs **alongside** the released
  `com.handwritingocr` app.
- Published as a **pre-release** (not “latest”), leaving `v0.1.0` and the download page alone:
  tag `debug-2026-11-30`, release id `463695277`,
  `https://github.com/drnarayanbamania-del/img-2-txt-app/releases/download/debug-2026-11-30/handwriting-to-text-0.1.0-debug.apk`
- SHA-256 `0fa3b852a7ee088e1d1aebd1e19bdac25d1de4f7ebd057d6e5ff4fbf3c3c7143`; re-downloaded
  from the release and compared byte for byte (`200`, `application/vnd.android.package-archive`,
  identical).
- `out/apk/publish.mjs` (gitignored, run with `GH_TOKEN` from `git credential fill`) creates
  or reuses the release and uploads the asset.
- The build has the placeholder `apiBaseUrl`, so scanning cannot work; detection and
  translation are reachable through the **Paste text** editor, which is why that came first.
- `public/index.html` still links only the shipped `v0.1.0` builds.

**arm64-only variant, same release.** The universal debug APK packs four ABIs
(arm64 16.6 MB, armeabi-v7a 11.7 MB, x86 17.8 MB, x86_64 17.8 MB of `lib/`).
`app/build.gradle.kts` now reads `-PabiFilter=<abi>` and adds it to `ndk.abiFilters`
(nothing filtered when absent, so the default build is unchanged):
`./gradlew :app:assembleDebug -PabiFilter=arm64-v8a` → 30,137,356 bytes with only
`lib/arm64-v8a/` and `native-code: 'arm64-v8a'`.

| Asset | Size | SHA-256 |
|---|---|---|
| `handwriting-to-text-0.1.0-debug-arm64-v8a.apk` | 30,137,356 B | `6f11f609bcdf635028502931b715d036fdda1d62b753c0755830697cdb8cfa23` |
| `handwriting-to-text-0.1.0-debug.apk` | 79,760,003 B | `0fa3b852a7ee088e1d1aebd1e19bdac25d1de4f7ebd057d6e5ff4fbf3c3c7143` |

Both are attached to release `debug-2026-11-30` (id `463695277`) and the notes carry the
table; the arm64 asset was re-downloaded and compared byte for byte (`200`,
`application/vnd.android.package-archive`). Both APKs share the same package and debug
signature, so installing one over the other updates in place. Note that
`app/build/outputs/apk/debug/app-debug.apk` is overwritten by the filtered build, so copy a
variant out before building the other.

### 2026-11-30 — text can be typed or pasted into the editor

The OCR backend host is still unknown, so scanning cannot be tried on a phone and therefore
neither could detection or translation. Added a **Paste text** button next to Camera / Pick
pages:

- `HomeViewModel.startManualDraft(text)` opens the editor with no scan (`isDraftOpen`,
  `draftScanId = null`, language reset) and schedules identification.
- `editDraft` now debounces detection (400 ms, previous job cancelled) so typing or pasting
  updates "Detected language" and the suggested target live; blank text clears both.
- `HomeScreen`: the button prefills from `LocalClipboardManager` (user-initiated, so no
  automatic clipboard read); the editor card is shown when `isDraftOpen || draft.isNotBlank()`;
  Save and PDF are only shown for a draft that is a scan, and a note explains that pasted
  text has nothing to save. Copy / Share / Translate all work on it.
- No new unit tests: the change is UI plus a debounce around an already-tested repository
  call, and the view model has no fake-able collaborators (the repositories are concrete
  classes). `:app:compileDebugKotlin` and the existing 67-test suite pass.

Not verified without a device: the button and editor's behaviour/look, and the 400 ms
debounce feel while typing.

### 2026-11-30 — competitor listing checked, its features built into `android/`

Checked the Play listing the owner pointed at — **Handwriting to Text: AI OCR** by AiTricker,
package `com.handwritingtotext.aitricker` (same namespace as `android/`). Its advertised
features: camera/gallery capture, AI OCR, batch of up to 20 pages into one folder, PDF
export, on-device translation of 20+ languages, auto language detection, editable text,
trash with 30-day restore, JSON backup/restore, free/premium/pro one-time tiers.

Built into the `android/` reconstruction (the shipped `com.handwritingocr` dex still has no
source here, so nothing in this repo changes what the distributed APK does):

- camera capture through `FileProvider` and `ACTION_IMAGE_CAPTURE` (no CAMERA permission
  declared, so no runtime grant is needed), plus a multi-page photo picker;
- `BatchRepository` → one `batchScan` call, up to `MAX_PAGES = 20`, saved as one folder with
  `pageOrder` = pick order; unreadable pages are counted, a refused batch deletes its folder;
- editable recognised text (`ScanDao.updateText`) that refreshes title/word/char counts;
- on-device PDF export (`core/document/PdfExporter`, platform `PdfDocument`, A4, word wrap,
  continuation sheets, page numbers) for a scan or a whole folder, gated by `pdfExport`;
- trash restore plus a 30-day purge on launch (`ScanRepository.trashCutoff`);
- JSON backup/restore (`BackupRepository`, folders referenced by position, duplicates
  skipped by `(createdAt, title)`);
- copy/share of text and of exported files.

Not built: on-device translation, purchase verification, flip-book screens, language
picker, folder rename, cross-device sync.

**Toolchain now exists** (all gitignored): Android SDK command-line tools at
`out/tools/sdk` with `platforms;android-35`, `build-tools;35.0.0` (AGP also pulls 34.0.0 on
first build) and `platform-tools`; JDK 21 at `out/tools/jdk-21.0.5+11`.

```bash
cd android
export JAVA_HOME="$(cygpath -w "$PWD/../out/tools/jdk-21.0.5+11")"
./gradlew --no-daemon :app:testDebugUnitTest
```

- `local.properties` must carry `sdk.dir` with **forward slashes** (`cygpath -m`); a
  backslash path fails with `java.io.IOException: The filename, directory name, or volume
  label syntax is incorrect`.
- `:app:compileDebugKotlin` succeeds; the suite is 37 tests, all green. Two of the new
  tests first failed on wrong expectations (word/char counts of an edited string; a backup
  restored into the same DB is skipped as duplicate) — the tests were corrected, not the
  production code.
- First build downloads Gradle 8.9 + AGP and takes ~4 minutes; a full Robolectric run
  ~5 minutes, so run it in the background and poll the log.
- `batchScan`'s `pages[]`/`pageIndex` contract is taken from the decompiled models and is
  still unverified against a live backend.

### 2026-11-30 — APKs moved to GitHub Release

- Both builds uploaded to GitHub Release `v0.1.0` with real filenames and documented sizes/hashes; release notes carry the table and the signing-cert hash.
- `public/index.html`: both Download buttons now point at the release assets; each option shows its filename; ADB card uses `handwriting-ocr-0.1.0-mlkit-arm64-v8a.apk`; Verify card lists both files and links the release instead of catbox.
- Verified every release link end to end (headers, size, SHA-256).

### 2026-11-30 — page correctness pass

- ADB launch line used a package that does not exist (`com.handwritingtotext/...`); now `adb shell am start -W -n com.handwritingocr/.MainActivity`.
- The displayed phone URL and `public/qr-download.png` pointed at the **preview** domain; both now point at production. QR is 600×600, EC level M, margin 2, black on white, 4,568 bytes.
- Committed as `3186196` and pushed to `main`; production and preview redeployed and both verified byte-identical to the repo (`index.html` `44c2edcd…`, `qr-download.png` `9334ce63…`).

### 2026-11-30 — OCR layout decompiled (JDK 21 + jadx in `out/tools/`)

- Tooling now available without admin rights: Temurin JDK 21 and jadx 1.5.0 unpacked under `out/tools/` (gitignored); decompiled sources at `out/jadx-src/sources` (`java -cp out/tools/jadx/lib/jadx-1.5.0-all.jar jadx.cli.JadxCLI --no-res -d out/jadx-src <apk>`).
- On-device path (`j3/b` DynamicOcrEngine → `j3/o`): no key → `o`; key → `j3/d`, which tries Gemini and falls back to `o` when the reply is an error.
- `j3/o.e()` returns `Text.getText()` (flat) for the ENGLISH and HINDI branches; only the AUTO branch (`j3/j`) builds `PositionedLine`s from `textBlocks → lines → elements` boxes and runs `O2.AbstractC0427l0.b` (rows grouped by vertical mid-point, cells merged by x-gap ≤ max(width·0.02, 12), cells joined with `" | "`, rows with `\n`; requires ≥3 rows and ≥half with ≥2 cells, else null → flat fallback). Paragraph/blank-line structure is never produced.
- Gemini path (`j3/f`, `j3/g`) sends the prompt in `j3/f` (line breaks, `" | "` rows) and uses `OcrPayload.text` verbatim (only `title` is derived, edges trimmed) — no newline flattening there.
- Conclusion: the layout gap is in the on-device path, not in the Gemini reply parsing.

### 2026-12-01 — the pin-141279 builds are signed and installable

The two `out/*-pin141279-unsigned.apk` files were signed with a new local key, since the
v0.1.0 release keystore is not in the repo. Keystore `out/signing/ondevice.jks` (alias
`ondevice`, cert `1c195ad1…babed0f6`, RSA 2048, valid 10 000 days), re-sign steps in
`out/signing/NOTES.txt`; `out/` is gitignored, so neither is committed. Signed with
build-tools 34 `apksigner` (v2 + v3; v1 is off because minSdk 24 never needs it, and the
stale `META-INF/HANDWRIT.SF`/`.RSA` were dropped).

Produced `out/handwriting-ocr-0.1.0-mlkit-arm64-v8a-pin141279.apk`
(sha256 `ec06b26d7d2842c986a6f5f5fdf1fce1ba5b0ca82db7564b34fc04da794daa9a`) and
`out/handwriting-ocr-0.1.0-mlkit-universal-pin141279.apk` (sha256
`64cad016f5923e52e742a3d1ab69b11503eb9831f9c4dac618cef6b943e3e66b`). Checks:
`apksigner verify --verbose --print-certs` → v2 and v3 true, one signer with the new cert,
no scheme errors; `unzip -t` clean; `zipalign -c -p 4` and `-P 16 4` both pass (native libs
were already 4096-aligned by the patcher); PIN `141279` appears exactly once in `classes.dex`
and `246810` zero times in both builds. Nothing else in the APK changed.

Consequence to tell the user: the signature differs from the release key, so the old
`com.handwritingocr` install must be uninstalled before installing this one — its local scans
and settings go with it. No device was attached (`adb devices` empty), so installation and
the admin PIN were not exercised on a phone.

Published as a **separate pre-release**, `pin-141279-2026-12-01` (release id 464580611,
prerelease true, tag on `main`), keeping `v0.1.0` untouched:
`https://github.com/drnarayanbamania-del/img-2-txt-app/releases/tag/pin-141279-2026-12-01`.
Asset names carry the `-pin141279` suffix. Notes state the signature difference, the two
cert SHA-256s, that `INSTALL_FAILED_UPDATE_INCOMPATIBLE` is expected without an uninstall,
that uninstalling deletes local scans, and both sizes/hashes. Upload script:
`out/apk/upload-pin-release.sh` (gitignored, token from `git credential fill`); verified by
re-downloading both assets with a cache-buster and matching the GitHub API `digest`
(`ec06b26d…` arm64, `64cad016…` universal).

### 2026-11-30 — `scripts/patch-admin-pin.mjs` and unsigned `141279` builds

- `bun scripts/patch-admin-pin.mjs <apk> --to 141279 [--from 246810] [--out path]` replaces the 6-digit PIN in `classes.dex` (byte 4471038 in both release builds, single occurrence), recomputes the dex SHA-1 (offset 12, over bytes 32..end) and adler32 (offset 8, over bytes 12..end), and repacks the ZIP: every other entry's compressed bytes, CRC, name, time and attributes are copied verbatim, stored entries are aligned to 4 bytes (`.so` to 4096), and the data-descriptor flag is cleared.
- Produced `out/*-pin141279-unsigned.apk` for both `v0.1.0` builds (`out/` is gitignored): `unzip -t` clean, 487 / 482 other entries byte-identical after full extraction, new PIN present exactly once, old PIN gone, dex signature and checksum recomputed and valid. Universal `sha256 689e7f6fe14dd8bf066e0254d280f79540b6d8fb80023204113fa9a9ce030bef`, arm64 `sha256 2f6e3e210ad6bd95d6cd1271bf23e5071d2d609b3fa270d44e518c3ac9e9a0d0`.
- The script verifies the rebuilt ZIP in memory (entry metadata, raw bytes, alignment, dex round-trip) before writing, so a failed check leaves no file behind; it also refuses a compressed `resources.arsc` and ZIP64 inputs.
- The artifacts are **unsigned** and cannot install until signed with the release key (alias `handwriting`, cert `31223a27…a8acf7`) by a machine that has a JDK and Android build-tools; `versionCode` stays 23.

### 2026-11-30 — `scripts/update-release.mjs` for publishing a build

- One command rewrites the download page for a new release: `bun scripts/update-release.mjs <arm64.apk> <universal.apk> --version vX.Y.Z [--build N] [--html path] [--dry-run]`.
- It recomputes size and SHA-256 from the given files and updates `public/index.html`: version badge, both filenames (5 places each), the two byte/MB lines, both `sha256 …` spans plus their `data-copy`, the `releases/download/<tag>/…` hrefs, the release tag link and its label, and the ADB/`sha256sum` filenames in the install and verify cards.
- Guards: requires a ZIP header, refuses swapped arguments (the arm64 input must not contain `lib/armeabi-v7a/`), warns if the universal build has no v7a libs, and fails without writing if any expected markup pattern is missing. `--dry-run` prints the report and writes nothing.
- Published names are canonical (`handwriting-ocr-<version>-mlkit-arm64-v8a.apk`, `…-universal.apk`); upload the builds under those names or the page links will 404.
- Checked on a throwaway copy of the page (v0.1.0 → v0.2.0); `public/index.html` was deliberately left at `v0.1.0`.
- `--verify` reads the version, filenames, sizes, hashes and links off the page, downloads both release assets and compares the real byte count (and the displayed MB), the SHA-256, the copy-button hash and the release tag against the badge. It also fetches the deployed page and `qr-download.png` (`--url`, default production) and compares each byte for byte with the repo file, so a skipped or stale deploy shows up as a size/SHA-256 mismatch. `worker.js` is deliberately not compared: it is the Worker module, not a public asset, and the site always answers 404 for it. `--preview` points the deployed-file comparison at the preview environment (checked 2026-11-30: page and QR match), `--url` at any other deployment, and passing both is an error. In update mode both flags only warn that they are ignored, like `--version` in verify mode. It never writes, prints `ok`/`MISMATCH` per field, and exits 1 on any problem. Verified against the live `v0.1.0` assets and the live production page (all match) and against a local server serving tampered files, a stale page and a missing URL.

### 2026-11-30 — admin PIN change handed to an owner rebuild

- The distributed APK hardcodes the admin PIN `246810` in `classes.dex`; it lives at byte offset 4471038 of the universal build and is the only numeric constant the admin path reads (`unlockWithAdminPin`: `"Enter the admin PIN."` → PIN → `"Wrong PIN. Nothing was changed."`; the `"Enter the admin PIN first."` path reads the same constant).
- Nothing in this repo contains that PIN, and the APK cannot be re-signed here (no JDK, no `apksigner`/`zipalign`, no release keystore), so a byte patch would produce an uninstallable/foreign-key build.
- Decision: the owner rebuilds from the real app source with PIN `141279`. No APK is produced or uploaded from this workspace, and the page still points at `v0.1.0` until that new signed build exists.

## Open items / known issues

- **Play Billing is dead on a sideloaded APK.** The app declares `com.android.vending.BILLING` and ships Play Billing 7.1.1, which cannot work outside a Play install; the purchase path will fail for everyone using this download page.
- The release is created by hand after each app build — nothing in CI uploads assets yet, so a new version needs the same manual upload steps (and a fresh tag).
- The page's copy buttons rely on `navigator.clipboard` with an `execCommand` fallback; both paths need an actual device/browser check after any markup change.
- **`android/` cannot be built here** (no JDK, no Android SDK) and is not the shipped code, so changes to it are unverifiable and do not reach users.
- An EXIF-orientation change to `ImageEncoder.kt` was made on a guess (`3d08adc`) and reverted (`c293da0`) once the dex showed that module is not behind the APK.
- **Admin PIN `141279` is not in any shipped build yet.** The owner rebuilds it from the real source; existing installs keep `246810` until they update. When the new signed APKs arrive, `public/index.html` (filenames, SHA-256 lines, release links, version badge) and a new GitHub Release still have to be updated, and both Sites environments redeployed.

## Conventions

- Page copy is Hinglish (Roman Hindi + English technical terms); keep that tone in edits.
- The page is one self-contained `public/index.html` with inline CSS — no build step, no framework.
- Verify page changes by fetching the live URL and comparing SHA-256 against the repo files; verify download links by re-downloading and hashing.
