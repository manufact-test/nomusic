package pro.celikom.a1exitwitness;

public final class ModeTransitionSourceReadWitnessTest {
    private static void yes(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }

    private static void testA1610OwnedReadPaths() {
        ModeTransitionSourceReadWitness w=new ModeTransitionSourceReadWitness();
        String signed="https://api.celikom.com/api/v1/audio/77?token=synthetic";
        String renewed="https://api.celikom.com/api/v1/audio/77?token=renewed";
        String key="celikom-a1-mode-cache-v1-"+"a".repeat(64);
        Object parent=new Object(),child=new Object(),unrelated=new Object();
        byte[] outerBuffer=new byte[32],innerBuffer=new byte[64];
        w.successfulDtoPatch(signed,1,"501");
        // A signed URL alone, HTTP success alone, and a prefetch are not proof.
        w.observeUiOnlyOpen(child,renewed,1,true);
        yes(!w.hasExactUiRead(child,"501",1),"open alone must not release");
        w.completeUiRead(w.beginUiRead(child,innerBuffer,0,64,1),16,1,true);
        yes(w.hasExactUiRead(child,"501",1),"UI-only ledger selected instance recognized");
        yes(!w.hasExactUiRead(parent,"501",1),"independent prefetch does not release parent");
        yes(!w.hasExactUiRead(child,"502",1)&&!w.hasExactUiRead(child,"501",2),"publisher and epoch fenced");
        // Existing cache factory emits an exact known key; a file cache can
        // deliver actual replacement bytes without the signed network URI.
        w.rememberUiCacheKey(signed,key,1);
        w.observeUiOnlyOpen(child,"file:///synthetic-cache",key,1,true);
        yes(!w.hasExactUiRead(child,"501",1),"reopen clears cached proof");
        w.completeUiRead(w.beginUiRead(child,innerBuffer,0,64,1),16,1,true);
        yes(w.hasExactUiRead(child,"501",1),"actual scoped-cache positive read");
        w.observeUiOnlyOpen(unrelated,"https://music.example/original",key,1,true);
        w.completeUiRead(w.beginUiRead(unrelated,innerBuffer,0,64,1),16,1,true);
        yes(!w.hasExactUiRead(unrelated,"501",1),"non-cache external path rejected");
        // The exact same child did open inside the selected outer's new
        // successful open. Its returned bytes can be buffered, resized and
        // copied into an independent outer buffer without guessing identity.
        ModeTransitionSourceReadWitness.UiOpenCall po=w.beginUiOpen(parent,1);
        ModeTransitionSourceReadWitness.UiOpenCall co=w.beginUiOpen(child,1);
        w.observeUiOnlyOpen(child,renewed,1,true);w.completeUiOpen(co,1,true);
        w.opened(parent,null,false,1,true);w.completeUiOpen(po,1,true);
        ModeTransitionSourceReadWitness.UiReadCall pr=w.beginUiRead(parent,outerBuffer,0,32,1);
        w.completeUiRead(w.beginUiRead(child,innerBuffer,0,64,1),48,1,true);
        yes(!w.hasExactUiRead(parent,"501",1),"child read without parent return not enough");
        w.completeUiRead(pr,12,1,true);
        yes(w.hasExactUiRead(parent,"501",1),"buffering wrapper's exact child and own positive read");
        yes(!w.hasSelectedCelikomPositiveRead(1,1),"legacy audio gate never widened");
        w.observeUiOnlyOpen(child,"https://music.example/original",1,true);
        yes(!w.hasExactUiRead(parent,"501",1),"child reopen invalidates derived proof");
        // Partial failure or sibling open cannot fabricate an owner join.
        po=w.beginUiOpen(parent,1);co=w.beginUiOpen(child,1);
        w.observeUiOnlyOpen(child,renewed,1,true);w.completeUiOpen(co,1,true);
        ModeTransitionSourceReadWitness.UiOpenCall bad=w.beginUiOpen(unrelated,1);w.failUiOpen(bad);
        w.opened(parent,null,false,1,true);w.completeUiOpen(po,1,true);
        pr=w.beginUiRead(parent,outerBuffer,0,32,1);
        w.completeUiRead(w.beginUiRead(child,innerBuffer,0,64,1),48,1,true);
        w.completeUiRead(pr,12,1,true);
        yes(!w.hasExactUiRead(parent,"501",1),"failed sibling prevents open join");
        // A successful patch of another publisher using the same resource
        // number is ambiguous and must never bind either ID heuristically.
        w.successfulDtoPatch(renewed,1,"502");
        w.observeUiOnlyOpen(unrelated,renewed,1,true);
        w.completeUiRead(w.beginUiRead(unrelated,innerBuffer,0,64,1),16,1,true);
        yes(!w.hasExactUiRead(unrelated,"501",1)&&!w.hasExactUiRead(unrelated,"502",1),"ambiguous resource rejected");
        System.out.println("A1_610_EXACT_SCOPED_CACHE_AND_OWNED_BUFFERED_OPEN_PASS");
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
        testA1610OwnedReadPaths();
        System.out.println("A1_476_FIRST_READ_WITNESS_PASS");
    }
}
