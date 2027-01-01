# Create the signing key

Android only accepts an update if it is signed with the same key as the installed app. You create this key once and keep it forever.

**Keep the key file and its passwords private.** Do not commit them, post them or send them in a chat. If you lose them, you cannot update the app for people who already installed it.

## 1. Create the key

You need Java, which comes with Android Studio. Run this in a folder outside the project:

```
keytool -genkeypair -v -keystore jom-malay-release.jks -alias jommalay -keyalg RSA -keysize 4096 -validity 10000
```

It asks for a password and your name. Use a strong password and save it in a password manager. Keep a backup of `jom-malay-release.jks` somewhere safe.

## 2. Turn the key into text

GitHub Secrets hold text, so convert the file.

Windows (PowerShell):

```
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\jom-malay-release.jks")) | Set-Clipboard
```

Linux:

```
base64 -w 0 jom-malay-release.jks
```

Mac:

```
base64 -i jom-malay-release.jks | pbcopy
```

## 3. Add four secrets on GitHub

In the repository, open **Settings > Secrets and variables > Actions** and choose **New repository secret** for each one.

| Name | Value |
| --- | --- |
| `JOM_KEYSTORE_BASE64` | The text from step 2 |
| `JOM_KEYSTORE_PASSWORD` | The password from step 1 |
| `JOM_KEY_ALIAS` | `jommalay` |
| `JOM_KEY_PASSWORD` | The same password, unless you set a separate one for the key |

## 4. Build the signed app

Open **Actions > Signed release > Run workflow**. When it finishes, download `jom-malay-release-apk` from the run page.

If a secret is missing, the workflow skips the build and says so. The normal build is not affected.
