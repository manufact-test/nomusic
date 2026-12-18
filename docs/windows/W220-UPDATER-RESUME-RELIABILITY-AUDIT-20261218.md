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
