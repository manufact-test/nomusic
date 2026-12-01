# CELIKOM — первое сообщение для следующего чата

Продолжаем пополнение музыкальной библиотеки **CELIKOM**. Это передача непосредственно от предыдущего чата. Не начинай исследование с нуля и не повторяй уже завершённые поисковые проходы.

**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** `main`  
**Важно:** перед работой проверь актуальный HEAD ветки `main`.

## 1. Сначала обязательно прочитай

1. `docs/handoff/CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md`
2. `docs/music/CELIKOM-MUSIC-SOURCE-INVENTORY-20261201.json`
3. `docs/music/CELIKOM-MUSIC-EXTERNAL-SOURCE-SCAN-20261201.json`
4. `docs/music/CELIKOM-MUSIC-HITMOS-DYNAMIC-SCAN-20261201.md`
5. `docs/music/CELIKOM-MUSIC-SOURCE-DISCOVERY-20261201.md`

## 2. Что уже сделано

- Канонический каталог содержит **2 457 аудиофайлов**, 2 456 ID в storage manifest. Из них 230 имеют synthetic ID; ещё один файл не имеет storage metadata.
- Полностью завершён динамический поиск по **101 именованной позиции**: Hitmos.fm дал 2 450 результатов, 82 точных строки по 76 запросам.
- Скачано и проверено **93 MP3**: 82 Hitmos.fm и 11 SoundCloud. Аудио найдено для 87 запросов; 5 target mappings неоднозначны, 14 запросов остались без валидного аудио.
- Текущий `AUDIO_READY`: **115 файлов / 106 разных Yandex Track ID**.
- `POTENTIAL`: 82 audio-backed кандидата. `CANDIDATES`: 40 позиций с метаданными.
- `MANUAL_RECOVERY`: **346 записей**: 230 synthetic audio records, 22 другие записи с artist/title и 94 записи без полных artist/title.
- `IMPORTABLE`: 0. Никаких production DB writes, imports, approvals или exceptions-ledger изменений не выполнялось.

## 3. Следующий активный проход — проверить первым

Actions run: https://github.com/manufact-test/nomusic/actions/runs/46703879342

- 230 synthetic source IDs сгруппированы в **229 уникальных artist/title запросов**.
- Предыдущий unbounded run `46702429237` был отменён на этапе Yandex lookup. Не возобновлять его.
- Run `46703879342` завершился успешно. Provider scan обработал 229 запросов: 6 686 source-match rows, 241 exact rows, 226 валидных MP3 для 212 запросов (219 Hitmos.fm + 7 SoundCloud). 17 запросов без скачанного MP3.
- Все 226 MP3 независимо сверены с repack manifest: размер и SHA-256 совпали, пропусков нет.
- Yandex API вернул HTTP 451 для всех 229 запросов; реальных Yandex Track ID этим API не найдено. HitMoz дал HTTP 403.
- Сначала скачай все 9 artifacts (metadata + 8 audio batches), сохрани raw CSV/JSON в репозитории и обогати 230 synthetic строк MANUAL_RECOVERY. Artifacts хранятся 14 дней.
- Не переносить новые MP3 в AUDIO_READY: без реального Yandex Track ID они остаются MANUAL_RECOVERY.

## 4. Важная находка FkCensorData

README каталога `fcensor-data/FkCensorData` содержит 2 288 строк. Сопоставление с 229 synthetic artist/title запросами дало 81 candidate row по 70 запросам:

- 64 точных совпадения title + artist;
- 1 совпадение с пересечением artist tokens;
- 16 совпадений только по title;
- среди 64 точных совпадений 63 ссылки ведут на альбомы и одна — непосредственно на трек.

65 записей MANUAL_RECOVERY уже обогащены данными README: у двух есть track-ID candidate (один exact, один token-overlap), у 64 — album-ID candidates. **Album ID не является Track ID.** Не подставляй album ID в поле Yandex Track ID.

Файл соответствий:  
`docs/music/CELIKOM-MUSIC-FKCENSORDATA-README-MAPPING-SYNTHETIC-230-20261201.csv`

## 5. Как продолжать

1. Сохранить и разобрать artifacts run `46703879342`; не повторять 101-query scan `46694760770` и 229 synthetic queries `46703879342`.
2. Добавить 226 новых MP3 и все provider metadata в 230 synthetic строк `MANUAL_RECOVERY`; не переносить их в `AUDIO_READY`, пока не восстановлен реальный Yandex Track ID.
3. Сопоставить synthetic IDs с реальными Yandex Track ID по результатам Yandex search, FkCensorData, Hitmos и другим источникам. Сохранять все варианты, не выдумывать ID.
4. После synthetic batch продолжить поиск по оставшимся 22 именованным несинтетическим записям, затем восстанавливать метаданные для 94 строк без artist/title.
5. Продолжать искать новые каталоги, зеркала и репозитории. HitMoz HTTP 403 — это блокировка текущего маршрута, а не доказательство отсутствия песен.
6. Работать большими полезными заходами: найденное сохранять сразу, не тратить время на сложные рейтинги и лишние системы оценки.

**Запрет:** никаких импортов, production DB изменений, approvals, requests, tombstones или exceptions ledger. Сейчас только поиск, скачивание, проверка и каталогизация. `IMPORTABLE` остаётся 0 до отдельной команды владельца и независимой read-only проверки CELIKOM.

## Документы следующего этапа

- `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-DYNAMIC-SCAN-20261201.md` — результат завершённого прохода по 230 synthetic audio IDs.
- `docs/music/CELIKOM-MUSIC-SYNTHETIC-230-DYNAMIC-SCAN-SUMMARY-20261201.json` — сводка результатов, artifact IDs и контрольные SHA/size.
- `docs/handoff/CELIKOM-MUSIC-LIBRARY-NEXT-CHAT-20261201.md` — полная передача.

