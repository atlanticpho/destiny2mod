package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.sanctuary.*;
import com.atlanticpho.destiny2mod.sanctuary.quest.*;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Tests the actual NPC/network gateway, rather than granting permission through QuestService. */
@GameTestHolder("destiny2mod_quests")
@PrefixGameTestTemplate(false)
public final class SanctuaryVendorGatewayTests {
    @GameTest(template="empty", timeoutTicks=30)
    public static void vendorInteractionOwnsAcceptanceAndRemoteJournalCannotClaim(GameTestHelper helper) {
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "VendorGateway"));
        player.setGameMode(GameType.SURVIVAL);
        var origin = Vec3.atCenterOf(helper.absolutePos(new BlockPos(2, 3, 2)));
        player.setPos(origin);
        var npc = SanctuaryNpcRegistry.TYPES.get("zavala").get().create(helper.getLevel());
        npc.setPos(origin.add(1, 0, 0));
        helper.getLevel().addFreshEntity(npc);
        try {
            var account = QuestSavedData.get(helper.getLevel()).account(player.getUUID());
            SanctuaryVendorService.action(player, new SanctuaryVendorPacket.Action(npc.getId(), "zavala", "zavala_clear", "accept"));
            check(account.tasks.isEmpty(), "An unsolicited action cannot meet or accept from a vendor");
            npc.interact(player, InteractionHand.MAIN_HAND);
            check(QuestService.hasMet(player, "zavala"), "Actual NPC interaction opens the vendor session");
            SanctuaryVendorService.action(player, new SanctuaryVendorPacket.Action(npc.getId(), "shaxx", "shaxx_melee", "accept"));
            check(account.tasks.values().stream().noneMatch(t -> t.definition.id().equals("shaxx_melee")), "Mismatched vendor cannot accept a task");
            player.setPos(origin.add(30, 0, 0));
            SanctuaryVendorService.action(player, new SanctuaryVendorPacket.Action(npc.getId(), "zavala", "zavala_clear", "accept"));
            check(account.tasks.values().stream().noneMatch(t -> t.definition.id().equals("zavala_clear")), "Moving away invalidates exchange permission");
            player.setPos(origin);
            SanctuaryVendorService.action(player, new SanctuaryVendorPacket.Action(npc.getId(), "zavala", "zavala_clear", "accept"));
            check(account.tasks.values().stream().anyMatch(t -> t.definition.id().equals("zavala_clear")), "Nearby correct vendor accepts the task");
            var pending = new java.util.ArrayList<net.minecraft.world.item.ItemStack>();
            pending.add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
            account.rankRewards.put("zavala", pending);
            SanctuaryVendorService.action(player, new SanctuaryVendorPacket.Action(-1, "", "", "journal"));
            SanctuaryVendorService.action(player, new SanctuaryVendorPacket.Action(-1, "zavala", "rank_rewards", "claim"));
            check(pending.size() == 1, "Remote journal cannot claim physical rewards");
        } finally {
            SanctuaryVendorService.action(player, new SanctuaryVendorPacket.Action(-1, "", "", "close"));
            QuestSavedData.get(helper.getLevel()).accounts.remove(player.getUUID());
            npc.discard();
        }
        helper.succeed();
    }
    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
    private SanctuaryVendorGatewayTests() {}
}
