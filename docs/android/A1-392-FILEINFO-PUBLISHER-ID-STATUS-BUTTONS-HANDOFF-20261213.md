# A1-392 — FileInfo publisher Track ID → текущая песня → статус и две кнопки

> **ИСТОРИЧЕСКИЙ ДОКУМЕНТ A1-392 — НЕ ВЫПОЛНЯТЬ ЕГО ТЗ (15.12.2026).** Рекомендации ниже по доработке FileInfo proxy hooks, `ExitCallsiteWitness`, creator/source joins и захвату Publisher ID в музыкальном коде **отменены прямым запретом владельца**. Текущая песня уже корректно показана в CELIKOM, звук работает в установленной `24025547`, Passport не трогать. Открытая работа — исключительно корректные статусы и Suggest/Upload в окне. **Единственное актуальное ДЗ:** [A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md). Исторические результаты ниже сохраняются как справка, но не как инструкция к новым изменениям.


Дата: 13.12.2026

## Рабочая точка

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256`
- Documentation HEAD: актуальный HEAD ветки после этого docs-only handoff.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- A1-391: собрана, установлена владельцем, runtime-проверка ПРОВАЛЕНА. Не просить повторно проверять A1-391.

> **Актуальность:** этот документ фиксирует реализацию A1-392 и требования, действовавшие на момент её сборки. После телефонной проверки владелец уточнил UX: две основные кнопки при `approved/pending` должны оставаться видимыми, но disabled; действие «Проверить версию» в шторке не нужно; также требуется убрать начальные скачки UI и исправить возврат статуса после переключения песен. Эти новые требования и фактический разбор диагностики находятся в `docs/android/A1-393-PRESENCE-STATE-UI-STABILITY-HANDOFF-20261213.md`. При расхождении следовать A1-393.

> **Статус после A1-393:** A1-392 остаётся поведенческой базой (на ней владелец видел корректные статусы до переключения и после обычного старта), но возврат к нашей песне после «Моей волны» ещё требовал исправления. A1-393 сломала status binding: см. `A1-394-FILEINFO-STATUS-RESTORE-HANDOFF-20261213.md`. Не пересобирать A1-392 и не считать её полностью принятой.

## Единственная задача

Исправить существующую связку, чтобы точный publisher Track ID, который уже предусмотрен в существующем FileInfo API hook, попадал во внутреннее состояние текущей песни и использовался для уже существующей проверки CELIKOM.

После проверки результат должен управлять уже готовыми двумя действиями:

- `approved` — обе кнопки скрыты;
- `pending` — обе кнопки скрыты;
- `none` — обе кнопки доступны по существующим правилам.

Название, исполнитель и сама текущая песня остаются из MediaSession. Никакой видимой строки с ID быть не должно. ID нужен только внутри состояния/события как `data-track-id`.

## Что показал последний телефонный тест A1-391

Файл владельца: `CELIKOM-A1-Diagnostics-1797114601554.txt`.

На экране название и исполнитель определяются. Нижний статус постоянно показывает «Не удалось проверить версию песни CELIKOM», обе кнопки отсутствуют на песнях с версией и без неё.

Ключевые данные диагностики:

- `AUDIO_ISSUER_PROXY_HOOK = REGISTERED` — установлен общий hook создания Java Proxy.
- `AUDIO_FILEINFO_HOOK = REGISTERED` — зарегистрирован FileInfo DTO hook.
- Но фактического прохода через существующий proxy/аргумент в этой сессии нет:
  - `ISSUER_PROXY_CREATED = NONE`
  - `ISSUER_METHOD_SELECTED = NONE`
  - `ISSUER_HANDLER_INVOKE = NONE`
  - `ISSUER_HANDLER_ARGS_PRESENT = NONE`
  - `ISSUER_TRACKID = NONE`
  - `FILEINFO_REQUEST_PREFETCH_CALL = NONE`
  - `AUDIO_FCK_REQUEST` событий нет.
- `FILEINFO_PREFETCH_CALLBACK_BOUND = ONE`, но `FILEINFO_CREATOR_PREFETCH_REPLAY_EMPTY = ONE`.
- Source-setter путь в этой сессии тоже не подтвердился:
  - `ORIGINAL_SETTER = NONE`
  - `SETTER_CONFIRMED = NONE`
  - `SETTER_INVALIDATED = FEW`
  - `SETTER_REJECTED = FEW`
  - `AUDIO_CHROMA120_MODE0_SETTER_CHILD_JOIN = ORIGINAL_SETTER_GENERATION_CHANGED_DURING_CHILD`.
- `CUSTOMER_CURRENT_SONG / IDENTITY / EXACT_TRACK_ID` означает, что есть ID MediaSession. Это НЕ publisher Track ID.
- Событий `CUSTOMER_VERSION_STATUS` в этом экспорте нет. Значит, проверка `tracks/version-status` не дошла до сервера вообще. Это не ответ сервера `none`, не 404 и не подтверждение, что версия отсутствует.

## Точная причина в текущем коде

A1-391 сделала publisher ID обязательным, но привязала UI-проверку к audio source-setter bridge:

1. `NativeOwnerControlPlane.currentPublisherTrackIdForRevision()` сначала требует `bridge.currentPublisherTrackIdForUi()`, а затем сверяет FileInfo request revision.
2. `ExitCallsiteWitness.refreshCustomerSongStatus()` при `publisherTrackId == null` ставит `unknown` и выходит до существующего запроса `tracks/version-status`.
3. `NativeCelikomWebPanel.publishSongState()` также не может выполнить grant checks без этого ID.
4. `NativeCurrentSong.State.canSuggest()/canUpload()` разрешают действия только при `versionStatus == none`. Поэтому `unknown` закономерно скрывает обе кнопки.
5. Дополнительно `rememberFileInfoRequestTrackId()` запускает refresh только если захваченный FileInfo ID уже совпадает с `NATIVE_EARLY_ADMISSION.currentPublisherTrackIdForUi()`. Если source-setter bridge не подтвердился, даже точный ID из FileInfo hook не запускает проверку.

Итого: A1-391 не просто неверно показывает статус — в последней диагностике она не получила publisher ID через существующий proxy path и вообще не отправила запрос статуса.

## Использовать только уже найденный источник ID

Нужный источник уже есть. Не искать другой.

Файл:
`android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`

Существующая цепочка:

1. `installPublisherTrackIdProxyWitness()` — уже существующая регистрация hook на `Proxy.newProxyInstance`.
2. `hookConcretePublisherTrackIdProxy()` — уже существующая точка обработки конкретного proxy.
3. `PublisherTrackIdProxyContract.inspect(...)` уже разрешает точный метод и индекс аргумента по `Query("trackId")`.
4. В существующем `InvocationHandler.invoke` точный publisher ID находится в `values[known.trackArgumentIndex]`.
5. Для FileInfo API этот же аргумент передаётся в:
   - `STAGE_B_AUDIO.onPublisherAnnotatedTrackId(...)`;
   - `rememberFileInfoRequestTrackId(...)`;
   - существующий `warmFileInfoGrantFromPublisherTrackId(...)`.

Именно этот аргумент — publisher Track ID. Не `NativeCurrentSong.Snapshot.id`, не MediaSession mediaId, не URI и не ID из названия.

**Важное исправление A1-392:** общий Proxy hook сейчас зарегистрирован, но диагностика не показывает создания/выбора/вызова конкретного FileInfo proxy. Нужно довести до фактического перехвата уже существующего FileInfo API proxy по найденному `PublisherTrackIdProxyContract` и `Query("trackId")`. Проверить и исправить порядок установки/привязку именно этого существующего hook к фактически используемому FileInfo proxy. Не добавлять новый источник ID и не делать дополнительный запрос к Яндексу.

## Что конкретно изменить

### 1. Довести существующий FileInfo proxy hook до фактического вызова

В `ExitCallsiteWitness.java`:

- Работать только с уже существующими `installPublisherTrackIdProxyWitness()`, `hookConcretePublisherTrackIdProxy()`, `PublisherTrackIdProxyContract.inspect()` и существующим FileInfo API.
- Убедиться, что точный FileInfo proxy перехватывается до его первого использования/кэширования. Сейчас в диагностике есть только регистрация общего Proxy hook, но нет `ISSUER_PROXY_CREATED`, `ISSUER_METHOD_SELECTED` и `ISSUER_HANDLER_INVOKE`.
- Не ослаблять проверку `Query("trackId")`, не выбирать метод по имени наугад и не принимать произвольный аргумент.
- В фактическом FileInfo вызове брать только `values[known.trackArgumentIndex]`.
- Не создавать дополнительный запрос к Яндекс Музыке. Только наблюдать существующий вызов.

### 2. Передать захваченный ID в состояние текущей песни

В существующем `rememberFileInfoRequestTrackId()` и текущей связке:

- Сохранить точный publisher ID во внутреннем runtime-состоянии вместе с revision того `NativeCurrentSong.Snapshot`, к которому относится этот запрос.
- Сохранить уже имеющуюся digest/revision-корреляцию; не удалять её.
- Добавить доступ к самому захваченному publisher ID только для текущей revision, чтобы его можно было использовать в presence-запросе и grant checks.
- После точного захвата запускать существующий `scheduleCustomerSongVersionStatusRefresh(false)` для этой revision. Не ставить дополнительное условие `id.equals(NATIVE_EARLY_ADMISSION.currentPublisherTrackIdForUi())`: именно эта зависимость сейчас блокирует статусную цепочку, когда audio source-setter bridge не подтвердился.
- При смене revision/песни, отсутствии песни, logout или смене owner epoch очищать старый ID. Поздний FileInfo callback не должен привязывать ID к новой песне.
- Не использовать ID из prefetch/другой песни. Принимать только существующий точный FileInfo request capture, привязанный к той же текущей snapshot revision; если точной привязки нет — оставить `unknown`, без fallback.

### 3. Исправить существующую проверку статуса

В `ExitCallsiteWitness.refreshCustomerSongStatus()` и `NativeOwnerControlPlane.currentPublisherTrackIdForRevision()`:

- Получать publisher ID из нового revision-bound результата существующего FileInfo capture.
- Не требовать для UI/status пути, чтобы `NATIVE_EARLY_ADMISSION.currentPublisherTrackIdForUi()` дополнительно подтвердил тот же ID. Этот bridge относится к source/audio admission; не менять его и не ослаблять его audio guards.
- Запросить существующий CELIKOM endpoint:
  `tracks/version-status?service=yandex&track_id=<publisherTrackId>`.
- В grant cache checks использовать тот же publisher ID:
  `hasFreshFileInfoGrant(publisherTrackId, revision)` и `hasVerifiedCurrentTrackReplacement(publisherTrackId)`.
- Сохранить все проверки текущей snapshot revision, MediaSession ID как identity текущего UI snapshot, owner epoch, request sequence/cancellation и повторную проверку ID/revision в callback.
- Никогда не подставлять `pinned.id` вместо publisher ID.
- Для signed approval использовать существующий revision-bound путь `markCurrentCustomerSongVersionApprovedForRevision()` / `markCurrentCustomerSongVersionApprovedFromAcceptedGrant()`. Не вызывать helper, который сравнивает publisher ID с MediaSession ID.

### 4. Вернуть ID только во внутренний current-song payload

В `NativeCelikomWebPanel.publishSongState()`:

- Передавать захваченный publisher ID в существующем `current-song` событии как внутренний `trackId` / `data-track-id`, связанный с той же revision.
- Не создавать видимую строку «ID трека», не показывать ID в панели и не менять отображение названия/исполнителя.
- Существующий JS `renderCurrentSong()` уже управляет нижним статусом и кнопками через `versionStatus`, `versionLabel`, `canSuggest`, `canUpload`. Не переписывать UI без необходимости.

## Точные файлы и методы

Основная правка — только эта связка:

- `ExitCallsiteWitness.java`
  - `hookConcretePublisherTrackIdProxy()`
  - существующий `InvocationHandler.invoke`
  - `rememberFileInfoRequestTrackId()`
  - `recentFileInfoRequestSongRevision()`
  - `scheduleCustomerSongVersionStatusRefresh()`
  - `refreshCustomerSongStatus())
- `NativeOwnerControlPlane.java`
  - `currentPublisherTrackIdForRevision()`
  - существующие `hasFreshFileInfoGrant()` / `hasVerifiedCurrentTrackReplacement()`
- `NativeCelikomWebPanel.java`
  - `publishSongState())
- `NativeCurrentSong.java`
  - только если нужно хранить revision-bound publisher ID рядом с текущим состоянием; `Snapshot.id` остаётся MediaSession ID.
- `NativeCurrentSongTest.java` и существующие A1-391 source-contract tests — обновить под фактическую связку.
- Существующий owner build workflow и artifact tests — обновить на A1-392.

## Обязательные регрессионные проверки

1. FileInfo proxy реально выбирает точный метод через `Query("trackId")`; runtime путь доходит до `ISSUER_METHOD_SELECTED` и `ISSUER_HANDLER_INVOKE`.
2. Захваченный publisher Track ID может отличаться от MediaSession ID и не подменяется им.
3. ID связан только с той snapshot revision, на которой был захвачен.
4. При смене песни старый ID и ответ старого запроса не влияют на новую песню.
5. При logout/смене owner epoch старый ID и signed approval сбрасываются.
6. Presence URL и оба grant cache checks используют publisher Track ID.
7. `approved` и `pending` скрывают обе кнопки; `none` показывает обе по существующим правилам; `unknown/checking` не выдаёт ложное отсутствие версии.
8. В UI нет видимой строки с ID.
9. Никакие аудиофункции и управление не изменены.

## Жёсткие запреты

- Не создавать новый detector, observer, player, polling, дополнительный источник ID или новую архитектуру.
- Не искать ID по title/artist, MediaSession ID, mediaId, URI, renderer-кандидатам или «последнему найденному» треку.
- Не отправлять дополнительные запросы к Яндексу.
- Не менять `NativeEarlySourceLifecycleBridge`, `NativeRendererStreamEvidence`, `StageBAudioEvidence`, original setter / Child generation guards или аудио-маршрут ради этой UI-задачи. В диагностике есть `ORIGINAL_SETTER_GENERATION_CHANGED_DURING_CHILD`; не устранять это ослаблением audio safety checks.
- Не менять аудио, MAINLINE-1, Start, Stop, «Вернуть оригинал», аккаунт, backend, сервер, signer, package identity и frozen baseline.
- Не менять HTML/JS-кнопки без необходимости: правила уже реализованы.
- Не собирать диагностическую APK и не просить владельца снова присылать диагностику.
- Не считать A1-391 принятой и не просить её повторно проверять.
- Не публиковать продуктовый релиз.

## Финальный результат

1. Конкретная правка существующего FileInfo ID capture → current-song revision → status/buttons.
2. Узкие тесты и полный обязательный CI/build workflow зелёные.
3. Одна приватная owner-test APK:
   `CELIKOM-A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HONOR50-20261213.apk`
4. Старая подпись, тот же package identity, установка только `UPDATE_EXISTING`. Не удалять приложение, не очищать данные, не выходить из аккаунта.
5. Передать владельцу APK, SHA-256 и короткую инструкцию. Проверка владельца — только нижний статус и две кнопки на песне с approved/pending/none. Не проверять звук, Start, Stop или Original.

## Результат реализации A1-392 — 13.12.2026

Реализация выполнена в рабочей ветке. Источник истины для сборки — commit `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256`.

### Что изменено

1. Существующий `Proxy.newProxyInstance` hook теперь выбирает `FileInfoApi` из фактического `requestedInterfaces` через `PublisherTrackIdProxyContract.findApiRoot()`. Больше нет зависимости от совпадения Class identity с ранним ClassLoader.
2. Точный аргумент `values[known.trackArgumentIndex]` сохраняется как publisher Track ID и привязывается к текущей snapshot revision и owner epoch в `NativeCurrentSong`. `Snapshot.id` остаётся MediaSession ID и не используется как fallback.
3. `NativeOwnerControlPlane.currentPublisherTrackIdForRevision()` получает ID из этого состояния и сохраняет существующую digest → revision проверку.
4. Тот же publisher ID идёт в presence-запрос и оба grant cache checks.
5. `NativeCelikomWebPanel` передаёт ID только в скрытый `data-track-id`; видимого текста с ID нет.
6. Смена песни/revision, logout и смена owner epoch очищают привязанный ID. Существующие правила двух кнопок не переписывались.

Новые detector, observer, player, polling и дополнительные запросы к Яндексу не добавлялись. Аудиотракт, MAINLINE-1, Start, Stop, «Вернуть оригинал», аккаунт и frozen audio baseline не менялись.

### CI и APK

- GitHub Actions run: `49040176389`, run #30 — **success**.
- Java regressions, FileInfo proxy lookup, A1-392 source-contract tests и owner build-export tests — пройдены.
- Android module build — успешно.
- Собрана одна APK: `CELIKOM-A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HONOR50-20261213.apk`.
- SHA-256: `846a48786c33fa3b74d24a8d706f2dbe550a0ed1f45d28d2e6fc376ced0a1c54`.
- Размер: 71,970,796 bytes.
- Package: `pro.celikom.yandex.nativeclonelab`; version code: `24025542`.
- Прежний signer подтверждён: `owner_signer_verified=true`; signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Установка: только `UPDATE_EXISTING`.
- `product_release=false`; GitHub draft не опубликован.
- Эмулятор и runtime/audio тесты не запускались: это owner-test APK только для проверки нижнего статуса и двух кнопок.

### Следующее действие владельца

Установить APK поверх существующей CELIKOM, не удаляя приложение, не очищая данные и не выходя из аккаунта. Проверить только нижний статус и две кнопки на песне с состояниями approved/pending/none. Звук, Start, Stop и «Вернуть оригинал» не проверять.

**Следующий чат не повторяет реализацию и диагностику. Он ждёт результат проверки A1-392 на телефоне и продолжает только по нему.**

