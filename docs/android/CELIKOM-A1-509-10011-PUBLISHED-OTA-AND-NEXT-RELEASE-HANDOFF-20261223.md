# CELIKOM A1-509 — 100.11 опубликована; read-only диагностика публичного Track ID

**Дата:** 23.12.2026  
**Репозиторий:** manufact-test/nomusic  
**Продуктовая ветка:** main  
**Статус:** Public Stable 100.11 опубликована; реальная OTA-приёмка на HONOR 50 ожидается.

## 1. Текущий опубликованный релиз

- **CELIKOM 100.11 / Android versionCode 24025639**.
- Source commit: `c1724a6ac5d564754ea96418728e94311d7a1f1d`.
- APK SHA-256: `763c53a82c617147d8cdefe982d277b1a231adceef708e52b6c6f0fe5812a2d8`.
- Размер: **72 544 294 байта**.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: `UPDATE_EXISTING`.
- Public manifest: https://celikom.com/updates/android/a1-stable.json
- Immutable APK: https://celikom.com/releases/android/a1/24025639-763c53a82c617147d8cdefe982d277b1a231adceef708e52b6c6f0fe5812a2d8.apk
- Generic stable URL: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk

## 2. Подтверждённая цепочка выпуска

| Этап | Run | Результат |
|---|---:|---|
| Source-only checks | [51300868961](https://github.com/manufact-test/nomusic/actions/runs/51300868961) | SUCCESS |
| Owner-signed build | [51300868992](https://github.com/manufact-test/nomusic/actions/runs/51300868992) | SUCCESS |
| Exact APK verification | [51302537009](https://github.com/manufact-test/nomusic/actions/runs/51302537009) | SUCCESS |
| Isolated Floki CI stage | [51302704871](https://github.com/manufact-test/nomusic/actions/runs/51302704871) | SUCCESS |
| Protected owner approval | [51305854309](https://github.com/manufact-test/nomusic/actions/runs/51305854309) | SUCCESS |
| Floki root import + publication | [51310609399](https://github.com/manufact-test/nomusic/actions/runs/51310609399) | SUCCESS |
| Maintenance no-op cleanup | [51311176880](https://github.com/manufact-test/nomusic/actions/runs/51311176880) | SUCCESS |

Root log independently confirms:
- exact private owner APK was staged and HTTPS-verified;
- root-owned origin receipt was re-verified;
- actual GitHub owner deployment approval from run 51305854309 was independently confirmed;
- stable APK and manifest were published;
- immutable APK, generic APK and stable feed were verified over HTTPS;
- root timer was restored active.

After publication, `.github/deploy/floki-maintenance-request.sh` was restored to safe no-op. Cleanup run 51311176880 confirms `A1_509_10011_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`. No active root publication payload remains.

## 3. Что добавлено в 100.11

100.11 содержит ограниченную read-only диагностику существующих кандидатов публичного Yandex Track ID.

Diagnostic build marker:

`A1_509_PUBLIC_TRACK_ID_CANDIDATE_CAPTURE_20261223`

Event:

`event=A1_PUBLIC_TRACK_ID_CANDIDATE`

Наблюдаются уже существующие значения из нескольких источников:
- original Track source creator ID;
- MediaSession media ID и media URI;
- поля текущего MediaItem: mediaId, metadata trackId/mediaId, request/local URI и релевантные extras;
- аргумент исходного FileInfo API;
- track ID из FileInfo response URL;
- strict current FileInfo join;
- ключ исходного TCA creator constructor.

В диагностической записи есть source, field, candidate, public_shape YES/NO, raw kind/hint, scope, song revision, owner epoch, время наблюдения и контекст текущего snapshot (ID/title/artist/album).

Сбор ограничен **384 событиями**, повторяющиеся наблюдения дедуплицируются.

### Критически важно

- Это наблюдение уже существующих значений, не новый основной механизм.
- Ни один кандидат не передаётся обратно в ID-A.
- ID-A по-прежнему управляет определением песни, наличием версии, общими статусами и видимостью/доступностью кнопок.
- ID-B не подключён к админке и не управляет зелёными внутренними состояниями кнопок в этом релизе.
- `public_shape=YES` само по себе **не доказывает**, что кандидат является правильным ID-B именно текущей песни. Нужна строгая корреляция с песней, revision и owner epoch.
- В 100.11 не заявляется исправление административной интеграции ID-B.

Source-only gate подтвердил тест `test_a1_509_public_track_id_candidates_are_observed_without_changing_id_a`; сохранены golden ID-A и audio guards. Также прошли существующие проверки strict Yandex Track ID, current-song/status, My Wave и golden audio.

## 4. Следующий шаг — реальная OTA на HONOR 50

Фактическая версия, установленная на HONOR 50, **пока неизвестна**. Не считать её 100.11 только по факту публикации.

На существующем телефоне:

1. Открыть CELIKOM → **Обновления** → **Проверить обновления**.
2. Если 100.11 доступна, нажать **Скачать и установить**.
3. Не скачивать immutable APK вручную, не удалять приложение, не очищать данные и не переустанавливать его.
4. После установки открыть CELIKOM и пользоваться им в обычном режиме: несколько песен, переключение треков, при необходимости My Wave.
5. Экспортировать и прислать **свежий полный диагностический TXT**.

Если обновление не появляется или установка сообщает об ошибке — прислать скриншот и диагностику, не переходить к ручной установке.

## 5. Что делать после получения диагностики

1. Сначала подтвердить фактический versionCode и наличие build marker `A1_509_PUBLIC_TRACK_ID_CANDIDATE_CAPTURE_20261223`.
2. Извлечь все события `A1_PUBLIC_TRACK_ID_CANDIDATE`.
3. Сгруппировать кандидатов по source/field, song revision, owner epoch и snapshot metadata.
4. Проверить, какой источник даёт настоящий публичный Track ID именно текущей песни, а не соседнего/следующего трека или устаревшей сессии.
5. Отдельно проверить MediaSession, MediaItem, FileInfo request/response и TCA creator кандидаты. Не делать вывод только по числовому виду или `public_shape=YES`.
6. Передать владельцу короткий отчёт с доказанным источником ID-B и причинами отбраковки остальных кандидатов.

После этого продолжить A1-508 — исследование ID-B по документу `CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md`.

**Не переходить к реализации ID-B, backend/API или админке без отдельного одобрения владельца.** Даже после доказательства ID-B интеграция в админку и две зелёные отметки кнопок остаются последним этапом. ID-A и всё его существующее поведение не менять.

## 6. Обязательные документы

1. `docs/android/NEXT-CHAT.md` — текущая точка входа.
2. `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md` — постоянная процедура всех следующих Android Stable выпусков.
3. `docs/android/CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md` — точное разделение ID-A / ID-B и исследовательские этапы.
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md` — release ledger.
5. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md` — root/release architecture.

## 7. Ограничения

- Следующий versionCode строго больше 24025639.
- Все продуктовые изменения — только в main.
- Approval branch `feature/android-main-update-center-20261220` используется только как protected gate.
- Не менять MAIN/GOLD 24025620, аудиоядро, Windows, server/admin и OTA architecture без прямого задания.
- Не начинать новый build, rollback или новую OTA до анализа диагностики и отдельного решения.
