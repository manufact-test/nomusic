# CELIKOM Android A1 — #199–201 owner Stop/range/URI/producer fallback guard

**Date:** 2026-12-04. **Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
**Entry checkpoint:** `5632a60f80f2c117e8300957e9c7086f3e85ca0e`.
**Source checkpoint:** `0a4a17a18b5b95216b403220233594816dff1768`.

## Actual production-source fixes

- [`379b9d51`](https://github.com/manufact-test/nomusic/commit/379b9d51525eff85e9903fc8b2d59f1852a9aa80) protects `NativeProxyDataSourceFactory.openLocalOnce` after external current-binding checks and after `DataSpecRangeReader.read`. A synchronous Stop/seek in the owner callbacks cannot create a fresh RandomAccessFile or dispatch init/start after the cancellation. `getUri` now pins the exact opened file handle, completed open and active DataSpec across binding and `UriFactory` callbacks. A synchronous stop during either callback can no longer disclose a stale selected audio URI.
- [`6ee83b99`](https://github.com/manufact-test/nomusic/commit/6ee83b991164a4f2a80544b7a70eb03c842c2ac8) prevents an interrupted `openLocal` from mistaking a callback-triggered Stop+stale binding for an ordinary failed-local precommit and reopening the publisher source. The initial regression revealed an additional preflight shortcut: CI on this intermediate commit correctly **FAILED** with assertion `Stop from stale grant callback must never start original audio` (#195). This was a real uncovered bug, not a fixture count typo.
- [`0a4a17a1`](https://github.com/manufact-test/nomusic/commit/0a4a17a18b5b95216b403220233594816dff1768) fixes that preflight path too: the initial `Binding.isCurrent` verification now has its own guarded cancellation epoch, so no publisher fallback is created after owner Stop. Legitimate no-binding original fallback, explicit owner resume, and existing source-first/seek tests are preserved.

## Proof scope

- [Final source-first JVM #47335175555](https://github.com/manufact-test/nomusic/actions/runs/47335175555) **SUCCESS**.
- [Final two-level JVM #47335175546](https://github.com/manufact-test/nomusic/actions/runs/47335175546) **SUCCESS**.
- [Earlier #379b9d source-first JVM #47334961325](https://github.com/manufact-test/nomusic/actions/runs/47334961325) **SUCCESS**, [two-level #47334961380](https://github.com/manufact-test/nomusic/actions/runs/47334961380) **SUCCESS**.
- Android standalone #170 compile [#47335175729](https://github.com/manufact-test/nomusic/actions/runs/47335175729) **SUCCESS** and original current-source observer module compile [#47335175602](https://github.com/manufact-test/nomusic/actions/runs/47335175602) **SUCCESS**. These jobs compile isolated CELIKOM modules only; neither starts the publisher host nor confirms a live decoder or audio.

## Unresolved hard release boundary

Staged source contracts are **not** loaded in any authorized original Yandex Music native host. Independently signed original-package client still self-exits; no root-cause claim and no signature/auth/DRM/Play Protect bypass. The real selected current Track/Album/edition+grant → original Factory → concrete `g73` DataSource → selected SampleStream → single decoder/PCM has **not** been observed and no owner has heard the alternate audio. Preserve 19-gate **NO-GO**. No user playback APK to send. Main/backend/Windows/OTA/stable/original publisher/BETA archives untouched.

**Next work**: only verified lawful issuer-native host integration plus real period/source/decoder ownership can unlock release gate. Avoid additional synthetic-only busywork as a substitute for this missing integration.
