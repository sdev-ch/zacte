#!/usr/bin/env bash
set -euo pipefail
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb install -r android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb logcat -c
adb logcat -v threadtime > tv-cast-logcat.txt &
logger=$!
trap 'kill "$logger" 2>/dev/null || true; wait "$logger" 2>/dev/null || true' EXIT
timeout 120s adb shell am instrument -w -r -e expectedTv true -e class org.zapnoria.tv.TvCastRuntimeTest org.zapnoria.tv.test/androidx.test.runner.AndroidJUnitRunner | tee tv-cast.log
grep -Fq 'OK (1 test)' tv-cast.log
grep -Fq 'INSTRUMENTATION_CODE: -1' tv-cast.log
! grep -Eiq 'FAILURES!!!|INSTRUMENTATION_FAILED|AssertionError|Process crashed' tv-cast.log
adb shell screencap -p /sdcard/tv-cast.png
adb pull /sdcard/tv-cast.png tv-cast.png
