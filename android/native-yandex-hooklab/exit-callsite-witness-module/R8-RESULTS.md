# CELIKOM — test-only R8 result (20 December 2026)

- GitHub Actions run: https://github.com/manufact-test/nomusic/actions/runs/50670217138
- Branch: `experiment/android-r8-obfuscation-20261220`
- **Baseline module:** 1,652,494 bytes, 3 DEX files, 768 class definitions; 1,251 descriptive name occurrences by static heuristic.
- **R8 trial module:** 1,316,975 bytes, 1 DEX file, 673 class definitions; 626 descriptive name occurrences.
- **Difference:** about **20.3% smaller**, **50.0% fewer occurrences of descriptive CELIKOM names**, 95 fewer class definitions.
- Both builds succeeded, entry resource and three required Xposed/runtime entry class descriptors survived; strengthened source check also covers the 3 host ABI class descriptors.
- The CI-only baseline is **not the accepted production APK**: one ephemeral `PrivateMediaItemSessionProducerTarget` stub was generated in the ephemeral test workspace because the real class requires private, pinned signed publisher inputs. **No production APK is created or published by this workflow.**
- The improvements are static; **no HONOR 50 device/audio/login/Stop/Start/OTA test** has happened. The work must not be merged into main or used to release a signed binary without an explicitly approved separate device test.
- R8 does not encrypt Java strings, prevent extraction of DEX, or remove any source-disclosure obligations arising from a GPL-covered combined work. It only raises reverse-engineering cost.

## Decision

Keep `CELIKOM_A1_R8_OBFUSCATION_TRIAL` default OFF. The next safe step is a separate, owner-requested signed **test** APK after review of fixed class names and entry/resource validation; production GOLD remains untouched.

Do not upload the experimental module or outer APK as a public artifact, and do not send signing keys to CI logs.
