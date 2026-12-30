package pro.celikom.a1exitwitness;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;
/** A1-513 ID-B-only, read-only object-reference ledger. */
final class A1513IdBReadOnlyWitness {
 static final int MAX_CHILD_BIRTHS=128,MAX_PREPARED_PERIODS=128,MAX_ISSUER_EVIDENCE=512,MAX_PRODUCER_ITEMS=256;
 private static final WeakHashMap<Object,String> SOURCE_SETTER_CHILD_BINDINGS=new WeakHashMap<>();
 static synchronized void recordSourceSetterChildBinding(Object frame,String binding){
  if(frame==null||binding==null)return;
  String prior=SOURCE_SETTER_CHILD_BINDINGS.get(frame);
  SOURCE_SETTER_CHILD_BINDINGS.put(frame,prior==null||"MISSING".equals(prior)||prior.equals(binding)
      ?binding:"MIXED");
 }
 static synchronized String sourceSetterChildBinding(Object frame){
  String binding=frame==null?null:SOURCE_SETTER_CHILD_BINDINGS.get(frame);
  return binding==null?"MISSING":binding;
 }
 static final class ChildBirthSnapshot {
  final Object child,parentItem,derivedItem,descriptor,factory,source,track,wrapper,albumOrToken; final long setterEpoch,observedAtMs;
  ChildBirthSnapshot(ChildBirth b){child=b.child.get();parentItem=b.parentItem.get();derivedItem=b.derivedItem.get();descriptor=b.descriptor.get();factory=b.factory.get();source=b.source.get();track=b.track.get();wrapper=b.wrapper.get();albumOrToken=b.albumOrToken.get();setterEpoch=b.setterEpoch;observedAtMs=b.observedAtMs;}
 }
 static final class PreparedPeriodSnapshot {
  final Object period,source,track,album,dataSource;final long setterEpoch;
  PreparedPeriodSnapshot(PreparedPeriod p){period=p.period.get();source=p.source.get();track=p.track.get();album=p.album.get();dataSource=p.dataSource.get();setterEpoch=p.setterEpoch;}
 }
 static final class Resolution {
  final String status,issuerStatus,producerStatus,sourceTrackIdProof;final ChildBirthSnapshot child;final PreparedPeriodSnapshot prepared;final boolean issuerExact,producerExact;
  Resolution(String s,ChildBirthSnapshot c,PreparedPeriodSnapshot p,boolean i,boolean pr,String is,String ps){
   this(s,c,p,i,pr,is,ps,null);
  }
  Resolution(String s,ChildBirthSnapshot c,PreparedPeriodSnapshot p,boolean i,boolean pr,String is,String ps,String sourceId){
   status=s;child=c;prepared=p;issuerExact=i;producerExact=pr;issuerStatus=is;producerStatus=ps;sourceTrackIdProof=sourceId;
  }
 }
 private static final class ChildBirth {
  final WeakReference<Object> child,parentItem,derivedItem,descriptor,factory,source,track,wrapper,albumOrToken;final long setterEpoch,observedAtMs;boolean conflicted;
  ChildBirth(Object c,Object p,Object d,Object de,Object f,Object s,Object t,Object w,Object a,long e,long at){child=new WeakReference<>(c);parentItem=new WeakReference<>(p);derivedItem=new WeakReference<>(d);descriptor=new WeakReference<>(de);factory=new WeakReference<>(f);source=new WeakReference<>(s);track=new WeakReference<>(t);wrapper=new WeakReference<>(w);albumOrToken=new WeakReference<>(a);setterEpoch=e;observedAtMs=at;}
 }
 private static final class PreparedPeriod {
  final WeakReference<Object> period,source,track,album,dataSource;final long setterEpoch;boolean conflicted;
  PreparedPeriod(Object p,Object s,Object t,Object a,Object d,long e){period=new WeakReference<>(p);source=new WeakReference<>(s);track=new WeakReference<>(t);album=new WeakReference<>(a);dataSource=new WeakReference<>(d);setterEpoch=e;}
 }
 private static final class IssuerEvidence {
   final String id;final long at;final WeakReference<Object> track;boolean conflicted;
   IssuerEvidence(String i,long a,Object t){id=i;at=a;track=t==null?null:new WeakReference<>(t);}
   Object track(){return track==null?null:track.get();}
  }
  private static final class ProducerItem {final WeakReference<Object> item;final long ownerEpoch,callSequence;ProducerItem(Object i,long e,long c){item=new WeakReference<>(i);ownerEpoch=e;callSequence=c;}}
 static final class PendingSourceRead {
  final WeakReference<Object> source,wrapper,track,album,dataSource,holder;
  final long setterEpoch,observedAtMs;
  final String setterId,readEvidence;
  private String lastDiagnosticReason;
  private long lastDiagnosticAtMs=-1L;
  PendingSourceRead(Object s,Object w,Object t,Object a,Object d,Object h,long e,
      String setter,long at,String evidence){
   source=new WeakReference<>(s);wrapper=new WeakReference<>(w);track=new WeakReference<>(t);
   album=new WeakReference<>(a);dataSource=new WeakReference<>(d);holder=new WeakReference<>(h);
   setterEpoch=e;setterId=setter;observedAtMs=at;readEvidence=evidence;
  }
  boolean referencesAvailable(){
   return source.get()!=null&&wrapper.get()!=null&&track.get()!=null
       &&album.get()!=null&&dataSource.get()!=null&&holder.get()!=null;
  }
  boolean matches(Object s,Object w,Object t,Object a,Object d,Object h,long e){
   return source.get()==s&&wrapper.get()==w&&track.get()==t&&album.get()==a
       &&dataSource.get()==d&&holder.get()==h&&setterEpoch==e;
  }
  synchronized boolean shouldEmitDiagnostic(String reason,long now){
   if(reason==null)return false;
   if(!reason.equals(lastDiagnosticReason)||lastDiagnosticAtMs<0L
       ||now-lastDiagnosticAtMs>=10_000L){
    lastDiagnosticReason=reason;lastDiagnosticAtMs=now;return true;
   }
   return false;
  }
 }
 static final int MAX_PENDING_SOURCE_READS=16;
 static final long PENDING_SOURCE_READ_MAX_AGE_MS=90_000L;
 private static final int MAX_PENDING_SOURCE_READ_DIAGNOSTICS=32;
 private final ArrayList<PendingSourceRead> pendingSourceReads=new ArrayList<>();
 private final ArrayList<String> pendingSourceReadDiagnostics=new ArrayList<>();
 private long pendingSourceReadsObserved,pendingSourceReadsConsumed,
     pendingSourceReadsExpired,pendingSourceReadsEvicted,pendingSourceReadsRejected,
     pendingSourceReadsLookupRejected;
 private long pendingSourceReadsExpiredAge,pendingSourceReadsExpiredWeakReference,
     pendingSourceReadsExpiredClock;
 private long pendingSourceReadsRejectedOwnerChanged,
     pendingSourceReadsRejectedDataSourceMismatch,
     pendingSourceReadsRejectedSetterIdConflict,
     pendingSourceReadsRejectedIdentityConflict;

 private void pendingSourceReadDiagnostic(String status,String reason,
     PendingSourceRead pending,long now){
  if(pendingSourceReadDiagnostics.size()>=MAX_PENDING_SOURCE_READ_DIAGNOSTICS)
   pendingSourceReadDiagnostics.remove(0);
  long age=pending==null?-1L:now-pending.observedAtMs;
  long first=pending==null?-1L:pending.observedAtMs;
  long epoch=pending==null?-1L:pending.setterEpoch;
  pendingSourceReadDiagnostics.add("status="+status+";reason="+reason
      +";age_ms="+age+";first_read_at_ms="+first+";setter_epoch="+epoch);
 }
 synchronized String[] drainPendingSourceReadDiagnostics(){
  String[] events=pendingSourceReadDiagnostics.toArray(new String[0]);
  pendingSourceReadDiagnostics.clear();
  return events;
 }
 synchronized PendingSourceRead[] snapshotPendingSourceReads(long now){
  prunePendingSourceReads(now);
  return pendingSourceReads.toArray(new PendingSourceRead[0]);
 }
 synchronized boolean isPendingSourceReadRetained(PendingSourceRead pending){
  return pending!=null&&pendingSourceReads.contains(pending);
 }
 static String pendingSourceReadOwnerStatus(PendingSourceRead pending,
     Object[] owner,Object linkedDataSource,long now){
  if(pending==null)return "PENDING_NOT_FOUND";
  if(!pending.referencesAvailable())return "PENDING_WEAK_REFERENCE_LOST";
  long age=now-pending.observedAtMs;
  if(age<0L)return "PENDING_CLOCK_REVERSED";
  if(age>PENDING_SOURCE_READ_MAX_AGE_MS)return "PENDING_TTL_EXPIRED";
  if(owner==null||owner.length<8||!"MATCH".equals(owner[0])||owner[7]==null)
   return "PENDING_OWNER_NOT_MATCH";
  if(owner[1]!=pending.source.get())return "PENDING_SOURCE_CHANGED";
  if(owner[2]!=pending.wrapper.get())return "PENDING_WRAPPER_CHANGED";
  if(owner[3]!=pending.track.get())return "PENDING_TRACK_CHANGED";
  if(owner[4]!=pending.album.get())return "PENDING_ALBUM_CHANGED";
  if(!(owner[5] instanceof Long)
      ||((Long)owner[5]).longValue()!=pending.setterEpoch)
   return "PENDING_SETTER_EPOCH_CHANGED";
  if(owner[7]!=pending.holder.get())return "PENDING_HOLDER_CHANGED";
  if(linkedDataSource!=pending.dataSource.get())return "PENDING_DATASOURCE_MISMATCH";
  if(owner[6]!=null&&!(owner[6] instanceof String))return "PENDING_SETTER_ID_INVALID";
  String currentSetterId=owner[6] instanceof String?(String)owner[6]:null;
  if(pending.setterId!=null&&!pending.setterId.equals(currentSetterId))
   return "PENDING_SETTER_ID_CHANGED";
  return "PENDING_EXACT";
 }
 static String resolvePendingSourceRead(PendingSourceRead pending,Object[] before,
     Object[] after,StageBAudioEvidence.A1562SourceReadProof proof,
     Object actualDataSource,long now){
  String beforeStatus=pendingSourceReadOwnerStatus(
      pending,before,actualDataSource,now);
  if(!"PENDING_EXACT".equals(beforeStatus))return beforeStatus;
  String afterStatus=pendingSourceReadOwnerStatus(
      pending,after,actualDataSource,now);
  if(!"PENDING_EXACT".equals(afterStatus))
   return "PENDING_OWNER_CHANGED_DURING_RECHECK:"+afterStatus;
  if(before[7]!=after[7])return "PENDING_HOLDER_CHANGED_DURING_RECHECK";
  if(proof==null)return "PENDING_SIGNED_TRACK_ID_NOT_READY";
  if(!"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(proof.status))return proof.status;
  if(proof.source!=pending.source.get()||proof.wrapper!=pending.wrapper.get()
      ||proof.track!=pending.track.get()||proof.album!=pending.album.get()
      ||proof.dataSource!=pending.dataSource.get()
      ||proof.dataSource!=actualDataSource||proof.epoch!=pending.setterEpoch)
   return "PENDING_SIGNED_PROOF_TUPLE_MISMATCH";
  if(!numeric(proof.id))return "PENDING_SIGNED_TRACK_ID_INVALID";
  if(pending.setterId!=null&&!pending.setterId.equals(proof.id))
   return "PENDING_SIGNED_ID_SETTER_CONFLICT";
  if(before[6] instanceof String&&!proof.id.equals(before[6]))
   return "PENDING_SIGNED_ID_OWNER_SETTER_CONFLICT";
  return resolveExactCurrentSourceRead(before,after,proof,actualDataSource);
 }
 synchronized boolean expirePendingSourceRead(PendingSourceRead pending,
     String reason,long now){
  if(pending==null||!pendingSourceReads.remove(pending))return false;
  pendingSourceReadsExpired++;
  if("TTL_EXPIRED".equals(reason))pendingSourceReadsExpiredAge++;
  else if("WEAK_REFERENCE_LOST".equals(reason))pendingSourceReadsExpiredWeakReference++;
  else if("CLOCK_REVERSED".equals(reason))pendingSourceReadsExpiredClock++;
  pendingSourceReadDiagnostic("EXPIRED",reason==null?"UNKNOWN":reason,pending,now);
  return true;
 }
 synchronized boolean rejectPendingSourceRead(PendingSourceRead pending,
     String reason,long now){
  if(pending==null||!pendingSourceReads.remove(pending))return false;
  pendingSourceReadsRejected++;
  if(reason!=null&&reason.contains("DATASOURCE"))
   pendingSourceReadsRejectedDataSourceMismatch++;
  else if(reason!=null&&(reason.contains("SETTER")||reason.contains("SIGNED_ID")))
   pendingSourceReadsRejectedSetterIdConflict++;
  else if(reason!=null&&(reason.contains("SOURCE")||reason.contains("OWNER")
      ||reason.contains("WRAPPER")||reason.contains("TRACK")
      ||reason.contains("ALBUM")||reason.contains("HOLDER")))
   pendingSourceReadsRejectedOwnerChanged++;
  else pendingSourceReadsRejectedIdentityConflict++;
  pendingSourceReadDiagnostic("REJECTED",reason==null?"UNKNOWN":reason,pending,now);
  return true;
 }
 synchronized PendingSourceRead recordPendingSourceRead(Object source,Object wrapper,
     Object track,Object album,Object dataSource,Object holder,long epoch,String setterId,
     String readEvidence,long now){
  prunePendingSourceReads(now);
  if(source==null||wrapper==null||track==null||album==null||dataSource==null
      ||holder==null||epoch<0||now<0||readEvidence==null){
   pendingSourceReadsRejected++;
   pendingSourceReadDiagnostic("REJECTED","INPUT_INCOMPLETE",null,now);
   return null;
  }
  for(PendingSourceRead p:pendingSourceReads){
   if(p.source.get()==source&&p.setterEpoch==epoch){
    if(p.matches(source,wrapper,track,album,dataSource,holder,epoch))return p;
    pendingSourceReadsRejected++;
    pendingSourceReadsRejectedIdentityConflict++;
    pendingSourceReadDiagnostic("REJECTED","SAME_SOURCE_EPOCH_TUPLE_CONFLICT",p,now);
    return null;
   }
  }
  if(pendingSourceReads.size()>=MAX_PENDING_SOURCE_READS){
   PendingSourceRead evicted=pendingSourceReads.remove(0);
   pendingSourceReadsEvicted++;
   pendingSourceReadDiagnostic("EVICTED","CAPACITY_LIMIT_16",evicted,now);
  }
  String evidence=readEvidence.length()>180?readEvidence.substring(0,180):readEvidence;
  PendingSourceRead pending=new PendingSourceRead(source,wrapper,track,album,
      dataSource,holder,epoch,setterId,now,evidence);
  pendingSourceReads.add(pending);pendingSourceReadsObserved++;
  return pending;
 }
 synchronized PendingSourceRead findPendingSourceRead(Object source,Object wrapper,
     Object track,Object album,Object dataSource,Object holder,long epoch,
     String currentSetterId,long now){
  prunePendingSourceReads(now);
  if(source==null||wrapper==null||track==null||album==null||dataSource==null
      ||holder==null||epoch<0||now<0)return null;
  for(PendingSourceRead p:pendingSourceReads){
   if(p.matches(source,wrapper,track,album,dataSource,holder,epoch)){
    if(p.setterId!=null&&!p.setterId.equals(currentSetterId)){
     pendingSourceReadsLookupRejected++;
     pendingSourceReadDiagnostic("LOOKUP_REJECTED","SETTER_ID_CHANGED",p,now);
     return null;
    }
    return p;
   }
   if(p.source.get()==source&&p.setterEpoch==epoch){
    String reason=pendingTupleMismatchReason(p,wrapper,track,album,dataSource,holder);
    pendingSourceReadsLookupRejected++;
    pendingSourceReadDiagnostic("LOOKUP_REJECTED",reason,p,now);
    return null;
   }
  }
  return null;
 }
 private static String pendingTupleMismatchReason(PendingSourceRead p,Object wrapper,
     Object track,Object album,Object dataSource,Object holder){
  if(p.wrapper.get()!=wrapper)return "WRAPPER_CHANGED";
  if(p.track.get()!=track)return "TRACK_CHANGED";
  if(p.album.get()!=album)return "ALBUM_CHANGED";
  if(p.dataSource.get()!=dataSource)return "DATASOURCE_MISMATCH";
  if(p.holder.get()!=holder)return "HOLDER_CHANGED";
  return "SOURCE_EPOCH_TUPLE_MISMATCH";
 }
 synchronized boolean consumePendingSourceRead(PendingSourceRead pending){
  if(pending!=null&&pendingSourceReads.remove(pending)){
   pendingSourceReadsConsumed++;return true;
  }
  return false;
 }
 synchronized boolean discardPendingSourceRead(PendingSourceRead pending){
  return rejectPendingSourceRead(pending,"UNSPECIFIED_REJECTION",
      pending==null?0L:pending.observedAtMs);
 }
 private void prunePendingSourceReads(long now){
  for(int i=pendingSourceReads.size()-1;i>=0;i--){
   PendingSourceRead p=pendingSourceReads.get(i);
   long age=now-p.observedAtMs;
   String reason=!p.referencesAvailable()?"WEAK_REFERENCE_LOST":
       age<0L?"CLOCK_REVERSED":age>PENDING_SOURCE_READ_MAX_AGE_MS?"TTL_EXPIRED":null;
   if(reason!=null){
    pendingSourceReads.remove(i);pendingSourceReadsExpired++;
    if("WEAK_REFERENCE_LOST".equals(reason))pendingSourceReadsExpiredWeakReference++;
    else if("CLOCK_REVERSED".equals(reason))pendingSourceReadsExpiredClock++;
    else pendingSourceReadsExpiredAge++;
    pendingSourceReadDiagnostic("EXPIRED",reason,p,now);
   }
  }
 }
 private final ArrayList<ChildBirth> children=new ArrayList<>();private final ArrayList<PreparedPeriod> periods=new ArrayList<>();private final ArrayList<IssuerEvidence> issuers=new ArrayList<>();private final ArrayList<ProducerItem> producers=new ArrayList<>();
 private boolean childFull,periodFull,issuerFull,producerFull;
  private long childSeen,periodSeen,issuerSeen,producerSeen,conflicts,issuerTrackBoundSeen,issuerUnscopedSeen,issuerTrackConflicts,issuerUnscopedRejected;
 synchronized String recordChildBirth(Object child,Object parent,Object derived,Object descriptor,Object factory,Object source,Object track,Object wrapper,Object albumOrToken,long epoch,long at){
  if(child==null||parent==null||derived==null||descriptor==null||factory==null||source==null||track==null||wrapper==null||albumOrToken==null||epoch<0)return "CHILD_BIRTH_INPUT_INCOMPLETE";
  pruneChildren();for(ChildBirth b:children)if(b.source.get()==source&&b.track.get()==track&&b.wrapper.get()==wrapper&&b.setterEpoch==epoch){
   boolean same=!b.conflicted&&b.child.get()==child&&b.parentItem.get()==parent&&b.derivedItem.get()==derived&&b.descriptor.get()==descriptor&&b.factory.get()==factory&&b.albumOrToken.get()==albumOrToken;
   if(same)return "CHILD_BIRTH_DUPLICATE_EXACT";b.conflicted=true;conflicts++;return "CHILD_BIRTH_CONFLICT_SAME_SOURCE_EPOCH";}
  if(childFull||children.size()>=MAX_CHILD_BIRTHS){childFull=true;return "CHILD_BIRTH_REGISTRY_SATURATED";}
  children.add(new ChildBirth(child,parent,derived,descriptor,factory,source,track,wrapper,albumOrToken,epoch,at));childSeen++;return "CHILD_BIRTH_STORED";
 }
 synchronized String recordPreparedPeriod(Object period,Object source,Object track,Object album,Object dataSource,long epoch){
  if(period==null||source==null||track==null||album==null||dataSource==null||epoch<0)return "PREPARED_PERIOD_INPUT_INCOMPLETE";
  prunePeriods();for(PreparedPeriod p:periods)if(p.period.get()==period&&p.source.get()==source&&p.setterEpoch==epoch){
   boolean same=!p.conflicted&&p.track.get()==track&&p.album.get()==album&&p.dataSource.get()==dataSource;
   if(same)return "PREPARED_PERIOD_DUPLICATE_EXACT";p.conflicted=true;conflicts++;return "PREPARED_PERIOD_CONFLICT_SAME_PERIOD_SOURCE_EPOCH";}
  if(periodFull||periods.size()>=MAX_PREPARED_PERIODS){periodFull=true;return "PREPARED_PERIOD_REGISTRY_SATURATED";}
  periods.add(new PreparedPeriod(period,source,track,album,dataSource,epoch));periodSeen++;return "PREPARED_PERIOD_STORED";
 }
 synchronized String recordIssuerEvidence(String id,long at){
   return recordIssuerEvidenceInternal(id,at,null);
  }
  synchronized String recordIssuerEvidence(String id,long at,Object exactTrack){
   if(exactTrack==null)return recordIssuerEvidenceInternal(id,at,null);
   return recordIssuerEvidenceInternal(id,at,exactTrack);
  }
  /**
   * Bind an unscoped FileInfo API ID only after the caller has verified that
   * the signed-source Track string field on exactTrack equals id.
   */
  synchronized String bindUnscopedIssuerEvidenceForVerifiedTrackField(String id,long at,Object exactTrack){
   if(!numeric(id)||at<0||exactTrack==null)return "ISSUER_TRACK_FIELD_BIND_INPUT_INCOMPLETE";
   boolean unscoped=false;
   for(IssuerEvidence evidence:issuers){
    if(!id.equals(evidence.id))continue;
    if(evidence.track!=null){
     Object boundTrack=evidence.track();
     if(boundTrack==null)return "ISSUER_TRACK_REFERENCE_EXPIRED";
     if(boundTrack!=exactTrack)return "ISSUER_ID_ALREADY_BOUND_TO_OTHER_TRACK";
    } else {
     unscoped=true;
    }
   }
   String existing=exactIssuerIdForTrack(exactTrack);
   if(existing!=null)return id.equals(existing)
       ?"ISSUER_EVIDENCE_DUPLICATE_TRACK_FIELD_EXACT":"ISSUER_EVIDENCE_CONFLICT_SAME_TRACK";
   if(!unscoped)return "NO_UNSCOPED_ISSUER_FOR_TRACK_FIELD_ID";
   String status=recordIssuerEvidenceInternal(id,at,exactTrack);
   if("ISSUER_EVIDENCE_STORED_TRACK_BOUND".equals(status))
    return "ISSUER_EVIDENCE_STORED_TRACK_FIELD_EXACT";
   if("ISSUER_EVIDENCE_DUPLICATE_TRACK_EXACT".equals(status))
    return "ISSUER_EVIDENCE_DUPLICATE_TRACK_FIELD_EXACT";
   return "ISSUER_TRACK_FIELD_BIND_"+status;
  }
  private String recordIssuerEvidenceInternal(String id,long at,Object exactTrack){
   if(!numeric(id)||at<0)return "ISSUER_EVIDENCE_INVALID";
   for(IssuerEvidence i:issuers){
    Object priorTrack=i.track();
    if(exactTrack!=null&&priorTrack==exactTrack){
     if(i.conflicted)return "ISSUER_EVIDENCE_TRACK_REFERENCE_CONFLICT";
     if(i.id.equals(id))return "ISSUER_EVIDENCE_DUPLICATE_TRACK_EXACT";
     i.conflicted=true;issuerTrackConflicts++;conflicts++;return "ISSUER_EVIDENCE_CONFLICT_SAME_TRACK";
    }
    if(exactTrack==null&&i.track==null&&i.id.equals(id)&&i.at==at)return "ISSUER_EVIDENCE_DUPLICATE";
   }
   if(issuerFull||issuers.size()>=MAX_ISSUER_EVIDENCE){issuerFull=true;return "ISSUER_EVIDENCE_REGISTRY_SATURATED";}
   issuers.add(new IssuerEvidence(id,at,exactTrack));issuerSeen++;
   if(exactTrack==null)issuerUnscopedSeen++;else issuerTrackBoundSeen++;
   return exactTrack==null?"ISSUER_EVIDENCE_STORED":"ISSUER_EVIDENCE_STORED_TRACK_BOUND";
  }
  synchronized boolean hasExactTrackIssuerConflict(Object exactTrack){
  if(exactTrack==null)return true;
  String id=null;
  for(IssuerEvidence evidence:issuers)if(evidence.track()==exactTrack){
   if(evidence.conflicted)return true;
   if(id!=null&&!id.equals(evidence.id))return true;
   id=evidence.id;
  }
  return false;
 }
 synchronized String exactIssuerIdForTrack(Object exactTrack){
   if(exactTrack==null)return null;String found=null;
   for(IssuerEvidence i:issuers)if(i.track()==exactTrack){
    if(i.conflicted)return null;
    if(found!=null&&!found.equals(i.id))return null;
    found=i.id;
   }
   return found;
  }
  synchronized String recordProducerItem(Object item,long ownerEpoch,long callSequence){
  if(item==null)return "PRODUCER_ITEM_UNAVAILABLE";pruneProducers();for(ProducerItem p:producers)if(p.item.get()==item)return "PRODUCER_ITEM_DUPLICATE_EXACT";
  if(producerFull||producers.size()>=MAX_PRODUCER_ITEMS){producerFull=true;return "PRODUCER_ITEM_REGISTRY_SATURATED";}
  producers.add(new ProducerItem(item,ownerEpoch,callSequence));producerSeen++;return "PRODUCER_ITEM_STORED";
 }

 /**
  * A1-562 independent A1-513 proof for the live owner-selected positive
  * DataSource read. MediaItem is intentionally absent; the existing
  * FileInfo/MediaItem resolution above/below is neither weakened nor forged.
  * Owner snapshots are read before and after the signed-track inspection.
  */
 static String resolveExactCurrentSourceRead(Object[] before,Object[] after,
     StageBAudioEvidence.A1562SourceReadProof proof,Object actualDataSource) {
  if(proof==null||!"EXACT_SIGNED_CURRENT_SOURCE_READ".equals(proof.status)
      ||!numeric(proof.id)||proof.source==null||proof.wrapper==null
      ||proof.track==null||proof.album==null||proof.dataSource==null
      ||proof.epoch<0||proof.dataSource!=actualDataSource
      ||!"SIGNED_ORIGINAL_SOURCE_TRACK_METADATA_COMPLETE".equals(proof.signedStatus))
   return "READ_SOURCE_SIGNED_TRACK_UNPROVEN";
  if(!sameExactOwnerRead(before,proof)||!sameExactOwnerRead(after,proof))
   return "READ_SOURCE_OWNER_SELECTION_CHANGED";
  if(before[7]!=after[7])
   return "READ_SOURCE_CURRENT_PERIOD_CHANGED";
  return "EXACT_CURRENT_SOURCE_AUDIO_READ_SIGNED_ORIGINAL_TRACK";
 }
 private static boolean sameExactOwnerRead(Object[] owner,
     StageBAudioEvidence.A1562SourceReadProof proof) {
  if(owner==null||owner.length<8||!"MATCH".equals(owner[0])
      ||owner[7]==null||!(owner[5] instanceof Long)
      ||((Long)owner[5]).longValue()!=proof.epoch
      ||owner[1]!=proof.source||owner[2]!=proof.wrapper
      ||owner[3]!=proof.track||owner[4]!=proof.album)return false;
  return owner[6]==null||(owner[6] instanceof String
      &&proof.id.equals(owner[6]));
 }
 synchronized Resolution resolve(Object period,Object source,Object track,Object wrapper,Object album,Object selected,long epoch,String id,long born){
  return resolveSourceTrackGraph(period,source,track,wrapper,album,selected,epoch,id,born,false,null);
 }
 // A1-560: exact selected graph may be provable when FileInfo is never called.
 // Caller must independently match the signed original public Track ID.
 synchronized Resolution resolveWithOriginalSourceTrackFallback(Object period,Object source,Object track,Object wrapper,Object album,Object selected,long epoch,String fileInfoId,long born,String signedOriginalPublicTrackId){
  if(!numeric(signedOriginalPublicTrackId))
   return result("IDB_JOIN_INPUT_INCOMPLETE",null,null,false,false,"ORIGINAL_SOURCE_TRACK_ID_INVALID","PRODUCER_NOT_CHECKED");
  return resolveSourceTrackGraph(period,source,track,wrapper,album,selected,epoch,fileInfoId,born,true,signedOriginalPublicTrackId);
 }
 private synchronized Resolution resolveSourceTrackGraph(Object period,Object source,Object track,Object wrapper,Object album,Object selected,long epoch,String id,long born,boolean allowMissingFileInfo,String signedOriginalPublicTrackId){
  if(period==null||source==null||track==null||wrapper==null||album==null||selected==null||epoch<0||!numeric(id)||born<0)return result("IDB_JOIN_INPUT_INCOMPLETE",null,null,false,false,"ISSUER_INPUT_INCOMPLETE","PRODUCER_NOT_CHECKED");
  pruneChildren();ChildBirth child=null;int sourceEpochMatches=0;
  for(ChildBirth b:children)if(b.source.get()==source&&b.track.get()==track&&b.wrapper.get()==wrapper&&b.setterEpoch==epoch){
   sourceEpochMatches++;if(b.conflicted)return result("AMBIGUOUS_CHILD_BIRTH",null,null,false,false,"ISSUER_NOT_CHECKED","PRODUCER_NOT_CHECKED");
   if(b.derivedItem.get()==selected){if(child!=null)return result("AMBIGUOUS_CHILD_BIRTH",null,null,false,false,"ISSUER_NOT_CHECKED","PRODUCER_NOT_CHECKED");child=b;}}
  if(child==null)return result(sourceEpochMatches>0?"SELECTED_ITEM_NOT_EXACT_CHILD_OF_SOURCE":"NO_EXACT_CHILD_BIRTH",null,null,false,false,"ISSUER_NOT_CHECKED","PRODUCER_NOT_CHECKED");
  prunePeriods();PreparedPeriod prepared=null;int periodMatches=0;
  for(PreparedPeriod p:periods)if(p.source.get()==source&&p.track.get()==track&&p.setterEpoch==epoch&&p.period.get()==period&&p.album.get()==album){
   periodMatches++;if(p.conflicted||prepared!=null)return result("AMBIGUOUS_PREPARED_PERIOD",new ChildBirthSnapshot(child),null,false,false,"ISSUER_NOT_CHECKED","PRODUCER_NOT_CHECKED");prepared=p;}
  if(prepared==null)return result(periodMatches>0?"PREPARED_PERIOD_REFERENCE_AMBIGUOUS":"NO_EXACT_PREPARED_PERIOD",new ChildBirthSnapshot(child),null,false,false,"ISSUER_NOT_CHECKED","PRODUCER_NOT_CHECKED");
  String is=issuerStatus(id,track);boolean issuer=is.startsWith("EXACT_FILEINFO_API_ARGUMENT"),producer=hasProducer(selected);
  String ps=producer?"EXACT_MEDIAITEM_PRODUCER_FRAME":"MEDIAITEM_PRODUCER_FRAME_NOT_OBSERVED";
  if(!issuer) {
   // Mismatched, unscoped, ambiguous or saturated evidence must still reject.
   if(allowMissingFileInfo&&"NO_EXACT_TRACK_BOUND_FILEINFO_API_ARGUMENT".equals(is))
    return new Resolution("EXACT_SOURCE_TRACK_ONLY",new ChildBirthSnapshot(child),
        new PreparedPeriodSnapshot(prepared),false,producer,is,ps,signedOriginalPublicTrackId);
   return result("NO_EXACT_ISSUER_EVIDENCE",new ChildBirthSnapshot(child),
       new PreparedPeriodSnapshot(prepared),false,producer,is,ps);
  }
  return result("EXACT",new ChildBirthSnapshot(child),new PreparedPeriodSnapshot(prepared),true,producer,is,ps);
 }
 synchronized String summary(){pruneChildren();prunePeriods();pruneProducers();return "child_births_observed="+childSeen+";child_births_retained="+children.size()+";prepared_periods_observed="+periodSeen+";prepared_periods_retained="+periods.size()+";issuer_evidence_observed="+issuerSeen+";issuer_evidence_retained="+issuers.size()+";issuer_track_bound_observed="+issuerTrackBoundSeen+";issuer_unscoped_observed="+issuerUnscopedSeen+";issuer_unscoped_rejected="+issuerUnscopedRejected+";issuer_track_conflicts="+issuerTrackConflicts+";producer_items_observed="+producerSeen+";producer_items_retained="+producers.size()+";pending_source_reads_observed="+pendingSourceReadsObserved+";pending_source_reads_retained="+pendingSourceReads.size()+";pending_source_reads_consumed="+pendingSourceReadsConsumed+";pending_source_reads_expired="+pendingSourceReadsExpired+";pending_source_reads_expired_age="+pendingSourceReadsExpiredAge+";pending_source_reads_expired_weak_reference="+pendingSourceReadsExpiredWeakReference+";pending_source_reads_expired_clock="+pendingSourceReadsExpiredClock+";pending_source_reads_evicted="+pendingSourceReadsEvicted+";pending_source_reads_rejected="+pendingSourceReadsRejected+";pending_source_reads_lookup_rejected="+pendingSourceReadsLookupRejected+";pending_source_reads_rejected_owner_changed="+pendingSourceReadsRejectedOwnerChanged+";pending_source_reads_rejected_datasource_mismatch="+pendingSourceReadsRejectedDataSourceMismatch+";pending_source_reads_rejected_setter_id_conflict="+pendingSourceReadsRejectedSetterIdConflict+";pending_source_reads_rejected_identity_conflict="+pendingSourceReadsRejectedIdentityConflict+";pending_source_read_diagnostic_queue="+pendingSourceReadDiagnostics.size()+";conflicts="+conflicts+";child_birth_saturated="+childFull+";prepared_period_saturated="+periodFull+";issuer_evidence_saturated="+issuerFull+";producer_items_saturated="+producerFull;}
  static boolean isExactSameTrackIssuerEvidence(String status){
   return status!=null&&status.startsWith("EXACT_FILEINFO_API_ARGUMENT_FOR_SAME_TRACK_REFERENCE");
  }
  private String issuerStatus(String id,Object exactTrack){
   if(exactTrack!=null){
    boolean found=false;String trackId=null;
    for(IssuerEvidence i:issuers)if(i.track()==exactTrack){
     found=true;if(i.conflicted)return "ISSUER_EVIDENCE_TRACK_REFERENCE_CONFLICT";
     if(trackId==null)trackId=i.id;else if(!trackId.equals(i.id))return "ISSUER_EVIDENCE_TRACK_REFERENCE_CONFLICT";
    }
    if(found)return id.equals(trackId)?"EXACT_FILEINFO_API_ARGUMENT_FOR_SAME_TRACK_REFERENCE":"ISSUER_EVIDENCE_TRACK_ID_MISMATCH";
   }
   for(IssuerEvidence i:issuers)if(i.track==null&&i.id.equals(id)){
    issuerUnscopedRejected++;
    return "UNSCOPED_FILEINFO_CANDIDATE_NOT_ACCEPTED";
   }
   return issuerFull?"ISSUER_EVIDENCE_NOT_FOUND_REGISTRY_SATURATED":"NO_EXACT_TRACK_BOUND_FILEINFO_API_ARGUMENT";
  }
  private boolean hasProducer(Object item){pruneProducers();for(ProducerItem p:producers)if(p.item.get()==item)return true;return false;}
 /**
  * Public ID-B admission is limited to the exact same-period child/prepare
  * resolution, a FileInfo API ID bound by the exact signed-source Track field
  * on the selected Track object, and equality of the public original Track ID,
  * creator key and validated setter candidate. Producer frames and display
  * metadata remain diagnostic only.
  */
 static boolean confirmsPublicTrackId(Resolution r,String creatorKey,String setterId,String originalTrackId){
  return r!=null&&"EXACT".equals(r.status)&&r.issuerExact
      &&completeReferenceGraph(r)
      &&numeric(creatorKey)&&creatorKey.equals(setterId)&&creatorKey.equals(originalTrackId);
 }
 // This proves original song identity, not a fictional FileInfo request.
 static boolean confirmsOriginalTrackIdWithoutFileInfo(Resolution r,String creatorKey,String originalTrackId){
  return r!=null&&"EXACT_SOURCE_TRACK_ONLY".equals(r.status)&&!r.issuerExact
      &&"NO_EXACT_TRACK_BOUND_FILEINFO_API_ARGUMENT".equals(r.issuerStatus)
      &&completeReferenceGraph(r)&&numeric(creatorKey)&&creatorKey.equals(originalTrackId)
      &&creatorKey.equals(r.sourceTrackIdProof);
 }
 private static boolean completeReferenceGraph(Resolution r){
  return r!=null&&r.child!=null&&r.child.child!=null&&r.child.parentItem!=null
      &&r.child.derivedItem!=null&&r.child.descriptor!=null&&r.child.factory!=null
      &&r.child.source!=null&&r.child.track!=null&&r.child.wrapper!=null
      &&r.child.albumOrToken!=null
      &&r.prepared!=null&&r.prepared.period!=null&&r.prepared.source!=null
      &&r.prepared.track!=null&&r.prepared.album!=null&&r.prepared.dataSource!=null;
 }
 private void pruneChildren(){for(int i=children.size()-1;i>=0;i--){ChildBirth b=children.get(i);if(b.child.get()==null||b.parentItem.get()==null||b.derivedItem.get()==null||b.descriptor.get()==null||b.factory.get()==null||b.source.get()==null||b.track.get()==null||b.wrapper.get()==null||b.albumOrToken.get()==null)children.remove(i);}}
 private void prunePeriods(){for(int i=periods.size()-1;i>=0;i--){PreparedPeriod p=periods.get(i);if(p.period.get()==null||p.source.get()==null||p.track.get()==null||p.album.get()==null||p.dataSource.get()==null)periods.remove(i);}}
 private void pruneProducers(){for(int i=producers.size()-1;i>=0;i--)if(producers.get(i).item.get()==null)producers.remove(i);}
 private static boolean numeric(String id){if(id==null||id.length()==0||id.length()>20||"0".equals(id))return false;for(int i=0;i<id.length();i++)if(id.charAt(i)<'0'||id.charAt(i)>'9')return false;return true;}
 private static Resolution result(String s,ChildBirthSnapshot c,PreparedPeriodSnapshot p,boolean i,boolean pr,String is,String ps){return new Resolution(s,c,p,i,pr,is,ps);}
}

/** One bounded scheduled read-only wake-up loop for the at-most-16 pending A1-562 tuples. */
final class A1562PendingSourceReadWakeup {
 interface Scheduler { void postDelayed(Runnable task,long delayMs); }
 interface Clock { long now(); }
 interface PendingSourceReadProvider {
  A1513IdBReadOnlyWitness.PendingSourceRead[] snapshot(long now);
 }
 interface Rechecker {
  void recheck(A1513IdBReadOnlyWitness.PendingSourceRead pending,long now);
 }
 static final long DEFAULT_RECHECK_INTERVAL_MS=1_000L;
 private final Object lock=new Object();
 private final Scheduler scheduler;
 private final Clock clock;
 private final PendingSourceReadProvider provider;
 private final Rechecker rechecker;
 private final long intervalMs;
 private boolean scheduled,running;
 private final Runnable tick=new Runnable(){
  @Override public void run(){runTick();}
 };
 A1562PendingSourceReadWakeup(Scheduler scheduler,Clock clock,
     PendingSourceReadProvider provider,Rechecker rechecker){
  this(scheduler,clock,provider,rechecker,DEFAULT_RECHECK_INTERVAL_MS);
 }
 A1562PendingSourceReadWakeup(Scheduler scheduler,Clock clock,
     PendingSourceReadProvider provider,Rechecker rechecker,long intervalMs){
  if(scheduler==null||clock==null||provider==null||rechecker==null||intervalMs<=0L)
   throw new IllegalArgumentException("A1562_PENDING_WAKEUP_INPUT_INCOMPLETE");
  this.scheduler=scheduler;this.clock=clock;this.provider=provider;
  this.rechecker=rechecker;this.intervalMs=intervalMs;
 }
 void start(){schedule(0L);}
 private void schedule(long delayMs){
  synchronized(lock){if(scheduled)return;scheduled=true;}
  try{scheduler.postDelayed(tick,delayMs);}
  catch(Throwable failure){synchronized(lock){scheduled=false;}}
 }
 private A1513IdBReadOnlyWitness.PendingSourceRead[] snapshot(long now){
  try{
   A1513IdBReadOnlyWitness.PendingSourceRead[] pending=provider.snapshot(now);
   return pending==null
       ?new A1513IdBReadOnlyWitness.PendingSourceRead[0]:pending;
  }catch(Throwable ignored){
   return new A1513IdBReadOnlyWitness.PendingSourceRead[0];
  }
 }
 private void runTick(){
  synchronized(lock){
   scheduled=false;
   if(running)return;
   running=true;
  }
  try{
   long now=clock.now();
   for(A1513IdBReadOnlyWitness.PendingSourceRead pending:snapshot(now)){
    if(pending==null)continue;
    try{rechecker.recheck(pending,now);}catch(Throwable ignored){}
   }
  }finally{
   synchronized(lock){running=false;}
   if(snapshot(clock.now()).length>0)schedule(intervalMs);
  }
 }
}

