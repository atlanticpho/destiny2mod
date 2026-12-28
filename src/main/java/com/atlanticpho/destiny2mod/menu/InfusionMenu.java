package com.atlanticpho.destiny2mod.menu;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.infusion.InfusionConfig;
import com.atlanticpho.destiny2mod.item.DestinyEquipmentItem;
import com.atlanticpho.destiny2mod.light.LightLevelCalculator;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 灌注容器（整合设计方案 Phase 4）。
 * 3 个槽位：目标装备 / 材料装备 / 材料物品（默认绿宝石）+ 1 个灌注动作（由客户端按钮 + 网络包触发）。
 * 灌注规则：
 *   - 成功率 100%。
 *   - 目标稀有度 <= 材料稀有度（异域只能用异域灌注）。
 *   - 消耗：material_count 个材料物品 + xp_cost 级玩家经验（配置化）。
 *   - 结果：目标光等 = 材料光等；材料装备消失。
 *   - 耐久为 0 的装备不可作为目标。
 */
public class InfusionMenu extends AbstractContainerMenu {
    public static final int TARGET_SLOT = 0;
    public static final int MATERIAL_SLOT = 1;
    public static final int COST_SLOT = 2;

    private final Container container = new SimpleContainer(3);
    private final ContainerLevelAccess access;

    public InfusionMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, ContainerLevelAccess.NULL);
    }

    public InfusionMenu(int id, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModRegistry.INFUSION_MENU.get(), id);
        this.access = access;

        // 槽位坐标对齐原版锻造台纹理（8/26/44,48 一排）。
        // 注意：菜单槽位索引 = addSlot 添加顺序，必须与 TARGET_SLOT=0/MATERIAL_SLOT=1/COST_SLOT=2 常量一致。
        // 目标装备槽（任意命运2装备）→ 中间
        this.addSlot(new Slot(container, TARGET_SLOT, 26, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isEquipment(stack);
            }
        });
        // 材料装备槽 → 右边
        this.addSlot(new Slot(container, MATERIAL_SLOT, 44, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isEquipment(stack);
            }
        });
        // 材料物品槽（默认绿宝石）→ 左边
        this.addSlot(new Slot(container, COST_SLOT, 8, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(InfusionConfig.materialItem());
            }
        });

        // 玩家背包：27 + 快捷栏 9
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    /** 客户端/服务端共用的前置校验：按钮是否可点。 */
    public boolean canInfuse() {
        ItemStack target = this.getSlot(TARGET_SLOT).getItem();
        ItemStack material = this.getSlot(MATERIAL_SLOT).getItem();
        ItemStack cost = this.getSlot(COST_SLOT).getItem();
        if (target.isEmpty() || material.isEmpty()) return false;
        if (!(isEquipment(target))
            || !(isEquipment(material))) return false;
        if (!cost.is(InfusionConfig.materialItem())) return false;
        if (isBroken(target)) return false;
        Rarity tr = rarity(target);
        Rarity mr = rarity(material);
        if (tr == null || mr == null) return false;
        // 目标稀有度 <= 材料稀有度（异域只能异域）
        if (mr.ordinal() < tr.ordinal()) return false;
        int tl = LightLevelCalculator.getStackLight(target);
        int ml = LightLevelCalculator.getStackLight(material);
        if (ml <= tl) return false;
        if (cost.getCount() < InfusionConfig.materialCount()) return false;
        return true;
    }

    /** 服务端执行灌注（由 InfuseRequestPacket 触发）。 */
    public void infuse(ServerPlayer player) {
        if (player.containerMenu != this || !stillValid(player)) return;
        if (!canInfuse()) {
            player.sendSystemMessage(Component.literal("灌注条件不满足").withStyle(ChatFormatting.RED));
            return;
        }
        boolean creative = player.isCreative();
        // 创造模式不消耗经验；生存模式需足够经验等级。
        if (!creative && player.experienceLevel < InfusionConfig.xpCost()) {
            player.sendSystemMessage(Component.literal("经验不足，需要 " + InfusionConfig.xpCost() + " 级").withStyle(ChatFormatting.RED));
            return;
        }

        ItemStack target = this.getSlot(TARGET_SLOT).getItem();
        ItemStack material = this.getSlot(MATERIAL_SLOT).getItem();
        int ml = LightLevelCalculator.getStackLight(material);

        target.set(ModDataComponents.LIGHT_LEVEL.get(), ml);
        this.getSlot(MATERIAL_SLOT).set(ItemStack.EMPTY); // 材料装备消失
        // 创造模式不消耗绿宝石与经验；生存模式正常扣除。
        if (!creative) {
            this.getSlot(COST_SLOT).getItem().shrink(InfusionConfig.materialCount()); // 消耗材料物品
            player.giveExperienceLevels(-InfusionConfig.xpCost()); // 消耗经验
        }

        this.broadcastChanges();
        player.sendSystemMessage(Component.literal(
            "灌注成功：" + rarity(target).getSerializedName() + " 装备光等提升至 " + ml
        ).withStyle(ChatFormatting.GOLD));
    }

    private static Rarity rarity(ItemStack s) {
        return s.get(ModDataComponents.RARITY.get());
    }

    private static boolean isBroken(ItemStack s) {
        return s.getMaxDamage() > 0 && s.getDamageValue() >= s.getMaxDamage();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            itemstack = stack.copy();
            if (index < 3) {
                if (!this.moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
            } else {
                if (isEquipment(stack)) {
                    if (!this.moveItemStackTo(stack, 0, 2, false)) return ItemStack.EMPTY;
                } else if (stack.is(InfusionConfig.materialItem())) {
                    if (!this.moveItemStackTo(stack, COST_SLOT, COST_SLOT + 1, false)) return ItemStack.EMPTY;
                } else {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (stack.getCount() == itemstack.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
        }
        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate((level, pos) ->
            level.getBlockState(pos).getBlock() instanceof com.atlanticpho.destiny2mod.block.InfusionTableBlock
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0, true);
    }

    /** 关闭界面时把槽位中的装备/材料归还玩家（否则瞬态容器内容会丢失）。 */
    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            this.clearContainer(player, this.container);
        }
    }

    public Container getContainer() {
        return container;
    }
    private static boolean isEquipment(ItemStack stack) {
        return stack.getItem() instanceof DestinyEquipmentItem || stack.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece;
    }

}
