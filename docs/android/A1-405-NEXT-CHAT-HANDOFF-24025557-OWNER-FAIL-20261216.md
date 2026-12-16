> **CURRENT ENTRYPOINT — 17.12.2026:** do not follow the historical instructions below as current work orders. The authoritative handoff is [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md); the consolidated task/regression history is [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md). This 24025557 owner-fail handoff is historical. Its corr=106 evidence is retained in the 17 Dec ledger; current work starts from 24025560 owner-result verification. Verify the live branch HEAD before acting.

---

> **SUPERSEDED 16.12.2026:** latest owner report is audio replacement FAIL after APK 24025559. Follow [A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md](A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md) first.  
>
> **Correction to historical wording:** 24025557 was not confirmed by the owner as audible working audio. Its 7 FileInfo DTO_PATCH events are diagnostic counters only. Do not use 24025557/24025559 as a known-good audio rollback. Frozen audio source baseline remains 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261.
>
# CELIKOM Android A1-405 — передача после owner FAIL APK 24025557

> **Единственное актуальное ДЗ следующему чату.** APK 24025557 проверена владельцем на HONOR 50 и НЕ решила задачу. Не начинать с нуля, не просить старые диагностики, скриншоты или повторное описание. Новая диагностика 24025557 уже приложена в текущем разговоре: CELIKOM-A1-Diagnostics-1797433281114.txt. Приватный TXT не коммитить в GitHub.

## 0. Первое сообщение следующему чату — прочитать и выполнить

Продолжаем CELIKOM Android A1-405.

Последняя owner-проверенная APK — **24025557**. Пользователь сообщает: песни, которые уже есть в CELIKOM, в основном определяются как имеющие версию; песни, которых нет в библиотеке, по-прежнему остаются неразрешёнными/не найденными. При этом есть конкретный сбой: наша песня **«Хлоп-Хлоп» — GUF, Птаха** из нашего альбома тоже не определяется и постоянно получает ошибку проверки, хотя она уже есть в нашей библиотеке.

Владелец прислал точную ссылку на эту песню. **Не проси скриншот и не проси повторно назвать трек.** Используй ссылку и ID:
- Yandex Music: https://music.yandex.ru/album/62048/track/42498648
- Yandex album ID: 62048
- Yandex track ID: 42498648
- По словам владельца, это именно запись из нашей библиотеки CELIKOM; в последней диагностике она соответствует последней проверке corr=106.

**Первая задача — разобраться с фактической причиной NOT_INDEXED и исправить вариант №2 в status-only слое, если это возможно в рамках разрешений.** Не меняй тексты статусов вместо исправления поиска. Не делай промежуточные APK. Нужна одна полноценная версия только после исправления и всех интеграционных проверок.

## 1. Репозиторий и точка старта

- Репозиторий: https://github.com/manufact-test/nomusic
- Единственная рабочая ветка: experiment/android-a1-405-combined-owner-honor50-20261214
- Текущий HEAD на момент передачи: bf45c2946e1405b5f42a0cc7cf3f6087d967144b
- APK 24025557 source/label correction commit: bf45c2946e1405b5f42a0cc7cf3f6087d967144b
- Build-only run 49819185403: SUCCESS; artifact 17011960300.
- Test-only run 49819185396: SUCCESS.
- Android source compile run 49819185414: SUCCESS.
- Owner runtime на HONOR 50: FAIL по основной задаче. Успешная сборка и CI не означают, что проблема решена.

Предыдущие handoff-документы:
- История после APK 24025554: A1-405-NEXT-CHAT-HANDOFF-24025554-OWNER-DIAGNOSTIC-20261216.md (теперь исторический).
- Карта трёх вариантов и ограничения: A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md.
- Технический аудит: A1-405-TECHNICAL-AUDIT-24025550-20261216.md.

## 2. Что доказано последней диагностикой 24025557

Файл: CELIKOM-A1-Diagnostics-1797433281114.txt, 3291 строка. В нём есть WINDOW_BUILD_VERSION reason=V24025557.

Status-only metadata lookup выполнен для шести текущих песен:
- corr=60 → UNKNOWN / NOT_INDEXED.
- corr=83 → APPROVED, WINDOW_MATCHED_ID=VERIFIED.
- corr=88 → APPROVED, WINDOW_MATCHED_ID=VERIFIED.
- corr=94 → APPROVED, WINDOW_MATCHED_ID=VERIFIED.
- corr=101 → APPROVED, WINDOW_MATCHED_ID=VERIFIED.
- corr=106 → UNKNOWN / NOT_INDEXED. Владелец указывает, что это последняя проверенная песня «Хлоп-Хлоп» по ссылке выше.

Итого: 4 APPROVED, 2 UNKNOWN/NOT_INDEXED. Диагностика обезличена: реальные title/artist/album/track ID в ней не записаны, присутствуют только digest. Нельзя самостоятельно приписывать digest конкретной песне. Связь последнего corr=106 с «Хлоп-Хлоп» дана самим владельцем.

Для corr=60 и corr=106:
- HTTP завершился успешно с JSON_RESPONSE.
- Callback был доставлен в MAIN.
- METADATA_HTTP_RESULT получил UNKNOWN с reason=NOT_INDEXED.
- METADATA_RESOLUTION получил тот же UNKNOWN/NOT_INDEXED.
- WINDOW_STATUS_APPLY=APPLIED.
- UI получил WINDOW_STATUS_PAYLOAD=UNKNOWN; обе CTA закрыты (CTA_S0_U0).
- HTTP занял примерно 117 мс для corr=60 и 76 мс для corr=106.

Для corr=83/88/94/101 сервер вернул APPROVED, и Android получил VERIFIED catalogue ID.

**Вывод:** это не общий сетевой сбой, не потерянный callback и не ошибка отображения ответа. Клиент отправляет metadata-запрос, сервер отвечает, клиент применяет результат. Для двух наборов метаданных сервер не находит уникальную строку каталога. Не пытайся исправить это очередной заменой текста UNKNOWN.

Не исследуй и не используй для этой задачи события FILEINFO_BIND / MAINLINE_PLAYBACK_TRACE: это отдельные защищённые цепочки и они не объясняют status-only HTTP result.

## 3. Конкретный трек «Хлоп-Хлоп» — обязательный контрольный кейс

Используй уже предоставленную ссылку:
https://music.yandex.ru/album/62048/track/42498648

Найди именно существующую запись этого трека в нашей библиотеке CELIKOM по Yandex service track ID 42498648 и сравни её с metadata, которые Android реально передаёт в status-only запрос:
- title;
- artist;
- album;
- duration_ms.

Не путай название песни и название альбома. Альбом — отдельное поле. Не проси скриншот карточки: он не даст дополнительных данных, которых нет в ссылке и в самой записи каталога.

Сравни поля по отдельности и установи точную причину, почему metadata resolver не находит строку:
- неверно/неполно извлекается одно из полей из уже выбранного текущего трека;
- различается формат исполнителей или порядок имён;
- отличается название альбома/издания;
- длительность выходит за допуск;
- в каталоге отсутствует ожидаемая строка либо есть другая неоднозначность.

Не угадывай, какое поле виновато. Нужен доказанный diff фактических значений. Не подменяй данные трека значениями, найденными в сторонних музыкальных каталогах, если они не совпадают с записью CELIKOM.

## 4. Что делает текущий вариант №2

Status-only цепочка уже получает метаданные отображаемой песни:
- NativeCelikomWebPanel.publishSongState() передаёт song.title, song.artist, song.album, song.durationMs в windowPresence.observe().
- NativeWindowSongPresence использует metadata resolver, когда нет подтверждённого Publisher Track ID.
- Клиент пробует исходный tuple и ограниченные канонические варианты Unicode NFC/NFD и whitespace.
- Серверный TrackUploadStatusService.resolveMetadata() требует точного совпадения title + artist + album и допускает разницу duration не более ±1500 мс.
- Ровно одна строка каталога возвращает service_track_id и её status.
- Ноль совпадений возвращает UNKNOWN/NOT_INDEXED без ID.
- Несколько совпадений возвращают UNKNOWN/AMBIGUOUS без ID.

Ссылки на исходники:
- Android status resolver: android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeWindowSongPresence.java
- Android status consumer/request: android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java
- Текущий snapshot/metadata model (только для чтения, не менять): android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCurrentSong.java
- Серверный контракт для понимания уже существующего поведения: server/src/Application/TrackUploadStatusService.php (не менять).

## 5. Что делать дальше — строго по порядку

1. Прочитать этот handoff, карту вариантов и технический аудит. Использовать текущую ветку и текущий HEAD; не повторять исследование с нуля.
2. Проверить status-only код и тесты вокруг передачи title/artist/album/duration. Установить, какие именно значения попадают в metadataStatusPath() и где они могут отличаться от каталожной записи.
3. Разобрать «Хлоп-Хлоп» по Yandex track ID 42498648 как обязательный конкретный пример. Сопоставить реальную запись CELIKOM с Android metadata tuple. Не просить у владельца скриншот или повторное описание.
4. Проверить, объясняет ли найденная причина corr=60 и другие неразрешённые песни. Не обобщать один частный дефект на весь каталог.
5. Если подтверждён дефект только в status-only подготовке/нормализации metadata, внести минимальную правку только в разрешённый слой и добавить regression на этот конкретный кейс плюс общие cases.
6. Проверить, что APPROVED/PENDING/NONE/UNKNOWN остаются правильными, старые/устаревшие callbacks не применяются, а Suggest/Upload открываются только при подтверждённом catalogue ID и корректном статусе.
7. Выполнить полный test-only integration gate и Android source compile. Проверить protected diff.
8. Только после всех PASS собрать одну финальную owner APK выше 24025557, с прежним package/signing identity, UPDATE_EXISTING. Проверить APK, SHA-256, signer, versionCode и выдать прямую ссылку на сам APK. Никаких промежуточных APK.
9. Владелец проверяет одну итоговую APK на HONOR 50; до его результата не объявлять задачу решённой.

Если точную каталожную запись невозможно получить из доступных локальных/репозиторных данных без запрещённого доступа к production server/DB, не выдумывай её содержимое. Зафиксируй этот конкретный блокер и не проси владельца повторно присылать скриншот. Не выполнять скрытые операции с production server/DB.

## 6. Как трактовать песни, которых нет в нашей библиотеке

Различай два случая:
- Песня есть в таблице tracks, но у неё ещё нет активной версии: при уникальном metadata match сервер может вернуть подтверждённый NONE с catalogue ID; только этот результат может разрешить Suggest, а Upload дополнительно зависит от duration и server can_upload.
- Песни вообще нет в каталоге либо точное соответствие не найдено: NOT_INDEXED/UNKNOWN без catalogue ID. Это не доказательство NONE. Не присваивать случайный ID, не открывать Suggest/Upload и не выдавать «ещё не загружена» без подтверждённого ID.

Цель — чтобы песни, которые реально есть в CELIKOM, определялись корректно; а отсутствие песни в каталоге не маскировалось ложным NONE. Проверить несколько известных песен из каталога и несколько песен вне каталога. Не считать, что все неизвестные песни должны получать одинаковый статус без проверки их наличия в tracks.

## 7. Тексты статусов

Пользователь отдельно потребовал: **не придумывать новые названия статусов**. У компьютерной версии и расширения есть собственные согласованные формулировки; использовать именно существующие тексты соответствующей платформы. Не копировать автоматически текст одной платформы в другую и не создавать новые фразы. Сначала найти действующий источник строк в коде клиента. Текущие коммиты 24025555–24025557 меняли в основном подпись UNKNOWN/NOT_INDEXED, но не исправляли поиск; больше не делать текстовых косметических коммитов вместо исправления resolver.

## 8. Жёсткие границы — обязательны

- Продолжаем только вариант №2.
- Вариант №3 (status-alias index) НЕ начинать.
- Не менять музыку, аудиоподмену, original playback, audio pipeline, audio grants.
- Не менять FileInfo, Cipher, MediaSession, current-song producer/identity, playback.
- Не менять Passport, Android Account, vendor XAPK, package, signing identity.
- Не менять production server и БД; не запускать deploy, migrations, SQL writes или maintenance operations.
- Не использовать MediaSession song.id как Publisher/service_track_id без отдельного подтверждённого контракта.
- Не превращать NOT_INDEXED/UNKNOWN/AMBIGUOUS в NONE.
- Не открывать CTA без verified catalogue ID.
- Не создавать дополнительные APK «для диагностики» и не просить владельца делать десятки тестов.
- Не делать PR/merge/rebase/cherry-pick или новую ветку.
- Не менять пользовательские тексты без необходимости и без проверки существующих формулировок.

## 9. Условия завершения

A1-405 не считается завершённой, пока:
- причина NOT_INDEXED для «Хлоп-Хлоп» установлена, а если доступ к каталожной записи запрещён — точно зафиксирован блокер;
- остальные known catalogue tracks и out-of-catalogue cases проходят status matrix;
- APPROVED/PENDING/NONE/UNKNOWN и обе CTA соответствуют контракту;
- полные интеграционные тесты и Android source compile PASS;
- protected diff не содержит изменений защищённых слоёв;
- собрана одна финальная signed APK и проверены package/version/hash/signer;
- владелец подтвердил результат на HONOR 50.

Пока это не выполнено: IN PROGRESS / OWNER ACCEPTANCE PENDING.
