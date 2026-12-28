package com.atlanticpho.destiny2mod.ability;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public final class ArcClassSelection {
    static int select(ServerPlayer p,int type){
        if(!GuardianLoadouts.isArc(p)||type<0||type>2)return 0;
        if(!p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())||p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN)return 0;
        if(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0){p.displayClientMessage(Component.literal("动作结束后再切换职业技能"),true);return 0;}
        if(!GuardianSkillSelection.select(p,1,type))return 0;
        p.displayClientMessage(Component.literal("已选择"+(type==2?"推进器":type==1?"半身屏障":"巍峨屏障")+"，保留当前冷却"),false);return 1;
    }
    @net.neoforged.bus.api.SubscribeEvent public static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent e){
        var choices=Commands.literal("class")
            .then(Commands.literal("towering_barricade").executes(c->select(c.getSource().getPlayerOrException(),0)))
            .then(Commands.literal("rally_barricade").executes(c->select(c.getSource().getPlayerOrException(),1)))
            .then(Commands.literal("thruster").executes(c->select(c.getSource().getPlayerOrException(),2)));
        e.getDispatcher().register(Commands.literal("d2").then(Commands.literal("skill").then(choices)));
    }
    private ArcClassSelection(){}
}
