# W231 — ordinary original caption, Windows0.24.102/49

Owner confirmed101 still lacks original caption; actual production52148124173
SUCCESS. W230 restored99 but did not solve this runtime mismatch. Never treat
publication or restored source identity as proof of the required visible behavior.

Root cause proven from current code: host.cjs only emits ACTIVE_REPLACEMENT when
the decoder matches, otherwise UNKNOWN. It never emits NATIVE_ORIGINAL_SOURCE_VERIFIED.
The renderer reports NATIVE_CONNECTED for an ordinary original. Bridge correctly
retains UNKNOWN source evidence; the old UI predicate demanded an unreachable
original verification status. Deleting the moderation fallback exposed its blank.

Scope: add a caption-only fallback to the EXISTING "Играет оригинал" branch.
Require a fresh, enabled, available, PLAYING native snapshot with valid current
track and NATIVE_CONNECTED/UNKNOWN, plus a confirmed current-track catalog result (including remembered catalog state)
none/requested/reviewed/pending (no published CELIKOM version). Never infer absence
from checking/error/approved or another track. Do not modify source proof, native,
audio, auth, contribution panels, other labels, colors, layout, updater or server.
The verified CELIKOM/legacy availability branches remain exactly unchanged.

Regression exercises the real BridgeServer HTTP heartbeat path, whose snapshot
is NATIVE_CONNECTED/UNKNOWN/PLAYING, then the exact helper used by CompactPopup.
23 new cases cover four no-version states, available/failed/unconfirmed reads,
wrong track, stale/closed/disabled/mapping/recovery/error/replacement/pause/stop.
Existing690 tests and39 Supervisor retained. Release102/49 through exact owner
bytes and existing protected publication. Record checks/artifact evidence below.

## Final candidate — ordinary original plus cached return

The final caption uses confirmed current-track catalog state, including the
existing account-scoped memory. It does NOT depend on the separate contribution
submit-read flag. Unknown/error/checking/approved, another track, unavailable/stale/
paused/stopped/recovering/mapping/replacement cannot activate the fallback.
Existing original wording, decoder proof, diagnostic source and colors remain
unchanged. No native/audio/auth/updater/server or button behavior changed.

- Final owner source29d73b6d635ebc7f70ea6d553286c4c9c91a13fc, Windows tree
  3ba776fb68c6de754737edb78477b32b1f1c3d8c.
- Corrected test source e5a1f185c0aafba468dd9c434f5536057ac83d75, Program blob
  f4d737b48086a1269d499d16d00eac818991db78. Its only difference from the owner
  source is the fixture's call to the existing BindAccount API; all production
  Windows blobs are identical. Earlier test compilation errors were corrected
  before promotion; initial source files are not successful runtime evidence.
- 713 Windows tests PASS (690 existing +23 original/cached/negative cases),
  39 Supervisor PASS. Actual BridgeServer HTTP heartbeat fixture yields
  NATIVE_CONNECTED/UNKNOWN/PLAYING, matching current host output.
- Successful final CI52153120458, W9852153120409, x6452153120366,
  exact Yandex5.12952153120392/5.130.152153120554/5.13252153120395/
  5.133.252153120404. Publisher safety52151991471 reused only after proving
  identical full .github/scripts subtree, workflow recipe and customer contract.
- Signed owner52153065168 SUCCESS,102/49 revision2. Only final revision2
  may be promoted. Revision1 production52152801766 was cancelled while still
  awaiting approval; it was never handed to the owner or published. Cancelling
  it also released the Windows concurrency group for the final x64 check.
- Transfer artifact17993297635, outer SHA256
  fd04b2086c8f6344bd9658b2ef40ae60216fb94d1d3f130a67f0876505d05370.
- Independently downloaded final artifact: outer digest, exact six feed files,
  both P256 signatures with pinned public DER
  46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95,
  PE0.24.102.0 and complete85,179,927-byte installer verified.
  EXE SHA2569ffc22dfcc5bec0571a2cfd2f5f6770e310550451d644186d7ea836b2361b61b.
- Native host9be7bff0e648e690af12c2de1d48935a0c08d1af41ca4c122844ba88cd022cd0,
  renderer8a245e7d2e23e2aa227a883624e60c283af1c640ee92c7caa43f84e7c64debff
  exactly unchanged.
- Final one-shot request52153680939 SUCCESS. It validates production-byte
  identity and the exact fixed test blob, check recipes/source, owner artifacts,
  release machinery, then reuses owner52153065168 without another build.
- Actual final protected production run [52154022568](https://github.com/manufact-test/nomusic/actions/runs/52154022568).
  Final protected environment state is recorded below after preparation.

No runtime UI success is claimed before the owner tests ordinary original,
cached-return original and CELIKOM playback after installing the final102.
Never approve a release on the owner's behalf, rebuild, dispatch again, or give
an alternate installer. After owner approval continue THIS final run through
stage and public HTTPS/full installer verification, then ordinary101->102.

## Observed final approval boundary

Prepare161271387310 SUCCESS, stage161271606620 WAITING. GitHub explicitly
lists windows-stable-production in pending_deployments. Owner final action:
**Review deployments → Approve and deploy** on actual run52154022568.
No approval was submitted on the owner's behalf. Public102 is not yet claimed.
