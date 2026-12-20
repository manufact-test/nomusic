# Account-level friend bonuses — current gap and required shared contract

20 December 2026. Owner requires shared-account referral bonuses on all clients,
shown separately below approved-song rewards in the extension. This is a
verified gap/task contract, NOT a completed implementation.

## Verified current state

- Public live config: features.referrals=false; features.rewards=true.
- ReferralService binds one invited account to one referrer transactionally;
  repeats do not create another attribution; self/second binding are rejected.
  Attribution uses user_id, not a local installation. It is gated off in live.
- GET /api/v1/referrals is bearer-scoped to the current user, not query user_id.
  Current summary: registered_count plus qualified_count=0,
  qualification_available=false, reward_available=false, discount_active=false.
- GET /api/v1/rewards is the separate approved-upload ledger/allocations summary.
  It does not contain friend bonuses. Do not mix friend counts into song totals.
- Extension auth-broker currently explicitly requires false qualification and
  zero qualified_count; enabling real positive values without coordinated
  compatibility work would make this old client reject its benefits response.
- Windows CelikomApi.cs uses the same signed referrals/rewards/code endpoints.
  Android active development lives on separate branches; main's Android handoff
  is historical. No claim that current APK referral display was verified.
- BillingAdapter is a contract, not a registered real provider. Verified payment
  webhook/payment ledger foundations exist, but no first-paid referral award
  hook or refund/chargeback qualification correction is implemented.
- No production DB query, test-account registration, payment or reward mutation
  was performed by this audit.

## Existing accepted rule

Issue #13: registration -> trial -> first confirmed real payment; three
qualified paid friends -> 50% discount for twelve months/payment periods.
Registration, promo/forever access and trial alone cannot qualify payment.
Money confirmation must come from verified provider events; clients cannot
supply paid/qualified/discount claims.

## Required implementation, after the missing decisions

- One server-owned policy and idempotent account-level qualification/award
  ledger, independent of which client registered/invited/paid. No per-device
  balances or local award calculation.
- Consume confirmed payment evidence once per distinct invited account, with
  duplicate/out-of-order notification handling and refund/chargeback correction.
- Confirm stacking with song rewards and repeat-group behavior with owner.
  These were asked in chat and remain unanswered at this checkpoint.
- Version/backward-compatible API summary for counts, eligibility, awarded
  discount and term. Keep song and friend ledgers separate. Older strict clients
  must not fail the whole account/rewards panel after schema activation.
- Extension: separate labelled friend section below song rewards, based only on
  shared summary. Keep typography and remove the stale payment-unavailable copy.
- Coordinate actual Windows/Android consumers/builds before claiming all three
  installed clients display the new states. Preserve their active audio branches.
- Disposable DB tests: separate clients of same account, duplicate events,
  three distinct first payments, self/rebinding rejection, refund/chargeback,
  isolation between accounts and no client financial grants.
- Before enabling production attribution/qualification: current snapshot and
  isolated restore check; append-only migrations, preserve accounts/sessions/
  existing policy/allocations. No fabricated real payment or backfill.
- No public/Store release authorized here. Do not call mere flag enablement a
  working financial mechanism; actual payment input remains a separate dependency.

## Independent work already complete

Preliminary extension0.4.110 text/typography changes in cde0773b preserve existing
server values and audio; 580 tests/build/manifest/security pass locally.
This is not yet a delivered owner release or a working friend-bonus feature.
