# Install Jom Malay on a phone

You need a phone with Android 12 or newer.

## Download the test app

1. Sign in to GitHub and open the [Actions page](https://github.com/Grht01/jom-malay/actions/workflows/android.yml).
2. Open the newest run with a green check mark that was started by a push.
3. Scroll to **Artifacts** and download `jom-malay-debug-apk`. GitHub keeps it for 14 days.
4. Unzip the file. Inside is `app-debug.apk`.

## Install it

1. Copy `app-debug.apk` to the phone and tap it in the Files app.
2. Android will say that this source is not allowed yet. Tap **Settings**, turn on **Allow from this source**, then go back.
3. Tap **Install**. If Play Protect shows a warning, that is because the app does not come from the Play Store.

The test app is called **Jom Malay Debug**. A newer test APK installs over the old one and keeps your data. It is separate from the final release app, so progress does not move between the two.
