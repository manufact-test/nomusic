# CELIKOM — A1-569/A1-570: bounded wait для точного ID-B и приватная APK 100.40

**Дата:** 27.12.2026. **Репозиторий:** `manufact-test/nomusic`. **Ветка:** `main`.

## Подтверждённая причина

В диагностике приватной 100.39 уже существовали успешные доказательства A1-562/A1-513 для текущих песен. Первая песня получала подтверждение ID-B примерно через 7 секунд, вторая — примерно через 32 секунды после обновления состояния песни.

A1-566 запрашивал `idbIdentity.currentId()` для административной отправки только один раз. Если точное доказательство ещё не было готово, callback сразу возвращал `null`, и предложение/загрузка прекращались с `idb_unavailable`, хотя тот же уже реализованный ID-B становился доступен позже.

Это была ошибка ожидания результата в интеграции A1-566, а не отсутствие или необходимость переделки самого ID-B.

## Что исправлено в A1-569

- Добавлен `NativeIdBSubmissionWait`: повторная проверка уже существующего resolver A1-512/A1-513 каждые 250 мс, максимум 45 секунд.
- Ожидание работает на существующем identity handler. Новых наблюдателей, song detector или audio hooks не добавлено.
- На каждой попытке проверяются тот же snapshot песни, revision, ownerEpoch, активная сессия и account scope.
- После получения ID-B проверяется точный proof через тот же `idbIdentity.currentId()`.
- Смена песни/аккаунта, timeout, невалидный ID или недоступная очередь приводят к отказу. **Fallback на ID-A запрещён.**
- Suggest и Upload используют общий исправленный resolver. Существующий upload handler сохраняет выбранный файл при временной недоступности ID-B.
- Добавлены события `ADMIN_IDB_RESOLUTION: STARTED/READY/FAILED`, без записи сырого ID в события.
- Исправлен trace context для сборки: window metadata callback оставлен на исходном `traceContext(null)`, а административный resolver привязан к уже проверенному snapshot `before`. Это устранило compile regression, не меняя поведение ID-A или audio.

## Source и проверки

- Product source fix commit: `56f35fb5fd38869b3868dbbb2dba6211503e2332`.
- Version guards/private candidate 100.40: `c5fd9f68835843ed6cc88aeeae4731be362c24ee`.
- Final package source snapshot: `ac9da03c10f09fc7744e786f3b81a4c547c46dc9` (последний commit перед APK build; последующие изменения в docs-only handoff не меняют бинарник).
- A1-562 source-only: [52089437528 PASS](https://github.com/manufact-test/nomusic/actions/runs/52089437528).
- A1-563 Android Java compile/JVM/ID-A/WebPanel/ID-B regression: [52089437504 PASS](https://github.com/manufact-test/nomusic/actions/runs/52089437504).
- Private prebuild/full-diff/protected-scope validation: [52089437524 PASS](https://github.com/manufact-test/nomusic/actions/runs/52089437524).
- Owner-signed private build: [52090138650 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52090138650).
- Artifact ID: `17968742477`; exact-scope proof `status=PASS`; one combined APK uploaded.

## Выданная приватная APK 100.40

| Поле | Значение |
|---|---|
| Файл | `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk` |
| Внутренняя версия | **100.40** |
| Android versionCode | `24025668` |
| Android versionName | `2025.10.4 #120.1gpr` (исходный Yandex versionName) |
| Package | `pro.celikom.yandex.nativeclonelab` |
| Размер | **72 626 214 байт** |
| SHA-256 APK | `e44e04465947f4a321f71258d11a2823eea16a59b7674971af625a0e5e3dbf77` |
| Owner signer SHA-256 | `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` |
| Установка | `UPDATE_EXISTING` |
| First install | запрещён (`false`) |
| Product release | `false` |
| GitHub Actions run | `52090138650` |
| GitHub artifact | `17968742477` |

Постоянный owner signer сохранён. SHA-256 фактически извлечённого APK совпал с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`.

## Что CI не подтверждает

В `BUILD-PROVENANCE.json` явно указано:

- `build_mode=PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`;
- `native_runtime_tested=false`;
- `audio_tested=false`;
- `first_install_authorized=false`;
- `product_release=false`.

Следовательно, APK собрана и подписана, но runtime-работа на HONOR 50 ещё не доказана. Не заявлять, что первая песня или admin POST уже исправлены на устройстве, пока не получена свежая диагностика.

## Следующий шаг — HONOR 50

1. Установить приватную 100.40 поверх установленной CELIKOM 100.39. **Не удалять приложение и не очищать данные.**
2. Проверить обычное воспроизведение и переключение треков.
3. Отправить предложение песни и проверить, что запись/ссылка в админке ведёт на тот же трек Яндекс Музыки.
4. Проверить информационные статусы и, если возможно, загрузку версии.
5. Прислать свежий diagnostic TXT. Следующий разбор — read-only до отдельного решения о новых правках.

## Что не менялось

- ID-A: детекция песни, publisherTrackId, кнопки, разрешения и action gates.
- Само доказательство ID-B A1-512/A1-513 и аудиоядро: ExoPlayer/Media3, Source/Period/DataSource, FileInfo, Decoder, PCM, AudioTrack, Start/Stop и «Моя волна».
- NativeCustomerUpload/FileInfo semantics, backend/API/БД/admin, Windows, Chrome extension, сайт и production.
- Подпись, package identity, Stable, OTA, Floki и публичное распространение.

**Публичная Stable остаётся 100.31 / 24025659. Новую APK до анализа HONOR 50 diagnostic TXT не выпускать.**
