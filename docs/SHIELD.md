# Zapnoria Shield

[Quick start](START.md) · [Quality](QUALITY.md) · [Release downloads](https://github.com/sdev-ch/zapnoria/releases)

## Use Shield

Open Browser and tap the shield beside the address field (or Options → Shield). Enable local protection; choose advertising and tracking categories independently. Apply and reload. If playback or a website breaks, pause for the current host or turn the filter off and reload. The filter is opt-in; preferences persist, but the host pause and blocked-request counter are session-only. Clearing browsing data also clears that counter and pause.

The initial curated list contains known third-party advertising and tracking host suffixes. The filter only intercepts GET subresources, never main-frame navigation, POST requests or unlisted media hosts. It does not modify page HTML, cookies, TLS or stream data. Existing popup restrictions and WebView Safe Browsing are retained. The local filter has no network calls, account, analytics or browsing log.

## Optional private DNS

Android 9+: tap Android Private DNS in Shield. Copy dns.adguard-dns.com and use the Android settings search for Private DNS. Select provider hostname, enter the name and save. This changes system-wide resolution and sends DNS queries to that provider. Zapnoria neither changes nor verifies the setting itself. To undo, select Automatic in Android settings. See https://adguard-dns.io/en/public-dns.html and https://support.google.com/android/answer/9654714.

## Limitations

No per-app DNS override, VPN, proxy, remote list updates, cosmetic filtering or universal ad blocking in this candidate. WebView interception does not cover every resource, redirects or service-worker request. Same-domain ads, embedded ads and protected or session-specific streams may remain. Some sites may fail; use the site pause for the local filter. A system DNS block requires changing system DNS, not the local pause. Use only authorized media; Shield does not circumvent access restrictions.

## Validation

Unit tests verify opt-in, categories, exact host suffix matching, page pause, counter and preservation of navigation and nonlisted media. Android instrumentation uses the actual ShieldWebClient in WebView, deterministic intercepted scripts and verifies that an allowed player script executes, a listed advertising script does not, and site pause restores the fixture script. Previous moving H.264/AAC and Cast tests remain mandatory. Physical compatibility is not established by fixtures.
