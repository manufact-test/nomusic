# CELIKOM A1-545 — signed ArtistSummary metadata correlation (SOURCE-ONLY)

**Дата:** 25 декабря 2026 года.  
**Статус:** исходный код и проверки A1-545 готовы в `main`. Публичный CELIKOM 100.24 не изменён. **Новый APK не собирался; versionCode не повышался; Floki/OTA не запускались.** Перед следующим build/deploy требуется отдельное разрешение владельца.

## 1. Текущий публичный baseline

- **PUBLIC STABLE:** CELIKOM 100.24 / `versionCode=24025652`, package `pro.celikom.yandex.nativeclonelab`, режим `UPDATE_EXISTING`.
- APK: 72 581 158 байт; SHA-256 `0e9d9b27f7afc513d51723e09d3ec480ee13fd7bead35b6407ece5b61bdffa69`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Source build commit: `258cf645104c9c92255924dcd750723510d4a398`.
- Проверенные release runs: signed build [51667559358](https://github.com/manufact-test/nomusic/actions/runs/51667559358), independent verify [51668479015](https://github.com/manufact-test/nomusic/actions/runs/51668479015), isolated Floki CI [51668615394](https://github.com/manufact-test/nomusic/actions/runs/51668615394), owner approval [51668728708](https://github.com/manufact-test/nomusic/actions/runs/51668728708), root publication + public HTTPS [51670036913](https://github.com/manufact-test/nomusic/actions/runs/51670036913), offline safety [51670036965](https://github.com/manufact-test/nomusic/actions/runs/51670036965). Все SUCCESS. Root log подтвердил exact APK intake, owner-approved marker, public feed и HTTPS bytes. Отдельный timer-active status в этом run не заявляется.

## 2. Что показала диагностика 100.24

Файл владельца: `CELIKOM-A1-Diagnostics-1798147953123.txt`, runtime marker `WINDOW_BUILD_VERSION=V24025652`.

- A1-512: 85 current-period calls, 18 unique, 67 duplicate suppressed; 15 issuer candidates observed.
- A1-513: 85 join attempts, 11 exact chains, 11 complete core ID-B successes, 74 rejected/incomplete. Это результат точной ID-B цепочки, а не доказательство правильности каждой песни на слух.
- A1-530: 85 reads, 12 selected frames, 0 Factory probes, 13 child events retained, 12 prepared selected-DataSource events/frames retained, без evictions. Gate histogram: 1 `ORIGINAL_SELECTED_TRACK_ID_DOES_NOT_MATCH_CREATOR_SETTER`, 73 `SELECTED_MEDIAITEM_UNAVAILABLE`, 11 `EXACT`.
- Все 12 selected frames показывают первый элемент оригинального Track artist list как `ru.yandex.music.data.audio.c`. Старый extractor принимал только `ru.yandex.music.data.audio.b`; поэтому `a1537_source_artist_shape=ARTIST_ITEM_NOT_SIGNED_TYPE`, artist был `NONE`, source metadata оставались partial.
- Selected `Of6→gg6` metadata тоже partial. MediaSession snapshots местами отстают от source Track; это не доказательство смещения ID-B и не используется как fallback.
- 11 точных ID-B кандидатов: `37684130`, `73495731`, `42890427`, `135676676`, `121004904`, `139310723`, `93843043`, `159282437`, `124665342`, `104190634`, `145608397`. Первый кадр с candidate `43282113` исключён: setter отсутствует, creator/setter gate не совпал. Все кандидаты всё ещё требуют ручной проверки соответствия реально звучавшим песням.

## 3. Проверка подписанного DEX

Из exact 100.24 owner-signed APK artifact (build run 51667559358) извлечён встроенный Yandex origin APK:
- Размер: 29 803 070 байт.
- SHA-256: `1d0527a1b63e4d6eab7671258ec42a87e6e36b53e2c1f352c25a5b6f8ffb1b56`.

Подтверждено по подписанному DEX:
- `ru.yandex.music.data.audio.c` — отдельная final-модель ArtistSummary.
- Её конструктор содержит параметр `artistTitle`; он записывается в String-поле `extends`.
- `toString()` этой модели читает поле `extends`.
- Поле `finally` соответствует `artistTitleSurrogate`, поэтому оно **не используется** как fallback.
- Ранее поддерживаемая подписанная модель `ru.yandex.music.data.audio.b` сохраняет точное чтение `finally=name`.

Таким образом, причина пропуска Artist найдена в несовпадении ожидаемого и фактического подписанного типа, а не в отсутствии данных в оригинальном Track.

## 4. Что изменено в A1-545

Единственные product-source/test paths в A1-545 commit:
- `A1530IdBSessionAudit.java`
- `A1530IdBSessionAuditTest.java`

Изменения:
1. Добавлен exact signed reader для `audio.c.extends` (`artistTitle`) в оригинальном Track artist list.
2. Сохранена поддержка `audio.b.finally` (`name`).
3. Обе модели допускаются только из того же classloader, с точным подписанным типом и String field. Неизвестный тип, пустое имя, неоднозначное поле и список больше 8 элементов остаются fail-closed.
4. `artistTitleSurrogate` не используется, даже если `artistTitle` пустой.
5. Если прежний exact Period/Source/Child/DataSource/FileInfo issuer chain доказан и `Track.default == creatorKey == setterId`, source metadata сможет стать `EXACT_ORIGINAL_SOURCE_TRACK_METADATA`. Ожидаемые runtime markers: `SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE`, `SIGNED_ARTIST_LIST_C_n`, заполненный `a1537_source_artist`.
6. **A1-544 ID-B core acceptance gate не менялся.** Изменён только диагностический reader metadata; никаких новых ID-B источников, fallback, соседних треков или MediaSession данных не добавлено.

Product-source commit в `main`: `9b28f922e4a6c46964e1929680f75af666fbe0bb`.

## 5. Проверки A1-545

- Source contracts + JVM, no APK: [51674056367](https://github.com/manufact-test/nomusic/actions/runs/51674056367) — SUCCESS.
- Android diagnostic source compile against exact publisher-signed source XAPK + pure-Java regressions, no APK: [51674056395](https://github.com/manufact-test/nomusic/actions/runs/51674056395) — SUCCESS. В логе есть `A1_545_SIGNED_ARTIST_SUMMARY_C_METADATA_CORRELATION_JVM_PASS`; Android diagnostic Java compile завершился SUCCESS; шаг защиты ID-A/status/admin/audio файлов — SUCCESS.
- Private target-generator validation: [51674056477](https://github.com/manufact-test/nomusic/actions/runs/51674056477) — validation SUCCESS, `build-and-deliver=SKIPPED`.
- APK не создавался. Публичный 100.24 не изменён.

## 6. Абсолютные границы

- ID-A полностью неприкосновенен: определение текущей песни, основной Track ID, аудио, подмена, playback, ExoPlayer/Media3/decoder, MAIN/GOLD 24025620.
- Не менять кнопки, статусы, publisher logic, production FileInfo, backend, окна, админку, Windows, сайт, сервер, signing, Update Center, Floki или OTA.
- ID-B остаётся read-only диагностикой. Не подключать его к UI, окнам, API или админке без ручной проверки владельцем и отдельного разрешения.
- A1-545 source-only patch ещё не проверен на HONOR 50. CI/DEX proof не заменяет runtime TXT и ручную сверку с фактически звучащей песней.

## 7. Следующий шаг — только после разрешения владельца

Следующий кандидат при отдельном разрешении: **CELIKOM 100.25 / `versionCode=24025653`**. Сначала подготовить owner-signed private `UPDATE_EXISTING` candidate, independently verify exact APK и остановиться перед Floki/OTA. Не запускать build, не менять owner workflow versionCode и не выкатывать ничего до прямого разрешения владельца.

После разрешённой установки на HONOR 50 владелец прослушивает около 15 песен My Wave обычным образом, сохраняет TXT и отправляет его. Проверить, что 11 exact chains теперь содержат оригинальные Track title/artist/album и `metadata_status=EXACT_ORIGINAL_SOURCE_TRACK_METADATA`; отдельно проверить отказ первого кадра и отсутствие сдвига на соседние песни. Только после ручной проверки ID-B можно обсуждать будущую интеграцию в окна/админку.


## 8. 25.12.2026 — последующий приватный выпуск 100.25

Этот документ фиксирует исходный A1-545 source-only patch. Продолжение выпуска записано в отдельном handoff [CELIKOM-A1-545-10025-OWNER-APPROVAL-WAIT-20261225.md](CELIKOM-A1-545-10025-OWNER-APPROVAL-WAIT-20261225.md). Важное различие: source patch был коммитнут в `9b28f922`, а private 100.25 APK собран из commit `e32df1e6b1806cd11efc312499bf835143e9dc83` после обновления version gate и builder map. APK SHA-256 `c056471cc60b63371228ea7a7c8c5f84dce0e850726f15a1a6173c814a66c1d7`; build [51675961463](https://github.com/manufact-test/nomusic/actions/runs/51675961463), independent verify [51677118482](https://github.com/manufact-test/nomusic/actions/runs/51677118482), isolated CI staging [51677225505](https://github.com/manufact-test/nomusic/actions/runs/51677225505) — SUCCESS. Owner approval [51677543279](https://github.com/manufact-test/nomusic/actions/runs/51677543279) ожидает ручного approve. Публичный stable по-прежнему 100.24; Floki root, OTA и HONOR 50 runtime пока не запускались.
