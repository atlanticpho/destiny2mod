package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.combat.StasisCrystalCombat;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Latest API identities and published Time-Slip mechanics. Portal position,
 * intra-burst cadence and target cone are explicit MC adapters, not decoded
 * native transforms. Ordinary slowness/powder snow never count as Stasis. */
@EventBusSubscriber(modid="destiny2mod")
public final class NoTimeToExplainEffects {
    private NoTimeToExplainEffects() {}
    private static final class Portal {
        final String instance;final ShotContext source;final net.minecraft.world.level.Level level;long until,next;int burst;
        Portal(ServerPlayer player,ItemStack gun,long now){instance=ShotContext.weaponId(gun);source=ShotContext.capture(player,gun);level=player.level();until=now+180;next=now;}
    }
    private static final java.util.Map<ServerPlayer,Portal> PORTALS=new java.util.WeakHashMap<>();

    /** Called after an accepted bullet impact; refunds only that shot's owned item. */
    public static void hit(ServerPlayer player, ShotContext shot, LivingEntity target, boolean precision) {
        if (SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("time_slip_projectile")
            ||!SharedPerkEffects.has(shot.weaponSnapshot(), "rewind_again", 3837077246L)
            || !player.isAlive() || player.isSpectator()
            || !(precision || (!(target instanceof Player) && (StasisCrystalCombat.frozen(target)
                || com.atlanticpho.destiny2mod.combat.StasisStatusEffects.slowed(target))))) return;
        var gun = shot.findWeapon(player);
        if (gun.isEmpty() || !TraitEffects.sameSelection(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()),
            shot.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get()))) return;
        if (SharedPerkEffects.refill(gun, 1, GunDataAccess.magazineSize(gun)) > 0) {
            shot.persistWeapon(player, gun);
            player.inventoryMenu.broadcastChanges();
        }
        if(!SharedPerkEffects.has(gun,"time_slip",3556949035L))return;
        long now=player.level().getGameTime();var active=current(player);
        if(active!=null&&active.instance.equals(shot.weaponId())) {
            if(precision)active.until+=20;
        }else {
            var state=SharedPerkEffects.state(gun);int stacks=Math.min(10,state.getInt("rewind_again_stacks")+1);
            state.putInt("rewind_again_stacks",stacks);gun.set(ModDataComponents.PERK_ACTIVE.get(),state);shot.persistWeapon(player,gun);
            if(stacks==10&&shot.isHeldBy(player))PORTALS.put(player,new Portal(player,gun,now));
        }
    }
    public static int stacks(ItemStack gun){return SharedPerkEffects.state(gun).getInt("rewind_again_stacks");}
    public static boolean active(ServerPlayer player){return current(player)!=null;}
    /** Impact callbacks can run before the player's Post tick. Expire here too,
     * before reading the old ten stacks, so one boundary hit cannot reopen it. */
    private static Portal current(ServerPlayer player){
        var portal=PORTALS.get(player);if(portal==null)return null;
        var gun=player.getMainHandItem();
        if(!player.isAlive()||player.isRemoved()||player.isSpectator()||player.level()!=portal.level
            ||player.level().getGameTime()>=portal.until
            ||!portal.instance.equals(ShotContext.weaponId(gun))
            ||portal.source.findWeapon(player)!=gun
            ||!TraitEffects.sameSelection(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()),
                portal.source.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get()))){
            clear(player);return null;
        }
        return portal;
    }
    public static void clear(ServerPlayer player){
        var portal=PORTALS.remove(player);if(portal==null)return;
        var original=portal.source.findWeapon(player);
        if(!original.isEmpty()) {
            var state=SharedPerkEffects.state(original);state.putInt("rewind_again_stacks",0);
            original.set(ModDataComponents.PERK_ACTIVE.get(),state);portal.source.persistWeapon(player,original);
        }
    }
    @SubscribeEvent public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event){PORTALS.clear();}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        var portal=current(player);if(portal==null)return;
        var gun=player.getMainHandItem();long now=player.level().getGameTime();
        if(now<portal.next)return;
        Vec3 eye=player.getEyePosition(),forward=player.getLookAngle();
        LivingEntity target=null;double best=.94;
        for(var e:player.serverLevel().getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(50))){
            if(e==player||!e.isAlive()||player.isAlliedTo(e)||e.distanceToSqr(player)>2500
                    ||!(e instanceof Player||com.atlanticpho.destiny2mod.combat.SourceRocketTracking.combatant(e)))continue;
            double score=e.getBoundingBox().getCenter().subtract(eye).normalize().dot(forward);
            if(score>best&&com.atlanticpho.destiny2mod.combat.StasisCrystalCombat.canAffect(player,e)&&player.hasLineOfSight(e)){
                best=score;target=e;
            }
        }
        if(target==null){portal.next=now+1;return;}
        Vec3 side=new Vec3(-forward.z,0,forward.x).normalize();
        Vec3 origin=eye.add(side.x*.45,.1,side.z*.45); // explicit MC portal attachment until native socket is bound
        var snapshot=gun.copy();var state=SharedPerkEffects.state(snapshot);state.putBoolean("time_slip_projectile",true);
        state.putInt("batch_recombination_shot",0);snapshot.set(ModDataComponents.PERK_ACTIVE.get(),state);
        var shot=new ShotContext(player.getUUID(),ShotContext.weaponId(gun),snapshot,1,
            com.atlanticpho.destiny2mod.light.LightLevelCalculator.computeLightLevel(player));
        float damage=PerkBallistics.units(gun,49.1f);
        var definition=GunDataAccess.gunData(gun);
        float speed=definition.map(d->d.getBulletData().getSpeed()/20f).orElse(8f);
        var bullet=new com.atlanticpho.destiny2mod.entity.DestinyBullet(player.level(),player,damage,speed,0,80,0);
        bullet.setPos(origin);bullet.setDeltaMovement(target.getBoundingBox().getCenter().subtract(origin).normalize().scale(speed));
        bullet.setShotContext(shot);bullet.setAmmoId(definition.map(d->d.getAmmoId()).orElse(null));
        if(!player.level().addFreshEntity(bullet)){portal.next=now+1;return;}
        // Three-round burst every 25 ticks; two ticks between bullets is an MC scheduling adapter.
        portal.burst=(portal.burst+1)%3;portal.next=now+(portal.burst==0?21:2);
    }
}
