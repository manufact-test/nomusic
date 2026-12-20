## Owner scope expansion — NOT a completed referral release

Later in this conversation the owner requires WORKING shared-account friend
bonuses and a separate display below song bonuses, across extension, Windows
and Android. The earlier text-only scope below is superseded. Source
`cde0773b89a1bcff15708b73326cccc7aae10dba` is preliminary UI work only; no
0.4.110 owner approval/download delivery has been performed. Do NOT report
friend rewards ready or deliver this alone as the requested completed feature.

Issue #13 and docs/decisions/CHECKPOINT-2026-10-11.md specify three distinct
friends with first verified real payment -> 50% for 12 months/periods.
Registration/trial/promo are not paid qualification. Issue #12 still records
the real-payment dependency; the live Application has no provider adapter
registered. Current feature flags are referrals=false, rewards=true.

Two concrete unanswered business rules were asked through async user input:
1. Friend 50% with song rewards: maximum of the two, or additive capped at100%?
2. Each following group of three paid friends adds twelve months, or one reward
   per account only?
Do not invent these terms. Continue independent preparation/audit while waiting;
do not issue/apply financial rewards until terms and trusted payment input exist.

See docs/api/REFERRAL-ACCOUNT-BONUSES.md for verified current and required shared
contract. No runtime server/client-platform changes beyond the preliminary
extension typography were made. Working installed owner version remains0.4.109.

# Extension 0.4.110 — benefits typography and referral verification

20 December 2026. Owner asks to verify whether friend bonuses appear in Bonuses
and friends, apply Russian typography, and remove the final payment-unavailable
sentence. Scope is extension presentation and read-only verification only. No
new reward rates, financial grants, billing/referral enablement, server changes,
other platforms or audio changes. Another private owner package is implied by
this installed-extension UI request. No customer/Store publication.

## Findings

Read ReferralService::summary/bindRegistration, RewardService::summary,
auth-broker benefits and existing referral/benefits tests. Registration attribution
and registered_count are implemented as a separate server mechanism, conditional
on the referrals gate. Referral summary currently returns qualified_count=0,
qualification_available=false, reward_available=false, discount_active=false.
There is no friend-payment qualification/award issuance implemented in that
service. Reward summary shown here aggregates approved-upload rewards only.

Independent read-only GET https://api.celikom.com/api/v1/config on 20 December
returned features.referrals=false and features.rewards=true. Thus invitations
are disabled on the current service, while song rewards are enabled. Friend
bonuses are NOT being silently added to this balance, and the extension cannot
enable them by changing text. Existing source fixtures cover account-bound code,
registration attribution, duplicate/self-referral rejection and no unearned paid
qualification. No production database query or synthetic registrations/payments
were performed, and PHP server tests were not run against production.

## UI change

Remove `Оплата пока недоступна.` from the upload-reward explanation and remove
the equivalent hardcoded payment-unavailable suffix from the invitation count
text. Preserve the actual server amounts, monthly cap/carry and payment-based
start of validity. Do not promise referral rewards or live billing.
Apply nonbreaking spaces after short Russian words and before em dash, and
narrow nonbreaking spaces between numbers and percent signs. Use textContent,
not HTML. Referral code/copy/share values are untouched. Typography applies only
to this benefits explanation/count, not the player or other account flows.

580 existing extension tests pass after expected typography updates; build,
production manifest and security pass locally. No new tests for a reversible
text-only change. Core VERSION/package/manifest/lock metadata bumped only.
No runtime playback, auth/billing logic, API, server or Android/Windows changes.
Source/build/independent private-delivery proof follows below when verified.
