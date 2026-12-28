package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/**
 * 网格 PBR 着色器（normal + roughness + metalness）的注册与持有。
 *
 * <p>着色器资源位于 {@code assets/destiny2mod/shaders/core/destiny_mesh.{json,vsh,fsh}}，
 * 采样器约定：Sampler0=主贴图、Sampler1=Overlay（MC 占用）、Sampler2=Lightmap（MC 占用）、
 * Sampler3=法线、Sampler4=粗糙度、Sampler5=金属度。
 */
public final class MeshShaders {

    @Nullable
    private static ShaderInstance meshShader;

    private static final IrisBinding IRIS=IrisBinding.load();

    private MeshShaders() {
    }

    /** Optional Iris API is bound once; pack changes are observed immediately. */
    public static boolean isIrisShaderPackInUse(){return IRIS!=null&&IRIS.inUse();}

    /** BufferBuilder uses quick-pack + skipExtension, not shader override gates. */
    static com.mojang.blaze3d.vertex.VertexFormat entityVertexFormat(){
        return IRIS!=null&&IRIS.extending()?IRIS.entity:DefaultVertexFormat.NEW_ENTITY;
    }
    /** Use the render owner's chosen layout when Iris extends the worker's BufferBuilder. */
    public static com.mojang.blaze3d.vertex.BufferBuilder entityBuilder(com.mojang.blaze3d.vertex.ByteBufferBuilder memory,
                                                                        com.mojang.blaze3d.vertex.VertexFormat format){
        var mode=com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLES;
        if(IRIS==null||IRIS.skipExtension==null)return new com.mojang.blaze3d.vertex.BufferBuilder(memory,mode,format);
        boolean previous=IRIS.skipExtension.get();
        try{
            IRIS.skipExtension.set(format==DefaultVertexFormat.NEW_ENTITY);
            return new com.mojang.blaze3d.vertex.BufferBuilder(memory,mode,DefaultVertexFormat.NEW_ENTITY);
        }finally{IRIS.skipExtension.set(previous);}
    }
    /** Only fully buffered Iris sources call draw inside the original material
     * state. Keep submitting through the actual wrapper, including entity IDs. */
    public static final class IrisBatch {
        private static final String SOURCE="net.irisshaders.batchedentityrendering.impl.FullyBufferedMultiBufferSource";
        private final java.lang.invoke.MethodHandle unwrap;
        private final java.lang.reflect.Method getPass,setPass;

        private IrisBatch() throws ReflectiveOperationException {
            var holder=Class.forName("net.irisshaders.batchedentityrendering.impl.BlendingStateHolder");
            if(!holder.isAssignableFrom(net.minecraft.client.renderer.RenderType.class))
                throw new NoSuchMethodException("Missing Iris render type extension");
            getPass=holder.getMethod("getTransparencyType");
            setPass=holder.getMethod("setTransparencyType",getPass.getReturnType());
            var wrapper=Class.forName("net.irisshaders.iris.layer.BufferSourceWrapper");
            unwrap=java.lang.invoke.MethodHandles.publicLookup().unreflect(wrapper.getMethod("getOriginal"));
        }
        private static IrisBatch load(){
            if(IRIS==null||IRIS.skipExtension==null)return null;
            try{return new IrisBatch();}
            catch(ReflectiveOperationException|LinkageError e){
                Destiny2Mod.LOGGER.warn("Iris batch API unavailable, retaining entity consumers",e);
                return null;
            }
        }
        public boolean accepts(net.minecraft.client.renderer.MultiBufferSource source){
            if(source.getClass().getName().equals("net.irisshaders.iris.layer.BufferSourceWrapper")){
                try{source=(net.minecraft.client.renderer.MultiBufferSource)unwrap.invoke(source);}
                catch(Throwable failure){throw new IllegalStateException("Iris buffer owner",failure);}
            }
            String name=source.getClass().getName();
            return SOURCE.equals(name)||(SOURCE+"$UnflushableWrapper").equals(name);
        }
        public void copyPass(net.minecraft.client.renderer.RenderType material,net.minecraft.client.renderer.RenderType target)
                throws ReflectiveOperationException {
            setPass.invoke(target,getPass.invoke(material));
        }
    }
    @Nullable public static final IrisBatch IRIS_BATCH=IrisBatch.load();

    private static final class IrisBinding {
        private final java.lang.invoke.MethodHandle apiInUse,quickInUse;
        private final ThreadLocal<Boolean> skipExtension;
        private final com.mojang.blaze3d.vertex.VertexFormat entity;
        private IrisBinding(java.lang.invoke.MethodHandle apiInUse,java.lang.invoke.MethodHandle quickInUse,
                ThreadLocal<Boolean> skipExtension,com.mojang.blaze3d.vertex.VertexFormat entity){
            this.apiInUse=apiInUse;this.quickInUse=quickInUse;this.skipExtension=skipExtension;this.entity=entity;
        }
        private static IrisBinding load(){
            Class<?> api;
            try{api=Class.forName("net.irisshaders.iris.api.v0.IrisApi");}
            catch(ClassNotFoundException|LinkageError absent){return null;}
            try {
                var lookup=java.lang.invoke.MethodHandles.publicLookup();
                Object instance=api.getMethod("getInstance").invoke(null);
                var inUse=lookup.findVirtual(api,"isShaderPackInUse",java.lang.invoke.MethodType.methodType(boolean.class)).bindTo(instance);
                try {
                var quick=lookup.findStatic(Class.forName("net.irisshaders.iris.Iris"),"isPackInUseQuick",java.lang.invoke.MethodType.methodType(boolean.class));
                @SuppressWarnings("unchecked") var skip=(ThreadLocal<Boolean>)Class.forName("net.irisshaders.iris.vertices.ImmediateState").getField("skipExtension").get(null);
                var entity=(com.mojang.blaze3d.vertex.VertexFormat)Class.forName("net.irisshaders.iris.vertices.IrisVertexFormats").getField("ENTITY").get(null);
                return new IrisBinding(inUse,quick,skip,entity);
                }catch(ReflectiveOperationException|LinkageError|ClassCastException unavailable){
                    Destiny2Mod.LOGGER.warn("Iris vertex extension unavailable",unavailable);
                    return new IrisBinding(inUse,null,null,null);
                }
            }catch(ReflectiveOperationException|LinkageError unavailable){
                Destiny2Mod.LOGGER.warn("Iris public API unavailable",unavailable);
                return null;
            }
        }
        private boolean inUse(){
            try{return (boolean)apiInUse.invokeExact();}
            catch(Throwable error){throw new IllegalStateException("Iris pack state query failed",error);}
        }
        private boolean extending(){
            try{return skipExtension!=null&&!skipExtension.get()&&(boolean)quickInUse.invokeExact();}
            catch(Throwable error){throw new IllegalStateException("Iris vertex format query failed",error);}
        }
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        Destiny2Mod.LOGGER.info("[W-mesh] RegisterShadersEvent 触发，开始注册 destiny_mesh 着色器");
        event.registerShader(
            // 1.21.1 ShaderInstance(ResourceProvider, ResourceLocation, VertexFormat) 重载：
            // json 按传入 id 的 namespace 在 shaders/core/ 下查找，
            // 而 vsh/fsh 程序固定从 minecraft namespace 读取（withDefaultNamespace）。
            // 因此 id 必须用 minecraft namespace、文件全部放在 assets/minecraft/shaders/core/ 下，
            // 保证 json 与 vsh/fsh 同域；id 的 namespace 仅影响 debug 名称。
            new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.withDefaultNamespace("destiny_mesh"),
                DefaultVertexFormat.NEW_ENTITY),
            shader -> {
                meshShader = shader;
                Destiny2Mod.LOGGER.info("[W-mesh] destiny_mesh 着色器编译成功并已生效");
            });
        Destiny2Mod.LOGGER.info("[W-mesh] destiny_mesh 着色器已加入注册列表（编译在资源重载时进行）");
    }

    /**
     * PBR 着色器实例；未注册成功（如着色器编译失败）时返回 null，调用方应回退到原版着色器。
     */
    @Nullable
    public static ShaderInstance getMeshShader() {
        return meshShader;
    }

    /** A native-dye manifest proves RG normal + B AO. Unlabelled older RGB maps retain XYZ. */
    public static boolean isLabPbrNormal(ResourceLocation normal) {
        return com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.isLabPbrNormal(normal);
    }
}
