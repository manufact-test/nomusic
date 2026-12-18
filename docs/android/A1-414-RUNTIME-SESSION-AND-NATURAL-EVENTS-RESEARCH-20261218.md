# A1-414 P0 — safe external event follow-up, 18 December 2026

**Branch:** experiment/android-a1-408-start-stop-audio-20261217
**Owner-tested APK:** 24025573, Stop/Start audio FAIL. Existing automatic FileInfo CELIKOM substitution is intact and must not regress.
**Status:** P0 OPEN. No proposed audio runtime changes, no APK, no on-device acceptance.

## New direction 1: actual publicly advertised active MediaSession capabilities

- New source-only tool: android/native-yandex-hooklab/ci/a1_414_runtime_media_session_capabilities_readonly.py
- New tests: test_a1_414_runtime_media_session_capabilities_readonly.py
- Dedicated light CI workflow: .github/workflows/android-a1-414-runtime-session-readonly-test.yml
- Verified source/test workflow: https://github.com/manufact-test/nomusic/actions/runs/50248195580 — SUCCESS.
- Exactly ONE read-only ADB command is permitted: adb shell dumpsys media_session.
- Exact package selection: CELIKOM clone or original ru.yandex.music. Emits only standard action mask, fixed labels, state enum and custom-action count. Never displays song IDs, titles, tokens, positions, action names or raw dumpsys text. No sending MediaSession commands, no audio changes.
- The script has not run on owner's HONOR 50: no connected owner device in research environment. A passing parser test does NOT prove what Yandex exposes at runtime.
- An advertised action is not proof of same-track FileInfo refetch or a gapless source change. Generic sendCommand is not enumerable via PlaybackState. No unknown action is to be invoked blindly.
- Android reference: https://developer.android.com/reference/android/media/session/PlaybackState ; https://developer.android.com/codelabs/supporting-mediasession

## New direction 2: natural lifecycle, AudioFocus and route changes

- New independent, signed original read-only graph analyzer: android/native-yandex-hooklab/ci/a1_414_signed_natural_lifecycle_audit.py
- It inspects only callback families onResume/onRestart/onActivityResumed, onStart/onForeground, onAudioFocusChange, onAudioBecomingNoisy, onAudioDevicesAdded/Removed and onRouteChanged.
- This is disjoint from the previous 133 quality/refresh/retry/network/MediaSession candidates, and does not send controls or force loss of focus/network.
- Audits original signed 2025.10.4 #120.1gpr in private CI from pinned draft release, verifying exact bytes and signature; all report fields are fixed categories or hashed method tokens. At most eight static reverse call hops. Reports separately FileInfo interface, publisher signed selector and ExoPlayer source setter ancestry; NOT an event-to-current-selected-byte-flow proof.
- Dedicated isolated workflow: .github/workflows/android-a1-414-natural-lifecycle-audit.yml; [run 50248471469](https://github.com/manufact-test/nomusic/actions/runs/50248471469) SUCCESS. Exact signed audit: 6 dex, 254,355 defined methods, 1,245,570 invoke edges. Found 129 ACTIVITY_RESUME, 105 APP_START, 4 AUDIO_FOCUS, 13 AUDIO_ROUTE callbacks = 251. Across eight bounded reverse-call hops, zero matching event ancestors of FileInfo, original source selector, or ExoPlayer source setter. All three ancestry searches were NOT truncated. This is concrete negative static evidence for the inspected explicit event routes only; dynamic Kotlin dispatch is not universally excluded.
- Even if a future runtime or dynamic path were found, it would require exact same-current-TrackID FileInfo selection, selected ORIGINAL and ALT byte evidence and continuous position; no APK on graph proximity alone.

## Rechecked owner diagnostics (private Library, not committed to GitHub)

- Owner's 1797541965028.txt (A1-413) includes ACTIVITY_PHASE RESUMED, FILEINFO_BIND NO_MATCH events, manual Start grant REVALIDATED and DTO not available. These are unrelated to a proved new *selected Yandex* FileInfo/current-source replacement.
- FileInfo prefetch/replay, cached grant and cache hits in the CELIKOM app's counters are **not** proof that Yandex reopened the same playing source. Audio-stage summary remained NOT_CONNECTED in that session.
- Prior owner 1797541005447.txt similarly contains no proof of successful button audio switch.
- Raw logs include private data and stay in the user's Library, not the public GitHub repository.

## Preserved safety / explicit NO-GO

No modification to Source, DataSource, PCM, decoder, renderer, ExoPlayer, player queue, Wave, cache, source errors or second player. No forced AudioFocus changes, connectivity failures, stop/prepare, seek or playback restart. No release, no experimental APK or versionCode bump. Initial CELIKOM FileInfo substitution remains untouched.

**Technical boundary:** In an already selected ALT-only DataSource, external UI/permission/MediaSession/AudioFocus state does not by itself replace currently decoded ALT bytes with ORIGINAL. A qualifying upper-level publisher action must *actually* commit new selected original bytes without violating playback position and continuity; none has been verified yet.
