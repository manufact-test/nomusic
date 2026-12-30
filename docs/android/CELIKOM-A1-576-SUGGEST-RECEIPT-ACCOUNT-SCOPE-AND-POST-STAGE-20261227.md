# CELIKOM A1-576 — private 100.43 receipt persistence and ID-B pending UI

**Date:** 2026-12-27  
**Repository:** `manufact-test/nomusic`  
**Branch:** `main`  
**APK source commit:** `3d96a55f7e0e7a21976a2c6327111eb1c0fcf4d8`  
**Status:** private APK built and signed; HONOR 50 runtime acceptance pending.

## 1. Owner report that invalidated 100.42

After installing 100.42, the owner reported that Suggest marks disappeared after song switching, screen lock, exit or reopening; songs already proposed appeared available for submission again. Treat 100.42 as failed runtime acceptance.

## 2. Root cause and changes

- The receipt key depended on encrypted AES-GCM session ciphertext, which changes when a session is re-saved/refreshed.
- The stable account scope was not always established from login/refresh response; the async auth/me fallback could be rejected by the old session-fingerprint fence.
- A1-576 derives stable account scope from the authenticated session response, preserves previous encrypted-session scope hashes for migration, hydrates account scope before the stale fingerprint early-return, and writes a provisional receipt synchronously immediately after server-confirmed POST.
- Legacy session-scope receipts migrate to the stable account scope. Stable reads do not perform repeated preference cleanup commits.
- The primary Suggest button badge was being explicitly hidden by CSS. A1-576 shows the badge in the main button and hides the duplicate panel-level status.
- Exact current ID-B `requestStatus=pending` now shows «Предложение уже на проверке» and hides the duplicate submit inside the open Suggest panel. The main Suggest CTA and Upload action remain unchanged; ID-A gates remain unchanged.

## 3. Protected boundaries

A1-576 does not modify ID-A detection/binding/action gates, ID-B resolver/proof latch, source-period-holder binding, GOLDEN audio core, backend/API/DB/admin, Upload implementation, Windows, Chrome Extension, website/Floki, OTA/Update Center or signer/secrets. Exact ID-B proof remains mandatory before POST.

## 4. Private 100.43 package

- APK: `CELIKOM-A1-497-24025671-UPDATE-CENTER-OWNER-CANDIDATE.apk`
- Package: `pro.celikom.yandex.nativeclonelab`
- VersionCode: **24025671** (internal label **100.43**); Android versionName `2025.10.4 #120.1gpr`
- Size: **72,634,406 bytes**
- APK SHA-256: `14a4812dbad6d6dd5b3cae157b30ae160240f7fca9e11dc9cf1c5af961ff127d`
- Owner signer v3 verified; one signer; fingerprint `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Build run [52134560467 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52134560467); artifact ID `17986536063`; [full owner-test bundle](https://github.com/manufact-test/nomusic/actions/runs/52134560467/artifacts/17986536063)
- ZIP size **52,759,196 bytes**; ZIP SHA-256 `e749f4dc7a38f607ecb7a5f49cf6c8dfa911d2c3b81671cda90e9d1449fad27b`
- Install mode `UPDATE_EXISTING` over **100.42**; `first_install_authorized=false`; `product_release=false`. Public Stable remains **100.31 / 24025659**.
- Embedded module DEX markers independently inspected; builder verifies embedded module bytes match the current compiled module.
- Provenance: `native_runtime_tested=false`, `audio_tested=false`. No HONOR 50 runtime/playback acceptance yet.

## 5. Build and artifact verification details

- Build run **52134560467** is the actual APK build-and-deliver run and completed SUCCESS.
- Source-only validation run **52135468763** completed SUCCESS; its log includes `A1_576_IDB_PENDING_BADGE_AND_DUPLICATE_SUBMIT_GUARD_PASS`, `NATIVE_SUGGESTION_RECEIPT_SCOPE_PASS`, and `A1_563_EXACT_IDB_BINDING_AND_UNCHANGED_IDA_GATES_PASS`.
- Latest main validation run **52136328937** completed SUCCESS for `validate-private-target-generators`; `build-and-deliver` was **SKIPPED** because the commit contained documentation only. It did not create a replacement APK.
- The APK and ZIP SHA-256 values were independently recomputed from the files attached in the conversation and match the build records.
- Packaging naming quirk: the ZIP contains `README-A1-405-RU.txt`, but its contents correctly describe A1-576 / 100.43. The provenance's nested `owner_build_only_artifact.name` also retains an old A1-405 label; the top-level APK name, versionCode and SHA-256 identify the 100.43 candidate. Do not mistake those historical metadata labels for the APK version.
- The embedded module APK was inspected locally: `classes4.dex` contains `suggestion_receipt_account_scope`, `serverRequestPending`, `SUGGEST_RECEIPT`, `track_pending`, `rememberSuggestionReceiptAccount` and `NativeSuggestionReceiptScope`.

## 6. Owner test plan

Install 100.43 over 100.42 without uninstalling or clearing app data.

1. Propose a song, switch away, screen-lock, exit/reopen WebPanel; main Suggest button must retain «Уже отправлена».
2. For an exact current ID-B pending request, main button must show «Уже предложена» and the panel must not allow duplicate submit.
3. Check receipt isolation across accounts and songs.
4. Check Upload separately; implementation was not changed.
5. Test first-song ID-B proof/POST separately; A1-576 did not modify the resolver. If it fails, export full diagnostics. Do not blindly resubmit «Зануда — Нахуй» if it still appears unsubmitted.

Runtime PASS only after fresh HONOR 50 diagnostic TXT confirms these cases.

---

# CELIKOM A1-575 — Suggest receipt account scope + POST stage feedback
**Date:** 2026-12-27  
**Repository:** `manufact-test/nomusic`  
**Branch:** `main`  
**Status:** source changes committed; A1-563/A1-562 source-only validation PASS; private 100.42 APK built and signed; HONOR 50 runtime acceptance pending.

## 1. Runtime report from private 100.41 / 24025669

The owner tested 100.41 on HONOR 50 and reported three separate failures.

### 1.1 First song: apparent sending, no POST

The button showed «Отправляем…» while the native code was still resolving exact ID-B. Diagnostic evidence shows the pending wakeup rejected as `PENDING_OWNER_NOT_MATCH`, followed by `ADMIN_IDB_RESOLUTION` ending in `STALE_IDENTITY`. The operation did not reach POST. The UI therefore described the wrong phase.

A1-575 changes only progress feedback and tracing. It does **not** loosen ID-B proof or permit POST after stale identity.

### 1.2 Second song: submitted receipt disappears after navigation/reopen

A1-573 derived the receipt key from `catalogueStatusSessionScope()`, which hashes the encrypted session blob. The session is encrypted with AES-GCM; re-saving/re-encrypting changes the IV and ciphertext, so the same authenticated account can get a different receipt key after token/session refresh.

A1-575 uses a stable account scope derived from `auth/me.user.id` and retains legacy encrypted-session scope hashes for migration.

### 1.3 `Зануда — Нахуй`: admin request exists, UI says Suggest

The diagnostic observed ID-B `1944608` in an exact current-period read, but later selected MediaItem reads became unavailable. The first positive read owner join reported `DIFFERENT_DATASOURCE` and `SOURCE_SETTER_ID_UNAVAILABLE`; no A1-571 proof latch for ID-B 1944608 was confirmed. The diagnostic also recorded ID-A candidate values `148827378` and `44041076` for the same snapshot.

The app must not query request status through an unproven ID-B or guess between ID-A candidates. Receipt migration can restore a local receipt only if the previous receipt key is still present under the current or remembered legacy session scope. If it was orphaned before any legacy scope was recorded, it cannot be reconstructed safely by title/artist matching.

## 2. Source changes

### Stable account-scoped receipt

- Added `NativeSuggestionReceiptScope`.
- Account scope = SHA-256 of a versioned prefix plus authenticated numeric user ID.
- Receipt key = SHA-256 of stable account scope plus publisher track ID.
- `NativeOwnerSession` stores the stable account scope in app-private SharedPreferences.
- On session save/clear, the previous encrypted-session scope hash is retained per account (maximum 16).
- WebPanel checks stable receipt first, then current and remembered legacy session scopes. A found legacy receipt is copied to the stable key and old keys are removed.
- Successful login/verification clears the active account-scope pointer until `auth/me` identifies the account. Snapshot republishes the current song after scope hydration.
- Account isolation remains explicit; no raw account ID is included in receipt keys.

### Honest Suggest progress

- Initial click sets `suggestionStage=idb_wait`.
- Button says «Проверяем песню…» during exact ID-B proof wait.
- Native code emits the `post` stage only after non-null exact ID-B proof and the existing final song/publisher identity checks.
- Button says «Отправляем…» only in POST stage.
- Added trace stages `SUGGEST_GATE`, `SUGGEST_IDB_WAIT`, `SUGGEST_POST`, and `SUGGEST_RESULT`.
- Existing per-song `SuggestionRequestGate`, stale callback isolation, ID-A gates and ID-B resolver criteria remain unchanged.

## 3. Files changed

- `NativeCelikomWebPanel.java` — stable receipt key/migration, account hydration, stage UI and trace events.
- `NativeOwnerSession.java` — stable account scope and previous encrypted-session scope retention.
- `NativeSuggestionReceiptScope.java` — new deterministic hash helper.
- `NativeSuggestionReceiptScopeTest.java` — new pure-Java account/legacy-scope tests.
- `webpanel-current-song.test.mjs` — stage label and receipt scope assertions.
- `test_a1_563_idb_contribution_status.py`, `a1_497_prebuild_gate.py`, `test_a1_495_status.py` — explicit allowlist/expected Java-source updates.
- `android-a1-511-current-period-track-id-jvm.yml` — source-only compile and new JVM test registration.

## 4. Protected boundaries

No changes were made to:
- ID-A detection/binding, publisher identity, action gates, `publisherForAction`, `matchesPublisherForAction`, `canSuggestWindow`.
- ID-B resolver, proof latch, Source/Period/holder binding, exact proof criteria, or `resolveContributionIdForSubmit`.
- ExoPlayer/Media3, Source/Period/DataSource, FileInfo, Decoder, PCM, AudioTrack.
- Backend, API, database, admin, Upload, Windows, Chrome Extension, website/FlokiNET, OTA/Update Center, signer, certificates, secrets or keys.

## 5. CI and release state

- A1-506 [52125082361 — PASS](https://github.com/manufact-test/nomusic/actions/runs/52125082361).
- A1-562 [52125082341 — PASS](https://github.com/manufact-test/nomusic/actions/runs/52125082341).
- A1-574 private validation [52125082324 — PASS](https://github.com/manufact-test/nomusic/actions/runs/52125082324); `build-and-deliver` skipped. Only prebuild evidence was uploaded; no APK artifact exists.
- A1-563 [52125082239](https://github.com/manufact-test/nomusic/actions/runs/52125082239) is pending at the time of this document. Previous compile caught a missing `SharedPreferences` import; fixed in `6b1a951f8a92f7f07b0a0036458ec4b5880410a8`. Do not claim full validation until the latest run passes.
- Last private APK: 100.41 / 24025669. Public Stable: 100.31 / 24025659.
- No APK, OTA, Stable or public publication was created.

## 6. Next actions

1. Confirm A1-563 source-only compile, UI/ID-B regressions, JVM scope test and protected-boundary checks pass.
2. Do not build until explicit owner authorization.
3. After an authorized private build and UPDATE_EXISTING install, verify the three HONOR 50 scenarios and send fresh diagnostics.
4. Test Upload separately; do not modify its implementation.


## 7. Private 100.42 package produced — 27.12.2026

- Owner-authorized private build: [workflow run 52127846739 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52127846739).
- Artifact: `celikom-a1-497-24025670-update-center-owner-test-private`, ID `17983812858`; [download full owner-test bundle](https://github.com/manufact-test/nomusic/actions/runs/52127846739/artifacts/17983812858).
- APK: `CELIKOM-A1-497-24025670-UPDATE-CENTER-OWNER-CANDIDATE.apk`; versionCode `24025670`; size `72,634,406` bytes; SHA-256 `97a6a046593d2ceb74666178d89f4609fe286892a8759d7f280ed14dcdc4850a`.
- Package: `pro.celikom.yandex.nativeclonelab`; Android versionName `2025.10.4 #120.1gpr`; internal release label **100.42**.
- Persistent owner signer v3 verified; one signer; certificate SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, matches installed signer.
- Install mode `UPDATE_EXISTING` over CELIKOM 100.41. `first_install_authorized=false`, `product_release=false`; public Stable 100.31 / 24025659 unchanged.
- A1-497 exact full-diff scope proof: PASS. A1-563 [52127073934 PASS](https://github.com/manufact-test/nomusic/actions/runs/52127073934), A1-562 [52127073919 PASS](https://github.com/manufact-test/nomusic/actions/runs/52127073919), owner prebuild [52127073780 PASS](https://github.com/manufact-test/nomusic/actions/runs/52127073780), owner build [52127846739 PASS](https://github.com/manufact-test/nomusic/actions/runs/52127846739).
- Build provenance explicitly states `PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`, `native_runtime_tested=false`, `audio_tested=false`. Signature and package integrity are verified; HONOR 50 runtime behavior is not yet verified.

### Owner test after installation

Install **100.43 / 24025671 over 100.42** only with UPDATE_EXISTING. Do not uninstall CELIKOM or clear app data.

1. **First song / ID-B:** capture the full sequence. «Проверяем песню…» must remain during exact ID-B proof wait; «Отправляем…» may appear only after exact proof and immediately before the actual POST. If proof is absent/stale, POST must not occur. A1-576 does not modify the ID-B resolver, so this remains a separate open verification.
2. **Second and subsequent songs / receipt persistence:** submit a song, then switch tracks, go to album, My Wave, close/reopen WebPanel and lock/unlock the screen. The primary Suggest button must retain «Уже отправлена» for that song.
3. **Exact pending state:** if current exact ID-B reports `requestStatus=pending`, the panel must show «Предложение уже на проверке» and must not offer a duplicate submit.
4. **Legacy receipt:** «Зануда — Нахуй» should restore its old receipt if the legacy key exists. If it still shows «Предложить», do not resubmit blindly; capture diagnostics.
5. **Isolation:** another song and another account must not inherit the receipt.
6. **Upload:** check separately; its implementation was not changed.

Send the complete HONOR 50 diagnostic TXT, not only screenshots. Include the exact sequence and whether each step occurred. Do not mark runtime PASS until the evidence confirms these cases.

### Current handoff rule

The next chat must first read this file, the restored A1-575 document, A1-574 and NEXT-CHAT.md. Then wait for the owner's new diagnostic TXT. Do not start another APK build, modify source, touch Stable/OTA/publication or claim A1-576 fixed the runtime issue before the diagnostics are analyzed.

