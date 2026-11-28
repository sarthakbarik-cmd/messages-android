# Design direction

Use native Material 3 with restrained Liquid Glass accents from the Google AI Studio visual reference. Keep glass effects subtle on navigation and surfaces, with opaque fallbacks for contrast and performance. Support light, dark and optional dynamic colour. Preserve the selected app icon when the original becomes available. See the [asset record](../design/references/README.md).

Keep Messages, Organiser and Finance easy to reach. Expose Devices and Settings consistently. Confirm the exact navigation placement and any tokens against the original mockup before treating them as final. Prefer familiar Android affordances, system insets, consistent typography and spacing, readable contrast, minimum 48 dp interaction targets and screen-reader labels. Test large fonts and dark mode on both phones.

| Area | Screens and behaviour |
| --- | --- |
| Onboarding | Welcome, default SMS role, Google sign-in for sync, first phone setup, link second phone, approve on trusted phone, optional history import |
| Messaging | Unified inbox, conversation, new message, search, clear device/SIM context, actual local send state |
| Organiser | Category overview, filtered messages and manual corrections |
| Finance | Date and device/SIM filters, account details, activity totals, recent transactions and upcoming payments |
| Devices | Linked phones, labels such as Personal and Office, SIMs, last sync and revoke action with plain-language scope |
| Settings | Appearance, privacy and notification previews, optional OTP consent, storage and cloud retention, account deletion |

Show actionable states for role loss, pending approval, offline work, failed send, suspended sync and empty search. Keep OTP previews private by default. Use sparse copy and omit protocol numbers, technical dashboards and simulated capabilities. Use fictional data in screenshots and demos. Keep visual polish subordinate to reliable message reading and sending.
