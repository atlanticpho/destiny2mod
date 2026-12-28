package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.NativeSolarSuperMovement;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianSolarSuperMotionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;

/** Local prediction consumes the server's actual captured targets. It neither
 * pays for a super nor guesses targets from a second client-side capture. */
public final class NativeSolarSuperMovementClient {
    private static ClientLevel world;private static LocalPlayer owner;
    private static GuardianSolarSuperMotionPacket packet;
    private static NativeSolarSuperMovement.Command command;
    private static long latestCast,retiredCast,lastTick=-1;
    private static boolean initialized;
    private static void sync(){var mc=Minecraft.getInstance();if(world!=mc.level||owner!=mc.player){reset();world=mc.level;owner=mc.player;}}
    public static void receive(GuardianSolarSuperMotionPacket p){
        sync();if(world==null||owner==null||p.ownerId()!=owner.getId()||!p.owner().equals(owner.getUUID())
            ||!p.dimension().equals(world.dimension().location().toString()))return;
        long cast=GuardianActionIdentity.cast(p.castIdentity());
        if(!p.start()){
            retiredCast=Math.max(retiredCast,cast);
            if(packet!=null&&GuardianActionIdentity.cast(packet.castIdentity())<=cast)end();
            return;
        }
        if(cast<=latestCast||cast<=retiredCast)return;
        if(!NativeSkillClientClock.bind(p.ownerId(),p.castIdentity(),p.startedTick(),p.serverTick(),NativeSolarSuperMovementClient.class,()->packet==p))return;
        latestCast=cast;packet=p;
        command=new NativeSolarSuperMovement.Command(p.inventoryHash(),p.powered(),new NativeSolarSuperMovement.Capture(
            p.initialVelocity(),p.horizontalDirection(),p.horizontalTarget(),p.verticalTarget()));
        lastTick=-1;initialized=false;
        if(!command.active())end();
    }
    /** Existing ClientTick.Post caller, after normal local lift and vanilla
     * integration. Render frames never advance this physical command. */
    public static void tick(){
        sync();var mc=Minecraft.getInstance();if(command==null||owner==null||world==null||mc.isPaused())return;
        if(owner.onGround()&&owner.verticalCollisionBelow){end();return;}
        if(!owner.isAlive()||owner.isRemoved()||owner.isSpectator()||owner.isPassenger()||owner.getAbilities().flying
            ||owner.isFallFlying()||owner.isInWaterOrBubble()||owner.isInLava()||owner.onClimbable()||owner.isSleeping()){
            end();return;
        }
        long age=(long)Math.floor(NativeSkillClientClock.elapsedTicks(owner.getId(),packet.castIdentity(),0));
        if(age<0||age>Math.ceil(NativeSolarSuperMovement.parameters(packet.inventoryHash(),packet.powered()).duration()/NativeSolarSuperMovement.HOST_DELTA)){
            end();return;
        }
        long action=GuardianActionClient.actionInstance(owner);
        if(action!=packet.castIdentity()||GuardianActionClient.actionKind(owner)!=NativeSolarSuperMovement.action(packet.inventoryHash())){
            var roaming=NativeRoamingSuperClient.state(owner);
            boolean releasedSameCast=roaming!=null&&roaming.castId()==packet.castIdentity()&&roaming.inventoryHash()==packet.inventoryHash();
            boolean restoredOldMovement=action>0&&GuardianActionIdentity.cast(action)<GuardianActionIdentity.cast(packet.castIdentity())
                &&com.atlanticpho.destiny2mod.client.animation.GuardianGlideOverlayState.movementAction(GuardianActionClient.actionKind(owner));
            boolean naturalTail=initialized&&age>=packet.actionDuration()&&releasedSameCast&&(action==0||restoredOldMovement);
            // spend() sends this capture before the action START. Wait for its
            // real identity. Natural visual completion may restore the already
            // accepted older Flight while the source duration owns its tail.
            if(!naturalTail){
                if(action>0&&GuardianActionIdentity.cast(action)>GuardianActionIdentity.cast(packet.castIdentity()))end();
                else if(initialized)end();
                return;
            }
        }
        if(lastTick==owner.tickCount)return;
        lastTick=owner.tickCount;
        if(!initialized){
            // Only the capture tick owns the initial velocity. Late pairing must
            // preserve movement already integrated or corrected by the server.
            if(age==0)owner.setDeltaMovement(packet.initialVelocity());
            initialized=true;
        }
        if(age<=command.appliedTicks())return;
        command.skipElapsedSteps((int)age-1);
        owner.setDeltaMovement(command.step(owner.getDeltaMovement()));
        if(!command.active())end();
    }
    private static void end(){
        if(packet!=null)retiredCast=Math.max(retiredCast,GuardianActionIdentity.cast(packet.castIdentity()));
        command=null;packet=null;initialized=false;
    }
    public static void reset(){world=null;owner=null;packet=null;command=null;latestCast=retiredCast=0;lastTick=-1;initialized=false;}
    private NativeSolarSuperMovementClient(){}
}
