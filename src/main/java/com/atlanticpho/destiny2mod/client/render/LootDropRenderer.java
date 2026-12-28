package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.loot.*;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Only exported original Destiny meshes and textures; no procedural substitute geometry. */
@EventBusSubscriber(modid="destiny2mod",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class LootDropRenderer<T extends Entity> extends EntityRenderer<T> {
    static final ResourceLocation FILE=ResourceLocation.parse("destiny2mod:models/loot/native.json");
    private static volatile Map<String,Part[]> models=Map.of();
    public record Part(float[][] vertices,int[][] triangles,String program){}
    private record ModelFile(Map<String,Part[]> models,Map<String,LootRenderTypes.Program> programs){}
    public LootDropRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=.18f;}
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event){
        event.registerEntityRenderer(LootDrops.ITEM.get(),LootDropRenderer::new);
        event.registerEntityRenderer(LootDrops.GLIMMER.get(),LootDropRenderer::new);
    }
    @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent event){
        event.registerReloadListener(new SimplePreparableReloadListener<Map<String,Part[]>>(){
            @Override protected Map<String,Part[]> prepare(ResourceManager resources,ProfilerFiller profiler){
                try(var reader=resources.getResourceOrThrow(FILE).openAsReader()){
                    var model=new Gson().fromJson(reader,ModelFile.class);
                    LootRenderTypes.prepare(resources,model.programs);
                    return model.models;
                }catch(Exception ex){throw new IllegalStateException("Cannot load original Destiny loot assets",ex);}
            }
            @Override protected void apply(Map<String,Part[]> value,ResourceManager resources,ProfilerFiller profiler){models=value;}
        });
    }
    @SubscribeEvent public static void shaders(RegisterShadersEvent event) throws java.io.IOException {LootRenderTypes.register(event);}
    public static boolean ready(){return models.size()>=12&&LootRenderTypes.ready();}
    public static boolean hdrRendered(){return LootHdrRenderer.rendered();}
    public static String role(Entity entity){
        if(entity instanceof GlimmerPickupEntity)return "glimmer";
        var stack=((ItemEntity)entity).getItem();
        return LootDrops.engram((ItemEntity)entity)?stack.getOrDefault(ModDataComponents.RARITY.get(),Rarity.COMMON).getSerializedName():"material";
    }
    public static boolean draw(Entity entity,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        if(!LootRenderTypes.ready())return false;
        String key=entity instanceof GlimmerPickupEntity?switch(Math.floorMod(entity.getUUID().hashCode(),6)){
            case 1 -> "glimmer_1";
            case 2 -> "glimmer_2";
            case 3 -> "glimmer_3";
            case 4 -> "glimmer_4";
            case 5 -> "glimmer_5";
            default -> "glimmer";
        }:role(entity);
        var parts=models.get(key);
        return parts!=null&&LootHdrRenderer.enqueue(entity,parts,partial,pose,light);
    }
    static void drawLinear(Entity entity,Part[] parts,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();
        // MC ground presentation only; native mesh topology, UVs and texture assignments are unchanged.
        pose.translate(0,.24+Math.sin((entity.tickCount+partial)*.07+entity.getId())*.025,0);
        pose.mulPose(Axis.YP.rotationDegrees((entity.tickCount+partial)*1.3f+entity.getId()*37));
        var tangent=new org.joml.Vector3f();
        int brightness=Math.round(255*(.12f+.88f*Math.max(LightTexture.block(light),LightTexture.sky(light))/15f));
        for(var part:parts){
            var type=LootRenderTypes.get(part.program);var out=buffers.getBuffer(type);
            for(var tri:part.triangles)for(int i:tri){var v=part.vertices[i];
                pose.last().normal().transform(tangent.set(v[8],v[9],v[10])).normalize();
                out.addVertex(pose.last().pose(),v[0],v[1],v[2]).setColor(brightness,brightness,brightness,255).setUv(v[6],v[7])
                    .setUv1(snorm(tangent.x),snorm(tangent.y)).setUv2(snorm(tangent.z),snorm(v[11])).setNormal(pose.last(),v[3],v[4],v[5]);
            }
        }
        pose.popPose();
    }
    private static int snorm(float value){return Math.round(Math.clamp(value,-1,1)*32767);}
    @Override public void render(T entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){draw(entity,partial,pose,buffers,light);super.render(entity,yaw,partial,pose,buffers,light);}
    @Override public ResourceLocation getTextureLocation(T entity){return FILE;}
}
