# Testing and acceptance

The two physical test targets are the **Galaxy S24 Ultra** (Personal, Samsung One UI) and **OnePlus Nord CE 6** (Office, OxygenOS). Test both as sender and receiver with their actual SIM/carrier combinations, using fictional test messages. Record OS version, build, network, role state, battery settings, elapsed time and result without identifiers or content. Cover minimum API 29 separately through an emulator or physical device. An emulator supplements carrier and OEM evidence.

| Layer | Acceptance coverage |
| --- | --- |
| JVM/JUnit | Classification fixtures, amount precision, ambiguous accounts, corrections, idempotency, cursor and conflict rules, stale retry and consent changes |
| Android instrumentation and Compose | Role grant/denial/loss, local storage migrations, filters, TalkBack, large fonts, contrast, dark mode, onboarding and failure states |
| Firebase emulator and integration | Cross-account isolation, unsigned or unpaired access, revoked devices, replayed pairing, stale sessions, retention and account deletion. Validate production-equivalent rules and privileged service authorisation. |
| Physical telephony | Send/receive, multipart and Unicode messages, carrier send failure, SIM choice and replacement, required MMS paths, app update and role loss while work is pending |
| Physical sync | Both directions online, locked, Doze, background limits, ordinary app close, force-stop and relaunch, restart, airplane mode, reconnect, Firebase outage, large history and repeated hints |
| Privacy and lifecycle | OTP off and consent withdrawal with pending jobs, expiry while offline, history import, concurrent pairing, revocation, lost-device recovery/reset, sign-out, cloud cleanup and role-loss fencing |

For sync, collect several hundred synthetic events across representative conditions, including both directions. Record from source receipt or send confirmation to peer visibility. Report sample counts, median and tail latency, failure and duplicate counts, and catch-up delay. The earlier 1–5 second favourable-network OTP goal is a proposal and carries no delivery promise. Establish release thresholds before internal testing.

At each milestone record the build result, automated checks, device evidence and unresolved failures. Treat message loss, duplicate carrier sends, privacy leakage, expiry bypass, unauthorised access and broken offline SMS as release blockers. Test account deletion through both in-app and web paths before publication.
