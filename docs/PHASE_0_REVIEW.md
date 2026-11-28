# Messages Phase 0 technical architecture and development readiness

**28 November 2026 · Ready for owner decision on Phase 1.** The local foundation has a documented build baseline. An actual Gradle build and physical-device connectivity check remain Phase 1 acceptance gates. Cloud content migration, billing and OTP sync have independent approval gates. This review used the complete [handover bundle](../README.md) as the product authority.

## 1. Handover audit

The approved identity and scope are consistent: Messages, public `messages-android`, `in.shopodisha.messages`, Apache-2.0, Kotlin and Compose, API 29 minimum, default SMS, Firebase with Google sign-in and trusted pairing, configurable 365-day normal SMS cloud retention, opt-in OTP, local finance, no RCS, free and ad-free. The original design assets are still missing. Material 3, light/dark/dynamic colour and restrained glass accents provide enough direction for the foundation.

| Gap or inconsistency | Proposed resolution |
| --- | --- |
| The roadmap finished at handover, while this review adds a formal decision gate | Record this review as the Phase 0 exit evidence. Interpret Phase 1 as the native foundation and Phase 2 as actual carrier messaging. |
| Role loss and an offline device can race with queued upload or a request already accepted by the service | Gate all restricted access and pending work locally. Federate cloud access through revocable device sessions. Fence future requests after known role loss, acknowledge an accepted in-flight operation may already have committed, and test that condition. |
| Existing history, cloud expiry, cloud deletion and deleting a carrier SMS can be confused | Give each its own explicit user action and lifecycle. Use forward-only initial enrolment, opt-in selective history and cloud-only synced deletion as the proposed defaults. |
| Manual category corrections are synced, but derived finance must stay on-device | Sync encrypted organiser labels only. Store finance edits, adjustments, extracted values and totals locally. A financial SMS itself can sync as encrypted SMS. |
| An end-to-end encrypted body limits server-side OTP detection | Clients classify locally. The service enforces the declared protection level and policy envelope. Misclassification and compromised clients remain risks, so measure false negatives before enabling any synced content and keep OTP sync separately gated. |
| No operational definitions for sent states, MMS or connectivity failures | Distinguish carrier submitted, carrier accepted, delivery report where supported, and local unknown outcomes. Require functional carrier MMS receive/send and platform entry points ahead of public default-handler release. Defer cloud attachments. |
| Privacy and deletion requirements need measurable lifecycle boundaries | Define downloaded replica expiry, cache purge, account deletion jobs, grace on offline devices, logging/backup exclusions and exact release evidence before the cloud milestone. |
| Public repository role differs from earlier setup instructions | Use the existing repository, inspect its history before importing docs, and apply settings only within authorised scope. |

## 2. Native architecture baseline

Start with a single `:app` Gradle module and package boundaries for application and navigation, design system, feature UI, telephony, data, sync, security and classification. Split modules when a dependency or ownership boundary has an actual consumer. Compose screens render immutable state from ViewModels that expose StateFlow. Use unidirectional events, lifecycle-aware collection and repository interfaces at OS, persistence and network boundaries. Use constructor injection and a small composition root initially. The handover's Hilt proposal stays available when integration complexity justifies Hilt and KSP.

- **Carrier storage and operations.** Android Telephony provider is authoritative for original on-device messages. The telephony adapter owns role and permission checks, SIM selection, multipart SMS, protected intents, MMS, and send result correlation. Local use requires neither an account nor network data service for ordinary carrier SMS. Use stable provider/source mapping for reconciliation. If a process dies between send submission and its callback, expose uncertainty and reconcile before permitting a resend. Avoid automatic resubmission across that boundary.
- **Local projections.** Use Room for app-owned replicas, local search and durable sync bookkeeping when needed. Keep replicas out of the Telephony provider. Use transactional Room updates for the inbox and outbox or applied-event cursor. Reconcile the separate provider and Room boundary on start and after role regain. Keep nonsensitive preferences in DataStore. Before retaining cloud plaintext locally, review backup exclusions, search indexes, SQLite journals and at-rest key protection.
- **Workers and network.** WorkManager runs persistent retry and reconnect work. Foreground catch-up and best-effort FCM wake-ups supplement it. Back off, bound batches and treat bare FCM, periodic workers, OEM background scheduling and Doze as best effort. FCM hints never count as a carrier or peer acknowledgment.
- **Presentation.** First milestone delivers a native local onboarding shell with a minimal theme and real OS state where inspected. Add role capability and local messaging together in Phase 2. Keep unavailable destinations out of release builds. Keep device/SIM provenance visible and display notifications without sensitive previews by default.
- **Finance.** Deterministic local rules produce correctable records from available SMS after local read or authorised decryption. Provider IDs are device-local. Keep source provenance and avoid matching accounts or merging transactions using only masked suffix or amount.

### Build and dependency baseline

| Component | Phase 1 pin or later adoption candidate |
| --- | --- |
| Android | `minSdk 29`, `compileSdk 37.0`, `targetSdk 36` initially, SDK Build Tools 36.0.0 |
| Build | AGP 9.2.0, Gradle wrapper 9.4.1 with checksum, Gradle Kotlin DSL and version catalog |
| Kotlin | AGP built-in Kotlin with an explicit KGP 2.4.20 override and matching Compose compiler plugin 2.4.20. AGP 9.2's default KGP is 2.2.10. |
| Java | Run the local build with Studio JBR 25.0.4, match JDK major in CI, and emit Java/Kotlin JVM 17 bytecode |
| Phase 1 UI | Stable Compose BOM 2026.09.00, BOM-managed Material 3 and Compose UI testing, Activity Compose 1.13.0, Lifecycle 2.10.0 and Navigation Compose 2.10.2 if navigation warrants it |
| Later AndroidX | Room 2.8.5, DataStore 1.2.1, WorkManager 2.12.0 and Credential Manager 1.6.0. Add when used and verify AAR metadata, shrinker, Kotlin and processor compatibility at adoption. |
| Later Firebase | Android BOM 34.19.0, main modules rather than legacy KTX artifacts. Reconfirm Firebase plugin, Google ID dependency and Play Integrity support during the cloud phase. |
| Deferred code generation | Match KSP2 and any Hilt version to the actual resolved Kotlin/AGP combination when first needed. Phase 1 needs neither. |

Published compatibility covers the selected Gradle, AGP, Kotlin, runtime Java and SDK lines. Build-time dependency resolution, combined plugin operation, AAR minimum requirements and debug/release compilation are still untested. Phase 1 must pin the resolved combination and record any justified version adjustment. Test target 37 behaviour separately before raising target SDK. [AGP 9.2](https://developer.android.com/build/releases/agp-9-2-0-release-notes) · [Studio compatibility](https://developer.android.com/build/releases/about-agp) · [Kotlin Gradle compatibility](https://kotlinlang.org/docs/gradle-configure-project.html) · [Gradle Java support](https://docs.gradle.org/current/userguide/compatibility.html) · [Compose setup](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler) · [AndroidX stable releases](https://developer.android.com/jetpack/androidx/versions/stable-channel) · [Firebase Android releases](https://firebase.google.com/support/releases)

## 3. Android SMS and Google Play

Use `RoleManager.ROLE_SMS` on API 29+, check eligibility and role state and require the role before asking for restricted SMS permissions. Maintain the platform's protected `SMS_DELIVER` and MMS `WAP_PUSH_DELIVER` entry points, messaging `SENDTO` for `sms`, `smsto`, `mms`, `mmsto`, and the protected respond-via-message service. Validate inbound intents, permission denial and role changes at foreground, receiver and worker boundaries. Request only permissions tied to implemented core functions. Handle notification permission independently on Android 13+. Carrier functionality and correct role setup are required before inviting people to switch. [Android default handlers](https://developer.android.com/guide/topics/permissions/default-handlers) · [Telephony contract](https://developer.android.com/reference/android/provider/Telephony)

Use the genuine default-handler basis for the Play permissions declaration. Play also lists a separate cross-device synchronisation exception for certain apps outside that basis. Declare the actual SMS and cloud uses, with explicit review of derived finance and any OTP feature. The exception listing and user consent do not establish Play approval for this app. For submission prepare the signed AAB, privacy policy, in-app disclosure, Data safety answers for actual behaviour, account deletion both in-app and on the web, reviewer access instructions, and internal plus applicable closed testing. On the checked policy, phone submissions require API 36+, and eligible new personal accounts require 12 testers continuously opted in for 14 days. Confirm account eligibility and package availability in the release milestone. [SMS permissions](https://support.google.com/googleplay/android-developer/answer/10208820) · [Target API](https://developer.android.com/google/play/requirements/target-sdk) · [User data](https://support.google.com/googleplay/android-developer/answer/10144311) · [Account deletion](https://support.google.com/googleplay/android-developer/answer/13327111) · [Closed testing](https://support.google.com/googleplay/android-developer/answer/14151465)

## 4. Encrypted multi-device sync decision draft

Recommend a **two-device initial limit**, explicitly approved enrolment, authenticated per-recipient encryption, and forward-only history by default. This selects the system architecture. The envelope protocol and key implementation require review and owner approval before transferring real data.

1. **Membership.** Google sign-in establishes an account identity. Device authentication requires proof of possession of a registered device key. First-device creation uses fresh Google authentication and an atomic empty-account bootstrap. An existing device approves a new device and verifies its identity through an authenticated pairing interaction, with both devices checking the same account and key binding. Use short-lived single-use pairing, explicit confirmation, transactionally enforced membership and a verifiable roster. Do not silently replace device keys. Treat account bootstrap before the owner first establishes trust as a residual account takeover risk.
2. **Cryptography.** Review Google Tink for Android with RFC 9180 HPKE for recipient confidentiality and an independently authenticated device signature for origin and membership. Tink hybrid encryption alone does not authenticate the sender. Bind event identity, sender/recipient identity, membership epoch, purpose and version to the authenticated operation. Keep private keys device-local under Android Keystore protection. If a library key requires wrapping, document the wrapping model and distinguish it from hardware-backed non-exportability. Decide exact formats, approved algorithms, transcript/key verification, key storage, domain separation, version negotiation and deterministic test vectors in a dedicated protocol review. Verify against API 29 and both OEMs. [Tink hybrid encryption](https://developers.google.com/tink/hybrid) · [RFC 9180](https://www.rfc-editor.org/rfc/rfc9180.html) · [Android Keystore](https://developer.android.com/privacy-and-security/keystore)
3. **Durable delivery.** After local eligibility checks, write a durable outbox entry and use a stable opaque event ID. One accepted event can contain a distinct encrypted recipient envelope for each authorised peer. Verify device membership, current policy and idempotency atomically on acceptance. The notification contains a generic wake-up only. Fetch bounded pages with stable server order and a cursor, verify before display, apply idempotently and atomically advance the local cursor. Support full resync after cursor expiry. Cloud accepted, peer applied and carrier sent remain independent.
4. **Conflicts and data lifecycle.** Keep message payloads immutable. Use deterministic server ordering for mutable UI state and deletion fences to block stale resurrection. Proposed normal SMS expiry uses original message event age, with server time and validated input enforcing the approved 365-day default. Shortening retention should trim included cloud records. Increasing retention should never restore expired or removed records. Proposed cloud deletion leaves origin provider history intact, removes current cloud availability and converges on authorised replicas when reachable. Finalise allowable durations, timestamp trust, tombstone lifetime, stale replay window and offline client purge semantics before implementation.
5. **Revocation and recovery.** Remove revoked devices from the roster, invalidate device sessions and FCM registration, fence stale acceptance and remove their future recipient envelopes. Verify relevant roster changes before accepting uploads. Already delivered data and previously obtained ciphertext and keys may remain usable. Prefer no historical recovery when all trusted devices are lost. Offer a separately reviewed destructive reset following fresh Google reauthentication, protections against takeover and a clear explanation of what is lost. Re-pairing is a new installation identity. No server-held plaintext recovery key.

| Threat | Defence or residual risk |
| --- | --- |
| Account-only compromise | Extra device trust and no silent key handout. Initial empty-account bootstrap remains sensitive. |
| Pairing replay, key substitution or roster rollback | User verification, short-lived single-use pairing and a roster whose changes clients verify. Establish key continuity and rotation tests. |
| Cloud or operator compromise | Ciphertext confidentiality and origin checks with trusted keys. Backend can still observe account and device relationships, envelope size, timing and routing metadata, and can drop or delay traffic. |
| Revoked, rooted or unlocked authorised device | Block future authorisation and delivery after revocation. A compromised endpoint can read data available to it. Treat lock screen, backups, local index and diagnostic surfaces as sensitive. |
| Replay, duplicate carrier operations and deletion races | Durable IDs and transactional policy fences on sync. No automatic retry of an ambiguous carrier send. |
| Abusive requests and billing spikes | Payload limits, bounded query and batch sizes, per-device and per-account quotas, rate limits and operational monitoring. |

## 5. OTP policy and security gate

Keep OTP sync disabled in the product default and defer enabling it until separate review. Android 17 extends protections for WebOTP-formatted messages across target SDKs and adds a delay for standard OTP SMS for most apps targeting 37+. Exceptions and the delivery path depend on role and format. Validate actual behaviour on supported OS builds using dummy messages. Use supported default-handler APIs and honour platform restrictions. SMS Retriever and User Consent address app-verification flows and should not be treated as a generic transport for other services' OTPs. [Android 17 all-app changes](https://developer.android.com/about/versions/17/behavior-changes-all) · [Target 37 changes](https://developer.android.com/about/versions/17/behavior-changes-17)

An authorised second phone expands access to a second factor, and a short expiry on cloud ciphertext cannot invalidate an issuer's code or erase a copy on a lost phone. Recommend explicit per-device-pair consent, separate disable and removal from cloud and app replica, conservative pre-upload classification including ambiguous cases and no OTP history import. Require device authentication for synced OTP viewing if the owner approves. Exclude sensitive contents from push, lock-screen previews, backup and diagnostics. Simulate denied consent, withdrawal during retry, false negatives, role loss, revocation and expiry while offline. **24 hours remains the prior proposal.** Recommend evaluating a shorter explicit lifetime, such as 10 minutes from original receipt, before approving a default. The issuer's expiry may be shorter. Release normal sync only once the team has evidence for conservative handling of suspected OTPs and the Play policy posture.

## 6. Firebase and operating costs

Use separate development and production projects. Development starts with local emulator and synthetic data. Propose Firestore Standard and 2nd-gen Functions in `asia-south1` (Mumbai), with Firebase Auth and FCM. Co-location is supported for those regional resources, while Auth and FCM are separate services. Choose region before provisioning and verify residency requirements and actual service coverage. App Check with Play Integrity adds client attestation for eligible builds. Keep any debug attestation confined to development. [Firestore locations](https://firebase.google.com/docs/firestore/locations) · [Functions locations](https://firebase.google.com/docs/functions/locations)

**Access design.** Device clients use a bounded service API rather than direct Firestore content queries. Deny direct app access to protected Firestore collections by default. Use separate least-privilege service identities for content, deletion and notification work where permissions allow. Server libraries bypass Rules, so the service checks Auth identity, device proof and active membership, freshness, account ownership, expiry, idempotency and quotas at the operation boundary. Separate records for device roster, pairing, content, cursors/expiry, consent, revocation, deletion fences and private FCM tokens. Store only routing and lifecycle metadata needed by the service. Index bounded fetch and cleanup queries. Use access-time expiry and separate cleanup, with Firestore TTL as optional asynchronous backstop. Never put senders, body or finance in FCM or public logs. Account deletion first cuts off access and then uses a retryable, observable cleanup with minimal retained audit data. [Firestore Rules and IAM](https://firebase.google.com/docs/firestore/security/get-started) · [TTL](https://firebase.google.com/docs/firestore/ttl)

### Planning estimate in USD

Model per account: 50 normal SMS/day, two devices, 8 reads, 2 writes and 1 TTL deletion per SMS at steady state, 4 KiB indexed storage per SMS, 4 function calls per SMS, and one peer fetch at 4 KiB. The model includes an allowance for control operations. Actual polling, metadata, state updates, egress, Cloud Run/Functions compute, logging and abuse can change the estimate. Figures use illustrative operation rates of $0.03/100k reads, $0.09/100k writes and $0.01/100k TTL deletes. They are sensitivity inputs from the published pricing table, not a Mumbai SKU quote.

| Scale | Load at modelled steady state | Planning estimate |
| --- | --- | --- |
| One account | 400 reads and 100 writes/day, ~0.07 GiB retained, 6,000 calls/month | Near $0/month in normal use, subject to build, compute and other charges. Modelled TTL alone is less than $0.01. |
| 100 accounts | 40k reads and 10k writes/day, ~7 GiB, 600k calls/month, ~0.57 GiB peer fetch traffic | Budget roughly $2–15/month as an initial planning range, driven by storage, compute and operational overhead. |
| 1,000 accounts | 400k reads and 100k writes/day, ~70 GiB, 6M calls/month, ~5.7 GiB peer fetch traffic | Roughly $5.46/month in modelled billable Firestore operations and ~$1.60 in call count alone at the listed public rate. Allow $25–100/month for storage, compute and overhead until metered. |

The Firestore free quota is 50k reads and 20k writes/day and 1 GiB storage for one eligible database per project. TTL and deploying Functions require billing. FCM is listed as no-cost. Approve Blaze and a pilot budget first. Use zero minimum instances, bounded maximum instances and traffic quotas, monitor real usage and set billing alerts. Alerts are notifications, not hard caps. Taxes, currency conversion, incident traffic and a separate production support budget are outside the model. [Firebase pricing](https://firebase.google.com/pricing) · [Firestore pricing and free quota](https://firebase.google.com/docs/firestore/pricing) · [Regional SKU table](https://cloud.google.com/firestore/pricing)

## 7. Mac and repository readiness

| Check | Observed result |
| --- | --- |
| Mac | arm64, macOS 27.0.1, ~90 GiB free. RAM query was blocked. The handover records M1 and 8 GB, which were not independently confirmed. |
| Android Studio | Installed in Applications. Bundle reports 2026.2. |
| Java | Bundled OpenJDK and javac 25.0.4 run by absolute path. Shell Java finds no registered runtime and JAVA_HOME is unset in this session. Use the bundled JDK explicitly for local Gradle. |
| Git | Apple Git 2.54.0 and Xcode command line tools present. GitHub CLI is absent from PATH and optional. |
| Android SDK | SDK present under the user's Library. Platform 37.0 revision 2 and Build Tools 36.0.0 installed. ANDROID_HOME and ANDROID_SDK_ROOT unset in this session. SDK command-line tools absent, and no API 29 emulator image found. Studio SDK setup or a real API 29 test device can supply the missing coverage. |
| ADB | 37.0.3 runs via SDK path. ADB device enumeration could not start its local listener in this environment. Both phones' USB debugging and authorisation remain unverified. |
| Gradle | No global Gradle on PATH, which is expected for a wrapper-based project. No local checkout or wrapper in this workspace. Build and CI have yet to run. |

GitHub read-only inspection verified the [existing public repository](https://github.com/sarthakbarik-cmd/messages-android), admin access in the connected account and `main` in branch search. The metadata reports size zero. Treat actual tree, license and rule state as unverified until the authorised checkout. Keep existing history.

**Proposed public configuration.** Use short-lived topic branches into `main`, squash merges, and no standing `develop` branch. Import handover and this review once approved. Confirm the root Apache-2.0 license and default branch, add a rule requiring PRs and green CI after check names exist, block force-push and deletion, and record an emergency bypass only for the owner if desired. For a solo maintainer, start without mandatory second-person review. Enable private vulnerability reporting, Dependabot alerts and available secret scanning/push protection. Use read-only tokens for untrusted PR checks, pin third-party actions by commit SHA and keep deployment credentials and production builds out of PR workflows. Publish only synthetic fixtures and safe screenshots. [GitHub rulesets](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/creating-rulesets-for-a-repository)

## 8. Phase 1 tasks and acceptance criteria

| Task | Evidence required |
| --- | --- |
| 1. Confirm authorised local workspace and remote | Existing remote URL and `main` tip verified, existing files and history preserved, feature branch based on that tip. Use the same project folder in Codex and Android Studio. |
| 2. Establish reproducible build | Version catalog, checked wrapper, SDK/JDK setup documented, namespace and application ID agree, API 29/36/37 values verified. Android Studio sync and a clean wrapper build succeed. Record dependency changes and compatibility reasons. |
| 3. Establish native app shell | Launchable Compose app with Material 3, light/dark support and accessible navigation for implemented screens only. Offline cold launch works. No dependency on cloud credentials, playback of mock inbox content or active restricted permissions in this milestone. |
| 4. Add verification | Debug APK, lint, JVM tests and a Compose launch smoke test pass. Use a clean clone/CI build without secrets. If the PR workflow is authorised, attach stable check names to the ruleset after the first successful run. |
| 5. Verify Android devices | Debug build installs and launches on Galaxy S24 Ultra and OnePlus Nord CE 6. Record USB authorisation and test results without serial numbers. Run the launch smoke on API 29 with a permitted device or emulator. If setup requires an SDK installation, obtain permission before making it. |
| 6. Close the milestone | Record build and test results, remaining gaps, changed documentation and commit or draft PR as authorised. Obtain approval before Phase 2 default-handler work. |

## 9. Decisions for the owner

**Needed to start Phase 1**

1. Approve the native foundation, proposed build baseline and Phase 1 acceptance criteria. Confirm whether Phase 1 should stay local or include opening a PR and applying the recommended public repository settings. Any installation needed for API 29 coverage requires explicit permission.
2. Confirm using the existing GitHub repository with `main` and short-lived branches. The public repository settings have been prepared here for review.

**Needed before later phases**

3. Approve the two-device, forward-only enrolment model, cloud-only deletion default and destructive reset with no historical recovery. Approve the reviewed protocol before real content transfer.
4. Decide the history import window, normal SMS retention controls, handling of already-downloaded replicas and the retention/deletion and account recovery details.
5. Approve Mumbai Firestore and Functions, separate environments, Blaze and a pilot spend limit before provisioning.
6. Approve whether OTP sync can enter a later gated release, the retention choice, any device-authentication requirement and Play policy posture. Keep 24 hours in proposal status.
7. Confirm local MMS release scope against both carriers. Provide the original visual assets before final visual sign-off, if available. Remote sending and cloud MMS attachments remain deferred.

Phase 0 changed no repository or external settings. No application implementation, installation, Firebase provisioning or Phase 1 work was performed.
