# Jom Malay

An offline Android app for learning Bahasa Melayu as it is spoken in Malaysia. Lessons are taught in English, with Bangla translations.

The app needs no account, shows no ads and does not ask for internet access.

## What is inside

- 74 short lessons in three levels, from first greetings to formal letters and short reading texts
- 418 words with pronunciation, English and Bangla meanings and an example sentence each
- 32 conversations, both everyday and formal
- Seven ways to practice: flashcards, multiple choice, matching, sentence building, fill in the blank, listening and translation
- XP, levels, streaks, a daily challenge, ten badges and real statistics
- Light and dark themes, a tablet layout and local reminders

Listening uses the phone's own Malay voice. Without one, listening questions become reading questions, so every lesson can still be finished.

## Status

Phases 1 to 6 of [the plan](docs/PLAN.md) are done. Before the first public release, two things are left: a signing key ([docs/SIGNING.md](docs/SIGNING.md)) and a check of the lessons by fluent speakers ([CONTENT_REVIEW.md](CONTENT_REVIEW.md)).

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
| `content` | The lessons, in a simple text format |
| `app/src/main/java/.../data` | Database, settings and the lesson loader |
| `app/src/main/java/.../domain` | Plain Kotlin models and rules |
| `app/src/main/java/.../services` | Malay speech, sounds and reminders |
| `app/src/main/java/.../presentation` | Theme, navigation, shared components and screens |
| `scripts` | Lesson builder, pronunciation rules, artwork, checks used by GitHub Actions |
| `config` | Shared debug signing key (not secret, debug builds only) |

## Add or change lessons

1. Edit the files in `content`. The format is explained at the top of `scripts/build_content.py`.
2. Run `python3 scripts/build_content.py`. It writes the app's JSON files, the questions and the pronunciation guides.
3. Run `./gradlew testDebugUnitTest`. It fails if a translation is missing, a question has two right answers or a lesson has too few questions.

Keep the IDs of existing lessons and words. User progress is linked to them. The app loads new content by itself after an update.

If you change a database table, raise the version in `JomMalayDatabase`, add a migration and commit the new file in `app/schemas`.

To sign release builds, follow [docs/SIGNING.md](docs/SIGNING.md).

## License

The code is under the [MIT License](LICENSE). All illustrations were drawn for this app. The Nunito and Hind Siliguri fonts use the SIL Open Font License, and the navigation icons come from Google's Material Symbols under Apache 2.0. Their license texts are in [licenses](licenses).
