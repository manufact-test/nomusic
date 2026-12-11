# CURRENT HANDOFF — CELIKOM Android A1 / A1-384

Дата: 12.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Latest Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Latest CI/test source commit:** `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0`  
**Owner APK export workflow:** #1446, run `48880239268`, workflow HEAD `f994c59ca51294ad1c6ae6ebf40399815d8b2a2f`  
**Latest known documentation update before this handoff:** `2dc5bf7d61cfdf70c7ad16f539ab116ca09d0049`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Current result — APK is ready for owner testing

The A1-384 private owner-test APK was successfully exported and placed in a GitHub **draft release**. It is not published and is not a product release.

**Download / release page:**  
https://github.com/manufact-test/nomusic/releases/tag/untagged-237332141e8a6d1bf44d

Release tag: `celikom-a1-384-owner-test-48880239268-1`  
Release ID: `478874582`  
Workflow #1446: SUCCESS.  
The release has exactly five assets: APK, Russian README, runtime gate JSON, build provenance JSON and SHA256SUMS.

APK filename: `CELIKOM-A1-384-TRACK-IDENTITY-STOP-RESTORE-HONOR50-20261211.apk`  
Size: `71,954,412` bytes.  
SHA-256: `99424a08bf47007b59cc71742eab2dca681c044da9b426d87f8e51cbe629f743`  
Owner signer certificate SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

CI verified persistent owner signer, matching installed certificate and `UPDATE_EXISTING` mode. Fresh install is not authorized. Do not uninstall, clear data or log out.

## Honest CI interpretation

- A1 #170 module compile #426: PASS, run `48873498085`.
- Account/diagnostic UI isolated #94: PASS, run `48873237504`.
- Native renderer observer JVM regressions #810: PASS, run `48873237513`.
- x64 full private module compile #140: PASS, run `48873498498`, 24 steps.
- A1-384 owner-test #1446: SUCCESS, run `48880239268`; JVM issuer/proxy contract 19 steps PASS; ARM13 job completed and the explicit owner-test exception permitted APK export.
- ARM13 runtime gate remains **`NO_GO_MANUAL_OWNER_TEST`**, NOT PASS. The export exception must never be described as ARM13 acceptance.
- Bounded ARM13 report: 25 observations, `resumed_observations=0`; clone did not meet native-main 75-second stability gate. No fatal crash/uncaught exception was observed in the bounded report. CI did not test audio or the owner's account and did not touch the owner's phone.
- A1-384 #1444 failed because the ARM13 gate was NO_GO and the explicit manual owner-test export exception was not enabled in that run. #1446 is the explicit approved exception run.
- x64 full compile and owner-export pipeline passed their mandatory compile/DEX/source/signer/delivery checks. The native runtime NO_GO remains explicit.

## First actions in the next chat

1. Read this file and `docs/android/A1-384-IMPLEMENTATION-AND-OWNER-APK-STATUS-20261211.md`.
2. Read `docs/android/A1-384-HONOR50-OWNER-MANUAL-TEST-RU.txt` and the earlier A1-383/A1-380 handoff, plus operating rules and MAINLINE-1 map:
   - `docs/android/A1-383-CODE-FIRST-STOP-RESTORE-EXACT-IDENTITY-OWNER-APK-HANDOFF-20261211.md`
   - `docs/android/A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md`
   - `docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md`
   - `docs/android/A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md`
3. Refresh live branch HEAD and release status. Do not rebuild or rerun successful workflows without a concrete reason.
4. The owner now needs to install and test the supplied APK. Help interpret the actual result; if a specific failure is reported, fix that concrete code blocker in the existing A1-384 architecture. Do not start a new broad diagnostic cycle.

## Owner testing — unlimited

The README's five steps are only a short initial smoke-test, not a five-minute deadline or a one-song limit. The owner may test as many tracks and for as long as he wants: pause/resume, seeking, track changes, Stop, Restore, Start, background/foreground transitions and reconnection.

Do not ask for a new diagnostic file already reviewed. Do not change VPN/mobile network, backend, account, package identity, signer, installer lifecycle or frozen audio baseline. Do not install A1-378. No public release.

## Preserved implementation and architecture

- A1-384 implementation: `2cf8a29bf1f4732d482b2946fd99c5cbd586895e`.
- Metadata-revision grant invalidation: `0aa269009067a27b90c4fe7c43214830056f4edd`.
- Exact current snapshot revision for Start/Stop/Restore: `3768627767812a278d109e36bed2b25491ac5fec`.
- Delivery test filename assertion fix: `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0`.

Do not redesign MAINLINE-1 or change the frozen audio baseline `3be79da...`. The next milestone is owner-confirmed behavior on HONOR 50, not another document-only diagnostic cycle.
