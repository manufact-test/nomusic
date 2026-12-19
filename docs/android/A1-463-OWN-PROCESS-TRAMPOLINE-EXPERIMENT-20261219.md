# A1-463 — собственный foreground restart: практический эксперимент, не переписывание Yandex (19.12.2026)

## Исправление ошибочного раннего NO-GO
Исторический A1-462 был преждевременно закрыт на основании **отсутствия готового helper** в GOLDEN. Это **не доказательство невозможности**. Android официально поддерживает `android:process` у Activity и завершение PID в рамках своего UID; на Android API>=21 стандартно поддерживаются дополнительные DEX внутри APK. В A1-462 помещена явная correction.

## Изолированный процессный proof — что реально реализовано
- Новая ветка `experiment/android-a1-trampoline-feasibility-20261219` создана прямо от immutable GOLDEN `09d8a1e3c445b060bcab94e392a094c506823627`. GOLDEN/integration/recovery **не тронуты**.
- `android/a1-controlled-restart-lab/` — полностью отдельный **синтетический** пакет `pro.celikom.restartlab`, без Яндекса, CELIKOM аудио, сети, аккаунта, ключей, реального каталога и публикации APK. Никаких root/system privileges.
- Нажатие на видимую кнопку запускает `TrampolineActivity` в собственном процессе `:restart`. Activity проверяет exact main PID + свой UID/processName + persistent one-shot token; при невозможности доказательства abort. При успехе завершает **только** main PID, оставаясь видимой, затем вызывает исходную launch Activity из собственного процесса. Эмуляторная проверка фиксирует разные PID до/после, отдельный helper PID, одноразовость и сохранённый локальный marker.
- CI workflow `.github/workflows/android-a1-463-foreground-trampoline-lab.yml`, run [#50479135449](https://github.com/manufact-test/nomusic/actions/runs/50479135449): **сборка синтетической APK PASS**, стадия Android 12 UI/real process restart **в процессе на момент этого документа**. Нельзя называть process replay PASS до её завершения.

## Host component integration — подготовлен только безвредный additive proof
- `ci/a1_463_host_trampoline_manifest.py` допускает **ровно одну** новую собственную неэкспортированную Activity в отдельном процессе `:celikom_restart` **только** в `pro.celikom.yandex.nativeclonelab` и **только** в base outer cloned manifest. Existing permissions/application/main/service/provider attributes не меняет. Fail closed при коллизии/process/name/package/base split.
- `ci/a1_463_own_dex_additive.py` допускает **ровно один** дополнительный own `classesN.dex` в отдельную output копию ZIP, только по точному SHA256 и размеру, сохраняя все старые entries включая LSPatch embedded origin/module и существующие DEX без изменения bytes. Output ещё должен быть zipaligned и пересигнирован прежним owner signing key после полноценной структурной проверки. **Не запускать этим generic helper на publisher XAPK либо GOLDEN.**
- 6 manifest positive/negative + 5 ownDEX negative/positive tests локально PASS; [CI #50479596223](https://github.com/manufact-test/nomusic/actions/runs/50479596223) **SUCCESS**. Это additive XML/ZIP contract, **не доказательство загрузки Activity в настоящем CELIKOM и не signed APK**.

## До хозяинского APK остаются именно причинные доказательства
1. Android 12 standalone experiment: separate visible helper successfully relaunches main with new PID (а не только compile). Если emulator/tool infra failed, отличить инфраструктуру от логики, не выдавать зелёную компиляцию за PASS.
2. Outer clone experimental build must separately prove own host dex class resolvable through its actual LSPatch classloaders and one additional process launches without crashing original Yandex Application/Passport/MediaSession. Понадобится отдельный opt-in build path, exact artifact parity и original baseline verified: **не переписывать GOLDEN builder по умолчанию**.
3. Только потом реальная **cold restart causal** диагностика Stop-era prefetch *того же* exact track -> Start -> all relevant processes restarted -> truly NEW Yandex FileInfo -> authorized signed grant -> DTO_PATCH -> selected audio. Не достаточно new track, green button, new grant, new process PID, emulator app success.
4. Только после causal proof и сохранения очереди/position/Next/Prev/authorization безопасно отделить always-ready prepare от audible gate; без spoofed grants, декодеров, нового player.
5. Если gates проходят: **одна приватная подписанная UPDATE_EXISTING APK**, `versionCode>24025589`, тот же package/cert. Не выкладывать незашифрованную APK в публичный GitHub. OWNER акустически проверяет HONOR 50; без него P0 OPEN.

**Status at documentation time:** **практический proof запущен, Android12 runtime test IN_PROGRESS**, manifest+DEX additive safety tests PASS; **нет product audio fix, owner APK, owner PASS**. A1-462 blanket NO-GO отозван как необоснованный.
