# Exact pinned upstream source revisions

| Component | Repository | Source revision | Licensing |
| --- | --- | --- | --- |
| LSPatch v1.2-487 | https://github.com/JingMatrix/LSPatch | `0dc50f42503711b14f5e2bb217c2bdd6321ce5be` | GPLv3 |
| Vector core | https://github.com/JingMatrix/Vector | `e00c5c5038bbcc14e0b382ab893301d6993e6989` | GPLv3 |

LSPatch contains Vector as a Git submodule. Vector contains the following pinned nested Git submodules:

| Vector path | Pinned commit |
| --- | --- |
| `external/lsplant` | `49d2e5641dfb222e24cd1fc0e9968a5a00496baa` |
| `external/dobby` | `05a09ac6807a6bb1726350e40ea4b127c1c79809` |
| `external/fmt` | `21d4cc15c8a2a3536aab5623258ba3b3dae573ce` |
| `external/xz-embedded` | `ae63ae3a36ed01724674e8f3d750dc47bf125410` |
| `external/lsplt` | `9df80d48ac9084d614c2c81a52614ed78a434a9d` |
| `services/libxposed` | `3318940876192e29cf6ab07637e899e22a87ebf0` |
| `xposed/libxposed` | `39cac0845771547c9c67a3e3ce255af110a54a0e` |
| `external/apache/commons-lang` | `e66ad3dd2e8538e24940d97179c960a60dd25495` |
| `external/axml/manifest-editor` | `c238e28f3a1a0275c38945aa4f646b065d3f5889` |

For the pinned complete upstream source archive and original build files, run:

```sh
bash tools/build-lspatch-source-bundle.sh ./source-archives
```

The generated `lspatch-v1.2-487-upstream-source.tar.gz` must be included in the eventual appropriate source delivery, or complete equivalent access must be offered as required by GPLv3. **Pointers and scripts by themselves are not a completed source delivery.** The current review folder is deliberately not release-approved.
