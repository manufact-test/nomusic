# A1-463 — isolated Android 12 own-process cold-restart feasibility

Independent synthetic application (`pro.celikom.restartlab`) — **not** CELIKOM,
not Yandex Music, not owner signed. No privileged permissions/root, no vendor binaries,
no audio hooks, no account, no network in app and **no APK artifact upload**.

Test: user-visible MainActivity Start button -> own separate-process
TrampolineActivity is foreground -> verify same-UID exact main PID and persisted
one-shot token -> kill only that main PID -> launch the original Activity from
visible trampoline -> verify fresh MainActivity PID and marker stored across
process death. Fail-closed on missing identity/token/launch.

CI runs Android 12 API 31 emulator; success would establish **only** the Android
process/foreground-trampoline concept, not Yandex playback, FileInfo, queue
restoration, original credentials, or HONOR 50 behavior. Next gate is host
APK (manifest+own DEX) compatibility, then controlled actual FileInfo proof,
then owner acoustic acceptance. Do not copy this synthetic APK into production.
