# CELIKOM Android A1 — актуальная передача работы (2026-12-08)

**Это прямое продолжение. Не начинай проект заново, не меняй архитектуру и не пересобирай старые гипотезы.**

## Обязательно прочитать

1. **Сначала** `A1-303-ISSUER-PRODUCER-BOUNDARY-COMPETITOR-RESULT-AND-SEALED-FILE-GATE-20261208.md` — последний bounded результат, competitor comparison и исправленный SEALED_MP3_READY gate.
2. `A1-302-MEDIAITEM-CURRENT-IDENTITY-OWNER-WORKER-AND-NAV45-RESULT-20261208.md` — точная MediaItem identity и worker path.
3. `A1-301-LIVE-MODE0-DEFERRED-FACTORY-RETURN-SOURCE-AND-CI-GATE-20261208.md` — как live Child-return/Factory был подключён; исторический checkpoint.
4. `A1-300-DEFERRED-120-FACTORY-FIXTURE-LIVE-HOOK-HANDOFF-20261208.md` — историческая исходная fixture-задача; его утверждение, что live hook ещё не подключён, устарело.
5. `A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — обязательный способ работы с системными дефектами и ChromaSync.
6. A1-294, A1-295, A1-296, A1-297 и A1-298.
7. `A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`.
8. `A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md` и `A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md`.

## Репозиторий и точка сохранения

- GitHub: `manufact-test/nomusic`.
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Последний проверенный branch HEAD перед этой синхронизацией NEXT-CHAT: `1c4bb332b0b5a71a25b843943ffcc74c5be87a8f`. Между пользовательским HEAD `8185a1f6` и ним добавлены bounded private audits, SEALED_MP3_READY admission guard и актуальные handoff-документы; не откатывать эти коммиты.
- A1-303 — текущий bounded checkpoint по publisher producer/competitor и SEALED_MP3_READY. **Всегда получай текущий live branch HEAD перед изменениями; не откатывай code/docs commits и не считай старый code HEAD текущим branch HEAD.**

## Что реально сделано

- Live signed #120 mode-0 Child hook больше не вызывает старый четырёх-null coordinator. Он проходит через `Native120LiveChildFactory120.prepare(...)` и возвращает rebuilt Child только если исходный Child/Factory, invocation-scoped proof, exact setter tuple и generation проходят проверки. При любом сомнении — ORIGINAL.
- `DeferredBinding` связан с точным Child Of6, Track, Album, Source и generation.
- Добавлен строгий join: **Child Of6 == текущий Timeline MediaItem == MediaItem исходного Source**, плюс исходный setter generation, PeriodID UID и обе integer-компоненты, тот же live SLOT_B holder. Timeline перечитывается после первого сравнения, чтобы поймать Next/изменение во время проверки.
- Signed same-call Child proof обязан ссылаться на тот же `derivedOf6`, который пришёл в live hook.
- Worker-путь получения owner-approved MP3 теперь закодирован через существующий `NativeOwnerControlPlane` network executor и `Native120OwnerApprovedFileStore`. Он проверяет grant, owner session, generation, точный Child/Factory и current MediaItem. Это **не означает**, что worker уже отработал или файл реально запечатан.
- Узкий подписанный аудит Of6 + шести непосредственных object types не нашёл semantic AlbumId/editionId/duration: 0 semantic annotations, 0 direct getter candidates, 0 named candidates, 0 Bundle key accesses. Это отрицательный результат только для Of6 и его одного hop, не доказательство отсутствия метаданных во всём приложении.

Подробности и commits — в A1-302 и A1-303.

## CI и фактический статус продукта

Последний полный JVM + Native ARM13 run [#48024762380](https://github.com/manufact-test/nomusic/actions/runs/48024762380), audit SHA `7d84a91e`:

- JVM job — SUCCESS; в том числе `test_sealed_mp3_ready_is_hard_precondition_before_offer` — PASS.
- Native Android 13 ARM job — SUCCESS; 75-second publisher-first/clone-second read-only test завершился.
- Его точный verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `stage_a=NO_GO`; `stage_b_current_player_album_edition_attested=false`; `acoustic_product_proven=false`.
- Owner handset не трогали; инструкции владельцу и private APK draft/export были SKIPPED. Никакого BETA109 и APK для владельца нет.

**Главный блокер:** в проверенном live hook/owner-control пути не найден production caller, который передаёт в `NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration(...)` независимый publisher-certified original `TrackId + AlbumId + editionId + duration`. Поэтому valid `CertifiedPublisherSource` receipt не возникает, `Selected` не подтверждён, worker не имеет доказанной текущей выдачи файла. Успешная сборка/ARM13 проверка не доказывает аудио.

Последний факт с настоящего телефона остаётся прежним: **BETA108 / HONOR 50 — audible FAIL**, играет оригинал, `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`; 29 379 producer reads не были чтением выбранного Renderer.

## Следующая конкретная задача

A1-299 competitor-led loop выполнен для оставшегося issuer-producer blocker: ChromaSync имеет эквивалент queue/file identity role, но `NO_EQUIVALENT_FOUND` для Yandex publisher-semantic receipt. Не повторять competitor sweep.

Найти и подключить **реальный publisher-origin producer** для `onCertifiedOriginalSourceWithDuration`, который доказывает оригинальные TrackId, semantic AlbumId, editionId и original duration на тех же исходных Track/Album/Source/generation.

Начинай с уже изученных #120 original Track/Album setter, source и request-provenance callsites. Задавай один точный вопрос за проход. Не выводи идентификаторы из title, URI, server grant, local queue, Child/Of6 layout или ChromaSync. NAV45 уже ограничил область: в самом Of6 и его непосредственном графе эти поля не найдены.

**SEALED_MP3_READY review item закрыт:** `NativeOwnerControlPlane` теперь делает `if(!sealedFileReady)return;` до `offerAuthenticatedApprovedAudio(...)`; отдельный static regression test проверяет этот порядок. CI #48024762380 прошёл. При этом `SOURCE_FIRST_BATCH_READ_ONLY=true` остаётся включённым, а сам факт наличия gate не доказывает, что worker реально запечатал файл для текущего source. Подробности — A1-303.

После подключения receipt последовательно доказать:
1. receipt получен от оригинального publisher и до sealing original Period prepare;
2. receipt пересекается с тем же текущим PeriodID/SLOT_B и exact Child Of6/Timeline/Source MediaItem;
3. owner worker получает единственный актуальный LiveSelection до first-open и реально запечатывает MP3 через существующий file store;
4. установленная Factory доходит до DataSource и локальных байтов с корректными DataSpec/range/listener/seek/EOF/close и полным ORIGINAL fallback на Next/ошибке;
5. тот же Period/SampleStream доходит до исходного Renderer/decoder; только фактическое прослушивание владельцем подтверждает аудиоподмену.

Для системной ошибки сразу используй адресное сравнение с соответствующей ролью ChromaSync по A1-299. Не более 1–2 содержательных попыток без конкурента. Никаких общих DEX sweeps и бесконечных отчётов.

## Жёсткие ограничения

- Один оригинальный Yandex #120/HOST0; существующая class-backed цепочка Child → Factory → DataSource.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` до полного доказательства контракта.
- Сохранить owner signer и `UPDATE_EXISTING`.
- Не переходить на PCM/AudioTrack, второй player/decoder, signature/auth/DRM/Play Protect обходы.
- Не создавать BETA109, не собирать и не отдавать owner APK до реального issuer receipt + sealed file + selected original Renderer proof.
- Не трогать Windows, `main`, backend, оплату и Chrome Store.
- Не запрашивать у владельца повторное прослушивание, пока live route не доказан.

**Продолжай работу с текущего live HEAD. Не начинай заново и не объявляй NO-GO решённым из-за зелёного CI.**
