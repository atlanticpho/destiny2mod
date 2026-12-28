package com.atlanticpho.destiny2mod.client.resource.serialize;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.JsonOps;
import java.lang.reflect.Type;
import net.minecraft.world.item.ItemStack;

/**
 * 与 TACZ com.tacz.guns.client.resource.serialize.ItemStackSerializer 语义一致。
 * 1.21.1 适配：NeoForge 的 CraftingHelper.getItemStack 已移除，改用 ItemStack.CODEC + JsonOps。
 */
public class ItemStackSerializer implements JsonDeserializer<ItemStack> {
    @Override
    public ItemStack deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (json.isJsonObject()) {
            return ItemStack.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> {
                    throw new JsonParseException(error);
                })
                .orElse(ItemStack.EMPTY);
        }
        throw new JsonSyntaxException("Expected " + json + " to be a ItemStack because it's not an object");
    }
}
