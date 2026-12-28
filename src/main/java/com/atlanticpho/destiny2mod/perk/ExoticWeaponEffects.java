package com.atlanticpho.destiny2mod.perk;

import static com.atlanticpho.destiny2mod.perk.SharedPerkEffects.has;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.AmmoEconomy;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Gameplay plug identities shared by all source exports. Published damage uses
 * the existing rarity conversion once. Native cage/orb/chain VFX are separate
 * resource consumers and are not replaced by guessed native shaders here. */
@EventBusSubscriber(modid="destiny2mod")
public final class ExoticWeaponEffects {
    private ExoticWeaponEffects() {}
    private static final Map<LivingEntity,Mark> MARKS=new WeakHashMap<>();
    private record Mark(ShotContext shot,long until) {}
    public static void clear(ServerPlayer player) {
        com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.resetBuildup(player);
        MARKS.entrySet().removeIf(entry->entry.getValue().shot.shooterId().equals(player.getUUID()));
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){MARKS.clear();}
    @SubscribeEvent public static void leftLevel(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(!event.getLevel().isClientSide()&&event.getEntity() instanceof LivingEntity target)MARKS.remove(target);
    }
    private static boolean secondary(ShotContext shot){return SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("batch_exotic_secondary");}
    public static boolean caged(LivingEntity target){return com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.active(target);}
    public static boolean precision(ShotContext shot,LivingEntity target,boolean original){return original;}
    public static void fired(ServerPlayer player,ItemStack gun) {
        SourceEffigyCatalyst.fired(player,gun);
        if(!has(gun,200829441L))return;
        var state=SourcePerkEffects.selected(gun);
        state.putBoolean("batch_lightning_shot",state.getBoolean("batch_lightning_ready"));
        state.putBoolean("batch_lightning_ready",false);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
    }
    public static float damage(ItemStack gun,long now) {
        if(!has(gun,3081867624L,2963273944L))return 1;
        var state=SharedPerkEffects.state(gun);
        return state.getLong("batch_arms_two_until")>now?1.25f:state.getLong("batch_arms_until")>now?1.15f:1;
    }
    public static void hit(ServerPlayer player,ShotContext shot,LivingEntity target,boolean precise) {
        if(secondary(shot))return;
        var gun=shot.weaponSnapshot();long now=target.level().getGameTime();
        com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.hit(player,shot,target);
        if(has(gun,3239299468L)) {
            boolean aimed=SharedPerkEffects.state(gun).getBoolean("aim");
            if(!aimed&&target.isAlive())MARKS.put(target,new Mark(shot,now+(target instanceof Player?100:200)));
            else if(has(gun,3298446480L)&&marked(target))detonate(target,SharedPerkEffects.state(gun).getBoolean("perfect_draw")&&precise?2:1);
        }
    }
    public static void kill(ServerPlayer player,ShotContext shot,LivingEntity target,boolean precise) {
        long now=player.level().getGameTime();
        boolean ticuu=has(shot.weaponSnapshot(),3239299468L)&&!secondary(shot);
        var snapshot=SharedPerkEffects.state(shot.weaponSnapshot());
        // LivingDeathEvent occurs inside hurt(), before the accepted-hit callback.
        // A killing hip arrow must still apply and detonate its own Sacred Flame.
        if(ticuu&&!snapshot.getBoolean("aim")&&!marked(target))MARKS.put(target,new Mark(shot,now+(target instanceof Player?100:200)));
        if(marked(target))detonate(target,ticuu&&snapshot.getBoolean("aim")&&snapshot.getBoolean("perfect_draw")&&precise?2:1);
        // Master of Arms responds to every weapon kill, including while stowed.
        for(var gun:AmmoEconomy.carriedWeapons(player))if(has(gun,3081867624L,2963273944L)) {
            var state=SourcePerkEffects.selected(gun);
            int extension=has(gun,2963273944L)?20:0;
            if(state.getLong("batch_arms_until")>now){state.putLong("batch_arms_two_until",now+80+extension);state.putLong("batch_arms_until",now+220+extension);}
            else state.putLong("batch_arms_until",now+140+extension);
            gun.set(ModDataComponents.PERK_ACTIVE.get(),state);
        }
        if(secondary(shot))return;
        var original=shot.findWeapon(player);
        if(precise&&has(shot.weaponSnapshot(),200829441L)&&!original.isEmpty()
                &&TraitEffects.sameSelection(original.get(ModDataComponents.WEAPON_PERK_DATA.get()),
                    shot.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get()))) {
            var state=SourcePerkEffects.selected(original);state.putBoolean("batch_lightning_ready",true);
            original.set(ModDataComponents.PERK_ACTIVE.get(),state);shot.persistWeapon(player,original);
        }
    }
    /** Called once per projectile impact, including terrain. The bow's three
     * projectiles each consume the same captured charged shot, as in the source. */
    public static void impact(ServerPlayer player,ShotContext shot,Vec3 point,LivingEntity target) {
        if(secondary(shot)||!has(shot.weaponSnapshot(),200829441L)
                ||!SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("batch_lightning_shot"))return;
        PerkBallistics.splash(player,shot,point,8,PerkBallistics.units(shot.weaponSnapshot(),194),
            PerkBallistics.units(shot.weaponSnapshot(),50.3f),target,1);
    }
    public static boolean marked(LivingEntity target) {
        var mark=MARKS.get(target);
        if(mark==null)return false;
        if(mark.until>target.level().getGameTime())return true;
        MARKS.remove(target);
        return false;
    }
    private static void detonate(LivingEntity first,int multiplier) {
        var queue=new ArrayDeque<LivingEntity>();queue.add(first);
        var queued=new java.util.HashSet<LivingEntity>();queued.add(first);
        while(!queue.isEmpty()) {
            var target=queue.removeFirst();var mark=MARKS.remove(target);if(mark==null||mark.until<=target.level().getGameTime())continue;
            if(!(target.level() instanceof net.minecraft.server.level.ServerLevel level))continue;
            var player=level.getServer().getPlayerList().getPlayer(mark.shot.shooterId());
            if(player==null||player.level()!=level)continue;
            Vec3 point=target.getBoundingBox().getCenter();
            for(var other:target.level().getEntitiesOfClass(LivingEntity.class,new AABB(point,point).inflate(5.5)))
                if(!queued.contains(other)&&marked(other)&&other.getBoundingBox().getCenter().distanceTo(point)<=5.5
                    &&target.level().clip(new net.minecraft.world.level.ClipContext(point,other.getBoundingBox().getCenter(),
                        net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,player)).getType()==HitResult.Type.MISS)
                    {queued.add(other);queue.add(other);}
            PerkBallistics.splash(player,mark.shot,point,5.5,
                PerkBallistics.units(mark.shot.weaponSnapshot(),295)*multiplier,
                PerkBallistics.units(mark.shot.weaponSnapshot(),137)*multiplier,target,.5f);
        }
    }
    public static ShotContext asSecondary(ShotContext shot) {
        var copy=shot.weaponSnapshot().copy();var state=SharedPerkEffects.state(copy);
        state.putBoolean("batch_exotic_secondary",true);state.putInt("batch_recombination_shot",0);
        copy.set(ModDataComponents.PERK_ACTIVE.get(),state);
        return new ShotContext(shot.shooterId(),shot.weaponId(),copy,1,shot.playerLight());
    }
    @SubscribeEvent public static void incoming(LivingIncomingDamageEvent event) {
        var target=event.getEntity();if(event.isCanceled())return;
        if(event.getSource() instanceof ShotContext.GunDamageSource source)
            event.setAmount(event.getAmount()*SourceEffigyCatalyst.damage(source.shot(),target));
        com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.incoming(event);
    }
}
