# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`  
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Последняя диагностика после BETA40

Файл: `CELIKOM-A1-Diagnostics-1795893158445.txt`.

- `AUDIO_EXO_FACTORY_NESTED_LINK=EXACT_BOUND`
- `AUDIO_EXO_FIRST_OPEN_ARM=EXACT_BOUND`
- `FIRST_OPEN_COMMITTED_LINK_SAVED=ONE`
- `LIVE_PERIOD_SOURCE_CREATOR_MATCH=NONE`
- `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING=FEW`
- `LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS=NONE`
- `LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD=FEW`
- `CELIKOM_REPLACEMENT=NOT_CONNECTED`

Вывод: first-open DataSource был вооружён и committed, но текущий renderer period не смог разрешить его через точный Player Source. В диагностике остался устаревший маркер `BETA39 NAV59`; BETA41 получила новый корректный маркер.

## BETA41 NAV61 — исправление

Source commit: `314e2db5f70be5e38ca1c76ed3c3693afe600805`.

- Точный Player Source сохраняется при создании original descriptor: из current MediaPeriod selection и original MediaItem/child descriptor.
- Перед первым open() проверяется identity Player Source; несовпадение запрещает arm и committed-связь.
- При пересоздании descriptor старая привязка очищается; новый descriptor получает только свой Player Source.
- Committed DataSource сохраняется только при точном совпадении Player Source.
- Добавлены счётчики: `DESCRIPTOR_PLAYER_SOURCE_BOUND/MISSING/CONFLICT`, `FIRST_OPEN_PLAYER_SOURCE_BINDING_MATCH/MISSING/MISMATCH`.
- Добавлены регрессии на точное совпадение, чужой Player Source и пересоздание descriptor.
- JVM Stage B / owner artifact contract / NAV17 reference tests — PASS.

## BETA41 owner APK

Workflow run: https://github.com/manufact-test/nomusic/actions/runs/46183280430 — SUCCESS.

- Private draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-b175eff847b910c30ee7
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-b175eff847b910c30ee7/CELIKOM-A1-RAMIL-AU-BETA41-HONOR50-20261128.apk
- SHA-256: `b2552640982e699880aab4cb3a668cb2d7f9f06d19357e001e6fef7b547bbd4e`
- Size: 71,610,348 bytes.
- Persistent owner signer verified; signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

Native gate: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. Original publisher installed first; 16 splits verified; publisher and clone stable for 75 seconds side by side. `stage_a=NO_GO`, `acoustic_replacement_proven=false`, `audio_or_account_tested=false`, `owner_phone_touched=false`. CI confirms native launch/coexistence only, NOT audible music replacement. Release is private diagnostic draft, not stable/OTA.

## Следующий шаг владельца

1. Установить BETA41 поверх существующей CELIKOM. Не удалять приложение, не очищать данные/кеш. Оригинальный Яндекс не удалять.
2. В Яндекс Музыке проверить Ramil / 10AGE — «Ау», album `38902809`, track `144530503`, участок 00:43–00:54.
3. Проверить, нет ли ошибки Яндекса и слышна ли подменённая музыка.
4. Коротким нажатием CELIKOM сохранить свежую TXT-диагностику и прислать её.

В новой диагностике в первую очередь смотреть новые Player Source counters, `LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH`, `LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING`, `LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD` и `LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS`.

Не повторять NAV55–NAV60, старые MP3/AAC и codec override эксперименты без новых данных. Не менять Windows, main и stable/OTA.


## BETA41 owner phone result / NAV62 candidate (2026-11-29)

Owner reports no audible replacement. Actual TXT `CELIKOM-A1-Diagnostics-1795898187735.txt` confirms BETA41 NAV61, first-open binding match FEW, committed link saved ONE, live committed Player Source missing MANY, current PeriodID same MANY, alternate read same current period NONE, DataSource unresolved current period MANY. Deferred arm accepted ONE, no pending approved ONE, other deferred rejection reasons NONE. Do not infer a proven global concurrency root cause from these aggregate buckets.

NAV62 fixes an independently identified state bug: identical descriptor/factory callbacks must not erase a pending or existing exact factory product; first-open birth now retains the descriptor identity and rejects old products even if a factory object is reused across descriptor generations. Added JVM regressions. Current grant/selection fences, signature, codec, Windows, main and OTA are unchanged. This is a bounded lineage repair, NOT a completed multi-generation admission refactor or acoustic proof. Verify JVM and ARM13 before offering any newly produced owner draft. Do not offer BETA41 again.

NAV62 source `1d0119381d04055c5e09d4b3d51db1d034057d32`: JVM run 46243845396 PASS; ARM13 run 46243845403 PASS, owner export skipped because explicit flag absent. This follow-up requests owner export with unchanged production code and unchanged gates.

## BETA42 NAV62 owner result — NO_GO (2026-11-29)

Source fix: `1d0119381d04055c5e09d4b3d51db1d034057d32`. Export commit: `7757cfb3c649379e18b2bac93bd5f3538acf871c`. JVM and ARM13 PASS; owner draft run 46247022331 SUCCESS; APK SHA-256 `91498b1e91b28fde88688611a1aa38581baa9265ccbafba4a55b3a463a840ce7`. Owner tested and reported no audible replacement. TXT: `CELIKOM-A1-Diagnostics-1795944964430.txt`, exact marker `A1_TRACKID_BETA42_NAV62_DESCRIPTOR_GENERATION_REPLAY_GUARD_20261129`.

- DATASOURCE_ARMED ONE, AUDIO_OPEN ONE, AUDIO_READ MANY.
- FIRST_OPEN_DEFERRED_ARM_ACCEPTED ONE, FIRST_OPEN_COMMITTED_LINK_SAVED ONE, FIRST_OPEN_FACTORY_LINK_MISMATCH NONE.
- LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH NONE, LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING FEW, LIVE_PERIOD_SOURCE_LOOKUP_RESOLVED NONE.
- LIVE_QUEUE_SLOT_B_TYPE1_NOT2_PERIOD_ID_SAME MANY, ENGINE_HOLDER_TYPE1_STATE2 NONE, LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD NONE, DATASOURCE_UNRESOLVED_CURRENT_PERIOD FEW.
- CODEC_CONFIG_MPEG NONE, CODEC_CONFIG_AAC FEW; these aggregate counters cannot identify the exact decoder consuming the alternate bytes.
- CELIKOM_REPLACEMENT NOT_CONNECTED.

NAV62 fixed an independently testable callback replay defect, not the end-to-end failure. Aggregate counts do not demonstrate whether the armed source was prefetch, another period, or a stale lineage. FEW versus MANY is not a comparable rate. No BETA43 or new audio-routing change has been made. Do not reissue NAV62 or repeat NAV55–NAV62 variants without new evidence. Next engineering milestone: reproduce independent source/period ownership on a standalone owned Media3 fixture with two synthetic distinguishable audio sources and concurrent preparation/selection, asserting actual decoded output rather than merely open/read counters; distinguish a validated fixture from vendor-app behavior. Preserve all authorization and identity fences. Windows, main, stable/OTA untouched.
