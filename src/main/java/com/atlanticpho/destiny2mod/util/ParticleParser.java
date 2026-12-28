package com.atlanticpho.destiny2mod.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * 与 TACZ com.tacz.guns 内部 ParticleArgument 用法一致。
 * 1.21.1 适配：ParticleArgument.getParticle(StringReader, HolderLookup) 已移除（改为 CommandContext 版），
 * 本工具仅支持无参数粒子（数据包中如 "minecraft:smoke"）。带参数粒子（如 minecraft:dust ...）未移植。
 */
public final class ParticleParser {
    public static ParticleOptions parseParticle(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        if (id == null) {
            return null;
        }
        ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(id);
        return type instanceof net.minecraft.core.particles.SimpleParticleType simple ? simple : null;
    }
}
