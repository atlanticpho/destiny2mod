package com.atlanticpho.destiny2mod.ability;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.*;
import java.util.*;
import net.neoforged.bus.api.SubscribeEvent;

@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public final class ArcMobility {
    private static final class State {
        final ServerPlayer owner;final net.minecraft.server.level.ServerLevel level;
        State(ServerPlayer p){owner=p;level=p.serverLevel();}
        boolean belongsTo(ServerPlayer p){return owner==p&&level==p.serverLevel();}
        int action,phase;Vec3 direction,origin,diveVelocity;boolean launchedFromGround;
        long actionStart;
        GuardianActionPacket actionPacket;
    }
    private static final Map<UUID,State> states=new HashMap<>();
    private static boolean available(ServerPlayer p){return ArcAbilities.eligible(p)&&!com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.isSliding(p)&&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0&&p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0&&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0;}
    private static void velocity(ServerPlayer p,Vec3 v){p.setDeltaMovement(v);p.hurtMarked=true;p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));}
    private static void action(ServerPlayer p,State s,int action){s.action=action;s.phase=0;s.actionStart=p.level().getGameTime();p.setData(ModAttachmentTypes.ARC_BUSY.get(),ArcMobilityRules.duration(action));
        int presentationTicks=action==22?NativeSequenceAnimations.thrusterAction(p.getYRot(),(float)s.direction.x,(float)s.direction.z).duration()
                :ArcMobilityRules.presentationTicks(action);
        s.actionPacket=s.actionPacket==null?GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.MOBILITY,action,s.actionStart,presentationTicks,(float)s.direction.x,(float)s.direction.z,action==22?p.getYRot():Float.NaN)
            :GuardianActionAuthority.phase(p,GuardianActionAuthority.Channel.MOBILITY,s.actionPacket,action,s.actionStart,presentationTicks,(float)s.direction.x,(float)s.direction.z);
        GuardianActionAuthority.send(p,s.actionPacket);}
    /** Replay the accepted action identity, regardless of where tracking falls in the player tick. */
    public static GuardianActionPacket trackingAction(ServerPlayer p){var s=states.get(p.getUUID());return GuardianPlayerInstances.canPublish(p)&&s!=null&&s.belongsTo(p)?s.actionPacket:null;}
    public static void thrust(ServerPlayer p,int forward,int strafe){
        if(!GuardianPlayerInstances.claim(p))return;
        if(!ArcMobilityRules.validInput(forward,strafe)||!available(p)||!p.onGround()||!p.getData(ModAttachmentTypes.THRUSTER.get())||p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())!=0)return;
        if(!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.canUseSelected(p,1))return;
        var d=ArcMobilityRules.direction(p.getYRot(),forward,strafe);var direction=new Vec3(d[0],0,d[1]);
        if(!p.level().noCollision(p,p.getBoundingBox().move(direction.scale(.1))))return;
        var s=new State(p);s.direction=direction;s.origin=p.position();states.put(p.getUUID(),s);
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),ArcMobilityRules.THRUST_COOLDOWN);com.atlanticpho.destiny2mod.armor.ArmorEffects.classCast(p);p.setSprinting(false);action(p,s,22);
        NativeArcAbilityEvents.oneShot(p,s.actionPacket.instance(),489583098L);
        GuardianAbilities.sync(p);
    }
    public static void slam(ServerPlayer p){
        if(!GuardianPlayerInstances.claim(p))return;
        if(!available(p)||ArcLoadout.melee(p)!=ArcLoadout.Melee.BALLISTIC||p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())!=0)return;
        if(!ArcAbilities.ballisticReady(p)){
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("弹道猛击：冲刺后或在空中使用"),true);return;
        }
        // MC adapter: a sprint on the ground starts the short takeoff here.
        // A blocked ascent must not consume the ability.
        boolean grounded=p.onGround();
        if(grounded&&!p.level().noCollision(p,p.getBoundingBox().expandTowards(0,1.25,0)))return;
        // The accepted slam owns the dive. Clearing only ROCKET_LIFT_TICKS
        // leaves GuardianMobility's independent Flight able to overwrite it.
        GuardianMobility.cancel(p);
        var s=new State(p);var look=p.getLookAngle();s.direction=new Vec3(look.x,Math.min(-.55,look.y),look.z).normalize();s.origin=p.position();states.put(p.getUUID(),s);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),ArcAbilityRules.MELEE_COOLDOWN);p.setData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get(),0);
        com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityUsed(p,"melee");
        s.launchedFromGround=grounded;
        if(grounded){
            p.setOnGround(false);
            velocity(p,new Vec3(s.direction.x*.4,.42,s.direction.z*.4));
        }
        p.setSprinting(false);action(p,s,20);
        NativeArcAbilityEvents.start(p,s.actionPacket.instance(),2708585276L);
        ArcAbilities.sync(p);
    }
    public static void cancel(ServerPlayer p){
        var state=states.get(p.getUUID());
        if(state==null||state.owner!=p||!states.remove(p.getUUID(),state))return;
        if(state.action==20)NativeArcAbilityEvents.stop(p,state.actionPacket.instance());
        if(state.phase<ArcMobilityRules.duration(state.action))p.setData(ModAttachmentTypes.ARC_BUSY.get(),0);
        GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.MOBILITY);
        GuardianAbilities.sync(p);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!GuardianPlayerInstances.claim(p))return;var s=states.get(p.getUUID());if(s==null)return;
        if(!s.belongsTo(p)){cancel(s.owner);return;}
        if(!ArcAbilities.eligible(p)||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0){cancel(p);return;}
        int movementTicks=ArcMobilityRules.duration(s.action);
        if(s.phase<movementTicks)p.setSprinting(false);
        if(s.action==22&&s.phase<movementTicks){
            double speed=ArcMobilityRules.thrustSpeed(s.phase);
            if(p.horizontalCollision&&s.phase>0)speed=0;
            velocity(p,new Vec3(s.direction.x*speed,Math.min(0,p.getDeltaMovement().y),s.direction.z*speed));
        }else if(s.action==20){
            p.fallDistance=0;
            if(s.phase>=ArcMobilityRules.WINDUP){
                if(p.onGround()){
                    // Low airborne casts can touch down during the windup.
                    if(s.diveVelocity==null){
                        if(s.launchedFromGround&&p.position().distanceToSqr(s.origin)<1.0e-6){cancel(p);return;}
                        s.diveVelocity=s.direction;
                    }
                    velocity(p,Vec3.ZERO);
                    var center=p.position().add(0,.12,0);
                    boolean presentImpact=!com.atlanticpho.destiny2mod.combat.SourcePerkBridge.suppressed(p)
                            &&!NativeSuperGameplay.tethered(p);
                    ballisticBlast(p,center,s.actionPacket.instance(),presentImpact);
                    // The original world actor opens groups 0 and 1 only at an unsuppressed, untethered impact.
                    if(presentImpact)
                        ArcGrenadeContactPacket.send(p,2708585276L,s.actionPacket.instance(),p.getBoundingBox().getCenter(),s.diveVelocity);
                    NativeArcAbilityEvents.end(p,s.actionPacket.instance());
                    action(p,s,21);ArcAbilities.sync(p);return;
                }
                var horizontal=p.position().subtract(s.origin).multiply(1,0,1).length();
                double horizontalSpeed=Math.hypot(s.direction.x,s.direction.z)*1.15;
                double scale=horizontalSpeed<1e-8?0:Math.clamp((ArcMobilityRules.SLAM_RANGE-horizontal)/horizontalSpeed,0,1);
                s.diveVelocity=new Vec3(s.direction.x*1.15*scale,Math.min(-.65,s.direction.y*1.4),s.direction.z*1.15*scale);
                velocity(p,s.diveVelocity);
            }else velocity(p,p.getDeltaMovement().multiply(.65,1,.65));
        }
        s.phase++;
        if(s.phase<=movementTicks)p.setData(ModAttachmentTypes.ARC_BUSY.get(),movementTicks-s.phase);
        if(s.phase>=s.actionPacket.duration())cancel(p);
    }
    private static void ballisticBlast(ServerPlayer p,Vec3 center,long cast,boolean presentImpact){
        int hits=0;
        for(var target:p.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,net.minecraft.world.phys.AABB.ofSize(center,8,8,8),e->MeleeCombat.enemy(p,e))){
            var targetCenter=target.getBoundingBox().getCenter();
            if(targetCenter.distanceTo(center)>4||!MeleeCombat.visible(p,center,targetCenter))continue;
            if(!com.atlanticpho.destiny2mod.armor.ArmorEffects.hurt(p,target,com.atlanticpho.destiny2mod.armor.ArmorStat.MELEE,24,p.damageSources().playerAttack(p)))continue;
            hits++;
            if(presentImpact)ArcGrenadeContactPacket.selectedRecipient(p,2708585276L,cast,target,center,-1);
        }
        if(hits>0){
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),Math.min(FistsRules.CHARGE,
                p.getData(ModAttachmentTypes.SUPER_CHARGE.get())+com.atlanticpho.destiny2mod.armor.ArmorEffects.superGain(p,Math.min(hits,3)*60)));
            com.atlanticpho.destiny2mod.combat.SourcePerkBridge.addBoltCharge(p,hits);
            FistsAbilities.sync(p);
        }
    }
    @SubscribeEvent public static void fall(net.neoforged.neoforge.event.entity.living.LivingFallEvent e){if(e.getEntity() instanceof ServerPlayer p){var s=states.get(p.getUUID());if(s!=null&&s.belongsTo(p)&&s.action==20)e.setDamageMultiplier(0);}}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){states.clear();}
    private ArcMobility(){}
}
