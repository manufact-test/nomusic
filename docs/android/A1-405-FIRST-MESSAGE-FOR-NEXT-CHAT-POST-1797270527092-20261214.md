# CELIKOM Android A1-405 — единое ТЗ для следующего чата
Дата: 14.12.2026

> **Это единственный актуальный стартовый документ.** Следующему чату достаточно прочитать его целиком. Три исходных исследования и owner TXT уже сохранены в GitHub; ниже сведены их выводы. Остальные документы — архив доказательств, открывать их повторно не требуется, кроме точечных проверок по ссылкам из этого ТЗ.

**Цель:** закрыть две связанные, но технически разные проблемы и только после этого собрать **одну** общую owner-signed APK для HONOR 50:
1. Для части собственных песен в «Моей волне» не появляется точный Publisher Track ID, поэтому CELIKOM не может проверить наличие версии.
2. После background / pause / screen lock / unlock / возврата в приложение или повторного открытия панели CELIKOM снова показывает поиск/проверку уже известной песни.

Статус сейчас: **NOT ACCEPTED. Runtime fix для этих двух задач ещё не внесён. APK ниже — предыдущая диагностическая сборка, не финальный результат.**

## 1. Репозиторий и неизменяемые условия

- Repo: https://github.com/manufact-test/nomusic
- Единственная рабочая ветка: `experiment/android-a1-405-combined-owner-honor50-20261214`
- Проверенный live HEAD при подготовке этого handoff: `e1fa547f5f5a7753f43ea1595eb752ea19c91061`.
- HEAD включает документационные и audit-коммиты после последней APK. Перед любым изменением снова проверь live HEAD и рабочее дерево.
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
3. **Signed source → MediaSession:** `A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md`, Actions #49358465287 SUCCESS. Проверено 254 355 signed DEX methods: шесть прямых `MediaSession.setMetadata()` вызовов в пяти producer methods; 12 one-hop callers. На глубине 0–1 прямой Track/MediaItem/source join не найден. Это **не** доказывает отсутствие связи глубже.

Остаются два самостоятельных доказательных пробела:
- связать конкретный original Track/MediaItem и выбранный source generation / current PeriodID с **той же самой** выбранной MediaSession metadata revision;
- доказать, что original creator `tCa(String)` для произвольных песен семантически несёт именно тот Publisher Track ID, который передаётся в FileInfo `@Query(trackId)`. Наличие числовой строки само по себе этого не доказывает.

**Следующий узкий source pass:** продолжить alias/dataflow на 2+ upstream hops от конкретных signed MediaSession metadata producers: receiver, аргументы, поля, ветвления и return values до того же original Track/MediaItem и source setter. Отдельно сопоставить creator `tCa(String)` с positive FileInfo captures. Не повторять общий 254k-method scan и не останавливаться на старом one-hop результате.

Запрещено:
- подменять Publisher ID значением MediaSession ID;
- связывать по title/artist, queue order/index, времени, «первому кандидату» или одному callback;
- выставлять `prefetchProven=true` без прямого доказательства;
- использовать `currentPublisherTrackIdForUi()` как достаточное доказательство для `setPublisherTrackId()`;
- ослаблять revision, ownerEpoch, session, generation и stale-response guards.

Если точный source proof не найден — не делать unsafe bind. Записать конкретное отсутствующее звено и оставить fail-closed поведение. Не выдавать UI-маскировку за исправление Publisher ID.

## 3. Lifecycle / повторный поиск: что уже найдено в коде

Это отдельный дефект поведения UI/status. По текущему source audit уже доказан повторный запуск **presence/status check** при возврате; фактическое уничтожение MediaSession на паузе пока не подтверждено owner-логом.

### Подтверждённая цепочка повторной проверки

1. В `ExitCallsiteWitness.prepareOwnerDiagnostics()` обработчик `Application.ActivityLifecycleCallbacks.onActivityResumed()` каждый раз вызывает:
   `autoStartOwnerIfSession(activity)` → `syncCustomerSongState()` → `refreshCustomerSongStatus(false)`.
   `onActivityPaused()` только записывает lifecycle event; сам по себе он current song не очищает.
2. В `refreshCustomerSongStatus(false)` есть verified cache всего на **15 секунд**. Cache hit требует совпадения Publisher Track ID, MediaSession ID, revision и ownerEpoch. После истечения 15 секунд тот же самый трек снова запускает `tracks/version-status?service=yandex&track_id=...`.
3. При новом запросе `beginVersionStatus()` устанавливает `versionStatusRefreshing=true`; `NativeCurrentSong.State.versionLabel()` показывает «Проверяем наличие версии CELIKOM…». Поэтому пользователь видит, будто песню снова ищут, хотя это повторная проверка статуса.
4. При открытии панели есть дополнительные refresh-входы:
   - `openBrandedCelikomPanel()` вызывает refresh до показа WebView;
   - `NativeCelikomWebPanel.onPageFinished()` снова вызывает `commands.refreshSongStatus()`;
   - встроенный `NATIVE_JS` при старте отправляет `refresh-song`.
   Вызовы дедуплицируются во время одного in-flight запроса и частично прикрыты 15-секундным cache, но остаются избыточными.
5. `NativeCelikomWebPanel.show()` создаёт новый экземпляр панели и новый WebView. HTML начинается с placeholder «Загрузка версии песни…». Текущий тест `tests/webpanel-current-song.test.mjs` (Regression 2) специально проверяет новый renderer: сначала пустое состояние, затем hydration из native snapshot. Это безопасно против старого UI, но создаёт повторный визуальный старт поиска при каждом reopen, если не гидрировать его уже известным native state до показа.

### Что НЕ следует путать с повторной проверкой

- `NativeCurrentSong.observe(metadata)` сохраняет revision, Publisher ID и status, если metadata действительно не изменилась.
- При `observe(null)` или изменении metadata состояние очищается и создаётся новая revision.
- При изменении ownerEpoch `setOwnerEpoch()` намеренно очищает Publisher ID и presence state.
- Hook `MediaSession.setActive(false)` и `release()` удаляет session из active map; если это была текущая session и другой active session нет, последующий `selectLatestActiveCustomerMediaSession()` может вызвать `observe(null)` и реальный сброс snapshot.

Последний пункт — **возможный второй механизм**, но пока не доказано, что Яндекс выполняет `setActive(false)` / `release()` именно при обычной паузе, сворачивании или screen lock. В owner TXT 1797270527092 присутствуют только `ACTIVITY_PHASE=CREATED/STARTED/RESUMED`; событий PAUSED/STOPPED и полноценного background→resume цикла нет. Поэтому не утверждать, что MediaSession точно уничтожается при блокировке телефона.

### Требуемое поведение после исправления

- Background/foreground, pause/resume, screen lock/unlock, Activity recreation и WebView reopen сами по себе **не являются сменой песни**.
- Для того же exact current identity сохраняются snapshot, Publisher ID и уже полученный presence result; при возврате UI сразу показывает известное состояние, а не placeholder/«Проверяем…».
- Lifecycle hydration должна только публиковать текущий native snapshot. Не запускать новую сетевую проверку только из-за `onActivityResumed`, WebView `onPageFinished` или JS startup.
- Проверка запускается при реальном изменении song revision / exact Publisher identity / ownerEpoch либо по явному force-refresh действию. Если понадобится тихая фоновая revalidation, она не должна сбрасывать видимый verified status или показывать spinner для того же identity.
- Ключ cache/state минимум: exact selected MediaSession instance token (в пределах процесса), metadata sequence, MediaSession song ID, snapshot revision, exact Publisher Track ID и ownerEpoch; source generation добавлять только при наличии доказанного source witness. Не использовать title/artist как ключ.
- При неоднозначности, смене владельца, другой session/track или stale callback — fail closed. CTA не должны активироваться от сохранённого статуса без подтверждённой текущей identity.
- Если будет доказано, что `setActive(false)` временно вызывается при background, не трактовать это автоматически как новую песню: можно удержать last-known state отдельно как suspended, но действия оставить заблокированными до повторного подтверждения той же session/metadata. При `release()`, другой session или новом треке старую identity не переносить.
- Не добавлять disk persistence только ради этого бага. Сначала исправить in-process lifecycle. После настоящего process death нельзя восстанавливать старый Publisher ID без новой exact identity/owner proof.

## 4. Пошаговое ДЗ следующему чату

Выполняй именно в этом порядке. Не проси владельца повторно собирать тот же TXT и не выпускай промежуточную диагностическую APK.

### Шаг 1 — подготовка
- Проверить live HEAD, branch, рабочее дерево и последние Actions.
- Убедиться, что работа идёт в существующей combined branch; не создавать ветки и не делать merge.
- Прочитать этот документ. Остальные три исследования выше уже сведены сюда; открывать исходный файл только при необходимости проверить конкретное доказательство.

### Шаг 2 — закрыть Publisher ID proof gap
- Проследить конкретные signed-original MediaSession metadata producers минимум на 2+ upstream hops, с точным aliasing объекта Track/MediaItem.
- Найти доказательство связи того же объекта с выбранным source setter / generation / PeriodID и конкретной MediaSession revision.
- Отдельно проверить семантику creator `tCa(String)` против аннотированного FileInfo `trackId` на положительных FileInfo captures (rev2/4/8/10); наружу выводить только MATCH / DIFFERENT / UNAVAILABLE и salted digests.
- Только если все связи доказаны, создать provenance receipt и привязать ID через существующий `CURRENT_CUSTOMER_SONG.setPublisherTrackId(pinned, exactId, ownerEpoch)` с проверками до и после bind. Существующий FileInfo путь оставить fallback.
- При отсутствии proof не угадывать и не ослаблять gates. Сохранить конкретный blocker.

### Шаг 3 — исправить lifecycle re-search
- Разделить native state hydration и presence network refresh.
- Убрать автоматический refresh из простого Activity resume; при resume публиковать уже существующий `CURRENT_CUSTOMER_SONG.state()`.
- Убрать дублирование refresh из panel open / `onPageFinished` / JS startup: новый WebView должен получить native snapshot до показа, а не запускать новый lookup.
- Сохранить 15s/in-flight dedup как защиту от параллельных запросов, но не использовать короткий TTL как причину заново показывать поиск на каждом lifecycle return. Для той же identity status остаётся видимым.
- Проверить, вызывает ли Yandex `setActive(false)` или `release()` при pause/background. Не менять эту логику вслепую. Если это подтверждено, отделить suspended last-known state от active actionable state; при отсутствии exact повторного подтверждения CTA закрыты.
- Не сбрасывать cache/state при Activity/WebView recreation. Не переносить status на новую revision, другую session или ownerEpoch.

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

## 5. Короткое первое сообщение для нового чата

Продолжаем CELIKOM Android A1-405. Работай только в существующей ветке `experiment/android-a1-405-combined-owner-honor50-20261214` репозитория `manufact-test/nomusic`. Исходные ветки уже объединены — никаких новых веток и повторного merge.

Единственный актуальный документ с полным ТЗ: `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md`. Прочитай его и выполняй пошагово. Там сведены три исследования, точные доказательства и обе задачи: missing exact Publisher Track ID в My Wave и повторная проверка песни после background/pause/lock/unlock/reopen.

Сначала закрой source proof для Publisher ID и lifecycle refresh, затем пройди все указанные регрессии. Сохрани Account / Passport P0 и frozen audio baseline. После полного PASS собери ровно одну общую owner-signed APK существующим workflow, только UPDATE_EXISTING. Не делай промежуточные APK и не объявляй задачу готовой до моего теста на HONOR 50.
