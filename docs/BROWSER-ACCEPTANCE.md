# Browser acceptance — 0.1.4

The compressed ARM64 build at 1cebbf60d2545582416b202af1c756f57b6335e1 passed build and Android 15/16 x86_64 smoke (run 52376368400): 118,345,163 bytes. It is an experimental preview, not a finished consumer product.

The new cross-runtime test uses the existing production Java RemoteClient and desktop companion TCP server on a private CI interface. It asserts authenticated pairing, exactly one encrypted direct-link command and loading/frame/playing receipts. Receipt transitions are deliberately controlled in this test; no video is fetched and this is not evidence of receiver decoding.

Remaining release acceptance: actual authorized media decode and playback receipt on the production Windows/Android TV receiver, hardware ARM64 install and upgrade/signature compatibility, native UI and navigation on physical devices, optional protection rules tested for false positives, and user-selected eligible media handoff. Browser observation does not grant access to restricted sources; no session credential export or site-specific extraction. Do not advertise automatic detection as complete.

No version bump. Preserve all public historical assets and compatibility identifiers.
