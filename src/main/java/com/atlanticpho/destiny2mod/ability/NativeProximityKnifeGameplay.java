package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Proximity Knife owns its attached state, real convex trigger and delayed
 * independent damage event. MC arm/lifetime/scale remain named host policies. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeProximityKnifeGameplay {
    public static final double EXPLICIT_MC_QUERY_SCALE=1;
    private static final class Trap {
        final ServerPlayer owner;final ServerLevel level;final NativeMeleeGameplay.Profile profile;
        final GuardianSkillProjectileEntity carrier;final Entity anchor;final Vec3 localOffset,localNormal;
        final float anchorYaw;final long armTick,deadline;long triggered=-1;float triggerElapsed;boolean armed;
        Vec3 point,normal;
        NativeProximityKnifeMcTrigger query;
        Trap(ServerPlayer owner,NativeMeleeGameplay.Profile profile,GuardianSkillProjectileEntity carrier,Entity anchor,Vec3 point,Vec3 normal){
            this.owner=owner;level=owner.serverLevel();this.profile=profile;this.carrier=carrier;this.anchor=anchor;this.point=point;this.normal=normal;
            anchorYaw=anchor==null?0:anchor.getYRot();localOffset=anchor==null?Vec3.ZERO:point.subtract(anchor.position());localNormal=normal;
            long now=level.getGameTime();armTick=now+profile.mechanics().armTicks();deadline=now+profile.mechanics().trapTicks();
        }
        long cast(){return carrier.castIdentity();}
        void update(){if(anchor==null||anchor.isRemoved()||anchor.level()!=level)return;float angle=(float)Math.toRadians(anchorYaw-anchor.getYRot());var next=anchor.position().add(localOffset.yRot(angle));var facing=localNormal.yRot(angle);if(!point.equals(next)||!normal.equals(facing))query=null;point=next;normal=facing;}
    }
    private static final java.util.Set<Trap> TRAPS=new java.util.LinkedHashSet<>();
    public static boolean projectileImpact(GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point){
        if(projectile.inventoryHash()!=4016776973L)return false;
        var profile=NativeMeleeGameplay.profile(projectile.inventoryHash());
        if(profile==null||!(projectile.getOwner()instanceof ServerPlayer owner)||!valid(owner,owner.serverLevel()))return true;
        Vec3 normal=direct instanceof LivingEntity?projectile.getDeltaMovement().normalize().reverse():projectile.surfaceNormal();
        if(normal.lengthSqr()<1e-10)normal=projectile.launchDirection().reverse();normal=normal.normalize();
        if(direct instanceof LivingEntity target&&MeleeCombat.enemy(owner,target)&&profile.payload().directDamage()>0)
            NativeProximityKnifeDamage.direct(owner,projectile.castIdentity(),target,profile.payload().directDamage(),projectile);
        Trap first=null;
        int owned=0;
        for(var existing:TRAPS){
            if(existing.owner!=owner)continue;
            if(first==null)first=existing;
            if(++owned==4){stop(first);break;}
        }
        var trap=new Trap(owner,profile,projectile,direct instanceof LivingEntity?direct:null,point,normal);TRAPS.add(trap);
        NativeProximityKnifeEvents.attached(projectile,trap.anchor,point,normal,trap.deadline);
        return true;
    }
    private static boolean valid(ServerPlayer owner,ServerLevel level){
        return owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()&&owner.serverLevel()==level&&GuardianPlayerInstances.canPublish(owner)
            &&!owner.isSpectator()
            &&owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER
            &&owner.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element()==GuardianElement.SOLAR&&!SourcePerkBridge.suppressed(owner);
    }
    private static void stop(Trap trap){TRAPS.remove(trap);NativeProximityKnifeEvents.stopped(trap.owner,trap.cast());}
    public static void clear(ServerPlayer owner){for(var t:List.copyOf(TRAPS))if(t.owner==owner)stop(t);}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var trap:List.copyOf(TRAPS)){
            if(!TRAPS.contains(trap))continue;
            long now=trap.level.getGameTime();
            trap.update();
            if(!valid(trap.owner,trap.level)||!trap.level.hasChunkAt(BlockPos.containing(trap.point))){stop(trap);continue;}
            if(trap.triggered>=0){
                // Source target104 is ADDSS caller-delta, not an exact double
                // seconds comparison (.4f would incorrectly wait a ninth MC tick).
                trap.triggerElapsed=trap.triggerElapsed+1f/20;
                if(trap.triggerElapsed<NativeProximityKnifeSourcePolicy.TRIGGER_DELAY_SECONDS)continue;
                TRAPS.remove(trap); // Consume before damage callbacks can reenter owner cleanup.
                NativeProximityKnifeEvents.detonated(trap.owner,trap.cast(),trap.point);
                NativeProximityKnifeDamage.region(trap.owner,trap.profile,trap.cast(),trap.point,trap.normal,trap.carrier,EXPLICIT_MC_QUERY_SCALE);
                NativeProximityKnifeEvents.regionCompleted(trap.owner,trap.cast(),trap.point);
                continue;
            }
            if(now>=trap.deadline){stop(trap);continue;}
            if(now<trap.armTick)continue;
            if(!trap.armed){trap.armed=true;NativeProximityKnifeEvents.armed(trap.owner,trap.cast(),trap.point);}
            if(trap.query==null)trap.query=new NativeProximityKnifeMcTrigger(trap.point,trap.normal,EXPLICIT_MC_QUERY_SCALE);
            var target=trap.query.firstEligible(trap.owner,trap.normal);
            if(target!=null){trap.triggered=now;long explosion=now+(long)Math.ceil(NativeProximityKnifeSourcePolicy.TRIGGER_DELAY_SECONDS*20-1e-5);
                NativeProximityKnifeEvents.triggered(trap.owner,trap.cast(),target,trap.point,explosion);}
        }
    }
    @SubscribeEvent public static void serverStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){TRAPS.clear();}
    private NativeProximityKnifeGameplay(){}
}
