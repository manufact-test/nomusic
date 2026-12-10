# CELIKOM Android A1 — подтверждённая работа альбома, диагностика и очистка кода

> **Текущая передача работы:** сквозная карта FileInfo/Cipher, Player controls и diagnostic/export path обновлена в [A1-337](A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md); актуальная точка и следующие действия — в [NEXT-CHAT.md](NEXT-CHAT.md). Этот файл сохраняет исторические доказательства; его старые next-step/HEAD инструкции не переопределяют A1-337 и главный регламент.

> **Приоритет 10.12.2026:** текущие цели, порядок работ и правила определяет [CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md). Технические факты этого документа сохраняются как исторические доказательства, но старые предложения о немедленной APK/диагностике/удалении применять только если они не противоречат главному регламенту. Ручной PASS альбома остаётся принятым; повторять его без регрессии не нужно.

> **Исторический handoff, дополнен 9 декабря 2026.** Текущий статус и инструкции владельцу перенесены в [A1-327 — MAINLINE-1 diagnostic APK delivered / owner capture pending](A1-327-MAINLINE-1-DIAGNOSTIC-APK-OWNER-CAPTURE-PENDING-20261209.md). Основной тестовый трек сейчас — «Как в 2010-м» (Восточный округ — Тотемы и Ямыч), не «Ау». Для текущего короткого диагностического capture VPN не требуется; VPN/сеть проверяются отдельным этапом. Не использовать нижеследующие старые указания о VPN как актуальные инструкции для этого capture.

---

Дата: 9 декабря 2026  
Продуктовый статус: **MAINLINE-1 — первая рабочая версия CELIKOM Android A1**  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## 1. Новое подтверждение владельца: работает не одна песня, а альбом

После фиксации MAINLINE-1 владелец самостоятельно проверил существующий альбом/подборку примерно из 10–20 композиций на своей текущей установке.

Владелец сообщает:

- работает основная ранее проверенная песня «Ау»;
- работают и другие композиции из подборки, в том числе «Метамфетамир»;
- работают пауза и возобновление;
- работают перемотки и возврат назад;
- переключение между композициями не ломает подмену;
- заметных лагов в обычном использовании не наблюдается.

**Это расширенный owner-reported manual PASS на реальной подборке, а не только единичное воспроизведение.** Не заставлять владельца повторно проходить весь альбом ради галочки. Повторять широкую многотрековую проверку нужно только при регрессии или если последующие изменения затронут сам рабочий playback path.

Оговорка для инженерной точности: этот новый результат пока является ручным подтверждением владельца, а не отдельной структурированной диагностической трассой, где каждому этапу каждой песни присвоен correlation ID. Задача следующего этапа — связать уже работающие узлы и получить точное понимание реального пути. Не ставить под сомнение ручное подтверждение и не трактовать отсутствие новых счётчиков как отсутствие звука.

## 2. Единственная рабочая база и checkpoints

MAINLINE-1 остаётся единственной основной базой. Предыдущие BETA — история экспериментов, не альтернативные ветки для продолжения.

### Исходный рабочий артефакт

- APK: `CELIKOM-A1-BETA120-FCK-FILEINFO-RESPONSE-PREFETCH-WAIT-HONOR50-20261209.apk`
- SHA-256: `027deeeecadfec8fdc843741ff782cf5ffb0aac3862e166e38744c951536224c`
- APK source/build commit: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`
- Owner workflow: [48358786906 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48358786906)
- Историческая Draft Release: [untagged-ca1c74cdb371aa270faa](https://github.com/manufact-test/nomusic/releases/tag/untagged-ca1c74cdb371aa270faa), не публиковать.

APK уже подписана и установлена. Её историческое имя не менять, provenance и SHA-256 не переписывать.

### Текущие Git checkpoints

- Последний code checkpoint, из которого собрана рабочая APK: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.
- Текущий branch HEAD на момент handoff: `a1de8903075b7b05c304882f4b6f8a880240055b`. Коммиты после code checkpoint — только документация; рабочие исходники не менялись.
- Перед новой работой обновить branch и проверить это утверждение через git diff/log. Не делать reset к старым BETA.

## 3. Что уже известно о рабочем пути

По последнему owner TXT `CELIKOM-A1-Diagnostics-1796838615659.txt` и исходному коду подтверждена следующая цепочка:

`original Yandex TrackId context → CELIKOM signed Resolve → signed grant + audio Range validation → FileInfoGrantCache → Retrofit Response/FileInfo DTO patch → Cipher marker-key passthrough → штатный MPEG decoder / ExoPlayer → Android AudioTrack`.

В диагностике есть реальный DTO patch, Cipher marker initialization/passthrough и последовательность:

`FILEINFO_RESPONSE_CACHE_HIT → CODEC_CONFIG_MPEG → CODEC_AUDIO_START → PLATFORM_AUDIOTRACK_PLAY`.

Ключевое исправление: если на границе подходящего FileInfo Response нет grant и pending-запроса, Resolve для точного TrackId запускается до возврата исходного DTO; ожидание выполняется не на main thread; затем cache перечитывается для того же TrackId.

Это уже рабочая реализация. Не переписывать её и не подменять альтернативной архитектурой только ради «чистоты».

## 4. Исходные точки для code audit

Исходный code checkpoint: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.

Основной модуль и важные узлы:

- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java` — большой entrypoint, hook registration, response processing, Cipher hook, owner control, playback events и экспорт диагностики.
  - response witness installation: ориентировочно строки 4411–4528;
  - Retrofit Response constructor hook и response processing: 4508–4818;
  - Cipher marker key / pass-through hooks: около 4456–4490;
  - FileInfo DTO patch: около 4807–4818;
  - diagnostic build marker: около 7312;
  - owner export: около 8573–8695;
  - log append/rotation: около 8752–8760.
  Номера относятся к исходному checkpoint и могут сдвинуться после изменений.
- `.../CelikoFileInfoResponsePatcher.java` — структурная замена FileInfo DTO.
- `.../FileInfoGrantCache.java` — cache, pending request, completion, expiry и ownership.
- `.../CelikoCipherPassthrough.java` — пропуск Cipher только для marker key.
- `.../FckResponseConstructorContract.java` и `.../FckResponseBodyContract.java` — поиск и контракт response hook.
- `.../NativeOwnerControlPlane.java` — owner session, signed Resolve, prefetch и выдача grant для Response.
- `.../NativeOwnerSession.java` — локальное зашифрованное owner session storage.
- `.../NativePendingDiagnosticEvents.java` — ранний bounded event buffer.
- `.../DiagnosticFileSnapshot.java` — snapshot/rotation/export диагностического файла.

Проверки, которые обязательно учитывать:

- `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/CelikoFileInfoResponsePatcherTest.java`
- `.../FileInfoGrantCacheTest.java`
- `.../CelikoCipherPassthroughTest.java`
- `.../FckResponseConstructorContractTest.java`
- `.../FckResponseBodyContractTest.java`
- `android/native-yandex-hooklab/tests/test_native_event_diagnostic.py`
- `.../test_native_playback_state_diagnostic.py`
- `.../ci/test_owner_phone_diagnostic_artifact.py`
- `.../ci/test_a1_precontext_diagnostic_buffer.py`

Сначала прочитать реальные файлы и все call sites. Список выше — карта входа, а не разрешение удалять классы по названию.

## 5. Главная текущая проблема — диагностика не даёт полной картины

В исходнике уже есть часть нужных наблюдателей, поэтому не надо бездумно добавлять второй набор таких же событий.

Известная проблема сохранения:

- `ExitCallsiteWitness.java` задаёт `MAX_DIAGNOSTIC_FILE_BYTES = 64 KiB`.
- При превышении лимита файл ротируется через `DiagnosticFileSnapshot.rotate(file, 32 KiB)`.
- `DiagnosticFileSnapshot.rotate` явно пишет `LOG_TRIMMED` и сохраняет только последний участок.
- Экспорт читает snapshot с cap 128 KiB, но это не возвращает байты, уже отброшенные ротацией.
- В последнем owner TXT был `LOG_TRIMMED` и потеря 32,840 bytes предыдущего участка.
- `NativePendingDiagnosticEvents` также имеет ограниченный pre-context buffer и счётчик dropped events.

### Что нужно сделать

1. Разобрать всю существующую систему emit → append → rotate → snapshot → export.
2. Установить, какие именно события/счётчики уже существуют и почему ordered trace не связывает весь путь в одну playback generation.
3. Спроектировать bounded session-based export, который сохраняет целую проверяемую сессию от первого события до экспорта и явно показывает overflow/dropped/truncated counters.
4. Не убирать ограничения размера без замены: бесконечный лог тоже недопустим. Использовать ограниченные сегменты/сессию или другой bounded механизм с доказуемой полнотой в пределах согласованного session cap.
5. Не считать `DROPPED_EVENTS=0` доказательством отсутствия потерь в другом буфере/ротации. Проверять каждый уровень отдельно.

## 6. Сквозная read-only диагностика

Цель — не «добавить побольше логов», а связать уже работающие стадии в один безопасный trace.

Нужен случайный эфемерный `playback_generation_id` / correlation ID, который не раскрывает TrackId и не позволяет восстановить аккаунт или URL.

Для одного поколения связать:

1. оригинальный запрос/контекст текущего трека;
2. prefetch start / cache hit / pending join;
3. signed Resolve start / result;
4. grant parse / signature / expiry / owner epoch validation;
5. audio Range validation;
6. FileInfoGrantCache acquire / pending / complete / fail / get;
7. Response constructor hook match;
8. DTO candidate / patch applied / patch rejected / original fallback;
9. Cipher marker init / pass-through invocation;
10. codec config / codec start;
11. AudioTrack play;
12. playback control events: pause, resume, seek, next, previous, track generation change.

Для каждого события достаточно:
- event name;
- monotonic sequence / elapsed time;
- correlation ID;
- безопасный конечный outcome;
- ограниченный enum reason;
- thread category, если уже доступно.

Не записывать raw TrackId, audio URL, подписанный grant, ключи, токены, email, account identifiers, exception message/stack с чувствительными данными или аудиобайты. Не создавать сетевые запросы ради диагностики.

**Наблюдатели не должны менять playback:** никаких ожиданий, sleep, main-thread блокировок, дополнительных Resolve, перестановки hook order, замены DTO или вмешательства в декодер. Диагностический сбой не должен ломать воспроизведение.

## 7. Порядок работ для следующего чата

### Этап 1 — аудит текущей рабочей архитектуры

- Прочитать NEXT-CHAT, A1-325 и этот A1-326.
- Обновить рабочую ветку и проверить code checkpoint.
- Проследить от регистрации response hook до реального patch и Cipher passthrough.
- Проследить Resolve/cache/grant путь до Response boundary.
- Проследить события codec/AudioTrack и playback controls.
- Найти все места, где появляются диагностические события, как они хранятся и экспортируются.
- Составить таблицу: `узел / реальные callers / роль / runtime evidence / tests / статус`.

Статусы узлов:
- `ACTIVE_REQUIRED` — доказанно входит в рабочую цепочку;
- `ACTIVE_SUPPORT` — необходимая инфраструктура/защита;
- `OBSERVABILITY` — только диагностика;
- `LEGACY_CANDIDATE` — похоже на старый эксперимент, но удалять пока нельзя;
- `UNUSED_PROVEN` — отсутствие использования доказано статически, динамически и тестами.

Никаких массовых удалений на этом этапе.

### Этап 2 — расширить диагностику и исправить полноту экспорта

- Сначала покрыть недостающие связи correlation ID.
- Затем устранить потерю начала сессии в логах.
- Добавить/обновить JVM и ARM13/static tests.
- Проверить, что диагностика не вмешивается в рабочий путь.
- Собрать следующую owner APK с понятным именем MAINLINE-1 (без BETA в новом имени/внутреннем текущем маркере).
- Не менять уже установленную рабочую APK до выдачи новой ссылки.

### Этап 3 — один короткий owner diagnostic capture

Полный альбом повторно проходить не нужно.

После выдачи APK владелец делает короткую сессию на уже известной рабочей установке:
- запустить одну известную песню с заменой (например, «Ау» или «Метамфетамир»);
- дать ей начать играть;
- выполнить паузу/возобновление и одну перемотку;
- при необходимости переключить на соседнюю композицию;
- экспортировать один полный TXT и прислать его.

Это проверка полноты телеметрии, а не повторная приёмка всего альбома. Если лог полностью показывает уже известную рабочую цепочку, не просить владельца снова тестировать все 10–20 песен.

### Этап 4 — классификация и безопасная очистка

На основе source audit + новой полной диагностики:
- закрепить список обязательных узлов FileInfo/Cipher;
- закрепить необходимые fallback/ownership/expiry/range protections;
- сохранить только полезную диагностику;
- отдельно отметить старые PCM, Native Renderer/SampleStream, Child→Factory→DataSource и другие экспериментальные ветки;
- удалять только `UNUSED_PROVEN` небольшими партиями;
- после каждой партии запускать соответствующие unit/static/JVM/ARM13 проверки и проверять отсутствие изменения рабочего пути.

Нельзя удалять код только потому, что его event counter равен нулю: hook мог не зарегистрироваться, событие могло не экспортироваться или сценарий мог не запускаться.

### Этап 5 — финальная чистая рабочая версия

После очистки:
- убрать устаревшие BETA-комментарии и внутренние диагностические названия из нового кода; в частности, проверить `BETA_BUILD`, событие `DIAGNOSTIC_BETA_BUILD` и комментарии, которые всё ещё утверждают, что audio patch не доказан;
- новые диагностические маркеры и имя следующего APK должны отражать MAINLINE-1; сохранить исторический provenance первой APK без изменений;
- зафиксировать новую продуктовую версию MAINLINE-1 без BETA;
- собрать owner APK, передать ссылку на скачивание и ссылку на CI;
- попросить только короткий smoke test уже известной рабочей песни после изменений, затронувших рабочий путь;
- после подтверждения зафиксировать чистый baseline.

### Этап 6 — админка и 3-дневный trial

Не начинать до завершения диагностики и очистки аудиомодуля. Затем подключить существующую админку и уже согласованную серверную логику:
- 3 бесплатных дня при первом «Старт»;
- серверная фиксация начала/окончания trial, без сброса при переустановке;
- проверка entitlement при каждом signed Resolve;
- платный доступ по аккаунту/почте;
- админское продление/отзыв;
- отзыв при возврате платежа;
- реальный платёжный провайдер и подтверждение оплат.

Не создавать параллельную админку или вторую систему entitlement, пока не изучена существующая.

## 8. Обязательные ограничения

- MAINLINE-1 — единственная рабочая база.
- Не начинать новую архитектуру и не возвращаться к старым BETA.
- Не менять FileInfo/Cipher механизм без конкретного воспроизводимого дефекта.
- Не делать массовый рефакторинг огромного `ExitCallsiteWitness.java` одним коммитом.
- Не удалять старые узлы до классификации и доказательства.
- Не менять авторизацию, основной аккаунт, серверный grant contract и текущую установку.
- HONOR 50 / Android 13 — единственная owner test installation; VPN РФ обязателен.
- Не uninstall, не очищать данные, не выходить из аккаунта, не создавать вторую копию Яндекс Музыки.
- Все APK — обновление поверх существующей установки.
- В новом артефакте использовать MAINLINE-1 naming, но не переписывать исторический APK BETA120, его подпись или SHA.
- После каждой сборки дать владельцу прямую ссылку на APK и ссылку на CI run; не говорить «готово», пока сборка не завершена и артефакт не проверен.

## 9. Команда следующему чату

Начинай работу сразу по этапам 1–2. Владелец уже подтвердил план и сообщил о реальной работе альбома из 10–20 песен. Не спрашивай повторно разрешение на аудит, диагностику или очистку доказанно ненужного кода. Не проси снова пройти альбом. Сначала покажи короткую карту реально работающей архитектуры и пробелов телеметрии, затем реализуй недостающую read-only диагностику и полный bounded export. После этого выдай owner APK и проведи один короткий диагностический capture. Чистку начинай только после классификации узлов.

**Главная цель: сохранить уже работающий звук, точно понять его путь, удалить доказанный мусор и получить чистую поддерживаемую MAINLINE-1.**
