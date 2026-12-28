package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat;
import com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** 80CEF792 and 80CEF853. Record the real hand/drop transform before Iris
 * resolves the world. GUI retains the source Evolution icon. */
public final class SourceEffigyOrbRenderer extends BlockEntityWithoutLevelRenderer {
    private static SourceEffigyOrbRenderer instance;
    private static final java.util.List<org.joml.Matrix4f> balls=new java.util.ArrayList<>();
    static void beginFrame(){balls.clear();}
    private static final ResourceLocation ICON=ResourceLocation.parse("destiny2_shared:textures/by_content/4a0db6759e91735ef2940370583ceed50fc3b4e2514d5e78093553eefb38a9dd.png");
    public static long renderedItems,renderedFields,renderedGround,renderedHeld,renderedGui;
    private SourceEffigyOrbRenderer(){super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());}
    public static SourceEffigyOrbRenderer instance(){if(instance==null)instance=new SourceEffigyOrbRenderer();return instance;}
    @Override public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(!(stack.getItem() instanceof SourceEffigyOrbItem))return;
        if(context==ItemDisplayContext.GUI){
            var out=buffers.getBuffer(RenderType.entityCutoutNoCull(ICON));
            vertex(out,pose,0,0,.5f,0,1,1,1,1,1,0,0,1);
            vertex(out,pose,1,0,.5f,1,1,1,1,1,1,0,0,1);
            vertex(out,pose,1,1,.5f,1,0,1,1,1,1,0,0,1);
            vertex(out,pose,0,1,.5f,0,0,1,1,1,1,0,0,1);renderedGui++;return;
        }
        renderBall(context,pose,buffers,SourceEffigyOrbCombat.energyFraction(stack));
    }
    public static void renderBall(ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,float energy){
        var matrix=NativeWeaponEffects.worldItemPose(pose);
        if(matrix==null)return;
        WeaponResourcePreparation.requestEffects(BEAM);
        balls.add(matrix.translate(.5f,.5f,.5f).scale(1/.64f));
        renderedItems++;
        if(context==ItemDisplayContext.GROUND)renderedGround++;
        else if(context.firstPerson()||context==ItemDisplayContext.THIRD_PERSON_LEFT_HAND||context==ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)renderedHeld++;
    }
    static void fields(RenderLevelStageEvent event,PoseStack pose,MultiBufferSource.BufferSource buffers,float partial){
        var level=Minecraft.getInstance().level;
        float time=((level.getGameTime()%1200)+partial)*.05f;
        for(var matrix:balls)if(NativePerkParticles.relic(BEAM,matrix,0,3,time,0))maskedItems++;
        balls.clear();
        for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(level).fields()){
            if(entity instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity cage){
                if(event.getFrustum().isVisible(cage.getBoundingBox()))
                    DivinityCageRenderer.field(cage,pose,buffers,event.getCamera().getPosition(),partial);
                continue;
            }
            if(!(entity instanceof LivingEntity owner)||!(owner.getMainHandItem().getItem() instanceof SourceEffigyOrbItem)
                    ||!SourceEffigyOrbCombat.guardVisual(owner)
                    ||!event.getFrustum().isVisible(owner.getBoundingBox().inflate(SourceEffigyOrbCombat.FIELD_RADIUS)))continue;
            var center=owner.getPosition(partial);
            var data=SourceEffigyOrbCombat.data(owner.getMainHandItem());
            float elapsed=Math.max(0,level.getGameTime()-data.getLong("effigy_guard_change")+partial);
            float hit=data.contains("effigy_feedback")?Math.max(0,level.getGameTime()-data.getLong("effigy_feedback")+partial):10;
            pose.pushPose();pose.translate(center.x,center.y,center.z);
            if(NativePerkParticles.relic(BEAM,pose.last().pose(),3,7,elapsed*.05f,hit)){
                renderedFields++;maskedFields++;
            }
            pose.popPose();
        }
    }
    private static final ResourceLocation BEAM=ResourceLocation.parse("destiny2_gunpack:weapon_1363238943");
    public static long maskedItems,maskedFields;
    private static void vertex(VertexConsumer out,PoseStack pose,float x,float y,float z,float u,float v,float r,float g,float b,float a,float nx,float ny,float nz){
        out.addVertex(pose.last().pose(),x,y,z).setColor(r,g,b,a).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(),nx,ny,nz);
    }
}
