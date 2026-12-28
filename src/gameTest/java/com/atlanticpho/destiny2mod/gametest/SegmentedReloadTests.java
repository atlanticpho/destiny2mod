package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.SegmentedReload;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.message.ClientMessagePlayerShoot;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_segmented")
@PrefixGameTestTemplate(false)
public final class SegmentedReloadTests {
    private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    @GameTest(template="empty", timeoutTicks=100)
    public static void heritageInstalledStagesFeedOneRoundAndRespectInterruptions(GameTestHelper h) {
        var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_4248569242_gun"));
        check(item instanceof GunItem,"installed Heritage item");
        var prototype=new ItemStack(item);((GunItem)item).initializeStoredComponents(prototype);
        var definition=GunDataAccess.gunData(prototype).orElseThrow();
        var timeline=definition.getSegmentedReload();
        check(timeline!=null,"real Heritage resource provides segmented reload without reflection");
        
        check(timeline.schema==2 && Math.abs(timeline.introSeconds-.5333333611488342)<1e-8
            &&Math.abs(timeline.loopSeconds-.7214999794960022)<1e-8 && timeline.endSeconds==0,
            "verified independent native intro and loop clocks");
        check(timeline.sourceIntroSeconds==.5&&timeline.sourceLoopSeconds==.9,
            "authored clip lengths stay separate from gameplay duration");
        check(timeline.roundsPerLoop==1 && timeline.feedFraction==.4,"original round count and feed fraction");
        check(definition.getSourceReloadTiming()!=null,"bound native per-loop investment curve");
        check(java.util.Arrays.equals(timeline.feedTicks(3,54),new int[]{17,31,46}),"original content feed precedes cycle completion");
        int ordinaryDuration=-1;
        long originalTime=h.getLevel().getGameTime();
        ((net.minecraft.world.level.storage.ServerLevelData)h.getLevel().getLevelData()).setGameTime(Math.max(1000,originalTime));
        try {
            for(int scenario=0;scenario<9;scenario++) {
                var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
                    new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"HeritageShell"));
                player.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,20,2))));
                var stack=new ItemStack(item);((GunItem)item).initializeStoredComponents(stack);
                stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty()
                    .withMasterworkStat(WeaponPerkData.MasterworkStat.RELOAD).withMasterwork(scenario==5?10:0,0,0));
                if(scenario>=7) stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,
                    ResourceLocation.parse("destiny2mod:source_"+(scenario==7?"106909392":"2420895100")),
                    java.util.List.of(),0,java.util.List.of(),0,java.util.List.of(),0,0,0,0,
                    WeaponPerkData.MasterworkStat.RELOAD,java.util.List.of()));
                int capacity=GunDataAccess.magazineSize(stack);
                check(capacity>=3,"Heritage capacity fixture");
                int initial=scenario==0?0:scenario==6?capacity-1:capacity-3;
                int reserve=scenario==1?1:3,planned=Math.min(capacity-initial,reserve);
                stack.set(ModDataComponents.GUN_AMMO.get(),initial);stack.set(ModDataComponents.GUN_RESERVE.get(),reserve);
                player.getInventory().setItem(0,stack);player.getInventory().selected=0;
                var operator=IGunOperator.fromLivingEntity(player);operator.getDataHolder().currentGunItem=player::getMainHandItem;
                GunItem.reload(player,stack);
                int duration=stack.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0);
                var clock=timeline.withClock(stack,player);
                int expected=Math.max(1,(int)Math.ceil(clock.seconds(planned)*20-1e-8));
                check(duration==expected,"actual server duration follows independently modified source stages");
                check(clock.introSeconds==timeline.introSeconds,"reload modifiers never retime native fixed intro");
                if(scenario==7) check(clock.loopSeconds<timeline.loopSeconds,"actual source magazine +10 reload investment accelerates only the loop");
                if(scenario==8) check(clock.loopSeconds>timeline.loopSeconds,"actual source magazine -20 reload investment slows only the loop");
                check(clock.stageMillis("reload_intro",planned,duration*50)==timeline.introSeconds*1000,
                    "server tick rounding is not applied to the intro animation clock");
                var payload=new com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload(
                    player.getId(),stack.copy(),duration*50,false,clock.loopSeconds);
                var buffer=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),h.getLevel().registryAccess());
                try {
                    var codec=com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload.STREAM_CODEC;
                    codec.encode(buffer,payload);var decoded=codec.decode(buffer);
                    check(decoded.nativeLoopSeconds()==clock.loopSeconds&&decoded.durationMs()==duration*50,
                        "real action codec preserves unquantized loop clock beside tick-rounded completion");
                } finally {buffer.release();}
                if(scenario==0)ordinaryDuration=duration;
                if(scenario==5)check(duration<ordinaryDuration,"reload masterwork scales actual installed source clock");
                var feeds=player.getPersistentData().getCompound("d2_segmented_reload").getIntArray("feeds");
                check(java.util.Arrays.equals(feeds,clock.feedTicks(planned,duration)),"actual plan uses each original 40 percent feed deadline");
                check(feeds[feeds.length-1]<duration,"final feed keeps remaining cycle tail");
                check(feeds.length==planned,"one shell per loop and reserve/capacity-limited plan");
                tick(player,stack,feeds[0]-1,duration);
                check(stack.get(ModDataComponents.GUN_AMMO.get())==initial,"Heritage cannot feed before original content deadline");
                check(stack.get(ModDataComponents.GUN_RESERVE.get())==reserve,"no early reserve consumption");
                tick(player,stack,feeds[0],duration);
                check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+1,"Heritage feeds exactly one original round");
                check(stack.get(ModDataComponents.GUN_RESERVE.get())==reserve-1,"one reserve consumed per shell");
                if(scenario==2) {
                    var replacement=new ItemStack(item);((GunItem)item).initializeStoredComponents(replacement);
                    replacement.set(ModDataComponents.GUN_AMMO.get(),0);replacement.set(ModDataComponents.GUN_RESERVE.get(),3);
                    check(!ShotContext.weaponId(replacement).equals(ShotContext.weaponId(stack)),"same-type distinct instance fixture");
                    player.getInventory().setItem(0,replacement);tick(player,replacement,duration,duration);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+1,"switch preserves previously fed shells only");
                    check(replacement.get(ModDataComponents.GUN_AMMO.get())==0,"old plan cannot feed replacement instance");
                    check(!player.getPersistentData().contains("d2_segmented_reload"),"instance switch cancels shell plan");
                } else if(scenario==3) {
                    operator.cancelReload();tick(player,stack,duration,duration);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+1,"explicit cancel keeps only the completed loop");
                    check(stack.get(ModDataComponents.GUN_RESERVE.get())==reserve-1,"cancel consumes no later shells");
                } else if(scenario==4) {
                    var gun=IGun.getIGunOrNull(stack);
                    new ClientMessagePlayerShoot(100,null,false,gun.getGunId(stack),0,ShotContext.weaponId(stack)).apply(player);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==initial,"actual shot consumes the first fed shell");
                    check(!player.getPersistentData().contains("d2_segmented_reload"),"actual shot interrupts remaining source loops");
                    check(stack.get(ModDataComponents.GUN_RESERVE.get())==reserve-1,"shot interruption preserves remaining reserve");
                } else {
                    // Advance one original loop at a time, including the faster
                    // masterwork plan. Each deadline must feed independently.
                    for(int i=1;i<feeds.length;i++) {
                        tick(player,stack,feeds[i]-1,duration);
                        check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+i,"no early later-loop feed");
                        tick(player,stack,feeds[i],duration);
                        check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+i+1,"exactly one shell at each source loop boundary");
                    }
                    tick(player,stack,duration,duration);GunItem.tickReload(player,stack);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+planned,"capacity/reserve-limited completion and no duplicated feed");
                    check(stack.get(ModDataComponents.GUN_RESERVE.get())==reserve-planned,"actual loaded resource conserves reserve");
                    check(!player.getPersistentData().contains("d2_segmented_reload"),"completion clears source loop plan");
                }
            }
        } finally {((net.minecraft.world.level.storage.ServerLevelData)h.getLevel().getLevelData()).setGameTime(originalTime);}
        com.mojang.logging.LogUtils.getLogger().info("Verified installed Heritage independent native stage clocks, 40 percent content feed, preserved cycle tail, loop-only modifiers, empty/partial loads, reserve limits, same-item instance switch, cancellation and real shot interruption");
        h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void sourceTimelineFeedsInterruptsAndConservesAmmo(GameTestHelper h) throws Exception {
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_2605790032_gun"));
        var prototype = new ItemStack(item);
        var definition = GunDataAccess.gunData(prototype).orElseThrow();
        // A temporary fixture on an OPEN_BOLT special-ammo item proves that
        // segmented reload is independent of pump actions. Restore in finally.
        var field = GunData.class.getDeclaredField("segmentedReload"); field.setAccessible(true);
        Object previous = field.get(definition);
        var timeline = new SegmentedReload();
        timeline.introSeconds=.5; timeline.loopSeconds=.9; timeline.feedSeconds=.9;
        field.set(definition,timeline);
        long originalTime=h.getLevel().getGameTime();
        ((net.minecraft.world.level.storage.ServerLevelData)h.getLevel().getLevelData()).setGameTime(Math.max(1000,originalTime));
        try {
            check(java.util.Arrays.equals(timeline.feedTicks(3,64), new int[]{28,46,64}),"source feed boundaries");
            check(java.util.Arrays.equals(timeline.feedTicks(3,32), new int[]{14,23,32}),"duration scaling");
            for (int scenario=0; scenario<5; scenario++) {
                var player = new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ShellTest"));
                player.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new net.minecraft.core.BlockPos(2,20,2))));
                var stack = prototype.copy(); ShotContext.ensureWeaponId(stack);
                int capacity=GunDataAccess.magazineSize(stack), initial=capacity-3;
                check(initial>=0,"fixture capacity");
                stack.set(ModDataComponents.GUN_AMMO.get(),initial);
                stack.set(ModDataComponents.GUN_RESERVE.get(),scenario==1?1:3);
                player.getInventory().setItem(0,stack); player.getInventory().selected=0;
                var operator=IGunOperator.fromLivingEntity(player);
                operator.getDataHolder().currentGunItem=player::getMainHandItem;
                GunItem.reload(player,stack);
                int duration=stack.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0);
                var feeds=player.getPersistentData().getCompound("d2_segmented_reload").getIntArray("feeds");
                check(feeds.length==(scenario==1?1:3),"limit plan to available reserve");
                tick(player,stack,feeds[0]-1,duration);
                check(stack.get(ModDataComponents.GUN_AMMO.get())==initial,"no early feed");
                tick(player,stack,feeds[0],duration);
                check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+1,"one round at boundary");
                if (scenario==2) {
                    player.getInventory().setItem(0,ItemStack.EMPTY);
                    tick(player,ItemStack.EMPTY,duration,duration);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+1,"switch keeps only fed rounds");
                    check(!player.getPersistentData().contains("d2_segmented_reload"),"switch clears plan");
                } else if (scenario==3) {
                    operator.cancelReload(); tick(player,stack,duration,duration);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+1,"cancel keeps fed rounds");
                } else if (scenario==4) {
                    var gun=IGun.getIGunOrNull(stack);
                    new ClientMessagePlayerShoot(100,null,false,gun.getGunId(stack),0,ShotContext.weaponId(stack)).apply(player);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==initial,"shot consumes fed round");
                    check(!player.getPersistentData().contains("d2_segmented_reload"),"shot cancels plan");
                } else {
                    // Jump across several deadlines: every due loop must feed
                    // once, and a second tick must not duplicate consumption.
                    tick(player,stack,duration,duration);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==initial+(scenario==1?1:3),"completion count");
                    check(stack.get(ModDataComponents.GUN_RESERVE.get())==0,"reserve conserved");
                    GunItem.tickReload(player,stack);
                    check(stack.get(ModDataComponents.GUN_RESERVE.get())==0,"completion is idempotent");
                }
            }
        } finally { field.set(definition,previous); ((net.minecraft.world.level.storage.ServerLevelData)h.getLevel().getLevelData()).setGameTime(originalTime); }
        com.mojang.logging.LogUtils.getLogger().info("Verified segmented source timing, speed scaling, reserve limits, catch-up, switching, cancellation and firing");
        h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=100)
    public static void nativeLoopsResampleLiveModifiersAndFeedCount(GameTestHelper h) {
        long original=h.getLevel().getGameTime();
        ((net.minecraft.world.level.storage.ServerLevelData)h.getLevel().getLevelData()).setGameTime(Math.max(1000,original));
        try {
            for(int scenario=0;scenario<6;scenario++) {
                var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_4248569242_gun"));
                var stack=new ItemStack(item);((GunItem)item).initializeStoredComponents(stack);
                stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty());
                stack.set(ModDataComponents.GUN_AMMO.get(),0);stack.set(ModDataComponents.GUN_RESERVE.get(),6);
                var player=new net.neoforged.neoforge.common.util.FakePlayer(h.getLevel(),
                    new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"LiveShell"));
                player.getInventory().setItem(0,stack);player.getInventory().selected=0;
                IGunOperator.fromLivingEntity(player).getDataHolder().currentGunItem=player::getMainHandItem;
                var source=GunDataAccess.gunData(stack).orElseThrow().getSegmentedReload();
                if(scenario==2)liveBuff(stack,true);
                GunItem.reload(player,stack);
                if(scenario==0)liveBuff(stack,true); // Changes during fixed intro.
                tick(player,stack,(int)Math.ceil(source.introSeconds*20),0);
                var plan=player.getPersistentData().getCompound("d2_segmented_reload");
                double firstLoop=plan.getDouble("loop_seconds"),firstEnd=plan.getDouble("phase_end");
                double firstFeed=plan.getDouble("feed_at");
                check(Math.abs(firstLoop-source.withClock(stack,player).loopSeconds)<1e-8,"loop entry reads live derived modifier");
                check(plan.getDouble("phase_start")==source.introSeconds,"intro is fixed and fractional deadline is retained");
                if(scenario==1)liveBuff(stack,true);
                if(scenario==2)liveBuff(stack,false);
                if(scenario==3)dualLoader(stack);
                tick(player,stack,(int)Math.ceil(firstFeed*20-1e-8),0);
                check(plan.getDouble("phase_end")==firstEnd && plan.getDouble("feed_at")==firstFeed,
                    "a running loop retains both deadlines after modifier changes");
                check(stack.get(ModDataComponents.GUN_AMMO.get())==(scenario==3?2:1),"round-count property read at actual feed");
                GunItem.tickReload(player,stack);
                check(stack.get(ModDataComponents.GUN_AMMO.get())==(scenario==3?2:1),"same-tick feed cannot duplicate ammo");
                if(scenario==4)dualLoader(stack);
                if(scenario==5)stack.set(ModDataComponents.GUN_RESERVE.get(),0);
                tick(player,stack,(int)Math.ceil(firstEnd*20-1e-8),0);
                if(scenario==5) {
                    check(!player.getPersistentData().contains("d2_segmented_reload")&&stack.get(ModDataComponents.GUN_AMMO.get())==1,
                        "reserve exhaustion finishes the current phase without an extra feed");continue;
                }
                double nextLoop=plan.getDouble("loop_seconds");
                check(Math.abs(nextLoop-source.withClock(stack,player).loopSeconds)<1e-8,"next loop samples changed modifiers");
                if(scenario==1)check(nextLoop<firstLoop,"buff gained during loop accelerates next loop");
                if(scenario==2)check(nextLoop>firstLoop,"expired buff slows next loop");
                if(scenario==4) {
                    tick(player,stack,(int)Math.ceil(plan.getDouble("feed_at")*20-1e-8),0);
                    check(stack.get(ModDataComponents.GUN_AMMO.get())==3,"count changed after feed applies only to the next feed");
                }
                var payload=new com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage(player.getId(),stack.copy(),
                    player.getData(ModAttachmentTypes.GUN_SHELL_START_TICK.get()),plan.getInt("loop_index"),
                    plan.getDouble("phase_start"),nextLoop,5);
                var buf=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),h.getLevel().registryAccess());
                try {
                    var codec=com.atlanticpho.destiny2mod.network.message.ServerMessageGunReloadStage.STREAM_CODEC;
                    codec.encode(buf,payload);var decoded=codec.decode(buf);
                    check(decoded.sessionTick()==payload.sessionTick()&&decoded.loopIndex()==payload.loopIndex()
                        &&decoded.startSeconds()==payload.startSeconds()&&decoded.loopSeconds()==nextLoop,
                        "real phase codec preserves session, sequence and exact unrounded phase clocks");
                } finally {buf.release();}
                int elapsed=(int)Math.ceil((h.getLevel().getGameTime()-player.getData(ModAttachmentTypes.GUN_SHELL_START_TICK.get())));
                while(player.getPersistentData().contains("d2_segmented_reload")&&elapsed<220)tick(player,stack,++elapsed,0);
                check(!player.getPersistentData().contains("d2_segmented_reload"),"dynamic phase plan completes");
                check(stack.get(ModDataComponents.GUN_AMMO.get())==6&&stack.get(ModDataComponents.GUN_RESERVE.get())==0,
                    "live changes conserve all ammunition");
            }
        } finally {((net.minecraft.world.level.storage.ServerLevelData)h.getLevel().getLevelData()).setGameTime(original);}
        com.mojang.logging.LogUtils.getLogger().info("Verified 6 live native reload scenarios: buff gain/expiry, fixed current deadlines, feed-time count changes, reserve exhaustion and session codec");
        h.succeed();
    }
    private static void liveBuff(ItemStack stack,boolean enabled) {
        // Supply the same synchronized derived state as the existing perk
        // producer. The reload path itself is the actual production consumer.
        var active=new net.minecraft.nbt.CompoundTag();
        active.putDouble("stat_4188031367",enabled?40:0);active.putDouble("time_reload",enabled?.8:1);
        stack.set(ModDataComponents.PERK_ACTIVE.get(),active);
    }
    private static void dualLoader(ItemStack stack) {
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(null,null,null,
            java.util.List.of(ResourceLocation.parse("destiny2mod:source_25606670")),0,java.util.List.of(),0,
            java.util.List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.RELOAD,java.util.List.of()));
    }
    private static void tick(net.minecraft.server.level.ServerPlayer player, ItemStack stack, int elapsed, int duration) {
        if (player.getData(ModAttachmentTypes.GUN_SHELL_START_TICK.get())>=0) {
            long start=player.getData(ModAttachmentTypes.GUN_SHELL_START_TICK.get());
            ((net.minecraft.world.level.storage.ServerLevelData)player.level().getLevelData()).setGameTime(start+elapsed);
        }
        GunItem.tickReload(player,stack);
    }
}
