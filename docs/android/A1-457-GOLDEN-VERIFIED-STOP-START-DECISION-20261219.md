# A1-457 — GOLDEN verified / решение по Stop→Start (19.12.2026)

Статус: **аудит и решение, НЕ runtime fix, НЕ новая APK**. История — A1-456 и A1-405/438/439/440/441; эти документы не заменять.

## Exact GOLDEN
- Owner-approved 24025588. Frozen branch recovery/android-a1-v24025588-golden-source-20261219 остаётся неподвижной.
- Commit 09d8a1e3c445b060bcab94e392a094c506823627 и tree 96882028367d6689146ec28aa3fea1199db49713 проверены через GitHub API. Оригинальный build #50403555740 — SUCCESS на данном SHA.
- Private Library ZIP: /CELIKOM/Android/CELIKOM-A1-GOLDEN-24025588-RESTORE-20261219.zip
- ВТОРАЯ приватная копия (создана, материализована, повторно захеширована): /CELIKOM/Android/Backups/CELIKOM-A1-GOLDEN-24025588-RESTORE-20261219-SECOND-COPY.zip
- Оба ZIP по 72,185,278 bytes, SHA256 8b2f991bd3123f388dd313a4b48eb1244dce0949b07d126a26af70ef3280aa06; ZIP integrity OK.
- APK внутри: CELIKOM-A1-MAIN-24025588-UI-P0-OPEN.apk, 72,179,692 bytes, SHA256 3b3366f36adedb1fbee5533844e195fd4bf8b0bb25905fb7f459e6f773955d2d.
- Package pro.celikom.yandex.nativeclonelab; signer SHA256 по сохранённому provenance 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf. Ключи и raw diagnostics не копировались в Git.
- Новая work branch work/android-a1-golden-policy-switch-20261219 создана непосредственно от указанного GOLDEN SHA. Кроме этого документа ничего пока не менялось.

## Факты из кода и диагностики
1. NativeOwnerControlPlane.stop() revokes owner epoch, bridge, grant caches, не переписывает текущий источник.
2. ExitCallsiteWitness.processFckFileInfoResponse() патчит оригинальный FileInfo DTO только при обработке нового оригинального ответа и подписанном grant. Во время Stop ранее подготовленные FileInfo уже уходят Яндексу как original.
3. GOLDEN Commands.start() восстанавливает право на будущие источники, но не делает гарантированного повторного FileInfo для stop-era заранее подготовленных original.
4. В 24025589 current MediaSession playFromMediaId дал GRANT_READY и REPREPARE_REQUESTED, но owner HONOR 50 услышал original. Не доказаны fresh FileInfo→DTO_PATCH→selected CELIKOM. Это НЕ proof безопасного future-only source replacement из стратегии №3.
5. Git compare golden→rejected: 13 commits / 14 files. Рабочие аудио классы из 24025589 НЕ переносить. Отдельная допустимая UI-правка: удаление серой подписи в техподдержке.

## Направление: один узкий новый причинный узел, без переписывания patchset
Следующий вариант — найти в pinned original Yandex upstream Track→FileInfo API→async continuation→будущий source подтверждённое место для *future-only* переинициализации уже обработанных в Stop оригиналов. Не повторять A1-439 непрозрачный Exo queue reset, A1-441 direct callgraph, current MediaSession reselect, Player.stop/seek, late AAC→MP3 mutation, retained DTO, blind retries или выдачу enabled за acoustic PASS.
Если конкретная безопасная операция в оригинале есть — минимально привязать её к Start с защитой current!=future, exact Track/Album/Edition, grant/epoch и selected first-open; GOLDEN FileInfo→Cipher→MPEG не изменять. Если такого места нет, простой toggle сверху НЕ исправляет уже потреблённые FileInfo, поэтому не выдавать очередную APK за решение.

## False NONE — отдельная линия
В golden NativeWindowSongPresence после metadata NOT_INDEXED делает numeric MediaSession fallback, затем точный version-status; NONE подтверждён лишь для fallback ID, а не для фактического canonical издания. A1-405 уже проверял это, включая read-only production rows и прошлые неудачные попытки расширить matcher. Новая «Ау» по privacy-safe v89 diagnostic не идентифицирована доказательно.
Делать отдельный status-only canonical/edition evidence или уникальный ограниченный read-only resolver, с fail-closed CTA при неоднозначности. Нельзя запрещать все предложения отсутствующей My Wave; серверные изменения отдельно согласовать. Аудио/Account/Passport/DB без явной необходимости не трогать.

## Проверка и выпуск
Нужен проверяемый negative→positive тест: Stop-era original prefetched → Start → genuinely new FileInfo/source → selected CELIKOM, плюс source/JVM/JS/HTTP/Android, rapid skip, status guards. Только одна приватная подписанная APK с versionCode >24025589, прежним package/cert и UPDATE_EXISTING. Финальный PASS только после звука на HONOR 50.
