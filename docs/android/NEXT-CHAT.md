# РЕЖИМ РАБОТЫ С 19.12.2026 — ГЛАВНЫЙ Android-чат + ОТДЕЛЬНЫЙ P0-чат

> **АКТУАЛЬНОЕ РЕШЕНИЕ ВЛАДЕЛЬЦА A1-456 (19.12.2026) — ПЕРЕОПРЕДЕЛЯЕТ ВСЕ ПРОШЛЫЕ ФОРМУЛИРОВКИ:** `24025589` **OWNER FAIL / ОТВЕРГНУТА**. Единственный принятый GOLDEN — `24025588`, полное дерево заморожено в `recovery/android-a1-v24025588-golden-source-20261219` @ `09d8a1e3c445b060bcab94e392a094c506823627`, tree `96882028367d6689146ec28aa3fea1199db49713`. Приватный резерв APK/manifest сохранён в Library `/CELIKOM/Android`. **ОБЯЗАТЕЛЬНО сначала читать [A1-456 — rollback и исследование](A1-456-24025589-REJECTED-24025588-GOLDEN-ROLLBACK-HANDOFF-20261219.md), а потом [первое сообщение следующему чату](A1-456-NEXT-CHAT-FIRST-MESSAGE-20261219.md).** Ни одна историческая команда «continue from live HEAD», «считать v89 успешной» или «переносить только 3 P0 Java-файла» более НЕ действительна. Исходная main branch оставлена для истории — новый fix только от whole golden commit. Повторный in-place rollback требует signed versionCode **выше установленной 24025589** и полностью pristine golden sources, не установку старой APK поверх новой.


> **АКТУАЛЬНО НА 19.12.2026 — новый главный UI-чат:** [A1-MAIN-UI-NEXT-CHAT-HANDOFF-20261219.md](A1-MAIN-UI-NEXT-CHAT-HANDOFF-20261219.md). Владелец установил **основную 24025587** и подтвердил: **обычная подмена в ней снова работает**. Не передавать выдуманную отдельную задачу «все подмены пропали». Единственная текущая работа главного чата — обычные UI-правки и следующая **одна основная** APK; Stop/Start P0 полностью остаётся отдельному чату. Ранние записи ниже о v24025586, отсутствии v87, обязательном завершении P0 перед APK и GitHub draft release — **исторические, не выполнять**.



**Актуальные правила параллельной работы:** [A1-PARALLEL-MAIN-AND-P0-WORKSTREAMS-20261219.md](A1-PARALLEL-MAIN-AND-P0-WORKSTREAMS-20261219.md). Ветку GitHub `main` **не использовать как Android-базу**: она сильно расходится с текущим A1 и не содержит NativeCelikomWebPanel и owner build workflow. Основной рабочий Android интегратор — `integration/android-a1-main-app-fixes-20261219`, отдельная ветка исследования звука — `experiment/android-a1-stop-start-p0-20261219`. **Главный чат единственный, кто собирает signed owner-test APK и интегрирует изменения.** Пользователь разрешил промежуточные тестовые APK для UI/других правок даже с открытым P0, обязательно честно помечать `Stop→Start audio P0 OPEN`. Отдельный чат исследует P0, не вносит изменения в интеграционную ветку напрямую, присылает владельцу текст передачи для главного чата. **Эта договорённость заменяет старые указания в этом файле блокировать все APK до P0.**

---

## A1-438 owner decision: iterative research of three Stop/Start approaches (18 Dec 2026)

**Preserved strategy document:** [A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md](A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md). Owner requested to try options **sequentially**, preserving promising subpaths even if a narrow initial check is inconclusive. Priority: (1) always-ready CELIKOM with independent early audible-source policy, (2) original + CELIKOM source *candidates*, single active source, (3) safe future-only source refresh/replacement. This is a research workflow, NOT permission to disable security checks.

**A1-441 first checkpoint COMPLETE / read-only CI PASS:** new `ci/a1_441_future_source_choice_callgraph.py` and four negative tests integrated in [signed original source-compile #50386917104](https://github.com/manufact-test/nomusic/actions/runs/50386917104). Exact FileInfoApi caller: 1; direct source callers: 7; no shared method through four upstream direct-call layers (FileInfo counts `[1,2,2,1,0]`, source `[7,11,11,3,3]`), not truncated. Three source callers are coroutine-shaped and async boundary remains plausible. **Next**: object/field/continuation handoff from original FileInfo response to future source creator and selected pre-first-open choice. This graph is NOT evidence that selected source or audio is repaired. Full Android Java compile PASS, **NO APK**. No production audio files, server, accounts or signer changed; owner v24025586 remains unchanged.

---

# CURRENT HANDOFF — A1-438 continuation: finish P0 then sign private owner APK (18 Dec 2026)

**AUTHORITATIVE FIRST MESSAGE FOR NEXT CHAT:** [A1-438-NEXT-CHAT-FIRST-MESSAGE-20261218.md](A1-438-NEXT-CHAT-FIRST-MESSAGE-20261218.md). Send its full contents as the next chat's first message. Its A1-438→A1-440 complete task and signing instructions supersede the **older** A1-405 "FIRST-MESSAGE" paragraphs lower in this historical file. The old A1-405 docs remain for history, **not** the current task.

**Current:** work in `fix/android-a1-438-start-recovery-panel-stability-20261218` from live HEAD. P1 panel/CTA/status/diagnostics flicker and P2 short Stop/Start feedback are fixed **in source**, not yet owner-shipped. **P0 Start → CELIKOM audible on NEXT approved track is OPEN**, because Stop-era original FileInfo was materialized before Start and has not been re-fetched/rebound; source-first path remains insufficiently proven. Latest signed-original analysis + Java compile PASS [#50377460398](https://github.com/manufact-test/nomusic/actions/runs/50377460398), UI/JVM/JS tests PASS [#50369141116](https://github.com/manufact-test/nomusic/actions/runs/50369141116). **No new APK, v24025586 installed.**

**User explicitly authorizes:** when P0 source fix is implemented and checks pass, build and provide ONE owner-private `UPDATE_EXISTING` APK, `versionCode>24025586`, same `pro.celikom.yandex.nativeclonelab` and identical persistent signing cert; no Play/Store submission. Owner phone sound test remains the final acceptance gate after delivering the signed candidate. Never claim acoustic success from CI alone. Keep private diagnostic out of GitHub. No current-song stop/pause/seek/reselect.

---

# CURRENT — A1-438 Stop→Start next-track audio regression (18 Dec 2026)

**Status:** partial A1-438 source patch + PASS test-only validation. **P0 AUDIO IS NOT FIXED / NO NEW APK.** Do not install an assumed v87, do not claim acoustic success based on mode enabled or CI. The currently installed owner version remains signed `24025586`.

**Current isolated branch:** `fix/android-a1-438-start-recovery-panel-stability-20261218`, forked from the exact v86 APK source `a1a9c348d1da680e40a79421fb099503b668f9fd`. Follow its LIVE HEAD, not a copied hash from this handoff. Do not mix with A1-405 Passport side branch or website/Chrome tasks.

**Full current requirement and evidence:** [A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md](A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md).

**Source-level P0 breakthrough (private original owner diagnostic already read; raw text NOT in GitHub):** Three correlations for songs subsequently approved after Start had already completed ORIGINAL `FILEINFO_REQUEST→RESPONSE_GRANT OWNER_DISABLED→FILEINFO_GRANT UNAVAILABLE` **during Stop**. Later Start acquired new signed grants but had no new FileInfo responses/DTO patch before the prepared original audio played. The original source/DTO was prefetched while Stop was selected; re-enabling control does not magically rebind it. `STRICT_JOIN_STALE` existed on the pre-Stop successful track and is NOT independently root-causal. The exact safe future-only rebind/invalidate boundary must be demonstrated in source and on owner phone; no blind Exo, Cipher, player.stop, seek or current-item reload.

**Implemented in this isolated branch (not shipped):** short-lived session/song/edition-scoped VERIFIED catalogue status cache (without sound grant), stable native popup C repeated opening and CTA state, account-scoped cached permission display with live revalidation for diagnostics export, hidden by default Start/Stop one-line feedback with honest activation error, Java+JS regressions. SHA-256 of encrypted session ciphertext computed only inside the WebPanel scopes UI caches; `NativeOwnerControlPlane.java` stays **blob-identical** to v85/v86 (8b30cdfb02258f2c87cc09afdbb2cb2fbe0f6021). Existing Stop/Start audio behavior untouched. All source code uses existing private backend; no server or Passport changes. Full status/security/JS/JVM test-only workflow [#50365680279](https://github.com/manufact-test/nomusic/actions/runs/50365680279) PASS. This does **not** prove audio, Gradle installation or user UI acoustics.

**Next execution (P0 first):** trace whether a previously STOP-prepared original upcoming source can be safely invalidated/rebound only when it becomes **the next track** (without current playback mutations). Determine positive exact-track/album/edition/owner/period proof, life-cycle safe cache invalidation, network readiness, stale callbacks and no audio pauses; require test for STOP prefetch→START approved without new FileInfo request (currently FAIL). Keep frozen v85 source path and current Stop success. When P0 is genuinely fixed, run owner Gradle, identity/privacy/Passport/JVM/JS tests, then sign ONE `UPDATE_EXISTING` private APK with **versionCode>24025586**, unchanged package/signature, obtain acoustic verdict from owner phone. Never commit private diagnostics or publish Store.

---

## Historical A1-437 / v24025586 release candidate (owner audio verdict superseded; NOT ACCEPTED)

**Owner requirement:** retain owner-audible v85 CELIKOM substitution, stop pausing Yandex, make Start/Stop control **future track replacement only**, not live PCM/source switch; display explicit Russian notice that the already playing song does NOT switch, original / CELIKOM applies from the **next track**. Owner is away; do not request new actions or another device. Private UPDATE_EXISTING APK only, NO Store.

**Branch:** `recovery/android-a1-437-next-track-safe-buttons-20261218`, derived from exact owner-audible A1-435 v85 source. This modifies only TWO Android runtime Java files: `ExitCallsiteWitness.java` (mobile Start/Stop control + isolated persistent intent) and `NativeCelikomWebPanel.java` (mobile UI/DOM-only). Frozen grant, FileInfo, Cipher, player, Exo, local media store, Account/Passport, status/Upload/Suggest classes are **blob-identical** to accepted v65/v85.

**Specific fixes:**
- START only sets an explicit `manual_stop=false` in a **new, isolated v1 preference namespace** (does not import broken 66-84 keys), checks owner entitlement/session via the **existing** auto activation path. It NEVER calls `requestManualCurrentTrackStart`, reselects the current song, seeks, or stops the native player. If current source is already prepared, next-song playback is the safe transition.
- STOP records `manual_stop=true`, increments owner intent generation, revokes future signed grants via `NativeOwnerControlPlane.stop()` and invalidates pending replay/restore attempts. It NEVER invokes `dispatchExactOwnerPlayerStop` or `MediaSession.stop/pause`. Already-open source is **not** forcibly converted mid-song.
- Async owner activation callbacks check intent generation while holding the same lock as final status commit; stale START cannot overwrite a newer STOP. Auto activation checks persisted manual Stop on app restart; default is historical automatic ENABLED for a new installation.
- UI has only Start/Stop, no legacy manual Restore; the upload/suggest and catalogue bits are unchanged. A visible `data-mode-note` below buttons says CELIKOM/original from the next track, not immediately. Header now says neutral `Режим включён/выключен`, not acoustic `Работает`. Native song payload carries `modeEnabled`, and button availability follows the mode.
- Old `restore()` and low-level player code remain **unreachable from mobile UI**, deliberately retained to avoid high-risk audio cleanup. Historical transport tests that expect Player.stop are *not* used as evidence of correct user STOP.

**Tests before signing:** [GitHub validation #50346952039](https://github.com/manufact-test/nomusic/actions/runs/50346952039) **SUCCESS**, includes six frozen Java blob hashes vs v65, Start/Stop safety checks and real embedded WebPanel JS renderer with notices/CTA, plus A1-405 catalogue/status contract. Source and audio current time default untampered; a signed build is still pending. Further checks in owner build: pinned original signed XAPK, Gradle module, published Java/JS tests, Passport/status, persistent signer, `versionCode 24025586`, single APK and `UPDATE_EXISTING`. **No acoustic acceptance from CI.**

**Owner acceptance for v86:** on approved current CELIKOM song press Stop → no pause or track jump; existing song may still play CELIKOM; NEXT song must play Yandex original. Press Start → no current song pause; NEXT approved song should play CELIKOM. Close/reopen panel, restart app, test unapproved song (original), status Upload/Suggest. If delayed source still misbehaves, diagnose specifically; do NOT blindly extend reselect wait or change audio engine.

---
# CELIKOM Android A1 — NEXT CHAT

**Первое сообщение для следующего чата:**  
[A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md)

**Единственное актуальное ДЗ:**  
[A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md)

**Полная история решений и регрессий:**  
[A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md)

## Текущее состояние — 17.12.2026

- Repo: manufact-test/nomusic
- Единственная рабочая ветка: `experiment/android-a1-405-combined-owner-honor50-20261214`
- Последний проверенный HEAD до обновления этих документов: `fd209de4e1c58af5db53aceb4415c612124c8c4a`; обязательно проверить live HEAD.
- Последний status source commit: `98fc50ef8b533cddca74d1d71cc0a5b39c618c28`.
- Status contract tests: `1040df192d90030b2d333e5535ab4f074e8ceebd`.
- APK 24025563 собрана успешно: workflow [#50003206896](https://github.com/manufact-test/nomusic/actions/runs/50003206896), artifact 17092189410.
- Owner сообщает: отсутствующая песня в «Моей волне» — NONE/кнопки доступны (PASS); известная approved-песня CELIKOM — APPROVED/кнопки закрыты (PASS); «Хлоп-Хлоп — Птаха, GUF» — ложный NONE/кнопки доступны (FAIL).
- Для «Хлоп-Хлоп» diagnostic 24025562 доказал: Android artist `Птаха, GUF`, catalog artist `GUF, Птаха`; title/album/duration совпадают. Следующая работа — один exact lookup с обратным порядком ровно двух артистов до текущего ID fallback.
- Не удалять current-ID fallback целиком: он нужен для рабочего My Wave missing-song сценария. Не возвращать старый широкий permutation/case experiment и fake fixture.
- Последний явно подтверждённый владельцем слышимый audio PASS — 24025560. Аудиокод заморожен; 24025563 не проходила отдельное owner audio acceptance.

## Главные ограничения

Не менять audio/FileInfo/Cipher/source setter/renderer/MediaSession producer/grant cache/reselect/playback; A1-404 UI/buttons; Account/Passport P0; Windows/Chrome; original Yandex; production server/DB; payments/release. Не делать whole-branch rollback, новые ветки/PR, очистку данных или серию промежуточных APK. Raw owner TXT не коммитить.

**Главное:** исправить только точное сопоставление двух артистов в status-only metadata resolver, сохранив My Wave и все уже работающие сценарии. Не начинать новую диагностику и не собирать APK до полного тестового и compile gate.

### A1-438 continued execution (18 December 2026, follow-up)

- **Correction/discipline:** source-level evidence indicates disabled-mode FileInfo preloads for three future sources; proof of signed grants after Start does **not** make already-materialized original FileInfo/MediaSource selectable as CELIKOM. There is NO proven safe future-only original source invalidator or rebind method in the frozen player code. Do NOT patch already-consumed FileInfo DTOs asynchronously, force current-source reprepare or loosen first-open edition/current-queue proof just to deliver a build. P0 remains OPEN. This constraint is why NO owner APK has been released.
- Executed full Android Java source compile from pinned private XAPK, no APK/signing: [#50367538780](https://github.com/manufact-test/nomusic/actions/runs/50367538780) PASS (an earlier snapshot of the isolated A1-438 panel patch). The latest A1-438 source-compile workflow automatically re-runs on every module change; always check latest run before claiming current compile PASS.
- Follow-up panel hardening: initial auth/me cannot hold the C popup indefinitely under slow VPN; 1800ms fail-closed fallback with one-shot reveal and dedicated 24px diagnostic slot, while role verification may complete later. A new Start UI probe reads only native `control.enabled()` at bounded intervals; it never re-queries auth/me, never touches player/network/audio, ignores stale Stop/Start generations and reports a short **unable-to-confirm** error instead of endless connecting. A missing native session gives immediate error. The source of truth for successful Start is still native owner activation, not proof of audible CELIKOM.
- Status/audio/catalogue/JVM/JS/privacy regression validation on the post-probe path [#50368399120](https://github.com/manufact-test/nomusic/actions/runs/50368399120) PASS (prior to the immediate no-session UX tweak), while the newest validation and module compile runs must be consulted after each commit.
- **No new owner build authorized** until source-owned future track rebind has concrete non-current-source evidence + deterministic tests. Do not edit frozen owner/fileinfo/cipher decoder code speculatively. v24025586 stays installed on owner HONOR 50; no delete/cache wipe/second phone/Store.


### New source-first proof discrepancy: explicit NO-GO without selected issuer evidence

In frozen `ExitCallsiteWitness.java` at real `lLb.if(dA9,QAa,Of6,gA9)` boundary, `signedChildCallProof` is pinned to the **parent Of6 passed into the original function** (`chain.getArg(2)`). The exact original returned `Ir8` may hold a **distinct derived Of6**, independently read via `Native120Mode0Ir8ChildBridge.originalDerivedOf6OfSignedChild`. However `Native120LiveChildFactory120.prepare` currently demands `signedProof.item==derivedOf6`, a contradiction for a genuinely distinct signed child. This is a concrete source-level gate discrepancy, not an inference from the `OWNER_DISABLED` events. It may explain `DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING` for otherwise valid host shape, but **does not alone prove a selected alternate**: in the same owner trace, the selected first-open reports `MODE0_CURRENT_ITEM_EXACT_CHILD_FACTORY_SELECTED_OF6_NO_ISSUER_ED` and `DEFERRED_ADMISSION_REJECTED`, lacking independent issuer Album/Edition grant evidence. The owner-audible pre-Stop route was normal FileInfo DTO→Cipher, not independently proven to use this dormant class-backed factory.

**Decision:** do not “fix” the parent/derived equality by relaxing trusted proof or enabling dormant source-first Exo interception without simultaneously proving original parent→derived invocation identity, exact active setter+selected Period/queue, signed owner grant and issuer album/edition **before first-open**. Otherwise it can route the wrong song and cause playback regression. The P0 inability to revive **preselected stop-era original FileInfo** remains unresolved and cannot be reclassified as solved by correcting this auxiliary structural inequality alone.

**Latest green test-only run:** [#50369141116](https://github.com/manufact-test/nomusic/actions/runs/50369141116) tests status, Node JS, Java, HTTP fixture, privilege/Passport; unchanged frozen audio/owner contracts. Android module compile via pinned XAPK [#50368399094](https://github.com/manufact-test/nomusic/actions/runs/50368399094) successful (source snapshot before most recent panel change). Latest source compile may run separately; do not assume future commits compiled.

**Reminder:** historical A1-413 retained DTO, A1-414 upper-level reprepare/reload NO-GO, A1-416 Stop response dedupe and exact A1-425 v67 rollback all failed owner acoustic acceptance or were source-only NO-GO. Do NOT repeat these as an untested “fix”.

### A1-438 18 December 2026 verification checkpoint (source branch, no APK)
- Most recent **test-only CI PASS** [#50369141116](https://github.com/manufact-test/nomusic/actions/runs/50369141116), includes actual JS WebPanel renderer, JVM catalogue-status regression including popup reopening, HTTP, A1-392/393/396/397, frozen A1-437 owner control assertions, Passport/privileged diagnostics contracts.
- Most recent **full Android Java compile PASS** [#50369140864](https://github.com/manufact-test/nomusic/actions/runs/50369140864) using exact private pinned signed Yandex XAPK. It creates **no APK** and does not run phone playback; compilation alone cannot validate sound.
- GitHub compare vs installed v86 APK source shows changes only to `NativeCelikomWebPanel`, `NativeWindowSongPresence`, JVM/JS/static tests, docs and two CI workflows. `ExitCallsiteWitness`, `NativeOwnerControlPlane`, FileInfo/Exo/Cipher and the frozen audio path are **unchanged**. Never claim these UI changes repair Stop→Start audio.
- **Release hold:** P0 next-track audible return remains OPEN. Existing STOP-preloaded original FileInfo consumed while owner disabled is not automatically re-fetched/rebound by START. One safe future-only invalidation hook has not been demonstrated from pinned original, and historical source reprepare, retained DTO, dedupe and exact rollback were rejected acoustically. Owner v86 stays installed; DO NOT publish or suggest a v87 file exists until a source-level fix, signed UPDATE_EXISTING artifact, and owner acoustic acceptance.


### A1-439 signed-Yandex future queue invalidation audit (18 December 2026)

**Read-only signed six-DEX audit PASS / P0 still OPEN.** Existing original media3 queue census was run through a NEW fail-closed classifier, with pinned original Yandex 2025 XAPK and no music, file names, private field names, track IDs or URLs exported. The private code examines current/front holder mutation distinctly from opaque other queue slots.

- Source: `android/native-yandex-hooklab/ci/a1_439_future_only_queue_rebind_audit.py` and unit tests `test_a1_439_future_only_queue_rebind_audit.py`; integrated into the full compile-only workflow. [Run #50375185569](https://github.com/manufact-test/nomusic/actions/runs/50375185569) **SUCCESS** including PINNED signed-original queue audit, Java source compile and no APK.
- Real signed audit: **13 queue methods**, of which **4 directly write the front/current slot and are unsafe to assume future-only**, **2 write another opaque queue slot (candidate for investigation, not verified future)**, **7 have no direct holder slot writes in the bounded census**. The first audit emitted only hashed method tokens. A second refinement includes bounded writes to the original holder's successor link; treat them as equally unproven, not as proof of cache invalidation.
- **Disproof of the shortcut:** even a safe future MediaPeriod truncation does **not** by itself establish a fresh original FileInfo response or newly selected source. Stop-era original FileInfo was already consumed. The existing accepted audio path only patches an original 2xx FileInfo response with approved MP3 and bypasses its Cipher marker; Exo source/queue release alone does not re-run the original upper FileInfo API or reselect a new URL. Until an exact publisher-owned path from a FUTURE queue reset to fresh FileInfo→new selected source and no current-player interruption is proven, do NOT call these opaque candidate methods.
- Signed v86 is retained; no user APK generated or published. A1-438 panel status, diagnostics, mode feedback code remains unshipped; P0 continuation requires original upper-level future source/MediaItem cache invalidation/rebind, not more status checks or a mere backend grant.


### A1-439 direct raw-owner log and signed queue audit — decisive 2026-12-18 checkpoint

Private owner diagnostic `CELIKOM-A1-Diagnostics-1797618559446.txt` was re-opened *as an authorized private Library file*, without copying any raw TXT to GitHub. Its raw stream confirms three original FileInfo responses were already handled during STOP: `DC24…` at elapsed 132676102, `F94F…` at 132677394, `F14B…` at 132681469, each with `RESPONSE_GRANT=OWNER_DISABLED` / `FILEINFO_GRANT=UNAVAILABLE`. Manual START at about 132684… → owner ENABLED → new signed RESOLVE and RANGE for those exact prior request correlations, but no fresh FileInfo response/DTO patch. Selected next source later had `MODE0_CURRENT_ITEM_EXACT_CHILD_FACTORY_SELECTED_OF6_NO_ISSUER_ED`, first-open UC2 offset=0/position=0, `EXACT_SELECTED_CHILD_PERIOD_FACTORY` structural proof but `DEFERRED_ADMISSION_REJECTED` and `CODEC_CONFIG=AAC_NO_RECENT_CIPHER`. This is a corroborated selected first-open source admission failure, not a merely stale UI label. User acoustic result remains authoritative.

The refined original Yandex signed queue census and actual Android Java compile completed [#50376382005](https://github.com/manufact-test/nomusic/actions/runs/50376382005) **PASS**, with **no APK**. Two nonfront/nonselected queue slot writers were found: 17- and 25-instruction methods, **neither accepts a holder argument, neither directly calls a holder/queue method, neither mutates a bounded holder successor link**. They are *not* demonstrated safe future-MediaItem reload operations, even if they mutate opaque queue state. All 4 methods writing front/current queue slots remain unsafe for this task; other 7 methods have no direct selected-slot write in the census. **Do not hook/invoke these candidates** just to force original source regeneration. Exo `MediaPeriodQueue` may hold periods of the same prepared Source and an Exo queue mutation is not a guaranteed upstream Yandex `FileInfoApi` refetch. P0 remains OPEN pending exact upstream Yandex track/MediaItem source re-creation with true fresh FileInfo after Start, without stopping current playback. No audio runtime patch, signer action, source reprepare, APK, cache wipe or Store release performed.


### A1-440 independently signed upper FileInfoApi-to-original-Source callgraph — 2026-12-18

**Full isolated CI and Android source compile PASS (NO APK)** [#50377460398](https://github.com/manufact-test/nomusic/actions/runs/50377460398). New audited source: `ci/a1_440_fileinfo_upper_source_edge_audit.py` plus negative unit tests `test_a1_440_fileinfo_upper_source_edge_audit.py`, inside pinned signed 16-split 2025 Yandex original, six DEX, no raw private DEX/URLs/member names reported. The actual original FileInfoApi has **1 direct callsite method**; the independently verified native original source construction/selector classes have **7 direct source-construction/selection caller methods**. The sets have **0 same direct methods** and **0 single-hop common parents** in this bounded callgraph. It does NOT prove no more-distant or asynchronous FileInfo→Source path; it definitively does **not** locate a safe first-party future-only refetch/rebind. `A1_440_NO_VERIFIED_FUTURE_FILEINFO_REBIND` is a scoped evidence verdict, not a proof of impossibility.

This confirms the immediate P0 blocker: after Stop, future original FileInfo DTOs were consumed; enabling CELIKOM signed entitlement and grant alone cannot cause a new genuine Yandex FileInfo request, and the original source may continue in AAC. None of the 13 audited Exo queue methods proved the missing upstream callback either. **Do not** invoke an opaque queue mutator, restart/reselect current Player, mutate an already-consumed FileInfo DTO asynchronously, override Cipher/AAC or weaken publisher edition/source identity just to get a new APK. Next technically justified work is an original upper Yandex FileInfoApi caller coroutine and *indirect* Track→Source producer chain, beyond direct/one-hop; require an exact future-only source refresh callsite with original FileInfo refetch and selected positive audio before granting an APK.

**A1-438 status after all tests:** P1 stable C panel/status/privileged diagnostics and P2 short mode feedback have code/test changes on isolated branch (not shipped). P0 Stop→Start audibly CELIKOM on next already-prefetched approved track remains **NOT IMPLEMENTED / OWNER FAIL**; no safe signed owner APK was built, installed, published or submitted. Installed owner remains v24025586. The full audio/native runtime files remain byte-for-byte unchanged relative to owner APK source. Do not label `ENABLED`, successful Android compile or raw queue audit as sound fix.
