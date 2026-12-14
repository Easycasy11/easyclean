#!/usr/bin/env bash
# Installs Easy Clean on the CI emulator, seeds some real junk files, drives the
# real UI and takes screenshots. Exits non-zero only on a crash.
set -uo pipefail

PKG=com.easycasy11.easyclean
mkdir -p screenshots

ui_dump() {
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb shell cat /sdcard/ui.xml > /tmp/ui.xml 2>/dev/null
}

tap_text() {
  local needle="$1"
  local tries=0
  while [ "$tries" -lt 10 ]; do
    ui_dump
    local coords
    coords=$(python3 scripts/tap_text.py /tmp/ui.xml "$needle")
    if [ -n "$coords" ]; then
      echo "tapping '$needle' at $coords"
      adb shell input tap $coords
      return 0
    fi
    tries=$((tries + 1))
    sleep 1
  done
  echo "could not find '$needle'"
  return 1
}

echo "== device =="
adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell getprop ro.build.version.release

echo "== seed real files so the scan has something to find =="
adb shell 'mkdir -p /sdcard/Download/old_stuff'
adb shell 'for i in 1 2 3 4 5; do echo "temporary junk $i" > /sdcard/Download/old_stuff/file$i.tmp; done'
adb shell 'echo "" > /sdcard/Download/old_stuff/empty1.txt'
adb shell 'echo "" > /sdcard/Download/old_stuff/empty2.txt'
adb shell 'mkdir -p /sdcard/Download/old_stuff/empty_folder'
adb shell 'mkdir -p /sdcard/DCIM/Camera'
adb shell 'dd if=/dev/urandom of=/sdcard/DCIM/Camera/photo_a.jpg bs=1024 count=400 2>/dev/null'
adb shell 'cp /sdcard/DCIM/Camera/photo_a.jpg /sdcard/DCIM/Camera/photo_a_copy.jpg'
adb shell 'cp /sdcard/DCIM/Camera/photo_a.jpg /sdcard/Download/photo_a_again.jpg'
adb shell 'ls -l /sdcard/Download/old_stuff /sdcard/DCIM/Camera'

echo "== install =="
adb install -r apk/app-debug.apk
adb shell pm list packages | grep "$PKG"

echo "== permissions =="
adb shell appops set "$PKG" MANAGE_EXTERNAL_STORAGE allow
adb shell appops set "$PKG" GET_USAGE_STATS allow
adb shell pm grant "$PKG" android.permission.READ_EXTERNAL_STORAGE 2>/dev/null || true
adb shell pm grant "$PKG" android.permission.WRITE_EXTERNAL_STORAGE 2>/dev/null || true

echo "== home =="
adb logcat -c
adb shell am start -n "$PKG/.MainActivity"
sleep 4
adb exec-out screencap -p > screenshots/01-home.png

echo "== storage cleanup =="
tap_text "feature_clean" || true
sleep 8
adb exec-out screencap -p > screenshots/02-clean-scan.png
adb shell input keyevent KEYCODE_BACK
sleep 2

echo "== duplicates =="
tap_text "feature_dupes" || true
sleep 10
adb exec-out screencap -p > screenshots/03-duplicates.png
adb shell input keyevent KEYCODE_BACK
sleep 2

echo "== files by type =="
tap_text "feature_types" || true
sleep 8
adb exec-out screencap -p > screenshots/04-by-type.png
adb shell input keyevent KEYCODE_BACK
sleep 2

echo "== battery =="
tap_text "feature_battery" || true
sleep 5
adb exec-out screencap -p > screenshots/05-battery.png
adb shell input keyevent KEYCODE_BACK
sleep 2

echo "== permissions =="
tap_text "feature_perms" || true
sleep 6
adb exec-out screencap -p > screenshots/06-permissions.png
adb shell input keyevent KEYCODE_BACK
sleep 2

echo "== security =="
tap_text "feature_security" || true
sleep 10
adb exec-out screencap -p > screenshots/07-security.png
adb shell input keyevent KEYCODE_BACK
sleep 2

echo "== logcat =="
adb logcat -d > logcat.txt

echo "----- crash check -----"
if grep -q "FATAL EXCEPTION" logcat.txt; then
  echo "CRASH FOUND:"
  grep -A 30 "FATAL EXCEPTION" logcat.txt
  exit 1
fi
echo "no FATAL EXCEPTION in logcat"
grep -E "$PKG" logcat.txt | tail -20 || true
ls -l screenshots
exit 0
