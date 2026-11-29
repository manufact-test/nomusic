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
Exact PHP, concurrent-user/API/admin rendering and private delivery evidence
will be recorded after execution. Prior MP3/M4A/playback fixes retained.
