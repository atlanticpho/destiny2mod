package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.NativeIcarusDashProfile;
import com.atlanticpho.destiny2mod.ability.TrappersAmbush;
import com.atlanticpho.destiny2mod.network.AbilityRequestPacket;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.IcarusDashRequestPacket;
import com.atlanticpho.destiny2mod.network.IcarusDashStatePacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;

/** No borrowed/native-looking animation. Applies only a real server-confirmed
 * Icarus MC movement instance and exposes its actual cooldown to UI. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeIcarusDashClient {
    public static final KeyMapping KEY=new KeyMapping("key.destiny2mod.icarus_dash",GLFW.GLFW_KEY_LEFT_ALT,"key.categories.destiny2mod");
    private static final class State {
        final Player owner;final IcarusDashStatePacket start;final NativeSkillCastClock clock;
        long publication;boolean stopped,cancelRequested;
        State(Player owner,IcarusDashStatePacket packet,double ordinal){this.owner=owner;start=packet;publication=packet.publishedTick();
            clock=new NativeSkillCastClock(packet.start(),packet.publishedTick(),ordinal);stopped=packet.phase()==IcarusDashStatePacket.STOP;}
    }
    private static final Map<UUID,State> STATES=new HashMap<>();
    private static ClientLevel level;
    private static void sync(){var actual=Minecraft.getInstance().level;if(level!=actual){STATES.clear();level=actual;}}
    public static boolean selected(){return NativeIcarusDashProfile.equipped(GuardianSkillClient.elementalLoadout);}
    public static void receive(IcarusDashStatePacket packet){
        sync();if(level==null||packet.instance()<=0||packet.start()<0||packet.publishedTick()<packet.start()
            ||packet.duration()<=0||packet.readyTick()<packet.start()+packet.duration()||!Float.isFinite(packet.vx())||!Float.isFinite(packet.vz())
            ||packet.phase()!=IcarusDashStatePacket.START&&packet.phase()!=IcarusDashStatePacket.STOP)return;
        var entity=level.getEntity(packet.entityId());if(!(entity instanceof Player owner)||!owner.getUUID().equals(packet.owner()))return;
        double now=NativeSkillClientClock.eventOrdinal(0);var previous=STATES.get(packet.owner());
        if(previous!=null&&previous.owner==owner){
            if(packet.instance()<previous.start.instance())return;
            if(packet.instance()==previous.start.instance()){
                if(packet.start()!=previous.start.start()||packet.duration()!=previous.start.duration()||packet.readyTick()!=previous.start.readyTick())return;
                if(packet.publishedTick()>previous.publication){previous.clock.observePublication(packet.publishedTick(),now);previous.publication=packet.publishedTick();}
                if(packet.phase()==IcarusDashStatePacket.STOP)previous.stopped=true;return;
            }
        }
        STATES.put(packet.owner(),new State(owner,packet,now));
    }
    public static int cooldownTicks(){
        sync();var p=Minecraft.getInstance().player;var s=p==null?null:STATES.get(p.getUUID());
        return s==null||s.owner!=p?0:(int)Math.ceil(Math.max(0,s.start.readyTick()-s.start.start()-s.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(0))));
    }
    public static boolean active(Player p){sync();var s=p==null?null:STATES.get(p.getUUID());return s!=null&&s.owner==p&&!s.stopped&&!s.cancelRequested
        &&s.clock.elapsedTicks(NativeSkillClientClock.eventOrdinal(0))<s.start.duration();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(ClientTickEvent.Pre event){
        sync();var mc=Minecraft.getInstance();var p=mc.player;
        while(KEY.consumeClick())if(p!=null&&mc.screen==null&&!p.onGround()){
            if(com.atlanticpho.destiny2mod.ability.StasisActions.canDive(GuardianSkillClient.elementalLoadout))
                NetworkHandler.sendToServer(new AbilityRequestPacket(com.atlanticpho.destiny2mod.ability.StasisActions.DIVE_REQUEST));
            else if(TrappersAmbush.equipped(GuardianSkillClient.elementalLoadout))
                NetworkHandler.sendToServer(new AbilityRequestPacket(TrappersAmbush.REQUEST));
            else if(selected())NetworkHandler.sendToServer(new IcarusDashRequestPacket((mc.options.keyUp.isDown()?1:0)-(mc.options.keyDown.isDown()?1:0),
                (mc.options.keyLeft.isDown()?1:0)-(mc.options.keyRight.isDown()?1:0)));
        }
        if(p==null||level==null)return;
        STATES.entrySet().removeIf(e->e.getValue().owner.isRemoved()||!e.getValue().owner.isAlive()||e.getValue().owner.level()!=level);
        var s=STATES.get(p.getUUID());
        // Ordinary inventory/pause screens do not create a distinct server
        // containerMenu. Publish their real local transition with exact identity.
        if(s!=null&&s.owner==p&&active(p)&&(mc.screen!=null||!selected()
                ||!com.atlanticpho.destiny2mod.armor.GuardianMovementEvents.canAirJump(p))){
            requestCancel(s);
        }
        if(mc.isPaused())return;
        if(s!=null&&s.owner==p&&active(p)&&p.isAlive()&&!p.onGround()&&!p.isInWaterOrBubble()&&!p.isInLava()&&!p.isPassenger()
                &&!p.getAbilities().flying&&!p.isFallFlying()&&!p.onClimbable()){
            var actual=p.getDeltaMovement();p.setDeltaMovement(new Vec3(s.start.vx(),actual.y,s.start.vz()));
        }
    }
    private static void requestCancel(State s){
        if(s.stopped||s.cancelRequested)return;
        s.cancelRequested=true;NetworkHandler.sendToServer(IcarusDashRequestPacket.cancel(s.start.instance()));
    }
    // Screen initialization/rendering can delay the next client tick beyond
    // this short movement window. Cancel on the actual opening transition.
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void opening(ScreenEvent.Opening event){
        if(event.getNewScreen()==null)return;
        var p=Minecraft.getInstance().player;
        if(active(p))requestCancel(STATES.get(p.getUUID()));
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){STATES.clear();level=null;}
    @EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {@SubscribeEvent public static void keys(RegisterKeyMappingsEvent event){event.register(KEY);}}
    private NativeIcarusDashClient(){}
}
