# CELIKOM Android A1 — №248: bounded ChromaSync identity-bridge comparison and return to plan №204 — 06.12.2026

## 1. Purpose and hard scope

> **Policy update 2026-12-07 — A1-299 supersedes the blanket stop wording below.** The bounded comparison recorded here is complete for the specific BETA84 identity-bridge question; it does not close ChromaSync as a reusable reference. For every later concrete systemic defect, a targeted comparison of the equivalent competitor role is required after at most one or two meaningful own-side attempts (or immediately for architectural defects). The old stop condition below still prohibits broad, unfocused competitor sweeps; it does not prohibit defect-by-defect inspection. See [A1-299](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md).

This is a **small carry-forward check**, not a new architecture, not a new diagnostic campaign and not a reason to reopen the competitor sweep.

Owner asked to compare the already studied ChromaSync Clone 3.0.1 implementation with the current #120/BETA84 path, recover only the useful identity-binding part, record it, and return immediately to the existing plan №204.

**Stop condition for this historical checkpoint:** the specific BETA84 identity-bridge comparison is complete. Do not repeat a general competitor/source/DEX sweep or inspect unrelated adjacent classes. This does not block a future targeted comparison when a new concrete systemic defect appears; follow the A1-299 defect loop.

## 2. Competitor mechanism already recovered

The authoritative prior crosswalk is [A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md](A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md), especially sections 4–5 and the three role rows.

ChromaSync's useful identity mechanism is **not TrackId alone**:
- `rr.a` resolves the current playable through a ThreadLocal context;
- it searches pending queue records and weak references;
- it checks the stored object against the exact current Chain argument;
- only then does it resolve the source key to the `qr` record carrying the local file, donor/source object and duration;
- the separate player-path `w9` maintains its source map and local-file association.

The useful portable rule is: **bind replacement eligibility to the exact current playback object/queue context and its generation, then resolve the corresponding file; invalidate stale mappings on source/queue change.** Do not treat title, TrackId, a prefetch result, or a stale queue record as sufficient identity.

This is a semantic design pattern only. The ChromaSync embedded host is not an issuer-signed source of Yandex IDs and its obfuscated classes are not to be copied into #120.

## 3. Exact comparison with current #120/BETA84

The current CELIKOM implementation already has native counterparts for much of the same discipline:
- `CURRENT_MEDIAITEM_SOURCE` and `CURRENT_MEDIAITEM_LOGICAL_ID` observers;
- read-only live queue `SLOT_B` membership checks against the engine's queue holder;
- generation/source invalidation around original source setter and prepare;
- exact object lineage from Track/Album/source creator into the source wrapper and nested Factory/DataSource;
- BETA84 first-open Factory → nested DataSource identity observation;
- S01–S08 and `DIRECT_LO96_TARGET_STREAM_*` evidence for the selected period/stream path.

These are not interchangeable with ChromaSync's own queue classes. They are the #120-side implementation of the same *kind* of object-identity and stale-generation protections.

### What the comparison resolves

The competitor does **not** provide a missing Yandex `TrackId`, `AlbumId` or `editionId`. Its queue resolver uses its own object/source registry to find a donor file. It cannot certify publisher identity or edition metadata for the selected Yandex source.

Therefore, do not add another ID guess, queue scan, or competitor class search. Reuse the principle already represented in #120: exact current item/source/queue identity plus generation checks, with the original publisher IDs remaining independently required by the existing grant contract.

### Single bounded open join

The remaining useful question is not “how does ChromaSync work?”—that is already answered. It is whether the already-observed #120 current MediaItem / live SLOT_B queue-holder identity can be joined to the exact Track/Album/source creator and the already-proven selected Child → Factory → first DataSource chain **within the same current generation**.

Use only the existing evidence and existing hooks/callsites. Do not create another broad diagnostic layer. If the exact join is not already available, mark it OPEN and continue with the first unresolved item in №204; do not hold the project in competitor research.

Publisher `TrackId`, real `AlbumId`, and distinct `editionId` remain separate issuer-identity requirements. ChromaSync's queue/file association does not solve them.

## 4. Decision and return to №204

**Competitor identity-bridge comparison: DONE for this bounded BETA84 scope.** The portable principle is captured above. No broad competitor sweep is authorized; targeted per-defect comparisons remain required by A1-299.

**Next work returns to the existing №204 sequence**, using the BETA84 evidence already received:
1. keep the current #120/HOST0 architecture, owner signer and `SOURCE_FIRST_BATCH_READ_ONLY=true`;
2. continue from the first actually unproven selected-current-source / publisher identity / Child → Factory → DataSource join;
3. reuse existing current-item, SLOT_B, source-generation, S01–S08 and nested-DataSource evidence; do not re-instrument them without a specific contradictory fact;
4. do not enable alternate routing until the existing №204 admission criteria are met;
5. continue through real alternate open/read and the original decoder only after the preceding joins are proven.

No change to the main plan №204. This note narrows the competitor carry-over; it does not replace or reorder №204.

## 5. Hard anti-detour instructions for the next chat

- Do not restart a broad ChromaSync sweep. For each new systemic blocker, perform the targeted equivalent-role comparison required by A1-299.
- Do not launch another DEX census, signed-package acquisition, or unrelated diagnostic CI.
- Do not create new queue/TrackId/AlbumId/edition hypotheses from names or numeric fields.
- Do not repeat BETA84 diagnostics unless the owner supplies a new TXT or a specific existing evidence contradiction is identified.
- Do not touch Windows, backend, OTA, `main`, `stable`, host, signature or release configuration.
- Do not change architecture or disable read-only/source-first protections.
- Do not stop after another explanatory report: make the next concrete step in the existing №204 work sequence.

## 6. Source checkpoints

- Current branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Source HEAD before this documentation-only checkpoint: `b8c1ab269f07bb83eab87370652e198e886d1d3d`.
- BETA84 runtime/source checkpoint: `9aa38c9d1e6ed7488c7081e4bed9b51955e006fa`.
- Competitor role and queue/file semantics: [ChromaSync → Yandex #170 exact-chain crosswalk](A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md).
- Prior competitor sweep closure: [Competitor and Track Flow review](ANDROID-A1-COMPETITOR-AND-TRACK-FLOW-REVIEW-20261116.md).
- Current BETA84 wait/diagnostic record: [№247](A1-247-NEXT-CHAT-BETA84-HONOR50-WAIT-OWNER-DIAGNOSTICS-20261206.md).
- Immutable main execution plan: [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md).
- Architectural constraints: [№229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md).

**No runtime source, host, signature, APK or CI configuration changed in this checkpoint. Documentation only.**
