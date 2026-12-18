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
