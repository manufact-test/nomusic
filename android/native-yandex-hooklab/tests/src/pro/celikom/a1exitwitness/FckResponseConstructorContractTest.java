package pro.celikom.a1exitwitness;

import java.lang.reflect.Constructor;
import java.util.List;

public final class FckResponseConstructorContractTest {
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        Constructor<?>[] declared = retrofit2.Response.class.getDeclaredConstructors();
        List<Constructor<?>> candidates =
            FckResponseConstructorContract.matchingConstructors(retrofit2.Response.class);
        check(declared.length > 0, "RETROFIT_RESPONSE_HAS_DECLARED_CONSTRUCTORS");
        check(candidates.size() == declared.length,
            "ALL_DECLARED_RESPONSE_CONSTRUCTORS_SELECTED");
        for (Constructor<?> candidate : declared) {
            check(candidates.contains(candidate), "DECLARED_CONSTRUCTOR_INCLUDED");
            check(candidate.getDeclaringClass() == retrofit2.Response.class,
                "EXACT_RESPONSE_DECLARING_CLASS");
        }
        check(FckResponseConstructorContract.matchingConstructors(String.class).isEmpty(),
            "UNRELATED_CLASS_REJECTED");
        check(!FckResponseConstructorContract.isResponseClass(null),
            "NULL_CLASS_REJECTED");
        System.out.println("FCK_RESPONSE_ALL_DECLARED_CONSTRUCTORS_SELECTED_PASS");
    }
}
