package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.client.render.NativeBurningMaulCombatTimeline;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Selected F0 actor's actual source Work29 starts, independent of the narrow20E3 contact.
 * Current MC owner-root/up hosts native Z-up9135. Exact finite cylinder/AABB intersection
 * follows broadphase, then original dimensionless98; native Havok/classification are open. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBurningMaulRegions {
    public record Sample(Vec3 point,double radialDistanceSource){}
    public record Attempt(NativeBurningMaulHitActions.Event event,int pulse,double sourceAge,int target,Vec3 origin,
        Vec3 point,Double radialDistanceSource,float weight,boolean inside,boolean visible,float requested,
        float before,float after,boolean accepted,boolean sameCastCooldownBridge){}
    public record Pulse(long cast,long attack,int action,long tick,int ordinal,double sourceAge,int sequence,int work,
        int sourceActionOffset,int sourceQueryOffset,Vec3 origin,int candidates,int accepted){}
    public record Retirement(long cast,long attack,long tick,double sourceAge,String reason){}
    private record Pending(LivingEntity target,Sample sample,boolean visible,float weight){}
    record LastOwn(UUID owner,NativeBurningMaulHitActions.Event event){}
    private static final class Active {
        final ServerPlayer owner;final ServerLevel level;final NativeBurningMaulAttackActions.Attack attack;
        final NativeBurningMaulCombatTimeline timeline;long tick;int pulse;
        Active(ServerPlayer p,NativeBurningMaulAttackActions.Attack a){
            owner=p;level=p.serverLevel();attack=a;tick=level.getGameTime();
            timeline=new NativeBurningMaulCombatTimeline(a.action(),(int)(a.identity()^(a.identity()>>>32)),(r,age)->deliver(this,r,age));
        }
    }
    private static final Map<ServerPlayer,Active> ACTIVE=new WeakHashMap<>();
    private static final Map<LivingEntity,LastOwn> LAST_OWN=new WeakHashMap<>();
    static LastOwn previous(LivingEntity target){return LAST_OWN.get(target);}

    /** Called from the actual sourceHitActions callback, not input/button reception. */
    public static void begin(ServerPlayer owner,NativeBurningMaulAttackActions.Attack attack){
        if(!NativeBurningMaulRegionSource.supports(attack.action()))return;
        if(attack.secondary())throw new IllegalArgumentException("Secondary attack cannot select the spin actor");
        var old=ACTIVE.get(owner);if(old!=null){if(old.attack.identity()==attack.identity())return;retire(old,"superseded_actual_action");}
        var active=new Active(owner,attack);if(!valid(active))throw new IllegalStateException("Actual same-cast Maul action required");
        ACTIVE.put(owner,active);active.timeline.start();
    }
    public static void ended(ServerPlayer owner,long parent){var active=ACTIVE.get(owner);if(active!=null&&active.attack.parent()==parent)retire(active,"parent_ended");}
    private static boolean valid(Active a){
        var p=a.owner;var state=NativeRoamingSupers.trackingState(p);
        var action=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
        return p.isAlive()&&!p.isRemoved()&&!p.hasDisconnected()&&p.serverLevel()==a.level&&GuardianPlayerInstances.canPublish(p)
            &&state!=null&&state.inventoryHash()==NativeBurningMaulRegionSource.INVENTORY_HASH&&state.castIdentity()==a.attack.parent()
            &&action!=null&&action.instance()==a.attack.identity()&&action.action()==a.attack.action();
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var a:List.copyOf(ACTIVE.values())){
            if(!valid(a)){retire(a,"owner_or_action_invalid");continue;}
            long now=a.level.getGameTime();
            if(now>=a.attack.start()+a.attack.duration()){retire(a,"actual_action_expired");continue;}
            while(a.tick<now&&ACTIVE.get(a.owner)==a){
                for(int sub=0;sub<3&&ACTIVE.get(a.owner)==a;sub++)a.timeline.substep();
                a.tick++;
            }
            if(ACTIVE.get(a.owner)==a&&!a.timeline.active())retire(a,"source_timeline_drained");
        }
    }
    private static void retire(Active a,String reason){
        if(ACTIVE.get(a.owner)!=a)return;ACTIVE.remove(a.owner);a.timeline.stop();

    }
    /** Exact intersection for the explicit vertical MC cylinder vs an actual living AABB.
     * Axial caps are finite; the closest radial point may be inside while bbox centre is out. */
    public static Sample sample(NativeBurningMaulRegionSource.Region r,Vec3 origin,AABB box){
        double radius=NativeSkillMetric.blocks(r.radius()),length=NativeSkillMetric.blocks(r.length());
        double low=Math.max(box.minY,origin.y-length*r.split()),high=Math.min(box.maxY,origin.y+length*(1-r.split()));
        if(low>high)return null;
        double x=Math.clamp(origin.x,box.minX,box.maxX),z=Math.clamp(origin.z,box.minZ,box.maxZ);
        double radial=Math.hypot(x-origin.x,z-origin.z);if(radial>radius)return null;
        double y=Math.clamp(origin.y+NativeBurningMaulRegionSource.MC_EPSILON_BLOCKS,low,high);
        return new Sample(new Vec3(x,y,z),NativeSkillMetric.sourceUnits(radial));
    }
    private static void deliver(Active a,NativeBurningMaulRegionSource.Region r,double sourceAge){
        if(ACTIVE.get(a.owner)!=a||!valid(a))return;
        var owner=a.owner;Vec3 origin=owner.position();double radius=NativeSkillMetric.blocks(r.radius()),length=NativeSkillMetric.blocks(r.length());
        var box=new AABB(origin.x-radius,origin.y-length*r.split(),origin.z-radius,origin.x+radius,origin.y+length*(1-r.split()),origin.z+radius);
        var targets=new ArrayList<>(a.level.getEntitiesOfClass(LivingEntity.class,box,t->MeleeCombat.enemy(owner,t)));
        targets.sort(Comparator.comparingInt(LivingEntity::getId));
        var pending=new ArrayList<Pending>();Vec3 from=origin.add(0,NativeBurningMaulRegionSource.MC_EPSILON_BLOCKS,0);
        for(var target:targets){
            Sample s=sample(r,origin,target.getBoundingBox());float weight=s==null?0:NativeBurningMaulRegionSource.weight(r,s.radialDistanceSource());
            boolean visible=s!=null&&weight>0&&MeleeCombat.visible(owner,from,s.point());
            pending.add(new Pending(target,s,visible,weight));
        }
        // All block/other-Barricade LOS results precede the first health mutation.
        long now=a.level.getGameTime();int ordinal=++a.pulse,acceptedCount=0;
        var event=new NativeBurningMaulHitActions.Event(a.attack.parent(),a.attack.identity(),a.attack.action(),now,
            r.sequence(),r.sourceActionOffset(),r.sourceQueryOffset(),NativeBurningMaulRegionSource.OWN_DAMAGE,-1);
        float maximum=Objects.requireNonNull(NativeRoamingSupers.profile(NativeBurningMaulRegionSource.INVENTORY_HASH)).damage();
        for(var row:pending){
            var target=row.target();float before=target.getHealth(),amount=maximum*row.weight();boolean accepted=false,bridge=false;
            if(row.visible()&&row.weight()>0&&Float.isFinite(amount)&&amount>0){
                LastOwn previous=LAST_OWN.get(target);
                // Local finite-source pulse bridge only while the last SUCCESSFUL hit caused this
                // window and belongs to this owner+parent. A foreign successful hit removes it.
                bridge=target.invulnerableTime>10&&previous!=null&&previous.owner().equals(owner.getUUID())
                    &&previous.event().cast()==event.cast()&&!previous.event().equals(event)&&target.getLastHurtByMob()==owner;
                int old=target.invulnerableTime;if(bridge)target.invulnerableTime=0;
                try{accepted=SkillElementCombat.hurt(owner,target,ArmorStat.SUPER,GuardianElement.SOLAR,amount,null,event);}
                finally{if(bridge)target.invulnerableTime=Math.max(old,target.invulnerableTime);}
                if(accepted)acceptedCount++;
            }

        }

    }
    /** Observe actual final damage, including the existing Maul direct contact. Never retain a
     * prior Maul exemption across another owner's/environmental successful damage. */
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void damaged(LivingDamageEvent.Post event){
        var target=event.getEntity();if(target.level().isClientSide||!(event.getNewDamage()>0))return;
        if(event.getSource() instanceof ArmorEffects.AbilityDamageSource source
            &&source.burningMaulEvent!=null&&event.getSource().getEntity() instanceof ServerPlayer owner)
            LAST_OWN.put(target,new LastOwn(owner.getUUID(),source.burningMaulEvent));
        else LAST_OWN.remove(target);
    }

    private static <T> void append(Map<Long,List<T>> rows,long cast,T value){rows.computeIfAbsent(cast,k->new ArrayList<>()).add(value);while(rows.size()>128)rows.remove(rows.keySet().iterator().next());}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){ACTIVE.clear();LAST_OWN.clear();}
    private NativeBurningMaulRegions(){}
}
