package pro.celikom.yandex.nativehooklab;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicInteger;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;

/**
 * NON-MUTATING in-process witness for a disposable Yandex host.
 *
 * Validated native code discovery (2026.10.3 #170gpr):
 *  FileInfoDto -> sw7.y0(dto,boolean) -> eed
 *  OldGetFileInfoDto -> sw7.z0(dto,boolean) -> eed
 *
 * Never records IDs, accounts, URLs, keys, track files, app data, API tokens
 * or remote requests; doesn't change any argument, result or playback clock.
 * Rootless LSPatch loader supplies libxposed; this APK alone CANNOT modify
 * an unpatched official Yandex application.
 */
public final class NativeHookEntry extends XposedModule {
    private static final String TAG = "CELIKOM-NativeLab";
    private static volatile NativeHookEntry liveInstance;
    private final AtomicInteger newConversions = new AtomicInteger();
    private final AtomicInteger oldConversions = new AtomicInteger();
    private final AtomicInteger modelAccessorCalls = new AtomicInteger();
    // Privacy-safe lifecycle signal: count framework metadata updates without
    // accessing the MediaMetadata fields or MediaSession queue contents.
    private final AtomicInteger metadataUpdates = new AtomicInteger();
    // Diagnostic-only sequence categories; NEVER an audio-source identity gate.
    private final NativeEventOrderProbe eventOrder = new NativeEventOrderProbe(12000);
    // Counts published states only, never actual decoder success or current track.
    private final NativePlaybackStateProbe publishedState = new NativePlaybackStateProbe();
    private final AtomicInteger publishedStateUpdates = new AtomicInteger();
    // Exact #170gpr factory/lifecycle identity-only observations.
    // Neither events nor counts authorize replacing the current player source.
    private final NativeSourceDispatchWitness sourceDispatch =
            new NativeSourceDispatchWitness();
    private final Set<String> sourceLifecycleHooked = new HashSet<>();
    private final Set<Integer> sourceConstructorHooks = new HashSet<>();
    private final NativeOwnerConstructionWitness ownerConstruction =
            new NativeOwnerConstructionWitness();
    private boolean ownerBuilderHooked;
    private final NativeReaderExecutionWitness readerExecution =
            new NativeReaderExecutionWitness();
    private Field leroReaderField;
    private boolean sourceFactoryHooked;
    // The following EXACT Lyzt/Lal8 hooks are read-only and have no audio
    // replacement permission. They record only reference identity counts.
    private final NativeCurrentSourceIdentityWitness currentSourceWitness =
            new NativeCurrentSourceIdentityWitness();
    private boolean sourceRouterHooked;
    private HookSpec.WziNormalizationContract normalizationContract;
    private HookSpec.CompositeChildContract compositeChildContract;
    private HookSpec.SelectedChildContract selectedChildContract;
    private HookSpec.SampleStreamReadContract selectedReadContract;
    private final Set<Method> selectedConcreteReadsHooked=new HashSet<>();
    private final NativeActiveChildSelectionWitness selectedChildWitness =
            new NativeActiveChildSelectionWitness(currentSourceWitness);
    private boolean compositePeriodHooked,selectedPeriodHooked;
    private HookSpec.OuterTimelineContract outerTimelineContract;
    private final NativeOuterTimelineIndexWitness outerTimelineWitness=
            new NativeOuterTimelineIndexWitness();
    private boolean outerWindowHooked,outerIndexHooked;
    private HookSpec.NativeKc6ReadContract kc6ReadContract;
    private final NativeKc6ReadWitness kc6ReadWitness=
            new NativeKc6ReadWitness();
    private boolean kc6FactoryHooked,kc6OpenHooked,kc6ReadHooked,
            kc6CloseHooked;
    private boolean toBuilderHooked,buildWziHooked,compositeWziHooked,
            nziEqualsHooked;
    private boolean setterUHooked;
    private boolean setterYHooked;
    private boolean currentGetterHooked;
    private HookSpec.QueueEngineContract queueEngineContract;
    private boolean queueCallerHooked;
    private HookSpec.SourceFactoryContract sourceFactoryContract;
    private NativeOriginalSelectedChildFactory originalSelectedChildFactory;
    private final NativeFactorySourceLineageWitness factoryLineage=
            new NativeFactorySourceLineageWitness();
    private final Set<Method> concreteMediaFactoryHooks=new HashSet<>();
    private boolean sourceFactoryBuilderHooked;
    // Candidate only; not a decoder bridge or permission to replace audio.
    private WeakReference<Object> lastFactoryScopedCandidateLogged=
            new WeakReference<>(null);
    private WeakReference<Object> lastExactPeriodDataSourceLogged=
            new WeakReference<>(null);
    private final AtomicInteger factoryScopedSourceCandidates=new AtomicInteger();
    private final AtomicInteger exactSelectedPeriodKg8Candidates=new AtomicInteger();
    private boolean readerMethodHooked;
    private final Set<String> readerSourceMethodsHooked = new HashSet<>();
    private String processName;
    private boolean attachHooked;
    private boolean targetHooked;
    // Real host classloader may become available after Application.attach.
    // Store only a verified, exact-version Context; never bind another package.
    private Context verifiedHostContext;
    private ClassLoader readyClassLoader;
    private boolean modernHooked;
    private boolean legacyHooked;
    private boolean accessorHooked;
    private boolean metadataHooked;
    private boolean playbackStateHooked;

    @Override
    public void onModuleLoaded(ModuleLoadedParam param) {
        liveInstance = this;
        processName = param.getProcessName();
        if (HookSpec.isTargetProcess(processName)) {
            Log.i(TAG, "observer: module loaded");
        }
    }

    @Override
    public void onPackageLoaded(PackageLoadedParam param) {
        if (HookSpec.isTargetPackage(param.getPackageName())) {
            Log.i(TAG, "observer: package loaded");
        }
        maybeInstallAttachHook(param.getPackageName());
    }

    @Override
    public void onPackageReady(PackageReadyParam param) {
        if (HookSpec.isTargetPackage(param.getPackageName())) {
            Log.i(TAG, "observer: package ready");
        }
        if (HookSpec.isTargetPackage(param.getPackageName())) {
            synchronized (this) {
                readyClassLoader = param.getClassLoader();
                // Attach can run before all split / secondary classes resolve.
                // Retry only for a version-verified context; no eager unsafe hook.
                if (verifiedHostContext != null
                        && (!targetHooked || !metadataHooked || !playbackStateHooked
                            || !sourceFactoryHooked || !sourceRouterHooked
                            || !setterUHooked || !setterYHooked
                            || !currentGetterHooked || !queueCallerHooked
                            || !sourceFactoryBuilderHooked
                            || sourceLifecycleHooked.size() < 16
                            || sourceConstructorHooks.size() < 2
                            || !ownerBuilderHooked
                            || !readerMethodHooked || readerSourceMethodsHooked.size() < 3)) {
                    onAttached(verifiedHostContext);
                }
            }
        }
        maybeInstallAttachHook(param.getPackageName());
    }

    private synchronized void maybeInstallAttachHook(String packageName) {
        if (attachHooked || !HookSpec.isTargetPackage(packageName)) return;
        if (!HookSpec.isTargetProcess(processName)) return;
        try {
            Method attach = Application.class.getDeclaredMethod("attach", Context.class);
            attach.setAccessible(true);
            hook(attach)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed();
                        // ALWAYS let real Yandex attach complete, even if the observer throws.
                        try {
                            Context ctx = (Context) chain.getThisObject();
                            if (ctx != null) onAttached(ctx);
                        } catch (Throwable ignored) {
                            log(Log.WARN, TAG, "observer: context unavailable; original unaffected");
                        }
                        return result;
                    });
            attachHooked = true;
        } catch (Throwable ignored) {
            log(Log.WARN, TAG, "observer: cannot attach; original unaffected");
        }
    }

    @SuppressWarnings("deprecation")
    private synchronized void onAttached(Context context) {
        if (!HookSpec.isTargetPackage(context.getPackageName())) return;
        try {
            PackageInfo p = context.getPackageManager().getPackageInfo(
                    context.getPackageName(), 0);
            if (!HookSpec.isApprovedHost(p.packageName, p.versionName, p.getLongVersionCode())) {
                log(Log.WARN, TAG, "observer: unsupported host version; no hooks");
                return;
            }
            verifiedHostContext = context;
            armPlatformMetadataWitness();
            armPublishedPlaybackStateWitness();
            // Only an exact pair from a SINGLE verified loader may be used.
            HookSpec.ResolvedPair pair = HookSpec.findConversionPair(
                    readyClassLoader, context.getClassLoader());
            ClassLoader appLoader = pair.loader;
            Method modern = pair.modern;
            Method old = pair.legacy;
            armReaderExecutionWitness(appLoader);
            armSourceDispatchWitness(appLoader);
            armCurrentSourceIdentityWitness(appLoader);
            if (targetHooked) return;

            // onAttached and onPackageReady may race. Idempotent flags make
            // a partial registration safe to retry after runtime class loading.
            if (!modernHooked) {
                hook(modern)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result = chain.proceed();
                            if (result != null) {
                                eventOrder.onFileInfo(SystemClock.elapsedRealtime());
                                safeCount("modern", newConversions);
                            }
                            return result;
                        });
                modernHooked = true;
            }
            if (!legacyHooked) {
                hook(old)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result = chain.proceed();
                            if (result != null) {
                                eventOrder.onFileInfo(SystemClock.elapsedRealtime());
                                safeCount("legacy", oldConversions);
                            }
                            return result;
                        });
                legacyHooked = true;
            }
            targetHooked = modernHooked && legacyHooked;
            // Optional secondary boundary. Exact DEX signature was confirmed
            // on the publisher-signed host; it may be a getter not a decoder.
            // Count invocations only, never inspect the returned String.
            if (!accessorHooked) {
                try {
                    Method downstream = HookSpec.findModelStringAccessor(appLoader);
                    hook(downstream)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result = chain.proceed();
                            if (result != null) safeCount("model-accessor",
                                    modelAccessorCalls);
                            return result;
                        });
                    accessorHooked = true;
                    Log.i(TAG, "observer: downstream model accessor armed (counts only)");
                } catch (Throwable ignored) {
                    log(Log.WARN, TAG, "observer: downstream accessor unavailable; converters unaffected");
                }
            }
            log(Log.INFO, TAG, "observer: native file-info converter hooks armed; read-only");
            Log.i(TAG, "observer: native file-info converter hooks armed; read-only");
        } catch (Throwable ignored) {
            log(Log.WARN, TAG, "observer: no exact converter pair; original unaffected");
        }
    }

    /**
     * Read-only exact signed #170gpr method witness: Lkvs.A(Zcb,Gmb):Lemb and
     * concrete Lemb.t(dmb)/remove() methods across eight verified types.
     *
     * We match the SAME OBJECT returned by factory to a lifecycle call using
     * reference identity (not title/track/URL, not object.toString/equals).
     * A match is still NOT proof of active ExoPlayer source or decoder prepare:
     * this can be prefetch or background data. No source mutation is allowed.
     */
    private synchronized void armSourceDispatchWitness(ClassLoader loader) {
        if(sourceConstructorHooks.size()<2){
            try{
                Constructor<?>[] constructors=HookSpec.findLeroConstructors(loader);
                for(Constructor<?> constructor:constructors){
                    int argc=constructor.getParameterCount();
                    if(sourceConstructorHooks.contains(argc))continue;
                    try{
                        hook(constructor)
                                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                                .intercept(chain -> {
                                    // AFTER original constructor succeeds.
                                    Object result=chain.proceed();
                                    try{
                                        Object exact=chain.getThisObject();
                                        sourceDispatch.onConstructed(
                                                exact,SystemClock.elapsedRealtime());
                                        ownerConstruction.onConstructed(exact);
                                    }catch(Throwable ignored){}
                                    return result;
                                });
                        sourceConstructorHooks.add(argc);
                    }catch(Throwable ignored){
                        log(Log.WARN,TAG,"observer: exact Lero ctor hook unavailable");
                    }
                }
            }catch(Throwable ignored){
                log(Log.WARN,TAG,"observer: Lero constructor pair unresolved");
            }
        }
        if(!ownerBuilderHooked){
            try{
                Method ownerI0=HookSpec.findLocvSourceBuilder(loader);
                hook(ownerI0)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            // The only valid child identity is an exact Lero
                            // constructor nesting inside this SAME ocv.i0 on
                            // this SAME Java thread. Async branches fail closed.
                            NativeOwnerConstructionWitness.Scope scope=
                                    ownerConstruction.begin(chain.getThisObject());
                            try{
                                Object result=chain.proceed();
                                NativeOwnerConstructionWitness.Match pair=
                                        ownerConstruction.finish(scope,true);
                                if(pair!=null){
                                    try{
                                        sourceDispatch.onOwnerChild(
                                                pair.owner,pair.child,
                                                SystemClock.elapsedRealtime());
                                    }catch(Throwable ignored){}
                                }
                                return result;
                            }catch(Throwable original){
                                ownerConstruction.finish(scope,false);
                                throw original;
                            }
                        });
                ownerBuilderHooked=true;
            }catch(Throwable ignored){
                log(Log.WARN,TAG,"observer: exact ocv.i0 source owner unavailable");
            }
        }
        if (leroReaderField == null) {
            try {
                leroReaderField=HookSpec.findLeroReaderField(loader);
            } catch(Throwable ignored) {
                log(Log.WARN,TAG,"observer: exact Lero reader field unavailable");
            }
        }
        if (!sourceFactoryHooked) {
            try {
                Method factory=HookSpec.findSourceFactory(loader);
                hook(factory)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result=chain.proceed();
                            try {
                                sourceDispatch.onFactory(result, SystemClock.elapsedRealtime());
                                safeSourceDispatchLog();
                            } catch(Throwable ignored) {
                                // Observation cannot change any factory result.
                            }
                            return result;
                        });
                sourceFactoryHooked=true;
            } catch (Throwable ignored) {
                log(Log.WARN,TAG,"observer: exact source factory unavailable");
            }
        }
        for(String concrete:HookSpec.SOURCE_IMPLEMENTORS) {
            for(String action:new String[]{"t","remove"}) {
                final String hookKey=concrete + ":" + action;
                if(sourceLifecycleHooked.contains(hookKey))continue;
                try {
                    Method method=HookSpec.findSourceLifecycle(loader,concrete,action);
                    hook(method)
                            .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                            .intercept(chain -> {
                                // A Lero.t may queue work BEFORE it returns.
                                // BEGIN is provisional. A thrown original t
                                // MUST NOT manufacture a successful source or
                                // promote an early async completed reader.
                                Object receiver=null;
                                try {
                                    receiver=chain.getThisObject();
                                    long time=SystemClock.elapsedRealtime();
                                    if("t".equals(action)) {
                                        sourceDispatch.onLifecycleTBegin(receiver,time);
                                        if("ero".equals(concrete)
                                                &&leroReaderField!=null) {
                                            Object reader=leroReaderField.get(receiver);
                                            sourceDispatch.onOwnedReader(receiver,reader,time);
                                        }
                                    } else {
                                        sourceDispatch.onRemove(receiver,time);
                                    }
                                }catch(Throwable ignored){
                                    // Instrumentation failure never affects player.
                                }
                                try {
                                    Object result=chain.proceed();
                                    if("t".equals(action) && receiver!=null) {
                                        try {
                                            sourceDispatch.onLifecycleTFinish(
                                                receiver,true,SystemClock.elapsedRealtime());
                                        }catch(Throwable ignored){}
                                    }
                                    try { safeSourceDispatchLog(); }
                                    catch(Throwable ignored){}
                                    return result;
                                }catch(Throwable original){
                                    if("t".equals(action) && receiver!=null) {
                                        try {
                                            sourceDispatch.onLifecycleTFinish(
                                                receiver,false,SystemClock.elapsedRealtime());
                                        }catch(Throwable ignored){}
                                    }
                                    throw original;
                                }
                            });
                    sourceLifecycleHooked.add(hookKey);
                } catch(Throwable ignored) {
                    // Some implementors inherit lifecycle calls, or load later.
                    // We never hook an approximate name or unknown signature.
                }
            }
        }
        Log.i(TAG,"observer: exact source lifecycle witness hooks="
                + sourceLifecycleHooked.size()
                + " direct-Lero-constructors=" + sourceConstructorHooks.size()
                + " exact-ocv-builder=" + ownerBuilderHooked
                + " factory=" + sourceFactoryHooked
                + " NOT selected player proof");
    }


    /**
     * Observe only an ORIGINAL concrete Q9j.c(Wzi) return from the same
     * returned Lal8.f provider. This never changes the original source or
     * substitutes a Factory; linking to selected Gdj is checked separately.
     */
    private synchronized void armConcreteOriginalMediaFactory(Object provider) {
        if(sourceFactoryContract==null || provider==null
                || concreteMediaFactoryHooks.size()>=24)return;
        Method concrete=sourceFactoryContract.exactConcreteMediaSourceCreate(provider);
        if(concrete==null || concreteMediaFactoryHooks.contains(concrete))return;
        try {
            hook(concrete)
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object receiver=null,item=null;
                    try {
                        receiver=chain.getThisObject();
                        List<Object> args=chain.getArgs();
                        if(args!=null && args.size()==1)item=args.get(0);
                    } catch(Throwable ignored) {}
                    Object child=chain.proceed();
                    try {
                        if(sourceFactoryContract.mediaSourceFactoryInterface
                                .isInstance(receiver)
                                && sourceFactoryContract.createMediaSource
                                    .getParameterTypes()[0].isInstance(item)
                                && sourceFactoryContract.createMediaSource
                                    .getReturnType().isInstance(child))
                            factoryLineage.childCreated(receiver,item,child);
                    } catch(Throwable ignored) {}
                    return child;
                });
            concreteMediaFactoryHooks.add(concrete);
        } catch(Throwable ignored) {
            // Missing concrete source callback cannot authorize a Proxy.
        }
    }

    /**
     * Exact #170gpr setter -> Lal8 router -> M0 object-reference witness.
     * Install the outer router first, then two setters, then the getter.
     * No hooks modify args/results, sources, player, files, or timing.
     *
     * Even a successful triple is not evidence that Ledj selected the
     * audio child, or that its first DataSource.open/read used these bytes.
     */
    private synchronized void armCurrentSourceIdentityWitness(ClassLoader loader) {
        if(queueEngineContract==null) {
            try {
                queueEngineContract=HookSpec.findQueueEngineContract(loader);
            } catch(Throwable ignored) {
                // Missing queue owner contract is a bounded UNKNOWN, never
                // permission to infer a selected track from name/metadata.
            }
        }
        if(queueEngineContract!=null && !queueCallerHooked) {
            try {
                hook(queueEngineContract.queueCaller)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object receiver=null;
                        Object engineBefore=null;
                        try {
                            List<Object> args=chain.getArgs();
                            receiver=args!=null && args.size()==2?args.get(0):null;
                            engineBefore=queueEngineContract.exactEngineForQueueReceiver(
                                    receiver);
                            currentSourceWitness.queueCallerObserved(engineBefore);
                        } catch(Throwable ignored) {}
                        // Zaj.f may synchronously enter a new setter. Take
                        // queue items only after ORIGINAL returns, and require
                        // its owner to resolve to the SAME pinned engine on
                        // both sides. A wrapper delegate swap fails closed.
                        Object result=chain.proceed();
                        try {
                            List<Object> args=chain.getArgs();
                            Object engineAfter=queueEngineContract.exactEngineForQueueReceiver(
                                    receiver);
                            currentSourceWitness.queuePayloadObserved(
                                    engineBefore!=null && engineBefore==engineAfter
                                        ?engineBefore:null,
                                    args!=null && args.size()==2
                                        ?queueEngineContract.exactQueueItems(args.get(1))
                                        :null);
                            safeCurrentSourceLog();
                        } catch(Throwable ignored) {}
                        return result;
                    });
                queueCallerHooked=true;
            } catch(Throwable ignored) {
                log(Log.WARN,TAG,"observer: exact Zaj.f queue owner unavailable");
            }
        }

        if(sourceFactoryContract==null) {
            try {
                sourceFactoryContract=HookSpec.findSourceFactoryContract(loader);
            } catch(Throwable missing) {
                log(Log.WARN,TAG,"observer: exact Lal8/Le48/Lm48 contract unavailable");
            }
        }
        if(sourceFactoryContract!=null && !sourceFactoryBuilderHooked) {
            try {
                hook(sourceFactoryContract.mediaSourceFactoryBuilder)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object factory=null;
                        try {
                            List<Object> args=chain.getArgs();
                            if(args!=null && args.size()==2)factory=args.get(1);
                        } catch(Throwable ignored) {}
                        boolean returned=false;
                        try {
                            Object result=chain.proceed();
                            returned=true;
                            currentSourceWitness.factoryBuilderReturned(factory,result);
                            try {
                                if(sourceFactoryContract.dataSourceFactoryInterface
                                        .isInstance(factory)
                                        && sourceFactoryContract.mediaSourceFactoryInterface
                                        .isInstance(result)) {
                                    factoryLineage.builderReturned(factory,result);
                                    armConcreteOriginalMediaFactory(result);
                                }
                            } catch(Throwable ignored) {}
                            safeCurrentSourceLog();
                            return result;
                        } finally {
                            if(!returned) {
                                try {currentSourceWitness.factoryBuilderThrew();}
                                catch(Throwable ignored) {}
                            }
                        }
                    });
                sourceFactoryBuilderHooked=true;
            } catch(Throwable ignored) {
                log(Log.WARN,TAG,"observer: exact Lal8.f Factory witness unavailable");
            }
        }

        final HookSpec.CurrentSourceContract contract;
        try {
            contract=HookSpec.findCurrentSourceContract(loader);
        } catch(Throwable missing) {
            log(Log.WARN,TAG,"observer: exact Lyzt/Lal8 contract unavailable");
            return;
        }

        if(compositeChildContract==null) {
            try {
                compositeChildContract=HookSpec.findCompositeChildContract(loader);
            } catch(Throwable ignored) {
                // Missing/ambiguous Gdj child layout is not a selected source.
            }
        }
        if(kc6ReadContract==null) {
            try {kc6ReadContract=HookSpec.findKc6ReadContract(loader);}
            catch(Throwable ignored) {
                // Unknown active Kg8 delegate field shape; never infer it.
            }
        }
        if(kc6ReadContract!=null && !kc6FactoryHooked) {
            try {
                hook(kc6ReadContract.factoryCreate)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object owner=null;
                        try {owner=chain.getThisObject();}
                        catch(Throwable ignored) {}
                        Object source=chain.proceed();
                        if(owner!=null && owner.getClass()==kc6ReadContract.factoryClass
                                && source!=null
                                && source.getClass()==kc6ReadContract.sourceClass) {
                            try {kc6ReadWitness.factoryCreated(owner,source);}
                            catch(Throwable ignored) {}
                        }
                        return source;
                    });
                kc6FactoryHooked=true;
            } catch(Throwable ignored) {}
        }
        if(kc6FactoryHooked && !kc6OpenHooked) {
            try {
                hook(kc6ReadContract.open)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object source=null;
                        try {source=chain.getThisObject();}
                        catch(Throwable ignored) {}
                        Object original=chain.proceed();
                        try {
                            kc6ReadWitness.opened(source,
                                    kc6ReadContract.current(source),
                                    kc6ReadContract.originalBase(source));
                            safeKc6ReadLog();
                            safeFactoryScopedCandidateLog();
                        } catch(Throwable ignored) {}
                        return original;
                    });
                kc6OpenHooked=true;
            } catch(Throwable ignored) {}
        }
        if(kc6OpenHooked && !kc6ReadHooked) {
            try {
                hook(kc6ReadContract.read)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object source=null;
                        try {source=chain.getThisObject();}
                        catch(Throwable ignored) {}
                        Object original=chain.proceed();
                        if(original instanceof Integer && (Integer)original>0) {
                            try {
                                kc6ReadWitness.read(source,
                                    kc6ReadContract.current(source),
                                    (Integer)original);
                                safeFactoryScopedCandidateLog();
                            } catch(Throwable ignored) {}
                        }
                        return original;
                    });
                kc6ReadHooked=true;
            } catch(Throwable ignored) {}
        }
        if(kc6OpenHooked && !kc6CloseHooked) {
            try {
                hook(kc6ReadContract.close)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object source=null;
                        try {source=chain.getThisObject();}
                        catch(Throwable ignored) {}
                        Object result=chain.proceed();
                        try {kc6ReadWitness.closed(source);}
                        catch(Throwable ignored) {}
                        return result;
                    });
                kc6CloseHooked=true;
            } catch(Throwable ignored) {}
        }
        if(outerTimelineContract==null) {
            try {outerTimelineContract=HookSpec.findOuterTimelineContract(loader);}
            catch(Throwable ignored) {
                // Unknown publisher outer timeline is NOT a source selection.
            }
        }
        if(outerTimelineContract!=null && !outerIndexHooked) {
            try {
                hook(outerTimelineContract.childIndex)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object mapping=null;
                        try {
                            List<Object> args=chain.getArgs();
                            if(args!=null && args.size()==4)mapping=args.get(0);
                        } catch(Throwable ignored) {}
                        Object result=chain.proceed();
                        if(result instanceof Integer) {
                            try {outerTimelineWitness.indexReturned(
                                    mapping,(Integer)result);}
                            catch(Throwable ignored) {}
                        }
                        return result;
                    });
                outerIndexHooked=true;
            } catch(Throwable ignored) {}
        }
        if(outerIndexHooked && !outerWindowHooked) {
            try {
                hook(outerTimelineContract.window)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object timeline=null;
                        NativeOuterTimelineIndexWitness.Frame frame=null;
                        try {
                            timeline=chain.getThisObject();
                            frame=outerTimelineWitness.begin(timeline,
                                outerTimelineContract.originalMapping(timeline),
                                outerTimelineContract.childCount(timeline));
                        } catch(Throwable ignored) {}
                        boolean returned=false;
                        try {
                            Object result=chain.proceed();
                            returned=true;
                            return result;
                        } finally {
                            try {
                                outerTimelineWitness.finish(frame,returned,
                                    outerTimelineContract.originalMapping(timeline),
                                    outerTimelineContract.childCount(timeline));
                                safeOuterTimelineLog();
                            } catch(Throwable ignored) {}
                        }
                    });
                outerWindowHooked=true;
            } catch(Throwable ignored) {}
        }
        if(selectedReadContract==null) {
            try {selectedReadContract=HookSpec.findSampleStreamReadContract(loader);}
            catch(Throwable ignored) {
                // Incomplete T U Q sample-stream contract is never a decoder proof.
            }
        }
        if(selectedChildContract==null) {
            try {
                selectedChildContract=HookSpec.findSelectedChildContract(loader);
            } catch(Throwable ignored) {
                // Missing original Gdj.o/Ledj.a contract is UNKNOWN.
            }
        }
        if(originalSelectedChildFactory==null && compositeChildContract!=null
                && selectedChildContract!=null) {
            try {
                originalSelectedChildFactory=NativeOriginalSelectedChildFactory
                        .resolve(loader,compositeChildContract,selectedChildContract);
            } catch(Throwable missing) {
                // Incomplete original Lnro/Lvus factory/period refs UNKNOWN.
            }
        }
        if(selectedChildContract!=null && compositeChildContract!=null
                && !compositePeriodHooked) {
            try {
                hook(selectedChildContract.compositeCreatePeriod)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object gdj=null;
                        try {gdj=chain.getThisObject();}
                        catch(Throwable ignored) {}
                        Object period=chain.proceed();
                        try {
                            if(selectedChildContract.exactPeriod(period)!=null)
                                selectedChildWitness.periodCreated(gdj,period,
                                    compositeChildContract.sourceChildCount(gdj));
                        } catch(Throwable ignored) {}
                        return period;
                    });
                compositePeriodHooked=true;
            } catch(Throwable ignored) {}
        }
        if(compositePeriodHooked && !selectedPeriodHooked) {
            try {
                hook(selectedChildContract.periodSelectTracks)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object period=null;
                        Object streams=null;
                        try {
                            period=chain.getThisObject();
                            List<Object> args=chain.getArgs();
                            if(args!=null && args.size()==5)streams=args.get(2);
                        } catch(Throwable ignored) {}
                        Object result=chain.proceed();
                        try {
                            int childCount=selectedChildWitness.childCountForPeriod(
                                    period);
                            Integer child=selectedChildContract.uniqueStreamChild(
                                    period,streams,childCount);
                            Object uniqueStream=selectedChildContract
                                    .uniqueSelectedStream(period,streams,childCount);
                            selectedChildWitness.selectedStreamObserved(
                                    period,uniqueStream,child);
                            if(uniqueStream!=null)
                                hookSelectedSampleStreamRead(uniqueStream);
                            safeSelectedChildLog();
                        } catch(Throwable ignored) {}
                        return result;
                    });
                selectedPeriodHooked=true;
            } catch(Throwable ignored) {}
        }
        if(normalizationContract==null) {
            try {
                normalizationContract=HookSpec.findWziNormalizationContract(loader);
            } catch(Throwable missing) {
                // Incomplete exact Ezi/Gdj host contract cannot authorize
                // a source/queue selection. Original host still runs.
            }
        }
        if(normalizationContract!=null && !nziEqualsHooked) {
            try {
                hook(normalizationContract.nziEquals)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object nzi=null,inputNzi=null;
                        try {
                            nzi=chain.getThisObject();
                            List<Object> args=chain.getArgs();
                            if(args!=null && args.size()==1)
                                inputNzi=args.get(0);
                        } catch(Throwable ignored) {}
                        Object result=chain.proceed();
                        if(result instanceof Boolean) {
                            try {currentSourceWitness.nziCompared(nzi,inputNzi,
                                    (Boolean)result);}
                            catch(Throwable ignored) {}
                        }
                        return result;
                    });
                nziEqualsHooked=true;
            } catch(Throwable ignored) {}
        }
        if(normalizationContract!=null && !toBuilderHooked) {
            try {
                hook(normalizationContract.toBuilder)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object originalItem=null;
                        try {originalItem=chain.getThisObject();}
                        catch(Throwable ignored) {}
                        Object result=chain.proceed();
                        try {currentSourceWitness.builderReturned(originalItem,result);}
                        catch(Throwable ignored) {}
                        return result;
                    });
                toBuilderHooked=true;
            } catch(Throwable ignored) {}
        }
        if(normalizationContract!=null && !buildWziHooked) {
            try {
                hook(normalizationContract.buildWzi)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object originalBuilder=null;
                        try {originalBuilder=chain.getThisObject();}
                        catch(Throwable ignored) {}
                        Object result=chain.proceed();
                        try {currentSourceWitness.rebuiltWziReturned(
                                originalBuilder,result);}
                        catch(Throwable ignored) {}
                        return result;
                    });
                buildWziHooked=true;
            } catch(Throwable ignored) {}
        }
        if(normalizationContract!=null && !compositeWziHooked) {
            try {
                hook(normalizationContract.compositeWzi)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object source=null;
                        try {source=chain.getThisObject();}
                        catch(Throwable ignored) {}
                        Object result=chain.proceed();
                        try {currentSourceWitness.compositeItemReturned(source,result);}
                        catch(Throwable ignored) {}
                        return result;
                    });
                compositeWziHooked=true;
            } catch(Throwable ignored) {}
        }

        if(!sourceRouterHooked) {
            try {
                hook(contract.outerRouterC)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object arg=null;
                        try {
                            List<Object> args=chain.getArgs();
                            if(args!=null && args.size()==1)arg=args.get(0);
                        } catch(Throwable ignored) {}
                        try {
                            Object nzi=arg==null || normalizationContract==null
                                    ?null:normalizationContract.itemNzi.get(arg);
                            currentSourceWitness.routerStarted(arg,nzi);
                        } catch(Throwable ignored) {
                            currentSourceWitness.routerStarted(arg,null);
                        }
                        boolean returned=false;
                        try {
                            Object result=chain.proceed();
                            returned=true;
                            try {
                                currentSourceWitness.routerReturned(arg,result);
                                if(compositeChildContract!=null) {
                                    Object childZero=compositeChildContract
                                            .exactProviderChildZero(result);
                                    currentSourceWitness.compositeChildObserved(
                                            result,childZero);
                                    factoryLineage.compositeReturned(result,childZero);
                                }
                            } catch(Throwable ignored) {}
                            return result;
                        } finally {
                            if(!returned) {
                                try {currentSourceWitness.routerThrew();}
                                catch(Throwable ignored) {}
                            }
                        }
                    });
                sourceRouterHooked=true;
            } catch(Throwable ignored) {
                log(Log.WARN,TAG,"observer: Lyzt router witness unavailable");
            }
        }

        if(sourceRouterHooked && nziEqualsHooked
                && toBuilderHooked && buildWziHooked
                && compositeWziHooked && !setterUHooked) {
            try {
                hook(contract.setterU)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        NativeCurrentSourceIdentityWitness.Scope scope=null;
                        try {
                            List<Object> args=chain.getArgs();
                            scope=currentSourceWitness.begin(chain.getThisObject(),
                                    args!=null && args.size()==1?args.get(0):null,
                                    exactCurrentEngine(chain.getThisObject()));
                        } catch(Throwable ignored) {}
                        boolean returned=false;
                        try {
                            Object result=chain.proceed();
                            returned=true;
                            return result;
                        } finally {
                            try {
                                currentSourceWitness.finish(scope,returned,
                                        exactCurrentEngine(chain.getThisObject()));
                                if(returned)safeCurrentSourceLog();
                            } catch(Throwable ignored) {}
                        }
                    });
                setterUHooked=true;
            } catch(Throwable ignored) {
                log(Log.WARN,TAG,"observer: exact Lyzt.U witness unavailable");
            }
        }

        if(sourceRouterHooked && nziEqualsHooked
                && toBuilderHooked && buildWziHooked
                && compositeWziHooked && !setterYHooked) {
            try {
                hook(contract.setterY)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        NativeCurrentSourceIdentityWitness.Scope scope=null;
                        try {
                            List<Object> args=chain.getArgs();
                            scope=currentSourceWitness.begin(chain.getThisObject(),
                                    args!=null && args.size()==2?args.get(0):null,
                                    exactCurrentEngine(chain.getThisObject()));
                        } catch(Throwable ignored) {}
                        boolean returned=false;
                        try {
                            Object result=chain.proceed();
                            returned=true;
                            return result;
                        } finally {
                            try {
                                currentSourceWitness.finish(scope,returned,
                                        exactCurrentEngine(chain.getThisObject()));
                                if(returned)safeCurrentSourceLog();
                            } catch(Throwable ignored) {}
                        }
                    });
                setterYHooked=true;
            } catch(Throwable ignored) {
                log(Log.WARN,TAG,"observer: exact Lyzt.y witness unavailable");
            }
        }

        if(setterUHooked && setterYHooked && !currentGetterHooked) {
            try {
                hook(contract.getterM0)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result=chain.proceed();
                        try {
                            currentSourceWitness.currentItemReturned(
                                    chain.getThisObject(),result);
                            // Queue engine is scoped only after M0 confirms Wzi.
                            recordCurrentEngine(chain.getThisObject());
                        } catch(Throwable ignored) {}
                        return result;
                    });
                currentGetterHooked=true;
            } catch(Throwable ignored) {
                log(Log.WARN,TAG,"observer: exact Lyzt.M0 witness unavailable");
            }
        }
    }

    private Object exactCurrentEngine(Object player) {
        if(player==null || queueEngineContract==null)return null;
        try {
            return queueEngineContract.currentEngine.get(player);
        } catch(Throwable ignored) {
            // An unrecognized/split classloader is UNKNOWN, not a match.
            return null;
        }
    }

    private void recordCurrentEngine(Object player) {
        currentSourceWitness.engineObserved(player,exactCurrentEngine(player));
    }

    /**
     * Read-only factory-scoped witness, NOT exact Kg8->Tuq attachment.
     * Avoid source/track/URI fields in logs; only one aggregate signal
     * when all original runtime identity guards match.
     */
    private synchronized void safeFactoryScopedCandidateLog() {
        Object exact=originalSelectedChildFactory==null?null:
                originalSelectedChildFactory.exactSelectedPeriodKg8PositiveRead(
                        selectedChildWitness,kc6ReadWitness);
        Object candidate=exact;
        if(candidate==null && originalSelectedChildFactory!=null)
            candidate=originalSelectedChildFactory.factoryScopedPositiveReadCandidate(
                    selectedChildWitness,kc6ReadWitness);
        boolean nativeChild=candidate!=null;
        if(candidate==null)
            candidate=factoryLineage.factoryScopedPositiveReadCandidate(
                    currentSourceWitness,selectedChildWitness,kc6ReadWitness);
        if(candidate==null)return;
        if(exact!=null) {
            if(lastExactPeriodDataSourceLogged.get()==exact)return;
            lastExactPeriodDataSourceLogged=new WeakReference<>(exact);
            exactSelectedPeriodKg8Candidates.incrementAndGet();
        } else {
            if(lastFactoryScopedCandidateLogged.get()==candidate)return;
            lastFactoryScopedCandidateLogged=new WeakReference<>(candidate);
            factoryScopedSourceCandidates.incrementAndGet();
        }
        Log.i(TAG,"observer: original-factory-scoped-kg8-positive-candidate"
                +(exact!=null?" EXACT_LKRO_PERIOD_KG8":
                    nativeChild?" DYNAMIC_LNRO_LVUS_FACTORY":" Q9J_CHILD0_FACTORY")
                +" NO_NON_EOS_DECODER_OR_RENDERER_PROOF"
                +" NO_AUDIO_SUBSTITUTION");
    }

    private void safeKc6ReadLog() {
        NativeKc6ReadWitness.Snapshot s=kc6ReadWitness.snapshot();
        int total=s.factoryProducts+s.opens;
        if(total==1 || total%20==0) {
            Log.i(TAG,"observer: kc6-factory-products="+s.factoryProducts
                    +" kc6-factory-rejected="+s.rejectedProducts
                    +" kg8-opens="+s.opens
                    +" kg8-positive-reads="+s.positiveReads
                    +" kg8-rejected="+s.rejects
                    +" kg8-delegate-changed="+s.delegateChanges
                    +" kg8-closed="+s.closed
                    +" DATA_SOURCE_NOT_JOINED_TO_SELECTED_AUDIO");
        }
    }

    private void safeOuterTimelineLog() {
        NativeOuterTimelineIndexWitness.Snapshot s=outerTimelineWitness.snapshot();
        int total=s.selected+s.unavailable;
        if(total==1 || total%20==0) {
            Log.i(TAG,"observer: lavn-window-enter="+s.entered
                    +" lavn-window-child-index="+s.selected
                    +" lavn-window-unavailable="+s.unavailable
                    +" lavn-window-ambiguous="+s.ambiguous
                    +" lavn-window-nested="+s.nested
                    +" lavn-window-unscoped="+s.unscoped
                    +" OUTER_INDEX_NOT_LEDj_INNER_INDEX");
        }
    }

    /**
     * Install read-only hook on the CONCRETE original SampleStream method
     * only once an exact Ledj.a map/array witness has selected this stream.
     * Hooking abstract T U Q interface methods cannot demonstrate that a
     * renderer called a concrete implementation. This also avoids a broad
     * publisher class scan. No buffer, media ID or URL is inspected.
     */
    private synchronized void hookSelectedSampleStreamRead(Object stream) {
        if(selectedReadContract==null || selectedConcreteReadsHooked.size()>=24)
            return;
        Method method=selectedReadContract.exactConcreteRead(stream);
        if(method==null || selectedConcreteReadsHooked.contains(method))return;
        try {
            hook(method)
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> {
                    Object original=chain.proceed();
                    if(original instanceof Integer) {
                        try {
                            selectedChildWitness.streamReadReturned(
                                    chain.getThisObject(),(Integer)original);
                            safeFactoryScopedCandidateLog();
                            NativeActiveChildSelectionWitness.Snapshot s=
                                    selectedChildWitness.snapshot();
                            int count=s.selectedReadBufferStatus+
                                    s.selectedReadFormatStatus;
                            if(count==1 || count%100==0)
                                log(Log.INFO,TAG,
                                    "observer: selected-samplestream-read-return"
                                    +" minus4-eos-unknown="+s.selectedReadBufferStatus
                                    +" minus5-format="+s.selectedReadFormatStatus
                                    +" rejected="+s.selectedReadRejected
                                    +" NO_RENDERER_OR_DATASOURCE_JOIN");
                        } catch(Throwable ignored) {}
                    }
                    return original;
                });
            selectedConcreteReadsHooked.add(method);
        } catch(Throwable ignored) {
            // Unsupported concrete original implementation stays UNKNOWN.
        }
    }

    private void safeSelectedChildLog() {
        NativeActiveChildSelectionWitness.Snapshot s=selectedChildWitness.snapshot();
        int total=s.selectedChildStructural+s.selectedChildRejected;
        if(total==1 || total%20==0) {
            Log.i(TAG,"observer: gdj-period-bound="+s.periodBound
                    +" gdj-period-reject="+s.periodRejected
                    +" gdj-period-ambiguous="+s.periodAmbiguous
                    +" ledj-selected-inner-child="+s.selectedChildStructural
                    +" ledj-selected-current-source="+s.selectedChildCurrent
                    +" ledj-child-rejected="+s.selectedChildRejected
                    +" ledj-child-conflict="+s.selectedChildConflict
                    +" ledj-concrete-stream-ref="+s.selectedStreamBound
                    +" ledj-stream-rebound-conflict="+s.selectedStreamConflicts
                    +" read-return-minus4-eos-unknown="+s.selectedReadBufferStatus
                    +" read-return-minus5-format="+s.selectedReadFormatStatus
                    +" read-rejected="+s.selectedReadRejected
                    +" NO_AUDIO_RENDERER_NO_DECODER_PROOF");
        }
    }

    private void safeCurrentSourceLog() {
        NativeCurrentSourceIdentityWitness.Snapshot s=currentSourceWitness.snapshot();
        int total=s.starts+s.queueCalls+s.factoryBuilderCalls;
        if(total==1 || total%20==0) {
            Log.i(TAG,"observer: setter-router-only starts="+s.starts
                    +" exact-nested-router="+s.uniqueRouterLinks
                    +" wrong-or-ambiguous="+s.ambiguous
                    +" setter-throws="+s.setterThrown
                    +" setter-engine-match="+s.setterEngineMatched
                    +" setter-engine-missing="+s.setterEngineMissing
                    +" setter-engine-changed="+s.setterEngineChanged
                    +" M0-same-wzi-ref="+s.getterSameReference
                    +" M0-different-wzi-ref="+s.getterDifferentReference
                    +" M0-normalized-wzi-ref="+s.getterNormalizedReference
                    +" router-direct-wzi="+s.directRouterWzi
                    +" router-rebuilt-wzi="+s.rebuiltRouterWzi
                    +" router-ambiguous-wzi="+s.ambiguousRouterWzi
                    +" source-wzi-exact="+s.compositeWziMatched
                    +" source-wzi-rejected="+s.compositeWziRejected
                    +" provider-child0-bound="+s.providerChildBound
                    +" provider-child0-missing="+s.providerChildMissing
                    +" provider-child0-ambiguous="+s.providerChildAmbiguous
                    +" M0-unbound="+s.getterUnbound
                    +" queue-same-engine="+s.queueSameEngine
                    +" queue-selected-exact-wzi="+s.queueSelectedExact
                    +" queue-list-seen="+s.queuePayloadSeen
                    +" queue-list-rejected="+s.queuePayloadRejected
                    +" queue-other-engine="+s.queueOtherEngine
                    +" queue-unbound="+s.queueUnbound
                    +" factory-builder-calls="+s.factoryBuilderCalls
                    +" factory-builder-null-args="+s.factoryBuilderNullArgs
                    +" factory-builder-null-results="+s.factoryBuilderNullResults
                    +" factory-builder-throws="+s.factoryBuilderThrown
                    +" NO_SELECTED_TRACK_NO_AUDIO_PROOF");
        }
    }

    private void safeSourceDispatchLog() {
        NativeSourceDispatchWitness.Snapshot s=sourceDispatch.snapshot();
        int total=s.factories+s.lifecycleCalls+s.removals;
        if(total==1 || total%20==0) {
            Log.i(TAG,"observer: source identity-only factories="+s.factories
                    + " t-calls="+s.lifecycleCalls
                    + " same-instance-factory-t="+s.matchedCalls
                    + " direct-Lero-constructors="+s.constructors
                    + " constructor-to-t="+s.constructedTCalls
                    + " factory-to-t="+s.factoryTCalls
                    + " nested-ocv-ero="+s.parentChildLinks
                    + " same-owner-complete-reader="+s.parentOwnerReaderCompletions
                    + " unmatched="+s.unmatchedCalls
                    + " removes="+s.removals
                    + " unknown="+s.rejectedUnknown
                    + " NOT player selected / NOT decoder prepare");
        }
    }

    /**
     * Read-only execution nesting for the concrete signed Lmb4.a() and Lha4
     * open/read/close implementation. Unlike static DEX co-occurrence, this
     * observes real method invocations within ONE reader call on ONE thread.
     * It is still not a current audible track/selected decoder proof.
     *
     * Never reads DataSpec, byte[] data, URL, track/edition or authentication.
     * No mutation and no second playback instance.
     */
    private synchronized void armReaderExecutionWitness(ClassLoader loader){
        if(!readerMethodHooked){
            try {
                Method reader=HookSpec.findReaderExecution(loader);
                hook(reader)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object receiver=chain.getThisObject();
                            NativeReaderExecutionWitness.Scope scope=
                                    readerExecution.begin(receiver);
                            try {
                                Object result=chain.proceed();
                                boolean full=readerExecution.finish(scope,true);
                                if(full) {
                                    try {
                                        sourceDispatch.onCompletedReader(
                                                receiver,SystemClock.elapsedRealtime());
                                    }catch(Throwable ignored){}
                                }
                                safeReaderExecutionLog();
                                return result;
                            }catch(Throwable ex){
                                readerExecution.finish(scope,false);
                                throw ex;
                            }
                        });
                readerMethodHooked=true;
            }catch(Throwable ignored){
                log(Log.WARN,TAG,"observer: exact Lmb4.a unavailable");
            }
        }
        for(String operation:new String[]{"b","read","close"}){
            if(readerSourceMethodsHooked.contains(operation))continue;
            try{
                Method method=HookSpec.findReaderSourceMethod(loader,operation);
                hook(method)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result=chain.proceed();
                            try {
                                Object receiver=chain.getThisObject();
                                if("b".equals(operation))readerExecution.open(receiver);
                                else if("read".equals(operation)
                                        &&result instanceof Integer
                                        &&((Integer)result)>0)
                                    readerExecution.positiveRead(receiver);
                                else if("close".equals(operation))
                                    readerExecution.close(receiver);
                            }catch(Throwable ignored){}
                            return result;
                        });
                readerSourceMethodsHooked.add(operation);
            }catch(Throwable ignored){
                log(Log.WARN,TAG,"observer: one exact Lha4 method unavailable");
            }
        }
        Log.i(TAG,"observer: reader chain methods="+readerSourceMethodsHooked.size()
                + " reader=" + readerMethodHooked + " NOT decoder ownership");
    }

    private void safeReaderExecutionLog(){
        try{
            NativeReaderExecutionWitness.Snapshot s=readerExecution.snapshot();
            if(s.readers==1 || s.readers%20==0){
                NativeSourceDispatchWitness.Snapshot link=sourceDispatch.snapshot();
                Log.i(TAG,"observer: reader executions="+s.readers
                        + " full-invocation-open-read-close="+s.fullSameSource
                        + " exceptions="+s.threw
                        + " factory-Lero-to-reader-full-chain="+link.completedReaderChains
                        + " ambiguous-unmatched="+link.unmatchedReaders
                        + " NOT selected live track / NOT decoder prepare");
            }
        }catch(Throwable ignored){}
    }

    /**
     * Platform-only read-only witness inspired by the open-source YaMusicLsposed
     * MediaSession.setMetadata hook (Windyx0, MIT-licensed), implemented anew.
     * Scope is enforced by the exact Yandex app version gate in onAttached.
     *
     * No titles, artists, IDs, URLs, durations, MediaMetadata fields, album art,
     * queues, or user data are read. No second player and no source mutation.
     * This ONLY proves that the host process publishes platform metadata,
     * NOT that any particular FileInfo request is the audible track.
     */
    private synchronized void armPlatformMetadataWitness() {
        if (metadataHooked) return;
        try {
            Method method = MediaSession.class.getDeclaredMethod(
                    "setMetadata", MediaMetadata.class);
            hook(method)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed();
                        NativeEventOrderProbe.Verdict temporalOrder =
                                eventOrder.onMetadata(SystemClock.elapsedRealtime());
                        safeCount("platform-media-metadata-update", metadataUpdates);
                        int count = metadataUpdates.get();
                        if (count == 1 || count % 20 == 0) {
                            // Only broad sequence category and aggregate count.
                            NativeEventOrderProbe.Snapshot totals = eventOrder.snapshot();
                            Log.i(TAG, "observer: temporal-only aggregate single="
                                    + totals.oneSourceWindows + " ambiguous="
                                    + totals.ambiguousWindows + " no-source="
                                    + totals.noSourceWindows + " clock-reset="
                                    + totals.clockDiscontinuities + " metadata-updates="
                                    + totals.metadataCallbacks + " last-category="
                                    + temporalOrder.name());
                        }
                        return result;
                    });
            metadataHooked = true;
            log(Log.INFO, TAG, "observer: platform metadata witness armed; counts only");
        } catch (Throwable ignored) {
            // A missing platform hook must not prevent native FileInfo observation.
            log(Log.WARN, TAG, "observer: platform metadata witness unavailable");
        }
    }

    /**
     * Exact-host read-only playback-state observation. Only the public Android
     * integer enum is read; no metadata, song ID, position, URL, audio or queue.
     * Multiple MediaSessions/user pause may cause misleading aggregate events.
     */
    private synchronized void armPublishedPlaybackStateWitness() {
        if (playbackStateHooked) return;
        try {
            Method method = MediaSession.class.getDeclaredMethod(
                    "setPlaybackState", PlaybackState.class);
            hook(method)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed();
                        try {
                            List<Object> args = chain.getArgs();
                            if (args != null && args.size() == 1
                                    && args.get(0) instanceof PlaybackState) {
                                int publishedEnum = ((PlaybackState) args.get(0)).getState();
                                NativePlaybackStateProbe.Snapshot totals =
                                        publishedState.onPublishedState(
                                                publishedEnum, SystemClock.elapsedRealtime());
                                int n = publishedStateUpdates.incrementAndGet();
                                if (n == 1 || n % 20 == 0) {
                                    Log.i(TAG, "observer: published-playback aggregate reports="
                                            + totals.reports + " transitions=" + totals.transitions
                                            + " rapid-play-pause=" + totals.pausesSoonAfterPlay
                                            + " rapid-pause-play=" + totals.playsSoonAfterPause
                                            + " buffer-pause=" + totals.buffersThenPauses
                                            + " buffering=" + totals.reportedBufferings
                                            + " errors=" + totals.reportedErrors
                                            + " clock-reset=" + totals.timeResets);
                                }
                            }
                        } catch (Throwable ignored) {
                            // An observer cannot break the original state setter.
                        }
                        return result;
                    });
            playbackStateHooked = true;
            log(Log.INFO, TAG, "observer: published playback-state witness armed; counts only");
        } catch (Throwable ignored) {
            log(Log.WARN, TAG, "observer: published playback-state witness unavailable");
        }
    }

    private void safeCount(String kind, AtomicInteger counter) {
        try {
            int n = counter.incrementAndGet();
            // Count only, throttled. No account, source URL, trackId, key, or timestamp.
            if (n == 1 || n % 20 == 0) {
                String category = "platform-media-metadata-update".equals(kind)
                        ? " metadata update count=" : " file-info conversion count=";
                log(Log.INFO, TAG, "observer: " + kind + category + n);
                Log.i(TAG, "observer: " + kind + category + n);
            }
        } catch (Throwable ignored) {
            // Logging/observer failures can never interfere with Yandex.
        }
    }

    /**
     * Export only bounded counters and hook-registration states to the
     * existing CELIKOM diagnostic panel. No object identities, track data,
     * URLs, metadata, credentials or audio bytes leave this process.
     */
    public static String[] diagnosticSummary() {
        NativeHookEntry n = liveInstance;
        if (n == null) {
            return new String[] {
                "event=NATIVE_170GPR_OBSERVER;origin=MODULE;error=NOT_LOADED;thread=OTHER"
            };
        }
        NativeCurrentSourceIdentityWitness.Snapshot c = n.currentSourceWitness.snapshot();
        NativeSourceDispatchWitness.Snapshot d = n.sourceDispatch.snapshot();
        NativeReaderExecutionWitness.Snapshot r = n.readerExecution.snapshot();
        NativeOwnerConstructionWitness.Snapshot o = n.ownerConstruction.snapshot();
        NativeActiveChildSelectionWitness.Snapshot child = n.selectedChildWitness.snapshot();
        NativeKc6ReadWitness.Snapshot source = n.kc6ReadWitness.snapshot();
        return new String[] {
            "event=NATIVE_170GPR_OBSERVER;origin=HOOKS;error=ATTACH_" +
                (n.attachHooked ? "YES" : "NO") + "_TARGET_" +
                (n.targetHooked ? "YES" : "NO") + "_METADATA_" +
                (n.metadataHooked ? "YES" : "NO") + "_PLAYBACK_STATE_" +
                (n.playbackStateHooked ? "YES" : "NO") + ";thread=OTHER",
            "event=NATIVE_170GPR_IDENTITY;origin=COUNTERS;error=SETTER_" +
                c.starts + "_NESTED_ROUTER_" + c.uniqueRouterLinks +
                "_AMBIGUOUS_" + c.ambiguous + "_SETTER_THROW_" + c.setterThrown +
                "_M0_SAME_" + c.getterSameReference + "_M0_DIFFERENT_" +
                c.getterDifferentReference + "_M0_UNBOUND_" + c.getterUnbound +
                "_QUEUE_SAME_ENGINE_" + c.queueSameEngine + "_QUEUE_OTHER_ENGINE_" +
                c.queueOtherEngine + "_QUEUE_UNBOUND_" + c.queueUnbound +
                "_FACTORY_BUILDER_" + c.factoryBuilderCalls +
                "_FACTORY_NULL_ARGS_" + c.factoryBuilderNullArgs +
                "_FACTORY_NULL_RESULTS_" + c.factoryBuilderNullResults +
                "_FACTORY_THREW_" + c.factoryBuilderThrown + ";thread=OTHER",
            "event=NATIVE_170GPR_SOURCE_DISPATCH;origin=COUNTERS;error=FACTORIES_" +
                d.factories + "_LIFECYCLE_" + d.lifecycleCalls + "_MATCHED_" +
                d.matchedCalls + "_UNMATCHED_" + d.unmatchedCalls +
                "_CONSTRUCTORS_" + d.constructors + "_CONSTRUCTOR_T_" +
                d.constructedTCalls + "_FACTORY_T_" + d.factoryTCalls +
                "_READER_CHAINS_" + d.completedReaderChains +
                "_OWNER_CHILD_" + d.parentChildLinks + "_OWNER_READERS_" +
                d.parentOwnerReaderCompletions + "_AMBIGUOUS_" +
                d.ambiguousParentLinks + ";thread=OTHER",
            "event=NATIVE_170GPR_READER;origin=COUNTERS;error=READERS_" +
                r.readers + "_COMPLETED_" + r.completed + "_THREW_" + r.threw +
                "_OPEN_" + r.openWithin + "_POSITIVE_READ_" +
                r.positiveReadWithin + "_CLOSE_" + r.closeWithin +
                "_FULL_SAME_SOURCE_" + r.fullSameSource +
                "_OUTSIDE_OPEN_" + r.openOutside + "_OUTSIDE_READ_" +
                r.readOutside + "_OUTSIDE_CLOSE_" + r.closeOutside +
                "_MISMATCH_" + r.receiverMismatch + ";thread=OTHER",
            "event=NATIVE_170GPR_OWNER;origin=COUNTERS;error=ENTERS_" +
                o.enters + "_SUCCESS_" + o.successes + "_FAILURES_" +
                o.failures + "_EXACT_PAIRS_" + o.exactPairs +
                "_MULTIPLE_CHILDREN_" + o.multipleChildren +
                "_ORPHAN_CONSTRUCTORS_" + o.orphanConstructors +
                "_BAD_FRAMES_" + o.badFrames + ";thread=OTHER",
            "event=NATIVE_170GPR_SELECTED_PERIOD_DATASOURCE;origin=COUNTERS;error=" +
                "FACTORY_SCOPED_CANDIDATE_" +
                n.factoryScopedSourceCandidates.get() +
                "_EXACT_LKRO_KG8_PERIOD_" +
                n.exactSelectedPeriodKg8Candidates.get() +
                "_SELECTED_READ_MINUS4_EOS_UNKNOWN_" +
                child.selectedReadBufferStatus +
                "_SELECTED_READ_MINUS5_FORMAT_" +
                child.selectedReadFormatStatus +
                "_KG8_POSITIVE_UNJOINED_" +
                source.positiveReads +
                "_AUDIO_DECODER_UNVERIFIED;thread=OTHER"
        };
    }

}
