# CELIKOM Android — post-mobile GPL review and manual source-copy gate

**Status: DEFERRED — return to this document after the Android mobile version is fully working and accepted, and before any public release or distribution.**

This document preserves the current findings and the owner's chosen workflow. It is not a legal opinion, does not grant release clearance and does not decide whether any specific combination is a derivative or combined work.

## 1. Owner decision — no mirror, no second working repository

The current CELIKOM repository remains the single development source of truth.

The owner does **not** want:
- an automated mirror;
- continuous or bidirectional synchronization;
- two connected GitHub repositories;
- a second editable copy maintained during development.

When the mobile product is complete and the legal scope is settled, prepare a **static, versioned source copy** in a clearly named folder in the current repository. The owner will manually copy that folder into a separate GitHub repository.

This is a one-time/manual copy for the relevant release snapshot, not a mirror. For a later mobile release, prepare a new versioned snapshot from that release's exact commit.

No public repository is to be created and no source is to be published as part of this deferred task.

## 2. Findings already checked

### 2.1. F_ckCensor Android

Inspected public repository: [fcensor-data/F_ckCensorAndroid](https://github.com/fcensor-data/F_ckCensorAndroid)  
Inspected source revision: [`9125d098abd2a050e64e85f972a600ff22499184`](https://github.com/fcensor-data/F_ckCensorAndroid/commit/9125d098abd2a050e64e85f972a600ff22499184).

Verified in that repository:
- repository license is GNU GPL-3.0;
- its README says the Android wrapper includes LSPatch, also GPL-3.0;
- its Xposed module uses `compileOnly("de.robv.android.xposed:api:82")`;
- the module is loaded into the Yandex Music process.

This is a finding about the inspected competitor repository, not a conclusion about CELIKOM.

### 2.2. LSPatch

The inspected upstream [JingMatrix/LSPatch](https://github.com/JingMatrix/LSPatch) repository declares GPL-3.0. CELIKOM's current research tree contains pinned LSPatch-based lab workflows and experimental wrapper construction. The fact that those research files exist does **not** prove that the final consumer CELIKOM APK will contain or distribute LSPatch.

Before release, inspect the exact final APK and its complete dependency/component composition. Do not infer the shipping contents from the research folder alone.

### 2.3. CELIKOM's current native module

Inspected current files:
- `android/native-yandex-hooklab/app/build.gradle.kts`
- `android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/NativeHookEntry.java`
- `android/native-yandex-hooklab/app/src/main/resources/META-INF/xposed/module.prop`
- `android/native-yandex-hooklab/app/src/main/resources/META-INF/xposed/scope.list`.

Verified facts:
- CELIKOM's module declares `compileOnly("io.github.libxposed:api:102.0.0")`.
- The upstream LibXposed API repository declares Apache-2.0.
- The dependency is compile-only in the inspected module build.
- The module is scoped to `ru.yandex.music` and its entrypoint is `NativeHookEntry`.
- Debug and release currently set `ALLOW_SOURCE_MUTATION=false`.
- The inspected CELIKOM module does not declare a dependency on F_ckCensor or on its GPL module.

This establishes the declared API dependency and current source configuration only. It does not settle every question about in-process module/host relationships or the composition of a future APK.

### 2.4. No legal conclusion yet

The following questions remain open and must not be treated as settled:
- whether a distributed LSPatch runtime and patched Yandex host form a GPL-covered combined work under the exact planned distribution model;
- what complete Corresponding Source would be required for the exact shipped binary;
- whether CELIKOM's in-process Xposed module is a separate work or part of a combined work with any GPL component included in the shipped app;
- whether adopting or adapting behavior from F_ckCensor creates a derivative-work issue;
- which build scripts, generated files, installation information, notices and source files must be included in the corresponding source package;
- which CELIKOM components remain independent/proprietary based on the actual process and API boundaries.

The fact that an API is Apache-2.0 and compile-only does not answer all of these questions.

## 3. Required return point

Return to this document only after both conditions are met:

1. CELIKOM Android has a working replacement in the original Yandex player, confirmed by the owner on the real device.
2. The mobile release candidate and its exact APK/component manifest are frozen for review.

Then, **before any public release, store submission, customer delivery or other distribution**, perform the full license and distribution review. This is a mandatory release-preparation gate, not a task to perform during the current technical investigation.

The product acceptance must be real: the intended replacement is audible in the original Yandex player, and original fallback, Pause/Resume, seek and Next behavior remain correct. CI, static checks and producer-side reads alone do not satisfy this trigger.

## 4. Manual source-copy workflow to prepare later

After legal review identifies exactly what must be published:

1. Keep the current CELIKOM repository as the source of truth.
2. Freeze the exact mobile release commit and final APK hashes.
3. Identify every component actually distributed in that APK and classify its license.
4. Prepare a versioned folder, for example:
   `compliance-export/android/<release-version>/`.
5. Include the complete Corresponding Source required for the actual distributed GPL-covered components, plus the required license texts, copyright notices, source revision identifiers, build/install scripts and build instructions.
6. Include a manifest mapping each shipped component/APK hash to its exact source revision and license.
7. Exclude unrelated private CELIKOM code, secrets, credentials, production data and proprietary Yandex APK payloads unless a separately reviewed legal requirement says otherwise.
8. The owner manually copies the frozen folder into a separate GitHub repository. Do not configure a mirror, GitHub Actions sync, second remote or continuous synchronization.
9. For every later release that requires an updated source offer, prepare a fresh static copy tied to that release's exact source revision.

The export folder must contain the complete required source, not merely a convenient subset. Its final contents depend on the legal classification of the actual distributed components.

## 5. Questions for legal review

Bring the exact release APK, dependency inventory, build scripts and source tree to counsel and resolve:

- What GPL obligations apply to the actual final APK composition and distribution model?
- Is LSPatch present in the final distributed product? If yes, what exact Corresponding Source and installation/build information must accompany it?
- Is CELIKOM's LibXposed-based module separate from, or combined with, any GPL component in the shipped process?
- Does any planned F_ckCensor-inspired implementation create a derivative-work or other licensing issue?
- What must be included in the manual public source copy, and what can remain proprietary?
- Are the website, browser extension, backend, payment and admin systems outside the relevant GPL-covered work based on their actual technical boundaries?

## 6. Current instruction — leave as-is

Until the post-mobile review trigger is reached:
- do not create a mirror;
- do not create the separate public GitHub repository;
- do not publish a source export;
- do not change the current module solely to solve a hypothetical licensing issue;
- do not copy F_ckCensor GPL source into CELIKOM;
- continue the technical work under the existing A1 execution contract.

**Reminder:** after the mobile version is fully working and owner-accepted, reopen this exact document before release. Do not let the licensing/source-copy step disappear from the release checklist.
