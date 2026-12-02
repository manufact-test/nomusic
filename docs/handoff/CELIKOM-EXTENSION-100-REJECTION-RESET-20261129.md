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

Verified delivery:

- Initial runtime/API probe: run 46259193280, job 141334719076. Twelve PHP
  policy cases and two-account HTTPS flow passed, including rejection → initial
  state → same-account resubmission, direct audio upload after rejection,
  concurrent dedupe, admin rendering and pending-private boundaries. Only
  probe-owned accounts/records/media/counters/barriers were cleaned.
- The new repeated-moderation test caught the existing single-row review PK.
  Fixed by upserting the latest-review summary while appending every decision
  to audit_log. No migration or deletion of history. Generic CI 46259501888,
  job 141335688877, SUCCESS, including repeated review and both audit reasons.
- Final source d4c6f4d4143d3dda8498cde6987daeabb2d99071. Actual final isolated
  build/review deployment: run 46259532259, job 141335782905, SUCCESS. All 528
  extension tests, production ZIP, manifest and security passed as spool UID
  1001 using existing Node 24. No Chrome/runner/auth/Android/Windows changes.
- Package celikom-extension-0.4.100.zip, 2,508,874 bytes, SHA256
  0d80df04ee874ca8c593a44c6b6185d4497f9d93a5095075b2d973f6dfbe3e30.
- Independent trusted spool validation: run 46259683980, job 141336263355,
  SUCCESS; exact owner-only approval only afterward. Public stable remains null.
- Final runtime hash/receipt/full HTTPS verification: run 46259796735, job
  141336627761, SUCCESS. Versioned/latest: anonymous 401, authorized 200,
  complete size/hash match. Own isolated build directories removed; private
  source backups retained and owned maintenance request cleared to no-op.
- Verified URL: https://celikom.com/downloads/extension/celikom-extension-0.4.100.zip

Owner: reload updated unpacked extension, refresh Yandex once; rejected
proposal should show the ordinary initial display and permit both actions.
Actual installed UI confirmation remains the owner's test. API contract for
other clients was updated; their code was not changed.
