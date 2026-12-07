**A1-285:** повторное разрешение на приватную диагностическую APK не требуется. Только JVM + native Android 13 ARM64/ARMv7 + прежняя owner-подпись + UPDATE_EXISTING, неопубликованный приватный DRAFT. Никогда не удалять данные и не публиковать.

# CELIKOM Android A1 BETA102 — какую source реально получает renderer ПОСЛЕ ALT

## BETA101, телефон HONOR 50
Приватный TXT владельца: `CELIKOM-A1-Diagnostics-1796647487123.txt` (не загружать в Git). Звучит оригинал, подмены нет.
- ALT_OPEN=ONE, ALT_READ=29 379, ALT_CLOSE=ONE, ошибок ALT нет.
- B99: 15/15 NO_CURRENT_SLOT; B100: 15/15 OWNER_ALT_DATASOURCE_SAME; **B101: 15/15 OWNER_STREAMS_EMPTY** — на момент чтения альтернативных байтов ни один SampleStream у точного owner SLOT_B не назначен. S08 MISSING, SOURCE_FIRST NOT_CONNECTED.
- После ALT_CLOSE оригинальный setter успешно меняет Source reference при **тех же Track/Album**; B101 NEXT_SETTER_SOURCE_OTHER=ONE и COMMITTED=ONE, OLD_SLOT_UNAVAILABLE=ONE.
Это аргумент в пользу открытия ALT в предварительной фазе, но **не доказывает**, какой source реально звучит.

## Что добавлено BETA102
**Никаких новых хуков и никаких маршрутизационных изменений.** После старого подтверждённого B100 same-ALT и успешного следующего оригинального setter для *тех же* Track/Album, но другого source, существующие attach и original started/non-EOS renderer-read callbacks только классифицируют exact current source через Java ==: `B102_FOLLOWUP_ATTACH_NEXT_SOURCE / OLD_ALT_SOURCE / OTHER_SOURCE / UNAVAILABLE`, `B102_FOLLOWUP_STARTED_NON_EOS_NEXT_SOURCE / OLD_ALT_SOURCE / OTHER_SOURCE / UNAVAILABLE`. Требуются exact owner engine, current PeriodID, holder stream membership и стабильные ссылки; Next/replay инвалидация. Эта диагностика НЕ меняет звук и не утверждает услышанный ALT.

**Exact code HEAD for BETA102:** `f8b43fce57ef809fe89a94255d8c28ae66ee7560`. Этот коммит с маркером CI запускает только приватную DRAFT-поставку; фактическая APK создаётся лишь после успешного нативного ARM13, неизменной подписи и проверок. Публикация запрещена.

## Инструкция владельцу
Установить поверх BETA101 с сохранением данных и прежним сертификатом. Открыть «Как в 2010-м» с 0:00, без перемотки/Next, послушать 20–30 секунд, отправить полный новый TXT и указать, какая песня звучала. Искать B102 группы вместе с B101_EMPTY, B99_NO_CURRENT_SLOT, S08 и SOURCE_FIRST. Контроль #120/HOST0, SOURCE_FIRST_BATCH_READ_ONLY=true, один оригинальный player, без public/Chrome/Windows/main/backend изменений.

Ожидаемая APK после полного PASS: `CELIKOM-A1-BETA102-HOST0-Y2025-HONOR50-20261207.apk`.
