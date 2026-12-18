# A1-433 — P0 owner-positive v67 exact runtime restoration (2026-12-18)

**SUPERSEDED / OWNER FAIL (18 Dec 2026):** signed v24025584 was installed on HONOR 50 and **did not restore CELIKOM substitution**. The earlier label below 'ready, phone unverified' was only a pre-test state and is obsolete. Do not reuse this as a positive audio baseline. [A1-434 failure evidence and actual v65 binary comparison](A1-434-24025584-OWNER-FAIL-AND-V65-FORENSIC-20261218.md). No Store publication.

## Why v83 was rejected

Owner installed `24025583`, saw a healthy UI/status for «Как в 2010 — Татем, Ямыч Восточный Округ» and confirmed **original audio, no CELIKOM substitution**. Private diagnostic `CELIKOM-A1-Diagnostics-1797609586765.txt` (2172 lines) MUST remain private, NOT committed to GitHub. Mainline complete session has `TAIL_DROPPED_EVENTS_0`.

- `MAINLINE_OWNER_EARLY_START=START_REQUESTED → ENABLED`: A1-432 startup timing change did run; it did NOT fix audio.
- Twice `RESOLVE APPROVED`, `SIGNED_GRANT VALIDATED`, `AUDIO_RANGE VALIDATED`: user/session/server/MP3 grant readiness are not the P0 defect.
- `AUDIO_FCK_RESPONSE_OBSERVATIONS NONE`, `AUDIO_FCK_FILEINFO_REPLACEMENT NONE`, `DTO_PATCH_0`, `CODEC_CONFIG AAC_NO_RECENT_CIPHER`, `AUDIO_STAGE_B_STATUS NOT_CONNECTED`: original AAC played, no accepted CELIKOM FileInfo patch on the actual source.
- `FILEINFO_BIND NO_MATCH` from lack of exact publisher track evidence, `CURRENT_SOURCE_NOT_ATTESTED` gate; UI catalogue `STATUS_ONLY` is **not** audio source proof.
- Do NOT repeat cache wipe; owner already did and it did not restore audio. Do not equate grants/UI green/CI success with an audible replacement.

## Error in prior rollback

An A1-429/A1-432 attempt restored **v66** (`be10fb04cb34b9a1d2ddef3569c7960f886e1a81`), not the **last owner-observed ordinary audible v67**. Explicit owner acceptance note in `A1-407-IMPLEMENTATION-STATUS-20261217.md`: v24025567 **P1 PASS** (one dialog, notification CTA, stable UI), *normal CELIKOM substitution audibly worked*, but Start/Stop of the already playing song **P0 FAIL**. Do not misrepresent v67 as successful Start/Stop.

## A1-433 exact recovery

- Recovery branch: `recovery/android-a1-433-last-owner-positive-v67-20261218`.
- Exact owner-positive build source: `0c853dac6f24f18ee9aded19f1fdd73a87f9db08` / signed owner APK v`24025567`.
- Three modified runtime files restored **byte-for-byte as Git blobs**:
  - `ExitCallsiteWitness.java` — `f09e5c06b560894035b886d532ae61b3981d6f29`
  - `NativeCelikomWebPanel.java` — `eeeb97014cb5c8b7337a6d05d094da09ffe93aee`
  - `NativeCelikomNotification.java` — `23ac4ace353c24a9726d8a4098851fcdc414063d`
- `GitHub compare_commits` between owner-positive `0c853dac` and recovery branch confirms **NO DIFFERENCES IN ANY APP RUNTIME SOURCE FILES OR THE PACKAGER `owner_2025_lspatch2_namespaced_clone_arm13.py`**. Only workflow/CI/export filename/docs differ. No new player hook, stop, seek, grant, cipher, decoder or network behavior in recovery module.
- New package `versionCode 24025584` over failed v83; **same package** `pro.celikom.yandex.nativeclonelab`, **same owner signer** SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Fresh install explicitly disabled, no uninstall, no data/cache clearing.
- `test_a1_433_owner_positive_v67_source.py` protects exact three blob hashes + original FileInfo hooks. A1-407 P1 tests and historical v67 regression were run (post-v67-only assertions for newer cosmetic labels are not run against v67). [Status/JVM suite #50334337593](https://github.com/manufact-test/nomusic/actions/runs/50334337593) **SUCCESS**. [Android module source-only compile #50333649667](https://github.com/manufact-test/nomusic/actions/runs/50333649667) **SUCCESS**.
- Signed private build second try: [Actions #50334615345](https://github.com/manufact-test/nomusic/actions/runs/50334615345), source commit `51d4b0a3bef9fc59f867aa81e554833859be14f2`. First build `#50333754439` compiled the Android module, then stopped at old test from v66 expecting label «Режим включён» in v67. That workflow gate was corrected **without touching runtime**. The second signed build **SUCCEEDED** and delivered one verified APK (see below).


## Signed APK 24025584 — verified delivery

- [GitHub Actions build #50334615345](https://github.com/manufact-test/nomusic/actions/runs/50334615345) **SUCCESS**, commit `51d4b0a3bef9fc59f867aa81e554833859be14f2`.
- Private artifact [#17243389556](https://github.com/manufact-test/nomusic/actions/runs/50334615345/artifacts/17243389556) name `celikom-a1-433-24025584-owner-positive-v67-recovery`, contains exactly one signed APK `CELIKOM-A1-433-24025584-RESTORE-OWNER-POSITIVE-V67-20261218.apk` (72,024,044 bytes).
- SHA256 `987b4ecf49d17270dee90337ca57f1a962285923102de588b420225dfc41a078`. Downloaded private ZIP and **independently verified SHA256SUMS for all three files**, copied APK unchanged to a user-facing `CELIKOM-A1-433-24025584.apk` file with matching hash.
- Build provenance confirms package `pro.celikom.yandex.nativeclonelab`, versionCode `24025584`, `owner_signer_verified=true`, cert `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `install_mode=UPDATE_EXISTING`, single APK, no release, no runtime emulator test.
- **No acoustic acceptance yet.** v67 source normal substitution previously owner-audible; v84 is a recreated package with new version code. Owner must listen with button untouched before declaring P0 fixed.

## Acceptance and unresolved constraints

Install signed v84 strictly over v83, no uninstall, no clear cache/data. **Listen to an approved song without Start/Stop.** Only audible CELIKOM audio is P0 PASS. If it remains original, ask for new owner diagnostic and compare actual publisher FileInfo/selected source path with v67, not a third blind rollback or stopwatch tweak. Existing v67 Start/Stop (same playing song changes without position reset) was already **OWNER FAIL** and stays open even if base audible substitution returns. Historic v67 UI includes pre-cleanup wording and warning banner: restoring it is an explicit temporary tradeoff for bit-identical acoustic recovery; do not silently change it in this attempt.
