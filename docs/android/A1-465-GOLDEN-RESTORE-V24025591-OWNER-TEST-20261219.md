# A1-465 — restore exact working GOLDEN source after v24025590 owner audio failure

Date: 2026-12-19.

> **OWNER TEST UPDATE, 2026-12-19:** v24025591 signed GOLDEN-source recovery is **NOT a stable functional restoration**. HONOR 50 owner confirms intermittent/no playback, including silence on first song and some subsequent songs; others play. Investigate audio baseline before Stop/Start. Exact diagnostics saved to personal Library `/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797683671748.txt` (SHA256 `02849c9cb3a33f5fed07f5fe82091b352e60b823af3c381ed51e5ff056130e22`). See [A1-466 detailed handoff](A1-466-GOLDEN-24025591-HONOR50-INTERMITTENT-PLAYBACK-20261219.md). The CI BUILD PASS and exact-source parity remain true; **earlier "owner audio untested" is superseded by owner FAIL**.

## Owner failure being recovered

Private A1-464 v24025590 initial ON sounded ORIGINAL instead of CELIKOM. HONOR 50
bounded diagnostics showed `MAINLINE_OWNER_AUTO_START;ENABLED`,
`AUDIO_FCK_FILEINFO_REPLACEMENT;NONE`, `DTO_PATCH_0`,
`AUDIO_STAGE_B_STATUS;CELIKOM_REPLACEMENT;NOT_CONNECTED`. Signed
grants were resolved, but no actual substitution was installed.
Stop/Start requested a helper launch twice; two OTHER_CLONE Java crash exit events
were also present. Thus A1-464 is **OWNER FAIL** and must not be merged.

See [A1-465 source diagnostic report](https://github.com/manufact-test/nomusic/blob/experiment/android-a1-trampoline-feasibility-20261219/docs/android/A1-465-HONOR50-24025590-OWNER-FAIL-NO-SUBSTITUTION-20261219.md).

## Recovery result: BUILD PASS, OWNER AUDIO UNTESTED

- Independent recovery-only branch `experiment/android-a1-465-golden-restore-update-20261219` was created exactly at immutable GOLDEN `09d8a1e3c445b060bcab94e392a094c506823627`.
- Branch diff relative to GOLDEN is **one new GitHub Actions workflow only**. All of `android/native-yandex-hooklab`, including native/audio module source, is byte-identical to GOLDEN. CI emitted `A1_465_GOLDEN_ANDROID_SOURCE_BIT_IDENTICAL`.
- Signing/publishing workflow [run 50486440459](https://github.com/manufact-test/nomusic/actions/runs/50486440459) **SUCCESS** (both jobs).
- APK `CELIKOM-A1-465-24025591-GOLDEN-RESTORE-UPDATE.apk`, 72,028,140 bytes,
  SHA256 `f99313a57f44689646d2921e50a897a23a2a41ae64a392cf190cbb539354b7c0`.
- GitHub artifact `celikom-a1-465-24025591-golden-restore-private`, ID `17308933996`.
  Archive SHA256 `79bc4328118e1ccc85bab8b814cb72180b16333b93254bda95214803178f6c21`.
- Android clone package `pro.celikom.yandex.nativeclonelab`, versionCode
  **24025591** > failed v24025590, `UPDATE_EXISTING` required. **Persistent same
  signer certificate** SHA256
  `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`,
  signer verified in CI. Original signed publisher input and embedded
  LSPatch module retained.
- Downloaded archive: 4 ZIP entries, all CRC valid. APK ZIP CRC valid. Exactly
  one top-level host `classes.dex` (NO added A1-464 trampoline `classes2.dex`);
  single embedded LSPatch module. **No 24025590 process helper/shadow-mode code
  included**, because source is GOLDEN.
- **Not tested by HONOR 50 yet; DO NOT mark restored audible CELIKOM until owner verifies.**
  Build CI is structural only; no Yandex Android runtime was verified in CI.

## Owner instructions

Install v24025591 **over existing v24025590**, never uninstall / clear data.
If the phone offers an uninstall/fresh-install instead of update, cancel.
On a historically verified eligible CELIKOM song, check that CELIKOM is audible
at the start, BEFORE pressing Stop or Start. If baseline audio works, do NOT
alter its control plane; keep A1-464 as rejected experiment. Do not claim
P0 Stop/Start implemented in v24025591 (GOLDEN is a recovery baseline).

GOLDEN `integration/android-a1-main-app-fixes-20261219` and
`recovery/android-a1-v24025588-golden-source-20261219` left unchanged.
