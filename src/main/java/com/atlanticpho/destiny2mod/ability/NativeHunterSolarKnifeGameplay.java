package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.network.HunterSolarKnifeLifecyclePacket;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

/** Selected knife collision owns its direct event and actual source endpoint.
 * C37B88 is legitimately shared by all three2AA1+240 actor references; its only
 * Work0 is not fabricated into a world explosion. Existing MC hit statuses stay. */
public final class NativeHunterSolarKnifeGameplay {
    public static boolean projectileImpact(GuardianSkillProjectileEntity projectile,Entity direct,Vec3 point){
        long hash=projectile.inventoryHash();if(!HunterSolarKnifeLifecyclePacket.owns(hash))return false;
        if(!(projectile.getOwner()instanceof ServerPlayer owner))return true;var profile=NativeMeleeGameplay.profile(hash);if(profile==null||!owner.isAlive()||owner.isRemoved()||owner.serverLevel()!=projectile.level()||!GuardianPlayerInstances.canPublish(owner))return true;
        NativeHunterSolarKnifeEvents.contact(projectile,point);
        if(direct instanceof LivingEntity target&&MeleeCombat.enemy(owner,target)&&profile.payload().directDamage()>0){
            boolean precise=hash==4016776975L&&point.y>=target.getY()+target.getBbHeight()*.75;float damage=profile.payload().directDamage()*(precise?1.5f:1);
            boolean multi=hash==4016776972L;int prior=target.invulnerableTime;if(multi)target.invulnerableTime=0; // Preserve the existing bounded MC three-knife interface.
            try{if(NativeHunterSolarKnifeDamage.direct(owner,hash,projectile.castIdentity(),target,damage,projectile,precise)){
                var velocity=projectile.getDeltaMovement();var origin=velocity.lengthSqr()>1e-10?point.subtract(velocity.normalize().scale(.2)):point;
                SkillElementCombat.apply(owner,target,profile.payload(),origin);NativeMeleeGameplay.projectileHit(projectile,target,point);
                if(precise&&!target.isAlive()){owner.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);GuardianAbilities.sync(owner);}
            }}finally{if(multi)target.invulnerableTime=Math.max(prior,target.invulnerableTime);}
        }
        return true;
    }
    private NativeHunterSolarKnifeGameplay(){}
}
