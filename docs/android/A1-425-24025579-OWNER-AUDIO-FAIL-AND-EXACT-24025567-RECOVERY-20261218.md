> **SUPERSEDED BY OWNER P0 FAIL (2026-12-18): A1-425 `24025580` was installed and CELIKOM substitution is STILL SILENT/ORIGINAL.** The exact 24025567 runtime module source did not restore audible CELIKOM in the new session. Owner attached private `CELIKOM-A1-Diagnostics-1797596471566.txt` (237857 B; SHA256 `5a7cf6f62f0ec8a659d6bacd68351812191cceefb0096f4056a9bfa996900570`). 2 FileInfo requests / 4 Retrofit response observations / `REQUEST_TRACKID_UNSEEN` / `NO_CURRENT_SOURCE` / late approved grants / `DTO_PATCH_0` / `ALT_EXO_OPEN_0` / deferred arm rejected. Full latest diagnostic and next implementation task: [A1-426](A1-426-24025580-OWNER-FAIL-EXACT-BASELINE-AND-ROOT-CAUSE-PLAN-20261218.md). The historical statement below **'No owner acoustic result yet' is outdated**. Never repeat the exact v67 source recovery as if untested.

# A1-425 — 24025579 HONOR 50 owner audio FAIL; exact known-audible 24025567 isolation

**2026-12-18 / P0 AUDIO FAIL on owner-installed 24025579.** User confirmed no CELIKOM substitution, exactly as with preceding 24025574–78. User requires normal sound BEFORE any Start/Stop work. No new Source/DataSource/ExoPlayer/Cipher/PCM/renderer or forced restart, seek, queue, app data wipe.

## New private owner diagnostic — NEVER commit raw content

`CELIKOM-A1-Diagnostics-1797595137495.txt`: 2183 lines, SHA256 `828b22c8b24e6b631ed2a42f451d7fb62eb19d4bfd9d58b5e670b601c8ac0302`, owner build `V24025579`. Private TXT supplied through current conversation; not copied to public GitHub.

- `MAINLINE_OWNER_AUTO_START: ENABLED` BEFORE Stop; then explicit Stop/Start returned `ENABLED`. Existing signed owner backend approved multiple resolve requests and validated audio ranges. UI state and grant prefetch do NOT establish actual replacement audio.
- **Critical difference from some previous sessions:** `AUDIO_FCK_RESPONSE_HOOK REGISTERED` but ZERO actual Retrofit FileInfo response observations in this captured session; `AUDIO_FCK_FILEINFO_REPLACEMENT NONE`, `MAINLINE_AUDIT_CORE DTO_PATCH_0_MARKER_INIT_0`; no actual original FileInfoApi request/Callback witness. `A1_424_EXACT_CALLBACK` did NOT execute. Hence the A1-424 retrofit Callback workaround **could not possibly restore audio in this owner session**.
- `AUDIO_FCK_RETROFIT_CALL_HOOKS NOT_REGISTERED`, `AUDIO_FCK_OKHTTP_CALL_FACTORY_HOOK NOT_REGISTERED`, `AUDIO_FCK_RESPONSE_BODY_HOOK NOT_REGISTERED`; the v79 callback observer has no actual lifecycle to bind. `ALT_EXO_OPEN=0`, `ALT_EXO_READ=0`, `AUDIO_STAGE_B_STATUS NOT_CONNECTED`; do not infer alternate bytes without selected-source evidence.
- Original Exo Source/Period and player events occurred; audible original playback exists. At first open `CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED` / `CURRENT_SOURCE_NOT_ATTESTED`, but these are original evidence guards, not authorization to weaken or force a Source setter. Exact current status identity proof is missing; separately rendered status was `STATUS_ONLY`.
- After Stop/Start a backend prefetch is REPLAYED but no genuine FileInfo response is observed; no proof of newly selected audio.
- This log rebuts treating the A1-424 callback hook as a sound repair and is insufficient to identify a modified normal audio byte route. Do NOT repeat A1-417–424 callback/2-arg patch-only changes.

## Original borrowed patch search

Relevant public projects: `Desai0/ChromaSync-Mobile` (standalone Android patcher + module), `S4YN3X/F_ckCensor` (Android patcher), `Hazzz895/FckCensor` (desktop/extension). A prior third-party binary `ChromaSync-Clone-3.0.1.apk` and embedded `app.mywave.injector.apk` were references in November; **Important subsequent discovery:** a Library filename record exists for `ChromaSync-Clone-3.0.1.apk`, created 2026-11-10; direct raw-byte materialization FAILED because the previous Project library backing is not authorized/available. Thus its byte contents/embedded module remain UNINSPECTED; never imply that no archived APK exists. Its exact bytes are not inside current owner package. Do NOT silently embed an unverified external module or require uninstall/account wipe, as standalone patchers have incompatible signatures/storage. Current v79 APK contains exactly `assets/lspatch/origin.apk` and our module `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`; no original ChromaSync/FckCensor module. This is not a claim that the remembered patch never existed.

## One isolated controlled restoration

Exact owner-audible 24025567 source: `ecfd55ba08dd5496d0bcc580c540270433104a66`; user heard CELIKOM before pressing Stop on that build, but button-driven mid-song acoustic change was NOT working.

Isolation branch: `recovery/android-a1-425-24025580-audio-baseline-20261218`, created directly from exact known-audible source `ecfd55ba...`. Verified GitHub compare against original 67: **zero files changed inside `exit-callsite-witness-module/`**, only CI output name/version and signed owner private build workflow/gate plus one owner first-listen TXT. This is intentional: no new audio theory, no new callback, no original player mutations, no production deployment or main experimental rollback. Version 24025580 must be signed with the same cert as installed 24025579, package `pro.celikom.yandex.nativeclonelab`, UPDATE_EXISTING only. CI compile/sign alone does not establish sound.

First HONOR 50 check: playback of an earlier owner-verified approved CELIKOM song **before clicking Stop/Start**, then natural next eligible song. If original audio remains, P0 stays FAIL, original patch is NOT fixed even by source rollback. Do not proceed to P1 until owner hears normal CELIKOM. Buttons in this recovery branch retain 24025567's limitation: they do not reliably switch the already-open audio.

**No false acoustic PASS. Do not leak owner's diagnostic.**

## Verified private 24025580 APK — NOT phone-sound verified

- Exact isolated source/CI commit `f496dd2e3113edc2e658fdd07d651ccd13fbcfec`, branch `recovery/android-a1-425-24025580-audio-baseline-20261218` created from owner-audible `ecfd55...` with **zero runtime module source edits** (direct GitHub compare).
- Private owner signed Actions [run #50291639366](https://github.com/manufact-test/nomusic/actions/runs/50291639366): both validation and build-and-deliver **SUCCESS**. Single [artifact #17225325140](https://github.com/manufact-test/nomusic/actions/runs/50291639366/artifacts/17225325140).
- Filename `CELIKOM-A1-425-24025580-RESTORED-24025567-AUDIO-HONOR50-20261218.apk`; exact APK size **72,024,044 bytes**, SHA256 `efde7dd9591793272fa64a4a13f2e3c227605b64964e7a069c92efbbf5f94d37`, independently extracted and matched against private artifact `BUILD-PROVENANCE.json` and SHA256SUMS.
- versionCode `24025580`, package `pro.celikom.yandex.nativeclonelab`, signer/installed SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `apksigner` **PASS**, UPDATE_EXISTING only.
- Compared actual APK contents against 24025579: the original `assets/lspatch/origin.apk` is **byte-identical** (SHA256 `1d0527a1b63e4d6eab7671258ec42a87e6e36b53e2c1f352c25a5b6f8ffb1b56`) and original `loader.dex` byte-identical (SHA256 `16f544f449bb75e3147886314a5c3f66b0ef7da53e1e07715efbcbd77bbb70ac`). Only the own embedded `pro.celikom.a1exitwitness.apk` module returned to the old known-audible source version.
- **No owner acoustic result on 24025580 yet.** The baseline was last owner-audible in 24025567, but a new session may still fail; if so, P0 remains OPEN. P1 mid-song seamless Stop/Start is not implemented. Private raw diagnostics are not published.
