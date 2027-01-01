# Jom Malay: Phase 1 plan and architecture

Jan 1, 2027 · Golam Rahat

Jom Malay will be one native Android app with 74 lessons, about 360 words and no internet permission. It will be built and tested through GitHub Actions. Rahat approved this plan on January 1, 2027.

## Decisions made

- **GitHub repository:** public, named [jom-malay](https://github.com/Grht01/jom-malay). Standard runners are [free for public repositories](https://docs.github.com/en/billing/concepts/product-billing/github-actions).

- **Pronunciation:** Kuala Lumpur style, where a final “a” sounds like “uh”. *Terima kasih* is written “tuh-ree-muh kah-seh”.

## Changes to the brief

These points in the brief would cause a problem if followed exactly. Each one has a fix that the plan uses unless Rahat objects.

| In the brief | Problem | What the plan does |
| --- | --- | --- |
| Emerald \#10B981 as the main button color | White text on it has a contrast of only 2.5:1, below the 4.5:1 accessibility minimum | Buttons with white text use a darker emerald, \#047857 (5.5:1). \#10B981 stays for progress bars, icons and highlights |
| Inter, Nunito or Poppins | None of them covers Bengali letters | Nunito for English and Malay, Hind Siliguri for Bengali. Both are free (Open Font License) and bundled |
| Every category card is clickable, but lessons unlock in order | A new user could tap a card and find only locked lessons | Each card opens a category page whose words and conversations are always open. Locked lessons say which lesson to finish first |
| GitHub builds a debug APK on every push | Each runner would sign with a different debug key, so a new test APK could not install over the old one | One shared debug-only key is stored in the project. The release key stays only in GitHub Secrets |
| Debug and release APKs | The two have different signatures, so one cannot replace the other | The debug app installs separately as “Jom Malay Debug” |

## Architecture

The app is a single Gradle module using MVVM. Learning content and user progress sit in separate tables, so a content update cannot erase progress.

![App architecture: four layers and three stores](architecture.png)

The rules for XP, streaks and scoring are plain Kotlin with no Android code, so unit tests can check them quickly.

### Tools and versions

These were the current stable versions on January 1, 2027. Phase 2 confirms that they build together before anything else is added.

| Part | Version | Note |
| --- | --- | --- |
| [Android Gradle Plugin](https://developer.android.com/studio/releases/gradle-plugin?hl=nb-NO) | 9.5.3 | Needs Gradle 9.6.0 and JDK 17, supports up to API 37 |
| compileSdk and targetSdk | 37 (Android 17) | minSdk is 31 (Android 12) |
| [Kotlin](https://kotlinlang.org/docs/releases.html) | 2.4.21 | 2.5.0 is only a month old, so other tools may still be catching up |
| [Compose BOM](https://developer.android.com/develop/ui/compose/bom/bom-mapping) | 2026.12.00 | Sets the Compose and Material 3 versions |
| [Room](https://developer.android.com/jetpack/androidx/versions) | 3.0.3 | Starting on Room 3 avoids a move from Room 2 later |
| [Navigation Compose](https://developer.android.com/jetpack/androidx/versions) | 2.10.2 | |
| [DataStore](https://developer.android.com/jetpack/androidx/versions) | 1.3.0 | |
| [Lifecycle and ViewModel](https://developer.android.com/jetpack/androidx/versions) | 2.11.1 | |
| Coroutines, kotlinx.serialization, KSP, test libraries | Set in Phase 2  | Matched to Kotlin 2.4.21 |

Charts, confetti and progress rings are drawn in Compose, and objects are connected by hand in one AppContainer file. That avoids a chart library, an animation library and Hilt.

### File structure

```
jom-malay/
  .github/workflows/        android.yml, release.yml
  docs/                     PLAN.md, SIGNING.md, INSTALL.md
  gradle/                   wrapper, libs.versions.toml
  README.md  LICENSE  CONTENT_REVIEW.md  .gitignore
  app/
    schemas/                exported Room schemas, from version 1
    src/main/
      assets/
        lessons/            beginner.json, elementary.json, intermediate.json
        vocabulary/         one file per category
        quizzes/            one file per level
        conversations/      one file per level
      res/                  font/, drawable/, values/, values-night/
      java/com/jommalay/learning/
        JomMalayApp.kt  MainActivity.kt  AppContainer.kt
        data/               database/ entities/ dao/ repository/ seed/ settings/
        domain/             models/ usecases/
        presentation/       navigation/ screens/ components/ theme/
        services/           tts/ progress/ reminders/
        utils/
    src/test/               unit tests and content checks
    src/androidTest/        database, navigation and interaction tests
```

## Navigation

Five bottom tabs each keep their own place, so switching tabs never loses the current screen. The tab bar hides during a lesson, quiz or flashcard session.

| Tab | What it shows | Screens it opens |
| --- | --- | --- |
| Home | Greeting, streak, XP, daily goal, next lesson, daily challenge, ten categories | Next lesson, category page, challenge |
| Learn | The learning path: three levels, 34 modules, locked and finished lessons | Lesson player, lesson result, conversation reader |
| Practice | Flashcards, multiple choice, matching, sentence building, fill in the blank, listening, translation | Practice setup, practice session, result |
| Vocabulary | Search, category and difficulty filters, lists for favorites, learned and recent | Word page, flashcards for the current list |
| Profile | Name, avatar, level, statistics, achievements, daily goal | Edit profile, achievements, settings, about |

- **Leaving a lesson:** the back button asks first. The lesson reopens at the same step.

- **No Malay voice:** listening stays visible in Practice and opens a help page with a button to the phone’s speech settings.

- **Tablets:** Android 17 [ignores a portrait lock on large screens](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored). On wide screens the tabs move to a side rail and content stays within a readable width.

## Database

The database has 18 tables: the 13 suggested in the brief plus five more, marked “added”. Every lesson, word and question has a permanent text ID such as b03-l1 or w-makan.

### Content tables

| Table | Main fields | Linked to |
| --- | --- | --- |
| ModuleEntity | id, level, order, title in English and Malay | |
| LessonEntity | id, order, title, intro, minutes, retired | Module |
| VocabularyEntity | id, Malay, English, Bengali, pronunciation, category, difficulty, retired | |
| ExampleSentenceEntity | id, Malay, English, Bengali | Word, lesson |
| LessonVocabularyEntity (added) | lesson id, word id, order | Lesson, word |
| QuizEntity | id, type, prompt, options, accepted answers, explanation, part (exercise or assessment) | Lesson |
| ConversationEntity | id, title, setting, formal or informal, category | Lesson |
| ConversationLineEntity (added) | order, speaker, Malay, English, Bengali | Conversation |

### Progress tables

| Table | Main fields | One row per |
| --- | --- | --- |
| UserProgressEntity | display name, avatar, start date | App |
| LessonProgressEntity | current step, best score, first passed date, times completed | Lesson |
| WordProgressEntity (added) | sessions answered right, learned, last studied | Word |
| FavoriteWordEntity | word id, date added | Favorite word |
| QuizResultEntity | lesson or practice type, correct, total, time | Finished quiz |
| LearningSessionEntity | type, start, end, questions answered | Session |
| DailyActivityEntity | local date, XP, streak counted, challenge, challenge done | Day |
| XpEventEntity (added) | unique key, amount, reason, date | XP award |
| AchievementEntity | achievement id, date earned | Earned badge  |

### App table

| Table | Main fields |
| --- | --- |
| ContentInfoEntity (added) | content version now loaded |

- **No double XP:** each award has a unique key such as lesson:b03-l1. The database refuses a second row with the same key.

- **Honest statistics:** totals are calculated from these rows, never stored as a separate number that could drift.

- **Content updates:** a higher content version updates rows by ID in one transaction. Removed items are marked retired, so old progress still makes sense.

- **Migrations:** schemas are exported from version 1, and every change gets a tested migration. Destructive migration is never used.

- **Reset progress:** clears every progress table, including favorites, after a confirmation. Settings, name and avatar stay.

- **Backup:** progress moves during a direct phone-to-phone transfer but is not uploaded to Google cloud backup.

## Design system

The look comes from Malaysia itself: batik-style leaf and wave shapes, a winding village path for lessons, and an original tapir guide named Tapi. All artwork is drawn for this app.

### Colors

Dark mode has its own palette built on deep green-black, not an inverted light theme.

| Use | Light | Dark |
| --- | --- | --- |
| Main buttons | \#047857 with white text | \#34D399 with \#06281D text |
| Progress, icons, highlights | \#10B981 | \#34D399 |
| Headers and special cards | \#065F46 | \#0B3D2E |
| Accent: streak, XP, rewards | \#FACC15 with dark text | \#FDE047 with dark text |
| Background | \#FFFDF5 | \#0E1714 |
| Cards | \#FFFFFF | \#17231F |
| Main text | \#1F2937 | \#E7F0EC |
| Secondary text | \#64748B | \#A3B5AD |
| Correct answer | \#15803D on \#DCFCE7, \#22C55E icon | \#86EFAC on \#12331F |
| Wrong answer | \#B91C1C on \#FEE2E2, \#EF4444 icon | \#FCA5A5 on \#3B1717 |

Text and background pairs were calculated at 4.5:1 or better. Right and wrong answers also show an icon and a word, so color is never the only sign.

### Type, spacing and motion

- **Type:** Nunito at 32, 24, 20, 16 and 14 sp. Bengali uses Hind Siliguri, slightly larger with more line height. No text is smaller than 12 sp.

- **Spacing:** steps of 4, 8, 12, 16, 24 and 32 dp. Every button is at least 48 dp tall.

- **Shape:** 24 dp corners on cards, 16 dp on buttons, full rounding on chips.

- **Motion:** 100 ms button press, 250 ms screen change, 400 ms card flip, and a small shake for a wrong answer. Confetti plays once when a lesson is passed.

- **Reduced motion:** if animations are turned off on the phone, confetti and shakes are skipped.

### Shared components

Lesson card, path node, progress bar, progress ring, answer button, flashcard, word row, audio button, badge, streak flame, XP chip, statistics chart, dialog, result screen, empty state and tab bar.

## XP, streak and achievement rules

A lesson is passed at 70%, rounded up, so 4 of 5 questions. Retries are unlimited and there are no hearts or penalties.

### XP values

| Action | XP  | Limit |
| --- | --- | --- |
| Pass a lesson | 20  | Once per lesson |
| Perfect assessment score | 5 | Once per lesson |
| Right answer to a lesson question | 2 | Once per question |
| Right answer in Practice | 1 | 60 a day |
| Learn a new word | 3 | Once per word |
| Finish the daily challenge | 15  | Once a day |
| Keep the streak going (day 2 onward) | 5 | Once a day |
| Every 7th streak day | 25  | Once per 7 days of a streak |

### Levels

Reaching level *n* takes 50 × n × (n − 1) XP in total. Level 2 needs 100 XP, level 5 needs 1,000 and level 10 needs 4,500. Finishing all lessons and words gives about 4,260 XP, so level 10 also takes some daily practice.

The course level (Beginner, Elementary or Intermediate) is separate. It shows the level of the next unfinished lesson.

### Learned words, streak and daily goal

- **Learned word:** the user marks it as learned, or answers it correctly in three separate sessions. Unmarking lowers the count but does not remove or repeat XP.

- **Streak day:** at least one passed lesson, one finished quiz of five or more questions, or one daily challenge, by the phone’s local date.

- **Missed day:** yesterday’s streak still shows until today ends. After a full missed day it returns to 0, and the longest streak stays.

- **Daily goal:** 20, 50 or 80 XP. The default is 20.

- **Daily challenge:** chosen once per local date from tasks the user can do. Listening appears only when a Malay voice is installed.

- **Quiz accuracy:** right answers divided by all answers, across every finished quiz.

### Achievements

A badge stays once earned.

| Badge | Rule |
| --- | --- |
| First Lesson | Pass 1 lesson |
| 10 Lessons Completed | Pass 10 different lessons |
| First 10 Words | 10 learned words |
| 100 Words Learned | 100 learned words |
| Vocabulary Master | 300 learned words |
| 5-Day Streak | Reach a streak of 5 days |
| Quiz Champion | Score 100% on 10 quizzes of five or more questions. Each lesson counts once |
| Beginner, Elementary and Intermediate Graduate | Pass every lesson in that level (three badges) |

## Lessons and content

The plan meets every minimum in the brief, with about 60 spare words in case the review removes some.

| Level | Modules | Lessons | Words | Lesson questions | Conversations |
| --- | --- | --- | --- | --- | --- |
| Beginner | 12 | 30 | 180 | 270 | 8 |
| Elementary | 12 | 24 | 120 | 216 | 12 |
| Intermediate | 10 | 20 | 60 | 180 | 10 |
| Total | 34 | 74 | 360 | 666 | 30 |

Six Beginner modules get three lessons: Alphabet and Pronunciation, Basic Greetings, Numbers 1 to 100, Food and Drinks, Basic Questions, and Basic Sentence Formation. All other modules get two. Every word has its own example sentence in Malay, English and Bengali.

### Inside a lesson

1.  A short introduction in English.

2.  New words with audio, pronunciation, English and Bengali.

3.  Example sentences, with a grammar or formality note where needed.

4.  Four exercises with instant feedback. These do not affect the score.

5.  A five-question assessment, then the result screen.

Each listening question has a written replacement with its own ID. The app uses it when there is no Malay voice, so every lesson can be finished.

### Pronunciation system

The guides follow Johor-Riau pronunciation, which [Malaysia returned to in 2000](https://www.ntu.edu.sg/nie/news-events/news/detail/singapore-malay-pronunciation--when-the-standard-is-no-longer-fully-standard).

| Spelling | Written as | Example |
| --- | --- | --- |
| a | ah | makan: mah-kahn |
| a at the end of a word | uh | saya: sah-yuh |
| e, weak sound | uh | terima: tuh-ree-muh |
| e, strong sound | eh | meja: meh-juh |
| i, and i in a closed last syllable | ee, and usually eh | kasih: kah-seh |
| u, and u in a closed last syllable | oo, and usually oh | minum: mee-nohm |
| c | ch | cuci: choo-chee |
| r at the end of a word | silent | besar: buh-sah |

The phone’s voice may sound slightly different from the guide. The pronunciation lesson explains why.

### Accuracy checks

- Automatic tests check for missing translations, repeated IDs, questions with more than one right answer, and lessons with fewer than five assessment questions.

- Any doubtful word, sentence or translation goes into CONTENT_REVIEW.md after each level.

- Rahat can check the Bengali. The Malay still needs a fluent Malaysian speaker before the app is called reviewed.

## Build and tests

GitHub Actions will do every build, because Claude’s workspace cannot reach Android’s download servers and has no emulator support. Nothing is reported as passed until its run on GitHub has finished.

| Job | When it runs | What it does |
| --- | --- | --- |
| Build | Every push | Lint, unit tests, content checks, debug APK upload |
| Emulator | Pull requests, the end of each phase, or by hand | Database, navigation and interaction tests on Android 12 and a recent version, with screenshots |
| Release  | Version tags or by hand | Signed APK. Skips with a clear message if the secrets are missing |

- **Offline check:** the build fails if the final manifest contains the INTERNET permission, even if a library added it.

- **Saving minutes:** Gradle files are cached, old runs are canceled and APKs are deleted after 14 days.

- **Signing:** docs/SIGNING.md will explain how to create the key and add the secrets. Claude never needs to see the key or passwords.

- **License:** MIT for the code. Font licenses are included separately.

### Checks that need a real phone

- Malay voice quality, and the speech settings button on that phone brand

- Full use in airplane mode

- Reminder arriving at the chosen time, including after a restart

- Smooth animation on a mid-range phone

## Roadmap

Each phase ends with a passing GitHub build, a short report and all work saved to the repository.

| Phase | Result | Finished when |
| --- | --- | --- |
| 1\. Planning | This plan | Rahat approves it |
| 2\. Setup | Project, theme, navigation, GitHub Actions | The debug APK builds on GitHub and opens with five working tabs |
| 3\. Screens | All five sections, light and dark | Screenshots are reviewed and every button works |
| 4\. Core features | Database, lesson player, all exercises, speech, XP, streaks, badges | No sample data remains, and a full lesson works with and without a Malay voice |
| 5A. Beginner content | 30 lessons, 180 words | Content checks pass and the review list is updated |
| 5B. Elementary content | 24 lessons, 120 words | Same |
| 5C. Intermediate content | 20 lessons, 60 words | Same, and all minimums are met |
| 6\. Testing | Fixes from a full run-through | All tests in the brief pass on the emulator |
| 7\. Release | Debug APK, signed APK, install guide | The signed APK installs on a real phone |

Phase 4 is the largest and riskiest step, so it will be split: database and progress first, then the lesson player, then practice and speech.
