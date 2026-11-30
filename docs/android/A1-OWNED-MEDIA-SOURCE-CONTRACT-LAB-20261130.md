# A1 source-first: isolated owned-media format/duration/time-seek contract lab

30.11.2026. After verified BETA59 phone export: H25 MPEG_READY at exact candidate prepare; H21 CHILD_REF_ONLY, H23 WRAPPER_TOKEN_ONLY, H24 ORIGINAL_CREATOR_KEY, strict S02/S08 missing. Actual FileInfo issuer target remains unverified. BETA59 stays read-only and its APK/draft is untouched. No new vendor hooks, app/player, account, backend, production or OTA changes.

## 1. Independent generated-media host test (PASS)

Source commit 2c59ce2046cefef9155b9e066f7b8ace07ea581e; exact local git blob bd4838fcbe4dc62fc86405e74684deeb3b7e5731 equals repository blob. Test: `python3 android/native-yandex-hooklab/ci/owned_media_contract_lab.py`. Local FFmpeg 7.1.5 + ffprobe; [CI #46376553535](https://github.com/manufact-test/nomusic/actions/runs/46376553535) SUCCESS, actual log OWNED_MEDIA_LAB_PASS. All fixtures generated in temp dir, loopback HTTP only. No external media or credentials.

The 16 s four-tone fixture (330/550/770/990 Hz) is independently encoded in AAC/M4A, CBR MP3 and VBR MP3. Local values below are encoder/version dependent:

| Fixture | Bytes | Container duration s | ffprobe packet offset at 9.5 s | Packet size |
|---|---:|---:|---:|---:|
| AAC/M4A | 196197 | 16.000000 | 118077 | 278 |
| MP3 CBR | 257087 | 16.039184 | 152180 | 418 |
| MP3 VBR | 69498 | 16.039184 | 42326 | 104 |

Each asset has a distinct digest and byte length. Independent file-local packet indexing and exact loopback Range payload comparison PASS; HTTP 206 with correct MIME/total/length and out-of-range 416 PASS. 15/15 independent FFmpeg seek invocations hit the expected 4 s tone segment in order 330,770,550,990,330. Assertions reject silent/ambiguous signal, wrong fixture range/identity and malformed result; separate injected negative cases for all of those predicates were not run. Initial zero-crossing detector was too sensitive to codec priming (CBR 752 vs expected 770, VBR 276 vs 330); corrected to spectral classification with energy/coherence requirements, then reran exact saved source successfully.

Important limitations: 15/15 is segment classification, not sample-accurate timestamp validation. Only the local AAC run had a nonzero offset request during one independent decode seek; CBR/VBR decoder may read/buffer from position zero. Packet offsets are independently indexed by ffprobe, NOT proof all native player seeks issue those HTTP ranges. The explicit indexed-packet Range tests were separate. BETA59 original reopen MIXED also does not prove exact seek-command correlation. No actual Yandex player, no same-player lifecycle, no alternate integration evidence in host test.

## 2. Existing own Media3 signal laboratory expanded

Source commit d7cec4ef960d6705daf7924c98cab5ee9ab2d755, existing `android/media3-signal-lab` only. Added `SinglePlayerSourceContractTest.java`, generated two 16 s assets (AAC and VBR MP3) with reversed alternating 440/1000 Hz sections. Local ffprobe verifies generated fixtures duration 16.000/16.032 s. Instrumentation creates exactly ONE owned Media3 ExoPlayer with two complete independent ProgressiveMediaSources (their own URI, MIME, length). Tests native seek forward/back with discontinuity, current item, correct decoder format, duration, isSeekable, fresh same-epoch pass-through PCM signal; Next/Previous use the very same player. PcmTap is an existing TEST-only observer, not production PCM route or substitution. No second product player. [CI #46376875161](https://github.com/manufact-test/nomusic/actions/runs/46376875161) **SUCCESS**, job 141706346915. Actual log OWNED_SINGLE_PLAYER_SOURCE_CONTRACT_PASS and 10 OWNED_SOURCE_CONTRACT_PCM_PASS markers, correct AAC and MP3 formats, native seek/discontinuity, same-player Next/Previous. Fresh correct windows: AAC 8 per check; MP3 6–8; all assertions passed. Actual decoded PCM before muted AudioTrack, not speaker/microphone evidence. All 10 instrumentation tests passed (including the existing suite).

## 3. Existing pure source contract defect fixed

Source commit 0bd79f26b5d2e898bb2325aaabb9c945c44d34c4. Existing `android/native-audio-contract/source-contract.mjs` validated accepted grant duration but dropped it when creating immutable REPLACEMENT ticket. Ticket now retains `sourceDurationMs` separately from native original timeline, labeled `durationEvidence=GRANT_ONLY`, alongside MIME/verified HEAD byte length/ETag/version. This does not claim measured extractor duration or wire any runtime adapter. Added regression with source 179500ms and original 180000ms; preserves exact values and immutable ticket. Existing strict album/edition/approval/entitlement/version/expiry checks untouched. [CI #46377109263](https://github.com/manufact-test/nomusic/actions/runs/46377109263) SUCCESS: actual log 50 tests PASS, 0 FAIL, new alternate-duration regression PASS.

## Scope of evidence

Host synthetic source contract PASS; actual own single-player Android 13 test PASS; original publisher H21/H23/H24/S08 and alternate source integration remain UNKNOWN/NO-GO. Do not equate grant-only duration with measured source, or synthetic lab with publisher integration. Both CI results verified. Remaining work: establish exact original selected descriptor and a supported, authorized integration boundary; no audio mutation before evidence. Keep BETA56–59 drafts, main/stable/Windows/OTA/backend untouched; no late PCM/encoded byte substitution or raw phone logs committed. No additional phone test now.
