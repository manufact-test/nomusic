# CELIKOM Android — A1-480: безопасная граница источника не доказана (NO APK)

**19.12.2026. Статус:** технический NO-GO для **runtime write Stop/Start**; не акустическая приёмка и не отказ от самой задачи. Ветка `work/android-a1-480-upload-ui-and-single-player-20261219` содержит отдельно подготовленные изменения мобильной загрузки версии; **APK, versionCode, новый audio mode write НЕ создавались**. Оригинальная v24025604 установлена, пользовательские данные не затронуты.

## Исходные данные

- Фактически установленная на HONOR 50 экспериментальная v24025604: source commit `d46c52eb596ace7f8b0ddcede789cf4580443a0a`; Stop/Start акустически NO-GO.
- Protected GOLDEN v24025593: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`; не менять.
- A1-479 телефонная диагностика подтверждает свежий MAIN pid для STOP (`manual_stop=true`, `enabled=NO`) и START (`EARLY_START_READY` до `Application.onCreate`; затем `SERVER_RECHECK VERIFIED`). Но первые треки звучат неверно.
- `AMBIGUOUS_PATCHED_TRACKS`, `STRICT_JOIN_UNAVAILABLE/STALE`, `JOIN_UNBOUND`, `KIND_UNKNOWN`, `SOURCE_REF_AT_EXPORT=WEAK_LOST` и `TARGET_2010=MULTIPLE_SESSIONS` остаются причинно неразрешёнными. Для `2010` по конкретному Track ID серверная `NOT_FOUND` не доказана.

## Какие границы исследованы непосредственно в GitHub

1. **FileInfo/owner grant:** `CelikoFileInfoResponsePatcher.patch` меняет URL/codec/key только успешно распознанного DTO, `NativeOwnerControlPlane.grantForFileInfoResponse` выдаёт подписанный grant по publisher Track ID/epoch; они не устанавливают точное соответствие текущему selected Period/edition/decoder. `restorePreviouslyPatched` относится только к сохранённым объектам того же процесса; после restart не доказывает отсутствия файловых cache entries. **NO-GO:** менять режим только здесь повторяет A1-477/478/479.
2. **MediaItem/Period/source:** `ExitCallsiteWitness` уже содержит read-only issuer-pinned private-field targets (`PrivateNativeCurrentMediaItemTarget`, `PrivateNativeActivePeriodTarget`, Timeline Period UID), и часть точных source/period identity gates. `NativeRendererStreamEvidence` документирует, что pre-prepare и weak selected source не равны доказательству текущего decoder. Runtime `2010` имел `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT` и `WEAK_LOST`. Статический generator `a1_private_current_mediaitem_source_target.py` удостоверяет типы/shape, но не полный selected track+edition → active source → opened bytes join. **NO-GO:** без доказательства конкретного current Period нельзя перезаписать `MediaSource` или выбрать другой источник.
3. **DataSource/open/read:** `ExitCallsiteWitness` вызывает `MODE_TRANSITION_READ_WITNESS.exactSelectedSource` только после отдельных setter/factory gates и `opened` после успешного `RetryingBalancingDataSource.if(UC2)`. `ModeTransitionSourceReadWitness` хранит weak Java source, setterGeneration и хеш успешного patched URL; positive read доказывает чтение байтов **этого DataSource**, но нет надёжной связки с publisher Track ID+edition и selected decoder. `KIND_UNKNOWN` означает **неизвестно**, НЕ `ORIGINAL`. **NO-GO:** глобальный Cipher/DataSource rewrite, снятие strict identity gates.
4. **Persistent cache/DataSpec:** `a1_private_uc2_dataspec_position_contract.py` закрепляет signed original `UC2` offset/length shape, но не доказывает mode-scoped vendor cache key для текущего `DataSpec` на телефоне. Из A1-479 невозможно отличить stale disk cache от повторного vendor source/queue reference. **NO-GO:** нельзя очищать vendor cache целиком или угадывать обфусцированное поле ключа, даже если restart даёт новый pid.
5. **Альтернативы в том же плеере:** (а) ранний restart/owner bootstrap уже акустически отвергнут; (б) DTO-only restore без exact current source уже отвергнут; (в) next-track/prewarm/timeout не корректирует cache/source join; (г) retained source/period с проверкой строгости допускает read-only наблюдение, но его **write ABI не удостоверен**; (д) отдельный плеер/VPN запрещён владельцем и не рассматривается.

## Дополнительная проверка первичного HONOR 50 файла

Повторно прочитан оригинальный `CELIKOM-A1-Diagnostics-1797708484878.txt` (вместо косвенного пересказа). Строгий выбранный join действительно не готов: у «2010»-направленной `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT` стоят `CURRENT_GATE=MODE0_FIRST_OPEN_SELECTED_CHILD_LATE_DATASOURCE_EXACT_FACTORY_NO_ISSUER_EDITION`, `PUBLISHER_PERIOD_GATE=MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`, `PUBLISHER_ITEM_GATE=MODE0_EARLY_ITEM_EXACT_CHILD_REF_NO_ISSUER_EDITION`, `ARM_GATE=DEFERRED_ADMISSION_REJECTED`, `OUTCOME=ORIGINAL_OPEN_RETURNED`. Событие является диагностикой session probe; нельзя автоматически считать его истинным выбранным Track ID «2010» без точного числового join. Файл также содержит `MAINLINE_DIAGNOSTIC_SESSION_GAP TAIL_DROPPED_BYTES_25676_EVENTS_178`, поэтому отсутствующие события не доказывают отсутствие открытия.

Именно отсутствие удостоверенной issuer edition и несовпадение UID являются техническим блокером **write** на этом месте; нельзя снять проверку ради одного удачного лога.

## Следующий исполнимый этап (без переустановки и без бесполезной APK)

1. **Статическое issuer-signed proof в приватном CI:** из закреплённого XAPK проследить конкретный `FileInfo` request/result и его builder `DataSpec`, определить точное поле `DataSpec.key` и vendor cache `CacheKeyFactory` только при строгом доказательстве method/field CFG + expected semantics. Отдельно удостоверить точный `selected Track/edition/Period UID → MediaSource instance` без случайного prefetch. Старые read-only generator targets уже дают отправную точку.
2. **Нужно получить реальную доказательную связку для одного обычного трека и «2010»:** publisher Track ID/edition, queue selected item, Period UID, DataSource/open/read, анонимизированный fingerprint URI/cache key, signed grant, поколение Start/Stop. Никаких логов с токенами/URL/сырыми байтами. События ограничить durable mode-boundary журналом и однозначно различать current и prefetched.
3. **Только когда (1) и (2) доказаны**, подменять mode-specific original/CELIKOM source либо cache identity в текущем единственном Яндекс-плеере до первого read; fail closed при отсутствующей связи и при stale generation; разработать регрессии Stop→Start и Start→Stop, первые песни и «2010».
4. Выпускать только **одну** private, owner-signed `UPDATE_EXISTING` APK при доказанной корректности двух кнопок **вместе** и полном сохранении GOLDEN/данных. Компиляция/CI не равно HONOR 50 audio GO. Не создавать диагностическую APK только ради фиксации уже известной акустической проблемы.

## Сохранение и возврат

**Кода для Stop/Start не меняли**; установленное приложение не трогали. Для возврата к точному установленному источнику `d46c52eb596ace7f8b0ddcede789cf4580443a0a`; GOLDEN `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`. Любая будущая восстановительная APK должна иметь совместимый owner signer и **монотонно растущий** versionCode для update, никакого uninstall, clear data или unsupported downgrade. Android UI исправления в ветке до APK считаются не принятыми на телефоне.

Постоянный журнал: [CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md).
