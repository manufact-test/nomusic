# CELIKOM Android A1 — current next-chat handoff

LATEST: `docs/android/A1-279-BETA95-HONOR50-UID-MISMATCH-BETA96-READONLY-CORRELATION-20261207.md`.

BETA95 installed on HONOR 50, real owner TXT `CELIKOM-A1-Diagnostics-1796630586669.txt`. Target SESSION_1 all S01-S08 SAME_SELECTION and exact source lineage, original `open()` now confirmed `ORIGINAL_OPEN_RETURNED`, but publisher factory PeriodUID != current PlaybackInfo UID. `CURRENT_SOURCE_NOT_ATTESTED` prevents ALT as designed, no DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ. BETA95 item gate did not actually inspect MediaItem after UID mismatch (early exit).

BETA96 source-only read-only addition `SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION` captures exact factory vs current Timeline UID lookup and selected current Window MediaItem Java reference vs original Child source/Factory in same target first-open frame. No audio or admission guard changed. See A1-279 for proof and test. Source branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; check live HEAD and CI.

The BETA95 single private DRAFT delivery was completed in GitHub Actions #47774524941 and already tested; authorization consumed. **No new BETA96 export approved.** Do not create another APK/DRAFT without explicit consent. Preserve existing persistent owner signer, UPDATE_EXISTING, `SOURCE_FIRST_BATCH_READ_ONLY=true`, no public release, plan A1-204, #120/HOST0.

BETA96 SOURCE CI FULL PASS on `be2d9f1383d29c8dbf297952e7dbb7922b1a6fcf`: [#47777873973](https://github.com/manufact-test/nomusic/actions/runs/47777873973); additional renderer JVM, Android #170 compile and Track/Album checks PASS on same commit. **NO BETA96 APK EXPORTED**, no new DRAFT. The former one-off BETA95 permission remains consumed. Explicit new permission needed to create an owner-only private DRAFT for testing; keep signing/UPDATE_EXISTING.

**BETA96 OWNER APK NOW DELIVERED, APPROVAL CONSUMED.** Single private DRAFT https://github.com/manufact-test/nomusic/releases/tag/untagged-db42dc6190fb54d0f16c from export source commit `a214f7419424687c9d5a3fc865c450dba2df9338`; [Actions #47780506768](https://github.com/manufact-test/nomusic/actions/runs/47780506768) full PASS; persistent signer and UPDATE_EXISTING verified; APK SHA256 `8e2f50031eb5819631e5e6b0c7f236485ccbbf2ca42c138e6075a918dd70f23e`. Original BETA96 code on `be2d9f13`, documentation-only branch commit follows. **WAIT FOR OWNER'S NEW HONOR 50 BETA96 DIAGNOSTIC TXT** after installing over BETA95 without data wipe. No new export, no public release, no claims of real ALT audio. Full details A1-279.
