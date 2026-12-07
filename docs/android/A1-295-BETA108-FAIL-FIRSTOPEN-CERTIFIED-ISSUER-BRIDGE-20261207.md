# A1-295 — After BETA108 HONOR50 FAIL: exact returned-Child/Factory issuer resolver and source-scoped certificate

> **Execution-policy update 2026-12-07:** A1-299 now governs how the remaining blocker is attacked. The source-only resolver/certificate work is supporting infrastructure, not permission to continue an open-ended issuer/CFG investigation. Compare the live mode-0 Child/Factory hookup with the retained ChromaSync equivalent before the next systemic implementation. Keep publisher AlbumId/edition certification as a separate evidence gate.


Date: 2026-12-07. Continuation of `A1-294` and unchanged `A1-204` on branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

## Truthful owner status

BETA108 on HONOR 50 **FAILED audible replacement**. Private phone TXT stays outside GitHub. Its B108 per-Child proof worked for some callbacks, but `S08_RENDERER=MISSING`, `SOURCE_FIRST=NOT_CONNECTED`, `B99_ALT_READ_NO_CURRENT_SLOT=MANY`, `CODEC_CONFIG_MPEG=NONE`; 29,379 ALT reads on an unselected DataSource are NOT decoded selected ALT. The live `ExitCallsiteWitness` still calls `chooseAtOriginalChild(...,null,null,null,null)` and the class-backed coordinator correctly returns original. Do not generate another phone APK with this no-op.

## New actual implementation, source only; NO claim of installed product routing

1. **Existing #120 class-backed coordinator** `authorized-integration/src/CelikomMode0SourceFirstChild120.java` now has `VerifiedIssuerAtFirstOpen.resolve(exactReturnedChild,exactReturnedFactory)` and `chooseDeferredVerifiedIssuerAtOriginalChild(...)`. The callback runs ONLY at the **first real DataSource.open**, after `Ir8` was rebuilt with the actual installed deferred `CC2$a` Factory. The exact returned Child and installed Factory are supplied by the coordinator, not guessed from old donor objects. Existing `chooseDeferredIdentityAtOriginalChild` and `chooseAtOriginalChild` remain backward compatible. Missing/throwing resolver => original source. No upload of media, no audio source changes in live hook yet.
2. **Publisher-certified semantic data** `NativeEarlySourceLifecycleBridge` now records a narrow `CertifiedPublisherSource` receipt ONLY after `onCertifiedOriginalSourceWithDuration` succeeds against original exact source/Track/Album, independently verified publisher TrackID/AlbumID/editionID and duration. `certifiedPublisherForExactSource(epoch,track,album,source)` fails closed after Next, wrong Java reference, conflict or Stop; it is **NOT** a selected publisher queue/PeriodID or owner signed asset. An identical certification is idempotent and cannot enqueue another owner resolve. No backend placeholder may originate this receipt. Importantly, the app still has **NO production caller** with issuer AlbumID+editionID/queue, so this receipt cannot be manufactured just to switch sources.
3. **Regressions**: class-backed JVM fixture proves late real returned Child/Factory can consume signed local bytes, donor Child/Factory cannot, and absent independent issuer falls back to original. `NativeCertifiedResolveBridgeTest` verifies exact issuer receipt, different Track/Source/gen rejection, conflicting AlbumID and Next revocation.
4. **Owner-private delivery gate** `.github/workflows/android-a1-metrica-init-state-observer-arm13.yml` explicitly blocks any `[export-beta-audio]` or owner `workflow_dispatch` when the signed original Child hook still invokes the known null-selected coordinator. Ordinary JVM/build checks remain allowed. This prevents another known-noop BETA109 while real product source-first remains unconnected.

## Verification and release policy

- Source commits `9790670ffe23f42a8b58f68c7523ce232da142cc`, `99e6a5e270ae5ff8ed04548e2f1d92869b2209ba`, `c85d3bb2ec8e14ab67c278d78618b88be7edc167`, `bd83ad8a023253ae1b1467097a5ceb457ad276ff`; issuer receipt commits `851f7740707374706f74cc11acf16b3a831a356b`, `95d5e6d99345f6195e2bb52c747cb74ae20f7ba0`, `474138f3bc24a6bbf3907702f9ba4cf43b5825aa`, `69696221d99db6a1d3fedded28ba56618dab0619`; export gate `fe94ad832ea291be06f82a3d1d08c5e0ce78caee`.
- Class-backed synthetic JVM and own Android module compile run [#47889220868](https://github.com/manufact-test/nomusic/actions/runs/47889220868): SUCCESS. Earlier [#47888845845](https://github.com/manufact-test/nomusic/actions/runs/47888845845) failed only due test lambda variable shadowing; fixed. Original publisher receipt [#47889333680](https://github.com/manufact-test/nomusic/actions/runs/47889333680) JVM SUCCESS after idempotence test fix. **Latest additional CI is to be checked before saying all gates pass**.
- Nothing here changes audible routing of already delivered BETA108 or delivers any BETA109 APK. Native ARM13 PASS is not acoustic validation. Do not publish, no public releases, no Windows/main/payment/Chrome Store or signer changes.

## Remaining genuinely blocking product work

- Find the **independent publisher-origin original semantic AlbumID/editionID and exact selected queue/Period** tied to the same original source/Track at first-open. Historical signed 2025 #120 audits A1-218/A1-220/A1-221/A1-222 already ruled out several convenient Track/Album getters. Do not repeat their negative white-list scans or infer from wrapper token, title, backend grant, other track, blank MediaItem ID, or historical UID pair.
- Produce a REAL current `Selected` using exact returned Child + actual installed Factory + original publisher Track, Album, edition and queue, and an owner `Native120OwnerApprovedFileStore` signed asset valid for that same selection. The owner control still has a warm signed URL, not a fully materialized source-bound file. Keep original when anything is missing.
- Only THEN wire the real `chooseDeferredVerifiedIssuerAtOriginalChild` into `ExitCallsiteWitness`, cover publisher/current PeriodID+SLOT_B, Next, seek/UC2 whole-first, no audio mix, and verify one selected ALT open/read reaches original current Renderer. After build+signing tests, export a private DRAFT for HONOR 50; **do not claim a sound fix without owner listening**.

Current checkpoint is **source/test infrastructure, not an APK**.

## CI source-only acceptance snapshot

- Exact class-backed selected-Child+Factory / signed-local-source synthetic JVM and real owned-module compile: [#47889220868](https://github.com/manufact-test/nomusic/actions/runs/47889220868) **SUCCESS in BOTH jobs**.
- Original source semantic receipt/epoch/conflict/Next and renderer regression: [#47889548764](https://github.com/manufact-test/nomusic/actions/runs/47889548764) **SUCCESS**.
- Main JVM issuer/source contract on [#47889548746](https://github.com/manufact-test/nomusic/actions/runs/47889548746) **SUCCESS**; disposable Android13 ARM native job was **in progress when observed**. This is not a new selected audio test, and no new private DRAFT was requested.
- Current real host hook remains original-only (null selection); new export gating regex was confirmed to detect that exact invocation. No acoustic improvement may be claimed from these tests.
