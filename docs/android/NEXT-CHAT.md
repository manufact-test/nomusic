# CELIKOM Android A1 — NEXT CHAT

**Только** `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. **Windows/main/stable/OTA не менять.**

## BETA50 NAV70 — Honor 50: FAIL

Владелец слышит оригинал с начала, без прежнего треска; альтернативы не слышно. TXT: `CELIKOM-A1-Diagnostics-1795977530418.txt` (не коммитить).

- Активный BETA50 marker подтверждён; BETA49 в сохранённой истории не означает откат.
- Подписанный грант получен, прежний Exo read не доказывает выбранный renderer: `GRANT_ADMITTED=FEW`, `AUDIO_READ=MANY`, `LIVE_PERIOD_EXACT=NONE`, `ARM_ADMISSION_PERIOD_EXACT_CURRENT=NONE`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`.
- PCM: `STAGE=OTHER_SINK_BLOCKED`, `ACCEPTED_BYTES=197696`, `WRITE_ATTEMPTS=141`, `PARTIAL_WRITES=21`, `ZERO_WRITES=72`, `FAILED_WRITES=0`, `FORMAT=44100HZ_2CH_TO_44100HZ_2CH`, `TRANSITION=REVOKED`, `COMPLETED=TRUE`, `START_POSITION=UNKNOWN`. 197696 bytes / 4 = 49424 stereo frames (~1.12 s accepted, NOT necessarily audible or wholly alternate). `COMPLETED=TRUE` also follows revoke, not successful clip.
- Source review: `NativePcmAlternateDecoder.prepare` pins FIRST eligible sink, not independently proven active output. `sinkInvalidated` on flush/stop/release revokes mixer, clears selectedSink and sets missedOpening, but leaves started and decoderGeneration; subsequent eligible write can overwrite stage with OTHER_SINK_BLOCKED. This is consistent with the final snapshot; exact triggering lifecycle method and whether accepted frames were played or discarded are **not proved**. Full owner revoke and async race must also be considered; export not atomic. Do not equate first sink or grant generation with actual selected audible output.

## BETA51 — next work

1. Keep BETA50 accepted-write accounting, reversible buffer handling, fades and exact signed Au-only grant. Do not reintroduce 3-second cutoff or unconditionally allow another sink. Do not return to Media3 experiments.
2. Fix ownership/lifecycle: distinguish active audio sink from first/prebuffered sink; correlate actual platform play state, sink lifecycle (play/flush/stop/release), accepted frames versus playback-head progress, source generation and exact selected track. A confirmed same-track sink recreation is distinct from Next/Stop; fail closed on ambiguous identity. Do not replay old PCM into another song. Seek requires a verified media position, not wall-clock guess.
3. Preserve ordered per-generation evidence: chosen sink vs other sink (local opaque IDs only), first play/write/flush/stop/release and reason, accepted frames, playback-head delta or UNKNOWN, transition terminal reason separate from later blocked writes; distinguish completion from revoke. No tokens/URLs/accounts/audio. Check decoder late-ready and duplicate approval/reset races.
4. JVM regression for first sink discarded, two sinks, same-track recreation vs Next, flush while write in flight, playback head vs accepted, and sticky terminal reason. Then private full JVM + ARM13 CI and signed direct APK for Honor 50 only. Owner listening remains the final test.

## Control builds

- BETA50 source `1203263120fa119c5e991904b703c89b3c0ae382`, [full CI #46294065191](https://github.com/manufact-test/nomusic/actions/runs/46294065191) SUCCESS, [renderer JVM #46293718766](https://github.com/manufact-test/nomusic/actions/runs/46293718766) SUCCESS; phone FAIL. [APK](https://github.com/manufact-test/nomusic/releases/download/untagged-717712b6186b211829fb/CELIKOM-A1-RAMIL-AU-BETA50-HONOR50-20261129.apk), SHA256 `acea63d7bbe2c8d2f0152a7e81bda06c06997e67f52c5cc70f43fe06f6f2511b`.
- BETA49 NAV69 phone FAIL: ~3 s crackle then original. PCM accounting was pre-write, fixed in BETA50. BETA48 NAV68: audible 700 ms tone on Au only, no full song replacement proof.
- BETA50 is a bounded ~4 s acoustic experiment, not full-track substitution. Full-track/seek requires verified playback position and continuous output after short test succeeds.
