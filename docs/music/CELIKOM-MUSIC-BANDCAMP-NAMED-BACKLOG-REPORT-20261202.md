# CELIKOM — Bandcamp named backlog source scan

Date: 2026-12-02  
Scope: 22 named MANUAL_RECOVERY rows / 17 unique artist-title queries.  
Source: Bandcamp public artist/album/track pages.

## Results
- 17 unique artist-title queries checked; 22 MANUAL_RECOVERY rows annotated.
- Found one official artist album: Валентин Стрыкало — «Смирись и Расслабься!» (17 tracks).
- Four exact requested songs are present: «Песня Для Девочек», «Рустем», «Все Решено», «Лишь Однажды». These cover 8 MANUAL_RECOVERY rows because two synthetic IDs each refer to four of the same titles.
- 13 other unique queries had no indexed exact Bandcamp listing. The additional Strikalo target «Ты Не Такая» is not on the checked album.
- Checked album and track pages state «all rights reserved». Public pages expose no Buy Digital Album/download option. No audio files or direct audio URLs were acquired.
- This is valuable official metadata evidence, but not a downloadable audio source through the checked public route. Do not scrape streams. Contact the rightsholder for an authorized file and redistribution permission.

## Exact track pages
- «Песня Для Девочек»: https://strikalo.bandcamp.com/track/--3
- «Рустем»: https://strikalo.bandcamp.com/track/--4
- «Все Решено»: https://strikalo.bandcamp.com/track/--5
- «Лишь Однажды»: https://strikalo.bandcamp.com/track/--8
- Album: https://strikalo.bandcamp.com/album/-

## Decision
Bandcamp closed for the current 22-row named backlog as a metadata/catalogue source. No MP3/FLAC downloaded, no AUDIO_READY or IMPORTABLE changes.

## Files
- Result CSV: docs/music/CELIKOM-MUSIC-BANDCAMP-NAMED-BACKLOG-SCAN-20261202.csv
- Central MANUAL_RECOVERY has Bandcamp fields for all 22 named rows.


## Addendum 2026-12-02 — exact duration corroboration

The official Bandcamp album page was re-opened and its full tracklist/durations checked. Four requested tracks have durations matching the already saved target audio duration to under one second:

| Track | Bandcamp duration | Existing target duration | Delta |
|---|---:|---:|---:|
| Лишь Однажды | 2:55 | 175,773 ms | 773 ms |
| Все Решено | 3:11 | 191,413 ms | 413 ms |
| Рустем | 3:36 | 216,160 ms | 160 ms |
| Песня Для Девочек | 4:19 | 259,573 ms | 573 ms |

These four exact artist-page track listings cover 8 MANUAL_RECOVERY rows (two source IDs per title). This is strong metadata/duration corroboration that the existing audio candidates are the same recordings. It is not a SHA-256 or listening comparison. The page shows **all rights reserved** and no public purchase/download control in the current page; no audio was downloaded. The contact route is available at https://strikalo.bandcamp.com/contact.
