#!/usr/bin/env bash
# SPDX-License-Identifier: Apache-2.0
# One shell: preserve the instrumentation exit code and collect diagnostics even on failure.
set -euo pipefail
expected_tv=${1:?expected true or false}
[[ "$expected_tv" == true || "$expected_tv" == false ]]
collect() {
  adb logcat -d -v threadtime >tv-logcat.txt 2>&1 || true
  adb exec-out screencap -p >tv-last.png 2>/dev/null || true
  if [[ -n "${package:-}" ]]; then
    for capture in zacte-native-playback zacte-native-dual; do
      adb exec-out run-as "$package" cat "files/$capture.png" >"$capture.png" 2>/dev/null || true
    done
  fi
  if [[ -s tv-smoke.log ]]; then cat tv-smoke.log; fi
}
trap collect EXIT
if [[ "$expected_tv" == true ]]; then
  package=org.zapnoria.tv
  apk=dist/Zacte-0.1.5-Player-Android-TV.apk
else
  package=ch.sdev.zacte.player.mobile
  apk=dist/Zacte-0.1.5-Player-Android-Mobile.apk
fi
adb install -r -t "$apk"
adb install -r -t dist/smoke-test.apk
adb logcat -c
result=0
adb shell am instrument -w -r -e expectedTv "$expected_tv" -e class org.zapnoria.tv.PulseRuntimeTest "$package.test"/androidx.test.runner.AndroidJUnitRunner >tv-smoke.log 2>&1 || result=$?
printf '\nInstrumentation shell exit: %s\n' "$result"
test "$result" -eq 0
grep -Eq 'OK \([1-9][0-9]* tests?\)' tv-smoke.log
grep -q 'INSTRUMENTATION_CODE: -1' tv-smoke.log
if grep -Eiq 'FAILURES!!!|INSTRUMENTATION_FAILED|Process crashed|AssertionError' tv-smoke.log; then exit 1; fi

# Evidence must be captured in instrumentation, not the launcher after it exits.
for capture in zacte-native-playback zacte-native-dual; do
  adb exec-out run-as "$package" cat "files/$capture.png" >"$capture.png"
  python -c 'import pathlib,sys; p=pathlib.Path(sys.argv[1]); b=p.read_bytes(); assert len(b)>1024 and b[:8]==bytes.fromhex("89504e470d0a1a0a"), p' "$capture.png"
done
