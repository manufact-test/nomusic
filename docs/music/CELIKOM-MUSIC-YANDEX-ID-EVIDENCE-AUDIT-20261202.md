# CELIKOM — аудит доказательств Yandex ID по сохранённым данным

Дата: 2026-12-02  
Репозиторий: `manufact-test/nomusic`  
Ветка: `main`  
HEAD до этого документационного обновления: `5f6b75983c86a27773495c2b5ae5b6e21120aa3f`

## Область проверки

Использованы только уже сохранённые CSV, JSON, отчёты и GitHub Actions artifact. Новые provider/API/source searches, повторные scans, ID3 probes и скачивания аудио не выполнялись.

## 1. Текущие 98 AUDIO_READY кандидатов

- 98 уникальных кандидатов прошли CELIKOM DB-only read-only gate: **98 DB_CLEAR / 0 blocked**.
- Совпадений audio SHA с текущими CELIKOM assets: 0.
- Дубликатов SHA внутри списка: 0.
- Live Yandex ID verified: **0/98**.
- Live Yandex artist/title verified: **0/98**.
- В текущем CSV: 17 строк со статусом `HTTP_451_API_BLOCKED`, ещё 81 — `NOT_VERIFIED`.

DB_CLEAR подтверждает отсутствие конфликтов в текущем CELIKOM snapshot, но не подтверждает, что Yandex ID открывает именно указанную песню.

## 2. Повторно проверен сохранённый Yandex verification artifact

GitHub Actions run: [46677203560](https://github.com/manufact-test/nomusic/actions/runs/46677203560)  
Artifact: `15504516855` (`celikom-music-catalog-scan-46677203560.zip`).

Внутри — `report.json` и `remote-output.log`. В отчёте 73 кандидата; все 73 API-запроса получили HTTP 451. Резервные обработчики `handler_ru`, `handler_com`, `handler_kz` и запрос страницы трека возвращали HTTP 200, но извлечённый заголовок оставался общей заглушкой «Яндекс Музыка — собираем музыку для вас». Поля artist/title были пустыми, `id_verified=false`, `metadata_verified=false`.

Вывод: этот сохранённый обход уже исчерпан. Повторять его тем же способом не нужно.

## 3. Пятнадцать лучших audio candidates

Для всех 15 сохранены MP3, pinned source path, длительность и SHA-256. В сохранённом отчёте run 46677203560:

- **13 из 15** имеют совпадение artist/title в сохранённых HitMoz результатах; лучшая найденная длительность отличается от MP3 CELIKOM на 35–463 ms.
- Для двух записей — «лучнадежды — Толер (До предела)» (118851341) и «KURT GUETTO, TRAKOV — Uno dos tres» (145467517) — пригодного HitMoz подтверждения нет: соответствующие запросы завершились ошибкой.

Это corroboration метаданных и аудио-кандидата, но не подтверждение Yandex ID. Все 15 остаются вне IMPORTABLE.

## 4. Сверка 35 synthetic SHA crosswalk mappings с текущим списком 98

- 38 file-level exact SHA matches образуют 35 уникальных synthetic source IDs и 35 Yandex ID candidates.
- **34 из 35** candidate IDs присутствуют в текущем списке 98; для всех 34 совпадают artist/title и audio SHA-256.
- Один конфликтующий ID — `108484183` — в список 98 не входит и не должен использоваться: canonical inventory связывает его с «Элджей — Хорошо», тогда как аудио-кандидат относится к «Валентин Стрыкало — Самый Лучший Друг».

В CSV `CELIKOM-MUSIC-FINAL-SYNTHETIC-UNVERIFIED-ID-MAPPINGS-35-20261202.csv` конфликтующая строка явно помечена `CONFLICT_WITH_CANONICAL_INVENTORY`; сам audio SHA crosswalk сохранён как evidence. Остальные 34 остаются candidate-only, не VERIFIED.

## 5. README ID candidates для 177 synthetic primary

Сохранённая таблица содержит 18 строк по 8 source queries:
- 1 сильный кандидат с точным artist/title: Scally Milano — «Гнида», ID 97277430;
- 1 средний кандидат с artist-token overlap: Автостопом по фазе сна — «Сонный паралич», ID 149446018;
- 16 совпадений только по названию с другим исполнителем.

Все 18 остались `UNVERIFIED_HTTP_451`. Ещё 63 album tracklists заблокированы HTTP 451. Album ID не подменяет Track ID.

## Итог и дальнейшее ограничение

Сохранённые данные позволяют подтвердить целостность аудио, часть artist/title и 34 crosswalk соответствия между одинаковыми аудиофайлами. Они **не дают независимого подтверждения Yandex Track ID**.

- AUDIO_READY: 98
- DB_CLEAR: 98
- Yandex ID/metadata VERIFIED: 0
- IMPORTABLE: **0**

Следующий полезный шаг возможен только при появлении надёжного независимого источника Yandex metadata, который не повторяет уже заблокированный маршрут. До этого не запускать новые provider scans, не повторять HTTP 451 обходы и не менять production DB, imports, approvals, requests, tombstones или exceptions ledger.


## Update 2026-12-02 — расширение ready list до 105

После проверки 19 ранее собранных pinned audio sources:
- 16 исходных MP3 и 3 Opus прошли полный decode;
- 3 Opus преобразованы в MP3 CBR 192 kbps, оригиналы сохранены;
- новый DB-only gate `46877692759`: 7 DB_CLEAR, 12 BLOCKED (11 exact SHA уже есть в CELIKOM, 1 exceptions conflict);
- 7 DB_CLEAR добавлены к прежним 98. Текущий ready list — 105 DB_CLEAR кандидатов.

Текущая проверка Yandex: 0/105 live ID verified, 0/105 live metadata verified. IMPORTABLE остаётся 0.

Отдельно размечены 53 ID-candidate roles: 35 exact-SHA crosswalks, 13 play_id stand-ins, 3 pinned manifest ID candidates и 2 FkCensorData README candidates. 13 play_id значений нельзя использовать как target Track ID.

См.:
- `CELIKOM-MUSIC-FINAL-READY-AUDIO-105-DB-CLEAR-20261202.csv`
- `CELIKOM-MUSIC-DB-ONLY-READONLY-EXTRA19-RESULT-20261202.md`
- `CELIKOM-MUSIC-METADATA-RECOVERY-AUDIO-SOURCE-AUDIT-20261202.md`
- `CELIKOM-MUSIC-YANDEX-ID-MAPPING-ROLES-AUDIT-20261202.md`


## Update 2026-12-02 — offline cross-check of 105 ready IDs

The saved YMLiberty normalized inventory (1,508 rows) has 0 exact ID overlaps with the 105 ready candidates. The pinned ymc-replacements manifest (130 rows) has one exact ID/artist/title match: 146081953 — Досвидошь — «Нркт». The ready CSV records this evidence, but live Yandex remains HTTP 451.

The canonical audio inventory (2,457 rows) has 0 exact track_id overlaps and 34 artist/title matches. All 34 are synthetic `600000001...` entries with blank `other_id` and Yandex URLs pointing to synthetic IDs; these matches do not confirm the target Yandex Track IDs.

Full note: `CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`. Live Yandex verification remains 0/105; IMPORTABLE remains 0.


## Update 2026-12-02 — 22 direct Yandex links in pinned FkCensorData README

A pinned `Hazzz895/FckCensorData` README at commit `10187b7af56f311fe141a3c9b75483798bf0f589` contains 1,523 track rows with direct Yandex track URLs and artist links. **22 of the 105 ready candidates match exact ID, artist and title.**

Together with the one exact match in the pinned ymc-replacements manifest (146081953 — Досвидошь — «Нркт»), this gives **23 source-backed exact ID mappings**. The ready CSV records the source evidence. None is live-API-verified; live Yandex verification remains 0/105 and IMPORTABLE remains 0.

The 34 canonical artist/title matches remain synthetic-ID-only evidence, not target ID confirmation. Full cross-check: `CELIKOM-MUSIC-READY-105-OFFLINE-ID-CROSSCHECK-20261202.md`.


## Update 2026-12-02 — three exact mappings in pinned Kotzillac README

Pinned `kotzillac/FckCensorData` README at commit `7789d954c802727e98ae72f1c4929dec590e0d01` contains 20 direct Yandex track links. Three ready candidates match exact ID, artist and title: 144998587, 145242788 and 146150936.

Together with 22 Hazzz README matches and one ymc-replacements manifest match, there are now **26/105 source-backed exact ID mappings**. Live Yandex verification remains 0/105; IMPORTABLE remains 0.
