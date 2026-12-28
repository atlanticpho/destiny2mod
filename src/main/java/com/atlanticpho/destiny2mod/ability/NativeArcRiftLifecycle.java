package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Current Arc inventory-owned original Rift actors, admitted by the real paid action24 release.
 * The native creator parameter writer remains unresolved. This publisher supplies only the
 * already existing MC field anchor, identity and lifetime; it never applies gameplay. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeArcRiftLifecycle {
    private record Field(ServerLevel level,SolarRiftLifecyclePacket packet,java.util.Set<java.util.UUID> audience){}
    private static final WeakIdentityMap<ServerPlayer,Field> FIELDS=new WeakIdentityMap<>();
    // Not reset by death, dimension, logout or integrated-server restart.
    private static long nextField;
    private static boolean belongs(ServerPlayer owner,Field field){
        return GuardianPlayerInstances.canPublish(owner)&&owner.serverLevel()==field.level()
            &&ArcClassAbilities.kind(owner)==GuardianClass.WARLOCK&&ArcClassAbilities.eligible(owner)
            &&owner.getId()==field.packet().ownerId()&&owner.getUUID().equals(field.packet().owner());
    }
    /** Called only after action24 tick16 actually creates s.rift and pays its cooldown. */
    static void deployed(ServerPlayer owner,GuardianActionPacket paid,int selection,Vec3 anchor){
        long now=owner.level().getGameTime();
        if(paid==null||paid.action()!=24||paid.entityId()!=owner.getId()
            ||GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.CLASS)!=paid
            ||!GuardianActionIdentity.valid(paid.instance())||now<paid.start()||now-paid.start()>=paid.duration()
            ||ArcClassAbilities.kind(owner)!=GuardianClass.WARLOCK||!ArcClassAbilities.eligible(owner)
            ||owner.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())<=0)return;
        long inventory=switch(selection){case 0->SolarRiftLifecyclePacket.ARC_HEALING;
            case 1->SolarRiftLifecyclePacket.ARC_EMPOWERING;default->throw new IllegalArgumentException("Unselected Arc Rift");};
        clear(owner);
        if(nextField==Long.MAX_VALUE)throw new IllegalStateException("Arc Rift field sequence exhausted");
        var packet=new SolarRiftLifecyclePacket(SolarRiftLifecyclePacket.DEPLOY,owner.getId(),owner.getUUID(),
            inventory,paid.instance(),++nextField,now,now,now+ArcAbilityRules.RIFT_TICKS,anchor);
        var field=new Field(owner.serverLevel(),packet,new java.util.HashSet<>());
        FIELDS.put(owner,field);
        SolarRiftLifecyclePacket.publish(owner,field.level(),packet,field.audience());
    }
    /** Read-only actual deployment, including its remaining deadline after the body finished. */
    public static SolarRiftLifecyclePacket tracking(ServerPlayer owner){
        var field=FIELDS.get(owner);if(field==null||!belongs(owner,field))return null;
        long now=field.level().getGameTime();var packet=field.packet();
        return now<packet.startedTick()||now>=packet.untilTick()?null:packet.publishedAt(now);
    }
    public static void clear(ServerPlayer owner){
        var field=FIELDS.remove(owner);if(field==null)return;var p=field.packet();
        var stop=new SolarRiftLifecyclePacket(SolarRiftLifecyclePacket.STOP,p.ownerId(),p.owner(),p.inventoryHash(),
            p.castIdentity(),p.fieldEvent(),p.startedTick(),Math.max(p.startedTick(),field.level().getGameTime()),p.untilTick(),p.anchor());
        // A placed field can outlive player tracking. Notify the field's original world,
        // including observers outside current owner tracking after a dimension change.
        SolarRiftLifecyclePacket.publish(owner,field.level(),stop,field.audience());
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer owner))return;var field=FIELDS.get(owner);
        if(field!=null&&(!belongs(owner,field)||field.level().getGameTime()<field.packet().startedTick()
            ||field.level().getGameTime()>=field.packet().untilTick()))clear(owner);
    }
    @SubscribeEvent public static void fieldChunk(net.neoforged.neoforge.event.level.ChunkWatchEvent.Sent event){
        var viewer=event.getPlayer();
        long now=event.getLevel().getGameTime();
        var chunk=event.getPos();
        FIELDS.forEach((owner,field)->{
            var p=field.packet();
            if(field.level()!=event.getLevel()||now>=p.untilTick()||now<p.startedTick()
                    ||chunk.x!=net.minecraft.core.SectionPos.blockToSectionCoord(net.minecraft.util.Mth.floor(p.anchor().x))
              ||chunk.z!=net.minecraft.core.SectionPos.blockToSectionCoord(net.minecraft.util.Mth.floor(p.anchor().z)))return;
            field.audience().add(viewer.getUUID());
            NetworkHandler.sendToClientPlayer(p.publishedAt(now),viewer);
        });
    }
    @SubscribeEvent public static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof ServerPlayer owner){
            var packet=tracking(owner);if(packet!=null&&viewer.serverLevel()==owner.serverLevel()){
                FIELDS.get(owner).audience().add(viewer.getUUID());NetworkHandler.sendToClientPlayer(packet,viewer);
            }
        }
    }
    // GuardianAbilities lifecycle calls ArcClassAbilities.cancel -> clear even if its body
    // state has gone. Exact identity map keys prevent a respawned entity clearing another field.
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){FIELDS.clear();}
    private NativeArcRiftLifecycle(){}
}
