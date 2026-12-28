# CELIKOM — A1-585 / ТЗ после реального HONOR 50 теста 100.50

**Дата:** 28.12.2026. **Статус:** постановка следующей разработки; изменения кода, сборка 100.51 и релиз по этому документу **ЕЩЁ НЕ выполнены**.
**Репозиторий:** `manufact-test/nomusic`, `main`. Последний проверенный приватный Android APK: **100.50 / versionCode 24025678 / UPDATE_EXISTING**, исходный код `1bf9e499a47faf619903cdfe76702558e84cb09a`, build commit `557182820c2927584930c278f23444dfc8d95f53`, owner workflow [52262689695 PASS](https://github.com/manufact-test/nomusic/actions/runs/52262689695), artifact `18035069717`. Последний docs-commit до A1-585: `588a4ba973c1947cfcb561b03796adc197bee6fe`.

## 1. Входные материалы и смысл проблемы

- **НОВАЯ реальная диагностика:** `CELIKOM-A1-Diagnostics-1798449894661.txt`, 4624 строки, 28.12.2026, HONOR 50; скриншот `Screenshot_20261228_122413.webp` (в приложении показано «Статус заявки сейчас недоступен. Переключите трек и попробуйте снова» для «Нахуй — Зануда»). Это входные данные от владельца, **не загружать необработанный TXT или личные данные в git**. У владельца они остаются в текущей беседе.
- Пользовательский результат: первая «Нахуй — Зануда» не показала заявочный статус; на последующих песнях примерно 70% состояний визуально работало, остальные нестабильны; при возвращении к «Нахуй — Зануда» статус уже показался зелёным. **70/30 — пользовательская оценка, НЕ метрика лога.**
- У диагностики есть `MAINLINE_DIAGNOSTIC_SESSION_GAP; ... TAIL_DROPPED_BYTES_131028_EVENTS_499`. Поэтому абсолютные доли точных первых/вторых песен и всех переходов нельзя считать полным наблюдением.
- В доступной части `IDB_PRESENCE_GET`: 12 STARTED с `EXACT_IDB_PROOF`, 12 `IDB_PRESENCE_RESPONSE` (10 `NONE` + 2 `PENDING`), 12 `IDB_PRESENCE_IDENTITY_CHECK=ACCEPTED`, 12 `IDB_PRESENCE_STORE=APPLIED`; `IDB_PRESENCE_WEBVIEW_PAYLOAD`: 15 `NONE` + 4 `PENDING` (это повторные публикации состояния, не 19 уникальных песен). Из 30 GET SKIPPED: **15** `SOURCE_READY_SESSION_NOT_JOINED` (общая метка для отсутствующего точного proof, причины ещё не разложены) и **15** `STATUS_FRESH_OR_IN_FLIGHT` (штатное сдерживание дублированных запросов). `IDB_PRESENCE_ID_RESOLVE`: **17 UNAVAILABLE / NO_EXACT_IDB_PROOF**, **27 READY**, 4 DEFERRED и 2 STALE_DROP. Эти числа относятся к записанным событиям, не к уникальным трекам.
- Сохранённые `A1_583_SOURCE_PROOF_CAPTURED`: 13 записей, но 6 — `archive_copy=YES`; **7 уникальных поколений setter_epoch=2…8**. В критическом архиве есть `SESSION_JOIN_CONFIRMED_SOURCE_REVISION` для s2; полноценные GET/HTTP/ответы для rev2 могли попасть в потерянный участок, не додумывать. **Для setter_epoch=1 (первой песни) в доступном живом логе и сохранённом критическом архиве нет `SOURCE_PROOF_CAPTURED`**. На первой песне опубликована MediaSession rev1 «Нахуй», был `A1_513_IDB_PRODUCER_FRAME`, `A1_513_IDB_PREPARED_PERIOD=PREPARED_PERIOD_INPUT_INCOMPLETE` и старт оригинального Source/первого чтения, но точный статусный proof не дошёл до GET. Говорить, что ID-B отсутствует на сервере, нельзя.
- После возвращения к «Нахуй — Зануда» на **rev8, setter_epoch=8** есть `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM=EXACT_SOURCE_TRACK_ONLY`, idb `1944608`, `A1_583_SOURCE_PROOF_CAPTURED`, `SESSION_JOIN_CONFIRMED_SOURCE_REVISION`, GET STARTED, `IDB_PRESENCE_RESPONSE=PENDING`, `IDENTITY_CHECK=ACCEPTED`, WebView PENDING; совпадает с пользовательским зелёным статусом. Поздний соседний FileInfo candidate `27323620` **не принадлежит подтверждённому текущему Source** и не должен подменять idb `1944608`.
- Для rev3 «Лодка» (ID-B `46191871`), rev4 «Снимай Свои Трусы, Сука!» (`77882844`), rev5 «Есть вопросы» (`42498650`), rev6 «Это секс» (`35699143`), rev7 «Проститутка» (`138899313`) в логе успешно проходят exact Source proof → GET → server NONE → accepted/store → WebView. Для rev2 «Я устал» (`51039981`) есть подтверждение proof в архиве, но основные UI/HTTP события не все видны из-за gap. В абсолютные метрики не включать незафиксированные ответы.
- У первых переходов встречаются `NO_EXACT_IDB_PROOF` до захвата точного callback, `NEXT_SOURCE_AWAIT_SESSION_ADVANCE` и `NEXT_SOURCE_OLD_SESSION_REJECTED` — это может быть **правильное fail-closed ожидание** при отставании MediaSession. Нельзя объявить их багом только по самому флагу. Нужно измерить, заканчивается ли это корректным получением текущего proof/GET до конца песни или остаётся недоступным.

## 2. Отличие от прошлых этапов — чтобы НЕ ходить по кругу

**A1-583 / 100.49** реально не работала: exact Source обнаруживался, но для read-only GET ошибочно был обязателен `publisherTrackId` из защищённого FileInfo→MediaSession binder. 0 подтверждённых статусных joins и 53 пропущенных GET.

**A1-584 / 100.50** исправила этот конкретный дефект: GET разрешается по точному живому original Source ID-B, без обязательного `publisherTrackId`; MediaSession revision служит порядковым барьером, а не источником ID; исправлено бесконечное локальное «Проверяем…» после no-proof завершения; зафиксированы A→B→A / A→B→C fail-closed тесты. В новой диагностике эти исправления **действительно работают** для rev3–8.

**Текущий НЕЗАКРЫТЫЙ вопрос:** почему первое воспроизведение s1 не получает достаточного capture для status GET и в каких других переходных окнах это повторяется. НЕЛЬЗЯ снова делать главным решением 4/8/16 секунд ожидания, добавлять ещё один binder, повторно заменять ID-A, ослаблять проверку или использовать title/artist, MediaSession numeric id, предзагруженный чужой FileInfo. НЕЛЬЗЯ трактовать все SKIPPED как аварии: половина — штатное `STATUS_FRESH_OR_IN_FLIGHT`.

## 3. Цель и определения

**Цель:** при каждом текущем реально воспроизводимом треке, для которого имеется доказуемый exact ID-B текущего original Source, доставлять корректный статус заявки/аудио с сервера до уже открытого Suggest без повторного переключения песни, в том числе **при самом первом запуске**. Если доказательства пока нет — продолжать безопасную, ограниченную и событийную проверку того же трека, не выдавая `NONE`, не включать POST/Upload и не показывать чужую заявку. При потере сети показать честную ошибку, а не вечный спиннер.

**Четыре разные стадии, логировать и тестировать отдельно:** `SOURCE_PROOF` (точный ID-B текущего звукового Source); `SESSION_ORDER_FENCE` (защита от ещё отображаемого предыдущего трека); `STATUS_GET` (запрос, auth, ответ, scope, revision); `WEBVIEW_APPLY` (UI после обновления). Отсутствие proof, барьер перехода, сетевой сбой и устаревший callback — НЕ одно состояние.

## 4. Пул следующей разработки (строго последовательный)

### P0. Воспроизвести и классифицировать s1, НЕ исправляя наугад

1. Создать детерминированный JVM/Java fixture «самый первый трек после нового запуска»: owner epoch готов, `MediaSession rev1` опубликована, original period/source/selected MediaItem проходят свои реальные фазы не одновременно; старт первого audio read; Suggest открывается до завершения proof, повторно открывается без переключения. Зафиксировать, какая именно проверка в `rememberA1513StatusReadIdentity` / `emitCurrentPeriodSourceTrackIdJoin` / `StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod` не проходит у s1. Не менять существующее правило exact.
2. Сравнить **s1 rev1** с рабочими **s2 rev2** и **s8 rev8 «Нахуй»**: Source/Period/selected item, producer frame, read DataSource, setter/owner epochs, время Session snapshot, callback hooks и `notifyExactStatusSourceCaptured`. Подтвердить одну конкретную причину с line/function/log evidence; если диагностики недостаточно — P1 добавляет адресный безопасный trace.
3. Проверить ветку **первого успешного Source после непродоказанного предыдущего**. В A1-584 `captureForStatus` ждёт новую Session revision в основном при наличии `previous` доказанного Source; когда предыдущей записи нет, нельзя автоматически считать уже опубликованный snapshot новой песней. Создать negative test `A(no exact captured) → B(exact Source, Session still A)`: GET для B до независимого текущего session transition ЗАПРЕЩЁН. Не предполагать, что такой misbind уже был: это обязательный сценарий на проверку.

### P1. Диагностика, которая больше не теряет причину сбоя

1. Ввести **ограниченный, deduped per generation** критический журнал только read-only цепочки `A1-585`: `SESSION_REV_PUBLISHED`, `SOURCE_GENERATION_SEEN`, `SELECTED_ITEM_SEEN/MISSING`, `A1513_PROOF_ACCEPT/REJECT(reason)`, `OWNER_TUPLE_MATCH/MISMATCH`, `STATUS_LATCH_CAPTURED`, `SESSION_FENCE_WAIT/CONFIRMED`, `STATUS_GET_START/SKIP(reason)`, `STATUS_HTTP_RESPONSE`, `STATUS_APPLY_STALE/ACCEPTED`, `WEBVIEW_STATUS_RENDERED`. Логировать также `first_song_since_launch` и elapsed от начала Source к proof и GET.
2. У `NO_EXACT_IDB_PROOF` и старого `SOURCE_READY_SESSION_NOT_JOINED` должна быть **точная reason taxonomy**: `FIRST_SOURCE_NOT_CAPTURED`, `SELECTED_MEDIAITEM_PENDING`, `A1513_PROOF_INCOMPLETE`, `OWNER_TUPLE_MISMATCH`, `SOURCE_CHANGED`, `SESSION_REVISION_BEHIND`, `REQUEST_ALREADY_RUNNING`, `NETWORK_ERROR`, `ACCOUNT_CHANGED`. Reasons брать из реальных веток кода, не угадывать по интерфейсу.
3. Обеспечить, чтобы при экспорте **первые минуты, первая песня и смены source** попадали в отдельный bounded critical trace независимо от общей строки `TAIL_DROPPED_BYTES_...EVENTS_...`; сохранить явные counters `recorded/dropped`, archive dedup и correlation `source generation + owner epoch + session revision`. Не логировать аккаунты, токены, URL песен, запросы с секретами и необработанные личные метаданные; достаточно hashed/source tokens.

### P2. Исправить жизненный цикл самого первого точного Source proof

1. Если на s1 первые callback уже видят original Source, но selected MediaItem/DataSource/issuer ещё не завершены, организовать **одну событийную повторную попытку** при существующем точном `first positive read`, `selected original MediaItem ready` или `MediaSession published` — без таймерной гонки и без вмешательства в проигрывание. Использовать текущие A1-512/A1-513/A1-562 read-only witnesses и уже существующий `notifyExactStatusSourceCaptured`; не строить второй ID-B детектор.
2. При получении exact доказательства для того же живого Source сохранять компактный status-only witness в `NativeIdBStatusReadLatch` с owner+setter+source+selected item и границами его актуальности; не терять доказательство при временной недоступности слабой ссылки на MediaItem **если сохранённый exact proof уже принят** и живой Source/owner ещё совпадают. Новый proof из одного только текста или `A1_562` partial без A1-513 exact запрещён.
3. В `NativeCelikomBackgroundPresence` гарантировать переход `SOURCE_PROOF_READY → IDB_PRESENCE_GET STARTED` ровно один раз для данной revision/request generation, а уже открытый Suggest должен получить обновление без нажатия кнопки или смены трека. Не сбрасывать проверенный `pending/reviewed/none` только из-за временной дырки в MediaItem, если источник и аккаунт подтверждены.
4. Ограничить повторы для действительно недоказанного Source, возвращать понятный финальный статус без бесконечной проверки; следующий корректный exact событие в рамках той же песни **само** возобновляет запрос. Не выдавать неподтверждённое `none`.

### P3. Барьеры переключения и ответы сервера

1. Сохранить A1-584 барьеры rev/source, но покрыть случаи `first source unproven → next exact source`, `A→B` когда MediaSession ещё показывает A, `A→B→A`, `A→B→C` (включая несколько unconfirmed changes), возврат к тому же ID-B с **новой** source generation, pause/resume, seek, смена аккаунта и Stop/Start. При неподтверждённой привязке Session не делать GET, не привязывать к старой песне.
2. Сетевой результат принимать только в ту же song/revision/owner/account/idb generation, от которой был выпущен запрос. `PENDING/REVIEWED` сохранять по подтверждённому серверу; `NONE` только после успешного ответа. Любая stale, timeout, auth/VPN ошибка fail-closed и диагностируема.
3. Не смешивать ID-B исходного Source с любым `FILEINFO_CAPTURE/STRICT_JOIN_STALE` соседнего префетча. **Особенно rev8:** доказан `1944608`, параллельно встречается `27323620` для другой генерации. Не применять чужую заявку, не включать чужой POST.

### P4. Тестирование и измерение, до сборки APK

- Новые unit/JVM/UI regression fixtures для P0–P3, проверка 100.50 source baseline. Как минимум 20 первых cold-start запусков (первый трек + раннее открытие Suggest), 30 последовательных треков (статус для каждого с exact proof), 10 A→B→A и 10 быстрых A→B→C, повтор той же песни, pending/reviewed/none, старый HTTP callback, отсутствие ID-B, смена epoch/account/Stop/Start, потеря сети/VPN. Это **целевые сценарии**, не выдуманные уже пройденные тесты.
- Ожидается **100% корректных связок** на детерминированных fixtures: точный ID-B должен доходить до статуса, wrong-song/wrong-account GET/POST = 0, необоснованных `NONE` = 0, зацикленного checking = 0. На реальном HONOR 50 фиксировать знаменатель `unique played source generations`, число `exact proved`, `GET attempted`, `response accepted`, `UI applied` и `missing proof`; не называть повторы «процентом песен».
- Запустить A1-562, A1-563, Java/JS UI, source-only Golden/ID-A/audio защитные тесты и exact private prebuild. Если какой-либо тест падает — **не собирать и не отдавать владельцу сырую APK**.

### P5. Приватный пакет, только после PASS

- Следующая предлагаемая версия **100.51 / versionCode 24025679**, строго больше установленной 100.50 / 24025678. Только приватный owner-signed `UPDATE_EXISTING` для HONOR 50, тот же package/signature, не `first-install`; никаких Stable/OTA/Floki публикаций.
- Паковать один прямой `.apk` (не ZIP для установки), проверить содержимое, SHA-256, signer v2/v3 и монотонность versionCode, дать владельцу ссылку плюс GitHub Actions run/artifact, source/build SHA, rollback. **Не объявлять runtime PASS без нового полноценного TXT HONOR 50.**
- После выпуска сделать полноценную запись в `NEXT-CHAT.md`, release procedure, APK changelog/rollback и отдельный follow-up: что проверено автоматикой, что ещё ждёт человека.

## 5. ЖЁСТКИЕ ЗАПРЕТЫ

**Не менять в рамках задачи:** звуковой движок/Golden audio, ExoPlayer/PCM/Source/DataSource/подмену, `NativeCurrentSong`, `NativeWindowSongPresence`, ID-A action gates, FileInfo binder и авторизационный publisher join, A1-512/A1-513/A1-562 оригинальный exact detector и A1-571/A1-566 protected POST/Upload, backend/API/админку, Windows, Chrome extension, сайт/Floki, подпись, public Stable/OTA. `ExitCallsiteWitness` огромный файл: разрешены **только минимальные изменения вокруг read-only status witness/диагностических вызовов** после анализа, никакой пересборки аудиолинии. `NativeIdBStatusReadLatch`, `NativeCelikomBackgroundPresence`, `NativeTrackContributionPresence` и native WebView трогать только по причинно-доказанному месту, с защитными тестами.

**Не откатывать A1-584.** Не ослаблять fail-closed ради «зелёной кнопки». Не делать заявку от title/artist, numeric MediaSession ID, предзагрузки чужой песни. Не выдавать обещание 100% при неработающей сети/VPN; требование — 100% корректность для воспроизводимых условий и честное безопасное отсутствие статуса при недоказанном identity.

## 6. Формат сдачи следующего чата

1. Письменно предъявить корневую причину **s1 missing exact status capture** и каждого оставшегося типа провала, сопоставить с трассой, назвать точные функции/строки; отдельно выписать **что уже исправлено в 100.50** и не переделывалось.
2. После реализации: показать изменённые файлы и подтверждение, что запрещённые файлы byte-identical; матрицу тестов PASS с run links; метрики нового статуса.
3. Если всё PASS — приватная 100.51 owner-signed UPDATE_EXISTING APK, прямой файл и проверки; если не PASS — честно остановиться с диагностикой и обновить handoff без ложного «готово».
4. В финале обновить handoff, `NEXT-CHAT.md`, ledger/procedure и передать дальнейший HONOR 50 runtime тест с контролем первой песни, возврата к «Нахуй», VPN и безопасной отправки заявки.

**Это новое ТЗ — не повторять A1-583/584. Текущая 100.50 на HONOR 50: ЧАСТИЧНЫЙ УСПЕХ, runtime stability НЕ PASS.**
