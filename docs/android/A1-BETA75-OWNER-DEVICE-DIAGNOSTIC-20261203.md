# CELIKOM A1 BETA75 NAV95 — owner device TXT diagnosis, 2026-12-03

Source supplied by the owner: `CELIKOM-A1-Diagnostics-1796322504145.txt`, 2,135 lines. The diagnostic has an old NAV74 startup marker preserved in a retained log section (line 141), but the current export and active build are NAV75 (lines 364, 750–751). Do **not** mistakenly classify this export as BETA74.

## Definitive observations

- The full owner BETA75 app is running and exposes its top diagnostic button; `DIAGNOSTIC_UI=ATTACHED` (line 708). No proof from this file of a startup crash. Earlier `PREVIOUS_PROCESS_EXIT=USER_REQUESTED` refers to previous sessions, not necessarily a failure in this run.
- Signed CELIKOM backend audio resolved and range preflight succeeded: `OWNER_RESOLVE_APPROVED=ONE` (780), `OWNER_AUDIO_RANGE_VALID=ONE` (791), `SIGNED_AUDIO_READY=ONE` (788). These do NOT prove exact publisher track/album/edition identity or actual alternate bytes played.
- Original Exo opens and reads: `EXO_OPEN_OK=MANY` (912), `EXO_READ_POSITIVE=MANY` (913).
- No alternate authorization or consumption: `GRANT_ADMITTED=NONE` (801), `DECISION_ALTERNATE=NONE` (803), `DATASOURCE_ARMED=NONE` (804), `AUDIO_OPEN=NONE` (805), `AUDIO_STAGE_B_STATUS=NOT_CONNECTED` (1011), `SOURCE_FIRST=NOT_CONNECTED` (1502), owner PCM `OUTPUT_WRITES=NONE` (1508).
- This is by explicit code policy: `ExitCallsiteWitness.SOURCE_FIRST_BATCH_READ_ONLY=true`; startup calls `enableSourceBatchReadOnly()`, which clears and blocks pending alternates; `NativeEarlySourceLifecycleBridge.offerLimitedBetaSignedAudio`, `offerAuthenticatedApprovedAudio`, and `armDeferredOriginalDataSource` return false while read-only. Diagnostic: `SOURCE_BATCH_READ_ONLY=ONE` (1316). Do **not** mistake `FIRST_OPEN_DEFERRED_ARM_REJECTED=ONE` (1047) for a separate exception; `DEFERRED_ARM_ENTER=NONE` (1320), proving the call exited at the read-only guard.
- Important independent missing exact provenance: `S02_DESCRIPTOR=MISSING` (1346), `S08_RENDERER=MISSING` (1352), `SESSION_1_SOURCE_CHILD_SETTER_ALBUM_BRIDGE=SETTER_ALBUM_WRAPPER_TOKEN_ONLY` (1380), `SESSION_1_ALBUM_SCOPE=WRAPPER_TOKEN_ONLY` (1452), `S02_TRACK_ALBUM_PROOF=MISSING` (1411). At renderer read: `PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_DIFFERENT=ONE` (1151) and `PLAYER_MEDIAITEM_ID_BLANK_BOTH=ONE` (1159); current selected source+album/edition remains unverified. These cannot be replaced with a wrapper token or blanket source promotion.
- `METRICA_EXCEPTION_SUMMARY=FEW` (752) and historical `METRICA_EXCEPTION=EXC_OTHER` are categories only; no proven causal crash. `NATIVE_170GPR_* = 0` counters at end are expected for the **pinned #120 host**, not evidence that the old #120 observer failed.

## Next work item

1. Preserve existing BETA74 and BETA48 archives. Do not treat this read-only diagnostic build as an audio-replacement candidate.
2. Build an authorized, source-first solution with exact independent track+album+edition and matching selected playback source provenance. First address the **real Album vs wrapper token** and the **S02/S08 missing selected-source identity**, using deterministic JVM tests that reject wrong/current or blank MediaItem IDs.
3. Only when strict identity/source evidence is proven, decide on a separate audio-enabled test for licensed/user-controlled media; do not simply flip `SOURCE_FIRST_BATCH_READ_ONLY` to false or disable safety checks.
4. Any future owner APK must pass main app native launch, use the same persistent signer and be an in-place full clone update. No standalone module or sidecar. Link to the exact downloadable APK asset.
5. The current diagnostic has only bounded enum counters and no raw track ID/song title; attribution to «Как в 2010-м» is the owner's test context, **not provable from this log**.

The important separation is **backend file ready** vs **publisher-album/source identity not attested** vs **read-only policy prevents all actual switching**.
