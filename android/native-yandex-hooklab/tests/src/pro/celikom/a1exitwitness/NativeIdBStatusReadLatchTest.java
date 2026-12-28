package pro.celikom.a1exitwitness;

public final class NativeIdBStatusReadLatchTest {
    private static void check(boolean value,String reason) {
        if(!value)throw new AssertionError(reason);
    }
    private static Object[] owner(Object holder,Object source,Object wrapper,
            Object track,Object album,long setterEpoch) {
        return new Object[]{"MATCH",source,wrapper,track,album,
            Long.valueOf(setterEpoch),new Object(),holder};
    }
    public static void main(String[] args) {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object song=new Object(),holder=new Object(),source=new Object(),
            wrapper=new Object(),track=new Object(),album=new Object();
        Object[] live=owner(holder,source,wrapper,track,album,3L);
        latch.record("1944608",song,7L,2L,3L,live);
        check("1944608".equals(latch.currentId(song,7L,2L,live)),
            "exact same song/account/live source must be readable");
        check(latch.currentId(new Object(),7L,2L,live)==null,
            "different song object cannot inherit old status");
        check(latch.currentId(song,8L,2L,live)==null,
            "revision change must invalidate status");
        check(latch.currentId(song,7L,3L,live)==null,
            "owner epoch change must invalidate status");
        check(latch.currentId(song,7L,2L,owner(new Object(),source,wrapper,track,album,3L))==null,
            "holder switch cannot inherit status");
        check(latch.currentId(song,7L,2L,owner(holder,new Object(),wrapper,track,album,3L))==null,
            "source switch cannot inherit status");
        check(latch.currentId(song,7L,2L,owner(holder,source,wrapper,track,album,4L))==null,
            "setter generation switch cannot inherit status");
        check(latch.currentId(song,7L,2L,owner(holder,source,new Object(),track,album,3L))==null,
            "wrapper switch cannot inherit status");
        latch.record("0",song,7L,2L,3L,live);
        check("1944608".equals(latch.currentId(song,7L,2L,live)),
            "invalid candidate cannot overwrite exact evidence");
        Object nextSong=new Object(),nextHolder=new Object(),nextSource=new Object();
        Object[] next=owner(nextHolder,nextSource,new Object(),new Object(),new Object(),4L);
        latch.record("25516994",nextSong,8L,2L,4L,next);
        check(latch.currentId(song,7L,2L,live)==null,
            "new exact song replaces old song's read-only witness");
        check("25516994".equals(latch.currentId(nextSong,8L,2L,next)),
            "next exact song remains addressable");
        System.out.println("A1_582_STATUS_READ_LATCH_PASS");
    }
}
