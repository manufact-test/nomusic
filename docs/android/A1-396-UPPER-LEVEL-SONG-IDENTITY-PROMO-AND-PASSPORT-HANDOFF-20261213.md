# A1-396 — восстановить верхнеуровневую связь песни, стабилизировать статус и промокод, безопасно исправить упаковку

> **АКТУАЛИЗАЦИЯ ПОСЛЕ РУЧНОГО ТЕСТА A1-396, 13.12.2026:** этот документ теперь исторический; актуальное ТЗ — [A1-397](A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md). Владелец подтвердил, что промокод больше не прыгает (PASS), а новые системные Android account prompts на A1-396 не повторились; вопрос с prompts закрыт владельцем с наблюдением. Главная задача A1-396 по song identity/status НЕ принята: после переключений между «Моей волной» и нашими песнями статусы стали случайными, а после серии переключений «Моя волна» могла ошибочно показывать загруженную версию. В коде найден опасный путь: FileInfo request A после playback-state callback может быть принят claimForNextMetadata() за prefetch B. Точные условия и обязательный failing test — в A1-397. Старые пункты ниже о скачущем промокоде и обязательном расследовании account prompts superseded этим обновлением.


Дата: 13.12.2026  
Статус: handoff для реализации. Код в этом документационном обновлении не менялся.

## 0. Прочитать этот документ и следовать ему

Это прямое продолжение CELIKOM Android A1. Не начинать проект заново, не повторять широкую диагностику, не пересматривать архитектуру MAINLINE-1 и не уходить в исследование внутреннего аудиопатча.

**Главная мысль владельца:** нам нужно подключаться там, где мы понимаем поток данных на верхнем уровне CELIKOM. Не переписывать и не исследовать наугад сам внутренний патч Яндекс Музыки. У нас уже есть две полезные поведенческие точки: A1-392 давала правильное определение в обычном воспроизведении, но теряла статус после «Моей волны»; A1-394/A1-395 иногда снова находила статус, но делала это нестабильно. Использовать обе как доказательства направления, а не выбрасывать одну из них.

## 1. Рабочая точка и проверенные SHA

- Repository: `manufact-test/nomusic`
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Branch HEAD перед этим docs-only обновлением: `32854013323711c1a8accc09c01f181711f7a454`
- Последний Android code HEAD: `b1d3f7997556c9d3b05e43e748de8b531201faf4`
- A1-392 поведенческая база: `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256`
- A1-393 неудачная корреляция: `592c737d831378e555088118e94b404ca6775568`
- A1-394 основная реализация корреляции: `9e1237a93695406ded2e789ec9eb9270b6970f9d`
- A1-394 исправление prefetch race: `b1d3f7997556c9d3b05e43e748de8b531201faf4`
- A1-395 package/provider packaging-only change: `a1a746a0a8e5f5e328df589c53921c7a1a8db6bf`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

После docs-only коммитов получить live branch HEAD заново. Не считать старый branch HEAD Android code HEAD: после A1-394 последующие коммиты в основном меняли workflow/документацию/упаковку; последний кодовый checkpoint остаётся `b1d3f799...`.

## 2. Что владелец фактически сообщил после A1-395

A1-395 установлена поверх CELIKOM, но **отклонена владельцем как непригодная**. Не просить повторно устанавливать её и не использовать её как рабочую APK.

Наблюдения на HONOR 50:

1. **«Сохранить диагностику» больше не прыгает.** Это исправлено в предыдущей итерации и сейчас работает. Не переделывать кнопку, не менять её slot/CSS/положение. Сохранить текущее поведение как regression requirement.
2. **Промокод/строка доступа продолжает прыгать.** При каждом новом открытии панели снова обновляется связанное состояние/подключение промокода; пользователь видит, как элемент появляется/меняется с задержкой. Исправить именно этот скачок. Не записывать «Сохранить диагностику» в незакрытые задачи.
3. После установки A1-395 начали появляться системные окна Android о предоставлении приложениям доступа. Пользователь видел запросы, связанные с номером/почтой и ещё одним аккаунтом с неизвестными ему российскими данными. Пользователь не подтверждал, что это его аккаунт. **Не нажимать «Разрешить», не удалять аккаунты, не выходить из CELIKOM и не предлагать удалять оригинальную Яндекс Музыку.**
4. Проверка текущей песни нестабильна: при одном открытии CELIKOM понимает песню/наличие версии, при следующем показывает «Не удалось проверить версию», а кнопки становятся disabled; при другом переключении кнопки снова активируются. В «Моей волне» на «Копы — Грибы, Симптон» отсутствие версии определялось правильно и загрузка была доступна. При дальнейшем переключении состояния снова смешиваются.
5. Системное уведомление и кнопки/статус проверять только как UI. Аудио не трогать.

## 3. Две поведенческие версии — что из них взять

### A1-392 — базовая верхнеуровневая связь

Код: `e0b8d2cdde77ebe0bb8680b31b7b21bde2f5a256`.

Документ: `docs/android/A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HANDOFF-20261213.md`.

Известное поведение владельца: в обычном воспроизведении названия и статусы определялись правильно. Проблема проявлялась после входа в «Мою волну» и возврата к нашей песне — статус мог потеряться.

Что сохранить как основу:
- title/artist/current track берутся из существующего MediaSession metadata observer;
- publisher Track ID берётся из уже существующего FileInfo API proxy-вызова;
- эти два ID имеют разную семантику и не должны приравниваться;
- существующий CELIKOM presence endpoint и правила двух действий уже есть.

A1-392 не объявлять полностью исправной: она не закрыла возврат после «Моей волны». Но это важная поведенческая база, которую нельзя выбрасывать.

### A1-393 — ошибочная корреляция, не использовать

Код: `592c737d831378e555088118e94b404ca6775568`.

A1-393 потребовала `publisherTrackId.equals(current.id)`. Это неверно: publisher Track ID и MediaSession Snapshot.id — разные идентификаторы. Такая проверка блокировала привязку и запуск presence. Не восстанавливать это равенство и не подгонять тесты под него.

### A1-394/A1-395 — полезная зацепка, но нестабильное поведение

Последний диагностический файл владельца: `CELIKOM-A1-Diagnostics-1797169113998.txt`.

Подтверждённые счётчики этого файла:
- 3 `AUDIO_FCK_REQUEST / TRACK_ID_RECORDED`;
- 3 `FILEINFO_REQUEST / TRACK_ID_CAPTURED`;
- 3 `TRACK_ID_BOUND_TO_CURRENT_REVISION`;
- 7 `CUSTOMER_VERSION_STATUS / PRESENCE_OK`;
- 7 `NOT_ELIGIBLE` и 3 `NO_CURRENT_SOURCE` в отдельном аудиогрантовом контуре;
- 32 `ACCOUNT_QUERY / PUBLISHER_TYPE / ZERO`;
- 16 `ACCOUNT_ADD / CLONE_OWN / DENIED`;
- 94 `MASTER_TOKEN_READ / PASSPORT / PRESENT`.

Интерпретация:
- FileInfo publisher ID действительно захватывается и иногда связывается с revision. Новый источник Track ID искать не нужно.
- `PRESENCE_OK` подтверждает, что presence-ответ получен. Само это событие **не говорит**, что версия найдена: не трактовать его как `approved` или `none` без чтения фактического response value.
- `NOT_ELIGIBLE` и `NO_CURRENT_SOURCE` относятся к отдельному audio grant/source pipeline. Не смешивать их с UI presence и не чинить аудио ради статуса.
- Passport/account hooks в диагностике активны, но эти счётчики сами по себе не доказывают, какое именно системное окно Android увидел пользователь и какой компонент его вызвал.

## 4. Где именно подключаться — только верхний уровень CELIKOM

Работать в существующем CELIKOM-owned модуле:
`android/native-yandex-hooklab/exit-callsite-witness-module/`

Уже существующий понятный поток:

1. **Текущая песня / отображаемые метаданные:** существующие MediaSession hooks `setMetadata`, `setActive`, `setPlaybackState` и `publishCurrentCustomerMediaSession()`. Они дают текущую сессию, metadata, title/artist и MediaSession identity.
2. **Publisher Track ID:** существующий FileInfo API proxy hook. Точный ID уже берётся из аргумента метода, найденного через `Query("trackId")`: `values[known.trackArgumentIndex]`.
3. **Связь запроса с песней:** существующие `rememberFileInfoRequestTrackId()`, `recentFileInfoRequests` / `PublisherFileInfoRevisionCorrelation`, `bindPendingFileInfoRequestTrackId()`.
4. **Текущее состояние CELIKOM:** `NativeCurrentSong` хранит snapshot/revision и publisher ID; `NativeOwnerControlPlane.currentPublisherTrackIdForRevision()` возвращает ID только для допустимой revision/owner epoch.
5. **Проверка статуса:** существующий `refreshCustomerSongStatus()` вызывает уже существующий `tracks/version-status?service=yandex&track_id=<publisherTrackId>`.
6. **Отображение:** `NativeCelikomWebPanel.publishSongState()` и существующий JS `renderCurrentSong()` показывают title/artist, статус и две основные кнопки.

**Нужно починить стык пунктов 1–4.** Не менять источник title/artist, не придумывать новый источник publisher ID и не переходить к внутреннему аудиопотоку.

### Запрещённая зона

Не открывать задачу по переписыванию/исследованию внутреннего патча оригинальной Яндекс Музыки. Не изменять vendor XAPK/внутренний patched APK, original player, ExoPlayer pipeline, MediaPeriod, SampleStream, Renderer, DataSource, codec, AudioTrack, MAINLINE-1 или frozen audio baseline. Не добавлять detector, observer, player, polling, новый источник ID или дополнительные запросы к Яндексу.

Все правки — в уже существующей верхнеуровневой CELIKOM-интеграции и её собственном UI. Не менять сервер/backend, бизнес-логику промокода, права, Start, Stop или «Вернуть оригинал».

## 5. Конкретная статическая проблема в A1-394 correlation

В `ExitCallsiteWitness.java` существуют:
- `customerSessionMetadataSequences` — поколение metadata;
- `customerSessionMetadataCallbackSequences` — sequence metadata callback;
- `customerActiveMediaSessions` — сейчас одновременно используется как порядок выбора/активности MediaSession и как callback sequence для корреляции.

Проблема: `setPlaybackState()` обновляет `customerActiveMediaSessions` через `++customerMediaSessionSequence`, но не обновляет `customerSessionMetadataCallbackSequences`. `setActive()` также меняет active-session sequence. При этом FileInfo request захватывает оба значения, а `claimForCurrentMetadata()` требует равенства request callback sequence, metadata callback sequence и текущего active-session sequence.

Возможный сценарий ошибки:
1. Metadata A уже опубликована.
2. FileInfo request для A захвачен.
3. Приходит обычный playback-state callback (pause/resume/buffering), который обновляет active-session sequence, но не metadata generation.
4. Корреляция текущей A больше не проходит строгую проверку.
5. При следующем metadata callback для B старый request A может выглядеть как предшествующий prefetch, потому что `claimForNextMetadata()` проверяет `metadataSequence + 1` и более старый callback sequence.

Это статически подтверждённая несогласованность семантики счётчиков и вероятный источник ошибочного join. До изменения кода написать/запустить поведенческий тест, который воспроизводит последовательность. Не объявлять это доказанной причиной каждого сбоя владельца без runtime-подтверждения.

**Исправление должно разделить две вещи:** порядок/приоритет выбора активной MediaSession и идентичность конкретного metadata callback. Playback-state callback не должен выдавать себя за новую metadata revision и не должен превращать уже захваченный current-track request в prefetch следующей песни. Сохранить все защитные проверки; не просто удалить сравнения.

## 6. Обязательные сценарии корреляции и статуса

Сначала добавить/исправить детерминированные unit/regression tests на существующую модель. Затем менять реализацию.

1. Current A: metadata A → FileInfo request A → playback state change → привязка всё ещё относится к A, если request context однозначен.
2. Prefetch B: metadata A → точный FileInfo request B, пришедший до metadata B → metadata B → только B получает ID B.
3. Нельзя привязать request A к B из-за pause/resume/setPlaybackState или setActive.
4. A → B → A: каждый переход получает правильный publisher ID; при возврате к A статус A восстанавливается по точному ID A, текущей revision и owner epoch.
5. Два неоднозначных pending request не угадываются: fail closed, без случайного выбора.
6. Поздний callback A после перехода на B не меняет статус B.
7. Logout/смена owner epoch инвалидирует старые ID, grant и ответы.
8. Publisher Track ID может отличаться от MediaSession ID. Ни в одном URL/grant check не использовать MediaSession ID вместо publisher ID.
9. Тестировать отдельно обычный playback-state callback и реальную смену metadata. Это разные события.
10. Проверить возврат из «Моей волны» тем же высокоуровневым сценарием: существующий MediaSession observer должен снова опубликовать актуальную metadata, а существующий FileInfo request должен быть связан только с ней.

Сохранить строгие revision, owner epoch, request sequence, MediaSession identity, request context, TTL, unique-candidate и stale-callback guards. Если связи нет — безопасный `unknown`, но штатные однозначные события должны связываться правильно.

## 7. Стабильный статус и кнопки

- `approved`: обе основные кнопки остаются видимыми и disabled.
- `pending`: обе основные кнопки остаются видимыми и disabled.
- `none`: кнопки видимы; доступность определяется существующими правилами аккаунта и длительности.
- `checking/unknown/error`: не показывать ложное отсутствие версии; обе кнопки видимы и disabled, пока действие небезопасно.
- Не скрывать кнопки и не менять их местами/высоту.
- Не добавлять действие «Проверить версию» в системную шторку.
- Не запускать повторную проверку при каждом открытии, если точный publisher ID + owner epoch уже имеют актуальный verified result. Если существующая freshness policy требует фоновой перепроверки, сохранять последний подтверждённый текст на экране до ответа, а действия безопасно блокировать на время неопределённости.
- При возврате A→B→A использовать только точный publisher ID A и валидную связь с новой текущей revision/owner epoch. Не наследовать статус соседнего трека.

## 8. Промокод прыгает; «Сохранить диагностику» уже исправлено

**Не перепутать две задачи.**

### Уже исправлено — не переделывать

«Сохранить диагностику» сейчас не прыгает. В текущем HTML/CSS есть отдельный `.diagnostics-slot` с фиксированной геометрией. Сохранить это поведение и добавить regression assertion. Не менять его slot, CSS, текст, permission logic или момент показа без конкретного доказательства регрессии.

### Осталось исправить — промокод/строка доступа

В `NativeCelikomWebPanel.open()` создаётся новый WebView; после `onPageFinished()` выполняется `snapshot()`. При каждом открытии текущий `snapshot()`:
- отправляет локальный signed/enabled snapshot;
- если сессия есть, асинхронно вызывает `customerGet("auth/me")`;
- асинхронно вызывает `customerGet("entitlement")`;
- ответ entitlement позже отправляется в JS как событие `access`, которое меняет `[data-access-status]`.

В HTML также есть отдельный `[data-auth-promo-panel]` внутри signed account view. Не путать форму ввода промокода с текстовой строкой доступа вида «Промокод · …». Следующий чат должен проверить, какой именно из этих элементов перемещается на устройстве, и привязать его к конкретному обновлению без добавления новых запросов.

Требование:
1. При повторном открытии не очищать уже известное состояние промокода/доступа перед фоновым refresh.
2. Использовать уже существующее локальное/cached состояние до первого видимого кадра, если оно доступно.
3. Не вставлять/удалять блок после показа панели; зарезервировать постоянную геометрию для нужной строки/блока.
4. Если entitlement нужно обновить, обновлять текст в том же месте без скачка layout.
5. Не делать лишние auth/me/entitlement запросы; не добавлять новые endpoint, polling или сетевые вызовы.
6. Не менять промокод, права, авторизацию, срок действия, account logic и backend.
7. Сохранить уже стабильную кнопку «Сохранить диагностику».

## 9. Системные запросы Android после A1-395 — расследовать отдельно, не угадывать

A1-394 APK не установилась: Android показал конфликт пакетов. Статический анализ упаковки нашёл, что provider `*.core.sync.SyncProvider` использовал resource authority издательского приложения. В A1-394 workflow `CELIKOM_A1_PASSPORT_SYNC_TRIAL=0`.

A1-395 изменил только упаковочную настройку:
- `CELIKOM_A1_PASSPORT_SYNC_TRIAL=1`;
- `CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL=0` — account type trial остался выключен;
- authority собственного Sync Provider переписан с `com.yandex.passport.sync.ru.yandex.music` на `com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab`.

A1-395 не менял Java account code, тип аккаунта, login/token logic или сервер. Однако после установки владелец сообщил о новых системных запросах доступа к телефону/почте/неизвестному аккаунту. В диагностике одновременно есть активность AccountManager/Passport: `ACCOUNT_QUERY`, `ACCOUNT_ADD / DENIED`, `MASTER_TOKEN_READ`. Это подтверждает, что account bridge работает, но **не доказывает**, что именно Sync Provider вызывает каждое окно.

Обязательные действия:
1. Сравнить packaged manifest/resources A1-394 и A1-395, особенно SyncProvider, SyncAdapter XML, Authenticator XML, `android:accountType`, provider authority и permissions.
2. Установить, какой package/component инициирует системный prompt и какой account type/authority он запрашивает. Использовать уже доступные диагностические/ADB данные, если они доступны; не просить владельца нажимать «Разрешить».
3. Разделить package name, ContentProvider authority и AccountManager account type. Это разные сущности; не говорить, что Android считает два приложения одним package только из-за совпадения authority.
4. Не включать `CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL`, не менять тип аккаунта, не создавать новый аккаунт, не мигрировать токены и не менять оригинальную Яндекс Музыку.
5. Не откатывать authority к исходному без решения install conflict: A1-394 с исходным authority не установилась. Нужно сохранить side-by-side installation и не вызвать новые системные запросы.
6. Любое packaging изменение — только после точного доказательства, с отдельным тестом на уникальность authority и сохранение account type.

Пока причина окон не доказана, не утверждать, что A1-395 безопасна для аккаунта. A1-395 APK не использовать повторно.

## 10. CI и одна правильная APK — строго существующий процесс

Использовать только существующий workflow:
`.github/workflows/android-a1-388-owner-build-only.yml`.

Не создавать альтернативный workflow/ручную сборку и не менять способ подписи.

### Закреплённые входные данные

- Source XAPK draft tag: `a1-yandex-2025-gpr-private-test`
- Release ID: `442137464`
- Asset: `yandex-music-2025-10-4-120-1gpr.xapk`
- Size: `45961661` bytes
- SHA-256: `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`
- Package: `pro.celikom.yandex.nativeclonelab`
- Source version code: `24025542`
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Install mode: `UPDATE_EXISTING`.

### Ожидаемая доставка A1-396

- APK: `CELIKOM-A1-396-UPPER-LEVEL-SONG-STATE-RESTORE-HONOR50-20261213.apk`
- Manual: `docs/android/A1-396-HONOR50-OWNER-MANUAL-TEST-RU.txt`
- Draft tag: `celikom-a1-396-owner-test-$GITHUB_RUN_ID-$GITHUB_RUN_ATTEMPT`
- Draft title/notes явно указывают PRIVATE OWNER TEST — NOT PRODUCT RELEASE.
- Сохранить существующий build-only packer `owner_2025_lspatch2_namespaced_clone_arm13.py`, pinned XAPK и persistent owner signer.
- Обновить path filters, имя APK, release tag/title/notes и owner artifact regression tests согласованно. Проверить, что имя output совпадает во всех местах workflow и тестов.
- Сохранить существующие A1-392/A1-393/A1-395 regressions, обновив только неверные ожидания. Source-contract test не должен закреплять publisherID == MediaSessionID.
- Добавить поведенческие тесты из раздела 6, UI/promo tests и package/provider/account resource tests.

### Передача

1. Обязательные JVM/Python regression tests и Android module build проходят.
2. Существующий owner build-only workflow успешно собирает ровно одну APK.
3. Проверить package identity, version code, persistent signer и `UPDATE_EXISTING`.
4. Создать ровно один новый private GitHub Draft Release. Не публиковать product release.
5. Скачать APK обратно непосредственно из assets этого draft release.
6. Сверить SHA-256 скачанного APK с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`; сверить provenance/source commit/package/signer.
7. В ответе владельцу дать прямой `browser_download_url` из assets, SHA-256, Android code commit SHA, ссылку на draft release и краткую инструкцию установки.
8. Не давать Actions encrypted artifact вместо APK и не брать APK из старых draft releases.
9. Не заявлять, что runtime/аудио проверены, если они не запускались. Build-only success и runtime gate — разные результаты. Если ARM13 runtime gate снова NO_GO, указать это отдельно, но не выдавать его за успешный runtime test.

### Установка владельцем

Только UPDATE_EXISTING поверх установленной CELIKOM. Не удалять CELIKOM или оригинальную Яндекс Музыку, не очищать данные, не выходить из аккаунта.

Если Android снова показывает системный запрос доступа — владелец ничего не разрешает, останавливается и присылает скриншот/текст окна. Если конфликт установки — не предлагать удалять оригинальное приложение.

## 11. Приёмка на HONOR 50

Проверять только:
1. Первое открытие панели на уже играющей нашей песне: title/status корректны, без мигания.
2. Наша песня с существующей версией: корректное подтверждённое наличие; обе кнопки видимы и disabled.
3. Обычная песня без версии (включая «Копы — Грибы, Симптон»): корректный статус отсутствия версии; действия доступны только по существующим правилам.
4. Наша → обычная → наша, многократно.
5. Обычная песня/«Моя волна» → возврат к нашей песне.
6. Ни один старый callback не меняет состояние следующей песни.
7. Повторное открытие панели: промокод/строка доступа не прыгает; «Сохранить диагностику» остаётся неподвижной.
8. Две основные кнопки всегда на месте; disabled при неизвестном/недоступном действии.
9. В системной шторке нет «Проверить версию».
10. Нет новых системных account permission prompts.

Не проверять и не менять аудио, Start, Stop, «Вернуть оригинал», original player, сервер и MAINLINE-1.

## 12. Порядок работы следующего чата

1. Прочитать только этот handoff; затем проверить live branch HEAD и убедиться, что Android code HEAD всё ещё `b1d3f799...`.
2. Не менять код, пока не воспроизведены и не добавлены тесты на callback/metadata interleaving из раздела 5.
3. Исправить корреляцию в существующем верхнеуровневом CELIKOM коде. Не заходить во внутренний патч.
4. Исправить сохранение last-known presence status для точного publisher ID при A→B→A, не ослабляя revision/epoch/sequence guards.
5. Отдельно исправить визуальное обновление промокода/строки доступа. «Сохранить диагностику» не трогать.
6. Отдельно расследовать A1-395 Sync Provider и системные account prompts; не менять account type.
7. Прогнать регрессии, полный обязательный owner build-only workflow и проверки подписи/пакета.
8. Передать одну A1-396 APK из нового draft release для проверки на HONOR 50.

**Не заканчивать очередным анализом, диагностической APK или новым handoff. Цель — исправленный код, зелёный обязательный CI и одна проверенная owner-test APK.**
