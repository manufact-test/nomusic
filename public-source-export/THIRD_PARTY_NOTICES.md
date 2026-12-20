# Third-party notices and provenance

## LSPatch

- Project: https://github.com/JingMatrix/LSPatch
- Pinned source tag: `v1.2`, commit `0dc50f42503711b14f5e2bb217c2bdd6321ce5be`.
- Build tool used in the CELIKOM build chain: `lspatch-v1.2-487-release.jar`.
- Pinned JAR SHA-256: `d238fdc414d121b7fa454d8b4ccf420df3a8c97d563761861ff92bd9c5da2165`.
- License: GNU GPL version 3 (`LICENSES/GPL-3.0.txt`).
- The patching process embeds loader components in an Android APK. **Exact embedded-source and combined-work scope still require review.**

## libxposed API

- Project: https://github.com/libxposed/api
- Declared API dependency: `io.github.libxposed:api:102.0.0`.
- Dependency mode: `compileOnly`.
- License: Apache License 2.0 (`LICENSES/Apache-2.0.txt`).
- Other transitive dependencies and packaging notices remain to be verified.

## Competitor research and possible technique reference

The current CELIKOM FileInfo implementation names a competitor technique in comments; that is not proof of copied source. The precise repository, source commit, and any literal copying remain **unverified**.

- https://github.com/Hazzz895/FckCensor at `64ccdfc714d780bd1fc4497ff63427443c1b150a`: MIT; copyright (c) 2026 Haz; original license `LICENSES/MIT-Hazzz895-FckCensor.txt`.
- https://github.com/S4YN3X/F_ckCensor at `35b9fbda6dfd10b1f15e42d6dfd8bfe5e5431deb`: MIT; copyright (c) 2026 S4YN3X; original license `LICENSES/MIT-S4YN3X-F_ckCensor.txt`.

These MIT notices are preserved conservatively, **without representing either repository as proven copied code**.

## Original publisher application

The rebuilt APK contains parts of a third-party proprietary application. None of the GPL/MIT/Apache texts above provide permission to redistribute that application. Its rights and any separate notices must be addressed before public binary distribution.

Third-party copyright and author credits have not been anonymized.
