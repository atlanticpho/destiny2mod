package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.network.DaybreakHeldStagePacket;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** The server's actual paid-parent/262 pair, joined to the existing accepted
 * action. Metadata alone grants neither a pose nor a held sword. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeDaybreakHeldOwner {
    private record Entry(AbstractClientPlayer player,NativeDaybreakHeldOwnership.Stage stage) {}
    private static final Map<Integer,Entry> STAGES=new HashMap<>();
    private static Object world;
    private static void ensureWorld(){var level=Minecraft.getInstance().level;if(world!=level){STAGES.clear();world=level;}}
    public static void clear(){STAGES.clear();world=null;}
    public static void receive(DaybreakHeldStagePacket packet){
        ensureWorld();var mc=Minecraft.getInstance();
        if(mc.level==null||!(mc.level.getEntity(packet.owner()) instanceof AbstractClientPlayer player)
                ||!player.isAlive()||player.isRemoved())return;
        var old=STAGES.get(packet.owner());
        if(old!=null&&old.player()==player
                &&GuardianActionIdentity.publication(old.stage().identity())>=GuardianActionIdentity.publication(packet.identity()))return;
        var next=new Entry(player,new NativeDaybreakHeldOwnership.Stage(packet.parent(),packet.identity(),packet.start(),packet.duration()));
        if(retain(next))STAGES.put(packet.owner(),next);
    }
    private static boolean retain(Entry value){
        var player=value.player();
        if(player.level()!=world||player.level().getEntity(player.getId())!=player||!player.isAlive()||player.isRemoved())return false;
        var paid=NativeRoamingSuperClient.state(player);
        if(paid!=null&&paid.castId()!=value.stage().parent())return false;
        int action=GuardianActionClient.actionKind(player);
        long identity=GuardianActionClient.actionInstance(player);
        if(action==262&&identity==value.stage().identity())return true;
        boolean retired=!GuardianActionClient.awaitingPublication(player,value.stage().identity());
        return !value.stage().replaced(retired,action,identity);
    }
    private static Entry entry(AbstractClientPlayer player){
        ensureWorld();var value=STAGES.get(player.getId());
        if(value==null||value.player()!=player)return null;
        if(retain(value))return value;
        STAGES.remove(player.getId());return null;
    }
    static boolean ownsSword(AbstractClientPlayer player,long parent,float partial){
        var paid=NativeRoamingSuperClient.state(player);
        if(paid!=null)return NativeDaybreakHeldOwnership.materialParent(paid.inventoryHash(),paid.castId(),paid.consumesWeapons(),parent,null,0,0,0,0,0)==parent;
        var value=entry(player);
        if(value==null||value.stage().parent()!=parent)return false;
        var motion=GuardianActionClient.motion(player);
        return motion!=null&&value.stage().current(0,GuardianActionClient.actionKind(player),GuardianActionClient.actionInstance(player),
                motion.start(),motion.duration(),motion.elapsedTicks(player.level().getGameTime(),partial));
    }
    static long materialParent(AbstractClientPlayer player,long heldIdentity,float partial){
        var paid=NativeRoamingSuperClient.state(player);
        if(paid!=null)return NativeDaybreakHeldOwnership.materialParent(paid.inventoryHash(),paid.castId(),paid.consumesWeapons(),heldIdentity,null,0,0,0,0,0);
        var value=entry(player);if(value==null||heldIdentity!=value.stage().identity())return 0;
        var motion=GuardianActionClient.motion(player);
        if(motion==null)return 0;
        return NativeDaybreakHeldOwnership.materialParent(0,0,false,heldIdentity,value.stage(),GuardianActionClient.actionKind(player),
            GuardianActionClient.actionInstance(player),motion.start(),motion.duration(),motion.elapsedTicks(player.level().getGameTime(),partial));
    }
    /** Read-only authority metadata for joining an already submitted sword.
     * This getter never samples a pose or grants presentation ownership. */
    public static long acceptedParent(int owner,long identity){
        ensureWorld();var value=STAGES.get(owner);
        if(value==null||value.stage().identity()!=identity||entry(value.player())!=value)return 0;
        return value.stage().parent();
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        ensureWorld();STAGES.values().removeIf(value->!retain(value));
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private NativeDaybreakHeldOwner(){}
}
