# A1-299 — CELIKOM Android A1: competitor-led defect closure protocol

Date: 2026-12-07.
Repository: `manufact-test/nomusic`.
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Authority: **current execution policy** for every continuation of Android A1.

## 1. Owner decision and purpose

CELIKOM is developed by independently reproducing the proven behavior of the working competitor, ChromaSync, inside the existing compatible Yandex #120/HOST0 architecture. The competitor is a **permanent technical reference**, not a one-time research topic and not a last resort after weeks of custom investigation.

This changes the way blockers are solved, **not** the product architecture. Keep one original Yandex player, #120/HOST0, the existing class-backed source-first design, strict current-selection identity, and fail-closed behavior.

## 2. Reference evidence already available

- Owner-supplied ChromaSync Clone 3.0.1 research artifact: SHA-256 `4e6edb1c471f6b3715ae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d`.
- Its embedded host is a separately re-signed/renamed Yandex #120 clone, **not** the publisher-signed original. Use the independently verified publisher-signed #120 source for host ABI and semantic identity claims.
- Public Android repository [Desai0/ChromaSync-Mobile](https://github.com/Desai0/ChromaSync-Mobile) was checked on 2026-12-07 and exposes a README, not the Android implementation source. Detailed implementation evidence therefore comes from the already inspected owner-supplied clone artifact and the retained CELIKOM crosswalks, not from pretending the public README contains source code.
- Exact three ChromaSync Chain roles are documented in `A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md`: mode 2 player-type gate, mode 1 source/MediaItem-like argument replacement, mode 0 Child construction with a replacement Factory.
- The relevant replacement chain is **Factory Proxy → DataSource Proxy → local file reader (`RandomAccessFile`)**. The queue/file bridge is separate: current playable context, pending queue records, weak object references, exact current Chain argument, source-key lookup, then the associated local file and duration.
- The competitor uses object/queue context and stale-generation protection; it is not merely matching by title. The portable principle is exact current playback object + queue/generation + file association, invalidated on source/queue change.
- The competitor does **not** establish publisher-semantic Yandex `AlbumId` or `editionId`. Its own queue/file registry cannot be promoted into an issuer identity certificate.
- Archived BETA48 NAV68 proves only that the platform audio output buffer can be altered with a short test tone. BETA49's roughly three-second fragment came from a separate PCM experiment and did not prove the original source/decoder chain. BETA51 did not preserve audible replacement. These are diagnostic history, **not** a route to resurrect. No PCM/AudioTrack workaround.

## 3. Mandatory defect-resolution loop

Every concrete playback blocker follows this loop:

1. **State the failing behavior and evidence.** Name the exact callback, object boundary, test, or user-visible symptom. Separate producer-side bytes from bytes consumed by the active renderer.
2. **Classify the defect.** A genuinely small local bug (wrong condition, register decode, typo, missing null guard) can receive one focused fix and regression. A systemic issue involving identity, queue selection, Child/Factory construction, DataSource lifecycle, first-open, period/stream routing, decoder or race is a competitor-comparison candidate immediately.
3. **Limit own-only attempts.** For a non-trivial blocker, make at most one or two meaningful attempts against the same root cause. A meaningful attempt is a concrete code change with a regression, not another report, another counter, another broad scan, or a repeated APK that cannot exercise the disconnected path.
4. **Inspect the equivalent competitor role.** Open the retained ChromaSync implementation/evidence for the same responsibility. Trace how it obtains the current object, chooses the Child/Factory, creates the DataSource, associates the local file, and handles lifecycle/races. Do not restart a general competitor sweep.
5. **Reproduce the behavior in isolation.** Prefer a small JVM/host fixture or focused CI test first. If a runtime experiment is necessary, keep it isolated from the owner's official Yandex installation and production data. Record what was actually tested; do not claim a local or device pass that did not occur.
6. **Map behavior to exact #120 contracts.** Transfer the mechanism and invariants, not obfuscated names, class descriptors, binary code, signer or bypass configuration. Implement the smallest equivalent in the existing CELIKOM class-backed Factory/DataSource path.
7. **Verify and repeat.** Add positive and negative tests for exact identity, stale generation, Next/prefetch, open/read/seek/EOF/close and original fallback. Run the required JVM and Android 13 native gates. Request another owner APK only when the live hook actually returns the rebuilt Child with the installed replacement Factory and the route can reach the original renderer.

## 4. Escalation and stop rules

- If the same non-trivial root cause survives **one or two focused attempts**, competitor comparison is mandatory. Do not spend a week extending a custom theory first.
- For a clearly architectural defect, compare the competitor at the start; do not wait for two failed rewrites.
- Keep comparison scoped to the exact defect. No broad DEX census, general competitor sweep, adjacent-class wandering or repeated CI just to reconfirm known facts.
- If ChromaSync has no equivalent responsibility, record `NO_EQUIVALENT_FOUND` with the exact evidence and stop searching that competitor area. Choose a separate evidence-based route; do not force-fit its mechanism.
- Do not extend an analysis indefinitely because each pass produces more intermediate callsites. A new scan must answer one named question and have a stop condition.
- Do not send an owner APK merely to observe another identity counter when the known live route still returns the original Child.

## 5. Porting rules and product invariants

- Target remains one original Yandex #120 player on HOST0. #170 results are supporting reference for semantics, race handling and tests; do not switch target APK or mix obfuscated descriptors across versions.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true` until the complete admission contract is proven. Missing or ambiguous identity means original source, never guessed replacement.
- Keep publisher TrackId, semantic AlbumId, editionId, current source, exact Track/Album object, queue/PeriodID/SLOT_B and generation as separate evidence dimensions. ChromaSync's local queue mapping does not certify publisher IDs.
- Use the existing `CelikomOriginalFB0Factory120` / `CelikomLocalFB0DataSource120` class-backed path and exact #120 ABI. The generic Proxy scaffold is not a substitute for the real #120 class/listener ABI.
- Preserve original DataSpec range/position, first-open, read, seek, EOF, close and transfer-listener semantics. A committed alternate stream cannot be mixed with original bytes.
- No second player, second decoder, PCM/AudioTrack injection, late audio mixing, WebView player, manual clock/seek, signature spoofing, Passport/DRM/auth evasion, Play Protect weakening, or public competitor binary/module redistribution.
- Preserve owner signer and `UPDATE_EXISTING`; no uninstall/data wipe. No public release, no changes to `main`, Windows, backend, payment or Chrome Store.

## 6. Acceptance means actual selected audio

An issue is not closed by a successful static scan, synthetic test, CI build, grant, positive DataSource producer read, codec registration or a counter alone.

Required chain:

`exact current selected item/Track/Album/edition/queue generation → original Child → installed class-backed Factory → exact DataSource first-open/read → same current Period/SampleStream → original Renderer/decoder`.

Only the owner's actual listening result confirms that the intended alternate song is audible in the original player. Keep all intermediate proof labels precise.

## 7. Current checkpoint and next bounded task

- Latest inspected branch HEAD before this documentation-only update: `b02795cf23bf60bc6d109d449c56045dd2379638`.
- BETA108 on HONOR 50 is an audible **FAIL**: `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`. The live original Child hook calls `chooseAtOriginalChild(...,null,null,null,null)`; the coordinator correctly returns the original Child. The 29,379 ALT reads belong to an unselected producer DataSource, not the active renderer.
- A1-295/A1-296 add useful source-only contracts for a returned Child/Factory resolver and the original PeriodID/SLOT_B/current queue intersection. They do not create the missing production issuer source, materialized owner-signed file, or live non-null Factory hookup.
- The AlbumId audit has not established publisher semantic AlbumId or editionId. Successful run [#47910510049](https://github.com/manufact-test/nomusic/actions/runs/47910510049) traced 99 upstream callsites but still reported nine unresolved AlbumId origins and one try/catch unsupported boundary; no Track/Album formal proof, no edition annotation and no selected-source proof.
- Latest runs [#47911572202](https://github.com/manufact-test/nomusic/actions/runs/47911572202) and [#47911628502](https://github.com/manufact-test/nomusic/actions/runs/47911628502) failed in the synthetic verifier stage. The latest run failed the expected `ALBUM_ID_FIELD_FROM_ALBUM` origin assertion before downloading or scanning the signed original. This is a tooling/test mismatch, not evidence that the publisher lacks AlbumId and not an audio result.
- The next implementation pass must begin with a **focused ChromaSync mode-0 / queue-bridge comparison against the live #120 Child-return/Factory callsite**, then map the exact current-object/file association into the existing class-backed #120 path. Keep publisher AlbumId/edition certification as a separate gate; do not keep expanding the 99-callsite CFG unless a single bounded question and stop condition justify it.
- No BETA109 until the real Child/Factory path is connected and the required tests pass. No new owner listening request while the route is known disconnected.

## 8. Required first steps in every continuation

1. Read `docs/android/NEXT-CHAT.md` and this A1-299 protocol.
2. Fetch the live branch ref; never rely on a remembered HEAD.
3. Read A1-294 through A1-298 and A1-204 for current evidence; read A1-248 and the ChromaSync crosswalk for the competitor role.
4. State the one bounded defect to close and its competitor counterpart before changing code.
5. Work continuously on that defect; do not stop after a status report. Report only meaningful results and blockers.

**This protocol supersedes older instructions that treated the ChromaSync comparison as permanently closed or prohibited all future competitor inspection. It does not authorize broad, unfocused rescans.**