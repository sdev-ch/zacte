#!/usr/bin/env bash
# Build only the upstream baseline. Not a Zapnoria-branded APK.
set -euo pipefail
: "${CHROMIUM_SRC:?Set CHROMIUM_SRC to a provisioned Android Chromium checkout}"
: "${CHROMIUM_REVISION:?Set CHROMIUM_REVISION to an approved full commit SHA}"
export PATH="$PATH:${DEPOT_TOOLS:-$HOME/depot_tools}"
[[ "$CHROMIUM_REVISION" =~ ^[0-9a-f]{40}$ ]] || { echo 'Full pinned revision required' >&2; exit 2; }
[[ "$(uname -s)" = Linux && "$(uname -m)" = x86_64 ]] || exit 2
cd "$CHROMIUM_SRC"
[[ "$(git rev-parse HEAD)" = "$CHROMIUM_REVISION" ]] || { echo 'Checkout mismatch' >&2; exit 2; }
[[ -z "$(git status --porcelain --untracked-files=no)" ]] || { echo 'Dirty upstream checkout' >&2; exit 2; }
available=$(df -Pk . | awk 'NR==2 {print $4}')
memory=$(awk '/MemTotal:/ {print $2}' /proc/meminfo)
(( available >= 104857600 && memory >= 7800000 )) || { echo 'Need 100 GiB free and at least 8 GB RAM' >&2; exit 2; }
cpu="${CHROMIUM_CPU:-arm64}"
[[ "$cpu" = arm64 || "$cpu" = x64 ]] || exit 2
out="out/zapnoria-baseline-$cpu"
gn gen "$out" --args="target_os=\"android\" target_cpu=\"$cpu\" is_debug=false symbol_level=0 use_remoteexec=false"
autoninja -C "$out" chrome_public_apk
test -s "$out/apks/ChromePublic.apk"
sha256sum "$out/apks/ChromePublic.apk"
printf 'Upstream Chromium baseline only; no Zapnoria feature port yet.\n'
