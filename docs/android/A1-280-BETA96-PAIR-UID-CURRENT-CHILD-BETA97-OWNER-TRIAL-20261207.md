# A1-280 — BETA96 exact current Child identity; BETA97 guarded parent Pair UID remediation
Date: 2026-12-07

## Owner BETA96 live HONOR 50 diagnostics
Uploaded `CELIKOM-A1-Diagnostics-1796633040048.txt`: 2082 lines, 170551 bytes. BETA96 build `A1_BETA96_2010_OWNER_UID_CHILD_FIRST_OPEN_READONLY_NATIVE_EXO_TRIAL_20261207` active. Export quality WRITE_FAILURES_0_CONTEXT_BUFFERED_111_CONTEXT_MISSING_0_CONTEXT_PENDING_0_FILTERED_0.

Target SESSION_1 S01–S08 SAME_SELECTION, source exact Java refs across original Child/Factory/nested Factory/DataSource, setter generation SAME, current frame LATEST, count ONE conflict NO. First open spec WHOLE_START, UC2 URI_OFFSET_0_POSITION_0_LENGTH_524288. Original publisher open ORIGINAL_OPEN_RETURNED. Signed MPEG READY, grant admitted, DECISION_ALTERNATE=ONE, DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE, SOURCE_FIRST=NOT_CONNECTED.
**New breakthrough**: `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION=UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_SAME_CHILD_REF`. Real original source-bound factory UID is ABSENT from current parent Timeline, current publisher PlaybackInfo UID PRESENT, two original PeriodID ints SAME, and current publisher Timeline MediaItem is exactly the original source-bound Child Java object (`==`), not just title/string. Old period test remains `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`; audio blocked by `CURRENT_SOURCE_NOT_ATTESTED`. This is evidence of a source wrapper UID namespace mismatch, but NOT yet proof of the required parent/child UID mapping or a safe active period.

## BETA97 narrow, fail-closed mapping correction
A platform Exo concatenated Timeline can encode a current parent PeriodUID as `android.util.Pair` whose `second` is the factory-local child UID. BETA97 adds one new **exact positive alternate structural proof**, only if:
1. One original player/engine/current PlaybackInfo parent UID is present in current Timeline; factory local UID absent.
2. Runtime current UID is EXACT `android.util.Pair` (not any app-defined Pair), and its `second` chain (at most depth 4, no cycles, nonnull distinct parent components) contains **the exact original factory UID by Java reference**; no equals/hashCode/string comparisons.
3. The original source-bound PeriodID and current PlaybackInfo PeriodID have identical two integer fields; source/track/Album/edition-signing/owner grant and setter generation stable across foreign calls.
4. Existing BETA96 real publisher current Window MediaItem maps to exact original source-bound derived Child and nested factory/DataSource `SAME_REF`. `classifyMode0CurrentUidChildAtFirstOpen` rechecked, including epoch stability.
5. The existing first-open gate still requires the source-bound original preprepare period, original nested factory, exact Child/Factory source, unchanged epoch, unmodified `UC2` at URI offset=0, position=0, and currently approved owner grant. No new PCM, no fallback after commit, no mixing original and ALT, no second player, other tracks untouched.
6. The no-DataSource original period.prepare path NEVER accepts the Pair alternative. A platform Pair without exact nested child UID, another current MediaItem, other PeriodID ints, or changed source still fails original gate.

Added `SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR` for exactly the selected first-open source frame; new JVM test covers genuine nested Pair, wrong child, Next/current MediaItem change, index mismatch, wrong source, lack of DataSource. JVM test-only `android.util.Pair` stub is never packaged in APK.

This is a **conditional source fix**, not yet claimed to deliver sound. If signed vendor UID is not a platform Pair.second descendant, it will remain read-only by design. No standalone BETA97 APK export approved (BETA96 private owner export approval CONSUMED). CI must PASS, and later explicit owner permission required to export BETA97 private DRAFT for HONOR 50. Never publish. Preserve A1-204, #120/HOST0, persistent owner signer UPDATE_EXISTING, `SOURCE_FIRST_BATCH_READ_ONLY=true`.

Related A1-279, A1-278, docs/android/NEXT-CHAT.md.
