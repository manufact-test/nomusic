# BETA114: concrete Call-instance response ABI and exact Retrofit body delivery.
#!/usr/bin/env python3
"""JVM regression tests for the exact publisher Retrofit proxy and FileInfo grant cache contract."""
import pathlib
import subprocess
import tempfile
import unittest

BASE = pathlib.Path(__file__).resolve().parents[1]
MODULE = BASE / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
TESTS = BASE / "tests/src"
HOOK = MODULE / "ExitCallsiteWitness.java"


class IssuerProxyContractTest(unittest.TestCase):
    def test_real_java_proxy_shapes_on_jvm(self):
        sources = [
            MODULE / "PublisherTrackIdProxyContract.java",
            TESTS / "retrofit2/http/Query.java",
            TESTS / "retrofit2/http/Path.java",
            TESTS / "Vz8.java",
            TESTS / "fj7.java",
            TESTS / "ObfuscatedPublisherApis.java",
            TESTS / "pro/celikom/a1exitwitness/PublisherTrackIdProxyContractTest.java",
        ]
        sources.extend([
            MODULE / "FckResponseConstructorContract.java",
            MODULE / "FckOkHttpCallContract.java",
            MODULE / "FckResponseBodyContract.java",
            TESTS / "retrofit2/Call.java",
            TESTS / "okhttp3/Response.java",
            TESTS / "okhttp3/ResponseBody.java",
            TESTS / "retrofit2/Response.java",
            TESTS / "pro/celikom/a1exitwitness/FckResponseConstructorContractTest.java",
            TESTS / "pro/celikom/a1exitwitness/FckOkHttpCallContractTest.java",
            TESTS / "pro/celikom/a1exitwitness/FckResponseBodyContractTest.java",
            MODULE / "CelikoFileInfoResponsePatcher.java",
            MODULE / "CelikoCipherPassthrough.java",
            MODULE / "FileInfoGrantCache.java",
            TESTS / "pro/celikom/a1exitwitness/FileInfoGrantCacheTest.java",
            MODULE / "NativeTrackIdBetaPolicy.java",
            MODULE / "NativeFileInfoReplacementPolicy.java",
            BASE / "app/src/main/java/pro/celikom/yandex/nativehooklab/NativeGrantContract.java",
            TESTS / "pro/celikom/a1exitwitness/CelikoFileInfoResponsePatcherTest.java",
            TESTS / "pro/celikom/a1exitwitness/CelikoCipherPassthroughTest.java",
            TESTS / "pro/celikom/a1exitwitness/NativeFileInfoReplacementPolicyTest.java",
        ])
        with tempfile.TemporaryDirectory(prefix="celikom-issuer-proxy-jvm-") as tmp:
            subprocess.run(
                ["javac", "--release", "17", "-d", tmp, *map(str, sources)],
                check=True, text=True,
            )
            result = subprocess.run(
                ["java", "-cp", tmp,
                 "pro.celikom.a1exitwitness.PublisherTrackIdProxyContractTest"],
                check=True, capture_output=True, text=True,
            )
            self.assertIn(
                "ISSUER_PROXY_INHERITED_DECLARED_ANNOTATION_CLASSLOADER_PASS",
                result.stdout,
            )
            response_contract = subprocess.run(
                ["java", "-cp", tmp,
                 "pro.celikom.a1exitwitness.FckResponseConstructorContractTest"],
                check=True, capture_output=True, text=True,
            )
            self.assertIn("FCK_RESPONSE_ALL_DECLARED_CONSTRUCTORS_SELECTED_PASS",
                          response_contract.stdout)
            call_contract = subprocess.run(
                ["java", "-cp", tmp,
                 "pro.celikom.a1exitwitness.FckOkHttpCallContractTest"],
                check=True, capture_output=True, text=True,
            )
            self.assertIn("FCK_OKHTTP_PARSE_RESPONSE_CONTRACT_PASS",
                          call_contract.stdout)
            body_contract = subprocess.run(
                ["java", "-cp", tmp,
                 "pro.celikom.a1exitwitness.FckResponseBodyContractTest"],
                check=True, capture_output=True, text=True,
            )
            self.assertIn("FCK_RESPONSE_BODY_ABI_PASS", body_contract.stdout)
            patch_contract = subprocess.run(
                ["java", "-cp", tmp,
                 "pro.celikom.a1exitwitness.CelikoFileInfoResponsePatcherTest"],
                check=True, capture_output=True, text=True,
            )
            self.assertIn("CELIKOM_FILEINFO_RESPONSE_REPLACEMENT_PASS",
                          patch_contract.stdout)
            cipher_contract = subprocess.run(
                ["java", "-cp", tmp,
                 "pro.celikom.a1exitwitness.CelikoCipherPassthroughTest"],
                check=True, capture_output=True, text=True,
            )
            self.assertIn("CELIKOM_CIPHER_PASSTHROUGH_SHAPES_PASS",
                          cipher_contract.stdout)
            fileinfo_grant_contract = subprocess.run(
                ["java", "-cp", tmp,
                 "pro.celikom.a1exitwitness.NativeFileInfoReplacementPolicyTest"],
                check=True, capture_output=True, text=True,
            )
            self.assertIn("CELIKOM_FILEINFO_ANY_TRACKID_SIGNED_GRANT_PASS",
                          fileinfo_grant_contract.stdout)
            cache_contract = subprocess.run(
                ["java", "-cp", tmp,
                 "pro.celikom.a1exitwitness.FileInfoGrantCacheTest"],
                check=False, capture_output=True, text=True,
            )
            self.assertEqual(
                cache_contract.returncode, 0,
                cache_contract.stdout + "\\n" + cache_contract.stderr,
            )
            self.assertIn("CELIKOM_FILEINFO_PER_TRACK_GRANT_CACHE_PASS",
                          cache_contract.stdout)

    def test_android_resolve_matches_extension_audio_format_contract(self):
        owner = (MODULE / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
        warm_start=owner.index("void warmFromPublisherTrackId(")
        warm_end=owner.index("NativeOwnerControlPlane(Context",warm_start)
        warm_method=owner[warm_start:warm_end]
        self.assertIn("audio_formats=mp3&service=yandex&track_id=", warm_method)
        self.assertIn("audio_formats=mp3,m4a&service=yandex&track_id=", owner)
        self.assertIn("grantForFileInfoResponse(String publisherTrackId)", owner)
        self.assertIn("private static boolean approvedAudio(JSONObject response)", owner)
        self.assertIn('"audio/mp4".equals(mime)', owner)
        self.assertIn("private static boolean verifyAudioRange(String url,String mimeType)", owner)
        self.assertIn("head[4]=='f' && head[5]=='t' && head[6]=='y' && head[7]=='p'", owner)
        self.assertIn("if(!approvedAudio(resolved))return;", owner)
        self.assertNotIn('!"audio/mpeg".equals(resolved.optString("mime_type"))', owner)
        self.assertNotIn("verifyMpegRange", owner)
        policy = (MODULE / "NativeTrackIdBetaPolicy.java").read_text(encoding="utf-8")
        for marker in ("OWNER_RESOLVE_NOT_FOUND", "OWNER_RESOLVE_NOT_ENTITLED",
                       "OWNER_RESOLVE_UNSUPPORTED_MIME", "OWNER_RESOLVE_MPEG",
                       "OWNER_RESOLVE_MP4", "SIGNED_AUDIO_READY"):
            self.assertIn(marker, policy)

    def test_fileinfo_replacement_uses_exact_request_id_and_signed_grant(self):
        owner = (MODULE / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
        warm_start = owner.index("void warmFromPublisherTrackId(")
        warm_end = owner.index("NativeOwnerControlPlane(Context", warm_start)
        warm = owner[warm_start:warm_end]
        self.assertIn("NativeFileInfoReplacementPolicy.allowsTrackId(originalTrackId)", warm)
        self.assertNotIn("NativeTrackIdBetaPolicy.allows(", warm)
        self.assertIn("readFileInfoTrialGrant(originalTrackId,result)", warm)
        self.assertIn("validFileInfoTrialGrant(originalTrackId,grant)", warm)
        grant_start = owner.index("NativeGrantContract.Grant grantForFileInfoResponse(")
        grant_end = owner.index("NativeOwnerControlPlane(Context", grant_start)
        response_grant = owner[grant_start:grant_end]
        self.assertIn("NativeFileInfoReplacementPolicy.allowsTrackId(publisherTrackId)",
                      response_grant)
        self.assertIn("NativeFileInfoReplacementPolicy.signedGrant(", response_grant)
        self.assertIn("fileInfoGrantCache.get(", response_grant)
        self.assertIn("fileInfoGrantCache.pending(", response_grant)
        self.assertIn("FILEINFO_RESPONSE_NO_PENDING", response_grant)
        self.assertIn("if(pending==null)", response_grant)
        self.assertIn(
            "warmFileInfoGrantFromPublisherTrackId(publisherTrackId)", response_grant
        )
        self.assertLess(
            response_grant.index("warmFileInfoGrantFromPublisherTrackId(publisherTrackId)"),
            response_grant.index("pending.await(3000L,TimeUnit.MILLISECONDS)"),
            "response must start the exact-ID prefetch before waiting or returning a miss",
        )
        self.assertNotIn("warmGrant", response_grant)
        self.assertNotIn("NativeTrackIdBetaPolicy.allows(", response_grant)
        fileinfo_prefetch_start = owner.index("void warmFileInfoGrantFromPublisherTrackId(")
        fileinfo_prefetch_end = owner.index("NativeGrantContract.Grant grantForFileInfoResponse(", fileinfo_prefetch_start)
        fileinfo_prefetch = owner[fileinfo_prefetch_start:fileinfo_prefetch_end]
        self.assertIn("fileInfoGrantCache.acquire(", fileinfo_prefetch)
        self.assertIn("fileInfoGrantCache.complete(", fileinfo_prefetch)
        self.assertIn("fileInfoGrantCache.fail(", fileinfo_prefetch)
        self.assertIn("fileInfoNetwork.execute(", fileinfo_prefetch)
        self.assertNotIn("latestPrefetch", fileinfo_prefetch)
        self.assertIn("private final FileInfoGrantCache<NativeGrantContract.Grant> fileInfoGrantCache", owner)
        self.assertIn("private final ExecutorService fileInfoNetwork=Executors.newFixedThreadPool(3)", owner)
        self.assertIn("CountDownLatch", owner)
        self.assertIn("pending.await(3000L,TimeUnit.MILLISECONDS)", owner)
        policy = (MODULE / "NativeFileInfoReplacementPolicy.java").read_text(encoding="utf-8")
        self.assertIn("NativeGrantContract.isExactTrackId(trackId)", policy)
        self.assertIn("NativeGrantContract.isAcceptable(", policy)
        self.assertIn('if (!"audio/mpeg".equals(mime)) return null;', policy)

    def test_runtime_hook_uses_exact_proxy_shape_and_original_handler_once(self):
        code = HOOK.read_text(encoding="utf-8")
        start = code.index("private synchronized void hookConcretePublisherTrackIdProxy(")
        end = code.index("private synchronized void installPublisherTrackIdProxyWitness(", start)
        selection = code[start:end]
        self.assertIn("PublisherTrackIdProxyContract.inspect(", selection)
        self.assertIn("ISSUER_HANDLER_ARGS_PRESENT", selection)
        self.assertIn("ISSUER_HANDLER_ARGS_MISSING", selection)
        self.assertIn("ISSUER_PROCESSING_EXCEPTION", selection)
        stage = (MODULE / "StageBAudioEvidence.java").read_text(encoding="utf-8")
        for marker in (
            "ISSUER_VALUE_NULL", "ISSUER_VALUE_NONNUMERIC",
            "ISSUER_VALUE_TARGET_ALLOWLISTED",
            "ISSUER_VALUE_KNOWN_OTHER_VERSION",
            "ISSUER_VALUE_OTHER_NUMERIC", "ISSUER_VALUE_SCOPE_PRESENT",
            "ISSUER_VALUE_SCOPE_ABSENT",
        ):
            self.assertIn(marker, stage)
        self.assertIn('else if("38436680".equals(id))', stage)
        for marker in ("noteUnscopedPublisherId(id)",
                       "issuerTicketMatchesCreator(birth)",
                       "ISSUER_ASYNC_CREATOR_BOUND",
                       "issuerClock.getAsLong()"):
            self.assertIn(marker, stage)
        self.assertNotIn("NativeTrackIdBetaPolicy.allows(\"38436680\")", stage)

        self.assertIn("inspection.proxyInterfacesMatchRequested", selection)
        self.assertIn("inspection.apiImplemented", selection)
        self.assertNotIn("issuerApi.getDeclaredMethods()", selection)

        intercept_start = selection.index("hook(concrete).setExceptionMode")
        intercept_end = selection.index(
            "private synchronized void installFckFileInfoResponseWitness",
            intercept_start,
        )
        intercept = selection[intercept_start:intercept_end]
        self.assertEqual(intercept.count("chain.proceed()"), 1)
        self.assertIn(
            "Object callResult = chain.proceed(); // original Retrofit handler ONCE",
            intercept,
        )
        self.assertIn('installFckOkHttpCallParseResponseWitness(', intercept)
        self.assertIn('callResult, "RETROFIT_CALL_INSTANCE"', intercept)
        self.assertIn("return callResult;", intercept)
        self.assertNotIn("handler.invoke(", intercept)
        policy = (MODULE / "NativeTrackIdBetaPolicy.java").read_text(encoding="utf-8")
        self.assertIn("recordProxyShape(", policy)
        self.assertIn("proxyShapeSummary()", policy)
        self.assertIn("NativeTrackIdBetaPolicy.proxyShapeSummary()", code)

    def test_cipher_hooks_are_scoped_to_the_marker_key(self):
        code=HOOK.read_text(encoding="utf-8")
        self.assertIn("private synchronized void installFckCipherPassthroughHooks()",code)
        self.assertIn("installFckCipherPassthroughHooks();",code)
        start=code.index("private synchronized void installFckCipherPassthroughHooks()")
        end=code.index("private synchronized void installFckFileInfoResponseWitness(",start)
        method=code[start:end]
        for marker in (
            "javax.crypto.Cipher.class.getDeclaredMethods()",
            "java.security.Key.class.isAssignableFrom(parameterTypes[1])",
            "CelikoCipherPassthrough.isMarkerKey(encoded)",
            "CelikoCipherPassthrough.tryPassThrough(",
            "FCK_PASSTHROUGH_CIPHERS.put(cipher,Boolean.TRUE)",
            "FCK_PASSTHROUGH_CIPHERS.remove(cipher)",
            "fckCipherHooksReady=fckCipherInitHooksRegistered.get()>0",
        ):
            self.assertIn(marker,method)
        self.assertIn("return chain.proceed();",method)
        self.assertIn("private volatile boolean fckCipherHooksReady;",code)
        self.assertIn("event=AUDIO_FCK_CIPHER_PASSTHROUGH;origin=EXPORT_SUMMARY;error=",code)
        self.assertIn("SOURCE_FIRST_BATCH_READ_ONLY = true",code)
        self.assertNotIn("enableOneOwner2010NativeExoTrial()",code)

    def test_fck_response_hook_covers_each_distinct_runtime_loader(self):
        code = HOOK.read_text(encoding="utf-8")
        start = code.index("private synchronized void installFckFileInfoResponseWitness(")
        end = code.index("private synchronized void installFckResponseBodyGetterWitness(", start)
        method = code[start:end]
        self.assertIn("FckResponseConstructorContract.matchingConstructors(response)", method)
        self.assertIn("CelikoFileInfoResponsePatcher.hasFileInfoCandidate(argument)", method)
        self.assertIn("fckRawResponseUrlText(argument)", method)
        self.assertIn("for (Class<?> hooked : fckResponseHookedClasses)", method)
        self.assertIn("if (hooked == response) return;", method)
        self.assertIn("fckResponseHookedClasses.add(response)", method)
        self.assertIn("private volatile boolean fckResponseConstructorHookReady;", code)
        self.assertIn("private volatile boolean fckResponsePinnedHost;", code)
        self.assertNotIn("fckResponseConstructorHookReady ||", method)

        proxy_start = code.index("private synchronized void hookConcretePublisherTrackIdProxy(")
        proxy_end = code.index("private synchronized void installFckFileInfoResponseWitness(", proxy_start)
        proxy = code[proxy_start:proxy_end]
        self.assertIn('installFckFileInfoResponseWitness(handlerLoader, "RETROFIT_HANDLER_LOADER")', proxy)
        self.assertIn('installFckFileInfoResponseWitness(returnLoader, "RETROFIT_CALL_LOADER")', proxy)
        self.assertIn('installFckFileInfoResponseWitness(apiLoader, "RETROFIT_API_LOADER")', proxy)
        self.assertIn('installFckFileInfoResponseWitness(requestedProxyLoader, "RETROFIT_PROXY_LOADER")', proxy)
        self.assertIn('callResult, "RETROFIT_CALL_INSTANCE"', proxy)
        self.assertNotIn("if (!fckResponseConstructorHookReady)", proxy)

        api_start = code.index("private synchronized void installFckFileInfoResponseWitnessFromApi(")
        api_end = code.index("private synchronized void installFckFileInfoResponseWitness(", api_start)
        api_method = code[api_start:api_end]
        self.assertIn('installFckFileInfoResponseWitness(appLoader, "RETROFIT_APP_LOADER")', api_method)
        self.assertIn('installFckFileInfoResponseWitness(apiLoader, "RETROFIT_API_LOADER")', api_method)
        self.assertIn('returnType.getClassLoader(), "RETROFIT_CALL_LOADER")', api_method)
        self.assertNotIn("if (fckResponseConstructorHookReady) return;", api_method)
        self.assertIn("installFckFileInfoResponseWitnessFromApi(loader)", code)
        self.assertIn('returnType.getName()', code)
        self.assertIn('Class.forName("retrofit2.Response", false, loader)', method)
        self.assertNotIn('Class.forName("retrofit2.OkHttpCall"', code)
        self.assertIn('event=AUDIO_FCK_RESPONSE_HOOK;origin=EXPORT_SUMMARY;error=', code)
        self.assertIn('event=AUDIO_FCK_RESPONSE_OBSERVATIONS;origin=EXPORT_SUMMARY;error=', code)
        self.assertIn('fckFileInfoResponseEvents.get()', code)
        self.assertIn('private Uri saveDiagnosticReportToDownloads(Context context)', code)
        self.assertNotIn('private static Uri saveDiagnosticReportToDownloads(Context context)', code)
        self.assertNotIn('Class.forName("okhttp3.Response"', method)
        self.assertNotIn('Class.forName("okhttp3.ResponseBody"', method)
        self.assertIn("hook(candidate).setExceptionMode", method)
        self.assertIn("Object rawResponse = null", method)
        self.assertIn("Object fallbackBody = null", method)
        self.assertIn("fckRawResponseUrlText(argument)", method)
        self.assertIn("isFckFileInfoUrl(candidateText)", method)
        self.assertIn("CelikoFileInfoResponsePatcher.hasFileInfoCandidate(argument)", method)
        self.assertIn("processFckFileInfoResponse(rawResponse, body, rawText", method)
        self.assertEqual(method.count("chain.proceed()"), 1)
        self.assertIn('emit("AUDIO_FCK_RESPONSE_HOOK", loaderOrigin,', method)
        self.assertIn("candidate.getParameterCount()", method)
        self.assertIn("candidateText", method)
        self.assertNotIn("Object rawResponse = chain.getArg(0)", method)
        self.assertIn("installFckResponseBodyGetterWitness(response, loaderOrigin)", method)

        body_start = code.index("private synchronized void installFckResponseBodyGetterWitness(")
        body_end = code.index("private synchronized void installFckOkHttpCallParseResponseWitness(", body_start)
        body_method = code[body_start:body_end]
        self.assertIn("FckResponseBodyContract.matchingBodyMethods(responseClass)", body_method)
        self.assertNotIn("getReturnType() != Object.class", body_method)

        parse_start = body_end
        parse_end = code.index("private void processFckRetrofitResponseObject(", parse_start)
        parse_method = code[parse_start:parse_end]
        self.assertIn("Object callInstance", parse_method)
        self.assertIn("FckOkHttpCallContract.matchingParseResponseMethodsForInstance(callInstance)", parse_method)
        self.assertIn("method.getReturnType().getClassLoader()", parse_method)

        self.assertIn('emit("AUDIO_FCK_REQUEST", "FILE_INFO_API",', code)
        self.assertIn('prefetchOwner.warmFileInfoGrantFromPublisherTrackId(', code)
        self.assertIn('nativeOwnerControl::warmFileInfoGrantFromPublisherTrackId', code)
        response_processing_start = code.index("private void processFckFileInfoResponse(")
        response_processing_end = code.index("private synchronized boolean markFckRawResponseProcessed(", response_processing_start)
        response_processing = code[response_processing_start:response_processing_end]
        self.assertIn('eligibleForAudioReplacement(', response_processing)
        self.assertIn('owner.grantForFileInfoResponse(trackId)', response_processing)
        self.assertNotIn(
            'owner.warmFileInfoGrantFromPublisherTrackId(trackId)', response_processing,
            "a response miss must not start its only prefetch after the grant lookup has returned",
        )
        self.assertIn('CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl)', response_processing)
        self.assertIn('fckFileInfoReplacementEvents.incrementAndGet()', response_processing)
        self.assertIn('onConfirmedOriginalFileInfoResponse(', response_processing)
        self.assertIn('originalResponseHttpCode(rawResponse)', response_processing)
        self.assertIn('emit("AUDIO_FCK_RESPONSE_JOIN", "RETROFIT_RESPONSE",', response_processing)
        self.assertIn('if (!eligible || body == null) {', response_processing)
        self.assertIn('BODY_NULL_ORIGINAL_FALLBACK', response_processing)
        self.assertIn('return;', response_processing)
        self.assertIn('markFckRawResponseProcessed(rawResponse)', response_processing)
        self.assertLess(
            response_processing.index('owner.grantForFileInfoResponse(trackId)'),
            response_processing.index('markFckRawResponseProcessed(rawResponse)'),
        )
        self.assertIn('emit("AUDIO_FCK_RESPONSE", "HTTP_STATUS"', response_processing)
        self.assertIn('emit("AUDIO_FCK_RESPONSE", "BODY_CLASS"', response_processing)
        self.assertIn('"FILEINFO_SHAPE"', code)
        self.assertIn('FckOkHttpCallContract.matchingParseResponseMethodsForInstance(callInstance)', code)
        self.assertIn('processFckRetrofitResponseObject(response', code)
        self.assertIn('emit("AUDIO_FCK_PARSE_RESPONSE_HOOK"', code)
        self.assertIn('emit("AUDIO_FCK_RESPONSE_BODY_HOOK"', code)
        self.assertNotIn('chain.setArg(', method)
        self.assertNotIn('chain.setResult(', method)


    def test_exact_creator_prefetch_uses_fileinfo_policy_before_response(self):
        evidence = (MODULE / "StageBAudioEvidence.java").read_text(encoding="utf-8")
        start = evidence.index("// Start the FileInfo grant prefetch from the exact original TCA creator key")
        end = evidence.index("// In the issuer-signed creator", start)
        warm = evidence[start:end]
        self.assertIn("fromExactTcaCreator", warm)
        self.assertIn("NativeGrantContract.isExactTrackId(key)", warm)
        self.assertNotIn("NativeTrackIdBetaPolicy.allows(key)", warm)
        self.assertIn("prefetch.warm(key)", warm)

        policy_test = (TESTS / "pro/celikom/a1exitwitness/NativeFileInfoReplacementPolicyTest.java").read_text(encoding="utf-8")
        self.assertIn("!NativeTrackIdBetaPolicy.allows(TRACK)", policy_test)
        self.assertIn("ANY_EXACT_NUMERIC_FILEINFO_TRACKID_ACCEPTED", policy_test)



if __name__ == "__main__":
    unittest.main()
