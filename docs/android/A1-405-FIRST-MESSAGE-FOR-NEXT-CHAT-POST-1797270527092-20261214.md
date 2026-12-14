# CELIKOM Android A1-405 — единое ТЗ для следующего чата
Дата создания: 14.12.2026
Последнее обновление: 15.12.2026

> **Это единственный актуальный стартовый документ.** Следующему чату достаточно прочитать его целиком. Три исходных исследования и owner TXT уже сохранены в GitHub; ниже сведены их выводы. Остальные документы — архив доказательств, открывать их повторно не требуется, кроме точечных проверок по ссылкам из этого ТЗ.

**Цель:** закрыть две связанные, но технически разные проблемы и только после этого собрать **одну** общую owner-signed APK для HONOR 50:
1. Для части собственных песен в «Моей волне» не появляется точный Publisher Track ID, поэтому CELIKOM не может проверить наличие версии.
2. После background / pause / screen lock / unlock / возврата в приложение или повторного открытия панели CELIKOM снова показывает поиск/проверку уже известной песни.

Статус сейчас: **PARTIALLY IMPLEMENTED / NOT ACCEPTED.** Lifecycle fix внесён в runtime; актуальный test-only regression suite повторно прошёл на code/test checkpoint `f0df773`. Расширенный read-only audit оригинального Yandex Music также завершился SUCCESS, но оба доказательных звена для безопасного Publisher Track ID по-прежнему не закрыты. Новая combined APK после runtime changes НЕ собиралась; HONOR 50 acceptance отсутствует.

**Последний проверенный code/test checkpoint (15.12.2026):** `f0df773af9a97da6a8859e88f635ed10e8babaf5`. После него добавлены только docs-only handoff/evidence commits; live HEAD перед дальнейшей работой нужно проверить заново. Последние Android runtime changes остаются на `c27dda9e748a18367239f4b87671072a18d00f2d`; после него runtime не менялся. Audit-only код обновлён в `afc533f912ab3f65cd9b3536caf857b42ac42ed6`, а `f0df773` меняет только комментарий workflow для повторного запуска тестов. Actions #49400835112 — read-only producer audit SUCCESS; #49401006152 — полный test-only regression SUCCESS на `f0df773`. Owner APK workflow #49401006169 — SKIPPED штатно; APK не собиралась.

## 1. Репозиторий и неизменяемые условия

- Repo: https://github.com/manufact-test/nomusic
- Единственная рабочая ветка: `experiment/android-a1-405-combined-owner-honor50-20261214`
- Последний коммит с Android runtime/source changes: `c27dda9e748a18367239f4b87671072a18d00f2d` — runtime checkpoint, не путать с live HEAD.
- Последний проверенный source/test HEAD перед docs-only handoff updates: `f0df773af9a97da6a8859e88f635ed10e8babaf5`; актуальный live HEAD проверить при старте следующего чата.
- `afc533f912ab3f65cd9b3536caf857b42ac42ed6` — только расширение read-only audit script; `f0df773af9a97da6a8859e88f635ed10e8babaf5` — только workflow-comment trigger. Ни один из этих коммитов не меняет Android runtime.
- После документационного checkpoint `c82ee7dc8ff6f34c102867f2604bdc1640170534` добавлены пять основных коммитов: lifecycle implementation (`21f1200`), signed-source audit (`200f325`), сохранение pending FileInfo при suspension (`a8121bb`), исправление audit/test (`35a9a07`), расширение MediaMetadata field-writer audit (`c27dda9`). Позднее добавлены только audit tooling (`afc533f`) и workflow trigger (`f0df773`); Android runtime после `c27dda9` не менялся.
- Перед любым новым runtime изменением снова проверь live HEAD и рабочее дерево.
- Последняя owner APK была собрана из source commit `4886bafff7df748e8fa6ba4f37fb25f84ba01c72`; это не новый фикс.
- Song-status и Account / Passport ветки **уже объединены**. Повторный merge, новая ветка и изменение исходных веток запрещены.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Постоянный owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Установка только `UPDATE_EXISTING`. Не удалять CELIKOM или Яндекс Музыку, не очищать data/cache, не делать logout и не менять Android accounts.
- Account / Passport P0 уже включён в combined branch. Его не переписывать; только сохранить и прогнать регрессии.

**Последняя имеющаяся APK (НЕ считать исправлением):**
- Actions: https://github.com/manufact-test/nomusic/actions/runs/49347304331, attempt #2 SUCCESS.
- Artifact: `celikom-a1-405-honor50-apk`, ID `16786169726`.
- Source commit: `4886bafff7df748e8fa6ba4f37fb25f84ba01c72`.
- SHA-256: `6205e15090a4989ea06c5697e840496db24bb17672b9bc294589f3dd80320298`.
- Размер: 71 987 180 байт; versionCode `24025542`.
- Это диагностическая combined APK. Owner acceptance отсутствует. Не собирать её повторно и не выдавать за новый результат.

## 2. Что доказано по Publisher Track ID

Исходный owner TXT: `CELIKOM-A1-Diagnostics-1797270527092.txt`; SHA-256 `59a4262aa79b96a4280280b8a15d0f018b62d39885ea273e0d6a884cf4fe3e47`. Raw TXT уже разобран и доступен в Library; **не коммитить его в репозиторий и не просить владельца загрузить его повторно**.

Главные факты:
- 16 последовательных revisions; только 4 оригинальных FileInfo capture — rev2, rev4, rev8, rev10. **Все 4 захвата успешно привязались** к своим revisions.
- Rev11–16 подряд не имеют FileInfo capture и BOUND; presence HTTP для них не стартовал.
- Rev4 ждала FileInfo 9003 мс. Rev16 при owner export оставалась WAITING 11569 мс с `NO_EXACT_PUBLISHER_TRACK_ID`.
- 29 presence checks пропущены из-за отсутствия exact Publisher ID; 7 начатых HTTP-запросов завершились, 3 callback применены, 4 stale callback корректно отброшены. Backend не является причиной отсутствия ID.
- 37 `NO_MATCH / NO_UNIQUE_CANDIDATE` означают отсутствие уникального кандидата для привязки, а не 37 потерянных правильных FileInfo ID.
- Rev2 и rev8 имеют одинаковый MediaSession digest, но разные Publisher digest. **MediaSession ID нельзя использовать вместо Publisher Track ID.**
- Вывод: для ряда текущих playback revisions оригинальный FileInfo API вообще не вызывается в наблюдаемом hook path. Поэтому точный Publisher ID неоткуда привязать. Это upstream identity/provenance gap, а не задержка WebPanel или CELIKOM API.

### Три исследования, уже сохранённые в GitHub

1. **Owner diagnosis:** `A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md` — полный разбор 16 revisions и owner TXT.
2. **FileInfo / prefetch provenance:** `A1-405-ORIGINAL-FILEINFO-PREFETCH-PROVENANCE-AUDIT-20261214.md`, Actions #49305133013 SUCCESS. Аннотация `FileInfoApi @Query(trackId)` доказывает смысл параметра на API boundary, но не доказывает, к какой текущей песне относится запрос. Ynison queue/currentPlayableIndex и Timeline Window не дали безопасного source join.
3. **Signed source → MediaSession:** `A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md`. Первичные и follow-up scans #49358465287 / #49384712084 завершились SUCCESS. Последнее расширение — Actions [#49400835112](https://github.com/manufact-test/nomusic/actions/runs/49400835112), audit source `afc533f912ab3f65cd9b3536caf857b42ac42ed6`. Повторно проверены 254 355 signed DEX methods: шесть прямых `MediaSession.setMetadata()` calls в пяти producer methods. На depth 3 остаётся один typed `MEDIA_ITEM` identity edge, но он не связан доказанно с выбранным original source setter / generation / PeriodID и той же MediaSession metadata revision. Расширен trace всех 7 writer methods / 10 write sites одного поля `MediaMetadata`; 5 producer reads. Writer value paths раскрыты до framework API: `MediaController.getMetadata()` и `Parcelable.Creator.createFromParcel()`. Найдены 4 same-receiver field joins, но ни один не имеет unique final writer или write-dominates-read; typed Track/MediaItem/source identity в writer values отсутствует, а upstream writer caller levels 1–2 не дали общего typed identity edge. Семантический join `tCa(String)` → annotated FileInfo `@Query(trackId)` также не найден. Verdict остаётся `PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN`; exact source-to-MediaSession proof — **NOT PROVEN**.


Остаются два самостоятельных доказательных пробела:
- связать конкретный original Track/MediaItem и выбранный source generation / current PeriodID с **той же самой** выбранной MediaSession metadata revision;
- доказать, что original creator `tCa(String)` для произвольных песен семантически несёт именно тот Publisher Track ID, который передаётся в FileInfo `@Query(trackId)`. Наличие числовой строки само по себе этого не доказывает.

**Следующий узкий source pass:** не повторять общий 254k-method scan — он уже завершён в #49400835112. Продолжить только по двум найденным точкам: (а) единственный typed `MEDIA_ITEM` edge на depth 3; (б) конкретное поле `MediaMetadata` и его 7 writer methods / 10 write sites. Проследить, какой именно `MediaController` instance возвращает `getMetadata()`, к какой selected MediaSession он относится, как этот объект проходит через writer field и попадает в конкретный `MediaSession.setMetadata()` call и CELIKOM metadata sequence/revision. Параллельно проследить depth-3 MediaItem до actual original source setter, source generation и live PeriodID. Четыре field joins сами по себе недостаточны: у них нет unique final writer / write dominance. Отдельно доказать семантику creator `tCa(String)` против annotated FileInfo `@Query(trackId)` на положительных captures. Никакого bind без обеих доказанных связей.


Запрещено:
- подменять Publisher ID значением MediaSession ID;
- связывать по title/artist, queue order/index, времени, «первому кандидату» или одному callback;
- выставлять `prefetchProven=true` без прямого доказательства;
- использовать `currentPublisherTrackIdForUi()` как достаточное доказательство для `setPublisherTrackId()`;
- ослаблять revision, ownerEpoch, session, generation и stale-response guards.

Если точный source proof не найден — не делать unsafe bind. Записать конкретное отсутствующее звено и оставить fail-closed поведение. Не выдавать UI-маскировку за исправление Publisher ID.

## 3. Lifecycle / повторный поиск: текущий статус после runtime changes

Исходный дефект был подтверждён source audit: onActivityResumed() запускал refreshCustomerSongStatus(false), cache имел TTL 15 секунд, а открытие новой WebPanel добавляло дополнительные refresh-входы. Поэтому уже известная песня могла снова показывать поиск после возврата.

### Что уже изменено в runtime

Изменения находятся в существующей combined branch:

- 21f120011e3020ce537e0d5df770f4f5fe9ec253 — основной lifecycle fix.
- a8121bbb887d75a406cd38d86a631d65f2db2dfe — сохранение pending exact FileInfo handoff при временной suspension MediaSession.
- 35a9a0737ff8002a0c87f9710663272344d76a8e — исправление тестовой проверки после refinement.
- Текущий runtime/source checkpoint после последующего read-only audit: c27dda9e748a18367239f4b87671072a18d00f2d.

Реализовано:

1. Из onActivityResumed() удалён автоматический refreshCustomerSongStatus(false). Возврат Activity синхронизирует и публикует текущее состояние, но сам по себе не запускает presence HTTP.
2. Убран refresh из updateDiagnosticButtonStatus(), из NativeCelikomWebPanel.onPageFinished() и из обычного JS startup WebPanel. Повторное открытие панели должно гидрировать уже имеющийся native snapshot.
3. Удалён 15-секундный TTL для уже подтверждённого статуса. Повторное использование статуса привязано к той же exact selected MediaSession instance, metadata sequence, revision, Publisher Track ID и ownerEpoch.
4. In-flight request и callback дополнительно проверяют MediaSession object и metadata sequence. При смене контекста старый callback отклоняется с MEDIASESSION_CONTEXT_CHANGED.
5. Если выбранная MediaSession временно становится inactive и другой активной session нет, состояние переводится в sessionSuspended: последняя известная песня, Publisher ID и presence status сохраняются, но Suggest/Upload блокируются.
6. При повторной активации той же session suspension снимается без создания новой song revision. При выборе другой MediaSession даже с идентичными metadata вызывается observeNewSession(): создаётся новая revision, Publisher ID и presence status старой session не переносятся.
7. Pending exact FileInfo handoff сохраняется при временной suspension. При реальном release или смене выбранной session старые pending requests удаляются.
8. Если нет активной selected MediaSession, presence refresh пропускается с NO_ACTIVE_SELECTED_MEDIASESSION. Это fail-closed поведение.

### Проверки после изменений

- Actions #49383298703 — SUCCESS, test-only regression run на commit 35a9a073.
- Java: 244 current-song/state cases PASS.
- Trace/correlation/privacy/dedup/buffer: 90 cases PASS.
- Diagnostic policy: 9 cases PASS.
- Strict Yandex Track ID links: 16 cases PASS.
- FileInfo proxy interface resolution: 4 cases PASS.
- Embedded WebPanel scenarios — PASS.
- A1-405 status/trace contract — 12 tests PASS, включая test_lifecycle_hydration_preserves_same_identity_without_research.
- Сохранённые A1-392/A1-393/A1-396/A1-397 и Account/Passport regression checks в этом run также прошли.
- Промежуточный test-only run #49382921936 после refinement завершился FAIL; причина была в устаревшей границе поиска теста. Проверка исправлена в commit 35a9a073, после чего #49383298703 прошёл полностью.
- Предыдущий audit #49384712084 — SUCCESS на runtime/source checkpoint `c27dda9`.
- Последний расширенный read-only producer audit [#49400835112](https://github.com/manufact-test/nomusic/actions/runs/49400835112) — SUCCESS на audit code `afc533f`; 254 355 signed DEX methods, writer framework API symbols раскрыты, verdict всё ещё `PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN`.
- Полный актуальный test-only regression workflow [#49401006152](https://github.com/manufact-test/nomusic/actions/runs/49401006152) — SUCCESS на code/test checkpoint `f0df773`; прошли Java compile/state/trace tests, embedded WebPanel scenarios, A1-392/A1-393/A1-396/A1-397 regressions, A1-405 status/privacy/owner-artifact contracts и Account/Passport regressions.
- Owner APK workflow [#49401006169](https://github.com/manufact-test/nomusic/actions/runs/49401006169) — SKIPPED штатно: push не содержал `[build-only-a1-405]`, ручной `workflow_dispatch` не запускался. APK не собиралась и artifact не создавался.

Важно: test-only PASS не равен проверке на HONOR 50. После lifecycle changes новая combined APK не собиралась. Предыдущая owner APK из Actions #49347304331 остаётся старой диагностической сборкой и не содержит этих runtime changes.

### Что ещё не подтверждено

- В последнем owner TXT есть только ACTIVITY_PHASE=CREATED/STARTED/RESUMED; реальных PAUSED/STOPPED и полного background→resume цикла в нём нет.
- Поэтому новый suspend/resume path пока подтверждён кодом и regression tests, но не реальным повторным тестом владельца на HONOR 50.
- Не добавлять disk persistence. После настоящего process death нельзя восстанавливать Publisher ID без новой exact identity/owner proof.
- Lifecycle fix не решает missing Publisher Track ID для ревизий, где original FileInfo API вообще не вызывается.

Следующему чату не нужно заново писать lifecycle fix с нуля. Сначала проверить live HEAD и diff. Test-only suite уже прошёл на code/test checkpoint `f0df773` (Actions #49401006152); если после него менялись только документы, использовать этот PASS. Если менялись Android source или tests — повторить suite на новом HEAD. Затем исправлять только обнаруженные реальные дефекты. После закрытия Publisher ID proof lifecycle-проверка на HONOR 50 остаётся обязательной частью финальной приёмки.

## 4. Пошаговое ДЗ следующему чату

Выполняй именно в этом порядке. Не проси владельца повторно собирать тот же TXT и не выпускай промежуточную диагностическую APK.

### Шаг 1 — подготовка
- Проверить live HEAD, branch, diff и последние Actions. Последний проверенный source/test HEAD перед документационными коммитами — `f0df773af9a97da6a8859e88f635ed10e8babaf5`; после него добавлялись только docs-only commits. Текущий live HEAD обязательно считать заново. Последний Android runtime/source checkpoint — `c27dda9e748a18367239f4b87671072a18d00f2d`. Между ними только audit tooling / workflow changes, не runtime. Если HEAD изменился — определить, что именно изменилось, прежде чем продолжать.
- Убедиться, что работа идёт в существующей combined branch; не создавать ветки и не делать merge.
- Test-only suite прошёл на code/test checkpoint `f0df773`: Actions #49401006152 SUCCESS. После него в ветке были только docs-only commits. Если live HEAD и исходники/tests не менялись — не тратить время на дублирующий запуск; после новых runtime/test changes повторить regression suite до дальнейших шагов. Не запускать owner build только ради проверки.
- Прочитать этот документ. Остальные три исследования уже сведены сюда; открывать исходный файл только для точечной проверки доказательства.

### Шаг 2 — закрыть Publisher ID proof gap
- Не повторять общий 254k-method scan: latest audit #49400835112 уже завершил его. Начать с одного typed `MEDIA_ITEM` identity edge на depth 3 и одного поля `MediaMetadata`, которое читают прямые producer methods.
- Продолжить trace всех 7 writer methods / 10 sites: предыдущий audit уже раскрыл framework value sources `MediaController.getMetadata()` и `Parcelable.Creator.createFromParcel()`. Теперь доказать identity конкретного `MediaController` и его selected MediaSession, точный MediaMetadata object/field, а также связь единственного depth-3 MediaItem с original source setter / source generation / live PeriodID. Четыре same-receiver joins не являются доказательством: `unique_final_writer=false`, `write_dominates_read=false`.
- Доказать, что тот же самый MediaMetadata instance из writer path передаётся в конкретный MediaSession.setMetadata() call и соответствует именно выбранной MediaSession metadata sequence / CELIKOM snapshot revision. Параллельные callbacks, title/artist, mediaId equality, queue index и близость по времени не являются доказательством.
- Отдельно проверить семантику creator tCa(String) против annotated FileInfo @Query(trackId) на положительных FileInfo captures (rev2/4/8/10). Наружу выводить только MATCH / DIFFERENT / UNAVAILABLE и salted/opaque digests.
- Только если обе связи доказаны, создать provenance receipt и привязать ID через существующий CURRENT_CUSTOMER_SONG.setPublisherTrackId(pinned, exactId, ownerEpoch) с revalidation до и после bind. Существующий FileInfo путь оставить fallback.
- Если static analysis не доказывает object identity, добавить узкий read-only runtime witness с opaque per-process object tokens и exact source/session/metadata/revision generations; raw IDs и object identities не экспортировать.
- При отсутствии proof не угадывать и не ослаблять gates. Сохранить fail-closed поведение и записать конкретный blocker.

### Шаг 3 — проверить уже внесённый lifecycle fix, не переписывать его вслепую
- Если после code/test checkpoint `f0df773` менялись Android source или tests, повторить test-only suite на текущем live HEAD и убедиться, что lifecycle contract, Java state tests, embedded WebPanel и retained regressions PASS. Если после него только docs-only commits — использовать уже подтверждённый PASS #49401006152.
- Проверить в актуальном source diff, что resume, button update, WebPanel pageFinished и JS startup не запускают presence refresh сами по себе.
- Проверить сохранение статуса для той же MediaSession instance + metadata sequence + revision + ownerEpoch после временной suspension и снятие suspension при возврате той же session.
- Проверить, что новая MediaSession с теми же metadata создаёт новую revision и не наследует Publisher ID/status предыдущей session.
- Проверить, что старые callback и FileInfo handoff отклоняются при настоящем release, смене session, ownerEpoch или track; временная suspension не должна преждевременно уничтожать точный pending FileInfo handoff.
- Не возвращать 15s TTL и не добавлять disk persistence. Если тест или source audit найдёт дефект — исправлять точечно, сохранить fail-closed CTA.
- Реальное подтверждение pause/background/lock/unlock выполнить владельцем на HONOR 50 только после выпуска единственной финальной combined APK.

### Шаг 4 — обязательные регрессии
**Publisher identity / song status:**
- 16 revisions: 4 FileInfo capture + 6 подряд без FileInfo; rev4 late FileInfo 9+ секунд; rev16 WAITING.
- Один MediaSession digest при разных Publisher IDs; повторный media digest не должен переносить Publisher ID.
- My Wave ↔ native album, A→B→A, быстрые 4–6 переключений, медленные переключения и pause→next.
- stale FileInfo, старый HTTP callback после смены трека, ownerEpoch change, две активные sessions, ambiguity, same-ID metadata revision.
- отсутствие версии, pending, approved; CTA fail-closed до exact identity и допустимого presence result.

**Lifecycle:**
- background→resume меньше и больше 15 секунд;
- screen lock→unlock;
- pause→resume той же песни;
- открыть/закрыть/снова открыть CELIKOM panel;
- Activity recreation без process death;
- MediaSession setActive(false)→true и release, если эти события можно воспроизвести;
- настоящий track change во время background;
- owner/session switch и настоящий process restart.
- Для неизменной identity: revision, Publisher ID, ownerEpoch и presence status не меняются; нет видимого повторного «поиска» и нет лишнего presence HTTP из lifecycle.
- Для реальной смены трека/владельца: старый cache инвалидируется, новая проверка выполняется один раз, старые callback не применяются.

**Технические gates:**
- Java / Node / Python tests, Gradle, WebPanel scenario tests, song-status contracts, Account / Passport P0 regressions.
- Android 13 Redroid install/foreground launch, package/signature/provenance checks.
- Frozen audio baseline и поведение оригинальной Яндекс Музыки не меняются.
- Не считать CI/Redroid PASS доказательством HONOR 50 acceptance.

### Шаг 5 — одна APK
Только после доказанного Publisher ID решения, lifecycle fix и полного PASS всех применимых gates:
- использовать существующий workflow `.github/workflows/android-a1-405-owner-build-only.yml`;
- собрать ровно один combined owner-signed APK и один artifact `celikom-a1-405-honor50-apk`;
- сохранить Account / Passport P0 fix;
- проверить source commit, Actions run/attempt, APK SHA-256, размер, package, versionCode, owner signer;
- установка только `UPDATE_EXISTING`;
- никаких дополнительных/приватных/оригинальных APK, GitHub Release или Draft Release.

Если Publisher ID proof не закрыт, не выпускать APK как «готовую»: указать точный blocker и продолжить source-level работу.

### Шаг 6 — проверка владельцем
На HONOR 50 проверить:
- 4–6 собственных песен подряд в My Wave, включая те, что раньше зависали;
- обычные песни без версии;
- быстрые/медленные переключения, My Wave↔альбом;
- пауза, сворачивание, блокировка экрана, разблокировка, возврат, reopen панели;
- статус не стартует заново на той же песне, но корректно меняется на другой;
- кнопки Suggest/Upload не активируются на неоднозначной или старой identity;
- оригинальный звук Яндекс Музыки и Account / Passport prompt не регрессировали.

Не удалять приложения, не очищать данные/cache, не выходить из аккаунтов. **A1-405 считается ACCEPTED только после явного PASS владельца на HONOR 50.**

## 5. Первое сообщение для нового чата

Скопируй следующее сообщение целиком:

Продолжаем CELIKOM Android A1-405. Работай только в существующей ветке `experiment/android-a1-405-combined-owner-honor50-20261214` репозитория `manufact-test/nomusic`. Не создавай ветки, не делай повторный merge: song-status и Account / Passport P0 уже объединены.

Единственный актуальный документ с полным ТЗ: [`docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md`](https://github.com/manufact-test/nomusic/blob/experiment/android-a1-405-combined-owner-honor50-20261214/docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md). Прочитай его целиком и выполняй пошагово. Не создавай новые документы без необходимости: в этом handoff уже собраны статус, исследования, точные blockers и план.

Текущая точка:
- Последний проверенный code/test checkpoint: `f0df773af9a97da6a8859e88f635ed10e8babaf5`. После него добавлены только документационные коммиты; при старте проверь текущий live HEAD и продолжай в этой же ветке.
- Последний Android runtime/source checkpoint: `c27dda9e748a18367239f4b87671072a18d00f2d`. После него Android runtime не менялся; `afc533f` — только read-only audit script, `f0df773` — только workflow trigger.
- Lifecycle fix уже реализован в runtime commits `21f1200` и `a8121bb`; pending exact FileInfo handoff при временной suspension сохраняется.
- Test-only regression suite прошёл на code/test checkpoint `f0df773`: Actions [#49401006152](https://github.com/manufact-test/nomusic/actions/runs/49401006152) SUCCESS. После этого в ветке были только документационные коммиты.
- Последний read-only signed producer audit: Actions [#49400835112](https://github.com/manufact-test/nomusic/actions/runs/49400835112) SUCCESS. Он нашёл один typed `MEDIA_ITEM` edge на depth 3, но не доказал связь с выбранным source setter / generation / PeriodID и той же MediaSession metadata revision. Раскрыты writer value paths через `MediaController.getMetadata()` и `Parcelable.Creator.createFromParcel()`, но typed Track/MediaItem/source identity в этих values не найден. Verdict: `PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN`.
- Owner build workflow #49401006169 был SKIPPED штатно. Новая APK НЕ собиралась. Последняя существующая APK — старая диагностическая сборка из #49347304331; она не содержит lifecycle runtime changes и не считается исправлением.

Что делать дальше:
1. Сверить live HEAD и изменения после `f0df773`. Не повторять уже пройденные тесты без изменения исходников.
2. Продолжить только узкий source proof, без повторного общего 254k-method scan: проследить exact depth-3 `MEDIA_ITEM` edge до original source setter / source generation / live PeriodID; проследить конкретный `MediaController` instance, его selected MediaSession, `getMetadata()` result, writer field и тот же object в `MediaSession.setMetadata()` / CELIKOM revision. Четыре same-receiver joins не доказывают уникального writer или dominance.
3. Отдельно доказать, что creator `tCa(String)` для произвольных песен несёт тот же semantic Publisher Track ID, что annotated FileInfo `@Query(trackId)`; сверить positive FileInfo captures. Если обе связи не доказаны — никаких guessed binds, оставить fail-closed и записать конкретное отсутствующее звено.
4. Lifecycle fix не переписывать с нуля. Сохранять same-session state при background/pause/lock/unlock/reopen, сбрасывать его только при реальной смене session/track/owner. Не добавлять polling, новый observer/source/endpoint, disk persistence или дополнительные Yandex запросы.
5. Сохранить Account / Passport P0 и frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Не менять package, signer, backend, Firebase, payments, original Yandex Music или рабочий звук. Не ослаблять revision, ownerEpoch, session, generation и stale-callback guards.
6. Только после доказанного Publisher ID решения, lifecycle verification и полного PASS технических gates собрать ровно одну combined owner-signed APK существующим workflow `.github/workflows/android-a1-405-owner-build-only.yml`. Только `UPDATE_EXISTING`; не удалять приложения, не чистить data/cache, не выходить из аккаунтов. Проверить package `pro.celikom.yandex.nativeclonelab`, постоянный owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, source provenance и SHA-256.
7. После сборки пройти Redroid Android 13 install/foreground gate, затем отдать APK владельцу для проверки на HONOR 50: собственные песни в My Wave, быстрые/медленные переключения, обычные песни без версии, pause/background/screen lock/unlock/reopen, отсутствие повторного поиска на той же песне, корректное обновление на другой песне, fail-closed buttons, исходный звук и отсутствие Account/Passport prompt.

Не объявляй A1-405 завершённой до явного PASS владельца на HONOR 50. Не выпускай промежуточную APK, Draft Release или несколько вариантов. Если exact source proof не находится — не маскируй это UI-правкой и не выпускай сборку как готовое исправление.

## 6. 2026-12-15 follow-up — proof blockers and owner-build packaging

This addendum supersedes earlier §5 statements about the current owner diagnostic's ability to observe source/Period and TCA creator identity. Documentation only: no Android runtime/source change and no APK build occurred in this follow-up.

A GitHub compare from runtime checkpoint `c27dda9e748a18367239f4b87671072a18d00f2d` to the research checkpoint `978582248d2c09c5ad9f3fe891f1ad6f9be4d48b` is 39 commits ahead and lists only seven changed files: the owner-build workflow, the status-latency test workflow, the two signed-source audit tools, and three documentation files. No Android app runtime/source file changed after `c27dda9`. The later commits in this addendum are also documentation/workflow-only.

### 6.1 Current owner diagnostic: positive FileInfo captures do not include a TCA join

The Library diagnostic `CELIKOM-A1-Diagnostics-1797270527092.txt` contains FileInfo capture/bind events for revisions 2, 4, 8 and 10. The exported `publisher_digest` values are:

| Snapshot revision | `publisher_digest` | FileInfo capture/bind | `prefetch_proven` | TCA creator join |
|---:|---|---|---:|---|
| 2 | `9747666b6fea8d0a` | yes | 0 | not observed |
| 4 | `c3a0a599a73b4075` | yes | 0 | not observed |
| 8 | `1746f5ae77d34ff8` | yes | 0 | not observed |
| 10 | `de25ecc9ea925aa5` | yes | 0 | not observed |

The same diagnostic reports `AUDIO_NATIVE_TCA_CREATOR_HOOK=NO_HOOK`. The generic Track-wrapper hook is registered, but the exact creator-owner scope is not. Consequently there is no per-revision `tCa(String)` digest, creator Track object token, or same-Track comparison for any of the four positive FileInfo captures. These captures prove the FileInfo-side capture/bind only; they do not prove the tCa-side semantic link.

Earlier owner diagnostics with the TCA hook registered reported aggregate `ISSUER_ASYNC_CREATOR_BOUND` / `ISSUER_TRACKID` counts. They are not per-revision joins. The existing `StageBAudioEvidence.issuerTicketMatchesCreator` path compares the creator key against unscoped issuer observations within a time window; it does not attach the FileInfo query value to the same Track object. Do not treat those historical counters as proof for revisions 2/4/8/10.

### 6.2 Historical static evidence still does not close tCa ↔ FileInfo identity

The NAV37 signed-source audit, Actions [#44349835364](https://github.com/manufact-test/nomusic/actions/runs/44349835364), found a `TRACK_FIELD` origin category for the tCa constructor string, but did not prove the same object through the original source setter: `direct_tca_constructor_to_lca9_same_object_count=0`, `exact_tca_constructor_to_lca9_same_object_proven=false`, and `tca_constructor_to_lca9_via_field_proven=false`.

The signed FileInfo API provenance audit, Actions [#44568989076](https://github.com/manufact-test/nomusic/actions/runs/44568989076), established the `trackId` annotation on FileInfo/DownloadInfo, but not a same-Track source join: 21 upstream field-writer callsites, `same_formal_track_id_field_path_count=0`, and no typed Track caller at the exact intermediate field writer. The annotation name alone is not semantic source proof.

### 6.3 Current MediaSession audit: exact joins remain open

The read-only signed producer audit, Actions [#49400835112](https://github.com/manufact-test/nomusic/actions/runs/49400835112), found:
- five MediaSession producer methods, seven metadata-field writer methods and ten writer sites;
- `MediaController.getMetadata()` value origins, but no proof of the concrete MediaController receiver's selected MediaSession;
- competing metadata-field writers, including `getMetadata()` and `Parcelable.Creator.createFromParcel()`; the writer does not dominate the read and there is no unique final writer proof;
- one typed depth-3 `MEDIA_ITEM` edge: caller token `ba2e9f9cf849929d` to callee token `612d87030ce047ac`, argument position 1. The depth-2 field value flows to `c9b4a0f46919f22b`, but no Track/source-setter/PeriodID identity is established from that path.

The audit already decoded 254,355 method bodies. Do not repeat that general scan. Any next static pass must be limited to the known producer methods and the exact depth-3 edge/callers.

A deeper read of the same run's raw summary adds an important qualification:
- The `MediaController.getMetadata()` return is written to the tracked metadata field at writer sites in methods `40f2579e639959cf`, `d659c17a32e4bf6a`, `beab4e920ad4fd30` and `fc09e5c56de6d2f7`.
- The four `MediaSession.setMetadata()` argument paths read that field from `MediaMetadataCompat` new-instance receivers. The same-instance writer/read pairs reported for those reads are `createFromParcel()` writes at PCs 662→667, 748→753, 166→171 and 175→180.
- No same-instance join from a `getMetadata()` return to those setter argument reads was reported. The candidate joins still have `write_dominates_read=false` and `unique_final_writer_for_read=false`.
- The audit does not record the `MediaController` receiver identity or the `MediaSession.setMetadata()` receiver identity. It therefore cannot identify which selected session the controller belongs to.

This does not prove that no runtime path ever forwards controller metadata; it means the observed static evidence does not establish that path and currently points to competing Parcel-based field writes. Do not infer a getMetadata→setMetadata object identity join from the shared field descriptor.

### 6.4 Owner-build packaging regression: required private targets are omitted

Before commit `2c679e09b3d2b2dd86f87410c86994bbf6f829bc`, the current `.github/workflows/android-a1-405-owner-build-only.yml` built the CELIKOM module before downloading the pinned signed XAPK and contained no private target-generation step. The runtime's existing read-only hooks load generated classes such as `PrivateTcaTrackCreatorTarget`, `PrivateNativeQueueSlotTarget`, `PrivateNativeActivePeriodTarget`, `PrivateNativePlayerPeriodTarget`, `PrivateNativeCurrentMediaItemTarget` and `PrivateOriginalChildSourceTarget`; these classes are not checked into the repository.

The current owner diagnostic confirms the consequence:
- `AUDIO_NATIVE_TCA_CREATOR_HOOK=NO_HOOK`;
- `AUDIO_ORIGINAL_CHILD_COROUTINE_HOOK=NO_HOOK`;
- renderer hooks `LIVE_QUEUE_SLOT_B`, `PLAYER_PERIOD_AT_AUDIO_READ`, `CURRENT_MEDIAITEM_SOURCE`, `CURRENT_MEDIAITEM_LOGICAL_ID` and `LIVE_PERIOD_ORIGINAL_SOURCE` report `NO_HOOK`.

The older `android-a1-metrica-init-state-observer-arm13.yml` still contains the historical target-generation sequence, but it is tied to the older branch. The generator scripts and `test_lca9_tca_birth_origin.py` are present in the current branch.

The existing A1-405 owner-build workflow has now been updated in commit `2c679e09b3d2b2dd86f87410c86994bbf6f829bc`: it downloads/verifies the pinned signed XAPK before module compilation, generates the six existing read-only TCA/source/Period targets, checks that all six are packaged in the module DEX, and removes the ephemeral generated source files. This is build-time target restoration, not a new audio source or endpoint.

Actions [#49408895819](https://github.com/manufact-test/nomusic/actions/runs/49408895819) completed SUCCESS. The `validate-private-target-generators` job passed Python compilation plus 16 TCA-generator unit tests and 4 active-period-target unit tests. The `build-and-deliver` job was SKIPPED: the actual signed-XAPK target-generation step and APK/package checks have not run in this research stage. Thus the current owner diagnostic still has no new runtime evidence; do not infer that the missing hooks are already active. Do not trigger the owner APK build during this research stage.

### 6.5 Narrow read-only witness design if static proof remains inconclusive

If the targeted static pass cannot prove the joins, the feasible witness is an in-memory, fail-closed identity join using opaque object tokens only:

1. MediaSession path: reuse the existing `installReadOnlyCurrentSongMetadata()` hook on `MediaSession.setMetadata()`. It already captures the exact `session` receiver and `candidate` metadata object, increments that session's metadata sequence, and updates the CELIKOM snapshot revision through `publishCurrentCustomerMediaSession()`. Add only a read-only `MediaController.getMetadata()`/session-token witness: assign opaque tokens to the controller, returned metadata object and session token; compare the returned metadata object by `==` with the exact `candidate` passed to the selected session's `setMetadata()`, and compare the controller token with that selected session's token (or underlying binder identity). Emit the join with the existing metadataSequence/revision/ownerEpoch. If the returned metadata object and setter argument are the same object, that proves it survived the intervening writer-field path without needing to log or inspect the private field value.
2. Source path: use the six existing private queue/period/current-MediaItem/original-child targets now wired into the owner-build workflow; when that build is eventually authorized, correlate the exact MediaItem object token with the selected original source setter, source generation and live PeriodID.
3. Publisher ID path: use the exact TCA creator target now wired into the owner-build workflow; correlate the creator's Track object token and `tCa(String)` digest with the FileInfo `@Query(trackId)` digest at each positive capture (revisions 2/4/8/10). A string/time-window match without the same Track token remains insufficient.

A source review found that the exact per-revision FileInfo context already exists. `ExitCallsiteWitness.rememberFileInfoRequestTrackId()` creates a `NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request` containing the query ID, its digest key, weak MediaSession reference, ownerEpoch, metadataSequence, songRevision, callbackSequence and metadataCallbackSequence. It is recorded with `prefetchProven=false` and is the source of the existing per-revision `FILEINFO_CAPTURE` events. However, the proxy hook calls `STAGE_B_AUDIO.onPublisherAnnotatedTrackId(raw)` before creating this Request; Stage B therefore sees only an unscoped string observation and uses the time-window matcher.

The narrowest TCA/FileInfo witness does not need another API hook: pass the already-created exact Request to Stage B and reconcile it with the existing `WrapperBirth` (creator Track object + `tCa(String)` key) and existing `noteExactIssuerTicketAtSelectedSource()` source link. Require exact publisher-string equality, the same MediaSession object, ownerEpoch, songRevision and metadataSequence, plus the same creator Track/wrapper/Album/source object identities. Emit only per-revision digest and opaque identity-token outcomes. This is a feasible reuse of existing hooks/state, not a new Yandex request, endpoint, polling loop or disk store. It is not implemented yet and must remain fail-closed.

The witness must not log raw IDs, private vendor symbols, URLs or account data; must not use `equals()`/`hashCode()` as identity; and must not add polling, song sources, endpoints, disk persistence or extra Yandex requests. It may use only the existing diagnostic output and bounded in-memory opaque tokens/digests.

### 6.6 Decision and next bounded stage

- Publisher Track ID remains **UNPROVEN / NOT BOUND**. Keep the existing fail-closed behavior.
- Do not change Android runtime, audio behavior, Account/Passport P0, package, signer, backend or revision/session/generation guards in this stage.
- Do not build or export an APK. No new branch, merge, Release or Draft Release.
- Next: (a) only inspect intra-method identity flow in the already-known producer methods and the exact depth-3 methods. A depth-4 reverse-caller lookup without a precomputed xref would still require decoding all DEX method bodies again; do not run that broad pass. If it cannot be answered from the known methods, use the existing read-only source/Period hooks after target generation. (b) implement and test the per-revision TCA/FileInfo join by passing the existing `PublisherFileInfoRevisionCorrelation.Request` into Stage B and reconciling it with the existing `WrapperBirth`/source link; keep it diagnostic-only and fail-closed. (c) determine whether the controller/session join can be proven statically; otherwise add the narrow read-only `MediaController.getMetadata()`/session-token object witness by reusing the existing `MediaSession.setMetadata()` hook. The target-generation workflow is restored and its pure unit tests pass, but its actual XAPK generation/package gate has not run. Do not trigger `build-and-deliver` until the proof decision and technical gates are complete. Final APK remains gated on proof and the complete technical checks, followed by explicit HONOR 50 PASS.
