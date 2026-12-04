# CELIKOM A1 №211 — прямое продолжение №204: ChromaSync mode 0 → наш #120 fB0

**Дата:** 2026-12-04. **Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Это кодовая реализация именно утверждённого плана №204: работающий BETA75 #120 + три Chain роли ChromaSync + проверки #170. Никакой смены архитектуры.

## Подтверждённая точная ABI подписанного оригинала

Signed Yandex 2025.10.4 **#120.1gpr**, 16/16 publisher signatures, XAPK hash `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`, DEX 6/6. Реальные CI:
- [#47367648841](https://github.com/manufact-test/nomusic/actions/runs/47367648841): ChromaSync mode 0 `lLb.if(dA9,QAa,Of6,gA9) → Ir8`, mode 1 `Oxa.goto(yEa)`, mode 2 `VN7.if(aC7)` и `CC2$a.for() → CC2` присутствуют **точно**.
- [#47367949278](https://github.com/manufact-test/nomusic/actions/runs/47367949278): уникальный публичный `Ir8(Of6,CC2$a,lC2,PF3,NP5,int,Sr4)`. По подписанному оригиналу в Ir8 ровно по **одному** полю каждого НЕ-фабричного типа.
- [#47368091594](https://github.com/manufact-test/nomusic/actions/runs/47368091594): ровно один прямой `lLb.if` → `Ir8.<init>` (invoke-direct/range), оригинальная сигнатура и вызов.
- [#47368635445](https://github.com/manufact-test/nomusic/actions/runs/47368635445): в Ir8 есть также **одно** instance-field типа `CC2$a` (оригинальная Factory). Значит возможна точная замена ТОЛЬКО Factory с сохранением остальных donor-полей, не переписывая host.
Результаты статические: не доказывают, что выбранная песня будет реально заменена.

## Реально добавленный код

1. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/Native120Mode0Ir8ChildBridge.java` — проверяет exact исходный Ir8 с той же Of6 reference, извлекает **её** original Factory, при подтверждённой извне выбранной песне и approved replacement Factory способен восстановить новый Ir8, сохраняя один к одному все прочие оригинальные параметры. При любом расхождении возвращает исходный child, не подменяет или не открывает source.
2. **Подключение в существующую BETA75 #120 host точку** `ExitCallsiteWitness.java` → тот же уже установленный `lLb.if` hook. После единственного штатного `chain.proceed()` ограниченно проверяет реальный `Ir8/Of6/CC2$a` и возвращает оригинальный child без изменения. Событие `AUDIO_CHROMA120_MODE0_ORIGINAL_CHILD`. Это live-code *read-only witness*, не альт audio.
3. `authorized-integration/src/CelikomMode0SourceFirstChild120.java` — настоящее source-level соединение ранее раздельных компонентов: exact original Ir8 + Of6 → selected Track/Album/edition+queue+child+original Factory (same object) → approved signed file hash/expiry → `CelikomOriginalFB0Factory120.prepare` → `Native120Mode0Ir8ChildBridge.replaceExactSelectedChild` → тот же `Ir8` с другим `CC2$a`. Ни второй Player, ни PCM; first `CC2.if(UC2)` выбирает локальный `fB0` или original единожды.
4. Own-fixtures `Ir8.java`, `Native120Mode0Ir8ChildBridgeTest.java`, `CelikomMode0SourceFirstChild120Test.java` и `.github/workflows/android-a1-native120-class-backed-source-jvm.yml`. [JVM CI #47368858376](https://github.com/manufact-test/nomusic/actions/runs/47368858376) **SUCCESS**: 29 pre-existing staged fB0 Factory assertions, 20 new exact Ir8 rebuilt/fail-closed assertions, 16 new mode0→deferred Factory→fB0 local audio byte assertions. Тестовые файл/Ir8/host synthetic, НЕ publisher app playback.

## Главный открытый рубеж (НЕ подменять другим)

**Этот source-level mode0 coordinator ЕЩЁ НЕ упакован и НЕ активирован в настоящем #120 host.** Host hook теперь исполняет только безопасную проверку исходного Ir8. Причина — BETA75 передаёт `Album=WRAPPER_TOKEN_ONLY`, `S02/S08=MISSING`; `SOURCE_FIRST_BATCH_READ_ONLY=true`; нет полноценного selected Track+Album+edition+queue + independently verified private asset provider в mode0 callback.

**Следующая единственная рабочая задача:** довести реальный first-selected оригинальный Track/Album/edition и `Of6/Ir8` identity из уже действующего BETA75 runtime в `CelikomMode0SourceFirstChild120.chooseAtOriginalChild`, согласовать создание допущенного локального fB0 и загрузку prepared source в module classloader, после чего сделать реальный native audio open/read и decoder witness. Нельзя вместо этого снова строить отдельно #170 или третий плеер. Без подтверждения выбранной песни нельзя просто включить подмену. Обязателен безопасный разрешённый способ релизной интеграции; исторический LSPatch signature level2 им не становится.

**Не изменено:** исходный #120 APK, подписи издателя, оригинал на устройстве пользователя, учётные записи, main/backend/Windows/OTA/stable, BETA75 архив. Приватный owner APK не выпущен. 19-gate всё ещё NO-GO.
