# Extension 0.4.101 — audio body stall audit, 16 December 2026

Owner export `Вставленный текст(20261216-192804).txt`, installed 0.4.101.
This document records diagnosis only; no new runtime/build/customer release.

Observed one incident in the current document at 19:27:43 UTC: enabled=true,
bridge/controller healthy, confident track 132465315, zero replacement activations.
Resolve/account/entitlement requests returned 200; access history contains
successful refresh rotations, no disabled/denied entries. This is different
from the 0.4.100 persisted Stop. A 200 alone does not establish entitlement,
but this attempt reached the authorized audio response and decoder preparation.

The decoder had [0,1.593469] seconds buffered, then sought to 16.312999 seconds.
The next signed range at offset 65536 had HTTP 206 headers but remained in
body phase at the 10.01-second mid-song alignment deadline. No decoder error
was recorded; the original stayed unguarded. `receivedBytes=65536` counts only
completed appended ranges: it DOES NOT prove that zero partial bytes of the
next body reached the browser. The export contains no partial-body timings.

Runtime extension/server sources in current main are unchanged from e36b87fe.
Live read-only audit run 49885531578/job 153732327493, SUCCESS:
- AudioController, Response, AudioAccessService and ByteRange match baseline blobs.
- Live Application.php and TrackUploadStatusService.php equal the baseline
  after removing exactly the two documented status-only insertions deployed
  by 9a7c8fad6. No unrelated code change was found in these files.
- Same affected approved MP3: 7,124,158 bytes / 178,103 ms. All 16 signed 206
  range checks (64/512 KiB, offsets 0/65536, two rounds, loopback/public DNS)
  completed with exact length/Content-Range/ETag and matching storage SHA256.
  Total times 74.75–181.59 ms. No present load/memory/disk exhaustion or
  configured rate throttling was found. No config, account/session/trial,
  catalogue, audio asset or application write was performed by the probes.

Limits: both routes originated on the same VPS. This does not test the owner's
ISP/VPN/browser path or rule out an earlier transient server/network failure.
Read-only incident-log audit run 49885889024/job 153733624486, SUCCESS, found
no retained API transfer records for 19:26–19:29 UTC; live configuration disables
access logs on relevant protected routes. No logging/configuration was changed.
Consequently there is no proof that the incident's second range reached the
browser, nor evidence attributing the stall to the Android status deployment.
Windows behavior cannot be diagnosed from this extension-only export.

Owner comparison received: 111.txt = without VPN; 222.txt = with VPN.
Both exports are cumulative snapshots of the same document. Old incidents
appear in both; they must not be counted again as new VPN failures.

- 111: five activations, 313–482 ms preparation; final replacement active,
  no access disable/current replacement error. The same 132465315 MP3 starts
  with source-ready 328 ms and no automatic catch-up seeks in its retained
  incident context. Explicit owner seeks are separate.
- 222: four additional activations; source-ready 897–2899 ms. Two new starts
  of 132465315 join at 1.232/0.628 s. Both hit waiting/buffering around 1.5 s
  of replacement audio. Generation 39 automatically seeks twice after the
  underrun; generation 43 uses rate correction and then an automatic seek.
  These stalls and corrections explain audible pauses/catch-up. No auth
  denial or persisted Stop is present; final replacement is active.
- New guard track-unknown releases are immediately followed by different
  track IDs/resource revisions. They do not prove a false release while
  the owner remains on the same song. Do not weaken track-binding protection
  on this evidence or call every guard-release incident a crash.
- Code inspection: pumpRemote appends a first 64 KiB, then waits for each
  entire verified 512 KiB body before appending. The first chunk of this MP3
  provides about 1.59 s. Activation checks decoder readiness/alignment but
  has no explicit minimum forward-buffer reserve. Higher delivery latency
  exposes the existing startup-buffer weakness; clock correction then
  seeks/rate-adjusts after starvation. This is a concrete client behavior,
  not proof that the VPN service is faulty or that Android changed playback.
- Why delivery latency changed this evening is not established by these
  files. Earlier same-day network timings were not supplied. Both server
  routes previously tested still originated on the VPS, not the owner PC.
- Next focused work: reproduce startup starvation/catch-up under delayed
  range bodies; prepare a bounded startup buffer/alignment fix and partial
  range-progress diagnostics without altering auth or track identity.
  No additional owner comparison is needed to establish this symptom.
  No runtime edit/new package has been made in this comparison.
