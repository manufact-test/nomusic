# A1-294 — HONOR 50 BETA108 FAIL: proven Child call, unconnected source-first path

> **Execution-policy update 2026-12-07:** use the competitor-led defect loop in [A1-299](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md). The live null-selected Child/Factory hookup is a systemic defect: before another custom identity-only fix or APK, compare this exact mode-0 return/Factory responsibility with ChromaSync's mode-0 handler and queue/file bridge. No broad sweep and no new APK while the live route still returns original.


Date: 2026-12-07. Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Owner-supplied **PRIVATE** TXT: `CELIKOM-A1-Diagnostics-1796665907099.txt`, analyzed locally only; never commit the diagnostic.

## Owner result

The user confirmed **NO audible replacement again**. Real device build marker:
`NAV_V108_Y2025_CHILD_CALL_PROOF_ACROSS_RETURN_READONLY` and
`A1_BETA108_2010_CHILD_CALL_PROOF_ACROSS_RETURN_READONLY_NATIVE_EXO_TRIAL_20261207`.

Runtime evidence:
- B108 pre-return proof: `B108_CHILD_CALL_PROOF_PINNED=ONE`, `ACCEPTED=FEW`, `REJECTED=NONE`. The NEW local proof is not universally absent: it succeeds for some callback(s). Original child birth outcomes include `MODE0_BIRTH_PENDING_REAL_ALBUM_FLOW_READ_ONLY`, `MODE0_BIRTH_EXACT_ORIGINAL_SOURCE_ONLY`, AND `MODE0_BIRTH_MEDIAITEM_NOT_PINNED` with `CHILD_MEDIAITEM_IDENTITY_MISSING` on a later callback. Do not equate distinct callback outcomes or infer cross-generation identity.
- One permitted alternate open, **29,379 positive ALT reads**, one close, no reported ALT open/read failure. These were *producer* DataSource bytes, not proof of audible output.
- `SESSION_1_S01..S07=SAME_SELECTION` but `SESSION_1_S08_RENDERER=MISSING`; session 2 lacks S02/S03/S04/S07 and S08. `SOURCE_FIRST=NOT_CONNECTED`. `LIVE_PERIOD_EXACT=NONE`, `LIVE_PERIOD_OTHER_SOURCE_OTHER=FEW`, `LIVE_RENDERER_ALT_SOURCE_NO_ROUTE_CURRENT_PERIOD=FEW`.
- `B99_ALT_READ_NO_CURRENT_SLOT=MANY`, `B100_NO_SLOT_NO_ATTACH_HISTORY=MANY`, `B100_NO_SLOT_OWNER_ALT_DATASOURCE_SAME=MANY`, `B101_ALT_OWNER_STREAMS_EMPTY=MANY`. A later current-slot stream attachment belongs to NEXT_SOURCE, not the former ALT producer. There is NO evidence that the one approved ALT DataSource is the active SampleStream.
- `CODEC_CONFIG_AAC=FEW`, `CODEC_CONFIG_MPEG=NONE`. A real platform audio renderer plays publisher AAC; no CELIKOM MP3 acoustic proof.
- On actual original first-open, exact Source/Child/Factory/Descriptor continuity and immutable setter epoch are all present, while the publisher/current UID relation is `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT` (the read-only B97 pair relation is not selection). The open still returns `ORIGINAL_OPEN_RETURNED`.
- The owner session and private download work; repeated APKs that only alter media-item provenance are insufficient.

## Exact source-level blocker

In `ExitCallsiteWitness.java` at the live original mode-0 Child return, the existing reflective `CelikomMode0SourceFirstChild120.chooseAtOriginalChild` is invoked as:
`choose.invoke(null,loader,originalChild,derivedChildOf6,null,null,null,null)`.
All four selection/dependency arguments are NULL. In `authorized-integration/src/CelikomMode0SourceFirstChild120.java`, this method explicitly returns the original child when selected/live is null. The diagnostic `COORDINATOR_INVOKED_ORIGINAL_FALLBACK` and `SOURCE_FIRST=NOT_CONNECTED` are therefore **expected** for this staged handoff; prior BETA107/108 changes could not make it an actual Factory swap.

The separate `Native120SourceFirstAdapter` is not a production substitute: its generic Proxy rejects the real #120 class-backed fB0 listener ABI; production must use the existing `CelikomOriginalFB0Factory120` / `CelikomLocalFB0DataSource120` class-backed path with verified current source/Track+real Album/edition+queue and signed asset. The `chooseDeferredIdentityAtOriginalChild` API permits an early exact original source-bound Factory but still requires an **independent, exact, first-open `SourceBoundSelected` provider** and `LiveSelection` plus immutable original generation, returned Child/Factory ownership, signed approved file, full-file UC2 range and original fallback on any gap.

## Required next implementation, NOT a new speculative APK

1. Preserve #120/HOST0, original Yandex Player, owner persistent signer, `UPDATE_EXISTING`, fail-closed Next/seek/replay, and all independent source/queue/edition/security gates. Do **not** disable `SOURCE_FIRST_BATCH_READ_ONLY` globally or resurrect PCM/AudioTrack second playback.
2. Locate an actual original current source/Track+Album/edition+queue producer in the same selection and generation. If edition/queue cannot be proven, record precise missing independent issuer source and do NOT invent IDs or promote B97 UID equivalence to selection.
3. Wire a *real*, signed shape-safe `CelikomMode0SourceFirstChild120.chooseDeferredIdentityAtOriginalChild` or `chooseAtOriginalChild` with non-null independently verified provider(s); verify returned Ir8 has the replacement class-backed CC2$a Factory, actual DataSource first-open pins the CELIKOM signed MP3, and the same active original SampleStream/renderer consumes its bytes. No substitution on prefetch or another song.
4. Only after a meaningful source-first factory route is implemented and fail-closed tested, run JVM + #170 compile (if relevant) + native ARM13 + existing signer, export another private unpublished DRAFT, and request one HONOR 50 acoustic test. **No more BETA109 if it merely adds counters or repairs weak Child identity without wiring the audio source.**
5. Never claim product ready based on ALT read, signed grant, Android CI, codec registration or synthetic tests alone. Owner acoustic result remains the final acceptance.

Current branch/HEAD must be confirmed at next implementation step. **No BETA109 source code or APK is claimed in this checkpoint.**
