# CELIKOM — Apple Music / iTunes Store named backlog scan

Date: 2026-12-02  
Scope: 22 named MANUAL_RECOVERY rows / 17 unique artist-title queries.

## Catalogue matches
- **WOKAWÓNA — Он гениален:** exact Apple Music single; page explicitly says available in iTunes Store.
- **DJ NARODNII — Ты моя...:** several 2026 releases with the same artist/title. One page explicitly says available in iTunes Store. The target recording is not resolved because there are multiple editions and the MANUAL_RECOVERY row has no target duration.
- **Валентин Стрыкало — Всё решено:** exact track appears in an Apple Music playlist; the matching 2012 album «Смирись и расслабься!» (17 tracks) is explicitly listed as available in iTunes Store. Two MANUAL_RECOVERY rows map to this title.
- **Иван Дорн — Стыцамэн (SkyOffice Remix):** exact Apple Music track page, preview only; iTunes purchase not confirmed.
- **Иван Дорн — Синими, жёлтыми, красными (feat. Apollo Monkeys):** possible alternate to target «Синими, Жёлтыми, Красными (Apolo Monkeys Version)». Apple listing is 3:32 vs target duration 3:33.267 (delta 1.267 s); keep as review candidate, not exact.
- **кис-кис — подруга (instrumental version):** instrumental alternate only, not the requested vocal original.
- Three other Strikalo titles (Лишь Однажды, Рустем, Песня Для Девочек) are confirmed by the official Bandcamp track pages and plausibly belong to the same 2012 album listed in iTunes Store; the Apple page's full tracklist is not exposed by the accessible page. Keep them as album-level candidates, not exact Apple track confirmations.

## Other named queries
No indexed exact Apple result was found for 9mice — imya2, Kai Angel & 9mice — щ, zavet — 1, CUPSIZE — ты уебалась головой, Серега Пират — TEAM SPIRIT, Валентин Стрыкало — Ты Не Такая / 3, and GUF — Три нити. An Apple result for Imya2 belongs to swagadeal, not 9mice, and was rejected as a false match.

## Rights and acquisition
Apple's current Media Services Terms limit use of Services and Content to personal, non-commercial purposes and state that delivery does not grant commercial/promotional rights. Therefore personal iTunes purchases or Apple Music access do **not** authorize distributing these files inside CELIKOM. No purchases, downloads, stream extraction or audio URLs were attempted. No files validated; AUDIO_READY and IMPORTABLE unchanged.

## Decision
Apple Music/iTunes is useful as a metadata and retail-availability reference, with several exact catalogue candidates, but it is **not an authorized CELIKOM redistribution source under standard consumer terms**. Reopen for audio acquisition only with separate written rights from the relevant rights holders.

## Evidence
- WOKAWÓNA — Он гениален: https://music.apple.com/us/album/он-гениален-single/1531349670
- DJ NARODNII — Ты моя...: https://music.apple.com/us/album/ты-моя-single/6810628059
- Valentin Strykalo — Смирись и расслабься!: https://music.apple.com/us/album/смирись-и-расслабься/1183512457
- Ivan Dorn — Стыцамэн (SkyOffice Remix): https://music.apple.com/us/song/1570806455
- Apple Media Services Terms: https://www.apple.com/legal/internet-services/itunes/us/terms.html

## Files
- Result CSV: docs/music/CELIKOM-MUSIC-APPLE-NAMED-BACKLOG-SCAN-20261202.csv
- Central MANUAL_RECOVERY has Apple catalogue fields for all 22 named rows.
