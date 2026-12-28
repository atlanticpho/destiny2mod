package com.atlanticpho.destiny2mod.ability;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Source-specific timers are synchronized by vanilla, without applying glow
 * to the target or changing its visibility for any other observer. */
public final class VoidStatusEffects {
    private static final DeferredRegister<MobEffect> EFFECTS=DeferredRegister.create(Registries.MOB_EFFECT,"destiny2mod");
    public static final Holder<MobEffect> SIGHT=effect("void_truesight"),DOMINANCE=effect("void_domineering"),PROWL=effect("void_prowl");
    private static Holder<MobEffect> effect(String name){
        return EFFECTS.register(name,()->new MobEffect(MobEffectCategory.BENEFICIAL,0x9561cb){});
    }
    public static void register(IEventBus bus){EFFECTS.register(bus);}
    private VoidStatusEffects(){}
}
