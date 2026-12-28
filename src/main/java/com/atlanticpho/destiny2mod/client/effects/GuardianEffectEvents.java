package com.atlanticpho.destiny2mod.client.effects;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.armor.RocketLiftRules;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class GuardianEffectEvents {
    private static final Vec3 UP=new Vec3(0,1,0);

    @net.neoforged.bus.api.SubscribeEvent public static void draw(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
        if(!GuardianElementEffects.authoredSkillEffectsAllowed())return;
        var mc=Minecraft.getInstance();if(mc.level==null)return;
        var BUFFERS=mc.renderBuffers().bufferSource();
        var camera=event.getCamera().getPosition();var pose=event.getPoseStack();float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for(var p:mc.level.players()){
            int action=GuardianActionClient.actionKind(p);float time=GuardianActionClient.actionTime(p,partial);
            boolean rocket=action==5&&time<RocketLiftRules.THRUST;

            boolean superActive=com.atlanticpho.destiny2mod.client.SuperClient.active(p);
            if(!rocket&&action!=7&&action!=11&&action!=10&&action!=20&&action!=22&&!superActive)continue;
            if(p.isInvisible()||p.distanceToSqr(camera)>96*96)continue;
            var origin=new Vec3(Mth.lerp(partial,p.xOld,p.getX()),Mth.lerp(partial,p.yOld,p.getY()),Mth.lerp(partial,p.zOld,p.getZ()));
            if(superActive){
                var center=origin.add(0,.9,0);pose.pushPose();try{
                    pose.translate(center.x-camera.x,center.y-camera.y,center.z-camera.z);
                    SnowstormEffects.draw("super_body_pulse",(mc.level.getGameTime()%1200)+partial,true,p.getId(),pose,BUFFERS,camera.subtract(center));
                }finally{pose.popPose();}
            }
            if(!rocket&&action!=7&&action!=11&&action!=10&&action!=17&&action!=18&&action!=20&&action!=22)continue;
            // Jet source sits beneath each boot; shoulder trail stays behind the moving body.
            Vec3 right=p.getLookAngle().cross(UP).normalize();
            int sources=rocket?2:1;
            for(int foot=0;foot<sources;foot++){
                Vec3 source=rocket?origin.add(right.scale(foot==0?-.16:.16)).add(0,.08,0):origin.add(0,.75,0).subtract(p.getLookAngle().scale(.4));
                pose.pushPose();try{
                    pose.translate(source.x-camera.x,source.y-camera.y,source.z-camera.z);
                    if(action==10)SnowstormEffects.draw("arc_body",time,true,p.getId(),pose,BUFFERS,camera.subtract(source));
                    else {
                        Vec3 view=camera.subtract(source);
                        if(action==18||action==20||action==22){var direction=p.getDeltaMovement().lengthSqr()>.01?p.getDeltaMovement().normalize():p.getLookAngle();
                            var q=new org.joml.Quaternionf().rotationTo(0,1,0,(float)direction.x,(float)direction.y,(float)direction.z);pose.mulPose(q);
                            var v=new org.joml.Vector3f((float)view.x,(float)view.y,(float)view.z).rotate(q.conjugate());view=new Vec3(v.x,v.y,v.z);}
                        SnowstormEffects.draw(action==22?"thruster_trail":action==18?"thundercrash_trail":"rocket_trail",time,true,p.getId()*31L+foot,pose,BUFFERS,view);
                    }
                    
                }finally{pose.popPose();}
            }
        }
        
    }
}
