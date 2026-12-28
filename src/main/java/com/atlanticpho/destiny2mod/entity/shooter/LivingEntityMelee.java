package com.atlanticpho.destiny2mod.entity.shooter;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.event.common.GunMeleeEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.gun.AbstractGunItem;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunMelee;
import com.atlanticpho.destiny2mod.resource.index.CommonAttachmentIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData;
import com.atlanticpho.destiny2mod.resource.pojo.data.attachment.MeleeData;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunMeleeData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 与 TACZ com.tacz.guns.entity.shooter.LivingEntityMelee 一致（1.21.1 适配）。
 */
public class LivingEntityMelee {
    private final LivingEntity shooter;
    private final ShooterDataHolder data;
    private final LivingEntityDrawGun draw;

    public LivingEntityMelee(LivingEntity shooter, ShooterDataHolder data, LivingEntityDrawGun draw) {
        this.shooter = shooter;
        this.data = data;
        this.draw = draw;
    }

    public void melee() {
        com.atlanticpho.destiny2mod.combat.WeaponChargeService.cancel(this.shooter);
        if (this.data.currentGunItem == null) {
            return;
        }
        if (this.draw.getDrawCoolDown() != 0) {
            return;
        }
        if (this.data.isBolting) {
            return;
        }
        ItemStack stack = data.currentGunItem.get();
        var attack = resolve(stack);
        if (attack == null || attack.cooldown() != 0) return;
        if (NeoForge.EVENT_BUS.post(new GunMeleeEvent(shooter, stack, LogicalSide.SERVER)).isCanceled()) return;
        NetworkHandler.sendToTrackingEntity(new ServerMessageGunMelee(shooter.getId(), stack), shooter);
        data.meleeTimestamp = System.currentTimeMillis();
        data.meleePrepTickCount = (int) Math.max(0.0f, attack.prepTime() * 20.0f);
    }

    private record Attack(long cooldown, float prepTime) {}

    private Attack resolve(ItemStack stack) {
        if (!(stack.getItem() instanceof AbstractGunItem gun)) return null;
        var index = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElse(null);
        var melee = index == null ? null : index.getGunData().getMeleeData();
        if (melee == null) return null;
        var attachment = getMeleeData(gun.getAttachmentId(stack, AttachmentType.MUZZLE));
        if (attachment == null) attachment = getMeleeData(gun.getAttachmentId(stack, AttachmentType.STOCK));
        if (attachment != null)
            return new Attack(getTotalCooldownTime(melee, attachment.getCooldown()), attachment.getPrepTime());
        var base = melee.getDefaultMeleeData();
        return base == null ? null : new Attack(getTotalCooldownTime(melee, base.getCooldown()), base.getPrepTime());
    }

    public void scheduleTickMelee() {
        if (this.data.meleePrepTickCount > 0) {
            --this.data.meleePrepTickCount;
            return;
        }
        if (this.data.meleePrepTickCount == 0) {
            this.data.meleePrepTickCount = -1;
            if (this.data.currentGunItem == null) {
                return;
            }
            ItemStack gunItemStack = this.data.currentGunItem.get();
            if (gunItemStack.getItem() instanceof AbstractGunItem gunItem) {
                gunItem.melee(this.data, this.shooter, gunItemStack);
            }
        }
    }

    public long getMeleeCoolDown() {
        if (this.data.currentGunItem == null) {
            return 0L;
        }
        ItemStack gunItemStack = this.data.currentGunItem.get();
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return 0L;
        }
        var attack = resolve(gunItemStack);
        return attack == null ? -1L : attack.cooldown();
    }

    private long getTotalCooldownTime(GunMeleeData meleeData, float cooldown) {
        float total = meleeData.getCooldown() + cooldown;
        long coolDown = (long) (total * 1000.0f) - (System.currentTimeMillis() - this.data.meleeTimestamp);
        coolDown -= 5;
        return Math.max(coolDown, 0L);
    }

    private MeleeData getMeleeData(ResourceLocation attachmentId) {
        if (DefaultAssets.isEmptyAttachmentId(attachmentId)) {
            return null;
        }
        return TimelessAPI.getCommonAttachmentIndex(attachmentId)
                .map(CommonAttachmentIndex::getData)
                .map(AttachmentData::getMeleeData)
                .orElse(null);
    }
}
