# CELIKOM Android A1 — NEXT CHAT

**Единственный актуальный handoff / полное ДЗ:**
docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md

**Новая регрессия и её доказательства:**
docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md

- Repo: manufact-test/nomusic
- Branch: experiment/android-a1-405-combined-owner-honor50-20261214
- Live HEAD перед последним docs update: 2b0fd7bb49716991e4a8d3ee60b8f6b0c030be89; после docs commits получить новый live HEAD.
- Runtime/source commit, содержащий ошибочный ThreadLocal producer witness: 7b4d37a3a23fc06133042afe7b441? Проверить полный SHA через GitHub до изменения кода; не использовать сокращённую запись как ref.
- Последний test/contract checkpoint: fbe56332c0bd2ecb911c1c061336552b809be5f7.
- Owner build #49520320141 собран/подписан и прошёл Redroid startup, но owner runtime diagnostic показал регрессию. Не переиспользовать этот APK и не объявлять PASS.
- Новая диагностика: пять из пяти FileInfo requests без exact MediaItem frame; 38 NO_MATCH, 4 STRICT_JOIN_UNAVAILABLE, 36 STRICT_JOIN_STALE; десять response observations без exact Request link; Mode1 original route наблюдался восемь раз.
- Основные blockers: ThreadLocal producer frame не переживает async boundary; Call → Response hook не находит parseResponse method; Stage B defers current source proof.
- Задача следующего чата: исправить обе exact identity chains, восстановить распознавание My Wave и «Наших песен», доказать аудиоподмену, сохранить Account / Passport P0 и пройти полную регрессию.
- Никаких новых веток/merge, ослабления identity guards, time/title/queue heuristics, изменений frozen audio baseline или Account P0.
- Следующую единственную combined APK собирать только после source fix + full gates + нового явного owner approval; UPDATE_EXISTING only.
- Владелец использует один HONOR 50. Не просить второй телефон, не удалять CELIKOM, не очищать данные, не менять аккаунты.
- Raw owner TXT не коммитить.

Старые first-message/current-state документы — supporting history, а не стартовое задание. Следующему чату достаточно прочитать актуальный handoff и два supporting specs, затем продолжить source work.