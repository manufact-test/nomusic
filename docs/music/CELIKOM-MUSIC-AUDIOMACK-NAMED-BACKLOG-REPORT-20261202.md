# CELIKOM — Audiomack named backlog source scan

Date: 2026-12-02  
Scope: 22 named MANUAL_RECOVERY rows / 17 unique artist-title queries.

## Findings
- **CUPSIZE — ты уебалась головой:** exact track is present as track 8 on the album «заставь меня плакать», uploaded by the CUPSIZE artist profile and labelled ℗ Copper Pipes. However, the page explicitly says the rightsholder has not made the album available in the current country. No public download option is displayed.
- **9mice, Kai Angel — щ:** exact title/artist metadata appears on an Audiomack page uploaded by third-party account Mish_Mish (not the artists); no download option and no rights evidence.
- **Серега Пират — team spirit:** exact title/artist metadata appears on a page uploaded by third-party account блинчик; no download option and no rights evidence.
- **Валентин Стрыкало — Ты не такая:** exact metadata appears on a page uploaded by third-party account arinapipiska21228; no download option and no rights evidence.
- No exact indexed result was found for the remaining named queries.

## Download and rights status
- Audiomack is a streaming/audio-discovery platform; creator uploads do not automatically grant redistribution rights.
- The official CUPSIZE upload is region-blocked by the rightsholder's availability setting. No bypass attempted.
- The other exact pages are third-party uploads with no evidence of authorization and no public download button.
- **0 authorized downloads, 0 audio URLs, 0 validated files.**
- No files moved to AUDIO_READY; IMPORTABLE remains 0.

## Decision
Close Audiomack for the current 22-row backlog as **NO AUTHORIZED DOWNLOAD ROUTE FOUND**. The official CUPSIZE page is a useful rightsholder contact lead, not a downloadable source under the current region setting. Third-party uploads are retained as metadata evidence only and must not be downloaded or treated as licensed copies.

## Evidence
- CUPSIZE official album (region unavailable): https://audiomack.com/cupsize-1/album/zastav-mena-plakat
- 9mice/Kai Angel third-party upload: https://audiomack.com/mish_mish/song/s
- Серега Пират third-party upload: https://audiomack.com/blinchik/song/team-spirit
- Валентин Стрыкало third-party upload: https://audiomack.com/arinapipiska21228/song/ty-ne-takaa

## Files
- Result CSV: docs/music/CELIKOM-MUSIC-AUDIOMACK-NAMED-BACKLOG-SCAN-20261202.csv
- Central MANUAL_RECOVERY has Audiomack fields for all 22 named rows.
