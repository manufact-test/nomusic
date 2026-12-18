# W219 — signed CELIKOM update blocked by unknown Yandex state

Owner .90 screenshot after .91 publication: installer available but
InstallUnavailable message. Code-level deadlock identified in .90 AND .91:
GetStableUpdateInstallContext permits PlaybackStateKnown only for native
Active/NotInstalled. After official Yandex5.132 update the .90 module inspection
is Changed; app update that should repair support is blocked before launch.
This scenario was missed in the .91 acceptance checks.

Minimal fix .92/seq39: when independent Windows process inspection confirms
Yandex absent, vendor compatibility is not a requirement for SIGNED CELIKOM
application installation. Keep no-live-native-heartbeat, process absent, no
installer/integration/probe busy, strict P256/package verification and recovery
checks unchanged. Process enumeration errors remain fail-closed as running.
No vendor approval bypass: native install still requires exact vendor pins;
no Yandex file/backup/source/decoder/queue changes by this policy.

Regression explicitly passes UNKNOWN native state with Yandex absent, proves
fresh heartbeat, running/unknown process and installer busy remain blockers.
This fails under previous helper and passes only after decoupling.

Already installed .90 cannot be repaired remotely by code inside a new EXE:
its old pre-launch policy still blocks. Owner needs ONE standard signed .92
installer launched OVER existing app, no uninstall or data reset, after ordinary
Yandex close. Provide direct current-stable installer link after verified
protected release. Future .92→new app updates must remain usable even when the
next Yandex version is not yet recognized. Do not promise .90 self-fixes.

.91 remains published until .92 full source CI/signatures/hash/PE/protected
publication succeed. Never replace immutable .91 bytes or bypass production
review. Release source and proof to be filled after successful checks.

Final source99151cfb60006c0f6d5eeb84785486fe2d34c5b3, signed owner50250061522
SUCCESS. Transfer17206675547 artifactSHA
31576b785658aa7ca604b75ca8f8f30b1a23048b0fc332eb732c8a543484a13c.
Installer85,163,065 bytes SHA
5273829294b3bb40004d4198eada09b4f7e5b3831a5fdbb0483b3734bf451446.
Downloaded independently: outer/inner hashes, six-file transfer, fixed key pin,
both P256 signatures, package bytes, real PE0.24.92.0/Product0.24.92, exact
source host/renderer hashes PASS. Local19 signed-package contracts PASS.

General50250061455,x6450250061698,.12950250061482,.13050250061807,
.13250250061790 SUCCESS. W15 new scenario PASS601 contracts on actual Windows.
Integration50250061646 attempt1 failed ONLY unchanged W110 in-process pipe
handshake race: client completed before WaitForConnectionAsync, IOException
'The pipe is being closed' at testline264. Same known CI-only timing seen in
previous releases. Reran failed Windows job only, no source/assertion weakening.
Require successful final integration attempt before production.
One-shot windows-ota-92 dispatcher waits for all exact CI and reuses owner bytes.
Keep existing protected production review and immutable .91/.92 bytes.

## Final release checkpoint —18Dec2026

ALL exact-source checks SUCCESS: CI50250061455, integration50250061646
latest attempt2(601 W15/39 Supervisor), x6450250061698, .12950250061482,
.13050250061807, .13250250061790, owner50250061522. Test retry changed
no code/conditions. Exact package/P256/PE/source checks recorded above.
Dispatcher50250730188 SUCCESS from4ec75ca3525ba51ef3dd91315c6bfa7667408a52.
Actual protected publication50250972898 prepare SUCCESS (reused exact owner
bytes), stage154986324395 WAITING windows-stable-production review.
Review:https://github.com/manufact-test/nomusic/actions/runs/50250972898
Do not rebuild/redispatch/bypass review. After owner approves observe SAME run
public HTTPS fullEXE+P256 SUCCESS and canonical .92/39. Then update website
label.91→.92 and give direct verified stable EXE URL for one overlay install.
Owner should close Yandex normally, exit old CELIKOM from tray if needed, run
.92 installer OVER existing app; never uninstall/reset settings or manipulate
native backup files to bypass the .90 gate. AppId and install directory remain
unchanged, user profile stays outside installation payload.

.92 actual owner install/audio is unconfirmed. Fix resolves code-level update
deadlock; it does not remotely change already installed .90.

Production50250972898 now SUCCESS, including public HTTPS full package checks.
Canonical .92/39, root accepted.json/public feed agree (audit50253010915).
Follow-up owner-requested broader updater audit found complete-.part Windows
handle deadlock; W220 fixes it in separately signed .93/40 without changing
.92 immutable bytes. See W220 for exact build/checks and next publication.
