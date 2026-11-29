# Extension 0.4.100 — reset rejected proposals

29 November 2026. Owner correction to 0.4.99: rejection closes the attempt,
not the song. With no pending/approved audio, rejected proposal history now
returns initial public state (`status/request_status/state=none`, both action
flags true). The rejection message is absent from the extension, including
migration of an already persisted 0.4.99 rejection preview.

A fresh proposal is allowed. The same account reopens its existing row with
fresh metadata/current-attempt timestamp; other accounts can create a fresh
attempt. Per-song locking still prevents multiple open attempts. The single-row review summary follows the latest decision; all past decisions
and reasons remain in the append-only admin audit log. Admin queue representation now follows active and
latest-attempt timestamps, so reopening an older ID does not show a newer
rejected legacy row. Reviewed proposals retain the existing closed behavior;
actual pending/approved audio still takes priority. No schema/auth/playback,
Android or Windows changes.

528 extension tests pass. Server policy/admin resubmission and history tests
were updated; real rejection → reset → reproposal/upload and private delivery
verification follow after execution. API contract: docs/api/TRACK-CONTRIBUTION-STATE.md.
