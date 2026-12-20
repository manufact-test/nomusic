# Pinned upstream sources

The following source repositories are **external projects**, not CELIKOM-authored source.

| Component | Source revision | Status |
| --- | --- | --- |
| LSPatch | https://github.com/JingMatrix/LSPatch/tree/0dc50f42503711b14f5e2bb217c2bdd6321ce5be | GPLv3; matching source referenced, not bundled; includes nested `core` submodule |\n| Vector core | https://github.com/JingMatrix/Vector/tree/e00c5c5038bbcc14e0b382ab893301d6993e6989 | GPLv3; matching submodule version confirmed from real APK and LSPatch pinned tree |
| libxposed API | https://github.com/libxposed/api | Apache-2.0; precise dependency revision still to pin |
| FckCensor | https://github.com/Hazzz895/FckCensor/tree/64ccdfc714d780bd1fc4497ff63427443c1b150a | MIT; source-copy relationship unresolved |
| F_ckCensor | https://github.com/S4YN3X/F_ckCensor/tree/35b9fbda6dfd10b1f15e42d6dfd8bfe5e5431deb | MIT; source-copy relationship unresolved |

**Not a build recipe.** The current folder does not contain a complete reproducible source-to-APK build process, our module's corresponding source, publisher-origin rights, or a full matching source bundle. Pinned upstream URLs are evidence of provenance, not a blanket substitute for distribution obligations.

See the exact GPLv3 source distribution requirements at https://www.gnu.org/licenses/gpl-3.0.html#section6 .

### LSPatch core dependency snapshot

The pinned Vector revision has nine nested Git submodules (exact source revisions; licenses/packaging still to audit):

| Source path | Pinned commit |
| --- | --- |
| external/lsplant | `49d2e5641dfb222e24cd1fc0e9968a5a00496baa` |
| external/dobby | `05a09ac6807a6bb1726350e40ea4b127c1c79809` |
| external/fmt | `21d4cc15c8a2a3536aab5623258ba3b3dae573ce` |
| external/xz-embedded | `ae63ae3a36ed01724674e8f3d750dc47bf125410` |
| external/lsplt | `9df80d48ac9084d614c2c81a52614ed78a434a9d` |
| services/libxposed | `3318940876192e29cf6ab07637e899e22a87ebf0` |
| xposed/libxposed | `39cac0845771547c9c67a3e3ce255af110a54a0e` |
| external/apache/commons-lang | `e66ad3dd2e8538e24940d97179c960a60dd25495` |
| external/axml/manifest-editor | `c238e28f3a1a0275c38945aa4f646b065d3f5889` |

Exact commit pinning prevents silently replacing the underlying published core version. It does **not** substitute for checking each component's applicable license and retaining its notices.
