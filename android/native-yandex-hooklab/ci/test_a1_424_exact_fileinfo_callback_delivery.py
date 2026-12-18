"""A1-424: exact original Retrofit2 Call->Callback->Response rescue.

Tests source-level invariants only. HONOR50 audible CELIKOM is unverified.
No offsite references to private owner diagnostic or signed source data.
"""
import pathlib
import unittest

ROOT=pathlib.Path(__file__).resolve().parents[1]
P=ROOT/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
EXIT=(P/"ExitCallsiteWitness.java").read_text(encoding="utf-8")
CONTRACT=(P/"FckOkHttpCallContract.java").read_text(encoding="utf-8")
LINK=(P/"FileInfoCallResponseCorrelation.java").read_text(encoding="utf-8")

def body(start,end):
    return EXIT.split(start,1)[1].split(end,1)[0]

class ExactAsyncCallbackAudioCandidate(unittest.TestCase):
    def test_exact_signed_retrofit_call_abi_not_guessed_names(self):
        enqueue=CONTRACT.split(
            "static List<Method> matchingRetrofitEnqueueMethodsForInstance(",1
        )[1].split("static List<Method> matchingRetrofitExecuteMethodsForInstance(",1)[0]
        self.assertIn("uniqueOneObjectVoidApiMethod",enqueue)
        self.assertIn("candidate.getName().equals(callbackMethod.getName())",enqueue)
        callback=CONTRACT.split(
            "static List<Method> matchingRetrofitCallbackResponseMethodsForInstance(",1
        )[1]
        self.assertIn('"retrofit2.Response"',callback)
        self.assertIn('if (callback == null) return Collections.emptyList()',callback)

    def test_original_callback_and_exact_call_identity_retained_weak(self):
        self.assertIn("rememberRetrofitCallback(Object callback,",LINK)
        self.assertIn("requestForRetrofitCallback(Object callback)",LINK)
        self.assertIn("private final ArrayList<CallLink> retrofitCallbackLinks",LINK)
        self.assertIn("new WeakReference<>(call)",LINK)
        scope=body("private synchronized void installFckRetrofitCallResponseWitness(",
            "private synchronized void installFckRetrofitCallbackResponseWitness(")
        self.assertIn("rememberRetrofitCallback(exactCallback,request)",scope)
        self.assertIn("installFckRetrofitCallbackResponseWitness(",scope)
        self.assertIn("return chain.proceed();",scope)
        self.assertNotIn("chain.proceed(",scope.replace("chain.proceed()",""))

    def test_callback_rescue_runs_before_original_consumer(self):
        scope=body("private synchronized void installFckRetrofitCallbackResponseWitness(",
                   "private static Object exactFckFileInfoBodyAtCallback(")
        self.assertIn("requestForRetrofitCallback(originalCallback)",scope)
        self.assertIn("fileInfoRequestForCall(deliveredCall)",scope)
        self.assertIn("if(callRequest!=null && callRequest!=request)",scope)
        self.assertIn("rememberFileInfoResponseRequest(response,request)",scope)
        self.assertIn("responseId.equals(request.publisherTrackId)",scope)
        self.assertIn("exactFckFileInfoBodyAtCallback(response)",scope)
        self.assertIn("processFckFileInfoResponse(raw,body,rawText,",scope)
        self.assertIn('"EXACT_RETROFIT_CALLBACK",request);',scope)
        self.assertLess(scope.index('processFckFileInfoResponse(raw,body,rawText,'),
                        scope.index('return chain.proceed(); // original exactly once'))
        self.assertNotIn('return null; // suppress',scope)
        self.assertNotIn("chain.proceed(null)",scope)

    def test_body_selection_unique_and_read_only(self):
        scope=body("private static Object exactFckFileInfoBodyAtCallback(",
                   "private synchronized void installFckOkHttpCallFactoryWitness(")
        self.assertIn("FckResponseConstructorContract",scope)
        self.assertIn("hasFileInfoCandidate(value)",scope)
        self.assertIn("if(unique!=null && unique!=value)return null;",scope)
        self.assertIn("if(++scanned>24)return null;",scope)
        self.assertIn("field.get(response)",scope)
        self.assertNotIn("field.set(",scope)

    def test_original_owner_signed_gate_and_mode_preserved(self):
        scope=body("private void processFckFileInfoResponse(",
                   "private synchronized boolean markFckRawResponseProcessed(")
        self.assertIn("grantForFileInfoResponse(trackId);",scope)
        self.assertIn("if (ownerManualStopped) {",scope)
        self.assertIn("if (!eligible || body == null)",scope)
        self.assertIn("markFckRawResponseProcessed(rawResponse)",scope)
        self.assertIn("CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl);",scope)
        self.assertNotIn("if (!eligible || body == null || !joined)",scope)
        self.assertNotIn("launchOwnerFreshSourceReplay(",scope)
        self.assertNotIn("NativePublisherTransport.stop(",scope)
        self.assertNotIn("seekTo(",scope)
        self.assertNotIn("setNewSource(",scope)

if __name__=="__main__":
    unittest.main()
