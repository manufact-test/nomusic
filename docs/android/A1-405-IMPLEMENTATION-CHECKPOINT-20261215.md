# CELIKOM Android A1-405 — implementation checkpoint 15.12.2026

## Status

P0 regression remains OPEN / NOT ACCEPTED. No new APK was built or delivered in this checkpoint.

Repository: manufact-test/nomusic  
Branch: experiment/android-a1-405-combined-owner-honor50-20261214  
Code checkpoint: bf2eb3839369ed33a079ab0e9b9f72e1154e68e9

## What changed

### FileInfo identity correlation
- Separate weak-reference identity maps for Retrofit Call, raw OkHttp Call and Response.
- Exact delegate Call instances can map to the same Request without false conflict.
- A single Call or Response object cannot be rebound to a different Request; conflicts invalidate both sides.
- No URL, Track ID, time, response text or ordering join.

### Runtime boundaries
- Hook OkHttpClient.newCall(Request) and capture the returned raw Call.
- Hook raw OkHttp Call.enqueue/execute and callback onResponse to associate exact raw Response.
- Associate raw Response with the exact Retrofit Response constructor/body boundary.
- Keep the original constructor invocation single-shot and diagnostic hooks fail-safe.
- Latest change: hook Retrofit Call.enqueue/execute and push the exact Request around that later execution. Retrofit returns Call from the API proxy before OkHttp normally creates raw Call; scoping only the initial proxy invocation was insufficient.

### Tests
Actions #49565222754 — SUCCESS on bf2eb383:
- 247 state/current-song/stale-action/version cases.
- PublisherFileInfoRevisionJoin tests.
- FileInfoCallResponseCorrelation tests.
- FckOkHttpCallContract tests.
- 90 trace/correlation/privacy/dedup/buffer cases.
- 9 diagnostic policy checks, 16 strict Track ID link cases, 4 FileInfo proxy resolution cases.
- Embedded WebPanel A-B-A/Wave(12), reopen, restart, checking and fail-closed CTA scenarios.
- A1-392, A1-393, A1-396, A1-397 regressions.

Actions #49564414129 — SUCCESS on 514d8bb5:
- Pinned signed XAPK verified.
- Seven ephemeral private targets generated.
- Android module javac compile BUILD SUCCESSFUL.
- Cleanup removed generated sources and build output.
- No APK output.

Actions #49565222855 — compile-only on bf2eb383:
- Completed SUCCESS: BUILD SUCCESSFUL, cleanup complete, NO APK.
- Must fetch final run result before proceeding.

Actions #49565222922 — push workflow:
- validate-private-target-generators SUCCESS.
- build-and-deliver SKIPPED.
- No artifacts; no APK built, signed, installed or delivered.

## Important negative producer result

The narrow signed-original MediaItem-to-MediaSession audit in #49564414129 returned MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN. This is a negative semantic result despite the workflow being green. The producer ThreadLocal frame is still temporary and does not prove a later asynchronous FileInfo Request's MediaItem.

The exact producer → async FileInfo/MediaSession handoff remains unresolved. Do not weaken semantic gates or invent identity. Use a proven exact source-level handoff or remain UNAVAILABLE.

## Next tasks

1. Latest compile #49565222855 is complete and green; do not rerun without a code change.
2. Verify real FileInfo Request → Retrofit Call → enqueue/execute → OkHttp newCall → raw Call → callback/execute Response → Retrofit Response constructor/body mapping.
3. Keep exact object identity, weak references, bounded lifetime and conflict invalidation. Add/retain negative method-not-found, missing, different, conflict and collected-reference tests.
4. Close producer → async MediaItem identity only through an exact proven original object/field/request path. No broad repeat scans; existing audit result is negative.
5. Restore Stage B current-source setter and actual CELIKOM audio replacement. Investigate ORIGINAL_NON_OF6_RETURN and DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING. Do not touch frozen audio pipeline.
6. Run full Java/Node/WebPanel/A1-392/393/396/397/provenance/source compile regressions.
7. Only after all technical gates pass, obtain new explicit owner approval for one APK. VersionCode > 24025542, same package/signer, UPDATE_EXISTING only. No Release/Draft.
8. Owner acceptance on the existing HONOR 50 is mandatory; Redroid/JVM pass is not device acceptance.

## Protected scope

- Existing branch only; no new branches or merges.
- Account / Passport P0 stays unchanged and out of scope.
- A1-404 stays untouched.
- Frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 remains frozen.
- No backend/payment/Firebase/permission/package/signer changes.
- No raw owner TXT, IDs, track titles, object addresses or private vendor data in Git.

