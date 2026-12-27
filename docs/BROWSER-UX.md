# Browser UX — Preview 7 candidate

Open a website using the compact top address field. Back and forward, media, Cast association and numbered tabs are on the bottom bar. Options contains reload, playback diagnostics, Watch later, Shield and About AIO. Long-press a normal HTTPS link to open it in another tab. At most six tabs; only one WebView is active, so inactive pages can reload and do not keep playing. Tabs are session-local.

Choose a detected compatible direct media URL and Cast to the paired TV or PC. The receiver confirms the request. For a permanent HTTPS media link without query parameters, choose Save to Watch later. The list is stored in Browser, not synchronized into the receiver's movie catalog; open an entry to cast it again, open it in a tab or remove it. No temporary signed URL is saved. A future player-side movie library needs its own protocol and validation.

Playback diagnostics distinguishes media elements, active playback, embedded frames, browser-only/protected sources and transferable candidates. The counts refer to the accessible top document, not all cross-origin frames. Direct media detection uses exposed HTML media sources, accessible same-origin embedded frames and public links; it does not reconstruct protected streams, export cookies or bypass access controls. A video that plays in the browser may not be directly transferable. For YouTube, use its supported playback or official casting path when direct transfer is unavailable.

Local Shield blocks known ad/tracker host subresources and certain main-frame redirects. New windows are denied; this also affects legitimate target-blank navigation, so long-press a link or use the external-browser action. No filter can block every advertisement or redirect. Browser-only DNS remains independently optional. Existing explicit opt-outs are preserved. No provider-specific bypass or compatibility promise.

Validation: prior real video decoding, pairing, DNS proxy and local Shield tests remain required. Added compact tab lifecycle and known-redirect tests. Physical device tests and third-party streaming site acceptance remain unverified.
