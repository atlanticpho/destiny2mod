package com.atlanticpho.destiny2mod.client.model.papi;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;

/** 与 TACZ com.tacz.guns.client.model.papi.PapiManager 逐字一致（1.21.1 无 @OnlyIn）。 */
public final class PapiManager {
    private static final Map<String, Function<ItemStack, String>> PAPI = Maps.newHashMap();

    public static void addPapi(String textKey, Function<ItemStack, String> function) {
        textKey = "%" + textKey + "%";
        PAPI.put(textKey, function);
    }

    public static String getTextShow(String textKey, ItemStack stack) {
        String text = I18n.get(textKey);
        for (Map.Entry<String, Function<ItemStack, String>> entry : PAPI.entrySet()) {
            String placeholder = entry.getKey();
            if(!text.contains(placeholder))continue;
            String data = entry.getValue().apply(stack);
            text = text.replace(placeholder, data);
        }
        return text;
    }

    static {
        PapiManager.addPapi("player_name", new PlayerNamePapi());
        PapiManager.addPapi("ammo_count", new AmmoCountPapi());
    }
}
