package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.perk.PerkBallistics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;

/** Optional difficulty shields are assigned at spawn and saved with that encounter.
 * The infantry's existing synchronized Arc pool remains authoritative for Captains. */
public final class FallenElementShield {
    private final WeaponElement affinity;
    private final float max;
    float remaining;
    private int recharge;

    public FallenElementShield(WeaponElement affinity,float max){
        this.affinity=affinity;
        this.max=max;
        remaining=max;
    }
    public float fraction(){return remaining/max;}
    public void tick(){
        if(recharge>0)recharge--;
        else if(remaining<max)remaining=Math.min(max,remaining+max/160);
    }
    public void save(CompoundTag t){
        t.putFloat("ElementPool",remaining);
        t.putInt("ElementDelay",recharge);
    }
    public void read(CompoundTag t){
        float value=t.getFloat("ElementPool");
        remaining=Float.isFinite(value)?Math.clamp(value,0,max):0;
        recharge=Math.clamp(t.getInt("ElementDelay"),0,120);
    }
    private static boolean matches(WeaponElement element,DamageSource source){
        if(element==WeaponElement.ARC)return SourcePerkBridge.arcDamage(source);
        if(source instanceof ShotContext.GunDamageSource gun)return gun.element()==element;
        var skill=SkillElementCombat.sourceElement(source);
        return skill!=null&&SkillElementCombat.weaponElement(skill)==element;
    }
    public static float absorb(Mob unit,FallenElementShield pool,DamageSource source,float amount){
        if(unit.level().isClientSide||!Float.isFinite(amount)||amount<=0||
                source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return amount;
        if(pool!=null)pool.recharge=120;
        float before=pool==null?((FallenInfantryEntity)unit).shield():pool.remaining;
        if(before<=0)return amount;
        WeaponElement element=pool==null?WeaponElement.ARC:pool.affinity;
        boolean match=matches(element,source);
        float piercing=source instanceof ShotContext.GunDamageSource gun
                &&PerkBallistics.armorPiercing(gun.shot().weaponSnapshot())?1.05f:1;
        float cost=SourcePerkBridge.shieldDamage(source,unit,amount)*piercing*(match?2:1);
        if(!Float.isFinite(cost)||cost<=0)return amount;
        float absorbed=Math.min(before,cost),after=before-absorbed;
        if(pool==null)((FallenInfantryEntity)unit).shieldRemaining(after);
        else pool.remaining=after;
        if(unit instanceof FallenInfantryEntity f)f.ward.hit(FallenWard.ARC,after==0,match,source);
        else if(unit instanceof ShankEntity s){s.ward.hit(FallenWard.SOLAR,after==0,match,source);s.syncWard();}
        else if(unit instanceof FallenUnitEntity e){e.ward.hit(FallenWard.VOID,after==0,match,source);e.syncWard();}
        else if(unit instanceof com.atlanticpho.destiny2mod.enemy.cabal.CabalEntity c){c.ward.hit(FallenWard.SOLAR,after==0,match,source);c.syncWard();}
        SourcePerkBridge.shieldHit(unit,source,absorbed,before,after,element,false);
        if(after==0){
            var level=unit.level();
            if(match&&source.getEntity() instanceof ServerPlayer owner){
                // Secondary damage does not recursively detonate elemental shields.
                var splash=level.damageSources().indirectMagic(unit,owner);
                for(var other:level.getEntitiesOfClass(Mob.class,unit.getBoundingBox().inflate(4),
                        o->o!=unit&&o.isAlive()&&unit.isAlliedTo(o)&&owner.canAttack(o)&&unit.distanceToSqr(o)<16)){
                    if(unit.hasLineOfSight(other))other.hurt(splash,10*(1-unit.distanceTo(other)/5));
                }
            }
        }
        return amount*(1-absorbed/cost);
    }
}