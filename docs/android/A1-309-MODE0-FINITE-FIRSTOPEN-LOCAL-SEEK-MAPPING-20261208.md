# A1-309 — Mode-0 finite first-open and local seek mapping parity

Date: 2026-12-08

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Result

Compared the live #120 Child → class-backed Factory → DataSource → local-file chain with the retained ChromaSync 3.0.1 mode-0 / Factory / DataSource / local-file crosswalk.

A concrete source-path gap existed: `Native120WholeFileRangeMap` admitted only a byte-zero, unbounded first request and rejected every later nonzero range. The signed #120 first-open DataSpec can carry a positive finite publisher length. Treating that publisher length as a byte limit for a different local MP3 would either reject the alternate or truncate it; rejecting all post-read seeks also diverged from the competitor's local-file reader.

## Implemented

- Before any positive local bytes reach the original host, accept only URI-position-offset zero and byte position zero. A positive publisher length is not reused as a local MP3 limit; the complete signed local file is exposed and the DataSource reports its actual length.
- Mark local byte coordinates only after a positive read survives the actual fB0 transfer callbacks and is about to be returned to the original host.
- After that point, map subsequent DataSpec position/length as local MP3 coordinates, bounded by the signed file size.
- Keep nonzero URI-position-offset rejected. A nonzero seek before the first positive local read is still rejected. Invalid post-commit ranges fail closed; they never fall back to original bytes.
- No Track/Album/edition/Source/Generation identity gate, publisher receipt requirement, grant validation, or owner file-store rule was weakened.

## Changed code and tests

- `Native120SourceFirstAdapter.LocalRangeMap`: per-DataSource local-coordinate mapping overload.
- `Native120WholeFileRangeMap`: finite publisher first-open support and bounded local seek ranges.
- `CelikomOriginalFB0Factory120`: per-source range state, promoted only by the positive-read callback.
- `CelikomLocalFB0DataSource120` and `NativeProxyDataSourceFactory.DataSpecRangeReader`: callback after positive bytes survive fB0 notifications.
- `Native120WholeFileRangeMapTest`: finite first-open, local seek, EOF and overrun controls.
- `CelikomOriginalFB0Factory120Test`: end-to-end finite first-open/seek test and pre-read seek rejection.
- `test_a1_live_mode0_deferred_hook.py`: static live-path regression.

## Verification

Code commit: `dae06e602f2ffd7cf6be6314dfd26d18f076506e`

All focused JVM/native compile workflows passed on that code:
- `48130905881` — signed-shape #120 class-backed source JVM and packaged module compile.
- `48130905443` — exact Yandex #120 source-first ABI JVM.
- `48130905315` — source-first Proxy original-fallback JVM.
- `48130905333` — ChromaSync two-level Proxy source JVM contract.
- `48130905647` — #170 read-only module compile.
- `48130905763` — current-source observer module compile.

The ARM13 workflow was started as a no-export smoke gate:
- `48131574511`
- `48132026693`

At handoff time both ARM13 runs were still in progress. The commit messages do not request owner APK export; no owner-phone APK was produced or published by this change.

## Remaining blocker

The current source path is wired and its finite-first-open/local-seek semantics are covered, but audio substitution is still not ready for an owner test. The live selected-source provider still needs a production publisher receipt containing the original Track ID, semantic Album ID, edition ID and original duration, all bound to the same exact Track/Album/Source/Generation.

ChromaSync's local queue/file mechanism does not supply that Yandex publisher receipt. Do not fabricate these fields, weaken the receipt gate, generate BETA109/another owner APK, or start a broad DEX/MediaPlayer/MediaExtractor metadata audit. Continue only when a concrete publisher-side producer for that exact receipt is available.
