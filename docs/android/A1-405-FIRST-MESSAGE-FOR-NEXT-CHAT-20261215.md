> **CURRENT ENTRYPOINT — 17.12.2026:** do not follow the historical instructions below as current work orders. The authoritative handoff is [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md); the consolidated task/regression history is [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md). This long 15–16 Dec file is a historical implementation log, not the current task list. Use the 17 Dec handoff. Verify the live branch HEAD before acting.

---

> **LATEST P0 HANDOFF 16.12.2026:** the owner reports that APK 24025559 has no CELIKOM audio substitution. Stop status-only work and follow [A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md](A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md). Restore the audio path from frozen baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 with scoped changes; preserve status-only and Account/Passport work. Do not use 24025557 as a proven audio-good version: its DTO_PATCH counters were not owner audio acceptance.
>
# CELIKOM Android A1-405 — ЕДИНСТВЕННОЕ АКТУАЛЬНОЕ ДЗ / ПЕРЕДАЧА СЛЕДУЮЩЕМУ ЧАТУ

> **HISTORICAL / SUPERSEDED:** этот документ сохраняет прежнюю status-only задачу и не является текущим ДЗ. Текущая P0-задача — восстановление аудио по [A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md](A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md). Не выполнять ниже старые запреты на scoped audio restoration; не продолжать status-only работу до owner audio PASS.

> **ИСТОРИЧЕСКАЯ ЗАПИСЬ:** старые указания ждать диагностику APK 24025548 и применять прежние status-only этапы больше не действуют. Этот файл сохранён для истории. Текущая задача и обязательный порядок работы находятся только в [A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md](A1-405-NEXT-CHAT-HANDOFF-AUDIO-RESTORE-20261216.md).



**Актуально: 15.12.2026, после прямого запрета владельца расширять работу на музыку и Passport.** Это ПОЛНАЯ замена предыдущего содержания данного документа. Предыдущая редакция сохранена в истории Git, на кодовом/документационном checkpoint `0b2a8099d5c45d2e84609c7d14149ed556e8bf69`. При противоречии с любыми историческими A1-392/A1-404/A1-405 документами приоритет имеет **этот текст и последний запрет владельца**.

## 0. НЕПРИКОСНОВЕННЫЕ ГРАНИЦЫ — ПЕРВОЕ, ЧТО НАДО ПРОЧИТАТЬ

**Задача только о статусах версии CELIKOM и кнопках в УЖЕ РАБОТАЮЩЕМ окне текущей песни.**

**КАТЕГОРИЧЕСКИ ЗАПРЕЩЕНО ПИСАТЬ/ПРАВИТЬ:**
- Музыкальную подмену, проигрывание, звук, audio pipeline, audio grants/cache, FileInfo request/response, proxy/Retrofit/OkHttp hooks, MP3/AAC/Cipher, renderer/PeriodID, source/MediaItem, queue, MAINLINE, Restore/Start/Stop и прочие механизмы музыки.
- `ExitCallsiteWitness.java` целиком (включая его read-only metadata hooks), `StageBAudioEvidence.java`, owner аудиохуки/гранты, XAPK/vendor, producer joins, FileInfoCorrelation, любые цепочки внутреннего определения трека. Их можно **прочитать в строго необходимом объёме**, но никакого редактирования и никакой новой диагностики в них.
- Android Passport, AccountManager, SyncProvider, Android account type, account prompts, manifest/permissions, package/signature, авторизацию, оплату/подписки, рабочие экраны и прочие неподходящие подсистемы.
- Серверный audio resolve / каталог аудиозаписей / выдачу замены. Не открывать дополнительные большие направления работ «для надёжности».

**НЕЛЬЗЯ:**
- Получать текущую песню вторым способом, добавлять music/audio hooks, вручную форсировать FileInfo, строить новую цепочку MediaSession→producer→renderer→FileInfo, менять защищённые методы, ухудшать или «чинить» работающую подмену.
- Делать новый branch/merge/revert/cherry-pick, возвращаться к исторической ветке или собирать несколько разнородных APK.
- Принимать последний чужой FileInfo ID, name/artist match как «строго доказанный ID», делать `none` из ответа API по другому ID, показывать открытые Upload/Suggest до корректного статуса.
- Придумывать новые блокеры и уходить в многодневное исследование звука. **Если задача не решается в границах status/UI слоя, НЕ нарушать их и НЕ объявлять исправление состоявшимся.** Конкретно записать, что препятствует рабочему статусу, без предложений лезть в аудио.

**Разрешено изменять только:** status-only consumer `NativeWindowSongPresence.java`, `NativeCelikomWebPanel.java` (только статусную публикацию и обработчики кнопок, не остальные UI/авторизацию), относящиеся к ним JVM/JS/Python тесты и эту документацию. Любое расширение перечня — только с отдельным прямым разрешением владельца. Существующий status endpoint и auth/read-only status вызовы разрешено **использовать**, а не переписывать backend.

## 1. РЕПО, ВЕТКА, РЕАЛЬНОЕ СОСТОЯНИЕ НА HONOR 50

- Repo: `https://github.com/manufact-test/nomusic`.
- **Только ветка:** `experiment/android-a1-405-combined-owner-honor50-20261214`.
- **Реально установленная APK на единственном HONOR 50: `versionCode 24025547`.** Музыка **работает и слышимо подменяется**. Текущая композиция **верно отображается в окне CELIKOM** (название, исполнитель; «Моя волна» тоже). Android Passport сейчас не трогаем. После проверки 15.12.2026 `24025547` получила **FAIL по статусам**, не по музыке.
- APK `24025547` исходный source SHA: `35666f294ae3dceb18db17d9d696a415a330ef15`. Owner signer SHA256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Package: `pro.celikom.yandex.nativeclonelab`. Только `UPDATE_EXISTING` без удаления данных.
- `24025546` — **историческая** предыдущая версия, а НЕ установленная сейчас.
- Последний **статусный source-only** commit перед этой передачей: `e40a968efdd24b1c675be76748eb4328ab03aff7`; после него был документационный commit `0b2a8099d5c45d2e84609c7d14149ed556e8bf69`. Перед работой заново узнать live HEAD.
- Тесты status/UI на последнем source-only коде: [Actions 49633403420](https://github.com/manufact-test/nomusic/actions/runs/49633403420) **PASS**; source compile для предыдущего Java-коммита [49633377647](https://github.com/manufact-test/nomusic/actions/runs/49633377647) **PASS**; owner build-only [49633377700](https://github.com/manufact-test/nomusic/actions/runs/49633377700) **PASS**. **Автоматический build-only не значит, что APK передали или установили.** Ветка source статусов после проверки телефона ещё не принята владельцем.
- Приватный диагностический файл владельца: `CELIKOM-A1-Diagnostics-1797363245399.txt`; **не публиковать, не коммитить**.

## 2. ЗАДАЧА ВЛАДЕЛЬЦА — БЕЗ ИНТЕРПРЕТАЦИЙ

Уже приходящая в **наше** окно песня — это **100% авторитетный ответ, какая композиция сейчас выбрана и должна отображаться**. Владелец лично проверил: окно её показывает верно. **Не определять эту песню ещё раз** и не искать более «правильный» источник в музыкальных механизмах.

Нужно сделать, чтобы для **этой же** видимой песни система CELIKOM корректно сообщала:
- **approved**: «Версия песни CELIKOM доступна для подмены»;
- **pending**: «Версия песни CELIKOM на проверке»;
- **none**: «Версия песни CELIKOM ещё не загружена»;
- **checking**: «Проверяем наличие версии CELIKOM…».

Это дословные формулировки уже существующего `extension/src/popup/version-status.ts`; Windows/Chrome/Android должны вести себя согласованно. Не выдумывать «версии нет» для одобренной песни. `unknown/error` допускается как честное временное состояние без доступных кнопок, **но оставаться навечно в checking — не выполнение задания**.

Кнопки **«Предложить песню» и «Загрузить версию»** всегда видимы:
- `approved`, `pending`, `checking`, `unknown/error`: обе заблокированы; 
- только `none` для актуальной песни: разрешены с обычными условиями авторизации/длительности и повторной серверной проверкой непосредственно перед действием;
- после подтверждённого Suggest/Upload — `pending`; при смене композиции статус предыдущей нельзя переносить.

Обязательные кейсы: обычная песня без версии, собственная одобренная, отправленная на проверку, **«Моя волна» с перемешиванием этих песен**, повтор A→B→A, минимум 12–16 переключений, пауза/возобновление, закрытие/открытие окна, запоздалый HTTP-ответ, смена ownerEpoch, дубликаты events.

## 3. ОТКУДА УЖЕ ПРИХОДИТ ПЕСНЯ / ГДЕ ТОЛЬКО РАЗРЕШЕНО ЧИНИТЬ

Существующая, **закрытая от изменений** цепочка источника:
`MediaSession metadata (read-only existing)` → `NativeCurrentSong.Metadata/Snapshot/State` → `NativeCelikomWebPanel.songObserver/publishSongState()` → `send("current-song", ...)` → `NATIVE_JS.renderCurrentSong(data)`.

Песня в окне уже корректная. Нужен **потребитель её события**:
`current-song (id/title/artist/revision/ownerEpoch/stateSequence)` → **status-only запрос/состояние** → `versionStatus/versionLabel/canSuggest/canUpload` того же окна.

Существующие файлы для *узкого* изменения:
1. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeWindowSongPresence.java`.
2. `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java` (только status/UI section `publisherTrackIdForState`, `publishSongState`, `refreshWindowSongStatus`, `windowVersionStatus`, `canSuggestWindow`, Suggest/Upload callback fences, `renderCurrentSong`).
3. `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowSongPresenceTest.java`, `.../exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`, `android/native-yandex-hooklab/ci/test_a1_405_status_trace_contract.py` и другие **строго относящиеся к статусам** тесты.
4. Existing read-only API `GET /api/v1/tracks/version-status?service=yandex&track_id=...` и `server/src/Application/TrackUploadStatusService.php` читать **только для проверки контракта**, не изменять.

**Важное различие без смены источника песни:** `song.id` поступает из `MediaSession MEDIA_ID/MEDIA_URI`; запрос статуса на сервере сопоставляет аргумент с `tracks.service_track_id` (каталожный ID). Эти ID **не гарантированно равны**. Это именно ошибка `24025547`: ответ `none` для непривязанного `song.id` ошибочно показывали как отсутствие версии текущей композиции. Сохранить `current-song` источником истины для **выбранной песни**, но не выдавать неизвестный формат его ID за правильный ключ API. Решать только в status/UI потребителе, с имеющимися доказанными данными и контрактом. НЕ пытаться «улучшить» FileInfo→MediaSession связывание, не добавлять второй детектор и не требовать переснимать музыку.

В нынешнем source-only коде `NativeWindowSongPresence` уже fail-closed: query только по `publisherTrackIdForState(state)`, `none` только после ответа для такого ID. Но текущий способ получения этого ID срабатывает не для каждой песни, поэтому сам по себе этот патч **не решает** задачу пользователя. Следующему чату нужно не переписывать этот safe guard заново, а довести **status-level соответствие видимая песня → правильный статус**, с максимально узкими правками, исходя из текущих фактов. Можно читать историю частично работавшего status UI A1-404, **но запрещено копировать из него старые audio joins или откатываться к старым кодам**.

## 4. ЧТО СЛОМАЛОСЬ И ЧТО УЖЕ РЕАЛЬНО ИСПРАВЛЕНО

1. Ранее статусный UI работал заметно ближе к цели, но в «Моей волне» одобренные песни не всегда находились или статус запаздывал. На исправлении этого предыдущие чаты ушли в сложные FileInfo/source/producer эксперименты и ломали звук. Музыку восстановили; назад к экспериментам **не возвращаться**.
2. Выпущена `24025547`. Пользователь проверил: **подмена работает**, текущее название/исполнитель **работают**, но даже свои одобренные песни получают ложное «Версии CELIKOM нет», а Suggest/Upload активны. **Реальная приёмка статусов FAILED**.
3. Причина в логике status consumer `24025547`: вместо проверенного каталожного ID он подставлял MediaSession `song.id` в API; `none` возвращалось **для другого ключа**. Старый код также посылал этот ключ в Suggest/Upload — опасность неверного каталожного действия.
4. После пользовательского теста исправлены **только исходники**, на телефоне этого ещё нет: запросы статуса и действия теперь требуют подтверждённого Publisher ID для актуальных `revision/ownerEpoch`; тексты совпадают с Chrome; late callbacks fenced; `none` по чужому ID не открывает кнопки. Добавлен тест `MediaSession=100 / Publisher=900`.
5. Последняя узкая status-only правка `e40a968...` устранила перенос локального `pending` на другой Publisher ID без смены UI revision. Тест [49633403420](https://github.com/manufact-test/nomusic/actions/runs/49633403420) **PASS**.
6. **Остаётся:** статусы реальных одобренных/ожидающих/отсутствующих версий в «Моей волне» не подтверждены на HONOR 50. Существующая строгая привязка каталожного ID к UI snapshot может быть недоступна на части песен. **Не нужно из-за этого снова трогать music pipeline.** Status-only code должен работать от уже показанной композиции и существующих подтверждённых данных; при отсутствии безопасного соответствия нельзя показывать `none`. Это технический долг задачи, а не повод расширять границы.

## 5. ЧЁТКОЕ ДЗ СЛЕДУЮЩЕМУ ЧАТУ

1. **Начать немедленно с текущих файлов status/UI**, не с архитектурной диагностики музыки. Прочитать актуальную ветку, этот документ, code around `publishSongState`, `NativeWindowSongPresence.observe/query/apply`, JS `renderCurrentSong`, Suggest/Upload guards и контракт existing `version-status`. Не перебирать все аудиофайлы.
2. Проверить логику **состояние уже видимой песни → корректный статус** и существующие уже доступные `State`/`signed grant approval`/API данные без изменения их производителя. Не повторять ошибочный fallback `track_id=song.id` там, где это другой ID; `connectionStatus=working` означает включённую систему, а не одобренную конкретную песню.
3. Внести **минимальные изменения только разрешённым status/UI файлам**: стабильные `approved/pending/none/checking`, одинаковый текст; CTA only for current `none` with verified catalogue identity, авторизация/длительность; предохранители на поздние ответы, выбранный файл/загрузку, смену песни и пользователя. Не ломать уже готовые защиты.
4. Довести главное: в **«Моей волне»** своя одобренная песня должна переходить в `approved`, а не оставаться ложным `none` или вечным `checking`. У обычной — честный `none`, у отправленной — `pending`. Никаких «статус любого последнего трека». Если не удаётся достоверно связать действующий status API с UI-песней в разрешённом слое, **остановиться строго в этом слое** и объяснить точную нерешённую границу; не предлагать редактирование музыки как решение.
5. Добавить/обновить узкие тесты (own/none/pending, MediaSession != Publisher, My Wave simulation, A→B→A, 16 переключений, stale requests, alias change, logout, pause/reopen, кнопки/подача) и проверить тесты интерфейса. Запрещены новые диагностические сборки «просто на всякий случай».
6. Сравнить diff с `35666f294...` и убедиться, что **изменены только** два status/UI Java-файла, строго относящиеся к ним тесты и документы. **Ноль новых изменений** аудио, FileInfo, metadata emitter, Passport, owner controls, vendor files, manifest.
7. Выполнить JVM/UI/Python и Android source-compile PASS. Только если есть осмысленный status/UI фикс и проверка — одна owner-signed `UPDATE_EXISTING` APK с versionCode **выше 24025547**, прежним package/signature, provenance/Redroid. Не отправлять владельцу заведомо бесполезный тест. При реальной необходимости диагностической APK владелец её заранее разрешил, но она должна проверять конкретную статусную гипотезу, не подмену музыки. Никаких публичных releases и удаления установленного приложения.
8. Выдать **прямую ссылку на саму APK** (не ZIP и не только Actions), только после успешной сборки; затем владелец тестирует на **единственном HONOR 50**. До его проверки не утверждать «всё исправлено».

**Не менять данные аккаунта, не просить второй телефон, не разлогиниваться, не переустанавливать с очисткой.**

## 6. КРИТЕРИИ ПРИЁМКИ

- Музыка и подмена не регрессировали; Passport никак не изменён.
- Название/исполнитель в окне по-прежнему верные; не появилось второго источника текущей песни.
- Верные `approved/pending/none` на точно этой же песне, в том числе в «Моей волне».
- Кнопки видимы, заблокированы для `approved/pending/unknown/checking`, для `none` открыты только при действительных условиях; действия не уходят на другой track ID.
- A→B→A и серии переходов, пауза, reopen, поздние callbacks не переносят чужой статус.
- Зелёный CI **не** равен реальной приёмке HONOR 50.

## 7. ГОТОВОЕ ПЕРВОЕ СООБЩЕНИЕ СЛЕДУЮЩЕМУ ЧАТУ

Продолжаем **CELIKOM Android A1-405**, репозиторий `manufact-test/nomusic`, только существующая ветка `experiment/android-a1-405-combined-owner-honor50-20261214`.

**Сначала прочитай целиком один актуальный документ: `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md`. Это полное ДЗ, старые A1-документы исторические.** Не создавай ветки, не делай merge/revert.

**ЖЁСТКАЯ ЗАПРЕТНАЯ ЗОНА:** не менять музыку/подмену/аудио, `ExitCallsiteWitness.java`, FileInfo/Retrofit, source/renderer, original song detector/MediaSession hooks, Passport/AccountManager/Sync, owner grants, Start/Stop/Restore, vendor/XAPK, manifest/подпись, backend audio resolve. Ни единого изменения этих файлов и механизмов. Не добавлять новых детекторов или диагностик воспроизведения.

На единственном HONOR 50 стоит `24025547`: музыка **уже работает**, Passport не трогаем, наше окно **уже правильно показывает текущую композицию**. ЭТО И ЕСТЬ источник истины о выбранной песне. Не выясняй заново, что играет. Исправлять надо **только статусы версии CELIKOM и две кнопки**, связанные с уже поступающим `current-song`.

Проблема: `24025547` ошибочно показывала «версии нет» даже для своих одобренных песен и открывала Suggest/Upload: неверно использовала MediaSession ID как каталожный ключ. В текущих исходниках ложный `none` закрыт и тексты унифицированы, но в «Моей волне» нормальные `approved/pending/none` **ещё не доказаны на HONOR 50**. Самостоятельно продолжай узкую работу в `NativeWindowSongPresence.java` и `NativeCelikomWebPanel.java` (статусные методы и CTA), а также тестах. Не надо новых музыкальных исследований, FileInfo-сопоставлений, произвольных ID или бессмысленных APK. Есть existing `version-status` API; используй только достоверное соответствие ID; если не доказано — не ври `none` и не открывай кнопки.

Согласованные подписи: «Версия песни CELIKOM доступна для подмены» / «Версия песни CELIKOM на проверке» / «Версия песни CELIKOM ещё не загружена» / «Проверяем наличие версии CELIKOM…». Кнопки всегда видимы, при `approved/pending/checking/unknown` отключены; при `none` доступны с учётом авторизации/длительности и перепроверки. Проверить «Мою волну», A→B→A, задержанные ответы и смену песни, не трогая аудио/Passport.

Последний source-only код `e40a968efdd24b1c675be76748eb4328ab03aff7`; test-only [49633403420](https://github.com/manufact-test/nomusic/actions/runs/49633403420) PASS; Android compile [49633377647](https://github.com/manufact-test/nomusic/actions/runs/49633377647) PASS. Это **не подтверждение статусов на телефоне**. Следующий шаг — исправлять status/UI и тестировать, не обсуждать расширение доступа к музыке. После реального полезного исправления — одна owner-signed `UPDATE_EXISTING` APK с прямой ссылкой, без публикации. До проверки владельцем не объявлять успех.


## 8. ПРОДОЛЖЕНИЕ 15.12.2026 — SOURCE-ONLY STATUS UI FENCE

Этот checkpoint дополняет ДЗ, **не отменяет его**. Ветка одна и та же; установленная owner APK на HONOR 50 по-прежнему `24025547`.

- Прочитано это ДЗ целиком и проверены текущие `NativeWindowSongPresence`, `NativeCelikomWebPanel`, существующий `NativeCurrentSong.State` (только чтение), контракт `tracks/version-status`, профильные JVM/JS/Python тесты.
- Выявлена независимая гонка: `windowPresence` уже мог вернуть `none`, в то время как другой **существующий** status consumer ещё проверял тот же `NativeCurrentSong.State` (`state.versionStatusRefreshing=true`). Ранее Suggest/Upload становились активны по старому `none`, несмотря на незавершённую перепроверку.
- Status/UI-only commits `361f39998dec71fcdab2eac160bf714af1a4f152` и `b1b5a45eb5a98a960da000a8aa5f8afe52c45a80`: `NativeCelikomWebPanel.windowVersionStatus` выводит `checking` вместо старого `none` при проверке, `canSuggestWindow` блокируется до её завершения, текст и `versionStatusRefreshing` согласованы. Ни одна музыкальная функция не менялась.
- Test-only commit `f8ed5f751d77803d40e201c8faca37945df80ffb`: добавлены Python contract assertions этой гонки. Профильные исходные JVM/JS тесты оставлены.
- Diff относительно source установленной `24025547` (`35666f294ae3dceb18db17d9d696a415a330ef15`): только `NativeWindowSongPresence.java`, статусные методы `NativeCelikomWebPanel.java`, профильные тесты и документы. **Ноль новых изменений audio hooks, FileInfo, ExitCallsiteWitness, StageBAudioEvidence, Passport, manifest, owner grants и vendor.**
- **Главный критерий A1-405 всё ещё НЕ принят:** при отсутствии подтверждённого Publisher ID существующий endpoint не может безопасно выдать `approved/pending/none` для отображаемой композиции. Система правильно остаётся `unknown/identity_pending`, но это НЕ законченные статусы «Моей волны». Нельзя возвращать `song.id`, угадывать по title/artist, брать чужой FileInfo или менять источник музыки ради этого.
- **APK не выпускать за счёт этого fence-патча как будто задача завершена**. Existing owner-build workflow имеет закреплённый `CELIKOM_A1_SOURCE_VERSION_CODE: '24025547'`; для корректного `UPDATE_EXISTING` нужен versionCode выше установленного. Workflow не изменён в силу жёсткого ограничения разрешённых файлов, новый build-only не инициирован. Успех validation-only job `owner-build-only` по push сам по себе не означает собранную APK.
- До пользовательской проверки на HONOR 50 ни один новый `approved/pending/none` нельзя считать подтверждённым. Продолжать в status/UI слое, но не создавать новый музыкальный план, новую ветку или лишние диагностические APK.


## 9. УТВЕРЖДЁННЫЙ ПОРЯДОК ПРОБЫ — БЫСТРЫЕ STATUS-ONLY ВАРИАНТЫ ПОСЛЕ ИССЛЕДОВАНИЯ (15.12.2026)

**Решение владельца:** сохранить ВСЕ варианты по порядку, двигаться от минимального действия к максимальной пользе. **Сейчас фиксируется план, НЕ даётся разрешение на немедленную реализацию.** Дальнейшие изменения обсуждаются отдельно. Запреты раздела 0 сохраняются абсолютно; в музыкальные подсистемы не заходить, текущую песню не определять заново. Единственная рабочая ветка прежняя, HONOR 50 по-прежнему с `24025547`.

### Вариант 1 — использовать уже доказанный Publisher ID (самый дешёвый, короткий вход)

- Однократно проверить по существующему `NativeCurrentSong.State` / `current-song`, присутствует ли `publisherTrackId` с совпадающими `revision` и `ownerEpoch` именно у проблемных треков. Проверять только контракт status/UI и уже полученные данные, **без диагностики/поправок музыки**.
- Если есть: `NativeWindowSongPresence` уже умеет отправлять этот ID в `tracks/version-status`; довести только публикацию ответа/состояние кнопок и тесты.
- Если для проблемной песни ID нет: **не расширять расследование**, сразу переходить к варианту 2. Нет ID ≠ `none`.
- Плюс: минимум изменений и рисков. Минус: не покрывает песни, для которых доказанный ID вообще не пришёл.

### Вариант 2 — РЕКОМЕНДУЕМЫЙ основной: серверный status-only lookup по уже отображаемым метаданным

- `current-song` уже содержит `title`, `artist`, `duration` (в `NativeCurrentSong.Snapshot` ещё есть `album`). Android не ищет и не переопределяет песню; только запрашивает у **нашего статусного сервера**, какой Publisher ID однозначно относится к уже показанной композиции.
- Сделать один изолированный read-only статусный метод/endpoint `resolve-status-identity`, использующий только каталог/реестр статусов CELIKOM, не серверную выдачу аудио. Вход: `title + artist + duration` и, если возможно, `album`. Выход: `publisher_track_id + approved/pending/none` **только при однозначном и проверенном соответствии**.
- **Важное ограничение:** совпадение названия и исполнителя само по себе НЕ доказывает тождество записи. Проверить наличие нужных метаданных в серверном каталоге. При нескольких кандидатах, несовпадении редакции/длительности, отсутствии метаданных или идентификатора — `ambiguous / unknown`, кнопки заблокированы; не подменять догадку утверждением. Не обещать статус `none` для записи, отсутствующей в индексе: `none` допустим только после подтверждения её каталожного ключа.
- Статусные правки Android только в `NativeWindowSongPresence.java` и статусных частях `NativeCelikomWebPanel.java`; ответ связан с `revision/ownerEpoch`, поздние ответы отбрасываются, Suggest/Upload используют только подтверждённый ключ и повторную проверку.
- Плюс: минимальная работа именно в статусах, без аудио. Минус: серверные данные `title/artist/duration` пока **не подтверждены**; если их нет, вариант сам по себе не покроет всю «Мою волну».
- **Граница полномочий:** изменение/добавление серверного status-only endpoint не входило в прежний список разрешённых файлов. **Перед реализацией требуется отдельное явное согласие владельца на узкое изменение только status API**, без переписывания audio backend.

### Вариант 3 — запасной: минимальный status-alias индекс

- Если существующий серверный каталог не хранит метаданные или не даёт безопасного сопоставления: создать **отдельный** изолированный статусный справочник `(normalized_title, normalized_artist, duration, album?) → verified service_track_id`, пополняемый известными **уже подтверждёнными** записями при Suggest/Upload/модерации.
- Новый endpoint ищет только в этом справочнике. При ровно одном проверенном совпадении отдаёт Publisher ID, после чего используется существующий `tracks/version-status`. При 0 или >1, или отсутствии доказательства принадлежности — `unknown`, кнопки закрыты. Никаких приблизительных присваиваний ID.
- Плюс: независим от устройства/аудиотракта и расширяется по мере наполнения. Минус: нужен отдельный индекс и первичное наполнение, иначе новые песни без записи останутся `unknown`. **Это не магический автоматический способ получать ID любой песни.**
- Это также изменение status backend и требует отдельного разрешения владельца; server audio resolve, подмена и Android audio остаются неприкосновенными.

### Как идём, без бесконечной диагностики

1. **Одна короткая проверка варианта 1**, не касаясь музыки. Если ID для проблемных песен нет — сразу прекращаем этот путь.
2. **Ставка на вариант 2**: узко проверить, какие поля доступны в статусном серверном каталоге; при их наличии реализовать отдельный read-only resolver + status-only Android consumer. Сначала тесты на `approved/pending/none` для известных однозначных записей, `ambiguous/unknown` для неразрешимых.
3. **Вариант 3** включать только если вариант 2 не может дать однозначность на имеющихся данных; не строить две серверные системы одновременно.
4. Только после локальных/JVM/JS/Python/Android source compile PASS, проверки diff, доказанного улучшения статусов и отдельного обсуждения — **одна** owner-signed APK `versionCode > 24025547`, прежняя подпись/package, `UPDATE_EXISTING`, **прямая ссылка на APK**. Тестирование на HONOR 50: собственная одобренная, pending, обычная без версии, «Моя волна», A→B→A, 16 переключений, задержанные ответы/смена аккаунта. Пока владелец не проверил — не считать работу завершённой.
5. Если решение требует модифицировать аудио, FileInfo, MediaSession hooks, Passport, подпись, vendor/XAPK и т. п. — **не делать**; возвращаться к варианту 2/3 и честно фиксировать предел.


## 10. ПРОВЕРКА ВАРИАНТА 1 — УЖЕ ЕСТЬ КОНТРАКТ, НО В ДОСТУПНОМ RUNTIME НЕ ПРИХОДИЛ VERIFIED ID (15.12.2026)

**Это точечная проверка, без изменения исходников, audio/Passport, без новых APK и без новой диагностики телефона.** Цель — выяснить, можно ли завершить A1-405, просто подключив уже существующий точный Publisher ID.

**Source check:** `NativeCelikomWebPanel.publisherTrackIdForState` (строки ~297–300) пропускает ID только если `state.song != null`, `state.revision == state.song.revision`, `state.publisherTrackIdOwnerEpoch == state.ownerEpoch`. `publishSongState` уже отправляет `publisherTrackId` в `windowPresence.observe` и поле `trackId` события `current-song`; `NativeWindowSongPresence.observe` уже делает запрос `tracks/version-status` при verified ID, входе в аккаунт и живой песне. `canSuggestWindow` уже требует того же точного ID и совпадения ревизии/epoch. **Поэтому просто «подключить имеющийся ID» уже реализовано. Повторять нельзя и бессмысленно.**

**Runtime evidence:** просмотрен только статусный слой уже загруженной владельцем диагностики `CELIKOM-A1-Diagnostics-1797333991883.txt` (15.12.2026, файл относится к более ранней проблемной runtime-сборке; НЕ доказательство о новой установленной `24025547`). Для четырёх последовательных `revision=1,2,3,4` события `CELIKOM_SONG_STATUS_TRACE;stage=PRESENCE_DECISION` имеют `outcome=SKIPPED`, `publisher_digest=NONE`, `reason=NO_EXACT_PUBLISHER_TRACK_ID` (строки оригинального файла 385,540,631,786; также повторные 513,607,769). События `WEB_PAYLOAD` для этих ревизий также несут `publisher_digest=NONE` (строки 473,587,683,818). Данные не показывают, что у уже отображаемых треков был verified Publisher ID. Не копаться в FileInfo и не связывать произвольные ID ради исправления.

**Итог:** вариант 1 **уже технически подключён**, но **недостаточен как универсальное решение**: в доступном runtime для нескольких песен verified Publisher ID отсутствовал. Для новой установленной `24025547` отсутствие ID отдельно НЕ подтверждено, но отправлять бесполезную APK только для перепроверки того же пути не нужно. Никаких изменений кода/тестов и APK по варианту 1 не сделано.

**Минимальный следующий шаг:** вариант 2, статусный серверный lookup. Исходная SQL-схема `server/migrations/001_catalog_and_analytics.sql` уже содержит в таблице `tracks` **`service_track_id`, `title`, `artist`, `album`, `duration_ms`**, а `server/src/Application/TrackUploadStatusService.php` выдаёт `approved/pending/none` для доказанного service_track_id. Поэтому отдельный статусный lookup по однозначной комбинации метаданных потенциально использует **готовую схему**, без новой таблицы и без вмешательства в аудио. Но при отсутствии/неоднозначности совпадения по `tracks` возвращать `unknown`, а не фальшивое `none`; неизвестным в каталоге песням нужен дополнительный доказанный ID. Перед добавлением любого нового status backend endpoint запросить у владельца отдельное узкое разрешение (в старом ТЗ backend изменения не были разрешены). Работать в той же ветке, лишь со статусной логикой.


## 11. ВАРИАНТ 2: STATUS-ONLY METADATA CATALOGUE LOOKUP — РЕАЛИЗОВАН В ИСХОДНИКАХ, НЕ РАЗВЁРНУТ (15.12.2026)

**Уточнение владельца (важнее старых формулировок):** статусы и доступность кнопок неверны **ВО ВСЕХ РЕЖИМАХ («Наши песни» и «Моя волна»)**. Музыка и аудиоподмена уже работают **во всех режимах**. Нельзя ограничивать тесты или объяснения только «Моей волной»; менять аудио/Passport нельзя.

**Владелец отдельно согласовал попробовать вариант 2** — изолированный серверный status-only lookup по уже известным title/artist/album/duration, после того как вариант 1 оказался уже реализован, но неполон.

**Сделано только в разрешённой status/UI и status-backend зоне на единственной существующей ветке:**
- `server/src/Application/TrackUploadStatusService.php`: метод `resolveMetadata`, только чтение из существующей `tracks`; требует точное байтовое совпадение title+artist+album, длительность в пределах ±1500 мс, ровно один результат; затем читает существующий `state` (`approved/pending/none`). При отсутствии/неоднозначности — `unknown`, БЕЗ `track_id`, НЕ фальшивое `none`.
- `server/src/Application.php`: только новый аутентифицированный GET `/api/v1/tracks/version-status-by-metadata`. Весь остальной роутинг/аудио не тронут. БД/миграции не менялись.
- `NativeWindowSongPresence.java`: отдельный `Provider.resolve` fallback ТОЛЬКО если уже связанный Publisher ID отсутствует и доступны метаданные окна; статус/ID запроса привязаны к отображаемому `revision`+`ownerEpoch`+generation. Поздние A→B→A, чужие ответы и новые аккаунты отбрасываются. При наличии точного native Publisher ID сохраняется прежний путь.
- `NativeCelikomWebPanel.java`: передаёт уже отображаемые поля `NativeCurrentSong.Snapshot` в status-only resolver, принимает подтверждённый единственный каталожный кандидат в **статусный слой**, использует его для статусных Suggest/Upload операций с повторной проверкой конкретной текущей ревизии и owner epoch; не записывает этот кандидат в `NativeCurrentSong` или owner-audio state. Старый `state.versionStatusRefreshing` без native ID не блокирует завершённую независимую проверку.
- `server/tests/status-metadata.php`, `NativeWindowSongPresenceTest.java`, `test_a1_405_status_trace_contract.py`: проверки approved/pending/none, отсутствия/двусмысленности/другого издания, идентификатора, A→B→A, logout/owner, локального pending. Тестовый workflow добавил только PHP lint + unit regression, без деплоя.

**CI status-only:** PHP lint+SQLite тест, JVM/JS/Python успешно прошли на `747aea775659910f91b7e5df3ce69a2d12bee871`: [run 49645051354](https://github.com/manufact-test/nomusic/actions/runs/49645051354). После этого добавлены только покрытие кейса case-sensitive и защита local pending от смены метаданных в одной ревизии (`8571e228`, `630861f8`, `557a8ea9`); повторная CI проверка может ещё идти. Android source compile по последней версии также может идти; **не заявлять PASS без фактического завершения**.

**Ограничения, НЕ скрывать:**
1. **Новый PHP endpoint только в GitHub, на production сервере он НЕ развёрнут**. Пока на сервере 404, новая Android клиентская сборка не решит задачу. Перед телефоном сначала требуется безопасное status-only развертывание с проверкой текущей prod-версии; НЕ заменять слепо весь `Application.php` на хосте и НЕ трогать production audio endpoints. Владелец разрешил backend STATUS, но не глобальный audio/backend rewrite.
2. Строки `tracks` со старыми пустыми/несовпадающими title/artist/album не дадут совпадения. Песня, которую ещё не записывали в `tracks`, вернёт `unknown`, а не `none`. Это по-прежнему НЕ гарантирует статусы/активные кнопки для всех песен. Чтобы покрыть неподтверждённые записи, следующий запасной путь — вариант 3 / другой достоверный источник service_track_id, но БЕЗ вмешательства в музыку.
3. Одно совпадение с серверной строкой — строгий **каталожный кандидат по метаданным**, не доказательство идентичности оригинального аудио/издания в Яндекс Музыке. Он используется только в отдельном статусном слое, никогда не инжектируется в аудио. В одинаково названных и длительных, но отсутствующих в каталоге версиях остаётся остаточный риск ложной атрибуции; смягчён строгими album/artist/title, длительностью и обнаружением дубликатов в каталоге. Реальная приёмка на HONOR 50 обязательна.
4. **APK не выпускалась, телефон не обновлялся и не тестировался.** Existing workflow build-only при push не означает созданную APK. Нельзя утверждать, что проблема всех кнопок/статусов уже решена.

**Дальше:** дождаться CI PHP/Android source compile на свежем HEAD; проверить deploy-совместимость чисто статусного серверного патча без изменения audio, безопасно развернуть статусный endpoint; проверить реальный каталог и тестовые `approved/pending/none/unknown` на сервере; потом одна осмысленная owner-signed `UPDATE_EXISTING` APK с versionCode >24025547, прежняя подпись/package и прямая ссылка, проверить ОБА режима и CTA на единственном HONOR 50. Если заметная часть песен останется `not_indexed`, переходить к варианту 3, а НЕ к аудио диагностике.


## 12. КРИТИЧЕСКАЯ ПОПРАВКА: ACTUAL API — FLOKINET, НЕ HOSTINGER (15.12.2026)

**Сохранить без потери: пользователь уточнил, что В ОБОИХ РЕЖИМАХ статусы и кнопки не работают; музыка и подмена в обоих режимах работают, их нельзя трогать.**

- В коде `NativeOwnerControlPlane.ORIGIN = "https://api.celikom.com"` — это основной фактически используемый Android backend.
- Фактический DNS подтверждён в read-only Actions [49648195104](https://github.com/manufact-test/nomusic/actions/runs/49648195104): `api.celikom.com → 95.133.160.111` (**FlokiNET VPS**, не Hostinger), `GET /api/v1/health → 200`, старый `GET /api/v1/tracks/version-status → 401` (аутентификация на месте). **НОВЫЙ** `GET /api/v1/tracks/version-status-by-metadata → 404`. Android реально получает 404 до Floki deployment.
- GitHub `main` (только для чтения, ничего там не менять/не мержить) содержит FlokiNET runbooks: `docs/migration/CELIKOM-FLOKINET-DECISIONS-2026-11-22.md`, `CELIKOM-NEXT-CHAT-START-2026-11-23.md`. Main prod site — FlokiNET `/srv/celikom/app/staging-20261122`, cutover DB `celikom_cutover_20261124`, SSH `celikom-deploy@95.133.160.111` с **restricted forced-command gateway**, environment `floki-deploy` и secret `FLOKI_DEPLOY_CONNECTION`. Approved workflows на `main` allowlist only `status|stage-release-02455|android-build-input`; root-equivalent maintenance требует отдельного owner approval/authorized path. НЕЛЬЗЯ обходить эти production security fences созданием нового привилегированного workflow в экспериментальной ветке, изменением DNS или перенаправлением music/audio API на старый Hostinger. Также нельзя писать в `main` в нарушение запрета на смену ветки.
- Ошибочно развёрнутый промежуточный status-only endpoint на **старом** Hostinger `darkred-camel-588676.hostingersite.com` был **откачен полностью на прежний immutable release** [backout 49648808515 PASS](https://github.com/manufact-test/nomusic/actions/runs/49648808515). Его music/audio/API и backup восстановлены; FlokiNET не изменён. Не повторять деплой нового endpoint на Hostinger.
- Status-only код варианта 2 остаётся в единственной комбинированной ветке: `server/src/Application.php`, `server/src/Application/TrackUploadStatusService.php`, `NativeWindowSongPresence.java`, `NativeCelikomWebPanel.java` и тесты. PHP/JVM/JS/Python CI [49645243451 PASS](https://github.com/manufact-test/nomusic/actions/runs/49645243451), Android Java source compile [49645218250 PASS](https://github.com/manufact-test/nomusic/actions/runs/49645218250). Это НЕ означает, что Floki получает новый endpoint.
- Для owner-signed test был поднят `CELIKOM_A1_SOURCE_VERSION_CODE=24025548` (> установленной `24025547`) только в existing owner-build workflow; pinned test обновлён. Первая build attempt [49646643153](https://github.com/manufact-test/nomusic/actions/runs/49646643153) падала из-за старого теста версии; исправлено. Вторая [49647771875](https://github.com/manufact-test/nomusic/actions/runs/49647771875) собрала APK в CI workspace, но перед upload-artifact упала на **Redroid guest infrastructure boot** (`ANDROID_BOOT_GUEST_APEX_FAILURE` до установки APK). Тот же failed `build-and-deliver` job перезапущен через штатный re-run, без модификации музыки; до успешного artifact нельзя обещать прямую APK.
- **Самый важный оставшийся блокер задачи:** узко развернуть metadata status endpoint в ДЕЙСТВУЮЩЕМ FlokiNET API через ОФИЦИАЛЬНО РАЗРЕШЁННЫЙ защищённый путь. Следовать main runbooks, не обходить forced-command/owner authorization, не менять music/audio/DB/Passport. После деплоя проверить `https://api.celikom.com/api/v1/tracks/version-status-by-metadata` без сессии → 401, затем с owner session approved/pending/none/unknown для обеих режимов. ТОЛЬКО после этого owner-signed APK имеет смысл устанавливать на HONOR 50.
- Оставшийся функциональный предел варианта 2: строки неиндексированных песен в `tracks` безопасно дадут `unknown`, а не ложный `none`. Если этого недостаточно для всех песен/CTA, пробовать сохранённый вариант 3, а не аудио.


## 13. ИТОГ ТЕКУЩЕЙ ПОПЫТКИ — НЕ ДЕЛАТЬ ЛОЖНЫХ ЗАЯВЛЕНИЙ О ГОТОВНОСТИ

- Вариант 2 подготовлен в существующей combined branch; серверный status-only endpoint и Android status UI fallback реализованы, PHP/JVM/JS/Python CI PASS, Android module Java compile PASS. НЕТ изменений аудио, FileInfo, Cipher, Passport, owner audio grants и подписи.
- **FlokiNET `api.celikom.com` — единственный реально используемый Android API, и новый endpoint сейчас 404**. Нужен **авторизованный деплой только двух PHP status файлов/фрагментов в действующий FlokiNET** через существующий защищённый owner Floki channel. В `main` лишь read-only ознакомились с `floki-restricted-deploy.yml` и `floki-temporary-maintenance.yml`. Этот канал ограничен forced-command gateway/environment `floki-deploy`; для него нельзя самовольно создавать обходной deploy workflow на экспериментальной ветке, менять DNS, аудио или код Floki без законного служебного разрешения.
- Старый Hostinger после ошибочного промежуточного status-only деплоя **точно восстановлен** в предыдущий immutable release: [49648808515 PASS](https://github.com/manufact-test/nomusic/actions/runs/49648808515). Legacy deployment/rollback workflow files удалены из рабочей ветки после успешного backout, чтобы не повторить ошибку.
- Owner-signed APK `versionCode 24025548` изготовлялась только внутри CI, но **не передана и не загружена в artifacts**: [build run 49647771875](https://github.com/manufact-test/nomusic/actions/runs/49647771875) завершился FAIL на *чистом Redroid Android 13 guest boot* (`ANDROID_BOOT_GUEST_APEX_FAILURE`/guest exit) **до установки/запуска APK**; однократный точечный rerun failed job дал тот же infrastructure fail. Это **не свидетельство проблемы кода/музыки на HONOR 50**, но также не даёт безопасно утверждать, что APK прошла тестовую загрузку. Artifact list пуст. Нельзя выдавать старую 24025547 под видом новой или выдумывать прямую ссылку.
- Следующие необходимые действия: (1) в явном owner-approved operational scope безопасно развернуть узкий статусный endpoint на **FlokiNET**, сохранив все остальные PHP API/audio файлы, и проверить живой HTTP 401 без auth + статусы с auth; (2) отдельно решить упаковку *одной* owner-signed APK без повторного анализа музыки, при необходимости использовать разрешённую диагностическую сборку с честным `Redroid NOT TESTED`, но не маскировать redroid fail; (3) owner HONOR 50 обе категории, approved/pending/none/unknown, кнопки и music swap.
- Никаких новых веток, merge/revert, клиенто- или backend-audio модификаций. Никаких публикаций Chrome или GitHub Release.


## 14. FLOKINET STATUS-ONLY DEPLOY VERIFIED; OWNER-SIGNED 24025548 APK BUILD PENDING (16.12.2026)

**Owner authorized:** узкий деплой status-only API на реально используемом `api.celikom.com` через защищённый `main` FlokiNET owner-maintenance channel. Никаких изменений музыки/Passport/Android runtime. Не повторять Hostinger деплой.

**Фактически выполнено:**
- Авторизованный read-only preflight [49650556610 PASS](https://github.com/manufact-test/nomusic/actions/runs/49650556610): текущие live `Application.php` и `TrackUploadStatusService.php` в Floki совпадают с `main` по git blob SHA (сервис main отличается от старой Android ветки; нельзя копировать весь файл). В исходном live был HTTP 404 на новом endpoint.
- **Сама live установка [49650784524 PASS](https://github.com/manufact-test/nomusic/actions/runs/49650784524):** через одобренный owner-maintenance gateway точечно **вставлены один read-only GET route в Application.php и один метод resolveMetadata в TrackUploadStatusService.php**. Перед правкой проверены точные git blob SHA, сделан приватный backup исходных файлов, каждое PHP изменение проверено `php -l`, rollback-on-error, нет изменений SQL/музыки/аудиовыдачи/Account/Passport. Вариант main `state()` проверяет также `track_requests`: pending suggestion безопасно преобразуется в `pending` статус.
- Live checks: `https://api.celikom.com/api/v1/health → 200`; старый `tracks/version-status → 401` без сессии; `resolve → 401` без сессии; **новый `tracks/version-status-by-metadata → 401` без сессии**. Это именно live FlokiNET, не Hostinger.
- **Реальный read-only SQL service acceptance [49651014749 PASS](https://github.com/manufact-test/nomusic/actions/runs/49651014749):** live `2308/2308` Yandex catalogue rows имеют непустые title+artist+duration; среди первых 250 catalog rows **250/250** вернули свой Publisher ID в `resolveMetadata`, только допустимые `approved/pending/none`. Негативный несуществующий трек возвращает `unknown` без ID. Никаких данных песен и секретов в логах, транзакция READ ONLY.
- После приёмки main maintenance request возвращён к **инертному no-op** [41664da8c4](https://github.com/manufact-test/nomusic/commit/41664da8c4d41c40dc810ab0d8865237faef9792), no-op run [49651134288 PASS](https://github.com/manufact-test/nomusic/actions/runs/49651134288). Не оставлять исполняемый root deployment request открытым.
- Ранее ошибочно изменённый legacy Hostinger уже откатан на exact previous immutable release [49648808515 PASS](https://github.com/manufact-test/nomusic/actions/runs/49648808515), он не является Android API.

**Android APK:** backend теперь реально доступен. Текущая установленная HONOR 50 по-прежнему `24025547` и **не знает новый metadata endpoint**. Комбинированная status-only source branch имеет fallback, авторизацию, revision/owner guards и готовую build version `24025548`, но ранее две owner build попытки доходили до подписанного APK в ephemeral runner и падали из-за `REDROID_ANDROID13_GUEST_APEX_BOOT_FAILURE` до upload artifact. Не путать ошибку guest infrastructure с Android runtime и не объявлять музыку сломанной.

Точечно скорректирован **только существующий `.github/workflows/android-a1-405-owner-build-only.yml`**, не Android source: build [run 49651328248](https://github.com/manufact-test/nomusic/actions/runs/49651328248) должен выполнить все существующие source/JVM/Python/JS/signing gates, проверить подписанную единственную `UPDATE_EXISTING` `24025548` APK и отдать её как Actions artifact, **без утверждения Redroid PASS**. В receipt `Redroid NOT_TESTED_INFRA_FAILURE`, owner runtime не проверен. Не публиковать GitHub Release/Chrome Store. Пока build run фактически не завершился — не утверждать готовность APK.

При настоящем success artifact: скачать ZIP, извлечь **именно APK** для прямой ссылки пользователю, проверить SHA256/подпись/package/versionCode и runtime acceptance на одном HONOR 50. Обе группы («Наши песни» и «Моя волна»), 3 статуса и кнопки, A→B→A и отсутствие stale transfer, подтверждение работающей музыки. Если для неиндексированных песен будет `unknown`, это ожидаемая fail-closed граница варианта 2, а не повод залезать в аудио. Вариант 3 сохранён.


## 15. OWNER APK 24025548 — SINGLE ARTIFACT SUCCESS (16.12.2026)

**Теперь готово к реальной owner-проверке HONOR 50. НЕ product release и НЕ приёмка Android runtime.**

- Existing combined branch, **Android/music/Passport runtime source без изменений относительно статуса варианта 2**; только build workflow изменён для прохождения package/signing gates без падающего ДО запуска Android гостя Redroid.
- [GitHub Actions build run 49651328248 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/49651328248). Единственный artifact `celikom-a1-405-honor50-apk`, ID `16932728196`. Build source HEAD `d80425f26e4ae70f3847b83bb22b7e7375a22c97`. Package `pro.celikom.yandex.nativeclonelab`; versionCode `24025548` (> installed `24025547`); installMode `UPDATE_EXISTING`; owner signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Size `72015852` bytes, APK SHA256 `51bd03bd898dc4d32ca70b1f7e61aca421c3174ce66a703d86958277b86c7d16`.
- Artifact ZIP скачан и APK извлечена в ChatGPT runtime: `/mnt/data/CELIKOM-A1-405-HONOR50-24025548.apk`. Сверены ZIP contents (ровно 1 APK), `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, bytes SHA256, версия, package, signer. Использовать **прямую ссылку на эту APK** (не ZIP/не предыдущий APK), если файл в том же container session подтверждён.
- CI выполнял source/JVM/Python/JS/signing/static-gates. Redroid infrastructure ранее дважды падал на `ANDROID_BOOT_GUEST_APEX_FAILURE` до установки APK; текущий artifact честно помечен `NOT_TESTED_REDROID_GUEST_APEX_INFRA_FAILURE`, owner HONOR 50 ещё НЕ тестировал. Не утверждать, что подмена/статусы уже проверены на телефоне.
- **FlokiNET status-only endpoint реально развернут и проверен:** [deploy run 49650784524](https://github.com/manufact-test/nomusic/actions/runs/49650784524), [read-only real DB acceptance 49651014749](https://github.com/manufact-test/nomusic/actions/runs/49651014749), 2308/2308 catalogued, 250/250 unique verified samples, HTTP auth 401; никаких audio/grants/DB changes.
- Owner action: установить **поверх текущей** CELIKOM, не удалять, не сбрасывать данные, не трогать Original Яндекс Музыку. Проверить статусы `approved/pending/none/unknown` и Suggest/Upload во **всех** режимах («Наши песни» и «Моя волна»), быструю A→B→A, сохранность работающей подмены. Если кнопки для unknown песни закрыты — не записывать это как ошибочный `none`; отдельный статусный alias вариант 3 сохранён. Только после owner-проверки считать A1-405 принятым или планировать узкую коррекцию.


## 16. ПЕРЕДАЧА 16.12.2026 — ВЛАДЕЛЕЦ ПОЛУЧИЛ APK И УШЁЛ ЗА ДИАГНОСТИКОЙ

**Это актуальная точка продолжения. Не путать с историческими статусами разделов 9–14.**

### Главное условие пользователя

- На последней **проверенной** до нововведения установленной APK `24025547` **музыка и подмена работали во всех режимах**; некорректны были **статусы и зависящие от них кнопки везде** («Наши песни» и «Моя волна»), НЕ только в последнем.
- Владелец **получил** одну подписанную owner-test APK `24025548`, пошёл устанавливать и проверять, **ещё НЕ прислал новую диагностику и не сообщил результат**. Нельзя считать, что на HONOR 50 уже `24025548`, что статусы работают или не работают, и что music regression присутствует.
- **Следующий чат обязан сначала ознакомиться с документами, затем ждать диагностический TXT, скриншоты/наблюдения владельца. До них НЕ собирать APK, НЕ деплоить сервер, НЕ править код, НЕ запускать собственное исследование музыки.**

### Три варианта после исследования — отдельный обязательный файл

**[A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md](A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md)** хранит полный порядок и критерии:

1. **Попытка 1 — already-existing verified Publisher ID → version-status.** Проверили: путь уже был, но в сохранённой старой диагностике для нескольких песен `NO_EXACT_PUBLISHER_TRACK_ID` — не хватает ID. **Недостаточно, не переделывать и не лезть в аудио.**
2. **Попытка 2 — текущая, тестируется:** read-only server lookup `title/artist/album/duration` → `track_id` + статус только при ровно одном проверяемом каталожном соответствии. Status-only consumer в Android; серверный метод реально запущен на FlokiNET, не Hostinger. Если новая диагностика покажет частичную проблему, **сначала дорабатывать точечно этот вариант**, особенно metadata/HTTP/status/CTA/race/stale.
3. **Попытка 3 — резерв:** отдельный `status-alias` индекс только проверенных `normalized_title/artist/duration/album → service_track_id`, если `tracks` не покрывает реальные пользовательские сценарии. **НЕ реализован и НЕ разрешён к автоматическому запуску;** обосновать данными диагностики и отдельным scope для схемы БД при необходимости. Ни в одном случае не изменять audio/Passport.

### Точная поставленная сборка и сервер

- Repo: `manufact-test/nomusic`.
- **Только existing branch:** `experiment/android-a1-405-combined-owner-honor50-20261214`. Никаких новых веток, merge, повторных объединений или нескольких параллельных APK.
- **APK:** `CELIKOM-A1-405-HONOR50-24025548.apk`, размер `72015852` bytes, SHA256 `51bd03bd898dc4d32ca70b1f7e61aca421c3174ce66a703d86958277b86c7d16`. Build source HEAD `d80425f26e4ae70f3847b83bb22b7e7375a22c97`. Owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, `versionCode 24025548`, only `UPDATE_EXISTING` over `24025547`, never uninstall/clear data.
- **Build PASS:** [GitHub Actions `49651328248`](https://github.com/manufact-test/nomusic/actions/runs/49651328248), artifact ID `16932728196`, single APK. **Redroid test НЕ выполнен** из-за `ANDROID_BOOT_GUEST_APEX_FAILURE` самой VM в предшествующих запусках (без запуска APK). Runtime acceptance — только HONOR 50 и явный ответ владельца. Прошлый скачанный `sandbox:/mnt/data/CELIKOM-A1-405-HONOR50-24025548.apk` действителен только после проверки в конкретной текущей сессии, не подставлять путь автоматически в другом чате.
- **Фактический сервер:** `https://api.celikom.com` на FlokiNET, НЕ Hostinger. Узкий status-only деплой [`49650784524` PASS](https://github.com/manufact-test/nomusic/actions/runs/49650784524); реальная READ-ONLY проверка БД [`49651014749` PASS](https://github.com/manufact-test/nomusic/actions/runs/49651014749): `2308/2308` пригодных каталожных записей, `250/250` однозначных сопоставлений в выборке, для отсутствующей песни `unknown`, без auth HTTP `401`, /health `200`. Узкий деплой добавил только маршрут и метод, не заменял newer main `state()`, не трогал БД/аудио; защищённый maintenance request возвращён к no-op [`41664da8`](https://github.com/manufact-test/nomusic/commit/41664da8c4d41c40dc810ab0d8865237faef9792).
- Старый Hostinger после промежуточного ошибочного status-only деплоя **полностью откатан** [`49648808515` PASS](https://github.com/manufact-test/nomusic/actions/runs/49648808515). Не возвращаться туда и не менять DNS/музыку.

### ДЗ СЛЕДУЮЩЕМУ ЧАТУ ПОСЛЕ ДИАГНОСТИКИ

1. **До файла:** только прочитать этот раздел, отдельную карту трёх вариантов и [готовое первое сообщение/полное ДЗ](A1-405-NEXT-CHAT-FIRST-MESSAGE-20261216.md). Ждать.
2. **После файла:** установить из diagnostics, действительно ли запущена `24025548`; сопоставить status labels и Suggest/Upload во **всех** режимах, `approved/pending/none/unknown/checking`, A→B→A, отсутствие stale callback, смены owner epoch, повторных публикаций UI. Проверить только status/current-song UI trace и HTTP status endpoint/response, а не audio internals.
3. **Если работает:** зафиксировать owner verification и updated docs; не выпускать лишнюю APK.
4. **Если нет:** кратко показать `симптом → доказательство из диагностики → ровно какой статусный компонент меняется → targeted regression`. Сначала точечно исправить текущий **вариант 2**, не прыгать в алиасы наугад. `not_indexed` / `ambiguous` — безопасное `unknown`, отсутствие ID не означает `none`.
5. Если документально доказано, что каталог не даёт безопасно подтвердить identity, вспомнить **вариант 3** из отдельного сохранённого файла, с отдельным разрешением на новую status-only схему при необходимости; **никаких новых путей через аудио**.
6. В будущей owner APK только после реальной причины: текущие ветка/package/signature, `UPDATE_EXISTING`, строго более высокий versionCode относительно установленного (после успешной установки `24025548` → `24025549` или выше); одна осмысленная сборка, прямой APK, без релизной публикации. Компиляция и тесты не равны owner PASS.
7. Поддерживать все три документа и итог правки, НЕ терять первый вариант, текущий второй и резервный третий. **Никакой повторной отдельной Account/Passport P0 работы.**

**Абсолютные запреты сохраняются:** музыкальный движок, подмена, FileInfo, Cipher, MediaSession, playback, audio grant, vendor XAPK, Passport, Android Account, оплаты, миграция и публичный релиз неприкосновенны. **Владелец сейчас проверяет; следующий чат ЖДЁТ его результатов.**

## 17. РЕЗУЛЬТАТ OWNER-ПРОВЕРКИ 24025548 И СТАТУСНЫЙ FIX 24025549 (16.12.2026)

Это текущий приоритетный раздел. На HONOR 50 владелец показал одинаковую ошибку «Не удалось проверить версию песни CELIKOM» и две заблокированные CTA в разных песнях/режимах. Screenshot: «Из моей головы — Гарик Погорелов». Приватный TXT `CELIKOM-A1-Diagnostics-1797370693901.txt` получен и просмотрен (не коммитить). В нём видны смены revisions песен, WEB_PAYLOAD/WEB_EVAL_CALLBACK; старого exact Publisher ID нет. РЕАЛЬНАЯ ПРИЁМКА ВАРИАНТА 2 для 24025548: FAIL.

**Точная исправленная причина:** `NativeCelikomWebPanel` формировал `tracks/version-status-by-metadata?...` из уже показанной песни, но `NativeOwnerControlPlane.customerGetAllowed()` не разрешал этот маршрут. `customerGet()` возвращал `invalid_request` до авторизации и HTTP; готовый FlokiNET status-only endpoint не вызывался. Это исключительно ошибка клиентского статусного allowlist.

Владелец отдельно разрешил узкое исключение: изменить только разрешённые status-запросы в `NativeOwnerControlPlane.java`, не auth/account/Passport. В source commit `e6dd0f6093274dbd279e8bee0e6960388218e52f` добавлено строгое выражение для percent-encoded title/artist/album/duration, соответствующий статический regression в status test и versionCode `24025549` в существующем workflow. Других изменений runtime нет. Status/UI тест [49660692323](https://github.com/manufact-test/nomusic/actions/runs/49660692323) PASS; source compile [49660692326](https://github.com/manufact-test/nomusic/actions/runs/49660692326) на момент записи ещё не подтверждён как PASS.

Одна реальная owner-signed build-only сборка 24025549 инициирована marker-коммитом `5f15aa7c4bd427e315afb24607914da98b67fb57` через existing workflow, run [49661031082](https://github.com/manufact-test/nomusic/actions/runs/49661031082); **пока не считать APK собранной, выданной или принятой**. Предыдущий push-run 49660692391 был зелёным только для preflight, job `build-and-deliver` был SKIPPED — он APK НЕ собрал. Итог смотреть по финальному status/artifact настоящего run.

Если новая APK реально готова: подтвердить owner signer/package/versionCode и UPDATE_EXISTING поверх 24025548, дать прямую ссылку на **саму APK**, не ZIP/Actions. Только после проверки владельца обоих режимов, `approved/pending/none/unknown`, Suggest/Upload можно принять вариант 2. Пока вариант 2 дорабатывается, вариант 3 остаётся не начатым резервом. **Никаких правок музыки, подмены, определения песни, FileInfo, Cipher, Passport, серверного audio или БД.**

## 18. OWNER APK 24025549 СОБРАНА И ПЕРЕДАНА (16.12.2026)

Сверка после исправления allowlist: status-only test run [49660692323](https://github.com/manufact-test/nomusic/actions/runs/49660692323) PASS; Android Java source compile [49660692326](https://github.com/manufact-test/nomusic/actions/runs/49660692326) PASS. Единственная owner-signed build-and-deliver выполнена [49661031082](https://github.com/manufact-test/nomusic/actions/runs/49661031082) SUCCESS, не путать с preflight-only run 49660692391 (там был SKIPPED build).

Artifact ID `16937401996`; ZIP содержит ровно одну APK. Извлечена и передана пользователю прямым файлом `CELIKOM-A1-405-HONOR50-24025549.apk`. SHA256 `b948ebb52b9b4201f80972fb1fa9e0f609361a508ad48988a29c25b5c2a21a51`; bytes `72015852`. Package `pro.celikom.yandex.nativeclonelab`; `versionCode 24025549`; owner signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; install `UPDATE_EXISTING` поверх 24025548, без удаления данных. Source commit `5f15aa7c4bd427e315afb24607914da98b67fb57`; документы обновлены позднее, их SHA не меняет байты APK. Build-PROVENANCE.json и файл SHA256SUMS.txt сверены с извлечённой APK.

Новая APK **ещё не проверена владельцем на HONOR 50**. Redroid Android13 `NOT_TESTED_INFRA_FAILURE`, это не runtime fail приложения и не runtime PASS. Критерий: реально работающие `approved/pending/none/unknown`, CTA, обе категории, A→B→A; сохранить уже работавшие музыку/подмену. До результата владельца не считать A1-405 завершённым. Если проблема остаётся, диагностировать только status/UI/HTTP второго варианта; вариант 3 сохранить не начатым. Никаких audio, FileInfo, Cipher, MediaSession, Passport, auth, DB, server audio изменений.

## 19. OWNER-FAIL 24025549 — ИСПРАВЛЕНЫ ПОТЕРЯ УСПЕШНОГО HTTP-ОТВЕТА И ЛОЖНОЕ «ПРОВЕРЯЕМ» (16.12.2026)

Владелец проверил `24025549` на HONOR 50: при разных песнях, в том числе «Как в 2010 — Татем, Ямыч Восточный Округ», всегда «Проверяем наличие версии CELIKOM…», Suggest/Upload неактивны. Результат **FAIL** (работающая подмена не является предметом этой оценки). Владелец прислал приватный диагностический TXT `CELIKOM-A1-Diagnostics-1797404981590.txt` (3299 строк, НЕ коммитить) и screenshot. В TXT видны revision и смены current-song, `WEB_PAYLOAD` и `WEB_EVAL_CALLBACK`; нет отдельного trace для metadata HTTP, поэтому не утверждать факт конкретного HTTP-ответа из TXT.

**Точная code-level ошибка второго варианта:** `NativeOwnerControlPlane.customerGet()` устанавливает `String error=""` при успешном HTTP и вызывает `callback.done(safeData,safeError)`. `NativeCelikomWebPanel` в metadata-only resolver проверял `if(error!=null||data==null)`, ошибочно признавая пустую строку ошибкой, отбрасывая любой успешный `data` с `track_id` и статусом. `NativeWindowSongPresence.applyMetadata()` преобразовывал это в `unknown/identity_pending`, но `View.label()` выводил «Проверяем…» даже при `refreshing=false`. Это кодовое доказательство неверного отображения и потери результатов. Третий вариант всё ещё не нужен.

**Узкий source fix:** коммит `3f9a4ddbf428b6db3f4232f6958a5d656e3fb4d9`: в `NativeCelikomWebPanel.java` только проверка `(error!=null&&!error.isEmpty())||data==null`, так что пустая строка успеха сохраняет server response; в `NativeWindowSongPresence.java` только wording: «Проверяем» при реально `checking/refreshing`, а `unknown/identity_pending` — «Статус песни CELIKOM пока не определён». `versionCode 24025550` в build-only workflow и статические регрессионные проверки; коммит `d89358c66c076a7fe14023c09323eeae76be5ef0` обновил status-only Java-тест и проверку unknown, сохраняя блокировку кнопок. Версии 24025549 повторно не строить.

**CI:** предварительный Java-test на коммите `3f9a4dd` упал только на старом ожидании постоянного «Проверяем»; тест исправлен. Повторный [status-only CI 49741751061](https://github.com/manufact-test/nomusic/actions/runs/49741751061) **SUCCESS**, включая Java `NativeWindowSongPresenceTest`, JS WebPanel, PHP status metadata, Python status contract. Android source compile [49741647070](https://github.com/manufact-test/nomusic/actions/runs/49741647070) на момент записи ещё не завершён.

Следующий шаг: **одна** owner-signed build-only APK `24025550` тем же package/signature, `UPDATE_EXISTING` поверх `24025549`. После SUCCESS проверить SHA, signer, package, выдать прямую `.apk` (не только Actions/ZIP). Runtime на HONOR50 ещё неизвестен! Проверить обе категории, approved/pending/none/unknown, Suggest/Upload, A→B→A, сохранность музыки. Никаких audio, FileInfo, Cipher, renderer, Passport, vendor XAPK, server, БД изменений. Вариант 2 продолжается; вариант 3 остаётся резервом.

## 20. ОДНА APK 24025550 УСПЕШНО СОБРАНА И ПЕРЕДАНА; ЖДЁМ OWNER-ПРОВЕРКУ (16.12.2026)

**Результат сборки:** [GitHub Actions run 49741964133](https://github.com/manufact-test/nomusic/actions/runs/49741964133) — SUCCESS, job build-and-deliver SUCCESS. Artifact ID `16972363493`; ZIP содержит ровно одну APK. Извлечена в прямой файл `CELIKOM-A1-405-HONOR50-24025550.apk` и передана пользователю (не только Actions/ZIP).

**Проверенные метаданные APK:** `72015852` байт; SHA-256 `be324d6b49230a1b1e4525e2126c226e75e0832d673ec6174a479db39613ae6f` (реально рассчитан по извлечённому файлу и совпадает с `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`); package `pro.celikom.yandex.nativeclonelab`; versionCode `24025550` (выше установленной `24025549`); signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; owner_signer_verified true; `UPDATE_EXISTING`; source commit `372c19fad5ba2e80feb86b17c93706f7328c25f9`. Нельзя удалять установленную версию и данные.

**Кодовые/CI проверки:** [status regression 49741751061](https://github.com/manufact-test/nomusic/actions/runs/49741751061) SUCCESS: Java, JS, PHP metadata status and Python contracts. Исправление строго второго варианта: пустая строка ошибки успешного запроса теперь не отбрасывает ответ, `unknown` отделён от `checking`. Вся работа зафиксирована в разделе 19. Не пересобирать без новых оснований.

**Runtime на HONOR 50 ещё не проверен для 24025550.** Следующее действие: получить наблюдения и TXT владельца; проверить статусы и Suggest/Upload во всех режимах, A→B→A, отсутствие регрессии музыки. Если подтверждённая песня отображает `approved`, `pending` или `none` по реальному статусу API и CTA корректны — ждать подтверждения владельца и сохранить результат. Если всё ещё неправильно — доказать конкретную ошибку только status/UI/HTTP второго варианта. `unknown` не считать `none`; вариант 3 резервный, без отдельного согласования не запускать. Никаких audio, FileInfo, Cipher, renderer, Passport, vendor XAPK, DB/server изменений.

## 21. OWNER FAIL 24025550 — АУДИТ ЗАВЕРШЁН, ЕДИНЫЙ ПЛАН ДАЛЬНЕЙШЕЙ РАБОТЫ (16.12.2026)

**Это единственный актуальный этап.** Владелец получил и проверил 24025550, сообщил FAIL: новая надпись «Версия песни CELIKOM доступна для подмены», обе CTA закрыты. Скриншот «Как в 2010 — Татем, Ямыч Восточный Округ» сам по себе корректен для действительно approved; нельзя объявить ни ошибку конкретного approved, ни успешность metadata API по одному скриншоту. Предыдущие три APK 24025548/49/50 не приняты. Владелец потребовал прекратить цикл мелких правок и сборок каждые 20 минут, сначала провести полный аудит, затем одно комплексное исправление. Аудит проведён, отчёт прочитан полностью и сохранён: [A1-405-TECHNICAL-AUDIT-24025550-20261216.md](A1-405-TECHNICAL-AUDIT-24025550-20261216.md). Самостоятельное актуальное первое сообщение: [A1-405-NEXT-CHAT-FIRST-MESSAGE-20261216.md](A1-405-NEXT-CHAT-FIRST-MESSAGE-20261216.md). Карта вариантов сохранена.

### Точка старта — не повторять исследование

- Репозиторий manufact-test/nomusic, единственная ветка experiment/android-a1-405-combined-owner-honor50-20261214. Код APK 24025550 — 372c19fad5ba2e80feb86b17c93706f7328c25f9; документационный checkpoint перед аудитом 9bebbdc5e252a7abc6955cc6c4e7d822ee3d35f5. В этой передаче только docs, никакого кода, сборок, деплоев.
- Последняя APK 24025550: [build 49741964133 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/49741964133), artifact 16972363493, SHA256 be324d6b49230a1b1e4525e2126c226e75e0832d673ec6174a479db39613ae6f, package pro.celikom.yandex.nativeclonelab, owner signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, UPDATE_EXISTING. CI SUCCESS не owner PASS.
- Вариант 1 exact Publisher ID недостаточен (NO_EXACT_PUBLISHER_TRACK_ID). Вариант 2 metadata lookup реализован, но имеет системные клиентские дефекты. Вариант 3 status-alias индекс НЕ начинать: только при доказанном принципиальном ограничении исправленного варианта 2 и отдельном согласовании.
- Уже исправлены: 24025549 — allowlist нового GET; 24025550 — пустой error="" при успехе и различие unknown/checking. Не отменять эти исправления.
- Доказанные аудитом дефекты с путями/строками: два источника approved (NativeCelikomWebPanel.windowVersionStatus, 429–439); metadata lookup зависит от canonical displayed ID (NativeWindowSongPresence.observe, 69–106); metadata customerGet без Context (WebPanel 127–143); запись none при уже подтверждённом grant в Suggest/Upload (WebPanel 631–640, 709–740); observe + refresh создаёт два query (WebPanel 418–427, Presence 94–125); тесты не проверяют всю цепочку. Существующий publisherForAction уже поддерживает metadataPublisherId; не переписывать без основания.
- TXT подтверждает смену revision/media_digest и успешную доставку WebView, но не конкретный metadata HTTP результат и не явный versionCode. Signed-grant override конкретного скриншота — гипотеза. Не объявлять её доказанным runtime фактом.

### Последовательность выполнения (обязательная)

**Этап 1 — read-only, единственный блокер перед правкой.** Сверить действующий production handler GET /api/v1/tracks/version-status-by-metadata на https://api.celikom.com (FlokiNET), особенно pending track_requests, replacement pending, status/state/request_status и can_suggest/can_upload. Использовать существующий разрешённый механизм чтения, не выводить секреты. Деплой и проверки ранее: 49650784524, 49651014749; 2308/2308 metadata, 250/250 matches, неизвестная запись unknown, auth required. Старый Hostinger не production. Не подменять фактический handler файлом main. Если нет доступа или контракт расходится, остановить затронутую часть, кратко описать блокер и согласовать. Если совпадает, сервер вообще не трогать.

**Этап 2 — единое status-only исправление.** Сверить указанные методы с HEAD, не повторять широкий аудит. Сделать NativeWindowSongPresence единственным источником UI status; signed grant — максимум safety guard, не override и не изменение аудиогрантов. Убрать противоречивую запись none при approval. Запускать metadata по уже отображаемым title/artist/album/duration без требования canonical displayed ID; результат привязать к revision/ownerEpoch/generation/displayed snapshot, verified server track_id использовать для status/actions, не угадывать ID. Убрать дублирующий observe/refresh. Сохранить stale fences, проверку текущего action key, auth, fail-closed. Добавить status-only trace по существующему Context: versionCode, revision/ownerEpoch, запрос, HTTP/result, digest verified ID/status, applied/stale, payload и CTA. Не логировать токены/приватные данные. Не изменять определение песни, playback или общую авторизацию. Если необходим выход за границы — остановиться и согласовать, не импровизировать.

**Этап 3 — интеграционные проверки ДО сборки.** Настоящие URL/allowlist/customerGet/JSON/callback → presence → Java payload → JS renderer → native Suggest/Upload handlers. Изолированный production-shaped HTTP fixture, без записи в production. Нельзя подставлять готовый согласованный payload вместо проверяемой цепочки. Сохранить unit-тесты, добавить регрессии по всем дефектам. Матрица из отчёта: approved, pending replacement, pending suggestion, none, unknown not_indexed/ambiguous, checking, 401/429/5xx, пустой album, Unicode/&/апостроф, отсутствие canonical displayed ID, grant conflict, duplicate query, поздний callback, ownerEpoch, A→B→A, обе категории, none→настоящий action с verified ID→pending. Для none Suggest разрешён, Upload только при допустимой duration; остальные состояния закрывают обе CTA. Проверить фактические can_suggest/can_upload и safety guards, не ослаблять их. Ошибки не становятся none и не висят в checking. Проверить diff на отсутствие изменений защищённых файлов. Если harness/стенд не позволяет доказать цепочку — не скрывать, не заменять её строковыми assertions и не запускать сборку ради галочки.

**Этап 4 — только после успешных интеграционных проверок одна owner APK.** Следующий кандидат 24025551, если фактически установленная версия 24025550; иначе строго выше реально установленной. Та же ветка, package, signer, UPDATE_EXISTING, без удаления данных. Не запускать build-only marker/workflow до gate; preflight/test-only не равно APK. Проверить compile, artifact с одной APK, SHA256, package, versionCode, signer; выдать прямую проверенную ссылку на .apk, не только ZIP/Actions. Если файл нельзя извлечь/выдать — сообщить, не придумывать sandbox путь. Redroid ранее не запускал VM; если повторится, это infra blocker, не runtime PASS/FAIL приложения.

**Этап 5 — owner приёмка и документация.** На HONOR 50 обе категории, несколько известных approved/pending/none/unknown, кнопки, A→B→A, сохранность музыки по наблюдению владельца. Никаких обещаний полного покрытия каталога. Зафиксировать результаты, обновить три документа и отчёт при новых доказательствах; не закрывать A1-405 без owner PASS. Если после исправления варианта 2 доказано ограничение сопоставления — отдельно согласовать вариант 3, не делать его автоматически.

### Абсолютный scope

Музыка и подмена в обоих режимах работали до статусных попыток. Не исследовать и не менять музыкальный движок, FileInfo, Cipher, MediaSession, playback, renderer, source hooks, audio grants/cache, vendor XAPK, Android Passport/Account P0, manifest/package/signature, серверное аудио, каталог/БД, платежи. Уже отображаемая песня — вход, не переделывать её определение. Не создавать ветки, merge, параллельные APK. Только status/UI/HTTP, тесты и документы. Read-only серверная сверка не является разрешением на серверные изменения. Владелец согласовал направление комплексного исправления, а текущий чат получил отдельное поручение только сохранить документы и передать ДЗ; выполнение этапов — следующему чату. Не ждать заново старой диагностики 24025548/49/50: её выводы уже зафиксированы. Не повторять исследование с нуля.


## 22. ВАРИАНТ 2 — КОМПЛЕКСНОЕ ИСПРАВЛЕНИЕ STATUS/UI В ТЕКУЩЕЙ ВЕТКЕ (16.12.2026)

**Приоритет перед разделом 21 для состояния исходников; раздел 21 сохраняет результаты аудита и правила.** После owner FAIL APK `24025550` продолжена ТОЛЬКО разрешённая status-only работа в прежней ветке. Новая APK ещё НЕ передана/НЕ принята.

### Клиентские исправления
- `NativeWindowSongPresence.java`: идентификатор уже видимой песни остаётся UI-якорем и может быть нечисловым; каталожный status запрос по отображаемым title/artist/album/duration выполняется без требования canonical MediaSession ID. Подтверждённый `service_track_id` остаётся отдельным Publisher/action ключом. Строгие `revision/ownerEpoch/generation` и fail-closed сохранены. `observe()` сообщает о новом запросе, позволяя убрать второй `refresh()`. Для exact GET `status=none` + `request_status=pending` / `state=requested` нормализуется в UI `pending`. Для `unknown/not_indexed/ambiguous` — нейтральная надпись и закрытые CTA. Отдельно проверены URL encoding, action authorization predicate и отсутствие неопределённого `checking` после HTTP ошибок.
- `NativeCelikomWebPanel.java`: `NativeWindowSongPresence` — единственный владелец видимого `versionStatus`, signed-grant больше не переписывает результат в `approved`, но сохраняется fail-closed safety fence перед CTA. Убраны противоречивые записи `setVersionStatusFromPresence(...,"none")` в native Suggest/Upload. HTTP metadata и exact GET вызываются с существующим trace `Context`, записываются request/result, digest подтверждённого ID, apply/stale, status+CTA и versionCode (без токенов, секретов и приватных метаданных). Не выполняется observe+refresh в одном логическом запросе.
- Не изменялись music/audio/FileInfo/Cipher/MediaSession/playback/Passport/Android Account/vendor XAPK/audio grants, production PHP/БД и вариант 3. Сравнение diff от `75cc8dbe...` проверяет scope только status Java, JVM/JS/Python тесты и test-only workflow.

### Интеграционное покрытие до owner APK
- Добавлен изолированный локальный HTTP fixture (НЕ production) + **реальный** `NativeWindowSongPresence`, реальный shared URL/CTA predicate и реальный embedded `NATIVE_JS.renderCurrentSong`. Проверки: approved, pending audio, pending suggestion, none, unknown not_indexed/ambiguous, ошибки 401/429/5xx, нет canonical displayed ID, Unicode/ampersand/апостроф/пустой album, signed grant conflict, duration=0 (Suggest разрешён по verified exact ID, Upload закрыт), A→B→A, ownerEpoch, stale HTTP, duplicate/refresh и `markPending` после action. Результат не подменяется заранее согласованным JS payload: JS получает данные из настоящей Java state machine после HTTP; мост Java payload остаётся тестовым и Android `customerGet`/native action handler полностью instrumented на телефоне НЕ проверен.
- Test-only workflow `android-a1-405-status-latency-jvm.yml` выполняет PHP/JVM/JS/Python + новый `test_a1_405_http_js_integration.py`; текущий успешный прогон до последней настройки versionCode: [49751481924](https://github.com/manufact-test/nomusic/actions/runs/49751481924); после настройки [49751667869](https://github.com/manufact-test/nomusic/actions/runs/49751667869) PASS. Android source compile предыдущей версии статусного исправления [49750609751](https://github.com/manufact-test/nomusic/actions/runs/49750609751) PASS; компиляция более свежих source-only commit ещё проверяется.
- Версия следующей единственной owner APK подготовлена `24025551`, `UPDATE_EXISTING` с тем же package/signer. В `android-a1-405-owner-build-only.yml` добавлен integration test **до упаковки**, запуск build-and-deliver пока НЕ произведён; нельзя выдавать зелёный job `validate-private-target-generators` за сборку APK.
- Read-only повтор исторического live FlokiNET acceptance [49651014749](https://github.com/manufact-test/nomusic/actions/runs/49651014749), attempt 2, отклонён штатной защитой `FLOKI_STALE_REQUEST_REFUSED` (старый main SHA; сервер не изменён). Сохраняются результаты **успешной оригинальной** production проверки attempt 1 / деплоя [49650784524](https://github.com/manufact-test/nomusic/actions/runs/49650784524) и точный сохранённый код вставки с `track_requests` pending. Нельзя обходить SHA fence, редактировать main/prod или объявлять свежую SQL-проверку успешной.
- Owner PASS отсутствует; только после зелёной финальной исходной компиляции и test-only матрицы разрешена **одна** подписанная APK `24025551` и реальная приёмка на HONOR 50 в ОБОИХ режимах с проверкой музыки владельцем. Если текущая проверка не докажет native action path, это отдельное непокрытое место, не объявлять его runtime PASS. 


## A1-405 owner APK 24025551 — verified single build after integrated status-only repair (16.12.2026)

- Единственная owner APK после комплексной status-only работы успешно собрана: [GitHub Actions 49752290552](https://github.com/manufact-test/nomusic/actions/runs/49752290552), **SUCCESS** по build-and-deliver, без других APK-кандидатов. Финальный source SHA `42dc7dc11f640e36af90a9fa16565dec062c3e7b`, ветка `experiment/android-a1-405-combined-owner-honor50-20261214`, artifact `celikom-a1-405-honor50-apk` ID `16977113046`.
- Архив извлечён, в нём **ровно одна APK**; отдельный файл `CELIKOM-A1-405-HONOR50-24025551.apk`, размер `72015852` байт, SHA256 `892b107d40b0c6b15e0ca57920054698b3af3f28eae769fd3d4a3d79fe4c54ba`. Самостоятельно из APK Signing Block и AndroidManifest проверены `versionCode=24025551`, package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. `UPDATE_EXISTING` поверх 24025550, без удаления данных.
- Перед сборкой [test-only 49751667869](https://github.com/manufact-test/nomusic/actions/runs/49751667869) **PASS** с изолированной HTTP→Java Presence/CTA→embedded JS матрицей; [Android source-only compile 49751440651](https://github.com/manufact-test/nomusic/actions/runs/49751440651) **PASS** для финального Java-кода, последующие коммиты до сборки — тестовые ожидания, versionCode, документы и build marker. В owner build интеграционная проверка повторно прошла перед упаковкой, signer/package/version/hash gates PASS.
- **Owner runtime НЕ ПРОВЕРЕН**: HONOR 50 должен подтвердить статусы approved/pending/none/unknown, реальные CTA и actual Suggest/Upload (при подходящей duration) для «Наши песни» и «Моя волна», 12–16 переключений и A→B→A, сохранность работающей музыки. Redroid до сих пор **NOT_TESTED_INFRA_FAILURE**, CI не подменяет owner PASS. Это **не product release**.
- Protected diff от `75cc8dbe...` содержит только status-only `NativeWindowSongPresence.java`/`NativeCelikomWebPanel.java`, JVM/JS/Python tests, test-only/owner-build workflow и эти docs. Ни audio/FileInfo/Cipher/MediaSession/playback/Passport/vendor/сервер/БД не менялись. Вариант 3 **не начинался**. Production read-only re-run 49651014749 attempt 2 был отклонён старым SHA fence `FLOKI_STALE_REQUEST_REFUSED`, без серверных операций; исторический original PASS 49651014749 attempt 1 и deploy 49650784524 сохранены.
- **Ссылка на APK в конкретном чате**: `sandbox:/mnt/data/CELIKOM-A1-405-HONOR50-24025551.apk` (в другом container/session этот sandbox путь НЕ предполагать существующим). Для повторной передачи скачивать artifact 16977113046, извлекать одну APK, сверять SHA256/package/version/signer; нельзя давать ZIP вместо прямого APK.


## 23. Вариант 2 — strict canonical metadata retries и диагностика причины UNKNOWN (16.12.2026)

После owner-проверки APK 24025551 получен diagnostic TXT CELIKOM-A1-Diagnostics-1797409978308.txt: 9 metadata HTTP результатов, из них 4 APPROVED и 5 UNKNOWN; HTTP ответы успешно доходили и применялись. Однако traceWindowReply записывал общий STATUS_ONLY, скрывая серверную причину not_indexed/ambiguous. Последняя песня на экране — «Еле дыша — KREC»; конкретная причина UNKNOWN для неё в старом TXT не сохранена. Не объявлять все пять UNKNOWN ошибкой клиента: серверный контракт возвращает UNKNOWN при отсутствии/неоднозначности точного каталожного совпадения.

**Клиентское status-only улучшение варианта 2 внесено:**
- NativeWindowSongPresence.metadataStatusPaths() строит исходный точный запрос и только два безопасных канонических варианта: Unicode NFC/NFD плюс нормализация Unicode whitespace в обычные одиночные пробелы. Все запросы идут через тот же GET version-status-by-metadata, с точным title+artist+album+duration и серверным unique-candidate fence. Нет title-only, fuzzy, lower-case, ё→е, удаления пунктуации или подстановки MediaSession ID.
- Повторные запросы выполняются только после ответа unknown/not_indexed. ambiguous, HTTP ошибки и invalid response остаются fail-closed. Если NFC/NFD варианты дают разные track_id либо разные статусы — результат unknown/ambiguous; если совпадают — используется один подтверждённый server ID. Если ничего не совпало — остаётся unknown/not_indexed, никогда не none.
- NativeCelikomWebPanel использует общий resolver, прекращает повторные попытки при смене generation и пишет METADATA_QUERY_STARTED / METADATA_HTTP_RESULT с настоящим reason, затем итог METADATA_RESOLUTION, WINDOW_MATCHED_ID и WINDOW_STATUS_APPLY/STALE_DROP. Raw metadata, токены и URL не логируются.
- Обновлён локальный HTTP fixture → реальный Java Presence/CTA → embedded JS renderer: дополнительно NFD→NFC match, NBSP→space match, конфликт двух канонических вариантов остаётся UNKNOWN. Test-only run [49765163096](https://github.com/manufact-test/nomusic/actions/runs/49765163096) SUCCESS, 20 payloads, Java state tests, JS renderer, Python contract gates PASS. Android source compile [49765061659](https://github.com/manufact-test/nomusic/actions/runs/49765061659) SUCCESS — финальный Java status-код скомпилирован без сборки APK. Все gates варианта 2 PASS; разрешена одна owner APK 24025553.
- Следующая единственная owner APK — 24025553, UPDATE_EXISTING поверх 24025551, только после source compile PASS. Сервер, БД, production handler, music/audio/FileInfo/Cipher/MediaSession/playback/Passport/Android Account/vendor XAPK не менялись. Вариант 3 не начинался.


## 24. Вариант 2 — metadata pending track_requests normalization (16.12.2026)

Перед выдачей кандидата 24025552 обнаружен ещё один status-only пробел: metadata GET читал только поле status, в отличие от exact-ID GET, который применяет exactCatalogueStatus(status, request_status, state). Поэтому production-shaped metadata response status=none + request_status=pending + state=requested мог ошибочно стать NONE и открыть Suggest/Upload. Кандидат 24025552 не выдавать и не устанавливать.

Исправлено в NativeCelikomWebPanel: metadata resolver теперь использует общий exactCatalogueStatus(), сохраняя pending track_requests. Добавлены fixture case «Уже предложено» (server-shaped none + request_status pending + state requested), Java regression и JS renderer case. Матрица теперь 21 payload. Следующая единственная owner APK — 24025553, после повторного PASS test-only и Android source compile. Сервер/БД не менялись; вариант 3 не начинался.


## 25. Вариант 2 — финальные gates после pending normalization (16.12.2026)

- Metadata GET теперь применяет exactCatalogueStatus(status, request_status, state), как exact-ID GET. Regression fixture проверяет status=none, request_status=pending, state=requested → UI pending, обе CTA закрыты.
- Полная test-only матрица [49767007211](https://github.com/manufact-test/nomusic/actions/runs/49767007211) SUCCESS: 21 HTTP→Java Presence/CTA→embedded JS payload; canonical NFC/NFD, NBSP, conflict fail-closed, pending metadata request, 401/429/5xx, ABA/ownerEpoch and retained regressions PASS.
- Android source compile [49766615368](https://github.com/manufact-test/nomusic/actions/runs/49766615368) SUCCESS для финального Java-кода, без APK.
- Build run [49766016399](https://github.com/manufact-test/nomusic/actions/runs/49766016399) создал кандидат 24025552, но он superseded: не выдавать/не устанавливать, поскольку собран до pending-normalization правки. Следующая и единственная выдаваемая APK — 24025553.
- Финальный owner build 24025553 запускается только после этих gates. Сервер/БД и все запрещённые music/FileInfo/Cipher/MediaSession/playback/Passport/Android Account/vendor XAPK слои не менялись. Вариант 3 не начинался.


## 26. Финальная owner APK 24025553 собрана и проверена (16.12.2026)

- Build-and-deliver [49767499609](https://github.com/manufact-test/nomusic/actions/runs/49767499609) SUCCESS; artifact ID 16984856042, ровно одна APK.
- Файл CELIKOM-A1-405-HONOR50-24025553.apk; package pro.celikom.yandex.nativeclonelab; versionCode 24025553; UPDATE_EXISTING поверх 24025551; размер 72,019,948 байт; SHA-256 26e8d2669d48f23fe9c0000cdaa1b184ee2013611bde112fcdb4bdc7e6c6361c; owner signer SHA256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- BUILD-PROVENANCE SHA совпал с извлечённой APK; workflow выполнил apksigner verify (1 signer) и aapt package/version assertions. Test-only [49767007211](https://github.com/manufact-test/nomusic/actions/runs/49767007211) PASS, 21 payload; source compile [49766703318](https://github.com/manufact-test/nomusic/actions/runs/49766703318) PASS.
- APK 24025552 — superseded, не использовать. 24025553 ещё НЕ проверена владельцем на HONOR 50; это package-only build, не runtime PASS и не релиз.
- Запрещённые audio/FileInfo/Cipher/MediaSession/playback/Passport/Android Account/vendor XAPK/server/DB слои не изменялись. Вариант 3 не начинался.


## 27. Owner FAIL APK 24025553 — новое ДЗ по status-only song identity (16.12.2026)

Владелец проверил APK 24025553 на HONOR 50: заметного улучшения статусов нет. В «Моей волне» и альбоме большая часть песен определяется, но остаются повторяющиеся UNKNOWN; «Хлоп-Хлоп — Птаха, GUF» в альбоме CELIKOM показывает неопределённый статус; «Ты знаешь, мама — FEARSTbeats» в «Моей волне» также показывает UNKNOWN. «Как в 2010» сначала не определилась, но после выхода/возврата в «Мою волну» определилась. Для UNKNOWN обе CTA закрыты — не открывать их без подтверждённого NONE.

Диагностика CELIKOM-A1-Diagnostics-1797415978547.txt прочитана (3107 строк, содержит V24025553). 11 METADATA_HTTP_RESULT: 5 APPROVED, 6 UNKNOWN/NOT_INDEXED. Все HTTP JSON responses, callbacks и METADATA_RESOLUTION/WINDOW_STATUS_APPLY дошли; это не общий сетевой сбой. Многократно есть PRESENCE_DECISION/SKIPPED/NO_EXACT_PUBLISHER_TRACK_ID. Одновременно есть MEDIASESSION_SNAPSHOT/PUBLISHED и CUSTOMER_CURRENT_SONG/IDENTITY/EXACT_TRACK_ID при publisher_digest=NONE. Один anonymized media_digest d532da1a9ddd0724 повторяется на нескольких UNKNOWN revisions, но raw metadata не логируется, поэтому не утверждать, что это точно «Хлоп-Хлоп».

Код NativeCurrentSong.Metadata.from() уже получает точный numeric Yandex ID из существующего MediaSession MEDIA_ID/MEDIA_URI; Snapshot.id и Publisher FileInfo ID намеренно разделены. Технический аудит запрещает считать их одинаковыми без доказательства. Владелец разрешил использовать существующий song.id только в status/UI слое, не меняя producer/MediaSession/audio. Прежде чем передавать его в exact status endpoint, новый чат обязан выполнить один read-only check production contract: ожидает ли endpoint именно Yandex MediaSession ID или tracks.service_track_id. Для Suggest/Upload всегда нужен подтверждённый server catalogue/action ID. Если direct ID lookup не подтверждён, использовать song.id как current UI identity/stale fence, а не как Publisher ID.

Полное актуальное ДЗ и все этапы: [A1-405-NEXT-CHAT-HANDOFF-24025553-SONG-ID-STATUS-20261216.md](A1-405-NEXT-CHAT-HANDOFF-24025553-SONG-ID-STATUS-20261216.md). Вариант 2 продолжается; вариант 3 не начинать. APK 24025553 runtime status acceptance = FAIL; build/signature gates были PASS. Никаких изменений музыки, FileInfo, Cipher, MediaSession, Passport, server/DB не выполнять.
