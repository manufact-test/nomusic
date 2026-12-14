# CELIKOM Android A1 — NEXT CHAT

**Единственный актуальный handoff / полное ДЗ:**
`docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md`

Следующему чату читать только этот документ. В нём собраны обе задачи A1-405, три сохранённых исследования, обновлённый статус runtime, точные CI результаты, следующий source pass, тесты, условия сборки и готовое первое сообщение.

- Repo: `manufact-test/nomusic`
- Branch: `experiment/android-a1-405-combined-owner-honor50-20261214`
- Runtime/source checkpoint: `c27dda9e748a18367239f4b87671072a18d00f2d`.
- Документационные handoff updates после этого checkpoint: `8c4e827e`, `30c14723`; текущие документы — docs-only, runtime source checkpoint не менялся.
- Lifecycle fix уже внесён; test-only regression run #49383298703 SUCCESS. На HONOR 50 новая версия ещё не проверена.
- Publisher Track ID proof остаётся NOT PROVEN. Последний static audit #49384712084 SUCCESS нашёл depth-3 MEDIA_ITEM candidate, но требует same-object join с выбранным source/PeriodID и MediaSession metadata revision.
- Новая combined APK после lifecycle changes НЕ собиралась. A1-405: **NOT ACCEPTED**.
- Две исходные ветки уже объединены. Не создавать ветку и не выполнять merge.
- Сохранить Account / Passport P0, frozen audio baseline, package и owner signer.
- Собирать ровно одну combined owner-signed APK только после обоих исправлений и полного PASS; UPDATE_EXISTING only.

Три исследования сохранены:
1. `A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md`
2. `A1-405-ORIGINAL-FILEINFO-PREFETCH-PROVENANCE-AUDIT-20261214.md`
3. `A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md`

Старые first-message/current-state документы — история, не стартовые инструкции. Не заставлять новый чат читать их все подряд. Raw owner TXT не коммитить.
