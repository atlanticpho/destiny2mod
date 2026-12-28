package com.atlanticpho.destiny2mod.equipment;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 异域装备限制（整合设计方案 3.5 / 3.6）。
 * 限制玩家最多装备 1 件异域护甲 + 1 把异域武器。
 *
 * 双层防护：
 *  1) 前置拦截：物品 canEquip(stack, slot, entity) 判定「同类其他槽位已穿异域则禁止再装入」。
 *     canEquip 被 ArmorSlot.mayPlace 调用，Shift/拖拽放入前即被阻止；客户端本地判定走同一逻辑，
 *     因此不会出现「弹回后客户端仍显示已装备」的显示不同步。
 *  2) 兜底：服务器每 tick 强制扫描，某类出现第 2 件及以上异域时清槽退回背包
 *     （防命令 / 其他 mod / 存档残留等绕过前置拦截的路径），并强制客户端全量同步。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class ExoticLimitHandler {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS};
    private static final EquipmentSlot[] WEAPON = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    /** 前置拦截判定：把一件异域装入 target 槽位是否被允许（同类其他槽位已穿异域则禁止）。 */
    public static boolean canEquipExotic(LivingEntity entity, EquipmentSlot target) {
        for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())if(slot.vanilla==target)
            return com.atlanticpho.destiny2mod.armor.ArmorEquipment.canEquipExotic(entity,slot);
        EquipmentSlot[] group = switch (target) {
            case HEAD, CHEST, LEGS -> ARMOR;
            case MAINHAND, OFFHAND -> WEAPON;
            default -> null;
        };
        if (group == null) return true;
        for (EquipmentSlot s : group) {
            if (s == target) continue;
            if (isExotic(entity.getItemBySlot(s))) return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (!(p instanceof ServerPlayer sp)) return;

        // ArmorEvents owns the five-slot armor pass at HIGHEST priority.
        if (!isExotic(sp.getMainHandItem())) return;
        var stack = sp.getOffhandItem();
        if (!isExotic(stack)) return;
        sp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        sp.getInventory().add(stack);
        boolean dropped = !stack.isEmpty();
        if (dropped) sp.drop(stack, false);
        sp.containerMenu.broadcastFullState();
        sp.sendSystemMessage(Component.literal(dropped
                ? "异域武器限制：背包已满，多余的武器已掉落"
                : "异域武器限制：多余的武器已退回背包").withStyle(ChatFormatting.GOLD));
    }

    private static boolean isExotic(ItemStack st) {
        return !st.isEmpty() && st.get(ModDataComponents.RARITY.get()) == Rarity.EXOTIC;
    }
}
