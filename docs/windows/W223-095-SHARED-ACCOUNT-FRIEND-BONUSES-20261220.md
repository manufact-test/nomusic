# W223 — Windows0.24.95 shared account bonus display,20December2026

Owner requested review of newly visible referral code infrastructure, then
explicitly authorized the Windows update and release before payment activation.
Baseline public/owner accepted0.24.94/41. Candidate0.24.95/42.

Windows previously read only the song fields and registration count. Referral
feature enablement exposed existing create/copy actions; it did not implement
the friend balance display. Compact benefits now consumes optional friend_rewards
and combined fields from the same authenticated /rewards endpoint as extension.
Separate earned/current-month/carry rows for songs and friends, with total/cap40.
No multiplying counts by the current policy: historical amounts come from server.
Legacy missing friend fields show unknown/unavailable, not a made-up zero.
Malformed counts, balances, category caps or combined totals retain the previous
confirmed account display via existing error handling. Account reset clears all
three text blocks; existing account epoch rejects late responses after logout.
Each label measures wrapped text height using the actual account content width,
and the accordion reserves that same height. Referral generation/copy remain
explicit user actions. Reset also re-enables the code action after account change
while code creation is pending; a stale response cannot leave the new account
button disabled. Removed obsolete unconditional payment-unavailable text.

No provider/checkout activation or entitlement/audio/native/restart changes.
Payment application is owned by shared backend; this UI reports server balances.
Current provider acceptance/redemption remain pending the separate payment work.
No production users, invitations, payments, credits or financial settings created.
Customer-stable approval metadata remains0.24.94 until verified publication.

Validation: nine new presentation assertions cover separate balances, historical
rate changes, zero vs absent, row structure, malformed totals/caps/negative values.
Local contract/build checks and exact-source Windows/installer CI recorded below.
Do not claim installed Windows acceptance until owner checks the released update.
