package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.compat.IrisDynamicPbrBridge;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.client.skin.NativeDynamicDyePbr;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.ref.ReferenceQueue;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;

/** Original special-opaque producer into the atlas consumed by the existing
 * weapon VBO. No scene draw, readback, CPU image rebuild or late GGX overlay.
 * Only UV-separable source programs 31..34 and thermal body 87 are admitted; view-dependent 35 is
 * deliberately retained on its static primary chart. */
public final class SourceOpaquePbrAtlas {
    private static final float[] ZERO={0,0,0,0},NEUTRAL_NORMAL={.5f,.5f,1,1},NEUTRAL_SPECULAR={0,10/255f,0,1};
    private static final int[] COLOR_OUTPUTS={GL30.GL_COLOR_ATTACHMENT0,GL30.GL_COLOR_ATTACHMENT1,GL30.GL_COLOR_ATTACHMENT2};
    private static final int[] ATTRIBUTE_SIZES={3,2,3,4},ATTRIBUTE_OFFSETS={0,3,5,8};
    private static final int[] UNITS=java.util.stream.IntStream.range(0,12).toArray();
    private static final Map<ItemStack,Entry> ENTRIES=new WeakHashMap<>();
    private static final Set<Entry> OWNED=new HashSet<>();
    private static final Map<OwnerKey,Entry> BY_OWNER=new HashMap<>();
    private static final ReferenceQueue<Object> RELEASED_VIEWS=new ReferenceQueue<>();
    private static final class ViewOwner extends WeakReference<Object> {
        final Entry entry;
        ViewOwner(Object owner,Entry entry){super(owner,RELEASED_VIEWS);this.entry=entry;}
    }
    private static Set<String> retainedIds;
    private static long atlasGeneration=Long.MIN_VALUE;
    private record OwnerKey(Object item,ResourceLocation gunId,String instanceId,ResourceLocation source,ResourceLocation geometry,ItemDisplayContext context,long generation){}
    private static Uniforms uniforms;
    // Linked layout of destiny2_lens_core.glsl. No string lookups during draw.
    private static final class Uniforms {
        final int program;
        final int[] cb = new int[77], flowWrap = new int[3], flowLod = new int[3],
                patternSample = new int[7], patternLod = new int[7];
        final int uvTransform;
        final int defaultTangent;
        final int programMode;
        final int sourceGain;
        final int sourceGbufferAudit;
        final int sourceTangentStream;
        final int invertV;
        final int vertexColors;
        final int hasTangents;
        final int originalCcw;
        final int originalPose;
        final int originalProjection;
        final int originalViewport;
        final int originalNormal;
        final int srgb;
        final int flowSrgb;
        final int flowBorder;
        final int maskLod;
        final int auxLod;

        Uniforms(int linked) {
            program=linked;
            uvTransform = GL20.glGetUniformLocation(linked,"UvTransform");
            defaultTangent = GL20.glGetUniformLocation(linked,"DefaultTangent");
            programMode = GL20.glGetUniformLocation(linked,"ProgramMode");
            sourceGain = GL20.glGetUniformLocation(linked,"SourceGain");
            sourceGbufferAudit = GL20.glGetUniformLocation(linked,"SourceGbufferAudit");
            sourceTangentStream = GL20.glGetUniformLocation(linked,"SourceTangentStream");
            invertV = GL20.glGetUniformLocation(linked,"InvertV");
            vertexColors = GL20.glGetUniformLocation(linked,"VertexColors");
            hasTangents = GL20.glGetUniformLocation(linked,"HasTangents");
            originalCcw = GL20.glGetUniformLocation(linked,"OriginalCcw");
            originalPose = GL20.glGetUniformLocation(linked,"OriginalPose");
            originalProjection = GL20.glGetUniformLocation(linked,"OriginalProjection");
            originalViewport = GL20.glGetUniformLocation(linked,"OriginalViewport");
            originalNormal = GL20.glGetUniformLocation(linked,"OriginalNormal");
            srgb = GL20.glGetUniformLocation(linked,"Srgb");
            flowSrgb = GL20.glGetUniformLocation(linked,"FlowSrgb");
            flowBorder = GL20.glGetUniformLocation(linked,"FlowBorder");
            maskLod = GL20.glGetUniformLocation(linked,"MaskLod");
            auxLod = GL20.glGetUniformLocation(linked,"AuxLod");
            for(int i=0;i<cb.length;i++)cb[i]=GL20.glGetUniformLocation(linked,"Cb"+i);
            for(int i=0;i<flowWrap.length;i++){
                flowWrap[i]=GL20.glGetUniformLocation(linked,"FlowWrap"+(i+1));
                flowLod[i]=GL20.glGetUniformLocation(linked,"FlowLod"+(i+1));
            }
            for(int i=0;i<patternLod.length;i++){
                patternSample[i]=GL20.glGetUniformLocation(linked,"PatternSample"+i);
                patternLod[i]=GL20.glGetUniformLocation(linked,"PatternLod"+i);
            }
        }
    }
    private static Object level;
    private static final class Mesh {
        int vao,vbo,ebo,count,vertexFloats=-1,indexElements=-1;float[] vertices,data;int[] indices;boolean dynamic;
        void close(){if(vao!=0)GL30.glDeleteVertexArrays(vao);if(vbo!=0)GL15.glDeleteBuffers(vbo);if(ebo!=0)GL15.glDeleteBuffers(ebo);}
    }
    private record DrawKey(String chart,String bone) {}
    private static final class Entry {
        WeakReference<ItemStack> owner;ResourceLocation source,gunId;Object item;String instanceId;
        ItemDisplayContext context;ResourceLocation geometry;OwnerKey key;ViewOwner viewer;
        ClientSkinManager.MaterialSet material;int[] ids;int fbo,width,height;
        Map<String,int[]> rects;
        final int[] input=new int[12];
        final float[] matrix4=new float[16],matrix3=new float[9],rectangle=new float[4];
        final Map<String,Mesh> meshes=new HashMap<>();
        final Map<DrawKey,Long> frames=new HashMap<>();
        final Map<String,Long> clearedFrames=new HashMap<>();
        void close(){if(fbo!=0){GL30.glDeleteFramebuffers(fbo);fbo=0;}meshes.values().forEach(Mesh::close);meshes.clear();ClientSkinManager.discard(material);}
        boolean sameOwner(ItemStack stack){
            if(instanceId.isEmpty())return owner.get()==stack;
            var gun=IGun.getIGunOrNull(stack);
            return item==stack.getItem()&&gun!=null&&gunId.equals(gun.getGunId(stack))&&instanceId.equals(ShotContext.weaponId(stack));
        }
    }
    private SourceOpaquePbrAtlas(){}
    static boolean supports(NativeLensRenderer.Layer layer){
        return layer.source_opaque&&"d2_lens_gear_pattern_v1".equals(layer.program)
            &&(layer.gear_variant>=31&&layer.gear_variant<=34&&layer.bones.length==1||layer.gear_variant==87&&layer.bones.length>0);
    }
    static boolean hasThermal(NativeLensRenderer.Profile profile){return profile!=null&&profile.thermal;}
    private static String key(NativeLensRenderer.Layer layer){return layer.gear_variant==87?layer.material+"/"+String.join(",",layer.bones):layer.material;}
    static boolean selected(ItemStack stack){var e=ENTRIES.get(stack);return e!=null&&level==Minecraft.getInstance().level&&atlasGeneration==ClientSkinManager.generation()&&ClientSkinManager.forColor(e.material.color())==e.material&&PreparedTextureUploads.ready(e);}
    private static OwnerKey ownerKey(ItemStack stack,ResourceLocation source,ResourceLocation geometry,ItemDisplayContext context){
        var gun=IGun.getIGunOrNull(stack);String uuid=ShotContext.weaponId(stack);
        return uuid.isEmpty()?null:new OwnerKey(stack.getItem(),gun.getGunId(stack),uuid,source,geometry,context,ClientSkinManager.generation());
    }
    private static Entry find(ItemStack stack,ResourceLocation source,ResourceLocation geometry,ItemDisplayContext context){
        if(level!=Minecraft.getInstance().level||atlasGeneration!=ClientSkinManager.generation())return null;
        var key=ownerKey(stack,source,geometry,context);var entry=key==null?ENTRIES.get(stack):BY_OWNER.get(key);
        if(matches(entry,stack,source,geometry,context))return entry;
        // The weak stack alias retains one most-recent view. Anonymous views
        // still belong to that exact stack, so recover its other live contexts.
        if(key==null)for(var old:OWNED)if(old.instanceId.isEmpty()&&matches(old,stack,source,geometry,context))return old;
        return null;
    }
    private static boolean matches(Entry entry,ItemStack stack,ResourceLocation source,ResourceLocation geometry,ItemDisplayContext context){
        return entry!=null&&entry.sameOwner(stack)&&entry.source.equals(source)&&Objects.equals(entry.geometry,geometry)&&entry.context==context
            &&OWNED.contains(entry)&&ClientSkinManager.forColor(entry.material.color())==entry.material;
    }
    private static boolean thirdPerson(ItemDisplayContext context){
        return context==ItemDisplayContext.THIRD_PERSON_LEFT_HAND||context==ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }
    private static boolean localLease(ItemDisplayContext context,String uuid,Object viewer){
        return !uuid.isEmpty()&&(context.firstPerson()||thirdPerson(context)&&viewer==Minecraft.getInstance().player);
    }
    private static boolean weakView(ItemDisplayContext context,String uuid){return !context.firstPerson()||uuid.isEmpty();}
    private static Object actualViewOwner(ItemStack stack,ItemDisplayContext context){
        var held=thirdPerson(context)?HeldWeaponRenderContext.current():null;
        return held==null?stack:held.owner();
    }
    private static void attachView(Entry entry,Object actualOwner){
        if(!weakView(entry.context,entry.instanceId)){entry.viewer=null;return;}
        if(entry.viewer==null||entry.viewer.get()!=actualOwner)entry.viewer=new ViewOwner(actualOwner,entry);
    }
    private static void attach(Entry entry,ItemStack stack,Object actualOwner){
        if(entry.owner==null||entry.owner.get()!=stack)entry.owner=new WeakReference<>(stack);
        if(ENTRIES.get(stack)!=entry)ENTRIES.put(stack,entry);
        attachView(entry,actualOwner);
    }
    private static void attach(Entry entry,ItemStack stack){attach(entry,stack,actualViewOwner(stack,entry.context));}
    /** Only current weak display tokens retire world/preview instances. An old
     * replaced reference cannot delete the current viewer's atlas. */
    public static void collectReleasedViews(){
        RenderSystem.assertOnRenderThreadOrInit();
        for(ViewOwner view;(view=(ViewOwner)RELEASED_VIEWS.poll())!=null;)
            if(view.entry.viewer==view)retire(view.entry);
    }
    /** Draw compatibility entry: only an already committed instance may be
     * selected. Preparation is owned by the inventory/display demand pipeline. */
    static ResourceLocation select(ItemStack stack,ResourceLocation original,ResourceLocation source,ResourceLocation geometry,
                                   NativeLensRenderer.Profile profile,ItemDisplayContext context){
        if(!eligible(original,source,profile))return source;
        var entry=find(stack,source,geometry,context);if(entry==null||!PreparedTextureUploads.ready(entry))return source;
        attach(entry,stack);return entry.material.color();
    }
    private static boolean eligible(ResourceLocation original,ResourceLocation source,NativeLensRenderer.Profile profile){
        return MeshShaders.isIrisShaderPackInUse()&&!NativeLensRenderer.isMaterialPreview()&&!com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active()
            &&profile!=null&&source!=null&&original!=null&&(!source.equals(original)||hasThermal(profile)||SourceOpaqueFallback.mergedIntoMain(original))
            &&profile.hasAtlas;
    }
    private static void synchronizeWorld(){
        var current=Minecraft.getInstance().level;long generation=ClientSkinManager.generation();
        if(level!=current||atlasGeneration!=generation){clear();level=current;atlasGeneration=generation;}
    }
    /** A real server ownership snapshot, not selection visibility or a UI
     * storage copy. Until the first snapshot this method is simply not called. */
    public static void retainOwned(Set<String> uuids){
        RenderSystem.assertOnRenderThreadOrInit();synchronizeWorld();collectReleasedViews();retainedIds=Set.copyOf(uuids);
        for(var entry:new ArrayList<>(OWNED))
            if(localLease(entry.context,entry.instanceId,entry.viewer==null?null:entry.viewer.get())&&!retainedIds.contains(entry.instanceId))retire(entry);
    }
    public static void retireSource(ResourceLocation color){
        for(var entry:new ArrayList<>(OWNED))if(entry.source.equals(color))retire(entry);
    }
    private static void retire(Entry entry){
        if(!OWNED.remove(entry))return;
        if(entry.key!=null)BY_OWNER.remove(entry.key,entry);
        ENTRIES.values().removeIf(value->value==entry);entry.close();
    }
    static boolean canPrepare(SourceOpaqueFallback.Identity identity){
        if(!identity.atlasRequested()||!eligible(identity.original(),identity.source(),identity.profile()))return false;
        var definition=identity.definition();
        if((definition==null||!definition.metadataPresent())&&!hasThermal(identity.profile()))return false;
        for(var layer:identity.profile().layers)if(supports(layer)&&layer.gear_variant!=87&&(definition==null||!definition.charts().containsKey(key(layer))))return false;
        return true;
    }
    /** Pure readiness of this exact owner/material/view. A cache of completed
     * requests must not outlive the instance retired by a real material change. */
    public static boolean ready(ItemStack stack,SourceOpaqueFallback.Identity identity){
        if(!canPrepare(identity))return true;
        var entry=find(stack,identity.source(),identity.geometry(),identity.context());return entry!=null&&PreparedTextureUploads.ready(entry);
    }
    /** Starts only private source-channel CPU preparation. The caller prepares
     * and registers the actual factory C before commit; no duplicate C batch. */
    public static Preparation prepare(ItemStack stack,SourceOpaqueFallback.Identity identity)throws IOException{
        if(!canPrepare(identity))return null;
        RenderSystem.assertOnRenderThreadOrInit();synchronizeWorld();collectReleasedViews();
        var existing=find(stack,identity.source(),identity.geometry(),identity.context());
        if(existing!=null)return new Preparation(stack,identity,existing,Map.of());
        var rects=new LinkedHashMap<String,int[]>();var definition=identity.definition();
        if(definition!=null)definition.charts().forEach((name,chart)->rects.put(name,chart.rect()));
        if((definition==null||!definition.metadataPresent())&&!hasThermal(identity.profile()))return null;
        for(var layer:identity.profile().layers)if(supports(layer)){
            if(layer.gear_variant==87)rects.put(key(layer),layer.atlas_rect);
            if(!rects.containsKey(key(layer)))return null;
        }
        return new Preparation(stack,identity,null,rects);
    }
    /** Exact producer inputs; this is deliberately separate from the late Lens
     * pass, whose normal and anisotropic readers have different contracts. */
    private static void producerInputs(NativeLensRenderer.Layer layer,java.util.function.BiConsumer<Integer,NativeLensRenderer.Texture> read){
        read.accept(0,layer.mask);
        if(layer.flow_textures!=null)for(int i=0;i<3;i++)read.accept(i+1,layer.flow_textures[i]);
        // Branch 31 writes source mask colour and neutral PBR; normal/gstack
        // declarations do not contribute to any of its three MRT outputs.
        if(layer.gear_variant!=31&&layer.normal!=null)read.accept(7,layer.normal);
        if(layer.gear_variant!=31&&layer.gstack!=null)read.accept(8,layer.gstack);
        if(layer.pattern_aux!=null)read.accept(9,layer.pattern_aux);
        if(layer.gear_variant==87)for(int i=0;i<layer.pattern_textures.length;i++)read.accept(i,layer.pattern_textures[i]);
    }
    // The same generated texture IDs are registered by the material before
    // this atlas is committed. Updating an atlas never constructs sampler keys.
    static void compileInputs(NativeLensRenderer.Layer layer){
        layer.atlasChart=key(layer);
        layer.atlasSources=new ResourceLocation[12];
        producerInputs(layer,(slot,texture)->{
            var sampler=NativeMipTexture.sampled(texture);
            layer.atlasSources[slot]=sampler==null?NativeLensTextureReads.texture(texture):NativeMipTexture.location(sampler);
        });
    }
    static void producerDirectReads(SourceOpaqueFallback.Identity identity,java.util.function.Consumer<ResourceLocation> read){
        java.util.function.BiConsumer<Integer,NativeLensRenderer.Texture> collect=(slot,texture)->{
            if(NativeLensTextureReads.directSample(texture))read.accept(NativeLensTextureReads.texture(texture));
        };
        for(var layer:identity.profile().layers)if(supports(layer))producerInputs(layer,collect);
    }
    static void producerMipReads(SourceOpaqueFallback.Identity identity,java.util.function.Consumer<NativeMipTexture.Sampler> read){
        java.util.function.BiConsumer<Integer,NativeLensRenderer.Texture> collect=(slot,texture)->{
            var sampler=NativeMipTexture.sampled(texture);if(sampler!=null)read.accept(sampler);
        };
        for(var layer:identity.profile().layers)if(supports(layer))producerInputs(layer,collect);
    }
    public static final class Preparation implements AutoCloseable {
        private final ItemStack stack;
        private final SourceOpaqueFallback.Identity identity;
        private final Object world;
        private final long generation;
        private final OwnerKey ownerKey;
        private WeakReference<Object> displayOwner;
        private final Map<String,int[]> rects;
        private final ClientSkinManager.MaterialSet sourceMaterial;
        private final PreparedImage normalImage,specularImage;
        private final boolean residentCompanions;
        private Entry committed;
        private List<com.atlanticpho.destiny2mod.client.bedrock.BedrockModel.SourceGeometry> geometry=List.of();
        private boolean closed;
        private Preparation(ItemStack stack,SourceOpaqueFallback.Identity identity,Entry existing,Map<String,int[]> rects)throws IOException{
            this.stack=stack;this.identity=identity;world=Minecraft.getInstance().level;generation=ClientSkinManager.generation();this.rects=rects;committed=existing;
            ownerKey=ownerKey(stack,identity.source(),identity.geometry(),identity.context());
            displayOwner=new WeakReference<>(actualViewOwner(stack,identity.context()));
            sourceMaterial=ClientSkinManager.forColor(identity.source());
            residentCompanions=sourceMaterial!=null||com.atlanticpho.destiny2mod.client.compat.IrisFactoryPbrImages.hasPbrResources();
            PreparedImage normal=null,specular=null;
            try{
                if(existing==null&&!residentCompanions){
                    normal=preparePixels(GunSurfaceProfiles.siblingTexture(identity.source(),"_n"));
                    specular=preparePixels(GunSurfaceProfiles.siblingTexture(identity.source(),"_s"));
                }
            }catch(IOException|RuntimeException|Error failure){if(normal!=null)normal.close();if(specular!=null)specular.close();throw failure;}
            normalImage=normal;specularImage=specular;
        }
        /** Capture the actual entity/ground-stack lifetime, never a copied
         * preparation snapshot. Normal identified FP uses only its UUID lease. */
        public void displayOwner(Object actualOwner){
            if(closed)throw new IllegalStateException("Source atlas preparation is closed");
            displayOwner=new WeakReference<>(actualOwner);
        }
        /** Borrow actual immutable base arrays from the already prepared model;
         * allocation/upload happens only when commit owns a render-resource turn. */
        public void geometry(Collection<com.atlanticpho.destiny2mod.client.bedrock.BedrockModel.SourceGeometry> source){
            if(closed)throw new IllegalStateException("Source atlas preparation is closed");
            geometry=source.stream().filter(row->identity.profile().atlasBones.contains(row.bone())).toList();
        }
        public boolean ready(){return !closed&&(committed!=null||WeaponBodyMips.fullResolution(identity.source())
            &&WeaponBodyMips.fullResolution(GunSurfaceProfiles.siblingTexture(identity.source(),"_n"))
            &&WeaponBodyMips.fullResolution(GunSurfaceProfiles.siblingTexture(identity.source(),"_s"))
            &&(residentCompanions||normalImage.ready()&&specularImage.ready()));}
        /** The render-resource stage calls this only after readiness and after
         * the root pipeline has uploaded the exact factory C. */
        public ResourceLocation commit()throws IOException{
            RenderSystem.assertOnRenderThreadOrInit();
            if(closed)throw new IllegalStateException("Source atlas preparation is closed");
            if(!ready())throw new IllegalStateException("Source atlas preparation is not ready");
            if(world!=Minecraft.getInstance().level||generation!=ClientSkinManager.generation())throw new IllegalStateException("Source atlas preparation generation changed");
            if(!Objects.equals(ownerKey,ownerKey(stack,identity.source(),identity.geometry(),identity.context())))throw new IllegalStateException("Source atlas weapon identity changed");
            String uuid=ShotContext.weaponId(stack);Object viewer=displayOwner.get();
            if(weakView(identity.context(),uuid)&&viewer==null)throw new IllegalStateException("Source atlas display owner retired");
            var existing=find(stack,identity.source(),identity.geometry(),identity.context());
            if(existing!=null){
                committed=existing;attach(existing,stack,viewer);
                var batch=PreparedTextureUploads.current();if(batch!=null)batch.texture(existing,()->retire(existing));
                return existing.material.color();
            }
            // An existing entry supplied neither charts nor companion pixels.
            // If it retired, the instance must prepare its own inputs.
            if(committed!=null)return null;
            var entry=create(this);entry.context=identity.context();entry.geometry=identity.geometry();entry.key=ownerKey(stack,identity.source(),identity.geometry(),identity.context());
            attachView(entry,viewer);
            OWNED.add(entry);if(entry.key!=null)BY_OWNER.put(entry.key,entry);ENTRIES.put(stack,entry);committed=entry;
            var batch=PreparedTextureUploads.current();
            if(batch==null)retireSuperseded(entry);
            else{
                // Publication reserves identity/storage. The old usable atlas
                // retires only after every new channel/copy has completed.
                batch.after(()->retireSuperseded(entry));batch.texture(entry,()->retire(entry));
            }
            return entry.material.color();
        }
        @Override public void close(){
            if(closed)return;closed=true;
            if(normalImage!=null)normalImage.close();if(specularImage!=null)specularImage.close();
        }
    }
    private static void retireSuperseded(Entry entry){
        var stack=entry.owner.get();
        for(var old:new ArrayList<>(OWNED))
            if(old!=entry&&old.context==entry.context
                &&(entry.instanceId.isEmpty()?stack!=null&&old.instanceId.isEmpty()&&old.owner.get()==stack:
                    old.item==entry.item&&old.gunId.equals(entry.gunId)&&old.instanceId.equals(entry.instanceId))
                &&(!old.source.equals(entry.source)||!Objects.equals(old.geometry,entry.geometry)))retire(old);
    }
    private static final class PreparedImage implements AutoCloseable {
        private final java.util.concurrent.CompletableFuture<NativeImage> image;
        private boolean claimed;
        private PreparedImage(java.util.concurrent.CompletableFuture<NativeImage> image){this.image=image;}
        boolean ready(){return image.isDone();}
        NativeImage take()throws IOException{
            synchronized(this){if(claimed)throw new IllegalStateException("Source channel already transferred");if(!ready())throw new IllegalStateException("Source channel is not ready");claimed=true;}
            try{return image.join();}
            catch(java.util.concurrent.CompletionException failure){if(failure.getCause() instanceof IOException io)throw io;throw failure;}
        }
        @Override public void close(){
            synchronized(this){if(claimed)return;claimed=true;}
            image.thenAccept(NativeImage::close);
        }
    }
    private static PreparedImage preparePixels(ResourceLocation id)throws IOException{
        var mc=Minecraft.getInstance();var texture=mc.getTextureManager().getTexture(id,null);
        NativeImage source=texture instanceof DynamicTexture dynamic?dynamic.getPixels():null;
        if(source!=null)return copyPixels(source);
        var resource=DyeBlockPixels.resource(mc.getResourceManager(),id).orElseThrow(()->new IOException("Missing source atlas "+id));
        return new PreparedImage(java.util.concurrent.CompletableFuture.supplyAsync(()->{
            try{return decodePixels(resource);}
            catch(IOException failure){throw new java.util.concurrent.CompletionException(failure);}
        },net.minecraft.Util.backgroundExecutor()));
    }
    private static NativeImage decodePixels(net.minecraft.server.packs.resources.Resource resource)throws IOException{
        NativeImage image=null;
        try{image=DyeBlockPixels.read(resource);}
        catch(IOException|RuntimeException|Error failure){if(image!=null)image.close();throw failure;}
        return image;
    }
    private static PreparedImage copyPixels(NativeImage source){
        var copy=new NativeImage(source.getWidth(),source.getHeight(),false);
        try{copy.copyFrom(source);return new PreparedImage(java.util.concurrent.CompletableFuture.completedFuture(copy));}
        catch(RuntimeException|Error failure){copy.close();throw failure;}
    }
    /** Retained for the original CPU ownership fixture; production atlas
     * preparation receives the factory image through the root material owner. */
    static PreparedTextureImages.Scope prepareFactoryColor(net.minecraft.client.renderer.texture.TextureManager textures,
            net.minecraft.server.packs.resources.ResourceManager resources,ResourceLocation source,java.util.concurrent.Executor executor){
        return textures.getTexture(source,null)==null?PreparedTextureImages.prepare(resources,executor,source):null;
    }
    private static Entry create(Preparation prepared)throws IOException{
        var identity=prepared.identity;var stack=prepared.stack;var tm=Minecraft.getInstance().getTextureManager();
        var e=new Entry();e.owner=new WeakReference<>(stack);e.source=identity.source();e.instanceId=ShotContext.weaponId(stack);e.item=stack.getItem();e.gunId=IGun.getIGunOrNull(stack).getGunId(stack);
        e.rects=prepared.rects;
        var uploaded=new LinkedHashMap<ResourceLocation,AbstractTexture>();
        var key=new ClientSkinManager.Key(new ClientSkinManager.Request(identity.source(),identity.geometry(),"@source_opaque/"+UUID.randomUUID()),"original-uv-mrt-v1",ClientSkinManager.CACHE_VERSION);
        var color=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"source_opaque/"+key.digest());var normal=color.withSuffix("_n");var specular=color.withSuffix("_s");
        // This lookup cannot trigger decode, registration or lazy GL allocation.
        var factory=tm.getTexture(identity.source(),null);
        if(factory==null)throw new IllegalStateException("Source color must be resident before source atlas commit "+identity.source());
        try{
            int bound=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            try{
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,factory.getId());
                e.width=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH);
                e.height=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT);
            }finally{GL11.glBindTexture(GL11.GL_TEXTURE_2D,bound);}
            AbstractTexture n,spec;
            if(prepared.residentCompanions){
                var inputs=IrisDynamicPbrBridge.existingCompanions(factory);
                if(inputs==null)throw new IllegalStateException("Source PBR inputs must be resident before private atlas commit "+identity.source());
                var copy=new SourceAtlasTexture(inputs.normal(),e.width,e.height);n=copy;uploaded.put(normal,n);
                var specCopy=new SourceAtlasTexture(inputs.specular(),e.width,e.height);spec=specCopy;uploaded.put(specular,spec);
            }else{
                var normalPixels=prepared.normalImage.take();
                try{n=new PreparedDynamicTexture(normalPixels);}catch(RuntimeException|Error failure){normalPixels.close();throw failure;}uploaded.put(normal,n);
                var specularPixels=prepared.specularImage.take();
                try{spec=new PreparedDynamicTexture(specularPixels);}catch(RuntimeException|Error failure){specularPixels.close();throw failure;}uploaded.put(specular,spec);
            }
            var copy=IrisDynamicPbrBridge.copyColor(factory,n,spec);AbstractTexture c=copy;e.width=copy.width();e.height=copy.height();
            uploaded.put(color,c);uploaded.forEach(tm::register);
            Runnable published=()->{
                uploaded.values().forEach(t->t.setFilter(true,false));IrisDynamicPbrBridge.published(c);
                com.atlanticpho.destiny2mod.client.compat.IrisFactoryPbrImages.prepareResident(tm,color);
            };
            var transfers=PreparedTextureUploads.current();if(transfers==null)published.run();else transfers.after(published);
            e.ids=new int[]{c.getId(),n.getId(),spec.getId()};
            try(var state=new NativeDynamicDyePbr.State(UNITS)){
                e.fbo=GL30.glGenFramebuffers();GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,e.fbo);
                for(int i=0;i<3;i++)GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0+i,GL11.GL_TEXTURE_2D,e.ids[i],0);
                GL20.glDrawBuffers(COLOR_OUTPUTS);
                if(GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER)!=GL30.GL_FRAMEBUFFER_COMPLETE)throw new IOException("Source opaque MRT incomplete");
                for(var row:prepared.geometry)for(var layer:identity.profile().byBone.getOrDefault(row.bone(),java.util.List.of()))if(supports(layer)){
                    var mesh=e.meshes.computeIfAbsent(row.bone(),name->new Mesh());
                    mesh.dynamic|=layer.vertex_deformation!=null||layer.gear_variant==87;
                    if(mesh.vertices==null){upload(mesh,row.vertices(),row.indices(),layer.tangents==null?null:layer.tangents.get(row.bone()),layer.tangent);}
                }
            }
            e.material=new ClientSkinManager.MaterialSet(key,color,normal,specular,
                GunSurfaceProfiles.siblingTexture(identity.source(),"_r"),GunSurfaceProfiles.siblingTexture(identity.source(),"_m"),GunSurfaceProfiles.siblingTexture(identity.source(),"_emission"),GunSurfaceProfiles.siblingTexture(identity.source(),"_i"),
                prepared.sourceMaterial==null?null:prepared.sourceMaterial.dynamicEmission(),prepared.sourceMaterial==null?null:prepared.sourceMaterial.dynamicMaterial(),true,uploaded.keySet());
            if(!ClientSkinManager.publish(e.material,prepared.generation)){uploaded.clear();throw new IOException("Source atlas generation changed");}
            return e;
        }catch(Exception|Error failure){
            if(e.fbo!=0)GL30.glDeleteFramebuffers(e.fbo);e.meshes.values().forEach(Mesh::close);
            uploaded.forEach((id,t)->{if(tm.getTexture(id,null)==t)tm.release(id);else t.close();});throw failure;
        }
    }
    static boolean update(ItemStack stack,String bone,NativeLensRenderer.Layer l,float[] vertices,int[] indices,float[][] tangents,
                          Matrix4f pose,Matrix3f normal,Matrix4f projection,double seconds,float aim,int rounds,
                          Map<String,float[]> objects){
        var e=ENTRIES.get(stack);if(e==null||!supports(l)||ClientSkinManager.forColor(e.material.color())!=e.material||!PreparedTextureUploads.ready(e))return false;
        String chart=l.atlasChart;long frame=ClientEvent.frameSeq();
        var drawKey=new DrawKey(chart,bone);
        if(frame>0&&e.frames.getOrDefault(drawKey,Long.MIN_VALUE)==frame)return true;
        boolean success=false;
        var input=e.input;
        var tm=Minecraft.getInstance().getTextureManager();
        int base=tm.getTexture(e.source,null).getId();
        for(int i=0;i<input.length;i++){
            var source=l.atlasSources[i];
            input[i]=source==null?base:tm.getTexture(source,null).getId();
        }
        var fields=constants(l,seconds,aim,rounds,objects);
        if(l.gear_variant==87){
            var skin=ClientSkinManager.forColor(e.source);
            var raw=skin==null?null:skin.dyeRawColor();
            if(raw!=null){
                input[4]=tm.getTexture(raw,null).getId();
                input[5]=tm.getTexture(skin.normal(),null).getId();
                input[6]=tm.getTexture(skin.specular(),null).getId();
                input[7]=tm.getTexture(skin.nativeMaterial(),null).getId();
                int[] r=l.atlas_rect;
                for(int i=0;i<4;i++)e.rectangle[i]=r[i];
                fields[12]=e.rectangle;
            }else fields[12]=ZERO;
        }
        try(var state=new NativeDynamicDyePbr.State(UNITS)){
            if(uniforms==null)throw new IllegalStateException("Source opaque program was not prepared by shader registration");
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,e.fbo);
            state.prepare(e.width,e.height);GL20.glUseProgram(uniforms.program);
            for(int i=0;i<12;i++){for(int out:e.ids)if(input[i]==out)throw new IOException("Source opaque attachment feedback");
                GL13.glActiveTexture(GL13.GL_TEXTURE0+i);GL11.glBindTexture(GL11.GL_TEXTURE_2D,input[i]);GL33.glBindSampler(i,0);}
            for(int i=0;i<Math.min(fields.length,uniforms.cb.length);i++)vec(uniforms.cb[i],fields[i]);
            vec(uniforms.uvTransform,l.uv_transform);vec(uniforms.defaultTangent,l.tangent);
            scalar(uniforms.programMode,7+l.gear_variant);scalar(uniforms.sourceGain,1);scalar(uniforms.sourceGbufferAudit,0);scalar(uniforms.sourceTangentStream,tangents!=null?1:0);
            scalar(uniforms.invertV,Destiny2Mod.INVERT_MESH_V?1:0);scalar(uniforms.vertexColors,l.source_vertex_colors?1:0);scalar(uniforms.hasTangents,tangents!=null?1:0);
            scalar(uniforms.originalCcw,GL11.glGetInteger(GL11.GL_FRONT_FACE)==GL11.GL_CCW?1:0);
            GL20.glUniformMatrix4fv(uniforms.originalPose,false,pose.get(e.matrix4));
            GL20.glUniformMatrix4fv(uniforms.originalProjection,false,projection.get(e.matrix4));
            GL20.glUniform2f(uniforms.originalViewport,state.viewportWidth(),state.viewportHeight());
            GL20.glUniformMatrix3fv(uniforms.originalNormal,false,normal.get(e.matrix3));
            GL20.glUniform2f(uniforms.srgb,l.mask_srgb?1:0,l.cube_srgb?1:0);
            flags(uniforms.flowSrgb,l.flow_srgb);flags(uniforms.flowBorder,l.flow_border);
            vec(uniforms.maskLod,l.mask_lod==null?ZERO:l.mask_lod);vec(uniforms.auxLod,l.aux_lod==null?ZERO:l.aux_lod);
            for(int i=0;i<3;i++){
                if(l.flow_wrap==null)GL20.glUniform2f(uniforms.flowWrap[i],0,0);
                else flags(uniforms.flowWrap[i],l.flow_wrap[i]);
                vec(uniforms.flowLod[i],l.flow_lod==null?ZERO:l.flow_lod[i]);
            }
            if(l.pattern_wrap!=null)flags(uniforms.flowWrap[0],l.pattern_wrap);
            if(l.gear_variant==87)for(int i=0;i<l.pattern_textures.length;i++){
                GL20.glUniform4f(uniforms.patternSample[i],l.pattern_wraps[i][0]?1:0,l.pattern_wraps[i][1]?1:0,l.pattern_srgb[i]?1:0,0);
                vec(uniforms.patternLod[i],l.pattern_lods[i]);
            }
            var mesh=e.meshes.computeIfAbsent(bone,key->new Mesh());
            if(mesh.dynamic||mesh.vertices!=vertices||mesh.indices!=indices){upload(mesh,vertices,indices,tangents,l.tangent);}
            GL30.glBindVertexArray(mesh.vao);
            var rect=e.rects.get(chart);GL11.glEnable(GL11.GL_SCISSOR_TEST);GL11.glScissor(rect[0],rect[1],rect[2],rect[3]);
            // Clear just this chart so a moving native discard leaves no stale pixels.
            if(e.clearedFrames.getOrDefault(chart,Long.MIN_VALUE)!=frame){
                GL30.glClearBufferfv(GL11.GL_COLOR,0,ZERO);
                GL30.glClearBufferfv(GL11.GL_COLOR,1,NEUTRAL_NORMAL);
                GL30.glClearBufferfv(GL11.GL_COLOR,2,NEUTRAL_SPECULAR);
                e.clearedFrames.put(chart,frame);
            }
            GL11.glDrawElements(GL11.GL_TRIANGLES,mesh.count,GL11.GL_UNSIGNED_INT,0L);
            e.frames.put(drawKey,frame);
            success=true;
        }catch(Exception error){Destiny2Mod.LOGGER.error("Source opaque PBR producer failed; retaining last valid atlas",error);}
        return success;
    }
    static float[][] constants(NativeLensRenderer.Layer l,double seconds,float aim,int rounds,Map<String,float[]> objects){
        // Static rows are immutable. Only interpolated rows are written here.
        var fields=l.cbuffer.clone();
        float at=Math.clamp(aim,0f,1f)*1000;int step=Math.min(999,(int)at);float f=at-step;
        for(var entry:l.dynamic_constants.entrySet()){
            var a=entry.getValue()[step];var b=entry.getValue()[step+1];
            var row=new float[4];
            for(int j=0;j<4;j++)row[j]=a[j]+(b[j]-a[j])*f;
            fields[Integer.parseInt(entry.getKey())]=row;
        }
        if(l.rounds_loaded_constants!=null)for(var entry:l.rounds_loaded_constants.entrySet())
            fields[Integer.parseInt(entry.getKey())]=entry.getValue()[Math.clamp(rounds,0,256)];
        if(l.object_constants!=null)for(var entry:l.object_constants.entrySet())
            fields[Integer.parseInt(entry.getKey())]=entry.getValue().evaluate(objects);
        if(l.time_constants!=null)for(var entry:l.time_constants.entrySet())
            fields[Integer.parseInt(entry.getKey())]=entry.getValue().evaluate(seconds,aim,objects);
        return fields;
    }
    private static void flags(int id,boolean[] values){
        if(id<0)return;
        if(values==null){GL20.glUniform3f(id,0,0,0);return;}
        float a=values[0]?1:0,b=values[1]?1:0;
        switch(values.length){
            case 2->GL20.glUniform2f(id,a,b);
            case 3->GL20.glUniform3f(id,a,b,values[2]?1:0);
            case 4->GL20.glUniform4f(id,a,b,values[2]?1:0,values[3]?1:0);
            default->throw new IllegalArgumentException("Uniform width");
        }
    }
    private static void scalar(int id,float value){GL20.glUniform1f(id,value);}
    private static void vec(int id,float[] value){if(id<0)return;switch(value.length){case 2->GL20.glUniform2fv(id,value);case 3->GL20.glUniform3fv(id,value);case 4->GL20.glUniform4fv(id,value);default->throw new IllegalArgumentException("Uniform width");}}
    private static void upload(Mesh mesh,float[] vertices,int[] indices,float[][] tangents,float[] fallback){
        boolean initial=mesh.vao==0;
        if(initial){mesh.vao=GL30.glGenVertexArrays();mesh.vbo=GL15.glGenBuffers();mesh.ebo=GL15.glGenBuffers();}
        GL30.glBindVertexArray(mesh.vao);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,mesh.vbo);
        int length=vertices.length/8*12;if(mesh.data==null||mesh.data.length!=length)mesh.data=new float[length];
        var data=mesh.data;for(int v=0;v<vertices.length/8;v++){System.arraycopy(vertices,v*8,data,v*12,8);System.arraycopy(tangents==null?fallback:tangents[v],0,data,v*12+8,4);}
        if(mesh.vertexFloats!=data.length){GL15.glBufferData(GL15.GL_ARRAY_BUFFER,data,GL15.GL_STATIC_DRAW);mesh.vertexFloats=data.length;}
        else{GL15.glBufferSubData(GL15.GL_ARRAY_BUFFER,0L,data);}
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER,mesh.ebo);
        if(mesh.indices!=indices){
            if(mesh.indexElements!=indices.length){GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER,indices,GL15.GL_STATIC_DRAW);mesh.indexElements=indices.length;}
            else GL15.glBufferSubData(GL15.GL_ELEMENT_ARRAY_BUFFER,0L,indices);
        }
        if(initial)for(int i=0;i<4;i++){GL20.glEnableVertexAttribArray(i);GL20.glVertexAttribPointer(i,ATTRIBUTE_SIZES[i],GL11.GL_FLOAT,false,48,ATTRIBUTE_OFFSETS[i]*4L);}
        mesh.vertices=vertices;mesh.indices=indices;mesh.count=indices.length;
    }
    /** Shader resources own this shared program. Item/world retirement owns
     * only output atlases and FBOs, and cannot put compilation back in a draw. */
    public static void reload(ResourceProvider resources)throws IOException{
        IrisDynamicPbrBridge.prepareLoader();
        AtlasBlockCopy.reload();
        int previous=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM); Uniforms candidate;
        try{candidate=createProgram(resources);}finally{GL20.glUseProgram(previous);}
        clear();var retired=uniforms;uniforms=candidate;
        if(retired!=null)GL20.glDeleteProgram(retired.program);
    }
    private static Uniforms createProgram(ResourceProvider resources)throws IOException{
        int linked=GL20.glCreateProgram();
        int[] shaders=new int[3];
        var includes=new HashSet<String>();
        try{
            int[] kinds={GL20.GL_VERTEX_SHADER,GL32.GL_GEOMETRY_SHADER,GL20.GL_FRAGMENT_SHADER};String[] suffix={"vsh","gsh","fsh"};
            for(int i=0;i<3;i++){int s=shaders[i]=GL20.glCreateShader(kinds[i]);GL20.glShaderSource(s,read(resources,"destiny2mod","shaders/program/source_opaque_pbr."+suffix[i],includes));GL20.glCompileShader(s);if(GL20.glGetShaderi(s,GL20.GL_COMPILE_STATUS)==0)throw new IOException(GL20.glGetShaderInfoLog(s));GL20.glAttachShader(linked,s);}
            GL20.glLinkProgram(linked);if(GL20.glGetProgrami(linked,GL20.GL_LINK_STATUS)==0)throw new IOException(GL20.glGetProgramInfoLog(linked));
            for(int stage:shaders)GL20.glDetachShader(linked,stage);
            GL20.glUseProgram(linked);for(int i:UNITS)GL20.glUniform1i(GL20.glGetUniformLocation(linked,"Sampler"+i),i);
            return new Uniforms(linked);
        }catch(IOException|RuntimeException|Error error){GL20.glDeleteProgram(linked);throw error;}finally{for(int stage:shaders)if(stage!=0)GL20.glDeleteShader(stage);}
    }
    private static final java.util.regex.Pattern MOJ_IMPORT=java.util.regex.Pattern.compile("#moj_import\\s+<([^>]+)>");
    private static String read(ResourceProvider resources,String namespace,String path,Set<String> stack)throws IOException{
        String key=namespace+":"+path;if(!stack.add(key))throw new IOException("Recursive shader include "+key);
        var resource=resources.getResource(ResourceLocation.fromNamespaceAndPath(namespace,path)).orElseThrow(()->new IOException("Missing "+key));
        String source;
        try(var reader=resource.openAsReader()){source=com.google.common.io.CharStreams.toString(reader);}
        var matcher=MOJ_IMPORT.matcher(source);
        if(!matcher.find()){
            stack.remove(key);
            return source;
        }
        var out=new StringBuilder(source.length());
        int start=0;
        do {
            out.append(source,start,matcher.start());
            out.append(read(resources,"minecraft","shaders/include/"+matcher.group(1),stack));
            start=matcher.end();
        }while(matcher.find());
        stack.remove(key);
        return out.append(source,start,source.length()).toString();
    }
    public static void clear(){RenderSystem.assertOnRenderThreadOrInit();OWNED.forEach(Entry::close);OWNED.clear();BY_OWNER.clear();ENTRIES.clear();retainedIds=null;atlasGeneration=Long.MIN_VALUE;level=null;while(RELEASED_VIEWS.poll()!=null){}}
}
