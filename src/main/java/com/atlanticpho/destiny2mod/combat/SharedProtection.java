package com.atlanticpho.destiny2mod.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.*;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.commons.lang3.mutable.MutableFloat;

/** Caps the existing enchantment layer once; does not change enchantment acquisition or levels. */
public final class SharedProtection {
    public static final double GENERAL_CAP = .30;
    public static final double SHARED_CAP = .80;

    public static float apply(ServerLevel level, LivingEntity entity, DamageSource source, float originalEpf, float general) {
        if (!(entity instanceof Player) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.BYPASSES_ENCHANTMENTS)
            || source.is(DamageTypeTags.BYPASSES_EFFECTS)) return originalEpf;
        double rawGeneral = Math.max(0, general);
        double other = Math.max(0, originalEpf - rawGeneral);
        double enchantmentReduction = Math.min(SHARED_CAP, (other + Math.min(rawGeneral, GENERAL_CAP * 25)) / 25);
        var event = new SharedProtectionEvent(entity, source, enchantmentReduction);
        NeoForge.EVENT_BUS.post(event);
        return (float) (capCombined(event.getCombinedReduction()) * 25);
    }

    public static double capCombined(double reduction) {
        return Double.isFinite(reduction) ? Math.clamp(reduction, 0, SHARED_CAP) : 0;
    }

    private SharedProtection() {}
}
