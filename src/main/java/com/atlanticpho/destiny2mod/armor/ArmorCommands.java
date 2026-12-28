package com.atlanticpho.destiny2mod.armor;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.*;
import net.minecraft.network.chat.Component;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.workshop.Workshop;

public final class ArmorCommands {
    public static LiteralArgumentBuilder<CommandSourceStack> tree() {
        var root=Commands.literal("armor");
        root.then(Commands.literal("kit").requires(s->s.hasPermission(2))
            .executes(c->kit(c.getSource(),1))
            .then(Commands.argument("tier",IntegerArgumentType.integer(1,5)).executes(c->kit(c.getSource(),IntegerArgumentType.getInteger(c,"tier")))));
        var appearance=Commands.literal("appearance").requires(s->s.hasPermission(2));
        for(String style:ArmorCatalog.APPEARANCES.keySet()) {
            var set=Commands.literal(style);
            set.then(Commands.literal("male").executes(c->appearance(c.getSource(),style,false)));
            set.then(Commands.literal("female").executes(c->appearance(c.getSource(),style,true)));
            appearance.then(set);
        }
        root.then(appearance);
        var give=Commands.literal("give").requires(x->x.hasPermission(2));
        for(var def:ArmorCatalog.ALL){var set=Commands.literal(def.id());set.executes(c->giveSet(c.getSource(),def.id(),def.exotic()?5:1));set.then(Commands.argument("tier",IntegerArgumentType.integer(1,5)).executes(c->giveSet(c.getSource(),def.id(),IntegerArgumentType.getInteger(c,"tier"))));give.then(set);}
        root.then(give);root.then(classTree());return root;
    }
    private static int giveSet(CommandSourceStack source,String set,int tier)throws com.mojang.brigadier.exceptions.CommandSyntaxException{
        var p=source.getPlayerOrException();var random=new java.util.Random();for(var slot:ArmorSlot.values())if(ArmorCatalog.hasSlot(set,slot))Workshop.give(p,ArmorItems.create(set,slot,tier,100,random));
        source.sendSuccess(()->Component.literal("已发放 "+ArmorCatalog.label(set)),false);return 1;
    }
    private static int appearance(CommandSourceStack source,String style,boolean female) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player=source.getPlayerOrException();
        java.util.Set<net.minecraft.world.item.ItemStack> stacks=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for(var slot:ArmorSlot.values())stacks.add(ArmorEquipment.get(player,slot));
        stacks.add(player.getMainHandItem());int count=0;
        for(var stack:stacks) {
            var data=stack.get(com.atlanticpho.destiny2mod.component.ModDataComponents.ARMOR_DATA.get());
            if(!(stack.getItem() instanceof D2ArmorPiece piece)||data==null
                    ||data.guardianClass()!=ArmorCatalog.APPEARANCES.get(style)
                    ||!ArmorCatalog.hasSlot(style,piece.armorSlot())
                    ||(style.equals("actium_war_rig") && !data.setId().equals(style)))continue;
            stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.ARMOR_APPEARANCE.get(),style);
            stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.ARMOR_FEMALE.get(),female);count++;
        }
        player.containerMenu.broadcastChanges();
        player.sendSystemMessage(Component.literal("已更新 "+count+" 件已装备/主手护甲外观："+style+" / "+(female?"女性":"男性")+"；属性与套装效果不变"));
        return count;
    }
    /** NPC integration can later call the same guarded server selection service. */
    public static LiteralArgumentBuilder<CommandSourceStack> classTree() {
        var classes=Commands.literal("class").executes(c->{
            var p=c.getSource().getPlayerOrException();
            p.sendSystemMessage(Component.literal("当前职业："+(p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())?p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()).label():"未选择")+"；/d2 class titan|hunter|warlock"));return 1;
        });
        for(var clazz:GuardianClass.values())classes.then(Commands.literal(clazz.getSerializedName()).executes(c->{
            var p=c.getSource().getPlayerOrException();
            var notice=com.atlanticpho.destiny2mod.network.ArmorRequestPacket.selectClass(p,clazz.ordinal()+1,true);
            p.sendSystemMessage(Component.literal(notice));GuardianMovementEvents.sync(p,notice);ArmorEvents.sync(p);
            return notice.equals("职业已选择")?1:0;
        }));
        return classes;
    }
    private static int kit(CommandSourceStack source,int tier) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var p=source.getPlayerOrException();var random=new java.util.Random();
        for(var slot:ArmorSlot.values())Workshop.give(p,ArmorItems.create(slot,tier,p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),
            ArmorArchetype.values()[random.nextInt(12)],100,random));
        p.sendSystemMessage(Component.literal("已发放五件 Techsec 样板；H 查看护甲，空手 G 打开饰品栏"));return 1;
    }
}
