# Extension 0.4.99 — shared contribution states

29 November 2026. Owner candidate; no customer publication.

Problem: the common status response represented audio uploads only, so a
successful proposal looked absent after reopening. Server duplicate protection
was per account; the admin grouped duplicate rows but still counted rows in
navigation. Extension dropped all additional status information.

Changes: additive shared API contract in `docs/api/TRACK-CONTRIBUTION-STATE.md`;
global per-song proposal deduplication with advisory locking; proposal and
audio state/permissions kept separate; admin unique-song counters and audio
progress priority without deleting history. Extension broker, badge and forms
use the contract, update immediately on writes and fence late responses.
Uploading one's own file after a proposal stays available. Android/Windows
implementation, playback engine, auth rules and DB schema are unchanged.

526 extension tests pass locally, including reopen/repeat submit, proposal →
audio moderation, closed proposals, permission matrix and stale-read fencing.
Executed PHP, concurrent-user/API/admin rendering and private delivery evidence
is recorded below. Prior MP3/M4A/playback fixes retained.


Verified execution:

- Candidate PHP lint and 12 policy combinations: run 46254883505, job
  141321161562. Exact four live backend baselines matched before replacement.
- Backend deployment and real HTTPS probe: run 46255376058, job 141322670609.
  Two ordinary verified test accounts/trials; global duplicate proposals and
  reviewed/rejected states; two synchronized independent PHP/DB workers created
  exactly one row and released the per-song lock. Own 7,335,180-byte MP3 upload
  after a proposal became pending; retry stayed idempotent. Admin request-card
  rendering used actual PDO data, one card and correct missing-audio → uploaded
  transition. Pending audio stayed private. Probe-owned accounts, proposal/race
  rows, media, rate counters, barriers and temporary files were cleaned.
- Only TrackUploadStatusService, TrackRequestService, TrackRequestProgress and
  AdminPanel were deployed, after hash guards and lint, preserving file modes
  with private backups/automatic rollback. No auth/schema/Android/Windows change.
- Generic CI exposed old exact-body assertions for pre-trial/HTTP presence.
  Updated those privacy assertions to the five allowed contribution fields while
  retaining session/pre-trial/access boundaries. No production auth change.
- Final build source: 9780132a28157a84695592b0d317b3da260219a9; runtime source
  equals originally deployed 9fcc7151c75177bd01ac01772ea4a3ab6a37eca6 byte-for-byte.
  Actual isolated build run 46255575440, job 141323297944: existing ci01 Node 24,
  spool UID 1001, all 526 tests, ZIP, manifest and security passed. No Chrome or
  runner configuration changes. Earlier unused build directory was removed.
- ZIP: celikom-extension-0.4.99.zip, 2,508,853 bytes, SHA256
  5005c39fc13af65a91fdcacbf65e988d8ddddeab2d0db96bee57c1e433cc362c.
  Spool/HTTPS and final CI evidence follow only after independent verification.


Final verification:

- Generic CI **46255847671**, job **141324157515**, SUCCESS on source
  7356303a1556a7cbaadfd4838d7351172cb67146. Full repository, extension and
  disposable-MySQL/PHP/HTTP/admin checks passed, including global proposal
  behavior and the updated privacy contract. Runtime extension/server source
  is byte-identical to the archived package source 9780132a... (verified diff);
  later changes were test expectations/coverage and maintenance payloads only.
- Trusted private spool verification: run **46255690971**, job **141323665313**,
  SUCCESS; exact owner-only approval only afterward. Public stable stays null.
- Final trusted HTTPS and live backend hash check: run **46255908318**, job
  **141324341317**, SUCCESS. Full versioned/latest downloads: anonymous 401,
  authorized 200, matching size/SHA256; exact owner receipt verified.
- URL: https://celikom.com/downloads/extension/celikom-extension-0.4.99.zip
- Only own isolated build directories were removed. Private backend backups
  retained; owned maintenance request reset to harmless no-op. No auth/session,
  customer-channel, Chrome/container/runner changes and no new schema migration.

For Android/Windows chats: backend is already deployed. Implement the fields,
state-to-label mapping, permissions and refresh/generation rules in
`docs/api/TRACK-CONTRIBUTION-STATE.md`; do not repeat backend deployment or
reimplement moderation. Their client code was intentionally left untouched.
Owner still needs to check the actual installed extension UI; automated and
synthetic HTTP checks are not an owner listening test.
