package pro.celikom.a1exitwitness;

import java.lang.reflect.Field;

public final class NativeTrackAlbumFieldWitnessTest {
    static final class Album { }
    static final class UniqueTrack {
        private final Album album;
        UniqueTrack(Album album) { this.album=album; }
    }
    static final class AmbiguousTrack {
        private final Album first;
        private final Album second;
        AmbiguousTrack(Album first,Album second) {
            this.first=first;
            this.second=second;
        }
    }
    static final class MutableTrack {
        private Album album;
        MutableTrack(Album album) { this.album=album; }
    }
    static final class StaticOnlyTrack {
        private static final Album album=new Album();
    }
    static final class WrongTypeTrack {
        private final Object album=new Album();
    }

    private static void require(boolean value,String message) {
        if(!value)throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Album album=new Album();
        NativeTrackAlbumFieldWitness.Result unique=
            NativeTrackAlbumFieldWitness.findUniqueFinalField(
                UniqueTrack.class,Album.class);
        require("UNIQUE_FINAL_TYPED_FIELD".equals(unique.status)
                && unique.field!=null,"one exact final Album field is accepted");
        UniqueTrack track=new UniqueTrack(album);
        require(NativeTrackAlbumFieldWitness.read(
                unique.field,Album.class,track)==album,
            "read returns the exact Album object identity");
        require(NativeTrackAlbumFieldWitness.read(
                unique.field,Album.class,new Object())==null,
            "wrong Track object is rejected");

        NativeTrackAlbumFieldWitness.Result ambiguous=
            NativeTrackAlbumFieldWitness.findUniqueFinalField(
                AmbiguousTrack.class,Album.class);
        require("AMBIGUOUS_FINAL_TYPED_FIELD".equals(ambiguous.status)
                && ambiguous.field==null,
            "multiple exact Album fields fail closed");
        require("NO_UNIQUE_FINAL_TYPED_FIELD".equals(
                NativeTrackAlbumFieldWitness.findUniqueFinalField(
                    MutableTrack.class,Album.class).status),
            "mutable Album field is not accepted");
        require("NO_UNIQUE_FINAL_TYPED_FIELD".equals(
                NativeTrackAlbumFieldWitness.findUniqueFinalField(
                    StaticOnlyTrack.class,Album.class).status),
            "static Album field is not accepted");
        require("NO_UNIQUE_FINAL_TYPED_FIELD".equals(
                NativeTrackAlbumFieldWitness.findUniqueFinalField(
                    WrongTypeTrack.class,Album.class).status),
            "Object-typed field is not treated as Album");

        System.out.println("PASS: NativeTrackAlbumFieldWitness exact final typed field");
    }
}
