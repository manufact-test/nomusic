# CELIKOM A1-405 — second owner diagnostic build-only trigger, 2026-12-14

- Source code and test commit: `acfd52ff05b8600def8164b6d07af8c64f403b56`.
- Test-only run: [#49347121017](https://github.com/manufact-test/nomusic/actions/runs/49347121017) SUCCESS.
- Target: one combined owner-signed HONOR 50 APK only, UPDATE_EXISTING, no public release, no store publication.
- The previous account/passport integration remains intact.
- This is a safe read-only second diagnostic pass, not an asserted fix for missing Publisher FileInfo. Existing identity, stale responses, permissions, frozen audio and startup paths must be unchanged.
- Runtime changes: revision-scoped `FILEINFO_IDENTITY_WAIT` timing, `OWNER_EXPORT_SNAPSHOT` user target marker when diagnostics are exported on the stalled track, low-value duplicate identity log suppression. No new timer, polling, endpoint, data source, track ID heuristics or direct song recording.
- Owner instruction: export diagnostic TXT **while Букер — Новогодний is playing and its status is still waiting**. This pins the failing revision in a privacy-safe diagnostic marker. Do not manually press controls that alter playback replacement.
- Prior TXT SHA-256: `1b16a25639ae08e44170a6f1570fc0dcd07833d6c762b3a74bc96036ab5e4038`; raw TXT is not in GitHub.
- Detailed analysis: `docs/android/A1-405-SECOND-HONOR50-OWNER-DIAGNOSIS-20261214.md`.

Build-only GitHub Actions workflow must verify persistent owner signer, package, source version, Android 13 Redroid startup, and upload exactly one APK, plus README and provenance. Status remains NOT ACCEPTED pending real HONOR 50 check.
