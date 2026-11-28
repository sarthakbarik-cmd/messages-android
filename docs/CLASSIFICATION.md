# On-device classification and finance

Start with deterministic, versioned rules for Indian SMS. Use normalised text, sender patterns and contextual evidence. Keep the original text for display. Treat sender IDs as clues rather than proof of authenticity. Support OTP, transactions, bills and reminders, telecom, travel, delivery, government/service notices, promotions and a general or unclassified state as working rules become available.

Evaluate privacy eligibility before enqueueing a message for sync, including during history import and retry. Treat suspected OTPs conservatively when consent is absent. Manual organiser corrections affect display and can sync as encrypted preferences. They must never override OTP protection or expose a code via push, logs or previews. Define how classifier changes and ambiguous cases affect eligibility before launch.

For finance, parse amounts into exact currency minor units and preserve direction, status, source device/SIM, available date and masked account clues. Account suffixes can collide. Use issuer and account hints and leave ambiguous records unassigned or correctable. Track pending payments, balances, failures and reversals separately from settled transactions. Deduplicate only when evidence supports the same transaction. Preserve source provenance and avoid inflating totals when both devices receive alerts for one event.

| Fictional fixture | Expected outcome |
| --- | --- |
| A/c debited by INR 500 via UPI | Completed debit ₹500 |
| INR 25,000 credited via NEFT | Completed credit ₹25,000 |
| Premium of Rs. 2,000 will be deducted | Upcoming payment ₹2,000 |
| UPI transaction failed | Failed transaction excluded from completed totals |
| Available balance Rs. 50,000 | Balance information excluded from cash flow |
| You have used 50% of your data | Telecom update |
| Your verification code is 000000 | OTP, excluded from finance |
| Get a personal loan of ₹5 lakh | Promotion excluded from finance |

Cover UPI, NEFT, IMPS, RTGS, card statements, insurance, utility bills, recharge, deliveries and railway alerts. Add cases for Indian digit grouping, texts with several amounts, missed or repeated alerts, malformed text, reversals and multilingual messages. Surface uncertainty and allow corrections. Preserve manual finance edits across rule upgrades in the local database. Derive all finance records and totals locally. Expenses by category, internal-transfer matching, CSV, comparisons and budgets remain later candidates.
