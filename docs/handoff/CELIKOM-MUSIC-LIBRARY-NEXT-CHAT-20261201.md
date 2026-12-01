# CELIKOM — музыкальная библиотека: передача следующему чату
Дата: 2026-12-01
Актуальная ветка: `main`
Последний HEAD до обновления этой передачи: `8cf7470ac7b84e44ea84dff9fa90e2787300f4da`

## 1. Текущая задача владельца — ВАЖНО, заменяет старый план

Владелец подтвердил загрузку и одобрение последней партии в админке CELIKOM. Теперь **не нужно собирать 200 песен и не нужно считать партии**.

Новая цель — без ограничения по количеству полностью обследовать все доступные источники и собрать постоянный каталог:

1. **IMPORTABLE** — уникальные песни, для которых доказано, что они отсутствуют в CELIKOM, соответствуют реальному Yandex Track ID, а исходный аудиофайл успешно скачан и прошёл проверку.
2. **MANUAL_RECOVERY** — песни/источники, которые существуют, но автоматически не удалось корректно сопоставить, получить или проверить. Сохранять причину, ID, все прямые ссылки и данные для ручного восстановления.

Нужно искать дальше: GitHub, форки/зеркала, Hugging Face и другие обнаруженные хранилища. Уже проверенные источники не обходить заново без причины; использовать зафиксированные commit SHA и существующие каталоги.

**Сейчас ничего не импортировать.** Никаких новых партий, лимита 200, автоматических одобрений или изменений боевой БД. Сначала закончить полный каталог и сохранить ссылки. Импорт — только после отдельного решения владельца.

## 2. Подтверждённое состояние CELIKOM

Последняя загрузка — 63 песни, replacement ID **2149–2211**. Владелец подтвердил их в админке.

Read-only аудит:
- Actions run: https://github.com/manufact-test/nomusic/actions/runs/46658452677
- Job: `142681177633`
- Commit, на котором выполнялся аудит: `0942b4e857d4d0ca337e8494c8afff6011a14ec9`
- Run завершился `success`.
- Боевая БД: `celikom_cutover_20261124`.
- `replacements_total=2201`
- `replacements_pending=0`
- `replacements_approved=2193`
- `requests_yandex=56`
- `tombstones_yandex=8`
- Журнал исключений: **2165** записей.
- Ledger: 6 batches; последний batch 6 — 63 песни, replacement ID 2149–2211, `new_exceptions=0`, `remaining_count=0`.
- Аудит завершился строкой `CELIKOM_MUSIC_AUDIT_ONLY_COMPLETE_NO_WRITES`.

Последние 173 записи, replacement ID 1976–2148, также были подтверждены как approved/active. Не путать эти 173 и новую партию 63: они уже находятся в CELIKOM и не являются кандидатами.

В рамках аудита не было записей в БД. Никаких новых импортов после последней партии не выполнялось.

## 3. Главные файлы исследования — сначала прочитать

Все находятся в `manufact-test/nomusic`, ветка `main`.

### Канонический источник FkCensorData
- `docs/music/CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json` — сводка аудиоинвентаризации.
- `docs/music/CELIKOM-MUSIC-CANONICAL-AUDIO-INVENTORY-PART-01-20261201.csv`
- `docs/music/CELIKOM-MUSIC-CANONICAL-AUDIO-INVENTORY-PART-02-20261201.csv`
- `docs/music/CELIKOM-MUSIC-CANONICAL-PREFLIGHT-20261201.json` — полные source commit pins, 2 456 storage IDs, preflight selected/rejected.
- Корень источника: https://github.com/fcensor-data/FkCensorData
- Закреплённый root commit: `1c5608202d490da1db90520e174d8d89d6117bde`.
- 17 дочерних репозиториев `FkCensorData_01`–`FkCensorData_17` и их commit SHA находятся в canonical preflight JSON.

Сводка канонического дерева:
- 2 457 уникальных аудиофайлов.
- 2 456 ID в storage manifest.
- 231 файл вне основного списка кандидатов.
- 230 файлов с синтетическими ID вида `600000001...`; для них требуется найти настоящий Yandex ID.
- Один файл `108484223` найден в дереве, но отсутствует в storage metadata.
- Root manifest: 2 171 кандидатов + 55 заранее исключённых.
- Предыдущий preflight: 63 выбраны, 2 163 отклонены. Все 63 уже импортированы и одобрены; не возвращать их в новый список.

### Внешние источники и форки
- `docs/music/CELIKOM-MUSIC-EXTERNAL-SOURCE-SCAN-20261201.json` — полный скан, 67 аудио-кандидатов, 323 записи ручного восстановления, source URLs и причины.
- `docs/music/CELIKOM-MUSIC-CATALOG-CANDIDATES-20261201.json` — 13 кандидатов с установленными artist/title и source URL; это предварительный shortlist, не разрешение на импорт.
- `docs/music/CELIKOM-YMLIBERTY-ALL-TRACKS-20261201.csv` — все 1 508 ссылок из YM Liberty.
- `docs/music/CELIKOM-MUSIC-CATALOG-POTENTIAL-20261201.csv` — новый плоский список 67 аудио-backed кандидатов.
- `docs/music/CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv` — новый deduplicated список 201 уникального source ID; все 323 исходные записи/свидетельства сохранены в JSON.
- `docs/music/CELIKOM-MUSIC-CATALOG-IMPORTABLE-20261201.csv` — пока только заголовок. Это намеренно: ни один внешний кандидат ещё не прошёл полный live-check CELIKOM и MP3-проверку.

### Что уже исследовано
- 13 форков/зеркал FckCensorData: `Hazzz895/FckCensorData`, `Diramix/FckCensorData`, `Palgogo/FckCensorData`, `seuyh/FckCensorDataAdditional`, `Soto4ka-37/FckCensorData`, `supremum76/FckCensorData`, `kotzillac/FckCensorData`, `ink-fun/FckCensorData`, `d1343243423234/FckCensorData`, `neohdx/FckCensorData`, `aeviww/FckCensorData`, `ezerskijkosta33-ops/FckCensorData`, `artikl95-source/FckCensorData`.
- Предыдущий fork scan зафиксировал 41 уникальный внешний audio ID.
- `gagayhhad-tech/ym-liberty-db`: 1 508 ссылок на MP3 в Hugging Face dataset `naloz/YMliberty`; 61 ID в `reports.json`.
- 25 ID YM Liberty отсутствуют в каноническом FkCensorData manifest; 8 из них не обнаружены в деревьях проверенных FckCensorData forks.
- `pankshaman/ym-liberty-db` — зеркало с теми же основными blob-файлами, не считать независимым источником.
- `gagayhhad-tech/ym-liberty-bot` — инструмент управления базой, не аудиокаталог.
- `Sup4ik-cmd/ymc-replacements`: 130 manifest entries, 73 audio files, 64 записи с synthetic/deleted ID и play_id mapping; 6 прямых audio candidates вынесены в предварительный список.
- `seuyh/FckCensorDataAdditional`: 21 аудиофайл в дереве, но только 14 ID в list metadata.

### Текущие цифры внешнего скана
- 67 уникальных audio-backed внешних кандидатов.
- 0 пересечений по ID с 2 226 каноническими manifest/pre-excluded ID.
- 0 пересечений по ID с последними 63 импортированными песнями.
- **Это не значит, что они уже импортируемые:** live CELIKOM duplicate check и полная проверка аудио для них ещё не выполнены.
- Из 67 кандидатов 13 попали в отдельный shortlist с artist/title.
- 323 manual source records соответствуют 201 уникальному source track ID:
  - 49 community reports без прямой аудиоссылки;
  - 86 metadata/list entries без найденного аудиофайла;
  - 64 synthetic/deleted ID, где нужен target mapping;
  - 64 записи с play_id mapping и ручной проверкой MP3;
  - 60 аудиофайлов без автоматически установленного artist/title.
- В manual CSV источники дедуплицированы по source ID, но все уникальные source URLs сохранены; исходные 323 записи остаются в JSON.

## 4. Где именно остановились

Исследование источников и первичная сводка уже записаны в Git. Созданы три рабочих CSV:
- `POTENTIAL` — 67 внешних аудио-кандидатов со ссылками.
- `MANUAL_RECOVERY` — 201 уникальный ID с причинами и всеми известными ссылками.
- `IMPORTABLE` — пустой шаблон, потому что финальная проверка ещё не сделана.

**Последняя точка:** источники собраны и структурированы, но 67 потенциальных аудио-кандидатов ещё не прогнаны по live CELIKOM и не скачаны/проверены индивидуально. Полный каталог ещё не готов.

## 5. Следующие действия — продолжать с этой точки

1. Сначала прочитать файлы из раздела 3, особенно `EXTERNAL-SOURCE-SCAN`, `CANONICAL-PREFLIGHT`, `POTENTIAL`, `MANUAL-RECOVERY`.
2. Продолжить discovery новых источников: GitHub forks/mirrors, поиск по именам репозиториев, code search, Hugging Face datasets, другие публичные аудиохранилища. Не ограничиваться уже найденными 8 root sources.
3. Для каждого нового источника фиксировать repository/dataset, commit или версию, прямые ссылки, file path, blob/hash, размер, ID и метаданные.
4. Разобрать 67 потенциальных кандидатов:
   - получить правильный artist/title и реальный Yandex Track ID;
   - выполнить read-only live CELIKOM сверку по ID и нормализованным artist/title;
   - проверить tracks, track_requests, tombstones, историю импортов и exceptions ledger;
   - скачать файл из закреплённого источника;
   - проверить, что это корректный MP3, MIME, декодирование, длительность, размер, SHA-256 и source blob/hash, если доступен.
5. Если все проверки прошли — добавить запись в `IMPORTABLE.csv` со всеми ссылками и результатами. Если нет — добавить/обновить запись в `MANUAL_RECOVERY.csv` с точной причиной и альтернативными ссылками.
6. Разобрать 230 synthetic canonical IDs и 64 Sup4ik play_id mapping: найти реальные Yandex target IDs. Не использовать synthetic ID как Yandex track ID без доказательства.
7. Продолжать искать новые источники, пока есть что исследовать. Никаких искусственных лимитов и подсчётов «партии из 200».
8. Вести обновлённую документацию и checkpoint после крупных проходов, чтобы следующий чат продолжал по зафиксированному реестру, а не заново искал те же репозитории.

## 6. Технические ограничения и безопасность

- Репозиторий: `manufact-test/nomusic`; производственная ветка: `main`.
- Сервер: FlokiNET Romania VPS III.
- БД: `celikom_cutover_20261124`.
- Audio storage: `/srv/celikom/data/candidate-20261124/audio`.
- Импорт — только через защищённый GitHub Actions workflow и существующий механизм.
- Никогда не запускать import mode для этой задачи. Никаких DB writes, approvals, activation или batch ledger changes.
- Не использовать текущие `PREPARE_ONLY`/`PREPARE_AVAILABLE` как универсальный unbounded scanner: существующий engine рассчитан на старый batch flow с ограничением 200. Для полного каталога сначала реализовать отдельный read-only scan/preflight, не затрагивающий production DB.
- `.github/deploy/floki-music-batch-request.sh` сейчас установлен в `MODE=AUDIT_ONLY`; последний запуск был read-only. Не менять его ради каталогизации без необходимости: workflow реагирует на изменение request-файла.
- Документационные изменения в `docs/` не должны запускать импортный workflow.
- Не сбрасывать и не переписывать журнал исключений. Текущий общий счётчик — 2165.
- Не одобрять новые записи автоматически.
- Не использовать ручную загрузку файлов на сервер.
- Не считать наличие ссылки доказательством пригодности файла или отсутствия трека в CELIKOM.

## 7. Критерий завершения каталога

Работа завершена не по достижении определённого количества песен, а когда:
- все найденные источники/зеркала/версии зафиксированы;
- каждый source ID имеет статус и ссылки;
- все кандидаты разделены на IMPORTABLE или MANUAL_RECOVERY с объяснимой причиной;
- в IMPORTABLE находятся только песни, прошедшие live duplicate check и реальную проверку аудио;
- ручной список содержит все известные source URLs, target ID mapping и причины проблем;
- в документации есть итоговый checkpoint и ссылки на файлы.

После этого владелец сам решит, когда и сколько песен импортировать.


---

## Актуальное дополнение — 2026-12-01 16:10 UTC

Не начинать сканирование заново. После прохода на 73 кандидата выполнена отдельная проверка ID3 и независимого музыкального metadata.

**Новый фактический результат:**
- 47/73 файлов прошли аудиопроверку.
- После дедупликации CELIKOM осталось 26 уникальных валидных аудиокандидатов.
- 15 кандидатов имеют явные Yandex track URL + artist/title в закреплённых README внешних репозиториев.
- В 11 остальных файлах проверены ID3-теги; в 4 восстановлены artist/title.
- Итого 19 уникальных аудиокандидатов с метаданными и независимым подтверждением. 7 уникальных валидных файлов пока без метаданных.
- Для 13/15 README-кандидатов есть точные совпадения HitMoz по исполнителю/названию/длительности. Два оставшихся подтверждены другими публичными музыкальными каталогами.
- Четыре ID3-кандидата также сверены с публичными каталогами; для `113903143` и `72676433` есть дополнительные точные HitMoz-совпадения.
- Ни одна запись не импортирована; production DB/ledger/queue не изменялись.

**Ключевой сетевой вывод:** оба API-хоста `api.music.yandex.ru` и `api.music.yandex.net`, а также POST/GET/search варианты возвращают HTTP 451 с datacenter IP. Публичный CORS proxy приостановлен (503). Не повторять перебор этих же endpoint-ов.

**Следующий шаг:** получить успешную read-only live-проверку 19 ID через российский пользовательский/резидентный маршрут. До этого IMPORTABLE остаётся 0. Не менять статусы только на основании README/ID3/HitMoz.

Полный отчёт: `docs/music/CELIKOM-MUSIC-CANDIDATE-CORROBORATION-20261201.md`.

CSV:
- `docs/music/CELIKOM-MUSIC-CATALOG-CORROBORATED-20261201.csv`
- `docs/music/CELIKOM-MUSIC-ID3-METADATA-RECOVERY-20261201.csv`

Проверки:
- Каталоговый scan: https://github.com/manufact-test/nomusic/actions/runs/46681311580
- Yandex API probe: https://github.com/manufact-test/nomusic/actions/runs/46685619359
- ID3 + HitMoz: https://github.com/manufact-test/nomusic/actions/runs/46687776135


### Финальная проверка тегов — 2026-12-01 16:14 UTC

Проведён ещё один пакетный проход по тем же 11 уникальным аудиофайлам: ID3v2, ID3v1 и APEv2. Новых artist/title не найдено. Четыре найденные ранее записи подтверждены; семь файлов остаются без полезных метаданных. У ID `106476833` есть только бесполезное поле year=0.

Запуск: https://github.com/manufact-test/nomusic/actions/runs/46688674908

Дальше не повторять извлечение тегов. Для семи файлов нужен аудиофингерпринт/другой источник метаданных. Главный блокер для 19 уже идентифицированных кандидатов всё ещё только live Yandex ID check из российского пользовательского/резидентного маршрута.
