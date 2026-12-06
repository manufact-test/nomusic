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

Later commits may update documentation; resolve the live branch HEAD by branch name before any further work.

## 4. Validation state

- BETA91 workflow `47676421256` succeeded for source commit `382d70bb5f6a64da1844ea127e88f18a6c4586d1`; it does **not** validate BETA92.
- No BETA92 workflow run has started yet; the GitHub connector can edit repository files but does not expose the `workflow_dispatch` action. Connector-created commits and the earlier temporary-base draft PR produced no BETA92 run.
- The existing workflow `.github/workflows/android-a1-metrica-init-state-observer-arm13.yml` (workflow ID `416008150`) supports manual `workflow_dispatch`.
- Its `export_diagnostic_apk` input defaults to `false`; it must be explicitly set to `true` to package and deliver the owner APK after all gates pass. Keep `authorize_fresh_clone_install=false` for the normal in-place BETA91 update.
- Workflow display name, APK output filename, artifact exporter/test and owner README have been updated to BETA92.
- No BETA92 APK has been built or delivered. No signing key, signature, release tag, or public release was changed or created.

The BETA92 build must use the existing owner-signed workflow and existing uploaded issuer-signed 2025 XAPK. Do not create a new signature or change #120/HOST0.

## 5. Next exact steps

1. Open [the existing owner workflow](https://github.com/manufact-test/nomusic/actions/workflows/416008150). Select branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`, set `export_diagnostic_apk=true`, and leave `authorize_fresh_clone_install=false`. This is a manual workflow dispatch; the available connector cannot start it.
2. Let the existing JVM regression, Android 13 ARM64 + ARMv7 publisher-first test, persistent owner signer verification, and private draft packaging complete. The output must be `CELIKOM-A1-BETA92-HOST0-Y2025-HONOR50-20261206.apk`; release must remain `draft=true`. Do not merge or publish.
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
