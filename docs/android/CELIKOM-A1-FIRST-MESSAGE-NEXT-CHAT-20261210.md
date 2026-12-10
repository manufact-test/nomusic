Продолжаем разработку CELIKOM Android A1. Это прямое продолжение, не начинай с нуля и не меняй направление.

Репозиторий: manufact-test/nomusic
Рабочая ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112
Единственная рабочая архитектура: MAINLINE-1
Owner-accepted audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261

ОБЯЗАТЕЛЬНО СНАЧАЛА ПРОЧИТАТЬ:
1. docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md — главный регламент.
2. docs/android/NEXT-CHAT.md — текущая точка.
3. docs/android/A1-326-OWNER-ALBUM-PASS-DIAGNOSTICS-AND-CODE-CLEANUP-HANDOFF-20261209.md — подтверждённый PASS альбома и ранее зафиксированная FileInfo/Cipher цепочка.
4. docs/android/A1-330-MAINLINE-1-RUNTIME-DEPENDENCY-INVENTORY-20261210.md.
5. docs/android/A1-331-MAINLINE-1-ALL-60-SOURCE-CLASS-TEST-CI-MATRIX-20261210.md.
6. docs/android/A1-332-MAINLINE-1-COMPREHENSIVE-READONLY-AUDIT-IMPLEMENTATION-20261210.md.
7. docs/android/A1-333-MAINLINE-1-OWNER-CAPTURE-ANALYSIS-AND-SAFE-APK-EXCLUSION-20261210.md.
8. docs/android/A1-334-MAINLINE-1-OWNER-CAPTURE-ANALYSIS-AND-NEXT-SAFE-DIAGNOSTIC-20261210.md.
9. docs/android/A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md — исторический legacy source-first, не разрешение его активировать.

НАШИ ТРИ ЦЕЛИ — ИДЁМ ИМЕННО В ЭТОМ ПОРЯДКЕ:
1. Полностью понять подключение CELIKOM к оригинальной музыке: от текущего Yandex TrackId и signed Resolve до grant/cache, FileInfo response, DTO patch, marker Cipher, штатного Exo/Media3, MPEG decoder, MediaCodec и AudioTrack. Отдельно выяснить реальные dispatch точки Play/Pause/Resume/Seek/Next/Previous. Нужна карта callers, объектов, контрактов, fallback и ошибок, чтобы в будущем осознанно вносить правки.
2. Очистить приложение и диагностику от действительно лишнего кода. Сначала понять назначение каждого узла; неизвестное покрыть минимальной read-only диагностикой; проверить реальные сценарии; затем удалить доказанно ненужные dependency clusters вместе с мёртвыми тестами и CI. Ничего не удалять по догадке или нулевому счётчику.
3. После этого довести существующую web-админку/backend до этой архитектуры. Не создавать вторую админку или entitlement-систему.

ВАЖНЫЙ КОНТЕКСТ:
- Владелец уже вручную подтвердил работу подборки примерно из 10–20 песен, включая «Ау» и «Метамфетамир»: звук, пауза/возобновление, перемотка и переключение работают. Не проси проходить весь альбом заново.
- В A1-326 описана ранее наблюдавшаяся цепочка: original Yandex TrackId → CELIKOM signed Resolve → signed grant + Range validation → FileInfoGrantCache → Retrofit/FileInfo DTO patch → Cipher marker-key passthrough → штатный MPEG decoder/ExoPlayer → Android AudioTrack.
- Последний owner TXT разобран в A1-334: экспорт полный (750 событий), но две FileInfo response generation не связались с текущим source, Resolve вернул NOT_FOUND, DTO_PATCH=0. Это ограничение конкретной диагностической сессии, не опровержение ручного PASS альбома. Не объявляй звук сломанным и не меняй рабочий путь наугад.
- SOURCE_FIRST остаётся READ_ONLY/NOT_CONNECTED; PCM и alternate Exo не считать активным музыкальным путём. Не включать их ради диагностики.
- NativePcmProbe, NativeProductionFactoryProxyGate, NativeSourceInstanceFence уже staged-excluded из APK, но физически не удалены: retire_proof=false. Проверить полные source/reflection/test/CI зависимости перед любым удалением.
- A1-335/A1-336 diagnostic detour откатан; не возвращай его код.
- NativeOwnerControlPlane внутри Android — не веб-админка. Существующая админка — server/src/Admin/AdminPanel.php; сначала изучить routes/services/DB/audit, затем подключать.

ПЕРВАЯ ЗАДАЧА — НЕ APK И НЕ УДАЛЕНИЕ:
1. Получи live HEAD ветки и проверь последние commits/diff.
2. Составь точную сквозную карту рабочего FileInfo/Cipher пути: caller/callee, идентичность объектов, проверки, fallback и соответствующие тесты.
3. Отдельно составь карту player controls и полного пути diagnostic emit → buffer → append → rotate → snapshot → export.
4. Для каждого пробела укажи: что доказано, чего не хватает, можно ли закрыть статически или нужна runtime диагностика.
5. Покажи короткий итог и продолжай по регламенту. Не спрашивай меня повторно то, что уже есть в документах.

НЕ НАРУШАТЬ:
- Сначала карта и понимание, затем диагностика, затем доказательная очистка, затем админка.
- Если назначение понятно — сохранить и документировать. Если непонятно — исследовать callers/reflection/entrypoints/tests/CI/DEX и добавлять точечную read-only диагностику, а не выдумывать назначение.
- APK собирать только если вопрос нельзя закрыть статически; все нужные диагностики объединить в одну комплексную сборку. Вторая допустима только при отдельном новом пробеле.
- Удалять только UNUSED_PROVEN; mixed classes разбирать по методам, не вырезать целиком.
- Не менять VPN/сеть, не очищать данные, не переустанавливать приложение, не выходить из аккаунта, не менять signer и не публиковать ничего.
- Не трогать FileInfo/grant/DTO/Cipher/decoder/AudioTrack без конкретного воспроизводимого дефекта.
- Не растягивать работу новыми направлениями и не выдавать согласие со мной за выполненную задачу.

Первый результат — реальная карта музыкальной цепочки и списка неизвестных, а не новая гипотеза или APK.
