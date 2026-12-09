# A1-299 — CELIKOM Android A1: mandatory competitor-led execution contract

Date: 2026-12-09 (updated for BETA112).
Repository: manufact-test/nomusic.
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112.

## 0. Superseding owner decision — 2026-12-09 / BETA112

The owner explicitly selected the F_ckCensor FileInfo-response + Cipher-pass-through route after the BETA109 phone trial and instructed implementation of the competitor mechanism without another permission request. This decision supersedes the older no-FileInfo-mutation/no-Cipher restrictions in this protocol and the BETA109/BETA110 handoffs **for this BETA112 experiment**.

Current active path: real Yandex FileInfo request TrackId → exact request/response correlation → CELIKOM signed MP3 grant for that same TrackId → structural FileInfo DTO URL/codec/key/bitrate rewrite → marker-key-only Cipher byte pass-through → Yandex's existing player pipeline. The old Child → Factory → DataSource route is disabled for this experiment. Do not revive its publisher-semantic receipt blocker or require a rebuilt Child/Factory before testing BETA112. If the new route produces audible replacement, the old route can be retired after that proof; until then keep it frozen as rollback history.

The owner has already authorized this route. **Do not ask again whether FileInfo response replacement or Cipher pass-through is allowed.** Keep the exact request TrackId, CELIKOM owner session, signed server grant, verified MP3 range and original fallback. Do not invent a Yandex account, clear data, uninstall, log out or reauthorize.

License boundary remains: reproduce behavior independently; do not copy GPL-licensed F_ckCensor source code, obfuscated names, descriptors, binary code or signing material. See A1-315 and current NEXT-CHAT.md for the implementation and CI checkpoint.

**Authority:** this is the single source of truth for HOW Android A1 work is performed. Technical audit documents record evidence; they do not override this execution contract. If an older handoff, a historical document, or a previous chat prompt conflicts with this file, this file and the current NEXT-CHAT.md win.

## 1. Owner decision — the competitor leads implementation

CELIKOM Android A1 is developed by reproducing the proven behavior of the best-matching competitor mechanism in the live Yandex #120/HOST0 process. For the current BETA112 owner trial, **F_ckCensor is the primary reference** for Retrofit FileInfo response replacement and marker-key Cipher pass-through. ChromaSync Clone 3.0.1 remains a historical reference for the older source-first Child/Factory/DataSource route, which is currently frozen and disabled for this experiment.

The selected competitor is a **permanent technical reference**, not a one-time research topic, not a last resort, and not something to consult only after several days of custom investigation.

The required order is:

**observe the exact failure → inspect the corresponding competitor mechanism → compare it with the live CELIKOM code → implement the smallest equivalent correction → test → CI/build → owner APK only when the real route is reachable → owner acoustic result.**

When an owner diagnostic says that a build does not work, the next technical action is to return to the exact corresponding competitor responsibility and compare it with the implementation. Do not start by inventing another architecture, another theory, another broad audit, or another counter.

## 2. Mandatory work cycle — follow this for every concrete defect

### Step A — establish the actual failure

- Read the latest owner diagnostic or exact CI failure relevant to the defect. Private diagnostics remain local and must never be committed.
- Identify the exact failing stage: FileInfo request/response hook registration, request TrackId capture, response correlation/status/body shape, signed CELIKOM grant, DTO URL/codec/key rewrite, Cipher marker init/update/doFinal, or—when the older route is active—Child return, Factory installation, DataSource open/read/seek/close, selected Period/SampleStream and original Renderer.
- Separate a producer-side read from bytes actually consumed by the selected original Renderer. Never call producer bytes "working audio".

### Step B — inspect the matching competitor mechanism BEFORE changing code

- For the current BETA112 route, open the retained F_ckCensor source/evidence for FileInfo Response construction hooks, structural DTO patching, marker-key Cipher init and byte pass-through. For a future source-first route, use the ChromaSync 3.0.1 crosswalk.
- Inspect the concrete implementation/evidence for that responsibility, not merely a generic summary of the competitor.
- Trace the equivalent behavior end-to-end: real FileInfo request TrackId, response constructor/classloader, response status and body, URL/codec/key fields, signed CELIKOM replacement grant, Cipher init/update/doFinal, and original Yandex playback pipeline.
- Compare that behavior with the **current live CELIKOM code**, not an old commit or an assumed implementation.
- Identify the exact mismatch. Do not make a code change until the competitor counterpart and the CELIKOM target point are known.

For a systemic defect, competitor comparison happens immediately. For a small isolated typo/condition/register-decoder bug, one focused fix is allowed, but if the same root cause survives one or two meaningful attempts, the next action is mandatory competitor comparison. A meaningful attempt means a real code change plus a regression test; another report, counter, scan or repeated build is not an attempt.

### Step C — implement, do not just describe

- Transfer the competitor's **behavior and mechanism**, not its obfuscated names, descriptors, binary code, signer or GPL source code.
- For BETA112, implement the FileInfo Response + Cipher route as a separate response-substitution path; do not force it through the old Child → Factory → DataSource architecture. Use the exact TrackId from the real FileInfo request, a fresh signed CELIKOM MP3 grant for that same ID, structural DTO detection, and marker-key-only Cipher pass-through.
- Keep the original Yandex player and its playback pipeline. Do not create a second player. A missing/invalid grant leaves the original response untouched. Keep the old source-first route frozen/disabled until audible proof determines whether it can be removed.
- Add focused positive and negative regressions for the exact response, grant, DTO-shape and Cipher behavior.
- Continue through the work cycle. Do not stop after writing an analysis, a proposed plan, a status report or a new document.

### Step D — verify the actual changed behavior

- Run the focused regression, required JVM tests, Android 13 ARM13/native gates and applicable signer/build checks.
- Inspect the final CI result and logs. A pending, canceled or unrelated workflow is not a pass.
- A green synthetic test or static scan is not an audio success. State precisely which stage it proves.
- If the test/build fails, return to Step B for the **same failing boundary**, inspect the competitor's corresponding behavior again, correct and rerun. Do not drift into a neighboring subsystem.

### Step E — APK and owner verification

- Do not make diagnostic APKs just to collect more counters.
- Build/sign a private owner APK only after the FileInfo response hook, exact request TrackId correlation, signed MP3 grant, DTO rewrite and Cipher hooks are wired and the applicable CI/Android 13 gates pass. BETA112 does not need to rebuild a Child/Factory; it exercises the competitor response route directly in the existing Yandex player pipeline.
- Keep the existing owner signer and UPDATE_EXISTING. Never uninstall, wipe app data or reauthorize the Yandex account.
- Ask for one owner HONOR 50 acoustic test only when the APK genuinely exercises the corrected FileInfo/Cipher route. Actual audible replacement is the acceptance result.
- If the acoustic test fails, return to Step B at the exact failing stage. Do not defend the build with CI success.

## 3. What does NOT count as progress

The following are not substitutes for the implementation cycle:

- another long report or another handoff document;
- another broad DEX census or an adjacent-class scan without new concrete publisher-origin evidence;
- adding counters, diagnostic labels or synthetic fixtures that do not exercise the failing live route;
- repeating a known-negative audit;
- a successful CI run that does not prove the changed stage;
- producer-side DataSource reads that are not consumed by the current original Renderer;
- another APK that cannot exercise the actual connected FileInfo/Cipher response route (or, when explicitly reactivated, the source-first path).

Documentation is updated at a real checkpoint or handoff. Do not create documentation-only commits as a substitute for fixing the defect. Do not send minute-by-minute progress reports; continue working and report the meaningful result or the one genuine blocker.

## 4. Current F_ckCensor evidence and BETA112 implementation boundary

F_ckCensor Android source at commit `9125d098abd2a050e64e85f972a600ff22499184` is the current behavioral reference for BETA112. The relevant route is: hook the real `retrofit2.Response` constructor for FileInfo, correlate its original request TrackId, structurally locate and rewrite the FileInfo DTO URL/codec/key/bitrate, then pass raw MP3 bytes through only when `Cipher.init` receives the marker key. The owner-supplied F_ckCensor source is GPL-3.0; CELIKOM reproduces this behavior independently and does not copy its source.

BETA112's CELIKOM-specific adaptation uses a fresh CELIKOM-signed MP3 grant for the exact request TrackId instead of F_ckCensor's local replacement list. It keeps the original response untouched if the server does not grant a replacement, detects obfuscated DTOs by structure, and waits at most three seconds for the already-started grant prefetch on a background response thread. The old Child/Factory/DataSource route is disabled for this trial. Error-response rescue/cache ancillary hooks are not assumed necessary until the actual FileInfo response status and phone trace show they are needed.

## 5. Historical ChromaSync evidence and its exact boundary

The owner-supplied ChromaSync Clone 3.0.1 artifact has SHA-256:
4e6edb1c471f6b3715ae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d.

Its embedded host is a separately re-signed/renamed Yandex #120 clone, not the publisher-signed original. Use the original signed Yandex #120 for host ABI and publisher-semantic identity claims. The public Desai0/ChromaSync-Mobile repository was checked; its README does not expose the Android implementation source. The implementation evidence used here is the owner-supplied clone artifact and the retained crosswalks.

The already established competitor responsibilities are recorded in:
- A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md;
- A1-CHROMASYNC-REFERENCE-LED-EXECUTION-PLAN-20261202.md.

The recovered chain includes the mode-2 player-type gate, mode-1 source/MediaItem-like argument replacement, mode-0 Child construction with replacement Factory, and Factory Proxy → DataSource Proxy → local-file reader. Its queue/file bridge binds the current playable context and pending queue/generation to the associated local file and duration.

CELIKOM already has corresponding source-level roles: live mode-0 Child/Factory return, exact current MediaItem/Period/SLOT_B identity, owner-file worker/store, and the class-backed #120 Factory/DataSource path. Their actual runtime connection and selected Renderer consumption are not yet proven. The next implementation review must compare the **live code path** against the exact competitor behavior and find any demonstrated unported behavior; do not assume that a previous crosswalk alone proves parity.

**Specific no-equivalent boundary:** A1-303 found NO_EQUIVALENT_FOUND for a separate Yandex publisher-semantic receipt containing original TrackId + semantic AlbumId + editionId + original duration on the same original Track/Album/Source/setter generation. ChromaSync's local queue/file registry is not a Yandex publisher certificate and cannot mint those values. Do not force-fit its local identifiers into the publisher receipt.

**A1-308 closed the one URI-producer follow-up from A1-307 negatively.** That exact producer and its one known direct caller showed no direct Track/Album calls, fields or allowlisted semantic identifiers; one argument origin remained unresolved. Do not repeat that audit, scan other MediaPlayer/MediaExtractor paths, or broaden into a DEX census. A new audit is allowed only if genuinely new, concrete original-publisher source evidence appears and the question is bounded in advance.

A NO_EQUIVALENT_FOUND result is specific to that responsibility. It does not cancel the permanent competitor-led workflow for other concrete defects.

## 5. Product invariants — do not change to make a test pass

- One original Yandex #120/HOST0 player.
- Existing class-backed Child → Factory → DataSource architecture.
- Preserve exact Period/SLOT_B/MediaItem identity, original Track/Album/Source references and setter generation.
- Keep SOURCE_FIRST_BATCH_READ_ONLY=true until the complete admission contract is proven.
- Missing or ambiguous publisher identity means ORIGINAL fallback, never guessed replacement.
- Keep publisher TrackId, semantic AlbumId, editionId, original duration, current source, exact Track/Album object, queue/PeriodID/SLOT_B and generation as separate evidence dimensions.
- Preserve DataSpec range/position, first-open, read, seek, EOF, close and transfer-listener semantics.
- Preserve owner signer and UPDATE_EXISTING.
- No second player/decoder, PCM/AudioTrack injection, late audio mixing, WebView player, manual clock/seek, signature spoofing, Passport/DRM/auth evasion, Play Protect weakening, permission expansion or new token export.
- No public competitor binary/module redistribution.
- Do not touch Windows, main, backend, payment or Chrome Store.

## 6. What constitutes a working result

The required chain is:

**exact current selected item/Track/Album/edition/queue generation → original Child → installed class-backed Factory → exact DataSource first-open/read → same current Period/SampleStream → original Renderer/decoder → intended alternate song audible.**

A static scan, synthetic test, CI build, grant, owner-file-store fixture, positive DataSource producer read or codec registration alone does not close the product defect.

The product is complete only after the owner confirms the intended alternate song is audible in the original Yandex player and all original fallback/Next/seek behavior remains correct.

## 7. Current factual checkpoint — 2026-12-08

- Last owner-device result: BETA108 on HONOR 50 — audible FAIL; original audio played. The earlier 29,379 alternate producer reads did not prove selected Renderer consumption. No BETA109 or owner APK has been issued.
- The live mode-0 Child hook is connected to the deferred class-backed Factory path at source level. Exact Child Of6 == current Timeline MediaItem == original Source MediaItem, PeriodID, SLOT_B and setter-generation gates are retained and rechecked.
- Owner worker/store and SEALED_MP3_READY admission guard are source-wired and regression-tested; a real current-selection sealed file and active Renderer consumption are not proven.
- The upstream original publisher semantic receipt producer remains missing: no proven production caller supplies TrackId + semantic AlbumId + editionId + original duration for the same original Track/Album/Source/setter generation.
- A1-303 established that ChromaSync has no equivalent for that Yandex-specific publisher receipt. Do not pretend otherwise.
- A1-307 found one exact signed-2025 MediaPlayer source/prepare/start callsite. A1-308 traced its exact URI producer and one known direct caller and closed that lead negatively. CI #48112461265: SUCCESS, 30 synthetic tests PASS. This does not establish a selected source or publisher receipt.
- SOURCE_FIRST_BATCH_READ_ONLY=true; ORIGINAL fallback mandatory; product NO-GO; no BETA109, owner APK or listening request.

## 8. Required first steps in every new chat

Read only these documents first:
1. docs/android/NEXT-CHAT.md — the short current handoff and immediate task.
2. This A1-299 file — the mandatory execution contract.
3. docs/android/A1-294-BETA108-HONOR50-FAIL-REAL-FACTORY-SOURCE-FIRST-GAP-20261207.md — exact real-device failure and original null-dependency gap.
4. docs/android/A1-303-ISSUER-PRODUCER-BOUNDARY-COMPETITOR-RESULT-AND-SEALED-FILE-GATE-20261208.md — what the competitor does and does not provide.
5. docs/android/A1-308-EXACT-MEDIAPLAYER-URI-PRODUCER-NEGATIVE-RESULT-20261208.md — the latest closed URI lead.
6. docs/android/A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md — exact competitor chain semantics.

Do not read every historical A1-294–A1-308 document in sequence. Open A1-295/296/297/298/300/301/302/304/306/307 only when a specific implementation question requires that exact evidence. Those files are historical evidence, not competing execution instructions.

At the start:
1. Fetch the actual live branch HEAD; never rely on a HEAD copied from a prior chat.
2. Inspect the current code path and latest owner/CI evidence.
3. Perform the code-level competitor comparison required by Section 2 before any systemic code change.
4. State internally the exact mismatch, then implement and test it. Do not send an interim report instead of doing the work.

**Immediate next work:** inspect the current live CELIKOM mode-0 Child → class-backed Factory → DataSource path against the exact ChromaSync mode-0/Factory/DataSource/local-file behavior. Compare the implementation itself, not just old summaries. Implement any concrete behavior gap found and add focused regressions/CI. Do not start another DEX/MediaPlayer/MediaExtractor metadata audit. If no code-level gap exists, preserve all publisher gates and report the single remaining external blocker: the missing original Yandex publisher-semantic receipt. Never fabricate it or produce a no-op APK.

This contract is mandatory. The goal remains one working CELIKOM APK with real alternate audio in the original Yandex player.
