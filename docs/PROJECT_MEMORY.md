# img-2-txt-app — Persistent Project Memory

**Repository:** `drnarayanbamania-del/img-2-txt-app`  
**Default branch:** `main`  
**Last updated:** 5 December 2026

## Purpose
Android app for converting photographed/scanned handwriting and printed content into editable text, including Hindi/Devanagari and English recognition, page composition, batch scanning, translation, folders, PDF export, and subscription-gated Pro features.

## Critical handover: previously fixed phone launch crash
The owner explicitly corrected the project history in the ChatGPT session on 5 December 2026:
- The Android phone had already been connected through ADB in the earlier work session.
- The app had shown an `app keeps stopping` / launch-crash problem.
- The earlier diagnosis/fix was recorded in conversation as handling a nullable `pendingClaim` value (the crash path involved `pendingClaim: null`).
- A rebuilt APK was installed on the phone.
- The owner then confirmed that the app opened successfully.

**Evidence classification:** owner-confirmed historical outcome, recovered from prior conversation context. The exact crash stack trace, exact source diff, exact fix commit SHA, APK checksum, and device model are not established by the GitHub commit search performed on 5 December 2026. Do not invent them.

## Historical phone fix vs current Build Hub artifact
Build Hub run [#47500177865](https://github.com/drnarayanbamania-del/Narayan-Build-Hub/actions/runs/47500177865) produced artifact [#15924621193](https://github.com/drnarayanbamania-del/Narayan-Build-Hub/actions/runs/47500177865/artifacts/15924621193) for this repository's `main` branch on 5 December 2026. The APK archive was inspected and contained AndroidManifest.xml, classes.dex, and resources.arsc.

That inspection proves an APK archive was produced. It does **not** prove that this particular Build Hub artifact was installed on the phone or passed a fresh physical-device launch test. Do not confuse this newer build with the earlier owner-confirmed phone fix.

## Recent repository history
Latest observed main commit:
- `885f96ddd6205a86052add9942792760cde99620` — Add Android build caller using Narayan Build Hub (3 December 2026).

Consult current Git history and source before changing OCR, layout, rotation, subscription, or CI behaviour.

## Working rules for future agents
1. Read this file and `AGENTS.md` before changing code.
2. Inspect current source, workflows, git history, and tests; this note is a handover, not a substitute for verification.
3. Preserve existing features and UI unless the owner explicitly requests a change.
4. Do not repeat a previously completed phone test as though it never happened. Do not claim a new APK was tested without fresh evidence.
5. Keep owner-confirmed historical facts separate from GitHub-verified facts and current test results.
6. Record each meaningful session in `docs/SESSION_LOG.md` with date, scope, changes, evidence, and pending work.
7. Never invent commit hashes, stack traces, device details, APK links, or test outcomes.
