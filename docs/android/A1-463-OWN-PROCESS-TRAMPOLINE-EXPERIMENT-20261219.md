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


## Signed original process topology — real read-only CI PASS
- [CI #50479822079](https://github.com/manufact-test/nomusic/actions/runs/50479822079) SUCCESS: exact pinned 16-split publisher XAPK, original base manifest; only finite aggregate counters logged, original binary removed from runner.
- Original services total **32**; media-named services **3**, all **DEFAULT/MAIN**; media-named separate **0**; explicit separate player process **0**; other separately declared services **2**. No application-level explicit main process. Therefore a MAIN process restart is a **grounded first target**, not blind multi-PID killing; however one manifest alone does not prove all runtime decoder/network state is in MAIN.
- First attempt #50479765871 failed **only** because a read-only GITHUB_TOKEN cannot access the existing draft release. Same read-only script passed after matching existing project workflow `contents:write` for draft visibility; **no release modified, no APK published**.


## Own clone source implemented and compiled — but not yet wired to manual Start
- Added `CelikomRestartTrampolineActivity.java` in the experimental owner module: own visible auxiliary process (declared by the additive manifest prototype), verifies same-UID exact MAIN PID and authenticated one-shot token, kills only MAIN, relaunches from foreground and exposes an explicit manual-reopen fallback on launch rejection. No vendor API / Yandex player calls.
- Added `CelikomOwnedRestartRequest.java`: **only** after a direct owner Start + confirmed authenticated enabled state, verified visible MAIN Activity and registered own helper can request a unique one-shot intent; `cancel()` clears pending token for Stop/logout. **No callsite yet**; disabled-by-nonuse; no owner runtime changes.
- [CI #50480020879](https://github.com/manufact-test/nomusic/actions/runs/50480020879) SUCCESS: own host Activity compiled to actual DEX, synthetic outer APK with exactly one additional DEX/manifest component passed structural preservation. [CI #50480158061](https://github.com/manufact-test/nomusic/actions/runs/50480158061) SUCCESS: BOTH Activity and authenticated request controller compiled. No product APK built, no audio changed, no signer used.

## До хозяинского APK остаются именно причинные доказательства
1. Android 12 standalone experiment: separate visible helper successfully relaunches main with new PID (а не только compile). Если emulator/tool infra failed, отличить инфраструктуру от логики, не выдавать зелёную компиляцию за PASS.
2. Outer clone experimental build must separately prove own host dex class resolvable through its actual LSPatch classloaders and one additional process launches without crashing original Yandex Application/Passport/MediaSession. Понадобится отдельный opt-in build path, exact artifact parity и original baseline verified: **не переписывать GOLDEN builder по умолчанию**.
3. Только потом реальная **cold restart causal** диагностика Stop-era prefetch *того же* exact track -> Start -> all relevant processes restarted -> truly NEW Yandex FileInfo -> authorized signed grant -> DTO_PATCH -> selected audio. Не достаточно new track, green button, new grant, new process PID, emulator app success.
4. Только после causal proof и сохранения очереди/position/Next/Prev/authorization безопасно отделить always-ready prepare от audible gate; без spoofed grants, декодеров, нового player.
5. Если gates проходят: **одна приватная подписанная UPDATE_EXISTING APK**, `versionCode>24025589`, тот же package/cert. Не выкладывать незашифрованную APK в публичный GitHub. OWNER акустически проверяет HONOR 50; без него P0 OPEN.

**Status at documentation time:** **практический proof запущен, Android12 runtime test IN_PROGRESS**, manifest+DEX additive safety tests PASS; **нет product audio fix, owner APK, owner PASS**. A1-462 blanket NO-GO отозван как необоснованный.
