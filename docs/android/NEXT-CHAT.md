# CELIKOM Android A1 — актуальная передача работы (2026-12-08)

**Это прямое продолжение. Не начинай проект заново, не меняй архитектуру, не откатывай текущую ветку и не повторяй уже закрытые исследования.**

## 1. Обязательно прочитать

1. **Сначала** \`A1-304-TIMELINE-WINDOW-BOUNDED-METADATA-SOURCE-AUDIT-20261208.md\` — последний bounded signed audit Timeline Window, его точный отрицательный результат и CI.
2. \`A1-303-ISSUER-PRODUCER-BOUNDARY-COMPETITOR-RESULT-AND-SEALED-FILE-GATE-20261208.md\` — competitor-led результат, граница issuer producer и SEALED_MP3_READY gate.
3. \`A1-302-MEDIAITEM-CURRENT-IDENTITY-OWNER-WORKER-AND-NAV45-RESULT-20261208.md\`.
4. \`A1-301-LIVE-MODE0-DEFERRED-FACTORY-RETURN-SOURCE-AND-CI-GATE-20261208.md\`.
5. \`A1-300-DEFERRED-120-FACTORY-FIXTURE-LIVE-HOOK-HANDOFF-20261208.md\`.
6. \`A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md\` — обязательный способ работы с системными дефектами и ChromaSync.
7. A1-294, A1-295, A1-296, A1-297 и A1-298.
8. \`A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md\`.
9. \`A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md\` и \`A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md\`.

## 2. Репозиторий и точка сохранения

- GitHub: \`manufact-test/nomusic\`.
- Рабочая ветка: \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`.
- Последний code/test checkpoint: \`d2663e693309e675716b5840040e8f0007adc786\`.
- После него добавлены только документы A1-304, ссылка из A1-303 и этот NEXT-CHAT. **Перед любыми изменениями обязательно получи актуальный live branch HEAD.** Не откатывай последующие commits.

## 3. Что реально сделано

### Live Child / Factory / current identity

- Live signed #120 mode-0 Child hook проходит через \`Native120LiveChildFactory120.prepare(...)\`, а не старый четырёх-null coordinator. Rebuilt Child возвращается только при прохождении original Child/Factory, invocation-scoped proof, exact setter tuple и generation; при сомнении — ORIGINAL.
- \`DeferredBinding\` связан с точным Child Of6, Track, Album, Source и generation.
- Current-selection gate требует точное равенство **Child Of6 == текущий Timeline MediaItem == MediaItem исходного Source**, тот же PeriodID (UID + обе integer-компоненты), тот же live SLOT_B holder и тот же setter generation. Timeline перечитывается после первого сравнения, чтобы ловить Next/изменения.
- Worker повторно проверяет текущий MediaItem и generation. Это доказывает source-level gates, но не реальный worker/file/audio результат.

### Owner file worker и sealed-file gate

- Owner-approved download path подключён к существующему network executor и \`Native120OwnerApprovedFileStore\`; он проверяет grant, owner session, generation и точный current Child/Factory/MediaItem.
- \`NativeOwnerControlPlane\` теперь делает \`if(!sealedFileReady)return;\` до \`offerAuthenticatedApprovedAudio(...)\`. Статический regression проверяет порядок.
- Это не означает, что worker реально отработал или файл запечатан для текущего выбора. \`SOURCE_FIRST_BATCH_READ_ONLY=true\` остаётся включённым.

### Issuer producer — всё ещё главный блокер

Нет доказанного production caller, который передаёт в \`NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration(...)\` независимый publisher-certified original TrackId + semantic AlbumId + editionId + original duration на том же исходном Track/Album/Source/setter generation. Без receipt нет валидного Selected, доказанного sealed MP3 или аудиоподмены.

### Competitor comparison — закрыта для этого issuer вопроса

A1-299 применён к конкретному блокеру. ChromaSync подтверждает эквивалент queue/file-selection и Factory → DataSource → local-file reader. CELIKOM соответствующие роли уже имеет. Для отдельного Yandex publisher-semantic receipt результат **NO_EQUIVALENT_FOUND**: ChromaSync не удостоверяет Yandex AlbumId/editionId/original duration. Не повторяй этот competitor sweep.

### A1-304 — свежий результат Timeline Window

- Добавлен bounded private audit точного \`Tva$d\` Window и его concrete population overrides.
- Проверены 13 реализаций точного \`Tva.final(int, Tva$d, long): Tva$d\`, Window fields, один hop, semantic annotations/getters/Bundle keys, direct writes и Track/Album edges.
- Результат: **NO_EXPLICIT_SEMANTIC_ID_OR_DURATION_IN_EXACT_TIMELINE_WINDOW_PATH**. 32 Window fields, один directly held object type; 0 semantic annotations, 0 named identity candidates, 0 direct semantic getters, 0 Bundle key accesses, 0 Track/Album call edges. Числовые поля не трактовать как duration.
- Dedicated signed CI [#48045676686](https://github.com/manufact-test/nomusic/actions/runs/48045676686) — **SUCCESS**, все 8 synthetic tests PASS, точный signed XAPK проверен, scan PASS, временный файл удалён.
- Companion issuer workflow [#48045677275](https://github.com/manufact-test/nomusic/actions/runs/48045677275) выполнил Timeline scan успешно, но позже упал на отдельном существующем synthetic AlbumId CFG assertion: \`test_a1_albumid_cfg_formal_provenance.py:118\`, \`direct_diag["origin_categories"]\`. Не смешивай эту старую fixture/regression проблему с успешным Timeline audit.

Подробности и sanitized JSON — в A1-304. Не повторять Window scan и не расширять его в общий DEX sweep.

## 4. Следующая конкретная задача

Продолжить поиск **только реального publisher-origin producer** для semantic AlbumId + editionId + original duration, связанного с тем же оригинальным Track/Album/Source/setter generation и существующим publisher TrackId.

Начинай с уже изученных оригинальных #120 Track/Album setter, source и request-provenance callsites. Перед новой проверкой сформулируй один конкретный вопрос и точный callsite/контракт, который должен на него ответить. Не обходи уже закрытые области: Of6 + one-hop (A1-302), exact request context, known Track/Album duration roles, FileInfo/DownloadInfo DTOs (A1-303), exact Timeline Window (A1-304).

Не выводи identity/duration из title, URI, server grant, local queue, Child/Of6 layout, arbitrary numeric field или ChromaSync. Если concrete publisher source не подтверждён, сохраняй ORIGINAL и фиксируй точный no-go. Не делай общий DEX census и не производи больше 1–2 содержательных own-only попыток без competitor comparison для системного дефекта.

После получения реального receipt доказывать последовательно:
1. receipt выдан оригинальным publisher до sealing original Period prepare;
2. receipt относится к тому же current PeriodID/SLOT_B и exact Child Of6/Timeline/Source MediaItem;
3. authenticated owner worker получает единственный актуальный LiveSelection до first-open и реально запечатывает MP3;
4. установленная Factory доходит до DataSource и локальных байтов с точным DataSpec/range/listener/seek/EOF/close и полным ORIGINAL fallback на Next/ошибке;
5. тот же Period/SampleStream доходит до исходного Renderer/decoder; только прослушивание владельцем подтверждает аудиоподмену.

## 5. CI и фактический статус продукта

- Последний полноценный JVM + Native ARM13 run, зафиксированный A1-303: [#48024762380](https://github.com/manufact-test/nomusic/actions/runs/48024762380) — оба job SUCCESS, но verdict \`METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO\`; \`stage_a=NO_GO\`, \`stage_b_current_player_album_edition_attested=false\`, \`acoustic_product_proven=false\`.
- Последний owner-device факт: **BETA108 / HONOR 50 — audible FAIL**; играет оригинал, \`SOURCE_FIRST=NOT_CONNECTED\`, \`S08_RENDERER=MISSING\`. 29 379 producer reads не были чтением выбранного Renderer.
- Owner handset не трогали после этого. BETA109 и owner APK нет.

Успешные source/static/native проверки не означают, что музыка реально подменяется.

## 6. Жёсткие ограничения

- Один оригинальный Yandex #120/HOST0 player; существующая class-backed цепочка Child → Factory → DataSource.
- \`SOURCE_FIRST_BATCH_READ_ONLY=true\` до полного доказательства контракта.
- Сохранить owner signer и \`UPDATE_EXISTING\`.
- Не переходить на PCM/AudioTrack, второй player/decoder, signature/auth/DRM/Play Protect обходы.
- Не создавать BETA109, не собирать и не отдавать owner APK до реального issuer receipt + sealed file + selected original Renderer proof.
- Не запрашивать у владельца повторное прослушивание, пока live route не доказан.
- Не трогать Windows, \`main\`, backend, оплату и Chrome Store.

**Продолжай с актуального live HEAD. Не начинай заново, не объявляй NO-GO решённым из-за зелёного CI и не останавливайся на промежуточных отчётах.**
