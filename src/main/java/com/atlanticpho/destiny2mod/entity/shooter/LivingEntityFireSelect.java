package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.event.common.GunFireSelectEvent;
import com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunFireSelect;
import com.atlanticpho.destiny2mod.resource.modifier.AttachmentPropertyManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntityFireSelect 一致（1.21.1 适配）。
 */
public class LivingEntityFireSelect {
    private final LivingEntity shooter;
    private final ShooterDataHolder data;

    public LivingEntityFireSelect(LivingEntity shooter, ShooterDataHolder data) {
        this.shooter = shooter;
        this.data = data;
    }

    public void fireSelect() {
        if (this.data.currentGunItem == null) {
            return;
        }
        ItemStack gunItemStack = this.data.currentGunItem.get();
        if (gunItemStack!=shooter.getMainHandItem()||!(gunItemStack.getItem() instanceof AbstractGunItem gunItem)) {
            return;
        }
        if (NeoForge.EVENT_BUS.post(new GunFireSelectEvent(this.shooter, gunItemStack, LogicalSide.SERVER)).isCanceled()) {
            return;
        }
        NetworkHandler.sendToTrackingEntity(new ServerMessageGunFireSelect(this.shooter.getId(), gunItemStack), this.shooter);
        gunItem.fireSelect(this.data, gunItemStack);
        AttachmentPropertyManager.postChangeEvent(this.shooter, gunItemStack);
    }
}
