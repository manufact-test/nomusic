# A1-405 — HONOR 50, третий owner TXT: пять подряд missing Publisher ID, 14.12.2026

## Файл и качество доказательств

- Owner TXT: `CELIKOM-A1-Diagnostics-1797270527092.txt`. SHA-256 `59a4262aa79b96a4280280b8a15d0f018b62d39885ea273e0d6a884cf4fe3e47`; 304972 байта, 2464 строк; raw TXT **не коммитить** в репозиторий.
- Владелец: в «Моей волне» 4–5 собственных песен почти подряд оставались на ожидании; треки, которых нет в каталоге CELIKOM, определялись нормально. Это **наблюдение владельца**: TXT специально не содержит названий, а SHA-трасса не доказывает каталог каждой ревизии.
- `MAINLINE_DIAGNOSTIC_SESSION_QUALITY`: PREFIX_BYTES_32657, TAIL_BYTES_147126, TAIL_DROPPED_EVENTS_0, TRUNCATED_EVENTS_0, TOTAL_EVENTS_1034. Ключевые события 1–16 и `OWNER_EXPORT_SNAPSHOT` сохранены без reported tail loss; не трактовать это как 100% logcat coverage.
- 290 `CELIKOM_SONG_STATUS_TRACE`, 41 MEDIASESSION_SNAPSHOT (включая 1 NO_CURRENT_SONG), 4 `FILEINFO_CAPTURE` и **все 4 `FILEINFO_BIND BOUND`**, 37 `FILEINFO_BIND NO_MATCH/NO_UNIQUE_CANDIDATE`, 4 `FILEINFO_IDENTITY_WAIT`.
- 7 PRESENCE_REQUEST, 7 HTTP STARTED/COMPLETED, 3 PRESENCE_CALLBACK APPLIED, 4 STALE_DROP/REQUEST_SEQUENCE_CHANGED. 29 `PRESENCE_DECISION SKIPPED/NO_EXACT_PUBLISHER_TRACK_ID`; 6 verified cache hits. Отказ сети/сервера не является причиной 11–16: presence HTTP там вообще не стартовал.
- `OWNER_EXPORT_SNAPSHOT` строка 1021: **revision=16**, outcome=WAITING, owner_epoch=1, media_digest=e72aede308562334, publisher_digest=NONE, duration_ms=11569, reason=NO_EXACT_PUBLISHER_TRACK_ID. Экспорт сделан при существующем текущем Snapshot. `session_digest=NONE` в export **нормален**: `emitCurrentSongStatusTrace()` намеренно строит Context с session=null; это не подтверждает исчезновение MediaSession.
- В 16 сменах лишь четыре FileInfo захвата. Длительности metadata→captured при успешной привязке: rev2 **452 мс**, rev4 **9003 мс**, rev8 **497 мс**, rev10 **731 мс**. Все 4 исходных FileInfo запроса `prefetch_proven=0`; нет доказанного next-track prefetch.
- **Серия без exact ID**: rev11, 12, 13, 14, 15, 16 — нет ни одного `FILEINFO_CAPTURE`, ни `FILEINFO_BIND BOUND`, ни `PRESENCE_REQUEST`. Rev11–15 короткие (часть быстрых переключений), rev16 оставалась в WAITING 11.6 с при экспорте.
- Ранее незавершённые rev1, 3, 5, 6, 7, 9 тоже не имеют FileInfo в сохранённых trace; не считать их автоматически отсутствующими версиями — это другая категория (missing identity).
- Два разных `Publisher` digest при одном MediaSession digest: rev2 и rev8 обе media_digest=d90f613e280c9363, но publisher_digest=9747666b6fea8d0a и 1746f5ae77d34ff8. Значит MediaSession ID нельзя считать Publisher ID или использовать его как ключ каталога. Ещё media_digest=e72aede308562334 повторяется в rev4,6,14,16; это не доказательство одного track ID.
- `FILEINFO_BIND NO_MATCH` — это отсутствие уникального **кандидата запроса**, а не 37 потерянных принятых FileInfo ID. Все реально увиденные захваты привязались. Не устранять «NO_MATCH» удалением safety gates.
- WebPanel callback/eval были миллисекундными на незабинденных ревизиях. Backend ответил на реальные запросы ~0.1–0.35 с. Ни UI, ни backend не являются причиной отсутствия Publisher ID. Нет основания утверждать, что Account/Passport prompt исправлен: в этой проверке отсутствует положительный owner confirmation.

## Последовательность ревизий — источник истины

| Revision | Metadata digest | Original FileInfo capture | Bind / presence | Примечание |
| --- | --- | --- | --- | --- |
| 1 | 70b3730b1537fb1f | нет | нет | metadata есть |
| 2 | d90f613e280c9363 | есть | BOUND; APPLIED | 452 мс |
| 3 | 70b3730b1537fb1f | нет | нет | нет id |
| 4 | e72aede308562334 | есть | BOUND; затем STALE_DROP | 9003 мс, почти перед следующим треком |
| 5 | fd4bbc599886d37b | нет | нет | нет id |
| 6 | e72aede308562334 | нет | нет | нет id |
| 7 | 70b3730b1537fb1f | нет | нет | нет id |
| 8 | d90f613e280c9363 | есть | BOUND; APPLIED | 497 мс; иной Publisher digest, чем rev2 |
| 9 | c5c5e78d44ba5f59 | нет | нет | нет id |
| 10 | 69065a0cb339d4cb | есть | BOUND; APPLIED | 731 мс |
| 11 | c5c5e78d44ba5f59 | нет | нет | серия подряд |
| 12 | d90f613e280c9363 | нет | нет | серия подряд |
| 13 | 70b3730b1537fb1f | нет | нет | серия подряд |
| 14 | e72aede308562334 | нет | нет | серия подряд |
| 15 | fd4bbc599886d37b | нет | нет | серия подряд |
| 16 | e72aede308562334 | нет | нет | owner экспорт `WAITING` после 11569 мс |

## Корневая проблема, а не предположение о готовом решении

**Наблюдаемая причина**: для значимой доли playback revisions вообще не происходит Original FileInfo API вызова в доступном hook path. Поэтому `rememberFileInfoRequestTrackId()` не записывает Publisher ID, `bindPendingFileInfoRequestTrackId()` не находит candidate и `refreshCustomerSongStatus()` законно пропускает presence из-за отсутствия exact identity.

**Пока не доказано**: почему Yandex не вызывает этот endpoint на этих треках — возможно кэш, иной путь потока/качества, native source generation, очередь, но log сам этого не доказывает. Не называть кэш доказанной причиной. Сам FileInfo, когда вызывается, работает; простое увеличение TTL, смена таймеров, повтор presence или отключение `NO_UNIQUE_CANDIDATE` задачу не решат.

**Ограничение по предыдущему аудиту**: `docs/android/A1-405-ORIGINAL-FILEINFO-PREFETCH-PROVENANCE-AUDIT-20261214.md` не доказал раннюю семантическую связь ни через подписанную очередь Ynison, ни через Timeline Window, ни через abstract FileInfo API. Не повторять уже опровергнутые допущения.

## Дальше

См. **`docs/android/A1-405-NEXT-PASS-EXACT-PUBLISHER-ID-IMPLEMENTATION-SPEC-20261214.md`** и **`docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md`**. Полный план, локаторы кода, критерии тестов и delivery — там. После этого TXT не нужна новая APK без попытки source-level исправления или доказанного нового способа получить ID.
