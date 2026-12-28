package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;

/**
 * A1-582. Read-only A1-513 exact-ID-B evidence, isolated from action proofs.
 * The renderer must have validated its exact selected child and signed issuer.
 * It survives only while the same song, owner and live renderer source persist.
 */
final class NativeIdBStatusReadLatch {
    private static final class Evidence {
        final String id;
        final long revision,ownerEpoch,setterEpoch;
        final WeakReference<Object> song,holder,source,wrapper,track,album;
        Evidence(String id,Object song,long revision,long ownerEpoch,long setterEpoch,
                Object[] owner) {
            this.id=id;this.revision=revision;this.ownerEpoch=ownerEpoch;
            this.setterEpoch=setterEpoch;
            this.song=new WeakReference<>(song);
            this.holder=new WeakReference<>(owner[7]);
            this.source=new WeakReference<>(owner[1]);
            this.wrapper=new WeakReference<>(owner[2]);
            this.track=new WeakReference<>(owner[3]);
            this.album=new WeakReference<>(owner[4]);
        }
        boolean matches(Object expectedSong,long expectedRevision,long expectedEpoch,
                Object[] owner) {
            return owner!=null&&owner.length>=8&&"MATCH".equals(owner[0])
                &&owner[7]!=null&&owner[1]!=null&&owner[2]!=null
                &&owner[3]!=null&&owner[4]!=null&&owner[5] instanceof Long
                &&song.get()==expectedSong&&expectedSong!=null
                &&revision==expectedRevision&&ownerEpoch==expectedEpoch
                &&holder.get()==owner[7]&&source.get()==owner[1]
                &&wrapper.get()==owner[2]&&track.get()==owner[3]
                &&album.get()==owner[4]
                &&((Long)owner[5]).longValue()==setterEpoch;
        }
    }

    private Evidence evidence;

    synchronized void record(String id,Object song,long revision,long ownerEpoch,
            long setterEpoch,Object[] owner) {
        if(id==null||!id.matches("[1-9][0-9]{0,23}")
                ||song==null||revision<0L||ownerEpoch<0L||setterEpoch<0L
                ||owner==null||owner.length<8||!"MATCH".equals(owner[0])
                ||owner[7]==null||owner[1]==null||owner[2]==null
                ||owner[3]==null||owner[4]==null||!(owner[5] instanceof Long)
                ||((Long)owner[5]).longValue()!=setterEpoch)return;
        evidence=new Evidence(id,song,revision,ownerEpoch,setterEpoch,owner);
    }

    synchronized String currentId(Object song,long revision,long ownerEpoch,Object[] owner) {
        return evidence!=null&&evidence.matches(song,revision,ownerEpoch,owner)
            ?evidence.id:null;
    }
}
