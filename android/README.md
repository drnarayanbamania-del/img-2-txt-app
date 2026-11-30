# Handwriting to Text — reconstructed Android app

A clean-room Kotlin project that rebuilds the released app (`com.handwritingtotext`,
v0.1.0 build 23) from the field names, endpoints and database schema recovered in
`../android-reference/`. The obfuscated decompiled code was **not** copied: every class
here is written against the API and schema the released build used.

## Status

Implemented, matching the released app's data model:

- the six JSON endpoints (`ocrScan`, `ocrStatus`, `batchScan`, `flipBookCreate`,
  `pdfExport`, `verifyPurchase`) with their request/response models and field names;
- the Room database `handwriting_scans.db` at schema version 6 — the released build's
  migrations 1→5 plus 5→6 which adds `scans.detectedLanguage` — with both tables (`scans`,
  `folders`), soft delete and restore;
- OCR of a picked image: downscale, base64 JPEG, `ocrScan`, save the scan with word
  and character counts;
- camera capture (`ACTION_IMAGE_CAPTURE` through a FileProvider) and a multi-page
  picker, both feeding the same pipeline;
- batch scan of up to 20 pages in one `batchScan` call, saved as one folder in pick
  order, with unreadable pages reported instead of failing the batch;
- an editor for the recognised text that saves the edit and refreshes title and counts,
  plus a **Paste text** action that opens the same editor on typed/pasted text (prefilled
  from the clipboard) so detection and translation can be tried without a scan or backend;
  identification runs while you type (400 ms debounce), and such a draft has no scan to save;
- copy and share of the text, plus an on-device PDF export (single scan or whole
  folder) gated by the server's `pdfExport` allowance;
- on-device translation via ML Kit (`com.google.mlkit:translate`): 25 languages in a
  picker, the language pair's model downloads once (about 30 MB, needs internet that once)
  and translates offline afterwards, with copy/share of the result;
- language identification via ML Kit (`com.google.mlkit:language-id`, bundled, ~900 KB):
  every saved page — single scans and each batch page — stores the language detected from
  its own text in `scans.detectedLanguage`, which scans and folder summaries show; the
  editor shows it as "Detected language", uses it as the translation source and preselects
  the picker (Hindi when the text is not Hindi); detection failure falls back to the OCR
  service's language and never blocks a save;
- trash with restore, deleted scans and folders purged after 30 days;
- JSON backup and restore of every scan and folder;
- Compose home screen: tier/usage card, folders, scans, trash, backup buttons;
- Firebase App Check (`X-Firebase-AppCheck`) so the real backend accepts requests.

Not implemented yet: purchase verification, flip-book screens, an OCR language picker in
the UI, folder renaming, sync/upload to another device.

## Building

Requires JDK 17 and Android SDK 35 (Android Studio Ladybug or newer).

```bash
# The backend host cannot be recovered from the decompiled app, so pass it in:
./gradlew assembleDebug -PapiBaseUrl=https://your-ocr-host/

# A debug build packs every ABI (~76 MB); limit it to one slice for a smaller APK:
./gradlew assembleDebug -PabiFilter=arm64-v8a
```

`-PabiFilter` filters `ndk.abiFilters`; without it nothing is filtered. It also replaces
`app/build/outputs/apk/debug/app-debug.apk`, so copy each variant out if you need both.

Without `apiBaseUrl` the build still configures, but points at a placeholder host and
the app shows a warning on the home screen.

The Gradle wrapper is committed (`gradlew`, `gradlew.bat`, `gradle/wrapper/`), pinned to
Gradle 8.9 — the minimum for AGP 8.7.3. On Windows use `gradlew.bat assembleDebug`.

Note: the wrapper scripts and jar have never been executed here, because this machine
has no JDK. The first real build needs JDK 17 and the Android SDK on `PATH` or via
`local.properties` (`sdk.dir=...`).

## Publishing a scanning build (GitHub Actions)

`.github/workflows/release.yml` — workflow **Android release APK**, run via
`workflow_dispatch` — bakes the OCR backend host into the APK and attaches it to a release,
so a downloaded file can actually scan:

| Input | Effect |
|---|---|
| `apiBaseUrl` | **required**; normalised to end with `/`; rejected when it is not `http(s)://` or is still the `ocr.example.com` placeholder |
| `abiFilter` | `arm64-v8a` (small download) or `universal` |
| `tag` | release to attach to, default `debug-latest`, created when missing |
| `prerelease` | mark that release as a pre-release |

It runs the unit tests, builds `assembleDebug -PapiBaseUrl=… [-PabiFilter=…]`, uploads
`handwriting-to-text-0.1.0-debug[-<abi>].apk` with `--clobber`, and prints the download URL
and SHA-256 (also in the job summary). The host is not written into the public release notes.

The CI build is signed with the runner's **debug key**, which is cached (`android-debug-keystore-v1`)
so later CI builds update in place — but it differs from a locally built debug APK's key, so
uninstall one before installing the other. `android.yml` also accepts `apiBaseUrl` and uploads
a CI artifact, which is handy but needs a GitHub login to download.

## App Check (required by the real backend)

The released backend answers `403 {"success":false,"error":"Unauthorized"}` unless a
request carries an `X-Firebase-AppCheck` token. `core/network/AppCheck.kt` installs the
provider and `AppCheckInterceptor` adds the header.

It stays inactive until a Firebase config exists:

1. In the Firebase project that owns the backend, open **App Check → Apps** and register
   the Android app `com.handwritingtotext` with the Play Integrity provider.
2. Download `google-services.json` and place it at `app/google-services.json`. The Google
   Services plugin is applied only when that file is present, so a checkout without it
   still builds and simply sends no token.
3. Release builds use Play Integrity. A **sideloaded debug** build cannot pass Play
   Integrity, so it uses the App Check debug provider: run the app once and read the
   debug secret from logcat (`adb logcat | grep -i "app check"`), then add it under
   **App Check → Apps → Manage debug tokens**.

Until the secret is allow-listed, OCR calls fail with the backend's `Unauthorized` error.

## Layout

```
app/src/main/java/com/handwritingtotext/aitricker/
  HandwritingApp.kt, AppContainer.kt   application + manual dependency graph
  core/network/                        Retrofit service, client, models
  core/device/, core/image/            device UUID, image downscale + base64
  data/db/                             Room entities, DAOs, database, migrations
  data/repository/                     OCR pipeline and folder CRUD
  ui/                                  MainActivity, HomeScreen, HomeViewModel
```
