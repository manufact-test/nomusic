# CELIKOM Android A1 — #181–182 transfer-event order and local read completion fence

**Date:** 2026-12-04  
**Working branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Starting HEAD:** `b8c37d9d66943117c80440c6a981cfc7d52bab3d`  
**Final source commit:** `14cfaaa456a6eff7205e9b9cf5e9a335be23b0d6`  
**Release:** **NO-GO**, no authorized live Yandex host or real decoder/audio evidence.

## #181: Explicit transfer lifecycle ordering

The previous local source committed its file before notifying listeners, correctly preventing publisher mixing after an owner Next. However a callback could synchronously close or invalidate the source *during onInitializing*. The old code still called onStart unconditionally and sent onEnd from closeCurrent even if no onStart was emitted. With two listeners, synchronous close during first onStart also sent callbacks to a second listener that had not started.

[`59886115`](https://github.com/manufact-test/nomusic/commit/5988611519e4c930ba5eeab92612be64d7c1d0cb) now checks the same file/DataSpec/current binding before notifying onStart, records started listeners per local stream, and sends end to precisely that set, balancing onStart/onEnd even for synchronous owner callback close. It also avoids notifying later listeners from a superseded stream. Tested with synthetic initializing-close/Next and first-onStart-close scenarios.

Initial old fixture expired an artificial `Binding.isCurrent()` after five calls; the additional legitimate post-initialization validation changes the number of calls before read, so this fixture failed *before its intended read boundary*. [`26b9df27`](https://github.com/manufact-test/nomusic/commit/26b9df27a662dc0299336cbae4c0ff1ffd374913) shifted its expiry to the post-read check without relaxing real source validation. Follow-up JVM [#47319121674](https://github.com/manufact-test/nomusic/actions/runs/47319121674) and [#47319121846](https://github.com/manufact-test/nomusic/actions/runs/47319121846) **SUCCESS**.

## #182: No selected bytes until outer DataSource.open returns success

The local RandomAccessFile was marked `opened=true` before asynchronous/reentrant transfer callbacks were sent. A callback could call `read()` from the same synchronized Java thread while `open()` was still running, observing and even consuming alternate bytes before the source had completed its selected-current validation. [`14cfaaa4`](https://github.com/manufact-test/nomusic/commit/14cfaaa456a6eff7205e9b9cf5e9a335be23b0d6) adds an exact opened-handle commit (`completedFile`) only after the final post-event original selection check; `read()` rejects any uncompleted handle, close clears the handle and an old aborted open cannot override a newer successfully reopened source. A deterministic fixture performs reentrant read from both onInitializing and onStart, confirms both rejected, then verifies exact local bytes after successful open and balanced transfer events.

- [Two-level Proxy JVM #47319236809](https://github.com/manufact-test/nomusic/actions/runs/47319236809) **SUCCESS**.
- [Full source-first JVM #47319237034](https://github.com/manufact-test/nomusic/actions/runs/47319237034) **SUCCESS**.
- Android source-only module [#47319236783](https://github.com/manufact-test/nomusic/actions/runs/47319236783) and observer [#47319236780](https://github.com/manufact-test/nomusic/actions/runs/47319236780) both **SUCCESS** as source-only module compilation; neither constitutes a native host or audio proof.

## Release boundary

All of this remains dormant and fail-closed. It is not a native publisher launcher or proof of selected SampleStream→active renderer/decoder→PCM. Independently signed original-package client still self-exits `EXIT_SELF` for unproven cause; publisher-integrated authorization/signer not available. Do not circumvent signature, DRM, auth or Play Protect; do not activate Proxy without exact current track/album/edition and runtime decoder evidence. No APK until all 19 gates close.
