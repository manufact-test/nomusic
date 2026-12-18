# A1-438 — PRIMARY HANDOFF: v24025586 OWNER FAIL / NEXT-TRACK START IS BROKEN (18 Dec 2026)

**CURRENT P0:** Owner installed signed private `24025586`. Stop successfully returned ORIGINAL on next song **without stopping playback**, but Start showed ENABLED and CELIKOM substitution did NOT return on subsequent owner-approved songs. **NOT FIXED; NOT READY TO RELEASE.** Owner also reports popup flickering: repeated open of same song resets approved/status and Upload/Suggest into CHECKING/APPROVED, privileged diagnostics button appears late, and permanent grey mode note is unwanted.

**FIRST MESSAGE TO PASTE INTO NEXT CHAT:** [A1-438-FIRST-MESSAGE-FOR-NEXT-CHAT-20261218.md](A1-438-FIRST-MESSAGE-FOR-NEXT-CHAT-20261218.md)

**ONLY CURRENT EXECUTION DZ:** [A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md](A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md). These A1-438 files supersede older pointers from A1-405 through A1-437 below. Prior reports are history, not active instructions.

**Diagnostic:** private `CELIKOM-A1-Diagnostics-1797618559446.txt` (3239 lines; SHA256 `fe5b46897246af6467c3b5749e1739fc6770c6a53450159d09dfb208caed98b7`). Raw PRIVATE only, never commit it. The bounded log has 1420 missing middle events (L408). Stop L1077; Start L1332→ENABLED L1345; 3 signed approved grants after Start L1364/1400/1438 with no confirmed new DTO patch/decode in retained post-Start section. Prior successful sound chain L825–900. Root cause **not yet proven**. Five window-status CHECKING→APPROVED cycles L1050/1069, L1085/1104, L1306/1325, L1350/1374, L1462/1481; current `NativeWindowSongPresence` resets on new popup. `Сохранить диагностику` waits async `auth/me` and `admin`. Need fix P0 first, then stable UI, then single-line copy.

**Next-chat imperative:** create NEW branch from `a1a9c348d1da680e40a79421fb099503b668f9fd` (A1-437 actual signed source); trace ownerEpoch/bridge/source→FileInfo→DTO→selected Period across Stop/Start, minimal causal fix preserving v85/v86 audio. Tests for Stop→original next→Start→audible CELIKOM next; repeated same-song panel without jump; diagnostics visibility for privileged vs normal; precise note only after user action: `Оригинал заиграет со следующего трека.` / `CELIKOM заработает со следующего трека.`; NO default grey note. Do not equate ENA​BLED/green CI to owner AUDIO PASS; no player stop/seek, uninstall, cache wipe, other phone, backend, Store or blind audio rewrite. Build private signed UPDATE_EXISTING only after tests; versionCode >24025586. The user explicitly requested the NEXT CHAT carry out the implementation rather than ask again.

---

# A1-437 next-track-only Start/Stop: PRIVATE SIGNED v24025586 READY — OWNER ACOUSTIC PENDING (18 Dec 2026)

**Owner requirement:** retain owner-audible v85 CELIKOM substitution, stop pausing Yandex, make Start/Stop control **future track replacement only**, not live PCM/source switch; display explicit Russian notice that the already playing song does NOT switch, original / CELIKOM applies from the **next track**. Owner is away; do not request new actions or another device. Private UPDATE_EXISTING APK only, NO Store.

**Branch:** `recovery/android-a1-437-next-track-safe-buttons-20261218`, derived from exact owner-audible A1-435 v85 source. This modifies only TWO Android runtime Java files: `ExitCallsiteWitness.java` (mobile Start/Stop control + isolated persistent intent) and `NativeCelikomWebPanel.java` (mobile UI/DOM-only). Frozen grant, FileInfo, Cipher, player, Exo, local media store, Account/Passport, status/Upload/Suggest classes are **blob-identical** to accepted v65/v85.

**Specific fixes:**
- START only sets an explicit `manual_stop=false` in a **new, isolated v1 preference namespace** (does not import broken 66-84 keys), checks owner entitlement/session via the **existing** auto activation path. It NEVER calls `requestManualCurrentTrackStart`, reselects the current song, seeks, or stops the native player. If current source is already prepared, next-song playback is the safe transition.
- STOP records `manual_stop=true`, increments owner intent generation, revokes future signed grants via `NativeOwnerControlPlane.stop()` and invalidates pending replay/restore attempts. It NEVER invokes `dispatchExactOwnerPlayerStop` or `MediaSession.stop/pause`. Already-open source is **not** forcibly converted mid-song.
- Async owner activation callbacks check intent generation while holding the same lock as final status commit; stale START cannot overwrite a newer STOP. Auto activation checks persisted manual Stop on app restart; default is historical automatic ENABLED for a new installation.
- UI has only Start/Stop, no legacy manual Restore; the upload/suggest and catalogue bits are unchanged. A visible `data-mode-note` below buttons says CELIKOM/original from the next track, not immediately. Header now says neutral `Режим включён/выключен`, not acoustic `Работает`. Native song payload carries `modeEnabled`, and button availability follows the mode.
- Old `restore()` and low-level player code remain **unreachable from mobile UI**, deliberately retained to avoid high-risk audio cleanup. Historical transport tests that expect Player.stop are *not* used as evidence of correct user STOP.

**Testing & signed artifact:** source/JS regression [#50346952039](https://github.com/manufact-test/nomusic/actions/runs/50346952039) **SUCCESS**. Signed owner-private [run #50347126899](https://github.com/manufact-test/nomusic/actions/runs/50347126899) **SUCCESS**, private artifact [#17249357983](https://github.com/manufact-test/nomusic/actions/runs/50347126899/artifacts/17249357983), single `CELIKOM-A1-437-24025586-NEXT-TRACK-SAFE-CONTROLS.apk` (72,024,044 bytes), SHA-256 `605ee2cab4745ed9afcdcd0d7b7215b740308e14e50e1ce34a51cec011d9125e`. Same persistent signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING` and no fresh install. Exact source commit `a1a9c348d1da680e40a79421fb099503b668f9fd`. CI ran source parity, real mobile JS/CTA, Java compile, app-account/Passport/status tests, provenance, APK signer and single-APK verification.
**Independent binary comparison v85→v86:** 6,587 outer APK ZIP entry names identical; only `AndroidManifest.xml`, three signing entries and embedded module archive differ. All 9 embedded module entry names identical; **only `classes3.dex` differs** in uncompressed content. Frozen source audibility code remains preserved as intended. **Owner sound and next-track transition are NOT yet tested; CI success is not owner PASS.**

**Owner acceptance for v86:** on approved current CELIKOM song press Stop → no pause or track jump; existing song may still play CELIKOM; NEXT song must play Yandex original. Press Start → no current song pause; NEXT approved song should play CELIKOM. Close/reopen panel, restart app, test unapproved song (original), status Upload/Suggest. If delayed source still misbehaves, diagnose specifically; do NOT blindly extend reselect wait or change audio engine.

---
# CELIKOM Android A1 — NEXT CHAT

**Историческое первое сообщение A1-405 (НЕ актуальное):**  
[A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md)

**Историческое ДЗ A1-405 (НЕ актуальное):**  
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
