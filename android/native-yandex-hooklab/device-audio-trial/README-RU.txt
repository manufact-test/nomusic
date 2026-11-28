CELIKOM Android A1 — BETA39 NAV59 (HONOR 50 / Android 13)
28.11.2026. Приватная диагностическая сборка для владельца. Не stable/OTA.

Выдача BETA39 NAV59:
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-a980ebbdaadd0edf141b
- APK: CELIKOM-A1-RAMIL-AU-BETA39-HONOR50-20261128.apk (71,610,348 bytes)
- SHA-256: 49c1f19500d1e22e2b490e85f9ed50543d0e6820fe3c7a2dce40d305fde83999
- Run: https://github.com/manufact-test/nomusic/actions/runs/46174121319
- Package: pro.celikom.yandex.nativeclonelab; CELIKOM read-only witness module embedded.
- Подпись совпадает с постоянным owner signer и установленным сертификатом.
- Native launch/lifecycle PASS; слышимая подмена НЕ доказана. В CI текущий track/album не attested, MediaDataSource/Extractor read callbacks не наблюдались.



Что изменено после BETA38:
- Исправлено хранение committed first-open DataSource: связь больше не теряется только из-за сборки/сбора старого Track Wrapper.
- При восстановлении проверяются точный original Player Source и тот же Track + Album; для track-only BETA — тот же Track и подтверждённый creator token.
- Другой Player Source, другой Track/Album или неоднозначная связь остаются fail-closed.
- Добавлены счётчики NAV59 wrapper-rebound match/mismatch и missing Player Source.
- NAV58 exact Player Source и NAV57 pre-start PeriodID сохранены.
- MP3/AAC override и audio route не менялись. BETA32 codec override не повторять.

Результат CI 28.11.2026:
- Run: https://github.com/manufact-test/nomusic/actions/runs/46172550637
- Итоговый gate: METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO.
- Оригинальный Яндекс был установлен первым (16 splits), стабилен 75 секунд до CELIKOM.
- CELIKOM установлен рядом с оригиналом и стабилен 75 секунд.
- Persistent owner signer подтверждён; режим обновления — UPDATE_EXISTING.
- Это подтверждает native launch/lifecycle и возможность in-place обновления. Слышимая подмена НЕ доказана. Не считать CI PASS доказательством работы музыки.

Установка (только после появления draft APK и проверки SHA-256):
- Установить BETA39 поверх текущей CELIKOM (BETA38) на существующем Honor 50.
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
