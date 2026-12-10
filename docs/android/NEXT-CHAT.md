> **10.12.2026 — A1-337 CURRENT HANDOFF. Этот блок имеет приоритет над всеми историческими handoff ниже.**
> - Прочитать [A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md](A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md). Это текущая сквозная карта FileInfo/Cipher, Player controls, owner TXT и diagnostic export.
> - Repo: \`manufact-test/nomusic\`; branch: \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`. Latest code HEAD: \`0a224491214a62488dfa574de5495545c5d189ab\` (scanner/tests only; audio runtime unchanged). Owner-accepted audio baseline: \`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261\`.
> - Latest static-only signed #120 scan: [CI #48532659333 PASS](https://github.com/manufact-test/nomusic/actions/runs/48532659333). 16 signed splits, 6 DEX, 254,355 code bodies, 0 undecoded. Direct Player calls: Play/Resume 9, Pause 12; no direct Player Seek/Next/Previous. Four platform MediaSession.setCallback callsites; two platform TransportControls calls (one Play, one Pause). Bounded five-edge scan found no Player path from the platform callback bodies; the generic seekTo target has no corresponding body in its callsite DEX and no resolved path to Player. Static dispatch is not runtime proof.
> - Owner TXT уже доступен в Library/предыдущем контексте; не просить его повторно. SourceBatch содержит восемь SAME_SELECTION этапов до Renderer для TrackId-кандидата \`132465315\`; этот ID не подтверждён как песня «Как в 2010-м». Отдельная eligible FileInfo response не присоединилась к Stage B current source; Resolve NOT_FOUND, grant unavailable, DTO_PATCH=0. Не смешивать source batch и FileInfo response graphs.
> - Ручной PASS альбома 10–20 песен и controls остаётся принят. Не просить повторно проходить альбом.
> - MAINLINE-1 остаётся единственным рабочим путём. SOURCE_FIRST READ_ONLY/NOT_CONNECTED; PCM/alternate Exo не активировать. Три staged candidates всё ещё \`retire_proof=false\`.
> - Run #48532659333 был static-only: JVM build и native ARM13 jobs SKIPPED; APK не собирался/не экспортировался, owner device не трогался. Более ранний случайный полный pipeline #48526549633 описан в A1-337; не повторять. Неисправный dedicated workflow удалён.
> - **Следующий шаг:** статически исследовать queue/command dispatch и точный внешний target для \`seekTo\`; отдельно локализовать failed gate в \`reconcileLateIssuerForSelectedSource\`. APK не собирать. Audio path не менять. Cleanup не начинать, пока не доказаны зависимости. AdminPanel.php — только после карты и cleanup.
> - A1-335/A1-336 diagnostic detour не возвращать.
>
> ---

> ---

> **10.12.2026 — ГЛАВНЫЙ ПРИОРИТЕТ: ПОНЯТЬ МУЗЫКАЛЬНУЮ ЦЕПОЧКУ → ОЧИСТИТЬ КОД → ДОВЕСТИ АДМИНКУ.**
> - Единственный действующий регламент: [CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md). Он отменяет предыдущий ошибочный override «stop diagnostic detour / resume cleanup» и имеет приоритет над старыми планами APK в A1-326…A1-334.
> - Три цели и строгая последовательность: (1) полная карта фактического подключения к музыке и controls; (2) доказательная очистка runtime/diagnostics/tests/CI; (3) подключение существующей web-админки к подтверждённой архитектуре.
> - Репозиторий manufact-test/nomusic; ветка experiment/android-a1-metrica-init-state-observer-arm13-20261112. Последний проверенный HEAD до этих документационных правок: 7c481269a6d04a513251fcb79e426641069496c9. Последний code/revert checkpoint: 078e69b7db1e0d25c30a42ed8c45e07e41eca4bf. Всегда перепроверить live HEAD перед работой.
> - Owner manual PASS подборки примерно из 10–20 треков и controls остаётся принят. Не просить повторно проходить альбом.
> - A1-326 фиксирует ранее наблюдавшуюся FileInfo/Cipher цепочку. A1-334 фиксирует более поздний полный TXT, где конкретные FileInfo responses не присоединились к текущему source и DTO_PATCH=0. Это пробел атрибуции той сессии, а не опровержение ручного PASS.
> - SOURCE_FIRST остаётся READ_ONLY/NOT_CONNECTED; PCM/alternate Exo не являются текущим активным путём. Не включать их ради counters.
> - Три staged candidates NativePcmProbe, NativeProductionFactoryProxyGate, NativeSourceInstanceFence исключены из APK, но retire_proof=false; исходники/тесты пока сохранены. Не удалять без полной проверки source/reflection/entrypoint/tests/CI/DEX/runtime.
> - A1-335/A1-336 diagnostic detour откатан; не возвращать его код.
> - **Следующее действие:** не собирать APK и не удалять классы. Прочитать регламент, проверить live HEAD, построить сквозную карту FileInfo/Cipher, player controls и diagnostic/export path. Только затем решить, где реально нужны diagnostics.
>
> **10.12.2026 — A1-334: АКТУАЛЬНЫЙ HANDOFF. Этот блок имеет приоритет над A1-333 и всей историей ниже.**
> - Репозиторий: `manufact-test/nomusic`; ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
> - **Кодовый checkpoint APK:** `5fab5f452526fc87cad7980774c72f0aa4b1bd44`. **Workflow/export commit APK:** `5800b0e5b11dcec6544c20b40e3c698f3feedd78`. После него были только documentation commits A1-334/NEXT-CHAT; перед любыми изменениями обязательно проверить live branch HEAD. Owner-accepted audio baseline не менялся: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
> - Owner APK собран в [workflow #48507045232](https://github.com/manufact-test/nomusic/actions/runs/48507045232), тот же owner signer подтверждён, режим UPDATE_EXISTING. Владелец установил его и прислал `CELIKOM-A1-Diagnostics-1796893750901.txt`. Не просить этот TXT повторно.
> - Полный разбор: `docs/android/A1-334-MAINLINE-1-OWNER-CAPTURE-ANALYSIS-AND-NEXT-SAFE-DIAGNOSTIC-20261210.md`.
> - Экспорт полный: 750 событий, 0 dropped/truncated, 0 write failures, 0 missing/pending context.
> - **Главный вывод:** FileInfo responses совпали со своими request TrackId, но не присоединились к текущему выбранному source (`ORIGINAL_SOURCE_JOIN=NOT_JOINED`). В двух ответных поколениях resolver вернул NOT_FOUND; кеш не выдал grant; `DTO_PATCH=0`, FileInfo replacement не применён. Нельзя пока утверждать, что NOT_FOUND относится именно к «Как в 2010-м»: exact source↔FileInfo request join не доказан.
> - Источник «Как в 2010-м» отдельно наблюдался: `TARGET_2010=ONE_SESSION`, `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`. Но FileInfo response не связан с ним. В коде target ID `132465315` помечен как кандидат из MTS; подтвердить authoritative Yandex TrackId, не менять allowlist наугад.
> - Cipher/codec/AudioTrack наблюдались глобально, но без DTO patch все четыре generation summary остались PATCHED_NO и без per-track Cipher/Codec/AudioTrack. 5 marker Cipher init и 17,414 passthrough calls остались unbound с NO_RECENT_DTO_PATCH. Exact DTO→Cipher join всё ещё UNPROVEN; не называть это 17,414 ошибками.
> - Оригинальная цепочка target 2010 подтверждена: S02 constructor lineage PASS; S03 factory/S04 Child/S06 prepare/S07 DataSource open observed; dedicated S08 current Track+Album+Source chain PASS and guarded renderer callbacks FEW. Отдельный low-level `SOURCE_EVENT_S08_RENDERER=NONE` не означает отсутствия S08 — ориентироваться на dedicated chain PASS. Source-first остаётся read-only/not connected; ALT Exo open/read = 0; PCM trial IDLE; SEEK_NOT_VERIFIED. MediaSession callback actual calls = 0; это не доказывает, что пользователь не нажимал pause/seek.
> - CI DEX inventory: 7/7 required own classes present; `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence` отсутствуют в APK. Но `retire_proof=false`; исходники/тесты сохранены. Ничего дополнительно не удалять.
> - **Где остановились:** сначала статически связать FileInfo request ID с текущим target source и проверить реальный Yandex TrackId/каталог CELIKOM. `reconcileLateIssuerForSelectedSource` сейчас выдаёт слишком общий NOT_JOINED; если static-анализ не объяснит причину, добавить безопасный target-match + reason-coded join в один последний диагностический APK. Это будет второй и последний APK в цикле. Никаких изменений аудио, VPN, signer, данных приложения или публикации.
> - Обязательно прочитать A1-334, A1-333, A1-332, A1-331, A1-330 и этот NEXT-CHAT. Не повторять owner test и не просить уже полученный TXT.
>
> **10.12.2026 — A1-333: АКТУАЛЬНЫЙ HANDOFF. Этот блок имеет приоритет над всей историей ниже.**
> - Репозиторий: `manufact-test/nomusic`; ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
> - **Текущий source HEAD: `5fab5f452526fc87cad7980774c72f0aa4b1bd44`.** Предыдущие этапы: `cc3c14c76660f2fc471386f73f0b24798a376031` (staged exclusions) → `da4f17003ce307528d5f7ecde8982b28ded12a89` (документы) → текущий HEAD (исправления CI gates).
> - Последняя диагностика владельца: `CELIKOM-A1-Diagnostics-1796886522195.txt`, 2256 строк / 199460 bytes, основная сессия 686 событий, потерь/обрезки нет. **Не просить повторно присылать её** — она уже разобрана.
> - Полный анализ: `docs/android/A1-333-MAINLINE-1-OWNER-CAPTURE-ANALYSIS-AND-SAFE-APK-EXCLUSION-20261210.md`.
> - Три staged retirement candidates: `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence` исключены из Gradle sourceSet и JavaCompile. Их исходники и тесты намеренно сохранены с пометкой A1-333. **Физически ничего не удалено.** Следующий DEX inventory должен подтвердить отсутствие этих трёх классов в APK.
> - Не отключать `NativeHookEntry`, `NativeOwnerControlPlane`, `NativeTrackIdBetaPolicy`, FileInfo/Grant/DTO/Cipher/Codec/AudioTrack и смешанные source/renderer observers. `SOURCE_FIRST_BATCH_READ_ONLY=true`; аудиологика не менялась.
> - Первые проверки на промежуточном commit `cc3c14c` упали по двум причинам CI-кода: lookup inventory (`KeyError NativePcmProbe`) и устаревшая marker-строка в renderer JVM workflow. Обе причины исправлены в `5fab5f4`.
> - **Актуальный CI для `5fab5f4`:** [renderer JVM #48495543488 PASS](https://github.com/manufact-test/nomusic/actions/runs/48495543488); [MAINLINE-1 JVM/static #48495543471 PASS, ARM13 job ещё IN_PROGRESS](https://github.com/manufact-test/nomusic/actions/runs/48495543471); [#170 read-only compile #48495543475 build PASS; owner-update skipped](https://github.com/manufact-test/nomusic/actions/runs/48495543475). На момент сохранения ARM13 ещё выполнялся; #170 compile уже завершился PASS (owner-update skipped — APK не запрашивался). APK/подпись/DEX inventory/draft **не подтверждены**; не говорить, что APK готов или скачиваем.
> - **Где остановились:** ждём завершения этих трёх run. Затем проверить полный ARM13/native gate, owner signer, DEX inventory (все required classes есть, три staged candidates отсутствуют, #170-only G73 исключены), private draft asset и SHA256. Если любой gate fail — разобрать конкретный лог и исправить до выдачи APK.
> - Только после полного PASS — один private draft APK, тот же signer, in-place update на существующей установке HONOR 50 / Android 13. Не удалять приложение/данные, не менять VPN/сеть. После установки один короткий owner capture на известном треке: play → pause/resume → одна seek. Не проходить весь альбом.
> - Следующий чат начинает с проверки CI runs выше и live HEAD; не запускает новые диагностики, не делает новые APK параллельно, не меняет аудиоархитектуру и не просит повторять уже переданный TXT. Chrome Store / release / publication не затрагивать.
>
> **10.12.2026 execution checkpoint:** Single comprehensive owner diagnostic export is requested on **source commit** `c9cf53cc531cd7f7f4a1e360da35f31a6277e8c1`. [GitHub workflow #48416781371](https://github.com/manufact-test/nomusic/actions/runs/48416781371) **JVM PASS**, ARM13 job queued/in progress at observation time. No APK download/owner capture/acoustic PASS until full native gate, same owner signer and private draft asset verified. Before run, fixed two outdated postlogin fixture assertions and added all-test marker scan (PASS) to avoid serial test failures. Do not start another APK or delete code. Signed #120 six-DEX offline census had 1 same-method FileInfo+key occurrence, 11 same-method key+Cipher, **zero** FileInfo→Cipher within up to 3 intra-DEX hops; exact object join not proven. Working audio still MAINLINE-1 and unmodified.

> **Current CI checkpoint (2026-12-10):** Source `42fa716aaf6769a11b2cd6891d86dbac03cac3f3`, one requested owner draft export [#48415996568](https://github.com/manufact-test/nomusic/actions/runs/48415996568). Full JVM job **PASS**; native ARM13, signing and draft output **IN PROGRESS** as last checked. APK filename `CELIKOM-A1-MAINLINE-1-COMPREHENSIVE-AUDIT-HONOR50-20261210.apk`. Until verified CI success and draft asset exists, do not claim APK is downloadable. No audio code changes/deletions/owner capture. Exact object DTO→Cipher identity still not proven, temporal joins must not be presented as exact. One short owner capture after release, no full album/VPN changes. Older HEADs below are history.

> **Новый read-only DEX checkpoint, 2026-12-10:** HEAD исходников `86c87c87f8e4fecea4ad4d981ea43f845f432b86`. В `ci/a1_signed_120_cipher_callsite_audit.py` добавлен ограниченный офлайн-аудит подписанного #120 DEX (FileInfo fields → SecretKeySpec → Cipher callsites) и 3 синтетических теста; workflow запускает их без owner APK. [CI #48409264412](https://github.com/manufact-test/nomusic/actions/runs/48409264412): JVM PASS, ARM13/Dex verdict пока НЕ ПОДТВЕРЖДЕН. Отдельный более ранний [ARM13 #48408010713](https://github.com/manufact-test/nomusic/actions/runs/48408010713) FAILED на старте redroid: три раза `GUEST_EXITED_BEFORE_BOOT` (exit 129), приложение не устанавливалось; нельзя считать это регрессией аудио. Ни код воспроизведения, ни APK не менялись.

# CELIKOM Android A1 — NEXT CHAT

> **2026-12-10 current audit checkpoint**: latest changes recorded in `A1-332-MAINLINE-1-COMPREHENSIVE-READONLY-AUDIT-IMPLEMENTATION-20261210.md`; latest code `b7ed06975d4caace7386869495946e6a8bb03f89` before this documentation commit. 61 candidate compiled Java source classes (new read-only summary). A1-330/A1-331 are historic 60-class source census. JVM at #48414812398 PASS, ARM13 and packaged Dex remain to be verified. No owner APK export, deletion or audio changes yet. **Do not launch small APKs; one comprehensive owner capture only after gates.**


Продолжаем существующий проект. Не начинаем с нуля.

## Репозиторий и базовые точки

- GitHub: \`manufact-test/nomusic\`
- Ветка: \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`
- Owner-accepted audio checkpoint: \`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261\`
- Diagnostic APK build commit: \`1d5c645bb5ef68a93aef0a5d2bb014613862cb48\`
- Branch HEAD перед документационным handoff: \`bf4480e622e32c47132f794eaa6e1f4007dd1a22\`; текущие изменения после него — документационные.
- Diagnostic APK SHA-256: \`1926821f639e41758d5503fc006e03d5ab9bceaac8ce97e2c05deaad4ebafded\`
- Устройство владельца: HONOR 50 / Android 13.
- Единственная рабочая архитектура: MAINLINE-1 FileInfo/Cipher.

> **2026-12-10 — актуальный аудит:** Начат полный 60-class source/CI inventory. Сверить live HEAD с GitHub, не использовать устаревший HEAD в секции ниже как текущий. Изучить `A1-330-MAINLINE-1-RUNTIME-DEPENDENCY-INVENTORY-20261210.md` и `A1-331-MAINLINE-1-ALL-60-SOURCE-CLASS-TEST-CI-MATRIX-20261210.md`. Код FileInfo/Cipher и owner APK пока не менялись. JVM в CI #48408357030 PASS, ARM13 verdict отдельно. Новый static inventory найдёт 29+28+3=60 Java files, три orphan candidates ещё НЕ UNUSED_PROVEN. До создания единственной comprehensive APK выяснить точный object/callsite carrier DTO→Cipher и real playback-control route; не подменять отсутствие доказательств временной эвристикой.

## Обязательно прочитать

1. \`docs/android/A1-329-MAINLINE-1-SECOND-DIAGNOSTIC-CAPTURE-AND-BROAD-AUDIT-PLAN-20261209.md\` — текущий статус, разбор последнего TXT и новый порядок работы.
2. \`docs/android/A1-328-MAINLINE-1-DIAGNOSTIC-CAPTURE-ANALYSIS-AND-CORRELATION-FIX-20261209.md\` — исторический анализ первого capture.
3. \`docs/android/A1-326-OWNER-ALBUM-PASS-DIAGNOSTICS-AND-CODE-CLEANUP-HANDOFF-20261209.md\` — подтверждённый owner album PASS и ограничения.
4. \`docs/android/A1-327-MAINLINE-1-DIAGNOSTIC-APK-OWNER-CAPTURE-PENDING-20261209.md\` — историческая передача diagnostic APK.
5. \`docs/android/NEXT-CHAT.md\`.

## Последний owner diagnostic capture

Файл: \`CELIKOM-A1-Diagnostics-1796848891683.txt\`.

Файл полностью разобран. Экспорт: 869 main-session events, 0 dropped/truncated events, 0 write failures, 117 pre-context events buffered, 0 missing contexts.

Главное:
- 6 track generations, 3 успешных DTO patch, 3 поколения без grant.
- Три Cipher init получили \`AMBIGUOUS_PATCHED_TRACKS\`.
- Причина: \`FileInfoPlaybackCorrelation.bindCipher()\` использует единственный candidate в 30s окне. Три DTO patch перекрылись по времени.
- Получено 3 unbound Cipher objects и 14,514 повторных passthrough calls; это не 14,514 ошибок.
- Codec/AudioTrack глобально наблюдаются, но точной связи с тремя patch в этой сессии нет.
- Не расширять окно и не выбирать последний patch. Нужна точная identity correlation с fail-closed поведением.
- Старые PCM/Native Renderer/Stage B/Child→Factory механизмы в этой сборке read-only; альтернативный source/renderer не доказан.
- NativePcmProbe — сильный orphan candidate: production call site в runtime package не найден, остался класс и тест. Удалять только после финальной проверки ссылок.
- MediaSession callback methods зарегистрированы (13), но реальные control callback invocations в этом TXT не зафиксированы.
- Account/token/resolver и Push/Metrica hooks в основном отрабатывают; 9 Metrica exceptions пока имеют только общий EXC_OTHER.
- Подробная матрица и все выводы — в A1-329.

Предыдущий capture \`1796846002273\` содержал две полные корреляции до AudioTrack. Новый capture не опровергает их: он показывает ограничение временной эвристики при нескольких быстрых patch.

## Текущая задача следующего чата

**Не собирать APK сразу и не удалять код. Сначала полный аудит.**

### 1. Полная инвентаризация

Проверить все runtime classes, callers, constructors, hook registrations, reflection/dynamic loading, shared dependencies, tests и CI workflows. В runtime package найдено 29 Java-классов; под tests — 133 Java/Python test/support files.

Для каждого узла определить:
- ACTIVE_REQUIRED;
- ACTIVE_SUPPORT;
- OBSERVABILITY;
- LEGACY_CANDIDATE;
- UNUSED_PROVEN.

Отдельно разобрать общий NativeOwnerControlPlane: он содержит и активный FileInfo grant path, и старый source-first путь. Не удалять общий класс целиком. NativeTrackIdBetaPolicy тоже является общей зависимостью.

### 2. Одна комплексная diagnostic APK

После статического аудита собрать одну read-only diagnostic APK, которая закрывает все оставшиеся пробелы одним пакетом:
- точная DTO patch → Cipher init → Codec → AudioTrack связь;
- реальные pause/resume/seek/next callback invocations;
- единый статус каждого legacy-кластера: hook registered, callsite entered, gate decision, active/idle, actual read/write;
- безопасная классификация общих Metrica exceptions, если это не вмешивается в playback;
- полный bounded export.

Не дублировать уже работающие счётчики. Не менять рабочие grant, DTO, Cipher, decoder routing и AudioTrack output. Не расширять 30s correlation window и не угадывать текущий трек.

Максимум две APK: вторая только при одной конкретной неоднозначности после первой.

### 3. Один короткий owner capture

Владелец уже подтвердил альбом примерно из 10–20 песен и управление воспроизведением. Не просить проходить альбом заново.

Один короткий тест на «Как в 2010-м»: play → pause/resume → одна перемотка; при необходимости один Next и возврат назад. Существующую установку обновлять поверх, не удалять приложение, не очищать данные, не выходить из аккаунта и не создавать вторую копию Яндекс Музыки.

Не менять VPN/сеть/reconnect: текущий диагностический проход не должен смешиваться с отдельным сетевым тестированием.

### 4. Очистка только после доказательств

После сопоставления source + runtime + tests удалять только UNUSED_PROVEN. Старые модули рассматривать dependency clusters, а не вырезать по одному случайному классу. Связанные тесты удалять вместе с доказанно ненужным кластером. После каждой логической группы — JVM/static/ARM13 CI.

Если изменение затрагивает рабочую FileInfo/Cipher цепочку — только один короткий smoke test владельца, не полный альбом.

## Жёсткие ограничения

- MAINLINE-1 — единственная рабочая база.
- Не возвращаться к старым BETA и не строить альтернативную архитектуру.
- Не менять рабочий FileInfo/Cipher playback path без конкретного воспроизводимого дефекта.
- Не удалять ничего по одному нулевому счётчику.
- Не выпускать серию маленьких APK с поправкой одного счётчика.
- Сначала карта всего кода и зависимостей, затем одна комплексная диагностика, затем доказательная очистка.
- Не просить владельца повторять уже подтверждённый альбом.
- Не заявлять, что APK или звук проверены, пока это не подтверждено конкретным результатом.

**Цель: сохранить рабочий MAINLINE-1, одним проходом закрыть диагностические пробелы и затем убрать доказанный мусор без риска для звука.**
