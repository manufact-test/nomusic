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
