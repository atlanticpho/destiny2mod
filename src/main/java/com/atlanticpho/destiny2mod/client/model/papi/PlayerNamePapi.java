package com.atlanticpho.destiny2mod.client.model.papi;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.client.model.papi.PlayerNamePapi 逐字一致。 */
public class PlayerNamePapi implements Function<ItemStack, String> {
    public static final String NAME = "player_name";

    @Override
    public String apply(ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            return player.getName().getString();
        }
        return "";
    }
}
