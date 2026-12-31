# Isolated Cast Library reference model
Run: node research/cast-library/model.test.cjs
Pure immutable receiver-side state transition prototype. No production import, authentication, persistence, real URLs, fetch, decoder, UI, or playback. IDs and eligibility must be validated by a trusted receiver adapter; not a secure network endpoint. Test cases use example.test and do not make network requests. 19 assertions passed against the exact function definitions in the drafting runtime; Node/CI and actual physical tests remain open. See docs/cast/CAST-LIBRARY.md.
