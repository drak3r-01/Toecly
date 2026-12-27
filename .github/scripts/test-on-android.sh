#!/usr/bin/env bash
# Run by CI once the emulator has started: the tests on the device, then the release APK,
# from which unused code was removed, has to start without crashing.
set -euo pipefail

./gradlew :androidApp:connectedDebugAndroidTest

adb uninstall com.toecly.toecly > /dev/null 2>&1 || true
adb install androidApp/build/outputs/apk/release/androidApp-release.apk
adb logcat -c
adb shell am start -W -n com.toecly.toecly/.MainActivity
sleep 10
adb exec-out screencap -p > android-release.png
adb logcat -d > android-log.txt
if ! adb shell pidof com.toecly.toecly; then
  grep -A 30 "FATAL EXCEPTION" android-log.txt || true
  echo "The release app is not running any more"
  exit 1
fi
