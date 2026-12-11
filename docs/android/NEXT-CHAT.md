# A1-366 ACTIVE (11.12.2026) — supersedes older A1-365 notes

User supplied screenshot of the **REAL DESKTOP CHROME EXTENSION** and explicitly requires exact parity BELOW the already-good Android header (X, green dot, CELIKOM, status). Desktop order: Start+Stop **SEPARATE AND SIDE-BY-SIDE** → Restore original → Upload version → Suggest song → promo/access → current song/version → account → support → admin-only Save diagnostics.

**A1-366 source changes, not owner runtime acceptance:** NativeCelikomWebPanel no longer deletes Stop from copied HTML, MOBILE_CSS uses two columns, native JS no longer flips one Start/Stop action nor injects “Повторить проверку версии”. Upload/Suggest remain clickable even if presence pending/unknown; actual submit still fails closed until exact live `none`, track pin/duration/rights. Account-change/logout hides admin diagnostics; two SHA256 email allowlist entries + fresh authenticated /auth/me both on visibility and export; admin check after WebView page ready. NativePublisherTransport **never calls publisher pause/stop** on CELIKOM Stop. Both Stop/Restore revoke CELIKOM grants first and request verified same-track MediaSession `playFromMediaId` or `prepareFromMediaId`+`play` if advertised; fallback requires user to restart same Yandex song. No proof of seamless switch or original audio until HONOR 50 listening. Status failure diagnostic now records finite error code, no secrets. Frozen MAINLINE-1 audio SHA `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` **untouched**, global main code untouched.

**Read first:** [A1-366 implementation and unverified limitations](A1-366-DESKTOP-EXTENSION-PARITY-STOP-RESTORE-AND-ADMIN-DIAGNOSTICS-20261211.md), [owner Russian one-song checklist](A1-366-OWNER-HONOR50-TEST-INSTRUCTIONS-RU.txt), then older operating rules. Isolated UI JDK policy [#48767813202](https://github.com/manufact-test/nomusic/actions/runs/48767813202) PASS. Full compile/ARM13 outcome to be verified on final export CI. New private APK **must be uniquely named A1-366** and delivered only from verified new run, signer SHA & `UPDATE_EXISTING` and draft receipt; historical A1-362 runtime-gate JSON is build infrastructure naming, not actual source. A1-363 rejected. Prior A1-365 APK is also **NOT** the requested revised UI. No upload/suggestion/support sends, uninstall, account reset or product publish.

---

**A1-365 BUILD RESULT — verified:** private owner-only DRAFT [run #48738824828](https://github.com/manufact-test/nomusic/actions/runs/48738824828) SUCCESS with explicit owner manual test override of **native NO_GO** (0/25 resumed, no fatal crash); **NOT ARM13 runtime acceptance**. New APK asset **864352218**, 71,942,124 bytes, SHA-256 `a5020352fa9a5e0ebaded4b53dc425a6d05ae9e850f054d8e9e085cf51bdc2c5`, package `pro.celikom.yandex.nativeclonelab`, signer cert `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` verified, UPDATE_EXISTING only. [Private draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-f9ca3b772fbc12d9e847), source SHA `95fc4163ffec5df586828c99df535d897777a7a1`; historical A1-362 asset filename is misleading but BUILD-PROVENANCE identifies fresh A1-365 code. Prior A1-363 REJECTED still. **HONOR 50 real UI, Stop/Restore, music, notification and authenticated version status still PENDING owner acceptance.** Full receipt/details in A1-365 doc; do not rebuild or distribute second APK before this one is tested.

# A1-365 ACTIVE HANDOFF — 11.12.2026 (priority over older A1-364 below)

Read [A1-365 — guarded publisher transport, live API and private owner-test](A1-365-GUARDED-PLAYER-TRANSPORT-LIVE-API-AND-OWNER-TEST-20261211.md), then original operating rules and A1-364. Repository `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Last repaired Java code `f6c126971f710085f6e58e28e6a625cae970c171`, source-inventory guard fixed `058b8bac441aeefafb0aedcd8c7ac78debd45c71`, one owner-authorized private export source **`95fc4163ffec5df586828c99df535d897777a7a1`**. Workflow [#48738824828](https://github.com/manufact-test/nomusic/actions/runs/48738824828); **VERIFY RESULT FIRST** — at creation JVM PASS, ARM13 in progress, no APK released yet. All earlier [#48738662153](https://github.com/manufact-test/nomusic/actions/runs/48738662153) export failed on old hardcoded 38-class inventory, fixed to 39 without weakening other gates. Frozen audible baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` unchanged, `main` unchanged, old A1-363 REJECTED.

**New P0 behavior (code, not HONOR confirmation):** distinct Stop = disable CELIKOM grants + guarded publisher MediaSession pause/stop. Restore = disable grants + only if exact active publisher MediaSession Track ID and ACTION_PLAY_FROM_MEDIA_ID, request playFromMediaId for current advertised ID. Strict fallback to manual reopen; never claim acoustically restored from command dispatch. UI and notification text cleaned. Full Java module compile [#48738551120](https://github.com/manufact-test/nomusic/actions/runs/48738551120) PASS; UI contract [#48738551271](https://github.com/manufact-test/nomusic/actions/runs/48738551271) PASS. Live production API unauthenticated GET exact `tracks/version-status` yields 401 while nonexistent control route yields 404 ([#48738572797](https://github.com/manufact-test/nomusic/actions/runs/48738572797) PASS). **Authenticated Android user version status still unproven**. Never fake `none` or send a request/upload without owner explicit action. New draft APK only if exact run's JVM, ARM13/manual owner gate, signing, installed cert, build provenance, and draft completion pass. Workflow retains legacy A1-362 asset filename: distinguish by fresh run ID and BUILD-PROVENANCE source_commit `95fc4163...`, NEVER deliver old A1-363. Do not clear existing account/session or reinstall.

---

# ГЛАВНЫЙ HANDOFF — A1-364, 11.12.2026: СЛЕДУЮЩЕМУ ЧАТУ ДОДЕЛАТЬ И ДАТЬ APK

**Не продолжать старый A1-363 release; он отклонён пользователем.** Отдельный свежий подробный документ: [A1-364 — owner rejection, repairs, remaining blockers, APK handoff](A1-364-OWNER-REJECTED-ANDROID-UX-REPAIR-AND-APK-HANDOFF-20261211.md). Этот блок имеет приоритет над всем, что ниже в NEXT-CHAT.md.

- **Repo:** `manufact-test/nomusic`. **Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. **Последний CODE:** `4c242c5c5a5232fb53fbd0dc3a34e5ac8841b406`. На этой ветке после него появились только docs-коммиты: прочитать actual HEAD перед изменениями. **FROZEN audio:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Backup owner-accepted: `backup/celikom-a1-pre-362-owner-accepted-20261210-9e691b` → `9e691b709e37772e0f91a13342847a021f918029`. **Android dev branch** на `d294a17addb29bcf446dac88e1aa66004afcb719` (непринятый ремонт туда намеренно НЕ promoted); **global main** отдельный, не трогать.
- **Владелец:** скриншоты реального HONOR 50 доказали, что A1-363 UI и Stop/Restore **не работают как в расширении**. Он просит **следующий чат** доделать, сверить дизайн/события с `extension/popup/popup.html/css`, `extension/src/popup/popup.ts`, и выдать **одну новую приватную APK для обновления поверх существующей установки**. Старый [#48668332616](https://github.com/manufact-test/nomusic/actions/runs/48668332616) — REJECTED, не выдавать повторно. Никакого production release/deploy.
- **Уже поправлено только в коде (не на телефоне):** rounded WebView, плотные шрифты/кнопки и кастомный маленький picker формы поддержки, отображение disabled Suggest/Upload во время unknown, ручной recheck версии, HTTP ошибка 404/429/5xx/network, свёрнутый server-white-listed diagnostics report, live Start/Stop label, смахиваемое/отменяемое уведомление при Stop/MediaSession STOPPED/NONE/ERROR. Не заявлять, что это уже runtime PASS.
- **Критическое P0 №1:** `stop()` и `restore()` в `ExitCallsiteWitness.openBrandedCelikomPanel` сейчас функционально один `control.stop()`. Встроенные/буферизованные CELIKOM bytes продолжают звучать. Найти фактическую безопасную точку **оригинального publisher-player restart/reprepare** и получить корректную Stop/Restore семантику на текущем треке без слепого seek/skip и изменения FileInfo/Cipher/AudioTrack. Не лгать пользователю, что Restore оригинал работает, пока это не доказано.
- **Критическое P0 №2:** server-version-status исходно существует, но на HONOR 50 возвращался unknown. Установить причину на реально обслуживающем API (без персональных данных), добиться verified `none` и фактически работающих Suggest/Upload форм/шторки. `unknown/checking/pending/approved` никогда не допускает отправки. Проверить API/роутинг/действующий server deployment, не менять его без отдельного разрешения.
- **Остальное:** notification lifecycle после закрытия Yandex, Android UI во всех состояниях, support report whitelist и compact list, promo button, 3-way song sync A→B, scroll до Send при клавиатуре, account provenance без logout/clear data. Не отправлять настоящий support ticket, track suggestion или audio upload без явного действия пользователя.
- **CI на последнем CODE `4c242...` при проверке:** isolated UI #48736605534 PASS, #170 full compile #48736605478 PASS, no-export owner workflow #48736605499 PASS (*не APK, runtime gate отдельно*); x64 #48736605598 queued, ARM13 differential #48736605399 in_progress — перепроверить. Новый APK ещё НЕ выпускался. Все repair-коммиты отмечены `[static-only]`. Подпись/имя пакета/owner app data не менять.
- **Порядок:** сначала прочитать регламент, [A1-364](A1-364-OWNER-REJECTED-ANDROID-UX-REPAIR-AND-APK-HANDOFF-20261211.md), A1-363 и A1-362; потом ref/CI, P0 fixes, narrow tests, один owner-approved PRIVATE/DRAFT build/export, provenance+signer+SHA256, дать ссылку на **новую** APK и короткую инструкцию HONOR 50. Не заставлять заново гонять весь альбом; не считать CI SUCCESS = owner runtime GO.

---

> **Follow-up after A1-364 patchset:** source-only last UX fix `4c242c5c5a5232fb53fbd0dc3a34e5ac8841b406` ties the dynamic Start/Stop label to live `connectionStatus` after async auth/start responses; `8b11032115342a42c6fb45e3b9ff74f52691147e` cancels CELIKOM shade also when manually stopped. Neither changes already buffered audio. Full compile/ARM13 and owner runtime still pending, **NO NEW APK OR OWNER ACCEPTANCE**. Keep the explicit Stop/Restore blocker listed below.

# A1-364 — rejected A1-363 owner APK, real HONOR 50 screenshots, UX repair IN PROGRESS (11.12.2026)

**Owner rejected the previously delivered A1-363 APK. NEVER call A1-363 owner-accepted or deliver that draft again as a fix.** Owner screenshots show: Start/Stop toggles but stopping or restoring original does not immediately change the already-loaded CELIKOM song; Android shade persists after closing Yandex and is not dismissible; no Suggest/Upload because current version state is unknown; native Android support-select popup uses enormous OS text; promo activation button oversized; popup corners square; song report had empty diagnostics. The current visible song in panel/Yandex was consistent, so do not claim that every song mismatch remains or that the audio route is broken.

**Latest code under repair:** working branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; read its live HEAD, starting repair code `84f455cc2ca14dd0c4f502913eeb903db8808962`, latest code at this checkpoint `7aa97831759c0b79771cdb210a5c718d91b65451` (may have docs-only commits on top). The global `main` is untouched. Frozen audio baseline and owner backup `backup/celikom-a1-pre-362-owner-accepted-20261210-9e691b` unchanged. The separate `development/celikom-android-a1-mainline-1-20261211` may lag this experimental repair; do NOT blind-merge.

**Actual code edits, not owner-tested:** `NativeCelikomWebPanel`: Android WebView rounded outline; mobile button/form typography; in-panel compact selectors for support-kind and song-category (canonical extension values unchanged); version recheck control and visible *disabled* Suggest/Upload on unknown/checking status, never bypass version `none` gate; server-white-listed song-report diagnostics attached from same exact song snapshot. `NativeCelikomNotification`: no longer ongoing/unswipeable; cancel whenever no active song; optional `Проверить версию` action when presence unknown/checking. `ExitCallsiteWitness`: read-only publisher MediaSession playback state STOPPED/NONE/ERROR hook to clear song status and shade, without modifying original MediaSession return or playback; categorized version-check failure. `NativeOwnerControlPlane`: classify HTTP 404/429/5xx/network, song-report diagnostics conform to PHP `server/src/Support/SongReport.php` whitelist; never send raw logs, credentials or email. `NativeCurrentSong`: fail-closed version failure labels and unit cases.

**CRITICAL STILL OPEN:**
1. **Stop/Restore:** both mobile actions originally called `control.stop()`; native FileInfo-swapped/decoded audio already buffered cannot be instantly restored by revoking future grants. This has NOT been solved by the UI edits. Do NOT claim current-song original restoration or stop works; don't blindly seek/skip/rewrite frozen FileInfo/Cipher/AudioTrack. Need proven publisher control dispatch for safe current-song reprepare, and one real device validation.
2. **Version endpoint:** server source `server/src/Application.php` GET `/api/v1/tracks/version-status?service=yandex&track_id=<numeric>` is valid and returns `none|pending|approved`. Actual production response on HONOR 50 was unknown/error and cannot be inferred from playing audio. New source exposes safe error categories + recheck; **do not force-enable Suggest/Upload**. Verify server deployment and exact error without credentials/private emails; owner device network diagnosis if necessary.
3. **Shade shutdown:** cancellation on stopped MediaSession implemented STATIC ONLY. Confirm on HONOR 50 (close Yandex, pause, background, normal stop, full force exit). Native Android/HONOR Notification.Builder still owns exact color/header alignment; don't call exact right alignment fixed.
4. **Support report:** old report carried `diagnostics:{ }`; now only server-accepted `enabled`, `phase`, `controllerPresent`, `durationMs`, not full desktop extension diagnostics. Confirm server acceptance on safe mock, NOT by posting actual ticket without owner permission.
5. Full Android UI screenshot parity, font sizes, custom selectors, scroll and rounded corners are **NOT device-tested**.

**CI status when editing:** isolated account/UI contract `#48736302602` PASS for repair head `7aa978...`; full scoped module compile, ARM13/x64, JVM still running/queued. Read fresh run status. All repair commit messages include `[static-only]` to PREVENT a new private APK export. DO NOT hand over a new APK until open blockers are closed and honest CI+owner test gates are satisfied. Existing successful A1-363 owner APK draft is *rejected*; it is not this repair source.

**Immediate continuation:** inspect CI failures, repair only narrow issues, decide Stop/Restore policy based on real native MediaSession proof (not guess), check production version endpoint vs source/deploy, finish one cohesive owner-verified UI test and then one private unpublished APK if safe and warranted. Do not change global main, package identity/signing, audio kernel, deploy/payment/admin or accounts.

---

> **АКТУАЛЬНО: owner explicitly requested A1-363 APK, 11.12.2026.** Единственный согласованный *private owner-test* export запущен commit `7699de04f554773f2f4fb9271fe49b8ec4943b1d` с существующим signer/package identity и [`export-mainline-1` + `owner-approved-a1-362-test`] CI tokens. В исходниках UX тот же checkpoint `7cc27a2c75b0c47670d9dcff4f1a767189622cbc`, остальное docs/workflow-marker. Воркфлоу `#48668332616` ([Actions](https://github.com/manufact-test/nomusic/actions/runs/48668332616)), *не* выдавать APK от `#48666419494`: он был запущен без export marker и не может стать финальным файлом. Новая выдача должна быть только unpublished **DRAFT** с `BUILD-PROVENANCE.json` source_commit `7699de04...`, signer проверен, mode `UPDATE_EXISTING`, собственный checksum. В workflow пока исторические название A1-362/имя APK, но актуальные source/UX A1-363 проверяются по provenance, не по filename. Никаких дополнительных сборок без установленной причины отказа. В случае NO_GO эмулятора не объявлять runtime PASS. 
>
> **Аккаунт — source-level security finding:** `NativeOwnerSession` использует app-private `celikom-a1-owner-session` + Android Keystore AES-GCM; создание refresh token происходит только после explicit `auth/login` или `auth/verify-email`, затем `auth/refresh` требует *уже существующий* valid stored refresh token. `NativeCelikomWebPanel.snapshot()` выводит email только после настоящего authenticated `auth/me` (не из Yandex/Google account, не из APK-default). При UPDATE_EXISTING session persist, свежая чистая установка не получает email из apk code. Прямых автологина и кросс-аккаунтной привязки в проверенном коде нет. Доказать, когда владелец лично вошёл на HONOR 50, без read-only data/audit on phone/server невозможно. Не стирать данные, не выходить из аккаунта, не печатать email/token.
>
> **UI parity mapping / необходимые device gates:** Chrome canonical `extension/popup/popup.html/css` и actual `extension/src/popup/popup.ts`, `extension/src/popup/version-status.ts`, `extension/src/auth/access-status.ts`. Android user-requested deviation: один Start/Stop toggle, отдельно Return original. `promo`+allowed+`valid_until=null` ⇒ «Промокод · доступ навсегда». Version `none/pending/approved` labels exact из extension; `unknown/checking` никогда не разрешают Suggest/Upload. Current-song id и revision должны совпасть в Yandex media card, панели C и CELIKOM shade на HONOR 50; проверить после A→B и Pause/Resume. Notification compact title — artist без дубликата, connection subText placement зависит от Android OEM и требует visual check. Panel scroll до «Связь с поддержкой» → «Вид обращения» и keyboard insets. Никаких real suggest/upload/support send при smoke-check без отдельного разрешения.
>
> **Текущий CI snapshot:** `#48666419510` isolated UI PASS, `#48666419662` JVM PASS, `#48666419758` full module compile PASS. Clone-alone ARM13 `#48666419429` FAIL with `CLONE_ONLY_MASTER_KEY_INIT_OR_MAIN_NO_GO` (owner phone unaffected, reason to preserve NO_GO). x64 `#48666419536` and initial no-export owner run `#48666419494` were still active; **final required** privately approved export is `#48668332616`. Confirm actual conclusion and runtime JSON before communicating ready. 
>
> ---
>
> **АКТУАЛЬНЫЙ HANDOFF — A1-363 code checkpoint, 11.12.2026; source checked, owner device acceptance OPEN.**
>
> - Репозиторий `manufact-test/nomusic`; рабочая ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
> - Последний кодовый коммит: `7cc27a2c75b0c47670d9dcff4f1a767189622cbc` (5 файлов: ExitCallsiteWitness, NativeCurrentSong, NativeCelikomWebPanel, NativeCelikomNotification, NativeCurrentSongTest). Перед работой проверить live HEAD: после code checkpoint могут появиться docs-only commits.
> - Основная **Android development** ветка (отдельная от глобального main) создана и fast-forward закреплена на этом коде: `development/celikom-android-a1-mainline-1-20261211`. Глобальный `main` не тронут: 6813 ahead/3905 behind относительно A1 рабочей ветки на pre-fix docs HEAD; никакого merge/reset/force-push.
> - Сохранена прежняя owner-accepted source `9e691b709e37772e0f91a13342847a021f918029` в отдельной ветке `backup/celikom-a1-pre-362-owner-accepted-20261210-9e691b`. Это отдельный неизменяемый Git commit, ветка административно не protected / это read-only convention, не обещать техническую защиту от удаления.
> - Аудио baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` FROZEN. FileInfo/DTO/Cipher/AudioTrack/decoder, package id и signer не меняли, production deploy и публикации не было.
>
> **Исправления в SOURCE, не считать owner device PASS:** native State публикует монотонный revision также для cleared song; ответы version-status и metadata callback привязаны к revision, запоздалый callback уже inactive MediaSession не выбирает песню; WebView игнорирует старый revision. В Android runtime HTML теперь **одна** кнопка Старт/Стоп, «Вернуть оригинал» отдельно; исходный canonical extension CSS остаётся неизменённой embedded копией. Root WebView прокручивается по высоте. Promo lifetime caption точный из `extension/src/auth/access-status.ts`: «Промокод · доступ навсегда» только при allowed+promo+valid_until===null. Статусы версии заимствованы из `extension/src/popup/version-status.ts`; unknown больше не называется «пока не проверен». Suggest/Upload разрешены только после signed-in + exact current track + API `none`, без доверия к unknown/checking/pending/approved. Notification — header «Яндекс Музыка • CELIKOM», один `Название — Исполнитель`, connection subText, никакой отдельной duplicate song/version line; цвета notification контролирует ОС, не заявлять pixel-perfect до устройства.
>
> **Проверка сессии по коду:** `NativeOwnerSession` читает encrypted `celikom-a1-owner-session` SharedPreferences с Android Keystore AES-GCM; Android `UPDATE_EXISTING` может сохранять данные. Сохранение токенов идёт после явного login/verify и по refresh ранее существующей сессии; независимой автоматической привязки почты в исследованном коде не нашли. Но конкретное происхождение уже подключённого аккаунта на HONOR 50 по исходникам не доказано. Никаких logout/clear-data, токенов или raw email в logs.
>
> **CI по `7cc27a2...` (snapshot во время выполнения):** UI/security isolated #48666419510 PASS; native observer JVM #48666419662 PASS; #170 module compile #48666419758, x64 full compile #48666419536, ARM13 #48666419429, consolidated owner-test build/runtime #48666419494 — STARTED/IN PROGRESS. Перепроверить их финальный conclusion и runtime gate **перед** выдачей новой APK. У workflow #48666419494 может быть единственный PRIVATE owner-test artifact, не запускать второй сборочный цикл без необходимости. Не путать workflow success с manual-owner GO.
>
> **Следующие действия:** 1) проверить четыре незавершённых CI (logs при fail) и при необходимости один узкий code-fix; 2) проверить provenance/signature/package identity единственного owner-test APK, если artifact создан; 3) на HONOR 50 за один walkthrough проверить Yandex card ↔ C ↔ notification при A→B и Pause/Resume, одним toggle, visible Suggest/Upload лишь при API none, отсутствие duplicates и scroll до «Вид обращения»; 4) подтвердить сохранённую сессию без изменения аккаунта/секретов. Не отправлять реальную заявку/файл. После итогов обновить A1-363 docs и новый handoff.
>
> ---

> **ГЛАВНЫЙ HANDOFF — A1-363, 11.12.2026.** Продолжать с текущей ветки, не начинать проект заново.
>
> Репозиторий: `manufact-test/nomusic`  
> Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
> В начале обязательно получить live HEAD ветки; A1-362 code checkpoint: `1081349a512e3c2b121e4a9d694655b9a422cf8a` (на 7 commits позже указанного ранее `db53db7...`; все последующие commits на момент передачи — docs-only)  
> Owner-accepted audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN  
> Previous owner-accepted APK source: `9e691b709e37772e0f91a13342847a021f918029`  
> Current A1-362 owner-test source: `1081349a512e3c2b121e4a9d694655b9a422cf8a`
>
> **Что уже произошло:** A1-362 PRIVATE/DRAFT APK установлена на HONOR 50 через UPDATE_EXISTING. На скриншоте музыка играет; Yandex media card и CELIKOM notification показывают «Пушка — 10AGE». Не повторять полный альбом. Внутренний CI runtime gate всё ещё `NO_GO_MANUAL_OWNER_TEST` (0/25 resumed observations, fatal crash/main exit не наблюдались); workflow #48654800659 attempt 2 success не равен runtime PASS.
>
> **Найденные проблемы на устройстве:** panel C показывает другой трек («Как в 2010 — Татем, Ямы Восточный Округ»), тогда как Yandex media card и CELIKOM shade показывают «Пушка — 10AGE»; в панели две кнопки «Работает» + «Стоп» вместо одного Start/Stop; отсутствуют Suggest/Upload; неверно/непонятно показаны owner promo и version status; panel не scroll-ится до Support → «Вид обращения»; account уже подключён, происхождение auth session неясно; notification дублирует title/artist и connection status расположен не там. Подробности и acceptance criteria — [A1-363](A1-363-ANDROID-OWNER-TEST-UX-PARITY-AND-MAINLINE-PROMOTION-20261211.md).
>
> **Первая работа следующего чата — строго по порядку:**
> 1. Прочитать operating rules, этот handoff, A1-363, A1-362 и A1-360.
> 2. Проверить live refs/CI/artifact provenance. Предыдущий owner-accepted APK source — `9e691b...` (run #48571206740 attempt 2); до promotion сохранить immutable backup tag/branch на этот commit. Не путать с audio baseline `3be79da...`.
> 3. Владелец хочет сделать A1-362 новой основной development baseline. Но `main` сейчас `b04dbdc...`, а compare с working branch показывает DIVERGED: 6809 ahead / 3905 behind, merge base `a9f3b60...`. Никакого blind merge, force-push или reset. Разобрать историю и выбрать безопасный promotion path; при destructive overwrite остановиться и согласовать.
> 4. Открыть каноническое расширение: `extension/popup/popup.html`, `extension/popup/popup.css`, фактический JS/controller и backend/API. Составить parity map: exact labels/order/spacing/colors, visibility, handlers, state mapping и success/error texts. Не придумывать подписи.
> 5. Проверить auth/session provenance: почему account уже connected, сохранилась ли сессия после UPDATE_EXISTING или есть несанкционированный auto-login/link. Не logout, не clear-data/reinstall, не выводить токены/email/secrets.
> 6. Исправить current-song mismatch; один Start/Stop toggle; сохранить Return original; вернуть Suggest/Upload с корректным gating; правильные owner promo/version/connection labels; прокрутку панели до Support form; notification без дубля и с connection state в header.
> 7. Не трогать MAINLINE-1 FileInfo/DTO/Cipher/AudioTrack/decoder. Не создавать второй player/MediaSession, backend/admin или реальные заявки/uploads без owner approval.
> 8. Прогнать соответствующие JVM/static/UI/Gradle/ARM13 checks. Не собирать APK до закрытия аудита и CI; затем максимум одна согласованная owner-test APK. Не публиковать и не делать production deploy.
>
> **Текущая задача:** `docs/android/A1-363-ANDROID-OWNER-TEST-UX-PARITY-AND-MAINLINE-PROMOTION-20261211.md`.
>
> **Первое действие:** сверить live HEAD, затем выполнить backup previous owner-accepted source и безопасный анализ promotion. После этого — UI parity audit, не аудиофорензика.
>
> ---

---

> **ГЛАВНЫЙ HANDOFF — A1-362, 10.12.2026 (ПРИОРИТЕТ ПЕРЕД A1-360/A1-358).** Владелец приостановил работы в этом чате и попросил сохранить **новые обязательные UX-требования** для следующего: **никаких ссылок/Track ID/названий/длительности вручную**. CELIKOM автоматически узнаёт **текущий (не prefetch!)** Yandex Track ID, название, исполнителя и длительность; это показывается в фирменной панели по круглой C и **отдельной компактной Android-шторке (notification)**. В шторке реальные статусы CELIKOM (работает/оригинал/ошибка/подключаем) и **«Предложить песню» / «Загрузить версию»**, если сервер подтвердил `none`. Если `approved` или `pending` — кнопок нет. Предложение уходит в существующую админку через `/api/v1/track-requests`, загрузка выбирает MP3/M4A и отправляет на модерацию `pending`; без необходимости открыть UI Яндекса вручную. При неопределённом треке/status UNKNOWN — не угадывать и не включать кнопки. Источник состояния один для popup и шторки, без второй музыки/перехвата Yandex media controls. **ПОЛНАЯ СПЕЦИФИКАЦИЯ**: [A1-362](A1-362-ANDROID-NOW-PLAYING-NOTIFICATION-AND-ONE-TAP-SONG-ACTIONS-20261210.md).
>
> **СОСТОЯНИЕ КОДА на `adb6af81128a953247d5f82840f437cf418b051a` (checkpoint ДО docs-only коммитов):** A1-361 добавил read-only `NativeCurrentSong.java` и наблюдение `MediaSession.setMetadata` в `ExitCallsiteWitness.java`. Это ещё **не подключено** к popup, не протестировано runtime на HONOR 50, MediaSession ID может не быть точным publisher Track ID; **не заявлять реализацию auto-current**. Notification shade вообще **ещё нет**. Popup A1-360 визуально копирует Chrome UI, но в нём остались ручные поля — их **убрать** после безопасного current-ID подтверждения. Owner-accepted аудио MAINLINE-1 (`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`) **не менять**.
>
> **CI:** module compile [#48608960740](https://github.com/manufact-test/nomusic/actions/runs/48608960740) SUCCESS, isolated UI [#48608959747](https://github.com/manufact-test/nomusic/actions/runs/48608959747) SUCCESS, observer JVM [#48608959585](https://github.com/manufact-test/nomusic/actions/runs/48608959585) SUCCESS на `adb6af81`. MAINLINE inventory [#48608960297](https://github.com/manufact-test/nomusic/actions/runs/48608960297) FAIL: `MAINLINE_CLASS_COUNT_CHANGED` после нового `NativeCurrentSong`. Сначала актуализировать точный inventory + тест и прогнать все CI, не выключая audio gates. ARM13 при последней проверке ещё выполнялся. Следующий чат: сделать current song → popup → notification → один PRIVATE owner test по разрешению, сохранить подготовленные документы. **В этом чате по новой задаче только документация; ни notification, ни UI current-track не готов**.
>
> **АКТУАЛЬНОЕ ИСПРАВЛЕНИЕ ТРЕБОВАНИЯ A1-360 — 10.12.2026 (первее A1-358).** Владелец уточнил, что Android-клиент CELIKOM должен иметь **один и тот же визуальный/структурный интерфейс с расширением и Windows**, а не системные Android `AlertDialog` A1-358. Это была наша ошибка. Исправлено: поверх независимого Яндекс-клона маленький круглый мятный значок **C**, по нажатию — **локальный WebView popup с копией оригинальных `extension/popup/popup.html` / `popup.css`** (исходный CSS без изменений + мобильная адаптация). Интерфейс: Старт/Стоп, Вернуть оригинал, Загрузить версию MP3/M4A, Предложить песню, статус, Аккаунт (login/register/email verify/recovery/promo/referrals), связь с поддержкой; diagnostics только двум администраторам с fresh `auth/me` и recheck на экспорт. Отдельные native ControlPlane calls, Chrome popup.js не вызывается, все web network/file доступы заблокированы; Android SAF picker настоящий, server upload pending. Audio baseline frozen. Полная спецификация: [A1-360](A1-360-ONE-UI-CHROME-DESKTOP-ANDROID-BRANDED-OVERLAY-20261210.md).
>
> **Не заявлять 100% parity до owner проверки:** Android пока не определяет автоматически точно текущий Яндекс Track ID для формы загрузки (ввод вручную — не угадывать prefetch). Windows в отдельной dev ветке имеет общие цвета, Start/Stop, но пока не все функции расширения; в будущем синхронизация. Текущая песня после Stop/Restore может доиграть из уже загруженного source; не обещать instant same-track restore без доказательств. Система оригинальной Яндекс Музыки без CELIKOM продолжает работать.
>
> **Сборки:** [A1 #170 module compile #48606442774](https://github.com/manufact-test/nomusic/actions/runs/48606442774) PASS на checkpoint `479f51c2...`, [JVM #48606442654](https://github.com/manufact-test/nomusic/actions/runs/48606442654) PASS, [isolated UI #48606729682](https://github.com/manufact-test/nomusic/actions/runs/48606729682) PASS до последних referral edits. **Текущий HEAD и новое общее CI обязательно перепроверить**, не выдавать его как собранную/протестированную owner APK. Без разрешения владельца не export/publish/deploy, не менять MAINLINE-1 FileInfo/Cipher/AudioTrack. Следующий ограниченный шаг — последний CI и **один** общий private Android UI acceptance, не новый круг диагностики Яндекса.
>
> **АКТУАЛЬНЫЙ HANDOFF A1-358 — 10.12.2026 (заменяет A1-348 как текущую точку).** Пользователь разрешил **почти весь Android клиентский интерфейс сразу**, затем **один общий тест**; research Яндекса до нового этапа отложен. Аудио MAINLINE-1 owner-accepted/FROZEN, baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Подробный пакет: [A1-358](A1-358-ANDROID-CUSTOMER-PORTAL-FULL-BATCH-20261210.md). Ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; начало этого этапа `495adfe7b17a49fce5007eb5a961335baaf8f3c2`. Проверить текущий HEAD перед следующими коммитами.
>
> **Теперь реализовано в коде:** маленькая кнопка **CELIKOM** только в `MainScreenActivity`; signed-in menu, register/verify/resend/reset/logout, профиль и другие устройства, trial/promo/subscription read-only сроки, активация промокода, заявка на Yandex Track ID, проверка версии, саппорт/история/пагинация, загрузка MP3 через **штатный Android Fragment + SAF**, строгий размер/право/длительность/одобренный server upload pending. Diagnostics/TXT только 2 ранее разрешённым email SHA256 после fresh auth/me и повторной проверки перед экспортом. Клиентские API имеют отдельный `customerNetwork`, чтобы большой upload не блокировал signed audio grant network. Отсутствие CELIKOM не препятствует обычному Яндексу. Полноценный MP3 upload может быть **отключён флагом сервера**; экран это покажет.
>
> **Гейты:** на последнем HEAD ещё нужно подтвердить весь Gradle/x64 и ARM13/JVM и новый customer security CI. Старые ранние PASS не означают, что новый client UI компилируется. Проверить результат последнего GitHub Actions, исправлять лишь UI/compile без изменения frozen audio. **Не публиковать, не деплоить, не экспортировать новую owner APK без отдельного разрешения**; после CI подготовить одну PRIVATE/DRAFT тестовую APK и единый checklist. Не просить вновь гонять альбом/форензику Яндекса.
>
> **АКТУАЛЬНАЯ ТОЧКА A1-348 — 10.12.2026 (приоритет над старыми handoff).** Владелец переключил задачу на **клиентский интерфейс Android A1** и связь с существующей веб-админкой/backend, НЕ на исследование FileInfo/Cipher. Аудио MAINLINE-1 owner-accepted/FROZEN, baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Публикация/деплой/новая owner APK запрещены без разрешения.
> Перед этой работой HEAD был `3d3238ebc6033bddb6491761267a367799f269ae`. Проверить live HEAD перед следующими правками. Полный обзор: [A1-348 Android customer UI](A1-348-CUSTOMER-ACCOUNT-UI-ADMIN-DIAGNOSTICS-AND-EXISTING-API-20261210.md), предыдущая admin backend [A1-345](A1-345-EXISTING-ADMIN-READONLY-RESOLVE-READINESS-AND-BILLING-GATES-20261210.md).
> Исправлена **публичная диагностическая кнопка**: маленькое `CELIKOM` account menu вместо прямого TXT; diagnostics видят только 2 пользователя из старой Android `DiagnosticAccess` email SHA256 policy **после fresh `auth/me`**, и перед export проверка ещё раз. В existing `NativeOwnerControlPlane` добавлены customer register/verify, promo redeem, read-only entitlement status, missing-track request на общих server endpoints. Новый exact Yandex share-link parser; isolated [CI #48598803741](https://github.com/manufact-test/nomusic/actions/runs/48598803741) PASS; full Android module compile и runtime UI **не считать подтверждёнными**, пока CI не проверен. Старые unrelated CI падали на hardcoded 30-class inventory и прямой публичный TXT, тесты поправлены под 32-class inventory и безопасный account-menu.
> **НЕ ГОТОВО:** Android actual MP3 upload from file picker, подробный профиль/срок подписки, support, logout/recovery; не выдумывать готовность. Никаких изменений серверной авторизации, production, audio grant/DTO/Cipher/AudioTrack. Следующий ограниченный этап: проверить последний native CI, затем клиентскую загрузку аудио SAF→existing `/api/v1/uploads` и UI/support без новой серверной системы.
>
> **АКТУАЛЬНАЯ ТОЧКА A1-345 — 10.12.2026 (приоритет над старыми handoff ниже).**
> Android A1 MAINLINE-1 full-album owner PASS принят, музыка FROZEN; owner TXT A1-342 разобран, `DTO_PATCH=1`. Ни новой APK, ни повторного теста. GitHub ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; перед правкой сверить live HEAD. Базовое аудио `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` неизменно.
> **Существующая админка A1-345:** [полный отчёт](A1-345-EXISTING-ADMIN-READONLY-RESOLVE-READINESS-AND-BILLING-GATES-20261210.md). Добавлен owner-only read-only Track ID inspector внутри Uploads, различающий catalog/Resolve-default/Range/Android A1 MP3 readiness по данным и локальному файлу. Нет нового admin или public endpoint. `NOT_FOUND` в owner TXT **не атрибутирован конкретным данным production**; историческая причина без live Track ID+DB не установлена. После owner-approved deployment инспектор поможет проверить конкретный трек; до этого не гадать. `gain_db` работает в расширении, но не усиливает frozen Android A1 FileInfo audio — UI исправлен. `FEATURE_BILLING_VIEWS` read-only, публичный checkout и paid entitlement→Resolve/Range не включены, не объявлять оплату готовой. PHP CI [#48595991897](https://github.com/manufact-test/nomusic/actions/runs/48595991897) PASS. Admin не деплоен, production не тронут, релиз запрещён без owner approval.
> **Далее:** продолжить малый статический этап existing admin/version/asset consistency и подготовку billing provider/entitlement enablement в существующих сервисах. Никаких APK, SOURCE_FIRST/PCM/alternate activation, не менять рабочие подписанные музыкальные bytes и не публиковать.
>
> **АКТУАЛЬНАЯ ТОЧКА A1-344 — 10.12.2026. СЛЕДУЮЩЕМУ ЧАТУ НАЧИНАТЬ ОТСЮДА.**
> **OWNER-ACCEPTED FULL ALBUM PASS**: владелец на HONOR 50 слушал весь альбом CELIKOM в машине **по мобильному интернету**. Все треки, пауза/возобновление, перемотки и переключения работали **идеально, без единого лага**. Это подтверждено им именно после теста комплексной MAINLINE-1 APK. **Музыка принята, закрыть цикл APK-диагностики, не начинать её с нуля, не просить ещё раз тестировать альбом.**
> GitHub `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; original owner-accepted audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Code APK `9e691b709e37772e0f91a13342847a021f918029`, CI [#48571206740 attempt 2](https://github.com/manufact-test/nomusic/actions/runs/48571206740) PASS, APK unpublished private DRAFT. Owner TXT `CELIKOM-A1-Diagnostics-1796915526400.txt` разобран в [A1-342](A1-342-MAINLINE-1-COMPREHENSIVE-OWNER-TXT-RESULT-AND-RELEASE-CLEANUP-20261210.md): no dropped events; Resolve/grant/Range and `DTO_PATCH=1`; Stage B source join missing but is diagnostic, not patch blocker; Cipher/Codec/AudioTrack active; SOURCE_FIRST NOT_CONNECTED, alternate PCM/Exo idle. Three orphan source classes already excluded from APK, no premature deletion. **Не трогать аудиомаршрут, подпись, APK, трек/данные пользователя.**
> **Рабочий следующий этап — СУЩЕСТВУЮЩАЯ веб-админка и подготовка запуска.** Прочитать [A1-343](A1-343-EXISTING-ADMIN-MAINLINE-1-FIRST-INTEGRATION-20261210.md), `server/src/Admin/AdminPanel.php`, `server/src/Application/ResolveService.php`, `server/src/Repositories/PdoCatalogRepository.php`, `server/src/Entitlement/*`, `server/src/Billing/*`. Исправлен неверный UI-текст Album/Edition (они не обязательный gate текущего FileInfo пути), добавлен тест, [PHP CI #48578383345](https://github.com/manufact-test/nomusic/actions/runs/48578383345) PASS. Следом разобраться с `NOT_FOUND` по состоянию approved catalog/asset/entitlement, проверить admin → real Resolve/gain/replacement contract, без выдуманных причин, и двигаться к релизу. **Админка ещё не деплоена.** Не создавать вторую админку; не публиковать APK/расширение без разрешения; перед изменениями сверять live HEAD.
> Основной регламент — `docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md`. Исторические указания ниже, где APK или owner test помечены PENDING, **устарели**.
>
> **10.12.2026 — CURRENT HANDOFF A1-343: SINGLE OWNER DIAGNOSTIC DONE; EXISTING ADMIN INTEGRATION STARTED.**
> - Read [A1-342 owner TXT and cleanup verdict](A1-342-MAINLINE-1-COMPREHENSIVE-OWNER-TXT-RESULT-AND-RELEASE-CLEANUP-20261210.md), then [A1-343 existing admin contract](A1-343-EXISTING-ADMIN-MAINLINE-1-FIRST-INTEGRATION-20261210.md) and main operating rules. Owner TXT was analyzed locally, not committed. Keep baseline audio `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` unchanged; no further APK.
> - A1-342 confirmed `DTO_PATCH=1`, signed Resolve/grant/Range and active Cipher passthrough/codec/AudioTrack. Stage B 3 attribution misses did **not** prevent patch. No owner audio code was modified or retired; three proven APK-excluded historical class candidates remain absent from dex and their sources are gated against premature deletion.
> - **Actual code changes A1-343:** Existing `server/src/Admin/AdminPanel.php` UI falsely claimed Android A1 rejects replacement without both native Album ID/Edition ID; corrected to optional metadata consistent with actual signed FileInfo grant path, no change to admin business logic. Added regression in `server/tests/android-a1-native-identity.php`. Code/test checkpoint `d363e708fe71234a5840976136fdbc4a5165b341`; [PHP CI #48578383345 PASS](https://github.com/manufact-test/nomusic/actions/runs/48578383345).
> - Current next goal: continue existing admin/Resolve/catalog/gain/entitlement UI and launch readiness; check actual active approved mapping for `NOT_FOUND` (without assuming reason or accessing production data without authorization). Duration 1.5s warning may be browser-extension-specific; verify before modifying. No duplicated admin. No user-data reset, APK build, publication, signer change, or live backend deployment. Obtain live HEAD before further edits.
>
> **10.12.2026 — CURRENT HANDOFF A1-342, OWNER TXT ANALYZED. PRIORITY OVER ALL OLDER BLOCKS.**
> - Read [A1-342: comprehensive diagnostic conclusions and release-safe cleanup](A1-342-MAINLINE-1-COMPREHENSIVE-OWNER-TXT-RESULT-AND-RELEASE-CLEANUP-20261210.md), then main operating rules. Owner TXT `CELIKOM-A1-Diagnostics-1796915526400.txt` was read in full locally and was NOT uploaded to GitHub. APK source `9e691b709e37772e0f91a13342847a021f918029`, full CI #48571206740 attempt 2 PASS, private DRAFT retained, owner-accepted audio baseline unchanged.
> - 787 main events, 0 drops/truncation/write failures. 5 generations, 3 Resolve APPROVED, 3 signed grant/Range VALIDATED, 1 FileInfo `DTO_PATCH APPLIED`; Cipher passthrough MANY but exact per-track Cipher correlation remains unproven because 4 marker init events preceded the late DTO patch. Codec 3 configs / 8 starts, AudioTrack 7 plays / 7 pauses. 13 MediaSession callback hooks but 0 actual invocations: do not infer failed controls.
> - Stage B source attribution: 3 eligible responses with SOURCE_LINK_IDENTITY_MISMATCH ×2, CREATOR_TRACK_ALBUM_MISMATCH ×1, SOURCE_ID_UNAVAILABLE ×3. **Stage B mismatch is not a DTO patch gate**; positive DTO patch observed despite mismatch. Do not equate source-batch S01-S08 SAME_SELECTION with those FileInfo generations.
> - `SOURCE_FIRST=NOT_CONNECTED`, `ALT_EXO_OPEN/READ=0`, `PCM=IDLE`, #170 attach YES / target NO. Three orphan candidate classes are already *absent from APK* by staged Gradle exclusions and own-DEX inventory, so no release runtime gain from emergency source deletion. Mixed observer classes actively execute; zero alt counters alone do not prove their removal safe.
> - **NEXT:** stop extra diagnostic APK/static Player rabbit holes, freeze owner-accepted music path. Move to EXISTING backend admin: `server/src/Admin/AdminPanel.php`, `server/src/Entitlement/*`, `server/src/Billing/*`, catalog/edition, signed Resolve/grants and support/audit. Physical removal of 3 excluded source/test/CI clusters only after separate `retire_proof=true` dependency proof. No new APK, do not repeat owner album; no public release.
>
> **A1-341 VERIFIED PRIVATE APK READY — 10.12.2026.** [CI #48571206740 attempt 2](https://github.com/manufact-test/nomusic/actions/runs/48571206740) завершился **SUCCESS**: JVM PASS, native ARM13 boot PASS, publisher-first native gate PASS, private owner signer gate and draft delivery PASS. No audio production changes. APK release **DRAFT, not published**: [celikom-a1-mainline-1-diagnostic-48571206740-2](https://github.com/manufact-test/nomusic/releases/tag/untagged-f3942c40a379a71e4ddb), asset `CELIKOM-A1-MAINLINE-1-COMPREHENSIVE-AUDIT-HONOR50-20261210.apk` (71,856,108 bytes, SHA256 `72da0e1462052d1e9da9e8be0ca060b6c2f32da9adf1c8b08cddc6bdd161507f`). Source commit `9e691b709e37772e0f91a13342847a021f918029`. **Owner device smoke still PENDING**: install UPDATE_EXISTING only; one known-song pause/resume/seek/Next check and export one TXT, no full album retest, no data reset, no VPN change. Then evaluate evidence and clean only UNUSED_PROVEN code; move to existing admin. An earlier CI attempt 1 failed Android guest boot (exit 129) before installing any app; attempt 2 succeeded. Never confuse previous pending block below with this verified result.
>
> **A1-341 CI update, 10.12.2026:** [export run #48571206740](https://github.com/manufact-test/nomusic/actions/runs/48571206740), исходник `9e691b709e37772e0f91a13342847a021f918029`. Attempt 1: JVM PASS; native Android13 guest boot FAILED *до установки приложения* — три clean Docker boot attempts завершились `GUEST_EXITED_BEFORE_BOOT`, exit 129, без OOM/логов, `owner_phone_touched=false`. Private draft/APK не выданы. Запрошен **rerun только failed native job**, attempt 2, GitHub job `149248246151`; на момент записи IN_PROGRESS. Не требовать нового APK кода из-за этого сбоя, не обходить signer/ARM13 gates. Проверить завершение CI и при PASS получить verified draft receipt, только затем короткий owner TXT.
>
> **10.12.2026 — CURRENT HANDOFF A1-341 (ускоренный single-APK проход). Приоритет над A1-340 и всей историей.**
> - Актуальная запись: [A1-341 — ONE comprehensive read-only APK and source-join reasons](A1-341-SINGLE-COMPREHENSIVE-APK-FILEINFO-JOIN-REASONS-20261210.md), затем главный регламент и A1-340.
> - Code/test checkpoint `9e691b709e37772e0f91a13342847a021f918029`; последующие коммиты документационные. Перед любыми изменениями проверить live HEAD и diff. MAINLINE-1 only, owner-accepted audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` неизменен.
> - Внесены только read-only `ORIGINAL_SOURCE_ID_RELATION` и `ORIGINAL_SOURCE_JOIN_REASON`, exact mismatch categories и тесты. Grant/DTO/Cipher/Codec/AudioTrack/Player не менялись.
> - Первый CI [#48571034125](https://github.com/manufact-test/nomusic/actions/runs/48571034125) упал на ошибке extraction boundary теста workflow, не Android. Исправлен без ослабления security gates. Повторный export CI [#48571206740](https://github.com/manufact-test/nomusic/actions/runs/48571206740): JVM PASS, native ARM13/signer/private draft на момент handoff не подтверждены. **Не утверждать, что APK готова до полного PASS.**
> - Не возвращаться к многодневной статике: первая задача — проверить CI/готовность одной APK, затем один короткий owner TXT, затем cleanup только `UNUSED_PROVEN`, затем существующая `server/src/Admin/AdminPanel.php`. Ручной PASS 10–20 песен принят, не повторять.
> - SOURCE_FIRST READ_ONLY/NOT_CONNECTED; никакого PCM/alternate Exo, перемены VPN/сети/данных/signature/install, публикации или физического удаления трёх staged candidates при retire_proof=false.
>
> ---
>
> **10.12.2026 — CURRENT HANDOFF A1-340. История ниже архивная.**
> - Репозиторий `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; code/test checkpoint `bb9f9b486c0bab31766d8d7ce4f3627c8eb6e75a`. Документационный коммит будет следующим; обязательно проверить live HEAD.
> - Обязательно читать [главный регламент](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md), [A1-340](A1-340-MAINLINE-1-EXACT-RUNNABLE-CANDIDATE-CONTROL-PATHS-20261210.md), A1-339, A1-338, A1-337 и A1-334. Старые NEXT-CHAT checkpoints ниже исторические.
> - [Static-only CI #48568460503 PASS](https://github.com/manufact-test/nomusic/actions/runs/48568460503): 28 synthetic tests, 16 signed splits, 6 DEX, 254 355 bodies, 0 undecoded. Main graph реально теперь 8 edges и учитывает skipped interfaces. MediaSession callback truncation теперь НЕ пустой — по два candidate nodes на группу. Не повторять старую ошибку «граф полностью закрыт».
> - Exact concrete Handler Runnable class FP `4C1E4D651485`: единственный `run()V` body FP `B5F6C653F131`, 20 invokes. Candidate Pause path: `B5F6C653F131 → 35B15A37FE64 → DF8D95FE3432` (depth 2); Play: `B5F6C653F131 → 35B15A37FE64 → 8A0077718452 → 8E1D4FB65F21` (depth 3). `graph_truncated=true`. Первого target `35B15A37FE64` нет в прямых invoke exact `run()`; это возможная interface expansion, не доказанный runtime dispatch/current receiver.
> - Следующая точка: выяснить actual receiver и реализацию интерфейса `EC1BB6B65E5E` (22 implementations) именно для созданного Runnable, затем проверить общий `35B15A37FE64` и current Player. Не разворачивать все 1248 глобальных Runnable implementors.
> - Остальное: `B172064DDBF3` shared interface, Stage B exact join reason, DTO→Cipher→Codec→AudioTrack identity остаются неизвестными; `NO_CURRENT_SOURCE` не является DTO patch gate.
> - MAINLINE-1 единственная рабочая архитектура; owner audio unchanged. APK не собирали/не экспортировали, signer/device не трогали, ничего не удаляли. Owner album PASS не повторять. До полной статической карты не выпускать серию APK. После карты — доказательная очистка, затем существующий AdminPanel.php.
>
> ---
>
> **Исторические handoff ниже сохраняются как архив доказательств; их старые следующие шаги и HEAD не считать текущими.**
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

- GitHub: `manufact-test/nomusic`
- Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Owner-accepted audio checkpoint: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`
- Diagnostic APK build commit: `1d5c645bb5ef68a93aef0a5d2bb014613862cb48`
- Branch HEAD перед документационным handoff: `bf4480e622e32c47132f794eaa6e1f4007dd1a22`; текущие изменения после него — документационные.
- Diagnostic APK SHA-256: `1926821f639e41758d5503fc006e03d5ab9bceaac8ce97e2c05deaad4ebafded`
- Устройство владельца: HONOR 50 / Android 13.
- Единственная рабочая архитектура: MAINLINE-1 FileInfo/Cipher.

> **2026-12-10 — актуальный аудит:** Начат полный 60-class source/CI inventory. Сверить live HEAD с GitHub, не использовать устаревший HEAD в секции ниже как текущий. Изучить `A1-330-MAINLINE-1-RUNTIME-DEPENDENCY-INVENTORY-20261210.md` и `A1-331-MAINLINE-1-ALL-60-SOURCE-CLASS-TEST-CI-MATRIX-20261210.md`. Код FileInfo/Cipher и owner APK пока не менялись. JVM в CI #48408357030 PASS, ARM13 verdict отдельно. Новый static inventory найдёт 29+28+3=60 Java files, три orphan candidates ещё НЕ UNUSED_PROVEN. До создания единственной comprehensive APK выяснить точный object/callsite carrier DTO→Cipher и real playback-control route; не подменять отсутствие доказательств временной эвристикой.

## Обязательно прочитать

1. `docs/android/A1-329-MAINLINE-1-SECOND-DIAGNOSTIC-CAPTURE-AND-BROAD-AUDIT-PLAN-20261209.md` — текущий статус, разбор последнего TXT и новый порядок работы.
2. `docs/android/A1-328-MAINLINE-1-DIAGNOSTIC-CAPTURE-ANALYSIS-AND-CORRELATION-FIX-20261209.md` — исторический анализ первого capture.
3. `docs/android/A1-326-OWNER-ALBUM-PASS-DIAGNOSTICS-AND-CODE-CLEANUP-HANDOFF-20261209.md` — подтверждённый owner album PASS и ограничения.
4. `docs/android/A1-327-MAINLINE-1-DIAGNOSTIC-APK-OWNER-CAPTURE-PENDING-20261209.md` — историческая передача diagnostic APK.
5. `docs/android/NEXT-CHAT.md`.

## Последний owner diagnostic capture

Файл: `CELIKOM-A1-Diagnostics-1796848891683.txt`.

Файл полностью разобран. Экспорт: 869 main-session events, 0 dropped/truncated events, 0 write failures, 117 pre-context events buffered, 0 missing contexts.

Главное:
- 6 track generations, 3 успешных DTO patch, 3 поколения без grant.
- Три Cipher init получили `AMBIGUOUS_PATCHED_TRACKS`.
- Причина: `FileInfoPlaybackCorrelation.bindCipher()` использует единственный candidate в 30s окне. Три DTO patch перекрылись по времени.
- Получено 3 unbound Cipher objects и 14,514 повторных passthrough calls; это не 14,514 ошибок.
- Codec/AudioTrack глобально наблюдаются, но точной связи с тремя patch в этой сессии нет.
- Не расширять окно и не выбирать последний patch. Нужна точная identity correlation с fail-closed поведением.
- Старые PCM/Native Renderer/Stage B/Child→Factory механизмы в этой сборке read-only; альтернативный source/renderer не доказан.
- NativePcmProbe — сильный orphan candidate: production call site в runtime package не найден, остался класс и тест. Удалять только после финальной проверки ссылок.
- MediaSession callback methods зарегистрированы (13), но реальные control callback invocations в этом TXT не зафиксированы.
- Account/token/resolver и Push/Metrica hooks в основном отрабатывают; 9 Metrica exceptions пока имеют только общий EXC_OTHER.
- Подробная матрица и все выводы — в A1-329.

Предыдущий capture `1796846002273` содержал две полные корреляции до AudioTrack. Новый capture не опровергает их: он показывает ограничение временной эвристики при нескольких быстрых patch.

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
