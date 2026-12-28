package com.atlanticpho.destiny2mod.difficulty;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.light.LightLevelCalculator;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 玩家历史最高光等追踪（整合设计方案 Phase 5）。
 * 每 5 秒更新一次；敌人生成时读取「2 个游戏日（48000 tick）内的历史最高光等」。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class PlayerHighLightTracker {

    private PlayerHighLightTracker() {}

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 100 != 0) return; // 每 100 tick（5 秒）更新一次
        int light = LightLevelCalculator.computeLightLevel(sp);
        int high = sp.getData(ModAttachmentTypes.PLAYER_HIGH_LIGHT.get());
        long now = sp.level().getGameTime();
        long recorded = sp.getData(ModAttachmentTypes.PLAYER_HIGH_LIGHT_TIME.get());
        if (light >= high || recorded < 0 || recorded > now || now - recorded > DifficultyConfig.highLightWindowTicks()) {
            sp.setData(ModAttachmentTypes.PLAYER_HIGH_LIGHT.get(), light);
            sp.setData(ModAttachmentTypes.PLAYER_HIGH_LIGHT_TIME.get(), now);
        }
    }

    /** 读取玩家在窗口期内（默认 2 个游戏日）的历史最高光等；过期或无记录则用当前光等。 */
    public static int getBestLight(Player player, Level level) {
        int high = player.getData(ModAttachmentTypes.PLAYER_HIGH_LIGHT.get());
        long highTime = player.getData(ModAttachmentTypes.PLAYER_HIGH_LIGHT_TIME.get());
        if (high > 0 && highTime >= 0 && highTime <= level.getGameTime() && (level.getGameTime() - highTime) <= DifficultyConfig.highLightWindowTicks()) {
            return high;
        }
        return LightLevelCalculator.computeLightLevel(player);
    }
}
