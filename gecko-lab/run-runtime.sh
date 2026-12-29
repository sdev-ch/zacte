#!/usr/bin/env bash
set -euo pipefail
# Exact two APKs, no wildcard selection or silent pipeline errors.
mapfile -t app < <(find lab-apks -type f -name '*.apk' ! -name '*androidTest*' ! -path '*/androidTest/*')
mapfile -t test < <(find lab-apks -type f -name '*.apk' \( -name '*androidTest*' -o -path '*/androidTest/*' \))
test "${#app[@]}" -eq 1
test "${#test[@]}" -eq 1
sha256sum "${app[0]}" "${test[0]}" > gecko-apk-sha256.txt
trap 'adb logcat -d -t 2000 > gecko-logcat.txt 2>&1 || true; adb logcat -d -s GeckoLabTest:I > gecko-evidence.log 2>&1 || true; cat gecko-evidence.log || true' EXIT
adb wait-for-device
test "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1
adb logcat -c
{ timeout 120s adb install -r -t "${app[0]}"; timeout 120s adb install -r -t "${test[0]}"; } 2>&1 | tee gecko-install.log
# Execute each method independently, preserve both receipts even if one fails.
: > gecko-runtime.log
failed=0
for method in decodedCrossOriginExtensionlessVideoAndResponseEvidence referenceWebViewDecodesIdenticalFixture geckoDecodesExtensionlessMp4WithAudio webViewDecodesIdenticalMp4WithAudio nativeHlsWithoutExtension nativeDashWithoutExtension nativePacedTsWithoutContentLength nativeAudioWithoutExtension mimeClassificationRejectsNonMedia rejectsHtmlWithVideoMime; do
  case "$method" in native*|mime*|rejects*) class=NativeStreamLabTest;; *) class=GeckoLabTest;; esac
  echo "RUN $method" | tee -a gecko-runtime.log
  adb shell am force-stop org.zapnoria.geckolab
  adb shell am force-stop org.zapnoria.geckolab.test
  set +e
  timeout 110s adb shell am instrument -w -r -e class "org.zapnoria.geckolab.$class#$method" org.zapnoria.geckolab.test/androidx.test.runner.AndroidJUnitRunner 2>&1 | tee "gecko-$method.log"
  rc=${PIPESTATUS[0]}
  set -e
  cat "gecko-$method.log" >> gecko-runtime.log
  if [ "$rc" -eq 0 ] && grep -Fq 'OK (1 test)' "gecko-$method.log" && grep -Fq "INSTRUMENTATION_STATUS: test=$method" "gecko-$method.log" && grep -q 'INSTRUMENTATION_STATUS_CODE: 0' "gecko-$method.log" && grep -q 'INSTRUMENTATION_CODE: -1' "gecko-$method.log" && ! grep -Eiq 'FAILURES!!!|INSTRUMENTATION_FAILED|INSTRUMENTATION_ABORTED|Process crashed|AssertionError|INSTRUMENTATION_STATUS_CODE: -2' "gecko-$method.log"; then
    echo "PASS $method" | tee -a gecko-runtime.log
  else
    echo "FAIL $method (rc=$rc)" | tee -a gecko-runtime.log
    failed=1
  fi
done
exit "$failed"
