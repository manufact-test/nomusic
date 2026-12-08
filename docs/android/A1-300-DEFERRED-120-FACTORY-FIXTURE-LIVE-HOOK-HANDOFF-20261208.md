# A1-300 — deferred #120 Child/Factory bridge fixture and explicit live-hook handoff

> **Historical snapshot superseded.** At this checkpoint the live hook was still disconnected. A1-301 later wired the live #120 mode-0 Child-return/Factory path; A1-302 then added exact current MediaItem identity gating, owner-worker status handling and the bounded signed metadata audit. Do not follow the old instruction below to connect the live hook as if it were still pending. Current state and next task: [A1-302](A1-302-MEDIAITEM-CURRENT-IDENTITY-OWNER-WORKER-AND-NAV45-RESULT-20261208.md).

Date: 2026-12-08. Repository: `manufact-test/nomusic`.
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Pre-documentation code HEAD: `afeaf7027c01a1797cf2460dd3352a064efc2035`. **Fetch the current branch HEAD before edits.**

## Actual work completed in this continuation

The focused ChromaSync mode-0 comparison, as retained in A1-248, A1-299 and the ChromaSync crosswalk, identifies the missing separation between (a) original Child/Factory replacement, (b) current queue/weak-object identity and (c) ready local file. Do not copy competitor binaries, obfuscated classes or signature.

The following **owned #120 isolated source-first support** has been committed:

- `896e87970d3ab5499dae84e59c909e6902deebb7`: add `CelikomMode0SourceFirstChild120.DeferredResult`, `prepareDeferredVerifiedIssuerAtOriginalChild(...)`, first-open/live-selection and pending-download state, `Native120OwnerApprovedFileStore.DownloadReadyListener`, and the focused fixture `deferredResultPinsExactFactoryAndDownloadWindow`.
- `79e50fd5209a67b86434d22708703c5b5bb828c4`: fix the new test method mistakenly inserted inside `main()`.
- `b8321060fa5c8139fd093a6b0c90e1a8ba8b12d3`: fix the fixture field from `bound.originalSource` to the actual `bound.exactOriginalSource`.
- `afeaf7027c01a1797cf2460dd3352a064efc2035`: give the new fixture its explicit fake `UC2` range map and file-URI adapter; using `null` does not independently prove host UC2 shape and correctly fell back to the original child.

Focused workflow [#47927887388](https://github.com/manufact-test/nomusic/actions/runs/47927887388): **`class-backed-120-signed-shape` SUCCESS** on `afeaf7027`, including JVM fixtures (as checked). The separate `native120-owned-module-compile-only` job was still in progress at initial documentation; **check its final result before relying on overall workflow success**. Tests use synthetic host objects; they are not publisher-signed Yandex runtime proof.

## What absolutely has NOT been completed

**The production live hook remains unchanged.** `ExitCallsiteWitness.installOriginalMediaItemChildDescriptorHook` still calls `CelikomMode0SourceFirstChild120.chooseAtOriginalChild(...,null,null,null,null)` for the selection/dependency inputs and ultimately `return originalChild;`. That call can only fall back to ORIGINAL. The new `DeferredResult` coordinator exists and is exercised in JVM, but it is **NOT connected to live `ExitCallsiteWitness`**, not linked to the issuer-selected queue, and not wired to an actual owner-file materialization producer. An attempted code-generation script for the larger live patch failed its matching guard before creating a commit; no partial live patch was merged.

Independent publisher-semantic `AlbumId`, `editionId` and signed original-duration proof remain unestablished. `NativeEarlySourceLifecycleBridge.certifiedCurrentQueueAtFirstOpen` only produces positive evidence if these independent facts, an exact source setter epoch and current Period/queue are actually established. Do not supply fake semantic IDs or promote a competitor queue lookup to a Yandex publisher receipt.

**BETA108 HONOR 50 audible FAIL remains the last device fact:** `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`; 29,379 ALT producer reads are not selected renderer audio. No BETA109, owner APK, listening request or product-success claim.

## One bounded task for the next chat

1. Read `NEXT-CHAT.md`, A1-299 and this document, then A1-294–298, A1-204 and the retained ChromaSync mode-0/queue crosswalk. Inspect the live branch HEAD.
2. **Connect the actual live original #120 `ExitCallsiteWitness` Child-return hook** to the existing `CelikomMode0SourceFirstChild120.chooseDeferredVerifiedIssuerAtOriginalChild` / `DeferredResult` coordinator. The hook must preserve the exact signed Child/derived `Of6`, original Factory and verified original setter generation, return the rebuilt Child rather than blindly returning `originalChild`, and fail closed to ORIGINAL if construction or identity fails.
3. Supply a genuinely current `Selected` from independent issuer TrackId/AlbumId/edition/duration receipt **plus** exact current original PeriodID/SLOT_B/queue and the **returned** Child/installed Factory identity. The current source-only A1-295/A1-296 gate may be reused, but do not assume it returns non-null on the device.
4. Bind this `Selected` to the existing `Native120OwnerApprovedFileStore` and authenticated CELIKOM signed-grant request. Materialize the approved MP3 on a worker, not the decode/player thread. The live `LiveSelection` must reevaluate source/queue/epoch across Next, and the first-open gate must never upgrade original audio after first-open.
5. Add targeted synthetic **negative** tests for returned-vs-donor Child, Factory identity, stale generation, Next/prefetch, missing/late issuer, file not ready/ready and full original fallback; run isolated JVM + module compile/required native CI **before** any APK.
6. If the real publisher semantic AlbumId/edition cannot be certified, report precisely this gate without manufacturing values or running a general DEX census. Follow A1-299: compare only the competitor role corresponding to the concrete remaining failure, at most 1–2 own-only attempts.

No architectural replacement, alternate player, PCM/AudioTrack, signature changes, public APK or edits to Windows, backend, payment or Chrome Store. Keep `SOURCE_FIRST_BATCH_READ_ONLY=true` and owner signer/`UPDATE_EXISTING`.
