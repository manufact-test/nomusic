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
