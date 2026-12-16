Current owner direction, 16 December: explicitly authorized three extension
recovery/diagnostic changes and a new private owner package. See
`CELIKOM-EXTENSION-102-PLAYBACK-RECOVERY-20261216.md`. The historical wait below
has been superseded; it does not prevent this authorized 0.4.102 work.

Latest owner-directed diagnosis: 16 December 2026. Read
`CELIKOM-EXTENSION-101-AUDIO-STALL-AUDIT-20261216.md` for the supplied 0.4.101
mid-song body stall, unchanged live audio code, successful read-only signed
range checks and limits. No new runtime or package; next work needs owner direction.

# CELIKOM Extension 0.4.101 — handoff and task specification for next chat

**Date:** 14 December 2026  
**Scope:** CELIKOM Chromium browser extension (Chrome / Brave), Manifest V3.  
**Repository:** `manufact-test/nomusic`  
**Working branch:** `main`  
**Runtime source baseline:** `e36b87fefb94d84b33ef83beda47abf7568c3f47` (extension 0.4.101). **Last non-handoff main HEAD before this documentation update:** `cb34878c486a2a40236b2f2c60ed06679188a83b` (11 Dec 2026). **Handoff note:** documentation-only handoff commits were added on main on 14 Dec 2026; use current main for the latest documents. No extension runtime source files changed after the 0.4.101 baseline.  
**Extension version:** `0.4.101` (`extension/manifest/manifest.json` and `extension/package.json`).

## 0. Mandatory instruction for the next chat

Short first-message text is also saved at `docs/handoff/CELIKOM-EXTENSION-101-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md`.

**Do not start diagnostics, code changes, builds, version bumps, releases, or publication on your own. Wait for the owner to tell you exactly which diagnostics to run and what to inspect.**

The owner will return and specify the diagnostic plan. Until then:
- Read this handoff and the linked 0.4.101 technical note.
- Confirm that you understand the current stop point.
- Do not ask the owner to repeat the context.
- Do not initiate a new test or request a new diagnostic export.
- Do not edit runtime code or create another extension package.
- Do not submit to Chrome Web Store or publish to customers.

This is an intentional pause pending owner direction, not a technical task to guess at.

## 1. Exact problem being carried forward

The outstanding acceptance scenario is the long-pause / VPN / resume case:

1. CELIKOM extension is enabled and working in Yandex Music.
2. The owner manually pauses playback for a long period.
3. During the pause, VPN/network route may change.
4. The owner returns to Yandex Music and presses Play.
5. CELIKOM must recover access and continue substitution without requiring the owner to press CELIKOM Start again.

The unresolved question is whether version 0.4.101 reliably recovers on the real owner browser/device after this scenario. The fix is technically tested and delivered, but the native owner listening/acceptance test has not been confirmed.

**Do not conflate this with:**
- CELIKOM Windows Desktop application (version 0.24.x);
- Android A1 / A1-404 / A1-405 work;
- server-side authorization-policy changes;
- decoder or playback-architecture redesign;
- Chrome Web Store publication.

Those are separate workstreams and are out of scope here.

## 2. Evidence before the 0.4.101 fix

The owner-provided 0.4.100 diagnostic dated `20261210-114538` showed:
- manual pause at 10:38:36 UTC;
- `restore:api_access_denied` at 10:58:42;
- `CELIKOM stopped` at 11:14:42;
- resume at approximately 11:45 left the extension `enabled=false / STOPPED`;
- the bridge was healthy and the controller was present;
- recent account/entitlement requests returned HTTP 200.

The export had already evicted the earlier failed auth requests. Therefore the exact reason for the persisted disable was **not proven**. HTTP 200 alone did not establish that `entitlement.allowed` was true.

Two client-side defects were then reproduced:
1. A token rejected by the track `resolve` request after successful `auth/me` and entitlement checks could leave a permanent track block.
2. A token rejected by entitlement after successful `auth/me` could propagate `invalid_session` and disable Start.

The issue was token expiry/rotation between sequential read requests, not proof of a server authorization-policy defect.

## 3. What 0.4.101 changed

Source fix:
- `a0d7fbd4e79135b562963bf7752c660734e8bb81` — dedicated read-token recovery after pause.
- `e36b87fefb94d84b33ef83beda47abf7568c3f47` — final diagnostic-storage safety adjustment and 541-test state.

The extension now has a dedicated read-only recovery path:
- at most one token refresh and retry;
- reuse of the existing refresh single-flight/latest-token guard;
- entitlement and track resolve must succeed again using the accepted token;
- logout/session changes, transport resets and genuine denial still fail closed;
- no offline authorization grant;
- no extended entitlement lease;
- no replay of activation, support, upload, analytics or other POST requests;
- initial parallel `auth/me` and entitlement checks remain;
- no decoder or playback-engine changes.

Full diagnostics now retain up to 32 allowlisted access/refresh decisions for seven days in device-local storage, including across worker sleep/restart. Only timestamp/state/reason codes are stored. No email, tokens, URLs or server response bodies are recorded. The journal is not exposed in ordinary UI snapshots. Diagnostic storage errors must never block playback or a genuine Stop/denial.

## 4. Validation and delivered package

- Two recovery regressions fail on 0.4.100 and pass on 0.4.101.
- **541 extension tests PASS**, including concurrent recovery, repeated final 401, revoked refresh, entitlement/403 denial, POST non-replay and persisted disable-reason behavior.
- Build, manifest and security checks PASS.
- Exact-source generic CI run `48545310834` PASS.
- Isolated owner build run `48545368764`, job `149147972460` PASS.
- Independent private-spool verification run `48545604656`, job `149148795595` PASS.
- Final delivery run `48545764550`, job `149149370307` PASS.
- Verified owner package: [CELIKOM Extension 0.4.101](https://celikom.com/downloads/extension/celikom-extension-0.4.101.zip)
- ZIP size: `2,510,151` bytes.
- ZIP SHA-256: `c27a78bddcf959a93334401aad5f607b4810aa45f03cb17fd596fffe8e818911`.
- Owner receipt: `owner-only / https_verified=true`; versioned/latest download checks verified anonymous 401 and authorized 200 with full size/hash.
- `public_stable` remains null. No Chrome Web Store submission or customer publication occurred.

A separate native-media CI job `48545310804` / job `149147772132` failed when its headless Chrome process closed during the media test. No Chrome/runner repair was attempted. This is **not** a completed real listening test and must not be presented as proof that 0.4.101 playback passed or failed.

## 5. Current stop point

The code, 541-test suite, package, independent package verification and owner-only delivery are complete.

The remaining work is **owner-directed real-browser diagnosis and acceptance** of the long-pause/VPN/resume scenario. No new 0.4.102 work is authorized or implied.

When the owner provides the diagnostic instructions:
1. Follow only the requested diagnostic plan.
2. Prefer read-only inspection of the existing 0.4.101 diagnostic journal and the owner's supplied export.
3. Distinguish access refresh, entitlement result, resolve retry, disable reason, worker sleep/restart and network route events.
4. Do not infer success from a healthy bridge or HTTP 200 alone.
5. Do not weaken fail-closed authorization, extend access leases, replay POSTs or add automatic Start.
6. After evidence is reviewed, present findings and a proposed plan; wait for authorization before runtime edits.

## 6. Required documentation

Read in this order:
1. This file: `docs/handoff/CELIKOM-EXTENSION-101-NEXT-CHAT-20261214.md`.
2. `docs/handoff/CELIKOM-EXTENSION-101-PAUSED-ACCESS-RECOVERY-20261210.md` — root cause, fix and delivery evidence.
3. `extension/README.md` — extension build/install and current version.
4. `docs/handoff/NEXT-CHAT.md` — broader extension handoff history; the new 14 Dec entry is the current extension checkpoint.

Do not use `docs/windows/NEXT-CHAT.md` as the task source: that file tracks the separate Windows Desktop product. Do not edit Android A1 documentation.

## 7. Definition of completion

This task is not complete until:
- the owner-directed diagnostic run is reviewed;
- the long-pause/VPN/resume scenario is tested on the owner's real browser without pressing Start again;
- any observed failure is tied to specific retained diagnostic evidence;
- any further fix is separately authorized, tested and delivered;
- the owner confirms the actual playback/substitution behavior.

Until the owner gives the diagnostic instruction, **wait**.
