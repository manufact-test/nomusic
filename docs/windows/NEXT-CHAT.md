# ACTIVE CELIKOM Windows — 0.24.67 owner fixes (29 November 2026)

- Work branch: `fix/windows-02467-owner-regressions-20261129`; target main. Owner completed 0.24.66 feedback and authorized implementation. Do not merge product fixes until final moderation dependency confirmed by owner.
- 0.24.66 owner testing: (1) prefetch track presence, proposal and account/email/promo data in background; retain current-track/account scoped last valid data during refresh; no checking flash on reopen. (2) Successful proposal must persist across reopen/track switches; prevent duplicate/in-flight submissions; verify existing server contract, do not edit shared backend. (3) Compare previously accepted Windows fixes against current implementation; restore verified lost behavior with regression tests. (5) Suppress transient searching/stopped UI during track handoff; display accurate current metadata and playback state. (6) Pause/idle/resume lag, original and replacement tracks. (7) VPN on/off, simultaneous and subsequent Next/Previous, no stuck playback, blank metadata, old-track recovery or unnecessary reload.
- Owner diagnostics W54 0.24.66 UTC 10:57:44 and 11:01:24: local HTTP/resolve timeouts after pause; entitlement timeout suspends integration at 10:53:57 and 10:56:43; original no-grant can end as persistent SOURCE_FAILED; deferred recovery/reload after track transitions. VPN log: repeated route changes and stale request cancellations, disabled 10:59:51 to 11:00:06, engine starts earlier; fileinfo waits/errors 11:00:29–32 and 11:01:06–10. Root cause not yet proven. Preserve authorization and accepted audio behavior; test real recovery, not just hiding status.
- LAST TASK (4): another chat owns server/admin/extension moderation statuses. After other fixes, ASK OWNER whether backend is ready. Integrate actual shared pending upload/proposal contract into Windows main row and both dialogs, prefetch and block corresponding duplicates for all users. Do not invent API or change server; no product merge before this.
- Release: PR #113 exact owner artifact reuse; review live head and CI, merge separately when mergeable. Promote exact signed 0.24.66/13 (no rebuild) only through protected approval, verify HTTPS and local rollback bootstrap; then build 0.24.67/14 from main once, promote exact signed package, verify real owner OTA without playback interruption. Standalone EXE only if needed. No Android/extension changes, no security bypass. 
- Work progress: task list saved; implementation and verification pending.

---

# ACTIVE CELIKOM WINDOWS — 0.24.66 owner repair ready; real OTA pending (29 November 2026)

## Read first
- This is the only current handoff. Follow this active section; the older material below is historical reference only.
- Repository: `manufact-test/nomusic`.
- Branch: `main`.
- Main before doc-only PR #110: `ed1d285c35e5184dca5f430d53ec33591748acb2`; PR #110 merged as `bf8eb90fcc0dcaac31c25ab6d51b2aba6cd20b11`.

## Release state
- Public stable: **0.24.65 / sequence 12**, SHA-256 `25b06489537bfc501598324b7645319608e3f88b180938233b8ae2781eee9321`. W221 audit `46248961020` verified server-side signed promotion and exact public HTTPS feed/download receipts. Production run `46246961529` failed final GitHub API readback due DNS after approval write; second attempt stalled without job logs. Independent hosted verification skipped; do not retry already-published release.
- Owner tested real 0.24.64 → 0.24.65: diagnostics `2026-11-29T09:54:57Z` show `STABLE_UPDATE_SUPERVISOR_FAILED`, journal `ManualRecovery` (7), zero rollback attempts. Confirmed installed Supervisor size 144449730 bytes versus 50 MB limit in launcher, snapshot verification and helper self-check.
- PR #111 first increased cap; PR #112 superseded it and merged as `f44e07cc3f6239b4c66fb15e5a69492175406db4`. No guessed size ceiling for installed components; stream full signed SHA-256, retain exact file verification and separate compressed installer size bounds. Verified newer manual install may reseed a terminal older journal only with higher version and sequence, exact signed installer/all installed hashes and original key; preserve old encrypted journal/snapshot. Active transactions or same/older releases cannot reseed.
- PR #112 exact head `31ffd81848b06b22b7e516ae38956b9e6ddf0f7c`: Generic CI `46251716152`, Windows integration `46251716211`, live signed OTA reproduction `46251716123` all SUCCESS. Actual 0.24.64 signed package installed in CI and all four payload hashes verified; large-image regression includes >250 MB. This is not a real owner OTA or full real Supervisor handshake proof.
- **0.24.66 / sequence 13 owner-only candidate** built/signed successfully in `46252016181`; SHA-256 `47c3d88156dccabebeb73f663398eedb5e41c8feb8be2560fb0a52ec4541e014`. Source `f44e07cc3f6239b4c66fb15e5a69492175406db4`. [Owner artifact](https://github.com/manufact-test/nomusic/actions/runs/46252016181/artifacts/15305963212), transfer artifact `15306063155`. Expiry Nov 30 10:24 UTC. No production promotion occurred.
- Build trigger now `.github/release/windows-owner-build.json`, version/sequence config. Main merge starts owner-only signing/build automatically.
- PR #113 W223 OPEN, exact head `00f9e3bc794fa3a8ccbe991c487d031367af7610`: Generic CI `46252453710` and Windows integration `46252453712` SUCCESS. Reuses exact owner artifact via optional `reuse_owner_run_id`, verifies provenance/signature/bytes and retries read-only API requests. Review diff and merge after confirming live head; protected approval remains mandatory. Live promotion speed/reliability unproven.
- Owner delivery: extract only `0.24.66/CELIKOM-Windows-0.24.66.exe` from artifact `15305963212`; independently rehashed exact EXE (85161346 bytes), SHA-256 matches above. Give standalone EXE directly, never full technical artifact/nested ZIP. Keep signed manifests and transfer artifacts internal.

## Floki Runner Guard — installed and verified
- PRs #104, #106, #107, #108 and #109 are merged. Generic CI and Windows integration CI passed for the changes.
- The protected maintenance route was inspected, not bypassed:
  - SSH `authorized_keys` invokes `/usr/local/sbin/celikom-deploy-gateway`.
  - Its `maintenance` action invokes `sudo -n /usr/local/sbin/celikom-floki-maintenance run`.
  - The server validator requires an incoming payload beginning with the exact bytes `#!/bin/bash\n`, size 1–131072 bytes, and no NUL bytes. The workflow had emitted `#!/usr/bin/env bash`; PR #108 corrected the envelope and added a CI contract test.
  - The installer then exposed a second mismatch: Guard CLI defaults to read-only dry-run and supports `--apply`, but not `--dry-run`. PR #109 removed the unsupported flag and added CLI tests.
- Protected installation [run 46199485662](https://github.com/manufact-test/nomusic/actions/runs/46199485662): SUCCESS.
  - The partial permanent Guard file was reused only after checking regular-file type, root:root ownership, mode 600, single link and matching SHA-256 against the fresh source.
  - Dry-run returned `action=skip reason=new_job_not_windows`; no Runner restart occurred.
  - Guard service/timer were installed; the temporary intake directory was removed.
- Post-install read-only audit [W219](https://github.com/manufact-test/nomusic/actions/runs/46199564065): service result SUCCESS; timer `active/waiting/enabled`; both Runner services active with `NRestarts=0`.
- Actual scheduled timer tick verified by [W220](https://github.com/manufact-test/nomusic/actions/runs/46199714706), successful rerun:
  - Guard service last trigger advanced to 2026-11-28 23:05:23 UTC.
  - Guard service `Result=success`, `ExecMainStatus=0`.
  - Timer remained `active/waiting/enabled`; next run was scheduled for 23:07:23 UTC.
  - Both Runner services remained active, `NRestarts=0`; no Worker process was present.
- **Runner Guard is restored and its recurring timer has executed successfully.** It did not require a Runner restart.

## Next action — owner tests 0.24.66, then real OTA
- Owner is testing 0.24.66 manually and will provide concrete product fixes in next chat. Confirm installed version and handle those fixes narrowly. Old 0.24.64 cannot auto-repair its own 50 MB gate. No journal deletion, no security bypass.
- 0.24.66 needs its exact signed immutable manifest/installer publicly available to reseed the old journal and serve as future OTA base. After owner acceptance, promote the exact owner artifact through protected approval (PR #113 if verified); do not rebuild/sign an alternative package under 0.24.66.
- Once exact 0.24.66 is promoted, confirm signed immutable HTTPS package and successful local rollback bootstrap before promoting 0.24.67/14 with owner fixes (or version-only bump). Build from main, reuse exact artifact and protected approval, verify HTTPS, test real client OTA including no playback interruption, pending persistence and Supervisor success. No blind retries. Public 0.24.65 remains current until explicit approval. Avoid redundant builds/audits; report only actionable blockers and final deliverables.

## Hard constraints
- Android A1 and Browser Extension are out of scope.
- Do not change audio or VPN code without a reproduced issue.
- Do not publish or stage an unapproved package.
- Do not announce release completion before HTTPS signature/hash verification.
- Do not announce OTA completion before the owner's real in-app update succeeds.

