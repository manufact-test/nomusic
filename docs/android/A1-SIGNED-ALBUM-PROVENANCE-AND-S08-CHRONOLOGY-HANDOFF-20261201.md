# CELIKOM Android A1 — подписанный Album provenance и S08 chronology handoff
Дата: 01.12.2026

> **Обновление приоритета 01.12.2026:** этот документ сохраняет результаты Track/Album/S02/S08 и не отменяется, но текущий главный маршрут разработки — восстановление и перенос ChromaSync Factory Proxy → DataSource Proxy. Следующий чат сначала читает [A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md](A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md). Не возвращаться к прежней Album-гипотезе как к единственному плану и не повторять BETA74 диагностику без новой причины.


## 1. Точка сохранения

Репозиторий: manufact-test/nomusic  
Рабочая ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112

Последовательность последних технических коммитов:
- ffbbae469381e5da6b2099d6ce67d4a4d2e55bb7 — исправлена S08 chronology по доказанному Child → Factory вложенному вызову; добавлен bounded read-only аудит Album-происхождения в подписанном DEX.
- 49dc93a16b2089f634c42d20426c3843e419a5b9 — CI guard приведён к фактическому маркеру BETA74 вместо устаревшего BETA73.
- b3c8c1ba4314295a8f28b35d78b94fd8a9b605aa — исправлено регулярное выражение для поиска classes.dex / classesN.dex в новом аудите.

Важно различать:
- Последний подтверждённый Android runtime/source baseline: 1fab69ed64c83f393879b4d0fb94bf1b0eb79604 (BETA74).
- Новые коммиты после него меняют только read-only audit/test/CI. Runtime Android-код не менялся; новый owner diagnostic APK не экспортировался и владельцу не выдавался. Отдельные CI jobs могут собирать временный lab module внутри ephemeral runner без публикации бинарника.
- Текущий кодовый checkpoint перед этим handoff-документом: b3c8c1ba4314295a8f28b35d78b94fd8a9b605aa. После документационных коммитов HEAD ветки будет новее.

## 2. Что доказано на данный момент

### Результат Honor 50 BETA74 NAV94

- Тест «Как в 2010» завершён, приватная диагностика CELIKOM-A1-Diagnostics-1796119480164.txt просмотрена. Не коммитить и не публиковать её.
- В двух целевых сессиях S01 и S03–S07 = SAME_SELECTION; S02 и S08 = MISSING.
- В обеих сессиях есть один source-qualified Child callback и MANY source-qualified Open/positive Read callbacks.
- Причина SETTER_ALBUM_WRAPPER_TOKEN_ONLY установлена: исходный signed Media3 setter androidx.media3.exoplayer.d.e(Sl6,long) получает Source и start position, а не Album. CELIKOM отдельно разрешает Track/Album из Wrapper scope. Beta fallback возвращает пару {Track, Wrapper} как token и передаёт этот token в поле с названием album. Это не ошибка mapping аргументов Yandex.
- Обе сессии имеют scopeAtBirth=13 / FLOW_NO_ALBUM_13, без позднего Flow witness. Поэтому albumAtBirth отсутствует. Нельзя переименовывать Wrapper token в настоящий Album.

### Подписанный DEX census — подтверждённый результат старого успешного аудита

Источник: workflow #46663309471, SUCCESS, pinned publisher-signed XAPK Yandex Music 2025.10.4 #120.1gpr, 16 подписанных split APK.

Ключевые числа:
- Track model: 54 поля; одно поле типа Album; два accessor field-read.
- В методах, определённых внутри Track model, найдено одно Album-typed write instruction внутри constructor method, но 0 записей на this, 0 записей из Album-параметра, 0 copy-method writers и 0 other writers. Этот census не доказывает отсутствие внешних reflective writes.
- Verdict: NO_OTHER_TRACK_ALBUM_WRITERS_FOUND.
- Отдельный статический анализ copy-path: метод-кандидат читает Album field исходного Track и передаёт Album-типизированный аргумент в Track constructor, но не найдено записи Album argument/source Track Album в поле нового Track. Не считать это доказанным способом заполнения Album.
- Это вывод только по подписанному DEX и конкретному классу/полю. Не делать более широкого утверждения о невозможности runtime reflection или внешней сериализации без отдельного доказательства.

### Child → Factory chronology — доказано

Тот же signed DEX census #46663309471:
- точное определение Child method уникально;
- точное определение Factory method уникально;
- Child method содержит ровно один прямой callsite точной Factory;
- Factory имеет два direct caller/callsite по всему DEX;
- Child method static;
- Child hook entry естественно происходит до прямого Factory call.

Следовательно, реальная вложенная последовательность хуков:
CHILD_ENTRY → FACTORY_ENTRY → FACTORY_RETURN → CHILD_RETURN.

Правильная классификация — CHILD_ENTRY_RETURN. Старое требование ENTRY_CHILD_RETURN было обращено. Это не повод ослабить S08: мы исправили только неверное предположение о порядке вызовов. Все Album, Descriptor, Source, Open, positive Read и Renderer identity gates остаются строгими.

## 3. Что добавлено в код

В ffbbae...:
- NativeSourceBatchTrace теперь принимает доказанную nested chronology CHILD_ENTRY_RETURN.
- Java regression проверяет правильный вложенный порядок и по-прежнему отвергает невозможные варианты Factory Entry → Child → Factory Return и Child после Factory Return.
- В audit_native_selected_item_handoff.py добавлен inspect_signed_child_factory_album_path(): ограниченный read-only анализ точных Child, Factory, Descriptor builder и Descriptor constructor методов; типы полей и provenance Album/MediaItem; аргументы Factory; типы receiver для Album field reads.
- В отчёт не выводятся private field/method names, значения полей, media IDs, URL, DataSpec, токены, аккаунты или аудио.

В b3c8... исправлен DEX filename regex. До этого новая функция не находила classes.dex из-за двойного экранирования. Поэтому не использовать незавершённый/старый запуск #46669122752 как результат нового Album-path аудита.

## 4. CI — что проверено и где смотреть

- Renderer JVM regression [#46669566002](https://github.com/manufact-test/nomusic/actions/runs/46669566002) — SUCCESS на коммите 49dc93a. Java fail-closed regression suite и статические guards прошли. Первый запуск [#46669122670](https://github.com/manufact-test/nomusic/actions/runs/46669122670) падал только на устаревшем CI assertion, который ждал BETA73 marker; assertion исправлен на фактический BETA74 marker, повторный запуск зелёный.
- Предыдущий Track/Album census [#46663309471](https://github.com/manufact-test/nomusic/actions/runs/46663309471) — SUCCESS; его числа приведены выше.
- Новый расширенный signed Album-path audit [#46669740070](https://github.com/manufact-test/nomusic/actions/runs/46669740070) — на момент подготовки handoff выполняется. Это главный результат, который следующий чат должен открыть и проверить.
- Новый signed native selected-item → Exo descriptor audit [#46669740016](https://github.com/manufact-test/nomusic/actions/runs/46669740016) — на момент handoff выполняется.
- Старые запуски на ffbbae могут быть отменены/неполными после последующих исправлений. Авторитетные повторные запуски — те, что привязаны к b3c8... и последующим документационным коммитам. Если push документов запустит новые run IDs, использовать самый новый запуск на текущем HEAD.
- Зелёный JVM не доказывает runtime identity или audio replacement. Никакого APK/phone/audio verdict из этих CI не выводить.

## 5. Главная исследовательская задача

Не пытаться снова «добыть» Album из scope-13 Track: для целевого рождения Track нет Album, а Wrapper token — не Album.

Теперь нужно проверить, существует ли настоящий Album отдельно в следующем подписанном объектном пути:

Child MediaItem (Of6) → Factory third argument (mu3) → Descriptor builder → Descriptor (QAa) → оригинальный Source.

Расширенный аудит должен дать:
- Album field reads и receiver type: MediaItem / Descriptor / Factory argument / Track / Wrapper;
- передачи Album как typed argument и typed return;
- provenance третьего Factory argument mu3 — может ли он происходить из поля конкретного MediaItem;
- ограниченный census полей типов Album/Track/Wrapper/MediaItem/Descriptor на выбранных владельцах.

Интерпретация:
- Если настоящий Album найден на MediaItem/Descriptor path, проследить его до того же exact selected Child/Source/Descriptor без title/ID/latest/global lookup.
- Если Album отсутствует и там, не придумывать его. Тогда следующая точка — полный жизненный цикл Descriptor/MediaItem и фактический выбранный Source; установить, требуется ли Album вообще для корректной identity/edition proof или другой штатный объект несёт edition.
- Любое неизвестное/неоднозначное/потерянное weak reference = UNKNOWN/FAIL-CLOSED, не PASS.

## 6. Как теперь работаем — обязательный процесс

Владелец потребовал широкую пакетную доказательную работу, а не цикл из десятков APK по одной случайной строчке.

1. До изменений собрать 8–20 разных, взаимодополняющих, опровержимых гипотез в одну матрицу. Группы:
   - A — exact issuer / Track / Album / edition / epoch;
   - B — создание, поля и жизненный цикл Descriptor;
   - C — Child / Factory / MediaItem / Source;
   - D — DataSpec / byte ranges / duration / seek;
   - E — active MediaPeriod / renderer и отсечение prefetch false positives;
   - F — Next / Previous / repeat / seek / cancellation.
2. Для каждой гипотезы указать ID, точку, критерий PASS/FAIL/UNKNOWN, конкретный источник доказательства, exact selected Source join и следующий шаг.
3. Максимально использовать pinned signed-DEX, уже существующие read-only hooks и bounded JVM tests. Не плодить сотни новых горячих hooks.
4. Все identity joins — по точному object reference и текущей source epoch. Не по title, publisher ID alone, последнему Track, глобальному/последнему Album или предположению по имени поля.
5. Сразу тестировать положительные и отрицательные случаи: wrong Track/Source/Wrapper/MediaItem/Descriptor, duplicate epoch, weak-reference loss, conflicting Album, derived Child item.
6. Исследовать несколько независимых гипотез одним CI/DEX проходом. Не просить владельца устанавливать APK после каждой мелкой проверки.
7. Только после полной доказательной цепи — один консолидированный source change, полный JVM + native Android 13 ARM13 CI и, если действительно требуется, один owner diagnostic APK. До этого исходный Yandex playback остаётся нетронутым.
8. В каждом handoff сохранять матрицу гипотез, коммиты, CI run IDs, результат и точку остановки.

## 7. Неизменные ограничения

- Архитектура: только штатный Yandex ExoPlayer. CELIKOM должен в перспективе заменить его source до prepare/decode, а не запускать второй player.
- Запрещены отдельный плеер, PCM/AudioTrack, эквалайзерный обход, микширование, два таймлайна, поздняя подмена после старта, manual seek и audio routing mutation.
- Никаких grant admission, prepare/decode workaround или Source-first promotion без полного доказательства.
- S02 и S08 не ослаблять и не помечать PASS по одному лишь Child/Factory/Open/Read совпадению.
- SOURCE_FIRST=NOT_CONNECTED; SEEK=NOT_VERIFIED; same native item to decoder не доказан.
- Не удалять данные и не переустанавливать Honor 50. Если позднее будет одобрен APK — только UPDATE_EXISTING, не fresh install.
- Не коммитить приватные phone TXT, не выводить URL/tokens/account/audio.
- Не публиковать draft releases. Сохранить BETA72 draft 464042823, BETA73 draft 464465520, BETA74 draft 464547390; все остаются private/unpublished.
- Не трогать main/stable, Windows, OTA, backend, production и архив BETA48. Не переносить audit-only коммиты в production.

## 8. Точка старта следующего чата

1. Прочитать этот документ, затем NEXT-CHAT.md и A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md.
2. Открыть #46669740070 и #46669740016; дождаться конечных статусов, изучить JSON output и logs. Не пересобирать APK.
3. Если #46669740070 завершился ошибкой — найти точную причину в job logs, исправить только bounded audit/test и повторить. Не менять runtime source.
4. Сопоставить результаты с census #46663309471 и решить, где может существовать отдельный реальный Album.
5. Продолжить широкую пакетную матрицу source-first доказательств, не повторяя старые гипотезы и не запрашивая новую установку на телефон без необходимости.

Главная мысль: мы уже доказали, почему scope-13 Track не даёт настоящий Album, и почему S08 ошибочно проверял порядок Child/Factory. Следующий шаг — не очередная попытка подставить Album в Track, а аудит независимого Album/edition provenance в точной цепочке Child → MediaItem → Factory → Descriptor → Source.
