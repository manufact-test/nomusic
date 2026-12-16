> **CURRENT ENTRYPOINT — 17.12.2026:** do not follow the historical instructions below as current work orders. The authoritative handoff is [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md); the consolidated task/regression history is [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md). This 16 Dec message is superseded; its 24025550–24025553 instructions are historical. Use the 17 Dec handoff. Verify the live branch HEAD before acting.

---

# CELIKOM Android A1-405 — первое сообщение следующему чату / полное ДЗ

> **УСТАРЕВШАЯ ПЕРЕДАЧА ПОСЛЕ APK 24025550.** Не выполнять её старые шаги/ожидания 24025551–24025553. Единственная актуальная передача после owner FAIL 24025553: [A1-405-NEXT-CHAT-HANDOFF-24025553-SONG-ID-STATUS-20261216.md](A1-405-NEXT-CHAT-HANDOFF-24025553-SONG-ID-STATUS-20261216.md).

Продолжаем существующую работу после неудачной проверки APK **24025550** на HONOR 50 и завершённого глубокого технического аудита. Владелец согласовал направление: **одно комплексное исправление статусов, полноценная интеграционная проверка, затем одна APK.** Не возвращайся к циклу «нашёл мелочь → собрал APK → владелец снова тестирует».

## Обязательные документы и исходники

GitHub: https://github.com/manufact-test/nomusic

Единственная рабочая ветка: `experiment/android-a1-405-combined-owner-honor50-20261214`.

Прочитай в этой ветке:
1. `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md` — актуален **раздел 21**, предыдущие разделы — история.
2. `docs/android/A1-405-TECHNICAL-AUDIT-24025550-20261216.md` — сохранённый 11-страничный аудит в Markdown, доказанные дефекты, ссылки и матрица.
3. `docs/android/A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md` — все три решения, не потерять запасной путь.
4. Этот файл — актуальная самостоятельная передача. Предыдущая редакция сохранена в Git на 9bebbdc5e252a7abc6955cc6c4e7d822ee3d35f5; не выполнять старые указания ждать 24025548/49/50.

**Не проводи исследование заново.** Проверь только HEAD, конкретные методы из аудита и единственный незакрытый read-only вопрос по серверному контракту. Затем иди по этапам ниже. Не требуй от владельца заново присылать уже исследованный TXT/отчёт. Новая диагностика нужна только если конкретный факт нельзя иначе установить или при приёмке следующей APK.

**Это единственный актуальный этап.** Владелец получил и проверил 24025550, сообщил FAIL: новая надпись «Версия песни CELIKOM доступна для подмены», обе CTA закрыты. Скриншот «Как в 2010 — Татем, Ямыч Восточный Округ» сам по себе корректен для действительно approved; нельзя объявить ни ошибку конкретного approved, ни успешность metadata API по одному скриншоту. Предыдущие три APK 24025548/49/50 не приняты. Владелец потребовал прекратить цикл мелких правок и сборок каждые 20 минут, сначала провести полный аудит, затем одно комплексное исправление. Аудит проведён, отчёт прочитан полностью и сохранён: [A1-405-TECHNICAL-AUDIT-24025550-20261216.md](A1-405-TECHNICAL-AUDIT-24025550-20261216.md). Самостоятельное актуальное первое сообщение: [A1-405-NEXT-CHAT-FIRST-MESSAGE-20261216.md](A1-405-NEXT-CHAT-FIRST-MESSAGE-20261216.md). Карта вариантов сохранена.

### Точка старта — не повторять исследование

- Репозиторий manufact-test/nomusic, единственная ветка experiment/android-a1-405-combined-owner-honor50-20261214. Код APK 24025550 — 372c19fad5ba2e80feb86b17c93706f7328c25f9; документационный checkpoint перед аудитом 9bebbdc5e252a7abc6955cc6c4e7d822ee3d35f5. В этой передаче только docs, никакого кода, сборок, деплоев.
- Последняя APK 24025550: [build 49741964133 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/49741964133), artifact 16972363493, SHA256 be324d6b49230a1b1e4525e2126c226e75e0832d673ec6174a479db39613ae6f, package pro.celikom.yandex.nativeclonelab, owner signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, UPDATE_EXISTING. CI SUCCESS не owner PASS.
- Вариант 1 exact Publisher ID недостаточен (NO_EXACT_PUBLISHER_TRACK_ID). Вариант 2 metadata lookup реализован, но имеет системные клиентские дефекты. Вариант 3 status-alias индекс НЕ начинать: только при доказанном принципиальном ограничении исправленного варианта 2 и отдельном согласовании.
- Уже исправлены: 24025549 — allowlist нового GET; 24025550 — пустой error="" при успехе и различие unknown/checking. Не отменять эти исправления.
- Доказанные аудитом дефекты с путями/строками: два источника approved (NativeCelikomWebPanel.windowVersionStatus, 429–439); metadata lookup зависит от canonical displayed ID (NativeWindowSongPresence.observe, 69–106); metadata customerGet без Context (WebPanel 127–143); запись none при уже подтверждённом grant в Suggest/Upload (WebPanel 631–640, 709–740); observe + refresh создаёт два query (WebPanel 418–427, Presence 94–125); тесты не проверяют всю цепочку. Существующий publisherForAction уже поддерживает metadataPublisherId; не переписывать без основания.
- TXT подтверждает смену revision/media_digest и успешную доставку WebView, но не конкретный metadata HTTP результат и не явный versionCode. Signed-grant override конкретного скриншота — гипотеза. Не объявлять её доказанным runtime фактом.

### Последовательность выполнения (обязательная)

**Этап 1 — read-only, единственный блокер перед правкой.** Сверить действующий production handler GET /api/v1/tracks/version-status-by-metadata на https://api.celikom.com (FlokiNET), особенно pending track_requests, replacement pending, status/state/request_status и can_suggest/can_upload. Использовать существующий разрешённый механизм чтения, не выводить секреты. Деплой и проверки ранее: 49650784524, 49651014749; 2308/2308 metadata, 250/250 matches, неизвестная запись unknown, auth required. Старый Hostinger не production. Не подменять фактический handler файлом main. Если нет доступа или контракт расходится, остановить затронутую часть, кратко описать блокер и согласовать. Если совпадает, сервер вообще не трогать.

**Этап 2 — единое status-only исправление.** Сверить указанные методы с HEAD, не повторять широкий аудит. Сделать NativeWindowSongPresence единственным источником UI status; signed grant — максимум safety guard, не override и не изменение аудиогрантов. Убрать противоречивую запись none при approval. Запускать metadata по уже отображаемым title/artist/album/duration без требования canonical displayed ID; результат привязать к revision/ownerEpoch/generation/displayed snapshot, verified server track_id использовать для status/actions, не угадывать ID. Убрать дублирующий observe/refresh. Сохранить stale fences, проверку текущего action key, auth, fail-closed. Добавить status-only trace по существующему Context: versionCode, revision/ownerEpoch, запрос, HTTP/result, digest verified ID/status, applied/stale, payload и CTA. Не логировать токены/приватные данные. Не изменять определение песни, playback или общую авторизацию. Если необходим выход за границы — остановиться и согласовать, не импровизировать.

**Этап 3 — интеграционные проверки ДО сборки.** Настоящие URL/allowlist/customerGet/JSON/callback → presence → Java payload → JS renderer → native Suggest/Upload handlers. Изолированный production-shaped HTTP fixture, без записи в production. Нельзя подставлять готовый согласованный payload вместо проверяемой цепочки. Сохранить unit-тесты, добавить регрессии по всем дефектам. Матрица из отчёта: approved, pending replacement, pending suggestion, none, unknown not_indexed/ambiguous, checking, 401/429/5xx, пустой album, Unicode/&/апостроф, отсутствие canonical displayed ID, grant conflict, duplicate query, поздний callback, ownerEpoch, A→B→A, обе категории, none→настоящий action с verified ID→pending. Для none Suggest разрешён, Upload только при допустимой duration; остальные состояния закрывают обе CTA. Проверить фактические can_suggest/can_upload и safety guards, не ослаблять их. Ошибки не становятся none и не висят в checking. Проверить diff на отсутствие изменений защищённых файлов. Если harness/стенд не позволяет доказать цепочку — не скрывать, не заменять её строковыми assertions и не запускать сборку ради галочки.

**Этап 4 — только после успешных интеграционных проверок одна owner APK.** Следующий кандидат 24025551, если фактически установленная версия 24025550; иначе строго выше реально установленной. Та же ветка, package, signer, UPDATE_EXISTING, без удаления данных. Не запускать build-only marker/workflow до gate; preflight/test-only не равно APK. Проверить compile, artifact с одной APK, SHA256, package, versionCode, signer; выдать прямую проверенную ссылку на .apk, не только ZIP/Actions. Если файл нельзя извлечь/выдать — сообщить, не придумывать sandbox путь. Redroid ранее не запускал VM; если повторится, это infra blocker, не runtime PASS/FAIL приложения.

**Этап 5 — owner приёмка и документация.** На HONOR 50 обе категории, несколько известных approved/pending/none/unknown, кнопки, A→B→A, сохранность музыки по наблюдению владельца. Никаких обещаний полного покрытия каталога. Зафиксировать результаты, обновить три документа и отчёт при новых доказательствах; не закрывать A1-405 без owner PASS. Если после исправления варианта 2 доказано ограничение сопоставления — отдельно согласовать вариант 3, не делать его автоматически.

### Абсолютный scope

Музыка и подмена в обоих режимах работали до статусных попыток. Не исследовать и не менять музыкальный движок, FileInfo, Cipher, MediaSession, playback, renderer, source hooks, audio grants/cache, vendor XAPK, Android Passport/Account P0, manifest/package/signature, серверное аудио, каталог/БД, платежи. Уже отображаемая песня — вход, не переделывать её определение. Не создавать ветки, merge, параллельные APK. Только status/UI/HTTP, тесты и документы. Read-only серверная сверка не является разрешением на серверные изменения. Владелец согласовал направление комплексного исправления, а текущий чат получил отдельное поручение только сохранить документы и передать ДЗ; выполнение этапов — следующему чату. Не ждать заново старой диагностики 24025548/49/50: её выводы уже зафиксированы. Не повторять исследование с нуля.


## Что сообщать владельцу

Кратко: что доказано, что исправлено, какие именно интеграционные сценарии прошли/не прошли, какие есть блокеры. Не отчитываться каждые 20 минут о мелочах. Не выдавать зелёный CI за успешную работу на телефоне. Не выдавать новую APK до gate. Если защищённый компонент потребуется менять, сначала отдельное согласование. Главное: работающую музыку и подмену не трогать.


## Дополнение после начала исполнения ДЗ (16.12.2026)

Это уже НЕ исключительно handoff. В статусном коде единственной ветки выполнено комплексное исправление варианта 2 без изменений музыки/Passport/Floki: `NativeWindowSongPresence.java`, `NativeCelikomWebPanel.java`, только status JVM/JS/Python tests и test-only workflow. Проверено: metadata без canonical UI ID, правильный Publisher ID в действии, один HTTP запрос на обновление, signed-grant как safety-only, exact pending requests, отсутствие ложных NONE/вечного checking, безопасный CTA при неизвестной длительности, URL Unicode/&, ABA/ownerEpoch и local pending. [Интеграционный test-only 49751667869](https://github.com/manufact-test/nomusic/actions/runs/49751667869) PASS; [Android source-only compile 49751132806](https://github.com/manufact-test/nomusic/actions/runs/49751132806) PASS на ближайшей предыдущей source-ревизии. Более поздний Android compile ещё в работе; не выдавать частичный результат за окончательный. Сборочный workflow подготовлен к `24025551`, и новый HTTP->Java->JS тест встроен ДО owner package; **APK не была создана**, пока нет отдельного явного `[build-only-a1-405]` marker.

Read-only re-run Floki на старом main SHA отклонён штатным `FLOKI_STALE_REQUEST_REFUSED` (никаких серверных изменений). Не пытаться обходить и не менять main. Предыдущий `49651014749` attempt1 успешно доказал 2308/2308 catalogued, 250/250 unique match и 401 auth; точный исходник production вставки сохранён в git на `9a7c8fad...`. Вариант 3 не трогать. Если дальнейшее исправление требуется — только status/UI/test, после compile и full gates одна APK, а затем проверка владельцем ОБОИХ режимов, музыки и кнопок. Без owner PASS не объявлять A1-405 завершённым.


## A1-405 owner APK 24025551 — verified single build after integrated status-only repair (16.12.2026)

- Единственная owner APK после комплексной status-only работы успешно собрана: [GitHub Actions 49752290552](https://github.com/manufact-test/nomusic/actions/runs/49752290552), **SUCCESS** по build-and-deliver, без других APK-кандидатов. Финальный source SHA `42dc7dc11f640e36af90a9fa16565dec062c3e7b`, ветка `experiment/android-a1-405-combined-owner-honor50-20261214`, artifact `celikom-a1-405-honor50-apk` ID `16977113046`.
- Архив извлечён, в нём **ровно одна APK**; отдельный файл `CELIKOM-A1-405-HONOR50-24025551.apk`, размер `72015852` байт, SHA256 `892b107d40b0c6b15e0ca57920054698b3af3f28eae769fd3d4a3d79fe4c54ba`. Самостоятельно из APK Signing Block и AndroidManifest проверены `versionCode=24025551`, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. `UPDATE_EXISTING` поверх 24025550, без удаления данных.
- Перед сборкой [test-only 49751667869](https://github.com/manufact-test/nomusic/actions/runs/49751667869) **PASS** с изолированной HTTP→Java Presence/CTA→embedded JS матрицей; [Android source-only compile 49751440651](https://github.com/manufact-test/nomusic/actions/runs/49751440651) **PASS** для финального Java-кода, последующие коммиты до сборки — тестовые ожидания, versionCode, документы и build marker. В owner build интеграционная проверка повторно прошла перед упаковкой, signer/package/version/hash gates PASS.
- **Owner runtime НЕ ПРОВЕРЕН**: HONOR 50 должен подтвердить статусы approved/pending/none/unknown, реальные CTA и actual Suggest/Upload (при подходящей duration) для «Наши песни» и «Моя волна», 12–16 переключений и A→B→A, сохранность работающей музыки. Redroid до сих пор **NOT_TESTED_INFRA_FAILURE**, CI не подменяет owner PASS. Это **не product release**.
- Protected diff от `75cc8dbe...` содержит только status-only `NativeWindowSongPresence.java`/`NativeCelikomWebPanel.java`, JVM/JS/Python tests, test-only/owner-build workflow и эти docs. Ни audio/FileInfo/Cipher/MediaSession/playback/Passport/vendor/сервер/БД не менялись. Вариант 3 **не начинался**. Production read-only re-run 49651014749 attempt 2 был отклонён старым SHA fence `FLOKI_STALE_REQUEST_REFUSED`, без серверных операций; исторический original PASS 49651014749 attempt 1 и deploy 49650784524 сохранены.
- **Ссылка на APK в конкретном чате**: `sandbox:/mnt/data/CELIKOM-A1-405-HONOR50-24025551.apk` (в другом container/session этот sandbox путь НЕ предполагать существующим). Для повторной передачи скачивать artifact 16977113046, извлекать одну APK, сверять SHA256/package/version/signer; нельзя давать ZIP вместо прямого APK.


## Продолжение варианта 2 — canonical metadata matching (16.12.2026)

Получена и прочитана owner-диагностика CELIKOM-A1-Diagnostics-1797409978308.txt от APK 24025551. Из 9 metadata запросов 4 завершились APPROVED, 5 UNKNOWN. Запросы/HTTP/callback/apply работали; конкретный JSON reason в старом trace потерян из-за generic STATUS_ONLY. Поэтому не утверждать, что UNKNOWN обязательно вызван клиентом: это может быть отсутствие/неоднозначность точного каталожного совпадения.

Добавлены strict retries для Unicode NFC/NFD и Unicode whitespace, только после unknown/not_indexed, через тот же metadata GET. Каждый вариант сохраняет точное совпадение title+artist+album+duration; разные IDs/status дают UNKNOWN/ambiguous. NativeCelikomWebPanel теперь логирует серверный reason и итоговый resolution/apply/stale. Локальный HTTP→Java Presence/CTA→embedded JS matrix расширен до 20 payloads, включая canonical match, NBSP match и conflict fail-closed. Test-only [49765163096](https://github.com/manufact-test/nomusic/actions/runs/49765163096) SUCCESS. Android source compile [49765061659](https://github.com/manufact-test/nomusic/actions/runs/49765061659) SUCCESS; test-only 49765163096 также SUCCESS. Единственная owner APK 24025553 теперь разрешена. Сервер/БД и все запрещённые music/Passport/FileInfo/MediaSession слои не изменялись. Вариант 3 не начинался.


## Финальная status-only регрессия до APK — metadata pending request (16.12.2026)

Обнаружено и исправлено: metadata GET должен нормализовать status/request_status/state через тот же exactCatalogueStatus(), что и exact-ID GET. Иначе pending suggestion (status=none, request_status=pending, state=requested) мог бы ошибочно отображаться как NONE. Добавлен реальный HTTP fixture → Java Presence → JS renderer case; matrix расширена до 21. Кандидат 24025552 superseded, не использовать. Следующая единственная owner APK — 24025553 после fresh test-only PASS и Android source compile PASS. Server/DB и все запрещённые music/Passport/FileInfo/MediaSession слои не трогать.


## Последний gate перед owner APK 24025553

Metadata GET теперь применяет shared exactCatalogueStatus(status, request_status, state); pending track_requests остаётся pending, а не none. Test-only 49767007211 PASS (21 HTTP→Java→JS payloads); Android source compile 49766615368 PASS для финального Java status-кода. Ранее собранный 24025552 (run 49766016399) superseded, не передавать владельцу и не устанавливать. Следующая и единственная owner APK для телефона — 24025553 после final build-and-deliver SUCCESS. Вариант 3 не начинался, server/DB и защищённые слои не менялись.


## Финальная передача owner APK 24025553

APK собрана: build 49767499609 SUCCESS, artifact 16984856042, ровно один APK. versionCode 24025553, package pro.celikom.yandex.nativeclonelab, UPDATE_EXISTING поверх 24025551, размер 72,019,948 байт, SHA256 26e8d2669d48f23fe9c0000cdaa1b184ee2013611bde112fcdb4bdc7e6c6361c, owner signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf. Provenance SHA совпал; apksigner/aapt gates PASS. Test-only 49767007211 PASS, source compile 49766703318 PASS. Runtime на HONOR 50 не подтверждён; владелец должен проверить оба режима. 24025552 superseded, не устанавливать. Защищённые слои, server/DB не менялись; вариант 3 не начинался.
