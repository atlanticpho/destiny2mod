package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;

/** Knife-owned events. MC health and native actor-category mapping are separate. */
public final class NativeProximityKnifeDamage {
    public enum Kind {
        DIRECT(0x80C34640,-1,0x80C3463D),
        CONDITIONAL_DIRECT(0x80C34640,-1,0x80C3463F),
        REGION(0x80C3E53D,0,0x80C3526F);
        public final int source,work,component;
        Kind(int source,int work,int component){this.source=source;this.work=work;this.component=component;}
    }
    public record Event(Kind kind,long cast,long tick,int work){}
    public record Attempt(int target,double distanceSource,float weight,boolean accepted,long tick){}

    public static boolean direct(ServerPlayer owner,long cast,LivingEntity target,float damage,Entity carrier){
        return SkillElementCombat.hurt(owner,target,ArmorStat.MELEE,GuardianElement.SOLAR,damage,carrier,
            new Event(Kind.DIRECT,cast,owner.level().getGameTime(),-1));
    }
    private record Pending(LivingEntity target,float weight){}
    public static int region(ServerPlayer owner,NativeMeleeGameplay.Profile profile,long cast,Vec3 point,
            Vec3 normal,Entity carrier,double explicitMcQueryScale){
        if(profile.inventoryHash()!=4016776973L||!Double.isFinite(explicitMcQueryScale)||explicitMcQueryScale<=0)
            throw new IllegalArgumentException("Actual Proximity Knife and explicit positive MC query scale required");
        double radius=NativeProximityKnifeSourcePolicy.REGION_RADIUS_SOURCE*explicitMcQueryScale/NativeProximityKnifeSourcePolicy.SOURCE_UNITS_PER_BLOCK;
        var pending=new ArrayList<Pending>();var eye=point.add(normal.scale(.08));
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,2.0*radius,2.0*radius,2.0*radius),t->MeleeCombat.enemy(owner,t))){
            var bounds=target.getBoundingBox();
            double squared=bounds.distanceToSqr(point);
            if(squared>radius*radius)continue;
            float weight=NativeProximityKnifeDamageCurves.sample((float)(Math.sqrt(squared)/radius),0).x();
            if(weight>0&&MeleeCombat.visible(owner,eye,bounds.getCenter()))pending.add(new Pending(target,weight));
        }
        int accepted=0;
        // Source Work0/1 are mutually exclusive. Ordinary hostile MC Living
        // uses the explicit Work0 interface. No original actor kind is assigned;
        // C3A589/native kind40000 recipients remain an independent input boundary.
        for(var row:pending){boolean hit=SkillElementCombat.hurt(owner,row.target,ArmorStat.MELEE,GuardianElement.SOLAR,
                profile.payload().splashDamage()*row.weight,carrier,new Event(Kind.REGION,cast,owner.level().getGameTime(),0));
            if(hit){accepted++;NativeProximityKnifeEvents.regionTarget(owner,cast,row.target,row.target.getBoundingBox().getCenter());}

        }

        return accepted;
    }
    private NativeProximityKnifeDamage(){}
}
