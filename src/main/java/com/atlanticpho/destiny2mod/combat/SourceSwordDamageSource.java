package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.perk.ExoticSwordEffects;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

/** MC shield-piercing adapter for an accepted sword action. Keeps the shared
 * gun element and ShotContext attribution. This is not a Champion barrier
 * implementation, armor bypass, shield disable, or immunity bypass. */
public final class SourceSwordDamageSource extends ShotContext.GunDamageSource {
    private final boolean shieldPiercing;

    public SourceSwordDamageSource(DamageSource original, ShotContext shot) {
        super(original, shot, false);
        shieldPiercing = ExoticSwordEffects.shieldPiercing(shot.weaponSnapshot());
    }

    @Override public boolean is(TagKey<DamageType> tag) {
        return shieldPiercing && tag.equals(DamageTypeTags.BYPASSES_SHIELD) || super.is(tag);
    }
}
