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
Run required Windows integration, x64, W188 and general CI before signing.
Align all 0.24.88/35 release surfaces, fresh signed owner build, independently
verify SHA/P256/latest/manifest/PE/source, then promote EXACT bytes through normal
protected Floki production path and verify public HTTPS. Refresh this document
with actual results; do not claim server deployment or OTA live until observed.

0.24.87 is public: protected run 47158835868 succeeded and customer-stable record
is now .87/34, installer SHA 3eabc4f38f5d4691bdd935d3cc53c6de8635106ae7a1d71c42158823ab27a763.
Owner diagnostics confirm .87 launched and Supervisor Healthy, but owner rejected
playback after VPN+Next. Historical W211/W212 no-revert and pre-owner-publication
instructions are superseded by this explicit W214 owner authorization.
