# CELIKOM Android A1 — №218: доказательства issuer-signed #120, границы Album/edition на текущем mode0 пути

**04.12.2026. Прямое продолжение №217 и НЕИЗМЕННОГО плана №204.**
Владелец требует одну работающую APK, единственный оригинальный плеер/декодер, проверяемый source-first. Это **сужение доказательного пробела**, не смена базы и не решение заменить UI/плеер.

**Подписанный исходник:** отдельно проверенная `2025.10.4 #120.1gpr`, 16 исходных split APK в приватном CI. Workflow `a1-track-album-identity-static-audit.yml` run **#47389171982 SUCCESS** на `b20912a5`; шаг «Audit exact Track-to-Album model structure and identity paths» завершился, шесть подписанных DEX исследованы эпизодически внутри CI, бинарные файлы/данные не экспортированы. **SUCCESS означает выполненный аудит с отрицательными выводами, не корректный selected Track и не аудиоподмену.**

## Подтверждённая матрица H160–H165 из stdout workflow

- **H160 FAIL:** у native Track модель один типизированный Album field, один constructor write, но **0 доказанных writes on `this`** и **0 других Album field writers**. Нельзя объявить Album argument автоматически сохранённым на current Track; отдельный direct writer вне конструктора не найден.
- **H161 FAIL:** на exact `Child → Factory → Descriptor Builder → Descriptor Constructor` методах **0 чтений Album field, 0 вызовов с типизированным Album аргументом, 0 возвратов Album**, девять relevant owners не содержат Album field. Отдельная Album object lineage на этом точном пути **не доказана**.
- **H162 FAIL:** третий аргумент original Factory приходит из **STATIC_FIELD**, а не доказанно из выбранного Child MediaItem. Нельзя подменять эту связь желаемой связью `child item == selected timeline item`.
- **H163 FAIL:** для конкретных Track/Album моделей — **0 типизированных/named edition и generation markers**, у них нет подтверждённого отдельного editionId/generation по проверенным именам. Это не доказывает глобальное отсутствие edition в других объектах.
- **H164 PASS:** exact signed original `Child` (`LlLb.if`) **непосредственно один раз** вызывает exact `Factory` (всего две фабричные callsite), hook entry действительно раньше direct factory call. Встроенный #120 mode0 является корректной точкой наблюдения child/factory chronology.
- **H165 FAIL:** candidate native Track copy принимает Album argument, но **не доказан store его в returned Track**; копирующий путь нельзя использовать как мост Album к current Track без нового подтверждения.

Факты из stdout: `separate_album_reference_candidate_found=false`, `factory_third_argument_media_item_origin_candidate=false`, `active_selected_item_proven=false`, `same_native_item_to_decoder_proven=false`. Это строго исходные категории *static* audit. Не приписывать ни одной из них runtime PASS на Honor.

## Как это соотносится с реальными исправлениями №217

Коммиты `a56a1d8b` и `ac61725c` устранили **настоящие ошибки наших проверок ссылок**: независимый конструкторский `Album` не равен wrapper-token; успешный setter должен совпасть по epoch, а revoked epoch не может подтвердить child/prepare/late renderer. Их JVM PASS **не означает**, что оригинальный Track действительно хранит publisher albumId или что Child отдаёт selected edition. Прежняя формулировка «real Album» в этих кодовых enum — **конструкторская reference identity**, НЕ доказанный пользовательский albumId/edition/current selection.

## Непосредственное продолжение в №204

Не сканировать заново всё дерево Track-writers/Child Factory и не «восстанавливать» Album из wrapper-token: эти гипотезы уже проверены отрицательно. Следующее доступное узкое место — **подтверждённый publisher-selected PlaybackInfo/Timeline MediaItem + оригинальная source-identity на текущем `SLOT_B/PeriodID`**, а для третьего аргумента Factory — **конкретное происхождение STATIC_FIELD и его действительный выбранный owner**, без догадки по названию. Только отдельная оригинальная semantic albumId+editionId связь к EXACT selected object/generation может разрешить production admission. До её появления исходная #120 source-first интеграция **только original/read-only**.

Непроверенные issuer ID, URL/title/queue proximity, backend grant placeholder и ChromaSync third-party APK **не считаются identity proof**. Подмена, полноценная owner APK и допустимый no-signature-bypass release-host остаются NO-GO. `main`, backend, Windows/OTA/stable, BETA75 архивы, оригинальная Yandex/Honor/user data не трогать. Головной документ — №204; предыдущие checkpoints №216/217 действуют.
