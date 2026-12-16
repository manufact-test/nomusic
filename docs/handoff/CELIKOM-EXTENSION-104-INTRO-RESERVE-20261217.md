# Extension 0.4.104 — coherent intro reservation and seek during buffering

17 December 2026. Owner authorized correcting both findings in the supplied
0.4.103 export and issuing a new private owner package. Extension only. No
Android/Windows/server/auth/configuration/customer/Store changes.

## Evidence

Private owner export `Вставленный текст(20261216-210532).txt` is an attached
scratch/Library copy, not a repository fixture. It ends enabled and active,
without current access/replacement errors. Two startup timelines show native
playback unguarded before replacement activation: 21:05:04.356–04.956 UTC and
21:05:10.473–10.759 UTC. This supports the reported rough handoff; it is not a
process crash or proof of a VPN outage. Most guard-lost records accompany actual
track changes and must not be used to weaken track/source ownership checks.

At 21:04:27.781 UTC the owner seeks from about 122 seconds to 15 during forward
buffer preparation. Native readiness drops to 1/seeking; 38 ms later the controller
reports `replacement-buffer-timeout` despite no expired ten-second reserve timer.
This is the controller's erroneous eligibility rejection, not a measured network
stall. The prepared decoder has about 27.8 seconds buffered and was discarded.

## Correction

- Retain the explicit deadline of MAIN's existing fresh-native-resource window.
  Metadata from the next song can precede its resource/play readiness. Previously
  checkBinding extended the fresh resource window, but intro hold/reservation
  still used the older metadata transition +1s deadline. This prematurely exposed
  original audio while replacement was preparing. All paths now use the same
  fixed deadline. A confirmed fresh resource reserved before native play uses
  the equivalent existing window, capped at original transition +2s. Generic
  polls or repeated preparation requests cannot renew it; ordinary initial
  admission remains +1s and unresolved starts keep the ordinary fail-open path.
- Native seek/readiness changes during forward reserve yield preparation rather
  than throwing a false buffer timeout. Keep the same decoder, verified bytes,
  operation and access grant; wait for fresh native readiness, then recompute
  reserve and alignment at the latest requested position. Actual reserve timeout,
  cancelled track/resource, Stop/Original, denial and signed expiry retain their
  existing failure paths. A new user seek invalidates cached reserve/alignment.
- Four-second forward reserve, same-range body-progress recovery, persisted
  journal and 0.4.103 deduplicated seek/native-wait recovery remain intact.

## Validation / delivery

563 extension tests pass locally, including fresh-resource reservation before
and after native play, nonrenewable deadline, reserve yielding on native seek
and one-operation automatic resumption. Targeted old-runtime regressions fail
or cannot complete on 0.4.103. Build, manifest and security pass. Actual owner
listening remains pending. Private source/build/HTTPS evidence follows below.

A separate near-end `Replacement ended before original` record for 105929447
is retained as a follow-up observation; it is not the reported beginning-of-song
handoff and was not silently folded into this two-fix release.
