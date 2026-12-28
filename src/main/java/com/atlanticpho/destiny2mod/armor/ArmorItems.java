package com.atlanticpho.destiny2mod.armor;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import java.util.*;

public final class ArmorItems {
    public static Item.Properties defaults(GuardianClass clazz) {
        var data=D2ArmorData.roll(1,clazz,ArmorArchetype.GUNNER,"techsec",false,"destiny2mod:sample",new Random(0));
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
            .component(ModDataComponents.ARMOR_DATA.get(),data).component(ModDataComponents.GUARDIAN_CLASS.get(),data.guardianClass())
            .component(ModDataComponents.TIER.get(),data.tier()).component(ModDataComponents.LIGHT_LEVEL.get(),10)
            .component(ModDataComponents.RARITY.get(),com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY);
    }
    public static Item.Properties defaults(String set) {
        var d=ArmorCatalog.get(set);
        if(set.equals(ArmorCatalog.techsecStyle(d.clazz())))return defaults(d.clazz());
        var data=D2ArmorData.roll(d.exotic()?5:1,d.clazz(),ArmorArchetype.GUNNER,set,d.exotic(),"destiny2mod:equipment",new Random(0));
        data=perk(data);
        return new Item.Properties().stacksTo(1).rarity(d.exotic()?Rarity.RARE:Rarity.COMMON)
            .component(ModDataComponents.ARMOR_DATA.get(),data).component(ModDataComponents.GUARDIAN_CLASS.get(),d.clazz())
            .component(ModDataComponents.TIER.get(),data.tier()).component(ModDataComponents.LIGHT_LEVEL.get(),10)
            .component(ModDataComponents.ARMOR_APPEARANCE.get(),set).component(ModDataComponents.RARITY.get(),d.rarity());
    }
    private static D2ArmorData perk(D2ArmorData d){return new D2ArmorData(d.schemaVersion(),d.tier(),d.guardianClass(),d.archetype(),d.baseStats(),d.setId(),d.masterworkLevel(),d.modStats(),d.tuning(),d.exotic(),d.setId().equals("actium_war_rig")?"auto_loading_link":"",d.source(),d.partMods());}
    public static ItemStack create(String set,ArmorSlot slot,int tier,int light,Random random){
        return create(null,set,slot,tier,light,random);
    }
    public static ItemStack create(net.minecraft.server.level.ServerPlayer owner,String set,ArmorSlot slot,int tier,int light,Random random){
        var def=ArmorCatalog.get(set);if(def==null||!ArmorCatalog.hasSlot(set,slot))throw new IllegalArgumentException("Armor set/slot");
        if(set.equals(ArmorCatalog.techsecStyle(def.clazz())))
            return create(slot,tier,def.clazz(),com.atlanticpho.destiny2mod.ghost.GhostMods.roll(owner,random),light,random);
        var stack=new ItemStack(ModRegistry.GUARDIAN_ARMOR.get(set+"/"+slot.suffix).get());
        stack.set(ModDataComponents.ARMOR_INSTANCE.get(),UUID.randomUUID().toString());
        write(stack,perk(D2ArmorData.roll(tier,def.clazz(),com.atlanticpho.destiny2mod.ghost.GhostMods.roll(owner,random),set,def.exotic(),"destiny2mod:equipment",random)));
        stack.set(ModDataComponents.LIGHT_LEVEL.get(),Math.max(0,light));return stack;
    }
    public static ItemStack create(ArmorSlot slot,int tier,GuardianClass clazz,ArmorArchetype archetype,int light,Random random) {
        var stack=new ItemStack((clazz==GuardianClass.TITAN?ModRegistry.TECHSEC_ARMOR.get(slot)
            :ModRegistry.GUARDIAN_ARMOR.get(ArmorCatalog.techsecStyle(clazz)+"/"+slot.suffix)).get());
        stack.set(ModDataComponents.ARMOR_INSTANCE.get(),UUID.randomUUID().toString());
        write(stack,D2ArmorData.roll(tier,clazz,archetype,"techsec",false,"destiny2mod:armor_sample",random));
        stack.set(ModDataComponents.LIGHT_LEVEL.get(),Math.max(0,light));return stack;
    }
    public static void write(ItemStack stack,D2ArmorData data) {
        stack.set(ModDataComponents.ARMOR_DATA.get(),data);stack.set(ModDataComponents.TIER.get(),data.tier());
        stack.set(ModDataComponents.GUARDIAN_CLASS.get(),data.guardianClass());
        var def=ArmorCatalog.get(data.setId());
        stack.set(ModDataComponents.RARITY.get(),def!=null?def.rarity():data.exotic()?com.atlanticpho.destiny2mod.component.Rarity.EXOTIC:com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY);
        stack.set(net.minecraft.core.component.DataComponents.RARITY,data.exotic()?Rarity.RARE:def!=null?Rarity.COMMON:Rarity.EPIC);
    }
    public static void tooltip(ItemStack stack,List<Component> lines) {
        var data=stack.get(ModDataComponents.ARMOR_DATA.get());if(data==null)return;
        lines.add(Component.literal(data.guardianClass().label()+" · "+"★".repeat(data.tier())+" · "+data.archetype().label()).withStyle(ChatFormatting.GOLD));
        lines.add(Component.literal("光等 "+stack.getOrDefault(ModDataComponents.LIGHT_LEVEL.get(),0)+" · "+ArmorCatalog.label(data.setId())).withStyle(ChatFormatting.AQUA));
        var stats=data.effectiveStats();
        for(var stat:ArmorStat.DISPLAY_ORDER)lines.add(Component.literal(stat.label()+" "+stats.get(stat.ordinal())).withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal("H 查看五槽统计；空手 G 打开饰品栏").withStyle(ChatFormatting.DARK_GRAY));
    }
}
