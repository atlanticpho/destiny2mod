package com.atlanticpho.destiny2mod.light;

import net.minecraft.world.entity.player.Player;

/** 玩家光等上限（里程碑）的读写封装，底层存储在 Attachment 中。 */
public final class PlayerLightData {
    public static int getCap(Player player) {
        return player.getData(ModAttachmentTypes.PLAYER_LIGHT_CAP);
    }

    public static void setCap(Player player, int value) {
        player.setData(ModAttachmentTypes.PLAYER_LIGHT_CAP, value);
    }
}
