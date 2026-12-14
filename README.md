# Easy Clean / إيزي كلين

A small Android tool that actually does what it says: storage cleanup, duplicate detection,
file grouping, battery usage, permission review and a **limited** security check.

- Kotlin, `minSdk 24`, `targetSdk 34`, no third-party libraries
- No internet permission, no ads, no tracking
- Arabic (RTL) and English UI, dark and light themes
- Nothing works with hardware buttons — everything is touch

## What each screen really does

| Screen | Real source of data | Honest limit |
| --- | --- | --- |
| Storage cleanup | walks shared storage, classifies temp files, thumbnails, empty files, empty folders and old APKs, lists the 20 biggest files | Android does not let an app clear **other apps'** cache without root; those sizes are shown read-only with a link to that app's settings |
| Duplicate files | size match → 32 KB head hash → full SHA-256 | only exact byte-for-byte matches are listed |
| Files by type | the same storage walk, grouped by extension | — |
| Battery | `BatteryManager` for level/temperature, `UsageStatsManager` for foreground time per app | foreground time is not a milliamp reading; that is not available to normal apps |
| Permissions | `PackageManager` dangerous permissions that are actually granted | — |
| Security check | apps installed outside a known store, APK files on storage (installed or not), apps holding 5+ dangerous permissions | **not an antivirus**: no signature database, no code inspection |

## Build

```bash
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

CI builds the APK and runs it on an Android emulator; screenshots and logcat land in `ci/`.

Telegram channel: <https://t.me/Easycash26> (single place: `Links.kt`).
