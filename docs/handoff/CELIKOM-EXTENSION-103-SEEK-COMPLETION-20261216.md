# Extension 0.4.103 — seek completion and native-wait recovery

Owner authorized this correction and a new private package on 16 December 2026.
Extension only; no Android, Windows, server/auth, production configuration or
customer/Store publication changes. Previous owner version 0.4.102 is retained.

## Owner evidence

Read the attached 0.4.102 diagnostic `Вставленный текст(20261216-204951).txt`
from the owner's supplied scratch/Library copy; do not put that private export in
Git. It ends enabled/REPLACEMENT_ACTIVE, no startup/replacement/access failure,
seven activations and normal track-change releases. The new persistent journal
is present. All observed media ranges use attempt 1; the final file is complete.

Observed last start of track 132465315: native reset at 20:49:21.336 UTC;
native seeking/readiness 1 at 20:49:22.004; replacement preparation only begins
at 20:49:24.179 and activates at 20:49:24.785. Thus the longer initial wait
precedes replacement preparation. New buffer reserve contributes to preparation,
but is not the whole 2–3-second native loading interval.

At 20:49:29.459 UTC the native player seeks to 60 seconds. Replacement decoding
is ready at 20:49:29.461, but remains paused while native seeking persists.
The owner makes additional seeks around 20:49:35.766 and 20:49:36.357; native
readiness returns around 20:49:36.394. This is roughly seven seconds of native
seek waiting across those actions, not a measured seven-second media-body timeout.
The export does not identify why Yandex itself was slow to load/seek.

A separate extension defect is proven: seeking and seeked both mapped to SEEK.
MAIN paused replacement on both events, and the isolated sync forced a new
seek for 42–53 ms of ordinary master advance on completion. Controlled replay
reproduces assignments 14.000 then 14.042 for a single seek. The same defect
exists before 0.4.102; it is not introduced by the new range-buffer reserve.

## Correction

- Deduplicate completion when its native target remains within the existing
  350-ms synchronization tolerance of the issued seek. Still honor a genuinely
  new seek and ordinary large drift; do not repeatedly seek a pending decoder.
- MAIN pauses on actual seeking and Pause, not the seeked completion event.
- A confidently matched, duration-validated paused beginning may prepare during
  native metadata-ready initial seeking. No new guard/admission before native
  readiness; existing handoff rules and bounded intro reservation remain.
- After 1.5 seconds of active native seek waiting, release only the old token's
  original mute and keep the replacement decoder/buffer paused. Use a fresh
  generation/token for reentry. Once the same native resource is ready, recheck
  buffer/alignment and acquire a fresh guard with the retained decoder.
  A changed resource revision cancels the old operation. Stop, manual Original,
  denial, signed expiry and source changes continue to cancel retained recovery.
- Retain `master-seek-wait` / `master-seek-ready` checkpoints in the local journal.
  Resume timing marks the retained decoder instead of presenting it as a new
  download. No extra server logging or account/session/auth-policy changes.

**Limit:** releasing our mute cannot make an unbuffered Yandex original produce
sound. This correction bounds our guard wait and avoids repeated decoder seeks;
it does not independently advance audio while the authoritative native timeline
is frozen, change native currentTime, or claim to fix a Yandex/network outage.

## Verification

558 extension tests pass locally, including packaged MAIN/isolated integration
with actual token release/reacquisition and retained decoder. Four selected
regressions fail on 0.4.102 and pass here. Build, manifest and security pass.
Real owner listening/seek acceptance remains pending. Private delivery checks
and identity will be appended after trusted verification.
