# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Текущее состояние
- Последняя проверенная владельцем на Honor 50 версия — BETA36 NAV56. Слышимой подмены нет.
- BETA37 не установлена на телефон. Для следующей проверки использовать BETA38 NAV58 поверх BETA36.
- BETA38 owner-only Draft Release: https://github.com/manufact-test/nomusic/releases/tag/untagged-894944f84ebf8efa3174
- APK: `CELIKOM-A1-RAMIL-AU-BETA38-HONOR50-20261128.apk`
- SHA-256: `95d7f48daf9817af81fa531d420dee1c971c96e854c2c3000f7f40f2455343ea`
- Размер: 71,606,252 bytes. Подпись — постоянный owner signer; install mode — UPDATE_EXISTING.
- Build marker: `A1_TRACKID_BETA38_NAV58_COMMITTED_PLAYER_SOURCE_LINK_20261128`

## Что изменено в BETA38 NAV58
- Успешно committed first-open DataSource теперь сохраняется вместе с точной ссылкой на original Player Source.
- Текущий MediaPeriod передаёт тот же Player Source в source lookup; связь переживает повторное создание Exo descriptor.
- Чужой или неоднозначный Player Source не может получить чужой DataSource: lookup fail-closed.
- Добавлены счётчики `FIRST_OPEN_COMMITTED_LINK_SAVED/MISSING` и `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH/MISMATCH/AMBIGUOUS`.
- NAV57 pre-start PeriodID lookup сохранён. NAV55/NAV56 не переделывались.
- MP3/AAC override и audio route не менялись. BETA32 codec override не повторять.

## Результат BETA38 CI
Run `46168165758`: https://github.com/manufact-test/nomusic/actions/runs/46168165758
- JVM contract — PASS.
- ARM13 publisher-first side-by-side — PASS.
- Оригинальный publisher установлен первым (16 splits), запущен стабильно 75 секунд (25/25).
- Clone установлен рядом; native main стабилен 75 секунд (25/25).
- Fatal suppression не применялся; owner signer проверен.
- Owner-only draft APK создан; SHA-256 проверен.
- Владелец/телефон не затрагивались; audio/account test не выполнялся.
- Verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. Это технический gate, не доказательство слышимой подмены.

## Следующий шаг
1. Установить BETA38 поверх текущей BETA36 на Honor 50. Не удалять CELIKOM, не очищать данные/кеш; проверить, что CELIKOM включён.
2. В оригинальном Яндекс Музыке открыть Ramil / 10AGE — «Ау», album `38902809`, track `144530503`, сегмент 00:43–00:54.
3. Проверить запуск без ошибки Яндекса и услышать ли подменённую музыку.
4. Обычным коротким нажатием CELIKOM сохранить TXT и прислать его.

В диагностике проверить:
- `FIRST_OPEN_COMMITTED_LINK_SAVED` / `FIRST_OPEN_COMMITTED_LINK_MISSING`
- `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH` / `..._MISMATCH` / `..._AMBIGUOUS`
- `LIVE_PERIOD_SOURCE_LOOKUP_CALL` / `LIVE_PERIOD_SOURCE_LOOKUP_RESOLVED`
- `LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS` (либо `..._EOS_UNKNOWN`)
- `LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD`
- `ENGINE_HOLDER_TYPE1_STATE_NOT2` и `ENGINE_HOLDER_TYPE1_STATE2`

Если committed link match и same-current-period read подтверждены — переходить к decoder/format. Если нет — исправлять только конкретное несовпадение source identity. Не повторять NAV55/NAV56 holder-аудит и codec override без нового доказательства. Не трогать main и Windows.
