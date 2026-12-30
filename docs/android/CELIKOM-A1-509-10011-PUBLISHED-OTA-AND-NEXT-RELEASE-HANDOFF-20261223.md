# CELIKOM A1-509 — 100.11 опубликована; read-only диагностика публичного Track ID

**Дата:** 23.12.2026  
**Репозиторий:** manufact-test/nomusic  
**Продуктовая ветка:** main  
**Статус:** Public Stable 100.11 опубликована и установлена на HONOR 50; versionCode подтверждён свежей диагностикой. Выявлено смещение candidate ID относительно snapshot title; продолжение — A1-510.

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

## 4. OTA на HONOR 50 — подтверждена

Владелец установил 100.11 через штатный CELIKOM Update Center и прислал свежую диагностику CELIKOM-A1-Diagnostics-1798023091581.txt.

Подтверждения:
- marker A1_509_PUBLIC_TRACK_ID_CANDIDATE_CAPTURE_20261223 присутствует;
- диагностическая запись WINDOW_BUILD_VERSION содержит version_code=24025639;
- фактическая версия HONOR 50 — CELIKOM 100.11 / 24025639.

OTA-установка подтверждена. Это не означает, что ID-B найден или административная интеграция принята. Функциональная задача ID-B остаётся открытой.


## 5. Результат анализа диагностики и следующий этап

Полный разбор сохранён в docs/android/CELIKOM-A1-510-TRACK-ID-DIAGNOSTIC-CORRELATION-AND-HANDOFF-20261223.md.

Ключевые результаты:
- Видно 123 candidate events с sequence 1–151; sequence 9–36 отсутствуют, поскольку журнал bounded prefix/tail.
- Все 16 видимых FILEINFO_RESPONSE_URL имеют REQUEST_TRACK_UNSEEN; успешных FILEINFO_STRICT_CURRENT_JOIN candidate events нет.
- Владелец вручную проверил прямые Yandex-ссылки и подтвердил смещение: ID из строки с названием одного snapshot открывает следующую песню в проверенной последовательности.
- 23162188 открывает исходную «Предубеждение и гордость» с предупреждением; 114377621 открывает CELIKOM replacement «Толер»; 50163063 открывает «Крылья», другую композицию с того же альбома.
- Предыдущую таблицу candidate ID → snapshot title считать ошибочной. Исправленная таблица — только в A1-510.
- Исходники показывают, что TCA constructor и FileInfo proxy events прикрепляют snapshot current song в момент наблюдения, но это само по себе не доказывает, что обрабатываемый Track/request принадлежит выбранной песне. Response URL в этих событиях не привязан к exact request.
- Строгий join не ослаблять. Причину смещения нужно установить по точной object-reference и playback/prefetch хронологии.

**Следующий этап:** read-only исследование исходников и хронологии по A1-510. Сначала выяснить, можно ли получить правильный ID-B из уже существующих точных object-reference связей. Если данных недостаточно — представить владельцу один минимальный read-only diagnostic probe и получить одобрение до изменения кода.

**Не писать код, не менять ID-A, API, админку, versionCode и не собирать APK до отдельного одобрения владельца.**


## 6. Обязательные документы

1. `docs/android/NEXT-CHAT.md` — текущая точка входа.
2. `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md` — постоянная процедура всех следующих Android Stable выпусков.
3. `docs/android/CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md` — точное разделение ID-A / ID-B и исследовательские этапы.
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md` — release ledger.
5. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md` — root/release architecture.
6. `docs/android/CELIKOM-A1-510-TRACK-ID-DIAGNOSTIC-CORRELATION-AND-HANDOFF-20261223.md` — следующий исследовательский этап.

## 7. Ограничения

- Следующий versionCode строго больше 24025639.
- Все продуктовые изменения — только в main.
- Approval branch `feature/android-main-update-center-20261220` используется только как protected gate.
- Не менять MAIN/GOLD 24025620, аудиоядро, Windows, server/admin и OTA architecture без прямого задания.
- Не начинать новый build, rollback или новую OTA до анализа диагностики и отдельного решения.
