# Delivered0.4.111 — 20 December2026

Private owner URL: https://celikom.com/downloads/extension/celikom-extension-0.4.111.zip
Final tested source6de65a195ac5beb58f736435061c46744e0bc493.
ZIP2519059 bytes; SHA256fc72be50543ee9296d5f09e4502c181773717ffb9c1516fcd2f24036ac6040b9.
Build50637223205 attempt1 job156249090428 PASS:582 extension tests,
manifest/build/security and real decoded MP3/M4A/gain/transition checks.
Full CI50637223168 job156249090136 PASS, including native popup scroll/reflow
with zero ResizeObserver loop error events, disclosure/incident/recovery and
unchanged PHP/MySQL foundation checks. Scroll test uses ordinary Chrome frames;
no errors are hidden or prevented in production.
Independent final spool50637337290 job156249456317 PASS before approval.
Owner approval6db1d71e06d8627a3ec0d54eda409e7acbe1f9fc.
Delivery50637639694 job156250416932 PASS: exact trusted current-owner receipt,
versioned/latest authenticated HTTPS200 byte/hash match, anonymous401.
Independent Work anonymous GET also401. Owner UI acceptance in Brave pending.

Only popup scrollbar scheduling and version metadata changed. No playback waits,
audio/control changes, server/auth/bonus/Windows/Android changes. Owner reports
an earlier version was submitted to Store; this task did not access/publish there.
public_stable remainsnull; only the existing private owner download was updated.
Previous owner0.4.110 remains rollback ZIP. After replacing unpacked files reload
the installed extension; the old saved error entry can be cleared separately.

Completed Windows site-label maintenance50637542504 was observed successful before
replacing the shared maintenance request. Preserve its unrelated changes. Mirror
sync still reports nonzero after fetching reviewed main; release independently
requires reviewed main ancestry, root-owned consumer, exact approval/spool and
HTTPS receipt. No mirror service changes/repair claimed.

## Implementation/test history

# Extension0.4.111 — popup ResizeObserver loop

Owner reported ResizeObserver loop completed with undelivered notifications in
popup/popup.html on Brave and explicitly authorized a small final release fix.
Fresh main checked; no existing fix. initScrollSpacing used queueMicrotask to
change observed account content padding inside a ResizeObserver delivery cycle.
It now coalesces those writes through requestAnimationFrame. Same overflow check,
10px scrollbar gap, no gap when short, and account/disclosure behavior preserved.
No global error suppression, no CSS concealment, no playback delay or audio change.
Only player-core VERSION changes.0.4.110 bonus functionality remains unchanged.

Existing native popup scroll test now captures ResizeObserver error events,
checks zero errors, and exercises repeated content width/disclosure transitions
in addition to all auth screens, scrollbar gap removal and horizontal overflow.
Local Chromium launcher is present but its binary is missing; no environment
repair attempted. Actual native validation must run in existing full CI.

Candidate not delivered yet. Record exact source, CI/native/spool/owner HTTPS
proof below before claiming ready. Previous owner0.4.110 remains rollback ZIP.
No server/Android/Windows or Store/customer publication in this task.


Native test correction: source6d2788b CI50636778457 reached the scroll test but
its virtual-time250ms timer read the previous short-signed layout before the
animation-frame write. Production fix is unchanged. Scroll regression now runs
ordinary rendered Chrome frames via the existing local CDP pattern, bounded
connect/poll/RPC deadlines, screenshot proof and process/profile cleanup.
Do not change runtime scheduling back to satisfy accelerated fixture clocks.
Source6d extension artifact50636778473/native decoded audio and independent spool
50636891729 passed; that preliminary spool is NOT owner-approved.
