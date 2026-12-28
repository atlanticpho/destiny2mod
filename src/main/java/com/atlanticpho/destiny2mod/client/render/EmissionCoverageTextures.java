package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/** Derived hand coverage belongs to the resident source and shader generation.
 * Preparation consumes its uploaded E; a draw only selects a prepared texture. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class EmissionCoverageTextures {
    private static final Map<ResourceLocation,Resident> RESIDENTS=new LinkedHashMap<>();
    private static EmissionCoveragePass pass;
    private static long generation,sequence;
    public static long preparedSources;
    private EmissionCoverageTextures() {}

    /** ABGR/RGBA8 reference contract: retain all nonblack RGBA exactly. */
    public static int coveragePixel(int pixel){return (pixel&0x00ffffff)==0?0:pixel;}

    /** Called by material preparation after the original E transfer completes.
     * Dynamic/native E has its own coverage and is never converted. */
    public static void prepareResident(ResourceLocation source){
        RenderSystem.assertOnRenderThreadOrInit();
        var mc=Minecraft.getInstance();
        if(mc.getResourceManager().getResource(source).isEmpty())return;
        var textures=mc.getTextureManager();
        var owner=textures.getTexture(source,null);
        if(owner==null)throw new IllegalStateException("Emission source is not resident: "+source);
        if(pass==null)throw new IllegalStateException("Emission coverage shader generation is not prepared");
        var old=RESIDENTS.get(source);
        int texture=owner.getId();
        var image=pass.prepare(source,owner,texture);
        if(old!=null&&old.image==image)return;
        var output=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,
            "dynamic/emission_coverage/"+generation+"/"+(++sequence));
        textures.register(output,new CoverageTexture(image));
        RESIDENTS.put(source,new Resident(owner,texture,output,image));
        if(old!=null){MeshRenderTypes.retire(old.output);textures.release(old.output);}
        preparedSources++;
    }

    public static ResourceLocation forHandEyes(ResourceLocation source){
        if(source==null||!GunHandRenderContext.active()||!MeshShaders.isIrisShaderPackInUse()
            ||!IrisGunHandCompat.isSolidPass())return source;
        var resident=RESIDENTS.get(source);
        return resident==null?source:resident.output;
    }

    /** The original texture owner calls this when its actual residency ends. */
    static void refined(ResourceLocation source,int texture){
        var old=RESIDENTS.get(source);
        if(old!=null&&old.sourceTexture==texture){
            retire(source);prepareResident(source);
        }
    }
    public static void retire(ResourceLocation source,AbstractTexture owner){
        var resident=RESIDENTS.get(source);
        if(resident!=null&&resident.owner==owner)retire(source);
    }
    public static void retire(ResourceLocation source){
        var resident=RESIDENTS.remove(source);
        if(resident!=null){MeshRenderTypes.retire(resident.output);Minecraft.getInstance().getTextureManager().release(resident.output);}
    }
    /** Resource/shader generation retirement, never an item/world visibility clear. */
    public static void clear(){
        var textures=Minecraft.getInstance().getTextureManager();
        for(var resident:RESIDENTS.values())textures.release(resident.output);
        RESIDENTS.clear();MeshRenderTypes.clear();
    }
    @SubscribeEvent public static void reload(RegisterShadersEvent ignored){
        RenderSystem.assertOnRenderThreadOrInit();
        var next=prepareProgram();
        clear();
        if(pass!=null)pass.close();
        pass=next;generation++;
    }
    /** The world pipeline can activate after shader registration. Its current
     * visibility does not own this resource-generation utility program. */
    static EmissionCoveragePass prepareProgram(){
        RenderSystem.assertOnRenderThreadOrInit();
        return org.lwjgl.opengl.GL.getCapabilities().OpenGL33
            ?new EmissionCoveragePass(GlStateManager::_deleteTexture):null;
    }
    private record Resident(AbstractTexture owner,int sourceTexture,ResourceLocation output,EmissionCoveragePass.Image image){}
    private static final class CoverageTexture extends AbstractTexture {
        private final EmissionCoveragePass.Image image;
        CoverageTexture(EmissionCoveragePass.Image image){this.image=image;id=image.texture();}
        @Override public void load(ResourceManager ignored){}
        @Override public void close(){image.close();id=-1;}
    }
}
