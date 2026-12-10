Продолжаем разработку CELIKOM Android A1. Это прямое продолжение, не начинай с нуля и не меняй направление.

Репозиторий: manufact-test/nomusic
Рабочая ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112
Единственная рабочая архитектура: MAINLINE-1
Owner-accepted audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261
Последний code/test checkpoint: b2227e0f4f33956ad8e1699b5dcca3634783c10d
Последний CI: #48555390804 PASS

ОБЯЗАТЕЛЬНО СНАЧАЛА ПРОЧИТАТЬ:
1. docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md — главный регламент.
2. docs/android/NEXT-CHAT.md — текущая точка и актуальный handoff.
3. docs/android/A1-339-MAINLINE-1-MEDIASESSION-RUNNABLE-DISPATCH-20261210.md — последняя находка Handler/Runnable.
4. docs/android/A1-338-MAINLINE-1-CROSS-DEX-CONTROL-DISPATCH-STAGE-B-IDENTITY-20261210.md.
5. docs/android/A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md.
6. docs/android/A1-326-OWNER-ALBUM-PASS-DIAGNOSTICS-AND-CODE-CLEANUP-HANDOFF-20261209.md.
7. docs/android/A1-330…A1-334 — runtime inventory, source/test/CI matrix, readonly audit и owner captures.
8. docs/android/A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md — только исторический READ_ONLY/NOT_CONNECTED материал; SOURCE_FIRST не активировать.

НАШИ ТРИ ЦЕЛИ — ИДЁМ ИМЕННО В ЭТОМ ПОРЯДКЕ:
1. Полностью понять рабочее подключение к оригинальной музыке: от текущего Yandex TrackId и signed Resolve до grant/cache, FileInfo response, DTO patch, marker Cipher, штатного Exo/Media3, MPEG decoder, MediaCodec и AudioTrack. Отдельно выяснить реальные dispatch точки Play/Pause/Resume/Seek/Next/Previous. Нужна карта callers, объектов, контрактов, fallback и ошибок.
2. Очистить приложение и диагностику от действительно лишнего кода. Сначала понять назначение каждого узла; неизвестное покрыть минимальной read-only диагностикой; проверить реальные сценарии; затем удалить доказанно ненужные dependency clusters вместе с мёртвыми тестами и CI. Ничего не удалять по догадке или нулевому счётчику.
3. После этого довести существующую web-админку/backend. Не создавать вторую админку или entitlement-систему.

ВАЖНЫЙ ПРИНЯТЫЙ КОНТЕКСТ:
- Владелец уже вручную подтвердил работу подборки примерно из 10–20 композиций, включая «Ау» и «Метамфетамир»: звук, пауза/возобновление, перемотка и переключение работают. Не проси проходить весь альбом заново.
- В A1-326 описана ранее наблюдавшаяся цепочка: original Yandex TrackId → CELIKOM signed Resolve → signed grant + Range validation → FileInfoGrantCache → Retrofit/FileInfo DTO patch → Cipher marker-key passthrough → штатный MPEG decoder/ExoPlayer → Android AudioTrack.
- Последний owner TXT разобран в A1-334: экспорт полный (750 событий), но две FileInfo response generation не связались с текущим source, Resolve вернул NOT_FOUND, DTO_PATCH=0. Это ограничение конкретной диагностической сессии, не опровержение ручного PASS альбома. Не объявляй звук сломанным и не меняй рабочий путь наугад.
- SOURCE_FIRST остаётся READ_ONLY/NOT_CONNECTED; PCM и alternate Exo не считать активным музыкальным путём.
- NativePcmProbe, NativeProductionFactoryProxyGate, NativeSourceInstanceFence staged-excluded, но физически не удалены: retire_proof=false.
- A1-335/A1-336 diagnostic detour откатан; не возвращай его код.
- NativeOwnerControlPlane внутри Android — не веб-админка. Существующая админка — server/src/Admin/AdminPanel.php.
- CI #48555390804: 25 synthetic tests PASS; signed #120 — 16 splits, 6 DEX, 254 355 code bodies, 0 undecoded. Изменялись только static scanner/tests. APK не собирался/не экспортировался; ARM13 и issuer JVM jobs SKIPPED; owner device не затрагивался.

НОВАЯ НАХОДКА — НЕ ПОТЕРЯТЬ:
- Все пять Platform MediaSession callback groups доходят до общего helper fingerprint 4AA76C4830AC.
- Он создаёт concrete Runnable class fingerprint 4C1E4D651485 и передаёт этот объект вместе с Android Handler в helper F661F90F71AE.
- Внутри F661F90F71AE есть Android Handler handoff с аргументом JAVA_RUNNABLE и вызов Runnable.run() на том же аргументе.
- Это подтверждает статическую цепочку callback → Handler → конкретный Runnable. Это ещё НЕ доказывает Player API call.
- Следующая главная задача: найти точную реализацию run() именно класса 4C1E4D651485 и пройти её callers/callees до Player API. Не раскрывать все 1 248 глобальных Runnable implementors: ограничить анализ concrete receiver type 4C1E4D651485.
- Общий opaque interface B172064DDBF3 имеет два package implementors: 7BF9B4B36655 и 4F848F0FFCB5. Второй передаёт поле типа PLATFORM_MEDIA_SESSION через C19AC1065022 и 615C7B5627BB. Контракт пока UNCLASSIFIED.
- Важно о полноте: основной bounded 8-edge callback→Player graph не нашёл пути. Но secondary callback-body census имеет interface_dispatch_truncated=true для всех пяти групп; Next/Previous также ограничены 96 summaries из 600 reachable nodes. Не заявлять, что весь nested graph закрыт.
- Direct Player API: Play/Resume — 9; Pause — 12; Seek/Next/Previous — 0. Generic Seek — Android MediaPlayer.seekTo(int), не Yandex Player.
- Stage B: NO_CURRENT_SOURCE не является DTO patch gate. В owner TXT Resolve вернул NOT_FOUND, grant не появился, DTO_PATCH=0. Причина конкретного Stage B join отказа ещё не доказана.
- DTO→Cipher→Codec→AudioTrack: 30s unique-candidate joins; exact cross-stage identity не доказана.

ПЕРВАЯ ЗАДАЧА — НЕ APK И НЕ УДАЛЕНИЕ:
1. Получи live HEAD после документационного commit и проверь последние commits/diff. Не предполагай, что HEAD равен code checkpoint.
2. Открой CI #48555390804 и при необходимости перепроверь report; не повторяй уже пройденный signed DEX census без причины.
3. Продолжи статический анализ exact Runnable.run() для concrete class fingerprint 4C1E4D651485. Добавь в scanner точечное разрешение interface dispatch по exact receiver type, если текущего report недостаточно.
4. Проследи цепочку до Play/Pause/Seek/Next/Previous Player API и отдельно докажи, что receiver — текущий Yandex Player. Если путь не доходит, зафиксируй точную границу.
5. После этого исследуй B172064DDBF3 и helper chain C19AC1065022 → 615C7B5627BB.
6. Продолжи DTO→Cipher carrier map и Stage B reason attribution статически.
7. Кратко сообщи, что доказано, что осталось неизвестным и какую следующую проверку запускаешь.

НЕ НАРУШАТЬ:
- Сначала карта и понимание, затем диагностика, затем доказательная очистка, затем админка.
- APK собирать только если вопрос нельзя закрыть статически; все нужные диагностики объединить в одну комплексную сборку.
- Удалять только UNUSED_PROVEN; mixed classes разбирать по методам, не вырезать целиком.
- Не менять VPN/сеть, app data, установку, signer или аккаунт; не публиковать.
- Не трогать FileInfo/grant/DTO/Cipher/decoder/AudioTrack без конкретного воспроизводимого дефекта.
- Не повторять owner album pass и не просить уже переданные TXT.
- Не считать отсутствие статического пути доказательством отсутствия runtime path, пока не закрыты argument/receiver dispatch и ограничения графа.

Первый результат — точная цепочка callback → concrete Runnable.run() → (возможно) Player API, а не новая гипотеза или APK.