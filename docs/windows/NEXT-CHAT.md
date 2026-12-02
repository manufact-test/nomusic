## CURRENT TASK — W205 (2 December 2026)

**Owner direction: use 0.24.77 as the known-good playback baseline. Do not preserve W202's blanket current-only resolver gates or W203's last-getter-wins Loading rebinding.** The focused repair is committed to main; full evidence and exact code/test history: [W205](W205-0.24.80-RESTORE-077-PLAYER-IDENTITY-AND-PREFETCH-20261202.md).

- W60 selects the active VE only from playing/paused/stopped state, then reads transient Loading identity from that same selected instance.
- W60 and the live media-provider hook now use the same selected VE.
- W22 keeps per-track async isolation but allows an exact prefetched track B to receive its own mapping while A remains current. B cannot become current until Yandex's selected queue entity changes to B.
- W202 expired-current-source 403 recovery and W227 VPN source-hold behavior remain. No forced Play/Pause/Seek or autoplay.
- Final checks: W98 [46890297352](https://github.com/manufact-test/nomusic/actions/runs/46890297352), general CI [46890297370](https://github.com/manufact-test/nomusic/actions/runs/46890297370), x64 cross-build [46890297231](https://github.com/manufact-test/nomusic/actions/runs/46890297231), exact Yandex 5.129/W174 [46890572615](https://github.com/manufact-test/nomusic/actions/runs/46890572615) — all SUCCESS.
- Signed owner candidate **0.24.80 / sequence 27** is ready: [run 46891747576](https://github.com/manufact-test/nomusic/actions/runs/46891747576), source `f48b9842bb9273e6b3b66328a50e608aedb3202a`, EXE SHA-256 `305bc0463d31be08195be0450b9344a53b1fb9cc7af3b00ec303e5abb0b6205d`. Public stable remains **0.24.79 / sequence 26** until protected promotion.
- The tests do not prove audible playback. Owner acceptance must happen through the ordinary OTA path; do not ask for a manual installer or force-close.

## CURRENT RELEASE — CELIKOM Windows 0.24.79.0 / P-256 sequence 26 LIVE

- Public customer-stable record: **0.24.79 / sequence 26**, SHA-256 `d9645c5b92cf5d0a35bbe9c20f0f9bf3f8daad27761c14e5471a696a88011ec2`, `owner_accepted=true`.
- Protected Floki promotion: [workflow run #59](https://github.com/manufact-test/nomusic/actions/runs/46876004077) — SUCCESS. Exact signed owner artifact was reused; public HTTPS verification passed.
- Owner-PC diagnostics confirm 0.24.79 is installed and the native integration/Supervisor are healthy.
- **Playback acceptance for 0.24.79 FAILED:** CELIKOM/Yandex show «Нету интереса» — 10AGE while paused, but the owner hears «Как в 2010-м» — Татет, Ямыч Восточный Округ after Play.
- Do not edit the customer-stable record or call 0.24.79 playback-accepted. Candidate 0.24.80/27 is the focused repair.

## HISTORICAL INCIDENT — W204 (superseded by W205)

W204 correctly recorded the wrong-audible-track report and the W203 multi-instance suspicion. Its instruction not to blindly revert W203 remains valid: W205 keeps the useful Loading ID read but prevents Loading/secondary VE instances from replacing the selected player. See [W204](W204-0.24.79-AUDIO-TRACK-IDENTITY-DIVERGENCE-20261202.md) for the original diagnostic and evidence limitations.


**0.24.78 OTA installed successfully, but owner reports music replacement is broken. Do not treat 0.24.78 as playback-accepted.**

- Owner diagnostic: `Вставленный текст(20261202-113932).txt`, 11:39:27 UTC.
- The diagnostic shows NativeIntegration ACTIVE and mapping events, but no decoder URL match or audible replacement proof. It also records `TRACK_CHANGED` without an ID at 11:39:19.741Z.
- Root cause found: W202 passed the status-limited W60 `currentTrackId()` into the strict W22 adapter gate. During transient Yandex loading, the ID becomes empty and the adapter treats that as no current entity, rejecting current-track substitution.
- W203 fix is committed to `main`: read exact queue entity ID independently of playback status; keep playback/reload eligibility status-limited.
- Verification: final W98 Windows integration CI **SUCCESS** (run `46875169187`), general CI **SUCCESS** (run `46875169188`), W188 exact Yandex 5.129.0 compatibility **SUCCESS** (run `46874389201`), isolated Windows x64 cross-build **SUCCESS** (run `46874389419`). Both W203 regressions passed in the final W98 run.
- Signed owner candidate **0.24.79 / seq26** is ready: run `46875169169`, source commit `46ebf3f52b67f50cab24158fdcca29f014650f93`, package SHA-256 `d9645c5b92cf5d0a35bbe9c20f0f9bf3f8daad27761c14e5471a696a88011ec2`.
- Source commits: `f2e267252fe04ebdf84621884755f771367bbb9c`, `b0dbc5b9c54e88add9bfb7e3e48033035b2a2265`; regression tests: `709ade163c808405ecddfd6210117b222f60423f`, `202c5c265f9a0bde8194bb75f3f4088cf7dc839a`.
- W203 specification and acceptance gate: [W203](W203-0.24.79-TRANSIENT-CURRENT-IDENTITY-20261202.md). CI/test results must be recorded before version bump and release.
- Publication is complete: [workflow run #59](https://github.com/manufact-test/nomusic/actions/runs/46876004077) — SUCCESS. The exact owner artifact from run `46875169169` was promoted; public P-256/manifest/EXE SHA verification passed. Canonical stable record is now 0.24.79 / seq26.
- Superseded by W204: owner-PC installation of 0.24.79 is confirmed, but Pause → Play produces a different audible track. Do not ask the owner to reinstall manually or retest 0.24.78.

## Historical release handoff — 0.24.78 / W202 (superseded by W203 and W204)

**Historical state:** CELIKOM Windows 0.24.78.0 / P-256 sequence 25 was publicly promoted and HTTPS-verified, but playback acceptance failed. W203 superseded this release; W204 is the current playback incident.

- Signed owner build: [run 46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820) — SUCCESS; exact signed bytes reused, not rebuilt.
- Protected stable promotion: [workflow run #56](https://github.com/manufact-test/nomusic/actions/runs/46870919073) — SUCCESS.
- Floki stage persisted the exact approved signed transfer and recorded owner-approved version 0.24.78 / seq25.
- Public customer-stable verification over HTTPS passed: latest manifest and signature byte-identical to signed expectations; version manifest/signature byte-identical; P-256 signature valid; both public EXE endpoints downloaded and matched the signed SHA-256.
- Canonical customer-stable record: `0.24.78 / sequence 25`, SHA-256 `baabda5ae8c4f9973fd3c0e4a0b51da1eceaaa7e4fef1758c1683e7499d9af28`, `owner_accepted=true`.
- The grey `publish` job was correctly skipped: it is the Hostinger publisher path. Floki publication runs through the successful reusable stage workflow; the HTTPS verification job confirms the public Floki customer feed.
- W188 exact Yandex 5.129.0 compatibility, full Windows W98, general CI, isolated Windows x64 build and signed owner build all passed. See W202 for exact run IDs and technical findings.

### Owner-PC OTA — installed; playback acceptance failed

The owner confirmed 0.24.78 arrived through OTA and installed. The updater/session path worked, but music replacement did not. This is now tracked as W203. Do not call 0.24.78 playback-accepted and do not ask the owner to repeat the same test.


---

# Historical implementation handoff — W202/W203 (context only; current task is W204)

## Historical baseline before W202/W203 releases

- Scope: **CELIKOM Windows only**. Repository `manufact-test/nomusic`, target branch `main`.
- Public customer stable: **0.24.79.0 / P-256 sequence 26**. Canonical record `.github/release/windows-customer-stable.json`; EXE SHA-256 `d9645c5b92cf5d0a35bbe9c20f0f9bf3f8daad27761c14e5471a696a88011ec2`.
- Pre-release owner PC diagnostic `Вставленный текст(20261202-100521).txt` (generated 2026-12-02 10:04:51 UTC) confirms the starting 0.24.77.0 installation was NativeIntegration ACTIVE, bridge enabled, signed in, Supervisor Healthy, rollback attempts 0. It is not proof of the new OTA.
- Release source/version commit: `bdc4b9d60ca118305c74bb0acce4299e9a25325c`. Latest docs/music commits may advance `main`; verify live HEAD before further repository work.
- Full current task, diagnostic evidence, required tests, scope exclusions and owner release authorization: [W202](W202-NEXT-SESSION-0.24.78-CURRENT-TRACK-EXPIRED-URL-FIX-20261202.md).
- Release mechanics and current stable status: [RELEASE-CYCLE](RELEASE-CYCLE.md).
- W201 is historical and superseded by W202. Do not repeat W201 work or follow its old PR/candidate-test instructions for this task.

## W202 completed implementation — preserve these fixes

The two W202 source defects are fixed and covered by regressions. Do not repeat the investigation:

- Per-track resolver generations and the actual Yandex current entity prevent a prefetch from cancelling the current track's pending resolve.
- Numeric renderer diagnostics now retain `SOURCE_EXPIRED_NATIVE_403`; same-track recovery coalesces, the exact current grant is refreshed, and the existing `QUALITY_CHANGE` route is used without blind playback restarts.
- Green source status still requires confirmed current-decoder URL evidence.

## Implementation orientation (still relevant unless disproven)

- Actual W23 build entry is `windows-companion/w23/renderer-entry-w188.mjs`, bundled by `windows-companion/w23/build.mjs`. Do not patch only the older `renderer-entry.mjs`.
- Source fixes and regressions are committed to `main`; source/version commit is `bdc4b9d60ca118305c74bb0acce4299e9a25325c`. Always verify the live branch HEAD because music-library documentation commits may advance it independently.
- Owner explicitly authorized direct commits to `main`, no branch and no PR. The full Windows W98, W188, general CI and Windows x64 checks passed.
- Candidate surfaces are already updated to **0.24.78.0 / P-256 sequence 25**. Signed owner build [46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820) succeeded; artifacts `15596311239` (stable) and `15596476077` (Floki transfer) were independently inspected and P-256 signatures verified.
- Remaining action is protected production promotion, not another build or manual candidate installation. Run the signed stable release workflow with `version=0.24.78`, `sequence=25`, `reuse_owner_run_id=46866808820`, `publish_target=floki`, `publish_to_production=true`; then approve `windows-stable-production`.
- Public promotion and HTTPS manifest/signature/EXE verification are complete (workflow #56). Obtain owner-PC OTA confirmation **0.24.77 → 0.24.78**: session retained, NativeIntegration ACTIVE, Supervisor Healthy, no rollback, music uninterrupted without forced close. Do not claim the full release acceptance complete until the actual installed version and playback are confirmed.
