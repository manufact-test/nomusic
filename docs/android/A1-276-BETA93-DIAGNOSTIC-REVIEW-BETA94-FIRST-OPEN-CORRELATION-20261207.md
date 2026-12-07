> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# A1-276 — BETA93 diagnostic review and BETA94 first-open source-batch correlation
Date: 2026-12-07

## Status

BETA93 owner diagnostic received and analyzed. BETA94 read-only source instrumentation is committed and the full BETA94 source/native CI workflow passed. **No BETA94 owner APK has been exported. No real HONOR 50 audio-substitution proof exists.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA94 code checkpoint tested by CI: `9f60bf8ac45072d11f3dc2df8bcebe535d88d25f`

## BETA93 diagnostic evidence

Input: `CELIKOM-A1-Diagnostics-1796587499268.txt` (2553 exported lines).

The export contains `LOG_TRIMMED;error=KEEP_LAST_32KB` and `DIAGNOSTIC_TRIM_BYTES;error=LAST_ROTATION_32870`; the file snapshot reports `RETAINED_63786` and `UNREAD_0`. Treat this as the complete supplied export, not as an untrimmed original process log.

BETA93 pre-context buffer worked:
- `WRITE_FAILURES=0`
- `CONTEXT_BUFFERED=111`
- `CONTEXT_MISSING=0`
- `CONTEXT_PENDING=0`
- `FILTERED=0`

## Target session: SESSION_1

The target source-batch stages were:
- S01 FileInfo: `SAME_SELECTION`
- S02 Descriptor: `MISSING`
- S03 Factory: `SAME_SELECTION`
- S04 Child Source: `SAME_SELECTION`
- S05 Player Setter: `SAME_SELECTION`
- S06 Period Prepare: `SAME_SELECTION`
- S07 DataSource Open: `MISSING`
- S08 Renderer Read: `MISSING`

Descriptor and Factory evidence:
- `SESSION_1_SOURCE_CHILD_DESCRIPTOR_CTOR=CONSTRUCTED`
- `SESSION_1_SOURCE_CHILD_DESCRIPTOR_CTOR_WRAPPER=DIFFERENT_REF`
- `SESSION_1_SOURCE_FACTORY_ENTRY_CHILD_DESCRIPTOR=SAME_REF`
- `SESSION_1_SOURCE_FACTORY_CHILD_DESCRIPTOR=SAME_REF`
- `SESSION_1_SOURCE_FACTORY_DESCRIPTOR_CTOR=CONSTRUCTED`
- `SESSION_1_SOURCE_DESCRIPTOR_CTOR_TRACK=UNRESOLVED`
- `SESSION_1_SOURCE_DESCRIPTOR_CTOR_ALBUM=UNRESOLVED`
- `SESSION_1_SOURCE_FACTORY_DESCRIPTOR_BUILDER=OBSERVED_AT_FACTORY`
- `SESSION_1_SOURCE_FACTORY_ALBUM_AT_CALLBACK=SAME_REF`
- `SESSION_1_S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE=MISSING`
- `SESSION_1_S02_TRACK_ALBUM_PROOF=MISSING`

Nested Factory and first-open evidence:
- `SESSION_1_SOURCE_NESTED_FACTORY_BIRTH=EXACT_BIRTH`
- `SESSION_1_SOURCE_NESTED_FACTORY_OPEN=NONE`
- `SESSION_1_SOURCE_FIRST_OPEN_DESCRIPTOR_CHILD=MISSING`
- `SESSION_1_SOURCE_FIRST_OPEN_DESCRIPTOR_FACTORY=MISSING`
- `SESSION_1_SOURCE_FIRST_OPEN_DESCRIPTOR_ALBUM=MISSING`
- `SESSION_1_SOURCE_FIRST_OPEN_INSTANCE=MISSING`
- `SESSION_1_SOURCE_FIRST_OPEN_ORIGINAL_OPEN_COUNT=NONE`
- `SESSION_1_SOURCE_FIRST_OPEN_TO_FIRST_READ=MISSING`

This makes the Descriptor constructor scope/wrapper identity a concrete lead: the selected Child and Factory descriptor references agree, but constructor Track/Album proof is unresolved and the constructor Wrapper reference differs. It is not yet a proven root cause of the missing DataSource open.

**Do not attach global counts to SESSION_1.** Values such as `FIRST_OPEN_CANDIDATE_ACCEPTED=ONE`, `FIRST_OPEN_DEFERRED_ARM_REJECTED=ONE`, and `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING=MANY` are global aggregates. BETA93 did not prove that they belong to the target session.

The export also records `CELIKOM_REPLACEMENT=NOT_CONNECTED`. No target-session S07/S08, ALT audio read, or acoustic replacement was proven.

## BETA94 implementation

BETA94 adds a read-only first-open attempt snapshot to the exact target source-batch frame.

It records:
- DataSource identity against the nested-factory birth source
- Descriptor identity against the selected Child and Factory descriptors
- outer and nested Factory identity
- setter-generation match and whether the frame is current
- exact factory, current-period, UC2/spec, and arm-gate reasons
- original DataSource open outcome: `PENDING`, `ORIGINAL_OPEN_RETURNED`, or `ORIGINAL_OPEN_THROWN`
- conflict if multiple DataSource instances appear for the same target frame

The attempt is recorded only when an exact successful owner-target source frame can be resolved. If it cannot, the global correlation event reports the failure status; no unrelated source is attributed to the target.

The generic Factory mismatch is replaced with the detailed `MODE0_PREOPEN_CHAIN_*` rejection reason. No S02 or S07 evidence is promoted by this diagnostic snapshot.

**Frozen behavior preserved:**
- `SOURCE_FIRST_BATCH_READ_ONLY=true`
- no publisher DataSource replacement
- no change to audio routing, readData, byte offsets, or logical-zero handling
- no relaxation of Child/Descriptor/Factory/Period identity checks
- no change to the approved #120 / HOST0 architecture or #204 roadmap

## CI results

Full BETA94 workflow:
- [GitHub Actions #47709023633](https://github.com/manufact-test/nomusic/actions/runs/47709023633) — **SUCCESS**
- Source checkpoint: `9f60bf8ac45072d11f3dc2df8bcebe535d88d25f`
- Native verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`
- Native result explicitly reports `audio_or_account_tested=false`, `owner_phone_touched=false`, `acoustic_product_proven=false`, `host0_verified_same_runtime_playback=false`, and `stage_a=NO_GO`.

Supporting checks:
- [JVM observer regressions #47708612560](https://github.com/manufact-test/nomusic/actions/runs/47708612560) — SUCCESS
- [Read-only module compile #47708612574](https://github.com/manufact-test/nomusic/actions/runs/47708612574) — SUCCESS
- [Clone-alone differential ARM13 #47708612586](https://github.com/manufact-test/nomusic/actions/runs/47708612586) — SUCCESS; auxiliary diagnostic only, not product acceptance
- [Signed Track/Album identity audit #47708052913](https://github.com/manufact-test/nomusic/actions/runs/47708052913) — SUCCESS

The owner APK export and owner-phone instruction packaging steps were **skipped**. The workflow confirms `publisher_source_published=false`, `own_lab_apk_published=false`, `owner_phone_touched=false`, and `acoustic_product_proven=false`.

## Next action

- Архивное требование отдельного разрешения на тестовую APK отменено. Действуют только обязательные CI, постоянная подпись и приватный DRAFT.
- do not trigger the `[export-beta-audio]` opt-in
- do not create or publish a release
- do not claim a BETA94 APK exists

After export is authorized, install BETA94 over the existing BETA93 installation on HONOR 50 (UPDATE_EXISTING; no fresh install), play the target track from 0:00 without seeking, export the diagnostic, and inspect `AUDIO_CHROMASYNC_MODE0_FIRST_OPEN_SOURCE_BATCH_LINK` plus `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_*`.

Do not enable ALT or loosen guards until the exact target-session Descriptor/Factory/DataSource chain and original open/read evidence are established.
