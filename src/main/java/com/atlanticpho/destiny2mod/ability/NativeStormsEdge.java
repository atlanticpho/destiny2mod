package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Source-described three throws, with explicit MC clocks, placement and damage.
 * Arrival source-body presentation has a separate lifecycle; native whirlwind
 * emitter and complete original timings remain separately tracked. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeStormsEdge {
    private static final double[] BACK_OFFSETS={0,.35,.7,1.05};
    private static final double[] LIFT_OFFSETS={0,.35,-.35};
    public static final long INVENTORY=3769507635L;
    public record Config(int maximumThrows,int windowTicks,int arrivalLockTicks) {}
    public static Config config(){return GuardianSkillDefinitions.additionalComponents().storms().get(INVENTORY);}
    static Config readDefinition(com.google.gson.JsonObject row){
        var r=row.getAsJsonObject("mc_reactivation");
        var c=new Config(r.get("maximum_throws").getAsInt(),r.get("window_ticks").getAsInt(),r.get("arrival_lock_ticks").getAsInt());
        return c;
    }
    private static final class Session {
        final ServerPlayer owner;final ServerLevel level;final long identity,until;
        GuardianActionPacket pending;GuardianSkillProjectileEntity projectile;
        long flightIdentity,recastAfter;int used;boolean lastReady;
        Session(ServerPlayer owner,GuardianActionPacket packet){this.owner=owner;level=owner.serverLevel();identity=packet.instance();until=level.getGameTime()+config().windowTicks();}
    }
    private static final Map<ServerPlayer,Session> SESSIONS=new IdentityHashMap<>();
    public record State(long sessionId,int remainingTicks,int throwsRemaining,boolean ready) {}
    private static boolean belongs(Session s){
        var p=s.owner;var selected=NativeSuperAnimations.selected(p);var loadout=GuardianLoadouts.current(p);
        return GuardianPlayerInstances.canPublish(p)&&p.isAlive()&&!p.isRemoved()&&!p.hasDisconnected()&&!p.isSpectator()
            &&p.serverLevel()==s.level&&!SourcePerkBridge.suppressed(p)&&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
            &&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER
            &&loadout.guardianClass()==GuardianClass.HUNTER&&loadout.element()==GuardianElement.ARC
            &&selected!=null&&selected.inventoryHash()==INVENTORY&&s.level.getGameTime()<s.until;
    }
    private static boolean canRepeat(Session s){return s.pending==null&&s.flightIdentity==0&&s.used<config().maximumThrows()
        &&s.level.getGameTime()>=s.recastAfter&&s.owner.getData(ModAttachmentTypes.ARC_BUSY.get())==0
        &&s.owner.getData(ModAttachmentTypes.ABILITY_CAST.get())==0&&s.owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0;}
    public static State state(ServerPlayer owner){var s=SESSIONS.get(owner);return s==null||!belongs(s)?null:
        new State(s.identity,(int)(s.until-s.level.getGameTime()),config().maximumThrows()-s.used,canRepeat(s));}
    public static boolean owns(ServerPlayer owner){return state(owner)!=null;}
    public static boolean ready(ServerPlayer owner){var s=SESSIONS.get(owner);if(s!=null&&!belongs(s)){cancel(owner);s=null;}
        return s==null?owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())>=FistsRules.CHARGE:canRepeat(s);}
    public static void send(ServerPlayer owner){var s=SESSIONS.get(owner);if(s==null)return;var current=state(owner);
        boolean ready=current!=null&&current.ready();s.lastReady=ready;
        NetworkHandler.sendToClientPlayer(new StormsEdgeStatePacket(owner.getId(),s.identity,s.level.getGameTime(),
            current==null?0:current.remainingTicks(),current==null?0:current.throwsRemaining(),ready),owner);
    }
    /** The normal action kernel has allocated this exact packet before payment. */
    public static boolean spend(ServerPlayer owner,int releaseTick){
        var packet=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        var selected=NativeSuperAnimations.selected(owner);long now=owner.level().getGameTime();
        if(packet==null||selected==null||selected.inventoryHash()!=INVENTORY||packet.action()!=selected.action()
                ||packet.instance()<=0||packet.start()!=now||releaseTick<0||releaseTick>=packet.duration())return false;
        var s=SESSIONS.get(owner);boolean first=s==null;
        // requestAction already tested the ordinary busy gate. Reservation now
        // validates the newly allocated action, rather than rejecting its own lock.
        if(owner.getData(ModAttachmentTypes.ABILITY_CAST.get())>0||owner.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0
                ||first&&owner.getData(ModAttachmentTypes.SUPER_CHARGE.get())<FistsRules.CHARGE
                ||!first&&(!belongs(s)||s.pending!=null||s.flightIdentity!=0||s.used>=config().maximumThrows()||now<s.recastAfter))return false;
        if(first){s=new Session(owner,packet);if(!belongs(s))return false;SESSIONS.put(owner,s);}
        NativeStormsEdgeArrival.cancel(owner);
        s.pending=packet;s.used++;
        if(first){owner.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.spend(owner.getData(ModAttachmentTypes.SUPER_CHARGE.get()),FistsRules.CHARGE));
            SourcePerkBridge.abilityUsed(owner,"super",SkillElementCombat.weaponElement(GuardianElement.ARC));FistsAbilities.sync(owner);}
        send(owner);return true;
    }
    /** Exact paid/recast reservation; repeated or preview callbacks cannot launch. */
    public static boolean release(ServerPlayer owner,long identity,int releaseTick){
        var s=SESSIONS.get(owner);if(s==null||!belongs(s)||s.pending==null)return false;
        var packet=s.pending;long elapsed=s.level.getGameTime()-packet.start();
        if(packet.instance()!=identity||GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW)!=packet
                ||elapsed<releaseTick||elapsed>=packet.duration())return false;
        s.pending=null;s.flightIdentity=identity;send(owner);return true;
    }
    /** Called after actual entity insertion, before its immediate eye sweep. */
    public static void projectileReleased(GuardianSkillProjectileEntity projectile){
        if(projectile.inventoryHash()!=INVENTORY||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        var s=SESSIONS.get(owner);
        if(s==null||!belongs(s)||s.flightIdentity!=projectile.castIdentity()||s.projectile!=null
                ||projectile.payload()==null||!projectile.payload().kind().equals("super")){projectile.discard();return;}
        s.projectile=projectile;
    }
    public static void launchFailed(ServerPlayer owner,long identity){var s=SESSIONS.get(owner);if(s!=null&&s.flightIdentity==identity&&s.projectile==null)cancel(owner);}
    public static boolean impact(GuardianSkillProjectileEntity projectile,net.minecraft.world.entity.Entity direct,Vec3 point,NativeSuperGameplay.Profile profile){
        if(!(projectile.getOwner() instanceof ServerPlayer owner))return false;
        var s=SESSIONS.get(owner);if(s==null||!belongs(s)||s.projectile!=projectile||s.flightIdentity!=projectile.castIdentity())return false;
        // Consume before teleport/damage callbacks; one real carrier has one arrival.
        s.projectile=null;s.flightIdentity=0;s.recastAfter=s.level.getGameTime()+config().arrivalLockTicks();
        Vec3 destination=destination(s,projectile,direct,point);
        if(destination!=null){
            var placement=NativeStormsEdgeArrival.adjust(owner,destination);destination=placement.feet();
            NativeBladeRootMotionServer.stop(owner,projectile.castIdentity(),"storm_arrival");
            GuardianMobility.cancel(owner);
            owner.connection.teleport(destination.x,destination.y,destination.z,owner.getYRot(),owner.getXRot());
            owner.setDeltaMovement(Vec3.ZERO);owner.fallDistance=0;owner.hurtMarked=true;
            owner.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(owner));
            NativeStormsEdgeArrival.start(owner,s.identity,projectile.castIdentity(),placement);
            Vec3 center=owner.getBoundingBox().getCenter();
            // The arrival's actual position owns both radius and line of sight.
            double diameter=2d*profile.radius();
            for(var target:s.level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,diameter,diameter,diameter),t->MeleeCombat.enemy(owner,t)))
                if(target.getBoundingBox().distanceToSqr(center)<=profile.radius()*profile.radius()
                        &&MeleeCombat.visible(owner,center,target.getBoundingBox().getCenter()))
                    SkillElementCombat.hurt(owner,target,ArmorStat.SUPER,GuardianElement.ARC,profile.damage(),projectile);
        }
        if(s.used>=config().maximumThrows())closeBudget(owner);else send(owner);
        return true;
    }
    private static Vec3 destination(Session s,GuardianSkillProjectileEntity projectile,net.minecraft.world.entity.Entity direct,Vec3 point){
        var owner=s.owner;Vec3 normal=direct instanceof LivingEntity?projectile.launchDirection().reverse():projectile.surfaceNormal();
        if(normal.lengthSqr()<1e-8)normal=projectile.launchDirection().reverse();
        normal=normal.normalize();double half=owner.getBbWidth()/2.0;
        Vec3 feet=point.add(normal.scale(half+.12)).add(0,normal.y>.5?0:normal.y<-.5?-owner.getBbHeight():-owner.getBbHeight()/2.0,0);
        Vec3 back=projectile.launchDirection().reverse();
        for(double distance:BACK_OFFSETS)for(double lift:LIFT_OFFSETS){
            Vec3 candidate=feet.add(back.scale(distance)).add(0,lift,0);AABB box=owner.getBoundingBox().move(candidate.subtract(owner.position()));
            boolean loaded=true;
            for(int x=BlockPos.containing(box.minX,0,0).getX()>>4;x<=BlockPos.containing(box.maxX,0,0).getX()>>4;x++)
                for(int z=BlockPos.containing(0,0,box.minZ).getZ()>>4;z<=BlockPos.containing(0,0,box.maxZ).getZ()>>4;z++)if(!s.level.hasChunk(x,z))loaded=false;
            if(!loaded||!s.level.getWorldBorder().isWithinBounds(box))continue;
            // A real low-leg contact can put the centered player's feet below
            // its floor. Lift only onto intersected support at/below contact;
            // the unchanged full-box checks still reject walls and low roofs.
            double support=box.minY;
            for(var shape:s.level.getBlockCollisions(owner,box))if(!shape.isEmpty()){
                double top=shape.bounds().maxY;if(top<=point.y+.06)support=Math.max(support,top);
            }
            double rise=support-box.minY;
            if(rise>0&&rise<=owner.getBbHeight()/2.0+.35){candidate=candidate.add(0,rise,0);box=owner.getBoundingBox().move(candidate.subtract(owner.position()));}
            if(box.minY<s.level.getMinBuildHeight()||box.maxY>s.level.getMaxBuildHeight()||!s.level.getWorldBorder().isWithinBounds(box))continue;
            if(!s.level.noCollision(owner,box))continue;
            Vec3 exposed=point.add(normal.scale(.06));
            if(!MeleeCombat.visible(owner,exposed,box.getCenter()))continue;
            return candidate;
        }
        return null;
    }
    public static void cancelPending(ServerPlayer owner,long identity){var s=SESSIONS.get(owner);if(s!=null&&s.pending!=null&&s.pending.instance()==identity)cancel(owner);}
    public static void cancel(ServerPlayer owner){NativeStormsEdgeArrival.cancel(owner);closeBudget(owner);}
    private static void closeBudget(ServerPlayer owner){var s=SESSIONS.remove(owner);if(s==null)return;
        if(s.projectile!=null)s.projectile.discard();
        NetworkHandler.sendToClientPlayer(new StormsEdgeStatePacket(owner.getId(),s.identity,Math.max(0,s.level.getGameTime()),0,0,false),owner);
        if(s.pending!=null&&GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW)==s.pending)NativeMeleeAnimations.cancel(owner);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var s:List.copyOf(SESSIONS.values())){
            if(!belongs(s)||s.projectile!=null&&s.projectile.isRemoved()
                    ||s.pending!=null&&GuardianActionAuthority.tracking(s.owner,GuardianActionAuthority.Channel.HUNTER_THROW)!=s.pending){cancel(s.owner);continue;}
            if(s.lastReady!=canRepeat(s))send(s.owner);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){SESSIONS.clear();}
    private NativeStormsEdge(){}
}
