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

## BETA40 NAV60 — owner APK готов
- Build run: https://github.com/manufact-test/nomusic/actions/runs/46178419914 — SUCCESS.
- Native gate: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; original publisher first, 16 splits, original stable 75s, clone stable 75s рядом с ним.
- Owner-only draft release ID `461791144`: https://github.com/manufact-test/nomusic/releases/tag/untagged-42785e7df23281503402 (draft, target main, не публиковать).
- APK: `CELIKOM-A1-RAMIL-AU-BETA40-HONOR50-20261128.apk`, 71,610,348 bytes.
- SHA-256: `b4b518f861872d492842470eef4e8c5cb2d0ac795b61f9457f981189dd69f1a7` (совпадает с GitHub asset digest и CI export hash).
- Persistent owner signer: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING`; fresh install не разрешён.
- APK готов, но на Honor 50 ещё НЕ установлен. Последняя установленная версия — BETA39 NAV59.

## Следующий шаг владельца
- Скачать BETA40 по ссылке из draft release и сверить SHA-256 через `SHA256SUMS.txt`.
- Установить поверх BETA39; не удалять приложение и не очищать данные/кеш.
- Проверить Ramil / 10AGE — «Ау», album `38902809`, track `144530503`, 00:43–00:54.
- Сохранить свежую TXT-диагностику коротким нажатием CELIKOM.

Критерии проверки исправления:
- `FIRST_OPEN_COMMITTED_LINK_SAVED` должен увеличиться, `MISSING` — не расти.
- Нужен `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH` или `WRAPPER_REBOUND_MATCH`.
- Главное доказательство — `LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS`.
- Если его нет, продолжать анализ фактической связи current Player Source → DataSource → renderer read. Не повторять MP3/AAC/codec override и старые holder-аудиты без новых данных.

Stable/OTA не выпускать. Main и Windows не трогать.
