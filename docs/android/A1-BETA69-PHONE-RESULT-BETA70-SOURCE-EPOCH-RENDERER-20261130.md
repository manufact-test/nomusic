# CELIKOM Android A1 — BETA69 NAV89 Honor 50 result → BETA70 NAV90 diagnostic handoff (30 Nov 2026)

## Source artifact

- Installed diagnostic marker: `NAV_V69_2010_DESCRIPTOR_FACTORY_OPEN_READONLY`.
- Private owner TXT: `CELIKOM-A1-Diagnostics-1796053929266.txt`, **175,136 bytes**, 2,242 lines, SHA256 `bf1668e97290b0b87bb2fd5a15dff16e93084bc09e671099ddd6b1ef171b4c5f`.
- The raw TXT is private and is **not** committed or uploaded to GitHub.
- The file contains `LOG_TRIMMED=KEEP_LAST_32KB`; the A1 source batch section and its per-session summaries are present and readable.

## Confirmed BETA69 observations

Two successful target setter epochs for «Как в 2010» were captured.

1. Both epochs refer to the **same Track Java object**: `TARGET_TRACK_REF_REUSE=ALL_SAME_REFERENCE`.
2. The setter observations distinguish the second Source and Album from the previous epoch: `SESSION_2_PREVIOUS_SOURCE_OTHER_AT_SETTER=ONE`, `SESSION_2_PREVIOUS_ALBUM_OTHER_AT_SETTER=ONE`.
3. At export, session 1 Track is LIVE but its Source and Album weak references are `WEAK_LOST`; session 2 Track, Source and Album are LIVE. Aggregate Source/Album reuse therefore reports `REFERENCE_UNAVAILABLE`; it does not prove that the two setter Sources were equal.
4. Both sessions: S01 FileInfo and S05 Player Setter = `SAME_SELECTION`; strict S03 Factory, S04 Child, S06 Period Prepare and S07 DataSource Open = `AMBIGUOUS`; S08 Renderer = `MISSING`.
5. Session 1 S02 Descriptor = `SAME_SELECTION`; session 2 S02 = `MISSING`. Do not generalize the first result to the second epoch.

### Source-qualified original chain

For **each** session the parallel Source-qualified counters show:

- S03 Factory = `ONE`
- S04 Child Source = `ONE`
- S06 Period Prepare = `ONE`
- S07 DataSource Open = `MANY`
- original Exo Open callbacks = `MANY`
- original Exo positive-read callbacks = `MANY`
- explicit period/epoch/Source match = `ONE`
- source-qualified child callback = `ONE`

This proves the callbacks were observed for each exact live Source epoch; it does not, by itself, resolve the strict Track-only stage rows.

### Descriptor and callback order

For both sessions:

- selected child Descriptor, factory Descriptor and first successful original-open Descriptor are `SAME_REF`;
- original factory callback count = `ONE`;
- observed callback order = `CHILD_BEFORE_FACTORY` (the existing factory callback is after the nested child callback);
- Descriptor constructor state at child/factory = `CONSTRUCTED`;
- constructor wrapper relation = `DIFFERENT_REF`;
- builder-after-child = `MISSING`.

Builder chronology differs:
- Session 1: child snapshot says `OBSERVED_BEFORE_CHILD`; factory snapshot says `OBSERVED_AT_FACTORY`; exact Descriptor was seen in the builder ledger.
- Session 2: child and factory snapshots say `NOT_YET_SEEN`; builder ledger is `BUILDER_NOT_ATTESTED`.

The factory callback is currently observed on return from the original call. `CHILD_BEFORE_FACTORY` therefore does **not** tell us whether the child was created inside the factory invocation or before it. We need an entry snapshot before `chain.proceed()`, paired with the return snapshot, using the same exact Descriptor reference.

### Album and creator linkage

For both sessions:
- Child linked Album = `UNAVAILABLE`;
- child input Album = `WRAPPER_TOKEN_ONLY`;
- Album at factory callback = `UNAVAILABLE`;
- Album at first original open = `UNAVAILABLE`;
- global Source→Album open/read links = `NONE`.

Creator callback:
- Session 1 Source+Album relation = `MISSING`; its Source and Album are weak-lost at export.
- Session 2 Source+Album relation = `SAME_REF`, but it is a later creator callback after the child (`CHILD_BEFORE_CREATOR`), not an Album link captured at child/factory/open.

Global `TRACK_DESCRIPTOR_ALBUM_LINK=ONE`, `TRACK_FACTORY_ALBUM_LINK=ONE` and `TRACK_SOURCE_ALBUM_LINK=ONE` are aggregate counters. They do not prove the missing per-session Child/Factory/Open Album joins. Keep those gaps explicit.

### Renderer and playback status

- S08 Renderer = `MISSING` in both epochs.
- Renderer identity summary = `STRUCTURAL_ONLY`.
- `CURRENT_READ_NO_EXACT_SETTER=MANY`.
- MediaItem source same-callback-different = `FEW`; MediaItem ID blank on both sides = `FEW`.
- `CELIKOM_REPLACEMENT=NOT_CONNECTED`; `SOURCE_FIRST=NOT_CONNECTED`; `SEEK=NOT_VERIFIED`.
- PCM trial is idle with zero writes. No evidence in this TXT establishes CELIKOM audio substitution or working alternate seek. Do not label the phone test an acoustic success.

## BETA70 NAV90 — proposed comprehensive read-only batch

**This is a plan, not an implemented or tested build.** The current branch contains no BETA70 source commit, no BETA70 CI run and no BETA70 APK. The previous chat attempted to prepare GitHub blobs, but did not create a tree/commit or move the branch ref. Treat the checked-in branch as the only source of truth; do not assume those attempted edits are present.

Before editing, reread `NEXT-CHAT.md`, this report and `A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md`; inspect the exact current implementations and tests in:
- `NativeSourceBatchTrace.java`
- `StageBAudioEvidence.java`
- `ExitCallsiteWitness.java`
- `NativeEarlySourceLifecycleBridge.java`
- `NativeSourceBatchTraceTest.java`

Build one bounded read-only packet around these independent questions:

1. **Track+Source setter-epoch attribution.** Attribute S03/S04/S07 and Source-qualified details only when one successful setter epoch uniquely matches exact Track+Source references. A GC-cleared old weak Source is not a live duplicate. Two live matching Source epochs must fail closed as ambiguous. Preserve the strict distinction between Source-qualified evidence and evidence that actually identifies a setter epoch; never use “latest wins”.
2. **S06 exact epoch.** Keep the explicit epoch + Track + Album + Source check. Do not replace it with Track-only or a global counter.
3. **Creator Album join.** Resolve a creator callback only against an exact Track+Album+Source tuple. Same Track+Source with different Albums must not backfill the sibling epoch. If any competing live same-Source candidate has an unavailable Album, fail closed.
4. **S02 Descriptor.** Test exact constructor birth and exact Track+Album lineage (creator or Flow), then require the identical selected Descriptor reference at factory, child and first successful original open. Builder timing remains separately reported; do not infer a builder event from a global counter. Positive and wrong-Album/wrong-Descriptor negative tests are required.
5. **Factory chronology.** At the already installed original `c.for` boundary, observe invocation entry before `chain.proceed()` and return after it. Report entry→child→return ordering and require the exact same Descriptor reference at entry and return. A return callback alone cannot distinguish “child before factory return” from “child before factory invocation”.
6. **Nested factory Source birth.** Where the existing exact outer-factory/source callback proves the relationship, bind the nested DataSource/factory instance to that exact outer factory and compare it with the first original successful Open instance. Any mismatch/conflict stays diagnostic-only and fail-closed.
7. **S08 Renderer.** Use only the already guarded current PeriodID + SLOT_B renderer-read callback if the source audit confirms its exact call path. Join exact current Track+Album+Source to one successful setter epoch and require the complete original chain (child, factory, explicit period, successful open, positive read and exact Descriptor continuity) before S08 can be marked. Duplicate exact tuples, missing Album or incomplete chain must remain MISSING/AMBIGUOUS. Do not promote from latest setter alone.
8. **Callback-time Album snapshots.** Report setter Album availability at child, factory and first-open callbacks separately; never borrow a later creator Album and rewrite earlier callback history.

### Required JVM negative/positive matrix

- same Track, two different Sources, old Source weak-lost: new Source uniquely resolves to its own epoch;
- same Track, two live identical Source candidates: ambiguous, no latest-wins;
- same Track+Source, different Albums: exact tuple resolves only the matching epoch;
- same Source with a competing weak-lost Album: unresolved;
- wrong Descriptor, wrong Album, or incomplete constructor lineage: S02 remains MISSING;
- exact constructor Track+Album + same Descriptor at factory/child/open: S02 may resolve;
- exact current renderer tuple plus complete original chain: S08 resolves only that epoch;
- wrong Album, duplicate exact tuple or incomplete original chain: S08 remains MISSING;
- factory entry/child/return order and Descriptor identity are independently tested;
- nested factory/DataSource mismatch cannot be promoted;
- source-first admission remains `NOT_CONNECTED`; seek remains `NOT_VERIFIED`.

The BETA70 batch must not change playback, source selection, grant admission, codec, DataSpec, duration, Range, seek, PCM/AudioTrack or player lifecycle. No new parallel player. No private diagnostic TXT in GitHub.

## Repository checkpoint

- Repository: `manufact-test/nomusic`.
- Working branch only: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- First documentation-only handoff commit: `d5896c20067399c5eb9638b6c7e9ecc7716949eb` (parent `5b5717310537a5345030ba9cb7e1581edcfaec84`); later handoff corrections are also documentation-only. Inspect the live branch ref before editing.
- Exact BETA69 Android source commit: `d9593d7f50957eef28f4d14bfaa9ad5e51276e27`.
- BETA69 NAV89 owner APK is verified and remains the last built/tested APK: [owner APK](https://github.com/manufact-test/nomusic/releases/download/untagged-f40287c36b3106180e7f/CELIKOM-A1-2010-BETA69-DESCRIPTOR-FACTORY-OPEN-HONOR50-20261130.apk), 71,659,500 bytes, SHA256 `437fb7d558b2ff35cb67bf196136426fef99e6804868865b69f95e2a4f303cc0`. Owner signer matches installed certificate; UPDATE_EXISTING only; unpublished private owner draft. See `A1-BETA69-OWNER-VERIFIED-20261130.md`.
- Do not touch `main`, `stable`, Windows, OTA, backend, production or archives. Preserve every prior APK/draft. Raw phone TXT remains private.

## BETA70 NAV90 implementation and verification result

BETA70 NAV90 is now implemented in the experimental branch as a READ-ONLY diagnostic package. Exact source commit: `2609d17637dc962eb01b5b049dfdc2d6f284e77d`.

The packet adds GC-aware Track+Source epoch attribution, exact Track+Album+Source Creator joins, constructor Descriptor Track/Album lineage, exact Descriptor continuity across Child / Factory Entry / Factory Return / first successful Open, nested Factory/DataSource birth-to-Open identity, and S08 proof from the existing guarded renderer read. S08 requires the exact Factory Entry → Child → Return order, current Track+Album+Source, PeriodID, SLOT_B, original Source and positive Read. Negative JVM cases cover different Album, lost competing Album, repeated tuples, wrong constructor Album, wrong Descriptor, incomplete Read and wrong chronology. No audio path was changed.

Gates all passed:
- Full owner workflow [#46496351405](https://github.com/manufact-test/nomusic/actions/runs/46496351405): JVM and native Android 13 ARM64/ARMv7 publisher-first 75s SUCCESS.
- Independent NAV17 / renderer JVM [#46496351599](https://github.com/manufact-test/nomusic/actions/runs/46496351599): SUCCESS.
- Supplemental clone-only ARM13 [#46496351698](https://github.com/manufact-test/nomusic/actions/runs/46496351698): SUCCESS (not product acceptance).
- Persistent owner signer matches installed certificate; UPDATE_EXISTING only; private owner-only draft assets and SHA verified.

Verified APK: `CELIKOM-A1-2010-BETA70-NAV90-HONOR50-20261130.apk`, 71,663,596 bytes, SHA256 `009a3b50307ed6855cbf5c642440b4084fd18cff7fd0ede5bcff009d269a2b2b`. Private draft release ID `463857797`, tag `celikom-a1-owner-46496351405-1`, draft-only: [BETA70 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-67d2832579b683a06fce/CELIKOM-A1-2010-BETA70-NAV90-HONOR50-20261130.apk). Full receipt: [A1-BETA70-OWNER-VERIFIED-20261130.md](A1-BETA70-OWNER-VERIFIED-20261130.md).

## Next action

Owner installs the verified BETA70 APK **over BETA69** using UPDATE_EXISTING, without uninstalling CELIKOM or clearing data. Then use the original Yandex Music normally: play «Как в 2010», check forward/back seek, Next and return to the reference track, and export one private diagnostics TXT. Attach the TXT here for analysis; do not upload raw TXT to GitHub.

This APK is diagnostic only. `SOURCE_FIRST=NOT_CONNECTED`, alternate seek `NOT_VERIFIED`, Stage A remains NO_GO, and current Track/Album edition is not yet attested by the native launch test. No second player, PCM/AudioTrack playback, manual switching, mid-track replacement or audio substitution. Preserve all prior APKs/drafts and do not touch main/stable/Windows/OTA/backend/production/archives.
