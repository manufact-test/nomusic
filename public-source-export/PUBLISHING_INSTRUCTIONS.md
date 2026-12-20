# Publishing checklist — CELIKOM Android sources

**STOP: this candidate is incomplete. Do not publish it as GPL compliance evidence yet.**

After complete matching sources, license review, source-to-APK comparison and original-app redistribution-rights review:

1. Publish **only the reviewed export contents** in a new CELIKOM public repository. Do not clone/push the development repository or carry its `.git` history.
2. Before the new first commit, configure the Git author's name and email for the intended CELIKOM public identity. Existing public repository names and old author metadata must not be copied.
3. Keep the upstream project authors, copyrights and license notices intact. Privacy does not permit removing third-party legal notices.
4. Match the exact public source revision to the accepted Android versionCode, signature, APK SHA-256 and build procedure. Record any release-to-release changes.
5. Put a clear corresponding-source download link beside the matching Android binary download. Keep it available for the time required by the license.
6. On every subsequent Android release, rerun the source inventory; if covered source changes, update the public source **before or together with** binary publication. Do not silently skip changes.
7. Actual public transfer is manual and requires owner review. No automatic public git push.

The `SOURCE_MANIFEST.json` in this candidate still says `release_gate: BLOCK`, as it should.

## Preparing the LSPatch upstream source archive

On a trusted local machine with Git and tar, run:

```bash
bash public-source-export/tools/build-lspatch-source-bundle.sh ./source-archives
```

This downloads the pinned upstream LSPatch repository, recursively fetches its pinned Vector core and dependencies, checks the exact commits, and produces an upstream source tarball with its SHA256. The script does **not** export CELIKOM proprietary code, does not contact the CELIKOM server, and never publishes to GitHub. All actual source rights, build prerequisites, downstream license notices and source-to-binary completeness still need review; a tarball alone is not final compliance.
