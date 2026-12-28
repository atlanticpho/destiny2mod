package com.atlanticpho.destiny2mod.client.compat;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.SourceAtlasTexture;
import com.atlanticpho.destiny2mod.client.render.PreparedDynamicTexture;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.GL11;

/** Optional Iris integration for our synthesized colors, without taking ownership of their N/S channels. */
public final class IrisDynamicPbrBridge {
    private interface ColorSource {
        AbstractTexture normal();
        AbstractTexture specular();
        boolean closed();
    }
    private static boolean attempted;
    private static Access access;
    private static long companionRevision;
    private static final Field TEXTURE_ID=textureIdField();
    private record Access(Object manager,Method invalidate,Method notifyChanged,Method normalTexture,Method specularTexture){}
    private IrisDynamicPbrBridge(){}

    /** Companions are already uploaded and stay owned by ClientSkinManager/TextureManager. */
    public static DynamicTexture createColor(NativeImage pixels,AbstractTexture normal,AbstractTexture specular){
        RenderSystem.assertOnRenderThreadOrInit();
        if(normal==null||specular==null)throw new IllegalArgumentException("Dynamic PBR color requires both uploaded companions");
        access();return new ColorTexture(pixels,normal,specular);
    }
    /** Factory source color is already needed by the live producer. Copy its
     * uploaded bytes rather than decoding and uploading that PNG a second time. */
    public static SourceAtlasTexture copyColor(AbstractTexture source,AbstractTexture normal,AbstractTexture specular)throws java.io.IOException{
        RenderSystem.assertOnRenderThreadOrInit();
        if(normal==null||specular==null)throw new IllegalArgumentException("Copied PBR color requires both uploaded companions");
        access();return new CopiedColorTexture(source,normal,specular);
    }
    /** Loader identity/registration belongs to the shader resource stage, not
     * the first weapon that happens to need a synthesized atlas. */
    public static void prepareLoader(){RenderSystem.assertOnRenderThreadOrInit();access();}
    public static boolean isAvailable(){return access()!=null;}
    public static boolean isManaged(AbstractTexture texture){return texture instanceof ColorSource;}
    /** Invalidates a frame-local consumer decision without retaining holders across reloads. */
    public static long companionRevision(){return companionRevision;}
    public record Companions(AbstractTexture normal,AbstractTexture specular){}
    /** Borrow already resident inputs for a private writable copy. This method
     * never asks Iris to load a holder or reads image pixels back to the CPU. */
    public static Companions existingCompanions(AbstractTexture color){
        RenderSystem.assertOnRenderThreadOrInit();
        if(color instanceof ColorSource managed&&!managed.closed())return new Companions(managed.normal(),managed.specular());
        if(access==null)return null;
        try{
            var holder=((IrisFactoryPbrImages.ResidentPbrLookup)access.manager()).destiny2mod$existingHolder(existingId(color));
            return holder==null?null:new Companions((AbstractTexture)access.normalTexture().invoke(holder),(AbstractTexture)access.specularTexture().invoke(holder));
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Could not borrow resident PBR inputs",failure);}
    }

    /** Inspect only Iris's existing holder. This never loads a holder, allocates a
     * texture ID, binds a texture, or accepts Iris's default/normal-only holder. */
    public static boolean hasExistingCompanions(AbstractTexture texture){
        RenderSystem.assertOnRenderThreadOrInit();
        if(!(texture instanceof ColorSource color)||color.closed()||access==null)return false;
        int colorId=existingId(texture),normalId=existingId(color.normal()),specularId=existingId(color.specular());
        if(colorId<=0||normalId<=0||specularId<=0)return false;
        try{
            Object holder=((IrisFactoryPbrImages.ResidentPbrLookup)access.manager()).destiny2mod$existingHolder(colorId);
            if(holder==null)return false;
            Object normal=access.normalTexture().invoke(holder),specular=access.specularTexture().invoke(holder);
            // These exact borrowed views prove which uploaded companions Iris
            // selected. A default specular can also have a positive live ID.
            if(!(normal instanceof BorrowedTexture n)||n.owner!=color||n.target!=color.normal()
                    ||!(specular instanceof BorrowedTexture s)||s.owner!=color||s.target!=color.specular())return false;
            return GL11.glIsTexture(colorId)&&GL11.glIsTexture(normalId)&&GL11.glIsTexture(specularId);
        }catch(ReflectiveOperationException|LinkageError unavailable){return false;}
    }

    private static Field textureIdField(){
        try{
            // AbstractTexture.getId() lazily creates an ID after release. The
            // current MC 1.21.1 protected field is read instead; fail closed if
            // another runtime does not expose this non-allocating observation.
            Field field=AbstractTexture.class.getDeclaredField("id");
            return field.trySetAccessible()?field:null;
        }catch(ReflectiveOperationException|RuntimeException unavailable){return null;}
    }
    private static int existingId(AbstractTexture texture){
        if(texture==null||TEXTURE_ID==null)return -1;
        try{return TEXTURE_ID.getInt(texture);}catch(IllegalAccessException unavailable){return -1;}
    }

    /** Iris can cache its default holder during a DynamicTexture constructor; only invalidate this color. */
    public static void published(AbstractTexture texture){
        RenderSystem.assertOnRenderThreadOrInit();
        if(!(texture instanceof ColorSource color)||color.closed())return;
        companionRevision++;
        var api=access();if(api==null)return;
        try{api.invalidate().invoke(api.manager(),texture.getId());api.notifyChanged().invoke(null);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Could not publish Iris dynamic PBR companions",error);}
    }

    private static synchronized Access access(){
        if(attempted)return access;attempted=true;
        try{
            // Public Iris 1.8 loader API. No Iris class appears in our signatures or class hierarchy.
            Class<?> registryType=Class.forName("net.irisshaders.iris.pbr.loader.PBRTextureLoaderRegistry");
            Class<?> loaderType=Class.forName("net.irisshaders.iris.pbr.loader.PBRTextureLoader");
            Class<?> consumerType=Class.forName("net.irisshaders.iris.pbr.loader.PBRTextureLoader$PBRTextureConsumer");
            Class<?> managerType=Class.forName("net.irisshaders.iris.pbr.texture.PBRTextureManager");
            Class<?> holderType=Class.forName("net.irisshaders.iris.pbr.texture.PBRTextureHolder");
            Method normal=consumerType.getMethod("acceptNormalTexture",AbstractTexture.class);
            Method specular=consumerType.getMethod("acceptSpecularTexture",AbstractTexture.class);
            Object loader=Proxy.newProxyInstance(loaderType.getClassLoader(),new Class<?>[]{loaderType},(proxy,method,args)->{
                if(method.getDeclaringClass()==Object.class)return switch(method.getName()){
                    case "toString"->"Destiny dynamic PBR loader";
                    case "hashCode"->System.identityHashCode(proxy);
                    case "equals"->proxy==args[0];
                    default->throw new UnsupportedOperationException(method.getName());
                };
                if(!method.getName().equals("load"))throw new UnsupportedOperationException(method.getName());
                if(args[0] instanceof ColorSource color&&!color.closed()&&color.normal()!=null&&color.specular()!=null){
                    normal.invoke(args[2],new BorrowedTexture(color,color.normal()));
                    specular.invoke(args[2],new BorrowedTexture(color,color.specular()));
                }
                return null;
            });
            Object registry=registryType.getField("INSTANCE").get(null);
            registryType.getMethod("register",Class.class,loaderType).invoke(registry,ColorTexture.class,loader);
            registryType.getMethod("register",Class.class,loaderType).invoke(registry,CopiedColorTexture.class,loader);
            access=new Access(managerType.getField("INSTANCE").get(null),managerType.getMethod("onDeleteTexture",int.class),managerType.getMethod("notifyPBRTexturesChanged"),
                holderType.getMethod("normalTexture"),holderType.getMethod("specularTexture"));
        }catch(ClassNotFoundException absent){
            // Vanilla and other renderers keep the same dynamic material channels.
        }catch(ReflectiveOperationException|LinkageError incompatible){
            Destiny2Mod.LOGGER.warn("Iris dynamic PBR loader API unavailable",incompatible);
        }
        return access;
    }

    /** Register only our exact color classes, preserving other mods' loaders. */
    private static final class ColorTexture extends PreparedDynamicTexture implements ColorSource {
        private final AbstractTexture normal,specular;
        private boolean closed;
        private ColorTexture(NativeImage pixels,AbstractTexture normal,AbstractTexture specular){super(pixels);this.normal=normal;this.specular=specular;}
        public AbstractTexture normal(){return normal;}
        public AbstractTexture specular(){return specular;}
        public boolean closed(){return closed;}
        @Override public void close(){if(closed)return;closed=true;companionRevision++;super.close();}
    }

    private static final class CopiedColorTexture extends SourceAtlasTexture implements ColorSource {
        private final AbstractTexture normal,specular;
        private boolean closed;
        private CopiedColorTexture(AbstractTexture source,AbstractTexture normal,AbstractTexture specular)throws java.io.IOException{super(source);this.normal=normal;this.specular=specular;}
        public AbstractTexture normal(){return normal;}
        public AbstractTexture specular(){return specular;}
        public boolean closed(){return closed;}
        @Override public void close(){if(closed)return;closed=true;companionRevision++;super.close();}
    }

    /** Iris closes and releaseId()s holder channels on reload/delete; these views never own a GL id. */
    private static final class BorrowedTexture extends AbstractTexture {
        private final ColorSource owner;
        private final AbstractTexture target;
        private BorrowedTexture(ColorSource owner,AbstractTexture target){this.owner=owner;this.target=target;}
        @Override public int getId(){return owner.closed()?0:target.getId();}
        @Override public void load(ResourceManager ignored){}
        @Override public void close(){}
        @Override public void releaseId(){}
    }
}
