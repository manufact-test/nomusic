# CELIKOM Android A1-405 — текущее ДЗ следующему чату

**Дата:** 17.12.2026  
**Статус:** AUDIO 24025560 OWNER AUDIBLE RESTORED; STATUS-ONLY METADATA-FIRST CURRENT-ID FALLBACK IMPLEMENTED; TEST-ONLY #50003000516 PASS; ANDROID SOURCE COMPILE #50002197569 PASS; OWNER APK 24025563 BUILT; HONOR 50 RUNTIME ACCEPTANCE PENDING  
**Repo:** manufact-test/nomusic  
**Единственная рабочая ветка:** experiment/android-a1-405-combined-owner-honor50-20261214  
**Status source commit:** `98fc50ef8b533cddca74d1d71cc0a5b39c618c28`. **Latest status contract test commit:** `1040df192d90030b2d333e5535ab4f074e8ceebd`. Test-only #50003000516 PASS; source compile #50002197569 PASS. Проверять live HEAD перед дальнейшей работой.

> Сначала прочитать этот документ и A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md. Старые handoff-документы ниже — только история. Не выполнять их прежние инструкции без сверки с этим ДЗ.

## 0. Первое правило

Не начинай с изменений аудиокода. 17.12.2026 владелец прямо подтвердил, что последняя установленная APK вернула слышимую подмену; позднее найденный документ «Диагностический отчёт и план» прямо связывает этот результат с 24025560 на HONOR 50. Поэтому по слышимой аудиоподмене есть owner-positive evidence, не заставлять владельца повторять тот же тест. При этом полный матричный тест оригиналов/переключений/паузы в доступной доказательной базе не зафиксирован; не объявлять окончательное принятие всего A1-405. Аудиокод заморожен. Следующая работа — единая status-only проверка двух кейсов: «Хлоп-хлоп» (неузнанная своя песня) и «Моя волна» (отсутствующая в каталоге версия). Оба кейса проходят через одно установленное APK, один прогон и одну диагностику; никаких слепых правок.

Не проси повторно объяснять историю «Хлоп-Хлоп», заново присылать скриншоты или тестировать несколько промежуточных APK. Вся известная история и точные ограничения записаны в HISTORY ledger.

## OWNER CORRECTION — use the current-song data already on the CELIKOM screen (17.12.2026)

This section supersedes the earlier conclusion below that the current MediaSession ID cannot be used anywhere in status/actions. The owner explicitly pointed out that CELIKOM already receives and displays the correct current song; do not build another song detector or identity acquisition path.

**Verified existing source path:**
- `ExitCallsiteWitness.currentSongMetadata()` reads `METADATA_KEY_MEDIA_ID`, `METADATA_KEY_MEDIA_URI`, title, artist, album and duration from the selected active Yandex MediaSession.
- `NativeCurrentSong.Metadata.from()` validates the ID/URI with `NativeYandexTrackLink.trackId()`; the resulting `Snapshot.id` and metadata are already the current song used by the CELIKOM panel.
- `NativeCelikomWebPanel.publishSongState()` sends that same `id/title/artist/album/duration` to the existing UI.
- The previous status/button gate ignored that already-present ID when Publisher Track ID was absent, and tried only the strict metadata lookup. That was the unnecessary split.

**Implemented status-only behavior (no audio/source-setter changes):**
1. Prefer the exact source-bound Publisher Track ID when present.
2. Otherwise run the existing exact metadata resolver first. A unique match keeps its returned catalogue ID/status, preserving cases such as «Как в 2010» APPROVED.
3. Only after a definitive `NOT_INDEXED` result, fall back to the canonical current-song ID already carried by this MediaSession snapshot and query the existing exact status endpoint.
4. Only the resulting exact `NONE` enables Suggest/Upload; APPROVED/PENDING/errors remain closed. The fallback is bound to the same song revision, owner epoch and request generation. Ambiguous/network failures do not fall back.
5. The current-song ID is used only by the status/action path. Do not feed it into audio grants, FileInfo prefetch, source setter, renderer, reselect or playback.

**Validation:** test-only HTTP → Java Presence/CTA → embedded JS workflow [#50002427774](https://github.com/manufact-test/nomusic/actions/runs/50002427774) PASS, including Java state tests, WebPanel renderer, HTTP integration, retained A1-392/393/396/397 and privacy/owner-artifact contracts. Android source compile #50002197569 was still running when this handoff update was written. No APK has been built or issued for this correction. Audio code remains untouched.

## OWNER APK 24025563 — built and verified, runtime pending (17.12.2026)

- Build workflow [50003206896](https://github.com/manufact-test/nomusic/actions/runs/50003206896): **SUCCESS**. Build mode `PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`; Redroid failed before app install due guest APEX/infra, not an APK failure.
- Artifact ID: `17092189410`, name `celikom-a1-405-honor50-apk`. Archive contained exactly one APK.
- Direct APK extracted and verified at `/mnt/data/CELIKOM-A1-405-HONOR50-24025563.apk`; SHA-256 `101961d91b1965d739239dc8026968586344a0e84030490a9d272244d31374c3`; size `72,019,948` bytes.
- Provenance: package `pro.celikom.yandex.nativeclonelab`; versionCode `24025563`; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING`; product release=false; audio_tested=false; native_runtime_tested=false.
- Install only as UPDATE_EXISTING over installed 24025562. Do not uninstall, clear app data/cache, sign out, or remove original Yandex Music.
- One owner status pass:
  1. «Как в 2010» — must remain APPROVED; buttons disabled.
  2. «Хлоп-Хлоп» — must resolve to its existing approved version; buttons disabled.
  3. «На берегу неба» / Дима Билан in «Моя волна» — must resolve to NONE; Suggest and Upload buttons enabled. Do not submit a request or upload a file during this availability check.
- If any one of these differs, save one diagnostic from this APK and report the three visible statuses/button states. No extra diagnostic-only APKs.
- No audio/source-setter/FileInfo/Cipher/renderer/Account/Passport/production server/DB changes.

## CRITICAL OWNER RESULT — 24025562 tested on HONOR 50, 17.12.2026

**Read the new canonical evidence file first:** `docs/android/A1-405-OWNER-24025562-TWO-CASE-EVIDENCE-20261217.md`.

- Owner supplied full diagnostic `CELIKOM-A1-Diagnostics-1797491768867.txt` (SHA-256 `6d724acbd9034f3ef5cebc045f5197c5454c6dfb864890902da676c3790c917a`; raw file is an attachment and **not committed to Git**), plus **three screenshots**. This supersedes older “owner runtime pending” notes for **statuses**. The report does NOT explicitly confirm audible CELIKOM playback in this test.
- «Хлоп-хлоп», **rev 5/corr 36**: diagnostic `K42498648_T1_A0_L1_D1_E0`, actual 163360 ms. **Only artist differs**: Android displays `Птаха, GUF`, historical approved catalog record `GUF, Птаха`. Title/album/duration match. Server returns `UNKNOWN/NOT_INDEXED`, CTA S0/U0. **Exact root cause identified.** Do not add generic artist permutation or synthetic known-track success.
- «Как в 2010», **rev 4/corr 30**: `APPROVED`, `WINDOW_MATCHED_ID VERIFIED`, `CTA_S0_U0` — correct.
- Ordinary My Wave / «На берегу неба» by Дима Билан screenshot: `NOT_INDEXED`, both CTAs closed, undesired UX. The log shows unrelated unmatched metadata requests **rev 2/corr 17 (242980 ms)** and **rev 3/corr 24 (208690 ms)**; raw labels are intentionally not logged, so don't assert which specific revision is Bilan. Both are `HTTP JSON RESPONSE` with `UNKNOWN/NOT_INDEXED`; not a network error. `METADATA_FIELD_AUDIT` on these unrelated songs compares against the known «Хлоп-хлоп» reference and is NOT their per-song diagnostic.
- Previous blocker conclusion is superseded by the owner correction above. The exact metadata resolver still runs first and preserves unique catalogue matches; after definitive `NOT_INDEXED`, the status-only consumer now queries the exact canonical current-song ID already present in the selected MediaSession snapshot. This lets a genuinely absent song resolve to `NONE` and use the existing Suggest/Upload APIs without inventing another identity source. No production DB/server changes, no variant 3.
- Do not create a diagnostic-only APK series. After the passing test-only and source-compile gates, build **one** owner APK 24025563 as UPDATE_EXISTING over the installed 24025562, then perform one owner pass of the same three songs and one diagnostic. No production DB/server changes.

## 1. Точка старта и текущий candidate

- Last source/build commit before documentation consolidation: 167e17cdcb20733646a058f15686eac5a43fce28. Current branch HEAD is later because of docs-only commits; verify it live.
- Последняя APK с подтверждённым владельцем восстановлением слышимой подмены: versionCode 24025560 (уточнено 17.12.2026).
- Build run: https://github.com/manufact-test/nomusic/actions/runs/49910527115 — SUCCESS.
- Artifact ID: 17049009862, name celikom-a1-405-honor50-apk.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Install mode: UPDATE_EXISTING; no uninstall, data clear, logout or reinstall.
- Build workflow itself marks native_runtime_tested=false (CI does not run on the owner's phone). Separate owner report from 17.12 confirms audible audio restoration on HONOR 50; do not mistake CI metadata for a later negative runtime result. Full scenario/CTA acceptance is not yet documented.
- Exact APK SHA-256 was not present in the retrieved build metadata. Do not invent it; if needed, verify the artifact before presenting a hash.

### What changed in 24025560

This is not just another status-only build. It contains an audio identity repair:
- exact Publisher TrackID is read from the current original source setter lineage;
- creator grant prefetch uses that exact source-bound ID;
- owner stop/reselect and fresh source reload use the same exact Publisher ID;
- MediaSession.id is explicitly not used as a substitute.

Relevant commits: 160d0a9f349d, b32cf275ac08, 140cc3f3ac46, f7c04bee9cc, build marker 167e17cdcb20. The final native renderer observer JVM run 49910380970 passed. The owner build 49910527115 passed. Neither proves audible replacement on the phone.

## 2. Task A — 24025560 owner audio clarification (17.12.2026)

- Владелец прямо сообщил, что последняя установленная версия **вернула слышимую CELIKOM-аудиоподмену** и что дополнительных исправляющих APK после неё не было.
- Документ из пользовательских файлов «Диагностический отчёт и план», созданный после сборки, указывает 24025560 и HONOR 50 как последнюю проверку с вернувшимся звуком. Это подтверждает связь номера и owner feedback, которую старый handoff пропустил.
- **Аудиокод заморожен**, никаких новых APK, никаких повторных просьб воспроизвести уже подтверждённое восстановление звука. Отдельные детали матрицы оригиналов, A→B→A, pause/resume, seek в этой передаче не подтверждены — не выдавать аудио за полностью принятую матрицу.
- Сохранить соответствующий owner-positive fact без коммита raw owner TXT или личных данных. Не применять предложения из неканонического отчёта о fuzzy matching, дефисах/регистре, title-only, локальном ложном совпадении и UNKNOWN→NONE: они прямо противоречат строгому контракту ниже.
- Продолжать **только** status-only работу с обоими кейсами (Task B и Task C ниже), без вмешательства в audio/FileInfo/Cipher/renderer, Account/Passport или A1-404.

## 3. Task B — status problem #2: «Хлоп-Хлоп» / NOT_INDEXED

### Current status-only evidence checkpoint (17.12.2026)

- No status fix has been proven for «Хлоп-Хлоп». The exact Android title/artist/album/duration tuple for the owner case is still missing, so do not mark status as accepted.
- The owner requested one APK after safeguards; a **diagnostic-only, status-only** owner candidate 24025561 is prepared but not allowed to build until JVM/HTTP/JS and full Android source compile pass. Preserve the owner-positive audible audio from 24025560.
- The only runtime additions are in `NativeCelikomWebPanel` and `NativeWindowSongPresence`: a raw `NOT_INDEXED` callback logs `METADATA_FIELD_AUDIT` with `reason=K42498648_T*_A*_L*_D*_E*` and actual `duration_ms`. T=title, A=artist, L=album exact comparison with historical read-only reference, D=duration ±1500ms, E=empty album; 1=yes, 0=no. Correlation is bound to the current observer generation; no raw metadata/tokens are emitted. This logging does NOT change ID matching, status, CTAs, audio, server or DB.
- The historical reference is title «Хлоп-Хлоп», artist «GUF, Птаха», album «Город дорог», duration 163360 ms, catalogue service_track_id 42498648. Compare field flags only against this dated read-only reference; if all fields agree yet server says NOT_INDEXED, verify catalogue freshness/SQL semantics rather than forging APPROVED.
- Java regression tests assert reference comparison and demonstrate that even all matching local fields plus an actual server `NOT_INDEXED` remain UNKNOWN with no catalogue ID. No fake HTTP fixture for 42498648.
- Old `3393fb91` deliberately reversed artist/case and inserted a synthetic fixture; `c549351` removed that. The single-field album pass-through `4eef95a5` is already present; do not reinstate either change.
- After the owner sends a diagnostic for this version, correlate `METADATA_FIELD_AUDIT` and `METADATA_HTTP_RESULT` by `corr`/revision and confirm exact differences before any actual status fix. **Do not request multiple intermediate diagnostic APKs.**


This task resumes only after audio behavior is confirmed and frozen. It is status-only.

### Known facts

Control track:
- Yandex URL: https://music.yandex.ru/album/62048/track/42498648
- Yandex album ID: 62048.
- Yandex track ID / known CELIKOM catalogue service_track_id: 42498648.
- Known read-only catalogue row: title «Хлоп-Хлоп», artist GUF, Птаха, album «Город дорог», duration_ms 163360, status approved.

Owner diagnostic 24025557 tied corr=106 to this track and reported UNKNOWN / NOT_INDEXED. HTTP JSON, callback and status apply succeeded. The diagnostic keeps metadata digests, not the raw title/artist/album/duration tuple. Therefore the exact mismatching field has not yet been proven.

### Critical correction: album is already passed

Commit 4eef95a5dda1 explicitly added state.song.album to the status-only call to NativeWindowSongPresence.observe(). The metadata resolver already receives title, artist, album and durationMs. Do not repeat this change and do not assume the field is populated correctly at runtime merely because it is passed.

### Exact work order

1. Read the current source, not historical line numbers:
   - NativeCurrentSong.java — how the already-selected song snapshot obtains title, artist, album and duration;
   - NativeCelikomWebPanel.java — publishSongState() and refreshWindowSongStatus();
   - NativeWindowSongPresence.java — observe(), metadataStatusPath(s), request generation and response fencing;
   - server TrackUploadStatusService.resolveMetadata() only to understand the existing exact contract; no server changes.
2. Trace the exact four values from the selected active MediaSession snapshot into the actual encoded metadata request. Confirm whether album is null/empty, stale, differently sourced or correctly populated. Verify URL encoding and duration units (milliseconds).
3. Compare those actual Android values, field by field, with the known catalogue row for service_track_id 42498648. Also inspect corr=60 / other NOT_INDEXED examples only if existing diagnostics let you distinguish them; do not generalize from one song.
4. First reuse existing owner TXT/source evidence. If it does not expose the exact tuple, do not guess from the digest. Design the smallest privacy-safe status-only diagnostic that can prove which field differs (for example per-field length/digest with the same deterministic normalization on both sides). No raw tokens, no private account data, no production writes. Keep the actual song detector and playback path untouched.
5. Only if a concrete status-side mismatch is proven, make one minimal change in the status-only consumer/metadata adapter and add a regression using the real known tuple. Keep all four-field and unique-candidate constraints. A local fixture must not hardcode a fake success for a variant that production has not confirmed.
6. Re-run the real HTTP → Java Presence → CTA → embedded JS integration matrix, stale A→B→A / ownerEpoch tests, and Android source compile. Inspect the protected diff before any owner build.
7. One owner APK only, strictly after the complete gate and only if a source change is genuinely required. No diagnostic APK series.

### Status semantics that must not change

- Exactly one metadata row: use only the verified service_track_id returned by the server.
- No row: UNKNOWN / NOT_INDEXED, never NONE.
- More than one row: UNKNOWN / AMBIGUOUS, never guess.
- Pending suggestion/replacement: PENDING; both actions remain closed.
- Confirmed NONE requires an actual unique catalogue ID with no active version; it is not inferred from absence.
- Suggest/Upload may use only the verified catalogue ID and server-approved action flags.
- For status/actions only: prefer exact source-bound Publisher ID, then a unique metadata-resolved catalogue ID; only after definitive NOT_INDEXED may the already-canonical current-song ID from this snapshot be used for exact status and Suggest/Upload. Keep revision/owner/generation fences. Never use this fallback ID in audio grants, FileInfo/source-setter/reselect/renderer/playback paths.

### Owner build confirmation — one APK, two cases (17.12.2026)

- **Build succeeded:** https://github.com/manufact-test/nomusic/actions/runs/49928917731 — one combined owner APK versionCode **24025562**.
- **Artifact ID:** 17059866405, name `celikom-a1-405-honor50-apk`, direct link: https://github.com/manufact-test/nomusic/actions/runs/49928917731/artifacts/17059866405.
- **Source commit:** `7d348f858ca01647d5db8d915b23162387a7ff73`.
- **APK SHA-256:** `cb91366f7c166702c3983a264efdc5cf4e191284d978c7b0871b40009d95dca4`, APK size 72019948 bytes, artifact ZIP size 52152598 bytes.
- **Package:** `pro.celikom.yandex.nativeclonelab`; **signer:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; **UPDATE_EXISTING** only. Signature/manifest/provenance checked in successful build. Native runtime remains untested by CI.
- Status HTTP/JVM/JS workflow #49928129314 SUCCESS and full Android source compile #49927926372 SUCCESS. From 24025560 source baseline, no audio source changes: only `NativeWindowSongPresence`, `NativeCelikomWebPanel`, JVM regression tests, workflow version and docs.
- **Do not install 24025561.** Owner uses only 24025562. One pass: approved CELIKOM song (audible audio) → «Хлоп-хлоп» → ordinary My Wave missing-version song → one TXT. Collect observed statuses. No promises that «Хлоп-хлоп» is fixed until actual mismatch is proven.
- Changes after source commit above must be documentation-only. No release, no production DB/server changes, no original Yandex modification.

## 3B. Task C — «Моя волна» / missing CELIKOM version versus status error

- Владелец уточнил 17.12.2026: нужна **ОДНА** owner APK для обоих случаев, «Хлоп-хлоп» и «Моя волна» с обычной песней без CELIKOM-версии. Не выпускать отдельно диагностическую APK для одного трека.
- Сообщение «Не удалось проверить версию песни CELIKOM» на успешный metadata lookup `UNKNOWN/NOT_INDEXED` путает неиндексированную песню с HTTP error. При этом `NOT_INDEXED` нельзя юридически/технически объявлять подтверждённым `NONE` (возможна несовпадающая запись каталога).
- В статусном `NativeWindowSongPresence.View.label()` введён честный текст для `NOT_INDEXED`. Теперь это промежуточный ответ metadata-first поиска: он запускает точный status GET по уже имеющемуся canonical current-song ID. Сам `NOT_INDEXED` не становится `NONE`; кнопки открываются только после ответа `NONE` от exact status endpoint. Для `http_5xx`, `http_429`, авторизации прежние ошибки сохраняются.
- `WINDOW_IDENTITY_AUDIT` со статусным trace context сообщает enum-класс: `EXACT_TRACK_ID`, `METADATA_WITH_ALBUM`, `METADATA_EMPTY_ALBUM`, `METADATA_MISSING_TITLE`, `METADATA_MISSING_ARTIST`, `METADATA_INVALID_DURATION`, `SIGNED_OUT`, `NO_VISIBLE_SONG`. Никаких raw title/artist, ID, токенов, аудио. Сопоставлять с уже существующим `METADATA_HTTP_RESULT` / `WINDOW_STATUS_APPLY` по revision/corr. Если точного Publisher ID нет и сервер возвращает NOT_INDEXED, не утверждать автоматически, что запись отсутствует у Яндекса или в каталоге.
- Java regression tests проверяют каждую identity-категорию, safe NOT_INDEXED text и отсутствие превращения UNKNOWN в NONE. Full HTTP/Java/JS workflow #49927952945 SUCCESS; after workflow-version adjustment workflow #49928129314 SUCCESS. Source compile for the latest Java source commit `5c6169d` must be checked before owner build.
- Ранее отдельно собранный 24025561 был только «Хлоп-хлоп» evidence и **не должен устанавливаться**. Утверждённая цель — единая 24025562 после зелёных тестов и source compile, с одним owner-проходом: approved CELIKOM песня → «Хлоп-хлоп» → обычная «Моя волна» → один диагностический TXT. Не создавать дополнительные APK.

## 4. What must not be repeated

- Do not add album to the observer again: 4eef95a already does that.
- Do not restore the synthetic «Хлоп-Хлоп» fixture that faked a response for reversed artist order/casing.
- Do not broaden to title-only, fuzzy, accent-insensitive or artist-order guessing.
- Do not drop album or duration from the four-field server match.
- Do not change audio, FileInfo, Cipher, source setter, renderer, MediaSession producer, audio grant cache or playback to obtain a status ID.
- Do not use MediaSession ID as the first-choice replacement for an exact Publisher ID or unique metadata match; use it only as the status/action fallback after NOT_INDEXED, never in the audio path.
- Do not start variant 3 (status-alias index).
- Do not change production server/DB, deploy, run migrations or SQL writes.
- Do not touch A1-404 current-song UI/buttons, Account/Passport P0, Windows, Chrome extension, payments, vendor XAPK, original Yandex app, package or signer.
- No new branch, PR, merge, rebase, cherry-pick or whole-branch rollback.
- No uninstall, clear data, logout or fresh install.
- Raw owner diagnostics must stay out of Git.

## 5. Acceptance criteria

A1-405 is not complete until:
1. 24025560 has an explicit owner-positive result on HONOR 50 proving audible CELIKOM substitution restored; preserved original playback and full switching/pause/seek matrix still require separate documented acceptance before overall A1-405 completion.
2. Audio code is then frozen during status-only work.
3. The exact cause of the «Хлоп-Хлоп» NOT_INDEXED result is proven from the real Android metadata tuple versus the catalogue row, or the precise missing-evidence blocker is documented.
4. APPROVED / PENDING / confirmed NONE / UNKNOWN and both CTAs obey the strict catalogue identity contract.
5. Full integration tests and Android source compile pass; protected diff is clean.
6. Owner confirms the final result on HONOR 50.

**Until then: A1-405 IN PROGRESS / NOT ACCEPTED.** A green build is not owner acceptance.

## 6. Historical references — read only when needed

- A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md — canonical chronology and corrections.
- A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md — historical audio regression diagnosis; its old next action is superseded by this document and 24025560.
- A1-405-REGRESSION-DIAGNOSIS-20261215.md — historical source/runtime investigation.
- A1-405-IMPLEMENTATION-CHECKPOINT-20261215.md — source-change chronology.
- A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md — historical decision tree; variant 3 remains unauthorized.
- A1-405-NEXT-CHAT-HANDOFF-24025557-OWNER-FAIL-20261216.md — historical owner evidence for corr=106 and the «Хлоп-Хлоп» case.
- A1-405-RECOVERY-24025559-ROLLBACK-STATUS-ONLY-20261216.md — historical rollback/build record; it did not restore audio.
