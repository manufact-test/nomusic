# CELIKOM Android A1 — NEXT CHAT (current)

**Актуальная задача: A1-406, мобильный Android «Старт» / «Стоп»; убрать кнопку «Вернуть оригинал» с Android.**

1. **Готовое первое сообщение для следующего чата:** [A1-406-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md](A1-406-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md).
2. **Единственное действующее ТЗ на эту задачу:** [A1-406-MOBILE-START-STOP-IMPLEMENTATION-SPEC-20261217.md](A1-406-MOBILE-START-STOP-IMPLEMENTATION-SPEC-20261217.md).

**Репозиторий:** `manufact-test/nomusic`.  
**Рабочая ветка исключительно A1-406:** `experiment/android-a1-406-start-stop-owner-20261217`, создана от `5ea054478b7e5c360002f9853a290a8d5a584afd`; после создания на момент этого handoff изменены только документы. **Перед разработкой проверять live HEAD**.  
**Проверенная владельцем установленная APK:** `24025565`, signed [GitHub Actions #50040694419](https://github.com/manufact-test/nomusic/actions/runs/50040694419), package/signature/UPDATE_EXISTING preserved. Успешная ручная проверка воспроизведения и статусов, [диагностика](A1-405-24025565-HONOR50-OWNER-DIAGNOSTIC-20261217.md) не доказывает идеальную работу для каждой песни. **Не трогать базовый код, signer, аудиомеханизм или исходную ветку**.

**Точное решение владельца:** ручную кнопку «Вернуть оригинал» удалить **только с мобильного Android UI**; Chrome-расширение и automatic original fail-open оставить. Реализовать только «Старт» / «Стоп» как управление CELIKOM, не Yandex playback. Не использовать Stop→Yandex Player.stop() как якобы успешное выключение подмены. Не выдавать server-enabled за доказанно переключённое аудио. В отсутствие безопасного перехода текущего source — никаких принудительных reselect, не ломать играющую песню.

**Технические ориентиры без повторного расследования:**
- `NativeCelikomWebPanel.java`: mobile HTML+JS, command dispatch, `applySnapshot`.
- `ExitCallsiteWitness.java`: `openBrandedCelikomPanel` / commands 11500–11728, `autoStartOwnerIfSession`, `requestManualCurrentTrackStart`, `schedulePublisherStartVerification`, `dispatchExactOwnerPlayerStop`.
- `NativeOwnerControlPlane.java`: `start(Status)`, `stop()`, `whenCurrentTrackAudioReady`.
- `NativePublisherTransport.java`, `NativeRendererStreamEvidence.java`: strict active source/transport checks. Не удалять целиком при удалении одной кнопки.
- User-facing song IDs/canonical catalogue IDs и exact original source-bound Publisher Track ID — **разные по доказательству сущности**. В Start completion есть suspect проверка `attempt.pinned.id` вместо verified exact Publisher ID.
- CI A1-405 завязан на старую ветку. Для A1-406 обеспечить отдельные актуальные JVM/JS/Android compile gates. APK build only после CI; versionCode строго >24025565 и полный version gate audit до начала тяжёлой сборки.

**Никакой Android-code edit, APK, серверный deploy, доступы или side effects при подготовке этого handoff не выполнялись.**

### Архив предыдущей задачи A1-405 (только контекст, НЕ актуальное ТЗ)

- [Прежнее первое сообщение A1-405](A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md).
- [Прежний handoff A1-405](A1-405-NEXT-CHAT-HANDOFF-20261217.md).
- [История A1-405 и регрессий](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md).
- [Подтверждённая status-only работа 24025565](A1-405-24025564-READONLY-CAUSE-AND-SAFETY-BOUNDARY-20261217.md).
