package com.atlanticpho.destiny2mod.workshop;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.world.item.ItemStack;

/** A separate challenge: mastery kills before installation do not count retroactively. */
public final class Catalyst {
    private static final net.minecraft.resources.ResourceLocation SWEET_BUSINESS = net.minecraft.resources.ResourceLocation.parse("destiny2_gunpack:weapon_1345867570");
    public static boolean compatible(ItemStack stack) {
        var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        return gun!=null&&(SWEET_BUSINESS.equals(gun.getGunId(stack))
            ||com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.isEffigy(stack));
    }
    public static String materialId(ItemStack stack) {return com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.isEffigy(stack)?"ruinous_effigy_catalyst":"sweetbusiness_catalyst";}
    public static int progress(ItemStack stack) { return Math.max(0, stack.getOrDefault(ModDataComponents.CATALYST_KILLS.get(), 0)); }
    public static int goal(ItemStack stack) { return Math.max(1, stack.getOrDefault(ModDataComponents.CATALYST_GOAL.get(), WorkshopRules.server.catalystKills())); }
    public static boolean installed(ItemStack stack) { return compatible(stack) && stack.has(ModDataComponents.CATALYST_GOAL.get()); }
    public static boolean active(ItemStack stack) { return installed(stack) && stack.getOrDefault(ModDataComponents.CATALYST_ACTIVE.get(), false); }
    public static void onKill(ItemStack original, ShotContext shot) {
        if (!installed(original) || !installed(shot.weaponSnapshot()) || active(original)) return;
        original.set(ModDataComponents.CATALYST_KILLS.get(), (int) Math.min(goal(original), (long) progress(original) + 1));
    }
    public static float flinch(ItemStack stack, long spinMillis, long lastShotMillis, long nowMillis) {
        if (com.atlanticpho.destiny2mod.perk.SourceEffigyCatalyst.isEffigy(stack) || !active(stack) || nowMillis < lastShotMillis || nowMillis - lastShotMillis > 350) return 1;
        var data = com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(stack).orElse(null);
        if (data == null || data.getSpinUp() == null || spinMillis < Math.max(1L, (long) (data.getSpinUp().getTime() * 1000f))) return 1;
        return Math.clamp(stack.getOrDefault(ModDataComponents.CATALYST_FLINCH.get(), .5f), 0f, 1f);
    }
    public static float flinch(net.minecraft.world.entity.LivingEntity owner,ItemStack stack,long lastShotMillis,long nowMillis){
        var profile=com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.profile(stack);
        if(profile==null)return flinch(stack,owner.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get()),lastShotMillis,nowMillis);
        if(!active(stack)||nowMillis<lastShotMillis||nowMillis-lastShotMillis>350
            ||com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.fraction(owner,stack)<1)return 1;
        return Math.clamp(stack.getOrDefault(ModDataComponents.CATALYST_FLINCH.get(),.5f),0f,1f);
    }
}
