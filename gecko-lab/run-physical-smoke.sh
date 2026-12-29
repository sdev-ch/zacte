#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail
adb logcat -c
adb logcat -v threadtime > smoke-logcat.txt &
logger=$!
cleanup() {
  local status=$?
  trap - EXIT
  kill "$logger" 2>/dev/null || true
  wait "$logger" 2>/dev/null || true
  adb shell dumpsys media.codec > smoke-codecs.txt 2>&1 || true
  # On failure retain partial screenshots; the original exit status is preserved.
  if (( status != 0 )); then
    adb pull /sdcard/Android/data/org.zapnoria.geckolab/files/ux native-ux || true
  fi
  exit "$status"
}
trap cleanup EXIT
timeout 500s adb shell am instrument -w -r -e class org.zapnoria.geckolab.GeckoBrowserSmokeTest org.zapnoria.geckolab.test/androidx.test.runner.AndroidJUnitRunner | tee smoke.log
grep -Fq 'OK (2 tests)' smoke.log
grep -q 'INSTRUMENTATION_CODE: -1' smoke.log
if grep -Eiq 'FAILURES!!!|INSTRUMENTATION_FAILED|AssertionError|Process crashed' smoke.log; then exit 1; fi
adb pull /sdcard/Android/data/org.zapnoria.geckolab/files/ux native-ux
for file in home-dark.png home-light.png about-light.png menu-light.png search-engines.png isolated-player.png isolated-hls.png isolated-dash.png isolated-ts.png isolated-audio.png isolated-hls-generic.png isolated-dash-generic.png isolated-hls-mislabeled.png isolated-dash-mislabeled.png isolated-flac.png isolated-opus.png isolated-vorbis.png isolated-wav.png isolated-aac.png isolated-mkv.png isolated-flv.png isolated-decoy.png tabs-home.png tabs-dark.png tabs-light.png media-panel-dark.png media-panel-light.png tab-recovery.png media-local-only.png media-confirmed.png media-timing.tsv; do
  test -s "native-ux/$file"
done
cat native-ux/media-timing.tsv
