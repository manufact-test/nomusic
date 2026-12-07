# CELIKOM Android A1 — current handoff (2026-12-07)

**READ FIRST:**
1. `A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — current mandatory work method.
2. `A1-294-BETA108-HONOR50-FAIL-REAL-FACTORY-SOURCE-FIRST-GAP-20261207.md` — exact live Child/Factory blocker.
3. `A1-295-BETA108-FAIL-FIRSTOPEN-CERTIFIED-ISSUER-BRIDGE-20261207.md` and `A1-296-SOURCE-FIRST-EXACT-ISSUER-CURRENT-PERIOD-QUEUE-JOIN-20261207.md` — existing source-only contracts.
4. `A1-297-SIGNED-ALBUMID-ANNOTATED-CALLSITE-CFG-PROVENANCE-20261207.md` and `A1-298-DEX-REGISTER-DECODER-CONST4-WIDE-ALIAS-REPAIR-20261207.md` — latest signed issuer/CFG evidence.
5. `A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md`, `A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md`, then `A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`.

## Repository and current branch

- Repository: `manufact-test/nomusic`.
- Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Last inspected code HEAD before this docs-only update: `b02795cf23bf60bc6d109d449c56045dd2379638`. Fetch the live branch ref before any code edit.
- This documentation checkpoint changes no Android runtime code, APK, signer, CI workflow or release.

## Product truth — do not soften it

- BETA108 on HONOR 50: **audible replacement FAIL**.
- `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`.
- The live original mode-0 Child return calls `CelikomMode0SourceFirstChild120.chooseAtOriginalChild` with `null,null,null,null` for the selection/dependency inputs. The coordinator correctly returns the original Child. This is the known live source-level blocker.
- 29,379 positive ALT reads were on an unselected producer DataSource. They do not prove that the active SampleStream, Renderer or decoder consumed the alternate bytes. The device played original AAC; CELIKOM MP3 replacement was not heard.
- A1-295 and A1-296 provide source-only resolver and current PeriodID/SLOT_B/queue contracts. They are not wired into the live Child hook and do not materialize the owner's signed file for the exact current selection.
- No BETA109, no owner APK and no new listening request while the live route remains disconnected.

## Mandatory working method

Follow A1-299 without exception:

1. A small local defect gets one focused fix and regression.
2. A systemic identity/queue/Child/Factory/DataSource/first-open/renderer defect gets a targeted ChromaSync comparison immediately, or after at most one or two meaningful own-side attempts.
3. Reproduce the competitor behavior in an isolated test/CI fixture, map its role to the exact #120 ABI, then implement the smallest equivalent in the existing CELIKOM class-backed path.
4. If the competitor has no equivalent, record that fact and stop searching that area. Do not force-fit it or start an endless DEX sweep.
5. A repeated report, new counter, broad scan or APK that cannot reach the connected route is not a meaningful attempt.

ChromaSync is the permanent technical reference. Its already recovered mode-0 Child/Factory replacement, mode-1 source-object replacement, mode-2 player gate, Factory Proxy → DataSource Proxy → RandomAccessFile, and separate queue/object/file bridge are recorded in the crosswalk. The public Android repository currently contains a README only; use the retained owner-supplied Clone 3.0.1 artifact and existing sanitized evidence. ChromaSync's queue/file bridge does not prove publisher-semantic Yandex AlbumId or editionId.

## Current issuer-analysis status

- The signed #120 audit has 10 annotated `@albumId` callsites. The successful focused run [#47910510049](https://github.com/manufact-test/nomusic/actions/runs/47910510049) traced 99 upstream callsites but still found no publisher Track/Album formal origin: nine target paths remain `CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED`, one is `CFG_UNSUPPORTED_BOUNDARY`; edition annotation count is zero.
- Latest branch HEAD `b02795cf23bf60bc6d109d449c56045dd2379638` includes class-hierarchy and casted-receiver tracing. Latest signed gate [#47911628502](https://github.com/manufact-test/nomusic/actions/runs/47911628502) failed a synthetic expected-origin assertion before the signed original was downloaded/scanned. Do not call this a publisher negative result.
- Do not expand the CFG indefinitely. Any next issuer-analysis change needs one named question, one focused attempt, a synthetic regression and a stop condition. Competitor comparison is not a substitute for independent publisher identity.

## Non-negotiable architecture and release boundaries

- Keep one original Yandex player, compatible #120/HOST0, current owner signer and `UPDATE_EXISTING`.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`; missing or ambiguous identity means original source.
- Use the existing class-backed `CelikomOriginalFB0Factory120` / `CelikomLocalFB0DataSource120` path and exact #120 ABI. Do not substitute the generic Proxy scaffold for the real class/listener ABI.
- Preserve exact current Track/Album/edition/queue generation, original PeriodID/SLOT_B, full-file UC2 semantics and Next/prefetch invalidation.
- No second player, PCM/AudioTrack workaround, late mixing, custom decoder, signature/auth/DRM bypass or Play Protect weakening.
- No public release; do not touch `main`, Windows, backend, payment or Chrome Store. Keep owner phone TXT private and outside GitHub.

## First bounded task after this handoff

Compare the exact live `ExitCallsiteWitness` mode-0 Child-return hook with ChromaSync's mode-0 Child/Factory handler and its queue/object/file bridge. Determine precisely how ChromaSync supplies the current playback object and associates it with the local file before Factory construction. Map that behavior to the existing #120 `CelikomMode0SourceFirstChild120` and class-backed `CelikomOriginalFB0Factory120` path. Do not copy competitor class names or binary code. Keep the publisher AlbumId/edition issuer gate separate and do not generate an APK until the real Factory is returned by the live hook.

**Continue from this exact state. Do not restart the project, do not redesign the architecture, and do not replace the competitor-led workflow with another open-ended self-directed investigation.**