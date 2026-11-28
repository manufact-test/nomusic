CELIKOM Android A1 — BETA39 NAV59 (HONOR 50 / Android 13)
28.11.2026. Приватная тестовая сборка для владельца. Не stable/OTA.

Что изменено после BETA38:
- Исправлено хранение committed first-open DataSource: связь больше не теряется только из-за сборки/сбора старого Track Wrapper.
- При восстановлении проверяются точный original Player Source и тот же Track + Album; для track-only BETA — тот же Track и подтверждённый creator token.
- Другой Player Source, другой Track/Album или неоднозначная связь остаются fail-closed.
- Добавлены счётчики NAV59 wrapper-rebound match/mismatch и missing Player Source.
- NAV58 exact Player Source и NAV57 pre-start PeriodID сохранены.
- MP3/AAC override и audio route не менялись. BETA32 codec override не повторять.

Важно: CI/ARM13 PASS подтверждает только технический запуск и совместную установку, НЕ слышимую подмену.
Положительный LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS подтверждает, что альтернативные байты читает DataSource текущего MediaPeriod. Это ещё не доказательство decoder/PCM — результат нужно проверить прослушиванием.

Установка:
- Установить BETA39 поверх текущей установленной CELIKOM (BETA38) на существующем Honor 50.
- Не удалять CELIKOM и не очищать данные или кеш.
- Убедиться, что статус CELIKOM — ВКЛ.

Проверка:
1. В оригинальном Яндекс Музыке открыть Ramil / 10AGE — «Ау», альбом 38902809, track 144530503, сегмент 00:43–00:54.
2. Убедиться, что трек запускается без ошибки Яндекса.
3. Проверить, слышна ли подменённая музыка.
4. Обычным коротким нажатием CELIKOM сохранить TXT после проверки.

Маркер сборки:
A1_TRACKID_BETA39_NAV59_COMMITTED_LINEAGE_WRAPPER_REBOUND_20261128

В TXT проверить:
- FIRST_OPEN_COMMITTED_LINK_SAVED / FIRST_OPEN_COMMITTED_LINK_MISSING
- LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH / MISMATCH / AMBIGUOUS
- LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH / MISMATCH
- LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING
- LIVE_PERIOD_SOURCE_LOOKUP_CALL / LIVE_PERIOD_SOURCE_LOOKUP_RESOLVED
- LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS (или EOS_UNKNOWN, если EOS accessor недоступен)
- LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD
- ENGINE_HOLDER_TYPE1_STATE_NOT2 и ENGINE_HOLDER_TYPE1_STATE2

Если wrapper-rebound match появился, но same-current-period read нет — разбирать точное соответствие DataSource на renderer read. Если Player Source missing/mismatch — не ослаблять проверку, искать следующий источник привязки. Не повторять NAV55/NAV56 holder-аудит и codec override без нового доказательства.
