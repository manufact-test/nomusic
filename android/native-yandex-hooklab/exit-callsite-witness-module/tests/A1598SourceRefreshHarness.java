package pro.celikom.a1exitwitness;

final class A1598SourceRefreshHarness {
    private static void check(boolean yes,String message) {
        if(!yes)throw new AssertionError(message);
    }

    public static void main(String[] args) {
        NativeApprovedSongSourceRefreshGate gate=
            new NativeApprovedSongSourceRefreshGate();
        Object oldSource=new Object(),newSource=new Object();
        String key="account-A|media-A|rev-1|epoch-5|IDB-53151327";
        check(!gate.observe(key,oldSource,100,"none"),"first none cannot reprepare");
        check(!gate.observe(key,oldSource,100,"unknown"),"unknown never grants");
        check(gate.observe(key,oldSource,100,"approved"),"same-source transition once");
        check(!gate.observe(key,oldSource,100,"approved"),"no second dispatch");
        check(!gate.observe(key,oldSource,100,"pending"),"no reset after dispatch");
        check(!gate.observe(key,oldSource,100,"approved"),"no retry after dispatch");
        check(!gate.observe(key,newSource,101,"approved"),"other selected source cannot inherit");
        check(!gate.observe("account-B|media-A|rev-1|epoch-5|IDB-53151327",
            newSource,101,"approved"),"account change cannot inherit");
        check(!gate.observe("account-B|media-A|rev-2|epoch-5|IDB-53151327",
            newSource,101,"approved"),"revision change cannot inherit");
        check(!gate.observe("account-B|media-B|rev-2|epoch-5|IDB-53151325",
            newSource,101,"approved"),"other track cannot inherit");
        gate.clear();
        check(!gate.observe(key,oldSource,100,"approved"),"cached startup approved ignored");
        check(!gate.observe(key,oldSource,100,"none"),"baseline after clear");
        check(gate.observe(key,oldSource,100,"approved"),"new observed transition accepted");
        check(!gate.observe(null,oldSource,100,"approved"),"missing identity clears");
        check(!gate.observe(key,oldSource,100,"approved"),"cleared does not inherit");

        ModeTransitionSourceReadWitness read=new ModeTransitionSourceReadWitness();
        Object publisherSource=new Object(),dataSource=new Object();
        String celikom="https://api.celikom.com/api/v1/audio/53151327?ticket=x";
        read.successfulPublisherSourceSetter(publisherSource,12);
        read.exactSelectedSource(dataSource,publisherSource,70);
        read.opened(dataSource,"https://music-yandex-cdn.example/audio",false,12,true);
        read.firstPositiveRead(dataSource,128,false,12,true);
        check(!read.hasSelectedCelikomPositiveRead(70,12),
            "original/unknown never counted as CELIKOM");
        read.successfulDtoPatch(celikom,12);
        read.opened(dataSource,celikom,false,12,true);
        check(!read.hasSelectedCelikomPositiveRead(70,12),
            "open alone does not prove consumed bytes");
        read.firstPositiveRead(dataSource,64,false,12,true);
        check(read.hasSelectedCelikomPositiveRead(70,12),
            "exact patched URL + selected source + positive bytes accepted");
        check(!read.hasSelectedCelikomPositiveRead(71,12),"other selection rejected");
        check(!read.hasSelectedCelikomPositiveRead(70,13),"other epoch rejected");
        read.opened(dataSource,"https://music-yandex-cdn.example/original",false,12,true);
        read.firstPositiveRead(dataSource,64,false,12,true);
        check(!read.hasSelectedCelikomPositiveRead(70,12),
            "new original open clears previously positive CELIKOM");
        read.opened(dataSource,celikom,false,12,false);
        read.firstPositiveRead(dataSource,64,false,12,false);
        check(!read.hasSelectedCelikomPositiveRead(70,12),
            "Stop mode never attests Start audio");
        System.out.println("A1_598_ONE_SONG_APPROVAL_AND_REAL_SELECTED_BYTES_PASS");
    }
}
