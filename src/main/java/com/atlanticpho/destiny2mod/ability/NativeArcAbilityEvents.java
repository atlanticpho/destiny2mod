package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.*;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Called only after real energy consumption, never by the catalogue preview. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeArcAbilityEvents {
    private record Paid(long identity,long inventory,long startTick,net.minecraft.server.level.ServerLevel level,long sustainTick,boolean discharging,int targetId,java.util.List<Integer> branches,long strikeTick,java.util.List<Integer> dischargeEdges,net.minecraft.world.phys.Vec3 dischargePoint){
        Paid(long identity,long inventory,long startTick,net.minecraft.server.level.ServerLevel level){
            this(identity,inventory,startTick,level,-1,false,-1,java.util.List.of(),-1,java.util.List.of(),null);
        }
    }
    private static final WeakIdentityMap<ServerPlayer,Map<Long,Paid>> ACTIVE=new WeakIdentityMap<>();
    public static void start(ServerPlayer owner,long identity,long inventory){
        if(!GuardianPlayerInstances.canPublish(owner)||!GuardianActionIdentity.valid(identity))return;
        var owned=ACTIVE.computeIfAbsent(owner,p->new HashMap<>());
        long cast=GuardianActionIdentity.cast(identity);
        var paid=new Paid(identity,inventory,owner.level().getGameTime(),owner.serverLevel());
        if(owned.putIfAbsent(cast,paid)!=null)return;
        send(owner,identity,inventory,NativeArcAbilityAudioPacket.START);
    }
    /** A root with one unaccompanied one-shot has no live cast to track or stop. */
    static void oneShot(ServerPlayer owner,long identity,long inventory){
        if(GuardianPlayerInstances.canPublish(owner)&&GuardianActionIdentity.valid(identity))
            send(owner,identity,inventory,NativeArcAbilityAudioPacket.START);
    }
    /** The first accepted idle or discharge action of this Stormtrance enters its
     * middle phase. Later input changes keep the same source Work clock. */
    static void stormSustain(ServerPlayer owner,long identity){
        var owned=ACTIVE.get(owner);
        if(owned==null)return;
        long cast=GuardianActionIdentity.cast(identity);
        var paid=owned.get(cast);
        if(paid==null||paid.identity()!=identity||paid.inventory()!=NativeArcAbilityAudioPacket.STORMTRANCE||paid.sustainTick()>=0)return;
        long now=owner.level().getGameTime();
        var active=new Paid(identity,paid.inventory(),paid.startTick(),paid.level(),now,false,-1,java.util.List.of(),-1,new java.util.ArrayList<>(),null);
        owned.put(cast,active);
        NetworkHandler.sendToTrackingEntityAndSelf(sustainPacket(owner,active),owner);
    }
    private static NativeArcAbilityAudioPacket sustainPacket(ServerPlayer owner,Paid paid){
        return new NativeArcAbilityAudioPacket(owner.getId(),paid.identity(),paid.inventory(),
                NativeArcAbilityAudioPacket.SUSTAIN,paid.sustainTick(),owner.level().getGameTime(),0,0,null,-1,java.util.List.of(),paid.dischargeEdges());
    }
    /** MC discharge-child admission corresponds to 364D:14 -> 35F5:8. The
     * source getter 35F5:10 stays set until the action stops, independent of hit success. */
    static void stormDischarge(ServerPlayer owner,long identity,boolean active,net.minecraft.world.entity.LivingEntity target,java.util.List<Integer> branches){
        int targetId=target==null?-1:target.getId();
        var owned=ACTIVE.get(owner);if(owned==null)return;
        long cast=GuardianActionIdentity.cast(identity);var paid=owned.get(cast);
        if(paid==null||paid.identity()!=identity||paid.inventory()!=NativeArcAbilityAudioPacket.STORMTRANCE
                ||paid.sustainTick()<0||target==null&&paid.discharging()==active&&paid.targetId()==targetId)return;
        long now=owner.level().getGameTime();
        if(active!=paid.discharging())paid.dischargeEdges().add(Math.toIntExact(now-paid.sustainTick()));
        var changed=new Paid(identity,paid.inventory(),paid.startTick(),paid.level(),paid.sustainTick(),active,targetId,java.util.List.copyOf(branches),now,paid.dischargeEdges(),target==null?null:target.getEyePosition());
        owned.put(cast,changed);
        NetworkHandler.sendToTrackingEntityAndSelf(dischargePacket(owner,changed),owner);
    }
    private static NativeArcAbilityAudioPacket dischargePacket(ServerPlayer owner,Paid paid){
        int phase=paid.targetId()>=0?NativeArcAbilityAudioPacket.DISCHARGE_TARGET:
                paid.discharging()?NativeArcAbilityAudioPacket.DISCHARGE_ON:NativeArcAbilityAudioPacket.DISCHARGE_OFF;
        long now=owner.level().getGameTime();
        return new NativeArcAbilityAudioPacket(owner.getId(),paid.identity(),paid.inventory(),phase,paid.strikeTick(),now,0,0,null,paid.targetId(),paid.branches(),java.util.List.of(),paid.dischargePoint());
    }
    @SubscribeEvent public static void track(PlayerEvent.StartTracking event){
        if(!(event.getEntity() instanceof ServerPlayer observer)||!(event.getTarget() instanceof ServerPlayer owner)
            ||!GuardianPlayerInstances.canPublish(owner)||owner.serverLevel()!=observer.serverLevel()||!owner.isAlive()||owner.isRemoved())return;
        var owned=ACTIVE.get(owner);
        if(owned==null)return;
        for(var paid:owned.values()){
            if(paid.level()!=owner.serverLevel())continue;
            if(paid.sustainTick()>=0){
                NetworkHandler.sendToClientPlayer(sustainPacket(owner,paid),observer);
                if(paid.discharging())NetworkHandler.sendToClientPlayer(dischargePacket(owner,paid),observer);
            }
            else if(NativeArcAbilityAudioPacket.tracksPresentation(paid.inventory()))
                NetworkHandler.sendToClientPlayer(GuardianMobility.motionSample(owner,new NativeArcAbilityAudioPacket(owner.getId(),paid.identity(),paid.inventory(),
                    NativeArcAbilityAudioPacket.TRACKING,paid.startTick(),owner.level().getGameTime())),observer);
        }
    }
    public static void end(ServerPlayer owner,long identity){finish(owner,identity,NativeArcAbilityAudioPacket.END);}
    public static void stop(ServerPlayer owner,long identity){finish(owner,identity,NativeArcAbilityAudioPacket.STOP);}
    private static void finish(ServerPlayer owner,long identity,int phase){
        var owned=ACTIVE.get(owner);if(owned==null)return;
        var paid=owned.remove(GuardianActionIdentity.cast(identity));
        if(paid!=null&&GuardianPlayerInstances.canPublish(owner))send(owner,paid.identity(),paid.inventory(),phase);
        if(owned.isEmpty())ACTIVE.remove(owner);
    }
    private static void send(ServerPlayer owner,long identity,long inventory,int phase){
        var packet=GuardianMobility.motionSample(owner,new NativeArcAbilityAudioPacket(owner.getId(),identity,inventory,phase,owner.level().getGameTime()));
        if(phase==NativeArcAbilityAudioPacket.START&&inventory==NativeArcAbilityAudioPacket.STORMTRANCE)
            packet=packet.withStormAir(stormAir(owner,owner.getKnownMovement()));
        NetworkHandler.sendToTrackingEntityAndSelf(packet,owner);
    }

    // 80C36081 +B74 (965EA6, 1034D90, 10339C0): sample support ONCE at cast.
    // MC adapter: 100 ms = two ticks, vertical gravity, axis-aligned collider normals.
    public static boolean stormAir(ServerPlayer owner,net.minecraft.world.phys.Vec3 velocity){
        return NativeSuperAnimations.unsupported(owner,velocity);
    }
    public static void clear(ServerPlayer owner){
        var owned=ACTIVE.remove(owner);if(owned!=null&&GuardianPlayerInstances.canPublish(owner))for(var paid:owned.values())send(owner,paid.identity(),paid.inventory(),NativeArcAbilityAudioPacket.STOP);
    }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){ACTIVE.clear();}
    private NativeArcAbilityEvents(){}
}
