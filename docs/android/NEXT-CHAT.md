# CELIKOM Android A1 — BETA104 delivered privately; wait for HONOR 50 diagnostic (2026-12-07)

**Read first:** docs/android/A1-290-BETA103-HONOR50-NOTSTARTED-BETA104-PRESTART-READ-GATE-20261207.md, A1-289, A1-288, A1-287, A1-285, A1-204.

BETA103 HONOR 50 owner heard original, not ALT. Its ALT DataSource opened and returned 29,379 positive reads, but B101 showed owner streams empty during those reads. B102 confirmed a later NEXT_SOURCE attach. B103 confirmed only NOT_STARTED reads on the exact new renderer+stream; no STARTED non-EOS evidence, S08 MISSING, SOURCE_FIRST NOT_CONNECTED. Global AAC/STARTED observations are not evidence that the exact NEXT_SOURCE reached the audible renderer.

BETA104 is a bounded read-only extension: on the existing callback, only exact NEXT_SOURCE renderer+stream while not STARTED; classify state 0/1/other, -3/-5/-4 and EOS, revalidate original owner Player, live SLOT_B, exact PeriodID/stream membership and original period Source reference NEXT/OLD/OTHER. No new hook, no admission or routing change, no PCM/AudioTrack path. Keep #120/HOST0 and SOURCE_FIRST_BATCH_READ_ONLY=true.

**BETA104 checks:** JVM #47834258519 PASS; Android #170 compile #47834258581 PASS; Native Android 13 ARM64/ARMv7 #47834258591 PASS; clone-alone differential #47834258544 PASS; persistent owner signer verified. Private export workflow #47837038840 SUCCESS.

**Owner APK (private, unpublished DRAFT):**
- [Download BETA104 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-f98bf2706a01e0e871a6/CELIKOM-A1-BETA104-HOST0-Y2025-HONOR50-20261207.apk)
- [Open private DRAFT release](https://github.com/manufact-test/nomusic/releases/tag/untagged-f98bf2706a01e0e871a6) — release ID `472397879`
- SHA-256: `4fa4616478ba075522bd674ee089ed85f60ab3c120bcaf997cda7a8e3335d45a`
- Size: 71,811,052 bytes
- Install mode: UPDATE_EXISTING over BETA103; do not uninstall or clear app data.

**Important:** native verdict is METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO. This is a diagnostic build; audible replacement is not proven. Next: install on HONOR 50 as an update, test Yandex Music with the usual track, then send the new private diagnostic TXT. Keep the TXT out of GitHub. Analyze B104 together with B103/B102/B101/B100/B99, S08_RENDERER and SOURCE_FIRST. Do not start BETA105 or modify architecture before that TXT.

No Windows/main/backend changes, no public release. Keep private phone TXT out of GitHub.
