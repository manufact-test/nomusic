# External audio transport / Android metadata checks — 16 December 2026

Owner asks to continue actual transfer checks and inspect the new
"not only album" lookup behavior. No runtime, catalogue, auth-policy,
web-server configuration or client-package changes in this audit.

## Exact metadata changes
Pinned Android branch head 14fca69b69a70892abb3d83de147c490fd207783.
7d698b494 adds canonical metadata retries; 3393fb91f adds case and artist-order
variants; d0484a9ea normalizes the NOT_INDEXED reason. Runtime changes in
these commits are NativeWindowSongPresence.java in the Android module, with
Android tests. All four fields (title/artist/album/duration) remain present.
No server/src edits in that branch on the Moscow calendar day were found.
Do NOT bulk-deploy this older Android branch's server tree over main.

Live Application/TrackUploadStatusService have the two already-documented
status-only insertions, not these Java formatting algorithms. Shared numeric-ID
/resolve/audio handlers were unchanged in the prior 87-file live check.
The owner extension's failed attempt already resolved and loaded the initial
MP3 portion; the recorded stall occurred later in the next audio response.
This does not rule out indirect load from any client, which was not measured
as a causal factor here.

## Independent external test
Short-lived canonical audio descriptors for the affected 132465315 MP3,
using an already entitled/verified/unrevoked media session and the normal
AudioController authorization on every GET. No browser token rotation,
account/session/trial creation or catalogue/media write. Only the ephemeral
signed media descriptor was exported, RSA-OAEP encrypted to a one-use Work key;
private key and URL config removed. URLs/session IDs were never printed.
First descriptor attempt 49893454133 failed before producing a grant;
corrected normal media-session gate 49893927213/job 153761991007 succeeded.
Media validation uses refresh expiry, not a requirement to rotate another
browser's access token; the normal entitlement/deadline guards are retained.

Work tested fresh and reused connections requesting HTTP/1.1 and HTTP/2,
64 KiB, two sequential 512 KiB ranges, and the complete 7,124,158-byte file.
Negotiated client-side versions 1.1 and 2. Seven transfers fully verified
status206/Content-Range/ETag/length/SHA256. Both full-file hashes exactly match
the catalogue SHA256, 8283322760ed2a02ba9b36b8e4e8fda7d78189f1e22866384f5b904399eac7fc.
Complete-file transfer times on reused connections 0.356014 / 0.273645 s.
Reused-range response headers arrived in 0.0982–0.137661 s; bodies completed
in 0.155838–0.221759 s. No sustained audio-body stall reproduced on this route.

NOT an 8/8 pass: first H1 request yielded no body and missing parsed metrics
with a short 4-second connect budget. The original per-request error was not
retained and the curl batch later succeeded. Treat that one case as incomplete,
not proof of a server defect or a passing test. Fresh public config control
with an 8-second connect budget: four HTTP200 successes; TLS establishment
2.044–3.281 s. These fresh-connection latencies include the Work proxy route.

Limits: Work has an outbound proxy, different from the owner's VPN/ISP.
Client-negotiated HTTP2 does not independently establish the proxy's upstream
protocol. Successful reuse/full files do not rule out intermittent Nginx or
owner-path failures. No old/new Nginx A/B, packet-loss/slow-reader reproduction
or matched owner TLS trace was completed. Do not blame the security update
or declare the original symptom fixed on these results.

Sanitized timings/byte-progress evidence:
evidence/CELIKOM-EXTERNAL-AUDIO-TRANSPORT-20261216.json.
Next useful evidence is partial-body progress/connection timing in the actual
owner failure or a controlled isolated server-version comparison. Existing
extension exports retain only completed ranges; no new package authorized
or produced in this diagnosis.
