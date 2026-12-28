package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.network.BarricadeLifecyclePacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Real MC birth, HP changes and removal, associated with the paid cast. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeBarricadeEvents {

    public static void placed(ServerPlayer owner,long hash,long cast,BarricadeEntity barrier,int duration){
        if(cast<=0||duration<=0||barrier.isRemoved()||barrier.owner==null||!barrier.owner.equals(owner.getUUID())
            ||barrier.level()!=owner.level()||!NativeTitanBarricadeSources.matches(hash,barrier.rally()))throw new IllegalArgumentException("Invalid paid barricade association");
        barrier.bindSourceLifecycle(owner.getId(),hash,cast,duration);
        publish(barrier,BarricadeLifecyclePacket.PLACED);
    }
    public static void hurt(BarricadeEntity barrier){publish(barrier,BarricadeLifecyclePacket.HURT);}
    public static void removed(BarricadeEntity barrier){publish(barrier,BarricadeLifecyclePacket.TERMINAL);}
    private static BarricadeLifecyclePacket snapshot(BarricadeEntity b,int kind){
        var normal=BarricadeGeometry.world(new Vec3(0,0,1),Vec3.ZERO,b.getYRot());
        return new BarricadeLifecyclePacket(b.sourceOwnerId(),b.sourceCast(),b.sourceHash(),b.getId(),kind,b.level().getGameTime(),
            b.sourceBirth(),b.sourceDeadline(),b.position(),normal,b.health(),AbilityRules.HEALTH,(float)b.wallWidth(),(float)b.wallHeight());
    }
    private static void publish(BarricadeEntity b,int kind){
        if(b.level().isClientSide||b.sourceCast()<=0)return;var packet=snapshot(b,kind);

        for(var viewer:((net.minecraft.server.level.ServerLevel)b.level()).players())
            if(viewer.getId()==b.sourceOwnerId()||viewer.distanceToSqr(b)<96*96
                    ||kind==BarricadeLifecyclePacket.TERMINAL&&b.sourceAudience.contains(viewer.getUUID()))
                send(viewer,b,packet);
        if(kind==BarricadeLifecyclePacket.TERMINAL)b.sourceAudience.clear();
    }
    private static void send(ServerPlayer viewer,BarricadeEntity b,BarricadeLifecyclePacket p){
        if(!(viewer instanceof net.neoforged.neoforge.common.util.FakePlayer)&&viewer.connection.hasChannel(BarricadeLifecyclePacket.TYPE)){
            b.sourceAudience.add(viewer.getUUID());
            NetworkHandler.sendToClientPlayer(p,viewer);
        }
    }
    @SubscribeEvent public static void tracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof BarricadeEntity b&&b.sourceCast()>0&&!b.isRemoved())
            send(viewer,b,snapshot(b,BarricadeLifecyclePacket.PLACED));
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){}
    private NativeBarricadeEvents(){}
}
