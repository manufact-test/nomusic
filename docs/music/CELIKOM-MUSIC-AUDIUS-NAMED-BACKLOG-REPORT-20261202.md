# CELIKOM — Audius named backlog source check

Date: 2026-12-02  
Scope: 22 named MANUAL_RECOVERY rows / 17 unique artist-title queries.

## Source capability
Audius is an artist-upload music platform with a public read-only API. Its API reference documents:
- GET /tracks/search, including a has_downloads filter to return downloadable tracks.
- GET /tracks/{track_id}/download for original/MP3 downloads.
This could be a relevant source if the artist is the uploader and has explicitly enabled downloads.

## Scan result
- 17 site-restricted exact artist/title searches completed; no indexed exact results.
- Attempted the official public API search route with has_downloads=true for representative exact queries; API endpoint was inaccessible through the current browser route.
- The normal Audius search page was also inaccessible through the current browser route.
- Therefore the source is **BLOCKED / INCOMPLETE**, not proof that the catalogue contains no match.
- No track IDs, direct audio URLs, downloads, or licence checks obtained.

## Decision
Do not repeat the same inaccessible routes. Reopen when a normal API/search route is available. If candidates are found, only count a track as downloadable when the API confirms has_downloads=true and the uploader/rightsholder is verified; downloadable does not automatically mean redistributable. No AUDIO_READY or IMPORTABLE changes.

## Files
- Result CSV: docs/music/CELIKOM-MUSIC-AUDIUS-NAMED-BACKLOG-SCAN-20261202.csv
- Central MANUAL_RECOVERY has Audius fields for all 22 named rows.
