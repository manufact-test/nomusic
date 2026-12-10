# A1-334 — MAINLINE-1 owner capture: FileInfo/source join remains unproven; no DTO patch

> **Текущая передача работы:** сквозная карта FileInfo/Cipher, Player controls и diagnostic/export path обновлена в [A1-337](A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md); актуальная точка и следующие действия — в [NEXT-CHAT.md](NEXT-CHAT.md). Этот файл сохраняет исторические доказательства; его старые next-step/HEAD инструкции не переопределяют A1-337 и главный регламент.

> **Приоритет 10.12.2026:** текущие цели, порядок работ и правила определяет [CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md). Технические факты этого документа сохраняются как исторические доказательства, но старые предложения о немедленной APK/диагностике/удалении применять только если они не противоречат главному регламенту. Ручной PASS альбома остаётся принятым; повторять его без регрессии не нужно.

**Примечание:** раздел 8 с предложением о второй targeted APK — исторический план, а не текущая команда. Сначала завершить статическую карту и только потом определять реальную необходимость единой комплексной диагностики.

Date: 2026-12-10  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Branch HEAD after export workflow commit: `5800b0e5b11dcec6544c20b40e3c698f3feedd78`  
Code checkpoint used by the APK: `5fab5f452526fc87cad7980774c72f0aa4b1bd44`  
Owner-accepted audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`  
Workflow: [#48507045232](https://github.com/manufact-test/nomusic/actions/runs/48507045232)  
Owner diagnostic: `CELIKOM-A1-Diagnostics-1796893750901.txt`

**This document analyzes the received owner capture. It does not change audio behavior, signer, APK, backend, or publication state.**

## 1. Export integrity and APK provenance

- Diagnostic build marker: `MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210`.
- Baseline marker: `OWNER_ACCEPTED_SOURCE_3BE79DA`.
- Export: 750 events; 0 dropped events/bytes; 0 truncated events; 0 write failures; 0 missing/pending context events. The bounded session is complete.
- CI run #48507045232 completed successfully. Owner signer was verified; install mode is `UPDATE_EXISTING`; fresh install was not authorized; CI did not touch the owner's phone.
- APK SHA-256: `81ca2a618242af7336ea0847ecde03e457fabe29ad7bba2b00aaa2a2117daf38`.
- Actual compiled-module DEX inventory: 7/7 required own classes present; `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence` absent from the APK; excluded #170 packaged count 0. Inventory explicitly reports `retire_proof=false` and preserves source/tests. This proves packaging exclusion, **not** that the source/test clusters are permanently unused.

## 2. Mainline FileInfo response path

Observed startup state:

- FileInfo Retrofit Response constructor hook: REGISTERED.
- OkHttp `parseResponse` hook: NOT_REGISTERED.
- Response-body getter hook: NOT_REGISTERED; getter calls 0.
- FileInfo response observations: FEW.
- FileInfo replacements: NONE.
- FileInfo replacement misses: FEW.
- Cipher hooks: REGISTERED (6 init hooks, 12 transform hooks); unsupported transforms: NONE.

Two response generations were recorded (`52ACEE89F1144065`, `E7E7B6720CE24FE3`). For each, the FileInfo response TrackId matched its own previously observed FileInfo request. This is only request/response identity, not proof that the request belongs to the currently selected audible source.

Response outcomes:

- `BODY_CLASS_QU8` / `BODY_OTHER`: response was not eligible for replacement.
- `BODY_CLASS_MUSICBACKENDRESPONSE` / `FILEINFO_SHAPE`: response passed the shape/HTTP eligibility check, but `ORIGINAL_SOURCE_JOIN=NOT_JOINED`; the current selected source was not proven to be this response's source.
- The owner grant lookup started; the off-main wait completed; the corresponding resolve returned `NOT_FOUND`; pending state was released; the response cache missed; the grant was unavailable.
- No DTO patch was applied: `DTO_PATCH_0`; therefore no CELIKOM replacement URL was written into the observed FileInfo DTO.

The FileInfo resolve path recorded `NOT_FOUND`, while grant parse rejection, signed-grant rejection, range rejection and transport/JSON errors were all NONE. In the implementation, this bucket means the resolve result was null or did not report `found=true`; it is not evidence of a signature or range-validation failure.

**Important attribution limit:** the export also contains aggregate successful owner/FileInfo resolve, signed-grant and audio-range counters. Two other correlation generations show signed-grant/range events, but none of the four generations is joined to a DTO patch, Cipher, codec or AudioTrack. These aggregate successes cannot be assigned to the target 2010 source.

## 3. Target 2010 source versus FileInfo request

- `A1_SOURCE_BATCH TARGET_2010=ONE_SESSION`: one target source session was observed.
- `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`: the current target Track/Album/Player Source lineage was observed.
- The FileInfo response's own request TrackId matched, but `ORIGINAL_SOURCE_JOIN=NOT_JOINED`. Therefore the response cannot yet be attributed to that current target source.
- The source constant in `NativeSourceBatchTrace` is `132465315`; the code comment calls it a candidate from an MTS listing, not an independently confirmed Yandex ID. The next step must verify the authoritative Yandex TrackId and compare it to the FileInfo request without exporting raw IDs.
- Do not silently change the allowlist or treat the backend `NOT_FOUND` as a proven target-2010 catalogue miss until this identity join is established.

## 4. Cipher, codec and AudioTrack correlation

Mainline summary:

- DTO patches: 0.
- Marker Cipher init events: 5.
- First correlated Cipher passthrough: 0.
- Codec configure: 3; codec start: 7; codec flush: 4.
- AudioTrack play: 6; pause: 5; flush: 4; stop: 4; release: 4.
- Temporal events: 109; unbound events: 42.

Correlation quality:

- Unbound trace events: 42.
- Unbound binding attempts: 48.
- Unbound Cipher instances: 5.
- Unbound Cipher passthrough calls: 17,414.
- Ambiguous bindings: 0; evicted entries: 0.

All four per-generation summaries report `PATCHED_NO`, zero correlated Cipher instances/passthrough, zero correlated codec instances/starts and zero correlated AudioTrack instances. Marker Cipher events report `NO_RECENT_DTO_PATCH`.

Interpretation: the APK observed Cipher/codec/platform activity, but this capture had no successful FileInfo DTO patch to serve as the upstream correlation anchor. Therefore it does **not** test whether the current DTO-to-Cipher correlation would succeed after a real patch. Do not call the 17,414 passthrough calls errors, and do not attribute the five marker Cipher instances to the target 2010 song.

The exact DTO→Cipher object/callsite join remains UNPROVEN; temporal correlation is not exact identity proof.

## 5. Original Exo path and legacy source-first/PCM paths

- Original Exo opens and positive reads were observed; no evidence of an I/O failure in the original path.
- Legacy summary: renderer attach 3; Exo open observed 30; Child observed 3; deferred attempt 1; different Child return 0; alternate Exo open 0; alternate Exo read 0.
- `AUDIO_STAGE_B_STATUS=CELIKOM_REPLACEMENT_NOT_CONNECTED`.
- First-open candidates were rejected; source-already-touched was MANY; no accepted deferred arm was recorded.
- `A1_SOURCE_BATCH SOURCE_FIRST=NOT_CONNECTED`; `SEEK=NOT_VERIFIED`.
- Owner PCM trial remained IDLE; PCM energy unknown/insufficient; output writes NONE.
- The low-level `SESSION_1_SOURCE_EVENT_S08_RENDERER=NONE` counter is not a missing S08 proof. The dedicated `SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS` and `SESSION_1_S08_GUARDED_RENDERER_CALLBACKS=FEW` confirm the exact target Track+Album+Source chain through original open/positive read, nested factory and guarded renderer callback. Treat this dedicated PASS as the target-bound original-source proof; do not misread the separate low-level event counter.

The original Yandex route was observed. No alternate Exo/PCM route was proven active. Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`; do not activate the old route merely to make a diagnostic counter move.

## 6. Player controls and Metrica

Control summary:

- MediaSession callback hooks registered: 13.
- `setCallback` hooks: 2; setter calls: 2.
- Actual callback invocations: 0; temporal callback context: 0.
- Platform AudioTrack pause/flush/stop/release events exist, but are unbound to the per-track correlation generations.

This does not prove that the user did not pause/resume/seek. It proves only that the current MediaSession callback observer did not see the actual control invocation. Codec/AudioTrack flush events are not enough to certify a seek.

Metrica remains separate from audio: exception summary MANY, classified as `EXC_OTHER`; unknown-site fingerprints include a bounded symbol hash and `VENDOR_FRAME_NOT_OBSERVED`. No exception suppression or vendor behavior change was introduced. Do not treat this as the audio root cause.

## 7. Cleanup decision

No new class can be marked `UNUSED_PROVEN` from this owner capture.

- Keep FileInfo/Cipher, `NativeOwnerControlPlane`, `NativeTrackIdBetaPolicy`, codec/AudioTrack observers and mixed source/renderer classes.
- The three staged candidates remain excluded from this APK, with source and tests preserved. Do not physically delete them until a separate source + reflection/dynamic-loading + tests/CI proof is complete.
- Do not delete `NativeHookEntry` or any mixed class wholesale.
- No audio logic change, no signer change, no app-data reset, no VPN/network experiment and no public release.

## 8. Next action — before any second APK

1. Trace the exact publisher TrackId on the current target source and the FileInfo request/response. The diagnostic must distinguish `MATCH_TARGET_2010` from `OTHER_TRACK` without exporting the raw ID.
2. If the response is the target, inspect the precise rejection reason inside `StageBAudioEvidence.reconcileLateIssuerForSelectedSource` (constructor-key mismatch, issuer-ticket mismatch, weak identity lost, source link mismatch, current setter mismatch, or exact ticket rejected). Existing `NOT_JOINED` is too coarse.
3. Verify that `132465315` is the authoritative Yandex TrackId for «Как в 2010-м». Only then inspect the CELIKOM catalogue mapping for `service=yandex`; the current `NOT_FOUND` must not be attributed to the target before the source join is proven.
4. Inspect the real player control dispatch statically before adding any pause/resume/seek hook. Do not guess methods from MediaSession registration.
5. Only if static analysis cannot settle the join, prepare **one final targeted owner APK** (this is the second and last APK in this diagnostic cycle): safe target-match label + reason-coded source-join result + only statically verified control observer if needed. No audio mutation. Otherwise do not build another APK.

Next chat must read this document, A1-333, A1-332, A1-331, A1-330 and the current `NEXT-CHAT.md`; the APK's code checkpoint is `5fab5f452526fc87cad7980774c72f0aa4b1bd44`, its workflow/export commit is `5800b0e5b11dcec6544c20b40e3c698f3feedd78`, and later commits are documentation-only. Check live branch HEAD before editing. Do not repeat the just-completed owner test or ask for the same TXT again.
