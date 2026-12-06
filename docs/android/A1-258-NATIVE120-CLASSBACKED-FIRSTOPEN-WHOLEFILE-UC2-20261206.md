# CELIKOM Android A1 №258 — class-backed #120 first-open hardening + строгое сопоставление UC2 с целым локальным MP3

**Дата:** 06.12.2026. **Продолжение №257 и пунктов №255.2–6; №204/229 не менялись.**

## Фактический результат программной работы

1. **Исправлен отказ до выбора ALT.** В `authorized-integration/src/CelikomOriginalFB0Factory120.java` все повторные `LiveSelection.current()` проверяются через fail-closed `stillSame`. Ошибка идентичности/владельца или `IOException/RuntimeException` из маппера `DataSpec` **до** выбора ALT оставляет для всего источника один ORIGINAL; после коммита ALT seek/read не превращается в ORIGINAL. Дополнительные JVM-тесты покрывают failed mapping, unexpected owner change, throwing signed binding, postcommit seek failure.
2. **Добавлен конкретный оригинальный #120 UC2 → local-file scope**, `app/.../Native120WholeFileRangeMap.java`, поверх уже существующего `NativeDataSpecRangeReader` (9-argument constructor, калиброванные три `long` поля). Не угадывает byte offset по названию/адресу: проверяет уникальное `uriPositionOffset`, требует **нулевой offset, position=0, length=-1**, exact selected+valid signed current MPEG file с SHA256/size/expiry. Любой finite chunk, publisher byte seek, negative range, неверный signed file/album/edition/generation, foreign DataSpec или неподтверждённое поле → fail closed. **Это только первый полный запрос; корректной карты seek original→local encoded bytes пока нет.**
3. `authorized-integration/src/CelikomMode0SourceFirstChild120.java`: после уже проверенных `Selected/LiveSelection/SignedAsset` может **сам** получить строгий original #120 UC2 mapper и app-private file Uri, когда вызывающая сторона не передала mapper/Uri. Любая неподтверждённая ABI shape сохраняет original `Ir8`. В имеющемся реальном hook `ExitCallsiteWitness` всё ещё передаются `null` в `Selected/LiveSelection`, поэтому **никакой ALTERNATE не активирован**; это сокращение будущих проверяемых зависимостей без отключения защиты.
4. Дополнена JVM regression suite и `android-a1-native120-class-backed-source-jvm.yml`. В пределах own synthetic classfile set CI upper-bound скорректирован с 60 до 80; vendor classfiles/Dex/host не изменялись.

## Доказанные тесты

- [CI run #47646584116](https://github.com/manufact-test/nomusic/actions/runs/47646584116) **SUCCESS**, source commit `3f23a784c18557d154a90315776a2318f7372597`.
- `NATIVE120_CLASS_BACKED_F_B0_JVM_PASS checks=31`
- `NATIVE120_STAGED_CLASS_FACTORY_JVM_PASS checks=37`
- `NATIVE120_WHOLE_FILE_UC2_RANGE_MAP_JVM_PASS checks=16`
- `NATIVE120_MODE0_IR8_EXACT_CHILD_TESTS=39`
- `NATIVE120_CHROMA_MODE0_FULL_SOURCE_FIRST_JVM=20`
- Исторические промежуточные failing CI `47646459102/47646501354` были вызваны только прежней верхней границей own synthetic classfiles; после корректировки `47646533459` и последний `47646584116` SUCCESS. **Никакой телефонной/оригинальной Yandex аудиоподмены CI не утверждает.**

## Статус №255 (сохранять при дальнейшей работе)

- **1:** DONE — audit №257.
- **2:** OPEN — нет независимой issuer-selected TrackId+AlbumId+editionId или равноценной доказанной связи **exact currently playing source ↔ exactly one approved owner asset**. `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY` на BETA87; placeholder `BETA_ALBUM/BETA_EDITION` не issuer proof.
- **3:** PARTIAL — существующая class-backed Factory + Mode0 child + default строгий UC2 впервые увязаны на source/test уровне. **Ни один production hook не выдаёт реальный `Selected/LiveSelection` и admitted asset, staged coordinator с null возвращает ORIGINAL.**
- **4:** PARTIAL — оригинальный first-open хорошо наблюдаем, строгий initial full-file UC2 map JVM протестирован. Но реального app-private signed MP3, привязанного к native current source, ещё нет; original codec byte seek относительно другого MP3 недоказуем без отдельной карты.
- **5:** NO-GO на ограниченную ALT-пробу по реальному HONOR до пунктов 2–4.
- **6:** PARTIAL — новые негативные JVM тесты PASS; вся phone/ARM/seek playback regression не закрыта.
- **7:** НЕ ВЫПОЛНЯТЬ: новая APK без реальной интеграции selected file→decoder будет лишь диагностической BETA.

**Следующий приоритет:** работать только с оригинальной уже известной exact current queue/Period/source generation и существующим owner signed-asset path. Получить upstream проверяемый независимый source→file owner proof и реальную `Selected/LiveSelection` передачу к `CelikomMode0SourceFirstChild120`. Если этого нельзя сделать без issuer album/edition, **NO-GO**, не подменять контракт числовой догадкой. После него — корректная карта seek original stream→local file, иначе source может только открыть whole-file request, но не выдержит обязательный seek. **Не исследовать конкурента, не отключать read-only и не выпускать BETA88 для счётчиков.**

Сохранить #120/HOST0, persistent signer, `SOURCE_FIRST_BATCH_READ_ONLY=true`; не менять `main`, Windows/backend/OTA/stable, №204, LSPatch/подписи, runtime Yandex DEX. Все изменения только source/CI/test/docs в рабочей экспериментальной ветке.
