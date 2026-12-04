# CELIKOM Android A1 — №221: exact signed #120 Album.if String getter НЕ ведёт в original source chain

**04.12.2026. Только главная [спецификация №204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md).** Прямое продолжение №220; никаких новых подходов, #170 APK, отдельного плеера или ослабления issuer source/edition gates.

## Новый реальный издательский DEX результат

Коммит `f84465eb021f9c3f28ff776b164c121f29f0e3ac` расширил существующий **закрытый**, SHA-pinned issuer #120 accessor scanner. Он проверяет только *уже найденный* obfuscated оригинальный `Album.if():String` по исходному подписанному DEX и его **прямые callsites у точных source-chain owners**; только конечные числа/булевы verdicts, никаких source DEX, значений ID, account/media или произвольных внутренних имён. [CI #47396353898](https://github.com/manufact-test/nomusic/actions/runs/47396353898) — **SUCCESS**.

Факты: `album_if_string_direct_original_field_getter=true`: оригинальный `Album.if():String` действительно сразу возвращает одно String field **с данного Album instance**, без вызовов/ветвлений. **Но семантика ID неизвестна.** `album_if_string_source_role_callsite_census` — **ровно 0** прямых вызовов этого getter во всех проверенных original source-chain ролях: Track creator, Track continuation, Track Flow, source setter, descriptor continuation/builder, media source, Child Factory, Child MediaItem и Track model. Следовательно, на этом **точном** original source пути нельзя считать `Album.if()` извлечённым издательским AlbumId. Это ограниченный direct-callsite audit, **НЕ** доказательство отсутствия ID в других originals или косвенных caller chains.

В дополнение к №220: `album_semantic_id_candidate=false` и `independent_edition_candidate=false` в публичных / whitelisted Track/Album field/getter names. Не повышать obfuscated field getter до issuer AlbumId по одной форме. Не повторять whitelist/direct-callsite scan без новой конкретной гипотезы.

## Интегрированное code состояние

`61a43cb9` → `70db44ff`: реальный #120 `StageBAudioEvidence` различает независимый constructor/Flow Album и wrapper-token настоящего current original setter, не переносит старую epoch после Next. JVM [#47395186039](https://github.com/manufact-test/nomusic/actions/runs/47395186039) **SUCCESS**, signed audit [#47395185921](https://github.com/manufact-test/nomusic/actions/runs/47395185921) **SUCCESS**, clone standalone [#47395185812](https://github.com/manufact-test/nomusic/actions/runs/47395185812) **SUCCESS**. Native ARM13 [#47395185732](https://github.com/manufact-test/nomusic/actions/runs/47395185732) **FAILURE именно в Android13 guest boot (ARM64 + ARMv7)** при успешном Java job, а не аудиоподмене.

## Дальше строго по №204

Нужны независимо доказанные publisher `TrackID+AlbumID+editionID` и current `PlaybackInfo/Timeline + SLOT_B/PeriodID` **до** первого actual opened source; exact original `Ir8→Factory→DataSource`, S02/S08, signed approved owner file и positive **alternate** `open/read` у единственного штатного decoder. Издательский Album ID и edition могут быть в иной original metadata/API цепочке, но **не** в уже проверенных whitelist getter и не доказанно в `Album.if` прямых source-chain вызовах. Не выдавать backend placeholder или wrapper token за issuer AlbumID.

`SOURCE_FIRST_BATCH_READ_ONLY=true`; `CelikomMode0SourceFirstChild120` пока fail-closed/original. Старый BETA75 host технически работал с историческим LSPatch bypass, но допустимый non-bypass release-host не получен. **Одна рабочая owner APK с альтернативной музыкой пока НЕ ГОТОВА.** Не трогать `main`, backend, Windows/OTA/stable, BETA75 archives, исходный Yandex, Honor/data.
