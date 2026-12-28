package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.Commands;

/** Legacy Arc active-skill selections, retained alongside the typed branch/passive loadout. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod")
public final class ArcLoadout {
    public enum Grenade { PULSE("pulse_grenade",900),FLASHBANG("flashbang_grenade",900),LIGHTNING("lightning_grenade",1000),STORM("storm_grenade",1000),SKIP("skip_grenade",900);
        public final String icon;public final int cooldown;Grenade(String icon,int cooldown){this.icon=icon;this.cooldown=cooldown;}
        public static Grenade of(int id){return switch(Math.clamp(id,0,4)){case 0->PULSE;case 1->FLASHBANG;case 2->LIGHTNING;case 3->STORM;default->SKIP;};}
        /** 视觉样式号：0-2 与手雷序号一致，风暴手雷单独用 7（3-6 已被雷击/弹道等特效占用）。 */
        public int style(){return this==STORM?7:this==SKIP?0:ordinal();}
    }
    public enum Melee { SEISMIC("seismic_strike"),THUNDERCLAP("thunderclap"),BALLISTIC("ballistic_slam");public final String icon;Melee(String icon){this.icon=icon;}public static Melee of(int id){return id<=0?SEISMIC:id==1?THUNDERCLAP:BALLISTIC;}}
    public static Grenade grenade(ServerPlayer p){var selected=Grenade.of(p.getData(ModAttachmentTypes.ARC_GRENADE.get()));return selected==Grenade.SKIP&&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER?Grenade.PULSE:selected;}
    public static Melee melee(ServerPlayer p){return Melee.of(p.getData(ModAttachmentTypes.ARC_MELEE.get()));}
    public static int select(ServerPlayer p,boolean grenade,int index){
        if(!GuardianLoadouts.isArc(p))return 0;
        if(index<0||index>(grenade?Grenade.SKIP.ordinal():Melee.BALLISTIC.ordinal())
            ||grenade&&index==Grenade.SKIP.ordinal()&&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER)return 0;
        if(p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0){p.displayClientMessage(Component.literal("动作结束后再切换技能"),true);return 0;}
        if(!p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())||!grenade&&p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())!=com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN){p.displayClientMessage(Component.literal("仅限泰坦"),true);return 0;}
        if(!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.allowSelection(p,grenade?4:3,index))return 0;
        if(grenade&&index!=Grenade.LIGHTNING.ordinal()&&ArcPassives.has(p,ArcPassives.TOUCH))VoidGrenadeCharge.retireReserve(p);
        p.setData(grenade?ModAttachmentTypes.ARC_GRENADE.get():ModAttachmentTypes.ARC_MELEE.get(),index);
        if(grenade)NativeGrenadeAnimations.selectedArc(p,index);
        ArcAbilities.sync(p);p.displayClientMessage(Component.literal("已选择 "+(grenade?Grenade.of(index).icon:Melee.of(index).icon)+"，保留当前冷却"),false);return 1;
    }
    @net.neoforged.bus.api.SubscribeEvent public static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent e){
        var grenade=Commands.literal("grenade");for(var g:Grenade.values())grenade.then(Commands.literal(g.icon).executes(c->select(c.getSource().getPlayerOrException(),true,g.ordinal())));
        var melee=Commands.literal("melee");for(var m:Melee.values())melee.then(Commands.literal(m.icon).executes(c->select(c.getSource().getPlayerOrException(),false,m.ordinal())));
        e.getDispatcher().register(Commands.literal("d2").then(Commands.literal("skill").then(grenade).then(melee)));
    }
    private ArcLoadout(){}
}
