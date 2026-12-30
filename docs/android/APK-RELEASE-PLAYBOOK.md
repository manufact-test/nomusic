# CELIKOM Android — стандартная процедура приватного APK-релиза

Дата актуализации: 31.12.2026. Основной workflow: `.github/workflows/android-a1-497-owner-private.yml`.

## Назначение и границы

Эта процедура предназначена для выпуска одной приватной APK владельцу на тестирование. Она не является публикацией продукта. Обычный режим — `UPDATE_EXISTING` поверх уже установленной CELIKOM с сохранением данных и прежней постоянной подписи.

Нельзя без отдельного прямого поручения владельца:
- выпускать first-install APK;
- удалять/переустанавливать приложение или очищать данные;
- менять Stable, OTA, Floki, Store, публичные каталоги или публичные релизы;
- менять UI, audio, ID-A/ID-B, API, POST/Upload или соседние механизмы;
- запускать несколько сборок «на всякий случай».

## 1. Предрелизная сверка

1. Прочитать `docs/android/NEXT-CHAT.md` и верхнюю актуальную запись `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`.
2. Проверить GitHub:
   - репозиторий `manufact-test/nomusic`, ветка `main`;
   - актуальный HEAD SHA и дерево;
   - PR действительно merged;
   - source commit и точный diff относительно принятой базы;
   - нет ли более свежего релиза или занятого versionCode.
3. Уточнить базовую установленную версию. Для последнего релиза A1-611 это 100.69 / 24025697. CELIKOM 100.70 / 24025698 уже выпущена; её versionCode нельзя использовать повторно.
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

До build должны быть подтверждены:
- все обязательные PR CI для конкретного PR — SUCCESS;
- A1-562 — SUCCESS;
- A1-563 — SUCCESS;
- owner prebuild/full-diff gate — SUCCESS;
- точный source diff допустим по `a1_497_prebuild_gate.py`;
- версия монотонна и свободна;
- delivery mode — строго `UPDATE_EXISTING`;
- first-install флаги выключены;
- signer — прежний постоянный owner signer;
- изменения не затрагивают запрещённые области.

Если проверка падает:
1. Не запускать сборку.
2. Открыть именно failed job/step и его log.
3. Определить, это реальная регрессия, устаревшая версия в assertion или ошибка инфраструктуры.
4. Исправить только подтверждённую причину.
5. Перед следующим запуском проверить текущий HEAD и diff. Не делать слепых повторов.

Полезный урок A1-606: несколько prebuild запусков остановились на устаревших ожиданиях 24025694 в guard-тестах. Были точечно согласованы текущие проверки A1-498 и A1-563 с 24025695, после чего A1-562, A1-563 и owner prebuild прошли. Это не повод заранее переписывать все исторические номера.

A1-607/608: после PR #186 и точечного обновления активных version guards один owner workflow выполнил validate и build в одном запуске; first-install gate остался SKIPPED, A1-562/A1-563 прошли. После расшифровки CMS стандартный transport certificate восстановлен, временный закрытый ключ удалён. Повторную APK-сборку не запускать.

A1-609/610: PR #187 merged; A1-562/A1-563 и owner validation прошли. Owner workflow #52841199869 выполнил validate и build; first-install gate SKIPPED. APK 100.69/24025697 собрана и проверена; стандартный transport certificate восстановлен, временный ключ удалён. Runtime на HONOR 50 не подтверждён.

A1-611: PR #188 merged; все PR CI, A1-562 #52852156257, A1-563 #52852156396 и owner validation #52852156288 прошли. В одном owner workflow выполнены validate (20/20) и build SUCCESS; first-install gate SKIPPED. APK 100.70/24025698 собрана, расшифрована, сверена по SHA/размеру/manifest и постоянной owner-подписи. Стандартный transport certificate восстановлен, временный recipient private key удалён. Runtime на HONOR 50 не подтверждён.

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

## 5. Проверка и передача APK

GitHub Actions artifact намеренно содержит зашифрованный CMS bundle и metadata, а не plaintext APK. Не отдавать пользователю artifact ZIP и не путать CMS с установочным файлом.

После получения artifact:
1. Проверить `PRIVATE-DELIVERY-MANIFEST.txt` и `BUILD-PROVENANCE.json`: version, package, install mode, source commit, APK size/SHA, signer.
2. Расшифровать CMS соответствующим recipient private key в защищённом временном окружении.
3. Удалить временный private key после успешной расшифровки; не затрагивать постоянный owner keystore.
4. Проверить обычный файл:
   - расширение и file type — Android APK;
   - ровно одна APK, не ZIP;
   - размер и SHA-256 совпадают с manifest/provenance;
   - `apksigner verify` проходит;
   - package name — `pro.celikom.yandex.nativeclonelab`;
   - versionName/versionCode — ожидаемые;
   - signer SHA-256 совпадает с постоянной owner-подписью;
   - install mode — `UPDATE_EXISTING`, база — та версия, которая реально установлена у владельца.
5. Передать владельцу сам обычный `.apk` и SHA-256. Не заявлять, что APK проверена на телефоне, если был только build/signature gate.

## 6. Обязательная уборка после доставки

Если workflow временно менялся для CMS-транспорта:
- восстановить исходный стандартный transport certificate из проверенного baseline;
- сравнить fingerprint с baseline;
- убедиться, что временный recipient private key удалён;
- проверить итоговый diff workflow;
- docs-only cleanup commit не должен содержать `[build-only-a1-497]` и не должен повторно запускать build. Если workflow сработал от paths, допустим validate SUCCESS + build SKIPPED.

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

