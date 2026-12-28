# CELIKOM A1-591 — 100.56 private candidate: link active original Source ID-B to ID-A for status-only GET

## Problem from 100.55
HONOR 50: some exact server NONE replies were accepted but lost to subsequent ID-B lookup when seek temporarily removed selected proof. First audio Source had real positive read but selected MediaItem never certified; 58 A1-589 signed-read replays were all rejected. Album may lack exact FileInfo issuer despite playing the correct original Track. Distinct from existing correct ID-A MediaSession song selection. As a result version/proposal status disappeared despite valid current song.

## Surgical fix
Read-only GET uses existing active original Source `STAGE_B_AUDIO.inspectCurrentPeriodSourceTrackId(source).creatorKey` and verifies live owner `NATIVE_RENDERER_EVIDENCE.inspectA1561OwnerCurrentSourceAtRead()` with current SLOT_B/PeriodID and exact Track/Wrapper/Album/Setter. It attaches to already selected `NativeCurrentSong.State.song`, revision and owner epoch; suppresses B against A and C against B with source generation observations. Seek with SAME ID-B never counts as next song. No FileInfo issuer or selected MediaItem required for GET. No metadata-ID fallback; POST/Upload prove exact ID-B with old strict chain. A1-590 UI retention unchanged.

## Guardrails
- Never change audio, renderer, ID-A selection, FileInfo, Cipher or submission.
- Don't infer ID-B from title/artist, stale prefetch or just-played song.
- Different ID-B during old ID-A revision returns UNKNOWN and waits for real metadata advance.
- UI receipt only controls display; synthetic retained status has `verifiedSerial=0`, does NOT grant POST.
- Server API `tracks/version-status?service=yandex&track_id=<active creator ID-B>`, authenticated existing request.
- Honest runtime status still UNKNOWN until HONOR 50 test.

## Verification / release candidate
- `A1-591_FIRST_SONG_SEEK_WAVE_ALBUM_TRANSITIONS_PASS`, standalone #52321237388 SUCCESS.
- A1-562 source CI #52320180307 SUCCESS (historical before version bump).
- A1-591 source commit ac7a58b9, seek split 42ff9612; final test fixture f1caa3d5; separate normal CI version contract 3e519815.
- Candidate 100.56/24025684 private only, signs with existing cert, UPDATE_EXISTING over 100.55. Owner Actions run #52321578649, validate SUCCESS, build was RUNNING at authoring. Never claim built until verified.
- 100.55/24025683 remains FAILED runtime. Golden audio, ID-A and public Stable/OTA untouched.

## HONOR50 verification
First cold launch at least five times, seek same song repeatedly, Wave↔album 20+ times incl. pending/reviewed statuses; confirm no cross-song status, no auto-submission, stable button, no audio regressions, export TXT. If run fails, inspect stage `A1591_ACTIVE_SOURCE_STATUS` and actual GET+UI payload; no invented claim of runtime PASS.

