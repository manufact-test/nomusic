> **Исторический снимок ДО одобрения. С 24.12.2026 запрос закрыт:** владелец одобрил [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116), root-публикация [51567853752](https://github.com/manufact-test/nomusic/actions/runs/51567853752) SUCCESS, cleanup [51568545184](https://github.com/manufact-test/nomusic/actions/runs/51568545184) SUCCESS. Актуальный статус см. [A1-524](CELIKOM-A1-524-10017-PUBLISHED-OTA-AND-IDB-HONOR50-HANDOFF-20261224.md).

# CELIKOM A1-523 — 100.17 / 24025645: signed, verified, approval waiting

**Дата:** 24.12.2026. **Branch source:** `main`, **owner approval branch:** `feature/android-main-update-center-20261220`.

## Что подготовлено

User authorized one signed production OTA candidate after A1-522 source-only correction. No audio, ID-A, general CTA/status, FileInfo strict join, backend, Windows, admin, or first-install changes. The A1-522 fix is read-only ID-B only; its real-device success remains **unproven**.

**Candidate:** CELIKOM **100.17 / versionCode `24025645`**, `UPDATE_EXISTING`, package `pro.celikom.yandex.nativeclonelab`, persistent owner certificate `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

- Source commit: `0174120ed05789b7b001c01fbe876bf2b1829295`.
- Source checks: run [51564008558](https://github.com/manufact-test/nomusic/actions/runs/51564008558), **SUCCESS**.
- Single owner-signed build: run [51564008766](https://github.com/manufact-test/nomusic/actions/runs/51564008766), attempt 1 **SUCCESS**. APK SHA-256 `3fc7f32e75ce04b7daced420fd9893215d08fa8ad9860dda1cbf85eef887c757`, size **72 568 870 bytes**. Private artifact ID `17759521129`, ZIP digest `0f563eadca5752213601e95550966fcfbd49c3c15de6f340d77d5f4752a11cae`, size 52 690 347 bytes.
- Exact independently verified APK: run [51565283617](https://github.com/manufact-test/nomusic/actions/runs/51565283617), **SUCCESS**. Run SHA `d494eaf2e7060114580e85cb5519022959aac31f`; verified metadata artifact ID `17759329101`, ZIP SHA-256 `a1384060551b260a607b23a9665a89b4611e699d033f09747bb5dceedf07fe29`, 465 bytes.
- Isolated Floki staging: run [51565399291](https://github.com/manufact-test/nomusic/actions/runs/51565399291), **SUCCESS**, marker `A1_497_PRIVATE_SPOOL_READY 24025645 ...`. This runner spool is NOT root receipt.
- Promotion request: `feature/android-main-update-center-20261220:.github/release/android-a1-497-promotion-request.json`, commit `6de2f4869ee6a70770d78da6232f1a8c03112b8e`, schema 2 with exact pinned SHA/run/source and baseline `24025630` / `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`.
- Protected owner gate: run [51565508116](https://github.com/manufact-test/nomusic/actions/runs/51565508116), **preflight SUCCESS, production environment waiting**. Reviewer `manufact-test` must select **Review deployments → Approve and deploy**.

## Строгий стоп

**NOT YET PUBLISHED**: previous public 100.16/24025644 remains the sole confirmed Stable. Do not start root publication before exact GitHub owner approval SUCCESS and automatic marker update in `main`.

After approval follow [A1-497 procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md):
1. Check protected run success and approved marker with `version_code=24025645`, `source_run=51564008766`, exact SHA and approval run ID.
2. Use existing root maintenance bridge with exact GitHub API artifact IDs/names/digests, build and verify identities, signed APK identity, approval and root-owned artifact import. Read token ephemeral, systemd timer restore even if errors.
3. Independently validate root owner HTTPS receipt, public immutable and generic APK exact SHA/size, `a1-stable.json` version 100.17 and exact SHA.
4. Restore `.github/deploy/floki-maintenance-request.sh` safe no-op and verify cleanup workflow SUCCESS and no pending command.
5. Update docs/ledger status after real root publication. HONOR 50 acceptance remains pending until owner updates through existing CELIKOM Update Center and sends full TXT.

**No ID-B admin/API/UI integration.** Only after runtime proof of one current song's ID+title+artist+album with precise Source/Period/MediaItem chain and manual owner validation can an independent admin assignment be considered.
