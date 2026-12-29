#!/usr/bin/env bash
set -euo pipefail
tag="v0.1.5-preview-${GITHUB_SHA:0:12}"
repo="$GITHUB_REPOSITORY"
if gh release view "$tag" --repo "$repo" >/dev/null 2>&1; then
  echo 'Existing release: no overwrite permitted.' >&2
  exit 1
fi
gh release create "$tag" distribution/* --repo "$repo" --target "$GITHUB_SHA" --draft --prerelease --latest=false --title 'Zacte 0.1.5 — development preview' --notes-file preview-notes.md
gh release view "$tag" --repo "$repo" --json assets,isDraft,isPrerelease > release.json
python3 - <<'PY'
import json
from pathlib import Path
r=json.loads(Path('release.json').read_text())
assert r['isDraft'] and r['isPrerelease']
expected={p.name:p.stat().st_size for p in Path('distribution').iterdir() if p.is_file()}
actual={a['name']:a['size'] for a in r['assets'] if a['state']=='uploaded'}
assert expected==actual,(expected,actual)
PY
gh release edit "$tag" --repo "$repo" --draft=false
gh release view "$tag" --repo "$repo" --json url,isDraft,isPrerelease --jq 'if .isDraft == false and .isPrerelease == true then .url else error("Publication not verified") end'
curl --fail --silent --show-error --location "https://github.com/$repo/releases/download/$tag/SHA256SUMS.txt" -o public-sha256.txt
cmp distribution/SHA256SUMS.txt public-sha256.txt
printf '\nVerified prerelease: https://github.com/%s/releases/tag/%s\n' "$repo" "$tag" >> "$GITHUB_STEP_SUMMARY"
