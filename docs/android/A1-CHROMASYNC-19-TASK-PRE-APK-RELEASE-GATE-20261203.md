# CELIKOM Android A1 — обязательные 19 задач и критерии GO/NO-GO ПЕРЕД следующей APK
Дата: 2026-12-03. Статус: **CANONICAL RELEASE GATE / NO-GO**.
Репозиторий: `manufact-test/nomusic`.
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Базовый HEAD перед фиксацией плана: `77913c4e3572690b0053d199eae79152581ae352`.

## 0. Цель, границы и единое правило

**Цель — полнофункциональный CELIKOM Android A1 внутри штатного плеера, с реальной аудиоподменой по архитектуре ChromaSync Clone 3.0.1.** Требуется Factory Proxy → DataSource Proxy → чтение собственного, разрешённого локального аудиофайла в активном источнике. Не отдельный плеер, не PCM/AudioTrack, не имитация подмены. Проект может быть полностью переписан, а совместимый host — выбран заново, если это улучшает работоспособность. Допускается новая установка владельцем; не требовать сохранять старые данные в ущерб работающей реализации, но заранее предупредить о последствиях. **Защищать архивы BETA48 NAV68 (единственный ранний акустический положительный тест) и BETA74, не изменять оригинальный Яндекс.** Не обходить авторизацию, DRM, проверку подписи или безопасность устройства; использовать разрешённый интеграционный путь.

**Запрещено выдавать пользователю очередную read-only/diagnostic-only APK под видом рабочей.** Если 1–19 не закрыты доказательствами, решение — NO-GO: продолжать работу в репозитории. Запуск приложения и успешные CI сами по себе не доказывают подмену. Первая следующая APK после полного GO будет настоящим тестом на телефоне владельца: слуховой результат ещё неизвестен до его проверки. Не обещать гарантированного звучания по одному CI.

Все 19 пунктов имеют статус `OPEN` пока точная проверка не приложена к этому файлу. Уже имеющиеся частичные доказательства нельзя объявлять полным закрытием. В последующих итерациях обновлять колонку `Статус/доказательство`: `OPEN | PARTIAL | PASS`, commit/run/artifact + чёткий критерий. **Никаких бесконечных аудитов без прямой привязки к этим пунктам.**

## 1. Проверка эквивалентов трёх механизмов ChromaSync (пункты 1–3)

**Текущий рабочий пункт — №1.** По прямому указанию владельца от 03.12.2026 не перескакивать к последующим пунктам, кроме конкретной доказанной зависимости, которая устраняет текущий блокер. Не создавать дополнительные detached JVM-модели/аудиты/диагностические APK вместо устранения блокера. Уже сделанные изменения сохранены; ни один пункт не переведён в PASS. Пункт №1 заблокирован отсутствием подходящего runtime host (раздел 16).

Детальная семантика конкурента уже восстановлена; не повторять исследование ChromaSync с нуля:
- **Mode 2, `LVN7.if`**: `args[0]` → проверка текущего binding, для совпадающего объекта `EXO_PLAYER`; иначе оригинальный вызов.
- **Mode 1, `LOxa.goto`**: заменяет один `mediaItem`-подобный аргумент `args[0]` на `qr.b` и вызывает **`Chain.proceed(args)`**.
- **Mode 0, `LlLb.if`**: `args[0]/args[2]` → новый child/source с Factory Proxy; на совпадающей ветке **не вызывает** `Chain.proceed(args)`, а возвращает созданный объект.
- Отдельный binding resolver: `rr.a / tm / qr / ly / w9`, queue/current playable/file relation. Не сводить его к трём Chain вызовам.
- Эти имена относятся к встроенному #120 и **не являются HookSpec для #170**. Нужен **version-correct** эквивалент выбранной основы.

| № | Задача | PASS только при следующем доказательстве | Статус/доказательство |
|---|---|---|---|
| 1 | Роль `LVN7.if`: правильный player-type/current playable gate | Найден и проверен реально используемый equivalent либо доказано, что уже выбран нужный EXO player и дополнительный gate не нужен; отсекаются чужие queue items | PARTIAL / BLOCKED: exact #170 `Lyzt`→`Lfxc` owner gate implemented in read-only HookSpec/NativeHookEntry, bounded `Liln/Lwxc` delegated owner normalization, engine pinned pre/post setter and M0; JVM [#47190951776](https://github.com/manufact-test/nomusic/actions/runs/47190951776) PASS. Live #170 host [47181773411](https://github.com/manufact-test/nomusic/actions/runs/47181773411) FAIL; #120 historical startup [47161374786](https://github.com/manufact-test/nomusic/actions/runs/47161374786) used signature compatibility level2, not qualifying. No live selected-engine gate proof; see section 17. |
| 2 | Роль `LOxa.goto`: selected mediaItem/current Track | Точно связан выбранный текущий объект, setter-параметр и действующий queue item, включая ветку `Lnzi.equals` и изменение Wzi identity | PARTIAL: #170 exact M0↔setter `Wzi` ↔ post-`Zaj.f` queue-list JVM guard ([#47181822123](https://github.com/manufact-test/nomusic/actions/runs/47181822123) SUCCESS); actual #170 player runtime, `Lnzi.equals` branch, Album and active queue item **unproven** |
| 3 | Роль `LlLb.if`: child/source construction with Factory Proxy | Найден выбранный child-source constructor и конкретное место создания/передачи Factory в действующий playback source; не путаются inner/outer composite | PARTIAL: ChromaSync mode 0 доказан; в #170 есть статический Lal8/Factory candidate, выбранный runtime child **не доказан** |

## 2. Закрыть идентичность выбранного аудиоисточника (пункты 4–8)

| № | Задача | PASS только при следующем доказательстве | Статус/доказательство |
|---|---|---|---|
| 4 | Текущая песня: Track/ID/Album/edition/queue generation | Весь набор связан с **реальным** selected item, со сроком жизни и корректным отказом при смене очереди; title/URI/неподтверждённый numeric ID не заменяют reference/contract | OPEN: в BETA75 `SETTER_ALBUM_WRAPPER_TOKEN_ONLY`; не принимать wrapper token за Album |
| 5 | Активный child/MediaPeriod/SampleStream | Runtime-selected `Lavn` timeline child и `Ledj` SampleStream child привязаны к **одному** source lineage, а их разные индексы не приравнены | PARTIAL: статическая Lavn→Ledj lineage доказана, selected dynamic child UNKNOWN |
| 6 | Конкретный Factory→DataSource первого активного open/read | То же выбранное source/dataSource reference проходит factory product, открытие и положительное чтение; `Lkg8` current-delegate после URI dispatch в #170 проверен | PARTIAL: статически доказан Lkc6 selector 2→Lkg8→Ldj8 base, текущий delegate/selected read UNKNOWN |
| 7 | Track→queue→локальный файл CELIKOM | По точному binding найден правильный разрешённый файл, его availability/codec/length; два разных трека/смена очереди не связываются по названию | PARTIAL: exact selected tuple + current session → full HTTPS asset with server SHA-256/version ETag → Factory/DataSource binding implemented; synthetic end-to-end [#47188590299](https://github.com/manufact-test/nomusic/actions/runs/47188590299) PASS; real publisher selected tuple, actual authenticated download and decoder compatibility unverified |
| 8 | Реальная преддекодерная граница | Есть проверенная связь selected DataSource read → selected decoder-facing stream, а не лишь статические read counters другой ветки | OPEN: exact renderer/decoder selection не подтверждены |

**BETA75 source snapshot blockers:** `S02_DESCRIPTOR=MISSING`, `S08_RENDERER=MISSING`, `S02_TRACK_ALBUM_PROOF=MISSING`, `PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_DIFFERENT=ONE`, `PLAYER_MEDIAITEM_ID_BLANK_BOTH=ONE`. Их закрывают точной проверкой, а не снятием guard. Если выбран #120 вместо #170, его идентификационные доказательства получаются заново *для этой версии*; не переносить obfuscated refs одной основы в другую без доказательства.

## 3. Подключить реальное аудио в выбранном host (пункты 9–14)

| № | Задача | PASS только при следующем доказательстве | Статус/доказательство |
|---|---|---|---|
| 9 | Production Factory Proxy | Factory попадает в **выбранный** source, соблюдает настоящий interface/loader, штатный factory fallback работает | PARTIAL: `NativeProxyDataSourceFactory` имеет отдельные JVM tests, но в live host остаётся dormant |
| 10 | Production DataSource Proxy | Factory создаёт dataSource, читающий разрешённый локальный файл, а не оригинальные байты | OPEN: живой source ещё не подключён |
| 11 | `open/read/seek/close` и DataSpec | Valid/invalid positions, ranges, bounded reads, EOF, повторное открытие, seek, close/cleanup, headers/listeners соответствуют контракту | PARTIAL: #120 alternate Exo range now bounded by real `UC2` position+length (`0a3b3d6d`), JVM [#47181320998](https://github.com/manufact-test/nomusic/actions/runs/47181320998) PASS; native selected stream and Android runtime still unproven |
| 12 | Реальное включение во время воспроизведения | В действующей сборке нет намеренно блокирующего read-only режима; при корректном binding действительно наблюдаются alternate open и положительные reads в выбранной цепочке | OPEN: BETA75 `SOURCE_FIRST_BATCH_READ_ONLY=true`; не менять флаг без безопасной привязки |
| 13 | Отказ и восстановление | При недоступном, пустом, устаревшем, ошибочном файле плеер корректно использует **цельный** оригинальный source; не смешивает байты двух файлов/decoder stream | PARTIAL: pre-open binding expiry/asset delete/truncate race corrected, first-open single original fallback and no post-commit mixing JVM PASS ([#47183679483](https://github.com/manufact-test/nomusic/actions/runs/47183679483), [#47183679452](https://github.com/manufact-test/nomusic/actions/runs/47183679452)); selected real native DataSource/runtime unproven |
| 14 | Очередь, Next, pause, seek и повтор | Не остаётся stale binding; смена queue generation обнуляет прежнюю подмену; нет неправильной песни, потери длительности/позиции | PARTIAL: Next during local alternate open/read fenced on exact binding (`cf671001`), JVM PASS [#47184128894](https://github.com/manufact-test/nomusic/actions/runs/47184128894), [#47184128877](https://github.com/manufact-test/nomusic/actions/runs/47184128877); live pause/seek/repeat/VPN unresolved |

## 4. Закрыть конкретные дефекты BETA75 (пункты 15–19)

| № | Задача | PASS только при следующем доказательстве | Статус/доказательство |
|---|---|---|---|
| 15 | Убрать блокировку production-пути | Заменить read-only политику на gated production path, разрешающий только строгий exact source/track binding. Не просто переключить `SOURCE_FIRST_BATCH_READ_ONLY=false` | OPEN |
| 16 | Довести approved file до admission | Owner grant не только загружен и подписан, но принят конкретным действующим selected track/Album/edition + сроком жизни | OPEN: `OWNER_RESOLVE_APPROVED=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, `GRANT_ADMITTED=NONE` |
| 17 | Включить DataSource на активной цепочке | `DATASOURCE_ARMED` подтверждён для correct active source, без подмены чужого prefetch/соседнего period | OPEN: `DATASOURCE_ARMED=NONE` |
| 18 | Подтвердить реальный alternate `open/read` | Присутствуют не только native Exo original reads, но и positive **alternate** bytes read с правильным source binding | OPEN: `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE` |
| 19 | Завершить `SOURCE_FIRST` integration | Source-first реально connected в живой playback, идентификация exact, причина отказа диагностируема | OPEN: `SOURCE_FIRST=NOT_CONNECTED` |

Важная причинность: `SOURCE_BATCH_READ_ONLY=ONE` → `enableSourceBatchReadOnly()` блокирует alternate offer/arm. `FIRST_OPEN_DEFERRED_ARM_REJECTED=ONE` не является доказанным багом арминга: `DEFERRED_ARM_ENTER=NONE` показывает early-return в read-only. Вопрос Album/selected source остаётся отдельной недоказанной предпосылкой. Не путать readiness сервера с readiness плеера.

## 5. Обязательные внутренние тесты / выпускной gate

1. **Identity regression:** совпадающая strict tuple succeeds; missing/wrong/blank ID, wrong Album, different source/queue, stale generation, prefetch и чужой period fail closed.
2. **DataSource regression:** Factory→DS semantics, DataSpec/range, byte-for-byte source file identity, open/read/seek/EOF/close, exceptions, zero file, repeated callbacks; single original fallback, no mixed decoder.
3. **Playback lifecycle regression:** first launch/first song, next, pause/resume, seek, repeat, app background/foreground и возврат после потери связи/VPN (на доступных тестовых средах; остаток на owner device).
4. **Android acceptance:** полный launcher-containing CELIKOM APK, собственная подпись/допустимый способ установки, Android ARM13 native MAIN launch, auth/session stability, user-visible diagnostic export; НЕ выдавать module-only, companion или sessionProbe.
5. **Runtime proof:** positive alternate source open + positive read tied to exact selected stream in test environment, without muting disabled feature. Native launch 75s, network grant ready или counts of original `EXO_READ_POSITIVE` не заменяют этот proof.
6. **Build provenance:** source SHA, CI run status, APK package/version/signer, checksum и **прямая ссылка на один APK файл**. Если изменили package/signer или требуется установка с нуля — честно сообщить, не обещать update-in-place.
7. **GO/NO-GO:** если хоть один пункт №1–19 OPEN/PARTIAL либо runtime gates не пройдены, **NO APK владельцу**. Исправить blocker в коде; обновить этот файл с evidence и продолжать. Допускается ограниченная диагностическая внутренняя сборка/эмулятор, но не выдавать её пользователю вместо рабочей.

## 6. Первая проверка владельцем — после GO, НЕ раньше

Выдать одну полноценную APK с непосредственной ссылкой для скачивания. Тестовый трек — **«Как в 2010-м»** (не «Ау»). Владелец проверяет на слух, что слышен **наш** файл, а не оригинальный; запуск первой песни, seek, пауза, Next/Repeat, возврат из другого приложения, VPN/сеть. TXT после этого должен содержать strict selected source → alternate open/positive reads witness, а не только `OWNER_RESOLVE_APPROVED`. При неудаче — диагноз по наблюдённой конкретной ошибке, не объявлять успех.

Успех CI = код готов к пользовательскому аудиотесту; **не** акустическое подтверждение на телефоне. Аккуратно отделять эти два факта.

## 7. Что уже доказано / что не повторять

- ChromaSync 3.0.1 mode 2/1/0, Factory Proxy/DataSource Proxy, RandomAccessFile/DataSpec и Track/queue/file bridge восстановлены. Документы: `A1-CHROMASYNC-REFERENCE-LED-EXECUTION-PLAN-20261202.md`, `A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md`, `A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md`.
- #170 static evidence: Lal8 returns slot 0 from Q9j.c(Wzi), sibling Lnro/Lvus; Lgdj creates child periods, Ledj.a maps child SampleStreams; outer Lavn index != inner Ledj index. See `A1-170-LAVN-TIMELINE-CHILD-DISPATCH-20261203.md`. Runtime selection **not** known.
- #170: Lkc6 selector 2 → Lkg8 and exact base Ldj8 **statically proven**; active Lkg8 delegate after URI branch unknown. See `A1-170-LKC6-LM48-OPEN-READ-CHAIN-20261203.md`.
- #170: Lal8 can reuse setter Wzi OR allocate fresh Wzi based on `Lnzi.equals`; selected branch unknown. See `A1-170-WZI-LAL8-NORMALIZATION-M0-IDENTITY-20261203.md`.
- #170: Track→queue writer/receiver and selected local file absent from retained proof. See `A1-170-QUEUE-WZI-CALLBACK-AND-RECEIVER-GAP-20261203.md`. Do not invent IDs.
- The owner BETA75 NAV95 (#120 pinned 2025) was **read-only**, stable launch but no alternate bytes. See `A1-BETA75-OWNER-DEVICE-DIAGNOSTIC-20261203.md`; do not ask owner to retest it. Historical owner APK in draft release is **NOT** the requested working APK.
- #170 zero-bypass host launch fails separately; do not infer fix from #120 old LSPatch host. A technically compatible authorized host/integration must be selected. Do not copy competitor's signature bypass scheme.
- Old BETA48 NAV68 acoustically positive, BETA74 baseline, archives preserved. Do not regress/destroy them.

## 8. Required execution discipline for every subsequent chat

- First inspect live HEAD, read THIS document + top of `NEXT-CHAT.md`, check pre-existing evidence, pick earliest unmet task.
- Work on that task immediately using repository tools; **do not stop after merely repeating plan**. Record changed source, tests/CI and new task status.
- Avoid invented status or speculative "almost working". Separate `STATIC`, `JVM`, `NATIVE` and `OWNER ACOUSTIC` proofs.
- Existing docs may contain stale "TEST NEXT" or "NO APK EXISTS" statements: this canonical document and the newest top-of-file handoff entry override **actions**; historical build descriptions remain archival.
- Do not use more owner test cycles to discover defects already visible in source code.
- **NEXT DELIVERABLE IS WORKING AUDIO-TEST APK ONLY AFTER GO**, not a diagnostic-only build. No new chat message can bypass this without an explicit user change of plan.

## 9. Исполнение текущего прохода — 2026-12-03: #170 queue-owner identity fence

- **Код:** `NativeCurrentSourceIdentityWitness.java` и `NativeHookEntry.java` (commits `439e0ccf`, `8b4857eb`), тест `NativeCurrentSourceIdentityWitnessTest.java` (commit `e990c431`). После `Lyzt.U/y → Lal8.c` сравнение queue-engine допускается только после `Lyzt.M0` с **тем же** `Wzi` по Java reference equality и тем же Lyzt receiver / setter epoch. При ином Wzi (включая normalization), другом receiver или Next прежний engine witness сбрасывается. Запись engine теперь после проверки `M0`, а не во время неподтверждённого setter.
- **JVM:** [source-first Proxy original-fallback #47179748089](https://github.com/manufact-test/nomusic/actions/runs/47179748089) — PASS, включая новые тесты missing M0 / changed Wzi / other Lyzt / queue Next. Это test синтетической identity модели, **не** native-связка и не звуковой результат.
- **Задачи 1–3:** №2 остаётся `PARTIAL`, №1 и №3 остаются `PARTIAL`. Даже точный queue engine reference **не** доказывает текущий элемент очереди, активный Lavn/Ledj child, production Factory или текущий decoder read.
- **GO/NO-GO:** остаётся **NO-GO**. Не включали alternate Factory/путь BETA75; старые BETA48 NAV68 и BETA74 не изменяли. Следующие обязательные пробелы: selected Wzi+queue item/Album, реально выбранный child/Factory/DS, positive alternate open/read. Новую APK владельцу не выпускать.

## 10. Дополнительный source-first регрессионный фикс — 2026-12-03, задачa №13

- **Исправление:** `NativeProxyDataSourceFactory.DataSourceHandler` (commits `0401fd6f`, `474cde17`) больше не привязан безусловно к локальному файлу только потому, что он существовал во время `Factory.a()`. Если к моменту **первого** `DataSource.open()` exact binding устарел или файл исчез/стал пустым, создаётся **один** оригинальный publisher DataSource исходной Factory. Его open/read/close/URI/headers/listeners далее идут как **один цельный поток**.
- **No mixing:** после первого успешного alternate `open()` запрещён переключатель обратно на publisher внутри того же DataSource, в том числе после close/seek/Next. Неверный generation отклоняется без original fallback.
- **Тест:** `NativeProxyDataSourceFactoryTest.java`, commit `de2d90572f062dc5ecd1315a59f626d5f2f77dc3`. Новые регрессии: binding устарел между Factory и open; файл исчез до open; после positive alternate read + Next не смешивать original bytes.
- **CI:** [source-first fallback JVM #47180388489](https://github.com/manufact-test/nomusic/actions/runs/47180388489) **SUCCESS** и [two-level Proxy JVM #47180388600](https://github.com/manufact-test/nomusic/actions/runs/47180388600) **SUCCESS** для `de2d9057`. Доказательство только **JVM synthetic**. Source-first production wiring, selected publisher DataSource и native runtime ещё не подтверждены.
- **Статус:** №13 остаётся **PARTIAL**, №11 остаётся **PARTIAL**. Глобальный вердикт **NO-GO**. BETA48 NAV68 / BETA74 не изменялись. `SOURCE_FIRST_BATCH_READ_ONLY` не переключали. APK владельцу не выпускать.

## 11. DataSpec range correctness in pinned #120 source — 2026-12-03

- **Production code fix:** `NativeExoAlternateByteRoute.java` (`04d3f644`) now wraps the actual alternate HTTP/local cursor in `BoundedCursor`, respecting `DataSpec.length` (`-1` for unset) and underlying available bytes, limiting all positive reads to the selected source's bounded range. This wrapper travels with the exact retired cursor through queue Next, so old periods cannot read past the originally declared span. Invalid negative lengths fail closed.
- **Real host hook:** `ExitCallsiteWitness.java` (`3a62ad3a`) supplies **both exact original `UC2.else` position and `UC2.goto` length** to `openIfApproved`, instead of silently turning every finite DataSpec into an entire HTTP suffix. It uses only statically confirmed same-class UC2 fields; missing fields do not trigger alternate.
- **Regression:** `NativeExoAlternateByteRouteTest.java` (`0a3b3d6d09437e3b0a864cfe972119c5b02af783`) checks finite/zero/unset/excessive spans, correct bytes/EOF, invalid negative lengths, repeated seek/open, and Next-retired bounded cursor. **CI [#47181320998](https://github.com/manufact-test/nomusic/actions/runs/47181320998) SUCCESS** (Java/JVM-only); no Android live-stream proof and no acoustic test.
- **Gate:** #11 remains **PARTIAL**. Source-selected Track/Album, runtime child/period, active DataSource read and production-enabled path remain OPEN/PARTIAL. `SOURCE_FIRST_BATCH_READ_ONLY` stays enabled; no owner APK. BETA48 NAV68 and BETA74 untouched.

## 12. Уточнение #170 current Wzi→queue membership — 2026-12-03, задача №2

- **Код:** `HookSpec.QueueEngineContract` (`8ef9d621`) дополнен строго ограниченным, необязательным чтением *одного уникального* `List` поля `z4j`: только список оригинальных `wzi`, 1–256 элементов, любая неоднозначность отвергается. `NativeHookEntry` (`835a533f`) снимает snapshot после успешного исходного `Zaj.f` callback, не перед ним, потому что внутри callback вызывается player setter.
- **Witness:** `NativeCurrentSourceIdentityWitness` (`f5a9b136`) хранит только слабые Java-ссылки и допускает счётчик exact membership при одновременно выполненных условиях: успешный setter→Lal8, `Lyzt.M0()` тот же `Wzi` по `==`, тот же `Lfxc` object и setter epoch, а среди `Zaj.f` queue items ровно одно вхождение того же `Wzi`. Чужой receiver, предварительная очередь, Next, двойной item и `equals()` без reference identity отклоняются. **Observation only**; ни источник, ни авторизация не менялись.
- **JVM regression:** `NativeCurrentSourceIdentityWitnessTest.java`, `aaad7b95`; [source-first JVM #47181822123](https://github.com/manufact-test/nomusic/actions/runs/47181822123) **SUCCESS**. Модульная компиляция #170 на этом коде ещё не считалась доказанной, native runtime не запускался.
- **Ограничение:** даже такой exact queue membership не доказывает выбранный `Lavn/Ledj`, реальные Album/Edition, локальный файл или аудиоподмену. Исторический текущий слот у `Lzaj.f` и его фактический receiver вне синтетической проверки остаются UNKNOWN. Задачи №1–3 не повышать до PASS. 19-task release gate — **NO-GO**.

## 13. First-open TOCTOU restoration — 2026-12-03, задача №13

- **Код:** `NativeProxyDataSourceFactory.DataSourceHandler` (`a1848bc9`, `66472d7f`) обрабатывает подтверждённые отказы exact local binding между Factory admission, open precheck и реальным первым `RandomAccessFile.open`: stale generation, файл удалён/недоступен, длина уменьшилась до невозможной для первого seek. При наличии original Factory и **только до первого успешного alternate open** создаётся ровно один цельный original DataSource. После первого alternate open этот источник не может переходить на vendor bytes при Next/seek/ошибке. Malformed DataSpec не маскируется как отсутствие файла.
- **Тест:** `NativeProxyDataSourceFactoryTest.java`, `dc38a32fd0c3b8d46235a2a66fbc1aa461e0d219` — scripted generation expiry inside first open, file delete/truncate during range parsing, exact one-time fallback and malformed DataSpec rejection.
- **CI:** [source-first #47183679483](https://github.com/manufact-test/nomusic/actions/runs/47183679483) SUCCESS; [two-level Proxy #47183679452](https://github.com/manufact-test/nomusic/actions/runs/47183679452) SUCCESS. Independent JVM tests only, no owner device or full Android runtime; full №13 **PARTIAL** and global **NO-GO**.

## 14. Next / stale generation inside active file read — 2026-12-03, задачи №13–14

- **Код:** `NativeProxyDataSourceFactory.DataSourceHandler`, commit `46ef68b7fafb67f11977f21046c48190f73df409`. Exact binding проверяется повторно (1) после открытия/seek локального `RandomAccessFile`, непосредственно перед публикацией source и (2) после чтения файла, до возврата байтов Decoder DataSource. Если Next меняет generation в эти окна, прежнее содержимое не возвращается. До первого alternate open допускается один цельный publisher fallback, после первого успешного open — только fail-closed без смешивания.
- **Тест:** `NativeProxyDataSourceFactoryTest.java`, commit `cf671001ea12c752db894f200b69b5b6b86dc8e0`. Детерминированная смена generation на четвёртой проверке (во время первого open), на шестой (между read и byte-return), проверка one-source fallback и запрета original-byte mixing.
- **CI:** [source-first #47184128894](https://github.com/manufact-test/nomusic/actions/runs/47184128894) **SUCCESS**; [two-level Proxy #47184128877](https://github.com/manufact-test/nomusic/actions/runs/47184128877) **SUCCESS**.
- **Статус:** №14 `PARTIAL` (только синтетические Next race checks, реальный цикл pause/seek/repeat/VPN не пройден), №13 `PARTIAL`, overall `NO-GO`. Ни один из этих JVM успехов не доказывает production Source/renderer selection и не является разрешением на APK.

## 15. Authorized selected Track → local asset → Factory/DataSource — 2026-12-03, задача №7

- **Код:** `NativeAuthorizedLocalAssetStore.java` (`05e006bd`, `593fcfc2`) реализует worker-side материализацию разрешённого локального аудио в app-private cache. Точный Track/Album/edition и длительность + exact queue/Track/Album/source reference identities + generation + authenticated owner session. Не допускает beta placeholder IDs и чужой `sid`; session ID должен происходить из независимого текущего `/auth/sessions` ответа, а не из самого audio URL. Пригодность grant проверяется existing `NativeGrantContract`.
- **Серверный контракт без изменения backend:** `server/src/Auth/AuthService.php::sessions` возвращает ID с `current=true`; `ResolveService.php` выдаёт track/album/edition/version/duration/mime + signed session-bound audio URL; `Http/AudioController.php` проверяет token/session entitlement и выдаёт Content-Length и strong ETag `"sha256-version"`. Материализация требует полный HTTPS 200 response, без redirects, с identity encoding, ограниченной длиной, правильным MIME, SHA-256 всех полученных байтов и правильной версией. Уникальный partial файл публикуется атомарно только после всех проверок, повторной проверки exact generation и срока grant. Next/replay/logout/expiry запрещают дальнейшее использование старого binding; no title/path guess. Нет обращения к Yandex credential/private APIs и нет изменения сервера.
- **Тест:** `NativeAuthorizedLocalAssetStoreTest.java`, `c4d690f2`; workflow `e3be614c`; [#47188590299](https://github.com/manufact-test/nomusic/actions/runs/47188590299) **SUCCESS**. Синтетическая авторизованная HTTP response fixture проходит реальный код materializer → private file → existing two-level Proxy Factory → actual DataSource open/read/seek/EOF. Rejected: wrong Track/Album/edition, other session, unentitled/expired ticket, wrong queue/Track/Album/source references, malformed/truncated/overlong response, digest/version mismatch, stale Next while downloading. No file published for invalid cases. Same-ID replay cannot borrow old file.
- **Ограничения:** не выполнялся live HTTPS запрос, текущий authenticated session ID не подключён к owner UI control-plane, selected real publisher Track/Album/edition/source не подтверждены, MIME не равнозначен реальной codec compatibility. Класс не вызывается из NativeHookEntry и не является production replacement. Задачи №7, №9–13, №16–19 НЕ переводить в PASS на основании этого JVM test. #170 host previous [native ARM13 gate #47181773411](https://github.com/manufact-test/nomusic/actions/runs/47181773411) FAIL: `FIVE_SPLIT_IDENTITY_BLOCKED` / `NATIVE_ARM13_CLONE_MAIN_OR_COEXISTENCE_NO_GO`, sigBypassLevel=0; не обходить это ограничение. Overall **NO-GO**, owner APK не выпущена, BETA48/BETA74 архивы не изменены.

## 16. Порядок выполнения и реальная блокировка задачи №1 — 2026-12-03

Повторная сверка существующих результатов (без нового запуска тех же неудачных CI) выявляет несовместимость двух известных путей с критериями задачи №1:
- #170 zero-bypass: GitHub Actions [47181773411](https://github.com/manufact-test/nomusic/actions/runs/47181773411) окончательно FAILURE; `FIVE_SPLIT_IDENTITY_BLOCKED` / `NATIVE_ARM13_CLONE_MAIN_OR_COEXISTENCE_NO_GO`. Не существует проверенного живого выбранного ExoPlayer, на котором можно выполнить runtime acceptance. Не утверждать точную причину сбоя без доказательства.
- #120 BETA75: GitHub Actions [47161374786](https://github.com/manufact-test/nomusic/actions/runs/47161374786) SUCCESS для MAIN 75s, но `A1-BETA75-NAV95-Y2025-OWNER-RELEASE-20261203.md` прямо фиксирует LSPatch level 2. Этот результат не удовлетворяет действующему запрету signature/security bypass и не доказывает аудио. Архив сохраняется, не используется как разрешение на восстановление bypass.
- #120 исторические own-signer, собственный SourceStamp, совпадающие permissions: [43173312016](https://github.com/manufact-test/nomusic/actions/runs/43173312016), [43174180541](https://github.com/manufact-test/nomusic/actions/runs/43174180541) оба FAILURE; не повторять те же эксперименты без новой независимой предпосылки.
- Официальный опубликованный native source-selection интерфейс для требуемого продукта не подтверждён. Повторный поиск 03.12.2026: публичный Partner API относится к смартлинкам (https://yandex.com/support/music-artists/ru/performers-and-copyright-holders/partners-api); YaMusicSDK сам описывает использование недокументированного API (https://github.com/Yellastro2/YaMusicSDK); эти поверхности не обеспечивают требуемый native host. Это ограниченный результат поиска, не доказательство отсутствия всех возможных SDK.
- Никаких обращений к Яндексу не отправлено. Владелец ранее просил не предлагать этот маршрут. Самостоятельно менять согласованный продукт на собственный player/WebView/второй декодер нельзя.

**Условие продолжения №1:** появление конкретного совместимого, разрешённого host/interface, который стабильно запускает требуемый native single player и предоставляет его фактическую выбранную очередь без обхода защит. До этого #1 остаётся PARTIAL/BLOCKED, а дальнейшие production пункты не могут быть приняты. Не подменять отсутствие этого внешнего условия дополнительными синтетическими проверками. Состояние: PASS 0/19, PARTIAL 10/19, OPEN 9/19, NO-GO. Нет новой APK, не запускался дублирующий CI, функциональные файлы/архивы не изменены.

## 17. Приоритет №1 — фактический код player-type/engine gate, 2026-12-03

Обязательный порядок №1→№19 сохранён. Это НЕ «дополнительный регрессионный фикс» вместо №1: исправление непосредственно реализует ограничение ChromaSync mode2 (действующий original EXO player и только его queue owner), не подменяя player-type по наличию какого-то `Lc0n` объекта.

1. `HookSpec.QueueEngineContract.exactEngineForQueueReceiver` (`e72b116d`) читает только уникальные typed reference fields для version-pinned `Lyzt`, `Liln`, `Lwxc` и возвращает точную `Lfxc` ссылку. Неизвестный C0n implementor, ambiguous wrapper, null, foreign engine, receiver/delegate swap → UNKNOWN/deny. Нет equals(), ID/title, произвольных полей, mutation/auth/DRM вмешательства. Это **не подтверждает** actual selected Track/MediaPeriod.
2. `NativeHookEntry` (`efc0b7f2`) проверяет Zaj.f receiver→Lfxc identity *до* и *после* original callback, не использует queue snapshot при смене delegate; после original callback берёт Wzi List only if same receiver. Зависимость от подписанного #170 Host остается.
3. `NativeCurrentSourceIdentityWitness` (`edede707`) и `NativeHookEntry` (`aad8c756`) закрепляют `Lyzt.Lfxc` до original U/y setter, после setter и на M0 getter. Поздняя замена `Lfxc` при неизменном Wzi не даёт queue proof. Отсутствие original engine field не блокирует original app, но запрещает удостоверять queue item.
4. Регрессия `NativeCurrentSourceIdentityWitnessTest.java`: `cf51dc7b`, `8dd6d9f9`, `22ed70ca`, [source-first JVM #47190951776](https://github.com/manufact-test/nomusic/actions/runs/47190951776) **SUCCESS**. Synthetic Exo: exact engine, concrete Lyzt, direct/nested known wrappers, unknown/foreign receiver, changed delegate, returned different Wzi, engine swap during setter, old Next snapshot all fail closed; same active engine/same Wzi positive. Earlier intermediate CI failures `edede707`/`aad8c756` arose because **tests still used old two-argument unarmed probe fixture**; updated tests now explicitly provide exact engine before/after setter. Do not mask these as production success.
5. The LibXposed module still remains **READ-ONLY**, no Proxy armed, not shipped as owner APK. **№1 PARTIAL/BLOCKED** because verified production #170 host cannot yet launch without bypass; code and JVM prove gate semantics, not actual runtime callback. No change to owner-installed BETA75, BETA74, BETA48, original Yandex, backend, main/stable.

## 18. №1 strict admission — no unpinned setter may become current, 2026-12-03

`NativeCurrentSourceIdentityWitness.finish()` no longer assigns `acceptedEpoch`, `committedPlayer`, or `committedWzi` based solely on a successful setter→router link. It accepts a player epoch ONLY when the exact original `Lyzt.Lfxc` reference was non-null and unchanged before and after original `Lyzt.U/y`; `Lyzt.M0` subsequently requires the same Wzi instance and the same committed Lfxc. This avoids treating a new/rebound engine or an unarmed two-argument probe as an EXO_PLAYER credential. Historical standalone `uniqueRouterLinks` is *only* a raw nested-router counter and never proof of selected audio.

Code `af75dbfd7d414435459e2aaf9ffa1ae743b10623`; regression `47fa296637ab79fca99dde19809fb0a1a6e7a5ad`; JVM [#47191294128](https://github.com/manufact-test/nomusic/actions/runs/47191294128) **SUCCESS**. Previous `af75dbfd` intermediate CI failed because its old test fixture did not provide the new mandatory engine proof; `47fa2966` updated that fixture and added explicit unpinned fail-closed regression. Independent #170 read-only LibXposed module **Android assembleDebug** compile and readonly-protection checks PASSED in [workflow #47191256538](https://github.com/manufact-test/nomusic/actions/runs/47191256538), per completed job steps (run final post-job status may still be pending). This is a standalone module compile, **not** a working native host or owner APK. This is #1 direct engineering work, **not #1 PASS** without real native host selected-player witness; it does not activate Proxy/audio. Release NO-GO, remaining gates unchanged, protected owner archives untouched.
