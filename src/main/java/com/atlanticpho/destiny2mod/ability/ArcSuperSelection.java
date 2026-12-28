package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public final class ArcSuperSelection {
    public static NativeSequenceAnimations.Action stormtranceEntry() {
        return NativeSequenceAnimations.primaryAction(1081893460L).orElseThrow();
    }
    /** Identity of the existing Arc gameplay selections. */
    public static long inventory(GuardianClass kind,int choice){
        return switch(selected(kind,choice)){case 0->119041299L;case 1->119041298L;case 2->3769507633L;case 3->1081893460L;default->0L;};
    }
    public static int selected(GuardianClass kind,int titanChoice){
        return switch(kind){case HUNTER->2;case WARLOCK->3;case TITAN->titanChoice;};
    }
    public static int selected(ServerPlayer p){
        return selected(p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),p.getData(ModAttachmentTypes.ARC_SUPER.get()));
    }
    public static int select(ServerPlayer p,int type){
        if(!GuardianLoadouts.isArc(p)||type<0||type>1)return 0;
        if(!p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())||p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN)return 0;
        if(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0){p.displayClientMessage(Component.literal("动作结束后再切换超能"),true);return 0;}
        if(!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.allowSelection(p,0,type))return 0;
        p.setData(ModAttachmentTypes.ARC_SUPER.get(),type);FistsAbilities.sync(p);
        p.displayClientMessage(Component.literal("已选择"+(type==1?"雷霆冲击":"浩劫之拳")+"，保留当前超能能量"),false);return 1;
    }
    @net.neoforged.bus.api.SubscribeEvent public static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent e){
        var selection=Commands.literal("super")
            .then(Commands.literal("fists_of_havoc").executes(c->select(c.getSource().getPlayerOrException(),0)))
            .then(Commands.literal("thundercrash").executes(c->select(c.getSource().getPlayerOrException(),1)));
        e.getDispatcher().register(Commands.literal("d2").then(Commands.literal("skill").then(selection)));
    }
    private ArcSuperSelection(){}
}
