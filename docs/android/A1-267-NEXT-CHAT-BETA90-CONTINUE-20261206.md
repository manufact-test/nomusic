# CELIKOM Android A1 — первое сообщение для следующего чата (№267)

Продолжаем разработку **CELIKOM Android A1**. Это прямое продолжение предыдущего чата. **Не начинай с нуля и не меняй архитектуру. Продолжай работу с текущего состояния.**

**GitHub:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Последний подтверждённый кодовый HEAD:** `ac4440e6d14943336feccad68ba4d127045819d0` (после handoff-коммита сначала проверь актуальный HEAD).

## Обязательно прочитать
1. `docs/android/A1-267-NEXT-CHAT-BETA90-CONTINUE-20261206.md` — это сообщение и приоритеты следующего чата.
2. `docs/android/A1-266-BETA90-EXACT-CHILD-FACTORY-SOURCE-CHAIN-20261206.md` — подробный текущий checkpoint, изменения BETA90 и CI.
3. `docs/android/A1-265-BETA89-HONOR50-REAL-FAIL-CURRENT-SOURCE-FIRSTOPEN-20261206.md` — реальная диагностика BETA89 HONOR 50.
4. `docs/android/A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md` — утверждённый главный план. **Не менять.**
5. `docs/android/A1-255-PRE-ALT-OWNER-TRIAL-CHECKLIST-EXISTING-SOURCE-20261206.md` и `docs/android/A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md` — ранее закрытые решения и границы.

## Текущее состояние
BETA89 на HONOR 50 не подменила звук. Grant/decision были admitted, но ALT DataSource не armed/open/read. В реальном первом UC2 запросе зафиксирован **NONZERO position** и положительная длина. BETA90 добавляет точную проверку Child→Descriptor→outer Factory→nested Factory→DataSource и подробные причины отказа, но **не разрешает NONZERO position** и не доказывает logical media time zero.

Код BETA90 на контрольном HEAD `ac4440e6d14943336feccad68ba4d127045819d0`. BETA90 APK пока не экспортирована. На момент checkpoint JVM BETA90 прошёл; ARM13 и clone-alone differential ещё выполнялись; отдельный renderer observer workflow упал на устаревшем ожидании маркеров BETA88. В handoff-коммите статические ожидания синхронизируются с BETA90 — проверь актуальные CI run IDs и результаты, не полагайся на старые статусы.

## Что делать дальше
1. Сверить актуальный HEAD, прочитать фактические логи всех workflow после handoff-коммита и закрыть оставшиеся CI ошибки.
2. Проверить новую BETA90 цепочку и regression test: доказательство должно относиться к **одному и тому же** selected first-open candidate, а не собираться из разных callback/rolling-log событий.
3. Главный технический вопрос: почему original first UC2 приходит с NONZERO position и можно ли доказать logical media time zero из реальных publisher source/period metadata. Никаких догадок. Не разрешать ненулевой offset только потому, что owner MP3 целиком доступен.
4. Сохранять `wholeStartSpec` fail-closed, пока не доказана точная семантика смещения и безопасная карта полного CELIKOM-файла. Если доказательства нет — оставить отказ и зафиксировать конкретную причину.
5. Не собирать бессмысленную APK ради счётчиков. Только когда source/first-open gate имеет обоснованное решение и JVM + native ARM13 + persistent existing owner signer gates зелёные — подготовить приватную owner-only сборку существующим подписантом. Экспорт — отдельный opt-in workflow, без новых подписей и без публичного релиза.
6. После получения реальной APK передать её владельцу для проверки на HONOR 50 и запросить свежий полный TXT. До этого использовать уже имеющуюся BETA89 диагностику и продолжать работу — **не ждать новой диагностики без готовой сборки**.

**Запрещено:** менять №204, менять архитектуру/#120/HOST0, искать новые подписи, ослаблять защиту для всех треков, снимать `SOURCE_FIRST_BATCH_READ_ONLY`, смешивать original и ALT внутри одного DataSource, объявлять подмену работающей без реального ALT open/read и слуховой проверки.

Работай последовательно до содержательного результата. Владелец просил не присылать промежуточные отчёты каждые несколько минут.
