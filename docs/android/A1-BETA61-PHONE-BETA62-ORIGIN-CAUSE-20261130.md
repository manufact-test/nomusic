# CELIKOM A1 — BETA61 phone result and BETA62 test batch (30 Nov 2026)

## Grounded BETA61 phone findings (user TXT; no raw export in repository)

- The attached TXT contained traces from earlier BETA60 and the actual BETA61 process; use only the BETA61 `DIAGNOSTIC_BETA_BUILD` summary for current source-chain conclusions. The local log was trimmed; missing early events cannot be declared absent globally.
- Current BETA61 target session still has **S01, S03–S07 = SAME_SELECTION**, **S02 and S08 = MISSING**. Previous BETA60 S02 was positive in a different run, so treat S02 as nonstable, not a proven build regression. `BUILDER_CHILD=CHILD_REF_ONLY`; **constructor and original child exact descriptor** match in the BETA61 read-only ledger (`DESCRIPTOR_BIRTH=CTOR_ONLY`), but no builder association was observed by the time the child was sampled. Process-wide builder calls present, not proof for this session. No alternative admission.
- `CTOR_WRAPPER=DIFFERENT_REF`; all BETA61 `CTOR_CREATOR_TRACK/ALBUM`, `CTOR_FLOW_TRACK/ALBUM`, and `CTOR_FLOW_REASON` were `UNRESOLVED`. Critically, code audit found `flowReason()` failed to decode documented exact constructor-wrapper classification statuses **10, 12, 14, 15, 17, 18, 19**; it incorrectly collapsed them into UNRESOLVED. This is diagnostic information loss, not an audio routing fix.
- Current exact target `WARM_AT_PREPARE=PENDING`; approved owner source and checked Range existed later. `GRANT_ADMITTED=NONE`, `SOURCE_FIRST=NOT_CONNECTED`, `SEEK=NOT_VERIFIED`; codec configured AAC for original sound. No replacement playback can be claimed.
- `PREPARE_COUNT=ONE`, `PREPARE_TO_FIRST_OPEN=UNDER_250MS`, original first offset `ZERO`, successful original opens and reads, `EXO_IO_FAILURE=NONE` on this run. This **only** measures the original source's observed prepare→successful open; it cannot establish delay until sound becomes audible, and does not disprove the owner's earlier intermittent delay report.
- Other limiting signals: `CURRENT_SETTER_ALBUM_UNSET`, `ALBUM_SCOPE=WRAPPER_TOKEN_ONLY`, publisher issuer allowlisted target not witnessed within exact selected session, no strict S08. Auto-start observed in log and remains a separate recorded UI defect; the requested playback batch does not touch it.

## BETA62 NAV82: bundled hypotheses in one read-only product build

Source `37501e23ba1b9cfd803461ceeddc00ce4a99a977`; full owner [CI #46396003625](https://github.com/manufact-test/nomusic/actions/runs/46396003625) **SUCCESS** (JVM job 141770044641; native/private draft job 141770229696); separate JVM [#46396003745](https://github.com/manufact-test/nomusic/actions/runs/46396003745) **SUCCESS**. BETA62 [private owner release](https://github.com/manufact-test/nomusic/releases/tag/untagged-d603283318cc1237cc6f), APK SHA256 `6abd2ca0f03cf11527e0e195018ddfa0f207d3ca1234f8eda73a92f0bb22a540`, 71,651,308 bytes, pinned owner signing certificate verified.

| Question | BETA62 finite diagnostic | Critical interpretation |
|---|---|---|
| Why isn't constructor-wrapper Track/Album proven? | `CTOR_FLOW_REASON` now decodes birth-not-found, pre-Flow, no creator, ambiguity, album missing/mismatch, missing Flow Track | Do not infer Track/Album if still unresolved |
| Was the wrapper already known at actual QAa ctor return? | `CTOR_FLOW_AT_BIRTH` captures exact bounded classification at the constructor callback | Historical only; may change later; not a selected renderer |
| Could builder return after the selected child event, causing stale snapshots? | `DESCRIPTOR_BIRTH_AT_EXPORT` and `BUILDER_RELATIVE_TO_CHILD`, recomputed by exact descriptor weak identity at export | Original `DESCRIPTOR_BIRTH` and S02 remain unchanged; no retrospective S02 promotion |
| Is the delay before or after original source first successful open? | Existing `PREPARE_TO_FIRST_OPEN` plus `FIRST_OPEN_TO_FIRST_READ` | Read requires positive bytes on the first originally opened instance before any reopen; not decoded PCM or speaker startup |
| Do previous alternative checks yield a selected authorized full source? | Existing `GRANT_ADMITTED`, `SOURCE_FIRST`, `S08`, source/edition controls | Fail closed; never claim audio substitution based on lab, counters or track titles |

BETA62 does **not** create an extra player, change actual vendor audio or its preparation, access account credentials, or weaken edition/album/grant checks. Reads no vendor media fields or raw bytes. Keeps all earlier owner-only beta drafts. No user retest until the full private native ARM13 owner build passes with unchanged own signing certificate and a verified APK hash.

## Next phone evidence

Install BETA62 over the prior CELIKOM package without clearing user data. Play «Как в 2010», seek forward/back and optionally Next/return. One exported TXT needed. Compare the exact selected-session diagnostics; no raw TXT committed. If the owner mentions delayed sound, distinguish that subjective symptom from observed source open and read buckets; timestamps do not prove acoustic onset.
