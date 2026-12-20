# CELIKOM — LSPatch / Vector source materials

**Review candidate only — not approved for public release.**

This directory is intentionally restricted to the GPLv3-licensed patch framework and necessary upstream source information. It is not a copy of the CELIKOM development repository or a complete CELIKOM client source tree.

## Included

- LSPatch v1.2-487 and Vector core: exact revisions in `UPSTREAM_SOURCES.md`.
- Complete license texts and attribution in `LICENSES/` and `THIRD_PARTY_NOTICES.md`.
- `tools/build-lspatch-source-bundle.sh`: obtains the pinned upstream tree, recursively includes nested source dependencies and original build materials, checks revisions, and creates a source archive.
- CELIKOM original documentation copyright and trademark notice.
- `SOURCE_MANIFEST.json`: explicit review status.

The upstream source archive is generated separately by the review workflow; **it is not contained in this Git directory**. The script and links alone are not a substitute for delivering the complete matching Corresponding Source to recipients when required by GPLv3.

## Excluded from this candidate

CELIKOM Android-module Java sources, generated sources and related build inputs are **not included in this narrow review candidate**. This is **not a legally approved exclusion**. Based on the actual embedded runtime loading and hook callbacks, the conservative GPL combined-work treatment requires them in a future complete source delivery unless a defensible independent-work determination or applicable additional permission is established. The review candidate **must not be published as a complete GPL disclosure**. Independent service infrastructure, credentials, signing keys, and unrelated development history are not part of this source candidate.

## Before distribution

Determine the actual GPL combined-work boundary, verify whether additional CELIKOM source or build/install scripts are required, complete all nested dependency license notices, provide the real matching source archive, and align the source with the released binary. The release gate stays **BLOCK** until those checks are done and the owner explicitly approves release.

© 2026 CELIKOM for original documentation. All third-party copyright and GPL rights are preserved.
