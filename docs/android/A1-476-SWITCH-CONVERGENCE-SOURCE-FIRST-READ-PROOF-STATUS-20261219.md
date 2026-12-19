# CELIKOM Android A1-476 — safe source/first-read convergence proof, pending owner acoustic retest

**Date:** 2026-12-19. **Status:** A1-476 diagnostic candidate, **P0 AUDIO NO-GO** until HONOR 50 listening. This is not a claim that Stop/Start now converge after one track.

## Inputs and immutable guardrails

- Authoritative predecessor: `docs/android/A1-475-HONOR50-24025600-SWITCH-CONVERGENCE-ROOT-EVIDENCE-AND-NEXT-CHAT-HANDOFF-20261219.md`.
- Private diagnostic only, never committed publicly: `/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797700060525.txt` (4,102 lines).
- GOLDEN audio `24025593`, commit `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`: immutable.
- A1-474 signed 24025600 and its **phone-confirmed working full Start restart** are the baseline. The helper is deliberately **unchanged**.
- Previous GOLDEN recovery 24025601 remains archived; A1-476 independent higher-version emergency candidate is 24025603.
- No server/account/origin-Yandex/Cipher/decoder/FileInfo patcher/audio grant/queue/player-stop/seek/MediaItem changes; update-existing only.

## Proven issue and bounded conclusion

- **Stop:** the control plane commits `enabled=NO` while the code explicitly reports `NO_CURRENT_PLAYER_RESELECT`; previously prepared/reused source may outlive that mode boundary. The source of any particular owner-heard song **is not individually proven**.
- **Start:** auxiliary framework Activity successfully forces a new MAIN PID on the actual HONOR 50. It does **not** make every first file response eligible, as 15/17 later new-process grants were READY with DTO_PATCH, 2/17 UNAVAILABLE. Source selection and first positive audio read do not have a one-to-one pairing to these events.
- An automatic force-reload/queue purge at this point could regress the golden audio and the now-working helper. We **did not** ship a speculative behavioral correction.

## What was implemented, isolated experiment

Branch: `experiment/android-a1-476-convergence-source-proof-v24025602-20261219`.

1. New `ModeTransitionSourceReadWitness.java`: bounded, read-only identity observer. Tracks exact first original/native DataSource open plus first **positive** byte read, owner epoch/mode on both edges, exact original source-setter generation and birth epoch if existing factory/selection proves them. No reading/altering source bytes. Labels are only `CELIKOM` when the exact transient URL digest matches a **successfully** rewritten FileInfo URL (or a truly native alternate positive read); otherwise `UNKNOWN`. **No unproven ORIGINAL label.** Weak object identity; at most 96 sources, 64 transient grant digests, 128 emitted per process and at most 48 per epoch, no IDs/audio/URLs/tokens in output. The passive hooks keep a bounded RAM copy; **only explicit UI Stop/Start taps** flush prior source-read enums into the already-existing durable private mode trace before full restart. No synchronous filesystem I/O in audio callbacks.
2. In `ExitCallsiteWitness.java`, passive calls on the already-existing exact native setter, FileInfo successful patch, confirmed selected original factory DataSource, successful open, first positive read. New event tags `A1_476_SOURCE_OPEN` and `A1_476_FIRST_POSITIVE_READ`, plus surviving old-process `A1_476_DURABLE_SOURCE_READ` at UI-boundary export, carry only synthetic source number, selector generation, setter birth epoch, open epoch, read epoch, START/STOP, CELIKOM/UNKNOWN, EXACT/UNBOUND. Do not equate any DTO patch alone to audio.
3. New isolated JVM contract test for bounded logging, source identity, actual positive-read prerequisite, Stop source reuse witness, and fail-UNKNOWN. Branch-specific GOLDEN parity tests allow exactly one new *passive* Java class on top of existing allowlists; exact GOLDEN audio files still compared byte-for-byte against immutable commit.
4. Dedicated version-locked GitHub Actions workflow `.github/workflows/android-a1-476-convergence-source-proof-private.yml`, versionCode **24025602**, original signed owner `UPDATE_EXISTING` process and manifest checks.
5. Completely independent recovery branch `recovery/android-a1-476-golden-failsafe-v24025603-20261219`, workflow `.github/workflows/android-a1-476-golden-failsafe-private.yml`, versionCode **24025603**, built from previous GOLDEN recovery; no A1-474 helper and no A1-476 trace.

**Readout rule:** `BIRTH_EPOCH` less than open/read `EPOCH` plus exact selected source may point to a retained previous-selection source. `KIND_CELIKOM` *with positive read* is actual byte-route evidence, but NOT phone audible acoustic verification. `KIND_UNKNOWN` is never synonymous with Yandex original, especially when source URL is masked, transformed or another route supplies audio. First-read evidence must be explicitly linked to the owner's new selected song before claiming a complete Stop/Start fix. UNKNOWN should remain visible.

## Owner acceptance gate (once signed CI artifacts exist)

1. Install only the **signed 24025602** on HONOR 50 *over* 24025600, never uninstall or clear app data. Verify **24025603 recovery is signed and downloadable first**.
2. Check 3–4 approved songs including «2010» cold; after Stop select 5–10 fresh songs and a repeat; after Start expect existing white «Перезапуск CELIKOM», home screen, paused player and the real PID change; resume manually, then 5–10 tracks and a repeat; 2–3 cycles. Listen, record only actual sound verdict and unusual silence/seek. Do not infer from button status.
3. Export diagnostics if still mismatched. Analyze new event tags with mode-switch trace and actual owner-observed order. If A1-476 causes a new failure, record **NO-GO** and install the higher-version 24025603 private recovery over current without uninstall.
4. Only after confirmed read/source lifecycle is there a safe single-mechanism convergence correction for next signed version. Keep process restart exactly as user-verified.

## Build and conclusion

Build runs and hash are recorded separately after GitHub CI finishes. No artifact should be described as signed, downloadable, or stable until its verification succeeds. **There is no owner acoustic result for A1-476**. This branch is a precisely bounded diagnostic advancement, not a fully achieved Stop/Start convergence fix.

## Verified signed candidate (A1-476 v24025602)

- CI run: [50517114733](https://github.com/manufact-test/nomusic/actions/runs/50517114733), both validation and build-and-deliver **SUCCESS**.
- Exact built-source commit: `76f05ec0e764198517a8205562d797482c2ea468` (later branch commits are tests/docs, not a different APK).
- Signed APK: `CELIKOM-A1-476-24025602-STOP-START-RESTART-TEST.apk` (72,052,774 bytes), SHA-256 `ae4ed59522b74b8bb0199de3cfab3ae45a0f15526d793fa848230e19d2acdd1d`.
- Artifact: [17322000889](https://github.com/manufact-test/nomusic/actions/runs/50517114733/artifacts/17322000889). Contains the APK and build provenance. Embedded module DEX was independently inspected and includes `ModeTransitionSourceReadWitness`, `A1_476_FIRST_POSITIVE_READ`, `A1_476_DURABLE_SOURCE_READ` and the existing framework restart helper.
- Package: `pro.celikom.yandex.nativeclonelab`; versionCode `24025602`; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING` only. Native runtime/acoustic status **NOT TESTED**.
- The previous CI run 50516912014 was also green but is an earlier code revision; owner should use artifact **17322000889** only, never confuse builds with same versionCode.

### One-time recovery only; do not keep regenerating GOLDEN

- Recovery v24025603 CI run [50516792217](https://github.com/manufact-test/nomusic/actions/runs/50516792217): both jobs **SUCCESS**, artifact [17321209078](https://github.com/manufact-test/nomusic/actions/runs/50516792217/artifacts/17321209078).
- Signed recovery APK SHA-256 `8e2a386ad38425d0d54ac6f50d7941ce902e0f95febfd8cce7deab8ef4ab0ccc`, 72,028,140 bytes; signer/package match original. This is a rollback file, not a repair and not a new GOLDEN.
- **Do not produce yet another GOLDEN/recovery version for A1-476.** Preserve this signed artifact. If the owner installs a new experiment with a version higher than 24025603, its rollback plan must be explicitly reassessed before the new APK, not silently multiply recovery builds.

### Next actual development gate

Use the single owner run on 24025602 to contrast exact source-birth vs open/read mode epochs on Stop and after true Start PID change. In particular correlate bounded `A1_476_DURABLE_SOURCE_READ` events with `STOP_TAP`/`START_TAP` and Exo first-positive-read events; count UNKNOWN honestly. If the observation shows pre-switch source objects bound to post-switch read after Stop, look for a strictly scoped safe next-selection refresh (no `stop()` or queue purge); if Start shows new sources born before owner grant/activation, isolate the startup order before touching FileInfo logic. Without the single-source join this remains NO-GO, and green CI is not evidence that the actual audible problem is fixed.
