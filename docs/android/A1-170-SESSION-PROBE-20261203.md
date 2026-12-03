> **SUPERSEDED BY OWNER INSTRUCTION — DO NOT INSTALL OR USE.** The owner already has the full CELIKOM A1 Yandex Music clone with its diagnostic panel at the top. The required workflow is to play the test track in that same installed clone and press **«Скопировать диагностику»**. No separate sessionProbe, native-companion, equalizer or diagnostic APK is required. See [NEXT-CHAT.md](NEXT-CHAT.md) for the corrected owner procedure. This file remains only as historical evidence of the rejected sidecar experiment.

# CELIKOM Android A1 — read-only session probe APK (2026-12-03)

## Purpose

This is a small companion APK to obtain the current Yandex Music track/session/queue identifiers from the public Android media-session surface. It is **not** the CELIKOM audio-substitution APK and does not hook or modify Yandex.

It is useful for the next Track → Queue identity step, where the active Wzi/queue item must be matched to the exact CELIKOM local-file binding.

## Build

- Flavor: sessionProbeDebug
- App label: CELIKOM — проверка трека
- Package: pro.celikom.nativeprobe.sessionprobe
- Version: 0.1.0-session-probe
- Installs side-by-side with the existing pro.celikom.nativeprobe app; no uninstall/update is required.
- CI **#47078617984 — SUCCESS**
- Artifact **#15704663016**: celikom-session-probe-debug
- APK SHA-256: f2cd33ee3b79563df3d8a7d38e7fa67e43742e2d29912d30f6329ad1c415e70a
- APK size: 12,543,460 bytes

## Safety and scope

The sessionProbe flavor:
- does not request notification-listener access, root, Xposed/LSPosed, Internet, microphone or storage permission;
- uses only the public/exported Yandex Media3/MediaBrowser session surface discovered by PublicMediaProbe;
- does not send play, pause, seek, queue, volume or other playback-control commands;
- does not start attenuation/tone tests;
- does not export or modify the installed Yandex package;
- hides the old audio-effect tests and Yandex package-export control.

If Yandex does not expose a compatible public service, the report records that result. No failure fallback mutates playback.

## Owner test

Use the current agreed acoustic reference track: **«Как в 2010-м» — Тотемы и Ямыч, «Восточный округ»**.

1. Install the APK normally. It is a separate app and does not replace the existing CELIKOM app.
2. Start the reference track in the ordinary Yandex Music app and leave it playing.
3. Open **CELIKOM — проверка трека**.
4. Tap **«Проверить состояние плеера Яндекса»** once.
5. Wait 5–10 seconds.
6. Tap **«Скопировать отчёт»** and send the report in the CELIKOM chat.
7. Do not run any other checks.

The report may provide a Media ID, Queue item ID, and public URL ID candidate. These are candidates, not yet a verified CELIKOM trackId/albumId/edition tuple. Do not treat them as a local-file binding until the exact local library record and file are matched.

## What this does not prove

- It does not expose the internal Lavn selected child, Ledj SampleStream identity, active Lkg8 delegate or first DataSource open/read.
- It does not prove that the public Media ID equals Wzi's stable String field or the CELIKOM trackId.
- It does not activate NativeProxyDataSourceFactory.
- It does not test audible substitution.

The actual source-first Factory Proxy → DataSource Proxy remains dormant. This APK only collects the public session/queue evidence needed to continue without guessing.
