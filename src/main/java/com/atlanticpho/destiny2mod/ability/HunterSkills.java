package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.*;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Hunter-only simulation. Animation packets are cosmetic; collision and damage stay on the server. */
@EventBusSubscriber(modid="destiny2mod")
public final class HunterSkills {
    private static final class State {
        final ServerPlayer owner;final net.minecraft.server.level.ServerLevel level;
        
        HunterActionTimeline blink,throwing;
        GuardianActionPacket blinkPacket,throwPacket;
        GuardianActionAuthority.Channel blinkChannel=GuardianActionAuthority.Channel.HUNTER_BLINK;
        Vec3 blinkDirection;
        final List<Bolt> bolts=new ArrayList<>();
        State(ServerPlayer p){owner=p;level=p.serverLevel();}
    }
    private static final class Bolt {
        Vec3 pos,velocity;final boolean seed;int age,bounces;
        PulseGrenadeEntity model;
        Bolt(Vec3 p,Vec3 v,boolean seed){pos=p;velocity=v;this.seed=seed;}
    }
    private static final Map<UUID,State> STATES=new HashMap<>();
    private static boolean eligible(ServerPlayer p){return ArcClassAbilities.kind(p)==GuardianClass.HUNTER&&ArcClassAbilities.eligible(p);}
    private static State state(ServerPlayer p){
        var s=STATES.get(p.getUUID());
        if(s!=null&&(s.owner!=p||s.level!=p.serverLevel())){cancel(s.owner);s=null;}
        if(s==null){s=new State(p);STATES.put(p.getUUID(),s);}return s;
    }
    public static boolean blink(ServerPlayer p){return blink(p,null);}
    static boolean blink(ServerPlayer p,GuardianActionPacket superPhase){
        if(!GuardianPlayerInstances.claim(p))return false;
        if(!eligible(p)||!GuardianMovementEvents.canAirJump(p))return false;
        var s=state(p);long now=p.level().getGameTime();if(now<p.getPersistentData().getLong("d2_arc_blink_ready")||s.blink!=null)return false;
        var velocity=p.getDeltaMovement();
        // Momentum sets travel; standing almost still falls back to look direction.
        s.blinkDirection=velocity.lengthSqr()>.025?velocity.normalize():p.getLookAngle().normalize();
        s.blink=new HunterActionTimeline(now,HunterActionRules.BLINK_TICKS,HunterActionRules.BLINK_RELEASE);p.getPersistentData().putLong("d2_arc_blink_ready",now+HunterActionRules.BLINK_COOLDOWN);
        s.blinkChannel=superPhase==null?GuardianActionAuthority.Channel.HUNTER_BLINK:GuardianActionAuthority.Channel.CLASS;
        // Shared Blink action: dx=1 identifies Hunter ownership to observers
        // without relying on local-only class attachments. It is an MC tag.
        s.blinkPacket=superPhase==null?GuardianActionAuthority.begin(p,s.blinkChannel,HUNTER_BLINK,now,HunterActionRules.BLINK_TICKS,1,0)
            :GuardianActionAuthority.phase(p,s.blinkChannel,superPhase,HUNTER_BLINK,now,HunterActionRules.BLINK_TICKS,1,0);
        GuardianActionAuthority.send(p,s.blinkPacket);
        NativeArcAbilityEvents.oneShot(p,s.blinkPacket.instance(),95544329L);
        // Air mobility does not hold ARC_BUSY, so another skill can still be cast in the air.
        return true;
    }
    public static void skip(ServerPlayer p){
        if(!GuardianPlayerInstances.claim(p))return;
        if(!eligible(p)||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0
            ||p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0)return;
        var s=state(p);if(s.throwing!=null)return;
        GuardianSlideEvents.cancelForAbility(p);
        long now=p.level().getGameTime();s.throwing=new HunterActionTimeline(now,HunterActionRules.SKIP_TICKS,HunterActionRules.SKIP_RELEASE);p.setData(ModAttachmentTypes.ARC_BUSY.get(),HunterActionRules.SKIP_TICKS);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),ArcLoadout.Grenade.SKIP.cooldown);
        com.atlanticpho.destiny2mod.perk.SharedPerkEffects.grenadeUsed(p);
        s.throwPacket=GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.HUNTER_THROW,NativeGrenadeAnimations.action(p),now,NativeGrenadeAnimations.THROW_POSE_TICKS,0,0);
        GuardianActionAuthority.send(p,s.throwPacket);
        NativeArcAbilityEvents.oneShot(p,s.throwPacket.instance(),NativeGrenadeAnimations.inventory(ArcLoadout.Grenade.SKIP));
        GuardianAbilities.sync(p);
    }
    private static void teleport(ServerPlayer p,State s){
        GuardianMobility.teleportBlink(p,s.blinkDirection,95544329L,s.blinkPacket.instance(),GuardianElement.ARC);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!GuardianPlayerInstances.claim(p))return;var s=STATES.get(p.getUUID());if(s==null)return;
        if(s.owner!=p||s.level!=p.serverLevel()){cancel(s.owner);return;}
        if(!eligible(p)){cancel(p);return;}
        long now=p.level().getGameTime();
        if(s.blink!=null){var step=s.blink.advance(now);
            if(step.release())teleport(p,s);
            if(step.ended())s.blink=null;
        }
        if(s.throwing!=null){var step=s.throwing.advance(now);
            if(step.release()){
                var seed=new Bolt(p.getEyePosition(),p.getLookAngle().scale(.85).add(0,.12,0),true);
                if(attachCarrier(p,seed,s.throwPacket.instance()))s.bolts.add(seed);
            }
            p.setData(ModAttachmentTypes.ARC_BUSY.get(),step.remaining());
            if(step.ended()){s.throwing=null;ArcAbilities.sync(p);}
        }
        // Split children join the tail now and start flying on the next tick.
        for(int i=0,remaining=s.bolts.size();remaining>0;remaining--){
            var b=s.bolts.get(i);
            if(!b.model.isRemoved()&&advance(p,b,s.bolts)){
                b.model.setPos(b.pos);
                b.model.setDeltaMovement(b.velocity);
                i++;
            }else{
                b.model.discard();
                s.bolts.remove(i);
            }
        }
        if(s.blink==null&&s.throwing==null&&s.bolts.isEmpty())STATES.remove(p.getUUID(),s);
    }
    private static boolean attachCarrier(ServerPlayer player,Bolt bolt,long paid){
        var carrier=new PulseGrenadeEntity(com.atlanticpho.destiny2mod.registry.ModRegistry.PULSE_GRENADE.get(),player.level());
        carrier.setGrenade(ArcLoadout.Grenade.SKIP,player,paid);
        if(!bolt.seed)carrier.setDerivedProjectile();
        carrier.setPos(bolt.pos);carrier.setDeltaMovement(bolt.velocity);
        if(!player.level().addFreshEntity(carrier))return false;
        bolt.model=carrier;return true;
    }
    private static boolean advance(ServerPlayer p,Bolt b,List<Bolt> bolts){
        if(!p.serverLevel().hasChunkAt(BlockPos.containing(b.pos)))return false;
        if(++b.age>HunterActionRules.SKIP_LIFETIME){
            if(!b.seed)endSeeker(p,b,b.pos);
            return false;
        }
        if(!b.seed){
            LivingEntity target=null;double nearest=8*8;
            for(var candidate:p.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(b.pos,16,16,16),x->MeleeCombat.enemy(p,x))){
                double d=candidate.position().distanceToSqr(b.pos);
                if(d<nearest&&MeleeCombat.visible(p,b.pos,candidate.getBoundingBox().getCenter())){target=candidate;nearest=d;}
            }
            b.model.guidanceTarget(target);
            if(target!=null){var desired=target.getBoundingBox().getCenter().subtract(b.pos).multiply(1,0,1).normalize().scale(.32);
                b.velocity=new Vec3(b.velocity.x*.74+desired.x*.26,b.velocity.y,b.velocity.z*.74+desired.z*.26);}
        }
        Vec3 next=b.pos.add(b.velocity);var block=p.level().clip(new ClipContext(b.pos,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        Vec3 stop=block.getType()==HitResult.Type.MISS?next:block.getLocation();var barrier=BarricadeEntity.trace(p.level(),b.pos,stop);
        if(barrier!=null)stop=barrier.getLocation();
        if(!b.seed){
            LivingEntity first=null;Vec3 firstPoint=null;double nearest=Double.MAX_VALUE;
            for(var victim:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(b.pos,stop).inflate(.22),x->MeleeCombat.enemy(p,x))){
                var box=victim.getBoundingBox().inflate(.15);var hit=box.contains(b.pos)?Optional.of(b.pos):box.clip(b.pos,stop);
                if(hit.isPresent()&&hit.get().distanceToSqr(b.pos)<nearest&&MeleeCombat.visible(p,b.pos,hit.get())){first=victim;firstPoint=hit.get();nearest=firstPoint.distanceToSqr(b.pos);}
            }
            if(first!=null){
                // Each child is a distinct hit; vanilla hurt cooldown must not swallow the other four.
                int immunity=first.invulnerableTime;first.invulnerableTime=0;
                try{ArmorEffects.hurt(p,first,ArmorStat.GRENADE,4,p.damageSources().indirectMagic(p,p));}
                finally{first.invulnerableTime=Math.max(immunity,first.invulnerableTime);}
                endSeeker(p,b,firstPoint);return false;
            }
        }
        if(block.getType()!=HitResult.Type.MISS||barrier!=null){
            Vec3 normal=barrier!=null?b.velocity.normalize().reverse():Vec3.atLowerCornerOf(block.getDirection().getNormal());
            b.pos=stop.add(normal.scale(.07));
            if(b.seed){
                ArcGrenadeContactPacket.send(p,b.model.inventoryHash(),b.model.paidCast(),stop,normal);
                for(int i=0;i<HunterActionRules.SKIP_COUNT;i++){
                    double angle=i*Math.PI*2/HunterActionRules.SKIP_COUNT;
                    Vec3 velocity=new Vec3(Math.cos(angle)*.22,.24+(i%3)*.025,Math.sin(angle)*.22).add(normal.scale(.12));
                    var child=new Bolt(b.pos,velocity,false);
                    if(attachCarrier(p,child,b.model.paidCast()))bolts.add(child);
                }
                return false;
            }
            if(++b.bounces>10){endSeeker(p,b,b.pos);return false;}
            b.velocity=b.velocity.subtract(normal.scale(2*b.velocity.dot(normal))).scale(.8);
            if(normal.y>.5)b.velocity=new Vec3(b.velocity.x,.22,b.velocity.z);
        }else b.pos=next;
        b.velocity=b.velocity.add(0,b.seed?-.035:-.028,0);
        // Server positions define every hop. The short effect lifetime forms a trailing arc.
        return true;
    }
    private static void endSeeker(ServerPlayer owner,Bolt bolt,Vec3 point){
        ArcGrenadeContactPacket.childEnded(owner,bolt.model.inventoryHash(),bolt.model.paidCast(),bolt.model.getUUID(),point,bolt.velocity);
    }

    public static void cancel(ServerPlayer p){var s=STATES.get(p.getUUID());if(s==null||s.owner!=p||!STATES.remove(p.getUUID(),s))return;
        for(var bolt:s.bolts)if(bolt.model!=null)bolt.model.discard();
        if(s.blink!=null){s.blink.cancel();GuardianActionAuthority.stop(p,s.blinkChannel,s.blinkPacket);}
        if(s.throwing!=null){s.throwing.cancel();p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
            GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.HUNTER_THROW);}
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)cancel(p);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){STATES.clear();}
    private HunterSkills(){}
}
