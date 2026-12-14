# CELIKOM Android A1 — NEXT CHAT

**Единственный актуальный handoff / полное ТЗ:**
`docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md`

Следующему чату читать только этот документ. В нём собраны обе задачи A1-405, три сохранённых исследования, точные findings по lifecycle, пошаговая реализация, тесты, сборка и текст первого сообщения.

- Repo: `manufact-test/nomusic`
- Branch: `experiment/android-a1-405-combined-owner-honor50-20261214`
- Базовый code checkpoint до документационной консолидации: `e1fa547f5f5a7753f43ea1595eb752ea19c91061`. После него добавлены только docs-only commits; runtime Java/audio/account не менялись.
- Перед любым кодовым изменением получить live HEAD заново.
- Status: **NOT ACCEPTED**. Нового runtime fix и новой APK в этом handoff нет.
- Две ветки уже объединены. Не создавать ветку и не выполнять merge.
- Сохранить Account / Passport P0, frozen audio baseline и owner signer.
- Собирать ровно одну combined owner-signed APK только после обоих исправлений и полного PASS; UPDATE_EXISTING only.

Исследования сохранены:
1. `A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md`
2. `A1-405-ORIGINAL-FILEINFO-PREFETCH-PROVENANCE-AUDIT-20261214.md`
3. `A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md`

Старые first-message/current-state документы — история, не стартовые инструкции. Не заставлять новый чат читать их все подряд. Raw owner TXT не коммитить.
