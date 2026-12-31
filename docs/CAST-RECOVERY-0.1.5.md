# Player 0.1.5 — interrupted cast acceptance

Owner report, 2026-12-31: an accepted film cast on Android TV goes black after an Internet interruption and does not resume when connectivity returns.

Session scope: preserve the original authorized MediaItem and last confirmed seekable non-live position in receiver memory, independent of the decoder's transient state. No new permanent storage of media URLs, tokens or browsing credentials. Do not require the phone to resend the link or pair again. Never resume after explicit pause, close or media change; live sources without DVR cannot restore an expired position. A source that is no longer authorized or reachable cannot be recovered by the player.

## Blocking physical acceptance (not yet executed)
1. Use a controlled seekable MP4 and HLS VOD fixture; cast to Android TV using the normal user approval. Play beyond 60 s and record the position.
2. Remove WAN connectivity while retaining LAN; then restore it. Repeat with Wi-Fi/Ethernet disconnected and reconnected. Verify visible network notice and automatic restart at the last known position (target error at most 2 s, subject to seek/keyframe support). No new approval or sender action.
3. Repeat for prolonged outage beyond the normal retry budget, pause during outage, manual retry, intentional exit, different media, invalid/expired URL and non-seekable live. Verify no unsolicited playback and distinguish source errors from a network interruption.
4. Check remote-only controls (OK, D-pad, rewind/fast-forward, timeline and pause); Zacte Remote ±15 s; same receiver after reconnect; two distinct remembered screens. Verify private LAN playback without validated Internet remains usable.
5. Record exact commit, device, media fixture, outage duration, recovery latency, pre/post position, screenshots and failure logs. Unit tests and CI do not replace this evidence.

## Network resilience extension
Retain Media3 buffered data on link changes; use six loader retries, a bounded 60 s primary buffer target (memory threshold still applies), and a 25 s no-progress watchdog before a destructive recovery of a still-buffering decoder. A terminal retryable load error is eligible for bounded recovery; an explicit pause/stop or permanent source error is not. Re-arm the recovery budget only after sustained playback or link restoration. Preserve LAN playback even if Android does not validate Internet. Measure actual recovery latency and buffered seconds; no guarantee that 60 s can be buffered on every source. Add tests for 1/3/10/30/120 s WAN and Wi-Fi losses, repeated flaps, weak bandwidth, high jitter, and two or four panes with independent recovery. No external telemetry or persisted cast credentials.

After the three quick retries (1/2/4 s), keep a user-requested interrupted session eligible for quiet retries at 30 s and then 60 s while a network is available. A changed active network or restored Internet validation re-arms the fast budget; never restart healthy playback. Explicit pause, exit, source change and permanent source errors cancel recovery. Loader timeouts and server behavior may add latency beyond the scheduled delay.
