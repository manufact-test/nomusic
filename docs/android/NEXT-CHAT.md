# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Состояние телефона
- Honor 50 / Android 13. Установлена BETA39 NAV59; подмена не сработала.
- Последняя диагностика: `CELIKOM-A1-Diagnostics-1795890361770.txt`.
- Оригинальный Яндекс не удалять; CELIKOM обновлять поверх существующей установки.

## Что показала BETA39
- Owner track-only grant и signed MPEG были получены; DataSource вооружался и читал байты.
- `FIRST_OPEN_COMMITTED_LINK_SAVED=NONE`, `FIRST_OPEN_COMMITTED_LINK_MISSING=ONE`.
- `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING=MANY`; чтение alternate source тем же current renderer period не подтверждено.
- Причина в коде: `exactBetaCreatorWithoutAlbum` допускал Track, уже находившийся в Flow до рождения tCa wrapper (scope 13), но commit/rebound затем требовал `creatorOnlyAtBirth=true`. Для scope 13 этот флаг закономерно false. Из-за противоречия committed DataSource не связывался с Player Source.
- `AUDIO_STAGE_B_STATUS` — консервативный статический маркер; не использовать его отдельно как доказательство причины.

## BETA40 NAV60 — исправление
- Код: commit `855dcc0bfb0eb7110fc3f9adf29977d9a0a79153` и предшествующие коммиты этой ветки.
- Добавлен `committedBetaCreatorMatches`: track-only commit проверяет точный tCa creator, тот же Track и wrapper token, а не timing-флаг `creatorOnlyAtBirth`.
- Wrapper rebound для нового scope-13 wrapper проверяет собственный точный Track-only creator. Старый committed creator-only путь после eviction истории сохранён.
- Другой Player Source / Track остаётся fail-closed.
- Добавлен регрессионный тест `committedTrackOnlyWhenFlowPrecedesWrapper`.
- JVM regressions PASS: run https://github.com/manufact-test/nomusic/actions/runs/46177199864.
- Native Android 13 publisher-first side-by-side 75s gate PASS: run https://github.com/manufact-test/nomusic/actions/runs/46177199880.
- Gate verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. Подтверждает запуск/сосуществование приложений и persistent signer, НЕ подмену музыки.

## Следующий шаг
- Запущена подготовка owner-only draft APK BETA40 NAV60 через commit с `[export-beta-audio]`.
- После появления draft APK сверить SHA-256 по `SHA256SUMS.txt`.
- Установить BETA40 поверх BETA39, не удалять приложение и не очищать данные/кеш.
- Проверить Ramil / 10AGE — «Ау», album `38902809`, track `144530503`, 00:43–00:54.
- Сохранить свежую TXT-диагностику коротким нажатием CELIKOM.

Критерии:
- `FIRST_OPEN_COMMITTED_LINK_SAVED` должен увеличиться, `MISSING` — не расти.
- Нужен `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH` или `WRAPPER_REBOUND_MATCH`.
- Главное доказательство — `LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS`.
- Если его нет, продолжать анализ фактической связи current Player Source → DataSource → renderer read. Не повторять MP3/AAC/codec override и старые holder-аудиты без новых данных.

Stable/OTA не выпускать. Main и Windows не трогать.
