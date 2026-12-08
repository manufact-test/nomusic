package pro.celikom.a1exitwitness;

public final class NativeTrackAlbumModelValueWitnessTest {
    static final class Album {
        final String id;
        final String title;
        Album(String id,String title) { this.id=id;this.title=title; }
    }

    static final class Track {
        final Album album;
        final String trackId;
        final String editionId;
        final long durationMs;
        Track(Album album,String trackId,String editionId,long durationMs) {
            this.album=album;this.trackId=trackId;
            this.editionId=editionId;this.durationMs=durationMs;
        }
    }

    static final class AlbumWithDuplicateId {
        final String id;
        final String legacyId;
        AlbumWithDuplicateId(String id) { this.id=id;this.legacyId=id; }
    }

    static final class TrackWithDuplicateAlbum {
        final AlbumWithDuplicateId album;
        final String trackId;
        final String editionId;
        final long durationMs;
        TrackWithDuplicateAlbum(AlbumWithDuplicateId album,String trackId,
                String editionId,long durationMs) {
            this.album=album;this.trackId=trackId;
            this.editionId=editionId;this.durationMs=durationMs;
        }
    }

    static final class TrackWithoutEdition {
        final Album album;
        final String trackId;
        final long durationMs;
        TrackWithoutEdition(Album album,String trackId,long durationMs) {
            this.album=album;this.trackId=trackId;this.durationMs=durationMs;
        }
    }

    static final class TrackWithDuplicateDuration {
        final Album album;
        final String trackId;
        final String editionId;
        final long durationMs;
        final long originalDurationMs;
        TrackWithDuplicateDuration(Album album,String trackId,String editionId,
                long durationMs) {
            this.album=album;this.trackId=trackId;this.editionId=editionId;
            this.durationMs=durationMs;this.originalDurationMs=durationMs;
        }
    }

    private static void check(boolean value,String label) {
        if(!value)throw new AssertionError(label);
    }

    public static void main(String[] args) {
        Album album=new Album("album-2010","fixture title");
        Track track=new Track(album,"track-2010","edition-2010",213000L);
        NativeTrackAlbumModelValueWitness.Result matched =
            NativeTrackAlbumModelValueWitness.match(
                track,album,"track-2010","album-2010","edition-2010",213000L);
        check(matched.matched(),"unique original model values must match");
        check("album-2010".equals(matched.albumId),"album value must come from model");
        check("edition-2010".equals(matched.editionId),"edition value must come from model");
        check(matched.durationMs==213000L,"duration must come from model");

        Track toleratedDuration=new Track(album,"track-2010","edition-2010",214000L);
        NativeTrackAlbumModelValueWitness.Result tolerated =
            NativeTrackAlbumModelValueWitness.match(
                toleratedDuration,album,"track-2010","album-2010",
                "edition-2010",213000L);
        check(tolerated.matched(),"native two-second duration tolerance must be honored");
        check(tolerated.durationMs==214000L,
            "cross-witness must return original model duration, not grant duration");

        Track rejectedDuration=new Track(album,"track-2010","edition-2010",216000L);
        check(!NativeTrackAlbumModelValueWitness.match(
            rejectedDuration,album,"track-2010","album-2010",
            "edition-2010",213000L).matched(),
            "duration outside native tolerance must fail closed");

        AlbumWithDuplicateId duplicateAlbum=new AlbumWithDuplicateId("album-2010");
        TrackWithDuplicateAlbum duplicateAlbumTrack=new TrackWithDuplicateAlbum(
            duplicateAlbum,"track-2010","edition-2010",213000L);
        check(!NativeTrackAlbumModelValueWitness.match(
            duplicateAlbumTrack,duplicateAlbum,"track-2010","album-2010",
            "edition-2010",213000L).matched(),
            "duplicate Album ID fields must fail closed");

        TrackWithoutEdition noEdition=new TrackWithoutEdition(
            album,"track-2010",213000L);
        check(!NativeTrackAlbumModelValueWitness.match(
            noEdition,album,"track-2010","album-2010",
            "edition-2010",213000L).matched(),
            "missing edition field must fail closed");

        TrackWithDuplicateDuration duplicateDuration=new TrackWithDuplicateDuration(
            album,"track-2010","edition-2010",213000L);
        check(!NativeTrackAlbumModelValueWitness.match(
            duplicateDuration,album,"track-2010","album-2010",
            "edition-2010",213000L).matched(),
            "duplicate duration fields must fail closed");

        Album otherAlbum=new Album("album-2010","fixture title");
        check(!NativeTrackAlbumModelValueWitness.match(
            track,otherAlbum,"track-2010","album-2010",
            "edition-2010",213000L).matched(),
            "different Album reference must fail closed");

        Track trackIdIsEdition=new Track(album,"edition-2010","unused",213000L);
        NativeTrackAlbumModelValueWitness.Result sameId =
            NativeTrackAlbumModelValueWitness.match(
                trackIdIsEdition,album,"edition-2010","album-2010",
                "edition-2010",213000L);
        check(sameId.matched(),"publisher TrackId may explicitly equal signed editionId");
        check("edition-2010".equals(sameId.editionId),
            "edition equality must use the exact publisher TrackId");

        System.out.println("NATIVE_TRACK_ALBUM_MODEL_VALUE_WITNESS=PASS");
    }
}
