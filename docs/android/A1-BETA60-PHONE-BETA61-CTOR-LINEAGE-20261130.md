# CELIKOM A1 — BETA60 phone evidence → BETA61 read-only hypotheses (30.11.2026)

## Result already observed on BETA60, not a playback fix

- The owner's actual BETA60 Honor 50 run reported several seconds of delayed startup for some first songs, followed by normal playback. This has **not** been attributed to CELIKOM or the vendor; one process-wide `EXO_IO_FAILURE=ONE` is insufficient to prove that cause.
- Candidate target: **one** publisher-ID session in the export. Stages **S01–S07 SAME_SELECTION**, **S08 MISSING**. Important: these structural labels are only as strong as their current probes, not a full selected decoder/auth/edition proof.
- `BUILDER_CHILD=BUILDER_CHILD_SAME_REF`, `DESCRIPTOR_BIRTH=CTOR_AND_BUILDER`, `CTOR_WRAPPER=DIFFERENT_REF` and `CTOR_BUILDER_ORDER=CTOR_OBSERVED_FIRST`. There is an actual same descriptor reference from builder to original child/factory; the constructor's original TrackWrapper reference is *different* from the selected child's wrapper. This does **not** imply either track is different or the same.
- `CHILD_MEDIAITEM=DERIVED_CHILD_ITEM`, `ALBUM_SCOPE=WRAPPER_TOKEN_ONLY`, `ID_PROVENANCE=ORIGINAL_CREATOR_KEY`. Actual publisher issuer/Album/edition+epoch remains unproven for selected source, even though a target issuer ID was seen asynchronously.
- `WARM_AT_PREPARE=PENDING` and ordered owner resolve approval after one prepare: network grant can be late. Strict original fallback is correct; do not make a late source swap. One owned Android13 real Media3 player test succeeded with AAC original, MP3 alternate only if ready before prepare, native seek and Next/Previous, and rejection of a late offer [CI #46390502799](https://github.com/manufact-test/nomusic/actions/runs/46390502799).
- `ORIGINAL_OPEN_COUNT=REPEATED`, first recorded position NONZERO, reopen movement MIXED on SAME_INSTANCE. This does not show time of the *earliest* file open (the observer can see a later successful event) and does not prove native seek correctness.
- `SOURCE_FIRST=NOT_CONNECTED`, `SEEK=NOT_VERIFIED`, no alternate audio read or PCM playback. No product player change is claimed.

## Bundled next read-only batch, **BETA61 NAV81**

Exact BETA61 source `57e199ba4d23f2b601f14da113abdd70181fe035`. JVM [#46391103185](https://github.com/manufact-test/nomusic/actions/runs/46391103185) SUCCESS; owner ARM13+APK [#46391103200](https://github.com/manufact-test/nomusic/actions/runs/46391103200) must complete and verify private draft before any install claim.

| H | Question | Test | Status before BETA61 phone |
|---|---|---|---|
| H33 | Exact constructed descriptor really reaches the original child? | `DESCRIPTOR_BIRTH=CTOR_AND_BUILDER` plus exact selected child | PASS_STRUCTURAL BETA60 |
| H34 | Are constructor and selected child wrappers the identical object? | `CTOR_WRAPPER` | DIFFERENT_REF BETA60, not necessarily different Track |
| H35 | Does constructor wrapper map to selected original Track at creator/birth? | `CTOR_CREATOR_TRACK` exact Java reference | UNKNOWN |
| H36 | Does constructor wrapper map to same original Album on that creator branch? | `CTOR_CREATOR_ALBUM` exact link reference, no edition | UNKNOWN |
| H37 | Is constructor wrapper provably in later strict Flow as selected Track? | `CTOR_FLOW_TRACK` + `CTOR_FLOW_REASON` | UNKNOWN |
| H38 | Is its Flow Album link identical to selected original link? | `CTOR_FLOW_ALBUM` | UNKNOWN |
| H39 | How much time from exact observed prepare to first **successful original source open**? | `PREPARE_COUNT` / `PREPARE_TO_FIRST_OPEN` finite monotonic buckets | UNKNOWN, **not audible-start timing** |
| H40 | Is alternate ready at that exact prepare? | `WARM_AT_PREPARE` | PENDING on BETA60, variable across runs |
| H41 | Is strict live selected renderer S08 proven? | original unrelaxed S08 | MISSING BETA60 |
| H42 | Is authorized full alternate codec/duration/Range+seek source connected? | `SOURCE_FIRST`, `SEEK`, exact grant and selected album/edition | NOT_CONNECTED / NOT_VERIFIED |

BETA61 changes only finite privacy-safe read-only evidence on existing selected source. The constructor may belong to a prefetched/sibling/earlier source; matching by title, media ID, or track number is prohibited. Historical creator or Flow coincidence never promotes S08 or an audio grant. No separate product player or PCM/byte splicing. The source contract's pure ESM validation and own Android13 lab successes are **not vendor playback successes**.

## Owner phone test once verified draft exists

Install owner APK *over* the existing CELIKOM install, without clearing data. Play «Как в 2010», seek forward/back, optionally Next/return. Export one TXT. Original Yandex audio is expected. Check new H35–H39 against exact candidate-session rows and keep any delayed-start report separate from the observed coarse prepare→open bucket. Preserve all earlier owner-only draft APKs, main/stable/Windows/OTA/backend, and never commit raw private TXT.
