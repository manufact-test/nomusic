# A1-279 — BETA95 owner HONOR 50 no ALT; first-open UID mismatch; BETA96 scoped read-only correlation
Date: 2026-12-07

## Actual owner input
`CELIKOM-A1-Diagnostics-1796630586669.txt`, 2072 lines, 169997 bytes, received with "не работает"; no audio swap on HONOR 50. Diagnostic marker `A1_BETA95_2010_OWNER_FIRST_OPEN_CURRENT_PERIOD_PROBE_REAL_OUTCOME_NATIVE_EXO_TRIAL_20261207`. Export WRITE_FAILURES_0_CONTEXT_BUFFERED_111_CONTEXT_MISSING_0_CONTEXT_PENDING_0_FILTERED_0; logs rotated but own source batch complete.

Target SESSION_1 S01–S08 all SAME_SELECTION; exact source-first DataSource/Child Descriptor/Factory outer+nested SAME_REF, setter generation SAME, first-open frame LATEST, count ONE and conflict NO. UC2 URI_OFFSET_0_POSITION_0_LENGTH_524288. Signed owner MPEG READY and grant admitted, DECISION_ALTERNATE=ONE, but DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE and SOURCE_FIRST=NOT_CONNECTED.
BETA95 corrected prior false ORIGINAL_OPEN_THROWN: actual target `SOURCE_FIRST_OPEN_ATTEMPT_OUTCOME=ORIGINAL_OPEN_RETURNED`, original source works.
The blocking gate is `SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_PERIOD_GATE=MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`, current `MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED` and arm `CURRENT_SOURCE_NOT_ATTESTED`. `PUBLISHER_ITEM_GATE=MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD` means early exit BEFORE actual current Window MediaItem comparison. This marker is NOT evidence of a different current item. Earlier renderer aggregate `PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_DIFFERENT=ONE` does not prove first-open/current session ID; don't borrow it. Original prepare position `POSITION_US_100000` is timestamp not ALT file byte offset.

## BETA96 exact narrow diagnostic-only source change
A publisher factory PeriodUID may be absent from a parent PlaybackInfo Timeline, or may belong to a real queued/non-current prefetch. **Do not assume which.** Preserve all original audio gates. Add `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION` inside the SAME bounded session, only when exact first-open factory/current PeriodUID mismatch is confirmed:
- Read only the pinned signed original publisher current Timeline's getIndexOfPeriod(Object) for factory UID and current PlaybackInfo UID, encode present/absent/different index as enum; compare PeriodID's two int fields as SAME/OTHER; no IDs logged.
- Independently resolve current PlaybackInfo UID → publisher Timeline Period → Window MediaItem, then feed the exact current item object and exact first-open DataSource to the existing Stage B original Child birth/factory/source observer. Report SAME_CHILD_REF, DIFFERENT_CHILD_REF or unavailable; no equals()/hashCode() on model objects.
- Validate engine/source/setter/PeriodUID/Timeline reference stability before returning; discard observations on any mutation. This only records source-scoped read-only evidence; **does not** promote selected factory PeriodID or arm alternate audio.
- JVM fake fixture proves matching child reference and different child reference both leave original `classifyMode0PublisherCurrentItemAtOriginalPrepare` rejecting; wrong source fails closed. Source trace regression pins the new field to exact SESSION_1.
- Keep one APK #120/HOST0, A1-204, existing permanent owner signer, `SOURCE_FIRST_BATCH_READ_ONLY=true`, no fallback/mixing/synthetic byte offsets, original read path unchanged. No public release.

## Next
Check BETA96 JVM/Android ARM13 source CI on the actual commit and fix narrow failures. **NO BETA96 owner export is approved**: BETA95 run #47774524941 consumed its explicit one-time consent. Do not trigger `[export-beta-audio]` or create any new DRAFT without owner's separate instruction. If later approved, update BETA95 in place, test target 2010 from zero, export new TXT. Then distinguish genuine current MediaItem mismatch (prefetch) from same Child ref with absent factory UID in parent Timeline and research a fully attested mapping without weakening guards.
Related: A1-278, A1-277, A1-204, NEXT-CHAT.md, device-host0-trial/README-RU.txt.

## Final exact BETA96 source gates and delivery policy
- BETA96 source commit: `be2d9f1383d29c8dbf297952e7dbb7922b1a6fcf` (no export token).
- [Full BETA96 CI #47777873973](https://github.com/manufact-test/nomusic/actions/runs/47777873973): **SUCCESS**: JVM issuer-contract PASS, native ARM13 publisher-first 75s PASS, existing signer/isolated gates PASS.
- [Native renderer JVM #47777874073](https://github.com/manufact-test/nomusic/actions/runs/47777874073) SUCCESS; [Android #170 compile #47777874083](https://github.com/manufact-test/nomusic/actions/runs/47777874083) SUCCESS; [Track/Album static audit #47777874076](https://github.com/manufact-test/nomusic/actions/runs/47777874076) SUCCESS.
- **No new owner APK was exported:** `Package Russian owner-phone test instructions` and `Deliver accepted owner-phone APK as unpublished owner-only draft release` both SKIPPED in full BETA96 CI. Old BETA95 DRAFT remains unchanged. Prior BETA95 single-export authorization consumed; new BETA96 owner DRAFT requires separate explicit authorization. Do not publish.
- These code gates are NOT acoustic proof; still need a genuine HONOR 50 BETA96 TXT after any separately permitted export, especially target `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION`.
