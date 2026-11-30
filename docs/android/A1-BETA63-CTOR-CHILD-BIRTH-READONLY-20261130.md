# CELIKOM A1 — BETA63 NAV83 ctor-vs-child selected source diagnostic (30.11.2026)

Owner BETA62 observations and H43–H53: [BETA62 result](A1-BETA62-PHONE-RESULT-AND-NEXT-SOURCE-PROOF-20261130.md). The user has **not** submitted BETA63 phone evidence yet.

## Motivation
BETA62 showed exact selected descriptor constructed with a different wrapper than the selected child; constructor-wrapper status `OTHER_BIRTH_SCOPE_11` means the original observer's `activeTrackScopes` was null at that wrapper's birth. The selected child later has a valid source lineage, but no proof that the constructor wrapper is the same Track/Album, and S02/S08 remain MISSING. Guessing by track title/ID or adopting another player is prohibited.

## Candidate implementation
Commit `fce266343df5f1ea4f7ffa2796c99568d2e2a6dc` adds **only read-only finite reference-based evidence** to `StageBAudioEvidence` and `NativeSourceBatchTrace`, using existing constructor and selected child hooks. It never mutates descriptors or audio, does not create players, does not relax issuer/album/edition/grant/renderer checks, and retains weak-reference bounded histories.

New per-session categorical outputs:

| Output | What it distinguishes |
| --- | --- |
| `CTOR_DESCRIPTOR_TRACK_SCOPE` | active Track scope at descriptor constructor callback (not wrapper birth) |
| `CTOR_DESCRIPTOR_WRAPPER_SCOPE` | active wrapper scope at descriptor constructor callback vs exact ctor wrapper |
| `CTOR_BIRTH_SCOPE` | constructor wrapper historical birth in none / pre-Flow / Flow-with/without-Album |
| `CTOR_BIRTH_CREATOR` | born within signed exact creator owner scope or another scope |
| `CTOR_BIRTH_TRACK` | exact birth Track Java reference compared with selected Track |
| `CTOR_BIRTH_LATER_FLOW` | same historical creator Track later emitted Flow, without claiming current selection |
| `CHILD_BIRTH_SCOPE` | selected child wrapper historical birth classification |
| `CHILD_BIRTH_CREATOR` | selected child born within original exact creator |
| `CHILD_BIRTH_TRACK` | selected child's exact birth Track compared with selected Track |
| `CHILD_BIRTH_LATER_FLOW` | child wrapper historical creator Flow emission |
| `CTOR_CHILD_BIRTH_TRACK_PAIR` | both birth Track references same/different/missing (never infer identity from IDs) |

Every output is diagnostic only; `S02` requires the original builder-result exact descriptor, `S08` requires active selected renderer and exact Track/Album/edition+epoch, none may be promoted by these probes.

## Testing/delivery gate
- Candidate Java test marker `BETA63_CTOR_CHILD_BIRTH_BUNDLE_READ_ONLY_PASS` on a synthetic exact target and wrong-source negative controls; no real phone proof.
- New build markers `NAV_V63_2010_CTOR_CHILD_BIRTH_BUNDLE_READONLY` and `A1_BETA63_NAV83_2010_CTOR_CHILD_BIRTH_BUNDLE_READONLY_20261130`.
- BETA63 owner APK is now **VERIFIED READY**: exact source `4b51edfe9051f82f7f4b03790fd44ba733c00f1d`, full [CI #46402436793](https://github.com/manufact-test/nomusic/actions/runs/46402436793) SUCCESS (native `141792268325`, JVM `141792067161`). Owner persistent signer matches installed signing certificate; install mode `UPDATE_EXISTING`. Unpublished draft release `463238658`, four uploaded assets; [exact APK](https://github.com/manufact-test/nomusic/releases/download/untagged-a4e5d0669d5b9b8fd8ce/CELIKOM-A1-2010-BETA63-CTOR-CHILD-BIRTH-BUNDLE-HONOR50-20261130.apk), 71,651,308 bytes, SHA256 `dc68fb64790925009bab3a973369adbe7a23445f5190f86c51d82d27bb11c096`. This is a validated diagnostic APK, **not validated alternate music or seek**.
- Intended owner test: update in place (no deletion/data clearing), play «Как в 2010», seek forward/back and Next/return, export exactly one TXT; original AAC expected.
- Do not claim source-first, alternate seek or acoustic success until evidence is proved on Honor 50. Keep BETA56–62 private drafts, previous rejected approaches, Windows/main/stable/OTA/backend/archives unchanged.
