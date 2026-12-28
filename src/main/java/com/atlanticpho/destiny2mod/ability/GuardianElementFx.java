package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** MC visual scheduling follows real server releases/impacts, never animation progress. */
@EventBusSubscriber(modid="destiny2mod")
public final class GuardianElementFx {
    private static final AtomicLong IDS=new AtomicLong();
    private record Active(ServerPlayer owner,ServerLevel level,GuardianElementEffectPacket packet,long until) {}
    private static final Map<Long,Active> ACTIVE=new LinkedHashMap<>();
    private static final int MAX_CANCELABLE_IMPACTS=2048,MAX_OWNER_CANCELABLE_IMPACTS=64;
    public static long nextId(){return IDS.incrementAndGet();}
    public static void send(ServerPlayer owner,long hash,GuardianElement element,String phase,Vec3 position,Vec3 direction,
        float radius,int duration,long id){
        if(phase.endsWith("_stop")&&ACTIVE.containsKey(id)){
            var active=ACTIVE.get(id);
            stop(id,active,phase.equals("field_stop")&&active.packet.element()==GuardianElement.VOID?direction:Vec3.ZERO);
            return;
        }
        var packet=new GuardianElementEffectPacket(owner.getId(),hash,element,phase,position,direction,radius,duration,id,owner.level().getGameTime());
        publish(owner.serverLevel(),packet);
        if(phase.equals("field_start")||phase.equals("field_trap")||phase.equals("field_actor")||phase.equals("field_charged")||phase.equals("super_start"))ACTIVE.put(id,new Active(owner,owner.serverLevel(),packet,packet.serverTick()+duration));
        else if(phase.endsWith("_stop"))ACTIVE.remove(id);
    }
    /** Transport admission and source cancellation scope are separate MC clocks.
     * Historical Firebolt transport diagnostics use this
     * narrow entry. A normal cast-animation end never clears this ledger. */
    public static void sourceImpact(ServerPlayer owner,long hash,GuardianElement element,Vec3 position,Vec3 direction,
        float radius,int transportTicks,int sourceScopeTicks,long id){
        if(hash!=2202441959L||element!=GuardianElement.SOLAR||transportTicks!=12||sourceScopeTicks!=100)
            throw new IllegalArgumentException("Unadmitted cancelable source impact");
        Map.Entry<Long,Active> first=null;
        int count=0;
        for(var entry:ACTIVE.entrySet()){
            var active=entry.getValue();
            if(active.owner!=owner||!active.packet.phase().equals("impact"))continue;
            if(first==null)first=entry;
            if(++count==MAX_OWNER_CANCELABLE_IMPACTS){
                stop(first.getKey(),first.getValue());
                break;
            }
        }
        if(ACTIVE.size()>=MAX_CANCELABLE_IMPACTS)return;
        var packet=new GuardianElementEffectPacket(owner.getId(),hash,element,"impact",position,direction,radius,transportTicks,id,owner.level().getGameTime());
        publish(owner.serverLevel(),packet);ACTIVE.put(id,new Active(owner,owner.serverLevel(),packet,packet.serverTick()+sourceScopeTicks));
    }
    private static void publish(ServerLevel level,GuardianElementEffectPacket packet){
        for(var viewer:level.players())if(viewer.getId()==packet.ownerId()||viewer.distanceToSqr(packet.position())<96*96)
            if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(GuardianElementEffectPacket.TYPE))NetworkHandler.sendToClientPlayer(packet,viewer);
    }
    static void stopField(ServerPlayer owner,long id){
        var active=ACTIVE.get(id);
        if(active!=null&&active.owner==owner&&active.packet.phase().equals("field_start"))stop(id,active);
    }
    private static GuardianElementEffectPacket stop(long id,Active a){return stop(id,a,Vec3.ZERO);}
    private static GuardianElementEffectPacket stop(long id,Active a,Vec3 terminalDirection){
        ACTIVE.remove(id);
        return terminal(id,a,terminalDirection);
    }
    private static GuardianElementEffectPacket terminal(long id,Active a,Vec3 terminalDirection){
        var p=a.packet;String phase=switch(p.phase()){case "field_start","field_trap","field_charged","field_actor"->"field_stop";case "impact"->"impact_stop";default->"super_stop";};
        var terminal=new GuardianElementEffectPacket(p.ownerId(),p.inventoryHash(),p.element(),phase,p.position(),terminalDirection,p.radius(),0,id,a.level.getGameTime());
        publish(a.level,terminal);return terminal;
    }
    /** Immutable receipt of exactly the terminal packets published by cleanup. */
    public static List<GuardianElementEffectPacket> clear(ServerPlayer owner){
        List<GuardianElementEffectPacket> terminals=null;
        for(var it=ACTIVE.entrySet().iterator();it.hasNext();){
            var e=it.next();
            if(e.getValue().owner!=owner)continue;
            var id=e.getKey();var active=e.getValue();it.remove();
            if(terminals==null)terminals=new ArrayList<>();
            terminals.add(terminal(id,active,Vec3.ZERO));
        }
        return terminals==null?List.of():List.copyOf(terminals);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var it=ACTIVE.entrySet().iterator();it.hasNext();){
            var e=it.next();
            var a=e.getValue();var owner=a.owner;
            if(a.level.getGameTime()>=a.until||!owner.isAlive()||owner.isRemoved()||owner.hasDisconnected()
                ||owner.serverLevel()!=a.level||!GuardianPlayerInstances.canPublish(owner)){
                var id=e.getKey();it.remove();terminal(id,a,Vec3.ZERO);
            }
        }
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(!(event.getEntity() instanceof ServerPlayer viewer)||!(event.getTarget() instanceof ServerPlayer owner))return;
        for(var a:ACTIVE.values())if(a.owner==owner&&a.level==viewer.serverLevel()&&a.until>a.level.getGameTime()
            &&(!a.packet.phase().equals("impact")||a.packet.serverTick()+a.packet.durationTicks()>a.level.getGameTime()))
            NetworkHandler.sendToClientPlayer(a.packet.forTracking(),viewer);
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){ACTIVE.clear();}
    private GuardianElementFx(){}
}
