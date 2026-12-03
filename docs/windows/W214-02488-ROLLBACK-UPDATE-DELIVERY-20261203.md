# W214 — 0.24.88 / sequence 35

Owner authorized ALL queued work, direct main and normal customer OTA. No manual
EXE-first acceptance required; keep protected production deployment approval.

## First change: controlled W211 behavior rollback

Restore pre-W211 RefreshCompactAccessAsync transient-failure disable/resume and
heartbeat handshake from 5ac8349938f82069e8122781b1d4802653ada389. Keep independent
Origin/BridgeToken session invalidation safeguards. EntitlementCheckRecovery is
restored from that same source; remove obsolete W211 keep-enabled expectations.
Do not change W210, renderer/decoder, source mapping, queue, prefetch, Next/Seek,
audio authorization, or Yandex compatibility approval contracts.

Owner's .87 diagnostic reports VPN + simultaneous Next followed by repeated
START/FAST_PAUSE and inability to resume/change music. Mapping/206 are not audio
proof; current session has no W211 NETWORK_RECHECK_PENDING marker. Rollback is
an owner-requested controlled experiment, not a proven causal fix.

## Yandex UI

Four messages only: latest installed/no updates; preparing CELIKOM after Yandex
changed; local download; failed/automatic retry. No Yandex action buttons. Same
nested accordions; preserve CELIKOM controls. Remove internal stages/full green
bar and revision suffix from the product UI. Remote CI downloading a vendor
archive is preparation, never a download to the user's computer. A local download
status is reserved for an actual local download; no fake percent/stage progress.

Latest label requires matching fresh official latest.yml and exact compatible,
applied native state (or a recent ready status for the exact version). A trusted
older catalog entry alone cannot prove latest. Client metadata checks every five
minutes. Remote scheduled checks remain GitHub best effort, no invented ETA.

## Durable device outcomes and follow-through

DPAPI per-account/origin/installation report journal, separate from security
rollback journal. Exact target identity, current/target, attempt UUID/count,
failure count/last reason, revision, timestamps and next retry survive exit.
Reports POST /api/v1/update-delivery using existing authenticated session; server
binds account/device exclusively from session. Highest revision wins, retries
idempotent, success terminal, failure evidence retained on recovery. Reports
cannot grant access, trust, installer execution or downgrade permission.

Admin owner/moderator Updates view: success/pending/error counts, filters, concrete
accounts and installation IDs, versions, stage, attempts/error, next retry and
last contact; recovered status says «Установилось после повторной попытки».
Success CELIKOM requires existing authenticated Supervisor Healthy journal and
actual current version, never setup launch/download. Yandex metadata and exact
applied native integration remain distinct; no audible-success inference.

Auto retries use bounded backoff and existing partial Range cache. Pending
verified CELIKOM packages wait for normal Yandex exit + no fresh heartbeat +
known native state, then use unchanged signed coordinator. Previously approved
exact Yandex vendor updates can apply at that same idle point without invoking
interactive Start or launching/closing Yandex. New first installations retain
consent. Native process races must fail closed without CloseMainWindow.
ManualRecovery/consumed-target protection remains unchanged: report individually
as blocked/needs help, do not replay same failed sequence or invent eventual
success for permanent failures. Newer signed releases remain discoverable.

Diagnostic unknown-version cause: export regex rejected genuine .r revision
suffix, although host probe had the version. Accept bounded vendor revision in
private diagnostics and support sanitizer; product UI keeps short version.

## Validation and release — pending

Local repository lint and 15 existing automatic compatibility tests PASS.
New Windows journal regressions cover restart, stale ack, separate accounts,
retry UUID/count, retained failure on recovery, terminal success and backoff.
New disposable MySQL test covers duplicate/out-of-order reports, device isolation,
retained failure, admin rendering, strict payload and unauthenticated rejection.
Require Windows integration, x64, W188 and general CI before promotion.
Align all 0.24.88/35 release surfaces, fresh signed owner build, independently
verify SHA/P256/latest/manifest/PE/source, then promote EXACT bytes through normal
protected Floki production path and verify public HTTPS. Refresh this document
with actual results; do not claim server deployment or OTA live until observed.

0.24.87 is public: protected run 47158835868 succeeded and customer-stable record
is now .87/34, installer SHA 3eabc4f38f5d4691bdd935d3cc53c6de8635106ae7a1d71c42158823ab27a763.
Owner diagnostics confirm .87 launched and Supervisor Healthy, but owner rejected
playback after VPN+Next. Historical W211/W212 no-revert and pre-owner-publication
instructions are superseded by this explicit W214 owner authorization.

## Intermediate signed candidate — OBSOLETE, do not release

Source 954a7604186eb518bc322cecdd97fd32f95a1155; owner run 47193607769 SUCCESS,
new compile/sign, no owner artifact reuse, production jobs SKIPPED.
Version 0.24.88 / sequence 35, installer 85,209,399 bytes.
Installer SHA256 b1151915d89b3f44226c20f8c54eea5e29ca514e2c10a08180b88498fe286aee.
Transfer artifact 15769821489, outer SHA256
230ee8a3b9199a94b7a386ae0c1e42dc308086650a8096e8dca269eee9d19c74.
Inner six-file transfer SHA256
ac9212230a10ca16a9cf36af8e60400547ec85d26579569740df2c41ec13d1b3.
Manifest SHA256 22b38f1d184efe52f5486f76575f9543ae207d63127e6fe3d00e1e4e09040170.
Independent verification checked outer digest, exact six-file layout, both P256
signatures and immutable/latest bytes, production key fingerprint
46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95,
manifest package length/hash, actual PE VERSIONINFO resource referenced by PE
resource directory: Company/Product CELIKOM, FileVersion0.24.88.0,
ProductVersion0.24.88. Manifest expiry2026-12-10T20:14:04.775Z.
Stable artifact15770060465 (contains the duplicate full installer; transfer used
for independent download to avoid it). This proves release identity, not audible
playback or production availability.

Required final-source checks: Windows integration47193607718 SUCCESS (including
Linux package job), x64 47193607857 SUCCESS, W188 47193607740 SUCCESS.
General CI47193607801 attempt1 hit an unrelated browser Runtime.evaluate timeout
at actual media in test-audio-gain-browser.mjs; failed verify job rerun requested.
No product audio or browser-test threshold changes made. Require rerun SUCCESS
including disposable MySQL delivery tests before server publication/promotion.

Server payload is staged locally in the existing one-shot maintenance request.
It parses all candidates before publication, uses surgical live-source anchors
preserving unrelated live patches, backs up originals privately, rejects a live
source race, applies ONLY additive migration022, atomically publishes API/admin
and checks HTTPS auth wall + health. No service restart or account impersonation.
Server deployment and protected .88 production promotion remain PENDING.

## Final release source — supersedes intermediate candidates

Final product source is 24f0bb38652ca278ae47508885099b881ac0b771. It includes the
prepared-native safe retry and durable exponential backoff even if a repeated
request fails before receiving a manifest. Obsolete target versions no longer
trigger retry after a newer version is running. Native target identity includes
exact shipped host/renderer hashes, stable across app-only version changes.
Diagnostic export accepts both 5.130.1.r22391770 and historical 5.126.1.0.
Admin missing-target rows retain the device's last known current version.

Do NOT promote artifacts from sources954a760,8ccc3a9,16430b7, including verified
intermediate owner run47193607769. All are superseded by final source24f0bb3.
Fresh final owner run47195984397 is building; no prior artifact reuse.
Required final runs: general47195984401, Windows integration47195984471,
x64 47195984366, W188 47195984440. Results still pending at this checkpoint.

Additive backend deployment commit9b68531fbe595f06d7c02ba5ad055ce8c600d716
runs through existing protected Floki maintenance environment. An added read-only
precondition waits for exactly these five runs to pass and verifies each head SHA
and main ancestry BEFORE the SSH administrative operation. It grants actions:read
only; existing environments/keys/production gates remain in force.

The new reporting mechanism starts with clients running .88. Older installed
clients cannot retroactively report their earlier local download failures. Once
a device has reported, later missing-target acknowledgements remain visible
alongside explicit per-device failures and confirmed/recovered successes.

## FINAL signed owner artifact verified (0.24.88/35)

Owner run47195984397 SUCCESS, source24f0bb38652ca278ae47508885099b881ac0b771.
Final installer85,196,349 bytes; SHA256
f9af3fb4d567f2116f72541a8261cdbe3e05dee4848bfaeb77c3358584473e0e.
Final transferartifact15770024299, outerSHA256
88e414062cf54d496fe8c7d37223388b6f71d0b35f3372f776c833c62dcd5cd1.
InnertransferSHA256 c04f37097b0a15ae444beb20814a5c5ba1d157ec561bbb8c40d6e2cd710721a1.
ManifestSHA256 962f8578a7aa73c69f422af8470f82a246ac3def1219e958d179f129c47771bf.
Independent final download verified all six files, pinned production P256 key,
both signatures and latest/immutable byte identity, package length/SHA and real
PE version resource. Company/Product CELIKOM, FileVersion0.24.88.0,
ProductVersion0.24.88. Manifest expires2026-12-10T20:27:07.307Z.
Stableartifact15770359015 is the duplicate larger owner package; final transfer
above was used for independent verification. Never substitute intermediate .88.

Final generalCI47195984401 SUCCESS (including MySQL delivery tests),
x64 47195984366 SUCCESS. Windows integration47195984471 attempt1 ran all597
Companion contracts successfully, then hit the historical W110 named-pipe test
IOException("The pipe is being closed") in WaitForReadyAsync, Program.cs264.
Failed-job rerun requested, no test weakening/product handshake changes.
Backend deployment47196310272 correctly failed at its CI precondition BEFORE
SSH when it observed this failed run; rerun requested to await corrected CI.

One-shot protected dispatcher windows-ota-88-protected-dispatch.yml waits for
exact final checks, signed owner and backend deployment SUCCESS, then requests
normal Floki production using EXACT owner run47195984397, version0.24.88/seq35.
The existing windows-stable-production approval gate remains mandatory. Do not
claim production availability until public HTTPS verification passes.

## Final checks and LIVE backend — complete

All final product-source checks SUCCESS:
- general47195984401 (includes MySQL update outcome/device/late-ack/admin tests);
- Windows integration47195984471 attempt2, both jobs SUCCESS,597 Companion
  contracts; unchanged historical W110 pipe simulation passed on rerun;
- x64 47195984366; W188 47195984440; fresh signed owner47195984397.

Backend deployment47198061928 SUCCESS from
fd7eabe75679dcbbfdf40ec4fd70ff0bebc36b1f. Private originals backed up at
/srv/celikom/migration/w214-update-delivery-c06ee77bf6b0b0c3. All6 candidates
parsed, only migration022 applied with existing Docker database administrator,
existing runtime account CRUD verified with zero-row statements, all files
atomically published, private admin rendered and public HTTPS health/auth
checks passed. Runtime DB credentials/DDL privileges remain unchanged.

Earlier backend47196310272 retry was refused by the existing stale-main guard
because the release preparation commit advanced main; no SSH mutation occurred.
Fresh47197357913 prepared files but stopped before publication because the
restricted runtime account cannot CREATE schema tables. Final deployment uses
the established container-admin credential path internally, no credential output
or added grants. These failed preparation attempts did not replace running API
files or alter music. No FPM/service restart, Yandex close/restart, user/session
impersonation, audio renderer/authorization or unrelated backend change.

Protected dispatcher now waits for SUCCESSFUL backend47198061928, not the failed
preparation runs. Publish exact owner47195984397 / installerSHA f9af3fb4..., no
recompile, re-sign or manual EXE delivery. Pending production run and public HTTPS
verification still need their concrete final state recorded below.

## Protected production promotion — concrete final handoff

One-shot dispatcher47198358000 SUCCESS from
 d979714c9e7c1cc7bf6dac679ad556530c8c438e.
Actual production run47198392947 is WAITING only on existing
windows-stable-production approval. Prepare job144582864072 SUCCESS, twice
printed verified .88/35 packageSHA f9af3fb4d567f2116f72541a8261cdbe3e05dee4848bfaeb77c3358584473e0e,
reusing exact owner47195984397; no build/re-sign. Floki stage job144583321907
WAITING. Separate Hostinger publish correctly SKIPPED. Public HTTPS verification
has not run yet; canonical customer-stable still0.24.87/34. The failed earlier
one-shot47197151106 referenced a failed backend preparation run and never
started production promotion; use ONLY47198392947, no duplicate release.

Final remaining external step: owner Review deployments → windows-stable-production
→ Approve and deploy at https://github.com/manufact-test/nomusic/actions/runs/47198392947.
This is the existing GitHub environment reviewer gate, not a new request to
approve the already-authorized development/release. Afterwards observe stage,
public pinned-P256/latest/version/EXE hash verification and .88/35 approval record,
then owner normal OTA and real playback/VPN+Next diagnostics. Do not claim the
critical playback regression causally fixed until that audible test.
