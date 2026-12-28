package com.atlanticpho.destiny2mod.client.skin;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

/** Client alias uses the server-owned per-stack component, including factory reset. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SkinCommand {
    private SkinCommand(){}
    @SubscribeEvent public static void register(RegisterClientCommandsEvent event){
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("d2skin")
            .then(net.minecraft.commands.Commands.argument("skin",StringArgumentType.greedyString()).executes(context->{
                var mc=Minecraft.getInstance();if(mc.player==null||mc.getConnection()==null)return 0;
                String skin=StringArgumentType.getString(context,"skin");
                if(skin.equals("reload")){
                    ClientSkinManager.clearAll();com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.clear();
                    mc.player.displayClientMessage(Component.literal("[D2] 染色材质缓存已清空"),false);return 1;
                }
                if(!skin.equals("factory")&&!skin.equals("clear")){
                    try{SkinApplier.shaderDirectory(skin);}catch(IllegalArgumentException invalid){
                        mc.player.displayClientMessage(Component.literal("[D2] 无效着色器标识"),false);return 0;
                    }
                }
                var stack=mc.player.getMainHandItem();String id=com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack);
                if(com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack)==null||id.isEmpty())return 0;
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.SkinRequestPacket(id,skin));return 1;
            })));
    }
}
