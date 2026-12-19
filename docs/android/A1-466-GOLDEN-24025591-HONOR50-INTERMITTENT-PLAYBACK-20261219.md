# A1-466 — GOLDEN restoration v24025591: HONOR 50 unstable playback / baseline not accepted

**Date:** 2026-12-19. **Priority:** P0 audio stability FIRST; own-process Start/Stop trampoline ON HOLD.
**Status:** owner FAIL of v24025591 as a *stable baseline*; failure mechanism not yet proven. NO new experimental APK authorized by this handoff.

## Direct owner report (do not reframe as merely missing CELIKOM substitution)

On HONOR 50 with v24025591, the first song did not play. Owner pressed **Stop**,
skipped several songs, pressed **Start** again. Some songs still did not play at all,
while later songs played normally; a song described by owner as **«2010»**
did not start even though behavior had differed earlier. It is not yet established
which of these attempts had Yandex original audio vs CELIKOM audio, nor whether
a failing attempt was a stalled transport, silence, or a native crash. Request
an exact audibly observed reproduction ONLY after first analyzing logs; do
not invent one. **Do not declare GOLDEN restored or stable.**

This supersedes the earlier *BUILD PASS / OWNER AUDIO UNTESTED* state in
[A1-465 restore report](A1-465-GOLDEN-RESTORE-V24025591-OWNER-TEST-20261219.md):
the source tree is truly GOLDEN, but the **real phone test FAILS**.

## Exact diagnostic preserved persistently

- File: `CELIKOM-A1-Diagnostics-1797683671748.txt`
- **Personal Library (persisted):**
  `/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797683671748.txt`
  (library file ID `libfile_b1e7a742248081918bc73d02cb2ff353`,
  backing file ID `file_00000000fc6081f4b6fb7148091de614`).
- Uploaded conversation attachment also available; do not rely on a sandbox path
  surviving into another conversation.
- SHA256 `02849c9cb3a33f5fed07f5fe82091b352e60b823af3c381ed51e5ff056130e22`;
  3842 records, about 463 KB. Read the full Library file in the next chat.
  This GitHub note deliberately does **not** copy raw diagnostic account logs.
- Previous v24025590 diagnostic `CELIKOM-A1-Diagnostics-1797682463132.txt`
  in earlier conversation; [A1-465 v90 FAIL summary](https://github.com/manufact-test/nomusic/blob/experiment/android-a1-trampoline-feasibility-20261219/docs/android/A1-465-HONOR50-24025590-OWNER-FAIL-NO-SUBSTITUTION-20261219.md).

## Preliminary read (observations only; not a root cause)

- Lines 245-246, 313: owner session auto-start `START_REQUESTED` →
  `ENABLED`. There is a UI/audio start-state mismatch risk, but not proven.
- Lines 638-640, 705-707, 1247-1249, 1357-1359: **four** individually
  visible successful `FILEINFO_GRANT READY`, `DTO_PATCH APPLIED` and
  `AUDIO_FCK_REPLACEMENT PATCHED`. Aggregate line 1590 reports
  **`DTO_PATCH_5`**; do not flatten the counters to 4, as trace was truncated.
  Therefore v24025591 did **sometimes** patch FileInfo, unlike the v90 report,
  but patch ≠ proof of audible working playback for a particular song.
- Lines 725-780: another correlation `879C8893C2824B8B` produced
  repeated `RESOLVE NOT_FOUND`, `GRANT_CACHE RESPONSE_MISS`,
  `FILEINFO_GRANT UNAVAILABLE`, original DTO fallback.
  Another similar `NOT_FOUND` correlation `DF8A1B70862A4F37`
  is visible around 1055-1091. Distinguish legitimate song not indexed in
  CELIKOM (should still play **original Yandex**, not go silent) from broken
  source selection / network / player transport.
- Lines 713, 716: `CIPHER_MARKER_INIT AMBIGUOUS_PATCHED_TRACKS`;
  lines 401, 515, 582: `NO_RECENT_DTO_PATCH` on other sound starts.
  Later lines 1250-1263 show a `UNIQUE_RECENT_PATCH` with
  `MPEG_UNIQUE_RECENT_CIPHER`, `CODEC_START BOUND`, `AUDIOTRACK_PLAY
  UNIQUE_RECENT_CODEC`; **some audio pipeline linkage works**.
  This is correlation evidence, not an acoustic listening test.
- Lines 1538-1543: `GRANT_ADMITTED NONE`, `DECISION_ALTERNATE NONE`,
  `DATASOURCE_ARMED NONE`, `AUDIO_OPEN NONE`, `AUDIO_READ NONE` in
  that *specific* legacy alternate route. Line 1945:
  `AUDIO_STAGE_B_STATUS CELIKOM_REPLACEMENT NOT_CONNECTED` for that
  specific Stage B route. **Do not mistake these legacy/alternate counters
  for evidence that zero FileInfo DTO patches occurred**: actual DTO_PATCH_5
  as above.
- Lines 1417-1429: Android ApplicationExitInfo includes one recent
  `MAIN / NATIVE_CRASH`, and `USER_REQUESTED` exits for MAIN, OTHER_CLONE
  and PASSPORT. The cause/time alignment of the native crash to the owner
  reported silence is **unproven**. It warrants a focused inspection of native
  crash path and any genuine tombstone/stack available; do not attribute
  causality from exit history alone.
- Lines 1430, 392: bounded diagnostic dropped **674 events /
  126116 bytes**. Full timeline of Stop/Start and the first silent song
  is **not preserved** in this file. `CUSTOMER_PUBLISHER_TRANSPORT` is absent
  from visible prefix/tail; this does not prove buttons were not pressed.
- Line 2364 `A1_SOURCE_BATCH;origin=TARGET_2010;error=MULTIPLE_SESSIONS`
  is a *diagnostic source-batch target ID*, **not proof** that this corresponds
  to the user's song called «2010». Do not conflate.
- Strong signs the authorization/network path works at least sometimes
  (`RESOLVE APPROVED`, `SIGNED_GRANT VALIDATED`, audio range validated,
  patch applied); not enough to prove the native playback output is stable.

## Immutable source / build references

- Protected owner-approved GOLDEN source commit:
  `09d8a1e3c445b060bcab94e392a094c506823627`,
  original v24025588.
- Protected branches `integration/android-a1-main-app-fixes-20261219`
  and `recovery/android-a1-v24025588-golden-source-20261219`
  remain **IDENTICAL to GOLDEN**. Do not edit them or move their refs.
- The A1-465 restoration branch
  `experiment/android-a1-465-golden-restore-update-20261219`
  added **only a build workflow and documentation**, no changes to
  `android/native-yandex-hooklab`. Signed APK v24025591 was built in
  [GitHub Actions run 50486440459](https://github.com/manufact-test/nomusic/actions/runs/50486440459),
  artifact `celikom-a1-465-24025591-golden-restore-private` / ID
  `17308933996`. Same signing certificate; higher versionCode than failed v90.
  Source-identity gate `A1_465_GOLDEN_ANDROID_SOURCE_BIT_IDENTICAL` PASS.
  **Build pass did not establish runtime/audio correctness.**
- Experimental restart branch
  `experiment/android-a1-trampoline-feasibility-20261219`:
  A1-464 signed v24025590 produced no substitution at initial ON, and
  no verified owner-safe Start/Stop; it is **REJECTED/ON HOLD**. Do not
  import its shadow/audio or process helper changes during baseline recovery.

## Work for the next assistant — first analyze, then report succinct plan

1. **Retrieve and preserve exact raw diagnostic** from the Library path above;
   compare its SHA256 with this note; read full 3842 lines, including export
   counters. Use the existing v90 report and archived GOLDEN docs / earlier
   owner-audible history. Locate the **last owner-verified reliably playable
   candidate** before deciding any code change; distinguish "source exact
   GOLDEN" from "reproduces acoustic behavior".
2. Reconstruct **separate** timelines for (a) no audible playback,
   (b) Yandex original audible without CELIKOM,
   (c) CELIKOM substituted audible, (d) `NOT_FOUND` fail-safe original,
   (e) actual process crash. Consider source/item chronology, owner epoch,
   FileInfo DTO patch timing, warm grant, first decoder/audio read and
   queue/seek after Stop/Start; explicitly state where bounded logs lack proof.
3. Identify **smallest reproducible regression and high-confidence fix gate**.
   Avoid random edits to FileInfo/ExoPlayer/decoder and repeating previously
   failed broad reverse-engineering. Ensure a missing CELIKOM version always
   retains playable Yandex original. If prior accepted audio can be recovered
   safely, show exact evidence/commit before proposing a narrowly scoped test.
4. Present the user a **short diagnosis and practical next steps BEFORE
   altering product or issuing APK**; user explicitly requested to see what
   we'll do. Do not claim root cause solved without runtime validation.
5. Fix/test **GOLDEN audible playback first** on an isolated branch.
   Private same-cert signed test APK with versionCode **>24025591** only
   *after* code/test gates and user approval/next instructions. NO uninstall,
   NO clear data, NO public release. Owner must confirm initially silent
   song, stable next-track handling, and original fallback before promotion.
6. Only **after baseline owner PASS** return to #3 own-process Start/Stop
   trampoline; keep experiment isolated; never mix the two changesets.

## Explicit non-goals

No claim that `DTO_PATCH` proves sound; no assumption that `NATIVE_CRASH`
caused a specific silent track; no proposal to remove account/app data; no
publishing or merging an unapproved experiment. Stop/Start currently P0 OPEN.
