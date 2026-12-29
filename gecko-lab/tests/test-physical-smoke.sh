#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail
runner="$(cd "$(dirname "$0")/.." && pwd)/run-physical-smoke.sh"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir "$tmp/bin"
cat > "$tmp/bin/adb" <<'ADB'
#!/usr/bin/env bash
set -eu
case "$1 $2" in
 'logcat -c') ;;
 'logcat -v') echo 'decoder start evidence'; while :; do sleep .1; done ;;
 'shell dumpsys') echo 'codec evidence' ;;
 'shell am')
  # Ensure the independent log collector has actually started.
  for i in {1..50}; do [[ -s smoke-logcat.txt ]] && break; sleep .02; done
  case "$SCENARIO" in
   pass|missing-capture) printf 'OK (2 tests)\nINSTRUMENTATION_CODE: -1\n';;
   assertion) printf 'AssertionError\nFAILURES!!!\nINSTRUMENTATION_CODE: -1\n';;
   misleading) printf 'OK (2 tests)\nINSTRUMENTATION_CODE: -1\nProcess crashed\n';;
   transport) exit 7;;
  esac ;;
 'pull /sdcard/Android/data/org.zapnoria.geckolab/files/ux')
  mkdir -p native-ux
  for f in home-dark.png home-light.png about-light.png menu-light.png search-engines.png isolated-player.png isolated-hls.png isolated-dash.png isolated-ts.png isolated-audio.png isolated-hls-generic.png isolated-dash-generic.png isolated-hls-mislabeled.png isolated-dash-mislabeled.png isolated-flac.png isolated-opus.png isolated-vorbis.png isolated-wav.png isolated-aac.png isolated-mkv.png isolated-flv.png isolated-decoy.png tabs-home.png tabs-dark.png tabs-light.png media-panel-dark.png media-panel-light.png tab-recovery.png media-local-only.png media-confirmed.png media-timing.tsv; do
   [[ "$SCENARIO" == missing-capture && "$f" == media-confirmed.png ]] && continue
   echo evidence > "native-ux/$f"
  done ;;
 *) echo "unexpected adb command" >&2; exit 2;;
esac
ADB
chmod +x "$tmp/bin/adb"
for scenario in pass assertion misleading transport missing-capture; do
 mkdir "$tmp/$scenario"
 (
  cd "$tmp/$scenario"
  set +e
  SCENARIO="$scenario" PATH="$tmp/bin:$PATH" bash "$runner" > output.log 2>&1
  rc=$?
  set -e
  if [[ "$scenario" == pass ]]; then [[ "$rc" == 0 ]]; else [[ "$rc" != 0 ]]; fi
  grep -Fq 'decoder start evidence' smoke-logcat.txt
  grep -Fq 'codec evidence' smoke-codecs.txt
  test -s native-ux/home-dark.png
 )
done
echo 'PASS: native runner preserves logs, rejects instrumentation failure/crash/transport failure/missing capture'
