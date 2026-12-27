# W231 —102/49 revision2 готова; обычный оригинал и кэш проверены

Причина пустой строки: текущий host обычной песни отправляет
NATIVE_CONNECTED/UNKNOWN, а старая подпись ждала несуществующий в host сигнал
NATIVE_ORIGINAL_SOURCE_VERIFIED. В101 возврат старого условия этого не исправил.

102 добавляет только показ прежнего текста «Играет оригинал» для реально
играющего текущего трека без опубликованной версии CELIKOM. Используется
подтверждённое состояние каталога, включая существующий кэш. Наши версии,
прочие надписи, цвет, доказательства источника, аудио, авторизация, кнопки,
диагностика, сервер и механизм обновления не менялись.

713 Windows tests (23 новых случая с реальным HTTP heartbeat и кэшем),39
Supervisor, CI/x64/4Yandex/publisher прошли. Финальный owner52153065168,
source29d73b6d/revision2; исправленный fixture e5a1f185 меняет только Program.cs.
Подписи, состав пакета, PE и полный85,179,927-byteEXE независимо проверены.
SHA2569ffc22dfcc5bec0571a2cfd2f5f6770e310550451d644186d7ea836b2361b61b.

**Единственный финальный production run52154022568:**
https://github.com/manufact-test/nomusic/actions/runs/52154022568
Prepare161271387310 SUCCESS, stage161271606620 WAITING;
pending_deployments подтверждает windows-stable-production.
Владелец нажимает **Review deployments → Approve and deploy**.
Не подтверждать за него, не пересобирать и не запускать повторно.

Ранний production52152801766 CANCELLED до публикации; его не использовать.
После approval продолжить ЭТОТ финальный run до stage/publicHTTPS SUCCESS,
потом владелец проверяет обычное101->102, оригинал/возврат из кэша/нашу версию.
Публичная102 и runtime UI у владельца ещё не подтверждены.
[Доказательства W231](W231-102-ORDINARY-ORIGINAL-CAPTION-20261227.md).

---

# W230 — восстановлена прежняя строка,101/48 готова к публикации

Исправлена ошибка100: CompactPopup.cs точно соответствует99 с единственным
удалённым блоком global moderation. Старая основная строка, её формулировки,
условия и цвета сохранены. Старый mapping fallback возвращён. Панели кнопок,
аудио/сервер/авторизация/обновлятор/типографика/диагностика не менялись.

Сверка всего Windows tree с99: кроме указанного удаления изменены только
версии GUI/Supervisor/установщика. Ошибочный helper100 и его23 теста удалены.
690 прежних Windows +39 Supervisor PASS; CI/x64/4Yandex/publisher SUCCESS.
Финальный owner52147659784/sourcebb24cca5/revision1. EXE85,186,704 байт SHA256
`5220e212218bac47927301d867cbb303466adeb774d6f3d5909335bb685036d2`.
Подписи, состав пакета, PE и неизменные native assets независимо проверены.

**Фактический production run52148124173:**
https://github.com/manufact-test/nomusic/actions/runs/52148124173
Prepare SUCCESS, stage WAITING; pending_deployments подтверждает
`windows-stable-production`. Владелец нажимает **Review deployments → Approve
and deploy**. Не подтверждать за него, не пересобирать и не запускать повторно.

После подтверждения продолжить ЭТОТ run до stage/publicHTTPS SUCCESS и
проверить100->101/основную строку у владельца. Публичная101 и runtime пока
не подтверждены.100 установлена, но её поведение отвергнуто по скриншоту.
[Доказательства W230](W230-101-RESTORE-LEGACY-FOOTER-20261227.md).

---

# W229 — Windows0.24.100/47 опубликована, ждём проверку владельцем

Из строки под песней убраны дубли предложения/проверки/доступности версии.
Подтверждённый источник звука остаётся; статусы внутри кнопок сохранены.
Аудио/сервер/авторизация/обновлятор не менялись.

**Production52107198042 SUCCESS:**
https://github.com/manufact-test/nomusic/actions/runs/52107198042
Подтверждение владельца принято, stage и публичная HTTPS-проверка SUCCESS.
Дополнительно независимо скачан полныйEXE85,177,681 байт; SHA256
`d657fac409e0eff1ef43eb69d4cf385de8bb082662a5c7494d14e200a142fcc0`.
Манифесты/подписи совпали с owner-пакетом, обе P256 проверены.
Публичный канал отдаёт100/47. Не пересобирать и не запускать повторно.

Все обязательные CI,713 проверок приложения,39 Supervisor, x64, четыре точных
версии Яндекс Музыки и publisher safety прошли. Owner52105685316/source43c9937d
revision2; Windows tree42bf501e6e9f28ba477d44339efbcff879237186.

Очередь задержали два старых браузерных теста расширения, занявших оба Floki
runner до штатного15-минутного лимита. После их завершения выпуск прошёл.
Перезапусков worker/служб и вмешательства в Android не было.

Осталось подтверждение владельцем обычного обновления99->100 и UI на Windows.
Реальную установку/звук/внешний вид на его компьютере пока не объявлять проверенными.
Все WAITING по99/100 ниже — исторические состояния.
[Доказательства выпуска](W229-100-CURRENT-SOURCE-FOOTER-20261227.md).

---

# W228 —0.24.99/46 ждёт только штатного подтверждения выпуска

Обе задачи выполнены: общая типографика Windows и диагностика поддержки.
Сервер51938117322 уже установлен и проверен; финальные CI, подписи и установщик
проверены. Публикация51938543924 WAITING windows-stable-production:
https://github.com/manufact-test/nomusic/actions/runs/51938543924
Только финальный owner51937747388/source dee071b3. НЕ пересобирать и НЕ делать
повторный dispatch. После Approve владельца проверить ЭТОТ run до publicHTTPS
SUCCESS и обычное.98->.99 через приложение. Типографику смотреть после установки.
Исходный код/токены/пароли в JSON не отправляются; права остаются серверными.
Первый и второй пункты не оставлены в очереди: реализация завершена.
[Полная проверка и границы W228](W228-099-TYPOGRAPHY-AND-SUPPORT-DIAGNOSTICS-20261226.md).

---

# W228 —0.24.99/46 готова; оба пункта реализованы и проверены

Типографика Windows и диагностика поддержки выполнены. Формулировки сохранены.
Сервер51938117322 уже развёрнут и проверен; чужой доступ проверен в CI,
анонимный доступ к API/выгрузке проверен на рабочем сервере.
Финальный source dee071b339f2ca6479c4d84032784a7ae32fe853,
owner51937747388, все проверки зелёные; подписи/установщик/native проверены.
Только штатная публикация через существующий protected review, точные финальные
байты. НЕ использовать первый owner51937207768, не пересобирать и не выдавать
ручную альтернативу. [W228: доказательства и выпуск](W228-099-TYPOGRAPHY-AND-SUPPORT-DIAGNOSTICS-20261226.md).
Нижние отложенные пункты — история: оба включены в этот пакет.

---

# W228 — выполняем оба согласованных пункта, Windows0.24.99/46

Владелец разрешил типографику всех Windows-текстов и исправления автоматической
диагностики поддержки. Слова/формулировки сохранять. Только ограниченный JSON,
никакого исходного кода/секретов. Чужой доступ проверять; свои данные пользователь
может видеть. [W228: объём и выпуск](W228-099-TYPOGRAPHY-AND-SUPPORT-DIAGNOSTICS-20261226.md).
Нужны CI, серверный allowlist до публикации клиента, проверенная подписанная сборка
и штатный защищённый выпуск. Аудио/авторизацию/обновлятор не менять.
Нижние отложенные записи — история, оба пункта взяты в работу этой командой.

---

# Проверка поддержки Windows — замечания, без реализации

Аудит26декабря обнаружил потери версии нового Яндекса и двух признаков плеера,
неполный контекст обновления/песни и незамороженное тело повторной отправки.
[Результат проверки](SUPPORT-DIAGNOSTICS-AUDIT-20261226.md).
Код и релизы не менять без команды на следующий пакет. Типографика остаётся
первым отложенным пунктом; формулировки интерфейса сохранять.

---

# Следующий согласованный пакет — типографика Windows (25 декабря 2026)

Зафиксировано по скриншоту владельца: в разделе «Обновление → CELIKOM» строка
«Доступна версия 0.24.98. Скачиваем в фоне…» оставляет предлог «в» в конце
строки. На скриншоте установленная0.24.97 скачивает0.24.98; это замечание
к переносу текста, а не новый сбой скачивания.

В следующем общем пакете:
- Исправить связку «в фоне», чтобы «в» переносилась вместе со словом «фоне».
- Пройти ВСЕ тексты Windows, включая состояния обновления, подсказки и ошибки:
  короткие предлоги/союзы не должны оставаться в конце строки. Проверить реальные
  переносы в узком окне и при масштабировании, а не только отдельный пример.
- Сохранить существующие формулировки и поведение. «Повторим автоматически»
  и другие обещания пользователю НЕ переписывать ради типографики.

Сейчас только записать замечание. Код не менять и отдельную версию не выпускать;
включить работу после следующей команды владельца на общий пакет правок.

---

# W227 —0.24.98/45 awaits only existing owner production review

Review: https://github.com/manufact-test/nomusic/actions/runs/51774227304
Dispatcher51774187902 SUCCESS. Pending-deployments API confirms windows-stable-production.
Exact final owner51773657244/source6a394ae0; do NOT rebuild/reissue or promote revision1.
After approval observe SAME run publicHTTPS/fullEXE success, then ordinary in-app
.97->.98. Yandex5.133.2 catalog already ready. Existing client/admin text retained;
only nonbreaking в разделе changed. Details and exact hashes in [W227](W227-098-YANDEX-51332-COMPATIBILITY-AND-UPDATE-STATUS-20261225.md).

---

# W227 —0.24.98/45 final revision2 ready for protected publication

All final-source CI and owner51773657244 SUCCESS; signatures/package/native identity
independently verified. Source6a394ae02ac9223ea23060714211914ad7394a8f. Only UI
change is nonbreaking в разделе in the old notice; ALL other client/admin wording
retained. Do not deploy admin changes or reuse revision1 owner51772887626.
Yandex5.133.2 data-only support already published by successful watcher51772887523.
Exact cause: identical RAW/ENCRAW enum moved59178->60691; checker falsely rejected
its address. No native/audio/auth runtime change. [W227](W227-098-YANDEX-51332-COMPATIBILITY-AND-UPDATE-STATUS-20261225.md).
Dispatcher98 reuses exact revision2 bytes via existing protected review. Observe
same publication/public HTTPS and ordinary in-app.97->.98; no manual install.

---

# Выпущена0.24.94/41 — штатное обновление владельца подтверждено

Protected promotion50291015899 SUCCESS, public HTTPS обеих P256/полныхEXE.
Canonical.94/41 SHA256337963c6bccbeca18b1972cfd8d1e30c9202b479dbd0c298d38f503e40b9b516.
Диагностика18декабря2026 15:38Москва: AppVersion.94, previous.93/40,
SupervisorTarget.94/41, Healthy, rollbackAttempts0. Владелец подтвердил установку
и «вроде работает». Это реальная проверка ВСТРОЕННОГО обновления.93->.94,
не ручного overlay. NativeACTIVE, modulematches, signedin, approved grants.
Сессия .94 в TXT около36с; длительное прослушивание ещё не подтверждено.
Сетевые route/timeouts15:24Москва до установки относятся к.93 и восстановились.
[Доказательства W222](W222-094-ADMIN-SECURITY-AND-INSTALL-REPORTING-20261218.md).
Не собирать новую версию без новой проблемы/задачи; аудио/авторизацию не менять.
Ниже история release checkpoints, её WAITING уже завершены.

---

# W222 —0.24.94/41 готова; ждёт только защищённой публикации

Все exact-source проверки зелёные:612W15/39Supervisor, CI/x64/3vendor smokes,
подписанныйowner50260037338. SHA256установщика
337963c6bccbeca18b1972cfd8d1e30c9202b479dbd0c298d38f503e40b9b516.
P256обеих manifest/latest, PE0.24.94.0 и неизменныеhost/renderer проверены.
Админское отображение развёрнуто50290939200SUCCESS; client.94нужен для
проверенного закрытия старых waiting после ручной установки. Текст verified
vendor reconnect убран, auth/Start/audio не менялись.
Публикация50291015899 prepareSUCCESS, stage155121241604WAITING review:
https://github.com/manufact-test/nomusic/actions/runs/50291015899
После owner approval дождаться publicHTTPS SUCCESSЭТОГОrun/.94/41, обновить
website3labels.93->.94. Затем реальное обновление.93->.94 в приложении.
Не пересобирать/не повторятьdispatch/не просить ручную переустановку.
[Доказательства и передачаW222](W222-094-ADMIN-SECURITY-AND-INSTALL-REPORTING-20261218.md).
.93остаётся public до завершённой публикации, owner acceptance.94ещё нет.

---

# W222 — новый пакет0.24.94/41 после проверки безопасности

Владелец разрешил: проверить админку/доступ/файлы; если уязвимость не найдена,
сразу сделать две согласованные правки. По целевому обзору и live negative
checks обхода не найдено; выполняем пакет. [W222](W222-094-ADMIN-SECURITY-AND-INSTALL-REPORTING-20261218.md).
.94 убирает лишний red verified-vendor reconnect и подтверждает ручной overlay
по pinned manifest+ВСЕМ installed hashes, закрывая старые waiting goals без
подмены SupervisorHealthy. Более старая цель явно отмечается новой версией.
Start/auth/audio/общие устройства/платёжные flags не менять. .93остаётся public
до полнойCI/подписи/защищённой публикации. Проверять.93->.94 встроенной кнопкой.
Историческая W221 freeze ниже переопределена этим разрешением владельца.

---

# W221 — аудит.93 завершён, собираем замечания; ПРАВКИ НЕ НАЧИНАТЬ

Владелец установил0.24.93 поверх.90, прислал диагностику18декабря11:23Москва.
[Полный список проверок и следующего пакета](W221-093-RELEASE-READINESS-AND-PENDING-FIXES-20261218.md).
В короткой свежей сессии подключение/подмены/Stop/Start подтверждаются событиями,
нет decoder/CORS/403/stall; это НЕ принятие долгого прослушивания.
Добавлены: убрать лишний красный reconnect-текст, исправить админку после
ручного overlay (.93работает, старый SupervisorHealthy от.90 сохраняетwaiting),
согласовать строго disabledStart до входа (сейчас клик открывает авторизацию).
Для платного запуска есть отдельные блокеры: реальная оплата не подключена,
livepaid flagOFF,0платежей; новый подтверждённый аккаунт получает новыйtrial,
лимита одновременных устройств нет; GitHub всё ещёPUBLIC. Ничего молча не включать.
Readonly liveaudits50257154916/50257395889 SUCCESS: auth/entitlementON, anonymous
resolve401/audio403, сервисы и security route scopes соответствуют main.
Appcode/serverfeatures/accounts/payments не менялись, новой сборки нет.
Владелец собирает замечания; реализация одним согласованным пакетом ПОСЛЕ
его команды. .93остаётся опубликованной; не выпускать.94 из-за аудита.

---

# Выпущена0.24.93 / sequence40 —18 декабря2026

Protected promotion50253953056 SUCCESS, включая независимую проверку public
HTTPS: обеP256 подписи, полный immutableEXE и customer stableEXE. Canonical
customer-stable.93/40,85,164,417 bytes SHA256
 a59e4bfb33f996219a99334acd84c20c7b407cfa2027a92adf3e5b0bc98bd4b8.
Следующий шаг владельца: установленная.92 ->.93 через разделОбновление,
закрыть Яндекс обычным способом для установки; Stop вручную не нужен.
На уже установленной.90 её старый prelaunchgate всё ещё требует одного
оверлея текущим подписаннымEXE без удаления данных. Не требовать повторной
ручной установки от владельца, если.92 уже установлена.
Публикация подтверждена; реальное обновление/звук на ПК ещё не подтверждены.
[W220: код, проверки и ограничения](W220-UPDATER-RESUME-RELIABILITY-AUDIT-20261218.md).
Предыдущие WAITING ниже завершены, не повторять build/dispatch.

---

# W220 —0.24.93/40 готова; защищённая публикация50253953056

В main62afff54 точечные исправления обновлятора: unknown Яндекс больше не
запирает обновление CELIKOM (.92/W219); .93 закрывает Windows handle перед
переносом полной .part после перезапуска и ограничивает HTTP headers75с.
604 W15/39 Supervisor и все exact-source CI прошли. Подписанная.93:
owner50252737181, SHA256a59e4bfb33f996219a99334acd84c20c7b407cfa2027a92adf3e5b0bc98bd4b8.
Самостоятельно проверены обеP256/хеши/PE0.24.93.0 и неизменные host/renderer.
Live Windows50253603121: реальные public .71/.92 installer+SHA/PE/installed
payload+missingLKG,612 assertions PASS. Сайт и publicfeed сейчас.92/39,
website deployment50253603337 SUCCESS; owner actual listening ещё не принят.
Protected publication50253953056 prepare SUCCESS, stage154996195555 WAITING
windows-stable-production review; те же.93bytes.
https://github.com/manufact-test/nomusic/actions/runs/50253953056
После owner approval дождаться public HTTPS SUCCESS ЭТОГО run/.93/40,
обновить3website labels.92->.93. Не пересобирать/не повторять dispatch.
.92->.93 проверять штатной кнопкой; на уже установленной.90 один overlay
неизбежен из-за её старого prelaunchgate. Яндекс закрывать только обычным способом.
[Доказательства и границы W220](W220-UPDATER-RESUME-RELIABILITY-AUDIT-20261218.md).
Исторические записи ниже не меняют эту точку.

---

# W219 — готова.92/39; публикация ожидает подтверждения

Все проверки прошли:601 W15/39 Supervisor, три официальных Яндекса,
подписи/хеши/PE/исходники. Actual publication50250972898 prepare SUCCESS,
windows-stable-production stage WAITING.
https://github.com/manufact-test/nomusic/actions/runs/50250972898
После подтверждения проверить этот же run до public HTTPS SUCCESS.
Не пересобирать/не запускать дубликат. Уже установленная .90 требует одного
проверенного .92 EXE поверх без удаления данных: её старый updater сам себя
при native Changed не разблокирует. [Полная передача W219](W219-UPDATER-UNKNOWN-YANDEX-DEADLOCK-20261218.md).
Исторические статусы ниже не отменяют эту точку.

---

# W219 — исправление блокировки обновления самого CELIKOM после нового Яндекса

Владелец прислал InstallUnavailable из .90 при попытке установить .91.
Найден замкнутый круг: native Changed/unknown запрещал даже подписанное
обновление приложения. Подготовлена .92/seq39 с точечным исправлением;
601 Windows-контракт прошёл, подписи/хеши/PE/исходники проверены.
[Актуальная передача W219](W219-UPDATER-UNKNOWN-YANDEX-DEADLOCK-20261218.md).
Старая установленная.90 сама не починится: после проверенной публикации
нужен один установщик.92 поверх приложения, без удаления данных.
Исторические статусы W218 ниже не описывают этот новый блокер.

---

# Выпущена0.24.91 / sequence38 — 18 декабря 2026

Публикация50156480668 SUCCESS, включая Floki promotion и независимую public
HTTPS проверку manifest/latest P256 подписей и двух полных EXE. Canonical
customer-stable0.24.91/38, SHA256
78e294b76006b5c61e3ce1743bda94c72f0efd27cceb1a14973028c5ce903b38.
Владелец подтвердил GitHub production review; установка/реальный звук на его
ПК ещё не подтверждены. Следующий шаг — обычное обновление CELIKOM до.91,
закрыть Яндекс обычным способом для безопасной установки, Старт и диагностика.
Не пересобирать и не запускать дубликат публикации.
[Полная передача W218](W218-YANDEX-51320-AUTO-UPDATE-MONITOR-20261217.md).
Исторические WAITING ниже уже завершены.

---

# W218 — готова0.24.91/38; требуется только защищённое подтверждение публикации

Все финальные проверки прошли. Сборка и обе P256 подписи/хеши/PE/исходники
проверены. Компактная админка уже развёрнута. Публикация50156480668:
prepare SUCCESS, windows-stable-production stage WAITING.
https://github.com/manufact-test/nomusic/actions/runs/50156480668
После подтверждения проверить этот же run до public HTTPS SUCCESS и.91/38.
Не пересобирать и не запускать дубликат. [Полная передача W218](W218-YANDEX-51320-AUTO-UPDATE-MONITOR-20261217.md).
Исторические статусы ниже не отменяют эту точку.

---

# W218 — 17 декабря 2026: исправление обновления Яндекса 5.132.0

Владелец поручил исправить подключение5.132, добавить общий статус в админке
и выпустить штатное обновление CELIKOM. Окно сохраняется; только убрать тире
из предупреждения, сделать его красным и добавить просьбу закрыть Яндекс
когда готовый модуль действительно ожидает безопасной установки. Никогда
не закрывать/не перезапускать Яндекс принудительно.

Подготовлена0.24.91/seq38. [Полная актуальная передача W218](W218-YANDEX-51320-AUTO-UPDATE-MONITOR-20261217.md).
Историческая0.24.90 остаётся принятой базой; публикация.91 ожидает финальных
проверок/подписанной сборки/защищённого OTA. Админка уже получила независимый
мониторинг; сейчас развёртывается компактный текст по правке владельца.

---

# Текущая основная версия Windows: 0.24.90 / sequence 37

Владелец 4 декабря 2026 года выбрал установленную **0.24.90** эталонной
базой для дальнейшей работы. Публикация выполнена; это не ожидающий релиза
кандидат. [Актуальная версия, скачивание и открытые наблюдения](CURRENT-STABLE.md).
Все более ранние контрольные точки ниже — исторические и не определяют
текущую версию. Новые правки воспроизведения сейчас не запрошены.

---

# CURRENT W216 — immediate repair implemented;0.24.90/37 release checks

Owner authorized fixing the critical wrong-song incident immediately; no more
owner evidence needed before implementation. Direct main/ordinary OTA authorized.
Do not wait for end-of-day collection or ask for another reproduction.

The exact signed Yandex5.130.1 methods reproduce wrong source ownership on .89
when an awaited prefetch entity changes ID; the fixed hook preserves matching
entity/source. Additional guard checks final native handoff and bounded repair
of known wrong cached CELIKOM sources, retaining pause/seek and valid prefetch.
Live read-only audit47301604029 confirms Basta/Skriptonit are distinct recorded
assets. Exact PC trigger is not yet provable from the older limited trace.

Candidate0.24.90/37. Finish native/vendor regressions and full final-source CI,
then fresh signing, SHA/P256/PE/source verification, exact protected OTA promotion.
Preserve .89 VPN improvements and hard Stop/logout. No queue/player rebind,
forced Play/Pause/Seek, decoder or backend authorization change. Native originals
remain transparent. Owner audio acceptance is still pending.

See [W216 evidence/implementation](W216-WRONG-SONG-BASTA-SKRIPTONIT-INCIDENT-20261204.md).
Historical analysis-only/build checkpoints below are superseded.

---

URRENT W215 — final 0.24.89/36 verified; protected OTA dispatch

Final source **e49e5e596ccb738654a78d4e2581964439768f38**, direct main.
All final-source CI SUCCESS: general47284742906, Windows integration47284742836,
x64 47284742871, exact Yandex5.129.0 47284742852, exact owner5.130.1 47284742782.
227 native JS regressions;599 Companion contracts;39 Supervisor contracts.
Fresh signed owner **47284742886** SUCCESS. Transferartifact15816467895.
Installer85,194,825 bytes; SHA256
**e6af71ecf88e6817b63a2239003d062eaec4646d7175fb85fefe4e2014743735**.
Independent final download verified artifact digest, six-file contents, both
P256 signatures/latest=immutable, production key pin, real PE VERSIONINFO
0.24.89.0/CELIKOM, and exact host/renderer hashes against final-source build.
Superseded private owner47215569715 MUST NOT be promoted.

One-shot windows-ota-89-protected-dispatch.yml reuses EXACT owner47284742886,
version0.24.89/sequence36, publish_target=floki, publish_to_production=true.
The existing windows-stable-production gate stays intact. Record the concrete
promotion run and whether it is waiting/approved/live; do not rebuild or dispatch
duplicates. No manual EXE-first. Public .88/35 stays live until the protected
promotion and public HTTPS signature/full-EXE verification complete.

Owner already authorized the repair, direct main and ordinary OTA publication.
Actual .89 audio remains unconfirmed. After OTA, check VPN+Next simultaneous and
VPN then Next; no original-first/late replacement or stale second reload. Also
retain manual pause/Next/Seek and send diagnostics after the test. Do not force
close/restart Yandex. All queued update UI/reporting work shipped in .88 already.

Full evidence: [W215](W215-VPN-NEXT-ANALYSIS-AND-REPAIR-PLAN-20261204.md).
Historical checkpoints below are superseded by this current entry.

---

W214 — ONLY protected .88 production approval remains

Exact publication run: https://github.com/manufact-test/nomusic/actions/runs/47198392947
One-shot dispatcher47198358000 SUCCESS from d979714c9e7c1cc7bf6dac679ad556530c8c438e.
Publication prepare SUCCESS: downloaded/re-verified EXACT owner47195984397,
source24f0bb38652ca278ae47508885099b881ac0b771, installerSHA256
f9af3fb4d567f2116f72541a8261cdbe3e05dee4848bfaeb77c3358584473e0e.
No compilation/re-sign. All required final-source CI SUCCESS,597 contracts.
Backend live47198061928 SUCCESS; independent HTTPS API health200 and anonymous
update report401 confirmed (the old route had404 before deployment).

Actual state: `Promote signed release to Floki stable (approval-gated) / stage`
WAITING for existing `windows-stable-production` deployment approval. Public
customer-stable remains0.24.87/34. Owner must open the run, Review deployments,
select windows-stable-production, Approve and deploy. Do not remove/bypass that
gate or rebuild/dispatch another candidate. After approval, observe Floki stage
and public HTTPS verification SUCCESS (latest/version P256 signatures and both
full EXE hashes), then canonical stable record .88/35 and real owner-PC normal
OTA .87→.88. Actual sound/VPN+Next result is unconfirmed until owner tests.

All queued code and backend work is complete. No new implementation/research or
manual EXE-first delivery is needed. Full evidence and superseded candidates:
[W214](W214-02488-ROLLBACK-UPDATE-DELIVERY-20261203.md).

---

# CURRENT W214 — final .88/35 verified; backend live; protected OTA requested

Final product source24f0bb38652ca278ae47508885099b881ac0b771, all required CI
SUCCESS (Windows integration rerun included),597 Companion contracts. Fresh
signed owner47195984397 verified: installer85,196,349 bytes, SHA256
f9af3fb4d567f2116f72541a8261cdbe3e05dee4848bfaeb77c3358584473e0e.
Use ONLY this final artifact, never intermediate .88 owner builds. Backend
update monitoring API/admin LIVE via deployment47198061928 SUCCESS. Direct
main work is authorized; native audio/source/queue/Next and authorization are
unchanged. W211 preview keep-enabled behavior intentionally restored to the
pre-W211 method by owner instruction; actual VPN+Next playback result still
requires owner testing after ordinary OTA.

The 88 one-shot dispatcher waits for all exact checks and successful backend,
then reuses owner47195984397 through the existing protected production gate.
Customer-stable remains .87/34 until that gate and public verification complete.
No manual EXE-first delivery. Record the concrete promotion run, approval/public
verification state and owner-PC .87→.88 result before calling OTA complete.
Full evidence: [W214](W214-02488-ROLLBACK-UPDATE-DELIVERY-20261203.md).
Historical status text below is superseded by this checkpoint.

---

# CURRENT — W214: all queued changes authorized, 0.24.88/35 pending

See [W214](W214-02488-ROLLBACK-UPDATE-DELIVERY-20261203.md). Owner explicitly requested
W211 network-behavior rollback first, then simplified Yandex statuses and durable
per-device update monitoring/retries/admin, direct main and normal OTA release.
The .87 protected publication completed successfully; historical pending approval
text below is obsolete. Do not change audio/source/queue or bypass protected gates.

---

# 0.24.87 normal OTA publication — protected approval pending

2026-12-03: exact publication run **47158835868** is prepared. It was dispatched
by one-shot run 47158809130 from commit 7caf04cd9d35fd5686d99336eb22238a1deb0901.
Prepare completed SUCCESS and re-verified the exact owner artifacts from
47148298539, source 8a637aed348c5f6e4a1819d8296ab4c1672bdf56. No compilation or
re-signing; exact installer SHA remains
3eabc4f38f5d4691bdd935d3cc53c6de8635106ae7a1d71c42158823ab27a763.

The `publish_floki / stage` job is WAITING for the existing
`windows-stable-production` protected deployment approval. Public 0.24.87 OTA
is NOT live yet. Owner must use Review deployments → windows-stable-production
→ Approve and deploy on https://github.com/manufact-test/nomusic/actions/runs/47158835868.
Do not change/remove the gate, rebuild, or start a duplicate publication.
After approval, wait for Floki stage and public HTTPS signature/manifest/both
EXE-hash verification to pass, then verify customer-stable record and real
owner-PC ordinary OTA from 0.24.86. Real audible playback is still pending.

---

# Owner instruction — publish 0.24.87 for real stable-channel OTA testing

2026-12-03: owner clarified that he is currently the only tester and releases
must be published to the normal customer-stable channel immediately after the
required technical checks, so the real OTA path is tested too. A manual EXE
handoff is not the requested delivery path. This explicit instruction supersedes
older statements below requiring a manual owner-install test BEFORE promotion.
It authorizes publishing the exact verified 0.24.87/34 owner package from run
47148298539 (source 8a637aed348c5f6e4a1819d8296ab4c1672bdf56). Do not rebuild it.
The existing protected production approval remains in force; do not bypass it.
Actual audible playback is still unconfirmed and must not be inferred from
publication authorization or the customer-stable approval flag.

A one-shot 87 dispatch follows the established 86 protected-release mechanism.
Inputs: version=0.24.87, sequence=34, reuse_owner_run_id=47148298539,
publish_target=floki, publish_to_production=true, expires_at blank.
Wait for exact-artifact preparation, protected publication and public HTTPS
manifest/signature/both EXE hash verification before saying OTA is live.

---

# CELIKOM Windows — CURRENT HANDOFF W213

## Final signed owner candidate — ready for owner testing

- Fresh signed owner run: **47148298539 — SUCCESS**; source
  `8a637aed348c5f6e4a1819d8296ab4c1672bdf56` (main at build time).
- Version **0.24.87 / sequence 34**. No prior owner artifact reused. Build,
  signing and packaging ran fresh; production promotion/publication jobs skipped.
- Installer: `CELIKOM-Windows-0.24.87.exe`, **85187947 bytes**.
- Installer SHA-256: `3eabc4f38f5d4691bdd935d3cc53c6de8635106ae7a1d71c42158823ab27a763`.
- Transfer artifact: **15747128045**; outer artifact SHA-256
  `3db9bd4327f3d9eec2c2914b1648b95f2cdebbb93a44b6023f856b5fe436cf5b`.
- Inner transfer ZIP SHA-256: `0ec90bbe6fe1d7c5ddc49d9d204b789261daa8bf82fd0d7d58a8b7399afb2089`.
- Stable artifact: **15747188055**. Actual artifact expiry:
  transfer 2026-12-17T16:17:11Z; stable 2026-12-17T16:17:15Z.
- Signed manifest expiry: `2026-12-10T16:15:19.927Z`.
- Independently downloaded final transfer and checked exact six-file layout,
  both P-256 manifest/latest signatures, immutable/latest byte identity, pinned
  public-key fingerprint, signed package size/hash and installer PE metadata.
  FileVersion=0.24.87.0, ProductVersion=0.24.87, Company/Product=CELIKOM.
- Production pin SHA-256: `46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95`.
- Manifest SHA-256: `4c4bdeaa989133e161627554b9f02b549d8c6dbd3a9d527f0bba0a97bc1bc4b8`.
- All required CI on the FINAL source passed: **47148298597** general CI;
  **47148298650** Windows integration (both Windows and Linux package jobs);
  **47148298537** Windows x64; **47148298599** exact Yandex 5.129/W188.
- Candidate catalog growth regression is fixed; full W24 suite accepts the
  eighth verified build while preserving immutable historic pins.
- Automatic Yandex 5.130.1 publication already passed in **47146414400**;
  public client feed contains exact version 5.130.1.r22391770 and hashes.
- GitHub workflow state checked ACTIVE with the configured five-minute cron.
  A fresh scheduled invocation at that cadence has not independently been
  observed during this session; GitHub scheduling remains best effort. The
  end-to-end live automatic pipeline was observed on its push trigger.
- CELIKOM customer-stable stays **0.24.86 / sequence 33**. Owner acceptance and
  real audible replacement on the owner's updated Yandex remain PENDING.
- Owner checks: ordinary manual upgrade over 0.24.86; two nested accordions;
  Yandex has only statuses, no action buttons; Start and actual music on 5.130.1;
  export diagnostics. W212 real download/resume/safe-install acceptance is still
  distinct from manual installation and CI; do not mark it proven by this EXE.


Date: 2026-12-03. This supersedes the older W212-only handoff below.

## Authorized scope and current behavior

Owner requested one «Обновление» section with TWO nested accordions in the same
style. «CELIKOM» retains the complete W212 controls. «Яндекс Музыка» has ONLY
real automatic statuses/stages, no check/download/install/retry action buttons.
No human approval is required for automatically verified Yandex compatibility.
Discovery and client catalog/status checks use a five-minute cadence. GitHub
scheduled runs can be delayed; the UI must not invent an ETA or hide stale jobs.

Implementation: `docs/windows/W213-AUTOMATIC-YANDEX-UPDATES-20261203.md`.

- Source implementation: ae68ed3511cab55478aa761117e32b1fc5478a67.
- Portable Windows publication-test loader: 019d67622b85936255594549c0aa3795b8ff8db8.
- UI/native state/entitlement tests passed on the W213 implementation.
- Official newest vendor observed: 5.130.1.r22391770. Original signed package,
  native image, actual sandbox install/module identity/exact restore passed.
- Initial whole-JavaScript hash rejection was overbroad. Final gate compares
  the exact hook API with minifier binding normalization and module-import
  witnesses, then exercises the unchanged product hook against actual vendor
  method descriptors/state getter. Both official 5.129.0 and 5.130.1 pass locally.
- Real server progress is published on `windows-yandex-status`, separate from
  main. It is informational and cannot authorize native integration. Exact
  immutable vendor pins and Windows signatures remain authoritative.
- Native renderer/decoder/source mapping/queue/prefetch/Next/Seek, W210/W211 and
  backend authorization have not changed.

## Release

Owner candidate remains 0.24.87 / sequence 34, including W212 and W213. Build a
fresh signed artifact, never reuse the pre-W212 47124069170 artifact. Changing
owner-build JSON triggers an owner-only signing run; production is false.
Public CELIKOM customer-stable MUST stay 0.24.86 / sequence 33 until real owner
acceptance and protected production promotion. Automatic Yandex catalog updates
are a separate, explicitly authorized workflow, not CELIKOM installer promotion.

Append final live run/build/hash evidence here before treating delivery complete.
Owner must test both accordions, Yandex status without action buttons, Start and
actual audio on 5.130.1, plus the W212 safe install/resume checks. Do not claim
actual sound confirmed from CI alone. Never forcibly close/restart Yandex as
part of application updater installation.

## Live automatic publication — verified

- Run 47146414400 completed SUCCESS from source
  019d67622b85936255594549c0aa3795b8ff8db8, without manual approval.
- It passed all 54 gate/product regression tests, signed vendor/reference checks,
  native install/restore, real extracted hook contract/method smoke, 592 Companion
  contracts and GUI compilation, then published the exact pin automatically.
- Catalog commit: 33e3650da699c20bcc97516a777b335cbdd3253a.
- Public raw v2 client feed independently returned the exact 5.130.1.r22391770
  EXE/ASAR hashes; status branch reports `ready`. No old pin was removed.
- Yandex EXE SHA-256:
  a37c87759c18c923bf6a85876e510da4906f2fb6f5384667ec861e509ce8b5b0.
- Yandex ASAR SHA-256:
  5d8d31ef89d05be0b3c05eb48c435c867db517a47988448b1632527882e3dade.
- Existing 0.24.86 clients can receive this catalog too (their old refresh
  interval remains up to 15 minutes). New 0.24.87 clients check every 5 minutes.
- Verified W213 source CI: Windows integration 47145996633, Windows x64
  47145996699, W188 47145997128; all SUCCESS. General CI / Windows integration
  on test-loader follow-up: 47146414233 / 47146414471; both SUCCESS.
- CELIKOM public stable verified unchanged at 0.24.86 / sequence 33.
- A cosmetic status refinement says «Модуль установлен», not a claim of live
  audio connection based solely on installed native files.
- The release-preparation commit reserializes the unchanged owner identity
  0.24.87/34 to request a NEW push-triggered owner-only signing build. It does
  not reuse or publish the old artifact. Final artifact provenance follows.

## Final catalog growth regression check

The owner build request on 8848da4452a11e9bd73780e5a6ac387c71238660 exposed an old
W24 test requiring exactly seven catalog entries. Automatic publication correctly
added the eighth entry; the product parser accepts it, but that test rejected it.
The final test fix accepts the bounded append-only catalog while retaining exact
immutable historic pin assertions. Candidate runs now exercise the proposed feed
through the ENTIRE parser test suite before publication, not just the final real
vendor sandbox. No runtime/native/audio behavior changes. A new owner-build
request uses the same planned 0.24.87/34 identity to include this final checkpoint.
Do not deliver the intermediate 47147482357 artifact; deliver the fresh final run.

---

# CELIKOM Windows — CURRENT HANDOFF W212
**Дата:** 03.12.2026  
**Текущая задача:** довести пользовательский раздел обновлений CELIKOM Windows до проверенного owner-build и реального теста. Не начинать исследование с нуля.

## Текущая точка
- Repo: `manufact-test/nomusic`.
- Branch: `main`.
- Code HEAD перед этим документационным коммитом: `7c8751f361eb27c3a1ab035596e9038e8fb5842a`.
- Public customer-stable: **0.24.86 / sequence 33** — не менять и не публиковать новую версию без owner acceptance и protected approval.
- Planned owner candidate: **0.24.87 / sequence 34**. Все version surfaces сейчас согласованы с этим значением.
- Ранее подписанный owner candidate 0.24.87/34 (Actions 47124069170, artifact 15730803713) собран с более старого commit `eb36c9deb773e354617b43f0dde501304f8a70ef`. **Для W212 он устарел: не устанавливать и не переиспользовать как доказательство новой реализации.** Нужен свежий signed owner artifact с актуального main после CI.
- W211 остаётся частью baseline: transient read-only entitlement preview timeout не выключает уже активный bridge при той же валидной сессии. Не откатывать.

## Что уже реализовано и проверено по исходникам

### UI и ручное управление
- В compact popup есть раскрываемая секция «Обновление»: `CompactPopup.cs` вызывает `BuildCompactUpdateSection()` и `LayoutCompactUpdate()`.
- Секция показывает состояние, целевую версию, кнопку проверки/повтора/установки и прогресс в МБ и процентах.
- Фоновый scheduler запускает первую проверку после задержки, дальнейшая периодичность — 30 минут. Фоновая проверка только проверяет и загружает; она не должна запускать установщик.
- Ручное действие подключено к состояниям UI. Исправлен важный переход: `InstallWaitingForBridgeIdle` теперь действительно вызывает попытку установки, а не запускает новую проверку. `InstallUnavailable` тоже остаётся повторяемым безопасным состоянием.

### Возобновление загрузки
- `StableUpdatePackageStager.DownloadUntrustedAsync` сохраняет неполный пакет как частичный файл, связанный с конкретным подписанным релизом.
- Следующая попытка отправляет точный HTTP Range с позиции уже сохранённых байтов.
- Проверяются Content-Range, размер и итоговый SHA-256; до полной проверки файл не исполняется.
- Прогресс включает уже имеющиеся байты, а при продолжении пишется `STABLE_UPDATE_DOWNLOAD_RESUMED`.
- Закрытие CELIKOM отменяет активную задачу; частичный файл сохраняется для следующего запуска.

### Безопасная установка
- Если процесс Яндекс Музыки работает — установка блокируется с понятным сообщением. Нельзя принудительно закрывать Яндекс.
- Одного факта, что bridge настроен Enabled, недостаточно, чтобы навсегда блокировать установку после закрытия Яндекса. Установка ждёт только пока Яндекс реально работает или пока остаётся свежий native heartbeat.
- Playback state считается известным, когда Яндекс закрыт и состояние native integration определено.
- Когда bridge ещё не перешёл в безопасное idle-состояние, UI показывает `InstallWaitingForBridgeIdle`; кнопка позволяет повторить проверку позже. Пользователю не должно требоваться нажимать Stop только ради обновления.
- Coordinator повторно проверяет безопасную точку непосредственно перед запуском. Подписанный manifest, package hash, trust pin и transaction journal проверяются до запуска installer.
- Inno запуск получает `/NOCLOSEAPPLICATIONS`, `/NORESTART`; Яндекс не закрывается и не перезапускается установщиком. CELIKOM завершает работу только после подтверждённого запуска установки, чтобы освободить собственные файлы.
- Обычное закрытие окна по X по-прежнему прячет приложение в tray; фактический выход для установки вызывается отдельным owner-exit path.

### Кодовые коммиты W212
1. `36a20c6e18482a127639461aa4f7a4d013b15a03` — безопасное ожидание idle bridge, политика контекста установки, диагностика resume и тесты.
2. `73034764766c99867ca5f8db21c160409ad18999` — корректный action/caption для состояния ожидания idle; тест на повторный install action.
3. `7c8751f361eb27c3a1ab035596e9038e8fb5842a` — PlaybackStateKnown выводится из закрытого Яндекса и известного native state; тесты политики.

Основные файлы:
- `windows-companion/w15/Celikom.Companion/MainWindow.StableUpdate.cs`
- `windows-companion/w15/Celikom.Companion/MainWindow.StableUpdateUi.cs`
- `windows-companion/w15/Celikom.Companion/StableUpdateUiPresentation.cs`
- `windows-companion/w15/Celikom.Companion/StableUpdateInstallContextPolicy.cs`
- `windows-companion/w15/Celikom.Companion/StableUpdatePackageStager.cs`
- `windows-companion/w15/Celikom.Companion.Tests/Program.cs`
- `windows-companion/w15/Celikom.Companion/CompactPopup.cs`

## CI — результаты на проверенном code HEAD
На code HEAD `7c8751f361eb27c3a1ab035596e9038e8fb5842a` все четыре обязательных workflow завершились success:
- Actions 47134849533 — общий CI: success.
- Actions 47134849481 — Windows integration: success; Linux extension/server package job success; `W15_NATIVE_CONTRACT_PASS 580`; W174/W175/W178/W188 regression output — 185 pass, 0 fail.
- Actions 47134849484 — Windows x64 cross-compile: success; Companion и UpdateSupervisor собраны с `-warnaserror`, 0 warnings / 0 errors.
- Actions 47134849482 — W188 exact Yandex 5.129.0 candidate: success; native image and byte-exact restore passed.

Предыдущий единичный failure Actions 47134700665 на commit `7303476...` был несвязанным W186 timing outlier: 102.45 ms при пороге <85 ms, 157/158 тестов прошли. На более новом code HEAD `7c8751f...` все обязательные workflow прошли. Не менять W186/audio code по этому единичному сбою.

После CI создан документационный commit `6fd137f2177563610dd34446029418506cc45d95`; он не менял код. Текущий main HEAD — этот docs commit, проверенный code HEAD остаётся его родителем `7c8751f...`.

## Что делать дальше — строго по порядку
1. Подтвердить актуальный HEAD `main` после документационного коммита и открыть последние Actions runs. Дождаться terminal status для CI, Windows integration, x64 cross-compile и W188.
2. Если есть failure — прочитать конкретный failed step и его log. Отделить W212 от несвязанных timing/runner failures. Не объявлять тест успешным, пока он реально не завершён.
3. Убедиться, что Windows Companion contract suite содержит и проходит W212 tests:
   - interrupted package leaves only bounded partial file;
   - next request uses exact HTTP Range;
   - completed bytes and SHA-256 verify;
   - progress reaches 100%;
   - UI check/retry/install actions and duplicate-action lock;
   - Yandex-running and fresh-heartbeat states block install;
   - closed Yandex + known native state permits safe install without manual Stop.
4. Release workflow уже просмотрен: owner-build `prepare` валидирует формат version/sequence и согласованность version surfaces; он не запрещает повторный owner-only build sequence 34 только потому, что раньше был подписан неопубликованный candidate. Public promotion — отдельный protected path. Поэтому сохраняем **0.24.87/34**, не повышаем версию без причины.
5. Запустить `workflow_dispatch` из `main`: version `0.24.87`, sequence `34`, пустой `reuse_owner_run_id`, `publish_to_production=false`. Это должен быть новый P-256 owner-only build с текущего source commit, не reuse старого artifact. Проверить SHA-256, manifest/latest signatures, package hash, PE identity и source commit. Не публиковать customer stable.
6. После проверки артефакта дать владельцу installer для реального теста поверх 0.24.86:
   - начать воспроизведение в Яндекс Музыке;
   - убедиться, что фоновая проверка/загрузка и прогресс не прерывают музыку;
   - закрыть Яндекс обычным способом;
   - дождаться исчезновения активного native heartbeat;
   - установить через секцию «Обновление», не нажимая Stop специально и не допуская принудительного закрытия Яндекса;
   - отдельно проверить прерывание загрузки закрытием CELIKOM и её продолжение после следующего запуска;
   - после установки проверить версию, `APP_LAUNCH_POST_UPDATE`, `SUPERVISOR_TARGET_HEALTHY` и экспортировать диагностику.
7. Только после реального owner acceptance и protected approval рассматривать продвижение в public stable. До этого public stable остаётся 0.24.86/33.

## Жёсткие ограничения
- Не менять audio renderer, decoder, native source mapping, queue, prefetch, Next/Seek, W210/W211 entitlement recovery или backend authorization в рамках W212.
- Не закрывать и не перезапускать Яндекс принудительно.
- Не запускать installer при неизвестном playback/native state.
- Не удалять частичный download до штатной проверки его принадлежности релизу и размера.
- Не переиспользовать старые Actions artifacts для нового source commit.
- Не менять `.github/release/windows-customer-stable.json` вручную и не публиковать production feed без согласования.

**Главная задача следующего чата:** продолжить с проверки CI на актуальном main, затем выпустить свежий signed owner build и проверить W212 на реальном ПК. Не начинать заново обсуждение архитектуры updater.

---

## Предыдущая передача W211 — исторический контекст (не текущая задача)

**Исправление W211 уже реализовано и влито в main. Не повторяй исследование с нуля и не переписывай аудиоподмену.**

## Текущая точка

- Repo: manufact-test/nomusic.
- Branch: main.
- W211 implementation commit: 604bdfb3cdae84989cb5363ada0ec0a690df5c83 (PR #155).
- Public customer-stable до проверки владельцем: 0.24.86 / seq33.
- Version surfaces подготовлены: 0.24.87 / seq34.
- P-256 owner build completed successfully: Actions run 47124069170; artifact 15730803713.
- Installer: 85,173,983 bytes; SHA-256 `684095c58425923484fdf2a8a8ef03cf29a421996e605c0621244c9daaf49d79`.
- Manifest signature and latest.json signature verified; package hash matches manifest. Public promotion was skipped.
- W210 сохранён; renderer, decoder, queue, prefetch, Next, server authorization и updater не менялись.

## Что исправлено

Временный сбой read-only entitlement preview больше не вызывает STOP_DISABLED для уже включённого bridge, если сессия та же и native module активен/совпадает с приложением. Удерживается текущий source, выполняются ограниченные повторные проверки. После свежего успешного entitlement hold снимается, если bridge не выключался. При реальном повторном включении сохраняется generation-gated heartbeat handshake.

HTTP 408 классифицируется как временный timeout. 401/403, allowed=false, expiry, logout, ручной Stop, смена сессии и invalid native module остаются fail-closed. Серверный Resolve и каждый аудио HEAD/Range по-прежнему проверяют доступ.

## Проверки — все зелёные

- W15 Companion entitlement/login/native state: W15_NATIVE_CONTRACT_PASS 575.
- GUI и Update Supervisor: compile with warnings as errors.
- W174/W175/W178/W188, W225, W114, W110, W117, W128, W108: success.
- Windows integration CI и repository verify: success.
- Linux extension/server package build: success.
- Historical OTA 0.24.62, 0.24.63, 0.24.64, 0.24.71: success.

## Следующая работа

1. Подтвердить актуальный main HEAD и все version surfaces: 0.24.87 / 34.
2. Установить owner installer 0.24.87 на ПК владельца поверх 0.24.86.
3. Проверить обычное воспроизведение и один VPN switch во время уже играющего трека; не добавлять Next/Seek в этот тест.
4. Экспортировать диагностику после проверки. Ожидаем: временный preview timeout может дать ACTIVE_ENTITLEMENT_NETWORK_RECHECK_PENDING, но не STOP_DISABLED/ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED; bridge и текущий source сохраняются.
5. Не публиковать customer stable до фактической проверки звука владельцем и protected approval. Public promotion jobs уже были skipped; не запускать publish_to_production.
6. После owner acceptance отдельно проверить полный OTA цикл 0.24.86 → 0.24.87: update check, background download, safe-point install и Supervisor target health.

**Не менять автоматически:** customer-stable JSON, sequence 33 history, server entitlement policy, renderer/audio pipeline, updater UX. Не возвращать automatic rollback из-за VPN/bridge/network.

Полная диагностика, исходная таблица работ и технические детали: [W211 handoff](W211-0.24.86-TRANSIENT-ENTITLEMENT-POLL-KEEP-ACTIVE-20261203.md).

---

## Historical checkpoint W210 — 0.24.86 (already promoted to public stable)

W210 commit a7bc6c570b70266d336121a54ef885d0341625bf added a narrow cancellation of a waiting deferred candidate after a natural SOURCE_MAPPED event for the exact current track. 0.24.86/seq33 was subsequently owner-approved and promoted to customer-stable in commit 7b705f7176d45c70b139eaf248617cd26875076d (Actions 46973040152). It is the current baseline, not a candidate. The separate long-manual-Pause/Play after route changes remains outside W211 and must not be changed without new evidence.

# 2026-12-02 — 0.24.85 exact 0.24.77 recovery control

Owner rejected 0.24.84: slow startup and wrong-song playback reported. Do not build on W209. Commit `a0c490a604324832e30be2fcd2a36dbfc5d3f7c1` restores exact 0.24.77 (`5252e315fb4965474b1f648bfa19bbdc505dd376`) Windows companion tree except three version metadata files. Release 0.24.85 sequence 32; signed owner run 46964468840. No playback fixes, including long-pause recovery, until owner confirms baseline on real audio. Protected publication must reuse exact signed owner artifacts. No claim that W209 caused all reported symptoms.

## W209 checkpoint — 0.24.84 candidate (02.12.2026)

Runtime baseline 5252e315 (0.24.77) restored; only renderer-entry-w188.mjs differs in runtime. Code commit da1858d569d155eba6503d841da5116063a45c7b restores baseline tests and adds one regression for a confirmed expired GET on the same mapped track after an observed >=60s PAUSED interval and PLAYING transition during VPN recovery. The existing bounded W76 path receives the retained denial only when enabled and route ready. No Play/Seek, no Next change, no initial source change. Numeric diagnostic enum SOURCE_EXPIRED_NATIVE_403 now passes renderer validation. The observed PAUSED/PLAYING transition is not proof of manual intent; actual owner incident root cause and audible recovery remain unconfirmed. This is a narrow candidate for that specific failure, not a proven general cure. Version/seq commit 0d18065d25a1ebea2139df185f469fefec85257e sets 0.24.84/31 and requests owner build by push; customer stable remains 0.24.83/30. No CI success, signed artifact or promotion approval verified yet. Do not promote until integration tests pass. Do not reintroduce W202–W208 broad player changes. 

## Обязательное уточнение владельца — 02.12.2026 (приоритет над всем текстом ниже)

Единственный исправляемый сценарий: нормальное воспроизведение → **ручная Pause** → длительное отсутствие, сворачивание, возможно несколько переключений VPN → **ручная Play того же трека** → зависание, плохое возобновление или потеря подмены. VPN + Next — отдельный известный недостаток, сознательно оставленный в 0.24.77; не исправлять его. Холодный старт, обычный Next, prefetch и воспроизведение без длительной ручной паузы не менять.

Шесть runtime-файлов восстановлены побайтно к 5252e315 в aca771a520757bba5efedd1ae4cf9f4786eda8b5. Ошибочная попытка f3ae0fb6 по VPN+Next полностью отменена коммитом e7322961015b5dad72f82973d6f31b5a335fcf3f. Причина сбоя после ручной Play пока не доказана. Не подавлять настоящий 403 только потому, что когда-то уже был reload. Сначала связать диагностику с ручной Pause/Play и точным текущим источником, затем воспроизвести на эталоне и внести одну доказанную правку. Не публиковать непроверенную сборку. План 0.24.84/seq31 сохраняется.

# CELIKOM Windows — NEXT CHAT HANDOFF (W209 — 0.24.77 эталон, ОДИН VPN/долгий простой fix)

**НОВОЕ И ОБЯЗАТЕЛЬНОЕ РЕШЕНИЕ ВЛАДЕЛЬЦА от 02.12.2026:** НЕ продолжать исправлять 0.24.83 и НЕ накладывать сверху W202–W208. Вернуться к исходному **CELIKOM Windows 0.24.77**, где музыка/Next/подмена/UI работали нормально, и исправить **только редкий сбой** при длительном прослушивании/отсутствии пользователя, переподключении VPN/сети или одновременном VPN+Next: пауза/зависание/лаг/потеря правильной подмены. Не выдавать гипотезу (403, route, fast pause) за доказанную причину.

**Прочитать первым:** [`W209-RETURN-02477-BASELINE-SINGLE-VPN-IDLE-RECOVERY-20261202.md`](W209-RETURN-02477-BASELINE-SINGLE-VPN-IDLE-RECOVERY-20261202.md). Там полный точный source/артефакты, diff Windows-runtime, ограничение объёма, тесты и порядок выпуска. Этот приоритет переопределяет устаревшие указания ниже продолжать 83 или сохранять поздние исправления W202–W208.

- **Единственный runtime baseline:** `5252e315fb4965474b1f648bfa19bbdc505dd376` (0.24.77 / seq24, verified from GitHub source). P-256 owner build [46510951675](https://github.com/manufact-test/nomusic/actions/runs/46510951675) SUCCESS. Подписанный stable artifact `15422877765` жив до 14.12.2026.
- **На момент handoff:** main HEAD до документации `3bd98220b42d715c3c9a84d3b837c8dac8342981`; фактический customer-stable **0.24.83 / seq30**. После этого handoff появились docs-only commits. Перепроверить текущий HEAD.
- **Не переписывать весь репозиторий и не force-push.** Различающиеся после 77 Windows runtime ровно в шести файлах — `w22/native-resource-adapter.mjs`, `w23/host.cjs`, `w23/live-media-provider-hook.mjs`, `w23/renderer-entry-w188.mjs`, `w23/transient-source-recovery.mjs`, `w60/current-source-refresh.mjs`. Восстановить содержимое runtime **из точного 77** выборочно, затем одна доказанная узкая правка. Не импортировать audio/player post-77 код; не затрагивать Android/сервер/расширение.
- **Всё непосредственно в `main`** без PR и тестовых веток, как требует владелец. Следующий релиз обязан быть выше публичного sequence (ожидаемо **0.24.84 / seq31**, не 0.24.77/seq24), собран и подписан штатным P-256 pipeline, опубликован штатным защищённым stable OTA после правильного GitHub approval. Никаких ручных EXE, старых Actions run, обхода подписи/sequence.
- Не давать Yandex команды Play/Pause/Seek без проверенного основания, не менять настоящую ручную Pause, трек/очередь/позицию; не ломать хороший VPN/Next, первое подключение, статус и трей. Все аудиорегрессии = только owner-PC acceptance, CI недостаточно.
- **ТЕКУЩАЯ РАБОТА ЭТОГО ЧАТА:** лишь фиксация handoff. Код, конфигурации версий и production stable не меняются.

---

## Архив ниже — W208 и предыдущие версии, НЕ инструкция продолжать их

# CELIKOM Windows — NEXT CHAT HANDOFF (W208)

Continue the existing Windows work in `manufact-test/nomusic`, branch `main`. Do not restart the investigation or revert W206/W205/W203/W202.

## W208 public OTA promotion — protected approval pending

- The exact signed owner artifact was submitted to the existing main-branch stable-release workflow via protected dispatch. Dispatch trigger commit: `7f32afb5cf2ead8d2c0be982a6f1dc3c542e030b`.
- Stable release workflow: [run 46930400169](https://github.com/manufact-test/nomusic/actions/runs/46930400169).
- Its `prepare` job succeeded: source ancestry validated, exact prior owner transfer and release artifacts downloaded, byte identity/signature/hash re-verification passed, and the same artifacts were re-uploaded. No rebuild or re-sign occurred.
- Floki production stage is queued at the `windows-stable-production` protected environment. This is the normal approval gate; no public promotion has occurred yet.
- `verify_customer_stable` must complete successfully and confirm exact HTTPS bytes before calling 0.24.83 publicly live. Current customer-stable record remains 0.24.82 / seq29.
- Once the protected deployment is approved, test the update through the existing CELIKOM updater on the owner's PC. Do not use the standalone installer.

## Current task — W208: cold-start MediaProvider attachment

Owner has tested **0.24.82.0 / sequence 29** and reports the first Yandex song still takes several seconds after a full CELIKOM exit/relaunch. Stop → Start and subsequent tracks are normal. This is a confirmed user-visible regression; do not claim W207 fixed it.

### Root cause found in the 0.24.82 W55 diagnostic

W205 tied live MediaProvider discovery to W60's status-gated `currentPlayerInstance()`. W60 selects current identity only when the VE has a playable status. On the first cold launch, the player remains in Yandex Loading while the MediaProvider is already needed.

The 0.24.82 trace:
- 16:17:42.106 — W60 observer ready.
- 16:17:42.193 — Yandex player engine starts.
- 16:17:42.249 — native state received.
- 16:17:42.858 — renderer still reports OFF because provider hook is not attached.
- 16:17:49.931–49.932 — first VE is finally selected; MediaProvider is found and hook attaches.
- 16:17:53.309 — first resolve request; grant delivered at 16:17:53.611.
- 16:17:54.542 — first source mapping.

The key delay is before provider attachment (~7.7s after engine start), not in PHP. W207's 500ms settle guard could not fix this earlier attachment gap.

### W208 fix committed to main

Code commits:
- `00b22678176222e404ebe8ffcb769a84ef7d0a6b` — W60 captures a first VE provider-discovery candidate during Loading.
- `58fbbcf485683759d8074887856fabedaa63668e` — names the callback `getProviderPlayer` to make its provider-only role explicit.
- `edfc86bbe2e8977f012e0c46e016f7de3d5cd4df` — renderer uses the candidate to attach the shared provider prototype early.

The candidate is used only to discover the shared file-info provider prototype. W60's status-gated current player, track identity and reload eligibility remain authoritative. When a playable VE exists, provider discovery prefers it. Do not revert to last-getter-wins identity or remove the Loading/secondary-player safeguards.

Regression tests:
- `7f5cf000993d22409a41c7bb183997669b3c5293` — W60 candidate remains separate from current identity.
- `ad59042bf0114906f716714c7807bc1abdf51c46` — provider hook attaches from a Loading candidate, including secondary-first observation.
- `2918b35b42750bec85609e97ce5378afd4580757` — bundled renderer verifies first-track mapping during Loading and exact secondary prefetch without identity takeover.

**CI on code/test checkpoint `2918b35b42750bec85609e97ce5378afd4580757`:**
- Windows integration [46927548743](https://github.com/manufact-test/nomusic/actions/runs/46927548743) — SUCCESS; focused suite 206/206 and broader suite 528/528 passed, including all W208 tests.
- Exact Yandex 5.129/W188 [46927549025](https://github.com/manufact-test/nomusic/actions/runs/46927549025) — SUCCESS.
- General CI [46927549072](https://github.com/manufact-test/nomusic/actions/runs/46927549072) — SUCCESS.
- Windows x64 cross-compile [46927548821](https://github.com/manufact-test/nomusic/actions/runs/46927548821) — SUCCESS.

### Signed owner candidate ready — 0.24.83 / seq30 (not public)

- Main source/version commit: `f26195328a8ecc82184ac6e6369cbd42e3eb3d4f`. Owner-build JSON, GUI, Supervisor AssemblyVersion/FileVersion, Inno installer and signed workflow defaults all match 0.24.83 / sequence 30.
- Owner-only P-256 build [run 46928539682](https://github.com/manufact-test/nomusic/actions/runs/46928539682) — **SUCCESS**. Exact source commit: `f26195328a8ecc82184ac6e6369cbd42e3eb3d4f`.
- Standalone installer SHA-256: `5ea267607052129d32ac4c94773a5a4eb0613da5bceb6717010f6179b1cfc17a`.
- Owner package ZIP SHA-256: `f0bfe50e7dcc459d114744eb9899cfb54ed16ab7903541ae5667482aed2ffec5`.
- P-256 public-key fingerprint: `46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95`. Manifest signature independently verified; installer SHA-256 matches the signed manifest.
- Manifest expires `2026-12-09T16:47:00.664Z`. GitHub stable artifact `15634030522` and transfer artifact `15633985561` expire `2026-12-16T16:49:01Z` and `2026-12-16T16:48:57Z`.
- Version-commit checks: Windows integration [46928540930](https://github.com/manufact-test/nomusic/actions/runs/46928540930), exact Yandex 5.129 [46928539685](https://github.com/manufact-test/nomusic/actions/runs/46928539685), general verification [46928540651](https://github.com/manufact-test/nomusic/actions/runs/46928540651), Windows x64 cross-compile [46928539863](https://github.com/manufact-test/nomusic/actions/runs/46928539863), inspect [46928540171](https://github.com/manufact-test/nomusic/actions/runs/46928540171), and Linux extension/server build [46928540930](https://github.com/manufact-test/nomusic/actions/runs/46928540930) — all **SUCCESS**.
- `publish_floki`, `publish`, and `verify_customer_stable` were **SKIPPED**. Public customer-stable remains **0.24.82 / sequence 29**; 0.24.83 has not been published to users.
- The owner test installer is ready. This is an owner-only standalone installer, not a public OTA release. Do not promote it to customer-stable until the owner accepts the cold-start test.

Owner acceptance:
1. Fully exit CELIKOM (not minimize to tray), reopen, press Start and play the first Yandex song.
2. Repeat across three cold launches; first-song replacement must not have the previous multi-second delay.
3. Test Next once.
4. If any launch still lags, collect W55 immediately after that cold launch.

Preserve W206/W205/W203/W202, W77 prefetch, W227 route source-hold, no forced Play/Pause/Seek, no queue mutation, no player restart, and the 500ms host sampling cadence. No PHP/backend change is indicated.

## Historical task — W207: initial source settle guard (superseded by W208)

Owner's latest diagnostic is W55 from **0.24.81.0**, NativeModuleVersion **0.24.32**, native module matches app, bridge enabled/signed in, rollback healthy, previous 0.24.80 seq27 -> target 0.24.81 seq28, rollback attempts 0. An earlier diagnostic from 0.24.80 shows the preceding baseline.

The owner reports a repeatable delay only on the first Yandex song after fully exiting/reopening CELIKOM and pressing Start. Subsequent tracks are normal.

### Evidence and diagnosis

In the 0.24.81 diagnostic:
- 15:06:10.505Z Start button handler ran.
- 15:06:11.894Z bridge enabled.
- 15:06:20.254–20.257Z live Yandex player and MediaProvider were found; resource hook attached; diagnostic says `NATIVE_LATE_ATTACH_WAITING_FOR_FILEINFO`.
- 15:06:23.312Z first native state received.
- 15:06:24.235Z first `RESOLVE_REQUEST`; grant delivered at 15:06:24.353Z.
- 15:06:24.844Z old `NATIVE_INITIAL_SOURCE_REVALIDATE` then source reload/mapping completed. This is roughly 4.6s after provider attach and aligns with the old 3.5s initial settle guard plus host sampling.
- The visible resolve->grant path after request is about 118ms. No evidence that the PHP resolver is creating the multi-second wait. The wait happens before/around the first renderer source check.

The host main process (`windows-companion/w23/host.cjs`) already samples playback state every 500ms. Do not change its cadence without new evidence. PHP backend files `ResolveService.php` and `AudioController.php` were inspected; no backend defect is indicated by these diagnostics. Do not add speculative backend changes.

### W207 code already committed to main

Code/test commit: `cc1a3fe634275bbe263e4a1964cbf17c18711d52`. Verify live `main` HEAD before continuing; subsequent commits are documentation-only.

Files:
- `windows-companion/w23/renderer-entry-w188.mjs`
- `windows-companion/w23/initial-current-source.test.mjs`

Changes:
- Initial late-attach settle window reduced from 3500ms to 500ms.
- Initial check is bound to the exact track ID captured at attach and its state-transition generation; if Next changes the current track during the settle window, the startup check is cancelled rather than retargeted.
- It yields if the same track already has a mapped source, deferred recovery or W76 recovery pending; deferred promotion also cancels the startup check. This prevents competing reload paths.
- No queue manipulation, forced Play, autoplay, or player restart was added.

Two W207 regression tests passed in Windows integration run 46913719762 attempt 1:
1. exact approved initial track revalidates within one host sample window;
2. initial check does not retarget a Next song during settle.
The full source/VPN/403/audio regression step passed (203 tests, 0 failures). The run's later unrelated W110 named-pipe watchdog simulation failed with `System.IO.IOException: The pipe is being closed`. Failed-job rerun attempt 2 completed successfully: Windows integration run [46913719762](https://github.com/manufact-test/nomusic/actions/runs/46913719762) — SUCCESS. The first attempt's W110 named-pipe failure was transient.

Other checks for HEAD `cc1a3fe...`:
- General CI [46913719389](https://github.com/manufact-test/nomusic/actions/runs/46913719389) — SUCCESS.
- Exact Yandex 5.129/W188 [46913719250](https://github.com/manufact-test/nomusic/actions/runs/46913719250) — SUCCESS.
- Isolated Windows x64 cross-build [46913719096](https://github.com/manufact-test/nomusic/actions/runs/46913719096) — SUCCESS.

### Release state and next actions

Canonical customer-stable remains **0.24.81 / sequence 28**, SHA-256 `576146c442a7331598e2bef6d74bbf2c2873f5df515e1e5fc3272d17b8892d4d`, `owner_accepted=true`. The owner-build identity is now **0.24.82 / sequence 29**.

**Signed owner candidate is ready; owner-PC testing is next.**
- Owner-only P-256 build: [workflow run 46917547793](https://github.com/manufact-test/nomusic/actions/runs/46917547793) — SUCCESS.
- Source/version commit: `4d5909feab2868da8dccc36914ea012c6cb8e024`.
- Standalone installer SHA-256: `367387cf956905c03abd629ec57025dfb27429cd18e469cfb885b2be7641e722`.
- P-256 public-key fingerprint: `46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95`; exact latest/version manifests and signatures match, and independent signature verification returned `Verified OK`.
- Manifest expires `2026-12-09T15:41:16.953Z`.
- GitHub artifacts: stable `15625317570` and transfer `15625029641`; stable artifact expires `2026-12-16T15:43:19Z`; transfer artifact expires `2026-12-16T15:43:15Z` (14-day retention).
- The `prepare` signing/build job succeeded. Floki promotion, Hostinger publication and customer-stable verification jobs were **SKIPPED**. The customer-stable record was not changed.
- Deliver the exact standalone EXE extracted from the stable artifact; do not rebuild or substitute it.

Owner acceptance after installing/testing this candidate:
1. Fully exit CELIKOM (not just minimize to tray), reopen it and press Start.
2. Start the first Yandex song; note time from Start/first playback to CELIKOM source mapping and whether the song is replaced without the multi-second wait.
3. Repeat across three cold CELIKOM launches.
4. Test Next once after startup to ensure no regression.
5. If still delayed, collect fresh diagnostics immediately after one cold launch.

Preserve W206 and all earlier safeguards. Mapping alone is not audible proof: the diagnostics explicitly say replacement audible proof is unavailable.
## PREVIOUS TASK — W206 (superseded by W207)

**Confirmed regression: a transient prefetch failure remained in the deferred queue after the same track had later mapped successfully.** When that track became current, CELIKOM performed a redundant W76 `QUALITY_CHANGE` reload, producing `PLAYER_ENGINE_FAST_PAUSE`. The same sequence appears after VPN and on the first song after startup.

- Fix: on exact-track `SOURCE_ACTIVE_REPLACEMENT` or `SOURCE_ORIGINAL`, cancel that track's stale deferred candidate and any W76 recovery that has not entered its reload phase.
- This is not a new strict VPN gate. W77 prefetch behavior, W227 source-hold, W202 per-track async isolation and the 0.24.77 baseline remain.
- Code/test commit: `0e68d8708dffbb3b16d32b6dccfc7828b57651cb`.
- Regression test `W205 successful later batch prefetch cancels stale deferred recovery before Next` passed.
- General CI [46903011144](https://github.com/manufact-test/nomusic/actions/runs/46903011144), Windows integration [46903011225](https://github.com/manufact-test/nomusic/actions/runs/46903011225), exact Yandex 5.129/W188 [46903011086](https://github.com/manufact-test/nomusic/actions/runs/46903011086), and Windows x64 [46903011077](https://github.com/manufact-test/nomusic/actions/runs/46903011077) — all SUCCESS.
- Candidate: **0.24.81 / sequence 28**. Public stable: **0.24.80 / sequence 27**, SHA-256 `305bc0463d31be08195be0450b9344a53b1fb9cc7af3b00ec303e5abb0b6205d`.
- Owner diagnostic showed the redundant reload pattern, but did not prove the exact audible decoder track. Do not claim wrong-song playback fixed until the owner confirms actual sound after OTA.
- Signed owner candidate is ready: [run 46903011496](https://github.com/manufact-test/nomusic/actions/runs/46903011496), source `c4d04f25f4e5a1ddb030aaecc612cd5799be29c4`, installer SHA-256 `576146c442a7331598e2bef6d74bbf2c2873f5df515e1e5fc3272d17b8892d4d`, transfer ZIP SHA-256 `3855c1bb53e1b3ca690939adf46c0bad371ed3297bb0f7e442d3c0c5ff5d7e0f`. For public OTA, reuse this exact artifact through the protected Floki release workflow; no manual install or forced close.

## HISTORICAL RELEASE — CELIKOM Windows 0.24.80.0 / P-256 sequence 27

- Customer-stable record: **0.24.80 / sequence 27**, SHA-256 `305bc0463d31be08195be0450b9344a53b1fb9cc7af3b00ec303e5abb0b6205d`, `owner_accepted=true`.
- Protected release workflow [run 46893505673](https://github.com/manufact-test/nomusic/actions/runs/46893505673) — SUCCESS; public customer stable OTA verification passed.
- 0.24.80 includes W205's restoration of the 0.24.77 player-selection behavior and permissive exact-track prefetch.

## HISTORICAL INCIDENT — W205 / 0.24.80

W205 restored the 0.24.77 player-selection semantics and unified current VE identity between W60 and the live media-provider hook. It is the baseline for W206, not the current release task. Full record: [W205](W205-0.24.80-RESTORE-077-PLAYER-IDENTITY-AND-PREFETCH-20261202.md).

## HISTORICAL INCIDENT — W204 (superseded by W205)

W204 correctly recorded the wrong-audible-track report and the W203 multi-instance suspicion. Its instruction not to blindly revert W203 remains valid: W205 keeps the useful Loading ID read but prevents Loading/secondary VE instances from replacing the selected player. See [W204](W204-0.24.79-AUDIO-TRACK-IDENTITY-DIVERGENCE-20261202.md) for the original diagnostic and evidence limitations.


**0.24.78 OTA installed successfully, but owner reports music replacement is broken. Do not treat 0.24.78 as playback-accepted.**

- Owner diagnostic: `Вставленный текст(20261202-113932).txt`, 11:39:27 UTC.
- The diagnostic shows NativeIntegration ACTIVE and mapping events, but no decoder URL match or audible replacement proof. It also records `TRACK_CHANGED` without an ID at 11:39:19.741Z.
- Root cause found: W202 passed the status-limited W60 `currentTrackId()` into the strict W22 adapter gate. During transient Yandex loading, the ID becomes empty and the adapter treats that as no current entity, rejecting current-track substitution.
- W203 fix is committed to `main`: read exact queue entity ID independently of playback status; keep playback/reload eligibility status-limited.
- Verification: final W98 Windows integration CI **SUCCESS** (run `46875169187`), general CI **SUCCESS** (run `46875169188`), W188 exact Yandex 5.129.0 compatibility **SUCCESS** (run `46874389201`), isolated Windows x64 cross-build **SUCCESS** (run `46874389419`). Both W203 regressions passed in the final W98 run.
- Signed owner candidate **0.24.79 / seq26** is ready: run `46875169169`, source commit `46ebf3f52b67f50cab24158fdcca29f014650f93`, package SHA-256 `d9645c5b92cf5d0a35bbe9c20f0f9bf3f8daad27761c14e5471a696a88011ec2`.
- Source commits: `f2e267252fe04ebdf84621884755f771367bbb9c`, `b0dbc5b9c54e88add9bfb7e3e48033035b2a2265`; regression tests: `709ade163c808405ecddfd6210117b222f60423f`, `202c5c265f9a0bde8194bb75f3f4088cf7dc839a`.
- W203 specification and acceptance gate: [W203](W203-0.24.79-TRANSIENT-CURRENT-IDENTITY-20261202.md). CI/test results must be recorded before version bump and release.
- Publication is complete: [workflow run #59](https://github.com/manufact-test/nomusic/actions/runs/46876004077) — SUCCESS. The exact owner artifact from run `46875169169` was promoted; public P-256/manifest/EXE SHA verification passed. Canonical stable record is now 0.24.79 / seq26.
- Superseded by W204: owner-PC installation of 0.24.79 is confirmed, but Pause → Play produces a different audible track. Do not ask the owner to reinstall manually or retest 0.24.78.

## Historical release handoff — 0.24.78 / W202 (superseded by W203 and W204)

**Historical state:** CELIKOM Windows 0.24.78.0 / P-256 sequence 25 was publicly promoted and HTTPS-verified, but playback acceptance failed. W203 superseded this release; W204 is the current playback incident.

- Signed owner build: [run 46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820) — SUCCESS; exact signed bytes reused, not rebuilt.
- Protected stable promotion: [workflow run #56](https://github.com/manufact-test/nomusic/actions/runs/46870919073) — SUCCESS.
- Floki stage persisted the exact approved signed transfer and recorded owner-approved version 0.24.78 / seq25.
- Public customer-stable verification over HTTPS passed: latest manifest and signature byte-identical to signed expectations; version manifest/signature byte-identical; P-256 signature valid; both public EXE endpoints downloaded and matched the signed SHA-256.
- Canonical customer-stable record: `0.24.78 / sequence 25`, SHA-256 `baabda5ae8c4f9973fd3c0e4a0b51da1eceaaa7e4fef1758c1683e7499d9af28`, `owner_accepted=true`.
- The grey `publish` job was correctly skipped: it is the Hostinger publisher path. Floki publication runs through the successful reusable stage workflow; the HTTPS verification job confirms the public Floki customer feed.
- W188 exact Yandex 5.129.0 compatibility, full Windows W98, general CI, isolated Windows x64 build and signed owner build all passed. See W202 for exact run IDs and technical findings.

### Owner-PC OTA — installed; playback acceptance failed

The owner confirmed 0.24.78 arrived through OTA and installed. The updater/session path worked, but music replacement did not. This is now tracked as W203. Do not call 0.24.78 playback-accepted and do not ask the owner to repeat the same test.


---

# Historical implementation handoff — W202/W203 (context only; current task is W204)

## Historical baseline before W202/W203 releases

- Scope: **CELIKOM Windows only**. Repository `manufact-test/nomusic`, target branch `main`.
- Public customer stable: **0.24.79.0 / P-256 sequence 26**. Canonical record `.github/release/windows-customer-stable.json`; EXE SHA-256 `d9645c5b92cf5d0a35bbe9c20f0f9bf3f8daad27761c14e5471a696a88011ec2`.
- Pre-release owner PC diagnostic `Вставленный текст(20261202-100521).txt` (generated 2026-12-02 10:04:51 UTC) confirms the starting 0.24.77.0 installation was NativeIntegration ACTIVE, bridge enabled, signed in, Supervisor Healthy, rollback attempts 0. It is not proof of the new OTA.
- Release source/version commit: `bdc4b9d60ca118305c74bb0acce4299e9a25325c`. Latest docs/music commits may advance `main`; verify live HEAD before further repository work.
- Full current task, diagnostic evidence, required tests, scope exclusions and owner release authorization: [W202](W202-NEXT-SESSION-0.24.78-CURRENT-TRACK-EXPIRED-URL-FIX-20261202.md).
- Release mechanics and current stable status: [RELEASE-CYCLE](RELEASE-CYCLE.md).
- W201 is historical and superseded by W202. Do not repeat W201 work or follow its old PR/candidate-test instructions for this task.

## W202 completed implementation — preserve these fixes

The two W202 source defects are fixed and covered by regressions. Do not repeat the investigation:

- Per-track resolver generations and the actual Yandex current entity prevent a prefetch from cancelling the current track's pending resolve.
- Numeric renderer diagnostics now retain `SOURCE_EXPIRED_NATIVE_403`; same-track recovery coalesces, the exact current grant is refreshed, and the existing `QUALITY_CHANGE` route is used without blind playback restarts.
- Green source status still requires confirmed current-decoder URL evidence.

## Implementation orientation (still relevant unless disproven)

- Actual W23 build entry is `windows-companion/w23/renderer-entry-w188.mjs`, bundled by `windows-companion/w23/build.mjs`. Do not patch only the older `renderer-entry.mjs`.
- Source fixes and regressions are committed to `main`; source/version commit is `bdc4b9d60ca118305c74bb0acce4299e9a25325c`. Always verify the live branch HEAD because music-library documentation commits may advance it independently.
- Owner explicitly authorized direct commits to `main`, no branch and no PR. The full Windows W98, W188, general CI and Windows x64 checks passed.
- Candidate surfaces are already updated to **0.24.78.0 / P-256 sequence 25**. Signed owner build [46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820) succeeded; artifacts `15596311239` (stable) and `15596476077` (Floki transfer) were independently inspected and P-256 signatures verified.
- Remaining action is protected production promotion, not another build or manual candidate installation. Run the signed stable release workflow with `version=0.24.78`, `sequence=25`, `reuse_owner_run_id=46866808820`, `publish_target=floki`, `publish_to_production=true`; then approve `windows-stable-production`.
- Public promotion and HTTPS manifest/signature/EXE verification are complete (workflow #56). Obtain owner-PC OTA confirmation **0.24.77 → 0.24.78**: session retained, NativeIntegration ACTIVE, Supervisor Healthy, no rollback, music uninterrupted without forced close. Do not claim the full release acceptance complete until the actual installed version and playback are confirmed.

W216 final candidate:0.24.90/37 owner build_revision3. Includes actual selected
audio-source ownership observation in addition to async provider handoff guard;
259 JS regressions pass. Supersedes private revisions1/2; require final-source
CI, signature/hash/PE/source verification and existing protected OTA gate.
Owner audible acceptance pending.

W216 final signed owner47305925080 SUCCESS, exactsource
e6fe60f323cb428c32e18a597b4f23097495a7b3,0.24.90/37 revision3.
Transfer15825987904 SHA256
876eba6cd07b5e1ab220d86ac4f4a31a28aa560ba611240c59049310cacaabad.
Installer85,203,224 bytes SHA256
22fa2fb1d1b8f497de4ce726eac6dea5841be6b1577c6a6087b3cd3dc509c6a2.
Local verification PASS:fixed P256 key pin,both manifest/latest signatures,
package digest/size,PE0.24.90.0/Product0.24.90,exact source renderer+host hashes.
Final-source CI47305925105,integration47305925121,x6447305925242,
Yandex5.130.147305925190 SUCCESS. Yandex5.129.047305925112 still running
at dispatch preparation; one-shot dispatch waits for ALL exact checks to pass.
Production request uses existing windows-stable-production protected review,
reuses exact owner47305925080 bytes. No new build, no bypass and no customer
stable marker edited manually. Publication and owner audible acceptance pending.

W216 final release checkpoint:ALL final-source gates SUCCESS:
CI47305925105,integration47305925121(600 W15/39 supervisor contracts),
x6447305925242,Yandex5.129.047305925112,Yandex5.130.147305925190,
signed owner47305925080. Local259 JS + signed-package verification PASS.
One-shot dispatch47306508291 SUCCESS. Actual protected promotion47306533234
prepare/reuse/byte-identity verification SUCCESS; stage144951319490 WAITING
for existing windows-stable-production GitHub review. Exact owner bytes reused;
DO NOT rebuild,redispatch or bypass review.
Review URL:https://github.com/manufact-test/nomusic/actions/runs/47306533234
After review observe SAME run publication + public HTTPS fullEXE/P256 checks
and canonical stable marker0.24.90/37. Until then public stable remains0.24.89/36.
Then owner checks background autoNext/metadata-vs-sound,pause/seek and VPN.
No actual audible acceptance claimed. Additional owner reproduction not required
to finish this prepared release.
