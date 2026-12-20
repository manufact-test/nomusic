# CELIKOM Android — source disclosure scope

**Not ready for publication as a complete source release.**

## Upstream GPL-covered source to prepare

The accepted APK contains `LSPatch v1.2-487` loader and native libraries. The corresponding source has a pinned `JingMatrix/LSPatch` commit `0dc50f42503711b14f5e2bb217c2bdd6321ce5be`, including its `core` submodule `JingMatrix/Vector` commit `e00c5c5038bbcc14e0b382ab893301d6993e6989`. Include applicable nested dependency sources/notices and necessary build scripts. Copies or properly maintained equivalent access to the matching complete source must be provided at distribution time.

## CELIKOM module

The CELIKOM module is built separately and embedded as an Xposed APK inside the LSPatch-wrapped host. **Whether the resulting combination requires publication of the CELIKOM module under GPLv3 remains legally unresolved.** A separate archive entry or copyright notice does not resolve that scope.

For the conservative combined-work option, this review directory now stages **83 compiled Java source files (plus source resources)** and the **35 Python files needed by eight generated Java class producers**. Five uncompiled experiments were excluded. The exported Java and generated tools still require a reproducible build against external pinned inputs; do not claim that they alone satisfy the GPL requirement for all Corresponding Source.

You cannot lawfully omit the FileInfo/replacement logic or substitute nonfunctional stubs for a covered GPL combined work; a source disclosure must give the preferred editable form of the real covered code.

## Independent proprietary parts

Server API, account database, audio catalog, credentials, signing keys and website normally remain separate and confidential. This is not a blanket exception for any code actually shipped as part of a GPL-covered work.

## Third-party original application

The binary currently contains a proprietary host application. The open-source patch licenses do not authorize redistributing it. This requires a separate legal basis or distribution redesign.

Do not remove the incomplete-source warning, change `release_gate` from `BLOCK`, or upload this candidate as evidence of full GPL compliance until these questions are resolved.
