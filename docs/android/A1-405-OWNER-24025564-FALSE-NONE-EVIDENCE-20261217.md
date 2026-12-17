# CELIKOM A1-405 — owner evidence 24025564: ложный NONE, открытые кнопки

**Актуальность:** 17.12.2026. **Статус:** HONOR 50 / OWNER FAIL по статусу; это НЕ свидетельство регрессии аудиоподмены. [Актуальное ДЗ](A1-405-NEXT-CHAT-HANDOFF-20261217.md).

## Приложения и UI-результат

- Raw diagnostic: `CELIKOM-A1-Diagnostics-1797498458839.txt`, 435217 байт, около 3290 строк, SHA256 `78c61634411ba442e666e4639fee0ed3fd9fbf23625a2729993642d21f414a41`. **Не коммитить raw**.
- `Screenshot_20261217_120630.webp`: «Моя волна», «Сверху видно всё (feat. TanDem Foundation)» — GUF, Tandem Foundation. UI: «Версия песни CELIKOM ещё не загружена», обе CTA выглядят доступными.
- `Screenshot_20261217_120711.webp`: альбом «Олд клаб», «Кокаин 2025 (Remastered)» — Не будите спящих. Тот же ошибочный UI и открытые CTA.
- Owner сообщает, что обе версии уже есть. Требуется read-only проверить точные существующие записи и активность, прежде чем объявить их status=APPROVED SQL-фактом.
- Owner подтвердил, что «Хлоп-Хлоп» после версии 24025564 обнаруживается правильно.
- **Факт опасного UI/CTA пути доказан; факт реально отправленных/созданных POST-дублей пока НЕ доказан.**

## Точный статусный trace (1-based номера строк в raw TXT)

**Build marker:** `V24025564` — строки 614, 804.

**Существующие правильные проверки:** `corr173/rev21/duration236090`: metadata APPROVED 637, CTA_S0_U0 641. `corr179/rev22/duration177240`: APPROVED 827, CTA_S0_U0 831. `corr189/rev24/duration204800`: APPROVED/CTA_S0_U0 1176. `corr194/rev25/duration163360`: первая metadata NOT_INDEXED 1294, canonical retry 1295, затем APPROVED 1303–1304 и CTA_S0_U0 1308; повтор при refresh 1360–1374. Duration 163360 совпадает с «Хлоп-Хлоп», но privacy-safe лог НЕ доказывает название только по длительности.

**Сбой corr184/rev23/duration226920:**
- 938: CHECKING/CTA_S0_U0;
- 956: metadata UNKNOWN/NOT_INDEXED; 957 canonical retry; 965 снова UNKNOWN/NOT_INDEXED; 968 METADATA_RESOLUTION UNKNOWN/NOT_INDEXED;
- 979: `WINDOW_EXACT_RESULT=NONE`; 980: `WINDOW_MATCHED_ID=VERIFIED` — статусный ответ, **не доказательство происхождения canonical Yandex ID**;
- 983: **`WINDOW_STATUS_PAYLOAD=NONE;reason=CTA_S1_U1`**;
- 1017–1059: после refresh цепочка повторяется, снова CTA_S1_U1.
- `rev23` показывает реальную ошибку допуска действий после неуспешного metadata lookup. Причина может быть и в метаданных, и в ID/edition/активности. Ни одно не объявлять доказанным без read-only cross-check.

**Пропуск в диагностике:** строка 385 `TAIL_DROPPED_BYTES_473505_EVENTS_2242`. Лог не содержит raw title/ID, только хеши/digest; из одного `rev23` нельзя строго вывести, к какому из **двух скриншотов** он относится. Ни названия, ни numeric fallback ID не восстанавливать догадками.

## Привязка к исходникам и угрозе

`NativeWindowSongPresence`: после metadata NOT_INDEXED берёт `NativeYandexTrackLink.trackId(songId)` и вызывает exact `tracks/version-status`. `publisherForStatus` использует этот fallback в action path. Валидность numeric parser ≠ provenance Yandex Track ID. Исторический Media3 alias `280` НЕ доказывает, что в 24025564 fallback запрашивал 280.

`TrackUploadStatusService.resolveMetadata`: SQL exact title/artist/album + duration ±1500; NOT_INDEXED означает отсутствие exact unique row, не отсутствие версии. `state(service,id)`: NONE только для проверенного **переданного id**. `TrackRequestService` и `UploadService` проверяют дубли по переданному track_id. Если неверен ID, защита от дубля действительной песни может не сработать. Сервер/БД пока только аудит, без изменений.

**Acceptance:** вернуть APPROVED и закрыть CTA для всех показанных существующих песен, не сломав настоящее NONE/CTA_S1_U1 обычной отсутствующей My Wave и не затронув аудиоподмену, UI, Account/Passport. До этого 24025564 = status owner FAIL.
