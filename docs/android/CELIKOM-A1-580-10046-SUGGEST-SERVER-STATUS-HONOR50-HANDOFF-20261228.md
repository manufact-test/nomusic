# CELIKOM — A1-580 / 100.46 / 24025674 — передача перед HONOR 50 диагностикой

**Состояние на 28.12.2026:** пакет собран и передан владельцу в текущем чате; ожидается его реальная проверка на HONOR 50. **Это не подтверждённое исправление проблемы в runtime.**

## 1. Репозиторий и проверяемый пакет

- Репозиторий: `manufact-test/nomusic`, единственная рабочая ветка: `main`.
- **Source HEAD, из которого собрана APK:** `fcf0963ad7cf17fb9a8fe093c11eca23ad4ff11e`. Более поздние изменения только в документах передачи не меняют байты APK.
- Включает A1-579 (отображение `pending/reviewed` в форме) и A1-580 (инструментирование полного read-only пути и исправление обработки успешного GET).
- **Приватная CELIKOM 100.46 / Android versionCode 24025674** — owner-signed, строго `UPDATE_EXISTING` поверх 100.45.
- APK: `CELIKOM-A1-497-24025674-UPDATE-CENTER-OWNER-CANDIDATE.apk`.
- Путь переданного файла в чате: `/mnt/data/CELIKOM-A1-497-24025674-UPDATE-CENTER-OWNER-CANDIDATE.apk` (не выдумывать новый путь в другом сеансе).
- APK size: **72 638 502 bytes**, SHA-256 **`f08582f1990d921bd506fe7d2146183c5f4ce73f7fbe7b185c762d133fb968ca`**; фактический файл повторно проверен перед передачей.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Сохраняется прежняя подпись; не менять сертификат.
- GitHub Actions owner-only [run 52178613556 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52178613556); оба job `validate-private-target-generators` и `build-and-deliver` SUCCESS.
- Actions artifact: ID **18004256040**, `celikom-a1-497-24025674-update-center-owner-test-private`; ZIP size **52 762 905 bytes**. ZIP upload digest `10a8d33368ed3da8e829f0f7e074fbf168d71304e5eb38172da9c66c57d01e51`.
- `first_install_authorized=false`, `CELIKOM_A1_ALLOW_FRESH_INSTALL=0`, `CELIKOM_A1_FIRST_INSTALL_PRIVATE=0`, `CELIKOM_A1_DELIVERY_MODE=UPDATE_EXISTING`, `product_release=false`.
- **Public Stable по-прежнему 100.31 / 24025659.** Stable, OTA, FlokiNET, сайт и публичный каталог не обновлялись. Ни удаление приложения, ни очистка данных не допускаются.
- CI, source/compile/build/signature/packaging verification — SUCCESS. **`native_runtime_tested=false`, `audio_tested=false`** для этой новой APK, пока владелец не предоставил свежую диагностику.

## 2. Задача и уже известная диагностика

**Единственная текущая задача:** чтение и отображение **уже существующей серверной заявки** при открытии формы «Предложить песню», включая телефон без локального подтверждения. Не смешивать с собственной отправкой.

Предыдущая диагностическая пара владельца: `CELIKOM-A1-Diagnostics-1798405008942.txt` и `Screenshot_20261227_235642.webp`. Проблемный трек: **«Нахуй — Зануда»**, у владельца уже находится в очереди админки. Старый TXT показывает `revision=3`, точное A1-513 свидетельство `EXACT_CURRENT_PERIOD_TRACK_ID` с числом `1944608`, затем `SELECTED_MEDIAITEM_UNAVAILABLE`, `DIFFERENT_DATASOURCE` и `SOURCE_SETTER_ID_UNAVAILABLE`.

**Не доказано старым TXT:** какое значение действительно вернул `idbIdentity.currentId()` при открытии формы, был ли GET `/api/v1/tracks/version-status?service=yandex&track_id=1944608`, что прислал сервер в `request_status`, принял ли результат `NativeTrackContributionPresence` и что точно увидел WebView. События `PRESENCE_QUERY` сами по себе не подтверждают ID-B GET: в приложении есть и другой потребитель с таким событием. Ветка `currentId()==null` в `scheduleContributionWarm()` делает `observe(null,...)`, планирует retry и выходит **до GET**. Нельзя объявлять «сервер не ответил» или «заявка отсутствует» без доказательств.

Нельзя заменять полноценный ID-B proof числом из лога или поиском по названию; нельзя ослаблять проверку Source/DataSource/песни/аккаунта. Уже подтверждённый **полный** proof может сохранять допустимость после кратковременной недоступности выбранного MediaItem, только пока проверка исходной привязки считает его актуальным.

## 3. Что изменено для A1-580

- `NativeCelikomBackgroundPresence.java`: дополнительные диагностические этапы `IDB_PRESENCE_REFRESH`, `IDB_PRESENCE_ID_RESOLVE`, `IDB_PRESENCE_GET`, `IDB_PRESENCE_PROVIDER`, `IDB_PRESENCE_RESPONSE`, `IDB_PRESENCE_IDENTITY_CHECK`, `IDB_PRESENCE_STORE`. Логируют ревизию/контекст песни, `currentId()`, причину пропуска или запуска GET, серверный `request_status` и результат актуализации/сохранения. Обработчик статуса не ослабляет ID-B.
- `NativeCustomerStatusError.java`: узкая нормализация успешного ответа customer GET: `error=""` преобразуется в `null`; непустая ошибка остаётся ошибкой. Ранее `NativeTrackContributionPresence.finish()` принимал JSON только при `error==null`, поэтому пустая строка могла дать ложный unknown. Сам protected `NativeTrackContributionPresence.java` и его автомат состояний не менялись в итоговом исправлении.
- `NativeCelikomWebPanel.java`: трассировка `SUGGEST_PRESENCE_FORM` на открытии и `IDB_PRESENCE_WEBVIEW_PAYLOAD` перед WebView. Существующий экран A1-579: `pending` → «Предложение уже на проверке»; `reviewed` → «Предложение рассмотрено»; неизвестно/ошибка → отправка запрещена; `none/none` → обычная отправка возможна только при прежних action gates.
- Java/JVM/UI/Python тесты и узкие source/prebuild guards дополнены для пустого error, целой proof-привязки после потери MediaItem, отсутствия GET без proof, stale song A→B и доставки `pending` в состояние формы. До выпуска исправлены ошибки вспомогательной компиляции и тестового JSON. A1-580 regression и owner-private build завершились SUCCESS.
- Версионные настройки 100.46 / 24025674 изменены только ради разрешённой приватной сборки; они **не означают** публикацию Stable или OTA.

## 4. Что нужно от владельца и что проверять в следующем чате

Сейчас **ничего не менять**. Владелец отдельно передаст новый полный диагностический TXT и, при необходимости, скриншоты после теста **100.46 на HONOR 50**. До получения файла новый чат должен только изучить этот handoff и проект, затем ждать данных, не давать заданий на новые изменения.

В свежем TXT проверить по ревизии именно текущей песни последовательность:

1. Открытие формы: `SUGGEST_PRESENCE_FORM` и `IDB_PRESENCE_REFRESH`.
2. `IDB_PRESENCE_ID_RESOLVE`: exact ID или `NO_EXACT_IDB_PROOF`, затем `IDB_PRESENCE_GET` с причиной.
3. Если GET действительно выполнен: `IDB_PRESENCE_PROVIDER` → `IDB_PRESENCE_RESPONSE` (`PENDING` / `REVIEWED` / `NONE` / ошибка) → `IDB_PRESENCE_IDENTITY_CHECK` → `IDB_PRESENCE_STORE`.
4. `IDB_PRESENCE_WEBVIEW_PAYLOAD` и фактическую карточку. Для существующей pending без локального receipt — «Предложение уже на проверке» и **0 Suggest POST**; для reviewed повторная отправка недоступна.
5. Смена песни A→B: запоздалый результат A не должен примениться к B. Без заявки при `status=none`, `request_status=none`, `can_suggest=true` обычная отправка доступна с прежними проверками; собственный POST в этом тесте не нужен.
6. Отдельно убедиться, что Upload не получил регрессию. Не чинить Upload в рамках данной задачи.

Различать **доказанную в коде** ошибку пустого `error` и **не установленную прежней диагностикой** точку отказа для конкретного `1944608`. После новой диагностики назвать **первый подтверждённый** сбой; при нехватке событий честно назвать недостающий переход. Нельзя утверждать runtime PASS по CI.

## 5. Жёсткие границы и порядок работы

- Не трогать ID-A song detection/binding/`publisherForAction`/`matchesPublisherForAction`/`canSuggestWindow`, условия реальных action gates и POST; не подменять ID-A ID-B.
- Не трогать ID-B resolver/proof latch/`NativeIdBCurrentSongIdentity`, доказательство Source/Period/DataSource/current song/account и точный ID-B before POST.
- Не трогать GOLDEN audio-core: ExoPlayer/Media3/Source/Period/DataSource/FileInfo/Decoder/PCM/AudioTrack/очередь/переключения/маршрутизацию звука.
- Не трогать Upload implementation, backend/API/БД/admin, auth, Windows, Chrome Extension, сайт/FlokiNET, OTA/Update Center, owner signer/секреты/ключи и публичную Stable.
- Не делать fresh install, не удалять приложение и не очищать данные.
- **Следующая отдельная задача** — исчезновение собственной отметки после отправки Suggest и перехода в альбом. **Последняя** — первая песня при запуске, зависающая на «Проверяем…». Не смешивать обе с чтением существующей заявки.
- Установленный порядок двух чатов: диагностический чат анализирует TXT и формулирует маленькое точное ДЗ; чат разработки выполняет только конкретное ДЗ, даёт один полный отчёт для диагностического чата, **останавливается до сборки APK**, пока владелец отдельно не скажет «Выпускаем APK». Сборки не запускать заранее.
- На новой ветке диалога прежде всего ознакомься с `docs/android/NEXT-CHAT.md`, этим A1-580 handoff, A1-576–579, `docs/api/TRACK-CONTRIBUTION-STATE.md`, стандартной процедурой релиза и ledger. После этого **ждать диагностику от владельца**, не придумывая следующий дефект и не начиная самостоятельную разработку.
