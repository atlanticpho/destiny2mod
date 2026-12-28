package com.atlanticpho.destiny2mod.combat;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Explicit Stasis keyword identity. A movement penalty or powder snow alone
 * cannot establish it. Other mods opt in through the effect tag, not name guesses.
 * The movement modifier follows vanilla Slowness; it is an MC adapter, not the
 * original Stasis stack/strength/ability formula. Duration and level belong to
 * the actual producer (including the standard /effect command).
 */
public final class StasisStatusEffects {
    private StasisStatusEffects() {}
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "destiny2mod");
    public static final net.neoforged.neoforge.registries.DeferredHolder<MobEffect, MobEffect> SLOW =
        EFFECTS.register("stasis_slow", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x7299D9) {}
            .addAttributeModifier(Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath("destiny2mod", "stasis_slow"),
                -.15F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    public static final TagKey<MobEffect> SLOWED = TagKey.create(Registries.MOB_EFFECT,
        ResourceLocation.fromNamespaceAndPath("destiny2mod", "stasis_slow"));
    public static void register(IEventBus bus) { EFFECTS.register(bus); }
    public static boolean slowed(LivingEntity target) {
        return target.getActiveEffects().stream().anyMatch(effect -> effect.getDuration() != 0
            && effect.getEffect().is(SLOWED));
    }
}
