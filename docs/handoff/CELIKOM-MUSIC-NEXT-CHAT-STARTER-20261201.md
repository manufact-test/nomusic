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
- В run `46703879342` шаг Yandex ID discovery завершился; provider scan через HitMoz, Hitmos.fm, SoundCloud и YouTube был в работе при последней проверке.
- Сначала проверь статус run и его artifacts. Если run завершился — скачай metadata и все audio batches, разбери raw CSV/JSON, проверь MP3 и SHA-256, сохрани новые результаты в каталоги.
- Если run всё ещё работает — не запускай дубликат. Дождись завершения.
- Если run завершился ошибкой/timeout и artifacts отсутствуют — сначала сохрани уже доступные результаты/логи и только затем организуй продолжение небольшими партиями, не теряя исходные запросы.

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

1. Закончить и разобрать run `46703879342`; не повторять 101-query scan `46694760770`.
2. Добавить все новые проверенные MP3 в `AUDIO_READY`; все нескачанные/неоднозначные результаты и ссылки сохранить в `MANUAL_RECOVERY`.
3. Сопоставить synthetic IDs с реальными Yandex Track ID по результатам Yandex search, FkCensorData, Hitmos и другим источникам. Сохранять все варианты, не выдумывать ID.
4. После synthetic batch продолжить поиск по оставшимся 22 именованным несинтетическим записям, затем восстанавливать метаданные для 94 строк без artist/title.
5. Продолжать искать новые каталоги, зеркала и репозитории. HitMoz HTTP 403 — это блокировка текущего маршрута, а не доказательство отсутствия песен.
6. Работать большими полезными заходами: найденное сохранять сразу, не тратить время на сложные рейтинги и лишние системы оценки.

**Запрет:** никаких импортов, production DB изменений, approvals, requests, tombstones или exceptions ledger. Сейчас только поиск, скачивание, проверка и каталогизация. `IMPORTABLE` остаётся 0 до отдельной команды владельца и независимой read-only проверки CELIKOM.
