package pro.celikom.a1exitwitness;

public final class CelikomModeBootstrapLeaseTest {
    private static void same(CelikomModeBootstrapLease.Verdict actual,
            CelikomModeBootstrapLease.Verdict expected) {
        if (actual != expected) throw new AssertionError(expected + " != " + actual);
    }

    private static CelikomModeBootstrapLease.Verdict check(long requested,
            long authorized, long helperConsumed, long bootstrapped,
            long requestWallMs, long nowMs, long generation, long persistedGeneration,
            int requestPid, int currentPid, String mode,
            boolean stopped, boolean hasSession) {
        return CelikomModeBootstrapLease.inspect(requested, authorized,
            helperConsumed, bootstrapped, requestWallMs, nowMs,
            generation, persistedGeneration, requestPid, currentPid,
            mode, stopped, hasSession);
    }

    public static void main(String[] args) {
        final long t = 1797700000000L;
        same(check(55,55,55,-1,t,t+1000,7,7,100,200,"START",false,true),
            CelikomModeBootstrapLease.Verdict.ACCEPT_START);
        same(check(55,55,55,-1,t,t+1000,7,7,100,200,"STOP",true,false),
            CelikomModeBootstrapLease.Verdict.ACCEPT_STOP);
        same(check(55,55,55,-1,t,t+1000,7,7,100,200,"START",false,false),
            CelikomModeBootstrapLease.Verdict.SESSION_REQUIRED);
        same(check(55,55,54,-1,t,t+1000,7,7,100,200,"START",false,true),
            CelikomModeBootstrapLease.Verdict.NOT_CONSUMED);
        same(check(55,54,55,-1,t,t+1000,7,7,100,200,"START",false,true),
            CelikomModeBootstrapLease.Verdict.AUTH_MISMATCH);
        same(check(55,55,55,55,t,t+1000,7,7,100,200,"START",false,true),
            CelikomModeBootstrapLease.Verdict.REPLAY);
        same(check(55,55,55,-1,t,t+20001,7,7,100,200,"START",false,true),
            CelikomModeBootstrapLease.Verdict.STALE);
        same(check(55,55,55,-1,t,t-1,7,7,100,200,"START",false,true),
            CelikomModeBootstrapLease.Verdict.STALE);
        same(check(55,55,55,-1,t,t+1000,7,8,100,200,"START",false,true),
            CelikomModeBootstrapLease.Verdict.GENERATION_MISMATCH);
        same(check(55,55,55,-1,t,t+1000,7,7,100,100,"START",false,true),
            CelikomModeBootstrapLease.Verdict.PROCESS_MISMATCH);
        same(check(55,55,55,-1,t,t+1000,7,7,100,200,"START",true,true),
            CelikomModeBootstrapLease.Verdict.MODE_MISMATCH);
        same(check(55,55,55,-1,t,t+1000,7,7,100,200,"STOP",false,true),
            CelikomModeBootstrapLease.Verdict.MODE_MISMATCH);
        same(check(55,55,55,-1,t,t+1000,7,7,100,200,"NEXT",false,true),
            CelikomModeBootstrapLease.Verdict.MODE_MISMATCH);
        same(check(0,0,0,-1,t,t+1000,7,7,100,200,"START",false,true),
            CelikomModeBootstrapLease.Verdict.NO_REQUEST);
        System.out.println("A1_479_MODE_LEASE_JVM_PASS");
    }
}
