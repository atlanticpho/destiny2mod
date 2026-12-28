package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.StasisPassives;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.network.StasisLanceState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Quaternionf;

/** 80C306AD +8344 and 80C30A54 +14664 -> 80C34911. The source shaft is
 * along +X at the grip origin. Presentation offsets below are MC space. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class StasisLanceView {
    private static final Map<Integer,StasisLanceState> actors=new HashMap<>();
    private static ClientLevel world;
    private static void change(ClientLevel next){
        if(world==next)return;
        actors.clear();
        AbilityClient.lance(false);
        world=next;
    }
    public static void receive(StasisLanceState state){
        var mc=Minecraft.getInstance();
        change(mc.level);
        if(world==null||state.held()&&state.drop()!=null)return;
        var actor=world.getEntity(state.id());
        if(actor!=null&&!actor.getUUID().equals(state.owner()))return;
        if(state.held()||state.drop()!=null)actors.put(state.id(),state);
        else actors.remove(state.id());
        if(mc.player!=null&&mc.player.getUUID().equals(state.owner()))AbilityClient.lance(state.held());
    }
    @SubscribeEvent public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e){
        if(e.getLevel()!=world)return;
        var old=actors.get(e.getEntity().getId());
        if(old!=null&&old.owner().equals(e.getEntity().getUUID())){
            actors.remove(old.id());
            if(e.getEntity()==Minecraft.getInstance().player)AbilityClient.lance(false);
        }
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e){
        if(e.getLevel()==world)change(null);
    }
    static boolean held(AbstractClientPlayer player){
        if(player==null||world!=player.level())return false;
        var state=actors.get(player.getId());
        return state!=null&&state.held()&&state.owner().equals(player.getUUID());
    }
    private static void draw(PoseStack pose,MultiBufferSource buffers,int light){
        StasisBlockMesh.flight(StasisPassives.LANCE,pose,buffers,light);
    }
    static void third(PoseStack pose,MultiBufferSource buffers,int light,PlayerModel<AbstractClientPlayer> model){
        pose.pushPose();
        try{
            model.rightArm.translateAndRotate(pose);
            pose.translate(-.0625,.64,0);
            pose.mulPose(Axis.XP.rotationDegrees(-36));
            pose.mulPose(Axis.YP.rotationDegrees(76));
            draw(pose,buffers,light);
        }finally{pose.popPose();}
    }
    static void projectile(PoseStack poses,MultiBufferSource buffers,int light,Vec3 motion){
        if(motion.lengthSqr()<1e-10)return;
        Vec3 aim=motion.normalize();
        poses.pushPose();
        try{
            poses.mulPose(new Quaternionf().rotationTo(1,0,0,(float)aim.x,(float)aim.y,(float)aim.z));
            draw(poses,buffers,light);
        }finally{poses.popPose();}
    }
    @SubscribeEvent public static void hand(RenderHandEvent e){
        var mc=Minecraft.getInstance();
        if(!held(mc.player))return;
        e.setCanceled(true);
        if(e.getHand()!=InteractionHand.MAIN_HAND)return;
        var pose=e.getPoseStack();
        pose.pushPose();
        try{
            pose.translate(.37,-.30,-.53);
            pose.mulPose(Axis.XP.rotationDegrees(34));
            pose.mulPose(Axis.YP.rotationDegrees(107));
            draw(pose,e.getMultiBufferSource(),e.getPackedLight());
        }finally{pose.popPose();}
        if(mc.getEntityRenderDispatcher().getRenderer(mc.player) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer renderer){
            pose.pushPose();
            try{
                pose.translate(.37,-.31,-.53);
                pose.mulPose(Axis.XP.rotationDegrees(80));
                pose.scale(1,-1,-1);
                pose.translate(.3125,-.125,0);
                renderer.renderRightHand(pose,e.getMultiBufferSource(),e.getPackedLight(),mc.player);
            }finally{pose.popPose();}
        }
    }
    @SubscribeEvent public static void world(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES||actors.isEmpty())return;
        var mc=Minecraft.getInstance();
        if(world==null||mc.level!=world)return;
        var buffers=mc.renderBuffers().bufferSource();
        var pose=e.getPoseStack();var eye=e.getCamera().getPosition();
        boolean drew=false;
        for(var it=actors.values().iterator();it.hasNext();){
            var state=it.next();
            var actor=world.getEntity(state.id());
            if(actor==null)continue;
            if(!actor.getUUID().equals(state.owner())){it.remove();continue;}
            var pos=state.drop();
            if(pos==null||!e.getFrustum().isVisible(net.minecraft.world.phys.AABB.ofSize(pos,2.0*1.7,2.0*1.7,2.0*1.7)))continue;
            pose.pushPose();
            try{
                pose.translate(pos.x-eye.x,pos.y-eye.y+.47,pos.z-eye.z);
                pose.mulPose(Axis.ZP.rotationDegrees(90));
                draw(pose,buffers,net.minecraft.client.renderer.LevelRenderer.getLightColor(world,net.minecraft.core.BlockPos.containing(pos)));
                drew=true;
            }finally{pose.popPose();}
        }
        if(drew)StasisBlockMesh.flush(StasisPassives.LANCE,buffers);
    }
}
