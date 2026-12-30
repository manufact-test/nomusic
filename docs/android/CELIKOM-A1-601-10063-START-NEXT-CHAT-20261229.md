> **HISTORICAL / SUPERSEDED 29.12.2026:** This A1-601 read-only handoff describes the prior 100.63 Suggest-receipt task. It is superseded by [A1-602 — approved audio must wait for actual playback](CELIKOM-A1-602-10064-APPROVED-AUDIO-ACTUAL-PLAYBACK-GATE-HANDOFF-20261229.md). The current owner has now explicitly authorized the next chat to finish the narrow A1-602 UI task, run the required checks, and prepare one private UPDATE_EXISTING APK. Follow A1-602 and the current NEXT-CHAT.md; do not apply the old read-only-only instruction to the new task. All historical 100.63 facts below remain valid.

# CELIKOM Android — первое сообщение следующему чату
## A1-601 / приватная 100.63 / read-only передача от 29.12.2026

Ты принимаешь текущий Android-проект CELIKOM. Сначала ознакомься с состоянием проекта, документами и приложенной диагностикой. **Сейчас разрешено только чтение. После ознакомления коротко доложи владельцу и остановись. Никаких самостоятельных исправлений или экспериментов.**

## 1. Репозиторий и рабочая линия

- Репозиторий: `manufact-test/nomusic`.
- Каноническая ветка: `main`. Не создавай feature-ветки и не возвращайся к старым веткам.
- Delivery-cleanup checkpoint после сборки: `02e339d495964026c0a9eaa25b4f8cc65ad258fa`.
- Исходный commit сборки 100.63: `93127e96775b2bc37d71c6114db3d6dad3ba0516`.
- Два delivery-cleanup commit после сборки: `a47b3c85059b3826313a9e08c51420d7cbdc59ec` (восстановлен стандартный workflow) и `02e339d495964026c0a9eaa25b4f8cc65ad258fa` (удалён одноразовый сертификат). Сравнение build SHA с delivery-cleanup checkpoint подтверждает, что application source не менялся. Последующие изменения main в рамках этой передачи — только документация.

## 2. Последняя APK — уже собрана и передана

**CELIKOM 100.63 / versionCode 24025691**, приватная owner-signed сборка для обновления поверх 100.62 / 24025690.

- GitHub Actions: [run #52562392767](https://github.com/manufact-test/nomusic/actions/runs/52562392767) — SUCCESS.
- Build source SHA: `93127e96775b2bc37d71c6114db3d6dad3ba0516`.
- Private encrypted transport artifact: `18161644767`, `celikom-a1-601-10063-24025691-update-existing-private-encrypted`.
- Владельцу уже передан отдельный обычный файл `CELIKOM-10063-24025691.apk`, а не ZIP/архив.
- Размер APK: 72 667 174 bytes.
- SHA-256 переданного APK: `582281edd93ba4bd261828925e7e03bf94d3bffe1755d5f120c05e9c31a2f5e1`.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: только `UPDATE_EXISTING` поверх 100.62. First install не разрешён.
- Публичного Stable/OTA/Floki/Store/release не было.

Не запускай новую сборку. Не считай, что 100.63 уже установлена на HONOR 50: владелец ещё не сообщил результат её ручной проверки.

## 3. Что вошло в 100.63

PR [#180](https://github.com/manufact-test/nomusic/pull/180), merge commit `55506ee49069cfe6bf66d6e56a306aa62c47080c`, исправляет только задачу №2: устаревшая локальная квитанция «Предложение отправлено» очищается после более нового подтверждённого exact-ID-B `NONE/NONE`. Serial GET, который разрешил принятый POST, сохраняется с квитанцией; display-only cache или GET с тем же/старым serial не может стереть её.

PR [#181](https://github.com/manufact-test/nomusic/pull/181), merge commit `52b5e3c65f59bbfeffdd8b7686ee2b1e021b67fa`, исправил форму передачи baseline serial: поле `suggestionReceiptVerifiedSerial` находится на верхнем уровне `window-status` payload, который читает renderer. Проверки PR #181 прошли до сборки 100.63.

**Задача №1 остаётся открытой:** редкое визуально тусклое/disabled состояние именно внутренней кнопки `[data-suggest-submit]` «Отправить предложение» в обычной форме после ухода с песни и возврата к ней. Это не верхняя кнопка открытия формы. 100.63 не содержит исправления этой проблемы.

Предыдущая попытка автоматически делать GET при смене song/account identity была удалена из production JS и тестов: она создавала второй `suggest-presence` и нарушала существующий source contract. Не возвращать её.

## 4. Диагностика и скриншот — уже сохранены в личной Library

Открой в личной Library:

`/CELIKOM/Android/A1-601/Diagnostics/CELIKOM-A1-Diagnostics-1798552410686.txt`

- 1 672 084 bytes; 5 802 lines.
- SHA-256: `d2144a2acc9bbfbf1c50ee247b53c34814aaa1533937a639159a382c2f744914`.
- Внутри `WINDOW_BUILD_VERSION=V24025690`: это диагностика 100.62, собранная до 100.63, а не runtime-лог 100.63.
- Trace summary: 1 062 `CELIKOM_SONG_STATUS_TRACE`; 3 `SUGGEST_PRESENCE_FORM` (2 OPENED, 1 REUSED); 65 `IDB_PRESENCE_GET` (18 STARTED, 47 SKIPPED); 5 `IDB_PRESENCE_REFRESH`; 25 `WEB_UI_DISPATCH`; 4 `WINDOW_STATUS_PAYLOAD` (3 PENDING, 1 NONE); 7 `WINDOW_STATUS_APPLY`.
- В двух GET skip-событиях есть `SOURCE_READY_SESSION_NOT_JOINED`, позже для той же revision присутствуют новые exact-ID-B GET. Само по себе это не доказывает причину disabled-кнопки.
- Диагностическая сессия неполная: в quality summary указаны 1 875 775 dropped bytes / 5 796 dropped events, 176 compacted events и 264 dropped priority events.
- В trace нет прямого события, которое подтверждает фактическое DOM-свойство disabled у `[data-suggest-submit]`. Не объявляй причину доказанной только по косвенным trace.

Скриншот также сохранён в Library:

`/CELIKOM/Android/A1-601/Diagnostics/Screenshot_20261229_165325.webp`

Он показывает активную зелёную квитанцию «Предложение отправлено» для «Предубеждение и гордость — Марсель». Нижняя надпись «Версия песни CELIKOM ещё не загружена» — отдельный статус аудиоверсии. Скриншот показывает рабочее состояние, а не момент тусклой кнопки.

Сырые диагностические TXT и скриншоты не коммитить в публичный GitHub. Если после установки 100.63 обнаружится новая поломка, понадобится новая диагностика именно с 100.63; текущий файл нельзя выдавать за лог 100.63.

## 5. Что прочитать

1. `docs/android/NEXT-CHAT.md`.
2. Этот документ.
3. `docs/android/CELIKOM-A1-601-10062-NORMAL-SUGGEST-AND-STALE-RECEIPT-20261229.md`.
4. `docs/android/CELIKOM-A1-600-10062-HONOR50-RUNTIME-FOLLOWUP-20261229.md`.
5. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`.
6. PR #180 и PR #181 — прочитать diff и связанные проверки, не менять их.

## 6. Жёсткие запреты

До отдельной прямой команды владельца:

- Не менять никакой код, UI, JS, native hooks, instrumentation, тесты или CI.
- Не запускать тестовые эксперименты, source checks, GitHub Actions, сборки и APK rebuild.
- Не создавать коммиты, PR, ветки или релизы.
- Не публиковать Stable/OTA/Floki/Store и не выкладывать APK публично.
- Не удалять приложение, не очищать данные/cache, не делать logout и не менять аккаунт ради диагностики.
- Не трогать ID-A/ID-B, их resolver/identity/proof, `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence`, `ExitCallsiteWitness`.
- Не трогать аудиоядро: FileInfo, Cipher, Exo, DataSource, Renderer, MediaPeriod, cache, source selection, queue/preload, decoder, Start/Stop и playback.
- Не трогать API, server, admin, auth, сайт, Windows и Chrome extension.
- Не менять нижний статус аудиоверсии.
- Не добавлять polling, retry loops, timers, auto-read при смене песни/account, GET на каждый payload или второй `suggest-presence`. Не ослаблять exact ID-B/account/owner/POST gates.
- Не использовать IDA и не заниматься самостоятельным reverse engineering.

**Критически важно:** `WINDOW_STATUS_PAYLOAD=NONE` относится к аудиоверсии, а не к статусу заявки Suggest. Не смешивай эти контуры.

## 7. Что сделать сейчас

Только ознакомься с документами, diff PR #180/#181 и двумя материалами из Library. Составь короткий отчёт: что сейчас собрано, что именно исправлено в 100.63, что осталось открытым, что показывает диагностика и чего она не доказывает.

**После отчёта остановись и жди владельца. Не предлагай и не начинай исправления без отдельного GO.**
