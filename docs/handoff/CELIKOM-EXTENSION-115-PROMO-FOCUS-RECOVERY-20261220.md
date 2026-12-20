# Extension0.4.115 — independent promo work and actual-login feedback

Owner rejected0.4.114 green welcome on routine popup reopen and reported promo
return still went to the main account view. ORIGINAL action dropdown stays;
no standalone window, sidebar, new permissions or change to audio/server clients.

1. Generic auth view('signed') now clears feedback. Only successful interactive
login or email verification shows neutral Start welcome. Passive signed-in status
and local-session restore do not display a welcome. No trial eligibility promise.
2. Promo owns a separate session-only draft and restores directly when signed in.
It no longer waits for generic initial song status/support readiness, and generic
work manager no longer writes/restores the promo input. User focus in the promo
input counts as deliberate work even if empty (going to fetch a code); just opening
an empty disclosure without entering its input does not save. Save partial code,
open promo/account and inner scroll. Read racing new typing cannot replace input.
No automatic redeem or new account requests. Success/logout clear saved and in-memory
snapshot so a subsequent login cannot resurrect it. Password/form/File mechanisms
from114 are otherwise unchanged; no new OS/browser surface or persisted secret.

Validation reuses existing real-Chrome upload-recovery runner, adding actual DOM
promo controller recreation with partial/focused-empty field, account parent return,
no redeem calls, and no welcome on ordinary startup. Unit tests cover same cases,
late draft read, success/logout and untouched empty disclosure. The old CDP lifecycle
driver repeatedly timed out at its first Runtime.evaluate before exercising any
form in112–114; replace it with targeted working DOM regression, do not report the
old full installed lifecycle/File check as passed. Existing File lifecycle acceptance
gap from114 remains historical; do not broaden this task into virtual Chrome work.

Private owner delivery receipt and final test results follow after execution.
No Android/Windows/server auth/mail, customer or Store publication changes.
