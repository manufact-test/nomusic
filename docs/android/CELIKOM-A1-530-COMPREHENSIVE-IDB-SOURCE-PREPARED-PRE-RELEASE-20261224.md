# CELIKOM A1-530 — комплексная диагностика ID-B, только исходники, ПАУЗА перед выпуском

**Дата:** 24.12.2026. **Рабочая ветка:** исключительно `main`.

## Назначение

По решению владельца прекращаем цикл микрорелизов с одной проверкой. Вместо этого подготовлен отдельный набор **только read-only** наблюдений ID-B. До отдельной команды владельца не менять `versionCode`, не собирать подписанный APK, не запускать owner approval, Floki или OTA.

## Основа

Установленная со слов владельца CELIKOM 100.18 / `24025646`. Свежий TXT `CELIKOM-A1-Diagnostics-1798112690733.txt` подтвердил `WINDOW_BUILD_VERSION=V24025646` и новый маркер A1-525. 26 зарегистрированных A1-525 проб дали `INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE`. ID-B не доказан, 0 полных успехов. Разбор предыдущего TXT выявил потерю части середины обычного журнала; новая структура решает проблему именно для критических ID-B наблюдений.

## Что добавлено в код

1. Отдельный `A1530IdBSessionAudit`: bounded per-(setter-epoch,period,source) ledger (макс. 96), независимый от обычного обрезаемого logtail; при экспорте TXT формирует сохранённый раздел A1-530 и сводку причин отказа.
2. Запись Child birth/source/derived item/descriptor/factory и наличия call proof **до** выбора Period — без подмены или изменения реальной цепочки.
3. Запись фактически выбранных Period, Source, DataSource, MediaItem и всех результатов существующей ID-B проверки, включая ранние отказы, кандидат публичного ID и ID setter.
4. Снимок `mediaId/title/artist/album` именно выбранного `MediaItem`, отдельно от отображаемых MediaSession title/artist/album. Сравнение диагностическое, **НЕ доказательство идентичности ID-B**, пока старые fail-closed gates не прошли.
5. Ограниченный просмотр **ссылок на объекты**, а не вызовов vendor API, для Nested Factory, Child Factory, Outer Factory и вложенного typed target: фиксируются точные identity-токены, прямые совпадения, связи на 2 перехода, признаки неоднозначности или ограничений сканирования. Никаких изменений проверки `uniquelyReferencesOriginalChildFactory`.
6. Отдельный раздел `A1_530_IDB_AUDIT_SECTION` помещён в owner TXT экспорт напрямую, **после** общего bounded журнала и до архивов. Он не теряется при переполнении общей ленты.
7. JVM тест графа с несовпадающей nested typed target, но найденной внутренней ссылкой; проверка агрегирования и отсутствия ложных ID-B proof. В source-only workflow добавлен этот JVM тест; **не сборка APK**.

### Не менялось и запрещено менять дальше

ID-A, его определение и доступность кнопок/статусы, `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`, реальный audio Source/Factory/Player/decoder/подмена/LSPatch, strict FileInfo, Update Center, API, каталог, сервер, админка, Windows и отдельный first-install A1-514.

## Статус

**Только source-only подготовка, не выпущено.** Перед владельцем остановиться. Следующий шаг — после одобрения на выпуск заново выполнить всё по `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`: версия выше `24025646`, CI с постоянным signer, независимые проверки, protected owner approval (владелец нажимает один раз), затем Floki root и cleanup. Сейчас релиз не запускать.

Новый TXT не будет сам по себе гарантировать 100% точный ID-B: он должен дать широкую картину, где именно обрывается цепочка и что обоснованно можно исправлять. Никаких автоматических подключений ID-B к UI или админке.
