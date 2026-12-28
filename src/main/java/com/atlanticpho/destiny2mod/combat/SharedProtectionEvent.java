package com.atlanticpho.destiny2mod.combat;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;

/** Per-hit bridge for future approved armor resistance mods. No new mod strengths are invented here.
 * Providers report the combined enchantment/mod reduction; the caller enforces the shared 80% cap.
 * Providers must not also multiply damage in another event. Sets, skills and potions are independent.
 */
public final class SharedProtectionEvent extends Event {
    private final LivingEntity entity;
    private final DamageSource source;
    private final double enchantmentReduction;
    private double combinedReduction;

    public SharedProtectionEvent(LivingEntity entity, DamageSource source, double enchantmentReduction) {
        this.entity = entity;
        this.source = source;
        this.enchantmentReduction = enchantmentReduction;
        this.combinedReduction = enchantmentReduction;
    }
    public LivingEntity getEntity() { return entity; }
    public DamageSource getSource() { return source; }
    public double getEnchantmentReduction() { return enchantmentReduction; }
    public double getCombinedReduction() { return combinedReduction; }
    public void setCombinedReduction(double reduction) {
        if (!Double.isFinite(reduction) || reduction < 0) throw new IllegalArgumentException("Invalid protection reduction");
        combinedReduction = reduction;
    }
}
