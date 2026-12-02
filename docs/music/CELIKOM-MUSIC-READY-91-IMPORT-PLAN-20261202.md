# CELIKOM — owner batch upload preparation

Date: 2026-12-02  
Repository: `manufact-test/nomusic`, branch: `main`  
Source snapshot: `231fc208bbec27ae04a43456c218bdd8650ac2e1`

## Batch to submit for admin confirmation

- 91 MP3 candidates have direct HTTPS audio URLs, validated size/SHA-256/duration, and the previous CELIKOM DB-only gate is `DB_CLEAR`.
- Upload creates only `pending`, inactive audio replacements. It does not approve, activate, or confirm rights. The owner reviews each entry in the CELIKOM admin.
- Yandex live ID verification remains unavailable; these are deliberately pending candidates for owner moderation, not claims of live-verified Yandex metadata.
- The deployment operation rechecks current database conflicts, downloads each exact pinned URL, validates SHA-256/size/MP3 duration, runs a transaction dry-run, inserts pending records, then verifies every pending replacement in live storage.

Manifest: `docs/music/CELIKOM-MUSIC-READY-91-IMPORT-MANIFEST-20261202.json`.

## Manual owner file

`docs/music/CELIKOM-MUSIC-MANUAL-TO-OWNER-71-20261202.csv` contains:
- 14 validated audio candidates that are currently available only inside existing GitHub Actions artifacts (11 SoundCloud MP3s + 3 Opus-to-MP3 derivatives);
- 50 records needing manual audio search/recovery;
- 7 records needing artist/title identification.

The 15 best-audio ID-review rows are not duplicated in the manual queue: all 15 are included in the 91-row pending-admin batch for owner confirmation.

## Safety boundary

No item is automatically approved or activated. If the operation fails a fresh server-side conflict or binary-integrity check, it must abort without partial batch writes; fix the exact failed rows and retry only those rows.
