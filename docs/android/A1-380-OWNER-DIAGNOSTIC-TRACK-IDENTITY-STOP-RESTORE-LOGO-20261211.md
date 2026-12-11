# A1-380 — OWNER DIAGNOSTIC: CURRENT TRACK IDENTITY, STOP/RESTORE AND FLOATING LOGO

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Verified branch HEAD before this docs-only handoff:** `1fdb4d8e7dde42ab61e1bf0a1e15046504114c7f`  
**Current code HEAD:** `e2a4396a20598a80ef037b8529efad3f7bc43ccc`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## 1. Owner result — latest A1-378 test is not accepted

После установки/проверки текущего owner APK владелец сообщает:

- В приложении и Android-шторке отображается правильная текущая песня.
- При этом интерфейс CELIKOM считает её незнакомой / показывает, что версия ещё не загружена.
- Для песни, которая уже есть в CELIKOM и которую сейчас проверяют, интерфейс всё ещё позволяет нажать «Загрузить» и «Предложить». Это недопустимо: нельзя повторно предлагать или загружать уже имеющуюся песню.
- «Стоп» не останавливает заменённое воспроизведение.
- «Вернуть оригинал» не возвращает оригинальную версию текущей песни.
- Размер круглого логотипа CELIKOM менять нельзя. Нужна только новая позиция по умолчанию и перетаскивание с сохранением позиции.

**Статус:** A1-378 owner candidate не принят по основным функциям идентичности/статуса и Stop/Restore. Не считать аудиопереключение рабочим. Не просить владельца повторно установить тот же APK и не создавать следующий APK до исправления причин.

## 2. Где лежит полный диагностический файл

Полный файл уже сохранён в личной Library владельца:

`CELIKOM-A1-Diagnostics-1797013354274.txt`

- 2 613 строк; около 236 KB.
- Искать через Files с `scope.surfaces=["library"]` по точному имени файла.
- Не просить владельца загружать его повторно.
- Не копировать сырой лог в GitHub: репозиторий `manufact-test/nomusic` публичный. В GitHub хранится этот безопасный summary, оригинал остаётся в личной Library.

## 3. Диагностические факты

Номера строк ниже относятся к полному файлу `CELIKOM-A1-Diagnostics-1797013354274.txt`.

### 3.1. Отображаемая песня и единая identity расходятся

- L123: observer текущего трека через активную MediaSession зарегистрирован (`CUSTOMER_CURRENT_SONG / ACTIVE_MEDIASESSION = OBSERVER_READY`).
- L401: `CUSTOMER_CURRENT_SONG / IDENTITY = UNKNOWN`; на L404 уже появляется `EXACT_TRACK_ID`.
- В нескольких местах FileInfo request фиксирует Track ID, а response подтверждает `REQUEST_TRACKID_MATCH`. Это не означает, что тот же ID привязан к текущему publisher source/Period.
- Не путать `corr=...` из MAINLINE trace с настоящим Yandex Track ID: это correlation token/digest, не сам ID. Лог не раскрывает сырые Track ID.

Вывод: название/метаданные текущей песни могут отображаться правильно, но это ещё не доказывает, что UI, version-status, FileInfo/Resolve и активный publisher source используют один и тот же Track ID и revision.

### 3.2. Проверка наличия версии / Suggest / Upload

- L419: присутствует `CUSTOMER_VERSION_STATUS / PRESENCE_OK`.
- L823–824: позднее присутствуют `PRESENCE = FAILED` и `PRESENCE_FAILURE = CANCELLED`.
- L608, L618, L719, L797: FileInfo response местами имеет `REQUEST_TRACKID_MATCH`, но response join остаётся `RESPONSE_NOT_ELIGIBLE`; видны `BODY_OTHER` / `BODY_CLASS_QU8`, при этом HTTP status — `HTTP_2XX`.
- L608: `AUDIO_FCK_PARSE_RESPONSE_HOOK = NO_MATCHING_METHOD`.

Вывод: в диагностике есть противоречивые результаты presence и неполное распознавание FileInfo response. Это кандидат на причину false negative, из-за которого существующая песня показывается как незнакомая и становятся доступны повторные Suggest/Upload. Следующий чат обязан проследить точный путь и подтвердить причину по коду; не исправлять только текст или видимость кнопок.

**Требуемое поведение:**

- Если точный текущий Track ID уже присутствует в CELIKOM (включая approved/pending состояния, в которых повторная заявка не нужна), не показывать повторные «Загрузить» / «Предложить» и не разрешать их native handler-ом.
- `unknown/checking` нельзя показывать как «версии нет» и нельзя превращать в разрешение на дублирующую отправку.
- Показывать действия только после завершённой проверки именно текущего Track ID и только если реальное состояние каталога допускает это действие.
- Не переносить approved grant/status с другого Track ID.

### 3.3. Stop / Restore: отказ привязки к текущему источнику

- L503, L618, L719, L797: `ORIGINAL_SOURCE_JOIN = NOT_JOINED`; встречаются `CURRENT_SOURCE_ID_UNAVAILABLE`, `OTHER_SOURCE_ISSUER_ID` и `SOURCE_LINK_IDENTITY_MISMATCH`.
- L439–440: current child Period/factory/source и first-open DataSource не attested; видны `CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED`, `CURRENT_SOURCE_NOT_ATTESTED` и отсутствие точного preprepare DataSource.
- L688: `AUDIO_ORIGINAL_CHILD_SETTER_ALBUM_BRIDGE = SETTER_NOT_TARGET_TRACK`.
- L755: есть отдельное `EXACT_SUCCESSFUL_SETTER_ALBUM`, но рядом staged coupling остаётся `DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING`. Это не доказывает, что setter относится к текущему выбранному треку.
- L822–824: для Stop и Restore прямо записаны `SOURCE_TRACK_ID_MISMATCH` и `NO_EXACT_CURRENT_SOURCE`.
- L841: в одном из связанных потоков Start также встречается `CURRENT_GRANT_NOT_READY`; отдельно проверить Start, но владелец в последнем сообщении явно подтвердил отказ Stop и Restore.

Вывод: Stop/Restore сейчас не имеют доказанного exact current source/Period для операции. Нельзя объявлять успех по нажатию или по UI-состоянию. Нужно исправить причинную связь и подтвердить фактическое аудио на устройстве.

## 4. Обязательная последовательность следующей работы

### P0-A — один источник истины для текущей песни

Проследить один и тот же точный Track ID + revision через всю цепочку:

`MediaSession metadata → NativeCurrentSong.Snapshot → version-status/presence → FileInfo request/response → Resolve/cache/grant → publisher setter → current Period/source`.

Панель CELIKOM, Android-шторка, версия песни и команды должны читать один согласованный snapshot/revision. Не считать совпадение названия песни доказательством совпадения Track ID.

### P0-B — правильный version-status и запрет дублей

Устранить расхождение между правильным названием трека и `unknown/not loaded`. Разобрать response hook/body shape и отменённый/неуспешный presence flow. Добавить тесты на `unknown`, `checking`, `none`, `pending`, `approved`, смену текущего Track ID и stale response. UI и native guards должны применять один контракт.

### P0-C — Stop / Restore original

Связать обе команды с тем же точным текущим publisher Track ID, setter generation, PeriodID, SLOT_B, source reference и owner generation. Сохранить все существующие fail-closed guards. Не подбирать случайный Player receiver и не ослаблять проверку ради видимости результата. Подтверждение — слышимое поведение на одном текущем треке.

### P1 — плавающий круглый логотип CELIKOM

1. Размер кружка оставить ровно нынешним. Не уменьшать и не увеличивать.
2. Начальное положение при первом открытии Яндекс Музыки — нынешняя позиция, сдвинутая вниз примерно на 20–30 px.
3. Пользователь может перетаскивать кружок пальцем в любое место экрана.
4. После ручного перемещения сохранять координаты; при закрытии/повторном открытии Яндекс Музыки и после перезапуска приложения возвращать кружок в последнее сохранённое место.
5. Если пользователь ещё не перемещал кружок, использовать новое положение по умолчанию.
6. Кружок автоматически присутствует при открытии Яндекс Музыки. Не менять внешний вид, размер, область касания и существующее действие обычного нажатия.

### Оставшиеся ранее принятые UX-критерии

Не считать автоматически закрытыми без owner confirmation: правильные состояния «Работает» / «Пауза» / «Отключено» в панели и Android-шторке; корректная текущая песня в обеих поверхностях; компактные однострочные действия уведомления. Не менять уже принятый тёмный цвет кнопки Stop.

## 5. Инварианты и запреты

- Единственная архитектура — существующий MAINLINE-1. Не начинать архитектуру заново.
- Owner-accepted audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- Не менять глобальный `main`, backend/server, package identity, owner account, signer, installer/lifecycle и ранее принятый audio baseline.
- Не удалять PeriodID, SLOT_B, source reference и owner-generation guards; не объединять grants разных Track ID.
- ARM13 `NO_GO` остаётся `NO_GO`, пока нет нового доказательства.
- Не собирать APK до исправления, локальных тестов и полного CI. Следующая APK — только приватная UPDATE_EXISTING owner-test, не product release.
- Документационный handoff не меняет Java/audio source и не подтверждает исправление.

## 6. Первое сообщение для следующего чата

Продолжаем CELIKOM Android A1 в `manufact-test/nomusic`. Это прямое продолжение, не начинай с нуля и не меняй архитектуру MAINLINE-1.

Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Перед работой проверь live HEAD. База этого docs-only handoff — `1fdb4d8e7dde42ab61e1bf0a1e15046504114c7f`; последний code HEAD — `e2a4396a20598a80ef037b8529efad3f7bc43ccc`. Переданные ранее `7de06ad...` и `39a0c86...` уже являются предками текущей истории, не откатывайся к ним. Owner-accepted audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` заморожен.

Владелец проверил текущий A1-378 APK и сообщил: правильная песня отображается в приложении и Android-шторке, но интерфейс считает её незнакомой и разрешает повторно загрузить/предложить уже существующую песню. Кнопки «Стоп» и «Вернуть оригинал» не работают.

Сначала найди в личной Library файл `CELIKOM-A1-Diagnostics-1797013354274.txt` (2 613 строк) и полностью разбери его. Подробные подтверждённые события и номера строк записаны в `docs/android/A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md`. Затем проверь актуальный код на `e2a4396...`: `NativeCurrentSong`, version-status/presence, FileInfo response hook/body parsing, publisher setter/current Period/source, Stop/Restore dispatch.

Главная задача — доказать и восстановить одну сквозную identity текущего трека (точный Track ID + revision) от MediaSession до version-status, Resolve/cache/grant и активного publisher source. Затем устранить false negative и запретить Suggest/Upload для уже имеющейся песни. После этого исправить Stop/Restore, не ослабляя PeriodID/SLOT_B/source/owner-generation guards. Проверить Start в том же сценарии.

Дополнительная задача: логотип не уменьшать. Сдвинуть стандартное положение вниз на 20–30 px, разрешить перетаскивание по экрану и сохранять пользовательские координаты между закрытием/повторным открытием Яндекс Музыки и перезапуском приложения.

Не создавай новый APK до исправления причин и прохождения тестов/CI. Не проси владельца повторно ставить тот же APK. Не меняй frozen baseline, глобальный main, backend, аккаунт, signer или package. Старые критерии состояний «Работает/Пауза/Отключено» и компактной Android-шторки остаются открытыми, пока владелец явно их не примет.