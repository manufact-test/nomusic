# Delivered checkpoint — 20 December 2026

CELIKOM Extension0.4.110 — shared account bonus rules and admin grouping
Source2c684f97a5e0353e31d16ddae735ee7afcf69553.
Songs2%/20%; friends10%/20% after first actual paid confirmation; total40%.
Independent indefinite carry; no two-invitation limit. Editable friend rate/cap
appends immutable versions, preserving old first-payment rates and caps.
Admin owner+CSRF+optimistic version; independent collapsed settings/history;
friend-only accounts included;25-item pagination in each history.
Extension uses separate typographic song/friend/current/carry rows. Removed
stale payment-unavailable sentence. Audio, Android and Windows code unchanged.
Shared optional /rewards fields documented in docs/api/REFERRAL-ACCOUNT-BONUSES.md.
Legacy /referrals response remains backward compatible with installed clients.
582 tests/build/manifest/security PASS. Full PHP8.3/MySQL8 CI50610264162 job156164808519
PASS including seven friend integration cases and admin permissions/settings.
Extension native build50610264169 attempt2 job156165676448 PASS; attempt1 native
MSE playback fixture failed, retried once without changing runtime/test code.
Full CI's native decoded-media and popup UI also passed for this exact source.
ZIP2519059 bytes SHA256aa2de3e42273cc0171c3dd4f36d16d8f0d2b19dbee4cab7c171b4e61709494a9.
Backend deployed source2c684f9 through maintenance50611324621 job156168117627.
Independent spool attempt2 verified. Fresh encrypted API database snapshot restored
in a network-isolated disposable MariaDB container,45 tables, before mutation.
Migration023 applied through existing administrative DB socket; runtime CRUD-only
rights unchanged. Existing song policy confirmed enabled2%/20%,version5.
Only FEATURE_REFERRAL_ATTRIBUTION enabled; other public feature flags identical.
Anonymous account endpoints remain401. No production users/payments/grants created.
Root-private encrypted snapshot, file/env rollback copies and receipt retained.
Mirror service returns nonzero after fetching reviewed main; no service repair or
trust-gate weakening: operation independently requires reviewed main ancestry,
pinned source hashes and trusted spool receipt. Two earlier attempts stopped on
mirror exit; one snapshot attempt stopped on runtime CREATE denial before files
changed. Corrected deployment uses existing admin socket without broader grants.
Private owner approval989d9e09eb5840f9758a8b63519b333169c8fa89.
Delivery50611476035 job156168587019 PASS; trusted current-owner receipt matches
source/run/attempt/size/hash, owner-only channel and https_verified=true. Both
versioned and latest HTTPS URLs return401 anonymously and authenticated200 with
exact byte/hash match. Owner URL:
https://celikom.com/downloads/extension/celikom-extension-0.4.110.zip
No customer/Store/public-stable publication; public_stable remainsnull.
Owner's installed UI/listening acceptance for0.4.110 is still pending.
Previous owner0.4.109 source21174517c26798f483eb7999fc9434af2dda9b48 remains rollback
ZIP. Shared backend file/env rollback copies are private; additive migration023
must remain rather than dropping account/policy history on rollback.
Payment provider/checkout/redemption are not activated in this release. First real
payment acceptance remains pending actual provider integration; fixture tests
are not claims of a live payment. Windows/Android UI changes belong to their chats.


## Historical implementation checkpoints (superseded by delivery above)

## Current candidate — editable friend rules and grouped admin history

20 December 2026: owner confirmed editable friend percent/monthly cap, ONLY for
new awards. This section supersedes earlier no-schema/staged implementation notes.
Migration023 adds append-only friend rule versions; default10%/20%. Each first
trusted paid receipt selects its effective historical rule, so settings changes
cannot recalculate prior credits. Server-side limits retain separate category
ceilings20% and combined40%. Referral rate/cap edit requires owner+CSRF+expected
version and writes the existing audit log. No production data has been changed yet.

Admin rewards now has separate song/friend settings. Each lazy-loaded account
has two initially collapsed histories, За песни and За друзей; independent
pagination retains account context. Friend-only accounts appear too. Existing
song moderation/allocations remain intact. Shared rewards API has optional
friend_rewards plus combined totals; the extension uses separate typographic
rows. Legacy referrals response stays compatible with installed older clients.

582 extension tests, local build, manifest validation, repository lint and security
passed. Full PHP/MySQL and native-browser CI must run again for THIS expansion;
previous 0c2647 source passed both but predates editable policy/admin changes.
Owner delivery remains0.4.109. Do not approve any previous0.4.110 spool candidate.

Actual paid checkout/redemption is not activated by this work. Genuine trusted
first-payment evidence is required; registration, trial, and promo do not qualify.
Windows and Android source/UI builds are untouched. Their separate chats should
consume the optional fields documented in docs/api/REFERRAL-ACCOUNT-BONUSES.md.

## Implementation candidate — shared first-paid summary (not live yet)

New ReferralBonusService is a READ-ONLY projection of existing trusted billing
payment/event/entitlement ledgers and immutable registration attribution. It
counts distinct qualifying invited accounts once, ignores revoked/foreign/non-paid
or unverified evidence, and computes10%/20%/indefinite carry. No new schema or
balance mutations; no fake financial grant or payment endpoint. A full refund or
chargeback makes that payment ineligible; another genuine valid payment of that
friend can still support at most one10% credit. Actual discount redemption remains
unavailable until payment integration, just as existing song allocations do.

GET /rewards adds friend_rewards and combined summary fields; old song fields
and old /referrals qualification contract remain unchanged for compatibility.
Extension consumes and validates the new optional summary, displays songs and
friends in separate rows with current/future amounts and combined cap40%, and
clears both on account change. Older servers without these fields still work.
Windows/Android share the same account API, but their independent active UI builds
are NOT changed here. Do not claim those installed screens already show new rows.

582 extension tests/build/manifest/security pass locally. New disposable PHP/MySQL
integration tests are added to the existing full CI. PHP was not available locally;
these runtime tests and production deployment have NOT yet passed. Invitation
feature is still disabled live. Owner ZIP0.4.110 has not been delivered.

## Authoritative owner correction — 20 December 2026

The owner has now answered the commercial questions. Songs2% each/cap20% per
month; each distinct friend10% after first real payment/cap20% per month; sum
up to40%. Indefinite separate carry to following months until used. Additional
friends continue earning10% each; two is an application cap, not invitation or
award-count limit. Old three-friends/50%/12months is SUPERSEDED, as are the
unanswered-question notes below. No remaining question about registration vs
payment: owner explicitly chose first real payment.
Read docs/api/REFERRAL-ACCOUNT-BONUSES.md as the current contract. Preserve song
approval and existing balances; do not backfill or invent a new qualification.
Friend functionality and actual three-client UI remain unfinished. Preliminary
0.4.110 UI source has not been delivered; installed owner version is0.4.109.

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
