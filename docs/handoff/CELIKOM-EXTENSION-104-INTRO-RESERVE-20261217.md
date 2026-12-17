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

## Verified private owner delivery

- Exact source `d30505ac246736cea094acfee0f8d5273a7d1939`.
- Floki build `49906043376`, job `153805985632`: SUCCESS. All 563 tests,
  build/manifest/security, checksum/origin/private spool and actual Chromium
  decoded-media regression passed. No Chrome/runner repair was made.
- Old-runtime regressions: four failed and one was cancelled as noncompleting
  against 0.4.103; all targeted cases pass here.
- Independent trusted private-spool verification `49906341102`, job
  `153807058693`: SUCCESS before owner approval.
- Owner-channel approval `825d085c153125f7168178a8ad9964c84e2f35ce`.
- Trusted delivery `50008424170`, job `154151599478`: SUCCESS.
  Receipt `owner-only / https_verified=true`; versioned/latest anonymous 401
  and authorized 200 downloads verified with full bytes/SHA256.
- Delivery receipt: 17 December 2026 08:16:58 UTC / 11:16:58 Moscow.
- ZIP 2,516,422 bytes; SHA256
  `9a06138c5863990b12f275f80f52e85a605fb2a4f505694b295ca8c63a54d806`.
- Owner download:
  https://celikom.com/downloads/extension/celikom-extension-0.4.104.zip
- This is a private owner candidate. `public_stable` remains null; no customer
  or Chrome Web Store publication. Owner real Yandex/VPN listening is pending.
- Replace files in the existing unpacked-extension folder, reload extension
  and Yandex tab once; preserve the installation/local session.
