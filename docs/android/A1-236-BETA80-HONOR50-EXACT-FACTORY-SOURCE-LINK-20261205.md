# A1-236 — BETA80 HONOR50 exact Child Factory → opened DataSource correlation, 05.12.2026

## 1. BETA79 native check is complete

Workflow run [#47506366566](https://github.com/manufact-test/nomusic/actions/runs/47506366566) completed **SUCCESS** on commit `2eb43264ef23a70a81d6d1ce0dbf89e7f884c5e9`.

- JVM issuer/proxy contract — SUCCESS.
- Native Android 13 ARM64 + ARMv7 guest boot — SUCCESS.
- No-suppression publisher-first side-by-side 75s test — SUCCESS.
- Cleanup of guest, private XAPK, signing material and temporary APKs — SUCCESS.
- Explicit owner APK package/delivery steps — SKIPPED because export opt-in was not requested.

This is a native launch/coexistence safety result, **not acoustic replacement acceptance**. No BETA79 APK was exported by this run.

## 2. BETA80 read-only diagnostic

Runtime source logic remains the code already tested in commit `2eb43264ef23a70a81d6d1ce0dbf89e7f884c5e9`. BETA80 changes the diagnostic identity marker and packages the new event already added there:

`AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK`

At the exact first DataSource open, the event compares by object identity:
1. original #120 Child Factory retained at Child birth;
2. nested Factory recorded as the creator of this exact DataSource;
3. same descriptor, Track/source tuple and current setter generation.

It reports finite read-only statuses only. No source mutation, no alternate installation, no host change, no admission guard relaxation. `SOURCE_FIRST_BATCH_READ_ONLY=true`.

BETA80 build markers:
- `NAV_V80_Y2025_HOST_LINKED_TRACK_ALBUM_PERIODID_FACTORY_SOURCE_LINK`
- `A1_BETA80_HOST_LINKED_TRACK_ALBUM_PERIODID_FACTORY_SOURCE_LINK_20261205`

Owner APK name:
`CELIKOM-A1-BETA80-HOST0-Y2025-HONOR50-20261205.apk`

## 3. Delivery gate

BETA80 owner APK export is opt-in and occurs only after the **new** full JVM + publisher-first ARM13 75s workflow succeeds and the existing persistent owner signer is verified. The delivery envelope is a private draft release targeted at `main`; it is not published as a public release or stable build. If any gate fails, no APK is delivered.

The BETA79 run did not export an APK; do not use or rename any older artifact as BETA80.

## 4. Owner phone test after delivery

Install BETA80 over BETA79 without uninstalling or clearing data. First confirm normal Yandex playback remains intact. Then test the established control track: Рамиль — «Ау», Album ID `38902809`, Track ID `144530503`. Keep it playing for 20–30 seconds and export the complete diagnostic TXT while it is still playing.

First inspect:
- `AUDIO_CHROMA120_MODE0_FACTORY_SOURCE_LINK`
- `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN`
- renderer state and read result; a ready non-EOS buffer read (-4) is still required.

Interpretation:
- `MODE0_CHILD_FACTORY_IS_ACTIVE_EXO_NESTED_FACTORY`: exact Factory identity matches; continue with selected PeriodID/current queue/generation and renderer activation.
- `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY`: actual nested Factory differs; trace the real factory path, do not modify an unrelated Ir8 Factory.
- `MODE0_FACTORY_SOURCE_CHILD_SETTER_EPOCH_REVOKED` or `MODE0_FACTORY_SOURCE_CHILD_BIRTH_NOT_FOUND`: current-generation Child/descriptor join is missing or revoked; never reuse stale births.

## 5. Guardrails

- Preserve #120, HOST0, persistent owner signer and the one-APK topology.
- Do not change `main`, backend, Windows, OTA or stable.
- Do not bypass publisher signatures or weaken Track/Album/Factory/PeriodID/queue checks.
- Do not enable `SOURCE_FIRST_BATCH_READ_ONLY`.
- A green CI, UI status, DataSource open, AudioTrack call or signed grant is not proof of audible alternate playback.
- Only owner confirmation on HONOR 50 plus evidence that the original decoder receives the approved alternate can close the audio task.
