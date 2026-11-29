# Handwriting to Text — reconstructed Android app

A clean-room Kotlin project that rebuilds the released app (`com.handwritingtotext`,
v0.1.0 build 23) from the field names, endpoints and database schema recovered in
`../android-reference/`. The obfuscated decompiled code was **not** copied: every class
here is written against the API and schema the released build used.

## Status

Implemented, matching the released app's data model:

- the six JSON endpoints (`ocrScan`, `ocrStatus`, `batchScan`, `flipBookCreate`,
  `pdfExport`, `verifyPurchase`) with their request/response models and field names;
- the Room database `handwriting_scans.db` at schema version 5 with the four migrations
  and both tables (`scans`, `folders`), including soft delete and restore;
- OCR of a picked image: downscale, base64 JPEG, `ocrScan`, save the scan with word
  and character counts;
- Compose home screen: tier/usage card, image picker, recognised text, saved scans;
- Firebase App Check (`X-Firebase-AppCheck`) so the real backend accepts requests.

Not implemented yet: camera capture, batch/flip-book screens, PDF export, purchase
verification, sync/upload of folders, Hindi locale switching in the UI.

## Building

Requires JDK 17 and Android SDK 35 (Android Studio Ladybug or newer).

```bash
# The backend host cannot be recovered from the decompiled app, so pass it in:
./gradlew assembleDebug -PapiBaseUrl=https://your-ocr-host/
```

Without `apiBaseUrl` the build still configures, but points at a placeholder host and
the app shows a warning on the home screen.

The Gradle wrapper is committed (`gradlew`, `gradlew.bat`, `gradle/wrapper/`), pinned to
Gradle 8.9 — the minimum for AGP 8.7.3. On Windows use `gradlew.bat assembleDebug`.

Note: the wrapper scripts and jar have never been executed here, because this machine
has no JDK. The first real build needs JDK 17 and the Android SDK on `PATH` or via
`local.properties` (`sdk.dir=...`).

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
