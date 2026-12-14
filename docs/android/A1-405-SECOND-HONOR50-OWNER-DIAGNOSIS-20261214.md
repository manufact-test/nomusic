# A1-405 — второй HONOR 50 diagnostic checkpoint (14.12.2026)

## Источник
Owner TXT `CELIKOM-A1-Diagnostics-1797268761784.txt` SHA-256 `1b16a25639ae08e44170a6f1570fc0dcd07833d6c762b3a74bc96036ab5e4038`, 413590 bytes, 3314 lines. Raw TXT remains private and is not committed.

## Подтверждённое
- 412 CELIKOM_SONG_STATUS_TRACE records; 10 FILEINFO_CAPTURE, 9 FILEINFO_BIND BOUND, 24 FILEINFO_BIND NO_MATCH.
- 16 PRESENCE_REQUEST STARTED, 17 HTTP COMPLETED in retained bounded trace, 12 callbacks APPLIED and 5 STALE_DROP. Some HTTP events from head/tail gap do not pair 1:1; do not infer missing requests from counters.
- FileInfo capture after the first observed MediaSession snapshot of a revision took: rev 3 ~643 ms; 4 ~440 ms; 5 ~608 ms; 6 ~123 ms; 7 ~263 ms; 8 ~4611 ms; 9 ~82 ms; 10 ~4964 ms; 11 ~546 ms. Revision 1 lacks capture in saved trace; revision 2's beginning lies in a lost-events gap. These deltas are from first retained MEDIASESSION_SNAPSHOT, not necessarily actual playback start.
- HTTP 69–306 ms in retained records, UI WebView eval milliseconds. Main delay is waiting for publisher-initiated FileInfo, not network/UI.
- Five stale drops follow revision changes in the retained trace, so stale protections must remain.
- Every captured FileInfo request is PREFETCH_UNPROVEN; one additional request while rev 9 was active (different publisher digest) did not bind. It cannot be assigned to rev 10 without proven next-song callsite.
- Prefix/tail session loss 126 events/19127 bytes; cannot assign named `Букер — Новогодний` to a hashed revision. The user reports two owned songs resolved slowly in My Wave and that this song never resolves. Owner note is user observation, not verified song identity in the TXT.
- Account prompt not reported by owner in this round; absence of complaint is not a test PASS.

## Second pass — read-only instrument / buffer hygiene
No safe exact alternate Publisher Track ID source is proven. DO NOT synthesize identifiers or infer from metadata, title/artist, album, time, or order. Therefore this pass does not claim to resolve the indefinitely unbound song.

- Keep same current-song, FileInfo and backend presence behavior.
- Add revision-scoped latency anchor: when the original FileInfo capture is actually BOUND, trace `FILEINFO_IDENTITY_WAIT` with measurement band and elapsed time. No polling, timer or extra network.
- On the **existing** diagnostic export control, trace `OWNER_EXPORT_SNAPSHOT` with the current revision, salted MediaSession/Publisher digests, and BOUND or WAITING status. No song names/raw IDs.
- Drop repeated ordinary CUSTOMER_CURRENT_SONG IDENTITY log lines from playback callbacks; keep only changes in revision / presence/absence to protect finite diagnostic tail.
- Existing old answer / ownerEpoch / revision guard, fail-closed CTA, frozen audio, owner signature and Account/Passport remain intact.
- Java/Node/Python/Gradle and signed combined owner APK with REDROID startup must pass.

## Next owner test
- Install the NEW single APK using UPDATE_EXISTING ONLY; no uninstall, cache clear, logout or account changes.
- In My Wave, **while `Букер — Новогодний` is actually playing and the lower status is still waiting**, press the existing diagnostic export button once. This places `OWNER_EXPORT_SNAPSHOT;outcome=WAITING` on that exact revision. Send that TXT. This is crucial: export after switching away cannot identify the failing track.
- Optionally compare 1 successful owned My Wave track and 1 album track, each with a separate export; their metadata remain private.
- If an Android Account/Passport permission prompt appears, do not approve it; report separately.
- A1-405 remains PARTIAL / NOT ACCEPTED. This diagnostic pass is not the final fix for absent FileInfo.
