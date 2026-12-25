# CELIKOM A1-497 — единая процедура выпуска Android Stable

**Последний подтверждённый публичный выпуск: CELIKOM 100.28 / versionCode 24025656 — 25.12.2026.** APK SHA-256 `3d13d89fb98f3d7d6b6454ee71b0234eaa75cd5c07a898be022c60d8dc8c03c5`, размер **72 589 350 байт**, owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Build source commit `af692b4608e2bc54f64c51e8eb8769c6d1061107`; source/JVM [51770360033](https://github.com/manufact-test/nomusic/actions/runs/51770360033), Android diagnostic compile/JVM [51770594489](https://github.com/manufact-test/nomusic/actions/runs/51770594489), owner-signed build [51770647141](https://github.com/manufact-test/nomusic/actions/runs/51770647141), independent exact APK verification [51771623975](https://github.com/manufact-test/nomusic/actions/runs/51771623975), isolated Floki CI stage [51771753547](https://github.com/manufact-test/nomusic/actions/runs/51771753547), protected owner approval [51772397475](https://github.com/manufact-test/nomusic/actions/runs/51772397475), final Floki root promotion and public HTTPS APK/feed verification [51774621049](https://github.com/manufact-test/nomusic/actions/runs/51774621049) — ВСЁ SUCCESS.

## Текущий статус после публикации 100.28

- PUBLIC STABLE — **100.28 / 24025656**. Public feed, immutable APK and generic Stable APK were verified over HTTPS against exact size/SHA. Root promotion completed SUCCESS; no rebuild/re-sign after approval.
- **HONOR 50:** the latest diagnostic `CELIKOM-A1-Diagnostics-1798198517352.txt` identifies 100.28 / `V24025656`; 100.29 is not installed. Do not manually install the Actions artifact, uninstall or clear data.
- After a future owner-approved 100.29 OTA, wait for a fresh TXT with `WINDOW_BUILD_VERSION=V24025657`; perform A1-549 ID-B verification. Do not claim acceptance before exact same-Track issuer, selected-Period creator/Flow, Child/DataSource chain and manual song correlation.
- Owner approval and root publication for 100.28 are already complete. Do not repeat approval, build, exact verification or root promotion.
- A1-549 remains a diagnostic-only ID-B proof path. The Source-setter Child binding is provisional; selected-Period live creator/Flow and exact issuer checks remain mandatory. Incomplete/conflicting evidence stays rejected/incomplete.
- Root publisher EXIT cleanup starts `celikom-android-a1-497.timer`. Remote read-only audit workflow [51775188962](https://github.com/manufact-test/nomusic/actions/runs/51775188962) reports SUCCESS, but the connected view did not expose its job output; do not claim a separately observed `timer=active` state without direct evidence.
- **Private A1-549 candidate ready, not public:** CELIKOM 100.29 / `versionCode=24025657`, APK SHA-256 `37b2d0656b64703063c0f86fd5c91638f1f271384cb936ad4d6c71fa042cf1f4`, size **72,593,446 bytes**, same owner signer, `UPDATE_EXISTING`. Build [51783857826](https://github.com/manufact-test/nomusic/actions/runs/51783857826), independent exact verification [51784879538](https://github.com/manufact-test/nomusic/actions/runs/51784879538), isolated Floki CI [51785677482](https://github.com/manufact-test/nomusic/actions/runs/51785677482) — all SUCCESS.
- First isolated Floki attempt [51784980829](https://github.com/manufact-test/nomusic/actions/runs/51784980829) hit `A1_497_RUNNER_SPOOL_FULL` on ci02; retry on ci01 passed with `A1_497_PRIVATE_SPOOL_READY`. No spool entries were deleted.
- **Protected owner approval request [51786300520](https://github.com/manufact-test/nomusic/actions/runs/51786300520) passed preflight and is waiting at `android-stable-production`.** No approval/root publication yet. Public feed remains 100.28. Candidate is not available in Update Center and its README prohibits manual installation. A real OTA test on HONOR 50 requires owner approval and public root publication.
- **ID-B runtime acceptance:** not established. The latest 100.28 sample has one selected MediaItem read and no complete Child/Period chain; 100.29 has not been installed.


## Главный принцип и правила main/merge

- Продуктовый Android-код, тесты, version/release selectors и source commits ведутся только в `main`.
- `feature/android-main-update-center-20261220` — только защищённая ветка для owner approval и exact root-promotion request. **На ней не разрабатывать, не собирать продукт и не создавать обычные feature commits. Не вливать эту ветку обратно в `main`.**
- В текущем процессе продуктовые изменения идут прямо в `main`; отдельный merge из approval branch не нужен. Не создавать альтернативную «основную» ветку.
- Любая будущая правка начинается только после явного разрешения владельца и только от фактического свежего HEAD `main`. Сначала записать точный разрешённый scope и список файлов; затем менять только их, запускать нужные тесты, проверять полный `git diff` и список изменённых файлов. Никаких «попутных улучшений».
- Не делать blind merge, cherry-pick, force-push, `reset --hard`, переписывание истории или удаление recovery branches. Не переносить старую ветку целиком. Если возникло расхождение — остановиться, сравнить base/HEAD/changed paths и показать владельцу план до интеграции.
- Перед выпуском versionCode должен быть строго больше последнего опубликованного. Используется тот же постоянный owner signer и режим `UPDATE_EXISTING`.
- CI artifact/spool не является root receipt и не является публичным релизом.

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

### 6. Root publication через FlokiNET — актуальный защищённый путь

1. После owner approval подготовить отдельный `.github/release/android-a1-497-root-promotion-request.json` в `feature/android-main-update-center-20261220`. Он должен pin-ить точные versionCode, APK SHA-256, build run, independent verify run, source commit, approval run и ожидаемый `main` commit.
2. Push запускает `.github/workflows/android-a1-497-root-promotion.yml` на protected branch. GitHub runner проверяет успешные source/build/verify runs, реальное approval event, reviewer `manufact-test`, environment `android-stable-production`, owner-approved marker и точный main root consumer.
3. GitHub API token используется только внутри GitHub runner для проверки approval. **Никакой GitHub token не передавать Floki, не записывать на сервер и не передавать systemd.**
4. Runner скачивает именно pinned APK и unpublished metadata/provenance artifacts, повторно сверяет точные APK bytes, version, package, signer, размер и SHA.
5. APK передаётся через ограниченную SSH-команду `receive-a1-apk`. Она принимает metadata header + APK, проверяет размер/SHA и выдаёт ограниченный intake receipt/token. Это не произвольный shell и не ручная загрузка владельцем.
6. Runner формирует ограниченный one-shot root-publisher и передаёт его через штатную команду `maintenance` по stdin. Не использовать произвольный SSH/root shell и не отправлять секреты в Git или логи.
7. Floki root независимо сверяет trusted GitHub `main` mirror с pinned `main` SHA, owner-approved marker, baseline/source ancestry, hash установленного root consumer, APK provenance, package, owner signer, versionCode, размер и SHA. Root импортирует exact candidate и только после всех gates публикует immutable APK, generic stable APK и `a1-stable.json`.
8. Root проверяет owner-only private HTTPS receipt (401 без авторизации / 200 с авторизацией), затем скачивает публичный APK и OTA feed по HTTPS и сравнивает точные SHA/size. Runner-only spool никогда не считать root receipt или публичной публикацией.
9. Успешный root workflow должен содержать root publication/HTTPS markers и `FLOKI_MAINTENANCE_OPERATION_OK`. Root publisher EXIT trap удаляет временный каталог/intake/receipt и запускает `celikom-android-a1-497.timer` обратно. После запуска отдельно подтвердить timer active и отсутствие pending root payload read-only Floki audit; не заявлять timer active без такого подтверждения.
10. `.github/deploy/floki-maintenance-request.sh` должен оставаться safe no-op, когда нет отдельного разрешённого maintenance operation. Не оставлять активный root payload в `main`.

### 7. Обязательная очистка и проверка после root publication

1. Не путать два разных механизма: актуальный A1 root promotion использует ограниченный one-shot `maintenance` payload по stdin; `.github/deploy/floki-maintenance-request.sh` остаётся safe no-op. Не включать в него секреты или активные root-команды.
2. Убедиться, что финальный root workflow завершился SUCCESS, опубликованный feed и generic APK проверены по HTTPS exact SHA/size, private receipt подтверждён.
3. Выполнить read-only Floki audit: проверить отсутствие временного intake/payload и pending root spool, а также `systemctl is-active celikom-android-a1-497.timer`. Если timer не active или audit не подтверждает cleanup — остановиться и исправить штатным защищённым способом; не объявлять выпуск полностью закрытым.
4. Проверить, что `.github/deploy/floki-maintenance-request.sh` — безопасный no-op, а owner-approved marker сохранён и соответствует опубликованной версии.
5. Не повторять owner approval и не пересобирать APK, если точные owner approval/build/verify/root runs уже SUCCESS.

### 8. Документы и post-release device acceptance

1. Обновить APK ledger, `NEXT-CHAT.md`, текущий A1-547 handoff и эту процедуру после каждого подтверждённого этапа.
2. **Для 100.27 установка на HONOR 50 уже подтверждена владельцем. Не просить повторную OTA-установку.**
3. Следующий ожидаемый артефакт — свежий диагностический TXT с `WINDOW_BUILD_VERSION=V24025655`. Пока его нет, статус: **PUBLIC STABLE + OTA INSTALLED / ID-B RUNTIME DIAGNOSTIC PENDING**.
4. После получения TXT сначала проверить версию/сессию, затем провести read-only анализ ID-B exact-track evidence и A1-547 post-return Child proof. Не объявлять ID-B успешным только по факту наличия ID или заполненных полей.
5. Не делать code changes, build, version bump или release в рамках диагностического этапа. После отчёта показать владельцу доказанные факты, пробелы и конкретный план. Изменения разрешены только после отдельного явного согласия владельца.
6. Для будущего отдельного выпуска применять этапы 1–7 выше без сокращений: source/JVM → owner-signed build → independent exact APK verify → isolated Floki stage → owner approval → exact no-rebuild root promotion → HTTPS verification/cleanup. Не повторять approval/build/root promotion уже завершённого релиза.
7. Не предлагать ручную установку APK, uninstall или очистку данных; следующий device test определяется только после анализа текущего TXT и отдельного согласования.


## Последний подтверждённый выпуск — CELIKOM 100.23 / 24025651 (24.12.2026)

- A1-542 read-only ID-B package; signed source commit `c73cbcb754b179c48fafa30491b55c718289a72a`.
- Source-only checks [51649270301](https://github.com/manufact-test/nomusic/actions/runs/51649270301) SUCCESS; owner-signed build [51649270336](https://github.com/manufact-test/nomusic/actions/runs/51649270336) SUCCESS attempt 1; independent exact APK verify [51650452672](https://github.com/manufact-test/nomusic/actions/runs/51650452672) SUCCESS; isolated Floki CI [51650600319](https://github.com/manufact-test/nomusic/actions/runs/51650600319) SUCCESS.
- Protected owner approval [51651828530](https://github.com/manufact-test/nomusic/actions/runs/51651828530) SUCCESS; reviewer `manufact-test`, environment `android-stable-production`. Exact owner-approved marker is in `main:.github/release/android-a1-customer-stable.json`.
- Final root publication + exact public HTTPS verification [51658231271](https://github.com/manufact-test/nomusic/actions/runs/51658231271) SUCCESS. Earlier root attempts failed during pipeline hardening; do not treat them as final and do not request another owner approval.
- APK: CELIKOM 100.23 / `24025651`, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`, size **72 581 158 bytes**, SHA-256 `6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373`, owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`; immutable APK: `https://celikom.com/releases/android/a1/24025651-6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373.apk`; generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- Root workflow confirmed restricted intake, root-side metadata/provenance, owner marker/source ancestry, private receipt and exact public HTTPS feed/APK bytes. Root EXIT trap handles temporary-file cleanup and timer restart; **separate post-release read-only confirmation of timer active was not recorded in this run**, so do not claim that detail without checking.
- `.github/deploy/floki-maintenance-request.sh` remained safe no-op (historical A1-540 marker); no active main maintenance payload was used. Current root-promotion path is documented in steps 6–7 above.
- **HONOR 50 install/runtime QA PENDING.** Owner must update only through in-app CELIKOM Update Center, verify 100.23/24025651, listen to ~15 My Wave songs and send TXT. Required runtime marker: `WINDOW_BUILD_VERSION=V24025651`. No ID-B accuracy claim until this TXT and owner manual song matching.
- Full current handoff: [A1-543](CELIKOM-A1-543-10023-PUBLISHED-HONOR50-IDB-DIAGNOSTIC-WAIT-20261224.md).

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

