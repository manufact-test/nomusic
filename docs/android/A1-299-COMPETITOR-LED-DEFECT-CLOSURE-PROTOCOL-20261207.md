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

**Current update 2026-12-08: see [A1-304](A1-304-TIMELINE-WINDOW-BOUNDED-METADATA-SOURCE-AUDIT-20261208.md), [A1-303](A1-303-ISSUER-PRODUCER-BOUNDARY-COMPETITOR-RESULT-AND-SEALED-FILE-GATE-20261208.md) and [A1-302](A1-302-MEDIAITEM-CURRENT-IDENTITY-OWNER-WORKER-AND-NAV45-RESULT-20261208.md).** The live branch advanced beyond the user-provided `8185a1f6` through bounded source audits and the SEALED_MP3_READY gate correction. Fetch the live branch HEAD; do not reset it to the old code checkpoint.

- The live #120 mode-0 Child-return now calls the existing class-backed deferred Factory coordinator and can return a rebuilt Child under exact signed same-call Child proof, setter generation and original Factory/host ABI checks. It is source-wired, not yet proven on the owner's phone.
- Current selection and worker admission now additionally require exact identity `Child Of6 == current Timeline MediaItem == original Source MediaItem`, same current PeriodID/SLOT_B and generation, with Timeline/setter re-reads against mutation/Next.
- The owner-approved file download is coded on the existing authenticated network worker and calls the existing file store, but the upstream original publisher semantic receipt producer is still missing. No valid certified `TrackId + AlbumId + editionId + duration` receipt, no proven sealed MP3.
- Bounded signed audit of Of6 plus six directly held object types found no semantic AlbumId/editionId/duration annotations, getters, named fields or Bundle-key reads/writes. This is limited to that graph; do not broaden into a general DEX sweep.
- [CI #48014691211](https://github.com/manufact-test/nomusic/actions/runs/48014691211) completed JVM and native ARM13 jobs successfully, but its exact verdict is `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `stage_a=NO_GO`, `stage_b_current_player_album_edition_attested=false`, `acoustic_product_proven=false`. Owner APK steps were skipped.
- BETA108/HONOR 50 audible FAIL remains the last device fact. No BETA109, no owner APK, no request for another listening test.

**Latest defect-loop result (A1-303):** ChromaSync's exact current-object/queue/file mechanism is the equivalent for queue/file selection and is already represented by the CELIKOM Child/Factory/current-MediaItem/worker path. `NO_EQUIVALENT_FOUND` for the separate Yandex publisher-semantic receipt: ChromaSync cannot certify Yandex AlbumId/editionId/original duration. Do not repeat this competitor comparison.

**Latest bounded source result (A1-304):** the exact signed Timeline Window `Tva$d`, its one-hop metadata and all 13 exact concrete population implementations were inspected in [CI #48045676686](https://github.com/manufact-test/nomusic/actions/runs/48045676686): SUCCESS, with zero semantic AlbumId/editionId/TrackId/duration candidates and zero Track/Album method edges. Together with A1-297 and A1-303, no concrete, already-evidenced original publisher API/callsite remains that can mint the required receipt for the exact current Track/Album/Source/setter generation.

**Stop condition:** do not launch another adjacent-object, general DEX or competitor scan, and do not weaken the required publisher TrackId + semantic AlbumId + editionId + original duration proof. Preserve ORIGINAL fallback. Resume source work only if genuinely new original Yandex API/callsite or source-object evidence appears. The product remains NO-GO; no BETA109, owner APK or listening request.

## 8. Required first steps in every continuation

1. Read `docs/android/NEXT-CHAT.md` and this A1-299 protocol.
2. Fetch the live branch ref; never rely on a remembered HEAD.
3. Read A1-294 through A1-298 and A1-204 for current evidence; read A1-248 and the ChromaSync crosswalk for the competitor role.
4. State the one bounded defect to close and its competitor counterpart before changing code.
5. Work continuously on that defect; do not stop after a status report. Report only meaningful results and blockers.

**This protocol supersedes older instructions that treated the ChromaSync comparison as permanently closed or prohibited all future competitor inspection. It does not authorize broad, unfocused rescans.**