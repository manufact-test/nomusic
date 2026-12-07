# CELIKOM Android A1 — A1-298 DEX provenance decoder correction; verifier CI PASS, semantic NO-GO (2026-12-07)

**READ FIRST:** `A1-298-DEX-REGISTER-DECODER-CONST4-WIDE-ALIAS-REPAIR-20261207.md`, `A1-297-SIGNED-ALBUMID-ANNOTATED-CALLSITE-CFG-PROVENANCE-20261207.md`, `A1-296-SOURCE-FIRST-EXACT-ISSUER-CURRENT-PERIOD-QUEUE-JOIN-20261207.md`, then A1-295/A1-294 and roadmap A1-204.

A1-298 fixes a concrete static-verifier bug: DEX `const/4` (11n) packs destination vA and literal in separate nibbles, but the generic helper read the entire high byte as a register. The bounded AlbumId and TrackId CFG verifiers now use exact destination decoding; Track alias analysis also has the corrected wide-register write set. Synthetic regressions cover nonzero const/4 literal, `aget-wide` and `rem-double/2addr` overwriting the upper half, and actual `iget-object` receiver v3. This is verifier-only work: no playback hook, source routing, APK, or release changed.

**Repository state:** `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Latest code/test commit: `093c6296515e28fd841dd5e739e269610d5031a0`. Later commits are documentation synchronization and workflow metadata only; fetch the branch ref before the next code edit.

**CI — VERIFIER PASS, SEMANTIC NO-GO:** signed-gate run [#47902189343](https://github.com/manufact-test/nomusic/actions/runs/47902189343) completed **SUCCESS** on code SHA `adda7410ab72e13a8c08a36c35bdc1c71cc9e37d`. All job steps passed, including the synthetic DEX CFG regression, pinned signed-original scan, and secure deletion of the private XAPK. Crucially, the old `CFG_WRITE_REGISTER_INVALID=9` is gone in this run; the AlbumId CFG histogram is now `CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED=9`, `CFG_UNSUPPORTED_BOUNDARY=1`. This confirms the verifier no longer reports those nine as invalid-register writes, but it does **not** prove AlbumId origin: `same_original_selected_track_album_edition_proven=false`, `album_semantic_id_candidate=false`, `independent_edition_candidate=false`, `audio_replacement_connected=false`. TrackId API annotations exist but remain `PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF`; the DataSpec position field is confirmed but no native byte route is installed. Run #47902189343 predates the final receiver-v3 fixture normalization in code/test SHA `093c6296515e28fd841dd5e739e269610d5031a0`, so obtain a completed run on that SHA or later. Runs [#47900883231](https://github.com/manufact-test/nomusic/actions/runs/47900883231) and [#47900764434](https://github.com/manufact-test/nomusic/actions/runs/47900764434) remain queued on older SHAs; #47900687282/#47900679242 ended `startup_failure` before jobs. Previous [#47897099127](https://github.com/manufact-test/nomusic/actions/runs/47897099127) SUCCESS is pre-fix evidence only; its `CFG_WRITE_REGISTER_INVALID=9` histogram remains unresolved, not evidence that the publisher lacks IDs.

**PRODUCT STATUS UNCHANGED:** BETA108 on HONOR 50 remains audible FAIL: `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`; live Child hook passes null selection dependencies and returns original. A1-296 is a synthetic current source/PeriodID/SLOT_B + issuer intersection only. Production issuer AlbumId/editionId and selected-source callback, owner-signed file-store materialization, and real deferred Factory/Child hookup are still missing. **Do not create BETA109 or another owner APK.** Preserve #120/HOST0, this branch, owner signer/UPDATE_EXISTING, `SOURCE_FIRST_BATCH_READ_ONLY=true`, fail-closed behavior, and private TXT outside GitHub. Do not touch main/Windows/backend/payment/Chrome Store.

**NEXT ACTION:** fetch the actual branch ref, then inspect the full result/logs of [#47902189343](https://github.com/manufact-test/nomusic/actions/runs/47902189343) and the remaining queued runs. The verifier fix has a signed PASS on `adda7410ab72e13a8c08a36c35bdc1c71cc9e37d`, but the final receiver-v3 fixture normalization in code/test SHA `093c6296515e28fd841dd5e739e269610d5031a0` still needs its own completed run. The nine AlbumId callsites now end `CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED`; do not misread this as proof the publisher has no AlbumId. Continue by understanding the exact bounded-CFG paths/unsupported boundary and seeking a legitimate original semantic AlbumId/edition producer. Add only evidence-backed CFG coverage and synthetic regressions. Even a positive original Album formal/Track formal path must still be intersected with the independently proven exact current source+Track+Album setter epoch, original PeriodID and SLOT_B; EditionId remains separate. No BETA109 until production issuer proof, owner-signed file-store materialization and real deferred Factory/Child hook are all connected.


# CELIKOM Android A1 — current A1-297 signed issuer audit and A1-296 queue join (2026-12-07)

**READ FIRST:** `docs/android/A1-297-SIGNED-ALBUMID-ANNOTATED-CALLSITE-CFG-PROVENANCE-20261207.md`, `A1-296`, `A1-295`, `A1-294`, roadmap `A1-204`.

A1-296 source-only code joins a **separately publisher-certified semantic TrackId/AlbumId/editionId/duration receipt** to the **exact original currently selected** source+Track+Album+generation, PlaybackInfo PeriodID UID/ints, live SLOT_B holder and same original period, checked twice. Anti-prefetch/Next/epoch/slot tests [#47894795608](https://github.com/manufact-test/nomusic/actions/runs/47894795608) **SUCCESS**. Main JVM + native Android13 publisher-first [#47894795652](https://github.com/manufact-test/nomusic/actions/runs/47894795652) **SUCCESS**; runtime native startup is NOT audible audio replacement.

A1-297 narrow issuer signed #120 AlbumId audit: one direct annotated @albumId source field is `OTHER_OWNER_NOT_SOURCE_BOUND`; the other nine callsites are not proven by a bounded branch CFG. Latest signed 16-split original [#47897099127](https://github.com/manufact-test/nomusic/actions/runs/47897099127) **SUCCESS** (test and scan executed), but CFG result `CFG_WRITE_REGISTER_INVALID=9` + `CFG_UNSUPPORTED_BOUNDARY=1` is **tooling unable to prove origin**, not a negative semantic proof; still `same_original_selected_track_album_edition_proven=false`. Do NOT promote any original Album getter, backend placeholder, wrapper token or unsupported CFG result.

**PRODUCT STILL BLOCKED:** BETA108 owner HONOR50 audible FAIL (`SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`); live `ExitCallsiteWitness` still calls original Child coordinator with `null,null,null,null` selected dependencies and always leaves original factory. Independent selected semantic issuer AlbumId/editionId producer, app-private owner-approved signed file for current queue and real class-backed Factory installation are absent. **No BETA109 APK or release.** Export guard intentionally blocks known null-selected source build. Maintain original player, #120/HOST0, branch, `SOURCE_FIRST_BATCH_READ_ONLY=true`, signer/UPDATE_EXISTING, private TXT outside Git; no changes Windows/main/payment/Chrome Store. Do not spend another owner phone trial on a non-connected source.

---

# CELIKOM Android A1 — A1-296 current issuer/PeriodID/SLOT_B join, no APK (2026-12-07)

**READ FIRST:** `docs/android/A1-296-SOURCE-FIRST-EXACT-ISSUER-CURRENT-PERIOD-QUEUE-JOIN-20261207.md`, `A1-295`, `A1-294`, then roadmap `A1-204`.

BETA108 owner test still **FAIL audible**, `SOURCE_FIRST=NOT_CONNECTED`. This continuation implemented source-only, not a new APK: `NativeRendererStreamEvidence.exactCurrentOriginalQueueHolderForPeriod(period,source)` returns ONE live current SLOT_B holder only with exact original publisher setter+current PlaybackInfo PeriodID UID/ints+same attached Period/Source and double-check. `NativeEarlySourceLifecycleBridge.certifiedCurrentQueueAtFirstOpen(epoch,Track,Album,Source,Period,renderer)` intersects that current slot with its **separately independently certified issuer** semantic TrackId/AlbumId/editionId/duration and the exact SAME original setter epoch/Track/Album/Source, without cross-lock reentrancy. No issuer certificate means null; no attached current slot or missing preprepare means null; stale Next/UID/Track/Source/epoch means null. **No ALT admission and no materialized owner-file binding**.

Synthetic renderer and publisher-cert combined test (including wrong-epoch, prefetch, Next, detached slot) [#47894795608](https://github.com/manufact-test/nomusic/actions/runs/47894795608) **SUCCESS**. Main JVM [#47894795652](https://github.com/manufact-test/nomusic/actions/runs/47894795652) **SUCCESS**; native ARM13 run should be rechecked if required, never call this acoustic evidence.

A fresh **very narrow issuer original signed DEX** check is in `a1_private_album_semantic_accessor_candidates.py`: for the previously known ONE signed `@albumId` API argument with direct `OTHER_OBJECT_FIELD` origin, classify only its original field-owner role (no raw names, objects, values, IPA, or APK). The `.github/workflows/android-a1-track-model-id-edition-annotation.yml` runs this on pinned publisher-signed original. Review the final results of its latest CI before concluding; any structural role is NOT source-selected AlbumId or edition proof. The previous synthetic test error was corrected without publisher source modification.

**REAL BLOCKERS:** production issuer AlbumId/editionId selected-original-source callback still absent; CELIKOM owner grant still not materialized into `Native120OwnerApprovedFileStore` for current `Selected`; live Child hook still invokes null-selected `chooseAtOriginalChild` and always falls back to original. Owner BETA109 export is blocked in CI. Next task is genuinely joining issuer-selected queue, signed owner file and class-backed original Ir8/Factory at the original first-open, not more weak Child identity fixes or meaningless phone APKs.

Preserve branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`, architecture #120/HOST0, same owner signer, `SOURCE_FIRST_BATCH_READ_ONLY=true`, fail-closed, private TXT outside GitHub. Do not touch Windows/main/backend/Chrome Store or create public release.

---

# CELIKOM Android A1 — after BETA108 FAIL, source-first verified-issuer bridge (2026-12-07)

**READ FIRST:** `docs/android/A1-295-BETA108-FAIL-FIRSTOPEN-CERTIFIED-ISSUER-BRIDGE-20261207.md` and `A1-294`, then `A1-204` and `A1-285`. BETA108 phone TXT `CELIKOM-A1-Diagnostics-1796665907099.txt` stays private; acoustic FAIL. The source-at-first-open gap is REAL: ALT MP3 read 29,379 times off current Renderer; `S08_RENDERER=MISSING`, `SOURCE_FIRST=NOT_CONNECTED`. The real Child hook is a staged no-op with `null,null,null,null` for selected dependencies.

New source-only work: `CelikomMode0SourceFirstChild120.chooseDeferredVerifiedIssuerAtOriginalChild` accepts strictly independent issuer at-first-open resolver of *actual returned Child and installed Factory* (instead of stale donor). Regressions reject donor/sibling and missing issuer. `NativeEarlySourceLifecycleBridge.CertifiedPublisherSource` is scoped to real original exact source/Track/Album/current epoch only after successful publisher-semantic TrackID+AlbumID+editionID+duration certification; conflicts/Next/Stop fail closed. Private export workflow now **refuses a new owner APK while the actual original Child hook still invokes the null-selected coordinator**. No product routing has been activated.

CI for class-backed source JVM and actual own-module compile [#47889220868](https://github.com/manufact-test/nomusic/actions/runs/47889220868) **SUCCESS**; latest publisher receipt / renderer JVM [#47889548764](https://github.com/manufact-test/nomusic/actions/runs/47889548764) **SUCCESS**; main issuer JVM on [#47889548746](https://github.com/manufact-test/nomusic/actions/runs/47889548746) **SUCCESS** while separate disposable ARM13 native lane was in progress at last inspection. These are source/tests, not acoustic replacement. No BETA109, no apk asset, and no new listening request.

**NEXT WORK**: Independent publisher album/edition semantic and selected queue/PeriodID proof for the exact original first-open source, then connect a true `Selected` plus owner file-store `SignedAsset` to the new deferred Factory API. Existing owner warm grant is NOT a source-bound, digest-checked materialized asset. Do not invent issuer IDs or relax publisher current SLOT_B/PeriodID. Preserve original player, #120/HOST0, `SOURCE_FIRST_BATCH_READ_ONLY=true`, fail-closed, owner signer, UPDATE_EXISTING, existing tests, no Windows/main/payment/Chrome Store. Do not export a known-noop private DRAFT.

---

# CELIKOM Android A1 — BETA108 HONOR 50 FAIL; no more staged-identity-only APKs (2026-12-07)

## NEW REQUIRED NEXT STEP: CONNECT REAL FACTORY → SELECTED AUDIO

1. **FIRST READ** `docs/android/A1-294-BETA108-HONOR50-FAIL-REAL-FACTORY-SOURCE-FIRST-GAP-20261207.md`, then `A1-293`, `A1-204`, `A1-285`. Owner supplied private diagnostic `CELIKOM-A1-Diagnostics-1796665907099.txt` and explicitly confirmed another audible FAIL. Do not copy the TXT to repo.
2. BETA108 proof really works for some callbacks: `B108_CHILD_CALL_PROOF_PINNED=ONE`, `ACCEPTED=FEW`; BUT other child still fails `MODE0_BIRTH_MEDIAITEM_NOT_PINNED` / `CHILD_MEDIAITEM_IDENTITY_MISSING`. Even exact child proof does not connect sound: `S08_RENDERER=MISSING`, `SOURCE_FIRST=NOT_CONNECTED`, `B99_ALT_READ_NO_CURRENT_SLOT=MANY`, `B100_NO_SLOT_NO_ATTACH_HISTORY=MANY`, `B101_ALT_OWNER_STREAMS_EMPTY=MANY`, `LIVE_PERIOD_EXACT=NONE`, AAC decoder, no MPEG decoder. 29,379 ALT producer reads are irrelevant as acoustic proof.
3. **Root source-code blocker found:** at the original Child return in `ExitCallsiteWitness.java` the real `CelikomMode0SourceFirstChild120.chooseAtOriginalChild` is called with `null,null,null,null` for selected/live/ranges/URI. It therefore ALWAYS returns original Child. The separately tested class-backed deferred `CelikomOriginalFB0Factory120` / `CelikomLocalFB0DataSource120` exists but is not connected to a trustworthy current original Track/real Album/edition/queue/issuer plus signed source at first-open. This is the actual source-first work, not missing weak-reference evidence.
4. **Implement** only a real, strict, signed-source current-selection provider + class-backed original Ir8/Factory replacement on #120/HOST0; no new player. Require independent original issuer AlbumId/edition/queue and current PeriodID+SLOT_B, exact Child/factory/source setter generation, approved asset and zero/full-file UC2. Fail closed on any missing contract or Next/prefetch. Never invent IDs, never globally disable `SOURCE_FIRST_BATCH_READ_ONLY` or route via PCM/AudioTrack.
5. **Do not export BETA109 just to observe another Child/coroutine counter.** Meaningful next private owner APK only after new route actually returns rebuilt Ir8 with installed deferred Factory and proofs are covered by JVM and Android13 native ARM CI and unchanged owner signing. Owner APK BETA108 was valid build, but acoustic FAIL; public release remains forbidden.
6. Working branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; no Windows/main/payment/Chrome Store changes.

---

# CELIKOM Android A1 — BETA108 private APK delivered, await HONOR 50 diagnostic (2026-12-07)

## VERIFIED BETA108 PRIVATE OWNER APK

- **Current source/export-trigger HEAD:** `00ab75624d8e9075f3c79b3c0f8ecb5119be9e9a`. Documentation HEAD may be newer; branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- **Native owner export GitHub Actions [#47875825550](https://github.com/manufact-test/nomusic/actions/runs/47875825550) SUCCESS**: JVM/fail-closed PASS, actual Android13 ARM64/ARMv7 publisher-first/clone test PASS, original owner signer verified unchanged. Separate renderer JVM [#47875562127](https://github.com/manufact-test/nomusic/actions/runs/47875562127) SUCCESS, Android #170 compile [#47875562402](https://github.com/manufact-test/nomusic/actions/runs/47875562402) SUCCESS.
- **Unpublished private DRAFT ID `472653686`**: https://github.com/manufact-test/nomusic/releases/tag/untagged-bf58d1ce2d5f19a1196c
- **Owner APK:** https://github.com/manufact-test/nomusic/releases/download/untagged-bf58d1ce2d5f19a1196c/CELIKOM-A1-BETA108-HOST0-Y2025-HONOR50-20261207.apk
- Asset SHA-256 `3245919fe93f00859624e9c6f246628959055a77b9fb1d0ab8a2729f13e92386`; 71,811,052 bytes. Four DRAFT assets verified. `UPDATE_EXISTING` over BETA107; no uninstall or wipe.
- **BETA107 owner diagnostic confirmed acoustic FAIL:** signed MP3 ALT read 29,379 times but `CHILD_MEDIAITEM_IDENTITY_MISSING` / `MODE0_BIRTH_MEDIAITEM_NOT_PINNED` persist after original Child return; `S08_RENDERER=MISSING`, `SOURCE_FIRST=NOT_CONNECTED`. Full diagnosis: `docs/android/A1-293-BETA107-HONOR50-BETA108-SAME-CHILD-CALL-PROOF-20261207.md`. Private TXT stays outside Git.
- BETA108 narrowly carries **exact same signed original Child invocation proof** (item/descriptor/wrapper/Track/Album/source/setter generation) across unchanged original `chain.proceed()`, with exact generation recheck and fail closed. B108 diagnostic buckets `B108_CHILD_CALL_PROOF_PINNED/ACCEPTED/REJECTED` added. No new hooks, no audio source/routing/decoder/PCM admission changes. Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`, #120/HOST0, one original Yandex Player, fixed owner signing.
- Native verdict remains `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. **Acoustic replacement still UNPROVEN.**
- **WAIT for owner to test BETA108 on HONOR 50 and send private TXT with audible result.** Until then no BETA109/build/code or docs changes. Once received compare B108 counters and original Child birth against S08/SOURCE_FIRST, active Renderer and preceding B107/B106.
- No changes to Windows, main, payment, Chrome Store, public releases, repo visibility.

---

# CELIKOM Android A1 — BETA107 private APK delivered; await HONOR 50 diagnostic (2026-12-07)

## VERIFIED BETA107 PRIVATE OWNER APK — 2026-12-07

- Exact source/CI HEAD: `5de6aca7706fe5a1f349d28a1a4f0deb888c011a`.
- Main workflow [#47865653291](https://github.com/manufact-test/nomusic/actions/runs/47865653291), attempt 1: `completed/success`. JVM contract job PASS; native Android 13 ARM gate PASS; approved owner signing and private artifact delivery checked by gate. Separate JVM [#47864618829](https://github.com/manufact-test/nomusic/actions/runs/47864618829) PASS and Android #170 compile [#47864890480](https://github.com/manufact-test/nomusic/actions/runs/47864890480) PASS.
- Verified private unpublished GitHub DRAFT release ID `472590367`, `draft=true`, `published_at=null`: https://github.com/manufact-test/nomusic/releases/tag/untagged-e8b36413bdb4ced11295
- Exact APK asset: https://github.com/manufact-test/nomusic/releases/download/untagged-e8b36413bdb4ced11295/CELIKOM-A1-BETA107-HOST0-Y2025-HONOR50-20261207.apk
- APK size: `71811052` bytes; release asset SHA-256: `0198e7fe6bebfbb180775e9a783eb9229f65cfa39cff3af940216073ee1cc8d8`.
- Four DRAFT assets verified: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt. No public release.
- Install **UPDATE_EXISTING** over BETA106 on HONOR 50: do not uninstall or clear app data. Play the exact target track; send a new *private* diagnostic TXT and listening result. Do not upload phone TXT to GitHub.
- CI/ARM success validates build/run only. **Acoustic replacement remains unproven**; existing safety/admission guards and `SOURCE_FIRST_BATCH_READ_ONLY=true` must remain.

## Mandatory context

1. `docs/android/A1-292-BETA106-HONOR50-BETA107-ACTIVE-NESTED-COROUTINE-IDENTITY-20261207.md`
2. `docs/android/A1-291-BETA104-FAILURE-BETA105-MODE1-CURRENT-SOURCE-20261207.md`
3. `docs/android/A1-285-CONTINUOUS-PRIVATE-APK-EXPORT-NO-REPEATED-PERMISSION-20261207.md`
4. `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`

Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. No changes to Windows, main, payment or Chrome Store. No more test builds until this BETA107 phone TXT is analyzed. Preserve same signer, #120/HOST0 and original source architecture.

## Historical handoff from BETA105

## Why BETA105 exists

BETA104 still did not produce audible replacement on HONOR 50. Its diagnostic showed 29,379 positive ALT reads, empty owner streams during those reads, a later NEXT_SOURCE attach, but only NOT_STARTED exact NEXT_SOURCE callbacks (state 1 / pre-start -3); no STARTED non-EOS proof. `S08_RENDERER=MISSING`; `SOURCE_FIRST=NOT_CONNECTED`.

BETA105 makes two bounded read-only changes:
- Keeps the exact first-open descriptor pinned for the pending/committed DataSource lifetime, releasing it only on that exact source's close/failure or descriptor rebind.
- Retains bounded weak identity history for original MODE1 return objects, including non-Of6, and compares the active current-period Source against those returns by object identity at the existing strict current PeriodID / SLOT_B renderer read. It emits only finite relation enums.

No new hooks, no source routing/admission changes, no codec changes, no PCM/AudioTrack path. Preserve Y2025 #120/HOST0, штатный Яндекс-плеер, existing guards and `SOURCE_FIRST_BATCH_READ_ONLY=true`.

## What to do now — WAIT

**Do not change anything until the owner sends the new BETA105 HONOR 50 diagnostic TXT.**

No code edits, no BETA106, no builds, no commits, no documentation changes, no architecture redesign. Do not ask for another formal permission for a private diagnostic APK. Do not publish the DRAFT or make any public release.

When the TXT arrives:
1. Read the complete file privately; never commit/upload it to GitHub.
2. Analyze `B105_*` together with `B104_*`, `B103_*`, `B102_*`, `B101_*`, `B100_*`, `B99_*`, `S08_RENDERER` and `SOURCE_FIRST`.
3. Inspect the MODE1 identity relation buckets and exact descriptor-lifetime evidence alongside the owner's listening result (original vs ALT).
4. Only then choose the next narrow step. Preserve the existing architecture and guards; do not infer audible replacement from CI/native counters.

No Windows, `main`, backend, or public-release work. Continue directly from this checkpoint; do not restart the project.


> **CURRENT STATUS — 2026-12-07 / BETA107:** BETA106 HONOR50 diagnostic was received and analyzed. It showed `EXACT_SUCCESSFUL_SETTER_ALBUM` before the original Child returned, then `CHILD_MEDIAITEM_IDENTITY_MISSING` at Mode0 birth; live Renderer still did not prove the alternate source. BETA107 is a narrow read-only fix: exact child identity lookup now searches all currently-active nested coroutine resume frames, while requiring a valid top frame, exact same source, and one unique tuple. Duplicate or cross-source identities remain rejected. New JVM regressions cover unique outer-frame lookup and duplicate active captures. BETA107 CI and private owner APK export succeeded; phone-side audible replacement is still not proven. Keep #120/HOST0 and the approved roadmap unchanged.

