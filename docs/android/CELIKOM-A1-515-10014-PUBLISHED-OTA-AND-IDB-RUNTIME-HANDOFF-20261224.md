# CELIKOM A1-515 — 100.14 published OTA; A1-513 ID-B runtime handoff (24.12.2026)

## Release confirmed

- **Public Stable: CELIKOM 100.14 / versionCode `24025642`**, package `pro.celikom.yandex.nativeclonelab`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Source build commit `1f7809b0a377b5e7cdd57c56c6a8867edd045b5e`; source read-only witness implementation `b058e59646dd264d285c776b875e684ac5a256aa`.
- APK SHA-256 `99283a9a820a4738bfa4c1791b97dbd0b4441de18968ac68939db06adce5e713`, size **72 564 774 bytes**.
- Source-only checks [51453032749](https://github.com/manufact-test/nomusic/actions/runs/51453032749) SUCCESS; owner signed build [51453032697](https://github.com/manufact-test/nomusic/actions/runs/51453032697) SUCCESS; independent signed APK verify [51454579690](https://github.com/manufact-test/nomusic/actions/runs/51454579690) SUCCESS.
- Isolated CI Floki stage [51534157356](https://github.com/manufact-test/nomusic/actions/runs/51534157356) SUCCESS; protected owner approval [51534301296](https://github.com/manufact-test/nomusic/actions/runs/51534301296) SUCCESS.
- Floki root import/publication [51535894546](https://github.com/manufact-test/nomusic/actions/runs/51535894546) SUCCESS. Markers: `A1_497_ROOT_IMPORT_SPOOL_READY`, `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`, `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_515_10014_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED`, `A1_515_10014_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`.
- Floki no-op cleanup [51536459695](https://github.com/manufact-test/nomusic/actions/runs/51536459695) SUCCESS, marker `A1_515_10014_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`. No pending root maintenance; root timer active.
- Stable manifest: https://celikom.com/updates/android/a1-stable.json ; immutable APK: https://celikom.com/releases/android/a1/24025642-99283a9a820a4738bfa4c1791b97dbd0b4441de18968ac68939db06adce5e713.apk ; generic APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk .

## Phone acceptance is still pending

**Do not claim 100.14 is installed on HONOR 50.** Last user-confirmed device is 100.13 / `24025641`. User should only open CELIKOM → Обновления → Проверить обновления → Скачать и установить; no uninstall, manual APK, separate split/XAPK, data clearance or second phone. Then listen to several My Wave songs and provide a fresh CELIKOM diagnostics export.

## Owner's agreed test and immediate handoff instruction — 24.12.2026

**STOP HERE UNTIL THE OWNER POSTS THE NEW TXT DIAGNOSTIC IN THE NEXT CHAT.** The owner is transferring to a fresh chat specifically to send the test results. The next assistant should read the handoff documents and existing code context, acknowledge the exact task/boundaries briefly, and then **not** make new commits, publish an APK, request approvals, start unrelated investigations or repeat the earlier completed MediaItem/epoch root-cause analysis before receiving this diagnostic. The documents are now saved; nothing else is requested yet.

**Owner's exact minimal test:** install the already published CELIKOM 100.14 (`24025642`) through the app's Update Center; use «Моя волна» to listen/skip through 10–15 different tracks consecutively, allowing several tracks to play around 15–20 seconds; then export and attach the complete, freshly generated CELIKOM TXT diagnostic. No need for a hand-copied track table, special VPN tests, manual APK installation, reinstall, clearing app data, server/admin access or button-state exercises.

**First actions after receiving the file:** verify that the file actually corresponds to installed 100.14 / `24025642` and the new capture window. Parse `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`, `A1_513_IDB_READONLY_COVERAGE`, child/prepare/issuer/producer evidence, exact source/current Period witnesses; compare title/artist/album/public ID for the *same* selected track and verify no one-song shift or prefetch bleed. Explain rejected/incomplete matches using actual source-reference evidence. Review missing setter epochs 3/12/16/17 in their historical context, event sequence/revision gaps, bounded-log drops and critical archive dropped-count. If these are not reproduced, do not manufacture a fault.

**Pass condition:** trustworthy, repeatable correct public ID-B plus title, artist and album for the exact currently selected track, with no neighbour-track contamination; original ID-A, song availability, status and buttons unchanged. If not achieved, make only the narrow, evidence-based read-only ID-B fix and request a new owner-signed OTA only when justified. **Never connect ID-B to the admin system or the two internal green button marks without a separate explicit owner task after proven completion.**

## One task: finish ID-B; do not revisit completed analysis

Existing ID-A, FileInfo strict join, song availability, status/buttons are working and are **not** to be rewritten. A1-513 already established why direct `MediaItem ==` failed in 100.13: Current Source MediaItem and selected Timeline MediaItem are different objects. It uses existing original Ir8/derived Of6 child birth and factory witnesses, not a heuristic by title/order/timing.

100.14 includes an isolated **read-only** ID-B witness: historical successful setter reference, original child/descriptor/factory/album/prepare source, original FileInfo public ID argument, producer frame and exact selected Current Period/SLOT_B MediaItem. It retains historical setter epochs across prefetch; old audio admission still latest-only. Metadata (title, artist, album) is read from the exact selected MediaItem only after reference proof. No global MediaSession status or prior/following song as identity.

**Runtime questions requiring proof from the next phone diagnostic:**
1. Does `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM` deliver exact, complete ID + title/artist/album for the same selected source/track, or why not? Compare all object tokens and exact/witness statuses. Do not count guessed metadata.
2. Check missing setter epochs **3, 12, 16, 17** in the historical 100.13 context (epoch 14 later had exact ID). For 3, issuer callback was late; for 12/16, API issuer evidence expired after 30 seconds; 17 response URL alone is insufficient. New retained read-only witness must prove, not backfill historical setter state.
3. Check prefetch isolation: no one-song shift, no wrong neighbour ID; check `seq`, `revision`, dropped bounded log vs critical archive. In 100.13 critical archive 127 events/dropped 0, bounded log dropped tail 825; investigate a genuinely missing event without rewriting global logging.
4. Verify ordinary playback, navigation and both original buttons/states are unchanged. Any regressions require a narrow fix only after concrete evidence.

**Hard boundaries:** Do not change ID-A, core song existence detection, availability/status/button logic, audio path, Player/patch/MediaSession/My Wave, FileInfo request/response/strict join, API, backend, admin, Windows, MAIN/GOLD 24025620. Work only in `main`; approval branch strictly for protected owner approval. Admin integration is blocked until ID-B is proven complete on the phone and user gives a separate instruction.

If another diagnostic OTA is needed, follow [A1-497 standard release procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md). Owner action is only Review deployments → Approve and deploy. Never send manual APK or request Run workflow; never state completion without device verification.
