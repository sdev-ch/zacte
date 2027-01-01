#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-only
# Copyright © 2027 AIO — https://aio.sdev.ch/
# Isolated WireGuard integration lab. Requires Linux, iproute2, wireguard-tools,
# curl, Python 3, and root. No real router or user network configuration.
set -euo pipefail
[[ $(id -u) == 0 ]] || { echo 'Root is required for isolated network namespaces' >&2; exit 1; }
for cmd in ip wg curl python3; do command -v "$cmd" >/dev/null; done
umask 077
tmp=$(mktemp -d)
id=$$
home="zhome-$id"
away="zaway-$id"
# Interface names are local to namespaces after the veth pair is moved.
v1="zh$id"; v2="za$id"
server=''
cleanup() {
  if [[ -n "$server" ]]; then kill "$server" 2>/dev/null || true; wait "$server" 2>/dev/null || true; fi
  ip netns del "$away" 2>/dev/null || true
  ip netns del "$home" 2>/dev/null || true
  ip link del "$v1" 2>/dev/null || true
  rm -rf "$tmp"
}
trap cleanup EXIT
ip netns add "$home"
ip netns add "$away"
ip link add "$v1" type veth peer name "$v2"
ip link set "$v1" netns "$home"
ip link set "$v2" netns "$away"
H() { ip netns exec "$home" "$@"; }
A() { ip netns exec "$away" "$@"; }
H ip link set lo up
A ip link set lo up
H ip addr add 192.0.2.1/30 dev "$v1"
A ip addr add 192.0.2.2/30 dev "$v2"
H ip link set "$v1" up
A ip link set "$v2" up
# Generate only ephemeral keys, never write to logs.
wg genkey > "$tmp/home.key"
wg genkey > "$tmp/away.key"
home_pub=$(wg pubkey < "$tmp/home.key")
away_pub=$(wg pubkey < "$tmp/away.key")
H ip link add zacte0 type wireguard
A ip link add zacte0 type wireguard
H wg set zacte0 listen-port 51820 private-key "$tmp/home.key" peer "$away_pub" allowed-ips 10.203.0.2/32
A wg set zacte0 private-key "$tmp/away.key" peer "$home_pub" allowed-ips 10.203.0.1/32 endpoint 192.0.2.1:51820
H ip addr add 10.203.0.1/32 dev zacte0
A ip addr add 10.203.0.2/32 dev zacte0
H ip link set zacte0 up
A ip link set zacte0 up
H ip route add 10.203.0.2/32 dev zacte0
A ip route add 10.203.0.1/32 dev zacte0
# No full-tunnel/default route and no LAN subnet route.
[[ -z $(A ip route show default) ]]
A ip route get 10.203.0.1 | grep -q 'dev zacte0'
if A ip route get 10.203.0.99 >/dev/null 2>&1; then echo 'unexpected broader route' >&2; exit 1; fi
# A test media fixture is served ONLY on the tunnel address.
mkdir "$tmp/media"
python3 - "$tmp/media/sample.bin" <<'PY'
import pathlib,sys
pathlib.Path(sys.argv[1]).write_bytes(bytes(range(256))*4096)
PY
H python3 -m http.server 18080 --bind 10.203.0.1 --directory "$tmp/media" >"$tmp/http.log" 2>&1 &
server=$!
fetch() { A curl -fsS --noproxy '*' --connect-timeout 1 --max-time 3 http://10.203.0.1:18080/sample.bin -o "$tmp/received.bin"; }
for _ in {1..8}; do if fetch; then break; fi; sleep .3; done
cmp "$tmp/media/sample.bin" "$tmp/received.bin"
[[ $(A wg show zacte0 latest-handshakes | awk '{print $2}') -gt 0 ]]
if A curl -fsS --noproxy '*' --connect-timeout 1 --max-time 2 http://192.0.2.1:18080/sample.bin >/dev/null 2>&1; then echo 'underlay exposed' >&2; exit 1; fi
echo 'PASS: actual UDP WireGuard handshake and exact media bytes, tunnel-only service, narrow routing'
# Removing the peer must deny even a client with a previously valid key.
H wg set zacte0 peer "$away_pub" remove
if fetch >/dev/null 2>&1; then echo 'revoked peer still reached service' >&2; exit 1; fi
# Reauthorize deliberately and reset remote handshake state.
H wg set zacte0 peer "$away_pub" allowed-ips 10.203.0.2/32
A wg set zacte0 peer "$home_pub" remove
A wg set zacte0 peer "$home_pub" allowed-ips 10.203.0.1/32 endpoint 192.0.2.1:51820
for _ in {1..8}; do if fetch; then break; fi; sleep .3; done
# Require fresh successful request, not the old cached received file.
fetch
cmp "$tmp/media/sample.bin" "$tmp/received.bin"
echo 'PASS: revoked peer denied, explicit reauthorization reconnects'
