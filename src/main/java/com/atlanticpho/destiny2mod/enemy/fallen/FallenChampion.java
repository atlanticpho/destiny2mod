package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.WeaponElement;
import com.atlanticpho.destiny2mod.perk.WeaponModEffects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Server-owned MC encounter timing. An elemental shield never uses this pool. */
public final class FallenChampion {
    private final boolean overload;
    private int stun, immunity, disrupted, guard, recovery;
    private float barrier;
    public interface Host {
        FallenWard championWard();
        void stopChampionAttack();
        void syncWard();
    }
    public FallenChampion(boolean overload){this.overload=overload;}

    public boolean guarding(){return guard>0;}
    public boolean stunned(){return stun>0;}
    boolean disrupted(){return disrupted>0;}

    private <T extends net.minecraft.world.entity.Mob & Host> void interrupt(T unit,ServerPlayer owner,ShotContext shot){
        if(immunity>0||stun>0)return;
        stun=80;
        unit.stopChampionAttack();
        immunity=120;
        guard=0;
        barrier=0;
        unit.getNavigation().stop();
        unit.setDeltaMovement(0,0,0);
        unit.syncWard();
        if(owner==null)return;
        if(shot==null)WeaponModEffects.applyStunloader(owner.getMainHandItem());
        else{
            var gun=shot.findWeapon(owner);
            if(!gun.isEmpty()&&WeaponModEffects.applyStunloader(gun))shot.persistWeapon(owner,gun);
        }
    }

    public static void disrupt(ServerPlayer owner,LivingEntity target,ShotContext shot){
        if(!(target instanceof FallenUnitEntity u)||u.champion==null||!u.champion.overload
                ||!u.isAlive()||owner.level()!=target.level())return;
        u.champion.disrupted=90;
        u.champion.interrupt(u,owner,shot);
    }

    private enum Counter { NONE, BARRIER, OVERLOAD }
    private static Counter counter(ShotContext.GunDamageSource hit,ServerPlayer p){
        var snapshot=hit.shot().weaponSnapshot();
        var item=IGun.getIGunOrNull(snapshot);
        if(item!=null){
            var id=item.getGunId(snapshot);
            if(id.getNamespace().equals("destiny2_gunpack")){
                switch(id.getPath()){
                    case "weapon_4103414242","weapon_3325463374":return Counter.OVERLOAD;
                    // Follow the actual poison arrow release snapshot. An intrinsic weapon
                    // cannot receive anti-barrier from Radiant on a missed draw window.
                    case "weapon_3588934839":
                        return com.atlanticpho.destiny2mod.perk.SharedPerkEffects.state(snapshot)
                                .getBoolean("perfect_draw")?Counter.OVERLOAD:Counter.NONE;
                }
            }
        }
        if(hit instanceof SourceSwordDamageSource&&hit.is(DamageTypeTags.BYPASSES_SHIELD)
                ||hit.element()==WeaponElement.VOID&&VoidKeywords.volatileRounds(p)
                ||NativeMeleeStatuses.radiant(p)||NativeClassGameplay.radiant(p)||SolarPassives.radiantMultiplier(p)>1)
            return Counter.BARRIER;
        return Counter.NONE;
    }

    public <T extends net.minecraft.world.entity.Mob & Host> float absorb(T unit,DamageSource source,float amount){
        if(amount<=0||!Float.isFinite(amount)||source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return amount;
        if(!overload&&!guarding())return amount;
        if(source instanceof ShotContext.GunDamageSource gun&&!(source instanceof SourcePerkBridge.ScorchDamageSource)
                &&source.getEntity() instanceof ServerPlayer p&&p.getUUID().equals(gun.shot().shooterId())){
            var c=counter(gun,p);
            if(overload&&c==Counter.OVERLOAD)disrupt(p,unit,gun.shot());
            if(guarding()&&c==Counter.BARRIER){
                float before=barrier;
                float damage=SourcePerkBridge.shieldDamage(source,unit,amount);
                if(damage>0&&Float.isFinite(damage)){
                    barrier=Math.max(0,before-damage);
                    SourcePerkBridge.shieldHit(unit,source,before-barrier,before,barrier,null,true);
                    if(barrier==0)interrupt(unit,p,gun.shot());
                }
            }
        }
        if(!overload)unit.championWard().hit(FallenWard.BARRIER,stunned(),false,source);
        return overload?amount:0;
    }

    public <T extends net.minecraft.world.entity.Mob & Host> boolean tick(T unit){
        if(immunity>0)immunity--;
        if(recovery>0)recovery--;
        if(disrupted>0)disrupted--;
        if(stun>0){
            stun--;
            return true;
        }
        float max=unit.getMaxHealth();
        if(overload){
            if(disrupted==0&&unit.tickCount%10==0&&unit.getHealth()<max)unit.heal(max*.055f);
            return false;
        }
        if(guard==0&&immunity==0&&recovery==0&&unit.getHealth()<max*.7f&&unit.getTarget()!=null){
            barrier=max*.15f;
            guard=80;
            unit.championWard().open();
            recovery=180;
            unit.getNavigation().stop();
        }
        if(guard==0)return false;
        if(guard==60)unit.championWard().recharge();
        if(guard<=60&&guard%10==0)unit.heal(max*.06f);
        if(--guard==0)barrier=0;
        return false;
    }

    public void save(CompoundTag tag){
        tag.putInt("ChampionStun",stun);tag.putInt("ChampionImmunity",immunity);
        tag.putInt("ChampionDisrupt",disrupted);tag.putInt("ChampionGuard",guard);
        tag.putInt("ChampionRecovery",recovery);tag.putFloat("ChampionBarrier",barrier);
    }
    public void read(CompoundTag tag){
        stun=Math.clamp(tag.getInt("ChampionStun"),0,80);
        immunity=Math.clamp(tag.getInt("ChampionImmunity"),0,120);
        disrupted=Math.clamp(tag.getInt("ChampionDisrupt"),0,90);
        guard=Math.clamp(tag.getInt("ChampionGuard"),0,80);
        recovery=Math.clamp(tag.getInt("ChampionRecovery"),0,180);
        barrier=tag.getFloat("ChampionBarrier");
        if(overload||stun>0||immunity>0||!(barrier>0&&Float.isFinite(barrier)))guard=0;
    }
}