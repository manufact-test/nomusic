CELIKOM Android A1 — BETA41 NAV61 (HONOR 50 / Android 13)
28.11.2026. Приватная диагностическая сборка для владельца. Не stable/OTA.

Что исправлено после BETA40 NAV60:
- Точный Player Source теперь фиксируется непосредственно при создании original descriptor.
- Тот же объект проверяется при первом open() DataSource и при сохранении committed-связи.
- Источник, привязанный к другому Player Source, не может получить подмену.
- Если descriptor пересоздан для нового Player Source, старая DataSource-связь не переносится на него.
- Проверки Track, Album и track-only BETA creator остаются строгими; поиск по названию, ID или «последнему источнику» не используется.
- MP3/AAC и codec override не менялись. BETA32 codec override не повторять.

Установка:
- Установить BETA41 поверх CELIKOM BETA40 на существующем Honor 50.
- Не удалять приложение и не очищать данные или кеш.
- Оригинальный Яндекс не удалять.

Проверка:
1. В оригинальном Яндекс Музыке открыть Ramil / 10AGE — «Ау», album 38902809, track 144530503, сегмент 00:43–00:54.
2. Убедиться, что трек запускается без ошибки Яндекса.
3. Проверить, слышна ли подменённая музыка.
4. Обычным коротким нажатием CELIKOM сохранить свежий TXT после проверки.

В диагностике проверить:
- DESCRIPTOR_PLAYER_SOURCE_BOUND / MISSING / CONFLICT
- FIRST_OPEN_PLAYER_SOURCE_BINDING_MATCH / MISSING / MISMATCH
- FIRST_OPEN_COMMITTED_LINK_SAVED / FIRST_OPEN_COMMITTED_LINK_MISSING
- LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH / MISMATCH / AMBIGUOUS
- LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH / MISMATCH
- LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS
- LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD

Ожидаемое подтверждение — exact Player Source совпадает на descriptor birth, first open и текущем renderer period, после чего renderer читает тот же alternate DataSource. Нативный CI PASS сам по себе не доказывает слышимую подмену.

Маркер:
A1_TRACKID_BETA41_NAV61_DESCRIPTOR_PLAYER_SOURCE_BOUND_20261128
