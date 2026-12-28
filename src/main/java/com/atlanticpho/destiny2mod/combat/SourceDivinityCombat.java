package com.atlanticpho.destiny2mod.combat;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.entity.DivinityCageEntity;
import com.atlanticpho.destiny2mod.perk.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.atlanticpho.destiny2mod.combat.SourceDivinityProfile.*;

/** Server-authoritative accepted-hit buildup and a shared, target-attached
 * precision volume. Each shooter/weapon owns its own buildup and Penance;
 * switching targets never combines partial progress or steals another owner.
 * The sphere geometry and entity transport are MC adapters. They do not bind
 * original prism input 9F03B41A, whose source publisher remains unverified. */
@EventBusSubscriber(modid="destiny2mod")
public final class SourceDivinityCombat {
    private SourceDivinityCombat(){}
    private static final ResourceLocation GUN=ResourceLocation.parse("destiny2_gunpack:weapon_4103414242");
    private record Key(UUID shooter,String weapon){}
    private static final class Builder {LivingEntity target;long last=Long.MIN_VALUE;int hits;}
    private static final class Contribution {
        final long start;
        long until;
        int completed;
        boolean armed;
        ServerPlayer owner;
        ShotContext shot;
        Contribution(long now){start=now;}
    }
    private static final class Cage {DivinityCageEntity entity;final Map<Key,Contribution> owners=new HashMap<>();}
    private static final Map<Key,Builder> BUILDERS=new HashMap<>();
    private static final Map<LivingEntity,Cage> CAGES=new WeakHashMap<>();
    private static boolean fixed(ItemStack gun,long hash){
        var item=IGun.getIGunOrNull(gun);
        if(item==null||!GUN.equals(item.getGunId(gun)))return false;
        var selected=gun.get(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_PERK_DATA.get());
        var slot=selected==null?null:hash==1797707170L?selected.archetype():selected.selectedTrait1();
        if(slot!=null)return TraitEffects.sourceSlot(slot,hash);
        return TraitEffects.identity(WeaponPerkRegistry.firstSlots(GUN,Rarity.EXOTIC),"",hash);
    }
    public static boolean judgment(ItemStack gun){
        var state=SharedPerkEffects.state(gun);
        return !state.getBoolean("batch_exotic_secondary")&&!state.getBoolean("batch_perk_splash")&&fixed(gun,1797707170L);
    }
    private static boolean secondary(ShotContext shot){return SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("batch_exotic_secondary");}
    private static boolean enemy(ServerPlayer owner,LivingEntity target){
        return owner!=target&&owner.level()==target.level()&&owner.isAlive()&&!owner.isSpectator()
            &&target.isAlive()&&!target.isRemoved()&&!target.isSpectator()&&!owner.isAlliedTo(target)
            &&(!(target instanceof Player player)||owner.canHarmPlayer(player));
    }
    public static boolean active(LivingEntity target){
        if(target.level().isClientSide)return cage(target)!=null;
        var cage=CAGES.get(target);long now=target.level().getGameTime();
        return cage!=null&&cage.entity!=null&&!cage.entity.isRemoved()
            &&cage.owners.values().stream().anyMatch(owner->owner.until>now);
    }
    public static DivinityCageEntity cage(LivingEntity target){
        // Camera collision uses only the tracked network volume on clients;
        // accepted damage and ownership remain authoritative on the server.
        if(target.level().isClientSide)return target.level().getEntitiesOfClass(DivinityCageEntity.class,
            target.getBoundingBox().inflate(CAGE_RADIUS),entity->entity.targetId()==target.getId()&&entity.isPickable()).stream().findFirst().orElse(null);
        var state=CAGES.get(target);return active(target)?state.entity:null;
    }
    public static int buildup(ServerPlayer player,ItemStack gun,LivingEntity target){
        var builder=BUILDERS.get(new Key(player.getUUID(),ShotContext.weaponId(gun)));
        return builder!=null&&builder.target==target&&target.level().getGameTime()-builder.last<=BUILD_GAP_TICKS?builder.hits:0;
    }
    /** Called only after the real beam damage is accepted. Misses, walls,
     * packets and elapsed time never create buildup. */
    public static void hit(ServerPlayer owner,ShotContext shot,LivingEntity target){
        if(secondary(shot)||!judgment(shot.weaponSnapshot())||!shot.shooterId().equals(owner.getUUID())||!shot.isHeldBy(owner)||!enemy(owner,target))return;
        long now=target.level().getGameTime();var key=new Key(owner.getUUID(),shot.weaponId());
        var builder=BUILDERS.computeIfAbsent(key,k->new Builder());
        if(builder.target!=target||now-builder.last>BUILD_GAP_TICKS)builder.hits=0;
        builder.target=target;builder.last=now;builder.hits++;
        var cage=CAGES.get(target);
        if(cage!=null&&(cage.entity==null||cage.entity.isRemoved())){remove(target,cage);cage=null;}
        var contribution=cage==null?null:cage.owners.get(key);
        boolean established=contribution!=null&&contribution.until>now;
        if(!established&&builder.hits<(target instanceof Player?PVP_HITS:PVE_HITS))return;
        if(cage==null){
            cage=new Cage();cage.entity=DivinityCageEntity.create(target);CAGES.put(target,cage);
            if(!target.level().addFreshEntity(cage.entity)){CAGES.remove(target);return;}
        }
        if(!established){contribution=new Contribution(now);cage.owners.put(key,contribution);}
        contribution.owner=owner;contribution.shot=shot;contribution.until=now+LINGER_TICKS;
        contribution.armed=fixed(shot.weaponSnapshot(),1185480639L);
        cage.entity.refresh(until(cage));
        advance(cage,target,contribution,now);
    }
    private static void advance(Cage cage,LivingEntity target,Contribution c,long now){
        if(!c.armed||now>=c.until||!overloadDue(now-c.start,c.completed)||!enemy(c.owner,target))return;
        // Group 3 owns work 0 (damage), 4 (effect subtree) and 12 (counter).
        // Commit the feedback before dispatching any nested death events.
        c.completed++;
        cage.entity.penance(now,c.owner.getId());
        float damage=PerkBallistics.units(c.shot.weaponSnapshot(),target instanceof Player?PENANCE_PVP:PENANCE_PVE);
        com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(target,ExoticWeaponEffects.asSecondary(c.shot).damageSource(c.owner.damageSources().playerAttack(c.owner),false),damage,null);
    }
    private static long until(Cage cage){return cage.owners.values().stream().mapToLong(owner->owner.until).max().orElse(0);}
    /** A shared weakpoint and its host consume one projectile penetration.
     * Use the same identity for hit accounting and subsequent candidate filters. */
    public static int projectileTargetId(net.minecraft.world.entity.Entity entity){
        return entity instanceof DivinityCageEntity cage&&cage.targetId()>=0?cage.targetId():entity.getId();
    }
    /** Only hits to the separate sphere become precision. Ordinary body hits
     * to its host keep their actual precision flag. */
    public static boolean hurtCage(DivinityCageEntity cage,DamageSource source,float body){
        var target=cage.target();
        if(target==null||!active(target)||cage(target)!=cage||!Float.isFinite(body)||body<=0||source instanceof CageDamageSource)return false;
        if(source.getEntity() instanceof ServerPlayer owner&&!enemy(owner,target))return false;
        if(source instanceof ShotContext.GunDamageSource gun){
            if(!(source.getEntity() instanceof ServerPlayer owner)||!gun.shot().shooterId().equals(owner.getUUID()))return false;
            var shot=gun.shot();boolean precise=!secondary(shot)&&shot.headMultiplier()>1;
            float damage=PerkBallistics.direct(shot,target,body,precise);
            boolean accepted=com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(target,new CageDamageSource(source,shot,precise,gun.explosiveFraction()),damage,null);
            if(accepted){WeaponPerkEvents.onImpact(owner,shot,target,precise,-3,ShotContext.Impact.CAGE);PerkBallistics.impact(owner,shot,cage.center(),body,target);}
            return accepted;
        }
        return com.atlanticpho.destiny2mod.enemy.walker.WalkerCombatHits.hurt(target,source,body,null);
    }
    public static final class CageDamageSource extends ShotContext.GunDamageSource {
        public CageDamageSource(DamageSource source,ShotContext shot,boolean precision,float explosiveFraction){super(source,shot,precision,explosiveFraction);}
    }
    public static void incoming(LivingIncomingDamageEvent event){
        if(event.isCanceled()||!active(event.getEntity()))return;
        boolean divinity=event.getSource() instanceof ShotContext.GunDamageSource gun&&fixed(gun.shot().weaponSnapshot(),1797707170L);
        event.setAmount(event.getAmount()*(divinity?DIVINITY_WEAKEN:WEAKEN));
    }
    private static void remove(LivingEntity target,Cage state){
        CAGES.remove(target,state);
        if(state.entity!=null)state.entity.discard();
    }
    public static void resetBuildup(ServerPlayer player){BUILDERS.keySet().removeIf(key->key.shooter.equals(player.getUUID()));}
    public static void clear(ServerPlayer player){
        resetBuildup(player);
        java.util.function.Predicate<Key> owned=key->key.shooter.equals(player.getUUID());
        for(var entry:List.copyOf(CAGES.entrySet())){
            var cage=entry.getValue();cage.owners.keySet().removeIf(owned);
            if(cage.owners.isEmpty())remove(entry.getKey(),cage);else cage.entity.refresh(until(cage));
        }
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){
        BUILDERS.entrySet().removeIf(entry->{var b=entry.getValue();return b.target==null||!b.target.isAlive()||b.target.isRemoved()||b.target.level().getGameTime()-b.last>LINGER_TICKS;});
        for(var entry:List.copyOf(CAGES.entrySet())){
            var target=entry.getKey();var cage=entry.getValue();long now=target.level().getGameTime();
            cage.owners.entrySet().removeIf(e->{var c=e.getValue();return c.until<=now||c.owner==null||!c.owner.isAlive()||c.owner.isRemoved()||c.owner.level()!=target.level();});
            if(!target.isAlive()||target.isRemoved()||cage.owners.isEmpty()||cage.entity.isRemoved())remove(target,cage);
            else {
                cage.entity.refresh(until(cage));
                // The sequence keeps ticking during grace, independently of beam cadence.
                for(var contribution:List.copyOf(cage.owners.values())){
                    if(CAGES.get(target)!=cage)break;
                    advance(cage,target,contribution,now);
                }
            }
        }
    }
    @SubscribeEvent public static void death(LivingDeathEvent event){if(!event.isCanceled()){var cage=CAGES.get(event.getEntity());if(cage!=null)remove(event.getEntity(),cage);if(event.getEntity() instanceof ServerPlayer p)clear(p);}}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){BUILDERS.clear();CAGES.clear();}
}
