# Roadmap

All milestones are planned. Each ends with a build, relevant automated results, physical testing when applicable, a reviewable commit when authorised and updated documentation.

| Milestone | Outcome and acceptance gate |
| --- | --- |
| 0. Handover | Approved decisions recorded, open decisions assigned and original visual asset gap documented |
| 1. Native foundation | After permission to start, clean Kotlin/Compose project, API 29 compatibility and a locally tested build. Verify SDK choices and repo workflow. |
| 2. Default messaging | Role, local SMS inbox, real send and receive, source SIM and status, provider reconciliation and required local MMS scope. Verify offline operation on both phones. |
| 3. Trusted-device sync | Approve protocol, recovery posture, region and lifecycle. Prove pairing, encrypted normal SMS round-trip, retry/catch-up, loss of role, revocation and retention. Test history and state sync under their approved rules. |
| 4. OTP privacy | Agree OTP retention and Play posture. Verify consent, conservative classification, privacy at rest and in notifications, expiry, revocation and two-phone latency under representative conditions. |
| 5. Organiser and finance | Regression fixtures, usable corrections, local masked account views, totals and upcoming payments. Verify that derived finance data stays local. |
| 6. Release | Physical and API 29 evidence, security review, account deletion, permissions declaration, Data safety, signing, internal and applicable closed testing, owner-approved submission |
| Later evaluation | Remote sending, cloud MMS attachments, internal transfer matching, expense categories, monthly comparisons, CSV and budgets |

Keep experimental capabilities behind development controls until they meet their acceptance criteria. Approve substantial changes with the owner and update [the decision register](PRODUCT.md).
