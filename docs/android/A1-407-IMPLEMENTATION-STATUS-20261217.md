# CELIKOM Android A1-407 — implementation / open owner acceptance

**Branch:** `experiment/android-a1-407-owner-remediation-20261217` (forked from docs HEAD `ba160644431eff9e81c14851cbc78da5bb16c03d`).
**Input:** HONOR 50 owner **FAIL** A1-406 APK `24025566`; last earlier accepted `24025565`; audio frozen baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
**Authority:** `A1-407-24025566-HONOR50-OWNER-REJECTION-REMEDIATION-SPEC-20261217.md`.
**Caution:** static / compiler PASS is not owner / acoustic PASS. Do **not** release.

## Changes committed on A1-407 branch

1. **One panel.** `NativeCelikomWebPanel.show()` recognizes the active Dialog/WebView, reuses it for C and notification entry, queues an Upload/Suggest action if first hydration is underway, otherwise dispatches into the existing page. An Activity replacement closes the old window before creating a new one. OnDismiss clears observer/window state.
2. **UI stability.** Native `publishSongState()` coalesces identical payloads; actual embedded JS avoids writing unchanged `textContent`, `hidden` and action states. `renderCurrentSong()` uses a semantic presentation key excluding diagnostic sequence while preserving the newest stale-result guard. `applySnapshot()` no longer redraws the entire song on a mode-only event or re-fetches account benefits without sign-in change. No polling/delay.
3. **Notification actions.** `NativeCelikomNotification` owns its status-only `NativeWindowSongPresence` resolver, shares the panel's exact presence/owner/grant eligibility rules; offers compact Upload + Suggest only after confirmed `none`. Duration rule preserved. Notice action validates exact MediaSession pin/revision, then Suggest resolves **exact verified catalogue Publisher TrackID** and rechecks status, owner, grant before submission; never uses unrelated UI MediaSession ID. Late callbacks after notification close are ignored.
4. **Start/Stop: guard intent/status, no unsafe source rewrite.** `ExitCallsiteWitness` adds manual intent generation to fence stale callbacks, distinguishes `ARMED` from `ENABLED` (fresh source evidence), displays `FAILED` for a failed reselect, and `STOPPED_STREAM_UNVERIFIED` only for the same current song after Stop. UI explicitly warns when current audio might continue. `NativeOwnerControlPlane.stop()` retains original grant revoke and fail-open audio semantics; `NativePublisherTransport` and `NativeRendererStreamEvidence` audio logic is unchanged.

## Acoustic P0 remains OPEN

- **Stop:** revoke future grants does **not** revert already bound CELIKOM bytes. No demonstrated exact mid-stream original-switch technique without violating no-stop/no-seek/no-decoder-interference constraints. Current UI explicitly does not claim instant original.
- **Start:** grant `GRANT_READY`, `playFromMediaId` / `REPREPARE_REQUESTED` show only a transport request; owner evidence had `FRESH_CELIKOM_SOURCE_NOT_VERIFIED_WAITING_NEW_SOURCE_SETTER`. A successful command is *not* renderer or acoustic proof. The existing bounded source verification and fail-closed error remain. **No unsupported MediaSession-ID ↔ Publisher-ID equivalence** was introduced.
- A1-407 is a **partial remediation**, not Start/Stop completed. Owner HONOR 50 manual playback proof is mandatory.

## Tests / build

- Test-only GitHub Actions `android-a1-407-status-controls-jvm.yml` includes the old A1-405 HTTP/status/JS, A1-406 controls, Java identities, and new panel/notification/intent tests and *actual embedded JS DOM-idempotency* Node runner.
- `android-a1-407-renderer-reload-jvm.yml` retains strict exact source/renderer Java regression.
- `android-a1-407-source-compile-only.yml` compiles Android module with pinned original XAPK-derived targets, no APK.
- `android-a1-407-owner-build-only.yml` **does not automatically build**; only a deliberate `[build-only-a1-407]` push marker or manual dispatch starts a one-off private, signer-checked UPDATE_EXISTING build. Version `24025567`, same installed certificate `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. No release/publishing, uninstall, clear-data, or fresh-install.
- CI status as of this note: earlier A1-407 Java/JS test + renderer jobs PASS; newer tests/compile run on latest code must be checked before invoking build. An A1-406 historical exporter assertion initially failed when adding A1-407, and was narrowed to the prior 405/406 branch contract without changing output behavior. **Do not call APK complete until workflow artifact verified.**

## Owner acceptance (not yet run)

See `A1-407-HONOR50-OWNER-TEST-20261217.txt`. Verify C→notification and notification→C, close, status geometry, notification compact two actions for confirmed none, old notification fencing, original My Wave and approved/pending, Start/Stop hearing/position and diagnostics. **Do not delete the installed app or clear data.**

## Final preflight for one private signed candidate

- Latest Android source compile including the notification parity code: [run 50063925763](https://github.com/manufact-test/nomusic/actions/runs/50063925763) **PASS**.
- Latest current-song/status/JS/owner gates: [run 50063951091](https://github.com/manufact-test/nomusic/actions/runs/50063951091) **PASS**.
- Exact renderer model regression: [run 50062834871](https://github.com/manufact-test/nomusic/actions/runs/50062834871) **PASS**, audio files unchanged since the tested commit.
- Private build preflight/owner signer/version gates: [run 50063951272](https://github.com/manufact-test/nomusic/actions/runs/50063951272) **PASS** for validate job; signed build previously skipped.
- `compare_commits` from `ba160644` confirms only owned UI/notification/command coordination, tests, workflows, and docs; no frozen audio, FileInfo/Cipher, decoder, Account/Passport, server, or Chrome files.
- Trigger exactly one `[build-only-a1-407]` candidate, versionCode 24025567, signed UPDATE_EXISTING only. This is **build verification, not acoustic acceptance**. The build workflow rejects missing signer/incorrect cert and exports no APK on failure.

## Final private signed APK build outcome — 17 December 2026

**ONE signed test APK produced:** [GitHub Actions run 50064999059](https://github.com/manufact-test/nomusic/actions/runs/50064999059) **SUCCESS**, Android build commit `0c853dac6f24f18ee9aded19f1fdd73a87f9db08`.

- Artifact: `celikom-a1-407-start-stop-honor50-apk` (GitHub artifact ID `17121388971`, ZIP upload succeeded; one APK only).
- APK filename: `CELIKOM-A1-407-OWNER-REMEDIATION-HONOR50-20261217.apk`.
- `versionCode=24025567` checked as > rejected installed `24025566`; package `pro.celikom.yandex.nativeclonelab`.
- `apksigner verify --verbose` PASS: one signer; checked certificate matches persistent installed signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Strict update-existing, no data clearing, no fresh install; no product publication.
- Inside the private ZIP: one signed APK, `README-A1-407-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`; single-file and SHA256 provenance checks PASS. Upload retention 14 days.
- Verdict **OWNER_PACKAGE_ONLY_BUILD_READY_NOT_RUNTIME_TESTED**; no Android Redroid / HONOR 50 playback test. **The P0 Start/Stop audible source switch remains OPEN**. Do not equate signed CI success with acoustic acceptance.

## AFTER OWNER TEST — 17.12.2026: 24025567 частично принят, P0 НЕ выполнен

**Хронологически новее всех предыдущих разделов документа.** Владелец установил `24025567` на HONOR 50 и подтвердил **P1 PASS**: одно окно C/уведомление, отсутствие прыгающего интерфейса, две CTA в уведомлении. **P0 Start/Stop OWNER FAIL**: Stop выключает только новые grants, CELIKOM продолжает звучать; Start застревает «Включаем…», источник не переключается. Это НЕ статус «готово».

Новая владелец-диагностика `CELIKOM-A1-Diagnostics-1797517396501.txt`: стр. 456 Stop `CELIKOM_GRANTS_REVOKED_YANDEX_PLAYBACK_UNCHANGED`; стр. 601 `GRANT_READY`; 605–607 `REPREPARE_REQUESTED / PLAY_FROM_MEDIA_ID / WAITING_FOR_APPROVED_FRESH_SOURCE`; 628–632 `revision=1→2` в той же по owner наблюдению композиции. `ExitCallsiteWitness.java` около 10700 может молча инвалидировать `ownerPublisherStartAttempt` при revision change без terminal cleanup: отдельная причина бессрочного «Включаем…», требующая проверки и исправления. Внутренний audio source/position после Start не доказан.

**Только в источниках после owner test:** восстановлены строки прежних UI статусов `Режим включён` и `Остановлено` вместо самовольных `Источник подтверждён`/`Готов для новых треков`. Удалены из `NativeCelikomWebPanel.java` HTML `data-stream-warning`, CSS `.stream-warning`, JS-показ оранжевой плашки; тесты синхронизированы. Внутренний технический `STOPPED_STREAM_UNVERIFIED` оставлен для telemetry. **APK после этих source-only изменений не собиралась**, старая установленная `24025567` всё ещё показывает баннер.

**Следующая задача:** [A1-408 Start/Stop P0 — полное ТЗ](A1-408-START-STOP-SOURCE-SWITCH-HANDOFF-SPEC-20261217.md), [первое сообщение нового чата](A1-408-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md). Приоритет: исправить silent revision-cancel и обеспечить настоящий source rebind/reopen оригинала/CELIKOM у текущего проигрывателя, сохранив P1. **Никаких косметических APK** и ложных заявлений об аудио-успехе.
