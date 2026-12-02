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

Источники №1–6 закрыты для текущих границ. Hitmos.fm и HitMoz не повторять. SoundCloud #6 также CLOSED для 22 именованных MANUAL_RECOVERY строк: 635 результатов, 15 новых валидированных MP3, direct API fallback, candidate catalogue, обновлённый MANUAL_RECOVERY и artifact receipt сохранены.

**Историческая контрольная точка после YouTube #7.** YouTube был закрыт как BLOCKED: аудио не получено. Yandex API #8 также BLOCKED для известных HTTP 451 маршрутов. После этого владелец перевёл работу на поиск новых источников, который теперь закрыт; текущая задача — Phase 2 metadata recovery, 56 строк без artist/title.


## 10. Update 2026-12-02 — SoundCloud named backlog CLOSED

Source #6 SoundCloud закрыт для текущего набора из 22 именованных MANUAL_RECOVERY строк (17 уникальных запросов). Основной проход дал 635 результатов: 19 exact/strong candidates, 4 possible candidates, 612 nonmatches; 490 HTTP 403, 3 DRM-protected rows и 139 обычных несовпадений. Direct public SoundCloud API fallback проверил 22 ранее найденных IDs без нового поиска: 8 IDs DRM-protected, 12 новых MP3 прошли validation. Вместе с 3 MP3 основного прохода получено 15 уникальных валидированных MP3.

Все 15 файлов независимо перепроверены по MP3 codec, ffprobe metadata/duration, полному ffmpeg decode, size и SHA-256. Ни один SHA-256 не совпадает с текущими 115 AUDIO_READY или 230 synthetic audio files. Четыре версии Валентина Стрыкало совпадают по artist/title с synthetic archive и имеют разницу длительности 48–64 ms; возможный аудиодубликат, требуется сравнение fingerprint/прослушивание до объединения.

Центральный MANUAL_RECOVERY обновлён для всех 22 named rows отдельными SoundCloud-полями. 94 unnamed rows не менялись. 15 MP3 внесены в отдельный candidate catalogue и не повышают AUDIO_READY/IMPORTABLE: Yandex target mapping и duplicate review остаются отдельной проверкой.

Report: `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-NAMED-BACKLOG-RECOVERY-REPORT-20261202.md`. Candidate catalogue: `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-VALIDATED-AUDIO-CANDIDATES-20261202.csv`. Artifact receipt: `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-NAMED-BACKLOG-ARTIFACT-RECEIPT-20261202.json`. Actions runs: `46742039732` (search) and `46745349099` (direct API fallback).

**Historical checkpoint after YouTube #7.** YouTube returned no audio; Yandex API #8 remains blocked on the known HTTP 451 routes. The owner-directed new-source discovery phase has since been completed. Current task is Phase 2 metadata recovery; 56 rows remain without artist/title. Keep `IMPORTABLE = 0`; no production writes/imports/approvals/ledger changes.


## Update 2026-12-02 — YouTube #7 named backlog closed as BLOCKED

- Scope: 22 named MANUAL_RECOVERY rows / 17 unique queries; 94 unnamed rows and 230 synthetic rows excluded.
- New YouTube-only pass: 34 search calls and 320 page-search result rows were retained for traceability. Audio extraction was blocked; no audio URLs or MP3 were obtained.
- Additional YouTube-indexed search found q091 CUPSIZE in a compilation at 32:23 (wSBuQCpeQBg); page/audio access remained blocked.
- 40 candidate audio extraction attempts were blocked by sign-in/bot verification (one age gate); 0 direct audio URLs, 0 validated MP3. 43 failures are saved.
- Metadata duplicate review: 0 AUDIO_READY metadata matches; 49 SoundCloud candidate pairings across 24 YouTube Video IDs, including 19 pairings within 5 seconds. No SHA comparison was possible and nothing was deleted.
- MANUAL_RECOVERY updated for all 22 named rows. AUDIO_READY remains 115 files / 106 Yandex IDs; IMPORTABLE remains 0.
- Actions run 46751284388, artifact 15541664891, SHA-256 7beb76c38cc54ef7ec1b582737785386f5b2e956d990a751bac7355845c0e208, 833,667 bytes, retention until 2026-12-15 21:42:49 UTC.
- Report: docs/music/CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-RECOVERY-REPORT-20261202.md; receipt: docs/music/CELIKOM-MUSIC-YOUTUBE-NAMED-BACKLOG-ARTIFACT-RECEIPT-20261202.json.
- Yandex public API #8 remains BLOCKED/CLOSED for the known HTTP 451 routes; do not repeat without a materially new authorized access path. Current task is Phase 2 metadata recovery.



## 13 | Qobuz — 2026-12-02 named backlog scan

**CLOSED — COMMERCIAL CATALOGUE REFERENCE ONLY.** 22 named MANUAL_RECOVERY rows / 17 unique queries checked. Three exact listings (CUPSIZE — ты уебалась головой; GUF — Три нити; WOKAWÓNA — Он гениален), one instrumental alternate (кис-кис — подруга instrumental), 18 rows without an indexed exact listing. Qobuz offers paid downloads; no files downloaded, no purchase made, and no CELIKOM redistribution rights confirmed. Do not scrape streams or infer redistribution rights from personal purchase. Result CSV and report are saved under docs/music/CELIKOM-MUSIC-QOBUZ-*-20261202.*

## Owner phase priority — 2026-12-02

Owner explicitly set the project order: (1) discover genuinely new sources, (2) recover metadata for the 94 unnamed rows, (3) consolidate and deduplicate existing audio, (4) prepare final ready/manual lists. Phase 1 new-source discovery is now CLOSED after the 20 appended checks and official artist/label sweep. Phase 2 metadata recovery is active; 56 rows remain. Yandex public API #8 remains parked because its known routes return HTTP 451.


## 14 | Bandcamp — 2026-12-02 named backlog scan

**CLOSED — METADATA/CATALOGUE ONLY; NO DOWNLOAD ROUTE.** 22 named MANUAL_RECOVERY rows / 17 unique queries checked. One official Валентин Стрыкало album lists four exact requested tracks (Песня Для Девочек, Рустем, Все Решено, Лишь Однажды), covering 8 source rows. 13 other unique queries had no indexed exact listing. Checked public pages state “all rights reserved” and show no purchase/download control. No audio file or audio URL acquired. Do not scrape streams; request authorized files/licence from rightsholder. Result CSV and report saved under docs/music/CELIKOM-MUSIC-BANDCAMP-*-20261202.*

**Historical planning note — superseded:** Qobuz #13, Bandcamp #14 and Amplitone #15 were early entries in the new-source phase. The entire Phase 1 is now closed; Phase 2 metadata recovery is active.


## 15 | Amplitone — 2026-12-02 named backlog check

**BLOCKED — CLOSED FOR CURRENT ROUTE.** 22 named MANUAL_RECOVERY rows / 17 unique queries. Public landing page describes artist-direct paid downloads in FLAC/WAV/MP3. No exact indexed results for the backlog; direct site open and direct HTTP access both failed. This is not proof of absence. 0 audio files / URLs. Do not try hidden endpoints or scrape; reopen only with a normal accessible route. Result CSV and report saved under docs/music/CELIKOM-MUSIC-AMPLITONE-*-20261202.*

## 16 | NaviMusic — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate public music catalogue / store at navimusic.ru. Check what the site actually provides, then search the same 17 unique named queries / 22 rows. Do not begin metadata recovery for the 94 unnamed rows during source-discovery phase.


## 16 | NaviMusic / Navigator Records — 2026-12-02 named backlog scan

**CLOSED — NO INDEXED MATCH / PERSONAL-USE-ONLY TERMS.** 22 named MANUAL_RECOVERY rows / 17 unique queries checked; 0 indexed exact matches. The Digital catalogue advertises paid MP3/FLAC/WAV downloads, but the public offer defines use as personal/family/household and explicitly excludes business use. No purchase or download made. Not suitable for CELIKOM distribution without a separate written licence. Result CSV and report saved under docs/music/CELIKOM-MUSIC-NAVIMUSIC-*-20261202.*

## 17 | 7digital — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate digital download store. First verify whether it currently lists any of the 17 unique named artist/title queries and what rights/territory restrictions apply. Do not purchase or download without owner authorization and a clear licensing basis. Keep the 94 unnamed rows outside this source pass.


## 17 | 7digital — 2026-12-02 named backlog check

**CLOSED — NOT A VIABLE NEW DIRECT STORE.** 22 named rows / 17 unique queries; 0 indexed exact matches. Help Centre still documents downloads for purchases, but current recordJet FAQ (18 Aug 2026) says 7digital itself is no longer supplied as a store. Direct homepage could not be opened. No files or purchases. Reopen only if new catalogue supply resumes or a specific target product page is discovered. Report/CSV saved under docs/music/CELIKOM-MUSIC-7DIGITAL-*-20261202.*

## 18 | eMusic — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate paid digital download catalogue. First verify current retail availability and the same 17 named queries; record any territory and personal-use restrictions. No purchases or downloads without owner authorization and a clear licensing basis.


## 18 | eMusic — 2026-12-02 named backlog check

**CLOSED — NO INDEXED MATCH / PERSONAL NON-COMMERCIAL TERMS.** 22 named rows / 17 unique queries; 0 indexed exact matches. eMusic documents paid DRM-free downloads, but its public Terms restrict content to personal, non-commercial use and restrict access by territory. No purchases/downloads; no redistribution rights for CELIKOM. Result CSV and report saved under docs/music/CELIKOM-MUSIC-EMUSIC-*-20261202.*

## 19 | Apple iTunes Store / Apple Music catalogue — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Verify whether exact target releases are listed and whether any purchase/download is available in supported territories. Distinguish Apple Music streaming from iTunes Store purchases. No purchase/download without owner authorization; no assumption that personal purchases grant CELIKOM redistribution rights.


## 19 | Apple Music / iTunes Store — 2026-12-02 named backlog scan

**CLOSED — METADATA/RETAIL REFERENCE ONLY; PERSONAL NON-COMMERCIAL TERMS.** 22 named rows / 17 queries. Exact listings: WOKAWÓNA — Он гениален (iTunes Store available); DJ NARODNII — Ты моя... (multiple 2026 editions; one iTunes listing, target version unresolved); Valentin Strykalo — Всё решено (track appears in Apple playlist; 17-track album explicitly available in iTunes Store); Ivan Dorn — Стыцамэн (SkyOffice Remix) (exact Apple Music page, purchase not confirmed). Additional candidates: six Strikalo rows for Лишь Однажды / Рустем / Песня Для Девочек likely on the same purchasable album, but Apple page's tracklist is not exposed; one possible Apollo Monkeys version (3:32 vs target 3:33.267); one кис-кис instrumental alternate; nine rows with no indexed exact match. Apple's terms limit content to personal, non-commercial use and grant no commercial/promotional rights. No purchases/downloads. Not a CELIKOM redistribution source without separate written rights. Report/CSV saved under docs/music/CELIKOM-MUSIC-APPLE-*-20261202.*

## 20 | Amazon Digital Music / MP3 Store — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Verify whether a direct consumer download store still sells the target tracks in relevant territories, and distinguish downloadable purchases from Amazon Music streaming. Check current usage terms; no purchases/downloads without owner authorization and separate rights for CELIKOM distribution.


## 20 | Amazon Music / Digital Music Store — 2026-12-02 named backlog scan

**CLOSED — METADATA/DURATION REFERENCE ONLY; PERSONAL NON-COMMERCIAL TERMS.** 22 named rows / 17 queries. Strong close-duration candidates: WOKAWÓNA — Он гениален (1:47 vs target 1:47.755, delta 0.755 s); Валентин Стрыкало — Всё решено (3:11 vs target 3:11.413, delta 0.413 s). Other Strikalo album tracks found with duration deltas: Ты не такая 2.733 s, Лишь однажды 3.773 s, Рустем 5.160 s, Песня для девочек 5.573 s. Also Стыцамэн (SkyOffice Remix) in a community playlist; кис-кис instrumental alternate; multiple DJ NARODNII Ты моя... releases unresolved. Amazon Digital Music Store exists and purchased music can be downloaded, but target-product MP3 purchase was not verified because store pages are blocked; public track pages were streaming catalogue only. Terms restrict all services/content to personal, non-commercial use and prohibit distributing to third parties or operating a content app/service. No purchases/downloads. Report/CSV saved under docs/music/CELIKOM-MUSIC-AMAZON-*-20261202.*

## 21 | Audiomack — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate artist-upload platform with optional creator-enabled downloads. Check the same 17 named queries; distinguish playable streams from tracks whose uploader explicitly enables downloads. No downloading unless the artist's download permission is clearly present, and no use in CELIKOM without redistribution rights.


## 21 | Audiomack — 2026-12-02 named backlog scan

**CLOSED — NO AUTHORIZED DOWNLOAD ROUTE FOUND.** 22 named rows / 17 queries. Official CUPSIZE artist-uploaded album contains «ты уебалась головой» but Audiomack says the rightsholder has not made it available in the current country; no download option displayed. Exact pages for 9mice/Kai Angel «щ», Серега Пират «team spirit», and Валентин Стрыкало «Ты не такая» are third-party user uploads without rights evidence and no public download option. No downloads, no audio URLs. Do not bypass region restriction or use third-party uploads. Report/CSV saved under docs/music/CELIKOM-MUSIC-AUDIOMACK-*-20261202.*

## 22 | Internet Archive — BLOCKED/CLOSED FOR CURRENT ROUTE

**SUPERSEDED — COMPLETED PASS BELOW.** Assess official/rightsholder-published music collections only. Search the same 17 named queries; inspect item-level licence and uploader before treating any audio as usable. Do not download user-uploaded commercial recordings without clear authorization.


## 22 | Internet Archive — 2026-12-02 named backlog check

**BLOCKED / INCOMPLETE — CURRENT ROUTE.** 22 named rows / 17 unique queries; no indexed exact matches. Public Advanced Search API endpoint was inaccessible via current browser route, so the full catalogue was not queried. No item IDs, audio URLs, downloads or licence checks. Reopen only when the normal search/API route works. Future candidates must be official/rightsholder-published or carry an explicit usable licence; no third-party commercial uploads. Report/CSV saved under docs/music/CELIKOM-MUSIC-INTERNET-ARCHIVE-*-20261202.*

## 23 | Audius — BLOCKED/CLOSED FOR CURRENT ROUTE

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate artist-upload platform. Check the same 17 named queries; distinguish streams from creator-authorized downloads and inspect uploader identity/licensing. Do not treat user-uploaded commercial recordings as authorized by default.


## 23 | Audius — 2026-12-02 named backlog check

**BLOCKED / INCOMPLETE — CURRENT ROUTE.** 22 named rows / 17 unique queries; no indexed exact results. Audius API documents GET /tracks/search with has_downloads=true and GET /tracks/{track_id}/download, but the public API search and normal search page were inaccessible through current browser route. No track IDs, audio URLs, downloads or licence checks. Reopen only when a normal API route is available; downloadable does not equal redistributable. Report/CSV saved under docs/music/CELIKOM-MUSIC-AUDIUS-*-20261202.*

## 24 | Jamendo — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate licensed independent-music catalogue. Check the same 17 named queries; inspect track-level licence terms and whether the rights grant commercial redistribution in a third-party app. No use based on a general platform licence alone.


## 24 | Jamendo — 2026-12-02 named backlog check

**CLOSED — NO MATCH FOR CURRENT NAMED BACKLOG.** 22 named rows / 17 queries; 0 indexed exact matches. Jamendo Music offers per-track Creative Commons downloads; Jamendo Licensing sells project-specific synchronization licences. The standard online licence does not cover mobile apps; app uses require specific national/international licence scope and do not provide a general raw-track redistribution right. No candidate, downloads or licences. Report/CSV saved under docs/music/CELIKOM-MUSIC-JAMENDO-*-20261202.*

## 25 | Free Music Archive (FMA) — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate independent/Creative Commons catalogue. Check the same 17 named queries; verify track-level licence, uploader and explicit commercial redistribution rights. Do not assume that a public download is commercially reusable.


## 25 | Free Music Archive (FMA) — 2026-12-02 named backlog check

**CLOSED — NO MATCH FOR CURRENT NAMED BACKLOG.** 22 named rows / 17 queries; 0 indexed exact matches. No candidate items to inspect for uploader or item-level CC licence. No downloads or audio URLs. FMA remains a possible source for unrelated CC music, but each track's commercial redistribution rights must be verified individually. Report/CSV saved under docs/music/CELIKOM-MUSIC-FMA-*-20261202.*

## 26 | SoundClick — BLOCKED/CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate artist-upload platform with possible creator-enabled downloads. Check the same 17 named queries; distinguish artist/rightsholder uploads from user re-uploads and verify explicit download and redistribution permission.


## 26 | SoundClick — 2026-12-02 named backlog check

**BLOCKED — ROBOTS.TXT.** 22 named rows / 17 queries attempted. SoundClick domain blocked through current browser route; no indexed exact listing, track IDs, audio URLs, download controls or licences could be verified. No bypass or undocumented endpoint attempted. Reopen only via a normal public search route. Report/CSV saved under docs/music/CELIKOM-MUSIC-SOUNDCLICK-*-20261202.*

## 27 | ReverbNation — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate artist-upload platform. Check the same 17 named queries; verify official uploader identity and whether downloads are enabled by the rights holder. Do not use third-party uploads without rights evidence.


## 27 | ReverbNation — 2026-12-02 named backlog check

**CLOSED — NO MATCH FOR CURRENT NAMED BACKLOG.** 22 named rows / 17 queries; only unrelated results returned. No target artist accounts, track pages, download controls or licence evidence. No downloads or audio URLs. Report/CSV saved under docs/music/CELIKOM-MUSIC-REVERBNATION-*-20261202.*

## 28 | hearthis.at — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate DJ/artist-upload platform. Check the same 17 named queries; distinguish artist-owned releases from third-party uploads and verify explicit download and redistribution permission.


## 28 | hearthis.at — 2026-12-02 named backlog check

**CLOSED — NO MATCH FOR CURRENT NAMED BACKLOG.** 22 named rows / 17 queries; no indexed exact matches, target pages, download controls or licence evidence. No downloads or audio URLs. Reopen only if a specific target page appears through a new normal route. Report/CSV saved under docs/music/CELIKOM-MUSIC-HEARTHIS-*-20261202.*

## 29 | Beatport — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate paid DJ/electronic download store. First check the two named remix queries (Иван Дорн — Стыцамэн (SkyOffice Remix); Иван Дорн — Синими, Жёлтыми, Красными (Apolo Monkeys Version)), then the remaining named backlog. Verify exact version and purchase availability; no purchase/download without owner authorization and CELIKOM distribution rights.


## 29 | Beatport — 2026-12-02 named backlog check

**CLOSED — NO MATCH FOR CURRENT NAMED BACKLOG.** 22 named rows / 17 queries, including both Ivan Dorn remixes; no exact target listing or downloadable product. A ZAVET artist catalogue was found, but requested track «1» is absent from the returned catalogue. Report/CSV saved under docs/music/CELIKOM-MUSIC-BEATPORT-*-20261202.*

## 30 | Juno Download — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate DJ/electronic download store. First check the two Ivan Dorn remix queries, then the remaining named backlog. Verify exact version, territory and purchase/download status; no purchase without owner authorization and CELIKOM distribution rights.


## 30 | Juno Download — 2026-12-02 named backlog check

**CLOSED — NO MATCH FOR CURRENT NAMED BACKLOG.** 22 named rows / 17 queries, including both Ivan Dorn remix targets; 0 indexed exact matches or downloadable products. No audio URLs or downloads. Report/CSV saved under docs/music/CELIKOM-MUSIC-JUNO-*-20261202.*

## 31 | Traxsource — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Candidate paid DJ/electronic download store. Check the two Ivan Dorn remix queries first, then the remaining named backlog. Verify exact version and download availability; no purchase without owner authorization and CELIKOM redistribution rights.


## 31 | Traxsource — 2026-12-02 named backlog check

**CLOSED — NO MATCH FOR CURRENT NAMED BACKLOG.** 22 named rows / 17 queries, including both Ivan Dorn remixes; 0 indexed exact matches or downloadable products. No audio URLs or downloads. Report/CSV saved under docs/music/CELIKOM-MUSIC-TRAXSOURCE-*-20261202.*

## 32 | Official artist / label download pages — CLOSED

**SUPERSEDED — COMPLETED PASS BELOW.** Search the same 17 named queries for official artist, label, publisher or distributor pages that explicitly offer authorized downloads. Exclude fan re-uploads and streaming-only pages; verify any explicit download permission and rights for CELIKOM distribution.


## Bandcamp duration addendum — 2026-12-02

Official artist album track durations now corroborate four requested Strikalo recordings against existing audio candidates within 1 second: Лишь Однажды (delta 773 ms), Все Решено (413 ms), Рустем (160 ms), Песня Для Девочек (573 ms). This covers 8 MANUAL_RECOVERY rows. Strong metadata/duration evidence only, not a byte/audio comparison. Album remains all rights reserved; no public purchase/download control is visible. Contact route: https://strikalo.bandcamp.com/contact. No audio acquired.


## 32 | Official artist / label pages — 2026-12-02 named backlog sweep

**CLOSED — METADATA/RIGHTSHOLDER ROUTES ONLY; NO NEW AUTHORIZED MP3.** 22 named rows / 17 queries. Official sources: CUPSIZE on Zvuk (Copper Pipes rightsholder, streaming); Valentin Strykalo official Bandcamp (four tracks with durations matching existing target audio within 1 second, all rights reserved, no public download control); DJ NARODNII Telegram/BandLink (clean alternative only, not original); Serёga Pirate artist profile / Team Spirit video reference; Ivan Dorn Apple Music pages; WOKAWÓNA Apple/iTunes/Amazon retail; GUF Qobuz paid retail. Third-party download mirrors excluded. No audio files, no imports, IMPORTABLE = 0.

## Owner phase transition — 2026-12-02

**Phase 1 (new-source discovery for the current 22 named MANUAL_RECOVERY rows) is CLOSED.** The 20 appended new-source/provider checks plus official artist/label pages yielded no new authorized downloadable MP3. Qobuz/Amazon/Bandcamp remain metadata/retail references only; no audio was acquired from them. YouTube yielded no audio and is not a practical library source. Phase 2 metadata recovery is active: 94 unnamed rows at start → 22 HIGH in pass 1 → 16 more in pass 2 (15 HIGH + 1 MEDIUM) → **56 still unnamed**. Do not start audio consolidation or final lists until Phase 2 is complete.


## Phase 2 — metadata recovery pass 1 (2026-12-02)

**94 unnamed rows at start → 22 recovered with HIGH confidence → 72 remain.** Exact Yandex Track ID references in pinned source READMEs: Diramix/FckCensorData 17, kotzillac/FckCensorData 3, gagayhhad-tech/ym-liberty-db 2. Two YM Liberty matches (Гуф — Ballada; Смоки Мо/Гуф — Coco Chanel) also have previously validated Hugging Face MP3s. Cross-referenced existing FkCensorData/YM Liberty metadata, Hitmos/FkCensor metadata and SoundCloud candidate files. Public search by ID, Shahboz pages and Yandex track pages gave no additional reliable mappings; Yandex API/pages remain region-blocked. No guesses/fuzzy matches promoted. No audio or production changes. Report/CSV saved under docs/music/CELIKOM-MUSIC-UNNAMED-METADATA-RECOVERY-*-20261202.*


## Phase 2 — metadata recovery pass 2 (2026-12-02)

**72 unnamed rows at start → 16 recovered (15 HIGH + 1 MEDIUM) → 56 remain.** Read-only ID3 inspection covered 16 pinned source files / 12 IDs; all 16 contained artist/title tags after decoding. Four mirror pairs were byte-identical by SHA-256. Eleven previously blank audio-backed IDs were recovered; four earlier ID3 results were integrated; orphan 108484223 was decoded as Элджей — Нелегал, with storage metadata still missing. No audio files were added to the repository or promoted to AUDIO_READY. Evidence CSV/report/receipt: CELIKOM-MUSIC-UNNAMED-METADATA-RECOVERY-PASS2-*.
