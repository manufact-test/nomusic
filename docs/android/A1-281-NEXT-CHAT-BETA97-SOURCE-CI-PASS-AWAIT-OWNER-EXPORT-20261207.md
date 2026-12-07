# A1-281 — CELIKOM Android A1: next-chat handoff after BETA97 source CI PASS
Date: 2026-12-07
Repository: `manufact-test/nomusic`
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
Verified last **code** commit: `8af0255b63c4cc0fffb67de9e4f5cbc9d5f47ba8`.
Verified last **docs** HEAD before this handoff: `7912d6ac6386dd7dd00fbd0edfadf98d2239fbfd`.
Do not mix source SHA with the documentation-only HEAD created by this handoff.

## Goal and non-negotiable constraints
Direct continuation of Android A1, **not** a new implementation. Goal: one installable real APK with the normal Yandex Music 2025 #120/HOST0 player starting and actual alternate track audio inside that same player. Never announce success merely because JVM/ARM13 CI passed. Do not change architecture, owner-only allowlist, current-track guard, original source, source-batch safeguards, `SOURCE_FIRST_BATCH_READ_ONLY=true`, or existing signed zero-offset source contract. Respect Next/seek/current period safety. Keep owner account/data untouched and preserve the **persistent owner signer / UPDATE_EXISTING**, no FRESH_INSTALL. Keep Windows CELIKOM outside this task.

## Owner BETA96 test: diagnosed, not fixed in phone yet
Owner supplied `CELIKOM-A1-Diagnostics-1796633040048.txt` (2083 file lines). BETA96 launched on HONOR 50, normal publisher audio remained; ALT was NOT heard.
- `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION=UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_SAME_CHILD_REF`: factory local PeriodUID absent from current parent Timeline; the player current UID present; both PeriodID integer fields equal; current Timeline MediaItem is exactly the source-bound original Child Java reference, not merely a title/ID match.
- Selected source-batch S01–S08 `SAME_SELECTION`, source/child/descriptor/factory/nested DataSource SAME_REF, setter generation SAME, current frame LATEST. Original Exo first open `ORIGINAL_OPEN_RETURNED`, spec `WHOLE_START`, UC2 byte offset=0, position=0, positive length. Target signed MPEG ready, grant admitted, `DECISION_ALTERNATE=ONE`.
- Actual denial: `PUBLISHER_PERIOD_GATE=MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`, `PUBLISHER_ITEM_GATE=MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD`, `ARM_GATE=CURRENT_SOURCE_NOT_ATTESTED`. `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ` all NONE. The BETA96 diagnostics proves **current Child identity**, but NOT the nesting relation of current parent UID to local child UID; a plain MediaItem equality check must never bypass period selection.
- BETA96 one-time private owner APK export has already happened and its permission is CONSUMED: [run #47780506768](https://github.com/manufact-test/nomusic/actions/runs/47780506768), unpublished DRAFT https://github.com/manufact-test/nomusic/releases/tag/untagged-db42dc6190fb54d0f16c. Never repeat BETA96 export as a substitute.

## BETA97 actual code change (SOURCE ONLY)
Source commit `8af0255b63c4cc0fffb67de9e4f5cbc9d5f47ba8`. Changes in `NativeRendererStreamEvidence.java`, `ExitCallsiteWitness.java`, `StageBAudioEvidence.java`, `NativeSourceBatchTrace.java`, JVM tests and workflows.
- A narrow *conditional* mapping: actual parent PlaybackInfo UID must be runtime Android `android.util.Pair`; its `second` chain (bounded depth, no cycle) must contain by **Java ==** the factory-local child UID, while factory UID is absent and parent UID present in current publisher Timeline. Match both PeriodID ints, stable original source/epoch/engine, exactly selected current Child Java object and first-open source-bound factory; recheck after all foreign callbacks. Fail closed on wrong UID/MediaItem, Next, different period/source, weak or ambiguous evidence. No arbitrary UID fallback and no `equals`/string identity.
- Existing guard still requires authorized owner, target Track/Album/source/Factory/first DataSource and untouched zero-offset whole-start UC2; no alternative audio for any other track.
- New target diagnostic `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR` records precise admissibility or rejection. JVM-only fake `android.util.Pair` fixture is NOT shipped in APK. **Important:** Real HONOR 50 current UID has NOT been verified to be such a Pair. BETA97 is a guarded hypothesis backed by unit tests, not proven phone audio.

## BETA97 verified CI
- Full [Actions #47783861027](https://github.com/manufact-test/nomusic/actions/runs/47783861027), attempt 2: COMPLETED SUCCESS, `jvm-issuer-proxy-contract` PASS and `actual-2025-own-lspatch2-disposable-native-arm13` PASS including publisher-first no-suppression 75-second native test. Attempt 1 failed **before Android guest boot**, with `GUEST_EXITED_BEFORE_BOOT` / exit code 129, no vendor APK installed; reran only failed job, attempt 2 PASS, no source changes.
- Independent [observer JVM #47783861044](https://github.com/manufact-test/nomusic/actions/runs/47783861044), [Android #170 compile #47783860971](https://github.com/manufact-test/nomusic/actions/runs/47783860971), [Track/Album audit #47783861006](https://github.com/manufact-test/nomusic/actions/runs/47783861006), and [standalone ARM13 clone #47783861051](https://github.com/manufact-test/nomusic/actions/runs/47783861051) are all SUCCESS on source SHA `8af0255b63c4cc0fffb67de9e4f5cbc9d5f47ba8`.
- Critical: packaging `Package Russian owner-phone test instructions` and `Deliver accepted owner-phone APK as unpublished owner-only draft release` were both **SKIPPED**. NO BETA97 owner APK exported. No owner permission for BETA97 yet. Do not claim BETA97 works on a real phone.

## Immediate next action
1. Read this file, `docs/android/A1-280-BETA96-PAIR-UID-CURRENT-CHILD-BETA97-OWNER-TRIAL-20261207.md`, `docs/android/A1-279-BETA95-HONOR50-UID-MISMATCH-BETA96-READONLY-CORRELATION-20261207.md`, `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md` and `docs/android/NEXT-CHAT.md`. Verify exact branch HEAD and code SHA; maintain architecture.
2. **Do not export yet.** The next needed owner action is explicit authorization of **ONE new BETA97 private owner-only DRAFT APK export**. Existing BETA96 approval cannot be reused. Do not send for publication or Chrome review.
3. After explicit approval, trigger only ONE authorized `[export-beta-audio]` workflow from latest reviewed source, verify full JVM+Native ARM13, persistent signer and `UPDATE_EXISTING` and unpublished owner-only DRAFT APK asset before sharing a verified download link. No public release, no data wipe, no duplicated export.
4. Owner then installs over BETA96 on HONOR 50, opens target «Как в 2010-м» at 0:00 without seek, listens ~20–30 seconds and exports fresh BETA97 TXT. Analyze `UID_PARENT_PAIR` together with `PUBLISHER_PERIOD_GATE`, `PUBLISHER_ITEM_GATE`, `ARM_GATE`, real `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ`, and original open outcome in one Session_1 frame. If Pair proof is unavailable, keep fail-closed and use diagnostic evidence rather than relaxing gate.
5. If BETA97 audio substitution still fails, fix the **real** observed mismatch in the existing player path; do not start a parallel architecture or infer period identity from title/track ID alone.

No more export approvals are implied by this documentation/handoff request. Do not write private owner diagnostics into the repo.


## Update 2026-12-07: owner BETA97 private export actually completed (supersedes prior STOP GATE)
Owner explicitly answered «да» to the separate request for exactly ONE BETA97 private DRAFT export. Permission was CONSUMED by the single push export commit `20d04d261a928cb760be035d50e1ab1525243f6c` ("A1 BETA97: owner-approved ONE private DRAFT APK export [export-beta-audio]"), changing only the owner trial README authorization record. BETA97 code remains `8af0255b63c4cc0fffb67de9e4f5cbc9d5f47ba8`. Do not trigger another export without a NEW explicit owner authorization.

- Exact [Actions run #47789533083](https://github.com/manufact-test/nomusic/actions/runs/47789533083), attempt 1: COMPLETED SUCCESS; JVM SUCCESS, native ARM13 publisher-first no-suppression 75s SUCCESS, packaging SUCCESS, draft delivery SUCCESS, cleanup SUCCESS.
- Persistent signer VERIFIED, `owner_apk_signer_provenance=PERSISTENT_OWNER_SIGNER`, `owner_apk_signer_verified=true`; signer SHA-256 and installed cert both `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. `owner_apk_install_mode=UPDATE_EXISTING`; `owner_apk_fresh_install_authorized=false`.
- Private **unpublished DRAFT**, release ID `472067944`, `draft=true`, `published_at=null`: https://github.com/manufact-test/nomusic/releases/tag/untagged-7516e38045814b93f485
- BETA97 APK `CELIKOM-A1-BETA97-HOST0-Y2025-HONOR50-20261207.apk`; 71,802,860 bytes; SHA-256 `c7955f53ea49b5733fc2110236f5ee28cd7e3f1a625bc60098e9337c2ce1a583`. Uploaded assets verified: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt.
- Direct APK: https://github.com/manufact-test/nomusic/releases/download/untagged-7516e38045814b93f485/CELIKOM-A1-BETA97-HOST0-Y2025-HONOR50-20261207.apk
- **Next owner action:** update in place over BETA96 on HONOR 50 without uninstall or clearing data; start «Как в 2010-м» from 0:00 without seek, listen 20–30 seconds and supply BETA97 diagnostics TXT. Inspect `SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR`, `PUBLISHER_PERIOD_GATE`, `PUBLISHER_ITEM_GATE`, `ARM_GATE`, actual `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ` and original open outcome in the same source frame. Acoustic replacement remains **UNPROVEN** until owner test.

The earlier "do not export yet" instructions above are historical for the pre-consent point. NO second BETA97 export, no publication, no app data wipe, no changes to architecture or guards.
