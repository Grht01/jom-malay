#!/usr/bin/env bash
# Installs the minified release app on a running emulator, opens it and taps around at random.
# Shrinking can remove code that only breaks when the app runs, so a build alone is not enough.
# Usage: scripts/smoke_release.sh path/to/app.apk
set -euo pipefail

package=com.jommalay.learning
adb install -r "$1"
adb logcat -c
adb shell am start -W -n "$package/.MainActivity"
sleep 8
adb shell monkey -p "$package" --pct-syskeys 0 --throttle 120 -s 7 600 > /dev/null
sleep 2

if adb logcat -d | grep -A 25 "FATAL EXCEPTION" | grep -B 5 -A 20 "Process: $package,"; then
  echo "::error::The release app crashed."
  exit 1
fi
adb shell pidof "$package" > /dev/null || { adb shell am start -W -n "$package/.MainActivity"; sleep 3; adb shell pidof "$package"; }
echo "OK: the release app ran without a crash"
