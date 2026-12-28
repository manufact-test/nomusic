# CELIKOM — A1-589: 100.54 HONOR 50 RUNTIME FAIL → полное ТЗ для приватной 100.55

**Дата:** 2026-12-28. **Репозиторий:** `manufact-test/nomusic`, `main`. **Тип текущей передачи:** ТОЛЬКО АНАЛИЗ И ДОКУМЕНТЫ; исходники и сборочные workflow не изменять до работы следующего чата. **Устройство:** HONOR 50. **Текущая установленная APK:** приватная 100.54 / versionCode `24025682`, `UPDATE_EXISTING`. **Следующая кандидатная версия:** 100.55 / `24025683`, не выпущена, не объявлена рабочей.

**Диагностический источник:** пользовательский `CELIKOM-A1-Diagnostics-1798465128798.txt` (5055 строк / 1 341 425 байт, SHA-256 `75850a5a41e2ab5f484772c857859ba2cc3e3c115a27ddf98402488f9e0c359d`). RAW НЕ коммитить: диагностический файл может содержать частные контекстные данные. Для сверки оригинала пользователь может приложить TXT следующему чату; ниже приведены достаточные маркеры, номера строк, методы и задачи.

## 1. Реальная обратная связь владельца — 100.54 НЕ ПРОШЛА

- При холодном старте самая первая песня сразу показывала недоступный статус. В предыдущей 100.53 первый трек в одном запуске сработал — поведение **неустойчивое**, не детерминированное.
- Обычные последующие переключения сначала работали. В альбоме песни тоже работали. После выхода из альбома в «Мою волну» статусы пропадали надолго (по наблюдению владельца — несколько минут), затем частично восстановились; пару раз заметно лагала кнопка.
- При следующем заходе в альбом уже там статусы не работали, а по возвращении в «Мою волну» снова работали. Было несколько повторных переходов.
- **Не путать:** это проблема идентификации/status/Suggest, а не утверждение, что само аудио перестало воспроизводиться.
- **Результат:** A1-588 runtime FAIL; ни первый трек, ни маршруты альбом ↔ «Моя волна» не считать исправленными.

## 2. Что подтверждено TXT, без догадок

**Качество лога:** `MAINLINE_DIAGNOSTIC_SESSION_GAP`, строка 262: `TAIL_DROPPED_BYTES_1091492_EVENTS_3563` — потеряно 3563 событий основного потока; поэтому нельзя честно восстановить каждую секунду многоминутного провала. Независимый `A1_512_CRITICAL_ARCHIVE` (стр. 2215–2761) содержит 545 записей, `dropped=0`; `A1_585_STATUS_ARCHIVE` (стр. 2762–2836) — 73 уникальные записи, `recorded=155`, `deduped=82`, `dropped=0`. Учитывать `archive_copy=YES`, чтобы не удваивать статистику. Два сохранённых архива не заменяют отсутствующий полный таймлайн.

**Первая песня:** «На, сука! (Ремастеринг 2025) — Таймер», `setter_epoch=1`, `revision=1`. На стр. 220/237 есть ORIGINAL PERIOD и CHILD; стр. 257–261 подтверждают live owner/тот же DataSource/готовую сессию, но `A1_562_IDB_CURRENT_READ_A1513_PROOF=READ_SOURCE_SIGNED_TRACK_UNPROVEN`, `SOURCE_CREATOR_OR_SETTER_UNPROVEN`, `idb_complete=NO`. События далее восстановлены в A1-585 archive, стр. 2768–2779: `A1587_FIRST_PENDING_READ=ORIGINAL_SIGNED_TRACK_NOT_READY`; `A1586_LATE_SIGNED_TO_STATUS=REJECTED/CURRENT_SELECTED_MEDIAITEM_NOT_PROVEN`; `A1587_FIRST_LATE_STATUS=WAITING`; `A1587_FIRST_LATE_WAKE=WAITING/SELECTED_CHILD_NOT_READY`, а после перехода к следующей Source — `REJECTED/WEAK_REFERENCE_OR_SESSION_CHANGED`. Причина последнего сообщения составная (слабая ссылка **или** сменилась сессия), а не доказанный GC. У первой Source не получен завершённый exact status ID-B/GET, несмотря на реальный положительный read.

**Переходы и очередность:** на видимом фрагменте `CELIKOM_SONG_STATUS_TRACE` — 37 `IDB_PRESENCE_ID_RESOLVE=UNAVAILABLE/NO_EXACT_IDB_PROOF`, 35 `IDB_PRESENCE_GET=SKIPPED/SOURCE_READY_SESSION_NOT_JOINED`. Много раз Source proof появляется на одной `revision`, а сессия переходит на следующую; после смены трека ответ старой ревизии правильно отбрасывается `STALE_DROP/SONG_OR_ACCOUNT_CHANGED` (стр. 316–320, 540–543). Истинное рассогласование Source ↔ current MediaSession/selected MediaItem должно быть разобрано, а не обходиться снятием revision/owner fences.

**Отдельная аномалия реального альбомного трека:** `setter_epoch=17`, `revision=17`; стр. 1400–1405: `NO_EXACT_ISSUER_EVIDENCE`, `UNSCOPED_FILEINFO_CANDIDATE_NOT_ACCEPTED`, `SOURCE_SETTER_ID_UNAVAILABLE`, `A1513_STATUS_PROOF_GATE=REJECTED/A1513_NON_EXACT_NO_EXACT_ISSUER_EVIDENCE`, `SELECTED_MEDIAITEM_PENDING`. Это отдельная причина провала: без точной issuer→source привязки повторный warm не создаст разрешённый ID. Нельзя брать `unscoped` candidate, ID из названия, чужой Source или MediaSession numeric id как замену.

**Что A1-588 уже починила:** 10 событий `DEFERRED/IDENTITY_EVENT_REPLAY_QUEUED` и 10 `REPLAYED/COALESCED_CURRENT_SONG_EVENT` — механизм coalescing реально активен (пример стр. 268–280, 294–306, 494–502). Его **не откатывать только из-за общего FAIL**: replay не решает недостающую первичную A1-513 proof и пропущенный session join.

**Сервер/успешные треки:** при наличии строгой proof — 8 `IDB_PRESENCE_PROVIDER=STARTED`, 8 серверных response (7 `NONE` и 1 `PENDING`), 6 `IDENTITY_CHECK=ACCEPTED` и 6 сохранённых status views; 2 ответа отфильтрованы как stale из-за сменившейся песни. Значит глобальной поломки сервера/API не обнаружено; backend не менять в рамках этой задачи. `IDB_PRESENCE_WEBVIEW_PAYLOAD` переключается между `UNKNOWN`, `NONE` и `PENDING`. Прямого доказательства отдельного CSS-багa 100.54 в этой диагностике нет, так что UI не переписывать «на всякий случай».

## 3. Охраняемые границы: ЗАПРЕЩЕНО ТРОГАТЬ

**Ни при каких обстоятельствах ради исправления статусов:**
- ID-A: паблишерский путь идентификации, `NativeCurrentSong`-action gates, publisher ID, каталог для аудиозамены; никаких fallback ID-A→ID-B или ID-B→ID-A.
- GOLDEN audio-core: renderer, FileInfo/Cipher response patch, Stage-B, исходные hooks/ExoPlayer, prefetch, playback, pause/stop, длину треков, VPN, работающую подмену. **Не менять** живые аудио-хуки и не добавлять обработчиков в горячий audio path.
- Текущие проверенные POST/Upload и submission-proof, антидубли, receipt/account scope, строгий `same-song` и `fresh exact GET` для POST. Никогда не создавать заявку при `UNKNOWN`, из метаданных или без exact-ID-B.
- Backend/admin/API, Chrome/Windows, сайт/Floki, Stable, OTA, публичную ветку публикации, Android first-install; не публиковать APK.
- Не отключать Golden/CI/подписи/whitelist, не ломать `fail-closed` при спорной или чужой идентичности. Прежнюю 100.54 оставить доступной как предыдущий build; rollback не означает удалить приложение/данные.

**Разрешено:** узкие status-only изменения и тесты в уже существующих классах; минимальные read-only diagnostic counters/bridges из уже существующих событий — только при необходимости и с доказательством безопасности.

## 4. Задание следующему чату: сначала root cause, затем правка

### P0 — починить первую Source, а не маскировать её задержкой

Исследовать `ExitCallsiteWitness.java`:
`stageA1587FirstLateStatus`, `wakeA1587FirstLateStatus`, `selectedA1586OriginalStatusCandidate`, `completeA1586LateExactStatusProof`, `rememberA1513StatusReadIdentity` и участки A1-562 signed pending read + A1-513 selected MediaItem/Period/Child. Сопоставить последовательность epoch1 со стр. 220, 237, 257–261, 2768–2779. Объяснить по коду, **какое событие должно было завершить выбранный оригинальный MediaItem и почему реальный first child/period не удовлетворил exact selected graph**. Проверить идентичность объектов, owner, setter epoch, live selected timeline и реальную последовательность callback-ов. Убедиться, что ни `WeakReference`, ни преждевременный revision fence не уничтожают шанс завершить статус до перехода на новую песню; при этом после изменения Source никакой старый proof нельзя применять. Если выбранного оригинального item **действительно нет**, fail-closed и краткий диагностический reason вместо поддельного ID.

Исправление допускается только в статусном evidence lifecycle/мосте уже существующих read-only событий. Нельзя заменять точное selected proof простым positive read. Не добавлять общие таймеры, дублирующие GET или новые аудио hook-ы как «решение».

### P1 — источник / MediaSession после альбома ↔ «Моя волна»

Смотреть `NativeIdBStatusReadLatch.java`:
`observeSourceGeneration`, `capture`, `resolveCurrentStatusId`, source→session revision fence, `NEXT_SOURCE_AWAIT_SESSION_ADVANCE`, `SESSION_JOIN_PENDING`, `SESSION_JOIN_CONFIRMED_SOURCE_REVISION`.
Смотреть `ExitCallsiteWitness.currentA1513IdBForStatusRead`, `continuousA1513StatusSourceForRetention`, `NativeIdBCurrentSongIdentity.currentId`, а также `NativeCelikomBackgroundPresence.scheduleContributionWarm`, `identityWakePending`, retry/no-proof handling, `notifyExactStatusSourceCaptured`.

Сначала построить конечный автомат и тестируемую хронологию для оригинального Source A (старый альбом) → B («Моя волна») → A/С (возврат/новый альбом). Проверить конфликт между сохранённым `sourceEvidence`, weak refs selected child, новым `MediaSession revision`, текущим owner epoch, и старыми GET callback. Особое внимание `epoch=13..18` и `epoch=17` missing exact issuer. Не допускать ложной привязки к соседнему источнику; сохранившаяся `verified NONE/PENDING` может жить только при доказанной той же песне, но **не** разрешать POST без нового свежего GET.

**Дизайн-условие:** events могут прийти в любом порядке: Source→period→child→signed positive read→selected item→MediaSession и наоборот. Состояние `PENDING_EXACT` допускается только с исходным owner/source tuple; переход в `VERIFIED` — только после всех существующих A1-513/A1-562 доказательств, без допуска metadata candidate. При смене owner/source/snapshot — старый state инвалидируется; при подтверждении того же Source не теряем уже верифицированный результат. Предложить и реализовать минимальный проверяемый патч, а не перезапускать весь статусный механизм.

### P2 — отдельно разобрать отсутствие issuer для реального альбома

По событиям `epoch17` проследить точный `TCA creator→FileInfo API argument→original source setter→selected period` в уже существующих свидетелях. Искомая причина: временно недоступный точный issuer или он вообще не пришёл к текущему selected Source. Вернуть точное событие для повторной независимой read-only валидации, если оно реально приходит позже; **не** разрешать `UNSCOPED_FILEINFO_CANDIDATE`, не выбирать «похожий» ID.

### P3 — UI и диагностика, без нового костыля с отступом

Сохранять единый `data-suggest-action-slot` из 100.54. Проверять `NativeCelikomWebPanel.java` только после исправления proof-цепочки: при `verified NONE/NONE` кнопка видна сразу; `UNKNOWN` — честное сообщение, без длительного `checking`, исчезающих надписей, дублирования и пустоты; `PENDING/REVIEWED` — корректная карточка. При быстром A→B→A не мелькают статусы B на A. Служебные статусы в DOM не должны сами инициировать разрешение POST.

Чтобы следующий runtime TXT не терял критические переходы, при необходимости добавить **узкий bounded status-only owner archive / фазовый экспорт** с причиной смены `owner_epoch, setter_epoch, revision, selected item/issuer gate` и событием принятого/отброшенного GET; НЕ записывать токены, URL, реальные ID/приватные данные. Не увеличивать лог без ограничений и не создавать новую нагрузку на аудиопоток.

## 5. Тесты, релиз и критерии приёмки

1. **До правок:** снять/зафиксировать хэши защищённых исходников, текущий `main`, базовый SHA актуальной 100.54; воспроизвести на unit/fixture расхождение `signed positive read` / `selected MediaItem` / `revision` и отсутствие issuer. Коротко описать root cause в отдельном разделе документа; нельзя объявить его доказанным только по тексту пользовательского описания.
2. **После патча:** существующие `NativeIdBStatusReadLatchTest`, `NativeTrackContributionPresenceTest`, `NativeIdBCurrentSongIdentityTest`, `webpanel-current-song.test.mjs`, A1-562/A1-563, A1-495 Golden и private prebuild. Добавить тесты permutations первых событий, weak-reference/session advance, exact album issuer late/missing, cached→fresh GET, A→B→A, 20 быстрых переключений, stale callback, logout/account change, PENDING/REVIEWED. Запрещены неверный ID, второй POST, привязка прошлой песни. Запрещены правки тестов ради обхода защиты; новый status-only SHA закрепить в Golden только после ревью диффа.
3. **Выпуск после зелёных тестов:** 100.55 / `24025683`, только **одна приватная подписанная UPDATE_EXISTING поверх 100.54**, GitHub `main`, owner workflow `.github/workflows/android-a1-497-owner-private.yml`, build-only trigger по действующей процедуре. Без Stable/OTA/Floki/first-install/public. Не менять сертификат: ожидаемый owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Получить **прямой APK, не ZIP**, проверить содержимое, SHA-256, package, versionCode, подпись v2/v3 и receipt; записать всё в ledger и NEXT-CHAT.
4. **HONOR 50 runtime пока не PASS:** 10 холодных запусков с проверкой первой песни; минимум 20 циклов «Моя волна → альбом → трек → Моя волна», быстрые A→B→A / A→B→C, несколько реальных альбомов; открывать Suggest сразу и после ожидания. Проверить корректный статус **каждой реально играющей** песни, отсутствие многоминутных UNKNOWN, лагов/прыжков кнопки, чужих статусов и ошибочных POST. Отдельно экспортировать TXT с непрерывной причинной цепочкой всех треков. Только после фактического теста владельца обсуждать закрытие.
5. Если root cause невозможно безопасно устранить сразу — разрешён **отдельный source-only диагностический кандидат**, но нельзя объявлять его готовым исправлением и нельзя выпускать повторно тот же неподтверждённый код под новой версией. Никаких скрытых дополнительных задач.

## 6. Передача, ссылки, восстановление

**База кода до анализа:** `main` commit `17b7420b2dcd56b103766879198ca21cabe12df2`, A1-588. Изменения в 100.54: `NativeCelikomBackgroundPresence.java` blob `22f1719d1a064d28eea70507ffcee65cbf903194` и `NativeCelikomWebPanel.java` blob `015529a2fcb7cf8e358f9ea3e414ea21259fb6ba`. A1-513 renderer `ExitCallsiteWitness.java` source hash `7717bd8594f4c8e7e6d78b79b8d3067a1433bb50` — **не менять** protected playback. Полное описание 100.54: `docs/android/CELIKOM-A1-588-10054-SINGLE-SLOT-AND-STATUS-REPLAY-HONOR50-20261228.md`.

**Предыдущая собранная APK:** 100.54, GitHub [owner Actions #52296590502](https://github.com/manufact-test/nomusic/actions/runs/52296590502), private artifact ID `18049584429`, build commit `5390bfea86845d9d1c5838746434ac477fd801f4`, APK SHA-256 `c66ed282556b22da25dd355807a86af22d4fc38809019a5f43f1cafa31b5ee28`. Использовать как **предыдущую версию для сравнения**, не объявлять эталонной по status runtime. Не удалять данные для downgrade.

**Статус данного задания:** только forensic report и документация в `main`; **никакой исходный код, workflow и APK в текущем чате не менялись**. Следующий чат начинает с `main` и этого ТЗ; проверяет всё по реальному коду, вносит узкий фикс, прогоняет тесты и делает приватную 100.55. Сводка критериев, приёмки и запретов выше — обязательна, а не рекомендательна.
