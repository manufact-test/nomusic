> **Историческая передача; не использовать как текущее ДЗ (15.12.2026).** Единственный актуальный документ: [A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md). Новая проверочная APK `24025543` уже успешно собрана (Actions #49589453723), но HONOR 50 music/audio пока NOT ACCEPTED; новый TXT придёт в следующий чат. Account/Passport P0 завершён, не повторять.

> **HISTORICAL / SUPERSEDED FOR EXECUTION.** Этот файл сохраняется как архив предыдущих этапов и диагностических checkpoint'ов; в нём встречаются старые инструкции до merge и устаревшие HEAD/APK. Для текущей работы единственный источник истины — `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md`. Новая регрессия описана в `docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md`. Не следовать старым шагам merge и не читать этот файл как стартовое ТЗ.

# CELIKOM Android A1-405 — актуальное состояние и handoff

Дата: 14.12.2026.

**Актуальный статус на 15.12.2026:** ветки уже объединены; combined APK #49520320141 прошла сборку и Redroid startup, но owner runtime diagnostic подтвердила P0-регрессию: все пять FileInfo captures не получили exact MediaItem frame, exact Call → Response association не сработала, а аудиомеханизм наблюдал ORIGINAL_NON_OF6_RETURN / DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING. По report владельца не находится ни одна песня и исчезла подмена в «Наших песнях». A1-405 — **NOT ACCEPTED**. Account / Passport P0 остаётся интегрированным и не переписывается. Исправить producer async identity handoff, FileInfo response join и Stage B audio path до следующей APK.

**Приоритет документа:** раздел 17 ниже — актуальный addendum и имеет преимущество над историческими разделами 1–12, если их старые планы/статусы расходятся с текущим состоянием.

Следующий чат должен закончить song-status bug в уже существующей integration branch и выдать ровно одну обновлённую combined owner APK. Повторный merge не нужен.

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
- На code/documentation checkpoint 21a508f current branch была на 16 коммитов впереди общей базы. После этого в неё добавлены документационные handoff commits; текущий ahead count изменился. Перед кодовыми изменениями и merge обязательно получить live HEAD и заново выполнить compare.

### Account / Passport P0 branch

Ветка: experiment/android-a1-account-prompt-p0-20261214

- HEAD: 3b191e646089c6a532b149b1ed30c79b60e8f921.
- Runtime fix: c63ef6c375f4d98fce5b797c96ae11eab860d00f.
- Workflow / provenance fix: 3431a19067b25d1a194f9221d2139397252a14eb.
- Общая база: 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363.
- На момент сравнения: 75 коммитов поверх общей базы.

Ветки DIVERGED. На контрольном сравнении current branch была на 16 коммитов впереди общей базы, account branch — на 75; после этого current branch получила дополнительные docs-only handoff commits. Merge-base — 7a0c5fb3d7e204a899cc1d09a563fcafc02d7363. Точное текущее соотношение веток получить повторным live compare. Не выполнять слепой merge.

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


## 12. Состояние документации

В current-song branch обновлены:
- A1-405-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md;
- A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md;
- A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md;
- A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md;
- A1-405-COMBINED-HONOR50-OWNER-ACCEPTANCE-RU-20261214.txt;
- docs/android/NEXT-CHAT.md.

Это docs-only handoff updates после code/test checkpoint. Runtime code checkpoint остаётся dc18f1a; последний status test-only workflow checkpoint — 2f721af. Перед любой дальнейшей работой получить live HEAD.


## 13. Последнее расследование Publisher Track ID — 14.12.2026

Проверен существующий `originalFileInfoApi` и `rememberFileInfoRequestTrackId()`, затем запущен расширенный read-only аудит подписанного оригинала Yandex Music 2025.

Отчёт: `A1-405-ORIGINAL-FILEINFO-PREFETCH-PROVENANCE-AUDIT-20261214.md`.

Workflow [#49305133013](https://github.com/manufact-test/nomusic/actions/runs/49305133013) — **SUCCESS**. Подтверждена структура Ynison queue, но не связь её текущего playable с точным Track ID FileInfo. Текущий Timeline Window не содержит доказанного Track/Album/Edition ID. FileInfo API — abstract Retrofit interface; API-аннотация `trackId` не доказывает текущую песню или prefetch следующей. В исходной цепочке `same_formal_track_id_field_path_count=0`; DTO identity annotations отсутствуют.

Поэтому ранняя безопасная привязка Publisher ID пока **не доказана**. Оставить `prefetchProven=false`, не ослаблять `claimForNextMetadata()`, MediaSession, metadata sequence, revision и ownerEpoch guards. Не использовать порядок, время, title/artist, очередь без точного source join или одиночного кандидата как доказательство.

Это не исправляет задержку Publisher ID. Нейтральная подпись ожидания из последнего runtime commit сохраняется; обе кнопки остаются закрыты до точной идентификации и подтверждения статуса.

## 14. Текущий live checkpoint после аудита

- Mainline HEAD: `a3713dc2985540bc8451c22b2e4ba5e5a07b4e81`.
- Последний runtime code commit: `dc18f1abe78b271b1f92d14fe7b6b73da4435abd`.
- Последний test-only workflow checkpoint: `2f721af663b99f166ca2bcf3672d771d7e1fe106`.
- Account / Passport HEAD: `3b191e646089c6a532b149b1ed30c79b60e8f921`.
- Последний новый commit в этом продолжении содержит только read-only audit workflow comment и документацию; runtime-код не менялся.
- Song-status bug остаётся **NOT RESOLVED / NOT ACCEPTED**.
- Combined integration branch не создана; ветки не объединялись; APK и Draft Release не собирались.

Следующий шаг — продолжать только при появлении прямого доказательства связи текущего FileInfo request с выбранным Track в существующем потоке либо после явного изменения владельцем ограничений. До этого сохранять fail-closed реализацию.


---

## 15. Актуальное продолжение после combined APK и новой диагностики — 14.12.2026

### Текущая рабочая ветка

Работа продолжается в уже созданной integration branch:
`experiment/android-a1-405-combined-owner-honor50-20261214`.

На начало этого документационного обновления live HEAD:
`3a3dd4cee9c1d7592e704889010df5c29f12001f`.
Перед кодовыми изменениями получить live HEAD повторно.

Интеграция уже выполнена:
- merge commit: `096c6433c71df5f31451987edc3c1c22cf27457`;
- source commit combined APK: `5fd754dfa1b7d975c51518083176fca16663d122`;
- Actions run #36: `49315346933` SUCCESS;
- artifact: `celikom-a1-405-honor50-apk`, ID `16767271801`;
- APK SHA-256: `003b939b0e9589426b838a32368810b675c9a9d8ee1ca9aa7e62ebc6d6120320`;
- package/versionCode: `pro.celikom.yandex.nativeclonelab` / `24025542`;
- owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- UPDATE_EXISTING only.

**Не выполнять повторный merge current-song и Account / Passport веток.** Account / Passport уже находится в combined branch; не расследовать и не менять эту часть в текущем чате.

### Новая диагностика

Актуальное вложение: CELIKOM-A1-Diagnostics-1797261450254.txt (две копии с одинаковым SHA) и screenshot photo_2026-12-14_18-22-44.jpg.

SHA-256: `7a246d9f3c06a37c166001eef9dcacf6b6ee555f46c3b08a44940619ffa5b306`.
428,692 bytes / 3,314 строк.

Основной результат:
- revision 50 в последнем сохранённом фрагменте не имеет Publisher digest;
- для неё FILEINFO_BIND = NO_MATCH, PRESENCE_DECISION = NO_EXACT_PUBLISHER_TRACK_ID;
- WebPanel/JS render завершился за 2–3 ms;
- всего 18 presence requests, 18 HTTP COMPLETED, 6 APPLIED и 12 STALE_DROP;
- 13 FileInfo captures — все PREFETCH_UNPROVEN;
- 40 NO_UNIQUE_CANDIDATE;
- только 6 итоговых статусов: 5 NONE, 1 APPROVED.

Диагностика неполная: буфер потерял 675,474 bytes / 3,305 events; cap 256 KiB. Полный разбор внесён в A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md, раздел 14.

Скриншот показывает только My Wave и neutral identity-wait label. Два TXT — один и тот же файл; сравнения album vs My Wave в этих данных нет. Сам файл не доказывает exact APK provenance.

### Приоритет следующего чата

1. Разобрать revision-level цепочку для последнего файла, особенно 49 → 50.
2. Проверить повторные presence requests на одной revision и 12 stale drops, не удаляя stale guards.
3. Найти реальный callsite-level proof для next-song FileInfo prefetch. Само имя FileInfoApi не является таким proof.
4. Проверить album reference reuse: в логе UNDER_TWO_SUCCESSFUL_EPOCHS; безопасная привязка не доказана.
5. Если proof отсутствует — не включать prefetchProven=true и не использовать album ID/title/artist/order/timing heuristics.
6. Внести минимальный подтверждённый fix, сохранить fail-closed CTA и нейтральный wait label.
7. Сократить диагностический шум и обеспечить сохранение целевых событий без потерь, не увеличивая буфер автоматически.
8. Пройти Java/Node/Python/static, Gradle, x64, paired ARM13 25/25, clone-alone ARM13 25/25 и combined provenance/signer gates.
9. Собрать одну обновлённую combined owner APK в текущей ветке для проверки на HONOR 50.

Подробная инструкция и первое сообщение: A1-405-POST-COMBINED-DIAGNOSTIC-FIRST-MESSAGE-20261214.md.
План проверки владельцем: A1-405-POST-COMBINED-HONOR50-RETEST-PLAN-RU-20261214.txt.


## 16. Проверяемый runtime fix повторных presence requests — 14.12.2026

- Source audit: `NativeCurrentSong.beginVersionStatus()` сохраняет последний подтверждённый статус `none`, `pending` или `approved`, одновременно устанавливая `versionStatusRefreshing=true`.
- До исправления `ExitCallsiteWitness.refreshCustomerSongStatus()` дедуплицировал совпадающие Publisher ID / MediaSession ID / revision / ownerEpoch только при `"checking".equals(current.versionStatus)`. При сохранённом статусе повторный refresh запускал новый HTTP и увеличивал requestSequence; предыдущий ответ законно становился stale.
- Исправлено: дедупликация теперь проверяет `current.versionStatusRefreshing`. Защита от устаревших callback, привязка identity, signed-grant proof, fail-closed CTA, FileInfo prefetchProven=false, frozen audio и Account / Passport не изменялись.
- Runtime+test commit: `e240dec52d8faa91f814de5f1867c2864708efaa`. Java tests для NONE/PENDING/APPROVED и static Python contract расширены.
- JVM/Node/Python Actions run #49334708633 — **SUCCESS**.
- Combined owner build run #49334940174 — **запущен**, source commit `90477d2f2942eb0aab2238f88ce3eefbc4e86cbc`; проверить final result и artifact. Сборку не объявлять готовой до PASS.
- Нельзя приписывать все 12 прежних stale drops только этому дефекту: в неполном логе есть настоящие revision changes. Нельзя объявлять ранний Publisher ID binding решённым — прямого next-song callsite proof по-прежнему нет. Тест HONOR 50 обязателен.
- x64 / paired ARM13 / clone-alone веточные CI имеют старые strict branch guards и на combined ветке не запускались повторно; текущие Gradle, regression и Redroid steps идут в combined owner workflow. Не менять ветки и guards только ради зелёной метки.

## 17. Итог одной signed combined owner APK, 14.12.2026

- **STATUS: READY FOR OWNER TEST, NOT ACCEPTED.** Owner build GitHub Actions #49334940174 — completed/SUCCESS; all job steps PASS, including Gradle, song-status regression, isolated Account/Passport gates, packaging, native ARM64+ARMv7 Android 13 Redroid install/foreground launch and final artifact verification.
- Artifact: `celikom-a1-405-honor50-apk` (ID `16779348636`, retention 14 days). Содержит ровно один installable APK `CELIKOM-A1-405-HONOR50-20261214.apk`, README, BUILD-PROVENANCE.json, SHA256SUMS.txt. Не путать размер ZIP с APK.
- **APK SHA-256:** `0d5f418dec153f962ea7f9ee7c5920e105d22769026371ec9dad02c1e399d531`. APK size: `71983084` bytes.
- APK source commit: `90477d2f2942eb0aab2238f88ce3eefbc4e86cbc`, включает runtime+test fix `e240dec52d8faa91f814de5f1867c2864708efaa`. Следующие коммиты в этой ветке — docs-only и не являются source commit APK.
- Package: `pro.celikom.yandex.nativeclonelab`; versionCode: `24025542`; verified persistent owner signer: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING` only, fresh install false. Existing Account / Passport fix included unchanged; original audio/frozen baseline unaffected.
- Test-only run #49334708633 — completed/SUCCESS. x64 and paired/clone-alone ARM13 25/25 from earlier isolated source branch checkpoints were **not rerun on this combined source**. Do not mark their new combined source gates as PASS without run links.
- Redroid owner flow confirms install, launch, foreground process, signer/package/version. It **does not** test Account prompt on HONOR 50 because no owner account exists in clean guest; Redroid cannot establish full song-status behavior.
- Proven fix: duplicate HTTP presence refresh for retained NONE/PENDING/APPROVED while versionStatusRefreshing=true. Still open: early Publisher FileInfo Track ID binding and album-vs-My Wave source evidence; last owner trace did not prove next-song prefetch or distinguish modes. Do not enable `prefetchProven=true`, remove stale guards, or add title/album/timing heuristics.
- Next action: install only as update over installed CELIKOM, no uninstall/cache/data clear/logout, test HONOR 50 by `docs/android/A1-405-POST-COMBINED-HONOR50-RETEST-PLAN-RU-20261214.txt`; separately check Account / Passport access prompt; one diagnostics TXT and manual observation notes. Owner explicit PASS required for ACCEPTED.

## 19. Второй owner диагностический заход — итог 14.12.2026

- Owner TXT `CELIKOM-A1-Diagnostics-1797268761784.txt` SHA256 `1b16a25639ae08e44170a6f1570fc0dcd07833d6c762b3a74bc96036ab5e4038`, 413590 bytes, 3314 lines. 412 status-trace events, 10 FileInfo captures, 9 binds, 12 applied presence callbacks, 5 stale drops, 126 dropped diagnostic events. Captures ~4.6s/rev8 and ~5.0s/rev10 after first observed MediaSession snapshot, HTTP median ~128ms. Missing exact FileInfo ID remains issue. Named track `Букер — Новогодний` cannot be mapped to hashed revision; user reports it remains unresolved in My Wave.
- Source-level read-only diagnostic improvements: `acfd52ff05b8600def8164b6d07af8c64f403b56`. Adds `FILEINFO_IDENTITY_WAIT` timing, `OWNER_EXPORT_SNAPSHOT` to existing diagnostic export, deduplicates ordinary CUSTOMER_CURRENT_SONG identity lines on unchanged revision. No ID heuristics, polling, endpoint, new UI, audio or account changes. Test-only Actions [#49347121017](https://github.com/manufact-test/nomusic/actions/runs/49347121017): SUCCESS.
- **New single signed combined APK:** Actions [#49347304331](https://github.com/manufact-test/nomusic/actions/runs/49347304331), attempt #2 SUCCESS, source commit `4886bafff7df748e8fa6ba4f37fb25f84ba01c72`, artifact `celikom-a1-405-honor50-apk` ID `16786169726`. APK `CELIKOM-A1-405-HONOR50-20261214.apk`, size 71,987,180 bytes, SHA-256 `6205e15090a4989ea06c5697e840496db24bb17672b9bc294589f3dd80320298`, package `pro.celikom.yandex.nativeclonelab`, versionCode `24025542`, owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING only. First attempt failed boot of clean Redroid guest (APEX_FAILURE before app installed), not a CELIKOM APK failure; second job restarted from clean runner and all Android13 Redroid, signer, Gradle, account/passport and artifact tests PASS. No release.
- **Owner instruction:** run My Wave until `Букер — Новогодний` plays and the CELIKOM lower status is still stuck, then **without switching songs immediately export diagnostics** using the already existing button. The new `OWNER_EXPORT_SNAPSHOT` event makes it possible to distinguish missing exact Publisher ID (WAITING) from exact ID already bound but backend status wrong (BOUND), associated with the exact current revision. Do not approve any Android Account/Passport prompt. No uninstall/cache clear/logout. Owner acceptance remains NOT ACCEPTED.

## ТРЕТИЙ HONOR50 owner TXT — P0, 14.12.2026 (приоритет перед старым выводом)

Owner TXT `CELIKOM-A1-Diagnostics-1797270527092.txt` SHA256 `59a4262aa79b96a4280280b8a15d0f018b62d39885ea273e0d6a884cf4fe3e47`, 304972 bytes, 2464 lines. 16 MediaSession revisions; four original FileInfo captures and four successful binds (rev2/4/8/10); last six rev11–16 have **zero** FileInfo capture, bind or presence HTTP. On rev16 `OWNER_EXPORT_SNAPSHOT=WAITING`, publisher ID absent after 11569 ms. Rev4 bound only after 9003 ms. Seven HTTP calls completed; three callbacks APPLIED, four correctly STALE_DROP. Repeated MediaSession digest with different Publisher IDs (rev2/8): do not alias these namespaces. Owner reports 4–5 own songs in My Wave stuck successively, while other songs found their status. No owner acceptance; exact per-song name not in TXT. No runtime patch in this documentation handoff. **Full primary evidence:** `docs/android/A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md`; **implementation spec** `docs/android/A1-405-NEXT-PASS-EXACT-PUBLISHER-ID-IMPLEMENTATION-SPEC-20261214.md`; **ready first message** `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md`. Work same already combined branch, new source proof first; no re-merge, no early status without certified exact Publisher Track ID; frozen audio and account P0 untouched.


## 22. Read-only signed source / MediaSession proof-gap continuation — 14.12.2026

On combined HEAD `a00b3018dd3dc29ca5d866a62453426058b00b18` the existing signed-native creator/source/MediaItem paths were inspected directly in Java, beyond the old FileInfo prefetch audit. The original source candidate exists and may be current to the selected Exo SLOT_B/PeriodID, but no direct causal proof associates it with the Android `MediaSession.setMetadata()` revision chosen for `NativeCurrentSong`. In addition, general non-allowlisted `tCa(String)` keys are not accepted as exact original FileInfo Publisher IDs without issuer semantics. These are separate missing links, not a latency or backend problem; rev2/rev8 media digest reuse rules out MediaSession ID as the issuer namespace. Complete rationale and precise next signed-original producer/field path investigation: `docs/android/A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md`.

**Changes in this pass: docs only.** No Java/Node/Python product logic, CI, audio, account, APK, signing, release or source identity altered. NOT ACCEPTED; latest owner APK remains #49347304331, attempt 2. No new technical PASS or owner PASS claimed.


## 23. Signed-original MediaSession metadata producer CI results — 14.12.2026


## Signed-original MediaSession producer audit completed — 14.12.2026

- **CI:** [Actions #49358465287](https://github.com/manufact-test/nomusic/actions/runs/49358465287), attempt #1 SUCCESS; source `9bb7b654b0d495afc417c1dfd3c95950ea9e7d9d`.
- Private read-only audit file: `android/native-yandex-hooklab/ci/a1_405_signed_mediasession_source_producer_audit.py`; workflow `.github/workflows/android-a1-405-signed-mediasession-producer-audit.yml`.
- Signed original XAPK checked against pinned size/hash and 16 original signed splits; ephemeral input erased; no raw identity/binary exported. 254,355 signed DEX methods examined.
- **Direct signed `MediaSession.setMetadata()` calls:** six calls across five concrete producer methods. No producer had a formal signed Track or MediaItem reference, a Track field read, a Track or MediaItem method call, a recognized source-role call, or a `MediaMetadata.Builder.putString()` call in that SAME direct producer method.
- **One-hop callers:** 12 original callsites; zero Track formals, zero MediaItem formals and zero known native source-role owners. This is negative evidence ONLY at depth 0–1, not proof that the producer has no Track ancestor through more hops.
- **Conclusion:** no signed-original identity-preserving `current Source/Track/generation/PeriodID → selected MediaSession.setMetadata → revision` link found. Exact per-song Publisher identity is NOT PROVEN. The separate arbitrary `tCa(String)` vs annotated FileInfo trackId semantic proof is also still absent for non-allowlisted songs. `currentPublisherTrackIdForUi()` may not be used for `setPublisherTrackId()` without both proofs.
- First run [#49358243330](https://github.com/manufact-test/nomusic/actions/runs/49358243330) failed due too-small static parser method guard (200,000); guard raised to 800,000 (actual 254,355). Successful run proves **audit executed**, not an Android fix. No Java/Node/Python product logic, runtime, audio, account/passport, package/signing, owner APK, releases or branch merges changed.
- **Next narrow source question:** inspect only original concrete producers and their first **two or more** upstream hops, maintaining exact receiver/argument/field aliasing across branches to the specific original Track/MediaItem and actual selected source; then separately validate the general original trackId creator-key semantic relation with FileInfo positive references. Typed proximity/call graph alone is insufficient and cannot authorize binding. A1-405 remains **NOT ACCEPTED**.



---

## 17. Новая combined APK runtime-регрессия — 15.12.2026

**Current status: P0 REGRESSION CONFIRMED / NOT ACCEPTED.** Этот раздел supersedes старые статусы о том, что owner runtime verification ещё только ожидается.

### Владелец сообщил
- ни одна песня не находится;
- My Wave не работает;
- в «Наших песнях» пропала подмена оригинального аудио.

### Свежий owner TXT
Источник: «Вставленный текст(20261215-074234).txt», bounded prefix/tail. Raw TXT не добавлять в GitHub; сам TXT не содержит проверяемых A1-405 commit/versionCode/APK SHA.

- 5 FileInfo captures и 5 TRACK_ID_CAPTURED.
- 5/5 FILEINFO_MEDIAITEM_FRAME = NO_EXACT_CALL_FRAME.
- 38 FILEINFO_BIND NO_MATCH / NO_UNIQUE_CURRENT_REVISION_CANDIDATE.
- 4 STRICT_JOIN_UNAVAILABLE; 36 STRICT_JOIN_STALE.
- 7 presence checks skipped NO_EXACT_PUBLISHER_TRACK_ID.
- Последний OWNER_EXPORT_SNAPSHOT — WAITING / NO_EXACT_PUBLISHER_TRACK_ID после 18.459 сек.
- 5 parseResponse hook attempts — NO_MATCHING_METHOD; export summary NOT_REGISTERED.
- 10 response observations — REQUEST_TRACKID_UNSEEN и RESPONSE_NOT_ELIGIBLE.
- 8 Mode1 original-route observations — ORIGINAL_NON_OF6_RETURN.
- Есть DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING.

### Подтверждённые source blockers
1. Producer MediaItem witness хранится только в ThreadLocal на время chain.proceed() и удаляется в finally. FileInfo request приходит позже/асинхронно, поэтому все пять захватов не получили exact call frame. Это не повод ослабить join; нужен explicit exact identity handoff через реальный async source path.
2. Runtime parseResponse target discovery не находит matching method. Поэтому exact Request не связывается с Response; нужен проверенный exact Call → Response boundary.
3. Stage B откладывает current setter/source proof, а Mode1 возвращает ORIGINAL_NON_OF6_RETURN. Нужен отдельный анализ аудиоподмены; нельзя считать, что один лишь grant или HTTP 2xx доказывает replacement.

### Тестовый gap
Текущий positive JVM test вручную прикрепляет MediaItem к synthetic Request. Он не проверяет реальный producer-return → delayed FileInfo invocation. Добавить async integration test и отдельный Call/Response identity test.

### Дальнейшие действия
- Исправить producer → FileInfo/MediaSession async witness.
- Исправить exact FileInfo Request → Call → Response correlation.
- Восстановить и реально проверить Stage B audio replacement.
- Прогнать полный Java/Node/Python/Gradle/Android13/retained regression suite.
- Не менять frozen audio baseline, MAINLINE-1, Account / Passport P0, package или signer.
- Следующую одну combined APK строить только после всех gates и нового явного owner approval; UPDATE_EXISTING only.
- Owner retest — только на HONOR 50, не просить второй телефон и не очищать данные.

**Текущая APK #49520320141 не принята.** Build/Redroid startup PASS не означает функциональный PASS.