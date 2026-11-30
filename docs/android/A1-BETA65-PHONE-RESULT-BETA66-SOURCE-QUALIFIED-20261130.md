# CELIKOM A1 — BETA65 NAV85 Honor 50 diagnosis → BETA66 NAV86 source-qualified read-only (2026-11-30)

## Input and privacy
Owner Honor 50 TXT `CELIKOM-A1-Diagnostics-1796043037337.txt`, 177,844 bytes, SHA256 `5cf87070157cb09500eb1635ba52ee24c74a06971d09e7cd9d9e06a5fe88e115`, **private; never upload raw TXT**. Exported BETA65 NAV85; previous BETA64 marker appears in preserved old log rotation only. Local trim and MAIN_PROCESS_LOCAL WRITE_FAILURES_0_CONTEXT_MISSING_104. No acoustic claim.

## Exact BETA65 result
Two successful publisher target setter epochs: `TARGET_2010=MULTIPLE_SESSIONS`; `TRACK_REF_REUSE=ALL_SAME_REFERENCE`, **`SOURCE_REF_REUSE=NOT_ALL_SAME_REFERENCE`**, **`ALBUM_REF_REUSE=NOT_ALL_SAME_REFERENCE`**. Both epochs Track/Source/Album references LIVE at export. At second setter, previous same Track ONE, previous Source OTHER ONE and previous Album OTHER ONE, no expired previous references. This establishes that **the same Track Java object is reused across two setter epochs with DISTINCT Source and Album**.

Both S01 and S05 `SAME_SELECTION`, S02 `MISSING`, S03/S04/S06/S07 `AMBIGUOUS` (current implementation rejects all same-Track epochs), S08 `MISSING`. First epoch PREPARE_COUNT ONE, WARM_AT_PREPARE PENDING; second ONE/MPEG_READY. Epoch details `AMBIGUOUS_EPOCH`. This is a conservative reporting limitation, not proof of absent original child or decoder.

Independent `UNATTRIBUTED_SCOPED_CHILD_1`: original ctor had `NO_TRACK_SCOPE_11` / `OTHER_CREATOR_SCOPE`, ctor Track `NO_BIRTH_TRACK`, child had `FLOW_NO_ALBUM_13` / `EXACT_CREATOR_SCOPE` / `SAME_SELECTED_REFERENCE`. Exactly **ONE successful same-Track setter epoch has the exact child Source ref at callback**, ONE has other Source, ZERO expired, and ONE exact-Source epoch has independently attested target ID; corresponding setter Album ref was LIVE. Child Album identity still `NOT_ATTESTED`. Builder not observed for this exact descriptor. Child count FEW across history, one retained unique snapshot. This is a **Source unique link**, NOT current renderer or Album/edition proof.

Signer-granted MPEG and Range valid (ONE), but `GRANT_ADMITTED=NONE`, `DECISION_ALTERNATE=NONE`, `DATASOURCE_ARMED=NONE`. AAC CODEC_CONFIG FEW, EXO I/O failures NONE. Original player audio active; replacement `SOURCE_FIRST=NOT_CONNECTED`, `SEEK=NOT_VERIFIED`. Renderer structurally observed but `IDENTITY_STATUS=STRUCTURAL_ONLY`, `LIVE_PERIOD_SCOPED_WRAPPER_FLOW_ALBUM_NO_LINK=MANY`, `LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_ALBUM_UNSET=MANY`, `PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_DIFFERENT=FEW`; no current source/album/edition/renderer proof. No alternate acoustic substitution.

## One batch of BETA66 hypotheses
BETA66 preserves S01–S08 fail-closed logic unchanged and adds **parallel read-only Source-qualified diagnostics**, never admission. All measurements use existing original callbacks, bounded counters and same-object Java comparison (==), no new audio hooks, no source modification.

| ID | Boundary | Question | New observation |
| --- | --- | --- | --- |
| H70 | Source classifier | exactly one successful same-Track epoch shares original Source | `uniqueSourceEpoch` returns only if no expired Source and one exact identity |
| H71 | Exo factory | original factory callback has unique setter Source | per-epoch SOURCE_EVENT_S03_FACTORY |
| H72 | Child factory | original child callback has unique Source | SOURCE_EVENT_S04_CHILD_SOURCE |
| H73 | Prepare | same original Source event for period prepare | SOURCE_EVENT_S06_PERIOD_PREPARE |
| H74 | Original Exo open | source qualified S07 and original open callback count | SOURCE_EVENT_S07 + SOURCE_EXO_OPEN_CALLBACKS |
| H75 | Original positive read | positive read callback for unique original setter Source | SOURCE_EXO_POSITIVE_READ_CALLBACKS, not alternate decoder |
| H76 | Presetter builder | earlier same Source callback was before setter | PRESETTER_SOURCE_EVENT_S02, explicitly historical |
| H77 | Presetter Exo factory | earlier same Source callback before setter | PRESETTER_SOURCE_EVENT_S03 |
| H78 | Presetter child | earlier same Source callback before setter | PRESETTER_SOURCE_EVENT_S04 |
| H79 | Original period | exact explicit setter epoch + Track + Album + Source at callback | PERIOD_EXPLICIT_EPOCH_SOURCE_MATCH |
| H80 | Current creator | Source unique and album same ref at callback | CURRENT_CREATOR_SOURCE_ALBUM |
| H81 | Original child | original child Source uniquely selected; callback count | SOURCE_CHILD_CALLBACKS |
| H82 | Child wrapper album | live wrapper Album ref equals exact selected setter Album | SOURCE_CHILD_LINK_ALBUM |
| H83 | Child input album/token | child argument equals selected setter Album vs wrapper token | SOURCE_CHILD_INPUT_ALBUM |
| H84 | Builder ledger | exact descriptor reference seen in bounded builder ledger | SOURCE_CHILD_BUILDER_LEDGER; never promote S02 |
| H85 | Duplicate Source | more than one epoch shares same Source | no per-epoch source promotion, unit negative controls |
| H86 | Missing earlier Source | weak reference missing at time of join | no per-epoch source promotion |
| H87 | Renderer | no Source or Album inference from renderer structural hooks | S08 strict unchanged, no alternate grant |
| H88 | Audio safety | no second player, PCM switch, manual seek or replacement | SOURCE_FIRST NOT_CONNECTED, SEEK NOT_VERIFIED |

## Owner release
Full JVM + native ARM13 + persistent owner signer + UPDATE_EXISTING, private unpublished owner-only draft asset SHA256 must pass before any phone APK is declared ready. Keep BETA56–65, prior draft releases, Windows/main/stable/OTA/backend/archives unchanged. Do not copy raw TXT to GitHub.

## Verified BETA66 (post-CI)
See [BETA66 owner delivery receipt](A1-BETA66-OWNER-VERIFIED-20261130.md): source commit `f402a2e4cf1a9940db8e79b7f89347ce411b8625`; CI `46423152603` **SUCCESS**, JVM and native ARM13 success, persistent installed-owner certificate verified. Private draft ID `463385824`, owner APK SHA256 `1ea8ad490cc53549a2c126195f32b8ee42b4089981713372fb449faa4db0c590`. This is a ready read-only *diagnostic* APK; real phone source-first/seek still NO-GO.
