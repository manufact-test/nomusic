Продолжаем разработку CELIKOM Android A1. Это прямое продолжение A1-404. Не начинай с нуля, не меняй архитектуру MAINLINE-1 и не ограничивайся общей диагностикой.

Главная задача: устранить задержку и нестабильное отображение нижнего статуса версии CELIKOM для собственных песен после начала воспроизведения и переходов My Wave ↔ native songs. Владелец наблюдал задержки до примерно 10 секунд. My Wave во время его теста выглядела стабильной. CTA при UNKNOWN по его наблюдению остаются fail-closed.

Сначала прочитай:
1. docs/android/A1-405-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
2. docs/android/A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md
3. docs/android/A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt
4. docs/android/A1-404-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
5. docs/android/A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md
6. docs/android/A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt
7. docs/android/A1-403-SIGNED-APK-AND-PENDING-HONOR50-ACCEPTANCE-20261214.md
8. docs/android/A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md
9. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md
10. docs/android/NEXT-CHAT.md

GitHub:
- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Branch HEAD before this documentation handoff: d10e08351cb45da188ca345ab8f633d1063feae5 (verify live HEAD first).
- A1-404 runtime fix: 3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be.
- A1-404 APK source commit: 18b398f991f1c45063c3a344f60556b51e70ed81.
- A1-404 base runtime: 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- A1-404 source version code: 24025542; preserve UPDATE_EXISTING and verify monotonic/equal-version install semantics.

Already delivered A1-404:
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk
- SHA-256: b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11
- Private unpublished Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92
- Build run: https://github.com/manufact-test/nomusic/actions/runs/49252609069
- Do not delete, replace or publish this A1-404 Draft.

NEW OWNER DIAGNOSTIC — MUST USE, DO NOT ASK FOR REUPLOAD IF ATTACHED
- File: CELIKOM-A1-Diagnostics-1797242061490.txt
- SHA-256: 1919a5541774d7da3e269e88d56b477fc50b2181d2fa9824970b8bbe44af4392
- 297,224 bytes, 3,185 lines; fully read in previous chat.
- CUSTOMER_CURRENT_SONG: 221 events (210 EXACT_TRACK_ID, 10 UNKNOWN, 1 OBSERVER_READY).
- CUSTOMER_VERSION_STATUS: 20 PRESENCE_OK (14 NONE, 6 APPROVED), no PENDING/failure in this export.
- FileInfo: 15 captured requests, 12 bound to current revision.
- No event-level link to revision/ownerEpoch/stateSequence/presence request timing/UI payload.
- Raw diagnostic is not in public GitHub. Search Files for the exact filename and verify SHA before asking the owner anything. If the attachment is not available in the new chat, request only this already-existing file; do not ask the owner to regenerate it.

Critical source finding:
ExitCallsiteWitness.rememberFileInfoRequestTrackId() records requests with prefetchProven=false. claimForNextMetadata() requires prefetchProven=true; claimForCurrentMetadata() requires exact current metadata sequence/revision. A request captured before the next metadata callback may therefore remain unbound until a later exact current request. This is a plausible latency source, not proven. Do not set prefetchProven=true globally or relax exact identity/sequence checks.

Other possible measured delays:
- NativeOwnerControlPlane.customerNetwork is a shared two-thread pool.
- access() may refresh token before the presence request.
- HttpsURLConnection uses 3,000 ms connect and 3,500 ms read timeout.
- customerReply() posts to main Handler.
- NativeCelikomWebPanel posts observer/publication/evaluateJavascript work through UI queues.
Current TXT does not separate these durations.

## What to do now — exact order

PHASE A — verify repository
1. Fetch live branch HEAD; compare to the checkpoints above.
2. Confirm A1-404 source and frozen audio baseline; do not alter audio code.
3. Inspect the current diagnostic exporter and tests. Do not change runtime behavior yet.

PHASE B — add targeted privacy-safe diagnostic trace
1. Instrument existing callbacks only: MediaSession snapshot, FileInfo capture/bind result, presence refresh decision, customerNetwork queue/worker/auth/HTTP/main callback timing, stale callback rejection, WebPanel payload and JS render acknowledgement if safe.
2. Use SystemClock.elapsedRealtime and finite reason codes.
3. Use ephemeral per-process salted digests for MediaSession and Publisher Track IDs. Never log raw IDs.
4. Never log title/artist, account ID, email, tokens, credentials, full URL/query, response body or audio.
5. Do not add polling, observers, network requests, endpoints, permissions or a second song source.
6. Add Java/Node/Python tests for correlation, redaction, bounded volume and exporter behavior.
7. Preserve the 256 KiB DiagnosticSessionBuffer cap and ensure the target test does not drop/truncate events.

PHASE C — build PRIVATE DIAGNOSTIC APK
1. Extend existing owner build workflow/export helper safely for A1-405 diagnostic output.
2. Important: current android-a1-388-owner-build-only.yml is hardcoded to output version 404 and deletes A1-404 owner Drafts during cleanup. Do not run it unchanged. Parameterize diagnostic/final flavor and use a separate A1-405 tag prefix. Preserve the existing A1-404 Draft.
3. Keep package pro.celikom.yandex.nativeclonelab, owner cert 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, UPDATE_EXISTING, no fresh install.
4. Verify ABI, package, signer, source provenance and SHA-256; download APK back and repeat SHA.
5. Create only a separate private unpublished A1-405 diagnostic Draft.
6. Give owner the diagnostic APK and the exact plan in A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt.

PHASE D — wait for one owner diagnostic TXT
1. Owner installs over A1-404, runs My Wave → native A/B → A→B→A → My Wave → native A, at least 12 transitions.
2. Owner records playback-start-to-status-settled time and CTA/label state.
3. Owner exports one TXT.
4. Analyze exact correlation and identify the slow stage. Do not start a blind runtime optimization before this evidence unless a concrete static bug is proven.

PHASE E — minimal measured runtime fix
1. Preserve exact MediaSession → revision → Publisher Track ID association, ownerEpoch/stateSequence guards, fail-closed CTA and single NativeCurrentSong.
2. If exact prefetch provenance exists, add only that proof; never infer from callback order, title/artist or timing.
3. If identity is not yet available, consider a neutral “identity pending” label distinct from API failure; do not unlock CTA.
4. If delay is in customerNetwork, auth/HTTP or WebPanel queues, change only the measured stage.
5. No second source, no polling, no observer, no new endpoint/permission.

PHASE F — full regression and final owner APK
- NativeCurrentSong Java and PublisherFileInfoRevisionCorrelation tests.
- Actual embedded Node WebPanel tests.
- A1-392, A1-393, A1-396, A1-397 and owner packaging guards.
- Diagnostic exporter privacy/capacity tests.
- Full x64 compile.
- Paired original-first ARM13 25/25.
- Clone-alone differential ARM13 25/25.
- Repeat after final code change and record exact source SHA.
- Build one final signed A1-405 owner-test APK, UPDATE_EXISTING, same package/signer, one APK asset, source provenance and downloaded-back SHA-256 verified.
- Keep all releases private unpublished Drafts; preserve A1-404 Draft.

## Required final handoff
- One final APK link and SHA-256.
- Package/signer/ABI/provenance verification.
- Installation instructions (update over existing CELIKOM; no uninstall/clear data/logout).
- HONOR 50 checklist focused on My Wave/native status latency, A→B→A, 12+ transitions, reopen, background/resume and restart.
- Full test/CI documentation.
- Do not mark accepted until actual owner PASS on HONOR 50.

## Strict prohibitions
Do not change MAINLINE-1/frozen audio, Cipher/decoder/AudioTrack, Start/Stop/Restore, audio source/renderer/creator join, Passport/AccountManager, Firebase/NAV17, permissions/system grants, separate account-prompt P0, backend/payment, package/signing identity or unrelated UI. Do not publish anything publicly.
