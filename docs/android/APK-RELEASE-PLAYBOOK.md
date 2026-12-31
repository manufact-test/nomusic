# CELIKOM Android — стандартная процедура приватного APK-релиза

Дата актуализации: 31.12.2026. Основной workflow: `.github/workflows/android-a1-497-owner-private.yml`.

## Назначение и границы

Эта процедура предназначена для выпуска одной приватной APK владельцу на тестирование. Она не является публикацией продукта. Обычный режим — `UPDATE_EXISTING` поверх уже установленной CELIKOM с сохранением данных и прежней постоянной подписи.

## Текущий checkpoint — A1-616 private support-evidence APK (31.12.2026)

- Последняя приватная APK: **A1-616 / CELIKOM 100.75 / 24025703**, owner workflow [53024375281](https://github.com/manufact-test/nomusic/actions/runs/53024375281) SUCCESS; artifact ID `18354793189`.
- Обычный APK передан владельцу: `CELIKOM-A1-497-24025703-UPDATE-CENTER-OWNER-CANDIDATE.apk`, **72,691,750 bytes**, SHA-256 `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`. Только `UPDATE_EXISTING` поверх 100.74 / 24025702; first-install и product release выключены.
- PR #196 merged at `06c57225dc50fad0133e34f0974d49152cd9b660`; release-prep/source commit `6faec8e0aa1e1a889f7db08f06a984bb1e473a9e`. A1-562/A1-563 обе SUCCESS.
- Серверные Support PHP-файлы PR #196 уже развернуты на Floki: deployment run `53022764862`; три файла вместе, PHP lint/reload/API smoke PASS, без DB migrations.
- CMS recipient certificate совпадает с owner P12; dummy round-trip PASS; расшифрованный APK совпал с delivery manifest. Permanent APK signer не менялся.
- **Следующий шаг — владелец устанавливает 100.75 поверх 100.74 и проверяет два support обращения.** End-to-end и физический runtime пока NOT TESTED.
- Public Stable остаётся **100.73 / 24025701**. Не запускать Stable/OTA/Store/website publication без отдельного прямого поручения владельца.

## Отдельная задача — публичная полная APK и кнопка сайта (31.12.2026)

Это отдельный этап после приватной проверки A1-616. Цель — опубликовать одну полную APK через A1-497 protected/root pipeline, чтобы её можно было скачать с сайта для первой установки и получить через встроенный Update Center.

- Текущий кандидат A1-616 / 100.75 / 24025703: owner run [53024375281](https://github.com/manufact-test/nomusic/actions/runs/53024375281), artifact ID `18354793189`, artifact name `celikom-a1-616-10075-24025703-update-existing-private-encrypted`, APK SHA-256 `4585de88448d7488f84c60183ee4380e8da4e93f453c59c22467243d1b27fbbd`, size 72,691,750 bytes. Владелец ещё проверяет диагностику; публикация запрещена до результата и прямого GO.
- Последний публичный Stable — 100.73 / 24025701. Не менять `.github/release/android-a1-customer-stable.json` до защищённого owner approval.
- `UPDATE_EXISTING` — не delta APK. Сборщик создаёт единый APK из Yandex splits + CELIKOM module. Предыдущий A1-615 runbook фиксирует возможность clean install того же полного APK; это обязательно подтвердить на отдельном чистом устройстве. Не включать legacy first-install mode A1-514: текущий stable contract принимает `UPDATE_EXISTING` + `first_install_authorized=false` и отклоняет `FRESH_INSTALL_AUTHORIZED`.
- Кнопка уже предусмотрена: `AndroidReleaseInfo.php` валидирует stable manifest/receipt/APK; `CmsV10OwnerMotion.php` автоматически переключает текст на «Скачать для Android» и ведёт на `/downloads/android/CELIKOM-Android-stable.apk`. Stable feed — `/updates/android/a1-stable.json`. Не переписывать кнопку вручную, если live smoke проходит.
- Текущие stage/contract/root pins относятся к A1-615 / 100.74. До публикации согласованно обновить exact IDs/имена/версию в owner-stage JSON/workflow, release-contract и тестах, root-promotion workflow, promotion request и всех найденных активных guards. Проверить полный diff и тесты одним проходом. Root consumer должен продолжить требовать exact package/signer/SHA/size/source, root HTTPS receipt, GitHub approval, `UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`.
- После проверки owner diagnostics и clean install: owner-stage exact artifact → подготовка точного promotion request → GitHub protected environment `android-stable-production` → владелец нажимает **Review deployments → Approve and deploy** → root-only Floki promotion без rebuild/re-sign → внешняя проверка immutable APK, generic APK и stable feed → live проверка кнопки и OTA.
- Не использовать legacy `.github/workflows/android-stable-owner-floki-spool.yml` (старый package `pro.celikom.nativeprobe`), hard-disabled `.github/workflows/deploy-celikom-website.yml`, ручной SCP/SSH или прямую запись в public directory.
- Сайт описан в `docs/website/NEXT-CHAT.md` как закрытый. Android download release сам по себе не разрешает снять HTTP Basic или открыть весь сайт/CMS; если обычный посетитель не видит страницу, получить отдельное решение владельца.

Полный порядок, exact source/artifact IDs, файлы с устаревшими pins и checklist: [CELIKOM-PUBLIC-ANDROID-DOWNLOAD-AND-STABLE-RELEASE-HANDOFF-20261231.md](CELIKOM-PUBLIC-ANDROID-DOWNLOAD-AND-STABLE-RELEASE-HANDOFF-20261231.md).

---

## A1-615 / 100.74 standalone first-install и Stable preparation — PAUSED / SUPERSEDED

A1-615 / 100.74 остаётся предыдущей приватной базой и историческим кандидатом. Его clean-install/Stable план больше не является текущей задачей: A1-616 / 100.75 выпущена позднее для проверки support diagnostics. Owner-stage/root-promotion metadata по A1-615 не обновлять и не публиковать. Сначала владелец должен проверить два обращения A1-616; дальнейшая публикация возможна только по отдельному прямому разрешению. Не запускать first-install workflow и не пересобирать APK для этой проверки.

## Режим следующего чата: APK-first, один проход

Основная роль следующего чата — выпускать одну приватную APK по прямому поручению владельца. Обычно владелец передаёт готовый PR/commit, версию и базу установки; задача чата — провести штатный release flow. Если отдельно поручена проверка OTA, тот же проверенный APK дополнительно отправляется в закрытый Floki intake; это staging, а не публикация Stable. Не брать на себя разработку новых функций, диагностику песен, UI/audio/API или самостоятельные улучшения. Если владелец просит только посмотреть диагностику/обсудить проблему, APK не собирать. После передачи APK остановиться и ждать следующего поручения.

**Цель по скорости:** ориентир всего цикла — около 15–20 минут; сам штатный owner build ранее занимал около 8–9 минут. Это ориентир, не повод пропускать проверки. Основные причины прошлых задержек — устаревший versionCode в одном из guard-файлов и несовпадающее ожидаемое имя APK. Поэтому все версии, guards и имена файлов проверяются одним проходом ДО запуска, а не исправляются по одной ошибке за раз.

### Как правильно переносить согласованный PR в main

1. Получить точный PR/commit от владельца и прямое поручение на выпуск APK. Диагностика или обсуждение сами по себе не разрешают сборку.
2. Обновить live `main` HEAD; проверить конкретный PR, base=`main`, точный head SHA, полный diff и обязательные PR checks. Не объединять другие PR.
3. Если diff точно соответствует поручению и все обязательные проверки SUCCESS, объединить только этот PR штатно через GitHub Pull Request. Функциональный код не переносить прямым commit в main, не использовать force-push.
4. После merge заново прочитать live `main`, проверить merge commit и фактический diff. Зафиксировать точный source commit, от которого будет собираться APK.
5. Если PR CI не зелёный, PR не сливать. Если main успел измениться между проверкой и merge, сначала перечитать diff и убедиться, что новая база не меняет согласованный объём.

`main` — единственная каноническая производственная линия, но обычный путь внесения функционального кода в неё — PR → review/checks → merge. Отдельный release-prep commit после merge нужен только для штатного owner-build trigger и должен содержать ровно необходимые release metadata/version updates плюс маркер сборки. Не делать прямые функциональные правки в main.

### Проверка ключей доставки ДО запуска сборки

CMS transport recipient certificate и постоянный APK signing certificate — разные роли и разные ключи. Их fingerprints не обязаны совпадать. Не пытаться расшифровать CMS APK signing keystore: это не тот ключ.

До owner build:
1. Убедиться, что в workflow указан публичный recipient certificate, к которому у владельца реально есть matching private key в P12.
2. Сверить SHA-256 fingerprint сертификата в P12 с fingerprint сертификата, который будет записан в `PRIVATE-DELIVERY-CERT.pem` и `PRIVATE-DELIVERY-MANIFEST.txt`.
3. Выполнить локальный dummy CMS encrypt/decrypt round-trip этим сертификатом и P12. Не использовать реальный APK для теста.
4. В репозитории хранить только публичный сертификат. P12/private key и пароли не коммитить и не выводить в логи.
5. Постоянный APK signer не менять: он отдельно сверяется с установленной CELIKOM и ожидаемым owner signer.

Если существующий artifact зашифрован на сертификат, private key которого отсутствует, его нельзя расшифровать другим P12. Не просить владельца искать неизвестный ключ, если уже есть его рабочий P12: можно delivery-only заменить публичный CMS recipient certificate на сертификат из этого P12, проверить round-trip и выполнить одну повторную приватную сборку той же версии/того же функционального source. Stable/OTA при этом не публиковать.

### Один проход до запуска

1. Одним пакетом сверить актуальный main HEAD, точный PR/head/merge commit, установленную базовую версию, последний релиз в NEXT-CHAT/ledger и свободный versionCode. Не использовать номера из памяти и не считать следующий номер автоматически свободным.
2. Проверить, что именно указанный владельцем PR объединён и его обязательные CI checks успешны. Не объединять другие PR и не менять исходную функциональную правку.
3. Одним поиском сверить все активные места текущей версии: CELIKOM_A1_SOURCE_VERSION_CODE в owner workflow; a1_497_prebuild_gate.py; монотонный guard/разрешённые пары в owner_2025_lspatch2_namespaced_clone_arm13.py; актуальные assertions в test_a1_497_private_owner_update.py, test_a1_498_ota_diagnostics.py, test_a1_563_idb_contribution_status.py; имя внутреннего APK, artifact name, ожидаемое имя в проверках, manifest/provenance и ledger. Сверить versionCode, release label, базовую версию и имя файла между собой. Исторические номера в старых тестах/ledger не переписывать и глобальный replace не делать.
4. Проверить полный diff относительно текущего main: допустимы только PR владельца и необходимые release metadata/version guards. Никаких дополнительных функциональных правок, откатов, чисток «заодно» или смены процесса доставки.
5. Проверить PR CI и доступные A1-562/A1-563 runs именно для нужного candidate commit. Owner workflow уже содержит обязательный validate-private-target-generators; не запускать отдельный дублирующий preflight, а затем второй раз ту же проверку без конкретной причины. A1-562/A1-563 — отдельные source-only проверки; они могут завершиться параллельно с owner workflow. Дождаться их SUCCESS до передачи APK, но не запускать из-за ожидания ещё одну APK-сборку.
6. Для обычной приватной сборки подтвердить main, UPDATE_EXISTING, CELIKOM_A1_ALLOW_FRESH_INSTALL=0, CELIKOM_A1_FIRST_INSTALL_PRIVATE=0, прежний постоянный owner signer и отсутствие публикации Stable/OTA. Для текущей A1-615 standalone Stable задачи использовать уже существующий APK 100.74 и специальный раздел выше; не включать отдельный first-install build mode и не переносить это разрешение на обычные APK. Для отдельно порученной OTA-проверки допустим только закрытый Floki intake; он не является публичным релизом. Не менять Android/Yandex manifest versionName только ради CELIKOM release number: это разные значения.

Если всё согласовано — запускать один owner workflow. Предпочтительный путь текущего процесса: один финальный release-prep commit с маркером [build-only-a1-497], который запускает один owner workflow; если используется workflow_dispatch, он заменяет маркерный запуск, а не дополняет его. Никогда не запускать оба способа для одной версии. На main обычный push без build marker выполняет validation, а build-and-deliver должен быть SKIPPED.

### Если что-то не прошло

- Не делать слепой повтор и не запускать вторую APK-сборку «на всякий случай».
- Открыть конкретный failed job/step и его лог; определить точную причину: код/устаревший guard/имя артефакта или инфраструктура.
- Если причина в версии или имени APK — сверить все активные места из пункта 3 за один проход, внести только необходимые точечные изменения, сохранить исторические значения, проверить полный diff и выполнить затронутые тесты один раз. После этого — один финальный owner workflow.
- Если причина инфраструктурная — сначала проверить, не создан ли уже валидный artifact и не завершилась ли фактически сборка. Повторять только конкретный failed job и только если это не создаст вторую APK и не затронет уже готовый результат. Не перезапускать весь workflow без доказанной необходимости.
- Если неясно, свободна ли версия, совпадает ли подпись или корректен ли artifact — остановиться и сообщить конкретный blocker, не угадывать.

### Что считается готовой передачей

Нужны одновременно: owner validate-private-target-generators=SUCCESS; owner build-and-deliver=SUCCESS; A1-562 и A1-563 для candidate commit — SUCCESS; ровно один ожидаемый artifact; успешная расшифровка; обычный APK с совпадающими manifest/provenance size и SHA-256; успешный apksigner verify; package pro.celikom.yandex.nativeclonelab; ожидаемый versionCode; постоянная owner-подпись; UPDATE_EXISTING поверх согласованной базы. Если build-and-deliver SKIPPED — APK не создана. Build/signature PASS не означает физический runtime PASS.

После доставки — одна обязательная cleanup-проверка и обновление документов. Если cleanup commit запускает owner workflow из-за paths, допустим validate=SUCCESS + build=SKIPPED; это не повод запускать build повторно. Для ручной установки владелец получает обычный APK, не CMS/ZIP. Для OTA-кандидата закрытый Floki intake очищается только после подтверждённой публикации; при ошибке публикации intake сохраняется для безопасного повтора без новой APK-сборки. После передачи — остановиться.

---

## 1. Предрелизная сверка

1. Прочитать `docs/android/NEXT-CHAT.md` и верхнюю актуальную запись `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`.
2. Проверить GitHub:
   - репозиторий `manufact-test/nomusic`, ветка `main`;
   - актуальный HEAD SHA и дерево;
   - PR действительно merged;
   - source commit и точный diff относительно принятой базы;
   - нет ли более свежего релиза или занятого versionCode.
3. Уточнить базовую установленную версию у владельца. Последний выпущенный Stable — CELIKOM **100.73 / 24025701**; он опубликован 31.12.2026. Предыдущий OTA candidate был собран поверх 100.71 / 24025699, но фактически установленную на телефоне версию владелец ещё должен подтвердить. Перед каждой новой сборкой получить актуальную базу от владельца или из свежей диагностики; не считать автоматически, что опубликованный Stable уже установлен. VersionCode не переиспользовать.
4. Проверить, что задача действительно требует новой APK и владелец поручил её собрать. Если пользователь прислал только диагностику или просит изучить поведение — сначала анализ, без сборки.

## 2. Версия и область изменений

Не назначать номер по памяти и не считать, что «следующий номер» автоматически свободен. Согласовать versionName и versionCode по ledger, текущему APK/manifest, builder и guard-тестам.

Для новой версии согласованно проверить все места, где версия фиксируется:
- `CELIKOM_A1_SOURCE_VERSION_CODE` в owner workflow;
- `android/native-yandex-hooklab/ci/a1_497_prebuild_gate.py`;
- `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py` — монотонный guard и разрешённые пары branch/version;
- `test_a1_497_private_owner_update.py`;
- `test_a1_498_ota_diagnostics.py`;
- `test_a1_563_idb_contribution_status.py`;
- artifact name, README, provenance/manifest assertions и release ledger.

Искать старые номера глобально по репозиторию, но не заменять их механически: исторические тесты и записи должны сохранять старые значения, а текущие guard assertions должны ссылаться на новый кандидат. Менять только те проверки, которые действительно обязаны принять новую версию. Не ослаблять защитные условия и не удалять проверки ради зелёного CI.

## 3. Проверки до запуска сборки

До запуска owner workflow должны быть подтверждены:
- все обязательные PR CI для конкретного PR — SUCCESS;
- точный source diff допустим по `a1_497_prebuild_gate.py`;
- версия монотонна и свободна, все активные version guards и ожидаемые имена APK согласованы;
- delivery mode — строго `UPDATE_EXISTING`;
- first-install флаги выключены;
- signer — прежний постоянный owner signer;
- изменения не затрагивают запрещённые области.

Внутри единственного owner workflow job `validate-private-target-generators` выполняет обязательный full-diff/source/JVM/JS/protected-scope gate и должен завершиться SUCCESS до запуска зависимого `build-and-deliver`. A1-562 и A1-563 — отдельные source-only workflows: сверять их по candidate commit и дождаться SUCCESS до передачи APK; они не являются поводом запускать второй owner build.

Если проверка падает:
1. Не запускать сборку.
2. Открыть именно failed job/step и его log.
3. Определить, это реальная регрессия, устаревшая версия в assertion или ошибка инфраструктуры.
4. Исправить только подтверждённую причину.
5. Перед следующим запуском проверить текущий HEAD и diff. Не делать слепых повторов.

Полезный урок A1-606: несколько prebuild запусков остановились на устаревших ожиданиях 24025694 в guard-тестах. Были точечно согласованы текущие проверки A1-498 и A1-563 с 24025695, после чего A1-562, A1-563 и owner prebuild прошли. Это не повод заранее переписывать все исторические номера.

A1-607/608: после PR #186 и точечного обновления активных version guards один owner workflow выполнил validate и build в одном запуске; first-install gate остался SKIPPED, A1-562/A1-563 прошли. После расшифровки CMS стандартный transport certificate восстановлен, временный закрытый ключ удалён. Повторную APK-сборку не запускать.

A1-609/610: PR #187 merged; A1-562/A1-563 и owner validation прошли. Owner workflow #52841199869 выполнил validate и build; first-install gate SKIPPED. APK 100.69/24025697 собрана и проверена; стандартный transport certificate восстановлен, временный ключ удалён. Runtime на HONOR 50 не подтверждён.

A1-611: PR #188 merged; все PR CI, A1-562 #52852156257, A1-563 #52852156396 и owner validation #52852156288 прошли. В одном owner workflow выполнены validate (20/20) и build SUCCESS; first-install gate SKIPPED. APK 100.70/24025698 собрана, расшифрована, сверена по SHA/размеру/manifest и постоянной owner-подписи. Стандартный transport certificate восстановлен, временный recipient private key удалён. Cleanup/docs commit `2fa4a8625f712732ab71c6667f4704fa7b04406a`: owner validation SUCCESS (20/20), build SKIPPED; отдельные A1-562 #52854406747 и A1-563 #52854406849 — SUCCESS. Второй APK build не запускался. Runtime на HONOR 50 не подтверждён.

## 4. Единственный owner build

Workflow:
`.github/workflows/android-a1-497-owner-private.yml`

В нём:
- `validate-private-target-generators` запускает mandatory exact-diff/source/JVM/JS/protected-scope checks;
- `build-and-deliver` зависит от validate и выполняется только при `workflow_dispatch`, маркере `[build-only-a1-497]` или отдельном first-install маркере.

Для обычной частной APK:
- только ветка `main`;
- только `UPDATE_EXISTING`;
- `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`;
- `CELIKOM_A1_FIRST_INSTALL_PRIVATE=0`;
- `CELIKOM_A1_DELIVERY_MODE=UPDATE_EXISTING`;
- один способ запуска: commit message с `[build-only-a1-497]` **или** ручной `workflow_dispatch`. Не использовать оба для одной версии.
- никогда не ставить `[first-install-a1-497]` в задаче обычного обновления.

Предпочтительно, чтобы один финальный owner workflow выполнил validate и затем build в рамках одного run. Не запускать заранее validate-only workflow без причины, а затем снова тот же полный validate через marker/dispatch: это лишний повтор. Если нужен отдельный preflight для диагностики, он не должен содержать build marker; build job в таком run должен быть SKIPPED.

Успех сборки означает только то, что оба job завершились SUCCESS. Проверить:
- run head SHA совпадает с запланированным source commit;
- `validate-private-target-generators=SUCCESS`;
- `build-and-deliver=SUCCESS`;
- artifact создан ровно один и имеет ожидаемое имя.

Если build job SKIPPED — APK не создана. Не сообщать, что сборка готова.

## 5. Проверка APK и закрытая подготовка OTA

GitHub Actions artifact намеренно содержит зашифрованный CMS bundle и metadata, а не plaintext APK. Не отдавать пользователю artifact ZIP и не путать CMS с установочным файлом.

В актуальном owner workflow предусмотрены два независимых канала:
- зашифрованный CMS bundle в GitHub Actions — для приватной передачи APK владельцу;
- точная обычная APK, отправленная по SSH в закрытый Floki intake `receive-a1-apk` — только для последующей owner-approved OTA-публикации. В receipt фиксируются run, attempt, имя, размер и SHA-256. Это не публичный каталог и не Stable.

Для приватной ручной установки:
1. Проверить `PRIVATE-DELIVERY-MANIFEST.txt`, `BUILD-PROVENANCE.json`, recipient certificate fingerprint и `SHA256SUMS.txt`.
2. Расшифровать CMS соответствующим recipient private key в защищённом временном окружении.
3. Удалить временный private key после успешной расшифровки; не затрагивать постоянный owner keystore.
4. Проверить обычный файл: ровно одна APK, размер/SHA, `apksigner verify`, package `pro.celikom.yandex.nativeclonelab`, versionCode, постоянная owner-подпись, `UPDATE_EXISTING` и правильная база установки.
5. Передать владельцу сам обычный `.apk` и SHA-256. Build/signature PASS не означает runtime PASS.

Для OTA-публикации:
1. Owner-stage workflow проверяет точный зашифрованный artifact, provenance, source run, recipient certificate fingerprint и отсутствие plaintext APK в публичном artifact.
2. После успешного owner-stage владелец отдельно подтверждает GitHub Environment `android-stable-production`.
3. Root publisher читает закрытый intake receipt по source run/attempt и сверяет имя, размер и SHA-256. Он повторно проверяет фактическую APK, постоянную подпись, package, versionCode, `UPDATE_EXISTING` и базу установки.
4. Только после всех проверок root publisher обновляет Stable feed и публичный APK URL. До owner approval публичный feed не меняется.

**Перед protected approval/root promotion обязательно синхронизировать promotion request на двух refs:** `.github/release/android-a1-497-promotion-request.json` в `main` и в `feature/android-main-update-center-20261220`. Root workflow делает checkout `main` и читает request именно оттуда, а не из trigger branch. Сверить одним проходом versionCode, APK SHA-256, build_run, verify_run и source_commit с owner-stage metadata и approved marker. Если branch request обновлён, а main остался на предыдущей версии, protected approval может пройти, но root preflight завершится ошибкой по несовпадению approved marker. Исправить только release metadata, затем повторно запустить preflight через существующий protected-promotion trigger; APK не пересобирать и не запрашивать повторный approval, если exact marker уже записан.
5. Если root publication не завершилась успешно, intake и receipt сохраняются для диагностики/повтора; повторную APK-сборку не запускать. После подтверждённой публикации intake удаляется автоматически.

## 6. Обязательная уборка после доставки

После OTA-публикации проверить, что root publisher подтвердил публичный HTTPS feed и точный APK SHA-256, а временный Floki intake/receipt удалены. При ошибке публикации intake должен остаться для повторной проверки; не удалять его вручную до выяснения причины.

Для ручной CMS-расшифровки использовать только recipient private key, предназначенный владельцу; удалять его после использования. Не менять recipient certificate без отдельной необходимости, не трогать постоянный owner signer и не коммитить закрытые ключи.

Docs-only cleanup commit не должен содержать `[build-only-a1-497]` и не должен повторно запускать build. Если workflow сработал от paths, допустим validate SUCCESS + build SKIPPED.

Не менять постоянную подпись APK и не коммитить секреты/приватные ключи.

## 7. Документы и честный статус

После успешной передачи обновить:
- `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`;
- `docs/android/NEXT-CHAT.md`.

Зафиксировать PR, source/merge commit, workflow run, CI, versionName/versionCode, базовую версию, package, install mode, signer fingerprint, имя файла, размер, SHA-256, artifact ID и cleanup. Отдельно указать runtime:
- build/signature PASS не равен runtime PASS;
- Redroid/эмуляторная инфраструктурная ошибка не означает, что приложение проверено;
- только реальная проверка на целевом HONOR 50 подтверждает поведение на устройстве.

## 8. Безопасная работа с GitHub tree/commit

При работе через GitHub API:
1. Получить актуальный branch `main` и его commit SHA.
2. Получить tree SHA именно этого HEAD commit.
3. Создавать новый tree с `base_tree_sha` текущего HEAD tree и только нужными изменениями.
4. Создать commit с parent SHA текущего HEAD.
5. Обновить ref с compare-and-swap `expected_sha=current_HEAD`, `force=false`.
6. Сразу проверить новый HEAD, commit diff и список изменённых файлов.

Никогда не строить новый tree поверх случайного/старого commit tree и не предполагать, что передача одного файла автоматически сохраняет остальные файлы. Если HEAD изменился — остановиться, перечитать актуальный tree и пересобрать изменения. После каждой правки проверять diff до следующего действия.

---

## Предыдущий подтверждённый релиз A1-607/608

- PR #186, merge commit `bc37398493e04b4c04443f646bbe49cf0262cdfd`; PR head `0e2ae50ff5e012e653b3f3d76f3ccc4795de923c`.
- Source commit сборки: `3f70b0847f802e30c87bbf673bbbcbb0bde88bd8`.
- Owner workflow run #52827701027 — оба job SUCCESS; first-install gate SKIPPED.
- A1-562 #52827701029, A1-563 #52827701049 и owner prebuild #52824550799 — SUCCESS.
- CELIKOM 100.68 / 24025696, UPDATE_EXISTING over 100.67 / 24025695.
- APK: `CELIKOM-10068-24025696.apk`, 72 675 366 bytes.
- SHA-256: `72835210d0b1f295e0d8bfa042ce1bd613fba56e46660bf67032270ae836cb0d`.
- Package: `pro.celikom.yandex.nativeclonelab`; Android manifest versionName `2025.10.4 #120.1gpr`.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- CMS artifact #18273705544: ZIP SHA-256 `33368bb2d9a405391ede010c884f58a9cbeddd708814c2910bcadc655333462e`; CMS SHA-256 `0b8ae0114498ca4a30251e0dd6c9139ac89c7dc02552807833b33b485b20f91f`. В GitHub загружался только зашифрованный CMS, не plaintext APK.
- Временный transport cert SHA-256 `37:D0:E6:6B:12:A4:F2:AC:4E:DC:76:41:88:3D:85:79:A5:85:97:4B:DA:32:20:2C:B4:0D:E0:FD:83:CD:0F:7F`; стандартный cert восстановлен (SHA-256 `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`), временный закрытый ключ удалён.
- Runtime на HONOR 50 не подтверждён; native_runtime_tested=false, Redroid guest APEX/init infrastructure failure.

## Предыдущий подтверждённый релиз A1-609/610

- PR #187, merge commit `e56f4beba1aa7f1956c5fe9e9555ae3c6cc04a24`; PR head `4b25dabc758b7a5ff7ede3387089cd17a21f3871`.
- Source commit сборки: `94a0cf4535420280765d133e54bf0ee71ca1c0da`.
- Owner workflow run #52841199869 — validate и build SUCCESS; first-install gate SKIPPED.
- A1-562 #52841199789, A1-563 #52841199750 и все три PR CI — SUCCESS.
- CELIKOM 100.69 / 24025697, UPDATE_EXISTING over 100.68 / 24025696.
- APK: `CELIKOM-10069-24025697.apk`, **72 683 558 bytes**.
- SHA-256: `0b6e5f84b59ad8522580c61981be373a1ab0cd5695ea9558999e17f5cfaf6b77`.
- Package: `pro.celikom.yandex.nativeclonelab`; Android manifest versionName `2025.10.4 #120.1gpr`.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- CMS artifact #18278566387: ZIP SHA-256 `5894921799ef50fe7934968214e5268d8922edd4e52a445fc9d4ea72e193fd11`; CMS SHA-256 `b568dc32572b48cdb0ffbe6eb9a50f098889a24d773475a8748267a3dd405bae`. В GitHub загружался только зашифрованный CMS, не plaintext APK.
- Temporary transport cert SHA-256 `D2:67:5E:4A:CD:76:39:0E:19:7F:D7:F6:94:9C:DB:EC:2F:FB:99:07:AB:7B:FE:78:B8:44:70:FE:CB:FD:95:77`; стандартный cert восстановлен (SHA-256 `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`), временный закрытый ключ удалён.
- Runtime на HONOR 50 не подтверждён; `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`.
- Без first-install, удаления данных, Stable/OTA/Floki/Store или публичной публикации. Следующую APK не собирать без отдельного поручения владельца.

## Последний подтверждённый релиз A1-611

- PR #188, merge commit `bf79ecbf87f2ffd770e4fd672393ced089a798ca`; PR head `ee57485ab0ce45d543c2b5c0820a2258da50577f`.
- Source commit сборки: `a7455cf31137797c74f90d47d618ecb46731fc1b`.
- Owner workflow run #52852156288 — `validate-private-target-generators=SUCCESS` (20/20), `build-and-deliver=SUCCESS`; first-install gate SKIPPED.
- A1-562 #52852156257, A1-563 #52852156396 и все PR CI checks — SUCCESS.
- CELIKOM 100.70 / 24025698, UPDATE_EXISTING over 100.69 / 24025697.
- APK: `CELIKOM-10070-24025698.apk`, **72 683 558 bytes**.
- SHA-256: `8088f08f0aee4242e462628917d09cf1fd8f567a430a405a1f3ca840eb332931`.
- Package: `pro.celikom.yandex.nativeclonelab`; Android manifest versionName `2025.10.4 #120.1gpr`.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- CMS artifact #18282543477: ZIP SHA-256 `b2e8cd0bd6d5f4df6e4fd32e5ca4e4fb034f1e2108415a05b30393dc6fa5c347`; CMS SHA-256 `dd129b1bfa519ca96348ffb7861965e39c6ffd63c88312d62bc2e2e5540c0d94`. В GitHub загружался только зашифрованный CMS, не plaintext APK.
- Temporary transport cert SHA-256 `CC:79:28:14:BF:CC:DC:FB:58:4D:81:54:21:A6:38:9A:A7:65:99:E4:38:14:24:74:8E:FC:AA:16:49:3B:3F:7B`; стандартный cert восстановлен (SHA-256 `95:84:32:7A:96:34:20:09:84:0F:17:2E:99:86:AF:5D:54:9A:4F:5B:FC:D0:95:37:9B:D8:68:0C:E3:0C:E6:E7`), временный закрытый ключ удалён.
- Runtime на HONOR 50 не подтверждён; `native_runtime_tested=false`, `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`.
- Без first-install, удаления данных, Stable/OTA/Floki/Store или публичной публикации. Следующую APK не собирать без отдельного поручения владельца.

