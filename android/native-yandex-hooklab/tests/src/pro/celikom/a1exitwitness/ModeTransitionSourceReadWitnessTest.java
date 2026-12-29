package pro.celikom.a1exitwitness;

public final class ModeTransitionSourceReadWitnessTest {
    private static void yes(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }

    public static void main(String[] args) {
        ModeTransitionSourceReadWitness w=new ModeTransitionSourceReadWitness();
        String grant="https://api.celikom.com/api/v1/audio/2010?ticket=never-export-this";
        w.successfulDtoPatch(grant,1L);
        Object selected=new Object();
        Object nativeSelected=new Object();
        w.successfulPublisherSourceSetter(nativeSelected,1L);
        w.exactSelectedSource(selected,nativeSelected,17L);
        String opened=w.opened(selected,grant,false,1L,true);
        yes(opened!=null && opened.contains("SEL_17") &&
                opened.contains("KIND_CELIKOM") &&
                opened.contains("JOIN_EXACT") && opened.contains("BIRTH_EPOCH_1"),"approved exact source open");
        yes(w.firstPositiveRead(selected,0,false,1L,true)==null,"no zero-byte proof");
        String read=w.firstPositiveRead(selected,32,false,1L,true);
        yes(read!=null && read.contains("KIND_CELIKOM"),"positive owner-url read");
        yes(w.firstPositiveRead(selected,64,false,1L,true)==null,"one read per open");
        w.exactSelectedSource(selected,nativeSelected,18L);
        yes(!w.hasSelectedCelikomPositiveRead(18L,1L),
            "new selected-source generation cannot inherit previous CELIKOM bytes");
        w.opened(selected,grant,false,1L,true);
        w.firstPositiveRead(selected,32,false,1L,true);
        yes(w.hasSelectedCelikomPositiveRead(18L,1L),
            "new selected-source generation requires its own positive CELIKOM read");
        yes(!opened.contains("never-export-this") && !read.contains("never-export-this"),
                "no private URLs in export");

        // A new open after Stop may still use the old approved URL. The
        // witness reveals this but never edits playback or invents ORIGINAL.
        String stopped=w.opened(selected,grant,false,2L,false);
        yes(stopped!=null && stopped.contains("OPEN_STOP_EPOCH_2")
                && stopped.contains("KIND_CELIKOM"),"stale source seen after Stop");
        String stopRead=w.firstPositiveRead(selected,1,false,2L,false);
        yes(stopRead!=null && stopRead.contains("READ_STOP_READ_EPOCH_2")
                && stopRead.contains("KIND_CELIKOM"),"actual stale positive read");

        Object publisher=new Object();
        String unknown=w.opened(publisher,"https://music.example/download/x",false,2L,false);
        yes(unknown!=null && unknown.contains("KIND_UNKNOWN"),"non-owner never ORIGINAL");
        String unknownRead=w.firstPositiveRead(publisher,1,false,2L,false);
        yes(unknownRead!=null && unknownRead.contains("KIND_UNKNOWN"),"no false original");
        Object alternate=new Object();
        yes(w.opened(alternate,null,true,2L,false).contains("KIND_CELIKOM"),
                "native alternate positive source");
        yes(w.firstPositiveRead(alternate,7,true,2L,false).contains("KIND_CELIKOM"),
                "native alternate positive read");

        // DataSource hooks never write disk. Explicit UI mode taps drain
        // bounded first-open/read evidence before old MAIN PID is terminated.
        String[] durable=w.drainForModeBoundary();
        yes(durable.length>=6,"bounded mode-tap evidence");
        yes(durable[0].startsWith("OPEN_SRC_"),"first source open retained");
        yes(java.util.Arrays.stream(durable).anyMatch(x ->
            x.startsWith("READ_") && x.contains("READ_STOP_READ_EPOCH_2")),
            "Stop read survives UI flush");
        yes(w.drainForModeBoundary().length==0,"drain exactly once");

        // A1-477: reused Exo object/range must not consume the entire
        // witness budget before the next song; selecting another generation
        // or crossing a mode epoch restores a small source-specific allowance.
        Object repeated=new Object();
        w.exactSelectedSource(repeated,nativeSelected,17L);
        int repeatedEmitted=0;
        for(int i=0;i<20;i++) {
            if(w.opened(repeated,grant,false,4L,true)!=null)repeatedEmitted++;
            w.firstPositiveRead(repeated,4,false,4L,true);
        }
        yes(repeatedEmitted==3,"three opens per exact source/epoch");
        String[] compact=w.drainForModeBoundary();
        yes(compact.length==6,"3 bounded open/read pairs");
        yes(compact[0].contains("PATCH_1_PATCH_EPOCH_1"),
            "source URL proves exact prior FileInfo patch without leaking ticket");
        w.exactSelectedSource(repeated,nativeSelected,18L);
        yes(w.opened(repeated,grant,false,4L,true)!=null,
            "new original setter generation resets budget");
        yes(w.opened(repeated,grant,false,5L,false)!=null,
            "new mode epoch resets budget");
        w.drainForModeBoundary();

        // Identity, not Object.equals; no event flood under heavy selection.
        Object a=new String("same");
        Object b=new String("same");
        w.exactSelectedSource(a,new Object(),33L);
        yes(w.opened(b,null,false,2L,false).contains("JOIN_UNBOUND"),
                "distinct equal sources not joined");
        int seen=0;
        for(int i=0;i<500;i++) {
            Object item=new Object();
            if(w.opened(item,null,false,3L,true)!=null)seen++;
        }
        yes(seen<=48,"bounded event stream");
        System.out.println("A1_476_FIRST_READ_WITNESS_PASS");
    }
}
