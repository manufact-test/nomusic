**Актуальное правило A1-285:** приватные диагностические APK не требуют повторного формального разрешения. Экспорт — только после JVM + native Android 13 ARM64/ARMv7 + постоянной owner-подписи, `UPDATE_EXISTING`, приватный неопубликованный DRAFT. Не удалять данные и не публиковать.

# CELIKOM Android A1 BETA101 — HONOR 50: поток SLOT_B и смена оригинального source

## Почему BETA101
На HONOR 50 BETA100 **не подменила звук**: слышна оригинальная песня. Приватный TXT `CELIKOM-A1-Diagnostics-1796645649200.txt` остаётся у владельца, **не публиковать**. Сессия 1: S01–S07 SAME_SELECTION, S08 MISSING; ALT_OPEN=ONE, ALT_READ=29 379, ALT_CLOSE=ONE. Все 15 проб B99 показывают NO_CURRENT_SLOT, но B100 `OWNER_ALT_DATASOURCE_SAME` показывает, что в *тот момент* исходный Player engine SLOT_B ссылался на source с тем же Java DataSource. Это **не подтверждает** его подключение к renderer/декодеру. Позднее setter поменял объект source при той же ссылке Track/Album; причинная связь со слышимым оригиналом ещё не доказана.

## Что добавлено
BETA101 только наблюдает в уже существующих 15 точках B99/B100:
- `B101_ALT_OWNER_STREAMS_*`: содержит ли точный publisher holder SLOT_B хотя бы один не-null LR29 SampleStream в его подписанном поле массива, без новых рефлексивных полей/хуков;
- `B101_NEXT_SETTER_*`: после подтверждённого B100 same-ALT первого epoch сравнивает Track/Album и old/new source **по Java ==**, фиксирует current старого SLOT_B до следующего setter, отдельно факт попытки и успешного завершения;
- при Next/replay/superseding generation не наследует положительную метку. Все результаты — read-only, `S08`, `SOURCE_FIRST`, аудио и admission не переключают.

**BETA101 source commit:** `b8e0b5b1ac9792b148f7043be343a0094a53a50e`. Экспорт инициируется внутренним CI-триггером, а не новым запросом владельцу. APK существует только после успешных проверок native gate/подписи и фактической загрузки в неопубликованный DRAFT.

## На HONOR 50
1. Обновить поверх BETA100 (без uninstall/очистки данных) только APK, соответствующую источнику BETA101 и подписанную тем же сертификатом.
2. Запустить `«Как в 2010-м»` с 0:00, без seek, послушать первые 20–30 секунд.
3. Выгрузить полный новый TXT и сообщить, что звучало. Проверить `B101_ALT_OWNER_STREAMS_*`, `B101_NEXT_SETTER_*`, `B100_NO_SLOT_*`, `B99_ALT_READ_*`, `S08_RENDERER`, `SOURCE_FIRST`, исходный PeriodID и последовательность ALT_CLOSE/SETTER.

**Не меняется:** #120/HOST0, `SOURCE_FIRST_BATCH_READ_ONLY=true`, fail-closed current Track/Album/edition/Period/Child/Factory/DataSource, одно штатное приложение, прежний owner signer, `UPDATE_EXISTING`, никаких публичных релизов, Chrome-review, Windows/main/backend и приватных диагностик в Git.

Ожидаемая BETA101 APK (только после проверки CI/экспорта): `CELIKOM-A1-BETA101-HOST0-Y2025-HONOR50-20261207.apk`.
