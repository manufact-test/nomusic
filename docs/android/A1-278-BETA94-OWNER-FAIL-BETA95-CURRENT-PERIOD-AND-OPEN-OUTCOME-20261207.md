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
- Updated JVM static and Java source-batch tests, owner export filename contract and readme. BETA95 is source-only until full CI checks and separate owner-approved private DRAFT export. Prior BETA94 authorization is already consumed.

## Next
Check BETA95 source CI JVM and native ARM13; fix narrow regressions. Do not trigger `[export-beta-audio]` on a commit until a NEW explicit BETA95 owner export authorization. If later exported, owner updates BETA94 on HONOR 50, plays `Как в 2010-м` from zero without seeking, sends NEW BETA95 TXT. Look at exact current PeriodID/Timeline/MediaItem and actual first open outcome; only then consider a bounded fix without weakening fail-closed gates.
Related: A1-277, A1-276, A1-204, device-host0-trial/README-RU.txt.

## Final source-gate verification after narrow CI marker fixes
- Final BETA95 source commit: `86cbbe402b438d90203565ca03758e5093e7cdd3`.
- [Full BETA95 GitHub Actions #47772559230](https://github.com/manufact-test/nomusic/actions/runs/47772559230): **SUCCESS**; JVM **PASS**, native ARM13 publisher-first 75s **PASS**; native account/signature gate retained. CI verdict is NOT proof of alternate audio on HONOR 50.
- [Exact native renderer JVM #47772251119](https://github.com/manufact-test/nomusic/actions/runs/47772251119): SUCCESS. [Android module compile #47772251146](https://github.com/manufact-test/nomusic/actions/runs/47772251146): SUCCESS (the earlier source revision).
- Initial BETA95 CI failures were stale hardcoded BETA94 diagnostic-marker assertions in native-renderer workflow and postlogin tests, narrowly aligned to BETA95 in commits `ee2a70bc8e0f870b6329760fca2897d57e5e20ab` and `86cbbe402b438d90203565ca03758e5093e7cdd3`. No source/ALT changes in these fixes.
- **No APK exported**: export/package steps **SKIPPED**, no new DRAFT release and no publication. Existing BETA94 DRAFT unchanged. A new owner-only BETA95 export requires a new explicit owner instruction; do not reuse already consumed BETA94 authorization.

## Private owner BETA95 export completed (one-off, authorization consumed)
2026-12-07: owner explicitly replied «ок» authorizing ONE private BETA95 APK export. Source commit `0d6ec032fb7d2b93f3707df808ccef19b8f29165` with `[export-beta-audio]` passed [workflow #47774524941](https://github.com/manufact-test/nomusic/actions/runs/47774524941): JVM PASS, native ARM13 publisher-first 75s PASS, existing signer gate PASS. Private DRAFT release [BETA95](https://github.com/manufact-test/nomusic/releases/tag/untagged-8408e73b0c22c58a8bcd) created; `draft=true`, `published_at=null`, four assets. APK `CELIKOM-A1-BETA95-HOST0-Y2025-HONOR50-20261207.apk` (71,798,764 bytes), SHA-256 `7d864c05e47201439dea26d5805ca51e3166fa1390d7e5984db808efa92930b7`. Consent is CONSUMED; do not make further exports or publish. APK has NOT been tested by owner on HONOR 50, real ALT replacement not proven. Next: update BETA94 in place without clearing data, reproduce target from zero, export owner TXT, examine new publisher PERIOD/ITEM gates and true ORIGINAL_OPEN_RETURNED/THROWN.
