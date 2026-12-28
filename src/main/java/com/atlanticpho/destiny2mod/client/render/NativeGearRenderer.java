package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import java.io.IOException;
import java.util.*;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL31;

/** Consume the exported native material channels in the normal buffered mesh path. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeGearRenderer {
    private static NativeGearShader shader;
    private record Selection(ResourceLocation color,NativeGearViewColor.InputSnapshot inputs){}
    private static final int TYPE_LIMIT=512;
    // Exact ADS inputs can produce a new key every frame. Bound strong cache
    // ownership while allowing queued buffers to retain an evicted RenderType.
    private static final Map<Selection,RenderType> TYPES=new LinkedHashMap<>(64,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<Selection,RenderType> eldest){return size()>TYPE_LIMIT;}
    };
    private static final Set<RenderType> OWNED=Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Selection,RenderType> IRIS_TYPES=new LinkedHashMap<>(64,.75f,true){
        @Override protected boolean removeEldestEntry(Map.Entry<Selection,RenderType> eldest){return size()>TYPE_LIMIT;}
    };
    private record StaticEmissionConsumer(ShaderInstance shader,int program){}
    private static final Map<StaticEmissionConsumer,Boolean> STATIC_EMISSION=new HashMap<>();
    private static long staticEmissionFrame=Long.MIN_VALUE;
    private static long configuredDraws;
    private NativeGearRenderer(){}
    @SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException{
        event.registerShader(new NativeGearShader(event.getResourceProvider()),s->{shader=(NativeGearShader)s;TYPES.clear();IRIS_TYPES.clear();OWNED.clear();STATIC_EMISSION.clear();staticEmissionFrame=Long.MIN_VALUE;com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr.clear();});
        // Compile before GameRenderer commits the registered shader callbacks.
        // Their material clear retires FBOs and preserves this shared generation.
        com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr.prepareProgram(event.getResourceProvider());
    }
    public static long configuredDraws(){return configuredDraws;}
    /** Admission for the explicit GPU local-to-original-CPU-space contract. */
    public static boolean supportsResidentVertices(){
        return shader!=null&&shader.getUniform("MeshPose")!=null&&shader.getUniform("MeshNormal")!=null;
    }
    public static boolean owns(RenderType type){return type!=null&&OWNED.contains(type);}
    public static int cachedTypeCount(){return TYPES.size();}
    public static int cachedIrisTypeCount(){return IRIS_TYPES.size();}
    static void materialReads(ResourceLocation color,java.util.function.Consumer<ResourceLocation> read){
        if(MeshShaders.isIrisShaderPackInUse()||shader==null||!hasMaterialChannels(color)
                ||!MeshShaders.isLabPbrNormal(GunSurfaceProfiles.siblingTexture(color,"_n")))return;
        read.accept(GunSurfaceProfiles.siblingTexture(color,"_n"));read.accept(GunSurfaceProfiles.siblingTexture(color,"_r"));read.accept(GunSurfaceProfiles.siblingTexture(color,"_m"));
        if(hasNativeMaterial(color))read.accept(GunSurfaceProfiles.siblingTexture(color,"_i"));
        var emission=GunSurfaceProfiles.siblingTexture(color,"_emission");
        if(hasEmission(color))read.accept(emission);
    }
    private static boolean hasNativeMaterial(ResourceLocation color){
        if(color==null)return false;var skin=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(color);
        return skin!=null?skin.nativeMaterial()!=null:com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.hasFileTexture(GunSurfaceProfiles.siblingTexture(color,"_i"));
    }
    private static boolean hasEmission(ResourceLocation color){
        if(color==null)return false;var skin=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(color);
        return skin!=null?skin.emission()!=null:com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.hasFileTexture(GunSurfaceProfiles.siblingTexture(color,"_emission"));
    }
    /** Only the native MRT consumer includes live dye E. Iris's baked S alpha
     * can explicitly be the no-emission sentinel for a dynamic weight chart. */
    public static boolean integratesDynamicEmission(RenderType type,ResourceLocation color){return owns(type)&&com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.isNativeGbuffer(color);}
    /** Called only for an opaque surface. A ready LabPBR consumer owns baked E;
     * submitting the same E through EYES would overwrite its Gbuffer again. */
    public static boolean integratesStaticEmission(RenderType type,ResourceLocation color){
        if(integratesDynamicEmission(type,color))return true;
        if(color==null||!MeshShaders.isIrisShaderPackInUse())return false;
        var material=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(color);
        if(material==null||!material.nativeGbuffer())return false;
        // This is the same vanilla getter selected by the opaque base mesh;
        // Iris chooses the actual current hand/world program at this call site.
        var consumer=GameRenderer.getRendertypeEntityCutoutShader();
        if(consumer==null||consumer.getId()<=0)return false;
        var texture=Minecraft.getInstance().getTextureManager().getTexture(color,null);
        if(texture==null||!com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge.hasExistingCompanions(texture))return false;
        var key=new StaticEmissionConsumer(consumer,consumer.getId());
        long frame=com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq();
        if(frame<=0)return existingStaticConsumer(key);
        if(frame!=staticEmissionFrame){STATIC_EMISSION.clear();staticEmissionFrame=frame;}
        return STATIC_EMISSION.computeIfAbsent(key,NativeGearRenderer::existingStaticConsumer);
    }
    private static boolean existingStaticConsumer(StaticEmissionConsumer key){
        // An enabled pack/holder alone is insufficient: SPECULAR_MAPPING may
        // have compiled the sampler out. No program-name whitelist is needed.
        int index=GL31.glGetUniformIndices(key.program(),"specular");
        return index!=GL31.GL_INVALID_INDEX
            &&GL31.glGetActiveUniformsi(key.program(),index,GL31.GL_UNIFORM_TYPE)==GL20.GL_SAMPLER_2D;
    }
    private static boolean hasMaterialChannels(ResourceLocation color){
        if(color==null)return false;
        var skin=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(color);
        // MaterialSet is published only after every DynamicTexture has uploaded.
        // These resources live in TextureManager, not the resource-pack manager.
        if(skin!=null)return skin.normal()!=null&&skin.roughness()!=null&&skin.metal()!=null;
        return com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.hasFileMaterialChannels(color);
    }
    public static RenderType select(ResourceLocation color,RenderType fallback){
        return select(color,fallback,net.minecraft.world.item.ItemStack.EMPTY);
    }
    public static RenderType select(ResourceLocation color,RenderType fallback,net.minecraft.world.item.ItemStack stack){
        return select(color,fallback,stack,false,0);
    }
    public static RenderType select(ResourceLocation color,RenderType fallback,net.minecraft.world.item.ItemStack stack,boolean firstPerson,float aim){
        if(MeshShaders.isIrisShaderPackInUse()&&!NativeLensRenderer.isMaterialPreview()){
            if(NativeGearViewColor.hasPbrShellEmission(color)){
                var selection=new Selection(color,NativeGearViewColor.InputSnapshot.capture(stack,firstPerson,aim));
                // Updates belong to the eventual batch, not selection time. Two
                // stacks sharing a skin may carry different ADS/ammo snapshots.
                // The shader/state/vertices remain the established Iris cutout path.
                return IRIS_TYPES.computeIfAbsent(selection,key->RenderType.create("destiny2mod_iris_shell",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,256,true,false,
                    RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(()->{
                            com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr.update(key.color(),key.inputs());
                            return ResidentEntityShader.select(false);
                        }))
                        .setTextureState(new RenderStateShard.TextureStateShard(key.color(),false,false))
                        .setTransparencyState(RenderStateShard.NO_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP).setOverlayState(RenderStateShard.OVERLAY).createCompositeState(true)));
            }
            com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr.update(color);
            return fallback;
        }
        var normal=GunSurfaceProfiles.siblingTexture(color,"_n");
        // Preserve existing unlabelled textures and shader-pack ownership. A native
        // manifest proves channel encoding; texture suffixes alone do not.
        if(shader==null||!NativeIridescenceTexture.available()||!hasMaterialChannels(color)||!MeshShaders.isLabPbrNormal(normal))return fallback;
        var inputs=NativeGearViewColor.hasLiveEmission(color)?NativeGearViewColor.InputSnapshot.capture(stack,firstPerson,aim):NativeGearViewColor.InputSnapshot.NONE;
        var selection=new Selection(color,inputs);
        var type=TYPES.computeIfAbsent(selection,key->{var t=key.color();return RenderType.create("destiny2mod_native_gear",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.TRIANGLES,256,true,false,
            RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(()->{
                    // The shader is shared across factory, legacy and dynamic
                    // materials. Never borrow the preceding draw's released IDs.
                    shader.beginMaterial();
                    RenderSystem.setShaderTexture(1,t);
                    RenderSystem.setShaderTexture(11,t);
                    RenderSystem.setShaderTexture(3,GunSurfaceProfiles.siblingTexture(t,"_n"));
                    RenderSystem.setShaderTexture(4,GunSurfaceProfiles.siblingTexture(t,"_r"));
                    RenderSystem.setShaderTexture(5,GunSurfaceProfiles.siblingTexture(t,"_m"));
                    var material=GunSurfaceProfiles.siblingTexture(t,"_i");
                    boolean indexed=hasNativeMaterial(t);
                    shader.safeGetUniform("NativeMaterial").set(indexed?1:0);
                    boolean nativeGbuffer=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.isNativeGbuffer(t);
                    shader.safeGetUniform("NativeGbuffer").set(nativeGbuffer?1:0);
                    RenderSystem.setShaderTexture(6,indexed?material:t);
                    NativeIridescenceTexture.bind(7);
                    var emission=GunSurfaceProfiles.siblingTexture(t,"_emission");
                    boolean legacyEmission=hasEmission(t);
                    shader.safeGetUniform("LegacyEmission").set(nativeGbuffer&&legacyEmission?1:0);
                    RenderSystem.setShaderTexture(10,legacyEmission?emission:t);
                    com.atlanticpho.destiny2mod.client.skin.DynamicDyeEmission.applyNativeGear(shader,t,8,9);
                    NativeGearViewColor.configure(shader,t,key.inputs());
                    configuredDraws++;return shader;
                }))
                .setTextureState(new RenderStateShard.TextureStateShard(t,false,false))
                .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                .setCullState(RenderStateShard.NO_CULL).setLightmapState(RenderStateShard.LIGHTMAP)
                // This shader consumes source coverage at unit 1. Vanilla
                // overlay setup runs after shader setup and would replace it.
                .setOverlayState(RenderStateShard.NO_OVERLAY).createCompositeState(true));});
        OWNED.add(type);return type;
    }
}
