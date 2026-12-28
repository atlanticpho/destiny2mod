package com.atlanticpho.destiny2mod.event;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 手持枪械时禁止左键破坏/攻击方块（TACZ 同款行为：枪械主手时左键 exclusively 用于射击）。
 * - LeftClickBlock：客户端阻止挖掘进度启动，服务端阻止破坏判定（双侧都 cancel）。
 * - BlockEvent.BreakEvent：服务端兜底（防止其他模组/边缘路径绕过）。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class GunBlockBreakGuard {
    private GunBlockBreakGuard() {
    }

    private static boolean isHoldingGun(Player player) {
        return player != null && IGun.getIGunOrNull(player.getItemInHand(InteractionHand.MAIN_HAND)) != null;
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (isHoldingGun(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (isHoldingGun(event.getPlayer())) {
            event.setCanceled(true);
        }
    }
}
