# CELIKOM Android A1 — current next-chat handoff (2026-12-07)

**READ FIRST:** `docs/android/A1-281-NEXT-CHAT-BETA97-SOURCE-CI-PASS-AWAIT-OWNER-EXPORT-20261207.md` (complete handoff). Then A1-280, A1-279, A1-204. Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

**Code source**: `8af0255b63c4cc0fffb67de9e4f5cbc9d5f47ba8` BETA97. Last confirmed documentation HEAD before A1-281: `7912d6ac6386dd7dd00fbd0edfadf98d2239fbfd`. Verify live HEAD and do not confuse docs-only commits with source changes.

**Last phone BETA96**: alternate audio NOT working. Exact current original Child Java MediaItem `SAME_REF`, factory-local PeriodUID absent from current parent Timeline, parent player UID present and PeriodID integer fields same. Original open succeeded, signed MP3/grant ready, but `CURRENT_SOURCE_NOT_ATTESTED` blocked ALT. See A1-280 and owner's BETA96 TXT.

**BETA97** guarded conditional original publisher parent-UID `android.util.Pair.second` to factory-local child UID Java `==` mapping; no architecture changes, does not trust MediaItem alone. May still fail closed if actual UID shape does not match; real phone not tested. Source CI [#47783861027](https://github.com/manufact-test/nomusic/actions/runs/47783861027) attempt 2 full JVM/Native ARM13 PASS; observer JVM, Android #170 compile, Track/Album audit, clone differential PASS (all source SHA `8af0255b63c4cc0fffb67de9e4f5cbc9d5f47ba8`). Attempt 1 native environment boot failure, rerun PASS. Source-only private APK packaging & release steps SKIPPED.

**STOP GATE**: BETA97 APK NOT exported, permission NOT granted; BETA96 one-time approval already used. No new export, publication, signer changes or release without explicit approval for BETA97. Preserve #120/HOST0, A1-204, `SOURCE_FIRST_BATCH_READ_ONLY=true`, PERSISTENT_OWNER_SIGNER, `UPDATE_EXISTING`. Next task on user approval: ONE BETA97 owner-only unpublished DRAFT export, then HONOR 50 test and new diagnostic. Do not ask for data already provided. See A1-281.
