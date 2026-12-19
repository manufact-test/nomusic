# CELIKOM Android — A1-479 / CMDZ execution verdict: source-boundary HARD NO-GO

**Date:** 2026-12-19. **Status:** technical pre-APK NO-GO; no combined behavior patch, no build, no APK, no owner test. This is the execution checkpoint for the CMDZ request, following the [A1-479 dual-mode design](A1-479-HONOR50-24025603-A1-478-NO-GO-AND-DUAL-STOP-START-DESIGN-20261219.md), not a claim that the original source-selection problem is solved or that a specific cache caused it.

## Inputs actually reviewed

- GitHub code baseline: `experiment/android-a1-478-stop-dto-revoke-v24025603-20261219`. Documentation baseline: `research/android-a1-479-dual-mode-source-boundary-20261219`.
- Predecessors: A1-468, A1-473, A1-475, A1-476, A1-477, A1-478, A1-438 strategy/441 signed-audit results, and A1-405 original FileInfo/prefetch provenance.
- Exact Android runtime source reviewed: `ExitCallsiteWitness`, `NativeOwnerControlPlane`, `NativeEarlySourceLifecycleBridge`, `NativeRendererStreamEvidence`, `StageBAudioEvidence`, `NativeSourceBatchTrace`, `NativeExoAlternateByteRoute`, `ModeTransitionSourceReadWitness`, `CelikoFileInfoResponsePatcher`, `CelikomOwnedRestartRequest`.
- Most recent private owner export `CELIKOM-A1-Diagnostics-1797705083198.txt` located in private Library and selectively inspected through file search/find. Raw bytes could not be materialized in this execution environment. **No raw log, player/track ID, URI, token, or media payload was copied to GitHub.** The conclusions below are bounded to the retained events; the log has dropped tail events.

## Source-level findings: a mode flag is not an audible-source transaction

1. **Control-plane state does change, but does not choose an exact renderer source.** `NativeOwnerControlPlane.stop()` increments the owner epoch, clears warm/FileInfo grants, disables the authenticated bridge, and cancels owner alternate bytes. `start()` authorizes asynchronously and only then enables the bridge. Neither method seals the selected publisher source and its own byte/cache identity as one mode transaction. Existing Start full helper restart remains phone-proven; after process launch it still initially loads `enabled=NO` until owner auto-start completes. A full restart rules out *only* survival of old in-memory sources across that restart, not newly prepared original sources or disk cache.
2. **FileInfo patch is request-bound, not current-decoder-bound.** In `ExitCallsiteWitness.processFckFileInfoResponse()`, `playbackRecent` and signed grant/epoch validate the original FileInfo request, while the strict selected-source `joined` result is explicitly diagnostic/UI-only and does **not** gate `CelikoFileInfoResponsePatcher.patch()`. A positive `FILEINFO_GRANT` or `DTO_PATCH=APPLIED` therefore cannot be promoted to a selected-song audio verdict. A1-478 `ModeTransitionResponseRestore` only restores weakly retained, previously mutated response DTOs and was acoustically rejected by the owner.
3. **The exact blocking join persists at real byte reads.** The existing `RetryingBalancingDataSource.if(UC2)` hook classifies `open()` and first `read() > 0` using object identity and an exact ephemeral URL digest. In the post-Start fresh process, the first selected/source-setter-associated `JOIN_EXACT` reads are `KIND_UNKNOWN`, while positive exact-patched-CELIKOM-URL reads are on distinct `JOIN_UNBOUND` objects. These facts do not prove which stream the *currently selected renderer/decoder* consumed; `UNKNOWN` cannot be called ORIGINAL or CELIKOM. The existing observer's `JOIN_EXACT` is a bounded setter/factory/DataSource linkage, **not** an exact selected Track/Edition → decoder proof.
4. **Existing source-first substitution is deliberately not admissible.** `SOURCE_FIRST_BATCH_READ_ONLY=true`; the native replacement path remains disabled for this candidate. The selected Period/Factory checks have `DEFERRED_ADMISSION_REJECTED` in the owner export. Opening another encoded file against an already prepared original DataSpec may violate range/seek/codec assumptions; `NativeEarlySourceLifecycleBridge` and `NativeExoAlternateByteRoute` explicitly preserve original on uncertain first-open admission. Turning off read-only, guessing a future holder, or using the old one-owner trial would be a regression gamble, not a unified mode fix.
5. **The pinned Yandex cache key is not certified.** The existing original-signed A1-405 audit explicitly did not prove the FileInfo request was for the currently selected source; A1-439/440/441 looked for a future FileInfo → source boundary and did not establish it (A1-441 found zero direct caller-ancestor overlap through depth four, which is **not proof** no asynchronous relation exists). Reviewed source/diagnostic evidence does not establish a cache-key namespace, selected-resource cache lineage, or an exact per-track eviction API for this pinned signed build. A1-468 and A1-479 document repeated «2010» stalls, but do not attribute any opaque source ordinal or UNAVAILABLE grant to that title. Cache collision, prefetch reuse, delayed grant, and reader/observer layering remain hypotheses.

**Shared conclusion:** Stop and Start may have different proximate timing causes, but both lack a proven, controllable **newly selected source admission** with complete signed publisher identity, first-open byte route, cache namespace, and decoder join. Existing correct mode/grant transactions do not enforce the requested first-new-song sound.

## Mandatory GO gates — all missing for a safe integrated runtime correction

A combined `ModeEpochSourceCoordinator` would be justified only once its enforcement point has, for the SAME newly selected (not prefetched) publisher source:

1. Publisher-certified Track + actual Album/Edition (where needed) and source-setter generation, current selected MediaItem/Period/Child/Factory, exact DataSource **before its first original or CELIKOM open**, and a provable association to the consuming selected renderer/decoder.
2. A mode/epoch sealed **before** admission/materialization: Stop chooses original; Start chooses a verified signed CELIKOM grant. Stale async responses and prefetched sources from older epochs cannot win. Failure, unavailable CELIKOM, seek and rapid Next keep original Yandex behavior without opening incompatible data in the same decoder.
3. A verified cache implementation and exact cache keys from this signed vendor build; either genuinely mode-separated original/CELIKOM source identities, or only provably owner-touched selected keys can be invalidated. Zero broad cache, offline download, credentials or user-data eviction.
4. Executable before-build tests for Stop-first-original, Start-first-approved-CELIKOM, repeated «2010», cached/late grant, rapidly alternating modes, seek/partial range, not-found original fallback, no stuck loading, unchanged Start helper and interface. `DTO_PATCH` without selected decoder join must **fail** any claim of acoustic success.

Current signed evidence does not satisfy gates 1 and 3. Implementing source manipulation now would require removing safety checks or guessing the selected source/cache key. That is explicitly disallowed by CMDZ.

## Action taken and release state

- **No behavior-changing runtime changes or tests claiming convergence.** The available review was code/forensic inspection, not a successful source-route implementation. No new Android compilation/CI build or phone audio test was run because mandatory pre-build causal proof failed.
- No separate Stop-only / Start-only experiment, diagnostic APK, cache purge, `stop()`/`seek()`, PCM/Cipher rewrite, track-ID spoof, or full restart of Stop.
- Immutable audio GOLDEN: commit `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`, versionCode `24025593`, unmodified.
- Phone-verified A1-474 Start helper preserved without changes.
- Existing independent signed recovery `24025603` and SHA-256 `8e2a386ad38425d0d54ac6f50d7941ce902e0f95febfd8cce7deab8ef4ab0ccc` left untouched. Existing A1-478 experimental APK remains acoustically NO-GO. No claim that equal-version Android installers will always permit switching binaries.
- There is **no A1-479 APK** to install. Do not send the owner another test file based on `DTO_PATCH` alone.

## Practical architecture pivot — one source owner instead of unproven vendor internals

A viable *new product architecture* is a **CELIKOM-owned playback session/source and mode-separated cache**, with an explicitly selected and independently authenticated catalogue track, signed CELIKOM grant, and the CELIKOM decoder consuming that grant itself. In CELIKOM mode only this owner player renders CELIKOM; in original mode the unmodified publisher player provides its supported original sound. A single explicit audio-focus/switching policy avoids two simultaneous audio outputs. This avoids retroactively replacing obfuscated Yandex `FileInfo`, `DataSource`, and renderer objects. **It is not a proven drop-in solution for the existing Yandex playlist/seek/UI:** it requires a supported way to transfer exact user selection (Track/Edition), decide what to do with publisher transport controls and playback position, obey publisher terms/licensing, and integration tests. Do not silently layer two competing players or claim seamless parity before that design is validated.

If retaining every native Yandex UI/queue behavior is non-negotiable, the alternative is a publisher-supported, documented source-selection/cache API or an exactly proven signed-original producer/continuation → selected-source contract. The previous A1-438 variants 1/2/3 are **not safe implementations today**; the same missing selected-source contract blocks each.

**Next execution decision:** change architecture at a verified interface rather than recycling FileInfo DTO, flags, restart, or arbitrary queue mutations. Only after the missing selected-source/cache/decoder gates are independently demonstrable should one integrated Stop+Start signed `UPDATE_EXISTING` APK be built and given to the owner for a *single* full HONOR 50 listening cycle. Only owner hearing can mark P0 PASS.

## Links

- [A1-479 authoritative dual-mode design](A1-479-HONOR50-24025603-A1-478-NO-GO-AND-DUAL-STOP-START-DESIGN-20261219.md)
- [A1-479 CMDZ handoff](A1-479-NEXT-CHAT-CMDZ-EXECUTION-HANDOFF-20261219.md)
- [A1-478 rejected owner trial](A1-478-STOP-FILEINFO-DTO-REVOCATION-OWNER-TEST-20261219.md)
- [A1-477 selected read/export evidence](A1-477-HONOR50-24025602-FIRST-READ-EVIDENCE-AND-EXPORT-FIX-20261219.md)
- [A1-438 source strategies and signed A1-441 results](A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md)
