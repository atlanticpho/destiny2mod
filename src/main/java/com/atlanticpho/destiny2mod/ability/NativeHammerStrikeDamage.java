package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;

/** Hammer Strike's own impact identity. The selected C326A3 Work27 references
 * C3750D/3F70. MC health8/5, cone and physical-contact scheduling stay adapters;
 * locating that source event does not establish its complete native query. */
public final class NativeHammerStrikeDamage {
    public static final long INVENTORY_HASH=852252788L;
    public enum Role { PRIMARY, BEHIND_CONE }
    public record Event(Role role,long cast,long tick) {
        public int sequence(){return 0x80C326A3;}
        public int work(){return 3;}
        public int component(){return 0x80C3750D;}
    }
    public record Seen(int target,Event event,float before,float after,boolean accepted) {}

    public static boolean contact(ServerPlayer owner,long cast,LivingEntity primary,Vec3 from,Vec3 direction){
        var p=Objects.requireNonNull(NativeMeleeGameplay.profile(INVENTORY_HASH));
        if(cast<=0||!MeleeCombat.enemy(owner,primary))return false;
        // Take the complete occlusion snapshot before a damage callback can
        // remove terrain/actors and change the cone's recipients.
        var secondary=new ArrayList<LivingEntity>();var m=p.mechanics();Vec3 point=primary.getBoundingBox().getCenter();
        double cosine=Math.cos(Math.toRadians(m.coneDegrees()));
        for(var target:owner.level().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(point,2.0*m.coneReach(),2.0*m.coneReach(),2.0*m.coneReach()),t->t!=primary&&MeleeCombat.enemy(owner,t))){
            Vec3 delta=target.getBoundingBox().getCenter().subtract(point);double distance=delta.length();
            if(distance>1e-6&&distance<=m.coneReach()&&delta.normalize().dot(direction)>=cosine&&MeleeCombat.visible(owner,point,target.getBoundingBox().getCenter()))secondary.add(target);
        }
        boolean accepted=hit(owner,primary,new Event(Role.PRIMARY,cast,owner.level().getGameTime()),p.payload().directDamage());
        if(!accepted)return false;
        SkillElementCombat.apply(owner,primary,p.payload(),from);
        for(var target:secondary)if(hit(owner,target,new Event(Role.BEHIND_CONE,cast,owner.level().getGameTime()),m.coneDamage()))SkillElementCombat.apply(owner,target,p.payload(),point);
        if(!primary.isAlive())SkillElementCombat.ignite(owner,primary,ArmorStat.MELEE);
        return true;
    }
    private static boolean hit(ServerPlayer owner,LivingEntity target,Event event,float amount){
        float before=target.getHealth();boolean accepted=SkillElementCombat.hurt(owner,target,ArmorStat.MELEE,GuardianElement.SOLAR,amount,owner,event);

        return accepted;
    }
    private NativeHammerStrikeDamage(){}
}
