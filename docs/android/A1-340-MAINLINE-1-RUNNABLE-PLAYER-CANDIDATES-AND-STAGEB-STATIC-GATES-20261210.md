# CELIKOM Android A1 — A1-340: exact Runnable Player candidates and Stage B static gate gap

Дата: 10 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Проверенный code/test checkpoint: `bb9f9b486c0bab31766d8d7ce4f3627c8eb6e75a`  
Предшествующий code/test checkpoint: `375402bc167f57639cbc6364f5117a2ee2b9891a`  
Owner-accepted audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`  
Архитектура: MAINLINE-1 only.

> Главный регламент: [CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md). A1-339 остаётся исходной картой Handler/Runnable, но её отрицательные заявления о callback graph truncation уточнены фактическим новым прогоном.

## 1. CI и границы

- [Static-only CI #48567995185 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48567995185): точечный поиск concrete Runnable.run, исправленный фактический bound 8 вместо 5.
- [Static-only CI #48568460503 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48568460503): 28 synthetic tests PASS; bounded hashed candidate witness paths.
- Авторизованный оригинальный подписанный Yandex #120: 16 splits, 6 DEX, 254 355 code bodies, 0 undecoded, 0 prototype-bound skips.
- Изменялись только `ci/a1_signed_120_player_control_dispatch_audit.py` и `ci/test_a1_signed_120_player_control_dispatch_audit.py`. Production FileInfo/grant/DTO/Cipher/decoder/AudioTrack не изменены. APK не собирали/не экспортировали; ARM13 и issuer JVM jobs SKIPPED. Owner device, signer, VPN, сеть и app data не трогали.

## 2. Concrete Runnable и Player candidate paths

A1-339: все пять Platform MediaSession callback groups достигают helper fingerprint `4AA76C4830AC`; он конструирует Runnable class `4C1E4D651485` (constructor `C6B3229AB118`) и передаёт объект с Android Handler в `F661F90F71AE`. Последний содержит Handler.post(Runnable)-shaped handoff и вызов `Runnable.run()` на аргументе.

Новый exact type selector нашёл **ровно один** body для `4C1E4D651485.run():void`: fingerprint `B5F6C653F131`. Его summary декодирован; 20 invoke callsites, 15 instance field reads. Это конкретный body, не произвольный один из 1 248 Runnable implementations.

В новом **over-approximating** 8-edge graph найдены кратчайшие **кандидатные**, а не доказанные runtime-пути:

- Pause: `B5F6C653F131 → 35B15A37FE64 → DF8D95FE3432` (2 edges).
- Play/Resume: `B5F6C653F131 → 35B15A37FE64 → 8A0077718452 → 8E1D4FB65F21` (3 edges).

Метод `35B15A37FE64` не находится среди direct invoke method fingerprints тела `run()`; первое ребро возникает при раскрытии interface-implementor candidates. В `run()` есть interface call `EC1BB6B65E5E` с 22 package implementors, а receiver имеет register provenance `FIELD`, тип `INTERFACE`, но не доказанный concrete object. Поэтому эти пути **НЕ** означают доказанный dispatch к текущему Yandex Player.

В отчёте `exact_handler_runnable_run.graph_truncated=true` и `path_search_truncated=true`. После корректной передачи 8-edge bound и truncated-node tracking `global_callback_reachability_truncated` показывает по 2 truncated paths во всех пяти callback-группах (Play/Resume, Pause, Seek, Next, Previous). Основной callback→Player result всё ещё пустой, но не полный. Прежнее отсутствие truncation в A1-339 относится к старому запуску/конфигурации и **не является текущим отрицательным доказательством**.

## 3. Stage B: обнаруженное статическое различие условий

Источник: `StageBAudioEvidence.reconcileLateIssuerForSelectedSource(String)` и `NativeSourceBatchTrace`.

- `hasCurrentOriginalSetterForIndependentAlbum(wrapper,track,realAlbum,source)` допускает текущий успешный setter, где сохранённый `Frame.album` равен **wrapper token** либо **independent real Album** (при exact wrapper/track/source и uniqueness guards).
- Следующий `confirmExactIssuerForCurrentOriginalSource(wrapper,track,realAlbum,source,issuerId)` требует `f.album.get()==album` — то есть **только real Album**, не wrapper-token. Одновременно требует `identified`, exact originalPublisherId, successful current frame, exact refs и `idOrigin` из {ORIGINAL_CREATOR_KEY, ISSUER_ASYNC}.
- В `NativeSourceBatchTraceTest.testCurrentIndependentAlbumFromOriginalWrapperToken` token→independent Album bridge подтверждён как разрешённый для первого метода. В `testLateIssuerMustMatchCurrentOriginalSourceAndCannotPromoteGrant` положительный случай `confirmExactIssuer...` использует real Album. Отдельного положительного token→issuer test нет.

**Статический факт:** первое условие может быть истинно при wrapper-token, а второе отвергает такой frame. Это возможная точная причина Stage B `NO_CURRENT_SOURCE` для конкретного поколения, но последнее owner TXT не содержит доказанной per-response причины и текущую реализацию нельзя объявлять дефектной только по этому факту: строгий issuer attestation guard может быть намеренным. **Не ослаблять проверку без подтверждённого случая.**

Не смешивать Stage B с patch gate: `ORIGINAL_SOURCE_JOIN` не блокирует DTO patch. Для patch нужны eligible FileInfo response + signed grant. В A1-334 eligible response не имела grant после Resolve NOT_FOUND, поэтому `DTO_PATCH=0`.

## 4. Следующие работы

1. Статически установить field write/read provenance для интерфейсного receiver в `B5F6C653F131.run()`; классифицировать первое ребро к `35B15A37FE64` как exact receiver dispatch либо только interface candidate. Проверить цепочку callback→`4AA76C4830AC`→`F661F90F71AE`→конкретный `run()` без глобального раскрытия 1 248 Runnable.
2. Проверить по тому же правилу receiver identity на Play/Pause paths и отдельно Seek/Next/Previous; не делать вывод об отсутствии пути при truncation.
3. Разобрать `B172064DDBF3` (implementors `7BF9B4B36655`, `4F848F0FFCB5`), в том числе `C19AC1065022 → 615C7B5627BB`, не назначая контракт по догадке.
4. Отдельно закончить статическую carrier/identity-карту DTO→Cipher→Codec→AudioTrack.
5. Для Stage B, если нельзя установить фактическое значение `Frame.album` и точный per-response gate из уже имеющихся evidence, подготовить **только** read-only reason categories для одной комплексной APK; не менять patch gate.
6. По полной карте — доказательная очистка; только потом существующая `server/src/Admin/AdminPanel.php`.

**Запреты:** MAINLINE-1 only, SOURCE_FIRST READ_ONLY/NOT_CONNECTED; не включать PCM/alternate Exo; не менять рабочую аудиоцепочку, signer, VPN, сеть, данные, установку и не публиковать. Owner album PASS (10–20 песен, включая «Ау» и «Метамфетамир») не повторять. `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence` не удалять: `retire_proof=false`.
