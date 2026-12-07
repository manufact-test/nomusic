# CELIKOM Android A1 BETA104 — точный NEXT_SOURCE pre-STARTED read-only census

BETA103 на HONOR 50: владелец слышит оригинал. 29 379 положительных ALT-чтений, B101 owner streams EMPTY при этих чтениях; B102 подтвердил attach NEXT_SOURCE. B103: exact NEXT_SOURCE renderer+SampleStream получает FEW callback, но все NOT_STARTED; STARTED non-EOS не доказан, S08 MISSING и SOURCE_FIRST NOT_CONNECTED.

## BETA104 — только read-only
На уже существующем callback, без новых hooks, только для exact B103 NEXT_SOURCE renderer+stream после следующего setter считаем состояния 0/1/other, -3/-5/-4 и EOS; в not-STARTED повторно проверяем owner Player source, SLOT_B, exact PeriodID и ссылку оригинального period source на NEXT/OLD/OTHER. Бюджет 64 callback; при Next/новом setter epoch инвалидируется.

Не менять #120/HOST0, SOURCE_FIRST_BATCH_READ_ONLY=true, оригинальные admission/fallback/data bytes, AudioTrack/PCM, owner signer. Никаких S08/audio утверждений без HONOR 50.

JVM #47834258519, Android #170 compile #47834258581, Native Android 13 ARM64/ARMv7 #47834258591 и clone-alone #47834258544 — PASS; постоянная owner-подпись проверена. Запущен штатный внутренний приватный экспорт в неопубликованный owner-only DRAFT. UPDATE_EXISTING поверх BETA103 без удаления приложения или данных. Публичный релиз запрещён. APK и SHA-256 публиковать владельцу только после проверки готового DRAFT.

Ожидаемая APK после полного CI: CELIKOM-A1-BETA104-HOST0-Y2025-HONOR50-20261207.apk.

## Готовая приватная сборка BETA104

**APK:** https://github.com/manufact-test/nomusic/releases/download/untagged-f98bf2706a01e0e871a6/CELIKOM-A1-BETA104-HOST0-Y2025-HONOR50-20261207.apk

**SHA-256:** `4fa4616478ba075522bd674ee089ed85f60ab3c120bcaf997cda7a8e3335d45a`

**Размер:** 71,811,052 байт. Установка только обновлением поверх BETA103 (UPDATE_EXISTING), приложение не удалять и данные не очищать.

**DRAFT release ID:** `472397879` — https://github.com/manufact-test/nomusic/releases/tag/untagged-f98bf2706a01e0e871a6

Все CI и постоянная owner-подпись проверены. Сборка диагностическая: METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO; реальная слышимая подмена пока не доказана.

После установки проверь Яндекс Музыку на HONOR 50 и пришли новый приватный TXT. Не коммить TXT в GitHub.
