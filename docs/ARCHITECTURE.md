# Architecture

## Android boundaries

Use Kotlin and Compose with Material 3. The blueprint proposes ViewModels, StateFlow, coroutines, repositories, Hilt, Room, DataStore, WorkManager, Jetpack Navigation and Gradle Kotlin DSL. Verify library and build-tool compatibility during setup. Start with a small app structure and split into `core`, `messaging`, `sync` and feature modules as ownership boundaries emerge.

- **Telephony** owns default-role checks, provider interaction, multipart receive, send results, SIM resolution, messaging intents and local MMS integration. The Android provider is the local carrier-message authority. Gate restricted reads, writes and collection on the active role and permission state. Recheck at each relevant entry point and cancel or fence restricted work on role loss.
- **Local data** stores the app's searchable inbox projection, source mappings, durable outbox, applied event IDs and sync cursor. Keep downloaded replicas separate from carrier-provider rows so they preserve attribution and avoid re-ingestion. Reconcile provider changes and missed work after process death. Decide how to reconcile provider and Room updates at crash boundaries.
- **Features** consume repository state and expose native messaging, organiser, finance, devices and privacy UI. Derive finance after local access or authorised decryption. Keep financial datasets independent of the sync output.
- **Background sync** uses persistent work, a bounded retry strategy and catch-up on launch or reconnect. FCM can prompt a fetch. No cloud session is required for local carrier SMS.

## Firebase proposal

Use Firebase Auth with Android Credential Manager for Google sign-in. Candidate services are Firestore for encrypted envelopes and minimal sync metadata, FCM for wake-up hints, Cloud Functions for trusted-device operations and cleanup, and App Check for additional abuse protection. Bind data access to verified device membership as well as account identity. App Check complements both checks. If client rules cannot enforce device membership, route access through a service that can. Scope privileged service operations separately from client rules. Review any SDK cache of sensitive synced data against expiry and sign-out behaviour.

Use isolated development and production environments, with synthetic data in development. `messages-dev` and `messages-prod` were illustrative names. Region, billing, quota limits, rate limits and monitoring remain open. Hosting is a candidate for privacy and deletion pages. Crash reporting is optional and requires a privacy review that covers event contents and SDK collection. Use no ad SDKs or behavioural analytics in the baseline.

Proposed storage boundaries are devices, pairing sessions, encrypted events, sync preferences, deletion state and limited wake-up routing metadata. Define field minimisation, lifecycle, access rules and indexes after reviewing the [security](SECURITY.md) and [sync](SYNC_PROTOCOL.md) contracts.

[Android Telephony reference](https://developer.android.com/reference/android/provider/Telephony) · [Firebase Google sign-in](https://firebase.google.com/docs/auth/android/google-signin) · [Firebase pricing](https://firebase.google.com/pricing)
