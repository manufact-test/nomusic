# Shared backend changes — 16 December 2026 (Moscow date)

Owner asks what actually changed today, not merely how buffering fails.
Read-only full live audit 49890990153/job 153751645708 SUCCESS and
system-history audit 49891329128/job 153752852626 SUCCESS.

Confirmed chronology (Europe/Moscow):
- 00:23:27: two status-only additions deployed by 9a7c8fad6/run 49650784524:
  GET /api/v1/tracks/version-status-by-metadata and resolveMetadata() in
  TrackUploadStatusService. Exact removal of these additions restores the
  previous Application.php/TrackUploadStatusService bytes (earlier audit).
  The extension uses /resolve with a numeric Yandex track ID, not this new
  metadata status route. Do not equate Android metadata mismatch with the
  extension decoder's audio body starvation.
- 06:15: public API monitor 49708362922 failed twice from a GitHub runner,
  all three checks transport_or_invalid_json/status=null. No precise
  network/root cause recorded; this is not proof of an evening API failure.
- 09:28:27–31: dpkg records upgrade nginx and nginx-common from
  1.24.0-2ubuntu7.21 to 1.24.0-2ubuntu7.23. Nginx stopped/started in systemd.
  This IS a shared infrastructure software change absent from extension
  version/source comparisons. The initiator was not established by this
  audit; do not assume it was Android work or unattended upgrades.
- 21:34–21:35: A1 catalogue read-only attempt first failed PHP parsing,
  corrected run 49873653555 completed SELECTs and rolled back. Successful
  database phase 18:35:38–41 UTC, about three seconds; no writes in payload.
- 22:27: owner export captures mid-song body stall in extension 0.4.101.
  Later signed checks and owner 111/222 comparison are documented in
  CELIKOM-EXTENSION-101-AUDIO-STALL-AUDIT-20261216.md.

Full live comparison: 87 baseline PHP/config/entry files; 83 identical, none
missing. Four differences: two exact status insertions above, config/app.php
modified 24 Nov, Mp3DecodeValidator.php modified 21 Nov. ResolveService,
PdoCatalogRepository, AudioController, auth and Range/response implementations
match baseline. Nginx/API-site/PHP config mtimes are old; .env last modified
25 Nov. PHP-FPM running since 12 Dec. Current HTTP config has replacements,
auth/entitlement enabled, maintenance=false, minimum extension 0.4.0.
No source version bump or playback-related app deployment found today.

Read-only catalogue check: all seven affected song mappings still approved,
active/version 2, gain 0.0, disabled_at null. Their creation/approval and
track metadata update timestamps predate today (latest 9 Dec). No moderation
audit rows today, including affected mappings. This establishes database
state/history observed, not an absolute guarantee against unlogged manual
writes. No full media-file SHA scan was performed in this audit.

All 158 Actions runs for the UTC day were inspected. Android builds/tests
run on GitHub ubuntu-latest/ubuntu-24.04-arm, not the production Floki host.
Windows Yandex watchers report 5.131.0 already supported and skip delivery.
Do not attribute production VPS resource exhaustion to these Android builds
without other evidence. Other chats continue using the shared maintenance
request; their completed/pending payloads must not be overwritten blindly.

Ubuntu's official package changelog was retrieved read-only from:
https://changelogs.ubuntu.com/changelogs/pool/main/n/nginx/nginx_1.24.0-2ubuntu7.23/changelog
It lists .22 changes to send_chain/output/write-filter handling and .23 TLS
keepalive event-handler handling, among other security fixes. These are
relevant code paths to investigate, NOT proof of a regression or justification
for downgrading the production security package.

Current conclusion: there WAS a common web-server update today. Earlier
"unchanged handler" answers checked too narrow a layer. No evidence yet
connects this update to the later client/VPN body stalls; owner reports daytime
success, so timing alone cannot establish cause. Preserve working clients,
auth and catalogue. Next proof must compare actual stalled transfers/protocol
or reproduce old/new package behavior in isolation, not rewrite player logic
or rollback production from chronology alone. No runtime/config/database/media
write or new client release was made during these audits.
