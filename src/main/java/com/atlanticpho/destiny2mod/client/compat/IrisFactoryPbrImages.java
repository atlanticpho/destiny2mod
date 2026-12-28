package com.atlanticpho.destiny2mod.client.compat;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.PreparedTextureImages;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.concurrent.Executor;
import net.minecraft.Util;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

/** CPU-only handoff inside one actual Iris factory loader call. Iris still
 * creates, uploads and owns its original SimpleTexture companion objects. */
public final class IrisFactoryPbrImages {
    public interface Source {
        ResourceLocation destiny2mod$sourceLocation();
    }
    public interface PipelinePbrGate {
        boolean destiny2mod$consumesPbr();
        default boolean destiny2mod$hasPbrResources(){return destiny2mod$consumesPbr();}
    }
    public interface ResidentPbrLookup {
        Object destiny2mod$existingHolder(int texture);
    }

    private static final Logger LOGGER=LogUtils.getLogger();
    private static final ThreadLocal<Scope> CURRENT=new ThreadLocal<>();
    private IrisFactoryPbrImages(){}

    /** An explicit weapon material demand may prepare its existing Iris holder
     * before world rendering. The loader, formats and holder ownership stay Iris's. */
    public static void prepareResident(TextureManager textures,ResourceLocation color){
        if(!MeshShaders.isIrisShaderPackInUse()||!IrisAccess.hasPbrResources())return;
        var texture=textures.getTexture(color,null);
        if(texture!=null&&(texture.getClass()==SimpleTexture.class&&ClientSkinManager.forColor(color)==null||IrisDynamicPbrBridge.isManaged(texture)))
            IrisAccess.prepareHolder(texture.getId());
    }
    public static boolean needsPreparation(TextureManager textures,ResourceLocation color){
        if(!MeshShaders.isIrisShaderPackInUse()||!IrisAccess.hasPbrResources()||ClientSkinManager.forColor(color)!=null)return false;
        var texture=textures.getTexture(color,null);
        return texture==null||texture.getClass()==SimpleTexture.class&&!IrisAccess.hasHolder(texture.getId());
    }
    /** The selected shader resource generation, independent of a draw call. */
    public static boolean hasPbrResources(){return MeshShaders.isIrisShaderPackInUse()&&IrisAccess.hasPbrResources();}

    // Explicit CPU preparation belongs to the caller. The Iris loader consumes
    // the active PreparedTextureImages batch through SimpleTexture directly.
    static Scope forMaterial(ResourceManager resources,ResourceLocation normal,ResourceLocation specular,
                             ResourceLocation activeNormal,boolean activeMaterial,boolean dynamic,Executor executor){
        if(!activeMaterial || dynamic || !normal.equals(activeNormal))return null;
        return prepare(resources,null,normal,specular,executor);
    }

    public static boolean wantsHolder(AbstractTexture texture){
        if(!MeshShaders.isIrisShaderPackInUse()||!RenderSystem.isOnRenderThread()
                || Destiny2Mod.MESH_RENDER_TYPE==null||texture.getClass()!=SimpleTexture.class
                || !(texture instanceof Source source))return false;
        var base=source.destiny2mod$sourceLocation();
        return ClientSkinManager.forColor(base)==null&&IrisAccess.consumesPbr()
                &&IrisPaths.NORMAL.append(base).equals(Destiny2Mod.MESH_NORMAL_TEXTURE);
    }
    public static void registered(TextureManager manager,ResourceLocation path,AbstractTexture texture){
        if(manager.getTexture(path,null)==texture)IrisAccess.prepareHolder(texture.getId());
    }
    static Scope beginRegistration(ResourceManager resources,AbstractTexture texture){
        if(!wantsHolder(texture))return null;
        var base=((Source)texture).destiny2mod$sourceLocation();
        return prepare(resources,base,IrisPaths.NORMAL.append(base),IrisPaths.SPECULAR.append(base),Util.backgroundExecutor());
    }

    static Scope forRegistration(ResourceManager resources,ResourceLocation color,ResourceLocation normal,ResourceLocation specular,
                                 ResourceLocation activeNormal,boolean activeMaterial,boolean shouldBindPbr,
                                 boolean renderingWorld,boolean dynamic,Executor executor){
        if(!activeMaterial || !shouldBindPbr || !renderingWorld || dynamic || !normal.equals(activeNormal))return null;
        return prepare(resources,color,normal,specular,executor);
    }

    static boolean reusesRegistration(ResourceManager resources,ResourceLocation base){
        var scope=CURRENT.get();
        return scope!=null&&scope.resources==resources&&base.equals(scope.color);
    }

    private static Scope prepare(ResourceManager resources,ResourceLocation color,ResourceLocation normal,ResourceLocation specular,Executor executor){
        var locations=color==null?new ResourceLocation[]{normal,specular}:new ResourceLocation[]{color,normal,specular};
        return new Scope(resources,color,normal,specular,PreparedTextureImages.prepare(resources,executor,locations));
    }
    /** Iris owns only its material boundary and holder demand. The shared CPU
     * scope owns preparation, exact resource handoff and unused image release. */
    public static final class Scope implements AutoCloseable {
        private final Scope previous;
        private final ResourceManager resources;
        private final ResourceLocation color,normal,specular;
        private final PreparedTextureImages.Scope images;
        private boolean closed;
        private Scope(ResourceManager resources,ResourceLocation color,ResourceLocation normal,ResourceLocation specular,PreparedTextureImages.Scope images){
            this.resources=resources;this.color=color;this.normal=normal;this.specular=specular;this.images=images;
            previous=CURRENT.get();CURRENT.set(this);
        }
        public void registered(TextureManager manager,ResourceLocation path,AbstractTexture input){
            if(color!=null&&manager.getTexture(path,null)==input)IrisAccess.prepareHolder(input.getId());
        }
        @Override public void close(){
            if(closed)return;closed=true;
            try{images.close();}
            finally{
                if(previous==null)CURRENT.remove();else CURRENT.set(previous);
                LOGGER.debug("[IrisFactoryPbrImages] color={} color_handoff={} normal={} normal_handoff={} specular={} specular_handoff={}",
                    color,color!=null&&images.handedOff(color),normal,images.handedOff(normal),specular,images.handedOff(specular));
            }
        }
    }

    /** Public Iris calls are bound once, after its existing availability gate.
     * Only the two original private consumer booleans use the typed mixin. */
    private static final class IrisAccess {
        private static final MethodHandle PIPELINE_MANAGER,PIPELINE,HOLDER;
        private static final ResidentPbrLookup RESIDENTS;
        static{
            try{
                var lookup=MethodHandles.publicLookup();
                PIPELINE_MANAGER=lookup.unreflect(Class.forName("net.irisshaders.iris.Iris").getMethod("getPipelineManager"));
                PIPELINE=lookup.unreflect(Class.forName("net.irisshaders.iris.pipeline.PipelineManager").getMethod("getPipelineNullable"));
                var manager=Class.forName("net.irisshaders.iris.pbr.texture.PBRTextureManager");
                var instance=manager.getField("INSTANCE").get(null);
                HOLDER=lookup.unreflect(manager.getMethod("getOrLoadHolder",int.class)).bindTo(instance);
                RESIDENTS=(ResidentPbrLookup)instance;
            }catch(ReflectiveOperationException failure){throw new ExceptionInInitializerError(failure);}
        }
        private static boolean consumesPbr(){
            try{return PIPELINE.invoke(PIPELINE_MANAGER.invoke()) instanceof PipelinePbrGate gate && gate.destiny2mod$consumesPbr();}
            catch(RuntimeException|Error failure){throw failure;}
            catch(Throwable failure){throw new IllegalStateException("Iris PBR consumer query failed",failure);}
        }
        private static boolean hasPbrResources(){
            try{return PIPELINE.invoke(PIPELINE_MANAGER.invoke()) instanceof PipelinePbrGate gate && gate.destiny2mod$hasPbrResources();}
            catch(RuntimeException|Error failure){throw failure;}
            catch(Throwable failure){throw new IllegalStateException("Iris PBR resource query failed",failure);}
        }
        private static void prepareHolder(int color){
            try{HOLDER.invoke(color);}
            catch(RuntimeException|Error failure){throw failure;}
            catch(Throwable failure){throw new IllegalStateException("Iris factory holder preparation failed",failure);}
        }
        private static boolean hasHolder(int color){
            return RESIDENTS.destiny2mod$existingHolder(color)!=null;
        }
    }

    /** Bind only when the optional Iris loader actually calls us. Its own path
     * function preserves suffix placement for every supported resource path. */
    private enum IrisPaths {
        NORMAL, SPECULAR;
        private final MethodHandle suffix;
        IrisPaths(){
            try{
                var type=Class.forName("net.irisshaders.iris.pbr.texture.PBRType");
                var value=type.getField(name()).get(null);
                suffix=MethodHandles.publicLookup().unreflect(type.getMethod("appendSuffix",String.class)).bindTo(value);
            }catch(ReflectiveOperationException failure){throw new ExceptionInInitializerError(failure);}
        }
        private ResourceLocation append(ResourceLocation base){
            return base.withPath(path->{
                try{return (String)suffix.invokeExact(path);}
                catch(RuntimeException|Error failure){throw failure;}
                catch(Throwable failure){throw new IllegalStateException("Iris PBR suffix invocation failed",failure);}
            });
        }
    }
}
