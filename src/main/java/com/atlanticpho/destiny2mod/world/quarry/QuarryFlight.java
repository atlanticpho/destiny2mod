package com.atlanticpho.destiny2mod.world.quarry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import java.util.function.Supplier;

/** Transient server-side rider state. The three active trajectories share the same samples as the ring model. */
final class QuarryFlight {
    private static final DeferredRegister<AttachmentType<?>> TYPES=DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES,"destiny2mod");
    private static final Supplier<AttachmentType<QuarryFlight>> RIDER=TYPES.register("quarry_flight",
            ()->AttachmentType.builder(QuarryFlight::new).build());
    private Vec3 origin,previous;
    private Vec3[] path;
    private int turn,step,duration;
    private net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;

    static void register(IEventBus bus) {
        TYPES.register(bus);
        NeoForge.EVENT_BUS.addListener(QuarryFlight::tick);
    }
    private Vec3 at(int i) {
        Vec3 d=path[i];
        return switch(turn) {
            case 1 -> origin.add(-d.z,d.y,d.x);
            case 2 -> origin.add(-d.x,d.y,-d.z);
            case 3 -> origin.add(d.z,d.y,-d.x);
            default -> origin.add(d);
        };
    }
    static void launch(ServerPlayer player,BlockPos anchor,int id,int turn) {
        if (id<0 || id>2 || player.isSpectator() || player.isPassenger() || player.isShiftKeyDown() || player.hasData(RIDER)) return;
        var f=new QuarryFlight();
        f.origin=Vec3.atBottomCenterOf(anchor);
        f.path=QuarryRing.sites[id].path();
        f.turn=turn;
        f.duration=id==2?84:58;
        f.dimension=player.level().dimension();
        f.previous=player.position();
        player.setData(RIDER,f);
    }
    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.hasData(RIDER)) return;
        var f=player.getData(RIDER);
        if (!f.advance(player)) player.removeData(RIDER);
    }
    private boolean advance(ServerPlayer p) {
        if (p.level().dimension()!=dimension || !p.isAlive() || p.isPassenger() || p.isSpectator()
                || p.position().distanceToSqr(previous)>9) return false;
        int first=step*(path.length-1)/duration, last=(++step)*(path.length-1)/duration;
        Vec3 from=p.position();
        if(step>1&&first<last&&from.equals(previous))first++;
        for(int j=first;j<=last;j++) {
            var next=at(j);
            var swept=new AABB(from.x-.4,from.y+.001,from.z-.4,from.x+.4,from.y+2,from.z+.4).expandTowards(next.subtract(from));
            if (!p.level().hasChunkAt(BlockPos.containing(next)) || !p.level().noCollision(p,swept)) return false;
            from=next;
        }
        previous=from;
        p.fallDistance=0;
        p.setDeltaMovement(Vec3.ZERO);
        p.connection.teleport(from.x,from.y,from.z,p.getYRot(),p.getXRot());
        return step<duration;
    }
}