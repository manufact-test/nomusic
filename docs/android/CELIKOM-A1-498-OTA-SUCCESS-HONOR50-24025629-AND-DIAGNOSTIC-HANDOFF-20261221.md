> Historical receipt A1-498. This document records the first real HONOR 50 OTA 24025628 → 24025629.
> The next stage is A1-499 UI and the private candidate 24025630 / 100.2; current details and exact build receipt are in CELIKOM-A1-499-UI-POLISH-100X-OTA-CANDIDATE-HANDOFF-20261221.md.

---
# CELIKOM A1-498 — настоящее OTA на HONOR 50: SUCCESS + диагностика после установки
Дата: 21.12.2026

## Итог

**Настоящее OTA-обновление на HONOR 50 успешно выполнено: 24025628 (R4) → 24025629 (stable).**

Пользователь запустил «Скачать и установить» непосредственно из CELIKOM. Android открыл системные настройки разрешения установки неизвестных приложений для CELIKOM. Пользователь включил разрешение, вернулся в CELIKOM, подтвердил установку; APK скачался, системный установщик завершил обновление, приложение перезапустилось. После перезапуска пользователь подтвердил, что CELIKOM работает и визуально выглядит нормально.

Это не ручная установка APK и не fresh install. Пользователь не сообщал об удалении приложения или очистке данных.

### Android permission prompt

Запрос «разрешить приложению устанавливать неизвестные приложения» — штатное системное разрешение Android для источника установки. CELIKOM скачивает APK и передаёт его системному Package Installer; Android требует отдельного согласия пользователя на такой источник. В данном случае это не отказ OTA и не ошибка приложения. Пользователь включил разрешение для CELIKOM, после чего штатный сценарий продолжился.

## Релиз 24025629

- Package: `pro.celikom.yandex.nativeclonelab`
- VersionCode: `24025629`
- APK: `CELIKOM-A1-497-24025629-UPDATE-CENTER-OWNER-CANDIDATE.apk`
- APK size: `72,536,102` bytes
- APK SHA-256: `59bfccff9fe05d91cf721e71e58c112919c2d2c409ec56b08fec1ffefe7e1228`
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Build: [50803471921](https://github.com/manufact-test/nomusic/actions/runs/50803471921), artifact `17438544384`
- Exact candidate verification: [50804567900](https://github.com/manufact-test/nomusic/actions/runs/50804567900)
- Owner approval: [50811633469](https://github.com/manufact-test/nomusic/actions/runs/50811633469)
- Floki root publication: [50813953123](https://github.com/manufact-test/nomusic/actions/runs/50813953123)
- Independent external HTTPS acceptance: [50814190760](https://github.com/manufact-test/nomusic/actions/runs/50814190760)
- Stable manifest and both public APK routes passed external HTTP 200, exact size and SHA-256 checks before device installation.

## Device diagnostic

Received file: `CELIKOM-A1-Diagnostics-1797863242306.txt`

- Size: 271,296 bytes; 2,371 lines.
- OTA build marker: `A1498_R4_20261221` — `ACTIVE`.
- Captured app version: `V24025629`; forensic launch records also report `version_code=24025629`.
- Three launches since the version update are recorded.
- Account bridge is registered; account query returns one account; master token is present and decrypts without exception.
- App lifecycle ENTER/RETURN events are present.
- The export does not contain a fatal crash stack trace. There are Metrica SDK events tagged `EXC_OTHER`; the summary reports `METRICA_EXCEPTION_SUMMARY ... MUSIC_APP ... NONE`. Do not treat this alone as a CELIKOM crash.

The diagnostic corroborates the installed build/version after the user's report. The TXT does **not** contain a complete end-to-end OTA transaction journal for every download, archive-verification and Package Installer step; those steps are confirmed by the user's direct observation and the resulting installed version, not by a full updater event sequence in this export.

## Findings to carry into the next chat

### 1. Audio path works at a basic runtime level, but exact provenance remains unproven

The diagnostic records a correlated playback sequence with:
- fileinfo grant ready and DTO patch applied;
- cipher passthrough activity;
- one codec configuration and codec start;
- one AudioTrack play;
- one first positive ExoDataSource read.

However, `MAINLINE_AUDIT_PROOF` explicitly reports `EXACT_DTO_CIPHER_JOIN_UNPROVEN_TEMPORAL_ONLY_SOURCE_FIRST_READ_ONLY_YES`. Therefore the log shows that the audio path was active, but does not prove an exact selected-track → source → decoder join.

### 2. STOP/START snapshot needs review

`A1_481_FORENSIC` records:
- first selected snapshot after STOP: `mode_intent=STOP`, but `playback=PLAYING`;
- selected snapshot after START: `mode_intent=START`, `playback=PLAYING`;
- both snapshots: `UNPROVEN_NO_SELECTED_SOURCE_TO_DECODER_JOIN`.

This may be a stale/asynchronous snapshot or a real state mismatch. Do not label it a confirmed playback defect without reproducing it. Next chat should inspect the event order and compare it with the user's observed Stop/Start behavior.

### 3. Audio forensic instrumentation is incomplete

- `AUDIO_OWNER_PCM_TRIAL`: `STAGE=IDLE`, no accepted PCM bytes or writes.
- `NATIVE_170GPR_OBSERVER`: hooks attach, but target/metadata/playback state are not observed.
- Native 170GPR reader/owner counters are zero.
- Source batch is not connected; seek is not verified.

This is a diagnostic coverage gap, not proof that audio output is broken. Preserve the user's report that playback currently works.

### 4. My Wave loading/status behavior remains open

Earlier owner reports described «Моя волна» returning to a loading/status-updating state after pause, screen lock/unlock, pressing C or reopening, even when the track had already loaded. A separate earlier case involved a long pause (about 37 minutes), after which resuming appeared to reload the original player and return to pause/search/loading. The reload initiator was not proven.

The user also refers to a recent «какая-то загрузка» issue to recheck after the next publication. Its exact new reproduction is not fully specified in this checkpoint. Keep it separate from the OTA permission prompt; do not assume they share a cause.

### 5. Earlier spontaneous Yandex recovery event is unexplained

Before the OTA, the user reported that music suddenly resumed in the minimized Yandex app; after opening ordinary Yandex (which briefly lagged), it began working, and CELIKOM then also worked. The phone itself remained usable. No app source, release, manifest or server changes were made by the assistant during that observation window. Cause remains unknown; do not attribute it to a CELIKOM change without evidence.

## UI polish in 24025629

The agreed presentation-only changes were included:
- update status text can use the available card width;
- excess top padding/spacing in Update, Account/login, Support and Promo panels was reduced;
- Benefits/Friends spacing was intentionally left unchanged.

The user now says the application looks normal. Treat this visual review as accepted unless the user supplies new small corrections.

## Next-chat scope

1. Read this checkpoint and the A1-498/A1-497 handoff documents before touching source.
2. Review the diagnostic findings above, especially the STOP snapshot and unproven source/decoder join. Do not infer a confirmed audio defect from diagnostic gaps alone.
3. Keep the My Wave loading/status issue and the recent unexplained Yandex recovery event as separate open observations.
4. The user plans to send a couple of small UI corrections. Wait for those exact corrections before editing source or preparing a new APK.
5. Bundle only the agreed small UI changes into the next candidate, then repeat the real in-app OTA publication/install cycle on HONOR 50 to see whether the loading issue recurs after another update. Compare the same reproduction before/after; do not assume causality.
6. No speculative music, account, Stop/Start, My Wave, Windows or unrelated backend changes. Diagnose first and make the smallest justified fix only after reviewing the user's repro.
7. PR #158 stays Draft/unmerged. MAIN/GOLD `24025620` remains untouched. Current stable `24025629` is the accepted baseline; do not overwrite or roll it back casually.
8. No uninstall, data clear or manual APK installation for the next OTA test. Update the existing installation through CELIKOM.
9. The next publication is a planned future task, not authorized by this documentation checkpoint alone. Follow the protected owner-approval/release gate for the exact next candidate.

## Changes made in this checkpoint

Documentation only. No source code, APK, workflow, server, stable feed, release configuration or PR state was changed in this handoff.
