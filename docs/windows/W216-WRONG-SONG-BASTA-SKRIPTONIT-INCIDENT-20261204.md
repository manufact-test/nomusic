# W216 — CRITICAL: displayed Basta while hearing Skriptonit, analysis pending

Owner listening acceptance of .89 is now BLOCKED by this new incident. The first
positive VPN/Next run remains valid for that earlier window only. Keep current
public .89/36; no runtime edit, rollback, build or publication was requested in
this review. Owner is collecting diagnostics through the day before repair.

## Owner observation

During background listening, both Yandex and CELIKOM displayed Basta while he
heard Skriptonit — «Танцуй сама». Seek operated on the heard song; manual Next
then restored normal matching. Owner cannot exclude earlier unnoticed episodes.
Do not dismiss this as cosmetic metadata in CELIKOM alone or blame VPN blindly.

## Diagnostic evidence

File `Вставленный текст(20261204-084144).txt`,
Librarylibfile_92c7a98f86e4819180fe3fcfe53cae1e; SHA256
61a1f2c510135e9b32183e9c9d040ab3c7c52ef464d5a8a9ebecfbe6461ab52b.
Generated2026-12-04T08:41:27.970Z.1628 lines: first627 are LAST15MIN,
line628 begins persistent seven-day history. .89.0; Yandex5.130.1.r22391770;
NativeACTIVE/matches/enabled/signed in; SupervisorHealthy,.88→.89,0 rollback.

Fresh-window UTC chronology (Moscow +3h):
-08:35:51.046 native request48592437; grant approved and mapped08:35:51.981.
  Local canonical music inventory identifies48592437 as Скриптонит,Танцуй сама.
-08:38:34.939 TRACK_CHANGED48592437, cached native single maps48592437 at34.943;
  signed media GET/206 and ENGINE_STARTED35.339. This is the last selected-source
  request before the reported pause; no current-decoder URL witness exists.
-08:38:36.787 batch/prefetch106618973 maps, with no selected TRACK_CHANGED to it.
-08:40:40.633 engine pause;08:40:41.210 PLAYER_PAUSE_TRACK_WINDOW48591588 and
  TRACK_VERSION_ACTIVE48591588 at41.460. This is the fresh current-ID evidence
  while owner saw Basta. No fresh native file-info/resolve/mapping for48591588.
-08:40:42.137 native request69125202 maps;08:41:15.480 TRACK_CHANGED69125202,
  cached mapping and media GET206/ENGINE_STARTED follow. Owner says Next normal.

Do NOT mix in persistent-history Basta mappings08:16/08:18 or route hold08:22
as if they happened immediately before this pause. TRACK_CHANGED is adapter
request identity; PLAYER_PAUSE_TRACK_WINDOW is the Companion's accepted queue
heartbeat. Neither alone is a decoder ownership witness. No exported title,
actual decoder kUrl or signed-source↔current-queue pair can prove the exact
assignment instruction or how many prior songs were wrong.

Fresh window has13 single and4 batch mappings,0 resolve/network timeouts,
0 route-change/recovery events,0 source-recovery reloads,0 decoder/403/CORS errors.
A lone canceled media request is later at08:40:56. No evidence that this episode
was the earlier VPN retry/duplicate reload failure. Correct grants/206/green
mapping heartbeat cannot establish that the current queue item owns the audio.

## Source review completed — facts and limits

Inspected exact official5.130.1 archive from successful gate47284742782,
artifact15817093860, artifactSHA256
b7b89e41ecebfa7eca096312e34994f624c50833e755bdfe943259b7aeb0b212;
ASARSHA2565d8d31ef89d05be0b3c05eb48c435c867db517a47988448b1632527882e3dade.
Hook API digestfc5e1b4b73992a64e012b7d0b4676e3cebbac3dd75c79770c671fe9f67fd4992.
Vendor getFileInfo can return entity.mediaSourceData.data from its preload cache.
Vendor getMediaSource awaits getFileInfo, then creates/writes entity.mediaSourceData.
Our adapter validates a grant against the captured requested ID. There is no
end-to-end exported queue-entity↔returned native source↔actual playing decoder
ownership witness; historical hasMappedTrack also is not fresh decoder proof.
Our current player observer can select Playing/Paused VE instances; multiple
instances/stale UI reads need examination. Do not broaden Loading capture/rebind.

These are investigation targets, NOT a proved root cause. The trace cannot yet
distinguish stale native preload/cache/late entity assignment, player-owner
misidentification, or a wrong live catalog/audio asset association. No faithful
reproduction of this specific incident or live asset-content audit completed.
Do not claim .89 isolation introduced it without a baseline comparison.

## Required next investigation/repair, before a new release

1. Reproduce the actual selected-entity/source mismatch using the exact vendor
   methods, natural background auto-Next, prefetch/cache, pause/resume/seek and
   late single/batch completions. Distinguish active vs secondary VE instances.
2. Add bounded numeric-only ownership diagnostics at native source handoff/cache
   reuse: requested ID, owning entity ID and returned source track ID/context.
   No raw URLs/tokens/keys or independent audio probe. Mapping is not audio proof.
3. Read-only verify the live Basta/Skriptonit catalog/file identities so a wrong
   asset cannot be confused with a player cache defect. No catalog mutation yet.
4. Fix only the demonstrated association error; stale source must not be assigned
   to a different song. Preserve legitimate B prefetch while A plays, same-ID
   dedup, .89 bounded VPN waiting and hard Stop/logout. Never copy rejected .78–.83
   current-only gates, global prefetch cancellation or alternate player rebinding.
5. Regression acceptance: actual song matches Yandex/CELIKOM metadata throughout
   background auto-Next and manual Next/seek/pause, plus all W215 VPN tests.

Current action: record W216 as critical and keep gathering owner diagnostics.
No code/version/production change made in this incident analysis.
