# CELIKOM Android — scope audit of actual owned build

Snapshot checked: owner-accepted Android source commit `912db04859785b414d94b40e32ced8d468d28e3a` (24025620); separate updater 24025621 is not declared an accepted public release.

## Confirmed source locations (not a list of files required by law)

- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/`: 55 tracked Java files in the exact source snapshot, including the CELIKOM playback module, response DTO logic, status UI and diagnostics. **Not all are necessarily compiled or legally covered.**
- `android/native-yandex-hooklab/app/src/main/java/`: 28 tracked Java sources used as shared hooklab sources; packaging explicitly excludes some legacy experimental classes.
- `android/native-yandex-hooklab/authorized-integration/src/`: 5 tracked Java source files; Gradle build includes a limited list and excludes retained #170 experiments.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/build.gradle.kts`: dependency declarations and sourceSet; `compileOnly("io.github.libxposed:api:102.0.0")`.
- `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py` and `ci/owner_2025_lspatch2_resigned_native_arm13.py`: exact owner APK wrapping pipeline and LSPatch JAR invocation. `clone_lspatch_loader_zero.py` fixes upstream download URL/hash.
- Source wrapper uses the publisher application as an input and produces a package containing embedded LSPatch loader/module plus host application parts. This is a material licensing and redistribution risk separate from CELIKOM's own source license.

## Classification for source-disclosure review

| Category | Initial assessment | Next evidence |
| --- | --- | --- |
| LSPatch embedded loader | Confirmed GPL-3.0 covered component | Match extracted binary members and pinned source tree; account for bundled dependencies |
| CELIKOM Android hook module | Potential combined-work scope, **not determined** | License boundary analysis and actual packaged code inventory |
| Owned build scripts | May be part of Corresponding Source | Identify scripts needed to generate/install/modify final binary |
| Competitor technique | Independent Java code is claimed; attribution needed if code actually copied | Compare exact historical source files, commits and code provenance |
| Server, website, payments, catalog | Not automatically in Android GPL source scope | Review whether any shared/linked code is distributed with APK |
| Original vendor app | Separate proprietary rights, high-priority risk | Obtain permission/basis for redistribution or change distribution architecture |
| Other runtime and build dependencies | Unverified until byte-level APK audit | Generate third-party SBOM with source, SPDX and notices |

## Minimum evidence needed before a public source release

1. Hash-confirmed owner-signed APK and DEX/native assets inventory, including upstream component identification and license metadata.
2. Actual corresponding-source list for covered combined work, not just documentation and URLs; include appropriate build/install scripts.
3. No unauthorized publisher binaries or private credentials in public source distribution.
4. Version-specific source manifest and matching binary SHA-256; source offered per applicable GPL requirements.
5. Controlled export with legitimate third-party notices preserved and separate clean Git history.

**Status: not yet approved for public release.** This audit creates no new APK or public release.
