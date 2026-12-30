# W223 — Windows0.24.95 shared account bonus display,20December2026

Owner requested review of newly visible referral code infrastructure, then
explicitly authorized the Windows update and release before payment activation.
Baseline public/owner accepted0.24.94/41. Candidate0.24.95/42.

Windows previously read only the song fields and registration count. Referral
feature enablement exposed existing create/copy actions; it did not implement
the friend balance display. Compact benefits now consumes optional friend_rewards
and combined fields from the same authenticated /rewards endpoint as extension.
Separate earned/current-month/carry rows for songs and friends, with total/cap40.
No multiplying counts by the current policy: historical amounts come from server.
Legacy missing friend fields show unknown/unavailable, not a made-up zero.
Malformed counts, balances, category caps or combined totals retain the previous
confirmed account display via existing error handling. Account reset clears all
three text blocks; existing account epoch rejects late responses after logout.
Each label measures wrapped text height using the actual account content width,
and the accordion reserves that same height. Referral generation/copy remain
explicit user actions. Reset also re-enables the code action after account change
while code creation is pending; a stale response cannot leave the new account
button disabled. Removed obsolete unconditional payment-unavailable text.

No provider/checkout activation or entitlement/audio/native/restart changes.
Payment application is owned by shared backend; this UI reports server balances.
Current provider acceptance/redemption remain pending the separate payment work.
No production users, invitations, payments, credits or financial settings created.
Customer-stable approval metadata remains0.24.94 until verified publication.

Validation: nine new presentation assertions cover separate balances, historical
rate changes, zero vs absent, row structure, malformed totals/caps/negative values.
Local contract/build checks and exact-source Windows/installer CI recorded below.
Do not claim installed Windows acceptance until owner checks the released update.

## Exact-source candidate verification

Source853c31b91847b4f2b5330184c654a48fc211b9b6. All required exact-source checks
SUCCESS: CI50613281610, integration50613281684 (621 W15 /39Supervisor), x64
50613281608, Yandex.12950613281607/.13050613281600/.13250613281631.
Signed owner build50613281588 SUCCESS. Release publisher static gate50613194997
SUCCESS for unchanged release machinery from parentd6752a8. Local lint, foundation
validation, security gate,22W15/package tests and33complete release-contract tests PASS.
First owner attempt412b5dc stopped before build on mismatched dispatch defaults;
fixed version/sequence defaults (no test weakening). Final source includes reset fix.

Independently downloaded artifact17361046910, outerSHA
 a82d73c260e41ab563ee80473963749a21629da80d61c946beb403fd61f84ff1.
Single transfer member/six-file inner allowlist verified; fixed public pinSHA
46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95,
latest/immutableP256 signatures, version95/sequence42, installer PE identity,
package size/hash PASS. Installer85,163,066bytes, SHA
50c2e610e622cfc02152e0bffff5ad305fb1d98797522cc8dfda3528c0bda657.
Inner transferSHA8a0f21be29bc88c9970469a44aee88ee4120dbef4b48fb1b2e7876f768e858c7.
Nativehost9be7bff0e648e690af12c2de1d48935a0c08d1af41ca4c122844ba88cd022cd0
and renderer8a245e7d2e23e2aa227a883624e60c283af1c640ee92c7caa43f84e7c64debff
match live.94 exactly. No owner installed/display/acoustic acceptance claimed.

Protected.95 dispatcher reuses this exact successful owner build and verifies
source ancestry, unchanged entire Windows tree/release machinery, all successful
checks and artifactID/digest. Existing windows-stable-production review remains.
Before approval/publicHTTPS proof, public latest stays.94/41 and website labels
stay.94. After approval observe the SAME publication run through successful public
HTTPS/full installer hash verification, then update website3version labels and
ask owner to use ordinary in-app.94->.95 update. Do not rebuild or manual-overlay.

Protected dispatcher50613776486 SUCCESS fromdd09c2eeb40e8961e0a563aa1ca105f5a7a8ad76.
Requested publication50613813432 (workflow_dispatch), reusing owner50613281588.
Review/run URL:https://github.com/manufact-test/nomusic/actions/runs/50613813432.
At this checkpoint prepare is running, publication not yet live. Await existing
windows-stable-production approval; observe the SAME run after approval.

## Owner text correction — supersedes first unpublished candidate

Owner supplied extension screenshot and requested complete equivalent wording.
Old promotion50613813432 CANCELLED before stage/publication, via exact-run
cancellation workflow. Public latest remains.94. Do NOT approve/reuse old.95
owner50613281588 for this final request. Version.95 has never been public; next
owner build revision4 supersedes its earlier private-only artifacts.

Final UI retains all screenshot lines, including `Срок скидки начнётся с оплаты.`
Songs/friends each show earned,current,carry even at confirmed zero; zero-song
call to contribute remains below those rows. Friend text explains qualification
on first confirmed payment. Combined section explains40% total, independent20%
category ceilings and indefinite carry. Windows order matches extension:
songs,friends,total,registration count,code/actions. Every label wraps with measured
height. No hardcoded per-award song rate is invented: API exposes server-earned
amounts and shared commercial category ceilings. Current friend rule may differ
from historical earned credit; totals never reconstructed from counts.
Additional assertion checks full explanations; expected622 W15 /39Supervisor.
All exact-source checks and independent package verification must run again.

## Final full-text candidate verification —20December2026

Source995e75fbc8a0c95d83f19fcb994d707c035af8f9, owner build50635937430 SUCCESS.
All exact-source checks SUCCESS: CI50635937468, integration50635937503
(622 W15 /39Supervisor, zero compile warnings/errors), x6450635937858,
Yandex.12950635937493/.13050635937416/.13250635937491. Local33release tests,
lint/foundation/security PASS. This supersedes ALL earlier.95 package identities.

Independently downloaded transfer artifact17370211394, outerSHA
69f06ed0798d476e0b08d56d272d7a68f105c666ad59859c438cd768d3111607.
Single outer member/six-file inner allowlist, fixed public pin, bothP256 signatures,
PE.95 identity and complete package size/hash verified. Installer85,164,959bytes,
SHAa25ce4c0a63fcba2857923b9830f8da419cbd5c858419d209599edaf1e94f544.
Inner transferSHA8d15e7b1fd4a9464bd9526268024a7d58acb37798fa63ebec5cff65cf1555de3.
Nativehost+renderer match live.94 exactly (hashes retained above).

Updated protected.95 dispatcher pins final995e75f/source50635937430 only.
Old publication50613813432 is completed/cancelled, never approved/published.
Await the new publication run's windows-stable-production review. After approval,
verify SAME run publicHTTPS/fullEXE success, update website3labels, then ordinary
in-app.94->.95. Do not approve/reuse old.95 candidates or rebuild signed bytes.
Owner installed visual/clipboard acceptance remains pending actual update.

Final dispatcher50636413382 SUCCESS fromec222c61fc396632febada05f9063f08255750c0.
Final protected publication50636444522 reuses owner50635937430/source995e75f.
ONLY current review URL:https://github.com/manufact-test/nomusic/actions/runs/50636444522.
Prepare running at this checkpoint; publication not yet live. Continue SAME run
through existing windows-stable-production approval and publicHTTPS success.

## Approved publication —20December2026

Owner approved final50636444522. Stage156246909448 SUCCESS; public customer
HTTPS156247516351 SUCCESS at14:24:42UTC/17:24:42Moscow. Full publicEXE and
both manifest signatures matched final source/size/hash. Independent live latest
returns.95/42 and exact finalSHAa25ce4c0a63fcba2857923b9830f8da419cbd5c858419d209599edaf1e94f544.
No rebuild, no old.95 artifact reuse. Ordinary in-app.94->.95 is available.
Website three text labels.94->.95 queued using pinned old/new file hashes,
atomic replace/private backup/PHP syntax+render validation. Download URL unchanged.
Owner installed visual/clipboard acceptance is still pending actual update.

Website label deployment50637542504 SUCCESS fromec7520c01ec8e79f736f248e633855e2eb993549.
Pinned atomic source.94->.95 replacement and live PHP render verify all three
.95 labels with same stable download URL PASS. Runtime file newSHA
ae864fa098e1f131f423e9095ecef51540db07f1b23419d2bfdbd7e68c33656b.
Published Windows.95/42 and website labels now agree. Next check is owner's
normal in-app update and visual/copy confirmation; no physical acceptance yet.
