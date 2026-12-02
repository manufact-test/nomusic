# CELIKOM — DB-only read-only gate result

Date: 2026-12-02  
Workflow run: [46869268396](https://github.com/manufact-test/nomusic/actions/runs/46869268396)  
Database: `celikom_cutover_20261124`

## Result

- Candidates checked: **98**
- DB clear: **98**
- Blocked: **0**
- Exact audio SHA matches in CELIKOM: **0**
- Duplicate SHA groups inside the 98 candidates: **0**
- ID/name conflicts in tracks, requests, tombstones, exceptions, batch history and remaining ledger: **0**

The scan used only the current candidate manifest and read-only database/ledger snapshots. It did not call Yandex or any music provider, download audio, or write to the database or ledgers.

Current database snapshot:
- tracks: 2194
- track_requests: 56
- tombstones: 8
- audio_assets indexed: 2197
- exception entries: 2165
- batch IDs indexed: 536
- remaining-ledger IDs indexed: 0

## Important limitation

This proves only that the 98 candidate IDs, artist/title pairs and audio hashes do not conflict with the current CELIKOM database snapshot. It does **not** prove that the candidate Yandex IDs resolve to those exact songs. Live Yandex ID/metadata verification was not performed because the earlier Yandex endpoint returned HTTP 451.

Therefore:
- AUDIO_READY: 98
- Production IMPORTABLE: 0
- Production DB writes/imports: none
