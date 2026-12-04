# CELIKOM A1 — #206: реальный изолированный #120 source-first код, HOST-0 не закрыт

**Дата:** 2026-12-04. **Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. **Точка входа:** [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md), [№205](A1-205-NEXT-CHAT-START-120-20261204.md). Статус: **код и JVM-ABI готовы к дальнейшей интеграции, native audio/APK NO-GO**. Не путать с работающей CELIKOM APK.

## Исходники и сохранённая история

- Исходный BETA75 #120: `2317ddbe90917c05e18697d36817a758f55a6fd6`, **исторический** reference, ветку на него не откатывали.
- BETA75 `pro.celikom.yandex.nativeclonelab`, своим owner signer: launcher/UI работал, **alternate не был подключён** (`SOURCE_FIRST=NOT_CONNECTED`). LSPatch `sigBypassLevel=2` — исторический, **не разрешённый production путь**.
- Publisher-signed Yandex `2025.10.4 #120.1gpr`: отдельный 16-split issuer-verified reference, XAPK SHA256 `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`, issuer cert SHA256 `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`. Не тот же APK, что третьесторонний переподписанный embedded ChromaSync `#120.1rur`; last cross-version audit: 35/35 candidate classes and matching semantic role contracts, not actual playback proof.
- #170 не удалён, `NativeProxyDataSourceFactory` и `NativeDeferredDataSourceFactory` сохранены. Два общих dormant source methods допускают `new()` для #120 URI, а также `getUri()` для #170; прежние #170 synthetic regressions продолжили проходить.

## Что реально реализовано в ветке

1. **Новый изолированный Java** `android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/Native120SourceFirstAdapter.java`. Без подключения к `NativeHookEntry`, без смены `ALLOW_SOURCE_MUTATION`, без клонирования/патча publisher APK.
2. Проверяет через конкретный ClassLoader **exact #120 ABI**: `CC2$a.for() → CC2`, `CC2.if(UC2) → long`, `vC2.read(byte[],int,int) → int`, `CC2.close()`, `CC2.new() → android.net.Uri` (строгий return type), `CC2.else(VJa)`, `CC2.for() → Map`. Java reserved names в синтетических tests fixtures переименованы ТОЛЬКО в создаваемом после компиляции тестовом classfile.
3. `Selected` требует тождество оригинальных **Track, Album, edition, queue item, child и Factory** и одинаковые поколение/семантические IDs. Проверяет `SignedAsset`: exact Track/Album/edition+generation binding, expiry, доступный файл, размер, SHA256, допустимый MIME. Без доказанного owner grant/Album — **исходная песня целиком**.
4. Имеющийся `NativeDeferredDataSourceFactory` отложенно выбирает источник при первом `open(UC2)`, а не в момент создания Factory. Только один source на этот DataSource. `LocalRangeMap` обязан доказать перевод publisher DataSpec в локальные байты, нельзя слепо переносить publisher offsets.
5. Переиспользован `NativeProxyDataSourceFactory.createWithOriginalFallback`: если файл/безопасный диапазон устарели **до первого успешного alternate open**, открывается **оригинальный** DataSource ровно один раз; после локального commit переключение на publisher bytes запрещено, Next/Stop/seek отрабатывают существующими guards.
6. JVM tests: `android/native-yandex-hooklab/tests/native120/*`; workflow `.github/workflows/android-a1-native120-source-first-jvm.yml`. Проверки exact ABI включая два метода `for` в разных интерфейсах, реальных (тестовых) file open/read bytes, delayed grant, отсутствующего/просроченного/неверного SHA grant, wrong Track/Album/edition/queue/prefetch/generation, control-character IDs, запрещённый dummy transfer bridge, unsuitable DataSpec, selected original, precommit race, изменившегося current после Next, pause/resume и no-mixing.
7. Подтверждён **JVM CI [#47350473743](https://github.com/manufact-test/nomusic/actions/runs/47350473743) SUCCESS, **40 checks** с exact Android Uri ABI**; предыдущие synthetic #170 [#47348814034](https://github.com/manufact-test/nomusic/actions/runs/47348814034) и [#47348813969](https://github.com/manufact-test/nomusic/actions/runs/47348813969) SUCCESS. Дополнительный CI [#47349715763](https://github.com/manufact-test/nomusic/actions/runs/47349715763) **SUCCESS в двух jobs**: изолированный source-first JVM и Android Gradle `:app:compileDebugJavaWithJavac` (BUILD SUCCESSFUL) — **без APK или native host**.

## Непройденное — не делать вид, что всё работает

- **HOST-0 BLOCKED**: разрешённого independently signed host с native Yandex UI и source injection нет. Издательский #120 оригинал запускался, независимая same-name signed копия прежних A/B — `JAVA_CRASH/ILLEGAL_STATE`; BETA75 использовала недопустимый обход level 2. Не включать этот bypass и не заявлять новую APK готовой.
- **Selected identity / реальная очередь**: caller из native #120, гарантирующий `Selected` по реальному активному Track/Album/edition (вместо wrapper token), пока не подключён и не удостоверен.
- **Grant/file**: `LiveSelection.verifiedSignedAsset` — граница для существующего проверенного issuer/backend сервиса, но этот callback не подключён к реальной воспроизводимой песне; SHA локального файла в JVM fixture не доказывает «Как в 2010-м».
- **SampleStream/decoder/PCM**: нет реального замкнутого `selected Track → child → Factory → DataSource open/read>0 → штатный decoder`; все 19 gates требуют live #120 evidence. Пока это dormant test-scope, никакого APK релиза.

## Следующая работа

На том же HEAD и в той же ветке: (а) проверить Android CI; (б) не ломая running #120, реализовать native exact selection observation, устраняющий прежние `S02/S08=MISSING` и `ALBUM=WRAPPER_TOKEN_ONLY`, с fail-closed; (в) подключать Factory только внутри **разрешённого** работающего host; (г) доказать real decoder/owner song и затем все 19 gates. При отсутствии разрешённого host считать APK выпуск **NO-GO**. `main`, backend, Windows/OTA/stable, BETA48/NAV68/BETA74/BETA75, оригинальные APK, Honor 50 и private releases не трогали.
