# Contributing to Zacte

Zacte — Zap And Control Time & Entertainment. Read [the product charter](docs/PROJECT.md) and [security policy](SECURITY.md).

Use English for code, commits, issues, and canonical technical documents. Maintain translations and the French user guide. Preserve the original AIO logo geometry and use the shared Zacte identity. Do not change technical protocol identifiers, storage keys or historical release filenames merely to rename a product.

Use a dedicated branch for new features. Keep changes reviewable, include a reproducible test and device/platform context, and document compatibility impacts. Run `npm run check`, `npm test`, `node scripts/check-migration.cjs` and relevant browser/native tests. Screenshots must be regenerated from the tested code and contain no private accounts, tokens, or channel lists. Do not submit signing material. Do not remove working features to make a test pass.

Follow [quality gates](docs/QUALITY-GATES.md) and [distribution contract](docs/DISTRIBUTION.md). Treat the inherited Apache-2.0 grant and third-party notices as preserved; new original Zacte contributions are GPL-3.0-or-later unless explicitly stated otherwise. Release licensing review remains required.
