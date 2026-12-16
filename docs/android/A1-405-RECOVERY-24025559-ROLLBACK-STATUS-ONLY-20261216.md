# CELIKOM Android A1-405 — controlled recovery after 24025558

**Date:** 16.12.2026  
**Branch:** `experiment/android-a1-405-combined-owner-honor50-20261214`  
**Recovery source commit:** `c549351a34fd94740a41d4eba1fb6c12072f27bd`  
**Recovery APK versionCode:** `24025559` (owner build only; UPDATE_EXISTING)

## Why this recovery exists

The owner-confirmed 24025557 build retained the working replacement behavior: the diagnostic recorded 7 successful FileInfo DTO patches. The owner then reported that in 24025558 substitutions and detection of CELIKOM versions had regressed.

The 24025558 diagnostic recorded:
- 1 successful FileInfo DTO patch (versus 7 in 24025557);
- 7 owner-grant pending/unavailable results (versus 4);
- 3 approved resolve results (versus 7).

These are aggregate diagnostic counts, not a track-by-track proof. They establish a runtime regression but do not, by themselves, prove its cause.

## Source comparison and controlled rollback

Between the owner-tested 24025557 source and 24025558, the only changed Android app source file was `NativeWindowSongPresence.java`. It had gained a larger metadata-variant search (artist-order reversal, sentence-case, and lowercase variants), with additional sequential status HTTP retries.

For recovery commit `c549351`, that status-only class and its related fixtures/tests were restored to the exact 24025557 source behavior. The owner build workflow and version assertions were advanced to 24025559 so Android can update the installed 24025558 package.

**No audio/replacement source was edited.** In particular, this recovery does not modify:
- `ExitCallsiteWitness`;
- `NativeCurrentSong`;
- `NativeOwnerControlPlane`;
- FileInfo request/response hooks or correlation;
- Cipher / response-body hooks;
- MediaSession, ExoPlayer, renderer, source, decoder, or playback hooks;
- the embedded Yandex XAPK, server, or database.

This is a controlled rollback of the status resolver, not proof that the audio regression is fixed. Do not claim recovery until the owner confirms the actual HONOR 50 runtime.

## Automated checks

- Status/HTTP/embedded WebPanel test workflow: run `49893672846` — SUCCESS.
- It reports 247 current-song/stale-action/version-state cases, 97 publisher-only presence checks, and HTTP integration PASS (17 UI states, 28 GETs).
- Android source compile workflow: run `49893672631` — was still running when this note was written; check its final conclusion before accepting the build.
- Owner build workflow: versionCode 24025559, UPDATE_EXISTING only, no fresh install or release. Check the build-and-deliver job and verify the APK artifact, signer, package ID, and provenance before handing it to the owner.

## Owner acceptance gate

On HONOR 50, verify the same known-good cases that passed on 24025557:
1. My Wave: a known CELIKOM-owned song is detected and substituted.
2. Our folder: known CELIKOM songs are detected and substituted.
3. Album replacements, including the previously problematic “Хлоп-Хлоп”, are checked separately.
4. Original songs continue to play normally.

Do not change audio code to make these tests pass. If 24025559 still fails, stop and compare runtime state / installed package provenance before touching any audio hook.

The status defect for songs absent from the catalogue remains intentionally unresolved in this recovery. Variant 3 is not authorized and must not be started.
