# Product requirements

## Approved configuration

| Decision | Approved value |
| --- | --- |
| Name and identity | Messages, `in.shopodisha.messages` |
| Source and licence | Public GitHub repository `messages-android`, Apache License 2.0 |
| Platform | Fresh native Kotlin and Jetpack Compose build, Android 10 / API 29 minimum |
| Messaging mode | Default Android SMS app |
| Cloud and account | Firebase, Google sign-in and trusted-device pairing |
| Normal SMS cloud retention | 365 days by default, user configurable |
| OTP sync | Optional, disabled until explicit consent |
| Finance | Classification, extraction, corrections to finance records and aggregation on-device |
| RCS | Excluded |
| Distribution | Google Play, free and ad-free initially |
| Workflow | Codex development, GitHub source control and Android Studio builds and testing |

## Product scope from the blueprint

A user carrying either trusted phone can read eligible SMS from both subscriptions. The inbox represents incoming and outgoing SMS and identifies its source device and SIM. Local sending and receiving continue independent of Google sign-in and Firebase availability once the required Android role and permissions are granted. Optional history import gives the user a choice before old messages enter sync. Read status, pins, archives and manual organiser category corrections are in the intended sync scope. The sync design must define deletion semantics before offering a cross-device delete setting.

The Organiser groups Indian SMS patterns and supports corrections. Finance presents SMS-derived activity across devices, date and device/SIM filters, masked accounts, recent transactions and upcoming payments. A raw financial SMS can follow the normal encrypted SMS path. Derived amounts, summaries and finance corrections stay local. The dashboard explains coverage as activity seen in SMS. The app requires no bank connection, banking credentials or payment initiation.

Local MMS belongs to the blueprint's complete default-handler experience. Validate the required release scope on both carriers. Cross-device MMS attachment sync remains open. Remote SMS sending through another phone's SIM is deferred. No RCS compatibility, companion mode, desktop client or financial reconciliation is implied by the approved launch scope.

## Decision register

| Status | Item | Decision needed |
| --- | --- | --- |
| Proposal | 24-hour OTP cloud retention | Approve duration, start clock, allowed settings and expiry enforcement before enabling OTP sync |
| Review required | End-to-end encrypted sync protocol | Select reviewed protocol and library, authorisation model, envelope/key lifecycle, replay protection and revocation semantics before cloud content transfer |
| Review required | Account recovery | Decide how a user with zero trusted devices can regain access, if at all, and how destructive reset works |
| Pending | Firebase region, environments and cost controls | Select locations and service plans before provisioning |
| Pending | SDK and dependency versions | Verify compatible stable versions and current Play target requirements at setup |
| Pending | Normal retention controls | Decide age anchor, allowed range, retroactive changes and offline catch-up boundaries while keeping the 365-day default |
| Pending | History and deletion | Agree import window, selective import, account deletion, tombstone lifetime and cross-device delete defaults |
| Pending | MMS attachment sync | Assess scope, file limits, storage, cost and security separately |
| Deferred | Remote sending | Review consent, source SIM selection, expiry, ambiguous send outcomes and duplicate suppression in a later milestone |
| Proposal | Repository workflow | `main`, optional `develop`, initial `0.1.0-alpha` and GitHub Actions checks |
