package pro.celikom.a1exitwitness;
public final class A1513IdBReadOnlyWitnessTest {
 private static void v(boolean ok,String name){if(!ok)throw new AssertionError(name);}
 private static StageBAudioEvidence.CurrentPeriodSourceTrackId currentIdentity(
     Object source,Object track,Object wrapper,Object album,long epoch) {
  StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
      new StageBAudioEvidence.CurrentPeriodSourceTrackId();
  identity.status="SOURCE_SETTER_ID_UNAVAILABLE";
  identity.creatorKey="123456789";
  identity.source=source;identity.track=track;identity.wrapper=wrapper;identity.album=album;
  identity.setterEpoch=epoch;
  return identity;
 }
 private static StageBAudioEvidence.A1513IdBMediaItemIdentity sameReadResolution(
     String status,Object period,Object source,Object track,Object wrapper,Object album,
     Object selected,Object parent,Object originalChild,Object descriptor,Object dataSource,
     long epoch,String issuerId,String setterId,boolean issuerExact,String issuerStatus) {
  return new StageBAudioEvidence.A1513IdBMediaItemIdentity(status,period,source,track,wrapper,album,
      selected,parent,originalChild,descriptor,null,null,null,dataSource,epoch,100000L,
      issuerId,setterId,"CREATOR_KEY_CONFIRMED_BY_EXACT_TRACK_FIELD_FILEINFO_ISSUER",
      "SOURCE_SETTER_ID_UNAVAILABLE",issuerExact,false,issuerStatus,
      "MEDIAITEM_PRODUCER_FRAME_NOT_OBSERVED","NOT_REQUIRED_FOR_IDB_CORE");
 }
 private static void sameReadResolutionGate() {
  Object period=new Object(),source=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
  Object selectedChild=new Object(),originalParent=new Object(),originalChild=new Object();
  Object descriptor=new Object(),dataSource=new Object();
  long epoch=52L;
  StageBAudioEvidence.CurrentPeriodSourceTrackId identity=
      currentIdentity(source,track,wrapper,album,epoch);
  String exactIssuer="EXACT_FILEINFO_API_ARGUMENT_FOR_SAME_TRACK_REFERENCE"
      +";TRACK_FIELD_BIND=ISSUER_EVIDENCE_STORED_TRACK_FIELD_EXACT";
  StageBAudioEvidence.A1513IdBMediaItemIdentity resolution=sameReadResolution(
      "EXACT",period,source,track,wrapper,album,selectedChild,originalParent,
      originalChild,descriptor,dataSource,epoch,"46191863","123456789",true,exactIssuer);
  v(originalParent!=selectedChild,"fixture keeps original parent and selected child distinct");
  v(!resolution.issuerId.equals(identity.creatorKey),
      "FileInfo issuer ID is distinct from the public Track ID in this fixture");
  v(StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      resolution,period,source,identity,selectedChild),
      "exact same-read derived child is accepted without equating it to original parent");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      resolution,new Object(),source,identity,selectedChild),"different Period rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      resolution,period,new Object(),identity,selectedChild),"different Source rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      resolution,period,source,identity,new Object()),"different selected MediaItem rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,new Object(),wrapper,album,selectedChild,
          originalParent,originalChild,descriptor,dataSource,epoch,"46191863","123456789",true,exactIssuer),
      period,source,identity,selectedChild),"different Track rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,new Object(),album,selectedChild,
          originalParent,originalChild,descriptor,dataSource,epoch,"46191863","123456789",true,exactIssuer),
      period,source,identity,selectedChild),"different Wrapper rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,new Object(),selectedChild,
          originalParent,originalChild,descriptor,dataSource,epoch,"46191863","123456789",true,exactIssuer),
      period,source,identity,selectedChild),"different Album rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,album,selectedChild,
          null,originalChild,descriptor,dataSource,epoch,"46191863","123456789",true,exactIssuer),
      period,source,identity,selectedChild),"missing original parent rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,album,selectedChild,
          originalParent,null,descriptor,dataSource,epoch,"46191863","123456789",true,exactIssuer),
      period,source,identity,selectedChild),"missing original Child rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,album,selectedChild,
          originalParent,originalChild,null,dataSource,epoch,"46191863","123456789",true,exactIssuer),
      period,source,identity,selectedChild),"missing descriptor rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,album,selectedChild,
          originalParent,originalChild,descriptor,null,epoch,"46191863","123456789",true,exactIssuer),
      period,source,identity,selectedChild),"missing prepared DataSource rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,album,selectedChild,
          originalParent,originalChild,descriptor,dataSource,epoch+1,"46191863","123456789",true,exactIssuer),
      period,source,identity,selectedChild),"setter epoch mismatch rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,album,selectedChild,
          originalParent,originalChild,descriptor,dataSource,epoch,"46191863","987654321",true,exactIssuer),
      period,source,identity,selectedChild),"public setter ID mismatch rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,album,selectedChild,
          originalParent,originalChild,descriptor,dataSource,epoch,"46191863","123456789",false,exactIssuer),
      period,source,identity,selectedChild),"issuer boolean mismatch rejected");
  v(!StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(
      sameReadResolution("EXACT",period,source,track,wrapper,album,selectedChild,
          originalParent,originalChild,descriptor,dataSource,epoch,"46191863","123456789",true,
          "ISSUER_EVIDENCE_TRACK_ID_MISMATCH"),
      period,source,identity,selectedChild),"issuer status mismatch rejected");
 }
 private static final class F {
  final Object child=new Object(),parent=new Object(),selected=new Object(),descriptor=new Object(),factory=new Object(),source=new Object(),track=new Object(),wrapper=new Object(),album=new Object(),period=new Object(),ds=new Object();
  final long epoch=12,born=100000;final A1513IdBReadOnlyWitness w=new A1513IdBReadOnlyWitness();
  F(){v("CHILD_BIRTH_STORED".equals(w.recordChildBirth(child,parent,selected,descriptor,factory,source,track,wrapper,album,epoch,100100)),"child");v("PREPARED_PERIOD_STORED".equals(w.recordPreparedPeriod(period,source,track,album,ds,epoch)),"period");v("ISSUER_EVIDENCE_STORED_TRACK_BOUND".equals(w.recordIssuerEvidence("123456789",100025,track)),"issuer");}
  A1513IdBReadOnlyWitness.Resolution r(Object p,Object s,Object t,Object wr,Object a,Object item,long e,String id,long b){return w.resolve(p,s,t,wr,a,item,e,id,b);}
 }

 private static void currentSignedReadProofGate(){
  Object source=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
  Object ds=new Object(),holder=new Object();long epoch=62L;
  String id="35680966";
  StageBAudioEvidence.A1562SourceReadProof proof=
      new StageBAudioEvidence.A1562SourceReadProof(
          "EXACT_SIGNED_CURRENT_SOURCE_READ",id,
          "SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE",
          source,wrapper,track,album,ds,epoch);
  Object[] before={"MATCH",source,wrapper,track,album,Long.valueOf(epoch),null,holder};
  Object[] after=before.clone();
  String exact="EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK";
  v(exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,after,proof,ds)),"first/current cached track with no setter or MediaItem accepted");
  after[6]=id;
  v(exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,after,proof,ds)),"exact late original setter remains accepted");
  after[6]="90000001";
  v(!exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,after,proof,ds)),"conflicting late setter rejected");
  after[6]=null;
  v(!exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,after,proof,new Object())),"neighbour's prefetched DataSource rejected");
  String[] slots={"SOURCE_CHANGED","WRAPPER_CHANGED","TRACK_CHANGED","ALBUM_CHANGED",
      "GENERATION_CHANGED","PERIOD_CHANGED","NO_CURRENT_SLOT","SELECTED_PERIOD_CHANGED"};
  for(int n=0;n<slots.length;n++){
   Object[] mutated=before.clone();
   switch(n){
    case 0:mutated[1]=new Object();break;
    case 1:mutated[2]=new Object();break;
    case 2:mutated[3]=new Object();break;
    case 3:mutated[4]=new Object();break;
    case 4:mutated[5]=Long.valueOf(epoch+1);break;
    case 5:mutated[7]=new Object();break;
    case 6:mutated[0]="SLOT_DIFFERENT";break;
    default:mutated[7]=null;break;
   }
   v(!exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
       before,mutated,proof,ds)),"no false-positive on "+slots[n]);
  }
  v(!exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,null,proof,ds)),"Stop/Start missing owner rejected");
  v(!exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,after,new StageBAudioEvidence.A1562SourceReadProof(
          "SIGNED_TRACK_MISMATCH",id,"SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE",
          source,wrapper,track,album,ds,epoch),ds)),"signed ID conflict rejected");
  v(!exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,after,new StageBAudioEvidence.A1562SourceReadProof(
          "EXACT_SIGNED_CURRENT_SOURCE_READ",id,
          "SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_PARTIAL",
          source,wrapper,track,album,ds,epoch),ds)),"unsigned/partial Track rejected");
  after[6]=id;
  v(!exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,after,new StageBAudioEvidence.A1562SourceReadProof(
          "EXACT_SIGNED_CURRENT_SOURCE_READ","90000001",
          "SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE",
          source,wrapper,track,album,ds,epoch),ds)),"owner setter mismatch rejected");
  v(!exact.equals(A1513IdBReadOnlyWitness.resolveExactCurrentSourceRead(
      before,after,new StageBAudioEvidence.A1562SourceReadProof(
          "EXACT_SIGNED_CURRENT_SOURCE_READ",id,
          "SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE",
          source,wrapper,track,album,ds,epoch+1),ds)),"stale epoch rejected");
 }

 private static void pendingCreatorFlowGate(){
  v("PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED".equals(
      StageBAudioEvidence.a1562PendingCreatorFlowGate(true,12,false,false)),
      "exact scope-12 creator birth waits for the same Track Flow emission");
  v("EXACT".equals(StageBAudioEvidence.a1562PendingCreatorFlowGate(true,12,true,true)),
      "scope-12 creator birth becomes exact after the same Track enters Flow");
  v("PENDING_SOURCE_CREATOR_FLOW_NOT_EXACT".equals(
      StageBAudioEvidence.a1562PendingCreatorFlowGate(true,12,true,false)),
      "a missing Flow item after the later-emission flag remains a hard rejection");
  v("EXACT".equals(StageBAudioEvidence.a1562PendingCreatorFlowGate(true,14,false,true)),
      "scope-14 birth keeps its existing already-in-Flow behavior");
  v("PENDING_SOURCE_CREATOR_BIRTH_NOT_EXACT".equals(
      StageBAudioEvidence.a1562PendingCreatorFlowGate(false,12,false,false)),
      "conflicted or mismatched creator birth remains rejected");
  v("PENDING_SOURCE_CREATOR_BIRTH_NOT_EXACT".equals(
      StageBAudioEvidence.a1562PendingCreatorFlowGate(true,13,false,true)),
      "unsupported creator scope remains rejected");
  v(StageBAudioEvidence.isA1562PendingProofWaitStatus(
      "PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED"),
      "only delayed same-Track Flow is classified as a transient proof state");
  v(StageBAudioEvidence.isA1562PendingProofWaitStatus(
      "PENDING_SIGNED_TRACK_ID_NOT_READY"),
      "missing signed ID remains a transient proof state");
  v(!StageBAudioEvidence.isA1562PendingProofWaitStatus(
      "PENDING_SOURCE_CREATOR_FLOW_NOT_EXACT"),
      "a broken Flow identity remains terminal");
  v(!StageBAudioEvidence.isA1562PendingProofWaitStatus(
      "PENDING_DATASOURCE_MISMATCH"),
      "DataSource mismatch remains terminal");
 }
 private static void pendingFirstPositiveReadRetryGate(){
  A1513IdBReadOnlyWitness witness=new A1513IdBReadOnlyWitness();
  Object source=new Object(),wrapper=new Object(),track=new Object(),album=new Object();
  Object dataSource=new Object(),holder=new Object();
  long epoch=77L,firstReadAt=1000L;
  A1513IdBReadOnlyWitness.PendingSourceRead pending=
      witness.recordPendingSourceRead(source,wrapper,track,album,dataSource,holder,
          epoch,null,"SRC_FIRST_POSITIVE_READ",firstReadAt);
  v(pending!=null,"unknown first-read creator ID is retained as a pending exact read");
  v(witness.recordPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,null,"SRC_DUPLICATE",firstReadAt+10)==pending,
      "same first-read tuple is deduplicated");
  v(witness.findPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,"123456789",firstReadAt+100)==pending,
      "later signed creator ID may resolve the same pending source read");
  v(witness.findPendingSourceRead(source,wrapper,track,album,new Object(),holder,
      epoch,"123456789",firstReadAt+100)==null,
      "different DataSource cannot inherit pending first-read evidence");
  v(witness.recordPendingSourceRead(source,wrapper,new Object(),album,dataSource,holder,
      epoch,null,"SRC_CONFLICT",firstReadAt+100)==null,
      "same Source and generation cannot be rebound to a different Track");
  v(witness.findPendingSourceRead(new Object(),wrapper,track,album,dataSource,holder,
      epoch,"123456789",firstReadAt+100)==null,
      "different Source cannot inherit pending first-read evidence");
  v(witness.findPendingSourceRead(source,wrapper,track,album,dataSource,new Object(),
      epoch,"123456789",firstReadAt+100)==null,
      "different owner holder cannot inherit pending first-read evidence");
  v(witness.findPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch+1,"123456789",firstReadAt+100)==null,
      "different setter generation cannot inherit pending first-read evidence");
  v(witness.consumePendingSourceRead(pending),"successful late proof consumes pending evidence");
  v(witness.findPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,"123456789",firstReadAt+200)==null,
      "consumed first-read evidence cannot be reused");
  A1513IdBReadOnlyWitness setterBound=new A1513IdBReadOnlyWitness();
  A1513IdBReadOnlyWitness.PendingSourceRead fixed=
      setterBound.recordPendingSourceRead(source,wrapper,track,album,dataSource,holder,
          epoch,"123456789","SRC_FIXED_SETTER",2000L);
  v(fixed!=null,"known setter ID may be retained");
  v(setterBound.findPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,null,2100L)==null,
      "missing later setter cannot erase an original setter constraint");
  v(setterBound.findPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,"900000001",2100L)==null,
      "conflicting later setter ID rejects pending proof");
  v(setterBound.findPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,"123456789",2100L)==fixed,
      "same original setter ID retains pending proof");
  A1513IdBReadOnlyWitness expiring=new A1513IdBReadOnlyWitness();
  expiring.recordPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,null,"SRC_EXPIRES",3000L);
  v(expiring.findPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,"123456789",3000L+A1513IdBReadOnlyWitness.PENDING_SOURCE_READ_MAX_AGE_MS+1L)==null,
      "pending first-read evidence expires after its bounded age");
 }
 private static boolean contains(String[] events,String needle){
  if(events==null)return false;
  for(String event:events)if(event!=null&&event.contains(needle))return true;
  return false;
 }
 private static final class ManualScheduler implements A1562PendingSourceReadWakeup.Scheduler {
  final java.util.ArrayList<Runnable> tasks=new java.util.ArrayList<>();
  final java.util.ArrayList<Long> delays=new java.util.ArrayList<>();
  public void postDelayed(Runnable task,long delayMs){tasks.add(task);delays.add(delayMs);}
  void runNext(){
   if(tasks.isEmpty())throw new AssertionError("no scheduled pending-read wake-up");
   Runnable task=tasks.remove(0);
   if(!delays.isEmpty())delays.remove(0);
   task.run();
  }
 }
 private static void pendingSourceReadOwnerAndWakeupGates(){
  A1513IdBReadOnlyWitness witness=new A1513IdBReadOnlyWitness();
  Object source=new Object(),wrapper=new Object(),track=new Object(),album=new Object();
  Object dataSource=new Object(),holder=new Object();
  long epoch=88L,firstReadAt=10_000L;
  A1513IdBReadOnlyWitness.PendingSourceRead pending=
      witness.recordPendingSourceRead(source,wrapper,track,album,dataSource,holder,
          epoch,null,"SRC_FIRST_POSITIVE_READ",firstReadAt);
  Object[] owner={"MATCH",source,wrapper,track,album,Long.valueOf(epoch),null,holder};
  long lateAt=firstReadAt+60_001L;
  v("PENDING_EXACT".equals(A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
      pending,owner,dataSource,lateAt)),
      "same exact owner tuple remains eligible after 60 seconds");
  StageBAudioEvidence.A1562SourceReadProof proof=
      new StageBAudioEvidence.A1562SourceReadProof(
          "EXACT_SIGNED_CURRENT_SOURCE_READ","123456789",
          "SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE",
          source,wrapper,track,album,dataSource,epoch);
  v("EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK".equals(
      A1513IdBReadOnlyWitness.resolvePendingSourceRead(
          pending,owner,owner,proof,dataSource,lateAt)),
      "late exact signed original Track ID resolves the same pending read");
  String staleMediaSessionSnapshot="75371594";
  v(!staleMediaSessionSnapshot.equals(proof.id),
      "stale MediaSession snapshot is not substituted for the signed Track ID");
  Object[] changed=owner.clone();changed[1]=new Object();
  v("PENDING_SOURCE_CHANGED".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          pending,changed,dataSource,lateAt)),"different Source rejected");
  changed=owner.clone();changed[2]=new Object();
  v("PENDING_WRAPPER_CHANGED".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          pending,changed,dataSource,lateAt)),"different Wrapper rejected");
  changed=owner.clone();changed[3]=new Object();
  v("PENDING_TRACK_CHANGED".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          pending,changed,dataSource,lateAt)),"different Track rejected");
  changed=owner.clone();changed[4]=new Object();
  v("PENDING_ALBUM_CHANGED".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          pending,changed,dataSource,lateAt)),"different Album rejected");
  changed=owner.clone();changed[5]=Long.valueOf(epoch+1L);
  v("PENDING_SETTER_EPOCH_CHANGED".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          pending,changed,dataSource,lateAt)),"different setter epoch rejected");
  changed=owner.clone();changed[7]=new Object();
  v("PENDING_HOLDER_CHANGED".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          pending,changed,dataSource,lateAt)),"different owner holder rejected");
  v("PENDING_DATASOURCE_MISMATCH".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          pending,owner,new Object(),lateAt)),"different DataSource rejected");
  changed=owner.clone();changed[6]="900000001";
  v("PENDING_SIGNED_ID_OWNER_SETTER_CONFLICT".equals(
      A1513IdBReadOnlyWitness.resolvePendingSourceRead(
          pending,changed,changed,proof,dataSource,lateAt)),
      "late signed ID cannot override a conflicting owner setter ID");
  v("PENDING_TTL_EXPIRED".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          pending,owner,dataSource,firstReadAt
              +A1513IdBReadOnlyWitness.PENDING_SOURCE_READ_MAX_AGE_MS+1L)),
      "pending read expires after the 90-second TTL");
  A1513IdBReadOnlyWitness setterBound=new A1513IdBReadOnlyWitness();
  A1513IdBReadOnlyWitness.PendingSourceRead fixed=
      setterBound.recordPendingSourceRead(source,wrapper,track,album,dataSource,holder,
          epoch,"123456789","SRC_FIXED_SETTER",firstReadAt);
  changed=owner.clone();changed[6]="900000001";
  v("PENDING_SETTER_ID_CHANGED".equals(
      A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
          fixed,changed,dataSource,lateAt)),
      "a changed original setter ID blocks late confirmation");
 }
 private static void pendingWakeupWithoutRendererCallback(){
  A1513IdBReadOnlyWitness witness=new A1513IdBReadOnlyWitness();
  Object source=new Object(),wrapper=new Object(),track=new Object(),album=new Object();
  Object dataSource=new Object(),holder=new Object();
  long epoch=91L,firstReadAt=20_000L;
  witness.recordPendingSourceRead(source,wrapper,track,album,dataSource,holder,
      epoch,null,"SRC_FIRST_POSITIVE_READ",firstReadAt);
  Object[] owner={"MATCH",source,wrapper,track,album,Long.valueOf(epoch),null,holder};
  ManualScheduler scheduler=new ManualScheduler();
  long[] clock={firstReadAt};
  boolean[] creatorFlowEmitted={false},signedIdReady={false};
  int[] rendererCallbacks={0},confirmed={0};
  A1562PendingSourceReadWakeup wakeup=new A1562PendingSourceReadWakeup(
      (task,delay)->scheduler.postDelayed(task,delay),
      ()->clock[0],
      now->witness.snapshotPendingSourceReads(now),
      (candidate,now)->{
       if(!"PENDING_EXACT".equals(
           A1513IdBReadOnlyWitness.pendingSourceReadOwnerStatus(
               candidate,owner,dataSource,now))){
        witness.rejectPendingSourceRead(candidate,"PENDING_OWNER_CHANGED",now);
        return;
       }
       String creatorFlowStatus=StageBAudioEvidence.a1562PendingCreatorFlowGate(
           true,12,creatorFlowEmitted[0],creatorFlowEmitted[0]);
       if(!"EXACT".equals(creatorFlowStatus)){
        if(StageBAudioEvidence.isA1562PendingProofWaitStatus(creatorFlowStatus)){
         candidate.shouldEmitDiagnostic(creatorFlowStatus,now);
         return;
        }
        witness.rejectPendingSourceRead(candidate,creatorFlowStatus,now);
        return;
       }
       if(!signedIdReady[0]){
        candidate.shouldEmitDiagnostic("PENDING_SIGNED_TRACK_ID_NOT_READY",now);
        return;
       }
       StageBAudioEvidence.A1562SourceReadProof lateProof=
           new StageBAudioEvidence.A1562SourceReadProof(
               "EXACT_SIGNED_CURRENT_SOURCE_READ","123456789",
               "SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE",
               source,wrapper,track,album,dataSource,epoch);
       String result=A1513IdBReadOnlyWitness.resolvePendingSourceRead(
           candidate,owner,owner,lateProof,dataSource,now);
       if("EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK".equals(result)){
        confirmed[0]++;
        witness.consumePendingSourceRead(candidate);
       }else witness.rejectPendingSourceRead(candidate,result,now);
      });
  wakeup.start();
  v(scheduler.tasks.size()==1&&scheduler.delays.get(0)==0L,
      "pending tuple schedules a bounded read-only wake-up");
  scheduler.runNext();
  v(confirmed[0]==0&&witness.snapshotPendingSourceReads(clock[0]).length==1,
      "first scheduled check keeps the exact tuple pending until the same Track enters Flow");
  v(scheduler.tasks.size()==1
      &&scheduler.delays.get(0)==A1562PendingSourceReadWakeup.DEFAULT_RECHECK_INTERVAL_MS,
      "bounded recheck reschedules at one-second intervals only while pending");
  clock[0]=firstReadAt+1_000L;
  creatorFlowEmitted[0]=true;
  scheduler.runNext();
  v(confirmed[0]==0&&witness.snapshotPendingSourceReads(clock[0]).length==1,
      "same-Track Flow emission releases only the Flow gate; signed ID may still be pending");
  clock[0]=firstReadAt+60_001L;
  signedIdReady[0]=true;
  scheduler.runNext();
  v(confirmed[0]==1&&rendererCallbacks[0]==0,
      "late signed ID confirms the original pending tuple without another renderer callback");
  v(witness.snapshotPendingSourceReads(clock[0]).length==0,
      "successful scheduled proof consumes the original pending tuple");
 }
 private static void pendingSourceReadCapacityAndWeakExpiry(){
  A1513IdBReadOnlyWitness capacity=new A1513IdBReadOnlyWitness();
  Object[] refs=new Object[17*6];
  for(int i=0;i<17;i++){
   Object source=new Object(),wrapper=new Object(),track=new Object();
   Object album=new Object(),dataSource=new Object(),holder=new Object();
   refs[i*6]=source;refs[i*6+1]=wrapper;refs[i*6+2]=track;
   refs[i*6+3]=album;refs[i*6+4]=dataSource;refs[i*6+5]=holder;
   v(capacity.recordPendingSourceRead(source,wrapper,track,album,dataSource,holder,
       100L+i,null,"CAPACITY_TEST",1_000L+i)!=null,
       "bounded pending slot accepted");
  }
  v(refs[0]!=null&&refs[refs.length-1]!=null,
      "capacity test keeps all source tuples strongly reachable");
  v(capacity.snapshotPendingSourceReads(2_000L).length==16,
      "pending registry never exceeds sixteen records");
  v(contains(capacity.drainPendingSourceReadDiagnostics(),"CAPACITY_LIMIT_16"),
      "capacity eviction has an explicit diagnostic reason");
  A1513IdBReadOnlyWitness weak=new A1513IdBReadOnlyWitness();
  A1513IdBReadOnlyWitness.PendingSourceRead lost=
      weak.recordPendingSourceRead(new Object(),new Object(),new Object(),
          new Object(),new Object(),new Object(),1L,null,"WEAK_TEST",3_000L);
  lost.track.clear();
  v(weak.snapshotPendingSourceReads(3_001L).length==0,
      "lost weak Track reference expires the pending record");
  v(contains(weak.drainPendingSourceReadDiagnostics(),"WEAK_REFERENCE_LOST"),
      "weak-reference expiry has an explicit diagnostic reason");
 }
 public static void main(String[] args){
  sameReadResolutionGate();
  v(A1513IdBReadOnlyWitness.isExactSameTrackIssuerEvidence(
      "EXACT_FILEINFO_API_ARGUMENT_FOR_SAME_TRACK_REFERENCE;TRACK_FIELD_BIND=ISSUER_EVIDENCE_DUPLICATE_TRACK_FIELD_EXACT"),
      "decorated exact same-Track issuer status accepted");
  v(!A1513IdBReadOnlyWitness.isExactSameTrackIssuerEvidence(
      "ISSUER_EVIDENCE_TRACK_ID_MISMATCH;TRACK_FIELD_BIND=ISSUER_EVIDENCE_CONFLICT_SAME_TRACK"),
      "mismatched issuer status rejected");
  F f=new F();f.w.recordProducerItem(f.selected,1,44);A1513IdBReadOnlyWitness.Resolution x=f.r(f.period,f.source,f.track,f.wrapper,f.album,f.selected,f.epoch,"123456789",f.born);
  v("EXACT".equals(x.status)&&x.issuerExact&&x.producerExact,"exact");v(x.child.parentItem==f.parent&&x.child.derivedItem==f.selected&&x.prepared.dataSource==f.ds,"refs");
  F sibling=new F();v("SELECTED_ITEM_NOT_EXACT_CHILD_OF_SOURCE".equals(sibling.r(sibling.period,sibling.source,sibling.track,sibling.wrapper,sibling.album,new Object(),sibling.epoch,"123456789",sibling.born).status),"sibling");
  F source=new F();v("NO_EXACT_CHILD_BIRTH".equals(source.r(source.period,new Object(),source.track,source.wrapper,source.album,source.selected,source.epoch,"123456789",source.born).status),"source");
  F period=new F();v("NO_EXACT_PREPARED_PERIOD".equals(period.r(new Object(),period.source,period.track,period.wrapper,period.album,period.selected,period.epoch,"123456789",period.born).status),"period ref");
  F epoch=new F();v("NO_EXACT_CHILD_BIRTH".equals(epoch.r(epoch.period,epoch.source,epoch.track,epoch.wrapper,epoch.album,epoch.selected,epoch.epoch+1,"123456789",epoch.born).status),"epoch");
  F stale=new F();A1513IdBReadOnlyWitness.Resolution sameTrackLongLived=stale.r(stale.period,stale.source,stale.track,stale.wrapper,stale.album,stale.selected,stale.epoch,"123456789",stale.born-30001);
  v("EXACT".equals(sameTrackLongLived.status)&&"EXACT_FILEINFO_API_ARGUMENT_FOR_SAME_TRACK_REFERENCE".equals(sameTrackLongLived.issuerStatus),"same Track reference is authoritative independent of timing");
  F noIssuer=new F();A1513IdBReadOnlyWitness.Resolution noIssuerResult=noIssuer.r(noIssuer.period,noIssuer.source,noIssuer.track,noIssuer.wrapper,noIssuer.album,noIssuer.selected,noIssuer.epoch,"987654321",noIssuer.born);
  v("NO_EXACT_ISSUER_EVIDENCE".equals(noIssuerResult.status),"no issuer");
  v(!A1513IdBReadOnlyWitness.confirmsPublicTrackId(noIssuerResult,"123456789","123456789","123456789"),
      "missing FileInfo issuer never confirms ID-B");
  F conflict=new F();v("CHILD_BIRTH_CONFLICT_SAME_SOURCE_EPOCH".equals(conflict.w.recordChildBirth(new Object(),conflict.parent,new Object(),conflict.descriptor,new Object(),conflict.source,conflict.track,conflict.wrapper,conflict.album,conflict.epoch,100101)),"conflict birth");v("AMBIGUOUS_CHILD_BIRTH".equals(conflict.r(conflict.period,conflict.source,conflict.track,conflict.wrapper,conflict.album,conflict.selected,conflict.epoch,"123456789",conflict.born).status),"ambiguous birth");
  F conflictDs=new F();v("PREPARED_PERIOD_CONFLICT_SAME_PERIOD_SOURCE_EPOCH".equals(conflictDs.w.recordPreparedPeriod(conflictDs.period,conflictDs.source,conflictDs.track,conflictDs.album,new Object(),conflictDs.epoch)),"conflict ds");v("AMBIGUOUS_PREPARED_PERIOD".equals(conflictDs.r(conflictDs.period,conflictDs.source,conflictDs.track,conflictDs.wrapper,conflictDs.album,conflictDs.selected,conflictDs.epoch,"123456789",conflictDs.born).status),"ambiguous ds");
  F optional=new F();A1513IdBReadOnlyWitness.Resolution noProducer=optional.r(optional.period,optional.source,optional.track,optional.wrapper,optional.album,optional.selected,optional.epoch,"123456789",optional.born);
  v("EXACT".equals(noProducer.status)&&!noProducer.producerExact,"producer optional");
  v(A1513IdBReadOnlyWitness.confirmsPublicTrackId(noProducer,"123456789","123456789","123456789"),
      "exact same-period FileInfo and signed Track ID confirm ID-B without producer or Artist metadata");
  v(!A1513IdBReadOnlyWitness.confirmsPublicTrackId(noProducer,"123456789","987654321","123456789"),
      "setter ID mismatch rejects ID-B");
  v(!A1513IdBReadOnlyWitness.confirmsPublicTrackId(noProducer,"123456789","123456789","987654321"),
      "neighboring original Track ID rejects ID-B");
  v(!A1513IdBReadOnlyWitness.confirmsPublicTrackId(noProducer,"0","0","0"),
      "non-public numeric ID rejects ID-B");
  // A1-516: before-prepare may not have a DataSource. Never fabricate
  // the prepared-period join; only the later exact same reference can add it.
  A1513IdBReadOnlyWitness deferred=new A1513IdBReadOnlyWitness();
  Object dChild=new Object(),dParent=new Object(),dSelected=new Object(),dDescriptor=new Object(),
      dFactory=new Object(),dSource=new Object(),dTrack=new Object(),dWrapper=new Object(),
      dAlbum=new Object(),dPeriod=new Object(),dDataSource=new Object();
  v("CHILD_BIRTH_STORED".equals(deferred.recordChildBirth(dChild,dParent,dSelected,
      dDescriptor,dFactory,dSource,dTrack,dWrapper,dAlbum,21L,300025L)),"deferred child");
  v("PREPARED_PERIOD_INPUT_INCOMPLETE".equals(deferred.recordPreparedPeriod(
      dPeriod,dSource,dTrack,dAlbum,null,21L)),"early null datasource fail closed");
  deferred.recordIssuerEvidence("123456789",300025L,dTrack);
  v("NO_EXACT_PREPARED_PERIOD".equals(deferred.resolve(dPeriod,dSource,dTrack,dWrapper,
      dAlbum,dSelected,21L,"123456789",300000L).status),"no early assumed period");
  v("PREPARED_PERIOD_STORED".equals(deferred.recordPreparedPeriod(
      dPeriod,dSource,dTrack,dAlbum,dDataSource,21L)),"deferred exact period stored");
  v("EXACT".equals(deferred.resolve(dPeriod,dSource,dTrack,dWrapper,dAlbum,
      dSelected,21L,"123456789",300000L).status),"deferred exact reference joined");
  v("NO_EXACT_PREPARED_PERIOD".equals(deferred.resolve(new Object(),dSource,dTrack,
      dWrapper,dAlbum,dSelected,21L,"123456789",300000L).status),
      "different period cannot borrow deferred datasource");
  v("PREPARED_PERIOD_CONFLICT_SAME_PERIOD_SOURCE_EPOCH".equals(deferred.recordPreparedPeriod(
      dPeriod,dSource,dTrack,dAlbum,new Object(),21L)),"deferred datasource conflict rejected");
  v("AMBIGUOUS_PREPARED_PERIOD".equals(deferred.resolve(dPeriod,dSource,dTrack,
      dWrapper,dAlbum,dSelected,21L,"123456789",300000L).status),
      "deferred datasource conflict remains fail closed");
    F trackBound = new F();
  v("ISSUER_EVIDENCE_DUPLICATE_TRACK_EXACT".equals(
      trackBound.w.recordIssuerEvidence("123456789",100025L,trackBound.track)),"same Track reference deduplicates exact issuer evidence");
  A1513IdBReadOnlyWitness.Resolution longLived=trackBound.w.resolve(trackBound.period,trackBound.source,
      trackBound.track,trackBound.wrapper,trackBound.album,trackBound.selected,trackBound.epoch,"123456789",1L);
  v("EXACT".equals(longLived.status)
      && "EXACT_FILEINFO_API_ARGUMENT_FOR_SAME_TRACK_REFERENCE".equals(longLived.issuerStatus),
      "same Track reference survives prefetch-to-selection delay");
  v("123456789".equals(trackBound.w.exactIssuerIdForTrack(trackBound.track)),
      "exact Track issuer ID available for ID-B-only setter binding");
  v(trackBound.w.exactIssuerIdForTrack(new Object())==null,
      "different Track reference cannot reuse issuer evidence");
  v("NO_EXACT_ISSUER_EVIDENCE".equals(trackBound.w.resolve(trackBound.period,trackBound.source,
      trackBound.track,trackBound.wrapper,trackBound.album,trackBound.selected,trackBound.epoch,"987654321",1L).status),
      "different issuer ID on same Track is rejected");
  F trackConflict = new F();
  v("ISSUER_EVIDENCE_DUPLICATE_TRACK_EXACT".equals(
      trackConflict.w.recordIssuerEvidence("123456789",100025L,trackConflict.track)),"same Track-bound issuer is deduplicated");
  v("ISSUER_EVIDENCE_CONFLICT_SAME_TRACK".equals(
      trackConflict.w.recordIssuerEvidence("987654321",100026L,trackConflict.track)),
      "conflicting issuer IDs on same Track are rejected");
  v(trackConflict.w.exactIssuerIdForTrack(trackConflict.track)==null,
      "conflicted Track has no exact ID-B setter candidate");
  v(trackConflict.w.summary().contains("issuer_track_conflicts=1"),
      "summary exposes Track-reference conflicts");
  A1513IdBReadOnlyWitness unscoped=new A1513IdBReadOnlyWitness();
  Object uChild=new Object(),uParent=new Object(),uSelected=new Object(),uDescriptor=new Object(),
      uFactory=new Object(),uSource=new Object(),uTrack=new Object(),uWrapper=new Object(),
      uAlbum=new Object(),uPeriod=new Object(),uDs=new Object();
  unscoped.recordChildBirth(uChild,uParent,uSelected,uDescriptor,uFactory,uSource,uTrack,uWrapper,uAlbum,31L,100100L);
  unscoped.recordPreparedPeriod(uPeriod,uSource,uTrack,uAlbum,uDs,31L);
  v("ISSUER_EVIDENCE_STORED".equals(unscoped.recordIssuerEvidence("123456789",100025L)),
      "unscoped issuer is retained only as context");
  A1513IdBReadOnlyWitness.Resolution unscopedResult=unscoped.resolve(
      uPeriod,uSource,uTrack,uWrapper,uAlbum,uSelected,31L,"123456789",100000L);
  v("NO_EXACT_ISSUER_EVIDENCE".equals(unscopedResult.status)
      &&"UNSCOPED_FILEINFO_CANDIDATE_NOT_ACCEPTED".equals(unscopedResult.issuerStatus),
      "time-near unscoped candidate never authorizes ID-B");
  v(unscoped.summary().contains("issuer_unscoped_rejected=1"),
      "rejected unscoped candidate is visible in coverage");

  // A1-560: the first selected Track may never call FileInfo. Its exact
  // parent/child and prepared Period still support signed original Track ID.
  A1513IdBReadOnlyWitness noFileInfo=new A1513IdBReadOnlyWitness();
  Object nfSource=new Object(),nfTrack=new Object(),nfWrapper=new Object(),
      nfAlbum=new Object(),nfPeriod=new Object(),nfDs=new Object(),nfChild=new Object(),
      nfParent=new Object(),nfSelected=new Object(),nfDescriptor=new Object(),
      nfFactory=new Object();
  noFileInfo.recordChildBirth(nfChild,nfParent,nfSelected,nfDescriptor,nfFactory,
      nfSource,nfTrack,nfWrapper,nfAlbum,51L,700010L);
  noFileInfo.recordPreparedPeriod(nfPeriod,nfSource,nfTrack,nfAlbum,nfDs,51L);
  A1513IdBReadOnlyWitness.Resolution strictMissing=noFileInfo.resolve(
      nfPeriod,nfSource,nfTrack,nfWrapper,nfAlbum,nfSelected,51L,"146575031",700000L);
  v("NO_EXACT_ISSUER_EVIDENCE".equals(strictMissing.status),
      "legacy strict FileInfo path remains fail-closed");
  A1513IdBReadOnlyWitness.Resolution sourceOnly=noFileInfo.resolveWithOriginalSourceTrackFallback(
      nfPeriod,nfSource,nfTrack,nfWrapper,nfAlbum,nfSelected,51L,"146575031",700000L,"146575031");
  v("EXACT_SOURCE_TRACK_ONLY".equals(sourceOnly.status)&&!sourceOnly.issuerExact,
      "missing FileInfo does not invent an issuer");
  v(A1513IdBReadOnlyWitness.confirmsOriginalTrackIdWithoutFileInfo(
      sourceOnly,"146575031","146575031"),"exact original source Track ID can confirm");
  v(!A1513IdBReadOnlyWitness.confirmsOriginalTrackIdWithoutFileInfo(
      sourceOnly,"146575031","67304889"),"next song original public ID rejected");
  v(!A1513IdBReadOnlyWitness.confirmsOriginalTrackIdWithoutFileInfo(
      sourceOnly,"67304889","67304889"),"creator mismatch cannot be bypassed");
  v(!A1513IdBReadOnlyWitness.confirmsPublicTrackId(
      sourceOnly,"146575031","146575031","146575031"),
      "FileInfo-bound confirmation still requires a genuine issuer");
  v("SELECTED_ITEM_NOT_EXACT_CHILD_OF_SOURCE".equals(
      noFileInfo.resolveWithOriginalSourceTrackFallback(
          nfPeriod,nfSource,nfTrack,nfWrapper,nfAlbum,new Object(),51L,"146575031",700000L,"146575031").status),
      "next MediaItem never inherits fallback");
  v("NO_EXACT_PREPARED_PERIOD".equals(noFileInfo.resolveWithOriginalSourceTrackFallback(
      new Object(),nfSource,nfTrack,nfWrapper,nfAlbum,nfSelected,51L,"146575031",700000L,"146575031").status),
      "next Period never inherits fallback");
  A1513IdBReadOnlyWitness conflictingFileInfo=new A1513IdBReadOnlyWitness();
  conflictingFileInfo.recordChildBirth(nfChild,nfParent,nfSelected,nfDescriptor,nfFactory,
      nfSource,nfTrack,nfWrapper,nfAlbum,51L,700010L);
  conflictingFileInfo.recordPreparedPeriod(nfPeriod,nfSource,nfTrack,nfAlbum,nfDs,51L);
  conflictingFileInfo.recordIssuerEvidence("67304889",700020L,nfTrack);
  v("NO_EXACT_ISSUER_EVIDENCE".equals(
      conflictingFileInfo.resolveWithOriginalSourceTrackFallback(
          nfPeriod,nfSource,nfTrack,nfWrapper,nfAlbum,nfSelected,51L,"146575031",700000L,"146575031").status),
      "mismatched Track-bound FileInfo cannot use fallback");
  A1513IdBReadOnlyWitness conflictingChild=new A1513IdBReadOnlyWitness();
  conflictingChild.recordChildBirth(nfChild,nfParent,nfSelected,nfDescriptor,nfFactory,
      nfSource,nfTrack,nfWrapper,nfAlbum,51L,700010L);
  conflictingChild.recordChildBirth(new Object(),nfParent,new Object(),nfDescriptor,nfFactory,
      nfSource,nfTrack,nfWrapper,nfAlbum,51L,700011L);
  conflictingChild.recordPreparedPeriod(nfPeriod,nfSource,nfTrack,nfAlbum,nfDs,51L);
  v("AMBIGUOUS_CHILD_BIRTH".equals(conflictingChild.resolveWithOriginalSourceTrackFallback(
      nfPeriod,nfSource,nfTrack,nfWrapper,nfAlbum,nfSelected,51L,"146575031",700000L,"146575031").status),
      "ambiguous source/child is rejected without FileInfo");
  A1513IdBReadOnlyWitness crossTrack=new A1513IdBReadOnlyWitness();
  Object xSource=new Object(),xTrackA=new Object(),xTrackB=new Object(),xWrapperB=new Object(),
      xAlbumB=new Object(),xPeriodB=new Object(),xDsB=new Object(),xChildB=new Object(),
      xParentB=new Object(),xSelectedB=new Object(),xDescriptorB=new Object(),xFactoryB=new Object();
  crossTrack.recordIssuerEvidence("123456789",400010L,xTrackA);
  crossTrack.recordChildBirth(xChildB,xParentB,xSelectedB,xDescriptorB,xFactoryB,
      xSource,xTrackB,xWrapperB,xAlbumB,32L,400020L);
  crossTrack.recordPreparedPeriod(xPeriodB,xSource,xTrackB,xAlbumB,xDsB,32L);
  A1513IdBReadOnlyWitness.Resolution crossTrackResult=crossTrack.resolve(
      xPeriodB,xSource,xTrackB,xWrapperB,xAlbumB,xSelectedB,32L,"123456789",400000L);
  v("NO_EXACT_ISSUER_EVIDENCE".equals(crossTrackResult.status)
      &&"NO_EXACT_TRACK_BOUND_FILEINFO_API_ARGUMENT".equals(crossTrackResult.issuerStatus),
      "issuer evidence from a different Track object cannot carry over");

  A1513IdBReadOnlyWitness fieldBound=new A1513IdBReadOnlyWitness();
  Object fieldTrack=new Object();
  fieldBound.recordIssuerEvidence("46191863",500010L);
  v("ISSUER_EVIDENCE_STORED_TRACK_FIELD_EXACT".equals(
      fieldBound.bindUnscopedIssuerEvidenceForVerifiedTrackField("46191863",500020L,fieldTrack)),
      "unscoped FileInfo issuer binds only after exact Track-field verification");
  v("46191863".equals(fieldBound.exactIssuerIdForTrack(fieldTrack)),
      "verified Track-field issuer is retained against exact Track reference");
  v("ISSUER_EVIDENCE_DUPLICATE_TRACK_FIELD_EXACT".equals(
      fieldBound.bindUnscopedIssuerEvidenceForVerifiedTrackField("46191863",500030L,fieldTrack)),
      "same verified Track-field issuer is idempotent");
  Object otherFieldTrack=new Object();
  v("ISSUER_ID_ALREADY_BOUND_TO_OTHER_TRACK".equals(
      fieldBound.bindUnscopedIssuerEvidenceForVerifiedTrackField("46191863",500040L,otherFieldTrack)),
      "same FileInfo ID cannot be rebound to a different Track reference");
  v(fieldBound.exactIssuerIdForTrack(otherFieldTrack)==null,
      "cross-Track field binding remains rejected");
  A1513IdBReadOnlyWitness noUnscopedField=new A1513IdBReadOnlyWitness();
  v("NO_UNSCOPED_ISSUER_FOR_TRACK_FIELD_ID".equals(
      noUnscopedField.bindUnscopedIssuerEvidenceForVerifiedTrackField("46191863",500050L,new Object())),
      "Track field alone cannot invent a FileInfo API request");
  A1513IdBReadOnlyWitness splitPublicAndFileInfoIds=new A1513IdBReadOnlyWitness();
  Object splitChild=new Object(),splitParent=new Object(),splitSelected=new Object(),
      splitDescriptor=new Object(),splitFactory=new Object(),splitSource=new Object(),
      splitTrack=new Object(),splitWrapper=new Object(),splitAlbum=new Object(),
      splitPeriod=new Object(),splitDataSource=new Object();
  splitPublicAndFileInfoIds.recordChildBirth(splitChild,splitParent,splitSelected,
      splitDescriptor,splitFactory,splitSource,splitTrack,splitWrapper,splitAlbum,41L,600100L);
  splitPublicAndFileInfoIds.recordPreparedPeriod(splitPeriod,splitSource,splitTrack,
      splitAlbum,splitDataSource,41L);
  splitPublicAndFileInfoIds.recordIssuerEvidence("46191863",600025L);
  v("ISSUER_EVIDENCE_STORED_TRACK_FIELD_EXACT".equals(
      splitPublicAndFileInfoIds.bindUnscopedIssuerEvidenceForVerifiedTrackField(
          "46191863",600110L,splitTrack)),"FileInfo ID bound by signed Track field");
  A1513IdBReadOnlyWitness.Resolution splitResolution=splitPublicAndFileInfoIds.resolve(
      splitPeriod,splitSource,splitTrack,splitWrapper,splitAlbum,splitSelected,
      41L,"46191863",600000L);
  v("EXACT".equals(splitResolution.status)&&splitResolution.issuerExact,
      "distinct FileInfo issuer ID resolves against exact source Track object");
  v(A1513IdBReadOnlyWitness.confirmsPublicTrackId(
      splitResolution,"90063363","90063363","90063363"),
      "public Track ID remains independently confirmed from signed original Track metadata");
  Object ledgerFrameA=new Object(),ledgerFrameB=new Object();
  A1513IdBReadOnlyWitness.recordSourceSetterChildBinding(
      ledgerFrameA,"EXACT_SOURCE_SETTER_CHILD_BINDING");
  v("EXACT_SOURCE_SETTER_CHILD_BINDING".equals(
      A1513IdBReadOnlyWitness.sourceSetterChildBinding(ledgerFrameA)),
      "ID-B child binding is stored outside NativeSourceBatchTrace by exact frame reference");
  A1513IdBReadOnlyWitness.recordSourceSetterChildBinding(
      ledgerFrameA,"EXACT_SOURCE_SETTER_CHILD_BINDING");
  v("EXACT_SOURCE_SETTER_CHILD_BINDING".equals(
      A1513IdBReadOnlyWitness.sourceSetterChildBinding(ledgerFrameA)),
      "duplicate exact frame binding remains stable");
  A1513IdBReadOnlyWitness.recordSourceSetterChildBinding(
      ledgerFrameA,"EXACT_FLOW_CREATOR_BIRTH");
  v("MIXED".equals(A1513IdBReadOnlyWitness.sourceSetterChildBinding(ledgerFrameA)),
      "conflicting frame bindings fail closed");
  v("MISSING".equals(A1513IdBReadOnlyWitness.sourceSetterChildBinding(ledgerFrameB)),
      "binding cannot leak to a different setter frame");
  currentSignedReadProofGate();
  pendingCreatorFlowGate();
  pendingFirstPositiveReadRetryGate();
  pendingSourceReadOwnerAndWakeupGates();
  pendingWakeupWithoutRendererCallback();
  pendingSourceReadCapacityAndWeakExpiry();
  System.out.println("A1-513/A1-516 STRICT TRACK-BOUND ID-B READ-ONLY WITNESS TESTS PASS");
 }
}
