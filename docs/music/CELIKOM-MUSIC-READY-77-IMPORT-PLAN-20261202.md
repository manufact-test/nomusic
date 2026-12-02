# CELIKOM — owner-reviewed pending music batch

Date: 2026-12-02  
Repository: `manufact-test/nomusic`, branch: `main`  
Source snapshot: `8aa638734474d2e2fe1f468913b925f0862ad6f8`

## Batch for CELIKOM admin confirmation

- **77 MP3 candidates** are available in existing immutable GitHub Actions artifacts: 63 Hitmos, 11 SoundCloud, 3 Opus-to-MP3 derivatives.
- All 77 passed MP3 format/size/SHA-256/duration validation and the previous CELIKOM DB-only gate (`DB_CLEAR`).
- The deployment downloads the existing artifacts using the short-lived GitHub Actions token, extracts only pinned member paths, rechecks every file SHA-256/size/duration, then performs a transactional dry-run and inserts pending inactive replacements.
- No automatic approval, activation, rights confirmation, or production catalogue activation is performed. The owner confirms entries in CELIKOM admin.

Manifest: `docs/music/CELIKOM-MUSIC-READY-77-IMPORT-MANIFEST-20261202.json`.

## Manual owner file

`docs/music/CELIKOM-MUSIC-MANUAL-TO-OWNER-85-20261202.csv` contains:
- 28 additional validated MP3 candidates whose direct source URLs returned HTTP 403 from the Floki server (9 Hitmos + 19 GitHub-backed files); 15 of these were previously the best-audio ID-review rows;
- 50 records needing manual audio search/recovery;
- 7 records needing artist/title identification.

The 14 artifact-only candidates from the previous 71-row manual file have moved into the 77-row pending-admin batch; they are no longer manual tasks.

## Safety boundary

The importer must abort before database writes if any artifact, member path, size, SHA-256, MP3 duration, current DB duplicate check, or pending-state verification fails. Imported replacements remain `pending`, inactive, and unapproved.
