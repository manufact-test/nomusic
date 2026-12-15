> **Execution handoff superseded on 15.12.2026.** The current first message and complete task for the next chat is now `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md`. This file remains the prior handoff and evidence history; do not use its older runtime checkpoints as current state.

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

## 5. Первое сообщение для следующего чата

Скопируй следующее сообщение целиком:

Продолжаем CELIKOM Android A1-405. Работай только в существующей ветке experiment/android-a1-405-combined-owner-honor50-20261214 репозитория manufact-test/nomusic. Никаких новых веток, повторных merge или параллельных APK. Song-status и Android Account / Passport P0 уже объединены.

Сначала полностью прочитай два документа:
1. docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md — единственный актуальный handoff и полное ТЗ.
2. docs/android/A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md — полный статический аудит, точные proof gaps и новый addendum от 15.12.2026 по AOSP Android 13 Binder/Parcel.

Проверь live HEAD, чистоту рабочей директории и текущую ветку. Последний известный runtime/code-test checkpoint остаётся f0df773af9a97da6a8859e88f635ed10e8babaf5 / runtime checkpoint c27dda9e748a18367239f4b87671072a18d00f2d. После них были документационные изменения; не предполагай, что HEAD всё ещё равен старому SHA. Не переключайся на другие ветки.

### Что уже сделано

- Lifecycle fix реализован в runtime commits 21f1200 и a8121bb; pending exact FileInfo handoff при временной suspension сохраняется.
- Test-only regression suite прошёл: Actions #49401006152 SUCCESS на code/test checkpoint f0df773.
- Signed producer audit прошёл: Actions #49400835112 SUCCESS. Общий аудит 254 355 DEX methods уже выполнен; повторять его нельзя.
- Зафиксированы пять producer methods, семь metadata-field writer methods, десять writer sites; источники writer values включают MediaController.getMetadata() и Parcelable.Creator.createFromParcel(). Ни один writer не доказал оригинальную Track/MediaItem/source identity.
- Известен только один typed depth-3 MEDIA_ITEM edge: ba2e9f9cf849929d → 612d87030ce047ac, argument 1; depth-2 путь к c9b4a0f46919f22b не доказывает Track/source setter/PeriodID.
- Положительные owner FileInfo captures для snapshot revisions 2/4/8/10 существуют, но TCA creator hook в тех захватах отсутствовал: AUDIO_NATIVE_TCA_CREATOR_HOOK=NO_HOOK. Это не доказательство tCa ↔ FileInfo для этих ревизий или произвольных песен.
- В коде уже есть PublisherFileInfoRevisionCorrelation.Request с query ID/digest, weak MediaSession reference, ownerEpoch, metadataSequence, songRevision, callbackSequence, metadataCallbackSequence и prefetchProven=false.
- Установлено, что proxy hook сейчас передаёт в Stage B только raw String до создания Request. Из-за этого Stage B использует unscoped/time-window matching.
- В commit 2c679e09b3d2b2dd86f87410c86994bbf6f829bc восстановлена генерация шести private read-only TCA/source/Period targets. Actions #49408895819: unit tests генераторов SUCCESS (16 TCA + 4 active-period). build-and-deliver SKIPPED; реальная XAPK generation, DEX inclusion и APK/package checks ещё не выполнялись.
- Исследован точный Android 13 AOSP tag android-13.0.0_r1. Java object identity MediaMetadata не переживает Binder/Parcel. MediaSession.Token сохраняет Binder endpoint; MediaController.getSessionToken().equals(selectedSession.getSessionToken()) — корректная проверка принадлежности controller к session. Подробности и исходники находятся во втором документе.
- Никакой новой runtime-реализации per-revision TCA/FileInfo join пока нет. Новая APK не собиралась. A1-405 не принят.

### Что нужно сделать дальше

1. **Не повторять широкую диагностику.** Работай только с известными producer methods, единственным depth-3 edge ba2e9f9cf849929d → 612d87030ce047ac (arg 1), depth-2 c9b4a0f46919f22b и уже найденными writer sites. Не запускать повторный 254k-method scan или depth-4 reverse-caller scan, который снова потребует полного декодирования DEX.

2. **Исправить передачу FileInfo evidence в Stage B.** В месте ExitCallsiteWitness.rememberFileInfoRequestTrackId() сначала создаётся точный PublisherFileInfoRevisionCorrelation.Request, затем этот же объект Request передаётся в Stage B. Убрать путь, где Stage B получает только raw String через onPublisherAnnotatedTrackId(raw) и сопоставляет его по временному окну. Не создавать второй Request и не реконструировать контекст по времени.

3. **Сделать строгий read-only per-revision join.** Сопоставлять Request с существующим WrapperBirth (creator Track object + tCa(String) key) и существующим noteExactIssuerTicketAtSelectedSource() source link. Обязательные условия:
   - weak MediaSession из Request жива и это точная выбранная MediaSession instance;
   - controller.getSessionToken().equals(selectedSession.getSessionToken()) для controller, участвующего в metadata path;
   - ownerEpoch, metadataSequence, songRevision, callbackSequence и metadataCallbackSequence соответствуют текущему request/revision и не устарели;
   - exact query trackId == exact tCa(String) creator key в памяти;
   - тот же Track object, wrapper, Album и source object chain;
   - тот же source generation и live PeriodID;
   - ровно один кандидат;
   - повторная проверка всех ссылок и ревизий непосредственно до и после любого candidate bind.
   - prefetchProven=false означает только «prefetch не доказан», а не «доказан current». Для положительного результата отдельно нужен current selected-source/generation/PeriodID witness. Доказанный prefetch никогда не авторизует текущий трек.

4. **Правильно учитывать Binder/Parcel.** Не требовать MediaMetadata Java == между объектами по разные стороны Binder. Android 13 MediaController.getMetadata() получает Parcelable-копию; MediaSession.setMetadata() копирует вход через Builder до Binder, а system-server MediaSessionRecord копирует ещё раз. Local == допустим только между двумя ссылками, наблюдаемыми в одном app-process segment без нового Parcel round-trip. Если getMetadata() result локально передан в setter, можно доказать только это local reuse. Для session identity использовать framework Token.equals(), который сравнивает UID и Binder endpoint; не использовать Token object == и не полагаться на hashCode alone.

5. **Связать metadata revision с CELIKOM snapshot.** Переиспользовать существующий installReadOnlyCurrentSongMetadata() hook на точном MediaSession.setMetadata() receiver. Он должен сохранять точный setter event, per-session metadataSequence и публикацию CELIKOM snapshot revision. Если используется getMetadata() readback, фиксировать controller token и metadataSequence до/после getter; при смене session/sequence/owner результат UNAVAILABLE. Не заменять отсутствующую identity связь title, artist, mediaId, content equality или близостью по времени.

6. **Покрыть тестами положительные и отрицательные сценарии.** Обязательны: корректный same-session/current-source join; другой Binder token при том же UID и одинаковых метаданных; prefetch true; prefetchProven=false без current-source proof; stale callback и mismatch каждой revision/epoch sequence; смена session/generation/PeriodID; повторный ID у другого Track object; неоднозначные кандидаты; GC weak references; Request раньше WrapperBirth и наоборот; suspension/resume; MediaMetadata Parcel clone; MediaMetadataCompat local cache и compat Parcel round-trip. Любой mismatch — fail-closed, без bind.

7. **Не переписывать lifecycle fix.** Сохранить same-session state при background/pause/lock/unlock/reopen, сбрасывать его только при реальной смене session/track/owner. Не добавлять polling, observers, новые song sources, endpoints, disk persistence или дополнительные Yandex requests.

8. **Не трогать frozen/защищённые компоненты.** Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261. Сохранить Account / Passport P0, package pro.celikom.yandex.nativeclonelab, owner signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, backend/Firebase/payments, original Yandex Music, рабочий звук и все revision/ownerEpoch/session/generation/stale-callback guards. Не удалять приложение, не чистить data/cache и не менять аккаунты.

9. **Учитывать blocker runtime evidence.** Новые TCA/source/controller-token hooks отсутствуют в старом owner diagnostic APK. Чтобы получить новые реальные runtime evidence, нужен APK с диагностическим witness, но действующее указание владельца запрещает промежуточную APK. Поэтому до отдельного явного решения владельца допустимы только source review, host/unit tests и документация. Не запускать build-and-deliver и не собирать APK самовольно. Когда source/unit этап завершён, чётко сообщить, что runtime proof заблокирован запретом на diagnostic APK, и запросить отдельное решение: разрешить один временный diagnostic APK либо согласовать один combined candidate APK с witness. Не подменять отсутствие runtime evidence статическими тестами.

10. **Только после закрытия proof gaps и разрешения владельца** пройти все технические gates и собрать ровно одну combined owner-signed APK существующим workflow .github/workflows/android-a1-405-owner-build-only.yml. Проверить генерацию и упаковку всех шести private targets, source provenance, package и signer, SHA-256, Redroid Android 13 install/foreground gate. Использовать только UPDATE_EXISTING.

11. **После технических gates передать APK владельцу для HONOR 50 acceptance.** Проверить собственные песни в My Wave, быстрые/медленные переключения, обычные песни без версии, pause/background/screen lock/unlock/reopen, отсутствие повторного поиска на той же песне, корректное обновление на другой песне, fail-closed buttons, исходный звук и отсутствие Account/Passport prompt.

### Критерии завершения

Publisher Track ID разрешено связывать только после доказательства обеих независимых связей:
A. тот же оригинальный Track/MediaItem и selected source generation/PeriodID → exact metadata field / selected MediaSession revision → CELIKOM snapshot revision;
B. тот же original Track object → creator tCa(String) key == FileInfo @Query(trackId) value на конкретной ревизии.

До этого оставить fail-closed и не вызывать guessed setPublisherTrackId(). A1-405 не считать исправленной или принятой до полного технического PASS и явного PASS владельца на HONOR 50. Никаких промежуточных APK, Draft Release, Release, новых веток или merge.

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

### 6.5 Исправленный read-only witness design после проверки AOSP Android 13

Предыдущая формулировка о необходимости одного и того же Java MediaMetadata object через getMetadata() → Binder → setMetadata() неверна и заменена выводами AOSP Android 13 из supporting addendum. Binder/Parcel реконструирует MediaMetadata; требовать Java == через эту границу нельзя.

1. **Session identity:** в точке MediaController.getMetadata() получить controller.getSessionToken(); сравнить его через Token.equals() с selectedSession.getSessionToken(). Дополнительно Request должен ссылаться на ту же живую MediaSession instance. Это доказывает session endpoint, а не Track/source.
2. **Local metadata reuse:** если конкретный getMetadata() result после возврата хранится в app process и именно эта ссылка позже передаётся в MediaSession.setMetadata(), можно удержать только WeakReference и сравнить result == setter candidate при живых ссылках. Это доказывает только local reuse client-side Parcelable copy. Если был Parcel round-trip или другая реконструкция — UNAVAILABLE, не подменять equality содержимого.
3. **Revision → CELIKOM snapshot:** использовать существующий installReadOnlyCurrentSongMetadata() hook на точном MediaSession.setMetadata() receiver. Сохранять metadataSequence и соответствующий CELIKOM snapshot revision из того же hook event. Для readback фиксировать metadataSequence до/после синхронного getMetadata(); если session/sequence/owner меняются — отклонить readback.
4. **Source identity:** продолжить использовать шесть существующих private read-only targets для exact MediaItem → selected original source setter → source generation/live PeriodID. Не выводить source identity из MediaMetadata fields.
5. **Publisher ID:** Request создаётся в ExitCallsiteWitness.rememberFileInfoRequestTrackId() и тот же Request передаётся Stage B. Join с WrapperBirth и noteExactIssuerTicketAtSelectedSource() требует exact query trackId == creator tCa(String) key, exact Track/wrapper/Album/source object chain, same session/ownerEpoch/metadataSequence/songRevision/callback guards, current source generation/PeriodID и unique candidate. prefetchProven=false не считается доказательством current.

Pseudocode, матрица положительных/отрицательных тестов, Parcel/MediaMetadataCompat caveats и ссылки на AOSP Android 13 находятся в docs/android/A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md, раздел от 15.12.2026.

Никаких raw IDs или object addresses в логи; для Track/wrapper/Album/source — только живые reference comparisons и opaque per-process tokens. Для session token разрешён именно framework Token.equals() (UID + Binder endpoint), но не hashCode alone. Сохранять bounded in-memory state, fail-closed и повторную проверку до/после candidate bind.


### 6.6 Решение и следующий bounded stage

- Publisher Track ID остаётся **UNPROVEN / NOT BOUND**. Существующее fail-closed поведение сохраняется.
- Android runtime, audio behavior, Account/Passport P0, package, signer, backend и revision/session/generation guards не менять без отдельного основания.
- APK не собирать и не экспортировать. Новые ветки, merge, Release и Draft Release запрещены.
- Следующий этап: (a) только узкая проверка известных producer methods, depth-3 edge ba2e9f9cf849929d → 612d87030ce047ac (arg 1) и depth-2 c9b4a0f46919f22b; не повторять broad DEX scan. (b) передать уже существующий Request в Stage B и реализовать строгий per-revision TCA/FileInfo join с WrapperBirth/source link; сначала diagnostic-only и fail-closed. (c) использовать Android 13 Token.equals() для controller→selected-session proof и не требовать MediaMetadata == через Binder. (d) добавить тесты из supporting addendum. (e) отдельно закрыть source Track/MediaItem → selected source setter/generation/PeriodID → MediaSession revision → CELIKOM snapshot.
- Build blocker остаётся: commit 2c679e0 восстановил генераторы шести private targets, Actions #49408895819 прошёл unit tests, но build-and-deliver был SKIPPED. Реальная XAPK generation, DEX inclusion и package checks не проверены. Runtime witness отсутствует в текущем owner diagnostic APK.
- Получить новые runtime evidence без APK невозможно, а промежуточная APK запрещена текущим указанием. Поэтому после source/unit tests остановиться и запросить отдельное решение владельца. Не запускать build-and-deliver без явного разрешения.
- Только после обеих доказанных identity legs, полного PASS технических gates и отдельного разрешения владельца возможна одна combined owner-signed APK, затем Redroid Android 13 gate и HONOR 50 acceptance. A1-405 не принимать до явного PASS владельца.

### 6.7 AOSP Android 13 Binder/Parcel findings — 15.12.2026

Проверен точный AOSP tag android-13.0.0_r1. Подтверждено:

- MediaController создаётся из MediaSession.Token, хранит binder/token, getMetadata() читает через ISessionController Binder, getSessionToken() возвращает connected token.
- MediaSession создаёт Token из своего controller Binder; setMetadata() копирует вход через Builder и передаёт его в ISession.
- MediaSessionRecord на стороне system_server копирует и хранит metadata; getMetadata() возвращает сохранённое значение через AIDL.
- MediaMetadata Parcelable создаётся заново через CREATOR после Parcel. Java reference identity между исходным объектом и Binder-readback не сохраняется.
- MediaSession.Token сериализует UID + strong Binder; Android 13 Token.equals() сравнивает UID и Binder endpoint. Это корректный session identity proof.
- MediaMetadataCompat может держать original framework object только в локальном mMetadataFwk cache; этот cache не сериализуется в Parcel.

Полный разбор, exact source links/line anchors, minimal pseudocode, positive/negative test matrix и APK blocker добавлены в supporting document: docs/android/A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md. Это исследовательское и документационное обновление: runtime code не менялся, APK не собиралась.




## 6.8 2026-12-15 implementation follow-up — exact Request path, metadata readback receipt, strict blockers

This addendum supersedes the earlier statement that no Android runtime/source changes occurred after §6.7. Source changes and host/unit tests were made on the same existing branch only. No APK was built, installed, delivered, or exported.

**Current branch HEAD:** `9dcb13d12798b478f573293cf0bea088d7effbbc`

### Что сделано в runtime/source

1. **Один точный FileInfo Request проходит через весь путь.** `ExitCallsiteWitness.rememberFileInfoRequestTrackId()` создаёт конкретный `PublisherFileInfoRevisionCorrelation.Request`. Тот же объект передаётся в Stage B. Для Retrofit Call сохраняются bounded weak identity links к Call/delegate objects, затем к точному OkHttp parseResponse и Response object. FileInfo response больше не использует `hasRecentFileInfoRequestTrackId(trackId)`, time-window matching или raw-ID Stage B intake.

2. **Stage B принимает Request, а не реконструирует его из String.** `StageBAudioEvidence` хранит bounded weak references на exact Request, строит кандидатов только из WrapperBirth и exact Track/wrapper/Album/source/MediaItem links, проверяет уникальность и повторно оценивает join после issuer-ticket observation. Несовпадение или потеря weak identity остаётся UNAVAILABLE/STALE/DIFFERENT/AMBIGUOUS.

3. **Добавлена строгая read-only модель join.** `PublisherFileInfoRevisionJoin` проверяет exact MediaSession instance, ownerEpoch, metadataSequence, songRevision, callbackSequence, metadataCallbackSequence, prefetch state, controller token, Track/wrapper/Album/source/MediaItem identity, source generation, live PeriodID и unique candidate. Модель не вызывает `setPublisherTrackId()`.

4. **Добавлен MediaController → MediaSession metadata receipt.** Hook на `MediaController.getMetadata()` фиксирует только controller token, совпадающий с token выбранной активной MediaSession через framework `Token.equals()`, и bounded weak reference на возвращённый MediaMetadata object. Hook на `MediaSession.setMetadata()` принимает receipt только при том же session object и том же локальном Java object reference (`==`) в setter argument, неизменных owner/session/metadata sequence и snapshot revision. После setter event сохраняется receipt новой metadataSequence → CELIKOM snapshot revision. Binder/Parcel object identity не предполагается; Parcel clone не принимается. Вся проверка повторяется при построении контекста для exact Request.

5. **Сохранён latency diagnostic.** После успешного strict bind снова фиксируется `FILEINFO_IDENTITY_WAIT` с конечными категориями `NO_METADATA_ANCHOR`, `DELAY_LT_1S`, `DELAY_1_3S`, `DELAY_3_10S`, `DELAY_OVER_10S`.

6. **Добавлен отдельный semantic fail-closed gate.** `Candidate.creatorFileInfoSemanticProven` обязателен. Stage B пока передаёт `false`: signed-original evidence не доказывает, что creator `tCa(String)` key семантически является значением FileInfo `@Query(trackId)` для того же Track/revision. Простого равенства двух числовых строк недостаточно.

### Что намеренно остаётся закрытым

- Metadata/session receipt теперь может подтвердить только metadata leg: exact selected session token → same local readback/setter object → exact metadataSequence/snapshot revision.
- Source/MediaItem/PeriodID leg всё ещё передаётся как unproven: `sourceMediaItemProven=false`, `sourcePeriodLive=false`, source identity fields null. Поэтому `PublisherFileInfoRevisionJoin.evaluate()` возвращает UNAVAILABLE и не разрешает bind.
- Creator/FileInfo semantic leg также unproven: `creatorFileInfoSemanticProven=false`. Даже после будущего source proof join останется закрытым до отдельного доказательства этой связи.
- Ни одна из новых runtime hooks не проверена на HONOR 50: текущий owner diagnostic APK не содержит эти hooks. Host/static tests не заменяют runtime evidence.

### Новая bounded static проверка

Read-only signed producer audit Actions [#49500018284](https://github.com/manufact-test/nomusic/actions/runs/49500018284) завершился SUCCESS после увеличения глубины только на один hop (depth 4). Нового depth-4 frontier не обнаружено. Известная depth-3 связь `ba2e9f9cf849929d → 612d87030ce047ac` (MediaItem arg 1) заканчивается на field-value path к `c9b4a0f46919f22b`; там нет Track/source-role calls, object returns/stores или PeriodID proof. Итоговый verdict остаётся `PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN`; source proof=false. Общий DEX scan повторно не запускать.

### Проверки и build status

- Test-only Actions [#49501866285](https://github.com/manufact-test/nomusic/actions/runs/49501866285) — SUCCESS. Пройдены Java state/correlation/privacy/12-transition tests, embedded WebPanel scenarios, retained A1-392/A1-393/A1-396/A1-397 regressions и A1-405 source contracts (17 tests). Отдельно в том же workflow прошли owner artifact tests (20), phone diagnostic artifact tests (19) и signer tests (7).
- Owner build-only Actions [#49501866323](https://github.com/manufact-test/nomusic/actions/runs/49501866323) — validation-private-target-generators SUCCESS; `build-and-deliver` SKIPPED; artifacts отсутствуют. Это не Android compile/package PASS и не APK.
- Не запускались Gradle APK tasks, DEX packaging, install gate или HONOR 50 acceptance.

### Следующий обязательный этап

1. Найти signed-original identity-preserving путь от текущего exact MediaItem/source generation/live PeriodID к конкретной selected MediaSession metadata revision. Не использовать temporal proximity, media ID, title/artist equality или неуникальный session priority как substitute.
2. Отдельно доказать для arbitrary song, что `tCa(String)` creator key == FileInfo `@Query(trackId)` на том же original Track object и revision. До доказательства оставить semantic flag false.
3. Только после обеих identity legs — Android compile/package checks, generated private-target DEX inclusion, Redroid Android 13 gates и полный regression suite.
4. **Не собирать APK без отдельного разрешения владельца.** Текущий код и host tests не являются основанием объявлять A1-405 исправленной или готовой к HONOR 50 acceptance.



## 6.9 2026-12-15 exact MediaItem/source/Request runtime witness implementation

This section supersedes the earlier §6.8 statement that the source/MediaItem leg remained unimplemented and that the join Context always carried null source references. A source-level witness path has now been added. It remains **unvalidated on HONOR 50**, and the separate creator/FileInfo semantic gate remains closed.

**Runtime/source checkpoint:** `6f110ceb14d3bb27f497bf7e14f6d40a994bf455`  
**Latest test checkpoint:** `de5b254fe74d2bcf5661f6ce42eeb8cc2b5b8309`  
**Latest generator/CI checkpoint:** `4f4fec5239f36e8992104882b7a6fccad312e182`

### Source changes

1. `NativeRendererStreamEvidence` now records a bounded weak `CurrentMediaItemSourceWitness` only when the selected Timeline MediaItem is the exact same object as the original source MediaItem and the exact original source setter/generation, live queue slot, PeriodID UID/index pair, holder period/source and playback/holder IDs revalidate.
2. `StageBAudioEvidence.exactCurrentSourceIdentity(source,item)` now exposes a read-only exact chain from the selected original source and MediaItem to the unique Track, wrapper and Album. It requires creator Track/Album identity, source setter ledger and unique original MediaItem link. No title, artist, media ID, queue order or time matching is used.
3. A signed-target generator resolves only method token `612d87030ce047ac`, logical argument position 1, from the pinned publisher-signed XAPK. It checks that the exact formal is a MediaItem and that the target is unique. The generated `PrivateMediaItemSessionProducerTarget.java` is ephemeral, added to both owner packaging and source compile-only workflows, and removed in cleanup.
4. `ExitCallsiteWitness.installMediaItemSessionProducerWitness(loader)` wraps that exact method with a ThreadLocal call frame containing the exact MediaItem object, ownerEpoch and monotonic callSequence. Original arguments/result are unchanged.
5. The exact FileInfo Request now carries a weak MediaItem reference, ownerEpoch, callSequence and conflict bit. The proxy attaches only the currently active producer frame. A different MediaItem or callSequence poisons the Request witness.
6. The MediaSession `setMetadata()` hook captures the current source identity from the same producer frame and stores it on the metadata revision witness.
7. At join Context construction, `revalidateCurrentSourceJoinCapture()` requires the Request's MediaItem reference, ownerEpoch and callSequence to match the metadata/source capture exactly, then revalidates the live source, Track/wrapper/Album/MediaItem, source generation and PeriodID. Missing/stale/ambiguous references remain fail-closed.

### Still-unresolved semantic gate

`StageBAudioEvidence.publisherFileInfoCandidates()` explicitly sets `creatorFileInfoSemanticProven=false`. The current signed-original audit has not proven that arbitrary creator `tCa(String)` values are semantically identical to the annotated FileInfo `@Query(trackId)` for the same Track/revision. Therefore Publisher Track ID binding remains **UNPROVEN / NOT BOUND**, even if the new MediaItem/source/MediaSession witness is observed.

### Tests and CI at this checkpoint

- Test-only Actions [#49510949993](https://github.com/manufact-test/nomusic/actions/runs/49510949993) — SUCCESS. Java state/correlation/privacy/12-transition tests, embedded WebPanel scenarios, retained A1-392/A1-393/A1-396/A1-397 regressions and A1-405 source contracts passed.
- Owner private-target validation [#49511304455](https://github.com/manufact-test/nomusic/actions/runs/49511304455) — SUCCESS. TCA, active-period and new MediaItem target generator syntax/unit tests passed. `build-and-deliver` was SKIPPED.
- Source compile-only [#49510651727](https://github.com/manufact-test/nomusic/actions/runs/49510651727) — failed on missing `audit.ACC_ABSTRACT`; fixed by using local DEX access flag `0x0400` in commit `4f4fec5`.
- Source compile-only [#49511304636](https://github.com/manufact-test/nomusic/actions/runs/49511304636) — running on `4f4fec5` when this section was written; check its final result. This workflow does not assemble, sign, export or upload an APK.
- No APK, no DEX package check, no Redroid install and no HONOR 50 runtime validation occurred.

**Next execution:** use the canonical task `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md`. First inspect Actions #49511304636 and live branch HEAD. Do not trigger owner build-and-deliver or create an APK without separate owner permission.


## 6.10 2026-12-15 signed MediaItem target descriptor correction and compile gate

The first target generator draft incorrectly expected the framework AndroidX MediaItem formal. The signed-original audit identifies the relevant Yandex MediaItem formal through its own typed identity category; the generator now takes the exact descriptor constant from that signed audit rather than guessing a framework type. This is a fail-closed exact descriptor check, not a broad Object/assignable-type fallback.

- Generator correction: `1f3552088bd685406d2f4768cc830f054fe67ea4`.
- Matching generator unit-test update: `49af1046d5181102af6e9c22651211e3a3ceba30`.
- Owner generator validation [#49512183701](https://github.com/manufact-test/nomusic/actions/runs/49512183701) — SUCCESS; 16 TCA, 9 MediaItem target, 4 active-period tests; owner `build-and-deliver` SKIPPED.
- Source compile-only [#49512173033](https://github.com/manufact-test/nomusic/actions/runs/49512173033) used the generator fix but ran before the updated test fixture and failed in the two stale AndroidX-descriptor unit tests. Do not treat it as a failure of the signed source target.
- Source compile-only [#49512183664](https://github.com/manufact-test/nomusic/actions/runs/49512183664) runs on the corrected generator + tests at `49af104`. It successfully verified/downloaded the pinned private XAPK and was still in target-generation stage at this documentation update. Check its final result before further source work.
- No APK build, DEX package proof, Redroid install or HONOR 50 validation occurred.

The exact signed target remains a candidate call-frame hook only. It does not close the independent `tCa(String)` → FileInfo `@Query(trackId)` semantic gate. Publisher Track ID remains UNPROVEN / NOT BOUND.


## 6.11 2026-12-15 source compile gate — signed target generation PASS, SDK setup corrected

- Source compile-only [#49512183664](https://github.com/manufact-test/nomusic/actions/runs/49512183664) verified/downloaded the pinned signed XAPK and **successfully generated all six existing private targets plus the new exact MediaItem producer target**.
- The following Java compile task failed before javac because the workflow injected two different SDK paths: custom `ANDROID_HOME` and setup-android `ANDROID_SDK_ROOT`. This was a CI environment configuration error, not a Java compiler error and not a source PASS.
- Fixed both source compile and owner build workflows to use the same SDK root supplied by `setup-android`:
  - compile workflow: `494189c9e22f981ab025790795605c413110c3c9`;
  - owner workflow: `3baf627675c065cfcf3c607b5bba631542cdd369`.
- New source compile-only [#49513201373](https://github.com/manufact-test/nomusic/actions/runs/49513201373) is the verification run for this correction. Check its final status.
- Owner workflow [#49513211231](https://github.com/manufact-test/nomusic/actions/runs/49513211231) runs generator validation only; `build-and-deliver` remains SKIPPED.

No APK was built. Android Java compilation, DEX package inclusion, Redroid and HONOR 50 acceptance remain unverified.
