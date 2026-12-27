package pro.celikom.a1exitwitness;

public final class NativeSuggestionRequestGateTest {
    public static void main(String[] args) {
        NativeSuggestionRequestGate gate=new NativeSuggestionRequestGate();
        NativeSuggestionRequestGate.Ticket first=gate.begin("account|song-A|revision-1");
        if(first==null||!gate.isCurrent(first))throw new AssertionError("first request starts");
        if(gate.begin("account|song-A|revision-1")!=null)throw new AssertionError("same-song double submit blocked");
        NativeSuggestionRequestGate.Ticket second=gate.begin("account|song-B|revision-2");
        if(second==null||!gate.isCurrent(second))throw new AssertionError("new song supersedes old request");
        if(gate.isCurrent(first))throw new AssertionError("old ticket stale");
        gate.finish(first);
        if(!gate.isCurrent(second))throw new AssertionError("late old callback cannot clear new request");
        gate.finish(second);
        if(gate.isCurrent(second))throw new AssertionError("finished ticket inactive");
        NativeSuggestionRequestGate.Ticket retry=gate.begin("account|song-B|revision-2");
        if(retry==null||!gate.isCurrent(retry))throw new AssertionError("retry allowed after finish");
        System.out.println("NATIVE_SUGGESTION_REQUEST_GATE_TEST_PASS");
    }
}
