# A1-414 / Option 1 — source audit NO-GO (18.12.2026)

**Branch:** `experiment/android-a1-408-start-stop-audio-20261217`. **Inspected HEAD:** `90049121010347461c59b8e6632ef38119a635fd`.
**Verdict:** no technically proven safe, publisher-owned current-song reload that both requests a **new actual FileInfo** and preserves current selected song/session/position and uninterrupted sound. **No runtime files edited, no APK built, no phone acoustic test. P0 stays OPEN.**

This is a bounded **source + prior owner-diagnostic review**, not proof that no suitable method exists anywhere in the signed original. The private signed Yandex XAPK/DEX was **not newly disassembled in this pass**, and no unverified reflection call was attempted. Do not equate missing proof with an experimentally observed negative for every possible API.

## Verified paths in current source

1. **Real FileInfo boundary is upstream of the selected playback source.**
   - `ExitCallsiteWitness.java:4635-4909`: the publisher's concrete Retrofit `InvocationHandler.invoke` for `FileInfoApi` records the true request and warms signed grants.
   - `ExitCallsiteWitness.java:5594-5715`: `processFckFileInfoResponse` mutates the *actual* 2xx response DTO only when eligible, with the CELIKOM signed grant and no manual Stop. Normal accepted audio patch remains unchanged.
   - Grant `GRANT_READY`, DTO toggle, an issued Source setter, a MediaSession playback action and a decoder flush are **not** evidence that the publisher's real `FileInfoApi` executed again.

2. **Old same-Source reprepare is not an upstream FileInfo refresh.**
   - `NativeRendererStreamEvidence.java:1346-1413`: `reprepareCurrentOriginalSource(currentTrackId, positionMs)` calls the already captured `androidx.media3.exoplayer.d.e(Sl6 source,long position)` with the **same Source object** after selected-period identity gates. No FileInfo API call exists in this method.
   - This cannot establish a fresh original DTO/URL/selected positive ORIGINAL read. The historical A1-368/A1-385 attempts did not prove that route.

3. **Signed source selector recreates a Source but does not prove new FileInfo.**
   - `ExitCallsiteWitness.java:3761-3854,7639-7808` and `NativePublisherFreshSourceReplay.java:10-18,57-80,101-139`: `cA9.extends(...)` creates a new `LiLb` and calls `LA14.e(Sl6,long)`; it replays the *captured signed selection* for the same TrackWrapper/Player and current position.
   - No direct call to publisher `FileInfoApi` is present in that selection path. Indirect upstream refetch is **unproven**. In owner-rejected 24025572, after a known patched FileInfo, repeated Source reselects caused correlated `AUDIOTRACK_PAUSE` / `CODEC_FLUSH`, without fresh post-click FileInfo/selected positive ORIGINAL or CELIKOM reads. See `A1-410-24025572-OWNER-DIAGNOSTIC-FAIL-20261217.md`.

4. **Verified `stop()` is a playback stop, not the research note's `stop(false)`.**
   - `ExitCallsiteWitness.java:3897-3910` finds only the real loaded `androidx.media3.exoplayer.d.getMethod("stop")` (void, zero args), and `NativeRendererStreamEvidence.java:923-990` invokes that on the exact player. No verified preserving `stop(false)` ABI, publisher current-track reload API, or chain from `prepare()` back to FileInfo was established.
   - `NativePublisherTransport.java:72-176` has `playFromMediaId` / `prepareFromMediaId` followed by a separate `seekTo(originalPositionMs)`; `ExitCallsiteWitness.java:12152-12291` uses that behind **exact Player.stop** in the old Restore command. This is a destructive stop/restart/seek, not the requested continuous Stop/Start. No basis to silently repurpose it for these two buttons.

5. **Current button guards already prevent gratuitous reselect.**
   - `ExitCallsiteWitness.java:12057-12116` Stop and `:12554-12699` Start only reselect when the retained current DTO was actually toggled; `NO_RETAINED_PATCHED_DTO` after persisted Stop is covered by A1-413's ARMED-next-real-FileInfo correction. Preserve these guards and the ordinary initial patch.
   - A retained DTO with changed fields also cannot safely be treated as a fresh source; `CelikoFileInfoResponsePatcher.java:68-219` stores only bounded in-memory snapshots and checks all fields.

## Decision and next minimal approach

- **Option 1: NO-GO for implementation/APK now.** Do not insert `stop(false)+prepare`, call the old `restore()` transport, force a same-Source setter or replay the signed selector again as a workaround. Each either lacks a new FileInfo edge or has known stop/seek/flush costs. Preserve successful normal audio, UI, account, Wave and other independent work.
- **Next candidate, only as a read-only investigation:** Option 2 — inspect the exact pinned signed-Yandex current-MediaItem setter/reselection and its upstream `FileInfoApi` request flow. Require a proven same selected TrackID, MediaSession, active SLOT_B/Period/source, exact owner intent epoch, fresh 2xx FileInfo and selected positive ORIGINAL/ALT reads, with continuously advancing position and no forced codec flush. Only after a verified source-level edge should one isolated, button-scoped change and corresponding negative tests be considered. A MediaItem clone **by itself** is not proof of refetch or gapless playback. If it only reuses cached URL or resets the decoder, reject it too.
- **Test/build state:** no source diff, so JVM, JS, renderer, Android compile and signed owner workflow were **not run on a new code candidate**. No `versionCode` increment, APK, artifact, checksum, signer verification or HONOR 50 listening result exists for A1-414. Do not claim a green CI or P0 PASS.

## Explicit non-actions

No changes to Exo Source/Decoder/PCM/DataSource factories, normal `FileInfo` patch, player queue/Wave, status, Upload/Suggest, account/Passport, backend, site, Chrome, UI, signed inputs, or unpublished binary releases. Private raw diagnostics are not committed.
