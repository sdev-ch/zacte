# Universal Media Engine — experimental scope

Recognition, integration, and verified playback are separate states. The registry lists candidate provider domains (aliases are hypotheses until verified); it does not prove that the service is live, owned by the expected provider, or transferable.

- Native candidate: explicitly authorized directly transferable HTTPS media only; decoder and network checks still required.
- Official embed: YouTube video ID routing prototype. Integrate the official IFrame API with proper origin/referrer, visible player, provider requirements and user-initiated playback. Vimeo, Dailymotion and Twitch require real provider integration before marking them supported.
- Original page: preserve the original browser context for Uqload, Uptostream, Vidoza and similar hosts. No extraction of protected streams, cookie export, token reconstruction or access-control bypass. Respect iframe restrictions, provider policies and advertising requirements.
- Generic sites: HTML5 video and compatible public sources, plus publisher-provided oEmbed where available. PeerTube needs instance-aware identification. Unknown providers retain the original page.

## UX contract
One media action sheet: Play, Cast (only if compatible), Save to library, Open original page. Distinguish detected, ready, browser-only, restricted and unavailable. Never label a URL match as successful playback. Films, videos and series use durable references; temporary signed links and credentials must not be persisted.

## Validation
Run `node --test experiments/smart-media/*.test.cjs`. Add controlled licensed fixtures for each supported playback mode and physical Android, Android TV and Windows acceptance. Verify actual playback, pause, seek, resume, subtitles, fullscreen, casting and failure recovery. Verify current provider domains and terms before enabling any integration. No version bump, no production claim.

References: https://developers.google.com/youtube/iframe_api_reference ; https://developers.dailymotion.com/docs/player-embed-script-web ; https://dev.twitch.tv/docs/embed ; https://help.vimeo.com/hc/en-us/articles/12426259908881-How-to-embed-my-video/
