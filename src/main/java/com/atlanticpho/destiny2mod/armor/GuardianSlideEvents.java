package com.atlanticpho.destiny2mod.armor;

import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.ability.GuardianActionAuthority;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid="destiny2mod")
public final class GuardianSlideEvents {
    public static boolean isSliding(Player p){return p.getData(ModAttachmentTypes.SLIDE_STATE.get()).active;}
    public static boolean eligible(Player p){return p.isAlive()&&!p.isSpectator()&&!p.getAbilities().flying
        &&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&p.onGround()&&!p.isInWaterOrBubble()&&!p.isInLava()
        &&!p.onClimbable()&&!p.isPassenger()&&!p.isFallFlying()&&!p.isSleeping();}
    public static void request(ServerPlayer p,int action) {
        if(!GuardianActionAuthority.mayPublish(p))return;
        var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());long now=p.level().getGameTime();
        if(action==0||action==2){
            if(!s.active)return;
            stop(p);
            if(action==2&&eligible(p)&&p.level().noCollision(p,p.getDimensions(Pose.STANDING).makeBoundingBox(p.position()))) {
                p.jumpFromGround();p.connection.send(new ClientboundSetEntityMotionPacket(p));
            }
            return;
        }
        if(action!=1||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0)return;
        if(p.isSprinting())s.lastSprint=now;
        double speed=Math.max(s.observedSpeed,p.getDeltaMovement().horizontalDistance());
        if(!SlideRules.mayStart(now,s.lastStart,s.lastSprint,speed,eligible(p)&&p.getForcedPose()==null,s.active))return;
        double yaw=Math.toRadians(p.getYRot());s.dx=-Math.sin(yaw);s.dz=Math.cos(yaw);
        com.atlanticpho.destiny2mod.ability.ArcAbilities.slideStarted(p);
        s.start=now;s.lastStart=now;s.active=true;p.setSprinting(false);
        forcePose(p);applyVelocity(p,0);
        GuardianActionAuthority.send(p,GuardianActionAuthority.begin(p,GuardianActionAuthority.Channel.SLIDE,GuardianActionPacket.SLIDE,s.start,SlideRules.DURATION,(float)s.dx,(float)s.dz));
    }
    public static void forcePose(Player p){p.setForcedPose(Pose.SWIMMING);p.setPose(Pose.SWIMMING);}
    private static GuardianActionPacket packet(ServerPlayer p){return GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.SLIDE);}
    private static void applyVelocity(ServerPlayer p,int elapsed){
        var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());double speed=SlideRules.speed(elapsed)*com.atlanticpho.destiny2mod.ability.StasisPassives.slide(p);
        // The accepted action drives the same fixed-tick curve on both sides. Vanilla
        // motion packets carry no slide id: an in-flight packet can reaccelerate an
        // already released slide and fight sprint/step movement. Do not echo this curve.
        p.setDeltaMovement(s.dx*speed,Math.min(p.getDeltaMovement().y,0),s.dz*speed);
    }
    private static void stop(ServerPlayer p){
        var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());if(!s.active)return;
        s.active=false;if(p.getForcedPose()==Pose.SWIMMING)p.setForcedPose(null);
        GuardianActionAuthority.stop(p,GuardianActionAuthority.Channel.SLIDE,GuardianActionPacket.STOP_SLIDE);
    }
    public static void cancelForAbility(ServerPlayer p){
        if(!p.getData(ModAttachmentTypes.SLIDE_STATE.get()).active)return;
        stop(p);
        if(p.level().noCollision(p,p.getDimensions(Pose.STANDING).makeBoundingBox(p.position())))p.setPose(Pose.STANDING);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void pre(PlayerTickEvent.Pre e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());long now=p.level().getGameTime();
        if(!s.active)return;
        int elapsed=(int)(now-s.start);
        if(elapsed<0||elapsed>=SlideRules.DURATION||!eligible(p)||(elapsed>1&&p.horizontalCollision)){stop(p);return;}
        forcePose(p);applyVelocity(p,elapsed);
    }
    @SubscribeEvent public static void post(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var s=p.getData(ModAttachmentTypes.SLIDE_STATE.get());long now=p.level().getGameTime();
        if(s.observed)s.observedSpeed=Math.min(1,Math.hypot(p.getX()-s.lastX,p.getZ()-s.lastZ));
        s.lastX=p.getX();s.lastZ=p.getZ();s.observed=true;
        if(p.isSprinting()&&!s.active)s.lastSprint=now;
    }
    @SubscribeEvent public static void track(PlayerEvent.StartTracking e){
        if(e.getEntity() instanceof ServerPlayer observer&&e.getTarget() instanceof ServerPlayer p&&isSliding(p)){var packet=packet(p);if(packet!=null)NetworkHandler.sendToClientPlayer(packet,observer);}
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p&&e.getTo()==p.serverLevel().dimension()){stop(p);p.removeData(ModAttachmentTypes.SLIDE_STATE.get());}}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)stop(p);}
}
