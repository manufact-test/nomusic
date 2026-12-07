# A1-282 — BETA97 HONOR 50 ALT DataSource reads did not reach proven renderer; BETA98 read-only prestarted correlation
Date: 2026-12-07
Repo: `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Owner TXT (PRIVATE, not committed): `CELIKOM-A1-Diagnostics-1796636436260.txt`.

BETA97 actually ran on HONOR 50. Owner reports alternate audio NOT audible. The exact Session_1 recorded parent UID `Pair.second` == original factory local child UID, `PUBLISHER_ITEM_GATE=MODE0_EARLY_ITEM_EXACT_CHILD_REF_NO_ISSUER_EDITION`, `ARM_GATE=ARMED`, `WHOLE_START`, `ORIGINAL_OPEN_RETURNED`, S01–S07 SAME_SELECTION, source/Child/Factory/DataSource SAME_REF, grant/asset approved. Unlike BETA96, `DATASOURCE_ARMED=ONE`, `AUDIO_OPEN=ONE`, positive `AUDIO_READ=SEQ_21_COUNT_29379`, `ALT_CLOSE=ONE`, no ALT_OPEN/READ failures. However `S08_RENDERER=MISSING`, `SOURCE_FIRST=NOT_CONNECTED`. Live renderer's `LIVE_PERIOD_OTHER_SOURCE_OTHER=MANY`, engine type1/state-not2 `-3` read returns MANY; no strict current ALT -4 sample. AAC codec summary exists, MP3 requested NONE, but both are aggregates, NOT proof of codec mismatch.

NEXT BETA98 SOURCE-ONLY: use existing callback and read-only route status to classify the source at exact selected live SLOT_B / selected wh6 / same publisher current PeriodID when existing sampled type1/state-not2 original renderer b.g() returns -3. New diagnostic `B98_PRESTART_MINUS3_ALT_*` distinguishes same ALT DataSource, different, armed/no read, no route, unresolved, stale or not selected. Recheck slot/period/source after foreign status callback. This is purely reference-only; -3 is RESULT_NOTHING_READ and NEVER proves decoded sample, S08 or alternate PCM. No new hooks, no source changes, no audio admissions, no relaxation of original current UID/owner/album/source/zero-offset safeguards. Test wrong slot, status variants and no false -4/STATE2 promotion.

Next: prove BETA98 CI and existing native ARM13 on exact source commit. BETA97 owner export approval CONSUMED by #47789533083, DRAFT #472067944 unchanged and unpublished. NO BETA98 APK export without separate explicit owner approval; preserve permanent owner signer UPDATE_EXISTING and private no-publish. If new read-only status = DIFFERENT, trace actual selected active source. If SAME but no -4 samples, research original decoder/format handoff, do not claim audible ALT.

## Final BETA98 source CI gate (2026-12-07)
Exact BETA98 **code HEAD**: `38c031da14729a3d3708ffd5ab22c2fe40933921` (parent `db517150775e9553fb23753b2c2ea3a9a9cc193e` with renderer -3 test and source note). The build markers, owner diagnostic artifact filename/tests, JVM and native workflow were coherently bumped to BETA98 in that code HEAD. The new `B98_PRESTART_MINUS3_ALT_*` output is diagnostic ONLY, audio source routing remains unchanged.

Verified on exact code commit:
- Full [Actions #47793527413](https://github.com/manufact-test/nomusic/actions/runs/47793527413) attempt 2 COMPLETED **SUCCESS**: JVM issuer-contract PASS, Native ARM13 no-suppression publisher-first 75s PASS, owner-signer test PASS and cleanup PASS. APK packaging and DRAFT delivery steps **SKIPPED**, no owner APK exported.
- [Native renderer observer JVM #47793527393](https://github.com/manufact-test/nomusic/actions/runs/47793527393) PASS.
- [Android #170 readonly compile #47793527458](https://github.com/manufact-test/nomusic/actions/runs/47793527458) PASS (owner-update SKIPPED).
- [Clone-alone differential ARM13 #47793527390](https://github.com/manufact-test/nomusic/actions/runs/47793527390) attempt 2 SUCCESS.
- Both Native attempt 1 runs had temporary `GUEST_EXITED_BEFORE_BOOT` (exit 129) on test Android guests, before installing vendor APK; reran **failed CI jobs only**, attempt 2 PASS, no code changes between attempts.

**NEXT STEP/STOP:** owner must separately grant exactly ONE BETA98 private owner-only unpublished DRAFT APK export. Prior BETA97 authorization was consumed by run #47789533083, cannot be reused. No release without consent; no public publishing, no data wipe, no new signer or FRESH_INSTALL. If owner later approves and export gates PASS, install BETA98 over BETA97 on HONOR 50, play target from 0:00, send new TXT. ONLY real sound and active-stream evidence can confirm success.
