# CELIKOM Android 24025620 — binary exposure and hardening review

Read-only verification against the actual owner-accepted signed distribution artifact (APK SHA-256 `aefec8953c449bbc8d1d61b55bb31e903b7e03bf856fc147915daf744781d1ee`).

## Fact: two different APKs

- Customer-downloadable **outer CELIKOM APK**: **72,089,638 bytes**, signed by CELIKOM. It contains the patch loader, original publisher APK, a CELIKOM module APK and native libraries.
- Nested **CELIKOM Xposed module APK** at `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`: **1,657,270 bytes**, SHA-256 `cbb3a7412bb677dd6b3071599ed18b9fe8fc6e3e0dbaa94be1a192aae132d99b`. This is not a standalone substitute for the outer app and would not run the product independently. However **anyone with the customer APK can extract the exact module APK**.
- Its three DEX files contain many readable `pro.celikom.a1exitwitness.*` classes, e.g. `CelikoFileInfoResponsePatcher`, `CelikomModeBootstrapLease`, etc.; there are hundreds of descriptive class names in `classes3.dex`. This is a bytecode reverse-engineering risk independent of source disclosure.
- The accepted snapshot Gradle build declares `buildTypes { getByName("debug") { isMinifyEnabled = false } }`. Thus debug builds explicitly disable R8 minification. **Do not assume the release is obfuscated without separately verifying the shipped build variant.** The observed descriptive DEX names show weak name hiding in the shipped module.

## Recommendation

1. **Do not publish the separate module APK or its Java source in the public source-export folder unless legally required**. The module bytecode already ships inside the full customer APK, so extra publication brings no product functionality benefit.
2. Keep GPL-covered LSPatch/Vector source and required notices accurate and complete. The unresolved combined-work legal boundary **cannot be bypassed** by labeling a module proprietary, removing build scripts, hiding Java files, obfuscating, or distributing an incomplete source zip.
3. For product security, schedule a **separate, owner-approved non-GOLD Android test** of R8 shrinking/obfuscation and debug-metadata reduction. Android Xposed reflective lookups, manifest entry points, serialization and JNI may require precise keep rules. Do not silently enable minification on the working GOLD candidate.
4. Keep server secrets, private signing keys, customer lists, database, entitlement rules and back-end code out of APKs and exported code; enforce account/subscription checks on the server. An APK remains available for reverse engineering even without open-source disclosure.
5. Protect CELIKOM intellectual property through backend boundaries, branding/trademark and licensing of genuinely independent modules; do not make unsupported promises that obfuscation prevents copying.
6. Only decide a proprietary license for the embedded Android module once the GPL combined-work scope is assessed. A proprietary notice **cannot override** GPL obligations for any covered combined work.

## Decision status

- Nested executable module is **confirmed extractable** by any app recipient.
- Its full source has **not** been published by this compliance work.
- Separate module source under proprietary license remains a viable **conditional** option, not a confirmed license exception.
- No changes to Android binaries, debug/release settings, existing signatures, OTA or working audio were made in this audit.
