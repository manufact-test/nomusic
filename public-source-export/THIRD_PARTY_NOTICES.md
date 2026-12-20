# Third-party copyright and license notices

The exact, unmodified upstream source archives retain original copyright and license notices. Preserve those files in the delivered source archive.

## Top-level GPL components

| Component | Pinned source commit | License |
| --- | --- | --- |
| [JingMatrix/LSPatch](https://github.com/JingMatrix/LSPatch) v1.2-487 | `0dc50f42503711b14f5e2bb217c2bdd6321ce5be` | GPLv3 |
| [JingMatrix/Vector](https://github.com/JingMatrix/Vector) core | `e00c5c5038bbcc14e0b382ab893301d6993e6989` | GPLv3 |

Full GPLv3 text: `LICENSES/GPL-3.0.txt`.

## Exact pinned nested Vector components

| Upstream module | License identified from pinned source | License/notice location in source archive |
| --- | --- | --- |
| LSPlant | LGPLv3 | `core/external/lsplant/LICENSE` |
| Dobby | Apache-2.0 | `core/external/dobby/LICENSE` |
| fmt | MIT | `core/external/fmt/LICENSE` |
| xz-embedded | permissive ISC-style | `core/external/xz-embedded/COPYING` |
| LSPlt | LGPLv3 | `core/external/lsplt/LICENSE` |
| libxposed/service | Apache-2.0 | `core/services/libxposed/LICENSE` |
| libxposed/api | Apache-2.0 | `core/xposed/libxposed/LICENSE` |
| Apache Commons Lang | Apache-2.0 | `core/external/apache/commons-lang/LICENSE.txt` and `NOTICE.txt` |
| ManifestEditor | Apache-2.0 statement in README | `core/external/axml/manifest-editor/README.md` |

### Recursively included LSPlant submodules

The recursive source archive additionally retains these pinned third-party materials:

| Module | License | Original notice retained in archive |
| --- | --- | --- |
| doxygen-awesome-css | MIT | `core/external/lsplant/docs/doxygen-awesome-css/LICENSE` |
| DexBuilder | LGPLv3 | `core/external/lsplant/lsplant/src/main/jni/external/dex_builder/LICENSE` |
| parallel-hashmap | Apache-2.0 | `core/external/lsplant/lsplant/src/main/jni/external/dex_builder/external/parallel_hashmap/LICENSE` |

Exact commit pins are specified in `UPSTREAM_SOURCES.md`. Original third-party license texts, additional notices and copyright statements remain within the corresponding pinned source tree. This short index does not replace them. The Apache-2.0 text is also supplied in `LICENSES/Apache-2.0.txt`.

**Review only.** Transitive license completeness, required build/install materials and the GPL combined-work scope still require final review before an approved Corresponding Source delivery.
