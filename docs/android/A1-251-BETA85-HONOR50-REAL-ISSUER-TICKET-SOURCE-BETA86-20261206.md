# CELIKOM Android A1 №251 — BETA85 HONOR 50: exact target renderer OK, issuer ticket is not yet selected-source proof; BETA86

**Дата:** 06.12.2026. **Продолжение:** №204 + №229, №248 competitor comparison CLOSED, №249 source-identity code correction, №250 BETA85 APK handoff. **Не новый план**.

## Реальная диагностика владельца

Owner лично установил BETA85, выслал **полный** `CELIKOM-A1-Diagnostics-1796552073251.txt` (2405 строк, 189844 байт). TXT **НЕ** добавлять в Git и не разглашать данные пользователя. В начале файла присутствуют остатки истории BETA84 и `LOG_TRIMMED`; основной активный `MAIN` и export — `NAV_V85_Y2025_ISSUER_TRACKID_EXACT_SOURCE_READONLY` / `A1_BETA85_ISSUER_TRACKID_EXACT_SOURCE_READONLY_20261206`. Для продукта учитывать **только текущий BETA85**, а не смешивать процессы.

**Реальный прогресс:**
- `ISSUER_VALUE_OTHER_NUMERIC=FEW`; `ISSUER_ASYNC_ID_OBSERVED=FEW`; `ISSUER_ASYNC_CREATOR_BOUND=ONE`; `ISSUER_ASYNC_CREATOR_STALE=NONE`. Значит утраченные исходные publisher ticket уже сохраняются и хотя бы один сошёлся с оригинальным creator key; НО глобальный счётчик может относиться к соседнему FileInfo/prefetch, не текущему Source.
- **Текущий target «Как в 2010-м»: `SESSION_1_S01_FILEINFO` ... `SESSION_1_S08_RENDERER` все `SAME_SELECTION`**, `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`, `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`, `SOURCE_FIRST_OPEN_DESCRIPTOR_CHILD/FACTORY= SAME_REF`, `NESTED_FACTORY_BIRTH=EXACT_BIRTH`, `NESTED_FACTORY_OPEN=SAME_REF`. Это отдельное read-only доказательство выбранного original source и рендерера, **не подмена байтов**.
- `DIRECT_LO96_TARGET_STREAM_NON_EOS=FEW`, `ENGINE_AUDIO_TYPE1_STATE2_BUFFER_NON_EOS=MANY`, `LIVE_QUEUE_SLOT_B_TYPE1_STATE2_READ_MATCH=MANY`: реальные audio-read callbacks наблюдались и не-EOS допуск в исходном плеере теперь есть; байты остались оригинальными.
- `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`, а **не** `ISSUER_ASYNC` / `ISSUER_SCOPED`; `SESSION_1_WARM_AT_PREPARE=PENDING`. Поэтому не доказано, что наблюдаемый real publisher API ID есть именно для этой проигрываемой Song/Source и что подписанный owner файл был готов **до** prepare.
- `OWNER_RESOLVE_APPROVED=ONE`, `OWNER_SIGNED_GRANT_VALID=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, `SIGNED_MPEG_READY=ONE`; **но** `GRANT_ADMITTED`, `DECISION_ALTERNATE`, `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ` — `NONE` и `SOURCE_FIRST=NOT_CONNECTED`. Ничего не утверждать о слышимой альтернативе.
- `FIRST_OPEN_DEFERRED_ARM_CALLED=ONE`, `FIRST_OPEN_DEFERRED_ARM_REJECTED=ONE`, но `DEFERRED_ARM_ENTER=NONE`: это ожидаемо при жёстком `SOURCE_FIRST_BATCH_READ_ONLY=true`; нельзя интерпретировать как ошибку маршрута, не зайдя в него.
- `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY` и `MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE` остаются **раздельными** оригинальными identity-пробелами. DataSource может быть создан factory после MediaPeriod.prepare — существующий `NativeDeferredExoArmTest` именно этот безопасный шаблон покрывает. Не придумывать, что отсутствие DataSource на prepare само по себе запрещает deferred Factory→open.

## Исправление для BETA86 — источник, а не глобальный ticket

На рабочей ветке исправлены `NativeSourceBatchTrace` и `StageBAudioEvidence`:
1. `confirmExactIssuerForCurrentOriginalSource(wrapper,track,album,source,issuerId)` принимает ticket **только** если это последний успешный original setter epoch, сохранённый `originalPublisherId` точно равен подписанному issuer `@Query(trackId)`, а ВСЕ четыре Java объекта wrapper/Track/реальный Album/Source совпадают **по ==**. `MIXED/UNKNOWN` никогда не повышаются.
2. После строгой original Track+Album creator связи и успешного issuer ticket `StageBAudioEvidence` обновляет **только read-only provenance текущего source**; в first-open callback повторяет сверку с текущим настоящим Source только после независимого подтверждения original Player source binding. Протухший/чужой creator не принимается.
3. Несовпадающий ID, иной Album/Source/Wrapper, отсутствие child-birth и переход Next — отрицательные regression tests. Текущий `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён; нет ALT, PCM, новых хуков, новых подписей, изменения backend/Windows/OTA/stable.
4. Это исправляет точность **атрибуции** нового publisher ticket. Пока BETA86 не протестирована на HONOR 50, не заявлять, что текущий target реально совпадает с issuer ticket.

**BETA86 exact source SHA:** `b6a573dd8e65cfb86c339288d8f54231ef5689cc`. Owner-only private export: [JVM+native CI #47637966595](https://github.com/manufact-test/nomusic/actions/runs/47637966595) **SUCCESS** (JVM и native ARM13). Реальный неопубликованный owner draft ID `471093785`: [draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-f7a7c3dfca59379a2fff), `draft=true`. Прямая APK [CELIKOM-A1-BETA86-HOST0-Y2025-HONOR50-20261206.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-f7a7c3dfca59379a2fff/CELIKOM-A1-BETA86-HOST0-Y2025-HONOR50-20261206.apk), **71778284 байт**, SHA256 `df90315da10ef7a99c6a106a315a95c2917bf7fc086af8b28529deee016ec01b`. Source SHA APK `b6a573dd8e65cfb86c339288d8f54231ef5689cc`. Обе CI jobs SUCCESS, акустическая ALT подмена **не** доказана.

## После owner BETA86 TXT

1. Если `SESSION_1_ID_PROVENANCE=ISSUER_ASYNC` и `S01–S08=SAME_SELECTION`, publisher ID связан с точным выбранным Source. Сразу идти к **независимым** `AlbumId` и `editionId` и гарантиям source-first (№204), не открывать новые общие исследования конкурента/DEX.
2. Если остаётся `ORIGINAL_CREATOR_KEY`, реальный ticket не засвидетельствован для **этого** source; не использовать issuer ticket других предзагрузок, title или неоригинальные ID. Установить первый конкретный разрыв с существующими событиями, без размножения диагностик.
3. Для настоящего owner audible ALT требуются все проверенные допуски и **реальные** alternate bytes на оригинальном Exo DataSource до первого open. Не выключать `READ_ONLY` «для демонстрации».
4. Сохранить #120/HOST0, оригинальную owner подпись и одну APK, план №204, существующий source-first и конкурента №248 закрытым.

