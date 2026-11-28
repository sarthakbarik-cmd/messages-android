# Security and privacy

The blueprint requires end-to-end protection of cloud-synced message contents. Carrier SMS remains subject to carrier and Android provider protections. Encryption claims must describe the actual sync boundary and verified implementation.

| Threat | Required property |
| --- | --- |
| Stolen Google credentials or new installation | Account sign-in alone cannot read protected history. Require existing trusted-device approval for additional phones. Review a race-safe first-device bootstrap. |
| Malicious, expired or replayed pairing | Short-lived single-use request, account binding, verified device identity and explicit approval on a trusted phone. Review substitution and concurrent approval cases. |
| Cloud operator or backend exposure | Encrypt on the sending device and decrypt only on authorised devices. Minimise visible metadata, document what remains visible and exclude message content from push and server logs. |
| Lost, revoked or signed-out phone | Enforce future access revocation server-side, remove push registration and rotate applicable key material. Previously downloaded or copied data may persist. |
| Sensitive local data or backups | Protect app keys with Android Keystore as supported, define encrypted local storage, cache purge and backup exclusions, and offer optional device authentication for app access. Android provider data has its own lifecycle. |
| OTP exposure | Default off, informed explicit consent, private notifications, independent lifetime and cloud deletion controls. No OTP contents in logs, push payloads, diagnostic exports or analytics. |
| Public repository disclosure | Keep private keys, signing files/passwords, service credentials, pairing data, real messages and unredacted screenshots outside repo and CI artifacts. |

Before cloud message transfer, approve a written design covering the reviewed protocol and library, device enrolment and key verification, key envelopes and versioning, who receives existing history, authenticated metadata and replay handling, rotation, key loss, revocation and recovery. Use established reviewed constructions. Define expected behaviour under a compromised server or device, and state protections that depend on each trust assumption.

Review policy changes and revocation at server acceptance and fetch. Make local sign-out clear protected app data and keys according to the approved lifecycle. Document which data can be removed from cloud copies, caches, backups and the Android provider. Verify that account deletion handles cloud records, queued work and credentials consistently. Keep finance processing and derived finance data on-device.
