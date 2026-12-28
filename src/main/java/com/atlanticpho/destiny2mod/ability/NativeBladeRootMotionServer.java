package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** MC_adapter for the paid141 actor's original Z trajectory. Horizontal input
 * and packet validation remain vanilla. No teleport or gravity flag is used. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBladeRootMotionServer {
    private static final class State {
        final ServerLevel level;final GuardianActionPacket action;final NativeBladeRootMotion.Cursor cursor;
        double suspendedY,beforeY,afterY,applied,travelY;boolean collision,active=true,inTravel,travelMoved;String end="none";
        State(ServerPlayer owner,GuardianActionPacket action,Vec3 anchor){level=owner.serverLevel();this.action=action;
            cursor=new NativeBladeRootMotion.Cursor(action.instance(),action.start(),anchor.y,action.action());suspendedY=owner.getDeltaMovement().y;}
    }
    private static final WeakIdentityMap<ServerPlayer,State> STATES=new WeakIdentityMap<>();
    /** Only NativeBladeBarrageEvents' real payment calls this with the exact
     * same captured anchor subsequently published in its CAST packet. */
    public static void started(ServerPlayer owner,GuardianActionPacket action,Vec3 anchor){
        if(action==null||action.action()!=NativeBladeRootMotion.ACTION||action.duration()!=NativeBladeRootMotion.DURATION
            ||action.start()!=owner.level().getGameTime()||GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW)!=action)return;
        var old=STATES.get(owner);if(old!=null&&old.action.instance()==action.instance())return;
        stop(owner,"replaced");STATES.put(owner,new State(owner,action,anchor));
    }
    static void startLift(ServerPlayer owner,GuardianActionPacket action){
        if(action.duration()!=NativeCastTranslations.verticalTrack(action.action()).duration
            ||GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW)!=action)return;
        stop(owner,"replaced");
        var anchor=owner.position();
        STATES.put(owner,new State(owner,action,anchor));
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(
            new com.atlanticpho.destiny2mod.network.CastLiftPacket(owner.getId(),action.instance(),action.start(),anchor.y),owner);
    }
    private static boolean eligible(ServerPlayer p,State s){
        var selected=s.action.action()==com.atlanticpho.destiny2mod.network.GuardianActionPacket.NATIVE_SHIVER_STRIKE?NativeMeleeAnimations.selected(p):NativeSuperAnimations.selected(p);
        return p.serverLevel()==s.level&&GuardianPlayerInstances.canPublish(p)&&p.isAlive()&&!p.isRemoved()&&!p.hasDisconnected()
            &&!p.isPassenger()&&!p.isSleeping()&&!p.isSpectator()&&!p.getAbilities().flying&&!p.isFallFlying()
            &&!p.isInWaterOrBubble()&&!p.isInLava()&&!p.onClimbable()&&p.containerMenu==p.inventoryMenu
            &&!SourcePerkBridge.suppressed(p)&&selected!=null&&selected.action()==s.action.action();
    }
    private static boolean owns(ServerPlayer p,State s){
        return s!=null&&s.active&&eligible(p,s)&&p.level().getGameTime()>=s.action.start()
            &&p.level().getGameTime()<s.action.start()+s.action.duration()
            &&GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW)==s.action&&!newerAccepted(p,s);
    }
    private static boolean newerAccepted(ServerPlayer p,State s){
        long now=p.level().getGameTime(),cast=GuardianActionIdentity.cast(s.action.instance());
        for(var channel:GuardianActionAuthority.Channel.values()){
            var packet=GuardianActionAuthority.tracking(p,channel);
            if(packet!=null&&GuardianActionIdentity.cast(packet.instance())>cast&&now>=packet.start()&&now<packet.start()+packet.duration())return true;
        }
        return false;
    }
    /** Called by the actual packet reader AFTER invalid-value validation.
     * Only Y is authoritative; X/Z and look still pass through vanilla. */
    public static boolean ownsPacketY(ServerPlayer p){return owns(p,STATES.get(p));}
    /** The server also runs the ordinary LivingEntity travel step. Suspend
     * only that step's vertical displacement; Post consumes the source delta
     * once. Leaving vanilla Y enabled subtracts gravity from every root step. */
    public static void beginTravel(ServerPlayer p){
        var s=STATES.get(p);if(!owns(p,s))return;
        s.inTravel=true;s.travelMoved=false;s.travelY=p.getDeltaMovement().y;
    }
    public static Vec3 movement(ServerPlayer p,Vec3 original){
        var s=STATES.get(p);if(s==null||!s.inTravel||!owns(p,s))return original;
        s.travelMoved=true;return new Vec3(original.x,0,original.z);
    }
    public static void endTravel(ServerPlayer p){
        var s=STATES.get(p);if(s==null||!s.inTravel)return;s.inTravel=false;
        if(!owns(p,s))return;
        if(!s.travelMoved){stop(p,"standard_server_move_not_consumed");return;}
        var v=p.getDeltaMovement();p.setDeltaMovement(v.x,s.travelY,v.z);
    }
    /** Vanilla's horizontal-only packet move can clear onGround. Read actual
     * contact instead of accepting an old client's grounded bit. */
    public static boolean packetGrounded(ServerPlayer p){return !p.level().noCollision(p,p.getBoundingBox().move(0,-1e-4,0));}
    public static void stop(ServerPlayer p,long identity,String reason){var s=STATES.get(p);if(s!=null&&s.action.instance()==identity)stop(p,reason);}
    public static void stop(ServerPlayer p,String reason){
        var s=STATES.get(p);if(s==null||!s.active)return;s.active=false;s.end=reason;
        // Each completed step already restored the suspended momentum. A new
        // accepted jump/impulse may have since written Y; exit must preserve it.
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;var s=STATES.get(p);if(s==null||!s.active)return;
        if(!owns(p,s)){stop(p,"owner_action_or_natural_END");return;}
        var step=s.cursor.consume(p.tickCount,p.level().getGameTime()-s.action.start(),p.getY());if(step==null)return;
        // Incoming vertical momentum remains suspended for this source-owned
        // interval and resumes on exit. Horizontal velocity is never replaced.
        s.beforeY=p.getY();if(step.wantedDy()!=0)p.move(MoverType.SELF,new Vec3(0,step.wantedDy(),0));s.afterY=p.getY();
        if(step.wantedDy()==0&&packetGrounded(p)){p.setOnGround(true);p.verticalCollisionBelow=true;}
        s.applied=s.afterY-s.beforeY;s.collision=Math.abs(s.applied-step.wantedDy())>1e-7;
        if(s.collision)s.suspendedY=0;
        var velocity=p.getDeltaMovement();p.setDeltaMovement(velocity.x,s.suspendedY,velocity.z);p.fallDistance=0;
        p.connection.resetPosition();
    }
    @SubscribeEvent public static void death(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p)stop(p,"death");}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){stop(p,"logout");STATES.remove(p);}}
    @SubscribeEvent public static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p){stop(p,"dimension");STATES.remove(p);}}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e){STATES.clear();}
    private NativeBladeRootMotionServer(){}
}
