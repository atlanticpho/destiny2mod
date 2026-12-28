package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/** 80C333C7 surface. Images belong to NativeSkillMeshAssets, programs to GameRenderer. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT,
    bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class NativeVoidShieldMaterial {
    record Maps(ResourceLocation base,ResourceLocation control,ResourceLocation normal) {}
    private static final java.util.Map<LivingEntity,Mounted> mounts=new java.util.WeakHashMap<>();
    record Mounted(long frame,net.minecraft.world.phys.Vec3 origin,Matrix4f model,float[] vertices){
        int bytes(){return vertices.length/12*64;}
        void append(ByteBuffer result,NativeSolarMcSpace space){
            var camera=space.positionFromMc(origin);
            float scale=(float)space.unitsPerBlock();
            var point=new Vector3f();
            var normal=model.normal(new org.joml.Matrix3f());
            boolean flip=com.atlanticpho.destiny2mod.Destiny2Mod.INVERT_MESH_V;
            float parity=(model.determinant3x3()<0?-1:1)*(flip?-1:1);
            for(int i=0;i<vertices.length;i+=12){
                model.transformPosition(point.set(vertices[i],vertices[i+1],vertices[i+2]));
                result.putFloat((float)camera.x+point.x*scale).putFloat((float)camera.y-point.z*scale)
                        .putFloat((float)camera.z+point.y*scale).putFloat(1);
                normal.transform(point.set(vertices[i+5],vertices[i+6],vertices[i+7])).normalize();
                result.putFloat(point.x).putFloat(-point.z).putFloat(point.y).putFloat(0);
                model.transformDirection(point.set(vertices[i+8],vertices[i+9],vertices[i+10])).normalize();
                result.putFloat(point.x).putFloat(-point.z).putFloat(point.y).putFloat(vertices[i+11]*parity);
                result.putFloat(vertices[i+3]).putFloat(flip?1-vertices[i+4]:vertices[i+4]).putFloat(0).putFloat(0);
            }
        }
    }

    // Prepare the rigid part of the stage-7 vertex layout once per resource version.
    static float[] prepare(NativeSkillMeshAssets.Mesh mesh){
        var batches=mesh.batches().stream().filter(b->NativePartVisibility.visible(b.sourcePartFlags(),false,false)).toList();
        float[] result=new float[batches.stream().mapToInt(b->b.vertices().length/8).sum()*12];
        int out=0;
        var tangent=new Vector3f();
        for(var batch:batches){
            float[] v=batch.vertices();
            for(int a=0;a<v.length;a+=24){
                float du=v[a+11]-v[a+3],dv=v[a+12]-v[a+4],su=v[a+19]-v[a+3],sv=v[a+20]-v[a+4];
                float det=du*sv-dv*su;
                for(int axis=0;axis<3;axis++){
                    int i=a+axis;
                    tangent.setComponent(axis,((v[i+8]-v[i])*sv-(v[i+16]-v[i])*dv)*(det<0?-1:1));
                }
                if(tangent.lengthSquared()<1e-18f){
                    tangent.set(v[a+5],v[a+6],v[a+7]);
                    if(Math.abs(tangent.x)<.9f)tangent.cross(1,0,0);else tangent.cross(0,1,0);
                }
                tangent.normalize();
                for(int i=a;i<a+24;i+=8){
                    System.arraycopy(v,i,result,out,8);
                    result[out+8]=tangent.x;result[out+9]=tangent.y;result[out+10]=tangent.z;result[out+11]=det<0?-1:1;
                    out+=12;
                }
            }
        }
        return result;
    }
    static void capture(AbstractClientPlayer player,PoseStack pose,float[] vertices){
        var transform=GuardianPoseSockets.modelCaptureTransform(player,GuardianPoseSockets.View.THIRD_PERSON);
        if(transform.isEmpty())return;
        var tr=transform.get();
        mounts.put(player,new Mounted(tr.frame(),tr.cameraOrigin(),tr.posedToWorldRelative().mul(pose.last().pose()),vertices));
    }
    static void clear(){mounts.clear();}
    static Mounted current(LivingEntity owner){
        var held=mounts.get(owner);
        return held!=null&&held.frame()==GuardianPoseSockets.frame()?held:null;
    }
    private static ShaderInstance shader;
    private static Maps maps;
    private static RenderType surface;
    private static long submissions;

    @net.neoforged.bus.api.SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.parse("destiny2mod:void_shield"),DefaultVertexFormat.NEW_ENTITY),s->shader=s);
    }

    static void apply(Maps source,DynamicTexture control,DynamicTexture normal) {
        clear();maps=source;
        surface=RenderType.create("destiny2mod_void_shield",DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.TRIANGLES,256,true,false,RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(()->{
                    shader.setSampler("ControlMap",control);
                    shader.setSampler("NormalMap",normal);
                    submissions++;
                    return shader;
                }))
                .setTextureState(new RenderStateShard.TextureStateShard(source.base(),false,false))
                .setCullState(RenderStateShard.NO_CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .createCompositeState(false));
    }
    static RenderType select(ResourceLocation texture){return maps!=null&&maps.base().equals(texture)?surface:null;}
    public static long submissions(){return submissions;}
    private NativeVoidShieldMaterial(){}
}
