# W216 — wrong-song source ownership repair;0.24.90/37 release checks

Owner explicitly authorized immediate repair after the diagnostic review; no
additional owner recording/reproduction is required. Direct main and ordinary
OTA are authorized. Candidate0.24.90/37; do not promote until all checks pass.
Previously recorded analysis-only restrictions below are historical.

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

## Implemented repair — final local checks before release

Read-only live audit47301604029 from2710ab45a SUCCESS,0 DB writes:
48591588 = Баста,Моя игра,replacement18/version3,270472ms,sourceSHA256
 d8b2b8bf5759edad3275f8dc7493b0377b2a05e4ab60e5020d7df561996df2e0;
48592437 = Скриптонит,Танцуй сама,replacement19/version2,276846ms,sourceSHA256
 992ad34d60821feb6e373540b15ea599561ae2867d5c070f8c491293b2585be1.
Both files match recorded digests;gain0/no offline variant. Distinct asset and
replacement identities rule out a simple shared-file association, but ffprobe
was absent remotely: independent audible content validation is not claimed.

A controlled regression using the exact signed5.130.1 getMediaSource/getFileInfo
methods reproduces an unsafe asynchronous ownership path on unchanged .89:
a prefetch entity changes48592437→48591588 while its file-info is pending; the
original .89 hook returns source48592437, which the actual vendor method writes
to the now48591588 entity. Fixed hook returns source48591588 in the SAME scenario.
No alternate player/constructor/network/credentials or fabricated metadata runs.
This proves the old ownership gap and correction, not the exact unlogged PC
instruction which triggered the owner episode. Baseline is exacte49e5e596.

Changes:
- Recheck the request entity's actual identity after async file-info completion;
  redo through the same provider/adapter for its new ID. Unchanged B prefetch
  while A plays remains valid. No global cancellation/current-only gate.
- Guard the actual getMediaSource handoff. A recorded CELIKOM A source cannot be
  returned as B: bounded genuine vendor retry with disableCache, then explicit
  integrity failure if still mismatched. No wrong-source fallback, no fabricated
  metadata. Native original aliases remain transparent. Stop/dispose cancels
  extra work. Restore the original method descriptor on disposal.
- Bounded in-memory source URL→track ownership survives vendor cache cloning;
  never exported/persisted. Read-only inspection of the SAME selected queue
  entry detects cached known-CELIKOM sourceA under currentB, even after historical
  B mapping. Revalidate exactB and use existing pause/seek-preserving QUALITY_CHANGE
  path; at most2 repairs, no repeat polling loop, stale Next/Stop cannot reload.
  Unknown/unmodified original sources never trigger automatic correction.
- Fixed numeric-only mismatch/observed-ID/repair diagnostics and honest failed/
  recovering status. No raw URLs/keys/tokens, audio probe, decoder/auth change,
  native player selection rebind, forced Play/Pause/Seek or queue edits.
- Mandatory .129/.130 gates now execute the real signed-vendor ownership smoke.
  Pure contracts cover cache mismatch, late mutation, valid prefetch, Stop,
  persistent failure bounds, original alias transparency. Bundled renderer
  contracts cover playing/paused cached wrong-source repair, position, no-version
  original restore, Next/Stop cancellation, unknown original no-op and loop bound.

Require complete final-source CI, fresh signed0.24.90/37 artifact validation and
existing protected normal OTA. Actual owner background-listening acceptance
remains pending after install; do not claim universal sound correctness from CI.

Final local acceptance:256/256 native/vendor JS contracts and25 signed-release
contracts PASS; repository lint PASS. Genuine original fallback is retained for
identity repair during a transient grant failure: a foreign A source is not
left as B solely because the CELIKOM lookup missed. This uses the ordinary bounded
native selection, not offline authorization or a synthetic audio response.

Final build revision2 also archives the new numeric-only identity markers in the
existing seven-day bounded incident history and prioritizes them in support
snapshots. An actual export regression places the two IDs and retry marker two
hours before export to prove they survive the15min ordinary window. No extra
user collection is required. Initial private owner candidate47304367499 is
SUPERSEDED; only a fresh final revision2 candidate may be promoted.

Final revision3 additionally inspects the actual selected native CURRENT audio
element (currentAudioElement.value) from the signed vendor player, read-only.
Known active mapped A overrides a correct cached B witness. Assigned/current URL
must agree and be ready; skip native crossfade, new-source loading and unknown
original URLs. Require a stable600ms observation before existing bounded repair.
No write to audio elements or controls. Vendor telemetry suffix comparison is
identity-only. Playing/paused real-source regressions preserve position and
prove correct cached metadata cannot hide wrong active sound.
259/259 JS contracts PASS. Previous private revision1/2 builds are superseded;
only fresh revision3 code may be promoted as0.24.90/37.

W216 final signed owner47305925080 SUCCESS, exactsource
e6fe60f323cb428c32e18a597b4f23097495a7b3,0.24.90/37 revision3.
Transfer15825987904 SHA256
876eba6cd07b5e1ab220d86ac4f4a31a28aa560ba611240c59049310cacaabad.
Installer85,203,224 bytes SHA256
22fa2fb1d1b8f497de4ce726eac6dea5841be6b1577c6a6087b3cd3dc509c6a2.
Local verification PASS:fixed P256 key pin,both manifest/latest signatures,
package digest/size,PE0.24.90.0/Product0.24.90,exact source renderer+host hashes.
Final-source CI47305925105,integration47305925121,x6447305925242,
Yandex5.130.147305925190 SUCCESS. Yandex5.129.047305925112 still running
at dispatch preparation; one-shot dispatch waits for ALL exact checks to pass.
Production request uses existing windows-stable-production protected review,
reuses exact owner47305925080 bytes. No new build, no bypass and no customer
stable marker edited manually. Publication and owner audible acceptance pending.

W216 final release checkpoint:ALL final-source gates SUCCESS:
CI47305925105,integration47305925121(600 W15/39 supervisor contracts),
x6447305925242,Yandex5.129.047305925112,Yandex5.130.147305925190,
signed owner47305925080. Local259 JS + signed-package verification PASS.
One-shot dispatch47306508291 SUCCESS. Actual protected promotion47306533234
prepare/reuse/byte-identity verification SUCCESS; stage144951319490 WAITING
for existing windows-stable-production GitHub review. Exact owner bytes reused;
DO NOT rebuild,redispatch or bypass review.
Review URL:https://github.com/manufact-test/nomusic/actions/runs/47306533234
After review observe SAME run publication + public HTTPS fullEXE/P256 checks
and canonical stable marker0.24.90/37. Until then public stable remains0.24.89/36.
Then owner checks background autoNext/metadata-vs-sound,pause/seek and VPN.
No actual audible acceptance claimed. Additional owner reproduction not required
to finish this prepared release.
