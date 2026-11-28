# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Состояние владельца
- На Honor 50 последняя установленная версия — BETA38 NAV58. Подмена не работает.
- Последняя диагностика: `CELIKOM-A1-Diagnostics-1795887119056.txt`.
- BETA38: `FIRST_OPEN_COMMITTED_LINK_SAVED=ONE`, но `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH=NONE`; `LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD=MANY`; подтверждённого same-current-period read нет.
- BETA39 NAV59 ещё НЕ выдана владельцу и НЕ установлена на телефон.

## Найденная ошибка BETA38
- `CommittedDataSourceLink` хранил Track Wrapper только как WeakReference и удалял запись, если Wrapper был собран GC после descriptor rebuild.
- Из-за этого first-open DataSource сохранялся, но не находился по текущему MediaPeriod.
- Не повторять NAV58 в прежнем виде.

## BETA39 NAV59 — исправление в ветке
- Коммит с функциональным изменением: `4bc4f6b1190cd828315b88bb1b6667bd41741743`; guard исправлен в `c549a0edbed299ec0b0e8bd74f496ac0594796ed`; текущая сборочная ревизия: `2a465f33ccfdee231ab6ec5a7e73a6254bcae28f`.
- Committed link теперь сохраняет weak Track/Album identity и BETA track-only token отдельно от wrapper.
- Если wrapper rebuilt/collected, rebound допускается только по exact original Player Source + exact Track/Album; для track-only BETA — exact Track + creator token.
- Different Player Source, Track/Album mismatch, missing/ambiguous lineage остаются fail-closed.
- Добавлены счётчики: `LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH/MISMATCH`, `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING`.
- JVM + NAV17 regressions PASS. Тесты покрывают collected wrapper, sibling wrapper того же Track, а также отказ для другого Track и Player Source.
- ARM13 owner build ещё выполняется: https://github.com/manufact-test/nomusic/actions/runs/46172550637
- APK и draft release пока НЕ созданы. Не выдавать ссылку и не просить владельца устанавливать до успешного gate и выпуска.

## Следующий шаг
1. Дождаться полного PASS run `46172550637`. Clone-alone differential run отдельно не считать продуктовым gate.
2. После PASS создать commit с `[export-beta-audio]`, получить owner-only draft APK BETA39, проверить SHA-256 и обновить этот файл точной ссылкой/хешем.
3. Только после этого попросить владельца установить BETA39 поверх BETA38 на Honor 50. Не удалять CELIKOM и не очищать данные/кеш.
4. Проверить Ramil / 10AGE — «Ау», album `38902809`, track `144530503`, сегмент 00:43–00:54. Сохранить TXT коротким нажатием CELIKOM.

В новой диагностике проверить:
- `FIRST_OPEN_COMMITTED_LINK_SAVED/MISSING`
- `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH/MISMATCH/AMBIGUOUS`
- `LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH/MISMATCH`
- `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING`
- `LIVE_PERIOD_SOURCE_LOOKUP_RESOLVED`
- `LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS`
- `LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD`

Если wrapper-rebound match есть, но same-current-period read отсутствует — проверять точное соответствие DataSource на renderer read. Если Player Source missing/mismatch — не ослаблять проверку и не повторять старые эксперименты без нового доказательства. MP3/AAC override не включать; BETA32 codec override не повторять. Main и Windows не трогать.
