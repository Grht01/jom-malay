# Jom Malay

An offline Android app for learning Bahasa Melayu as it is spoken in Malaysia. Lessons are taught in English, with Bangla translations.

The app needs no account, shows no ads and does not ask for internet access.

## Status

The project is built in seven phases. [docs/PLAN.md](docs/PLAN.md) has the full plan.

| Phase | Status |
| --- | --- |
| 1. Planning | Done |
| 2. Project setup, theme and navigation | Done |
| 3. Screens | Next |
| 4. Database, lessons, exercises, speech and progress | To do |
| 5. Learning content (74 lessons) | To do |
| 6. Testing | To do |
| 7. Signed release | To do |

## Get the app

Every push builds a test APK on GitHub. [docs/INSTALL.md](docs/INSTALL.md) explains how to download it and install it on a phone with Android 12 or newer.

The [screenshots branch](https://github.com/Grht01/jom-malay/tree/screenshots) shows how the newest version looks.

## Build it yourself

You need JDK 17 and the Android SDK. Android Studio includes both.

```
./gradlew assembleDebug               # build the test APK
./gradlew testDebugUnitTest lintDebug # unit tests and lint
./gradlew connectedDebugAndroidTest   # tests on a connected phone or emulator
```

The APK is written to `app/build/outputs/apk/debug/`.

## How the code is organized

| Folder | What is in it |
| --- | --- |
| `app/src/main/java/.../data` | Storage: settings now, the database from Phase 4 |
| `app/src/main/java/.../domain` | Plain Kotlin models and rules |
| `app/src/main/java/.../presentation` | Theme, navigation, shared components and screens |
| `scripts` | Offline check, icon tools |
| `config` | Shared debug signing key (not secret, debug builds only) |

To sign release builds, follow [docs/SIGNING.md](docs/SIGNING.md).

## License

The code is under the [MIT License](LICENSE). The Nunito and Hind Siliguri fonts use the SIL Open Font License, and the navigation icons come from Google's Material Symbols under Apache 2.0. Their license texts are in [licenses](licenses).
