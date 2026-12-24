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
