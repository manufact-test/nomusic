# Extension 0.4.109 — preserve initial preparation on a slow route

18 December 2026. Owner authorizes a narrow extension fix and another private
owner package after reproducing failed initial connection on a slow VPN. Keep
fast startup, native clock, intro timing, guard, controls, authorization and
other products unchanged. Do not repair virtual Chrome indefinitely or publish
to customers/Chrome Store. No Android/Windows/server/auth edits in this task.

## Evidence and correction of the previous scope

Owner export `Вставленный текст(20261218-182442).txt` is 0.4.108. At export it
is healthy/REPLACEMENT_ACTIVE; this does not erase the earlier failed initial
attempts. Moscow 21:23:27 and 21:23:39 explicit-retry discarded PREPARING
operations with 196608 and 131072 verified bytes respectively. Native song
position was advancing while the replacement was still near its beginning.
Other attempts ended on song changes; one native Yandex resource itself stayed
paused/seeking/readyState 1 near 0.1 seconds for about ten seconds. Activation
became fast again at 21:24:13/15/26. API resolution and session refresh succeeded.
The route's initial slowdown cause is NOT established. No proof of a process
crash or of a general defect affecting all VPNs.

Source confirmed UI exposed Retry solely after ten seconds of PREPARING, even
while downloading. Its controller command aborted that preparation and created
a new one. 0.4.108 improved active underrun recovery, but did not close this
initial-preparation reset path. The ten-second forward-reserve total wait could
also discard useful preparation despite continued validated transfer.

## Changes

- Preparation age alone no longer offers Retry. Existing errors/access suspension,
  manual bypass and native mismatch actions remain. A queued/stale duplicate
  Start/Retry for the same enabled unsuspended PREPARING operation is idempotent;
  it cannot cancel resolution/download. Stop/changed settings still take priority.
  During transport backoff show `Восстанавливаем загрузку…`.
- Keep the same four-second forward reserve and alignment requirements. The
  ten-second reserve wait now measures inactivity of fully validated committed
  data, not total slow-transfer time. Partial packet arrivals cannot renew it.
  Existing bounded in-flight range/reconnect owns its deadline. Signed expiry is
  checked during waiting; original remains available until normal admission.
- The 15-second range budget aborts only its current HTTP request. After normal
  bounded retries fail, retain a PREPARING decoder with nonzero committed offset
  only if the controller still confirms the same enabled, healthy, unsuspended,
  unexpired operation. Retry that same offset automatically after 5/10 seconds,
  at most two additional reconnect cycles per committed offset. Permanent failure
  still takes the existing ordinary fail-open/fresh retry path. First range with
  zero committed bytes and ACTIVE transport keep the ordinary failure behavior.
- Every retried response still requires existing HTTP206/MIME/Content-Range/total,
  ETag identity and exact body-size validation. No partial append or duplicate
  committed bytes. Authorization/protocol/decoder errors are not retained retries.
  Stop/skip/Original/access denial cancels ownership and requests; signed expiry
  stops further requests. No fresh grant, offline authorization, second player,
  independent audio clock, persistent audio cache, or fixed startup delay.
- Existing privileged bounded journal includes safe numeric range/reconnect
  deadlines for diagnosis. No credentials, URL, raw error text or song titles.

## Verification

580 extension tests pass. Build, production manifest and security pass locally.
Controlled tests run the actual player with delayed responses and failures:
continuous verified progress beyond ten seconds; retained initial reconnect from
65536 bytes after request retries exhaust; finite permanent failure; Stop during
backoff; revoked HTTP403; changed ETag; signed expiry. UI and controller tests
cover duplicate Retry preserving resolution/decoder while Stop fences completion.
Existing normal startup, native seeking, guards, access, upload and status tests
remain passing. Real listening on the owner's impaired VPN remains pending.

Previous 0.4.108 build 50153412557 / job 154656811674 is now confirmed cancelled
in Chrome environment preparation; actual Chromium decoder test was skipped.
Its tests/build/security/spool had passed. Do not call it a browser PASS.
New source/build/private-delivery evidence follows when verified.
