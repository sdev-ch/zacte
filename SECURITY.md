# Zacte security — two independent layers

Version 0.1.4 is an experimental preview, not a security certification. Zacte is a multimedia ecosystem, not an identity provider or a security product.

## 1. Protect the user
- Keep the media library and preferences local. Never publish accounts, tokens, private URLs, pairing codes, or plaintext exports.
- User-selected filtering and source selection; no attention monetization, added advertising, or background scanning by the Cast extension.
- Explicit consent, receiver confirmation and revocation for device pairing. Keep receivers on private networks; never expose their ports to the public Internet.
- Preserve Electron sandbox, context isolation, disabled Node integration and native-message boundaries. GeckoView source matching does not imply permission to transfer a media source.
- Respect permissions, supported HTTPS endpoints and optional features. The inherited local receiver/Player supports certain cleartext LAN transports; do not describe this as end-to-end TLS. A settings PIN is not an OS account or a substitute for device encryption.
- Public downloads require a real release asset, checksum, exact source provenance and clear preview status. Debug-signed APKs are not stable store releases.

## 2. Protect the developers and delivery chain
- Least-privilege workflow tokens. Read-only by default; release and Pages jobs get narrowly scoped write permissions only where necessary.
- Separate build/test evidence from release publication. Do not execute unreviewed PR code with repository secrets or elevated token permissions. No `pull_request_target` build of contributor code.
- Preserve immutable source history and release assets; do not force-push shared branches. Review workflow, dependency, permission and protocol changes.
- Run local checks and platform tests; preserve failure logs. A successful compile alone is not proof of release readiness.
- Repository owners should enable passkeys/2FA, protected main with required reviews and checks, secret scanning/push protection where available, dependency alerts, and private vulnerability reporting. These settings are administrative controls; this file and the CI checks do not enable or certify them.
- Never commit signing keys or tokens. Use a restricted release environment for production signing; maintain recovery and revocation procedures. Verify dependency vulnerabilities and licenses independently.

## Reporting
Use [private vulnerability reporting](https://github.com/sdev-ch/zacte/security/advisories/new) if enabled; otherwise contact the project privately through [AIO](https://aio.sdev.ch/) without posting sensitive details to a public issue. No formal response SLA is claimed.

[Quality gates](docs/QUALITY-GATES.md) · [Distribution](docs/DISTRIBUTION.md) · [Architecture](docs/ARCHITECTURE.md)
