> **CURRENT ENTRYPOINT — 17.12.2026:** do not follow the historical instructions below as current work orders. The authoritative handoff is [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md); the consolidated task/regression history is [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md). This 24025559 rollback record is historical; it restored status resolver behavior but did not restore audio. Current work starts from 24025560 owner-result verification. Verify the live branch HEAD before acting.

---

> **SUPERSEDED 16.12.2026:** после owner FAIL APK 24025559 актуальное ДЗ — [A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md](A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md). Эта попытка вернула только status resolver к поведению 24025557; аудиоподмену она не восстановила. Не продолжать статусную работу до восстановления frozen audio baseline.  
>
> **CORRECTION:** прежнее утверждение ниже, что 24025557 была owner-confirmed working audio, отозвано. Семь DTO_PATCH — не подтверждение слышимой подмены. Нет найденного owner PASS по фактическому звуку 24025557.
>
# CELIKOM Android A1-405 — controlled recovery after 24025558

**Date:** 16.12.2026  
**Branch:** `experiment/android-a1-405-combined-owner-honor50-20261214`  
**Recovery source commit:** `c549351a34fd94740a41d4eba1fb6c12072f27bd`  
**Recovery APK versionCode:** `24025559` (owner build only; UPDATE_EXISTING)

## Why this recovery exists

Earlier draft incorrectly described 24025557 as owner-confirmed working audio. Correction: its diagnostic recorded 7 FileInfo DTO patches, but no explicit owner confirmation of audible CELIKOM substitution is present. The owner then reported that in 24025558 substitutions and detection of CELIKOM versions had regressed.

The 24025558 diagnostic recorded:
- 1 successful FileInfo DTO patch (versus 7 in 24025557);
- 7 owner-grant pending/unavailable results (versus 4);
- 3 approved resolve results (versus 7).

These are aggregate diagnostic counts, not a track-by-track proof. They establish a runtime regression but do not, by themselves, prove its cause.

## Source comparison and controlled rollback

Between the owner-tested 24025557 source and 24025558, the only changed Android app source file was `NativeWindowSongPresence.java`. It had gained a larger metadata-variant search (artist-order reversal, sentence-case, and lowercase variants), with additional sequential status HTTP retries.

For recovery commit `c549351`, that status-only class and its related fixtures/tests were restored to the exact 24025557 source behavior. The owner build workflow and version assertions were advanced to 24025559 so Android can update the installed 24025558 package.

**No audio/replacement source was edited.** In particular, this recovery does not modify:
- `ExitCallsiteWitness`;
- `NativeCurrentSong`;
- `NativeOwnerControlPlane`;
- FileInfo request/response hooks or correlation;
- Cipher / response-body hooks;
- MediaSession, ExoPlayer, renderer, source, decoder, or playback hooks;
- the embedded Yandex XAPK, server, or database.

This is a controlled rollback of the status resolver, not proof that the audio regression is fixed. Do not claim recovery until the owner confirms the actual HONOR 50 runtime.

## Automated checks

- Status/HTTP/embedded WebPanel test workflow: run `49893672846` — SUCCESS.
- It reports 247 current-song/stale-action/version-state cases, 97 publisher-only presence checks, and HTTP integration PASS (17 UI states, 28 GETs).
- Android source compile workflow: run `49893672631` — SUCCESS (`A1_405_ANDROID_SOURCE_COMPILE_ONLY_PASS_NO_APK`).
- Owner build workflow: run `49894245825` — SUCCESS; `build-and-deliver` completed all build, signature, package, provenance and upload gates. Artifact `17042794846` (`celikom-a1-405-honor50-apk`).
- APK: `CELIKOM-A1-405-HONOR50-20261214.apk`, versionCode `24025559`, package `pro.celikom.yandex.nativeclonelab`, size `72,019,948` bytes, SHA-256 `5b2a2225b84c02c0a8573e4862de08a6c836068ee4ad47de8b2271925b358a33`.
- Owner signer verified: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; install mode `UPDATE_EXISTING`.
- The extracted embedded module APK entries are byte-for-byte identical to owner-tested 24025557. The only outer APK entry changes versus 24025557 are the manifest/version and regenerated signature metadata.
- Build provenance explicitly says `audio_tested=false` and `native_runtime_tested=false`; this is not owner acceptance. HONOR 50 must confirm the runtime.

## Owner acceptance gate

On HONOR 50, verify the same known-good cases that passed on 24025557:
1. My Wave: a known CELIKOM-owned song is detected and substituted.
2. Our folder: known CELIKOM songs are detected and substituted.
3. Album replacements, including the previously problematic “Хлоп-Хлоп”, are checked separately.
4. Original songs continue to play normally.

Do not change audio code to make these tests pass. If 24025559 still fails, stop and compare runtime state / installed package provenance before touching any audio hook.

The status defect for songs absent from the catalogue remains intentionally unresolved in this recovery. The Hlop-Hlop status issue also remains open: a read-only catalogue lookup found Yandex track `42498648` as approved (`Хлоп-Хлоп`, `GUF, Птаха`, `Город дорог`, `duration_ms=163360`), while Android previously reported `NOT_INDEXED`. Next status-only work must compare the exact Android MediaSession tuple, especially duration, with this row; do not guess variants or touch audio. Variant 3 is not authorized and must not be started.


## Addendum — owner FAIL 24025559 and artifact/runtime correction (16.12.2026)

- Owner reports that after 24025559 statuses returned to the previous behavior, but CELIKOM audio substitution is absent. This is AUDIO FAIL; do not claim recovery.
- The 24025559 diagnostic is CELIKOM-A1-Diagnostics-1797453109165.txt and explicitly identifies V24025559. Do not confuse it with CELIKOM-A1-Diagnostics-1797450053965.txt, which identifies V24025558.
- The 24025559 log records 4 AUDIO_FCK_ORIGINAL_SOURCE_WITNESS=UNAVAILABLE, 4 REQUEST_TRACKID_UNSEEN, response joins 2 RESPONSE_NOT_ELIGIBLE + 2 NO_CURRENT_SOURCE, 29 NO_UNIQUE_CURRENT_REVISION_CANDIDATE, 2 STRICT_JOIN_UNAVAILABLE, 7 STRICT_JOIN_STALE, 8 ORIGINAL_NON_OF6_RETURN, Mode0 DEFERRED_NOT_ELIGIBLE, current child Period/factory gate CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED, first-open arm gate CURRENT_SOURCE_NOT_ATTESTED, and AUDIO_STAGE_B_STATUS=NOT_CONNECTED.
- It also records 2 DTO_PATCH and one correlation with Cipher/codec/AudioTrack events. These are not proof that the exact selected current track received CELIKOM bytes or that the owner heard replacement.
- Direct APK comparison: 24025557 and 24025559 have 6587 outer entries each; five entries differ. The embedded module APK ZIP byte hashes differ, but all 9 extracted inner module entries have identical content hashes (including all three DEX files). The rest of the outer APK content, including origin.apk and loader, is identical. This supports that 24025559 did not introduce new module class content relative to 24025557; it does not explain the owner runtime discrepancy by itself.
- Canonical next action is scoped restoration from frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261, preserving status-only and Account/Passport work. Follow the new audio-restore handoff; do not revert the entire branch.
