# Support client provenance — shared API

Live readiness24 December2026: shared backend/admin installed and verified; extension0.4.117 delivered privately. Android/Windows client adoption remains for their separate chats. Read docs/handoff/CELIKOM-SUPPORT-CLIENT-ANDROID-WINDOWS-ADOPTION-20261224.md.

POST /api/v1/support, authenticated with the existing user's CELIKOM Bearer session.
Both kind=general and kind=song add the same TOP-LEVEL field:

```json
{"client":{"platform":"android","version":"100.24"}}
```

platform is exactly extension, windows or android. version is the running CELIKOM
application version (not Yandex/OS/module),2–4 numeric dot-separated components,
optional .r numeric revision. New clients send it on EVERY support submission,
including ordinary text-only messages. It is self-declared diagnostic context,
not an identity/permission/entitlement decision. Unknown client fields discarded;
invalid platform/version rejected400. No session/auth/installation changes.

Existing message, request_key, kind, report contracts stay in place. Keep the same
request_key and identical client/body/report during retries. Do not retry with a
new version/platform under an already submitted key. A changed payload is rejected.
Song report.version must equal client.version;2-component Android versions are now
accepted. report.track/category/diagnostics remain allowlisted and bounded.

Windows keeps general diagnostics (the existing WindowsSupportDiagnostics shape)
and song report.diagnostics.windows unchanged; add client independently in both
SendSupportAsync and SendSongSupportAsync. Android adds client in MobileActions.support
before the target!=null branch. Do not modify audio, song identity IDs, updater or
account authorization for this task.

Extension117 sends client from runtime.getManifest().version for general/song.
Its existing general support_diagnostics envelope is now retained after server
allowlist sanitization; optional ordinary technical data may use this shape:

```json
{"schema_version":1,"version":"100.24","diagnostics":{"paused":true,"trace":[]}}
```

Do not put the Windows-specific diagnostics shape into support_diagnostics. Never
send passwords, OTP, signed URLs, cookies, tokens, arbitrary device logs/identifiers.
Body limit remains16000 bytes; existing Android8KiB request bound remains unchanged.

No DB migration. New source metadata goes into existing private report_json.
Admin ticket list and card show application/version and existing request kind;
private JSON download includes source. General technical envelope is not exposed
through customer thread or emailed. Historical tickets: known Windows markers can
be identified; unmarked Android/extension/general records say Источник не указан.
Never infer platform from version number or rewrite historical user records.

Old clients without client remain accepted. This readiness does not mean Android
or Windows binaries already send the new field; their separate chats must adopt it.
