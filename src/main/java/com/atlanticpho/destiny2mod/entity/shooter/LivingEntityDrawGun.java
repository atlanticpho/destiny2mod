package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.event.common.GunDrawEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunDraw;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntityDrawGun 一致（1.21.1 适配）。
 */
public class LivingEntityDrawGun {
    private final LivingEntity shooter;
    private final ShooterDataHolder data;
    private ItemStack drawn = ItemStack.EMPTY;

    public LivingEntityDrawGun(LivingEntity shooter, ShooterDataHolder data) {
        this.shooter = shooter;
        this.data = data;
    }

    public void draw(Supplier<ItemStack> gunItemSupplier) {
        com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.clear(this.shooter);
        com.atlanticpho.destiny2mod.combat.WeaponChargeService.cancel(this.shooter);
        this.data.initialData();
        this.shooter.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get(), 0L);
        this.shooter.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPIN_LAST_MS.get(), 0L);
        if (this.data.drawTimestamp == -1) {
            this.data.drawTimestamp = System.currentTimeMillis();
        }
        long drawTime = System.currentTimeMillis() - this.data.drawTimestamp;
        if (drawTime >= 0) {
            if (drawTime < this.data.currentPutAwayTimeS * 1000.0f) {
                // 收枪尚未完成：冷却起点后移剩余收枪时间（收枪动作抵扣部分拔枪冷却），不做未来累积
                this.data.drawTimestamp = System.currentTimeMillis()
                    + (long) (this.data.currentPutAwayTimeS * 1000.0f) - drawTime;
            } else {
                // 收枪早已完成：拔枪冷却从现在起算
                this.data.drawTimestamp = System.currentTimeMillis();
            }
        }
        ItemStack previousGunItem = drawn;
        // 切枪打断泵动逐发装填：清除装填会话（已装发数保留），并取消挂起的换弹状态
        if (this.shooter instanceof net.minecraft.server.level.ServerPlayer sp) {
            com.atlanticpho.destiny2mod.item.GunItem.clearReloadSession(sp);
            sp.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_RELOAD_UNTIL.get(), 0L);
            sp.getPersistentData().remove("d2_native_auto_reload_at");
            sp.getPersistentData().remove("d2_native_auto_reload_weapon");
        }
        ItemStack currentGunItem = gunItemSupplier.get();
        drawn = currentGunItem.copy();
        NeoForge.EVENT_BUS.post(new GunDrawEvent(this.shooter, previousGunItem, currentGunItem, LogicalSide.SERVER));
        NetworkHandler.sendToTrackingEntity(new ServerMessageGunDraw(this.shooter.getId(), currentGunItem), this.shooter);
        this.data.currentGunItem = gunItemSupplier;
        AttachmentPropertyManager.postChangeEvent(this.shooter, currentGunItem);
        // W4.2：切枪清空武器 Trait 运行时状态（狂暴/杀戮弹夹等不跨枪延续）
        if (this.shooter instanceof net.minecraft.server.level.ServerPlayer sp) {
            com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.weaponChanged(sp);
        }
        this.updatePutAwayTime();
    }

    public long getDrawCoolDown() {
        if (this.data.currentGunItem == null) {
            return 0L;
        }
        ItemStack stack = this.data.currentGunItem.get();
        if (!(stack.getItem() instanceof IGun iGun)) {
            return 0L;
        }
        ResourceLocation gunId = iGun.getGunId(stack);
        return TimelessAPI.getCommonGunIndex(gunId)
                .map(index -> {
                    long coolDown = (long) (index.getGunData().getDrawTime() * 1000.0f * com.atlanticpho.destiny2mod.perk.WeaponStats.actionTime(stack,"draw")) - (System.currentTimeMillis() - this.data.drawTimestamp);
                    coolDown -= 5;
                    return Math.max(coolDown, 0L);
                })
                .orElse(-1L);
    }

    private void updatePutAwayTime() {
        ItemStack stack = this.data.currentGunItem != null ? this.data.currentGunItem.get() : ItemStack.EMPTY;
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) {
            this.data.currentPutAwayTimeS = 0.0f;
            return;
        }
        Optional<com.atlanticpho.destiny2mod.resource.index.CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(iGun.getGunId(stack));
        this.data.currentPutAwayTimeS = gunIndex.map(index -> index.getGunData().getPutAwayTime() * com.atlanticpho.destiny2mod.perk.WeaponStats.actionTime(stack,"put_away")).orElse(0.0f);
    }
}
