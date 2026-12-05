# CELIKOM Android A1 — №241: BETA81, целевой S01–S08 PASS; следующий барьер — точный SampleStream/декодер

**05.12.2026. Прямое продолжение №238–240, без смены архитектуры.**

## Исходные данные

- Репозиторий: `manufact-test/nomusic`.
- Единственная рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Изучен новый полный локальный TXT: `CELIKOM-A1-Diagnostics-1796476822183.txt`, 2370 фактических текстовых строк (MAIN до раздела `PASSPORT_LOG_SECTION` с 1410-й строки). Не публиковать/не коммитить исходный TXT, никаких секретов/аккаунтов из него не сохранять.
- На устройстве по-прежнему именно `NAV_V81_Y2025_HOST_LINKED_TRACK_ALBUM_PERIODID_CURRENT_SOURCE_BATCH_CREATOR_JOIN` / `A1_BETA81_HOST_LINKED_TRACK_ALBUM_PERIODID_CURRENT_SOURCE_BATCH_CREATOR_JOIN_20261205`.
- Предшествующий BETA81 TXT `1796475561106` имел `TARGET_2010=NO_EXACT_TARGET_ID`. Он остаётся отдельным запуском, его незаверенная сессия не переносится на новый целевой трек.

## Подтверждено в новом MAIN TXT

**Ключевая веха: целевой native publisher ID обнаружен в source-batch, ровно одна session.**

- `TARGET_2010=ONE_SESSION`; `SESSION_1_S01_FILEINFO` … `SESSION_1_S08_RENDERER` все `SAME_SELECTION`.
- `SESSION_1_CURRENT_CREATOR=CURRENT_SETTER_SOURCE_BATCH_EXACT_CURRENT_GENERATION`.
- `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`; у SESSION_1 та же точная связь.
- `SESSION_1_S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE=PASS`.
- `SESSION_1_SOURCE_CHILD_TRACK_ALBUM_BIRTH=EXACT_FLOW_CREATOR_BIRTH`.
- `SESSION_1_SOURCE_CHILD_LINK_ALBUM=SAME_REF`; Factory/first-open/nested Factory birth+open принадлежат точным `SAME_REF` объектам.
- `SESSION_1_PERIOD_EXPLICIT_EPOCH_SOURCE_MATCH=ONE`.
- `SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`, `S08_GUARDED_RENDERER_CALLBACKS=MANY`.
- `SESSION_1_FIRST_OPEN_REOPEN_CONTRACT=PASS`; `ORIGINAL_REOPEN_INSTANCE=SAME_INSTANCE`, `ORIGINAL_LENGTH_RELATION=SAME`, `ORIGINAL_OPEN_COUNT=REPEATED`; первый положительный read `UNDER_250MS`.
- `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`. **Это аттестация ID существующим источником кода, не отдельное подтверждение реального ID из Retrofit**: `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`, `ISSUER_VALUE_OTHER_NUMERIC=FEW`, `ISSUER_VALUE_SCOPE_ABSENT=FEW`. Не переписывать ID или дописывать догадки о названии трека.

**Разница с BETA80 и первым BETA81:** target S08 и точный current Source join теперь реально пройдены в телефонном запуске. Это текущий подтверждённый baseline, не считать его зависшим/неработающим.

## Реальный стоп до звуковой подмены

1. `SOURCE_FIRST_BATCH_READ_ONLY=true`; исходник `ExitCallsiteWitness.java` явно устанавливает этот режим. `NativeEarlySourceLifecycleBridge.offerAuthenticatedApprovedAudio`, `commitApprovedAtOriginalPrepare`, `armDeferredOriginalDataSource` fail-closed при `sourceBatchReadOnly`. Наличие `GRANT_ADMITTED=NONE` / `DATASOURCE_ARMED=NONE` в данном режиме — ожидаемое поведение, **не диагностированный дефект signed grant**.
2. `WARM_AT_PREPARE=PENDING`. В упорядоченном логе target-сессии `EXACT_PREPARE` идёт раньше `OWNER_RESOLVE_APPROVED`, и подтверждение `OWNER_AUDIO_RANGE_VALID` ещё позднее. `PREFETCH_STARTED=ONE`, `SIGNED_AUDIO_READY=ONE`, `OWNER_SIGNED_GRANT_VALID=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE` подтверждают лишь наличие разрешённого asset к концу соответствующих операций, не готовность **до** pre-prepare.
3. `PERIOD_ADAPTER_RENDERER_STREAM_UNAVAILABLE=MANY`, `PERIOD_ADAPTER_RENDERER_STREAM_MATCH=NONE`, `PERIOD_ADAPTER_CHILD_STREAM_PRESENT=NONE`, `PERIOD_ADAPTER_STARTED_NON_EOS_SOURCE_MATCH=NONE`. При этом `LIVE_PERIOD_DIRECT_LO96=MANY`, `LIVE_PERIOD_HOLDER_WRAPPER_OTHER_AT_READ=MANY`: живой Period у владельца видится прямым `Lo96`, а существующий `observeRendererStreamAdapter` предполагает `Lup1` wrapper и его adapter array; отсюда вероятный структурный пробел в observer (не доказательство отсутствия SampleStream у реального Exo).
4. `BUFFER_EOS_ACCESS=NO_HOOK`, `ENGINE_AUDIO_TYPE1_STATE2_BUFFER_UNAVAILABLE=MANY`. Есть `ENGINE_AUDIO_TYPE1_STATE2_RETURN_MINUS4=MANY` и текущий слот, но нет same-call `non-EOS` подтверждения для допуска декодера.
5. `GRANT_ADMITTED=NONE`, `DECISION_ALTERNATE=NONE`, `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE`, `SOURCE_FIRST=NOT_CONNECTED`. `PCM_TRIAL=IDLE`. Ни один из положительных target S08 / original -4 / owner signed ready не доказывает слышимую подмену.

## Следующая **одна** инженерная задача по №204

**Не продолжать гонять тот же BETA81 TXT без изменений**: цель S08 теперь подтверждена. Следующий фикс должен устранить слепую зону exact **прямого Lo96 → selected SampleStream** в read-only наблюдателе, а не опять чинить Track/Album/first open и не искать подписи.

1. По **строго подписанному #120 2025.10.4 DEX/ABI** установить реальное поле / метод, связывающие конкретный `Lo96` с активным `Lr29` / SampleStream; не угадывать field names, не сканировать произвольные Java-поля. Это должен быть **точный read-only proof** выбранного периода / live holder / SLOT_B / текущего PeriodID / уже достигнутого original -4.
2. Сравнить **Java reference equality** существующего attached `rendererStream` с подписанным period-child source/stream; различать `DIRECT_LO96_EXACT`, `DIFFERENT`, `UNAVAILABLE/AMBIGUOUS`. В случаях unresolved не повышать `S08` до доказательства decoded bytes. Не менять source, seek, queue, setter/AudioTrack.
3. Отдельно разобрать точный non-EOS buffer contract и `WARM_AT_PREPARE=PENDING`; pre-prepare gating и атомарный переход на альтернативный файл допустимы только после надёжного current same-decoder mapping, signed grant до первого open и регрессий, без риска смешать оригинальные и альтернативные байты.
4. Только после конкретного source+test patch: JVМ regression, ARM13 ARM64/ARMv7, 75-секундный publisher-first, существующая постоянная owner подпись и приватный export для BETA82 при успешных gates. До этого **не триггерить CI и не выдавать пустую новую APK**.

Сохранять `SOURCE_FIRST_BATCH_READ_ONLY=true` на текущем этапе, одну #120 APK/HOST0, текущую ветку и результаты №204. Не трогать `main`, Windows, backend, OTA, stable, не начинать #170 заново. Не делать новую PCM/AudioTrack ветку и не обходить права/подписи.

**Текущий статус:** BETA81 target S08 **PASS**; exact selected SampleStream/decoder и реальное ALT audio **NO-GO**. Новая сборка **не запускалась**, аудиокод не изменён. Следующий шаг — подготовить доказуемый кодовый read-only bridge прямого `Lo96` после проверки подписанного ABI, а не повторять старую диагностику.
