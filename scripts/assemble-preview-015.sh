#!/usr/bin/env bash
set -euo pipefail
test "$(git rev-parse HEAD)" = "$GITHUB_SHA"
mkdir -p distribution
for folder in zacte-player-tv-build zacte-player-mobile-build zacte-015-windows-player-development zacte-015-remote-development zacte-browser-arm64; do
  (cd "incoming/$folder" && sha256sum -c SHA256SUMS.txt)
done
cp incoming/zacte-player-tv-build/Zacte-0.1.5-Player-Android-TV.apk distribution/
cp incoming/zacte-player-mobile-build/Zacte-0.1.5-Player-Android-Mobile.apk distribution/
cp incoming/zacte-015-remote-development/Zacte-0.1.5-Remote-Android.apk distribution/
cp incoming/zacte-015-windows-player-development/Zacte-0.1.5-Windows-x64-Setup.exe incoming/zacte-015-windows-player-development/Zacte-0.1.5-Windows-x64-Portable.exe incoming/zacte-015-windows-player-development/WINDOWS-SIGNATURES.txt distribution/
cp incoming/zacte-browser-arm64/Zacte-0.1.5-Browser-Mobile-arm64.apk incoming/zacte-browser-arm64/Zacte-0.1.5-source.zip incoming/zacte-browser-arm64/APK-SIZE-REPORT.txt incoming/zacte-browser-arm64/GPL-3.0.txt incoming/zacte-browser-arm64/Apache-2.0.txt distribution/
cp incoming/zacte-browser-arm64/Zacte-0.1.5-Browser-TV-{arm64,x86_64}.apk distribution/
cp LICENSES/AGPL-3.0-only.txt COPYRIGHT.md LICENSING-POLICY.md distribution/
# Same-run emulator evidence, not fabricated UI screenshots.
mkdir -p incoming/zacte-015-site-development/screenshots
cp incoming/gecko-browser-tv-evidence/tv-browser-ux/tv-home.png incoming/zacte-015-site-development/screenshots/Browser-TV-015.png
cp incoming/gecko-physical-smoke-api-36/native-ux/home-dark.png incoming/zacte-015-site-development/screenshots/Browser-Mobile-015.png
cp incoming/gecko-physical-smoke-api-36/native-ux/media-panel-dark.png incoming/zacte-015-site-development/screenshots/Browser-Mobile-Media-015.png
python3 - <<'PY'
from pathlib import Path
from zipfile import ZipFile
import json, os
sha=os.environ['GITHUB_SHA']
with ZipFile('distribution/Zacte-0.1.5-source.zip') as z:
    assert z.comment.decode().strip()==sha
site=Path('incoming/zacte-015-site-development')
assert json.loads((site/'build.json').read_text())['commit']==sha
assert json.loads((site/'build.json').read_text())['version']=='0.1.5'
assert all((site/name).stat().st_size>1000 for name in ['index.html','demo.html','player.html','engineering.html','front.js','front.css'])
assert (site/'design/tokens/colors.json').is_file()
assert json.loads((site/'design/tokens/colors.json').read_text())['designRevision']=='2.0'
assert (site/'form-icons.js').stat().st_size>1000
assert 'id="showcaseEnd"' in (site/'player.html').read_text()
for name in ['catalog.svg','catalog-dark.svg','catalog-intermediate.svg','zacte-icons.svg']:
    assert (site/'design/icons'/name).stat().st_size>1000
for edition in ['TV','Mobile']:
    with ZipFile('distribution/Zacte-0.1.5-Player-Android-'+edition+'.apk') as z: assert 'AndroidManifest.xml' in z.namelist()
PY
root="$PWD"
(cd incoming/zacte-015-site-development && zip -qr "$root/distribution/Zacte-0.1.5-Web-Preview.zip" .)
(cd incoming/zacte-browser-arm64 && zip -qr "$root/distribution/Zacte-0.1.5-Filter-Notices.zip" filter-build-evidence)
printf '{"source_commit":"%s","workflow_run":"%s","status":"development-preview"}\n' "$GITHUB_SHA" "$GITHUB_RUN_ID" > distribution/PROVENANCE.json
(cd distribution && sha256sum ./* > SHA256SUMS.txt)
cat > preview-notes.md <<'EOF'
# Zacte 0.1.5 — Form 2.0 development preview
THE END OF ENDLESS. / THE RIGHT TO ZAP.

Separate Android TV and Mobile applications: remote/keyboard-first TV, touch-first Mobile. Shared media engine, distinct launchers and application identities. Android TV retains the historical package; Mobile is a new package with separate private storage. No automatic migration from the legacy combined app. Back up configuration.

This is an experimental test preview, not a stable release, store certification or physical-device acceptance. Same-revision builds, lint, unit, emulator and web/receiver integration tests must succeed before this workflow publishes. Windows Gecko Browser remains unavailable. Direct NAS discovery and cloud connectors remain future scope. Android APKs are preview-signed; verify hashes and Windows signature status. Do not disable OS security.

Web Preview ZIP contains the staged landing and Player Web. Extract and serve locally; public production Pages is not changed. The landing page accepts only a published asset set matching its exact build commit; historical fallback links are explicitly marked. Form 2.0 catalogs and finite demonstration are included. Source, AGPLv3, preserved historical license texts, AIO copyright and filter notices are provided. Contact: aio@sdev.ch.
EOF
printf '\nSource: `%s`\n\nCI: https://github.com/%s/actions/runs/%s\n' "$GITHUB_SHA" "$GITHUB_REPOSITORY" "$GITHUB_RUN_ID" >> preview-notes.md
