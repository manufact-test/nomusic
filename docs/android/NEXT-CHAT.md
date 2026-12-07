# CELIKOM Android A1 — current next-chat handoff

LATEST: `docs/android/A1-278-BETA94-OWNER-FAIL-BETA95-CURRENT-PERIOD-AND-OPEN-OUTCOME-20261207.md`.

BETA94 owner test on HONOR 50: no ALT. Target S01-S08 SAME_SELECTION and exact Factory/Descriptor/DataSource first-open, but `CURRENT_SOURCE_NOT_ATTESTED` prevents arming. BETA94 `ORIGINAL_OPEN_THROWN` was marked prematurely and is not reliable. See A1-278 with exact TXT evidence.

BETA95 source-only patch: real original open outcome (not attempt), plus current publisher PeriodID and MediaItem first-open status in exact target source-batch. No relaxation, no new architecture, `SOURCE_FIRST_BATCH_READ_ONLY=true`. Source branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; check live HEAD and CI.

The BETA94 private DRAFT exists and was already delivered; its one-off export approval cannot be reused for BETA95. Do not create another APK/DRAFT without explicit authorization. Preserve persistent owner signer, UPDATE_EXISTING, plan A1-204, original #120/HOST0. Check JVM/ARM13 source CI and fix failures narrowly, then wait for a separately authorized BETA95 owner test. Do not publish.
