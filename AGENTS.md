# Agent Instructions — img-2-txt-app

Before work, read [Project Memory](docs/PROJECT_MEMORY.md) and inspect current source, workflows, and tests.

- Preserve existing app features and UI unless the owner explicitly authorizes changes.
- Distinguish historical owner-confirmed device results from fresh test evidence.
- The owner previously confirmed that a launch crash involving a null `pendingClaim` path was fixed, the APK reinstalled, and the app opened successfully. Do not repeat that work blindly; inspect current code/history first.
- A later Build Hub artifact archive inspection is not proof of a fresh phone installation or launch test.
- Do not fabricate crash logs, commit IDs, APK checksums, or physical-device results.
- Update `docs/PROJECT_MEMORY.md` and `docs/SESSION_LOG.md` after material changes.
- Do not commit secrets, signing keys, keystores, or credentials.
