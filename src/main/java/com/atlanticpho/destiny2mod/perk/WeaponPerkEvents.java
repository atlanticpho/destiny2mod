package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Server-side traits. Only explicit gun impacts can award gun kill progress. */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class WeaponPerkEvents {
    private WeaponPerkEvents() {}

    /** Reading another item's modifiers never imports the active weapon's buffs. */
    public static PlayerPerkState stateFor(ServerPlayer player, ItemStack gun) {
        String id = ShotContext.weaponId(gun);
        PlayerPerkState state = player.getData(PlayerPerkState.PLAYER_PERK_STATE.get());
        return !id.isEmpty() && id.equals(state.weaponId())
            && id.equals(ShotContext.weaponId(player.getMainHandItem()))
            ? state : PlayerPerkState.EMPTY;
    }

    private static PlayerPerkState bind(ServerPlayer player, ItemStack gun) {
        String id = ShotContext.ensureWeaponId(gun);
        PlayerPerkState state = stateFor(player, gun);
        return id.equals(state.weaponId()) ? state : PlayerPerkState.EMPTY.forWeapon(id);
    }

    /** Called only after hurt() accepts the impact. This hit's damage is already fixed. */
    public static void onHit(ServerPlayer player, ShotContext shot, LivingEntity target) {
        onHit(player,shot,target,false);
    }
    public static void onHit(ServerPlayer player, ShotContext shot, LivingEntity target, boolean precision) {
        onImpact(player,shot,target,precision,precision?-2:-1,ShotContext.Impact.DIRECT);
    }
    public static void onImpact(ServerPlayer player,ShotContext shot,LivingEntity target,boolean precision,
                                int part,ShotContext.Impact definition){
        com.atlanticpho.destiny2mod.combat.RenegadesExotics.hit(player,shot,target);
        precision=ExoticWeaponEffects.precision(shot,target,precision);
        SharedPerkEffects.hit(player,shot,precision);
        SourcePerkEffects.hit(player,shot,target);
        SourceConditionalPerks.hit(player,shot,precision);
        SourceExpandedPerks.hit(player,shot,target,precision,part,definition);
        ExoticWeaponEffects.hit(player,shot,target,precision);
        if(SharedPerkEffects.type(shot.weaponSnapshot())==com.atlanticpho.destiny2mod.component.WeaponType.SWORD)
            ExoticSwordEffects.hit(player,shot);
        NoTimeToExplainEffects.hit(player,shot,target,precision);
        if(target instanceof ServerPlayer victim)
            com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new com.atlanticpho.destiny2mod.network.PerkFlinchPacket(
                SharedPerkEffects.has(shot.weaponSnapshot(),"high_caliber_rounds",1561002382L,494745090L)?.055f:.05f),victim);
        WeaponPerkData data = shot.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (!shot.isHeldBy(player) || data == null || !hasType(data, "DAMAGE_MULTI")
                ||SharedPerkEffects.has(shot.weaponSnapshot(),"",4049631843L,859780267L)) return;
        long now = player.level().getGameTime();
        PlayerPerkState state = bind(player, player.getMainHandItem());
        long windowUntil = state.oneForAllWindowUntil();
        List<UUID> targets = windowUntil <= now ? new ArrayList<>() : state.targetsCopy();
        if (windowUntil <= now) windowUntil = now + TraitEffects.count(data,"DAMAGE_MULTI","window_ticks",(int)PlayerPerkState.ONE_FOR_ALL_WINDOW_TICKS);
        if (!targets.contains(target.getUUID())) targets.add(target.getUUID());
        boolean triggered = targets.size() >= TraitEffects.count(data,"DAMAGE_MULTI","target_count",PlayerPerkState.ONE_FOR_ALL_TARGET_COUNT);
        if (triggered) targets.clear();
        player.setData(PlayerPerkState.PLAYER_PERK_STATE.get(), new PlayerPerkState(
            state.rampageStacks(), state.rampageUntil(), state.killClipUntil(), state.outlawUntil(),
            triggered ? now + TraitEffects.count(data,"DAMAGE_MULTI","duration_ticks",(int)PlayerPerkState.ONE_FOR_ALL_TICKS) : state.oneForAllUntil(),
            windowUntil, false, List.copyOf(targets), state.weaponId(), state.killClipReadyUntil()));
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onKill(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide() || event.isCanceled()
            || !(event.getSource() instanceof ShotContext.GunDamageSource source)
            || !(source.getEntity() instanceof ServerPlayer player)) return;
        ShotContext shot = source.shot();
        if (!shot.shooterId().equals(player.getUUID())) return;
        com.atlanticpho.destiny2mod.combat.RenegadesExotics.kill(player,shot,dead);
        boolean precision=ExoticWeaponEffects.precision(shot,dead,source.precision());
        // Generic weapon relics have no gun plug pool. They still count as a
        // weapon kill for other carried weapons' explicit all-weapon triggers.
        SourcePerkEffects.kill(player,shot);
        SourceConditionalPerks.kill(player,shot);
        SourceExpandedPerks.kill(player,shot,dead,precision);
        ExoticWeaponEffects.kill(player,shot,dead,precision);
        WeaponPerkData data = shot.weaponSnapshot().get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null) return;
        SharedPerkEffects.kill(player,shot,precision);
        if(SharedPerkEffects.type(shot.weaponSnapshot())==com.atlanticpho.destiny2mod.component.WeaponType.SWORD)
            ExoticSwordEffects.kill(player,shot);
        long now = player.level().getGameTime();

        // Swapping discards active buffs. A delayed bullet must never buff weapon B.
        if (shot.isHeldBy(player)) {
            PlayerPerkState state = bind(player, player.getMainHandItem());
            int stacks = state.rampageUntil() > now ? state.rampageStacks() : 0;
            boolean rampage = hasType(data, "DAMAGE");
            boolean outlaw = precision && hasType(data, "KILL_RELOAD");
            player.setData(PlayerPerkState.PLAYER_PERK_STATE.get(), new PlayerPerkState(
                rampage ? Math.min(TraitEffects.count(data,"DAMAGE","max_stacks",3), stacks + 1) : state.rampageStacks(),
                rampage ? now + TraitEffects.count(data,"DAMAGE","duration_ticks",(int)PlayerPerkState.RAMPAGE_TICKS) : state.rampageUntil(),
                state.killClipUntil(), outlaw ? now + TraitEffects.count(data,"KILL_RELOAD","duration_ticks",(int)PlayerPerkState.OUTLAW_TICKS) : state.outlawUntil(),
                state.oneForAllUntil(), state.oneForAllWindowUntil(), false, state.oneForAllTargets(),
                state.weaponId(), hasType(data, "DAMAGE_RELOAD")
                    ? now + TraitEffects.count(data,"DAMAGE_RELOAD","reload_window_ticks",(int)PlayerPerkState.KILL_CLIP_RELOAD_WINDOW_TICKS) : state.killClipReadyUntil()));
        }

        WeaponPerk heal = findType(data, "HEAL");
        if (heal != null) {
            double pct = heal.params().getOrDefault("heal_on_kill", 0.0);
            if (pct > 0) player.heal((float) (player.getMaxHealth() * pct));
        }
        WeaponPerk firefly = precision ? findType(data, "PRECISION_EXPLOSION") : null;
        if(precision&&SharedPerkEffects.firefly(shot.weaponSnapshot())) {
            PerkBallistics.firefly(player,shot,dead);
        } else if (firefly != null) {
            double radius = firefly.params().getOrDefault("explosion_radius", 2.0)
                + MasterworkBonus.flat(shot.weaponSnapshot(), WeaponPerkData.MasterworkStat.BLAST_RADIUS);
            dead.level().explode(null, dead.getX(), dead.getY(), dead.getZ(),
                (float) radius, Level.ExplosionInteraction.NONE);
        }

        ItemStack original = shot.findWeapon(player);
        if (!original.isEmpty()) {
            com.atlanticpho.destiny2mod.workshop.Catalyst.onKill(original, shot);
            var iGun = com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(original);
            MasterworkTracker.onKill(original,
                iGun != null ? iGun.getGunId(original) : null, dead);
            shot.persistWeapon(player,original);
        }
    }

    /** A completed reload consumes one recent-kill opportunity. */
    public static void onReloadFinished(ServerPlayer player, ItemStack gun) {
        SharedPerkEffects.reloaded(player,gun);
        WeaponPerkData data = gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (data == null || !hasType(data, "DAMAGE_RELOAD")) return;
        PlayerPerkState state = stateFor(player, gun);
        long now = player.level().getGameTime();
        if (state.killClipReadyUntil() <= now) return;
        player.setData(PlayerPerkState.PLAYER_PERK_STATE.get(), new PlayerPerkState(
            state.rampageStacks(), state.rampageUntil(), now + TraitEffects.count(data,"DAMAGE_RELOAD","duration_ticks",(int)PlayerPerkState.KILL_CLIP_TICKS),
            state.outlawUntil(), state.oneForAllUntil(), state.oneForAllWindowUntil(), false,
            state.oneForAllTargets(), state.weaponId(), 0));
    }

    /** A weapon change must not erase another weapon's kill or the player's
     * still-running combat/movement window. Keep only these explicit histories;
     * every other transient field follows the existing full cleanup. Dead or
     * spectator players never retain a window through a late draw packet. */
    public static void weaponChanged(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) { clear(player); return; }
        clearWeapon(player,true);
        com.atlanticpho.destiny2mod.combat.SourceDivinityCombat.resetBuildup(player);
        SourceExpandedPerks.drawn(player);
    }

    public static void clear(ServerPlayer player) {
        clearWeapon(player,false);
        ExoticWeaponEffects.clear(player);
    }

    private static void clearWeapon(ServerPlayer player,boolean switching) {
        SourceExpandedPerks.clear(player,switching);
        if(!switching)player.getPersistentData().remove("d2_perk_combat_last");
        NoTimeToExplainEffects.clear(player);
        player.setData(PlayerPerkState.PLAYER_PERK_STATE.get(), PlayerPerkState.EMPTY);
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onPlayerDeath(LivingDeathEvent event) {
        if(!event.isCanceled()&&event.getEntity() instanceof ServerPlayer player){SourceExpandedPerks.allyLost(player);clear(player);SharedPerkEffects.clear(player);}
    }

    @SubscribeEvent
    public static void onLogin(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {clear(player);SharedPerkEffects.clear(player);}
    }

    @SubscribeEvent
    public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {clear(player);SharedPerkEffects.clear(player);}
    }

    @SubscribeEvent
    public static void onDimensionChange(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {clear(player);SharedPerkEffects.clear(player);}
    }

    public static boolean hasType(WeaponPerkData data, String type) {
        return data != null && findType(data, type) != null;
    }

    private static WeaponPerk findType(WeaponPerkData data, String type) {
        return TraitEffects.find(data,type);
    }
}
