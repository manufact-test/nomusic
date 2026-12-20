# CELIKOM Android — isolated R8 obfuscation experiment

Only in branch `experiment/android-r8-obfuscation-20261220`.

Goal: reduce readable Java/class names in the nested CELIKOM Xposed module while keeping both Xposed entry points and host ABI declarations compatible.

- **Default behavior unchanged**. This branch activates R8 only when `CELIKOM_A1_R8_OBFUSCATION_TRIAL=1` is set for the scoped Gradle module build.
- CI builds a baseline and an experimental module in the same runner, compares DEX content and `META-INF/xposed/java_init.list`, then discards both APK files. **No artifact upload, signing/release, public publication, GOLD or OTA integration.**
- `app/celikom-r8-trial.pro` lists narrow initial keep rules for hook entry points, restart Activity, and issuer ABI classes; refine only after build and device validation.
- A successful CI build is **not** enough to ship: user must independently test Stop/Start, restart, original playback, replacement playback, Login, all authorization flows, music switching, diagnostics and Android update center on HONOR 50 in an explicitly authorized test APK.
- Obfuscation raises the effort of reverse engineering. **It does not hide a module embedded in a downloadable APK**, and does not reduce a source disclosure obligation under an applicable open-source license.
- Keep own account passwords, signing keys, server credentials, private audio and databases out of the APK. Continue to rely on backend access controls for real IP protection.
