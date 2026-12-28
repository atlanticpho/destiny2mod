package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.perk.SourceExpandedPerks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Award only the health actually restored after the host's heal hooks. */
public final class SourceHealing {
    private SourceHealing(){}
    public static void heal(LivingEntity healer,LivingEntity target,float amount){
        float before=target.getHealth();
        target.heal(amount);
        if(target instanceof ServerPlayer player&&target.getHealth()>before)
            SourceExpandedPerks.healedBy(player,healer);
    }
}
