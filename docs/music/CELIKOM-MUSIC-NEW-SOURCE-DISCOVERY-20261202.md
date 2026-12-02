# CELIKOM — новый поиск источников, 2 декабря 2026

Owner order: (1) discover new sources, (2) recover unknown metadata, (3) consolidate and deduplicate existing audio, (4) produce final ready/manual lists. This pass is step 1 only.

Base main: 2036e4db5a35104f94f116da7be33dfefcd66e9a.

## Results
- GitHub repository searches: FckCensorData (13), FkCensorData (20), ym-liberty-db (3), yandex music replacement tracks (2). All known except pankshaman/ym-liberty-db, whose main is identical to already processed gagayhhad-tech/ym-liberty-db commit d4d206511a858dfa814cef188da7686fa633a842; no new snapshot. backundotapbut/FckCensorAndVocal root contains addon script, README and vocal processor, not an independent audio catalog.
- Hugging Face web discovery: no new relevant audio archive identified; yandex/yambda is anonymized interaction/embedding data, not audio files or title/artist mappings.
- Qobuz: new purchase/download catalog candidate. Exact named backlog matches observed: CUPSIZE — ты уебалась головой (explicit listing), https://www.qobuz.com/be-nl/album/-cupsize/ir55hlb14quwm ; Guf — Три нити, https://www.qobuz.com/us-en/album/-guf/hs1e0xxm5nkxa . Full named backlog not yet checked. No audio acquired, no purchase, no rights clearance. Commercial redistribution requires separate permission from rightsholders.
- Other discovery leads, not scanned: Bandcamp artist/label stores; https://amplitone.ru/ ; https://www.navimusic.ru/ . No exact matches established for these leads.
- Metadata-only leads for step 2: https://www.shahboz.ru/track/157428962 (example of Yandex-linked track page), https://www.shahboz.ru/album/42285953 ; MusicBrainz public metadata API https://musicbrainz.org/doc/MusicBrainz_API/Search . No 94-row recovery pass executed here.

## State
No new validated audio. Existing counters unchanged. No production writes or imports. New source discovery remains OPEN. Yandex public API prior routes remain blocked, not repeated. Suggested next single source: Qobuz, check availability of named backlog without purchase or access-control bypass; record exact matches and absence separately. Do not start unknown metadata recovery until step 1 is closed.


## Qobuz #13 — closed 2026-12-02

22 named rows / 17 unique queries. Three exact listings (CUPSIZE — ты уебалась головой; GUF — Три нити; WOKAWÓNA — Он гениален), one instrumental alternate (кис-кис — подруга instrumental), 18 rows without an indexed exact listing. Qobuz is a commercial purchase/download store; no files downloaded and no redistribution rights confirmed. Report: docs/music/CELIKOM-MUSIC-QOBUZ-NAMED-BACKLOG-REPORT-20261202.md.

## Bandcamp #14 — closed 2026-12-02

22 named rows / 17 unique queries. Official Валентин Стрыкало Bandcamp album lists four exact tracks (Песня Для Девочек, Рустем, Все Решено, Лишь Однажды), covering 8 MANUAL_RECOVERY rows. Checked pages state all rights reserved and expose no purchase/download option. No audio files or URLs obtained. Report: docs/music/CELIKOM-MUSIC-BANDCAMP-NAMED-BACKLOG-REPORT-20261202.md.

## Next new source

Amplitone (#15) is the next source to assess. Its public landing page describes artist-direct paid FLAC/WAV/MP3 purchases, but indexed search has not surfaced named-backlog matches and direct page access via current web route failed. Continue with a single Amplitone-only pass; do not switch to NaviMusic until Amplitone is closed.


## Amplitone #15 — blocked 2026-12-02

Amplitone advertises artist-direct paid purchases with FLAC/WAV/MP3 downloads. Checked 17 unique named queries; no indexed exact matches. Direct homepage open and direct HTTP access failed. No files or URLs obtained; cannot conclude absence. Closed this route as BLOCKED; do not reverse engineer hidden endpoints. Report: docs/music/CELIKOM-MUSIC-AMPLITONE-NAMED-BACKLOG-REPORT-20261202.md.

## Next: NaviMusic #16

NaviMusic is the next source candidate to assess. Stay on this source only until it is closed. Search only the 22 named rows / 17 queries; the 94 unnamed rows remain excluded until source discovery is complete.


## NaviMusic #16 — closed 2026-12-02

NaviMusic / Navigator Records Digital store advertises paid MP3/FLAC/WAV downloads. Checked 17 named queries / 22 rows; no indexed exact match. Public offer limits the customer and use to personal/family/household needs and excludes business use (clauses 1.4, 12.4). No purchase or download. Not suitable for CELIKOM distribution without separate written licence. Report: docs/music/CELIKOM-MUSIC-NAVIMUSIC-NAMED-BACKLOG-REPORT-20261202.md.

## Next: 7digital #17

Next candidate is the 7digital digital download store. Check catalogue coverage and terms for the same 17 named queries; do not purchase or download without explicit authorization and a clear licensing basis.


## 7digital #17 — closed 2026-12-02

17 unique named queries / 22 rows; no indexed exact matches. Help Centre still documents download of previous purchases, but recordJet's 2026-08-18 FAQ says the 7digital direct store is no longer supplied with content. Direct homepage access failed. No files/purchases. Report: docs/music/CELIKOM-MUSIC-7DIGITAL-NAMED-BACKLOG-REPORT-20261202.md.

## Next: eMusic #18

Assess eMusic as a potentially active digital download catalogue. Check the same 17 named queries and its current territory/usage terms. Do not buy or download without owner authorization and a clear licensing basis.


## eMusic #18 — closed 2026-12-02

17 named queries / 22 rows; no indexed exact matches. eMusic support docs describe paid DRM-free downloads, but public Terms restrict use to personal/non-commercial and territories. No purchases or downloads. Not suitable for CELIKOM distribution without written rights. Report: docs/music/CELIKOM-MUSIC-EMUSIC-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Apple iTunes Store #19

Check official Apple catalogue for the same 17 named queries. Distinguish streaming availability from an actual iTunes Store purchase/download. Do not buy files or treat personal purchases as redistribution permission.


## Apple Music / iTunes Store #19 — closed 2026-12-02

17 named queries / 22 rows. Exact catalogue listings include WOKAWÓNA — Он гениален, DJ NARODNII — Ты моя... (multiple releases), Valentin Strykalo — Всё решено (on the 17-track album listed in iTunes Store), and Ivan Dorn — Стыцамэн (SkyOffice Remix). Additional album-level candidates: six rows for three other Strikalo songs likely in the same purchasable album, but Apple tracklist is not exposed; one possible Apollo Monkeys version (duration delta 1.267s); one кис-кис instrumental alternate; nine no indexed exact matches. Apple's terms are personal/non-commercial only; no distribution rights. No purchases/downloads. Report: docs/music/CELIKOM-MUSIC-APPLE-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Amazon Digital Music / MP3 Store #20

Assess whether direct consumer downloads remain available in the relevant territories. Distinguish MP3 purchases from Amazon Music streaming. Do not purchase or download without owner authorization and CELIKOM distribution rights.


## Amazon Music / Digital Music Store #20 — closed 2026-12-02

17 named queries / 22 rows. Strong close-duration candidates: WOKAWÓNA — Он гениален (1:47 vs target 1:47.755) and Valentin Strykalo — Всё решено (3:11 vs target 3:11.413). Other Strikalo titles appear on the album but have 2.7–5.6 second duration deltas. Also found Иван Дорн — Стыцамэн (SkyOffice Remix) in a community playlist, кис-кис instrumental alternate, and multiple DJ NARODNII versions. Amazon's Digital Music Store exists, but purchase availability for these individual products was not verified; accessible pages were streaming-only. Terms are personal/non-commercial and explicitly prohibit third-party distribution and operating a content app/service. No files downloaded. Report: docs/music/CELIKOM-MUSIC-AMAZON-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Audiomack #21

Check the same 17 named artist/title queries. Separate ordinary streaming from creator-enabled file downloads. Only treat a download as available if the creator explicitly enables it; no redistribution without separate rights.


## Audiomack #21 — closed 2026-12-02

17 named queries / 22 rows. Official CUPSIZE album includes exact «ты уебалась головой», uploaded by CUPSIZE and ℗ Copper Pipes, but Audiomack says the rightsholder has not made it available in the current country. No download option. Exact pages for 9mice/Kai Angel «щ», Серега Пират «team spirit» and Валентин Стрыкало «Ты не такая» are third-party uploads with no rights evidence and no public download option. No downloads or audio URLs. Do not bypass the region block or use third-party uploads. Report: docs/music/CELIKOM-MUSIC-AUDIOMACK-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Internet Archive #22

Assess official/rightsholder-published collections only. Search the same 17 named queries and check each item-level licence/uploader before treating it as usable. Do not download third-party commercial uploads without clear authorization.


## Internet Archive #22 — blocked 2026-12-02

17 named queries / 22 rows; no indexed exact results. Public Advanced Search API endpoint inaccessible through current browser route, so full catalogue not checked. No item IDs, audio URLs or licence checks. Reopen only when normal search/API access is available; verify uploader and explicit licence. Report: docs/music/CELIKOM-MUSIC-INTERNET-ARCHIVE-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Audius #23

Assess the artist-upload platform Audius for the same 17 named queries. Distinguish streaming from creator-authorized downloads; check uploader identity and licence before any use.


## Audius #23 — blocked 2026-12-02

Audius API documents GET /tracks/search with has_downloads=true and GET /tracks/{track_id}/download. However, 17 indexed searches produced no results; public API search and normal search page were inaccessible through current browser route. No track IDs, audio URLs or downloads. Reopen when normal API access is available; verify uploader and licence. Report: docs/music/CELIKOM-MUSIC-AUDIUS-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Jamendo #24

Check Jamendo's licensed independent music catalogue against the same 17 named queries. Inspect item-level terms; a general platform licence is not sufficient unless it explicitly covers commercial redistribution inside CELIKOM.


## Jamendo #24 — closed 2026-12-02

17 named queries / 22 rows; no indexed exact matches. Jamendo Music offers per-track Creative Commons downloads. Jamendo Licensing offers project-specific sync licences; standard online licence does not cover mobile apps, and app licences do not grant a general right to redistribute raw tracks to third-party users. No candidate or download. Report: docs/music/CELIKOM-MUSIC-JAMENDO-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Free Music Archive #25

Check the same 17 named queries. Verify each item's uploader, CC licence and whether commercial redistribution in a third-party music app is expressly allowed. Public download alone is not enough.


## Free Music Archive #25 — closed 2026-12-02

17 named queries / 22 rows; no indexed exact matches. No candidate items to inspect for uploader or item-level CC licence. No downloads or audio URLs. Report: docs/music/CELIKOM-MUSIC-FMA-NAMED-BACKLOG-REPORT-20261202.md.

## Next: SoundClick #26

Check the same 17 named queries. Distinguish artist/rightsholder uploads from user re-uploads; verify explicit download and redistribution permission before use.


## SoundClick #26 — blocked 2026-12-02

17 named queries / 22 rows attempted. SoundClick domain blocked by robots.txt through current browser route. No track IDs, candidate URLs or licence details. No bypass. Report: docs/music/CELIKOM-MUSIC-SOUNDCLICK-NAMED-BACKLOG-REPORT-20261202.md.

## Next: ReverbNation #27

Check the same 17 named queries. Verify official uploader identity and creator-enabled downloads; third-party uploads without rights evidence are not usable.


## ReverbNation #27 — closed 2026-12-02

17 named queries / 22 rows; unrelated search results only, no target artist or track pages. No download controls or rights checks. Report: docs/music/CELIKOM-MUSIC-REVERBNATION-NAMED-BACKLOG-REPORT-20261202.md.

## Next: hearthis.at #28

Check the same 17 named queries. Distinguish artist-owned uploads from third-party reposts; verify explicit download and redistribution permission.


## hearthis.at #28 — closed 2026-12-02

17 named queries / 22 rows; no indexed exact matches, track pages, download controls or licence evidence. No downloads or audio URLs. Report: docs/music/CELIKOM-MUSIC-HEARTHIS-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Beatport #29

Assess the DJ/electronic download store, prioritizing the two named Ivan Dorn remixes, then the remaining 17 artist/title queries. Verify exact version and purchase availability; no purchase/download without CELIKOM redistribution rights.


## Beatport #29 — closed 2026-12-02

17 named queries / 22 rows, including both Ivan Dorn remixes; no exact target listings. A ZAVET artist catalogue surfaced but requested «1» was not present. No downloadable products or audio. Report: docs/music/CELIKOM-MUSIC-BEATPORT-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Juno Download #30

Check the two Ivan Dorn remixes first, then the remaining 17 named queries. Verify exact version and purchase/download availability; no purchase without CELIKOM redistribution rights.


## Juno Download #30 — closed 2026-12-02

17 named queries / 22 rows, including both Ivan Dorn remixes; no indexed exact matches or downloadable products. No audio URLs or downloads. Report: docs/music/CELIKOM-MUSIC-JUNO-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Traxsource #31

Check the two Ivan Dorn remix queries first, then the remaining 17 named queries. Verify exact version and download availability; no purchase without CELIKOM redistribution rights.


## Traxsource #31 — closed 2026-12-02

17 named queries / 22 rows, including both Ivan Dorn remixes; no indexed exact matches or downloadable products. No audio URLs or downloads. Report: docs/music/CELIKOM-MUSIC-TRAXSOURCE-NAMED-BACKLOG-REPORT-20261202.md.

## Next: Official artist / label download pages #32

Search the same 17 named queries on official artist, label, publisher and distributor pages only. Exclude fan re-uploads and streaming-only pages. Require explicit download permission and rights for CELIKOM distribution.


## Bandcamp addendum — exact duration corroboration

Official Валентин Стрыкало Bandcamp album tracklist confirms four requested songs with durations within 1 second of existing target audio: Лишь Однажды 2:55 vs 175,773 ms (773 ms delta); Все Решено 3:11 vs 191,413 ms (413 ms); Рустем 3:36 vs 216,160 ms (160 ms); Песня Для Девочек 4:19 vs 259,573 ms (573 ms). These cover 8 MANUAL_RECOVERY rows. This is strong same-recording metadata/duration corroboration, not a SHA/audio comparison. Album page states all rights reserved and exposes no public purchase/download control. Contact: https://strikalo.bandcamp.com/contact. No audio acquired.


## Official artist / label sweep — closed 2026-12-02

22 named rows / 17 queries checked. Official routes found: CUPSIZE on Zvuk (Copper Pipes; streaming only), Valentin Strykalo Bandcamp (four track pages with durations matching existing audio within 1 second; all rights reserved; no download control), DJ NARODNII Telegram/BandLink clean alternative only, Serёga Pirate profile/video reference, Ivan Dorn Apple Music pages, WOKAWÓNA Apple/iTunes/Amazon retail and GUF Qobuz paid retail. Third-party download mirrors excluded. No new authorized MP3.

## Phase 1 closure and next phase

**Phase 1 — discovery of new sources for the current 22 named rows — is closed.** Across 20 newly assessed providers/routes plus official artist/label pages, no new authorized downloadable MP3 was acquired. Official metadata and retail leads are retained in per-source CSVs; Bandcamp duration corroboration is saved in MANUAL_RECOVERY.

**Next: Phase 2 — recover artist/title metadata for the 94 MANUAL_RECOVERY rows currently lacking artist/title.** Do not begin audio consolidation or final lists until this recovery pass is complete.
