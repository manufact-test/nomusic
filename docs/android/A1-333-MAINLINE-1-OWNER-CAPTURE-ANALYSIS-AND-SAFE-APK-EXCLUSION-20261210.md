# A1-333 — MAINLINE-1: разбор owner capture и безопасное исключение кандидатов из APK

> **Текущая передача работы:** сквозная карта FileInfo/Cipher, Player controls и diagnostic/export path обновлена в [A1-337](A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md); актуальная точка и следующие действия — в [NEXT-CHAT.md](NEXT-CHAT.md). Этот файл сохраняет исторические доказательства; его старые next-step/HEAD инструкции не переопределяют A1-337 и главный регламент.

> **Приоритет 10.12.2026:** текущие цели, порядок работ и правила определяет [CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md). Технические факты этого документа сохраняются как исторические доказательства, но старые предложения о немедленной APK/диагностике/удалении применять только если они не противоречат главному регламенту. Ручной PASS альбома остаётся принятым; повторять его без регрессии не нужно.

Дата: 10 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Кодовый checkpoint: `5fab5f452526fc87cad7980774c72f0aa4b1bd44`  
База перед staged-exclusion: `d7b38caa424e026b62c89c2281e683efe787da34`  
Owner-accepted audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`

**Это подготовительный этап очистки, не удаление исходников и не изменение аудиоархитектуры.** Три доказанно не вызываемых production-кандидата исключены из следующего APK; код и тесты сохранены для финального удаления только после следующей проверки.

## 1. Файл и качество последней диагностики

Файл владельца: `CELIKOM-A1-Diagnostics-1796886522195.txt`.

- 2256 строк, 199460 bytes.
- Основная сессия: 686 событий, 59904 bytes при лимите 262144.
- Prefix 32649 bytes, tail 27255 bytes.
- Tail dropped bytes/events: 0; truncated events: 0.
- Export write failures: 0; context buffered: 117; context missing/pending/filtered: 0.
- Passport process counters отдельно обозначены как `COUNTERS_NOT_OBSERVED`; не объединять их с основной сессией.

Экспорт пригоден для анализа.

## 2. MAINLINE-1: что доказано и чего нет

### FileInfo / Grant / DTO / Cipher

- FileInfo response hook зарегистрирован. ParseResponse и ResponseBody getter hooks не зарегистрировались; в этой сессии они не доказаны как необходимые для успешного пути.
- Зафиксированы четыре track generations. Во всех четырёх итогах `PATCHED_NO`; суммарно `DTO_PATCH_0`.
- Два ответа имели совпадающий TrackId, но response join закончился `RESPONSE_NOT_ELIGIBLE` и `NO_CURRENT_SOURCE`.
- Два Resolve были APPROVED, два signed grant прошли validation, два AudioRange прошли validation, два GrantCache завершились COMPLETE_ACCEPTED. Это подтверждает работу отдельных этапов grant/cache, но не DTO patch.
- Три marker Cipher init, ноль связанных Cipher instances и ноль first successful passthrough. Три Cipher объекта остались unbound.
- Correlation quality: unbound trace events 31; binding attempts 36; unbound Cipher instances 3; unbound Cipher passthrough calls 14242; ambiguous 0; evicted 0.
- Codec configure 2, start 5, flush 3; AudioTrack play 5, pause 4, flush 3, stop 3, release 3. Эти события реальные, но track correlation для них не установлена.

**Вывод:** текущий TXT не доказывает применение FileInfo DTO patch и не доказывает точную цепочку DTO → Cipher → Codec → AudioTrack. Не назначать Cipher последнему по времени треку. Не менять marker key, DTO URL, Cipher transform, grant или output ради диагностики.

### Исходный Yandex source / Exo / Renderer

- В `A1_SOURCE_BATCH` одна целевая сессия; S01–S08 помечены как `SAME_SELECTION`.
- Отдельные probes подтверждают exact current creator/source join, живые Track/Source/Album refs на момент экспорта, S02 Track+Album lineage PASS и S08 current Track/Album/source chain PASS.
- S03 Factory и S04 Child callbacks наблюдались; S06 Period prepare — один; S07 DataSource open — MANY; исходные Exo open и positive read callbacks — MANY.
- Важно: прямой счётчик `SESSION_1_SOURCE_EVENT_S08_RENDERER` равен NONE, хотя batch S08 имеет SAME_SELECTION и отдельная проверка current Track/Album/source chain дала PASS. Не называть каждое ребро S01–S08 доказанным только по batch.
- Первый open проверил точную исходную Child/Descriptor/Factory/nested Factory цепочку, но deferred admission был отклонён. Владелец получил `ORIGINAL_OPEN_RETURNED`; другой Child не вернулся.
- Stage B: исходные Exo factory/open/read активны, IO failures нет; `FIRST_OPEN_DEFERRED_ARM_ACCEPTED=NONE`; `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING=MANY`.
- Legacy summary: renderer attach 2, Exo open observed 19, Child observed 2, deferred attempt 1, different Child returned 0, alternative Exo open 0, alternative Exo positive read 0.
- Native renderer: original reads присутствуют; alternative source read — NONE; `LIVE_RENDERER_ALT_SOURCE_NO_ROUTE_CURRENT_PERIOD=MANY`; B99 alt read probes — NONE.
- `A1_SOURCE_BATCH SOURCE_FIRST=NOT_CONNECTED`; `SEEK=NOT_VERIFIED`.

**Вывод:** исходный путь Yandex действительно выполняет Exo open/read. Старый альтернативный source/Child→Factory в этой сессии не стал текущим источником и не передал альтернативные байты. Наблюдатели этого кластера полезны для карты исходного пути; весь кластер отключать нельзя.

### Controls и PCM

- MediaSession setCallback hooks 2, вызовы setCallback 2, callback methods 13; фактических callback invocations — 0.
- Это не опровергает реальные действия владельца: AudioTrack pause/flush/stop события присутствуют, но они unbound. MediaSession registration нельзя выдавать за доказательство pause/resume/seek. Seek в source batch не подтверждён.
- PCM trial: IDLE; output writes NONE; accepted bytes 0; write attempts 0; sink selected 0; completed FALSE. Это подтверждает отсутствие PCM-инъекции в этой сессии, а не отсутствие штатного аудио.
- #170 observer: attach YES, target NO; все downstream identity/reader/owner counters нулевые. Целевые #170 hooks не работали на текущем #120 host.

### Metrica

Есть 9 общих `EXC_OTHER` и 8 безопасных fingerprint samples. Это не доказательство аудиодефекта; не добавлять raw stack traces, URL, токены или приватные данные.

## 3. Что можно безопасно вывести из следующего APK

В предыдущем APK DEX inventory подтвердил, что три сильных orphan-кандидата всё ещё были упакованы:

| Класс | Production refs | Что это | Решение |
|---|---:|---|---|
| `NativePcmProbe` | 0 | Исторический BETA48 one-shot PCM tone probe; есть только тестовые/CI/config refs | Исключить из APK, исходник и тест оставить |
| `NativeProductionFactoryProxyGate` | 0 | Не подключённый production Factory preparation helper | Исключить из APK, исходник и тест оставить |
| `NativeSourceInstanceFence` | 0 | Чистая модель identity fence для будущего тестового host; Yandex hook не подключён | Исключить из APK, исходник и тест оставить |

Статический inventory дополнительно проверяет отсутствие production text refs, direct callsites и literal/reflection candidates. В Gradle добавлены исключения и для sourceSet, и для JavaCompile, потому что AGP sourcepath auto-discovery может обойти только sourceSet filter.

**Исходники и JVM tests не удалены.** В каждом классе оставлена заметка A1-333; это staged retirement, не `UNUSED_PROVEN`. Новый DEX inventory обязан завершиться только при наличии всех required classes и отсутствии всех трёх staged candidates. Если любой кандидат снова попал в DEX — APK gate FAIL.

## 4. Что намеренно не отключали

- `NativeHookEntry`: #170 entrypoint. Последний static inventory: production refs 4, direct candidate 1, literal/reflection candidates 9; owner capture показывает attach YES / target NO. Пока не разобраны все references/entry registration, исключать нельзя.
- `NativeOwnerControlPlane`: смешанный класс — активная FileInfo grant/cache цепочка плюс старый source-first код. Не удалять целиком.
- `NativeTrackIdBetaPolicy`: shared dependency нескольких подсистем. Не удалять целиком.
- `ExitCallsiteWitness`, `StageBAudioEvidence`, `NativeRendererStreamEvidence`, `NativeEarlySourceLifecycleBridge`, `Native120LiveChildFactory120`, `Native120Mode0Ir8ChildBridge`, `NativePcmAlternateDecoder/Mixer`, `NativeExoAlternateByteRoute`: mixed observer/legacy clusters. Их hooks реально регистрируются и часть наблюдателей входит в исходный путь; текущая подмена при этом остаётся gated/read-only. Разбирать группами, не вырезать по нулевому счётчику.

Не менять `SOURCE_FIRST_BATCH_READ_ONLY=true`. Не трогать FileInfo grant, DTO patch, marker key, Cipher transform, Codec, AudioTrack и рабочий owner signer.

## 5. Что должно подтвердить следующее APK

1. JVM/static inventory проходит; production refs у трёх staged candidates остаются нулевыми.
2. Gradle compile проходит с exclusions в sourceSet и JavaCompile.
3. ARM13 publisher-first/native gate проходит; инфраструктурный boot failure отдельно классифицировать, не как аудиорегрессию.
4. Owner signer совпадает с текущей установленной версией.
5. Реальный собранный DEX содержит все required MAINLINE classes, но не содержит `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence` и #170-only G73 classes.
6. Только после всех gates — один private draft APK, тот же signer, in-place update на существующей установке.

После установки: один короткий capture на уже известном треке `Как в 2010-м`: play → pause/resume → одна seek. Не проходить полный альбом; не удалять приложение/данные; не выходить из аккаунта; не менять VPN или сеть.

## 6. Следующие нерешённые вопросы

- Найти доказуемый object/callsite carrier для DTO → Cipher. Подписанный #120 DEX audit из A1-332 не нашёл FileInfo → Cipher пути в пределах 1–3 intra-DEX call edges; не добавлять guessed runtime joins.
- Разобрать реальный Player control dispatch для play/pause/seek/next: MediaSession callbacks не вызывались, а AudioTrack события не привязаны к Track generation. До нахождения точной signed #120 ABI не добавлять guessed hooks.
- Сопоставить S08 batch с реальным renderer callback и объяснить, почему прямой S08 event counter NONE при PASS отдельного Track/Album/source chain.
- После следующего TXT провести финальную группировку legacy classes. Удалять только доказанные `UNUSED_PROVEN` классы вместе с их тестами и CI. Не удалять сейчас.

**Итог:** три безопасных кандидата выведены из следующего APK без удаления их исходников. Основная аудиоархитектура не менялась. Следующий шаг — CI и один проверочный APK, а не новая серия точечных диагностик.


## 7. Execution checkpoint после staged exclusions

- На промежуточном commit `cc3c14c` первая CI-волна выявила две ошибки именно в проверочных gates, не в аудиоповедении:
  1. `a1_mainline_runtime_inventory.py`: ошибка lookup `KeyError: NativePcmProbe`; исправлено в `5fab5f4`.
  2. `android-a1-native-renderer-observer-jvm.yml`: assertion проверял устаревший marker `MAINLINE_1_FILEINFO_CIPHER_CORRELATED_SESSION_20261209`; обновлён на новый marker `MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210` и добавлена проверка отсутствия старого marker.
- Актуальный HEAD: `5fab5f452526fc87cad7980774c72f0aa4b1bd44`.
- [Renderer observer JVM #48495543488](https://github.com/manufact-test/nomusic/actions/runs/48495543488) — PASS.
- [MAINLINE-1 diagnostic JVM/static #48495543471](https://github.com/manufact-test/nomusic/actions/runs/48495543471) — JVM/static PASS; ARM13 job `148977158231` на момент handoff IN_PROGRESS.
- [#170 read-only compile #48495543475](https://github.com/manufact-test/nomusic/actions/runs/48495543475) — build job `148976783867` завершился PASS; owner-update skipped, APK этим run не выпускался.
- APK ARM13, owner signer, DEX inventory и private draft ещё не подтверждены. Run `#48416781371` относится к старому APK и не может служить доказательством staged exclusions.
- Следующий шаг: дождаться трёх указанных runs; при полном PASS проверить DEX APK на обязательные классы и отсутствие трёх staged candidates, затем owner signer и private draft artifact. При FAIL исправлять только установленную причину по логу. Никаких owner действий до готового и проверенного private draft APK.
