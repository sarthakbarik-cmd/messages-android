# Sync behaviour and open protocol decisions

This document specifies required outcomes and a proposed implementation shape. The wire format and cryptographic protocol require review before development of cloud message transfer.

## Proposed flow

1. Install on both phones and grant the default SMS role. Sign in with the same Google account for cloud sync. Bootstrap the first trusted installation using the reviewed enrolment design.
2. The new phone requests pairing or presents a pairing code. An existing trusted phone confirms the request. Expire or reject unapproved requests and never grant decryption access solely from Google sign-in. Let users label each device and identify its SIMs.
3. Record local receive or send outcomes and capture eligible changes in a durable outbox. Apply role, consent and retention checks before preparing an upload and again before retry. Encrypt eligible payloads on-device and persist them through an authorised write.
4. FCM carries an opaque change hint. Fetch incrementally using a server-defined cursor and deterministic ordering, with catch-up on reconnect, launch and scheduled work. Apply each accepted event idempotently and persist applied state with cursor advancement. Keep local queueing, cloud acceptance and recipient application distinct.
5. Reconcile after restart and tolerate duplicated hints, repeated uploads, reordered events and lost acknowledgements. Preserve stable source identity across retry while allowing two genuinely identical SMS to remain distinct. Preserve historical SIM provenance after SIM changes. Avoid guessing a phone number from subscription metadata.

## State and lifecycle

Candidate event classes cover incoming/outgoing SMS, read status, pins, archives, manual organiser category corrections and deletion markers. Define conflict rules for concurrent edits, retained deletion markers and a full-resync path when the cursor expires. Use tombstones or equivalent version fencing to prevent resurrection from a stale outbox. History import is opt-in and must respect the current privacy policy. Define history access for newly paired devices as part of the key review.

Normal SMS cloud retention defaults to **365 days** and is configurable. **24 hours for OTP cloud retention is a proposal.** Treat OTP eligibility independently from normal SMS. A consent change must fence uploads and cached sharing paths. Define the scope of deletion and queued cancellations when the user withdraws consent before enabling the feature. Verify eligibility on delivery after offline periods so expired OTPs and SMS are withheld even when storage cleanup is pending. Decide expiry anchor, clock authority, how retention edits affect existing envelopes and how late or imported data is treated.

Separate expiry enforcement from physical cleanup. Firestore TTL deletion is asynchronous. The service must withhold expired records at the access boundary and handle reconciling retained caches and deletion requests. Cloud expiry leaves the original carrier SMS on its receiving phone. Distinguish cloud cleanup and account deletion from any explicit operation that would change provider history. [Firestore TTL documentation](https://firebase.google.com/docs/firestore/ttl)

When either phone loses internet, queue or catch up within the approved eligibility window. Power-off, force-stop, Doze and OEM background limits can delay processing. Measure the blueprint's proposed 1–5 second favourable-network OTP goal on real devices when OTP sync is approved. Report observed distributions and misses. [FCM message lifespan](https://firebase.google.com/docs/cloud-messaging/customize-messages/setting-message-lifespan)

Remote send is deferred. Before implementing it, review source SIM approval, command freshness, duplicate submission, ambiguous carrier outcomes and UI confirmation. MMS attachment sync is a separate decision.
