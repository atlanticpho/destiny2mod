package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.HunterActionRules;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.animation.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Hunter air actions keep their accepted clocks while a separate skill owns the hands.
 * The existing native air compositor chooses the body source. This class never
 * replaces a cast, pays energy, synthesizes animation keys or restarts an old clip. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeHunterAirActionClient {
    private record Air(AbstractClientPlayer player,GuardianActionPacket packet,GuardianActionMotion motion) {}
    private static final Map<Integer,Air> ACTIONS=new HashMap<>();
    private static final class Ledger {
        final GuardianActionSequence sequence=new GuardianActionSequence();
        long end;
    }
    private static final Map<Integer,Ledger> SEQUENCES=new HashMap<>();
    private static net.minecraft.client.multiplayer.ClientLevel world;

    private static void world(){
        var current=Minecraft.getInstance().level;
        if(current!=world){ACTIONS.clear();SEQUENCES.clear();NativeHunterBlinkMotion.clear();world=current;}
    }
    private static boolean hunter(AbstractClientPlayer player){
        return player!=null&&player.isAlive()&&!player.isRemoved()
            &&player.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
            &&player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER;
    }
    private static boolean hunterAir(GuardianActionPacket packet,AbstractClientPlayer player){
        // Jump24 is Hunter-only. Blink25 is shared with Warlocks; dx=1 is the
        // server's Hunter host tag, not a native animation parameter. Remote
        // observers do not receive the local CLASS_CHOSEN attachment packet.
        return packet.action()==GuardianActionPacket.HUNTER_JUMP
            ||packet.action()==GuardianActionPacket.HUNTER_BLINK&&NativeHunterBlinkMotion.accepts(player,packet.dx());
    }
    /** Invoke before the foreground sequence ledger. Controls still reach that ledger. */
    public static boolean receive(GuardianActionPacket packet,AbstractClientPlayer player){
        world();if(world==null||!GuardianActionIdentity.valid(packet.instance()))return false;
        var current=ACTIONS.get(packet.entityId());
        if(packet.action()==GuardianActionPacket.CLEAR_ALL){
            var sequence=SEQUENCES.get(packet.entityId());
            if(sequence!=null)sequence.sequence.acceptsClear(packet.instance());
            if(current!=null&&GuardianGlideOverlayState.retiredBy(current.packet().instance(),packet.instance()))ACTIONS.remove(packet.entityId());
            return false;
        }
        if(packet.action()==GuardianActionPacket.STOP){
            var sequence=SEQUENCES.get(packet.entityId());
            if(sequence!=null&&sequence.sequence.acceptsOwnedStop(packet.instance(),current==null?0:current.packet().instance())){
                // Natural body completion is an explicit same-cast server marker,
                // not a receive-time guess: this packet may arrive at local age13.
                // Its original FP recovery still ends at start+26; duration0 STOP
                // is cancellation and removes both immediately, even if replayed late.
                boolean recovery=current!=null&&current.packet().action()==GuardianActionPacket.HUNTER_BLINK
                    &&packet.instance()==current.packet().instance()&&packet.start()==current.packet().start()
                    &&packet.duration()==HunterActionRules.BLINK_TICKS
                    &&current.packet().duration()==HunterActionRules.BLINK_TICKS;
                if(!recovery)ACTIONS.remove(packet.entityId());
            }
            return false;
        }
        if(player==null||!player.isAlive()||player.isRemoved()||!hunterAir(packet,player))return false;
        if(!Float.isFinite(packet.dx())||!Float.isFinite(packet.dz()))return true;
        var ledger=SEQUENCES.computeIfAbsent(packet.entityId(),ignored->new Ledger());
        var sequence=ledger.sequence;
        long now=player.level().getGameTime();
        boolean accepted=sequence.acceptOwned(packet.action(),packet.start(),packet.duration(),now,
            current==null?0:current.packet().action(),packet.instance());
        // A tracking replacement may resume the identical unexpired server action.
        if(!accepted&&!(current!=null&&current.player()!=player
            &&sequence.resumeOwned(packet.action(),packet.start(),packet.duration(),now,packet.instance())))return true;
        ledger.end=packet.start()+packet.duration();
        var mc=Minecraft.getInstance();
        var definition=GuardianActionDefinitions.resolve(packet.action(),false,
            player==mc.player&&mc.options.getCameraType().isFirstPerson(),player.getYRot(),packet.dx(),packet.dz());
        definition=NativeHunterBlinkMotion.resolve(player,definition,packet.dx());
        var motion=new GuardianActionMotion(definition,GuardianMotionClips.get(definition.clip()),packet.start(),packet.duration());
        ACTIONS.put(packet.entityId(),new Air(player,packet,motion));
        return true;
    }
    private static Air current(LivingEntity entity,boolean lens){
        world();var air=ACTIONS.get(entity.getId());
        if(air==null||air.player()!=entity)return null;
        long elapsed=entity.level().getGameTime()-air.packet().start();
        int duration=air.packet().action()==GuardianActionPacket.HUNTER_BLINK&&lens
            ?HunterActionRules.BLINK_FP_TICKS:air.packet().duration();
        if(!entity.isAlive()||entity.isRemoved()||entity.level()!=world||elapsed< -2||elapsed>=duration
            ||entity==Minecraft.getInstance().player&&!hunter(air.player()))return null;
        if(air.packet().action()==GuardianActionPacket.HUNTER_BLINK&&!NativeHunterBlinkMotion.accepts(air.player(),air.packet().dx()))return null;
        if(air.packet().action()==GuardianActionPacket.HUNTER_JUMP&&elapsed>2&&entity.onGround())return null;
        return air;
    }
    public static GuardianActionMotion motion(LivingEntity entity){var air=current(entity,false);return air==null?null:air.motion();}
    public static int kind(LivingEntity entity){var air=current(entity,false);return air==null?0:air.packet().action();}
    public static long instance(LivingEntity entity){var air=current(entity,false);return air==null?0:air.packet().instance();}
    public static float time(LivingEntity entity,float partial){var air=current(entity,false);return air==null?-1:entity.level().getGameTime()-air.packet().start()+partial;}
    public static float blinkTime(LivingEntity entity,float partial){
        var air=current(entity,true);return air==null||air.packet().action()!=GuardianActionPacket.HUNTER_BLINK
            ?-1:entity.level().getGameTime()-air.packet().start()+partial;
    }
    public static boolean hidden(LivingEntity entity,float partial){return HunterActionRules.blinkHidden(blinkTime(entity,partial));}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event){
        world();ACTIONS.entrySet().removeIf(entry->current(entry.getValue().player(),true)==null);
        if(world!=null)SEQUENCES.entrySet().removeIf(entry->world.getGameTime()>=entry.getValue().end
                &&!ACTIONS.containsKey(entry.getKey())&&world.getEntity(entry.getKey())==null);
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){
        ACTIONS.clear();SEQUENCES.clear();NativeHunterBlinkMotion.clear();world=null;
    }
    private NativeHunterAirActionClient(){}
}
