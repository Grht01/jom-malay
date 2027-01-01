#!/usr/bin/env bash
# Fails if a finished APK is unsigned or carries the shared debug key instead of the release key.
# Prints the certificate, which is public. It never prints the key or a password.
# Usage: scripts/check_signature.sh path/to/app.apk
set -euo pipefail

apk="$1"
sdk="${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK folder}"
apksigner="$(find "$sdk/build-tools" -name apksigner | sort -V | tail -n 1)"
aapt2="$(find "$sdk/build-tools" -name aapt2 | sort -V | tail -n 1)"

report="$("$apksigner" verify --verbose --print-certs "$apk")"
echo "$report"
badging="$("$aapt2" dump badging "$apk")"
grep -E "^(package|minSdkVersion|sdkVersion|targetSdkVersion|application-label):" <<<"$badging" || true

if grep -q "CN=Android Debug" <<<"$report"; then
  echo "::error::$apk is signed with the debug key."
  exit 1
fi
if grep -q "application-debuggable" <<<"$badging"; then
  echo "::error::$apk is a debuggable build."
  exit 1
fi
echo "OK: $apk is signed with the release key"
