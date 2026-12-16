> **SUPERSEDED 16.12.2026:** актуальное первое сообщение и ДЗ после сборки APK 24025554 находятся в [A1-405-NEXT-CHAT-HANDOFF-24025554-OWNER-DIAGNOSTIC-20261216.md](A1-405-NEXT-CHAT-HANDOFF-24025554-OWNER-DIAGNOSTIC-20261216.md). Следующий чат обязан сначала ознакомиться с новым документом и ждать диагностику 24025554. Этот файл сохранён как историческая передача по FAIL 24025553; его старые инструкции о повторном production gate и прямом использовании song.id считать superseded там, где они расходятся с новым документом.

# CELIKOM Android A1-405 — актуальная передача после owner FAIL APK 24025553

> **Этот документ — единственное актуальное первое сообщение и полное ДЗ следующему чату.** Он заменяет старые указания ждать 24025548/49/50, собирать 24025551/52/53 и прежние формулировки «сначала исправить metadata lookup». История и три варианта остаются в связанных документах, но текущая точка старта — здесь.

## 0. Первое сообщение следующему чату

Продолжаем CELIKOM Android A1-405. Владелец проверил APK 24025553 на HONOR 50 и подтвердил: заметного улучшения статусов нет. В этом документе уже сохранены результаты проверки, разбор TXT, текущие факты кода, разрешение владельца и строгие границы. **Не проси владельца повторять историю, присылать уже имеющийся TXT или снова объяснять архитектуру. Не начинай исследование проекта с нуля. Иди по этапам ДЗ ниже.**

Единственная рабочая ветка:
experiment/android-a1-405-combined-owner-honor50-20261214

Репозиторий:
https://github.com/manufact-test/nomusic

Последний известный HEAD до этого документационного обновления: af8862dace9e46ca67dea1106c93b728106a9e4c. Owner APK 24025553 собрана из source commit 19402a2cb65b72052f14a0a7240a9fea130fb784. После документационного обновления проверь фактический HEAD; не создавай новую ветку.

**Решение владельца:** разрешён переход к status-only использованию уже существующего точного song.id текущей песни из выбранной активной MediaSession для статуса и кнопок, при условии что работающая музыка и аудиоподмена остаются полностью нетронутыми. Это разрешение НЕ означает разрешение менять саму MediaSession, её hooks/producer, NativeCurrentSong или музыкальный тракт.

**Критически важно:** прежний ответ ассистента слишком уверенно предложил передавать song.id прямо в exact status endpoint. Сохранённый технический аудит прямо предупреждает: MediaSession ID и tracks.service_track_id не доказаны как один и тот же идентификатор. Поэтому нельзя слепо подставлять song.id вместо Publisher ID или использовать его для Suggest/Upload. Сначала выполни один узкий read-only gate по фактическому production-контракту. Подробное правило — раздел 5.

## 1. Что владелец проверил на APK 24025553

APK:
- versionCode 24025553;
- package pro.celikom.yandex.nativeclonelab;
- сборка [GitHub Actions 49767499609](https://github.com/manufact-test/nomusic/actions/runs/49767499609), SUCCESS;
- artifact ID 16984856042;
- SHA-256 26e8d2669d48f23fe9c0000cdaa1b184ee2013611bde112fcdb4bdc7e6c6361c;
- owner signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf;
- UPDATE_EXISTING поверх 24025551.

**Результат владельца: FAIL по статусному поведению.** Существенного изменения по сравнению с предыдущей версией нет.

Наблюдения владельца:
1. В «Моей волне» и в альбоме CELIKOM большая часть известных песен определяется нормально, но остаются одни и те же проблемные песни.
2. «Хлоп-Хлоп — Птаха, GUF» владелец видит в своём альбоме CELIKOM, но окно показывает «Статус песни CELIKOM пока не определён».
3. На скриншоте из «Моей волны» для «Ты знаешь, мама — FEARSTbeats» также показан неопределённый статус.
4. «Как в 2010» сначала не определилась после входа из «Моей волны», но после выхода/возврата в неё статус определился. Это повторяемый owner-reported симптом нестабильности/привязки результата, но причина по одному наблюдению не установлена.
5. Для unknown обе кнопки «Загрузить версию» и «Предложить песню» остаются закрыты. Это соответствует fail-closed защите; **не открывай кнопки просто потому, что статус unknown**.
6. На панели отображается «CELIKOM Работает». Это статус подключения сервиса, не доказательство наличия версии у конкретной песни.

Не делай вывод, что музыка сломалась: владелец в этом сообщении не сообщил о новой поломке аудиоподмены. Но и не объявляй новую runtime-проверку музыки PASS без отдельного подтверждения.

## 2. Что фактически подтверждает диагностический TXT

Файл уже приложен к предыдущему сообщению владельца:
CELIKOM-A1-Diagnostics-1797415978547.txt

Он прочитан. В нём 3107 строк; события WINDOW_BUILD_VERSION содержат V24025553, то есть диагностический файл относится к нужной APK. **Не проси владельца присылать его повторно и не коммить приватный TXT в репозиторий.**

Подтверждённые факты:
- Найдено 11 результатов METADATA_HTTP_RESULT: 5 APPROVED, 6 UNKNOWN.
- Все 11 запросов получили HTTP JSON response; main callback был доставлен; результаты дошли до METADATA_RESOLUTION и WINDOW_STATUS_APPLY. Следовательно, это не общий обрыв сети и не случай, когда все ответы потерялись до UI.
- Все 6 неизвестных ответов имеют серверную причину NOT_INDEXED. Это реальный ответ status metadata endpoint, а не только подпись UI.
- В диагностике многократно встречается PRESENCE_DECISION / SKIPPED / NO_EXACT_PUBLISHER_TRACK_ID: exact Publisher ID для части текущих ревизий отсутствует, поэтому exact Publisher-ID путь не может дать статус.
- Есть MEDIASESSION_SNAPSHOT / PUBLISHED и CUSTOMER_CURRENT_SONG / IDENTITY / EXACT_TRACK_ID: существующая выбранная MediaSession публикует точную идентичность текущей песни. При этом рядом встречается publisher_digest=NONE. То есть текущий Yandex song ID доступен в существующем read-only состоянии, но Publisher ID для той же ревизии может отсутствовать.
- Один и тот же обезличенный media_digest=d532da1a9ddd0724 встречается повторно на нескольких ревизиях с UNKNOWN/NOT_INDEXED. Это согласуется с жалобой на повторяющуюся проблемную песню, но TXT не раскрывает raw title/artist, поэтому **нельзя доказать**, что этот digest — именно «Хлоп-Хлоп».
- Метаданные и идентификаторы в TXT обезличены digest-ами. По нему нельзя безопасно сопоставить конкретную строку HTTP с названием песни на скриншоте.
- В файле есть события FILEINFO_BIND и MAINLINE_PLAYBACK_TRACE. Это не разрешение их расследовать: они вне задачи и не должны влиять на status-only исправление.

**Вывод по диагностике:** metadata-путь действительно работает и применяет ответы, но шесть запросов получают NOT_INDEXED; в то же время для ряда текущих песен MediaSession identity существует, а Publisher ID отсутствует. Поэтому следующий шаг — не косметика UI и не повторное исправление HTTP callback. Нужно корректно использовать существующую идентичность текущей песни на status-уровне, не перепутав её с каталожным/action ID.

## 3. Проверенные факты текущего кода — не исследовать заново

Файл:
android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCurrentSong.java

- NativeCurrentSong.Metadata.from(mediaId, mediaUri, ...) уже извлекает точный числовой Yandex track ID из существующих MEDIA_ID или MEDIA_URI через NativeYandexTrackLink.trackId().
- Если оба поля содержат разные точные ID, Metadata.from() возвращает null (fail closed).
- Snapshot.id происходит от выбранной активной MediaSession. В комментарии класса прямо указано, что Publisher FileInfo Track ID хранится отдельно и никогда не заменяет Snapshot.id.
- NativeYandexTrackLink.trackId() принимает только точный числовой ID или канонический URL Yandex Music вида /track/{id} либо /album/{id}/track/{id}. Это не fuzzy/title matching.

Это уже существующий код. **Не переписывай его, не добавляй hooks и не меняй producer.** Нужно прочитать уже опубликованный song.id на status/UI consumer стороне, если это возможно через существующий NativeCurrentSong.State/Snapshot.

Сохранённый аудит в разделе 2 прямо предупреждает: MediaSession ID не доказан как tracks.service_track_id. Разделы 3 и 6 этого handoff не отменяют.

## 4. Решение владельца и точное толкование разрешения

Владелец прямо разрешил перейти к использованию уже существующего song.id из активной MediaSession **для статусов и кнопок**, если не требуется заново переделывать музыку.

Разрешено:
- читать уже существующий song.id из текущего состояния;
- использовать его как identity текущей UI-песни, ключ привязки status request/result, защиты от переноса статуса между песнями и stale callback;
- использовать его непосредственно в read-only status lookup **только если** фактический production API contract подтверждает, что данный endpoint ожидает именно Yandex MediaSession track ID;
- применять полученный от сервера подтверждённый каталожный track_id для статуса и действий, если контракт возвращает его.

Не разрешено:
- менять MediaSession hooks, selection, metadata extraction, producer, lifecycle или ExitCallsiteWitness.java;
- менять NativeCurrentSong.java / NativeYandexTrackLink.java;
- присваивать song.id полю publisherTrackId;
- считать song.id автоматически равным tracks.service_track_id;
- передавать непроверенный MediaSession ID в Suggest/Upload;
- открывать CTA на unknown, not_indexed, ambiguous, ошибке или несовпадающей идентичности;
- менять FileInfo, Cipher, playback, audio grant/cache или другие части музыкального тракта.

**Идентификаторы должны оставаться раздельными:**
1. currentYandexTrackId — точная идентичность песни, уже показываемой CELIKOM; read-only источник — существующий Snapshot.id.
2. verifiedCatalogueTrackId / Publisher ID — ID, который сервер подтвердил для записи каталога и который разрешён для server status/action по контракту.

Не смешивай их ради удобства. Если production contract докажет, что для конкретного status endpoint эти значения совпадают, это можно использовать только в пределах доказанного endpoint-контракта. Action ID всё равно должен быть проверен по серверному ответу/контракту.

## 5. Полное ДЗ — выполнять строго по порядку

### Этап 0. Зафиксировать точку старта

1. Работать только в experiment/android-a1-405-combined-owner-honor50-20261214.
2. Проверить live HEAD и чистоту/состав diff. Не создавать ветки, PR, merge, revert или cherry-pick.
3. Прочитать этот документ, затем только необходимые разделы:
   - A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md — последняя секция 27 и актуальные запреты;
   - A1-405-TECHNICAL-AUDIT-24025550-20261216.md — исходные выводы и новые секции после owner FAIL 24025553;
   - A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md — карта вариантов и текущая секция после 24025553;
   - A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt — статус выданной APK и owner acceptance.
4. Не читать повторно все аудиофайлы, не проводить широкий аудит, не просить владельца повторять историю. Использовать текущую диагностику, уже сохранённые результаты и указанные ниже конкретные файлы.

### Этап 1. Один узкий read-only gate по production server contract

Проверить фактический production handler на api.celikom.com (FlokiNET), не подменять его main или старым Hostinger.

Нужно подтвердить только:
1. Какой именно ID ожидает GET /api/v1/tracks/version-status?service=yandex&track_id=...: tracks.service_track_id, Yandex track ID или иной ключ.
2. Может ли существующий production handler безопасно принимать точный numeric Yandex ID из MediaSession и разрешать его в каталожную запись.
3. Что возвращается для approved, replacement pending, pending track_requests, none, отсутствующего ID, неоднозначности и ошибок.
4. Каковы значения can_suggest / can_upload и какой ID требуется для последующих Suggest/Upload.
5. Сохраняется ли server unique-match/fail-closed контракт.

Используй только уже разрешённый механизм read-only доступа/сверки. Не выводи токены и персональные данные. Не выполняй POST, deploy, SQL writes, изменение сервера/БД или production catalogue. Исторический re-run 49651014749 attempt 2 завершался FLOKI_STALE_REQUEST_REFUSED; не обходить этот fence и не повторять старую попытку без актуального разрешённого способа.

**Результат gate должен быть коротко записан в docs:** endpoint → ожидаемый ID type → подтверждён ли direct lookup по Snapshot.id → какой ID возвращается для action. Если доказательства нет, не угадывать.

### Этап 2. Status-only реализация на основе подтверждённого контракта

Основные разрешённые файлы:
- android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeWindowSongPresence.java
- android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java — только статусная публикация, состояние и обработчики Suggest/Upload.

Разрешены только относящиеся к этим изменениям тесты JVM/JS/Python и workflows test/compile/build. Документацию обновлять по факту.

Обязательная логика:
1. Текущая песня в окне уже правильная. Не переопределять её и не создавать второй song detector.
2. Читать существующий Snapshot.id/song.id только как identity текущей песни и привязку status result. Не менять источник этого ID.
3. Вызов exact-ID status endpoint с song.id допускается только если Этап 1 доказал совпадение типа ID. Иначе продолжать через существующий metadata endpoint; не подменять им Publisher ID.
4. Metadata request должен быть привязан к текущим song.id + revision + ownerEpoch + generation (и существующему sequence/context, если доступно в status consumer). Ответ для другой песни, старой ревизии или старого аккаунта отбрасывается.
5. Каталожный/action ID — только verifiedCatalogueTrackId, подтверждённый сервером и привязанный к той же текущей песне. Не использовать guessed ID, digest, чужой FileInfo ID или только title/artist.
6. Одна state machine и один источник UI status: approved / pending / none / checking / unknown. Signed grant не подменяет каталожный статус; safety guard остаётся отдельным fail-closed сигналом.
7. none разрешён только при доказанном ответе для правильной текущей каталожной записи. NOT_INDEXED, ambiguous, несовпадение ID, отсутствие подтверждённой записи, 401/429/5xx и любой transport/parse error не превращать в none.
8. approved и pending закрывают обе CTA. unknown/checking/error тоже закрывают обе CTA. Только подтверждённый none может разрешить Suggest; Upload дополнительно зависит от duration и текущих auth/server can_upload условий.
9. Suggest/Upload обязаны использовать тот же verified catalogue ID, что и status result, и повторно проверять статус/право на сервере непосредственно перед действием.
10. Сохранить уже исправленную нормализацию status/request_status/state для pending track_requests из APK 24025553. Не возвращать ложный none при status=none, request_status=pending, state=requested.
11. Убрать/не возвращать двойные запросы на один переход песни. Сохранить generation/revision/ownerEpoch/A→B→A stale fences.
12. CELIKOM Работает не использовать как индикатор наличия версии песни. Не смешивать connectionStatus, playbackStatus и versionStatus.

Не делать кодовую правку в ExitCallsiteWitness.java, NativeCurrentSong.java, NativeYandexTrackLink.java, NativeOwnerControlPlane.java или любом аудиофайле. Если для работы требуется менять producer, MediaSession, FileInfo, Passport, server/DB или любой защищённый файл — остановиться и сообщить конкретную техническую причину. Не обходить запрет.

### Этап 3. Полноценные интеграционные тесты ДО APK

Использовать существующую матрицу 21 payload из test-only run 49767007211 как базу, не выкидывать уже закрытые регрессии.

Тест должен проходить реальную цепочку:
current song snapshot → status consumer → URL/allowlist → customerGet/HTTP fixture → production-shaped JSON → exact ID normalization → NativeWindowSongPresence → Java window payload → embedded JS renderer → native Suggest/Upload guard.

Нельзя заранее подставить в JS готовый versionStatus/canSuggest/canUpload и назвать это end-to-end.

Обязательные регрессии:
- MediaSession song.id совпадает с service track ID — только если production contract допускает direct ID lookup.
- MediaSession song.id отличается от Publisher/service track ID: статус не подменяет ID, action не получает непроверенный ID.
- Publisher ID отсутствует, но текущий song.id есть: status result всё равно корректно привязан к текущей песне; никакого ложного none.
- approved, pending replacement, pending suggestion (status=none + request_status=pending + state=requested), подтверждённый none, not_indexed, ambiguous, checking, 401, 429, 5xx, invalid JSON.
- Хлоп-Хлоп-shaped metadata fixture: проверять точное server contract и причину not_indexed; не подменять тестовое значение настоящим приватным треком.
- Unicode NFC/NFD, NBSP/Unicode whitespace, &, апостроф, пустой album, canonical metadata retries и конфликт ID/status.
- A→B→A, повторный вход в «Мою волну», повторный вход в альбом, поздний HTTP callback, generation/revision/ownerEpoch change, один логический запрос на переход.
- В none Suggest использует только verified catalogue ID; Upload — тот же ID плюс допустимая duration и server can_upload. При unknown/not_indexed/ambiguous обе CTA закрыты.
- UI text status не смешивается с подключением сервиса и реальным состоянием аудио.

Тесты должны быть hermetic: без production writes, без Suggest/Upload в настоящую БД, без реального аудиозапроса. После них выполнить Android source compile. Проверить git diff: только разрешённые status/UI файлы, тесты, workflow и docs.

### Этап 4. Одна APK — только после всех gates

- Не собирать APK после отдельных правок.
- Не запускать owner build, пока весь интеграционный test-only gate и Android source compile не PASS.
- Если 24025553 подтверждена как установленная (diagnostic содержит V24025553), следующий versionCode — 24025554.
- Package неизменен: pro.celikom.yandex.nativeclonelab.
- Owner signer неизменен: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Только UPDATE_EXISTING, одна APK, без удаления приложения/данных, без новых account/passport действий.
- Проверить build provenance, ровно один APK, SHA-256, package, versionCode, signer, прямую ссылку на .apk. Не выдавать ZIP вместо APK.
- Если gate не прошёл, APK не собирать.

### Этап 5. Одна полная owner acceptance

После готовой APK владелец выполняет одну согласованную проверку на HONOR 50:
1. «Хлоп-Хлоп — Птаха, GUF» в альбоме CELIKOM.
2. «Ты знаешь, мама — FEARSTbeats» в «Моей волне».
3. «Как в 2010» — повторный вход/возврат A→B→A, чтобы проверить исчезновение случайного UNKNOWN.
4. Одна известная approved песня, одна pending и одна песня без версии/неиндексированная — по уже известным owner примерам, без необходимости подбирать длинный новый список.
5. Статус и обе CTA должны соответствовать подтверждённому каталожному результату.
6. Проверить, что музыка и подмена не пострадали; если аудио не тестировалось, честно отметить это отдельно.

Не заставлять владельца тестировать каждую мелкую правку или устанавливать несколько экспериментальных APK. Нужна одна версия после комплексной реализации.

## 6. Критерии готовности

- Status identity привязана к реально отображаемой текущей песне.
- Yandex song ID и Publisher/service track ID не смешиваются без доказанного server contract.
- Один серверно подтверждённый catalogue ID используется для status и действий.
- Неиндексированные/неоднозначные записи не превращаются в ложный none.
- pending track_requests не теряется.
- Все callbacks fenced по текущей песне, revision, ownerEpoch и generation.
- В обоих режимах работает один и тот же status consumer.
- Вся интеграционная матрица и Android source compile PASS.
- Diff не затрагивает защищённые слои.
- Только одна подписанная owner APK; затем фактическая owner acceptance.
- До реального owner PASS A1-405 не объявлять завершённой.

## 7. Абсолютные запреты

Не менять и не исследовать:
- аудиоподмену, проигрывание, playback, renderer, source hooks, queue, MAINLINE, Restore/Start/Stop;
- FileInfo request/response, FileInfo correlation, producer joins, audio grants/cache;
- Cipher, ExoPlayer/MediaDataSource, аудиокодеки, AudioTrack;
- ExitCallsiteWitness.java, NativeCurrentSong.java, NativeYandexTrackLink.java и любые MediaSession hooks/producer;
- Passport, Android Account, AccountManager, SyncProvider, manifest/permissions, vendor XAPK;
- серверный audio resolve, каталог аудио, БД, production handlers и любые server writes;
- package/signature, платежи, подписки, публикацию/релиз.

Не создавать ветки. Не начинать вариант 3. Не проводить повторный широкий аудит. Не делать новую диагностику или APK «на всякий случай». Не просить владельца повторять уже переданные сведения.

**Если безопасный статусный путь не получается доказать без изменения запрещённого слоя, остановиться и описать ровно один конкретный блокер. Не импровизировать и не расширять задачу.**

## 8. Связанные документы и состояние вариантов

- Основная история и прежнее ДЗ: docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md (новая актуальная секция 27).
- Сохранённый аудит и новые выводы TXT: docs/android/A1-405-TECHNICAL-AUDIT-24025550-20261216.md (новая секция 14).
- Карта трёх вариантов: docs/android/A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md (новая актуальная секция после 24025553).
- Owner acceptance и данные APK: docs/android/A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt.
- Предыдущая передача: docs/android/A1-405-NEXT-CHAT-FIRST-MESSAGE-20261216.md.

**Текущий выбор — продолжение варианта 2 с разрешённым status-only использованием существующего song.id как identity текущей песни. Вариант 3 (status-alias index) остаётся резервом и не начинается.**


## Этап 1 — production ID contract gate и граница варианта 2 (16.12.2026)

### Подтверждение фактического production-контракта (read-only)

- Использовано уже существующее успешное read-only свидетельство FlokiNET: GitHub Actions run 49651014749, attempt 1, source commit 835f96f8f478af530f155dbdc0ea0cb5f8b80703. Job выполнил read-only DB transaction с ROLLBACK и зафиксировал: STATUS_REAL_CATALOGUE_ELIGIBLE=2308/2308, STATUS_REAL_CATALOGUE_MATCHES=250/250, STATUS_REAL_DB_READ_ONLY_PASS, HTTP 200/401/401, STATUS_FLOKI_OWNER_READONLY_ACCEPTANCE_PASS. Новая серверная операция не запускалась. Attempt 2 того же run завершился FLOKI_STALE_REQUEST_REFUSED; fence не обходить и не повторять.
- В deployment request run 49650784524 фактические исходные production-файлы до вставки status-only маршрута были защищены точными blob SHA: Application.php 3002bb0cbccad05b53ebc79a15bbd2f861b92172 и TrackUploadStatusService.php 27b2c9172713c212c7f0f2660c8ab5b98593115d. В request script сохранены точные вставки production route и resolveMetadata(); после deployment выполнен успешный read-only acceptance attempt 1.
- GET /api/v1/tracks/version-status вызывает TrackUploadStatusService.state(service, track_id). state() ищет replacement и track_requests через tracks.service_track_id / track_requests.service_track_id. Следовательно, контракт exact endpoint — каталожный service_track_id. Production-код не доказывает, что произвольный numeric MediaSession Snapshot.id равен этому ключу.
- GET /api/v1/tracks/version-status-by-metadata выполняет exact title + artist + album и duration ±1500 ms; только при ровно одной записи возвращает её service_track_id. Ноль совпадений → unknown/not_indexed без ID; несколько → unknown/ambiguous без ID. Статус берётся с подтверждённого каталожного ID. Exact state() для произвольного несуществующего numeric ID может вернуть status=none, can_suggest=true, can_upload=true, поскольку отсутствие replacement/request само по себе не доказывает существование строки каталога. Поэтому подстановка MediaSession ID в exact endpoint опасна и способна создать ложный NONE с открытыми CTA.

### Проверка уже существующего Android status-only слоя

- NativeCelikomWebPanel.publishSongState() уже передаёт song.id отдельно как displayed current-song identity, а publisherTrackId — отдельным аргументом в NativeWindowSongPresence.observe().
- NativeWindowSongPresence хранит songId/revision/ownerEpoch/generation; exact GET вызывается только с проверенным Publisher ID. Если его нет, используется metadata resolver. Ответ metadata принимается только вместе с валидным server-returned catalogue ID; publisherForStatus() не возвращает MediaSession ID.
- publisherForAction(), canSuggestWindow() и native Suggest/Upload guards используют этот verified catalogue ID и повторно проверяют текущую песню/ревизию/ownerEpoch. Прямой song.id в action path не передаётся.
- Test-only run 49767007211 (21 payload) и Android source compile 49766703318 завершились SUCCESS. Это подтверждает ранее собранный status-only код, но не заменяет новую owner acceptance. Текущий HEAD 374f4c36 относительно APK source commit 19402a2 содержит только документационные файлы; production status Java не менялся.

### Единственный оставшийся блокер

В owner TXT шесть UNKNOWN имеют серверную причину NOT_INDEXED. Для них metadata endpoint не вернул подтверждённый catalogue ID. Production exact endpoint не предоставляет безопасного преобразования MediaSession ID в service_track_id; прямой запрос по song.id может вернуть ложный NONE и открыть действия для отсутствующей/чужой каталожной записи. Существующий Android status-only код уже использует song.id как UI identity/stale fence, поэтому повторная косметическая правка клиента не устранит NOT_INDEXED.

Без разрешённого production mapping/alias для Yandex MediaSession ID → service_track_id эти песни нельзя безопасно переводить в approved/pending/none или открывать CTA. Такой mapping относится к резервному варианту 3 либо к отдельному изменению серверного контракта; оба сейчас запрещены. **Остановиться здесь: не менять код, не запускать новую APK, не начинать вариант 3 и не обходить production fence.**
