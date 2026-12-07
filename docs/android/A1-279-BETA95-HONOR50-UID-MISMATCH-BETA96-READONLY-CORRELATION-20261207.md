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

## Final BETA96 one-time owner-approved DRAFT delivery (2026-12-07)
- Explicit owner response: «да», approving ONE BETA96 private owner export. Approval consumed by push commit `a214f7419424687c9d5a3fc865c450dba2df9338` with `[export-beta-audio]`.
- [Full GitHub Actions run #47780506768](https://github.com/manufact-test/nomusic/actions/runs/47780506768) completed **SUCCESS**, first attempt: JVM PASS, Native Android13 ARM64/ARMv7 publisher-first no-suppression 75s PASS, packaging PASS, DRAFT delivery PASS and private cleanup PASS.
- Existing permanent owner signer: `owner_apk_signer_provenance=PERSISTENT_OWNER_SIGNER`, `owner_apk_signer_verified=true`; signer SHA-256 and installed cert both `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Install mode `UPDATE_EXISTING`; fresh install authorized `false`.
- Owner-only **unpublished DRAFT release** (release ID `472007544`, `draft=true`, `published_at=null`): https://github.com/manufact-test/nomusic/releases/tag/untagged-db42dc6190fb54d0f16c. No public release or Chrome publication.
- Owner APK: `CELIKOM-A1-BETA96-HOST0-Y2025-HONOR50-20261207.apk`; 71,798,764 bytes; SHA-256 `8e2f50031eb5819631e5e6b0c7f236485ccbbf2ca42c138e6075a918dd70f23e`; four release assets verified uploaded: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt.
- Direct APK: https://github.com/manufact-test/nomusic/releases/download/untagged-db42dc6190fb54d0f16c/CELIKOM-A1-BETA96-HOST0-Y2025-HONOR50-20261207.apk.
- Acoustic replacement NOT proven. Native gate explicitly says `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; no actual HONOR 50 BETA96 TXT yet. Next owner action: install IN PLACE over BETA95, do NOT uninstall/clear data, start «Как в 2010-м» at 0:00 without seeking, listen 20–30 seconds, export and send the new BETA96 TXT. Inspect SAME `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION`, `PUBLISHER_PERIOD_GATE`, `ARM_GATE`, original open outcome and ALT Open/Read counters in one target source frame. No further export until separately approved.
