package com.atlanticpho.destiny2mod.armor;

import net.minecraft.resources.ResourceLocation;

/** Distinct temporary material routing; replace this boundary with class-specific supplied assets. */
public final class ArmorVisuals {
    private static final ResourceLocation[] IRON=layers("iron"),CHAIN=layers("chainmail"),GOLD=layers("gold");
    private static ResourceLocation[] layers(String name){
        String prefix="textures/models/armor/"+name+"_layer_";
        return new ResourceLocation[]{ResourceLocation.withDefaultNamespace(prefix+"1.png"),ResourceLocation.withDefaultNamespace(prefix+"2.png")};
    }
    public static ResourceLocation texture(GuardianClass clazz,boolean inner){
        var layers=switch(clazz){case TITAN->IRON;case HUNTER->CHAIN;case WARLOCK->GOLD;};
        return layers[inner?1:0];
    }
}
