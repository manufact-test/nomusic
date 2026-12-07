> Актуальный порядок A1-285: новое разрешение для каждой приватной тестовой APK не запрашивать; CI и DRAFT выполнять автономно. Старые требования согласования ниже отменены; публичный релиз и изменение подписи по-прежнему запрещены.

# A1-234 — BETA78 owner diagnostics analysis → BETA79 HOST-linked source-first, 05.12.2026

## 1. Полученная диагностика BETA78

Файл владельца: `CELIKOM-A1-Diagnostics-1796455218042.txt` (HONOR 50, Android 13). Диагностика была приложена в начале чата; повторно запрашивать её не нужно.

Серверная часть CELIKOM подтверждена:
- `OWNER_RESOLVE_APPROVED=ONE`
- `OWNER_SIGNED_GRANT_VALID=ONE`
- `OWNER_AUDIO_RANGE_VALID=ONE`
- `SIGNED_AUDIO_READY=ONE`

Но до реального Exo/decoder пути разрешение не дошло:
- `GRANT_ADMITTED=NONE`
- `DECISION_ALTERNATE=NONE`
- `DATASOURCE_ARMED=NONE`
- `AUDIO_OPEN=NONE`
- `AUDIO_READ=NONE`
- `CODEC_CONFIG_MPEG=NONE`
- `AUDIO_OWNER_PCM_TRIAL=IDLE`

Это означает: получение разрешённого подписанного аудио работает, но альтернативный источник не был выбран/открыт/прочитан. Не проблема MP3-декодирования и не доказательство воспроизведения.

### Точные разрывы BETA78

- `MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING_AT_MODULE_CC2`: старый module ClassLoader не видел оригинальный publisher `CC2`.
- `ORIGINAL_IR8_OF6_REFERENCE_DIFFERENT`: проверка signed Child сравнивала его derived `Of6` с parent `Of6`.
- `MODE0_FACTORY_PERIOD_ID_NO_ORIGINAL_FACTORY_LINK`: отсутствовала точная привязка Factory → original PeriodID.
- `MODE0_PREPARE_NO_CHILD_BIRTH`: оригинальный Child не был принят как точный donor.
- `REAL_TRACK_ALBUM_CONSTRUCTOR_MISSING` / `SETTER_ALBUM_WRAPPER_TOKEN_ONLY`: реальный Track→Album не был доказан.
- `MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE`: точный DataSource не был связан с pre-prepare evidence.

### Что дополнительно показала A1 source batch

- Nested Factory birth наблюдался как `EXACT_BIRTH`, а его open — как `SAME_REF`.
- `S02_TRACK_ALBUM_PROOF=MISSING`
- `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=MISSING`
- `CURRENT_CREATOR_EXACT_TUPLE=MISSING`
- `CURRENT_CREATOR_SOURCE_ALBUM=MISSING`
- `SOURCE_FIRST=NOT_CONNECTED`, `SEEK=NOT_VERIFIED`
- Два unattributed scoped Child наблюдения имели exact creator и тот же selected reference, но связь Album оставалась `NOT_ATTESTED`.

Главный вывод: нужно замкнуть исходную цепочку Track/Album/Child/Factory/PeriodID/DataSource, не ослабляя admission guard.

## 2. Что изменено для BETA79

Рабочая ветка остаётся прежней:

`experiment/android-a1-metrica-init-state-observer-arm13-20261112`

Исходный HEAD BETA79: `f06476a0e8df1094af12c68376bc49ab0ffd8a1b`.

В существующем #120/HOST0 добавлено:
1. Host-linked `DexClassLoader`, у которого parent — original host loader; publisher class identity проверяется до загрузки собственных source-классов.
2. Проверка original signed Child по его собственному derived `Of6`, отдельно от parent `Of6`.
3. Read-only witness единственного exact final Track→Album field.
4. Read-only фиксация original PeriodID при рождении `o96`.
5. Исправлены CI compile/static gates и все диагностические маркеры переведены на BETA79.

Не менялись host/LSPatch topology, signer, main, Windows, backend, OTA или stable. `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён; разрешение на реальную замену не включалось.

## 3. BETA79 build и native CI

[Native ARM13 workflow #47502693778 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/47502693778).

- Publisher-first native Android 13 ARM64/ARMv7 gate прошёл: publisher был стабилен 75s до clone, clone — 75s.
- `mode0_packaged_source_startup=MODE0_STARTUP_SIGNED_LOADER_SHARED_NO_OWN_CLASS_LOAD`: новый host-linked loader видит те же publisher classes, не загружая собственные source-классы на startup. Это закрывает именно старую проблему module ClassLoader visibility на native Android CI.
- Все original ChromaSync mode0/1/2 и необходимые native source hooks зарегистрированы.
- Постоянный owner signer подтверждён: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- APK собрана в режиме `UPDATE_EXISTING`; fresh install не разрешался; owner phone не затрагивался.
- В отчёте CI явно: `audio_or_account_tested=false`, `stage_a=NO_GO`, `stage_b_current_player_album_edition_attested=false`, `host0_product_done=false`. Native launch PASS **не означает**, что подмена музыки работает.

Первый прогон #47502204331 остановился до Android boot: Redroid guest exit 129, до установки vendor APK. Повторный #47502693778 прошёл. Это была ошибка CI guest boot, не отказ кода.

## 4. Приватная owner APK

**Unpublished owner-only draft**

- APK: `CELIKOM-A1-BETA79-HOST0-Y2025-HONOR50-20261205.apk`
- Размер: 71,770,092 bytes
- SHA256: `fe3de4d08396004354d551607192010f45ef5021e3663712039f8e6902333343`
- Source commit: `f06476a0e8df1094af12c68376bc49ab0ffd8a1b`
- Draft release: [https://github.com/manufact-test/nomusic/releases/tag/untagged-6f2b2dbab23ca57d6925](https://github.com/manufact-test/nomusic/releases/tag/untagged-6f2b2dbab23ca57d6925)
- Прямая загрузка APK: [https://github.com/manufact-test/nomusic/releases/download/untagged-6f2b2dbab23ca57d6925/CELIKOM-A1-BETA79-HOST0-Y2025-HONOR50-20261205.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-6f2b2dbab23ca57d6925/CELIKOM-A1-BETA79-HOST0-Y2025-HONOR50-20261205.apk)
- Контрольные суммы: [SHA256SUMS.txt](https://github.com/manufact-test/nomusic/releases/download/untagged-6f2b2dbab23ca57d6925/SHA256SUMS.txt)
- Provenance: [BUILD-PROVENANCE.json](https://github.com/manufact-test/nomusic/releases/download/untagged-6f2b2dbab23ca57d6925/BUILD-PROVENANCE.json)

Это приватная диагностическая сборка, не stable и не публичный релиз. `target=main` в release — только метаданные доставки; исходный код собран из указанной Android-ветки и commit SHA.

## 5. Следующий шаг владельца

1. Установить BETA79 **поверх BETA78**, не удаляя приложение и данные. Подпись та же.
2. Проверить штатный запуск, авторизацию и обычную музыку.
3. Проверить разрешённую альтернативу «Как в 2010-м». Не считать подмену работающей по одному UI-статусу.
4. Экспортировать свежий diagnostic TXT с HONOR 50.

При разборе нового TXT в первую очередь смотреть:
- `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI_STARTUP`
- `AUDIO_CHROMA120_MODE0_ORIGINAL_DERIVED_OF6`
- `AUDIO_CHROMA120_MODE0_ORIGINAL_BIRTH`
- `AUDIO_NATIVE_TRACK_ALBUM_FIELD_WITNESS`
- `AUDIO_CHROMA120_MODE0_PERIOD_CONSTRUCTOR_BIRTH`
- `AUDIO_CHROMA120_MODE0_FACTORY_PERIOD_ID`
- `AUDIO_CHROMA120_MODE0_FIRST_OPEN_MISSING_REASON`
- `AUDIO_TRACKID_BETA`

Критерий реальной подмены не меняется: точный selected Track + Album + edition/queue + original Child/Factory/PeriodID + тот же DataSource/first open, затем ALT open/read>0 в том же оригинальном decoder. До этого `SOURCE_FIRST_BATCH_READ_ONLY=true`; не включать альтернативу и не объявлять задачу закрытой.

## 6. Обязательные исходные документы

- [Главный план №204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md) — порядок работ и guardrails.
- [Передача №233](A1-233-NEXT-CHAT-BETA78-HONOR50-OWNER-DIAGNOSTICS-20261205.md) — предшествующий handoff BETA78.
- [Передача №230](A1-230-BETA76-SOURCE-FIRST-CLASSLOADER-PREPREPARE-PROGRESS-20261205.md) — classloader/pre-prepare history.

Не начинать архитектуру заново. Продолжать в существующей #120, от BETA79 и фактической HONOR 50 диагностики.
