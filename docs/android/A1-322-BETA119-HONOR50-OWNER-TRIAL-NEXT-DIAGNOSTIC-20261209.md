# A1-322 — BETA119 HONOR 50 owner trial and next diagnostic handoff

Date: 2026-12-09
Repository: manufact-test/nomusic
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
BETA119 code/build source commit: 743a5c1132b2f3bdfbd5a7f837398456eaf733c6
BETA119 implementation commits are listed in section 2.

## 1. Current owner-test state

BETA119 has been built and delivered for the single existing CELIKOM / Yandex Music installation on HONOR 50 (Android 13). The owner has not yet supplied the BETA119 diagnostic in this handoff. **Do not assume BETA119 succeeded or failed acoustically.** The next chat must read this handoff and wait for the new diagnostic TXT.

The previous BETA117 diagnostic, `CELIKOM-A1-Diagnostics-1796828422019.txt`, has already been received and analyzed in [A1-320](A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md). Do not ask the owner to resend it. It is historical evidence for the BETA117 failure, not a substitute for the pending BETA119 diagnostic.

## 2. What BETA119 changes

BETA119 targets a concrete timing gap: the exact original TCA creator can be observed before the authenticated owner-prefetch callback is bound or before CELIKOM owner activation completes. In that case the creator key can be recorded but the first prefetch call cannot be dispatched.

The independent CELIKOM implementation now:
- retains exact, non-conflicted creator keys in the existing bounded weak wrapper-birth ledger;
- after the owner activation callback reports `enabled`, calls `STAGE_B_AUDIO.prefetchRecentCreatorKeys()`;
- replays at most the eight most recent eligible exact creator keys, only when they were created inside the TCA creator-owner scope, are not conflicted, still have a live wrapper reference and are no older than 120 seconds;
- deduplicates keys in memory and calls the existing authenticated FileInfo grant prefetch callback;
- records privacy-safe finite outcomes for direct creator prefetch, missing callback, replayed/empty replay, request-side prefetch, resolve/validation, cache completion, response cache hit/miss and pending wait outcomes.

The existing FileInfoGrantCache and Retrofit Response → DTO patch path remain the downstream chain. BETA119 does **not** prove that the exact response TrackId receives a completed grant, that the DTO is rewritten, that Cipher marker-key initialization occurs, or that alternate audio is audible. No new audio architecture was added.

Relevant implementation history:
- `14446d1fc57eab82ea5ab67b9d761cff194ef323` — retain/replay recent exact TCA creator keys after owner activation; direct creator callback outcome markers.
- `428a6d0701d580532103f823a2b42c5047199469` — separate FileInfo resolve, validation, cache completion and response lookup outcomes.
- `e2d031600637f4a6540ba048adc773f750dfcec0` — invoke creator-key replay after owner activation; mark real FileInfo request-side prefetch.
- `d0f5a2be250e11bec45d66833dfdfc275347bc7a` — focused regression for replay after activation and rejection outside exact TCA creator scope.
- `743a5c1132b2f3bdfbd5a7f837398456eaf733c6` — BETA119 owner APK export workflow and final source/build marker.

The previous BETA117 change was a semantic no-op and must not be repeated. BETA119 is a distinct change: replay of retained creator keys after owner activation, plus FileInfo grant-path outcome markers.

## 3. Verified BETA119 build and delivery

- GitHub Actions run: [48349007647, attempt 2 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48349007647).
- Source commit: `743a5c1132b2f3bdfbd5a7f837398456eaf733c6`.
- JVM issuer/proxy contract job `148469986160`: SUCCESS.
- Native ARM13 job `148469985143`: SUCCESS.
- The fresh Android 13 ARM64 + ARMv7 guest boot passed.
- The no-suppression publisher-first ARM13 75-second CI test passed.
- Owner delivery step passed and produced the BETA119 APK.
- These CI results verify build, packaging and the disposable CI runtime gate only. They are **not acoustic proof** on the owner's HONOR 50.

APK:
- File: `CELIKOM-A1-BETA119-FCK-FILEINFO-PREFETCH-REPLAY-HONOR50-20261209.apk`
- Size: 71,847,916 bytes.
- SHA-256: `004ffac51e73254d1921b4991e8f1974369815c7bb85e9b633f7b35b0ce8f5`
- [Direct APK download](https://github.com/manufact-test/nomusic/releases/download/untagged-ef5d37a66e9c303d908b/CELIKOM-A1-BETA119-FCK-FILEINFO-PREFETCH-REPLAY-HONOR50-20261209.apk)
- [Unpublished GitHub Draft Release](https://github.com/manufact-test/nomusic/releases/tag/untagged-ef5d37a66e9c303d908b)
- Draft Release ID: `475514673`.
- The Draft Release must remain unpublished.

Owner instructions are in [android/native-yandex-hooklab/device-host0-trial/README-RU.txt](../../android/native-yandex-hooklab/device-host0-trial/README-RU.txt).

## 4. What the next chat must do

**Do not change code, start another speculative attempt or build another APK before receiving the BETA119 diagnostic.**

1. Read [NEXT-CHAT.md](NEXT-CHAT.md), this report, [A1-320](A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md), [A1-299](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md), [A1-312](A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md), [A1-310](A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md), and the BETA119 README.
2. Confirm live branch HEAD before any later code work. The BETA119 code/build source commit is `743a5c1132b2f3bdfbd5a7f837398456eaf733c6`; subsequent commits may update documentation only. Do not reset or roll back.
3. Wait for the owner to send the new BETA119 TXT diagnostic. Do not ask for the already analyzed BETA117 TXT again.
4. Once the BETA119 TXT arrives, read it fully and identify the first failing boundary using the new finite markers:
   - Was an exact creator observed?
   - Was the prefetch callback missing at creator time?
   - Did owner activation trigger replay, and how many eligible keys were replayed?
   - Did request-side prefetch start, join a pending request, hit cache or reject the key?
   - Did CELIKOM resolve approve/not-find/reject/error?
   - Did grant parsing, signed-grant validation and Range validation pass?
   - Did FileInfoGrantCache accept completion?
   - At the matching Retrofit Response, was there a cache hit, pending wait, timeout, main-thread no-wait or cache miss?
   - Was the FileInfo DTO actually patched?
5. Keep facts separate from hypotheses. Use only the first proven failing boundary to select the next narrow action. If one or two targeted attempts do not establish the cause, compare that exact mechanism with F_ckCensor using A1-310/A1-312 and independently implement only the missing behavior.
6. Only after a real DTO patch is observed should the downstream Cipher marker-key path be evaluated. Only audible alternate audio on HONOR 50 proves success.

First message for the next chat: [A1-323 — BETA119 wait-for-diagnostic prompt](A1-323-FIRST-MESSAGE-FOR-NEXT-CHAT-BETA119-WAIT-DIAGNOSTIC-20261209.md).

## 5. Hard invariants

- One existing CELIKOM / Yandex Music installation on HONOR 50 (Android 13), `UPDATE_EXISTING` only.
- No second Yandex Music installation, no uninstall, no app-data clear, no sign-out and no re-authorization.
- Keep the BETA119 Draft Release unpublished.
- Do not call green CI, hook registration, creator replay, grant resolution, cache completion, DTO patch or Cipher hook registration acoustic proof.
- Do not reset the branch, discard work or restart the project.
- Do not revive the old Child → Factory → DataSource route for this isolated experiment.
- Do not copy GPL source, binaries, obfuscated identifiers or signing material from F_ckCensor.
- Do not invent a new architecture or make random edits for another APK.
- Preserve publisher authorization/error semantics and ORIGINAL fallback. No synthetic HTTP success or unrelated SQLite/cache/SQL mutation.
- Never log raw TrackIds, signed URLs, tokens, account data or audio payload.

**Immediate status: BETA119 delivered; awaiting the owner's BETA119 diagnostic. Next chat must study the handoff and wait.**
