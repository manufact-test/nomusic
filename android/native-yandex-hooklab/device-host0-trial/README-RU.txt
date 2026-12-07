**A1-285:** повторное разрешение на приватную диагностическую APK не требуется. Только JVM + native Android 13 ARM64/ARMv7 + прежняя owner-подпись + UPDATE_EXISTING, неопубликованный приватный DRAFT. Никогда не удалять данные и не публиковать.

# CELIKOM Android A1 BETA103 — что происходит после подтверждённого attach NEXT_SOURCE

## BETA102, HONOR 50
Владелец услышал оригинал; целевой ALT не звучал. Приватный TXT: `CELIKOM-A1-Diagnostics-1796649236631.txt` (не загружать в Git). ALT_OPEN=ONE, ALT_READ=29 379, ALT_CLOSE=ONE. B99 NO_CURRENT_SLOT, B100 SAME_ALT, B101 OWNER_STREAMS_EMPTY при ALT-чтении. B101 подтверждает другой original source у того же Track/Album при следующем успешном setter.
**Новая находка:** B102 `FOLLOWUP_ATTACH_NEXT_SOURCE=ONE`, но `FOLLOWUP_STARTED_NON_EOS_*=NONE` во всех четырёх категориях; `S08_RENDERER=MISSING`, `SOURCE_FIRST=NOT_CONNECTED`. После смены source оригинальный renderer уже видит новый source при attach. Неизвестно, получил ли он exact stream в STARTED/non-EOS или это другой renderer/epoch, buffering или отсутствие callback.

## BETA103 — только read-only
После **именно такого** B102 exact `NEXT_SOURCE` attach, сохраняются слабые Java-ссылки на renderer, stream, engine, holder. Уже существующий type/state/read callback даёт ограниченный максимум 64 наблюдения: `B103_POST_SETTER_AUDIO_CALLBACKS`, `B103_POST_SETTER_OTHER_RENDERER`, `B103_NEXT_EXACT_STREAM_CALLBACKS`, `B103_NEXT_NOT_STARTED`, `B103_NEXT_STARTED_NO_SAMPLE`, `B103_NEXT_STARTED_EOS_UNKNOWN`, `B103_NEXT_STARTED_EOS_TRUE`, `B103_NEXT_STARTED_NON_EOS`, `B103_NEXT_CURRENT_SLOT` или `B103_NEXT_SLOT_OR_PERIOD_OTHER/UNAVAILABLE`, плюс detach/reattach/supersede до STARTED. Точные Java-ссылки, generation и current PeriodID; ноль при отсутствии наблюдений — не доказательство звука. **Никаких новых хуков, изменений admission, PCM, маршрута или разрешения SOURCE_FIRST.**

**BETA103 source commit:** `872747226176c4ce366545dc3809ff3d9a80da84`. Экспорт инициируется существующим закрытым CI; APK создаётся только после повторного native Android13 ARM64/ARMv7 gate, проверки прежнего owner-подписанта, UPDATE_EXISTING и фиксации в неопубликованном DRAFT. Релиз не публиковать.

## На HONOR 50
Установить поверх BETA102 (без uninstall/очистки данных) только подписанную тем же сертификатом APK. Запустить «Как в 2010-м» с 0:00 без seek/Next, послушать первые 20–30 секунд, выгрузить новый приватный TXT и сообщить, какой трек слышен. Сопоставить B103 с B102/B101/B100/B99, S08 и SOURCE_FIRST. #120/HOST0, SOURCE_FIRST_BATCH_READ_ONLY=true, неизменная архитектура, Windows/main не трогать.

Ожидаемая APK только после CI PASS: `CELIKOM-A1-BETA103-HOST0-Y2025-HONOR50-20261207.apk`.
