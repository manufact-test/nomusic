# CELIKOM — Amazon Music / Digital Music Store named backlog scan

Date: 2026-12-02  
Scope: 22 named MANUAL_RECOVERY rows / 17 unique artist-title queries.

## Catalogue findings
- WOKAWÓNA — Он гениален: exact track page, 1:47; target source duration 1:47.755 (delta 0.755 s).
- Валентин Стрыкало — Всё решено: exact track in Смирись и расслабься, 3:11; target source duration 3:11.413 (delta 0.413 s).
- Валентин Стрыкало — Ты не такая: track on Часть чего-то большего, 3:57; target 3:59.733 (delta 2.733 s).
- Валентин Стрыкало — Лишь однажды: 2:52 vs target 2:55.773 (delta 3.773 s).
- Валентин Стрыкало — Рустем: 3:31 vs target 3:36.160 (delta 5.160 s).
- Валентин Стрыкало — Песня для девочек: 4:14 vs target 4:19.573 (delta 5.573 s).
- Иван Дорн — Стыцамэн (SkyOffice Remix): appears in an Amazon community playlist at 5:08; no individual product page confirmed.
- кис-кис — подруга (instrumental version): alternate only, not the requested vocal original.
- DJ NARODNII — Ты моя...: multiple 2026 releases; exact target version not mapped.
- Other named queries had no indexed exact Amazon Music listing in this pass.

Duration deltas are comparison flags only. The Amazon album versions for three Strikalo tracks differ by more than 3.7 seconds from the already saved source audio durations; do not silently replace or deduplicate them. The 0.4-second and 0.75-second matches are strong candidates, not byte/audio confirmation.

## Purchase/download status
Amazon's current Terms of Use (last updated 2026-09-30) confirms a Digital Music Store where users can purchase Purchased Music and confirms that the Services/Content are for personal, non-commercial use only. It explicitly prohibits storing/transferring/distributing content for third parties or operating one's own content application/service; no commercial distribution rights are granted. Amazon help documents browser download of purchased music, but Prime/Unlimited streaming titles are not computer-downloadable.

The accessible target pages in this pass are Amazon Music streaming catalogue pages, not verified Digital Music Store purchase pages. Direct amazon.com store pages are blocked by the current browser route. Therefore:
- MP3 purchase availability for the individual target products: **NOT VERIFIED**.
- 0 files downloaded; 0 audio URLs; no audio validation.
- No purchase made.
- No CELIKOM redistribution rights; a separate written rightsholder licence would be required.

## Decision
Amazon is useful as a metadata and duration cross-reference, but not an authorized CELIKOM redistribution source under standard consumer terms. Close this current named-backlog scan as metadata-only. Do not scrape streams or treat an Amazon purchase as permission to distribute.

## Evidence
- Strikalo album tracklist: https://music.amazon.com/albums/B01MU0944A
- Strikalo «Ты не такая»: https://music.amazon.com/es-ar/albums/B01N0QELUO?trackAsin=B01NBK7UOT
- WOKAWÓNA — Он гениален: https://music.amazon.com/tracks/B08HSQKKYR
- Amazon Music Terms of Use: https://digprjsurvey.amazon.com/csad/help/node/201380010
- Purchased music download instructions: https://digprjsurvey.amazon.co.uk/csad/help/node/G6S668ZHKA8MK6T7

## Files
- Result CSV: docs/music/CELIKOM-MUSIC-AMAZON-NAMED-BACKLOG-SCAN-20261202.csv
- Central MANUAL_RECOVERY has Amazon Music fields for all 22 named rows.
