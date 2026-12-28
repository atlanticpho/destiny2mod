package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Paid windup ownership for Hunter supers admitted here. Animation previews
 * never reserve; normal body completion retains already released projectiles. */
@EventBusSubscriber(modid="destiny2mod")
public final class NativeHunterSuperAuthority {
    public static final long MARKSMAN=375052468L,DEADSHOT=375052469L,BLADE_BARRAGE=375052471L;
    public static final long GATHERING_STORM=3769507632L;
    private record Reservation(ServerLevel level,long inventory,GuardianActionPacket packet,int release) {}
    private static final WeakIdentityMap<ServerPlayer,Reservation> PENDING=new WeakIdentityMap<>();
    public static boolean owns(long inventory){return inventory==MARKSMAN||inventory==DEADSHOT||inventory==BLADE_BARRAGE||inventory==GATHERING_STORM;}
    private static boolean valid(ServerPlayer owner,Reservation reservation){
        var packet=reservation.packet();var selected=NativeSuperAnimations.selected(owner);
        long elapsed=owner.level().getGameTime()-packet.start();var loadout=GuardianLoadouts.current(owner);
        return GuardianPlayerInstances.canPublish(owner)&&owner.isAlive()&&!owner.isRemoved()&&!owner.hasDisconnected()
            &&owner.serverLevel()==reservation.level()&&!owner.isSpectator()&&!SourcePerkBridge.suppressed(owner)
            &&owner.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&owner.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER
            &&loadout.guardianClass()==GuardianClass.HUNTER
            &&loadout.element()==(reservation.inventory()==GATHERING_STORM?GuardianElement.ARC:GuardianElement.SOLAR)
            &&selected!=null&&selected.inventoryHash()==reservation.inventory()&&selected.action()==packet.action()
            &&elapsed>=0&&elapsed<packet.duration()
            &&GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW)==packet;
    }
    public static boolean pending(ServerPlayer owner){
        var reservation=PENDING.get(owner);if(reservation==null)return false;
        if(!valid(owner,reservation)){PENDING.remove(owner);NativeBladeBarrageEvents.stop(owner,reservation.packet().instance());return false;}return true;
    }
    /** Called after action allocation and immediately before the one payment. */
    public static boolean reserve(ServerPlayer owner,long inventory,int releaseTick){
        if(!owns(inventory)||pending(owner))return false;
        var packet=GuardianActionAuthority.tracking(owner,GuardianActionAuthority.Channel.HUNTER_THROW);
        if(packet==null||!GuardianActionIdentity.valid(packet.instance())||packet.start()!=owner.level().getGameTime()
            ||releaseTick<0||releaseTick>=packet.duration())return false;
        var reservation=new Reservation(owner.serverLevel(),inventory,packet,releaseTick);
        if(!valid(owner,reservation))return false;PENDING.put(owner,reservation);return true;
    }
    /** Consume this exact paid action only after its scheduled server release. */
    public static boolean release(ServerPlayer owner,long inventory,long identity){
        var reservation=PENDING.get(owner);if(reservation==null)return false;
        if(!valid(owner,reservation)){PENDING.remove(owner);NativeBladeBarrageEvents.stop(owner,reservation.packet().instance());return false;}
        if(reservation.inventory()!=inventory||reservation.packet().instance()!=identity
            ||owner.level().getGameTime()-reservation.packet().start()<reservation.release())return false;
        PENDING.remove(owner);return true;
    }
    public static void cancel(ServerPlayer owner){var reservation=PENDING.remove(owner);if(reservation!=null)NativeBladeBarrageEvents.stop(owner,reservation.packet().instance());}
    @SubscribeEvent public static void death(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer owner)cancel(owner);}
    @SubscribeEvent public static void dimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer owner)cancel(owner);}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer owner)cancel(owner);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){PENDING.clear();}
    private NativeHunterSuperAuthority(){}
}
