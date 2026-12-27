# W229 — Windows0.24.100/47: playback-source footer

Owner requested removal of proposal/upload/moderation duplicates below the current
song. Baseline0.24.99 is published (51938543924 SUCCESS) and shown on his screenshot.

Only current-source presentation changes. Remove the moderation suffix/block and
the mapping-only availability fallback from CompactPopup's footer. CurrentSourceMessage
returns only verified playing original or verified playing CELIKOM; unknown/stale/
paused/stopped/disabled states cannot claim an audible source. Existing pause,
connection/update guidance and real failure handling remain intact. Presence
fetching, caches, contribution guards and green result panels inside both buttons
remain unchanged. Do NOT change backend, audio/native, auth or updater mechanisms.

Regression cases cover requested/reviewed/pending/none/approved/checking/error with
original and unknown sources, real replacement, mapping-only, pause/stop, stale/
disconnected/disabled player, and retained button statuses. Keep typography and
support diagnostics from.99 unchanged. Ordinary main/signed owner/independent
artifact checks and existing protected public release; no manual/private installer
substitution. Require exact-source CI/x64/vendors.129/.130/.132/.133, signing,
P256/PE/package/native identity and exact artifact reuse. Record final evidence below.
