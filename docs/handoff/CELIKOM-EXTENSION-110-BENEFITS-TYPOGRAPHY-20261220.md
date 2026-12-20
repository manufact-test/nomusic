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
