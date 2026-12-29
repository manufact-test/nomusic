# CELIKOM Extension0.4.121 — hide upload Track ID,29 December2026

## Private owner0.4.121 delivered —29 December2026

ZIP: https://celikom.com/downloads/extension/celikom-extension-0.4.121.zip
Sourcef6886ca5a42d7217ac18fd65ca5ced7bf6a3e910; build52584193607 attempt1.
2529815bytes; SHA256 cb7b8b83e2b666e6619a07d2ff907a76e5001aa15c3e4310e111531a9a0aeb68.
Protected spool + exact ZIP hidden label/input/global display:none/JS-binding
verification52584464147 / job162709607696 PASS.
Owner approval/delivery commit2a24361ed165a95a87b6a0ba0345fef5c7f676f0.
Delivery52584830350 / job162710878885 SUCCESS: exact trusted source/approval/spool/
owner receipt, authorized versioned/latest HTTPS200 exact size/SHA256 and anonymous401.
public_stable remainsnull; no Store/customer release. Owner acceptance pending.

Complete regression52584193382 / job162708678228 SUCCESS on exact source:
603 extension tests, package/manifest/security, private PHP support/API roundtrip,
native Chrome scroll/no ResizeObserver loop, decoded media/transition, promo/work
recovery and real upload/support form behavior. No new label-only tests or weakened
gates. Artifact-run's separate ambient native step52584193607 was still running when
delivery was verified; it is NOT claimed passed. No virtual Chrome repair performed.

Runtime UI diff is ONLY hidden on the existing Track ID label and readonly input.
Existing !important global hidden rule removes both boxes/margins from the grid.
Popup JS writes/retains ID for entry/recovery/draft and submission still pins/checks
exact song identity. Other wording, status labels, CSS, behaviors, auth, audio,
server/admin, other clients and permissions untouched; core ONLY version bump.
No executor/local browser/production DB access needed. Preserve original dropdown.
README points to this authoritative receipt to avoid a doc-only duplicate build.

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
Private owner121 release through existing celikom.com route completed; receipts above.
