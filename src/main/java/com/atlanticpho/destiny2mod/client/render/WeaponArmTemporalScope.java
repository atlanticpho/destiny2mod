package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.resources.PlayerSkin;

/** Isolates the original player's arm and sleeve draws; uses each actual ModelPart pose. */
public final class WeaponArmTemporalScope implements AutoCloseable {
    private static WeaponArmTemporalScope current;
    private final WeaponArmTemporalScope previous;
    private final LocalPlayer player;
    private final MultiBufferSource.BufferSource buffers;
    private final boolean enabled;
    private final HumanoidArm mounted;
    private final float centerX;
    private boolean closed;

    @FunctionalInterface
    public interface ArmProbe {
        void sample(HumanoidArm hand,ModelPart part,PoseStack pose,boolean aligned);
    }
    private WeaponArmTemporalScope(LocalPlayer player,MultiBufferSource.BufferSource buffers,HumanoidArm mounted){
        this.mounted=mounted;
        this.centerX=mounted!=null && player.getSkin().model()==PlayerSkin.Model.SLIM ? .5f : 1f;
        previous=current;this.player=player;this.buffers=buffers;
        enabled=GunHandRenderContext.active() && MeshShaders.isIrisShaderPackInUse()
            && !com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active();
        // Do not assign previously queued gun/attachment vertices to the first arm.
        if(enabled)buffers.endBatch();
        current=this;
    }
    public static WeaponArmTemporalScope begin(LocalPlayer player,MultiBufferSource.BufferSource buffers,HumanoidArm mounted){
        return new WeaponArmTemporalScope(player,buffers,mounted);
    }
    public static void renderPart(ModelPart part,PoseStack pose,VertexConsumer vertices,int light,int overlay){
        var scope=current;
        if(scope==null || scope.mounted==null){
            draw(scope,part,pose,vertices,light,overlay);
            return;
        }
        // PlayerRenderer just ran setupAnim. The source track already contains
        // the entire arm pose. Do not apply vanilla idle roll or item poses twice.
        // Match the base skin's end face after the functional node's Z flip.
        // Both sleeve and arm must use the same transform, including slim skins.
        float x=part.x,y=part.y,z=part.z,rx=part.xRot,ry=part.yRot,rz=part.zRot;
        int sign=scope.mounted==HumanoidArm.RIGHT ? -1 : 1;

        try{
            part.setPos(sign*(6f-scope.centerX*part.xScale),12f-10f*part.yScale,0);
            part.setRotation(0,0,0);

            draw(scope,part,pose,vertices,light,overlay);
        }finally{
            part.setPos(x,y,z);
            part.setRotation(rx,ry,rz);
        }
    }
    private static void draw(WeaponArmTemporalScope scope,ModelPart part,PoseStack pose,VertexConsumer vertices,int light,int overlay){
        if(scope==null || !scope.enabled){part.render(pose,vertices,light,overlay);return;}
        // Custom hierarchical arms require per-child history. Keep them on the original path.
        if(part.getAllParts().skip(1).findAny().isPresent()){
            part.render(pose,vertices,light,overlay);scope.buffers.endBatch();return;
        }
        var actual=new PoseStack();actual.last().pose().set(pose.last().pose());part.translateAndRotate(actual);
        var clip=new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix()).mul(actual.last().pose());
        try(var draw=IrisWeaponMotionBridge.begin(scope.player.getMainHandItem(),scope.player,part,true,clip,true)){
            part.render(pose,vertices,light,overlay);
            // Each original part is submitted exactly once, before the other arm changes its pose.
            scope.buffers.endBatch();
        }
    }
    @Override public void close(){
        if(closed)return;closed=true;
        try{if(enabled)buffers.endBatch();}finally{current=previous;}
    }
}
