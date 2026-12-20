# CELIKOM Android source-release synchronization

**Only prepared in a separate draft branch, not yet integrated with production.**

The Android update workflow is currently being developed elsewhere. Do **not** edit the Android release workflows from this branch or merge during active work.

When the Android release pipeline is stable:

1. At build time, run `python3 compliance/android/source_audit.py --output "$RUNNER_TEMP/android-source-review.json"` on the **exact source commit used for the APK**.
2. Compare with the last actually published corresponding-source baseline, not just with the last commit. Until there is a real published baseline, all releases require manual source review.
3. Produce the required source bundle and compare each included source file with the exact source commit. Resolve all new license obligations introduced by dependencies.
4. Enforce `python3 compliance/android/source_audit.py --release-gate public-source-export` as a fail-closed **technical** pre-release check. Even PASS cannot replace legal/source-derivation review.
5. The public source revision, target Android versionCode, signature, APK SHA-256, license notices and source availability URL must be recorded together **before** the GitHub production approval. Source disclosure is not optional after binary release.
6. Only the owner manually copies reviewed files into a separate new public CELIKOM repository using a clean new Git history and account identity. Never push this private workspace or its entire history. The public identity check is a necessary privacy screen, not proof of untraceability.
7. Keep private-source and public-release source manifests, along with exact hashes, for future diffs. If no relevant source change occurred, record a verified no-change decision; otherwise refresh the release source bundle before distribution.

## Current blockers

- The final full Corresponding Source scope for embedded GPLv3 LSPatch plus the owned Android module is unresolved.
- The APK contains a third-party proprietary application: its redistribution rights are not established by open-source patch licenses.
- The candidate `public-source-export` is documentation/notices only. Its `release_gate` intentionally reads `BLOCK` and **must remain blocked**.
