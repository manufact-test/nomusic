> **УСТАРЕЛО.** Эта инструкция относится к этапу до объединения веток и первой combined APK. Не использовать её как текущую передачу. Актуальная инструкция: docs/android/A1-405-POST-COMBINED-DIAGNOSTIC-FIRST-MESSAGE-20261214.md. Текущий статус — docs/android/NEXT-CHAT.md.

Продолжаем разработку CELIKOM Android A1-405. Это прямое продолжение текущей работы. Не начинай расследование с нуля: нужно закончить исправление задержки определения статуса текущей песни, затем объединить его с отдельной Android Account / Passport P0-веткой и передать мне одну общую APK для HONOR 50.

**Сначала закончи song-status bug. Только после его исправления и полного тестового PASS переходи к объединению веток. Не выпускай две APK.**

## Репозиторий и контрольные точки

GitHub: https://github.com/manufact-test/nomusic

Current-song/status branch:
experiment/android-a1-metrica-init-state-observer-arm13-20261112

HEAD на момент предыдущего handoff:
21a508f06cde7af9f448c6b39530d7ae18fe217f

Последний runtime code commit:
dc18f1abe78b271b1f92d14fe7b6b73da4435abd

Последний test-only workflow commit:
2f721af663b99f166ca2bcf3672d771d7e1fe106

Отдельная Account / Passport P0 branch:
experiment/android-a1-account-prompt-p0-20261214

Её HEAD:
3b191e646089c6a532b149b1ed30c79b60e8f921

Её runtime fix:
c63ef6c375f4d98fce5b797c96ae11eab860d00f

Её workflow/provenance fix:
3431a19067b25d1a194f9221d2139397252a14eb

Общая база:
7a0c5fb3d7e204a899cc1d09a563fcafc02d7363

Перед любыми изменениями получи live HEAD обеих веток. Не делай force push и не переписывай исходные ветки.

Frozen audio baseline:
3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

Package:
pro.celikom.yandex.nativeclonelab

Owner signer SHA-256:
048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf

Минимальный source versionCode:
24025542

Установка:
только UPDATE_EXISTING поверх существующей CELIKOM. Не удалять приложение, не очищать данные/cache, не выходить из аккаунта и не делать fresh install.

## Сначала прочитай документы

В current-song branch:
1. docs/android/A1-405-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
2. docs/android/A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md
3. docs/android/A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md
4. docs/android/A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt
5. docs/android/A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md
6. docs/android/A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt
7. docs/android/A1-404-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
8. docs/android/A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md
9. docs/android/A1-404-HONOR50-UI-ACCEPTANCE-PLAN-20261214.txt

В account branch:
10. docs/android/A1-405-ANDROID-ACCOUNT-PROMPT-P0-INVESTIGATION-AND-REPAIR-SPEC-20261214.md
11. docs/android/A1-405-ACCOUNT-ACCESS-SYNCMANAGER-ROOT-CAUSE-ADDENDUM-20261214.md
12. docs/android/A1-405-HONOR50-ACCOUNT-PROMPT-ACCEPTANCE-RU-20261214.txt
13. docs/android/A1-405-HONOR50-OWNER-MANUAL-TEST-RU.txt

Account docs нужны для интеграции. Не переделывай Account / Passport с нуля.

## Что уже сделано по song-status

Диагностическая APK A1-405 собрана из commit 1bc3b0a98cda6605593ce429b9496f0970a74243, установлена и проверена владельцем на HONOR 50.

Диагностический TXT:
CELIKOM-A1-Diagnostics-1797248553951.txt

SHA-256:
3a9dd1b1f86f9b58294c6052c7877acb7c634c6ea845251625085aca46528067

Размер 411 288 байт, 2 928 строк. Внутренний буфер потерял 568 692 байта / 2 458 событий. Не проси владельца повторно генерировать этот же файл — разбор уже сохранён в A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md.

Доказано:
- 15 пропусков проверки NO_EXACT_PUBLISHER_TRACK_ID;
- 8 FileInfo captures с PREFETCH_UNPROVEN;
- 6 поздних привязок CLAIM_CURRENT;
- 97 NO_UNIQUE_CANDIDATE;
- задержка до привязки в нескольких ревизиях: 1 552, 371, 440, 5 198, 237 и 3 597 мс;
- после появления ID HTTP выполнялся за 68–114 мс;
- два старых ответа правильно отброшены REQUEST_SEQUENCE_CHANGED.

Основное ожидание находится до запроса к серверу — на этапе получения и привязки точного Publisher Track ID.

### Уже внесённые runtime изменения

Commit dc18f1abe78b271b1f92d14fe7b6b73da4435abd:

1. NativeCurrentSong.State.versionLabel() показывает нейтральное «Определяем песню для проверки версии CELIKOM…», если точного Publisher ID ещё нет. Это устраняет ложное отображение ожидания как API/network failure.
2. canSuggest() и canUpload() не ослаблялись.
3. NativeCurrentSongStatusTrace получил bounded semantic dedup до 256 ключей для повторных MediaSession snapshots, NO_MATCH и NO_EXACT_PUBLISHER_TRACK_ID.
4. DiagnosticSessionBuffer остался с прежним лимитом 256 KiB.
5. Добавлен синтетический тест 12 ревизий с повторными callback storms и проверкой нулевых потерь.

Технические проверки:
- Run #49286728760 — SUCCESS: Java, correlation, privacy, 12-transition trace, embedded WebPanel Node, A1-392/393/396/397, Python trace/artifact/signer contracts.
- Run #49286270328 — SUCCESS: full x64 module compile.
- Run #49286270292 — SUCCESS: clone-alone differential ARM13.

Эти тесты не доказывают, что реальная задержка Publisher ID исправлена на телефоне. Парный ARM13 25/25 и полный набор после новых runtime изменений ещё нужно пройти.

Старая диагностическая APK:
https://github.com/manufact-test/nomusic/releases/download/untagged-61ecdb4a58f3d7e4f91e/CELIKOM-A1-405-STATUS-LATENCY-DIAGNOSTIC-HONOR50-20261214.apk

SHA-256:
624d169ce876856d01075bb505a55b2d73851bc9efb8925272a88c124d77abed

Она собрана до commit dc18f1a и не содержит текущую правку. Не выдавай её за финальную.

## Что осталось исправить сейчас

Основная задержка Publisher Track ID ещё не устранена. Продолжай с существующего кода.

Ключевые места:
- ExitCallsiteWitness.java: обработка known.originalFileInfoApi около строк 4601–4615;
- rememberFileInfoRequestTrackId() около 5164–5223;
- bindPendingFileInfoRequestTrackId() около 5226–5304 и далее;
- NativeCurrentSong.java: claimForCurrentMetadata() и claimForNextMetadata();
- NativeCurrentSong.State: hasPublisherIdentity(), canSuggest(), canUpload(), versionLabel();
- ExitCallsiteWitness.refreshCustomerSongStatus().

Сейчас rememberFileInfoRequestTrackId() записывает prefetchProven=false. claimForNextMetadata() требует положительное доказательство prefetch. claimForCurrentMetadata() требует точное совпадение текущей metadata sequence/revision.

Обработчик originalFileInfoApi вызывает rememberFileInfoRequestTrackId(), а затем warmFileInfoGrantFromPublisherTrackId(). Но само наличие originalFileInfoApi ещё не доказывает, что запрос относится к следующей песне.

Задача:
1. Проследить, где определяется originalFileInfoApi и что именно он означает.
2. Найти фактический callsite и доказательство, что запрос является prefetch следующей песни, если такое доказательство существует.
3. Не включать prefetchProven=true глобально.
4. Не использовать эвристики по времени, порядку callback, разнице ID, названию или исполнителю.
5. Сохранить guards: MediaSession, previous Publisher ID, metadataSequence, callbackSequence, metadataCallbackSequence, revision, ownerEpoch.
6. После точной привязки ID запускать проверку последней текущей ревизии.
7. Старые ответы не должны менять новую песню; новая песня не должна зависать в unknown/checking после stale drop.
8. Проверить быстрые A→B→A, 12+ переходов, My Wave → native, native → My Wave → native, pause → ожидание ≥10 секунд → next.
9. Не открывать CTA без точной identity и допустимого статуса.
10. Сохранить neutral identity pending label и настоящие API error labels.
11. Сохранить privacy-safe trace и dedup; не увеличивать лимит буфера автоматически.
12. Добавить regression tests и прогнать весь набор.

Не добавляй polling, новый observer, второй источник текущей песни, новый endpoint/request или новые permissions. Не меняй MAINLINE-1 и frozen audio.

## Account / Passport P0 — готовая отдельная работа

Не расследуй её с нуля.

Account branch уже содержит:
- clone-owned account type:
  com.yandex.passport.pro.celikom.yandex.nativeclonelab
- clone-owned sync authority:
  com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab
- PackageManager launcher Activity resolution;
- проверку Activity permission;
- фильтрацию чужих пакетов;
- safe error handling;
- provenance parser fix;
- account-specific tests и Redroid install/startup gate.

Runtime commit:
c63ef6c375f4d98fce5b797c96ae11eab860d00f

Workflow/provenance:
3431a19067b25d1a194f9221d2139397252a14eb

На Redroid PackageManager разрешил:
pro.celikom.yandex.nativeclonelab/ru.yandex.music.main.MainScreenActivity

Run #49285578454 attempt 2:
https://github.com/manufact-test/nomusic/actions/runs/49285578454

Gradle, account-specific/static tests, source XAPK verification, owner package/signature, Android 13 Redroid boot, install, resolve, am start -W, process/resumed foreground, no Grant Activity, cleanup, provenance и encrypted artifact upload прошли.

Но workflow в целом завершился FAILURE на финальном шаге создания unpublished Draft Release: GitHub API HTTP 403, у GITHUB_TOKEN не хватило Workflows: write. Encrypted artifact ID 16750793472 не является прямой installable APK. Draft Release не создан, download-back SHA не выполнен. HONOR 50 не тестировали. На чистом Redroid нет owner account, поэтому prompt там NOT_TESTED.

Для release step потребуется GitHub Actions secret CELIKOM_A1_RELEASE_TOKEN с fine-grained token на manufact-test/nomusic, Contents read/write и Workflows read/write. Если secret отсутствует, попроси владельца добавить его в repository Settings → Secrets and variables → Actions. Значение токена не проси в чате и не коммить.

## После song-status fix — объединить ветки

Сначала закончить текущий баг и получить полный PASS. Только потом интегрировать.

На момент handoff:
- current branch: 16 commits ahead of base;
- account branch: 75 commits ahead of base;
- merge-base: 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363;
- branches DIVERGED.

Общие изменённые файлы:
1. android/native-yandex-hooklab/ci/owner_phone_diagnostic_artifact.py
2. android/native-yandex-hooklab/ci/test_owner_build_only_artifact.py

Создай integration branch от актуальной current-song branch:
experiment/android-a1-405-combined-owner-honor50-20261214

Сохрани исходные ветки нетронутыми. Влей account branch с сохранением истории и вручную разреши два конфликтующих файла.

Особенно внимательно:
- exporter current branch использует OUTPUT_NAME_405_DIAGNOSTIC / OUTPUT_NAME_405_FINAL и BUILD_FLAVOR;
- exporter account branch использует OUTPUT_NAME_405 и требует passport_sync_config_trial_only=true и independent_clone_owned_account_type_trial_only=true;
- объединить это в один combined flavor и один combined filename;
- сохранить все account report assertions;
- сохранить текущие Java/Node/Python tests и все account audit/Redroid tests.

Branch guards, которые надо адаптировать под integration branch, не удаляя изоляцию:
- a1_405_account_prompt_audit.py;
- a1_405_redroid_install_existing_apk.py;
- owner_2025_lspatch2_namespaced_clone_arm13.py;
- account owner-build workflow;
- status JVM test workflow и нужные triggers.

В combined workflow выставить:
- CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL=1
- CELIKOM_A1_PASSPORT_SYNC_TRIAL=1
- CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL=1
- CELIKOM_A1_ALLOW_FRESH_INSTALL=0
- CELIKOM_A1_BUILD_OUTPUT_VERSION=405
- CELIKOM_A1_BUILD_FLAVOR=combined
- source version не ниже 24025542.

Не использовать status-only diagnostic workflow, где OWN_ACCOUNT_TYPE_TRIAL=0. A1-404 workflow и Draft не трогать.

Подробный интеграционный план:
docs/android/A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md

## Единые тесты после merge

Song-status:
- NativeCurrentSong Java;
- PublisherFileInfoRevisionCorrelation;
- NativeCurrentSongStatusTrace/privacy/buffer/12-transition;
- actual embedded WebPanel Node;
- A1-392, A1-393, A1-396, A1-397;
- A1-405 trace contract;
- owner artifact/signer contracts.

Account:
- A1-398 auth-token witness;
- passport sync exact;
- A1-405 account prompt audit;
- passport callgraph audit;
- Redroid install-existing APK tests;
- clone-owned account type/sync authority report assertions;
- PackageManager resolution, permission and foreign-package tests.

Build:
- Gradle assembleDebug;
- x64 compile;
- paired ARM13 25/25;
- clone-alone ARM13 25/25;
- Redroid Android 13 boot/install/launch/resume;
- persistent signer, package, version, ABI, provenance, UPDATE_EXISTING;
- один combined APK;
- private unpublished Draft Release;
- download-back SHA-256.

После последнего изменения кода повторить все относящиеся к нему gates. Redroid не заменяет HONOR 50 acceptance.

## Финальная передача владельцу

Передать ровно одну APK, содержащую обе задачи. Не две APK.

Обязательно:
- private unpublished Draft asset link;
- SHA-256;
- package/versionCode/ABI;
- owner signer SHA-256;
- подтверждение UPDATE_EXISTING;
- source commit и provenance;
- результаты тестов;
- единая инструкция и чек-лист HONOR 50.

Owner test checklist:
docs/android/A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt

Не публиковать продуктовую версию. Не объявлять задачи принятыми до реального PASS владельца на HONOR 50.
