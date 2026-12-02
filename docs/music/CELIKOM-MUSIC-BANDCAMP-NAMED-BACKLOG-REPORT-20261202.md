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
