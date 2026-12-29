# CELIKOM A1-601 — 100.63 / 24025691: stale Suggest receipt reconciliation

**Дата:** 29.12.2026  
**Статус:** приватная owner-signed APK 100.63 / versionCode `24025691` собрана и передана владельцу отдельным APK-файлом. Ручная установка и runtime-приёмка на HONOR 50 пока не подтверждены.  
**База обновления:** CELIKOM 100.62 / versionCode `24025690`. Только `UPDATE_EXISTING`; first install запрещён.

## Состав 100.63

В релиз вошла только задача №2: устранение устаревшей локальной квитанции «Предложение отправлено», когда администратор удалил заявку и сервер подтвердил, что заявки больше нет.

Первоначальная задача №1 — редкое disabled/тусклое состояние внутренней кнопки «Отправить предложение» в обычной форме после ухода с песни и возврата — **не исправлена и остаётся открытой**. Она не должна считаться закрытой из-за выпуска 100.63.

## Задача №2 — устаревшая квитанция после удаления заявки в админке

### Исправление

- Native `publishSongState()` очищает persisted receipt только при реальном доступном status view, не удерживаемом display-only presentation cache, когда `verifiedSerial` строго больше serial, сохранённого вместе с принятым POST, и сервер вернул `requestStatus=NONE`, `audioStatus=NONE`.
- Serial GET, разрешившего POST, сохраняется рядом с квитанцией, переносится при миграции session/account scope и передаётся renderer отдельным top-level полем `suggestionReceiptVerifiedSerial` в `window-status` payload.
- Display-only cache с `verifiedSerial=0` и GET с тем же/старым serial не могут удалить легитимную PENDING receipt после WebView recreation.
- In-memory submitted result очищается только после verified serial новее serial, использованного для принятого POST.
- `PENDING`, `REVIEWED`, `APPROVED`, UNKNOWN, stale или display-only state не трактуются как подтверждённый NONE.

### PR и source history

- PR [#180](https://github.com/manufact-test/nomusic/pull/180), merge commit `55506ee49069cfe6bf66d6e56a306aa62c47080c`: хранение POST baseline и очистка только по более новому verified NONE/NONE.
- PR [#181](https://github.com/manufact-test/nomusic/pull/181), merge commit `52b5e3c65f59bbfeffdd8b7686ee2b1e021b67fa`: baseline serial перемещён в top-level window-status payload, добавлена проверка точной формы payload.
- Build source SHA: `93127e96775b2bc37d71c6114db3d6dad3ba0516`.
- Delivery-cleanup checkpoint: `02e339d495964026c0a9eaa25b4f8cc65ad258fa`. После build SHA восстановлен стандартный workflow доставки и удалён одноразовый recipient certificate; application source не менялся. Последующие коммиты main в рамках передачи изменяют только документацию.

### Приватная APK 100.63

- GitHub Actions [#52562392767](https://github.com/manufact-test/nomusic/actions/runs/52562392767) — SUCCESS.
- Private encrypted transport artifact: ID `18161644767`, `celikom-a1-601-10063-24025691-update-existing-private-encrypted`.
- Владельцу передан отдельный обычный файл `CELIKOM-10063-24025691.apk`, не ZIP.
- Размер: 72 667 174 bytes.
- SHA-256 переданного APK: `582281edd93ba4bd261828925e7e03bf94d3bffe1755d5f120c05e9c31a2f5e1`.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: `UPDATE_EXISTING` поверх 100.62; first install не разрешён.
- Публичного Stable/OTA/Floki/Store/release не было.

Одноразовая конфигурация recipient certificate использовалась только для приватной доставки. После сборки стандартный workflow восстановлен, одноразовый сертификат удалён из репозитория. Публичный plaintext APK в Actions artifact не загружался.

## Задача №1 — отдельное расследование внутренней кнопки Suggest

Предмет расследования — именно внутренняя кнопка `[data-suggest-submit]` «Отправить предложение» внутри открытой формы. Не путать её с верхней кнопкой открытия формы «Предложить песню».

Владелец сообщил, что примерно два раза после ухода с песни и возврата к той же песне внутренняя кнопка была визуально тусклой/disabled; при последующих заходах снова становилась активной. Пользователь уже однозначно подтвердил визуальное disabled-состояние; не переспрашивать это.

Предложенный auto-read при смене song/account identity удалён из production JS и тестов: существующий source CI обнаружил второй `suggest-presence` вместо одного. Не возвращать эту схему. Не добавлять polling, retry loops, timers или GET на каждый payload/переключение.

В renderer состояние внутренней кнопки зависит от:
- совпадения `suggestionReadIdentity` с текущим song/revision/owner/account key;
- `verifiedSerial > suggestionReadBaseline`;
- срока `suggestionReuseValidUntil`;
- актуального `NONE/NONE`.

При изменении song/account identity renderer сбрасывает локальную готовность. `primeSuggestionRead()` работает только при закрытой форме. Открытие формы запускает один существующий `checkSuggestionRequest()`; native `suggest-presence` может повторно использовать свежий verified GET через `resolveVerifiedContributionForSuggest()`, либо запросить read refresh при отсутствии подходящего proof. Эту модель нельзя заменять безусловным запросом при каждом payload/identity update.

Следующий анализ должен установить, почему при конкретном возврате не совпадает read identity / serial / verified reuse или почему native не возвращает `suggest-presence-reused`. Проверять корреляцию по revision, stateSequence, media digest, account scope, verifiedSerial и результату Source check. Не ослаблять exact ID-B/account/owner/POST gates.

## Дополнительная диагностика HONOR 50 — 29.12.2026

В личную Library сохранён новый raw diagnostic:

`/CELIKOM/Android/A1-601/Diagnostics/CELIKOM-A1-Diagnostics-1798552410686.txt`

- 1 672 084 bytes; 5 802 lines.
- SHA-256: `d2144a2acc9bbfbf1c50ee247b53c34814aaa1533937a639159a382c2f744914`.
- Внутри `WINDOW_BUILD_VERSION=V24025690`: лог относится к 100.62, не к 100.63.
- `CELIKOM_SONG_STATUS_TRACE`: 1 062.
- `SUGGEST_PRESENCE_FORM`: 3 (2 OPENED, 1 REUSED).
- `IDB_PRESENCE_GET`: 65 (18 STARTED, 47 SKIPPED).
- `IDB_PRESENCE_REFRESH`: 5 STARTED.
- `WEB_UI_DISPATCH`: 25 STARTED.
- `WINDOW_STATUS_PAYLOAD`: 4 (3 PENDING, 1 NONE).
- `WINDOW_STATUS_APPLY`: 7 APPLIED.
- Два GET skip-события содержат `SOURCE_READY_SESSION_NOT_JOINED`; позже для той же revision встречаются новые exact-ID-B GET. Это направление для read-only сопоставления, но не доказанная причина disabled-кнопки.
- В quality summary указаны 1 875 775 dropped bytes / 5 796 dropped events, 176 compacted events и 264 dropped priority events. Диагностическая сессия неполная.
- В логе нет прямого события, фиксирующего DOM-свойство disabled у `[data-suggest-submit]`. Не выдавать косвенную корреляцию за доказанную причину.

Скриншот сохранён рядом в Library: `Screenshot_20261229_165325.webp`. Он показывает активную зелёную квитанцию «Предложение отправлено» для «Предубеждение и гордость — Марсель», а внизу — отдельную подпись «Версия песни CELIKOM ещё не загружена». Это не кадр отказавшей кнопки и не доказательство состояния disabled.

Ранее handoff ссылался также на `CELIKOM-A1-Diagnostics-1798551108615.txt` (5 466 строк). Не путать два разных файла. Сырые диагностические TXT не коммитить в публичный GitHub.

Если после установки 100.63 появится новая проблема, нужен новый diagnostic TXT именно с `WINDOW_BUILD_VERSION=V24025691`. Текущая диагностика 100.62 не является runtime-доказательством для 100.63.

## Изменённые application files для задачи №2

1. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java` — логика очистки stale receipt; auto-read-on-song-change удалён.
2. `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs` — regression tests для persisted/in-memory receipt; A→B→A auto-read тесты удалены.

## Жёсткие ограничения

- Не менять ID-A/ID-B resolver/identity/proof, `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence`, `ExitCallsiteWitness`.
- Не менять аудиоядро: FileInfo/Cipher/Exo/DataSource/Renderer/MediaPeriod/cache/source selection/queue/preload/Start/Stop/playback/decoder.
- Не менять API/server/admin/auth/site, Windows или Chrome extension.
- Не менять нижний статус аудиоверсии и не смешивать его с Suggest.
- Не добавлять polling, retries, timers, auto-read при смене identity, GET на каждый payload или второй `suggest-presence`.
- Не ослаблять exact ID-B/account/owner/POST gates и защищённые CI/GOLDEN checks.
- Не использовать IDA и не заниматься самостоятельным reverse engineering.
- Не выпускать Stable/OTA/Floki/Store/public release; не удалять приложение и не очищать данные.

## Текущий следующий шаг

100.63 уже собрана и передана. Сейчас никаких новых изменений и сборок не требуется. Следующий чат должен только прочитать проект, PR #180/#181 и диагностику, доложить подтверждённые факты и ограничения, затем остановиться и ждать владельца. Ручная проверка 100.63 на HONOR 50 остаётся за владельцем; не заявлять runtime PASS до его подтверждения.

Актуальное первое сообщение следующему чату: `docs/android/CELIKOM-A1-601-10063-START-NEXT-CHAT-20261229.md`.
