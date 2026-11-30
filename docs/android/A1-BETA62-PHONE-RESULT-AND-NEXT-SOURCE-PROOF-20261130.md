# CELIKOM A1 — BETA62 NAV82: owner phone result, 30 Nov 2026

**Source:** BETA62 signed owner APK from commit `37501e23ba1b9cfd803461ceeddc00ce4a99a977`, full ARM13 owner CI `46396003625` SUCCESS. The user's single Honor 50 TXT confirms `DIAGNOSTIC_BETA_BUILD=A1_BETA62_NAV82_2010_CTOR_CAUSE_OPEN_READ_READONLY_20261130`. This document contains ONLY sanitized categorical conclusions; **do not commit the owner's raw TXT**, tokens, IDs, signed URLs or audio.

## What the actual BETA62 export establishes

- Target: `TARGET_2010=ONE_SESSION`; `CAPACITY=OK`; `S01, S03, S04, S05, S06, S07=SAME_SELECTION`, **S02 and S08 remain MISSING**. This is a selected-original structural trace, not authorization or source-first replacement.
- `BUILDER_CHILD=CHILD_REF_ONLY`; `DESCRIPTOR_BIRTH=CTOR_ONLY` at selected child; `CTOR_WRAPPER=DIFFERENT_REF`; `CTOR_BUILDER_ORDER=CTOR_OBSERVED_FIRST`. Export re-check `DESCRIPTOR_BIRTH_AT_EXPORT=WEAK_OR_UNOBSERVED` and `BUILDER_RELATIVE_TO_CHILD=UNOBSERVED`: **not proof** that the builder later returned that same descriptor. The original constructor and selected child are related by exact descriptor observation, but no strict original builder S02 witness can be promoted retroactively.
- NEW: `CTOR_FLOW_REASON=OTHER_BIRTH_SCOPE_11` and `CTOR_FLOW_AT_BIRTH=OTHER_BIRTH_SCOPE_11`. Actual `StageBAudioEvidence.onNativeTrackWrapperCreated` source computes `atBirth=track==null?11:...`, where `track=currentScope(activeTrackScopes)`. **At birth, this constructor wrapper had NO active Track scope in the observer**. A *different* selected-child wrapper can have a valid Track link; status 11 is not a decoder failure, not proof of nonexistence of Track, and cannot authorize a same-track assumption. The exact creator/Flow Track/Album checks remain `UNRESOLVED`.
- `CURRENT_SETTER_ALBUM_UNSET`, `ALBUM_SCOPE=WRAPPER_TOKEN_ONLY`, `ID_PROVENANCE=ORIGINAL_CREATOR_KEY`; issuer `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`, strict `S08=MISSING`. A selected source is observed, but exact issuer+album+edition+epoch and selected active renderer still cannot be proven.
- `WARM_AT_PREPARE=PENDING`. Later `SIGNED_MPEG_READY=ONE`, approved owner grant, valid signed grant and Range are observed; **`GRANT_ADMITTED=NONE`**, `DECISION_ALTERNATE=NONE`, no alternate open/read, `SOURCE_FIRST=NOT_CONNECTED`. Original AAC config and playback observed, PCM output writes zero. This original-only result was **expected** for this read-only build.
- One prepare: `PREPARE_TO_FIRST_OPEN=UNDER_250MS`, `FIRST_OPEN_TO_FIRST_READ=UNDER_250MS` on first original opened instance, `ORIGINAL_FIRST_POSITION=ZERO`, positive original length matched requested length; `EXO_IO_FAILURE=NONE`. Neither bucket measures first decoded PCM or speaker onset, and neither rules out intermittent user-reported several-second startup.
- Reopened original source `REPEATED`, `SAME_POSITION`, `SAME_INSTANCE` for the target session; `SEEK=NOT_VERIFIED`. Do not claim a forward/backward DataSpec offset change just because seek was attempted.
- `BETA_OWNER_AUTO_START=START_REQUESTED/ENABLED` occurs in log, preserving the previously recorded unintended-auto-start UI issue separately. No audio-causal inference.
- Export had rotated local logs (`LOG_TRIMMED`) and `CONTEXT_MISSING_104`, but successful main-process snapshot; use the bounded per-session summaries rather than treating missing raw history as globally absent.

## Next evidence matrix (H43–H53; no new audio method)

| H | Question / discriminator | BETA62 result | Status / next action |
| --- | --- | --- | --- |
| H43 | Constructor wrapper had a live selected Track scope *at birth* | `OTHER_BIRTH_SCOPE_11` = no current observer Track scope | FAIL for exact birth-scope attribution; investigate creator call chain without guessing by ID |
| H44 | Descriptor constructor wrapper is same Java object as selected child wrapper | `DIFFERENT_REF` | FAIL; explicitly test separate producer and selected-child provenance |
| H45 | Selected descriptor also returned from old builder before/after child | `CTOR_ONLY` at child; weak/unobserved at export | UNKNOWN; no retrospective S02 promotion |
| H46 | One original prepare reaches positive first open/read promptly | two successive <250ms coarse buckets | PASS_PHONE for original source I/O only; acoustic start UNKNOWN |
| H47 | Requested forward/back seek changes selected original DataSpec positions | repeated `SAME_POSITION` | UNKNOWN/NOT_VERIFIED; correlate actual seek command with exact current epoch, not just opens |
| H48 | S02 builder proof present for selected descriptor | `MISSING` | FAIL_PHONE for diagnostic proof; constructor itself seen |
| H49 | Exact issuer+album/edition and active selected renderer proved | `CURRENT_SETTER_ALBUM_UNSET`, `S08=MISSING` | UNKNOWN/NO-GO; do not lower identity gate |
| H50 | Alternate ready *at* selected source prepare | `PENDING`, later signed ready | FAIL for this play; original is correct one-epoch fallback |
| H51 | Alternate grant admitted and decoder reads alternate | admission/read NONE, original AAC | NOT CONNECTED BY DESIGN; no acoustic claim |
| H52 | Owner startup delay caused by original DataSource open/read | both under 250ms in this session | UNKNOWN; speaker onset and other startup phases not measured |
| H53 | Unrequested Start recorded | `BETA_OWNER_AUTO_START=START_REQUESTED/ENABLED` | OBSERVED; separate UI task, do not mix with source-first |

## Next engineering direction — broad but nonconflicting

1. **Before another owner APK:** audit exact original QAa constructor callsites and per-object wrapper birth contexts, including why the constructor wrapper has no `activeTrackScopes` on creation while the selected child is bound to another wrapper. Analyze all six constructor paths together, distinguish sibling/prefetch/creator and selected source. Capture only exact Java reference/registered bounded lifecycle, not titles or private IDs.
2. Within the same existing observer, if needed, add one **read-only bundle** of discriminators for selected-child descriptor, constructor-wrapper birth timing/call context, builder-relative lifecycle, original selected period/renderer and issuer/Album identity; keep original sound and strict NO-GO if any boundary remains unproven.
3. Independently validate alternate codec/duration/range/seek contract at the owned lab boundary. NEVER substitute MP3 bytes under AAC offsets, introduce a second player, route via PCM, or assume successful lab seeks prove Yandex integration.
4. Only when exact selected source/album/edition/epoch, full compatible resource metadata and renderer provenance are established consider one source-first candidate *before* prepare. In this BETA62 evidence that threshold has not been reached.

Preserve BETA56–62 draft assets and experiment branch. No raw TXT in repo. Do not touch Windows, main, stable, OTA, production or archives.
