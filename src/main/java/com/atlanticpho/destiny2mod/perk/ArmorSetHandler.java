package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.ArmorSet;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.perk.ArmorSetRegistry.ArmorSetDef;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 护甲套装效果（命运 2 护甲 3.0）：
 * - 同系列护甲穿戴 2 件激活 bonus2、4 件激活 bonus4（任意槽位组合，统计五个 D2 护甲槽）。
 * - 效果为自定义键值组合，支持：damage_reduction（伤害减免）、max_health（最大生命%）、movement_speed（移速%）。
 */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class ArmorSetHandler {
    private static final ResourceLocation HEALTH_BONUS_ID = ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "armor_set_health");
    private static final ResourceLocation SPEED_BONUS_ID = ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "armor_set_speed");

    private ArmorSetHandler() {
    }

    /** 统计玩家穿戴的各系列护甲件数。 */
    public static Map<String, Integer> countSeries(LivingEntity entity) {
        Map<String,Integer> counts=new HashMap<>();
        for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values()){
            var stack=com.atlanticpho.destiny2mod.armor.ArmorEquipment.get(entity,slot);
            if(stack.isEmpty()||com.atlanticpho.destiny2mod.armor.ArmorEquipment.exotic(stack))continue;
            if(stack.getItem() instanceof com.atlanticpho.destiny2mod.armor.D2ArmorPiece){
                if(com.atlanticpho.destiny2mod.armor.ArmorEquipment.matches(entity,slot,stack)){
                    var id=stack.get(ModDataComponents.ARMOR_DATA.get()).setId();
                    if(!id.isBlank())counts.merge(id,1,Integer::sum);
                }
                continue;
            }
            ArmorSet set=stack.get(ModDataComponents.ARMOR_SET.get());
            if(set!=null && !set.isEmpty())counts.merge(set.seriesId(),1,Integer::sum);
        }
        return counts;
    }

    /** 伤害减免。 */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide() || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        double reduction = 0;
        for(var entry:countSeries(event.getEntity()).entrySet()){
            var def=ArmorSetRegistry.get(entry.getKey());
            if(def!=null)reduction+=def.bonus(entry.getValue(),"damage_reduction");
        }
        if (reduction > 0) {
            event.setAmount((float) (event.getAmount() * (1.0 - Math.clamp(reduction,0,0.8))));
        }
    }

    /** 每 tick 应用属性类加成（max_health / movement_speed）。 */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        double maxHealth = 0;
        double speed = 0;
        for(var entry:countSeries(player).entrySet()){
            var def=ArmorSetRegistry.get(entry.getKey());
            if(def==null)continue;
            int pieces=entry.getValue();
            maxHealth+=def.bonus(pieces,"max_health");
            speed+=def.bonus(pieces,"movement_speed");
        }
        applyModifier(player, Attributes.MAX_HEALTH, HEALTH_BONUS_ID, maxHealth);
        applyModifier(player, Attributes.MOVEMENT_SPEED, SPEED_BONUS_ID, speed);
    }

    private static void applyModifier(Player player, Holder<Attribute> attribute, ResourceLocation id, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (instance.getModifier(id) != null && Double.compare(instance.getModifier(id).amount(),amount)==0) return;
        if (instance.getModifier(id) != null) {
            instance.removeModifier(id);
        }
        if (amount != 0) {
            instance.addTransientModifier(
                new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }
}
