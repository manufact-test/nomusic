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
541 extension tests pass, including concurrent recovery, final repeated 401,
revoked refresh, entitlement/403 denial, POST non-replay and private persisted
disable reason. Build/manifest/security pass. Native owner listening remains
required: long pause + VPN changes + resume without pressing Start, then
export diagnostics if it stops. Private delivery evidence follows after
independent trusted ZIP/HTTPS verification. No Chrome Store submission.

Verified private owner delivery:
- Exact source e36b87fefb94d84b33ef83beda47abf7568c3f47.
- Final isolated build run 48545368764/job 149147972460: SUCCESS, 541 tests,
  manifest/security and byte-for-byte package digest verified as existing UID1001.
- Independent private-spool verification run 48545604656/job 149148795595:
  SUCCESS before owner approval. Approval commit 801cdec5273c0fef0f7fff384ffe04461177b96f.
- ZIP 2,510,151 bytes, SHA256
  c27a78bddcf959a93334401aad5f607b4810aa45f03cb17fd596fffe8e818911.
- Earlier isolated build a0d7fbd4/48544992917 was superseded before spool approval;
  its directory is cleaned with final delivery. It is not the shipped package.

- Exact-source generic CI 48545310834/job 149147772296: SUCCESS, including
  541 extension tests, repository/PHP/server checks and security.
- Final delivery run 48545764550/job 149149370307: SUCCESS. Trusted receipt
  owner-only/https_verified=true; versioned/latest downloads verified anonymous
  401 and authorized 200 with full size/SHA256. Both own build directories cleaned.
- Verified owner URL:
  https://celikom.com/downloads/extension/celikom-extension-0.4.101.zip
- The separate Extension artifact native-media job 48545310804/149147772132
  failed when its headless Chrome process closed during the media test, with
  a native stack trace. No Chrome/runner repair was attempted. This is not a
  completed listening test; the isolated unit/build/security and exact-source
  generic CI successes above are separate evidence. Owner long-pause/VPN/resume
  acceptance remains pending. public_stable remains null; no Store submission.

## 14 December 2026 — current handoff stop point

The owner is continuing the CELIKOM browser-extension task in a separate chat from Android. Scope remains Chrome/Brave extension 0.4.101 only. The exact owner task and mandatory next-chat waiting instruction are recorded in `CELIKOM-EXTENSION-101-NEXT-CHAT-20261214.md`.

The 0.4.101 package and technical gates are complete; the real owner long-pause → VPN/network change → Play-without-Start acceptance remains unconfirmed. No later owner diagnostic export for 0.4.101 is recorded in this handoff. The next chat must **wait for the owner to specify which diagnostics to run**. Do not autonomously request/export diagnostics, change runtime code, create 0.4.102, rebuild, or publish.

The 0.4.100 evidence and 0.4.101 repair described above remain the current technical baseline. The separate headless-Chrome native-media CI failure is a test-runner/media-test failure, not owner acceptance and not proof of a playback defect. Keep it separate from the 541 passing extension tests and the verified owner package.
