> **SUPERSEDED BY A1-319 (2026-12-09):** BETA115 owner trial and its HTTP_STATUS=HTTP_UNKNOWN diagnosis are historical. The status fallback is implemented and BETA116 is the current owner APK. Use `docs/android/NEXT-CHAT.md` and `docs/android/A1-319-BETA116-HTTP-STATUS-FALLBACK-OWNER-TRIAL-20261209.md` for current status. Do not treat BETA115 as the current APK.

# A1-318 — BETA115 FileInfo Response + Cipher owner trial: verified APK, awaiting HONOR 50 diagnostics

Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA115 Android source commit: `9816d011a96d50e5e4c74033c79a0b2e78080f9f`  
Workflow: [48310207363, attempt 2 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48310207363)

## 1. Current state — APK delivered, phone result pending

**BETA115 APK is built, signed with the existing persistent owner signer, uploaded to an unpublished GitHub Draft Release, and verified.** The owner has received the APK link in chat. No HONOR 50 playback result or owner diagnostic TXT has been received in this handoff.

The current task is now strictly to wait for the owner's BETA115 test result and, if replacement is not audible, the diagnostic TXT from that same installation. **Do not start another implementation, run another build, or produce another APK before inspecting that TXT.**

## 2. Verified build and delivery

Workflow run: [48310207363](https://github.com/manufact-test/nomusic/actions/runs/48310207363), attempt 2. Both jobs completed successfully:

- `jvm-issuer-proxy-contract` — SUCCESS.
- `actual-2025-own-lspatch2-disposable-native-arm13` — SUCCESS.

Runtime/packaging evidence from the completed native job:

- `fck_response_hook_status=REGISTERED`.
- `fck_response_hook_failure_reasons=[]`.
- `fck_response_boundary_gate=PASS`.
- `host0_registration_gate=PASS`.
- `native_clone_main_75s=true`.
- Persistent owner signer verified; `owner_apk_install_mode=UPDATE_EXISTING`.
- `single_apk_achieved=true`.
- `audio_or_account_tested=false` and `owner_phone_touched=false`.

These results prove the configured native CI/clone launch and hook-registration gates, not a real authenticated FileInfo playback response, Cipher pass-through during playback, or audible replacement. **Acoustic success remains unproven.**

### Exact APK

- File: `CELIKOM-A1-BETA115-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`
- Size: `71,843,820` bytes.
- SHA-256: `274e2f41681f1a84919057cb8e9a32591dc49d6f271d01280d10c69bad678bcc`
- APK asset ID: `855541980`
- Direct download: [BETA115 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-16947d25533a812c3ce9/CELIKOM-A1-BETA115-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk)
- Draft Release: [unpublished owner delivery](https://github.com/manufact-test/nomusic/releases/tag/untagged-16947d25533a812c3ce9)
- Draft Release ID: `475243043`; tag: `celikom-a1-owner-48310207363-2`.
- Assets: APK, `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`.

**Metadata naming discrepancy:** the GitHub Draft Release title says “BETA114”, but the actual APK asset filename, README, provenance source and SHA-256 identify **BETA115**. Do not rename the APK or treat it as BETA114. The draft is unpublished and is only a delivery envelope, not another app or installation.

The APK retains the previously verified persistent owner signer (SHA-256 `048d76e1c4447fa4f3ac976d2d6d5a0f8427c087fa665c4fca88ce5caa068f9bf` as recorded by the CI runtime). Fresh-install authorization is false; the intended mode is update-existing.

## 3. What BETA115 implements

BETA115 continues the owner-approved, competitor-led F_ckCensor-style experiment, independently implemented in CELIKOM:

1. Capture the exact TrackId from the real FileInfo request.
2. Obtain the fresh signed CELIKOM MP3 grant for that exact TrackId.
3. Observe the correlated successful Retrofit FileInfo response.
4. Rewrite the response DTO's audio URL, codec, marker key and bitrate.
5. Allow MP3 bytes through only for the Cipher instance initialized with the CELIKOM marker key.

Runtime boundary handling added/refined for BETA115:

- Hooks the declared constructors of the actual `retrofit2.Response` class and identifies the raw response and DTO from runtime arguments rather than assuming one fixed constructor ABI.
- Unwraps the returned Retrofit Call through its typed delegate to the actual OkHttpCall; its response parser and return-classloader provide additional response boundaries.
- Resolves the body getter first by `body()`, then by a unique structurally compatible DTO-returning getter if the name is obfuscated.
- Does not use a hard-coded TrackId allowlist. The exact numeric TrackId is checked by the CELIKOM server; when there is no eligible matching replacement, the original response is preserved.
- Waits up to three seconds for the already-running parallel signed-grant request on a background thread; it does not block the UI thread.

The old Child → Factory → native Exo/DataSource replacement route is disabled for this isolated BETA115 experiment. Do not re-enable or combine the old route by assumption.

Owner-facing test instructions are in `android/native-yandex-hooklab/device-host0-trial/README-RU.txt` at source commit `9816d011a96d50e5e4c74033c79a0b2e78080f9f`.

## 4. One existing HONOR 50 installation — mandatory constraints

Device: HONOR 50, Android 13. There is exactly one existing CELIKOM / Yandex Music test installation, already authorized with the owner's main account.

- Install BETA115 only as an update over that same installation (`UPDATE_EXISTING`).
- Do not uninstall the app, clear its data, sign out, re-authorize, or install a second Yandex Music copy.
- Do not treat the GitHub Draft Release as a second app or a separate Yandex installation.

Test song: `Как в 2010-м` (Восточный округ — Тотемы и Ямыч). Start it from the beginning and listen for 20–30 seconds.

## 5. Next action — wait for owner result and diagnostic

When the owner returns:

- Record whether the original track or CELIKOM's alternate audio was actually heard.
- If the alternate audio did not play, inspect the one TXT diagnostic exported from this same BETA115 installation. The owner sends that TXT directly in chat; **do not upload it to GitHub or commit it to the repository**.
- Diagnose the first actually failing boundary from the evidence in the TXT. Do not infer a failure from missing events without checking log truncation, PID, process and event scope.
- Compare that exact failing boundary with the corresponding F_ckCensor behavior and the live CELIKOM implementation; make the smallest justified correction and add a regression only after the diagnostic identifies the defect.
- Do not start a broad new audit, change architecture, or create another APK before the diagnostic is reviewed.

## 6. Required working rules

- Continue from the live branch; BETA115 source is `9816d011a96d50e5e4c74033c79a0b2e78080f9f`. The documentation handoff commit may advance the branch after this source commit.
- The owner already approved this FileInfo Response + marker-key Cipher experiment. Do not ask for the same permission again.
- Do not request a second Yandex account or a second app installation.
- Do not claim that hooks, CI, packaging, DTO mutation, or a green workflow prove audible replacement.
- Do not publish the Draft Release.
- Do not send minute-by-minute reports. While waiting, acknowledge the handoff and wait for the owner's diagnostic.

## 7. Required reading

1. `docs/android/NEXT-CHAT.md` — canonical current status and next action.
2. This file — `docs/android/A1-318-BETA115-FCK-FILEINFO-CIPHER-OWNER-TRIAL-20261209.md`.
3. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — execution contract, updated to BETA115.
4. `docs/android/A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md` — response-boundary research background.
5. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt` — exact BETA115 phone instructions.
6. `docs/android/A1-317-BETA114-CURRENT-STATE-20261209.md` — historical BETA114 handoff only; superseded by this A1-318 report.

BETA112–BETA114 reports remain historical evidence. The canonical current state is this A1-318 report plus `NEXT-CHAT.md`.
