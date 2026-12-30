#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail
adb install -r -t tv-physical/Zacte-0.1.5-Browser-TV-x86_64.apk
adb install -r -t tv-physical/smoke-test.apk
adb shell pm list features | grep -F 'feature:android.software.leanback'
adb logcat -c
adb logcat -v threadtime > tv-browser-logcat.txt &
logger=$!
cleanup(){
  local status=$?
  trap - EXIT
  kill "$logger" 2>/dev/null || true
  wait "$logger" 2>/dev/null || true
  adb pull /sdcard/Android/data/ch.sdev.zacte.browser.tv/files/tv-ux tv-browser-ux || true
  exit "$status"
}
trap cleanup EXIT
timeout 240s adb shell am instrument -w -r -e class org.zapnoria.geckolab.GeckoBrowserTvTest ch.sdev.zacte.browser.tv.test/androidx.test.runner.AndroidJUnitRunner | tee tv-browser-smoke.log
grep -Fq 'OK (1 test)' tv-browser-smoke.log
grep -q 'INSTRUMENTATION_CODE: -1' tv-browser-smoke.log
if grep -Eiq 'FAILURES!!!|INSTRUMENTATION_FAILED|AssertionError|Process crashed' tv-browser-smoke.log; then exit 1; fi
adb pull /sdcard/Android/data/ch.sdev.zacte.browser.tv/files/tv-ux tv-browser-ux
for f in tv-home tv-settings tv-decoded tv-return-home; do test -s "tv-browser-ux/$f.png"; done
