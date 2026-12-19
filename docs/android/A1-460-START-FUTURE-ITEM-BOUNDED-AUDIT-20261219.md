# A1-460 — Stop/Start: bounded attempt #1, future Media3 item recreation (19.12.2026)

**Status: STATIC SAFETY GATE INCOMPLETE / NO RUNTIME MUTATION.** Base GOLDEN `09d8a1e3c445b060bcab94e392a094c506823627`. Experiment branch has **documentation only**; no APK, vendor, backend, golden code changes.

## User requirements
- Stop remains working: original Yandex; currently playing song need not restart.
- Start must restore audible approved CELIKOM for the **very next track**, not after an arbitrary 1–3 songs; “armed until some fresh FileInfo” alone is **not an acceptable finished product**.
- Under Stop, CELIKOM may continue **observing exact future songs, looking up and preparing approved grants** independently of the audible-policy gate; Start enables only the audible substitution.
- Do not deliberately inject Yandex errors, kill process, clear app data, create second audio clock, guess obfuscated methods, or modify fragile GOLDEN FileInfo/decoder/AudioTrack patch chain. Original fails open.
- Maintain privacy, exact Track/Album/Edition identity, owner authenticated signed grant, queue/seek/Next/Prev/Stop.

## Result of bounded source review
1. The public Media3 `Player` offers `removeMediaItem(s)` and `addMediaItem(s)`; `ExoPlayerImpl.addMediaItems` calls `createMediaSources`. Unlike `replaceMediaItem`, removal+addition can replace an actual MediaSource **when called on the real Player and the actual future MediaItem**. Public docs: https://developer.android.com/media/media3/exoplayer/playlists and https://github.com/androidx/media/blob/release/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/ExoPlayerImpl.java .
2. **Crucial signed Yandex-specific counterevidence:** `docs/android/ANDROID-A1-EXOPLAYER-PLAYLIST-HOLDER-IDENTITY-20261117.md` and signed CI #44075018858 establish that `androidx.media3.exoplayer.d.e(Sl6,J)` sends a **singletonList(one original Sl6 source)** to `d.T0(List,I,J,Z)`, as does `d.T(Sl6)`. Yandex TrackWrapper→native source setter path: `LcA9.extends → LA14.e → ExoPlayer.d.e → d.T0 → d.A0 → i$c → Lp96`. This is a **one-element input** at that call, **not** proof that every runtime playlist always has exactly one item. Crucially, a future Yandex-track queue item has **not** been proven to live at index current+1 in this ExoPlayer playlist.
3. Existing GOLDEN observers `ExitCallsiteWitness.installExact2025NativeRendererReadWitness` and `NativeRendererStreamEvidence.currentExactSourceMediaItemWitness` validate the **selected/current** period/source/MediaItem and the `LIVE_QUEUE_SLOT_B`, not a semantically identified *future next-track* MediaItem at a safely editable Player playlist index. Observed `androidx.media3.exoplayer.h` / `xh6` queue = internal playback-period holders, **not automatically** a user-level next-track playlist.
4. Existing `NativePublisherTransport` uses legacy `android.media.session.MediaController.TransportControls` for current-track play/prepare/reselect/seek. It cannot safely add/remove exact future Media3 `MediaItem`s through those transport controls. Repeating current reselect previously failed acoustically.
5. `docs/android/ANDROID-A1-MEDIAITEM-PLAYER-PLAYLIST-HANDOFF-20261116.md` closed candidate `LXk6.if` as a trusted playlist-edit path: interface dispatch ambiguous, List producer and TrackWrapper→active Player item identity unproven. `android/native-yandex-hooklab/ci/a1_439_future_only_queue_rebind_audit.py` already classified 13 internal queue methods without proof of a safe future-only original FileInfo refresh; do not promote opaque slots to “next song.”
6. Existing `NativeOwnerControlPlane.stop()` increments epoch, calls `clearWarmPrefetchState()`, turns `enabled=false`, stops bridge; `warmFromPublisherTrackId` and `warmFileInfoGrantFromPublisherTrackId` both refuse `!enabled`. That is a **concrete reason** why the user's shadow-ready architecture is not currently implemented.

## Feasibility gate before any runtime remove/re-add
Must establish ALL, from the pinned original + authenticated runtime evidence:
- Unique **actual editable user-level Player instance**, correct application thread and a verified permitted command.
- **Future** index distinct from current; exact `MediaItem` object and publisher TrackId/Album/Edition; index stays stable under shuffle/queue/skip.
- Removal/reinsertion leaves current playback period, holder, player position, seek and queue unchanged; original item re-added at same logical queue position.
- Re-add triggers genuinely new **original FileInfo** processing (not just `createMediaSources` wrapping already materialized original bytes), then exact owner signed grant→GOLDEN DTO patch for the very next song.
- Explicit race/epoch guard, rollback to original if unsure; no current-pending-item mutation or private guessed class names.

**Result:** these prerequisites are NOT satisfied by the evidence now available. **Do not implement blind mutating remove/add**. It could remove the only active Exo source or rewrite the wrong queue. The public Android API existing does NOT make it safely callable in this obfuscated Yandex app. This is a bounded **unproven option, not owner-tested FAIL and not a success**.

## Narrowest next candidate
One read-only, scoped feasibility check is justified **only if** pre-existing signed runtime hooks can expose the actual editable Player playlist and stable future index with no new guessed obfuscated ABI. Observe only counts, index roles, generation and identity equality (not metadata values). If the Player holds only the current Exo source or exposes no authenticated future edit operation, **close Media3 remove/re-add here**; do not repeat broad A1-439–441 or the closed LXk6 path.

## User's always-on shadow-ready architecture — reserve, NOT equivalent to Start fix
Separate `observe/prepare` from `audible substitution permission`: while Stop is selected, record only genuine future publisher TrackId observations and asynchronously verify authorized CELIKOM candidate WITHOUT mutating original FileInfo or causing an intentional error; output original Yandex normally. On Start, revalidate owner epoch/auth/signature/TTL/exact edition and allow CELIKOM at a proven future first-open choice boundary. The existing `!enabled` prefetch gates and clear-on-Stop need controlled changes in an isolated branch; do not keep signed grants across revoked user sessions/entitlement unvalidated. **Shadow-ready alone cannot rewrite already materialized ORIGINAL**, so cannot yet meet the user's guaranteed “next song” acceptance criterion.

## Test gate
No new phone APK until a precise executable future-only route is grounded. Owner PASS requires: Stop→original; Start→the *very next* approved track audibly CELIKOM on HONOR 50; current song and queue/Prev/Next/seek survive, no false NONE regressions. Compile/command dispatch/grant READY/green UI do not count.

## Preserve
Main `integration/android-a1-main-app-fixes-20261219` = frozen GOLDEN 24025588. Recovery immutable; rejected v89 archived. Do not fast-forward or merge experiments into GOLDEN without owner-approved acoustic proof.
