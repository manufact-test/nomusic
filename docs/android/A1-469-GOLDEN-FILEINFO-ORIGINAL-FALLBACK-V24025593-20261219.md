# A1-469 — GOLDEN fail-open FileInfo response reuse recovery, private 24025593

**Date:** 2026-12-19
**Branch:** `fix/android-a1-469-fileinfo-original-fallback-20261219`
**Based on:** A1-467 isolated control-state reset + immutable GOLDEN `09d8a1e3c445b060bcab94e392a094c506823627`
**Owner problem:** first visit to «Как в 2010-м» intermittently silent; other songs normal; revisiting it may work; after Stop this song sometimes still plays CELIKOM while next songs original; after Start status can say enabled with no audible re-substitution.
**Status:** source-change + pure JVM tests PASS; **NO HONOR50 AUDIO ACCEPTANCE**, first-play silence cause not proven. The next-track-only Start/Stop remains unchanged by design. Do not mix with option #3 process restart.

## Evidence and concrete risk

Read exact owner diagnostic `CELIKOM-A1-Diagnostics-1797686865449.txt`, SHA256 `35f50bd0cea3ee48292da732c8db9e160acb283599db69a74232a39c3f162794` in Library `/CELIKOM/Android/Diagnostics/`. The diagnostic explicitly dropped 1,444 events. At least one successful DTO patch after Start lacks a verified matching Cipher/rendered-audio chain; `NOT_FOUND` and `APPROVED` occur across different requests. The raw `TARGET_2010` marker does not establish a song-specific problem. User states «2010» was historically the first song selected during experiments, so a first-track timing / reissued-source trigger is possible but still unconfirmed.

In old GOLDEN `CelikoFileInfoResponsePatcher.patch`, the publisher FileInfo DTO was rewritten in place with a signed CELIKOM URL, MP3 codec and marker key; a later no-grant or Stop branch returned the original response object **as-is**. If the **identical DTO instance** is reissued after a prior patch, this leaves a previously signed CELIKOM URL despite no current grant. This risk is directly demonstrated by original code structure, but **not established to be the cause of the owner's first-play silence**.

## Narrow implementation

Product Java changes from immutable GOLDEN limited to:
1. `ExitCallsiteWitness.loadNextTrackManualStop` — preserved A1-467 one-time restore of AUTO-ON after rejected v90 without deleting user data.
2. `CelikoFileInfoResponsePatcher` — holds exact original URL list, string URL, codec, key and bitrate fields only after successful replacement in a bounded 64-item **identity** snapshot table. On repeating a previously patched DTO, restores the originals before another new grant. No cross-process sharing. Never overwrites vendor-changed fields (a strict current-ours comparison is required). This changes no unpatched FileInfo object.
3. `ExitCallsiteWitness.processFckFileInfoResponse` — on `!eligible` or `grant==null` (includes no CELIKOM version, manual Stop, failed signed resolve) attempts a **known instance only** restore before publisher original response continues. Emits safe enum `ORIGINAL_FALLBACK=REUSED_DTO_RESTORED` only if a restore occurs.

Immutable from GOLDEN: `NativeOwnerControlPlane`, `CelikoCipherPassthrough`, `FileInfoGrantCache`, `NativeFileInfoReplacementPolicy`, `FckResponseConstructorContract`, `FckResponseBodyContract`, `FileInfoPlaybackCorrelation`, `NativeCelikomWebPanel`, vendor XAPK, Passport account logic, server endpoints and soundtrack assets.

## Unit tests and build gates

`CelikoFileInfoResponsePatcherTest.java` covers:
- successful original-to-CELIKOM patch;
- revert of same DTO on no-grant/Stop with exact original list + URL + codec + key + bitrate;
- idempotent subsequent original fallback;
- same DTO reissued and repatched with another signed grant: old CELIKOM URL must NEVER be restored as if it were original;
- genuinely fresh unpatched Yandex DTO remains unchanged;
- after Yandex changes a field itself, stale snapshot must never overwrite that vendor value.

Python contract test `android/native-yandex-hooklab/ci/test_a1_469_original_fallback_contract.py`: exactly two product Java files differ from original GOLDEN, protected current-song/UI/control/cipher/grant files byte-identical.
- Read-only fast JVM gate [run 50494544471](https://github.com/manufact-test/nomusic/actions/runs/50494544471): **SUCCESS**.
- Private ARM13 signed UPDATE_EXISTING APK workflow: `.github/workflows/android-a1-469-fileinfo-original-fallback-private.yml`, versionCode **24025593**, final [run 50494787239](https://github.com/manufact-test/nomusic/actions/runs/50494787239) **SUCCESS**, source commit `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.
- Private artifact [17312855750](https://github.com/manufact-test/nomusic/actions/runs/50494787239/artifacts/17312855750), name `celikom-a1-469-24025593-fileinfo-fallback-private`; APK `CELIKOM-A1-469-24025593-FILEINFO-FALLBACK-TEST.apk`, 72,028,140 bytes, SHA256 `58f67088c4f074f1935e9b727f724eff006504ae99248576ca9f64e7a9bba298`. Independently extracted and checked exact SHA against `BUILD-PROVENANCE.json`: version 24025593, package `pro.celikom.yandex.nativeclonelab`, signer validated by GitHub Actions, UPDATE_EXISTING only, no release, device audio not yet tested.
- Initial A1-469 build [50494614942](https://github.com/manufact-test/nomusic/actions/runs/50494614942) FAILED before packaging because historical A1-437 freeze test pinned the **old** FileInfo patcher SHA. No weakening of all checks: on **this isolated branch only**, patched FileInfo Git blob `8f13eabb4271063eb0b325c7fed0a03f16ddc635` is explicitly whitelisted, while other audio files remain exactly pinned and A1-469 source/JVM tests enforce original-fallback behavior. Subsequent validation [50494732758](https://github.com/manufact-test/nomusic/actions/runs/50494732758) **SUCCESS**.

## Owner HONOR50 acceptance, priority order

1. Update over 24025592. No uninstall/data clear/account reset.
2. Completely cold start, do **not** click Stop/Start yet; first song «2010» → 3–4 different songs → «2010» again. Compare audible original/CELIKOM and any silence.
3. One known track without CELIKOM variant MUST play original Yandex normally, with no silence.
4. Only then Stop → move to **different uncached song** (original should play) → Start → different uncached CELIKOM track (new replacement may start next track; current cached audio is NOT expected to switch immediately). Record UI only separately from acoustic result.
5. Export the new native diagnostic if any track is silent, unexpected cached CELIKOM continues after fresh request, or state says enabled with no audio. The `ORIGINAL_FALLBACK=REUSED_DTO_RESTORED` enum proves protective fallback was exercised, **not** audible music.

## Important limits

- No claim first-track silence fixed: nothing in existing bounded diagnostic proves that it is reused DTO versus independent playback failure.
- No proof original fallback on every no-version track on device. JVM covers only synthetic same-instance cases.
- Stop/Start option #3 (process trampoline) explicitly deferred until stable playback owner acceptance. Current buttons remain next-track-only, do not mislabel `ENABLED` as audible source selection.
- Keep immutable protected branches `integration/android-a1-main-app-fixes-20261219` and `recovery/android-a1-v24025588-golden-source-20261219` untouched.
