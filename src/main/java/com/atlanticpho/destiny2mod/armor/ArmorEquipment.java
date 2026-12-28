package com.atlanticpho.destiny2mod.armor;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import java.util.*;

/** Single five-slot view shared by stats, set counts, light and equip validation. */
public final class ArmorEquipment {
    public static ItemStack get(LivingEntity entity,ArmorSlot slot) {
        if(slot.vanilla!=null)return entity.getItemBySlot(slot.vanilla);
        var inventory=CuriosApi.getCuriosInventory(entity).orElse(null);
        if(inventory==null||!inventory.isSlotActive(slot.curio,0))return ItemStack.EMPTY;
        var handler=inventory.getStacksHandler(slot.curio).orElse(null);
        return handler!=null&&handler.getStacks().getSlots()>0?handler.getStacks().getStackInSlot(0):ItemStack.EMPTY;
    }
    private static ItemStack raw(LivingEntity entity,ArmorSlot slot) {
        if(slot.vanilla!=null)return entity.getItemBySlot(slot.vanilla);
        var inventory=CuriosApi.getCuriosInventory(entity).orElse(null);
        if(inventory==null)return ItemStack.EMPTY;
        var handler=inventory.getStacksHandler(slot.curio).orElse(null);
        return handler!=null&&handler.getStacks().getSlots()>0?handler.getStacks().getStackInSlot(0):ItemStack.EMPTY;
    }
    public static void set(LivingEntity entity,ArmorSlot slot,ItemStack stack) {
        if(slot.vanilla!=null){entity.setItemSlot(slot.vanilla,stack);return;}
        var inventory=CuriosApi.getCuriosInventory(entity).orElse(null);
        if(inventory==null)return;
        var handler=inventory.getStacksHandler(slot.curio).orElse(null);
        if(handler!=null&&handler.getStacks().getSlots()>0)handler.getStacks().setStackInSlot(0,stack);
    }
    public static boolean exotic(ItemStack stack) {
        var data=stack.get(ModDataComponents.ARMOR_DATA.get());
        return data!=null?data.exotic():stack.get(ModDataComponents.RARITY.get())==Rarity.EXOTIC;
    }
    public static boolean matches(LivingEntity entity,ArmorSlot slot,ItemStack stack) {
        return validIdentity(slot,stack) && stack.get(ModDataComponents.ARMOR_DATA.get()).guardianClass()==entity.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
    }
    public static boolean validIdentity(ArmorSlot slot,ItemStack stack) {
        if(!(stack.getItem() instanceof D2ArmorPiece piece))return false;
        var data=stack.get(ModDataComponents.ARMOR_DATA.get());
        var key=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!key.getNamespace().equals("destiny2mod"))return false;
        var id=key.getPath();
        if(data==null || piece.armorSlot()!=slot || !id.startsWith("armor_") || !id.endsWith(slot.suffix))return false;
        int separator=id.length()-slot.suffix.length()-1;
        if(separator<6||id.charAt(separator)!='_')return false;
        if(id.startsWith("armor_techsec_")){
            if(data.exotic()||!data.setId().equals("techsec"))return false;
            if(separator!=13){
                String style=ArmorCatalog.techsecStyle(data.guardianClass());
                if(separator!=6+style.length()||!id.startsWith(style,6))return false;
            }
        }else{
            var def=ArmorCatalog.get(data.setId());
            if(def==null||separator!=6+def.id().length()||!id.startsWith(def.id(),6)
                ||data.guardianClass()!=def.clazz()||data.exotic()!=def.exotic())return false;
        }
        return data.valid() && data.fits(slot);
    }
    public static boolean canEquip(LivingEntity entity,ArmorSlot slot,ItemStack stack) {
        return matches(entity,slot,stack) && (!exotic(stack) || canEquipExotic(entity,slot));
    }
    public static boolean canEquipExotic(LivingEntity entity,ArmorSlot target) {
        for(var slot:ArmorSlot.values())if(slot!=target && exotic(get(entity,slot)))return false;
        return true;
    }
    public static Map<ArmorSlot,ItemStack> validEquipment(LivingEntity entity) {
        var result=new EnumMap<ArmorSlot,ItemStack>(ArmorSlot.class);boolean foundExotic=false;
        for(var slot:ArmorSlot.values()) {
            var stack=get(entity,slot);if(!matches(entity,slot,stack))continue;
            if(exotic(stack)){if(foundExotic)continue;foundExotic=true;}
            result.put(slot,stack);
        }
        return result;
    }
    public static List<Integer> stats(LivingEntity entity){
        var total=new ArrayList<>(D2ArmorData.ZERO);
        collect(entity,null,total);
        if(entity instanceof net.minecraft.world.entity.player.Player player){
            com.atlanticpho.destiny2mod.ability.VoidPassives.applyStats(player,total);
            com.atlanticpho.destiny2mod.ability.ArcPassives.applyStats(player,total);
            com.atlanticpho.destiny2mod.ability.SolarPassives.applyStats(player,total);
            com.atlanticpho.destiny2mod.ability.StasisPassives.applyStats(player,total);
        }
        if(entity instanceof ServerPlayer player){
            com.atlanticpho.destiny2mod.ability.ArmorModEvents.fonts(player,total,0,total.size());
            int health=ArmorStat.HEALTH.ordinal();
            total.set(health,Math.min(200,total.get(health)+com.atlanticpho.destiny2mod.ability.ArmorModEvents.bonusHealth(player)));
        }
        return List.copyOf(total);
    }
    static int stat(LivingEntity entity,ArmorStat only){
        int value=collect(entity,only,null);
        if(entity instanceof net.minecraft.world.entity.player.Player player){
            var l=player.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
            boolean equipped=l.guardianClass()==player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
            if(equipped)value=switch(l.element()){
                case VOID -> com.atlanticpho.destiny2mod.ability.VoidPassives.applyStat(player,l,only,value);
                case ARC -> com.atlanticpho.destiny2mod.ability.ArcPassives.applyStat(player,l,only,value);
                case SOLAR -> com.atlanticpho.destiny2mod.ability.SolarPassives.applyStat(l,only,value);
                default -> value;
            };
            // Timed ally buffs can outlive a loadout change. They precede Stasis bonuses.
            if(player instanceof ServerPlayer server)
                value=com.atlanticpho.destiny2mod.ability.SolarPassives.timedStat(server,only,value);
            if(equipped&&l.element()==com.atlanticpho.destiny2mod.ability.GuardianElement.STASIS)
                value=com.atlanticpho.destiny2mod.ability.StasisPassives.applyStat(player,l,only,value);
        }
        if(entity instanceof ServerPlayer player){
            value=com.atlanticpho.destiny2mod.ability.ArmorModEvents.font(player,only.ordinal(),value);
            if(only==ArmorStat.HEALTH)value=Math.min(200,value+com.atlanticpho.destiny2mod.ability.ArmorModEvents.bonusHealth(player));
        }
        return value;
    }
    private static int collect(LivingEntity entity,ArmorStat only,List<Integer> total){
        int value=0;
        boolean exotic=false;
        for(var slot:ArmorSlot.values()){
            var stack=get(entity,slot);
            if(!matches(entity,slot,stack))continue;
            var data=stack.get(ModDataComponents.ARMOR_DATA.get());
            if(data.exotic()){if(exotic)continue;exotic=true;}
            if(only!=null)value=Math.min(200,value+data.effectiveStat(only.ordinal()));
            else for(int i=0;i<total.size();i++)total.set(i,Math.min(200,total.get(i)+data.effectiveStat(i)));
        }
        return value;
    }
    public static Map<String,Integer> sets(LivingEntity entity) {
        var result=new TreeMap<String,Integer>();
        for(var stack:validEquipment(entity).values()) {
            var data=stack.get(ModDataComponents.ARMOR_DATA.get());
            if(!data.exotic() && !data.setId().isBlank())result.merge(data.setId(),1,Integer::sum);
        }
        return Map.copyOf(result);
    }
    /** Commands or other mods can bypass mayPlace. Return invalid stacks without copying. */
    public static boolean enforce(ServerPlayer player) {
        boolean changed=false,foundExotic=false;
        var inventory=CuriosApi.getCuriosInventory(player).orElse(null);
        for(var slot:ArmorSlot.values()) {
            var stack=raw(player,slot);if(stack.isEmpty())continue;
            boolean invalid=stack.getItem() instanceof D2ArmorPiece && !matches(player,slot,stack);
            if(exotic(stack)){if(foundExotic)invalid=true;else if(!invalid)foundExotic=true;}
            if(invalid){set(player,slot,ItemStack.EMPTY);com.atlanticpho.destiny2mod.workshop.Workshop.give(player,stack);changed=true;}
        else if(stack.getItem() instanceof D2ArmorPiece&&(slot.vanilla!=null||inventory!=null&&inventory.isSlotActive(slot.curio,0))){
                var data=stack.get(ModDataComponents.ARMOR_DATA.get());
                if(stack.getOrDefault(ModDataComponents.TIER.get(),0)!=data.tier()
                    ||stack.get(ModDataComponents.GUARDIAN_CLASS.get())!=data.guardianClass())ArmorItems.write(stack,data);
            }
        }
        // Never allow commands/datapacks to turn extra or unrelated curio indices into D2 slots.
        if(inventory!=null)for(var entry:inventory.getCurios().entrySet()) {
            var stacks=entry.getValue().getStacks();
            for(int index=0;index<stacks.getSlots();index++) {
                var stack=stacks.getStackInSlot(index);
                if(stack.getItem() instanceof D2ArmorPiece piece && (index!=0 || !entry.getKey().equals(piece.armorSlot().curio))) {
                    stacks.setStackInSlot(index,ItemStack.EMPTY);com.atlanticpho.destiny2mod.workshop.Workshop.give(player,stack);changed=true;
                }
            }
        }
        var boots=player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET);
        if(boots.getItem() instanceof D2ArmorPiece){player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,ItemStack.EMPTY);
            com.atlanticpho.destiny2mod.workshop.Workshop.give(player,boots);changed=true;}
        if(changed)player.containerMenu.broadcastFullState();
        return changed;
    }
    public static boolean chooseClass(ServerPlayer player,GuardianClass target) {
        if(player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==target){player.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
            com.atlanticpho.destiny2mod.menu.GuardianMenuData.selectedClass(player);return true;}
        for(var slot:ArmorSlot.values())if(raw(player,slot).getItem() instanceof D2ArmorPiece)return false;
        player.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),target);player.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        com.atlanticpho.destiny2mod.menu.GuardianMenuData.selectedClass(player);
        com.atlanticpho.destiny2mod.ability.GuardianAbilities.cancel(player);
        com.atlanticpho.destiny2mod.ability.GuardianLoadouts.current(player);
        com.atlanticpho.destiny2mod.network.GuardianLoadoutStatePacket.send(player,"");
        player.setData(ModAttachmentTypes.AIR_JUMPS.get(),0);return true;
    }
}
