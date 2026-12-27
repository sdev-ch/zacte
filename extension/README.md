# Zapnoria Cast — Chrome desktop

1. Download the matching extension ZIP from [Releases](https://github.com/sdev-ch/zapnoria/releases), extract it, open `chrome://extensions`, enable Developer mode and Load unpacked.
2. Open Player on TV/Windows → Settings → Connected devices → show QR / connection code. Enter the entire private code in the extension and press **Connect**. Grant permission for the receiver IP. The connection is authenticated; the code is kept in extension session storage until Chrome closes. Forget or revoke as needed.
3. Open [reference media](https://sdev-ch.github.io/zapnoria/test-media.html) or an authorized media page, Find media, select a source and Send. Confirm on receiver.

If connection fails, check same private LAN, firewall and current code. Never expose the ports on the Internet. Protected sources and private sessions may be incompatible. Optional third-party blocker is not DNS filtering. Standard Chrome Android cannot install desktop extensions; use Zapnoria Browser instead.

[Architecture](../docs/ARCHITECTURE.md) · [User documentation](https://sdev-ch.github.io/zapnoria/docs/)

## Preview 4 connection
Open the Player's Connected devices screen. Type its five-character locator in Cast, authorize that one private host, compare the six-digit number and approve on Player. Return to your media tab. QR camera/image or full code remains optional. Use matching Preview 4 builds. No network-wide scan, phone or camera required. [Test guide](../docs/PREVIEW-4.md).
