# A1-384 — implementation and owner-test status

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Latest Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Код уже внесён

- `2cf8a29bf1f4732d482b2946fd99c5cbd586895e` — A1-384: exact-revision grant tracking, native duplicate guards, exact-session Stop, guarded Restore and regression tests.
- `0aa269009067a27b90c4fe7c43214830056f4edd` — при смене metadata revision grant прежней ревизии не переиспользуется: запускается новый Resolve для той же точной Track ID.
- `3768627767812a278d109e36bed2b25491ac5fec` — Start/Stop/Restore дополнительно привязаны к актуальному snapshot revision; устаревшая команда не отправляется.
- `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0` — обновлён тест точного имени A1-384 owner APK.
- `ba2bb69a013900733b998a3d4f58c57225dedfca` / `8137dec922b4efa8060bcc090ced16ca482cac50` — CI-контракт обновлён под требование реального Stop через точную MediaSession и Restore через source reprepare.

## Что изменено

1. Успешный FileInfo grant закрепляется за точным Track ID и metadata revision. Grant другой ревизии не может открыть Suggest/Upload.
2. UI и native handlers блокируют дублирующие Suggest/Upload; проверка повторяется при выборе файла и непосредственно перед отправкой.
3. Поздний NONE или ошибка presence не могут понизить подтверждённые pending/approved.
4. Stop отправляет PAUSE/STOP только если действие объявлено точной текущей MediaSession.
5. Restore сначала запрашивает точный текущий mediaId, затем использует исходный guarded reprepare; при позднем setter допускается одна bounded retry. Проверки Track ID, setter generation, PeriodID, SLOT_B и source reference сохранены.

## Проверки

- Account/UI security contract run #94: PASS.
- Renderer observer JVM regression run #810: PASS.
- A1 #170 read-only module compile run #426: PASS.
- Targeted ARM13 owner-test run #1444: выполняется на актуальном code HEAD; предыдущий #1437 был NO_GO. ARM13 NO_GO нельзя переименовывать в PASS.
- x64 full private module compile run #140: queued; до завершения не считать сборку подтверждённой.
- Owner APK ещё не сформирована. A1-378 остаётся отклонённой и не должна устанавливаться повторно.
- FileInfo response recognition остаётся строгим: не добавлялась blanket-обработка неизвестных DTO или любого HTTP 200. Дубли блокируются по подтверждённому Resolve/FileInfo grant с точной ревизией.

## Следующий шаг

Дождаться завершения полного x64/ARM13 pipeline. Только если обязательные compile, DEX и signer gates пройдут, использовать существующий pipeline для одной приватной UPDATE_EXISTING A1-384 APK. Если ARM13 останется NO_GO, допустим только явно разрешённый pipeline owner-test exception с честным `NO_GO_MANUAL_OWNER_TEST`; никаких обходов проваленных проверок.

Проверка владельца — только один трек: наличие версии/отсутствие дублей → Stop → Restore original → Start/Resume. Не просить повторно проверять весь альбом, менять VPN/сеть или присылать прежнюю диагностику.
