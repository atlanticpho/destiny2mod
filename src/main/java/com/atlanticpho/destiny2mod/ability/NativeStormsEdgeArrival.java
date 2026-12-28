package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.StormsEdgeArrivalPacket;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Arrival ACD4 has 40/30 seconds of source motion. This MC presentation
 * lifecycle survives the third throw exhausting its separate recast budget. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeStormsEdgeArrival {
    public static final double SOURCE_SECONDS=40.0/30.0;
    public static final int END_SERVER_TICKS=(int)Math.ceil(SOURCE_SECONDS*20);
    public record Placement(Vec3 feet,boolean queryHit) {}
    private record Active(ServerPlayer owner,ServerLevel level,StormsEdgeArrivalPacket start,long until) {}
    private static final Map<ServerPlayer,Active> ACTIVE=new IdentityHashMap<>();

    /** Source target query travels down one source unit. Minecraft uses its
     * actual player box and one block; this is an explicit physics/unit adapter,
     * not the unrelated airborne layer parameter or a player.onGround test. */
    public static Placement adjust(ServerPlayer owner,Vec3 feet){
        var level=owner.serverLevel();var box=owner.getBoundingBox().move(feet.subtract(owner.position()));
        var shapes=new java.util.ArrayList<VoxelShape>();
        level.getBlockCollisions(owner,box.expandTowards(0,-1.000001,0)).forEach(shapes::add);
        double drop=Shapes.collide(Direction.Axis.Y,box,shapes,-1.0);
        var candidate=feet.add(0,drop,0);var adjusted=box.move(0,drop,0);
        // The small contact probe also distinguishes contact exactly at the
        // one-block endpoint from an unobstructed sweep of the same length.
        boolean hit=drop>-1.0||Shapes.collide(Direction.Axis.Y,adjusted,shapes,-.000001)>-.000001;
        if(!hit||adjusted.minY<level.getMinBuildHeight()||!level.getWorldBorder().isWithinBounds(adjusted)
                ||!level.noCollision(owner,adjusted))return new Placement(feet,false);
        return new Placement(candidate,true);
    }
    public static void start(ServerPlayer owner,long session,long cast,Placement placement){
        cancel(owner);long tick=owner.level().getGameTime();var p=owner.position();
        var packet=new StormsEdgeArrivalPacket(owner.getId(),session,cast,tick,p.x,p.y,p.z,owner.getYRot(),placement.queryHit(),false,false);
        ACTIVE.put(owner,new Active(owner,owner.serverLevel(),packet,tick+END_SERVER_TICKS));
        NetworkHandler.sendToTrackingEntityAndSelf(packet,owner);
    }
    public static void cancel(ServerPlayer owner){end(owner,false);}
    private static void end(ServerPlayer owner,boolean naturalEnd){
        var old=ACTIVE.remove(owner);if(old==null)return;var s=old.start();
        NetworkHandler.sendToTrackingEntityAndSelf(new StormsEdgeArrivalPacket(s.ownerId(),s.sessionId(),s.castIdentity(),
            Math.max(s.serverTick(),old.level().getGameTime()),s.x(),s.y(),s.z(),s.yaw(),s.queryHit(),true,naturalEnd),owner);
    }
    private static boolean eligible(Active state){
        var owner=state.owner();var selected=NativeSuperAnimations.selected(owner);var loadout=GuardianLoadouts.current(owner);
        return GuardianPlayerInstances.canPublish(owner)&&owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()&&!owner.isSpectator()
            &&owner.serverLevel()==state.level()&&!SourcePerkBridge.suppressed(owner)
            &&owner.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&loadout.guardianClass()==GuardianClass.HUNTER
            &&loadout.element()==GuardianElement.ARC&&selected!=null&&selected.inventoryHash()==NativeStormsEdge.INVENTORY;
    }
    @SubscribeEvent public static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event) {
        if(!(event.getEntity() instanceof ServerPlayer viewer)||!(event.getTarget() instanceof ServerPlayer owner))return;
        var state=ACTIVE.get(owner);
        if(state==null||!eligible(state))return;
        long now=state.level().getGameTime();
        if(now<state.until())NetworkHandler.sendToClientPlayer(state.start().trackedAt(now),viewer);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event){
        for(var state:List.copyOf(ACTIVE.values())){
            if(!eligible(state))cancel(state.owner());
            else if(state.level().getGameTime()>=state.until())end(state.owner(),true);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){ACTIVE.clear();}
    private NativeStormsEdgeArrival(){}
}
