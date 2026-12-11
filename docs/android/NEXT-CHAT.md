# CURRENT HANDOFF — CELIKOM Android A1 / A1-379

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Last verified branch HEAD before documentation cleanup:** `669b05a346a032e043b776112b5620a9ea5118b7` (A1-379 workflow-only CI correction). Recheck live HEAD before work.  
**Code HEAD:** `e2a4396a20598a80ef037b8529efad3f7bc43ccc`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Owner decision and goal

- A1-369 is **REJECTED**.
- The dark/neutral Stop button is the only accepted change. Do not recolor or redesign it.
- Start / Stop / Restore original are **not owner-confirmed as audible working**.
- Goal: produce exactly one private APK for HONOR 50, installable as **UPDATE_EXISTING** over the current CELIKOM installation. No public release.

## Read first

1. `A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md` — current technical findings and execution order.
2. `A1-370-OWNER-REJECTED-A1-369-AUDIO-IDENTITY-PAUSE-NOTIFICATION-20261211.md` — original rejection, owner evidence and acceptance criteria.
3. `CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md` — mandatory safety and architecture rules.
4. `A1-378-HONOR50-OWNER-MANUAL-TEST-RU.txt` — one-track owner checklist.

Older A1 handoffs are historical records, not active task lists. Do not follow their stale next-step instructions.

## Current implementation

- **A1-377:** Suggest/Upload visibility follows the native eligibility state; selected MediaSession playback state reaches panel and shade; labels distinguish «Работает», «Пауза», «Отключено»; notification actions were shortened. This is source implementation, not HONOR 50 acceptance.
- **A1-378:** source reprepare requires exact publisher Track ID from the same successful setter lineage. Missing, pending and mismatched IDs fail closed. PeriodID, SLOT_B, source reference and owner-generation guards remain mandatory.
- **A1-375:** player dispatch audit remains **STATIC NO_GO**. Field `41732` and candidate `35B15A37FE64` are not proven to be the current player receiver.
- Exact audio switching remains unproven. Never turn a grant, dispatch event, UI state or static scan into an audible PASS.

## Verified CI and delivery state

- **x64 full private module compile:** PASS — run [48830407146](https://github.com/manufact-test/nomusic/actions/runs/48830407146), source `e2a4396a20598a80ef037b8529efad3f7bc43ccc`.
- **Native ARM13:** **NO_GO** — run [48830407155](https://github.com/manufact-test/nomusic/actions/runs/48830407155). Preserve this result; it is not an audio test and must never be relabeled PASS.
- **Owner export attempt:** run [48838230935](https://github.com/manufact-test/nomusic/actions/runs/48838230935) failed before compile/export because its workflow guard still expected the retired `prefetchRecentCreatorKeys` API. Later steps were skipped; artifact list was empty.
- **CI guard correction:** commit `669b05a346a032e043b776112b5620a9ea5118b7` updates the guard to the current exact-current creator replay API (`prefetchCurrentCreatorKey`). No Java/audio code changed in this commit.
- **Retry:** run [48840198393](https://github.com/manufact-test/nomusic/actions/runs/48840198393) was started by the guard-fix commit. Check its live conclusion and jobs; do not treat an in-progress run as PASS.
- **APK:** none has been produced or delivered yet.

The x64 PASS is applicable to the current code: the only changes from that code commit to the current branch are the owner-test documentation receipt and CI workflow guard correction. Neither changes Java/audio source.

## Next actions — continue, do not restart

1. Inspect run `48840198393`. Confirm the corrected response-side prefetch/wait and exact-current creator replay guard passes.
2. Use x64 compile PASS #48830407146 (it covers code HEAD `e2a4396a20598a80ef037b8529efad3f7bc43ccc`); confirm the remaining JVM/static/ARM13/export gates. Re-run x64 only if Java/audio code changes after that commit. Preserve ARM13 as NO_GO if it repeats.
3. If the explicit owner-approved manual-export exception is eligible, verify the generated artifact, package, signer, UPDATE_EXISTING mode, provenance and SHA256. No artifact means no APK delivery.
4. Deliver one private APK only, with the short Russian HONOR 50 checklist. No intermediate APKs.
5. Owner test one known approved track: Start → Stop → Start → Restore original; check version actions, Pause/Working/Disabled labels and one-line shade actions. Audible switching is accepted only after listening confirms it.

## Never change

- Frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
- Global `main`, server/backend, installer/lifecycle, account or owner signer.
- Package identity `pro.celikom.yandex.nativeclonelab`.
- Stop button color.
- PeriodID, SLOT_B, source and owner-generation guards.
- No uninstall, data clearing, account logout, or production release.
