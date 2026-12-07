# CELIKOM Android A1 BETA100 — HONOR 50, источник при ALT_READ до renderer attach

**Разрешён ровно ОДИН приватный экспорт BETA100.** Владелец 2026-12-07 явно подтвердил «разрешаю делай» на выпуск BETA100 по этому handoff. Разрешение одноразовое, относится только к owner-only unpublished DRAFT после успешных native ARM13 и JVM CI gates, без публикации или повторной попытки без нового отдельного согласия. Экспортная попытка запускается единственным consent-коммитом с `[export-beta-audio]`; сам README не означает, что APK уже собрана, подписана или доставлена.

## Что показал HONOR 50 с BETA99

Владелец услышал **оригинальную песню**, а не ALT. В приватном TXT:
- S01–S07 `SAME_SELECTION`, S08 `MISSING`, `SOURCE_FIRST=NOT_CONNECTED`.
- `DATASOURCE_ARMED=ONE`, `AUDIO_OPEN=ONE`, `AUDIO_READ=29 379`, `ALT_CLOSE=ONE`, без ALT OPEN/READ failures.
- Все 15 read-only проверок `B99_ALT_READ_*` дали `NO_CURRENT_SLOT`. Ни одного `SAME_CURRENT_DATASOURCE` или `DIFFERENT_CURRENT_DATASOURCE` — это **не доказательство** чужого потока.
- Во время ALT-чтения BETA99 искала только SLOT_B, уже привязанный к наблюдавшемуся renderer attach; она не исследовала напрямую слот оригинального Player engine без этой связи.

## Что добавлено в BETA100

Без изменения аудиомаршрутизации, допусков и существующих хуков проверяется оригинальный source-owned Player engine и его точный текущий `SLOT_B` **при тех же 15 положительных ALT-read пробах**. Результаты `B100_NO_SLOT_*` различают:
- не наблюдали renderer attach или наблюдали только неподходящую историю;
- исходный owner Player engine не привязан, owner SLOT_B отсутствует;
- current PeriodID не совпадает, оригинальный source другого объекта или не определён;
- source-bound оригинальный DataSource совпадает/различается с ALT DataSource, либо неизвестен;
- Next/rebind изменил слот/источник во время проверки.

Совпадение на этой стадии **не доказывает**, что renderer прикреплён к этому SampleStream, декодер потребил ALT или слышна нужная песня. `SOURCE_FIRST_BATCH_READ_ONLY=true`; не ослаблять защиту для получения красивых счётчиков.

## Только после нового отдельного разрешения владельца на один экспорт

1. Убедиться, что **точный исходный коммит BETA100** прошёл JVM, native Android 13 ARM13, независимые ARM13 и Android #170 compile gates. Состояние из README само по себе этого не гарантирует.
2. Выполнить ровно ОДИН отдельно одобренный owner-only private unpublished DRAFT export, без public release и без Chrome review. Проверить `PERSISTENT_OWNER_SIGNER`, совпадение установленного сертификата, `UPDATE_EXISTING`; FRESH_INSTALL и очистка данных запрещены.
3. Ожидаемое имя лишь для разрешённого будущего экспорта: `CELIKOM-A1-BETA100-HOST0-Y2025-HONOR50-20261207.apk`. Ссылки на BETA100 APK пока нет.
4. На HONOR 50 установить **поверх BETA99**, без удаления приложения и данных, без переавторизации/сброса. Запустить `«Как в 2010-м»` с 0:00 без перемотки и послушать первые 20–30 секунд.
5. Экспортировать свежий полный TXT независимо от результата и сообщить, что реально слышно. Сопоставить `B100_NO_SLOT_*`, `B99_ALT_READ_*`, `S08_RENDERER`, `SOURCE_FIRST`, `AUDIO_OPEN/READ`, actual selected renderer/PeriodID в одном source epoch. Не проверять Next/seek/повторение, пока реальная подмена не доказана.

## Архивный экспорт BETA99 и ограничения

Однократное разрешение владельца на BETA99 **УЖЕ ИСПОЛЬЗОВАНО** workflow [#47804249200](https://github.com/manufact-test/nomusic/actions/runs/47804249200). Приватный неопубликованный DRAFT ID `472171518`; BETA99 APK SHA-256 `9a532aac7dfda59e47cec9e7049582d72ddb292f8d710757fd58669164d856d9`. Это отдельная предыдущая сборка, не BETA100 и не разрешение на следующий экспорт.

**Сохраняются:** #120/HOST0, один штатный Яндекс-плеер, исходный Track/Album/edition/Period/Child/Factory/DataSource fail-closed, нулевой byte offset, без смешивания ORIGINAL/ALT, без второго player, PCM-подмены и имитации звука. `main`, Windows, backend, стабильные сборки и пользовательские данные не трогать. Приватные TXT не отправлять в Git. Архитектуру не менять, внешние публикации не делать.
