# A1-422 — normal CELIKOM audio: full-method historical bisect, no speculative APK

**2026-12-18; branch:** `experiment/android-a1-408-start-stop-audio-20261217`  
**Status: P0 AUDIO FAIL on owner HONOR 50 / installed 24025577. NO AUDIO FIX, NO NEW APK.**

This audit follows A1-421's first-priority mandate. It compares the historical
automatic audio path (owner state, FileInfo request/response, patched DTO,
original source identity observation) from owner-audible **24025567**, through
partly audible **24025573**, first initially silent **24025574**, to **24025577**.
The private 24025577 owner diagnostic was inspected through the private Files
surface. **Never copy the raw log, IDs, URLs, account data or XAPK into public Git.**

## Exact checked source and evidence

| Check | 24025567 -> 24025577 | 24025573 -> 24025574 | Interpretation |
|---|---|---|---|
| `ExitCallsiteWitness.ownerControl(Context)` | Complete method IDENTICAL | IDENTICAL | Owner control construction is not a new regression. |
| `autoStartOwnerIfSession(Activity)` | Changed by 24025573 (intent-race guard, pin cleanup) | **IDENTICAL** | Not a change at the first no-initial-audio owner test. 24025573 had owner-audible scenarios. |
| `installFckFileInfoResponseWitnessFromApi` | IDENTICAL | IDENTICAL | Classloader/API installer remains the same. |
| `installFckFileInfoResponseWitness` | Entire method differs in *post-constructor A1-417 observer*; the entire constructor patch code **through the original `chain.proceed()` is IDENTICAL** | IDENTICAL | One restored two-arg patch is not sufficient proof of consumed audio. No evidence that this constructor's unchanged early logic broke. |
| `installFckRetrofitCallResponseWitness` | IDENTICAL | IDENTICAL | Unmatched obfuscated Retrofit observer is not new at 24025574. |
| `processFckFileInfoResponse` | New Stop lock/retention history; A1-420 reinstated two-arg patch | **IDENTICAL** | The normal FileInfo patch method was **not edited** in 73→74. |
| `CelikoFileInfoResponsePatcher` | Original URL validation, recursive DTO discovery, FileInfo candidate and field introspection **IDENTICAL**; later reversible snapshot features exist but **two-arg non-retaining patch is active** | **ENTIRE FILE IDENTICAL** | Previous A1-420 overload restoration failed acoustic QA; do not retry. |
| `NativeRendererStreamEvidence` | Original source-setter observation and exact TrackID resolver methods IDENTICAL | **ENTIRE FILE IDENTICAL** (also 74→77) | `SOURCE_TRACK_UNAVAILABLE` is missing evidence, not proof this unchanged resolver broke. |
| `NativeCelikomWebPanel` / button listeners | Different UI, as expected | Changed | UI/mode behavior changed, not positive proof of audio byte routing. |

Read-only **CI test**:
`android/native-yandex-hooklab/ci/test_a1_422_audio_chain_bisect.py`.
It uses pinned historical `git show` refs and checks full method identity and
the historical 73→74 gap, independent of merely finding `DTO_PATCH`.
Test-only workflow
`.github/workflows/android-a1-408-status-controls-jvm.yml` now fetches
history for this check (checkout `fetch-depth: 0`). No runtime source, account
logic, original player, audio engine, signed payload, package or version changed.

- [A1-422 test-only Actions run #50278471247](https://github.com/manufact-test/nomusic/actions/runs/50278471247):
  **A1-422 historical full-method sound-path bisect step PASS; ENTIRE TEST-ONLY WORKFLOW SUCCESS**. This is a
  **static regression contract ONLY**, not a listening result.
- [Push validation workflow #50278471250](https://github.com/manufact-test/nomusic/actions/runs/50278471250):
  validation success, `build-and-deliver` **SKIPPED**, no owner APK built.

## Critical reading of the private 24025577 diagnostic

- `MAINLINE_OWNER_AUTO_START ENABLED`; an original FileInfo request, approved
  signed grant, validated audio range, `DTO_PATCH APPLIED`, and exact
  mutated body within constructed Retrofit Response were observed.
- Original source/period preparation and a FileInfo prefetch occurred within
  the session; they **cannot be paired to the patched response's same selected
  track/URI/source identity from this evidence**. The first source events
  precede the observed patch, but temporal ordering alone cannot prove
  same-track consumption or failure.
- `A1_417_SOURCE_RELATION SOURCE_TRACK_UNAVAILABLE`,
  `REQUEST_TRACKID_UNSEEN` and `NO_CURRENT_SOURCE` remain; no valid strict
  patch→selected-source→positive audio read join.
- `ALT_EXO_OPEN=0`, `ALT_EXO_READ=0`,
  `AUDIO_STAGE_B_STATUS=NOT_CONNECTED`. A zero alternate-Exo counter does
  **not** exclude alternate bytes within the unchanged original DataSource.
- `EXACT_DTO_CIPHER_JOIN_UNPROVEN_TEMPORAL_ONLY`: cipher/codec/AudioTrack
  events are not acoustic proof. The owner's listening result is **FAIL**.

## Causality — established and not established

1. **Confirmed:** at 73→74, Stop/Start became future-`FileInfo` mode only.
   Current open audio is never switched by these buttons. This explains
   **the button acoustic failure** and the deferred-mode limitation.
2. **Confirmed:** at 73→74 the normal audio entry methods, auto-start, DTO
   patcher, and renderer observer were unchanged. Consequently **the first
   owner-observed absence of initial sound at 74 does NOT identify a new
   normal-audio code regression in that commit**. It may depend on session
   timing, prefetch/cache, track selection, persisted mode history, or another
   earlier change; none is proven here.
3. **Confirmed:** A1-420's two-argument patch restoration and callback
   observer rollback were **acoustically unsuccessful** in owner 24025577.
4. **Unproven:** selected current Source consumed CELIKOM bytes, that the
   accepted DTO was on the selected track, or which of the earlier changes
   disrupted sound. Do not silently relax selected-source guards to fabricate
   a positive join.

## Next safe acceptance gate

P0 stays OPEN. Do **not** publish or offer another APK from this source-only
comparison. A justifiable targeted repair first requires a causal
**same-selected-track** relation between approved original FileInfo response
and actual consumed URL/bytes, or an independently reproducible differential
against the audible 24025567 execution path. Prefer available read-only
evidence and strictly isolated tests; any new hook into a forbidden
Source/DataSource/Exo/PCM/Cipher/renderer component requires prior explicit
owner approval with exact evidence. No global setter hook, seek, stop, player
restart, cache clear, queue modification, or blind rollback.

After a *real* normal-audio repair, one owner-signed private UPDATE_EXISTING
candidate may be built only with all existing security, Java/JVM/JS/CI,
package and signing checks; the first owner test is listening **before any
button click**. Do not begin P1 Stop/Start until that test is owner-PASS.
Final P1 requires same-track/position interruption-free original↔CELIKOM;
the currently deferred control is NOT accepted as finished.

**Deliverable of A1-422: code-only regression test and CI coverage; audio
runtime unchanged; no APK; P0 FAIL.**
