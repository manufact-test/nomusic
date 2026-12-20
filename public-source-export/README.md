# CELIKOM — LSPatch / Vector Source

**Official CELIKOM Android — third-party patch framework source information**

This repository is designated by **CELIKOM**, the developer and distributor of the CELIKOM Android product, as the public location for source information, licenses and notices related to the **LSPatch / Vector** components used in CELIKOM Android. It is not a stand-alone product or an unrelated third-party repository.

**Authenticity and linkage:** once this repository is published, CELIKOM's official product website/download page must link directly to this repository as its open-source notices/source location. Release information must identify the corresponding CELIKOM Android version and the matching patch-framework source revision. Merely naming a GitHub account “CELIKOM” is not a substitute for that link.

**Third-party authorship:** [LSPatch](https://github.com/JingMatrix/LSPatch) and [Vector](https://github.com/JingMatrix/Vector) are independently developed open-source projects. CELIKOM uses these components; it does not claim to be their original developer, an official project fork, or endorsed by their maintainers.

**Scope:** this repository documents the patch framework only, not the complete CELIKOM Android product source. Whether the distributed combination requires additional Corresponding Source under GPLv3 is subject to a separate compliance review. Nothing here should be interpreted as declaring that review complete.

## Versions and source

- LSPatch **v1.2-487** — commit `0dc50f42503711b14f5e2bb217c2bdd6321ce5be`.
- Vector — commit `e00c5c5038bbcc14e0b382ab893301d6993e6989`.
- Nested dependency revisions are listed in [UPSTREAM_SOURCES.md](UPSTREAM_SOURCES.md).

The upstream source archive contains the original source code, build scripts, Git submodules, licenses and copyright notices. To prepare it, run from this directory:

```sh
bash tools/build-lspatch-source-bundle.sh ./source-archives
```

This generates `source-archives/lspatch-v1.2-487-upstream-source.tar.gz` and its SHA-256 checksum. Include the complete archive with the appropriate source distribution; source links and a fetch script alone are not necessarily sufficient.

## Licenses

LSPatch and Vector: GNU GPLv3. See [LICENSES/GPL-3.0.txt](LICENSES/GPL-3.0.txt), [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and [CELIKOM_RIGHTS_AND_BRAND_NOTICE.md](CELIKOM_RIGHTS_AND_BRAND_NOTICE.md). The full upstream archive retains the original notices for its dependencies.

## Licensing and compliance contact

CELIKOM respects the rights of open-source copyright holders and aims to address any good-faith licensing concerns promptly. For licensing questions or suspected non-compliance, please contact **celikom.music@proton.me**. We will review the concern and work cooperatively to resolve any confirmed issue.
