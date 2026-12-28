package com.atlanticpho.destiny2mod.registry;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 与 TACZ com.tacz.guns.init.ModSounds 一致（1.21.1 适配，命名空间用本项目 MODID）。
 */
public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Destiny2Mod.MODID);
    public static final DeferredHolder<SoundEvent, SoundEvent> GUN = SOUNDS.register("gun",
        () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "gun")));
    public static final DeferredHolder<SoundEvent, SoundEvent> TARGET_HIT = SOUNDS.register("target_block_hit",
        () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "target_block_hit")));
}
