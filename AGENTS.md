# Instructions for Codex

Read [PRODUCT](docs/PRODUCT.md) first. Treat its approved decisions as the baseline. Consult the relevant design and engineering documents before changing behaviour. Record significant decisions and update the affected documents alongside changes.

The handover authorises documentation only. Start implementation when the owner explicitly authorises it. Repository creation, public pushes, Firebase provisioning, Play submissions and account changes require authorisation covering that action.

- Build a clean native Kotlin and Jetpack Compose default SMS app. The Google AI Studio prototype is a visual reference. Require owner approval for substantial scope or architecture changes.
- Keep carrier SMS usable without cloud access. Prioritise reliable messaging and sync before visual polish. Ship controls and status messages backed by actual capabilities.
- Treat role state, device approval, encryption, consent and retention as enforcement boundaries. Review open security decisions before implementing cloud content transfer. Keep finance processing on-device.
- Keep credentials, real SMS, OTPs, bank data, device identifiers and unsanitised screenshots out of source, diagnostics, CI and issue reports. Use fictional fixtures.
- Work in small milestones. Build and run relevant automated tests, collect required physical-device evidence, document gaps and create a scoped commit when authorised. Stop at a failed milestone gate and resolve it before moving on.
- Report evidence and open decisions plainly. Verify toolchain and Play requirements when they apply.
