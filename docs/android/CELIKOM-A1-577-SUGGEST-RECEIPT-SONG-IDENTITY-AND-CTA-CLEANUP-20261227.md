# CELIKOM A1-577 — Suggest receipt identity and CTA cleanup

**Date:** 2026-12-27  
**Base:** A1-576 / Android 100.43 source  
**Branch:** `fix/android-a1-577-suggest-receipt-identity-20261227`  
**Status:** source changes staged for source-only validation; no APK built.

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

## Validation

The source-only A1-563 workflow is configured for this temporary branch. It runs Java/JVM and protected-scope tests without producing a CELIKOM APK. The branch is held out of `main` because a push to `main` triggers the owner-private APK workflow. Merge to `main` and APK creation remain on hold until explicit approval.
