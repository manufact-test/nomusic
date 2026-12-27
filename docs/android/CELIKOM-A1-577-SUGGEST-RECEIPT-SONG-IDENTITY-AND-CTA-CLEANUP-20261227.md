# CELIKOM A1-577 — Suggest receipt identity and CTA cleanup

**Date:** 2026-12-27  
**Base:** A1-576 / Android 100.43 source  
**Branch:** `fix/android-a1-577-suggest-receipt-identity-20261227`  
**Status:** merged into `main` via [PR #176](https://github.com/manufact-test/nomusic/pull/176); included in private owner-signed 100.44 / 24025672; HONOR 50 runtime pending.

## Scope

This package combines the related Suggest receipt/UI defects:

1. Remove the secondary **«Уже отправлена»** label from the main «Предложить песню» button. The in-form result card remains unchanged.
2. Bind every persisted Suggest receipt to the authenticated account, Publisher ID and a fingerprint of the exact song metadata (title, artist and duration).
3. Keep duplicate protection: a confirmed receipt or exact current pending request disables repeat submission for that song, while a receipt from a different song must not block it.
4. Treat `TRACK_PENDING` as an existing request: display «Предложение уже на проверке» and block another POST.
5. Treat `TRACK_CHANGED` as a failed/cancelled attempt, never as a successful submission card.

## Diagnostic basis

The HONOR 50 diagnostic contains one completed Suggest POST for «Нахуй — Зануда»: ID-B was confirmed, the POST reached the server, and the server returned `TRACK_PENDING`; the receipt was stored. This is an existing pending request, not an ID-B failure. The later «Жулики — Не будите спящих» attempt ended with `SUGGEST_IDB_WAIT=STALE_IDENTITY` / `SUGGEST_RESULT=TRACK_CHANGED`; no POST was issued for that attempt.

The receipt lookup previously accepted the status resolver's fallback Publisher ID. A legacy receipt stored only by account and numeric ID could therefore be reused without proving that it belonged to the currently displayed song. A1-577 adds a song fingerprint that deliberately ignores album context, and restricts migration of old ID-only receipts to the exact source-bound ID-A path.

## Compatibility and protected boundaries

- New receipts survive WebView/activity recreation and account session-token rotation.
- Old A1-576 ID-only receipts migrate only when exact source-bound ID-A is present. Metadata/numeric fallback IDs cannot authorize an ambiguous legacy receipt.
- The actual Suggest POST still uses the existing exact ID-B proof and authenticated server path.
- ID-A detection/action gates, ID-B resolver/proof latch, GOLDEN audio, Upload, backend and admin panel are not changed.
- No public release, OTA, Stable update or APK build is included in this package.

## Latest source-only validation

A1-563 run [52160245796 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52160245796) and latest repeat [52161106976 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52161106976) passed Android diagnostic Java-source compilation, ID-A/WebPanel/ID-B regressions, pure-Java suites and protected-scope checks. The only post-APK code/test change is the A1-563 version guard; it did not change Android runtime code. HONOR 50 runtime acceptance remains pending.

## Validation and private APK

The A1-577 source changes were merged with A1-578 into `main` via PR #176 and included in the private owner-signed CELIKOM 100.44 / 24025672 package. Owner-private build [52158702279 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52158702279); artifact ID `17995613039`.

APK SHA-256: `f6c23f76d35673af4e93f176c2c1e85629acfb1f662cdae14ecd3e07dd1bd385`; size **72,638,502 bytes**; install mode `UPDATE_EXISTING` over 100.43. Owner signer remains `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Public Stable, OTA and Floki were not changed.

HONOR 50 runtime acceptance is still pending. Install without uninstalling or clearing data, test the receipt identity and CTA behavior together with the A1-578 cases, then send the full diagnostic TXT.
