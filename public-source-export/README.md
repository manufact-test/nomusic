# CELIKOM — LSPatch / Vector Source

Source materials for the LSPatch / Vector patch framework used by CELIKOM.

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
