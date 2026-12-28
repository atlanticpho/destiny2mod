package com.atlanticpho.destiny2mod.api.item.gun;

import com.atlanticpho.destiny2mod.api.DefaultAssets;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.api.item.IAmmo;
import com.atlanticpho.destiny2mod.api.item.IAmmoBox;
import com.atlanticpho.destiny2mod.api.item.IAttachment;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.item.builder.AmmoItemBuilder;
import com.atlanticpho.destiny2mod.entity.shooter.ShooterDataHolder;
import com.atlanticpho.destiny2mod.item.DestinyEquipmentItem;
import com.atlanticpho.destiny2mod.item.SlotType;
import com.atlanticpho.destiny2mod.resource.index.CommonAmmoIndex;
import com.atlanticpho.destiny2mod.resource.index.CommonGunIndex;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.FeedType;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.MagazineLockType;
import com.atlanticpho.destiny2mod.util.AllowAttachmentTagMatcher;
import com.atlanticpho.destiny2mod.util.AttachmentDataUtils;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 与 TACZ com.tacz.guns.api.item.gun.AbstractGunItem 一致（1.21.1 适配）。
 * 架构适配：项目基类为 DestinyEquipmentItem（extends Item），等价 TACZ 的 extends Item。
 * 客户端 tooltip（GunTooltip/弹药条）与创造模式填充（GunItemBuilder）在后续阶段接入。
 */
public abstract class AbstractGunItem extends DestinyEquipmentItem implements IGun {
    private boolean overHeatLock;

    protected AbstractGunItem(SlotType slot, Item.Properties properties) {
        super(slot, properties);
        this.overHeatLock = false;
    }

    // ===== TACZ AbstractGunItem 抽象方法（由子类实现） =====

    public abstract boolean startBolt(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter);

    public abstract boolean tickBolt(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter);

    public abstract void shoot(ShooterDataHolder data, ItemStack gunItemStack, Supplier<Float> pitch, Supplier<Float> yaw, LivingEntity shooter);

    public abstract boolean startReload(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter);

    public abstract ReloadState tickReload(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter);

    public abstract void interruptReload(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter);

    public abstract void fireSelect(ShooterDataHolder data, ItemStack gunItemStack);

    public abstract void melee(ShooterDataHolder data, LivingEntity attacker, ItemStack gunItemStack);

    // ===== 具体方法（与 TACZ AbstractGunItem 一致） =====

    public void doBulletSpread(ShooterDataHolder data, ItemStack gunItemStack, LivingEntity shooter, Projectile projectile, int bulletIndex, float pitch, float yaw, float inaccuracy, float velocity) {
        projectile.shootFromRotation(shooter, pitch, yaw, 0.0f, velocity, inaccuracy);
    }

    public boolean canReload(LivingEntity entity, ItemStack gunItemStack) {
        ResourceLocation gunId = this.getGunId(gunItemStack);
        CommonGunIndex gunIndex = TimelessAPI.getCommonGunIndex(gunId).orElse(null);
        if (gunIndex == null) {
            return false;
        }
        if (this.useInventoryAmmo(gunItemStack)) {
            if (this.getMagazineLockType(gunItemStack) == MagazineLockType.DISABLED) {
                return false;
            }
            return true;
        }
        int ammoCount = this.getCurrentAmmoCount(gunItemStack);
        int maxAmmo = AttachmentDataUtils.getAmmoCountWithAttachment(gunItemStack, gunIndex.getGunData());
        if (ammoCount >= maxAmmo) {
            return false;
        }
        if (this.useDummyAmmo(gunItemStack)) {
            return this.getDummyAmmoAmount(gunItemStack) > 0;
        }
        IItemHandler handler = entity.getCapability(Capabilities.ItemHandler.ENTITY);
        if (handler == null) {
            return false;
        }
        return this.hasInventoryAmmo(gunItemStack, handler);
    }

    public void dropAllAmmo(Player player, ItemStack gunItemStack) {
        if (this.useInventoryAmmo(gunItemStack)) {
            return;
        }
        if (this.isInfiniteAmmo(gunItemStack)) {
            return;
        }
        int ammoCount = this.getCurrentAmmoCount(gunItemStack);
        if (ammoCount <= 0) {
            return;
        }
        ResourceLocation gunId = this.getGunId(gunItemStack);
        TimelessAPI.getCommonGunIndex(gunId).ifPresent(gunIndex -> this.dropAllAmmo(gunItemStack, ammoCount, player, gunIndex));
    }

    private void dropAllAmmo(ItemStack gunItemStack, int ammoCount, Player player, CommonGunIndex gunIndex) {
        if (this.useDummyAmmo(gunItemStack)) {
            this.setCurrentAmmoCount(gunItemStack, 0);
            if (gunIndex.getGunData().getReloadData().getType() == FeedType.FUEL) {
                return;
            }
            this.addDummyAmmoAmount(gunItemStack, ammoCount);
            return;
        }
        ResourceLocation ammoId = gunIndex.getGunData().getAmmoId();
        if (player.isCreative()) {
            this.setCurrentAmmoCount(gunItemStack, AttachmentDataUtils.getAmmoCountWithAttachment(gunItemStack, gunIndex.getGunData()));
            return;
        }
        if (gunIndex.getGunData().getReloadData().getType() == FeedType.FUEL) {
            this.setCurrentAmmoCount(gunItemStack, 0);
            return;
        }
        TimelessAPI.getCommonAmmoIndex(ammoId).ifPresent(ammoIndex -> this.dropAllAmmo(ammoCount, ammoId, player, gunItemStack, ammoIndex));
    }

    private void dropAllAmmo(int ammoCount, ResourceLocation ammoId, Player player, ItemStack gunItemStack, CommonAmmoIndex ammoIndex) {
        int stackSize = ammoIndex.getStackSize();
        int remaining = ammoCount;
        int stacks = remaining / (stackSize + 1);
        for (int i = 0; i <= stacks; ++i) {
            int count = Math.min(remaining, stackSize);
            ItemStack ammoStack = AmmoItemBuilder.create().setId(ammoId).setCount(count).build();
            ItemHandlerHelper.giveItemToPlayer(player, ammoStack);
            remaining -= stackSize;
        }
        this.setCurrentAmmoCount(gunItemStack, 0);
    }

    public int findAndExtractInventoryAmmos(IItemHandler handler, ItemStack gunItemStack, int ammoCount) {
        return this.findAndExtractInventoryAmmo(handler, gunItemStack, ammoCount);
    }

    public int findAndExtractInventoryAmmo(IItemHandler handler, ItemStack gunItemStack, int ammoCount) {
        int needAmmo = ammoCount;
        for (int i = 0; i < handler.getSlots(); ++i) {
            ItemStack stack = handler.getStackInSlot(i);
            Item item = stack.getItem();
            if (item instanceof IAmmo ammo) {
                if (ammo.isAmmoOfGun(gunItemStack, stack)) {
                    ItemStack extracted = handler.extractItem(i, needAmmo, false);
                    needAmmo -= extracted.getCount();
                    if (needAmmo <= 0) {
                        break;
                    }
                }
            }
            item = stack.getItem();
            if (item instanceof IAmmoBox ammoBox) {
                if (ammoBox.isAmmoBoxOfGun(gunItemStack, stack)) {
                    int ammoBoxCount = ammoBox.getAmmoCount(stack);
                    int extractCount = Math.min(ammoBoxCount, needAmmo);
                    int remaining = ammoBoxCount - extractCount;
                    ammoBox.setAmmoCount(stack, remaining);
                    if (remaining <= 0) {
                        ammoBox.setAmmoId(stack, DefaultAssets.EMPTY_AMMO_ID);
                    }
                    needAmmo -= extractCount;
                    if (needAmmo <= 0) {
                        break;
                    }
                }
            }
        }
        return ammoCount - needAmmo;
    }

    public int findAndExtractDummyAmmo(ItemStack gunItemStack, int ammoCount) {
        int dummyAmmo = this.getDummyAmmoAmount(gunItemStack);
        int extractCount = Math.min(dummyAmmo, ammoCount);
        this.addDummyAmmoAmount(gunItemStack, -extractCount);
        return extractCount;
    }

    public boolean useInventoryAmmo(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return false;
            }
            return gunIndex.get().getGunData().getReloadData().getType() == FeedType.INVENTORY;
        }
        return false;
    }

    public boolean hasInventoryAmmo(LivingEntity entity, ItemStack gunItemStack, boolean needCheckAmmo) {
        if (!this.useInventoryAmmo(gunItemStack)) {
            return false;
        }
        if (!needCheckAmmo) {
            return true;
        }
        if (this.useDummyAmmo(gunItemStack)) {
            return this.getDummyAmmoAmount(gunItemStack) > 0;
        }
        IItemHandler handler = entity.getCapability(Capabilities.ItemHandler.ENTITY);
        if (handler == null) {
            return false;
        }
        return this.hasInventoryAmmo(gunItemStack, handler);
    }

    private boolean hasInventoryAmmo(ItemStack gunItemStack, IItemHandler handler) {
        for (int i = 0; i < handler.getSlots(); ++i) {
            ItemStack stack = handler.getStackInSlot(i);
            Item item = stack.getItem();
            if (item instanceof IAmmo ammo) {
                if (ammo.isAmmoOfGun(gunItemStack, stack)) {
                    return true;
                }
            }
            item = stack.getItem();
            if (item instanceof IAmmoBox ammoBox) {
                if (ammoBox.isAmmoBoxOfGun(gunItemStack, stack)) {
                    return true;
                }
            }
        }
        return false;
    }

    public int getRPM(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return 300;
            }
            return gunIndex.get().getGunData().getRoundsPerMinute(this.getFireMode(gunItemStack));
        }
        return 300;
    }

    public boolean isUseHeat(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return false;
            }
            return gunIndex.get().getGunData().getHeatData().isUseHeat();
        }
        return false;
    }

    public boolean isInfiniteAmmo(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return false;
            }
            return gunIndex.get().getGunData().getHeatData().isInfiniteAmmo();
        }
        return false;
    }

    public MagazineLockType getMagazineLockType(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return MagazineLockType.DISABLED;
            }
            return gunIndex.get().getGunData().getHeatData().getMagazineLockType();
        }
        return MagazineLockType.DISABLED;
    }

    public boolean isOverHeat(ItemStack gunItemStack) {
        if (!this.isUseHeat(gunItemStack)) {
            return false;
        }
        if (this.overHeatLock) {
            if (this.getHeatCount(gunItemStack) <= 0) {
                this.overHeatLock = false;
            }
            return this.overHeatLock;
        }
        this.overHeatLock = this.getHeatCount(gunItemStack) >= this.getUpperLimit(gunItemStack);
        return this.overHeatLock;
    }

    public int getUpperLimit(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return 0;
            }
            return gunIndex.get().getGunData().getHeatData().getUpperLimit();
        }
        return 0;
    }

    public int getHeatRate(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return 0;
            }
            return gunIndex.get().getGunData().getHeatData().getHeatRate();
        }
        return 0;
    }

    public int getCoolingRate(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return 0;
            }
            return gunIndex.get().getGunData().getHeatData().getCoolingRate();
        }
        return 0;
    }

    public int getCoolingDelay(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return 0;
            }
            return (int) (gunIndex.get().getGunData().getHeatData().getCoolingDelay() * 1000.0f);
        }
        return 0;
    }

    public int getOverHeatTime(ItemStack gunItemStack) {
        if (gunItemStack.getItem() instanceof IGun) {
            Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(this.getGunId(gunItemStack));
            if (gunIndex.isEmpty()) {
                return 0;
            }
            return (int) (gunIndex.get().getGunData().getHeatData().getOverHeatTime() * 1000.0f);
        }
        return 0;
    }

    public boolean allowAttachment(ItemStack gunItemStack, ItemStack attachmentStack) {
        IAttachment attachment = IAttachment.getIAttachmentOrNull(attachmentStack);
        IGun iGun = IGun.getIGunOrNull(gunItemStack);
        if (iGun == null || attachment == null) {
            return false;
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        ResourceLocation attachmentId = attachment.getAttachmentId(attachmentStack);
        return AllowAttachmentTagMatcher.match(gunId, attachmentId);
    }

    public boolean allowAttachmentType(ItemStack gunItemStack, AttachmentType attachmentType) {
        IGun iGun = IGun.getIGunOrNull(gunItemStack);
        if (iGun == null) {
            return false;
        }
        return TimelessAPI.getCommonGunIndex(iGun.getGunId(gunItemStack))
                .map(index -> index.getGunData().getAllowAttachments())
                .map(list -> list != null && list.contains(attachmentType))
                .orElse(false);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        return true;
    }

    @Override
    public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(ItemStack gunItemStack) {
        if (!(gunItemStack.getItem() instanceof IGun iGun)) {
            return java.util.Optional.empty();
        }
        ResourceLocation gunId = iGun.getGunId(gunItemStack);
        java.util.Optional<CommonGunIndex> gunIndex = TimelessAPI.getCommonGunIndex(gunId);
        if (gunIndex.isEmpty()) {
            return java.util.Optional.empty();
        }
        ResourceLocation ammoId = gunIndex.get().getGunData().getAmmoId();
        return java.util.Optional.of(new com.atlanticpho.destiny2mod.inventory.tooltip.GunTooltip(gunItemStack, iGun, ammoId, gunIndex.get()));
    }
}
