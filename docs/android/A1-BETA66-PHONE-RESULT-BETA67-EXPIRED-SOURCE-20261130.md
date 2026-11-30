# CELIKOM A1 — BETA66 NAV86 Honor 50 diagnosis → BETA67 NAV87 expired-prior Source read-only (2026-11-30)

## Input and privacy
Owner Honor 50 diagnostic TXT `CELIKOM-A1-Diagnostics-1796046131533.txt`, 169679 bytes, SHA256 `6a87cd898deb0a12262074d782d9be08912e1926c2d9745ef9046166e6228e82`. **PRIVATE; raw file not committed**, only sanitized finite technical categories. Export identifies BETA66 NAV86 `A1_BETA66_NAV86_2010_SOURCE_QUALIFIED_READONLY_20261130`. Both MAIN/PASSPORT LOG_TRIMMED; main process local `WRITE_FAILURES_0_CONTEXT_MISSING_104_FILTERED_0`. Results are from one handset log, not acoustic confirmation.

## Exact results, not inference
- `TARGET_2010=MULTIPLE_SESSIONS`; TWO successful exact publisher target setter epochs. Track reference `ALL_SAME_REFERENCE`. Source/Album reference comparison at **export** `REFERENCE_UNAVAILABLE` (not `NOT_ALL_SAME_REFERENCE`), because epoch1 Source and Album `WEAK_LOST`; epoch2 Source and Album LIVE.
- At second setter: `PREVIOUS_SAME_TRACK=ONE`, `PREVIOUS_SOURCE_LOST=ONE`, `PREVIOUS_ALBUM_LOST=ONE`, no same/other reference determination at this setter. IMPORTANT: do **not** claim distinct current/previous Source based on this TXT alone. BETA65 had proved distinct references while both lived; BETA66 cannot repeat that live comparison.
- Session1: source-qualified original S03 factory ONE; S04 original child ONE; S06 period prepare ONE; S07 original source open MANY; positive READ MANY; original selected callback EXACT epoch+Track+Album+Source period match ONE. `CURRENT_CREATOR_SOURCE_ALBUM=SAME_REF`. Child callback count ONE; child link Album `UNAVAILABLE` and child input Album `WRAPPER_TOKEN_ONLY`; builder ledger `BUILDER_NOT_ATTESTED`. All original read-only, no alternate byte route. `WARM_AT_PREPARE=MPEG_READY`.
- Session2: exact Track/Album/Source period callback ONE and `MPEG_READY`, but all `SOURCE_EVENT`/child/currentCreator callback fields `NONE` or `MISSING`: **BETA66 `uniqueSourceEpoch` returns null for any past WEAK_LOST Source** and drops observations, even when one live exact Source matches. The missing counters are therefore diagnostic filter limitations, not evidence that native factory/open/read did not happen.
- Both strict S01/S05 `SAME_SELECTION`, S02 `MISSING`, S03/S04/S06/S07 `AMBIGUOUS` due to reused Track, S08 `MISSING`. Per epoch detail `AMBIGUOUS_EPOCH`. Do not promote.
- Unattributed exact scoped child: `SETTER_EXACT_SOURCE_EPOCHS_AT_CAPTURE=ONE`, `SETTER_EXPIRED_SOURCE_EPOCHS_AT_CAPTURE=ONE`, `SETTER_SOURCE_JOIN_AT_CAPTURE=EXACT_SOURCE_WITH_EXPIRED_PRIORS`; target Source epoch ONE; Album live at that exact matching setter ONE but child Album `NOT_ATTESTED`. Constructor wrapper `DIFFERENT_REF`, constructor birth `NO_TRACK_SCOPE_11`, child birth `FLOW_NO_ALBUM_13`, child Track `SAME_SELECTED_REFERENCE`, builder for exact child descriptor `BUILDER_NOT_OBSERVED`.
- Source-first still `NOT_CONNECTED`, `SEEK=NOT_VERIFIED`, `GRANT_ADMITTED=NONE`, `DECISION_ALTERNATE=NONE`, `DATASOURCE_ARMED=NONE`, `CODEC_CONFIG_AAC=FEW`; signed owner MPEG and Range valid ONE each. Native renderer `IDENTITY_STATUS=STRUCTURAL_ONLY`, no S08 attribution. Source-first substitution is **not functioning** and is **not enabled** in BETA67. Native original data I/O `EXO_IO_FAILURE=NONE`.

## BETA67 read-only batch hypotheses / negative controls

BETA67 changes **only independent diagnostic Source resolver and metadata**; all strict stage guards, source-first/seek gates and vendor playback are unchanged. WeakReference cleared by GC cannot identify a currently LIVE Source object, therefore expired prior is an *unavailable historical identity*, **not a live exact duplicate**. We use this distinction only to count the callback tied to an independently live exact Source; we still do not assert previous Source history, current audible renderer, or Album at child birth.

| Test | Boundary / hypothesis | BETA67 witness |
|---|---|---|
| H89 | old Source weak-lost cannot be a live duplicate at callback | Source resolver allows exactly ONE live source match; separate expired-prior counter |
| H90 | two live source epochs have same Source | FAIL CLOSED / no parallel attribution |
| H91 | zero exact source matches | no parallel attribution |
| H92 | reused Track from other epoch | strict S03-S07 stay AMBIGUOUS |
| H93 | original factory has live selected Source despite old GC | SOURCE_EVENT_S03_FACTORY |
| H94 | original child has live selected Source despite old GC | SOURCE_EVENT_S04_CHILD_SOURCE |
| H95 | exact original period prepare + epoch/source | SOURCE_EVENT_S06 and explicit period match |
| H96 | original Exo dataSource successful OPEN | SOURCE_EVENT_S07 and SOURCE_EXO_OPEN_CALLBACKS |
| H97 | positive original Exo READ after source callback | SOURCE_EXO_POSITIVE_READ_CALLBACKS |
| H98 | exact current creator Source and setter Album are the same ref | CURRENT_CREATOR_SOURCE_ALBUM |
| H99 | current creator happened before original child | SOURCE_CREATOR_CHILD_ORDER=CREATOR_BEFORE_CHILD |
| H100 | original child happened before exact current creator | SOURCE_CREATOR_CHILD_ORDER=CHILD_BEFORE_CREATOR |
| H101 | child has no link.album Instance | SOURCE_CHILD_LINK_ALBUM=UNAVAILABLE; no inferred album |
| H102 | child album input is wrapper token only | SOURCE_CHILD_INPUT_ALBUM=WRAPPER_TOKEN_ONLY; not proof of Album |
| H103 | pre-setter factory/child was same live selected source with prior weak GC | PRESETTER_SOURCE_EVENT separately, no S02 promotion |
| H104 | no exact builder-descriptor proof | strict S02 MISSING; sourceChildBuilderLedger separate |
| H105 | no selected renderer matched | strict S08 MISSING |
| H106 | no producer-first substitution, no late switch | SOURCE_FIRST NOT_CONNECTED; GRANT_ADMITTED NONE |
| H107 | no PCM/AudioTrack/alternate seek branch | original route only; SEEK NOT_VERIFIED |
| H108 | missing/duplicate Source negative unit tests | do not borrow source evidence from other epochs |

Only finite counters, no Source identityHashCode/address, no URLs, no file bytes, no arbitrary names; no new player or decoder. Bounded ledger may show MIXED callback ordering if repeated callbacks truly alternate — do not turn it into a current-selection claim.

## Owner delivery criteria
JVM + exact signed-original ARM13 native CI, persistent installed-owner signer matching SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING, private unpublished owner-only draft, exact APK SHA256 and assets verification before calling it ready. No raw TXT GitHub upload. Keep BETA56–66 previous drafts; main/stable/Windows/OTA/production/backend/archives unchanged.

## Verified BETA67 post-CI
See [BETA67 verified owner delivery](A1-BETA67-OWNER-VERIFIED-20261130.md). Source commit `600eb0d182df7a1226a0111088152f0314b77f4d`, full owner CI `46431725219` **SUCCESS**, JVM and original publisher-first native ARM13 success. Persistent installed-owner certificate verified for UPDATE_EXISTING. Draft release ID `463446896`, four assets, APK SHA256 `4a2f99b846387ce82f286fd4a20edc0a4413a987e23fb30cf812ab4a37352e17`. Phone acoustic/source-first/seek still NO-GO pending BETA67 owner TXT.
