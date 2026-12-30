# W228 — Windows0.24.99/46: typography and private support snapshots

Owner authorized both pending items and ordinary signed public release. Preserve
ALL existing UI wording. Main/direct release, exact-source checks and signed owner
artifact verification; protected review is the owner's only publication action.
Never change native/audio, auth, track IDs or updater implementation for this task.

Presentation: one TypographyLabel normalizes short Russian words on label assignment,
including update, account, support and contribution messages. Same text is measured
and drawn. Dynamic comparisons normalize the candidate too to avoid polling churn.
Input TextBoxes/credentials and transport metadata remain untouched. Rights checkbox
caption uses same typography; unbounded update status height prevents clipping.

Support snapshot schemaVersion2 retains actual5.133 hash-form versions in automatic
and manual exports, both decoder visibility flags, current app/vendor update status,
and up to12 older incidents from the existing7-day archive in addition to the64
recent events. Captured UTC identifies a frozen snapshot even on delayed retry.
JSON has no source code, tokens, signed URLs or arbitrary logs/paths. Existing16KB
API body limit is preserved: drop oldest archival/recent context first, then optional
track metadata if necessary, never the user's message or exact track ID.

Frozen SupportSubmission includes the ENTIRE payload. Cache depends on explicit
message/type/category and account binding, not changing live track/state. A retry
reuses exact request_key/body. Editing the request or changing account creates a new
key; late completion cannot erase a newer pending request. Title/artist are copied
from the same current exact playback snapshot; album remains empty when unavailable.

Server expands ONLY schema2's allowlist with bounded version, boolean, enum, progress
and event fields. Legacy normalization is deliberately unchanged, so old.98 retries
across deployment remain identical. Client provenance is self-declared diagnostic
context and grants no permissions. Existing session ownership, admin RBAC, TLS,
redirect refusal, escaping and no-store/nosniff exports stay in place. Owner clarified
that users may inspect their own data; do NOT alter Android/extension/customer API
thread privacy or invent concealment/DRM/attestation. Test cross-account access,
admin export access, forged owner fields, injection/unknown fields and both kinds.

Deploy only server/src/Support/WindowsSupportDiagnostics.php through the existing
Floki maintenance gateway after exact-source general CI; syntax/pure normalization
fixtures, old-file hash lease, rollback and live read-only rendering. No DB migration,
SMTP/user messages or auth changes. Deploy BEFORE publishing.99. Then exact owner
P256/PE/package/native identity checks and existing protected public OTA; site version
labels already follow accepted feed. Record evidence below; do not claim installed
owner acceptance or public success without observation.

## Final verification and server deployment

Final revision2 source dee071b339f2ca6479c4d84032784a7ae32fe853.
All required final-source checks SUCCESS: CI51937747424, integration51937747437
(690W15/39Supervisor), x6451937747406, vendor.12951937747356/.13051937747382/
.13251937747381/.13351937747459. Owner51937747388 SUCCESS. Revision1 owner
51937207768 is superseded and MUST NOT be promoted (layout regression found in CI).
No native/audio/auth/updater implementation change.

Independent downloaded final transfer artifact17908192915, outerSHA256
ff5d684a4c45a9160f356290f42520dc0d4a2c7827ef6643519d1c82fa0fcbee,
inner six-file ZIP2fe5481fe73acc822b83cf1cfbe60c1b1365dfe8eea8898722af86b90388f38a.
Fixed public-key pin, both P256 signatures, manifest pair/lifetime/policy, full EXE
hash/size and PE0.24.99.0 PASS. Package85,175,605bytes SHA256
5aa55e08535d27fac56adb6b3aac0e0165118226aa338eaa27b412b1cb28633e.
Host9be7bff0e648e690af12c2de1d48935a0c08d1af41ca4c122844ba88cd022cd0
and renderer8a245e7d2e23e2aa227a883624e60c283af1c640ee92c7caa43f84e7c64debff
match accepted.98 exactly.

Server deployment51938117322 SUCCESS from ae7c3bba9776f1e3f5f406d30da8cf893c0e0d4d:
only WindowsSupportDiagnostics.php changed, old/new hash lease, syntax, pure schema/
bounds/privacy/legacy fixture and live read-only support rendering/new-field checks
PASS. Existing extension118 service/admin work from the other chat was preserved.
No DB, mail/user messages or authorization mutation. Live anonymous GET /api/v1/support
and /api/v1/support/1 each401; /admin/support/diagnostics?ticket=1 returns303 to login.

Both original pending items are implemented. The client must now go through its
existing windows-stable-production review, reusing ONLY final owner51937747388 bytes.
Dispatcher99 pins all exact-source checks and successful backend deployment, unchanged
Windows tree/release machinery/normalizer and transfer digest. Do not rebuild,
duplicate dispatch or hand out a different/manual installer. After owner approval,
observe SAME publication until public HTTPS/full EXE/signature success, then ordinary
in-app.98->.99. Website labels follow the accepted feed. Actual owner installation,
visual check and a real user support ticket remain to be confirmed after release.

## Existing protected review reached

Dispatcher51938488207 SUCCESS from117440fa70ca41643a855458483c8fea2da081c8.
Actual publication51938543924 is WAITING. Pending-deployments API confirms
windows-stable-production and the owner's existing approval action.
Review URL: https://github.com/manufact-test/nomusic/actions/runs/51938543924
Exact owner51937747388/source dee071b339f2ca6479c4d84032784a7ae32fe853 reused.
Do not rebuild, duplicate dispatch or approve on the owner's behalf. After owner
clicks Approve and deploy, observe THIS SAME run until public HTTPS/full EXE
checks pass and independently verify.99/46/exact5aa55e08... package. Until then
public Windows remains.98; backend schema2 is already live and legacy-safe.
Owner visual/real support-ticket acceptance is not yet claimed. Typography must
be checked AFTER installing.99: the download screen in an installed.98 is still
painted by the older executable. Both requested pending items are implemented;
no additional product wording or audio/authorization/updater change.
