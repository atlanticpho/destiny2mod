package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
import java.io.IOException;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;

/** Source surface order and winding matter: GBuffer walls point inward. */
final class LootRenderTypes {
    record Program(String[] textures,String blend,boolean cull){}
    private static final RenderStateShard.TransparencyStateShard PREMULTIPLIED=new RenderStateShard.TransparencyStateShard("loot_premultiplied",()->{
        RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    private record File(Map<String,Program> programs){}
    // GameRenderer registers shaders in apply, after all preparations. Keep
    // just the program descriptions until that same manager consumes them.
    private static final Map<net.minecraft.server.packs.resources.ResourceProvider,File> pending=
            Collections.synchronizedMap(new WeakHashMap<>());
    static void prepare(net.minecraft.server.packs.resources.ResourceManager owner,Map<String,Program> programs){
        pending.put(owner,new File(programs));
    }
    private static final Map<String,ShaderInstance> SHADERS=new HashMap<>();
    private static final Map<String,RenderType> TYPES=new HashMap<>();
    static void register(RegisterShadersEvent event) throws IOException {
        var provider=event.getResourceProvider();
        var file=pending.remove(provider instanceof GameRenderer.ResourceCache cache?cache.original():provider);
        if(file==null){
            // An independent shader reload may supply a different pack stack.
            try(var reader=provider.openAsReader(LootDropRenderer.FILE)){
                file=new Gson().fromJson(reader,File.class);
            }
        }
        TYPES.clear();SHADERS.clear();
        for(var entry:file.programs.entrySet()){
            String key=entry.getKey();Program spec=entry.getValue();
            event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace(key),DefaultVertexFormat.NEW_ENTITY),s->SHADERS.put(key,s));
            var textures=RenderStateShard.MultiTextureStateShard.builder();
            for(String texture:spec.textures)textures.add(ResourceLocation.parse(texture),true,false);
            boolean opaque=spec.blend.equals("opaque");
            var state=RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(()->SHADERS.get(key)))
                .setTextureState(textures.build()).setCullState(spec.cull?RenderStateShard.CULL:RenderStateShard.NO_CULL)
                .setTransparencyState(opaque?RenderStateShard.NO_TRANSPARENCY:PREMULTIPLIED)
                .setWriteMaskState(opaque?RenderStateShard.COLOR_DEPTH_WRITE:RenderStateShard.COLOR_WRITE);
            TYPES.put(key,RenderType.create(key,DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,256,false,false,state.createCompositeState(false)));
        }
        LootHdrRenderer.register(event);
    }
    static boolean ready(){return !TYPES.isEmpty()&&SHADERS.size()==TYPES.size()&&LootHdrRenderer.ready();}
    static RenderType get(String program){
        var shader=SHADERS.get(program);var cameraUniform=shader.getUniform("CameraWorld");
        if(cameraUniform!=null){var p=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();cameraUniform.set((float)p.x,(float)p.y,(float)p.z);}
        var rotation=shader.getUniform("CameraRotation");
        if(rotation!=null)rotation.set(new org.joml.Matrix4f().rotation(net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().rotation()));
        return Objects.requireNonNull(TYPES.get(program),program);
    }
    private LootRenderTypes(){}
}
