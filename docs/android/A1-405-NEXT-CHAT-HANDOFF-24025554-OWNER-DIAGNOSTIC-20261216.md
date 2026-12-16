# CELIKOM Android A1-405 — историческая передача после APK 24025554 (superseded)

> **ИСТОРИЧЕСКИЙ ДОКУМЕНТ, БОЛЬШЕ НЕ АКТУАЛЕН.** APK 24025554 superseded версиями 24025555–24025557; диагностика 24025557 уже получена. Текущее ДЗ: [A1-405-NEXT-CHAT-HANDOFF-24025557-OWNER-FAIL-20261216.md](A1-405-NEXT-CHAT-HANDOFF-24025557-OWNER-FAIL-20261216.md). Этот файл сохраняет историю предыдущего этапа. Не следовать старой инструкции ожидать диагностику 24025554. Исторический handoff по 24025553 сохранён как история: https://github.com/manufact-test/nomusic/blob/experiment/android-a1-405-combined-owner-honor50-20261214/docs/android/A1-405-NEXT-CHAT-HANDOFF-24025553-SONG-ID-STATUS-20261216.md

## 0. Первое сообщение следующему чату — прочитать и выполнить

Продолжаем CELIKOM Android A1-405.

Последняя проверенная владельцем версия — 24025553. Она дала FAIL по статусам. После анализа её диагностики была сделана status-only коррекция и собрана одна новая проверочная APK 24025554. Владелец ещё не прислал диагностику работы 24025554.

**Твоя первая задача сейчас — ознакомиться с этим ДЗ и связанными документами, зафиксировать текущую точку и ждать диагностику 24025554.** Не проси повторно TXT 24025553: он уже приложен и разобран. Не проси владельца пересказывать историю. Не начинай исправления до новой диагностики.

После получения новой диагностики:
1. Убедись по WINDOW_BUILD_VERSION, что файл относится к 24025554.
2. Разбери именно новые события status-only цепочки и сравни их с результатами 24025553.
3. Определи, что реально изменилось и что осталось сломанным.
4. Продолжай только вариант №2 и только в разрешённом status/UI слое.
5. Если результат упирается в отсутствие серверного соответствия для NOT_INDEXED, не выдумывай NONE и не запускай вариант №3. Зафиксируй конкретный блокер и остановись до отдельного решения владельца.

Не собирай промежуточные APK. Следующая APK допустима только одна, после исправления подтверждённой диагностики, полного интеграционного test gate и Android source compile PASS.

## 1. Репозиторий и точка старта

- Репозиторий: https://github.com/manufact-test/nomusic
- Единственная рабочая ветка: experiment/android-a1-405-combined-owner-honor50-20261214
- HEAD после документационного checkpoint: 668fcd3fecb633fc7807ad5249e2e5be1fd3e020
- Source commit APK 24025554: d8797c8dff9d786e256873bc9a569576e1a6f9d8
- Предыдущий исходный status-only fix: a3e78fc1e8b603b475b01c35abac934a9068bd7f
- Исправление только тестового вывода: cf2e6ea59db82d3fed8c5e200e7fde6f4092f3d4
- Build marker commit для 24025554: d8797c8dff9d786e256873bc9a569576e1a6f9d8
- Не создавать ветки, PR, merge, revert или cherry-pick.

Связанные документы:
- Предыдущий полный handoff и история 24025553: https://github.com/manufact-test/nomusic/blob/experiment/android-a1-405-combined-owner-honor50-20261214/docs/android/A1-405-NEXT-CHAT-HANDOFF-24025553-SONG-ID-STATUS-20261216.md
- Карта вариантов: https://github.com/manufact-test/nomusic/blob/experiment/android-a1-405-combined-owner-honor50-20261214/docs/android/A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md
- Технический аудит и production ID contract: https://github.com/manufact-test/nomusic/blob/experiment/android-a1-405-combined-owner-honor50-20261214/docs/android/A1-405-TECHNICAL-AUDIT-24025550-20261216.md
- Owner acceptance / история APK: https://github.com/manufact-test/nomusic/blob/experiment/android-a1-405-combined-owner-honor50-20261214/docs/android/A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt

Секция 15 технического аудита содержит уже выполненную read-only проверку production ID contract. Не запускать повторно старый Floki run attempt 2 и не обходить FLOKI_STALE_REQUEST_REFUSED. Текущая правка не требует повторять уже доказанный contract gate.

## 2. Последняя проверка владельца: APK 24025553 — FAIL

Диагностический файл уже получен и разобран:
- CELIKOM-A1-Diagnostics-1797415978547.txt
- 3107 строк, в событиях WINDOW_BUILD_VERSION указан V24025553.
- Не просить этот файл повторно и не коммитить приватный TXT в GitHub.

Сообщение владельца по результату 24025553:
- На все собственные песни окно показывало «Не удалось проверить версию песни целиком».
- На чужие песни в «Моей волне» показывало «Статус песни целиком пока не определён».
- Это ухудшение относительно ожидаемого поведения; owner acceptance 24025553 = FAIL.

Факты, извлечённые из TXT:
- 11 METADATA_HTTP_RESULT: 5 APPROVED и 6 UNKNOWN.
- Все 11 получили HTTP JSON response, callback был доставлен, результат дошёл до METADATA_RESOLUTION / WINDOW_STATUS_APPLY.
- Все шесть UNKNOWN содержали серверную причину NOT_INDEXED.
- Для ряда ревизий отсутствовал exact Publisher ID (NO_EXACT_PUBLISHER_TRACK_ID), при этом существующая выбранная MediaSession публиковала current-song identity.
- TXT обезличивает названия/ID digest-ами. Нельзя приписывать конкретный digest конкретному названию без отдельного доказательства.
- События FILEINFO_BIND / MAINLINE_PLAYBACK_TRACE в TXT не дают разрешения расследовать эти слои.

Вывод: для 24025553 это не общий обрыв HTTP и не просто недоставленный callback. Серверный metadata lookup реально отвечал NOT_INDEXED для части песен. UI обязан оставаться fail-closed, пока нет подтверждённого каталожного ID.

## 3. Что было изменено после FAIL 24025553

В commit a3e78fc1e8b603b475b01c35abac934a9068bd7f сделана узкая status-only коррекция:

1. Удалён экспериментальный прямой вызов exact status endpoint с числовым MediaSession song.id.
2. Оставлен exact lookup только по подтверждённому Publisher/catalogue ID.
3. Если подтверждённого Publisher ID нет, status layer использует metadata resolver по уже отображаемым title / artist / album / duration.
4. MediaSession song.id остаётся идентичностью отображаемой текущей песни и ключом stale/revision fencing; он не присваивается Publisher ID и не передаётся в Suggest/Upload.
5. Добавлен Java regression case: числовой MediaSession ID (12345) запускает metadata resolver; сервер может вернуть отдельный catalogue ID (9109) и APPROVED; NOT_INDEXED остаётся UNKNOWN и не выдаёт action ID.
6. Обновлены status contract test и HTTP fixture; тестовый вывод исправлен отдельным commit cf2e6ea59db82d3fed8c5e200e7fde6f4092f3d4.

**Важно о причине:** предыдущий ответ ассистента слишком категорично назвал сравнение двух ID доказанной причиной всех симптомов. Доказано, что в 24025553 существовал прямой путь передачи MediaSession ID в exact endpoint, хотя production endpoint ожидает service_track_id. Это некорректный и небезопасный путь. Но без новой диагностики 24025554 нельзя утверждать, что именно он объясняет все симптомы владельца или что новая APK исправила их.

## 4. Production contract — уже известен, не исследовать заново

В техническом аудите, секция 15, сохранено существующее read-only доказательство production-контракта:

- GET /api/v1/tracks/version-status вызывает TrackUploadStatusService.state(service, track_id), который ищет данные по tracks.service_track_id / track_requests.service_track_id. Exact endpoint ожидает catalogue service_track_id, а не произвольный numeric MediaSession ID.
- Произвольный numeric ID может привести к status=none и can_suggest/can_upload=true при отсутствии каталожной строки. Поэтому нельзя посылать Snapshot.id в exact endpoint: это может создать ложный NONE и открыть CTA.
- GET /api/v1/tracks/version-status-by-metadata выполняет exact title + artist + album и duration tolerance ±1500 ms. Ровно одна запись возвращает её service_track_id; ноль совпадений возвращает UNKNOWN/NOT_INDEXED без ID; несколько — UNKNOWN/AMBIGUOUS без ID.
- Suggest/Upload должны получать только проверенный catalogue service_track_id, возвращённый сервером для той же текущей песни.
- Существующий read-only acceptance: run 49651014749 attempt 1. Attempt 2 был отклонён FLOKI_STALE_REQUEST_REFUSED; не обходить fence и не повторять старую попытку.

**Следствие:** новый клиент не может безопасно превратить серверный NOT_INDEXED в NONE, просто передав туда song.id. Если после проверки 24025554 останется NOT_INDEXED, нельзя выдавать ложный статус или открывать кнопки. Вариант 3 (status-alias mapping) и любые изменения сервера/БД не разрешены без отдельного согласия владельца.

## 5. APK 24025554 — собрана, но ещё не проверена владельцем

- Build run: https://github.com/manufact-test/nomusic/actions/runs/49808608700
- Artifact: celikom-a1-405-honor50-apk, ID 17005881812
- Artifact page: https://github.com/manufact-test/nomusic/actions/runs/49808608700/artifacts/17005881812
- Source commit: d8797c8dff9d786e256873bc9a569576e1a6f9d8
- versionCode: 24025554
- package: pro.celikom.yandex.nativeclonelab
- APK size: 72,019,948 bytes
- APK SHA-256: 8a3929dcc418c4cee2f1ce3b475e3e8832e7a9de1f4995f107a514a9efd25998
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf
- Install mode: UPDATE_EXISTING; не удалять приложение и данные.
- В artifact ровно одна APK; локально извлечённая APK совпала с SHA-256 из BUILD-PROVENANCE.
- APK signature verification: PASS; package/version/signer assertions: PASS.
- Product release: false.

Проверки CI:
- Test-only run 49808424547: SUCCESS. В логе подтверждены 94 publisher-only presence checks, embedded WebPanel A→B→A / My Wave / stale / CTA cases, HTTP→Java Presence→CTA→embedded JS integration: 17 states, 28 GETs, stale/owner fences; 25 status trace contract tests PASS.
- Android source compile run 49808249439: SUCCESS для production status source из commit a3e78fc.
- Owner build run 49808608700: SUCCESS; один подписанный APK artifact.
- Первый test-only запуск 49808248857 завершился FAIL из-за синтаксической ошибки в строке вывода теста; исправлено commit cf2e6ea, повторный test-only run 49808424547 прошёл.
- Redroid Android 13 runtime: NOT TESTED — guest APEX/init/infra failure произошёл до установки APK.
- HONOR 50 runtime: ожидается диагностика владельца; пока NOT TESTED / OWNER ACCEPTANCE PENDING.

Вложенный README artifact содержит историческую строку «UPDATE_EXISTING поверх 24025551». Фактическая последняя установленная владельцем версия по TXT — 24025553. APK 24025554 имеет более высокий versionCode, тот же package и тот же owner signer. Устанавливать только поверх существующей CELIKOM; если Android предлагает удалить приложение или очистить данные — остановиться. Не удалять ничего ради установки.

## 6. Что делать после получения новой диагностики 24025554

Сначала проверить:
- WINDOW_BUILD_VERSION = V24025554;
- текущую песню / revision / ownerEpoch и generation;
- WINDOW_EXACT_QUERY — только если есть настоящий Publisher ID;
- metadata request / response: reason, status, возвращённый catalogue ID (только безопасные digest-поля), duration/metadata result;
- METADATA_RESOLUTION, WINDOW_STATUS_APPLY, stale/rejected callbacks;
- финальный window payload, UI status и состояние обеих CTA;
- наличие повторного/двойного запроса и перенос статуса между песнями;
- различия между «Нашими песнями» и «Моей волной».

Сравнить результат с 24025553:
- собственные песни: ушла ли «Не удалось проверить версию песни целиком»;
- чужие песни My Wave: не застряли ли на «Статус песни целиком пока не определён»;
- approved/pending/none/unknown отображаются по серверному контракту;
- Suggest/Upload остаются закрыты на approved/pending/unknown/not_indexed/ambiguous/error;
- только подтверждённый NONE с verified catalogue ID может открыть Suggest; Upload дополнительно требует допустимой duration и server can_upload.

Не сопоставлять digest с названием песни по догадке. Не публиковать и не коммитить приватный TXT.

## 7. Дальнейшая реализация — только после разбора диагностики

Если диагностика докажет клиентский дефект в status layer:
- исправлять только NativeWindowSongPresence.java и узкие status-only участки NativeCelikomWebPanel.java;
- сохранять song.id как current-song identity / stale fence, а Publisher service_track_id — отдельным подтверждённым ключом;
- не делать fuzzy/title-only match и не превращать NOT_INDEXED/AMBIGUOUS в NONE;
- сохранять pending normalization: status=none + request_status=pending + state=requested → PENDING;
- сохранять exact metadata contract, canonical NFC/NFD и whitespace normalization только в рамках точного unique match;
- не менять обработчики действий так, чтобы они принимали unverified ID;
- после правки пройти полную интеграционную матрицу HTTP → Java Presence → window payload → embedded JS → CTA/native action guard и Android source compile;
- только затем разрешена одна следующая owner APK.

Если диагностика показывает, что сервер корректно возвращает NOT_INDEXED из-за отсутствия/неоднозначности точной каталожной записи, это не клиентский баг, который можно безопасно исправить косметикой. Не придумывать соответствие. Не начинать вариант 3 и не менять production server/DB. Сформулировать один точный блокер и ждать отдельного решения владельца.

## 8. Жёсткие границы проекта

Не трогать и не исследовать:
- аудиоподмену, проигрывание, playback, renderer, source hooks, queue, MAINLINE, Restore/Start/Stop;
- FileInfo request/response, FileInfo correlation, producer joins, audio grants/cache;
- Cipher, ExoPlayer/MediaDataSource, аудиокодеки, AudioTrack;
- ExitCallsiteWitness.java, NativeCurrentSong.java, NativeYandexTrackLink.java, любые MediaSession hooks/producer;
- Passport, Android Account, AccountManager, SyncProvider, manifest/permissions, vendor XAPK;
- production server handlers, серверную БД, каталог и любые writes;
- package/signature, платежи, подписки, публикацию/релиз.

Не начинать вариант №3. Не создавать дополнительные APK для диагностики «на всякий случай». Не повторять широкое исследование. Не просить владельца снова выполнять тесты по отдельным мелким правкам. Не отчитываться каждые несколько минут; работать блоками и сообщать только существенные результаты.

## 9. Условия завершения

A1-405 не считается завершённой, пока:
- диагностика 24025554 разобрана;
- все статусные сценарии и обе CTA соответствуют production contract в «Наших песнях» и «Моей волне»;
- полные интеграционные тесты и Android source compile PASS;
- protected diff не содержит изменений защищённых слоёв;
- одна финальная owner APK прошла проверку на HONOR 50;
- владелец подтвердил результат.

Пока это не выполнено, статус проекта: IN PROGRESS / OWNER ACCEPTANCE PENDING.
