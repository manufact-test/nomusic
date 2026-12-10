# A1-342 — MAINLINE-1: один комплексный owner TXT, факты и релизная очистка

Дата: 10 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
APK code/test SHA: `9e691b709e37772e0f91a13342847a021f918029`  
Private DRAFT: [CI #48571206740 attempt 2](https://github.com/manufact-test/nomusic/actions/runs/48571206740) — PASS, original source audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.  
Owner capture: `CELIKOM-A1-Diagnostics-1796915526400.txt` (local private input, **not committed to GitHub**). Snapshot has 2,532 lines, of which 787 events belong to the bounded main diagnostic session; remaining lines include its export summaries plus separately trimmed Passport section. Do not equate total physical lines with main-session event count.

## Текущие проверенные результаты — никаких догадок о звуке

- `DIAGNOSTIC_BUILD=MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210`. The installed build is the intended diagnostic generation.
- Main diagnostic: `TOTAL_EVENTS_787`, `TAIL_DROPPED_EVENTS_0`, `TRUNCATED_EVENTS_0`, `TAIL_DROPPED_BYTES_0`; local writer `WRITE_FAILURES_0`, `CONTEXT_MISSING_0`, `CONTEXT_PENDING_0`, `FILTERED_0`. Passport snapshot separately reports `OK` and `COUNTERS_NOT_OBSERVED` for its own per-process writer; this does not undo the main-process quality result. A local Passport rotation has `LAST_ROTATION_32810`; do not claim retention of its entire lifetime history.
- 5 MAINLINE track generations. 8 Resolve attempts: **3 APPROVED, 5 NOT_FOUND**. Three `SIGNED_GRANT VALIDATED`, three `AUDIO_RANGE VALIDATED`. Three FileInfo requests captured; each produced two response observations (`BODY_OTHER` ineligible + `FILEINFO_SHAPE` eligible).
- Exactly one eligible response obtained `FILEINFO_GRANT READY`, then `DTO_PATCH APPLIED`; two other eligible generations had `FILEINFO_GRANT UNAVAILABLE` due to NOT_FOUND. `DTO_PATCH_1` in MAINLINE_AUDIT_CORE and `AUDIO_FCK_REPLACEMENT=FILEINFO_DTO PATCHED` agree. **Live response → grant → DTO patch confirmed in this owner session**.
- `CIPHER_MARKER_INIT_4`, `AUDIO_FCK_CIPHER_PASSTHROUGH=MANY`, `UNBOUND_CIPHER_PASSTHROUGH_CALLS_19775`, `UNBOUND_CIPHER_INSTANCES_4`; `FIRST_PASSTHROUGH_0` is a *correlation* counter, not an absence of Cipher passthrough. In this TXT all four marker-init trace events precede the single `DTO_PATCH APPLIED`. No later init before export, so the existing 30-second/unique-candidate join cannot bind this late patch to the earlier Cipher instances. `EXACT_DTO_CIPHER_JOIN_UNPROVEN` remains honest. **Do not modify marker key, extend temporal window, or infer broken playback.**
- Player/decoder observed: `CODEC_CONFIG_3` (MPEG 2 / AAC 1), `CODEC_START_8`, `CODEC_FLUSH_5`, AudioTrack `PLAY_7`, `PAUSE_7`, `FLUSH_5`, `STOP_5`, `RELEASE_5`. 5 flushes only mean seek **or reset**, not proof of exactly five user seeks. Exact bound Codec/AudioTrack objects remain 0 because the earlier Cipher join was unbound.
- Platform MediaSession observers: `SET_CALLBACK_CALLS_2`, `CALLBACK_HOOKS_13`, `CALLBACK_ACTUAL_CALLS_0`. Proven only that the instrumented MediaSession callback path did not capture dispatch; manual owner-accepted playback controls continue to stand. **Do not remove player controls or claim they do not work.**
- `MAINLINE_AUDIT_LEGACY`: renderer attach 3, original Exo open 30, Child 3, deferred attempt 1; `DIFFERENT_CHILD_RETURN_0`, **`ALT_EXO_OPEN_0`, `ALT_EXO_READ_0`**. Source-first: `NOT_CONNECTED`. PCM: `STAGE=IDLE`, `WRITE_ATTEMPTS=0`, `ACCEPTED_BYTES=0`. These alternate paths are not part of working MAINLINE-1.
- `A1_SOURCE_BATCH SESSION_1_S01...S08=SAME_SELECTION`, target session count one; it is source-batch identity evidence, **not the same exact object proof as the three independent FileInfo generations**. `SESSION_1_SOURCE_REF_AT_EXPORT=WEAK_LOST` is weak history at export, not an observed sound failure.
- `NATIVE_170GPR_OBSERVER=ATTACH_YES_TARGET_NO`: #170 target-specific code **not verified executing** in #120 host; do not remove shared `NativeHookEntry` as a whole based on that.
- Metrica `MUSIC_APP EXC_OTHER` and privacy-safe site hashes remain; Android UI was active and diagnostic export succeeded. No evidence in this file alone to declare these exceptions benign or root-cause a user-visible crash. Acoustic subjective PASS for this exact diagnostic APK cannot be proven from TXT; earlier owner album PASS remains accepted.

## What the A1-341 reason probes answered

For 3 eligible FileInfo response generations:
- `ORIGINAL_SOURCE_ID_RELATION=CURRENT_SOURCE_ID_UNAVAILABLE` ×3.
- `ORIGINAL_SOURCE_JOIN_REASON=SOURCE_LINK_IDENTITY_MISMATCH` ×2.
- `ORIGINAL_SOURCE_JOIN_REASON=CREATOR_TRACK_ALBUM_MISMATCH` ×1.
- `ORIGINAL_SOURCE_JOIN=NOT_JOINED` ×3 for eligible, +3 additional `NOT_JOINED` events for ineligible BODY_OTHER observations, whose join was not attempted.

**Critically:** the proven positive `DTO_PATCH APPLIED` occurs even when Stage B reports `SOURCE_LINK_IDENTITY_MISMATCH`. Stage B is attribution/observer only, **not DTO patch gate**. The earlier static wrapper-token-vs-real-Album conditional difference remains a possible gate distinction in other sessions; this capture did not emit `CURRENT_SETTER_WRAPPER_TOKEN_NOT_ALBUM`, so do **not** assert it caused this session's mismatch. No production Stage B gate change is justified.

## Cleanup verdict — method/cluster scope, not whole mixed classes

| Group | Classification | Decision now |
| --- | --- | --- |
| `NativeOwnerControlPlane` FileInfo Resolve/grant/cache; `FileInfoGrantCache`; `NativeFileInfoReplacementPolicy`; `CelikoFileInfoResponsePatcher`; `CelikoCipherPassthrough`; matching `ExitCallsiteWitness` hooks | **ACTIVE_REQUIRED** | Keep unchanged: current capture proves positive owner grant + DTO patch and Cipher passthrough. |
| Original Yandex Exo/Media3/Codec/AudioTrack and minimal observers supporting audio-failure diagnosis | **ACTIVE_REQUIRED / OBSERVABILITY** | Keep; do not confuse source-batch observers with alternate audio bytes. |
| `StageBAudioEvidence`, `NativeSourceBatchTrace`, renderer/Child/factory instrumentation and class-backed original-source probes | **OBSERVABILITY + LEGACY_CANDIDATE (mixed)** | Some observers *actively run*; 0 alternate reads does not permit deleting entire classes. Keep production observer boundaries; freeze SOURCE_FIRST branch. |
| MediaSession callback witness and static dispatch scanner | **OBSERVABILITY / UNKNOWN_DISPATCH** | Existing hook captured no control invocations; removing or rewriting controls from zero counter is unsound. Keep as diagnostic evidence without extending scanner before launch. |
| `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence` | **APK-EXCLUDED, no production caller, source/test retired candidate** | Already excluded by Gradle sourceSet + JavaCompile and verified absent from own module DEX (A1-334 inventory). The new owner trace has no PCM/alternate activity. **No runtime/APK bytecode to remove for these classes**; physical deletion of historical source/tests/CI remains gated by `retire_proof=false` and cannot improve the user APK. Do not spend release-critical time here. |
| #170 nativehooklab target code | **VERSION-FENCED / not #120 playback path** | Attach YES, target NO; version guard intentionally restricts activation. Shared entrypoint/resources remain. No delete without separate dependency proof. |

### Fast release path
1. Mark the single comprehensive APK and diagnostics **completed** and retain the established owner-reported full-album PASS. No second diagnostic APK, no repeated album regression solely to fill optional Stage B or temporal join gaps.
2. **Freeze audio code and SOURCE_FIRST/PCM/alternate activation.** The 3 strongest dead-class candidates are already absent from APK. Do not risk release on physical deletion that offers no shipped-runtime benefit.
3. Next active work: **existing backend admin** `server/src/Admin/AdminPanel.php`, `server/src/Entitlement/*`, `server/src/Billing/*`: map real catalog/edition, signed Resolve/grants, subscription/trial and incident/audit flows against proven MAINLINE-1. Avoid a duplicate admin/entitlement system.
4. Only later, in a **separate gated cleanup** with source/reflection/test/CI proof, physically delete orphan candidate files and their tests/CI. Do not remove classes that participated in this owner capture.

Safety: neither raw TXT nor track IDs, URLs, signed grants, tokens, audio bytes, account IDs, or vendor stack traces are added to GitHub. No source/audio/routing code modification in A1-342.

## Final owner field acceptance — 10 December 2026

**OWNER-REPORTED FULL ALBUM PASS** for the MAINLINE-1 diagnostic APK, on HONOR 50 in a car using **mobile internet**. The owner listened to the **entire CELIKOM replacement-song album** and explicitly confirmed **zero audible lags**, working pause/resume, seeking and track switching throughout. This supersedes the earlier "manual acceptance not yet reconfirmed for this exact diagnostic APK" caution above. It is an owner-observed functional test, not a proof of exact DTO→Cipher object identity. **Do not request another album test and do not touch working audio.**

One comprehensive owner TXT is already analyzed above; Android audio is **OWNER-ACCEPTED / FROZEN for current release preparation**. Unresolved attribution/temporal-correlation detail is diagnostic/optional and should not block immediate existing-admin work. Server/admin deployment and public publication are still **NOT DONE / NOT AUTHORIZED**.
