package com.atlanticpho.destiny2mod.client.render;
import com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket;
import java.util.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** All six original contact Work starts. The existing authoritative MC contact
 * decision replaces native broadphase/selector taxonomy explicitly. Original
 * finite-cylinder geometry, curves, child identities and creation data remain.
 * Accepted contacts keep their frozen START episode when delivery follows
 * the instant source END; no future contact is invented or replayed. */
final class NativeFistsContactChildren {
    private static final float[] FORWARD={0,0,1,0};
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    record Contact(NativeFistsHostFactPacket actualServerFact,LivingEntity actualTarget){Contact{Objects.requireNonNull(actualServerFact);Objects.requireNonNull(actualTarget);if(actualServerFact.kind()!=NativeFistsHostFactPacket.CONTACT||actualServerFact.targetId()!=actualTarget.getId()||!actualServerFact.targetUuid().equals(actualTarget.getUUID()))throw new IllegalArgumentException("Actual server-selected contact required");}}
    record Request(int originalSequence,int originalWork,int originalWrapper,int originalActorSelector,
        LivingEntity actualContactTarget,NativeSolarWork16.Frame actualTargetFrame,
        Map<String,float[]> actualCreationNamespace,float[] actualSourceOrigin,
        float[] actualServerImpactPoint,float[] originalWork27LocalImpact,
        Object actualParentAllocation,long actualEventSequence,boolean actualDamageAccepted){
        Request{var copy=new LinkedHashMap<String,float[]>();actualCreationNamespace.forEach((k,v)->copy.put(k,v.clone()));actualCreationNamespace=Collections.unmodifiableMap(copy);actualSourceOrigin=actualSourceOrigin.clone();actualServerImpactPoint=actualServerImpactPoint.clone();originalWork27LocalImpact=originalWork27LocalImpact.clone();}
    }
    record Feedback(int sourceResource,int sequence,int work,long actualSourceNow,float[] original13Scalars,
        float[] sourceOrigin,float[] actualViewPoint,NativeSolarWork33.Pose actualOptionalContextPose){
        Feedback{original13Scalars=original13Scalars.clone();sourceOrigin=sourceOrigin.clone();actualViewPoint=actualViewPoint.clone();}
    }
    interface Host extends NativeFistsActionChildren.Host {
        /** Real contacts retained in this exact paid/action scope, including
         * packets delivered after an instant Work head completed. */
        List<Contact> actualConfirmedContacts();
        long actualContactSourceTick(NativeFistsHostFactPacket actual);
        /** Actual local camera in source space, or no current local view. */
        float[] actualLocalContactFeedbackPoint();
        NativeSolarWork16.Frame actualTargetFrame(LivingEntity actualTarget);
        NativeFistsContactAngle.ActualView actualContactView(LivingEntity actualTarget);
        float actualGlobalSourceSeconds();
        void allocateActualContactChild(Request actual);
        void enqueueActualContactFeedback(Feedback actual);
    }
    enum Head { STARTED, ENDED, STOPPED, RESTARTED }
    static final class ActualQuery {
        final QueryScope scope;final long episode;
        final NativeFistsContactSources.Source source;final NativeSolarWork16.Frame frame;
        final long originalStartFrame,originalSourceTick;final Set<Long> consumed=new LinkedHashSet<>();
        Head head=Head.STARTED;long headFinishedTick;
        ActualQuery(QueryScope scope,long episode,NativeSolarWork16.Frame actualFrame,long actualTick,long actualFrameNumber){
            this.scope=scope;this.episode=episode;source=scope.source;
            frame=new NativeSolarWork16.Frame(actualFrame.quaternion(),actualFrame.positionAndScale());
            originalStartFrame=actualFrameNumber;originalSourceTick=actualTick;
        }
    }
    /** One original source Work in one actual sequence allocation. A repeating
     * group starts new query episodes; it does not create new server CONTACTs.
     * END drains an instant head while its accepted-event window stays valid.
     * A STOP bounds that window; the actual action scope closes all episodes. */
    static final class QueryScope {
        final NativeFistsContactSources.Source source;
        final List<ActualQuery> episodes=new ArrayList<>();
        final Set<Long> processed=new LinkedHashSet<>(),afterStop=new LinkedHashSet<>();
        boolean closed;
        QueryScope(NativeFistsContactSources.Source source){this.source=Objects.requireNonNull(source);}
        ActualQuery start(NativeSolarWork16.Frame frame,long sourceTick,long renderFrame){
            if(closed)throw new IllegalStateException("Actual Fists contact scope already ended");
            if(!episodes.isEmpty()){
                var preceding=episodes.getLast();
                if(Long.compareUnsigned(sourceTick,preceding.originalSourceTick)<0)throw new IllegalArgumentException("Actual contact query clock regressed");
                if(preceding.head==Head.STARTED){preceding.head=Head.RESTARTED;preceding.headFinishedTick=sourceTick;}
            }
            var query=new ActualQuery(this,episodes.size()+1L,frame,sourceTick,renderFrame);episodes.add(query);return query;
        }
        void finish(ActualQuery query,boolean stop,long sourceTick){
            if(query==null)return;
            if(query.scope!=this)throw new IllegalArgumentException("Different original contact source scope");
            if(query.head==Head.STARTED){query.head=stop?Head.STOPPED:Head.ENDED;query.headFinishedTick=sourceTick;}
        }
        ActualQuery claim(long actualEvent,long actualEventSourceTick){
            if(closed||episodes.isEmpty()||!processed.add(actualEvent))return null;
            // Events before the first visual query use that first actual frame.
            // Later events select the most recent START at their server time,
            // rather than whichever query happened to exist at packet receipt.
            var selected=episodes.getFirst();
            for(var query:episodes){if(Long.compareUnsigned(query.originalSourceTick,actualEventSourceTick)>0)break;selected=query;}
            if(selected.head==Head.STOPPED&&Long.compareUnsigned(actualEventSourceTick,selected.headFinishedTick)>0){afterStop.add(actualEvent);return null;}
            selected.consumed.add(actualEvent);return selected;
        }
    }
    private final Host host;
    private final Map<Integer,QueryScope> sourceScopes=new LinkedHashMap<>();
    NativeFistsContactChildren(Host actual){host=Objects.requireNonNull(actual);}
    NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        if(work.kind()!=29)throw new IllegalArgumentException("Original Fists Work29 required");var source=NativeFistsContactSources.require(host.sequence(),work.index());
        var scope=sourceScopes.computeIfAbsent(source.work(),ignored->new QueryScope(source));
        final ActualQuery[] started={null};
        return new NativeSolarSequenceOwner.Callbacks(null,(i,c,elapsed)->{
            check(i,c,work,clock);started[0]=query(scope);c.remainingTicks=0;
        },(i,c)->{check(i,c,work,clock);scope.finish(started[0],false,host.sourceNow());},
          (i,c)->{check(i,c,work,clock);scope.finish(started[0],true,host.sourceNow());},
          (i,c,delta)->{check(i,c,work,clock);consumeActualConfirmedContacts(scope,"actual_source_query_callback",null);},null);
    }
    private static void check(int index,NativeSolarWorkClock.State actual,NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        if(index!=work.index()||actual!=clock)throw new IllegalArgumentException("Different actual source Work29 clock");
    }
    private ActualQuery query(QueryScope scope){
        var source=scope.source;
        var frames=host.actualSourceFrames(source.frameSelector());
        if(frames.isEmpty())return null;
        var original=frames.getFirst();float[] position=original.positionScale().clone();
        float input=source.C8BoundInput()<0?0:host.currentBoundInput(source.C8BoundInput())[0];
        float scale=NativeFistsContactCurves.sample(source.sequence(),source.work(),0xC8,host.actualGlobalSourceSeconds(),input).x();position[3]*=scale;
        var queryFrame=new NativeSolarWork16.Frame(original.rotation(),position);
        var actual=scope.start(queryFrame,host.sourceNow(),GuardianPoseSockets.frame());
        consumeActualConfirmedContacts(scope,"same_original_START",actual);actualFeedback(source,queryFrame);return actual;
    }
    /** MC contact packets may arrive after the original instant Work head has
     * ended. This consumes each real event once against its frozen source
     * query, without restarting the Work, moving its origin or extending time. */
    void actualConfirmedContactsChanged(){for(var scope:List.copyOf(sourceScopes.values()))consumeActualConfirmedContacts(scope,"actual_later_server_CONTACT",null);}
        boolean hasOpenContacts(){for(var scope:sourceScopes.values())if(!scope.closed)return true;return false;}
        void endActualContactScope(String actualReason){for(var scope:sourceScopes.values())scope.closed=true;}
    private void consumeActualConfirmedContacts(QueryScope scope,String actualDelivery,ActualQuery justStarted){
        if(scope.closed)return;
        var selected=new LinkedHashMap<ActualQuery,List<Contact>>();
        if(justStarted!=null)selected.put(justStarted,new ArrayList<>());
        for(var contact:host.actualConfirmedContacts()){
            var packet=contact.actualServerFact();var query=scope.claim(packet.eventSequence(),host.actualContactSourceTick(packet));
            if(query!=null)selected.computeIfAbsent(query,ignored->new ArrayList<>()).add(contact);
        }
        for(var entry:selected.entrySet())consumeActualConfirmedContacts(entry.getKey(),entry.getValue(),actualDelivery);
    }
    private void consumeActualConfirmedContacts(ActualQuery actual,List<Contact> actualContacts,String actualDelivery){
        var source=actual.source;var queryFrame=actual.frame;float[] position=queryFrame.positionAndScale();

        for(var contact:actualContacts){
            var target=contact.actualTarget();if(target.isRemoved()||target.level()!=host.actualControlledSourceActor().level())continue;
            var sample=actualCylinderSample(source,queryFrame,contact.actualServerFact().actualTargetBounds());
            if(sample==null)continue;
            float original98=NativeFistsContactCurves.sample(source.sequence(),source.work(),0x98,1.0f-sample.proximity,0).x();
            boolean source148=source.sequence()==0x80C3B94E&&source.work()==2;
            float viewFactor=NativeFistsContactAngle.factor(source.sequence(),source.work(),position,source148?host.actualContactView(target):null,host.math());
            float weight=original98*viewFactor;
            var currentFrame=host.actualTargetFrame(target);var bounds=Objects.requireNonNull(contact.actualServerFact().actualTargetBounds());
            var contactOrigin=host.space().positionFromMc(new Vec3((bounds.minX+bounds.maxX)*.5,bounds.minY,(bounds.minZ+bounds.maxZ)*.5));
            var targetFrame=new NativeSolarWork16.Frame(currentFrame.quaternion(),currentFrame.positionAndScale());
            var actualContactPose=targetFrame.positionAndScale();
            actualContactPose[0]=(float)contactOrigin.x;actualContactPose[1]=(float)contactOrigin.y;actualContactPose[2]=(float)contactOrigin.z;
            float[] origin={position[0],position[1],position[2],1};
            Vec3 actualPoint=host.space().positionFromMc(contact.actualServerFact().point());float[] impact={(float)actualPoint.x,(float)actualPoint.y,(float)actualPoint.z,1};
            float[] targetPosition=targetFrame.positionAndScale();float[] delta={targetPosition[0]-origin[0],targetPosition[1]-origin[1],targetPosition[2]-origin[2],1.0f-origin[3]};
            float[] direction=NativeSolarSpawnTransform.normalizedOr(delta,FORWARD,host.math());
            var namespace=new LinkedHashMap<String,float[]>();for(var row:source.creation()){int[] b=row.originalValueBits();namespace.put(HEX.toHexDigits(row.key()),new float[]{Float.intBitsToFloat(b[0]),Float.intBitsToFloat(b[1]),Float.intBitsToFloat(b[2]),Float.intBitsToFloat(b[3])});}
            namespace.put("12422C84",direction);namespace.put("42AAE780",new float[]{weight,weight,weight,weight});
            float[] local=NativeSolarWork29Actor.localImpact(targetFrame,impact);
            for(var actor:source.actors())host.allocateActualContactChild(new Request(source.sequence(),source.work(),actor.wrapper(),actor.originalSelector(),target,targetFrame,namespace,origin,impact,local,host.actualAllocation(),contact.actualServerFact().eventSequence(),contact.actualServerFact().damageAccepted()));

        }

    }
    private record Sample(float[] point,float proximity){}
    private Sample actualCylinderSample(NativeFistsContactSources.Source source,NativeSolarWork16.Frame frame,net.minecraft.world.phys.AABB actualServerContactBox){
        float[] p=frame.positionAndScale();if(!(p[3]>0))return null;
        var box=Objects.requireNonNull(actualServerContactBox,"Actual server CONTACT geometry required");var a=host.space().positionFromMc(new Vec3(box.minX,box.minY,box.maxZ));var b=host.space().positionFromMc(new Vec3(box.maxX,box.maxY,box.minZ));
        float low=Math.max((float)a.z,p[2]-source.length()*source.split()*p[3]),high=Math.min((float)b.z,p[2]+source.length()*(1.0f-source.split())*p[3]);if(low>high)return null;
        float x=Math.clamp(p[0],(float)a.x,(float)b.x),y=Math.clamp(p[1],(float)a.y,(float)b.y),z=Math.clamp(p[2],low,high),radius=source.radius()*p[3];
        float radial=length(x-p[0],y-p[1],0);if(radial>radius)return null;
        float proximity=radius>Float.intBitsToFloat(0x38D1B717)?1.0f-radial/radius:0;
        return new Sample(new float[]{x,y,z,1},proximity);
    }
    /** E519B0 point proximity for the current original axis0, not a sphere. */
    private float pointProximity(NativeFistsContactSources.Source source,NativeSolarWork16.Frame frame,float[] point){
        float[] p=frame.positionAndScale();float radius=source.radius()*p[3],bottom=p[2]-source.length()*source.split()*p[3],height=source.length()*p[3],axial=point[2]-bottom;
        if(axial<0||axial>height||!(radius>Float.intBitsToFloat(0x38D1B717)))return 0;
        return 1.0f-length(point[0]-p[0],point[1]-p[1],0)/radius;
    }
    private float length(float x,float y,float z){float square=(y*y+x*x)+z*z,estimate=host.math().reciprocalSqrtEstimate(square),half=.5f*square,product=estimate*estimate;product*=half;float inverse=(.5f-product)*estimate+estimate;if(Float.isNaN(inverse))inverse=estimate;return inverse==Float.POSITIVE_INFINITY?0:inverse*square;}
    private void actualFeedback(NativeFistsContactSources.Source source,NativeSolarWork16.Frame query){
        if(source.feedbackResource()==-1)return;float[] view=host.actualLocalContactFeedbackPoint();if(view==null)return;
        float[] p=query.positionAndScale().clone();p[3]*=source.feedbackScale178();var frame=new NativeSolarWork16.Frame(query.quaternion(),p);
        float proximity=pointProximity(source,frame,view);if(!(proximity>0))return;
        float weight=NativeFistsContactCurves.sample(source.sequence(),source.work(),0x180,1-proximity,0).x();float[] scalars=new float[13];Arrays.fill(scalars,1);
        int[] curves={0x70,0xB0,0xF0,0x130,0x170,0x1B0,0x270,0x2B0,0x1F0,0x230},targets={8,0xC,0x10,0x14,0x18,0x1C,0x30,0x34,0x20,0x24};
        for(int i=0;i<curves.length;i++){float value=NativeFistsContactCurves.sample(source.sequence(),source.work(),0x1D8+curves[i],host.actualGlobalSourceSeconds(),1-proximity).x();value=value>=0?value:0;scalars[targets[i]/4-1]=value<1?value:1;}
        for(int offset:new int[]{4,0xC,0x1C,0x34})scalars[offset/4-1]*=weight;
        host.enqueueActualContactFeedback(new Feedback(source.feedbackResource(),source.sequence(),source.work(),host.sourceNow(),scalars,new float[]{p[0],p[1],p[2],1},view,host.actualSelectedActorFrame()));
    }
    Map<String,Object> snapshot(){
        var queries=new ArrayList<Map<String,Object>>();
        for(var scope:sourceScopes.values())for(var query:scope.episodes){
            var row=new LinkedHashMap<String,Object>();row.put("work",scope.source.work());row.put("query_episode",query.episode);
            row.put("original_start_frame",query.originalStartFrame);row.put("original_source_tick",query.originalSourceTick);
            row.put("frozen_query_position",query.frame.positionAndScale().clone());row.put("source_head",query.head.name());row.put("source_head_finished_tick",query.headFinishedTick);
            row.put("actual_consumed_contact_events",List.copyOf(query.consumed));row.put("source_scope_processed_events",List.copyOf(scope.processed));
            row.put("source_scope_rejected_after_STOP",List.copyOf(scope.afterStop));row.put("closed",scope.closed);queries.add(Map.copyOf(row));
        }
        return Map.of("actual_source_scopes",List.copyOf(queries),
            "native_target_query_claimed",false,"native_target_query_timing_recreated",false,"actual_server_CONTACT_geometry_used",true,
            "MC_contact_episode_policy","real START captures a new frame; actual server event time chooses its episode; once per source Work/action scope across repeats");
    }
}
