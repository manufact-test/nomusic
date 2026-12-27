package pro.celikom.a1exitwitness;

import java.util.HashMap;
import java.util.Map;

public final class NativeSuggestionReceiptScopeTest {
    private static final class Memory implements NativeSuggestionReceiptScope.Preferences {
        final Map<String,String> values = new HashMap<>();
        @Override public String get(String key) { return values.get(key); }
        @Override public boolean put(String key,String status) {
            values.put(key,status);
            return true;
        }
        @Override public boolean remove(String key) {
            values.remove(key);
            return true;
        }
    }

    private static void expect(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }

    public static void main(String[] args) {
        String accountA=NativeSuggestionReceiptScope.fromUserId(12345L);
        String accountAAgain=NativeSuggestionReceiptScope.fromUserId(12345L);
        String accountB=NativeSuggestionReceiptScope.fromUserId(67890L);
        expect(accountA!=null&&accountA.equals(accountAAgain),
                "same account ID must produce stable receipt scope");
        expect(!accountA.equals(accountB),
                "different accounts must never share receipt scope");
        expect(NativeSuggestionReceiptScope.fromUserId(0L)==null
                        &&NativeSuggestionReceiptScope.fromUserId(-1L)==null,
                "invalid account IDs must not produce receipt scope");

        String oldScopeOne=NativeSuggestionReceiptScope.fromSessionCiphertext(
                "iv-one:encrypted-session-one");
        String oldScopeTwo=NativeSuggestionReceiptScope.fromSessionCiphertext(
                "iv-two:encrypted-session-two");
        String oldScopeThree=NativeSuggestionReceiptScope.fromSessionCiphertext(
                "iv-three:encrypted-session-three");
        expect(oldScopeOne!=null&&!oldScopeOne.equals(oldScopeTwo),
                "legacy encrypted-session scopes remain rotation-sensitive");
        expect(NativeSuggestionReceiptScope.fromSessionCiphertext("")==null,
                "empty encrypted session must not produce a legacy scope");

        String publisherOne="1944608";
        String publisherTwo="148827378";
        Memory prefs=new Memory();

        // No auth/me response yet: receipt is written synchronously under the
        // current encrypted-session fingerprint and survives WebView recreation.
        expect(NativeSuggestionReceiptScope.remember(
                prefs,null,oldScopeOne,new String[0],publisherOne,
                "track_request_submitted"),
                "receipt must be stored provisionally before async account hydration");
        String provisionalKey=NativeSuggestionReceiptScope.preferenceKeyForScope(
                oldScopeOne,publisherOne);
        expect("track_request_submitted".equals(prefs.get(provisionalKey)),
                "provisional receipt must be committed immediately");
        expect("track_request_submitted".equals(NativeSuggestionReceiptScope.read(
                prefs,null,oldScopeOne,new String[0],publisherOne)),
                "a new WebView must restore the provisional receipt");

        // Token refresh rotates ciphertext. The old session scope is retained
        // for the same authenticated account, then migrated to its stable key.
        expect("track_request_submitted".equals(NativeSuggestionReceiptScope.read(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},publisherOne)),
                "receipt must survive session ciphertext rotation");
        String stableKey=NativeSuggestionReceiptScope.preferenceKeyForScope(
                "account:"+accountA,publisherOne);
        expect("track_request_submitted".equals(prefs.get(stableKey)),
                "legacy receipt must migrate to the stable account key");
        expect(!prefs.values.containsKey(provisionalKey),
                "legacy key must be removed only after stable-key persistence");

        expect(NativeSuggestionReceiptScope.remember(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},publisherTwo,
                "track_pending"),
                "second song receipt must persist under the stable account");
        expect("track_pending".equals(NativeSuggestionReceiptScope.read(
                prefs,accountA,oldScopeThree,new String[]{oldScopeTwo},publisherTwo)),
                "second song receipt must survive another token refresh");
        expect("".equals(NativeSuggestionReceiptScope.read(
                prefs,accountB,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},publisherOne)),
                "another account must not inherit the receipt");
        expect(!NativeSuggestionReceiptScope.remember(
                prefs,accountA,oldScopeTwo,new String[0],publisherTwo,"unknown"),
                "unrecognized server states must never be persisted");

        NativeSuggestionReceiptScope.clear(
                prefs,accountA,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},publisherOne);
        expect("".equals(NativeSuggestionReceiptScope.read(
                prefs,accountA,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},publisherOne)),
                "clear must remove stable and legacy copies");
        System.out.println("NATIVE_SUGGESTION_RECEIPT_SCOPE_PASS");
    }
}
