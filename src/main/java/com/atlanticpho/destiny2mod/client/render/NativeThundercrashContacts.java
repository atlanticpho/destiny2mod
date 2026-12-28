package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarGrenadePhaseClock;
import com.atlanticpho.destiny2mod.network.NativeThundercrashPhasePacket;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Work29 visual recipients. 3F31 uses accepted MC damage contacts; 3F32
 * queries actual spatial actors without that selector. Neither applies damage. */
final class NativeThundercrashContacts {
    private static final class Query {
        final NativeThundercrashEffects.Contact source;
        final NativeSolarWork16.Frame frame;
        final long tick;
        long stopped=Long.MAX_VALUE;
        Query(NativeThundercrashEffects.Contact source,NativeSolarWork16.Frame frame,long tick){this.source=source;this.frame=frame;this.tick=tick;}
    }
    private final NativeThundercrashOwner.Phase host;
    private final Map<Integer,List<Query>> queries=new LinkedHashMap<>();
    private final Map<Integer,Set<Long>> consumed=new LinkedHashMap<>();
    private final List<Map<String,Object>> receipts=new ArrayList<>();
    private boolean closed;
    NativeThundercrashContacts(NativeThundercrashOwner.Phase host){this.host=host;}
    NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        var definition=host.owner().source.contacts.get(new NativeThundercrashEffects.Key(host.sequence,work.index()));
        Query[] actual={null};
        return new NativeSolarSequenceOwner.Callbacks(null,(i,c,e)->{
            var poses=host.actualSourceFrames(definition.frame());
            if(!poses.isEmpty()){
                var pose=poses.getFirst();var p=pose.positionScale().clone();p[3]*=definition.sizeCurve().sample(worldSeconds(),host::currentBoundInput);
                actual[0]=new Query(definition,new NativeSolarWork16.Frame(pose.rotation(),p),host.sourceNow());
                queries.computeIfAbsent(work.index(),unused->new ArrayList<>()).add(actual[0]);
                if(definition.actors().stream().anyMatch(a->a.schema()==0x80803F32))spatial(actual[0]);
                feedback(actual[0]);changed();
            }
            c.remainingTicks=0;
        },null,(i,c)->{if(actual[0]!=null)actual[0].stopped=host.sourceNow();},(i,c,dt)->changed(),null);
    }
    void changed(){
        if(closed)return;
        for(var entry:queries.entrySet()){
            var episodes=entry.getValue();var seen=consumed.computeIfAbsent(entry.getKey(),unused->new HashSet<>());
            for(var fact:host.owner().contacts){
                if(seen.contains(fact.eventSequence()))continue;
                long tick=NativeSolarGrenadePhaseClock.toSourceTicks((fact.publishedTick()-fact.rootStart())/20f);
                Query selected=null;for(var q:episodes){if(q.tick>tick)break;selected=q;}
                if(selected==null||tick>selected.stopped)continue;
                seen.add(fact.eventSequence());
                for(var hit:fact.hits()){
                    var entity=Minecraft.getInstance().level.getEntity(hit.targetId());
                    if(entity instanceof LivingEntity target&&target.getUUID().equals(hit.targetUuid()))
                        target(selected,target,hit.bounds(),fact.eventSequence(),hit.damageAccepted(),0x80803F31);
                }
            }
        }
    }
    private void spatial(Query q){
        var p=q.frame.positionAndScale();double radius=q.source.radius()*p[3]/com.atlanticpho.destiny2mod.ability.NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
        var center=host.space().positionToMc(new Vec3(p[0],p[1],p[2]));
        var box=new AABB(center,center).inflate(radius);
        for(var target:Minecraft.getInstance().level.getEntitiesOfClass(LivingEntity.class,box,e->!e.isRemoved()))
            target(q,target,target.getBoundingBox(),0,false,0x80803F32);
    }
    private void target(Query q,LivingEntity target,AABB bounds,long event,boolean damageAccepted,int schema){
        Float proximity=proximity(q.source,q.frame,bounds,host.space(),host.math());if(proximity==null)return;
        float weight=q.source.weightCurve().sample(1-proximity,host::currentBoundInput)*angle(q,target);
        var names=new LinkedHashMap<String,float[]>(q.source.creation());
        var center=host.space().positionFromMc(new Vec3((bounds.minX+bounds.maxX)*.5,bounds.minY,(bounds.minZ+bounds.maxZ)*.5));
        var origin=q.frame.positionAndScale();
        names.put("12422C84",NativeSolarSpawnTransform.normalizedOr(new float[]{(float)center.x-origin[0],(float)center.y-origin[1],(float)center.z-origin[2],0},new float[]{0,0,1,0},host.math()));
        names.put("42AAE780",new float[]{weight,weight,weight,weight});
        int children=0;
        for(var actor:q.source.actors())if(actor.schema()==schema){host.contactChild(actor.wrapper(),target,names);children++;}
        receipts.add(Map.of("sequence",Integer.toUnsignedString(host.sequence,16),"work",q.source.work(),"target",target.getId(),"event",event,"source_proximity",proximity,"source_weight",weight,"children",children,"server_damage_accepted",damageAccepted,"client_damage_applied",false));
    }
    private float angle(Query q,LivingEntity target){
        if(q.source.angle()==null)return 1;
        var mc=Minecraft.getInstance();Vec3 position,forward;
        if(target==mc.getCameraEntity()){var camera=mc.gameRenderer.getMainCamera();position=camera.getPosition();var look=camera.getLookVector();forward=new Vec3(look.x(),look.y(),look.z());}
        else{float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);position=target.getEyePosition(partial);forward=target.getViewVector(partial);}
        var p=host.space().positionFromMc(position);var f=host.space().directionFromMc(forward);var o=q.frame.positionAndScale();
        var direction=NativeSolarSpawnTransform.normalizedOr(new float[]{o[0]-(float)p.x,o[1]-(float)p.y,o[2]-(float)p.z,0},new float[]{(float)f.x,(float)f.y,(float)f.z,0},host.math());
        float dot=(float)f.x*direction[0]+(float)f.y*direction[1];dot+=(float)f.z*direction[2];
        float result=q.source.angle().sample(dot,host::currentBoundInput);return Float.isFinite(result)?result:0;
    }
    static Float proximity(NativeThundercrashEffects.Contact source,NativeSolarWork16.Frame frame,AABB bounds,NativeSolarMcSpace space,com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath math){
        var p=frame.positionAndScale();if(!(p[3]>0))return null;
        var a=space.positionFromMc(new Vec3(bounds.minX,bounds.minY,bounds.maxZ));var b=space.positionFromMc(new Vec3(bounds.maxX,bounds.maxY,bounds.minZ));
        float x=Math.clamp(p[0],(float)a.x,(float)b.x),y=Math.clamp(p[1],(float)a.y,(float)b.y),z;
        if(source.shape()==3){float low=Math.max((float)a.z,p[2]-source.length()*source.split()*p[3]),high=Math.min((float)b.z,p[2]+source.length()*(1-source.split())*p[3]);if(low>high)return null;z=p[2];}
        else z=Math.clamp(p[2],(float)a.z,(float)b.z);
        float radius=source.radius()*p[3],distance=NativeFistsWholeParticleInputs.sourceLength(math,x-p[0],y-p[1],z-p[2]);if(distance>radius)return null;
        return radius>Float.intBitsToFloat(0x38D1B717)?1-distance/radius:0;
    }
    private static float worldSeconds(){return (float)((NativeSkillWorldSeconds())%28800);}
    private static double NativeSkillWorldSeconds(){return com.atlanticpho.destiny2mod.client.NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))/20.;}
    private void feedback(Query q){
        var source=q.source;
        if(source.feedback()==-1)return;
        int offset=host.owner().source.contracts.get(new NativeThundercrashEffects.Key(source.sequence(),source.work())).get("source_offset").getAsInt();
        var request=feedbackRequest(source,q.frame,host,offset,host.actorId(),host.actualSelectedActorFrame());
        if(request!=null)host.feedback.enqueue(request);
    }
    static NativeFistsMcFeedback.OriginalRequest feedbackRequest(NativeThundercrashEffects.Contact source,NativeSolarWork16.Frame frame,
            NativeFistsMcFeedback.RecipientProvider host,int sourceOffset,int actor,NativeSolarWork33.Pose context){
        var mc=Minecraft.getInstance();if(mc.player==null)return null;
        var camera=host.space().positionFromMc(mc.gameRenderer.getMainCamera().getPosition());
        float[] origin=frame.positionAndScale().clone();origin[3]*=source.feedbackScale();
        var point=host.space().positionToMc(camera);var box=new AABB(point,point);
        Float proximity=proximity(source,new NativeSolarWork16.Frame(frame.quaternion(),origin),box,host.space(),host.math());if(proximity==null||!(proximity>0))return null;
        float input=1-proximity,weight=source.feedbackWeight().sample(input,host::currentBoundInput);float[] parameters=new float[13];Arrays.fill(parameters,1);
        for(var c:source.feedbackCurves()){
            float value=NativeSolarGraphExpressions.evaluate(c.code(),c.constants(),index->index==0?splat(worldSeconds()):index==1?splat(input):host.currentBoundInput(c.boundIndices()[index-2]))[0];
            parameters[c.outputOffset()/4-1]=Math.clamp(Float.isFinite(value)?value:0,0,1);
        }
        for(int offset:new int[]{4,0xC,0x1C,0x34})parameters[offset/4-1]*=weight;
        var direction=NativeSolarSpawnTransform.normalizedOr(new float[]{(float)camera.x-origin[0],(float)camera.y-origin[1],(float)camera.z-origin[2],0},new float[]{0,0,1,0},host.math());
        var original=new NativeFistsMcFeedback.Source(source.sequence(),source.work(),sourceOffset+0x1D8,source.feedback(),NativeFistsMcFeedback.OriginKind.WORK29_ACTUAL_CONTEXT);
        var recipient=new NativeFistsWork13.Recipient(actor,mc.player.getId(),mc.player.getId(),new float[]{origin[0],origin[1],origin[2],1},direction);
        return new NativeFistsMcFeedback.OriginalRequest(original,host.actualSourceOwner(),host.actualPaidCast(),recipient,parameters,context);
    }
    private static float[] splat(float value){return new float[]{value,value,value,value};}
    void close(){closed=true;}
    Map<String,Object> snapshot(){return Map.of("targets",List.copyOf(receipts),"source_query_count",queries.values().stream().mapToInt(List::size).sum(),"closed",closed,"native_selector_taxonomy_recreated",false);}
}
