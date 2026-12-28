package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Actual client tracking and synchronized source identity request residency.
 * No render/tick scan, guessed delay or common-side client dependency. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class ProjectileEffectRequests {
    private ProjectileEffectRequests(){}
    public static void received(Entity entity){
        if(entity instanceof com.atlanticpho.destiny2mod.perk.MiniScreeb)MiniScreebRenderer.tracked();
        else if(entity instanceof MountaintopGrenade projectile)WeaponResourcePreparation.requestEffects(projectile.gunId());
        else if(entity instanceof GuardianSkillProjectileEntity projectile)WeaponResourcePreparation.requestSkillEffects(projectile.inventoryHash());
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){
        NativePerkParticles.tickFields();
    }
    @SubscribeEvent public static void tracking(EntityJoinLevelEvent event){
        if(event.getLevel().isClientSide())received(event.getEntity());
    }
}
