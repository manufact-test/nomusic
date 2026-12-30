package pro.celikom.a1exitwitness;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
/** Standalone JVM: owner export is independent and never certifies ID-B. */
public final class A1530IdBSessionAuditTest {
    interface Contract {}
    static final class Child implements Contract {}
    static final class Delegate implements Contract { final Contract child; Delegate(Contract c) {child=c;} }
    static final class Nested {final Contract target; Nested(Contract t) {target=t;} }
    static final class Outer {final Object nested; Outer(Object n) {nested=n;} }
    interface SignedContract { }
    static final class SignedTarget implements SignedContract { }
    static final class SignedRetry implements SignedContract {
        final SignedContract target;
        SignedRetry(SignedContract t) { target=t; }
    }
    static final class SignedDelegate implements SignedContract {
        final SignedRetry upstream;
        SignedDelegate(SignedRetry r) { upstream=r; }
    }
    static final class SignedChild implements SignedContract {
        final SignedContract delegate;
        SignedChild(SignedContract d) { delegate=d; }
    }
    static final class SignedOuter implements SignedContract {
        final SignedContract nested;
        SignedOuter(SignedContract n) { nested=n; }
    }
    static final class AmbiguousChild implements SignedContract {
        final SignedContract first, second;
        AmbiguousChild(SignedContract d) { first=d;second=d; }
    }
    // Synthetic field names replace signed DEX keywords in test-only classes.
    static class SourceArtist { final String name; SourceArtist(String n){name=n;} }
    static final class DerivedSourceArtist extends SourceArtist { DerivedSourceArtist(String n){super(n);} }
    static final class SourceArtistSummary {
        final String id,title,titleSurrogate;
        SourceArtistSummary(String i,String t,String s){id=i;title=t;titleSurrogate=s;}
    }
    static class InheritedContractSlot { final SignedContract delegate;
        InheritedContractSlot(SignedContract d){delegate=d;} }
    static final class InheritedSignedChild extends InheritedContractSlot implements SignedContract {
        InheritedSignedChild(SignedContract d){super(d);} }
    static final class DirectT24SignedChild implements SignedContract {
        final SignedDelegate direct; DirectT24SignedChild(SignedDelegate d){direct=d;} }
    static final class AmbiguousDirectT24SignedChild implements SignedContract {
        final SignedDelegate direct1,direct2;
        AmbiguousDirectT24SignedChild(SignedDelegate d){direct1=d;direct2=d;} }
    static final class SourceAlbum { final String title; SourceAlbum(String t){title=t;} }
    static final class SourceTrack {
        final String id,title;
        final java.util.List<?> artists;
        final SourceAlbum album;
        SourceTrack(String i,String t,java.util.List<?> a,SourceAlbum b){
            id=i;title=t;artists=a;album=b;
        }
    }
    static A1530IdBSessionAudit.SignedOriginalTrackMetadata original(
        SourceTrack track,SourceAlbum album) {
        return A1530IdBSessionAudit.typedSignedOriginalTrackMetadata(track,album,
            SourceTrack.class,SourceAlbum.class,SourceArtist.class,
            "id","title","artists","album","title","name");
    }
    static A1530IdBSessionAudit.SignedOriginalTrackMetadata originalWithSummary(
        SourceTrack track,SourceAlbum album) {
        return A1530IdBSessionAudit.typedSignedOriginalTrackMetadata(track,album,
            SourceTrack.class,SourceAlbum.class,SourceArtist.class,
            "id","title","artists","album","title","name",
            SourceArtistSummary.class,"title");
    }
    static boolean sourceLocked(Object child,Object outer,Object nested){
        return A1530IdBSessionAudit.typedSourceLockedIndependentBranchesExact(
            child,outer,nested,SignedContract.class,SignedChild.class,SignedDelegate.class,
            SignedRetry.class,SignedOuter.class,SignedTarget.class);
    }
    static boolean sourceLockedConcrete(Object child,Class<?> exactChildClass,Object outer,Object nested){
        return A1530IdBSessionAudit.typedSourceLockedIndependentBranchesExact(
            child,outer,nested,SignedContract.class,exactChildClass,SignedDelegate.class,
            SignedRetry.class,SignedOuter.class,SignedTarget.class);
    }
    static boolean proof(Object child,Object outer,Object nested){
        return A1530IdBSessionAudit.signedBranchesByTypedIdentity(child,outer,nested,
            SignedContract.class,SignedChild.class,SignedDelegate.class,
            SignedRetry.class,SignedOuter.class,SignedTarget.class);
    }
    static void check(boolean yes,String why) {if(!yes)throw new AssertionError(why);}
    public static void main(String[] args) throws Exception {
        Object period=new Object(),source=new Object(),selected=new Object(),selectedLater=new Object();
        Child child=new Child(); Delegate delegate=new Delegate(child);
        Nested nested=new Nested(delegate); Outer outer=new Outer(nested);
        Object parentItem=new Object(),descriptor=new Object(),factory=new Object(),creatorWrapper=new Object();
        A1530IdBSessionAudit.observeChildLifecycleContext(source,5,creatorWrapper,child,parentItem,selected,descriptor,factory,
            "POST_RETURN","UNAVAILABLE","A1518_IDB_SELECTED_CHILD_CREATOR_BIRTH_NOT_EXACT",
            "UNAVAILABLE","A1518_IDB_SELECTED_CHILD_CREATOR_BIRTH_NOT_EXACT",
            "CHILD_BIRTH_PROOF_OR_RETURN_INCOMPLETE",false);
        Child siblingChild=new Child();
        A1530IdBSessionAudit.observeChildLifecycleContext(source,5,creatorWrapper,siblingChild,parentItem,selectedLater,
            new Object(),new Object(),"POST_RETURN","UNAVAILABLE","A1518_IDB_SELECTED_CHILD_CREATOR_BIRTH_NOT_EXACT",
            "UNAVAILABLE","A1518_IDB_SELECTED_CHILD_CREATOR_BIRTH_NOT_EXACT",
            "CHILD_BIRTH_PROOF_OR_RETURN_INCOMPLETE",false);
        SourceAlbum sourceAlbum=new SourceAlbum("Exact album");
        SourceTrack sourceTrack=new SourceTrack("123456789","Exact song",
            java.util.Arrays.asList(new SourceArtist("First"),new SourceArtist("Second")),sourceAlbum);
        A1530IdBSessionAudit.observeSelectedDataSource(period,source,5,new Object(),"PREPARED_PERIOD_STORED");
        Object existingSession=new Object();
        A1530IdBSessionAudit.observePlaybackContext(null,null,-1L,existingSession,true,true,2,
            145000L,124000L,0.0f,"123456789","Existing song","Existing artist","Existing album",
            220000L,125000L,"EXACT_SET_PLAYBACK_STATE_CALLBACK");
        A1530IdBSessionAudit.observePlaybackContext(null,null,-1L,existingSession,false,true,2,
            145000L,124000L,0.0f,"123456789","Existing song","Existing artist","Existing album",
            220000L,128000L,"EXACT_SET_PLAYBACK_STATE_CALLBACK");
        A1530IdBSessionAudit.observeSelected(period,source,selected,5,"123456789","123456789",
            "ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY_INTERFACE_TYPED_FIELD_POINTS_TO_OTHER_INSTANCE",
            "17","Song","Artist","Album","Song","Artist","Album");
        A1530IdBSessionAudit.observeSelectedDataSource(period,source,5,new Object(),"PREPARED_PERIOD_CONFLICT_SAME_PERIOD_SOURCE_EPOCH");
        A1530IdBSessionAudit.observeSelected(period,source,selectedLater,5,"987654321","987654321",
            "SECOND_READ_CONTEXT_ONLY","18","Song later","Artist later","Album later",
            "Lag title","Lag artist","Lag album");
        A1530IdBSessionAudit.observeTrackShape(period,source,5,sourceTrack,sourceAlbum);
        Object period2=new Object(),source2=new Object(),selected2=new Object();
        SourceAlbum neighborAlbum=new SourceAlbum("Neighbor album");
        SourceTrack neighborTrack=new SourceTrack("987654321","Neighbor song",
            java.util.Arrays.asList(new SourceArtist("Neighbor artist")),neighborAlbum);
        A1530IdBSessionAudit.observeSelectedDataSource(period2,source2,6,new Object(),"PREPARED_PERIOD_STORED");
        A1530IdBSessionAudit.observeSelected(period2,source2,selected2,6,"987654321","987654321",
            "EXACT","19","Neighbor song","Neighbor artist","Neighbor album",
            "Neighbor song","Neighbor artist","Neighbor album");
        A1530IdBSessionAudit.observeTrackShape(period2,source2,6,neighborTrack,neighborAlbum);
        A1530IdBSessionAudit.observeFactory(period,source,5,nested,child,outer,
            new Object(),new Object(),new Object(),selectedLater,true,false);
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        A1530IdBSessionAudit.writeTo(out);
        String txt=new String(out.toByteArray(),StandardCharsets.UTF_8);
        check(txt.contains("A1_530_IDB_AUDIT_SUMMARY"),"summary");
        check(txt.contains("child_events=2")&&txt.contains("child_retained=2"),"distinct Child events retained");
        check(txt.contains("child_phase=POST_RETURN"),"Child phase and pre/post proof context");
        check(txt.contains("first_creator=123456789")&&txt.contains("last_creator=987654321"),"first/last creator values");
        check(txt.contains("first_selected_media_id=17")&&txt.contains("last_selected_media_id=18"),"first/last selected MediaItem values");
        check(txt.contains("selected_item_changes=1"),"selected item drift within one Period");
        check(txt.contains("selected_ds_conflict=YES"),"DataSource reference change retained");
        check(txt.contains("selected_ds_status=PREPARED_PERIOD_CONFLICT_SAME_PERIOD_SOURCE_EPOCH"),"last DataSource status");
        check(txt.contains("selected_title=Song+later"),"last selected metadata");
        check(txt.contains("typed_equals_child=false"),"no false direct link");
        check(txt.contains("nested_two_hop_child_paths=1"),"inner delegate");
        check(txt.contains("outer_direct_nested_edges=1"),"outer");
        check(txt.contains("metadata_proof=UNATTRIBUTED_UNTIL_FULL_IDB_GATE"),"no metadata proof");
        check(txt.contains("event=A1_548_IDB_PERIOD_NEIGHBOR")&&txt.contains("next_source_track_token=")
            &&txt.contains("next_period=")&&txt.contains("next_source="),
            "adjacent observed Period and object-reference context is exported as non-authoritative evidence");
        boolean neighborWithNextTrackToken=false;
        for(String line:txt.split("\\R")) {
            if(line.startsWith("event=A1_548_IDB_PERIOD_NEIGHBOR")
                    &&line.contains("next_source_track_token=")
                    &&!line.contains("next_source_track_token=NONE")) {
                neighborWithNextTrackToken=true;
                break;
            }
        }
        check(neighborWithNextTrackToken,"next observed Track object is distinguished by reference token");
        check(txt.contains("event=A1_548_IDB_PLAYBACK_CONTEXT"),"MediaSession playback context exported");
        check(txt.contains("first_state=PAUSED")&&txt.contains("last_state=PAUSED"),"paused session state retained");
        check(txt.contains("first_position_ms=145000")&&txt.contains("last_position_ms=145000"),
            "mid-track position retained without inferring the source device");
        check(txt.contains("first_position_age_ms=1000")&&txt.contains("last_position_age_ms=4000"),
            "position update age retained");
        check(txt.contains("first_title=Existing+song")&&txt.contains("last_title=Existing+song"),
            "session metadata linked to position");
        check(txt.contains("first_session_active=YES")&&txt.contains("last_session_active=NO"),
            "session active state transition retained");
        check(txt.contains("source_device=UNKNOWN")&&txt.contains("proof=SESSION_CONTEXT_ONLY_NOT_IDB"),
            "playback snapshot never attributes a device or confirms ID-B");
        check(txt.contains("playback_context_events=2"),"bounded playback context event count");
        check(txt.contains("proof=NONE"),"no ID-B admission");
        SignedRetry childPath=new SignedRetry(new SignedTarget());
        SignedRetry openedPath=new SignedRetry(new SignedTarget());
        SignedChild signedChild=new SignedChild(new SignedDelegate(childPath));
        SignedOuter signedOuter=new SignedOuter(openedPath);
        check(proof(signedChild,signedOuter,openedPath),
            "two distinct, exactly typed publisher factory branches are valid");
        String audit=A1530IdBSessionAudit.signedBranchPredicateAudit(
            signedChild,signedOuter,openedPath,
            SignedContract.class,SignedChild.class,SignedDelegate.class,
            SignedRetry.class,SignedOuter.class,SignedTarget.class);
        check(audit.contains("a1535_factory_gate=PREDICATES_PASS"),"A1-535 exact signed branches");
        check(audit.contains("a1535_outer_nested_same=YES"),"A1-535 exact outer link");
        String wrong=A1530IdBSessionAudit.signedBranchPredicateAudit(
            signedChild,signedOuter,childPath,
            SignedContract.class,SignedChild.class,SignedDelegate.class,
            SignedRetry.class,SignedOuter.class,SignedTarget.class);
        check(wrong.contains("a1535_outer_nested_same=NO"),"A1-535 reason isolates wrong outer link");
        check(wrong.contains("a1535_factory_gate=PREDICATE_FAILED"),
            "A1-535 never grants a mismatched factory");
        check(!proof(signedChild,signedOuter,childPath),
            "outer must point to the exact opened nested instance");
        check(!proof(signedChild,signedOuter,new SignedRetry(new SignedTarget())),
            "a third factory is not a valid match");
        check(!proof(new SignedChild(new SignedTarget()),signedOuter,openedPath),
            "child delegate must be the exact signed intermediate type");
        check(!proof(signedChild,new SignedOuter(new SignedChild(null)),openedPath),
            "outer target mismatch must be rejected");
        check(!proof(new AmbiguousChild(new SignedDelegate(childPath)),signedOuter,openedPath),
            "wrong factory class is rejected");
        check(!A1530IdBSessionAudit.exactSignedOf6Metadata(new Object()).full(),
            "cannot invent metadata from non-Of6 objects");
        check(txt.contains("a1535_selected_slots="),"A1-535 selected slots");
        check(txt.contains("a1535_parent_status="),"A1-535 parent metadata");
        check(txt.contains("a1535_factory_gate="),"A1-535 exact factory gate");
        // A1-537: source-derived original metadata, no MediaSession/timing fallback.
        // sourceAlbum/sourceTrack were created above for the expanded frame context.
        A1530IdBSessionAudit.SignedOriginalTrackMetadata original=original(sourceTrack,sourceAlbum);
        check(original.full()&&original.matches("123456789","123456789"),
            "signed original source track, setter and creator must match");
        check("First, Second".equals(original.artist),"signed Artist list");
        check(original(new SourceTrack("123456789","Exact song",
            java.util.Arrays.asList(new DerivedSourceArtist("Derived")),sourceAlbum),sourceAlbum).full(),
            "signed Artist subclass with exact inherited name is authentic");
        SourceTrack summaryTrack=new SourceTrack("123456789","Exact song",
            java.util.Arrays.<Object>asList(
                new SourceArtistSummary("artist-1","Summary Artist","Surrogate Artist")),
            sourceAlbum);
        A1530IdBSessionAudit.SignedOriginalTrackMetadata summary=originalWithSummary(
            summaryTrack,sourceAlbum);
        check(summary.full()&&summary.matches("123456789","123456789"),
            "signed audio.c ArtistSummary completes source metadata");
        check("Summary Artist".equals(summary.artist),
            "signed audio.c artistTitle field is used, not artistTitleSurrogate");
        check("SIGNED_ARTIST_LIST_C_1".equals(summary.artistShape),
            "diagnostic identifies exact signed ArtistSummary model");
        SourceTrack surrogateOnlyTrack=new SourceTrack("123456789","Exact song",
            java.util.Arrays.<Object>asList(
                new SourceArtistSummary("artist-1","","Surrogate Only")),
            sourceAlbum);
        A1530IdBSessionAudit.SignedOriginalTrackMetadata surrogateOnly=originalWithSummary(
            surrogateOnlyTrack,sourceAlbum);
        check(!surrogateOnly.full()
                &&"SIGNED_ARTIST_NAME_UNAVAILABLE".equals(surrogateOnly.artistShape),
            "artistTitleSurrogate is never used as a fallback");
        SourceTrack mixedTrack=new SourceTrack("123456789","Exact song",
            java.util.Arrays.<Object>asList(
                new SourceArtist("First"),new SourceArtistSummary("artist-2","Second","Second surrogate")),
            sourceAlbum);
        A1530IdBSessionAudit.SignedOriginalTrackMetadata mixed=originalWithSummary(
            mixedTrack,sourceAlbum);
        check(mixed.full()&&"First, Second".equals(mixed.artist)
                &&"SIGNED_ARTIST_LIST_MIXED_B_C_2".equals(mixed.artistShape),
            "only the two exact signed Artist models are accepted in a mixed list");
        SourceTrack unrelatedArtistTrack=new SourceTrack("123456789","Exact song",
            java.util.Arrays.<Object>asList(new Object()),sourceAlbum);
        A1530IdBSessionAudit.SignedOriginalTrackMetadata unrelatedArtist=originalWithSummary(
            unrelatedArtistTrack,sourceAlbum);
        check(!unrelatedArtist.full()
                &&"ARTIST_ITEM_NOT_SIGNED_TYPE".equals(unrelatedArtist.artistShape),
            "unrelated object with string fields is not accepted as an artist");
        check(!original(new SourceTrack("123456789","Exact song",
            java.util.Arrays.asList((SourceArtist)null),sourceAlbum),sourceAlbum).full(),
            "null signed artist never completes");
        check(!original.matches("0000","123456789"),"wrong neighboring track ID rejected");
        check(!original(sourceTrack,new SourceAlbum("Another album")).full(),
            "foreign album reference rejected");
        check(!original(new SourceTrack("123456789","",sourceTrack.artists,sourceAlbum),
            sourceAlbum).full(),"empty signed Track title rejected");
        A1530IdBSessionAudit.SignedOriginalTrackMetadata idOnly=original(
            new SourceTrack("123456789","Exact song",
                java.util.Collections.<SourceArtist>emptyList(),sourceAlbum),sourceAlbum);
        check(!idOnly.full(),"missing Artist keeps display metadata partial");
        check("123456789".equals(idOnly.id)&&"Exact song".equals(idOnly.title)
                &&"Exact album".equals(idOnly.album),
            "signed original Track ID remains independently available without Artist");
        check(!original(new SourceTrack("123456789","Exact song",
            java.util.Collections.<SourceArtist>emptyList(),sourceAlbum),
            sourceAlbum).full(),"missing artists must fail closed");
        check(!A1530IdBSessionAudit.typedSignedOriginalTrackMetadata(
            new Object(),sourceAlbum,SourceTrack.class,SourceAlbum.class,SourceArtist.class,
            "id","title","artists","album","title","name").full(),
            "unrelated Track cannot be authenticated");
        // Source-locked factory validator is called only after exact
        // Period/Source/Child/descriptor/DataSource issuer proof by StageB.
        SignedChild nullableChild=new SignedChild(null);
        check(sourceLocked(nullableChild,signedOuter,openedPath),
            "signed independent source branches allow exact typed null");
        check(!proof(nullableChild,signedOuter,openedPath),
            "old strict signed branch validator remains unchanged");
        check(!sourceLocked(nullableChild,signedOuter,childPath),
            "neighbor nested factory must not match");
        SignedDelegate exactDirectDelegate=new SignedDelegate(childPath);
        check(sourceLockedConcrete(new DirectT24SignedChild(exactDirectDelegate),
            DirectT24SignedChild.class,signedOuter,openedPath),
            "A1-542 exact concrete signed delegate -> retry branch");
        check(sourceLockedConcrete(new InheritedSignedChild(exactDirectDelegate),
            InheritedSignedChild.class,signedOuter,openedPath),
            "A1-542 exact inherited CC2$a-like field is allowed");
        check(!sourceLockedConcrete(new DirectT24SignedChild(null),
            DirectT24SignedChild.class,signedOuter,openedPath),
            "A1-542 missing concrete delegate never grants ID-B");
        check(!sourceLockedConcrete(new DirectT24SignedChild(exactDirectDelegate),
            DirectT24SignedChild.class,signedOuter,childPath),
            "A1-542 prefetched same-type nested factory is rejected");
        check(!sourceLockedConcrete(new AmbiguousDirectT24SignedChild(exactDirectDelegate),
            AmbiguousDirectT24SignedChild.class,signedOuter,openedPath),
            "A1-542 two candidate delegate fields are ambiguous");
        check(!sourceLockedConcrete(new InheritedSignedChild(new SignedTarget()),
            InheritedSignedChild.class,signedOuter,openedPath),
            "A1-542 inherited unexpected signed target is rejected");
        check(!sourceLocked(new SignedChild(new SignedTarget()),signedOuter,openedPath),
            "wrong non-null delegate type rejected");
        check(!sourceLocked(new AmbiguousChild(null),signedOuter,openedPath),
            "wrong child factory owner class rejected");
        check(!sourceLocked(nullableChild,new SignedOuter(null),openedPath),
            "missing outer->nested signed reference rejected");
        check(!sourceLocked(nullableChild,signedOuter,new SignedRetry(new SignedTarget())),
            "prefetched third nested factory rejected");
        String nullableAudit=A1530IdBSessionAudit.signedBranchPredicateAudit(
            nullableChild,signedOuter,openedPath,SignedContract.class,SignedChild.class,
            SignedDelegate.class,SignedRetry.class,SignedOuter.class,SignedTarget.class);
        check(nullableAudit.contains("a1537_child_typed_field_state=EXACT_TYPED_NULL"),
            "exact typed null must be distinguished from unreadable reflection");
        check(nullableAudit.contains("a1537_source_locked_independent_branch=YES"),
            "source-locked positive must be visible in one diagnostic frame");
        check(txt.contains("a1537_source_track_status="),"signed Track status exported");
        check(txt.contains("a1537_source_id_matches_creator_setter="),
            "original Track vs creator/setter compare exported");
        A1530IdBSessionAudit.observeTrackShape(period,source,5,sourceTrack,sourceAlbum);
        ByteArrayOutputStream a1542=new ByteArrayOutputStream();
        A1530IdBSessionAudit.writeTo(a1542);
        String diagnostic=a1542.toString("UTF-8");
        check(diagnostic.contains("a1542_source_artist_first_type="),
            "A1-542 bounded signed artist runtime class exported");
        String a1542Predicate=A1530IdBSessionAudit.signedBranchPredicateAudit(
            signedChild,signedOuter,openedPath,SignedContract.class,SignedChild.class,
            SignedDelegate.class,SignedRetry.class,SignedOuter.class,SignedTarget.class);
        check(a1542Predicate.contains("a1542_child_t24_field_state="),
            "A1-542 exact concrete delegate state audited for signed fixtures");
        check(diagnostic.contains("a1542_original_title_vs_display="),
            "A1-542 source-title vs display is not acceptance proof");
        check(diagnostic.contains("a1542_display_matches_previous_source_title="),
            "A1-542 previous-source title lag is observable but never accepted");
        System.out.println("A1_545_SIGNED_ARTIST_SUMMARY_C_METADATA_CORRELATION_JVM_PASS");
        System.out.println("A1_542_CONCRETE_SIGNED_FACTORY_ARTIST_HIERARCHY_TRANSITION_AUDIT_FAIL_CLOSED_JVM_PASS");
        System.out.println("A1_537_SOURCE_LOCKED_FACTORY_ORIGINAL_TRACK_IDB_FAIL_CLOSED_JVM_PASS");
        System.out.println("A1_535_COMPREHENSIVE_IDB_READONLY_JVM_PASS");
        System.out.println("A1_532_SIGNED_BRANCH_FACTORY_AND_METADATA_FAIL_CLOSED_JVM_PASS");
        System.out.println("A1_530_COMPREHENSIVE_IDB_READONLY_JVM_PASS");
    }
}
