# A1-405 — диагностика и устранение задержки статуса текущей песни CELIKOM Android

> **АРХИВНАЯ СПЕЦИФИКАЦИЯ — НЕ ИСПОЛЬЗОВАТЬ КАК ТЕКУЩЕЕ ДЗ (15.12.2026).** Владелец прямо запретил новые работы в музыке, FileInfo, аудиохуках, MediaSession producer/renderer, Passport и других рабочих механизмах. Не выполнять из этого документа задачи по source/producer joins, новым наблюдателям или «доказательствам музыки». Установленная APK HONOR 50 сейчас `24025547`: звук подменяется, текущая песня в окне правильная; сломаны только статус версии и кнопки. **Единственное действующее ДЗ:** [A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md), только status/UI consumer, без вмешательства в audio/Passport. Текст ниже — исторические наблюдения/эксперименты, НЕ разрешение их продолжать.


**Актуальность:** раздел 16 ниже содержит последние findings после combined APK и новой диагностики. Старые разделы сохраняют историю предыдущих этапов; при расхождении использовать раздел 16 и актуальный NEXT-CHAT.md.

Дата: 14.12.2026

Статус: A1-404 исправление и технические проверки пройдены; подписанная APK A1-404 передана; диагностическая APK A1-405 проверена владельцем на HONOR 50; подтверждён дефект подписи отсутствующего Publisher Track ID и измерен участок задержки. Исправление A1-405 ещё не внесено; финальной APK нет; приёмка OPEN / NOT ACCEPTED. Подробный разбор владельческой диагностики добавлен ниже.

## 0. Цель

Устранить задержку и нестабильность нижнего статуса наличия версии CELIKOM для собственных песен после начала воспроизведения и после переходов My Wave ↔ native songs.

Не переделывать уже работающие title/artist и не ломать fail-closed CTA. Не начинать проект заново. Сначала получить точные event-level данные, затем внести минимальное исправление, пройти регрессии и выдать одну финальную подписанную owner-test APK для HONOR 50.

## 1. Что сообщил владелец после A1-404

- My Wave: во время теста работала стабильно, неправильных состояний владелец не заметил.
- Название и исполнитель обычно определяются правильно; текущая проблема — нижний статус версии CELIKOM.
- На собственных песнях примерно в половине случаев отображается, что версия CELIKOM уже есть; в других случаях появляется неопределённое/неуспешное состояние определения песни.
- Кнопки «Загрузить» и «Предложить» по наблюдению владельца работают безопасно: при неопределённом статусе остаются заблокированными. Ложный unlock не сообщался.
- После последовательного прослушивания нескольких собственных песен состояние иногда стабилизируется.
- Переход My Wave → native song может снова вызвать задержку.
- Песня уже может играть около двух секунд, пока статус продолжает меняться; иногда итог появляется только примерно через десять секунд.

A1-404 owner acceptance: PARTIAL / NOT ACCEPTED. Пользователь не подтверждал все пункты старого 12+ acceptance matrix; не отмечать их PASS по предположению.

## 2. Контрольные точки репозитория

Repository: manufact-test/nomusic  
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112

Последний branch HEAD до документационного handoff: d10e08351cb45da188ca345ab8f633d1063feae5.

A1-404:
- Runtime fix commit: 3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be.
- A1-404 APK source commit: 18b398f991f1c45063c3a344f60556b51e70ed81.
- A1-404 owner APK: CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk.
- A1-404 APK SHA-256: b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11.
- A1-404 private unpublished Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92.
- A1-404 owner build run: https://github.com/manufact-test/nomusic/actions/runs/49252609069.
- A1-404 remains the installed baseline and its private Draft must be preserved.

Previous baseline:
- Runtime base: 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae.
- A1-402 APK source commit: 6d7b68a121d858a32e0c8ddf81127d3d643f8c1e.

Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN / NEVER CHANGE.

Package: pro.celikom.yandex.nativeclonelab.  
Persistent owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.  
A1-404 source version code: 24025542.  
Install mode: UPDATE_EXISTING. Never uninstall, clear data or request fresh install.

Before any code work, fetch the live branch HEAD and compare it with these checkpoints. Do not assume the branch has not moved.

## 3. Диагностическое вложение — уже доступно и полностью разобрано

File: CELIKOM-A1-Diagnostics-1797242061490.txt  
Size: 297,224 bytes.  
Lines: 3,185.  
SHA-256: 1919a5541774d7da3e269e88d56b477fc50b2181d2fa9824970b8bbe44af4392.

Do not ask the owner to send this same file again if the attachment is available through Files. Do not upload the raw TXT to the public repository.

Diagnostic markers:
- DIAGNOSTIC_BUILD = MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210.
- APP_INSTALL_WINDOW contains INSTALLED_WITHIN_5_MIN.
- The TXT does not carry a verifiable A1-404 source commit/versionCode receipt. The owner states this was collected during the A1-404 test, but artifact provenance is not independently proven by the TXT.

### 3.1 Exact diagnostic counters

- CUSTOMER_CURRENT_SONG: 221 events — 210 IDENTITY/EXACT_TRACK_ID, 10 IDENTITY/UNKNOWN, 1 ACTIVE_MEDIASESSION/OBSERVER_READY.
- CUSTOMER_VERSION_STATUS: 20 PRESENCE_OK — 14 NONE, 6 APPROVED. No PENDING or PRESENCE_FAILURE appears in this export.
- AUDIO_FCK_REQUEST: 15 FILE_INFO_API/TRACK_ID_RECORDED.
- MAINLINE_PLAYBACK_TRACE: 15 correlation groups; 15 TRACK_ID_CAPTURED; 12 TRACK_ID_BOUND_TO_CURRENT_REVISION.
- Three captured FileInfo requests are not shown as bound. Do not call them failures: they may be next-song prefetch or another context.
- MAINLINE_DIAGNOSTIC_SESSION_QUALITY: prefix 32,674 bytes; tail 118,143 bytes; total input 150,817 bytes; cap 262,144; dropped bytes/events 0; truncated events 0.
- MAIN MAINLINE export: write failures 0; context missing 0; context pending 0.

### 3.2 Important diagnostic limitation

There is still no event-level chain connecting:
MediaSession identity → Publisher Track ID capture/bind → revision/ownerEpoch/stateSequence → status refresh decision → customerNetwork queue → HTTP request/response → applied/stale-dropped callback → NativeCelikomWebPanel payload → JS render.

CUSTOMER_VERSION_STATUS logs only successful final statuses; no request start, request sequence or latency. MAINLINE_PLAYBACK_TRACE seq is an audio/FileInfo correlation sequence, not NativeCurrentSong.stateSequence.

Audio-specific events such as AUDIO_FCK_RESPONSE_JOIN, CUSTOMER_NATIVE_ORIGINAL_SOURCE/LATE_SOURCE_TRACK_ID, ORIGINAL_SOURCE_JOIN and A1_SOURCE_PROBE are not current-song UI status evidence. Do not change audio/source pipeline based on these events.

## 4. Source review already completed

APK source commit 18b398f991f1c45063c3a344f60556b51e70ed81 was inspected.

Primary files:
- android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java
- android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCurrentSong.java
- android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java
- android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java
- android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs
- android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeCurrentSongTest.java
- android/native-yandex-hooklab/ci/owner_phone_diagnostic_artifact.py
- android/native-yandex-hooklab/ci/test_owner_build_only_artifact.py
- .github/workflows/android-a1-388-owner-build-only.yml

### 4.1 Likely identity-binding latency point — not yet proven

ExitCallsiteWitness.rememberFileInfoRequestTrackId() records the FileInfo request through the overload whose default prefetchProven is false. The source comment says this proxy boundary has no exact next-song prefetch provenance.

ExitCallsiteWitness.bindPendingFileInfoRequestTrackId() tries:
1. claimForNextMetadata()
2. claimForCurrentMetadata()

NativeCurrentSong.PublisherFileInfoRevisionCorrelation.claimForNextMetadata() accepts only prefetchProven=true and also requires exact previous/current Publisher ID and callback-sequence constraints.

claimForCurrentMetadata() requires the exact metadata sequence/current revision or the same already-known Publisher Track ID.

Therefore a FileInfo request captured before the new metadata callback must not automatically become the next song's Publisher Track ID. This is correct fail-closed behavior, but it can potentially make the UI wait for a later exact current-metadata request. The new diagnostic does not prove that this caused the owner's ten-second delay.

Do not globally set prefetchProven=true. Find an exact callsite-level prefetch proof if one exists; otherwise keep the request unbound.

### 4.2 Presence request timing is currently unmeasured

ExitCallsiteWitness.refreshCustomerSongStatus():
- returns UNKNOWN when current snapshot/session/exact Publisher Track ID is unavailable;
- starts tracks/version-status?service=yandex&track_id=... only after exact Publisher ID exists;
- validates request sequence, snapshot, Publisher ID and ownerEpoch before applying response.

The function currently emits no complete request lifecycle correlation for no-ID decision, request start, response latency and stale-drop reason.

NativeOwnerControlPlane:
- customerNetwork is a shared fixed thread pool of two threads;
- customerGet() executes access(generation) and request() on that pool;
- access() may execute auth/refresh before the presence endpoint;
- request() uses 3,000 ms connect timeout and 3,500 ms read timeout;
- customerReply() posts the callback to the main Handler.

Queue wait, token-refresh duration, HTTP duration and main callback delay are not separately recorded. This is a hypothesis to measure, not a reason to change the executor immediately.

### 4.3 WebPanel delivery timing is currently unmeasured

NativeCelikomWebPanel:
- songObserver posts to the UI handler;
- publishSongState() rereads latest immutable State and may repost if stateSequence changes;
- send() posts evaluateJavascript to the UI handler.

Node tests execute the actual embedded renderer and prove mapping of a supplied payload to status/CTA. They do not measure actual device queue delay or whether the renderer applied a late payload on HONOR 50.

## 5. Phase A — targeted diagnostic instrumentation first

A1-405 should first produce a private diagnostic APK because the observed latency has multiple plausible stages and the current TXT cannot distinguish them.

Use only existing state transitions, existing request callbacks and existing WebPanel publication. No new polling, observer, network request, endpoint or permission.

Add compact bounded trace events for:

1. Song snapshot:
   - pseudonymous MediaSession digest;
   - revision, ownerEpoch, stateSequence;
   - metadata callback sequence and elapsedRealtime.

2. Publisher Track ID:
   - pseudonymous Publisher Track ID digest;
   - capture event and bind attempt/result;
   - exact finite bind rejection reason;
   - request metadata sequence, callback sequence, revision and ownerEpoch;
   - whether a real prefetch proof exists.

3. Presence refresh:
   - no snapshot / no session / no exact Publisher ID;
   - in-flight dedupe / verified cache hit / request start;
   - request sequence and pinned song revision/ownerEpoch/stateSequence;
   - response applied or stale-dropped, with exact finite reason.

4. customerNetwork timing:
   - queue submit;
   - worker start;
   - access()/auth refresh start/end;
   - HTTP start/end and duration;
   - main-thread callback;
   - finite result category only.

5. WebPanel timing:
   - Java payload enqueue;
   - evaluateJavascript start/completion;
   - if safely possible without another observer, a JS render acknowledgement for the same ownerEpoch/revision/stateSequence, carrying effective status and CTA booleans.

Use SystemClock.elapsedRealtime for duration/order. Use an ephemeral random per-process salt and salted digest for MediaSession and Publisher Track IDs so values can be matched only within the same exported session. Do not export raw IDs.

Never log:
- title or artist;
- raw MediaSession ID or Publisher Track ID;
- account IDs, emails, tokens, credentials or passwords;
- full URL/query, response body, headers or audio bytes.

Only finite categorical outcomes and numeric sequence/timing values are allowed. Keep trace volume bounded and only emit on meaningful state transitions/request lifecycle events, not audio frames.

### 5.1 Exporter constraints

Existing DiagnosticSessionBuffer:
- SESSION_CAP_BYTES = 256 KiB;
- PREFIX_CAP_BYTES = 32 KiB;
- TAIL_CAP_BYTES = 224 KiB;
- MAX_LINE_BYTES = 4096;
- writes are performed only during export, not on audio-read hot paths.

The received diagnostic used 150,817 bytes of the 262,144-byte session budget with zero dropped/truncated events. This leaves room for a compact status trace, but do not assume unlimited capacity. Add tests proving:
- raw IDs/secrets are absent;
- digests are stable within one process and not raw;
- event ordering and elapsed timings are coherent;
- trace is bounded;
- dropped/truncated counters remain zero in the intended test scenario;
- exporter still works and does not add I/O to audio hot paths.

Do not change NativeDiagnosticAccess or its allowlist unless a separate proof requires it.

### 5.2 Diagnostic APK and workflow

Build one PRIVATE DIAGNOSTIC APK after the instrumentation and tests pass.

Requirements:
- package: pro.celikom.yandex.nativeclonelab;
- owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf;
- UPDATE_EXISTING;
- same owner signer and no fresh install;
- no secret values in source or diagnostics;
- one diagnostic APK asset in a separate private unpublished Draft;
- do not publish.

Critical existing workflow caveat:
- .github/workflows/android-a1-388-owner-build-only.yml is hardcoded for output version 404 and the tag prefix celikom-a1-404-owner-test.
- Its cleanup step deletes prior A1-404 owner-test drafts. Do not run a diagnostic build through it unchanged: it could replace/delete the already delivered A1-404 Draft.
- owner_2025_lspatch2_namespaced_clone_arm13.py has fixed source version code 24025542.
- owner_phone_diagnostic_artifact.py and test_owner_build_only_artifact.py currently know output versions through 404.
- Extend the existing workflow/export helper/test contract deliberately for A1-405 diagnostic and A1-405 final flavors, or create a safe non-destructive variant. Keep A1-404 Draft untouched.
- Preserve the existing package and signer. Keep versionCode/update semantics compatible with UPDATE_EXISTING; if a versionCode change is required, make it monotonic and test it, never allow downgrade/fresh install.
- Separate diagnostic and final release tag prefixes. Cleanup may delete only stale drafts belonging to the exact same A1-405 flavor, never A1-404.

The diagnostic APK must be verified for package, version, signer, UPDATE_EXISTING, ABI, source provenance and SHA-256. Download it back from the private Draft and repeat the hash check.

## 6. Phase B — owner diagnostic test

Do not ask the owner to test before the diagnostic APK exists and has passed package/signature checks.

After delivering the diagnostic APK, give the owner the short plan in A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt.

The owner will:
- install UPDATE_EXISTING over A1-404 without uninstall/clear data/logout;
- observe My Wave baseline;
- switch My Wave → native song A → native song B → A → My Wave → native song A;
- perform at least 12 transitions including both directions;
- let each native song play until the status settles or at least ~10 seconds;
- record approximate playback-start-to-status-settled time, label and CTA state;
- close/reopen the WebPanel and do one background/resume;
- export one diagnostic TXT after the sequence.

No Start/Stop/Restore, upload, suggest or file picker. Do not change account permissions or respond to unrelated system prompts. Do not repeat audio regression tests.

## 7. Phase C — interpret trace and implement the smallest measured fix

After the owner sends the new TXT:

1. Validate file SHA-256 and read it completely.
2. Build one timeline per pseudonymous song identity and ownerEpoch.
3. Identify which stage dominates:
   - exact Publisher Track ID not captured;
   - captured but not bound to current revision;
   - bound, but status refresh not scheduled;
   - refresh queued behind customerNetwork work;
   - auth refresh or HTTP endpoint slow;
   - callback delayed or rejected as stale;
   - Java State published quickly but WebView render delayed.
4. Prove the cause before modifying runtime.

Possible minimal fixes, only if supported by trace:
- If a request is an exact next-song prefetch, identify a real callsite proof and pass it through; never infer from order/time/title/artist. Keep all sequence and previous-ID guards.
- If Publisher ID is genuinely unavailable, keep both CTA disabled and consider a neutral waiting label distinct from a real API failure. Current State.versionLabel() does not separately describe “exact Publisher ID not yet bound”; when signed in and status unknown with no failure it falls through to a generic error-style label. Confirm the exact visible text before changing it.
- If customerNetwork queue delay is measured, isolate only the status query scheduling lane if the smallest safe change requires it; do not create a new endpoint or duplicate requests.
- If HTTP or auth refresh is slow, record the exact stage; do not bypass authentication or use cached status as authorization.
- If UI handler/WebView queue delay is measured, coalesce publication through the existing observer/handler path only; do not add another observer or polling.
- If the delay is backend response time, keep fail-closed UI and report the evidence; do not invent client-side status.

Do not optimize based on assumptions. Keep one NativeCurrentSong source and preserve exact identity.

## 8. Required runtime/UI invariants

- Title and artist remain from the selected active MediaSession snapshot.
- Publisher Track ID remains a separate exact ID bound to current revision + ownerEpoch.
- UNKNOWN/missing exact Publisher ID means both CTA disabled.
- Refreshing always shows checking; old NONE/PENDING/APPROVED is never displayed as fresh while refreshing.
- Fresh NONE enables Suggest only with exact identity + signed-in; Upload additionally requires valid duration.
- Fresh PENDING/APPROVED disables both CTA.
- Missing identity must never be treated as NONE.
- Stale callback cannot change the current song state.
- My Wave never inherits native-song status and vice versa.
- Duplicate panels use the same effective status as the main status label.
- No second current-song source.

## 9. Required tests and regressions

### Java
- NativeCurrentSongTest, including all existing 206 cases.
- PublisherFileInfoRevisionCorrelation tests:
  - exact current metadata request binds;
  - request captured before metadata change does not bind as next song without proof;
  - exact proven prefetch binds only under all existing sequence/previous-ID checks;
  - ambiguous candidates fail closed;
  - stale ownerEpoch/revision rejects.
- Presence refresh lifecycle and stale callback tests.
- If a new “identity pending” label is introduced, test it separately from API failure and UNKNOWN/error.
- No secrets in diagnostics.

### Node
- Actual embedded renderCurrentSong() tests.
- UNKNOWN/missing Publisher ID and identity-pending label.
- refreshing NONE/PENDING/APPROVED;
- duplicate panels;
- both CTA states;
- late/out-of-order payloads;
- A→B→A, My Wave↔native, 12+ transitions, reopen/restart snapshots.

### Python/static
- A1-392, A1-393, A1-396, A1-397.
- Existing Passport/account packaging guards unchanged.
- Diagnostic exporter redaction/capacity tests.
- A1-405 diagnostic/final artifact output and workflow tests.
- Test that A1-405 cleanup never deletes A1-404 Draft.

### Technical CI
- Java PASS;
- Node actual embedded WebPanel PASS;
- Python regressions PASS;
- full x64 private module compile PASS;
- paired original-first ARM13 25/25 PASS;
- clone-alone differential ARM13 25/25 PASS;
- package/signer/ABI/provenance/update contract PASS.

Repeat all relevant tests after the last runtime/test change and record exact source SHA. CI does not equal HONOR 50 acceptance.

## 10. Final A1-405 owner APK

After diagnostic is analyzed and the measured runtime fix is complete:
- build exactly one final A1-405 owner-test APK;
- same package and persistent owner signer;
- UPDATE_EXISTING;
- verify ABI, package, signer, source provenance and SHA-256;
- download back and repeat SHA-256;
- create a separate private unpublished Draft for final A1-405;
- preserve A1-404 Draft and diagnostic Draft history as required;
- no public release.

Owner certificate: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.  
Package: pro.celikom.yandex.nativeclonelab.  
Frozen audio: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

## 11. HONOR 50 acceptance

The final owner test must cover:
- My Wave stable status;
- native songs A/B;
- My Wave → native → My Wave → native transitions;
- A→B→A;
- 12+ transitions;
- status latency measured from playback start;
- no incorrect status flicker;
- label/CTA agreement;
- no stale duplicate panel;
- reopen, background/resume, full restart.

Owner acceptance remains OPEN until actual PASS on HONOR 50. Do not mark accepted based on CI or diagnostic export alone.

## 12. Prohibited scope

Do not modify:
- MAINLINE-1 or frozen audio baseline;
- Cipher, decoder, AudioTrack, audio source/renderer/creator join;
- Start/Stop/Restore;
- Passport/AccountManager, account ownership, Firebase/NAV17, permissions/system grants or the separate account-prompt P0;
- backend/payment;
- package/signing identity;
- unrelated UI.

Do not add polling, observers, new endpoints, new permissions, title/artist/time heuristics or a second current-song source.

## 13. Required documentation/handoff

Update:
- A1-405 spec with measured timeline, root cause, exact source diff and test results;
- A1-405 diagnostic plan with actual APK hash and owner steps;
- A1-405 current-state handoff;
- A1-405 first message for the next chat;
- docs/android/NEXT-CHAT.md.

At the end, give the owner one final APK link, SHA-256, install instructions and concise acceptance checklist. Keep the task NOT ACCEPTED until the owner reports real HONOR 50 PASS.


## 2026-12-14 implementation status — privacy-safe trace shipped

A1-405 Phase B instrumentation is implemented and included in the private diagnostic APK. The trace uses `SystemClock.elapsedRealtime()`, finite reason/outcome codes and a per-process random salt. MediaSession identity and Media Track / Publisher Track IDs are hashed before they enter logcat or the diagnostic buffer. Trace lines are bounded to 512 characters. The existing `DiagnosticSessionBuffer` cap remains 256 KiB; the Java test appends 600 representative events and verifies zero dropped/truncated events.

Measured stages:

1. `MEDIASESSION_SNAPSHOT`: existing snapshot publication callback.
2. `FILEINFO_CAPTURE` and `FILEINFO_BIND`: capture sequence, exact claim path, bind result/rejection reason and age from request capture.
3. `PRESENCE_DECISION`: no snapshot/session/track ID, in-flight dedupe, verified cache or request start.
4. `NETWORK_QUEUE`, `NETWORK_WORKER`, `AUTH_REFRESH`, `HTTP`, `MAIN_CALLBACK_QUEUE`, `MAIN_CALLBACK`: queue wait, auth refresh, HTTP duration and main Handler wait.
5. `PRESENCE_CALLBACK`: applied, failed, cancelled or stale-drop reason.
6. `WEB_OBSERVER_ENQUEUE`, `WEB_OBSERVER_DISPATCH`, `WEB_PAYLOAD`, `WEB_UI_DISPATCH`, `WEB_EVAL_CALLBACK`: existing observer and WebPanel queues through completion of the existing `evaluateJavascript` callback. This is an evaluation-completion acknowledgement after the synchronous `celikomNativeResult` call, not a separate compositor/frame-paint acknowledgement; no new JS bridge or observer was added.

No new polling, request, endpoint, permission, second song source or observer was introduced. The two-thread `customerNetwork` pool, auth flow and existing 3,000 ms connect / 3,500 ms read timeouts remain unchanged. The diagnostic events do not log raw IDs or sensitive payloads.

### Important unchanged correlation rule

`rememberFileInfoRequestTrackId()` still captures `prefetchProven=false`. `claimForNextMetadata()` still requires positive prefetch proof; `claimForCurrentMetadata()` still requires exact current metadata sequence/revision. The added `recordAndGet()` accessor returns the already-created request sequence for trace correlation only; it does not change request provenance or claim eligibility. No callback-order, title/artist or timing inference was added.

### Diagnostic APK

The private A1-405 diagnostic APK is built and its downloaded-back SHA is verified. See the current-state handoff and HONOR 50 diagnostic plan for the exact release link, SHA-256, package, signer and install instructions. The build is diagnostic-only; owner-device evidence is still required before any measured runtime fix.


## 14. Результат реального диагностического прогона на HONOR 50 — 14.12.2026

Подробный разбор находится в отдельном документе:
A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md.

Краткие выводы:

1. Владелец подтвердил нестабильность при быстром переключении собственных песен, при переходе «Моя волна» → собственная песня и после длительной паузы. «Моя волна» в целом стабильна; кнопки обычно остаются заблокированными при неизвестном статусе.
2. В трассе 15 раз проверка была пропущена с причиной NO_EXACT_PUBLISHER_TRACK_ID. 8 захватов FileInfo были отмечены PREFETCH_UNPROVEN; 6 запросов позднее привязались через CLAIM_CURRENT; 97 попыток привязки завершились NO_UNIQUE_CANDIDATE.
3. Между первым отсутствием точного Publisher ID и первой привязкой для нескольких ревизий прошло 1,552 мс, 371 мс, 440 мс, 5,198 мс, 237 мс; для одной ревизии привязка в сохранённом фрагменте не появилась; для следующей задержка составила 3,597 мс.
4. После появления ID HTTP выполнялся за 68–114 мс. Очередь сети, авторизация, главный поток и очередь WebPanel не объясняют многосекундное ожидание в этой трассе.
5. Два ответа были отброшены с REQUEST_SEQUENCE_CHANGED. Это правильная защита от устаревшего ответа; признаков перезаписи новой песни нет.
6. Ошибка отображения подтверждена исходным кодом: refreshCustomerSongStatus() при отсутствии точного Publisher ID устанавливает unknown и выходит без запроса; versionLabel() затем показывает общий текст «Не удалось проверить… Повторите проверку». Это неверно представляет ожидание идентификатора как ошибку сервера.
7. Условия canSuggest()/canUpload() требуют точной Publisher identity и должны остаться неизменными. Не открывать кнопки ради ускорения.
8. Диагностический буфер потерял 2,458 событий / 568,692 байта при лимите 262,144 байта. Нельзя считать сохранённый поток полным; сократить повторные события и добиться нулевых потерь на реалистичном тесте 12+ переключений.

### 14.1. Текущая задача реализации

- Развести состояние «ещё определяем точный идентификатор песни» и настоящую ошибку проверки. При отсутствии Publisher ID показывать нейтральное ожидание, не «Повторите проверку».
- Исследовать originalFileInfoApi и доказуемое происхождение предварительного запроса следующей песни. rememberFileInfoRequestTrackId() сейчас сохраняет prefetchProven=false. Не менять это без доказательства.
- Обеспечить немедленную проверку последней текущей ревизии после точной привязки Publisher ID.
- Проверить гонки и восстановление после быстрого A→B→A, переходов «Моя волна» ↔ собственные песни и паузы.
- Сократить повторные записи MEDIASESSION_SNAPSHOT и FILEINFO_BIND/NO_MATCH; сохранить приватность и ограничение объёма.
- Не менять условия fail-closed, единственный NativeCurrentSong, MAINLINE-1 и замороженную аудиобазу.

### 14.2. Приёмка после исправления

Нужны реальные проверки на HONOR 50:
- не менее 12 быстрых переходов между собственными песнями и «Моей волной»;
- последовательность песня A → песня B → песня A;
- «Моя волна» → первая собственная песня;
- пауза, ожидание не менее 10 секунд, затем следующая песня;
- отсутствие ложной ошибки «Повторите проверку» при ожидании Publisher ID;
- отсутствие переноса статуса между песнями;
- обе кнопки закрыты, пока точный ID отсутствует или статус неизвестен;
- старый ответ не меняет статус новой песни;
- после привязки ID статус обновляется без многосекундного ожидания;
- повторное открытие панели, сворачивание/возврат и полный перезапуск;
- диагностический буфер не теряет события на целевом прогоне.

A1-405 остаётся NOT ACCEPTED до полного технического PASS и реального PASS владельца.


## 15. Runtime checkpoint после анализа владельца — 14.12.2026

### Изменения, уже внесённые в код

Runtime commit: dc18f1abe78b271b1f92d14fe7b6b73da4435abd.

1. NativeCurrentSong.State.versionLabel() сначала проверяет signed-in, затем отсутствие точной Publisher identity. При отсутствии identity возвращает нейтральную подпись «Определяем песню для проверки версии CELIKOM…». Настоящие API failures и NONE/PENDING/APPROVED labels сохранены.
2. canSuggest() и canUpload() не менялись и остаются fail-closed.
3. NativeCurrentSongStatusTrace получил ограниченную semantic dedup с максимумом 256 process-local keys. Дедуп затрагивает только повторные MEDIASESSION_SNAPSHOT/PUBLISHED, FILEINFO_BIND/NO_MATCH/NO_UNIQUE_CANDIDATE и PRESENCE_DECISION/SKIPPED/NO_EXACT_PUBLISHER_TRACK_ID.
4. DiagnosticSessionBuffer по-прежнему ограничен 256 KiB; лимит не увеличен.
5. Добавлены Java и embedded WebPanel regressions для identity pending, stale Publisher identity и сохранения реальных failure labels.
6. Добавлен синтетический тест 12 ревизий с callback storms: сохраняются первые missing-ID/NO_MATCH события, changed Publisher digest, BOUND, presence STARTED/APPLIED; проверяются нулевые dropped/truncated events в пределах старого буфера.

### CI evidence

- Run #49286728760 — SUCCESS: A1-405 status latency test-only workflow. Java state/correlation/privacy/12-transition tests, actual embedded WebPanel Node tests, A1-392/A1-393/A1-396/A1-397, status trace and owner artifact/signer contracts.
- Run #49286270328 — SUCCESS: full x64 module compile.
- Run #49286270292 — SUCCESS: clone-alone differential ARM13.
- These results are not a full paired ARM13 25/25 acceptance and do not prove real HONOR 50 latency has been fixed.
- The diagnostic APK from source commit 1bc3b0a predates dc18f1a and does not contain these runtime changes.

### Что всё ещё не исправлено

Основная задержка Publisher Track ID capture/binding остаётся OPEN.

rememberFileInfoRequestTrackId() still records prefetchProven=false. claimForNextMetadata() still requires explicit prefetch proof. claimForCurrentMetadata() still requires exact current metadata sequence/revision. The hook's originalFileInfoApi marker and the subsequent warmFileInfoGrantFromPublisherTrackId() call are not, by themselves, sufficient proof that the captured request is a next-song prefetch.

Next work:
- inspect exact originalFileInfoApi discovery and invocation context;
- prove prefetch semantics from a concrete callsite or keep prefetchProven=false;
- preserve previous-ID, MediaSession, metadata/callback sequences, revision and ownerEpoch guards;
- after exact binding, refresh only the latest current revision;
- prove stale responses cannot mutate a new song and cannot leave it stuck;
- test A→B→A, My Wave ↔ native songs, pause ≥10 seconds → next, 12+ transitions, panel reopen, background/resume and process restart.

Do not add polling, another observer, a second song source, new endpoints or relaxed correlation heuristics.

### Current branch checkpoint

- Current-song branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112.
- HEAD at handoff: 21a508f06cde7af9f448c6b39530d7ae18fe217f.
- Runtime code: dc18f1abe78b271b1f92d14fe7b6b73da4435abd.
- Test workflow: 2f721af663b99f166ca2bcf3672d771d7e1fe106.
- Account / Passport work is on a separate branch and must be integrated only after the song-status bug is fixed; see A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md.


## 14. Phase C — signed original FileInfo / queue provenance audit (14.12.2026)

Read-only audit report: `A1-405-ORIGINAL-FILEINFO-PREFETCH-PROVENANCE-AUDIT-20261214.md`.

Workflow [#49305133013](https://github.com/manufact-test/nomusic/actions/runs/49305133013) completed **SUCCESS**, including the exact pinned signed-original download/verification, queue scan, Timeline Window scan, Track/Album/Edition scans, FileInfo DTO scan and secure cleanup. No vendor binary or APK artifact was exported.

The additional evidence is negative for the required current/next-song join:

- Ynison queue labels and `currentPlayableIndex` exist, but the Playable→TrackInfo edge and source-role links are absent; current selected period/source generation are not proven.
- The exact Timeline Window has no semantic Track/Album/Edition ID or duration getter/write and no Track/Album model call in the inspected population path.
- FileInfo/DownloadInfo `trackId` methods are abstract interfaces. Their exact API argument has no same-formal-Track source path; `same_formal_track_id_field_path_count=0`.
- FileInfo DTO identity annotation candidate is absent.
- No current playback generation or publisher receipt is proven.

**Decision:** keep `rememberFileInfoRequestTrackId()` at `prefetchProven=false`. The current `InvocationHandler.invoke` interception remains the earliest proven boundary with the exact request argument. Do not bind a request to the next revision from queue labels, order, timing, metadata text or a single candidate.

No runtime fix for earlier Publisher ID binding is justified under the current constraints. The identity wait may remain while the publisher has not supplied a request that can be correlated to the exact current MediaSession revision. Keep the neutral wait label, both CTA guards and all sequence/revision/ownerEpoch checks. Song-status latency remains **NOT RESOLVED / NOT ACCEPTED**.

## 15. Live checkpoint after provenance audit

- Current-song branch HEAD after audit documentation: `a3713dc2985540bc8451c22b2e4ba5e5a07b4e81`.
- Last runtime code commit: `dc18f1abe78b271b1f92d14fe7b6b73da4435abd`.
- Last test-only workflow checkpoint: `2f721af663b99f166ca2bcf3672d771d7e1fe106`.
- Account / Passport branch HEAD: `3b191e646089c6a532b149b1ed30c79b60e8f921`.
- No runtime Java/Node/Python product code changed in this audit.
- No integration branch, combined APK or Draft Release created.


---

## 16. Дополнение по новой combined owner diagnostic — 14.12.2026

Новый файл CELIKOM-A1-Diagnostics-1797261450254.txt:
- SHA-256 `7a246d9f3c06a37c166001eef9dcacf6b6ee555f46c3b08a44940619ffa5b306`;
- 428,692 bytes / 3,314 строк;
- две приложенные копии идентичны;
- screenshot показывает только My Wave и neutral identity-wait label;
- в файле нет mode marker, который надёжно отделяет album от My Wave;
- diagnostic buffer dropped 3,305 events / 675,474 bytes.

### Новые факты

- 13 FileInfo captures, все PREFETCH_UNPROVEN.
- 13 BOUND / CLAIM_CURRENT; 40 NO_MATCH / NO_UNIQUE_CANDIDATE.
- 31 пропуск presence check из-за NO_EXACT_PUBLISHER_TRACK_ID; 5 — NO_CURRENT_SNAPSHOT.
- 18 presence requests, все 18 HTTP COMPLETED; 6 APPLIED, 12 STALE_DROP / REQUEST_SEQUENCE_CHANGED.
- HTTP 69–156 ms, median 94 ms; worker/auth/main callback/UI dispatch не показывают сопоставимой задержки.
- Последняя revision 50: Publisher digest NONE, NO_MATCH, presence check skipped. WebPanel/JS evaluation завершились примерно за 2–3 ms.
- revision 49 имела Publisher digest и APPLIED response, но следующий revision 50 не имел точного ID.

Это усиливает гипотезу о блокере на этапе точной identity binding, но не доказывает, что 49 и 50 — один трек или что источник — именно альбом. Не называть это потерей ID у того же трека без доказательства.

### Source-level уточнение

В ExitCallsiteWitness.java:
- originalFileInfoApi выставляется по совпадению имени интерфейса FileInfoApi;
- это не является доказательством next-song prefetch;
- rememberFileInfoRequestTrackId() записывает prefetchProven=false;
- claimForNextMetadata() требует явное prefetchProven=true и строгие проверки previous/current Publisher ID, MediaSession, sequences, revision и ownerEpoch;
- claimForCurrentMetadata() требует точное совпадение текущих metadata sequence/callback sequence/revision или того же уже известного Publisher ID.

Не ослаблять эту логику. Найти точный callsite prefetch или оставить request unbound.

### Новые обязательные проверки

1. Разобрать повторные запросы на revision 35, 37, 38, 49 и причины REQUEST_SEQUENCE_CHANGED.
2. Установить, получает ли последняя revision собственный запрос после stale drop.
3. Сопоставить capture/bind с точной metadata callback sequence.
4. Проверить revision 49 → 50, не предполагая, что это один трек.
5. Album и My Wave тестировать отдельно; текущий файл их не разделяет.
6. Не менять WebPanel без нового доказательства задержки на UI path.
7. Не менять MAINLINE-1/audio/Cipher/decoder/AudioTrack/renderer/creator joins.

Подробный источник фактов — раздел 14 в A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md.


## 17. Source-proven in-flight presence dedup defect и узкое исправление — 14.12.2026

Установлено сравнением двух реальных runtime-контрактов: `NativeCurrentSong.beginVersionStatus()` оставляет внутренний `versionStatus` равным предыдущему `none/pending/approved`, но выставляет `versionStatusRefreshing=true`. Старый in-flight guard в `ExitCallsiteWitness.refreshCustomerSongStatus()` смотрел на строку `checking`, поэтому при повторном входе в той же revision имелся путь к дублирующему HTTP, новому requestSequence и `STALE_DROP / REQUEST_SEQUENCE_CHANGED` первого ответа. Это прямой дефект в коде; степень его вклада в 12 ранее зарегистрированных drops без полного лога неизвестна.

Минимальный fix `e240dec52d8faa91f814de5f1867c2864708efaa`: при тех же строгих сравнениях Publisher ID / MediaSession ID / revision / ownerEpoch использовать `current.versionStatusRefreshing` для дедупликации. Сохранены guard старого ответа, нейтральное ожидание ID и fail-closed кнопки. Добавлены Java regression for retained NONE/PENDING/APPROVED и Python source-contract test. CI #49334708633 PASS; Android Gradle compile + combined package/Redroid проходят отдельно в owner run #49334940174.

Это не доказательство корректной ранней FileInfo→Publisher Track ID привязки и не разрешение на `prefetchProven=true`. Next-song callsite proof не появился; сценарии album vs My Wave и потери 256 KiB диагностического буфера остаются открытыми для следующего реального owner test. Не менять аудиоконтур.

## 18. Выпущенная combined owner APK — build verified, awaiting HONOR 50 test

GitHub Actions [#49334940174](https://github.com/manufact-test/nomusic/actions/runs/49334940174) completed/SUCCESS; single artifact `celikom-a1-405-honor50-apk` ID `16779348636`. Source commit `90477d2f2942eb0aab2238f88ce3eefbc4e86cbc`; runtime fix `e240dec52d8faa91f814de5f1867c2864708efaa`. APK `CELIKOM-A1-405-HONOR50-20261214.apk`, SHA-256 `0d5f418dec153f962ea7f9ee7c5920e105d22769026371ec9dad02c1e399d531`, size 71,983,084 bytes, package `pro.celikom.yandex.nativeclonelab`, versionCode 24025542, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING only. Gradle/JVM/Python/WebPanel/Account-Passport/Redroid startup gates PASS. This does **not** close early Publisher ID binding, mode-specific playback, or user acceptance. Account prompt not observable in clean Redroid; manual HONOR 50 test mandatory. No product release.

## 20. Второй owner диагностический заход — итог 14.12.2026

- Owner TXT `CELIKOM-A1-Diagnostics-1797268761784.txt` SHA256 `1b16a25639ae08e44170a6f1570fc0dcd07833d6c762b3a74bc96036ab5e4038`, 413590 bytes, 3314 lines. 412 status-trace events, 10 FileInfo captures, 9 binds, 12 applied presence callbacks, 5 stale drops, 126 dropped diagnostic events. Captures ~4.6s/rev8 and ~5.0s/rev10 after first observed MediaSession snapshot, HTTP median ~128ms. Missing exact FileInfo ID remains issue. Named track `Букер — Новогодний` cannot be mapped to hashed revision; user reports it remains unresolved in My Wave.
- Source-level read-only diagnostic improvements: `acfd52ff05b8600def8164b6d07af8c64f403b56`. Adds `FILEINFO_IDENTITY_WAIT` timing, `OWNER_EXPORT_SNAPSHOT` to existing diagnostic export, deduplicates ordinary CUSTOMER_CURRENT_SONG identity lines on unchanged revision. No ID heuristics, polling, endpoint, new UI, audio or account changes. Test-only Actions [#49347121017](https://github.com/manufact-test/nomusic/actions/runs/49347121017): SUCCESS.
- **New single signed combined APK:** Actions [#49347304331](https://github.com/manufact-test/nomusic/actions/runs/49347304331), attempt #2 SUCCESS, source commit `4886bafff7df748e8fa6ba4f37fb25f84ba01c72`, artifact `celikom-a1-405-honor50-apk` ID `16786169726`. APK `CELIKOM-A1-405-HONOR50-20261214.apk`, size 71,987,180 bytes, SHA-256 `6205e15090a4989ea06c5697e840496db24bb17672b9bc294589f3dd80320298`, package `pro.celikom.yandex.nativeclonelab`, versionCode `24025542`, owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING only. First attempt failed boot of clean Redroid guest (APEX_FAILURE before app installed), not a CELIKOM APK failure; second job restarted from clean runner and all Android13 Redroid, signer, Gradle, account/passport and artifact tests PASS. No release.
- **Owner instruction:** run My Wave until `Букер — Новогодний` plays and the CELIKOM lower status is still stuck, then **without switching songs immediately export diagnostics** using the already existing button. The new `OWNER_EXPORT_SNAPSHOT` event makes it possible to distinguish missing exact Publisher ID (WAITING) from exact ID already bound but backend status wrong (BOUND), associated with the exact current revision. Do not approve any Android Account/Passport prompt. No uninstall/cache clear/logout. Owner acceptance remains NOT ACCEPTED.

## ТРЕТИЙ HONOR50 owner TXT — P0, 14.12.2026 (приоритет перед старым выводом)

Owner TXT `CELIKOM-A1-Diagnostics-1797270527092.txt` SHA256 `59a4262aa79b96a4280280b8a15d0f018b62d39885ea273e0d6a884cf4fe3e47`, 304972 bytes, 2464 lines. 16 MediaSession revisions; four original FileInfo captures and four successful binds (rev2/4/8/10); last six rev11–16 have **zero** FileInfo capture, bind or presence HTTP. On rev16 `OWNER_EXPORT_SNAPSHOT=WAITING`, publisher ID absent after 11569 ms. Rev4 bound only after 9003 ms. Seven HTTP calls completed; three callbacks APPLIED, four correctly STALE_DROP. Repeated MediaSession digest with different Publisher IDs (rev2/8): do not alias these namespaces. Owner reports 4–5 own songs in My Wave stuck successively, while other songs found their status. No owner acceptance; exact per-song name not in TXT. No runtime patch in this documentation handoff. **Full primary evidence:** `docs/android/A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md`; **implementation spec** `docs/android/A1-405-NEXT-PASS-EXACT-PUBLISHER-ID-IMPLEMENTATION-SPEC-20261214.md`; **ready first message** `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md`. Work same already combined branch, new source proof first; no re-merge, no early status without certified exact Publisher Track ID; frozen audio and account P0 untouched.
