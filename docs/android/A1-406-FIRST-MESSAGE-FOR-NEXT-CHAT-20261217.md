> **АРХИВ: 24025566 owner REJECTED. НЕ ИСПОЛЬЗОВАТЬ как первое сообщение. Актуальное: [A1-407 FIRST MESSAGE](A1-407-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md).**

# Первое сообщение следующему чату — CELIKOM Android A1-406

Продолжаем разработку **CELIKOM Android на HONOR 50**, новая задача **A1-406: рабочие мобильные кнопки «Старт» и «Стоп»; кнопку «Вернуть оригинал» удалить из мобильного UI**. Это передача после успешно проверенной владельцем APK **24025565**, не новое расследование всего проекта. **Приступай к реализации по уже составленному ТЗ, не проси меня заново объяснять историю или выдавать уже имеющиеся доступы.**

**Репозиторий:** `manufact-test/nomusic`  
**Изолированная рабочая ветка:** `experiment/android-a1-406-start-stop-owner-20261217`  
**Проверенная основа:** `5ea054478b7e5c360002f9853a290a8d5a584afd`; owner APK versionCode `24025565` (подписана, [сборка PASS #50040694419](https://github.com/manufact-test/nomusic/actions/runs/50040694419)). Frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Основная A1-405 ветка неприкосновенна.

**Первым делом прочитай только актуальное ТЗ целиком:**  
`docs/android/A1-406-MOBILE-START-STOP-IMPLEMENTATION-SPEC-20261217.md`  
Оно уже содержит точные классы, методы, строки, архитектуру, найденные баги, тесты, workflow caveats и ограничения. Также `docs/android/NEXT-CHAT.md`; затем targeted файлы из раздела 2 ТЗ. Не трать время на новый общий поиск.

**Принятое решение владельца:**
- Удалить **только из Android UI** ручную кнопку «Вернуть оригинал» (владелец также называет её «Включить оригинал»). Chrome/Windows не менять; оригинальная музыка и автоматический fail-open должны оставаться рабочими.
- Починить **Старт/Стоп как управление подменой CELIKOM**, не как Yandex Play/Pause/Stop. «Стоп» должен отозвать новые подмены и не глушить оригинальный плеер. Без доказанной безопасной смены источника не делать принудительный возврат внутри уже начатой песни.
- Не ломать работающую музыку, статусы APPROVED/PENDING/NONE, My Wave, загрузку/предложение, аккаунты/Passport, backend, signer и UPDATE_EXISTING. Никаких новых ExoPlayer/audio routes.

**Точки, где уже найден конкретный риск:**
1. `NativeCelikomWebPanel.java`: `ORIGINAL_HTML` / `EXTENSION_CSS` / `EXTENSION_JS` и allowlist `ACTIONS`; в `dispatch` примерно 671–686 Start вызывает `commands.start()` и слепой snapshot через 1300ms, Stop вызывает `commands.stop()` + немедленный snapshot, Restore отдельный action. `applySnapshot` выводит «Работает» из `control.enabled()`, а не из проверенного текущего звука.
2. `ExitCallsiteWitness.java` примерно 11500–11587: Start → `ownerManualStartSong` / `autoStartOwnerIfSession`, Stop → `control.stop()` **и дополнительно попытка Yandex Player.stop() / MediaSession.stop()**, что может прерывать музыку. Точно отделить STOP_CELIKOM от STOP_PLAYER.
3. `ExitCallsiteWitness.java` `requestManualCurrentTrackStart` 11955–12113, `schedulePublisherStartVerification` 7464–7519: grant ждётся по точному source-bound Publisher Track ID, но результат местами проверяется по `attempt.pinned.id` (MediaSession/UI ID). Это разные идентичности и кандидат на ложную ошибку старта. Не использовать catalogue status ID как audio source identity без proof.
4. `NativeOwnerControlPlane.java` `start(Status)` 1304–1346 / `stop()` 1347–1357: уже есть owner auth/entitlement, epoch, grant revoke, enabled. `NativeRendererStreamEvidence.java` и `NativePublisherTransport.java` имеют старые strict source/reselect guards — не обходить и не удалять вместе с UI Restore.

**Работай по этапам, а не все сразу:** короткий read-only контроль текущей ветки/diff → убрать mobile Restore → безопасный Stop без остановки Yandex → исправить Start ID/async confirmation/last-intent-wins → JS честно отражает подтверждённое состояние → JVM+JS+source compile+protected audio diff → **одна приватная подписанная APK для установки поверх 24025565** и чёткие тесты на HONOR 50. Если безопасный current-song reselect не подтверждён — сохраняй музыку и включай подмену для следующих треков, честно показывая состояние.

**Важный CI нюанс:** старые workflow A1-405 привязаны к прежней ветке; адаптируй проверки изолированно для A1-406, не выдавай старые PASS за новые. Сверь все hardcoded checks versionCode до сборки; следующая версия строго выше 24025565. **Без релиза, без прод-деплоя, без uninstall и очистки данных.**

От тебя нужен **выполненный результат**, а не очередная теория: узкие коммиты, зелёные проверки, объяснение фактического поведения Start/Stop, одна APK и короткий чек-лист. При регрессии звука — остановить выпуск и исправить в новой ветке; рабочая версия 24025565 остаётся запасной. Начинай без дополнительных уточнений, если это не блокирующая продуктовая неоднозначность.
