# Install Jom Malay on a phone

You need a phone with Android 12 or newer. The app works without internet after you install it.

There are two versions. Most people want the release app.

| | Release app | Test app |
| --- | --- | --- |
| Name on the phone | Jom Malay | Jom Malay Debug |
| Use it for | Everyday learning | Trying the newest changes |
| File | `app-release.apk` | `app-debug.apk` |

They install side by side, and progress does not move between them.

## Download

1. Sign in to GitHub.
2. Open the newest run with a green check mark:
   - Release app: [Signed release](https://github.com/Grht01/jom-malay/actions/workflows/release.yml)
   - Test app: [Android](https://github.com/Grht01/jom-malay/actions/workflows/android.yml), a run that was started by a push
3. Scroll to **Artifacts** and download `jom-malay-release-apk` or `jom-malay-debug-apk`. GitHub keeps the release app for 30 days and the test app for 14 days, so save a copy.
4. Unzip the file to get the APK.

## Install

1. Copy the APK to the phone by USB cable, Google Drive or a chat app.
2. Tap it in the Files app.
3. Android will say that this source is not allowed yet. Tap **Settings**, turn on **Allow from this source**, then go back.
4. Tap **Install**. If Play Protect shows a warning, that is because the app does not come from the Play Store.

## Update

Install the newer APK over the old one. Your progress stays. Do not uninstall the old app first, because that deletes your progress.
