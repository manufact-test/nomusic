> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# A1-278 — HONOR 50 BETA94 diagnostic; BETA95 exact current-period veto and true open outcome
Date: 2026-12-07

## Confirmed BETA94 owner facts
Input owner TXT: `CELIKOM-A1-Diagnostics-1796628184506.txt` (2364 lines, 189222 bytes, not copied into public repository). Owner reports no ALT audio on HONOR 50.
- BETA94 marker confirmed; quality `WRITE_FAILURES_0_CONTEXT_BUFFERED_111_CONTEXT_MISSING_0_CONTEXT_PENDING_0_FILTERED_0`; log rotation trims history.
- Target SESSION_1: S01-S08 all SAME_SELECTION; source-bound first-open DataSource, selected Child/Factory Descriptor, outer/nested Factory all SAME_REF; setter SAME, current frame LATEST, spec WHOLE_START, no conflict.
- First UC2 = URI_OFFSET_0_POSITION_0_LENGTH_524288. First-open factory relation `MODE0_CHILD_FACTORY_EXACT_DESCRIPTOR_NESTED_SOURCE_CHAIN`.
- First-open current gate `MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED`; arm gate `CURRENT_SOURCE_NOT_ATTESTED`. Earlier PREPARE snapshot `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT` / `MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD`, but these previous-time markers must NOT be attributed to first-open without its own proof.
- PREPARE position `POSITION_US_100000` is microseconds in original playback, NOT a valid ALT byte offset.
- DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ NONE; SOURCE_FIRST NOT_CONNECTED. Live original Exo reads and guarded renderer callbacks do not prove ALT.

## Confirmed diagnostic bug (NOT proof of publisher open failure)
BETA94 `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_OUTCOME=ORIGINAL_OPEN_THROWN` is UNRELIABLE. `StageBAudioEvidence.onExoSourceInstanceOpenAttempt` recorded THROWN BEFORE `chain.proceed()`, and `NativeSourceBatchTrace.sourceScopedFirstOpenOutcome` only updates when PENDING, so a later successful publisher open cannot replace the prematurely recorded THROWN.

## BETA95 narrow correction
- Attempt leaves FIRST_OPEN outcome PENDING while preserving fail-closed `sourceOpened=false` and touched-source state; only actual success records ORIGINAL_OPEN_RETURNED, actual failure records ORIGINAL_OPEN_THROWN. Reopens cannot rewrite first terminal result.
- Add exact read-only `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_PERIOD_GATE` and `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_ITEM_GATE` at SAME first-open target frame, before generic fail-closed current gate overwrites the original detailed reason. No unscoped aggregate attribution.
- Keep #120/HOST0, A1-204, same signer, `SOURCE_FIRST_BATCH_READ_ONLY=true`, zero-offset and exact Track/Album/edition/Child/Descriptor/Factory/Period/Source identity, publisher-first, no original/ALT-byte mixing, no fallback after commit, no public release. BETA95 does NOT claim acoustic substitution.
- Архивное требование отдельного разрешения на тестовую APK отменено. Действуют только обязательные CI, постоянная подпись и приватный DRAFT.

## Next
- Архивное требование отдельного разрешения на тестовую APK отменено. Действуют только обязательные CI, постоянная подпись и приватный DRAFT.
Related: A1-277, A1-276, A1-204, device-host0-trial/README-RU.txt.

## Final source-gate verification after narrow CI marker fixes
- Final BETA95 source commit: `86cbbe402b438d90203565ca03758e5093e7cdd3`.
- [Full BETA95 GitHub Actions #47772559230](https://github.com/manufact-test/nomusic/actions/runs/47772559230): **SUCCESS**; JVM **PASS**, native ARM13 publisher-first 75s **PASS**; native account/signature gate retained. CI verdict is NOT proof of alternate audio on HONOR 50.
- [Exact native renderer JVM #47772251119](https://github.com/manufact-test/nomusic/actions/runs/47772251119): SUCCESS. [Android module compile #47772251146](https://github.com/manufact-test/nomusic/actions/runs/47772251146): SUCCESS (the earlier source revision).
- Initial BETA95 CI failures were stale hardcoded BETA94 diagnostic-marker assertions in native-renderer workflow and postlogin tests, narrowly aligned to BETA95 in commits `ee2a70bc8e0f870b6329760fca2897d57e5e20ab` and `86cbbe402b438d90203565ca03758e5093e7cdd3`. No source/ALT changes in these fixes.
- Архивное требование отдельного разрешения на тестовую APK отменено. Действуют только обязательные CI, постоянная подпись и приватный DRAFT.

## Private owner BETA95 export completed (one-off, authorization consumed)
- Архивное требование отдельного разрешения на тестовую APK отменено. Действуют только обязательные CI, постоянная подпись и приватный DRAFT.
