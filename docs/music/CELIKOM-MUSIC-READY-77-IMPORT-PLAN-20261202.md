# CELIKOM — owner-reviewed pending music batch

Date: 2026-12-02  
Repository: `manufact-test/nomusic`, branch: `main`

## Actual status — NOT imported into CELIKOM admin

- 77 MP3 candidates were extracted from four existing, immutable GitHub Actions artifacts.
- All 77 extracted files passed exact size and SHA-256 checks against the pinned ready manifest.
- A downloadable four-part bundle and a CSV import map were delivered in the ChatGPT conversation:
  - `CELIKOM_READY_77_PART_1.zip` — 26 tracks
  - `CELIKOM_READY_77_PART_2.zip` — 22 tracks
  - `CELIKOM_READY_77_PART_3.zip` — 26 tracks
  - `CELIKOM_READY_77_PART_4_OPUS_DERIVATIVES.zip` — 3 tracks
  - `CELIKOM_READY_77_ADMIN_IMPORT.csv` — ID, artist, title, filename, provider, duration, size and SHA-256
- **These 77 tracks have NOT been inserted into the CELIKOM database and are NOT visible in the admin moderation queue yet.**

## Why automated import did not happen

1. The first server-side attempt used the 91 direct audio URLs. The Floki server received HTTP 403 responses. The operation stopped before the database phase; no rows or assets were written.
2. The 77 candidates were then recovered from existing GitHub Actions artifacts, avoiding provider re-downloads. The current maintenance request channel was not used to transfer authenticated artifact access or the large binary payloads to the server.
3. The Floki request script and workflow were restored to the previous read-only `AUDIT_ONLY` configuration. No pending records were created.

## Manual owner file

`docs/music/CELIKOM-MUSIC-MANUAL-TO-OWNER-85-20261202.csv` contains:
- 28 additional MP3-validated candidates whose direct source URLs returned HTTP 403 from the Floki server;
- 50 records needing manual audio search/recovery;
- 7 records needing artist/title identification.

The 77 artifact-backed tracks are not duplicated in this manual CSV.

## Pinned source manifest

`docs/music/CELIKOM-MUSIC-READY-77-IMPORT-MANIFEST-20261202.json`

Artifact IDs and run IDs are pinned in that manifest. The import engine file is retained for audit/reference only and is not connected to the active read-only request.

## Safety boundary

No automatic approval, activation, rights confirmation or catalogue activation occurred. The current admin upload status is **0 new pending records from this attempt**.
