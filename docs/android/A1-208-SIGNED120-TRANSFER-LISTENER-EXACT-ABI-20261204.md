> **UPDATE #209 / 04.12.2026 — это исследование ПРОДОЛЖЕНО: уже ДОКАЗАНО, что signed `fB0` — public abstract CLASS (не интерфейс), а его original final helpers осуществляют init/start/bytes/end через `VJa`. Блокер чистого `Proxy CC2` закрыт staged `CelikomLocalFB0DataSource120 extends fB0` и `CelikomOriginalFB0Factory120` (см. [№209](A1-209-NATIVE120-CLASS-BACKED-SOURCE-FIRST-FACTORY-20261204.md)). [Exact original static run #47354050453](https://github.com/manufact-test/nomusic/actions/runs/47354050453) PASS; [#120 class-backed JVM+Factory #47355327018](https://github.com/manufact-test/nomusic/actions/runs/47355327018) SUCCESS, 31+29 synthetic checks. Это НЕ разрешённый native host и НЕ APK. Нижние «неизвестны callback roles» — исторический статус до указанного follow-up.**

# CELIKOM A1 #208 — exact signed #120 DataSource / TransferListener ABI

Дата: 04.12.2026; ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; продолжение [#206](A1-206-NATIVE120-SOURCE-FIRST-ADAPTER-IMPLEMENTATION-20261204.md), [#207](A1-207-NATIVE120-RANGE-AND-ASSET-INTEGRITY-20261204.md). **Strict static ABI proof, НЕ runtime/audio/APK proof.**

## Новый технический результат — оригинал #120, не конкурент

[GitHub Actions run #47352744070](https://github.com/manufact-test/nomusic/actions/runs/47352744070) **SUCCESS**. Одноразово из уже сохранённого приватного draft получил неизменённый XAPK Yandex Music 2025.10.4 **#120.1gpr** exact SHA256 `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`, криптографически проверил издательские подписи всех **16 split APK**, разобрал **6 DEX**. Бинарные файлы удалены в ephemeral CI; артефакты, подписи, исходники стороннего модуля и оригинальный APK не публиковались, телефон/аккаунт не использовались.

Подтверждена exact ABI, соответствующая известному коду ChromaSync и новой реализации #120:

- `CC2$a.for() → CC2` — штатная Factory.
- `CC2.if(UC2) → long`; `vC2.read(byte[],int,int) → int` — открытие и чтение.
- `CC2.close()`, `CC2.new() → android.net.Uri`, `CC2.for() → Map`, `CC2.else(VJa)` — завершение/URI/headers/TransferListener.
- **Точный `VJa` callback interface на оригинале:**
  - `class(CC2, UC2, boolean) → void`
  - `const(fB0, UC2, boolean) → void`
  - `strictfp(fB0, UC2, boolean) → void`
  - `throw(fB0, UC2, boolean, int) → void`

**Важно:** `VJa` callbacks не все принимают одинаковый Source тип: первый `CC2`, остальные `fB0`. Их `init/start/end` semantics **НЕ доказаны** только наличием сигнатур. Из них уникальный метод с integer связан по форме с transfer byte-count, однако **нельзя назначать оставшиеся три роли по алфавиту или по guessed name**; нужна отдельная ограниченная proof цепочка по штатным callsites. Не путать `fB0` с #170 `g73`. Подключать `TransferListenerBridge` как production только при доказанной роли и совместимом original Source type.

## Новое в коде

- [read-only signed audit](../../android/native-yandex-hooklab/ci/a1_120_transfer_abi_audit.py): строгая проверка XAPK hash, 16 issuer signatures, 6 DEX, proto declarations, bounded listener ABI и fail-closed.
- [synthetic regression](../../android/native-yandex-hooklab/ci/test_a1_120_transfer_abi_audit.py): точность Factory/DataSource/Reader, отклонение отсутствующего listener и непредвиденно большого числа методов; нет предположений о порядке событий.
- [isolated CI](../../.github/workflows/android-a1-native120-signed-transfer-abi.yml): private draft только read-only, оригиналы не устанавливаются/не изменяются и не выгружаются.

Один промежуточный CI [#47352573571](https://github.com/manufact-test/nomusic/actions/runs/47352573571) FAIL из-за слишком широкой выборки методов внутри `UC2` (конструктор не является listener method). Код сужен на 4 **интерфейса**, в финальной [#47352744070](https://github.com/manufact-test/nomusic/actions/runs/47352744070) **SUCCESS**. Это исправление scope аудита, не переделка чужого приложения.

## Что НЕ закрыто

`HOST-0` — нет разрешённого independently signed host с native Yandex UI и source injection; `VJa` exact callback role semantics ещё требуют callsite proof. Реальные Album/edition/current source, selected decoder, файл «Как в 2010-м», positive live alternate read, управление плеером, sound и все 19 gates **NO-GO**. Не активировать hook и не собирать owner APK.

Нельзя заменять этот результат на «всё работает»: подтвержден только точный ABI издательского оригинала, не live поток. Сохранены `main`, backend, Windows/OTA/stable, BETA48/NAV68/BETA74/BETA75 и старые draft Releases.
