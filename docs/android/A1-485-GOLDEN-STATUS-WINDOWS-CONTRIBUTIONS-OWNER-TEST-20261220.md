# A1-485 — вернуть GOLDEN статусы песни; разграничить Windows предложить/загрузить; исправить переносы

**Дата:** 20.12.2026. **База для безопасной сборки:** A1-484 v24025610, branch work/android-a1-484-restore-playback-status-and-upload-card-20261220, commit a612abd8b87fefbbb50348b7b7fbdd188058e499 (код собран в b30e76efa931fbb280552be3cbf7d5e3f11c33d4). **Новая ветка:** work/android-a1-485-restore-golden-status-and-window-contribution-rules-20261220, target signed versionCode **24025611**, only UPDATE_EXISTING, same certificate and package. Не откатывать A1-482 P0 audio или A1-483 branded helper restart.

## Сообщение владельца / воспроизведение
На HONOR 50 v24025610 — под песней «Режим CELIKOM включён · воспроизведение идёт» вместо проверенной старой строки. На уже готовой песне «Как в 2010» обе кнопки активны, открывается зелёная карточка «Версия уже доступна». Это прямо против требований: готовая песня должна блокировать ОБЕ кнопки целиком. В зелёной карточке «Версия этой песни уже загружена в CELIKOM» предлог «в» оставался в конце строки. Скриншоты Screenshot_20261220_122618.webp и Screenshot_20261220_122644.webp (owner chat, без GitHub бинарных вложений).

## Прямые исходные источники, без новых текстов
- GOLDEN 24025593: commit 8bd2a7cc278f32ded8a262bb14a4026bf42847b7, файл NativeWindowSongPresence.java, метод View.label(): «Версия песни CELIKOM доступна для подмены», «Версия песни CELIKOM на проверке», «Версия песни CELIKOM ещё не загружена». GOLDEN NativeCelikomWebPanel.renderCurrentSong() показывал incoming currentSongState.versionLabel / checking, не самодельный режим под песней.
- Windows main windows-companion/w15/Celikom.Companion/CompactContributionMemory.cs: ParseState(server status + request_status) различает audio approved/pending, предложение requested/reviewed и none. CanSuggest допускает только none, CanUpload — none/requested/reviewed; текст pending и requested различен. В текущем Windows CompactPopup.cs общие кнопки на некоторых версиях остаются доступными для просмотра информационного результата; Android здесь намеренно выполняет прямое требование владельца: **approved блокирует обе кнопки**, без карточки.
- Не переносить Windows network/audio/decoder механизмы в Android. Статус GOLDEN — каталог текущей песни, не доказательство конкретного декодера; не писать «Играет CELIKOM», если это не подтверждено фактами.

## Матрица (owner acceptance)
| Подтверждённое состояние | Предложить | Загрузить | Что под песней |
| --- | --- | --- | --- |
| approved (наша версия уже есть) | Заблокирована | Заблокирована | GOLDEN «Версия песни CELIKOM доступна для подмены» |
| pending (реальный аудиофайл в админке) | Кликабельная информационная карточка | Кликабельная информационная карточка | GOLDEN «Версия песни CELIKOM на проверке» |
| none + request_status pending (песню уже предложили) | Кликабельная карточка «Эту песню уже предложили», повторное отправление запрещено | Доступна форма загрузки при проверенном ID и длительности | GOLDEN «Версия песни CELIKOM ещё не загружена» |
| none + request_status none | Форма предложения | Форма загрузки | GOLDEN «Версия песни CELIKOM ещё не загружена» |
| checking/unknown/mismatch/no session | Без небезопасных действий | Без небезопасных действий | GOLDEN checking/error, без ложной готовности |

**Карточка pending:** «Версия уже на проверке. Версия этой песни уже у администраторов на проверке. Повторная загрузка не нужна». Card is read-only. Source ties to exact song + publisher + revision/owner epoch; stale callbacks and unknown state are fail-closed. После успешного собственного upload:pending локальное разрешение только на открытие карточки того же трека, не на повторную отправку.
**Типографика:** неразрывные пары «у администраторов», «в CELIKOM» и запрет ручных разрывов внутри CSS для карточек. Не менять размеры, цвета и структуру.

## Реализация и запреты
Изменён только runtime файл NativeCelikomWebPanel.java: вернуть Java versionLabel=presence.label(control.hasSession()), удалить A1-484 invented mode source label, запретить approved верхние кнопки и закрыть старые панели, pending-only информационные карточки, разделить предложение requestState от audio presence, NBSP. Существующий Java NativeWindowSongPresence и серверные endpoints НЕ менялись. Existing WebPanel DOM tests скорректированы по owner утверждённым правилам. Новый тест test_a1_485_golden_status_and_contribution_gates.py замораживает 18 protected audio/trampoline classes, ExitCallsiteWitness.java, host manifest, Windows storage; allowlist edit scope. Dedicated private CI owner signer.

## Как принять на HONOR 50
Установить 24025611 поверх 24025610 без удаления, очистки или downgrade; только после зелёной подписи/CI. Проверить 1) готовая «2010»: обе кнопки серые, обе закрыты, GOLDEN «доступна для подмены»; 2) none: обе формы работают; 3) ранее предложенная песня без файла: информационная карточка Suggest + работающая Upload; 4) pending чужой загрузки: обе карточки «на проверке», нет выбора/повторной отправки; 5) реальные Stop/Start, исходный звук и брендированный экран не изменены; 6) длинные строки без оторванного предлога «в/у». При потребности приложить диагностику.

**Статус:** до успешного CI/artifact и OWNER HONOR 50 — никаких заявлений об исправленном runtime. Резервный релиз — A1-484 v24025610, официальный GOLDEN audio — v24025593. При регрессии вернуть только WebPanel к A1-484 с НОВЫМ versionCode >24025611 и тем же owner signer UPDATE_EXISTING (без uninstall/clear cache).

## Сборка, выпуск и проверка байтов (20.12.2026)
Signed owner-only APK: `CELIKOM-A1-485-24025611-GOLDEN-STATUS-CONTRIBUTIONS.apk` (72 081 446 байт). SHA256: `3266c39b1dc9cd8b35ccacb9c9bd78b9c03fbde5afbdda3f2f708df198abff3a`. Исходник: `d0aa52bb6c83cb83f820fa8b4172aa3b33eb4806`. Actions run 50608708520: validation SUCCESS, signed-build SUCCESS. Artifact ID 17359351406, один приватный APK, owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, UPDATE_EXISTING, package `pro.celikom.yandex.nativeclonelab`, versionCode 24025611. ZIP, APK и встроенный модуль CRC PASS; SHA256 самостоятельно сверена с provenance. В модуле подтверждено наличие трёх GOLDEN статусов и отсутствие самодельной строки A1-484. Брендированный restart witness присутствует, защищённое аудио не изменено.
**Внимание:** Android runtime/HONOR 50 прослушивание ещё НЕ проверены; `native_runtime_tested=false`, `audio_tested=false`, поэтому итоговая приёмка владельца PENDING. Ставить только поверх 24025610, не удалять приложение и данные.

## Приёмка владельца на HONOR 50 — 20.12.2026, 13:02

**Владелец принял A1-485 v24025611 в качестве новой рабочей базы.** Сообщил «Да, всё отлично», что кнопки теперь работают по ожидаемым правилам, и попросил считать текущую версию хорошей для продолжения разработки. Предыдущий раздел «приёмка PENDING» отражает состояние на момент CI до установки, а не текущую оценку владельца. Эта приёмка не означает автоматическое доказательство каждого варианта нагрузочного теста — факт принятого пользовательского поведения зафиксирован.

**Оставшийся UI-недочёт:** в форме загрузки подпись `Подтверждаю права на этот аудиофайл.` неестественно разбивается на две строки, хотя рядом заметно свободное место. Снимок пользователя: 13:02, «Предубеждение и гордость — Марсель»; чекбокс/другие кнопки на снимке видны. Нужна проверка реальной ширины контейнера, `display:flex` label, `display:grid` form, `text-wrap:pretty`, отступов и размеров WebView, а не очередное произвольное уменьшение шрифта. Подробности и точный список исходных CSS/HTML находятся в `A1-486-HANDOFF-A1-485-ACCEPTED-RIGHTS-CHECKBOX-ONLY-20261220.md`.

**Стоп-команда для нового чата:** ознакомиться и остановиться; НЕ править код, НЕ собирать APK и НЕ изменять рабочий звук до дополнительных задач владельца. Рабочая A1-485 остаётся нетронутой.
