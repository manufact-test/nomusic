# CELIKOM Extension0.4.121 — hide upload Track ID,29 December2026

Owner requested ONLY hiding the upload-form Track ID label and readonly input,
without deleting the ID, leaving a gap, or changing other text/behavior.

Exactly two runtime HTML attributes added: hidden on label[for=upload-track] and
input[data-upload-track]. Nodes/IDs/readonly/required remain; existing JS still sets
the exact pinned current-track value during normal entry, upload recovery and draft
restore. Backend submission identity/validation is unchanged. Existing global
[hidden]{display:none!important} removes both grid items from layout, including
their margins; no spacer/CSS rules/new copy introduced.

No changes to upload/Suggest descriptions, status wording, green results, disabled
buttons, form workflow, diagnostics, auth, audio, server/API/admin, Android/Windows,
permissions, popup surface or Store/customer publication. Core ONLY version bump.
No new low-impact tests; run existing extension/package/native regressions.
Private owner121 release through existing celikom.com route. Receipts pending.
