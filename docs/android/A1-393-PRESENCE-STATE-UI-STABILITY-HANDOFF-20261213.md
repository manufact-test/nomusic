# A1-393 — стабильное состояние песни, видимые disabled-кнопки и чистая шторка

Дата: 13.12.2026

> **ИТОГ OWNER TEST A1-393 — FAILED, 13.12.2026.** APK установлена на HONOR 50. Название/исполнитель MediaSession определяются, но на всех песнях статус стал «Не удалось проверить версию песни», обе кнопки видны и disabled. Диагностика `CELIKOM-A1-Diagnostics-1797159030676.txt`: 6 FileInfo request captures, но нет `TRACK_ID_BOUND_TO_CURRENT_REVISION`, `CUSTOMER_VERSION_STATUS`, `PRESENCE_OK` или `PRESENCE_FAILURE`; значит, запрос статуса не запускается. В A1-393 `bindPendingFileInfoRequestTrackId()` ищет capture через digest `current.id` и требует `publisherTrackId.equals(current.id)`. Это нарушает A1-392 инвариант: publisher Track ID и MediaSession Snapshot.id — отдельные значения и могут отличаться. A1-393 test ошибочно закрепил это равенство. См. новое обязательное ТЗ `A1-394-FILEINFO-STATUS-RESTORE-HANDOFF-20261213.md`. Не использовать A1-393 APK и не продолжать её корреляционную схему.

## Рабочая точка

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android code HEAD: `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256` — последний код A1-392, не переписывать.
- Documentation HEAD: актуальный HEAD ветки после этого docs-only обновления.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- Предыдущая owner-test APK A1-392 уже установлена и проверена владельцем. Следующая работа — A1-393; повторно собирать/проверять A1-392 не нужно.
- Предыдущая APK: `CELIKOM-A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HONOR50-20261213.apk`; SHA-256 `846a48786c33fa3b74d24a8d706f2dbe550a0ed1f45d28d2e6fc376ced0a1c54`; package `pro.celikom.yandex.nativeclonelab`; version code `24025542`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

## Единственная задача A1-393

Исправить три связанные проблемы Android CELIKOM A1:

1. После переключения песен и открытия панели известное состояние песни/версии должно появляться сразу, без скачков, мигания и промежуточных заглушек.
2. После перехода на обычную песню и возврата к песне с подменой статус не должен теряться и превращаться в «Не удалось проверить версию песни», если точная версия уже известна.
3. Две основные кнопки «Загрузить версию» и «Предложить песню» не скрываются при наличии подмены: они остаются на экране, но становятся некликабельными. В шторке Android не должно быть действия «Проверить версию».

Не менять звук. Аудио и переключение уже работают; эта задача — состояние, UI и уведомление.

## Что владелец фактически проверил

1. При первом открытии панели всё работало: наши песни-подмены определялись, играли, нижний статус показывал правильный текст о версии CELIKOM.
2. Переключение между нашими песнями также показывало правильные статусы.
3. При переключении песни и повторном открытии панели UI сначала скачет: появляются промежуточные надписи/состояния загрузки, а затем подставляется уже известная информация. Владелец отдельно отметил мигание области аккаунта/промокода и надписи о поиске песни.
4. При включении обычной песни из «Моей волны» приложение корректно показывало, что версии CELIKOM нет.
5. После возврата к нашим песням название/исполнитель и сама песня определялись, но нижний статус показывал «Не удалось проверить версию песни. Повторите попытку», а две основные кнопки исчезали.
6. В этот момент в системной шторке появлялось действие «Проверить версию». Такого действия в интерфейсе быть не должно.
7. В остальном воспроизведение и подмена работали. Не трогать аудиотракт.

## Разбор диагностики

Файл: `CELIKOM-A1-Diagnostics-1797151082456.txt`.

Что подтверждено:

- Есть 7 событий существующего FileInfo request capture (`AUDIO_FCK_REQUEST` / `FILEINFO_REQUEST`). Значит, источник publisher Track ID из A1-392 реально срабатывает; искать новый источник ID не нужно.
- Есть 9 успешных событий `CUSTOMER_VERSION_STATUS`: 5 ответов `PRESENCE_OK / APPROVED` и 4 ответа `PRESENCE_OK / NONE`.
- Обычная песня корректно доходит до `PRESENCE_OK / NONE`.
- Для песен с версией статус `APPROVED` также реально фиксировался. Значит, сам endpoint проверки наличия версии работает, это не общий отказ сервера.
- В диагностике нет `CUSTOMER_VERSION_STATUS / PRESENCE_FAILURE` и нет `PRESENCE / FAILED`.

Важное различие:

- `PRESENCE_OK / APPROVED|NONE` — ответ проверки наличия версии CELIKOM.
- `FILEINFO_GRANT / UNAVAILABLE`, `AUDIO_FCK_REPLACEMENT / OWNER_GRANT / PENDING_OR_UNAVAILABLE`, `RESPONSE_NOT_ELIGIBLE` и `NO_CURRENT_SOURCE` относятся к отдельной цепочке получения аудиогранта/сопоставления исходника. Это не означает, что endpoint наличия версии ответил `none` или упал. Не смешивать эти состояния и не чинить аудио ради UI.
- `AUDIO_FCK_PARSE_RESPONSE_HOOK / NO_MATCHING_METHOD` и `AUDIO_FCK_RESPONSE_BODY_HOOK / NO_MATCHING_METHOD` присутствуют, но в этой же диагностике есть успешные `FILEINFO_DTO / PATCHED` и успешные ответы presence. Не уходить в переписывание этих hook-ов без доказанной связи с текущей UI-ошибкой.

Наиболее вероятный путь потери статуса:

- В `ExitCallsiteWitness.rememberFileInfoRequestTrackId()` publisher ID связывается с `CURRENT_CUSTOMER_SONG.snapshot()` именно в момент FileInfo request.
- `NativeCurrentSong.observe()` при новой metadata revision очищает ранее привязанный publisher ID.
- `refreshCustomerSongStatus()` при `currentPublisherTrackIdForRevision(...) == null` ставит `versionStatus=unknown` и выходит без события `PRESENCE_FAILURE`.
- Для такого `unknown` `NativeCurrentSong.State.versionLabel()` возвращает общий текст «Не удалось проверить версию песни…». Поэтому этот текст сам по себе не доказывает сетевую ошибку: в данном коде он также получается, когда точный publisher ID не привязан к текущей revision.

Следовательно, следующий чат должен исправить точную привязку уже захваченного FileInfo publisher ID к правильной текущей revision при переключении песен. Сначала проверить порядок существующих FileInfo request и MediaSession metadata callbacks. Сохранить строгую связь ID → конкретная песня/revision/owner epoch. Не использовать устаревший ID и не ослаблять защиту от ответа для другой песни.

## Точные места кода

### 1. Потеря publisher ID / статуса при переключении

Основные файлы:

- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCurrentSong.java`
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java`

Точные методы/правила:

- `rememberFileInfoRequestTrackId(Object value)` — сейчас берёт текущий snapshot во время request и вызывает `setPublisherTrackId(requestSong, id, ownerEpoch)`.
- `recentFileInfoRequestSongRevision(String id)` и существующий `FileInfoRequestRevision` — уже имеющаяся корреляция; использовать её, а не создавать новый источник ID.
- `NativeCurrentSong.observe(Metadata)` — очищает publisher ID при смене metadata revision.
- `NativeOwnerControlPlane.currentPublisherTrackIdForRevision(long metadataRevision)` — возвращает ID только при совпадении publisher ID, owner epoch и revision.
- `refreshCustomerSongStatus(boolean force, Consumer<String> callback)` — при отсутствии ID сейчас молча переводит статус в `unknown` и выходит.

Что сделать:

1. Воспроизвести и исправить порядок связывания существующего FileInfo request с текущим MediaSession snapshot при быстром переключении: ID должен попасть к revision именно той песни, чей FileInfo request его содержит.
2. Не допускать, чтобы callback старой песни привязал ID к новой песне или чтобы ID старой песни пережил смену revision.
3. После точной привязки запускать уже существующий `scheduleCustomerSongVersionStatusRefresh(false)` и использовать текущий endpoint `tracks/version-status?service=yandex&track_id=<publisherTrackId>`.
4. Сохранить проверки `requestSequence`, `revision`, MediaSession identity и `ownerEpoch` во всех callback-ах.
5. Не подменять publisher Track ID значением `Snapshot.id`, MediaSession ID, mediaId, URI, названием/исполнителем или последним попавшимся ID.
6. Не добавлять новый detector, observer, player, polling, второй источник ID или запросы к Яндексу.
7. Не устранять проблему снятием revision/epoch guards. Если точного соответствия нет — безопасно оставить статус неизвестным, но исправить саму существующую корреляцию, чтобы штатный возврат к песне снова давал точное соответствие.

### 2. Убрать скачки при открытии панели

Файл: `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`.

В `open()` → `WebViewClient.onPageFinished()` сейчас порядок такой:

1. `dialog.show()` — окно становится видимым.
2. Только после этого выставляется `pageReady=true`.
3. Подключается observer и вызывается `publishSongState(songState.state())`.
4. Вызывается `snapshot()`.
5. Вызывается `commands.refreshSongStatus()`.

`send()` дополнительно делает `ui.post(...)`, поэтому DOM сначала успевает показать исходные заглушки HTML: `Проверка…`, `Запустите трек в Яндекс Музыке`, `Загрузка версии песни…`, `Загрузка доступа…`. Лишь затем приходят current-song/account/access данные. Это точная причина видимого начального скачка.

Есть и второй источник мигания статуса: `commands.refreshSongStatus()` при открытии вызывает существующий refresh. Если verified-cache старше 15 секунд, `refreshCustomerSongStatus()` запускает новый запрос и вызывает `NativeCurrentSong.beginVersionStatus()`. Этот метод переводит обычные подтверждённые `none`/`pending` (и `approved`, если он не подкреплён signed grant) обратно в `checking`. Поэтому пользователь видит «Проверяем…», хотя до открытия уже видел известный результат. Не удалять проверку freshness, а сохранить стабильный last-known display во время фоновой перепроверки; пока результат уточняется, действия должны быть безопасно disabled.

Что сделать:

1. Не показывать Dialog до применения первого актуального current-song snapshot и синхронного snapshot состояния CELIKOM.
2. Организовать initial hydration WebView до визуального показа: допустимо держать окно/контент невидимым до подтверждения первого JS render, либо применить эквивалентный безопасный механизм. Учесть, что текущий `send()` проверяет `dialog.isShowing()` и использует `ui.post`; при изменении этого пути не потерять защиту от уничтоженной Activity/WebView.
3. Перед первым показом использовать уже существующий `songState.state()`, `publishSongState()` и account snapshot. Не рисовать сначала пустое состояние, если нативное состояние уже известно.
4. Не запускать повторную проверку при каждом открытии, если точные track ID + revision + owner epoch уже имеют актуальный подтверждённый результат. Если фоновая перепроверка всё же нужна, не заменять известный видимый текст на стартовую заглушку и не допускать скачка layout; во время неопределённости действия должны оставаться безопасно disabled.
5. Не задерживать открытие бесконечно из-за сетевого `auth/me`/`entitlement`: для асинхронных блоков оставить стабильное место/состояние, не перестраивать уже показанную панель рывками.
6. Не менять содержание аккаунта, промокода, доступа или другие функции — исправить только порядок начального отображения и стабильность layout.

### 3. Основные кнопки остаются видимыми, но disabled

Файл: `NativeCelikomWebPanel.java`, строка/функция `NATIVE_JS` → `renderCurrentSong(data)`.

Сейчас:

- `suggestButton.hidden = !canSuggest`
- `uploadButton.hidden = !canUpload`

Именно эти присваивания скрывают основные кнопки, когда `approved`, `pending`, `checking`, `unknown` или ошибка.

Новое обязательное поведение:

| Состояние | «Предложить песню» | «Загрузить версию» |
|---|---|---|
| `approved` | видна, disabled | видна, disabled |
| `pending` | видна, disabled | видна, disabled |
| `checking` / `unknown` / ошибка | видна, disabled | видна, disabled |
| `none`, пользователь вошёл | активна | активна только если подтверждена длительность; иначе disabled |
| нет текущей песни / нет входа | видна, disabled | видна, disabled |

Реализация:

- Не присваивать `hidden=true` двум основным кнопкам по `canSuggest/canUpload`.
- Всегда оставлять основные CTA видимыми; управлять доступностью через `disabled` и при необходимости `aria-disabled`.
- Сохранить существующие `canSuggest`/`canUpload` как источник права на действие. Не расширять разрешения.
- Внутренние submit-кнопки форм и сами формы не открывать при `approved/pending/unknown/checking/error`; они могут оставаться скрытыми/disabled. Речь именно о двух основных кнопках панели.
- При `none` соблюдать текущие правила входа и наличия длительности.
- Не менять HTML-структуру, тексты и стили без необходимости; disabled-состояние должно визуально соответствовать принятому CELIKOM-дизайну.

### 4. Удалить «Проверить версию» из системной шторки

Файл: `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomNotification.java`.

Сейчас `update()` добавляет `Notification.Action` с текстом `Проверить версию`, когда `versionStatus` равен `unknown` или `checking`. Это лишнее действие, которого не должно быть в продуктовой модели.

Что сделать:

- Полностью убрать добавление action `Проверить версию`.
- Не заменять его другим действием проверки и не добавлять ручной refresh в шторку.
- Оставить обычное нажатие на notification, которое открывает CELIKOM.
- Оставить существующие `Предложить` и `Загрузить` только когда `state.canSuggest()` / `state.canUpload()` подтверждают их доступность.

## Обязательные тесты

Обновить существующие тесты A1-392 и добавить точечные source-contract проверки для:

1. `approved` и `pending`: две основные кнопки существуют, видимы и disabled.
2. `checking`, `unknown`, ошибка, отсутствие песни и отсутствие входа: обе основные кнопки видимы и disabled.
3. `none` + вход: «Предложить песню» активна; «Загрузить версию» активна только при известной длительности.
4. Никакая комбинация статуса не скрывает две основные CTA. Внутренние submit-кнопки при duplicate/unknown не становятся доступными.
5. В `NativeCelikomNotification` отсутствует action/текст `Проверить версию`; notification не получает нового ручного check-action.
6. Начальное состояние current-song/account применяется до того, как пользователь увидит окно; нет начального flash `Проверка…` / `Загрузка версии песни…` поверх уже известного состояния.
7. При последовательности `наш трек → обычный трек → обратно наш трек` точный publisher ID связан с правильной revision, presence возвращает `approved`/`pending`/`none` по реальному результату, а поздний callback старого трека не меняет новый.
8. Проверки publisher ID, MediaSession ID, revision и owner epoch остаются строгими.

Рекомендуемая точка для source-contract тестов: существующий `android/native-yandex-hooklab/ci/test_a1_392_fileinfo_publisher_id_status_buttons.py` и новый узкий A1-393 test в той же папке. Обновить соответствующий owner build workflow `.github/workflows/android-a1-metrica-init-state-observer-arm13.yml`, чтобы эти тесты реально выполнялись перед сборкой.

## Жёсткие запреты

- Не начинать A1-392 заново и не повторять старую диагностику.
- Не просить владельца снова присылать диагностику: файл уже приложен и изучен.
- Не ограничиваться дополнительной диагностикой или отчётом. Нужно исправить код, прогнать тесты/CI, собрать APK и передать её владельцу.
- Не менять аудиотракт, MAINLINE-1, Start, Stop, «Вернуть оригинал», оригинальный player, FileInfo audio grant pipeline, backend, сервер, signer, package identity и frozen baseline.
- Не менять `NativeEarlySourceLifecycleBridge`, source-setter/Child generation guards и аудио safety checks.
- Не создавать новый источник publisher Track ID и не использовать MediaSession ID как fallback.
- Не добавлять polling или дополнительные запросы к Яндексу.
- Не удалять приложение, не очищать его данные и не менять аккаунт.
- Не публиковать продуктовый релиз и не открывать публичный release.

## Финальный результат A1-393

1. Исправленная стабильная панель без скачков при открытии.
2. Правильный статус после последовательности переключения песен.
3. Две основные кнопки всегда видимы и disabled, когда действие недоступно.
4. В системной шторке нет «Проверить версию».
5. Все релевантные регрессионные тесты и полный обязательный workflow зелёные.
6. Одна приватная owner-test APK с прежней подписью и тем же package identity. Установка только `UPDATE_EXISTING`.
7. Передать APK, SHA-256, commit SHA и короткую инструкцию проверки владельцу.

Имя APK: `CELIKOM-A1-393-STATUS-UI-STABILITY-HONOR50-20261213.apk`.

Проверка владельца после установки — только:

- открыть CELIKOM на уже играющей песне и убедиться, что панель сразу появляется в готовом состоянии;
- проверить нашу песню с `approved`/`pending`: обе основные кнопки видны, но не нажимаются;
- проверить обычную песню с `none`: кнопки доступны по существующим правилам;
- вернуться на нашу песню и убедиться, что статус не превращается в общую ошибку;
- открыть системную шторку и убедиться, что действия «Проверить версию» нет.

Звук, Start, Stop и «Вернуть оригинал» не проверять и не менять: они вне объёма A1-393.