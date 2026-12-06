> **Final owner export checkpoint, 2026-12-06:** Full native owner export [#47691089009](https://github.com/manufact-test/nomusic/actions/runs/47691089009) completed **SUCCESS**, with existing signer and `UPDATE_EXISTING`. Private draft and checksum verified. See [A1-271](A1-271-BETA92-PRIVATE-OWNER-APK-READY-HONOR50-WAIT-DIAGNOSTICS-20261206.md) for owner download and diagnostic handoff. BETA92 audible ALT remains **UNPROVEN**; the earlier in-progress states below are historical.

> **2026-12-06 update (post-handoff):** Full BETA92 owner CI run [#47687269084](https://github.com/manufact-test/nomusic/actions/runs/47687269084) completed **SUCCESS**, including JVM, native ARM13 publisher-first and existing signer checks. After that result, existing owner-only export was requested via harmless README commit `c7fb1b66d5e6a4a830eba2acf3cf78b247e44fad` with `[export-beta-audio]`. Export workflow [#47691089009](https://github.com/manufact-test/nomusic/actions/runs/47691089009) was confirmed started, JVM **PASS**, native ARM13 **in progress** when noted. APK receipt and owner acoustic result are **NOT YET VERIFIED**; do not claim delivery, alter signer, or publish. Source audio behavior unchanged since the reviewed BETA92 code.

# A1-270 — BETA92 exact Timeline period-index fallback
Date: 2026-12-06

Status: **source change committed; BETA92 has not yet been built or accepted on the owner phone.** Do not describe this as an audio fix until the real Yandex-player test confirms audible CELIKOM bytes.

## 1. BETA91 owner-phone evidence

Diagnostic: `CELIKOM-A1-Diagnostics-1796577826603.txt` (2,495 lines), exported from HONOR 50 on BETA91.

Confirmed:
- Owner request and grant were admitted: `GRANT_ADMITTED=ONE`, `DECISION_ALTERNATE=ONE`.
- The original Child → Factory → nested Factory → DataSource chain was exact: `MODE0_CHILD_FACTORY_EXACT_DESCRIPTOR_NESTED_SOURCE_CHAIN`.
- The first UC2 request was a byte-zero whole-start request. The source chain was not rejected for a non-zero byte offset.
- S01–S08 were recorded as the same selection; the S08 current-track/Album/source chain passed.
- The owner alternate resource and codec preparation were available.

But:
- `DATASOURCE_ARMED=NONE`
- `AUDIO_OPEN=NONE`
- `AUDIO_READ=NONE`
- `CELIKOM_REPLACEMENT=NOT_CONNECTED`
- `LIVE_PERIOD_NO_READ_WITNESS=MANY`

The period-ID probes also recorded `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`; the final first-open decision was collapsed to `MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED`. Therefore the owner grant, alternate asset, and Child/Factory source chain were not the blocker. The remaining rejection was the current-player PeriodID identity check, before the exact current-item observer could complete the selected-child proof.

## 2. Narrow BETA92 change

The previous gate compared the factory PeriodID UID and current PlaybackInfo UID only by Java object reference. That can reject two UID objects which the current signed Timeline resolves to the same period.

BETA92 adds a read-only, fail-closed fallback:
- Resolve the Timeline's unique public method with the exact Media3 contract shape `getIndexOfPeriod(Object): int`.
- If the UID references differ, accept structural period identity only when both UIDs resolve to the same non-negative index in the same current Timeline.
- The existing period/ad integer fields must also match.
- Recheck the Timeline object, both UID references, both indices, PlaybackInfo, player engine, setter generation, and original source after the lookup.
- The existing exact selected-child observer still runs afterward. A different period index, missing method, ambiguous method, changed Timeline, or missing child proof remains rejected.
- No `equals()` call is made on opaque publisher UID objects.

This changes only the false-negative PeriodID identity comparison. It does not relax the owner grant, target track/Album, exact Child/Factory/Descriptor, source binding, byte-zero first-open, one-owner scope, or no-mixing requirements.

## 2a. Pre-build review correction

A source review found that the first BETA92 implementation passed `CURRENT_PERIOD_UID_INDEX` to `onHookRegistration(...)`, but this is not a member of the native callback-hook registration enum. That call would throw before the new capability could be used.

**Corrected before any BETA92 build:** removed both invalid enum-registration calls. The Timeline method is now reported only through the existing diagnostic event `AUDIO_NATIVE_RENDERER_HOOK; origin=CURRENT_PERIOD_UID_INDEX; error=REGISTERED|NO_HOOK`. This is a read-only reflection capability marker, not a LibXposed callback hook. The regression test now verifies that the marker is absent from the callback-hook enum and that the method's allowlist accepts the same-Timeline period-index result.

The BETA92 owner workflow and packaging contract were also aligned: workflow display name, owner APK filename, artifact exporter, artifact regression, and Russian owner instructions now consistently say BETA92. The owner README instructs an in-place update over BETA91. The source-level review checks now pass for the exact Timeline method shape, same-Timeline recheck, fail-closed allowlist, diagnostic-only marker, BETA92 package name, and unchanged read-only guard. These are source checks only, not a substitute for the workflow's JVM/native gates.

## 3. Source checkpoint

Working repository: `manufact-test/nomusic`

Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

BETA92 source/test/build-contract commits (all on the working branch):
- `dcecb2c64eeffbb83ff539d4a1b9c08d7999b547` — exact Timeline period-index fallback in the current PeriodID classifier.
- `3f2372c0cd4c0cce9a8b3abafde5c7ad45e96e97` — resolve and register the Timeline period-index method by exact signature.
- `399ebe5d798225eb990630dc1ad68b3d4a633d1c` — initial regression contract and BETA92 diagnostic marker.
- `61128691da66b0e734d8d2fc4481f9514da7aaac` — remove the unsupported callback-hook enum registration; keep the Timeline capability diagnostic-only.
- `3cb738df738407f43a1caef556fbc9bcfe1e5403` — regression guard against unsupported enum registration.
- `29c4fc9f767aac32e8f80229d251a2a54cac0f16` — correct the regression test to inspect the native hook enum and match the multiline allowlist.
- `36ee2b510d0cab65c9335768af1613a7fc1df20c` — BETA92 owner workflow display name, output filename and private draft metadata.
- `5be82d8528ef1530bad216cf88320fed399b8cd0` — BETA92 APK artifact filename.
- `58919cc6cf401964d41683864f662c51f1c00fdc` — artifact filename regression update.
- `22b9b327eb974e81059e33ab374f868357a66303` — BETA92 HONOR 50 owner instructions.
- `29c4fc9f767aac32e8f80229d251a2a54cac0f16` — final static regression test correction.
- `842a378c753f4aa084a12a410263b56c26e4e694` — correct the multiline allowlist regex in the regression test.
- `3273aa7ccb243caae1dc29e5195b7710309a2bcb` — align Stage B source assertions with the active BETA92 markers.
- `dde1bb39f0c8c5eb49351ab6e3a14245aabbda1c` — align the independent NAV17 workflow's embedded source-marker assertions with BETA92.
- `ba2494a26e4d0e5e366b76f5910219afd817b669` — align the remaining post-login source-contract assertion with BETA92.

Later commits may update documentation; resolve the live branch HEAD by branch name before any further work.

## 4. Validation state

- BETA91 workflow `47676421256` succeeded for source commit `382d70bb5f6a64da1844ea127e88f18a6c4586d1`; it does **not** validate BETA92.
- BETA92 runs `47685295079` (#961) and `47685497833` (#962) stopped in JVM because two Stage B tests still expected BETA91 markers. Corrected in `3273aa7ccb243caae1dc29e5195b7710309a2bcb`.
- BETA92 run `47686981380` (#963) passed JVM but stopped in native preflight on one remaining BETA91 marker in `test_a1_postlogin_receipt_witness.py`. Corrected in `ba2494a26e4d0e5e366b76f5910219afd817b669`.
- Independent NAV17 run `47686981365` (#597) found two embedded BETA91 assertions in `.github/workflows/android-a1-native-renderer-observer-jvm.yml`; corrected in `dde1bb39f0c8c5eb49351ab6e3a14245aabbda1c`. Follow-up NAV17 run `47687091763` (#598) **SUCCESS**. Independent #170 module compile `47687091857` (#237) **SUCCESS**.
- BETA92 run `47687091734` (#964) passed JVM but stopped on the same now-corrected post-login marker. Current full owner run `47687269084` (#965), source `ba2494a26e4d0e5e366b76f5910219afd817b669`: **JVM PASS; native Android 13 ARM64/ARMv7 publisher-first gate is in progress**. This is the current acceptance run.
- The workflow `.github/workflows/android-a1-metrica-init-state-observer-arm13.yml` (ID `416008150`) is active and supports both push and manual `workflow_dispatch`. Its push path filter includes the owner README. A push commit whose message contains `[export-beta-audio]` sets the owner APK export gate; on push, fresh-install authorization remains false. This is the established owner-export method used in earlier CELIKOM builds.
- Workflow display name, APK output filename, artifact exporter/test and Russian owner instructions now consistently say BETA92.
- No BETA92 APK has been built or delivered yet. No signing key, signature, tag, or public release has been changed or created.

The BETA92 build must use the existing owner-signed workflow and existing uploaded issuer-signed 2025 XAPK. Do not create a new signature or change #120/HOST0.

## 5. Next exact steps

1. Let current run [#47687269084](https://github.com/manufact-test/nomusic/actions/runs/47687269084) complete its native Android 13 ARM64/ARMv7 publisher-first and persistent owner signer gates. If it fails, fix the exact failed gate before requesting an APK.
2. Only after those gates pass, create one owner-export trigger commit on the same branch with `[export-beta-audio]` in the commit message and a harmless update to the tracked `android/native-yandex-hooklab/device-host0-trial/README-RU.txt`. This automatically reruns the full workflow and enables only the private owner APK draft step; fresh-install authorization stays false. Do not merge or publish.
3. Verify the resulting run, private draft receipt, `CELIKOM-A1-BETA92-HOST0-Y2025-HONOR50-20261206.apk`, persistent signer, `UPDATE_EXISTING`, BUILD-PROVENANCE and SHA256 before giving the APK to the owner.
3. Confirm the APK diagnostic marker is `A1_BETA92_2010_OWNER_TIMELINE_PERIOD_INDEX_STRUCTURAL_NATIVE_EXO_TRIAL_20261206` and the diagnostic event reports `CURRENT_PERIOD_UID_INDEX=REGISTERED`. This marker means only that the read-only Timeline method was resolved; it is not an audio or callback-hook pass.
4. Install BETA92 over BETA91 on HONOR 50 without uninstalling or clearing data. Ensure CELIKOM authorization is active.
5. Start `Как в 2010-м` from 0:00 and do not seek before the first sound. Export the complete TXT regardless of the result.
6. Accept audio only when the owner phone audibly plays the CELIKOM alternate and the diagnostic confirms the same-source path with `DATASOURCE_ARMED`, `AUDIO_OPEN`, positive `AUDIO_READ`, and the current-period read witness. If `CURRENT_PERIOD_UID_INDEX=NO_HOOK` or the indices differ, the old fail-closed behavior remains.

## 6. Frozen constraints

- Do not replan or change architecture.
- Keep #120/HOST0 and the existing owner signer.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`.
- No DRM/signature bypass, no global PCM/source rewrite, no second player.
- All non-target tracks remain ORIGINAL.
- No original/ALT byte mixing within one DataSource.
- No public release. The target remains the single owner-approved test track.
