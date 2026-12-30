# W220 — built-in Windows updater reliability audit (18 December 2026)

Owner requested mass-client reliability audit while .92 production promotion
50250972898 completes. No audio, queue, native authorization or backend-auth edits.
.92 fixes the unsupported-Yandex -> app-update safety deadlock (W219).

## Additional reproducible Windows lockout

DownloadUntrustedAsync complete-part branch used `using var complete` with
FileShare.Read, then File.Move BEFORE disposal. Windows forbids rename without
FileShare.Delete. If CELIKOM exits after the last downloaded byte but before
staging, retries rehash the correct complete .part and fail the same move forever.
Fix closes the read handle before rename or deletion. Do NOT widen sharing:
caller still fully verifies SHA/size/PE after move and before durable promotion.

Three actual filesystem/HTTP regressions: complete .part after restart succeeds
WITHOUT network; corrupt full-size .part is discarded and reacquired from zero;
origin ignoring Range replaces the partial and verifies whole bytes. First fails
on Windows before this fix. Existing interrupted-half/206 tests remain.
Also bound response-header wait to75s rather than90min. ResponseHeadersRead ends
HttpClient.Timeout at response headers; body retains its independent75s idle
read deadline, preserving arbitrarily slow but progressing transfers.

## Audit of existing paths

- Startup starts delivery30s timer and stable discovery even for unknown vendor.
- Discovery/download do not require stopping playback or supported vendor.
- W219 gate: absent Yandex suffices for playback-known, but fresh native heartbeat,
  live/unknown process, installer/probe busy still prevent app installation.
- Signed immutable INSTALLED manifest deliberately allows its expired offer
  window for exact running bytes; this does not authorize expired latest offers.
- Startup/retry binds pending package to signed version/sequence/hash; partial
  ranges are bounded, rehashed, corrupt/oversize/redirected data not trusted.
- Signed-in delivery loop retries eligible failures with persisted backoff,
  auto-installs waiting packages after ordinary player exit; admin heartbeat
  separate from installation success. No forced Yandex close/restart.
- Recovery uses authenticated LKG/anti-downgrade floor; stale transaction expiry
  and strictly newer release recovery retain consumed sequences. Damaged
  DPAPI trust records fail closed, not treated as missing/new installations.
- Safety rechecked after recovery download and supervisor handshake; independent
  supervisor confirms actual target health and handles bounded rollback.

Candidate .93/sequence40 contains W219 plus ONLY download reliability fixes and
three tests; runtime host/renderer unchanged from .91/.92. .92 is already
immutable: never overwrite it with different bytes. Require exact-source Windows
CI (expected604 W15/39 Supervisor), signed owner package/hash/PE/source checks
before protected customer publication. .90 still requires one overlay install;
no remote code can rewrite its already-installed prelaunch gate. Future
.93-to-next-version in-app update must be verified by owner; don't claim it was
physically tested on his machine. Disk/AV/TLS/system corruption can require
individual intervention; no honest guarantee of automatic recovery from ALL faults.

## Exact .93 candidate proof

Source62afff54a8432ece7a1dc17bddee4cd867eb992d. All exact-source CI SUCCESS:
general50252737167, integration50252737311 (604 W15 /39 Supervisor),
x6450252737158, .12950252737196, .13050252737144, .13250252737147,
publisher50252737242, signed owner50252737181. No test retry needed.
Transfer artifact17206033458 SHA
08b35e4354fcaa845d9892c626f8facadd3769bdf6a6f385153419f033c7152f.
Downloaded independently; six-file layout, outer/inner hashes, realPE0.24.93.0,
Product0.24.93, package85,164,417 bytes SHA
 a59e4bfb33f996219a99334acd84c20c7b407cfa2027a92adf3e5b0bc98bd4b8.
Both manifest/latest P256 signatures pass fixed production pin. Nativehost and
renderer hashes EXACTLY match .91/.92; playback code bytes unchanged. Local
22 signature/release/trust tests PASS.

.92 protected promotion50250972898 SUCCESS including public HTTPS full EXE
verification; canonical .92/39. Read-only root audit50253010915 SUCCESS:
mirror approval, accepted.json, signed root .92 and public feed all agree;
root service timers healthy, no hidden publication failure. Website .92 label
update queued separately, only3 version strings and same stable installer link.

Additional actual Windows live HTTPS audit uses EXISTING StableOtaLiveRepro:
old signed .71 immutable manifest+installer (expired offer window), current public
latest .92, full EXE SHA/PE, isolated installed payload bytes, missing LKG seed.
No running user app/Yandex/profile touched. It tests .93 updater code fetching
real .71/.92 packages, NOT an actual owner .92->.93 supervised installation.
Require live audit success before declaring this extra verification complete.

## Live proof and protected publication checkpoint

Live Windows50253603121 SUCCESS: actual .NET production client verifies old
.71/sequence18 immutable record and current public .92/39; downloads BOTH real
installers, verifies full SHA/PE, installs .71 into isolated CI directory, checks
all four payload hashes/verified read handles, seeds missing authenticated LKG.
612 W15 assertions pass including the8 live assertions. Ordinary source CI count
is604; supervisor39 passed in50252737311. This is not owner-device acceptance.
Website deployment50253603337 SUCCESS: authenticated page shows exactly .92,
single stable download, actual public .92/39/SHA verified. No layout/auth changes.

Dispatcher50253731744 SUCCESS, exact owner50252737181/source62afff54,
protected publication50253953056 preparing SAME signed .93 bytes. Preserve
windows-stable-production review. After approval observe SAME run public HTTPS
full EXE/P256 success and canonical .93/40; then website3labels .92->.93.
No duplicate build or immutable replacement. If owner already installed .92,
.93 must be tested via the ordinary in-app updater, not a second manual install.
If still on .90, one overlay to current verified signed installer remains needed.

Final observed50253953056: prepare154995788520 SUCCESS (exact owner bytes
reverified), stage154996195555 WAITING windows-stable-production review.
Review:https://github.com/manufact-test/nomusic/actions/runs/50253953056
No more implementation work pending for W220. .93 public delivery/website update
remain dependent on the existing protected review. App owner listening pending.

## Published —18 December2026

Owner approved protected deployment. Run50253953056 ALL required jobs SUCCESS,
including public HTTPS verification154997655827. Live latest0.24.93/40 has exact
expected SHA/size/host/renderer; canonical main approval matches. Website-only
3labels .92->.93 deployment now requested, same single stable download URL.
No code changes/rebuild: package remains owner50252737181/source62afff54.
Await actual owner in-app .92->.93 installation and listening diagnostics.

Website .93 deployment50255508118 SUCCESS: authenticated live page has all3
.93 labels, exactly1 stable installer link; public .93/40/fullSHA matches.
Release and site work complete; next is owner in-app update/listening check.
