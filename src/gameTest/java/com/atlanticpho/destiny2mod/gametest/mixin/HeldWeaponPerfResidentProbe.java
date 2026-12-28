package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockPolyMesh;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import com.atlanticpho.destiny2mod.gametest.HeldWeaponPerfResidentWitness;
import com.atlanticpho.destiny2mod.gametest.ResidentEntityUniformAudit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.joml.Matrix3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.atlanticpho.destiny2mod.client.render.SourceMeshDrawAttributes;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SourceSwordMeshRender.class)
public abstract class HeldWeaponPerfResidentProbe {
    @Shadow private static SourceSwordMeshRender current;
    @Inject(method="enqueue(Lcom/mojang/blaze3d/vertex/VertexBuffer;Lnet/minecraft/client/renderer/RenderType;Lorg/joml/Matrix4f;Lorg/joml/Matrix3f;ZLcom/atlanticpho/destiny2mod/client/render/SourceSwordMeshRender$VertexPreparation;Ljava/lang/Object;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Stream;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Values;)V",at=@At("HEAD"),require=1)
    private static void capture(VertexBuffer vertices,RenderType type,Matrix4f pose,Matrix3f normal,boolean emission,SourceSwordMeshRender.VertexPreparation preparation,Object temporal,SourceMeshDrawAttributes.Stream stream,SourceMeshDrawAttributes.Values values,CallbackInfo ci){HeldWeaponPerfResidentWitness.enqueue(current,vertices,type,pose,normal,preparation!=null);ResidentEntityUniformAudit.enqueue(current,vertices,type,pose,normal,emission,preparation!=null);}
    @Inject(method="draw",at=@At("HEAD"),require=1)
    private static void captured(@Coerce Object value,CallbackInfo ci){var draw=(CapturedDraw)value;HeldWeaponPerfResidentWitness.capturedFields(current,draw.getVertices(),draw.getModelView(),draw.getProjection(),draw.getMeshPose(),draw.getMeshNormal());}
    @WrapOperation(method="draw",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/SourceSwordMeshRender;submit(Lcom/mojang/blaze3d/vertex/VertexBuffer;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Stream;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Values;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V"),require=1)
    private static void draw(VertexBuffer vertices,SourceMeshDrawAttributes.Stream stream,SourceMeshDrawAttributes.Values values,
            Matrix4f modelView,Matrix4f projection,ShaderInstance shader,Operation<Void> submit){
        HeldWeaponPerfResidentWitness.draw(current,vertices,modelView,projection,shader);
        submit.call(vertices,stream,values,modelView,projection,shader);
        ResidentEntityUniformAudit.afterDraw(current,vertices,shader);
    }
    @WrapOperation(method="flushModel",at=@At(value="INVOKE",target="Lcom/atlanticpho/destiny2mod/client/render/SourceSwordMeshRender;submit(Lcom/mojang/blaze3d/vertex/VertexBuffer;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Stream;Lcom/atlanticpho/destiny2mod/client/render/SourceMeshDrawAttributes$Values;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V"),require=1)
    private static void model(VertexBuffer vertices,SourceMeshDrawAttributes.Stream stream,SourceMeshDrawAttributes.Values values,
            Matrix4f view,Matrix4f projection,ShaderInstance shader,Operation<Void> submit){
        submit.call(vertices,stream,values,view,projection,shader);
        if(com.atlanticpho.destiny2mod.gametest.HeldWeaponPerfWitness.measuring()){
            int count=((com.atlanticpho.destiny2mod.mixin.client.VertexBufferAccessor)(Object)vertices).destiny2mod$indexCount();
            HeldWeaponPerfResidentWitness.modelDraw(stream==null,count);
        }
    }
    @Mixin(BedrockPolyMesh.class)
    public abstract static class Mesh {
        @Shadow @Final private String boneName;
        @Shadow @Final private float[] deformed;
        @Shadow @Final private int[] indices;
        @Shadow @Final private Integer sourcePartFlags;
        @Shadow @Final private float[] vertexData;
        @Inject(method="compile",at=@At("HEAD"),require=1)
        private void begin(PoseStack.Pose pose,VertexConsumer consumer,int light,int overlay,float red,float green,float blue,float alpha,CallbackInfo ci){HeldWeaponPerfResidentWitness.boneBegin(boneName,pose.pose(),pose.normal(),deformed!=null,sourcePartFlags);ResidentEntityUniformAudit.boneBegin(boneName,pose.pose(),pose.normal(),vertexData);}
        @Inject(method="compile",at=@At("RETURN"),require=1)
        private void end(PoseStack.Pose pose,VertexConsumer consumer,int light,int overlay,float red,float green,float blue,float alpha,CallbackInfo ci){HeldWeaponPerfResidentWitness.boneEnd();ResidentEntityUniformAudit.boneEnd();}
        @Inject(method="emit",at=@At("RETURN"),require=1)
        private void submitted(int vertex,Matrix4f pose,Matrix3f normal,VertexConsumer consumer,int light,int overlay,float red,float green,float blue,float alpha,CallbackInfo ci){HeldWeaponPerfResidentWitness.vertexSubmitted();}
    }
    @Mixin(targets="com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender$Draw")
    public interface CapturedDraw {
        @Accessor("vertices") VertexBuffer getVertices();
        @Accessor("modelView") Matrix4f getModelView();
        @Accessor("projection") Matrix4f getProjection();
        @Accessor("meshPose") Matrix4f getMeshPose();
        @Accessor("meshNormal") Matrix3f getMeshNormal();
    }
}
