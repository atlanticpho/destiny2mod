package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import java.io.IOException;

/** Vanilla cutout/eyes, preserving the CPU emitter's posed attribute space. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT,
    bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class ResidentEntityShader extends ShaderInstance {
    private static ResidentEntityShader cutout,eyes;
    private static final org.joml.Matrix4f IDENTITY=new org.joml.Matrix4f();
    private static final org.joml.Matrix3f NORMAL=new org.joml.Matrix3f();
    private ResidentEntityShader(net.minecraft.server.packs.resources.ResourceProvider resources,String name)throws IOException {
        super(resources,ResourceLocation.withDefaultNamespace(name),DefaultVertexFormat.NEW_ENTITY);
    }
    @net.neoforged.bus.api.SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException {
        cutout=eyes=null;
        event.registerShader(new ResidentEntityShader(event.getResourceProvider(),"d2_resident_cutout"),s->cutout=(ResidentEntityShader)s);
        event.registerShader(new ResidentEntityShader(event.getResourceProvider(),"d2_resident_eyes"),s->eyes=(ResidentEntityShader)s);
    }
    public static boolean available(boolean emission){return !MeshShaders.isIrisShaderPackInUse()&&(emission?eyes:cutout)!=null;}
    public static ShaderInstance select(boolean emission){
        var shader=emission?eyes:cutout;
        if(!MeshShaders.isIrisShaderPackInUse()&&shader!=null){shader.resetPose();return shader;}
        return emission?GameRenderer.getRendertypeEyesShader():GameRenderer.getRendertypeEntityCutoutShader();
    }
    public void pose(org.joml.Matrix4f pose,org.joml.Matrix3f normal){safeGetUniform("MeshPose").set(pose);safeGetUniform("MeshNormal").set(normal);}
    // The EYES vertex shader only consumes position, color and UV.
    void eyesPose(org.joml.Matrix4f pose){safeGetUniform("MeshPose").set(pose);}
    public void resetPose(){pose(IDENTITY,NORMAL);}
}
