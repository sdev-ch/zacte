# Zapnoria Shield — Browser-only DNS (Preview 6 candidate)

[Quick start](START.md) · [Quality](QUALITY.md) · [Downloads](https://github.com/sdev-ch/zapnoria/releases)

## Activate

Open Browser → Shield → **Encrypted DNS · Browser only** → Apply and reload. This independent opt-in is remembered and reapplied when Browser opens. No Android settings, VPN, root or additional app required. The local advertising/tracking filter remains separately configurable. Queries go to AdGuard's public filtering service; its resolver hostname alone is bootstrapped using the system DNS. The proxy activation indicator describes configuration, not verified upstream health.

## Architecture

Browser WebView → AndroidX WebKit ProxyController → ephemeral loopback HTTP CONNECT tunnel → encrypted DNS lookup (OkHttp DoH, https://dns.adguard-dns.com/dns-query) → resolved public IP → end-to-end TLS handled by WebView. No HTTPS interception, certificate replacement, HTTP response rewriting or DNS requests for Cast. Other apps keep their own network configuration. The proxy listens only on 127.0.0.1, not on the LAN, with a bounded connection pool; loopback is not an Android app authentication boundary. No DNS cache/history on disk is added by Shield.

## Constraints

Requires WebView PROXY_OVERRIDE. HTTPS CONNECT port 443 and public domain names only; private IPs, IP literals, other ports and unencrypted HTTP are refused in this mode. No automatic origin DNS fallback if the resolver fails. Other WebView network mechanisms (e.g. WebRTC) are not asserted to be covered, so this is not an anonymity tool, full VPN or complete DNS-leak protection. Ads delivered by the same domain or embedded in a stream can remain. Local per-site pause does not disable provider filtering; switch encrypted DNS off to return to normal WebView networking. Provider service availability, compatibility, privacy terms and hardware performance must be tested. This new proxy is not independently security audited.

## Verification

Unit tests exercise rejected addresses, strict destinations and opaque bidirectional transport using deterministic fixtures. Android instrumentation verifies real WebView HTTPS routing to a local resolver and clearing the override. Prior Shield script tests, real video decoding and Cast tests remain mandatory. These fixtures do not verify AdGuard live availability, universal ad blocking or physical-device streaming.

Sources: https://developer.android.com/reference/androidx/webkit/ProxyController ; https://adguard-dns.io/en/public-dns.html ; https://github.com/square/okhttp .
