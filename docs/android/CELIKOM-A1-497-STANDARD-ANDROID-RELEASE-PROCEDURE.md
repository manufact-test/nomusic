# CELIKOM A1-497 — единая процедура выпуска Android Stable

**Последний подтверждённый выпуск по этой процедуре: CELIKOM 100.20 / versionCode 24025648 — 24.12.2026.**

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
5. Root самостоятельно скачивает выбранные GitHub Actions artifacts и проверяет artifact ID/name/digest, workflow run, provenance, source commit, APK name, package, owner signer, versionCode, размер и APK SHA-256. Используются точные pinned build run и exact-verification run из selector.
   - **Важно:** runner `celikom-ci-smoke-only` изолирован. Его `/home/runner/celikom-a1-497-spool` не является mount на Floki root и не виден root consumer. Маркер `A1_497_PRIVATE_SPOOL_READY` подтверждает только CI runner stage.
   - Root maintenance payload с краткоживущим GitHub read token скачивает оба точных artifact ZIP напрямую с GitHub API, проверяет их archive digests/run identity, извлекает только APK, unpublished manifest и `BUILD-PROVENANCE.json`, затем атомарно помещает эти данные в root-side spool `/srv/celikom/ci-runner/runner/celikom-a1-497-spool` с UID существующего runner и правами 0700/0600. Только после этого запускается установленный root consumer. Не предполагать общую файловую систему и не использовать отключённый legacy `receive-a1-apk` workflow.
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

## Предыдущий проверенный пример — CELIKOM 100.11

- Source: `c1724a6ac5d564754ea96418728e94311d7a1f1d`.
- Source-only checks: [51300868961](https://github.com/manufact-test/nomusic/actions/runs/51300868961) — SUCCESS.
- Owner-signed build: [51300868992](https://github.com/manufact-test/nomusic/actions/runs/51300868992) — SUCCESS.
- Exact APK verification: [51302537009](https://github.com/manufact-test/nomusic/actions/runs/51302537009) — SUCCESS.
- Isolated Floki CI stage: [51302704871](https://github.com/manufact-test/nomusic/actions/runs/51302704871) — SUCCESS.
- Owner approval: [51305854309](https://github.com/manufact-test/nomusic/actions/runs/51305854309) — SUCCESS.
- Root import + publication + HTTPS checks: [51310609399](https://github.com/manufact-test/nomusic/actions/runs/51310609399) — SUCCESS.
- Maintenance no-op cleanup: [51311176880](https://github.com/manufact-test/nomusic/actions/runs/51311176880) — SUCCESS.
- APK: 100.11 / 24025639; SHA-256 `763c53a82c617147d8cdefe982d277b1a231adceef708e52b6c6f0fe5812a2d8`; size 72,544,294 bytes.


## Последний подтверждённый выпуск — CELIKOM 100.13 / 24025641

- Corrected product source commit: `d8cb7829bfdd4d66fbe9e68d3ef3f18a9feeea1e`; release/marker commit: `77abdefe0839a0ab53e1c996956705ce16a2e8eb`.
- Owner-signed build [51413756255](https://github.com/manufact-test/nomusic/actions/runs/51413756255) — SUCCESS; APK SHA-256 `829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2`; size 72 552 486 bytes; package `pro.celikom.yandex.nativeclonelab`; persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING`.
- Exact independent verification [51415086871](https://github.com/manufact-test/nomusic/actions/runs/51415086871) — SUCCESS; isolated Floki CI stage [51415940968](https://github.com/manufact-test/nomusic/actions/runs/51415940968) — SUCCESS.
- Protected owner approval [51416253923](https://github.com/manufact-test/nomusic/actions/runs/51416253923) — SUCCESS; reviewer `manufact-test`, environment `android-stable-production`.
- Floki root import + publication + HTTPS checks [51420487882](https://github.com/manufact-test/nomusic/actions/runs/51420487882) — SUCCESS; exact GitHub artifacts were imported to root-side spool, owner-only HTTPS receipt and real deployment approval independently verified, immutable APK, generic APK and stable manifest published and checked.
- Idempotent root confirmation [51420595515](https://github.com/manufact-test/nomusic/actions/runs/51420595515) — SUCCESS; `A1_497_STABLE_ALREADY_ACCEPTED`, same exact SHA.
- Maintenance no-op cleanup [51421445703](https://github.com/manufact-test/nomusic/actions/runs/51421445703) — SUCCESS; safe no-op commit `cb801e3c65173f9294a8d6f640643abd46abcd1b`; no pending root operation; timer active.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025641-829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2.apk`.
- Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- HONOR 50 remains on 100.12 / `24025640`; device OTA acceptance is pending. Install only through the in-app Update Center and obtain a fresh diagnostic before accepting the ID-B runtime result.

## Предыдущий подтверждённый выпуск — CELIKOM 100.12 / 24025640



## Последний подтверждённый выпуск — CELIKOM 100.14 / 24025642 (24.12.2026)

- Source: `1f7809b0a377b5e7cdd57c56c6a8867edd045b5e`. Owner build [51453032697](https://github.com/manufact-test/nomusic/actions/runs/51453032697) — SUCCESS; exact verify [51454579690](https://github.com/manufact-test/nomusic/actions/runs/51454579690) — SUCCESS; isolated stage [51534157356](https://github.com/manufact-test/nomusic/actions/runs/51534157356) — SUCCESS.
- Protected approval [51534301296](https://github.com/manufact-test/nomusic/actions/runs/51534301296) — SUCCESS; root import/publication/HTTPS verification [51535894546](https://github.com/manufact-test/nomusic/actions/runs/51535894546) — SUCCESS; no-op cleanup [51536459695](https://github.com/manufact-test/nomusic/actions/runs/51536459695) — SUCCESS.
- APK: 100.14 / `24025642`, SHA-256 `99283a9a820a4738bfa4c1791b97dbd0b4441de18968ac68939db06adce5e713`, size 72 564 774 bytes. Signed `UPDATE_EXISTING`, persistent owner certificate unchanged.
- **HONOR 50 runtime OTA acceptance pending.** ID-B is not confirmed complete until user provides fresh diagnostic. [A1-515 handoff](CELIKOM-A1-515-10014-PUBLISHED-OTA-AND-IDB-RUNTIME-HANDOFF-20261224.md).
 

## Последний подтверждённый выпуск — 100.15 / 24025643

См. [A1-517 complete receipt](CELIKOM-A1-517-10015-PUBLISHED-OTA-AND-IDB-PHONE-ACCEPTANCE-20261224.md). Build 51540809545, exact verify 51541783888, Floki isolated stage 51541995382, owner approval 51542124408, root publication 51544137601, safe no-op cleanup 51544747800 — all SUCCESS. APK SHA-256 `910100aba236be14d0a6c056dfe4f91fb7254e00b3e6290bc3eda3df9fd13ac0`, size 72 568 870 bytes. Device OTA acceptance pending; no claim that ID-B works yet.

## Последний подтверждённый выпуск — CELIKOM 100.16 / 24025644

См. [A1-520 exact root receipt](CELIKOM-A1-520-10016-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md). Подписанная сборка 51549079214, независимая проверка 51550360297, Floki CI 51550468127, protected owner approval 51552579782, root verified publication 51555109271, safe no-op cleanup 51555778660 — **все SUCCESS**. APK SHA-256 `9664679d808c7e88a348438941d72c25514c7ba4590c94d6b50617b23950911a`, размер 72 568 870 байт. HONOR 50 OTA pending, ID-B runtime unproven.

## Последний подтверждённый выпуск — CELIKOM 100.17 / 24025645

- A1-522 read-only ID-B fix, source commit `0174120ed05789b7b001c01fbe876bf2b1829295`.
- Signed build [51564008766](https://github.com/manufact-test/nomusic/actions/runs/51564008766), exact verify [51565283617](https://github.com/manufact-test/nomusic/actions/runs/51565283617), Floki CI stage [51565399291](https://github.com/manufact-test/nomusic/actions/runs/51565399291), protected owner approval [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116), root HTTPS release [51567853752](https://github.com/manufact-test/nomusic/actions/runs/51567853752), no-op cleanup [51568545184](https://github.com/manufact-test/nomusic/actions/runs/51568545184) — все SUCCESS.
- APK SHA-256 `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757`, 72 568 870 байт, прежний owner signer, `UPDATE_EXISTING`. Floki root подтвердил HTTPS SHA+размер и timer active; cleanup подтвердил no pending operation.
- Публичные HTTPS: `https://celikom.com/updates/android/a1-stable.json` и immutable `https://celikom.com/releases/android/a1/24025645-3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757.apk`.
- **HONOR 50 пока только подтверждённая 100.16.** 100.17 OTA и runtime ID-B ждут диагностику телефона. Подробнее: [A1-524](CELIKOM-A1-524-10017-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md).


## Последний подтверждённый выпуск — CELIKOM 100.18 / 24025646

- A1-525 read-only ID-B factory-reference diagnostic. Signed source `34eb4008fff9ac29374d060dc1309e03f660e3b7`, owner build [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859) SUCCESS, exact verified [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157) SUCCESS, isolated Floki CI stage [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362) SUCCESS.
- Protected owner approval [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874) SUCCESS; root import/publication/HTTPS SHA+size [51576155501](https://github.com/manufact-test/nomusic/actions/runs/51576155501) SUCCESS; mandatory maintenance no-op [51576828664](https://github.com/manufact-test/nomusic/actions/runs/51576828664) SUCCESS, no pending root operation, timer active.
- APK SHA256 `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`, 72 568 870 bytes, persistent owner signer unchanged, `UPDATE_EXISTING`. Stable manifest `https://celikom.com/updates/android/a1-stable.json`; immutable `https://celikom.com/releases/android/a1/24025646-08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b.apk`.
- **HONOR 50 OTA runtime acceptance PENDING:** last proven device version 100.17 / 24025645. Full release handoff: [A1-528](CELIKOM-A1-528-10018-PUBLISHED-OTA-AND-IDB-FACTORY-PROBE-HONOR50-HANDOFF-20261224.md).


## Последний подтверждённый выпуск — CELIKOM 100.19 / 24025647

- A1-530 comprehensive read-only ID-B, source `b4f408a0a3ba1e9fa1448d21a6528d0d23a5b349`.
- Source [51587129071](https://github.com/manufact-test/nomusic/actions/runs/51587129071), signed build [51587128977](https://github.com/manufact-test/nomusic/actions/runs/51587128977), independent verify [51588158656](https://github.com/manufact-test/nomusic/actions/runs/51588158656), isolated Floki CI [51588281383](https://github.com/manufact-test/nomusic/actions/runs/51588281383), protected approval [51588443642](https://github.com/manufact-test/nomusic/actions/runs/51588443642), root HTTPS [51593155517](https://github.com/manufact-test/nomusic/actions/runs/51593155517), mandatory cleanup [51593803428](https://github.com/manufact-test/nomusic/actions/runs/51593803428) — ВСЕ SUCCESS, root timer active.
- APK SHA-256 `8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371`, **72 577 062 bytes**, owner signer unchanged, `UPDATE_EXISTING`. Maintenance no-op `A1_530_10019_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`.
- Public feed `https://celikom.com/updates/android/a1-stable.json`, immutable `https://celikom.com/releases/android/a1/24025647-8f83606519539217abadbb3fb914bb3f55bf6098f7ca706fe1d607ecf12fa371.apk`. **HONOR 50 OTA+runtime pending; ID-B ещё не доказан.** Актуально [A1-531](CELIKOM-A1-531-10019-PUBLISHED-OTA-READY-IDB-COMPREHENSIVE-DIAGNOSTIC-HANDOFF-20261224.md).

## Последний подтверждённый выпуск — CELIKOM 100.20 / 24025648 (24.12.2026)

- Read-only ID-B source: `7a07ff29a4f646ad91e5cc80e116b76e0e2830f3`; source checks `51599967825` SUCCESS.
- Signed build `51599967968`, 72 577 062 bytes, package `pro.celikom.yandex.nativeclonelab`, signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, sha256 `0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a`.
- Independent verify `51601486835` SUCCESS; isolated Floki CI `51601682758` SUCCESS attempt 2, original attempt 1 failed on GitHub Actions artifact Azure download (NOT APK defect).
- Protected approval `51605178076` SUCCESS attempt 2, owner `manufact-test`. First attempt recorded the correct immutable owner-approved marker in `main` but failed immediately on eventually consistent readback `APPROVED_MARKER_READBACK_FAILED`. Re-run of job required renewed owner approval; second approval was explicitly granted and GitHub confirms it. **Do not request a third approval for this release.** Root consumer independently confirmed exact owner/deployment and source ancestry.
- Root publication `51612772636` SUCCESS, with exact root import, private 401/200 receipt, original signer/SHA, public immutable and generic APK SHA, feed HTTPS verification, active timer. Root payload accepted exact protected approval attempt **2**, no weakened approval checks.
- Maintenance no-op cleanup `51613533692` SUCCESS; `main:.github/deploy/floki-maintenance-request.sh` contains only `A1_533_10020_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`; no pending root operation.
- URLs: public feed `https://celikom.com/updates/android/a1-stable.json`; immutable `https://celikom.com/releases/android/a1/24025648-0d6939f0271e2c6fc554fc0b89bf23ee6b06985505142517ff9f07741bc4397a.apk`; generic `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. All checked by authenticated root run, not by runner-only spool.
- **HONOR 50 OTA / runtime acceptance PENDING.** Use existing Update Center only. Evaluate fresh A1-530/532 ID-B diagnostic after update. ID-A, audio and UI unchanged. [A1-533 full handoff](CELIKOM-A1-533-10020-PUBLISHED-OTA-READY-IDB-SIGNED-BRANCH-HANDOFF-20261224.md).

