package com.atlanticpho.destiny2mod.client.effects;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Opt-in, client-only diagnostics for comparing final sockets with the rendered player. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class GuardianAnimationDebug {
    private static final GuardianPoseSockets.Socket[] SOCKETS=GuardianPoseSockets.Socket.values();
    private static boolean sockets;

    @SubscribeEvent public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("d2anim")
            .then(Commands.literal("status").executes(context->{
                var player=Minecraft.getInstance().player;if(player==null)return 0;
                int action=GuardianActionClient.actionKind(player);
                String text="[D2 动作] A"+action+" / "+Math.max(0,(int)GuardianActionClient.actionTime(player,0))
                    +" tick；PlayerAnimator="+PlayerAnimatorCompat.isInstalled()
                    +"；落地片段="+(GuardianMotionClips.get("storm_jump_land")!=null?"已加载":"未加载")
                    +"；挂点显示="+sockets;
                player.displayClientMessage(Component.literal(text),false);return 1;
            }))
            .then(Commands.literal("sockets").then(Commands.argument("enabled",BoolArgumentType.bool())
                .executes(context->{
                    sockets=BoolArgumentType.getBool(context,"enabled");
                    var player=Minecraft.getInstance().player;
                    if(player!=null)player.displayClientMessage(Component.literal(sockets
                        ?"[D2 动作] 已显示第三人称手脚、肩部和法杖挂点；红/绿/蓝为世界 X/Y/Z。"
                        :"[D2 动作] 已关闭挂点显示。"),false);
                    return 1;
                }))));
    }

    @SubscribeEvent(priority=EventPriority.LOWEST) public static void draw(RenderLevelStageEvent event) {
        if(!sockets||event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        var camera=event.getCamera().getPosition();var pose=event.getPoseStack();
        var buffers=mc.renderBuffers().bufferSource();
        var out=buffers.getBuffer(RenderType.lines());
        for(var actor:mc.level.players()) {
            if(actor.distanceToSqr(camera)>32*32)continue;
            for(var socket:SOCKETS) {
                var sample=GuardianPoseSockets.current(actor,GuardianPoseSockets.View.THIRD_PERSON,socket);
                if(sample.isEmpty())continue;
                Vec3 center=sample.get().worldPosition().subtract(camera);
                for(int axis=0;axis<3;axis++) {
                    float x=axis==0?1:0,y=axis==1?1:0,z=axis==2?1:0;
                    for(int sign=-1;sign<=1;sign+=2)
                        out.addVertex(pose.last(),(float)center.x+sign*x*.065f,
                                (float)center.y+sign*y*.065f,(float)center.z+sign*z*.065f)
                            .setColor(axis==0?255:65,axis==1?255:65,axis==2?255:65,255)
                            .setNormal(pose.last(),x,y,z);
                }
            }
        }
        buffers.endBatch(RenderType.lines());
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { sockets=false; }
    private GuardianAnimationDebug() {}
}
