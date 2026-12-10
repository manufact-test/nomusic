# CELIKOM Android A1 — A1-340 exact Runnable and bounded Player candidate paths

**Дата:** 10.12.2026  
**Code/test checkpoint:** `bb9f9b486c0bab31766d8d7ce4f3627c8eb6e75a`  
**Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`  
**Архитектура:** MAINLINE-1 only.

## Проверенная работа

Изменены только `ci/a1_signed_120_player_control_dispatch_audit.py` и `ci/test_a1_signed_120_player_control_dispatch_audit.py`. Production audio/DTO/Cipher/Codec/AudioTrack, signer, APK, device, сеть и данные приложения не тронуты.

[CI #48567995185](https://github.com/manufact-test/nomusic/actions/runs/48567995185) — SUCCESS, 27 synthetic tests.  
[CI #48568460503](https://github.com/manufact-test/nomusic/actions/runs/48568460503) — SUCCESS, 28 synthetic tests; 16 issuer-signed splits, 6 DEX, 254 355 code bodies, 0 undecoded.

Исправлен реальный дефект предыдущего глобального анализа: два вызова обхода использовали `max_depth=5` при заявленном лимите 8; теперь оба используют `MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH=8` и учитывают truncated interface nodes. Это изменило интерпретацию: у всех пяти MediaSession callback groups в восьмиуровневом обходе отмечены по два truncated путевых узла. Старую формулировку «callback truncation отсутствует» больше не использовать.

## Конкретный Runnable

A1-339 выделил тип `4C1E4D651485` на Handler.post(Runnable)-shaped вызове. Теперь по fingerprint класса найден **ровно один реальный `run()V` body**:

- body fingerprint `B5F6C653F131`;
- 68 инструкций, 20 вызовов, 15 instance field reads;
- внутри нет доказанного прямого Player API вызова;
- один interface target `EC1BB6B65E5E` имеет 22 возможных реализации (список обрезан до 16 в body summary);
- другой `F7F461075D85` — две реализации.

Из точного `run()` bounded candidate graph (8 edges) находит потенциальные Player actions `PAUSE` на глубине 2 и `PLAY_RESUME` на глубине 3, но `graph_truncated=true`. Эти результаты — **кандидаты**, НЕ реальный dispatch и НЕ подтверждение current Player receiver.

Shortest candidate method-body chains (только хешированные fingerprints):

- Pause: `B5F6C653F131 → 35B15A37FE64 → DF8D95FE3432`.
- Play: `B5F6C653F131 → 35B15A37FE64 → 8A0077718452 → 8E1D4FB65F21`.

`35B15A37FE64` не находится среди direct invoke target fingerprints точного `run()`. Значит первый переход нельзя считать доказанным прямым вызовом. Требуется уточнить конкретный receiver / interface implementor dispatch. Сам Player receiver ещё не доказан.

Никаких подтверждённых прямых Seek/Next/Previous Player API вызовов по-прежнему нет. Два generic Seek callsites принадлежат Android MediaPlayer.seekTo(int), не исходному ExoPlayer Player.

## Ограничения и следующие статические шаги

1. Разобрать, как конкретный `run()` получает interface receiver, какие 22 implementation candidates относятся к нему, и можно ли сократить их до exact concrete receiver по объектам/полям. Сначала исследовать `EC1BB6B65E5E` и первый переход к `35B15A37FE64`; не принимать все кандидаты за runtime-вызовы.
2. Связать helper/receiver с текущим original Player, затем оценить Seek/Next/Previous через тот же command/control объект; не делать выводы по одному имени метода.
3. Отдельно разобрать shared interface `B172064DDBF3` из A1-339.
4. Отдельно продолжить DTO→Cipher→Codec→AudioTrack exact carrier и Stage B issuer/source join reason. Последний owner TXT уже разобран: `NO_CURRENT_SOURCE` не является DTO patch gate; при Resolve NOT_FOUND grant отсутствовал и `DTO_PATCH=0`.
5. Если статика не закроет пробел, сформировать единый перечень строго read-only диагностик для **одной** комплексной owner APK, не запускать мелкие APK.

**Не делать:** переход на SOURCE_FIRST/PCM/alternate Exo; изменение FileInfo/Cipher/decoder/audio; физическое удаление staged классов при `retire_proof=false`; VPN/сеть/reinstall/signing/release; повторный owner album pass.

**Статус:** точный Runnable.run() локализован, оба кратчайших candidate paths записаны, неоднозначность interface receiver всё ещё открыта.

## Дополнительный статический результат — Stage B Album gate (без изменения runtime)

В `StageBAudioEvidence.reconcileLateIssuerForSelectedSource` после проверки issuer/creator key, ticket, Track, Album, source и текущего setter последовательно используются два НЕэквивалентных предиката `NativeSourceBatchTrace`:

- `hasCurrentOriginalSetterForIndependentAlbum(wrapper, track, album, source)` допускает точный текущий successful setter, у которого `Frame.album` указывает **на wrapper-token либо на независимый real Album** (при прочих строгих условиях uniqueness и exact refs).
- `confirmExactIssuerForCurrentOriginalSource(wrapper, track, album, source, issuerId)` требует `f.album.get()==album` **строго real Album**, а также `identified`, exact originalPublisherId, successful current frame, exact refs и допустимый `idOrigin`.

В `NativeSourceBatchTraceTest.testCurrentIndependentAlbumFromOriginalWrapperToken` положительный token→real-Album bridge уже проверяется. Положительные тесты `testLateIssuerMustMatchCurrentOriginalSourceAndCannotPromoteGrant` передают в setter реальный Album, а не wrapper-token. Таким образом, есть подтверждённая статическая ситуация, где первый gate PASS, а второй REJECT; точную причину `NO_CURRENT_SOURCE` для последнего owner TXT это **не устанавливает**, и отдельная строгость issuer-provenance может быть намеренной. **Не ослаблять gate и не менять production code на основании одной статики.** Если существующие owner evidence не различат эти исходы, достаточно безопасных reason codes в единой read-only диагностике.

Stage B `ORIGINAL_SOURCE_JOIN` не является DTO patch gate; в A1-334 eligible FileInfo response не получила signed grant после Resolve NOT_FOUND, поэтому `DTO_PATCH=0` независимо от результата Stage B.
