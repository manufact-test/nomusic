## Superseding release status — 2 December 2026

W202's 0.24.78 release was publicly promoted, but the owner then confirmed that replacement playback was broken. W203 corrected the transient Yandex loading/current-entity identity regression. The W203 hotfix **0.24.79 / P-256 sequence 26** is now publicly promoted and HTTPS-verified in [workflow #59](https://github.com/manufact-test/nomusic/actions/runs/46876004077). Do not treat 0.24.78 as playback-accepted. The remaining acceptance is owner-PC OTA 0.24.78 → 0.24.79 and audible replacement confirmation. See [W203](W203-0.24.79-TRANSIENT-CURRENT-IDENTITY-20261202.md) and current [NEXT-CHAT](NEXT-CHAT.md).

# W202 — CELIKOM Windows 0.24.78: current-track/prefetch isolation and expired-source recovery (2 Dec 2026)

**Status:** handoff only. This save changes documentation only; no Windows source code, version, signed artifact, or customer release has been changed.

**Owner authorization for this batch:** implement directly on `main`, without a feature branch or pull request. After targeted tests and required CI pass, build the next signed package and promote it to public stable. The owner will approve the protected production deployment. Do not add a separate owner-only install/test round for this batch; do not skip CI, signing, signature/hash checks, or public-feed verification.

## 1. Repository and verified baseline

- Repository: `manufact-test/nomusic`.
- Target branch: `main`.
- Code baseline read before this documentation save: `2279fa34cb8e2ccc501bdd04eadf5c324a5594cb`. This was a documentation-only music-library commit; verify the live `main` HEAD before touching code because this handoff itself adds documentation commits.
- Current public customer stable: **0.24.77.0 / P-256 sequence 24**.
- Canonical `.github/release/windows-customer-stable.json` record: SHA-256 `721959fffdc6981d270d0942ca908e5175c97f3b193cd1ff01fb55cb8beab480`, `owner_accepted=true`.
- Owner PC diagnostic: `Вставленный текст(20261202-100521).txt`, generated `2026-12-02T10:04:51.222Z`. It confirms AppVersion 0.24.77.0, NativeModuleVersion 0.24.32 and matching, NativeIntegration ACTIVE, BridgeStarted, Enabled, SignedIn, Supervisor Healthy, previous 0.24.76/seq23, target 0.24.77/seq24, rollback attempts 0.
- No W202 source changes or version bump have been made yet.

## 2. Important source-path orientation

- The actual W23 build entry is `windows-companion/w23/build.mjs`.
- `build.mjs` bundles **`renderer-entry-w188.mjs`** into `dist/renderer.js` and copies `host.cjs`. Do not accidentally patch only the older `renderer-entry.mjs`; it is not the active bundle entry.
- Active integration files:
  - `windows-companion/w22/native-resource-adapter.mjs`
  - `windows-companion/w22/native-resource-adapter.test.mjs`
  - `windows-companion/w23/renderer-entry-w188.mjs`
  - `windows-companion/w23/host.cjs`
  - `windows-companion/w23/transient-source-recovery.mjs`
  - `windows-companion/w23/deferred-track-recovery.mjs`
  - `windows-companion/w23/route-source-reload-coordinator.mjs`
  - `windows-companion/w23/renderer-relay.test.mjs`
  - `windows-companion/w23/native-host.test.mjs`
  - `windows-companion/w60/current-source-refresh.mjs` and its tests.
- The current `route-source-reload-coordinator.mjs` already coalesces reloads by exact track and route epoch. Preserve and use it; do not add a parallel reload mechanism.

## 3. W55 owner diagnostic — what is actually proven

Source: `Вставленный текст(20261202-100521).txt`.

### A. Single-file prefetch is being mistaken for a current-track change

At 10:03:54 UTC:

- `10:03:54.835` — `NATIVE_FILEINFO_REQUEST|track=27323613`.
- `10:03:54.835` — `TRACK_CHANGED|track=27323613`.
- `10:03:54.836` — `RESOLVE_ABORTED|track=27323613`.
- `10:03:54.836` — `RESOLVE_START|track=27323613`.
- `10:03:54.837` — another `NATIVE_FILEINFO_REQUEST|track=42884423`.
- `10:03:54.844` onward — resolver work for 42884423; `SOURCE_ACTIVE_REPLACEMENT` and `SOURCE_MAPPED` for 42884423 at `10:03:55.733–.734`.

The current adapter code explains this sequence: `ownSingle()` calls `trackChanged(id)` for any `getFileInfo` request whose ID differs from its internal `current`; `trackChanged()` increments the shared revision and aborts all pending resolver jobs. A single `getFileInfo` call can be Yandex prefetch, not a real queue/current-player transition. Thus a prefetch for 42884423 can cancel the in-flight current-track resolve for 27323613. This is a confirmed code-level race, not a timing guess.

The existing adapter test named `Next invalidates previous in-flight track grant` currently models any second single-file request as Next. Correct that test contract: a real current-player identity change must invalidate stale current work; a prefetch request must not impersonate that identity change.

### B. Expired signed URL and 403 were observed, but current-player causality is not proven

At 10:03:54 UTC:

- `10:03:54.316` — `PLAYER_URL_EXPIRED_AT_REQUEST|resource_id=39`.
- `10:03:54.519` — `PLAYER_403_JSON` / HTTP 403.
- `10:03:54.536` — `PLAYER_403_PHP_INVALID_AUDIO_TOKEN`.
- `10:03:54.721–.722` — `PLAYER_ENGINE_PAUSED` / `PLAYER_ENGINE_FAST_PAUSE`.
- `10:03:54.824` — `PLAYER_ENGINE_STARTED`.

This confirms that a previously expected CELIKOM audio URL was already expired when requested and received an `invalid_audio_token` 403. The fast pause happened nearby. **It does not prove that resource 39 belonged to the current audible decoder or caused the pause.** The same diagnostic explicitly reports:

- `ReplacementAudibleProof=NOT_AVAILABLE_FROM_NETWORK_OR_MAPPING`;
- `FastPauseTrackAttribution=NOT_AVAILABLE_WITHOUT_PLAYER_TRACK_ID`;
- `PlayerAudibleEventObserved=false`;
- `NativeDecoderPropertiesObserved=false`;
- `NativeDecoderUrlPropertyObserved=false`;
- `NativeMediaUrlExactMatchObserved=false`.

Also, the log contains no `SOURCE_EXPIRED_NATIVE_403` or `SOURCE_RECOVERY_SCHEDULED` for track 27323613. The existing expired-403 path therefore did not record an accepted recovery for that track. Trace why: resource-to-track attribution may be missing/stale, the exact-current guard may reject it, `executeJavaScript` may not deliver it, or scheduling may be blocked. Do not assume the recovery ran.

### C. Route continuity is not source proof

The same diagnostic records a route transition, temporary entitlement/network failure and subsequent route recovery. `NATIVE_ROUTE_RECOVERY_SOURCE_KEPT` means the same mapped source was held across the handoff; it is not proof that the current decoder is audibly consuming the CELIKOM URL. Keep the existing decoder witness and conservative UI semantics.

## 4. Required fixes

### Fix 1 — separate current-player identity from file-info/prefetch requests

- Use the actual Yandex current entity exposed by `playerSourceRefresh.currentTrackId()` as the source of truth for current-track identity.
- Do not call the adapter's current-track transition/cancellation path merely because `getFileInfo({trackId})` was requested for another ID.
- Keep per-track resolver work independent. A prefetch for another song must not cancel the current song's in-flight resolve or rewrite the adapter's current identity.
- A real Next/current-entity transition must still prevent a late grant for the previous song from being applied to the new current song.
- Preserve batch prefetch behavior and Yandex's original queue/player/transport. Do not append queue entries or synthesize official file-info.

Required regression coverage:
1. Current track 27323613 resolve is pending; prefetch 42884423 arrives; 27323613 is not aborted and may be mapped only while it is still the actual current entity.
2. A real observed current-entity switch invalidates the old current operation; a late old grant cannot replace the new current song.
3. Single and batch prefetch do not mutate current-player identity.
4. A prefetched grant may be cached, but must not be presented as the current audible source before the player actually selects it.

### Fix 2 — make expired-current-source recovery actually work, without touching prefetch

- Trace the full existing path: `host.cjs` expired GET/403 observation → `__celikomBridgeNativeRecoverExpired` in `renderer-entry-w188.mjs` → fresh exact-track grant → `sourceRecovery` → `routeSourceReload.request()` → existing W60 `QUALITY_CHANGE` source refresh.
- Explain with code/tests why the W55 expired request produced no `SOURCE_EXPIRED_NATIVE_403` / `SOURCE_RECOVERY_SCHEDULED` event. Add bounded, privacy-safe diagnostics for the actual rejected guard/scheduling reason if needed. Never log URLs, token, SID, response body, account data, or keys.
- If and only if the expired resource is attributable to the exact current Yandex track, obtain a fresh valid grant for that track. Ensure an expired cached grant cannot be reused as a fresh grant; verify cache expiry/invalidation behavior rather than adding blind retries.
- Use the existing source-only `QUALITY_CHANGE` reload through `routeSourceReload` so route recovery and deferred recovery remain coalesced by track and epoch.
- Recheck exact current identity, enabled state and entitlement before reload. A 403 for a prefetched or no-longer-current resource must not reload the current player.
- Preserve Yandex playback position and paused/playing state. Do not issue speculative Play, Pause, Seek, queue or media-key commands. Do not add generic timers or an unbounded retry loop.

Required regression coverage:
1. Expired URL for the exact current track → one fresh grant and at most one source-only reload.
2. Expired URL for a prefetched/non-current track → no current-player reload.
3. Duplicate 403s for the same expired URL are bounded and do not cause duplicate reloads.
4. A route recovery that already restored the same current track suppresses deferred/403 duplicate reload.
5. A track change while recovery is pending prevents a stale reload.
6. A fresh decoder witness cancels a not-yet-started redundant retry; an already-started reload is not interrupted.

### Fix 3 — preserve honest source/status reporting

- Audit current UI and heartbeat behavior; change only if a regression test demonstrates a real false-green state.
- Green/active replacement must remain reserved for the exact current decoder source witness (`NATIVE_SOURCE_VERIFIED` plus current-track identity and PLAYING state).
- `SOURCE_MAPPED`, `SOURCE_ACTIVE_REPLACEMENT`, `TRACK_VERSION_ACTIVE`, HTTP 206, a successful resolver grant, or `NATIVE_ROUTE_RECOVERY_SOURCE_KEPT` are not audible-source proof.
- Do not loosen `PlaybackSourceEvidence`, `ActiveReplacementStatusIsGreen`, or decoder-witness rules to make the UI look green.

## 5. Scope exclusions

- Windows CELIKOM only. No Android A1, browser extension, music-library scans, server/catalog imports, or unrelated website work.
- Do not replace Yandex player or modify original Yandex files.
- Do not change account/DPAPI/session handling, Supervisor rollback, updater behavior, public API contracts, or installer behavior except the required version identity bump.
- No blind Play/Pause/Seek, no generic timer recovery, no broad playback refactor, no URL/token logging.
- Keep W201's previous three UI/recovery items as historical context only; this W202 task supersedes the old next-chat instructions. Do not repeat W201 work.

## 6. Tests and CI

- Build the actual W23 bundle: from `windows-companion/w23`, run `npm install --no-audit --no-fund --no-package-lock` and `npm run build`.
- Run the exact audio regression set used by `.github/workflows/windows-w98-integration-ci.yml`:
  - `windows-companion/w22/native-resource-adapter.test.mjs`
  - `windows-companion/w23/transient-source-recovery.test.mjs`
  - `windows-companion/w23/deferred-track-recovery.test.mjs`
  - `windows-companion/w23/renderer-relay.test.mjs`
  - `windows-companion/w23/initial-current-source.test.mjs`
  - `windows-companion/w23/native-host.test.mjs`
  - `windows-companion/w23/live-media-provider-hook.test.mjs`
  - `windows-companion/w60/current-source-refresh.test.mjs`
- If a new test file is added, add it to the W98 CI node-test command; do not leave it out of CI.
- Run the full required Windows integration CI and the signed-release workflow's contract/build checks. All required checks must pass before public promotion.

## 7. Direct-main release — explicitly authorized by owner

1. Verify current `main` HEAD and all code/test surfaces. Work directly on `main`; **no feature branch, no PR, no waiting for a Merge button**.
2. Implement only W202 fixes and targeted tests. Keep the diff limited to this task.
3. Bump the next Windows release to **0.24.78.0 / P-256 sequence 25** after verifying current identity. Check/update every version surface, at minimum:
   - `.github/release/windows-owner-build.json`;
   - `windows-companion/w15/Celikom.Companion/Celikom.Companion.csproj`;
   - `windows-companion/w15/Celikom.UpdateSupervisor/Celikom.UpdateSupervisor.csproj`;
   - `windows-companion/w20/installer/CELIKOM.iss`;
   - `.github/workflows/windows-stable-signed-release.yml` `workflow_dispatch` defaults (`version=0.24.78`, `sequence=25`).
   Do not manually edit `.github/release/windows-customer-stable.json`; the protected promotion workflow owns it.
4. Commit directly to `main`. The push changing `windows-owner-build.json` triggers the signed owner-build job. Verify the run succeeds and record its exact run ID, source commit, version/sequence, EXE SHA-256, P-256 manifest/signature and expiry.
5. Owner explicitly authorizes immediate public promotion after CI and signed-candidate validation; no separate manual install/test of the owner-only candidate is required for this batch. Reuse the exact successful signed owner artifact; do not rebuild or substitute bytes.
6. Dispatch `.github/workflows/windows-stable-signed-release.yml` with:
   - `version=0.24.78`;
   - `sequence=25`;
   - `reuse_owner_run_id=<successful owner-build run ID>`;
   - `expires_at` blank;
   - `publish_target=floki`;
   - `publish_to_production=true`.
7. Owner will click **Review deployments → Approve and deploy** for the protected production environment. Do not claim publication before that approval and successful workflow completion.
8. Verify customer-stable record is 0.24.78 / seq25; verify public latest manifest, signature and EXE SHA-256 over HTTPS; confirm the public feed points to the exact signed artifact.
9. Confirm real owner-PC OTA **0.24.77 → 0.24.78**: background download, safe-point installation, session retained, NativeIntegration ACTIVE, Supervisor Healthy, rollback attempts 0, and music continues. Do not report the release complete until public verification and actual installed version are confirmed.

If direct push is rejected by repository protection, or any required CI/signing/public verification fails, stop and report the exact blocker. Do not silently create a PR, bypass protection, or publish an unverified artifact.

## Implementation progress — 2 December 2026

The W202 source fixes and regression tests are committed directly to `main`:

- `2ed177c8ed5eb574a35a70210832b5b6844a7805` — per-track resolver generations, exact current-entity identity, fresh expired-source path and host dispatch acknowledgement.
- `9a18dddb2e862a460baf66d6c2b5198af1b299f0` — numeric diagnostic event names accepted; signed test grant expiry aligned with URL seconds.
- `cebceb408dab49d69f05df4721d98cdb53838feb` — only missing final newlines repaired in five unrelated music docs after lint flagged them.
- `ea9166cfc5b0f4173947ad74491d6d37247a50c3` — regression for expired 403 coalescing with an existing current-track recovery.

**Confirmed causes of the missing W55 event:**

1. Renderer `report()` accepted only `[A-Z_]`; `SOURCE_EXPIRED_NATIVE_403` was silently discarded because its name contains digits. The host also fired the recovery callback without observing its result.
2. The renderer emitted the event only after `sourceRecovery.schedule()` returned true. That scheduler returns false for an already-pending same-track recovery, so coalescing was indistinguishable from no event.
3. The expired handler invalidated the route reload coordinator's completed record before scheduling, defeating its same-track duplicate-reload guard.

All three are addressed: numeric diagnostic codes are accepted; the 403 is recorded before scheduling; pending same-track work is coalesced and observable; host dispatch success/failure is logged; the expired cache entry is refreshed for the exact current track; completed route restores are not invalidated. No blind Play/Pause/Seek or forced app restart was added.

**Required verification — all SUCCESS:**

- W188 exact Yandex 5.129.0 compatibility candidate: [run 46866030158](https://github.com/manufact-test/nomusic/actions/runs/46866030158).
- Full Windows W98 integration CI: [run 46866030013](https://github.com/manufact-test/nomusic/actions/runs/46866030013). This includes the W174/W175/W178/W188 source, VPN, 403 and audio regressions; W23 bridge build; GUI/Supervisor warning-as-error compilation; installer, updater and watchdog contracts.
- General repository CI: [run 46866030003](https://github.com/manufact-test/nomusic/actions/runs/46866030003).
- Isolated Windows x64 build: [run 46866029938](https://github.com/manufact-test/nomusic/actions/runs/46866029938).

The first W98 attempt had stopped at repository lint because five pre-existing music docs lacked final newlines. The formatting-only repair above resolved it; the later full W98 and general CI runs passed.

**Candidate version surfaces are set to 0.24.78 / P-256 sequence 25. The signed owner build is complete.**

- Owner build: [run 46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820) — SUCCESS; source commit `bdc4b9d60ca118305c74bb0acce4299e9a25325c`.
- Stable package artifact: ID `15596311239`, GitHub artifact SHA-256 `ba57c3bef4f3e983f823e4817f7d4bbd44d89947c2baeba10fd689021096ae72`.
- Exact Floki transfer artifact: ID `15596476077`, GitHub artifact SHA-256 `38272f88a00747c79f0b9c31137980dde206e7168c9b68e0963be2637f8522c8`.
- Inner six-file transfer ZIP SHA-256: `641369e6d466dc9861b115386765d7e17cbadf069f106bd9c2534ec95e3604cf`.
- EXE SHA-256: `baabda5ae8c4f9973fd3c0e4a0b51da1eceaaa7e4fef1758c1683e7499d9af28`; package ZIP SHA-256: `e0f778dad19d2aabd2fccbfaa116677815db7e42df8c7bb618fbd084c3bdf7d7`.
- The EXE hash matches the signed manifest and `SHA256SUMS.txt`. Both `manifest.json.sig` and `latest.json.sig` were independently verified with the included pinned P-256 public key. The six-file transfer content set and its signatures were also inspected.
- Signed manifest expiry: `2026-12-09T11:00:29.342Z`.


## Public production promotion — 2 December 2026

**CELIKOM 0.24.78 / P-256 sequence 25 is publicly promoted.** Do not repeat the release workflow or rebuild.

- Protected signed release workflow [#56 / run 46870919073](https://github.com/manufact-test/nomusic/actions/runs/46870919073) — SUCCESS.
- `prepare` reused and re-verified the exact owner artifacts from run `46866808820`.
- Floki stage job — SUCCESS; persisted the signed transfer and recorded owner approval for version `0.24.78`, sequence `25`.
- Public customer-stable OTA verification — SUCCESS. The job checked exact HTTPS byte equality for `latest.json`, `latest.json.sig`, `0.24.78/manifest.json`, and its signature; verified the P-256 signature; downloaded both public EXE endpoints and verified each against the signed SHA-256.
- Public canonical customer-stable record: version `0.24.78`, sequence `25`, SHA-256 `baabda5ae8c4f9973fd3c0e4a0b51da1eceaaa7e4fef1758c1683e7499d9af28`, owner_accepted `true`.
- The grey/skipped `publish` job is expected for Floki; it is the Hostinger publishing job. Floki uses the successful reusable stage job followed by successful public HTTPS verification.

**Only remaining acceptance:** actual owner-PC OTA `0.24.77 → 0.24.78`, session/sign-in retained, NativeIntegration ACTIVE, Supervisor Healthy, no rollback, music continues without forced close. Do not manually install or force-close the app; let its normal background download and safe-point update flow run.
