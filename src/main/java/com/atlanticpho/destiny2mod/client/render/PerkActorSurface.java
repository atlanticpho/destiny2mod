package com.atlanticpho.destiny2mod.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/** A part owns its material for one reload. Source indices stay with the part.
 * No image queries, sampler construction or shader compilation during draw. */
final class PerkActorSurface {
    private static ShaderInstance shader;
    private static final String[] INPUTS={"SurfaceMask","SurfaceNormal","DetailColor","DetailNormal","SurfaceDetail"};
    record Input(String resource,int size,int format){}
    Input[] maps;
    private transient NativeMipTexture.Sampler[] prepared;
    private transient RenderType pass;

    static void register(RegisterShadersEvent event)throws IOException {
        shader=null;
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.withDefaultNamespace("d2_actor_surface"),DefaultVertexFormat.NEW_ENTITY),s->shader=s);
    }
    boolean prepare(ResourceManager manager,Map<PerkActor.TextureKey,NativeMipTexture.Sampler> local,
                    NativeMipTexture.Sampler base)throws IOException {
        prepared=null;
        pass=null;
        if(maps==null||(maps.length!=2&&maps.length!=5))throw new IOException("Invalid actor material layout");
        var ids=new ResourceLocation[maps.length];
        // The extra pass exists only for an authored set. Partial packs must not
        // bind an unrelated map or prepare textures without a consumer.
        for(int i=0;i<ids.length;i++){
            ids[i]=ResourceLocation.parse(maps[i].resource);
            if(manager.getResource(ids[i]).isEmpty())return false;
        }
        var textures=new NativeMipTexture.Sampler[ids.length];
        for(int i=0;i<ids.length;i++){
            var id=ids[i];
            var spec=maps[i];
            if(spec.format!=(i==2?72:98))throw new IOException("Actor channel format "+id);
            var key=new PerkActor.TextureKey(id,spec.format,spec.size);
            var texture=local.get(key);
            if(texture==null){
                try(var stream=manager.open(id)){
                    var data=BlockTexture.read(stream);
                    if(data.format!=spec.format||data.width!=spec.size||data.height!=spec.size||
                       data.levels!=32-Integer.numberOfLeadingZeros(spec.size))
                        throw new IOException("Incomplete actor material "+id);
                    texture=NativeMipTexture.blockSampler(id,data,true);
                }
                local.put(key,texture);
            }
            textures[i]=texture;
        }
        prepared=textures;
        pass=RenderType.create("d2_actor_surface",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.QUADS,
            65536,false,false,RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(()->shader))
            .setTextureState(new RenderStateShard.TextureStateShard(NativeMipTexture.location(base),true,true))
            .setLightmapState(RenderStateShard.LIGHTMAP).setCullState(RenderStateShard.NO_CULL)
            .createCompositeState(false));
        return true;
    }
    void collect(Consumer<NativeMipTexture.Sampler> sink){
        for(var sampler:prepared)sink.accept(sampler);
    }
    RenderType bind(){
        if(shader==null)return null;
        for(int i=0;i<prepared.length;i++){
            var id=NativeMipTexture.resident(prepared[i]);
            if(id==null)return null;
            var texture=NativeMuzzleFlash.residentTexture(id);
            if(texture==null)return null;
            shader.setSampler(INPUTS[i],texture.getId());
        }
        shader.safeGetUniform("Layered").set(prepared.length==5?1:0);
        return pass;
    }
}
