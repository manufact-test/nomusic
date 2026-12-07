> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# CELIKOM Android A1 №264 — реальная BETA88 HONOR 50: позитивное решение без ALT; BETA89 finite-firstopen

**06.12.2026. Прямое продолжение №263/262/255 и неизменного №204; не новая архитектура.**

## Факт реального телефона

Получен пользовательский файл `CELIKOM-A1-Diagnostics-1796564822489.txt` (2534 строки). Он содержит предыдущий V87 в начале rolling log, но активный целевой MAIN экспорт подтверждает `DIAGNOSTIC_BUILD=NAV_V88_Y2025_ONE_OWNER_2010_FIRSTOPEN_EXO_TRIAL` и `DIAGNOSTIC_BETA_BUILD=A1_BETA88_2010_OWNER_FIRSTOPEN_NATIVE_EXO_TRIAL_20261206`. Владелец подтверждает: **подмены звука нет**.

- Точный исходный выбранный source от S01 до S08: `SAME_SELECTION`; оригинальный Exo: `EXO_OPEN_OK/EXO_READ_POSITIVE=MANY`.
- Подписанный owner grant: `OWNER_RESOLVE_APPROVED=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, `GRANT_ADMITTED=ONE`; на exact prepare `DECISION_ALTERNATE=ONE`. Это ещё НЕ подключение ALT.
- `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE`; `FIRST_OPEN_DEFERRED_ARM_CALLED=NONE`; `SOURCE_FIRST=NOT_CONNECTED`. Реальная ALT подмена **не состоялась**.
- Конкретное *новое* несовпадение BETA88 с настоящим original `UC2`: `SESSION_1_ORIGINAL_FIRST_POSITION=ZERO`, `SESSION_1_ORIGINAL_REQUEST_LENGTH=POSITIVE`, `SESSION_1_ORIGINAL_OPEN_LENGTH=POSITIVE`, `SESSION_1_ORIGINAL_LENGTH_RELATION=SAME`, `SESSION_1_FIRST_OPEN_REOPEN_CONTRACT=PASS`. В BETA88 `exactWholeFirstOpen` требовал строго `UC2.length==-1`, поэтому у этого источника реальное **положительное** значение гарантированно отсекало trial ещё до `armDeferredOriginalDataSource`.
- `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY`, `MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE` наблюдались в раннем rolling log, не имеют доказанного совпадения именно с финальным выбранным owner-событием; их нельзя автоматически выдавать за причину отказа текущей песни. Сохранять точные Factory, Timeline/PeriodID и setter проверки, не отключать их.
- `LIVE_PERIOD_NO_READ_WITNESS=MANY` — без ALT open/read это закономерно, и не является разрешением на второй проигрыватель. `CODEC_CONFIG_AAC=FEW`; нет доказательства включённого owner MP3.
- `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`, издательские AlbumId/editionId по-прежнему не доказаны; CELIKOM `BETA_ALBUM/BETA_EDITION` — только scope подписанного собственного каталога.

## Узкая починка в существующем Exo byte path

Не меняя план #204, signer, host, режим других песен или DRM/rights:

1. `NativeExoAlternateByteRoute.wholeStartSpec` теперь допускает оригинальный `UC2` с `uriOffset=0, position=0` и `length=-1` **или** `length>0`. Offset/position !=0, нулевая/некорректная длина запрещены.
2. **Критично:** положительная длина оригинального аудиозапроса НЕ даёт автоматически обрезать другой MP3. `BoundedCursor` сравнивает доступную полную ALT длину с vendor `DataSpec.length` до коммита: если ALT больше, закрывает cursor и возвращает ORIGINAL. Нельзя допустить частичное/обрезанное ALT аудио.
3. Только для owner trial `132465315` c CELIKOM beta-scope: после коммита ALT попытка seek с оригинальным ненулевым encoded byte offset завершается явным `IOException`, без подмешивания оригинальных bytes. Полноценная seek translation ещё не доказана.
4. Дополнены настоящие pure-Java отрицательные проверки в `NativeExoAlternateByteRouteTest`: отдельный prefetch, точная signed scope, короткий положительный диапазон без обрезки, oversized ALT → ORIGINAL до коммита, попытка seek и запрет upgrade уже original-opened source.
5. Обновлены маркеры и имя для новой *отличимой* приватной BETA89: `A1_BETA89_2010_OWNER_FINITE_FIRSTOPEN_NATIVE_EXO_TRIAL_20261206`. Глобальный `SOURCE_FIRST_BATCH_READ_ONLY=true`; все прочие песни/PCM остаются оригинальными.

## Статус и дальнейшее выполнение

Source/JVM `android-a1-native-renderer-observer-jvm` run **47657564596** SUCCESS на `2036cf29`. **ФИНАЛЬНАЯ ПРОВЕРКА И ПРИВАТНАЯ APK BETA89 ГОТОВЫ:** source commit `d6fb270965eb0a2064a1e512bb0f3ef2ece6fa68`; [CI #47658115014](https://github.com/manufact-test/nomusic/actions/runs/47658115014) JVM PASS + native disposable ARM13 main 75s PASS, `owner_apk_signer_verified=true`, `owner_apk_signer_provenance=PERSISTENT_OWNER_SIGNER`, `owner_apk_install_mode=UPDATE_EXISTING`. Обновлённые тесты `test_a1_postlogin_receipt_witness.py` теперь соответствуют V89 (не старому V88). Ни одной новой подписи.

Приватный непубличный DRAFT release ID `471240722`, tag `celikom-a1-owner-47658115014-1`, [страница черновика](https://github.com/manufact-test/nomusic/releases/tag/untagged-42e0a1b2b1ca98929c86). **Прямая owner-only APK:** [CELIKOM-A1-BETA89-HOST0-Y2025-HONOR50-20261206.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-42e0a1b2b1ca98929c86/CELIKOM-A1-BETA89-HOST0-Y2025-HONOR50-20261206.apk), **71,790,572 bytes**, SHA256 `1ce515dd92652854a81b50ecb847f9dc068bcf5b264e66d14196d64a813f5fde`. Только владелец, не публиковать. Маркер phone diagnostics `A1_BETA89_2010_OWNER_FINITE_FIRSTOPEN_NATIVE_EXO_TRIAL_20261206`.

**Живой ALT звук на HONOR 50 всё ещё НЕ ДОКАЗАН**: ни сборочная JVM, ни 75s ARM13 оригинального воспроизведения не доказывают подмену. Владелец устанавливает BETA89 поверх BETA88 без очистки данных, слушает «Как в 2010-м» и присылает свежий TXT. Если ALT по-прежнему не `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ`, выяснять только оставшийся exact current PeriodID/Child→Factory→DataSource или несовпадение полного owner MP3 с положительной длиной vendor request, не снимать fail-closed защиты и не возвращаться к поиску подписей, ChromaSync или #170.

**Главный план №204, утверждённые №255, №262 и handoff №263 действуют; никаких публикаций.**
