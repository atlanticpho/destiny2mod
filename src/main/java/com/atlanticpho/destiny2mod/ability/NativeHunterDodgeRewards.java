package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.armor.ArmorEffects;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.armor.ArmorStatRules;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;

/** Called only by the existing real Gambler dodge reward tick after its enemy
 * and line-of-sight check. Radius/timing remain that explicit MC adapter. */
public final class NativeHunterDodgeRewards {
    /** MC adapter: use the same 0..100 recovery curve as ordinary cooldowns.
     * At 100, a nearby roll or a Combination Blow kill returns a full charge. */
    static int arcTicks(ServerPlayer player,ArmorStat stat,int period,boolean boosted){
        double recovery=1+ArmorStatRules.low(ArmorEffects.value(player,stat));
        return (int)Math.round(period*(boosted?.5:.25)*recovery);
    }
    static void arcRefund(ServerPlayer player,boolean near){
        var entry=NativeMeleeAnimations.selected(player);
        var profile=entry==null?null:NativeMeleeGameplay.profile(entry.inventoryHash());
        int period=profile==null?ArcAbilityRules.MELEE_COOLDOWN:profile.cooldownTicks();
        NativeMeleeGameplay.refundTicks(player,arcTicks(player,ArmorStat.MELEE,period,near));
    }
    static void grant(ServerPlayer player){
        if(player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=GuardianClass.HUNTER)return;
        var selected=NativeMeleeAnimations.selected(player);
        var profile=selected==null?null:NativeMeleeGameplay.profile(selected.inventoryHash());
        if(profile!=null)NativeMeleeGameplay.restoreOneCharge(player,profile);
        else player.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
        GuardianAbilities.sync(player);
    }
    private NativeHunterDodgeRewards(){}
}
