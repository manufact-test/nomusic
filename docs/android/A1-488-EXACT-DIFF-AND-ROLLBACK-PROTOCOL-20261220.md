# A1-488 — mandatory exact diff, immutable evidence and surgical rollback protocol
Date: 2026-12-20. Research branch only. NO APK or production code change is authorized by this protocol.

## Absolute baseline and scope
- Sole owner-accepted GOLDEN: A1-487 versionCode **24025613**, exact commit `f54cb32711ae50d95a9e7706f433f9d68b318bf5`; branch `golden/android-a1-v24025613-a1-487-owner-accepted-20261220`.
- Never change, force-push, reset, or build experiments directly on GOLDEN. The research branch `investigate/android-a1-488-false-none-root-cause-20261220` started at this exact commit.
- Research note: `docs/android/A1-488-ROOT-CAUSE-RESEARCH-20261220.md`.
- This exact protocol filename was **missing at the GOLDEN commit** (verified GitHub 404). It is therefore newly created in the research branch; do NOT claim it pre-existed in GOLDEN.
- Immutable audio, FileInfo/Cipher, decoder, cache, restart, Stop/Start, helper, owner signer, Yandex original player, package and user data. The source change allowlist is **not yet approved**. Any change to frozen paths must fail before building.

## Per-candidate evidence: HARD REQUIREMENTS — no omissions or truncations
Before **each** new candidate APK, prepare a GitHub-versioned A1-488 candidate record with:
1. Exact versionCode, immutable candidate source SHA (40 hex), full GOLDEN base SHA, branch, expected owner signer/package, full HEAD/tree SHA and every intermediate commit.
2. Enumerate **ALL changed paths**, added/deleted/renamed/submodules, including Java/PHP/SQL/tests/workflows/manifest/packer/version metadata/docs. For every path record status, old/new Git blob SHAs, file SHA-256 (for existing/new files where applicable), and exact previous/new code. No blanket “status changed” summary.
3. Full, untruncated `git diff --binary --full-index --find-renames f54cb32711ae50d95a9e7706f433f9d68b318bf5 <candidate-source-SHA>` including deleted/added files, metadata, mode changes, generated files if tracked. Store a lossless patch within the GitHub-controlled evidence (versioned audit attachment in repository or GitHub Actions artifact with independently recorded SHA-256). A GitHub compare view is useful **but not sufficient** if output is truncated. Record `git diff --name-status` and `git diff --raw` separately and check file-set equality.
4. Capture exact old/new source **for every edit**, preferably link immutable GitHub blob/full-index diff and file lines, plus patch SHA-256. A diff that elides unchanged context is allowed only if both complete old and new blobs are immutable and retrievable; otherwise store complete content copies in private GitHub evidence. Never publish credentials, owner diagnostics or signing key in evidence.
5. For **each changed path** record a targeted surgical restoration command, expected restored blob SHA, and rerun requirements. E.g. on a **fresh non-GOLDEN recovery branch** from the candidate: `git restore --source=f54cb32711ae50d95a9e7706f433f9d68b318bf5 -- path/to/file` for pre-existing baseline file; for an A1-488 newly added path, `git rm -- path/to/new-file`. Confirm restored `git hash-object path/to/file` equals GOLDEN blob SHA. Do not mix generic reset/rollback across unrelated components.
6. Include a protected-files inventory, their exact baseline and candidate Git blobs; compare every audio, helper, manifest, native XAPK input, gradle signer/package wiring and restart file. Explicit allowlist + denylist checks must fail closed on unexpected files.
7. For every test: command, commit tested, CI workflow run/job, PASS/FAIL/SKIP, expected/observed data and failures. CI cannot prove audio or phone acceptance. Record reproducible full integration and race tests, fast A-B-A stale callbacks, proposal/upload dedupe, canonical edition, rewards and My Wave.
8. Build provenance of **the same immutable source SHA**: single APK artifact, SHA-256, bytes, versionCode, package, signer certificate SHA-256, build run, artifact ID, update-existing-only, no fresh install/uninstall/clear-data/downgrade. User acceptance on HONOR 50 after delivery remains separate PENDING/ACCEPTED/REJECTED field.
9. Append a detailed version-specific entry to `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`; never delete/rewrite previous acceptance. Explicitly classify A1-487 as the ONLY GOLDEN until owner says otherwise.

## Mandatory pre-build validation: implementation is PENDING (build BLOCKED)
A1-488 cannot launch even a private test APK until an actual executable CI **pre-build completeness gate** exists and passes. Do NOT equate this specification with an implemented gate.

The gate must read a machine-verifiable per-candidate evidence manifest and compute directly from the source commit:
- Assert `merge-base <candidate-SHA> f54cb32711ae50d95a9e7706f433f9d68b318bf5` equals `f54cb32711ae50d95a9e7706f433f9d68b318bf5`; otherwise HALT.
- Assert pinned GOLDEN branch still points to `f54cb32711ae50d95a9e7706f433f9d68b318bf5`; otherwise HALT.
- Get full tree old/new plus changes from Git objects (no GitHub preview truncation); verify diff path set, blob SHA set, modes, patch hash and evidence-file references match exactly, with no undocumented paths or silent generated change.
- Assert each changed-path **restoration recipe** reproduces the exact original blob, individually, without touching unrelated paths. On isolated temporary Git worktree only; no modification to GOLDEN or the developer's checkout.
- Verify protected-path byte identity and that all code edit paths are inside a separately reviewed minimal allowlist; deny source-patch changes to FileInfo/Cipher/source setter/decoder/audio/StartStop/restart/cache/owner Yandex/owner signer.
- Assert the *same* candidate source SHA is used by tests/build; ensure metadata/doc-only later commits cannot masquerade as tested source.
- Validate a JSON machine-readable manifest against schema: candidate version, base/candidate SHAs, every changed path's old/new blob+SHA256, full patch SHA256 and storage location, restore strategy, test/provenance results. Reject placeholder, omitted or ellipsis values.
- Require explicit tests for approved existing, real missing My Wave, different editions, metadata UNKNOWN, stale owner/revision, concurrent POST, moderation/reward credit uniqueness. Missing required test = HALT.
- Print clear `A1_488_DIFF_EVIDENCE_COMPLETE_PASS` only after all hard checks pass; any missing record must end with nonzero exit status `NO_GO`.

## Candidate rollback without losing later unrelated changes
- **Never** `git reset --hard`, `git checkout` or `git push --force` GOLDEN.
- On a fresh recovery branch from rejected candidate, restore **only named changed paths or hunks** from `f54cb32711ae50d95a9e7706f433f9d68b318bf5` with a separate audited commit. When more recent valid edits touch the same file, restore exact hunks via `git apply -R --check <A1-488-specific-patch>` then `git apply -R`, verify blob or content against intended hunk; if conflicts, manually restore exact before/after lines from both immutable blobs and write a reviewable diff. Never replace the whole shared file if it would discard unrelated changes.
- For restored scope, verify original baseline hashes, full targeted before→after diff, protected blobs and focused + regression tests.
- A rejected APK is not automatically downgraded on phone: maintain same package and owner signer, increment versionCode for a restoration update only after owner authorizes a new APK. A1-487 retains GOLDEN label regardless of candidate.
- Publish rollback patch/evidence/commit within GitHub and append ledger outcome; do not claim phone restoration without actual HONOR 50 test.

## Current A1-488 checkpoint (before remediation)
- Research-only docs; no status/server source changes, no tests/CI build gates implemented, no signed APK built, no production DB queried.
- Architectural cause documented, per-track identity/cross-alias evidence still missing. Owner acceptance remains exclusively A1-487.
