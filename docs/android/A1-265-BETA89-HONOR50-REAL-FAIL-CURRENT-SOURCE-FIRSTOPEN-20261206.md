> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# CELIKOM Android A1 №265 — BETA89 HONOR 50: подмена не сработала; реальный first-open остаётся некандидатным

06.12.2026. Прямое продолжение №264 и НЕИЗМЕННОГО плана №204. Сырой owner TXT `CELIKOM-A1-Diagnostics-1796566490186.txt` (1936 строк). Владелец: «не работает(».

## Доказанные факты свежей V89 (не смешивать с предыдущей V88)

- MAIN: `DIAGNOSTIC_BUILD=NAV_V89_Y2025_ONE_OWNER_2010_FINITE_FIRSTOPEN_EXO_TRIAL`; `DIAGNOSTIC_BETA_BUILD=A1_BETA89_2010_OWNER_FINITE_FIRSTOPEN_NATIVE_EXO_TRIAL_20261206`.
- Права/сеть не блокируют: `OWNER_RESOLVE_APPROVED=ONE`, `OWNER_RESOLVE_MPEG=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, `GRANT_ADMITTED=ONE`, `DECISION_ALTERNATE=ONE`, `SIGNED_AUDIO_READY=ONE`.
- **Подмены не было:** `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE`, `SOURCE_FIRST=NOT_CONNECTED`. У штатного Exo `EXO_OPEN_OK/EXO_READ_POSITIVE=MANY`: играет оригинал.
- `FIRST_OPEN_CANDIDATE_ACCEPTED=ONE`, `FIRST_OPEN_SETTER_MATCH=ONE`, `FIRST_OPEN_PLAYER_SOURCE_BINDING_MATCH=ONE`, но `FIRST_OPEN_DEFERRED_ARM_CALLED=NONE`, `FIRST_OPEN_DEFERRED_ARM_REJECTED=ONE`, `DEFERRED_ARM_ENTER=NONE`, `DEFERRED_PENDING_AT_EXPORT=ONE`. **Это отказ ДО входа в арматурный метод**, `FIRST_OPEN_DEFERRED_ARM_REJECTED` маркирует итоговую `armed=false` даже если `canArm=false`, НЕ доказанная ошибка `armDeferredOriginalDataSource`.
- Внутри SESSION_1 `S01..S07=SAME_SELECTION`, **`S08_RENDERER=MISSING`** (в предыдущей BETA88 мог быть SAME_SELECTION — не переносить это доказательство на V89). `SESSION_1_CURRENT_CREATOR=MISSING`, `CURRENT_CREATOR_SOURCE_JOIN=MISSING`; original late child/descriptor/factory/S07 связаны, текущий active renderer в этом экспорте не подтверждён.
- **Новый непосредственный несовпадающий параметр V89:** `SESSION_1_ORIGINAL_FIRST_POSITION=NONZERO`, `SESSION_1_ORIGINAL_REQUEST_LENGTH=POSITIVE`, `SESSION_1_ORIGINAL_OPEN_LENGTH=POSITIVE`, `SESSION_1_FIRST_OPEN_REOPEN_CONTRACT=PASS`. В отличие от BETA88 (`FIRST_POSITION=ZERO`), теперь реальный первый `UC2.else` `!=0`. Новое разрешение `length>0` в V89 НЕ могло само по себе снять условие `wholeStartSpec(uriOffset=0, position=0, length>0|-1)`. У разных закодированных MP3 исходный original byte offset не является ALT byte offset. **Нельзя тупо разрешить NONZERO или подключать другой MP3 с того же числа байт**; это ломает правильный звук/Seek и рискует смешением/подменой чужой песни.
- Дополнительные наблюдения в раннем rolling log: `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY`, `MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE`, `MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE`; даже для zero-start это может блокировать strict current+unique factory proof. Rolling log обрезался `LOG_TRIMMED`, и эти line-events **нельзя без индивидуального event ID объявлять однозначно тем же FIRST_OPEN candidate**. Их нельзя обходить глобально.
- В диагностике `SOURCE_BATCH_READ_ONLY=ONE`, `DEFERRED_PENDING_AT_EXPORT=ONE`, `PCM_ONLY_ORIGINAL_EXO=NONE`. Code confirms one-owner trial exception was enabled; read-only on остальных исходниках остаётся.

## Проверка с кодом HEAD №264

`ExitCallsiteWitness.java` — `exactCurrentSourceAtFirstOpen` требует точные current publisher PeriodID/Child→Factory→открываемый Exo DataSource, `exactWholeFirstOpen` вызывает `NativeExoAlternateByteRoute.wholeStartSpec(...)`. Только оба условия вызывают `onExoFirstOpenDeferredArmCalled` и `armDeferredOriginalDataSource`; даже при `canArm=false` `onExoFirstOpenDeferredArmResult(false,...)` считает `FIRST_OPEN_DEFERRED_ARM_REJECTED`. На V89 CALL=NONE: до реальной альтернативы код не дошёл. Перематывать original в ALT по тому же encoded offset запрещено — это реальный contract.

**Нельзя обещать «следующая сборка решит» после одного изменения finite length; оно не помогло.** Требуется отдельно доказать source index/time origin для ненулевого original UC2 и selected Child→Factory→DataSource/current PeriodID на том же first-open. Без независимой опоры менять `wholeStartSpec`, `exactOriginalNestedFactory` или `exactCurrentSourceAtFirstOpen` — повторить провал или сломать безопасность. Без новых подписей, new host, #170, DRM bypass или второго плеера.

## Следующая работа

Точечно разобраться, почему original `UC2.position` ненулевой при первом открытии target и проверить, можно ли строго доказать эквивалент **logical media time zero** в уже имеющихся publisher source/period metadata без догадок и смены архитектуры. Параллельно — соотнести exact Factory mismatch и current period с **одним и тем же** first-open candidate; нужен one-shot correlated veto reason, а не очередные сотни счётчиков. Если нет строгой эквивалентности, fail-closed оставляем. Пока новую BETA90 только с пересчётом счётчиков не выдавать — она снова сыграет оригинал. Рабочий BETA89 остаётся установленной контрольной версией; акустическая ALT подмена **не работает**.

**Последний известный подтверждённый source APK коммит BETA89: `d6fb270965eb0a2064a1e512bb0f3ef2ece6fa68`.**
