#!/usr/bin/env bash
# Fails if a finished APK asks for the INTERNET permission, even if a library added it.
# Usage: scripts/check_offline.sh path/to/app.apk
set -euo pipefail

apk="$1"
sdk="${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK folder}"
aapt2="$(find "$sdk/build-tools" -name aapt2 | sort -V | tail -n 1)"

permissions="$("$aapt2" dump permissions "$apk")"
echo "$permissions"

if grep -q "android.permission.INTERNET" <<<"$permissions"; then
  echo "::error::$apk asks for the INTERNET permission. Jom Malay must work offline."
  exit 1
fi
echo "OK: no INTERNET permission in $apk"
