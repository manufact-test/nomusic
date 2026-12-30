# Extension 0.4.122 — current-player duplicate identity, 30 December 2026

Private owner 0.4.122 delivered — 30 December 2026. Real-song acceptance pending.

ZIP: https://celikom.com/downloads/extension/celikom-extension-0.4.122.zip
Source 6a9f85e859973a05078d5924ea6f3fa3ecf57e03; build 52825068316 attempt 1.
2530921 bytes; SHA256 b85a2547ff9b3e0052192d57d876f45bc9fdce23e2b1ee5533153f98b8fb2f0f.
Independent protected spool verification 52825241992 / job163520832943 SUCCESS.
Approval/delivery commit d722318053240bd959e1d1cfef39adeba6eba82e.
Delivery 52825459538 / job163521578772 SUCCESS: trusted approval/spool and exact
root owner receipt, versioned/latest authenticated HTTPS200 full size/SHA256 and
anonymous401. public_stable remains null; no Store/customer release.

Exact final source QA: extension scoped 52825068263 / job163520239030 SUCCESS
(606 tests, build/manifest, global lint, security/checksum, explicit real Chrome
popup, actual DOM duplicate/hidden title links, native decoded media and upload/
promo recovery). Support regression 52825068308 / job163520237451 SUCCESS
(PHP/private evidence roundtrip, same extension suite and full native support UI).
Artifact run's separate ambient native step was still running after spool/delivery;
not claimed passed. No virtual Chrome repair performed. Initial intermediate
source 0e578a6a118b82a1ee18a56ca4805c7369bc1222 is NOT the approved ZIP.

Owner's 0.4.121 diagnostic showed a healthy bridge/controller and a playing original,
while two catalog IDs tied on title, artists, album, duration and artwork. Neither
could be selected, leaving track.id null and preventing upload. This was an identity
ambiguity, not a confirmed player crash or VPN failure. Raw owner diagnostic and
private account/session data are not committed. Whether the duplicates differ in
censorship is unknown.

Windows comparison: w60/current-source-refresh reads the exact current entity ID
from its native player integration. Browser adapter uses catalog/DOM metadata;
Windows hooks cannot simply be copied into the browser.

Correction only in browser identity selection: when catalog results are ambiguous,
read the visible title links within the existing current-player root. Exactly one
same-origin track ID must remain, with exact current title, compatible artists in
both Media Session and visible player metadata, catalog duration within 1.5s, and
score within the existing tie window. Select that catalog candidate and retain the
current-player evidence. Hidden/foreign/list/route links, conflicting IDs, unrelated
text, missing artists/duration or weak candidates cannot resolve a tie. No cached
previous ID fallback. A changed duplicate link cannot relabel a resource already
bound to the other tied ID before the native source changes. Source/currentSrc and pending-resource/metadata guards remain
in force. Unknown identity still leaves original audible and upload unavailable.

No new delay, pause/seek/reload, UI wording/layout, permissions, server/API/auth,
Android/Windows changes or Store/customer publication. Prior 121 hidden upload ID,
120 exact copy, popup draft behavior, support privacy and playback protections stay.

Local validation: 606 extension tests passed, including duplicate-second-ID
selection, refusal of unsafe evidence and source-refresh protection; production
build/manifest/security passed. Added actual DOM duplicate/hidden-link case to the
existing native Chrome media regression (synthetic audio only). Local Chromium
wrapper has no executable; no repair attempted. Full native CI passed before
private promotion (receipts above). Actual owner's song in Yandex still requires owner confirmation;
a passing synthetic DOM test does not establish that every page exposes this link.

Verified owner-only URL:
https://celikom.com/downloads/extension/celikom-extension-0.4.122.zip
