package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ghost.*;
import com.atlanticpho.destiny2mod.patrol.*;
import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class GhostTests {
    @GameTest(template = "empty") public static void combatRecallIsIdempotentDuringSummonDebounce(GameTestHelper h) {
        var p = player(h);
        try {
            GhostService.request(p, GhostRequest.RECALL);
            check(GhostService.current(p) == null, "recall cannot summon absent Ghost");
            GhostService.request(p, GhostRequest.TOGGLE); var ghost = GhostService.current(p);
            GhostService.request(p, GhostRequest.RECALL);
            check(ghost.phase() == GhostEntity.RECALLING, "combat immediately interrupts summon debounce");
            long started = ghost.transitionStarted();
            GhostService.request(p, GhostRequest.RECALL);
            check(GhostService.current(p) == ghost && ghost.transitionStarted() == started, "duplicate recall cannot restart or replace projection");
            check(ghost.previousPhase() == GhostEntity.IDLE, "duplicate recall preserves held origin for third-person exit");
            GhostService.clear(p); GhostService.request(p, GhostRequest.RECALL);
            check(GhostService.current(p) == null, "late duplicate cannot resurrect projection");
        } finally { GhostService.clear(p); }
        h.succeed();
    }
    private static void check(boolean v, String message) { if (!v) throw new AssertionError(message); }
    private static FakePlayer player(GameTestHelper h) {
        // The empty template is small; clear an explicit sight corridor outside its footprint.
        for (int y = 4; y <= 6; y++) for (int z = 1; z <= 6; z++) h.setBlock(new BlockPos(2, y, z), Blocks.AIR);
        var p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "GhostTest")) {
            @Override public boolean hasDisconnected() { return false; }
        };
        p.setGameMode(GameType.SURVIVAL);
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2, 4, 5)))); p.setYRot(180); p.setXRot(18);
        return p;
    }
    private static PatrolStationEntity station(GameTestHelper h, int kind, UUID owner) {
        var e = new PatrolStationEntity(EnemyEntities.PATROL_STATION.get(), h.getLevel());
        e.configure(UUID.randomUUID(), kind, 0, owner);
        e.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2, 4, 2)))); var at=e.blockPosition();
        PatrolData.get(h.getLevel()).sites.put(e.site,new PatrolData.Site(e.site,at,at,at,at,at));
        if(kind==1)PatrolData.get(h.getLevel()).tasks.put(owner,new PatrolData.Task(owner,e.site,1));
        check(h.getLevel().addFreshEntity(e),"registered fixture rejected"); return e;
    }
    @GameTest(template = "empty") public static void aimRequiresReachSightAndRewardOwnership(GameTestHelper h) {
        var p = player(h); var e = station(h, 0, null);
        try {
            check(GhostInteraction.target(p) == e, "visible aimed station should be selected");
            h.setBlock(new BlockPos(2, 5, 4), Blocks.STONE);
            check(GhostInteraction.target(p) == null, "solid block must stop E targeting");
            h.setBlock(new BlockPos(2, 5, 4), Blocks.AIR);
            p.setYRot(0); check(GhostInteraction.target(p) == null, "cannot interact behind player");
            p.setYRot(180); p.setPos(p.position().add(0, 0, 5));
            check(GhostInteraction.target(p) == null, "remote E request cannot reach station");
            p.setPos(p.position().add(0, 0, -5)); e.configure(e.site, 2, 0, UUID.randomUUID());
            check(GhostInteraction.target(p) == null, "another player's reward must not intercept aim");
            e.configure(e.site, 2, 0, p.getUUID()); check(GhostInteraction.target(p) == e, "owner can select reward");
        } finally { e.discard(); PatrolData.get(h.getLevel()).sites.remove(e.site); GhostService.clear(p); }
        h.succeed();
    }
    @GameTest(template = "empty") public static void summonIsUniqueTransientAndRateLimited(GameTestHelper h) {
        var p = player(h);
        try {
            GhostService.request(p, 99); check(GhostService.current(p) == null, "unknown packet action rejected");
            GhostService.request(p, GhostRequest.TOGGLE); var ghost = GhostService.current(p);
            check(ghost != null && p.getUUID().equals(ghost.ownerId()), "server creates owned Ghost");
            check(GhostService.summon(p) == ghost, "second summon must reuse entity");
            GhostService.request(p, GhostRequest.TOGGLE);
            check(ghost.phase() == GhostEntity.IDLE, "same-tick key spam must not toggle state twice");
            check(!ghost.save(new CompoundTag()), "transient Ghost must not be written to chunk save");
            GhostService.clear(p); check(ghost.isRemoved() && GhostService.current(p) == null, "logout/death cleanup removes projection");
            p.setGameMode(GameType.SPECTATOR); GhostService.request(p, GhostRequest.TOGGLE);
            check(GhostService.current(p) == null, "spectators cannot summon");
        } finally { GhostService.clear(p); }
        h.succeed();
    }
    @GameTest(template = "empty") public static void contextualScanPauseRecallAndResumePreserveLedger(GameTestHelper h) {
        var p = player(h); var marker = station(h, 1, p.getUUID()); var data = PatrolData.get(h.getLevel());
        var at = marker.blockPosition();
        var site = new PatrolData.Site(marker.site, at.offset(8, 0, 0), at, at.offset(8, 0, 8), at.offset(6, 0, 0), at.offset(12, 0, 0));
        var task = new PatrolData.Task(p.getUUID(), site.id(), 1); data.sites.put(site.id(), site); data.tasks.put(p.getUUID(), task);
        try {
            GhostService.request(p, GhostRequest.INTERACT); var ghost = GhostService.current(p);
            check(task.scanning && ghost != null, "E starts patrol scanning and automatically summons Ghost");
            GhostService.update(p, ghost); check(ghost.phase() == GhostEntity.SCANNING, "projection follows server scan state");
            PatrolService.advanceScan(p, task, site, 140); GhostService.update(p, ghost);
            check(ghost.scanTicks() == 140, "HUD reads actual patrol ticks");
            p.setPos(p.position().add(8, 0, 0)); GhostService.update(p, ghost);
            PatrolService.advanceScan(p, task, site, 100);
            check(ghost.phase() == GhostEntity.PAUSED && task.scanTicks == 140, "leaving range pauses without losing progress");
            p.setPos(p.position().add(-8, 0, 0)); GhostService.update(p, ghost);
            check(ghost.phase() == GhostEntity.SCANNING, "returning restores active scan presentation");
            GhostService.request(p, GhostRequest.TOGGLE);
            check(!task.scanning && task.scanTicks == 140 && ghost.phase() == GhostEntity.RECALLING, "Tab recall pauses original ledger");
            check(ghost.previousPhase() == GhostEntity.SCANNING, "remote recall cannot reattach Ghost to the third-person hand");
            PatrolService.advanceScan(p, task, site, 100); check(task.scanTicks == 140, "recalled Ghost cannot keep advancing scan");
            PatrolService.interact(p, marker); var resumed = GhostService.current(p);
            check(resumed != ghost && ghost.isRemoved() && task.scanning, "resume during recall replaces rather than duplicates Ghost");
            PatrolService.advanceScan(p, task, site, 160); GhostService.update(p, resumed);
            check(task.progress == 1 && !task.scanning && resumed.phase() == GhostEntity.IDLE, "next scan point requires a new E interaction");
        } finally { GhostService.clear(p); marker.discard(); data.tasks.remove(p.getUUID()); data.sites.remove(site.id()); }
        h.succeed();
    }
    @GameTest(template = "empty") public static void clearingProjectionKeepsQuestButCancelsScanIntent(GameTestHelper h) {
        var p = player(h); var data = PatrolData.get(h.getLevel()); var at = p.blockPosition();
        var site = new PatrolData.Site(UUID.randomUUID(), at, at, at, at, at);
        var task = new PatrolData.Task(p.getUUID(), site.id(), 1); task.scanning = true; task.scanTicks = 80;
        data.tasks.put(p.getUUID(), task); data.sites.put(site.id(), site);
        try {
            var ghost = GhostService.summon(p); GhostService.clear(p);
            check(ghost.isRemoved() && data.tasks.get(p.getUUID()) == task && !task.scanning && task.scanTicks == 80,
                "death/logout/dimension cleanup must retain earned quest progress, not active scan intent");
        } finally { data.tasks.remove(p.getUUID()); data.sites.remove(site.id()); GhostService.clear(p); }
        h.succeed();
    }
    @GameTest(template = "empty") public static void scanHintsAndRequestsRespectTaskIdentityAndOrder(GameTestHelper h) {
        var p = player(h); var marker = station(h, 1, p.getUUID()); var data = PatrolData.get(h.getLevel());
        var at = marker.blockPosition();
        var site = new PatrolData.Site(marker.site, at.offset(8, 0, 0), at, at.offset(8, 0, 8), at, at);
        var task = new PatrolData.Task(p.getUUID(), site.id(), 1);
        data.sites.put(site.id(), site);
        try {
            check(GhostInteraction.action(p, marker, null) == GhostInteraction.Action.ACCEPT, "unassigned scan must explain missing patrol");
            data.tasks.put(p.getUUID(), task);
            marker.configure(site.id(), 1, 1, p.getUUID());
            check(GhostInteraction.action(p, marker, GhostInteraction.Context.server(p)) == GhostInteraction.Action.ORDER, "future point cannot offer E scan");
            GhostService.request(p, GhostRequest.INTERACT);
            check(!task.scanning && GhostService.current(p) == null, "out-of-order E must not summon or advance task");
            marker.configure(UUID.randomUUID(), 1, 0, p.getUUID());
            check(GhostInteraction.action(p, marker, GhostInteraction.Context.server(p)) == GhostInteraction.Action.OTHER, "site identity matters even at same coordinates");
            marker.configure(site.id(), 1, 0, p.getUUID());
            task.scanTicks = 140;
            check(GhostInteraction.action(p, marker, GhostInteraction.Context.server(p)) == GhostInteraction.Action.RESUME, "saved scan must offer resume");
            GhostService.clear(p); // Clear request cooldown before the next independent input.
            GhostService.request(p, GhostRequest.INTERACT);
            var ghost = GhostService.current(p); GhostService.update(p, ghost);
            check(task.scanning && ghost.scanTicks() == 140, "resume preserves authoritative progress");
            check(GhostInteraction.action(p, marker, GhostInteraction.Context.server(p)) == GhostInteraction.Action.SCANNING, "active scan is informational, not another start action");
            p.setPos(p.position().add(0, 0, 2));
            check(GhostInteraction.action(p, marker, GhostInteraction.Context.server(p)) == GhostInteraction.Action.RETURN, "range exit explains how to resume");
            task.progress = 1; task.scanning = false;
            check(GhostInteraction.action(p, marker, GhostInteraction.Context.server(p)) == GhostInteraction.Action.COMPLETE, "completed point does not offer scan again");
            var n = new CompoundTag(); marker.saveWithoutId(n);
            var copy = new PatrolStationEntity(EnemyEntities.PATROL_STATION.get(), h.getLevel()); copy.load(n);
            check(site.id().equals(copy.siteId()) && copy.scanIndex() == 0, "persisted station identity restores tracked metadata");
        } finally { GhostService.clear(p); marker.discard(); data.tasks.remove(p.getUUID()); data.sites.remove(site.id()); }
        h.succeed();
    }
    @GameTest(template = "empty") public static void creativeFullBagKeepsPendingReward(GameTestHelper h) {
        var p = player(h); p.setGameMode(GameType.CREATIVE);
        var d = PatrolData.get(h.getLevel()); var pos = p.blockPosition();
        var site = new PatrolData.Site(UUID.randomUUID(), pos, pos, pos, pos, pos);
        var task = new PatrolData.Task(p.getUUID(), site.id(), 1); task.complete = true; task.glimmer = 120;
        task.rewards.add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COPPER_INGOT, 2));
        d.sites.put(site.id(), site); d.tasks.put(p.getUUID(), task);
        try {
            for (int i = 0; i < 36; i++) p.getInventory().setItem(i, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE, 64));
            int before = com.atlanticpho.destiny2mod.workshop.Workshop.balance(p);
            PatrolService.claim(p, task);
            var drops=h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.LootItemEntity.class,p.getBoundingBox().inflate(3),e->p.getUUID().equals(e.getTarget()));
            check(!d.tasks.containsKey(p.getUUID())&&drops.size()==1,"full creative bag still ejects reward");
            var drop=drops.getFirst();drop.setNoPickUpDelay();drop.playerTouch(p);
            check(!drop.isRemoved()&&drop.getItem().getCount()==2,"creative mode must not delete full-bag ground reward");
            p.getInventory().setItem(8, net.minecraft.world.item.ItemStack.EMPTY);drop.playerTouch(p);
            check(drop.isRemoved()&&p.getInventory().getItem(8).getCount()==2&&com.atlanticpho.destiny2mod.workshop.Workshop.balance(p)==before,"creative touch delivers once; uncollected glimmer stays outside wallet");
            h.getLevel().getEntitiesOfClass(com.atlanticpho.destiny2mod.loot.GlimmerPickupEntity.class,p.getBoundingBox().inflate(3),e->p.getUUID().equals(e.owner())).forEach(e->e.discard());
        } finally { d.tasks.remove(p.getUUID()); d.sites.remove(site.id()); d.cooldowns.remove(p.getUUID()); }
        h.succeed();
    }
}
