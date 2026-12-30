> **АКТУАЛЬНОЕ ПРОДОЛЖЕНИЕ:** [A1-568 — строгая передача перед тестом HONOR 50](CELIKOM-A1-568-10039-HONOR50-DIAGNOSTIC-WAIT-STRICT-HANDOFF-20261227.md). Эта A1-567 запись фиксирует факт сборки и выдачи 100.39; A1-568 содержит единственные действующие ограничения и чек-лист диагностики. Никакой новой APK, коммитов или публикации до следующего указания.

# CELIKOM A1-567 — приватная 100.39 готова, проверка HONOR 50 ожидается

Дата фиксации: 27.12.2026. Только ветка `main`.

## Точный релиз

- **Private owner-only APK:** CELIKOM 100.39 / versionCode `24025667`; обновление `UPDATE_EXISTING` поверх 100.38 / `24025666`, без удаления данных.
- **Public Stable не менялась:** CELIKOM 100.31 / `24025659`. Нет OTA, Stable, Floki, production deployment и публичного релиза.
- **Signed build run:** https://github.com/manufact-test/nomusic/actions/runs/52025234424 — `SUCCESS` обеих jobs `validate-private-target-generators` и `build-and-deliver`.
- **Build source commit:** `561725ca17105b79bec5b695218ec15baa5dcf2b` с явно согласованным маркером private build.
- **Artifact ID:** `17942895690`, архив `celikom-a1-497-24025667-update-center-owner-test-private`; ZIP size `52747005` байт (GitHub artifact metadata).
- **APK:** `CELIKOM-A1-497-24025667-UPDATE-CENTER-OWNER-CANDIDATE.apk`, размер `72626214` байт, SHA-256 `5ada9368521e453c830a07edf23d8b400fb5406d92297ad7bebf974cbb4207ac`.
- **Package:** `pro.celikom.yandex.nativeclonelab`; original Yandex versionName `2025.10.4 #120.1gpr`.
- **Persistent owner signer SHA-256:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Source-built artifact confirms `owner_signer_verified=true`; mode `UPDATE_EXISTING`; `first_install_authorized=false`; `product_release=false`; `distribution_only=true`.
- Extracted APK directly issued to the owner in chat as `CELIKOM-100.39-24025667-private.apk`; exact APK was locally SHA-256 verified against artifact `SHA256SUMS.txt` and `BUILD-PROVENANCE.json`. All 4 archive file hashes matched.
- APK status: **PACKAGE PASS, RUNTIME PENDING**. Not yet installed/tested on HONOR 50. Neither the live source → Decoder → Audio Output join nor audio output is proven by A1-564.
- Earlier first private attempt [52024230078](https://github.com/manufact-test/nomusic/actions/runs/52024230078) failed before packaging on missing Python colon in a candidate version guard; **no APK artifact from that run**. Corrected at `63b5a26fc33569a1708821132b079cf1da284313`; fail-fast builder AST guard at `da424fa6ad7798be91ae039c1db8b0bc598324c6`. Rerun 52025234424 passed.

## Product scope

- **A1-563:** Android shared proof-backed ID-B informational proposal/upload statuses in WebPanel and notifications. Buttons/action gates remain ID-A.
- **A1-564:** offline analyzer for existing TXT; no new runtime observer, no audio-path changes.
- **A1-566:** Android admin proposal/upload POST uses exact current proof-backed ID-B (A1-512+A1-513), no fallback to ID-A. Existing ID-A action gates, FileInfo and current-song semantics unchanged.
- Windows, Chrome extension, server/API, admin, database, GOLDEN 24025620, audio core, signing process and OTA internals unchanged.
- Old administrative proposals containing short ID-A remain historical entries, **not automatically migrated**.

## Verified CI before owner APK

- Source-only A1-562 / ID-B: [52025041786](https://github.com/manufact-test/nomusic/actions/runs/52025041786) **SUCCESS**.
- A1-563 / UI + ID-B / protected ID-A: [52024230073](https://github.com/manufact-test/nomusic/actions/runs/52024230073) **SUCCESS**.
- Owner prebuild static/rollback and GOLDEN gates: [52025041784](https://github.com/manufact-test/nomusic/actions/runs/52025041784) **SUCCESS**.
- Final owner-private workflow [52025234424](https://github.com/manufact-test/nomusic/actions/runs/52025234424) **SUCCESS** (version, signer, source ancestry, artifact checks).

## Next action: HONOR 50 acceptance

Owner installs private 100.39 manually **over existing 100.38**, without uninstall/clear data. Verify app shows 100.39; normal original/CELIKOM playback and My Wave; two informational status badges; send one real song proposal and confirm admin card displays exact public ID-B and opens the same song in Yandex Music; optionally test authorized upload of own audio. Send fresh diagnostic TXT and any mismatch details. Do not prescribe a fixed song list and do not repeat already-completed 100.38 first-song forensic analysis. Mark runtime PASS only from device evidence.

No new APK, Stable/OTA/Floki/commits to product code without fresh request.
