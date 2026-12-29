# Native smoke runner regression

Run 52441951037 passed all five actual receiver playback cases: WebM 1617 ms, MP4 1825 ms, HLS 1826 ms, DASH 1709 ms, MP3 1733 ms. Those are controlled renderer receipt times, not hardware tests. Run 52441951044 compiled 118,388,511-byte ARM64 but both emulator jobs failed before instrumentation because the emulator launcher splits its multiline script into shell commands. The previous API 36 decoder error is still open.

Move the multiline instrumentation and evidence collection into a standalone Bash script invoked by one launcher command. Check Bash syntax and exercise the runner with a deterministic mock adb before compilation. Keep strict instrumentation result, crash and capture checks. Preserve full logcat, codec dump and partial screenshots on failure. A mock runner pass is not an Android decoding pass. No new transfer eligibility or release promotion.
