## BETA73 NAV93 — private owner APK delivery result (01.12.2026)

- Export workflow [#46604712886](https://github.com/manufact-test/nomusic/actions/runs/46604712886) completed SUCCESS; JVM and native Android 13 ARM13 gates passed.
- Private owner-only draft release ID `464465520`, `draft=true`, `prerelease=false`: [open draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-67c0a612cdb33e779016).
- APK: [CELIKOM-A1-2010-BETA73-NAV93-HONOR50-20261201.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-67c0a612cdb33e779016/CELIKOM-A1-2010-BETA73-NAV93-HONOR50-20261201.apk), 71,667,692 bytes.
- APK SHA256: `7e7e436e9fb9e8d45da6f700888cb919acc42329fc6f321230d81ecce9b2d1d9`.
- Persistent owner signer SHA256 and installed Honor 50 app certificate both equal `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- `UPDATE_EXISTING` only. Fresh install not authorized. No source code change after `3eb33815b320012371fba58f3d50fd9724d20cbf`; export trigger commit `20e84f6b35e108804febbef6c0e04353c401bd0e` changed README only.
- Native verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; publisher stable 75s, clone 25/25 stable. This is not an audio replacement pass. Stage A remains NO_GO, SOURCE_FIRST NOT_CONNECTED, S02/S08 not promoted, no PCM/AudioTrack.
- BETA72 draft `464042823` remains preserved and unpublished.

### Next Honor 50 action

Install as an update over the existing BETA72 app. Do not uninstall, clear data, or fresh-install. Play `Как в 2010` for about 20 seconds; do not deliberately seek or switch tracks. Expect original Yandex playback. Export one private diagnostic TXT and send it for review of the BETA73 Child/Setter Album bridge.

---

# BETA72 NAV92 — Honor 50 phone result → BETA73 NAV93 handoff (01.12.2026)

## Exact input and BETA72 delivery

- Repository: manufact-test/nomusic; branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- BETA72 source/workflow commit: `6045186707ed53f8ee91591d7f4b6ed79367aa6e`.
- Owner workflow [#46529075377](https://github.com/manufact-test/nomusic/actions/runs/46529075377): SUCCESS; JVM job `142237845959` SUCCESS; Android 13 ARM13 job `142238053067` SUCCESS.
- BETA72 owner-only draft release ID `464042823`, `draft=true`. APK `CELIKOM-A1-2010-BETA72-NAV92-HONOR50-20261201.apk`, 71,667,692 bytes; GitHub asset digest `sha256:9171605eb98db8f858291ea42281b9859186647a077af8af09127eae5ae75b82`. Preserve it; do not publish or overwrite.
- Private phone TXT `CELIKOM-A1-Diagnostics-1796109401970_2.txt`, 186,820 bytes, SHA256 `d543a49bbc661faeeab04dd1e968c51f7f48fae8de2d85140612a8cd3b403903`. Reviewed privately; raw TXT is NOT committed.
- Export indicates `LOG_TRIMMED` / `LAST_ROTATION_32784`; the structured summaries needed for this review remain present.

## BETA72 phone result

- Three target playback sessions were captured.
- In all three sessions: S01_FILEINFO=SAME_SELECTION; S02_DESCRIPTOR=MISSING; S03_FACTORY, S04_CHILD_SOURCE, S05_PLAYER_SETTER, S06_PERIOD_PREPARE and S07_DATASOURCE_OPEN=SAME_SELECTION; S08_RENDERER=MISSING.
- Per-session detail rows report AMBIGUOUS_EPOCH because the same Track reference is reused across multiple setter epochs. Do not treat this as one unique Track+Album generation.
- Each session records one source-qualified child callback, child link Album UNAVAILABLE, child input Album WRAPPER_TOKEN_ONLY, child Track/Album birth UNATTESTED, and the child constructor wrapper DIFFERENT_REF from the selected wrapper.
- Descriptor identity is continuous Child → Factory Entry/Factory Return → first successful original Open. Constructor Track/Album are not observed; this alone does not satisfy S02.
- At the scoped-child capture: one exact Track+Source setter epoch, one other Source epoch, no expired Source epoch, one target Source epoch and one live setter Album reference. The Album relation to the selected child is still NOT_ATTESTED.
- SOURCE_CHILD_SETTER_ALBUM_BRIDGE=MISSING in all three sessions. This is the immediate BETA72 failure, not proof that the setter Album was absent.
- SOURCE_FIRST=NOT_CONNECTED; SEEK=NOT_VERIFIED. Alternate grant admission/decision/open/read are NONE. PCM trial is IDLE with zero output writes/frames and zero accepted bytes. Original Yandex playback remains the only audio path.

## Code-level cause

1. BETA72 added a read-only `sourceSetterAlbumBridge` call only inside `onOriginalChildSelectedSetterDescriptor`, the fallback branch guarded by `childDescriptorLinked=false`.
2. The normal direct `onOriginalChildCoroutineDescriptor` path can bind the Child Descriptor successfully. That skips the fallback entirely, so the new Album bridge is never called even though the exact Child callback and selected setter are available.
3. The fallback also conflated two values: the selected setter's real Album was passed as `albumOrBeta`, while an albumless Child creator returns the wrapper itself as its explicit beta token. Its strict creator equality check therefore rejected the valid wrapper-token case.
4. The fallback anchor check required only a non-null MediaItem, not exact identity with the current callback item.

## BETA73 NAV93 correction

- Run the read-only Album bridge after either successful path: direct Child Descriptor binding OR selected-setter fallback. Do not gate the bridge on fallback-only success.
- Pass `childCreator[2]` (the Child's Album-or-wrapper token) separately from `selected[2]` (the real Album in the exact original setter tuple).
- Cross-check the selected setter Wrapper/Track/Album/Source against the independent `NativeSourceBatchTrace` setter frame, and require the same exact Track, original Source, selected Child Descriptor, owner, configuration and MediaItem.
- Require exactly one successful, identified target Track+Source epoch. Duplicate epochs, wrong setter wrapper/Album, weak-lost references, conflicting descriptor/child Album and non-target Track fail closed.
- The bridge is diagnostic-only. It does NOT promote S02 or S08, does NOT admit a grant, and does NOT alter Yandex audio routing, prepare/decode, codec, Range or seek. No second player, PCM or AudioTrack path.
- JVM coverage includes both direct-descriptor and fallback-descriptor paths, plus negative identity/epoch cases. The native ARM13 owner gate and private draft export must pass before any APK is handed to the owner.

## Persistent evidence matrix

| ID | Point | BETA72 result | Status / next action |
|---|---|---|---|
| H151 | Target sessions captured | 3 sessions | PASS — preserve per-session identity |
| H152 | S01 and S03–S07 | SAME_SELECTION in 3/3 | PASS — middle chain observed |
| H153 | S02 and S08 | MISSING in 3/3 | FAIL — remain strict, no promotion |
| H154 | Child Source join | 1 exact Source epoch + 1 other Source; setter Album live | PARTIAL — exact Album relation not attested |
| H155 | Child creator birth | FLOW_NO_ALBUM_13; wrapper token only | FAIL — Child birth lacks Album |
| H156 | Descriptor lineage | Same ref Child→Factory→first Open; constructor wrapper DIFFERENT_REF | PARTIAL — insufficient for S02 |
| H157 | Setter Album bridge | MISSING in all 3 sessions | FAIL — BETA72 invocation path skipped it |
| H158 | Actual substitution and seek | SOURCE_FIRST NOT_CONNECTED; SEEK NOT_VERIFIED; no alternate I/O | NO-GO — original Yandex remains untouched |
| H159 | BETA73 code correction | Direct + fallback bridge invocation; separate Child token/setter Album; exact target epoch gate | Initial CI failed on two test fixtures missing target identification; corrected in follow-up, rerun pending |

## CI correction and current status

Initial BETA73 CI attempts first exposed missing target publisher-ID setup in positive trace fixtures; those fixtures were corrected. The next attempt passed the trace/JVM suite and Stage-B static checks, then exposed a test-only session-label assumption: each StageBAudioEvidence fixture owns a fresh NativeSourceBatchTrace, so its first export is `SESSION_1` even when the internal epoch is 2. The direct-path assertions now check `SESSION_1`; production code is unchanged by this correction. Both CI workflows must be rerun and pass before creating or handing over an APK. No BETA73 APK has been issued.

## Owner test after verified BETA73 APK

Install BETA73 with UPDATE_EXISTING over BETA72 only; do not clear data or reinstall fresh. On Honor 50, play «Как в 2010» normally for about 20 seconds, then export one private diagnostic TXT. No special seek/Next/VPN stress is needed for this read-only Album-bridge test. Expect original Yandex audio only.

Preserve BETA72 and earlier owner drafts/releases. Do not publish drafts, upload raw phone TXT, or touch main/stable, Windows, OTA, backend, production or archives.