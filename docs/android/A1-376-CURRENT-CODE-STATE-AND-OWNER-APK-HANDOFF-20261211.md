# A1-376 — текущая точка, продолжение аудио-задачи и итоговый owner APK

Дата: 11.12.2026  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Последний подтверждённый branch HEAD до A1-380 docs-only handoff: `1fdb4d8e7dde42ab61e1bf0a1e15046504114c7f`. Code HEAD: `e2a4396a20598a80ef037b8529efad3f7bc43ccc`; последующие изменения в branch base — workflow/docs only, Java/audio source после code HEAD не менялся.  
Последний code HEAD: `e2a4396a20598a80ef037b8529efad3f7bc43ccc`  
Последние UI/playback commits: A1-377 `ee9477e05d1dfe7289618b08313f2a2be887f308` + follow-ups `9560bc6aeb69fcb2b07023dd4f038368ce72fd90`, `52d30e865149094793e6e065281bc9f26afaebd5`, `a765219344e4c9a609ea2ba56cdc6050d76215c7`, `7ff42a4844e4bdc0686e7e3d04576b4c56a27e98`  
Последний audio-code commit: A1-378 `50ee1c7f79be5934f7ad57ee6d4a9df14762428d`  
Owner-accepted audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.


## CURRENT OWNER RESULT — A1-380 (11.12.2026; supersedes the A1-378 owner-test next step)

**Latest owner test:** A1-378 is not accepted for current-track identity/version status and audible Stop/Restore. The owner reports that the correct song name appears in the CELIKOM panel and Android shade, but the same song is treated as unknown/not loaded and can still be submitted through Suggest/Upload even though it already exists in CELIKOM. Stop and Restore original do not work.

**New diagnostic:** `CELIKOM-A1-Diagnostics-1797013354274.txt` (2,613 lines, ~236 KB) is already in the owner's private Library. Retrieve it with Files search on `scope.surfaces=["library"]`; do not ask for re-upload. The GitHub repository is public, so the raw diagnostic is intentionally not committed there. Evidence and exact line references are in [A1-380](A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md).

Key evidence: MediaSession observer is ready; identity transitions from UNKNOWN to EXACT_TRACK_ID; FileInfo request/response Track ID can match while response eligibility/parser hooks still fail; presence is inconsistent; original source joins are not joined; current source/Period is not attested; Stop and Restore log `SOURCE_TRACK_ID_MISMATCH` + `NO_EXACT_CURRENT_SOURCE`. Correct visible metadata is not proof of a shared current-song identity.

**Next order:** (P0) exact current Track ID + revision shared across MediaSession, NativeCurrentSong, version-status, FileInfo/Resolve/cache/grant and publisher source/Period; (P0) hide/block duplicate Suggest/Upload for a song already present and fix false `unknown`; (P0) make Stop/Restore audibly operate on the exact current source without weakening PeriodID/SLOT_B/source/owner-generation guards; (P1) draggable logo with unchanged size, default position 20–30 px lower, saved coordinates across Yandex close/reopen and app restart. Previously open pause-state labels and compact shade criteria remain open until owner accepted.

Verified live branch base before this docs-only update: `1fdb4d8e7dde42ab61e1bf0a1e15046504114c7f`; latest code HEAD remains `e2a4396a20598a80ef037b8529efad3f7bc43ccc`. The supplied `7de06ad...` branch HEAD and `39a0c86...` code HEAD are ancestors (27 and 18 commits behind respectively). Do not reset or replan. Frozen baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` remains unchanged.

Do not create another APK until root causes are fixed and tests/CI pass. The current handoff is documentation-only; no Java/audio source or APK was changed.

## CURRENT ADDENDUM — A1-377 / A1-378 (historical implementation details; superseded next step below)

### Code changes now present

**A1-377 — version-action visibility and real MediaSession playback state**
- NativeCelikomWebPanel now binds Suggest/Upload visibility to canSuggest / canUpload. Unknown/checking and approved/pending do not expose submission actions; Upload additionally requires uploadable duration. The stale JS ready reference was removed and the account UI contract was updated to assert the fail-closed behavior.
- NativeCurrentSong now carries a separate playbackStatus; the selected Yandex MediaSession.setPlaybackState hook updates it per session. The hook retry guard now includes playback-hook readiness, and null/released states clear the cached playback value.
- Panel and shade labels distinguish «Работает», «Пауза», «Отключено» (buffering is «Загрузка…»). The shade remains visible for an exact selected song when CELIKOM is disabled, so «Отключено» can actually be shown. Notification action captions were shortened to fit one line.
- These are code changes, not HONOR 50 acceptance. Screenshot/OEM rendering still needs the owner check.

**A1-378 — strict publisher TrackID before owner source reprepare**
- reprepareCurrentOriginalSource() no longer accepts NO_EXACT_SOURCE_TRACK_ID or NO_EXACT_SOURCE_TRACK_ID_PENDING.
- Only SAME_TRACK_SETTER_STRUCTURAL_ONLY or SAME_TRACK_SETTER_LATE_ID_STRUCTURAL_ONLY may pass the TrackID gate. Exact current MediaSession Track ID must match the same successful publisher source setter lineage before the original setter can be called.
- Added policy tests for synchronous ID, late exact ID, missing ID, pending ID and mismatch. PeriodID, SLOT_B, source reference and owner generation checks remain mandatory.
- If the late resolver does not produce the exact ID, Start/Stop/Restore fail closed; do not reintroduce the old missing-ID exception to make a button appear to work.

### Resolve-flow finding from owner diagnostic 1796996618578

- FileInfoPlaybackCorrelation hashes the exact numeric Track ID with SHA-256 and reuses a correlation ID for the same Track ID within a 120-second window (TRACK_WINDOW_MS=120000).
- The two trace IDs 6BF10778BC254197 and 8ED9588C9B2F4C53 each began as NEW_TRACK_ID, only ~35 seconds apart. They therefore represent different publisher Track IDs, not duplicate requests for the same ID.
- The first flow began while CUSTOMER_CURRENT_SONG;IDENTITY=UNKNOWN and received APPROVED; the later current MediaSession-pinned ID received NOT_FOUND.
- FileInfoGrantCache is keyed by exact Track ID and its tests cover independent IDs/coalescing. The first grant must never satisfy the second ID. The observed divergence is an early/non-current publisher FileInfo ID versus the later pinned current song; do not merge or cross-use these grants.

### A1-375 static dispatch result — still NO_GO

The exact Runnable body B5F6C653F131 invokes interface field 41732 (A4AAD51D3CF7, type 6516C5A9E0D0). The interface target EC1BB6B65E5E has 22 possible in-package implementor bodies, including candidate 35B15A37FE64. The audit reports receiver_exact_target_body_count=0, runtime_dispatch_proven=false, current_player_receiver_identity_proven=false, verdict STATIC_DIRECT_CALLSITE_CENSUS_ONLY. Candidate presence is not proof that this is the current player handler. Keep this as static NO_GO; do not label Start/Stop dispatch confirmed.

### Source setter / supersedeSelection

The owner-only repeat path calls prepareExactOwnerSameSourceReprepare() before the original publisher setter; that method calls nativeExoBytes.supersedeSelection(), then the hooked setter proceeds exactly once. Existing route tests cover stale selection non-reopen/non-rearm. This is still not runtime proof that the signed publisher setter creates the intended current Period/DataSource or that original audio becomes audible.

### CI and delivery status at code HEAD e2a4396 (last verified branch workflow HEAD 669b05a)

- CELIKOM A1 exact native renderer observer JVM regressions — PASS (#48824707534).
- A1 #170 read-only module compile — PASS (#48824707656).
- Account/diagnostic UI contract — PASS (#48824182799).
- Full x64 private module compile — PASS (#48830407146), source `e2a4396a20598a80ef037b8529efad3f7bc43ccc`.
- Owner export attempt #48838230935 initially failed before compile/export because the workflow still asserted the retired `prefetchRecentCreatorKeys` API. The CI guard was corrected in workflow-only commit `669b05a346a032e043b776112b5620a9ea5118b7` to validate `prefetchCurrentCreatorKey` and exact pinned current-track replay.
- Corrected owner-export retry #48840198393 — **SUCCESS**. All workflow jobs and the final draft-release verification completed.
- ARM13 remained **NO_GO**: 25 observations, 0 resumed observations, no fatal and no main-exit record; post-login entry visible. FCK response hook remained `NOT_SEEN`. This is not an audio PASS.
- Explicit owner manual-test exception was eligible and used: `owner_manual_test_export=true`; `owner_phone_touched=false`; `native_launch_gate=NO_GO_MANUAL_OWNER_TEST`; `product_release=false`; `acoustic_replacement_proven=false`.
- Draft release ID `478635983`: [A1-378 HONOR 50 owner test](https://github.com/manufact-test/nomusic/releases/tag/untagged-ff2726f288d27d0ddccb). Draft/unpublished; no commit or merge to global `main`.
- APK asset: [CELIKOM-A1-378-STOP-START-PRESENCE-HONOR50-20261211.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-ff2726f288d27d0ddccb/CELIKOM-A1-378-STOP-START-PRESENCE-HONOR50-20261211.apk). Size `71950316` bytes; SHA256 `792b05635f5f4cb4c552077176eec88f12daa1c856e1d3651f5b3e2782cfbed9`.
- Package `pro.celikom.yandex.nativeclonelab`; signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, verified equal to installed certificate; `UPDATE_EXISTING` only.
- Draft includes `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, runtime NO_GO report and Russian README. Workflow verified the source commit, expected asset set, file sizes and asset SHA256 digests.
- This is the single owner-test APK. No second APK unless owner evidence reveals a code defect requiring a new build.

### Updated execution order

1. Keep P0-A fail-closed: verify exact late resolver result on same setter, current pinned Track ID through Resolve/cache/grant and source lineage; finish the bounded 41732/35B dispatch audit only if exact receiver proof can be established. If not, retain static NO_GO.
2. Full x64 compile is already PASS (#48830407146) for code HEAD `e2a4396a20598a80ef037b8529efad3f7bc43ccc`; current changes after it are workflow/docs only. Finish the remaining required CI and record ARM13 honestly. If ARM13 repeats NO_GO, use only the explicit owner-approved manual-test export path, preserving NO_GO and the override as NO_GO, never PASS.
3. Owner-test the already-created A1-378 draft APK on HONOR 50: Start → Stop → Start → Restore on one known track with an approved version; verify audible source identity, version actions, Pause/Working/Disabled labels and notification layout. Do not build another APK before this result.
4. If owner evidence reveals a code defect, fix only that defect, preserve all identity/PeriodID/SLOT_B/source/generation guards, then build a replacement only if necessary. No production release.

The remaining sections below preserve the A1-376 historical reasoning; this addendum is the current source of truth.

## 1. Что владелец принял и что остаётся

A1-369 отклонена. Единственное принятое изменение — кнопка Stop тёмная/нейтральная. **Не перекрашивать её в красный и не переделывать этот цвет.**

Открытые требования:
- Start / Stop / Restore original должны действительно переключать звук на том же треке, а не только менять статус или отправлять команду.
- Статус версии CELIKOM должен относиться к тому же точному Yandex Track ID, что и текущий MediaSession, Resolve/cache и активный publisher source.
- Когда Yandex стоит на паузе, панель и шторка должны показывать «Пауза», а не «Работает».
- «Предложить песню» и «Загрузить версию» в шторке должны помещаться каждая в одну строку.
- Если версия уже approved/pending, повторные Suggest/Upload не должны предлагаться; unknown/checking нельзя выдавать за none.

Не добавлять соседние задачи. Позднее закрытие приложения после установки — monitor-only, не трогать installer/lifecycle без новых доказательств.

## 2. Что добавлено в код после A1-370

Коммиты идут последовательно от A1-371 до A1-375:

### A1-371 — поздний точный Track ID источника
Commit `49865a58316f441335930995eafb94ba62b9669c`.

- В `OriginalSetterLineage` добавлен `latePublisherTrackId`.
- `refreshLatePublisherTrackIdEvidence()` берёт только те же weak references wrapper/track/album из того же source-setter generation, вызывает `StageBAudioEvidence.exactPublisherTrackIdForCreatorOrBeta`, затем повторно проверяет generation и object identity.
- Результат может быть `LATE_EXACT_TRACK_ID_CAPTURED`; это не title/artist guess.
- `ownerCurrentOriginalSourceLink()` различает `SAME_TRACK_SETTER_LATE_ID_STRUCTURAL_ONLY`.
- Добавлен тест позднего разрешения ID.
- Важно: сам `reprepareCurrentOriginalSource()` всё ещё допускает категории `NO_EXACT_SOURCE_TRACK_ID` и `NO_EXACT_SOURCE_TRACK_ID_PENDING` при дополнительных проверках текущего engine/Period/SLOT_B/source. Следующий чат обязан отдельно решить, допустимо ли это для пользовательского переключения, не ослабляя guards.

### A1-372 — единый путь ручного Start и диагностика ожидания grant
Commit `723bba91c8cb04303fe87a8e12f4b0d572aeb905`.

- Вынесен `requestManualCurrentTrackStart()`.
- Если owner уже enabled, ручной Start больше не теряется из-за раннего return.
- Для ручного Start сохраняется pin `NativeCurrentSong.Snapshot` (ID + revision), проверяется тот же snapshot, ожидается grant только для pinned Track ID.
- Добавлены ограниченные события `START_GRANT_WAIT`: REQUESTED / GRANT_READY / NO_PENDING_GRANT / PENDING_TIMEOUT / PENDING_INTERRUPTED / GRANT_UNAVAILABLE.
- При ручном Start не должен отдельно запускаться дублирующий creator-prefetch для того же snapshot; проверить фактическую последовательность по тестам/диагностике.

### A1-373 — self-contained exact-ID check
Commit `bccd9cc998972054bea9034a129ba69ff2ab2aa5`.

- Numeric Track ID проверяется локальным строгим regex `[1-9][0-9]{0,23}`, без зависимости от другого module contract.
- Это техническая корректировка проверки, не доказательство реального переключения.

### A1-374 — запуск позднего resolver перед transport
Commit `15525331bd6fd005ba2a711c292dc3c1d8e7f4e2`.

- `refreshLatePublisherTrackIdEvidence()` вызывается на Stop и Restore до transport, а также перед ожиданием grant и повторно перед reprepare в Start.
- Удалён экспериментальный fallback через selected Timeline MediaItem ID (A1-372); **не возвращать его без нового доказательства и тестов**.
- Владелец ещё не проверял эту цепочку на телефоне. Resolver-вызов и его событие сами по себе не подтверждают, что ID разрешился или что source действительно переключился.

### A1-375 — статический поиск реального player dispatch
Commit `39a0c86c317d6ddcf9aa96ca320eecccb168f1d3` — только CI/static-audit код, аудиологика не менялась.

Результат workflow [#48814016715](https://github.com/manufact-test/nomusic/actions/runs/48814016715): `signed-player-control-static-only` PASS, verdict `STATIC_DIRECT_CALLSITE_CENSUS_ONLY`.

Найден узкий следующий кандидат:
- конкретный Runnable class fingerprint: `4C1E4D651485`;
- его `run()` body fingerprint: `B5F6C653F131`;
- receiver field ID: `41732`, field fingerprint `A4AAD51D3CF7`, owner fingerprint `4C1E4D651485`, type fingerprint `6516C5A9E0D0`;
- конкретный nested interface target: `EC1BB6B65E5E`, 22 in-package implementors; один кандидат `35B15A37FE64` встречается в candidate path и PAUSE, и PLAY/RESUME.

Но `graph_truncated=true`, `path_search_truncated=true`, `runtime_dispatch_proven=false`, `virtual_dispatch_resolved=false`. Это ещё не доказанная цепочка до реального Yandex player. Следующий статический шаг — проследить именно field 41732 / interface target EC1BB6… / кандидат 35B15A…; не сканировать все Runnable-классы и не расширять глобальный список implementors.

## 3. Важная поправка к предыдущему объяснению про source reprepare

Ранее прозвучал слишком уверенный вывод, будто повторная передача того же MediaSource обязательно является no-op. Это **не доказано и формулировку нельзя считать установленной причиной**.

Фактическая цепочка в текущем коде:
1. `reprepareCurrentOriginalSource()` проверяет pinned Track ID/позицию, owner epoch, player/engine, текущий queue SLOT_B, PeriodID и source reference.
2. Затем вызывает сохранённый оригинальный setter `androidx.media3.exoplayer.d` с тем же source и новой bounded position.
3. Hook распознаёт именно этот in-flight owner вызов через `isExactOwnerSourceReprepareInvocation()`.
4. Для него вызывается `NativeEarlySourceLifecycleBridge.prepareExactOwnerSameSourceReprepare()`, которое делает `nativeExoBytes.supersedeSelection()`, после чего выполняется исходный setter через `chain.proceed()`.

Задумка — отозвать старый CELIKOM ALT selection и дать publisher повторно подготовить оригинальный source. Но пока не доказано, что конкретная реализация setter с тем же объектом создаёт новый нужный DataSource/Period и что оригинальные байты реально становятся слышны. Следующий чат должен проследить это по точному signed DEX/source lifecycle и тестам, не объявляя ни no-op, ни успешное восстановление заранее.

## 4. Последние CI результаты и ограничения

- [#48814016715](https://github.com/manufact-test/nomusic/actions/runs/48814016715): A1-375 static-only PASS. Остальные jobs skipped; APK не собирался.
- [#48812509965](https://github.com/manufact-test/nomusic/actions/runs/48812509965): issuer-proxy contract job PASS; disposable ARM13 завершился `METRICA_READONLY_NATIVE_MAIN_NO_GO`. Clone main activity не дошла до resumed (0/25); host native mode-0 hooks и FileInfo requests не наблюдались. Это не доказательство неисправности аудио и не device acceptance.
- [#48812510073](https://github.com/manufact-test/nomusic/actions/runs/48812510073): full x64 module compile job упал из-за `OSError: [Errno 28] No space left on device` при копировании APK в трёх artifact unit tests. Это инфраструктурное исчерпание диска, а не подтверждённая Java compile error. Нужен чистый повтор compile после устранения disk pressure.
- [#48812509918](https://github.com/manufact-test/nomusic/actions/runs/48812509918): отдельный diagnostic module build PASS; не заменяет полный compile текущего owner module.
- Ранее на A1-373 [#48810114767](https://github.com/manufact-test/nomusic/actions/runs/48810114767) полный target module compile PASS, но это до A1-374.
- Нового APK после отклонённого A1-369 нет. Не отправлять старый A1-369 draft как исправленный.

## 5. Следующие действия — строго в таком порядке

1. **Продолжить P0-A, не менять UI наугад.**
   - Проследить, когда `refreshLatePublisherTrackIdEvidence()` реально возвращает `LATE_EXACT_TRACK_ID_CAPTURED`, а когда — NOT_PENDING / LATE_ID_NOT_READY / SOURCE_REFS_UNAVAILABLE / SOURCE_SETTER_CHANGED.
   - Проверить один ID/revision от `NativeCurrentSong` через Resolve, FileInfoGrantCache, response, setter lineage, selected Period/SLOT_B и Start grant.
   - Разобрать, почему A1-370 дал два разных Resolve correlation flow (APPROVED и NOT_FOUND). Не путать correlation token с Yandex Track ID и не запускать speculative duplicate prefetch.
   - Доказать, что Start использует grant того же pinned ID и revision; Stop/Restore — тот же текущий source/track. Не ослаблять PeriodID/queue/source/owner-generation guards.
2. **Закончить статический dispatch audit A1-375.** Разрешить точное поле Runnable receiver и проследить candidate `35B15A37FE64` до реального player action. Если цепочка остаётся ограниченной/неполной — явно зафиксировать, не выдавать её за runtime proof.
3. **Разобрать фактическую повторную подготовку source.** Проверить signed implementation setter, его поведение с тем же MediaSource, supersede старого ALT, повторное создание/выбор Period/DataSource и исходный fallback. Добавить узкие регрессионные тесты на те же самые границы.
4. После P0-A перейти к P0-B: точный version-status для pinned Track ID; единая логика approved/pending/none/unknown и видимости Suggest/Upload при сохранении native guards.
5. После этого P1: отдельное Yandex playback state для PLAYING/PAUSED/BUFFERING/STOPPED; «Отключено» имеет приоритет при выключенном CELIKOM. Затем компактные однострочные действия notification shade, сохранив PendingIntent.
6. Только после всех исправлений — один согласованный owner-test APK: полный JVM/static/Gradle/module/DEX gate; документированный ARM13 NO_GO/manual-owner exception, если он снова возникает; прежний signer и package; UPDATE_EXISTING only; приватный draft, не production release; provenance, SHA256 и короткий RU checklist. Нужен один короткий тест на HONOR 50 на одном треке: Start → Stop → Start → Restore, version status/actions, pause label, notification labels. Не гонять альбом заново, не удалять приложение, не чистить данные и не выходить из аккаунта.

## 6. Не менять

- frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`;
- global `main`, backend/server, installer/lifecycle;
- package `pro.celikom.yandex.nativeclonelab`, owner signer, update mode;
- FileInfo/DTO/Cipher/decoder/AudioTrack/legacy PCM/source-first architecture без отдельного подтверждённого дефекта;
- цвет Stop (тёмный/нейтральный).

Не заявлять «работает», «оригинал восстановлен», «версия найдена» или «готово» по dispatch event, grant, статическому графу или успешному CI. Нужен фактический owner audio/UI acceptance.

## 7. Что прочитать

1. Этот документ A1-376.
2. `docs/android/NEXT-CHAT.md` — этот handoff теперь должен быть первым блоком.
3. `docs/android/A1-370-OWNER-REJECTED-A1-369-AUDIO-IDENTITY-PAUSE-NOTIFICATION-20261211.md` — исходные скриншоты/диагностика и owner acceptance criteria.
4. `docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md` — обязательный регламент.
5. Source files named in sections 2–3 and latest CI logs above.

Первое действие следующего чата: получить полный `CELIKOM-A1-Diagnostics-1797013354274.txt` из личной Library и продолжить по `docs/android/NEXT-CHAT.md` и A1-380. Owner test A1-378 уже проведён и отклонён; не просить владельца повторять установку и не создавать новый APK до исправления причин.
