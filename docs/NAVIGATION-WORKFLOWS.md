# MAC-01 — Personal navigation workflows (proposal)
Status: design only; post-0.1.5. Working name: Zacte Routines. No implementation or performance claim.
## Goal
Remove repetitive navigation effort while preserving user choice. Browser can replay a user-defined path to authorized media; Player can open a saved collection, source or episode. One routine can hand an explicitly selected media candidate to a paired receiver with normal consent. No endless feed, automatic playback by default or background scraping.
## First usable scope
1. User creates a named shortcut from an existing bookmark or manually selected public page.
2. Optional explicit recording of supported semantic actions (open URL, choose a visible link, wait for a user-visible element, detect media on current authorized page). Preview and edit each step before saving. Never record raw keystrokes, password fields, cookies, session tokens, private form values, payment or permission dialogs.
3. Run on demand with a visible Stop control, bounded time and step count. On ambiguous element, changed page, CAPTCHA, login or error, stop and ask the user; never bypass protection or guess a new action.
4. Candidate media list: only those observed by existing media detection during the authorized run. Deduplicate locally without stripping meaningful query parameters; keep ephemeral credential-bearing URLs in memory; require explicit selection to save eligible stable sources or play/cast.
5. Player actions: open a saved source, filter a user collection, resume selected item, or present candidates. No automatic collection of whole sites, rights bypass, or uncontrolled crawling. Rate limits and site access constraints apply.
## Engineering
Versioned typed step schema, deterministic interpreter, explicit finite state machine (idle, running, waiting for user, complete, cancelled, failed), cancellation token and per-step timeout. Prefer stable semantic locators over screen coordinates. No arbitrary script execution or hidden network activity. Separate local encrypted persistence where available from shareable exported routines; exports exclude sensitive data. Existing Connect authorization unchanged. Start with a small set of steps and local fixture tests; later evaluate portability to Windows/Web/TV with engine constraints.
## Acceptance
- Replaying the same fixture reaches the selected page, detects the same authorized media and presents the candidate list.
- Missing or ambiguous element stops safely; changed origin requires consent; explicit cancellation ends all steps.
- Credentials, tokens and authentication fields never enter routine files or logs.
- Duplicate items remain deduplicated without changing the original URL passed to playback.
- Playback, transfer and permanent save are explicit choices; no unattended continuation.
- No regression to normal manual navigation, privacy settings, consent or accessibility.
## Non-goals
General purpose bot, third-party account automation, collection of every media URL on a site, defeating access controls, unattended bulk downloads, or a 0.1.5 release blocker.
