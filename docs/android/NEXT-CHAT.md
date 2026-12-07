# CELIKOM Android A1 — BETA104 all source gates PASS; private export requested (2026-12-07)

**Read first:** docs/android/A1-290-BETA103-HONOR50-NOTSTARTED-BETA104-PRESTART-READ-GATE-20261207.md, A1-289, A1-288, A1-287, A1-285, A1-204.

BETA103 HONOR 50 owner heard original, not ALT. Its ALT DataSource opened and returned 29,379 positive reads, but B101 showed owner streams empty during those reads. B102 confirmed a later NEXT_SOURCE attach. B103 confirmed only NOT_STARTED reads on the exact new renderer+stream; no STARTED non-EOS evidence, S08 MISSING, SOURCE_FIRST NOT_CONNECTED. Global AAC/STARTED observations are not evidence that the exact NEXT_SOURCE reached the audible renderer.

BETA104 is a bounded read-only extension: on the existing callback, only exact NEXT_SOURCE renderer+stream while not STARTED; classify state 0/1/other, -3/-5/-4 and EOS, revalidate original owner Player, live SLOT_B, exact PeriodID/stream membership and original period Source reference NEXT/OLD/OTHER. No new hook, no admission or routing change, no PCM/AudioTrack path. Keep #120/HOST0 and SOURCE_FIRST_BATCH_READ_ONLY=true.

**BETA104 gates:** JVM run #47834258519 PASS; Android #170 compile #47834258581 PASS; Native Android 13 ARM64/ARMv7 #47834258591 PASS (including persistent owner signer check); clone-alone differential #47834258544 PASS. Source commit d8ef9f8ffa56113de05a13844801cc75a2188bc1; workflow/docs commit bd6b209f204c1d7b43f4b85cd4bc6062a368fe2a.

Private owner-only DRAFT export is now being requested through the existing [export-beta-audio] workflow trigger, under A1-285. Do not claim an APK/release URL until the DRAFT assets, SHA-256 and provenance are fetched and verified. Do not publish the DRAFT. No acoustic replacement is proven; next step after verified private APK is owner HONOR 50 test and private diagnostic TXT.

No Windows/main/backend changes, no uninstall or user-data wipe, no public release. Keep private phone TXT out of GitHub.
