# W222 — targeted security audit and0.24.94 candidate (18 December2026)

Owner authorized targeted admin/access/file security review. If an actual
vulnerability is found report it and stop release; otherwise implement ONLY two
approved Windows/reporting fixes and build next signed version. Keep Start,
shared cross-platform account/multiple devices, accepted new-email trial risk,
commercial payment connection and later repository closure decisions unchanged.

## Security review scope/evidence

Reviewed backend AdminAuth/AdminPanel, website CMS AdminAuth/Security/admin
entry, account/service boundaries, audio HMAC+per-Range authorization, support
ownership, upload validation/private storage, output escaping/CSP, release trust.
No exploitable bypass found in these reviewed paths. Existing exact .93 source
CI50252737167 job154991853315 confirms MySQL/PHP admin roles/CSRF/anonymous
private-audio denial, support stored-XSS escaping, trial/session revoke, signed
URL/session binding, invalid uploads; these security paths are unchanged here.
Current2043 tracked files up to2MB scanned for actual private-key blocks,
GitHubPAT/AWSkey patterns:0matches; not an exhaustive secret-history scan.
Read-only live HEAD probes: API/admin303->login, admin/audio403, diagnostics
303->login, other-user support route without session401, API .env/.git/config404;
website/admin and .env/.git/config all401 at its existing private review gate.
Earlier live scopes50257395889 prove production user/legacy/resolve/audio/
entitlement gates match main. No credentials were guessed, user/admin sessions
created, email sent, payment made or exploit executed on real accounts.
This targeted review is not an OS/CVE/network penetration audit or a promise
that all possible attacks are impossible. Public repository status is known and
accepted by owner until Android/payment work completes; do not silently close it.

## Minimal0.24.94/sequence41 changes

1. VerifiedVendorUpdate is a normal neutral Start path with no obsolete red
reconnect warning. Genuine unsupported/tampered/interrupted states stay errors;
waiting for ordinary Yandex exit remains an actionable update condition.
2. Reporting-only reconciliation after a manually installed signed app:
verify immutable installed manifest via pinnedP256 AND ALL installed payload
hashes using existing Bootstrapper on background worker. Version label alone
cannot confirm. Match exact pending packageSHA for same version; an older goal
gets NEWER_VERSION_VERIFIED and admin displays `Установлена более новая версия`,
not a claim that the exact older target ran. Current Supervisor-owned target
still requires existing Healthy; corrupt/unreadable security journal does not
trigger manual fallback. Never write/erase/reset rollback state or weaken floor.
Bound2min retry, current-account/closing/install-operation check before reporting,
persisted DPAPI outbox, late reports cannot replace confirmed success.
No network/audio/source/decoder/queue/backend authorization changes.

Tests:8new Windows assertions for neutral/error UI, exact/manual/newer/future/
wrongSHA, failed proof, wrong running version, account race, Supervisor ownership,
persistence/idempotency; PHP newer-result text+late stale report regression.
Expected612 W15 /39Supervisor. Require all exact-source CI and independent
owner packageSHA/P256/PE/source verification before existing protected publish.
Server change is ONLY admin status presentation; deploy its exact tested file
without DB/account/feature changes after CI. New EXE must be delivered through
existing in-app OTA from installed.93; don't tell owner to overlay again.

## Verified candidate / release checkpoint

Source5ca49f67b835f246b5f14d8e039ae141d1fe2835. ALL exact-source CI SUCCESS:
general50260037271, integration50260037267(612 W15 /39Supervisor), x6450260037290,
.12950260037374, .13050260037386, .13250260037283, publisher50260037308,
signed owner50260037338. No retries/source weakening. Transfer17209593159
SHA215de203f976d8c69f561df65a885435b2ffe7f64e2899adbb64a46ca2840e04.
Independently downloaded/extracted: six-file layout, outer/inner hashes, fixedP256
pin and BOTH manifest/latest signatures, realPE0.24.94.0/Product0.24.94,
installer85,162,253 bytes SHA
337963c6bccbeca18b1972cfd8d1e30c9202b479dbd0c298d38f503e40b9b516.
Nativehost+renderer exactly match .91/.92/.93; playback bytes unchanged.
Local22 signed-release/trust tests PASS.

Only server AdminView presentation file deploy requested (oldSHA pinned, newSHA
ac20f7c108572de7023f62abd94c8c3c2f49b4a336183d5db8bb9199e99f5f1d),
backup/atomic replace/rollback, PHP syntax and readonly live render. No changes
to accounts, stored reports, auth or feature flags. Record actual deployment run
before declaring live. .94 protected promotion must reuse exact owner bytes;
retain existing windows-stable-production review and verify publicHTTPS afterward.
Owner installed .93; next actual acceptance is IN-APP.93->.94, not manual overlay.

## Final checkpoint —18 December2026

Admin presentation deployment50290939200 SUCCESS: pinned old/new file identity,
PHP syntax and LIVE readonly render PASS. Only AdminView changed; no auth/DB/
account/feature/report mutation. Client.94 is still required to reconcile old
waiting reports after a manual overlay. Do not claim existing .93 report fixed
just by deploying the view.

Dispatcher50290939127 SUCCESS fromc92083da30848564d5448f2e8fa5f333e57c0d12.
Protected publication50291015899 prepare155120880318 SUCCESS, exact owner bytes
reverified. Stage155121241604 WAITING windows-stable-production review.
Review:https://github.com/manufact-test/nomusic/actions/runs/50291015899
After owner approval observe SAME run public HTTPS full EXE+P256 SUCCESS and
canonical .94/41, update website3labels .93->.94, then ask owner to use ordinary
in-app.93->.94 update. No second overlay, no duplicate build/dispatch, no forced
Yandex close. No physical owner acceptance yet; .93 stays current public until
verified promotion. Never call this an unconditional guarantee against all hacks.

## Owner in-app OTA proof —18 December2026

Owner says installed and appears working; input private scratch TXT
`Вставленный текст(20261218-123820).txt` /Librarylibfile_db8a736f28608191b524b4048412103f.
Do not publish raw diagnostic. Generated12:38:15UTC(15:38:15Moscow):.94 running,
NativeACTIVE/matches=true, Enabled/SignedIn. Security journal Healthy:
previous.93/40 ->target.94/41, rollbackAttempts0.
12:37:05manual check,12:37:17download ready,12:37:30in-app installer launch,
12:37:39post-update process,12:37:44SUPERVISOR_TARGET_HEALTHY.
Initial target-hash/process/bridge/native FAILED at12:37:29 happen BEFORE new
installer launch; target.94 is not installed yet. After setup every target probe
is OK and stableHealthy; not a corrupted .94 or rollback failure.
12:37:45user Start enabled, approved replacements132465315/48591944, signed
HTTP206 for1537, native mapping accepted, then pause and normal Yandex exit.
No decoder/CORS/403/query mismatch/event-loop/CPU/memory fault observed after
.94 start. Mapping/HTTP do not independently prove audible sound; owner confirms
initial listening. Only~36s of new .94 process in this capture, no long-run claim.
Route change/network suspension/two timeouts12:24(~15:24Moscow) occur on .93
BEFORE update and recover12:24:48. Keep this historical observation; don't
silently mark all15minutes error-free or introduce audio/VPN changes from it.

Protected publication50291015899 nowSUCCESS including publicHTTPS155131225630.
Site3labels .93->.94 requested, same stable EXE. Read-only server outcome query
will confirm .94 report stage independently of local Healthy; record result below.

Final live confirmation50297408976 SUCCESS (job155142538189): website all3
.94 labels/single stableEXE/public signed identity agree. Readonly DB query for
exact .94 installerSHA returns ONE report:current.94,target.94,stageSUCCESS,
attempts1,failures0,updated12:38:10UTC,received12:38:11UTC. Thus server/admin
received the actual supervised .93->.94 outcome, not merely a local Healthy flag.
No account/report writes made by audit, no new binary needed. Public/update
installation accepted for this owner transition; continue ordinary listening,
no assertion of long-run acoustics from36seconds of new process trace.
