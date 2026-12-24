> **HISTORICAL / SUPERSEDED 25.12.2026.** Этот документ описывает промежуточный приватный кандидат CELIKOM 100.25 / 24025653 и ожидание owner approval на тот момент. Он больше не отражает текущий статус: approval 100.26 и Floki root publication завершены. Текущий Public Stable — **100.26 / 24025654**. Не повторять approval или публикацию 100.25. Актуальная инструкция и точка остановки: [A1-546](CELIKOM-A1-546-10026-PUBLISHED-WAIT-HONOR50-IDB-DIAGNOSTIC-HANDOFF-20261225.md).

---

# CELIKOM A1-545 — 100.25 diagnostic candidate / owner approval wait

**Статус на 25.12.2026:** приватный APK 100.25 собран, подписан, независимо проверен и прошёл изолированный CI stage. **Сейчас ждём ручного owner approval. Никакой публичной публикации или OTA ещё не было.**

## 1. Текущие версии

- PUBLIC STABLE: CELIKOM 100.24 / `versionCode=24025652`.
- PRIVATE CANDIDATE: CELIKOM 100.25 / `versionCode=24025653`.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Install mode: `UPDATE_EXISTING` only. Fresh install запрещён.
- Android manifest `versionName=2025.10.4 #120.1gpr`; CELIKOM candidate identity — `24025653`.
- APK size: **72 581 158 bytes**.
- APK SHA-256: `c056471cc60b63371228ea7a7c8c5f84dce0e850726f15a1a6173c814a66c1d7`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Source commit: `e32df1e6b1806cd11efc312499bf835143e9dc83`.

## 2. Проверенная CI-цепочка

1. **Source/JVM:** [51675961440](https://github.com/manufact-test/nomusic/actions/runs/51675961440) — SUCCESS. Exact main 100.25 prebuild gate, source contracts, A1-513 and A1-530 JVM regression passed.
2. **Private signed build:** [51675961463](https://github.com/manufact-test/nomusic/actions/runs/51675961463) — SUCCESS. Artifact `celikom-a1-497-24025653-update-center-owner-test-private`, ID `17805227928`. Single APK, signed with permanent owner signer, `UPDATE_EXISTING`.
3. **Independent APK verify:** [51677118482](https://github.com/manufact-test/nomusic/actions/runs/51677118482) — SUCCESS. Exact signed bytes, certificate, package and manifest verified.
4. **Isolated CI staging:** [51677225505](https://github.com/manufact-test/nomusic/actions/runs/51677225505) — SUCCESS. This is a runner spool only; **NOT Floki root**, not production, no public feed.
5. **Protected owner approval:** [51677543279](https://github.com/manufact-test/nomusic/actions/runs/51677543279). Preflight SUCCESS; `verify-owner-request` completed successfully. Deployment job `Record owner-approved Android A1 SHA for root-only publication (no rebuild)` is waiting for manual approval in environment `android-stable-production`.

The owner approval run is pinned to source run `51675961463`, source commit `e32df1e6b1806cd11efc312499bf835143e9dc83`, versionCode `24025653`, SHA `c056471cc60b63371228ea7a7c8c5f84dce0e850726f15a1a6173c814a66c1d7`. Preflight confirmed the required reviewer `manufact-test` and the deployment branch allowlist `feature/android-main-update-center-20261220`.

## 3. What owner approval does — and does not do

Owner action:

- Open [approval run 51677543279](https://github.com/manufact-test/nomusic/actions/runs/51677543279).
- Select **Review deployments → Approve and deploy** for `android-stable-production`.

That approval records the exact owner-approved SHA marker on main. **It does not publish the APK.** Root promotion is a separate, root-owned stage and has not been requested or executed. After the approval run completes, verify the marker readback and STOP. Do not edit the root-promotion request, trigger root publication, update public HTTPS feed, or start OTA without a separate explicit owner signal.

## 4. Runtime status — not yet tested

The APK provenance explicitly reports:
- `build_mode=PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`.
- `native_runtime_tested=false`.
- `audio_tested=false`.
- `native_runtime_gate=NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`.
- `redroid_account_prompt_test_status=NOT_TESTED`.

Therefore CI success does not prove installation, app startup, account prompt, ID-B runtime output or audio correctness on HONOR 50. Do not describe the diagnostic as runtime-validated.

After a separately authorized root publication and OTA, the owner must install through the normal CELIKOM update flow on HONOR 50, use My Wave normally for a batch of songs, save the resulting diagnostic TXT, and provide it for read-only analysis. The check is whether original Track title/artist/album are complete for the 11 exact chains, no neighboring-track shift appears, and the first rejected frame remains rejected.

## 5. A1-545 technical scope and immutable boundaries

Source patch commit: `9b28f922e4a6c46964e1929680f75af666fbe0bb`. The 100.25 build commit includes that source patch plus version-gate/builder mapping for 24025653.

- Exact signed `audio.c.extends` (`artistTitle`) is accepted for original Track artist metadata.
- Exact signed `audio.b.finally` remains supported.
- `artistTitleSurrogate`, MediaSession, UI/display data and adjacent-track fallbacks are forbidden.
- ID-B core acceptance, issuer gate and anti-shift equality `Track.default == creatorKey == setterId` were not relaxed.
- ID-A is immutable: current-song identification, primary Track ID, audio substitution/playback, ExoPlayer/Media3/decoder, MAIN/GOLD 24025620.
- Do not change buttons/statuses, production FileInfo, admin, server, Windows, web, Update Center or public distribution as part of this diagnostic.

Historical source-only detail: [A1-545 source patch](CELIKOM-A1-545-10024-SIGNED-ARTIST-SUMMARY-IDB-METADATA-CORRELATION-SOURCE-ONLY-20261225.md).

## 6. Current exact stop point

<badge>WAITING FOR OWNER APPROVAL</badge>

The only pending action is the manual approval in [run 51677543279](https://github.com/manufact-test/nomusic/actions/runs/51677543279). No Floki root, public stable publication, public HTTPS update, OTA, or HONOR 50 runtime test has occurred. After the owner approves, verify the run and marker, then stop for separate direction before root promotion.
