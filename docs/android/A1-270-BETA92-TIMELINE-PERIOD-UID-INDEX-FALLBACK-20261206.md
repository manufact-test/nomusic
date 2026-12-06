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

## 3. Source checkpoint

Working repository: `manufact-test/nomusic`

Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

BETA92 source/test commit: `399ebe5d798225eb990630dc1ad68b3d4a633d1c`. Subsequent commits on this same branch update only handoff documentation; resolve the live branch HEAD by branch name before any further work.

BETA92 commits:
- `dcecb2c64eeffbb83ff539d4a1b9c08d7999b547` — exact Timeline period-index fallback in the current PeriodID classifier.
- `3f2372c0cd4c0cce9a8b3abafde5c7ad45e96e97` — resolve and register the Timeline period-index method by exact signature.
- `399ebe5d798225eb990630dc1ad68b3d4a633d1c` — add the regression contract test and update the diagnostic build marker to BETA92.

## 4. Validation state

- BETA91 workflow `47676421256` succeeded for source commit `382d70bb5f6a64da1844ea127e88f18a6c4586d1`; it does **not** validate BETA92.
- The available GitHub connector did not start a new workflow for BETA92 commits. The BETA92 push and draft PR checks returned no workflow runs.
- No BETA92 APK has been built or delivered.
- No signing key, signature, release tag, or public release was changed or created.

The BETA92 build must use the existing owner-signed workflow and existing uploaded issuer-signed 2025 XAPK. Do not create a new signature or change #120/HOST0.

## 5. Next exact steps

1. Resolve the live HEAD of the working branch and run the existing owner BETA91 build workflow against it. The BETA92 code/test commit is `399ebe5d798225eb990630dc1ad68b3d4a633d1c`; later commits on the branch only update handoff documentation. Confirm the APK diagnostic marker is `A1_BETA92_2010_OWNER_TIMELINE_PERIOD_INDEX_STRUCTURAL_NATIVE_EXO_TRIAL_20261206` and the hook reports `CURRENT_PERIOD_UID_INDEX=REGISTERED`.
2. Run the existing JVM regression, Android 13 ARM64 + ARMv7 publisher-first test, signer verification, and owner-only private draft packaging. Do not merge or publish.
3. Install BETA92 over BETA91 on HONOR 50 without uninstalling or clearing data. Ensure CELIKOM authorization is active.
4. Start `Как в 2010-м` from 0:00 and do not seek before the first sound. Export the complete TXT regardless of the result.
5. Accept audio only when the owner phone audibly plays the CELIKOM alternate and the diagnostic confirms the same-source path with `DATASOURCE_ARMED`, `AUDIO_OPEN`, positive `AUDIO_READ`, and the current-period read witness. If the Timeline-index hook is unavailable or the indices differ, the old fail-closed behavior remains.

## 6. Frozen constraints

- Do not replan or change architecture.
- Keep #120/HOST0 and the existing owner signer.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`.
- No DRM/signature bypass, no global PCM/source rewrite, no second player.
- All non-target tracks remain ORIGINAL.
- No original/ALT byte mixing within one DataSource.
- No public release. The target remains the single owner-approved test track.
