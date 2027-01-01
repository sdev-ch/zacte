# Zacte Connect — private remote access (engineering candidate)

Copyright © 2027 AIO — https://aio.sdev.ch/ — aio@sdev.ch

## Product intent

A user pairs a home gateway once and optionally accesses their own authorized media and devices while away. Local remains the default. No central Zacte account or obligatory relay. Do not expose this feature in the public UI until it has passed security and physical acceptance. No generic Internet exit or unrestricted LAN access by default. This is not a service for bypassing media access controls.

## Architecture decision

Use an established WireGuard implementation (UDP, authenticated encryption); Zacte owns the permission, onboarding, endpoint discovery, policy and lifecycle layers, not a new cryptographic protocol. Keep WireGuard key pairs separate from Connect signing identities. Bind a gateway's public key, endpoint and permitted service addresses to the already authenticated Connect relationship, with fresh proofs, explicit consent and atomic storage; never transmit private keys. The current checkpoint vault is not yet a gateway key store.

Home gateway: Linux/NAS/PC or future Zacte Box, always reachable while serving. Client: Android VpnService / Windows supported tunnel API, after reviewing dependency licenses and privileges. Browser Web cannot create a system VPN; use a paired native companion or an existing authorized tunnel. No automatic UPnP, port forwarding, full-tunnel DNS or public exposure of media services.

Connection strategies, in preference order:
1. Existing LAN connection with authenticated peer.
2. Direct WireGuard UDP using a user-approved reachable endpoint (IPv4/IPv6/DDNS as supported).
3. Optional authenticated NAT discovery and hole punching, with reviewed rendezvous design; hard NAT/CGNAT may prevent direct access.
4. Optional user-selected encrypted relay or external private-network provider. Cloudflare Tunnel is not a generic UDP relay; investigate Cloudflare Mesh or appropriate alternatives, current terms and media bandwidth. No compulsory third-party account. Never downgrade encryption on fallback.

Restrict routing initially to the gateway's individual tunnel address and application endpoints; firewall permits only approved service ports. Keep Internet traffic outside tunnel unless an explicitly separate future feature is approved. Validate routes, DNS and overlapping subnets; enforce per-device revocation, key rotation, timeout and no unintended access to household devices. Remote playback depends on the home uplink and rights/technical limits of each media source.

## Initial actual-network acceptance

Linux lab uses two isolated network namespaces, a veth underlay and kernel WireGuard. No production router configuration, no Internet port opening, no host default-route changes. Test authenticated tunnel, media-like bytes over HTTP bound to tunnel address, inaccessible HTTP on underlay, restricted route, key removal and reconnect. No claim of NAT traversal, mobile integration, deployment, or commercial readiness. CI must run with kernel support; fail rather than simulate a tunnel.

Next: build reviewed gateway service and endpoint provisioning, portable clients, key and authorization lifecycle, revocation on active sessions, reconnect Wi-Fi/cellular, CGNAT/IPv6 tests, secure relay decision, resource/throughput tests, physical Android/TV/Windows acceptance. Integrate with Connect checkpoint store only after security review. Never block the stable 0.1.5 preview with experimental networking.

Future Zacte Box: first consider a small networked appliance with a supported OS, Wi-Fi/Ethernet and USB-C power. An ordinary USB storage key cannot independently run a VPN. A compute stick or a USB network appliance could, depending on hardware and host compatibility; no specific hardware chosen. An optional offline library is separate.

References:
- https://www.wireguard.com/protocol/
- https://www.wireguard.com/quickstart/
- https://tailscale.com/docs/reference/device-connectivity
- https://developers.cloudflare.com/mesh/choose-a-connector/
