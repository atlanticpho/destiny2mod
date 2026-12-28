package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.message.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_reloaddeadline")
@PrefixGameTestTemplate(false)
public final class ReloadInputContractTests {
    private static void check(boolean yes,String why) { if(!yes)throw new AssertionError(why); }
    private static ItemStack gun() {
        var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_4230965989_gun"));
        var stack=new ItemStack(item);((GunItem)item).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),GunDataAccess.magazineSize(stack));
        return stack;
    }
    @GameTest(template="empty",timeoutTicks=100)
    public static void delayedInputPacketsRemainBoundToTheirWeapon(GameTestHelper h) {
        var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ReloadOwner"));
        var a=gun();var b=gun();var identityA=WeaponActionIdentity.of(a,0);
        player.getInventory().setItem(0,b);player.getInventory().selected=0;
        var operator=IGunOperator.fromLivingEntity(player);operator.getDataHolder().currentGunItem=player::getMainHandItem;
        var staleReload=new ClientMessagePlayerReloadGun(identityA,java.util.UUID.randomUUID().toString());
        var staleCancel=new ClientMessagePlayerCancelReload(identityA,staleReload.intent());
        staleReload.apply(player);
        check(player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==0,"Delayed A reload cannot start same-item B");
        GunItem.reload(player,b);long until=player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get());
        check(until>player.level().getGameTime(),"Positive control starts real B reload");
        staleCancel.apply(player);
        check(player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==until,"Delayed A cancel cannot cancel active B");
        var wrongSlot=new ClientMessagePlayerCancelReload(WeaponActionIdentity.of(b,1),ReloadIntent.active(player));wrongSlot.apply(player);
        check(player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==until,"Wrong slot cannot cancel even the same UUID");
        var current=new ClientMessagePlayerCancelReload(WeaponActionIdentity.of(b,0),ReloadIntent.active(player));
        var buffer=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try {
            ClientMessagePlayerCancelReload.STREAM_CODEC.encode(buffer,current);
            var decoded=ClientMessagePlayerCancelReload.STREAM_CODEC.decode(buffer);
            check(decoded.equals(current),"Real cancellation codec preserves full ownership");decoded.apply(player);
            check(player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())==0,"Matching B cancel reaches real operator");
            check(b.get(ModDataComponents.GUN_AMMO.get())==1,"Early cancellation invents no feed");
            ClientMessagePlayerReloadGun.STREAM_CODEC.encode(buffer,new ClientMessagePlayerReloadGun(WeaponActionIdentity.of(b,0),java.util.UUID.randomUUID().toString()));
            var decodedReload=ClientMessagePlayerReloadGun.STREAM_CODEC.decode(buffer);decodedReload.apply(player);
            check(player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>player.level().getGameTime(),"Matching decoded B reload reaches real operator");
            current.apply(player);
            check(player.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())>player.level().getGameTime(),"Old same-UUID cancel cannot operate a newer logical reload");
            current=new ClientMessagePlayerCancelReload(WeaponActionIdentity.of(b,0),decodedReload.intent());
        } finally {buffer.release();}
        SourceReloadDeadlineTests.moveToPhase(player,"feed",false);current.apply(player);
        int full=GunDataAccess.magazineSize(b),reserve=b.get(ModDataComponents.GUN_RESERVE.get());
        check(b.get(ModDataComponents.GUN_AMMO.get())==full,"At-deadline cancellation settles original feed first");
        current.apply(player);GunItem.tickReload(player,b);
        check(b.get(ModDataComponents.GUN_AMMO.get())==full&&b.get(ModDataComponents.GUN_RESERVE.get())==reserve,"Repeated input is ammo-idempotent");
        com.mojang.logging.LogUtils.getLogger().info("[ReloadInputContract] PASS real server input ownership, two codecs, before/at deadline and duplicate cancel");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100)
    public static void bufferedEdgeCannotMoveBetweenInstancesOrSlots(GameTestHelper h) {
        var a=gun();var b=gun();var pending=new ReloadAttackBuffer();pending.remember(a,0);
        a.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(a));
        a.set(ModDataComponents.PERK_ACTIVE.get(),new net.minecraft.nbt.CompoundTag());
        check(pending.pending(a.copy(),0),"Server feed and temporary perk synchronization retain queued ownership");
        check(!pending.pending(b,0),"Same item different UUID cannot inherit buffered attack");
        pending.remember(a,0);check(!pending.pending(a,1),"Same UUID moved to another slot clears old edge");
        pending.remember(a,0);pending.clear();check(!pending.pending(a,0),"GUI/death/draw cancellation retires buffered input");
        var intents=new ReloadIntent.Client();String old=intents.predict();
        check(intents.accept(old,false),"Matching start confirms current prediction");intents.cancel();String newer=intents.predict();
        check(!intents.accept(old,true)&&intents.current().equals(newer),"First arrival of a late prior cancel cannot clear an unacknowledged newer prediction");
        check(!intents.accept(old,false)&&intents.accept(newer,false),"Old start cannot replace pending intent; new matching ACK confirms it");
        check(intents.accept(newer,true),"Matching cancellation still clears its own session");
        check(!intents.accept(newer,false),"Locally cancelled intent cannot restart through a delayed start");
        String retiredEquipment=intents.equipment();intents.clear();
        check(!intents.accept(newer,false)&&!intents.accept(ReloadIntent.create(retiredEquipment),false),"Re-equipping rejects both known and previously unknown automatic ACKs from the retired lifetime");
        String actual=ReloadIntent.create(intents.equipment());
        check(intents.accept(actual,false),"New automatic server reload can establish current lifecycle ownership");
        String prediction=intents.predict();
        check(!intents.accept(actual,false)&&intents.replace(prediction,actual)&&intents.owns(actual),"A denied R transfers to the actual automatic session without cancelling its input");
        check(!intents.replace(prediction,ReloadIntent.create(intents.equipment())),"An already reconciled request cannot transfer ownership twice");
        var lifecycle=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ReloadEquipment"));
        lifecycle.getInventory().setItem(0,a);lifecycle.getInventory().selected=0;
        var op=IGunOperator.fromLivingEntity(lifecycle);op.getDataHolder().currentGunItem=lifecycle::getMainHandItem;
        lifecycle.getPersistentData().putLong("d2_native_auto_reload_at",h.getLevel().getGameTime()+40);
        lifecycle.getPersistentData().putString("d2_native_auto_reload_weapon",ShotContext.weaponId(a));
        var draw=new ClientMessagePlayerDrawGun(intents.equipment(),lifecycle.getInventory().selected);var encoded=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try{ClientMessagePlayerDrawGun.STREAM_CODEC.encode(encoded,draw);var decoded=ClientMessagePlayerDrawGun.STREAM_CODEC.decode(encoded);check(decoded.equals(draw),"Draw codec preserves equipment lifetime");decoded.apply(lifecycle);}finally{encoded.release();}
        check(!lifecycle.getPersistentData().contains("d2_native_auto_reload_at")&&!lifecycle.getPersistentData().contains("d2_native_auto_reload_weapon"),"Real draw clears pending native auto reload as well as its active session");
        check(!ReloadIntent.matchesEquipment(lifecycle,newer)&&ReloadIntent.matchesEquipment(lifecycle,actual),"Server draw rejects old lifetime inputs even after the same UUID is re-equipped");
        com.mojang.logging.LogUtils.getLogger().info("[ReloadInputContract] PASS buffered edge ownership across mutable feed/perk state and explicit lifecycle cancellation");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100)
    public static void replayOrderDoesNotUseGameplayTime(GameTestHelper h) {
        var order=new ReloadNotificationOrder();
        check(order.accept(7),"First owned notification accepted");
        check(!order.accept(7)&&!order.accept(6)&&!order.accept(0),"Duplicate, older and unsequenced notices cannot replace current session");
        check(order.accept(8)&&!order.accept(7),"Cancellation tombstone rejects an abandoned start on the same UUID");
        check(order.accept(9),"A genuinely later reload still enters");
        var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ReloadOrder"));
        var owners=new ReloadNotificationOrder.Owners();check(owners.accept(player,77),"Original live actor accepts sequence");
        var respawned=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(player.getUUID(),"ReloadOrder"));
        check(player.getUUID().equals(respawned.getUUID())&&owners.accept(respawned,1),"New actor generation sharing UUID can restart after respawn");
        check(!owners.accept(player,76)&&!owners.accept(player,77),"Original generation still rejects its stale notifications");
        owners.clear();check(owners.accept(player,1),"World lifecycle clear releases previous high water");
        ReloadIntent.equip(player,ReloadIntent.newEquipment());ReloadIntent.begin(player);
        var s=gun();var first=ServerMessageGunReload.notification(player,s,1234,false,.7215,55);
        var second=ServerMessageGunReload.notification(player,s,0,true,0,55);
        check(first.sessionTick()==second.sessionTick()&&second.revision()==first.revision()+1,"Distinct same-tick notices ordered without altering native clock");
        var b=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),h.getLevel().registryAccess());
        try {
            ServerMessageGunReload.STREAM_CODEC.encode(b,first);var decoded=ServerMessageGunReload.STREAM_CODEC.decode(b);
            check(decoded.revision()==first.revision()&&decoded.sessionTick()==55&&decoded.nativeLoopSeconds()==.7215&&decoded.durationMs()==1234&&decoded.intent().equals(first.intent()),
                "Actual nine-field codec retains independent exact clocks, intent and revision");
            String denied=ReloadIntent.active(player)+"x";var replacement=ServerMessageGunReload.replacement(player,s,1234,.7215,55,denied);
            ServerMessageGunReload.STREAM_CODEC.encode(b,replacement);var decodedReplacement=ServerMessageGunReload.STREAM_CODEC.decode(b);
            check(ReloadIntent.valid(decoded.intent())&&decodedReplacement.supersedes().equals(denied)&&decodedReplacement.intent().equals(first.intent()),"Reconciliation codec distinguishes rejected prediction from the actual existing action");
            var phase=new ServerMessageGunReloadStage(player.getId(),s.copy(),55,2,.533333,.7215,4,first.intent());
            ServerMessageGunReloadStage.STREAM_CODEC.encode(b,phase);var decodedPhase=ServerMessageGunReloadStage.STREAM_CODEC.decode(b);
            check(decodedPhase.intent().equals(first.intent())&&decodedPhase.sessionTick()==55&&decodedPhase.loopIndex()==2,"Actual phase codec binds original clock and logical equipment lifetime");
        } finally {b.release();}
        com.mojang.logging.LogUtils.getLogger().info("[ReloadInputContract] PASS same-instance replay ordering, cancellation tombstones, exact native clocks and reconciliation/phase codecs");h.succeed();
    }
}
