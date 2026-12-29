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
        String songOne=NativeSuggestionReceiptScope.songFingerprint(
                "Нахуй","Зануда",184000L);
        String songOneAgain=NativeSuggestionReceiptScope.songFingerprint(
                "Нахуй","Зануда",184000L);
        String songTwo=NativeSuggestionReceiptScope.songFingerprint(
                "Жулики","Не будите спящих",201000L);
        expect(songOne!=null&&songOne.equals(songOneAgain),
                "same song metadata must produce a stable fingerprint");
        expect(songTwo!=null&&!songOne.equals(songTwo),
                "different songs must never share a fingerprint");

        Memory prefs=new Memory();
        expect(NativeSuggestionReceiptScope.remember(
                prefs,null,oldScopeOne,new String[0],publisherOne,songOne,
                "track_request_submitted",3L),
                "receipt and the verified GET serial used for POST must be stored provisionally before async account hydration");
        String provisionalKey=NativeSuggestionReceiptScope.preferenceKeyForScope(
                oldScopeOne,publisherOne,songOne);
        expect("track_request_submitted".equals(prefs.get(provisionalKey)),
                "provisional song-bound receipt must be committed immediately");
        expect("track_request_submitted".equals(NativeSuggestionReceiptScope.read(
                prefs,null,oldScopeOne,new String[0],publisherOne,songOne,false)),
                "a new WebView must restore the provisional receipt");
        expect("".equals(NativeSuggestionReceiptScope.read(
                prefs,null,oldScopeOne,new String[0],publisherOne,songTwo,false)),
                "same numeric Publisher ID must not transfer a receipt to another song");

        // Token refresh rotates ciphertext. The old session scope is retained
        // for the same authenticated account, then migrated to its stable key.
        expect("track_request_submitted".equals(NativeSuggestionReceiptScope.read(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},
                publisherOne,songOne,false)),
                "receipt must survive session ciphertext rotation");
        String stableKey=NativeSuggestionReceiptScope.preferenceKeyForScope(
                "account:"+accountA,publisherOne,songOne);
        expect("track_request_submitted".equals(prefs.get(stableKey)),
                "legacy session receipt must migrate to the stable song-bound account key");
        expect(!prefs.values.containsKey(provisionalKey),
                "provisional key must be removed only after stable-key persistence");
        expect(NativeSuggestionReceiptScope.verifiedSerial(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},
                publisherOne,songOne,false)==3L,
                "the POST baseline serial must migrate from provisional session to stable account scope");

        expect(NativeSuggestionReceiptScope.remember(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},
                publisherTwo,songTwo,"track_pending"),
                "second song receipt must persist under the stable account");
        expect("track_pending".equals(NativeSuggestionReceiptScope.read(
                prefs,accountA,oldScopeThree,new String[]{oldScopeTwo},
                publisherTwo,songTwo,false)),
                "second song receipt must survive another token refresh");
        expect(NativeSuggestionReceiptScope.remember(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},
                publisherTwo,songTwo,"track_pending",7L),
                "accepted proposal receipt and its POST baseline serial must persist together");
        expect(NativeSuggestionReceiptScope.verifiedSerial(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},
                publisherTwo,songTwo,false)==7L,
                "same or older NONE read must not clear a persisted receipt");
        expect(NativeSuggestionReceiptScope.verifiedSerial(
                prefs,accountA,oldScopeThree,new String[]{oldScopeTwo},
                publisherTwo,songTwo,false)==7L,
                "receipt baseline serial must survive session ciphertext rotation");
        expect("".equals(NativeSuggestionReceiptScope.read(
                prefs,accountB,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},
                publisherOne,songOne,false)),
                "another account must not inherit the receipt");

        // A1-576 ID-only receipt migration is allowed only with exact source-bound ID-A.
        String legacyPublisher="777777";
        String legacyKey=NativeSuggestionReceiptScope.preferenceKeyForScope(
                oldScopeOne,legacyPublisher);
        expect(prefs.put(legacyKey,"track_pending"),
                "legacy test receipt must be available for migration");
        expect("".equals(NativeSuggestionReceiptScope.read(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},
                legacyPublisher,songTwo,false)),
                "ID-only legacy receipt must not attach without exact ID-A");
        expect("track_pending".equals(NativeSuggestionReceiptScope.read(
                prefs,accountA,oldScopeTwo,new String[]{oldScopeOne},
                legacyPublisher,songTwo,true)),
                "exact ID-A may migrate a legacy receipt into the song-bound key");
        String migratedLegacyKey=NativeSuggestionReceiptScope.preferenceKeyForScope(
                "account:"+accountA,legacyPublisher,songTwo);
        expect("track_pending".equals(prefs.get(migratedLegacyKey))
                        &&!prefs.values.containsKey(legacyKey),
                "legacy receipt must migrate only after stable song-bound persistence");

        expect(NativeSuggestionReceiptScope.isAcceptedStatus("track_request_submitted")
                        &&NativeSuggestionReceiptScope.isAcceptedStatus("track_pending")
                        &&NativeSuggestionReceiptScope.isAcceptedStatus("track_reviewed"),
                "new, pending and reviewed server proposal states are persistent receipts");
        expect(!NativeSuggestionReceiptScope.isAcceptedStatus("track_audio_pending")
                        &&!NativeSuggestionReceiptScope.isAcceptedStatus("track_already_approved")
                        &&!NativeSuggestionReceiptScope.isAcceptedStatus("unknown"),
                "audio moderation/approval and unknown states are never persisted as proposals");
        expect(!NativeSuggestionReceiptScope.remember(
                prefs,accountA,oldScopeTwo,new String[0],
                publisherTwo,songTwo,"unknown"),
                "unrecognized server states must never be persisted");

        NativeSuggestionReceiptScope.clear(
                prefs,accountA,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},
                publisherOne,songOne,false);
        expect("".equals(NativeSuggestionReceiptScope.read(
                prefs,accountA,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},
                publisherOne,songOne,false)),
                "clear must remove stable and provisional copies for this song");
        expect(NativeSuggestionReceiptScope.verifiedSerial(
                prefs,accountA,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},
                publisherOne,songOne,false)==0L,
                "clearing a receipt also clears its POST baseline serial");
        NativeSuggestionReceiptScope.clear(
                prefs,accountA,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},
                publisherTwo,songTwo,false);
        expect(NativeSuggestionReceiptScope.verifiedSerial(
                prefs,accountA,oldScopeThree,new String[]{oldScopeOne,oldScopeTwo},
                publisherTwo,songTwo,false)==0L,
                "clearing a receipt removes the persisted baseline serial too");
        System.out.println("NATIVE_SUGGESTION_RECEIPT_SCOPE_PASS");
    }
}
