# A1-468 — 24025592 HONOR50: «Как в 2010-м» as reproduction trigger, source cache, and next-track Start/Stop

**Date:** 2026-12-19. **Status:** READ-ONLY DIAGNOSTIC REVIEW; NO AUDIO FIX PROVEN, NO NEW APK.

## Raw diagnostic preserved
- Original: `CELIKOM-A1-Diagnostics-1797686865449.txt`, SHA256 `35f50bd0cea3ee48292da732c8db9e160acb283599db69a74232a39c3f162794`, 437,027 bytes / 3,340 newline-delimited records.
- Persistent user Library: `/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797686865449.txt`.
- Actual deployed build confirmed by `WINDOW_BUILD_VERSION`: `V24025592`.
- Log bounded prefix-and-tail, explicit gap at raw line 393; 1,444 tail events dropped; cannot identify **every** track transition and actual audible output.

## Owner-reported exact reproduction
1. Update over previous version, start app; music and UI initially normal.
2. First open «Как в 2010-м» (historical Stop/Start test song) — silence, while 3–4 other songs play.
3. Return to «2010» after visiting albums — now plays CELIKOM.
4. Press Stop, skip to another song — alternate song now original; return to «2010» — old CELIKOM source still plays; other songs appear original.
5. Press Start — panel shows on, but audible CELIKOM replacement does not reliably return and button/state displays become inconsistent.

## Proven from exact code and this log
- A1-467 code branch `fix/android-a1-467-golden-owner-intent-recovery-20261219` is GOLDEN core plus one-time `manual_stop=false` recovery. No change to DTO patcher/Cipher/audio source selectors. It only eliminates inherited Stop preference; it **does not implement** immediate Start/Stop.
- `ExitCallsiteWitness.java` `NativeCelikomWebPanel.Commands`: Stop calls `control.stop()` and deliberately leaves **current** source/decoder unchanged; Start reauthenticates and allows **future** FileInfo only. Code comments explicitly say next-track only. A previously selected or cached CELIKOM source may continue in «2010» after Stop without the song being specially modified.
- Diagnostic raw line **767**: `CUSTOMER_PUBLISHER_TRANSPORT;origin=STOP;error=NEXT_TRACK_ONLY_PLAYER_UNTOUCHED`.
- Diagnostic raw line **1054**: `CUSTOMER_PUBLISHER_TRANSPORT;origin=START;error=NEXT_TRACK_ONLY_NO_CURRENT_PLAYER_RESELECT`, followed by **1055** `START_REQUESTED`, **1067** `ENABLED`. Means authorization enabled, not confirmation of current playback source.
- From the retained detailed section *after Start*, at least five `RESOLVE NOT_FOUND` and five `RESOLVE APPROVED`; grants are acquired but in only one visible case `FILEINFO_GRANT READY` → `DTO_PATCH APPLIED` at **1200–1202**. The aggregate session counters at **1604** report four DTO patches, not all tied to a live audio sink.
- `MAINLINE_PLAYBACK_CORRELATION` at **1598** and **1600** indicate successful patch but no correlated Cipher/codec/AudioTrack. A correlated patch does not prove rendered replacement. Two other generations at **1586**, **1589** have patch and temporal Cipher/AudioTrack correlations, but `MAINLINE_AUDIT_PROOF` at **1603** says exact DTO→Cipher join UNPROVEN.
- Persisting `CELIKOM_SONG_STATUS_TRACE FILEINFO_BIND NO_MATCH` and `STRICT_JOIN_STALE`, with 326 unbound trace events and 329 unbound binding attempts in the summary at **1581**; therefore a song name/metadata status is not reliable proof of which FileInfo was selected.
- `A1_SOURCE_BATCH;origin=TARGET_2010` occurs once in export summaries at **2378**. **This is a diagnostic/source target identifier; it is NOT evidence that the actual user song «Как в 2010-м» or a backend audio file was edited.** No plain track title/TrackId in this file can uniquely establish which anonymous correlation belongs to «2010».

## Interpretation
1. **Confirmed independent P0:** expected by current implementation, Stop/Start does not replace the current or preselected original/CELIKOM source. After Stop «2010» can remain CELIKOM while next songs become original; after Start the already cached original source can stay original even though `ENABLED` and `APPROVED` are true. This is a general source-selection/state issue, **not demonstrated to be song-specific**.
2. **Open P1:** first attempt at «2010» silent, then later works, could be transient original/CELIKOM URL/source reuse, startup/cache/network timing or other playback failure; the complete diagnostic DOES NOT establish root cause, and no server-side track data modification is evident. Do not equate failed status lookup or NOT_FOUND alone with silence; no-version must keep original Yandex playback.
3. **Open UI issue:** "ВКЛ" currently means `NativeOwnerControlPlane.enabled()` (authorized), NOT `audio_source_is_CELIKOM`. Distinguish state labels without ever promising audible switching.

## Safe next actions; no new speculative APK
- Preserve working audio baseline; don't mutate signed track file/server or add any «2010»-specific exceptions.
- Validate reproducibility in two fresh sessions without clearing account/data: (A) 2010 → other track → 2010, no button press; (B) other known CELIKOM track → Stop → next truly fresh track → Start → different truly fresh track. Carefully identify which selection was truly fresh vs cached; compare.
- Need a **bounded per-track truth record** capturing a privacy-safe unique publisher TrackId hash, current source generation, whether FileInfo is freshly fetched vs reused, owner intent generation, grant status, patch source URL class (original vs CELIKOM), first successful audio open/read/actual output evidence; record it *even when an individual track stalls*, with a rolling per-track ring so it cannot be lost to global telemetry flood. No raw bearer, full signed URL, or user playlist content.
- If fresh individual playback also fails and the exact source is stale CELIKOM, verify only then whether DTO object was reused and whether original URL remained available. Current `CelikoFileInfoResponsePatcher.patch` mutates the response object in place; reuse is a **hypothesis**, not demonstrated here.
- Prioritize restoring **stable music** before A1-464/variant #3 restart; no accidental merge into protected GOLDEN/integration refs. Owner runtime confirmation required.

## Decision
Do not claim «2010» corrupted. Do not claim A1-467 fixed silence. Do not infer proof of exact song from `TARGET_2010`. Keep A1-467 branch isolated and original GOLDEN baseline backed up.
