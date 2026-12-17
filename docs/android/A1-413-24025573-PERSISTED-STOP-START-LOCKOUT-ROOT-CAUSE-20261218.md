# A1-413: 24025573 Start failure after prior persisted Stop — owner diagnostic

**Date:** 2026-12-18. **P0 full same-song ORIGINAL ↔ CELIKOM switching remains OPEN.**

Owner uploaded private `CELIKOM-A1-Diagnostics-1797541965028.txt` (242,758 bytes; never commit raw diagnostic, URLs or user metadata). The owner *already confirmed* that the original CELIKOM playback worked before pressing Stop in an earlier build/session; a new recording containing zero DTO patches does NOT contradict that report. Prior response was incorrect in implying the user had not tested CELIKOM audio.

## Exact evidence

- New log identifies **V24025573** at line **424**; export session quality lines **623–624**: 622 events, no dropped/truncated/write failures.
- Initial new-process source/prefetch lines **356**, **405**, **408**: `PREFETCH OWNER_DISABLED`, well before manual clicks. The manual Stop flag is intentionally persisted using `OWNER_MOBILE_INTENT_PREFS / manual_stop` via `setMobileManualStop()`; `ownerControl()` restores it and `autoStartOwnerIfSession()` returns without activation when stopped.
- Button START #1 **451–494**: `MAINLINE_OWNER_AUTO_START START_REQUESTED`, `ENABLED`, signed `START_GRANT_WAIT GRANT_READY`, `RESPONSE_GRANT REVALIDATED`; then **494–496** `CURRENT_DTO_NOT_AVAILABLE_FOR_REAPPLY` → `NO_RETAINED_PATCHED_DTO` → `DTO_UNCHANGED_SOURCE_RESELECT_SKIPPED`.
- Button STOP line **517–519** returns `NO_RETAINED_PATCHED_DTO`, no audio reselect.
- Button START #2 **549–588** repeats `ENABLED` and signed `GRANT_READY/REVALIDATED`, followed by same missing original DTO and skipped source reselect. Thus server access, authentication and owner enable **did succeed**; local current-song completion was incorrectly branded ERROR.
- New-session `DTO_PATCH_0` at line **774** and `FILEINFO_REPLACEMENT NONE` at **638** simply mean a patched response wasn't observed IN THIS NEW PROCESS SESSION. They do **not** prove CELIKOM was never audible before Stop in the preceding phone session. The user explicitly says it was.
- `APPROVED` metadata/status line **440** is status-only, not audio bytes proof.

## Verified code-level root cause and change

The owner manually stopped CELIKOM, causing persisted `ownerManualStopped=true`. After a fresh process, that state suppresses initial FileInfo replacement. On Start, the persisted flag is cleared, owner activation and signed grant succeed, but A1-410/411 mistakenly requires that the **already-playing current song** has a retained in-memory `CelikoFileInfoResponsePatcher.OwnerSnapshot` from BEFORE Stop. It cannot exist in a new stopped process. Its absent state was treated as `ownerAutoStartStatus=ОШИБКА` despite enabled service.

**Code fix commit `6803d6f02e6e5843a3a694ff266da2c0bda537ca`:** in `requestManualCurrentTrackStart()` only, when signed owner grant is present and the exact missing snapshot category is `NO_RETAINED_PATCHED_DTO` or `NO_SNAPSHOT_FOR_CURRENT_SIGNED_TRACK`, and the current intent is fresh and owner enabled, classify it as **ARMED FOR NEXT REAL FILEINFO** rather than hard current-track Start error; clear pending manual start and explicitly avoid claiming the current stream changed. Keep existing no-replay/no-flush defense, and preserve strict failure for missing signed grant, changed DTO fields or stale user intent. No Player, Source, PCM, codec, web panel, status resolver, server or account changes.

**Test commit `641902a810d491d87b3c7d7dfd0d8598e0969d93`:** regresses the specific persisted STOP → signed ENABLED/GRANT_READY → no prior DTO transition and verifies no blind current Source restart.

**Scope and limitation:** This fixes the UI/control deadlock and normal eligibility to apply CELIKOM when Yandex subsequently makes a **new actual FileInfo request**. It does NOT turn original bytes of the **already-open** current Exo source into CELIKOM bytes, or provide instantaneous seamless reverse switching. The demanded same-song P0 is not complete. Do not send an APK as if it were the full fix. Wait for A1-413 tests and a technically grounded selected-source solution before a private owner build. No Store publication.

Old A1-412 owner 24025573 diag analysis was overly confident: `DTO_PATCH_0` is bounded to that session, not a statement about previous audible state. Correct the handoff accordingly.

## 2026-12-18 handoff: next scoped task A1-414

The owner has **approved examining an isolated upper-level current-track reload**, the first of three options in the privately attached research `Диагностика и варианты решений.docx`. This is NOT approval to blindly call `stop(false)+prepare` or to rework normal audio: the research assumes fresh FileInfo and position preservation without proof for actual publisher ABI; prior `reprepareCurrentOriginalSource()` / signed selector trials gave codec flush without verified fresh selected reads. Only explore the exact existing publisher reload callsite and, if demonstrated to reenter genuine FileInfo with same song and position, make one button-local guarded experiment. The full next task and private APK conditions are in [A1-414 TЗ](A1-414-SAFE-UPPER-LEVEL-FILEINFO-RELOAD-EXPERIMENT-20261218.md); its [first message](A1-414-FIRST-MESSAGE-FOR-NEXT-CHAT-20261218.md) is ready to copy. **No A1-414 runtime code or APK was created by this handoff.**
