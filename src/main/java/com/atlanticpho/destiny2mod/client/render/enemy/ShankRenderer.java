package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.fallen.ShankEntity;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.atlanticpho.destiny2mod.enemy.fallen.ShankPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/** Rigid J4 groups, including the arm and fan stages of Heavy. Shares the
 * infantry mesh residency, skin program and shader-pack submission path. */
final class ShankRenderer extends EntityRenderer<ShankEntity> {
    private final ResourceLocation texture;
    private final Pose pose=new Pose();

    ShankRenderer(EntityRendererProvider.Context context,ShankEntity.Kind kind){
        super(context);
        shadowRadius=kind==ShankEntity.Kind.HEAVY?1.65f:.54f;
        texture=texture(kind);
    }
    static ResourceLocation texture(ShankEntity.Kind kind){
        return CaptainMesh.resource("textures/entity/fallen/shank/"+kind.asset+".png");
    }
    @Override public ResourceLocation getTextureLocation(ShankEntity e){return texture;}

    @Override public void render(ShankEntity e,float yaw,float partial,PoseStack stack,MultiBufferSource buffers,int light){
        var mc=Minecraft.getInstance();
        boolean invisible=e.isInvisible();
        boolean ghost=invisible&&!e.isInvisibleTo(mc.player);
        boolean outline=invisible&&!ghost&&mc.shouldEntityAppearGlowing(e);
        if(!invisible||ghost||outline){
            stack.pushPose();
            try {
                stack.mulPose(Axis.YP.rotationDegrees(180-yaw));
                stack.translate(0,ShankPose.height(e.kind),0);
                int overlay=OverlayTexture.pack(0f,e.hurtTime>0||e.deathTime>0);
                CaptainMeshRenderer.drawShank(e,yaw,partial,pose,stack.last().pose(),buffers,light,overlay,ghost,outline);
            }finally{stack.popPose();}
        }
        super.render(e,yaw,partial,stack,buffers,light);
        CaptainShotEffects.ward(e,e.ward);
    }

    static final class Pose extends ShankPose {
        final float[] rows=new float[CaptainMesh.MAX_BONES*12];
        private final Matrix4f transformed=new Matrix4f();
        void write(Rig rig,int[] pairs,Matrix4f model,int role,float frame,float fire){
            solve(rig,role,frame,fire);
            palette(rig,pairs,model);
        }
        void palette(Rig rig,int[] pairs,Matrix4f model){
            for(int j=0;j<pairs.length;j+=2)
                CaptainMesh.store(rows,j*6,model.mul(matrix(rig,pairs[j]),transformed));
        }
    }
}
