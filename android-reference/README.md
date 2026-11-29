# Handwriting to Text — decompiled reference

**This is not a buildable Android project.** It is a read-only archive of the app's
decompiled code, kept so the source is not lost. Do not add Gradle files or treat it
as a starting point for builds.

## Provenance

JADX 1.5.7 output from the release APK of `com.handwritingtotext` (v0.1.0, build 23,
`base.apk`), exported to `Desktop/HandwritingOCR-Decompiled`. The 24 files here are the
app's own package (`com.handwritingtotext.aitricker`), copied verbatim:

```
com/handwritingtotext/aitricker/
  HandwritingApp.java, MainActivity.java
  core/network/            OcrApiService + request/response models
  data/db/                 Room entities, DAOs, repositories, AppDatabase
```

Removed as generated code (recreated by Room/Dagger at build time):
`AppDatabase_Impl`, `FolderDao_Impl`, `ScanDao_Impl`, `FolderRepository_Factory`,
`ScanRepository_Factory`.

## Why there is no project around it

1. **No resources.** The decompile produced an empty `resources/` directory: no `res/`
   (layouts, strings, themes, drawables) and no `AndroidManifest.xml`.
2. **The code is obfuscated.** These files depend on R8-renamed classes in `defpackage`
   (5,185 classes; `MainActivity` alone imports 49 of them). Without that blob nothing
   in this directory compiles.
3. **Decompilation is incomplete.** 27 of the original 29 files carry
   `JADX ERROR: KotlinMetadataDecompile`; the Kotlin metadata could not be read, so
   names, nullability and some bodies are lost.
4. **Unverified.** No reconstruction here has ever been compiled — the machine used had
   no JDK, Gradle or Android SDK.

## What this is good for

- Reading the app's data model, API surface and Room schema (`OcrRequest`,
  `ScanEntity`, `ScanRepository`, ...).
- Rebuilding the app as a fresh clean-room project if desired.

The APK and its split APKs remain the authoritative artifact; the download page links
the installable builds.
