# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Состояние владельца
- На Honor 50 последняя установленная версия — BETA38 NAV58. Подмена не работает.
- Последняя диагностика: `CELIKOM-A1-Diagnostics-1795887119056.txt`.
- BETA39 NAV59 ещё НЕ выдана владельцу и НЕ установлена на телефон.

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

## ARM13 gate — 28.11.2026
- Run: https://github.com/manufact-test/nomusic/actions/runs/46172550637
- GitHub workflow conclusion: SUCCESS.
- Итоговый продуктовый verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO` (это не доказательство слышимой подмены).
- Оригинальный Яндекс установлен первым: 16 splits; publisher stable 75s before clone = true.
- CELIKOM установлен рядом: single clone installed after original = true; native clone main 75s = true.
- Publisher remained installed = true; persistent owner signer verified = true; install mode = `UPDATE_EXISTING`.
- `stage_a=NO_GO` — отдельное поле старого Stage A; итоговый gate принят по publisher-first side-by-side 75s условиям выше.
- Workflow не создал artifact автоматически: экспорт APK требует явного opt-in.

## Текущий шаг
- Opt-in экспорт запущен: run `46174121319` (commit `aeee9041b8662f14f2db558614abb804499cb14e`), сейчас выполняется шаг Generate exact owned 2025 MediaDataSource read-only targets.
- Пока APK/draft release не созданы. Дождаться SUCCESS; проверить draft release с APK, README, BUILD-PROVENANCE и SHA256SUMS.
- Проверить source commit, signer/install mode, APK SHA-256 и точную ссылку draft release.
- Только после этого дать владельцу ссылку на BETA39 и попросить установить поверх BETA38 на Honor 50. Не удалять CELIKOM и не очищать данные/кеш.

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
