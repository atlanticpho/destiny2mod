package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The equipped sword selects a successor from its current swing's source row. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeDaybreakActions {
    public static final int FIRE=260,FIRE_FOLLOWUP=266;
    private static final GuardianActionAuthority.Channel CHANNEL=GuardianActionAuthority.Channel.HUNTER_THROW;
    private static final WeakIdentityMap<ServerPlayer,Attack> ACTIVE=new WeakIdentityMap<>();

    record Swing(int action,int successor,int duration,int bufferStart,int windowStart,int windowEnd,int releaseTick) {
        boolean canBuffer(long age){return age>=bufferStart&&age<windowStart;}
        boolean canChain(long age){return age>=windowStart&&age<=windowEnd;}
        boolean finished(long age){return age>=duration&&age>windowEnd;}
    }
    private static final class Attack {
        final long parent;
        final Swing swing;
        final GuardianActionPacket packet;
        Runnable release;
        Integer queuedSlot;
        Attack(long parent,Swing swing,GuardianActionPacket packet,Runnable release){
            this.parent=parent;this.swing=swing;this.packet=packet;this.release=release;
        }
    }
    static Map<Integer,Swing> loadDefinitions(GuardianAdditionalComponents.Inputs inputs,NativeSequenceAnimations.Data sequences)throws IOException{
        var root=inputs.json("/data/destiny2mod/warlock_daybreak_actions.json");
        var result=new HashMap<Integer,Swing>();
        for(var item:root.getAsJsonArray("swings")){
            var row=item.getAsJsonObject();
            int action=row.get("action").getAsInt();
            var body=sequences.actions().get(action);
            var swing=new Swing(action,row.get("successor_action").getAsInt(),body.duration(),
                (int)Math.ceil(row.get("buffer_from_seconds").getAsFloat()*20),
                (int)Math.ceil(row.get("chain_from_seconds").getAsFloat()*20),
                (int)Math.floor(row.get("chain_through_seconds").getAsFloat()*20),
                (int)Math.ceil(row.get("projectile_request_seconds").getAsFloat()*20));
            result.put(action,swing);
        }
        return Map.copyOf(result);
    }
    public static boolean isFire(int action){return action==FIRE||action==FIRE_FOLLOWUP;}
    private static Swing first(){return swing(FIRE);}
    private static Swing swing(int action){return GuardianSkillDefinitions.additionalComponents().daybreakSwings().get(action);}

    static void request(ServerPlayer player,long parent,int slot){
        if(NativeDaybreakEquipmentActions.busy(player))return;
        var current=GuardianActionAuthority.tracking(player,CHANNEL);
        long now=player.level().getGameTime();
        if(current!=null&&(current.action()==87||current.action()==98)&&now<current.start()+current.duration())return;
        var attack=ACTIVE.get(player);
        if(attack!=null&&attack.parent==parent&&current==attack.packet){
            long age=now-current.start();
            if(attack.swing.canChain(age)){
                // If a delayed server tick receives input before Post, the previous
                // swing still owns and must release its already-paid projectile first.
                releaseIfDue(attack,age);
                int requested=attack.queuedSlot!=null?attack.queuedSlot:slot;
                attack.queuedSlot=null;
                NativeRoamingSupers.acceptDaybreakSwing(player,parent,swing(attack.swing.successor()),requested);
                return;
            }
            if(attack.swing.canBuffer(age)&&attack.queuedSlot==null)attack.queuedSlot=slot;
            if(!attack.swing.finished(age))return;
            releaseIfDue(attack,age);
        }
        NativeRoamingSupers.acceptDaybreakSwing(player,parent,first(),slot);
    }
    static boolean start(ServerPlayer player,long parent,Swing swing,Runnable release){
        var packet=GuardianActionAuthority.begin(player,CHANNEL,swing.action(),player.level().getGameTime(),
            swing.duration(),0,0,player.getYRot());
        if(packet==null)return false;
        ACTIVE.put(player,new Attack(parent,swing,packet,release));
        GuardianActionAuthority.send(player,packet);
        return true;
    }
    private static void releaseIfDue(Attack attack,long age){
        if(attack.release==null||age<attack.swing.releaseTick())return;
        var release=attack.release;
        attack.release=null;
        release.run();
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        var attack=ACTIVE.get(player);
        if(attack==null)return;
        if(!NativeRoamingSupers.ownsReleasedMovementPhase(player,NativeWarlockSuperMovement.DAYBREAK,attack.parent)
                ||GuardianActionAuthority.tracking(player,CHANNEL)!=attack.packet){
            end(player);return;
        }
        long age=player.level().getGameTime()-attack.packet.start();
        releaseIfDue(attack,age);
        if(attack.queuedSlot!=null&&attack.swing.canChain(age)){
            int slot=attack.queuedSlot;
            attack.queuedSlot=null;
            NativeRoamingSupers.acceptDaybreakSwing(player,attack.parent,swing(attack.swing.successor()),slot);
        }else if(attack.swing.finished(age))end(player);
    }
    public static void end(ServerPlayer player){
        var parent=NativeRoamingSupers.trackingState(player);
        var current=GuardianActionAuthority.tracking(player,CHANNEL);
        if(parent!=null&&parent.inventoryHash()==NativeWarlockSuperMovement.DAYBREAK&&current!=null
                &&current.instance()==parent.castIdentity()&&(current.action()==87||current.action()==98))
            NativeMeleeAnimations.cancel(player);
        var attack=ACTIVE.remove(player);
        if(attack!=null)GuardianActionAuthority.stop(player,CHANNEL,attack.packet);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){ACTIVE.clear();}
    private NativeDaybreakActions(){}
}
