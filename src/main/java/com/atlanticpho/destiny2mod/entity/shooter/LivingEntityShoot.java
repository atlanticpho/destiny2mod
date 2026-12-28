package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem;
import com.atlanticpho.destiny2mod.api.item.gun.FireMode;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunShoot;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * TACZ 操作器适配；服务器单调时钟负责射速，GunItem 使用统一弹匣计数。
 */
public class LivingEntityShoot {
    private final LivingEntity shooter;
    private final ShooterDataHolder data;
    private final LivingEntityDrawGun draw;
    private final com.atlanticpho.destiny2mod.combat.ServerShotClock shotClock = new com.atlanticpho.destiny2mod.combat.ServerShotClock();
    private final com.atlanticpho.destiny2mod.combat.ServerBurstCadence burstCadence = new com.atlanticpho.destiny2mod.combat.ServerBurstCadence();

    public LivingEntityShoot(LivingEntity shooter, ShooterDataHolder data, LivingEntityDrawGun draw) {
        this.shooter = shooter;
        this.data = data;
        this.draw = draw;
    }

    public ShootResult shoot(Supplier<Float> pitch, Supplier<Float> yaw, long ignoredClientTimestamp) {
        return shootReceived(pitch,yaw,System.nanoTime());
    }
    public ShootResult shootReceived(Supplier<Float> pitch,Supplier<Float> yaw,long receivedAt) {
        if(com.atlanticpho.destiny2mod.combat.WeaponVolleyService.active(shooter))return ShootResult.COOL_DOWN;
        if(shooter instanceof net.minecraft.server.level.ServerPlayer p)com.atlanticpho.destiny2mod.mobility.EmoteService.cancel(p);
        if(shooter.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.SparrowEntity)return ShootResult.COOL_DOWN;
        if(this.shooter.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ARC_BUSY.get())>0)return ShootResult.COOL_DOWN;
        if (this.data.currentGunItem == null) {
            return ShootResult.NOT_DRAW;
        }
        ItemStack gunItemStack = this.data.currentGunItem.get();
        if (!this.shooter.isAlive() || gunItemStack != this.shooter.getMainHandItem()) return ShootResult.NOT_DRAW;
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return ShootResult.NOT_GUN;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(gunId);
        if (gunIndex.isEmpty()) {
            return ShootResult.ID_NOT_EXIST;
        }
        CommonGunIndex index = gunIndex.get();
        if (!(iGun instanceof AbstractGunItem)) return ShootResult.NOT_GUN;
        if (iGun instanceof com.atlanticpho.destiny2mod.item.GunItem gun
                && this.shooter instanceof net.minecraft.server.level.ServerPlayer player) {
            // Advance authoritative feeds before making an attack decision,
            // even when input precedes the regular player tick.
            this.data.reloadStateType = gun.tickReload(this.data, gunItemStack, player).getStateType();
        }
        long coolDown = cooldownAt(receivedAt, index, iGun.getFireMode(gunItemStack));

        if (coolDown == -1) {
            return ShootResult.UNKNOWN_FAIL;
        }
        if (coolDown > 0) {
            return ShootResult.COOL_DOWN;
        }
        if (iGun.isUseHeat(gunItemStack) && iGun.isOverHeat(gunItemStack)) {
            return ShootResult.OVER_HEAT;
        }
        if (this.data.reloadStateType.isReloading()
            && index.getGunData().getBolt() != Bolt.MANUAL_ACTION && index.getGunData().getSegmentedReload() == null) {
            // 泵动枪换弹中允许射击打断（射击时清装填会话，保留已装发数）；其他枪型换弹中禁止射击
            return ShootResult.IS_RELOADING;
        }
        if (this.draw.getDrawCoolDown() > 0) {
            return ShootResult.IS_DRAWING;
        }
        if (this.data.isBolting) {
            return ShootResult.IS_BOLTING;
        }
        if (this.data.sprintTimeS > 0) {
            return ShootResult.IS_SPRINTING;
        }
        IGunOperator operator = IGunOperator.fromLivingEntity(this.shooter);
        Bolt boltType = index.getGunData().getBolt();
        boolean hasBulletInBarrel=false,canShoot;
        // Our GunItem stores the ready round in the magazine count (including manual action).
        // Do not let a stale TACZ barrel flag authorize an empty-magazine shot.
        if (iGun instanceof com.atlanticpho.destiny2mod.item.GunItem) {
            canShoot = com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gunItemStack)
                && shooter instanceof net.minecraft.world.entity.player.Player p
                ? com.atlanticpho.destiny2mod.combat.HeatWeapons.canShoot(p,gunItemStack)
                : iGun.getCurrentAmmoCount(gunItemStack) > 0;
        } else {
            hasBulletInBarrel = boltType != Bolt.OPEN_BOLT && iGun.hasBulletInBarrel(gunItemStack);
            canShoot = hasBulletInBarrel || iGun.getCurrentAmmoCount(gunItemStack)>0
                || iGun.isInfiniteAmmo(gunItemStack) || iGun.hasInventoryAmmo(this.shooter, gunItemStack, operator.needCheckAmmo());
        }
        if(shooter instanceof net.minecraft.world.entity.player.Player healer
            && com.atlanticpho.destiny2mod.combat.RenegadesExotics.healingTarget(healer,gunItemStack)!=null)canShoot=true;
        if (!canShoot) {
            return ShootResult.NO_AMMO;
        }
        if (com.atlanticpho.destiny2mod.combat.WeaponChargeProfile.active(gunItemStack,shooter)!=null && (!(shooter instanceof net.minecraft.server.level.ServerPlayer p)
                || !com.atlanticpho.destiny2mod.combat.WeaponChargeService.ready(p))) return ShootResult.COOL_DOWN;
        if (NeoForge.EVENT_BUS.post(new GunShootEvent(this.shooter, gunItemStack, LogicalSide.SERVER)).isCanceled()) {
            return ShootResult.FORGE_EVENT_CANCEL;
        }
        if (!(iGun instanceof com.atlanticpho.destiny2mod.item.GunItem)
            && boltType == Bolt.CLOSED_BOLT && !hasBulletInBarrel) {
            if (iGun.useInventoryAmmo(gunItemStack)) {
                this.consumeAmmoFromPlayer(1, gunItemStack, operator.needCheckAmmo());
            } else {
                iGun.reduceCurrentAmmoCount(gunItemStack);
            }
            iGun.setBulletInBarrel(gunItemStack, true);
        }
        this.data.shotChargeFraction=0;
        if(com.atlanticpho.destiny2mod.combat.WeaponChargeProfile.active(gunItemStack,shooter)!=null && shooter instanceof net.minecraft.server.level.ServerPlayer p)
            this.data.shotChargeFraction=com.atlanticpho.destiny2mod.combat.WeaponChargeService.consumeForShot(p);
        FireMode acceptedMode = iGun.getFireMode(gunItemStack);
        long acceptedInterval=acceptedMode==FireMode.BURST?index.getGunData().getBurstShootInterval()
            :index.getGunData().getShootInterval(this.shooter,acceptedMode);
        var announcement=new ServerMessageGunShoot(this.shooter.getId(),
            com.atlanticpho.destiny2mod.combat.RenegadesExotics.announcement(shooter,gunItemStack),acceptedInterval);
        NetworkHandler.sendToTrackingEntity(announcement,this.shooter);
        this.data.lastShootTimestamp = this.data.shootTimestamp;
        this.data.shootTimestamp = System.currentTimeMillis() - this.data.baseTimestamp;

        if (acceptedMode == FireMode.BURST) {
            var burst = index.getGunData().getBurstData();
            this.shotClock.acceptAt(this.burstCadence.afterAcceptedAt(
                gunId + ":" + com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(gunItemStack),
                burst.getCount(), acceptedInterval,
                (long) (burst.getMinInterval() * 1000.0d),receivedAt),receivedAt);
        } else {
            this.burstCadence.clear();
            this.shotClock.acceptAt(acceptedInterval,receivedAt);
        }
        if (iGun instanceof AbstractGunItem gunItem) {
            this.data.acceptedShotInterval=acceptedInterval;
            try {gunItem.shoot(this.data, gunItemStack, pitch, yaw, this.shooter);}
            finally {this.data.shotChargeFraction=0;this.data.acceptedShotInterval=0;}
        }
        return ShootResult.SUCCESS;
    }

    public long getShootCoolDown() {return cooldownAt(System.nanoTime());}
    private long cooldownAt(long receivedAt) {
        if (this.data.currentGunItem == null) return 0L;
        ItemStack stack = this.data.currentGunItem.get();
        if (!(stack.getItem() instanceof IGun gun)) return 0L;
        var index = TimelessAPI.getCommonGunIndex(gun.getGunId(stack));
        if (index.isEmpty()) return -1L;
        return cooldownAt(receivedAt,index.get(),gun.getFireMode(stack));
    }
    private long cooldownAt(long receivedAt,CommonGunIndex index,FireMode mode) {
        long interval = mode == FireMode.BURST
            ? index.getGunData().getBurstShootInterval()
            : index.getGunData().getShootInterval(this.shooter, mode);
        return this.shotClock.remainingAt(interval,receivedAt);
    }

    /** Kept for callers using the old signature; client timestamps have no authority. */
    public long getShootCoolDown(long ignoredClientTimestamp) {
        return getShootCoolDown();
    }
    public void consumeAmmoFromPlayer(int ammoCount, ItemStack gunItemStack, boolean needCheckAmmo) {
        if (!(gunItemStack.getItem() instanceof AbstractGunItem gunItem)) {
            return;
        }
        if (!needCheckAmmo) {
            return;
        }
        if (gunItem.useDummyAmmo(gunItemStack)) {
            gunItem.findAndExtractDummyAmmo(gunItemStack, ammoCount);
            return;
        }
        IItemHandler handler = this.shooter.getCapability(Capabilities.ItemHandler.ENTITY);
        if (handler != null) {
            gunItem.findAndExtractInventoryAmmo(handler, gunItemStack, ammoCount);
        }
    }
}
