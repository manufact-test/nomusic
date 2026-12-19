# CELIKOM Android A1-478 — exact previously-patched FileInfo restoration at explicit Stop

**Owner-only experimental test, 19 Dec 2026. Do not mark audible P0 fixed without HONOR 50 listening.**

Source branch: `experiment/android-a1-478-stop-dto-revoke-v24025603-20261219`. Base A1-477 document and full live acoustic proof:
`docs/android/A1-477-HONOR50-24025602-FIRST-READ-EVIDENCE-AND-EXPORT-FIX-20261219.md`.
Exact original GOLDEN audio commit remains immutable:
`8bd2a7cc278f32ded8a262bb14a4026bf42847b7` (v24025593).
Existing verified original Stop/Start helper success remains unchanged.

## Why this one bounded fix

Owner audibly confirmed in one continuous session that Stop was followed by **three wrong CELIKOM tracks**, then repeated «2010» and next two returned to **original** after extra skips. Start truly restarted to a new PID and initially had **original** for two tracks, only later recovering **CELIKOM**. Full diagnostic source proof shows exact selected early sources and successful patched URL sources are not one-to-one bound. The cache/source lifetime theory is plausible but **not proven**.

The GOLDEN `CelikoFileInfoResponsePatcher` already contains a 64-entry identity-keyed snapshot of exact original FileInfo fields and `restorePreviouslyPatched(body)`: it restores only if all fields **still have our own patched values**. It normally restores only on the next reused Retrofit response that passes through that handler. If the vendor reuses a previously patched DTO without another response, the response field state may remain CELIKOM long after Stop.

**A1-478 hypothesis:** proactively calling that existing exact-identity restore over previously patched response bodies at the explicit Stop boundary may reduce the misleading carry-over after Stop. This is a conservative owner-side field-state correction, not a proven Exo/MediaSource cache invalidation; it may do nothing to a source already fully materialized or another cache layer.

## Exact limited implementation

1. New `ModeTransitionResponseRestore.java`: at most 64 **weak references** to actual response bodies successfully patched by our own signed policy. No track IDs, URIs, PCM, credentials or encrypted media. Duplicate bodies are deduplicated by Java reference identity. Owner Stop walks only those retained bodies and invokes the **unchanged GOLDEN** `CelikoFileInfoResponsePatcher.restorePreviouslyPatched`. The golden class verifies each changed field still equals our own post-patch value before restoring publisher fields, otherwise leaves Yandex changes untouched. No player/decoder/memory cache flush.
2. `ExitCallsiteWitness.java`: after `DTO_PATCH.applied` register the response body and check the same `NativeOwnerControlPlane` enabled+epoch **after** the patch. A late response racing Stop is immediately reverted by the existing original-value guard before marking DTO success. The Stop UI first invokes existing `control.stop()` (revokes owner epoch/grants), **then** bounded response restores, and reports only `AUDIO_FILEINFO_MODE_REVOKE: PATCHED_DTO_RESTORED/NO_RETAINED_DTO` finite enum.
3. No changes whatsoever to `CelikoFileInfoResponsePatcher.java`, `NativeOwnerControlPlane.java`, `FileInfoGrantCache.java`, `CelikoCipherPassthrough.java`, `NativeRendererStreamEvidence.java`, Yandex APK/DEX, original source, server grant gates, active player, metadata, or the Start helper. Same signer/package, UPDATE_EXISTING only. Same owner-only **versionCode 24025603** as A1-477 and the independent existing Recovery 24025603; distinguish by filename and SHA, not code. **No new GOLDEN**.
4. New JVM test `ModeTransitionResponseRestoreTest.java`: original fields restored, unrelated data preserved, idempotency, exact reused DTO, a vendor independently changed field is never overwritten, bounded limit. Static `test_a1_478_stop_dto_revoke_contract.py`: immutable protected GOLDEN classes, Start helper unchanged, Stop-before-restore sequencing, race guard, no destructive calls. Older golden tests only allow the ONE extra Stop race restore and ONE new helper class in this exact branch. All other A1-477 diagnostic tests remain.

## Critical limits and acceptance

**Start is not fixed by this patch.** Start still uses previously verified full helper PID restart; if original plays for the first 2-10 songs, A1-478 cannot be considered full Stop/Start P0 PASS. A1-478 does not assert source cache invalidation or next-song guaranteed sound. If Stop still delays, do not claim failed DTO restore means Exo caching is proven; many other cache/source handoffs can bypass this DTO path.

Owner phone trial, over installed A1-477 without clearing Yandex account/data:
- Start with «2010» + two approved songs, confirm CELIKOM sound.
- Tap Stop once. Confirm **the first three new track selections** are ORIGINAL, without warm-up; if wrong, report precise order. Save diagnostics.
- Tap Start, verify white screen/main PID change/home+pause. Confirm first three approved tracks are CELIKOM **without** extra skips; if wrong, report. Save diagnostics.
- Look for new `AUDIO_FILEINFO_MODE_REVOKE` event (whether restored at least one tracked body) and `STOP_RACE_RESTORE` if a real race occurred. **No acoustic proof from enum alone.** No release, no store publication.

Existing separate signed GOLDEN Recovery 24025603 is archived as `CELIKOM-A1-476-RECOVERY-24025603-GOLDEN-RECOVERY.apk`, SHA256 `8e2a386ad38425d0d54ac6f50d7941ce902e0f95febfd8cce7deab8ef4ab0ccc`; do not overwrite. The recovery uses same owner signer and package, though Android installer policies may vary.

## Build evidence

CI: `.github/workflows/android-a1-478-stop-dto-revoke-private.yml`, with strict branch/version lock, immutable GOLDEN tests and signed UPDATE_EXISTING delivery. **Build/phone verification must be filled only from actual successful CI and installed owner hearing.**

## Root-cause follow-up

Only if A1-478 fails the acoustic Stop test: this suggests the retained DTO field is not enough. Keep A1-477 witness and investigate exact signed publisher source/MediaSource cache selection, not unrelated generic reflection or broad cache deletion. Do not make more *diagnostics-only* APKs. Next actual behavioral approach requires a correctly identified and narrowly invalidatable cache entry or safe first-selected-source boundary. No blind forced stop/seek/queue purge.

## Final signed build proof — 2026-12-19

- GitHub Actions run **50521991045**: both `validate-private-target-generators` and `build-and-deliver` **SUCCESS**. Signed artifact **17323785852**. Workflow artifact inherited the previous packaging label `celikom-a1-477-24025603-restart-private`, but provenance proves **A1-478 source branch and commit**, not reissue of A1-477.
- Exact APK build source commit **`b4eb639b31fbb489fa21c923a9ab5811d29b4117`**. Local owner-facing filename **`CELIKOM-A1-478-24025603-STOP-DTOS-TEST.apk`** (outer artifact ZIP contains old auto-generated filename `CELIKOM-A1-477-24025603-STOP-START-RESTART-TEST.apk`; same exact APK bytes). **APK SHA256 `8b300cbe8739e91c4af2c1a7261fc9fbfc2d2dd3f9a6ab6aae5fc373c42f6ccb`**, size **72,056,870 bytes**. Artifact ZIP SHA256 `fa1d70aff9be37dc55bdc05a1ee2fa2b07a72d05dbf59967f399e0ea06e05cf6`.
- Build provenance explicitly: package `pro.celikom.yandex.nativeclonelab`, source and installed versionCode `24025603`, owner signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, owner signer verified, `UPDATE_EXISTING`, product release false, native runtime and acoustic listening **not tested**.
- Independently extracted the signed outer APK's `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`: embedded DEX contains **`ModeTransitionResponseRestore`**, **`AUDIO_FILEINFO_MODE_REVOKE`**, **`STOP_RACE_RESTORE`**, and the existing unchanged `CelikomOwnedRestartRequest` / bounded first-read witness. This verifies new source was packaged (not phone behavior).
- Previous A1-477 APK SHA256 `e66c25cc82d39b0d7e516d14462ee23e440d8df899b91a84dbe7952cbef73674` differs. Independently archived GOLDEN Recovery 24025603 SHA256 `8e2a386ad38425d0d54ac6f50d7941ce902e0f95febfd8cce7deab8ef4ab0ccc` remains intact.
- Owner phone test remains pending; do not mark P0 resolved from CI.
