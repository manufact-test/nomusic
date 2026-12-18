# A1-423 — 24025578, restore *full external audio hook chain* of owner-audible 24025567

**2026-12-18; P0 AUDIO OWNER TEST PENDING.** User explicitly requested immediate code restoration and one private signed HONOR 50 APK (no speculative repeated builds). This candidate restores original known-audible external hook bodies without rewriting source/decoder/player internals.

## Evidence and risk boundary

- **Known owner-audible:** 24025567 `ecfd55ba08dd5496d0bcc580c540270433104a66`, ordinary CELIKOM audible with both buttons present, but not acoustically switching. 24025573 had intermittent normal sound; 24025574 first owner no-initial-sound. Current installed 24025577 failed sound at launch and after clicks.
- A1-422 showed 24025573→74 left mainline audio methods unchanged, and 24025577 `DTO_PATCH APPLIED` plus patched Retrofit Response is NOT equal to selected live audio bytes. **The exact cause was not conclusively demonstrated by the private log alone**; do not claim that a particular A1-417 observer was the proven culprit. Do not repeat only the old patch overload from failed A1-420.
- **New auditable isolation:** in `ExitCallsiteWitness.java` restore five complete method bodies byte-for-byte from 24025567: (1) `hookConcretePublisherTrackIdProxy` (original signed FileInfo producer); (2) `installFckFileInfoResponseWitness` (Retrofit constructor); (3) `installFckResponseBodyGetterWitness` (Retrofit accessor); (4) `processFckFileInfoResponse` (approved request → signed grant → DTO patch) **except one explicit owner-Stop deny gate before raw-response dedupe**; (5) `installExactNativeExoSourceWitness` (normal original open/read hook wiring). This removes the additional A1-408 original read observer and A1-417 response/continuation audit calls from the active hot path. The original signed `chain.proceed()` behavior is preserved.
- The **original music engine, original third-party `Source`, `DataSource`, ExoPlayer, Cipher, PCM, MediaPeriod, renderer and queue implementations were not changed**, nor `NativeRendererStreamEvidence.java`, `CelikoFileInfoResponsePatcher.java`, account/My Wave/site/payments. No forbidden global `A14.e`, seek/flush/restart or forced reselect.
- Keep modern button UI, current `manual_stop` persistent SharedPreferences, mode/status, grant revoke and re-enable callbacks, webpanel, login. **Stop/Start remain deferred to next real FileInfo; not genuine same-song switches.** The Stop check is a volatile mode guard before the 24025567 original dedupe and patch rather than the A1-416 atomically held owner lock; its concurrency contract is intentionally **not claimed solved**, and P1 must be addressed only once normal sound is owner-confirmed.

## Regression and build record

- `ci/test_a1_423_owner_audible_path_parity.py` compares the **entire four hot-path hook methods** and the **entire fifth FileInfo processing method apart from the one Stop gate** against pinned 24025567 using `git show`; checks preserved current UI state and no forbidden player controls.
- Existing A1-408/415/416/417/420/422 test contracts were updated for the deliberate removal of post-67 observers; do not confuse text test PASS with owner listening PASS.
- [A1-423 full status/JVM/source parity CI #50279671787](https://github.com/manufact-test/nomusic/actions/runs/50279671787) **SUCCESS**, including new historical method exact parity.
- [A1-423 signed-build pre-validation #50279998231](https://github.com/manufact-test/nomusic/actions/runs/50279998231) **SUCCESS**, signed build step SKIPPED (not requested on this push).
- ARM Android compile-only run [#50279512111](https://github.com/manufact-test/nomusic/actions/runs/50279512111) was initiated for exact modified runtime, final result must be checked before declaring compile PASS.
- Private packaging workflow updated to versionCode **24025578** (> owner-installed 24025577) with `OUTPUT_NAME_408 = CELIKOM-A1-423-24025578-AUDIBLE-PATH-RESTORE-HONOR50-20261218.apk`, old persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, **UPDATE_EXISTING only**, no uninstall/data wipe, no release. `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`.
- Actual owner instruction file: [A1-423-24025578-HONOR50-FIRST-LISTEN-20261218.txt](A1-423-24025578-HONOR50-FIRST-LISTEN-20261218.txt).
- Signed workflow result, downloadable artifact ID, actual byte count, signer and SHA256 must be appended from **real run**, not invented here.

## Owner acceptance gate (mandatory)

1. Install **24025578** only over **24025577** with the matching signer and intact data.
2. Open CELIKOM; auto Start already enabled. **Do not press either audio button.**
3. Play a natural selection for which CELIKOM has an approved replacement and listen.
4. Only audible alternate sound = **P0 AUDIO OWNER PASS**. If only original plays, **P0 FAIL**: do not touch Stop/Start; export the 24025578 private diagnostic, never upload to public Git.
5. The same-song/position discontinuity-free Stop original→Start CELIKOM is **P1 NOT STARTED**. Merely returning next FileInfo is not accepted as that feature.

**Do not claim sound fixed because old functions, CI, signed build or `DTO_PATCH` are correct.**