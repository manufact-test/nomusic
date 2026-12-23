# CELIKOM A1-497 — единая процедура выпуска Android Stable

**Последний реальный выпуск по этой процедуре: CELIKOM 100.12 / versionCode 24025640 — 23.12.2026.**

Этот документ — постоянная инструкция для следующих чатов. Он заменяет необходимость заново объяснять порядок сборки, проверки, одобрения, публикации и очистки FlokiNET.

## Главный принцип

- Продуктовый код и release selectors изменяются только в `main`.
- `feature/android-main-update-center-20261220` — только защищённая ветка для owner approval. Разработку и сборку на ней не вести.
- Новая версия должна иметь versionCode строго больше последнего опубликованного.
- Подписывается существующим постоянным owner signer; режим установки — `UPDATE_EXISTING`.
- Ни один CI runner artifact или его spool не считается root receipt и не является публичной публикацией.
- Не менять MAIN/GOLD 24025620, аудиоядро, Windows, сервер/админку и Update Center без отдельной задачи.

## Кто что делает

**Ассистент выполняет всю техническую цепочку:** проверки, source commit, owner build, точную проверку APK, selectors, изолированный Floki stage, promotion request, root publication, HTTPS-проверки, cleanup и документацию.

**Единственное действие владельца для публикации:** открыть выданный GitHub run, выбрать **Review deployments → Approve and deploy** для environment `android-stable-production`.

Не просить владельца нажимать **Run workflow**, вручную редактировать JSON, загружать APK на сервер, выполнять SSH-команды или повторно одобрять уже успешно принятое deployment.

## Порядок выпуска

### 1. Preflight и source-only проверки

1. Прочитать актуальные `docs/android/NEXT-CHAT.md`, APK ledger, последний release handoff и этот документ.
2. Проверить текущий Public Stable, его versionCode/SHA, текущее состояние `main`, точный accepted baseline и отсутствие незавершённой публикации.
3. Проверить source diff и тесты. Отдельно убедиться, что не меняются аудио, ID-A, общие статусы и доступность кнопок, если задача этого не требует.
4. Source-only workflow `android-a1-497-owner-update-check.yml` должен завершиться SUCCESS. Он проверяет код и регрессии, но APK не собирает.

### 2. Подписанная owner-сборка

1. Изменения продукта коммитятся в `main`.
2. Штатный owner workflow — `android-a1-497-owner-private.yml`. Обычный автоматический запуск — push в `main` с marker `[build-only-a1-497]` в сообщении коммита; доступен и workflow_dispatch, если это действительно требуется.
3. Должны успешно пройти оба job: `validate-private-target-generators` и `build-and-deliver`.
4. Сборка создаёт только приватный Actions artifact. Она сама по себе не публикует Stable.
5. Зафиксировать точные source commit, run ID/attempt, versionCode, APK SHA-256, размер, signer и package. Не выбирать повторную или дублирующую сборку без причины.

### 3. Независимая проверка точного APK

1. В `.github/release/android-a1-497-owner-stage.json` записать точные run ID/attempt, source commit, SHA-256 и versionCode выбранной owner-сборки.
2. Push selector запускает `android-a1-497-owner-stage.yml`.
3. Дождаться SUCCESS: workflow скачивает именно выбранный artifact и независимо проверяет подпись, package, versionCode, manifest, размер и SHA.
4. Не менять APK и не пересобирать его после этой проверки.

### 4. Изолированный Floki CI stage

1. В `.github/release/android-a1-497-floki-stage.json` закрепить точные build run, verify run, source commit, SHA-256 и versionCode.
2. Push selector запускает `android-a1-497-floki-owner.yml`.
3. Дождаться SUCCESS и проверить маркер `A1_497_PRIVATE_SPOOL_READY`.
4. Это только изолированный CI runner spool. Он **не** означает root import, root-owned HTTPS receipt или публикацию.

### 5. Защищённый запрос owner approval

1. Создать точный `.github/release/android-a1-497-promotion-request.json` в ветке `feature/android-main-update-center-20261220`.
2. Использовать schema 2 и закрепить точные versionCode, SHA-256, source run и source commit. Обязательные baseline поля:
   - `baseline_version_code = 24025630`
   - `baseline_source_commit = 8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`
   - `ota_test_after_promotion = true`
   - `publish = true`
3. Push запускает `android-a1-497-protected-promotion.yml`. Сначала проходит preflight, затем job ждёт environment `android-stable-production`.
4. Передать владельцу прямую ссылку на конкретный run и попросить только **Review deployments → Approve and deploy**.
5. После одобрения дождаться SUCCESS. Workflow самостоятельно записывает точный owner-approved marker в `main:.github/release/android-a1-customer-stable.json`. Marker не редактировать вручную.

### 6. Root publication через FlokiNET

1. В `.github/deploy/floki-maintenance-request.sh` временно размещается один точный maintenance payload. Push в `main` запускает штатный `floki-temporary-maintenance.yml` через защищённый environment `floki-deploy`.
2. Используется существующий SSH maintenance gateway и секрет `FLOKI_DEPLOY_CONNECTION`. Не выполнять произвольный SSH/root доступ и не сохранять секреты в Git или логах.
3. Одноразовый payload передаёт root краткоживущий GitHub Actions read token только в окружении процесса. Token не записывается на диск и не передаётся systemd.
4. Root синхронизирует mirror с актуальным GitHub `main`, затем проверяет точный owner-approved marker и pinned promotion request.
5. Root самостоятельно скачивает выбранные GitHub artifacts и проверяет provenance, source commit, APK name, package, owner signer, versionCode, размер и SHA-256.
6. Root импортирует APK как данные, создаёт root-owned private copy и owner-only HTTPS receipt. Проверяет защищённый owner URL: без авторизации — 401, с авторизацией — 200 и точные байты.
7. Установленный root consumer независимо проверяет настоящий GitHub deployment approval: reviewer `manufact-test`, environment `android-stable-production`, exact approval run, request, source ancestry и SHA.
8. Только после всех проверок root публикует immutable APK, generic stable APK и `a1-stable.json`. Публичные файлы и manifest повторно скачиваются по HTTPS и сравниваются с точным SHA/размером.
9. Root timer временно останавливается только на время защищённого вызова и обязательно восстанавливается в состояние active.

**Проверенный вариант 100.11:** после owner approval один authenticated root invocation выполнил точный root import, создал root-owned receipt, независимо проверил approval и опубликовал Stable в том же запуске. Root consumer сначала выполнил private staging, затем promotion; это не обход проверки и не публикация из CI runner.

### 7. Обязательная очистка после root publication

1. Сразу после подтверждённого root SUCCESS заменить `.github/deploy/floki-maintenance-request.sh` на безопасный no-op: только короткий комментарий о завершённой версии и echo, без root-команд.
2. Дождаться SUCCESS отдельного `floki-temporary-maintenance.yml` cleanup run.
3. Проверить лог `A1_..._ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`.
4. Проверить, что активного maintenance payload больше нет, owner-approved marker сохранён, root timer active.
5. Не оставлять временный root-promotion payload в `main`.

### 8. Документы и реальная OTA-приёмка

1. Обновить APK ledger, `NEXT-CHAT.md`, текущий release handoff и этот документ при необходимости.
2. Не объявлять телефон обновлённым только потому, что Stable опубликован.
3. Владелец устанавливает обновление на существующий HONOR 50 только через CELIKOM → Обновления → Проверить обновления → Скачать и установить.
4. Не предлагать ручную установку APK, uninstall или очистку данных.
5. После установки получить свежую диагностику, установить фактический versionCode и проверить заявленное поведение. До этого статус — **PUBLIC STABLE / DEVICE OTA ACCEPTANCE PENDING**.

## Если какой-либо этап упал

- Остановиться на конкретном failed run и прочитать его логи.
- Не пропускать этап, не подменять SHA, не считать CI spool root receipt.
- Не запускать повторную сборку вместо исправления проблемы в точном этапе.
- Не выполнять повторное owner approval, если GitHub уже подтвердил его.
- Не объявлять публикацию завершённой без root log markers, публичного HTTPS SHA/size verification, активного root timer и успешного cleanup.

## Последний проверенный пример — CELIKOM 100.11

- Source: `c1724a6ac5d564754ea96418728e94311d7a1f1d`.
- Source-only checks: [51300868961](https://github.com/manufact-test/nomusic/actions/runs/51300868961) — SUCCESS.
- Owner-signed build: [51300868992](https://github.com/manufact-test/nomusic/actions/runs/51300868992) — SUCCESS.
- Exact APK verification: [51302537009](https://github.com/manufact-test/nomusic/actions/runs/51302537009) — SUCCESS.
- Isolated Floki CI stage: [51302704871](https://github.com/manufact-test/nomusic/actions/runs/51302704871) — SUCCESS.
- Owner approval: [51305854309](https://github.com/manufact-test/nomusic/actions/runs/51305854309) — SUCCESS.
- Root import + publication + HTTPS checks: [51310609399](https://github.com/manufact-test/nomusic/actions/runs/51310609399) — SUCCESS.
- Maintenance no-op cleanup: [51311176880](https://github.com/manufact-test/nomusic/actions/runs/51311176880) — SUCCESS.
- APK: 100.11 / 24025639; SHA-256 `763c53a82c617147d8cdefe982d277b1a231adceef708e52b6c6f0fe5812a2d8`; size 72,544,294 bytes.


## Последний подтверждённый выпуск — CELIKOM 100.12 / 24025640

- Product source commit: \`c95553591a9aaacafc90482b38dc1763661dada5\`.
- Owner-signed build [51347432977](https://github.com/manufact-test/nomusic/actions/runs/51347432977) — SUCCESS; APK SHA-256 \`a632e56bc48ff298d10232e7998f544bc0c1aeb50be0178c2975a251b3d01aa3\`; size 72 548 390 bytes; package \`pro.celikom.yandex.nativeclonelab\`; signer \`048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf\`; \`UPDATE_EXISTING\`.
- Exact independent verification [51349214812](https://github.com/manufact-test/nomusic/actions/runs/51349214812) — SUCCESS.
- Isolated Floki CI stage [51349427596](https://github.com/manufact-test/nomusic/actions/runs/51349427596) — SUCCESS.
- Protected owner approval [51349643309](https://github.com/manufact-test/nomusic/actions/runs/51349643309) — SUCCESS.
- Floki root publication [51351663141](https://github.com/manufact-test/nomusic/actions/runs/51351663141) — SUCCESS; public immutable APK, generic APK and stable manifest verified over HTTPS; root timer restored active.
- Post-publication no-op cleanup [51352527761](https://github.com/manufact-test/nomusic/actions/runs/51352527761) — SUCCESS.
- The owner installed 100.12 through in-app OTA on HONOR 50; diagnostic confirms \`version_code=24025640\`.
- Next diagnostic release must use a versionCode strictly greater than \`24025640\`. Follow this same approval and FlokiNET procedure; the owner's only action remains **Review deployments → Approve and deploy**.
