**АКТУАЛЬНОЕ ПРИМЕЧАНИЕ (14.12.2026): интеграция уже завершена, combined APK собрана. Не повторять merge. Следующая работа идёт в существующей integration branch; подробности — в разделе 13 и новом post-combined handoff.**

# A1-405 — план интеграции двух Android веток и единой owner APK

Дата: 14.12.2026.  
Назначение: обязательная инструкция для следующего чата после завершения song-status latency fix.

## 1. Цель

Собрать в одной рабочей ветке и одной APK две независимые работы CELIKOM Android A1-405:

1. Current-song / Publisher Track ID / status latency — уже внесённые исправления статусов и identity; задача остаётся частично выполненной из-за незакрытой задержки получения Publisher Track ID.
2. Android Account / Passport P0 — исправление повторяющегося системного Account / Passport access окна.

Решение владельца от 14.12.2026: не ждать полного закрытия song-status latency. Собрать одну APK с текущим частичным состоянием song-status и исправлением Account / Passport, чтобы владелец проверил Android на единственном HONOR 50. Остаточную задержку продолжить чинить после проверки. Исходные ветки сохранить.

## 2. Точки сравнения

Repository: manufact-test/nomusic  
Common base: 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363

Current-song branch:
- experiment/android-a1-metrica-init-state-observer-arm13-20261112
- HEAD на момент handoff: 21a508f06cde7af9f448c6b39530d7ae18fe217f
- At code/documentation checkpoint 21a508f, 16 commits ahead of common base. Additional docs-only handoff commits were appended afterward; obtain the live compare before creating the integration branch or merging.

Account branch:
- experiment/android-a1-account-prompt-p0-20261214
- HEAD на момент handoff: 3b191e646089c6a532b149b1ed30c79b60e8f921
- 75 commits ahead of common base.

Compare: DIVERGED; merge-base — common base. Перед любым merge обязательно повторно получить live HEAD и выполнить compare. Приведённые SHA — контрольные точки, не замена live verification.

Integration branch:
experiment/android-a1-405-combined-owner-honor50-20261214

Создана от current-song branch. В неё объединяется Account / Passport branch отдельным merge commit. Обе исходные ветки остаются нетронутыми.

## 3. Что переносим из current-song branch

Последний runtime code commit: dc18f1abe78b271b1f92d14fe7b6b73da4435abd.  
Последний test-only workflow commit: 2f721af663b99f166ca2bcf3672d771d7e1fe106.

Сохранить:
- NativeCurrentSong identity-wait label fix;
- строгие canSuggest()/canUpload() gates;
- NativeCurrentSongStatusTrace bounded dedup;
- 12-transition synthetic no-loss test;
- actual embedded WebPanel tests;
- A1-392 / A1-393 / A1-396 / A1-397 regressions;
- owner signer and artifact tests;
- все новые исправления Publisher ID correlation, которые следующий чат должен добавить до интеграции.

Current-song bug ещё не закрыт: задержка получения/привязки точного Publisher Track ID не устранена. Сначала закончить её.

## 4. Что переносим из Account / Passport branch

Account branch HEAD: 3b191e646089c6a532b149b1ed30c79b60e8f921.  
Runtime fix: c63ef6c375f4d98fce5b797c96ae11eab860d00f.  
Workflow/provenance fix: 3431a19067b25d1a194f9221d2139397252a14eb.

Сохранить:
- clone-owned Authenticator account type;
- clone-owned SyncAdapter authority;
- exact resource table rewrite и parity checks;
- PackageManager resolve MAIN / LAUNCHER;
- package-prefix validation resolved Activity;
- Activity permission checks;
- foreign-package filtering;
- safe failure handling;
- provenance parser fix;
- Android 13 Redroid boot/install/launch/process/resumed gate;
- все account audit scripts и tests;
- account-specific owner build/provenance assertions.

Ожидаемые clone-owned resources:
- com.yandex.passport.pro.celikom.yandex.nativeclonelab
- com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab

Фактический launcher component, найденный на Redroid:
pro.celikom.yandex.nativeclonelab/ru.yandex.music.main.MainScreenActivity

Redroid подтверждает только install/startup path. На чистом Redroid нет owner Yandex account, поэтому исчезновение Account prompt там не проверяется. HONOR 50 acceptance остаётся обязательной.

## 5. Реальные конфликты файлов

Сравнение обеих веток от общей базы подтвердило ровно два файла, изменённых в обеих ветках:

1. android/native-yandex-hooklab/ci/owner_phone_diagnostic_artifact.py
2. android/native-yandex-hooklab/ci/test_owner_build_only_artifact.py

### owner_phone_diagnostic_artifact.py

Current-song branch:
- OUTPUT_NAME_405_DIAGNOSTIC;
- OUTPUT_NAME_405_FINAL;
- CELIKOM_A1_BUILD_FLAVOR=diagnostic/final;
- exporter не требует account trial flags.

Account branch:
- OUTPUT_NAME_405 = CELIKOM-A1-405-HONOR50-20261214.apk;
- для output_version 405 обязательно требует:
  passport_sync_config_trial_only=true;
  independent_clone_owned_account_type_trial_only=true.

Нужно сделать один combined contract:
- использовать один OUTPUT_NAME_405 = CELIKOM-A1-405-HONOR50-20261214.apk;
- использовать BUILD_OUTPUT_VERSION=405 и BUILD_FLAVOR=combined;
- обязательно сохранить account report assertions;
- сохранить signer equality, PERSISTENT_OWNER_SIGNER, UPDATE_EXISTING, fresh_install_authorized=false, provenance, SHA-256 и size checks;
- не создавать две копии APK и не переиспользовать диагностическое имя как будто оно уже final.

### test_owner_build_only_artifact.py

Объединить тесты обеих веток:
- сохранить исторические owner artifact contracts и A1-404 workflow contract без изменений;
- добавить test для единственного combined filename и BUILD_FLAVOR=combined;
- проверять, что exporter не пропускает сборку при отсутствии обеих account trial flags;
- проверить, что не допускается fresh install и сохраняется прежний owner signer.

A1-404 workflow и его старые проверки не переписывать ради combined A1-405.

## 6. Branch isolation — адаптировать, но не удалять

Account branch содержит жёсткие проверки имени исходной ветки:
- ci/a1_405_account_prompt_audit.py: BRANCH и GITHUB_REF_NAME;
- ci/a1_405_redroid_install_existing_apk.py: BRANCH и GITHUB_REF_NAME;
- .github/workflows/android-a1-405-owner-build-only.yml: push branch и явные проверки GITHUB_REF_NAME.

Current-song branch содержит свои branch guards:
- ci/owner_2025_lspatch2_namespaced_clone_arm13.py: BRANCH и GITHUB_REF_NAME;
- .github/workflows/android-a1-405-status-latency-jvm.yml: branch trigger;
- .github/workflows/android-a1-405-diagnostic-build-only.yml: branch trigger и explicit branch check.

При переходе на integration branch:
1. Обновить разрешённое имя branch в каждом затронутом guard.
2. Сохранить строгую проверку repository, branch, package scope и source.
3. Не удалять branch isolation и не разрешать произвольную ветку.
4. Обновить соответствующие unit tests.
5. В combined workflow запускать все нужные тесты на integration branch.

Status-only diagnostic workflow выставляет OWN_ACCOUNT_TYPE_TRIAL=0. Не использовать его для финальной combined APK. Его можно сохранить как исторический диагностический workflow, но combined owner build должен иметь отдельный однозначный workflow.

## 7. Owner builder и version guard

Current-song branch содержит:
- CELIKOM_A1_SOURCE_VERSION_CODE;
- ASCII/digit validation;
- guard: version code не ниже 24025542.

Account branch owner builder содержит hardcoded VERSION=24025542.

В combined builder сохранить более строгий current-branch monotonic guard, не заменять его hardcoded version. Проверить, что source APK и результирующий package сохраняют versionCode не ниже установленной версии.

Не менять package:
pro.celikom.yandex.nativeclonelab

Не менять owner signer:
048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf

## 8. Обязательные env flags combined build

Combined owner build должен включать:

- CELIKOM_A1_BUILD_ONLY=1
- CELIKOM_A1_BUILD_OUTPUT_VERSION=405
- CELIKOM_A1_BUILD_FLAVOR=combined
- CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL=1
- CELIKOM_A1_PASSPORT_SYNC_TRIAL=1
- CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL=1
- CELIKOM_A1_ALLOW_FRESH_INSTALL=0
- CELIKOM_A1_SOURCE_VERSION_CODE не ниже 24025542
- persistent owner keystore / alias / passwords из существующих GitHub Secrets
- CELIKOM_A1_OWNER_CERT_SHA256 / installed signer expectation

Проверить в build report:
- passport_sync_config_trial_only=true;
- independent_clone_owned_account_type_trial_only=true;
- owner_apk_signer_provenance=PERSISTENT_OWNER_SIGNER;
- owner_apk_signer_verified=true;
- owner_apk_install_mode=UPDATE_EXISTING;
- owner_apk_fresh_install_authorized=false;
- package pro.celikom.yandex.nativeclonelab;
- binary_published=false;
- product_release=false.

Не брать OWN_ACCOUNT_TYPE_TRIAL=0 из status-only diagnostic workflow.

## 9. Полный единый test/build gate

Song-status:
- NativeCurrentSong Java tests;
- PublisherFileInfoRevisionCorrelation tests;
- NativeCurrentSongStatusTrace / privacy / buffer / 12-transition tests;
- actual embedded WebPanel Node tests;
- A1-392 / A1-393 / A1-396 / A1-397;
- A1-405 status trace contract;
- owner artifact and persistent signer tests.

Account / Passport:
- A1-398 auth-token witness tests;
- a1_passport_sync_exact tests;
- A1-405 account prompt audit tests;
- A1-405 passport callgraph audit tests/workflow;
- A1-405 Redroid install-existing-APK tests;
- account resource parity and clone-owned account type assertions;
- activity resolution, permission and foreign-package tests.

Build/runtime:
- Gradle assembleDebug;
- full x64 compile;
- paired ARM13 25/25;
- clone-alone ARM13 25/25;
- Android 13 Redroid native ARM64+ARMv7 boot;
- install exact owner-signed APK;
- PackageManager MAIN/LAUNCHER resolution;
- am start -W, Status: ok;
- process present and resumed foreground after settle;
- cleanup runner guest.

После последнего изменения кода повторить все относящиеся к изменению gates. Не выдавать unit test или Redroid startup за HONOR 50 owner acceptance.

## 10. Способ выдачи APK

По решению владельца не создавать GitHub Release, Draft Release, отдельную зашифрованную сборку или несколько вариантов APK. Workflow загружает ровно один installable APK и сопровождающие README / provenance / SHA-256 как один обычный GitHub Actions artifact `celikom-a1-405-honor50-apk`.

APK остаётся подписанной тем же persistent owner signer и предназначена для UPDATE_EXISTING поверх установленной CELIKOM. Это одна версия для единственного HONOR 50, а не публикация продукта. Для загрузки Actions artifact не нужен отдельный Release token.

## 11. Финальный deliverable

После полного PASS:
- ровно одна APK `CELIKOM-A1-405-HONOR50-20261214.apk` с текущими song-status changes и Account / Passport fix;
- один GitHub Actions artifact `celikom-a1-405-honor50-apk` с APK, инструкцией, provenance и SHA-256;
- проверка APK package / versionCode / ABI / signer / SHA-256 / UPDATE_EXISTING;
- package / versionCode / ABI / signer / provenance / UPDATE_EXISTING checks;
- короткая инструкция установки;
- единый HONOR 50 acceptance checklist;
- никаких GitHub Releases, Draft Releases или публикаций в магазине.

Не считать задачу принятой до реального owner PASS на HONOR 50.


## 11. Зафиксированное решение владельца от 14.12.2026

- Song-status не блокирует выдачу APK: статус задачи PARTIALLY_COMPLETED.
- В APK включается уже реализованная текущая логика статусов, но задержка Publisher Track ID остаётся открытой для дальнейшей работы.
- Исправление Android Account / Passport включается в ту же самую APK.
- Пользователь проверяет одну сборку на HONOR 50; после результата продолжаем устранять оставшуюся song-status latency.
- Никаких дополнительных вариантов APK и отдельных релизов не создавать.

## 12. Фактический результат интеграции и сборки — 14.12.2026

- Integration branch: `experiment/android-a1-405-combined-owner-honor50-20261214`.
- Merge commit: `096c6433c71df5f31451987edc3c1c22cf27457`.
- Merge parents: current-song `b66c11c7b72a16bb3f04498c69e015d238121cc8` и Account / Passport `3b191e646089c6a532b149b1ed30c79b60e8f921`.
- Build source commit: `5fd754dfa1b7d975c51518083176fca16663d122`.
- GitHub Actions run #36: `49315346933` — SUCCESS.
- Единственный artifact: `celikom-a1-405-honor50-apk`, artifact ID `16767271801`.
- Единственный APK: `CELIKOM-A1-405-HONOR50-20261214.apk`.
- APK SHA-256: `003b939b0e9589426b838a32368810b675c9a9d8ee1ca9aa7e62ebc6d6120320`.
- Размер: 71,983,084 bytes. Package: `pro.celikom.yandex.nativeclonelab`. Version code: `24025542`.
- Owner signer SHA-256 совпадает с закреплённой подписью: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: `UPDATE_EXISTING`; fresh install запрещён.
- Android 13 Redroid boot, install и foreground launch: PASS.
- Account prompt на Redroid не тестировался: на чистом госте нет owner Yandex account. HONOR 50 owner acceptance обязателен.
- Song-status state: PARTIALLY_COMPLETED; Publisher Track ID latency остаётся открытой.
- Никаких GitHub Releases / Draft Releases не создавалось. Выдаётся один Actions artifact с одной APK.


---

## 13. Актуальное состояние после первой combined owner APK — 14.12.2026

**Важно: интеграция двух веток уже выполнена. Не запускать повторный merge.**

Фактический результат:
- integration branch: `experiment/android-a1-405-combined-owner-honor50-20261214`;
- merge commit: `096c6433c71df5f31451987edc3c1c22cf27457`;
- build source: `5fd754dfa1b7d975c51518083176fca16663d122`;
- Actions run #36: `49315346933` SUCCESS;
- единственный artifact: `celikom-a1-405-honor50-apk`, ID `16767271801`;
- APK SHA-256: `003b939b0e9589426b838a32368810b675c9a9d8ee1ca9aa7e62ebc6d6120320`;
- package: `pro.celikom.yandex.nativeclonelab`;
- versionCode: 24025542;
- owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- UPDATE_EXISTING; fresh install запрещён.

Новая диагностика владельца:
- CELIKOM-A1-Diagnostics-1797261450254.txt;
- SHA-256 `7a246d9f3c06a37c166001eef9dcacf6b6ee555f46c3b08a44940619ffa5b306`;
- две приложенные копии идентичны;
- buffer dropped 3,305 events / 675,474 bytes;
- последняя revision 50 без Publisher digest; presence check skipped;
- 18 HTTP completed, 6 applied, 12 stale dropped;
- WebPanel JS evaluation 2–3 ms для последней revision;
- album vs My Wave не разделены в этом файле.

Текущая задача — продолжить status identity binding на integration branch и после минимального подтверждённого fix собрать одну новую combined APK. Не создавать новые integration branch, не объединять исходные ветки повторно, не менять Account / Passport fix и не создавать GitHub Release/Draft.

См.:
- A1-405-POST-COMBINED-DIAGNOSTIC-FIRST-MESSAGE-20261214.md;
- A1-405-POST-COMBINED-HONOR50-RETEST-PLAN-RU-20261214.txt;
- A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md, раздел 14.

