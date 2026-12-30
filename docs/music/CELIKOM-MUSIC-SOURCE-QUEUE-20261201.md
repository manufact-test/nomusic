> **KOTZILLAC README CROSS-CHECK — 2026-12-02.** Pinned Kotzillac README has 20 direct Yandex track links; 3 exact ready-list matches: 144998587 (NEXTIME — СВЕТЛАНА!), 145242788 (паранойя — ALASKA PUFFER 2), 146150936 (NEXTIME — АНТИСВЕТЛАНА). Total source-backed exact ID mappings now 26/105 (22 Hazzz README + 3 Kotzillac README + 1 ymc manifest). Still live-unverified; IMPORTABLE=0. Full table: `CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.

> **PINNED README ID CROSS-CHECK — 2026-12-02.** 22/105 ready candidates match exact ID + artist + title in the pinned FkCensorData README (1,523 Yandex track URL rows); one additional exact ID/artist/title match is in the pinned ymc-replacements manifest (146081953 — Досвидошь — «Нркт»). Total 23 source-backed mappings, still not live-verified. IMPORTABLE remains 0. Full evidence: `CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.

> **OFFLINE ID CROSS-CHECK — 2026-12-02.** Compared current 105 ready IDs to saved YMLiberty (1,508 rows: 0 ID overlaps), pinned ymc-replacements manifest (130 rows: one exact ID/artist/title match, 146081953 — Досвидошь — «Нркт»), and canonical inventory (2,457 rows: 0 ID overlaps, 34 artist/title-only synthetic matches with blank other_id). The 34 do not verify target Yandex IDs. Current live verification remains 0/105. Details: `CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.

> **CURRENT CONTROL POINT — 2026-12-02.** Current ready list is `CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`: 105/105 DB_CLEAR, 0/105 live Yandex ID/metadata verified, IMPORTABLE=0. The extra 19-candidate read-only DB gate found 7 clear and 12 blocked (11 exact audio SHA already present in CELIKOM; 1 exceptions-ledger conflict). 19 pinned audio sources passed full decode (16 MP3 + 3 Opus); the 3 Opus originals were preserved and MP3 derivatives generated. The 38-row metadata-recovery audit found 2 HF potential-existing MP3, 3 HTML redirects, and 14 metadata-only/missing raw sources. Do not start new provider searches or downloads. Details: `CELIKOM-MUSIC-DB-ONLY-READONLY-EXTRA19-RESULT-20261202.md`, `CELIKOM-MUSIC-METADATA-RECOVERY-AUDIO-SOURCE-AUDIT-20261202.md`, `CELIKOM-MUSIC-YANDEX-ID-MAPPING-ROLES-AUDIT-20261202.md`.

> **OFFLINE YANDEX ID EVIDENCE AUDIT — 2026-12-02.** Saved run 46677203560 / artifact 15504516855 was inspected: 73 API attempts returned HTTP 451; fallback HTTP 200 pages exposed only the generic Yandex Music title. Current 98 candidates remain 98 DB_CLEAR, 0 live ID/metadata verified (17 HTTP_451_API_BLOCKED; 81 NOT_VERIFIED). Of 35 exact-SHA crosswalks, 34 match the 98-row ready list by artist/title/SHA; 108484183 is a canonical ID conflict and is marked accordingly in the crosswalk CSV. 13/15 best candidates have saved HitMoz artist/title + duration corroboration (35–463 ms delta), but this does not verify Yandex IDs. Full note: `docs/music/CELIKOM-MUSIC-YANDEX-ID-EVIDENCE-AUDIT-20261202.md`. No new provider searches or retries; IMPORTABLE remains 0.

> **DB-ONLY READ-ONLY GATE PASSED — 2026-12-02.** Workflow `46869268396` checked all 98 current ready candidates against the live CELIKOM database and ledgers: 98 DB_CLEAR, 0 blocked, 0 audio SHA matches, 0 duplicates within the candidate set. No source/provider/API requests and no writes. Live Yandex ID/artist/title verification remains outstanding (HTTP 451). Current outputs: 98 ready `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-98-20261202.csv`; 346 manual `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv`; 17 excluded `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-17-20261202.csv`. Production IMPORTABLE remains 0.
> **LATEST READ-ONLY CELIKOM GATE — 2026-12-02.** The 73-candidate saved validation run `46677203560` was cross-referenced against the 105-row ready list. Seven candidates already present in `tracks`/`track_requests` or with an existing audio SHA were excluded. Two older audio-validation failures now have later validated MP3 artifacts, but their CELIKOM SHA check remains pending. Current owner-facing outputs: 98 ready candidates `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-98-20261202.csv`; full manual recovery 346 rows `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv`; 17 exclusions `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-17-20261202.csv`. IMPORTABLE remains 0.
> **ID MAPPING HOLD — 2026-12-02.** Candidate Yandex ID `108484183` is excluded from the ready list: AUDIO_READY says «Валентин Стрыкало — Самый Лучший Друг», but the canonical inventory maps the same ID to «Элджей — Хорошо» and preflight says `track_exists`. See `docs/music/CELIKOM-MUSIC-FINAL-ID-MAPPING-COLLISIONS-1-20261202.csv`. The 35 exact-SHA crosswalk candidates are now written into the 346-row manual register but remain unverified.
> **CORRECTED FINAL OUTPUTS — 2026-12-02.** Use `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-106-20261202.csv` for 105 preferred AUDIO_READY MP3s / 105 Yandex ID candidates, and `docs/music/CELIKOM-MUSIC-FINAL-MANUAL-RECOVERY-20261202.csv` for the complete 346-row manual register. The former 72-row queue was only a subset. Seven redundant copies, two audio holds and one ID-conflict hold are listed in `docs/music/CELIKOM-MUSIC-FINAL-READY-AUDIO-EXCLUDED-9-20261202.csv`; no files deleted. Production IMPORTABLE remains 0 until live ID and CELIKOM gate checks pass.
> Central `FINAL-MANUAL-RECOVERY-346` now carries the fingerprint decision and audit reference for 15 affected source rows; see `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.md`.
> **FINAL OUTPUT SPLIT — 2026-12-02.** The owner-facing result is now two files: importable list = 0 rows (`docs/music/CELIKOM-MUSIC-FINAL-IMPORTABLE-0-20261202.csv`); manual action queue = 72 rows (`docs/music/CELIKOM-MUSIC-FINAL-MANUAL-ACTION-QUEUE-72-20261202.csv`: 15 validated MP3 awaiting Yandex ID/metadata verification, 50 needing audio search, 7 needing metadata identification). Summary: `docs/music/CELIKOM-MUSIC-FINAL-TWO-OUTPUTS-20261202.md`. The 15 validated MP3s are not importable; `IMPORTABLE = 0` remains in force.
> **AUDIO FINGERPRINT UPDATE — 2026-12-02.** Saved MP3-only comparison completed: 4 AUDIO_READY groups contain confirmed same-recording pairs; 3 groups (Анна Шой, Bounce, Soul (Remix)) await binary retrieval; «Ебашь, Альбина» short 62.3 s file is not the same recording as the full track. Synthetic alternate review confirms 4 redundant encodes (Уле=Еле x2, Отравлен тобой, Скучно); 7 alternate/mismatch files remain preserved. SoundCloud: 5 same-recording duplicates vs synthetic confirmed; 4 short alternatives are not matching excerpts; 9mice and CUPSIZE candidates remain distinct. Detailed report: `docs/music/CELIKOM-MUSIC-AUDIO-FINGERPRINT-AUDIT-20261202.md`. **IMPORTABLE = 0; no deletions or production writes.**
> **OWNER DIRECTIVE — 2026-12-02: STOP NEW SEARCHES.** Do not run new source/provider/API scans, repository searches, ID3 probes or repeated downloads. Work only with saved files, manifests and existing evidence.
> Additional read-only cross-check: 177 primary synthetic candidates vs 2,227 non-synthetic canonical inventory rows — 0 exact matches against `track_exists` or `selected_and_admin_approved`; 1 exact but rejected candidate (97277430), 1 artist-token overlap but rejected candidate (149446018), 10 title-only different-artist matches, 165 with no metadata match. Full CSV: `docs/music/CELIKOM-MUSIC-FINAL-SYNTHETIC-CANONICAL-METADATA-CROSSCHECK-177-20261202.csv`. This does not verify IDs or audio identity.
> Current importable count: **0**. The former 15-row upload list is corrected: these are 15 best audio candidates, but all 15 remain MANUAL_RECOVERY because live Yandex ID and artist/title are not verified.
> Synthetic reconciliation: 226 MP3 files -> 38 exact-SHA file matches to AUDIO_READY candidate pool (35 source IDs, target IDs unverified); 188 files remain for 177 source IDs: 177 primary, 4 redundant encodes, 7 alternate/mismatch review.
> SoundCloud: 5 of 15 files are the same recordings as synthetic candidates; 10 remain alternate/unmapped review. YM Liberty: 7 preflight track_exists, 2 potential-existing, 5 already AUDIO_READY, 1 file-size/title conflict; 0 new importable.
> Manual lists: 50 records need audio search; 7 audio-backed records need metadata identification. One strong saved README track-ID candidate is Scally Milano — Гнида / 97277430, but it remains UNVERIFIED_HTTP_451.
> Key outputs: FINAL-AUDIO-VALIDATED-15-CANDIDATES; FINAL-SYNTHETIC-PRIMARY-177; FINAL-SYNTHETIC-RECONCILED-226; FINAL-SYNTHETIC-SHA-CROSSWALK-38; FINAL-SYNTHETIC-UNVERIFIED-ID-MAPPINGS-35; FINAL-SYNTHETIC-README-TRACK-ID-CANDIDATES-8; FINAL-SYNTHETIC-ALTERNATE-REVIEW-11; FINAL-READY-DUPLICATE-REVIEW-17; FINAL-SOUNDCLOUD-RECONCILED-15; FINAL-YMLIBERTY-RECONCILED-15; FINAL-MANUAL-AUDIO-SEARCH; FINAL-MANUAL-METADATA-IDENTIFICATION-7; FINAL-MANUAL-RECOVERY.
> No production DB writes, imports, approvals, requests, tombstones or exceptions-ledger changes.

---


# CELIKOM — единая очередь обхода музыкальных источников

Дата фиксации: 2 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Ветка: `main`  
Исходный HEAD перед обновлением этой контрольной точки: `35415325e451f402a1bc482e0ac06cdac888e817`

Этот файл — **единственная рабочая очередь источников**. Исторические отчёты описывают уже выполненные проходы; если их старые разделы предлагают другое следующее действие, приоритет у этой очереди и актуального handoff.

## 1. Обязательный режим работы

Работаем **строго по одному источнику за раз**, а не по одной песне через все источники.

Для каждого источника:

1. Зафиксировать его точные границы: репозиторий/домен, ветка или commit, каталоги, README, manifest, API, все относящиеся к нему файлы.
2. Полностью пройти источник по всему релевантному набору CELIKOM, а не только по удобной небольшой выборке. Для динамического провайдера — обработать весь текущий backlog с доступными artist/title; не ограничиваться 100/200 позициями.
3. Сразу сохранять **все** результаты: точные, спорные, слабые, повторные, нескачиваемые. Не отбрасывать строки только из-за низкого matcher score.
4. Скачать всё, что источник реально отдаёт. Проверить формат, декодирование, длительность, размер и SHA-256; альтернативные версии не терять.
5. Всё найденное внести в центральные каталоги. Для каждой недоступной записи сохранить source, URL, ID, HTTP/status/error и конкретную причину в отдельном CSV.
6. Подготовить source-specific raw files, downloads/manifest, summary и короткий отчёт. Сверить, что ни одна строка из исходного набора не потерялась.
7. Только после этого отметить источник **CLOSED** и перейти к следующему.

**Запрещено:** переключаться на следующий источник, пока текущий не закрыт; возвращаться к уже закрытому источнику без новой причины; повторять тот же запрос/commit без нового маршрута; делать параллельные поиски по нескольким провайдерам «на всякий случай».

Если источник заблокирован (403/451/429 и т. п.), это не означает, что песен там нет. Сохраняем все URL и ошибки, пробуем один новый технически обоснованный маршрут; если он тоже не работает — закрываем источник как BLOCKED и идём дальше. Не тратим весь день на бесконечные одинаковые повторы.

Новый обнаруженный источник добавляется **в конец** очереди отдельной строкой. Порядок уже начатой очереди не меняется без согласования с владельцем.

## 2. Текущее состояние каталога

- Канонический архив: 2 457 аудиофайлов, 2 456 storage-manifest IDs, 230 synthetic IDs; один файл `108484223` не имеет storage metadata.
- `AUDIO_READY`: 115 файлов / 106 реальных Yandex Track ID.
- `POTENTIAL`: 90 audio-backed candidates; `CANDIDATES`: 48 записей с artist/title.
- `MANUAL_RECOVERY`: 346 записей: 230 synthetic, 22 именованные несинтетические, 94 изначально без artist/title; после двух metadata-recovery passes 38 восстановлены (37 HIGH + 1 MEDIUM), 56 остаются без artist/title.
- Synthetic batch: 230 source IDs / 229 запросов. Найдено 226 валидных MP3 для 212 запросов; 18 synthetic записей не имеют скачанного MP3 в этом проходе. Все 226 файлов совпали с manifest по size и SHA-256.
- Эти 226 файлов и метаданные сохранены в репозитории как raw CSV/JSON, candidate CSV и artifact receipt. Сами MP3 (около 1.507 GB) не закоммичены в Git; они находятся в восьми GitHub Actions artifacts run `46703879342`, retention 14 дней. Ссылки, размеры, SHA-256 и artifact paths сохранены.
- Yandex public API: 229/229 запросов получили HTTP 451. Реальные Yandex Track ID через этот маршрут не восстановлены.
- HitMoz: текущие зеркала дали HTTP 403. Сохранены поисковые/аудиоссылки и ошибки.
- YouTube #7: 22 named rows / 17 queries проверены только как поиск страниц; найденные ссылки и ошибки сохранены для аудита. Извлечение аудио заблокировано sign-in/bot challenge; 0 audio URLs / MP3. Практического пополнения библиотеки YouTube-проход не дал. Повторять не нужно.
- `IMPORTABLE = 0`. Никаких production DB writes, imports, approvals, requests, tombstones или exceptions-ledger изменений не делать.

- FkCensorData README Yandex mapping pass: 63 album references / 18 unique albums; all 18 albums blocked by HTTP 451 / region gate; 18 candidate Track IDs remain unverified. Source #1 closed as BLOCKED; MANUAL_RECOVERY updated for 71 mapped source IDs.
- Hitmos.fm named MANUAL_RECOVERY backlog is now CLOSED: 22 rows / 17 queries. Five previously validated MP3s from corrected 101-pass were reused (cover 10 rows with ambiguous target Yandex mappings); the remaining 12 queries were searched in two Hitmos-only passes.
- New Hitmos passes: 101 search phrases / 101 raw HTML pages / 1,700 deduplicated search rows / 0 search errors. Five new exact MP3s passed validation; one review-only candidate (9mice — Imya vs expected imya2) was retained; six queries remain unresolved with per-query failure rows.
- The six unresolved Hitmos queries and the review-only candidate remain in MANUAL_RECOVERY. The 94 unnamed rows without artist/title were not blindly searched and remain a separate metadata-recovery task.
- Hitmos raw artifacts: runs 46730649572 and 46731399172; audio and raw HTML are in Actions artifacts (14-day retention), with URLs, IDs, sizes, durations and SHA-256 in the repository. No production imports or DB writes.
- Hitmos.fm named MANUAL_RECOVERY backlog is now CLOSED: 22 rows / 17 queries. Five previously validated MP3s from corrected 101-pass were reused (cover 10 rows with ambiguous target Yandex mappings); the remaining 12 queries were searched in two Hitmos-only passes.
- New Hitmos passes: 101 search phrases / 101 raw HTML pages / 1,700 deduplicated search rows / 0 search errors. Five new exact MP3s passed validation; one review-only candidate (9mice — Imya vs expected imya2) was retained; six queries remain unresolved with per-query failure rows.
- The six unresolved Hitmos queries and the review-only candidate remain in MANUAL_RECOVERY. The 94 unnamed rows without artist/title were not blindly searched and remain a separate metadata-recovery task.
- Hitmos raw artifacts: runs 46730649572 and 46731399172; audio and raw HTML are in Actions artifacts (14-day retention), with URLs, IDs, sizes, durations and SHA-256 in the repository. No production imports or DB writes.
- Hitmos.fm named MANUAL_RECOVERY backlog is now CLOSED: 22 rows / 17 queries. Five previously validated MP3s from corrected 101-pass were reused (cover 10 rows with ambiguous target Yandex mappings); the remaining 12 queries were searched in two Hitmos-only passes.
- New Hitmos passes: 101 search phrases / 101 raw HTML pages / 1,700 deduplicated search rows / 0 search errors. Five new exact MP3s passed validation; one review-only candidate (9mice — Imya vs expected imya2) was retained; six queries remain unresolved with per-query failure rows.
- The six unresolved Hitmos queries and the review-only candidate remain in MANUAL_RECOVERY. The 94 unnamed rows without artist/title were not blindly searched and remain a separate metadata-recovery task.
- Hitmos raw artifacts: runs 46730649572 and 46731399172; audio and raw HTML are in Actions artifacts (14-day retention), with URLs, IDs, sizes, durations and SHA-256 in the repository. No production imports or DB writes.
## 3. Очередь — строго сверху вниз

Статусы:
- **OPEN** — источник ещё нужно полностью пройти.
- **PARTIAL** — предыдущие проходы есть, но текущий backlog источника не закрыт.
- **BLOCKED** — данные/ссылки найдены, но текущий маршрут доступа не сработал; ошибки сохранены.
- **CLOSED** — проход по указанному snapshot и его границам завершён; не повторять без новой причины.

| № | Источник / точная граница | Статус | Что уже известно | Что требуется |
|---:|---|---|---|---|
| 1 | `fcensor-data/FkCensorData` — README Yandex mapping, snapshot `552238465cbd51f39e95c6b8745cf1719c51c230` | **BLOCKED — ЗАКРЫТ ПОСЛЕ НОВОГО МАРШРУТА** | 81 mapping rows / 70 queries; 63 album references across 18 unique Album IDs; 1 direct Track ID, 1 artist-token overlap, 16 title-only rows. New album API and page routes attempted. | 18/18 API album requests returned HTTP 451; 18/18 album pages returned HTTP 200 but region restriction and `preloadedAlbum=$undefined`; 18 candidate Track IDs via `/tracks` also HTTP 451. All failures and raw evidence saved. Do not repeat without a materially new access route. Track IDs remain unverified; source closed as BLOCKED. |
| 2 | `gagayhhad-tech/ym-liberty-db` — snapshot `d4d206511a858dfa814cef188da7686fa633a842` | **CLOSED — SNAPSHOT ПРОЙДЕН** | Проверены 1 508 list entries, 61 report IDs; связанный HF dataset закреплён на commit `98e599c9fc7735b374557c275cc478c925f2ccc8`. | Не повторять тот же snapshot. Новые commits — отдельный новый проход, только если HEAD изменился. |
| 3 | Hugging Face `naloz/YMliberty` — commit `98e599c9fc7735b374557c275cc478c925f2ccc8` | **CLOSED — SNAPSHOT ПРОЙДЕН** | Проверены 632 HF entries; 15 HF audio files скачаны и полностью декодированы; отсутствующих среди этих 15 нет. Ещё 8 canonical audio files проверены отдельно (6 MP3, 1 FLAC, 1 AAC). | Не повторять тот же commit. Новую revision фиксировать отдельно и проходить целиком. |
| 4 | Hitmos.fm — rus.hitmos.fm, direct files dwc1.hitmos.fm | **CLOSED — 22 NAMED MANUAL_RECOVERY ROWS ПРОЙДЕНЫ** | 22 named rows / 17 queries. Reused 5 validated MP3s from corrected 101-pass (covering 10 rows with ambiguous target mappings). Remaining 12 queries searched Hitmos-only in two passes: 101 search phrases, 101 raw HTML pages, 1,700 deduplicated result rows, 0 search errors. 5 new exact MP3s validated; 1 review-only MP3; 6 unresolved queries have failure rows. | Do not repeat this Hitmos backlog. Six failures and one review-only candidate are preserved in MANUAL_RECOVERY. 94 rows without artist/title remain outside this search and require metadata recovery. Reopen Hitmos only for a new source snapshot or new evidence. |
| 5 | HitMoz — API bakha.me/hitmoz/search, parser Shukurov777/hitmoz-parser, mirrors | **BLOCKED — CLOSED FOR CURRENT 22-ROW SCOPE** | 22 named rows / 17 queries. Base pass: 495 results, 58 exact metadata candidates (62 possible); 7 base queries returned 404. Variant pass: 22 queries / 346 results / 1 additional exact candidate (q032, HitMoz ID 65721670). Total: 59 unique exact metadata IDs. | 58 direct MP3 GETs + 9 distinct /get/cuts/ preview GETs returned HTTP 403; 0 validated HitMoz MP3s. All candidate IDs, URLs, raw results and failures are saved. Do not repeat the same API/session/preview routes. Reopen only with a materially new access route. SoundCloud #6 is now CLOSED for the current named backlog; do not repeat. |
| 6 | SoundCloud | **CLOSED — 22 NAMED ROWS ПРОЙДЕНЫ** | 22 named MANUAL_RECOVERY rows / 17 queries. 635 search results; 19 exact/strong + 4 possible candidates. Direct API fallback: 22 previously found IDs, 8 DRM blocks. 15 new MP3 files validated (3 search + 12 direct API); raw results, failures, IDs, URLs, manifest and audio candidates saved. | Не повторять этот SoundCloud pass. 15 MP3 находятся в отдельном candidate catalogue, не AUDIO_READY: Yandex target mapping остаётся неразрешённым для части записей; четыре Strikalo files требуют duplicate comparison с synthetic archive. 94 unnamed rows остаются отдельной metadata-recovery задачей. |
| 7 | `YouTube` | **BLOCKED — CLOSED FOR CURRENT 22-ROW SCOPE** | 22 named rows / 17 queries; 34 YouTube-only searches; 320 page-search references retained for traceability; no usable audio obtained. | 40 audio extraction attempts blocked by YouTube sign-in/bot challenge (one age gate); 0 audio URLs, 0 validated MP3. 43 failure rows saved. 49 metadata pairings with SoundCloud candidates retained for review; 19 within 5 seconds. Manual Recovery updated for 22 rows. Do not repeat without a materially new authorized route. Yandex public API #8 remains BLOCKED/CLOSED for the known routes; current owner-directed work is Phase 2 metadata recovery. |
| 8 | Yandex public API route `api.music.yandex.ru` / `api.music.yandex.net` | **BLOCKED — CLOSED FOR CURRENT ROUTES** | 229 synthetic search requests returned HTTP 451; 18/18 album tracklist requests and 18/18 candidate Track ID metadata requests returned HTTP 451. Public pages returned region-blocked content. | Do not repeat the same API/page requests. The known routes remain BLOCKED/CLOSED; append a genuinely new authorized route only if one is independently discovered. Current owner-directed task is metadata recovery for 56 remaining unnamed rows. |
| 9 | Canonical archive `fcensor-data/FkCensorData`, root snapshot `1c5608202d490da1db90520e174d8d89d6117bde`; 17 child segments | **CLOSED — AUDIO INVENTORY / PREFLIGHT** | Полный inventory: 2 457 audio files; 2 456 storage IDs. 17 child segments и их commits перечислены ниже. 63 выбранных трека предыдущего preflight импортированы как replacements 2149–2211 и подтверждены approved. | Не повторять полный инвентарь. Synthetic 230 mapping остаётся открытым отдельной задачей №1; файл без storage metadata `108484223` остаётся отдельной ручной записью. |
| 10 | Основные внешние FckCensorData mirrors/repos (см. раздел 4) | **CLOSED — SNAPSHOT ПРОЙДЕН** | Внешние деревья, README/list metadata и noncanonical IDs собраны; шесть новых ID пришли из S4YN3X. | Не сканировать повторно те же pinned commits. Только изменившийся commit или новая конкретная запись может открыть источник заново. |
| 11 | Дополнительные форки FckCensorData (см. раздел 5) | **CLOSED — HEAD RECHECK ПРОЙДЕН** | 14 forks/mirrors исследованы; семь дополнительных HEAD rechecks не дали новых ID сверх существующего POTENTIAL. | Не повторять тот же snapshot. |
| 12 | Дополнительный поиск новых публичных источников (GitHub/Hugging Face и другие открытые каталоги) | **CLOSED — 20 NEW-SOURCE CHECKS + OFFICIAL ARTIST/LABEL SWEEP** | Уже найденные источники перечислены в этой очереди. | Phase 1 completed: 20 appended new-source checks plus official artist/label sweep. Do not reopen without new snapshot or evidence. Current task is metadata recovery. |

## 4. Основные внешние каталоги, уже проверенные на закреплённых snapshot

| Репозиторий | Закреплённый commit | Состав, зафиксированный в inventory |
|---|---|---|
| `Hazzz895/FckCensorData` | `10187b7af56f311fe141a3c9b75483798bf0f589` | 1 526 audio files; 1 523 README track IDs; 1 516 list IDs |
| `Diramix/FckCensorData` | `0b427533dca3352201c36b854583e323a5365318` | 0 tree audio files; 1 447 list IDs |
| `kotzillac/FckCensorData` | `7789d954c802727e98ae72f1c4929dec590e0d01` | 20 audio files |
| `d1343243423234/FckCensorData` | `d897323eaba8fc77333b8f2368b47460f51a79cf` | 344 audio files |
| `artikl95-source/FckCensorData` | `864a79b00f9a32743fc65b102142b09bc9765c7d` | 1 539 audio files; 1 536 README track IDs |
| `seuyh/FckCensorDataAdditional` | `ee1a28a535db578ceba4fab2347fb0aafec7646b` | 21 audio files; 14 list IDs |
| `Sup4ik-cmd/ymc-replacements` | `8935fe6e53a184371c51d7c148dd3ee262c6a061` | 73 audio files; manifest has 130 tracks |
| `S4YN3X/FkCensorData` | `01ddf60b879d61fcac1498bff3073fb203e25da3` | 86 audio files; 45 README IDs; 86 list IDs; 6 new noncanonical audio IDs |

## 5. Проверенные дополнительные форки / зеркала

| Репозиторий | Snapshot / результат |
|---|---|
| `Palgogo/FckCensorData` | `bc4611fd6548d43ff89b48de1f56669d7f512c9a`; 1 000 tracks; no new IDs outside existing POTENTIAL |
| `Soto4ka-37/FckCensorData` | `776bcd3afc49266bba716080ce13d79a9a08b918`; 1 000 tracks; no new IDs |
| `supremum76/FckCensorData` | `c8c269b54324c731fdd13cfd986074f822134c2e`; 1 000 tracks; no new IDs |
| `ink-fun/FckCensorData` | `3929c425b2e9b288fb5856aeb4be3c89d5ac759e`; 1 000 tracks; no new IDs |
| `neohdx/FckCensorData` | `25445507eeb198e3016b2ca029f5e1ab46ad1c98`; 362 tracks; no new IDs |
| `aeviww/FckCensorData` | `8c58ebcc3cc5e6e3f9fc527050ddd1695132f76c`; 1 000 tracks; no new IDs |
| `ezerskijkosta33-ops/FckCensorData` | `c99d2cce5ab806cd9b62bd0f4fea3f95eb9286ed`; 1 000 tracks; no new IDs |

Эти семь репозиториев повторно проверены по текущим HEAD. Ещё восемь pinned source heads из основного списка были сверены и не изменились. Общий список 14 проверенных forks находится в `CELIKOM-MUSIC-EXTERNAL-SOURCE-SCAN-20261201.json`.

## 6. Canonical archive — 17 source segments

Все 17 сегментов входят в canonical source inventory. Количество файлов — по текущему inventory CSV; commit SHA — из canonical preflight.

| Segment | Commit | Audio records |
|---|---|---:|
| `FkCensorData_01` | `296283d56185757ba3b901343a38232457a271ad` | 134 |
| `FkCensorData_02` | `024cf74bea857f2c26a8abc7de2d1945e5cd4c3b` | 156 |
| `FkCensorData_03` | `899cd33e8590896cafca2fa6f37bf3f27fe9eac4` | 151 |
| `FkCensorData_04` | `76799acd7949e5050b2d3a9cb2c4d0fa1f90bef2` | 157 |
| `FkCensorData_05` | `d9fb032d8412d71999a2236ed44f26d61f3b98a5` | 160 |
| `FkCensorData_06` | `a0dc372d9ac6cb86686b20966a83f81330ad76fc` | 151 |
| `FkCensorData_07` | `31ab30518f5e7fcb307045c12b2010c1e3e4ec03` | 152 |
| `FkCensorData_08` | `d18108c4cfa0a645070deedfe462bea67f645f76` | 138 |
| `FkCensorData_09` | `1c416e42168b5af5324fae5effb45de6412ddd62` | 149 |
| `FkCensorData_10` | `21a2ff5e9170af9f789a0124ffce4685592c9bfb` | 138 |
| `FkCensorData_11` | `11d31d0ca2f3cf6a976266fe2624c3e421449d52` | 177 |
| `FkCensorData_12` | `8ac760e34349fb0bdf6b09483e959fb6f00d87e4` | 151 |
| `FkCensorData_13` | `457ede063be8d72143adf3dc1233d7f7e1326603` | 152 |
| `FkCensorData_14` | `8155fb2e45684915a2e8576f1046cae0e3b5c201` | 142 |
| `FkCensorData_15` | `22855d6c449cc9056edc9a8ab500b0aeb7aed2ec` | 157 |
| `FkCensorData_16` | `97347d0c2f5ccd7e50e6205fa883977d4932178c` | 94 |
| `FkCensorData_17` | `09b6bda2227a71548dfdc0f45a84be7a1e8c008d` | 98 |

## 7. Репозитории-инструменты, не самостоятельные аудиокаталоги

Эти проекты уже проверялись как технические references. Не считать их музыкальными источниками и не возвращаться к ним вместо активного пункта очереди:

- `vvediteima/ym-local-override` — local override utility; test audio, не публичный каталог пользовательских треков.
- `mrvokintos/YandexMusicMod`, `gagayhhad-tech/ym-liberty-android` — клиенты, использующие существующую базу.
- `KROU4/yamusic-classic` — клиент/local-file override, не архив песен.
- `S4YN3X/F_ckCensor`, `aeviww/yandex-music-client`, `Web-Next-Music/DDetector`, `qprots/station-max`, `KorenskoyR/YandexMusicLite`, `pixiemays/WinYandex` — клиенты/инструменты; отдельный независимый архив аудио не подтверждён.
- `Georgy-Benelli/yajarvis-full-music` — самостоятельный каталог оригинальных треков не обнаружен.
- Parser references: `Shukurov777/hitmoz-parser`, `justman-1/HomeMusic-public`, `qprots/station-max`. Это код для работы с провайдерами, а не аудиокаталоги.

## 8. Файлы текущего этапа

- Центральный список проблем и недостающих данных: `docs/music/CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv`.
- Synthetic 230 audio candidates: `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-AUDIO-CANDIDATES-20261201.csv`.
- FkCensorData README mapping: `docs/music/CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv`.
- YM Liberty validation: `docs/music/CELIKOM-MUSIC-YMLIBERTY-VALIDATION-SUMMARY-20261201.json`.
- Full source inventory: `docs/music/CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json`.
- External source scan: `docs/music/CELIKOM-MUSIC-EXTERNAL-SOURCE-SCAN-20261201.json`.
- Full handoff: `docs/handoff/CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md`.

- FkCensorData album failures: `docs/music/CELIKOM-MUSIC-FKCENSORDATA-ALBUM-FAILURES-20261201.csv`.
- FkCensorData album mapping results: `docs/music/CELIKOM-MUSIC-FKCENSORDATA-ALBUM-MAPPING-RESULTS-20261201.csv`.
- FkCensorData tracklist output (empty because access was blocked): `docs/music/CELIKOM-MUSIC-FKCENSORDATA-ALBUM-TRACKLISTS-20261201.csv`.
- FkCensorData candidate Track ID verification/failures: `docs/music/CELIKOM-MUSIC-FKCENSORDATA-TRACK-ID-VERIFICATION-20261201.csv`, `docs/music/CELIKOM-MUSIC-FKCENSORDATA-TRACK-ID-FAILURES-20261201.csv`.
- FkCensorData full structured attempt log: `docs/music/CELIKOM-MUSIC-FKCENSORDATA-ALBUM-TRACKLISTS-20261201.json`.
- FkCensorData source report and artifact receipt: `docs/music/CELIKOM-MUSIC-FKCENSORDATA-ALBUM-RECOVERY-REPORT-20261201.md`, `docs/music/CELIKOM-MUSIC-FKCENSORDATA-RAW-ARTIFACT-RECEIPT-20261201.json`.

## 9. Первый активный шаг следующего чата

Источник №4 Hitmos.fm CLOSED для всех 22 именованных строк MANUAL_RECOVERY. Не повторять два новых Hitmos-прохода и не перезапускать завершённые 101/230 scans. Шесть неразрешённых запросов и один review-only MP3 сохранены в failure/candidate CSV и MANUAL_RECOVERY.

Следующий пункт очереди — №5 HitMoz. Начать отдельный HitMoz-only проход по тому же именованному остатку; текущие HTTP 403 не считать доказательством отсутствия песен. Использовать только новый обоснованный маршрут, не повторять тот же набор зеркал и запросов. SoundCloud и YouTube не запускать до полного закрытия HitMoz.
