package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;

/** Selected Swarm contact-region delivery, separate from direct-hit payloads.
 * Source Work16 C8/25A3FBC0 live producer remains unknown: callers must pass an
 * explicitly named MC scale. Maximum damage/scorch and LOS are MC adapters.
 * This does not alter acquisition, steering, nine children or visual resources. */
public final class NativeSwarmGrenadeDamage {
    public record Attempt(int child,int target,int work,double distanceSource,double radiusSource,float weight,boolean accepted,long tick,int directContactTarget){}
    private static final Set<Entity> CONTACTED=Collections.newSetFromMap(new WeakHashMap<>());

    public static int contact(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,
            Vec3 point,Vec3 normal,Entity projectile,double explicitMcQueryScale){
        return contact(owner,profile,cast,point,normal,projectile,null,explicitMcQueryScale);
    }
    /** The actual swept hit recipient is diagnostic context, not the set of
     * damage recipients. A block hit supplies null; the region remains real. */
    public static int contact(ServerPlayer owner,NativeGrenadeGameplay.Profile profile,long cast,
            Vec3 point,Vec3 normal,Entity projectile,Entity directContact,double explicitMcQueryScale){
        if(profile.inventoryHash()!=3199702642L||!profile.behaviour().equals("swarm"))throw new IllegalArgumentException("Actual Swarm event identity required");
        if(!(projectile instanceof GuardianSkillProjectileEntity child)||!child.isDerivedProjectile()
                ||child.inventoryHash()!=3199702642L||child.castIdentity()!=cast||child.getOwner()!=owner)
            throw new IllegalArgumentException("Actual paid Swarm child contact required");
        // Validate before consuming the actual one-shot contact identity.
        int work=NativeSwarmDamagePolicy.selectWork(NativeSwarmDamagePolicy.ORDINARY_MC);
        double radius=NativeSwarmDamagePolicy.sourceRadius(work,explicitMcQueryScale);
        double queryRadius=radius/NativeSwarmDamagePolicy.SOURCE_UNITS_PER_BLOCK;
        var eye=point.add(normal.scale(.08));
        if(!CONTACTED.add(projectile))return 0;
        int acceptedCount=0;
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,2.0*queryRadius,2.0*queryRadius,2.0*queryRadius),t->MeleeCombat.enemy(owner,t))){
            double distance=Math.sqrt(target.getBoundingBox().distanceToSqr(point))*NativeSwarmDamagePolicy.SOURCE_UNITS_PER_BLOCK;
            float weight=NativeSwarmDamagePolicy.weightAtRadius(work,distance,radius);
            boolean accepted=false;
            if(weight>0&&MeleeCombat.visible(owner,eye,target.getBoundingBox().getCenter())){
                // Preserve finite-source-child delivery through Minecraft's
                // shared hurt cooldown; each separate child can contribute.
                int previous=target.invulnerableTime;target.invulnerableTime=0;
                try{accepted=NativeSolarGrenadeDamage.hit(owner,target,profile.inventoryHash(),cast,profile.damage()*weight,projectile);}
                finally{if(!accepted)target.invulnerableTime=previous;}
                if(accepted){acceptedCount++;if(profile.scorchStacks()>0)SkillElementCombat.scorch(owner,target,profile.scorchStacks(),ArmorStat.GRENADE);}
            }

        }
        return acceptedCount;
    }
    private NativeSwarmGrenadeDamage(){}
}
