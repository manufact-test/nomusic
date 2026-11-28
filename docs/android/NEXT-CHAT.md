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
