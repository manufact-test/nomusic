> **SUPERSEDED (2026-12-09):** This is the historical BETA114 delivery checkpoint. The current owner trial is BETA115; use [A1-318](A1-318-BETA115-FCK-FILEINFO-CIPHER-OWNER-TRIAL-20261209.md) and [NEXT-CHAT.md](NEXT-CHAT.md). Do not use the BETA114 run or APK state below as current.

# A1-317 — BETA114 current state and next-chat handoff

Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA114 source commit currently being built: `5ceb6cf1c4b820b2e8e0c52a2aaa33abf05333fc`

## 1. Current status — do not call BETA114 ready

BETA114 is the current owner-phone trial build. **There is no verified BETA114 APK download yet.** Do not send an old BETA113/BETA112 APK as if it were BETA114.

Current delivery workflow:

- Run: [48300664989](https://github.com/manufact-test/nomusic/actions/runs/48300664989)
- Source SHA: `5ceb6cf1c4b820b2e8e0c52a2aaa33abf05333fc`
- `jvm-issuer-proxy-contract`: SUCCESS.
- `actual-2025-own-lspatch2-disposable-native-arm13`: IN PROGRESS.
- Latest checked step list: steps 1–23 completed; step 24, `No-suppression native ARM13 publisher-first side-by-side 75s test`, is IN PROGRESS; steps 25–31 are pending.
- The main workflow has successfully completed its Android 13 ARM64 + ARMv7 guest boot (steps 22–23). The current active stage is the 75-second publisher-first runtime check.
- Run metadata still returned `updated_at=2026-12-09T12:21:40Z`, even though the job step list had advanced. Trust the latest job-step list, not that stale run timestamp alone. While the job is running, downloading its log returned `BlobNotFound`.

**First action in the next chat:** re-check run 48300664989 and its active job. Do not start another build or assume it is still progressing without checking.

The remaining main-workflow stages are: finish the active 75-second check; package Russian phone instructions; create the unpublished GitHub Draft Release with APK, README, provenance and SHA-256 files; clean temporary guest/signing material.

## 2. What BETA114 changes

The previous BETA112 phone diagnostic showed that the Retrofit Response constructor hook registered but did not observe the real FileInfo response. BETA113 added parse-response and body-getter fallbacks, but BETA114 tightens the runtime ABI discovery so it does not rely on finding a class by the literal name `retrofit2.OkHttpCall` or on an unobfuscated method name.

BETA114 source changes include:

- Mark the exact FileInfo API call in the concrete publisher Retrofit proxy, proceed through the original handler exactly once, then use the returned Call object's actual runtime class to install the parse-response witness (`RETROFIT_CALL_INSTANCE`).
- Select the Response constructor by the exact three-argument ABI: raw `okhttp3.Response` first, parsed body second, `okhttp3.ResponseBody` third. The DTO is taken only from argument 1; unrelated constructor arguments are not guessed.
- Add `FckResponseBodyContract.java` to discover zero-argument, non-static `body()` accessors, including inherited typed getters. A getter returning a DTO is no longer rejected just because its return type is not `Object`.
- Select the response parsing method structurally on the concrete Call class, allowing an obfuscated method name rather than requiring the literal `parseResponse`.
- Do not consume/deduplicate a raw response before it is eligible, correlated to the recent request TrackId, and has an available signed CELIKOM grant.
- Add bounded diagnostic evidence for HTTP status and parsed body class, alongside response observations and replacement counters.
- Add/update JVM and parser regressions for the constructor ABI, inherited typed body getter, obfuscated Call method, concrete Call instance origin and PID-scoped diagnostic events.

The audio route remains: real FileInfo request TrackId → matching signed CELIKOM MP3 grant → successful correlated FileInfo response → DTO URL/codec/key/bitrate rewrite → marker-key-only Cipher pass-through. The old Child → Factory → DataSource replacement route remains disabled for this isolated BETA114 trial.

## 3. Recent failed runs and what was corrected

These failures must not be hidden or confused with a successful delivery:

1. Run [48299971937](https://github.com/manufact-test/nomusic/actions/runs/48299971937) failed the JVM gate because `test_nav61_descriptor_player_source_binding_is_exact` still expected the BETA113 diagnostic marker `A1_BETA113_FCK_FILEINFO_CIPHER_PARSE_RESPONSE_20261209`. The marker/test expectation was updated for BETA114 in the subsequent commits, including `90a9ecb1513a21f62a91cee62035b803122bc584`.

2. Run [48300148353](https://github.com/manufact-test/nomusic/actions/runs/48300148353) passed its JVM job but failed the native job in `test_fck_response_fallback_boundaries_are_pid_scoped`. The fixture placed HTTP_STATUS and BODY_CLASS events under PID 432 while the correlated FileInfo evidence was under PID 431; the parser correctly excluded those events. Commit `5ceb6cf1c4b820b2e8e0c52a2aaa33abf05333fc` fixes the fixture to use PID 431 and adds the concrete Call-instance event to the same PID. The current run's JVM job is now SUCCESS; the native job is being rerun on this corrected HEAD.

3. Separate run [48300665058](https://github.com/manufact-test/nomusic/actions/runs/48300665058), named `clone-alone differential ARM13 not product acceptance`, failed independently during Android guest boot. Its log reports three clean boot attempts ending with `GUEST_EXITED_BEFORE_BOOT`, guest exit code 129, `issuer_apk_installed=false`, `vendor_apk_installed=false`, and `owner_phone_touched=false`. This is a separate CI result, not the BETA114 delivery run. Do not silently call it a pass; check whether the main delivery run reaches and passes its own guest-boot stage.

## 4. Exact delivery gate

Only after run 48300664989 finishes:

1. Check both jobs and the full step list; inspect logs for the first failure if anything is red.
2. If the run succeeds, verify that the GitHub Draft Release was actually created by this run.
3. Verify the exact BETA114 APK asset name, file size, SHA-256, provenance and accompanying README/checksum files against the workflow output/release assets.
4. Only then send the actual APK download link. Do not infer a link from the expected filename and do not call the build complete before the asset is verified.
5. The GitHub release is only a delivery draft; it is not a second application or a second test installation.

If the run fails, fix only the first confirmed cause, add/adjust its regression, and rerun. Do not bypass a failing test, weaken the gate, or claim success based only on compilation or partial CI.

## 5. HONOR 50 test — one existing installation

After the verified BETA114 APK is available:

- Update the single existing CELIKOM / Yandex Music test installation on HONOR 50 (Android 13) using `UPDATE_EXISTING`.
- Do not install a second Yandex Music copy.
- Do not uninstall, clear app data, sign out, or re-authorize the existing account.
- Play `Как в 2010-м` from the beginning and listen for 20–30 seconds.
- Report whether the original track or CELIKOM's alternate audio is actually heard.
- If the alternate audio is not heard, export one diagnostic TXT from that same installation and send it directly in chat. Do not upload the owner's TXT to GitHub.

CI, hook registration, response observation, DTO mutation, APK packaging or a green workflow are **not acoustic proof**. The success criterion is audible alternate audio on the HONOR 50 in the one existing installation.

## 6. Working rules for the next chat

- Continue from the current branch and current run. Do not restart the project, change architecture or roll back existing work.
- Do not ask the owner to approve the already agreed BETA114 experiment again.
- Do not create a second Yandex Music installation or describe the delivery draft as another app.
- Do not send diagnostic-only APKs instead of completing the requested owner trial build.
- Do not spam minute-by-minute reports. Work through the task and report only verified outcomes or a concrete blocker.
- Do not say "ready", "fixed" or "works" until the exact artifact and, later, the audible phone result are verified.

## 7. Required reading

1. `docs/android/NEXT-CHAT.md` — current entry point.
2. This file: `docs/android/A1-317-BETA114-CURRENT-STATE-20261209.md`.
3. `docs/android/A1-316-BETA113-DIAGNOSTIC-RESPONSE-BOUNDARY-FIX-20261209.md` — BETA113 history and the BETA112 phone diagnostic.
4. `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md` — request-scoped grant baseline.
5. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — execution contract.
6. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt` — BETA114 owner-phone instructions.

Historical documents are evidence of earlier stages, not current APK status. This A1-317 file and the current NEXT-CHAT entry take precedence for the BETA114 handoff.
