package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorSelection;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildDamageWindows;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildGroupProperties;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildRecovery;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarOwnedWorkCallbacks;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Shared Work27/29 MC component consumer. Target filters, authored expressions,
 * local/world impact frames and presentation resources remain source driven.
 * MC server damage stays authoritative. Only virtual source4020 meters receive
 * the explicit MC normalized-hit adaptation; no MC living entity is damaged. */
final class NativeSolarMcComponentEffects {
    private record Group(NativeSolarChildActors.Node node,NativeSolarChildGroupProperties.Root root,NativeSolarChildRecovery recovery) {}
    private final NativeSolarActorScene actors;
    private final NativeSolarMcTargetScene targets;
    private final NativeSolarMcModelOverrides models;
    private final NativeSolarFloatMath math;
    private final Map<Integer,List<Group>> groups=new LinkedHashMap<>();
    NativeSolarMcComponentEffects(NativeSolarActorScene actors,NativeSolarMcTargetScene targets,
            NativeSolarMcModelOverrides models,NativeSolarFloatMath math) {
        this.actors=Objects.requireNonNull(actors);this.targets=Objects.requireNonNull(targets);
        this.models=Objects.requireNonNull(models);this.math=Objects.requireNonNull(math);
    }
    void bindMcOwner(NativeSolarChildActors.Node node) {
        for(var component:node.sourceComponents())if(component.definitionSchema()==0x80803FFC) {
            //The real server projectile owns C356F5's body/lifetime. Do not
            //apply the two source child-meter recovery rules to that body.
            if(component.tag()==0x80C356F5)continue;
            var root=(NativeSolarChildGroupProperties.Root)node.component(component.tag());
            var recovery=new NativeSolarChildRecovery(component.tag(),new NativeSolarChildRecovery.Scene() {
                @Override public float recoveryOverride(){return -1;} //No actual source2128 override is published by this MC cast.
                @Override public Float actorModifier6(){return null;} //Source actor920 is explicitly invalid in both owned components.
                @Override public boolean canWriteCurrentEDA0E0(){return true;} //Accepted server cast grants MC visual-state authority.
                @Override public void publishCurrent84FCE0(float previous,float next){dirty(node,component.tag());}
                @Override public void currentWritten853320(float next){dirty(node,component.tag());}
                @Override public void armReplicaTimerED4190(){throw new IllegalStateException("MC authority adapter has no replica write branch");}
                @Override public void groupMessage(int schema,int kind,int name){
                    if(kind!=4||name!=NativeSolarChildRecovery.GROUP_NAME)throw new IllegalArgumentException("Unowned source group notification");
                    //Neither owned4091 contains the matching4080/4081/407E
                    //actions. Preserve its actual publication by dirtying the
                    //same component, without inventing an extra effect.
                    dirty(node,component.tag());
                }
            });
            groups.computeIfAbsent(node.originalEntity2C(),x->new ArrayList<>()).add(new Group(node,root,recovery));
        }
    }
    void retireMcOwner(int owner){
        for(var it=groups.values().iterator();it.hasNext();){
            var rows=it.next();
            for(int i=rows.size()-1;i>=0;i--)if(rows.get(i).node().actor().sourceId()==owner)rows.remove(i);
            if(rows.isEmpty())it.remove();
        }
    }
    void frame(long delta,long now) {
        for(var rows:groups.values())for(var row:rows)if(!row.node().actor().retired()) {
            int changed=row.recovery().tick(row.root().group40e0(),now,delta,NativeSolarWorkClock.ticksToSeconds(delta),
                    (row.root().component4020().flags494&2)!=0);
            if(changed!=0)dirty(row.node(),row.root().component4020().componentTag);
        }
    }
    NativeSolarOwnedWorkFactory.Scene forSequence(NativeSolarChildActors.Node node,NativeSolarActorScene.Sequence routes,
            NativeSolarMcSequenceScene lifecycle) {
        return new NativeSolarOwnedWorkFactory.Scene() {
            @Override public void original172A580(NativeSolarOwnedWorkFactory.Definition source,
                    NativeSolarOwnedWorkCallbacks.Request27 request,NativeSolarSequenceGraphBindings.Bound inputs) {
                int target=routes.originalSelectedEntity();
                if(source.source27().useParentActor())target=actors.actors().require(target).parent3C();
                if(target==-1)return;
                var component=NativeSolarMcComponentSources.require(source.source27().componentTag());
                if(NativeSolarActorSelection.rejects(component.selectorC0(),target,targets.context(node.originalEntity2C()),0,targets.inputs()))return;
                // Work27 +0x40 is zero, +0x80 is empty and +0xC8 is local +Z for every declared row.
                // Four +0x108 programs interpolate from 1 using the current bound input 1.x.
                float weight108=1f;
                if(source.weightEnd()!=1f){
                    float x=Float.intBitsToFloat(inputs.query(1).xBits());
                    weight108=weight108(x,source.weightEnd());
                }
                var frame=actors.originalEntityPose(target);
                float[] point=request.runtimeTarget30()
                        ?worldPoint(frame,NativeSolarGraphExpressions.vector(request.runtimeTarget20()))
                        :frame.positionScale();
                var direction=NativeSolarSpawnTransform.rotate(frame.rotation(),new float[]{0,0,1,0});
                direction=NativeSolarSpawnTransform.normalizedOr(direction,new float[4],math);
                consume(component,target,node.actor().sourceId(),point,direction,0f,request.weight()*weight108);
        }
            @Override public NativeSolarOwnedWorkCallbacks.Bridge38 actualRelationBridge38(){return lifecycle;}
            @Override public NativeSolarOwnedWorkCallbacks.Bridge5 actualMaterialBridge5(){return models;}
            @Override public int originalSelectedActor5(NativeSolarOwnedWorkFactory.Definition source){return routes.originalSelectedEntity();}
            @Override public boolean originalB1F3F0(){return true;} //MC's original-material override renderer is enabled as one whole-skill feature.
            @Override public int actualKind5CallerConfiguration8(){return 1;} //Explicit MC feature admission, not a snapshot global.
        };
    }
    void original172c6b0(NativeSolarWork29Dispatch.ComponentRequest request) {
        var contact=request.contact();var actor=contact.actor();
        var point=actor.sourceImpact();var origin=actor.sourceOrigin();
        float[] direction=new float[]{point[0]-origin[0],point[1]-origin[1],point[2]-origin[2],0};
        direction=NativeSolarSpawnTransform.normalizedOr(direction,new float[4],math);
        consume(NativeSolarMcComponentSources.require(request.source().tag()),actor.selectedTarget(),
                actor.ownerActor24(),point,direction,request.scalar118(),request.scalar130());
    }
    private void consume(NativeSolarMcComponentSources.Source source,int target,int owner,float[] point,float[] direction,
                         float strength,float scaleFactor) {
        actors.actors().require(target);actors.actors().require(owner);
        //Source31DE presentation is a real consumer on this same MC recipient.
        if(source.tag()==0x80A5A782)
            targets.enqueueChildContactFeedback(source.tag(),target,direction,
                    new net.minecraft.world.phys.Vec3(point[0],point[1],point[2]),scaleFactor);
        else for(int feedback:source.feedback())targets.enqueueComponentFeedback(feedback,target,direction,scaleFactor);
        var localGroups=groups.get(target);if(localGroups==null)return;
        //MC visual-state adaptation for an owned source4020 body: its strength
        //is the source100-unit meter. Literal source scalar endpoints and the
        //admitted request weight drive that meter; server MC damage is untouched.
        float a=Float.intBitsToFloat(source.scalar14Bits()),b=Float.intBitsToFloat(source.scalar18Bits());
        float weight=Math.max(0,Math.min(1,strength));float amount=(a+(b-a)*weight)*scaleFactor;
        for(var group:localGroups) {
            var state=group.root().group40e0();float old=state.current;
            float scale=group.root().component4020().strength470;
            float normalized=scale==0?0:amount/scale;float next=Math.max(0,old-normalized);
            state.current=next;state.replicaValue98=next;
            NativeSolarChildDamageWindows.recordHit(group.root().component4020().componentTag,state.windows,old-next,amount,scale);
            NativeSolarChildRecovery.extendDeadline(state,NativeSolarMcClock.sourceTicks(group.node().carrier().level().getGameTime()),
                    group.recovery().prepareDelay(next<=0.0001f,-1,-1,null,null));
            dirty(group.node(),group.root().component4020().componentTag);
        }
    }
    private void dirty(NativeSolarChildActors.Node node,int component) {
        for(var row:NativeSolarGraphPropertySources.ports(node.actor().wrapperTag()).values())if(row.port().componentResource()==component)
            node.graphOwner().bridge().activateOriginalPort(row.port(),true);
    }
    static float weight108(float x,float end){
        // 4A 01, swizzle X, saturate, cubic (0,0,-1,1), saturate, lerp.
        x=NativeSolarGraphExpressions.min(NativeSolarGraphExpressions.max(x,0f),1f);
        return 1f+(end-1f)*(1f-x);
    }
    private static float[] worldPoint(NativeSolarWork33.Pose frame,float[] local) {
        float[] q=NativeSolarSpawnTransform.rotate(frame.rotation(),local),p=frame.positionScale();
        return new float[]{p[0]+q[0]*p[3],p[1]+q[1]*p[3],p[2]+q[2]*p[3],1};
    }
}
