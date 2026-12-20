# CELIKOM — minimum Android module build inputs

**Source review, not approved for distribution.** The source snapshot is tracked internally and is deliberately not identified here by the development repository commit. Binary reference: CELIKOM Android versionCode `24025620`, SHA-256 `aefec8953c449bbc8d1d61b55bb31e903b7e03bf856fc147915daf744781d1ee`.

## Inputs

- Java 17, Android SDK 35, Gradle 8.11.1, Android Gradle Plugin 8.9.2.
- `src/celikom-module/app/src/main/java`: 83 matched regular Java source files present in the embedded module DEX (no historical experiments).
- `src/celikom-module/app/src/main/resources/META-INF/xposed`: Xposed entry, scope and module property files.
- `src/celikom-module/signed120abi`: six *compile-only* shape declarations, **not** vendor source.
- `src/celikom-module/ci/a1_own_mode0_classfile_abi.py`: a deterministic rewrite of OWN Java-compiled class method names, necessary for the exact referenced ABI.

## Build command after generated inputs are supplied

```sh
gradle -p src/celikom-module :app:assembleDebug --no-daemon
```

**Unresolved input:** the shipped DEX additionally includes generated `Private*` module classes whose Java source is constructed in the original build process from pinned vendor signed inputs. Those generator scripts and their dependency closure have not yet been reviewed or ported into this minimal standalone source tree. No substitute dummy Java sources were inserted. Therefore **the present module source tree may not compile or reproduce the shipped module**. Do not claim GPLv3 Corresponding Source completion. An audit must trace those generated inputs and any required packaging scripts before publication.

LSPatch v1.2-487, its Vector core and recursively pinned nested sources are in the separate upstream tarball prepared by `tools/build-lspatch-source-bundle.sh`. The external original-app APK is NOT included; GPL licensing of LSPatch does not permit redistributing that third-party binary.

The original signing key, customer data, audio library, backend/payments code, source Git history, internal debugging branches and unrelated scripts are deliberately excluded as separate/non-required assets.
