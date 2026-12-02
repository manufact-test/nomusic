# CELIKOM — owner-reviewed pending music batch

Date: 2026-12-02  
Repository: `manufact-test/nomusic`, branch: `main`

## Actual import result — SUCCESS

- **77/77 MP3 candidates imported into CELIKOM** as pending, inactive replacements.
- GitHub Actions run: `46895624569` — success.
- Request commit: `6743eb0cbda2264372689fc1e8ba40b0034644c8`.
- Logical batch: `5`; ledger batch: `7`.
- Replacement IDs: `2212–2288`.
- Audio bytes stored and verified: `581,232,107`.
- Live post-import verification: `LIVE_PENDING_VERIFIED`, 77/77 records and files verified, zero issues.
- **Approved: 0. Active: 0. Rights confirmed by import: false.** Owner must review and approve in CELIKOM admin.

## Import source and validation

- 77 candidates were extracted from four existing immutable GitHub Actions artifacts; no new provider searches or source downloads were run.
- Each artifact ZIP CRC and each source member size/SHA-256 were checked.
- All 77 MP3s passed CELIKOM's `Mp3Inspector`, MIME and duration checks.
- Track `24769676` contained 626 zero-padding bytes between its ID3v2 tag and first MPEG frame. The importer removed only that zero padding, retained the encoded audio frames and ID3 metadata, and pinned the normalized file size/SHA-256 before import.
- CELIKOM dry-run: `DRY_RUN_PASS`, 77 verified files, 77 possible new records, zero writes.
- Import: `PASS`, 77 new pending records, zero approvals and zero active records.
- Live verification: `LIVE_PENDING_VERIFIED`, 77 pending, 77 stored files verified, no issues.
- The batch ledger was updated; owner result is recorded on the server as `owner-ready-77-result-20261202.json`.

## Manual owner file

`docs/music/CELIKOM-MUSIC-MANUAL-TO-OWNER-85-SIMPLE-20261202.csv`

Exactly four columns: `№`, `Track ID`, `Исполнитель`, `Название песни`.

- 28 additional MP3-validated candidates whose direct source URLs returned HTTP 403 from the Floki server.
- 50 records needing manual audio search/recovery.
- 7 records needing artist/title identification.
- Where the saved source data has no artist/title, the simple CSV shows `—`; no metadata was invented.

The full technical queue remains in `docs/music/CELIKOM-MUSIC-MANUAL-TO-OWNER-85-20261202.csv`.

## Pinned source manifest and engine

- Manifest: `docs/music/CELIKOM-MUSIC-READY-77-IMPORT-MANIFEST-20261202.json`.
- Engine: `.github/deploy/celikom-music-ready-77-engine-20261202.sh`.
- The active Floki request now pins the engine commit/blob and invokes `IMPORT_READY_77`; the workflow passes a short-lived GitHub Actions token only for downloading the pinned artifacts.
- The importer leaves all records pending/inactive. Do not approve or activate automatically.

## Next action

Owner reviews the 77 pending replacements in CELIKOM admin. Do not rerun this batch: the batch ledger now contains these 77 track IDs and the importer refuses duplicate batch IDs.
