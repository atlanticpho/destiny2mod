package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.api.event.common.GunReloadEvent;
import com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.Bolt;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.MagazineLockType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntityReload 一致（1.21.1 适配）。
 */
public class LivingEntityReload {
    private final LivingEntity shooter;
    private final ShooterDataHolder data;
    private final LivingEntityDrawGun draw;
    private final LivingEntityShoot shoot;

    public LivingEntityReload(LivingEntity shooter, ShooterDataHolder data, LivingEntityDrawGun draw, LivingEntityShoot shoot) {
        this.shooter = shooter;
        this.data = data;
        this.draw = draw;
        this.shoot = shoot;
    }

    public void reload() {
        com.atlanticpho.destiny2mod.combat.WeaponChargeService.cancel(this.shooter);
        if (this.data.currentGunItem == null) {
            return;
        }
        ItemStack gunItemStack = this.data.currentGunItem.get();
        if (!(gunItemStack.getItem() instanceof AbstractGunItem gunItem)) {
            return;
        }
        ResourceLocation qid = gunItem.getGunId(gunItemStack);
        TimelessAPI.getCommonGunIndex(qid).ifPresent(index -> this.reload(gunItem, gunItemStack, index));
    }

    private void reload(AbstractGunItem gunItem, ItemStack gunItemStack, CommonGunIndex gunIndex) {
        if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gunItemStack)
            &&this.shooter instanceof net.minecraft.server.level.ServerPlayer player){
            com.atlanticpho.destiny2mod.combat.HeatWeapons.reload(player,gunItemStack);return;
        }
        if (gunItem.useInventoryAmmo(gunItemStack) && gunItem.getMagazineLockType(gunItemStack) == MagazineLockType.DISABLED) {
            return;
        }
        if (this.data.reloadStateType.isReloading()) {
            return;
        }
        if (this.shoot.getShootCoolDown() > 0
            && gunIndex.getGunData().getBolt() != Bolt.MANUAL_ACTION) {
            // 泵动枪放行：射击后 bolt 节奏内按 R 应立即换弹（换弹不是射击，不受射速冷却限制）
            return;
        }
        if (this.draw.getDrawCoolDown() > 0) {
            return;
        }
        if (this.data.isBolting) {
            return;
        }
        // 满弹不可换弹（无论创造模式，needCheckAmmo 创造模式为 false 会短路 canReload）
        int currentAmmo = gunItem.getCurrentAmmoCount(gunItemStack);
        int maxAmmo = com.atlanticpho.destiny2mod.util.AttachmentDataUtils.getAmmoCountWithAttachment(gunItemStack, gunIndex.getGunData());
        boolean hone=com.atlanticpho.destiny2mod.perk.RollEffects.honeRequested(this.shooter,gunItemStack,currentAmmo);
        if (com.atlanticpho.destiny2mod.perk.RollEffects.honedLoaded(gunItemStack))return;
        if (!hone && currentAmmo >= maxAmmo) {
            return;
        }
        IGunOperator operator = IGunOperator.fromLivingEntity(this.shooter);
        if (!hone && operator.needCheckAmmo() && !gunItem.canReload(this.shooter, gunItemStack)) {
            return;
        }
        if (NeoForge.EVENT_BUS.post(new GunReloadEvent(this.shooter, gunItemStack, LogicalSide.SERVER)).isCanceled()) {
            return;
        }
        Bolt boltType = gunIndex.getGunData().getBolt();
        int ammoCount = gunItem.getCurrentAmmoCount(gunItemStack) + (gunItem.hasBulletInBarrel(gunItemStack) && boltType != Bolt.OPEN_BOLT ? 1 : 0);
        if (ammoCount > 0 || gunItem.useInventoryAmmo(gunItemStack)) {
            this.data.reloadStateType = ReloadState.StateType.TACTICAL_RELOAD_FEEDING;
        } else {
            this.data.reloadStateType = ReloadState.StateType.EMPTY_RELOAD_FEEDING;
        }
        this.data.reloadTimestamp = System.currentTimeMillis();
        if (!gunItem.startReload(this.data, gunItemStack, this.shooter)) {
            this.data.reloadStateType = ReloadState.StateType.NOT_RELOADING;
            this.data.reloadTimestamp = -1L;
        } else if (!(gunItem instanceof com.atlanticpho.destiny2mod.item.GunItem)) {
            com.atlanticpho.destiny2mod.combat.ReloadIntent.begin(shooter);
            int duration = com.atlanticpho.destiny2mod.item.GunDataAccess.reloadTicks(gunItemStack,
                shooter instanceof net.minecraft.world.entity.player.Player p ? p : null) * 50;
            NetworkHandler.sendToTrackingEntity(ServerMessageGunReload.notification(shooter,gunItemStack,duration,false,0,0), shooter);
        }
    }

    public void cancelReload() {
        if (this.data.currentGunItem == null) {
            return;
        }
        ItemStack gunItemStack = this.data.currentGunItem.get();
        if (!(gunItemStack.getItem() instanceof AbstractGunItem gunItem)) {
            return;
        }
        // 不设 isReloading 前置：泵动取消包可能在状态刷新空窗到达（客户端已进换弹、服务端 state 尚未标记），
        // interruptReload 幂等（清会话 + 清 until），无副作用。强制重置状态防止 tickReloadState 续期。
        boolean notify=this.data.reloadTimestamp>=0||this.data.reloadStateType.isReloading()
                ||!com.atlanticpho.destiny2mod.combat.ReloadIntent.active(shooter).isEmpty();
        gunItem.interruptReload(this.data, gunItemStack, this.shooter);
        if(!notify)return;
        var notice=ServerMessageGunReload.notification(shooter,gunItemStack,0,true,0,0);
        if(shooter instanceof net.minecraft.server.level.ServerPlayer player)NetworkHandler.sendToClientPlayer(notice,player);
        NetworkHandler.sendToTrackingEntity(notice, shooter);
        this.data.reloadStateType = ReloadState.StateType.NOT_RELOADING;
        this.data.reloadTimestamp = -1L;
    }

    public ReloadState tickReloadState() {
        ReloadState reloadState = new ReloadState();
        if (this.data.reloadTimestamp == -1) {
            return reloadState;
        }
        if (this.data.currentGunItem != null) {
            ItemStack gunItemStack = this.data.currentGunItem.get();
            if (gunItemStack != null && gunItemStack.getItem() instanceof AbstractGunItem gunItem) {
                reloadState = gunItem.tickReload(this.data, gunItemStack, this.shooter);
            }
        }
        this.data.reloadStateType = reloadState.getStateType();
        if (!reloadState.getStateType().isReloading()) {
            this.data.reloadTimestamp = -1L;
        }
        return reloadState;
    }
}
