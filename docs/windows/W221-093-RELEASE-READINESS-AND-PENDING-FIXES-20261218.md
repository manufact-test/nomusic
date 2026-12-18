# W221 — 0.24.93 release-readiness audit and pending batch (18 Dec 2026)

## Owner scope and freeze

Owner installed signed0.24.93 over0.24.90 and supplied diagnostics generated
08:23:49UTC /11:23:49Moscow plus screenshot of stale admin waiting status.
Collect all findings; DO NOT implement fixes, change playback/auth/billing flags,
make a new installer or release until owner approves the combined batch.
Only read-only audit ops and this task list are authorized now. Keep main.

## Diagnostic evidence and its limits

Input: `Вставленный текст(20261218-082359).txt`, Library
libfile_bc43044a5a2481918a6313dbb35e8579 (read direct attached scratch copy).
No credentials/URLs copied into this document.

- App0.24.93.0, Yandex5.132.0.r22696840, native ACTIVE,
  NativeModuleMatchesApp=true, signed in, bridge enabled.
- Fresh foreground process08:22:17UTC; capture08:23:49, ~92seconds.
  Earlier AUTO_RESUME/HOST_NOT_READY and waiting-update events belong to old
  process/history. They do not prove the .93 session is stuck.
- Native install request08:22:25 ->OK08:22:36; hook attached08:22:42.
- Tracks137836982/26114777 get no catalog grant and use original, expected.
 132465315 and48591944 receive approved grants/mapped replacement. No new
 wrong-source ownership/decoder/CORS/403 rejection/event-loop stall logged.
- Explicit Stop08:23:26 -> original restored. Start08:23:30 -> approved grant,
 replacement reload OK08:23:32. These events support successful state transitions,
 not independent proof of the sound heard. Five PLAYER_NET_FAILED are around
 explicit Stop/reloads/range changes; no decoder error proves they are crashes.
- Diagnostics explicitly lack audible proof. Cannot accept long listening,
 VPN switching, end-of-trial or all edge cases from ~92seconds on owner promo.

## Confirmed defects for next approved batch

1. UI: remove obsolete red `Яндекс обновился. Нажми «Старт», чтобы безопасно
 переподключиться.` on ready/completed update path (owner image8). Keep normal
 Start/connecting UI and genuine security/update errors. Do not mask failures.
 SourceUserFacingPlaybackHealth.Host +CompactPopup host transition presentation.
 Validate ready idle/starting/connected and real unsupported/error cases.

2. Admin manual-install reconciliation: screenshot still waits .90->.93 even
 though .93 is running. Diagnostic rollback journal Healthy targets .90/seq37,
 previous .89/seq36. Manual overlay bypasses a NEW supervised transaction.
 MainWindow.UpdateDelivery.ConfirmStableDeliveryHealth confirms ONLY matching
 SupervisorHealthy target; old .93 delivery entry never closes after overlay.
 Fix must independently authenticate current installed manifest AND all installed
 payload bytes before acknowledging manual install. Record distinction between
 manually verified install and supervised health; never fabricate SupervisorHealthy,
 reset/erase security journal, relax signatures or lower consumed sequence.
 Test overlay .90->.93, supervised update, late old report, offline/retry,
 current version text with wrong bytes, account switch. Admin must not accept
 version string/process launch alone as proof. Do not alter owner rows manually.

3. Strict pre-login Start UX differs from owner's requested disabled button:
 PlaybackStartGate.CanAcceptStart lacks signed-in argument. MainWindow.StartAction
 DOES reject unsigned playback and opens account panel; no access bypass found.
 But button is clickable before sign-in. If owner keeps strict requirement,
 disable it until verified sign-in; keep route/account checks as separate defense.
 Expired signed-in Start currently makes fresh server check and denies access;
 decide clear renew/account navigation without accidental activation.

## Verified access implementation

- Email+password and six-digit mailbox verification required. No account session
 from unverified registration. Wrong-code limit5, password hashing, access/refresh
 token hashes, refresh rotation/replay revoke, Windows DPAPI storage.
- Trial starts only on FIRST explicit Start/auth-activate, not email entry/login.
 One locked account row ->exact259200seconds using DB clock, unique account trial,
 ledger identity must agree. Reinstall/retry/device switch/local clock cannot reset
 same account's trial. Incidents legitimately compensate service downtime.
- Every Start checks live server. Active bridge polls entitlement (healthy15s),
 denial disables bridge. Network recovery needs fresh allowed same-account result;
 stored login, cached grant, VPN flag or startup preference do not create access.
- Server rechecks entitlement on resolve AND signed audio/Range requests. URLs
 expire at earliest URL TTL/session/trial/subscription deadline. HMAC covers exact
 resource/version/deadline/session; old sid-less beta signature cannot bypass
 account enforcement. Trial/subscription expiry and revoked session deny new bytes.
 Already buffered audio/current open stream can finish; no promise of instantaneous
 deletion of all received bytes at an exact expiry second.
- Subscription label code displays `Подписка до <date,time> (Москва)` from server.
 Receipt/ledger exact identity, paid interval/refund logic implemented; see blocker.

Proof: exact .93 source62afff54 CI50252737167 job154991853315 SUCCESS,
PHP8.3.38/MySQL8 disposable DB. Auth, email verification, exact expiry, race,
revocation, signed Range, billing signature/replay/refund/chargeback tests PASS.
No test data/payment/email on production. Local source server unchanged since
that CI; actual Windows604 contracts include trial/denied/expired/access recovery.

Public read-only audit18Dec: /config auth=true entitlement=true, billing_views=false;
no bearer -> entitlement401, me401, resolve401; audio without signed token403.
Live root read-only audit50257154916 SUCCESS, transaction explicitly READ ONLY:
auth/entitlement ON, paid_entitlement OFF, billing_views OFF, mail_ready=true,
billing_payments rows0, account_trials rows2. All10 selected auth/entitlement/audio/
billing service files match main; Application.php whole-file differs, check protected
route/method scopes separately before concluding deployed security logic matches.
No account/grant/config/database mutations, no email sent and no charge made.

## Commercial blockers / policy decisions (not tiny Windows UI fixes)

4. P0 paid launch: current live real payment integration is NOT ready. Paid
entitlement flag OFF,0 payment records; Application has no real checkout/webhook
routes and BillingAdapter has no production implementation. CI uses test-only
adapter. Cannot promise paid email automatically works or enable flag blindly.
Need intended payment-provider integration and genuine sandbox/end-to-end payment,
confirmed/refunded/expired lifecycle and current account binding before paid launch.
Do not confuse owner perpetual promo with working subscription acceptance.

5. Anti-abuse limit: one trial per verified ACCOUNT, not one per human/computer.
New verified emails can get independent trials; IP/email registration quotas slow
abuse but do not prevent repeated trials. Same account supports multiple devices;
no enforced simultaneous-device/session cap found. Decide desired policy first;
no silent hardware fingerprinting or limits on legitimate existing users.

6. GitHub repository remains PUBLIC (live metadata18Dec:private=false,
visibility=public). Source is downloadable now. Owner previously required private
repository before public commercial distribution; include in launch checklist.
Closing repo does not replace server authorization or prevent recording/exporting
already-authorized audio. Do not promise absolute piracy protection.

## What not to change

No audio renderer/decoder/source mapping/queue/Next/Seek/VPN recovery edits based
only on this short diagnostic. No production billing enable, account changes,
new trial, real charges, email send, build or publication as part of this audit.
Collect owner's remaining observations, then agree on batch and acceptance.

## Deployed source drift boundary and final audit checkpoint

Second read-only root audit50257395889 SUCCESS. Application.php protected scopes
account gate, legacy-token bypass gate, entire resolve+audio routes, entitlement
route each byte-for-byte match main (SHA256 slice comparison). Whole-file drift
is outside these checked scopes; before wider backend rollout compare/reconcile
remaining deployment differences rather than overwriting live Application.php.
Do not call whole deployed backend identical to main.

Checks complete for this audit. Findings collected, NO functional fixes/builds/
payment/feature/account changes performed. Await owner remaining observations and
explicit approval of combined implementation batch. Public0.24.93 remains as-is.

## Owner decisions and three-client account check

Owner CANCELLED item3 (disable Start before login): keep existing clickable
Start that navigates to account and never authorizes unsigned playback. Do not
implement a new disabled-button rule in the combined batch.
Payment connection will be finished separately with owner; do not activate it
or start another integration task while collecting Windows observations.

Owner explicitly REAFFIRMED one account for Windows+extension+Android, shared
72h trial and future paid subscription. Multiple legitimate devices/clients are
INTENDED, not abuse; no new concurrent-device restriction is requested.
Prior new-account concern referred to DIFFERENT verified emails, not signing
into the same existing account on another client. Do not mislabel intended
cross-device use or require separate per-platform payments/trials.

Checked Windows CelikomApi and extension auth-broker: same API auth/activate
and entitlement routes. Checked REAL native Android A1 experimental source
b66c11c7b72a16bb3f04498c69e015d238121cc8 (not only obsolete spike):
NativeOwnerControlPlane ORIGIN=https://api.celikom.com; login uses email/password
and device-specific installation; start uses auth/activate, preview entitlement.
NativeOwnerSession stores independent encrypted device session. Same shared
server resolves verified email to canonical users.id; TrialService and
PaidAccessService key access by USER, not installation/platform/session.
Therefore all three share one account entitlement/deadline. New device login
cannot add another72h or consume/reset another client's session. This is code
and prior multi-device CI proof, not a new physical three-device acceptance or
proof of connected live payments (still OFF as observed above).
