# CI recovery — 2026-12-28

Run 52318573847 passed ARM64/x86_64 packaging and x86_64 Android smoke. ARM64 217,687,137 bytes (61.3% smaller than universal); x86_64 237,407,868 bytes. ARM64 device runtime is not yet validated.

Run 52318583951 failed in FFmpeg DASH demux before Android compilation: first fragment not found. Use absolute asset paths for generation and decode from the manifest directory. Keep the same video/audio decode assertions; list fragments and manifest for diagnosis. Root cause is a path-resolution hypothesis until CI passes.

Run 52318583915 failed the landing test waiting for the former heading. Align its heading and exact GeckoView download selector with the already validated main site, retain all other assertions.

Main 52318359620 passed web, Android, Windows, all 10 Android runtime jobs and Pages; deployed exact revision e9c3af50389051cb0c33390d967f67a22983221b. New branch changes are not a public release.
