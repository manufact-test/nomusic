# CELIKOM Extension0.4.118 — private support evidence,26 December2026

Owner authorized complete support diagnostic coverage/privacy work, backend/admin
deployment and a new private owner extension release. Android/Windows implementations
and releases MUST NOT be changed here; no customer/Store publication.

117 identified support source/version correctly but submitted reports did not include
116 native media causality, the durable playback/access journal or stream details.
Song mode rebuilt its report from publicPlaybackState and lost positions/startup/
restore counters even though the full sanitized supportReport was already available.
This was reproduced using the actual worker and popup on synthetic state.

118 uses the same sanitized, frozen snapshot for both support kinds. A clone is used
for song payload budgeting so it cannot mutate the ordinary report. New independent
allowlisted diagnostics.extension schema1 contains capture time, collection coverage,
original/replacement state, buffer/range transport status and ages, bounded media
play/pause/load events with caller FAMILY only (no script names/URLs/stacks), recent
document/local/incident playback history, access outcomes and limited upload progress.
Only numeric track IDs; no device/tab/document IDs, filenames, account data, raw
logs, passwords, OTP, signed URLs, IP/VPN provider, request bodies or audio bytes.
No new passive transmission: collected only on explicit support submission. Existing
local7-day journal retention and UI action dropdown/playback behavior unchanged.

Reports remain <=6500bytes, HTTP body cap16000 unchanged. Histories are trimmed before
current state; explicit truncated flag and coverage are shown in admin with capture
time in Moscow. Retry reuses original snapshot/key/time; events are relative to that
capture, not server creation time. No promise of recovering history outside existing
local rings or proving a VPN provider caused an error.

Backend repeats all validation independently: typed numbers/bools, finite enums,
array/age limits, schema check; arbitrary keys discarded. New PHP class is a required
deployment dependency. Existing report_json stores evidence without SQL migration.
New extension evidence is omitted from ALL customer thread responses, including song
reports. Existing legacy song fields retained. Owner/moderator-only admin JSON export,
same-origin, no-store, nosniff, sandbox/default-src-none; escaped admin rendering.
Evidence not included in support email. Submitted client metadata is NEVER authority.
Existing customer Bearer sessions/account isolation, admin auth/roles/CSRF/rate limits
retained; no public diagnostic URL or new auth grant. Privileged server/DB operators
can access stored records; no claim of absolute secrecy from the user's own browser.

Validation: new actual-worker coverage, shared song/general snapshot tests, hostile
nested-value removal, array/size limits, real client→PHP normalized roundtrip and
disposable MySQL persistence/download/RBAC/customer privacy tests. Native support
browser check added to existing scoped regression with explicit Chrome path; never
spend this task repairing ambient virtual Chrome. Release/deploy receipts pending.

Only selected support PHP files may be deployed. Preserve all unrelated live code,
server config/.env/bootstrap and shared main changes; no production DB queries,
test customers, emails or historical rewrite. Use existing protected maintenance
gateway after verifying the previous operator's request has completed; compare live
preimage hashes, root-private code backups/rollback and graceful FPM reload.
