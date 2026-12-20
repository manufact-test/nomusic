# Shared account bonuses — authoritative owner rule, 20 December 2026

This document supersedes the older three-paid-friends ->50% for12months rule
in Issue13 and historical Stage12/checkpoint documents. Do not restore it.
Owner explicitly corrected the commercial rules in the extension conversation
on20December and then confirmed qualification after the friend's FIRST REAL
PAYMENT (not registration/email confirmation alone).

## Exact accepted amounts, separate caps and indefinite carry

| Category | One eligible contribution | Per-account calendar-month cap |
| --- | --- | --- |
| Approved unique uploaded song | 2% | 20% |
| Distinct invited friend's first confirmed real payment | 10% | 20% |

Both categories add: maximum40% in one month. Their caps are independent: unused
friend capacity cannot increase the song cap, nor the reverse. More than two
qualifying friends may be invited/paid in a month; only20% of friend credit is
applicable that month, the rest waits. There is NO limit of two registrations or
qualifications, and no loss of credit above the cap. No fixed12-month duration.

Every song adds2%; every distinct qualifying friend adds10%, including friends
beyond the first pair. Excess is preserved through as many following calendar
months as needed, independently in each category, until used under those caps.
Do not silently replace separate20%/20% caps with a shared pool of40%.

Examples (assuming sufficient future qualifying payment periods):
-15songs =>30%:20% for one month,10% for the following month.
-5paid friends =>50%:20%,20%,10% across successive months.
-Both together =>40%,30%,10% total across those months.
-Songs30% and friends0% =>20% then10%; never30% in the first month.

Existing song awards require actual moderation approval of a new eligible upload,
not selecting/submitting a file. Historical approved-song ledger, policy values,
carry allocations, users and access must not be reset or recalculated/backfilled.
Friend registration, trial, promo/forever access and client assertions are NOT
real payments. Each distinct invited account earns at most one10% credit from
its qualifying first confirmed payment; duplicate provider events do not repeat
it. Trusted provider evidence, reversal handling and account isolation are needed.

## Owner's requested UI and account scope

One server-owned account balance and ledger apply to extension, Windows and
Android regardless of which device invited/registered/paid. No local device
award calculation. Extension shows friend bonuses separately BELOW song bonuses,
with separate credited/current-month/carry rows. Apply Russian typography and
remove the stale last sentence about payment being unavailable.

## Verified implementation gap at this checkpoint

Live config read on20December: referrals=false, rewards=true. ReferralService
implements immutable account attribution but summary returns qualified_count0,
qualification_available=false/reward_available=false/discount_active=false.
There is no first-paid award hook. Song RewardService aggregates only upload
rewards. The real billing provider is not registered in Application. Therefore
friend bonuses are NOT yet working; typography/source0.4.110 alone is not delivery.

Extension's old auth-broker requires false qualification and zero qualified_count;
new positive data requires a compatible additional summary or versioned API,
not silently breaking old installed clients. Windows CelikomApi.cs uses the same
signed referrals/rewards/code endpoints. Current Android APK UI was not audited;
main's Android handoff is historical and its active branch is separate.

Next implementation must preserve legacy contracts, add shared friend credits and
separate summaries, connect only trusted first-paid evidence, and test duplicates,
multiple friends/carry, source caps, reversals, multiple devices and isolation.
Real-price redemption/payment integration and actual installed-client UI must be
verified before claiming all three clients ready. No fabricated real payment.
Production rollout needs current backup/isolated restore and append-only migration.
No runtime server changes, financial grants or production DB queries occurred
while identifying this gap. Owner release remains0.4.109;0.4.110 source is staged,
not delivered. No customer/Store publication authorized.
