# Verification email delivery audit —20 December2026

Owner reported missing verification mail during a referral registration from
extension0.4.111. Recipient was supplied privately; do not copy it, OTP, password,
provider key or raw provider response to repository/docs. Scoped audit selects
only that account by recipient digest and emits non-secret status/timestamps;
no verification hash/code values, sessions, tokens or passwords were read.

Protected read-only audit6332e4216c7d677e31cfd92497667a1aae300d4d,
run50644375218 job156271521684 PASS:
- Account created2026-12-20 15:24:46UTC (18:24:46Moscow), unverified.
- Invitation attribution exists. Verification pending; mail transportBrevo READY.
- Verification sent_at15:24:46UTC, expires_at15:34:46UTC (10minutes).
- Provider GET of today's events for only that recipient returned200/two events.
- Brevo request accepted15:24:47UTC; recipient provider deferred15:24:52UTC.
- Last observed event at audit15:32:40UTC is deferred, not delivered.
- Proton reply421 4.6.0: Message deferred for policy reasons related to the
  recipient. Response directs the mailbox owner to Proton Support.
- No proof of inbox delivery or exact internal Proton restriction. Do not blame
  referral registration/extension or declare global mail fixed from this evidence.
- Brevo documentation says deferred messages are retried automatically; acceptance
  by Brevo is not delivery to recipient. A delayed code can expire before receipt.

No sends/resends, account/email/session/auth edits, bypass of verification,
financial grants, production test accounts, or runtime changes were performed.
Read-only PDO transaction ended with rollback; only existing runtime privileges
and server-only provider credential were used. Recipient mailbox itself was not
accessed. Owner asked whether mailbox is new, receives other mail, or shows an
additional confirmation/restriction in Proton. Reply pending.
Official references: https://developers.brevo.com/reference/get-email-event-report
https://help.brevo.com/hc/en-us/articles/209435165-What-are-soft-bounces-and-hard-bounces-in-email
https://proton.me/support/smtp-errors

## Owner's queued UI corrections — record only; do not implement yet

1. Verification green note: start For resend / Для повторной отправки on a new
   line and apply Russian typography so short prepositions do not dangle.
2. Registration invitation-code optional label overlaps its input; lift the
   label/correct spacing. Owner will supply further main tasks before batch fixes.

Extension owner version remains0.4.111; no new ZIP or Store submission for this
read-only investigation. Preserve shared bonus rules and working audio.
