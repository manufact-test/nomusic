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

## Follow-up after owner's second code request —18:44 Moscow

Read-only audit995c3eace9606330a2a3683961f65beedfecfa33,
run50645583247 job156275316571 PASS. Owner clarified this is a fresh disposable
Proton test mailbox, no visible restriction, only Proton internal mail received.
Do NOT assert new accounts are inherently restricted. Official Proton signup
documentation says new mailboxes may send/receive immediately.

Latest verification_sent_at15:41:58UTC, expires15:51:58UTC. New Brevo request
15:41:58UTC got the identical Proton4214.6.0 deferred reply15:42:01UTC.
Four provider events = two distinct requests and two deferrals, no delivery.
At15:43:59UTC both messages still lack delivery confirmation.
Brevo sender domain GET200: verified=true, authenticated=true, brevo_code and
dmarc_record statuses=true. Configured sender GET200: found=true, active=true.
Today's account aggregate GET200: requests2, delivered0, blocked0, invalid0,
hardBounces0, softBounces0, spamReports0. There are NO other messages today to use
as a control; do not claim other recipients/Proton users work from these counts.
These checks rule out a disabled sender/unverified-domain configuration, not
every possible sender reputation or recipient-provider policy cause.

No new sends or account/runtime edits were made by the agent. More code requests
do not by themselves resolve repeated recipient-provider deferral.
A concrete Proton support message was prepared in chat using the owner-supplied
recipient address and these timestamps/SMTP reply; explicit sending approval was
requested and remains pending. Do not send externally without that approval.
No support message sent at this checkpoint, and mail delivery is NOT resolved.

Queued UI item3: closing/reopening popup during registration loses current form/
step while user copies invitation code. Preserve the step plus non-secret draft
email/invitation input across popup close; do not persist a plaintext password.
Owner explicitly deferred all three UI corrections until later main tasks.

## Proton support submission completed —20 December2026

Owner explicitly approved the reviewed support request with Да, отправляй.
Agent submitted it through the official https://proton.me/support/contact form,
topic Email delivery and Spam. Contact reply address and Proton account field
used the same privately supplied disposable recipient; do not copy it to Git.
The submitted English translation faithfully describes the two UTC send times,
Proton4214.6.0 response and verified/authenticated domain plus active sender.
No OTPs, passwords, API keys, raw mail contents or unrelated users were shared.
Browser marked Brave (owner's registration browser); unknown OS/version not
invented. No login, account changes, extra mail sends or CAPTCHA interaction.

Observed live confirmation after submission:
Thank you! / Your message has been sent.
Success page preserved in the cloud browser for owner review. No ticket number
was displayed. Do not claim a case ID, inbox acknowledgment, support reply, or
delivery resolution. Await the actual Proton response on the agreed contact.
UI corrections remain deferred; extension release stays0.4.111.

## First message delivery confirmed —19:06 Moscow audit

Owner supplied a screenshot of the first arriving CELIKOM message and asked which
send it belonged to. No OTP from the screenshot was copied, compared, transmitted
or stored, and no mail body/provider content endpoint was retrieved.

Read-only audit3e591ecba6560b7f48ff27a9c901e306337d7a9f,
run50647957966 job156282746846 PASS. Provider metadata contains exactly TWO
distinct requests today for this recipient, not three:
- First request15:24:47UTC /18:24:47Moscow. Matching message group now has a
  delivered event16:03:02UTC /19:03:02Moscow, about38minutes after acceptance,
  plus an opened event. Do not equate an open-tracking event with human reading.
- Second request15:41:58UTC /18:41:58Moscow remains deferred in the observed log;
  no delivered event for it as of16:06:06UTC /19:06:06Moscow.

Thus the screenshot's arriving message corresponds to the FIRST send. Its
10-minute validity expired before delivery; the later request also replaced its
verification state. Latest second code expiry remains15:51:58UTC /18:51:58Moscow,
so neither delayed original code should be represented as still valid.
No resend, verification attempt, account change or UI/runtime change was made.
One delayed delivery does not establish that the policy/latency problem is fixed.
Proton support case5624374 still awaits a substantive answer.

Owner broadened queued UI item3 to ALL forms/actions, not just registration:
restore active step and non-secret draft data after popup closes while copying/
working elsewhere. Keep corrections paused until owner explicitly resumes work.
