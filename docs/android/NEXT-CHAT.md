# CELIKOM Android A1 — NEXT CHAT

**Единственный актуальный handoff / полное ДЗ:**
docs/android/A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md

**Supporting документы:**
- docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md
- docs/android/A1-405-IMPLEMENTATION-CHECKPOINT-20261215.md
- docs/android/A1-405-RECOVERY-24025559-ROLLBACK-STATUS-ONLY-20261216.md
- docs/android/A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md

- Repo: manufact-test/nomusic
- Branch: experiment/android-a1-405-combined-owner-honor50-20261214
- Last non-documentation source commit: a7b0fcac690fa427666ff9b01c20a82f75c87082. Subsequent commits for this handoff are documentation-only; verify live branch HEAD before starting.
- Last owner APK: 24025559, source a7b0fcac690fa427666ff9b01c20a82f75c87082, artifact 17042794846, SHA256 5b2a2225b84c02c0a8573e4862de08a6c836068ee4ad47de8b2271925b358a33.
- Owner result: status wording returned, but CELIKOM audio substitution is absent. AUDIO FAIL / NOT ACCEPTED.
- Frozen audio source baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261. Restore audio-critical behavior from this baseline with scoped changes; do NOT reset the entire branch.
- 24025557 is NOT a proven audio-good version. Seven DTO_PATCH events do not prove audible replacement. 24025559 extracted module contents match 24025557, but owner runtime still fails; see new handoff.
- Preserve status-only UI and completed Android Account / Passport P0 while restoring audio.
- Do not touch the archived BETA48 branch archive/android-a1-beta48-nav68-acoustic-positive-20261129; it only records an audible beep, not full-song replacement.
- Status-only work is paused until owner confirms actual audible substitution. Variant 3 is not authorized.
- No new branches, PRs, merges, whole-branch rollback, interim APKs, uninstall, data clear, account changes, or original Yandex app/XAPK changes.
- The owner uses one HONOR 50. Only one recovery APK after scoped source restoration and full gates; UPDATE_EXISTING only, same package/signer, versionCode above 24025559.
- Raw owner TXT files must never be committed.

Сначала прочитать новый audio-restore handoff целиком и выполнять его по этапам. Не продолжать старые инструкции, запрещавшие любые audio changes: владелец теперь прямо поручил восстановить frozen audio baseline, но только scoped и с сохранением status/Account work.
