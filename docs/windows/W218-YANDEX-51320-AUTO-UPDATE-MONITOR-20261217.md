# W218 — Yandex 5.132.0 / automatic update visibility / 17 December 2026

Owner authorized: repair actual 5.132 failure, display global preparation state
in admin Updates and Integration failures, preserve Windows UI except remove
dash in update hint, add close-Yandex instruction when ready for safe application
and make this warning red. No forced Yandex close/restart. Release via ordinary
signed CELIKOM OTA from main, not manual uninstall/download hunting.

Evidence: failed scheduled runs50072879012 and50133059943. Exact signed
5.132.0.r22696840 installer/inner executable and native install/restore sandbox
passed. Hook-contract inspector failed HOOK_CONTRACT_NOT_UNIQUE. Real official
ASAR shows module address7123→27277, exported VE/state/reload methods retained.
.90 runtime ALSO hardcodes7123; publishing this vendor pin to the old v2 catalog
would incorrectly approve a vendor its installed hook cannot capture.

Repair: bounded exact known-address selector7123/27277 shared by live-provider
and source-refresh observer and renderer fallback decision. Unknown or ambiguous
addresses refused; never enumerate/execute unrelated factories. Same provider,
queue, source ownership, pause/seek and VPN mechanisms retained.

New .91 uses separate v3 DATA-ONLY vendor catalog. Legacy .90 keeps v2, so it
cannot install an incompatible legacy bridge. Upgrade .90→.91 through normal
CELIKOM signed OTA; then v3 metadata permits native installation after ordinary
Yandex close. No auth/decoder/audio/queue changes.

5.132 must not be added as approved to v3 until new signed vendor CI succeeds.
Current candidate gate tests exact official hashes in a disposable process only.
Then pin proof to successful new gate, freeze final source, request owner build
0.24.91/sequence38 and all required CI before exact protected production promotion.
.90 remains owner baseline until the new release is verified/listened to.

Admin: root-owned read-only monitor poll every60 seconds, fixed public endpoints
only, bounded responses/timeouts, no secrets. Reports official version, last
prepared version, phase, global error reason, required CELIKOM version, freshness
and scheduler delay. Does NOT conflate global preparation failure with device
installation count0. Missing/stale/error telemetry never becomes green/no-update.
Serves local sanitized file; no request-time external network calls in admin.

Schedule limitation: GitHub cron says5 minutes; observed17Dec runs were hours
apart. Cannot promise strict5-minute execution. Independent server monitoring
will expose delay and freshness; it cannot manufacture Windows CI capacity.
Do not store an ephemeral GitHub Actions token on the server or bypass checks
to compensate. Durable scheduler triggering still requires an appropriate
server-held app credential if exact5-minute launch guarantee is required.

Local:262 native/vendor JS checks PASS; real signed5.132 source ownership smoke
PASS, self-contract+actual getter/method smoke PASS. Monitor fixtures check
global failure, stale scheduling, new vendor vs old ready, malformed inputs.
Pending: final source CI, actual backend deployment, signed .91 validation/OTA.

Backend deployed50153520129 SUCCESS: PHP syntax, real admin rendering over a
read-only DB transaction and fresh monitor snapshot passed. Independent systemd
poll every60sec installed; global failure is visible on Updates/Incidents.

Real5.132 archive also contains a REUSED unrelated7123 lazy factory. Selector
now inspects only the two exact factory texts for player vocabulary before any
execution, rejects unknown/ambiguous factories, and renderer refuses endpoint
fallback while any genuine player factory is present. Both real signed .129
and .132 source ownership smokes pass using REAL module factory declarations
(compiled, never executed) rather than an empty fake factory.
New .132 CI first attempt failed because proposed native-test pin also enabled
production status publication without a token. Fixed by creating only the
disposable test catalog; candidate gate retains contents:read permission.
No failed build/pin was promoted. New candidate gate path trigger corrected.

Signed official5.132 gate50154045448 SUCCESS from6c7dfa04; includes Windows
signatures/inner hashes/native image install+exact restore, actual selected
27277 factory/provider method smoke and wrong-source ownership regression.
.12950154045739,.13050154045438,general50154045489,x6450154045529
SUCCESS. v3 now adds ONLY the exact tested5.132 pin with this successful proof.
Old v2 remains unchanged and cannot approve5.132 to .90.

Owner rejected verbose admin block. Final admin: smaller h3, two short semantic
versions (no r-build IDs), one status line, red failure. No technical codes,
paragraphs, timestamps, version requirements or extra links. Monitoring retains
those fields privately for diagnosis. Missing/stale data still yields one
honest red line. Final collector also distinguishes compatibility ready from
required .91 publication still pending, and clears old error code after ready.

Prepare fresh signed .91/38 revision1 from this final-source push; all final
source checks required. No manual replacement of .90 customer stable record.

Final source7de02f1ff9e3c1a116eb31ff87fc3544371892b3; signed owner
50155070468 SUCCESS, .91/38 rev1. Transfer17163975340, artifactSHA256
f44da575bfa0b1dffc1c7f6d1ab38339d289910453ebe1b59c27ba4b81e774d6.
Installer85,152,989 bytes, SHA256
78e294b76006b5c61e3ce1743bda94c72f0efd27cceb1a14973028c5ce903b38.
Independent downloaded validation PASS: exact six-file transfer, fixed public
key pin, manifest/latest P256 signatures, package digest/size, real PE
0.24.91.0/Product0.24.91 and exact source host+renderer bundle hashes.
Padded Inno version strings normalized only for trailing NUL/space; fixed
numeric PE version independently matched. No re-sign or rebuild for promotion.

Compact admin deployment50155070339 failed before replacing files due staging
filename mismatch; corrected operation50155362922 SUCCESS. Actual compact
render/short versions verified, technical detail gone, error line red.
General50155070101,.12950155070364,.13050155070341,.13250155070629,
x6450155070146 SUCCESS; Windows integration50155070248 still running at
dispatch preparation. One-shot dispatcher waits for every exact required gate.
Automatic watcher50155070137 SUCCESS after v3 migration.

Protected dispatch verifies source is an ancestor, the ENTIRE windows-companion
tree and critical signing/release files are byte-identical to frozen7de02f1,
plus exact owner/artifact/run status. This allows unrelated extension work and
completed admin deployment fixes on main without hiding Windows source drift.
Keep existing windows-stable-production review. No protection bypass.

## W218 final checkpoint — 18 December 2026

Final source7de02f1ff9e3c1a116eb31ff87fc3544371892b3. ALL final-source gates
SUCCESS: general50155070101, integration50155070248(600 W15/39 supervisor),
x6450155070146, .12950155070364, .13050155070341, .13250155070629,
automatic watch50155070137, signed owner50155070468. Local262 JS PASS.
Compact admin live deployment50155362922 SUCCESS. Monitoring remains active
every60sec; heading/two short versions/one status only, error red.

Dispatcher50156085546 SUCCESS from46d34652362ce1f1d1170c763ec9f0c00629dc70.
Actual protected promotion50156480668: prepare/reuse/exact-byte verification
SUCCESS, stage154668226603 WAITING for existing windows-stable-production
review. No approval tool exposed; do NOT bypass review, rebuild or redispatch.
Review:https://github.com/manufact-test/nomusic/actions/runs/50156480668
After owner approval observe SAME run Floki stage/public HTTPS fullEXE+P256
verification and canonical .91/38 record. Public .90/37 remains until then.
Artifact17163975340 SHA f44da575bfa0b1dffc1c7f6d1ab38339d289910453ebe1b59c27ba4b81e774d6;
installer85,152,989 bytes SHA78e294b76006b5c61e3ce1743bda94c72f0efd27cceb1a14973028c5ce903b38.
No actual .91 owner audible acceptance claimed. Deliver through CELIKOM's
existing OTA; no manual uninstall or forced Yandex restart. After ordinary
Yandex close and .91 install, check Start/native5.132 activation and diagnostics.

Existing GitHub cron is still best-effort; independent monitor makes missing
results/delay visible. Do not promise guaranteed5min Windows CI starts.

18Dec owner said готово after review. SAME promotion50156480668 stage SUCCESS
and public HTTPS fullEXE+P256 verification SUCCESS. Canonical customer-stable
.91/38 updated by trusted publisher, matching exact verified SHA78e294b7...
No actual .91 PC install/audio diagnostic yet. Source code unchanged; website
Windows presentation now being updated .90→.91 to match public installer.

Website release-label deployment50249282088 SUCCESS,18Dec07:35UTC. Live
authenticated HTML shows exactly one stable Windows link, label0.24.91 and no
0.24.90. Public feed version/seq/SHA matched .91/38. PHP syntax PASS. All
publication/website work completed; only owner-PC install/listening remains.
