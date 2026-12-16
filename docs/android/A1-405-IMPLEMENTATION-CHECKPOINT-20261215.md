> **CURRENT ENTRYPOINT — 17.12.2026:** this file is historical evidence, not the current work order. Use [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md) for execution and [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md) for chronology. The 24025560 build succeeded; owner runtime acceptance is not recorded.

---

# ВАЖНО: CHECKPOINT УСТАРЕЛ — CURRENT P0 BROKEN / NOT ACCEPTED

**Статус на 15.12.2026 после владельческого теста `24025545`:** приложение НЕ восстановлено. `24025543`, `24025544` и `24025545` на HONOR 50 не вернули работавшую раньше подмену; названия/статусы/кнопки также не работают. Устаревшие утверждения ниже «APK ещё не собрана», «успешная Android-сборка = исправление» и ожидания диагностики `24025543` — **исторические**, неактуальные. Актуальное полное ДЗ, приоритеты, логи и ссылки: `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md`. Рабочий принятый audio source baseline `3be79da`; восстановление прежде статусов, Account/Passport P0 не трогать. **Не собирать новую APK без причинно доказанного кода и проверок.**

---

# CELIKOM Android A1-405 — implementation checkpoint 15.12.2026

## Status

**P0 remains OPEN / NOT ACCEPTED.** Source changes and host regressions are green, but real FileInfo runtime correlation and actual CELIKOM audio replacement have not been verified on HONOR 50. No APK was built, signed, uploaded or delivered.

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-405-combined-owner-honor50-20261214`  
Previous HEAD: `b90793fe1689fde17ddbea2075b6a7c955f14eb0`  
Latest code checkpoint: `1f1b80398c9976bedaae938e9ea84f4388561b17`

## Implemented in 1f1b803

### Producer → asynchronous MediaItem identity

- Added `MediaItemProducerWitnessRegistry`: weak references only, maximum 32 entries, 30-second TTL, ownerEpoch and producer callSequence retained.
- After the signed producer method returns successfully, its exact MediaItem argument is retained weakly. The original ThreadLocal remains only for the synchronous portion.
- Later FileInfo/MediaSession callbacks first ask the existing renderer witness for its currently selected exact MediaItem. The registry returns a producer witness only when the two references are the same Java object (`==`).
- Before use, `captureCurrentSourceJoinForMediaItem` revalidates the live SLOT_B/PeriodID, source generation, exact source tuple and ownerEpoch. Missing, collected, stale, different-object or wrong-owner evidence remains unavailable.
- No ID/title/artist/queue/order/time-window inference, new observer, polling or second current-song source was added.

This is a new exact renderer-reference bridge. It is **not** proof that the original signed Yandex code writes the MediaItem into the audited metadata field/register.

### FileInfo response safety

- The existing exact Request → Retrofit Call → raw OkHttp Call → Response correlation remains object-identity based.
- Retrofit `enqueue/execute` request scope is preserved across the later execution boundary.
- `processFckFileInfoResponse` now requires the strict current-source join (`joined`) before it can request a signed grant or patch the FileInfo DTO. If the join is missing/stale, the original response is left untouched.
- Cipher, decoder, AudioTrack, renderer, routing and frozen audio baseline were not changed.

## Validation

### Test-only regression — Actions #49570862711

**SUCCESS**
- 247 current-song/state/stale-action/version cases.
- Publisher FileInfo revision join tests, including producer return → later async executor → exact MediaItem reference.
- FileInfo Call/Response correlation tests.
- FckOkHttp Call/Response contract.
- 90 trace/correlation/privacy/dedup/buffer cases.
- 9 diagnostic policy checks and 16 strict Track ID link cases.
- Embedded WebPanel scenarios.
- Retained A1-392, A1-393, A1-396 and A1-397 regressions.

### Android source compile-only — Actions #49570862801

**SUCCESS**
- Pinned signed original XAPK verified.
- Narrow MediaItem field/register audit executed.
- Six existing plus the new MediaItem private target generated.
- Android module Java compile: `BUILD SUCCESSFUL`.
- Ephemeral generated targets and build output removed.
- Explicit result: `A1_405_ANDROID_SOURCE_COMPILE_ONLY_PASS_NO_APK`.

### Owner build validation — Actions #49570862963

**SUCCESS**
- Private target generator validation passed.
- `build-and-deliver` was **SKIPPED**.
- No APK artifact was created or delivered.

## Important negative audit result

The narrow signed-original audit still reports:

`MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN`

That verdict remains correct for the original metadata field/register path. It must not be presented as a positive audit. The new implementation uses a different, explicit runtime identity bridge: producer argument reference → exact current renderer MediaItem reference. It is accepted only when the existing live renderer witness independently returns that same object and all source/PeriodID/owner checks pass. The audit workflow being green does not prove that the bridge occurs on a real device.

## Stage B / audio-path diagnosis

The old owner diagnostic is historical evidence from the regressed APK, not proof of the new code's runtime behavior.

- `ORIGINAL_NON_OF6_RETURN` comes from a read-only Mode1 observer. Its hook returns the vendor's original result unchanged; it does not select the CELIKOM source. The same diagnostic shows Mode2 selecting the original Exo player.
- `DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING` is a fail-closed result from the separate Mode0 deferred-child route when the exact current setter tuple or signed invocation proof is missing.
- The old diagnostic also records missing exact IR8 factory linkage and an unattested first-open/current-source chain. Forcing an Of6 return or bypassing the first-open gate would be unsafe.
- The mainline replacement path to verify is FileInfo → exact Response/current-source join → signed CELIKOM URL → existing Cipher/audio pipeline. The FileInfo patch now refuses to run unless `joined` is true.

No frozen audio component was changed.

## Remaining work

1. Confirm on HONOR 50 that producer return → exact renderer MediaItem → later FileInfo Request and MediaSession metadata setter resolve the same object and produce a positive current-revision join.
2. Confirm real Request → Retrofit Call → OkHttp Call → raw Response → Retrofit Response association. The JVM contract tests pass, but the prior runtime's `NO_MATCHING_METHOD` result has not yet been disproved on device.
3. Confirm an approved own song receives the CELIKOM source and that a missing version, invalid grant or stale source leaves original playback intact.
4. Run any remaining platform/ABI/provenance gates required by the owner handoff.
5. On 15 Dec 2026 owner granted standing permission for purposeful diagnostic/verification APKs without repeatedly asking. One combined A1-405 runtime-validation APK is now justified after existing source/tests PASS; use versionCode 24025543, same package/signer, UPDATE_EXISTING only. Never publish or create Release/Draft. No gratuitous/repeated parallel builds.
6. Owner acceptance on the existing HONOR 50 remains mandatory. Host/JVM/Redroid passes are not device acceptance.

## Protected scope

- Existing branch only; no new branches or merges.
- Account / Passport P0 remains untouched.
- A1-404 remains untouched.
- Frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` remains frozen.
- No backend/payment/Firebase/permission/package/signer changes.
- No raw owner TXT, raw track IDs, track titles, object addresses or private vendor data in Git.


## Owner diagnostic-build authorization (15 December 2026)

Owner explicitly clarified: diagnostic or verification builds are allowed whenever they advance a specific open blocker. Do not repeatedly seek consent for a necessary diagnostic APK. Do not generate intermediate APKs merely to have another build, and do not release/publish the application.

Decision for code `1f1b803`: exact producer MediaItem handoff and Call/Response tests PASS on host, Android Java compile PASS, but runtime audio substitution and exact FileInfo join are not yet proven. One purposeful A1-405 HONOR 50 build is therefore justified, with unchanged package/signature, UPDATE_EXISTING only, no cleanup/reinstall and versionCode `24025543`. This is a **test artifact, not release acceptance**; capture diagnostics and evaluate positive/negative song paths on the one existing phone.

The existing protected owner-build workflow remains the only approved build route. Record real Actions run outcome; no build is considered successful until artifact provenance and checks pass. No further build on unchanged code merely to rerun an experiment.


## Targeted owner-build correction — 15.12.2026

- Owner-authorized diagnostic run [#49583904221](https://github.com/manufact-test/nomusic/actions/runs/49583904221) **FAILED** during the owner workflow's second host `javac` invocation, after the Android module build itself succeeded.
- Exact failure: six `cannot find symbol MediaItemProducerWitnessRegistry` diagnostics in `PublisherFileInfoRevisionJoinTest.java`. The owner workflow's explicit `javac` source list omitted the registry class added in code checkpoint `1f1b803`; the regular JVM/test-only workflow included it and had passed.
- This is a build-script omission, not evidence that the audio/runtime code was rejected. Packaging, signing, Redroid install/startup, provenance and artifact upload were **SKIPPED**, and no APK was generated.
- Fix: add exactly `MediaItemProducerWitnessRegistry.java` to the owner's host `javac` source list; preserve all P0 audio, Account/Passport, A1-404 and frozen baseline code unchanged.
- Under standing owner authorization, one corrected run remains justified for this **same** diagnostic build: package/sign only if all gates pass, retain `versionCode 24025543` (failed run did not package/install), same package/signer and `UPDATE_EXISTING`. No release, no parallel APK.


## Second targeted build failure — 15.12.2026

Actions [#49585339585](https://github.com/manufact-test/nomusic/actions/runs/49585339585) **FAILED** during `Run current-song status and identity regression gates`, after Android module assembly, Java tests, WebPanel and retained A1 regressions had passed.

Exact cause: one stale Python source-contract assertion in `test_a1_405_status_trace_contract.py:test_build_version_is_monotonic_and_update_existing` required the previous value `CELIKOM_A1_SOURCE_VERSION_CODE: '24025542'`. The workflow correctly used `24025543` for UPDATE_EXISTING, so this test assertion was outdated. The other 16 tests in that suite passed.

Correction: match the configured numeric workflow `CELIKOM_A1_SOURCE_VERSION_CODE`, verify it is **strictly greater than 24025542**, and retain the independent packer lower-bound, package/signer and UPDATE_EXISTING controls. The owner workflow already checks the actual APK badging versionCode after packaging. No runtime audio/source/frozen components were changed.

This checkpoint commit contains **no build trigger**; first run test-only CI and confirm the corrected contract passes, then create a single narrowly justified build trigger. Both failed attempts stopped before APK packaging/signing/upload; versionCode `24025543` remains unused.


## Prebuild regression verified — 15.12.2026

Corrected monotonic version test on code/docs commit `8a5d3d17365b7d486426b59138833b959533656c` was verified by test-only [Actions #49586896719](https://github.com/manufact-test/nomusic/actions/runs/49586896719): **SUCCESS**.

Explicitly passed: Java model state and async identity/correlation, embedded WebPanel, retained A1-392/393/396/397, A1-405 trace/privacy and owner-artifact contracts. The 24025543 workflow version now satisfies the strict numeric >24025542 contract. No APK was built by test-only validation.

Owner-authorized diagnostic release gate: one combined A1-405 build is now requested through the EXISTING protected owner workflow and the commit marker below. Purpose remains to verify real HONOR 50 identity, Request→Response and audio replacement; product acceptance NOT YET established. Do not retry unchanged code after a successful APK.


## Build trigger path correction — 15.12.2026

The documentation-only marker commit `b83faee74b98c56c3714e7e6869d6ca53a97747e` did **not** create an Actions run: the existing owner workflow's push paths do not include docs. No APK or extra run was created by it.

To trigger the single authorized owner diagnostic on the already test-only-validated code, the protected workflow file itself is updated with a comment-only checkpoint annotation and the existing `[build-only-a1-405]` commit marker. This matches the workflow's existing push path filter, without altering executable build logic or audio code. The resulting build commit SHA is the provenance target.


## Third owner-build blocker — 15.12.2026

Actions [#49587280119](https://github.com/manufact-test/nomusic/actions/runs/49587280119): **FAILED** at the packer stage, after pinned target generation, Android module assembly, song-status/Java/WebPanel regressions and Account/Passport/static tests passed.

Exact finite error from the clone packer:
`NAMESPACED_SIGNED_CLONE_PACKAGE_OR_SPLIT_DRIFT`.

Root cause: the existing owner workflow correctly selects output versionCode `24025543`, but `name_one()` rebuilt the cloned outer manifest without upgrading its original `24025542` versionCode. The signed split metadata check expected `24025543` and correctly rejected `24025542`.

Narrow correction:
- Keep the original publisher-signed XAPK, its inner LSPatch origin APK, signer, package identity, 16 split names and DEX/native payloads unchanged.
- Verify every pre-rebuild input APK is exactly the pinned original versionCode `CODE = 24025542`.
- After `patch_manifest` has produced the owned clone, update **only** the clone's outer AndroidManifest `android:versionCode` to the controlled `CELIKOM_A1_SOURCE_VERSION_CODE` target.
- Retain the downstream verification of signed split package/split/version and final merged APK metadata.
- Add a dedicated pure, fail-closed manifest-version function and unit tests covering base+split, vendor package rejection, unexpected/already-updated version, numeric/hex input, malformed XML and downgrade.
- Run the test-only GitHub workflow first; no new APK is permitted until its green result. After that, one justified owner workflow build using versionCode 24025543 may be triggered.

No Android runtime audio, Cipher, decoder, routing, Account/Passport or frozen audio baseline code was modified. Current A1-405 remains NOT ACCEPTED, no APK artifact exists for these failed runs.


## Manifest version fix preflight passed — 15.12.2026

Test-only [Actions #49589241712](https://github.com/manufact-test/nomusic/actions/runs/49589241712) **SUCCESS** on code checkpoint `a077ce721a446c4140d10aac538ea5d9d7d7d909`.

The added `test_a1_405_clone_manifest_version.py` ran successfully and exercises clone base/split version upgrade, negative publisher-package proof, stale/already-updated input, downgrade/non-numeric value, malformed manifest, and hexadecimal source version. Existing full Java/identity/WebPanel/retained A1 regression tests also pass.

Under the owner's standing authorization, the next existing protected owner workflow is being triggered exactly once from a workflow-comment change with `[build-only-a1-405]`. This is a concrete re-attempt after correcting the observed packer NO_GO, not an arbitrary additional APK. The intended output remains versionCode `24025543`, same owner signer/package, UPDATE_EXISTING only; no product release.


## Final diagnostic APK build result — 15.12.2026

**ONE owner-authorized combined APK was successfully created, signed, Redroid-started and uploaded. This supersedes earlier failed attempt notes and earlier "no APK" statements.**

- Source/build commit: `b54bfaa7cd0a352aa8d080dc1b2eb96de7e10d20`. Earlier functional runtime changes were committed in `1f1b803`; subsequent fixes changed only owner-build test logic, outer clone `versionCode` handling and CI/docs.
- [GitHub Actions #49589453723](https://github.com/manufact-test/nomusic/actions/runs/49589453723): **completed SUCCESS**, including generator validation, Android source/module assembly, all Java/WebPanel/A1 regressions, Account/Passport retained contracts, clone packaging, persistent owner signing, Redroid Android 13 ARM64 installation and launch, provenance verification and single artifact upload.
- Artifact: `celikom-a1-405-honor50-apk`, ID `16905101848`, one ZIP containing `CELIKOM-A1-405-HONOR50-20261214.apk`, `README-A1-405-RU.txt`, `BUILD-PROVENANCE.json` and `SHA256SUMS.txt`.
- APK SHA-256: `d99591f87e73396616b0dcbcec0cdf0762801cb6d40d4bc8c4d9370368b989e6`.
- APK size: **72007660 bytes**.
- `versionCode 24025543`, `package pro.celikom.yandex.nativeclonelab`.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Redroid result: `REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED` — clone installed and resumed; this is startup only, not song playback or account prompt acceptance.
- Install mode: **UPDATE_EXISTING ONLY**; do not uninstall or wipe phone app/data/cache/account; no Release, Draft Release, product publication or automated delivery to the phone.
- Artifact retention: 14 days from run; use exact run link above.

**Current status: A1-405 NOT ACCEPTED pending HONOR 50 owner verification.** The next step is a single owner update/test of My Wave, "Наши песни", approved own song with audible CELIKOM substitution, own song with no version where original plays, A→B→A, pause/resume, WebPanel and diagnostic TXT. Do NOT repeat Account / Passport P0 investigation; it is completed and outside scope. If any song fails, use the new TXT to make an evidence-based fix before creating another APK.


## LOCKED CHECKPOINT / next chat handoff — 15.12.2026

**Authoritative instructions:** `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md` rewritten as the complete current plan; the older "await APK / ask permission" notes in this chronologically accumulated checkpoint are HISTORICAL.

- Working branch unchanged: `experiment/android-a1-405-combined-owner-honor50-20261214`.
- Functional source checkpoint: `1f1b80398c9976bedaae938e9ea84f4388561b17`; owner APK source commit `b54bfaa7cd0a352aa8d080dc1b2eb96de7e10d20`. Documentation-only commits after this must NOT be confused with APK source.
- One successful owner-authorized APK: Actions [#49589453723](https://github.com/manufact-test/nomusic/actions/runs/49589453723), artifact `celikom-a1-405-honor50-apk` ID `16905101848`, versionCode `24025543`, APK SHA-256 `d99591f87e73396616b0dcbcec0cdf0762801cb6d40d4bc8c4d9370368b989e6`, 72007660 bytes, same package/signature, UPDATE_EXISTING only. Redroid startup PASS but no phone song acceptance.
- A1-405 status remains **NOT ACCEPTED**: producer→async MediaItem, Request→Call→Response join, Publisher Track ID status and audible CELIKOM substitution still require new HONOR 50 observations. No post-build owner diagnostic has been supplied in this chat.
- Historical failures #49583904221 (missing javac registry file), #49585339585 (stale version assertion), #49587280119 (outer clone versionCode drift) are repaired and superseded by successful #49589453723.
- Owner will provide ONE full fresh diagnostic TXT in the next chat. Read new counters/events, compare old vs new identity, transport and audio proof, fix only the first real failing edge. Do not start new exploratory scans or rebuild without new evidence.
- Account / Passport P0 is completed/out of scope. A1-404 unchanged. Frozen audio baseline untouched.
- Owner's standing permission (15.12.2026): necessary targeted diagnostic builds allowed without repetitive permission requests; **no arbitrary, parallel or unchanged-code APK**, no Releases/Drafts/publication. A later justified update must advance versionCode strictly beyond `24025543`.
