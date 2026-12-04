# CELIKOM Android A1 №223 — передача следующему чату, 04.12.2026

**Продолжить работу, а не создавать новый план.** Единственный обязательный roadmap: [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md). Предыдущий checkpoint: [№222](A1-222-ORIGINAL-MODE0-TOKEN-CHILD-PROOF-AND-PUBLISHER-ALBUM-API-NEGATIVE-20261204.md); историю и предыдущие изменения см. в [NEXT-CHAT.md](NEXT-CHAT.md). Не сбрасывать существующую ветку и не выбирать #170 вместо #120.

**Repository:** manufact-test/nomusic
**Branch:** experiment/android-a1-metrica-init-state-observer-arm13-20261112
**Verified source HEAD at handoff preparation:** 81d763518318f8ca5ad4951e70d4899982b1e762. После фиксации этого документа HEAD изменится; в новом чате **сначала прочесть actual HEAD** и продолжить с него.
**Base:** одна CELIKOM native APK на исторически запускавшемся #120/BETA75 host с родным Yandex UI и штатным декодером. #170 — только результаты контрактов и тестов; ChromaSync mode 0/1/2 уже исследованы, не начинать поиск заново.

## Сохранено и реально реализовано

- Current-setter epoch guard: старые successful Track+Source после Next/Pending не авторизуют original Child/Prepare/Renderer (коммит 307feae4).
- Bridge independent real constructor/Flow Album и exact current original setter, чьё Album-position может быть **wrapper-token**, а не Album (61a43cb9; legacy read-only без captured wrapper аккуратно сохранён 70db44ff). Не приравнивать token к albumId.
- В живом StageBAudioEvidence.noteExactChildContract сохраняется точный source-bound read-only marker ORIGINAL_TOKEN_INDEPENDENT_FLOW_ALBUM_AT_CHILD (cf723e21); в UNVERIFIED_SESSION он виден даже при отсутствии издательского TrackId (bb5af6bb), но нельзя помечать такую сессию песней 2010. Повторный **другой** Child descriptor на той же epoch создаёт sticky MULTIPLE_ORIGINAL_CHILD_DESCRIPTORS, предотвращая ложный prefetch-success (4c6b1b16).
- **JVM #47399523139 SUCCESS** на последней Java правке, native module #47399522996 **SUCCESS**, signed static audit #47399523050 **SUCCESS**, clone standalone #47399523016 **FAIL на Android13 ARM64+ARMv7 guest boot**, не подтверждает сбой Java-кода и не доказывает слуховую подмену. Все статусы проверены после checkpoint №222.
- Signed issuer #120 AlbumId исследования закончены отрицательными наблюдениями, а не доказательством отсутствия идентификаторов везде: точный Album.if():String — прямой String field getter, **0** его прямых вызовов в 10 original source-chain ролях (#47396353898 SUCCESS). 111 подписанных Yandex API классов, 8 annotated albumId API methods и 10 callsites: **0** прямого Album.if()→albumId, 9 arguments BRANCH_PATH_UNPROVEN, 1 OTHER_OBJECT_FIELD (#47399109601 и #47399674206 SUCCESS). В original Track/Album нет whitelisted named ID getters/fields либо Gson/Moshi/SerialName/Jackson annotations для ID/edition (#47400005867 SUCCESS). **Не выдумывать AlbumId/editionId по названию obfuscated метода, token или backend placeholder, не повторять тот же generic DEX census.**

## Точный незакрытый участок №204

Нужны publisher-derived **TrackId+AlbumId+editionId**, истинный *текущий* selected PlaybackInfo/Timeline + PeriodID/SLOT_B **ДО первого source open**, одно identity-продолжение exact original #120 `Ir8→Factory→DataSource` с защитой от prefetch, signed approved owner file grant, и **positive actual ALTERNATE open/read** в том же штатном декодере. Legacy SourceBatch S02/S08 остаётся fail-closed, поскольку setter Album slot = wrapper-token, а independent Album constructor другой объект. Уточнять real original selected metadata/queue/PeriodID interface и issuer-origin semantic link, используя уже имеющиеся source anchors и точные подписанные вызовы. Не подделывать установленную семантику. Разрешить adapter только после доказательства, иначе ORIGINAL fallback.

Затем тесты #120 ARM13 на выбранной песне «Как в 2010-м», UI/auth/Next/seek/pause/background и 19 обязательных release gates №204. Отдельно, ещё до пользовательской APK, законный non-signature-bypass host: BETA75 исторически использовала LSPatch signature-compat level 2, что не является разрешённым релизным вариантом. Программа пока **NO-GO**: `SOURCE_FIRST_BATCH_READ_ONLY=true`; ALT open/read на decoder **не доказаны**, готовой CELIKOM APK **нет**.

**Границы:** НЕ менять №204, архитектуру или basis #120; не делать вторую аудиосистему, PCM/AudioTrack, новую #170 APK, фальшивую озвучку; не трогать main/backend/Windows/OTA/stable, BETA75 archives, исходные publisher binaries, Honor 50, его данные и аккаунт. Не заявлять успех по одному зелёному JVM и не выдавать недоказанную APK.

**Стиль работы:** пользователь не хочет частых промежуточных отчётов. Сначала проверить актуальный HEAD, прочитать №204, №222, этот №223 и NEXT-CHAT.md; затем немедленно продолжить ИМЕННО реализацию на существующей ветке, коммитить проверенные правки и запускать релевантные CI. Не остановиться на переписывании отчётов; промежуточные checkpoint делать только после реальных изменений. Не просить снова сформулировать задачу.
