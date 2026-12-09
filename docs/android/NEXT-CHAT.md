# CELIKOM Android A1 — NEXT CHAT

Продолжаем существующий проект, не начинаем с нуля.

## Репозиторий
- GitHub: `manufact-test/nomusic`
- Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Рабочая аудиобаза: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`
- Последний диагностический кодовый коммит: `1d5c645bb5ef68a93aef0a5d2bb014613862cb48`
- Основное устройство: HONOR 50 / Android 13.
- Продуктовый статус: MAINLINE-1, владелец подтвердил альбом примерно из 10–20 песен и управление воспроизведением.

## Обязательно прочитать
1. `docs/android/A1-328-MAINLINE-1-DIAGNOSTIC-CAPTURE-ANALYSIS-AND-CORRELATION-FIX-20261209.md`
2. `docs/android/A1-327-MAINLINE-1-DIAGNOSTIC-APK-OWNER-CAPTURE-PENDING-20261209.md` — историческая передача предыдущей APK.
3. `docs/android/A1-326-OWNER-ALBUM-PASS-DIAGNOSTICS-AND-CODE-CLEANUP-HANDOFF-20261209.md`
4. `docs/android/NEXT-CHAT.md`

## Что уже сделано
- Владелец прислал и мы разобрали `CELIKOM-A1-Diagnostics-1796846002273.txt`.
- Экспорт полный: 955 main-session events, 0 dropped/truncated, 0 write failures.
- Подтверждены две сквозные цепочки FileInfo → grant/cache → DTO patch → Cipher → MPEG Codec → AudioTrack.
- Третья цепочка дошла до Cipher, но в этой трассе не получила Codec/AudioTrack correlation.
- Четыре Resolve NOT_FOUND не являются доказательством сломанного воспроизведения.
- Обнаружено, что старый UNBOUND счётчик смешивал разные причины и повторные Cipher calls.
- В коммите `1d5c645...` исправлены session-scoped counters и добавлен фактический callback hook count. Рабочий аудиопуть не менялся.
- JVM tests прошли.

## Что делать прямо сейчас
Проверить GitHub Actions workflow [48395202497](https://github.com/manufact-test/nomusic/actions/runs/48395202497).
- Если успешно: проверить private draft release, APK SHA/signature/provenance и дать владельцу прямую ссылку.
- Если неуспешно: исправить только конкретный CI blocker, не менять playback architecture.
- ARM13 workflow [48395202497](https://github.com/manufact-test/nomusic/actions/runs/48395202497) завершился SUCCESS. 75s verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `stage_a=NO_GO`, same-runtime playback не доказан. Это не акустическая проверка.
- Draft release: [скачать APK](https://github.com/manufact-test/nomusic/releases/download/untagged-f2d0acea51520e45efcd/CELIKOM-A1-MAINLINE-1-DIAGNOSTIC-HONOR50-20261209.apk). SHA-256: `1926821f639e41758d5503fc006e03d5ab9bceaac8ce97e2c05deaad4ebafded`.
- APK содержит только read-only диагностические изменения; аудиомеханизм не переписан.

## Следующий короткий тест владельца
После получения APK:
1. Установить обновлением поверх существующей CELIKOM. Не uninstall, не clear data, не sign out, не ставить вторую копию Яндекс Музыки.
2. Повторить тот же сценарий обновления: скачать → «Открыть» → запустить Яндекс Музыку → слушать около минуты. Ранее один раз приложение через минуту принудительно закрывалось с сообщением, что для обновления его надо закрыть. Это пока единичное наблюдение. Если повторится второй раз — тогда разбирать updater; до повтора код обновлятора не менять.
3. Коротко проверить основной трек **«Как в 2010-м» (Восточный округ — Тотемы и Ямыч)**: play → pause/resume → одна перемотка; по желанию один Next и возврат.
4. Прислать полный TXT.

**Не просить повторять весь альбом.** «Ау» тоже работает, но основной тестовый трек сейчас «Как в 2010-м». Не добавлять смену VPN/мобильную сеть/reconnect: сохранить ту же конфигурацию, на которой владелец уже подтвердил альбом. В `README-RU.txt` draft release указано «VPN РФ включён» — это расходится с прежним планом отложить сетевые проверки; не менять сетевые условия молча, при необходимости отдельно уточнить перед тестом.

## Жёсткие правила
- MAINLINE-1 — единственная рабочая база.
- Не возвращаться к BETA и не начинать альтернативную архитектуру.
- Не менять FileInfo/DTO/Cipher/grant/audio path без конкретного воспроизводимого дефекта.
- Не считать UNBOUND/AAC события автоматически ошибкой.
- Старые PCM/Renderer/Child→Factory узлы пока только LEGACY_CANDIDATE. Удалять небольшими партиями после call-site и test audit. Сейчас UNUSED_PROVEN нет.
- Не просить лишних подтверждений на уже согласованный безопасный аудит.
