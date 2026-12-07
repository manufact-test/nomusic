> **Актуальный порядок:** в CELIKOM Android A1 отдельное разрешение на каждую приватную диагностическую APK больше не запрашивать. Самостоятельно пройти CI, сохранить owner-подпись и сделать неопубликованный DRAFT. Правило A1-285 имеет приоритет над прежними условиями согласования. Публичный релиз не разрешён.

# CELIKOM Android A1 — №212: ПЕРЕДАЧА СЛЕДУЮЩЕМУ ЧАТУ ПО ИСХОДНОМУ ПЛАНУ №204

**Дата:** 2026-12-04. **Репозиторий:** `manufact-test/nomusic`.
**Единственная рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
**HEAD при подготовке передачи:** `910ab9f84495e658cb8726c2d63f627defa6df73` (до записи №212; после commit HEAD сдвинется; всегда проверить actual branch HEAD).
**Цель:** одна рабочая CELIKOM Android A1 APK на **уже запускающейся #120 Yandex 2025** с собственной законно подготовленной записью для одной выбранной песни **«Как в 2010-м»** в **штатном** source/decoder pipeline, оригинальный UI/login/управление. **Без второго плеера, PCM/AudioTrack, mixed source, fake diagnostic**.

## НЕ МЕНЯТЬ УТВЕРЖДЁННЫЙ ПЛАН

**ГЛАВНЫЙ ДОКУМЕНТ №204**: `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`. Мы уже решили:
1. Основа **НАША работающая BETA75 / Yandex #120**, не #170, не ChromaSync APK как продукт, не новая оболочка.
2. Перенос результатов анализа ChromaSync Clone 3.0.1: **mode 0** = `lLb.if(dA9,QAa,Of6,gA9) → Ir8` (child+Factory), **mode 1** = `Oxa.goto(yEa)` (single argument/source replacement), **mode 2** = `VN7.if(aC7)` (conditional EXO_PLAYER), и exact Track/queue→local file→Factory→DataSource logic. Не путать три разных Chain режимa. Семантически подгонять под #120.
3. Использовать все уже проверенные #170 guard/range/seek/Stop/Next/fallback source-first на #120, не пытаться делать из #170 target APK и не копировать #170 obfuscated descriptors.
4. Объединить **в одной рабочей линии**, не строить новый параллельный player и не возвращаться к долгой археологии без конкретного решения блокера.

**Документы читать по порядку:** №204 → этот №212 → №211 → `docs/android/NEXT-CHAT.md` → `docs/android/A1-209-NATIVE120-CLASS-BACKED-SOURCE-FIRST-FACTORY-20261204.md` → `docs/android/A1-BETA75-OWNER-DEVICE-DIAGNOSTIC-20261203.md` → `docs/android/A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md` и `docs/android/A1-CHROMASYNC-19-TASK-PRE-APK-RELEASE-GATE-20261203.md`.

## ЧТО РЕАЛЬНО СДЕЛАНО ДО ПЕРЕДАЧИ

- BETA75 #120 **уже запускалась** на HONOR владельца со штатным Exo, native in-process `RetryingBalancingDataSource` observer и `EXO_OPEN/READ=MANY`. Это технический факт запуска; BETA75 **не включала альтернативную музыку**, `SOURCE_FIRST_BATCH_READ_ONLY=true`; Album/edition/selected renderer/S02/S08 ещё NO-GO. Исторический LSPatch signature level2 **не доказательство допустимости релизной интеграции**.
- Signed original Yandex #120.1gpr отдельно проверен, 16 publisher-signature splits/6 DEX. В CI найден exact **публичный** `Ir8(Of6,CC2$a,lC2,PF3,NP5,int,Sr4)`: ровно одно поле каждого constructor type, включая `CC2$a`. Signed `lLb.if` действительно invokes тот `Ir8.<init>`; modes 0/1/2 exact signatures имеются. CI [#47367648841](https://github.com/manufact-test/nomusic/actions/runs/47367648841), [#47367949278](https://github.com/manufact-test/nomusic/actions/runs/47367949278), [#47368091594](https://github.com/manufact-test/nomusic/actions/runs/47368091594), [#47368635445](https://github.com/manufact-test/nomusic/actions/runs/47368635445) **SUCCESS**.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/Native120Mode0Ir8ChildBridge.java` — exact original `Ir8` identity; извлечение из него original `CC2$a`; fail-closed rebuild с изменением ТОЛЬКО Factory и сохранением прочих constructor args. `ExitCallsiteWitness.java` в уже существующем `lLb.if` hook теперь **read-only** вызывает `Native120Mode0Ir8ChildBridge.inspectOriginalChild` и возвращает оригинальный child.
- `android/native-yandex-hooklab/authorized-integration/src/CelikomMode0SourceFirstChild120.java` — координатор **одной** цепочки original Ir8+exact Of6 → selected Track/Album/edition+queue+Factory → signed local asset → `CelikomOriginalFB0Factory120` → `CelikomLocalFB0DataSource120 extends fB0` → original `CC2.if(UC2)`/read semantics. Это **staged**, пока не в live Android module. Старые `Native120SourceFirstAdapter`, `NativeDeferredDataSourceFactory`, `NativeProxyDataSourceFactory` и #170 tests не удалять.
- `.github/workflows/android-a1-native120-class-backed-source-jvm.yml` → [run #47368858376](https://github.com/manufact-test/nomusic/actions/runs/47368858376) **SUCCESS**: 29 old fB0 Factory + 20 new `Ir8` + 16 new mode-0 end-to-end fixture checks. Это реальные локальные тестовые bytes **в synthetic JVM**, не проигрывание песни внутри Яндекс.Музыки.

## КОНКРЕТНАЯ ПЕРВАЯ ЗАДАЧА СЛЕДУЮЩЕГО ЧАТА

**Продолжить интеграцию ровно отсюда.** НЕ создавать еще один адаптер или новый план. В уже действующем `ExitCallsiteWitness.java` mode-0 child callback протянуть **реальное** selected Track+Album+edition+queue/generation+original `Of6/Ir8`/Factory provenance в `CelikomMode0SourceFirstChild120.chooseAtOriginalChild`, согласовать exact ClassLoader/sourceSet/проверенное собственное локальное audio/grant, проверить source-first при first open и положительный alternate read **штатным декодером**. `StageBAudioEvidence`, `NativeRendererStreamEvidence`, `NativeEarlySourceLifecycleBridge`, `NativeSourceBatchTrace` уже содержат exact-source callbacks; использовать их, не заменять на название песни/URL или latest Track, не считать prefetch выбранной музыкой. `S02/S08` и настоящий Album/edition остаются blockers, поэтому включать mutation до строгого selected-source proof нельзя. Перенос modes 1/2 — по назначению после mode-0 bridge, как предусмотрено №204.

**CI status на момент этой записи:**
- `#47368858376` full isolated fB0 + mode0 test **SUCCESS**;
- `#47368635445` exact signed #120 mode0 audit **SUCCESS**;
- `#47368514854` native ARM13 workflow **FAIL** на `Boot fresh native ARM64 plus ARMv7 Android13 guest` с `CONTAINER_ARM_ANDROID_TWO_CLEAN_BOOT_ATTEMPTS_FAILED`; own module `:app:assembleDebug` в этом run **успешен до ошибки boot**. **Не объявлять это source compile failure и не считать native playback проверенным**;
- `#47368739746` native workflow и `#47368739747` standalone ARM13 differential были **IN_PROGRESS** при последней проверке; новый чат обязан запросить их актуальные итоги и точный reason, не гадать.

**Ни одна модифицированная #120 owner APK с подтверждённым альтернативным playback ещё НЕ представлена.** `main`, backend, Windows/OTA/stable, BETA75/archive, официальный Яндекс на устройстве, аккаунты/подписи/DRM не трогать. Исторический LSPatch sigBypassLevel2 — лишь описание старой лабораторной сборки; не переносить его как релизный «фикс». Не писать Яндексу от имени владельца. Отдельный допустимый delivery/signing host должен быть доказан перед релизом, не блокировать из-за этого инженерную проверку уже существующей runtime линии и не выдавать зелёные unit tests за готовую APK.

## Требование к исполнению

Немедленно читать код, проверять HEAD/CI и делать конкретные GitHub commits **в указанной ветке**. Без повторного планирования, многостраничных промежуточных отчётов, навязанных пользователю выборов, просьб повторить уже данную информацию и «ухода» в #170 или собственный плеер. Работать до настоящего контрольного результата текущей задачи. Только подтверждённые факты, ни одного ложного заявления о готовом APK.
