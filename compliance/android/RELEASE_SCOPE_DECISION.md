# CELIKOM Android source disclosure decision — evidence-based draft

Date: 2026-12-20. Based on exact signed Android APK **24025620** (owner-accepted SHA-256 `aefec8953c449bbc8d1d61b55bb31e903b7e03bf856fc147915daf744781d1ee`).

**Not legal advice / not a release authorization. No covered source may be withheld simply to avoid open-source obligations.**

## What should be open (subject to exact combined-work legal determination)

1. **Confirmed GPLv3 component:** the matching JingMatrix/LSPatch `v1.2-487` Corresponding Source for the embedded loader, native `liblspatch.so` and their required build/install inputs. This includes the pinned **Vector core** submodule at `e00c5c5038bbcc14e0b382ab893301d6993e6989` plus relevant submodules and notices, not just `LICENSE`.
2. **If integrated as one GPL-covered program:** the CELIKOM Android hook module (all actual compiled CELIKOM source necessary to generate the integrated APK, not just selected FileInfo snippets), its bridge/interface definitions and necessary build scripts. Keep third-party notices and proper modification notices.
3. **If a truly separate independent work is established:** module licensing may be treated separately. This is a legal boundary decision, **not proved** by putting one compiled module APK inside `assets/lspatch/modules`. Independent IPC/API design can reduce coupling in future but cannot retroactively exempt already-distributed combined code.
4. MIT source/notice only if copied from the original competitor repository. Identical ideas/techniques alone do not automatically create a copyright source-release obligation; keep attribution for actual copied material. Apache-2.0 notices for packaged code/dependencies as applicable.
5. The corresponding source must match **each distributed** APK and be available to its recipients per GPLv3 section 6. A convenient remote link to some upstream revision is not automatically sufficient for modifications and CELIKOM's integrated build.

## What ordinarily may stay closed (unless independently copied/combined)

- Server-side CELIKOM API, music library, database, authentication and account implementation, backend license/payment/referral logic.
- Website source, hosting infrastructure, administrator tools, server secrets and signing keys.
- Separately produced Windows application and browser extension, **subject to their own independent dependency audits**.
- Internal tests and CI unrelated to generating/installing/modifying covered GPLv3 components (but build/install scripts required for Corresponding Source cannot be omitted merely because they run in CI).

## The trade-off

If the actual Android hook module is within GPLv3's combined-work scope, its source must be available on compliant terms. **A complete compliant source release can enable others to reproduce/change the covered client component.** The server code and signing keys need not be disclosed merely because GPL code is used; a third party would still lack CELIKOM's backend and production trust credentials.

It is not possible to promise both full source-code confidentiality for a covered combined module and full GPLv3 compliance for that same distributed code. Commercial alternatives: separate the GPL component and the proprietary service through a legally meaningful boundary, obtain a different license/permission from rightsholders, or replace the GPL component. Any architectural change needs separate Android testing; do not touch working audio here.

## Separate vendor application blocker

Actual APK bundles a proprietary Yandex Music original. GPLv3 permission for LSPatch does not grant rights to the embedded proprietary host, and it may create incompatibilities in a combined distribution. Do not ignore or mark this resolved because no contact is planned. Seek legal review, an authorized distribution model or redesign before claiming overall legality.

## Export and release gating

The `public-source-export` directory presently includes **notices and source pointers only**; its manifest must stay `BLOCK`. Do not merge this draft during the Android update release without coordination. Real Android release integration should compare exact source commits, APK SHA-256 and full corresponding-source bundles; owner manually approves/publicly transfers to a clean CELIKOM repo.

Source references: https://www.gnu.org/licenses/gpl-3.0.html (esp. definitions and §6); https://github.com/JingMatrix/LSPatch/tree/0dc50f42503711b14f5e2bb217c2bdd6321ce5be ; https://github.com/JingMatrix/Vector/tree/e00c5c5038bbcc14e0b382ab893301d6993e6989 .
