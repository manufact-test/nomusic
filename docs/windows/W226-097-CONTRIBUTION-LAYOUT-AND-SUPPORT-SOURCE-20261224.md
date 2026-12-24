# W226 — Windows0.24.97/44: owner's next three-item batch

Owner authorized release of all three accumulated Windows fixes. Accepted baseline
is0.24.96/43. Changes are Windows only; shared support backend/admin already live.

1. Remove suggestion caption `Для этой песни нужна альтернативная версия.` and
its reserved37px. Keep heading, song/artist, submit and existing result messages.
2. Selected-file chooser measures wrapped title/name/size with the SAME fonts,
width and flags used for painting; no ellipsis/fixed30px detail box. Both form
height and actual picker use its preferred height. Duration validation uses the
real label's preferred size including padding/border, same content/width in both
measurement and layout, MiddleLeft alignment, no fixed56/108px clipping cap.
3. Per docs/api/SUPPORT-CLIENT-PROVENANCE.md, general and song submissions add
root client{platform:windows,version:RunningVersion.ToString(3)}. Song report.version
uses that same captured client version. Existing diagnostics/report.diagnostics.windows,
request_key, trimming, bounds, transport, auth and retry semantics stay intact.
No server, authorization, song/audio/native or updater mechanism changes.

Tests exercise actual WinForms wrapping at narrow widths with long names and
validation messages, clear/reset and bitmap painting. Fake transport verifies
both support payloads plus plain text general, same-key exact-body repeats,
platform/version agreement and existing bounded Windows diagnostics.
Required repository lint exposed three existing Android handoff files without
final newlines: ONLY a trailing newline added, no semantic/source/Android changes.

Require exact-source CI/signed owner build, independent final-artifact signature/
hash/PE checks, then existing protected publish with exact owner bytes. Owner's
only external step is approval in GitHub; then observe same run HTTPS and serve
normal in-app update. Website version follows accepted public feed automatically.
No claim of owner installed acceptance until he checks.97. Record release below.

## Exact-source candidate verification

Source d3dfc3cca57f8f946ea479158d47218ab11aa3fc. Required checks ALL SUCCESS:
general CI51662608288, integration51662608377 (659 W15 /39Supervisor, zero
warnings/errors), x6451662608292, Yandex.12951662608381/.13051662608250/
.13251662608233, publisher static51662608287. Owner51662608537 SUCCESS.
Local33release-contract tests, lint, foundation validation, security build PASS.
Incidental Android A1-513 job51662608380 failed in setup-java before compilation;
Android source/logic was not edited or published by this Windows task.

Independently downloaded transfer artifact17799067832; outerSHA
 af24953f1c451e63473a4cc5a1a6a37e62b2f11ef023e7c93975bc3d9d87d7df.
Single outer/six-file inner allowlist, fixed public pin/bothP256 signatures,
PE.97 identity and complete package size/hash PASS. Installer85,166,440bytes,
SHA59b898ada6a3867d2c586b8aa7f09581931f9aacff939049cc2cf47b3b6de89d.
Inner transferSHA625ae1d959a7c1a646e8e24e93928a9cb0cc5999092077145423ba3c5d76e592.
Nativehost+renderer match.96 exactly; no audio runtime changes.

Protected.97 dispatch pins final source/owner/artifact digest, successful required
checks and unchanged Windows tree/release machinery. Existing production review
remains. After approval observe SAME release run publicHTTPS/fullEXE success;
ordinary in-app.96->.97. Website labels follow accepted public feed viaW224.
Backend/support admin need NO redeployment. No synthetic production support
messages/accounts created. Owner installed visual/support acceptance still pending.

Protected dispatcher51663219683 SUCCESS from35f44d3a1318421886e170e89f27ab4119a9709f.
Publication51663268704 reuses owner51662608537/source d3dfc3cc exactly.
Current review URL:https://github.com/manufact-test/nomusic/actions/runs/51663268704.
Prepare running at checkpoint; await existing windows-stable-production approval.
After approval observe SAME run until publicHTTPS/fullEXE success, then ordinary
in-app.96->.97 and owner visual/filename/validation/support checks. Do not rebuild,
reissue a second installer, alter backend or change site labels for this release.
