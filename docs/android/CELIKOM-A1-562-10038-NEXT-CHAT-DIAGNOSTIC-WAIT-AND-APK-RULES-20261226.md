> **SUPERSEDED 26.12.2026 — НЕ ВЫПОЛНЯТЬ КАК ТЕКУЩЕЕ ЗАДАНИЕ.** Диагностика HONOR 50 100.38 уже получена и разобрана: A1-562 first-song ID-B PASS, A1-513 19/19, A1-512 25/25. Старое указание «ждать TXT / не трогать UI» больше не действует; владелец после PASS явно поручил две новые задачи. Текущий handoff: [CELIKOM-A1-562-10038-POST-DIAGNOSTIC-IDB-UI-AND-DECODER-FORENSIC-HANDOFF-20261226.md](CELIKOM-A1-562-10038-POST-DIAGNOSTIC-IDB-UI-AND-DECODER-FORENSIC-HANDOFF-20261226.md). Этот файл сохраняется только как история исходных release/diagnostic guardrails. Не повторять разбор 100.38 и не просить TXT заново.

---

# CELIKOM Android — A1-562 / 100.38 / ожидание диагностики HONOR 50

**Актуально на 26.12.2026. Это единственный действующий handoff для следующего чата.** Сейчас не нужно писать код, менять проект или собирать новый APK. Владелец пришлёт диагностический TXT с HONOR 50; следующая задача — проверить, заработал ли ID-B на первой случайной песне.

## 1. Сначала прочитать

1. Этот файл целиком.
2. `docs/android/CELIKOM-A1-562-10038-PRIVATE-APK-ISSUED-HONOR50-RUNTIME-PENDING-20261226.md`.
3. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`.
4. `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`.
5. `docs/android/NEXT-CHAT.md`.
6. Для технического контекста A1-562 — `docs/android/CELIKOM-A1-562-CREATOR-FLOW-PENDING-FIX-READY-NO-APK-20261226.md` и упомянутые в нём исходные A1-562/A1-561 handoff-документы.

После чтения сообщи, что контекст восстановлен, и **жди диагностический TXT**. Не проси владельца повторять историю или выполнять технические команды.

## 2. Где мы остановились

- Репозиторий: `manufact-test/nomusic`.
- Единственная рабочая ветка: `main`. Перед любым действием заново прочитай актуальный HEAD; SHA из handoff не считать текущим.
- Публичная Stable: **CELIKOM 100.31 / versionCode 24025659**. Она не менялась.
- Для проверки ID-B подготовлен и передан владельцу приватный owner-signed APK **CELIKOM 100.38 / versionCode 24025666**.
- APK: `CELIKOM-A1-497-24025666-UPDATE-CENTER-OWNER-CANDIDATE.apk`.
- Package: `pro.celikom.yandex.nativeclonelab`.
- APK SHA-256: `1408d3e30b803eb1b7e2c3bfe966fa0b0adaa1b44fa3d28c3d90c2dc7e7f6706`.
- Размер: 72,609,830 bytes.
- Подпись прежняя, постоянный owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Режим: `UPDATE_EXISTING`; `first_install_authorized=false`; `product_release=false`; `distribution_only=true`.
- Build source commit: `932e1396da0f8c0a3cf7d011d7e4bdcf29f2f601`. Функциональное исправление A1-562: `1fd19932a75be92a308365763a334d01d8888b8d`.
- Owner build [51949667138](https://github.com/manufact-test/nomusic/actions/runs/51949667138) — SUCCESS; artifact ID `17912294881`. Дополнительный owner update-check [51949962113](https://github.com/manufact-test/nomusic/actions/runs/51949962113) — SUCCESS.
- Это подтверждает сборку и подпись, **но не runtime на телефоне**. Redroid guest runtime не был проверен из-за APEX infrastructure failure.
- Владелец получил прямой APK из чата. Факт установки 100.38 пока не подтверждён диагностикой. Не заявлять, что установка или исправление уже проверены.

## 3. Что исправлено в 100.38

A1-562 исправляет ограниченный ID-B сценарий: точная Creator-birth identity сохраняется, а позднее подтверждение Flow принимается только для **того же самого Track**.

- Ожидание допустимо только при точном Creator birth, `scope-at-birth=12` и отсутствии уже наблюдавшегося original Flow emission того же Track.
- Только `PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED` является временным состоянием.
- Конфликт Creator, Source, Wrapper, Track, Album, DataSource, owner/setter, потеря weak reference или истечение TTL должны оставаться fail-closed.
- Ограничения не расширялись: максимум 16 weak-reference pending records, повторная read-only проверка раз в секунду, TTL 90 секунд.
- При каждой проверке до и после чтения повторно подтверждаются Source, Wrapper, Track, Album, реальный DataSource, owner holder и setter epoch.
- MediaSession snapshot, MediaItem, production FileInfo response, название песни и ID соседнего трека не являются источником истины для ID-B.

## 4. Что сделать после получения TXT

**Не менять код до анализа диагностики.** Сначала:

1. Проверить, что TXT относится именно к 100.38: найти `WINDOW_BUILD_VERSION=V24025666`. Если версия другая или поле отсутствует — остановиться и сообщить об этом; не приписывать результат 100.38.
2. Проверить целостность/полноту диагностического файла, session gaps, dropped bytes/events и доступность критических архивов. Не делать выводы по неполному хвосту без оговорки.
3. Выделить первую случайную песню после запуска «Моей волны». Проверить её первый positive Source/DataSource read, Creator birth, сохранение pending, позднее событие original Flow и итоговое потребление pending.
4. Доказать, что Creator/Flow/ID относятся к одному и тому же Source и Track, тому же DataSource и тому же owner/setter epoch. Не склеивать события только по времени, названию, исполнителю или MediaSession snapshot.
5. Проверить, появился ли точный оригинальный подписанный Track ID и корректный A1-512 same-read ID-B join. Отдельно проверить reason-coded counters: consumed, expired, evicted, rejected, weak-reference loss, TTL и конфликты.
6. Посчитать уникальные Period/Track/песни отдельно от повторных callback attempts. Не выдавать десятки повторных callback за десятки отдельных песен.
7. Проверить 10–15 последующих переключений: корректность уникальных ID-B цепочек, отсутствие чужого/соседнего ID и отсутствие конфликтов.
8. Сопоставить результат с предыдущими A1-562 диагностическими TXT и критериями в документах. В отчёте отдельно дать: первая песня PASS/FAIL/UNPROVEN; остальные треки; ошибки/пропуски; полнота файла; итоговый вывод.

Если первая песня получила точный ID только от другого Track, поздний Flow не был доказан, pending истёк/потерял owner или источник оказался неоднозначным — это **не PASS**. Не подменять отсутствие доказательства предположением.

После анализа выдать владельцу короткий и точный результат: заработало ли ID-B на первой песне, чем это подтверждается, что не удалось подтвердить и есть ли конкретная следующая проблема.

**Не начинать новый fix, не повышать versionCode и не собирать следующий APK без отдельного решения владельца после отчёта.** Текущая задача следующего чата — анализ TXT, а не новый цикл разработки.

## 5. Что категорически запрещено менять

### ID-A и пользовательское поведение
- Определение текущей песни, основной/public Track ID, matching, substitution и корреляцию песен.
- `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence` и связанные production actions.
- Пользовательские кнопки, действия, статусы и их production flow.

### Аудио и воспроизведение
- ExoPlayer, Media3, decoder, PCM, Cipher, audio routing/output.
- Playback, queue, Start/Stop, «Моя волна».
- GOLDEN baseline `24025620` и подписанный vendor XAPK.

### Production и другие платформы
- Production FileInfo strict flow, Update Center/OTA internals, auth/accounts.
- Backend/API/admin/server, UI/status/admin.
- Windows, browser extension, website/CMS.
- Signing keys/secrets, Floki/root publication, A1-514 first-install.
- Любые несвязанные изменения CELIKOM.

ID-B остаётся изолированным read-only proof/diagnostic path. Не подключать его к ID-A, audio grants, playback, действиям, статусам, API или UI.

## 6. Как мы собираем и передаём приватный APK — не ломать процесс

**Сейчас сборка 100.38 уже завершена. Ничего повторно не собирать.** Этот раздел — обязательная процедура на будущее, только если после диагностики владелец отдельно разрешит новый APK.

1. Работать только в `main`. Сначала получить реальный HEAD, последние commits, активные Actions и актуальный ledger. Не использовать устаревшие SHA и не перетирать чужие изменения.
2. До правок перечислить точные разрешённые файлы. Проверить все version guards, а не менять только один номер. В предыдущем цикле связанные проверки находились в owner-private workflow, prebuild gate, его тестах, OTA diagnostic test, builder allowlist и owner update-check/A1-511 workflows. Каждый следующий кандидат проверять заново; не копировать слепо список или versionCode 100.38.
3. Любая правка — только минимальная, по конкретному доказанному дефекту ID-B. До сборки пройти py_compile, соответствующие JVM/source tests, Android diagnostic-source compile, полный A1-497 prebuild/diff/rollback gate и protected-scope/audio-core checks. Ничего не отключать и не ослаблять ради зелёного CI.
4. Единственный разрешённый workflow для приватного APK: `.github/workflows/android-a1-497-owner-private.yml`. Сначала должен пройти `validate-private-target-generators`; затем `build-and-deliver`. Оба job обязаны завершиться SUCCESS.
5. Обычный приватный update запускается только из `main` после явного разрешения владельца, финальным commit message marker `[build-only-a1-497]` на файле, отслеживаемом workflow. Не использовать `workflow_dispatch` как обход штатного запуска. **Никогда** не использовать `[first-install-a1-497]` и не включать first-install flags для этого цикла.
6. Режим сборки должен оставаться `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, `CELIKOM_A1_FIRST_INSTALL_PRIVATE=0`, `CELIKOM_A1_DELIVERY_MODE=UPDATE_EXISTING`. Не удалять приложение пользователя и не менять/пересоздавать signing key. Сохранять постоянную подпись; ожидаемый owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
7. При падении остановиться на конкретном failed job/step, прочитать его логи и исправить только доказанную причину. Не пропускать gate, не подменять SHA, не отключать тест, не запускать повторные слепые сборки.
8. После SUCCESS скачать **конкретный artifact именно этого run**, распаковать и проверить один ожидаемый APK, `SHA256SUMS.txt`, `BUILD-PROVENANCE.json` и README. Сверить package, versionCode/versionName, signer fingerprint, install mode, first-install=false, product_release=false, размер и SHA-256. Повторно проверить подпись через apksigner и хэш реального APK после извлечения.
9. Только после всех проверок скопировать сам APK в доступный пользователю файл и дать прямую ссылку на APK в чате. **Не отдавать ZIP artifact, не отправлять пользователя в GitHub Actions, не просить его выполнять ADB/SSH/команды или техническую настройку.** Пользователь только скачивает и вручную устанавливает готовый APK.
10. CI/build success не означает runtime success. Не объявлять исправление работающим, пока не изучена свежая диагностика реального HONOR 50.

### Публичный выпуск — отдельный и запрещённый сейчас процесс

- Не менять Stable manifest, OTA feed, promotion request или customer-stable marker.
- Не запускать protected approval, GitHub Environment approval, Floki root, публикацию или публичный каталог.
- Приватный owner artifact не является релизом.
- Возвращаться к публичному Stable pipeline можно только по отдельному явному указанию владельца после завершения тестирования.

## 7. Что требуется от владельца

Никаких действий в GitHub, ADB или терминале. Владелец присылает в этот чат диагностический TXT с HONOR 50. Следующий чат принимает файл, проверяет его и выдаёт отчёт. До получения файла — ждать.

