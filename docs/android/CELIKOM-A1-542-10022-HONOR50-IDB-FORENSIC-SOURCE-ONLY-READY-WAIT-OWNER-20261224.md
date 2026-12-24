> **ИСТОРИЧЕСКИЙ SNAPSHOT A1-542.** На момент создания 100.22 была последней публичной версией и документ фиксировал SOURCE-ONLY этап. Позднее по отдельному разрешению владельца была собрана и опубликована 100.23. Текущий статус, новый APK, release chain и ожидание HONOR 50 TXT описаны в [A1-543](CELIKOM-A1-543-10023-PUBLISHED-HONOR50-IDB-DIAGNOSTIC-WAIT-20261224.md).

---
# CELIKOM A1-542 — HONOR 50 / 100.22 ID-B forensic → unified SOURCE-ONLY corrections

**24.12.2026. Scope:** only independent Android ID-B read-only code, diagnostic export, and JVM tests. **NO NEW APK / NO RELEASE / NO OWNER APPROVAL / NO FLOKI.** Latest public stable remains **CELIKOM 100.22 / versionCode 24025650**, owner-approved APK SHA-256 `6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`. Official release/OTA was completed in A1-540, never repeat it for this source-only stage.

## New real HONOR 50 TXT, signed 100.22 runtime

Diagnostic `CELIKOM-A1-Diagnostics-1798136456461.txt` from owner includes `WINDOW_BUILD_VERSION=V24025650`: the newly released version is *running on HONOR 50*. This supersedes A1-541's previous "OTA offer visible, install unconfirmed" checkpoint, but **does not imply ID-B accuracy**.

- Whole `A1_530_IDB_AUDIT_SECTION` BEGIN/END present. 102 read probes, 16 selected retained frames/16 Factory probes; no frame or child eviction, no graph read errors. Baseline 100.21: 72 reads, 11 selected frames/11 Factory probes, 0 completed ID-B.
- **100.22: 0/16 `idb_complete=YES`; 16 Factory failures** `INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE`. Selected `u24` source locked branch: `a1537_child_typed_field_state=NO_TYPED_FIELD`, retry `MISSING_OBJECT`, independent proof `NO`. Outer `Or2$a → selected RetryingBalancingDataSource$b` and nested `Kf4$a` are both witnessed, but that is not sufficient by itself.
- Source-bound signed original Track ID/title/album were read in 16/16; `Track.default == creatorKey == setterId` for all 16. **Artist name failed 16/16** with `ARTIST_LIST_TYPE_OR_NAME_INVALID`; original source metadata remains partial; selected `Of6.case → gg6` title/artist/album are empty. No public ID-B is formally authenticated.
- Title comparison: 13/16 exact title matches; three differ. `Хватит (Remix By SLIMUS)` vs original `Хватит` (ID candidate 144285923); later source titles `Так плохо` (candidate 119952849) and `Вика любит ПЭПЭ 2` (candidate 146068412) appear against previous displayed titles. These are **only potential display lag/alternate-edition clues**, not proven ID-B shifts or correct IDs. Do not infer identity from MediaSession, song order, time, adjacent frames or prefetch.
- Original full diagnostic trace itself drops a segment, but A1-530 independently retained all 16 selected frames. The 100.22 runtime indicates no confirmed ID-B improvement versus 100.21; richer signed Track evidence is the genuine improvement.

## Unified A1-542 read-only source edits on main

Source-only commits (in this order): initial `53b3103350292a7aa66f217b0d9c0d0d9fc9e468`, test correction `67fc8a82b062fe776639ca95d0f0eac80a665f59`, complete guarded fix `a8237fc28bdd3768e4c45daf2d4c34f3ed8e4ef0`.

Only these source paths were edited:
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/A1530IdBSessionAudit.java`
- `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/A1530IdBSessionAuditTest.java`
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/StageBAudioEvidence.java` — only ID-B guard/comment, no audio code.

A1-542 changes:
1. **Signed Factory fail-closed proof** checks unique typed fields across exact signed inheritance, with separate checked route for `u24 → t24 → RetryingBalancingDataSource$b` (no field-name guess), while preserving `CC2$a` exact null and existing signed chain cases. Reject missing/ambiguous/unreadable concrete fields, wrong delegate/retry, wrong or third opened nested factory.
2. **Signed original artist names** allow exact signed `ru.yandex.music.data.audio.b` subclasses with exactly one inherited signed String `finally` name field; reject unrelated types, NULL, blank names and duplicate fields. This may or may not fix the HONOR 50 artist layout: only a new device TXT can confirm.
3. **Anti-shift remains fail-closed**: existing `Track.default == creatorKey == setter.publisherTrackId` guard unchanged. An additional explicit exact FileInfo issuer gate was added in the ID-B resolution method, no fallback to ID-A, playlist position or UI.
4. **Bounded non-authorizing A1-542 diagnostics**: `a1542_child_t24_field_state`, first child field shape, first signed artist runtime class/field shape, original-vs-display title, preceding source title match (explicit `NOT_PROOF`). These fields are strictly observational; not used in acceptance or product status.
5. **JVM positive/negative tests**: typed concrete factory, inherited typed fields, null/missing/ambiguous concrete delegate, wrong nested/prefetch, signed artist derived class and blank/null cases, exact source metadata/Track ID, diagnostic fields.

**Verified:** source-only gate and JVM suite [GitHub run 51644119553](https://github.com/manufact-test/nomusic/actions/runs/51644119553) **SUCCESS**. Private owner workflow [51644119534](https://github.com/manufact-test/nomusic/actions/runs/51644119534) validate **SUCCESS**, `build-and-deliver=SKIPPED` (NO APK). Independent pinned publisher-source Android module build/JVM run [51644119570](https://github.com/manufact-test/nomusic/actions/runs/51644119570) was **still in progress when this document was authored**; check actual final conclusion before reporting compile PASS.

## Absolute restrictions and next owner gate

- Never change ID-A identification, substitution, original audio, ExoPlayer/Media3/decoder, MAIN/GOLD 24025620, FileInfo production, signing, publisher state/status/buttons (`publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`), site, Floki, OTA, backend/API/admin, Windows or separate A1-514 first install.
- ID-B remains only independent read-only diagnostic; no automatic admin/UI integration even if a future ID-B candidate passes local JVM tests.
- **Before any release:** report exact current source checks and pinned signed-module run, scope, known limitations. Await **a separate explicit release permission from owner**. If authorized then follow [A1-497 standard Android release procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md), source work in `main`, special feature branch for owner deployment approval only. Owner alone clicks Review deployments → Approve and deploy; no manual APK or server upload. Public 100.22 must remain untouched until that approval.
- A future diagnostic OTA, if approved/released, still needs a fresh HONOR 50 TXT and manual owner checking of any Yandex Track ID links to actual played songs before asserting 100% accuracy.

