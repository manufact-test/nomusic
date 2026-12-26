# CELIKOM Android — A1-562 / 100.36 HONOR 50 diagnostic analysis → private 100.37 APK task

**CURRENT AUTHORITATIVE HANDOFF — 26.12.2026.** The A1-562 implementation, required source/Android checks and private owner-signed 100.37 build are complete. The actual APK has been delivered. The only remaining acceptance step is the new HONOR 50 runtime diagnostic after the user installs 100.37 over 100.36. Do not publish or promote this candidate. See the final build record in section 12 and the current handoff `CELIKOM-A1-562-10037-PRIVATE-APK-ISSUED-HONOR50-RUNTIME-PENDING-20261226.md`.

**Repository:** manufact-test/nomusic  
**Branch:** main only  
**Current PUBLIC STABLE:** 100.31 / versionCode 24025659 — unchanged.  
**Installed private HONOR 50 candidate:** 100.36 / versionCode 24025664.  
**Expected next private candidate:** 100.37 / versionCode 24025665, only after confirming current main, ledger and every version guard.  
**Latest diagnostic:** CELIKOM-A1-Diagnostics-1798280181402.txt; WINDOW_BUILD_VERSION=V24025664. When starting the next chat, attach this exact TXT together with the handoff message. If the attachment is missing, request only this file before changing code; do not ask the user to repeat the test.

## 1. Project and exact goal

CELIKOM Android is the Android client/patch project for Yandex Music. This task is exclusively about **ID-B**: an independent, read-only proof that the original public Track ID belongs to the exact original Track/Album and the exact Source/DataSource that was positively read while that source was current.

ID-B must never feed, replace, alter or influence ID-A. It must not change playback, song matching, substitution, UI, statuses, actions or the audio route.

**Goal:** make the first positive read eligible for a later exact signed-original-Track-ID proof when that ID becomes available asynchronously, without requiring an unrelated next-track callback and without ever borrowing an ID from another Source/DataSource/Track. Then deliver a private 100.37 APK for manual HONOR 50 testing.

## 2. Absolute prohibitions — do not cross these boundaries

### ID-A is frozen

Do not change ID-A code, algorithms, inputs, outputs or contracts:
- current-song detection and the primary/public Track ID used by the product;
- matching, song replacement/substitution and all production song-state decisions;
- production status calculations, buttons, actions, upload/suggestion flows and their eligibility;
- production FileInfo behavior or any API/backend contract.

Do not route ID-B results into ID-A, the UI, actions, statuses, API or admin.

### Audio and playback are frozen

Do not change:
- GOLDEN audio baseline 24025620;
- Yandex Music original player, queue, My Wave, Start/Stop, ExoPlayer, Media3, decoder, PCM, Cipher, audio routing/output;
- original Source creation/selection/open/read/close, seek, pause/resume, timing, cache, automatic transitions or playback lifecycle;
- owner grant/admission or the production FileInfo/Cipher replacement path.

No new player, no second player, no audio restart/stop, no Source replacement, no Period re-prepare, no seek, no vendor-object mutation and no change to the original audio output.

### Other project areas are out of scope

Do not touch Android UI/statuses/Update Center/OTA, authentication/accounts, backend/API/admin/server, Windows, browser extension, website/CMS, Floki/root publication, signing infrastructure/keys, or the separate A1-514 first-install task.

Do not expose or copy signing secrets. Do not change any of these areas as cleanup or convenience work.

### Git rules

- Work on main only. At the beginning, fetch the actual current main HEAD and inspect recent commits, working tree and active workflows. The main HEAD before this documentation-only handoff was 10d3c89741867f0f405c4d6d916b5c62f96f0e33; documentation commits now advance it, so do not assume that SHA is still HEAD.
- Do not use a feature branch, blind merge/cherry-pick, force-push, hard reset, history rewrite or recovery-branch deletion.
- Before editing, list the exact files in scope. Preserve all unrelated changes.
- No source changes outside the ID-B read-only path and the minimum necessary focused tests/version guards/build workflow changes. If a necessary change appears to cross a protected boundary, stop and explain; do not improvise.

## 3. Verified 100.36 build baseline

100.36 was already built, signed and delivered. Do not rebuild or redeliver it.

- CELIKOM private version: 100.36 / versionCode 24025664.
- Package: pro.celikom.yandex.nativeclonelab.
- Install mode: UPDATE_EXISTING only.
- Delivered file: CELIKOM-100.36-24025664-private.apk.
- Size: 72,601,638 bytes.
- APK SHA-256: 584c52c1334d0c3895215ee38c0445a240350ef677c7ff17e202d0ceb96ad20b.
- Persistent owner signer certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Owner-signed private build: Actions run 51931509701 — SUCCESS; artifact ID 17905309022; source commit 9f20f9c14c29c4bf0eba6fc17e66247f7a9d8b01.
- A1-562 source-only checks: run 51931509754 — SUCCESS.
- A1-511 source-only version-gate correction to 24025664: commit e49d8ff0bf499aa6f821ae84af5a8ce51c029fe7; run 51932496570 — SUCCESS.
- Public Stable 100.31 / 24025659 was not modified. No public release, OTA, approval or Floki publication occurred.

Build provenance for 100.36 said native_runtime_tested=false and audio_tested=false. The user has now run the APK on HONOR 50 and supplied a diagnostic, but that does not make the CI build itself a native-runtime test. Do not claim runtime acceptance beyond what the actual TXT proves.

## 4. 100.36 HONOR 50 diagnostic — established facts

File: CELIKOM-A1-Diagnostics-1798280181402.txt.

### First song: not proven

The first song displayed was «Минутная слабость» / Kerry Force.

At the first positive Source read:
- Source token: 2DB5106
- Track token: AB583C7
- Album token: 59EDF4
- actual DataSource token: A8FD8F3
- owner holder token: 71CCC1A
- setter epoch: 1

At that read, creator ID was UNKNOWN / TRACK_FLOW_NOT_OBSERVED. A1-562 emitted READ_SOURCE_SIGNED_TRACK_UNPROVEN and stored A1_562_IDB_CURRENT_READ_PENDING with status STORED. A repeated observation of the same Source and same DataSource still showed ID pending. There is no exact A1-562 late proof for this first Source in the retained event stream or critical archive.

The A1-513 read-only coverage summary reports:
- pending_source_reads_observed=1
- pending_source_reads_retained=0
- pending_source_reads_consumed=0
- pending_source_reads_expired=1
- pending_source_reads_evicted=0
- pending_source_reads_rejected=0

The pending entry is bounded to 16 records and currently has a 30,000 ms maximum age. It also uses weak references. The current expiry counter combines age expiry and loss of one or more weak references; it does not identify which cause occurred. The later exact read for another song occurred about 59 seconds after the first pending record, so the first record was already outside the 30-second age window by then.

### Do not assign the next song's ID to the first song

ID 75371594 is not proven for «Минутная слабость». The same ID is later proven by exact A1-562/A1-512 evidence for the next track «Плачь и смотри», using a different Source (4EDBE14), Track (9C36BD), Album (E5F14B2), DataSource (4B5944F), holder (C1FD79D) and setter epoch 2.

An archived candidate record showed the MediaSession snapshot title «Минутная слабость» alongside that numeric candidate. That snapshot was stale. The exact source/Track proof belongs to «Плачь и смотри». **Never use MediaSession title, snapshot ID, display metadata, a FileInfo URL alone or a neighboring song to transfer an ID to the first Source.**

A different DataSource is not a retry of the original read. The diagnostic correctly rejected a read whose DataSource did not match the originally linked DataSource. Preserve that fail-closed behavior.

### Later tracks: successful ID-B proofs

The critical archive contains five exact A1-562/A1-512 first-read joins for later songs, including:
- 75371594
- 145513615
- 101253094
- 117374375
- 107704515

These are five later-track proofs, not evidence that the first song was resolved. The 100.36 build therefore demonstrates that immediate ID-B confirmation works on later songs while the first-song pending/late path remains unproven.

### Diagnostic completeness

The export contains MAINLINE_DIAGNOSTIC_SESSION_GAP with TAIL_DROPPED_BYTES_299478_EVENTS_1032. The A1-513/A1-562 critical archive retains important proof records, but do not claim that every unrelated mainline event is present. Use the retained events and summaries without inventing missing events.

The A1-513 coverage summary reports 93 join attempts, 14 exact complete chains and 79 unavailable/incomplete callbacks; the 79 are not 79 distinct failed songs. It reports 14 Track-bound issuer records and zero issuer conflicts. Keep repeated callbacks separate from unique songs/Periods.

## 5. Code audit already performed — the gap to investigate

Current main code was inspected in these files:

1. android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/StageBAudioEvidence.java
   - A1-562 signed current-source proof and pending-record bridge.
2. android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/A1513IdBReadOnlyWitness.java
   - MAX_PENDING_SOURCE_READS=16.
   - PENDING_SOURCE_READ_MAX_AGE_MS=30000.
   - PendingSourceRead keeps weak references to Source, Wrapper, Track, Album, DataSource and owner holder, plus setter epoch, optional setter ID, first-read time and short evidence.
   - A pending record is expired if its age exceeds the limit, its age is negative or any required weak reference is gone.
3. android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java
   - emitA1561FirstPositiveSourceJoin stores pending when the exact current Source/DataSource read is present but the signed creator ID is not yet available.
   - retryA1562PendingReadForCurrentRendererSource is called from the existing current-period renderer-source callback.
   - Before searching pending it returns early unless the current identity has a public creator ID and the exact signed original Track metadata matches.
   - It then requires the exact same Source, Wrapper, Track, Album, DataSource, owner holder and setter epoch. It rechecks owner state before/after. This exact matching must remain.
4. android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeRendererStreamEvidence.java
   - Existing read-only current owner/renderer evidence. Do not add a new playback hook or change audio behavior.
5. android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/A1513IdBReadOnlyWitnessTest.java
   - Current tests cover exact pending tuple, deduplication, mismatched Source/DataSource/Track/holder/epoch, setter conflicts and expiry.
   - They test the pending ledger itself, but do not fully exercise the integration case where the exact signed Track ID arrives asynchronously after the first positive read without another renderer callback.

**Likely integration gap to prove:** late retry currently wakes only on a later exact current renderer callback. If the original signed Track ID becomes available asynchronously while the same Source remains current, but there is no further renderer callback for that same Source before the pending record expires, the pending entry may never be rechecked. This is a hypothesis grounded in the code path, not permission to assume the fix. Trace the actual callbacks and prove the root cause.

## 6. Required implementation task

### A. Compare both real first-song cases

Read the prior 100.35 diagnostic record in the 100.36 handoff document:
- first song «с кем бы я ни уснул» / playingtheangel;
- original ID 123200312 appeared about 10,606 ms after first positive read;
- Source FC8E157, Track D7AA444, Album BDCD92D and original DataSource 736DBE2 matched;
- A1-513 and A1-512 confirmed the exact original track.

Compare that event sequence with 100.36 «Минутная слабость». Do not assume the same callback sequence or use 75371594 for the first song. Identify exactly which event makes the original Track ID available and whether the same Source/Track/Album/DataSource/holder/epoch are still current at that moment.

### B. Fix the wake-up, not the identity rules

The intended behavior is:
1. Capture the first positive read and its exact original object tuple.
2. If the signed original Track ID is not ready yet, keep a bounded pending record.
3. When the exact original Track ID becomes available asynchronously, wake a read-only recheck immediately; do not depend solely on another renderer callback for the same Source.
4. Re-read the original signed Track metadata from the exact original Track/Album object. A wake-up event is only a trigger; it is not proof.
5. Independently recheck the live owner/current Source before and after the proof.
6. Confirm the same Source, Wrapper, Track, Album, actual DataSource, holder and setter epoch. If an original setter ID exists, it must agree.
7. Only then emit A1-562 late proof and the corresponding A1-512 ID-B join.
8. If the Source, DataSource, Track, Album, holder, owner or epoch changed, reject. Never transfer the pending ID to the next song.

A FileInfo API argument, response URL, MediaSession snapshot, MediaItem candidate or TCA candidate alone is not proof. If an existing read-only event is used to wake the retry, the code must independently reread and validate the original signed Track object; do not modify production FileInfo behavior.

### C. Pending lifetime and diagnostics

- Keep the pending store bounded (maximum 16) and weak-reference based. Do not introduce unbounded storage or strong references to vendor objects.
- The current 30-second TTL is shorter than the user's agreed first-track observation window of about 60 seconds. Use a bounded TTL of **90 seconds** so a late ID can still be checked while that same Source remains current. TTL extension never permits a Source/owner/epoch mismatch; exact live-owner validation is mandatory on every wake-up.
- Expire immediately/fail closed if required weak references are gone, if the Source/owner epoch changes, or if any identity conflicts.
- Add reason-coded, bounded diagnostics/counters that distinguish at least: age expiry, weak-reference loss, owner/source changed, DataSource mismatch, setter/ID conflict, no signed ID yet, exact late proof and successful A1-512 join. Do not export raw IDs, song titles, URLs or user data.
- Keep existing diagnostic event names where their meaning remains accurate. If the wake-up is no longer a renderer callback, do not falsely label it LATE_CURRENT_RENDERER_READ; record the actual wake-up source/proof phase.

### D. Required regression tests

Add tests for all of the following:

1. First positive read has no signed creator ID; the exact original Track ID appears later while the same Source/DataSource/Track/Album/holder/epoch remains current; late proof succeeds and A1-512 joins.
2. The late ID arrives after the original first read without a second renderer callback; the new read-only wake-up still triggers exact revalidation.
3. The same scenario with a delay beyond 30 seconds but within the bounded 90-second lifetime; proof succeeds only while the original Source/owner remains current.
4. The next song has a valid signed ID but a different Source/DataSource/Track; it must never resolve the first song's pending record.
5. Stale MediaSession title/ID snapshot points at the previous song; it must never become ID-B authority.
6. Different DataSource, Source, Wrapper, Track, Album, holder or setter epoch is rejected.
7. Conflicting setter ID or signed original Track ID is rejected.
8. Owner/Source changes before the late ID arrives; no late proof is emitted.
9. Weak-reference loss, 90-second expiry, capacity overflow and duplicate pending records remain bounded and fail closed.
10. Immediate exact first-read ID-B proof still works.
11. Existing A1-513/A1-512 contracts and all protected audio/ID-A tests remain unchanged and pass.

Do not weaken an assertion to make a test green. Add an integration-level test for the callback/wake-up path, not only another test of findPendingSourceRead().

## 7. Allowed change scope

Product code changes are limited to the read-only ID-B path in:
- StageBAudioEvidence.java
- A1513IdBReadOnlyWitness.java
- ExitCallsiteWitness.java
- NativeRendererStreamEvidence.java only if strictly necessary for an existing read-only owner snapshot; no new playback/audio hooks.

Tests may be added to A1513IdBReadOnlyWitnessTest.java and the directly related focused ID-B test files.

Build/version guard changes may be made only in the existing Android private-build workflow and the exact source-only/prebuild/version-selector files that must accept the next private version. Inspect each occurrence before changing it. Do not touch the public Stable manifest, OTA feed, approval or Floki publication workflows.

If more files appear necessary, explain the exact dependency and why it is still within ID-B/private-build scope before editing. No broad refactor.

## 8. Required checks before building

1. Fetch the actual current main HEAD, inspect recent commits and active workflows. Preserve unrelated work.
2. Search every current occurrence of 100.36 / 24025664 in Android version selectors, prebuild assertions, private-build workflow and source-only CI. Verify that 100.37 / 24025665 is the next available private version. Update only the required guards.
3. Run focused A1-562 JVM/integration tests.
4. Run all relevant A1-513, A1-512 and A1-530 source-only tests.
5. Run the A1-495 frozen audio/source-scope regression gates and the required Android compile/prebuild checks.
6. Run the existing source-only workflows and confirm every required job is SUCCESS.
7. Review the complete diff and changed-file list. Confirm ID-A, production FileInfo, playback, audio, UI/status, OTA, backend and other platforms are unchanged.
8. Only after all checks pass, commit the final private-build trigger on main using the existing [build-only-a1-497] marker. Do not put that marker on documentation-only or intermediate commits. Do not start duplicate builds.

## 9. Private APK build and direct delivery — mandatory

Use the existing owner-signed private workflow:
- .github/workflows/android-a1-497-owner-private.yml
- The workflow's validate-private-target-generators and build-and-deliver jobs must both finish SUCCESS.
- It must create a private Actions artifact only. Do not run public promotion, Stable approval, OTA, root publication or Floki.

Expected next candidate is CELIKOM 100.37 / versionCode 24025665, package pro.celikom.yandex.nativeclonelab, UPDATE_EXISTING only. Confirm all values from the actual workflow and artifact; do not assume them if a guard says otherwise.

After a successful build:
1. Fetch the exact artifact list for that exact successful workflow run and pin its artifact ID. Never select an artifact by filename alone.
2. Download that exact GitHub Actions artifact ZIP using the GitHub artifact tool.
3. Materialize the downloaded ZIP into the working container, extract the actual APK and its BUILD-PROVENANCE.json / SHA256SUMS.txt.
4. Independently verify the APK package, versionCode, UPDATE_EXISTING install mode, owner signer certificate SHA-256, byte size and APK SHA-256. Verify the SHA against the artifact's checksum/provenance. Confirm the persistent owner signer is 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
5. Copy the verified APK to a clear path under /mnt/data, for example CELIKOM-100.37-24025665-private.apk. Confirm that exact file exists before linking it.
6. Give the user a **direct APK download link** from this chat. Do not give only an Actions URL, a GitHub artifact ZIP, a Stable download URL or instructions to build it themselves.
7. Report version, versionCode, size, SHA-256, signer, source commit, Actions run and artifact ID. State clearly that CI/build verification passed but HONOR 50 runtime acceptance is still pending.

The user's only action is to download the APK from the direct link and install it manually over 100.36. Do not ask the user to uninstall, clear data, configure GitHub, upload files, run ADB or approve a deployment. No public release is authorized.

## 10. HONOR 50 test after APK delivery

After the user installs the private 100.37 APK over 100.36:
1. Open CELIKOM and start «Моя волна».
2. Let the first random song play for about 60 seconds without deliberately searching for a named track.
3. Then switch through 10–15 more songs, allowing each new song to start before switching again.
4. Export and send the new full diagnostic TXT.

For the first song, verify that the pending record is stored, the exact original Track ID wake-up occurs, the late proof uses the exact original Source/DataSource/Track/Album/holder/epoch and A1-512 confirms the same ID. Verify that the next song's ID never appears on the first song. If the original Track ID never becomes available, the result must remain UNKNOWN and the new reason-coded diagnostics must show why. Do not claim ID-B is fixed until the HONOR 50 TXT proves it.

## 11. Final deliverable to the user

The next chat is not finished when it has only explained the diagnosis or produced a GitHub Actions run. It is finished when it has:
- implemented the narrow ID-B correction (or, only if a safe correction is technically impossible within scope, clearly identified that blocker and built a diagnostic-only private candidate without claiming a fix);
- passed all required source/JVM, protected-scope and Android prebuild checks;
- produced and independently verified the private owner-signed APK;
- placed the actual APK in /mnt/data and provided the direct download link;
- updated NEXT-CHAT.md, this handoff, the APK version ledger and the private-vs-Stable release procedure with the exact build provenance and pending HONOR 50 runtime test.

**Do not publish 100.37. Do not touch ID-A. Do not change the audio core. Do not make unrelated improvements. The deliverable is the private APK for the user's manual test.**


## 12. Итог реализации и приватной сборки (26.12.2026)

### Диагностический вывод

- В диагностике 100.35 поздний подписанный Track ID стал доступен примерно через 10,606 ms после первого положительного чтения при совпадении исходного Source/Wrapper/Track/Album/DataSource/holder/epoch. Сохранённая передача не содержит надёжного имени конкретного callback-события; не приписывать ему выдуманное имя.
- В 100.36 первая песня «Минутная слабость» имела правильное первое чтение Source/DataSource, но подписанный ID ещё отсутствовал. Pending сохранился и истёк, поскольку повторная проверка зависела от следующего точного renderer callback.
- ID 75371594 относится к следующей песне «Плачь и смотри», а не к первой. Он не использовался и не должен использоваться для переноса ID между песнями.

### Реализованное исправление

- Добавлен ограниченный scheduler с интервалом 1 секунда, который повторно читает только исходный signed Track object до 90 секунд без необходимости нового renderer callback.
- Pending остаётся ограниченным 16 записями, со слабыми ссылками и TTL 90 секунд.
- До и после чтения проверяются Source, Wrapper, Track, Album, фактический DataSource, owner holder и setter epoch.
- A1-512 join сохраняет ссылку на фактический DataSource и повторно сравнивает её при потреблении join. Несовпадающий DataSource не может использовать позднее подтверждение.
- Добавлены reason-coded причины отказа/истечения pending: identity/source/owner/DataSource mismatch, TTL expiry, weak-reference loss, capacity eviction.
- Источником ID не являются MediaSession snapshot, MediaItem, production FileInfo response или ID соседней песни.

### Изменённая область и защита

- ID-B witness/flow: `A1513IdBReadOnlyWitness.java`, `StageBAudioEvidence.java`, `ExitCallsiteWitness.java`.
- Обновлены только связанные source/JVM проверки и A1-495 normalizer, чтобы он исключал из сравнения новые ID-B-only блоки, сохраняя проверку остального защищённого baseline.
- Отдельная статическая проверка подтверждает, что A1-512 join сохраняет и сравнивает тот же DataSource при последующем использовании.
- ID-A, GOLDEN 24025620, ExoPlayer/Media3, decoder/PCM/Cipher, original playback/queue, Stop/Start, «Моя волна», production FileInfo/API, UI/server logic, OTA, Windows, extension, website/Floki и A1-514 first-install infrastructure не изменялись.

### Проверки и CI

- Owner update/source check: run `51941991001` — SUCCESS; source contracts, A1-495, A1-513 и A1-530 прошли.
- A1-511 Android compile/JVM/protected-scope check: run `51941513164` — SUCCESS.
- Owner-private build workflow: run `51941991015` — SUCCESS; marker `[build-only-a1-497]`; source commit `482279db66740b63b6f79c2436c230be101b8754`.
- Android module Gradle build, A1-480 GOLDEN integrity, A1-405 static/account gates, A1-477 signed helper+DEX provenance, final APK signature/package verification and artifact upload all завершились SUCCESS.
- First-install authorization step was SKIPPED. Build mode: `UPDATE_EXISTING`.

### Выданный приватный APK

- Artifact: `celikom-a1-497-24025665-update-center-owner-test-private`; artifact ID `17909622501`.
- APK: `CELIKOM-A1-497-24025665-UPDATE-CENTER-OWNER-CANDIDATE.apk`.
- Package: `pro.celikom.yandex.nativeclonelab`.
- CELIKOM version: 100.37; Android versionCode: `24025665`; upstream Yandex versionName: `2025.10.4 #120.1gpr`.
- Size: `72,609,830` bytes.
- APK SHA-256: `c83250e2774e8fd4498eff40a5e1fffe7371f4b04ba5291a7e1437bab405036e`.
- Artifact ZIP SHA-256: `7bee4c656a3430511b77b683535a66761a0577ed09c34a41aa22cdfef349511d`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `apksigner verify` confirmed APK Signature Scheme v3 and exactly one signer.
- `BUILD-PROVENANCE.json`: `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `distribution_only=true`, `owner_signer_verified=true`.
- All entries in `SHA256SUMS.txt` matched the locally extracted artifact. APK package, versionCode, signature, size and SHA were checked.

### Что осталось

- Runtime acceptance is intentionally pending. The artifact records `native_runtime_tested=false` and `audio_tested=false`; Redroid guest runtime was not run because of its APEX infrastructure failure.
- Пользователь скачивает APK и устанавливает его поверх 100.36. Не удалять приложение и не очищать данные.
- Запустить «Мою волну», оставить первую случайную песню примерно на 60 секунд, затем переключить 10–15 песен и прислать новую диагностику.
- До анализа этой диагностики не объявлять ID-B окончательно исправленным.
- Никаких Stable/OTA/Floki/approval/promotion/public release действий не выполнять.
