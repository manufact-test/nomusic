# Extension117 / shared support client provenance —24 December2026

Owner authorized backend/admin readiness and extension adoption. Android/Windows
source/binaries MUST NOT be changed here; prepare exact instructions after live
backend deployment. Shared contract: docs/api/SUPPORT-CLIENT-PROVENANCE.md.

Top-level client={platform:extension|windows|android,version:running CELIKOM version}
for both support kinds. Backward compatible with old callers; source is self-declared
context, not authorization. Existing report_json stores metadata; NO SQL migration,
historical rewrite or new permissions. Unknown historical provenance remains
explicitly unknown. Known legacy Windows diagnostic envelope can be identified.
Ordinary extension support_diagnostics now sanitized/retained instead of discarded.
Private general envelope stays out of email/customer thread. Admin ticket list/card
show source/version/type; song label no longer says extension for every application.
Cross-platform song cases cannot merge through content deduplication. Retrying exact
legacy Windows requests still works without rewriting their stored old envelopes.
Version accepts2–4 components (Android100.xx), optional .r revision. Invalid client
metadata rejected400; arbitrary fields discarded; privacy/RBAC unchanged.

Extension117 derives provenance in its existing support broker from actual manifest
version, overriding UI-supplied identity. Playback is unchanged except VERSION.
All prior popup/manual-collapse/45s/diagnostic behavior retained. No server auth/mail,
Android IDs/audio/updater, Windows runtime, Store/customer release edits.

Tests: synthetic disposable MySQL support service/API, metadata matrix, version
validation, client-aware duplicate handling, historical replay, unknown records,
admin rendering, privacy/SMTP/idempotency and extension payload. New scoped CI
exists because unrelated existing Android docs lack terminal newline and fail
repository-wide lint; do not touch Android documents just to green our CI.
Runtime deployment and owner ZIP receipts to be recorded after execution.
