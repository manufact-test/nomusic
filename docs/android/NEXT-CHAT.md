# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Состояние владельца
- На Honor 50 последняя установленная версия — BETA38 NAV58. Подмена не работает.
- BETA39 NAV59 собрана и выдана владельцу, но ещё НЕ установлена на телефон.
- Последняя диагностика: `CELIKOM-A1-Diagnostics-1795887119056.txt`.

## Найденная ошибка BETA38
- `CommittedDataSourceLink` хранил Track Wrapper только как WeakReference и удалял запись, если Wrapper был собран GC после descriptor rebuild.
- Из-за этого first-open DataSource сохранялся, но не находился по текущему MediaPeriod.
- Не повторять NAV58 в прежнем виде.

## BETA39 NAV59 — исправление в ветке
- Функциональный коммит: `4bc4f6b1190cd828315b88bb1b6667bd41741743`; guard исправлен в `c549a0edbed299ec0b0e8bd74f496ac0594796ed`; сборочная ревизия: `2a465f33ccfdee231ab6ec5a7e73a6254bcae28f`.
- Committed link хранит weak Track/Album identity и BETA track-only token отдельно от wrapper.
- Если wrapper rebuilt/collected, rebound допускается только по exact original Player Source + exact Track/Album; для track-only BETA — exact Track + creator token.
- Different Player Source, Track/Album mismatch, missing/ambiguous lineage остаются fail-closed.
- Добавлены счётчики: `LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH/MISMATCH`, `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING`.
- JVM + NAV17 regressions PASS.

## BETA39 NAV59 — сборка и выдача 28.11.2026
- Run: https://github.com/manufact-test/nomusic/actions/runs/46174121319 — SUCCESS.
- Итоговый gate: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`.
- Оригинальный Яндекс установлен первым (16 splits), стабилен 75 секунд до клона; clone main стабилен 75 секунд рядом с оригиналом.
- Persistent owner signer подтверждён; SHA сертификата `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; режим — `UPDATE_EXISTING`.
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-a980ebbdaadd0edf141b (release ID `461762397`, draft, target `main`).
- APK: `CELIKOM-A1-RAMIL-AU-BETA39-HONOR50-20261128.apk`, 71,610,348 bytes.
- SHA-256: `49c1f19500d1e22e2b490e85f9ed50543d0e6820fe3c7a2dce40d305fde83999` — совпадает с GitHub asset digest и CI export hash.
- Package: `pro.celikom.yandex.nativeclonelab`; один APK, CELIKOM read-only witness module embedded.
- Отдельно: слышимая подмена НЕ доказана. `stage_b_current_player_album_edition_attested=false`; MediaDataSource/Extractor read callbacks в этой сессии не наблюдались. Зарегистрированные hooks не доказывают подмену.

## Следующий шаг владельца
- Скачать APK из draft release и сверить SHA-256 до установки.
- Обновить существующую BETA38 на Honor 50; не удалять приложение и не очищать данные/кеш.
- После запуска проверить трек «Ау» (album `38902809`, track `144530503`, 00:43–00:54), отсутствие ошибки Яндекса и слышимую подмену.
- Сохранить свежую TXT-диагностику обычным коротким нажатием CELIKOM. Если подмены нет — не повторять старые codec/MP3/AAC эксперименты; анализировать фактические current-track/source read markers.

## Проверка на телефоне
1. В оригинальном Яндекс Музыке открыть Ramil / 10AGE — «Ау», album `38902809`, track `144530503`, сегмент 00:43–00:54.
2. Убедиться, что трек запускается без ошибки Яндекса.
3. Проверить, слышна ли подменённая музыка.
4. Обычным коротким нажатием CELIKOM сохранить TXT.

В новой диагностике проверить:
- `FIRST_OPEN_COMMITTED_LINK_SAVED/MISSING`
- `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH/MISMATCH/AMBIGUOUS`
- `LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH/MISMATCH`
- `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING`
- `LIVE_PERIOD_SOURCE_LOOKUP_RESOLVED`
- `LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS`
- `LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD`

Если wrapper-rebound match есть, но same-current-period read отсутствует — проверять точное соответствие DataSource на renderer read. Если Player Source missing/mismatch — не ослаблять проверку и не повторять старые эксперименты без нового доказательства. MP3/AAC override не включать; BETA32 codec override не повторять. Main и Windows не трогать.
