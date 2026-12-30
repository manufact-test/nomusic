# CELIKOM — A1-574: Suggest POST correctness and per-song request isolation

**Дата:** 27.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Ветка:** `main`  
**Source fix commit:** `542b31cb06b73cbc1b4111e9dfaadfc83599511f`  
**Built Android source commit:** `b7e363ecb0dcb4633edbf7b39f6de389173071bc`  
**Режим:** private owner-signed APK 100.41 / 24025669 собрана; `UPDATE_EXISTING`; HONOR 50 runtime ещё не проверен; публичный релиз не запускался.

## 1. Входные материалы и диагностика

Владелец передал свежую HONOR 50 диагностику и screenshot WebPanel.

Наблюдения:
1. Первая попытка Suggest могла завершаться без заявки. В диагностике видны `ADMIN_IDB_RESOLUTION` и `STALE_IDENTITY`: точное ID-B доказательство завершалось уже после смены текущей песни. До POST эта операция не доходила. Это корректный fail-closed результат; ID-B proof criteria и ID-A identity checks ослаблять нельзя.
2. Общий `suggestionBusy` блокировал нажатия для следующей песни и мог молча отбрасывать новый запрос, пока предыдущая ID-B операция ожидала завершения.
3. Серверный `TrackRequestService` уже возвращает `duplicate` и `track_state`, но Android `NativeOwnerControlPlane` раньше считал любой HTTP 202 новой отправкой. Поэтому повторная заявка могла показываться как «Предложение отправлено», хотя сервер вернул существующую запись.
4. CTA badge «Уже отправлена» дублировал состояние в отдельной карточке результата.

## 2. Source changes

Изменены только:
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java`
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java`
- `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`
- `android/native-yandex-hooklab/ci/test_a1_495_status.py`

### NativeCelikomWebPanel

- Глобальный busy-флаг заменён на `SuggestionRequestGate`, привязанный к identity текущей песни, revision, owner epoch и publisher ID.
- Запрос новой песни supersedes предыдущую незавершённую операцию. Поздний callback старой песни не может завершить/подменить состояние новой.
- Все ранние выходы Suggest возвращают UI-результат; молчаливый `return` из общего busy guard удалён.
- Badge `[data-contribution-suggest-button]` скрывается отдельным additive `SUGGESTION_CSS`. Исходные `ORIGINAL_HTML`, `EXTENSION_CSS`, `MOBILE_CSS` и `NATIVE_JS` сохранены.
- ID-A gates и ID-B proof criteria не менялись.

### NativeOwnerControlPlane

- Multipart POST `/api/v1/track-requests` теперь читает и ограниченно разбирает JSON body HTTP 202/409.
- Новый запрос получает `track_request_submitted` только если сервер вернул `duplicate=false`, положительный `request_id`, pending request и отсутствие загруженной версии.
- Уже существующая pending/reviewed заявка отображается как `track_pending`; уже доступная версия — `track_already_approved`.
- Ошибки/неполные/невалидные ответы fail closed, без ложного success.
- `requestStatus` не используется как action gate. Проверка выполняется по фактическому POST response; backend/API/DB не менялись.
- A1-495 golden test допускает только узкую нормализацию `requestTrack`, `submitTrackMultipart` и нового response parser. Весь остальной `NativeOwnerControlPlane` остаётся byte-identical к pinned baseline `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`.

## 3. Regression coverage

`webpanel-current-song.test.mjs` извлекает и компилирует реальные nested Java contracts через временный Java harness:
- duplicate pending/reviewed;
- approved audio;
- pending conflict;
- новый accepted request;
- invalid/missing response data;
- same-song double-submit guard;
- новая песня supersedes старый ticket;
- late old callback не может очистить новый ticket.

## 4. Validation

- A1-506 UI/source regression — [run 52114182638: SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52114182638).
- A1-562 same-read derived-child source-only checks at version 100.41 — [run 52116918437: SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52116918437).
- A1-563 Android diagnostic Java compile, ID-A/WebPanel/ID-B regressions, pure-Java suites and protected-file verification — [run 52117493151: SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52117493151).
- Owner-private validation before build — [run 52116918529: SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52116918529).
- Full private owner build/package/signature/provenance/artifact upload — [run 52117897719: SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52117897719).
- A1-497 exact scope proof: `PASS`; GOLDEN audio-core integrity, current-song/ID-A/ID-B/UI regression gates, final signed helper+DEX/source provenance, package and signature checks all PASS.
- No Stable/OTA/Floki/public publication.

## 5. Protected scope

Не менялись:
- ID-A detection, binding, `publisherForAction`, `matchesPublisherForAction`, `canSuggestWindow` and action gates.
- ID-B resolver, proof latch, source/Period/holder binding and proof criteria.
- GOLDEN audio core, ExoPlayer/Media3, Source, Period, DataSource, FileInfo, Decoder, PCM, AudioTrack.
- Backend, API routes, database, admin panel.
- Upload flow.
- Windows, Chrome Extension, website and FlokiNET.
- OTA / Update Center, signer, certificates, secrets and keys.

## 6. Next owner test

Приватная APK уже собрана. Установить её вручную поверх существующей 100.40 в режиме `UPDATE_EXISTING`; не удалять приложение и не очищать данные.

На HONOR 50 проверить:
1. На новой песне нажать отправку и дождаться завершения ID-B proof, не переключая текущую песню до результата.
2. Повторно предложить песню, которая уже pending/reviewed: не должно быть нового «Предложение отправлено»; ожидается «Предложение уже на проверке».
3. Пока предыдущая песня ожидает ID-B proof, перейти на другую песню и отправить её: новый запрос не должен блокироваться старым.
4. Закрыть/открыть WebPanel на той же песне: карточка receipt сохраняется, отдельного CTA badge «Уже отправлена» нет.
5. Проверить другую песню и другой account scope — receipt не должен протекать между ними.
6. Upload проверить отдельно; этот flow не менялся. После теста прислать полный diagnostic TXT.

**Важно:** если песня меняется до завершения точного ID-B proof, текущая операция обязана завершиться `STALE_IDENTITY` без POST. Не ослаблять это правило ради ускорения.


## 7. Private APK build result

- Workflow run: [52117897719 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52117897719).
- GitHub Actions artifact: `celikom-a1-497-24025669-update-center-owner-test-private`, ID `17979168775`, ZIP size **52,754,676 bytes**; archive SHA-256 `0f656dc2debc311aab15b2856e936af481c6af52bf2bfb642e800826c385714e`.
- APK: `CELIKOM-A1-497-24025669-UPDATE-CENTER-OWNER-CANDIDATE.apk`; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025669`; upstream versionName `2025.10.4 #120.1gpr`; size **72,630,310 bytes**.
- APK SHA-256: `8e544d8fb099eb31c5c5f90c17896b1872214912935901ba94a4573bf04845c5`. APK SHA, README, provenance and exact-scope-proof hashes all match `SHA256SUMS.txt`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; CI verified the expected owner signature.
- `UPDATE_EXISTING`; `first_install_authorized=false`; `product_release=false`; `native_runtime_tested=false`; `audio_tested=false`.
- Nested module APK `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`, `classes4.dex` contains A1-574 markers `SuggestionRequestGate`, `TrackRequestResponse`, `track_request_submitted`, `track_pending` and `track_already_approved`.
- Provenance caveat: `song_status_open_item` records A1-574, but `combined_changes` array ends at A1-573. This is a descriptive-list omission only; the APK source commit is `b7e363ecb0dcb4633edbf7b39f6de389173071bc`, and the A1-574 DEX markers were independently verified. The workflow summary was corrected for future builds; this already-built APK was not repacked.
- Package-only build: **no HONOR 50 runtime acceptance**. Runtime, playback and Suggest still require owner verification.


## 8. HONOR 50 runtime result and A1-575 follow-up — 27.12.2026

The owner installed and tested private APK 100.41 / 24025669 on HONOR 50. Runtime acceptance was **not** achieved. Three distinct symptoms were reported:

1. First song: Suggest showed «Отправляем…», but no request was submitted. Diagnostic sequence shows the ID-B pending wakeup rejected with `PENDING_OWNER_NOT_MATCH`; the later `ADMIN_IDB_RESOLUTION` ended with `STALE_IDENTITY`. No POST was reached. The old UI label incorrectly described the ID-B wait as POST.
2. Second song: the suggestion was accepted and stayed visible while switching tracks, but the local submitted receipt disappeared after album/My Wave/WebPanel/lock-screen transitions. A1-573 stored receipts under a key derived from `catalogueStatusSessionScope()`, which hashes the encrypted session blob. AES-GCM re-encryption changes that blob and therefore changes the receipt key for the same account.
3. `Зануда — Нахуй`: the song was already in the admin queue, but the UI showed Suggest. Diagnostic observed ID-B `1944608` in an exact current-period read, then the selected MediaItem became unavailable. The first positive read owner join reported `DIFFERENT_DATASOURCE` / `SOURCE_SETTER_ID_UNAVAILABLE`; no A1-571 proof latch was confirmed for this ID-B. Two ID-A candidate values (`148827378` and `44041076`) were also observed for the same snapshot. Do not assume either candidate is authoritative and do not bypass ID-A/ID-B checks.

### A1-575 source follow-up

- Receipt identity is now a stable SHA-256 scope derived from authenticated `auth/me.user.id`, combined with the publisher track ID. Raw account IDs are not stored in the receipt key.
- `NativeOwnerSession` records up to 16 previous encrypted-session scope hashes per account during session save/clear. WebPanel checks the stable account key, then the current and remembered legacy keys; a matching legacy receipt is migrated to the stable key. Login/account switching clears the active scope pointer before `auth/me` repopulates it. Current song state is republished after account scope is known.
- Suggest button feedback is split: «Проверяем песню…» while exact ID-B proof is pending; «Отправляем…» only after exact proof and final song/publisher identity checks, immediately before `requestTrack`.
- Added trace events for Suggest gate, ID-B wait, POST start/completion and result. Added JVM account-scope tests and WebPanel stage regression assertions.
- No changes to ID-A binding, ID-B resolver/proof latch, `SuggestionRequestGate` identity criteria, backend/API/DB/admin, Upload, or GOLDEN audio sources.

### Source-only CI and release state

- A1-506 UI/source regression: [52125082361 — PASS](https://github.com/manufact-test/nomusic/actions/runs/52125082361).
- A1-562 ID-B same-read/source contracts: [52125082341 — PASS](https://github.com/manufact-test/nomusic/actions/runs/52125082341).
- A1-574 private validation: [52125082324 — PASS](https://github.com/manufact-test/nomusic/actions/runs/52125082324); `build-and-deliver` was skipped. Only prebuild-evidence artifact was uploaded; **no APK was built**.
- A1-563 full Android diagnostic Java compile and protected-boundary regressions: run [52125082239](https://github.com/manufact-test/nomusic/actions/runs/52125082239) is pending at the time of this document. The previous compile attempt caught a missing `SharedPreferences` import; fixed in commit `6b1a951`. Do not mark the source series fully validated until the latest A1-563 run passes.
- Last private APK remains 100.41 / 24025669. Stable remains 100.31 / 24025659. No APK, OTA, Stable, or public publication was produced by A1-575.

### Required next steps

1. Confirm latest A1-563 source-only run completes successfully, including pure-Java `NativeSuggestionReceiptScopeTest` and protected ID-A/ID-B/audio boundary checks.
2. Wait for explicit owner authorization before building any APK.
3. After an authorized private build and UPDATE_EXISTING install, test:
   - ID-B wait vs actual POST button text and trace;
   - receipt persistence across WebPanel reopen, album, My Wave and screen lock;
   - receipt isolation between accounts;
   - `Зануда — Нахуй` local receipt migration and exact ID-B server status, without bypassing proof.
4. Upload must be checked separately and its implementation must remain unchanged.
