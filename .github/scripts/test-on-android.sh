#!/usr/bin/env bash
# Run by CI once the emulator has started: the tests on the device, then the release APK,
# from which unused code was removed, has to start without crashing.
set -euo pipefail

# The launcher of a slow emulator can freeze, and the window that says so would cover the app.
adb shell settings put global hide_error_dialogs 1

if ! ./gradlew :androidApp:connectedDebugAndroidTest; then
  # What Gradle only writes in its report.
  grep -h -A 15 "<failure" androidApp/build/outputs/androidTest-results/connected/debug/*.xml || true
  adb logcat -d | grep -A 30 "FATAL EXCEPTION" || true
  exit 1
fi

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
