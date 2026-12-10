# Extension 0.4.101 — access recovery after idle/pause

10 December 2026. Scope: extension only; no server authorization, Android,
Windows, playback decoder or customer/store publication changes.

Owner 0.4.100 diagnostic (`20261210-114538`): pause at 10:38:36 UTC,
`restore:api_access_denied` at 10:58:42, `CELIKOM stopped` at 11:14:42.
Resume at 11:45 leaves enabled=false/STOPPED although the bridge is healthy,
controller present and recent account/entitlement requests return HTTP 200.
The earlier failing auth requests were evicted: the exact reason for the
later persisted disable is NOT established by this export. The 200 status
alone does not prove that entitlement.allowed was true.

Reproduced two client defects before editing: a token rejected by resolve
AFTER successful auth/me/entitlement becomes a permanent track block; a token
rejected by entitlement AFTER successful auth/me propagates invalid_session
and can disable Start. Access tokens expire/rotate; successful preceding GETs
do not guarantee that the following request still has an accepted token.

Fix: dedicated read-only access recovery, at most one refresh and repeat.
The existing refresh single-flight/latest-token guard is reused. Entitlement
and resolve must pass again with the accepted token; logout/session changes,
transport resets and genuine denial still fail closed. No offline grant,
no longer lease, no replay of activation/support/upload/analytics POSTs.
Parallel initial auth/me + entitlement checks remain. No decoder changes.

Private full diagnostics now retain 32 allowlisted access/refresh decisions
for seven days in device-local storage, across worker sleep/restart. Only
at/state/reason codes; no email, tokens, URLs or server bodies. Ordinary UI
snapshots do not expose this journal. Storage errors never fail playback.

Validation: both new recovery regressions fail on 0.4.100 and pass after fix.
540 extension tests pass, including concurrent recovery, final repeated 401,
revoked refresh, entitlement/403 denial, POST non-replay and private persisted
disable reason. Build/manifest/security pass. Native owner listening remains
required: long pause + VPN changes + resume without pressing Start, then
export diagnostics if it stops. Private delivery evidence follows after
independent trusted ZIP/HTTPS verification. No Chrome Store submission.
