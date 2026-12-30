# A1-405 combined owner: in-flight presence dedup checkpoint (2026-12-14)

Runtime commit: e240dec52d8faa91f814de5f1867c2864708efaa.
JVM/Node/Python regression run: https://github.com/manufact-test/nomusic/actions/runs/49334708633 (PASS).

## Proven bug
NativeCurrentSong.beginVersionStatus() retains NONE/PENDING/APPROVED while versionStatusRefreshing=true. ExitCallsiteWitness previously deduplicated equal-revision presence requests only for versionStatus=="checking". Re-entry during a retained-status refresh could start another HTTP request, advance requestSequence and cause a valid older callback to be discarded as REQUEST_SEQUENCE_CHANGED.

## Minimal fix
Use State.versionStatusRefreshing in the existing same Publisher ID / MediaSession ID / revision / ownerEpoch in-flight guard. Preserve strict requestSequence/ownerEpoch/revision stale guards. NativeCurrentSongTest covers the three retained statuses and action gating; test_a1_405_status_trace_contract.py verifies the runtime guard and callback waiter path.

## Limits
This does not prove a next-track prefetch provenance or solve earlier FileInfo-to-MediaSession Publisher Track ID binding. Unproven prefetch remains unbound; neutral identity-wait label and fail-closed Suggest/Upload remain. No audio, account/passport, package, signer, owner identity or API changes.

## Build intent
One combined owner APK for HONOR 50 UPDATE_EXISTING only. Preserve existing Account/Passport fix; no fresh install, no release, no store publication. This note triggers the already-existing owner build workflow using its required [build-only-a1-405] push marker. The successful Android CI gate does not substitute for HONOR 50 acceptance.
