# CELIKOM Android — Stable 100.73; A1-615 100.74 standalone first-install package in preparation (31.12.2026)

## Текущая задача — публичный standalone APK 100.74 / 24025702

- Владелец подтвердил: использовать последнюю A1-615 / 100.74 целиком, **сохранить все диагностические изменения**. Ничего из диагностики не вырезать.
- Требуется один полный APK для сайта: 16 проверенных Yandex Music splits + CELIKOM module, один обычный `.apk`, без XAPK и дополнительных файлов.
- Старый A1-514 first-install на 100.13 падал после принятия условий Яндекса. 100.13 не использовать. Новый clean-install acceptance обязателен на актуальной 100.74 до публичной публикации.
- Release branch: `feature/android-a1-615-first-install-stable-20261231`. В нём обновляются только owner-stage/root release pins, чтобы использовать уже существующий точный A1-615 artifact. Builder и функциональный код не меняются; новый APK build не требуется.
- Публичный Stable пока остаётся **100.73 / 24025701**. Ничего ещё не опубликовано. Сначала PR/CI → чистая установка уже существующего APK 100.74 и первый вход → owner-stage точного artifact → protected owner approval → root publication без пересборки.
- Подробный точный порядок: `docs/android/CELIKOM-A1-615-FIRST-INSTALL-PUBLIC-RELEASE-HANDOFF-20261231.md`.

## Последний Stable — A1-614 / CELIKOM 100.73

- **Статус: STABLE OTA PUBLISHED.** PR [#193](https://github.com/manufact-test/nomusic/pull/193) объединён; merge commit `0322cddbca2a2d344b53ab10056ba5e26c46dada`. Release source commit `5dc2f868e7483523509bf52778f8abe4c8121ed2`.
- **Версия:** CELIKOM **100.73 / versionCode 24025701**, package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` поверх **100.72 / 24025700**.
- **APK SHA-256:** `1e02258fd9c9fea9c6f013f786f13ac6acd8e8e3ae1b00b997cad4d8ae5f1e97`; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Owner build [52971115134](https://github.com/manufact-test/nomusic/actions/runs/52971115134) SUCCESS; approval run 52972910475 SUCCESS; root publication [52973655076](https://github.com/manufact-test/nomusic/actions/runs/52973655076) SUCCESS.
- **Stable feed:** https://celikom.com/updates/android/a1-stable.json
- **Stable APK:** https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- Physical HONOR 50 STOP/Start acceptance remains pending; publication does not prove runtime behavior.

## Исходная приватная A1-615 сборка — 100.74 UPDATE_EXISTING (уже передана; не финальный clean-install acceptance)

- **PR/source:** [PR #194](https://github.com/manufact-test/nomusic/pull/194), head `2f52edb576b6bc48b7ebdda5a6a387427f5d7b56`, merged to `main` at `1e0f4d09ab8ef00756745135327248c6fe270b48`.
- **Только delivery-процесс:** workflow recipient certificate обновлён delivery-only commit `7e1e0127b1e06fbe64ea27dc604e2b66dd77ed2c`; tagged trigger commit `b593bcfa617111c327f7fc605f0191c12e05d41d`. Функциональный код A1-615 не менялся.
- **Проверки:** final owner workflow [52988068719](https://github.com/manufact-test/nomusic/actions/runs/52988068719) SUCCESS; `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`. A1-562 [52988068707](https://github.com/manufact-test/nomusic/actions/runs/52988068707) и A1-563 [52988068791](https://github.com/manufact-test/nomusic/actions/runs/52988068791) — SUCCESS.
- **APK:** CELIKOM **100.74 / versionCode 24025702**, package `pro.celikom.yandex.nativeclonelab`; только `UPDATE_EXISTING` поверх **100.73 / 24025701**. `first_install_authorized=false`, `product_release=false`.
- **Обычный файл передан владельцу:** `CELIKOM-A1-497-24025702-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72,687,654 bytes**, SHA-256 `809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6`.
- **Подпись APK:** прежний постоянный owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `apksigner verify` SUCCESS в workflow; локальная сверка сертификата подписи совпала с постоянным signer.
- **CMS transport:** artifact ID `18339757442`, `celikom-a1-615-10074-24025702-update-existing-private-encrypted.zip`, size **72,718,332 bytes**, ZIP SHA-256 `f43722c11ffbd64697e3e240b7f27925f198e364badd5a6658fb00ffd8672a86`; CMS SHA-256 `b1483fd62161d723c6220eec639f53376f954d51e7d9406a7c77eb3a1bb14b80`. CMS recipient certificate fingerprint `67:FE:81:C5:6F:AC:1C:1D:14:53:44:B6:9A:0E:3F:AF:90:05:CF:66:07:F4:E2:6C:A2:7D:59:26:C3:EE:FC:4F`, paired with the owner-provided P12. APK signer and CMS recipient are separate keys; do not confuse their fingerprints.
- **Superseded attempt:** artifact `18338017531` was encrypted to the old recipient certificate `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`; it was not used for delivery.
- **Публикация/runtime:** Stable/OTA/Store не публиковались. `native_runtime_tested=false`, `audio_tested=false`; физический HONOR 50 STOP/Start и audio acceptance остаются NOT TESTED.

### Важное для следующих Stable-публикаций

Root workflow reads `.github/release/android-a1-497-promotion-request.json` from **main**, not from the protected approval branch. Before triggering approval/root publication, synchronize the exact request on both `main` and `feature/android-main-update-center-20261220`: versionCode, SHA-256, build run, verify run and source commit must all match the candidate and approved marker. A branch-only update with stale main metadata causes root preflight failure even when approval succeeded. For A1-613 this was corrected in main commit `601c9f7e21c0f81b40f6017858c1d52d945db345`; retriggered preflight #63 passed and root promotion #39 completed successfully. Do not rebuild the APK to recover this class of metadata mismatch.

## Режим следующего чата — завершить A1-615 standalone release, затем ждать поручения (31.12.2026)

### Роль и границы

Основная задача чата — **выпускать приватные Android APK по конкретному поручению владельца**. Владелец будет присылать готовый PR/commit и параметры сборки. Чат проверяет, правильно переносит согласованную работу в `main`, проводит один штатный owner build и передаёт обычный установочный `.apk`.

A1-615 100.74 / 24025702 уже собрана как один полный APK и передана владельцу. Сейчас отдельным release-prep циклом настраивается Stable pipeline для использования именно этих байтов; новой APK-сборки не требуется. UPDATE_EXISTING — provenance, а не patch. Не считать задачу закрытой до clean-device first-launch acceptance и последующей owner-approved Stable публикации.

По умолчанию обычные APK-задачи остаются приватными `UPDATE_EXISTING`. Текущая задача A1-615 — отдельное прямое поручение на публикацию уже собранного полного standalone APK 100.74 после чистой установки и явного protected owner approval. Слияние PR и приватная сборка сами по себе НЕ публикуют Stable. Не разрабатывать инициативно новые функции, не разбирать диагностику без запроса, не делать рефакторинг/откаты/«улучшения заодно». Не трогать Windows, расширение, сайт, сервер, GOLD audio, UI, ID-A/ID-B, API и POST/Upload, если задача явно не касается этих частей.

### Что прочитать до начала работы

1. `README.md` и `docs/project-status.md` — общий контекст CELIKOM; исторические записи не считать текущим состоянием.
2. Этот файл `docs/android/NEXT-CHAT.md` — текущая передача и последний релиз.
3. `docs/android/APK-RELEASE-PLAYBOOK.md` — обязательный пошаговый регламент приватной сборки.
4. `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md` — техническая процедура; использовать её новую верхнюю запись, старые версии ниже — история.
5. Верхнюю актуальную запись `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md` — версии, подпись, hashes и откаты.
6. `.github/workflows/android-a1-497-owner-private.yml` — фактические условия запуска, validation и build. Не запускать workflow только потому, что его прочитали.
7. По текущему Android Update Center — `CELIKOM-A1-496-UPDATE-CENTER-DESIGN-AND-OWNER-QA-20261220.md`; по публичному OTA/root — документы A1-497. Последние нужны только если владелец отдельно поручит OTA/Stable, а не для обычной приватной APK.

### Как правильно переносить задачу в main

1. Получить от владельца точный PR или commit и прямое поручение на выпуск APK. Если прислана только диагностика/вопрос — не собирать.
2. Перед любым действием заново получить live HEAD `main`, открыть конкретный PR, проверить, что его base — `main`, зафиксировать точный head SHA и посмотреть полный diff. Проверять только порученный PR; не объединять соседние PR.
3. Убедиться, что diff соответствует задаче, не содержит лишних функциональных изменений, а все обязательные PR CI checks успешны. Если проверки красные, PR не сливать и APK не собирать.
4. Слить **только этот PR** штатно через GitHub Pull Request. Не переносить функциональный код прямыми коммитами в `main`, не использовать force-push и не подменять source commit. После merge проверить merge commit, обновить live HEAD `main` и убедиться, что в рабочей линии находится именно согласованная правка.
5. Только после этого готовить релиз: сверить актуальную версию, фактическую установленную у владельца базу, свободный versionCode, package, install mode и все активные version guards/ожидаемые имена APK одним проходом. Не угадывать номер и не считать, что владелец уже установил последний Stable.
6. Запустить проверки для точного candidate commit: PR CI, отдельные A1-562 и A1-563; обязательный полный diff/source/JVM/JS gate также встроен в owner workflow. Дождаться SUCCESS. Не запускать дублирующий preflight, если тот же gate уже будет выполнен в единственном owner workflow.
7. Обычная приватная APK запускается на `main` через `.github/workflows/android-a1-497-owner-private.yml`. Предпочтительный способ — **один** release-prep commit с маркером `[build-only-a1-497]` в сообщении коммита и с изменением файла, который входит в `paths` этого workflow. Альтернатива — один `workflow_dispatch`; он заменяет маркерный запуск. Никогда не использовать оба способа для одной версии. Маркер `[first-install-a1-497]` запрещён для обычного обновления.
8. Проверить один workflow run: `validate-private-target-generators=SUCCESS`, затем `build-and-deliver=SUCCESS`; A1-562/A1-563 на том же candidate commit — SUCCESS. Должен быть ровно один ожидаемый artifact. Если build job SKIPPED — APK не собрана.
9. Actions artifact содержит зашифрованный CMS, а не обычную APK. CMS recipient key и постоянный APK signing key — РАЗНЫЕ ключи; их fingerprints не должны совпадать. До сборки проверить, что workflow recipient certificate соответствует доступному owner P12, и выполнить тестовое CMS encrypt/decrypt на dummy-файле. В workflow хранить только публичный recipient certificate; private half остаётся вне репозитория. После сборки расшифровать artifact соответствующим P12, сверить размер/SHA-256, `apksigner verify`, package `pro.celikom.yandex.nativeclonelab`, versionCode и постоянный owner signer. Передать владельцу только обычный `.apk`, никогда ZIP/CMS.
10. После передачи записать фактические run IDs, artifact ID, version/base, размер, SHA, signer и честный runtime status в NEXT-CHAT и ledger. Документационный cleanup — без build marker. Если из-за затронутого path запустится validation с `build-and-deliver=SKIPPED`, это ожидаемая проверка, а не новая сборка. После передачи остановиться и ждать.

### Текущая контрольная точка

- Последний функциональный source merge — PR [#194](https://github.com/manufact-test/nomusic/pull/194), A1-615; merge commit `1e0f4d09ab8ef00756745135327248c6fe270b48`.
- Последний публичный Stable — **A1-614 / 100.73 / 24025701**; опубликован и подтверждён root run [52973655076](https://github.com/manufact-test/nomusic/actions/runs/52973655076).
- Последняя приватная APK — **A1-615 / 100.74 / 24025702**, обычный файл передан; owner workflow [52988068719](https://github.com/manufact-test/nomusic/actions/runs/52988068719) SUCCESS; artifact ID `18339757442`; APK SHA `809df622468a3b82f76464be1611d00341cb2da3242e2190d921bce85c32d6c6`.
- A1-562 [52988068707](https://github.com/manufact-test/nomusic/actions/runs/52988068707) и A1-563 [52988068791](https://github.com/manufact-test/nomusic/actions/runs/52988068791) — SUCCESS.
- CMS transport использовал recipient certificate из owner P12 (`67:FE:81:C5:6F:AC:1C:1D:14:53:44:B6:9A:0E:3F:AF:90:05:CF:66:07:F4:E2:6C:A2:7D:59:26:C3:EE:FC:4F`); постоянная APK-подпись осталась `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **A1-615 clean-install / public Stable задача открыта.** Использовать только точный существующий APK SHA `809df622…32d6c6`; clean-install acceptance ещё не получен. Не публиковать до owner acceptance.
- Физическая проверка STOP/Start и аудио на HONOR 50 не выполнена. Не заявлять runtime PASS.

После ознакомления с проектом ждать следующего конкретного поручения владельца. Не предлагать инициативных задач и не запускать ничего самостоятельно.
---

# Архивная передача — A1-611: приватная 100.70 собрана, runtime-тест ожидается (31.12.2026)

A1-611 объединена с A1-609/610 в текущей приватной сборке CELIKOM **100.70 / 24025698** для обновления поверх **100.69 / 24025697**. A1-611 использует уже существующее строгое подтверждение фактического selected playback только для корректного показа статуса существующей версии, если каталог сообщает UNKNOWN/NONE или неверную редакцию. Новых resolver, ID-A/ID-B lookup, GET/POST, action permissions, audio/decoder/queue changes нет. Runtime на HONOR 50 ещё не проверен.

## Архивное правило следующего чата — 30.12.2026 (заменено верхней записью)

Следующий чат работает прежде всего как оператор выпуска APK по прямому поручению владельца. Обычно владелец передаёт готовый PR/commit и короткое сообщение со сборочными параметрами. Задача — проверить, объединить только указанный PR, подготовить только необходимые version guards/release metadata, запустить штатную приватную сборку один раз и передать обычный APK.

- Не разрабатывать новые функции и не диагностировать продукт самостоятельно. Не менять функциональный код PR, UI, audio, ID-A/ID-B, API, POST/Upload и соседние механизмы.
- Не делать откаты, дополнительные улучшения, рефакторинг, переименование процесса доставки или публичные релизы.
- Не собирать APK, если пользователь только прислал диагностику/попросил разобраться. Ждать явного поручения на сборку.
- До запуска проверить все номера версий, активные guards и ожидаемые имена файлов одним проходом. Не допускать последовательных падений из-за забытых versionCode или APK filename.
- Один candidate — один owner workflow. Не дублировать validate/build, не запускать marker и workflow_dispatch одновременно, не делать повторные сборки без подтверждённой причины.
- A1-562 и A1-563 проверять по тому же candidate commit; дождаться SUCCESS до передачи APK. Если они ещё работают после owner build, просто дождаться, не запускать новую сборку.
- Цель по скорости — около 15–20 минут на весь цикл (сам owner build ранее занимал около 8–9 минут), при этом проверки не пропускать. Не отправлять промежуточный поток технических отчётов: вернуться с готовой APK либо с конкретным blocker.
- Пользователю передавать только обычный APK, не ZIP/CMS artifact. Установка — поверх предыдущей CELIKOM через UPDATE_EXISTING, без удаления приложения и данных.
- Build/signature checks не объявлять runtime-проверкой. Физический тест на HONOR 50 — отдельный результат.

При отсутствии нового поручения ничего не запускать и не менять — дождаться задачи владельца.

## Актуальный статус релиза 100.70

- PR [#188](https://github.com/manufact-test/nomusic/pull/188) объединён в `main`; merge commit `bf79ecbf87f2ffd770e4fd672393ced089a798ca`, PR head `ee57485ab0ce45d543c2b5c0820a2258da50577f`.
- Исходный commit приватной сборки: `a7455cf31137797c74f90d47d618ecb46731fc1b`.
- Cleanup/docs commit `2fa4a8625f712732ab71c6667f4704fa7b04406a` восстановил стандартный transport certificate и прошёл owner validation SUCCESS (20/20), build SKIPPED; A1-562 #52854406747 и A1-563 #52854406849 — SUCCESS. Повторной сборки не было.
- После release cleanup идут только docs-only handoff commits без build marker. При старте следующего чата обязательно получить live HEAD ветки main заново; не использовать cleanup/source commit как текущий HEAD. Последний source commit, из которого собрана 100.70, остаётся `a7455cf31137797c74f90d47d618ecb46731fc1b`.
- CELIKOM **100.70 / versionCode 24025698**, package `pro.celikom.yandex.nativeclonelab`, install mode только `UPDATE_EXISTING` поверх **100.69 / 24025697**.
- Обычный APK: `CELIKOM-10070-24025698.apk`, **72 683 558 байт**, SHA-256 `8088f08f0aee4242e462628917d09cf1fd8f567a430a405a1f3ca840eb332931`.
- Android manifest `versionName`: `2025.10.4 #120.1gpr`; CELIKOM release/versionCode — 100.70 / 24025698.
- Owner workflow [#52852156288](https://github.com/manufact-test/nomusic/actions/runs/52852156288): `validate-private-target-generators=SUCCESS` (20/20), `build-and-deliver=SUCCESS`; first-install authorization disabled and first-install gate SKIPPED. A1-562 [#52852156257](https://github.com/manufact-test/nomusic/actions/runs/52852156257) и A1-563 [#52852156396](https://github.com/manufact-test/nomusic/actions/runs/52852156396) — SUCCESS; все PR CI checks — SUCCESS.
- Постоянный owner signer сохранён: SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. `apksigner verify`, package/versionCode gate и owner signer gate прошли.
- CMS transport: artifact ID `18282543477`, ZIP размер **72 713 559 байт**, ZIP SHA-256 `b2e8cd0bd6d5f4df6e4fd32e5ca4e4fb034f1e2108415a05b30393dc6fa5c347`; CMS SHA-256 `dd129b1bfa519ca96348ffb7861965e39c6ffd63c88312d62bc2e2e5540c0d94`. Artifact содержал только зашифрованный CMS и метаданные; plaintext APK в GitHub не загружался. Локальная расшифровка успешна; SHA/размер совпали с `PRIVATE-DELIVERY-MANIFEST.txt` и `SHA256SUMS.txt`.
- Временный transport certificate SHA-256 `CC:79:28:14:BF:CC:DC:FB:58:4D:81:54:21:A6:38:9A:A7:65:99:E4:38:14:24:74:8E:FC:AA:16:49:3B:3F:7B`. После доставки восстановлен стандартный сертификат: `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`; временный закрытый ключ удалён. Постоянная APK-подпись не менялась.
- **Runtime не подтверждён:** `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`. Фактический тест на HONOR 50 остаётся за владельцем; не называть APK runtime-tested.
- Никаких Stable/OTA/Floki/Store или публичных релизов. Следующий шаг — ручная проверка владельцем; новую APK не собирать без отдельного поручения.

## A1-611 — подтверждённое воспроизведение для статуса существующей версии

A1-611 использует weak reference на witness, который уже подтвердил точный selected-source read + PLAYING. Перед возвратом Publisher ID повторно проверяются тот же song object, revision, owner epoch, account/session scope, текущая MediaSession и текущий publisher identity; затем состояние сверяется повторно. Только это существующее положительное доказательство может исправить отображение existing-version status при UNKNOWN/NONE/не той редакции каталога. Оно не становится ID-A/ID-B resolver и не даёт разрешение на Suggest/Upload. Нет новых сетевых запросов, POST, таймеров, audio commands, decoder/queue изменений. UI main window и notification используют тот же fail-closed proof.

## Проверка готовой 100.70 на HONOR 50

Обычная подписанная APK уже собрана: `CELIKOM-10070-24025698.apk`. Устанавливать строго поверх 100.69 / 24025697 через UPDATE_EXISTING; не удалять приложение и не очищать данные. Не собирать APK повторно без отдельного поручения владельца.

Проверить: (1) при точном подтверждённом selected playback и каталожном UNKNOWN/NONE/не той редакции статус существующей версии становится approved в основном окне и уведомлении; (2) без exact proof либо при другой песне, revision, owner epoch, session/account или конфликтующем Publisher ID UI не повышает статус; (3) после серверного APPROVED статус остаётся pending до подтверждённого signed-read и реального PLAYING выбранной подмены; (4) Suggest/Upload сохраняют точную привязку к Source/Track/Album и не получают новых GET/POST или дублей; (5) Stop/Start и навигация не сбрасывают корректное подтверждение и не создают ложный approved. Не объявлять runtime PASS без физического теста на телефоне. Stable/OTA/Floki/Store не затрагивались.

---

## A1-609 — отказ до HTTP POST несмотря на подтверждённый exact GET

TXT `CELIKOM-A1-Diagnostics-1798662063259.txt` (5354 строки, владелец, V24025696), «Новый мерин — MORGENSHTERN» ID-B 57175802, digest 29ee1f72ed34c69a rev11/13. L725/748/1229/1242/1261: пять TRACK_CHANGED до POST за 1–8 мс, затем IDB_SOURCE_GAP; три другие заявки приняты. L1157–58 exact current Period/Track/creator/issuer, L1183–84 NO_EXACT_CURRENT_OWNER, L1186–87 ещё тот же creator/Source/Track и OWNER_TUPLE_MISMATCH. Последний setter перестаёт описывать выделенный источник. A1-608 успешно освобождает кнопку с прежним красным сообщением, но это не исправляет потерю live owner proof. Жалоба на одиночную тёмную кнопку без отдельной точной привязки не доказана как новый независимый дефект.

Сохраняем один weak anchor exact player/engine/SLOT_B holder/Period/UID+ints/Source/Track/wrapper/Album/setterEpoch при уже успешном текущем ID-B read; anchor привязан к song object/revision/owner epoch/account/ID. Он НЕ разрешает GET и не является новым resolver. При финальном POST/Upload первичная проверка обязательна; только когда она не вернула ID, проверяем тот же физически выбранный player/engine/holder/PeriodID/Source, затем точный creator из прежнего Source, и повторно тот же current song/account. Новая реальная песня, конфликт non-null ID, другой аккаунт/epoch, новый holder/period/source или потеря лив-связи отклоняются. Нет новых запросов, ожиданий 45s, авто-POST, изменений браузерного UI или прав Upload/Suggest. Trace `A1_609_CONTRIBUTION_SOURCE_FENCE` ACCEPTED/REJECTED. Тест `A1_609_CONTRIBUTION_SAME_LIVE_SELECTION_FENCE_PASS` воспроизводит новый setter при прежнем выбранном слоте и отказ при новой фактической selection.

## A1-610 — UI оставался pending после слышимой подмены в 100.68

Новый diagnostic V24025696: digest ddd04db01141e829, rev47/49; L1501–02 готовый signed grant и DTO_PATCH APPLIED corr 3F381EF1B4E1451A; L1522–24 marker init/codec unbound (не доказательство точного трека), L1530–31 сервер APPROVED / UI PENDING; L1552 SIGNED_READ_NOT_JOINED при PLAYING, L1639–40/1815/2046–47/2082–83 UI снова PENDING. L2034 signed read not joined, L2066 selected source not exact; всего 38 recheck, ни одного A1_603_UI_PLAYBACK_GATE CONFIRMED. Пользователь подтвердил слышимую подмену, но не её точное содержание в логе. Причина — существующая привязка byte-return/URI/последнего setter была слишком узкой, не конкретный доказанный cache path (логи ограничены).

UI-only наблюдатель теперь учитывает точную запись успешного DTO patch + HTTPS resource ID (не ID трека и не просто домен), в том же epoch; токен/range может обновляться, спорный publisher отклоняется. Учитывает точный scoped cache key от существующего подписанного CacheKeyFactory только для file cache, не меняет key и cache. Исправлен поиск UI-only DataSource, который прежде проверял только legacy ledger. Точное вложенное успешное open с единственным подписанным child и идентичным open serial позволяет связать буферизованный read; требуется реальный positive read у child и у конкретного parent, а не только открытие/approval/marker, никакие байты не читаются. Failed/other/sibling/new open, разные ID и epoch отклоняются. Legacy A1-476/A1-598 audio gates неизменны. UI-specific anchor для того же живого выбранного holder/Period/creator/session/owner/account/revision использует строгую независимую проверку при отсутствии latest-setter owner tuple. UI остаётся прежним pending до точного positive selected read и PLAYING; A1-606 ожидание по проверенному ID не удаляется до подтверждения. Первично APPROVED старой песни остаётся обычным статусом. Trace `A1_607_UI_PLAYBACK_RECHECK` / `A1_603_UI_PLAYBACK_GATE` сохраняются; причины UI_READ_NO_SOURCE_RECORD / NO_CURRENT_OPEN / CONFLICT / OTHER_PUBLISHER / CHILD_NOT_CURRENT_POSITIVE / EXACT_OPEN_NOT_POSITIVE / NO_EXACT_OPEN_RESOURCE позволяют различать конкретный сбой без URL/ID. Регрессия `A1_610_EXACT_SCOPED_CACHE_AND_OWNED_BUFFERED_OPEN_PASS` проверяет direct UI-only, renewal, exact file cache key, buffering, положительный parent/child, reject stale/other/sibling/epoch. Физический прогон ещё НЕ сделан.

## Архивная проверка 100.69 на HONOR 50

Обычная подписанная APK уже собрана: `CELIKOM-10069-24025697.apk`. Устанавливать строго поверх 100.68 / 24025696 через UPDATE_EXISTING; не удалять приложение и не очищать данные. Не собирать APK повторно без отдельного поручения владельца.

Проверить: (1) Suggest для «Новый мерин — MORGENSHTERN» ID-B 57175802 и нескольких других песен — запрос должен быть привязан к тому же выбранному Source/Track/Album, без блокировки валидного действия устаревшим owner proof. (2) Upload с той же точной привязкой. (3) После серверного APPROVED UI остаётся pending, пока именно выбранная подмена не дала подтверждённое signed-read доказательство и реально не играет. (4) Навигация и Stop/Start; ранее загруженные/одобренные песни не должны возвращаться в pending. Проверить отсутствие дублей POST и ложного approved/зелёного статуса. Не объявлять runtime PASS без физического теста на телефоне. Stable/OTA/Floki/Store не затрагивались.

---

# Архивный релиз A1-607 / A1-608 — приватная 100.68 (30.12.2026)

Владелец проверил 100.67 / 24025695 на HONOR 50. Ранний APPROVED из A1-606 ушёл, но на «Груз — Цинк Уродов» UI оставался pending после слышимой подмены; выход/возвращение исправили показ. Отдельно в Suggest кнопка отправки могла остаться заблокированной после отмены до POST, до повторного выбора песни. Две задачи разделены, без изменения механизма воспроизведения.

## Результат релиза 100.68

- PR [#186](https://github.com/manufact-test/nomusic/pull/186) объединён в `main`; merge commit `bc37398493e04b4c04443f646bbe49cf0262cdfd`, PR head `0e2ae50ff5e012e653b3f3d76f3ccc4795de923c`.
- Исходный commit приватной сборки: `3f70b0847f802e30c87bbf673bbbcbb0bde88bd8`.
- CELIKOM **100.68 / versionCode 24025696**, package `pro.celikom.yandex.nativeclonelab`, install mode только `UPDATE_EXISTING` поверх **100.67 / 24025695**.
- Обычный APK: `CELIKOM-10068-24025696.apk`, **72 675 366 байт**, SHA-256 `72835210d0b1f295e0d8bfa042ce1bd613fba56e46660bf67032270ae836cb0d`.
- Android manifest `versionName`: `2025.10.4 #120.1gpr`; CELIKOM release/versionCode — 100.68 / 24025696.
- Owner workflow [#52827701027](https://github.com/manufact-test/nomusic/actions/runs/52827701027): `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`; first-install gate SKIPPED. A1-562 [#52827701029](https://github.com/manufact-test/nomusic/actions/runs/52827701029), A1-563 [#52827701049](https://github.com/manufact-test/nomusic/actions/runs/52827701049) и owner prebuild [#52824550799](https://github.com/manufact-test/nomusic/actions/runs/52824550799) — SUCCESS.
- Постоянный owner signer сохранён: SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. `apksigner verify` и signer gate прошли в owner workflow.
- CMS transport: artifact ID `18273705544`, ZIP SHA-256 `33368bb2d9a405391ede010c884f58a9cbeddd708814c2910bcadc655333462e`; CMS SHA-256 `0b8ae0114498ca4a30251e0dd6c9139ac89c7dc02552807833b33b485b20f91f`. Artifact содержал только зашифрованный CMS и метаданные; plaintext APK не загружался в GitHub.
- Временный transport certificate SHA-256 `37:D0:E6:6B:12:A4:F2:AC:4E:DC:76:41:88:3D:85:79:A5:85:97:4B:DA:32:20:2C:B4:0D:E0:FD:83:CD:0F:7F`. Стандартный сертификат восстановлен: `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`; временный закрытый ключ удалён. Постоянная APK-подпись не менялась.
- **Runtime не подтверждён:** `native_runtime_tested=false`, Redroid guest APEX/init infrastructure failure. Владелец должен проверить 100.68 на HONOR 50; не называть APK runtime-tested.
- Никаких Stable/OTA/Floki/Store или публичных релизов. Следующий шаг — ручная проверка владельцем; новую APK не собирать без отдельного поручения.

---

## A1-607 — UI-only подтверждение реального чтения
Диагностика `CELIKOM-A1-Diagnostics-1798657251137.txt` (5642 строки): rev30 / publisher digest d3264a10bcf6de8f, FileInfo 53151354 (451), DTO_PATCH applied (458), коррелированные CIPHER/CODEC_START/AUDIOTRACK_PLAY (474–478); Window APPROVED, UI PENDING (505–507), повтор rev30/32/36. A1-603 UI playback gate CONFIRMED отсутствует в экспорте. A1-591 active-source status ID-B успешно подтверждал текущий Source (485,975,1842), даже когда собственный setter ID/selected MediaItem witness могли отсутствовать. Экспорт заканчивается до последующего возврата в окно; точную причину восстановления после экспорта не считать доказанной.

Раньше UI gate требовал собственный setter ID и прямой signed URL read на том же объекте, который прикреплён к выбранному Source; вложенный DataSource с exact signed URI мог вернуть байты через внешний publisher DataSource с UNKNOWN URI. Аудио/декодер этого не обязаны сообщать в виде прямого read доказательства. A1-607 сохраняет UI-only доказательство возвращённых положительных байтов через тот же синхронный вызов read, только при единственном положительном дочернем read с ТОЧНО тем же buffer reference/offset/returned count, в том же mode epoch и на том же открытии внешнего DataSource. Никакого чтения/изменения содержимого, поиска последнего URL, таймеров, дополнительных I/O, audio commands, изменения legacy A1-476/598 mode evidence. Непривязанный prefetch, sibling, неизвестная/спорная цепочка, re-open, смена epoch, zero/error и конфликт ID не подтверждают. Доказательство отдельно от bounded диагностических логов. При проверке UI сохраняются точный selected SLOT_B/Period/Source/Track/Album/DataSource, независимый верифицированный current ID (A1-591 при отсутствующем setter ID, без ослабления ID-A/ID-B), прежние обе проверки PLAYING и текущий MediaSession/owner/account/revision. Existing AudioTrack.play добавляет только coalesced UI wake, без использования временной корреляции decoder/AudioTrack как доказательства ID. New trace `A1_607_UI_PLAYBACK_RECHECK` фиксирует, какое условие не готово, без личных данных. A1-606 ожидание не сбрасывается при переходах и Stop/Start. При фактическом подтверждении оба existing UI обновляются прежним способом.

## A1-608 — Suggest: восстановление кнопки после definite pre-POST gap
В том же TXT «Побрей», rev33 (digest 190312e42f020c45): NO_EXACT_IDB_PROOF, verified GET retained (1372–1373), GET_VERIFIED/NONE_NONE и CURRENT_MATCH (1381–1382), SUGGEST_POST STARTED 1385 и COMPLETED TRACK_CHANGED 1387 через 5 мс — код `requestTrack` остановил HTTP до отправки по единственной последней live-проверке. UI затем сбросил window status и fresh lease, повторная попытка требовала нового GET, при временном отсутствии Source старый verified GET удерживался и кнопка могла оставаться disabled. Rev35 тот же song (1750–1757) POST accepted TRACK_REQUEST_SUBMITTED за 96 мс, receipt сохранён. Другой случай отдельно не подтверждён в ограниченном экспорте.

Историю сверили: A1-592 (100.56→100.57) убрала destructive pre-POST clear и 45-секундное отдельное ID-B ожидание, 100.57 имела две принятые заявки на устройстве. A1-600 (100.62) убрала дублирующие live Source проверки, сохранила fresh exact GET на том же song и единственный live fence непосредственно перед POST. A1-601 запретила повторный авто-read из payload. Не возвращать эти провальные механизмы! A1-608 только при definite local TRACK_CHANGED до POST и том же точном Snapshot, ID, account scope, свежем verified NONE/NONE проверяет существующую память GET (не делает дополнительной сетевой/Source проверки), не сбрасывает статус/lease и освобождает кнопку с прежним сообщением «Не удалось проверить песню. Попробуйте ещё раз.». Повторное нажатие остаётся явным, защищено неизменным нативным final exact check. Никакого автоматического POST или повтора неоднозначной сетевой ошибки; если proof всё ещё отсутствует, POST не отправится и можно нажать ещё раз без навигации. Другой трек/account/несвежий lease/не NONE — прежний fail-closed. Никаких изменений backend, POST/Upload gates и API.

PR #186 объединён; приватная CELIKOM 100.68 / 24025696 собрана и передана владельцу в виде обычного подписанного APK. Установка только поверх 100.67 через UPDATE_EXISTING. Runtime на HONOR 50 ещё не подтверждён: проверить audio PENDING→approval с навигацией, фактическое слышимое включение и оба UI CTA; отдельно Suggest при временном Source gap, явный повтор без навигации, без ложной зелёной карточки и без дубля POST. Автотесты не заменяют физический звук. Stable/OTA/Floki/Store не затрагивались.

---

# Архивный снимок APK-релизного процесса после A1-606 (30.12.2026; до A1-607/608)

> Исторический снимок состояния до релиза 100.68. Текущий статус и последняя версия находятся в начале этого файла; не использовать 100.67 как текущую версию.

## Текущий статус

- **Основная роль следующего чата:** сопровождать проект CELIKOM Android и прежде всего выпускать владельцу приватные подписанные APK по штатной процедуре. Не начинать новые изменения кода по собственной инициативе. Если владелец присылает диагностику — сначала изучить и объяснить факты; исправлять только после конкретного поручения.
- **Последняя задача:** A1-606, PR [#185](https://github.com/manufact-test/nomusic/pull/185), исходный commit `d4a6a49be3776ea7be48efd2462f07cb69c9ea26`; merge в `main` — `50c70872644b3c9bdbd07c1afb8f921ec7779b9e`.
- **Собранная APK:** CELIKOM **100.67 / versionCode 24025695**, package `pro.celikom.yandex.nativeclonelab`, install mode только `UPDATE_EXISTING` поверх **100.66 / 24025694**, постоянная owner-подпись.
- **Файл уже передан владельцу:** `CELIKOM-10067-24025695.apk`, 72 671 270 байт, SHA-256 `1031f54d67bf7663cc7820a86f7d555e99792d18680df53b3e22f679d058e10f`. Это обычный APK, не ZIP. Signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Финальная сборка:** owner workflow [#52814935225](https://github.com/manufact-test/nomusic/actions/runs/52814935225), оба job SUCCESS. A1-562 [#52813928594](https://github.com/manufact-test/nomusic/actions/runs/52813928594), A1-563 [#52813928504](https://github.com/manufact-test/nomusic/actions/runs/52813928504), owner prebuild [#52813257659](https://github.com/manufact-test/nomusic/actions/runs/52813257659) — SUCCESS. Все три CI PR #185 прошли.
- **Runtime не подтверждён:** Redroid guest APEX/init infrastructure failure; `native_runtime_tested=false`. Владелец ещё должен проверить APK на HONOR 50. Не называть сборку runtime-tested и не собирать новую APK без отдельного поручения.
- После доставки стандартный transport certificate восстановлен; временный закрытый ключ удалён. Проверочный docs-only run [#52816841995](https://github.com/manufact-test/nomusic/actions/runs/52816841995): validate SUCCESS, build-and-deliver SKIPPED — повторной APK-сборки не было.
- Source commit, из которого собрана APK: `b9148f8c8066a037b3db5411ad7eb73cbe708b36`. Перед любыми новыми действиями получать актуальный HEAD `main` из GitHub; не полагаться на SHA из старой передачи.
- **Сейчас нет открытого поручения на новую APK или новую правку.** Не запускать повторную сборку 100.67. Следующий шаг — дождаться результата проверки владельцем; если он пришлёт диагностику или новую задачу, сначала определить её границы.

## Обязательный порядок следующего APK-релиза

1. Перед действиями перечитать этот файл, [APK-RELEASE-PLAYBOOK.md](APK-RELEASE-PLAYBOOK.md) и верхнюю запись в [CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md). Проверить актуальный `main`, PR, source commit, статус версии и целевую установленную версию.
2. Не угадывать следующий `versionCode`/`versionName`. Проверить ledger, builder allowlist, prebuild gate, workflow и все связанные тесты. 24025695 уже занята; 100.67 уже выпущена приватно.
3. До сборки проверить полный PR CI, A1-562/A1-563 и точный owner prebuild/diff gate. При падении — остановиться, открыть конкретный failing step/log, найти корневую причину и исправить только её. Не делать массовые правки тестов и не перезапускать workflow вслепую.
4. APK запускается только один раз после прохождения проверок и явного поручения владельца. Использовать только owner workflow `.github/workflows/android-a1-497-owner-private.yml`, режим `UPDATE_EXISTING`, постоянный signer и маркер `[build-only-a1-497]` **либо** `workflow_dispatch` — один способ запуска, не оба. Никогда не использовать `[first-install-a1-497]` для обычного обновления.
5. Дождаться SUCCESS обоих job: `validate-private-target-generators` и `build-and-deliver`. Сверить, что run собран с ожидаемого commit SHA. Не считать validate-only run сборкой: если build job SKIPPED, APK не создавалась.
6. GitHub Actions artifact — зашифрованный CMS-транспорт, не установочный ZIP и не готовый APK. Расшифровать только соответствующим временным recipient key, затем проверить manifest/provenance, размер, SHA-256, package, versionName/versionCode, `UPDATE_EXISTING`, `apksigner verify` и совпадение signer с постоянной owner-подписью. Владельцу отдавать только обычный файл `.apk`.
7. После доставки убрать временный private transport key, восстановить стандартный transport certificate workflow и сверить его fingerprint с исходным. Не трогать постоянный owner keystore. Обновить ledger и NEXT-CHAT фактическими run ID, source SHA, именем APK, размером, SHA, signer и честным статусом runtime.
8. Не публиковать APK в Stable, OTA, Floki, Store или публичный каталог. Не менять UI, audio, ID-A/ID-B, API, POST/Upload и другие части проекта вне явно порученной задачи.

**Особенно важно:** не повторять прошлую суету с серией исправительных коммитов. Перед созданием Git tree всегда получить текущий SHA ветки `main` и tree SHA именно этого commit; создавать tree поверх него, commit с этим SHA родителем и обновлять ref с `expected_sha`. После записи проверить diff и список файлов — нельзя случайно заменить дерево репозитория деревом из одного изменённого файла. Версионные guard-тесты сначала искать по всем связанным файлам; устаревшие числа менять только после подтверждения новой версии, точечно и согласованно.

---

# CELIKOM Android — A1-606: ожидание после повторного выбора (30.12.2026)

- Владелец проверил 100.66 (24025694): регрессия старых APPROVED версий исчезла, но основной сценарий A1-603 не пройден. «Дворовый — Цинк Уродов» одобрен в админке, после переходов на другие песни и возврата окно показывает «Версия песни CELIKOM доступна для подмены» и блокирует обе кнопки, хотя по слуху подмены ещё нет. Владелец дополнительно проверил Stop/Start: звук не появился даже после перезапуска режима; появился после пролистывания четырёх песен и возвращения. Это не повод добавлять команды перезапуска плеера.
- Диагностика `CELIKOM-A1-Diagnostics-1798653051542.txt` (5492 строки): точный publisher digest `bd244b76846c07f2` в ревизиях 17, 21, 23 и 27. WINDOW_STATUS_PAYLOAD PENDING на строках 434, 544, 1000, 1085. После смены песни WINDOW_STATUS_PAYLOAD APPROVED в ревизии 27 (1851, 1907), A1_604_UI_APPROVAL_PRESENTATION APPROVED (1852, 1908), без A1_603_UI_PLAYBACK_GATE в экспортированном окне. ID-B contribution GET NONE (не доказательство отсутствия аудио; отдельный API). Это не My Wave UNKNOWN из предыдущего теста. A1-604 ошибочно забывала ранее наблюдавшийся audio PENDING при каждой смене Snapshot/revision.
- A1-606 сохраняет только незавершённое ожидание для точного Publisher ID в том же защищённом session scope, независимо от навигации, временного отсутствия выбранной песни и Stop/Start. Иное значение owner epoch не считается playback proof. Первое APPROVED для неизвестного/давно загруженного трека остаётся обычным approved UI. Другой ID не наследует ожидание; смена account scope или отсутствие авторизованной сессии очищает историю. Сама проверка фактического выбранного DataSource и PLAYING остаётся строго привязана к текущему Snapshot/revision/owner/account/session/ID. Подтверждение снимает ожидание даже с закрытыми UI. Только presentation, без изменения HTML/CSS/JS, текстов, CTA/POST/Upload permissions, ID-A/ID-B, A1-598, аудио или API. История ограничена 512 незавершёнными ID в текущем процессе; не утверждать восстановление после смерти процесса или смены аккаунта.
- Новый JVM+WebPanel regression проигрывает последовательность rev17 → другая песня → rev21 → пустая сессия → rev23 → другая старая APPROVED → rev27 APPROVED без playback proof: ожидающий UI сохраняется, оба CTA переключаются только при доказанном выбранном чтении. Также проверены два независимых ожидающих ID, Stop/Start с новым owner epoch без переноса playback proof, смена account scope, отсутствие ID и завершённое ожидание.
- **Релиз A1-606:** PR [#185](https://github.com/manufact-test/nomusic/pull/185) объединён в `main`; source commit сборки `b9148f8c8066a037b3db5411ad7eb73cbe708b36`. A1-562 [#52813928594](https://github.com/manufact-test/nomusic/actions/runs/52813928594), A1-563 [#52813928504](https://github.com/manufact-test/nomusic/actions/runs/52813928504), owner prebuild [#52813257659](https://github.com/manufact-test/nomusic/actions/runs/52813257659) — SUCCESS. Финальный owner workflow [#52814935225](https://github.com/manufact-test/nomusic/actions/runs/52814935225) — оба job SUCCESS.
- **APK передана:** `CELIKOM-10067-24025695.apk`, 72 671 270 байт, SHA-256 `1031f54d67bf7663cc7820a86f7d555e99792d18680df53b3e22f679d058e10f`. CELIKOM 100.67 / 24025695, package `pro.celikom.yandex.nativeclonelab`, только `UPDATE_EXISTING` поверх 100.66 / 24025694, прежняя постоянная подпись. First install не разрешён.
- GitHub artifact [#18267808566](https://github.com/manufact-test/nomusic/actions/runs/52814935225) содержал только зашифрованный CMS; обычный APK расшифрован локально, размер/SHA/подпись сверены. Стандартный transport certificate восстановлен, временный закрытый ключ удалён.
- **Runtime на HONOR 50 ещё не проверен.** Следующий шаг — установить APK поверх 100.66 без удаления данных и проверить A1-606: песня, у которой до approval действительно был audio PENDING, должна продолжать ждать после переходов на другие песни, возврата и Stop/Start; UI снимает ожидание только после фактического CELIKOM-чтения выбранного источника при PLAYING. Старые давно одобренные песни не должны получать ложную блокировку.
- Не повторять A1-602 rollback, не менять UI/API/audio/ID-A/ID-B и не трогать Stable/OTA/Floki/Store. Новую APK не собирать без отдельного поручения.

---

# CELIKOM Android — A1-604: регрессия 100.65 на HONOR 50 (30.12.2026)

- Владелец установил 100.65 / 24025693. Уже давно загруженная версия «Как в 2010 — Татем, Ямыч Восточный Округ» ошибочно показала зелёную карточку «Предложение уже на проверке», доступные верхние CTA и нижний статус «Версия песни CELIKOM на проверке».
- Диагностика: `CELIKOM-A1-Diagnostics-1798644908328.txt`, 5145 строк. Строки 1334–1342: первая проверка ревизии 9 вернула APPROVED (каталог) и PENDING (статус предложения); 1397–1401: сборка V24025693, WINDOW_STATUS_PAYLOAD APPROVED, CTA_S0_U0; 1881–1883 и 1915–1917 повторяют состояние после возвращения. Речь не о повторном откате A1-602: A1-603 слишком широко применяла UI-only pending при отсутствии подтверждения чтения. Отсутствие лога A1-603 о PLAYING не доказывает, что звук не работал.
- A1-604 ограничивает ожидание фактически наблюдавшимся audio PENDING для точно той же текущей песни, ревизии, owner epoch, ID и аккаунта. Первое подтверждение APPROVED, в том числе при старом PENDING предложении, сохраняет обычный approved UI сразу: две видимые неактивные кнопки, закрытые формы, исходная нижняя надпись. Настоящий pending → approved той же песни сохраняет ожидающие карточки до прежнего точного playback witness. Никаких новых GET, таймеров, действий аудио или UI-строк. ID-A/ID-B, POST/Upload и A1-598 не тронуты.
- A1-604 внесена через PR [#184](https://github.com/manufact-test/nomusic/pull/184) и объединена в `main`. Собрана и передана владельцу обычная подписанная APK **CELIKOM 100.66 / 24025694** для `UPDATE_EXISTING` поверх 100.65, без удаления приложения и данных. Файл `CELIKOM-10066-24025694.apk`, 72 671 270 байт, SHA-256 `4728f9a8d563480893487e7517f97a82cc308125e2faddb2aaf0b0af59c59ed5`. Owner workflow [#52791740508](https://github.com/manufact-test/nomusic/actions/runs/52791740508) SUCCESS; A1-562 [#52790441145](https://github.com/manufact-test/nomusic/actions/runs/52790441145) и A1-563 [#52790441198](https://github.com/manufact-test/nomusic/actions/runs/52790441198) PASS. Прежняя постоянная подпись сохранена. Физическая проверка на HONOR 50 ещё ожидается; до обратной связи владельца код и APK не менять.

Проверка владельцем после сборки: открыть давно загруженную песню в меню и шторке, проверить блокировку обеих кнопок и нижнюю надпись; затем реально одобрить другую текущую песню, которая ДО approval показывала audio pending, и проверить звук и UI в момент перехода. Если возникнет ошибка, новый TXT; `A1_604_UI_APPROVAL_PRESENTATION` отделяет показанный pending от реального APPROVED, `A1_603_UI_PLAYBACK_GATE` остаётся свидетельством точного чтения и PLAYING (не доказательство слышимого PCM).

Ниже — исторический handoff A1-603. Не повторять откат, не переделывать другие части проекта, не выпускать Stable/OTA/Floki/Store.

---

# Историческая передача после A1-604 (30.12.2026; superseded by актуальный A1-606 раздел выше)

## Исторический статус на момент завершения A1-604

Этот блок сохранён для истории версии 100.66. Текущий релиз и дальнейшие действия описаны в верхнем разделе A1-606.

- A1-602 откатана; A1-603 объединена через PR [#183](https://github.com/manufact-test/nomusic/pull/183); исправление A1-604 объединено через PR [#184](https://github.com/manufact-test/nomusic/pull/184).
- Собрана и передана владельцу обычная подписанная APK **CELIKOM 100.66 / 24025694**. Только `UPDATE_EXISTING` поверх 100.65 / 24025693, прежняя постоянная подпись, без удаления приложения и очистки данных.
- Owner workflow [#52791740508](https://github.com/manufact-test/nomusic/actions/runs/52791740508): оба job SUCCESS. A1-562 [#52790441145](https://github.com/manufact-test/nomusic/actions/runs/52790441145) и A1-563 [#52790441198](https://github.com/manufact-test/nomusic/actions/runs/52790441198): PASS.
- APK: `CELIKOM-10066-24025694.apk`, 72 671 270 байт, SHA-256 `4728f9a8d563480893487e7517f97a82cc308125e2faddb2aaf0b0af59c59ed5`.
- Runtime на эмуляторе не подтверждён: Redroid guest APEX infrastructure failure. Физическая проверка владельцем на HONOR 50 ещё ожидается. Stable/OTA/Floki/Store не публиковались.
- После сборки временный транспортный сертификат удалён из текущего workflow, стандартный сертификат восстановлен commit `aa24b2f53f62f09e1351735b26509323d9541db5`. Постоянная подпись APK не менялась.

## Что прочитать перед ответом владельцу

1. Корневой `README.md`.
2. Этот файл — актуальное состояние и первое сообщение.
3. [Полное ТЗ и передача A1-603](CELIKOM-A1-603-OWNER-CORRECTED-UI-PLAYBACK-HANDOFF-20261230.md).
4. [Процедура сборки и передачи APK](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md).
5. [Журнал версий и откатов](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md).
6. [PR #184](https://github.com/manufact-test/nomusic/pull/184) — фактическая реализация A1-604.

## Режим следующего чата

- Ждать от владельца диагностический TXT или описание результатов установки 100.66 на HONOR 50.
- Если пришёл TXT — изучить его, сопоставить с A1-603/A1-604 и сообщить только доказанные факты: что прошло, что не прошло, где именно проблема.
- Не начинать новые исправления, не менять UI или аудиоядро и не собирать следующую APK без отдельного поручения владельца.
- Не повторять rollback A1-602 и не переделывать другие части CELIKOM.
- Не публиковать Stable/OTA/Floki/Store.

## Первое сообщение следующему чату — скопировать целиком

Продолжаем CELIKOM Android. Сначала самостоятельно ознакомься с проектом и документами, перечисленными в `docs/android/NEXT-CHAT.md`.

Что уже сделано:
- Ошибочная реализация A1-602 откатана.
- A1-603 внесена через PR #183 и объединена в `main`.
- Исправление A1-604 внесено через PR #184 и объединено в `main`.
- Собрана и передана обычная подписанная APK CELIKOM **100.66 / 24025694** для обновления поверх 100.65. Удалять приложение или очищать данные не нужно; используется прежняя постоянная подпись.
- Owner workflow #52791740508, A1-562 #52790441145 и A1-563 #52790441198 прошли успешно.
- APK SHA-256: `4728f9a8d563480893487e7517f97a82cc308125e2faddb2aaf0b0af59c59ed5`.
- Физическая проверка обеих задач на HONOR 50 ещё не подтверждена.

Сейчас ничего не меняй и не собирай. Я сообщу результаты проверки или пришлю диагностический TXT. Изучи полученную информацию, проверь её по проекту и дай короткий отчёт: что доказано, что работает неправильно и чего не хватает для вывода. Затем жди следующего поручения. Не придумывай новые задачи и не трогай другие части CELIKOM.

---

## A1-600 — 29.12.2026: 100.62 HONOR 50 runtime follow-up — intermittent disabled inner Suggest button (investigation only)

**Текущий статус:** A1-600 PR #179 merged as `ffb61e133c80bb6a99a98e4921fe5713cdcbc7a4`; all four source-only/prebuild workflows PASS. Private build 100.62 / versionCode `24025690` был подготовлен. Владелец уже проверяет CELIKOM 100.62 на HONOR 50; его текущий диагностический TXT содержит `WINDOW_BUILD_VERSION=V24025690`. Для A1-601 следующий отдельный кандидат — приватная 100.63; A1-600 сборку 100.62 не повторять.

**Новое наблюдение владельца:** в целом интерфейс стал стабильным, ничего не исчезает/появляется. Но примерно два раза после ухода с песни и возврата к той же песне внутренняя кнопка **«Отправить предложение»** в форме «Предложить песню» была визуально тусклой/disabled. При следующих заходах кнопка снова была активна. На скриншоте `Screenshot_20261229_163048.webp` показано активное состояние; в нём отображается «О тебе — ТРАВМА, Ранетки». Пользователь уже однозначно подтвердил, что в неудачном случае кнопка была именно тусклой/неактивной — не переспрашивать.

**Не путать:** расследуется внутренняя кнопка `[data-suggest-submit]`, а не верхняя кнопка открытия формы. Нижняя подпись «Версия песни CELIKOM ещё не загружена» и `WINDOW_STATUS_PAYLOAD=NONE` относятся к наличию аудиоверсии, а не являются прямым объяснением состояния заявки/кнопки. Нижний статус не менять.

**Диагностика:** `CELIKOM-A1-Diagnostics-1798551108615.txt`, 1,488,013 bytes, 5,466 lines, SHA-256 `5beaa30ebd03dfdf95afd20b95a2e01ef8199f592904b09e8d1c9dd8634f39d2`. В ней 18 `SUGGEST_PRESENCE_FORM`, 61 `IDB_PRESENCE_GET`, 11 `WINDOW_STATUS_PAYLOAD`, 10 `WINDOW_STATUS_APPLY`, 42 `WEB_UI_DISPATCH`. Буквальных stages `SUGGEST_IDB_REUSE` и `SUGGEST_POST` нет. Сырой TXT не коммитить в публичный GitHub; он приложен в исходном разговоре.

**Предыдущая причина A1-600** была другой, доказанной: временный Source/MediaSession join gap сбрасывал ранее подтверждённый exact-ID-B GET `NONE/NONE` для той же песни. A1-600 сохранил свежий результат в рамках неизменной song/revision/owner/account identity и оставил один финальный exact live ID-B gate перед POST. Не считать, что редкий новый disabled-эпизод автоматически имеет ту же причину.

**Следующий чат — только read-only разбор:** открыть `CELIKOM-A1-600-10062-HONOR50-RUNTIME-FOLLOWUP-20261229.md`, `CELIKOM-A1-600-START-NEXT-CHAT-20261229.md`, implementation record и приложенный TXT. Проследить, как `NativeCelikomWebPanel` выставляет disabled у `[data-suggest-submit]`, сопоставить реальные native payload/verified-state и trace sequence. Доложить, что доказано и чего не хватает. После отчёта остановиться и ждать владельца.

**Запрещено до отдельного GO:** любые code/UI/instrumentation changes; APK/build 100.63; правки нижнего статуса; ID-A/ID-B и их resolver/identity; `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence`, `ExitCallsiteWitness`; аудиоядро (FileInfo/Cipher/Exo/DataSource/renderer/MediaPeriod/cache/source selection/Start/Stop/playback); API/server/admin/site; Windows/Chrome extension; ослабление CI/GOLDEN/ID-B tests; Stable/OTA/Floki/Store/publication.

**Исторические сведения о сборке и CMS артефакте** сохранены в version ledger ниже. В текущем чате владелец сообщает, что уже тестирует 100.62 на устройстве; не трактовать старую запись о CMS decryption как основание повторно собирать APK или останавливать анализ UI.

**Read next:**
- `CELIKOM-A1-600-10062-HONOR50-RUNTIME-FOLLOWUP-20261229.md`
- `CELIKOM-A1-600-START-NEXT-CHAT-20261229.md`
- `CELIKOM-A1-600-10062-SUGGEST-VERIFIED-GET-SOURCE-GAP-FIX-20261229.md`
- `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`


---

## A1-599 — 29.12.2026: PRIVATE 100.61 / 24025689 BUILD COMPLETE — HONOR 50 RUNTIME PENDING

**Состояние:** исправление повторного открытия «Предложить песню» из Android-шторки включено в `main` через PR [#178](https://github.com/manufact-test/nomusic/pull/178), squash commit `55a8b447328199cf4e11e759a424b3dbe6c24709`. Delivery-only certificate rotation commit `eccb334555f9e450312f07ab456a7d3f7c811c1a`. Одна приватная подписанная APK CELIKOM **100.61 / 24025689** построена успешно: [Actions #52488119517](https://github.com/manufact-test/nomusic/actions/runs/52488119517) `SUCCESS`, artifact `18130557620` — **только зашифрованный CMS**, без публичной APK. Готовая APK `CELIKOM-A1-599-10061-24025689-UPDATE_EXISTING.apk` передана владельцу прямой ссылкой в чате, не опубликована в GitHub Releases/Stable/OTA/Floki/Store.

**Точная причина:** `lastVerifiedContributionDisplay` была памятью отдельного объекта `NativeCelikomWebPanel`. Notification reopen создавал новый WebView/WebPanel без прежнего подтверждённого `PENDING`, а временно отсутствующий source-join иногда блокировал свежий GET (`SOURCE_READY_SESSION_NOT_JOINED`), поэтому в новое окно уходил `UNKNOWN` вместо read-only pending-карточки. Решение — общий только для UI verified display cache, ограниченный точным song object/revision/ownerEpoch/account. Восстановленный статус `verifiedSerial=0`: **не является подтверждением для POST**. Поздние callback закрытой панели игнорируются. `requestStatus=PENDING/audioStatus=NONE` не смешиваются. `UNKNOWN` никогда не разрешает повторную отправку. Исправлен `у\\u00a0администраторов` и соседняя типографика без изменения оформления.

**Проверки:** красный regression на старом коде воспроизвёл дефект до правки; затем 20 циклов reopen плюс PENDING/REVIEWED/NONE/APPROVED, account/owner/revision/A→B→A/stale/offline и защита POST прошли. Android source-only [#52486142196](https://github.com/manufact-test/nomusic/actions/runs/52486142196) `SUCCESS`; общий CI [#52486142047](https://github.com/manufact-test/nomusic/actions/runs/52486142047) `SUCCESS`; Windows integration [#52486142105](https://github.com/manufact-test/nomusic/actions/runs/52486142105) `SUCCESS`. Owner APK workflow полностью `SUCCESS`, GOLDEN/ID-A/ID-B/DEX/signature/provenance gates пройдены, тесты не отключались. Физический HONOR 50 **НЕ проверен**, успешный runtime не заявлять.

**APK факты:** package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING` поверх 100.60 / 24025688, without uninstall/data wipe; `first_install_authorized=false`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; APK size **72 667 174 bytes**, SHA-256 `2ec9010082ff20703857ad3dbed78fd2122a4ee66c567fb54e8630c0c1134218`. Эти значения совпадают с `BUILD-PROVENANCE.json` и `PRIVATE-DELIVERY-MANIFEST.txt`; ZIP CRC и повторное CMS-decrypt/byte-compare APK локально прошли. Не путать `versionName` оригинального Yandex-пакета `2025.10.4 #120.1gpr` из manifest с внутренней версией CELIKOM 100.61.

**Дальше:** владелец установит APK поверх 100.60 и проверит «Мало мало — Цинк Уродов» ID-B `53151391`: минимум 20 последовательных notification reopen, чередование с логотипом, карточку `PENDING`, отсутствие новых POST и скачков. Затем отдельный первый реальный тест A1-598 нового `none/pending/rejected → approved` во время воспроизведения (пример старых контрольных `53151327` / `53151325`); аудио **ни PASS, ни FAIL**, A1-599 аудиоядро не менял. При проблеме — новый диагностический TXT, не лезть в ID-A/ID-B/audio без отдельного поручения. Rollback только через ещё больший подписанный versionCode; обычный downgrade без удаления данных не гарантирован.

---


# CELIKOM A1-599 — АКТУАЛЬНО НА 29.12.2026: HONOR 50 100.60 notification Suggest REOPEN сломан; NEXT → узкий UI FIX и ПРИВАТНАЯ APK 100.61

**ВАЖНО: НОВЫЙ TOP PRIORITY.** Пользователь подтвердил на физическом HONOR 50, что новая `100.60 / 24025688` поставилась, но исправление P1 не до конца работает. «Мало мало — Цинк Уродов» (exact selected original ID-B `53151391`) уже server `requestStatus=pending` / audio `none`. Через логотип/первый notification-open зелёная карточка «Предложение уже на проверке», **при повторном входе через Android-шторку** после закрытия панели — карточка исчезает и появляется **disabled** «Отправить предложение». Пользователь прислал два скриншота и `CELIKOM-A1-Diagnostics-1798530186685.txt`. Новое исходное обследование: серверный `PENDING` `GET`/identity `ACCEPTED`/store `APPLIED`, но при новой WebView `IDB_PRESENCE_WEBVIEW_PAYLOAD=UNKNOWN`, `GET=SKIPPED;SOURCE_READY_SESSION_NOT_JOINED`. `WINDOW_STATUS_PAYLOAD=NONE` = **аудиоверсия**, не заявка! Точная причина UI race подлежит доказательству; raw log не коммитить.

**ЧИТАТЬ И ИСПОЛНИТЬ В ЭТОМ ПОРЯДКЕ:** [Первое сообщение для следующего чата](CELIKOM-A1-599-START-NEXT-CHAT-20261229.md), [ПОЛНОЕ ТЗ A1-599](CELIKOM-A1-599-10061-NOTIFICATION-SUGGEST-REOPEN-TZ-20261229.md), [sanitized forensic с номерами строк TXT](CELIKOM-A1-599-10060-HONOR50-NOTIFICATION-SUGGEST-FORENSICS-20261229.md). Там однозначные границы: **ID-A / ID-B / аудиоядро / FileInfo / Cipher / renderer / Start/Stop НЕ ТРОГАТЬ**. Исправлять только notification/WebPanel read-only pending presentation, русскую типографику `у\u00a0администраторов`, добавить воспроизводящий тест второго/следующего notification-open, не делать extra POST. Нельзя считать `UNKNOWN` серверным `NONE` и нельзя делать «Отправить» enabled на pending.

**РАЗРЕШЕНИЕ ВЛАДЕЛЬЦА:** после безопасной правки/полного зелёного CI самостоятельно изготовить и скинуть **ОДНУ ПРИВАТНУЮ owner-signed UPDATE_EXISTING APK**, ориентир `100.61/24025689` поверх установленной `100.60/24025688`, без запроса дополнительного GO. Только прямой APK, signer/provenance/SHA, не ZIP, не Stable/OTA/Floki/Store/first-install. Публичный релиз и audio P0 по-прежнему НЕ подтверждены.

**ОТЛОЖЕННЫЙ АУДИО P0 A1-598:** пользователь НЕ успел проверить reprepare newly-approved same-song в 100.60, потому что обнаружил UI bug. `A1_598_APPROVED_SOURCE_REFRESH` в урезанном TXT нет; **не доказывает ни PASS, ни FAIL**. Код P0 НЕ МЕНЯТЬ в A1-599. После новой APK пользователь отдельно проверит живой transition и сообщит, работает ли.

---

# CELIKOM A1-598 / 29.12.2026 — ПРИВАТНАЯ APK 100.60 ГОТОВА, ЖДЁМ HONOR 50 ПРОВЕРКУ

**Последнее актуальное состояние:** владелец прямо разрешил сборку приватной APK после source-only P0/P1/P2 исправлений. PR [#177](https://github.com/manufact-test/nomusic/pull/177) **squash-merged в main** commit `4434ff592e588b0eb3c09453f5497c1ac099bdec` с ровно одним private-build trigger. **CELIKOM 100.60 / `24025688`** собрана/подписана и передана владельцу отдельной извлечённой APK (не ZIP). 

**Owner build:** [GitHub Actions #52468618339](https://github.com/manufact-test/nomusic/actions/runs/52468618339) — `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`. Приватный artifact ID `18123900296` (`celikom-a1-497-24025688-update-center-owner-test-private`); файл в артефакте `CELIKOM-A1-497-24025688-UPDATE-CENTER-OWNER-CANDIDATE.apk`, в беседе пользователю извлечён `CELIKOM-A1-598-10060-UPDATE_EXISTING.apk` **72 667 174 байта**, SHA-256 `957ba7a7066e5858598de09a21f6e164de8ce204c54c07308830874bf1fc91b2`, независимо пересчитанный и проверенный против `SHA256SUMS.txt` и `BUILD-PROVENANCE.json`. ZIP CRC PASS; ровно один APK. Пакет `pro.celikom.yandex.nativeclonelab`; старый owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, в provenance `owner_signer_verified=true`. `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `source_branch=main`.

**CI для собранного кода:** Android source-only [#52468308026](https://github.com/manufact-test/nomusic/actions/runs/52468308026) SUCCESS; общий CI [#52468307893](https://github.com/manufact-test/nomusic/actions/runs/52468307893) SUCCESS; Windows integration [#52468307943](https://github.com/manufact-test/nomusic/actions/runs/52468307943) SUCCESS. Реальный HONOR 50 **НЕ ПРОВЕРЕН**; `audio_tested=false`, `native_runtime_tested=false` — никакого акустического PASS заранее.

**A1-598 P0:** автопереподготовка только ТОЙ уже играющей песни, статус которой у того же current Source/ID-B/MediaSession/account/owner перешёл из `none/pending/rejected` в `approved`. Только после fresh signed grant, PLAYING и нет Stop/другого трека; одна existing same-song `NativePublisherTransport.prepareRestore`, затем проверка нового selected Source/реальных положительных CELIKOM URL bytes/позиции. Уже проигрываемая наша версия, первый cached APPROVED, смена песни/аккаунта/Stop не провоцируют действие. Старт/стоп, FileInfo/Cipher и чужие песни не модифицировались. Если native publisher не создаст новый источник, событие должно быть видно как fail, а не ложный успех. Детали PR #177 и `CELIKOM-A1-598-P0-ROUTE-AND-P1-DRAFT-20261229.md`.

**A1-598 P1/P2:** read-only Suggest из шторки обрабатывается при скрытой инициализации; кнопка подготавливается заранее при закрытой форме и не перескакивает из disabled при открытии, если тот же native GET ещё валиден. POST/Upload/golden ID-B не изменены.

**Следующий шаг:** физически поставить `100.60` **поверх 100.59 без удаления данных**. Для честной P0 проверки держать ещё не одобренную текущую песню на воспроизведении и опубликовать её версию; уже ранее одобренные песни без наблюдаемого нового перехода не запускают автоматический reprepare по design. Сравнить реальный звук и сохранённую позицию, Stop/Start, pause, A→B→A, VPN и шторку. При ошибке прислать свежий TXT с `A1_598_APPROVED_SOURCE_REFRESH`, `A1_476_FIRST_POSITIVE_READ` и Source/ID-B. После этого ремонтировать ТОЛЬКО доказанную причину. **Никакого Stable/OTA/Floki/Store/public релиза или дальнейшей APK без следующего решения владельца.** Rollback без удаления: новый higher-versionCode signed recovery, потому что downgrade `24025688→24025687` обычной установкой может быть заблокирован.

---

# CELIKOM A1-598 — P0/P1/P2 в Draft PR #177, source-only PASS, APK ЗАПРЕЩЕНА (29.12.2026)

**ТЕКУЩЕЕ РЕШЕНИЕ ВЛАДЕЛЬЦА:** реализовать **только** автоматическое переключение на опубликованную CELIKOM-версию **у одной уже выбранной песни в момент нового approval**; не трогать другие песни, Start/Stop, FileInfo/Cipher/renderer, server, queue, UI. После завершения исходников и тестов вернуться с отчётом и лишь затем отдельно решать вопрос об одной приватной APK. **НИЧЕГО НЕ СОБИРАТЬ/НЕ ПОДПИСЫВАТЬ/НЕ МЕРДЖИТЬ/НЕ ПУБЛИКОВАТЬ до отдельного явного GO.**

**P0 — SOURCE-ONLY РЕАЛИЗОВАН, HONOR 50 AUDIO PASS НЕТ.** [Draft PR #177](https://github.com/manufact-test/nomusic/pull/177), ветка `fix/android-a1-598-source-join-notification-20261229`. Подтверждён архитектурный разрыв: серверный APPROVED и даже signed FileInfo DTO PATCH относятся к новому ответу, а уже выбранный оригинальный Exo DataSource не заменяется автоматически. Новый чистый `NativeApprovedSongSourceRefreshGate.java` допускает один переход `none/pending/rejected → approved` только на том же selected Source object/generation, exact ID-B, MediaSession song/revision, ownerEpoch/account; первый cached APPROVED, другая песня/аккаунт не вызывает action. `ExitCallsiteWitness` подписывается на существующий background status, не меняя его, и при строгом exact owner/source/PLAYING/MediaSession fence асинхронно проверяет signed MP3 grant через `NativeOwnerControlPlane.whenCurrentTrackAudioReady`, затем **один раз** вызывает существующий Yandex same-song `NativePublisherTransport.prepareRestore` без skip/Next/process restart, сохраняет позицию. `NativeRendererStreamEvidence.verifyFreshPublisherSourceReload` и новый пассивный `ModeTransitionSourceReadWitness.hasSelectedCelikomPositiveRead` требуют свежий selected source, exact patched CELIKOM URL и реальные положительные байты; seek возвращает позицию, результат проверяется. Stop/pause/смена песни/logout/owner change отменяют. Если подтверждения нет — FAIL, а не фейковый PASS. Ранее опасный опыт `unmarkFckRawResponseProcessed` **откачен полностью**, старый FileInfo/Start/Stop код сохранён по A1-495 Golden.

**P1 — source-only исправлена шторка:** скрытый notification Suggest GET не допускался до показа WebPanel; разрешён только bounded read-only `suggest-presence`, переиспользуется current verified Source ID-B/account 60s GET; при stale старый GET. Нет авто POST, protected background/contribution не менялись.

**P2 — source-only исправлен визуальный скачок кнопки:** `primeSuggestionRead` заранее (пока форма закрыта) валидирует текущий native-серверный GET. При открытии сохранённый unexpired same-song/account/serial сразу показывает активную кнопку без disabled-flash, иначе старый fail-closed read. CSS и другие UI не менялись.

**ПРОВЕРКИ последнего runtime SHA `551c6f63373c26476eac5c6a0d2c3225c79a300a`:** Android source-only [52402389891](https://github.com/manufact-test/nomusic/actions/runs/52402389891) SUCCESS, общий [52402390062](https://github.com/manufact-test/nomusic/actions/runs/52402390062) SUCCESS, Windows integration CI [52402389894](https://github.com/manufact-test/nomusic/actions/runs/52402389894) SUCCESS. Новые deterministic JVM тесты `A1598SourceRefreshHarness.java` проверяют exact one-shot, A→B/account/owner, startup cache, first signed-URI open, positive DataSource bytes, неверную эпоху и Stop. Аудио baseline сравнено Goldens вне точного нового обработчика. Старые frozen ID-A/ID-B/status classes byte-pinned. Подробный source scope: `docs/android/CELIKOM-A1-598-P0-ROUTE-AND-P1-DRAFT-20261229.md` на PR.

**УСТРОЙСТВО:** установленная на HONOR 50 CELIKOM **100.59 / `24025687`**. Следующий потенциальный приватный вариант 100.60 / `24025688`, **не собирать** до отдельного разрешения. Нет новой APK, подписи, merge, server/OTA/Stable/Store. Физически проверить, что vendor same-song reprepare выдаёт новый FileInfo, реальные CELIKOM MP3 bytes на новом current source и точное сохранение позиции; если нет — P0 НЕ PASS, искать точную причину, а не насильно переключать другие треки.

---

# CELIKOM — A1-598 / 29.12.2026 — ПЕРЕДАЧА: исправить Android first-play аудио + действия из шторки, выпустить ОДНУ приватную APK

**ИСТОРИЧЕСКОЕ ПОРУЧЕНИЕ (ОТМЕНЕНО В ЧАСТИ АВТОСБОРКИ):** самостоятельно разобраться, исправить и проверить source/GOLDEN/owner CI. Выпуск одной приватной UPDATE_EXISTING APK допустим ТОЛЬКО после нового явного разрешения владельца по итогам отчёта. Никаких Stable/OTA/Floki/Store/public releases. **Полное обязательное ТЗ:** [A1-598](CELIKOM-A1-598-10060-ANDROID-AUDIO-FIRST-PLAY-AND-NOTIFICATION-TZ-20261229.md). Старые задания «ждать владельца и ничего не менять» ниже в истории НЕАКТУАЛЬНЫ для этого поручения.

**Текущее состояние:** repo manufact-test/nomusic, main. Владелец физически использует CELIKOM **100.59 / 24025687** на HONOR 50. База подписанной APK build/source badd505884c9a5da33c1607578f67d578121d5f6; owner Actions [52373230431](https://github.com/manufact-test/nomusic/actions/runs/52373230431) SUCCESS, artifact 18083267310, SHA-256 APK 9a94b6880182da6a55e08ae3bda4f70f9cb10550cddba61fd2cc09c2072f668e, package pro.celikom.yandex.nativeclonelab, signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf. Потенциальная новая owner-only версия 100.60 / 24025688, если номер не занят. Не удалять приложение или данные.

**P0 — главный баг:** после публикации с Android песни «БУГИ-ВУГИ» (ID 53151327, replacement 2344) и «БОНИ И КЛАЙД» (ID 53151325, replacement 2338) Android мгновенно показывает Approved, но фактически несколько минут играет ОРИГИНАЛ. Владелец после ~6 минут и 15–20 переходов по песням услышал CELIKOM. Chrome сразу получил опубликованную «БУГИ-ВУГИ». Серверная публикация полностью правильна: live Floki audited files/sha, active/approved, resolve found=true, grant valid, internal HEAD 200. Контроль «Метамир» — Johnyboy ID 42601865 ведёт себя на сервере ТОЧНО ТАК ЖЕ. Аудиты [52384578262](https://github.com/manufact-test/nomusic/actions/runs/52384578262), [52382440205](https://github.com/manufact-test/nomusic/actions/runs/52382440205) — SUCCESS. **НЕ менять Floki/админку/Windows/extension/загрузку/ID — они не источник доказанного дефекта.**

**P0 точка поиска:** Android 100.59 live для ID 53151327: RESOLVE APPROVED → SIGNED_GRANT VALIDATED → AUDIO_RANGE VALIDATED → DTO_PATCH APPLIED, но first Exo open: CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED / CURRENT_SOURCE_NOT_ATTESTED; ранние source joins DIFFERENT_DATASOURCE/STRICT_JOIN_STALE. В свежей диагностике после того, как владелец услышал подмену, для той же песни только на setter_epoch=3 появляется A1_561_FIRST_POSITIVE_READ_OWNER_JOIN SAME_LIVE_SOURCE_READ_AND_ORIGINAL_ID и A1_548 EXACT_TRACK_BOUND_MATCH. Важно: это сильная корреляция, не доказательство конкретных альтернативных байтов. Файл пользователя CELIKOM-A1-Diagnostics-1798491966717.txt (личный, не коммитить); ориентиры строки ~330–365, ~475–500, 792/802 и 851–854. Проверить порядок current source / child factory / period / live DataSource до first open и устранить ТОЛЬКО доказанный join gap, не отключая защиту от чужого трека, не добавляя таймеров.

**P1 — мелочи:** (1) действия в шторке Android появляются поздно, (2) «Предложить песню», открытая ИЗ ШТОРКИ, ~10 секунд disabled, в то время как та же песня при обычном входе в панель сразу разрешает действие; «Загрузить» из шторки работает нормально. Нужно сохранить единый verified GET/current ID-B и одинаковое поведение обоих путей, без нового ID-B-resolve, ожидания 45 секунд, авто-POST и новой защиты. Посмотреть NativeCelikomNotification.java, NativeCelikomWebPanel.java, NativeCelikomBackgroundPresence.java, NativeTrackContributionPresence.java. **P2:** старое небольшое моргание кнопки — узко исправить лишь при воспроизводимости, не замедлять P0/P1.

**КАТЕГОРИЧЕСКИ НЕ ТРОГАТЬ:** работающие ID-A / MediaSession, ID-B current signed original Source/verified GET, owner/revision/account fence, lower Suggest POST, upper Upload/форматы/длительность/дедуп, зелёные статусы и дизайн 100.59 (отступы, без дополнительного текста, без «C»), GOLDEN/ExoPlayer/Renderer/FileInfo/Cipher и аудио очередь, кроме доказанного минимального исправления first-open coupling; сервер API/админку/файлы, авторизацию, подпись, обновления, личные данные, Windows/Chrome. Не рефакторить, не создавать фейковый PASS. Точный запрет и приёмка — в A1-598.

**ПОРЯДОК:** 1) доказать корень по одной песне + сравнению failure/success; 2) точечно исправить P0; 3) выровнять вход Suggest через шторку и задержку появления actions (P1), P2 только если безопасен; 4) regressions + source/JVM/DOM/GOLDEN CI; 5) ОДНА новая приватная owner-signed UPDATE_EXISTING APK, higher versionCode, извлечённая .apk (не ZIP), SHA/provenance/signature PASS; 6) обновить NEXT-CHAT/ledger и выдать владельцу прямую ссылку. PHYSICAL HONOR50 PASS требует его последующего теста; не объявлять по CI.

---

# CELIKOM — A1-594 / 28.12.2026 — ПРИВАТНАЯ 100.59 ГОТОВА, UI/NOTIFICATION FIX; APPROVED AUDIO RUNTIME ЕЩЁ НЕ PASS

**Исходники/подписанный пакет:** main build/source SHA `badd505884c9a5da33c1607578f67d578121d5f6`. CELIKOM **100.59 / 24025687**, приватный `UPDATE_EXISTING` поверх 100.58 без очистки данных. [GitHub owner signed run #52373230431](https://github.com/manufact-test/nomusic/actions/runs/52373230431) **SUCCESS**; [A1-562 #52373230468](https://github.com/manufact-test/nomusic/actions/runs/52373230468) **SUCCESS**, [A1-563 #52373230497](https://github.com/manufact-test/nomusic/actions/runs/52373230497) **SUCCESS**. GitHub artifact ID **18083267310**, single APK `CELIKOM-A1-497-24025687-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72 663 078 bytes, SHA-256 `9a94b6880182da6a55e08ae3bda4f70f9cb10550cddba61fd2cc09c2072f668e` verified against `BUILD-PROVENANCE.json` and `SHA256SUMS.txt`; signer verified by CI `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` unchanged from 100.58. Owner received directly extracted original APK (not ZIP).

**What changed:** Only Android panel/notification presentation, narrow regression tests and private build version/gates. Upper `Загрузить версию` button has no trailing status label; expanded upload card displays current song title immediately and existing green moderation card without duplicate status line or redundant explanatory paragraph; panel spacing follows existing Suggest card. Notification no longer uses Android `MediaStyle` that reduced two actions to identical `C` symbols; now uses labeled Android notification actions and distinct stock upload/send icons, same previously protected action eligibility. **No modifications to** lower Suggest GET→POST, ID-A/ID-B/status store/identity proofs, audio/GOLDEN/Renderer/FileInfo/Cipher/player, API, server/admin, authentication, public channels or data. No Stable/OTA/Floki/Store publication.

**100.58 physical user diagnostics were received:** `CELIKOM-A1-Diagnostics-1798486599491.txt`, `CELIKOM-A1-Diagnostics-1798486826401.txt` (files provided privately by user; do not commit). User reports actual upper MP3/M4A upload received and approved in admin, delayed Android approved status, but replacement audio not audible and Windows/extension still show no version. Diagnostics confirm `WINDOW_BUILD_VERSION=V24025686` and `UPLOAD_IDB_REUSE GET_VERIFIED`; among several playback correlations, `RESOLVE APPROVED`/signed grant validated can be followed by `AUDIO_EXO_FIRST_OPEN_ARM_GATE CURRENT_SOURCE_NOT_ATTESTED`; other tracks have `RESOLVE NOT_FOUND` / `FILEINFO_GRANT UNAVAILABLE`. Captured diagnostic is bounded prefix/tail and screenshots show different song examples: **do not claim a proven one-song causal chain, correct post-approval server state or audio runtime PASS.** This is a genuine open P0 report; the 100.59 fix intentionally does not touch protected audio core.

**Next diagnostics/triage when user tests:** identify SAME song/service + exact original Source ID-B across Android, Windows and extension; compare admin active replacement (`approved`, `is_active=1`) with actual server `GET tracks/version-status`, `GET resolve` (`found`, signed grant), HTTP audio result, and Android exact renderer current-source arm decision. Distinguish stale status, wrong ID, cross-client cache, inactive mapping from approved file that fails audio attach. Existing approval status alone is not proof of audible replacement. Only then make smallest necessary correction, preserving protected checks and no extra fallback/identity timeout. **100.59 HONOR 50 runtime still PENDING.** Downgrade to 24025686 by ordinary install may fail; prepare higher-versionCode signed recovery if required, never uninstall/wipe.

---

# CELIKOM — A1-593 / 28.12.2026 — ПЕРЕДАЧА: 100.58 APK СОБРАНА, ЖДЁМ HONOR 50 UPLOAD-ДИАГНОСТИКУ

**Задача следующего чата: только познакомиться с текущим состоянием и ЖДАТЬ новой диагностики/замечаний владельца. Без самостоятельных правок и релизов.** `manufact-test/nomusic`, `main`, source/build commit `ff48bdabf4e39d9196cf30ef4201e6a2e2f4870a`.

**Подтверждённая рабочая база:** CELIKOM **100.57 / 24025685** на HONOR 50 — две реальные успешные заявки через нижнюю «Предложить песню», `SUGGEST_POST COMPLETED TRACK_REQUEST_SUBMITTED`, статусы и зелёные карточки стабильны; обе заявки видны в админке, повторных POST нет; первая песня и «Моя волна» ↔ альбом работают. Отмечено только косметическое моргание кнопки — не править до отдельного запроса.

**Новая тестовая APK:** CELIKOM **100.58 / 24025686**, PRIVATE UPDATE_EXISTING поверх установленной 100.57. [Owner signed build #52345124164](https://github.com/manufact-test/nomusic/actions/runs/52345124164) — `validate-private-target-generators=SUCCESS` и `build-and-deliver=SUCCESS`. Artifact **18071746972** `celikom-a1-497-24025686-update-center-owner-test-private`; APK `CELIKOM-A1-497-24025686-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72 663 078 байт, SHA-256 `63b29c95817352603c5eb181bc24b38d297740dfdf32d2d1e81f8f9181be3a88` — верифицировано против `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`; package `pro.celikom.yandex.nativeclonelab`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с 100.57. APK извлечена и передана пользователю прямой ссылкой в предыдущем чате. **100.58 ещё НЕ ПРОВЕРЕНА на HONOR 50, особенно реальная загрузка MP3/M4A и обработка админкой.** Владелец проверит дома.

**Изменение A1-593:** верхняя «Загрузить версию» перестала обнулять успешный ID-B GET и ждать отдельный 45-секундный `NativeIdBSubmissionWait`. Теперь использует тот же серверно подтверждённый exact текущий original Source ID-B, что нижняя кнопка, с binding к ID-A revision/owner/account, но требует только `audioStatus=none` (обычное `requestStatus=pending/reviewed` не блокирует первую аудиоверсию). Перед POST снова проверяется текущая песня/Source. Сохранены выбор файла, декларация прав, ограничение 30 МиБ, валидация формата/длительности и серверный `request_id` + SHA/pending дедуп. Нижняя Suggest НЕ МЕНЯЛАСЬ. Source/JVM/WebPanel/owner CI зелёные: [A1-562 #52345038667](https://github.com/manufact-test/nomusic/actions/runs/52345038667), [A1-563 #52344941689](https://github.com/manufact-test/nomusic/actions/runs/52344941689), owner build выше.

**НЕ ТРОГАТЬ:** ID-A (определение текущей песни, MediaSession, `NativeCurrentSong`, publisher ID, binding/action gates), ID-B active Source/status GET/selected creator proof, revision/owner/account fence, зелёные окна и стабильные CTA; нижний Suggest GET→POST, `SuggestionRequestGate`, result/receipt и админку; GOLDEN аудио/Renderer/ExoPlayer/Period/плейлисты/подмену, FileInfo/Cipher и подписанный vendor XAPK; серверный API, upload rights/duration/dedup, Android обновление, auth и privacy. НИКАКИХ новых «защит», широких рефакторингов, таймеров, fallback ID по заголовку или незапрошенных изменений. Не публиковать Stable/OTA/Floki/Store; никакого fresh install/uninstall/clear data.

**При новой диагностике:** сверить `WINDOW_BUILD_VERSION=V24025686`; затем `UPLOAD_IDB_REUSE` GET_VERIFIED, фактический HTTP `/api/v1/uploads`, `pending` от сервера, верхний UI и ровно одна pending audio в админке. Проверить две песни: без заявки и уже «Предложить песню» pending; учесть `requestStatus` ≠ `audioStatus`. Проверить старый Suggest/статусы/первую песню/переключения и аудио на регрессии. Если сбой — сначала конкретная трасса/корень, исправлять минимально. Не объявлять Upload runtime PASS до физического теста. Downgrade `24025686→24025685` обычной установкой может быть заблокирован Android; для восстановления использовать отдельный подписанный recovery c большим versionCode, **без удаления данных**.

---
# A1-593 — 28.12.2026 — приватная CELIKOM 100.58 / 24025686: верхняя Upload использует тот же verified ID-B GET

**100.57 / 24025685 — HONOR 50 RUNTIME PASS:** владелец подтвердил две реальные успешные заявки Suggest (POST + receipt), статусы/зелёные карточки, переключения и реальную админку. Диагностика CELIKOM-A1-Diagnostics-1798476454146.txt: два SUGGEST_POST COMPLETED TRACK_REQUEST_SUBMITTED, дубликатов нет; файл не коммитить. Моргание CTA — отдельная косметика.

**Причина A1-593:** верхняя кнопка «Загрузить версию» в 100.57 всё ещё запускала `background.refreshContributionStatus()` (уничтожала verified GET) и отдельный `resolveContributionIdForSubmit` с 45s `NativeIdBSubmissionWait`; нижняя Suggest уже использовала exact GET. Верхнюю нельзя считать проверенной на HONOR 50, пользователь её ещё не испытывал.

**Исправлено в main:** Upload использует `resolveVerifiedContributionForUpload` по успешному exact current Source ID-B GET текущего ID-A song/revision/owner/account; `NativeTrackContributionPresence.verifiedUploadForSubmit` требует серверный audioStatus=none (requestStatus=none/pending/reviewed не блокирует первый upload). Active original Source сверяется до отправки и непосредственно в stillCurrent. Перед Upload нет invalidating status refresh; открытие формы использует non-destructive `refreshContributionStatusForRead`. Нижний Suggest, ID-A, audio, FileInfo, Cipher, Android права/формат/длительность и REST upload endpoint не менялись. Дедупликация: клиент uploadBusy, сервер request_id + digest + pending-track uniqueness. На реальном телефоне Upload ещё нужно проверить!

**Приватная сборка 100.58 ГОТОВА, Upload runtime HONOR50 PENDING:** owner Actions https://github.com/manufact-test/nomusic/actions/runs/52345124164 — validate=SUCCESS, build-and-deliver=SUCCESS, source/build commit `ff48bdabf4e39d9196cf30ef4201e6a2e2f4870a`. Source/JVM https://github.com/manufact-test/nomusic/actions/runs/52344941689 SUCCESS; A1-562 https://github.com/manufact-test/nomusic/actions/runs/52345038667 SUCCESS. GitHub artifact ID `18071746972`, `celikom-a1-497-24025686-update-center-owner-test-private`; исходный APK `CELIKOM-A1-497-24025686-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72 663 078 байт; SHA-256 `63b29c95817352603c5eb181bc24b38d297740dfdf32d2d1e81f8f9181be3a88` соответствует BUILD-PROVENANCE.json и SHA256SUMS.txt. Package `pro.celikom.yandex.nativeclonelab`; versionCode 24025686, installer `UPDATE_EXISTING`, signer verified и SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, тот же, что в 100.57. Первоочередная приёмка: установить поверх 100.57 без удаления/сброса; подобрать новый трек audio NONE, загрузить принадлежащий пользователю MP3/M4A с совпадающей длительностью; увидеть API pending и одну заявку в админке, после повторного открытия верхней кнопки — статус «Версия на проверке», ни второго POST, ни зависания. Проверить и случай requestStatus=PENDING/audioStatus=NONE (предложенная песня без версии). Это приватный кандидат, runtime Upload ещё **НЕ ПРОВЕРЕН**. Никакого OTA/Stable/Floki/Store. Rollback на 24025685 обычно невозможен штатным Android downgrade — нужен подписанный recovery с higher versionCode.

---
# A1-592 — 28.12.2026 — ПРИВАТНАЯ CELIKOM 100.57 / 24025685 ГОТОВА, ПО ТЕЛЕФОНУ ЕЩЁ НЕ ПРОВЕРЕНА

**Сборка выполнена успешно:** [private owner signed 100.57 build / 52334343206](https://github.com/manufact-test/nomusic/actions/runs/52334343206) — `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS` (все 38 полезных build steps успешны). Код/билд commit `d7d7cf881fbffb6cd546a3fd7903270b2796d2e5`. Приватный Actions artifact `celikom-a1-497-24025685-update-center-owner-test-private (artifact ID 18066762158)`; единственный оригинальный файл `CELIKOM-A1-497-24025685-UPDATE-CENTER-OWNER-CANDIDATE.apk`. Архив скачан из приватного Actions, **оригинальный APK извлечён отдельно и напрямую предоставлен владельцу в текущем чате (не ZIP)**; локально SHA проверен против `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`.

- APK 72 658 982 bytes; SHA-256 `0a52f56daf36c0e8a381d703852ba4691fc06210c097a0e45f2909cbbd344b95`.
- Package `pro.celikom.yandex.nativeclonelab`; versionCode `24025685`, приватная CELIKOM 100.57, `UPDATE_EXISTING` поверх 100.56 / 24025684.
- Owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_signer_verified=true` в signed build provenance, CI `apksigner verify` SUCCESS.
- CI source-only [52333902469](https://github.com/manufact-test/nomusic/actions/runs/52333902469) SUCCESS, source/JVM [52333902628](https://github.com/manufact-test/nomusic/actions/runs/52333902628) SUCCESS, UI [52333813753](https://github.com/manufact-test/nomusic/actions/runs/52333813753) SUCCESS.
- **HONOR 50 runtime PENDING:** первая песня и зелёные статусы, «Моя волна» ↔ альбом, явный Suggest server NONE/NONE → `SUGGEST_POST STARTED/COMPLETED` → правильный серверный UI результат. Не объявлять окончательный баг исправленным до этого теста. Stable/OTA/Floki/Store не публиковались.
- Устанавливать поверх 100.56 без удаления приложения и данных. **Внимание: установка старого APK с меньшим versionCode поверх 100.57 штатным способом обычно запрещена Android**. Для отката готовить **отдельный приватный recovery пакет с новым большим versionCode и прежним подписантом**, сохраняя исходники 100.56. Не предлагать простое удаление/очистку как rollback.

---

# CELIKOM — A1-592 / 28.12.2026 — реализация Suggest POST для приватной 100.57 / 24025685

**Изменения в `main` реализованы; исходная 100.56 / 24025684 остаётся проверенной базой для ID-A↔ID-B статусов, первой песни и «Моя волна» ↔ альбом.** Ветка разработки `fix/a1-592-suggest-get-reuse-10057`. A1-592 правит исключительно цепочку Suggest GET→POST, тесты, owner-build gates и docs. **Автоматическая сборка и проверка на HONOR 50 ещё не подтверждены на момент записи; не объявлять runtime PASS.**

Исправление: серверный NONE/NONE GET сохраняет реальный ID-B, account scope, ID-A snapshot/revision/owner и serial (до 60 с). Нажатие передаёт serial, native сверяет исходный текущий Source через существующий `currentA1513IdBForStatusRead` и немедленно вызывает существующий `NativeOwnerControlPlane.requestTrack` (HTTP POST `/api/v1/track-requests`), без нового `NativeIdBSubmissionWait`, selected MediaItem, issuer и удаления подтверждённого статуса. Повторный POST остаётся защищён существующим song-scoped request gate. Upload и старый strict resolver не тронуты; аудио/ID-A/FileInfo/Renderer/Cipher/смена песен не менялись.

JS: конечное ожидание callback 20 с; при ошибке остаётся видимая кнопка и короткая ошибка, новый GET NONE/NONE обязателен для следующего нажатия; при смене песни и аккаунта старый ответ игнорируется. Новые JVM и WebPanel контракты покрывают NONE, pending/approved, переключения/смену аккаунта, устаревшие GET, ошибки и повторные нажатия. Owner-signing проверяется CI на прежний сертификат `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. **Только приватная UPDATE_EXISTING поверх 100.56**, не Stable/OTA/Floki/Store; никакого self-publish.

Проверки перед build-trigger: [owner source validation 52333902569](https://github.com/manufact-test/nomusic/actions/runs/52333902569) SUCCESS, [source-only 52333902469](https://github.com/manufact-test/nomusic/actions/runs/52333902469) SUCCESS, [UI 52333813753](https://github.com/manufact-test/nomusic/actions/runs/52333813753) SUCCESS. Большой Android source-and-JVM workflow отдельно проверяется; final build/artifact, version/signature receipt и HONOR50 runtime фиксировать **только после проверки фактических результатов**.

**Rollback:** не трогать уже установленную 100.56 на HONOR 50 до теста приватной 100.57; возврат исключительно предыдущим подписанным APK/сохранённым owner build, не удалять приложение и не очищать данные. Не снимать PRIVATE-only режим.

---

# CELIKOM — A1-592 / 28.12.2026 — срочная передача 100.56: статусы и кнопки работают; отправка «Предложить песню» зависает

**Репозиторий:** `manufact-test/nomusic`, `main`, исходный base `a0bb13d1f25db55fb1357169280aa8e6a21514aa`. **Установлено HONOR 50: 100.56 / 24025684.** По подтверждению владельца: **первый трек, зелёные статусы, кнопки и «Моя волна» ↔ альбом работают** — защищённый runtime-базис, НЕ ТРОГАТЬ. **Единственный P0:** «Отправить предложение» остаётся на «Проверяем песню…», POST не стартует.

**ВЫПОЛНИТЬ СРАЗУ:** [полное A1-592 implementation ТЗ](CELIKOM-A1-592-10057-SUGGEST-POST-EXACT-STATUS-IDB-IMPLEMENTATION-TZ-20261228.md). Новый физический TXT `CELIKOM-A1-Diagnostics-1798473219793.txt` (4953 строк, SHA-256 `7b8fb46afb5692b640c9fc5efd9cbc24ad809a8f834538b93c7a33f7368a5ffa`). Установлено: успешный status GET `NONE` → `IDB_PRESENCE_STORE APPLIED` (L1549, L1578, L1867, L1897), но `NativeCelikomWebPanel case "suggest"` очищает проверенный статус через `background.refreshContributionStatus()`, затем вызывает старый strict `resolveContributionIdForSubmit` → `NativeIdBSubmissionWait(45s)`. `SUGGEST_IDB_WAIT STARTED` L1554/L1872, `ADMIN_IDB_RESOLUTION STARTED` L1558/L1876, **`SUGGEST_POST` нет**. При смене песни `STALE_IDENTITY` через 11.8 c (L1670). Следовательно, исправлять нужно **POST identity handoff**: передавать ID-B из уже проверенного текущего original Source/server NONE GET, не заново требовать selected MediaItem/issuer. Минимальный account/song/revision/id match и dedupe POST сохранить; аудио/ID-A/Renderer/status GET и Upload не менять.

**Задача следующего чата:** реализовать, тестировать, обновить CI/документы, выпустить **приватную подписанную CELIKOM 100.57 / 24025685 UPDATE_EXISTING поверх 100.56**, не публиковать OTA/Stable/Floki, **дать непосредственно APK, не ZIP**. Полный процесс и критерии в ТЗ. Ни «готово» без сборки/подписи, ни «runtime PASS» без HONOR 50.

---

## A1-591 100.56 / 24025684 — PRIVATE APK BUILT AND VERIFIED, HONOR 50 RUNTIME PENDING

**Owner GitHub Actions [#52321578649](https://github.com/manufact-test/nomusic/actions/runs/52321578649): validate SUCCESS + build-and-deliver SUCCESS.** Source/build commit `535ede160debf53623938d57e3d2ee8eb9556d86`. Private artifact `18062345861`, `celikom-a1-497-24025684-update-center-owner-test-private`; ZIP contains **exactly one** signed `CELIKOM-A1-497-24025684-UPDATE-CENTER-OWNER-CANDIDATE.apk`. Extracted original file delivered as **`CELIKOM-A1-591-10056-UPDATE_EXISTING.apk`**, not ZIP. File size **72 658 982 bytes**; APK SHA-256 `d3f70ee8ff8db15ea9335e12fca8b3e08a41f8d8404b602d720e6be6b832a44d`, independently matched actual extracted bytes, `BUILD-PROVENANCE.json` and `SHA256SUMS.txt`. Manifest: `pro.celikom.yandex.nativeclonelab`, `24025684`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` equals installed 100.55, install mode UPDATE_EXISTING, `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`. **No Stable/OTA/public/Floki release.**

**Tests:** standalone [#52321237388](https://github.com/manufact-test/nomusic/actions/runs/52321237388) success first/seek/album IDA-IDB, [#52321922133](https://github.com/manufact-test/nomusic/actions/runs/52321922133) source/JVM success, [#52321578649](https://github.com/manufact-test/nomusic/actions/runs/52321578649) full private owner CI/build success. A1-563 deep Android source CI #52321922023 was in progress at document writing; check final result. **Runtime HONOR50 still PENDING**, 100.55 was runtime FAILED, do not claim new runtime PASSED.

**Next user action:** install *direct* APK `CELIKOM-A1-591-10056-UPDATE_EXISTING.apk` over existing 100.55 without uninstall/wipe; test cold first song, seek, 20+ My Wave↔album, flags NONE/PENDING/REVIEWED, no wrong status or POST; collect full diagnostics TXT. Physical test result is the remaining decision gate.

---

# CELIKOM — A1-591 / 2026-12-28 — 100.56 PRIVATE UPDATE_EXISTING, runtime HONOR50 pending

## Goal
Fix 100.55 on HONOR 50: first-song ID-B status missing; seek flicker/UNKNOWN and lost Suggest button; My Wave↔album intermittently misassociated. Keep already-working ID-A Yandex current-song, exact original Source creator ID-B and audio / strict administrative POST unchanged. No extra issuer/selected MediaItem proof for read-only GET.

## Implemented
- `ExitCallsiteWitness.currentA1513IdBForStatusRead` now calls `currentA1591SelectedSourceCreatorForStatus` after the old fully proven path fails. The new status-only path reads ID-B from the **active selected original Source Track creatorKey**, requiring live renderer current owner SLOT_B/PeriodID match, exact source/wrapper/track/album/setter, and latest same ID-A snapshot/revision/owner; no selected MediaItem, FileInfo issuer, signed positive read or metadata-to-ID guessing. GET read only; POST/Upload use unchanged separate proof.
- `NativeIdBStatusReadLatch` records exact creator ID for each already existing source observation. If a new original Source has SAME ID-B (seek/reprepare), do not advance minimum MediaSession revision. New DIFFERENT ID-B Source requires the actual next MediaSession revision (including rapid A->B->C), so B/C cannot use A metadata. Direct current owner lookup recovers cold first song even if original selected MediaItem witness never resolves.
- A1-590 `NativeCelikomWebPanel` same-song server-response UI persistence stays intact; the inner Suggest submit remains visible disabled for UNKNOWN until a fresh exact NONE/NONE GET. No fake server state/phantom POST.
- New standalone JVM CI `.github/workflows/android-a1-591-current-source-status-jvm.yml` run **#52321237388 SUCCESS**: cold first, seek, ID-A/ID-B A-B-C transitions, old track rejection, missed first callback, account scope. Owner/source check #52320180307 SUCCESS. A1-563 full compile source check is expensive; CI after current version updates runs #52321922023 and #52321578669.
- Private 100.56 / **versionCode 24025684** over installed 100.55/24025683. Build package, owner keystore, package `pro.celikom.yandex.nativeclonelab`, signer/UPDATE_EXISTING, public release separation maintained. Source/version candidate commit **535ede160debf53623938d57e3d2ee8eb9556d86** [build-only-a1-497], main CI follow-up **3e519815d4748d639167847b258cd516b67037d9** fixed outdated A1-563 static version assertion. Private build job **#52321578649**: validate SUCCESS, build-and-deliver RUNNING at handoff writing. New source-only CI #52321922133 (A1-562), #52321922023 (A1-563) running. All GitHub Actions links https://github.com/manufact-test/nomusic/actions/runs/<RUN_ID>.

## Don't confuse results
- 100.55 proven runtime **FAILED**; 100.56 remains **untested on HONOR50** until owner installs and reproduces, regardless of green JVM.
- Source-only compile and static/JVM contracts are NOT a device runtime PASS.
- Do NOT publish Stable, OTA, Floki, Chrome Store or allow first-install.
- Finalize private APK only if owner GitHub build-and-deliver is SUCCESS and `BUILD-PROVENANCE.json` confirms single signed 24025684, signer identical to installed `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING.
- HONOR50 accept: cold first song at once, repeated seeks, 20+ My Wave↔album transitions, no foreign pending/reviewed/approved, in-form Suggest status and button stable, protected POST no duplicates, TXT diagnostic after test.

### Main repository pointer
`manufact-test/nomusic` main, updated source near `NativeIdBStatusReadLatch.java`, `ExitCallsiteWitness.java`; private candidate build `535ede160debf53623938d57e3d2ee8eb9556d86`. Prior A1-590 handoff follows.


---

## A1-590 / 28.12.2026 — CELIKOM 100.55 HONOR 50 RUNTIME FAIL: первая песня и SEEK/альбом, UI-правка в source, APK НЕТ

**100.55 / 24025683 НЕ ПРИНЯТА.** Новый `CELIKOM-A1-Diagnostics-1798467898058.txt` (5056 строк, SHA-256 `7ca77c78a5889b595e2e75092cb61b2de349d99b2e0f8fa1f129679cd15191f4`) подтверждает: первая песня без ID-B status; перемотка сбивает видимость уже полученного статуса/кнопки, переходы My Wave↔альбом нестабильны. Основной лог потерял 2882 события, архив статусов A1-585 содержит 108 без потерь. По факту 10 server NONE ответов были сохранены APPLIED; 58 A1589 replay ALL REJECTED (`CURRENT_SELECTED_MEDIAITEM_NOT_PROVEN` / `NO_EXACT_CURRENT_OWNER`). Первая Source s1: live positive read + session READY, но `SELECTED_CHILD_NOT_READY`, позже `WEAK_REFERENCE_OR_SESSION_CHANGED`; album epoch13 `NO_EXACT_ISSUER_EVIDENCE`. **Не заявлять, что все root causes исправлены.**

**A1-590 narrow UI-only patch в main:** последний server-verified status для того же объекта песни+revision+owner+account сохраняется при временном отсутствии ID-B для *отображения*, без прав на GET/POST; held View `verifiedSerial=0`. Кнопка `Отправить предложение` внутри уже открытой формы остаётся видимой (disabled при неготовой свежей проверке), вместо исчезновения при UNKNOWN. Верхние CTA permissions, ID-A, аудиоядро, frozen Renderer, FileInfo/Cipher и POST/Upload не менялись. CI A1-506 UI/DOM #52316867658 SUCCESS; owner source prebuild #52317147107 SUCCESS; A1-562 #52317146847 SUCCESS; A1-563 Android/JVM source #52316876785 в работе на момент handoff. Финальный source commit для UI/CI `0ebae707f727cc9b3cc13a3d6c421811d772f579`; **новый APK и 100.56 НЕ СОБИРАЛИ, никаких build-only/public/OTA триггеров не запускали**.

**Открыто P0:** доказать exact selected child/Period на первом треке от реальных событий без изменения Golden renderer, затем отдельный album issuer и переходы по Source. Никаких метаданных или соседних ID в ID-B, никаких бесконечных повторов. Требуются проверяемые регрессии на missed first/current MediaItem и seek/revision; физический HONOR50 тест после полной, безопасной root-cause правки. Снова отдавать APK только по зелёному CI при незакрытых первых треках — недопустимо. Полный [A1-590 forensics](CELIKOM-A1-590-10055-HONOR50-RUNTIME-FAIL-STATUS-UI-FORENSICS-20261228.md).

---

## CELIKOM A1-589 / 28.12.2026 — ПРИВАТНАЯ 100.55 / 24025683 APK ГОТОВА, HONOR 50 RUNTIME PENDING

**Текущая кандидатная версия: CELIKOM 100.55 / versionCode `24025683`, PRIVATE UPDATE_EXISTING поверх установленной 100.54 / 24025682.** [Owner signed Actions #52311859968](https://github.com/manufact-test/nomusic/actions/runs/52311859968) — **validate SUCCESS + build-and-deliver SUCCESS**. Source/build commit `cf9a6339439c20ef87181be1fddc20bd5222d2b1`, private artifact ID `18057238335` (`celikom-a1-497-24025683-update-center-owner-test-private`). Внутри единственный APK, извлечён и передан пользователю напрямую как `CELIKOM-A1-589-10055-UPDATE_EXISTING.apk` (**не ZIP**). APK **72 654 886 байт**, SHA-256 `55f872c428ded995f0c36ce8a8b15cbe63bed6bd0328f44b297368b507b4cee4` (вручную совпал с байтами, BUILD-PROVENANCE.json и SHA256SUMS.txt). Manifest package `pro.celikom.yandex.nativeclonelab`, versionCode `24025683` подтверждены независимым разбором APK; signer v2/v3 SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с установленной 100.54. Build receipt: `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`. Vendor `versionName` сохраняется `2025.10.4 #120.1gpr`; CELIKOM 100.55 определяется private `versionCode`/журналом. **НЕ публиковать** в Stable, OTA, Floki и Chrome Store.

**Что сделано A1-589:** добавлена узкая read-only проверка в `ExitCallsiteWitness.currentA1513IdBForStatusRead` на **уже существующем status wake**: предыдущий реально подтверждённый A1-562 signed positive Source/DataSource.read join + тот же живой owner/Source/setter + **точный текущий selected original MediaItem** в Timeline + строгая A1-513 issuer/Source-классификация + та же MediaSession revision/account; только после всех этих доказательств может быть восстановлен status-only latch и exact status GET. Нет дополнительных таймеров, доверия метаданным и права на POST. `identityWakePending` 100.54 оставлен. Введены `A1589_STATUS_READ_REPLAY` и `A1589_ISSUER_GATE` для безопасного анализа. `NO_EXACT_ISSUER_EVIDENCE` на setter epoch17 **не обойдён**; без реального нового HONOR50 TXT нельзя утверждать, что issuer уже исправлен. Неполная старая диагностика теряла 3563 событий, поэтому все три runtime причины нельзя считать полностью доказанными. UI-кнопка Suggest, frozen renderer, Golden audio, ID-A, protected POST/Upload и backend не менялись.

**Проверки:** [A1-562/GOLDEN/prebuild #52310859180](https://github.com/manufact-test/nomusic/actions/runs/52310859180) SUCCESS, [A1-563 Android/JVM/source/UI #52310858961](https://github.com/manufact-test/nomusic/actions/runs/52310858961) SUCCESS, [owner/private #52311859968](https://github.com/manufact-test/nomusic/actions/runs/52311859968) SUCCESS. UI/DOM отдельно ранее [A1-506 #52295020337](https://github.com/manufact-test/nomusic/actions/runs/52295020337) SUCCESS; `NativeCelikomWebPanel.java` и защищённые status-классы побайтово совпадают с 100.54. Выпущена **одна** кандидатная APK, публичного релиза нет.

**Следующий шаг:** физическое тестирование на HONOR 50 без удаления приложения/данных: минимум 5 холодных запусков (первый трек должен сам получить корректный статус), 20 переключений, «Моя волна» ↔ альбом ↔ «Моя волна» многократно, проверка NONE/PENDING/REVIEWED/UNKNOWN и кнопки «Отправить предложение» сразу и через 20+ секунд, с VPN и без VPN. Не допускать чужого статуса и незапрошенного POST. Сразу после теста экспортировать полный `CELIKOM-A1-Diagnostics-*.txt`, особенно `A1589_STATUS_READ_REPLAY`, `A1589_ISSUER_GATE`, `A1587_FIRST_*`, `A1_585_STATUS_ARCHIVE`, `IDB_PRESENCE_GET`. Без этого **RUNTIME PASS НЕ ЗАЯВЛЯТЬ**. Обычный downgrade с 100.55 на 100.54 без специальной процедуры невозможен.

Полный [A1-589 handoff](CELIKOM-A1-589-10055-PRIVATE-STATUS-REJOIN-HONOR50-HANDOFF-20261228.md); исходное [A1-589 implementation TZ](CELIKOM-A1-589-10054-RUNTIME-FAIL-ROOT-CAUSE-AND-10055-IMPLEMENTATION-TZ-20261228.md).

---

## ПЕРЕДАЧА A1-589 / 28.12.2026 — CELIKOM 100.54 HONOR 50 RUNTIME FAIL, ПОЛНОЕ ТЗ ДЛЯ 100.55

**ВНИМАНИЕ: CELIKOM 100.54 / 24025682 НЕ прошла HONOR 50 runtime.** Первый трек снова без ID-B status, при альбом ↔ «Моя волна» долгие UNKNOWN. Новая диагностика `CELIKOM-A1-Diagnostics-1798465128798.txt`, SHA-256 `75850a5a41e2ab5f484772c857859ba2cc3e3c115a27ddf98402488f9e0c359d`, **5055 строк; GAP 3563 events**. A1-588 coalesced replay работает (10 deferred/10 replayed), но source→selected MediaItem→session→ID-B proof иногда не замыкается; first Source s1 застревает `SELECTED_CHILD_NOT_READY`, позднее `WEAK_REFERENCE_OR_SESSION_CHANGED`; s17 `NO_EXACT_ISSUER_EVIDENCE`. Серверные exact GET успешны при полной proof. **НЕ лечить новыми таймерами.** Полное root-cause/разрешённые файлы/порядок исправлений/строгие запреты на ID-A, audio core, renderer, POST/Upload, server, Stable/OTA, тесты и приватный релиз → [A1-589 IMPLEMENTATION TZ](CELIKOM-A1-589-10054-RUNTIME-FAIL-ROOT-CAUSE-AND-10055-IMPLEMENTATION-TZ-20261228.md). **В этой передаче только документы; новая APK не строилась.** Следующий чат выпускает после безопасного фикса приватную `100.55/24025683 UPDATE_EXISTING` поверх 100.54, с прежней подписью, прямым APK и HONOR50 runtime-check. Статус: **OPEN / НЕ ПРОВЕРЕНО**.

---

## ПРИВАТНАЯ CELIKOM 100.54 ГОТОВА — A1-588 / 28.12.2026 — RUNTIME HONOR 50 PENDING

**CELIKOM 100.54 / 24025682 / UPDATE_EXISTING поверх установленной 100.53.** Только приватный APK `CELIKOM-A1-588-10054-UPDATE_EXISTING.apk` (не ZIP). Исходный [GitHub owner Actions #52296590502](https://github.com/manufact-test/nomusic/actions/runs/52296590502) завершился **SUCCESS/SUCCESS** (validate и build). Private artifact ID **18049584429**, source/build commit `5390bfea86845d9d1c5838746434ac477fd801f4`. Проверенный файл: **72 654 886 байт**, SHA-256 `c66ed282556b22da25dd355807a86af22d4fc38809019a5f43f1cafa31b5ee28` — совпал с `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`; manifest package `pro.celikom.yandex.nativeclonelab`, `versionCode=24025682`. Оба APK signer v2/v3 SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` (совпадает с 100.53). Build receipt: `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `native_runtime_tested=false`.

**Причины 100.53:** A1-587 CSS оставлял `[data-suggest-note][hidden]` с высотой 34px, скрывая содержимое, но не пустое место; JS держал кнопку одновременно с сообщением при UNKNOWN. В ID-B `IDENTITY_WORK_ALREADY_QUEUED` выбрасывал очередное событие, заметное при переключении альбом → «Моя волна»; TXT `CELIKOM-A1-Diagnostics-1798460476049.txt` содержал 2340 выпавших событий, поэтому полный порядок пропусков недоказуем. **A1-588:** ровно один UI слот для кнопки или текста (без ghost spacer), verified NONE кнопка видна с первого кадра, POST по-прежнему только после свежего успешного exact GET; event coalescing `identityWakePending` сохраняет одно событие при busy worker и повторно запускает **текущий** status-only ID-B без новых таймеров и ID fallback.

**Проверки:** A1-506 UI/DOM [#52295020337](https://github.com/manufact-test/nomusic/actions/runs/52295020337) SUCCESS, A1-562 [#52295546365](https://github.com/manufact-test/nomusic/actions/runs/52295546365) SUCCESS, A1-563 Android/JVM [#52295546235](https://github.com/manufact-test/nomusic/actions/runs/52295546235) SUCCESS, private Golden/owner [#52295267606](https://github.com/manufact-test/nomusic/actions/runs/52295267606) SUCCESS. GOLDEN audio-core, frozen renderer, ID-A, protected POST/Upload, server, Stable/OTA/Floki/first-install не менялись.

**Приёмка на HONOR 50:** обновить поверх 100.53 без удаления данных; минимум 5 холодных стартов, затем «Моя волна → альбом → альбомный трек → Моя волна», 20 смен треков, проверка NONE/PENDING/REVIEWED/UNKNOWN и формы сразу/через 20+ секунд. Обязательно новый TXT с `IDENTITY_EVENT_REPLAY_QUEUED`, `COALESCED_CURRENT_SONG_EVENT` и `A1_585_STATUS_ARCHIVE`. **До личной проверки runtime PASS не заявлять.** Откатная база 100.53 (обычный downgrade versionCode невозможен без отдельного сценария).

Полный [handoff A1-588 / 100.54](CELIKOM-A1-588-10054-SINGLE-SLOT-AND-STATUS-REPLAY-HONOR50-20261228.md).

---

## ПАКЕТ ГОТОВ — A1-587 / 28.12.2026 — CELIKOM 100.53 PRIVATE UPDATE_EXISTING, HONOR 50 RUNTIME PENDING

**CELIKOM 100.53 / 24025681**: [Owner Actions #52289553010](https://github.com/manufact-test/nomusic/actions/runs/52289553010) — `validate-private-target-generators=SUCCESS`, `build-and-deliver=SUCCESS`. Единственный приватный APK `CELIKOM-A1-587-10053-UPDATE_EXISTING.apk` извлечён из GitHub artifact ID `18048487109` (владельцу передан **APK, не ZIP**). Размер **72 654 886 байт**, SHA-256 `2e33e52ba34ee47cfdd5126774b90f61a3b70585aad0d5fdc329faa895b57fa0`; совпадает с `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`. Android-манифест: package `pro.celikom.yandex.nativeclonelab`, `versionCode=24025681`. Owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с установленной 100.52, сертификат проверен по самому APK. Build commit `1ab12fdcfb0a5d44422f0373c541d85ccac15cba`, ветка `main`.

**P0:** A1-587 статусный событийный мост для первой original Source epoch1 только после signed A1-562 и строгого selected original A1-513 proof; диагностические записи `A1587_FIRST_*`, без таймеров, доверия кандидатному ID, audio-core изменений и чужих GET. **P1:** verified Suggest UI отображается с первого кадра, кнопка сохраняет слот, отправка блокируется до нового успешного точного GET для того же track/revision/owner/account. Защищённые POST/Upload и ID-A не менялись.

**До сборки SUCCESS:** A1-562 [#52288556586](https://github.com/manufact-test/nomusic/actions/runs/52288556586), A1-563 [#52288556464](https://github.com/manufact-test/nomusic/actions/runs/52288556464), owner/Golden [#52288556707](https://github.com/manufact-test/nomusic/actions/runs/52288556707), A1-506 UI/DOM [#52288030703](https://github.com/manufact-test/nomusic/actions/runs/52288030703). Не изменены Golden audio-core, frozen NativeRendererStreamEvidence, backend, Stable/OTA/Floki, first-install. Релиз НЕ публичный; `native_runtime_tested=false`.

**HONOR 50:** устанавливать строго поверх 100.52 без удаления/сброса, затем минимум 5 холодных запусков с разными первыми треками, 20 переходов, Suggest сразу и после 20+ секунд, NONE/PENDING/REVIEWED, не должно быть ложных ID, скачков, дублирующих POST. Полный диагностический TXT с `A1587_FIRST_*`/`A1_585_STATUS_ARCHIVE` — следующий артефакт проверки. **Runtime PASS пока нет.** База отката 100.52 / 24025680, [owner #52279657577](https://github.com/manufact-test/nomusic/actions/runs/52279657577) (обычный downgrade versionCode не поддерживается).

Полная передача: [A1-587 / 100.53 — private handoff](CELIKOM-A1-587-10053-PRIVATE-UPDATE-EXISTING-HONOR50-HANDOFF-20261228.md).

---

## СРОЧНАЯ ПЕРЕДАЧА — A1-587 / 28.12.2026 — 100.52 HONOR 50: ПЕРВЫЙ ТРЕК И ПРЫГАЮЩАЯ КНОПКА

Полное ТЗ для следующего чата: [A1-587 — диагностика 100.52, P0/P1, тесты, запреты и приватная APK 100.53](CELIKOM-A1-587-10052-HONOR50-FIRST-TRACK-AND-SUGGEST-UI-TZ-20261228.md).

В новом пользовательском TXT CELIKOM-A1-Diagnostics-1798456255419.txt (4 921 строка) первая песня «ТМЛБ (feat. Ямыч)», первый epoch 1 не дошёл до подтверждённого A1-513 status proof/GET; A1-585 архив содержит успешные epochs 2–9, но не 1. A1586_LATE_SIGNED_TO_STATUS не записан; основной лог потерял 833 события, поэтому точный разрыв epoch1 пока не доказан. Для последующих песен в основном журнале 11 started GET, 9 серверных NONE и 2 PENDING, статусы применены. **Не заявлять полный runtime PASS.**

Прыжок UI воспроизводится в коде: NativeCelikomWebPanel NATIVE_JS.checkSuggestionRequest искусственно выставляет contribution.refreshing=true даже verified, и renderCurrentSong скрывает/показывает submit; форма каждый раз принудительно запускает повторный GET, даже после ожидания 20 секунд. Нужно разделить verified visible state и freshness gate для POST, а не просто выключить проверку. Полные P0/P1 и negative tests в ТЗ.

**Разрешено:** следующий чат сразу вносит два узких исправления, гоняет Golden, A1-562, A1-563, owner prebuild, выпускает одну PRIVATE 100.53 / 24025681 UPDATE_EXISTING поверх установленной 100.52, предоставляет прямой подписанный APK, SHA-256, signer, CI. **Запрещено:** менять audio core, ID-A, frozen renderer, POST/Upload, backend, Stable/OTA/Floki, first-install. Не коммитить RAW TXT. 100.52 — база отката. Результат реального HONOR 50 после новой APK остаётся PENDING, пока пользователь не проверит.

---

## АКТУАЛЬНО — 28.12.2026 / A1-586 100.52 PRIVATE APK ГОТОВА, HONOR 50 RUNTIME PENDING

**CELIKOM 100.52 / 24025680 PRIVATE UPDATE_EXISTING** (поверх установленной 100.51 / 24025679, без удаления данных). [Owner Actions #52279657577](https://github.com/manufact-test/nomusic/actions/runs/52279657577) — **validate-private-target-generators SUCCESS** и **build-and-deliver SUCCESS**; source commit `0b134a09ae2894bbc70e81b022212ec202a0a9a1`, build-trigger commit `d627c0bad581d7eb95c33f579af7fc1b46ae199f`. GitHub private artifact ID `18044116881` (`celikom-a1-497-24025680-update-center-owner-test-private`), в архиве ровно один `CELIKOM-A1-497-24025680-UPDATE-CENTER-OWNER-CANDIDATE.apk`; напрямую для владельца извлечён `CELIKOM-A1-586-10052-UPDATE_EXISTING.apk` (не ZIP). APK **72 650 790 байт**, SHA-256 `6c6273de79be461371d3b2040fed4476c4d078b23e0842b4bf640aa69ec899cb`, совпадает с настоящими байтами, `SHA256SUMS.txt` и `BUILD-PROVENANCE.json` (ZIP CRC OK). Постоянный owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с 100.51; `owner_signer_verified=true`, установленный package `pro.celikom.yandex.nativeclonelab`, `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`. Отдельные [A1-562 #52278682478](https://github.com/manufact-test/nomusic/actions/runs/52278682478), [A1-563 #52278682563](https://github.com/manufact-test/nomusic/actions/runs/52278682563) и [prebuild #52278682495](https://github.com/manufact-test/nomusic/actions/runs/52278682495) — **SUCCESS**.

**Что исправлено:** сохранение только слабых ссылок на original Period и derived child MediaItem из существующих read-only callbacks, проверка их exact current Timeline/Source по прежнему замороженному renderer, повторное A1-513 proof только после настоящего A1-562 позднего exact signed positive DataSource read, затем существующий `notifyExactStatusSourceCaptured()` пробуждает строго статусный GET. При недостаточном proof — отказ. **Это не доказывает моментальный статус на первой песне:** в предыдущем HONOR 50 100.51 original TrackFlow появлялся лишь спустя около 76 секунд; тест на устройстве ещё не проведён. **Нет runtime PASS.** Защищённые audio, ID-A, POST/Upload и frozen renderer не менялись.

**Следующее:** установить 100.52 только поверх 100.51, не удалять приложение; проверить первую «Нахуй — Зануда» (в том числе без переключения и после late proof), A→B→A, быстрые переходы, другой аккаунт, затем прислать свежий TXT с `A1586_LATE_SIGNED_TO_STATUS` и `A1_585_STATUS_ARCHIVE`. Старые исходные TXT/скриншот не коммитить. **Stable, OTA, Floki и сайт не тронуты.**

[Исходный A1-586 разбор](CELIKOM-A1-586-10051-HONOR50-ROOT-CAUSE-AND-EVENT-BRIDGE-PLAN-20261228.md).

---

## Актуально 28.12.2026 — A1-586: HONOR 50 100.51 runtime FAIL / установлен первый причинный разрыв

**Читать первой:** [A1-586 — фактический разбор нового HONOR 50 100.51 TXT, первый Source epoch 1, 76-секундная задержка late proof, разрыв signed read→status latch, план без повторения прошлых фиксов](CELIKOM-A1-586-10051-HONOR50-ROOT-CAUSE-AND-EVENT-BRIDGE-PLAN-20261228.md).

Владельцем приложены `CELIKOM-A1-Diagnostics-1798452729463.txt` и `Screenshot_20261228_131110.webp` (НЕ коммитить RAW). Первая «Нахуй — Зануда» показывает «Статус заявки сейчас недоступен», `IDB_PRESENCE_GET=SKIPPED`. На первом setter epoch 1 source+DataSource точные, но signed source Track ID **не подтверждён в первой read**, `TRACK_FLOW_NOT_OBSERVED`; `A1_562_IDB_CURRENT_READ_LATE_PROOF` появился примерно через **76 секунд**, однако отдельный `A1_583_SOURCE_PROOF_CAPTURED` для s1 отсутствует. При возвращении rev10 подтверждён exact ID-B 1944608 и GET PENDING. Основная проблема — **событие late signed proof не доходит до нового strict status proof / wake**, а не сеть. CI 100.51 зелёный, **runtime FAIL**. Следующий шаг **P0 bridge и воспроизведение в тестах**, никаких новых APK, Stable/OTA/Floki или аудио/POST изменений без фикса.

---

## АКТУАЛЬНО — 28.12.2026 / A1-585 100.51 ПРИВАТНАЯ APK СОБРАНА, ЖДЁМ HONOR 50 RUNTIME

- **PRIVATE UPDATE_EXISTING:** CELIKOM **100.51 / versionCode `24025679`**, устанавливать поверх 100.50; НЕ удалять приложение и данные. Это **диагностический кандидат**, не доказанная стабильность первой песни: полная причина отсутствия s1 exact proof на HONOR 50 остаётся открытой.
- **Сборка:** [owner Actions #52270697657](https://github.com/manufact-test/nomusic/actions/runs/52270697657) — validation и build-and-deliver **оба SUCCESS**, source commit `e9fbcd0cd80811d471544322062272eb4e2c13c0`. Private artifact ID **18039994235** `celikom-a1-497-24025679-update-center-owner-test-private`; внутри ровно один `CELIKOM-A1-497-24025679-UPDATE-CENTER-OWNER-CANDIDATE.apk`. Из него для владельца извлечён отдельный `CELIKOM-A1-585-10051-UPDATE_EXISTING.apk` (не ZIP).
- **Проверка фактических байт:** **72 650 790 байт**, SHA-256 `ce45ed00cc6a095ec3130ee2f6f256dbe088f93ec1b620e2911dff94d7e9eb22` — самостоятельно совпал с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json` в private artifact; ZIP/APK CRC без ошибок. Package `pro.celikom.yandex.nativeclonelab`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с 100.50 и проверен штатным `apksigner` в CI.
- **Тесты:** [A1-562 #52271091088](https://github.com/manufact-test/nomusic/actions/runs/52271091088) **SUCCESS**, [A1-563 #52271091098](https://github.com/manufact-test/nomusic/actions/runs/52271091098) **SUCCESS**. Поздние коммиты после owner build изменили только source-only тест на актуальный номер версии, а не Android runtime. Golden audio, ID-A, POST/Upload сохранены.
- **Не публиковать:** Stable/OTA/Floki/сайт, first-install не трогались. На HONOR 50 обязателен реальный тест первой песни и A→B→A/A→B→C, pause/resume, аккаунта, сети и Suggest; после него полный TXT с `A1_585_STATUS_ARCHIVE`. **Runtime PASS НЕ объявлять**.

[История реализации A1-585](CELIKOM-A1-585-P0-P1-FIRST-TRACK-STATUS-IMPLEMENTATION-AND-CI-20261228.md).

---

## АКТУАЛЬНО — 28.12.2026 / A1-585 P0/P1 КОД И ДИАГНОСТИКА, ПОКА БЕЗ 100.51 APK

[A1-585 реализация и CI / текущие ограничения](./CELIKOM-A1-585-P0-P1-FIRST-TRACK-STATUS-IMPLEMENTATION-AND-CI-20261228.md). Source-only read-only фикс в `main` (последний код-коммит `1def236aff41f1c97bebc6a176150878e37bb1be`): защита A(без proof)→B(точный proof) от старой MediaSession, независимый журнал первых Source/selected/A1-513 отказов, регрессии. Корневую причину отсутствия s1 proof на HONOR 50 **не установили** (499 событий потеряно), event-driven completion не подтверждён. `NativeCelikomBackgroundPresence` возвращён к защищённому SHA. Owner prebuild [52269271684](https://github.com/manufact-test/nomusic/actions/runs/52269271684) SUCCESS, **build SKIPPED**; отдельные A1-562 [52269271756](https://github.com/manufact-test/nomusic/actions/runs/52269271756) / A1-563 [52269271668](https://github.com/manufact-test/nomusic/actions/runs/52269271668) запущены без заявления PASS. **Нет новой APK; 100.50 / 24025678 по-прежнему последняя приватная.** Stable/OTA/Floki и аудио запрещено трогать.

---

## АКТУАЛЬНО — 28.12.2026 / A1-585: HONOR 50 100.50 ЧАСТИЧНО РАБОТАЕТ; НОВОЕ ТЗ ДЛЯ ПЕРВОЙ ПЕСНИ И ПЕРЕХОДОВ

**Первая точка входа для следующего чата:** [A1-585 ПОЛНОЕ ТЗ — source proof s1, переходы, диагностика, тесты, 100.51 private](./CELIKOM-A1-585-10050-FIRST-TRACK-TRANSITION-IDB-FORENSICS-AND-IMPLEMENTATION-TZ-20261228.md). Читать затем [A1-584 100.50 handoff](CELIKOM-A1-584-10050-EXACT-IDB-SUGGEST-STATUS-HONOR50-HANDOFF-20261228.md), standard release procedure и ledger.

- **НОВАЯ диагностика HONOR 50:** `CELIKOM-A1-Diagnostics-1798449894661.txt`, скриншот `Screenshot_20261228_122413.webp`. Первая «Нахуй — Зануда» показала «Статус заявки сейчас недоступен», возвращение к ней уже получило VERIFIED `PENDING`. В видимых данных 12 status GET STARTED / 12 server responses accepted/stored (10 NONE + 2 PENDING), 30 SKIPPED = 15 отсутствие exact proof/session + 15 нормальный fresh/in-flight, 7 уникальных captured source generations s2–s8, **для s1 ни в live, ни в критическом архиве capture не видно**. Есть пропуск 499 событий — не придумывать проценты. Именно первая песня и переходные окна — текущая задача.
- **НЕ ПОВТОРЯТЬ 100.49:** A1-584 уже устранила обязательный `publisherTrackId` для GET, восстановила WebView completion и fence A→B→A/A→B→C. Для rev3–8 подтверждены правильные GET и UI. Нужно установить почему s1 не получает A1-513 current Source status proof, добавить точную причинную диагностику, событийный first-song readiness и tests `first unproven → next source exact`, не ослабляя безопасность.
- **Только ТЗ/передача на этом этапе**: код и APK НЕ менялись. Следующий чат реализует A1-585 и после полного CI может собрать новую **приватную** 100.51 / 24025679 UPDATE_EXISTING поверх 100.50. Никакого Stable/OTA/Floki. Запрет на Golden audio, ID-A, protected POST/Upload, FileInfo, другие платформы, backend.
- `manufact-test/nomusic`, `main`; стабильная предыдущая приватная APK — **100.50 / 24025678**, build [52262689695](https://github.com/manufact-test/nomusic/actions/runs/52262689695), artifact `18035069717`. **100.50 runtime стабильность НЕ подтверждена.** Новую raw-диагностику не коммитить: в текущей беседе пользователя приложены TXT и скриншот.

---

## АКТУАЛЬНО — 28.12.2026 / A1-584: ПРИВАТНАЯ CELIKOM 100.50 / 24025678 СОБРАНА, ЖДЁМ HONOR 50 RUNTIME

**Читать первой:** [A1-584 handoff, новая диагностика, ошибки 100.49, полный цикл 100.50](CELIKOM-A1-584-10050-EXACT-IDB-SUGGEST-STATUS-HONOR50-HANDOFF-20261228.md). Затем историческое [A1-583 ТЗ](CELIKOM-A1-583-10048-RUNTIME-FORENSICS-AND-IDB-STABILITY-TZ-20261228.md), standard release procedure и ledger.

- **100.49 / 24025677 ПРОВАЛИЛАСЬ на HONOR 50:** `CELIKOM-A1-Diagnostics-1798447535393.txt`: 11 уникальных exact ID-B Source proofs, 0 Session status joins, 53 пропущенных GET, вечная надпись в Suggest. Known «Нахуй — Зануда» exact ID-B `1944608` найден, но status GET был заблокирован лишней обязательной проверкой `publisherTrackId`.
- **100.50 / 24025678 PRIVATE UPDATE_EXISTING поверх 100.49**: exact current original Source ID-B становится source-only разрешением для status GET (MediaSession revision — только барьер против неверного трека), A→B→A и A→B→C safe, no-proof WebView spinner завершает ожидание; защищённые POST/Upload, ID-A, audio неизменны. Source commit `1bf9e499a47faf619903cdfe76702558e84cb09a`, APK build commit `557182820c2927584930c278f23444dfc8d95f53`, [owner run 52262689695 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52262689695), private artifact ID **18035069717**, один прямой APK `CELIKOM-A1-584-10050-UPDATE_EXISTING.apk` передан владельцу (не ZIP). Bytes 72 646 694, SHA-256 `f07b1d81aff91a607b8d43baef1ed022229e6e8da0d49873d9f45e09035917aa`, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с 100.49. 
- [A1-563 full source/JVM/JS SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52261973500), [A1-562 source/JVM SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52260988162), [prebuild PASS](https://github.com/manufact-test/nomusic/actions/runs/52261973489). **HONOR 50 100.50 runtime НЕ ПРОВЕРЕН** — нельзя заявлять решение без нового TXT и экрана.
- **Следующее:** владелец ставит 100.50 только поверх 100.49; проверяет первую песню, «Нахуй», A→B→A/быстрые A→B→C, без VPN и с VPN, pending/reviewed/none и безопасную отправку; прикладывает диагностический TXT. Никаких публичных Stable/OTA, backend/API/админки, Windows, Chrome, Floki/сайта, Golden audio.

---

## АКТУАЛЬНО — 28.12.2026 / A1-583: ПРИВАТНАЯ CELIKOM 100.49 / 24025677 СОБРАНА, ЖДЁМ HONOR 50 RUNTIME

**Читать первой:** [A1-583 итоговый handoff](CELIKOM-A1-583-10049-SOURCE-FIRST-IDB-HONOR50-HANDOFF-20261228.md), затем [A1-583 полное ТЗ](CELIKOM-A1-583-10048-RUNTIME-FORENSICS-AND-IDB-STABILITY-TZ-20261228.md), release procedure и ledger.

- `manufact-test/nomusic`, `main`, source APK `192d40521347fd55d9a5c38e8c907ca3fd6f8abd`; [owner-only 52256950465 — оба job SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52256950465), artifact **18035200719**. Приватная **100.49 / 24025677**, UPDATE_EXISTING поверх установленной 100.48; APK **72 646 694 байта**, SHA-256 `ca098e95987b4516dfaabb812d7e7656ddb7bdbed84b325cc682ca475e0a4cf2`, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` совпадает с 100.48. Один прямой APK уже передан владельцу в текущем чате (не ZIP).
- **Источник ошибки 100.48:** 84 source→Session неверных/отсутствующих exact ID-B и 84 пропущенных GET, stale revision, потеря verified status. A1-583 реализовал source-first delayed join, verified same-source status retention, bounded retries и 30-переходный ring. ID-A, Golden audio, строгие POST/Upload защищены.
- [A1-563 source/JVM/JS SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52255957227); [A1-562 source/GOLDEN/JVM SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52256669224). Owner validation+APK packaging PASS. **HONOR 50 реальный runtime ещё НЕ TESTED**; не заявлять устранение проблемы без новой диагностики.
- **Следующее действие:** владелец устанавливает только поверх 100.48 и тестирует первую песню, A→B→A/быстрые переключения, pending/reviewed/none, без VPN и с VPN. Получить новый полный TXT, разобрать Source→Session переходы и GET vs SKIPPED. До этого НЕ выпускать новую APK/Stable/OTA. Backend, Windows, Chrome, Floki, сайт, аудиоядро не трогать.

---

## АКТУАЛЬНО — 28.12.2026 / A1-583: 100.48 HONOR 50 RUNTIME FAIL — ПОЛНОЕ ТЗ НА СТАБИЛИЗАЦИЮ ID-B / SUGGEST

**ОБЯЗАТЕЛЬНО ПЕРВОЙ ПРОЧИТАТЬ:** [A1-583 подробный анализ и техническое задание](CELIKOM-A1-583-10048-RUNTIME-FORENSICS-AND-IDB-STABILITY-TZ-20261228.md). Это **основной план действий**, не просто handoff. Далее [A1-582 предыдущая сборка](CELIKOM-A1-582-10048-SUGGEST-IDB-READ-HONOR50-HANDOFF-20261228.md), `TRACK-CONTRIBUTION-STATE.md`, release procedure.

- Приватная owner-signed 100.48 (`24025676`, source `821c6f82883c7c4dff181d235f7c4bdf2ef8c947`) собирается и устанавливается, **но на HONOR 50 не принимается**: статус Suggest/зелёная кнопка нестабильны без VPN. Входной TXT: `CELIKOM-A1-Diagnostics-1798444287129.txt` (28.12.2026), 4 446 строк. Сырой TXT в GitHub не коммитили.
- **84 пары `NO_EXACT_IDB_PROOF` → `GET=SKIPPED/CURRENT_IDB_NULL`**, лишь 8 `GET STARTED`; при этом отдельные `NONE/PENDING` сервером подтверждены. `A1_513` ID-B **следующей песни** предшествует публикации MediaSession: «Бикса» при snapshot «Силикон» (рев.3), «ВАТА» при snapshot «Бикса» (рев.4), «Не мани меня небо» при snapshot «ВАТА» (рев.5). A1-582 latch ошибочно принимает текущую старую snapshot/revision. `NativeTrackContributionPresence.observe(null)` способен убрать verified status при временной недоступности proof. Лог имеет gap 719 событий.
- ТЗ: воспроизвести рассинхронизацию тестом, создать **source-first read-only ID-B proof coordinator с отсроченной доказанной привязкой к MediaSession** (не по title, mediaId, TTL), развести transient unknown и true song/account switch, сохранить корректный verified GET статус без мерцания, event-driven bounded retries, невмешательство в POST/Upload и audio, улучшенная малошумная диагностика. Test A→B→A, first song, rapid switches, account, VPN.
- **НЕ ТРОГАТЬ** ID-A, `NativeCurrentSong`, `NativeWindowSongPresence`, аудио/Golden/ExoPlayer/DataSource/PCM, original playback/preload, защиту A1-512/A1-513/A1-562/A1-571, POST proof, backend/admin, публичный Stable/OTA, Windows/Chrome/Floki. При неизвестном ID-B — fail-closed, никогда подставлять MediaSession ID.
- Следующий чат **самостоятельно по ТЗ** вносит узкие правки в `main`, проходит Golden/source-only/JVM/JS/status CI, собирает **одну приватную owner-signed UPDATE_EXISTING APK** с монотонной версией (предварительно 100.49 / 24025677; проверить, свободна ли), сверяет SHA256 и сертификат и передаёт **прямой APK**, не архив. Обновляет docs и ждёт runtime TXT. Никаких обещаний «уже работает» без HONOR 50.

---

## АКТУАЛЬНО — 28.12.2026 / A1-582: приватная CELIKOM 100.48 / 24025676 СОБРАНА, ждём HONOR 50 диагностику

**Читать первой:** [A1-582 handoff](CELIKOM-A1-582-10048-SUGGEST-IDB-READ-HONOR50-HANDOFF-20261228.md), затем A1-581 и документацию `TRACK-CONTRIBUTION-STATE.md`.

- Репозиторий `manufact-test/nomusic`, ветка `main`; **source APK** `821c6f82883c7c4dff181d235f7c4bdf2ef8c947`. [Owner-only run 52247195456 — оба job SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52247195456), artifact **18031271503**. APK `CELIKOM-A1-497-24025676-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72 642 598 байт**, SHA-256 **`681b2dfe52d15362eb3803150c052192298d54318ca3c3d64a7ad101dbe8f839`**; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` без изменений.
- Устанавливать строго **UPDATE_EXISTING поверх 100.47**, не очищая данные; product release/first install=false. **Public Stable 100.31 / 24025659**, OTA и Floki не тронуты.
- Свежая 100.47 диагностика `CELIKOM-A1-Diagnostics-1798441833204.txt`: 58 `NO_EXACT_IDB_PROOF`, 58 `GET=SKIPPED/CURRENT_IDB_NULL` — отсюда всеобщее вечное ожидание. Приложение не доходило до серверной проверки.
- A1-582 отделяет статусный **GET** от строгой ID-B проверки **POST**: сохраняет exact A1-513 renderer-time status-only ID, перепроверяет тот же live source/song/account. Кнопки и POST/Upload по-прежнему требуют строгих доказательств, обход ID-A/ID-B запрещён. При отсутствии доказательства вместо вечного «Проверяем…» показывается недоступность статуса.
- Предсборочные проверки, A1-562, A1-563, компиляция и APK workflow — SUCCESS. **HONOR 50 runtime не проверен**: ни GET для всех песен, ни успешность Suggest POST пока не доказаны.
- Следующий шаг: получить новый полный TXT от владельца с 100.48; **до диагностики новых правок и APK нет**. Сохранять отдельными задачи про исчезновение своей отметки и первую песню.

---

## АКТУАЛЬНО — 28.12.2026 / A1-581: приватная CELIKOM 100.47 / 24025675 СОБРАНА, ожидаем HONOR 50

**Читать первой:** [A1-581 runtime handoff](CELIKOM-A1-581-10047-SUGGEST-READ-STABILITY-HONOR50-HANDOFF-20261228.md), затем A1-580/579 и API `TRACK-CONTRIBUTION-STATE.md`.

- `manufact-test/nomusic`, `main`. Source APK `c0bf7e13e9cb76592fee2ff77838eae9e09d1f12`. Owner-only [Actions 52183318568 — оба job SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52183318568). Artifact **18005566585**; APK `CELIKOM-A1-497-24025675-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72 638 502 байта**, SHA-256 `8393386ef52714180b637f586bfb2594271b2d78f29b5e3d9aec26f6e892cbb8`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Только приватная UPDATE_EXISTING поверх 100.46**, без удаления приложения и очистки данных. `first_install_authorized=false`, `product_release=false`. Public Stable **100.31 / 24025659** без изменений.
- 100.46 HONOR 50 diagnostics: серверные GET успешны при полном ID-B proof (8 ответов: 4 NONE, 4 PENDING); нестабильность вызвана отсутствием доказанного current ID-B после части переключений и ненужным уничтожением проверенного статуса на открытии Suggest.
- A1-581: read-only открытие больше не вызывает `invalidatePending()`, прежний verified status удерживается на ту же песню при новом GET; unknown ID-B показывает ожидание без ложной красной ошибки. POST разрешён только по свежему подтверждённому NONE/NONE, без обхода ID-B/ID-A. Старые инвалидации после POST/Upload сохранены, защищённый ID-B resolver и аудиоядро не менялись.
- Оба job APK PASS; A1-562 и A1-563 source-only PASS. **HONOR 50 runtime/звук ещё НЕ TESTED**. На некоторых песнях exact ID-B может остаться недоступным; нельзя считать полное исправление подтверждённым. Утром владелец отправит новую диагностику 100.47; до неё новые изменения не вносить.
- Следующие отдельные вопросы: (1) исчезновение собственной отметки после отправки/альбома; (2) последней — первая песня висит на «Проверяем…». Не смешивать.

---

# CELIKOM — ПЕРЕДАЧА В СЛЕДУЮЩИЙ ЧАТ / 28.12.2026

## АКТУАЛЬНО: A1-580 — приватная APK 100.46 / 24025674 готова, ждём HONOR 50 диагностику

**Читать в первую очередь:** [A1-580 handoff](CELIKOM-A1-580-10046-SUGGEST-SERVER-STATUS-HONOR50-HANDOFF-20261228.md), затем [A1-579](CELIKOM-A1-579-10045-HONOR50-RUNTIME-VALIDATION-HANDOFF-20261227.md), A1-576–578, [версионный/rollback ledger](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md), [процедуру релизов](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md), `docs/api/TRACK-CONTRIBUTION-STATE.md`.

- Репозиторий `manufact-test/nomusic`; только `main`. **Source HEAD готовой APK**: `fcf0963ad7cf17fb9a8fe093c11eca23ad4ff11e`. Текущий `main` после документационного коммита может быть новее; проверять HEAD заново. Не собирать новую APK.
- Владелец получил **CELIKOM 100.46 / 24025674** для установки поверх 100.45 на HONOR 50. Режим строго `UPDATE_EXISTING`; ни удаления приложения, ни очистки данных.
- APK `CELIKOM-A1-497-24025674-UPDATE-CENTER-OWNER-CANDIDATE.apk`: **72 638 502 bytes**, SHA-256 `f08582f1990d921bd506fe7d2146183c5f4ce73f7fbe7b185c762d133fb968ca`; подпись владельца без изменений. Owner-only Actions [52178613556 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52178613556), artifact ID `18004256040`. Оба job SUCCESS.
- Публичная Stable **100.31 / 24025659** не менялась. Ни OTA, ни FlokiNET, ни сайт, ни публичная публикация не затронуты.
- **Что проверяем сейчас:** A1-580 read-only Suggest — форма должна обнаруживать уже существующую на сервере заявку даже без локального receipt и показывать «Предложение уже на проверке» (или «Предложение рассмотрено») без повторного POST. Старая диагностика `CELIKOM-A1-Diagnostics-1798405008942.txt` и скриншот `Screenshot_20261227_235642.webp` относились к песне **«Нахуй — Зануда»**; наличие A1-513 `idb_id=1944608` само по себе **не доказывает полноценный current ID-B proof**. В старом TXT не видно связанного GET/status-пути, поэтому первая точка отказа для этого трека не подтверждена.
- **Что внесли:** диагностика по всей цепочке `SUGGEST_PRESENCE_FORM → IDB_PRESENCE_REFRESH → IDB_PRESENCE_ID_RESOLVE → IDB_PRESENCE_GET → IDB_PRESENCE_PROVIDER → IDB_PRESENCE_RESPONSE → IDB_PRESENCE_IDENTITY_CHECK → IDB_PRESENCE_STORE → IDB_PRESENCE_WEBVIEW_PAYLOAD`. Дополнительно исправлена нормализация успешного GET `error=""` → `null` через узкий `NativeCustomerStatusError`. ID-B proof resolver, ID-A gates и GOLDEN не ослаблялись. CI и сборка успешны, **runtime на HONOR 50 ещё НЕ подтверждён**.
- **Твоя задача в следующем чате:** ознакомиться с указанными файлами и контекстом, затем **ждать от владельца свежую полную диагностику 100.46**. Пока диагностики нет — ничего не чинить, не коммитить, не запускать APK, не предлагать неподтверждённое решение. После получения диагностических данных установить первый фактический сбой по ревизии песни, GET и request_status; отдельно назвать непроверенные переходы. Для обнаружения pending/reviewed POST должен быть **0**.
- **СТРОГО НЕ ТРОГАТЬ:** ID-A detection/binding/action gates (`publisherForAction`, `matchesPublisherForAction`, `canSuggestWindow`), ID-B resolver/proof latch/Source/Period/DataSource/current-account gates/точный ID-B перед POST, GOLDEN audio/ExoPlayer/Media3/decoder/PCM/AudioTrack/queue, Upload implementation, backend/API/БД/admin, auth, Windows/Chrome extension, OTA/Update Center, FlokiNET/сайт, signer/secrets/keys, Stable и fresh-install. Никаких дополнительных улучшений и объединения задач.
- **Очередность:** после завершения server-existing-state — отдельным ДЗ исчезновение собственной отметки после отправки/перехода в альбом; **самой последней** — первая песня при запуске, зависающая на «Проверяем…».
- Работа по маленьким ДЗ: диагностический чат анализирует TXT и выдаёт конкретное ДЗ; разработка выполняет только его и возвращает один полный отчёт; APK только после отдельного разрешения владельца.

---

## Исторические передачи и контекст предыдущих циклов


**Сначала прочитать:** [A1-574 Suggest POST / per-song gate handoff](CELIKOM-A1-574-SUGGEST-POST-RESPONSE-AND-SONG-SCOPED-GATE-20261227.md), затем [A1-573 runtime handoff](CELIKOM-A1-573-SUGGEST-RECEIPT-UI-PERSISTENCE-20261227.md), [A1-572 runtime handoff](CELIKOM-A1-572-10040-HONOR50-RUNTIME-VALIDATION-HANDOFF-20261227.md), исторический [A1-571 handoff](CELIKOM-A1-571-10040-ADMIN-SUBMISSION-TRANSIENT-IDB-PROOF-HANDOFF-20261227.md). Единственная рабочая ветка — `main`.

- Текущий Android source HEAD пакета: `b7e363ecb0dcb4633edbf7b39f6de389173071bc`. A1-574 source fix: `542b31cb06b73cbc1b4111e9dfaadfc83599511f`.
- HONOR 50 диагностика A1-573 выявила четыре проблемы Suggest: общий busy silently dropped следующие песни; клиент игнорировал server `duplicate/track_state` и показывал ложный success; лишний CTA badge дублировал карточку; первая операция могла закончиться `STALE_IDENTITY`, если песня менялась до ID-B proof.
- A1-574 исправляет Suggest-only flow: per-song `SuggestionRequestGate`; новая песня supersedes старый in-flight request; stale callback не затрагивает новую песню; Android разбирает фактический POST response и различает новую заявку / duplicate / pending / reviewed / approved; отдельный CTA badge скрыт additive CSS.
- Исходные HTML/CSS/JS WebPanel сохранены; `requestStatus` остаётся display-only, не используется как action gate. ID-A gates и ID-B proof criteria не ослаблялись.
- Приватная owner-signed APK **100.41 / versionCode 24025669** собрана: [workflow run 52117897719 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52117897719), artifact ID `17979168775`. APK `CELIKOM-A1-497-24025669-UPDATE-CENTER-OWNER-CANDIDATE.apk`, размер **72,630,310 bytes**, SHA-256 `8e544d8fb099eb31c5c5f90c17896b1872214912935901ba94a4573bf04845c5`. Owner signer verified: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Режим строго `UPDATE_EXISTING` поверх 100.40; `first_install_authorized=false`, `product_release=false`. Не удалять приложение и не очищать данные. Public Stable остаётся **100.31 / 24025659**. Stable/OTA/Floki/сайт/публичный каталог не менялись.
- CI: A1-506 [52114182638 PASS](https://github.com/manufact-test/nomusic/actions/runs/52114182638); A1-562 [52116918437 PASS](https://github.com/manufact-test/nomusic/actions/runs/52116918437); A1-563 [52117493151 PASS](https://github.com/manufact-test/nomusic/actions/runs/52117493151); owner-private build [52117897719 PASS](https://github.com/manufact-test/nomusic/actions/runs/52117897719). APK hash and all four bundle checksums independently verified.
- Вложенный module APK внутри host APK проверен: `classes4.dex` содержит `SuggestionRequestGate`, `TrackRequestResponse`, `track_request_submitted`, `track_pending`, `track_already_approved`. Значит A1-574 код реально включён в пакет.
- Внимание к provenance: поле `song_status_open_item` перечисляет A1-574, но массив `combined_changes` в созданном `BUILD-PROVENANCE.json` остановился на A1-573. Это пропуск описательной строки, не бинарного кода: source commit пакета — b7e3..., а DEX-маркеры A1-574 проверены. Workflow summary исправлен для будущих сборок; текущий APK не перепаковывался.
- **Runtime на HONOR 50, звук и Suggest после установки ещё NOT TESTED.** Следующий шаг — владелец вручную устанавливает APK поверх 100.40, проверяет четыре сценария A1-574 и присылает полный diagnostic TXT. Upload проверить отдельно.
- **Строгие запреты:** ID-A detection/binding/action gates; ID-B proof latch/resolver criteria; GOLDEN audio core/ExoPlayer/Media3/Source/Period/DataSource/FileInfo/Decoder/PCM/AudioTrack; backend/API/DB/admin; Upload; Windows; extension; сайт/Floki; OTA/Update Center; signer/secrets/keys.


# ИСТОРИЯ — 27.12.2026 / A1-573: ПРИВАТНАЯ APK 100.40 СОБРАНА (SUPERSEDED BY A1-574 / 100.41)

**Сначала прочитать:** [A1-573 runtime и source handoff](CELIKOM-A1-573-SUGGEST-RECEIPT-UI-PERSISTENCE-20261227.md), затем [A1-572 runtime handoff](CELIKOM-A1-572-10040-HONOR50-RUNTIME-VALIDATION-HANDOFF-20261227.md), исторический [A1-571 handoff](CELIKOM-A1-571-10040-ADMIN-SUBMISSION-TRANSIENT-IDB-PROOF-HANDOFF-20261227.md) и Android version/rollback ledger. Единственная рабочая ветка — `main`.

- A1-573 source fix: `ecbd23719a4909890422b22566a3af5cc391d638`. Server-confirmed Suggest receipt сохраняется в private SharedPreferences, scoped по account session + ID-A; UI восстанавливает карточку после закрытия/повторного открытия WebView. Receipt очищается после server `requestStatus=reviewed`. ID-A gates и ID-B proof criteria не менялись.
- Типографика исправлена: неразрывный пробел между «на» и «рассмотрение/рассмотрении».
- Приватная owner-signed сборка выполнена: workflow run `52107876621` — **SUCCESS**, оба job завершились успешно. Сборка сделана из Android source snapshot `f54d4de199b33689e468b4979d4b5f582b2914a3`.
- APK: `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025668`; install mode `UPDATE_EXISTING`; размер 72,630,310 bytes.
- APK SHA-256: `55b4a1b0192f7cb752753da071c3481defc0ccf62674701aa994b73524ae01ef`. Owner signer проверен: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- GitHub Actions artifact: `celikom-a1-497-24025668-update-center-owner-test-private`, artifact ID `17976465006`; [workflow run](https://github.com/manufact-test/nomusic/actions/runs/52107876621). APK и полный ZIP переданы владельцу в чат.
- Build/package/provenance checks: source-scope gate PASS; Android module build PASS; current-song/ID-A/ID-B/UI regression gates PASS; account/signing/static gates PASS; final signed helper+DEX/source provenance PASS; APK signer and archive integrity PASS; artifact upload PASS.
- Это **package-only private build**, не runtime acceptance: Redroid guest и HONOR 50 на этой сборке не запускались. Не заявлять, что A1-573 уже проверен на телефоне.
- Public Stable остаётся **100.31 / 24025659**. Публичная публикация, OTA, Floki и first-install не выполнялись. Устанавливать поверх существующей CELIKOM 100.40, не удалять приложение и не очищать данные.
- A1-563 auxiliary source-only run `52107876642` выявил устаревшую проверку текста workflow (`A1-571 100.40`) после переименования workflow в A1-573. Добавлен совместимый legacy anchor; повторная проверка ожидается.
- Следующий шаг: установить APK на HONOR 50 и проверить успешную отправку Suggest, сохранение карточки после закрытия/повторного открытия, изоляцию другой песни/account и очистку после admin review. Upload проверить отдельно; затем прислать диагностический TXT.
- **Строгие запреты:** ID-A detection/binding/action gates; GOLDEN audio core и ExoPlayer/Media3/Source/Period/DataSource/FileInfo/Decoder/PCM/AudioTrack; backend/API/БД/admin; Windows; Chrome Extension; сайт/FlokiNET; OTA/Update Center; подписи, сертификаты, secrets и ключи.

---

# ИСТОРИЯ — 27.12.2026 / A1-572: ПРИВАТНАЯ 100.40 ГОТОВА, ЖДЁМ НОВУЮ HONOR 50 ДИАГНОСТИКУ

**Сначала прочитать:** [A1-572 runtime handoff](CELIKOM-A1-572-10040-HONOR50-RUNTIME-VALIDATION-HANDOFF-20261227.md), затем Android version/rollback ledger и исторический [A1-571 handoff](CELIKOM-A1-571-10040-ADMIN-SUBMISSION-TRANSIENT-IDB-PROOF-HANDOFF-20261227.md). Единственная рабочая ветка — `main`.

- A1-571 HONOR 50 диагностика: точный ID-B `114056472` существовал, но proof latch сравнивал owner SLOT_B holder с renderer Period. `ADMIN_IDB_RESOLUTION` завершился `STALE_IDENTITY`, POST не достигнут.
- A1-572 исправляет holder/renderer binding и убирает отдельную плашку «Проверяем публичный ID песни…». Кнопка показывает «Отправляем…»; карточка «Предложение отправлено» появляется только после серверного `track_request_submitted`.
- Приватная APK 100.40 / `24025668` собрана: [run 52102718436 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52102718436), artifact `17972984096`. APK SHA-256 `4ee7dc209f259e08b4d6e7734b9695e5b51a19453362a3b6bdcd70a9b7c2c1ee`; owner signer verified; `UPDATE_EXISTING`.
- CI/source/JVM/Android compile/package/signature checks — PASS. Но `native_runtime_tested=false`, `audio_tested=false`: реальный runtime на HONOR 50 ещё не подтверждён.
- **Текущая задача:** владелец будет передавать в этот чат свежую диагностику и новые правки. Сначала изучить handoff и подтвердить контекст, затем **ждать**. Не начинать новые изменения вслепую. Когда диагностика придёт — анализировать именно её, подтвердить реальный POST и UI result; Suggest и Upload проверять отдельно.
- **Ничего не трогать:** ID-A/action gates и stale protections; GOLDEN audio core/ExoPlayer/Media3/Source/Period/DataSource/FileInfo/Decoder/PCM/AudioTrack; backend/API/БД/admin; Windows; extension; сайт; Floki; OTA/Update Center; signer/secrets.
- Public Stable остаётся **100.31 / 24025659**. Не выпускать новую APK/versionCode, не запускать first-install, OTA, Stable, Floki, production или публичную публикацию без нового прямого указания владельца. Текущая A1-572 APK — только приватная проверка `UPDATE_EXISTING`.
- При входе обязательно получить фактический HEAD `main`. Ничего не коммитить до свежей диагностики и согласованной конкретной правки.

---

# ИСТОРИЯ — A1-571: ПРИВАТНАЯ APK 100.40 ПЕРЕСОБРАНА ДО HONOR 50 RUNTIME TEST

**Первым прочитать:** [A1-571 handoff](CELIKOM-A1-571-10040-ADMIN-SUBMISSION-TRANSIENT-IDB-PROOF-HANDOFF-20261227.md). Единственная рабочая ветка — `main`.

- **Выдана приватная пересборка:** CELIKOM 100.40 / `versionCode=24025668`, `UPDATE_EXISTING`, пакет `pro.celikom.yandex.nativeclonelab`.
- **APK:** `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk` находится в приватном Actions artifact [17972272453](https://github.com/manufact-test/nomusic/actions/runs/52098931334/artifacts/17972272453). SHA-256 `1868b02cbc483d45599b4d013fdd512d3ebbf1ec88a7579690a7d7afcbd707cc`, размер 72 630 310 байт.
- **Owner-private CI:** [run 52098931334 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52098931334), artifact `17972272453`. APK собрана из source snapshot `7486c9365537e888e5ae88d5f229dfc94428225b`, постоянный signer сохранён.
- Full-diff/prebuild, GOLDEN audio-core, module build, ID-A/WebPanel/ID-B regressions, account-specific gates, pure-Java tests, package/signature/provenance — PASS.
- **Runtime ещё не подтверждён:** `native_runtime_tested=false`, `audio_tested=false`. Не считать Suggest/Upload исправленными на телефоне до свежей диагностики HONOR 50.
- **Установка:** поверх уже установленной CELIKOM 100.40; не удалять приложение и не очищать данные. Проверить предложение песни и загрузку версии, затем прислать diagnostic TXT.
- **Публичная Stable остаётся 100.31 / 24025659.** Не запускать OTA, Stable, Floki, сайт или публичную публикацию. First-install запрещён.

---
# ИСТОРИЯ — A1-571 SOURCE-ONLY HANDOFF ДО ОТДЕЛЬНОЙ АВТОРИЗАЦИИ ПРИВАТНОЙ APK

**Первым прочитать:** [CELIKOM A1-571 — 100.40 transient ID-B proof / Suggest-Upload handoff](CELIKOM-A1-571-10040-ADMIN-SUBMISSION-TRANSIENT-IDB-PROOF-HANDOFF-20261227.md). Единственная рабочая ветка — `main`. Перед любым действием получить фактический HEAD.

- **Последняя частная APK на HONOR 50:** 100.40 / `24025668`, `UPDATE_EXISTING`; публичная Stable остаётся 100.31 / `24025659`.
- **Последняя диагностика:** `CELIKOM-A1-Diagnostics-1798365844918.txt`, build marker `V24025668`. Это TXT, не скриншот. Не возвращаться к старым изображениям и не повторять прежний разбор первой песни 100.38.
- **Главный факт:** точный ID-B `143534969` для «А мы на любовь гадали» — Татем — доказан A1-512/A1-513, но selected MediaItem после exact события исчезает через 2 мс. Два старых admin resolver запуска завершаются `STALE_IDENTITY` из-за смены закреплённого revision; третий запуск ещё ожидал при экспорте. Успешного POST нет.
- **Главная задача:** исправить только consumer/lifetime уже точного ID-B proof для Android Suggest/Upload и дать пользователю видимую реакцию во время ожидания. Проверить 45s/250ms wait против внутреннего 1000ms retry, повторную проверку того же MediaItem и `isCurrentContributionSubmission`.
- **ID-A не трогать:** не ослаблять `NativeCurrentSong`/revision, `publisherTrackId`, `songState.same`, `publisherForAction`, `matchesPublisherForAction`, `canSuggestWindow`, `canUploadWindow` и action gates. Если ID-A pin сменился или отсутствует — отменить POST, показать причину, разблокировать кнопку. Не использовать ID-B как замену ID-A.
- **Не трогать аудио:** GOLDEN 24025620, ExoPlayer/Media3, Source/Period/DataSource, FileInfo strict flow, Cipher/Decoder/PCM/AudioTrack, routing, Start/Stop, очередь и «Моя волна». Не добавлять новые audio/player hooks.
- **Не трогать остальное:** backend/API/DB/admin, Windows, extension, сайт, Floki, OTA/Update Center, signer/secrets, A1-514. Только Android submission proof consumer + UI feedback + tests.
- **На момент этого handoff:** была разрешена только source-only правка. Позднее владелец отдельно разрешил приватную пересборку 100.40; актуальный APK и дальнейшие действия указаны в верхнем блоке. Stable/OTA/Floki/publication по-прежнему запрещены.

---

# ИСТОРИЯ — A1-570 / ПРИВАТНАЯ APK 100.40 ВЫДАНА (SUPERSEDED BY A1-571)

**Первым прочитать:** [CELIKOM A1-569/A1-570 — ID-B bounded wait и выпуск 100.40](CELIKOM-A1-569-BOUNDED-IDB-ADMIN-SUBMISSION-WAIT-20261227.md). Единственная рабочая ветка — `main`. APK собрана из source snapshot `ac9da03c10f09fc7744e786f3b81a4c547c46dc9`; текущий docs-only HEAD может быть новее — перед новой работой перепроверить `main`.

- **Выданный файл:** `CELIKOM-A1-497-24025668-UPDATE-CENTER-OWNER-CANDIDATE.apk`; внутренняя версия **100.40**, Android `versionCode=24025668`, исходный Yandex `versionName=2025.10.4 #120.1gpr`.
- **Подписанный private build:** [run 52090138650 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52090138650), artifact `17968742477`. Размер **72 626 214 байт**; SHA-256 `e44e04465947f4a321f71258d11a2823eea16a59b7674971af625a0e5e3dbf77`. Package `pro.celikom.yandex.nativeclonelab`; постоянный owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Режим строго `UPDATE_EXISTING`; `first_install_authorized=false`, `product_release=false`. Stable **100.31 / 24025659** не менялась. Нет OTA, Floki или публичной публикации.
- Source-only A1-562 [52089437528 PASS](https://github.com/manufact-test/nomusic/actions/runs/52089437528), A1-563 source/JVM [52089437504 PASS](https://github.com/manufact-test/nomusic/actions/runs/52089437504), private prebuild [52089437524 PASS](https://github.com/manufact-test/nomusic/actions/runs/52089437524). Build provenance и exact-scope proof прошли.
- **Runtime на телефоне не проверялся:** `native_runtime_tested=false`, `audio_tested=false`; сборка была package-only, без emulator runtime. Не считать исправление подтверждённым до диагностики HONOR 50.
- **Следующий шаг владельца:** установить 100.40 вручную поверх уже установленной CELIKOM 100.39, не удаляя приложение и не очищая данные. Проверить обычное воспроизведение, отправку предложения, информационные статусы и загрузку версии; затем прислать свежий diagnostic TXT.
- До разбора TXT ничего нового не собирать. Не трогать ID-A/action gates, аудиоядро/GOLDEN, FileInfo, backend/API/БД/admin, Windows, extension и OTA.


---

# ИСТОРИЯ — A1-568 / 100.39: ПРЕДЫДУЩИЙ HANDOFF, SUPERSEDED BY A1-570

A1-568 фиксировал ожидание диагностики 100.39 до отдельного разрешения на новую APK. Позднее владелец явно разрешил выпуск 100.40; приватная 100.40 / 24025668 уже собрана и выдана по A1-570. Текущие действия и запреты смотреть только в верхнем актуальном блоке и A1-569/A1-570 handoff.

---

# ИСТОРИЯ — A1-567 / 100.39: ПРИВАТНАЯ APK ПРЕДЫДУЩЕГО ЦИКЛА

Private 100.39 / 24025667 была собрана и выдана ранее. Она заменена для текущего теста новой приватной 100.40 / 24025668; публичная Stable 100.31 / 24025659 остаётся неизменной.

---

# АКТУАЛЬНО — 26.12.2026 / A1-566: ANDROID ADMIN POST ИСПОЛЬЗУЕТ ТОЧНЫЙ ID-B (ТОЛЬКО ИСХОДНИКИ)

**Сначала читать:** [CELIKOM-A1-566-ANDROID-ADMIN-EXACT-IDB-SUBMISSION-SOURCE-ONLY-20261226.md](CELIKOM-A1-566-ANDROID-ADMIN-EXACT-IDB-SUBMISSION-SOURCE-ONLY-20261226.md) вместе с A1-565 и A1-563. Расширение/Windows отправляют public Track ID; Android раньше отправлял короткий ID-A в proposal/upload, отчего карточка и URL были неверными. A1-566 передаёт строго доказанный текущий A1-512+A1-513 ID-B только в network POST; **ID-A detection, action gates, FileInfo и audio неизменны.** Если ID-B недоступен — POST не отправлять и не подставлять ID-A. Backend/DB/admin/Windows/extension не менять. Старая история заявок не мигрируется.

**До отдельного распоряжения нет APK, versionCode, HONOR 50 установки, Stable, OTA, Floki.** Public 100.31/24025659; частная HONOR 50 100.38/24025666. Source-only CI подтвердить отдельно, device acceptance ещё нет.

---

# АКТУАЛЬНО — 26.12.2026 / A1-565: ДВЕ ПРАВКИ ГОТОВЫ, РЕЛИЗ ОТЛОЖЕН, ЖДЁМ ТЗ ПО АДМИНКЕ

**ЕДИНСТВЕННЫЙ ТЕКУЩИЙ HANDOFF:** [CELIKOM-A1-565-IDB-UI-FORENSIC-READY-ADMIN-BRIEFING-WAIT-20261226.md](CELIKOM-A1-565-IDB-UI-FORENSIC-READY-ADMIN-BRIEFING-WAIT-20261226.md). Полностью прочитать его, A1-563, A1-564, A1-562 и `docs/api/TRACK-CONTRIBUTION-STATE.md`, затем **ОСТАНОВИТЬСЯ И ЖДАТЬ** объяснений владельца. Старые разделы ниже — исторические, а не новые поручения.

- **`main` source HEAD перед этим handoff:** `4cb49b2a26c64bdf56aa0ffe57a1030d7409e6fe`; перепроверить актуальный HEAD после docs-коммита.
- **A1-563:** общие server-backed display-only статусы предложений и версий по строго доказанному **ID-B** в Android WebPanel/формы/notification. Не изменять доступность действий и ID-A gates. Source-only CI [51974685009 — PASS](https://github.com/manufact-test/nomusic/actions/runs/51974685009). Реальный Android после правок не проверялся.
- **A1-564:** offline анализатор уже существующих диагностических TXT и 6 тестов; [51977092683 — PASS](https://github.com/manufact-test/nomusic/actions/runs/51977092683). Новый decoder/runtime observer не добавлен. Source → Decoder → Audio Output **UNPROVEN**, не означает сбой звука.
- **CI заметка:** повторный A1-563 run [51977092600](https://github.com/manufact-test/nomusic/actions/runs/51977092600) выполнил Java compile и тесты, но не принял новые A1-564 пути по историческому whitelist; это scope-only false failure, не продуктовый дефект. Исключения для известных A1-564 файлов учтены в документационной передаче/CI housekeeping.
- **Состояние версий:** public Stable 100.31 / `24025659`; частная HONOR 50 100.38 / `24025666` остаётся последней. Первая песня ID-B 100.38 PASS в прежней диагностике. Нового APK, versionCode, OTA, Floki или публикации после A1-563/A1-564 **НЕТ**.
- **Следующий этап — беседа с владельцем про админку:** неправильный короткий Track ID и ссылка Яндекс Музыки в admin request card. **Не начинать реализацию, даже исследование с правками, до рассказа и отдельного задания.** После окончания админки пользователь хочет проверить все правки **одним согласованным циклом**, а не выпускать их по отдельности.
- **НЕ ТРОГАТЬ:** весь ID-A (детекция/кнопки/разрешения), GOLDEN/audio/decoder/PCM/DataSource/FileInfo, Start/Stop/My Wave, аккаунты/права, backend/API/DB/admin до ТЗ, first-install, OTA, signing, Floki, Windows, extension, сайт. Только `main`, без создания веток, force push и самовольных сборок.
- **Режим следующего чата:** ознакомиться → кратко подтвердить понимание → **ждать пользователя**.

---

# АКТУАЛЬНО — 26.12.2026 / A1-564: offline decoder boundary gap test

**Текущий диагностический документ:** [CELIKOM-A1-564-DECODER-BOUNDARY-TXT-PROBE-20261226.md](CELIKOM-A1-564-DECODER-BOUNDARY-TXT-PROBE-20261226.md). Прочитать вместе с handoff A1-563 ниже.

- Первая песня 100.38: A1-562 PASS, не диагностировать повторно.
- **A1-564 — добавлен повторяемый offline-тест существующих диагностических TXT** (Python + 6 unit-test методов + отдельный Python-only CI). Никаких новых Android runtime hooks, аудио callbacks, APK, versionCode, OTA, Stable, Floki или изменений production source.
- Тест сопоставляет точные события A1-512 signed Source/DataSource read и A1-513 выбранного MediaItem по Source/Period/Track/Wrapper/Album/DataSource/epoch/ID-B. Не смешивает соседние песни. Считывает aggregate counters только для справки.
- Source → Decoder и Decoder → Audio Output **по-прежнему UNPROVEN**. Новый тест уточняет, где заканчивается доказанная цепочка, и пригоден для сравнения будущих диагностик; он не доказывает неисправность или исправность аудиотракта.
- Запуск: `python3 -B android/native-yandex-hooklab/ci/a1_564_decoder_gap_probe.py /path/to/CELIKOM-A1-Diagnostics.txt --json`.
- Не загружать исходные TXT с пользовательскими данными в публичный GitHub.
- Админка (короткий Track ID и ссылка Яндекс Музыки) остаётся **отдельной третьей задачей**, не начинать без указания владельца.

---

# АКТУАЛЬНО — 26.12.2026 / A1-563: decoder NO-GO; Android ID-B contribution status

**Единственный текущий handoff:** [CELIKOM-A1-563-DECODER-NO-GO-AND-IDB-CONTRIBUTION-STATUS-20261226.md](CELIKOM-A1-563-DECODER-NO-GO-AND-IDB-CONTRIBUTION-STATUS-20261226.md). Следующий чат обязан прочитать его целиком. Также сохранить A1-562/100.38 как уже подтверждённый baseline; не запускать повторную диагностику первой песни.  
**Итоговый main HEAD:** `a92cc03f5cee8938320ce0ff713a6e9549940731`.  
**A1-563 source-only CI:** [run #51974685009 — PASS](https://github.com/manufact-test/nomusic/actions/runs/51974685009).

## Подтверждённое состояние 100.38 / A1-562

- **PUBLIC STABLE:** 100.31 / 24025659 — без изменений.
- **PRIVATE HONOR 50:** CELIKOM 100.38 / 24025666.
- Первая случайная песня «Девочка» — Kerry Force: первое чтение до Creator Flow; pending сохранён; позднее подтверждение пришло для того же Track; ID-B 56016655 связан с теми же Source и DataSource.
- **A1-562 first-song ID-B: PASS** на уже полученном sample.
- A1-513 exact chains: **19/19**; A1-512 joins/binds: **25/25**; join refusals, ID mismatches, issuer conflicts: **0**.
- Не начинать повторную диагностику 100.38.

## Результат A1-563

1. **Decoder Source → Decoder → Audio Output: NO-GO** для безопасного дополнительного read-only наблюдения. Статус остаётся UNPROVEN; это не доказывает неисправность звука. Аудиотракт не изменялся.
2. **Android ID-B contribution status:** один shared server-backed источник в `NativeCelikomBackgroundPresence` подключён к WebPanel и notification shade. ID-B разрешается только по точному A1-512 same-read Source/DataSource join + A1-513 exact current MediaItem proof.
3. Отображаются две независимые отметки: proposal `request_status` и audio `status`. Обе могут отображаться одновременно. UNKNOWN/stale ID-B — никаких отметок и никаких fallback ID.
4. ID-B не меняет доступность кнопок. Существующие ID-A Java gates и ID-A audio status path сохранены; старый отдельный `suggest-presence` GET по publisherTrackId удалён, событие теперь обновляет общий ID-B источник.
5. Добавлены JVM/Node/Python regression tests и source-only Gradle compile workflow. A1-392/A1-393, Node/WebPanel, новые A1-563 проверки и JVM suites прошли. A1-485 исторический Python gate сохранён и syntax-checked; его старые request-status assertions не запускаются, соответствующие UI проверки обновлены в Node suite. **A1-563 GitHub Actions run #51974685009 — PASS.**
6. **APK/release/versionCode не менялись.** Нет owner-private build, Stable, OTA, approval, Floki или publication.

## Следующая задача — пока НЕ начинать

- Отдельный admin request card bug: неправильный короткий Track ID и неправильная ссылка на Яндекс Музыку.
- Не трогать admin/backend/API/DB в рамках A1-563.
- Начинать третью задачу только после отдельного указания владельца.

## Жёсткие границы

- Рабочая ветка исключительно `main`; перед любым действием получить актуальный HEAD.
- Не трогать ID-A detection/matching, `NativeCurrentSong`, `NativeWindowSongPresence`, production FileInfo strict flow, account/access, rights, duration checks и отправку.
- Не трогать ExoPlayer, Media3, decoder, PCM, Cipher, audio routing/output, playback/queue, Start/Stop, «Моя волна», GOLDEN 24025620.
- Не трогать backend/API/DB/admin, Windows, extension, Update Center/OTA, Floki, website/CMS, signing keys/secrets, A1-514 first-install.
- Никаких APK/versionCode bump/owner-private build/Stable/OTA/Floki/publication. Только source changes и source-only checks.
- После завершения A1-563 — отчитаться и остановиться. Не продолжать в admin без команды владельца.

---

# ИСТОРИЧЕСКАЯ ПЕРЕДАЧА — A1-562 / 100.34 → 100.35 (SUPERSEDED) HONOR 50 → A1-562 ID-B FUNCTIONAL PRIVATE 100.35

> **ИСТОРИЧЕСКАЯ ЗАПИСЬ — НЕ ВЫПОЛНЯТЬ КАК ТЕКУЩЕЕ ТЗ.** Этап 100.34 → 100.35 завершён. На момент этой записи следующей задачей был разбор диагностики 100.36 и приватный 100.37; этот этап также завершён и полностью заменён текущим handoff A1-562 / 100.38 в начале файла.

- **PUBLIC STABLE неизменна:** 100.31 / 24025659. **PRIVATE HONOR 50 100.34 / 24025662 уже установлена**; подтверждено `WINDOW_BUILD_VERSION=V24025662` в TXT `CELIKOM-A1-Diagnostics-1798238683046.txt`.
- **A1-561 результат:** 24 первых positive-read наблюдения: 7 exact original setter + same DataSource; **6 live owner Source+DataSource SAME но setter ID UNKNOWN** (поколения 1 и 2, включая «Каин» creator 35680966); 10 OTHER DataSource отклонять; 1 нет owner setter. Первая песня **не доказана ID-B**, однако источник выбран верно. Обязателен дополнительный независимый proof оригинального ID. А1-513 по всему sample: 14 уникальных exact Period, 85 повторных unavailable callbacks; файл ограничен и содержит gap 1147 событий.
- **Нельзя трогать:** ID-A, производственный FileInfo, UI/статусы/кнопки, Яндекс Музыку, original playback/Start/Stop/My Wave, GOLDEN/Exo/PCM/Cipher, OTA/Floki, backend/Windows/extension/first-install. Только изолированное read-only ID-B с fail-closed и автономными тестами.
- **Следующая задача:** A1-562 функционально использовать original Track ID + live first read + exact owner Source/current slot B/Period + same DataSource, сохранив защиту от соседнего трека и проведя proof через обе стадии ID-B. Не принимать `MATCH/SAME` как полный оригинальный ID; не подделывать FileInfo evidence.
- **Уже дано разрешение** выполнить исправление в узком scope и собрать приватную следующую **100.35 / 24025663** при свободном versionCode, без нового разрешения и без публичного релиза. `main`, CI, persistent owner signer, `[build-only-a1-497]` только в финальном триггере. Выгрузить реальный APK из GitHub Actions в `/mnt/data` и дать пользователю **прямую ссылку sandbox**. Не Actions URL/ZIP/Stable. Дальше HONOR 50 «Моя волна», первая случайная песня 60 с + 10–15 переключений + новый TXT. **Не просить найти конкретный трек.**

---

# CURRENT HANDOFF — A1-559 / 100.32 HONOR 50 SAME-READ ID-B RESULT; PRIVATE APK ONLY (2026-12-25)

**Read first:** `docs/android/CELIKOM-A1-559-10032-HONOR50-IDB-SAME-READ-RESULT-AND-NEXT-TASK-20261225.md`

- **PUBLIC STABLE:** CELIKOM 100.31 / versionCode 24025659; SHA-256 `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`. Leave unchanged.
- **PRIVATE TEST APK installed on HONOR 50:** CELIKOM 100.32 / versionCode 24025660; SHA-256 `06b584fee355f14ab727e412696ddc993d6dfc3f3b445c0055c48f7daf9b5842`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. The latest diagnostic confirms `WINDOW_BUILD_VERSION=V24025660`. This is private, not public Stable.
- **Latest HONOR 50 result:** 11 unique selected Periods; 10 unique exact A1-513/A1-512 same-read ID-B joins; 1 explicit fail-closed Period («Багаж», candidate 146575031, no setter and no exact Track-bound FileInfo issuer). The 68 `SELECTED_MEDIAITEM_UNAVAILABLE` calls are repeated callbacks, not 68 failed songs. No issuer conflicts. Full event counts and exact 10-ID table are in A1-559.
- **Previous 100.31 sample:** 15/15 exact A1-513 chains, but zero A1-512 same-read joins; the old second-read path had MediaItem unavailable/mismatch. A1-558 was the intended correction. 100.32 confirms 10 same-read joins across 10 unique Periods.
- Do not infer cross-track mismatch from `snapshot_title`: it is the separate ID-A/global snapshot and may lag. Use exact A1-513 source Track metadata and same-read object proof only. The previous claim that IDs were one track ahead was unsupported and is retracted.
- **Current next task:** read A1-559 and original A1-508/A1-512/A1-513/A1-550/A1-556/A1-557/A1-558 docs; fetch actual main HEAD; perform READ-ONLY analysis of the 10 exact joins, the single missing issuer on «Багаж», and the separate FileInfo-triggered `reconcileA1512LateIdBForLiveCurrentSource()` call path. Do not redesign or modify code before identifying a concrete defect.
- If the existing A1-558 same-read implementation satisfies the original ID-B acceptance criteria and the first missing issuer is correctly fail-closed, report that and stop; no new APK is needed. If a concrete narrow ID-B defect exists, propose the exact minimal fix before implementation. No new architecture without owner agreement.
- **Current test distribution:** private APK only. If a source fix is truly needed, check ledger and builder guards; next expected private candidate is 100.33 / 24025661. Build owner-signed APK, independently verify exact package/version/signer/size/SHA, then give the owner the APK directly. The owner installs manually over the existing app and sends one fresh TXT.
- **Never publish during this ID-B cycle:** no Stable manifest, no OTA feed, no promotion request, no GitHub Environment approval, no Floki root. Do not ask the owner to edit GitHub settings or perform technical release steps.
- **Never touch:** ID-A/song detection/primary Track ID/matching/substitution/actions/status/buttons; Playback/Start/Stop/My Wave/ExoPlayer/Media3/decoder/audio routing/output/GOLDEN 24025620; production FileInfo strict flow; Update Center/OTA internals; auth/accounts/backend/API/admin/server; Windows/extension/site/CMS/Floki/signing infrastructure; A1-514 first-install. ID-B remains independent and read-only.
- Product source build commit: `4cac2b704693d4b02055400b698cb1af9e8a2601`; A1-558 same-read fix commit: `e7601e79bccbcf04315a1d146dbad30324284edd`. Pre-documentation main HEAD was `b8946002ec4f1c5cbc15a5e20322f0c0998380ac`; always fetch the actual current HEAD before edits.

The historical entries below are retained for context; this block is the sole current handoff.

---

The historical entries below are retained for context; this block is the sole current handoff.

---

The historical entries below are retained for context; this block is the sole current handoff.

---


# CELIKOM Android — NEXT CHAT / CURRENT HANDOFF

**Актуально на 25.12.2026. Единственный текущий статус — первый блок ниже. Все более старые записи в этом файле являются историей и не должны переопределять текущие указания.**

## ИСТОРИЧЕСКИЙ BASELINE — A1-548: ранняя диагностика 100.28 (superseded latest ID-B sample)

> Эта запись фиксирует более ранний диагностический sample 100.28. Её результат 9/9 относится только к тому sample и не заменяет более поздний A1-549 diagnostic: 18 callback attempts, один selected MediaItem, ноль полных цепочек из-за отсутствия exact Child birth. Для текущего состояния использовать верхний блок и A1-549 handoff.

- **PUBLIC STABLE: CELIKOM 100.28 / versionCode 24025656**, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`. APK size **72,589,350 bytes**, SHA-256 `3d13d89fb98f3d7d6b6454ee71b0234eaa75cd5c07a898be022c60d8dc8c03c5`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Public feed: https://celikom.com/updates/android/a1-stable.json. Generic Stable APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk. Immutable APK: https://celikom.com/releases/android/a1/24025656-3d13d89fb98f3d7d6b6454ee71b0234eaa75cd5c07a898be022c60d8dc8c03c5.apk.
- A1-548 source/gate commit: `dd354c27a126df7d74907afab815ea60117034f1`. Signed build source commit: `af692b4608e2bc54f64c51e8eb8769c6d1061107`.
- **Source/JVM and Android diagnostic compile — SUCCESS:** [51770360033](https://github.com/manufact-test/nomusic/actions/runs/51770360033), [51770594489](https://github.com/manufact-test/nomusic/actions/runs/51770594489).
- **Owner-signed build — SUCCESS:** [51770647141](https://github.com/manufact-test/nomusic/actions/runs/51770647141), attempt 1.
- **Independent exact APK verification — SUCCESS:** [51771623975](https://github.com/manufact-test/nomusic/actions/runs/51771623975).
- **Isolated Floki CI stage — SUCCESS:** [51771753547](https://github.com/manufact-test/nomusic/actions/runs/51771753547), retry attempt 2 on `celikom-floki-ci01`; the first runner safely stopped at `SPOOL_FULL`. Exact candidate bytes were preserved.
- **Protected owner approval — SUCCESS:** [51772397475](https://github.com/manufact-test/nomusic/actions/runs/51772397475). The owner-approved marker pins the exact 100.28 versionCode, APK SHA, build run and approval run.
- **Floki root publication — SUCCESS:** [51774621049](https://github.com/manufact-test/nomusic/actions/runs/51774621049). No rebuild or re-sign after approval. Root logs confirm the private HTTPS receipt, source/baseline ancestry, exact public APK and OTA feed bytes over HTTPS.
- The 100.28 Stable feed and generic APK are live. Do not repeat approval, build, exact verification or root promotion for this release.
- The root publisher EXIT cleanup removes temporary intake/payload and attempts to restart `celikom-android-a1-497.timer`. Read-only remote audit workflow [51775188962](https://github.com/manufact-test/nomusic/actions/runs/51775188962) reports SUCCESS, but its job detail/output was not exposed in the connected view; do not claim a separately observed timer-active state without direct evidence.
- **HONOR 50 runtime confirmed:** uploaded `CELIKOM-A1-Diagnostics-1798197400680.txt` contains `WINDOW_BUILD_VERSION=V24025656`, first launch after update, launch ordinal 1, no mode switch.
- **A1-513 strict ID-B result:** 59 attempts, 9 selected MediaItem reads, 9 complete exact Period/Track/Child/prepared-DataSource/FileInfo chains. All 10 issuer records are Track-bound; unscoped issuer count 0; conflicts 0. The 50 `SELECTED_MEDIAITEM_UNAVAILABLE` results are repeated callbacks with no selected MediaItem, not 50 distinct failed songs. Eight Period frames first proved exact and later had no selected item; the ninth frame had one exact read.
- Exact source Track IDs observed: `27323573` («Было давно»), `50163052` («Крылья»), `126567045` («Стирай»), `148003537` («Любовь это когда»), `134013630` («В холодном воздухе»), `109070388` («МУСОРА»), `113994094` («Скорость»), `112217623` («только ты никогда не узнаешь»), `123721342` («Наступит ночь»). `50163052` used the exact Track-bound FileInfo issuer because its source-setter ID was unavailable.
- Compared with the earlier 100.27 TXT: 100.27 had 10 exact of 11 selected reads, one time-window issuer result and one unscoped issuer record. 100.28 has 9/9 exact selected reads, zero unscoped issuer and zero conflicts. The current sample has fewer selected tracks; do not compare raw totals alone.
- MediaSession went from no selected/active session to PLAYING on «Наступит ночь» at 2,885 / 101,550 ms. This does not support a mid-track resume in this run. `source_device=UNKNOWN`; MediaSession is context only, not ID-B proof.
- **Unjoined candidate:** current Period exact chain identifies `123721342` for «Наступит ночь». A later TCA/FileInfo candidate `1944596` appeared with the same MediaSession snapshot and display metadata but has no matching current Period/Child/DataSource chain. Keep it unjoined; do not replace `123721342` using title/artist or timing.
- **Remaining proof gap:** `A1_548_IDB_CANDIDATE_CONTEXT` was not emitted; the parallel A1-512 join path reports `MEDIAITEM_WITNESS_UNAVAILABLE`, while the independent A1-513 callback path succeeds. Separately, `A1_481_FORENSIC_SUMMARY=UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN`; NATIVE_170GPR attached but found no target/metadata/playback state and its reader/source counters are zero. Therefore ID-B core is proven on the 9 selected Periods, but actual decoded-audio-to-Track identity is not.
- **No new APK is required now.** If another runtime sample is useful, keep one song playing 30–60 seconds without switching and export a fresh TXT. This tests repeated selected-MediaItem availability and whether `1944596` ever obtains its own exact Period chain.
- **No source-code changes, commits, builds or release until separate explicit owner permission.** A possible next task is a diagnostic-only A1-549 change to emit candidate context from the exact selected MediaItem already supplied by the same renderer callback. Do not change StageBAudioEvidence.java.
- **ID-A absolute prohibition:** do not change current-song identity, primary Track ID, song matching/replacement, `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`, production actions/statuses/buttons.
- Also do not touch playback, Start/Stop, My Wave, ExoPlayer, Media3, decoder/audio pipeline, MAIN/GOLD 24025620, production FileInfo, Update Center/OTA internals, auth/account, backend/API/admin/server, Windows, browser extension, website/CMS, signing keys, Floki/root/release infrastructure, or separate A1-514 first-install project.
- Product code and tests only on `main`. Do not blind merge/cherry-pick, force-push, hard-reset, rewrite history, delete recovery branches, or make unrelated changes.
- **Required docs:** [A1-548 detailed handoff](CELIKOM-A1-548-10027-TRACK-BOUND-ISSUER-SESSION-CONTINUITY-WIDE-DIAGNOSTIC-HANDOFF-20261225.md), [APK version ledger](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md), [standard Android Stable release procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md).
---

## ИСТОРИЧЕСКАЯ ЗАПИСЬ — A1-547: ПРИВАТНЫЙ КАНДИДАТ ДО OWNER APPROVAL (25.12.2026; SUPERSEDED)

На момент этой записи CELIKOM 24025655 / 100.27 была только приватным проверенным кандидатом, owner approval и Floki root publication ещё ожидались. Этот исторический этап завершён: 100.27 была опубликована и её установка на HONOR 50 подтверждена владельцем в предыдущем цикле. Текущий верхний блок относится к 100.28: релиз опубликован, установка 100.28 на HONOR 50 ещё ожидается. Не повторять release pipeline для 100.27 или 100.28.

Точный APK SHA, runs, A1-547 scope и запреты зафиксированы в текущем верхнем блоке и подробном A1-547 handoff. Эта запись сохранена только для исторической последовательности.

---

## ИСТОРИЧЕСКАЯ ЗАПИСЬ — A1-546: CELIKOM 100.26 PUBLIC STABLE; SUPERSEDED BY 100.27

- **PUBLIC STABLE на момент этой исторической записи:** CELIKOM **100.26 / versionCode 24025654**, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`. APK 72 581 158 байт; SHA-256 `1fd79bc3bee9645d9c5ca89da104b848d4a7986f4f0a2291d8e680ea73385ce7`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Подтверждённая цепочка:** source/JVM [51679810909](https://github.com/manufact-test/nomusic/actions/runs/51679810909), owner build [51679810878](https://github.com/manufact-test/nomusic/actions/runs/51679810878), exact independent verify [51680958405](https://github.com/manufact-test/nomusic/actions/runs/51680958405), owner approval [51681668065](https://github.com/manufact-test/nomusic/actions/runs/51681668065), final Floki root publication + public HTTPS verification [51682392681](https://github.com/manufact-test/nomusic/actions/runs/51682392681) — **ВСЕ SUCCESS**. Rebuild/re-sign after approval не было.
- Stable feed: https://celikom.com/updates/android/a1-stable.json; generic APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk.
- **Телефон ещё не подтверждён:** владелец не сообщал об установке 100.26 на HONOR 50. Следующая задача — штатный OTA через CELIKOM → Обновления → Проверить обновления → Скачать и установить, затем свежий TXT с `WINDOW_BUILD_VERSION=V24025654`.
- **Текущий период — POST-RELEASE / DEVICE ACCEPTANCE.** До получения TXT только чтение документов и ожидание. После получения TXT — read-only анализ ID-B, сравнение с A1-545 baseline и отчёт с доказанными фактами/гипотезами. Код, commits, сборки и новые релизы запрещены до отдельного явного разрешения владельца.
- **A1-545 scope в 100.26:** точный signed reader `audio.c.extends=artistTitle`, сохранён `audio.b.finally=name`; surrogate/MediaSession/UI/adjacent-track fallback не добавлялись; ID-B core gate и `Track.default == creatorKey == setterId` не ослаблялись.
- **Android support provenance тоже включён в 100.26:** `MobileActions.support` отправляет top-level `client.platform=android` и `client.version=AppVersion.NAME` для general/song; `report.version` совпадает. `TestMobileActions` проверяет оба payload. Общий API/admin повторно не менять; Windows adoption остаётся отдельной задачей.
- **Абсолютные запреты:** ID-A (определение песни, основной Track ID, подмена/действия/статусы/кнопки), аудио/ExoPlayer/Media3/decoder, MAIN/GOLD `24025620`, production FileInfo, Update Center/OTA internals, auth/account, backend/admin/API, Windows, extension, website/CMS, Floki/signing и отдельный A1-514 first-install project. ID-B — только read-only диагностика, никакой интеграции в ID-A/UI/windows/admin.
- Подробная актуальная передача: [A1-546 / 100.26 published — wait HONOR 50 diagnostic](CELIKOM-A1-546-10026-PUBLISHED-WAIT-HONOR50-IDB-DIAGNOSTIC-HANDOFF-20261225.md). A1-545 / 100.25 approval-wait документ теперь исторический и superseded.

---

## 24.12.2026 — A1-542: 100.22 HONOR 50 TXT проанализирован; SOURCE-ONLY код ID-B обновлён, APK НЕ выпускать

- Реальная диагностика `CELIKOM-A1-Diagnostics-1798136456461.txt` содержит `WINDOW_BUILD_VERSION=V24025650` — 100.22 запущена на HONOR 50. 102 ID-B чтения, 16 выбранных кадров, 16 Factory отказов, **0 полных ID-B**. Из original Track читаются ID/title/album, но 16 Artist invalid; `u24` typed CC2$a field missing. Три title mismatch требуют manual proof, не означают гарантированное смещение.
- Единый A1-542 read-only SOURCE-ONLY пакет коммитов: `53b3103350292a7aa66f217b0d9c0d0d9fc9e468` → `67fc8a82b062fe776639ca95d0f0eac80a665f59` → `a8237fc28bdd3768e4c45daf2d4c34f3ed8e4ef0`. Только `A1530IdBSessionAudit.java`, его JVM test и ID-B участок `StageBAudioEvidence.java`. Strict concrete/inherited Factory proof, signed artist subclasses, issuer fail-closed, A1-542 additional observation of source-vs-display lag. **Никакой интеграции ID-B в ID-A/admin/UI.**
- [Source-only CI 51644119553](https://github.com/manufact-test/nomusic/actions/runs/51644119553) SUCCESS. [Private validate 51644119534](https://github.com/manufact-test/nomusic/actions/runs/51644119534) SUCCESS, **build SKIPPED**. [Pinned signed-source Android compile 51644119570](https://github.com/manufact-test/nomusic/actions/runs/51644119570) проверить по фактическому итоговому статусу — при записи был ещё в работе.
- **PUBLIC STABLE неизменён: CELIKOM 100.22 / 24025650**, approved SHA `6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`. Нового APK, сборки, продвижения, одобрения, Floki/OTA нет. Код не считать подтверждённым на телефоне. Следующий этап **только по отдельному разрешению владельца на выпуск**, предварительно показать результаты.
- Жёсткие запреты: ID-A, определение/подмена, UI-кнопки/статусы, аудиоядро, MAIN/GOLD, FileInfo production, Windows, сайт/сервер/API/админка, Floki, OTA и A1-514 не трогать. Подробный документ: [A1-542 SOURCE-ONLY HANDOFF](CELIKOM-A1-542-10022-HONOR50-IDB-FORENSIC-SOURCE-ONLY-READY-WAIT-OWNER-20261224.md).

---

## 24.12.2026 — A1-541: ВЛАДЕЛЕЦ ПОДТВЕРДИЛ ПОЛУЧЕНИЕ OTA 100.22 НА HONOR 50; ЖДАТЬ TXT

**НОВЫЙ СТАТУС, БЕЗ ИНТЕРПРЕТАЦИЙ:** владелец написал «Да, вижу новая версия пришла. Всё хорошо». Это **доказывает только, что обновление CELIKOM 100.22 предложено устройству HONOR 50**. Владелец **НЕ подтвердил установку** 100.22, запуск приложения после установки, корректность ID-B или диагностический результат. Предыдущий серверный root release и cleanup SUCCESS; повторно выполнять релиз нельзя.

- **PUBLIC STABLE**: 100.22 / `24025650`, UPDATE_EXISTING, APK SHA256 `6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`, `72581158` байт. Signed source `97a6efff60b81271378f0eee1fd159234e929757`.
- **Подтверждённая цепочка:** source 51627954557, build 51627954516, independent verify 51629254796, isolated Floki CI 51629394836, owner approval **51636621556**, root HTTPS publication **51638735198**, safe-no-op cleanup **51639361837**, все SUCCESS. Owner нажал Approve ранее; **повторное одобрение не требуется**.
- **Текущая задача следующего чата:** ознакомиться с документами, затем **ждать свежий TXT диагностики HONOR 50 от владельца**. Пока TXT не получен, **НЕ ПИШИ КОД, НЕ КОММИТЬ НИЧЕГО, НЕ СОБИРАЙ APK, НЕ НАЧИНАЙ РЕЛИЗ И НЕ МЕНЯЙ SERVER/ADMIN/UI**. По получении TXT — READ-ONLY анализ, сравнительный отчёт с 100.21 и единый пул крупных исправлений. Любые изменения исходников или новый выпуск **только после отдельного явного разрешения владельца**.
- **Абсолютные запреты:** ID-A (определение песни, подмена, `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`, статусы/кнопки «Загрузить версию» и «Предложить песню»); playback, audio ExoPlayer/Media3/decoder, MAIN/GOLD 24025620; production FileInfo, Update Center/OTA, Floki, Windows, сайт/админка/API и отдельный проект A1-514 первого запуска. **ID-B разрешён исключительно для независимой read-only диагностики, не для production ID-A, кнопок, статусов, UI или admin до ручной проверки владельцем.**
- Новый обязательный подробный handoff: [A1-541 — 100.22 OTA VISIBLE / WAIT DIAGNOSTIC](CELIKOM-A1-541-10022-OTA-OFFER-VISIBLE-HONOR50-DIAGNOSTIC-WAIT-20261224.md). Исторические записи ниже следует читать в контексте этого более нового подтверждения.

---

## 24.12.2026 — A1-540: CELIKOM 100.22 / 24025650 ПУБЛИЧНО ВЫПУЩЕНА; ЖДАТЬ HONOR 50 TXT

- **PUBLIC STABLE: 100.22 / 24025650.** Точная подписанная UPDATE_EXISTING APK SHA256 `6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`, размер **72 581 158 байт**, owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Source build commit `97a6efff60b81271378f0eee1fd159234e929757`.
- **Проверенные SUCCESS:** source 51627954557, signed build 51627954516, independent exact APK verify 51629254796, isolated Floki CI 51629394836, защищённое личное owner approval **51636621556 attempt 1**, [Floki root publication + HTTPS verified + timer active 51638735198](https://github.com/manufact-test/nomusic/actions/runs/51638735198), [safe no-op cleanup 51639361837](https://github.com/manufact-test/nomusic/actions/runs/51639361837).
- Floki root проверил exact APK, root-only private receipt, 401/200 HTTPS, реальное GitHub deployment approval `manufact-test`/`android-stable-production`, immutable + generic APK, `a1-stable.json` exact SHA и active timer. Cleanup скрипт `main:.github/deploy/floki-maintenance-request.sh` safe no-op `A1_540_10022_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`. **Никаких pending root операций.**
- **Сейчас ждём OTA-приёмку владельцем на HONOR 50:** CELIKOM → Обновления → Проверить обновления → Скачать и установить. После установки прослушать несколько разных песен в «Моей волне» и прислать свежий TXT (требуется `WINDOW_BUILD_VERSION=V24025650`). Ни device install, ни `idb_complete=YES`, ни верность ID-B ещё не проверены на телефоне. Никаких новых сборок без отдельной задачи.
- **НЕ ТРОГАТЬ:** ID-A (определение, подмена, статусы, кнопки), audio/Exo/Media3/decoder, MAIN/GOLD 24025620, FileInfo signer, backend/admin, Floki, OTA, Windows, first-install A1-514. ID-B только read-only диагностика. Текущий handoff: [A1-540 PUBLISHED / WAIT HONOR 50](CELIKOM-A1-540-10022-PUBLISHED-OTA-READY-IDB-HONOR50-HANDOFF-20261224.md); предыдущий A1-540 owner approved / pending root doc исторический и более не отражает текущий статус.

---

## 24.12.2026 — A1-537: ЕДИНЫЙ ID-B SOURCE-ONLY FIX ГОТОВ; ЖДАТЬ РЕШЕНИЯ ВЛАДЕЛЬЦА ПЕРЕД OTA

- **PUBLIC STABLE НЕ МЕНЯЛСЯ: CELIKOM 100.21 / versionCode `24025649`.** Нет нового APK, релиза, owner approval, Floki или OTA. **Не публиковать, не начинать выпуск без отдельной команды владельца.**
- A1-537 source-only коммит `4ef94e9e872ef67ad949bccb64afaf3a8d6c4e6e` (`main`): единым пакетом подписанная независимая Source-locked Factory ветвь, original Track/Artist/Album metadata (из подписанного original DEX), строгая сверка `Track.default == creatorKey == setterId` против соседних треков, расширение A1-530 bounded export, позитивные и отрицательные JVM тесты.
- **ВСЕ ПРОВЕРКИ SUCCESS:** [source/JVM + защита ID-A/audio 51626681710](https://github.com/manufact-test/nomusic/actions/runs/51626681710); [независимая signed XAPK Android module compile и JVM 51626681658](https://github.com/manufact-test/nomusic/actions/runs/51626681658); [private builder 51626681622](https://github.com/manufact-test/nomusic/actions/runs/51626681622): validation SUCCESS, `build-and-deliver=SKIPPED` (APK не создавался).
- **Результат только в исходниках:** корректное `idb_complete=YES`, отсутствие ID-B смещения и значения полей подписанного Track/Album на HONOR 50 **не подтверждены устройством**. Следующий шаг — после отдельного решения владельца один защищённый диагностический OTA-релиз, затем реальный TXT и ручная проверка ссылок на Yandex Track ID.
- **Жёсткие запреты:** не трогать ID-A (определение, подмена, статусы, кнопки, publisher), audio/Exo/Media3/decoder, MAIN/GOLD 24025620, FileInfo production, updater/signing/Floki, Windows, backend/admin, first-install A1-514. Новые ID-B только read-only, не admin/UI. Branch `feature/android-main-update-center-20261220` — только для owner-approved promotion. Не менять её при разработке.
- **Обязательный актуальный документ:** [A1-537 source-locked Factory / signed original metadata](CELIKOM-A1-537-10021-SOURCE-LOCKED-IDB-FACTORY-TRACK-ARTIST-ALBUM-READONLY-SOURCE-ONLY-20261224.md). Исторический A1-536 описывает предыдущий опубликованный OTA.

---

## 24.12.2026 — A1-536: CELIKOM 100.21 ПУБЛИЧНО ВЫПУЩЕНА, ЖДАТЬ HONOR 50 TXT

- **Текущий PUBLIC STABLE: 100.21 / `24025649`, UPDATE_EXISTING.** APK `72 577 062` байта; SHA-256 `51bedfc3f5d834bd7b6c35b1d2836416181ab098064aa22dcfb21fe93b993df9`. Signed source `5e72db9e84da9214b0467e27dcb612647515bf95`; ID-B A1-535 — только расширенная read-only диагностика, не подтверждённое исправление.
- **ВСЕ SUCCESS:** source/JVM 51619100203, owner signed build 51619100171, independent verify 51620059206, isolated Floki CI 51620194841, owner approval **51620343698 attempt 1**, root publication + HTTPS + timer 51622325139, mandatory no-op cleanup **51623100522**. Floki maintenance script возвращён в safe no-op, pending действий нет.
- **HONOR 50 100.21 ещё НЕ протестирована.** Следующая задача — **ждать свежий TXT владельца с `WINDOW_BUILD_VERSION=V24025649`**. Разобрать все `A1_530_IDB_AUDIT_SECTION`, `a1535_*`, Factory, selected/parent `Of6.gg6`, issuer/source/Period/Child/DataSource, prefetch и 100% подтверждения только вручную. Не собирать и не публиковать новые APK без отдельной команды.
- **ID-A, аудио MAIN/GOLD, подмена, кнопки/статусы, админка/API/Floki/OTA/Windows/A1-514 НЕ ТРОГАТЬ.** ID-B исключительно диагностика; никакой интеграции или предположений по соседним трекам. Точный актуальный handoff: [A1-536 100.21 PUBLISHED / WAIT HONOR 50](CELIKOM-A1-536-10021-PUBLISHED-OTA-READY-READONLY-IDB-DIAGNOSTIC-HANDOFF-20261224.md). Исторические A1-534/A1-533 superseded.

---

## 24.12.2026 — A1-534: ПЕРЕДАЧА СЛЕДУЮЩЕМУ ЧАТУ. CELIKOM 100.20 опубликована; ЖДАТЬ НОВЫЙ TXT, НИЧЕГО НЕ МЕНЯТЬ

- **Текущий PUBLIC STABLE: 100.20 / `24025648`**, SHA `0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a`. Build/independent verify/isolated Floki CI/owner approval/root HTTPS/no-op cleanup **ВСЕ SUCCESS**. На HONOR 50 **установка 100.20 и runtime ID-B НЕ подтверждены**, нового TXT ещё нет.
- **Владелец попросил ТОЛЬКО сохранить полную передачу и ждать диагностику.** Следующему чату прочитать `A1-534` → `A1-533` → `A1-532` → исходное ТЗ `A1-508` → standard release procedure. Затем ответить кратко о готовности и **ЖДАТЬ владелеческий TXT** без сборок, правок, публикаций, новых approvals или самостоятельных экспериментов.
- **ID-A НЕ ТРОГАТЬ**: вся логика текущей песни, статусов/версий, кнопок и аудио; **ID-B только read-only**, без интеграции в admin/API/внутренние зелёные статусы до полной проверки владельцем и отдельного решения. Нельзя подставлять соседний трек, metadata по времени, ID-A или короткий ID. Не затрагивать Windows, сервер Floki, первую установку A1-514.
- **Единственный актуальный handoff:** [A1-534: WAIT HONOR 50 100.20 ID-B diagnostic](CELIKOM-A1-534-WAIT-HONOR50-10020-IDB-DIAGNOSTIC-NO-CHANGES-20261224.md). A1-533 — завершённый релиз и история; A1-532 — исходники/DEX; старые 100.19 задания исторические.

---

## 24.12.2026 — A1-533: CELIKOM 100.20 PUBLISHED, root HTTPS verified, HONOR 50 OTA pending

- **PUBLIC STABLE — CELIKOM 100.20 / versionCode `24025648`**, source `7a07ff29a4f646ad91e5cc80e116b76e0e2830f3`; owner-signed `UPDATE_EXISTING` APK **72 577 062 байта**; SHA-256 `0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a`. Предыдущая 100.19/24025647 теперь НЕ последняя.
- Signed build [51599967968](https://github.com/manufact-test/nomusic/actions/runs/51599967968) SUCCESS; exact independent verification [51601486835](https://github.com/manufact-test/nomusic/actions/runs/51601486835) SUCCESS; isolated CI stage [51601682758](https://github.com/manufact-test/nomusic/actions/runs/51601682758) **SUCCESS при attempt 2**; owner protected approval [51605178076](https://github.com/manufact-test/nomusic/actions/runs/51605178076) **SUCCESS при attempt 2**; root import/publication/HTTPS/timer [51612772636](https://github.com/manufact-test/nomusic/actions/runs/51612772636) SUCCESS; mandatory maintenance no-op cleanup [51613533692](https://github.com/manufact-test/nomusic/actions/runs/51613533692) SUCCESS.
- **Root release markers:** `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_533_10020_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_533_10020_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Cleanup: `A1_533_10020_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`.
- **Изменения:** только read-only ID-B: signed original Factory branches, selected `Of6.case → gg6` title/artist/album, fail-closed exact current Source join. **Не трогать ID-A, определение/подмену песни, аудио, кнопки/статусы, админку и Windows.** Ни зелёных отметок, ни admin ID-B production интеграции ещё нет.
- **Текущий следующий шаг — HONOR 50 OTA:** владелец открывает CELIKOM → Обновления → Проверить обновления → Скачать и установить. **НЕ удалять приложение, не очищать данные, не устанавливать APK вручную.** После OTA получить свежую диагностику с `WINDOW_BUILD_VERSION=V24025648` и проверить A1-530/532 read-only ID-B конкретно по **текущему звучащему** треку, включая быстрые переключения и «Мою волну». ID-B runtime точность **НЕ подтверждена** одним лишь успешным CI; не обещать 100% и не менять ID-A.
- Новый полный [A1-533 release handoff](CELIKOM-A1-533-10020-PUBLISHED-OTA-READY-IDB-SIGNED-BRANCH-HANDOFF-20261224.md) — читать **первым**, затем A1-532, A1-531 и стандартную процедуру.

---

## 24.12.2026 — A1-532: ID-B исправлен в исходниках, **СТОП ПЕРЕД ВЫПУСКОМ**

- **Владелец разрешил только source-only исправления и тесты.** `main` commit `c35642036a45039c5a2e22d4e240cc9402d9023f`: в ID-B исправлена проверка отдельной signed Factory-ветви `u24→t24→Retry$b` против `Or2$a→Retry$b→Kf4$a`; чтение метаданных с выбранного `Of6.case→gg6`, а не MediaSession.
- Source-only Android/JVM + Golden [51598552543](https://github.com/manufact-test/nomusic/actions/runs/51598552543) SUCCESS. Owner-private [51598552517](https://github.com/manufact-test/nomusic/actions/runs/51598552517) `build-and-deliver=SKIPPED`. Extended CI [51598552530](https://github.com/manufact-test/nomusic/actions/runs/51598552530) **SUCCESS** (signed source, module compile, JVM + protected code). **НЕТ собранного APK и новой версии.**
- **PUBLIC STABLE неизменно 100.19 / `24025647`**, HONOR 50 установлен, новый TXT анализирован, но **ID-B runtime ещё НЕ подтверждён**. Жёстко не трогать ID-A, основные кнопки/статусы, аудио, админку/API/Windows, OTA и first-install. **Никакого выпуска до отдельного решения владельца.**
- Новый [A1-532 полный source-only handoff](CELIKOM-A1-532-SIGNED-FACTORY-OF6-IDB-SOURCE-ONLY-READY-STOP-BEFORE-RELEASE-20261224.md) — читать **первым**, затем A1-531 и A1-508.

---

## 24.12.2026 — A1-531: CELIKOM 100.19 PUBLISHED / OTA HONOR 50 pending

- **PUBLIC STABLE 100.19 / `24025647`**, signed SHA `8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371`, size 72 577 062 bytes, `UPDATE_EXISTING`.
- Release SUCCESS: source `51587129071`, build `51587128977`, exact verify `51588158656`, isolated CI `51588281383`, owner approval `51588443642`, root HTTPS + timer `51593155517`, safe no-op cleanup `51593803428`. Public manifest pins 100.19. **HONOR 50 ещё НЕ подтвердил установку или runtime ID-B.**
- Новый [A1-531 полный handoff](CELIKOM-A1-531-10019-PUBLISHED-OTA-READY-IDB-COMPREHENSIVE-DIAGNOSTIC-HANDOFF-20261224.md) — читать **первым**, потом A1-508, A1-530 и процедуру. Следующий шаг: владелец устанавливает через встроенные «Обновления», слушает «Мою волну» и присылает свежий 100.19 TXT. До его анализа **ни новых APK, ни изменений ID-A, кнопок, аудио, админки, API**.
- Старые A1-529 и ниже — исторические состояния предыдущих версий, не текущие инструкции.

---

## 24.12.2026 — A1-529: CELIKOM 100.18 УСТАНОВЛЕНА СО СЛОВ ВЛАДЕЛЬЦА; ЖДЁМ НОВЫЙ ID-B TXT, БЕЗ ИЗМЕНЕНИЙ

- **Владелец прямо подтвердил: CELIKOM 100.18 установлена на HONOR 50.** Это подтверждение пользователя, **ещё не подтверждение диагностикой**: новый TXT с `WINDOW_BUILD_VERSION=V24025646` / `version_code=24025646` пока НЕ получен. Не выдавать техпроверку ID-B за выполненную.
- **PUBLIC STABLE** 100.18 / Android `24025646`; подписанная сборка [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859) SUCCESS, exact verified [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157) SUCCESS, Floki CI [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362) SUCCESS, owner protected [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874) SUCCESS, root HTTPS/publication [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501) SUCCESS, обязательная no-op очистка [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) SUCCESS. APK SHA `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`; root payload удалён.
- **Что делать следующему чату сразу:** открыть актуальный `main`; прочитать этот новый [A1-529 handoff](CELIKOM-A1-529-10018-HONOR50-INSTALLED-WAIT-IDB-DIAGNOSTIC-STRICT-HANDOFF-20261224.md), исходное точное ТЗ [A1-508](CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md), [A1-528](CELIKOM-A1-528-10018-PUBLISHED-OTA-AND-IDB-FACTORY-PROBE-HONOR50-HANDOFF-20261224.md), [A1-497 release procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md), ledger. **Затем ждать, пока владелец пришлёт новый диагностический TXT**. Не запускать новую сборку/исправление/публикацию, не менять код или админку до анализа TXT и отдельного решения пользователя.
- **Жёсткое разделение:** ID-A — вся действующая система: определение песни, наличие версии, общие «найдено/не найдено», статусы, показ/доступность/открытие/закрытие двух кнопок. **Вообще не менять.** ID-B — *дополнительный* точный публичный Yandex Track ID **только** для внутреннего зелёного состояния «уже предложена» внутри «Предложить песню», «уже загружена» внутри «Загрузить версию» и в будущем для административной идентификации. **Сейчас ID-B только read-only диагностика.** Не менять API/admin, не включать ID-B в кнопки до полной телефонной проверки и отдельной команды.
- **Задача после TXT:** проверить фактическую версию, `A1_525_IDB_FACTORY_FIELD_PROBE.reason` (полный суффикс), `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`; выяснить конкретную причину старого `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`. Доказать, что публичный ID и title/artist/album принадлежат **одному** выбранному текущему `Period→Source→Child→MediaItem`, без соседнего трека/prefetch/временной эвристики. Прежняя 100.17: 20 Child births, 18 selected-source proofs, 0 exact ID-B. Никаких заявлений о готовности до нового runtime-доказательства.
- **Неприкосновенно:** ID-A и все его проверки; `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`; Audio MAIN/GOLD 24025620, подмена/плеер/decoder/My Wave/Stop/Start, FileInfo strict network, backend/API/admin, Windows, текущий UI/Update Center, A1-514 first-install.
- **Публикация последующих версий:** source и release selectors только `main`; подписывает **автоматический owner CI** тем же постоянным ключом; у владельца **одно** действие — `Review deployments → Approve and deploy` в protected `android-stable-production`. Никаких `Run workflow`, ручной подписи/пересылки APK/SSH. Full exact verify → isolated Floki CI → protected approval request **только** в `feature/android-main-update-center-20261220` → после апрува root Floki exact SHA/HTTPS → обязательный no-op cleanup. Ничего из этого не запускать, пока владелец не согласовал следующий выпуск.

---

## 24.12.2026 — A1-528 CELIKOM 100.18 / 24025646 ОПУБЛИКОВАНА, ЖДЁМ OTA HONOR 50 И ID-B TXT

- **PUBLIC STABLE — CELIKOM 100.18 / versionCode 24025646**. Все защищённые этапы успешны: source-only [51571607930](https://github.com/manufact-test/nomusic/actions/runs/51571607930), final owner signed APK [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859), exact APK verification [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157), isolated Floki CI [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362), protected owner approval [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874), root publication+HTTPS [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501), обязательная очистка [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) — **все SUCCESS**.
- **Точный source:** `34eb4008fff9ac29374d060dc1309e03f660e3b7`; `UPDATE_EXISTING`; APK `CELIKOM-A1-497-24025646-UPDATE-CENTER-OWNER-CANDIDATE.apk`; SHA-256 `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`; size **72 568 870 bytes**; package `pro.celikom.yandex.nativeclonelab`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Protected approved marker в `main:.github/release/android-a1-customer-stable.json` version_code 24025646, source_run 51571808859, approval_run 51573464874, точный SHA и owner_accepted true. Request `ca24e8ac0ac802c6fbe9f91d11c28a95d0370ca1`.
- Root-публикация commit `3d065aeaaa15c6e1cc762dc5a85fb88ccc4a9203` действительно импортировала private GitHub artifacts, проверила root private HTTPS receipt, настоящий GitHub owner reviewer и публичный feed+два APK по точному SHA и размеру; markers `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_527_10018_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_527_10018_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer **active**.
- Cleanup commit `a9533e86f1887d23fe0cc95fa6c5b8628b218a49`; [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) SUCCESS, markers `A1_527_10018_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, `FLOKI_MAINTENANCE_OPERATION_OK`. В `.github/deploy/floki-maintenance-request.sh` только safe no-op; root payload **не оставлен**.
- Public URLs: `https://celikom.com/updates/android/a1-stable.json`, `https://celikom.com/releases/android/a1/24025646-08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b.apk`, `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Floki root подтвердил HTTPS SHA+size, web search page необязателен.
- **HONOR 50:** последняя доказанная по присланному TXT версия — **100.17 / 24025645**. **100.18 пока НЕ подтверждена на телефоне.** Владелец обновляет штатно через CELIKOM → Обновления → Проверить обновления → Скачать и установить; не ставить APK вручную, не удалять приложение и не очищать данные.
- **Цель runtime 100.18 — A1-525 ID-B Factory read-only diagnosis.** Предыдущая 100.17 зарегистрировала 20 Child births и 18 same-selected источников, но 0 full ID-B; блокер `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`. Новый `A1_525_IDB_FACTORY_FIELD_PROBE.reason` экспортирует конкретную не обрезанную категорию, не меняя fail-closed gate. После OTA запустить 10–15 треков «Моя волна», часть 15–20 сек., скачать **полный диагностический TXT**, сверить Device 24025646 и exact Source/Child/Period/selected MediaItem, ID/title/artist/album без соседнего prefetch.
- **Жёстко не трогать:** ID-A, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, открытие/доступность главных CTA и общих статусов, audio MAIN/GOLD 24025620, FileInfo strict, Windows, backend/API/admin, A1-514 first-install. Не интегрировать ID-B в админку до полного подтверждения на телефоне и отдельной команды владельца.
- Полный handoff: [A1-528](CELIKOM-A1-528-10018-PUBLISHED-OTA-AND-IDB-FACTORY-PROBE-HONOR50-HANDOFF-20261224.md). Исторический A1-526 approval waiting завершён.

---

## 24.12.2026 — A1-526 / CELIKOM 100.18 (24025646) — EXACT OWNER APPROVAL REQUEST, NOT PUBLIC

- **PUBLIC STABLE остаётся 100.17 / 24025645**; владелец подтвердил её установку на HONOR 50 по свежему `CELIKOM-A1-Diagnostics-1798109484051.txt` с `WINDOW_BUILD_VERSION=V24025645`. Не объявлять 100.18 установленной или опубликованной до настоящего owner approval + root HTTPS + OTA TXT.
- **Только приватный подписанный кандидат 100.18**: итоговая сборка [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859), attempt 1, оба job **SUCCESS**, source commit `34eb4008fff9ac29374d060dc1309e03f660e3b7`, versionCode `24025646`, APK SHA-256 `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`, package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Build artifact ID `17761234298`, name `celikom-a1-497-24025646-update-center-owner-test-private`, ZIP size `52691714`, ZIP digest `2afc9d7d4091510435b2dc67f9550339707942aad3de8d47d7eb9cdbb67c7a68`; standalone APK size must be read from exact provenance/verified manifest, **не подставлять ZIP size**.
- Exact independent APK verification [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157) **SUCCESS**, verify artifact ID `17762439103`, name `celikom-a1-497-24025646-exact-unpublished-ota-metadata`, ZIP size `464`, digest `147a79bd3f130d8ceae4551647a9343a8a825d0004787a59161d843f18f43c82`. Isolated Floki CI [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362) **SUCCESS**, marker `A1_497_PRIVATE_SPOOL_READY 24025646 08009250...`, **это НЕ root receipt, НЕ публикация**.
- Protected request branch **только** `feature/android-main-update-center-20261220`, exact request commit `ca24e8ac0ac802c6fbe9f91d11c28a95d0370ca1`, owner run [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874). Preflight/owner review должны быть проверены в GitHub; после `verify-owner-request SUCCESS` owner environment `android-stable-production` ожидает нажатия владельца **Review deployments → Approve and deploy**. Не считать одобрение полученным до `record` job SUCCESS и нового marker в `main`.
- A1-525 добавил ТОЛЬКО read-only диагностику связи оригинальной Child Factory и Nested Factory. В 100.17 Source-parent заработал, но `idb_complete=NO`, следующий reject `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`. В 100.18 новый лог `A1_525_IDB_FACTORY_FIELD_PROBE` выводит **не обрезанный** suffix причины (тип pinned owner, CC2$a, classloader, unique interface-typed field, reference equality). Запреты прежние: ID-A, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, кнопки/статусы, аудио MAIN/GOLD 24025620, FileInfo strict join, Windows, server/admin/API, A1-514 first-install.
- **Исключить** предыдущий signed build [51571202721](https://github.com/manufact-test/nomusic/actions/runs/51571202721) source `3f2b4383b2a2988e4d9ad6ccf6d005c188037462` — содержит усечённый diagnostics reason; только final source `34eb4008`/run `51571808859` разрешён для release.
- После owner approval: проверять protected `51573464874` SUCCESS + exact marker, затем Floki root one-time payload как в A1-497 standard, root/HTTPS/timer verified, затем **обязательный** no-op cleanup и документация. Затем HONOR 50 только штатное OTA, 10–15 «Моя волна», полный TXT, анализ `A1_525_IDB_FACTORY_FIELD_PROBE` и exact ID/title/artist/album, без админки до отдельной команды.
- Полный handoff: [A1-526](CELIKOM-A1-526-10018-EXACT-PRIVATE-OWNER-APPROVAL-HANDOFF-20261224.md).

---

## 24.12.2026 — A1-524: CELIKOM 100.17 / 24025645 ОПУБЛИКОВАНА, OTA HONOR 50 ОЖИДАЕТ ПРИЁМКИ

- **PUBLIC STABLE: CELIKOM 100.17 / Android `24025645`**, root-публикация подтверждена. Владелец одобрил protected [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116), **SUCCESS**; protected marker в `main` ровно на SHA `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757` и build run `51564008766`.
- **Подписанная версия:** единственная owner build [51564008766](https://github.com/manufact-test/nomusic/actions/runs/51564008766), attempt 1 SUCCESS, source `0174120ed05789b7b001c01fbe876bf2b1829295`, APK SHA-256 `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757`, размер **72 568 870 bytes**; прежний signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`. Source-only [51564008558](https://github.com/manufact-test/nomusic/actions/runs/51564008558), exact verify [51565283617](https://github.com/manufact-test/nomusic/actions/runs/51565283617), Floki CI [51565399291](https://github.com/manufact-test/nomusic/actions/runs/51565399291) — все SUCCESS.
- **Floki root:** [51567853752](https://github.com/manufact-test/nomusic/actions/runs/51567853752) **SUCCESS**, commit `3ddd4a29e78ccd0c00f84f69f58fa3c9711087d8`, подтвердил `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_523_10017_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_523_10017_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer active.
- **Безопасная очистка:** commit `1d5e972334acb5a283308d38b85acad8b868bd6a`, [51568545184](https://github.com/manufact-test/nomusic/actions/runs/51568545184) **SUCCESS**, marker `A1_523_10017_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, `FLOKI_MAINTENANCE_OPERATION_OK`. Временного root payload больше нет.
- HTTPS: manifest `https://celikom.com/updates/android/a1-stable.json`; immutable `https://celikom.com/releases/android/a1/24025645-3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757.apk`; generic `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Точный SHA/размер manifest и обоих APK сверены root по HTTPS.
- **HONOR 50:** последняя подтверждённая телефоном версия — **100.16 / 24025644**. Пользователь обновляет только через CELIKOM → Обновления → Проверить обновления → Скачать и установить. **100.17 установлена НЕ подтверждено** до свежего TXT.
- **A1-522 ID-B ещё НЕ доказана в runtime.** После OTA: запустить «Мою волну» с 10–15 разными песнями, часть держать 15–20 сек.; выгрузить полный TXT. Проверить device `24025645`, `A1_513_IDB_CHILD_CALL_PROOF`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, точные issuer/producer и публичные ID+title+artist+album текущего selected Period/MediaItem; исключить соседний prefetch. **Никакой админки до полного доказательства и отдельной команды.**
- **Не трогать:** ID-A, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, общие статусы и доступность кнопок, audio/GOLD 24025620, FileInfo strict join, Windows, backend/API/admin, A1-514 first-install.
- Основной полный release handoff: [A1-524](CELIKOM-A1-524-10017-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md). Исторический A1-523 `OWNER-APPROVAL-WAITING` уже закрыт публикацией и очисткой.

---

## 24.12.2026 — A1-523: CELIKOM 100.17 / 24025645, ТОЧНЫЙ OWNER APPROVAL WAITING

- **Владелец отдельно разрешил сборку и выпуск** A1-522 read-only ID-B Source-parent fix. Работа только в `main`; protected branch используется исключительно для approval.
- Source-only 100.17 [51564008558](https://github.com/manufact-test/nomusic/actions/runs/51564008558) SUCCESS. Подписанная ровно одна owner-сборка [51564008766](https://github.com/manufact-test/nomusic/actions/runs/51564008766) SUCCESS attempt 1; **source SHA `0174120ed05789b7b001c01fbe876bf2b1829295`**, versionCode **24025645**, APK SHA-256 `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757`, размер **72 568 870 bytes**. `UPDATE_EXISTING`, persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build artifact ID `17759521129`, ZIP digest `0f563eadca5752213601e95550966fcfbd49c3c15de6f340d77d5f4752a11cae`, 52690347 bytes. Exact owner-stage verify [51565283617](https://github.com/manufact-test/nomusic/actions/runs/51565283617) SUCCESS; verify artifact ID `17759329101`, ZIP digest `a1384060551b260a607b23a9665a89b4611e699d033f09747bb5dceedf07fe29`, 465 bytes; verify run SHA `d494eaf2e7060114580e85cb5519022959aac31f`.
- Isolated Floki CI stage [51565399291](https://github.com/manufact-test/nomusic/actions/runs/51565399291) SUCCESS, marker `A1_497_PRIVATE_SPOOL_READY`; **не считать root receipt или publication**.
- Protected promotion request в `feature/android-main-update-center-20261220`, SHA `6de2f4869ee6a70770d78da6232f1a8c03112b8e`; [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116) **preflight SUCCESS, owner environment `android-stable-production` WAITING**. Единственное действие владельца: **Review deployments → Approve and deploy**.
- **Public Stable пока по-прежнему CELIKOM 100.16 / 24025644**, HONOR 50 обновлён до 100.16 по прежнему TXT. Нельзя считать 100.17 опубликованной до успешных owner review, root Floki import, HTTPS SHA/size check, timer restore и no-op cleanup.
- **После кнопки owner** проверить exact protected approval SUCCESS и автоматически записанный `.github/release/android-a1-customer-stable.json`; выполнить штатную root-публикацию из [A1-497 procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md), сравнить immutable/generic APK/JSON по HTTPS, очистить временный maintenance payload no-op.
- Не менять ID-A, `publisherTrackIdForState/publisherForAction/windowVersionStatus/canSuggestWindow/canUploadWindow`, общие статусы и доступность кнопок, audio/GOLD/FileInfo strict join, Windows, backend/API/admin, A1-514 first-install. A1-522 **не доказывает runtime ID-B до нового TXT с HONOR 50 100.17**. После OTA владельцу собрать полный diagnostic TXT и проверить exact ID/title/artist/album одного выбранного Current Period, без соседнего prefetch.
- Подробная версия до approval: [A1-523 release handoff](CELIKOM-A1-523-10017-OWNER-APPROVAL-WAITING-20261224.md).

---

## 24.12.2026 — A1-522: ID-B EXACT SOURCE PARENT / DISTINCT CHILD; SOURCE-ONLY, СТОП ПЕРЕД ВЫПУСКОМ

- **Public Stable по-прежнему 100.16 / 24025644** на HONOR 50. Свежая диагностика `CELIKOM-A1-Diagnostics-1798105296412.txt` подтвердила 100.16, исправление A1-518 и новый конкретный блокер: 13 уникальных точных Child call proofs отклонялись `CHILD_BIRTH_ORIGINAL_PARENT_LINK_NOT_EXACT`; 84 проверки Period, 0 полных ID-B.
- **A1-522 source-only correction в `main`**: Source constructor original parent MediaItem и подписанный Child invocation MediaItem могут быть разными объектами. ID-B теперь разрешает такую пару **только** при точном `Source/Wrapper/owner/configuration` (Java reference identity), без конфликтов/потерянных ссылок; в ledger записывается настоящий parent item исходного Source, а Child item отдельно аутентифицирован прежними проверками. Нет value/time/title/snapshot fallback.
- Добавлены fail-closed JVM regressions. Source/JVM/golden [51562284372](https://github.com/manufact-test/nomusic/actions/runs/51562284372) **SUCCESS**. Independent Android/source [51562284186](https://github.com/manufact-test/nomusic/actions/runs/51562284186) **запущен, конечный итог проверить**. Owner build workflow [51562284126](https://github.com/manufact-test/nomusic/actions/runs/51562284126): validation SUCCESS, `build-and-deliver` SKIPPED — **APK НЕ СОБИРАЛИ**.
- **Текущий стоп:** пользователь запросил подготовить и остановиться для сверки. **Не собирать, не подписывать, не поднимать versionCode, не запускать Floki/OTA и не трогать админку до отдельного прямого разрешения.** Не выдавать source PASS за runtime ID-B. ID-A, статусы/CTA, FileInfo strict join, audio/Player, Windows, A1-514 — неприкосновенны.
- Полные доказательства и изменения: [A1-522 SOURCE ONLY HANDOFF](CELIKOM-A1-522-10016-IDB-EXACT-SOURCE-PARENT-DISTINCT-CHILD-SOURCE-ONLY-20261224.md). После отдельного разрешения — только штатная A1-497 release процедура; затем полный новый TXT HONOR 50 для проверки ID-B и следующего фактического барьера. Админка исключительно после 100% результата и новой команды владельца.

---

## 24.12.2026 — A1-521: HONOR 50 100.16 УСТАНОВЛЕНА; ЖДЁМ ДИАГНОСТИКУ ID-B

- **Владелец лично сообщил, что 100.16 установилась на HONOR 50.** Это подтверждение установки со слов владельца; свежего диагностического TXT **ПОКА НЕТ**, поэтому end-to-end ID-B и `versionCode` в новом TXT ещё не проверены. НЕ отправлять владельца повторно устанавливать версию.
- Public Stable = **CELIKOM 100.16 / `24025644`**; build/verify/staging/owner approval/root publication/cleanup — все SUCCESS, всё закрыто, нет pending root операций.
- **СТОП до диагностики:** следующий чат сначала читает проект, [новый handoff A1-521](CELIKOM-A1-521-10016-HONOR50-INSTALLED-IDB-READONLY-DIAGNOSTIC-PENDING-20261224.md), исходное разделение ID-A/ID-B из A1-508 (§1 и §7), исходники A1-518, release docs и ждёт полный TXT. Ни одного изменения кода, сборки, OTA, админки или кнопок до файла.
- **ID-A строго неприкосновенен:** определение текущей песни, проверка версии CELIKOM, статусы «найдено/не найдено», «есть/нет», вся видимость/доступность/открытие двух кнопок «Загрузить версию»/«Предложить песню» и все существующие действия/проверки. ID-B не участвует ни в одной из этих функций.
- **ID-B лишь второй публичный Yandex Track ID, сейчас только read-only диагностика.** Позже и только с отдельным разрешением — идентификация записи в админке и две *внутренние* зелёные отметки «уже предложена» и «уже загружена», **не общие статусы и не условия доступности кнопок**. Не подключать к админке заранее.
- Узкий A1-518 source fix в 100.16 касается отличающегося Wrapper конструктора Descriptor. Это ещё не доказательство корректного ID-B для выбранного MediaItem. Последняя диагностика до фикса (100.15) имела 146 попыток, 0 exact ID-B, 22 `A1513_IDB_CHILD_WRAPPER_REFERENCE_NOT_EXACT`, 20 поздних DataSource stored. **100.16 пока не диагностировали.**
- Типографика «к установке» с NBSP уже исправлена в опубликованной 100.15 и сохранилась в 100.16. Не повторять.
- **Единственное следующее действие — ждать диагностику владельца, после получения внимательно разобрать и только потом определять следующий этап.**

---

## A1-520 — CELIKOM 100.16 / 24025644 PUBLIC STABLE (24.12.2026)

- **Публичная версия 100.16 / `24025644` действительно опубликована** через A1-497 secure procedure, подписана постоянным owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, установка `UPDATE_EXISTING`.
- **Точный source/build commit:** `a61e4487e7e6c69018b4b0e7f1d0d3de453f962a`. Одна подписанная приватная сборка [51549079214](https://github.com/manufact-test/nomusic/actions/runs/51549079214) SUCCESS attempt 1; APK SHA-256 `9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a`, размер **72 568 870 bytes**.
- Source-only validation [51548874626](https://github.com/manufact-test/nomusic/actions/runs/51548874626) SUCCESS; owner preflight [51548874697](https://github.com/manufact-test/nomusic/actions/runs/51548874697) SUCCESS; tagged Android compile/JVM [51549079153](https://github.com/manufact-test/nomusic/actions/runs/51549079153) SUCCESS.
- **Независимая точная проверка APK:** [51550360297](https://github.com/manufact-test/nomusic/actions/runs/51550360297) SUCCESS, pinned owner artifact ID `17753891024` digest `e1453c1b78146472a0dec44ad59b415ba601e3ac31a98d22c70459ecb6790f6d`; verified metadata artifact ID `17752303903` digest `aae1febe82295040a4aa414f0f2c75787dcae74417c96854bfac81386edbf847`.
- **Изолированное Floki CI staging:** [51550468127](https://github.com/manufact-test/nomusic/actions/runs/51550468127) SUCCESS, `A1_497_PRIVATE_SPOOL_READY`; это не root receipt и не публичная публикация.
- **Защищённое одобрение владельца:** [51552579782](https://github.com/manufact-test/nomusic/actions/runs/51552579782) SUCCESS, `android-stable-production`; exact owner approval marker автоматически записан в `main` с versionCode 24025644, sourceRun 51549079214, точным SHA. Дополнительного approve не нужно.
- **Root import, verified owner-only HTTPS receipt, GitHub approval и public OTA:** [51555109271](https://github.com/manufact-test/nomusic/actions/runs/51555109271) SUCCESS. Подтверждены `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_518_10016_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED` и `A1_518_10016_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer проверен active после публикации.
- **Обязательная очистка выполнена:** временный publisher заменён safe no-op в `.github/deploy/floki-maintenance-request.sh` (commit `0243d4d6a61c2663739ba15f397689119df3d2e5`); [51555778660](https://github.com/manufact-test/nomusic/actions/runs/51555778660) SUCCESS, `A1_518_10016_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`, `FLOKI_MAINTENANCE_OPERATION_OK`. Ни одного pending root payload.
- Публичные HTTPS адреса: `https://celikom.com/updates/android/a1-stable.json`; immutable exact APK `https://celikom.com/releases/android/a1/24025644-9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a.apk`; generic stable `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Root проверил фактический SHA/размер публичных APK и идентичность manifest.
- **HONOR 50 — приёмка 100.16 ещё НЕ подтверждена.** Последняя установленная версия по TXT пользователя — **100.15 / 24025643** (`CELIKOM-A1-Diagnostics-1798100975625.txt`). Пользователь ставит 100.16 **только через CELIKOM → Обновления → Скачать и установить**, без ручного APK, uninstall или очистки данных.
- После OTA: включить «Мою волну», последовательно 10–15 разных песен (часть 15–20 сек.), выгрузить **полный свежий TXT**, проверить `version_code=24025644`, `A1_513_IDB_CHILD_CALL_PROOF`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, точную связь public ID-B+title+artist+album с выбранным Track/MediaItem и реальным Period, setter epochs, предзагрузку/смещение и архив seq/drop. **ID-B не признан исправленным до реальной диагностики HONOR 50**.
- A1-518 исправляет **только read-only ID-B**: разный Wrapper конструктора Descriptor допускается как предварительное свидетельство при точном descriptor/child/source, окончательный ID-B требует Factory/DataSource/Period/MediaItem и FileInfo issuer. **Не менять ID-A, availability/status, основные кнопки, аудио/Player, строгий FileInfo, Windows, backend/API/admin или зелёные статусы**. Админка закрыта до отдельной команды владельца.
- Мелкая типографика `к\u00a0установке` (реальный NBSP) уже включена в 100.15 и сохранена в 100.16, повторной правки не требуется.

**Current release handoff:** [A1-520 — 100.16 published, HONOR 50 diagnostic pending](CELIKOM-A1-520-10016-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md). All older pending-approval headings below are historical.

---

## 24.12.2026 — CELIKOM 100.16 / 24025644 SIGNED; PROTECTED OWNER APPROVAL WAITING

- **Официальный Public Stable пока 100.15 / 24025643.** HONOR 50 на 100.15, ID-B не доказан.
- Новая подписанная 100.16 / `24025644` содержит только ранее проверенный A1-518 ID-B distinct Descriptor constructor Wrapper fix; build [51549079214](https://github.com/manufact-test/nomusic/actions/runs/51549079214) SUCCESS, source `a61e4487e7e6c69018b4b0e7f1d0d3de453f962a`; APK SHA `9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a`, size 72 568 870, persistent owner signer, `UPDATE_EXISTING`.
- Independent verify [51550360297](https://github.com/manufact-test/nomusic/actions/runs/51550360297) **SUCCESS**, isolated Floki CI staging [51550468127](https://github.com/manufact-test/nomusic/actions/runs/51550468127) **SUCCESS**, `A1_497_PRIVATE_SPOOL_READY`.
- Protected owner approval [51552579782](https://github.com/manufact-test/nomusic/actions/runs/51552579782): preflight **SUCCESS**, `approved-publication` **WAITING** for `android-stable-production`. **Next and ONLY owner action:** `Review deployments → Approve and deploy` in run 51552579782.
- After «нажал», verify approval SUCCESS and exact marker; then do root-authenticated Floki import/HTTPS publish, safe no-op cleanup, verify timer; never claim Stable public from staging alone. [Full A1-519 handoff](CELIKOM-A1-519-10016-SIGNED-CANDIDATE-AWAITING-OWNER-APPROVAL-20261224.md).
- Prior instructions to avoid release in A1-518 were superseded by explicit owner authorization for this single 100.16 candidate only. ID-A, buttons/status, audio, admin/API, FileInfo and Windows remain protected. ID-B runtime acceptance still pending.

---

## 24.12.2026 — CELIKOM 100.16 / 24025644 SIGNED A1-518 OWNER CANDIDATE AUTHORIZED

- Owner explicitly approved new signed diagnostic 100.16 / `24025644` on top of current Public Stable **100.15 / 24025643**. Prior A1-518 source-only hold below is superseded **only for this approved release**. No permission for ID-A, audio, buttons, FileInfo strict join, Windows, admin/API changes.
- A1-518 exact Descriptor constructor-wrapper ID-B fix is ready in `main`: `e467037493b26371de9015f7568fb28d97368a35`, `6d2c582828d709d415b6a4839d5225cee4f2aa47`, `bf44d5a684cd5cc632d591eefee1c4857afa6550`. Distinct ctor Wrapper is a provisional Child witness, never an identity grant. Final selected Period still requires exact Factory/DataSource/MediaItem and public ID evidence.
- **Prebuild SUCCESS:** source & JVM [51548874626](https://github.com/manufact-test/nomusic/actions/runs/51548874626) and owner workflow validation [51548874697](https://github.com/manufact-test/nomusic/actions/runs/51548874697); latter's `build-and-deliver` was skipped because no tag.
- **Current next step:** exactly one owner-private build via this main commit marker `[build-only-a1-497]`; source SHA must match. Then independently verify signed APK, isolated Floki CI stage, protected owner approval request on `feature/android-main-update-center-20261220`. Only owner action is `Review deployments → Approve and deploy` in exact GitHub run. **No publication before owner approval.**
- Existing package `pro.celikom.yandex.nativeclonelab`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING` only. No A1-514 first-install path.
- 100.16 is a **runtime ID-B verification candidate**, not proof of correct ID-B. After eventual OTA on HONOR 50, review `A1_513_IDB_CHILD_CALL_PROOF`, `A1_513_IDB_CHILD_BIRTH`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, public ID/title/artist/album, prefetch and diagnostics seq/drop. Do not touch admin until separately instructed.

---

## 24.12.2026 — A1-518 ID-B distinct QAa ctor Wrapper: SOURCE-ONLY FIX, STOP BEFORE RELEASE

- **Текущий Public Stable = 100.15 / 24025643**, подтверждён установленным на HONOR 50 по свежему `CELIKOM-A1-Diagnostics-1798100975625.txt`. ID-B всё ещё 0 end-to-end successes.
- 100.15 доказала работу late DataSource (20 exact selected Period), но все 22 Child call proofs отклонялись из-за ложного предположения равенства Wrapper конструктора QAa и выбранного Child.
- A1-518 source-only исправляет именно эту проверку: отдельный Wrapper конструктора не подменяется Wrapper выбранного Child; по-прежнему требуются единый точный Descriptor, исторический Source/Setter epoch, оригинальный Factory/nested DataSource и выбранный Period/MediaItem. Тесты на sibling/prefetch и конфликты добавлены.
- **Коммиты в `main`:** `e467037493b26371de9015f7568fb28d97368a35` (ID-B source trace), `6d2c582828d709d415b6a4839d5225cee4f2aa47` (provisional Child proof), `bf44d5a684cd5cc632d591eefee1c4857afa6550` (JVM regressions).
- Source/JVM/golden safety [51547655686](https://github.com/manufact-test/nomusic/actions/runs/51547655686) **SUCCESS**; independent Android Java compile / JVM and protected ID-A,status,admin,audio contract [51547655795](https://github.com/manufact-test/nomusic/actions/runs/51547655795) **SUCCESS**. No APK / no OTA.
- **Запрет пользователя: НИКАКИХ APK, build-only markers, owner-approval selectors, OTA, публикации или повышения версии до отдельной команды.** После проверки тестов остановиться. ID-A, кнопки, аудио, FileInfo strict join, Windows, API/admin не менять.
- Документ: [CELIKOM A1-518 source-only corrective handoff](CELIKOM-A1-518-10015-IDB-DISTINCT-DESCRIPTOR-CONSTRUCTOR-WRAPPER-SOURCE-FIX-20261224.md). Типографическая правка `к\u00a0установке` выполнена в опубликованной 100.15 (NBSP, U+00A0).

---

## A1-517 — CELIKOM 100.15 / 24025643 PUBLIC STABLE (24.12.2026)

- **Publication verified:** owner-approved exact diagnostic 100.15 / `24025643`, `UPDATE_EXISTING`, package `pro.celikom.yandex.nativeclonelab`, persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Source commit:** `f3da3c1f70c25945c40940a8f4199da1d3e9dd77`; owner-signed build [51540809545](https://github.com/manufact-test/nomusic/actions/runs/51540809545) SUCCESS; APK size **72 568 870 bytes**; SHA-256 `910100aba236be14d0a6c056dfe4f91fb7254e00b3e6290bc3eda3df9fd13ac0`; private artifact `17750051729`.
- **Gate results:** source-only [51540628430](https://github.com/manufact-test/nomusic/actions/runs/51540628430) SUCCESS; independent signed APK verification [51541783888](https://github.com/manufact-test/nomusic/actions/runs/51541783888) SUCCESS, metadata artifact `17749544326`; isolated Floki CI stage [51541995382](https://github.com/manufact-test/nomusic/actions/runs/51541995382) SUCCESS.
- **Owner approval:** protected run [51542124408](https://github.com/manufact-test/nomusic/actions/runs/51542124408) SUCCESS; reviewer approved `android-stable-production`; exact owner marker was written to `main`. Do not request second approval.
- **Root publication:** [51544137601](https://github.com/manufact-test/nomusic/actions/runs/51544137601) SUCCESS. Exact GitHub build and verify artifacts imported to root-side spool; owner-only root HTTPS receipt and independent GitHub deployment approval verified. Markers `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_516_10015_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_516_10015_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`. Root timer restored active.
- **Cleanup:** safe no-op `.github/deploy/floki-maintenance-request.sh` commit `49afd0b19485a1f17ea053838f47a89cf3fd1a27`; maintenance cleanup [51544747800](https://github.com/manufact-test/nomusic/actions/runs/51544747800) SUCCESS and marker `A1_516_10015_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`. No pending root operation.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`; immutable exact APK: `https://celikom.com/releases/android/a1/24025643-910100aba236be14d0a6c056dfe4f91fb7254e00b3e6290bc3eda3df9fd13ac0.apk`; generic stable APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. Root independently checked public exact SHA and size.
- **HONOR 50: 100.15 NOT YET INSTALLED/TESTED.** Phone's last confirmed version is 100.14 / `24025642`, diagnosed in `CELIKOM-A1-Diagnostics-1798097814847.txt`. After owner installs 100.15 through built-in Update Center, request one fresh complete TXT from 10–15 My Wave song selections (some 15–20 seconds). Check actual device versionCode and `A1_513_IDB_CHILD_CALL_PROOF.reason`, `A1_516_IDB_SELECTED_READ_DATASOURCE`, `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, public ID/title/artist/album same song, sibling/prefetch isolation and critical archive seq/drop counts.
- **Do not declare ID-B fixed.** A1-516 provides additional diagnostics, not proven ID-B runtime success. ID-A, availability/status, buttons, FileInfo strict join, audio, Windows and admin remain untouched. No admin/green marks before separately approved post-proof task.


**Current release handoff:** [A1-517 — 100.15 published, HONOR 50 diagnostic pending](CELIKOM-A1-517-10015-PUBLISHED-OTA-AND-IDB-PHONE-ACCEPTANCE-20261224.md). All older TOP sections below are historical and superseded on current release state.

---

## 24.12.2026 — CELIKOM 100.15 SIGNED DIAGNOSTIC; OWNER APPROVAL WAITING

- **User explicitly authorized next diagnostic OTA 100.15 / `24025643`.** Owner-signed private build [51540809545](https://github.com/manufact-test/nomusic/actions/runs/51540809545) SUCCESS, source SHA `f3da3c1f70c25945c40940a8f4199da1d3e9dd77`; package `pro.celikom.yandex.nativeclonelab`, signer original `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Exact APK: SHA-256 `910100aba236be14d0a6c056dfe4f91fb7254e00b3e6290bc3eda3df9fd13ac0`, size **72 568 870 bytes**. Private artifact ID `17750051729` (`celikom-a1-497-24025643-update-center-owner-test-private`).
- Independent signed APK verification [51541783888](https://github.com/manufact-test/nomusic/actions/runs/51541783888) SUCCESS; isolated Floki CI stage [51541995382](https://github.com/manufact-test/nomusic/actions/runs/51541995382) SUCCESS. These are NOT root/public release.
- Protected owner approval request [51542124408](https://github.com/manufact-test/nomusic/actions/runs/51542124408) has `verify-owner-request` SUCCESS and `approved-publication` WAITING on environment `android-stable-production`. **Only next owner action:** `Review deployments → Approve and deploy` in that run. Do NOT ask user to Run workflow, install manually or upload an APK.
- After actual approval, check request SUCCESS and marker in `main`, then follow [A1-497 standard release](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md) for exact root import/HTTPS publication via one-time Floki maintenance request, verification, no-op cleanup. Root timer must be active. Never claim Public Stable 100.15 until those checks pass.
- 100.15 changes ONLY A1-516 ID-B read-only proof reason and late DataSource diagnostic plus the NBSP typography `к\u00a0установке`; no ID-A, audio, statuses/buttons, FileInfo strict join, admin or Windows changes. ID-B remains UNPROVEN until new phone TXT. Current actual Public Stable remains 100.14; HONOR 50 installed 100.14 via OTA and exported `CELIKOM-A1-Diagnostics-1798097814847.txt`.

---

## CURRENT BUILD — 24.12.2026: CELIKOM 100.15 / 24025643 SIGNED OTA DIAGNOSTIC CANDIDATE

- **Authorised by owner:** build and publish next 100.15 diagnostic OTA via standard [A1-497 secure procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md). Owner action is **only Review deployments → Approve and deploy** when protected run is ready.
- Public Stable remains **100.14 / 24025642** until root publication is independently proven. HONOR 50 **100.14 installation confirmed** by `CELIKOM-A1-Diagnostics-1798097814847.txt`; ID-B remains 0 exact/0 complete in the last phone trace.
- **A1-516 changes:** exact ID-B Child proof rejection reason and selected current Period/SLOT_B late DataSource read-only witness. No ID-A, audio, Player, FileInfo strict join, status/buttons, admin, Windows changes. Small UI copy-only nonbreaking space `к\u00a0установке`.
- **Source gates for 100.15 passed:** [51540628430](https://github.com/manufact-test/nomusic/actions/runs/51540628430) SUCCESS; owner workflow source validation [51540628463](https://github.com/manufact-test/nomusic/actions/runs/51540628463) SUCCESS with build job SKIPPED. Core A1-516 Android Java/JVM source-only [51539182334](https://github.com/manufact-test/nomusic/actions/runs/51539182334) SUCCESS.
- **Next action:** one tagged `[build-only-a1-497]` main commit for private signed owner build. Pin its exact source SHA/build run/APK SHA, independently verify with owner-stage selector, isolated Floki stage, protected owner approval branch, one authenticated root import + publication, HTTPS/SHA checks and cleanup; do not skip gates.
- **Do not declare ID-B fixed until new 100.15 phone TXT** shows accurate public ID+title+artist+album for the selected song and no next-track contamination. Keep admin disconnected.

---

## TOP / 24.12.2026 — A1-516 ID-B SOURCE-ONLY DIAGNOSTIC PREPARED; NO APK / NO OTA APPROVAL

- **HONOR 50 установил 100.14 / `24025642`**, свежий TXT `CELIKOM-A1-Diagnostics-1798097814847.txt` подтвердил first launch after update. До этого подтверждения предыдущие блоки ниже считали установку ожидаемой — теперь они исторические.
- Результат диагностики A1-513: `join_attempts=105`, `exact_chains=0`, `complete_successes=0`; нет доказанного ID-B для title/artist/album. В read-only callback наблюдались выбранные MediaItem, но `CHILD_CALL_PROOF` без точного свидетельства и ранний `PREPARED_PERIOD` без DataSource. Критический архив: 289 records / dropped 0.
- **Текущий source-only fix A1-516 в `main`:** `431c096845fc0012da24d179e119c38cf80dbb65` + защитная правка golden test `590629d75cd6c3bfb30d72393b125428b86d37e7`. Две read-only диагностики: подробный `A1_513_IDB_CHILD_CALL_PROOF.reason` и `A1_516_IDB_SELECTED_READ_DATASOURCE` при точном current Period/SLOT_B + выбранном MediaItem после открытия Source. JVM-тесты для позднего exact DataSource и fail-closed соседних Period.
- **Подробно:** [CELIKOM A1-516 source-only diagnostic](CELIKOM-A1-516-10014-IDB-SOURCE-DIAGNOSTIC-PENDING-OTA-20261224.md). Исходное ТЗ и запреты A1-508 не меняются.
- Source-only gate `51539182352` — SUCCESS; частный owner workflow `51539182372` — validation SUCCESS, `build-and-deliver` SKIPPED. Независимую source/JVM компиляцию `51539182334` проверить по завершении: НЕ утверждать PASS без готового результата.
- **Запрет на выпуск:** пользователь прямо сказал пока не собирать и не публиковать. Не запускать APK/workflow_dispatch, не ставить `[build-only-a1-497]`, не менять versionCode, release selectors, Floki или approval. После source-test результатов сообщить пользователю, какие изменения готовы и запросить отдельное разрешение на **следующий** подписанный диагностический OTA.
- Маленькая правка текста Update Center: `к установке` неразрывно в следующем одобренном релизе; пока UI не меняли. ID-A, кнопки/статусы, аудио, FileInfo strict join, API/admin, Windows — нельзя менять.
- **Админка закрыта.** ID-B считается незавершённым до подтверждения real phone runtime exact chain и отдельной команды пользователя.

---

## TOP / АКТУАЛЬНО НА 24.12.2026 — CELIKOM 100.14 PUBLIC STABLE; HONOR 50 OTA ПРИЁМКА ОЖИДАЕТСЯ; A1-513 ID-B НЕ ЗАКОНЧЕН

**Основное ТЗ ID-A / ID-B:** [CELIKOM A1-508](CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md). **Актуальный релиз и точка продолжения:** [CELIKOM A1-515 — 100.14 опубликована, проверка ID-B на HONOR 50](CELIKOM-A1-515-10014-PUBLISHED-OTA-AND-IDB-RUNTIME-HANDOFF-20261224.md). Исторический анализ и диагностические требования: [A1-513](CELIKOM-A1-513-10013-MEDIAITEM-WITNESS-GAP-AND-NEXT-IDB-DIAGNOSTIC-HANDOFF-20261223.md).

- **Public Stable: CELIKOM 100.14 / versionCode `24025642`**, signed `UPDATE_EXISTING`. До новой диагностики с HONOR 50 считать телефон на предыдущей подтверждённой 100.13 / `24025641`, а не автоматически на 100.14.
- Signed product build commit `1f7809b0a377b5e7cdd57c56c6a8867edd045b5e`, owner build [51453032697](https://github.com/manufact-test/nomusic/actions/runs/51453032697) SUCCESS; exact APK verification [51454579690](https://github.com/manufact-test/nomusic/actions/runs/51454579690) SUCCESS.
- CI stage [51534157356](https://github.com/manufact-test/nomusic/actions/runs/51534157356), protected owner approval [51534301296](https://github.com/manufact-test/nomusic/actions/runs/51534301296), root HTTPS publication [51535894546](https://github.com/manufact-test/nomusic/actions/runs/51535894546), no-op cleanup [51536459695](https://github.com/manufact-test/nomusic/actions/runs/51536459695) — **SUCCESS**.
- Exact APK SHA-256 `99283a9a820a4738bfa4c1791b97dbd0b4441de18968ac68939db06adce5e713`; size 72 564 774 bytes; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. No pending Floki maintenance.
- Новая версия публикует только ранее разработанный изолированный read-only ID-B диагностический контур: точный Current Period/SLOT_B → Source → Track → Wrapper/Album → child MediaItem, ID из оригинального FileInfo API и metadata выбранного MediaItem. Совпадение ID с title/artist/album **ещё не доказано на телефоне**.
- **Следующий шаг владельца:** CELIKOM → Обновления → Проверить обновления → Скачать и установить; послушать несколько треков в «Моей волне» и прислать свежую диагностику.
- **Передача чата 24.12.2026:** владелец самостоятельно обновляет HONOR 50 до 100.14, слушает в «Моей волне» подряд 10–15 разных треков (часть по 15–20 секунд), прикрепляет **полный новый TXT-файл диагностики** в следующий чат. Новый ассистент сначала знакомится с A1-508, A1-513 и A1-515 и **ждёт файл, ничего не меняя, не публикуя и не начиная повторный анализ**. Затем проверяет версию `24025642`, ID-B ↔ exact selected Track/MediaItem ↔ title/artist/album, prefetch, epochs 3/12/16/17, seq/revision/critical archive. Подробный протокол добавлен в A1-515.
- **Следующий шаг разработчика:** разобрать реальную A1-513 диагностику 100.14: exact joins, ID + title/artist/album одного выбранного MediaItem, missing setter epochs 3/12/16/17, prefetch и seq/revision/dropped archives; при необходимости точечно исправить только ID-B и снова выпустить OTA через стандартную защищённую цепочку. Не объявлять задачу завершённой до проверки.
- **ЗАПРЕТЫ:** не трогать ID-A, song detection, наличие версии, общие статусы, доступность кнопок, audio/Player/patch/MediaSession/My Wave, FileInfo strict join/network, Windows, backend, API, админку. Только `main`; approval branch используется исключительно для защищённого запроса владельца. Админку подключать только по отдельному прямому заданию после повторной проверки ID-B.
---

; эта запись заменена релизом 100.10

**Текущая инструкция:** [`CELIKOM-A1-506-1009-PUBLISHED-OTA-AND-NEXT-RELEASE-HANDOFF-20261223.md`](CELIKOM-A1-506-1009-PUBLISHED-OTA-AND-NEXT-RELEASE-HANDOFF-20261223.md). Более старые блоки ниже — история, даже если в их заголовках есть LATEST/CURRENT.

- **Public Stable: CELIKOM 100.9 / Android versionCode `24025637`**. Подписанный APK из `main`: build [51172883143](https://github.com/manufact-test/nomusic/actions/runs/51172883143), source `64cc5fe4ddd76fa0c114756efdc78d6f1ab95464`, SHA-256 `2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d`, размер **72 540 198 байт**; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Independent verification [51174581790](https://github.com/manufact-test/nomusic/actions/runs/51174581790) PASS; isolated Floki stage [51174817864](https://github.com/manufact-test/nomusic/actions/runs/51174817864) PASS; root-owned private HTTPS receipt verified. Actual owner approval [51186580015](https://github.com/manufact-test/nomusic/actions/runs/51186580015) **SUCCESS**, reviewer `manufact-test`, protected environment `android-stable-production`. Approved marker `.github/release/android-a1-customer-stable.json` committed in `main`.
- **Floki root publication:** [51187947246](https://github.com/manufact-test/nomusic/actions/runs/51187947246) **SUCCESS**: root verified real GitHub approval, immutable APK SHA/size, private origin receipt, public immutable and generic APK, stable HTTPS manifest and restored active root timer. Log markers: `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_497_ROOT_PUBLICATION_COMPLETE`, `A1_497_PUBLIC_HTTPS_FEED_VERIFIED`, `A1_497_ROOT_TIMER_RESTORED_ACTIVE`.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`. Immutable APK: `https://celikom.com/releases/android/a1/24025637-2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d.apk`. Generic URL: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- **Post-publication cleanup:** `.github/deploy/floki-maintenance-request.sh` возвращён в безопасный **no-op** commit `ac81eb6e0863d2ac38f36b68dbc608206767dd63`; confirmation [51189484270](https://github.com/manufact-test/nomusic/actions/runs/51189484270) **SUCCESS**. Не оставлять активный root-promotion payload в репозитории.
- **Владелец ещё НЕ подтвердил установку и поведение 100.9 на HONOR 50.** Следующий чат ничего не правит, не публикует и не запускает сборки до его диагностики TXT, скриншотов и списка правок. При реальной OTA использовать только CELIKOM → Обновления → Проверить обновления → Скачать и установить. Никаких APK вручную, uninstall/очистки данных.
- **Эталон UI/поиска:** 100.2 / `24025630` / `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`. Восстановлены Start/Stop, «Загрузить версию», «Предложить песню», нет «Вернуть оригинал»; canonical public Yandex Track ID, не внутренний MediaSession ID `93`. Истинное поведение поиска, My Wave, NOT_INDEXED, кнопок и admin подтверждать по новой диагностике, не считать runtime QA доказанной зелёными тестами.
- **Выпуск следующих версий:** только product source в `main`; новое значение versionCode должно быть **строго больше `24025637`** (условно `24025638`/100.10 только после постановки задачи). Собирать и stage/publish должен помощник, используя штатный marker `[build-only-a1-497]`, exact owner-stage, Floki-stage, root receipt, protected promotion через разрешённую только для review ветку `feature/android-main-update-center-20261220`. **Единственное обязательное действие владельца в GitHub — `Review deployments → Approve and deploy`. Никаких `Run workflow`.** Полный проверенный порядок описан в новом handoff.
- MAIN/GOLD `24025620`, аудиоядро, FileInfo strict join/network, Windows, server/admin, существующий OTA механизм и оригинальные подписанные файлы/SHA не менять без прямого задания. Следующий шаг — дождаться от владельца диагностики и задач, сначала проанализировать их.

---
## HISTORICAL HANDOFF — 23.12.2026 · CELIKOM 100.9 signed and root-staged; superseded by 100.10

**Прочитать первым:** [CELIKOM-A1-506-1007-UI-REGRESSION-AND-PUBLIC-TRACK-ID-HANDOFF-20261222.md](CELIKOM-A1-506-1007-UI-REGRESSION-AND-PUBLIC-TRACK-ID-HANDOFF-20261222.md). Затем этот файл, [A1-497 root/release gates](CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md) и [APK version ledger](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md).

- **Точная UI-цель:** CELIKOM 100.2 / Android `24025630` / commit `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`. В текущем main `ORIGINAL_HTML` и `NATIVE_JS` совпадают с 100.2: Start, Stop, Upload, Suggest; Restore button и WebView handler отсутствуют.
- Canonical public ID из Yandex Media URI сохраняется; MediaSession ID `93` остаётся внутренним. Metadata search сохранён, но поиск/определение песен ещё нужно подтвердить на HONOR 50; raw MediaSession fallback не восстанавливать.
- **Public Stable 100.8 / 24025636 имеет известную UI-регрессию** (лишняя Restore button). Не предлагать и не устанавливать её как исправленную версию.
- Source regression [51165738660](https://github.com/manufact-test/nomusic/actions/runs/51165738660) PASS. Updated source-only 100.9 gate [51171206190](https://github.com/manufact-test/nomusic/actions/runs/51171206190) PASS: prebuild, Python contracts, JVM and WebView JS. Logs confirm 16 public Track ID cases, 277 current-song/state cases and 215 presence/CTA cases, including A-B-A and 16 My Wave switches. No product source changed after this run.
- Owner-private source validation [51172208015](https://github.com/manufact-test/nomusic/actions/runs/51172208015) PASS; its `build-and-deliver` was skipped on push as intended.
- Actual owner-signed 100.9 build [51172883143](https://github.com/manufact-test/nomusic/actions/runs/51172883143) SUCCESS on `main`, source `64cc5fe4ddd76fa0c114756efdc78d6f1ab95464`; selected APK SHA-256 `2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d`, size `72,540,198` bytes. A second duplicate build [51173009045](https://github.com/manufact-test/nomusic/actions/runs/51173009045) also completed but is not selected for staging/promotion.
- Release contract [51171206360](https://github.com/manufact-test/nomusic/actions/runs/51171206360) PASS. Offline delivery/approval safety [51171527039](https://github.com/manufact-test/nomusic/actions/runs/51171527039) PASS on latest main after test-fixture correction.
- Прямой Gradle run [51165420484](https://github.com/manufact-test/nomusic/actions/runs/51165420484) без штатного XAPK private-target generator не является доказанным product blocker: официальный owner workflow генерирует `PrivateMediaItemSessionProducerTarget.java` и другие private targets перед Gradle, затем удаляет их. Не добавлять заглушки/генерированные файлы в Git.
- Старый source-only run [51165422878](https://github.com/manufact-test/nomusic/actions/runs/51165422878) падал на stale `24025635`; активный workflow теперь pinned на `24025637`, его новый run [51171206190](https://github.com/manufact-test/nomusic/actions/runs/51171206190) PASS.
- **CELIKOM 100.9 / versionCode 24025637 is now the selected private candidate.** All four main build/source pins are aligned and passed. Owner-stage selector pins build run `51172883143`, source `64cc5fe4ddd76fa0c114756efdc78d6f1ab95464`, SHA `2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d`; independent verification [51174581790](https://github.com/manufact-test/nomusic/actions/runs/51174581790) PASS. Floki isolated staging [51174817864](https://github.com/manufact-test/nomusic/actions/runs/51174817864) PASS. Root import [51179040076](https://github.com/manufact-test/nomusic/actions/runs/51179040076) and live root audit [51179357121](https://github.com/manufact-test/nomusic/actions/runs/51179357121) PASS; root-owned HTTPS receipt confirms exact SHA/size/source. Historical APKs and MAIN/GOLD remain unchanged.
- Protected promotion request schema v2 now requires the exact accepted baseline `baseline_version_code=24025630` and `baseline_source_commit=8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`; both approval preflight and the Floki root importer verify that the build source descends from that commit. Legacy `baseline_24025625_ui_checked` requests are rejected; do not create a new request before exact build/verification/staging run IDs and APK SHA exist.
- Owner-stage and Floki-stage selector JSON now pin the exact selected 100.9 build and verification run IDs. Do not replace these pins or rebuild/re-sign between protected approval and root publication.
- Build, exact verification, Floki staging and root-owned private HTTPS receipt are already complete. The only remaining owner action is the protected GitHub deployment approval for the one exact 100.9 promotion run: **Review deployments → Approve and deploy**. After that, root publication and public HTTPS verification are performed by the pipeline; then owner installs only through in-app OTA.
- `.github/deploy/floki-maintenance-request.sh` is currently a one-shot root-only private staging request with the read-only artifact-token bridge. After protected approval it will be changed to the exact root-publication request, then restored to safe no-op and its execution verified. Root timer remains active.
- Доставка владельцу — только штатная OTA на HONOR 50: CELIKOM → Обновления → Проверить обновления → Скачать и установить. Никакого ручного APK, uninstall или очистки данных. После OTA — свежая диагностика и проверка song search/status/buttons/admin public ID.
- Не менять audio core, FileInfo network/strict join, server/admin, Update Center implementation, Windows или MAIN/GOLD `24025620`. Не закрывать задачу без подтверждения владельца и анализа свежей диагностики.

**Текущий этап:** 100.9 / 24025637 signed, independently verified, Floki-staged and root-owned private HTTPS receipt verified. Public Stable remains 100.8 / 24025636. Promotion request is the next internal step; after the protected run appears, the only owner action is **Review deployments → Approve and deploy**. Public publication and HONOR 50 OTA are still pending.

---


**Прочитать первым:** [CELIKOM-A1-506-1007-UI-REGRESSION-AND-PUBLIC-TRACK-ID-HANDOFF-20261222.md](CELIKOM-A1-506-1007-UI-REGRESSION-AND-PUBLIC-TRACK-ID-HANDOFF-20261222.md).

- Current Public Stable remains **CELIKOM 100.7 / Android 24025635**. No new APK or Stable publication was created.
- A1-506 source fix is in `main`; source commit: `b50cfc268de6434764644d7cf6cbb447c47385d9`.
- Unbound FileInfo UI candidates no longer become public IDs. Suggest/Upload/admin/notification actions require the source-bound public Yandex Track ID or canonical current-song Yandex URI ID. Internal MediaSession ID `93` remains internal.
- Metadata-only positive statuses without a source-bound public ID are hidden as UNKNOWN; NOT_INDEXED may still show NONE. «Вернуть оригинал» button, WebView action and native handler restored.
- Source-only workflow [51145421360](https://github.com/manufact-test/nomusic/actions/runs/51145421360) **SUCCESS**: prebuild gate, source contracts, Java 17 compilation, JVM regressions and WebView integration.
- Owner-private validation [51145421561](https://github.com/manufact-test/nomusic/actions/runs/51145421561) **SUCCESS**; `build-and-deliver` skipped on push. Main signing workflow version pins were then aligned to **24025636 / 100.8**; validation [51149528456](https://github.com/manufact-test/nomusic/actions/runs/51149528456) **SUCCESS**, build job skipped as intended.
- No changes to audio core, FileInfo network/strict join, Start/Stop, My Wave, server/admin schema, OTA updater, Windows or MAIN/GOLD `24025620`.
- **Сейчас действие владельца:** открыть [Main owner signing workflow](https://github.com/manufact-test/nomusic/actions/workflows/android-a1-497-owner-private.yml), выбрать branch `main` и нажать **Run workflow**. Workflow уже pinned на **24025636 / 100.8**. Он создаст private signed candidate; APK не скачивать и не устанавливать вручную. После успешного run дальнейшие exact verification, Floki staging/publication и OTA gates выполняю я.
- No manual APK, uninstall or data clearing. Device acceptance remains pending; do not close A1-506 until the owner confirms the real OTA and provides fresh diagnostics.

---

## HISTORICAL HANDOFF — 22.12.2026: CELIKOM 100.7 published; pre-A1-506 device gate

**Историческая техническая справка:** `docs/android/CELIKOM-A1-505-1006-FILEINFO-MEDIAITEM-STRICT-JOIN-AND-OTA-HANDOFF-20261222.md`.

### Подтверждённый релиз
- Public Stable: **CELIKOM 100.7 / Android versionCode `24025635`**.
- Exact signed APK SHA-256: `f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6`; size **72,540,198 bytes**.
- Package `pro.celikom.yandex.nativeclonelab`; persistent owner signer unchanged; `UPDATE_EXISTING`.
- Source/build from `main`: commit `c87fea3401260a3cfb1faf58277357d4d6d056bc`; build [51124676484](https://github.com/manufact-test/nomusic/actions/runs/51124676484) SUCCESS; source-only checks [51124676422](https://github.com/manufact-test/nomusic/actions/runs/51124676422) SUCCESS.
- Exact prepublication verification [51126185802](https://github.com/manufact-test/nomusic/actions/runs/51126185802) and isolated owner-data stage [51126378145](https://github.com/manufact-test/nomusic/actions/runs/51126378145) SUCCESS.
- Protected owner approval [51129145682](https://github.com/manufact-test/nomusic/actions/runs/51129145682) SUCCESS. Approval request pinned the exact main-built run/SHA; the accepted marker was recorded on `main`.
- Floki root publication [51130795471](https://github.com/manufact-test/nomusic/actions/runs/51130795471) SUCCESS. Root reverified the root-origin private HTTPS receipt and actual GitHub approval, then published the stable manifest and APK. Both immutable and generic public APK URLs returned HTTPS 200 and passed full SHA-256/size verification.
- Temporary Floki maintenance request restored to safe no-op; confirmation [51131178540](https://github.com/manufact-test/nomusic/actions/runs/51131178540) SUCCESS. Current `main` after restoration: `ea01159e0d9e33a26cb2f3cda4bb2d2865d32d92`.
- Stable feed: `https://celikom.com/updates/android/a1-stable.json`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025635-f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6.apk`.
- Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.

### Единственный следующий шаг — реальное OTA на HONOR 50
- Последняя документированная диагностика показывала `V24025634`; если эта версия ещё стоит на телефоне, ожидаемый переход — **24025634 → 24025635**.
- На существующей установке CELIKOM открыть **Обновления → Проверить обновления → Скачать и установить**.
- **Не скачивать APK вручную**, не удалять приложение и не очищать данные.
- После завершения сообщить результат и прислать свежую диагностику TXT. Проверить сохранность входа/данных, работу CELIKOM и оригинальных треков, Stop/Start и «Мою волну».
- Публикация 100.7 подтверждена сервером; функциональная приёмка на устройстве ещё НЕ подтверждена. Не объявлять A1-505 закрытой до реального OTA и анализа свежей диагностики.
- MAIN/GOLD `24025620`, Windows-пайплайн и музыкальное ядро не менялись в ходе этой публикации.

Исторические записи ниже сохранены; при конфликте ориентироваться на этот верхний блок и A1-505 handoff.
---

---

## HISTORICAL HANDOFF — 22.12.2026: CELIKOM 100.4 published; pre-OTA pending snapshot (superseded)

**Читать первым:** `docs/android/CELIKOM-A1-501-UI-TAP-HIGHLIGHT-AND-YANDEX-TRACK-ID-GUARD-HANDOFF-20261222.md`.

- Current public stable: CELIKOM **100.4** / Android `24025632`.
- Exact APK SHA-256: `b495fe8277d6b7dc5e75c09ae2311b9fc8e806114f07135fd23375e473bcf3d2`; size **72,540,198 bytes**; persistent owner signer unchanged.
- Source/build: `a2b260d6c3bc195617a18d089a689bd2a292fffa`; build [50903954984](https://github.com/manufact-test/nomusic/actions/runs/50903954984) SUCCESS; independent APK verification [50906241284](https://github.com/manufact-test/nomusic/actions/runs/50906241284) SUCCESS.
- PR [#163](https://github.com/manufact-test/nomusic/pull/163) merged to `main` at `7738e40cf43cae24dbceefdd17d1f58d020fdb6f`.
- Owner approval [50906531850](https://github.com/manufact-test/nomusic/actions/runs/50906531850) SUCCESS. Floki root publication [50998848655](https://github.com/manufact-test/nomusic/actions/runs/50998848655) SUCCESS; exact signed bytes, root-owned HTTPS receipt, GitHub approval and public stable feed/APK were verified.
- **Only immediate next step:** owner installs 100.4 on the existing HONOR 50 through CELIKOM → Обновления → Проверить обновления → Скачать и установить. No standalone APK, uninstall or data clearing.
- After OTA: confirm 100.4/account/data; check blue tap highlight removal; retest the song that previously produced Yandex ID `93` and another valid track; brief playback/Stop/Start smoke test. If something fails, save a fresh diagnostic TXT and screenshot.
- Build provenance says `native_runtime_tested=false` and `audio_tested=false`; do not claim device OTA or audio validation before the owner reports it. My Wave repeated-loading remains unresolved/open.
- MAIN/GOLD `24025620` untouched. Do not start another build or modify audio while waiting for the OTA result.

---

## HISTORICAL HANDOFF — 21.12.2026: owner reports CELIKOM 100.2 working after OTA

**Читать первым:** `docs/android/CELIKOM-POST-1002-HONOR50-OTA-CONFIRMED-AND-NEXT-UI-BATCH-HANDOFF-20261221.md`.

- Current public stable: CELIKOM `100.2` / Android `24025630`; GitHub owner approval [50837603541](https://github.com/manufact-test/nomusic/actions/runs/50837603541) SUCCESS and Floki root publication [50839844626](https://github.com/manufact-test/nomusic/actions/runs/50839844626) SUCCESS. Exact APK SHA-256: `cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62`.
- Владелец после проверки сообщил: «Да, всё восстановилось. Всё появилось». По его оценке, новая версия работает. Свежего TXT пока нет: нельзя считать отдельно доказанным устранение повторной загрузки «Моей волны» или аудиодиагностических замечаний.
- PR #158 merged в `main`. MAIN/GOLD `24025620` не трогать. Следующий релиз проводить снова через `main`, owner approval в `android-stable-production`, Floki root publication, затем **обязательно OTA кнопкой на HONOR 50** — без отдельной ручной установки APK.
- Есть будущие мелкие визуальные правки; пользователь отправит всё пакетом. **Сейчас ничего не менять, не собирать и не публиковать.** Прочитать документы и ждать правок.

---

# HISTORICAL HANDOFF — 21.12.2026 · CELIKOM A1-499 / Android 100.2

Этот раздел заменяет устаревшие инструкции ниже. Подробный receipt: CELIKOM-A1-499-UI-POLISH-100X-OTA-CANDIDATE-HANDOFF-20261221.md.

- Accepted stable: Android 24025629 = CELIKOM 100.1; реальный in-app OTA 24025628 → 24025629 на HONOR 50 подтверждён владельцем.
- Private owner candidate: Android 24025630 = CELIKOM 100.2; build 50829337605 SUCCESS, artifact 17451495043, APK SHA-256 cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62.
- A1-499 содержит только согласованные UI/версионирование: компактные отступы, full-width mint progress, footer установленной версии, короткий номер 100.x. Audio core и GOLDEN не менялись.
- APK подписан постоянным CELIKOM owner signer и проверен для UPDATE_EXISTING, но это private build-only, не публичный релиз и не телефонный runtime test. Stable feed остаётся 24025629; MAIN/GOLD 24025620 не трогать.
- PR #158 merged into main on 21.12.2026 (merge commit 8b5f42e511df79c76ae6a33ea94d54d17fd93b5b). Публичную публикацию 24025630 проводить только через отдельный protected owner approval.
- После публикации обновить HONOR 50 из CELIKOM поверх установленной 24025629. Не удалять приложение, не очищать данные и не устанавливать APK вручную. После OTA проверить аккаунт/данные, воспроизведение, Stop/Start и My Wave после паузы/блокировки/повторного открытия; сохранить диагностику.
- Важно: первая загрузка 24025630 из старой 24025629 покажет старый progress UI. Новый зелёный full-width progress и footer 100.2 появятся после установки 24025630.

---

# CURRENT HANDOFF — 27.11.2026 (BETA25 delivered; owner phone test pending)

## Exact owner build and verified delivery

- Source branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- APK source commit: `54e61c9e88b1953d87211aff469d4f1908cfe714`.
- Source/export run: `46002222383`, attempt 1 — **SUCCESS** (JVM issuer/proxy contract and publisher-first Android 13 native gate passed).
- Clone-alone differential ARM13 run: `46002222408` — **SUCCESS**.
- APK: `CELIKOM-A1-RAMIL-AU-BETA25-HONOR50-20261127.apk`, size `71602156` bytes, SHA-256 `29eec91b086a4c09597637d731e481c13bef5f50a788c54dc50412e84fefaf8c`.
- Unpublished owner draft: `460609800`.
- Trusted-main Floki spool run `46003916671` / job `140522187673` — **SUCCESS**. Root receipt, original signer/package, exact size/SHA, external HTTPS verification and unpublished-draft URL readback all passed. The direct `celikom.com` capability link has been sent privately in chat; never store it in Git, docs, Actions logs or summaries.
- Current manual delivery request: source run `46002222383`, attempt `1`, draft release `460609800`. Replace these IDs only for a new build.

## Why BETA25 is diagnostic, not an audio-fix claim

BETA24 had positive owner resolve, signed audio, Range validation, grant admission, original prepare and alternate decision. But no successful first-open arm and no CELIKOM DataSource `DATASOURCE_ARMED / AUDIO_OPEN / AUDIO_READ`. The precise rejection point was not present in the exported TXT.

BETA25 adds privacy-safe bucketed reasons for the exact first-open candidate, renderer setter and deferred native DataSource admission. It retains fail-closed checks and does not export raw IDs, URLs, object identities, source addresses or audio bytes. Server, original signed Yandex package, codec negotiation, Windows, stable Android and OTA remain unchanged.

`acoustic_replacement_proven=false`. A successful build, native launch, grant or byte read is not proof of audible substitution.

## Next step — owner test

1. Install BETA25 over BETA24 without uninstalling CELIKOM or clearing app data/cache.
2. In the original Yandex Music app, play Ramil / 10AGE «Ау» directly from album `38902809`, track ID `144530503`; do not use MyWave. Listen at `00:43–00:54`.
3. Note any «Невозможно воспроизвести» error.
4. Then play another track that previously had gaps at the beginning. Do not restart the app between checks.
5. Export one fresh CELIKOM diagnostic TXT from that same session and attach it privately, whether or not the audio changed.

Read the first missing stage:
`FIRST_OPEN_HOOK_ENTERED` → `FIRST_OPEN_CANDIDATE_ACCEPTED` → `FIRST_OPEN_SETTER_MATCH` → `FIRST_OPEN_DEFERRED_ARM_CALLED` → `DEFERRED_ARM_ENTER` → `DEFERRED_ARM_ACCEPTED` → `DATASOURCE_ARMED` → `AUDIO_OPEN` → `AUDIO_READ`.
Use the associated `FIRST_OPEN_*`, `FIRST_OPEN_SETTER_*` and `DEFERRED_ARM_*` buckets to identify the first rejection. If arm/open/read pass but Yandex still errors, investigate downstream decoder/player failure; BETA25 does not claim to fix PlaybackException.

Do not change server catalogue, signed grant, Range/HMAC, codec negotiation, stable Android, Windows, OTA or Floki infrastructure without evidence from the new TXT. `AUDIO_STAGE_B_STATUS / CELIKOM_REPLACEMENT=NOT_CONNECTED` remains a static legacy marker, not a runtime verdict.

---

# HISTORICAL HANDOFF — BETA23 delivered; owner acoustic test pending

**Latest owner build:** CELIKOM Android A1 BETA23 on experimental branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`, exact source SHA `d598c0fc043aa4fedf5a27223b4797af474b8955`. Native owner-export run `45903557070` (attempt 1) **SUCCESS**, JVM `45903454018` **SUCCESS**, clone-alone ARM13 differential `45903409452` **SUCCESS**. Persistent-owner-signed APK `CELIKOM-A1-RAMIL-AU-BETA23-HONOR50-20261127.apk`, size `71593964`, sha256 `5b008cc092b1b24ad6b916efb474b096e8b1a4fc5a370ace1f24adaff747b439`, unpublished source draft release ID `459959795`. Trusted-main Floki spool run `45904921524` **SUCCESS** with independent root receipt, actual HTTPS download/hash/size and unpublished owner draft readback. Owner link shared ONLY in private chat, NEVER in public docs, commits, Actions logs/summaries.

**Reason for BETA23 (real BETA22 Honor 50 diagnosis provided privately, NOT committed):** Original server approval, `SIGNED_AUDIO_READY=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, `DATASOURCE_ARMED=ONE`, `AUDIO_OPEN=ONE`, `AUDIO_READ=MANY`. Actual platform reported `CODEC_CONFIG_AAC=FEW`, `CODEC_CONFIG_MPEG=NONE`, `CODEC_AUDIO_START=FEW`, `PLATFORM_AUDIOTRACK_PLAY=FEW`. Audio renderer had `ENGINE_HOLDER_TYPE1_STATE2=NONE`, `ENGINE_HOLDER_TYPE1_STATE_NOT2=MANY`, `ENGINE_HOLDER_READ_RETURN_MINUS4=NONE`, `ENGINE_HOLDER_READ_RETURN_MINUS3=MANY`. Exact period adapter at renderer read remained `PERIOD_ADAPTER_RENDERER_STREAM_UNAVAILABLE=MANY` (MATCH/DIFFERENT/STARTED_NON_EOS all NONE), other holder `WH6` entered. The framework AAC codec is **not proven** to belong to the exact selected track; nevertheless the MP3-versus-AAC mismatch gives a specific targeted interoperability hypothesis. `AUDIO_STAGE_B_STATUS=NOT_CONNECTED` remains a static literal; not evidence.

**BETA23 actual behavioral change (not another observer):** New `NativeIssuerCodecPreference.java` and signed original publisher `FileInfoApi` invocation hook enforce `@Query("codecs")="mp3"` **only** when CELIKOM owner controller is enabled, the exact Java Retrofit FileInfoApi+handler+annotated publisher method are verified, and exact publisher trial `trackId=144530503` is requested. Invalid/duplicate/missing annotation, other tracks, owner off, different method or non-String codec all fail closed; original Retrofit handler executes ONCE. Existing authenticated signed MPEG grant and alternate DataSource logic unchanged. Added local diagnostic counter `ISSUER_CODEC_MP3_REQUESTED`, deterministic JVM tests for owner-off, track mismatch, annotation ambiguity, no accidental other-argument mutation. This aims to make original extractor negotiate MP3 to match alternate MPEG bytes. **Acoustic success not yet proven.**

**Owner action:** Install BETA23 over BETA22 without clearing data, play Ramil/10AGE «Ау» track `144530503` album `38902809`, listen 00:43–00:54, export TXT only privately. Inspect `DIAGNOSTIC_BETA_BUILD=A1_TRACKID_BETA23_OWNER_EXACT_FILEINFO_MP3_DECODER_ALIGNMENT_20261127`, `ISSUER_CODEC_MP3_REQUESTED`, `CODEC_CONFIG_MPEG/AAC`, active `ENGINE_HOLDER_TYPE1_STATE2`, `ENGINE_HOLDER_READ_RETURN_MINUS4`, `AUDIO_OPEN/READ`. If no audible alternate, do not claim fix or repeat broad static inference; trace actual FileInfo response and final MediaSource/Extractor source for current playback.

**Floki delivery:** main request `.github/deploy/a1-owner-download-request.json` targets source run `45903557070` attempt 1 release `459959795`. Initial main spool `45904842417` stuck before first job step on `celikom-floki-ci02`; exact cancellation and force-cancellation were requested by one-time hosted GitHub workflow `45905031509`, but GitHub may continue to report the original CI02 job in progress until runner recovers. Trusted-main spool group temporarily isolated for recovery; delivery run `45904921524` on healthy `celikom-floki-ci01` **SUCCESS**. Avoid granting CI host root, Docker or SSH. This is a separate CI02 operations issue, unrelated to audio. Restore original spool concurrency only after old job cancellation/runner repair.

**Stable unchanged:** Android `0.3.92`, staged Android, Windows, server/API/Nginx, root consumer, signer, original signed vendor app, OTA. No private diagnostic TXT or signed audio bytes published.

---

# CURRENT HANDOFF — 27.11.2026 (BETA22 delivered via verified FlokiNET; awaiting Honor 50 audio check)

**Latest owner build:** CELIKOM Android A1 BETA22 source commit `a535cbf3de21faaff7aa32ea6fb3c75a93459b70` on `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Owner APK `CELIKOM-A1-RAMIL-AU-BETA22-HONOR50-20261127.apk`, size **71593964 bytes**, SHA-256 `836be0f0ed2006455cd6c4e20f3f0a2a45a82455626d1eb530e250c25eeca7de`. Native ARM13 owner-export run `45899350738` attempt 1 **SUCCESS** (both source jobs); JVM regression run `45899350649` and separate clone differential run `45899350523` **SUCCESS**. Unpublished owner draft release **459934139**. Main manual data-only request points to exact run/attempt/release. Trusted-main Floki spool run **45901657011 SUCCESS** on `celikom-floki-ci01`; original owner signer/package, APK hash/size, independent root receipt, HTTPS and unpublished draft readback were verified. Final capability download URL was sent **only in owner chat**, never put it in docs, public commits or logs.

**What changed:** Runtime read-only NAV47 identity check correlates the exact active MediaPeriod `Lup1` wrapper adapter array with the *same Java SampleStream instance* handed to Renderer, probes adapter child `LR29` and enforces the same callback's original period/current slot/STARTED/non-EOS/source conditions before marking `PERIOD_ADAPTER_STARTED_NON_EOS_SOURCE_MATCH`. Previously only independent per-layer events were available. Original publisher audio or PCM is not modified by NAV47; it is **NOT an acoustic fix**. Earlier BETA21 alternate MP3 open/read were confirmed, not audible replacement. `acoustic_replacement_proven=false` remains.

**Owner next action:** Install BETA22 over BETA21 without clearing data on Honor 50, play Ramil/10AGE «Ау» original track `144530503`, album `38902809`, listen 00:43–00:54, export TXT privately. Check marker `A1_TRACKID_BETA22_EXACT_PERIOD_RENDERER_STREAM_IDENTITY_20261127` and `PERIOD_STREAM_ADAPTER`, `PERIOD_ADAPTER_RENDERER_STREAM_MATCH/DIFFERENT/UNAVAILABLE`, `PERIOD_ADAPTER_CHILD_STREAM_PRESENT/MISSING`, `PERIOD_ADAPTER_STARTED_NON_EOS_SOURCE_MATCH`, `AUDIO_OPEN/READ`, actual renderer and codec state. Do not equate any source-read/codec/JVM indicator with audible playback. If BETA22 still fails acoustic, investigate the exact open caller ownership to live period/renderer and actual decoding, not new global counters.

**Delivery recovery:** Initial main spool run `45900744210` was stuck in-progress with no job steps on `celikom-floki-ci02`; ordinary and forced cancellation requested through a narrow temporary main workflow, followed by isolated recovery group on healthy `celikom-floki-ci01`. The latter completed `45901657011` SUCCESS. **Temporary cancellation workflow deleted and original trusted-main spool concurrency group restored**; no lasting infra bypass. Verify no recurring CI02 runner issue before next build delivery; do not broaden runner host privileges.

**Unchanged:** stable Android `0.3.92`, staged Android, Windows, server/API, root consumer, signer, original signed Yandex APK, OTA. Legacy direct SSH download workflow remains disabled. No private diagnostic TXT, signed audio bytes, secret links or tokens in public Git.

---

# CURRENT HANDOFF — 26.11.2026 (BETA21 delivered; awaiting Honor 50 acoustic verification)

**Сейчас:** владелец получил BETA21 через FlokiNET. Ждём новый TXT и подтверждение звучания на реальном Honor 50. НЕ утверждать, что подмена заработала, на основании APK/CI/Exo read.

## BETA20 не сработала: что доказано

- Реальная приватная TXT диагностика BETA20 (`CELIKOM-A1-Diagnostics-1795710702903.txt`, только в исходном чате — НЕ выкладывать в публичный GitHub): `AUDIO_EXO_FIRST_OPEN_ARM=EXACT_BOUND`, `DATASOURCE_ARMED=ONE`, `AUDIO_OPEN=ONE`, `AUDIO_READ=MANY`; `OWNER_RESOLVE_APPROVED=ONE`, `SIGNED_AUDIO_READY=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`. Это подтверждает encoded alternate byte read, **НЕ выбор текущего декодера/PCM/акустический выход**.
- В том же TXT `ENGINE_HOLDER_RENDERER_TYPE1=MANY`, `ENGINE_HOLDER_TYPE1_STATE_NOT2=MANY`, `ENGINE_HOLDER_TYPE1_STATE2=NONE`, `ENGINE_HOLDER_READ_RETURN_MINUS3=MANY`, `ENGINE_HOLDER_READ_RETURN_MINUS4=NONE`; нет доказанного активного non-EOS audio sample. `AUDIO_STAGE_B_STATUS=NOT_CONNECTED` — статически захардкоженное поле. Лог обрезается `KEEP_LAST_32KB`.
- Выявлен и закрыт **второй** преждевременный factory-product deferred arm в `installExactExoFactoryProductWitness()`: он всё ещё срабатывал на construction, хотя BETA20 уже переносила другой factory arm на первый реальный `open()`. Fix commit `7fe6dcdd8fa98252eaff19dab9a3156b4b1ab645`. JVM `45860410408`, native `45860410635`, clone differential `45860410413` SUCCESS.
- Отдельная строго read-only проверка подписанного исходного Yandex 2025 XAPK на изолированном CI: `android-a1-private-process-topology.yml`, green run `45862436035` — 32 services, 2 separate-process, только 3 media-named services и все 3 в main, явных `audio/player/playback/media` secondary process нет. Это **не подтверждает**, что кто-либо реально воспроизводил аудио, но не даёт оснований переносить hook в другой процесс.
- Дополнительный read-only framework audio output witness: `MediaCodec.configure` (finite MPEG/AAC/other MIME), `MediaCodec.start`, `AudioTrack.play`, без чтения PCM или модификации звука. Codec instrumentation commit `4a6ca016ffed59f4b1e2c9507ea1100a934d130a`. Наличие framework events — **не** доказательство, что выбран именно этот original Exo source.

## BETA21 — точные исходники и проверенная доставка

- Experimental Android branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; BETA21 export/source commit `4b3e966aeab71d90b307110a72f222fefde46fdd`.
- Source native/export run `45863084301`, attempt `1`, JVM and native ARM13 jobs **SUCCESS**. Clone differential run `45863084416` **SUCCESS**. Owner APK `CELIKOM-A1-RAMIL-AU-BETA21-HONOR50-20261126.apk`; exact size `71593964` bytes, SHA-256 `80f4b0056107486ae43bb656e9331d6b7b96d21493f9e0aba7ceb171ece2db91`. Unpublished draft release `459698802`.
- Trusted `main` Floki signed-spool workflow run `45865042744` **SUCCESS**: exact selected signed APK verified, independent root receipt + HTTPS verified, owner URL committed to **unpublished draft body only** and read back. Main delivery request `.github/deploy/a1-owner-download-request.json`: `{"run_id":45863084301,"attempt":1,"release_id":459698802}`. **Owner download capability URL must never be copied into docs/GitHub/Actions logs**; it was sent directly in user chat.
- No changes to stable Android/Windows, original publisher package, API, Nginx, root consumer, signer or Floki security. Legacy SSH workflow must remain disabled.
- `acoustic_replacement_proven=false`. Need owner to install BETA21 over BETA20 without clearing data and check `144530503` from album `38902809`, especially 00:43–00:54, then send TXT. Check BETA21 marker `A1_TRACKID_BETA21_ACTUAL_OPEN_ONLY_CODEC_OUTPUT_WITNESS_20261126`, `AUDIO_EXO_FIRST_OPEN_ARM`, `AUDIO_OPEN/READ`, `CODEC_CONFIG_MPEG/AAC/OTHER_AUDIO`, `CODEC_AUDIO_START`, `PLATFORM_AUDIOTRACK_PLAY`, and active renderer state; missing codec counters may be a hook registration limitation. Do not equate codec start with audible PCM.
- New APK **only** after identifying evidence-backed next root cause and running native/JVM gates; publish through FlokiNET signed spool and independent root receipt, not direct SSH or GitHub asset URLs.

## Historical records below

---

# CURRENT HANDOFF — 26.11.2026 (BETA20 delivered, awaiting Honor 50 audio check)

**Актуальная задача:** получить TXT-диагностику после установки BETA20 на Honor 50, проверить реальное воспроизведение альтернативного аудио. **Никакой новой сборки до результатов телефона.**

## Подтверждённое состояние

- Android A1 BETA19 на реальном Honor 50 **не дала слышимой подмены**. Последний пользовательский диагностический TXT **остаётся только в чате, не публиковать**. Сводка: `OWNER_RESOLVE_APPROVED=ONE`, `SIGNED_AUDIO_READY=ONE`, `DATASOURCE_ARMED=ONE`, `AUDIO_OPEN=ONE`, `AUDIO_READ=MANY`, `TRACK_FACTORY_SOURCE_LINK=FEW`; `AUDIO_EXO_FACTORY_NESTED_LINK=EXACT_BOUND` наблюдалась. Это доказательство alternate encoded-byte read на выбранном native DataSource, **не доказательство слышимого PCM/активного декодера**. `AUDIO_STAGE_B_STATUS=NOT_CONNECTED` в данном модуле статически прописано, не диагностическое свидетельство. `LOG_TRIMMED=KEEP_LAST_32KB` ограничивает полноту истории.
- В BETA19 обнаружен реальный дефект привязки отложенного допуска к **первому созданному** фабрикой DataSource, который не обязательно станет первым реально открытым. Минимальный fix `de786609ea256c43edda3f4992adb46f6da09651` на экспериментальной ветке сохраняет отдельные identity-рождения фабричных источников и передаёт deferred arm **только непосредственно перед первым фактическим `RetryingBalancingDataSource.if(UC2)` open** выбранного экземпляра. Другой затронутый sibling запрещает переключение, чтобы не смешать оригинальные/альтернативные байты. Добавлен JVM-тест двух factory products / late real open / wrong object / touched sibling. **Это кандидат на исправление, реальный звук не подтверждён.**
- BETA20 package/export commit `661d5a428e0ed90c3744affefd799d6443af5fe0` в `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Исходная сборка: run `45854781668`, attempt `1`, JVM + native ARM13 jobs **success**. Owner APK `CELIKOM-A1-RAMIL-AU-BETA20-HONOR50-20261126.apk`, размер `71593964` байта; SHA-256 `313bac3833177a25fa164277537d3520a36a2f371293e3af549df518b683fc89`.
- **Подтверждённая доставка через FlokiNET:** trusted-main workflow `.github/workflows/android-a1-owner-floki-spool.yml`, run `45857047886`, job `140038049838`, `success`; root receipt matched run, attempt, filename, size, SHA and `https_verified=true`; unpublished owner draft readback подтвердил URL. Draft release ID `459645155`, остаётся unpublished. **Owner capability URL НЕ копировать в Git, Actions logs/summaries или документы** — ссылка уже передана владельцу в чате.
- Запрос доставки в `.github/deploy/a1-owner-download-request.json`: `{"run_id":45854781668,"attempt":1,"release_id":459645155}`. Legacy direct-SSH workflow отключён `if: false`, его `skipped` — штатно.
- **Акустика отдельно:** `acoustic_replacement_proven=false`. Успешный JVM/Android13 smoke, подпись, HTTPS, DataSource open/read **не равны** реальному звучанию на Honor 50.

## Что делать следующим

1. Получить TXT от владельца после установки **BETA20 поверх BETA19 без очистки данных**, воспроизведения 10AGE/Рамиль «Ау», publisher track `144530503`, альбом `38902809`, отрезок 00:43–00:54.
2. Проверить `DIAGNOSTIC_BETA_BUILD=A1_TRACKID_BETA20_FIRST_REAL_EXO_OPEN_20261126`, `AUDIO_EXO_FIRST_OPEN_ARM`, `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ`, identity selected MediaPeriod/source и реальный audio renderer / focus / route. Если есть alternate bytes, но нет звучания, **не повторять посторонние правки фабрики**, исследовать связь с выбранным декодером и аудиовыходом. Отличать runtime факты от догадок.
3. Не трогать stable Android/Windows, API, Nginx, root consumer, signer или FlokiNET infrastructure без доказанной причины. Новые APK создавать только после доказанного fix и обязательных регрессий, доставлять через Floki spool + root receipt + HTTPS/hash + unpublished draft readback.
4. Не выкладывать приватную диагностику, capability-ссылки, аудиобайты и токены в публичный GitHub.

**Floki delivery reference:** `docs/android/CELIKOM-A1-FLOKI-DELIVERY-REPAIR-2026-11-25.md`. Исторические записи ниже сохраняются.

---

# 08.11.2026 — ПЕРЕДАЧА НА ЕДИНЫЙ БОЛЬШОЙ БЛОК РАЗРАБОТКИ (актуальнее всех Test.63 комментариев ниже)

**Начинать отсюда:** [ANDROID-RESEARCH-TO-IMPLEMENTATION-HANDOFF-2026-11-08.md](ANDROID-RESEARCH-TO-IMPLEMENTATION-HANDOFF-2026-11-08.md) — анализ конкретных исходников 5 конкурентов, реальная граница Media3, Track ID checklist, факты телеф. логов, критерии регрессии и план одной осмысленной экспериментальной APK. Пользователь потребовал НЕ выпускать новые тестовые версии на интуиции; сначала доказать причину/воспроизвести и сделать сквозную реализацию, только затем один подписанный APK. Последняя Test.63 является исключительно **непроверенной** перестановкой update/prefetch; НЕ объявлять ускорением и не принимать в stable. `0.3.92`, звуковой эталон Test.50, staged 0.3.93, backend, OTA — неизменны. Следующий чат должен **сам заниматься разработкой**, без запроса повторить старую информацию, без искусственного дробления работы; неизвестность по RASKOL pause/seek и «Дым» BUFFERING честно обозначать.

---

# 08.11.2026 — Test.63 built and signed; await phone test

Current priority: signed isolated Android **Test.63** built from `feature/android-0385-test63-current-first-preload-20261108` source `c542b8275d2bbab200968b16dc6f0910ee6c443b`; [CI full PASS and signed APK](https://github.com/manufact-test/nomusic/actions/runs/42477357165); artifact `CELIKOM-Test-0.3.85-test.63-code-86149` (`13615869214`), APK SHA256 `75c3e18d12aee0378f954eb5f579a65afc0e094466712b2683a5b27990c81c9d`. Detailed technical [review](ANDROID-TEST63-CURRENT-FIRST-AND-COMPETITOR-AUDIT-2026-11-08.md). Test.62 device log proved current track resolve started at 200ms while next speculative prefetch started at 66ms; Test.63 orders `albumProbe.publishCurrent();replacement.update(current)` before `sampleLookahead(c,item)` in each read-only sample. All native tests, compile, sign passed; **not yet verified on actual phone** and no guarantee of better UX. Third-party implementations modify desktop internals or use their own player, do NOT provide restricted official Android player controls. RASKOL 42884423 pause/seek and «Дым» 39949113 Yandex source BUFFERING remain **unresolved**; avoid speculation and do not claim fixed. Signed Test.50, stable 0.3.92, staged stable 0.3.93, OTA, and backend untouched.

---

# 08.11.2026 — Test.62 signed, phone acceptance pending (do not claim RASKOL/«Дым» fixed)

**Start here:** [Test.62 evidence and signed APK](ANDROID-0385-TEST62-CONNECT-ALBUM-RECOVERY-2026-11-08.md) (details are present on `feature/android-0385-test62-connect-album-recovery-20261108`). Exact signed source `6cc77df3a9fcc632c36975dc9fb68ffd853c5b36`; [CI PASS and artifact](https://github.com/manufact-test/nomusic/actions/runs/42474972271) `CELIKOM-Test-0.3.85-test.62-code-86148`, APK SHA256 `54d300247ca80de4466d7fe5e578d4fca997cbeb71f5d2d1a21bc093311ab244`. Based on Test.61: early read-only Media3 reconnect when platform media becomes active after failed retry; network-epoch 451 blocked album cache avoids repeated futile requests, with existing strict metadata fallback. Test.61 phone diagnostics confirmed live catalogue 130 rows and startup 15.2s (same class of failure already in Test.58). Test.62 phone testing pending. **RASKOL Pause/Seek and «Дым» buffering remain unsolved**: remote Yandex Media3 signals are missing/stalled, no evidence-based audio fix. Frozen Test.50, stable 0.3.92 and staged stable 0.3.93 unchanged. No original release without owner acceptance.

---

# 08.11.2026 — Test.61 automatic approved-song catalogue; signed, awaiting HONOR owner check

**Read first:** [ANDROID-TEST61-CATALOGUE-CACHE-BYPASS-2026-11-08.md](ANDROID-TEST61-CATALOGUE-CACHE-BYPASS-2026-11-08.md). Real Hostinger route deployed with immutable-release rollback, actual DB read-only PASS 126 approved songs; CDN cached an old 404 for the same URL so Test.61 app now adds a unique refresh query. CI [42472638742](https://github.com/manufact-test/nomusic/actions/runs/42472638742) native & signed APK PASS; Test package 0.3.85-test.61/code86147, SHA256 a5a0fa97140846ffbacd8a74b3d922e4145a700eb7a6f994e8f417055380ebea, fallback 126. Signed APK ZIP in Library libfile_edcecf78927881918d306c0485247e2f. **Phone E2E NOT YET VERIFIED**. Stable Android 0.3.92 and Test.50 immutable source unchanged. Stable 0.3.93 promotion branch is staging only, do not publish until successful Test.61 owner test. RASKOL/«Дым» unresolved.

---

# 08.11.2026 — original Android 0.3.93 staging: Test.50 audio + live catalogue, NOT RELEASED

**Start here:** [Full 0.3.93 migration and release checklist](ANDROID-0393-TEST50-LIVE-CATALOGUE-STABLE-CANDIDATE-2026-11-08.md). Owner explicitly authorized stable 0.3.92 -> candidate 0.3.93, retaining accepted Test.50 sound and adding Test.60 approved-song sync. Staging branch `feature/android-0393-test50-live-catalogue-stable-candidate-20261108` starts at stable owner-verified source `8a215d59432d9b6d11ab1971af6189cd230b52f3`; immutable owner-accepted Test.50 `5d737d203a0b364b0cb4fd6886040b8bd0c6fbd1` untouched. Candidate app package `pro.celikom.nativeprobe`, release metadata `0.3.93/code94`. Migrated accepted Android code/tests and new read-only server endpoint into **separate staging branch**; stable mainline and current live backend/OTA **not published**. User diagnostic Test.60 2026-11-08 12:22 proves GET /api/v1/replacement-catalog returned HTTP 404 twice, so auto-sync is NOT yet live. Before publishing: deploy endpoint on verified new production origin; test 401/200 plus approval/revoke in real DB; full stable signed APK CI and original cert; live manifest/OTA verification; HONOR E2E. RASKOL/«Дым» Pause/Seek remain unresolved; no speculative changes from Test.51–59. Do not confuse Test.60 signed isolated APK with stable release.

---

# 08.11.2026 — автоматический каталог реализован как Test.60 (ПОКА НЕ ДЕПЛОИТЬ БЕЗ API)

**Читать первой:** [ANDROID-TEST60-AUTO-CATALOGUE-SYNC-2026-11-08.md](ANDROID-TEST60-AUTO-CATALOGUE-SYNC-2026-11-08.md). Требование владельца: одобренные новые версии автоматически попадают в Android каталог **без ручной сборки APK и без сообщений разработчику**. Создана отдельная ветка `feature/android-auto-catalogue-sync-20261108` **строго поверх Test.59**, source SHA `6951504b3eb04e0f77338295a4258e0a9cdf5e79`. Backend добавляет авторизованный read-only `GET /api/v1/replacement-catalog`, метаданные approved/active из текущей БД, без аудио/секретов. Android в Test.60 `0.3.85-test.60/code86146` запрашивает их каждые ~15 минут пока работает, сохраняет валидный snapshot локально, использует fallback APK при офлайне, не ломает аудиоплеер. [CI 42463932575](https://github.com/manufact-test/nomusic/actions/runs/42463932575) PASS (PHP SQLite API test, 13 Android cache checks, full native, signed APK), [APK Library](https://chatgpt.com/library?file_id=libfile_19f6a9a8c9088191bfa1b194077043ee&account_id=personal). **Внимание: endpoint пока не развернут, функция на пользовательском телефоне не проверена; ставить Test.60 для проверки авто-каталога только ПОСЛЕ обновления API на новой платформе.** Стабильная ветка/живой backend/OTA НЕ изменены. Следующая задача при миграции: перенести серверные файлы из feature-ветки, проверить 401 без auth / 200 по bearer и появление новой approved песни, затем сделать 1 E2E на Android. Test.60 не исправляет Pause/Seek RASKOL/«Дым»; последние музыкальные исправления отдельно Test.59.

---

# АКТУАЛЬНО 08.11.2026 — новая Test.59, исправлены реальные ошибки из свежего видео

**Читать первой:** [ANDROID-0385-TEST59-HONOR-020905-FIXES-AND-MCP-HANDOFF-2026-11-08.md](ANDROID-0385-TEST59-HONOR-020905-FIXES-AND-MCP-HANDOFF-2026-11-08.md). Пользователь отклонил Test.58: после RASKOL у «Дыма» Яндекс уходил в «потеря связи», а ранее стабильная Татем «Мне нужна любовь» не определялась. Последние source: `CELIKOM-combined-20261108-020905.txt`, video `SVID_20261108_020713_1.mp4` (105с), последний сегмент **0.3.85-test.58**, Yandex **2026.10.3 #170gpr**.

**ДОКАЗАННЫЕ БАГИ И ПРАВКИ:** `source_controller_refresh quiet_buffering_snapshot` на «Дым» (~105с) в старом Test.50 рвал Media3, затем 7 раз подряд `SecurityException`; Test.59 **сохраняет подключённый контроллер**, не отправляя дополнительных команд. «Мне нужна любовь» `album 28055398` → **HTTP 451**, собственная база Test.58 **12 старых записей**, поэтому `no_unique_candidate`; Test.59 **реально встроила 119/119 свежих одобренных треков**, включая `118910020`, Татем, 102380ms (новый READ ONLY snapshot БД на build 2026-11-07T23:19:18Z). Verified album fallback test added.

**TEST.59 compiled от неизменяемой Test.50 `5d737d203a0b364b0cb4fd6886040b8bd0c6fbd1`.** Branch `feature/android-0385-test59-buffering-retain-fresh-catalog-20261108`, compiled SHA `64c43d967df662094f3f53e477e168b8e8e40b2a`, full CI [42424582618](https://github.com/manufact-test/nomusic/actions/runs/42424582618) **SUCCESS**, version `0.3.85-test.59/code86145`. [Подписанная APK в Библиотеке](https://chatgpt.com/library?file_id=libfile_7cb1b63efbec8191bcf720b307ecec03&account_id=personal), SHA256 `a035b49362322f639bc0849105b8d3dca27c7deae6df209491ea1697f2c8b7fd`. Audio DSP, fade, seek decoder, identity algorithm, original permissions, stable/main backend НЕ менялись; в APK обновлён только approved catalog asset. **На телефоне Test.59 ещё не проверена.** Статус RASKOL Pause/Seek и само BUFFERING «Дыма» **не считать решёнными**. Не делать очередных таймерных догадок. Миграция с Hostinger на MCP платформу впереди; переносить полную документацию + исходный commit, а не копировать URL и секреты вслепую.

---

# 08.11.2026 — ПРОВЕРЕНА MEDIA3-ПРИЧИНА, ПОСТРОЕНА TEST.58 ТОЛЬКО ДЛЯ ДИАГНОСТИКИ

**Сначала читать:** [ANDROID-0385-TEST58-MEDIA3-ROOT-CAUSE-RESEARCH-2026-11-08.md](ANDROID-0385-TEST58-MEDIA3-ROOT-CAUSE-RESEARCH-2026-11-08.md).

Научно установленный факт из [AndroidX MediaUtils](https://github.com/androidx/media/blob/release/libraries/session/src/main/java/androidx/media3/session/MediaUtils.java): `MediaController.getCurrentPosition()` может **сам интерполировать** позицию из старого события. Прежние логи ошибочно считали это доказательством, что Yandex продолжает играть при UI-паузе. У RASKOL UI Play при Media3 `isPlaying=true`; event `SAME_ITEM_SEEK` не поступает; good tracks получают. **Test.57 не исправила**, `seekTo(0)` recovery вообще не исполнялась. Найден публичный issue AndroidX [#3248](https://github.com/androidx/media/issues/3248) про некорректные переходы Media3 на Android 13 — возможный смежный фактор, **не доказанная тождественная причина**. Список чужих медиасессий через `MediaSessionManager` запрещён без разрешения Notification Listener или privileged, и владелец их НЕ одобряет.

**Test.58 — не исправление:** исходники **только от принятой Test.50 SHA `5d737d203a0b364b0cb4fd6886040b8bd0c6fbd1`**, ветка `feature/android-0385-test58-media3-evidence-only-20261108`, exact compiled SHA `cbc3bf6a03e1f79ffb01cf7dc63be1c0d1117d70`. Новые логи настоящих `onEvents` и отдельных `onPlayWhenReadyChanged`, `onIsPlayingChanged`, `onPlaybackStateChanged`, текущих доступных команд, actual connected session + read-only список объявленных медиа-сервисов Яндекса; явно отделена рассчитанная Media3 позиция от нового callback. Аудио, DSP, fades, детектор трека, права, сервера не менялись. **CI [42422777384](https://github.com/manufact-test/nomusic/actions/runs/42422777384) PASS**, signed Test APK `0.3.85-test.58/code86144`, [в Library](https://chatgpt.com/library?file_id=libfile_1e054ad111508191bdfd918e9bec7f0c&account_id=personal). Phone acceptance неизвестна. Одно короткое наблюдение RASKOL Play/Pause/Seek и «Дым» достаточно, если владелец согласится; **не посылать на бесконечные проверки и не выдавать новый timer/reconnect фикc как рабочий**. Завтра миграция с Hostinger на MCP — сверить новый backend origin и подписанный APK toolchain без правок stable.

---

# АКТУАЛЬНО 08.11.2026 — Test.57 на телефоне НЕ ПОЧИНИЛА RASKOL и «Дым»

**Важнее старых записей ниже:** [Полный анализ свежих видео/combined и причины Test.57](ANDROID-0385-TEST57-HONOR-FORENSIC-2026-11-08.md). Принятая исходная база только **Test.50** SHA `5d737d203a0b364b0cb4fd6886040b8bd0c6fbd1`. У Test.57 `source_timeline_boundary_confirmed` работает (10 подтверждённых переходов), но **RASKOL и «Дым» не управляются штатными кнопками**: на RASKOL в видео Яндекс показывает Play после паузы, тогда как Media3 вплоть до ухода сообщает `isPlaying=true`. На RASKOL и «Дыме» отсутствуют ожидаемые `SAME_ITEM_SEEK`, курсор при перемотке поступает с задержкой, а локальный decoder seek быстрый. При RASKOL→«Дым» Yandex застрял в BUFFERING ~11с, но при возврате через здоровый трек становится READY. **Test.57 попытка `seekTo(0)` вообще не выполнялась (`source_stalled_start_seek0=0`) из-за узкого условия позиции 0–500мс, пока источник обновлял курсор внутри BUFFERING.** Не считать её исправлением и не собирать Test.58 на эвристических таймерах. Нужен надёжный сигнал реального UI Play/Pause/Seek либо техническое доказательство недоступности без запрещённых разрешений. Никакого root/Accessibility/Notification Listener/второго Media3-контроллера. У владельца утомление от постоянных телефонных тестов; сохраняем эталон звука и не требуем новой проверки без основанного исправления. Миграция Hostinger через MCP продолжается.

---

# АКТУАЛЬНО 07.11.2026 — новая Test.57 после отклонения Test.55

**Рабочая новая функциональная версия:** Test.57 `0.3.85-test.57/code86143`. **Ветку создала СТРОГО от принятой Test.50** `5d737d203a0b364b0cb4fd6886040b8bd0c6fbd1`, без функций Test.51–55. GitHub compiled source SHA `d35d33ee4ec6d65c224b9023766df2f14772851a`, ветка `feature/android-0385-test57-stalled-start-and-boundary-20261107`. Полное ТЗ и передача файлов: [ANDROID-0385-TEST57-STALLED-START-AND-TIMELINE-2026-11-07.md](ANDROID-0385-TEST57-STALLED-START-AND-TIMELINE-2026-11-07.md).

Внесены две функциональные правки: немедленно заглушить старую замену при **подтверждённой смене текущего Media3 item**, а при реально застрявшем в начале новом треке `BUFFERING + playWhenReady` — **только один раз** попробовать `seekTo(0)` через существующее, всё ещё подключённое Media3, не разрывая его. Декодер/fade/identity/permissions из Test.50 не менялись. Автотесты, подпись и build CI [run 42412051667](https://github.com/manufact-test/nomusic/actions/runs/42412051667) **PASS**. [Signed APK в Библиотеке](https://chatgpt.com/library?file_id=libfile_25b7fd5962f48191a56ae22454f9dca6&account_id=personal). **Владелец ещё не подтвердил результат на HONOR**; RASKOL Pause/Seek не объявлять исправленным. Сервис Hostinger/стабильная версия не изменялись. Завтра после переезда на MCP не переносить старые URL/секреты вслепую.

---

# АКТУАЛЬНО: 07.11.2026, 23:13 — Test.55 отклонена; восстановить Test.50

**Сначала читать** [разбор Test.55 и видео](ANDROID-2026-11-07-TEST55-231340-FORENSIC-ROLLBACK.md). Владелец сообщил, что пауза/перемотка RASKOL и зависание «Дыма» в Test.55 НЕ починены, а нормальные песни могли стать чуть медленнее. На Test.55 ни разу не сработала `source_audio_pause_fallback`: 2→1→2 аудиоплеера на RASKOL заняло только 75–80 мс, а новый алгоритм требует 900 мс. Для RASKOL Seek Media3 не присылает явного callback, но CELIKOM видит сдвиг позиции и делает local hot seek за 40–55 мс. На обычной «Есть вопросы» callback `SAME_ITEM_SEEK` приходит. Первый «Дым» после RASKOL находился в BUFFERING почти 10 секунд, без Media3 disconnect; при возврате после «Есть вопросы» тот же трек сразу READY. Эти факты сильнее прежних гипотез о повреждённом MP3. **Не внедрять снова эвристические таймеры.**

**ROLLBACK ГОТОВ:** Test.56 (code 86142) успешно собрана и подписана; это **только** функционально нетронутая Test.50 для установки поверх Test.55. [Скачать APK из Library](https://chatgpt.com/library?file_id=libfile_898126eafe288191854fb19be9fd3c12&account_id=personal). [Успешный CI](https://github.com/manufact-test/nomusic/actions/runs/42410653153). На телефоне ещё не подтверждена. Подробный forensic + build receipt — в [документе](ANDROID-2026-11-07-TEST55-231340-FORENSIC-ROLLBACK.md).

**Решение:** чистый исходный эталон Test.50 `5d737d203a0b364b0cb4fd6886040b8bd0c6fbd1`. Ветка `feature/android-0385-test56-exact-test50-restore-20261107` — только перепаковка для установки поверх Test.55, `0.3.85-test.56` / `versionCode=86142`, **ни одной функциональной правки**. До PASS CI/подписи не выдавать APK. Миграция с Hostinger на MCP-платформу будет завершена позднее; изменения live backend и стабильных приложений запрещены. Следующая настоящая задача — найти надёжную обратную связь о состоянии UI/плеера для проблемных альбомов без Accessibility, Notification Listener, root или пользовательской отладки. Тесты на телефоне не требовать без новой технически обоснованной идеи.

---

# АКТУАЛЬНО 07.11.2026 ВЕЧЕР — Test.55 собрана, частичная миграция, проверка на HONOR впереди

**Сначала читать [полную передачу Test.55 и миграции](ANDROID-2026-11-07-TEST55-PAUSE-FALLBACK-AND-MIGRATION-HANDOFF.md).** Владелец возобновил Android-разработку на один вечер; переезд с Hostinger ещё не окончен, завтра новый workflow через MCP. Test.55 — **строго от принятой Test.50** `5d737d203a0b364b0cb4fd6886040b8bd0c6fbd1`, без Test.51–53. Functional signed source `bc359758f1301b9aa2cc638667d733563ae7e1b7`; branch `feature/android-0385-test55-audio-pause-fallback-20261107`. [GitHub Actions #42408385161 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/42408385161), signed APK version `0.3.85-test.55/code86141`, SHA-256 `05f14b7934d77c43f91c53d1c9ca57caf8f7cbd50dd23b07fadf3cbd29ac22b7`, [APK в Библиотеке](https://chatgpt.com/library?file_id=libfile_146458f63744819191f27ada3e050b03&account_id=personal). Test.55 adds carefully debounced (900 ms) permissionless pause fallback from evidence of persistent audio-player disappearance and removes only the aggressive 3s buffering-triggered connected-controller release; keeps the exact Test.50 audio joins and identity, no extra permissions. Other normal songs' temporary audio-player dips (max ~450 ms) and Test.53's false quarantine case are explicit negative regression tests. **User phone test NOT yet done.** Original RASKOL Seek button latency and «Дым» stuck in BUFFERING may remain; do not promise repaired. Stable and OTA unchanged. Tomorrow ensure new platform has signing/build inputs and API connectivity. Check `docs/android/ANDROID-2026-11-07-TEST55-PAUSE-FALLBACK-AND-MIGRATION-HANDOFF.md` before changing anything.

---

# CELIKOM Android — актуальная передача / заморозка 2026-11-07

**Все Android-разработки поставлены на паузу по решению владельца на время миграции с Hostinger. Никаких новых APK, программных правок, серверных публикаций или самостоятельной миграции.**

**Обязательный полный документ:** [ANDROID-2026-11-07-FREEZE-TEST50-ROOT-CAUSE-AND-HOST-MIGRATION.md](ANDROID-2026-11-07-FREEZE-TEST50-ROOT-CAUSE-AND-HOST-MIGRATION.md)

**Возвращаемся к оригинальному эталону Test.50**: commit `5d737d203a0b364b0cb4fd6886040b8bd0c6fbd1`, immutable backup `backup/android-test50-exact-source-owner-accepted-20261106`. Test.51–53 отвергнуты после диагностики на реальном HONOR 50. Последний combined: `CELIKOM-combined-20261107-152610.txt`; видео: `SVID_20261107_152425_1.mp4`.

После миграции и отдельного разрешения владельца искать **истинную причину** разницы управляемости треков/альбомов (RASKOL, «Дым» и другие): UI Pause/Seek vs Media3 состояние, застревание `BUFFERING` при `playWhenReady=true`, stale source между песнями. Test.53 ввела ложное `source_audio_quarantine_started` на нормальном треке, поэтому не переносить эту эвристику. HTTP `451 REGION_RESTRICTION` и `no_unique_candidate` — отдельная проблема определения альбомов/редакций, не путать с управлением аудио.

Не трогать эталонные DSP/переходы Test.50, стабильный Android, расширение ПК, backend/Hostinger до отдельной команды. Ветка `feature/android-0385-test50-rollback-package-20261107` содержит только Test.50 со следующим установочным номером `test.54/code86140`; работоспособность установки на телефон ещё не подтверждена.


## Текущая работа — A1-578 (source-only, без APK)

Продолжается исправление трёх оставшихся проблем Suggest:
- отдельные песни иногда не отправляются или получают чужой результат;
- ложный статус предложения на песне, для которой POST не выполнялся;
- расхождение состояния приложения с серверной очередью администраторов.

В A1-578 проверяются request-token/request-identity корреляция между WebView и native,
строгая привязка команды к тому же snapshot, а также раздельная трактовка:
- `track_pending` — уже существует заявка на песню;
- `track_reviewed` — заявка рассмотрена и закрыта;
- `track_audio_pending` — на проверке находится аудиоверсия, это не заявка Suggest;
- `track_already_approved` — версия уже одобрена, это не заявка Suggest.

Не менять ID-A gates, ID-B resolver/proof latch, Source/Period/Holder binding,
аудиоядро, backend/API/БД и админку. Не собирать APK и не публиковать.
