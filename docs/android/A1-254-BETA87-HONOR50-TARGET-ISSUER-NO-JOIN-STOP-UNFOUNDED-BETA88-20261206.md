# CELIKOM Android A1 №254 — реальная BETA87 на HONOR 50: чужой async issuer ticket НЕ доказал выбранный Source

**Дата:** 06.12.2026. **Продолжение:** №204 + №229 + реальный BETA86 результат №252 + BETA87 APK №253. Не новый план. **БЕЗ НОВОЙ APK по этому результату.**

## Полученный владельцем BETA87 diagnostic TXT

Файл владельца: `CELIKOM-A1-Diagnostics-1796555852996.txt` (2400 строк). **Приватный TXT в GitHub не загружать.** Начало содержит прежнюю ротацию `NAV_V86`, не смешивать её с актуальным экспортом **MAIN**: строки 815–1639, `DIAGNOSTIC_BUILD=NAV_V87_Y2025_ISSUER_LATE_CURRENT_SOURCE_READONLY` и `DIAGNOSTIC_BETA_BUILD=A1_BETA87_ISSUER_LATE_CURRENT_SOURCE_READONLY_20261206`. Паспортные секции идут после строки 1641 и не доказывают MAIN audio.

**Источник/плеер по-прежнему доказаны без ALTERNATE:** 
- `TARGET_2010=ONE_SESSION`; `SESSION_1_S01_FILEINFO` ... `S08_RENDERER=SAME_SELECTION`; `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`; `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`.
- `SESSION_1_SOURCE_CHILD_LINK_ALBUM=SAME_REF`, `SOURCE_CHILD_SETTER_ALBUM_BRIDGE=EXACT_SUCCESSFUL_SETTER_ALBUM`, `SOURCE_FIRST_OPEN_DESCRIPTOR_CHILD/FACTORY=SAME_REF`, `SOURCE_NESTED_FACTORY_BIRTH=EXACT_BIRTH`, `SOURCE_NESTED_FACTORY_OPEN=SAME_REF`.
- `DIRECT_LO96_TARGET_STREAM_NON_EOS=FEW`; `EXO_OPEN_OK/EXO_READ_POSITIVE=MANY` **оригинального** звука.
- `SESSION_1_WARM_AT_PREPARE=MPEG_READY`; `OWNER_RESOLVE_APPROVED=ONE`, `OWNER_SIGNED_GRANT_VALID=ONE`, `SIGNED_AUDIO_READY=ONE`.
- **Подмена не включена:** `GRANT_ADMITTED/DECISION_ALTERNATE/DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE`, `A1_SOURCE_BATCH SOURCE_FIRST=NOT_CONNECTED`, `SOURCE_BATCH_READ_ONLY=ONE`, `DEFERRED_ARM_ENTER=NONE`.

**Ключевая разница issuer:**
- `ISSUER_VALUE_OTHER_NUMERIC=FEW`, `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`, `ISSUER_VALUE_SCOPE_ABSENT=FEW`, `ISSUER_ASYNC_ID_OBSERVED=FEW`.
- `ISSUER_ASYNC_CREATOR_BOUND=ONE` (глобальный счётчик), `ISSUER_ASYNC_CREATOR_STALE=NONE`.
- **Но для выбранной песни** `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`, **НЕ** `ISSUER_ASYNC`.

**Вывод по одному строгому доказательству:** asynс publisher API callback вернул какой-то числовой `trackId` и сопоставился с каким-то оригинальным creator key; диагностикой **не доказано** сопоставление его с **текущим selected target**. Подтверждённый source/current Track от original tCa — другой критерий. В API callback для **allowlisted target** за этот запуск нет ни одной отмеченной записи. Это согласуется с соседним prefetch/другой версией/кешированным target, но **не доказывает конкретную причину**. Не повышать selected `ID_PROVENANCE` на основании глобального `ONE`.

## Точечная сверка существующего кода, без ещё одного эксперимента

Проверен текущий `StageBAudioEvidence.onPublisherAnnotatedTrackId` и `NativeSourceBatchTrace.confirmExactIssuerForCurrentOriginalSource`. Исправление BETA87 уже пытается сверить асинхронный ticket на callback и при first-open, но повышение selected provenance требует exact **той же** хранимой signed original `trackId` + current successful setter epoch + тот же wrapper/Track/Album Java instance/Player Source и original child. По результату BETA87 **строгое подтверждение не произошло**, и это **правильное fail-closed поведение**, а не основание выключить проверку. Java synthetic тесты разных ID, Next, stale tickets в №252 уже есть; повторять их в новой телефонной BETA ради ещё одного счётчика не нужно.

Предыдущие signed original #120 проверки №218/№221/№222 отдельно показали: `Album.if():String` сам по себе **не** доказан publisher albumId, и 10 аннотированных API albumId callsites **не** имеют подтверждённого direct-производителя из current Album; issuer editionId тем более не подтверждён. Не приписывать реальному Java Album object publisher AlbumId и не использовать backend BETA_ALBUM/BETA_EDITION как реальные издательские метаданные.

## Дальше только №204, без тупика диагностики

1. **Не собирать BETA88 только ради повторного issuer-ticket-counter**: BETA87 уже показала `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE` и выбранный `ORIGINAL_CREATOR_KEY`. Не считать `ISSUER_ASYNC_CREATOR_BOUND=ONE` успехом выбранной песни.
2. Единственный реальный незакрытый publisher provenance: **оригинальный semantic TrackId/AlbumId/editionId у того же selected current PlaybackInfo/Timeline/SLOT_B + source generation**, полученный из независимо подтверждённого issuer origin, не из названия, чужого prefetch, wrapper token, не из произвольного numeric getter. Уже проверенные отрицательные гипотезы №218/221/222 не повторять. Если доказательства нет — `NO-GO` для ALT.
3. При наличии этого доказательства соединить его с уже живыми selected Child→Factory→nested DataSource (S01–S08 и текущий Source), затем допуск подписанного разрешённого файла и реальный alternate `open/read` у **исходного единственного декодера**, а после — проверки seek/Next/pause. Вся архитектура уже есть, не переписывать.
4. **Нельзя** снимать `SOURCE_FIRST_BATCH_READ_ONLY=true` ради видимого результата, подменять publisher Album/edition placeholders, использовать новый host, подписывать новым ключом, запускать конкурента/новый DEX sweep, менять `main`, Windows, backend, OTA, stable.
5. Если будет проверяемая точечная source-level коррекция на уже известном оригинальном callsite, делать её вместе с отрицательной регрессией и CI; **APK только при содержательном приближении к настоящей подмене**. Отсутствие действительного independent issuer album/edition остаётся блокером, а не поводом выдавать неподтверждённый продукт.

**Состояние:** BETA87 на HONOR 50 — оригинальный UI и playback/источник живые; signed local MPEG ready; publisher identity selected + alternate read remain **OPEN**. Код после BETA87 TXT не изменяли, новые APK/CI не запускали.
