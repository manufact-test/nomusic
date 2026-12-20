# CELIKOM — Android source disclosures

**PREPARATION ONLY · NOT READY FOR PUBLIC RELEASE**

This folder is a review candidate, **not** the complete Corresponding Source for a distributed Android APK. Do not copy it to a public repository and claim GPL compliance until the missing source, licensing scope and upstream application redistribution rights are resolved.

## Contents

- `LICENSES/`: verbatim GPLv3 and Apache-2.0 license texts for applicable upstream projects.
- `THIRD_PARTY_NOTICES.md`: attribution and exact upstream provenance.
- `CELIKOM_RIGHTS_AND_BRAND_NOTICE.md`: CELIKOM original authorship, protected brand and independent proprietary assets; no restriction on GPL-covered code.
- `UPSTREAM_SOURCES.md`: pinned upstream source links; pointers are not a replacement for a complete deliverable.
- `SOURCE_MANIFEST.json`: explicit release status and remaining blockers.

This folder deliberately has **no proprietary host APK, credentials, server business logic, or previous Git history**.

The review tree now includes **83 Java source files present in the shipped module**, 6 compile-only interface declarations, 4 module manifest/resources, initial independent Gradle build inputs and the **35-script local dependency closure** of the eight ephemeral generated Java classes. It excludes five uncompiled historical Java experiments. The eight generated output files are not included as source, and the original signed-input generation and wrapping steps are not yet independently proven reproducible. Therefore **this is NOT yet the complete Corresponding Source**.

The downloadable review archive (prepared by GitHub Actions) additionally includes the pinned upstream LSPatch/Vector source tree and nested dependencies. The GitHub folder only contains the upstream source archive generator, not the upstream tarball itself.

## Release rule

The matching source must be available to recipients as required by the applicable license **when** the corresponding binary is distributed. A clean public repository alone does not grant third-party redistribution rights or guarantee legal compliance.

© 2026 CELIKOM for original content in this documentation. Third-party rights remain with their respective authors.

## Privacy and scope

The export contains no development Git history, distributor personal name, company address, signing material, account credentials, payment code, server code, music catalog or original proprietary APK. Third-party author notices are preserved as required.

**Do not treat this draft as a complete GPL disclosure.** The Java and generator files are staged for review; generated inputs, build reproducibility and exact source-to-binary mapping must be verified before an actual release.
