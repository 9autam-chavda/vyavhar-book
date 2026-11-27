# Vyavhar Book

Vyavhar Book is an Android ledger app for keeping track of events, people, and related transactions. It includes Gujarati and Hindi translations, local Room storage, and data export and backup utilities.

## Build

Open this project in Android Studio, or run the debug build from the project root:

```shell
./gradlew assembleDebug
```

On Windows, use `gradlew.bat assembleDebug`.

The project uses Android Gradle Plugin with Gradle Wrapper. Android SDK configuration is local to each machine and is intentionally not committed.

## Project structure

- `app/src/main/java` — application data, UI, and utility code
- `app/src/main/res` — layouts, themes, icons, and localized strings
- `app/src/test` — local unit tests
- `app/src/androidTest` — instrumented tests

## Privacy and notices

See [PRIVACY_POLICY.md](PRIVACY_POLICY.md), [GOOGLE_PLAY_DATA_SAFETY_REPORT.md](GOOGLE_PLAY_DATA_SAFETY_REPORT.md), [PRIVACY_SECURITY_AUDIT.md](PRIVACY_SECURITY_AUDIT.md), and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for the project’s policy and dependency notes.
