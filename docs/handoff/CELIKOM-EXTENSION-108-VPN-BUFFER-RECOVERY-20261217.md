# Extension 0.4.108 — bounded audio recovery and connection evidence

17 December 2026. Owner explicitly authorizes implementation and a new private
extension candidate after reporting audible interruptions and a Retry/connection
error while Yandex was open. Do not equate that observation with merely slow
transfer, and do not claim the cause of the last lost controller is established.
Android, Windows, server/auth and public/Store release are out of scope.

## Evidence

Owner export `Вставленный текст(20261217-202441).txt`, version 0.4.107.
Moscow timeline: 23:23:00 replacement-buffer-starved, native readyState 4 and
running, replacement stopped progressing at 14.622 s / readyState 2. At 23:23:01
original released; signed response was HTTP 206, but only 192008 bytes of the
current range had arrived since 23:22:54.889. Retry redownloaded from zero; its
second range reached only 322056 partial bytes before retry, then preparation
expired at 23:23:15. Another attempt activated at 23:23:18 and rapidly fetched
several MiB. 23:23:37 controller destroyed on pagehide, while replacement was
ready and playback clocks aligned. At export 23:24:34 no supported music tab was
found. These last two observations do NOT establish why the owner previously
saw Retry while music was open. No retained worker-unreachable incident here.
No evidence that all VPNs fail, or that VPN/server/browser is the proved cause
of the changed route performance. 0.4.107 changed only button CSS.

## Narrow changes

- Keep the 64 KiB first MP3 range. Size later fully validated ranges using the
  preceding completed request's measured speed, targeting about one second of
  transfer, bounded 64–512 KiB. Fast routes retain 512 KiB; slow routes commit
  audio sooner. Do not append unvalidated partial responses, relax MIME, Range,
  ETag, size or expiry checks, or extend any deadlines. The same signed URL and
  existing reader/retry path remain; no extra fixed startup delay.
- Remove the 120-second prefetch pause. Continue fetching the whole current
  bounded (maximum 30 MiB) file while it remains the current operation, including
  while paused. Existing destroy/Stop/skip cancels requests. This is operation
  memory/MSE, not a persistent offline cache or an access grant.
- On a streaming audio underrun, reuse the existing retained-decoder path used
  for native seek recovery: pause replacement, release old token, retain the
  in-flight request and verified bytes, require the existing forward reserve
  and current native position before guarding again. No second decoder or
  independent clock. Existing preparation timeout/fatal transfer failures still
  fall back to ordinary bounded fresh retry. Demo/fallback players without a
  reserve API retain prior behavior. Check signed expiry again before guard.
- Recover supported completed tabs on worker wake, browser window return and
  SPA URL changes, in addition to existing tab events. No forced reload/focus,
  polling worker/alarm, automatic enabling or stale build replacement. Healthy
  controllers are read, never reinjected. Existing Stop checks and bounded
  transient retries remain. This closes missed-event opportunities; it is NOT
  proof of the cause or cure of the owner's unexplained final disconnection.
- Retain safe connection error enums and music-tab lifecycle events alongside
  buffer recovery incidents in existing privileged local diagnostics (24
  incidents/96 checkpoints/seven days). No raw URL/error text, credentials or
  song titles. Ordinary unrelated browser tabs are not recorded.

## Verification

574 extension tests pass; build, production manifest and security pass locally.
Regressions exercise slow-range commit with a >120-second prebuffer, contiguous
nonduplicated bytes, retained underrun/reserve recovery, Stop/Original/skip and
expiry cancellation, worker/window rediscovery, and retained sanitized causes.
Existing intro/start/seek/guard/auth/upload tests remain passing. Native Chromium
build check and independent private-delivery proof will be recorded below.
Actual listening on the owner's VPN and elimination of Retry are NOT confirmed.
No customer release or Chrome Store submission.

## Verified private owner delivery

- Exact source `bc24aeca44e82c97ee3ac06679bceee0fc67f814`.
- Standard Floki build `50153412557`, job `154656811674`: test/build,
  security, checksum/origin and private spool steps PASS. At owner delivery,
  Chrome/FFmpeg environment preparation was still running; actual Chromium
  decoder step had NOT started. Do not claim native-browser/full workflow PASS.
  No browser/runner repair was attempted. Check this run's eventual result
  before interpreting it in a later chat; it can finish after this checkpoint.
- Independent trusted spool verification commit
  `c604bd3d318f027bea149cbb5ac9fb282411874d`,
  run `50153725199`, job `154657911335`: SUCCESS.
  Shared maintenance was used only after W218 operation `50153520129`
  completed successfully; its deployed monitor was not changed by this task.
- Owner-channel approval/delivery commit
  `b02f5fc69ce800288ec75e336e153d93633d571b`.
- Trusted delivery `50153936558`, job `154658663468`: SUCCESS.
  Receipt 17 December 20:47:54 UTC / 23:47:54 Moscow, owner-only /
  https_verified=true. Trusted consumer verifies versioned/latest anonymous
  401 and authorized 200 including full size/SHA256. Independent Work
  anonymous versioned request also returned 401.
- ZIP 2,517,676 bytes; SHA256
  `aa776dc04ecd9d3da5ad2c14270fedb03c2b17c06157e61f94aa8b9a8e4f8aec`.
- Owner download:
  https://celikom.com/downloads/extension/celikom-extension-0.4.108.zip
- Three targeted new regressions do not pass against 0.4.107 runtime: retained
  underrun and worker/window recovery assertions fail; prefetch test reaches its
  test timeout because old runtime pauses past 120 seconds. All 574 pass here.
- `public_stable` remains null. Candidate for owner testing only. No customer
  or Store publication. Owner VPN listening and final Retry cause remain pending.
- Replace files in the same unpacked-extension folder, reload extension and
  Yandex tab once. Keep the installation/session.
