# CELIKOM Android P0 Stop/Start — вариант №2, checkpoint A1-446

**Дата:** 19.12.2026. **Рабочая ветка:** `experiment/android-a1-stop-start-p0-20261219`. **Основную Android-ветку не менять, APK не собирать.** P0 OPEN.

## Что именно проверяем

**Вариант №2:** оставить оригинальный future audio-кандидат Яндекса неизменным, независимо подготовить разрешённый подписанный CELIKOM-кандидат **до выбора**, на **первом открытии ещё не потреблённого N+1** выбрать **один** источник. Не запускать одновременно два декодера, не подмешивать MP3 в уже открытый оригинальный AAC, не останавливать/перематывать текущую песню.

Четыре бинарных критерия (**GO только при всех четырёх**):

1. **G1 — future issuer identity:** подписанный оригинал даёт точную причинную связь `FileInfo @Query TrackId → original Future MediaItem/Track/Album/Edition + same owner Session`, а не догадку по времени или по названию. Это должно быть доказательство будущей песни N+1, отдельно от CURRENT. Две сестринские prefetch-записи не должны смешиваться.
2. **G2 — independently staged approved candidate:** отдельное кэш-хранилище может готовить/проверять подписанный CELIKOM MP3 при **audible Stop** для N+1, не требуя `Selected.same(live.current())`. Кэш остаётся строго связанным с владельцем, exact ID, сроком подписанного grant, версией файла, SHA/длиной, с отзывом при logout, смене аккаунта, устаревшем Session, Next/seek/expiry. Никакой локальный `trackId` или CELIKOM album/edition не заменяет оригинальное издательское удостоверение.
3. **G3 — first-open selection:** существует оригинальный ещё не открытый Child/Factory/DataSource для **этого** N+1 с отдельной exact identity. При первом открытии поздний `Start` выбирает готовый approved CELIKOM **или** штатный original; после first-open никаких замещений источника. Для подписанной версии #120 требуется настоящий class-backed `fB0` ABI и перенос callback/listener/seek/byte-range; старый CC2 Proxy напрямую не подходит.
4. **G4 — current isolation и гонки:** Stop/Start/Next/Prev не трогают current Player/Period, видимый/слышимый трек, не инвалидируют чужую текущую загрузку и не допускают stale grants. Тесты: Stop→N+1 original; Start→N+1 approved CELIKOM; 2–3 последующих approved; быстрые Stop/Start, Next, account switch, expired grant, VPN/offline, first-open выиграл race.

## Что видно **сейчас** в реальных исходниках

| Проверка | Статус | Факт |
| --- | --- | --- |
| One-of-two перед first-open | **Есть архитектурная заготовка** | `NativeDeferredDataSourceFactory` и `CelikomOriginalFB0Factory120` поддерживают одно решение на `DataSource.open()`, с original fallback. Это ещё не доказанная future identity. |
| G1 | **Не доказан** | `ExitCallsiteWitness.rememberFileInfoRequestTrackId` явно записывает `prefetchProven=false`; причина в исходниках — у FileInfo proxy нет exact next-song provenance. `NativeCurrentSong.PublisherFileInfoRevisionCorrelation.claimForNextMetadata` предусмотрен, но текущий hook не создаёт доказанный future request. `PublisherFileInfoRevisionJoin.evaluate` отличает PREFETCH от CURRENT. Подписанный A1-444/445 не нашёл причинную DTO→future source цепь. |
| G2 | **Текущий код не годится** | `NativeOwnerControlPlane.stop()` выключает owner, очищает warm/FileInfo grants и инвалидирует Child/Store. `Native120OwnerApprovedFileStore` имеет **один** `Ready` и требует `Selected.same(live.current())`. Он не может заранее удерживать отдельные файлы для N+1 при Stop. Понадобится новый независимый **staging-only** слой; без воспроизведения до final issuer proof. |
| G3 | **Не доказан для N+1** | `Native120LiveChildFactory120` требует `certifiedCurrentQueueAtFirstOpen`, `exactCurrentOriginalMediaItemForPeriod`, текущий Period; независимый issuer receipt не создаётся реальным caller (A1-445). Использовать этот CURRENT-only gate для future или снимать Album/Edition/Period запрещено. |
| G4 | **Дизайн ограничений есть, runtime нет** | Existing source-first + store защищают от late grant и stale source, но готового future-only прохода нет. Нужен unit/host validation до private phone trial. |

## Чёткая развилка, без бесконечной диагностики

**Шаг №2.1 (сейчас):** source-backed A1-446 `ci/a1_446_dual_future_candidate_feasibility.py` + негативные тесты `ci/test_a1_446_dual_future_candidate_feasibility.py`: автоматически зафиксировать, что текущий Stop убивает signed prefetch; FileInfo request не доказан как future; Store current-only; selector есть. CI read-only, оригинальный pinned XAPK остаётся в отдельном ephemeral signed-census.

**Шаг №2.2 (решающий, прежде чем писать большой runtime):** искать **одну** доказанную оригинальную точку `future FileInfo/MediaItem issuer → future source/Child before first-open`. Нужно не расширять снова общий callgraph, а использовать только конкретный future-производитель и source registry, проверяя exact Java/DEX object identity, оригинальную Edition, active owner Session и ещё не открытый Source. Если такого свидетельства нет, вариант №2 не считать реализуемым на текущих хуках и **переходить к №3**, а не строить кэш/двойной декодер наугад.

**Шаг №2.3 — только при G1/G3 proof:** изолированный staging-only future candidate с двумя вариантами входа (original, CELIKOM), single-choice при first-open, негативные тесты для Stop→Start/first-open/expiry/account/race, компиляция + CI. Не модифицировать Main/Android runtime без доказанного прохода.

**Когда нужна проверка на HONOR 50:** только если signed original + host-bound source evidence + unit/compile подтвердили G1–G4 **на уровне кода**. Тогда подготовить готовое сообщение с commit/tests/risks **для главного чата**, который сам интегрирует и выпустит owner-private APK. Только акустический тест на телефоне подтвердит P0 PASS. **Сейчас на телефоне проверять нечего; никакую APK не выпускать.**

## Уже подтверждённая предыстория

- [A1-441 signed original CI PASS](https://github.com/manufact-test/nomusic/actions/runs/50386917104).
- [A1-444 signed original CI PASS](https://github.com/manufact-test/nomusic/actions/runs/50394166173): 11 DTO-typed methods, 7 source roots, 0 direct typed DTO→source proof.
- [A1-445 signed original CI PASS](https://github.com/manufact-test/nomusic/actions/runs/50394514605): 0 exact DTO field-writer→source-reader join, issuer certification caller отсутствует.
- V1 NO-GO только для текущего подварианта: [A1-P0-V1-FEASIBILITY-DECISION-A1-445-20261219.md](A1-P0-V1-FEASIBILITY-DECISION-A1-445-20261219.md).

**Итог данного checkpoint:** стратегия №2 остаётся **проверяемой гипотезой**, но её нельзя «сразу реализовать» из имеющихся current-only компонентов. Следующий hard gate — actual publisher-proven future binding до first-open; никакие произвольные title/time/trackID угадывания не считаются свидетельством.

## A1-446 — первое подтверждение тестами

**GitHub Actions [#50396257719](https://github.com/manufact-test/nomusic/actions/runs/50396257719) — SUCCESS.** 8 негативных тестов PASS, 16 конкретных source contracts PASS, предыдущие signed A1-442/444 одновременно PASS, только read-only. Вывод анализатора `A1_446_EXISTING_CURRENT_ONLY_PATH_NOT_DUAL_FUTURE_READY`, `ready_for_phone_test=false`, `variant_two_fully_ruled_out=false`, `runtime_or_apk_modified=false`.

**Ключевая проверка G1 пока не пройдена:** реальный `FileInfo` перехват не подтверждает, что request относится к N+1, а `claimForNextMetadata` в existing hook не вызывается. Нельзя достоверно выбирать альтернативу из наличия фонового запроса / будущего Track ID. **G2 пока не пройдена:** current-only signed FileStore отзывается на Stop. **G3/G4 не подтверждены** для future, хотя single-source first-open алгоритм в коде есть.

Этот checkpoint завершает проверку *существующих* компонентов варианта 2. Следующий исследовательский вопрос строго один: удаётся ли получить publisher-proven future request→MediaItem/source **до** first-open на signed оригинале. Без него **не** писать dual candidate runtime и не отправлять в главный чат/на HONOR 50.
