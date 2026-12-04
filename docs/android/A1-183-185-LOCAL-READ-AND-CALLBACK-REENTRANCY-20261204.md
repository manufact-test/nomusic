# CELIKOM Android A1 — #183–185 source-first decoder byte order and callback reentrancy

**Date:** 2026-12-04  
**Working branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Starting HEAD:** `c82ec9cc515ffc6c2feb317c43287702ad6f70ee`  
**Last source code commit:** `fa131700e27bee3912ee3bd275b427824361eaec`  
**Release:** **NO-GO**, no authorized native Yandex host or demonstrated same decoder/PCM «Как в 2010-м».

## Concrete corrections

**#183 – prevent extra reads from transfer callback** ([`025d9d24`](https://github.com/manufact-test/nomusic/commit/025d9d2483801ba119883a44f2f1ecbe315c7d8b)). The Java Proxy monitor is reentrant. During the outer local file `read()`, `onBytesTransferred` could synchronously call `read()` on the SAME DataSource, silently advance the RandomAccessFile cursor, skip native decoder bytes, and then permit the outer read to return success. A per-instance `readingLocal` guard rejects nested reads with `REENTRANT_LOCAL_READ`. It protects the whole outer read, resets on any success or exception and leaves legitimate sequential reads unaffected. Synthetic regression: callback cannot consume extra byte ranges; returned chunks are exactly `bcd` then `efg`, with correct bounded EOF.

**#184 – guarantee closure after cancelled original open** ([`d529ee7a`](https://github.com/manufact-test/nomusic/commit/d529ee7a781c26945e424f501811c9c195874de2)). A synchronous close request inside publisher `DataSource.open()` may be followed by the publisher itself opening a fresh native handle *after* that callback but before returning. The outer `NativeDeferredDataSourceFactory` used to reject its open response without re-closing the newly opened handle. A cancellation-aware completion `finally` now closes the exact pinned source after its open has returned/failed, even if it had already received an earlier close. Underlying `close()` must support idempotency as per DataSource lifecycle. Synthetic case explicitly models post-callback handle resurrection and verifies no handle remains live, then explicit fresh reopen succeeds without source reselection.

**#185 – cancelled outer seek must not overwrite callback seek** ([`fa131700`](https://github.com/manufact-test/nomusic/commit/fa131700e27bee3912ee3bd275b427824361eaec)). `openLocal` previously called `closeCurrent()` to end the previous stream. `onEnd` can synchronously cause another `openLocal` to complete a newer seek, or can close source in response to Stop. Once the callback returned, the interrupted older `openLocal` ran on, overwriting the new live handle or restarting after Stop. `localOpenEpoch` and `localOpenDepth` distinguish new callback opens and cancellation by owner close. An interrupted older open fails with `DATASOURCE_LOCAL_OPEN_SUPERSEDED` without closing the newer handle or switching to the original publisher. Synthetic cases validate a reentrant new seek to bytes `hij`, an owner Stop during onEnd, then later explicit resume at `fg`.

## Verified CI

- #185 full source-first JVM [#47320563278](https://github.com/manufact-test/nomusic/actions/runs/47320563278): **SUCCESS**.
- #185 two-level Proxy JVM [#47320563225](https://github.com/manufact-test/nomusic/actions/runs/47320563225): **SUCCESS**.
- #184 source-first [#47320423242](https://github.com/manufact-test/nomusic/actions/runs/47320423242) **SUCCESS**, two-level [#47320423226](https://github.com/manufact-test/nomusic/actions/runs/47320423226) **SUCCESS**.
- #183 source-first [#47320260519](https://github.com/manufact-test/nomusic/actions/runs/47320260519) **SUCCESS**, two-level [#47320260083](https://github.com/manufact-test/nomusic/actions/runs/47320260083) **SUCCESS**. #183 observer-only module [#47320260020](https://github.com/manufact-test/nomusic/actions/runs/47320260020) **SUCCESS**.
- #185 Android standalone module [#47320563202](https://github.com/manufact-test/nomusic/actions/runs/47320563202) and read-only observer [#47320563135](https://github.com/manufact-test/nomusic/actions/runs/47320563135) both **SUCCESS**. This confirms Android module compilation but **not** authorized native host or decoder audio.

## Product blockers remain

No verified authorized publisher-integrated app host, no admitted selected Factory/Source into the real Yandex decoder, no joined selected Track/Album/edition+grant → DataSource → SampleStream → active renderer/PCM, and no audible native playback test. The vendor original remains publisher-signed; the independent original-package test clone exited `EXIT_SELF` for unproven cause. Do not bypass signing/DRM/auth/Play Protect or turn off read-only mutation gates. The 19-task release checklist is still **NO-GO**. Neither an isolated Android module nor synthetic JVM tests are an installable product APK.
