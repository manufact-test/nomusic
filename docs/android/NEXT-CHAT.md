# CURRENT HANDOFF — CELIKOM Android A1 / A1-379

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Last verified branch HEAD before documentation cleanup:** `669b05a346a032e043b776112b5620a9ea5118b7` (A1-379 workflow-only CI correction). Recheck live HEAD before work.  
**Code HEAD used for APK:** `e2a4396a20598a80ef037b8529efad3f7bc43ccc`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Owner decision and goal

- A1-369 is **REJECTED**.
- The dark/neutral Stop button is the only accepted change. Do not recolor or redesign it.
- Start / Stop / Restore original are **not owner-confirmed as audible working**.
- One private, unpublished owner-test APK has now been created for HONOR 50. It is UPDATE_EXISTING only; it is not a product release.

## Read first

1. `A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md` — current technical findings, build receipt and execution order.
2. `A1-370-OWNER-REJECTED-A1-369-AUDIO-IDENTITY-PAUSE-NOTIFICATION-20261211.md` — original rejection, owner evidence and acceptance criteria.
3. `CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md` — mandatory safety and architecture rules.
4. `A1-378-HONOR50-OWNER-MANUAL-TEST-RU.txt` — one-track owner checklist packaged with the APK.

Older A1 handoffs are historical records, not active task lists. Do not follow their stale next-step instructions.

## Current implementation

- **A1-377:** Suggest/Upload visibility follows the native eligibility state; selected MediaSession playback state reaches panel and shade; labels distinguish «Работает», «Пауза», «Отключено»; notification actions were shortened. This is source implementation, not HONOR 50 acceptance.
- **A1-378:** source reprepare requires exact publisher Track ID from the same successful setter lineage. Missing, pending and mismatched IDs fail closed. PeriodID, SLOT_B, source reference and owner-generation guards remain mandatory.
- **A1-375:** player dispatch audit remains **STATIC NO_GO**. Field `41732` and candidate `35B15A37FE64` are not proven to be the current player receiver.
- Exact audio switching remains unproven. Never turn a grant, dispatch event, UI state, static scan or CI PASS into an audible PASS.

## Verified CI and owner APK

- **x64 full private module compile:** PASS — run [48830407146](https://github.com/manufact-test/nomusic/actions/runs/48830407146), source code HEAD `e2a4396a20598a80ef037b8529efad3f7bc43ccc`.
- **A1-379 retry:** PASS — run [48840198393](https://github.com/manufact-test/nomusic/actions/runs/48840198393). The corrected CI guard, target generation, DEX/source checks, ARM13 runtime step, packaging and draft-release verification all completed.
- **Native ARM13 result:** **NO_GO**, not PASS. The run recorded 25 observations, 0 resumed observations, no fatal and no main-exit record; the post-login entry screen was visible. FCK response hook remained `NOT_SEEN`, and the native runtime verdict remained `METRICA_READONLY_NATIVE_MAIN_NO_GO`.
- **Manual export:** explicitly owner-approved and eligible. `owner_manual_test_export=true`; `owner_phone_touched=false`. The exception preserves ARM13 NO_GO and does not claim audio success.
- **Draft release:** [CELIKOM A1-378 owner test for HONOR 50](https://github.com/manufact-test/nomusic/releases/tag/untagged-ff2726f288d27d0ddccb) — release ID `478635983`, `draft=true`, unpublished, `product_release=false`.
- **APK:** [Download CELIKOM-A1-378-STOP-START-PRESENCE-HONOR50-20261211.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-ff2726f288d27d0ddccb/CELIKOM-A1-378-STOP-START-PRESENCE-HONOR50-20261211.apk)
- **APK SHA256:** `792b05635f5f4cb4c552077176eec88f12daa1c856e1d3651f5b3e2782cfbed9`
- **Size:** 71,950,316 bytes. **Package:** `pro.celikom.yandex.nativeclonelab`.
- **Signer:** `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; verified equal to the installed certificate. **Install mode:** UPDATE_EXISTING only.
- `BUILD-PROVENANCE.json` and `SHA256SUMS.txt` are attached to the draft. The workflow verified source commit, expected asset set, sizes and SHA256 digests. Provenance explicitly says `acoustic_replacement_proven=false` and `product_release=false`.
- The release display title and APK are A1-378. Its generated tag retains a legacy `a1-369` prefix; this is a naming artifact only. The draft's `main` target is distribution metadata; no commit or merge was made to global `main`.

## Next actions — owner test, then continue

1. Install the linked APK over the existing CELIKOM on HONOR 50. Do not uninstall, clear data, log out or reset the account.
2. On one known track with an approved CELIKOM version, test Start → Stop → Start → Restore original. Listen to confirm which audio is actually playing after every action.
3. Check version presence and Suggest/Upload visibility; verify «Работает», «Пауза», «Отключено» and compact one-line notification actions.
4. Send the observed result, screenshots or the app diagnostic. Do not test the whole album again unless a specific failure requires it.
5. Only after owner evidence, decide whether code changes and another APK are necessary. Do not create another APK just to repeat CI.

## Unresolved technical items

- P0-A exact current Track ID through MediaSession → publisher setter → late resolver → Resolve → FileInfo/cache/grant → response patcher remains subject to real-device confirmation.
- The two Resolve flows were different exact Track IDs; the early APPROVED grant must never satisfy the current pinned ID that received NOT_FOUND.
- Same-source reprepare calls `supersedeSelection()` before the original setter; runtime must confirm the new source request uses the exact current ID and intended current Period/DataSource.
- A1-375 field `41732` / candidate `35B15A37FE64` remains STATIC NO_GO until an exact receiver is proven.
- ARM13 NO_GO stays NO_GO. The manual owner-test export is an exception, not a runtime PASS.

## Never change

- Frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
- Global `main`, server/backend, installer/lifecycle, account or owner signer.
- Package identity `pro.celikom.yandex.nativeclonelab`.
- Stop button color.
- PeriodID, SLOT_B, source and owner-generation guards.
- No uninstall, data clearing, account logout, or production release.
