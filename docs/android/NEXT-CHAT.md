# CELIKOM Android A1 — актуальная передача работы (2026-12-08)

**Это прямое продолжение. Не начинай проект заново, не меняй архитектуру и не пересобирай старые гипотезы.**

## Обязательно прочитать

1. **Сначала** `A1-302-MEDIAITEM-CURRENT-IDENTITY-OWNER-WORKER-AND-NAV45-RESULT-20261208.md` — актуальное состояние после последних правок и CI.
2. `A1-301-LIVE-MODE0-DEFERRED-FACTORY-RETURN-SOURCE-AND-CI-GATE-20261208.md` — как live Child-return/Factory был подключён; читать как предыдущий checkpoint, актуальные дополнения — в A1-302.
3. `A1-300-DEFERRED-120-FACTORY-FIXTURE-LIVE-HOOK-HANDOFF-20261208.md` — историческая исходная fixture-задача; его утверждение, что live hook ещё не подключён, уже устарело.
4. `A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — обязательный способ работы с системными дефектами и ChromaSync.
5. A1-294, A1-295, A1-296, A1-297 и A1-298.
6. `A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`.
7. `A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md` и `A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md`.

## Репозиторий и точка сохранения

- GitHub: `manufact-test/nomusic`.
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Последний подтверждённый **code HEAD до документационных коммитов**: `850468b2dfef1ba14b12e45df1b2ba4074c9460c`.
- После обновления handoff-документов ветка получила дополнительные docs-only коммиты. **Сначала получи текущий live branch HEAD и проверь его diff; не откатывай документационные коммиты и не считай старый code HEAD текущим branch HEAD.**

## Что реально сделано

- Live signed #120 mode-0 Child hook больше не вызывает старый четырёх-null coordinator. Он проходит через `Native120LiveChildFactory120.prepare(...)` и возвращает rebuilt Child только если исходный Child/Factory, invocation-scoped proof, exact setter tuple и generation проходят проверки. При любом сомнении — ORIGINAL.
- `DeferredBinding` связан с точным Child Of6, Track, Album, Source и generation.
- Добавлен строгий join: **Child Of6 == текущий Timeline MediaItem == MediaItem исходного Source**, плюс исходный setter generation, PeriodID UID и обе integer-компоненты, тот же live SLOT_B holder. Timeline перечитывается после первого сравнения, чтобы поймать Next/изменение во время проверки.
- Signed same-call Child proof обязан ссылаться на тот же `derivedOf6`, который пришёл в live hook.
- Worker-путь получения owner-approved MP3 теперь закодирован через существующий `NativeOwnerControlPlane` network executor и `Native120OwnerApprovedFileStore`. Он проверяет grant, owner session, generation, точный Child/Factory и current MediaItem. Это **не означает**, что worker уже отработал или файл реально запечатан.
- Узкий подписанный аудит Of6 + шести непосредственных object types не нашёл semantic AlbumId/editionId/duration: 0 semantic annotations, 0 direct getter candidates, 0 named candidates, 0 Bundle key accesses. Это отрицательный результат только для Of6 и его одного hop, не доказательство отсутствия метаданных во всём приложении.

Подробности и commits — в A1-302.

## CI и фактический статус продукта

[CI #48014691211](https://github.com/manufact-test/nomusic/actions/runs/48014691211), SHA `850468b2`:

- JVM job — SUCCESS; 4/4 новых static live-hook regression tests; `NativeRendererStreamEvidenceTest: PASS`.
- Native Android 13 ARM job — SUCCESS; 75-second publisher-first/clone-second read-only test завершился.
- Его точный verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `stage_a=NO_GO`; `stage_b_current_player_album_edition_attested=false`; `acoustic_product_proven=false`.
- Owner handset не трогали; инструкции владельцу и private APK draft/export были SKIPPED. Никакого BETA109 и APK для владельца нет.

**Главный блокер:** в проверенном live hook/owner-control пути не найден production caller, который передаёт в `NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration(...)` независимый publisher-certified original `TrackId + AlbumId + editionId + duration`. Поэтому valid `CertifiedPublisherSource` receipt не возникает, `Selected` не подтверждён, worker не имеет доказанной текущей выдачи файла. Успешная сборка/ARM13 проверка не доказывает аудио.

Последний факт с настоящего телефона остаётся прежним: **BETA108 / HONOR 50 — audible FAIL**, играет оригинал, `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`; 29 379 producer reads не были чтением выбранного Renderer.

## Следующая конкретная задача

Найти и подключить **реальный publisher-origin producer** для `onCertifiedOriginalSourceWithDuration`, который доказывает оригинальные TrackId, semantic AlbumId, editionId и original duration на тех же исходных Track/Album/Source/generation.

Начинай с уже изученных #120 original Track/Album setter, source и request-provenance callsites. Задавай один точный вопрос за проход. Не выводи идентификаторы из title, URI, server grant, local queue, Child/Of6 layout или ChromaSync. NAV45 уже ограничил область: в самом Of6 и его непосредственном графе эти поля не найдены.

Перед любым будущим изменением admission отдельно закрыть code-review item из A1-302: результат `materializeNative120OwnerApprovedFile(...)` сейчас не используется как precondition перед `offerAuthenticatedApprovedAudio(...)`; при действующем `SOURCE_FIRST_BATCH_READ_ONLY=true` admission остаётся закрыт, но после будущих изменений требовать `SEALED_MP3_READY` и тестировать отказ/late file.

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
