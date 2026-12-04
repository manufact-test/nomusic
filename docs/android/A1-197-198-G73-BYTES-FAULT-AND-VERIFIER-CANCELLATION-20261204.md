# CELIKOM Android A1 — #197–198 class-backed g73 fault/cancel fixes

**Date:** 2026-12-04. **Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

## Verified changes

1. [`d6d7b708`](https://github.com/manufact-test/nomusic/commit/d6d7b70891d6db3f2cee4b124b4c8c2f4c0c3bb8): `authorized-integration/src/CelikomLocalG73DataSource170.java` closes the selected local source after an exception in a concrete original `g73.d(bytes) → cuv.a(g73,...)` callback or a read fault. Without this, the local file cursor had already advanced while the decoder did not receive a successful byte count; a subsequent read could silently skip audio. The code only closes the matching epoch, never a newer reentrant Stop/seek. The original source's `g73.f()` dispatches an end event. Regression: callback exception, exactly one end, no read after failure, fresh explicit reopen returns bytes from offset zero. [Synthetic JVM #47334277864](https://github.com/manufact-test/nomusic/actions/runs/47334277864): **SUCCESS**.

2. [`6e3551b7`](https://github.com/manufact-test/nomusic/commit/6e3551b768515a5465aefab49151e261e20cae9f): `check(epoch)` verifies epoch **after** calling the external `Binding.isCurrent()`; an owner callback can synchronously close the source and still return `true`. Regression proves that Stop inside verification aborts old open *before* any original initializing/start callback; an explicit subsequent open works. [Synthetic JVM #47334455799](https://github.com/manufact-test/nomusic/actions/runs/47334455799): **SUCCESS**.

Both modifications are staged inside `authorized-integration`, **not** packaged into the app. No obsolete BETA, main, backend, Windows, OTA, publisher app or DRM/signature/auth/Play Protect was changed.

## Remaining integration blocker

No publisher-authorized native Yandex host able to load this original-class-backed source; independently signed original-package host still exits, exact vendor cause unproven. No run through active original selected Period → `g73` DataSource → SampleStream → decoder/PCM, no audible replacement «Как в 2010-м». Full 19-gate release remains **NO-GO**. Neither synthetic class ABI nor a module compile is an owner APK. Do not ship a diagnostic APK as a playback product. Next useful work requires a lawful native host and real selected decoder ownership proof, not another clone-signature bypass.
