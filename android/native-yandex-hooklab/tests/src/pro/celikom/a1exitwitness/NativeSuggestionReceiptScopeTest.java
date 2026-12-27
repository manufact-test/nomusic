package pro.celikom.a1exitwitness;

public final class NativeSuggestionReceiptScopeTest {
    public static void main(String[] args) {
        String accountA = NativeSuggestionReceiptScope.fromUserId(12345L);
        String accountAAgain = NativeSuggestionReceiptScope.fromUserId(12345L);
        String accountB = NativeSuggestionReceiptScope.fromUserId(67890L);
        if (accountA == null || !accountA.equals(accountAAgain)) {
            throw new AssertionError("same account ID must produce stable receipt scope");
        }
        if (accountA.equals(accountB)) {
            throw new AssertionError("different accounts must never share receipt scope");
        }
        if (NativeSuggestionReceiptScope.fromUserId(0L) != null
                || NativeSuggestionReceiptScope.fromUserId(-1L) != null) {
            throw new AssertionError("invalid account IDs must not produce receipt scope");
        }
        String ciphertextOne = "iv-one:encrypted-session-one";
        String ciphertextTwo = "iv-two:encrypted-session-two";
        String oldScopeOne = NativeSuggestionReceiptScope.fromSessionCiphertext(ciphertextOne);
        String oldScopeTwo = NativeSuggestionReceiptScope.fromSessionCiphertext(ciphertextTwo);
        if (oldScopeOne == null || oldScopeOne.equals(oldScopeTwo)) {
            throw new AssertionError("legacy encrypted-session scopes remain rotation-sensitive");
        }
        if (NativeSuggestionReceiptScope.fromSessionCiphertext("") != null) {
            throw new AssertionError("empty encrypted session must not produce a legacy scope");
        }
        System.out.println("NATIVE_SUGGESTION_RECEIPT_SCOPE_PASS");
    }
}
