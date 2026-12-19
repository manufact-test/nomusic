# A1-467 — Audio baseline recovery after v24025590 Start/Stop experiment

**Date:** 2026-12-19. **Priority:** GOLDEN audio stability first. **Status:** ONE NARROW STATE DEFECT FIXED IN ISOLATION; COMPLETE SILENCE / TRACK FAILURES STILL UNPROVEN. Owner HONOR 50 audio acceptance is PENDING. No Start/Stop trampoline changes authorized here.

## Context and evidence

- Rejected experimental A1-464 private v24025590 introduced `audibleRequested` and an own-process restart helper, and persisted `manual_stop` under `celikom_next_track_buttons_v1`.
- A1-465 v24025591 rebuilt **byte-identical GOLDEN Android module source** `09d8a1e3c445b060bcab94e392a094c506823627`. The update-only install intentionally retained Android app data, including `manual_stop`.
- A1-466 raw HONOR50 diagnostic: Library `/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797683671748.txt`; SHA256 `02849c9cb3a33f5fed07f5fe82091b352e60b823af3c381ed51e5ff056130e22`; 3842 records.
- Four visible successful `FILEINFO_GRANT READY → DTO_PATCH APPLIED`; aggregate `DTO_PATCH_5`. Some patches reach Cipher/codec/AudioTrack, but not every patch has a correlated audible playback witness.
- Repeated `RESOLVE NOT_FOUND` / `GRANT_CACHE RESPONSE_MISS` correlations. Original FileInfo response is returned unmodified in this case, but the diagnostic does **not** prove original playback bytes reached an active audio sink. No-version must always play original.
- `PREVIOUS_PROCESS_EXIT NATIVE_CRASH` from Android exit history lacks aligned tombstone or precise reproduction; do **not** assert this caused a specific silent song.
- 674 dropped tail events; initial and some Stop/Start observations absent. `TARGET_2010` is a diagnostic target identifier, **not** established as user's song.
- The previous owner-verified fully playable MAINLINE-1 was BETA120, code `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`, confirmed on HONOR 50 with album playback and seek/pause. Core `CelikoFileInfoResponsePatcher`, `CelikoCipherPassthrough`, `FileInfoGrantCache` still have exactly the same Git blob SHAs in GOLDEN. GOLDEN v88 had also been owner-approved prior to v90.

## Concrete state defect isolated

`ExitCallsiteWitness.loadNextTrackManualStop` returned a saved `manual_stop` after the older one-time upgrade flag `owner_auto_on_reset_24025587` was set. Because A1-464/24025590 reused the same `manual_stop` preference, installing original-source v24025591 **did not reset that persisted choice**. This can prevent CELIKOM auto-activation if Stop remains saved, even when original module source was restored.

**Caution:** This explains a possible lack of substitution / initial AUTO-ON, but does **not** establish a cause of total silence on original Yandex songs. A1-466 logs include positive auto-start evidence; more than one problem may coexist.

## Additional focused hypothesis — reused in-place patched FileInfo

Static code inspection shows `CelikoFileInfoResponsePatcher.patch(body,url)` mutates the original FileInfo-shaped object **in place**; original field values are only rolled back on a throw during that same patch call. There is no restore of previously patched DTO when a later call has `grant==null` / `NOT_FOUND`, and the ordinary no-grant path simply returns the body untouched. If Yandex reuses or persists an object/serialized FileInfo already carrying a CELIKOM signed URL/marker after an owner Stop/Start or app upgrade, an expired prior URL could remain selected; this is a concrete plausible source of intermittent silence, **not yet proven to occur in HONOR50 runtime**.

Evidence consistent with, but insufficient to prove, reuse: some `CIPHER_MARKER_INIT NO_RECENT_DTO_PATCH` events in bounded log; prior patch events may also have been discarded from bounded trace. Do NOT equate this with proof of cache poisoning.

If one-time Stop migration does NOT restore sound, inspect an **existing read-only FileInfo DTO** before any patch, reporting only safe enums `ALREADY_CELIKOM_URL` / `ORIGINAL_URL` / `UNKNOWN` and grant status, plus the first real open/read outcome for its playback generation. Never log raw URLs or tokens. Only after observing reuse should we consider a minimal original DTO snapshot/restore or a source-safe cache strategy. Do not blanket clear app data or rewrite Cipher/ExoPlayer.

## Isolated change

- Branch: `fix/android-a1-467-golden-owner-intent-recovery-20261219`, forked directly from immutable GOLDEN `09d8a1e3...`.
- Product change: exactly one method, `loadNextTrackManualStop`, new one-time `owner_auto_on_reset_24025592` marker. On first updated run, sets `manual_stop=false` and persists this change synchronously; subsequent manual Stop remains persistent on later relaunches. Does not wipe user data, account, session or media caches, does not touch original Yandex player.
- Commit: `5ce9dfe0259b095bba3ae65071a1d9b535895b8f`. Full `ExitCallsiteWitness.java` elsewhere left unchanged.
- Regression/source-parity test: `android/native-yandex-hooklab/ci/test_a1_467_golden_audio_recovery.py`. Enforces one diff hunk and exact original bytes for 8 core audio implementation files; asserts no trampoline class or audibleRequested gate is imported. Workflow `.github/workflows/android-a1-467-golden-recovery-source-gate.yml`.
- Static CI: [run 50489837110](https://github.com/manufact-test/nomusic/actions/runs/50489837110) **SUCCESS**. This does not prove audible audio.
- Candidate private signing workflow `.github/workflows/android-a1-467-golden-audio-recovery-private.yml`, with versionCode `24025592`; same exact package/certificate, UPDATE_EXISTING only. CI run [50489942644](https://github.com/manufact-test/nomusic/actions/runs/50489942644) **SUCCESS** (both jobs); private Actions artifact [17310213572](https://github.com/manufact-test/nomusic/actions/runs/50489942644/artifacts/17310213572) named `celikom-a1-467-24025592-golden-restore-private`, signed update APK `CELIKOM-A1-467-24025592-AUTO-ON-RECOVERY-TEST.apk`, 72,028,140 bytes, SHA256 `4f0f74bfd4da2164fc6890c8e38500d9f8d180e884d146dde2cad416abadcd98`; artifact ZIP SHA256 `e84b5f9e41bc898140b6f62e41e6a6cf154211983d5e4913da51135392d4d770`. Builder commit `c9862df0e260e50210a5b3b53d7451cc7b6b34ab`. Signer/package/UPDATE_EXISTING gates PASS; actual HONOR50 audible playback **NOT TESTED**. The first owner boot will reset only persisted manual Stop, then preserve subsequent user Stop choices. No public release.

## Acceptance and next hypotheses

1. A successful signed build is **not** an audio PASS. Only the owner on HONOR 50 can confirm it.
2. First test without touching Stop/Start: cold app launch; known approved CELIKOM song; multiple next songs; song 'Как в 2010-м'; a no-CELIKOM-version song MUST play original Yandex. Only then investigate buttons.
3. If intermittent silence persists despite the one-time intent reset, **do not** call A1-467 repaired. Keep 24025591 diagnostics and move to source/result read-lifecycle attribution: original FileInfo response vs DTO patch, selected source, first actual audio read/AudioTrack write, and recent native crash tombstone. Distinguish no-substitution from no-audio and avoid repeating old PCM/Renderer/Stage-B digs.
4. No uninstall, no clear data, no account reset, no public publishing, no merge to protected `integration/android-a1-main-app-fixes-20261219` or `recovery/android-a1-v24025588-golden-source-20261219`.
5. Only after owner audible stability PASS resume A1-464 own-process trampoline variant #3 on a separate branch.

**Absolute rule:** do not confuse `DTO_PATCH`, `AudioTrack.play` or CI build success with actual sound.
