package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Payloads retain shot attribution; splash cannot recursively create precision-kill blasts. */
public final class PerkBallistics {
    private PerkBallistics(){}
    /** Explosive Head shares the verified 50% body/3m payload split. Its native
     * distance-dependent delay and precision compensation remain unbound; the
     * existing immediate payload deadline is an explicit MC adapter. */
    public static boolean payload(ItemStack gun){return SharedPerkEffects.has(gun,"explosive_payload",3038247973L,64866129L,3365897133L,1551736345L);}
    public static boolean armorPiercing(ItemStack gun){return SharedPerkEffects.has(gun,"armor_piercing_rounds",1968497646L,2172195298L);}
    public static boolean piercing(ItemStack gun){return armorPiercing(gun)||SharedPerkEffects.has(gun,"",1140096971L,463405747L,1863355414L);}
    private static boolean pyrotoxin(ItemStack gun){return SharedPerkEffects.has(gun,"",2261491232L);}
    public static boolean ricochet(ItemStack gun){return SharedPerkEffects.has(gun,"ricochet_rounds",1885400500L,1968098204L,1140096971L,463405747L);}
    /** Existing user rarity conversion, applied once to published perk-only base damage. */
    public static float units(ItemStack gun,float source){return source*com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig.multiplier(
        com.atlanticpho.destiny2mod.combat.RarityDamageConversion.rarity(gun));}
    public static float direct(ShotContext shot,LivingEntity target,float body,boolean precision) {
        float full=shot.impactDamage(target,body,precision);
        if(pyrotoxin(shot.weaponSnapshot()))return shot.impactDamage(target,body,false)*.5f;
        if(payload(shot.weaponSnapshot()))full-=shot.impactDamage(target,body,false)*.5f;
        if(precision&&SharedPerkEffects.type(shot.weaponSnapshot())==WeaponType.SHOTGUN
            &&SharedPerkEffects.has(shot.weaponSnapshot(),"full_choke",1047830412L,3311319252L)
            &&SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("aim"))full*=1.0294f/1.1078f;
        return Math.max(0,full);
    }
    public static void impact(ServerPlayer p,ShotContext shot,Vec3 point,float body,LivingEntity direct) {
        var gun=shot.weaponSnapshot();
        if(WeaponModEffects.key(gun)==1285109626L){
            var element=com.atlanticpho.destiny2mod.item.GunDataAccess.element(gun);
            if(element==WeaponElement.KINETIC)element=WeaponElement.byName(p.getData(
                    com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element().getSerializedName());
            splashDamage(p,detonation(shot,element),point,3,body*.5f,body*.25f,direct,.5f);
        }
        ExoticWeaponEffects.impact(p,shot,point,direct);
        RollWorld.impact(p,shot,point,direct);
        if(pyrotoxin(gun)){
            // Preserve the shot's body budget. The second half is a single
            // non-precision area hit, including the directly struck target.
            splashDamage(p,shot,point,3.5,body*.5f,body*.5f,direct,.5f);
        }else if(payload(gun)) splash(p,shot,point,3,body*.5f*1.3f,
            body*.5f*(SharedPerkEffects.type(gun)==WeaponType.HAND_CANNON?.93f:1),direct,1);
        if(SharedPerkEffects.state(gun).getBoolean("business_explosive"))
            splash(p,shot,point,4,units(gun,56),units(gun,21),direct,1);
    }
    // Fixed-element detonations keep weapon attribution, but not a temporary
    // element conversion from the triggering projectile.
    public static ShotContext detonation(ShotContext shot,WeaponElement element){
        var gun=shot.weaponSnapshot().copy();
        gun.set(ModDataComponents.WEAPON_ELEMENT.get(),element);
        var state=SharedPerkEffects.state(gun);
        state.remove("batch_x_osmosis");
        gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
        return new ShotContext(shot.shooterId(),shot.weaponId(),gun,1,shot.playerLight());
    }
    public static void firefly(ServerPlayer p,ShotContext shot,LivingEntity dead) {
        splash(p,detonation(shot,WeaponElement.SOLAR),dead.getBoundingBox().getCenter(),7.5,
                units(shot.weaponSnapshot(),104),units(shot.weaponSnapshot(),80),null,1);
    }
    /** One extra target for AP; one terrain bounce for ricochet. Neither passes walls. */
    public static void continuation(ServerPlayer p,ShotContext shot,Vec3 from,Vec3 direction,double distance,float body,LivingEntity hit,BlockHitResult block) {
        var gun=shot.weaponSnapshot();
        if(hit!=null&&!piercing(gun)||block!=null&&!ricochet(gun))return;
        if(hit==null&&block==null)return;
        var excluded=new java.util.HashSet<Integer>();if(hit!=null)excluded.add(hit.getId());
        if(block!=null){var normal=Vec3.atLowerCornerOf(block.getDirection().getNormal());direction=direction.subtract(normal.scale(2*direction.dot(normal)));}
        from=from.add(direction.scale(.05));
        var next=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.trace(p,from,from.add(direction.scale(Math.max(0,distance))),excluded);
        if(next instanceof EntityHitResult entity&&entity.getEntity() instanceof LivingEntity target&&target!=p&&!p.isAlliedTo(target)
            &&(!(target instanceof Player other)||p.canHarmPlayer(other))) {
            var walker=target instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity w?com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.trace(w,from,next.getLocation()).orElse(null):null;
            boolean precision=com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.precision(target,next.getLocation(),walker);
            if(com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(target,shot.damageSource(p.damageSources().playerAttack(p),precision),direct(shot,target,body,precision),walker)) {
                WeaponPerkEvents.onHit(p,shot,target,precision);impact(p,shot,next.getLocation(),body,target);
            }
        }
    }
    public static java.util.List<LivingEntity> splash(ServerPlayer p,ShotContext shot,Vec3 point,double radius,float pve,float pvp,LivingEntity direct,float edge) {
        p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.FLASH,point.x,point.y,point.z,1,0,0,0,0);
        return splashDamage(p,shot,point,radius,pve,pvp,direct,edge);
    }
    static java.util.List<LivingEntity> splashDamage(ServerPlayer p,ShotContext shot,Vec3 point,double radius,float pve,float pvp,LivingEntity direct,float edge) {
        var accepted=new java.util.ArrayList<LivingEntity>();
        // A perk's separate explosion cannot acquire precision-only modifiers
        // or impact-only Focused Fury. Preserve attribution, not source crits.
        shot=ExoticWeaponEffects.asSecondary(shot);
        var level=p.serverLevel();
        for(var target:level.getEntitiesOfClass(LivingEntity.class,new AABB(point.x-radius,point.y-radius,point.z-radius,point.x+radius,point.y+radius,point.z+radius),t->t!=p&&t.isAlive()&&!t.isSpectator()&&!p.isAlliedTo(t))) {
            if(target instanceof Player other&&!p.canHarmPlayer(other))continue;
            Vec3 center=target.getBoundingBox().getCenter();
            double distance=center.distanceTo(point);
            if(target!=direct&&(distance>radius||level.clip(new ClipContext(point,center,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS
                ||com.atlanticpho.destiny2mod.ability.BarricadeEntity.trace(level,point,center)!=null))continue;
            float amount=(target instanceof Player?pvp:pve)*(target==direct?1:(float)(1-(1-edge)*Math.clamp(distance/radius,0,1)));
            if(com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(target,shot.damageSource(p.damageSources().playerAttack(p),false),amount,null)){accepted.add(target);SourcePerkEffects.hit(p,shot,target);}
        }
        return accepted;
    }
}
