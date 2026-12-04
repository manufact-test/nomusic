# CELIKOM Android A1 — #179–180 fixed-length local source and deferred-open cancellation

**Date:** 2026-12-04  
**Working branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Starting HEAD:** `a231a237eb3cc29fb0c0abd4e7b1b8968e37f4c5`  
**Source checkpoint:** `b7ce0c401ea7d9507674da373dcf5c4ec920867d`  
**Release:** **NO-GO** (no authorized one-APK native host / audible playback).

## Production code

1. **Exact local range required, not clamped:** `NativeProxyDataSourceFactory.openLocal` previously returned a positive bounded `DataSpec.length` truncated to the physical length of a local file. That turned an overlong request into successful but incomplete audio with premature EOS. Commit [`7c76e647`](https://github.com/manufact-test/nomusic/commit/7c76e6479a1a40b1f78cae9312444e69d1191e23) now throws explicit `AUTHORIZED_LOCAL_SOURCE_TOO_SHORT_FOR_DATASPEC` before local commitment if known length exceeds remaining bytes. The entire original DataSource is used only if alternate bytes have never been committed. No post-commit publisher mixing; no clipped source returned as clean EOF. Synthetic regression cases cover whole original fallback, successful exact short read, post-commit denial, and no-fallback denial.

2. **Deferred source owner-close boundary:** the outer `NativeDeferredDataSourceFactory` could previously ignore synchronous owner `close()` while the selected source was still being constructed, or return successful `open` after close happened during listener registration / original open. Commit [`b7ce0c40`](https://github.com/manufact-test/nomusic/commit/b7ce0c401ea7d9507674da373dcf5c4ec920867d) adds an explicit cancellation state and rejects that stale result, closing a newly constructed selected source exactly once. A later *new* open remains legal with the same pinned original selection. Three deterministic JVM fixtures cover close during Factory.a(), transfer listener registration, and original source open.

## Verified CI

- [Two-level Proxy JVM #47318539490](https://github.com/manufact-test/nomusic/actions/runs/47318539490): **SUCCESS**.
- [Source-first full JVM #47318539603](https://github.com/manufact-test/nomusic/actions/runs/47318539603): **SUCCESS**.
- Earlier [#179 JVM #47318402828](https://github.com/manufact-test/nomusic/actions/runs/47318402828) and [#47318402139](https://github.com/manufact-test/nomusic/actions/runs/47318402139): **SUCCESS**. Observer module [#47318402254](https://github.com/manufact-test/nomusic/actions/runs/47318402254) **SUCCESS**.
- #180 Android source-only module [#47318539316](https://github.com/manufact-test/nomusic/actions/runs/47318539316): check final CI outcome (was in progress at document writing). A module compilation is not a native Yandex launcher/audio test.

## Remaining blocker

Publisher-authorized native host/signing/integration is still unavailable. Independent-signature original-package ARM13 MAIN exits `EXIT_SELF` for unproven cause; unmodified publisher original lives. The version-specific original selected Track/Album/edition+grant → Factory → selected DataSource → SampleStream → decoder/PCM cannot be tested as a live joined chain without authorized host. These code changes do not activate the dormant source-first Proxy or bypass integrity/DRM/auth/Play Protect. All 19 gates NO-GO pending live evidence. Do not hand out a read-only module as CELIKOM APK.
