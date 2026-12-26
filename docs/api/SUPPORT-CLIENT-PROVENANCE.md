# Support client provenance — shared API

Live readiness26 December2026: extension118 evidence API/admin installed and verified; extension0.4.118 privately delivered. Existing Android/Windows source contract remains compatible.

Extension118 adds optional diagnostics.extension schema1 for both support kinds.
Contract/limits/privacy: docs/handoff/CELIKOM-EXTENSION-118-PRIVATE-SUPPORT-EVIDENCE-20261226.md.
This is private support evidence, independently normalized server-side. It is not
returned through customer ticket APIs or email. Android/Windows do not need to
imitate this extension-specific section; their existing source contract is unchanged.

Live readiness 25 December 2026: shared backend/admin installed and verified; extension 0.4.117 delivered privately; Android client provenance is included in CELIKOM 100.26 and covered by payload tests. Windows client adoption remains pending in its separate chat. See docs/handoff/CELIKOM-SUPPORT-CLIENT-ANDROID-WINDOWS-ADOPTION-20261224.md.

POST /api/v1/support, authenticated with the existing user's CELIKOM Bearer session.
Both kind=general and kind=song add the same TOP-LEVEL field:

```json
{"client":{"platform":"android","version":"100.26"}}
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

Old clients without client remain accepted. Android 100.26 sends the field for both general and song support submissions; payload tests cover both paths. A live end-to-end ticket from the installed phone has not yet been confirmed. Windows binary adoption remains a separate pending task.
