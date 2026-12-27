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
track and NATIVE_CONNECTED/UNKNOWN, plus a confirmed current-track catalog result
none/requested/reviewed/pending (no published CELIKOM version). Never infer absence
from checking/error/approved or another track. Do not modify source proof, native,
audio, auth, contribution panels, other labels, colors, layout, updater or server.
The verified CELIKOM/legacy availability branches remain exactly unchanged.

Regression exercises the real BridgeServer HTTP heartbeat path, whose snapshot
is NATIVE_CONNECTED/UNKNOWN/PLAYING, then the exact helper used by CompactPopup.
22 new cases cover four no-version states, available/failed/unconfirmed reads,
wrong track, stale/closed/disabled/mapping/recovery/error/replacement/pause/stop.
Existing690 tests and39 Supervisor retained. Release102/49 through exact owner
bytes and existing protected publication. Record checks/artifact evidence below.
