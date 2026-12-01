# Handwriting to Text — reconstructed Android app

A clean-room Kotlin project that rebuilds the released app (`com.handwritingtotext`,
v0.1.0 build 23) from the field names, endpoints and database schema recovered in
`../android-reference/`. The obfuscated decompiled code was **not** copied: every class
here is written against the API and schema the released build used.

OCR runs **on the device**. The released build read pages with ML Kit and the JSON
endpoints (`ocrScan`, `ocrStatus`, …) belong to a different build whose host is not
recoverable, so this app uses the same on-device approach instead of a backend: the Latin
and Devanagari models run on every page and their results are merged, which is how a page
that mixes Hindi and English keeps both scripts. Nothing is uploaded.

## Status

Implemented, matching the released app's data model:

- the Room database `handwriting_scans.db` at schema version 6 — the released build's
  migrations 1→5 plus 5→6 which adds `scans.detectedLanguage` — with both tables (`scans`,
  `folders`), soft delete and restore;
- on-device OCR of a picked image: downscale, bundled ML Kit Latin + Devanagari
  (`text-recognition`, `text-recognition-devanagari` 16.0.1), per-page merge of the two
  results (Devanagari lines from one, Latin from the other, with the released app's
  `merged * 2 >= max(...)` guard), then save the scan with word and character counts and its
  language hint (`hi` when the page has Devanagari, else `en`);
- mixed lines keep both halves: when a mostly-Hindi line comes back from the Devanagari
  model with its English words missing, the Latin model's words are folded into the gaps of
  that line by their boxes (`ScriptMerger.fillGaps`), so "Total 500 कुल" survives instead of
  losing one side; words the Hindi line already covers are not added twice;
- Devanagari output is repaired (`DevanagariText`): a matra or virama the model split off
  its consonant is put back, and a word the model split into separate letters ("क ा म") is
  rejoined — but only when **every** Devanagari token on that line is a single letter and at
  least one ends in a matra/virama, so real words ("हम ने कहा") and lists ("क ख ग",
  "क, ख, ग") are left exactly as recognised;
- a photo taken at any angle still works, without slowing every page: the page is read
  upright first and kept when that reading is confident (enough letters/marks, mostly text);
  only a weak upright reading tries 90°, 180° and 270°, and the best of those wins
  (`RotationPolicy`). A normal page costs one pass, a sideways one four;
- the page's layout is kept: lines that sit on the same visual row stay on one output line
  with their cells separated by ` | `, in left-to-right order (`LayoutFormatter`), so a table
  or a two-column page reads row by row instead of collapsing into a paragraph; the row text
  itself is never rewritten;
- camera capture (`ACTION_IMAGE_CAPTURE` through a FileProvider) and a multi-page
  picker, both feeding the same pipeline;
- batch scan of up to 5 pages on the free plan (20 with Pro), read one page at a time on
  device and saved as one folder in pick order, with unreadable pages reported instead of
  failing the batch;
- an editor for the recognised text that saves the edit and refreshes title and counts,
  plus a **Paste text** action that opens the same editor on typed/pasted text (prefilled
  from the clipboard) so detection and translation can be tried without a photo;
  identification runs while you type (400 ms debounce), and such a draft has no scan to save;
- copy and share of the text, plus an on-device PDF export (a single scan for free, a whole
  folder with Pro), with no server allowance;
- a **monthly Pro subscription (Rs 350)** that a sideloaded APK can actually sell
  (`core/subscription/` + `server/`): Play Billing needs a Play install, so payment is UPI.
  The buyer pays the owner's UPI ID through a `upi://pay` link (`UpiLink`) and submits the UPI
  reference (UTR); the verifier service records the claim, the owner approves the payment,
  and the service returns an ECDSA P-256 signed token with start/expiry dates. The app
  verifies that signature offline (`SubscriptionVerifier`), keeps the token, and gates every
  Pro feature on the signed expiry (`SubscriptionState.isProAt`), so an expired subscription
  closes by itself, a refresh that cannot reach the server keeps the last verified plan, and
  an edited token (a longer expiry) is rejected — no local setting can unlock Pro. Renewals
  are monthly and can be cancelled (access continues to the expiry); `ProPolicy` holds the
  limits (free: 5 pages per batch and single-scan PDF; Pro: 20 pages and folder PDF);
- a small verifier service (`server/`, deployed with Sites + D1): `POST /api/claim`,
  `GET /api/subscription`, `POST /api/subscription/cancel` and admin-only
  `/api/admin/{pending,approve,reject}`. It signs tokens with `SIGNING_KEY_PKCS8` and guards
  approvals with `ADMIN_KEY` (both Sites secrets); UPI ID, price and its URL reach the app as
  `-PproUpiId`, `-PproPriceInr`, `-PproApiBaseUrl` → `BuildConfig.PRO_UPI_ID` /
  `PRO_PRICE_INR` / `PRO_API_BASE_URL`;
- on-device translation via ML Kit (`com.google.mlkit:translate`): 25 languages in a
  picker, the language pair's model downloads once (about 30 MB, needs internet that once)
  and translates offline afterwards, with copy/share of the result;
- language identification via ML Kit (`com.google.mlkit:language-id`, bundled, ~900 KB):
  every saved page — single scans and each batch page — stores the language detected from
  its own text in `scans.detectedLanguage`, which scans and folder summaries show; the
  editor shows it as "Detected language", uses it as the translation source and preselects
  the picker (Hindi when the text is not Hindi); detection failure never blocks a save;
- trash with restore, deleted scans and folders purged after 30 days;
- JSON backup and restore of every scan and folder;
- Compose home screen: on-device note, folders, scans, trash, backup buttons.

Not implemented yet: Play purchase verification (Play Billing cannot run on a sideloaded
APK, which is why Pro is sold over UPI), flip-book screens, an OCR language picker in the UI,
folder renaming, sync/upload to another device. The subscription is server-verified; the
honest limits are that a determined user can still patch the APK itself (the token check is
in the client) and that the UPI reference is confirmed by the owner rather than by a bank API.
The verifier's production URL (`https://bamania-s-writing-to-text-pro-verifier-37xk54.freebuff.site`)
is the build default; `-PproApiBaseUrl=…` points a build at the preview instead.

## Building

Requires JDK 17 and Android SDK 35 (Android Studio Ladybug or newer). No backend host and no
Firebase config are needed, and the build works with no properties at all.

```bash
./gradlew assembleDebug

# A debug build packs every ABI; limit it to one slice for a smaller APK:
./gradlew assembleDebug -PabiFilter=arm64-v8a
```

`-PabiFilter` filters `ndk.abiFilters`; without it nothing is filtered. It also replaces
`app/build/outputs/apk/debug/app-debug.apk`, so copy each variant out if you need both.

A build that should actually sell Pro passes the owner's values, which become
`BuildConfig.PRO_UPI_ID` / `BuildConfig.PRO_PRICE_INR`:

```bash
./gradlew assembleDebug -PproUpiId=owner@okaxis -PproPriceInr=149
```

Both are optional. Without `-PproUpiId` the placeholder `SET-YOUR-UPI-ID@bank` is compiled in
and `ProPurchaseRepository.upiConfigured` is false, so the Pro card hides the UPI buttons and
only the admin PIN unlocks Pro. `-PproPriceInr` defaults to `149`.

The Gradle wrapper is committed (`gradlew`, `gradlew.bat`, `gradle/wrapper/`), pinned to
Gradle 8.9 — the minimum for AGP 8.7.3. On Windows use `gradlew.bat assembleDebug`.

## Tests

`./gradlew testDebugUnitTest` runs 181 unit tests. The OCR engine itself is behind
`OcrEngine`, so everything above it (repositories, batch) is tested with fakes; the merge
rule, the word-level gap filling, the Devanagari repair, the row/column layout, the rotation
choice and the recogniser-to-page mapping have their own pure JVM tests in
`ScriptMergerTest`, `DevanagariTextTest`, `LayoutFormatterTest`, `RotationPolicyTest` and
`OcrPageMapperTest`. `GoldenPageTest` is the end-to-end one: a whole page as the recognisers
return it (two Hindi paragraphs — one with a line only the Latin model read half of — a
2-column table and an English paragraph) goes through the mapper and `PageComposer`, and the
composed text is asserted exactly, so the paragraph, table and English-word folding rules are
checked together.

Three robustness rules sit in those pure pieces: a tilted reading only replaces the upright one
when it finds at least 8 more readable characters and 20% more again (a sideways pass that
adds a stray letter is a misread, not more text); lines with no letter or digit at all —
`| |`, `— ·` — are dropped instead of being saved as text; and a paragraph break (a vertical
gap of at least 0.8 of the usual line height, or a new ML Kit block inside one recogniser)
becomes a blank line, while table rows always stay one line each. Block numbers are compared
only within one recogniser, because the Latin and Devanagari models number their blocks
independently.

`MergedScanPipelineTest` closes the gap between those pieces and the database: its reader
(`MergingOcrEngine`) is handed a page as ML Kit describes it — lines and words with boxes,
Hindi and English mixed — and composes it with `PageComposer`, the same object
`MlKitOcrEngine` calls, so the merge, the trim and the language hint are one implementation
and the assertions are on the text `ScanRepository` and `BatchRepository` actually save,
together with the stored title, counts, language hint and per-page detection.

What ML Kit returns is turned into `OcrPage` by `OcrPageMapper`, a pure function over
`RecognizedBlock`/`RecognizedLine`/`RecognizedElement`/`TextBox`. `OcrPageMapperTest` feeds it
hand-written blocks and elements (mixed Hindi+English, missing boxes, several blocks), asserts
the lines and words it produces, and runs one mapped fake page through `PageComposer` — so the
engine's last step is covered too; `MlKitOcrEngine` only copies the ML Kit objects' fields
into those plain types.

## Publishing a scanning build (GitHub Actions)

`.github/workflows/release.yml` — workflow **Android release APK**, run via
`workflow_dispatch` — builds the APK and attaches it to a release:

| Input | Effect |
|---|---|
| `abiFilter` | `arm64-v8a` (small download) or `universal` |
| `tag` | release to attach to, default `debug-latest`, created when missing |
| `prerelease` | mark that release as a pre-release |
| `proUpiId` | UPI ID compiled into `BuildConfig.PRO_UPI_ID`; the default placeholder hides the Pro pay buttons |
| `proPriceInr` | Pro price in rupees (e.g. `149`, `99.50`) compiled into `BuildConfig.PRO_PRICE_INR`, default `149` |

It checks the Pro inputs (a price that cannot go into a UPI link fails before the build, and
the job summary says whether the APK will show a pay button), runs the unit tests with the
same `-PproUpiId`/`-PproPriceInr`, builds `assembleDebug [-PabiFilter=…]`, uploads
`handwriting-to-text-0.1.0-debug[-<abi>].apk` with `--clobber`, and prints the download URL
and SHA-256 (also in the job summary). Scanning works in any build, because the models ship
inside the APK.

The CI build is signed with the runner's **debug key**, which is cached (`android-debug-keystore-v1`)
so later CI builds update in place — but it differs from a locally built debug APK's key, so
uninstall one before installing the other. `android.yml` builds and tests on every push and
uploads a CI artifact, which needs a GitHub login to download.

## Layout

```
app/src/main/java/com/handwritingtotext/aitricker/
  HandwritingApp.kt, AppContainer.kt   application + manual dependency graph
  core/ocr/                            ML Kit engine, script merger, layout, rotation policy
  core/image/                          image downscale to a Bitmap
  data/db/                             Room entities, DAOs, database, migrations
  data/repository/                     scan pipeline, folders, backup, translation
  ui/                                  MainActivity, HomeScreen, HomeViewModel
```
