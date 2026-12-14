# CELIKOM Android A1-405 — актуальное состояние и handoff

Дата: 14.12.2026.

**Статус:** song-status bug частично исправлен на уровне отображения и диагностики, но основная задержка получения/привязки Publisher Track ID ещё не устранена. Отдельная P0 Account / Passport реализована в другой ветке и прошла Redroid install/startup, но не проверена владельцем на HONOR 50; создание её private Draft Release заблокировалось правами GitHub Actions. Финальной общей APK нет.

Следующий чат должен закончить song-status bug, затем интегрировать Account / Passport branch и выдать ровно одну общую owner APK.

## 1. Репозиторий и контрольные точки

Репозиторий: manufact-test/nomusic  
GitHub: https://github.com/manufact-test/nomusic

### Current-song / status latency branch

Ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112

- HEAD на момент handoff: 21a508f06cde7af9f448c6b39530d7ae18fe217f.
- Последний runtime code commit: dc18f1abe78b271b1f92d14fe7b6b73da4435abd.
- Последний test-only workflow commit: 2f721af663b99f166ca2bcf3672d771d7e1fe106.
- Код диагностической APK: 1bc3b0a98cda6605593ce429b9496f0970a74243.
- Диагностическая трассировка: ddc35febdd2ec9c767dca37304200efa3f4c54b6.
- Общая база A1-405: 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363.
- На code checkpoint 21a508f: 16 коммитов поверх общей базы. После него добавлено шесть docs-only handoff commits; live documentation HEAD на момент последней проверки — 9165ae8ff44e0b6857915a6093e8bf64e4b315e4. Текущий compare от общей базы: 22 commits ahead, 0 behind. Перед кодовыми изменениями обязательно получить live HEAD.

### Account / Passport P0 branch

Ветка: experiment/android-a1-account-prompt-p0-20261214

- HEAD: 3b191e646089c6a532b149b1ed30c79b60e8f921.
- Runtime fix: c63ef6c375f4d98fce5b797c96ae11eab860d00f.
- Workflow / provenance fix: 3431a19067b25d1a194f9221d2139397252a14eb.
- Общая база: 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363.
- На момент сравнения: 75 коммитов поверх общей базы.

Ветки DIVERGED: current branch 22 commits ahead, account branch 75 commits ahead от общей базы; merge-base — 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363. В 22 коммита current branch входят шесть docs-only handoff commits после code checkpoint 21a508f. Не выполнять слепой merge. Перед изменениями получить live HEAD обеих веток.

### Неизменяемые ограничения

- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- Не менять MAINLINE-1, Cipher, декодер, AudioTrack, аудиоисточники, renderer и creator joins.
- Не менять Start / Stop / Restore, Firebase / NAV17, сервер, оплату, системные permissions.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Минимальный source versionCode: 24025542. Сохранить монотонную проверку версии.
- Только UPDATE_EXISTING. Никакого uninstall, clear data/cache, logout или fresh install.

## 2. A1-404 — сохранить

Runtime fix: 3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be.  
APK source: 18b398f991f1c45063c3a344f60556b51e70ed81.

APK:
https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk

SHA-256: b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11  
Private unpublished Draft:
https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92

Не удалять и не заменять A1-404 APK или Draft. Owner acceptance A1-404 осталась PARTIAL / NOT ACCEPTED.

## 3. Song-status bug — диагностика уже завершена

Диагностическая APK A1-405 была собрана из кода 1bc3b0a, установлена и проверена владельцем.

APK:
https://github.com/manufact-test/nomusic/releases/download/untagged-61ecdb4a58f3d7e4f91e/CELIKOM-A1-405-STATUS-LATENCY-DIAGNOSTIC-HONOR50-20261214.apk

SHA-256: 624d169ce876856d01075bb505a55b2d73851bc9efb8925272a88c124d77abed  
Размер: 71 983 084 байта.  
Package: pro.celikom.yandex.nativeclonelab.  
VersionCode: 24025542.  
Signer: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.  
CI build: https://github.com/manufact-test/nomusic/actions/runs/49273374111  
Private Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-61ecdb4a58f3d7e4f91e

**Это диагностическая APK до commit dc18f1a. Она не содержит последующие runtime changes и не является финальной.**

Диагностический TXT:
CELIKOM-A1-Diagnostics-1797248553951.txt  
SHA-256: 3a9dd1b1f86f9b58294c6052c7877acb7c634c6ea845251625085aca46528067  
Размер 411 288 байт, 2 928 строк. Буфер потерял 568 692 байта и 2 458 событий. Полный разбор сохранён в A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md. Не просить владельца генерировать этот же файл повторно.

Основные факты:
- 15 пропусков проверки NO_EXACT_PUBLISHER_TRACK_ID.
- 8 FileInfo captures имели PREFETCH_UNPROVEN.
- 6 запросов позже привязались через CLAIM_CURRENT.
- 97 попыток привязки завершились NO_UNIQUE_CANDIDATE.
- Задержка до привязки для нескольких ревизий: 1 552, 371, 440, 5 198, 237 и 3 597 мс; для одной ревизии привязка в сохранённом фрагменте не появилась.
- После появления ID HTTP выполнялся за 68–114 мс.
- Два старых ответа правильно отброшены с REQUEST_SEQUENCE_CHANGED.
- В сохранённой трассе нет HTTP FAILED, PRESENCE_CALLBACK FAILED или PRESENCE_FAILURE.

**Вывод:** основное измеренное ожидание происходит до сетевого запроса — при получении и привязке точного Publisher Track ID к текущей ревизии.

## 4. Что уже исправлено в song-status ветке

Runtime commit dc18f1abe78b271b1f92d14fe7b6b73da4435abd содержит две ограниченные правки.

### 4.1. Ложная ошибка заменена нейтральным ожиданием

NativeCurrentSong.State.versionLabel():
- при отсутствии точной Publisher identity показывает «Определяем песню для проверки версии CELIKOM…»;
- отсутствие ID больше не отображается как API/network failure «Повторите проверку»;
- настоящие ошибки API сохраняют собственные сообщения;
- NONE / PENDING / APPROVED labels сохранены.

canSuggest() и canUpload() не ослаблялись. Обе кнопки остаются fail-closed без точной Publisher identity и допустимого статуса.

### 4.2. Уменьшен диагностический шум

NativeCurrentSongStatusTrace получил bounded process-local semantic dedup:
- максимум 256 ключей;
- дедуплицируются повторные MEDIASESSION_SNAPSHOT, FILEINFO_BIND / NO_MATCH и PRESENCE_DECISION / NO_EXACT_PUBLISHER_TRACK_ID;
- ключи привязаны к revision, ownerEpoch, metadata sequence и salted digests;
- raw IDs, title, artist и аккаунтные данные не записываются;
- DiagnosticSessionBuffer остался 256 KiB, лимит не увеличен.

Java test содержит синтетический прогон 12 ревизий с повторяющимися callback storms и проверяет нулевые потери/обрезку в пределах прежнего лимита. Это unit/regression test, не реальный 12-переходный тест на HONOR 50.

### 4.3. Уже пройденные технические проверки

- Run #49286728760 — SUCCESS, test-only:
  https://github.com/manufact-test/nomusic/actions/runs/49286728760
  Java state/correlation/privacy/12-transition tests; actual embedded WebPanel Node tests; A1-392, A1-393, A1-396, A1-397; A1-405 status/trace/privacy/owner-artifact contracts.
- Run #49286270328 — SUCCESS, full x64 module compile:
  https://github.com/manufact-test/nomusic/actions/runs/49286270328
- Run #49286270292 — SUCCESS, clone-alone differential ARM13:
  https://github.com/manufact-test/nomusic/actions/runs/49286270292

Это не полный финальный ARM13 acceptance. Парный ARM13 25/25 и полный набор после последнего runtime изменения должны быть повторены на интегрированной ветке. Эти CI результаты не доказывают исправление реального HONOR 50 latency.

## 5. Где остановилась song-status работа

Основная проблема — задержка точной Publisher identity. Она пока не устранена.

Ключевые места:
- ExitCallsiteWitness.java: обработка known.originalFileInfoApi около строк 4601–4615.
- ExitCallsiteWitness.java: rememberFileInfoRequestTrackId() около 5164–5223.
- ExitCallsiteWitness.java: bindPendingFileInfoRequestTrackId() около 5226–5304 и далее.
- NativeCurrentSong.java: claimForCurrentMetadata() и claimForNextMetadata().
- NativeCurrentSong.State: hasPublisherIdentity(), canSuggest(), canUpload(), versionLabel().
- ExitCallsiteWitness.refreshCustomerSongStatus().

Текущая защита:
- rememberFileInfoRequestTrackId() сохраняет prefetchProven=false.
- claimForNextMetadata() требует явное prefetchProven=true.
- claimForCurrentMetadata() требует точное совпадение текущей metadata sequence/revision.
- Callback старой песни должен отбрасываться по request sequence / revision / ownerEpoch.

В обработке originalFileInfoApi найден существующий вызов rememberFileInfoRequestTrackId(), после чего запускается warmFileInfoGrantFromPublisherTrackId(). Но сам факт, что hook распознал originalFileInfoApi, ещё не доказывает, что запрос относится к следующей песне.

## 6. Что нужно сделать по song-status bug

1. Проверить live HEAD текущей ветки. Не начинать расследование с нуля.
2. Прочитать A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md, A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md и этот handoff.
3. Разобрать точную семантику originalFileInfoApi: где определяется этот признак, какой метод вызывается и в каком lifecycle контексте.
4. Найти прямое доказательство, что запрос является prefetch следующей песни, если такое доказательство существует.
5. Если доказательство найдено, передавать его только из конкретного callsite. Сохранить проверки предыдущего ID, MediaSession, metadataSequence, callbackSequence, metadataCallbackSequence, revision и ownerEpoch.
6. Если доказательства нет — оставить prefetchProven=false. Не использовать эвристики по времени, порядку callback, разнице ID, title или artist.
7. После точной привязки ID запускать проверку самой последней текущей ревизии.
8. Проверить, что stale callback не может изменить состояние новой песни и что новая песня не остаётся навсегда в unknown/checking после stale drop.
9. Проверить A→B→A, быстрые серии переключений, My Wave ↔ native songs, pause → ожидание ≥10 секунд → next.
10. Сохранить fail-closed canSuggest()/canUpload().
11. Сохранить neutral identity-wait label, настоящие API failure labels, trace dedup, privacy и прежний лимит буфера.
12. Добавить regression tests на найденный механизм и повторить Java/Node/Python/static/x64/ARM13 gates.

Запрещено: polling, новый observer, второй источник текущей песни, новый endpoint/request, новые permissions или ослабление correlation guards.

## 7. Account / Passport P0 — готовая отдельная реализация

Подробные документы находятся в account branch:
- docs/android/A1-405-ANDROID-ACCOUNT-PROMPT-P0-INVESTIGATION-AND-REPAIR-SPEC-20261214.md
- docs/android/A1-405-ACCOUNT-ACCESS-SYNCMANAGER-ROOT-CAUSE-ADDENDUM-20261214.md
- docs/android/A1-405-HONOR50-ACCOUNT-PROMPT-ACCEPTANCE-RU-20261214.txt
- docs/android/A1-405-HONOR50-OWNER-MANUAL-TEST-RU.txt

Android 13 SyncManager может вызывать account-access consent при SYNCABLE_NO_ACCOUNT_ACCESS. RegisteredServicesCache регистрирует Authenticator service по account type; конкурирующая регистрация с другим UID может оставить publisher account type за оригинальным приложением.

Candidate разделяет account type и sync authority под clone-owned namespace:
- com.yandex.passport.pro.celikom.yandex.nativeclonelab
- com.yandex.passport.sync.pro.celikom.yandex.nativeclonelab

В отдельной ветке реализованы:
- clone-owned account type и sync authority;
- PackageManager resolution для MAIN / LAUNCHER вместо ненадёжного aapt dump badging;
- package-prefix validation разрешённой Activity;
- Activity permission checks и foreign-package filtering;
- safe error handling;
- provenance parser fix.

Фактический launcher component на Redroid:
pro.celikom.yandex.nativeclonelab/ru.yandex.music.main.MainScreenActivity

### Точный статус CI Account / Passport

Run #49285578454, attempt 2:
https://github.com/manufact-test/nomusic/actions/runs/49285578454

Core gates прошли: Gradle, account-specific/static tests, source XAPK verification, owner package/signature, Android 13 ARM64+ARMv7 Redroid boot, install, PackageManager resolution, am start -W / Status: ok, process present, resumed foreground, отсутствие Grant Activity, cleanup, provenance generation и encrypted artifact upload.

**Весь workflow завершился FAILURE:** финальный шаг создания unpublished Draft Release получил HTTP 403 Resource not accessible by integration. Account branch documentation указывает на отсутствие Workflows: write у GITHUB_TOKEN.

- Encrypted Actions artifact: celikom-a1-405-owner-test-encrypted, ID 16750793472.
- Это зашифрованный bundle, не прямая installable APK.
- Private Draft Release не создан.
- Download-back APK и финальная SHA-256 проверка не выполнены.
- HONOR 50 не трогали.
- На чистом Redroid нет owner Yandex account, поэтому account prompt там NOT_TESTED.
- Account / Passport P0 остаётся OPEN / NOT ACCEPTED до проверки на HONOR 50.

Для release step требуется repository secret CELIKOM_A1_RELEASE_TOKEN с fine-grained token, ограниченным manufact-test/nomusic и правами Contents read/write, Workflows read/write, Metadata read. Значение токена не присылать в чат и не коммитить. Если secret отсутствует, попросить владельца добавить его в GitHub Settings → Secrets and variables → Actions. Использовать токен только в release step.

## 8. Обязательное объединение двух веток после исправления song-status bug

Сравнение на момент handoff:
- current-song branch: 16 commits ahead of common base;
- account branch: 75 commits ahead of common base;
- common merge-base: 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363;
- состояние: DIVERGED.

Подтверждённые общие изменённые файлы — ровно два:
1. android/native-yandex-hooklab/ci/owner_phone_diagnostic_artifact.py
2. android/native-yandex-hooklab/ci/test_owner_build_only_artifact.py

Порядок:
1. Ещё раз проверить live HEAD обеих веток и compare.
2. Создать отдельную integration branch от актуальной current-song branch. Предлагаемое имя: experiment/android-a1-405-combined-owner-honor50-20261214.
3. Оставить обе исходные ветки нетронутыми.
4. Влить account branch с сохранением истории, разрешить два конфликтующих файла вручную.
5. Сохранить все song-status Java/Node/Python изменения и account/authenticator/SyncAdapter/resource rewrite изменения.
6. Обновить branch guards в owner builder, account audit, Redroid install helper и workflows. Не удалять branch isolation, а разрешить ровно integration branch.
7. Объединить exporter и tests: ровно один combined owner-test APK.
8. Сохранить account report gates passport_sync_config_trial_only=true и independent_clone_owned_account_type_trial_only=true.
9. Combined build flags:
   - CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL=1
   - CELIKOM_A1_PASSPORT_SYNC_TRIAL=1
   - CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL=1
   - CELIKOM_A1_ALLOW_FRESH_INSTALL=0
   - CELIKOM_A1_BUILD_OUTPUT_VERSION=405
   - CELIKOM_A1_BUILD_FLAVOR=combined
   - source version не ниже 24025542.
10. Не использовать status-only diagnostic workflow с OWN_ACCOUNT_TYPE_TRIAL=0 для финальной APK.
11. Сохранить source version monotonic guard, persistent owner signer, package identity и UPDATE_EXISTING.
12. Выполнить единый полный CI gate и только после PASS собирать одну APK.

Подробности: A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md.

## 9. Требуемые gates общей ветки

Song-status:
- NativeCurrentSong Java tests;
- PublisherFileInfoRevisionCorrelation / exact ID binding tests;
- NativeCurrentSongStatusTrace / privacy / buffer tests;
- actual embedded WebPanel Node tests;
- A1-392 / A1-393 / A1-396 / A1-397;
- A1-405 status trace contract;
- owner artifact and persistent signer contracts.

Account / Passport:
- A1-398 auth-token witness tests;
- a1_passport_sync_exact tests;
- A1-405 account prompt audit tests;
- A1-405 passport callgraph audit tests/workflow;
- A1-405 Redroid install-existing-APK helper tests;
- account report assertions for clone-owned account type and sync authority;
- package/activity permission and foreign package checks.

Build / runtime / delivery:
- Gradle assembleDebug;
- x64 compile;
- paired ARM13 25/25 and clone-alone ARM13 25/25 where supported;
- Android 13 Redroid boot/install/PackageManager resolution/launch/resume;
- exact package, source version, ABI, persistent signer, UPDATE_EXISTING;
- no fresh install, no data reset, no logout;
- one combined APK, one private unpublished Draft Release;
- download asset back and verify APK SHA-256, package, signer and provenance;
- no public product release.

## 10. Финальная проверка владельцем на HONOR 50

После получения проверенной combined APK:
- установить только как UPDATE_EXISTING поверх CELIKOM;
- не удалять оригинальную Яндекс Музыку;
- не очищать data/cache и не выходить из аккаунта;
- проверить song-status scenarios из A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt;
- проверить Account / Passport prompt bounded sequence из account acceptance plan;
- не нажимать «Разрешить» в неожиданном системном запросе;
- при появлении prompt выбрать только «Отклонить», затем Force stop CELIKOM и экспортировать diagnostics;
- подтвердить работу оригинальной Яндекс Музыки и сохранность CELIKOM session;
- вернуть один diagnostic TXT и краткий итог.

A1-405 и обе составляющие остаются NOT ACCEPTED до реального owner PASS на HONOR 50.

## 11. Финальная передача

Ровно одна combined owner-test APK, а не две:
- ссылка на asset private unpublished Draft;
- SHA-256 и размер;
- package и versionCode;
- owner signer SHA-256;
- подтверждение ABI и UPDATE_EXISTING;
- source commit / Android code HEAD / provenance;
- перечень реально пройденных CI gates;
- инструкция и единый HONOR 50 acceptance checklist.

Не называть APK product release и не публиковать её.


## 12. Следы обновления handoff-документации

После code/test checkpoint 21a508f в current-song branch добавлены только документационные коммиты:
- 30fac30e88a3bdd6a9f6850e6eef732b220d1c86 — актуальный handoff;
- 4d2cfdfcbaaa9282dbd2e9aa360941127d437468 — combined integration plan;
- fe39adcc50b3c7c6d02451dc565bc94f09d64c76 — combined HONOR 50 acceptance plan;
- 82b90d792e362e70c0fddb62a154b6f6d86ae9d0 — first message for next chat;
- cef91727f450cc9f87d6fe5fec27f387095e8ac7 — status latency spec checkpoint;
- 9165ae8ff44e0b6857915a6093e8bf64e4b315e4 — NEXT-CHAT index.

Эти коммиты не меняли Android runtime code. Последний runtime code checkpoint остаётся dc18f1a; последний status test-only workflow checkpoint — 2f721af.
