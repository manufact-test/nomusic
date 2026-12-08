# CELIKOM Android A1 — актуальная передача работы (2026-12-08)

**Это прямое продолжение. Не начинай проект заново, не меняй архитектуру, не откатывай текущую ветку и не повторяй уже закрытые исследования.**

## 1. Обязательно прочитать

1. **Сначала** `A1-308-EXACT-MEDIAPLAYER-URI-PRODUCER-NEGATIVE-RESULT-20261208.md` — exact URI producer и единственный известный direct caller проверены; доказанной связи с Track/Album и semantic identifiers нет.
2. `A1-307-EXACT-2025-MEDIAPLAYER-SETDATA-SOURCE-CALLSITE-AUDIT-20261208.md` — исходный exact signed MediaPlayer source/prepare/start callsite.
3. `A1-306-EXACT-PERIOD-BOUND-SELECTED-AND-TRACK-MODEL-CLOSURE-20261208.md` — exact Period/SLOT_B binding fix, regression и signed model findings.
3. `A1-304-TIMELINE-WINDOW-BOUNDED-METADATA-SOURCE-AUDIT-20261208.md` — bounded signed audit Timeline Window и его отрицательный результат.
4. `A1-303-ISSUER-PRODUCER-BOUNDARY-COMPETITOR-RESULT-AND-SEALED-FILE-GATE-20261208.md` — competitor-led результат, граница issuer producer и SEALED_MP3_READY gate.
5. `A1-302-MEDIAITEM-CURRENT-IDENTITY-OWNER-WORKER-AND-NAV45-RESULT-20261208.md`.
6. `A1-301-LIVE-MODE0-DEFERRED-FACTORY-RETURN-SOURCE-AND-CI-GATE-20261208.md`.
7. `A1-300-DEFERRED-120-FACTORY-FIXTURE-LIVE-HOOK-HANDOFF-20261208.md`.
8. `A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — обязательный способ работы с системными дефектами и ChromaSync.
9. A1-294, A1-295, A1-296, A1-297 и A1-298.
10. `A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`.
11. `A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md` и `A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md`.

## 2. Репозиторий и точка сохранения

- GitHub: `manufact-test/nomusic`.
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Последний подтверждённый code/test checkpoint: `86bfacc3d2f1cdf658a1a96501186a8f34b85f53` — A1-308 exact URI producer audit, 30 synthetic tests и signed workflow #48112461265 SUCCESS. Изменения только в read-only CI audit/tests; playback code/architecture не менялись.
- После code/test checkpoint создан A1-308 report и обновлён этот handoff. **Перед любыми изменениями обязательно получи актуальный live branch HEAD** (не считай code/test checkpoint текущим HEAD документации). Не откатывай последующие commits.
- Commit `e05910a4c8b98de2e82c2ebb110849c2686cea0a` исправил устаревшие synthetic AlbumId CFG ожидания receiver-origin categories; signed issuer CI [#48051455103](https://github.com/manufact-test/nomusic/actions/runs/48051455103) — SUCCESS.

## 3. Что реально сделано

### A1-308 — exact MediaPlayer Uri producer: bounded negative

- Изменены только \`android/native-yandex-hooklab/ci/a1_private_2025_audio_entrypoints.py\` и synthetic tests. Точный invoke-return-object, передающий значение в Uri slot единственного \`MediaPlayer.setDataSource(Context, Uri)\`, разрешён до одного конкретного producer method; его private имя/descriptor остались внутри CI.
- Producer declared return category: \`OTHER_OBJECT\` (не Uri); formal parameter categories: \`OTHER_OBJECT: 2\`. Ровно одно тело найдено и декодировано.
- В producer body: 0 прямых вызовов оригинального Track model, 0 Album model, 0 Track/Album field references, 0 whitelisted semantic identifier candidates.
- Проверен только известный direct incoming caller, из которого результат producer попадает в Uri argument. Его formal parameter category — \`OTHER_OBJECT: 1\`; в теле 0 прямых Track/Album calls, 0 Track/Album field references, 0 semantic identifier candidates.
- На точном producer invoke обнаружены два actual object arguments: один \`NEW_OTHER_OBJECT\`, второй \`FLOW_BOUNDARY_UNRESOLVED\`. Неопределённый origin не превращается в Track/Album evidence; он оставлен явно unresolved.
- Другие incoming callers не сканировались; рекурсивный обход и общий DEX sweep не выполнялись.
- Итоговый verdict: \`EXACT_URI_PRODUCER_AND_KNOWN_CALLER_NO_TRACK_ALBUM_SEMANTIC_LINK\`. Это bounded negative: доказанной связи с original Track/Album и semantic AlbumId/editionId/duration нет. Не утверждать, что неизвестный flow-origin математически исключает такую связь; данных для неё нет.
- CI [#48112461265](https://github.com/manufact-test/nomusic/actions/runs/48112461265) — **SUCCESS**, 30 synthetic tests PASS; exact pinned publisher input/signature verification PASS; 6 DEX, 254,355 decoded bodies, 0 undecoded; ephemeral cleanup PASS.
- \`publisher_semantic_receipt_proven=false\`, \`same_original_track_album_source_setter_generation_proven=false\`. Playback architecture, permissions, authorization, DRM, APK и owner device не затрагивались.

**A1-308 закрывает единственный разрешённый follow-up из A1-307.** Не переходить на другие MediaPlayer/MediaExtractor пути и не расширять аудит без нового конкретного publisher-origin основания. Сохранять ORIGINAL fallback и \`SOURCE_FIRST_BATCH_READ_ONLY=true\`.

### A1-307 — exact signed 2025 MediaPlayer source/prepare callsite

- Read-only audit: `android/native-yandex-hooklab/ci/a1_private_2025_audio_entrypoints.py` и synthetic tests. Точный pinned 2025.10.4 signed XAPK: 6 DEX, 16 verified splits; 254 355 code bodies decoded, 0 undecoded.
- CI [#48107967066](https://github.com/manufact-test/nomusic/actions/runs/48107967066) — **SUCCESS**, 27 synthetic tests PASS, signed input verification, scan и ephemeral cleanup PASS.
- Найден ровно один `MediaPlayer.setDataSource(Context, Uri)` callsite. Тот же метод вызывает `prepare` и `start` (также `reset`/`seekTo`). Receiver — instance-object field; Uri argument — `INVOKE_RETURN_OBJECT`; у caller один generic `OTHER_OBJECT` formal parameter и generic object return. В этом же методе нет прямого MediaCodec/AudioTrack API вызова.
- Это новый конкретный original-publisher API/callsite lead, но не доказательство, что он относится к выбранному музыкальному Track, исходному #120 player или текущему setter generation. URI producer пока неизвестен; semantic receipt не найден.
- MediaExtractor: 3 exact `setDataSource` callsites; один `MediaDataSource` создан напрямую, constructor принимает generic object, source class имеет generic object field и readAt/getSize bodies; прямых Track/Album model calls и semantic label candidates нет. Direct incoming caller count exact sink-configurator — 0.
- Media3/legacy ExoPlayer DataSource/Player references в этом signed build не найдены. API references MediaCodec/AudioTrack сами по себе не доказывают выбранный renderer или реальный playback.
- **Единственный следующий шаг:** проследить только invoke-return-object, который даёт Uri в этом одном MediaPlayer setter callsite; определить return/formal parameter categories и проверить только exact producer body на прямые Track/Album calls или явные whitelisted semantic annotations. При необходимости — максимум один direct incoming caller edge. Без рекурсивного обхода и общего DEX sweep. Полный результат и границы — A1-307.

### Live Child / Factory / current identity

- Live signed #120 mode-0 Child hook проходит через `Native120LiveChildFactory120.prepare(...)`, а не старый четырёх-null coordinator. Rebuilt Child возвращается только при прохождении original Child/Factory, invocation-scoped proof, exact setter tuple и generation; при сомнении — ORIGINAL.
- `DeferredBinding` связан с точным Child Of6, Track, Album, Source и generation.
- Current-selection gate требует точное равенство **Child Of6 == текущий Timeline MediaItem == MediaItem исходного Source**, тот же PeriodID (UID + обе integer-компоненты), тот же live SLOT_B holder и тот же setter generation. Timeline перечитывается после первого сравнения, чтобы ловить Next/изменения.
- Worker повторно проверяет текущий MediaItem и generation. Это доказывает source-level gates, но не реальный worker/file/audio результат.

### Owner file worker и sealed-file gate

- Owner-approved download path подключён к существующему network executor и `Native120OwnerApprovedFileStore`; он проверяет grant, owner session, generation и точный current Child/Factory/MediaItem.
- `NativeOwnerControlPlane` теперь делает `if(!sealedFileReady)return;` до `offerAuthenticatedApprovedAudio(...)`. Статический regression проверяет порядок.
- Это не означает, что worker реально отработал или файл запечатан для текущего выбора. `SOURCE_FIRST_BATCH_READ_ONLY=true` остаётся включённым.

### Issuer producer — всё ещё главный блокер

Нет доказанного production caller, который передаёт в `NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration(...)` независимый publisher-certified original TrackId + semantic AlbumId + editionId + original duration на том же исходном Track/Album/Source/setter generation. Без receipt нет валидного Selected, доказанного sealed MP3 или аудиоподмены.

### Competitor comparison — закрыта для этого issuer вопроса

A1-299 применён к конкретному блокеру. ChromaSync подтверждает эквивалент queue/file-selection и Factory → DataSource → local-file reader. CELIKOM соответствующие роли уже имеет. Для отдельного Yandex publisher-semantic receipt результат **NO_EQUIVALENT_FOUND**: ChromaSync не удостоверяет Yandex AlbumId/editionId/original duration. Не повторяй этот competitor sweep.

### A1-304 — свежий результат Timeline Window

- Добавлен bounded private audit точного `Tva$d` Window и его concrete population overrides.
- Проверены 13 реализаций точного `Tva.final(int, Tva$d, long): Tva$d`, Window fields, один hop, semantic annotations/getters/Bundle keys, direct writes и Track/Album edges.
- Результат: **NO_EXPLICIT_SEMANTIC_ID_OR_DURATION_IN_EXACT_TIMELINE_WINDOW_PATH**. 32 Window fields, один directly held object type; 0 semantic annotations, 0 named identity candidates, 0 direct semantic getters, 0 Bundle key accesses, 0 Track/Album call edges. Числовые поля не трактовать как duration.
- Dedicated signed CI [#48045676686](https://github.com/manufact-test/nomusic/actions/runs/48045676686) — **SUCCESS**, все 8 synthetic tests PASS, точный signed XAPK проверен, scan PASS, временный файл удалён.
- Companion issuer workflow [#48045677275](https://github.com/manufact-test/nomusic/actions/runs/48045677275) выполнил Timeline scan успешно, но позже упал на отдельном существующем synthetic AlbumId CFG assertion: `test_a1_albumid_cfg_formal_provenance.py:118`, `direct_diag["origin_categories"]`. Не смешивай эту старую fixture/regression проблему с успешным Timeline audit.

Подробности и sanitized JSON — в A1-304. Не повторять Window scan и не расширять его в общий DEX sweep.

### A1-306 — exact Period-bound Selected identity

- Найден конкретный разрыв: `CertifiedCurrentOriginalQueue` содержал точный Period и SLOT_B holder, но `Native120SourceFirstAdapter.Selected` сохранял только holder. Его `same()` мог повторно использовать прежний Selected при том же holder/item и другом Period.
- Selected теперь требует и хранит exact Period object; `same()` сравнивает его по reference identity. Live Child provider передаёт `q.period`.
- Owner network worker повторно получает CertifiedCurrentOriginalQueue, сверяет Selected.period/queueItem/editionObject с Period/holder/publisher receipt, проверяет MediaItem join и повторяет queue witness после него.
- Regression: тот же Track/Album/holder/Child/Factory/generation/IDs, но другой Period object → ORIGINAL.
- CI [#48067098834](https://github.com/manufact-test/nomusic/actions/runs/48067098834) — SUCCESS, exact ABI JVM 47 checks. CI [#48067451670](https://github.com/manufact-test/nomusic/actions/runs/48067451670) — SUCCESS on `bfe2459c`: class-backed JVM 31, staged Factory 37, range map 16, owner file store 47 checks; owned Android module compile SUCCESS.
- Это закрывает именно Period identity edge. Это не issuer receipt, не реальный worker/file результат и не аудиоподмена. Подробности — A1-306.

### A1-305 — bounded signed queue metadata candidate

- В [CI #48053967456](https://github.com/manufact-test/nomusic/actions/runs/48053967456) — **SUCCESS** на code SHA `9a7ebb729511de035063a594bf2fb8e91dfdfea2`.
- Шесть DEX exact signed #120 проверены только по allowlist identity labels. Найден ровно один class candidate с `playableId + albumIdOptional`; `durationMs` candidate есть отдельно; **editionId candidate отсутствует**.
- Ноль классов с полным `trackId + albumId + editionId + durationMs` или `playableId + albumIdOptional + editionId + durationMs`.
- Ноль direct field reads и type links из уже известных Track creator/continuation/flow/model, player source setter, descriptor builder/continuation, MediaSource, Child Factory/Item. Нет binding к current Source generation или selected Period.
- Это не production receipt. Не использовать queue pair или не связанный duration candidate; не добавлять queue hook. Аудит был статическим: live Ynison/OAuth/new token/additional permissions не использовались и не требовались.
- Подробности — A1-304 section 8. `SOURCE_FIRST_BATCH_READ_ONLY=true`, ORIGINAL fallback, продуктовый NO-GO.

### Latest signed Track/Album model candidate — negative

- Signed issuer CI [#48064001277](https://github.com/manufact-test/nomusic/actions/runs/48064001277) и companion [#48063955397](https://github.com/manufact-test/nomusic/actions/runs/48063955397) — SUCCESS.
- Track и Album model definitions найдены, но numeric field/getter candidates не имеют whitelisted semantic annotations/getter shapes для TrackId/AlbumId/editionId/original duration. AlbumId API CFG: 9 `CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED`, 1 `CFG_UNSUPPORTED_BOUNDARY`; edition/selected-source proof отсутствует. FileInfo/DownloadInfo DTO audit не нашёл identity annotation candidate beyond known TrackId route.
- Verdicts: `WHITELISTED_SIGNED_ACCESSOR_CANDIDATES_ONLY`, `NO_FILEINFO_IDENTITY_ANNOTATION_CANDIDATE`. Это не producer; не повторять этот scan и не выводить семантику из произвольных числовых полей.

## 4. Текущая граница и дальнейшее действие

Текущий exact object join теперь дополнительно удерживает сам Period: current MediaItem/SLOT_B → original Track/Album/Source → Child/Factory/Selected/DataSource проверяются в одном setter generation, а Selected не может пережить смену Period при том же holder/item.

На текущих доказательствах **по-прежнему нет concrete publisher-origin producer**, который передаёт semantic AlbumId + editionId + original duration для того же original Track/Album/Source/setter generation. Queue pair `playableId + albumIdOptional`, отдельный duration candidate и bare `versionId` не связаны с этими source roles; Track/Album model/API/DTO pass также не дал receipt. A1-308 проследил exact URI producer из A1-307 и его известный direct caller: declared return/formal parameters — generic object categories, прямых Track/Album calls/fields или semantic identifiers нет; один actual argument origin остаётся unresolved. Доказанного publisher semantic link не найдено.

Закрытые области:
- Of6 + one-hop metadata (A1-302);
- exact source request context, known Track/Album duration roles, FileInfo/DownloadInfo DTOs (A1-303);
- exact signed Timeline Window `Tva$d`, its one-hop and all 13 exact concrete population implementations (A1-304);
- signed queue metadata allowlist scan (A1-305): one `playableId + albumIdOptional` class, no editionId, no complete tuple, no direct source-role reads/type links;
- signed AlbumId API provenance (A1-297): 9 paths remain `CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED`, 1 `CFG_UNSUPPORTED_BOUNDARY`; direct other-object field is not source-bound; no independent edition candidate.

**Не продолжай соседние сканы и не придумывай producer.** Period/SLOT_B/MediaItem object join исправлен и проверен. Не повторяй закрытые Window, Of6, queue, Track/Album model, FileInfo/DownloadInfo и AlbumId CFG passes. A1-307 нашёл exact MediaPlayer source/prepare/start callsite; A1-308 проверил его URI producer и единственный известный direct caller, но не нашёл доказанной связи с original Track/Album или semantic identifiers. Этот bounded follow-up закрыт отрицательно. Не переходи на другие MediaPlayer/MediaExtractor пути, не ищи других callers, не делай общий DEX sweep и не расширяй область без нового конкретного publisher-origin основания. Не добавлять permissions, не создавать отдельный аккаунт, не экспортировать cookies/tokens/секреты и не менять авторизацию/защиты. Не выводи identity/duration из title, URI, server grant, local queue, Child/Of6 layout, arbitrary numeric field или ChromaSync.

До появления такого источника сохраняй ORIGINAL fallback, `SOURCE_FIRST_BATCH_READ_ONLY=true` и продуктовый NO-GO. Не используй trackId-only BETA, не создавай BETA109, не собирай owner APK и не проси повторное прослушивание.

После появления реального receipt продолжать строго по A1-204/A1-299: issuer receipt → exact PeriodID/SLOT_B/MediaItem join → sealed owner file → existing class-backed Factory/DataSource → same original Renderer → owner listening acceptance.

## 5. CI и фактический статус продукта

- Последний полноценный JVM + Native ARM13 run, зафиксированный A1-303: [#48024762380](https://github.com/manufact-test/nomusic/actions/runs/48024762380) — оба job SUCCESS, но verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `stage_a=NO_GO`, `stage_b_current_player_album_edition_attested=false`, `acoustic_product_proven=false`.
- Последние отдельные signed source/model audits: [#48053967456](https://github.com/manufact-test/nomusic/actions/runs/48053967456), [#48059540737](https://github.com/manufact-test/nomusic/actions/runs/48059540737), [#48064001277](https://github.com/manufact-test/nomusic/actions/runs/48064001277) — SUCCESS, но complete semantic receipt не найден.
- A1-307 exact signed 2025 MediaPlayer/MediaExtractor API callsite audit: [#48107967066](https://github.com/manufact-test/nomusic/actions/runs/48107967066) — SUCCESS, 27 synthetic tests PASS; найден один MediaPlayer Context+Uri setter с prepare/start в том же методе, но URI producer и semantic receipt не доказаны.
- A1-308 exact MediaPlayer URI producer follow-up: [#48112461265](https://github.com/manufact-test/nomusic/actions/runs/48112461265) — SUCCESS, 30 synthetic tests PASS; producer return `OTHER_OBJECT`, два generic object parameters; producer и known direct caller без прямых Track/Album или semantic identifier links; один actual argument origin unresolved. No receipt.
- Предыдущий synthetic CFG expectation repair: [#48051455103](https://github.com/manufact-test/nomusic/actions/runs/48051455103) — SUCCESS.
- Последний owner-device факт: **BETA108 / HONOR 50 — audible FAIL**; играет оригинал, `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`. 29 379 producer reads не были чтением выбранного Renderer.
- Owner handset не трогали после этого. BETA109 и owner APK нет.

Успешные source/static/native проверки не означают, что музыка реально подменяется.

## 6. Жёсткие ограничения

- Один оригинальный Yandex #120/HOST0 player; существующая class-backed цепочка Child → Factory → DataSource.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` до полного доказательства контракта.
- Сохранить owner signer и `UPDATE_EXISTING`.
- Не переходить на PCM/AudioTrack, второй player/decoder, signature/auth/DRM/Play Protect обходы.
- Не создавать BETA109, не собирать и не отдавать owner APK до реального issuer receipt + sealed file + selected original Renderer proof.
- Не запрашивать у владельца повторное прослушивание, пока live route не доказан.
- Не отправлять пользователю промежуточные отчёты/статусные сообщения; выполнять работу молча и сообщать только итог.
- Не трогать Windows, `main`, backend, оплату и Chrome Store.

**Продолжай с актуального live HEAD. Не начинай заново, не объявляй NO-GO решённым из-за зелёного CI и не останавливайся на промежуточных отчётах.**
