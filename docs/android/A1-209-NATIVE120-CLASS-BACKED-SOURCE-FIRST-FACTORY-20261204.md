# CELIKOM Android A1 — №209: настоящая class-backed форма #120 fB0 + first-open Factory (staged, НЕ APK)

**Дата:** 04.12.2026  
**Репозиторий:** manufact-test/nomusic  
**Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Приоритет:** [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md). Предыдущие [№206](A1-206-NATIVE120-SOURCE-FIRST-ADAPTER-IMPLEMENTATION-20261204.md), [№207](A1-207-NATIVE120-RANGE-AND-ASSET-INTEGRITY-20261204.md), [№208](A1-208-SIGNED120-TRANSFER-LISTENER-EXACT-ABI-20261204.md).

## 1. Закрыто ABI-блокирование интерфейсного Proxy на signed #120

Read-only CI на **оригинальном** issuer-signed `2025.10.4 #120.1gpr`, а не на переподписанном ChromaSync host:

- [#47352744070](https://github.com/manufact-test/nomusic/actions/runs/47352744070): publisher SHA/16 split подписей/6 DEX проверены; exact `CC2$a`, `CC2`, `vC2`, `UC2`, `VJa` ABI статически PASS.
- [#47353209766](https://github.com/manufact-test/nomusic/actions/runs/47353209766): **`LfB0;` — КЛАСС, а не интерфейс**; `VJa` 3/4 callback-метода принимают `fB0`, а чистый `Proxy implements CC2` не проходит `fB0` type check.
- [#47353498514](https://github.com/manufact-test/nomusic/actions/runs/47353498514), [#47354050453](https://github.com/manufact-test/nomusic/actions/runs/47354050453): оригинальный `fB0` — public abstract class, public constructor `fB0(boolean)`; **public final signed lifecycle helpers** точно вызывают original `VJa`, а также исследованы DataSpec field writes:
  - `fB0.throw(UC2)` → `VJa.const(fB0,UC2,boolean)`: initializing;
  - `fB0.while(UC2)` → `VJa.strictfp(fB0,UC2,boolean)`, записывает `UC2` field: start;
  - `fB0.final(int)` → `VJa.throw(fB0,UC2,boolean,int)`: transferred bytes;
  - `fB0.super()` → `VJa.class(CC2,UC2,boolean)`, обращается к `UC2` field: end;
  - `fB0.else(VJa)`: register transfer listener.
- Семантика init/start/end подтверждена **структурой исходных helper callsites/полей**, но не исполнением реального native декодера. Не утверждать, что CI услышал музыку.

Исходный generic `Native120SourceFirstAdapter.create` теперь **отклоняет** несовместимую версию `fB0` класса (`NATIVE120_CLASS_BACKED_LISTENER_SOURCE_REQUIRED`) до создания Proxy, вместо скрытой TypeMismatch. Старый JVM interface-only fixture существует только как positive helper contract; **не production**.

## 2. Реальный новый staged class-backed Java код

- `android/native-yandex-hooklab/authorized-integration/src/CelikomLocalFB0DataSource120.java` — **наш** класс, `extends fB0`, `super(false)`, реализует publisher `CC2` open/read/close, локальный `NativeProxyDataSourceFactory` только для безопасных file bytes (с `NO_TRANSFER_EVENTS` внутри byte engine), а publisher `fB0` final helpers для реальных типизированных `VJa` событий, один active source/epoch. Stop/Next/seek/reentrancy и reader failure fail-closed. Не вставлен в штатный хост или Android app sourceSet. Коммит `f3a06c4`.
- `android/native-yandex-hooklab/authorized-integration/src/CelikomOriginalFB0Factory120.java` — собственная staged `CC2$a` first-open bridge: при `Factory.for()` DataSource ещё не выбран; при первом `CC2.if(UC2)` строго проверяются **selected Track + Album + edition + queue + child + original factory + generation**, подписанный grant/asset, SHA256/MIME/expiry/файл и допустимый mapping original DataSpec → local file. Доказанная локальная версия создаёт настоящий `CelikomLocalFB0DataSource120`, а unknown/несовместимая/отсутствующая — **точно один оригинальный publisher source**. До первого open choice, после него нельзя смешивать source. `Native120SourceFirstAdapter.approvedSignedAsset` переиспользован для одного строгого signed-file gate. Коммиты `e6a1028`, `c3ecd22`, fail-closed identity observer `31541e5`.
- Для Java source нельзя напрямую использовать keyword-имена `if/for/new/else/throw/while/final/super`: в **изолированном тесте** временные legal aliases заменяются на actual names исключительно в constant-pool UTF8 **собственных CELIKOM + синтетических fixture .class**, **не в publisher APK/DEX/подписях**. Никакого LSPatch signature level2, source stamp/spoof, Play Protect/Passport/DRM вмешательства. Это не production packaging.

## 3. Проверено кодом

[**Class-backed JVM CI #47355327018**](https://github.com/manufact-test/nomusic/actions/runs/47355327018) **SUCCESS**, два Java теста:

- `CelikomLocalFB0DataSource120Test`: **31 проверка**. Native-shaped `fB0` event types и init/start/bytes/end, настоящие локальные тестовые байты с DataSpec диапазоном, EOF/URI/headers, seek, Next, synchronous Stop при init/start/read, без фальшивых событий и без исходного fallback после committed local.
- `CelikomOriginalFB0Factory120Test`: **29 проверок**. Deferred source-first выбор, signed-file ready только к первому open, точный current Album/Track/source и один оригинальный fallback при отсутствующем/поддельном/просроченном grant или потерянном local file, restricted range, контроль reentrant owner observer exception, запрет interface-only `CC2` в месте signed `fB0`. Успешные test local bytes, второй seek и настоящие class-shaped события сквозь deferred proxy.
- Предыдущий `#120` source-first JVM/Android compile [#47354905277](https://github.com/manufact-test/nomusic/actions/runs/47354905277) **SUCCESS**. Signed original статический ABI run [#47354050453](https://github.com/manufact-test/nomusic/actions/runs/47354050453) **SUCCESS**.
- Никакой альтернативный real audio/codec/decoder/PCM/Yandex Login/MAIN не запускался в этих 60 JVM assertions; это **синтетический тестовый файл**, не доказанная песня «Как в 2010-м».

## 4. Честная граница и следующий шаг

**HOST-0 BLOCKED**: нет разрешённого independently signed host, который сохраняет нативный интерфейс Яндекс.Музыки #120 и позволяет вызвать нашу source-first цепочку. Исторический BETA75 запускался с LSPatch signature-compat level2 — **недопустимый production способ**; unchanged separately signed original-package client в прежних A/B `JAVA_CRASH`. Без publisher-authorized injection или другого реально доказанного допустимого native host-path нельзя подключать Factory или объявлять одну APK.

Второй blocker: отсутствует runtime exact-selected оригинальный Track/Album/edition+source → binding `LiveSelection` без wrapper token, и работа штатного decoder/positive local read для правильной песни. Ни синтетические `fB0` тесты, ни подписанный DEX audit их не заменяют. Не отключать read-only BETA75, не выдавать standalone module, не делать owner APK. Настоящие 19 gates NO-GO.

Следующая ограниченная задача: исследовать **разрешённую HOST-0 интеграционную границу**, не повторять старые no-bypass A/B (они уже дали отрицательный результат), и получать semantic Track/Album/edition/current source от реального штатного хоста только при его законном существовании. Дополнительно тестировать производственные race cases для class-backed fB0 (локальный файл исчезает после source selection, publisher fallback возможен лишь до local commit); до этого возможен честный fail-closed stream error, а не гарантированное бесшовное воспроизведение. Любое отсутствие exact proof = original whole source до выбора, либо ошибка без смешивания после commit.

Ничего не меняли в `main`, backend, Windows/OTA/stable, BETA48/NAV68/BETA74/BETA75, original publisher APK, user phone/data и приватных releases.
