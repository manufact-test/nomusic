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
