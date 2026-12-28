package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;

/** Local input edges and authoritative remote identity; no client damage/energy/teleports. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeRoamingSuperClient {
    private static final Map<Integer,GuardianRoamingSuperStatePacket> STATES=new HashMap<>();
    private static final Collection<GuardianRoamingSuperStatePacket> RECEIVED=Collections.unmodifiableCollection(STATES.values());
    private static net.minecraft.client.multiplayer.ClientLevel world;
    private static long primaryPress,secondaryPress,inputCast;
    private static boolean primary,secondary;private static int repeat,heartbeat;
    private static void ensureWorld(){var level=Minecraft.getInstance().level;if(world!=level){STATES.clear();resetInput();world=level;}}
    private static void resetInput(){primary=secondary=false;repeat=heartbeat=0;}
    public static void receive(GuardianRoamingSuperStatePacket p){ensureWorld();if(world==null)return;var old=STATES.get(p.entityId());
        if(old!=null&&p.serverTick()<old.serverTick())return;STATES.put(p.entityId(),p);
        if(p.remaining()>0&&(old==null||old.remaining()<=0||old.inventoryHash()!=p.inventoryHash()))
            com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets.prepareTrackedProp(p.inventoryHash());
        SuperClient.roamingViewState(old,p);
        if(p.remaining()>0 && (old==null || old.remaining()<=0 || old.castId()!=p.castId() || old.inventoryHash()!=p.inventoryHash())
                && com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions.owns(p.inventoryHash())
                && world.getEntity(p.entityId()) instanceof net.minecraft.client.player.AbstractClientPlayer player)
            com.atlanticpho.destiny2mod.client.render.NativeGoldenGunAudioClient.accepted(player);
        com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion.receive(p);}
    public static GuardianRoamingSuperStatePacket state(LivingEntity entity){ensureWorld();var s=STATES.get(entity.getId());
        if(s==null||s.inventoryHash()==0||s.remaining()<=0||!entity.isAlive()||entity.level()!=world)return null;
        if(s.inventoryHash()==com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion.INVENTORY)
            return com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion.active(entity.getId(),s.castId(),
                Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))?s:null;
        double now=world.getGameTime();
        if((s.inventoryHash()==2747500761L||s.inventoryHash()==2747500760L||s.inventoryHash()==375052468L||s.inventoryHash()==375052469L)&&NativeSkillClientClock.bound(entity.getId(),s.castId()))
            now=NativeSkillClientClock.serverTicks(entity.getId(),s.castId(),Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        return Math.max(0,now-s.serverTick())<s.remaining()?s:null;}
    static boolean ownsClock(int owner,long identity){
        var s=STATES.get(owner);
        return s!=null&&world==Minecraft.getInstance().level&&s.castId()==identity&&s.remaining()>0
            &&NativeSkillClientClock.serverTicks(owner,identity,0)-s.serverTick()<s.remaining();
    }
    public static long quakeEndStart(LivingEntity entity){
        ensureWorld();
        var state=STATES.get(entity.getId());
        if(state==null||state.action()!=com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.VoidAction.QUAKE_END
                ||!entity.isAlive()||entity.level()!=world)return -1;
        return state.actionStart();
    }
    /** Client-thread discovery only. Call state(entity) before using a received
     * identity: the packet may have expired or its actor may have left. */
    public static Collection<GuardianRoamingSuperStatePacket> receivedStates(){ensureWorld();return RECEIVED;}
    static boolean usesGoldenGunView(LivingEntity owner){
        ensureWorld();
        var state=STATES.get(owner.getId());
        return state!=null&&com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions.owns(state.inventoryHash());
    }
    /** Vanilla dispatches use clicks even when the button was released between client ticks. */
    static void useClick(Minecraft mc){
        if(mc.player==null||mc.screen!=null||secondary)return;
        var state=state(mc.player);
        if(state!=null&&state.inventoryHash()==com.atlanticpho.destiny2mod.ability.NativeBurningMaulAttackSource.INVENTORY_HASH){
            NetworkHandler.sendToServer(new AbilityRequestPacket(6));
            secondary=true;
            repeat=5;
        }
    }
    public static boolean active(LivingEntity entity){return state(entity)!=null;}
    public static boolean consumesWeapons(LivingEntity entity){var s=state(entity);return s!=null&&s.consumesWeapons();}
    /** Called by existing super input handler so only one handler owns a press. */
    public static boolean input(Minecraft mc){
        ensureWorld();if(mc.player==null)return false;var s=state(mc.player);
        if(s==null||!s.consumesWeapons()){resetInput();return false;}
        if(inputCast!=s.castId()){resetInput();inputCast=s.castId();}
        // The paid Chaos beam is continuously driven by the server. Only the super key cancels it.
        if(s.inventoryHash()==com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion.INVENTORY)return true;
        boolean a=mc.screen==null&&mc.options.keyAttack.isDown(),b=mc.screen==null&&mc.options.keyUse.isDown();
        boolean charge=s.behaviour().equals("nova_warp"),guard=s.behaviour().equals("sentinel_shield");
        if(primary&&!a)NetworkHandler.sendToServer(new AttackReleasePacket(5,primaryPress));
        boolean maul=s.inventoryHash()==com.atlanticpho.destiny2mod.ability.NativeBurningMaulAttackSource.INVENTORY_HASH;
        if(secondary&&!b&&!maul)NetworkHandler.sendToServer(new AttackReleasePacket(6,secondaryPress));
        if(repeat>0)repeat--;
        // The local Golden ADS camera is already selected by this use edge.
        // Publish the same server aim state before a simultaneous paid shot.
        boolean goldenAimEdge=b&&!secondary&&com.atlanticpho.destiny2mod.ability.NativeHunterGoldenActions.owns(s.inventoryHash());
        if(goldenAimEdge)secondaryPress=AbilityRequestPacket.sendPress(6);
        if(a&&(!primary||!charge&&repeat==0)){primaryPress=AbilityRequestPacket.sendPress(5);repeat=5;}
        if(goldenAimEdge)repeat=5;
        else if(b&&(!secondary||!maul&&!guard&&repeat==0)){secondaryPress=AbilityRequestPacket.sendPress(6);repeat=5;}
        if((a&&charge||b&&guard)&&++heartbeat>=5){NetworkHandler.sendToServer(new AttackHoldPacket(b&&guard?6:5,b&&guard?secondaryPress:primaryPress));heartbeat=0;}
        primary=a;secondary=b;return true;
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){STATES.clear();world=null;resetInput();com.atlanticpho.destiny2mod.client.animation.NativeChaosReachMotion.clear();}
    private NativeRoamingSuperClient(){}
}
