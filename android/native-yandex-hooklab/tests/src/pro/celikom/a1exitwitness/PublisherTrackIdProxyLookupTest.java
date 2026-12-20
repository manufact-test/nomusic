package pro.celikom.a1exitwitness;

public final class PublisherTrackIdProxyLookupTest {
    interface FileInfoApiRoot {}
    interface FileInfoApiChild extends FileInfoApiRoot {}
    interface OtherApi {}

    private static int cases;
    private static void check(boolean value,String label) {
        cases++;
        if(!value)throw new AssertionError(label);
    }

    public static void main(String[] args) {
        Class<?> inherited=PublisherTrackIdProxyContract.findApiRoot(
            new Class<?>[]{FileInfoApiChild.class,OtherApi.class},
            FileInfoApiRoot.class.getName());
        check(inherited==FileInfoApiRoot.class,
            "inherited API root comes from the actual requested proxy interfaces");

        Class<?> direct=PublisherTrackIdProxyContract.findApiRoot(
            new Class<?>[]{FileInfoApiRoot.class},FileInfoApiRoot.class.getName());
        check(direct==FileInfoApiRoot.class,
            "direct API root preserves the exact requested Class object");

        check(PublisherTrackIdProxyContract.findApiRoot(
                new Class<?>[]{FileInfoApiChild.class},OtherApi.class.getName())==null,
            "unrelated interface cannot be selected as the FileInfo API");

        check(PublisherTrackIdProxyContract.findApiRoot(
                null,FileInfoApiRoot.class.getName())==null,
            "missing proxy interfaces fail closed");

        System.out.println("PASS: "+cases+" FileInfo proxy interface-resolution cases");
    }
}
