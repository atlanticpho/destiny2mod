package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;

/** Explicit MC action. No cosmetic identity or animation is inferred from the damage. */
public final class VoidFinisher {
    public static final int REQUEST=10;
    static final long OBSCURITY=2661180602L,CESSATION=3854948620L;
    private static final class Strike extends DamageSource {
        Strike(ServerPlayer p){super(p.damageSources().indirectMagic(p,p).typeHolder(),p,p);}
    }
    static boolean combatant(ServerPlayer p,Mob m){
        return MeleeCombat.enemy(p,m)&&m.isAttackable()&&(m instanceof Enemy||m.getTarget()==p);
    }
    public static boolean withinThreshold(Mob mob){
        return mob.isAlive()&&mob.getMaxHealth()<=100&&mob.getHealth()<=Math.min(12,mob.getMaxHealth()*.2f);
    }
    static boolean isStrike(DamageSource src){return src instanceof Strike;}
    static void request(ServerPlayer p){
        if((VoidPassives.active(p)==null&&ArcPassives.active(p)==null&&!ArmorModEvents.finisherEquipped(p))||!VoidGrenadeCharge.free(p)||p.swinging)return;
        var eye=p.getEyePosition();
        var end=eye.add(p.getLookAngle().scale(3));
        Mob target=null;
        double best=Double.POSITIVE_INFINITY;
        for(var entity:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(eye,end).inflate(.1),
            e->e!=p&&e.isAlive()&&!e.isSpectator()&&e.isPickable())){
            var box=entity.getBoundingBox();
            var hit=box.contains(eye)?eye:box.clip(eye,end).orElse(null);
            if(hit==null||eye.distanceToSqr(hit)>=best)continue;
            best=eye.distanceToSqr(hit);
            target=entity instanceof Mob mob&&combatant(p,mob)&&MeleeCombat.visible(p,eye,hit)?mob:null;
        }
        if(target==null||!withinThreshold(target))return;
        if(target.hurt(new Strike(p),16)){
            ArmorModEvents.beginFinisher(p);
            p.swing(net.minecraft.world.InteractionHand.MAIN_HAND,true);
            p.resetAttackStrengthTicker();
        }
    }
    static void killed(ServerPlayer owner,LivingEntity victim,DamageSource source,GuardianLoadout l){
        if(!(source instanceof Strike))return;
        if(l.fragments().contains(OBSCURITY))VoidPassives.grantInvisibility(owner,OBSCURITY);
        if(!l.fragments().contains(CESSATION))return;
        var center=victim.getBoundingBox().getCenter();
        VoidAspectRuntime.flash(owner,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.FINISH,13,
                center,net.minecraft.world.phys.Vec3.ZERO,-1,5);
        for(var other:owner.serverLevel().getEntitiesOfClass(Mob.class,victim.getBoundingBox().inflate(5),
            m->m!=victim&&combatant(owner,m)&&m.getBoundingBox().distanceToSqr(center)<=25
                &&MeleeCombat.visible(owner,center,m.getBoundingBox().getCenter()))){
            if(SkillElementCombat.hurt(owner,other,ArmorStat.CLASS,GuardianElement.VOID,8,null)&&other.isAlive())
                SkillElementCombat.volatileMark(owner,other,120,ArmorStat.CLASS);
        }
    }
    private VoidFinisher(){}
}
