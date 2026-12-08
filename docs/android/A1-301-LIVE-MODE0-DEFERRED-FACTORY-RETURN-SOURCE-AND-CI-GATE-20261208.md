# A1-301 — live #120 mode-0 Child-return / deferred Factory hookup (source + CI gate)

> **Historical checkpoint superseded by A1-302 (2026-12-08).** Since this snapshot, the exact Child Of6 → current Timeline/Source MediaItem join and same-invocation proof-item check were added; the owner worker path now calls the existing file store on the network executor with finite fail-closed outcomes; and the bounded signed Of6/one-hop metadata audit returned no semantic AlbumId/editionId/duration candidates. Latest CI #48014691211 completed JVM + native ARM13 successfully but explicitly returned `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; no owner APK. Read [A1-302](A1-302-MEDIAITEM-CURRENT-IDENTITY-OWNER-WORKER-AND-NAV45-RESULT-20261208.md) for the current state and next task. The publisher-certified `TrackId+AlbumId+editionId+duration` producer is still missing, so the worker is coded but not proven reached with a valid receipt; no sealed MP3 or selected audio proof.

Date: 2026-12-08. Repo `manufact-test/nomusic`.
Branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Direct continuation of A1-300, governed by A1-299 and roadmap A1-204.

## Exact problem and competitor comparison

On BETA108 / HONOR 50 the original signed `lLb.if(...): Ir8` callback was reached but the live `ExitCallsiteWitness` invocation supplied `chooseAtOriginalChild(...,null,null,null,null)` and unconditionally returned the original Child. The 29,379 separate ALT reads were from an unselected producer; `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`; owner heard original AAC.

The retained ChromaSync mode-0 crosswalk (A1-248, A1-299, ChromaSync exact-chain crosswalk) confirms that the bound mode-0 branch constructs and **returns a replacement Child with a Factory** while the separate queue/file bridge supplies exact current object and local file. It does not certify Yandex publisher AlbumId/edition. The new implementation applies only this known role using the EXISTING CELIKOM #120 class-backed coordinator; it does not copy competitor binaries, obfuscated implementation or signature.

## Changes committed on the existing branch

1. `bf3ff4add70d62e4aa8254ff12baaca9ce1b97ad`: new `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/Native120LiveChildFactory120.java`. It validates original invocation-scoped `OriginalChildCallProof`, exact original Track/Album/Source setter Java refs + immutable generation, and signed-derived Child Of6; calls existing host-linked `CelikomMode0SourceFirstChild120.prepareDeferredVerifiedIssuerAtOriginalChild(...)` with a current `Selected` provider and sealed owner-file provider. The `Selected` provider RECHECKS original source epoch, issuer `CertifiedPublisherSource` receipt and current original PeriodID/SLOT_B through `certifiedCurrentQueueAtFirstOpen`; no title/URI or ChromaSync inferred issuer. The local-file provider only consults `Native120OwnerApprovedFileStore.verifiedSignedAsset`; nothing downloads on the player thread. On any failure returns original Child. Exact rebuilt returned Child/Factory is re-inspected.
2. `67d3434a0ae9326b10aa16431dcb991777a87ba3`: `ExitCallsiteWitness` initializes a host-linked owner file store during installation, invokes the new adapter at the **live** original `lLb.if` return under existing signed shape/epoch/proof gates, and returns `liveMode0ReturnedChild` rather than unconditionally returning the original Child. Old reflection with four null dependency arguments removed. Original callback is still proceeded exactly once. `SOURCE_FIRST_BATCH_READ_ONLY=true` unchanged.
3. `0effe3911a8d1bebb89d0e603bfc3d34b2675688`: static source-level regression `test_a1_live_mode0_deferred_hook.py` checking actual return path, exact source/current-queue/issuer/file gates, and absence of player-thread download/PCM.
4. `386b6a48c8073ad0127cbef810aaac65fb28d26c`: CI runs the regression and keeps any BETA audio/private APK export **explicitly blocked**, even though the old four-null no-op is removed, until real issuer+owner file+original active renderer proof. No BETA109, no signature changes, no APK published.

## Evidence checked

- Before these commits, [#47927887388](https://github.com/manufact-test/nomusic/actions/runs/47927887388) completed BOTH `class-backed-120-signed-shape` and `native120-owned-module-compile-only` successfully, exercising synthetic deferred support at code commit `afeaf702`.
- After connecting the live hook, [#47930598189](https://github.com/manufact-test/nomusic/actions/runs/47930598189) `build-diagnostic-module` **SUCCESS**, confirming packaged Java module compiles with new helper.
- [#47930598170](https://github.com/manufact-test/nomusic/actions/runs/47930598170) observer JVM **SUCCESS**.
- After CI-gate commit, [#47930822200](https://github.com/manufact-test/nomusic/actions/runs/47930822200) `jvm-issuer-proxy-contract` **SUCCESS**, and its job log explicitly shows **all three** new `test_a1_live_mode0_deferred_hook` tests passed.
- Native ARM13 `actual-2025-own-lspatch2-disposable-native-arm13` job in #47930822200 was still **in progress when observed**. Recheck it; never count a pending job as success.
- All these are **source/compile/JVM/static**, not an actual HONOR 50 live return, signed-file byte-read by selected renderer, or audible ALT validation.

## Outstanding blocking facts — do not make up success

**Publisher semantic AlbumId / editionId / duration remain independently unproven in production.** `NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration` has no real signed issuer producer. Thus `certifiedCurrentQueueAtFirstOpen` normally rejects `Selected`; the new Factory must pin whole ORIGINAL if the issuer/current Period/queue cannot be proven. The new owner file store has been instantiated and queried in the new bridge, **but no production worker invokes `download(...)` using a signed current issuer-bound grant/session to publish a sealed MP3**. Do not equate store creation, an existing warm URL or synthetic file tests to successful real materialization. A late file must never upgrade original audio after first-open.

A source-level active return path now exists, but **not yet measured on a device**. The user has received no new APK. Real selected `Child → Factory → DataSource → SampleStream → original Renderer` is unproven. BETA108's acoustic fail is still the last device fact.

## Next bounded technical action

1. Check final #47930822200 Android13 native result and inspect only actual failed step if failure. If success, record module/JVM/native gates separately from audio success.
2. Supply the missing **independently publisher-certified** `onCertifiedOriginalSourceWithDuration` issuer caller for exactly original `TrackId + AlbumId + editionId + duration` on current source/epoch without inventing fields. Only once available should the selected provider be expected to return non-null.
3. Then connect a worker-only owner-authenticated current-selection grant-to-`Native120OwnerApprovedFileStore.download` path using the existing `NativeOwnerControlPlane`, full issuer/queue/generation+owner session, and `DeferredResult.downloadLiveSelection()` readiness; invalidate on Next/Stop. A signed URL alone is insufficient; no network/file writes on decoder thread.
4. Add focused live current-object and stale next/queue/issuer/file-negative cases, prove an actual locally sealed file at first-open and actual original selected renderer before any private owner APK request. Existing synthetic `CelikomMode0SourceFirstChild120Test` verifies deferred local file read and original fallback on synthetic CC2/UC2 shape; do not describe it as a phone pass.
5. Apply A1-299's narrow ChromaSync role comparison immediately for any new systemic blocker. Preserve #120/HOST0, original signer/UPDATE_EXISTING, `SOURCE_FIRST_BATCH_READ_ONLY=true`; no PCM/AudioTrack, Windows/main/backend/payment/Chrome Store or public release.

**Current verdict: LIVE_FACTORY_RETURN_SOURCE_WIRED / COMPILED; ISSUER+SEALED_ASSET+SELECTED_AUDIO NOT PROVEN; PRIVATE_APK NO-GO.**
