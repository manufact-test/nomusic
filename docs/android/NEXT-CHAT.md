# CELIKOM Android A1 — BETA108 same Child-call proof under CI (2026-12-07)

## NEW BETA108 CHECKPOINT

- Read `docs/android/A1-293-BETA107-HONOR50-BETA108-SAME-CHILD-CALL-PROOF-20261207.md` first. The user's HONOR 50 BETA107 diagnostic was received: **acoustic FAIL**; `CHILD_MEDIAITEM_IDENTITY_MISSING` / `MODE0_BIRTH_MEDIAITEM_NOT_PINNED` persist, `S08_RENDERER=MISSING`, `SOURCE_FIRST=NOT_CONNECTED`. Keep the private TXT outside Git.
- BETA108 retains an exact `OriginalChildCallProof` **only across the same signed original Child callback** (including its unchanged `chain.proceed()`), checking exact item/descriptor/wrapper/Track/Album/source and current successful setter generation on return. No new hooks, no source admission/PCM/AudioTrack change and no latest-item fallback. `SOURCE_FIRST_BATCH_READ_ONLY=true`.
- Current source, synthetic Java regression and build-marker alignment: at least commit `9607c8ca3a5b719932c9779ce7078a129373ca0f`. Renderer Java/JVM regression run #47875562127 **SUCCESS**; main JVM #47875562192 contract job **SUCCESS**; native ARM13 and Android #170 compile gates were still in progress at the time of this note.
- No BETA108 signed owner APK was verified or delivered at the time of this checkpoint. The future asset name is `CELIKOM-A1-BETA108-HOST0-Y2025-HONOR50-20261207.apk`. Perform the existing A1-285 `[export-beta-audio]` gated owner-only DRAFT export **only if** JVM/native/owner signer are PASS, then verify actual release asset, SHA-256, source commit and DRAFT status before giving the owner a link.
- Do not claim audible ALT from source tests. Preserve branch, #120/HOST0, signed owner UPDATE_EXISTING, original Yandex Player, and existing defenses. No Windows/main/payment/Chrome Store/public release changes.

---

# CELIKOM Android A1 — BETA107 private APK delivered; await HONOR 50 diagnostic (2026-12-07)

## VERIFIED BETA107 PRIVATE OWNER APK — 2026-12-07

- Exact source/CI HEAD: `5de6aca7706fe5a1f349d28a1a4f0deb888c011a`.
- Main workflow [#47865653291](https://github.com/manufact-test/nomusic/actions/runs/47865653291), attempt 1: `completed/success`. JVM contract job PASS; native Android 13 ARM gate PASS; approved owner signing and private artifact delivery checked by gate. Separate JVM [#47864618829](https://github.com/manufact-test/nomusic/actions/runs/47864618829) PASS and Android #170 compile [#47864890480](https://github.com/manufact-test/nomusic/actions/runs/47864890480) PASS.
- Verified private unpublished GitHub DRAFT release ID `472590367`, `draft=true`, `published_at=null`: https://github.com/manufact-test/nomusic/releases/tag/untagged-e8b36413bdb4ced11295
- Exact APK asset: https://github.com/manufact-test/nomusic/releases/download/untagged-e8b36413bdb4ced11295/CELIKOM-A1-BETA107-HOST0-Y2025-HONOR50-20261207.apk
- APK size: `71811052` bytes; release asset SHA-256: `0198e7fe6bebfbb180775e9a783eb9229f65cfa39cff3af940216073ee1cc8d8`.
- Four DRAFT assets verified: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt. No public release.
- Install **UPDATE_EXISTING** over BETA106 on HONOR 50: do not uninstall or clear app data. Play the exact target track; send a new *private* diagnostic TXT and listening result. Do not upload phone TXT to GitHub.
- CI/ARM success validates build/run only. **Acoustic replacement remains unproven**; existing safety/admission guards and `SOURCE_FIRST_BATCH_READ_ONLY=true` must remain.

## Mandatory context

1. `docs/android/A1-292-BETA106-HONOR50-BETA107-ACTIVE-NESTED-COROUTINE-IDENTITY-20261207.md`
2. `docs/android/A1-291-BETA104-FAILURE-BETA105-MODE1-CURRENT-SOURCE-20261207.md`
3. `docs/android/A1-285-CONTINUOUS-PRIVATE-APK-EXPORT-NO-REPEATED-PERMISSION-20261207.md`
4. `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`

Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. No changes to Windows, main, payment or Chrome Store. No more test builds until this BETA107 phone TXT is analyzed. Preserve same signer, #120/HOST0 and original source architecture.

## Historical handoff from BETA105

## Why BETA105 exists

BETA104 still did not produce audible replacement on HONOR 50. Its diagnostic showed 29,379 positive ALT reads, empty owner streams during those reads, a later NEXT_SOURCE attach, but only NOT_STARTED exact NEXT_SOURCE callbacks (state 1 / pre-start -3); no STARTED non-EOS proof. `S08_RENDERER=MISSING`; `SOURCE_FIRST=NOT_CONNECTED`.

BETA105 makes two bounded read-only changes:
- Keeps the exact first-open descriptor pinned for the pending/committed DataSource lifetime, releasing it only on that exact source's close/failure or descriptor rebind.
- Retains bounded weak identity history for original MODE1 return objects, including non-Of6, and compares the active current-period Source against those returns by object identity at the existing strict current PeriodID / SLOT_B renderer read. It emits only finite relation enums.

No new hooks, no source routing/admission changes, no codec changes, no PCM/AudioTrack path. Preserve Y2025 #120/HOST0, штатный Яндекс-плеер, existing guards and `SOURCE_FIRST_BATCH_READ_ONLY=true`.

## What to do now — WAIT

**Do not change anything until the owner sends the new BETA105 HONOR 50 diagnostic TXT.**

No code edits, no BETA106, no builds, no commits, no documentation changes, no architecture redesign. Do not ask for another formal permission for a private diagnostic APK. Do not publish the DRAFT or make any public release.

When the TXT arrives:
1. Read the complete file privately; never commit/upload it to GitHub.
2. Analyze `B105_*` together with `B104_*`, `B103_*`, `B102_*`, `B101_*`, `B100_*`, `B99_*`, `S08_RENDERER` and `SOURCE_FIRST`.
3. Inspect the MODE1 identity relation buckets and exact descriptor-lifetime evidence alongside the owner's listening result (original vs ALT).
4. Only then choose the next narrow step. Preserve the existing architecture and guards; do not infer audible replacement from CI/native counters.

No Windows, `main`, backend, or public-release work. Continue directly from this checkpoint; do not restart the project.


> **CURRENT STATUS — 2026-12-07 / BETA107:** BETA106 HONOR50 diagnostic was received and analyzed. It showed `EXACT_SUCCESSFUL_SETTER_ALBUM` before the original Child returned, then `CHILD_MEDIAITEM_IDENTITY_MISSING` at Mode0 birth; live Renderer still did not prove the alternate source. BETA107 is a narrow read-only fix: exact child identity lookup now searches all currently-active nested coroutine resume frames, while requiring a valid top frame, exact same source, and one unique tuple. Duplicate or cross-source identities remain rejected. New JVM regressions cover unique outer-frame lookup and duplicate active captures. BETA107 CI and private owner APK export succeeded; phone-side audible replacement is still not proven. Keep #120/HOST0 and the approved roadmap unchanged.

