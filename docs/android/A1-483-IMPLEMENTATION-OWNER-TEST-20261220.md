# A1-483 — implementation and owner acceptance, 20.12.2026

## Source and invariant

Accepted audio A1-482 v24025608, source `4b1a06825256d4b7e2e295021b95e5e1d175d768` (branch work/android-a1-483-status-runtime-cover-20261220 created at exact source). P0 Stop/Start OWNER ACCEPTED and FROZEN. Preserve 17 audio classes, nine GOLDEN, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. One A1-483 v24025609 UPDATE_EXISTING only; no uninstall, data clearing, cache wiping, audio experiments or Yandex modifications.

## Root cause (confirmed in source)

Own outer clone manifest actually declares `android.app.Activity` with `android:process=":celikom_restart"`. The LSPatch-loaded `ExitCallsiteWitness.installOwnFrameworkRestartHelperHook()` intercepts its onCreate. This real runtime hook still instantiated white TextView with `Перезапуск CELIKOM…`, whereas the newer green `CelikomRestartTrampolineActivity` in host classes2.dex is **not the manifest component**. This fully explains presence of the new code and absence of `BRANDED_RESTART_COVER_SHOWN` in owner TXT. Do not edit the unused Activity or restartOnce as a supposed fix.

A1-483 patches **only** real framework helper's visual block to dark CELIKOM cover (STOP original / START CELIKOM) and changes only the OWN manifest activity's Android light theme to dark. Adds `A1483_COVER_RENDER_ENTER` / `BRANDED_RESTART_COVER_SHOWN` / `A1483_COVER_RENDER_FAILED` after real onCreate ack. The active mode transition verification, nonce, main PID kill, launcher and 300/600/1400 ms are unchanged; exact-byte regression contract is mandatory. System-level splash may still briefly show on an OEM; not owner-tested yet.

For per-track UI, A1-480 native `versionLabel` pipeline was restored with independent clear availability mapping: APPROVED available, NONE/PENDING unavailable, CHECKING temporary, UNKNOWN error. NativeWindowSongPresence, exact publisher status, JS renderer and canSuggestWindow, protected Green Duplicate cards and submit/admin/rights gates are untouched. A1-482 screenshots with old status were captured before 24025608 first launch; a current-device test is still necessary, rather than pretending that screenshot proves the new code is broken.

## Static and integration verification

Required CI: A1-483 frozen-source contract, old host-manifest/own DEX tests, Java gradle assembly, embedded JS DOM (A/B/A 12 switches, rights, pending/approved, unknown/logged-out), Java HTTP↔JS catalogue fixture, authorization and admin tests, owned XAPK signer and version guard, host classes2.dex manifest, provenance and exact 1-APK artifact.

## HONOR 50 owner test only after certified CI artifact

1. **Update existing:** install v24025609 over v24025608. If Android asks to delete installed app, **REFUSE**. Check accounts/saved music preserved.
2. **Approved:** open one known approved track (e.g. «Как в 2010»). Status below song `Версия песни CELIKOM доступна`, NOT audio source uncertainty or moderation. Both Upload/Suggest open green existing-version cards, without submission.
3. **None / pending:** known none shows `Версия песни CELIKOM недоступна` and available legitimate upload/proposal; after successful upload status becomes unavailable (pending), both buttons open green moderation cards but submit stays blocked. Unknown/checking disable unsafe actions. Verify A/B/A queue and My Wave.
4. **Restart cover:** Stop→Start→Stop once with known song. Expected dark branded OWN screen and appropriate text, returned Yandex on same established pause/restart behavior. Diagnostics show A1483_COVER_RENDER_ENTER followed by BRANDED_RESTART_COVER_SHOWN, or explicit failure if OEM blocks UI.
5. Save **two diagnostics TXT** (one current-song transitions, one after Stop/Start) + one screenshot/video of real cover. Audio remains mandatory spot-check, although STOP/START P0 is frozen.

**Before phone acceptance:** native runtime UI/cover NOT TESTED; audible mode after new APK NOT TESTED. GitHub CI PASS proves building and code invariants, not physical phone behavior.

**Rollback:** revert only A1-483 changes to accepted A1-482 source, then build *higher* owner-signed versionCode with same package/cert and UPDATE_EXISTING. Never downgrade/uninstall or delete data/cache.

## Single owner-private signed build request

Validated branch-only source/contract tests succeeded on GitHub Actions run 50549722087 (validation job success; build job skipped without release tag). The next exact source commit requests ONE signed v24025609 package through the A1-483 build-only gate. Any final artifact must be checked against BUILD-PROVENANCE.json; this note is not a claim that the APK or HONOR 50 checks succeeded.

## CI release result — A1-483 v24025609

One signed private owner UPDATE_EXISTING APK successfully built by run [50549840110](https://github.com/manufact-test/nomusic/actions/runs/50549840110), artifact [17334856987](https://github.com/manufact-test/nomusic/actions/runs/50549840110/artifacts/17334856987). Both CI jobs SUCCESS, compiled Java/JS/HTTP tests SUCCESS, packaged actual framework hook DEX markers SUCCESS. Exact APK source SHA `1a13046846ac17565fcec9ba0bcad87d50a1de76`; APK `CELIKOM-A1-483-24025609-STATUS-RUNTIME-COVER.apk`; SHA256 `4c0679c1e58bfc249a1c026aa295e3b07e6a8e90448492eac699b1c5e8e687dc`, 72 081 446 bytes; owner cert SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. ZIP with exactly one APK, provenance, SHA256SUMS and README independently checked. Source baseline and audio protected unchanged. **HONOR 50 owner native UI/audio tests still PENDING**; do not claim phone GO before reports.
