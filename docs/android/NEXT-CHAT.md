# CELIKOM Android A1 — актуальное продолжение BETA100 (2026-12-07)

**Никаких новых вопросов о разрешении на тестовую APK.** Владелец отменил процедуру повторных разрешений. Прочитать `docs/android/A1-285-CONTINUOUS-PRIVATE-APK-EXPORT-NO-REPEATED-PERMISSION-20261207.md` и `A1-284-BETA99-HONOR50-NO-RENDERER-SLOT-BETA100-READONLY-20261207.md`, затем A1-283, A1-204. Старые положения «спросить разрешение на каждый DRAFT» устарели и не действуют.

Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. BETA99 HONOR50: 29,379 положительных ALT-reads, но S08=MISSING и SOURCE_FIRST=NOT_CONNECTED; все 15 B99 ALT-read снимков вернули NO_CURRENT_SLOT. Само акустическое воспроизведение ALT не подтверждено.

BETA100 добавляет исключительно readonly `B100_NO_SLOT_*` в `NativeRendererStreamEvidence` на том же positive ALT-read callback. Ни S08, ни decoder/PCM не повышаются по этим counters. Code SHA `c52899c650c30879dc29c810fccd42b66907c886`; консистентные CI markers `1f529f97ec57a8af9459459f70d63c7060713c9e`.

GitHub Actions #47809645827 attempts 1–3 **FAILED**: изолированный guest Android 13 exited before boot с кодом 129, без issuer APK и без DRAFT. Отдельные повторные согласования отменены владельцем. CI boot script обновлён в `89522c2b` (3 чистых попытки и диагностика) и `05ca1d20` (обязательное создание/проверка binderfs устройств), без смягчения gates. **Проверить окончательное заключение/подпись/UPDATE_EXISTING/asset; новую ссылку не выдумывать.** При очередном нестабильном boot CI — чинить/retry, не отключать ARM13 проверку, не просить владельца о новой «разрешаю». Использовать независимый ARM13 no-suppression gate перед владельческим APK.

После успешного DRAFT: дать проверенную прямую ссылку, установка поверх BETA99 без удаления данных, «Как в 2010-м» с 0:00, прослушать 20–30 секунд, получить TXT и сравнить B100_NO_SLOT, B99_ALT_READ, S08, SOURCE_FIRST, AUDIO_OPEN/READ и реальный renderer. Никаких обещаний работоспособности до акустического результата.

Нельзя публиковать публично, отправлять в Chrome Web Store, менять репозиторий на private или трогать Windows без отдельного поручения. Рабочий план и архитектуру не менять.

**Текущий следующий экспорт:** смотри Actions workflow `CELIKOM A1 BETA100 HOST0 owner SLOT_B at positive ALT reads readonly trial` на самой новой source-ветке с commit message `[export-beta-audio]`. Отправлен автономно по A1-285; проверить результат, DRAFT ID, подпись, инкрементальные SHA-256 и ссылку перед установкой. Не путать успешный JVM/Android compile с реально слышимой ALT.
