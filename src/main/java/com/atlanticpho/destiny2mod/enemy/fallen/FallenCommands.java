package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.brigadier.arguments.*;
import net.minecraft.commands.*;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class FallenCommands {
    @SubscribeEvent public static void register(RegisterCommandsEvent event){
        var root=Commands.literal("d2fallen").requires(s->s.hasPermission(2));
        for(var mode:FallenDeployment.Mode.values()){
            String name=mode==FallenDeployment.Mode.DIRECT?"spawn":mode.name().toLowerCase(java.util.Locale.ROOT);
            root.then(Commands.literal(name).then(Commands.argument("variant",StringArgumentType.word())
                .suggests((c,b)->SharedSuggestionProvider.suggest(FallenVariant.ALL.values().stream()
                    .filter(v->mode!=FallenDeployment.Mode.PIKE&&mode!=FallenDeployment.Mode.HEAVY_PIKE
                            ||com.atlanticpho.destiny2mod.mobility.PikeEntity.canPilot(v.species())).map(FallenVariant::id),b))
                .executes(c->deploy(c.getSource(),StringArgumentType.getString(c,"variant"),1,c.getSource().getPosition().add(0,0,4),mode))
                .then(Commands.argument("count",IntegerArgumentType.integer(1,12))
                    .executes(c->deploy(c.getSource(),StringArgumentType.getString(c,"variant"),IntegerArgumentType.getInteger(c,"count"),c.getSource().getPosition().add(0,0,4),mode))
                    .then(Commands.argument("position",Vec3Argument.vec3()).executes(c->deploy(c.getSource(),StringArgumentType.getString(c,"variant"),IntegerArgumentType.getInteger(c,"count"),Vec3Argument.getVec3(c,"position"),mode))))));
        }
        var squad=Commands.literal("squad");
        for(var order:FallenSquads.Order.values()){
            if(order==FallenSquads.Order.EXPLODERS)continue;
            squad.then(Commands.literal(order.name().toLowerCase(java.util.Locale.ROOT))
                .executes(c->FallenEncounters.start(c.getSource().getLevel(),c.getSource().getPosition(),order))
                .then(Commands.argument("center",Vec3Argument.vec3()).executes(c->
                    FallenEncounters.start(c.getSource().getLevel(),Vec3Argument.getVec3(c,"center"),order))));
        }
        root.then(squad);
        event.getDispatcher().register(root);
    }
    private static int deploy(CommandSourceStack source,String id,int count,Vec3 p,FallenDeployment.Mode mode){
        var v=FallenVariant.ALL.get(id);if(v==null){source.sendFailure(Component.literal("未知 Fallen 变种，请使用命令补全。"));return 0;}
        if((mode==FallenDeployment.Mode.PIKE||mode==FallenDeployment.Mode.HEAVY_PIKE)
                &&!com.atlanticpho.destiny2mod.mobility.PikeEntity.canPilot(v.species())){
            source.sendFailure(Component.literal("Pike 驾驶员请选择渣滓或破坏者。"));return 0;
        }
        int n=FallenDeployment.deploy(source.getLevel(),v,p,source.getRotation().y,count,mode);
        if(n==0)source.sendFailure(Component.literal("投放失败：需要已加载、边界内、无阻挡且有落脚地面的区域。"));
        else source.sendSuccess(()->Component.literal("Fallen "+id+"："+mode+" × "+n),true);return n;
    }
    private FallenCommands(){}
}
