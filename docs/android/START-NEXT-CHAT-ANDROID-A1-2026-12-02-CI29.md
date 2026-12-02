# CELIKOM Android A1 — продолжение разработки

Продолжаем **CELIKOM Android A1**. Это прямая передача от предыдущего чата. Не начинай исследование с нуля и не повторяй завершённые проходы.

## Репозиторий и baseline

- GitHub: `manufact-test/nomusic`
- Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Последний code/analyzer/workflow checkpoint: `f82806de9301d02e78405e58017486840fcd6196`. Сначала проверь фактический HEAD: после него добавлен документационный handoff-коммит.
- Runtime baseline: BETA74 `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- BETA48 NAV68 — единственная подтверждённая акустическая подмена. Архив не трогать.

## Обязательно прочитай

1. `docs/android/NEXT-CHAT.md`
2. `docs/android/A1-170GPR-CI29-SOURCE-RENDERER-BOUNDARY-TRACE-20261202.md`
3. `docs/android/A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md`
4. `docs/android/A1-OWNER-STANDING-AUTHORIZATION-20261202.md`
5. `docs/android/A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md`

## Последняя точка — CI #29

Workflow #46887870068 завершился красным **только из-за ошибки summary validator**: `KeyError: 'dynamic_owners'`. Сам анализатор скомпилировался и прошёл focused tests, пять подписанных ARM64 split проверены, шесть DEX просканированы, 230 533 метода обработаны. Sanitized artifact #15607792063 успешно сохранён. Не называй CI полностью успешным, но и не выбрасывай его результаты: отчёт пригоден для дальнейшего анализа.

**Не скачивай заново тот же Yandex #170gpr и не запускай повторный полный скан, пока не исчерпан artifact #15607792063.** Владелец уже дал постоянное разрешение на обычные технические действия; повторно разрешение не спрашивать.

## Что нового доказано

- Для `Lo4y.c(Lxfs;, Ljgv;, Lwzi;)Lnro;` найден ровно один прямой caller: `Llky.invokeSuspend`, ordinal 361.
- Wzi-аргумент этого вызова в том же методе без перехода через branch приходит из `Lo4y.d(Ljgv;)Lwzi;`, ordinal 359.
- `Lo4y.d` читает поле `Lw010` из `Ljgv` по тому же opaque field token, который записывает `Ljgv.<init>`.
- Это статический producer/caller bridge. Реальное coroutine execution и соответствие `Ljgv/Lw010` текущему выбранному треку не доказаны.
- `Lwmi` — конкретная Yandex source wrapper реализация с внутренним `Lumi` timeline state и `Lvmi` Wzi-related state. Полная цепочка `Lwmi → Lumi → Lexc/Lavn → Ls93.M0` одним identity witness пока не доказана.
- Top-level Yandex Q9j router injection в Lyzt и Lal8 inner factory lookup → source call доказаны статически.
- В шести DEX нет определений AndroidX Media3 MediaSource/MediaSource.Factory/DataSource/DataSource.Factory; named DASH/HLS/RTSP/SmoothStreaming factory class references не являются доказательством выбранного adapter.
- M0 и setter используют один engine delegate, но same-object Wzi от M0 до setter не найден.
- Статический Lnro → period → DataSource путь подтверждён локально, но не присоединён к активному child composite source. Strict decoder/renderer-facing pre-decoder boundary не доказан.

## Что делать дальше

1. Проверь фактический HEAD и состояние ветки. Ничего не сбрасывай и не переписывай историю.
2. Разбери artifact #15607792063 точечно. Не печатай весь 54-МБ JSON; читай только нужные разделы.
3. Исправь summary validator: поля `focused_trace.dynamic_owners` нет в схеме. Добавь schema-level тест; не маскируй настоящие ошибки.
4. Продолжи `Llky.invokeSuspend → Lo4y.d → Lo4y.c`: coroutine state, происхождение `Ljgv`, поле `Lw010`, связь с выбранным текущим Track.
5. Разбери raw traces `Lal8.c`, `Lm98.i`, `Lxkw.Q`, `Lwmi.<init>`: concrete class-object origin, MIME/provider selection. Не принимай на веру прежнюю таблицу selector 0/1/2/3/4 — докажи по инструкциям.
6. Отдельно продолжи M0 → setter same-Wzi identity и поиск строгой renderer/decoder prepare границы.
7. Не выбирай hook и не собирай APK, пока не доказана цепочка selected Track/Wzi → setter → Factory → DataSource → pre-decoder boundary.

## Неизменные ограничения

- Один штатный Yandex player; только source-first подмена до decoder prepare.
- Никакого второго player, PCM/AudioTrack, собственного декодера, позднего mixing, ручных часов/seek или ослабления Track/MediaItem/queue identity.
- ChromaSync Proxy пока dormant.
- BETA74 и BETA48 NAV68 сохранить.
- Не устанавливать APK на телефон самостоятельно, не чистить данные, не удалять пользовательские данные, не публиковать публично, не менять main/stable, production, Windows/OTA/backend.
- Рутинное разрешение владельца уже есть. Не спрашивай его заново перед обычным анализом, CI, правками кода или приватной сборкой.

**Цель — не очередная пачка диагностических APK, а доказанная source-first цепочка и одна осмысленная приватная тестовая сборка, когда для неё действительно будут основания.**
