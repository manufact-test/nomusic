> Актуальный порядок A1-285: новое разрешение для каждой приватной тестовой APK не запрашивать; CI и DRAFT выполнять автономно. Старые требования согласования ниже отменены; публичный релиз и изменение подписи по-прежнему запрещены.

# CELIKOM Android A1 №232 — Honor50 BETA77 → BETA78: original derived Child, read-only

**05.12.2026. Прямое продолжение №231, утверждённого плана №204.** Нельзя менять архитектуру, host, LSPatch, подписи, основной #120, систему релизов. Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; подтверждённый исходный HEAD BETA77 `993eb3c1fbf724ab1af04057fdcc193db81f40bc`.

## Что действительно показал свежий Honor 50 BETA77

Диагностика `CELIKOM-A1-Diagnostics-1796421577273.txt`, новые строки со сборкой `NAV_V77_Y2025_SOURCE_FIRST_ABI_DIAGNOSTICS` и `A1_BETA77_SOURCE_FIRST_ABI_PREPARE_DIAGNOSTICS_20261205` (в начале файла находятся старые V76 события — не путать). В оригинальной #120:
- `ORIGINAL_IR8_OF6_REFERENCE_DIFFERENT` — это может быть закономерное различие parent `Of6` и собственного derived `Of6` исходного `Ir8`. №226 прямо фиксировал такой случай.
- `MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING_AT_MODULE_CC2` — модульный loader не видит оригинальный signed `CC2`, хотя классы CELIKOM присутствуют в DEX. Это отдельная нерешённая ABI проблема; подмена не разрешена.
- `MODE0_FACTORY_PERIOD_ID_NO_ORIGINAL_FACTORY_LINK`, а счётчики вызовов `NATIVE_PERIOD_ADAPTER_SCOPE_ENTER` и `NATIVE_PERIOD_FACTORY_IN_SCOPE` равны нулю, несмотря на `REGISTERED`: нельзя объявлять PeriodID связанным.
- `MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE`, `MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE`: первый реальный `DataSource` не засвидетельствован до original Period.prepare.
- `OWNER_RESOLVE_APPROVED=ONE`, `SIGNED_AUDIO_READY=ONE`, но `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE`. `EXO_OPEN_OK=MANY` и `EXO_READ_POSITIVE=MANY` относятся к оригиналу, **не** к альтернативе.
- `SOURCE_FIRST_BATCH_READ_ONLY=ONE`. Не отключать до точной совместной цепочки и разрешённой версии.

## Внесённое исправление в существующую #120

1. Коммит `6426fa27db5b930f8ad9613d27d817acbd9172ae`: в `Native120Mode0Ir8ChildBridge` добавлено независимое, только читающее получение signed original derived `Of6` из полного уникального `Ir8` donor ABI. Исходная проверка точного selected parent для фактической замены `replaceExactSelectedChild` НЕ ослаблена.
2. `StageBAudioEvidence` хранит original parent item и derived Child item двумя отдельными weak refs. Сохраняет Child только после прежних удостоверенных original coroutine, descriptor, Factory, successful setter, Track/Album Flow и epoch; проверка выбранного Timeline требует derived `Of6` идентичность, а не случайный parent `Of6`. Старые API и фикстуры сохранены.
3. `ExitCallsiteWitness` передаёт независимые parent/derived только в read-only birth, пишет ограниченный enum `AUDIO_CHROMA120_MODE0_ORIGINAL_DERIVED_OF6`. Не создаёт новый source, не подменяет `chain.proceed()`, не делает позитивное разрешение из статуса `NOT_EXACT`.
4. Коммит `fb10ced39b67dd869fa2ffe3ca678118599c5588`: исправлена обработка checked exception от reflection в signed reader; расширены отрицательные JVM-тесты parent-vs-derived, incomplete donor, foreign child и prefetch sibling. Signed-shape #120 JVM workflow `47435393761` прошёл SUCCESS, jvm-issuer-proxy-contract `47435393575` прошёл SUCCESS.

## Следующий исходник

BETA78 использует те же исходные файлы, constant `SOURCE_FIRST_BATCH_READ_ONLY=true`, прежний host и секретный постоянный signing key. Workflow подписывает только по строгой native acceptance и доставляет как **приватный draft**, не stable. BETA78 — диагностическая проверка сохранения derived Child; фактическое воспроизведение альтернативы пока не подтверждено.

Далее строго №204: подтвердить independent real Album+Track, exact current Child+Factory+PeriodID и source-bound preprepare→first-open; затем решить ClassLoader compatibility с оригинальным `CC2` в той же #120 без host-переделки. До точной разрешённой signed asset / selected queue / edition не допускать alternate open/read. Проверить новую BETA78 диагностику на Honor50 отдельно; никогда не смешивать накопленные V76/V77 строки с новой активной сборкой.

## Итог нативного CI и приватный выпуск BETA78 — 05.12.2026

- APK: `CELIKOM-A1-BETA78-HOST0-Y2025-HONOR50-20261205.apk` (71 765 996 байт), SHA256 `c76ed8c3fabd365bc6c28f458bcfed482e9769d61175677c042cd2e9fe0a4005`.
- Источник APK: `d2dbd766b29041317afaf3fb3147f62bce0ffda4`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Полный native CI: https://github.com/manufact-test/nomusic/actions/runs/47442604865 — **SUCCESS**. Отдельная проверка синтаксиса загрузчика, старт реального гостя Android13 ARM64 + ARMv7, publisher-first main 75s, проверка собственного постоянного signing key, упакованный APK — SUCCESS.
- Приватный draft (не stable): https://github.com/manufact-test/nomusic/releases/tag/untagged-c0d954884e8ec4b3d3e9 — подтверждены 4 файла `APK`, `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`. Github release ID `469820021`, draft=true. Внешне `target_commitish=main` — это только конверт GitHub Releases; **ветка main и её исходники не менялись**.
- В CI диагностический Android13 ранее падал, сборки #47436146841 и #47441704130, #47441808578. В скрипте `native_arm_redroid_boot_only.sh` теперь сохраняется упавший временный Docker-контейнер до ENUM-классификации, затем он удаляется. Установлена проверка `bash -n` до привилегированного шага; на успешном запуске сбоя загрузки не было.
- APK уже готова к проверке владельцем на HONOR 50 поверх BETA77, без очистки данных. **НЕ утверждать**, что `AUDIO_OPEN` и `AUDIO_READ` альтернативы работают: `SOURCE_FIRST_BATCH_READ_ONLY=true`. Следующая задача — анализ именно новых V78 событий владельца и исправление настоящей цепочки source-first по плану №204, не новые подписи и не новая архитектура.

## Финальная доставка владельцу (передача в следующий чат)

Прямая ссылка на BETA78 APK (не на страницу папки/Release):
https://github.com/manufact-test/nomusic/releases/download/untagged-c0d954884e8ec4b3d3e9/CELIKOM-A1-BETA78-HOST0-Y2025-HONOR50-20261205.apk

На 05.12.2026 полный CI #47442604865 = SUCCESS, подписанная APK создана как приватный draft, SHA256 `c76ed8c3fabd365bc6c28f458bcfed482e9769d61175677c042cd2e9fe0a4005`. **Диагностика BETA78 с HONOR50 ещё не получена;** владелец отправит её первым сообщением в следующем чате. Продолжение и ограничения описаны в [№233](A1-233-NEXT-CHAT-BETA78-HONOR50-OWNER-DIAGNOSTICS-20261205.md). После получения диагностики работать в существующей #120, не начинать поиск подписи/host заново. Подмену не объявлять исправленной без реального подтверждения.
