# CELIKOM Windows — handoff (29 Nov 2026)

- Repo `manufact-test/nomusic`; public/owner-installed **0.24.69 / sequence 16**.
- Working PR branch `fix/windows-02470-exit-staged-update-vpn-next`: proposed owner-only **0.24.70 / sequence 17**; do not promote to Floki without explicit owner acceptance. Procedure: `docs/windows/RELEASE-CYCLE.md`. Main is not a public release.
- The owner confirmed **actual OTA 0.24.68→0.24.69**, but saw startup lag, an unexpected exit/relaunch showing 68, and 69 only after manually restarting. **OTA UX and rollback health not accepted.**
- W54 owner diagnostics (2026-11-29 16:43:51 UTC): installed 69; signed rollback journal **InstallerStarted**, not Healthy, previous 68/15→69/16, attempts=0. At 16:38:02 `SUPERVISOR_PAYLOAD_PROCESS_FAILED`, `SUPERVISOR_BRIDGE_FAILED`, `SUPERVISOR_NATIVE_FAILED`, session OK; 16:38:12 `STABLE_ROLLBACK_BOOTSTRAP_UNAVAILABLE`. **Old transaction must not be deleted, reseeded or certified without health evidence.** Its later state remains unknown until fresh device diagnostics.

## Changes staged for CI / owner check

1. **Background updates:** signed setup uses `/NOCLOSEAPPLICATIONS` rather than forced closure. Rollback setup also avoids forced close. Startup background manifest/LKG work is delayed 2 minutes and duplicate bootstrap removed. Supervisor avoids repeated hash I/O before target process exists, rehashes signed files after process appears, and records the exact failed witness (process, file hashes, PE). Unresolved rollback journal now has a distinct diagnostic code; no anti-downgrade bypass.
2. **X → tray:** `CloseReason.UserClosing` hides GUI, keeps playback bridge/session/notify icon; tray **Выход** is real disposal/exit. OS and updater shutdown aren't hidden. Next safe fresh launch may apply already verified pending installer **only while Yandex isn't running**; X itself never installs. Existing tray restore/second-instance activation kept.
3. **VPN + Next:** existing 69 route/source/queue behavior deliberately untouched: repo contains only version-pinned `reloadEntity("QUALITY_CHANGE")` (preserves paused status), **no verified Yandex playback-resume API or reliable manual-pause intent signal**. An unverified Play/toggle would risk autoplay and breaking stable playback. Do not retry the four earlier unsafe approaches; only attempt if both vendor API and explicit Next-vs-manual-pause proof become available.

## Release and verification gates

- Run Generic CI and Windows integration CI on PR, merge only on success. Post-merge owner signed package build (version 70/sequence17) is **owner-only**. Do not alter customer-stable record or publish automatically.
- The **actual 69→70 OTA remains untested** until owner explicitly approves promotion of exact signed bytes. **Never install EXE manually to claim OTA success.** Test X/reopen/tray Exit, Windows login, uninterrupted playback under VPN, new version/sequence and terminal journal `Healthy` with fresh device diagnostics.
- The historical 69 journal still being `InstallerStarted` may block a new OTA. Record its *current* phase, deadline and separate Supervisor failures before deciding remediation; no automated downgrade or fabricated health.
