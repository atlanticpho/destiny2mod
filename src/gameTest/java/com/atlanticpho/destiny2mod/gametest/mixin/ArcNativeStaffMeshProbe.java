package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.client.animation.NativeArcStaffAttackMotion;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer;
import com.atlanticpho.destiny2mod.gametest.ArcNativeStaffClientSegment;
import com.atlanticpho.destiny2mod.gametest.ArcNativeStaffMeshScope;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Test-only completed-operation witnesses. Never samples a curve, invokes another
 * renderer or substitutes a vertex consumer. Submission is not GPU visibility. */
@Mixin(value=NativeSkillMeshRenderer.class,remap=false)
public abstract class ArcNativeStaffMeshProbe {
    private static final ThreadLocal<ArcNativeStaffMeshScope> ARC_SCOPE=new ThreadLocal<>();
    @Inject(method="thirdPerson",at=@At("HEAD"),require=1)
    private static void begin(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
            PlayerModel<AbstractClientPlayer> model,float partial,CallbackInfo ci){
        ARC_SCOPE.remove();if(ArcNativeStaffClientSegment.observing()&&player==Minecraft.getInstance().player)ARC_SCOPE.set(new ArcNativeStaffMeshScope(player));
    }
    @Inject(method="thirdPerson",at=@At("RETURN"),require=1)
    private static void end(CallbackInfo ci){ARC_SCOPE.remove();}
    @Inject(method="attach",at=@At("RETURN"),require=1)
    private static void attached(PoseStack pose,NativeSkillMeshAssets.Binding binding,float time,Vector3f palm,CallbackInfo ci){
        var scope=ARC_SCOPE.get();if(scope==null||binding.inventoryHash()!=3769507633L
            ||!binding.bodyClip().startsWith("arc/arc_staff_attack_"))return;
        scope.attached=binding;scope.sourceTime=time;scope.socketMatrix=new Matrix4f(pose.last().pose());
    }
    @Inject(method="draw(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILcom/atlanticpho/destiny2mod/client/render/NativeSkillMeshAssets$Binding;Z)I",at=@At("HEAD"),require=1)
    private static void drawBegin(PoseStack pose,MultiBufferSource buffers,int light,NativeSkillMeshAssets.Binding binding,boolean fp,CallbackInfoReturnable<Integer> cir){
        var scope=ARC_SCOPE.get();if(scope==null||fp||scope.attached!=binding||scope.socketMatrix==null)return;
        scope.drawing=binding;scope.vertices=0;scope.consumers.clear();scope.matricesMatch=scope.socketMatrix.isFinite();
    }
    @Inject(method="vertex",at=@At("RETURN"),require=1)
    private static void vertexReturned(PoseStack pose,VertexConsumer buffer,float[] vertices,int at,int light,CallbackInfo ci){
        var scope=ARC_SCOPE.get();if(scope==null||scope.drawing==null)return;
        scope.vertices++;scope.consumers.add(System.identityHashCode(buffer));
        scope.matricesMatch&=scope.socketMatrix.equals(pose.last().pose(),0.000001f);
    }
    @Inject(method="draw(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILcom/atlanticpho/destiny2mod/client/render/NativeSkillMeshAssets$Binding;Z)I",at=@At("RETURN"),require=1)
    private static void drawReturned(PoseStack pose,MultiBufferSource buffers,int light,NativeSkillMeshAssets.Binding binding,boolean fp,CallbackInfoReturnable<Integer> cir){
        var scope=ARC_SCOPE.get();if(scope==null||scope.drawing!=binding)return;
        var source=NativeArcStaffAttackMotion.snapshot(scope.owner);var row=new LinkedHashMap<String,Object>();
        row.put("owner_id",scope.owner.getId());row.put("identity",source.get("identity"));row.put("source",new LinkedHashMap<>(source));
        row.put("body_clip",binding.bodyClip());row.put("inventory_hash",binding.inventoryHash());row.put("action",binding.action());
        row.put("socket_curve_identity",System.identityHashCode(binding.curve()));row.put("socket_source_time",scope.sourceTime);
        row.put("socket_curve_end",binding.curve().end());row.put("grip_inverse",binding.meshToLocator().get(new float[16]));
        row.put("socket_vertex_matrix",scope.socketMatrix.get(new float[16]));row.put("same_socket_vertex_matrix",scope.matricesMatch);
        row.put("vertex_returns",scope.vertices);row.put("renderer_returned_vertices",cir.getReturnValueI());row.put("consumer_identities",List.copyOf(scope.consumers));
        row.put("render_frame",scope.frame);row.put("world_pass",scope.world);row.put("texture",binding.texture().toString());
        row.put("GPU_visibility_verified",false);
        if(scope.vertices==cir.getReturnValueI())ArcNativeStaffClientSegment.actualMeshSubmitted(row);
        scope.drawing=null;
    }
}
