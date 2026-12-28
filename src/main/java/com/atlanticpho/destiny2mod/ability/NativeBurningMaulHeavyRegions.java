package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.client.render.NativeBurningMaulHeavyCombatTimeline;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Actual185 F0 related C2F32F own C3B4AC W1. Source wait/cursor, R6/L9/.1,
 * offset70 and C2F314 are retained. MC uses current authoritative owner root/aim
 * for its physical frame, an exact cylinder/AABB host, loaded block/Barricade LOS,
 * and existing profile10HP per pulse. Native250 is not interpreted as MC health. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBurningMaulHeavyRegions {
    public static final String MC_FRAME_POLICY="CURRENT_OWNER_ROOT_AIM_ORTHONORMAL_SOURCE_X_FORWARD_Z_UP; NO_SYNTHETIC_POSE_HISTORY";
    private static final double EPSILON=1e-5;
    public record Attempt(NativeBurningMaulHitActions.Event event,double sourceAge,int target,Vec3 origin,Vec3 axis,
        Vec3 point,Double radialDistanceSource,float weight,boolean inside,boolean visible,float requested,float before,float after,boolean accepted,boolean sameCastCooldownBridge){}
    public record Pulse(NativeBurningMaulHitActions.Event event,double sourceAge,int sourceWork,int candidates,int recipients,int accepted,Vec3 origin,Vec3 axis){}
    /** Original3F30 event5 has an affected recipient, not a world-origin actor. This
     * witness distinguishes selected query recipient from HP damage acceptance. */
    public record Recipient(NativeBurningMaulHitActions.Event event,double sourceAge,int target,UUID targetUUID,
        int eventKind,int eventResource,Vec3 point,boolean damageAccepted){}
    public record Retirement(long cast,long attack,long tick,double sourceAge,String reason){}
    private record Pending(LivingEntity target,NativeBurningMaulCylinder.Sample sample,float weight,boolean visible){}

    private static final class Active {
        final ServerPlayer owner;final ServerLevel level;final NativeBurningMaulAttackActions.Attack attack;
        final NativeBurningMaulHeavyCombatTimeline timeline;long tick;boolean delivered;
        Active(ServerPlayer p,NativeBurningMaulAttackActions.Attack a){owner=p;level=p.serverLevel();attack=a;tick=level.getGameTime();
            timeline=new NativeBurningMaulHeavyCombatTimeline(a.action(),(int)(a.identity()^(a.identity()>>>32)),new NativeBurningMaulHeavyCombatTimeline.Host(){
                public void pulse(double age){deliver(Active.this,age);}
                public void creation(int work,double age){NativeBurningMaulWaveActions.sourceCreated(owner,attack,age);}
            });}
    }
    private static final Map<ServerPlayer,Active> ACTIVE=new WeakHashMap<>();


    /** Actual185 sourceHit callback only, at original+.2s. The native timeline then owns .2666 wait. */
    public static void begin(ServerPlayer owner,NativeBurningMaulAttackActions.Attack attack){
        if(attack.action()!=185)return;
        if(!attack.secondary())throw new IllegalArgumentException("Actual selected heavy source action required");
        var old=ACTIVE.get(owner);if(old!=null){if(old.attack.identity()==attack.identity())return;retire(old,"superseded_actual_action");}
        var active=new Active(owner,attack);if(!valid(active))throw new IllegalStateException("Same-cast heavy action required");
        ACTIVE.put(owner,active);NativeBurningMaulWaveActions.begin(owner,attack);active.timeline.start();
    }
    public static void ended(ServerPlayer owner,long parent){var a=ACTIVE.get(owner);if(a!=null&&a.attack.parent()==parent)retire(a,"parent_ended");NativeBurningMaulWaveActions.ended(owner,parent);}
    private static boolean valid(Active a){
        var p=a.owner;var state=NativeRoamingSupers.trackingState(p);var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        return p.isAlive()&&!p.isRemoved()&&!p.hasDisconnected()&&p.serverLevel()==a.level&&GuardianPlayerInstances.canPublish(p)
            &&state!=null&&state.inventoryHash()==2747500760L&&state.castIdentity()==a.attack.parent()
            &&action!=null&&action.instance()==a.attack.identity()&&action.action()==185;
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var a:List.copyOf(ACTIVE.values())){
            if(!valid(a)){retire(a,"owner_or_action_invalid");continue;}
            long now=a.level.getGameTime();if(now>=a.attack.start()+a.attack.duration()){retire(a,"actual_action_expired");continue;}
            while(a.tick<now&&ACTIVE.get(a.owner)==a){for(int sub=0;sub<3&&ACTIVE.get(a.owner)==a;sub++)a.timeline.substep();a.tick++;}
            if(ACTIVE.get(a.owner)==a&&!a.timeline.active())retire(a,"source_timeline_drained");
        }
    }
    private static NativeBurningMaulCylinder.Frame frame(ServerPlayer owner){
        Vec3 forward=owner.getLookAngle().normalize();Vec3 right=new Vec3(-forward.z,0,forward.x);
        if(right.lengthSqr()<1e-10){Vec3 horizontal=Vec3.directionFromRotation(0,owner.getYRot());right=new Vec3(-horizontal.z,0,horizontal.x);}right=right.normalize();
        Vec3 up=right.cross(forward).normalize();
        Vec3 origin=owner.position().add(forward.scale(NativeSkillMetric.blocks(NativeBurningMaulHeavyRegionSource.OFFSET_X)))
            .add(up.scale(NativeSkillMetric.blocks(NativeBurningMaulHeavyRegionSource.OFFSET_Z)));
        return new NativeBurningMaulCylinder.Frame(origin,up,forward,right);
    }
    private static void deliver(Active a,double sourceAge){
        if(ACTIVE.get(a.owner)!=a||!valid(a))return;
        if(a.delivered)throw new IllegalStateException("Original heavy Work1 must not deliver twice");
        a.delivered=true;var owner=a.owner;var frame=frame(owner);
        double radius=NativeSkillMetric.blocks(NativeBurningMaulHeavyRegionSource.RADIUS),length=NativeSkillMetric.blocks(NativeBurningMaulHeavyRegionSource.LENGTH);
        var bounds=NativeBurningMaulCylinder.bounds(frame,radius,length,NativeBurningMaulHeavyRegionSource.SPLIT);
        var targets=a.level.getEntitiesOfClass(LivingEntity.class,bounds,t->MeleeCombat.enemy(owner,t));targets.sort(Comparator.comparingInt(LivingEntity::getId));
        var pending=new ArrayList<Pending>(targets.size());Vec3 from=frame.origin().add(frame.axis().scale(EPSILON));
        for(var target:targets){
            var sample=NativeBurningMaulCylinder.sample(frame,radius,length,NativeBurningMaulHeavyRegionSource.SPLIT,target.getBoundingBox());
            float weight=sample==null?0:NativeBurningMaulHeavyRegionSource.weight(NativeSkillMetric.sourceUnits(sample.radialBlocks()));
            boolean visible=sample!=null&&MeleeCombat.visible(owner,from,sample.point());pending.add(new Pending(target,sample,weight,visible));
        }
        // Freeze every recipient and all LOS before the first HP mutation, including low-HP occluders.
        long now=a.level.getGameTime();var event=new NativeBurningMaulHitActions.Event(a.attack.parent(),a.attack.identity(),185,now,
            NativeBurningMaulHeavyRegionSource.SEQUENCE,NativeBurningMaulHeavyRegionSource.WORK_OFFSET,NativeBurningMaulHeavyRegionSource.SHAPE_OFFSET,
            NativeBurningMaulHeavyRegionSource.OWN_DAMAGE,-1);
        float maximum=Objects.requireNonNull(NativeRoamingSupers.profile(2747500760L)).damage();int acceptedCount=0,recipientCount=0;
        for(var row:pending){
            var target=row.target();float before=target.getHealth(),amount=maximum*row.weight();boolean accepted=false,bridge=false;
            if(row.visible()&&row.weight()>0&&Float.isFinite(amount)&&amount>0){
                var previous=NativeBurningMaulRegions.previous(target);
                bridge=target.invulnerableTime>10&&previous!=null&&previous.owner().equals(owner.getUUID())&&previous.event().cast()==event.cast()
                    &&!previous.event().equals(event)&&target.getLastHurtByMob()==owner;
                int old=target.invulnerableTime;if(bridge)target.invulnerableTime=0;
                try{accepted=SkillElementCombat.hurt(owner,target,ArmorStat.SUPER,GuardianElement.SOLAR,amount,null,event);}
                finally{if(bridge)target.invulnerableTime=Math.max(old,target.invulnerableTime);}
                if(accepted)acceptedCount++;
            }
            if(row.visible()){
                recipientCount++;
                // The actual native accepted-query recipient drives event5, not hurt()'s boolean.
                // C3A65F related child remains unadmitted; no generic world explosion is emitted.

            }

        }

    }
    private static void retire(Active a,String reason){if(ACTIVE.remove(a.owner,a)){a.timeline.stop();}}


    private static <T> void append(Map<Long,List<T>> map,long cast,T row){map.computeIfAbsent(cast,k->new ArrayList<>()).add(row);while(map.size()>128)map.remove(map.keySet().iterator().next());}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){ACTIVE.clear();}
    private NativeBurningMaulHeavyRegions(){}
}
