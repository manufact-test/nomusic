# CELIKOM Android A1 — MAINLINE-1 cross-DEX control dispatch, Stage B and identity update

**Дата:** 10.12.2026  
**Репозиторий:** \`manufact-test/nomusic\`  
**Ветка:** \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`  
**Code/test checkpoint:** \`f0c1b0fa5fae65e62a1b8434602680bff35a9b6f\`  
**Live HEAD перед этим документационным обновлением:** \`f0c1b0fa5fae65e62a1b8434602680bff35a9b6f\`  
**Owner-accepted audio baseline:** \`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261\`  
**Архитектура:** MAINLINE-1 only.

## 1. Scope and safety

Это продолжение A1-337. Изменены только два файла статического CI-аудита:

- \`android/native-yandex-hooklab/ci/a1_signed_120_player_control_dispatch_audit.py\`
- \`android/native-yandex-hooklab/ci/test_a1_signed_120_player_control_dispatch_audit.py\`

Сравнение с исходным live HEAD пользователя \`19e3b54dda255eb167c326ed25d806507c6245e4\` показывает только эти два файла. Production audio source, FileInfo/Cipher, decoder, AudioTrack, app data, signer, VPN и сеть не менялись.

Последний CI: [#48548135889 — PASS](https://github.com/manufact-test/nomusic/actions/runs/48548135889).

- 18 synthetic tests PASS.
- Оригинальный подписанный Yandex #120: 16 splits, 6 DEX.
- 254 355 code bodies.
- 0 undecoded code bodies.
- 0 prototype-bound skips.
- \`owner_audio_modified=false\`.
- APK не собирался и не экспортировался; JVM/native ARM13 jobs SKIPPED; owner device не затрагивался.

## 2. Player / MediaSession dispatch map

### Confirmed direct Player API calls

- Play/Resume: 9 Player API callsites.
- Pause: 12 Player API callsites.
- Прямые Player API callsites для Seek/Next/Previous не найдены.

### Session registration and transport controls

- Platform MediaSession \`setCallback\`: 4 registration callsites.
- Platform TransportControls: 2 callsites — Play 1, Pause 1.
- Media3 session callback/transport callsites: 0.
- Вызовы TransportControls \`seekTo\`, \`skipToNext\`, \`skipToPrevious\` не найдены.

### Seek

Найдено ровно 2 generic \`seekTo\` callsites:

- caller family: Kotlin lambda/coroutine;
- owner: точный Android \`MediaPlayer\` class;
- prototype: один \`int\` argument, void return — контракт \`MediaPlayer.seekTo(int)\`;
- owner внешний, in-package method body отсутствует;
- target не принадлежит обнаруженному ExoPlayer Player API.

Следовательно, эти два вызова нельзя выдавать за Seek текущего Yandex Player. Это отдельный Android MediaPlayer API path. Связь с текущим playback Player не доказана.

### Next / Previous / MediaSession callback bodies

В подписанном пакете есть по 2 callback method bodies для каждого из:

- \`onPlay\` / \`onPause\`;
- \`onSeekTo\`;
- \`onSkipToNext\`;
- \`onSkipToPrevious\`.

Callback bodies вызывают общие opaque interface methods и abstract-class methods. Их package implementor bodies найдены, включая межDEX реализацию. Но категории известных queue/state/custom/generic command APIs в этих прямых вызовах не обнаружены. Android Handler, Executor и Kotlin coroutine handoff callsites непосредственно в callback bodies также не обнаружены.

### Bounded cross-DEX traversal

Добавлен global tuple-keyed graph \`(dex_index, method_id)\`:

- exact method-body edges across DEX;
- bounded interface/abstract implementor edges;
- callback roots и Player action nodes сохраняют DEX identity;
- reachability до 8 edges;
- frontier limit 512;
- skipped interface expansion и reachability truncation отдельно учитываются.

Результат:

- Player API reachability от Platform MediaSession callback bodies в пределах bounded 8-edge graph: **NONE**.
- \`global_callback_reachability_truncated={}\`.
- \`global_callback_interface_dispatch_truncated={}\`.
- В целом по приложению 28 447 interface callsites превысили per-callsite implementor cap, но ни один из этих truncated nodes не оказался в исследованной достижимой callback-ветке до установленной глубины.

Это сильное bounded static negative, но не доказательство отсутствия всех runtime paths: reflection, callback object arguments, binder/system dispatch и неразрешённая virtual dispatch остаются вне доказанного графа. \`runtime_dispatch_proven=false\`, \`virtual_dispatch_resolved=false\`, \`cross_dex_call_paths_resolved=false\`.

## 3. Queue / command interface gap

Для callback bodies обнаружены повторяющиеся opaque interface signatures двух семейств:

- owner family OTHER;
- owner family Android Support Media Compat.

Также присутствуют callback-specific abstract methods. Их implementation bodies в package есть, но до Player API путь не достигается в bounded graph.

Известные имена queue/state/custom/generic command методов теперь отдельно классифицируются анализатором. В последнем отчёте такие named categories для callback bodies не появились. Значит, оставшийся вопрос — не «пропущен ли стандартный \`skipToNext\` вызов», а что именно делают эти opaque interface/abstract implementations и не используют ли они callback object/argument dispatch.

Следующий статический шаг: разобрать эти implementor bodies и способы передачи callback/command объектов. Не считать их queue/command interfaces, пока контракт не подтверждён.

## 4. Stage B: \`NO_CURRENT_SOURCE\`

Stage B source attribution остаётся отдельной диагностической корреляцией и не является условием DTO patch.

Реальная DTO patch gate:

1. eligible FileInfo response;
2. пригодный signed grant для response TrackId;
3. корректное тело ответа.

В owner TXT eligible response прошла FileInfo shape/request checks, но Resolve вернул \`NOT_FOUND\`, поэтому grant отсутствовал и \`DTO_PATCH=0\`. \`ORIGINAL_SOURCE_JOIN=NO_CURRENT_SOURCE\` не является причиной запрета patch и не должен смешиваться с grant gate.

### Что статикой и owner TXT подтверждено

- Current creator source join: exact target source generation.
- Track / Album / playerSource refs живы.
- Creator Track + Album birth exact.
- Current successful setter Album bridge exact.
- Source batch stages показывают ту же выбранную source generation.
- Stale issuer ticket counter: NONE.

### Что требует финального различения

\`reconcileLateIssuerForSelectedSource\` требует точного совпадения:

- async issuer ID == original creator constructor key;
- issuer ticket соответствует creator;
- wrapper / Track / Album / playerSource совпадают по identity;
- link не conflicted и weak refs живы;
- текущий successful setter generation соответствует тому же source;
- \`NativeSourceBatchTrace.confirmExactIssuerForCurrentOriginalSource\` подтверждает \`identified\`, \`originalPublisherId\`, setter wrapper, Track, Album, source и допустимый ID origin.

Текущий TXT подтверждает source/creator/setter tuple, но не содержит reason code для каждого отказа конкретного FileInfo response. Поэтому наиболее вероятный оставшийся gate — несовпадение response issuer TrackId / async ticket с original creator key текущего source. Это гипотеза, не доказанный точный отказ. Нельзя менять этот код или принудительно ставить \`ISSUER_ASYNC\` без reason-coded evidence.

Если дальнейшая статика не различит условия, в одну комплексную diagnostic APK добавить только безопасные reason categories без raw IDs и без изменения patch gate.

## 5. DTO → Cipher → Codec → AudioTrack identity

В \`FileInfoPlaybackCorrelation.java\`:

- DTO patch → Cipher: unique recent candidate window 30 s;
- Cipher → Codec: unique recent Cipher candidate window 30 s;
- Codec → AudioTrack: unique recent Codec candidate window 30 s;
- после binding конкретные Cipher/Codec/AudioTrack objects удерживаются через WeakHashMap/object identity;
- ambiguity fails closed.

\`CelikoCipherPassthrough.MARKER_KEY\` — постоянный marker, не уникальный token конкретного DTO. Поэтому exact cross-stage object identity DTO → Cipher → Codec → AudioTrack пока не доказана. Никаких изменений windows или marker key не делать.

Следующий статический шаг: cross-DEX exact method-body/field carrier map вокруг FileInfo key construction, SecretKeySpec/Cipher.init и codec creation. Не менять рабочую цепочку.

## 6. Следующие задачи

1. Продолжить исследование opaque queue/command interface implementors и callback object/argument dispatch.
2. Зафиксировать точный Seek path: Android MediaPlayer API — отдельный путь, не текущий Player.
3. Завершить статическую карту DTO → Cipher → Codec → AudioTrack и определить, существует ли штатный identity carrier.
4. Дожать Stage B failure attribution статически; если невозможно — подготовить reason-coded read-only диагностику для одной комплексной APK.
5. Только после общей карты — доказательная очистка кода, тесты и CI.
6. После очистки — существующая веб-админка \`server/src/Admin/AdminPanel.php\`.

## 7. Жёсткие ограничения

- MAINLINE-1 — единственная рабочая архитектура.
- SOURCE_FIRST — READ_ONLY / NOT_CONNECTED.
- Не включать PCM и alternate Exo.
- Не менять рабочую FileInfo/Cipher цепочку без конкретного воспроизводимого дефекта.
- Не удалять код по догадке или нулевым счётчикам.
- NativePcmProbe, NativeProductionFactoryProxyGate и NativeSourceInstanceFence физически не удалять: \`retire_proof=false\`.
- Не менять VPN, сеть, данные приложения, установку и signer.
- Не публиковать приложение.
- Не собирать APK, если вопрос решается статически.
- Не повторять owner album pass: подборка 10–20 песен, включая «Ау» и «Метамфетамир», остаётся принятой.

**Итог:** Play/Pause имеют подтверждённые прямые Player API вызовы. Generic Seek — Android MediaPlayer.seekTo(int), не Player. Next/Previous callback entrypoints найдены, но их opaque command/interface path до Player пока не раскрыт. Stage B и DTO→Cipher object identity остаются отдельными статическими пробелами.


## 8. Follow-up A1-339 — deeper callback argument flow (10.12.2026)

A1-338 сохраняет исходный cross-DEX / Stage B snapshot. Его следующий шаг и часть формулировок о callback handoff superseded [A1-339](A1-339-MAINLINE-1-MEDIASESSION-RUNNABLE-DISPATCH-20261210.md).

- CI #48555390804 PASS, 25 tests; signed #120 inventory unchanged at 16 splits / 6 DEX / 254 355 bodies / 0 undecoded.
- Expanded argument provenance reveals that all five MediaSession callback groups reach common helper 4AA76C4830AC; it creates concrete Runnable type 4C1E4D651485 and passes it with an Android Handler field to helper F661F90F71AE, which calls an Android Handler handoff and Runnable.run().
- This establishes a static Handler/Runnable handoff, not a Player API call. The exact run() implementation for 4C1E4D651485 is the next priority.
- Shared interface B172064DDBF3 resolves to two package implementors; one path carries a PLATFORM_MEDIA_SESSION field into helpers C19AC1065022 and 615C7B5627BB. Its semantic contract remains unclassified.
- Main 8-edge callback→Player reachability remains empty, but the secondary body census has interface-dispatch truncation for all five groups and a 96-body cap for Next/Previous. Do not claim complete nested graph closure.
- Stage B and DTO→Cipher→Codec→AudioTrack remain open, separate questions. No production audio changes, APK build/export, owner-device action or physical cleanup occurred.
