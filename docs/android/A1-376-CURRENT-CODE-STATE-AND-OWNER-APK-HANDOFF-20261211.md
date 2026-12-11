# A1-376 — текущая точка, продолжение аудио-задачи и итоговый owner APK

Дата: 11.12.2026  
Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Текущий HEAD ветки: `940751eaa0ab7336b8f5f4f5357252cbd7077397` (docs-only A1-376)  
Последний code HEAD: `39a0c86c317d6ddcf9aa96ca320eecccb168f1d3`  
Последний audio-code commit: `15525331bd6fd005ba2a711c292dc3c1d8e7f4e2` (A1-374)  
Последний code commit: `39a0c86c317d6ddcf9aa96ca320eecccb168f1d3` (A1-375, только static audit)  
Owner-accepted audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## 1. Что владелец принял и что остаётся

A1-369 отклонена. Единственное принятое изменение — кнопка Stop тёмная/нейтральная. **Не перекрашивать её в красный и не переделывать этот цвет.**

Открытые требования:
- Start / Stop / Restore original должны действительно переключать звук на том же треке, а не только менять статус или отправлять команду.
- Статус версии CELIKOM должен относиться к тому же точному Yandex Track ID, что и текущий MediaSession, Resolve/cache и активный publisher source.
- Когда Yandex стоит на паузе, панель и шторка должны показывать «Пауза», а не «Работает».
- «Предложить песню» и «Загрузить версию» в шторке должны помещаться каждая в одну строку.
- Если версия уже approved/pending, повторные Suggest/Upload не должны предлагаться; unknown/checking нельзя выдавать за none.

Не добавлять соседние задачи. Позднее закрытие приложения после установки — monitor-only, не трогать installer/lifecycle без новых доказательств.

## 2. Что добавлено в код после A1-370

Коммиты идут последовательно от A1-371 до A1-375:

### A1-371 — поздний точный Track ID источника
Commit `49865a58316f441335930995eafb94ba62b9669c`.

- В `OriginalSetterLineage` добавлен `latePublisherTrackId`.
- `refreshLatePublisherTrackIdEvidence()` берёт только те же weak references wrapper/track/album из того же source-setter generation, вызывает `StageBAudioEvidence.exactPublisherTrackIdForCreatorOrBeta`, затем повторно проверяет generation и object identity.
- Результат может быть `LATE_EXACT_TRACK_ID_CAPTURED`; это не title/artist guess.
- `ownerCurrentOriginalSourceLink()` различает `SAME_TRACK_SETTER_LATE_ID_STRUCTURAL_ONLY`.
- Добавлен тест позднего разрешения ID.
- Важно: сам `reprepareCurrentOriginalSource()` всё ещё допускает категории `NO_EXACT_SOURCE_TRACK_ID` и `NO_EXACT_SOURCE_TRACK_ID_PENDING` при дополнительных проверках текущего engine/Period/SLOT_B/source. Следующий чат обязан отдельно решить, допустимо ли это для пользовательского переключения, не ослабляя guards.

### A1-372 — единый путь ручного Start и диагностика ожидания grant
Commit `723bba91c8cb04303fe87a8e12f4b0d572aeb905`.

- Вынесен `requestManualCurrentTrackStart()`.
- Если owner уже enabled, ручной Start больше не теряется из-за раннего return.
- Для ручного Start сохраняется pin `NativeCurrentSong.Snapshot` (ID + revision), проверяется тот же snapshot, ожидается grant только для pinned Track ID.
- Добавлены ограниченные события `START_GRANT_WAIT`: REQUESTED / GRANT_READY / NO_PENDING_GRANT / PENDING_TIMEOUT / PENDING_INTERRUPTED / GRANT_UNAVAILABLE.
- При ручном Start не должен отдельно запускаться дублирующий creator-prefetch для того же snapshot; проверить фактическую последовательность по тестам/диагностике.

### A1-373 — self-contained exact-ID check
Commit `bccd9cc998972054bea9034a129ba69ff2ab2aa5`.

- Numeric Track ID проверяется локальным строгим regex `[1-9][0-9]{0,23}`, без зависимости от другого module contract.
- Это техническая корректировка проверки, не доказательство реального переключения.

### A1-374 — запуск позднего resolver перед transport
Commit `15525331bd6fd005ba2a711c292dc3c1d8e7f4e2`.

- `refreshLatePublisherTrackIdEvidence()` вызывается на Stop и Restore до transport, а также перед ожиданием grant и повторно перед reprepare в Start.
- Удалён экспериментальный fallback через selected Timeline MediaItem ID (A1-372); **не возвращать его без нового доказательства и тестов**.
- Владелец ещё не проверял эту цепочку на телефоне. Resolver-вызов и его событие сами по себе не подтверждают, что ID разрешился или что source действительно переключился.

### A1-375 — статический поиск реального player dispatch
Commit `39a0c86c317d6ddcf9aa96ca320eecccb168f1d3` — только CI/static-audit код, аудиологика не менялась.

Результат workflow [#48814016715](https://github.com/manufact-test/nomusic/actions/runs/48814016715): `signed-player-control-static-only` PASS, verdict `STATIC_DIRECT_CALLSITE_CENSUS_ONLY`.

Найден узкий следующий кандидат:
- конкретный Runnable class fingerprint: `4C1E4D651485`;
- его `run()` body fingerprint: `B5F6C653F131`;
- receiver field ID: `41732`, field fingerprint `A4AAD51D3CF7`, owner fingerprint `4C1E4D651485`, type fingerprint `6516C5A9E0D0`;
- конкретный nested interface target: `EC1BB6B65E5E`, 22 in-package implementors; один кандидат `35B15A37FE64` встречается в candidate path и PAUSE, и PLAY/RESUME.

Но `graph_truncated=true`, `path_search_truncated=true`, `runtime_dispatch_proven=false`, `virtual_dispatch_resolved=false`. Это ещё не доказанная цепочка до реального Yandex player. Следующий статический шаг — проследить именно field 41732 / interface target EC1BB6… / кандидат 35B15A…; не сканировать все Runnable-классы и не расширять глобальный список implementors.

## 3. Важная поправка к предыдущему объяснению про source reprepare

Ранее прозвучал слишком уверенный вывод, будто повторная передача того же MediaSource обязательно является no-op. Это **не доказано и формулировку нельзя считать установленной причиной**.

Фактическая цепочка в текущем коде:
1. `reprepareCurrentOriginalSource()` проверяет pinned Track ID/позицию, owner epoch, player/engine, текущий queue SLOT_B, PeriodID и source reference.
2. Затем вызывает сохранённый оригинальный setter `androidx.media3.exoplayer.d` с тем же source и новой bounded position.
3. Hook распознаёт именно этот in-flight owner вызов через `isExactOwnerSourceReprepareInvocation()`.
4. Для него вызывается `NativeEarlySourceLifecycleBridge.prepareExactOwnerSameSourceReprepare()`, которое делает `nativeExoBytes.supersedeSelection()`, после чего выполняется исходный setter через `chain.proceed()`.

Задумка — отозвать старый CELIKOM ALT selection и дать publisher повторно подготовить оригинальный source. Но пока не доказано, что конкретная реализация setter с тем же объектом создаёт новый нужный DataSource/Period и что оригинальные байты реально становятся слышны. Следующий чат должен проследить это по точному signed DEX/source lifecycle и тестам, не объявляя ни no-op, ни успешное восстановление заранее.

## 4. Последние CI результаты и ограничения

- [#48814016715](https://github.com/manufact-test/nomusic/actions/runs/48814016715): A1-375 static-only PASS. Остальные jobs skipped; APK не собирался.
- [#48812509965](https://github.com/manufact-test/nomusic/actions/runs/48812509965): issuer-proxy contract job PASS; disposable ARM13 завершился `METRICA_READONLY_NATIVE_MAIN_NO_GO`. Clone main activity не дошла до resumed (0/25); host native mode-0 hooks и FileInfo requests не наблюдались. Это не доказательство неисправности аудио и не device acceptance.
- [#48812510073](https://github.com/manufact-test/nomusic/actions/runs/48812510073): full x64 module compile job упал из-за `OSError: [Errno 28] No space left on device` при копировании APK в трёх artifact unit tests. Это инфраструктурное исчерпание диска, а не подтверждённая Java compile error. Нужен чистый повтор compile после устранения disk pressure.
- [#48812509918](https://github.com/manufact-test/nomusic/actions/runs/48812509918): отдельный diagnostic module build PASS; не заменяет полный compile текущего owner module.
- Ранее на A1-373 [#48810114767](https://github.com/manufact-test/nomusic/actions/runs/48810114767) полный target module compile PASS, но это до A1-374.
- Нового APK после отклонённого A1-369 нет. Не отправлять старый A1-369 draft как исправленный.

## 5. Следующие действия — строго в таком порядке

1. **Продолжить P0-A, не менять UI наугад.**
   - Проследить, когда `refreshLatePublisherTrackIdEvidence()` реально возвращает `LATE_EXACT_TRACK_ID_CAPTURED`, а когда — NOT_PENDING / LATE_ID_NOT_READY / SOURCE_REFS_UNAVAILABLE / SOURCE_SETTER_CHANGED.
   - Проверить один ID/revision от `NativeCurrentSong` через Resolve, FileInfoGrantCache, response, setter lineage, selected Period/SLOT_B и Start grant.
   - Разобрать, почему A1-370 дал два разных Resolve correlation flow (APPROVED и NOT_FOUND). Не путать correlation token с Yandex Track ID и не запускать speculative duplicate prefetch.
   - Доказать, что Start использует grant того же pinned ID и revision; Stop/Restore — тот же текущий source/track. Не ослаблять PeriodID/queue/source/owner-generation guards.
2. **Закончить статический dispatch audit A1-375.** Разрешить точное поле Runnable receiver и проследить candidate `35B15A37FE64` до реального player action. Если цепочка остаётся ограниченной/неполной — явно зафиксировать, не выдавать её за runtime proof.
3. **Разобрать фактическую повторную подготовку source.** Проверить signed implementation setter, его поведение с тем же MediaSource, supersede старого ALT, повторное создание/выбор Period/DataSource и исходный fallback. Добавить узкие регрессионные тесты на те же самые границы.
4. После P0-A перейти к P0-B: точный version-status для pinned Track ID; единая логика approved/pending/none/unknown и видимости Suggest/Upload при сохранении native guards.
5. После этого P1: отдельное Yandex playback state для PLAYING/PAUSED/BUFFERING/STOPPED; «Отключено» имеет приоритет при выключенном CELIKOM. Затем компактные однострочные действия notification shade, сохранив PendingIntent.
6. Только после всех исправлений — один согласованный owner-test APK: полный JVM/static/Gradle/module/DEX gate; документированный ARM13 NO_GO/manual-owner exception, если он снова возникает; прежний signer и package; UPDATE_EXISTING only; приватный draft, не production release; provenance, SHA256 и короткий RU checklist. Нужен один короткий тест на HONOR 50 на одном треке: Start → Stop → Start → Restore, version status/actions, pause label, notification labels. Не гонять альбом заново, не удалять приложение, не чистить данные и не выходить из аккаунта.

## 6. Не менять

- frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`;
- global `main`, backend/server, installer/lifecycle;
- package `pro.celikom.yandex.nativeclonelab`, owner signer, update mode;
- FileInfo/DTO/Cipher/decoder/AudioTrack/legacy PCM/source-first architecture без отдельного подтверждённого дефекта;
- цвет Stop (тёмный/нейтральный).

Не заявлять «работает», «оригинал восстановлен», «версия найдена» или «готово» по dispatch event, grant, статическому графу или успешному CI. Нужен фактический owner audio/UI acceptance.

## 7. Что прочитать

1. Этот документ A1-376.
2. `docs/android/NEXT-CHAT.md` — этот handoff теперь должен быть первым блоком.
3. `docs/android/A1-370-OWNER-REJECTED-A1-369-AUDIO-IDENTITY-PAUSE-NOTIFICATION-20261211.md` — исходные скриншоты/диагностика и owner acceptance criteria.
4. `docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md` — обязательный регламент.
5. Source files named in sections 2–3 and latest CI logs above.

Первое действие: проверить live branch HEAD; если он всё ещё `39a0c86c...`, продолжить пункт 1 раздела 5. Не начинать проект заново.
