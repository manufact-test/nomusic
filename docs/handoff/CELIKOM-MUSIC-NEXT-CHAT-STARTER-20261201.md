# CELIKOM — первое сообщение для следующего чата

Продолжаем пополнение музыкальной библиотеки **CELIKOM**. Это передача непосредственно от предыдущего чата. Не начинай поиск с нуля и не повторяй завершённые проходы.

**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** `main`  
**Первое действие:** проверь фактический HEAD `main`, затем прочитай документы ниже. Не полагайся на старый HEAD из предыдущих чатов.

## 1. Сначала прочитай

1. `docs/music/CELIKOM-MUSIC-SOURCE-QUEUE-20261201.md` — единственная рабочая очередь источников.
2. `docs/handoff/CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md` — полная история и последняя контрольная точка.
3. `docs/music/CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json` — актуальные счётчики и активный источник.
4. `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-NAMED-BACKLOG-RECOVERY-REPORT-20261202.md` — закрытый SoundCloud pass.
5. `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-NAMED-BACKLOG-ARTIFACT-RECEIPT-20261202.json` — runs, artifacts, SHA-256 и полный manifest.
6. `docs/music/CELIKOM-MUSIC-SOUNDCLOUD-VALIDATED-AUDIO-CANDIDATES-20261202.csv` — 15 проверенных MP3-кандидатов, которые нельзя терять.
7. `docs/music/CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv` — центральные 346 записей; 22 именованные строки уже содержат SoundCloud-specific поля.
8. `docs/music/CELIKOM-MUSIC-HITMOZ-V2-RECOVERY-REPORT-20261201.md` — закрытый HitMoz v2 pass; повторять нельзя.

## 2. Где остановился предыдущий чат

Источники №1–6 закрыты для текущих границ. Hitmos.fm и HitMoz не повторять.

### SoundCloud #6 — CLOSED

Полностью обработаны 22 именованные MANUAL_RECOVERY строки / 17 уникальных запросов:
- 635 search results: 19 exact/strong candidates, 4 possible candidates, 612 nonmatches.
- Основной поиск: 490 HTTP 403, 3 DRM-protected rows, 139 обычных несовпадений.
- Direct SoundCloud API fallback проверил 22 уже найденных IDs, без нового поиска; 8 IDs оказались DRM-protected.
- Получено 15 новых MP3: 3 из search pass + 12 через direct API.
- Разбивка: 3 × 9mice «imya2», 3 × CUPSIZE «ты уебалась головой»/альтернативы, 9 × Валентин Стрыкало (пять песен, включая альтернативы).
- Все 15 независимо перепроверены: MP3 codec, ffprobe metadata/duration, полный ffmpeg decode, размер и SHA-256. Все SHA-256 уникальны; совпадений по SHA с 115 AUDIO_READY и 230 synthetic files нет.
- Четыре версии Валентина Стрыкало имеют точное совпадение artist/title с synthetic archive и разницу длительности 48–64 ms. Это возможные одинаковые записи в разных encode; не удалять и не сливать без сравнения аудио.
- Все 22 именованные MANUAL_RECOVERY строки обновлены. 94 строки без artist/title не трогались.
- 15 MP3 сохранены в отдельном candidate catalogue, не AUDIO_READY: SoundCloud IDs не являются Yandex IDs; для части треков Yandex mapping неоднозначен.
- `AUDIO_READY = 115 files / 106 Yandex IDs`; `IMPORTABLE = 0`.

Artifacts:
- Search run: `46742039732`, artifact `15538408016`.
- Direct API fallback run: `46745349099`, artifact `15538534933`.
- ZIP SHA-256 и manifest находятся в artifact receipt. Retention — 14 дней.
- Не повторять SoundCloud named pass и не запускать SoundCloud повторно без нового конкретного маршрута.

## 3. Текущая задача — только источник №7 YouTube

Переходи к YouTube по текущему именованному backlog MANUAL_RECOVERY: **22 source rows / 17 unique artist-title queries**.

Source IDs:
`50941920`, `144713884`, `150160800`, `150838961`, `151855585`, `155095252`, `990304116286`, `990646851468`, `990447539724`, `990447539787`, `990646847007`, `990646858728`, `990646847046`, `990646858770`, `990646847061`, `990646858752`, `990646847070`, `990646858731`, `990646858695`, `155659048`, `42498657`, `71139099`.

Предыдущие YouTube evidence:
- 101-pass: 385 результатов, валидных скачиваний нет.
- Synthetic-230 pass: 110 результатов, валидных MP3 нет.
- Эти полные 101/230 scans **не повторять**. Сначала используй уже сохранённые результаты/artifacts для этих 22 строк, затем выполняй только необходимую targeted работу по YouTube-only scope. Не сканируй снова 101 или 230 позиций.

Правила:
1. Работай только с YouTube. Не запускай другие источники параллельно.
2. Используй уже проверенные AUDIO_READY и SoundCloud candidate evidence, чтобы не создавать дубликаты. Не отбрасывай найденные альтернативы.
3. Сохраняй все найденные страницы, видео IDs, канонические URL, audio URLs, альтернативные версии и сырые результаты.
4. Скачивай всё доступное законным публичным маршрутом. Каждый файл проверяй на формат, декодирование, длительность, размер и SHA-256.
5. Валидные файлы заноси в отдельный source-specific candidate catalogue и MANUAL_RECOVERY. В AUDIO_READY переводить только после проверки реального Yandex target ID и дубликатов.
6. Всё, что не скачалось или не сопоставилось, записывай в failure CSV с URL, ID, статусом и точной причиной.
7. После полного YouTube-only прохода обнови MANUAL_RECOVERY, source queue, source inventory, report и artifact receipt.
8. Только после этого закрывай YouTube и переходи к источнику №8 по очереди.

## 4. Важные ограничения

- Никаких production DB writes, imports, approvals, requests, tombstones или exceptions-ledger изменений.
- `IMPORTABLE = 0`.
- 94 строки MANUAL_RECOVERY без artist/title — отдельная задача восстановления метаданных. Не отправляй их в слепой поиск.
- Не повторяй Hitmos.fm, HitMoz, SoundCloud и завершённые 101/230 scans.
- Новые источники добавляй только в конец очереди.
- Не назначай SoundCloud Track IDs или YouTube video IDs как Yandex Track IDs.
- Не сливай четыре возможных SoundCloud/synthetic дубля без сравнения аудио.

**Начинай с проверки фактического HEAD main и чтения очереди. Затем выполняй YouTube-only работу по источнику №7.**
