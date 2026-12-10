# A1-360 — CELIKOM Android: фирменный UI поверх Яндекса из канонического расширения

**Дата:** 2026-12-10  
**Репозиторий:** `manufact-test/nomusic`  
**Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Начало UX-перепроверки:** `04069d63b9ecbcf00d0119635c9f1b9d000d1558`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — **FROZEN**, не переписывать и не исследовать заново.

> **Позднее обновление A1-362 — 10.12.2026:** пункты ниже о ручном вводе Track ID/метаданных описывают состояние именно на checkpoint A1-360. В A1-362 этот недодел устранён в исходниках: `NativeCurrentSong` автоматически получает ID/metadata из активной MediaSession, а панель C и Android notification используют один state source. Это пока source implementation, не HONOR 50 device acceptance. Текущие CI, ограничения и следующий шаг смотреть в [A1-362](A1-362-ANDROID-NOW-PLAYING-NOTIFICATION-AND-ONE-TAP-SONG-ACTIONS-20261210.md) и `NEXT-CHAT.md`.

## Замечание владельца и исправленная ошибка

После A1-358 владелец уточнил: **нужен НЕ Android-сборник AlertDialog**, а **один фирменный CELIKOM UI**, такой же по устройству и внешнему виду, как уже известный popup расширения/Windows. Yandex UI и проигрыватель остаются на месте; маленький круглый мятный значок **«C»** поверх Яндекса открывает полноценную отдельную панель CELIKOM поверх приложения. Клиенту не надо осваивать другую структуру кнопок.

Честная перепроверка: A1-358 **НЕ соответствовал** этому требованию — там действительно были системные Android AlertDialog. Это признано и исправлено в A1-360. Источники визуальной правды:
- `extension/popup/popup.html` — **каноническая структура**: CELIKOM/status, Старт/Стоп, Вернуть оригинал, Загрузить версию, Предложить песню, статус трека/доступа, Аккаунт (login/register/verify/reset/promo/bonus), Связь с поддержкой, admin-only диагностический экспорт;
- `extension/popup/popup.css` — **точная неизменённая копия CSS** встроена в Android-оболочку с небольшими адаптивными мобильными override;
- Windows (отдельная dev-ветка `experiment/windows-w72-extension-anti-drop-guards-20261111`): `windows-companion/w15/Celikom.Companion/MainWindow.cs`; WinForms использует те же палитру, акцент и главные Start/Stop, но **Windows пока не достиг функционального полного паритета** со всеми кнопками расширения. Не утверждать обратное.

## Что теперь реально сделано

1. `ExitCallsiteWitness.attachDiagnosticExportButton`: вместо прямоугольной публичной `Diagnostics/TXT` — круглый 42dp мятный `C`, кликает `openBrandedCelikomPanel`. Хост ограничен только нашим подписанным `pro.celikom.yandex.nativeclonelab`; оригинальный app не меняется. Никакой второй отдельной музыкальной Activity.
2. `NativeCelikomWebPanel.java` — локальный offline WebView в системном Dialog **поверх живого Яндекс UI**. Не грузит remote page, нет network/file/content доступов в WebView, CSP блокирует внешние ресурсы, навигация блокирована. HTML структура и CSS скопированы из extension (не JS с Chrome API): `chrome.runtime` нельзя выполнить в Android, поэтому написан небольшой локальный native JS bridge. Интерфейс обновляет DOM безопасно через textContent/JSON, не пишет токены в web storage. Скрытая диагностика доступна **только двум старым email SHA256, проверенным по fresh auth/me**, повторная проверка перед TXT.
3. Под панелью реальная native CELIKOM API интеграция через `NativeOwnerControlPlane`: вход/регистрация/подтверждение email, повторное письмо, восстановление, выход, read-only entitlement и email, промокод, предложить песню, поддержка обычная/проблема песни, бонусы/код приглашения, загрузка MP3/M4A с подтверждением прав (SAF через platform Fragment) на модерацию `pending`. Не создавались второй учётный сервер, биллинг и админка. Сетевые действия UI идут в отдельной `customerNetwork`, не блокируют аудиоконтроль.
4. Старт/Стоп работают через **старый owner gate**: Старт приводит к `autoStartOwnerIfSession`; Стоп вызывает штатный `control.stop()` и блокирует самопроизвольный autoStart на очередном Activity resume. Вернуть оригинал = отключить будущую подмену; **безопасное мгновенное переключение уже открытого source не обещано** — текущая песня может доиграть.
5. Если WebView недоступен, показываем краткое сообщение об ошибке, не подсовываем клиенту старые несовместимые системные формы. Старый UI code физически оставлен как неактивный legacy до сборки/подтверждения и чистки.
6. Загрузка теперь разрешает оба формата, которые принимает расширение/сервер: MP3 и M4A (AAC). На Android из ContentResolver передаются только выбранные локальные user-файлы, с ограничением веса, подтверждением прав, HTTP bearer пользователя; на сервере реальные byte/length/rights/duration/moderation checks. Встроенный web input **не имеет file/network доступа**: мост к официальному Android документ-пикеру.
7. Mobile popup сохраняет **те же названия и порядок основных кнопок**. Дополнительные поля Track ID, длительности оригинала и метаданных введены только потому, что Android пока не имеет такого же доказанного и безопасного `current track ID` UI binding, как расширение. **Не выдавать эту стадию за 100% data/behavior parity**. Полный гарантированный current-song auto-fill/One-click upload требует отдельного безопасного текущего источника ID, нельзя путать с непроверенным предзагруженным Next track.

## Не обманывать при приёмке

- На текущем этапе доказано **source/style parity**, а не 100% функциональное и визуальное совпадение на телефоне. Идентичность CSS проверяется как exact literal; JS проверяется синтаксически; SVG/HTML общее. Перенос нативного GTK/WinForms в WebView **не означает**, что каждый пиксель Windows и Chrome совпадает.
- В Android сейчас нет гарантированной автоматической связки `сейчас играет Yandex Track ID` с полями в popup, в отличие от браузерного расширения. При загрузке/предложении это **явно пользовательский ввод**, автоматическое угадывание не разрешено, чтобы не сломать MAINLINE-1 и не залить не ту песню. Идентичность текущего трека — оставшаяся существенная задача UX-паритета.
- Windows source сам по себе не имеет всех upload/support/referral функций Chrome: **в Windows в будущем нужно синхронизировать функции** с каноническим popup. Нельзя говорить пользователю, что три клиента уже полностью идентичны.
- Без real device test не подтверждены: позиционирование кружка на разных Activity, WebView внутри независимого клона, Android SAF return, корректная работа soft keyboard, данные реального track ID и отсутствие UI-аудио взаимодействия на живой сессии.
- Ни один новый APK не установлен на HONOR 50; не выполнялся production deploy, не включались billing/checkout и server upload feature flags. Для сквозного теста клиентские endpoints должны быть включены отдельно — интерфейс не обходит server gating.
- Отсутствие CELIKOM entitlement **не блокирует оригинальную Яндекс Музыку**.
- Старые A1-358 Android AlertDialog НЕ являются основным пользовательским интерфейсом и нажатие «C» не должно их открывать.

## Автоматические проверки

- [A1-360 isolated UI/source contract](https://github.com/manufact-test/nomusic/actions/workflows/android-a1-account-ui-security-contract.yml) сверяет exact `extension/popup/popup.css` с `EXTENSION_CSS` Android, наличие всех оригинальных основных HTML landmarks, синтаксис native JS `node --check`, отсутствие remote Chrome popup API и возможность diagnostic export только после second fresh auth/me.
- [A1 #170 module compile](https://github.com/manufact-test/nomusic/actions/runs/48606442774) **PASS** на UI checkpoint `479f51c2...` (круглая C + локальный web popup + исправленный MP3/M4A compile).
- [A1-JVM exact native renderer](https://github.com/manufact-test/nomusic/actions/runs/48606442654) **PASS** на `479f51c2...`.
- [A1-360 isolated UI #48606729682](https://github.com/manufact-test/nomusic/actions/runs/48606729682) **PASS** для baseline popup before latest referral edits.
- CI на последнем HEAD **проверить ещё раз**, включая module Gradle build и ARM13; последующий native owner CI может быть в процессе. **Не утверждать current HEAD PASS до статуса**. Из-за последовательных UI commits часть промежуточных CI падает на устаревшие hardcoded source-count/Button assertions; соответствующие тесты обновлены под `NativeCelikomWebPanel`.
- Аудио класс `CelikoFileInfoResponsePatcher`, `CelikoCipherPassthrough`, файл схемы native signed grant, `Native120LiveChildFactory120` и AudioTrack hooks **не менялись**.

## Следующий шаг

Проверить окончательный module/JVM/UI CI на текущем HEAD. При PASS и разрешении владельца сделать **одну PRIVATE/DRAFT тестовую APK** для единого walkthrough: маленькая C → панель с точным стилем расширения → регистрация/verify/login → start/stop → промокод/срок → предложение → загрузка выбранного MP3/M4A в `pending` → support → logout → admin TXT/обычный пользователь без TXT; отдельная короткая проверка музыки, **не новая широкая форензика Яндекса**. Закрыть auto selected Track ID и визуальное паритетное UX согласно результату одного теста. Без одобрения не публиковать, не деплоить, не экспортировать owner APK.

## Дополнение A1-362 — обязательная автоматизация текущей песни и шторка Android

Владелец потребовал не только Chrome-идентичность дизайна, но и **полный UX-паритет**: **пользователь никогда не вводит Track ID / ссылку / длительность** для предложения или загрузки. Текущая песня определяется автоматически и служит общим контекстом для popup и собственной Android notification shade: название, исполнитель, статус CELIKOM; действия «Предложить песню» / «Загрузить версию» появляются только при серверном `version-status=none`, скрыты при `pending/approved` и неактивны при недостоверном current track. Подробный приёмочный контракт, ограничения Android и точная очередь реализации: [A1-362](A1-362-ANDROID-NOW-PLAYING-NOTIFICATION-AND-ONE-TAP-SONG-ACTIONS-20261210.md).

**На момент оформления A1-362** создан `NativeCurrentSong` и read-only MediaSession metadata observer, но он не подключён к WebView panel и шторке, его track identity не подтверждена на устройстве. **Шторка ещё отсутствует.** Ручные формы A1-360 остаются временным техническим недоделом, не итоговым UX. Не утверждать обратного, не менять frozen audio MAINLINE-1.


## Дополнение A1-362 — обновлённый статус реализации (10.12.2026)

Состояние на ветке после source/UI integration: `NativeCurrentSong` наблюдает активную MediaSession и общий snapshot уже подключён к фирменной панели и отдельной шторке CELIKOM. Мобильный HTML/JS больше не содержит ручных полей Track ID/ссылки/названия/исполнителя/длительности. Предложение и загрузка привязаны к pinned current-song revision; загрузка использует штатный SAF MP3/M4A и существующую модерацию.

**Важно:** это состояние исходников, а не подтверждённый device acceptance. На HONOR 50 ещё проверить publisher Track ID, Android 13 notification permission/delivery и оба действия из шторки. До CI PASS и отдельного разрешения владельца не собирать/не выдавать тестовую APK, не публиковать и не деплоить. Подробный актуальный статус и CI: [A1-362](A1-362-ANDROID-NOW-PLAYING-NOTIFICATION-AND-ONE-TAP-SONG-ACTIONS-20261210.md).


## Дополнение — результат owner device review 11.12.2026

Source/style parity из исходников не гарантирует корректный device UX. На HONOR 50 владелец обнаружил: current-song mismatch между панелью C и шторкой; неверный Start/Stop layout; отсутствующие Suggest/Upload; некорректные promo/version labels; отсутствие scroll до Support form; дублирование названия в notification. Каноническая структура и точные тексты расширения остаются source of truth. Полная follow-up задача: [A1-363](A1-363-ANDROID-OWNER-TEST-UX-PARITY-AND-MAINLINE-PROMOTION-20261211.md).