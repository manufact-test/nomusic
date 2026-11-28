CELIKOM Android A1 — BETA40 NAV60 (HONOR 50 / Android 13)
28.11.2026. Приватная диагностическая сборка для владельца. Не stable/OTA.

Что исправлено после BETA39 NAV59:
- Исправлен track-only BETA lineage, когда Track уже вошёл в оригинальный Flow до создания tCa wrapper.
- Сохранение committed DataSource и wrapper-rebound теперь проверяют точный tCa creator, тот же Track и owner-approved constructor key, а не только временной признак creatorOnlyAtBirth.
- Сохранена обязательная привязка к точному original Player Source. Другой Player Source или другой Track не могут получить эту подмену.
- Старые строгие album/edition проверки не ослаблялись.
- MP3/AAC и codec override не менялись. BETA32 codec override не повторять.

Установка:
- Установить BETA40 поверх текущей CELIKOM BETA39 на существующем Honor 50.
- Не удалять приложение и не очищать данные или кеш.
- Оригинальный Яндекс не удалять.

Проверка:
1. В оригинальном Яндекс Музыке открыть Ramil / 10AGE — «Ау», album 38902809, track 144530503, сегмент 00:43–00:54.
2. Убедиться, что трек запускается без ошибки Яндекса.
3. Проверить, слышна ли подменённая музыка.
4. Обычным коротким нажатием CELIKOM сохранить свежий TXT после проверки.

В диагностике проверить:
- FIRST_OPEN_COMMITTED_LINK_SAVED / FIRST_OPEN_COMMITTED_LINK_MISSING
- LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH / MISMATCH / AMBIGUOUS
- LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH / MISMATCH
- LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING
- LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS
- LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD

Ожидаемое подтверждение исправления — сохранённая committed-связь и чтение того же alternate DataSource текущим renderer period. Если подмены нет, прислать TXT; не повторять старые codec/MP3/AAC эксперименты.

Маркер:
A1_TRACKID_BETA40_NAV60_TRACK_ONLY_COMMIT_AFTER_FLOW_20261128
