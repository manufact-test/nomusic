# A1-394 — восстановить статус песни после переключений и стабилизировать первый кадр панели

> **Актуализация после проверки A1-395 владельцем, 13.12.2026:** этот документ теперь исторический; актуальное ТЗ — `A1-396-UPPER-LEVEL-SONG-IDENTITY-PROMO-AND-PASSPORT-HANDOFF-20261213.md`. Владелец уточнил: кнопка «Сохранить диагностику» уже исправлена и больше не прыгает — не переделывать её. Незакрытая UI-проблема — промокод/строка доступа, которая обновляется и скачет при каждом открытии панели. A1-395 отклонена: после неё появились системные запросы Android к аккаунтам, а статус песни работает нестабильно. Не использовать A1-395 APK повторно. Причину системных окон нельзя приписывать Sync Provider без отдельного доказательства.

Дата: 13.12.2026

## 0. Рабочая точка — не начинать с нуля

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Branch HEAD: перед правками получить актуальный HEAD этой ветки; не использовать старый SHA из переписки.
- Android code HEAD остаётся `592c737d831378e555088118e94b404ca6775568`; более поздние изменения перед handoff не меняли Android source.
- Последний Android code HEAD: `592c737d831378e555088118e94b404ca6775568`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- A1-392 — последняя поведенческая база, на которой владелец видел правильные названия и статусы при обычном воспроизведении. Её проблема: после переключения в «Мою волну» и возврата к нашей песне статус мог теряться.
- A1-393 — установлена владельцем на HONOR 50 и ПРОВАЛЕНА. Не просить повторно устанавливать A1-393 и не использовать её APK.
- Последняя A1-393 APK: `CELIKOM-A1-393-STATUS-UI-STABILITY-HONOR50-20261213.apk`, SHA-256 `6d5b2b7b9060e2e8c018e7694cbfeae8ff72aa2e233c7bb74d32078d9e8957e7`. Её draft release: `celikom-a1-393-owner-test-49099283891-1`. Только исторический артефакт, не выдавать повторно.
- APK A1-393 была собрана как UPDATE_EXISTING с прежним package/signature, но runtime-проверку не прошла.

## 1. Что владелец увидел на A1-393

На HONOR 50:
1. Название и исполнитель текущей песни по-прежнему определяются правильно. Значит, существующий MediaSession current-song путь работает; его не переписывать.
2. Нижний статус на всех песнях — «Не удалось проверить версию песни CELIKOM. Повторите проверку».
3. Обе основные кнопки видны, но disabled на всех песнях, включая обычные.
4. При каждом открытии панели блоки промокода/доступа и «Сохранить диагностику» появляются с задержкой/мигают. Их начальное состояние нужно стабилизировать.
5. Аудио работает. Звук и управление не входят в задачу.

## 2. Диагностика A1-393 уже изучена

Файл владельца: `CELIKOM-A1-Diagnostics-1797159030676.txt`.

Подтверждённые факты:
- Существующий FileInfo hook срабатывает: в диагностике есть 6 событий `AUDIO_FCK_REQUEST / TRACK_ID_RECORDED` и 6 соответствующих `FILEINFO_REQUEST / TRACK_ID_CAPTURED`.
- Конкретный FileInfo proxy method выбран и handler вызывается; новый источник ID не нужен.
- Нет ни одного `TRACK_ID_BOUND_TO_CURRENT_REVISION`.
- Нет событий `CUSTOMER_VERSION_STATUS`, `PRESENCE_OK` или `PRESENCE_FAILURE`. Значит, CELIKOM presence endpoint не получает запрос. Текст «Не удалось проверить» здесь не доказывает ошибку сервера: до запроса не дошло.
- В диагностике встречаются отдельные успешные `FILEINFO_GRANT / READY` и `DTO_PATCH / APPLIED`. Это часть аудио grant/patch pipeline, не путать её с UI presence. Не менять её.

Не повторять сбор диагностики и не просить владельца её прислать: файл уже доступен в проекте и разобран.

## 3. Точная ошибка, внесённая A1-393

Файл:
`android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`

A1-393 заменила прямую привязку A1-392 на pending-механизм:
- `rememberFileInfoRequestTrackId(Object value)`;
- `bindPendingFileInfoRequestTrackId(NativeCurrentSong.Snapshot current,Object session)`;
- `publishCurrentCustomerMediaSession(Object session, NativeCurrentSong.Metadata metadata)`.

В текущем `bindPendingFileInfoRequestTrackId()` есть две ошибочные предпосылки:

1. Запись ищется через `trackIdDigest(current.id)`, то есть по MediaSession `Snapshot.id`, хотя map хранит publisher Track ID из FileInfo API.
2. Привязка требует `publisherTrackId.equals(current.id)`.

Это разные значения, которые намеренно хранятся отдельно. В A1-392 уже есть регрессионный пример:
- MediaSession ID: `1`;
- publisher Track ID: `9876543210123`;
- привязка к точной captured revision должна работать, не подменяя одно значение другим.

Это проверяется в `NativeCurrentSongTest.java` через `grantRevisionForCurrentSong()` и отдельное хранение publisher ID. A1-393 добавила противоположное требование в тесты: `test_file_info_request_binds_only_to_exact_selected_session_and_revision` проверяет `publisherTrackId.equals(current.id)`. Этот тест закрепил ошибочную корреляцию и должен быть исправлен.

Дополнительно A1-393 сохраняет `requestSession` при FileInfo request и требует `requestSession.get()==session` при последующей привязке. Сам по себе объект сессии — контекст/защитный признак, но не доказательство, что конкретный prefetched FileInfo ID относится к metadata, которая в этот момент стала текущей. Не превращать это условие в единственный способ сопоставления и не снимать его без замены на точную request-to-metadata корреляцию.

### Обязательное решение

Исправить именно корреляцию уже захваченного FileInfo request с правильной текущей MediaSession revision.

- Publisher Track ID брать только из аргумента существующего FileInfo API hook (`values[known.trackArgumentIndex]`).
- MediaSession ID использовать только как identity текущего snapshot/session.
- Не использовать сравнение этих двух ID как обязательное условие привязки.
- Не использовать digest MediaSession ID для поиска FileInfo-записи, ключ которой — publisher Track ID.
- Не брать «последний найденный ID» без связи с конкретным request.
- Не привязывать любой pending ID только потому, что совпал объект MediaSession.
- Использовать существующий request context, owner epoch, request ordering/generation и callback последовательность уже установленных FileInfo/MediaSession hooks, чтобы однозначно определить, какой captured request относится к какой опубликованной metadata revision.
- При prefetch до смены metadata не привязывать ID к старой песне. Дождаться соответствующего события уже существующего MediaSession metadata hook и связать только однозначно сопоставленный request.
- Если запрос нельзя однозначно сопоставить, не выдавать ложный статус и не ослаблять защиту. Не придумывать связь по title/artist, URI, «последнему ID» или времени без существующего request context.
- После корректной привязки запускать уже существующий `scheduleCustomerSongVersionStatusRefresh(false)`.
- На возврате A→B→A восстанавливать проверку для A только через точную сохранённую связь этого трека с publisher ID и текущей owner epoch. Не наследовать статус соседней песни.

**Важно:** не делать примитивную правку «просто удалить equals». Нужно заменить ошибочный join на доказуемую корреляцию, иначе можно привязать ID prefetched следующей песни к предыдущей.

## 4. Сохранить существующую статусную цепочку

Файлы:
- `ExitCallsiteWitness.java`
- `NativeCurrentSong.java`
- `NativeOwnerControlPlane.java`

Использовать существующие методы:
- `rememberFileInfoRequestTrackId()`;
- `recentFileInfoRequestSongRevision()`;
- `publishCurrentCustomerMediaSession()`;
- `refreshCustomerSongStatus()`;
- `NativeCurrentSong.observe()`;
- `NativeCurrentSong.setPublisherTrackId()`;
- `NativeCurrentSong.publisherTrackIdForRevision()`;
- `NativeOwnerControlPlane.currentPublisherTrackIdForRevision()`;
- `hasFreshFileInfoGrant()`;
- `hasVerifiedCurrentTrackReplacement()`.

После точной привязки:
1. `currentPublisherTrackIdForRevision(revision)` возвращает publisher Track ID именно для этой revision и текущей owner epoch.
2. Существующий запрос уходит на `tracks/version-status?service=yandex&track_id=<publisherTrackId>`.
3. В URL и grant checks используется publisher Track ID, никогда не `Snapshot.id`.
4. Callback повторно проверяет request sequence, revision, MediaSession identity и owner epoch.
5. Старый callback после A→B не может изменить состояние B.
6. При logout/смене owner epoch старые ID и signed approvals инвалидируются.

Не менять endpoint, сервер, grant policy и аудио grant pipeline.

## 5. Исправить начальную гидратацию панели

Файл:
`android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`.

A1-393 уже скрывает Dialog до первичной гидратации song state и базового snapshot. Эту полезную часть сохранить. Но текущий код всё ещё запускает поздние обновления после показа:
- `snapshot(Runnable afterInitial)` сначала отправляет только `signed/enabled`, а `auth/me` и `entitlement` приходят отдельными асинхронными запросами;
- `checkDiagnosticAccess(...)` запускается асинхронно, а `revealInitialPanel()` вызывается, не дожидаясь результата;
- поэтому блоки доступа/промокода и «Сохранить диагностику» могут появляться/меняться уже после первого видимого кадра.

Что сделать:
1. Использовать уже известное синхронное/cached account, entitlement и diagnostic-access состояние, если оно доступно в существующих объектах. Не добавлять API и не запрашивать сервер повторно.
2. До `dialog.show()` применить всё состояние, которое уже известно локально: current song/status, account, entitlement/promo, admin diagnostic permission.
3. Если часть состояния действительно доступна только асинхронно, не показывать сначала неверный контент, который затем меняет layout. Сохранить постоянную высоту/место и стабильное состояние соответствующего блока; не допускать скачка и мигания.
4. Не задерживать открытие бесконечно из-за сети. Не ждать неопределённый сетевой ответ, если его нет; использовать стабильный нейтральный вид блока до ответа без изменения геометрии панели.
5. Не менять сами права, промокод, доступ, авторизацию или бизнес-логику. Только начальное применение и стабильность отображения.
6. Сохранить защиту от уничтоженной Activity/WebView и текущие правила dispatch во время скрытой гидратации.

Точки:
- `open()` / `WebViewClient.onPageFinished()`;
- `revealInitialPanel()`;
- `publishSongState()`;
- `snapshot(Runnable afterInitial)`;
- JS `applySnapshot()`, `accountView()`, обработчики `access/admin/profile`.

## 6. Сохранить уже правильные требования интерфейса

### Две основные кнопки

В `NATIVE_JS.renderCurrentSong(data)`:
- «Загрузить версию» и «Предложить песню» всегда существуют и видимы;
- при `approved`, `pending`, `checking`, `unknown`, ошибке, отсутствии песни или отсутствии входа — обе видимы и disabled;
- при `none` и активном аккаунте «Предложить песню» доступна;
- «Загрузить версию» доступна только при известной корректной длительности;
- внутренние submit-кнопки/формы не открывать при duplicate/unknown/error;
- не ослаблять `canSuggest`/`canUpload`.

### Системное уведомление

В `NativeCelikomNotification.java`:
- action «Проверить версию» отсутствует полностью;
- не добавлять заменяющее действие ручной проверки;
- обычное нажатие на уведомление открывает CELIKOM;
- существующие Suggest/Upload actions остаются только при подтверждённой доступности.

## 7. Точные файлы для работы

Основные:
1. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`
2. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCurrentSong.java`
3. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java`
4. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`
5. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomNotification.java`

Тесты:
- `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeCurrentSongTest.java`
- `android/native-yandex-hooklab/ci/test_a1_392_fileinfo_publisher_id_status_buttons.py`
- `android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py`
- `android/native-yandex-hooklab/ci/test_owner_build_only_artifact.py`
- соответствующие существующие owner/signature/package tests.

Workflow:
- `.github/workflows/android-a1-metrica-init-state-observer-arm13.yml`
- `.github/workflows/android-a1-388-owner-build-only.yml`

Не проводить общий поиск по репозиторию. Эти файлы и методы — рабочая область.

## 8. Обязательные регрессионные тесты

1. **Разные ID:** MediaSession ID `1`, publisher Track ID `9876543210123`. Связь по точному captured request/revision работает; сравнения этих ID не требуется.
2. **Нет подмены ID:** URL presence и оба grant checks получают только publisher Track ID.
3. **Prefetch:** FileInfo request следующей песни до обновления MediaSession metadata не привязывается к предыдущей песне.
4. **Metadata transition:** соответствующая новая metadata revision получает именно свой publisher ID по существующей request correlation.
5. **A→B→A:** у A и B правильные статусы; при возврате к A статус снова корректен; ни один ID не перепутан.
6. **Late callback:** ответ старой песни после переключения не меняет новую.
7. **Owner epoch/logout:** старый ID и signed approval не переживают смену owner epoch/logout.
8. **Unknown/failure:** при отсутствии точного ID остаётся fail-closed; ложный `none` не появляется.
9. **Initial hydration:** при открытии на уже играющей песне первый видимый кадр сразу содержит корректные song/status/account state; промокод и diagnostic action не вспыхивают и не сдвигают панель после показа.
10. **Buttons:** обе основные кнопки видимы для всех статусов; недоступные disabled; доступность при `none` соответствует аккаунту и длительности.
11. **Notification:** нет «Проверить версию», остальные существующие правила не изменены.
12. **Audio freeze:** проверками подтвердить, что аудиофайлы/аудиометоды не изменялись. Не запускать аудио/runtime-тесты и не менять audio baseline.

A1-393 source-contract тест сейчас прямо требует ошибочное `publisherTrackId.equals(current.id)`. Исправить этот тест, а не код под него. Добавить поведенческий тест корреляции, а не только проверку наличия строк в исходнике.

## 9. Жёсткие запреты

- Не начинать новый detector/observer/player/polling.
- Не искать новый источник ID и не делать дополнительных запросов к Яндексу.
- Не угадывать соответствие по title/artist, URI, «последнему ID» или случайному совпадению.
- Не сравнивать publisher Track ID с MediaSession `Snapshot.id` как обязательный join.
- Не привязывать любой pending ID к текущей сессии без точного request context.
- Не ослаблять revision, owner epoch, request sequence, MediaSession identity и stale callback guards.
- Не менять звук, MAINLINE-1, Start, Stop, «Вернуть оригинал», original player, audio FileInfo grant/DTO pipeline, сервер/backend, аккаунт, signer, package identity и frozen audio baseline.
- Не удалять приложение, не очищать данные и не выходить из аккаунта.
- Не публиковать продуктовый релиз.

## 10. CI, сборка и передача APK — строго по существующему процессу

### Где собирать

Использовать только существующий workflow:
`.github/workflows/android-a1-388-owner-build-only.yml`.

Обновить его с A1-393 на A1-394:
- output APK: `CELIKOM-A1-394-FILEINFO-STATUS-RESTORE-HONOR50-20261213.apk`;
- manual: `README-A1-394-RU.txt` из `docs/android/A1-394-HONOR50-OWNER-MANUAL-TEST-RU.txt`;
- draft tag: `celikom-a1-394-owner-test-$GITHUB_RUN_ID-$GITHUB_RUN_ATTEMPT`;
- draft title и notes — A1-394, private owner-test, NOT PRODUCT RELEASE;
- включить новые тесты/документы в path filters и owner build tests.

**Не повторить прошлую ошибку receipt:** путь, куда `gh release view` записывает JSON, должен в точности совпадать с путём, который читает Python validator. Оставить регрессионный тест на это. Ветка уже содержит исправление A1-393 receipt path в commit `4c5946ad74834a000473f149f95b341d73a7a278`; не откатывать его.

### Существующий способ сборки

Сохранить текущую последовательность workflow:
1. Checkout именно рабочей ветки.
2. Сборка Android-модуля.
3. Запуск обязательных Java/Python regression tests и owner/signature tests.
4. Упаковка через существующий `owner_2025_lspatch2_namespaced_clone_arm13.py` с уже закреплённым исходным XAPK.
5. Подтверждение persistent owner signer и `UPDATE_EXISTING`.
6. Подготовка `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`.
7. Создание **одного GitHub draft release** через существующий `gh release create ... --draft`.
8. Проверка release receipt: `isDraft=true`, правильный A1-394 tag, `targetCommitish=main`, точный набор assets и их size/SHA.

Сохранить:
- package: `pro.celikom.yandex.nativeclonelab`;
- version code: `24025542`;
- signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- install mode: `UPDATE_EXISTING`;
- product release: `false`;
- native runtime tested: `false` (это owner-test build, не утверждать обратное).

### Откуда брать и как отдавать

APK брать **только из assets нового A1-394 draft release**, созданного этим самым успешным workflow run.

После успешной сборки:
1. Получить release по точному tag текущего run.
2. Убедиться, что `isDraft=true`, `targetCommitish=main` и assets содержат ровно:
   - `CELIKOM-A1-394-FILEINFO-STATUS-RESTORE-HONOR50-20261213.apk`;
   - `README-A1-394-RU.txt`;
   - `BUILD-PROVENANCE.json`;
   - `SHA256SUMS.txt`.
3. Взять прямой APK URL из `assets[].browser_download_url` этого release. Не конструировать URL и не брать ссылку из старого release.
4. Сверить APK SHA-256 с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`.
5. В финальном сообщении дать:
   - прямую ссылку на APK;
   - SHA-256;
   - Android code commit SHA;
   - ссылку на A1-394 draft release;
   - короткую русскую инструкцию UPDATE_EXISTING.
6. Не отдавать Actions encrypted artifact вместо APK, не брать старую A1-393 APK, не искать APK в случайных workflow artifacts/старых release и не публиковать draft.

### Проверка владельца

Установка только поверх текущей CELIKOM:
- UPDATE_EXISTING;
- не удалять приложение;
- не очищать данные;
- не выходить из аккаунта.

Проверяем только:
1. открыть панель на уже играющей нашей песне — название и статус сразу корректные, без мигания;
2. обычная песня — правильный статус `none`, кнопки доступны по правилам;
3. переключение наша → обычная → наша — правильные статусы восстанавливаются;
4. две кнопки всегда видны, disabled там, где действие недоступно;
5. промокод/доступ и «Сохранить диагностику» не появляются с задержкой и не сдвигают интерфейс;
6. в системной шторке нет «Проверить версию».

Звук, Start, Stop и «Вернуть оригинал» не проверять и не менять.

## 11. Финальный результат

Не заканчивать новым анализом или handoff. Передать одну A1-394 APK, собранную текущим workflow из исправленного кода, с прямой ссылкой, SHA-256, commit SHA, draft release и короткой инструкцией.
