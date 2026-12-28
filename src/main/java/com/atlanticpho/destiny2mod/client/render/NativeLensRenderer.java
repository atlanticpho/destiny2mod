package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.lwjgl.opengl.*;

/** Source lens geometry/material, composed before GUI clears hand depth.
 * Native environment/HDR externs are explicit MC adapters in the profile.
 * This is a depth-tested mesh pass, not a screen rectangle or HUD reticle.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeLensRenderer {
    public static final class Texture { public String texture; public Texture[] mips; }
    public static final class Layer {
        public String program,material; public String[] bones;
        public float[] uv_transform,ads_gain; public float[][] cbuffer;
        public Texture mask,normal,gstack,pattern_aux,dye_base; public Texture[] faces; public boolean mask_srgb,cube_srgb,gstack_srgb;
        transient NativeBowCubeTexture.Source cubeSource;
        transient ResourceLocation[] atlasSources;
        transient String atlasChart;
        public float[] tangent; public Map<String,float[][]> dynamic_constants;
        public int[] atlas_rect;
        public Texture[] flow_textures; public boolean[] flow_srgb,flow_border;
        public boolean[][] flow_wrap;
        public float[][] flow_lod; public float[] cube_lod,mask_lod,aux_lod,gstack_lod;
        public int mask_anisotropy,gstack_anisotropy,normal_anisotropy;
        public float[] normal_lod,detail_normal_lod;public boolean[] detail_normal_wrap;
        public Texture detail_normal;public boolean detail_normal_srgb;public float[][] source_gear_constants;
        public Map<String,NativeMaterialTime.Expression> time_constants;
        public Map<String,float[][]> rounds_loaded_constants;
        public Map<String,NativeObjectChannels.Expression> object_constants;
        public NativeMaterialObjectScope.Graph object_scope;
        public float model_units_per_metre;
        public Anchor aim_anchor;
        public boolean eye_aligned,source_vertex_colors,source_opaque,held_world,body_views;
        public int gear_variant;
        private transient String[] patternSamples,patternLods;
        public Texture[] pattern_textures; public boolean[] pattern_srgb; public boolean[][] pattern_wraps; public float[][] pattern_lods;
        public boolean[] pattern_wrap;
        public Map<String,float[][]> tangents;
        public NativeVertexDeformation vertex_deformation;
    }
    public static final class Anchor { public String bone; public float[] point; }
    public static final class Profile { public int schema; public boolean held_world_materials; transient boolean usesSceneDepth,hasBodyViews,hasHeldWorld,hasAtlas,thermal,handGlyph,worldGlyph;
        transient Set<String> atlasBones=Set.of();
         transient Map<String,List<Layer>> byBone;
         transient Map<String,List<NativeLensDistortion.Layer>> distortionByBone;
         public Layer[] layers; public NativeLensDistortion.Layer[] distortions; public NativeObjectChannels.Graph object_graph; }
    private record Draw(Layer layer,Matrix4f pose,Matrix3f normal,Matrix4f projection,float[] vertices,int[] indices,float gain,float aim,int roundsLoaded,Map<String,float[]> objects,float[][] tangents,ResourceLocation colorTexture,ResourceLocation normalTexture,int light,Matrix4f lightTransform,boolean world,double seconds,Matrix4f cameraToWorld,long frame){}
    private static final List<Draw> QUEUE=new ArrayList<>();
    private static final String[] CONSTANTS=java.util.stream.IntStream.rangeClosed(0,76).mapToObj(i->"Cb"+i).toArray(String[]::new);
    private static final String[] FLOW_LOD={"FlowLod1","FlowLod2","FlowLod3"}, FLOW_WRAP={"FlowWrap1","FlowWrap2","FlowWrap3"};
    private static ShaderInstance shader,bowForwardShader,trinityShader;
    private static final Map<Integer,ShaderInstance> currentShaders=new HashMap<>();
    private static boolean worldPass;
    private static PreparedTextureImages.Scope frameImages;
    private static ItemPass renderingItem;
    private static final Map<net.minecraft.world.item.ItemStack,PreviewState> PREVIEWS=new WeakHashMap<>();
    private static final class PreviewState {
        NativeObjectChannels.Graph graph;NativeObjectChannels.State state;long tick;
        Map<String,float[]> values=Map.of();
    }
    /** The drawn stack can differ from the local player's held weapon. Body
     * transparencies opt in explicitly; optical overlays keep their old scope. */
    public static ItemPass beginItem(net.minecraft.world.item.ItemStack stack,SourceOpaqueFallback.Display display) {
        return new ItemPass(stack,display);
    }
    private static boolean materialPreview;
    public static boolean isMaterialPreview(){return materialPreview;}
    /** The inspection UI has no Iris scene GBuffer. Keep its original material
     * channels on the existing direct-light consumer, including live body layers. */
    public static MaterialPreview beginMaterialPreview(){return new MaterialPreview();}
    public static final class MaterialPreview implements AutoCloseable {
        private final boolean previous=materialPreview;
        private MaterialPreview(){materialPreview=true;}
        @Override public void close(){materialPreview=previous;}
    }
    public static final class ItemPass implements AutoCloseable {
        private final ItemPass previous=renderingItem;
        private final net.minecraft.world.item.ItemStack stack;
        private final boolean standalone;
        private final List<Draw> pending;
        private boolean closed;
        private final WeaponResourcePreparation.Material material;
        private ItemPass(net.minecraft.world.item.ItemStack stack,SourceOpaqueFallback.Display display) {
            this.stack=stack;
            this.material=display==null||materialPreview?null:display.material;
            var item=IGun.getIGunOrNull(stack);var profile=item==null?null:profile(item.getGunId(stack));
            standalone=!worldPass&&profile!=null&&profile.hasBodyViews;
            pending=standalone?new ArrayList<>(QUEUE):List.of();
            if(standalone)QUEUE.clear();
            renderingItem=this;
        }
        @Override public void close() {
            if(closed)return;closed=true;
            try {
                if(standalone&&!QUEUE.isEmpty()) {
                    // GUI previews clear depth immediately after renderByItem.
                    // Finish the opaque mesh first, then these exact body layers.
                    GunHandRenderContext.buffers().endBatch();finishLenses();
                }
            } finally {
                if(standalone){QUEUE.clear();QUEUE.addAll(pending);}
                renderingItem=previous;
            }
        }
    }
    private NativeLensRenderer(){}
    /** Shared with atlas fallback selection; late MC GGX must not overwrite Iris. */
    public static boolean sourceOpaqueAvailable(){return !MeshShaders.isIrisShaderPackInUse()&&(GunHandRenderContext.active()||worldPass&&HeldWeaponRenderContext.current()!=null);}
    /** A source cutout numeral has no HDR emission or reflective surface to
     * relight over Iris. Keep it live only when it is the entire opaque chart
     * family; other source opaque materials must retain their baked fallback.
     * FP texture selection happens before GunHandRenderContext.begin(). */
    public static boolean perWeaponSourceOpaqueAvailable(ResourceLocation id,boolean firstPerson){
        if(materialPreview)return true;
        if(!MeshShaders.isIrisShaderPackInUse())
            return GunHandRenderContext.active()||worldPass&&HeldWeaponRenderContext.current()!=null||renderingItem!=null;
        if(!firstPerson&&(!worldPass||HeldWeaponRenderContext.current()==null))return false;
        var p=profile(id);
        return p!=null&&(firstPerson?p.handGlyph:p.worldGlyph);
    }
    public static void captureWorldProjection(Matrix4f projection){NativeLensDistortion.worldProjection(projection);}
    public static void captureBeforeHandClear(){
        var mc=Minecraft.getInstance();
        if(MeshShaders.isIrisShaderPackInUse()||mc.player==null)return;
        var stack=mc.player.getMainHandItem();
        var gun=IGun.getIGunOrNull(stack);
        if(gun==null)return;
        // Hand clear destroys the world image. Decide from prepared consumers,
        // never from last frame's mesh visibility or whether the player aims.
        var lens=profile(gun.getGunId(stack));
        if((lens!=null && lens.usesSceneDepth) || NativeMuzzleFlash.needsSceneDepth())
            NativeLensDistortion.captureWorldDepth();
    }

    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
    public static final class FramePass {
        @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event){
            QUEUE.clear();
            NativeLensDistortion.release();
            NativeLensComposite.release();
        }
        @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
        public static void begin(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event){
            closeFrameImages();
            frameImages=PreparedTextureImages.prepare(Minecraft.getInstance().getResourceManager(),net.minecraft.Util.backgroundExecutor());
            QUEUE.clear();worldPass=false;NativeLensDistortion.begin();
        }
        @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
        public static void end(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event){closeFrameImages();}
        @SubscribeEvent public static void world(net.neoforged.neoforge.client.event.RenderLevelStageEvent event){
            if(com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active())return;
            if(event.getStage()==net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_SKY){
                worldPass=true;NativeLensDistortion.worldProjection(event.getProjectionMatrix());
            }
            if(event.getStage()==net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES){
                // Opaque held charts must finish before glass/water/particles blend.
                finishLenses(true);
            }
            if(event.getStage()==net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL){finishLenses();worldPass=false;}
        }
    }
    private static void closeFrameImages(){
        var images=frameImages;frameImages=null;if(images!=null)images.close();
    }
    @SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException{
        closeFrameImages();
        QUEUE.clear();shader=null;bowForwardShader=null;trinityShader=null;currentShaders.clear();
        PREVIEWS.clear();renderingItem=null;
        NativeMipTexture.clear();NativeBowCubeTexture.clear();
        SourceOpaquePbrAtlas.reload(event.getResourceProvider());
        NativeThermalWeaponParts.clear();
        NativeObjectChannels.clear();
        NativeMaterialObjectScope.clear();
        NativeLensDistortion.register(event);
        NativeLensComposite.register(event);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_lens_radial_cube"),
            DefaultVertexFormat.NEW_ENTITY),s->shader=s);
        // Each actually referenced source program is compiled during reload.
        // Keeping unrelated branch graphs out of a compilation unit avoids
        // driver optimization growing with the complete weapon collection.
        var programs=forwardPrograms(event.getResourceProvider());
        try(var sources=new LensProgramSources(event.getResourceProvider())){
            for(var program:programs.entrySet()){
                int variant=program.getKey();
                sources.select(variant,program.getValue());
                event.registerShader(new ShaderInstance(event.getResourceProvider(),program.getValue(),DefaultVertexFormat.NEW_ENTITY),
                    s->currentShaders.put(variant,s));
            }
            Destiny2Mod.LOGGER.debug("Shared lens imports for {} of {} forward programs",sources.reused(),programs.size());
        }
        // The source's dependent implicit samples need the hardware's native
        // lambda. Some AMD GLSL150 compilers expose the function without the
        // extension's preprocessor macro; use an explicitly admitted shader.
        if(GL.getCapabilities().GL_ARB_texture_query_lod)
            event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_lens_bow_forward"),
                DefaultVertexFormat.NEW_ENTITY),s->bowForwardShader=s);
        else Destiny2Mod.LOGGER.warn("Native bow dependent mip effects require GL_ARB_texture_query_lod; other source material families remain available");
        if(GL.getCapabilities().GL_ARB_texture_query_lod&&GL.getCapabilities().GL_ARB_derivative_control)
            event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_lens_trinity"),
                DefaultVertexFormat.NEW_ENTITY),s->trinityShader=s);
        else Destiny2Mod.LOGGER.warn("Trinity original cube/grid layers require query LOD and coarse derivatives");
    }
    static Map<Integer, ResourceLocation> forwardPrograms(net.minecraft.server.packs.resources.ResourceProvider provider) throws IOException {
        try(var reader=provider.getResourceOrThrow(ResourceLocation.parse("destiny2mod:native/current_forward_programs.json")).openAsReader()){
            var index=com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
            if(index.get("schema").getAsInt()!=1)throw new IOException("Invalid forward shader index");
            var programs=new LinkedHashMap<Integer,ResourceLocation>();
            for(var value:index.getAsJsonArray("programs")){
                var entry=value.getAsJsonObject();int variant=entry.get("variant").getAsInt();
                if(variant<60||programs.containsKey(variant))throw new IOException("Duplicate or invalid forward shader variant");
                var id=ResourceLocation.parse(entry.get("shader").getAsString());
                programs.put(variant,id);
            }
            return programs;
        }
    }
    static Profile profile(ResourceLocation id){
        return NativeLensDefinitions.profile(id);
    }
    /** Build bone lookup tables and GPU binding state for this resource generation. */
    public static void prepare(Profile p){
        if(p.object_graph!=null)p.object_graph.prepare();
        p.usesSceneDepth=false;
        if(p.distortions!=null)for(var layer:p.distortions)p.usesSceneDepth|=layer.enabled();
        // The complete authored layer set is immutable for the resource generation.
        // Only the pass, owner and active shader pipeline vary between draws.
        boolean opaque=false,allGlyph=true,world=true;
        var bones=new HashSet<String>();
        p.hasBodyViews=p.hasHeldWorld=p.thermal=p.hasAtlas=false;
        for(var layer:p.layers){
            if(layer.object_scope!=null)layer.object_scope.prepare();
            if(layer.pattern_textures!=null){
                int count=layer.pattern_textures.length;
                layer.patternSamples=new String[count];layer.patternLods=new String[count];
                for(int i=0;i<count;i++){
                    layer.patternSamples[i]="PatternSample"+i;
                    layer.patternLods[i]="PatternLod"+i;
                }
            }
            int body=bodyMode(layer.program);
            p.usesSceneDepth|=body==4 || body==7;
            if(NativeLensTextureReads.nativeCube(layer))layer.cubeSource=NativeBowCubeTexture.source(layer.faces,layer.cube_srgb);
            p.hasBodyViews|=layer.body_views;
            p.hasHeldWorld|=layer.held_world;
            if(!layer.source_opaque)continue;
            opaque=true;
            allGlyph&=layer.gear_variant==31&&"d2_lens_gear_pattern_v1".equals(layer.program);
            world&=layer.held_world;
            if(SourceOpaquePbrAtlas.supports(layer)){
                p.hasAtlas=true;
                p.thermal|=layer.gear_variant==87;
                java.util.Collections.addAll(bones,layer.bones);
            }
        }
        p.byBone=new HashMap<>();
        for(var l:p.layers)for(var bone:new LinkedHashSet<>(Arrays.asList(l.bones)))
            p.byBone.computeIfAbsent(bone,k->new ArrayList<>()).add(l);
        p.distortionByBone=new HashMap<>();
        if(p.distortions!=null)for(var l:p.distortions)if(l.enabled())
            for(var bone:new LinkedHashSet<>(Arrays.asList(l.bones)))
                p.distortionByBone.computeIfAbsent(bone,k->new ArrayList<>()).add(l);
        p.atlasBones=Set.copyOf(bones);
        p.handGlyph=opaque&&allGlyph;
        p.worldGlyph=p.handGlyph&&(p.held_world_materials||world);
    }
    private static ResourceLocation texture(Texture t){
        return NativeLensTextureReads.texture(t);
    }
    static ResourceLocation sampledTexture(Texture t){return NativeLensTextureReads.directSample(t)?texture(t):NativeMipTexture.resolve(texture(t),t.mips);}
    private static ResourceLocation sampledTexture(Texture t,boolean srgb,float[] lod,int anisotropy,boolean[] wrap){
        return anisotropy==0?sampledTexture(t):NativeMipTexture.resolve(t,srgb,lod,anisotropy,wrap);
    }
    private static ResourceLocation linearMipTexture(Texture t,boolean srgb,boolean[] wrap){
        // Bias and min/max are applied once to the shader lambda. Hardware
        // handles bilinear filtering and sRGB decode at each integer mip.
        return NativeMipTexture.resolve(t,srgb,new float[]{0f,0f,t.mips.length-1,1f},1,wrap);
    }
    private static int bodyMode(String program){return switch(program){
        case "d2_body_band_depth_v1"->4;case "d2_body_band_v1"->5;
        case "d2_body_gear_add_v1"->6;case "d2_body_gear_depth_v1"->7;default->0;};}
    public static boolean alignOptic(PoseStack pose,net.minecraft.world.item.ItemStack stack,float aim){
        var item=IGun.getIGunOrNull(stack);if(item==null)return false;
        var p=profile(item.getGunId(stack));if(p==null)return false;
        // A luminous mask is not an authored eye. Its bars/ring may be offset
        // from the sight line on purpose; centering it moves the entire gun.
        // Keep this MC fallback only for exports without a source eye socket.
        for(var l:p.layers)if(l.aim_anchor!=null){
            if(l.eye_aligned)return false;
            return AdsReticleMotion.alignOptic(pose,l.aim_anchor.bone,l.aim_anchor.point,aim);
        }
        return false;
    }
    /** Conservative CPU-geometry demand query for GPU-skinned base meshes.
     * This mirrors capture's view/owner eligibility without sampling animation
     * channels or depending on a transient layer gain. A matching layer keeps
     * CPU geometry even when its current material/opacity gate may hide it. */
    public static boolean needsGeometry(String bone){
        if(!GunHandRenderContext.detailReady())return false;
        if(com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active()||shader==null)return false;
        var mc=Minecraft.getInstance();
        var drawn=renderingItem;
        boolean firstPerson=drawn==null&&GunHandRenderContext.active()&&mc.options.getCameraType().isFirstPerson();
        var held=HeldWeaponRenderContext.current();
        if(drawn==null&&!firstPerson&&(!worldPass||held==null))return false;
        var owner=firstPerson?mc.player:held==null?null:held.owner();
        if(drawn==null&&owner==null)return false;
        var stack=drawn!=null?drawn.stack:SourceSwordMeshRender.renderedGun(owner);
        var item=IGun.getIGunOrNull(stack);if(item==null)return false;
        var p=profile(item.getGunId(stack));if(p==null)return false;
        if(firstPerson&&p.distortionByBone.containsKey(bone))return true;
        for(var layer:p.byBone.getOrDefault(bone,List.of())){
            if(!firstPerson&&!(drawn!=null&&layer.body_views)
                &&!(worldPass&&(p.held_world_materials||layer.held_world)))continue;
            return true;
        }
        return false;
    }
    /** Called during the actual animated bone traversal, before deferred VBOs. */
    public static boolean capture(String bone,PoseStack.Pose pose,float[] vertices,int[] indices,int light){
        if(!GunHandRenderContext.detailReady())return false;
        // A shadow-camera mesh is only geometry for the shadow map. Retaining
        // its pose/projection for the main-camera AFTER_LEVEL pass draws a second
        // weapon at an unrelated world position. The base mesh still casts shadows.
        if(com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active()){return false;}
        var mc=Minecraft.getInstance();
        if(shader==null)return false;
        var drawn=renderingItem;
        boolean firstPerson=drawn==null&&GunHandRenderContext.active()&&mc.options.getCameraType().isFirstPerson();
        var held=HeldWeaponRenderContext.current();
        if(drawn==null&&!firstPerson&&(!worldPass||held==null))return false;
        var owner=firstPerson?mc.player:held==null?null:held.owner();
        if(drawn==null&&owner==null)return false;
        var stack=drawn!=null?drawn.stack:SourceSwordMeshRender.renderedGun(owner);var item=IGun.getIGunOrNull(stack);if(item==null)return false;
        var p=profile(item.getGunId(stack));if(p==null)return false;
        if(!firstPerson&&!p.held_world_materials&&!p.hasHeldWorld&&(drawn==null||!p.hasBodyViews))return false;
        if(firstPerson)for(var d:p.distortionByBone.getOrDefault(bone,List.of())){
            NativeLensDistortion.captureWorldDepth();NativeLensDistortion.capture(d,pose,vertices,indices);
        }
        var layers=p.byBone.get(bone);
        if(layers==null)return false;
        boolean iris=!materialPreview&&MeshShaders.isIrisShaderPackInUse();
        boolean atlas=iris&&p.hasAtlas&&SourceOpaquePbrAtlas.selected(stack);
        boolean live=materialPreview||(!iris?(GunHandRenderContext.active()||worldPass&&held!=null||drawn!=null)
            :(firstPerson?p.handGlyph:worldPass&&held!=null&&p.worldGlyph));
        boolean ownsOpaque=false;
        for(var layer:layers){
            if(!firstPerson&&!(drawn!=null&&layer.body_views)&&!(worldPass&&(p.held_world_materials||layer.held_world)))continue;
            if(layer.gear_variant>=60&&shaderFor(layer)==null)continue;
            boolean atlasOpaque=atlas&&SourceOpaquePbrAtlas.supports(layer);
            if(layer.source_opaque&&!atlasOpaque&&!live)continue;
            // A held item must never launch a second image decode from the
            // bone traversal, then join it in AFTER_LEVEL. Only defer the
            // layer whose own textures have not finished transferring.
            if(!atlasOpaque&&drawn!=null&&drawn.material!=null&&!drawn.material.layerResident(layer))continue;
            if(bodyMode(layer.program)==4 || bodyMode(layer.program)==7)NativeLensDistortion.captureWorldDepth();
            float aim=firstPerson?com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getTimer().getGameTimeDeltaPartialTick(true)):0;
            float at=Math.clamp(aim,0f,1f)*1000;int i=Math.min(999,(int)at);
            float gain=layer.ads_gain[i]+(layer.ads_gain[i+1]-layer.ads_gain[i])*(at-i);
            if(gain<=0)continue;
            var matrix=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.pose());
            // Capture from the same held stack as the mesh, before deferred draw.
            int rounds=Math.clamp((long)item.getCurrentAmmoCount(stack)+(item.hasBulletInBarrel(stack)?1:0),0,256);
            double seconds=mc.level==null?net.minecraft.Util.getMillis()/1000.0
                :(mc.level.getGameTime()+mc.getTimer().getGameTimeDeltaPartialTick(true))/20.0;
            Map<String,float[]> objects=new HashMap<>(p.object_graph==null?Map.of():owner==null||!NativeWeaponInstance.same(owner.getMainHandItem(),stack)?
                previewObjects(p.object_graph,stack,seconds,rounds):(p.held_world_materials||!firstPerson)?
                NativeObjectChannels.sampleHeld(p.object_graph,stack,owner,seconds,rounds,aim):
                NativeObjectChannels.sample(p.object_graph,stack,mc.level,seconds,rounds,aim));
            objects.put("79FD498A",NativeObjectChannels.splat(aim));
            objects.put("32CC5402",NativeObjectChannels.splat(rounds));
            objects.put("9F7F13A9",NativeObjectChannels.splat(Math.max(1,com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack))));
            // Explicit MC visibility adapter for the native reticle_fade channel.
            objects.put("64590948",NativeObjectChannels.splat(1));
            if(layer.gear_variant>=60){
                var heat=com.atlanticpho.destiny2mod.combat.HeatWeapons.state(stack);
                objects.put("MC_RENEGADES_HEAT",NativeObjectChannels.splat(heat.heat()));
                objects.put("MC_RENEGADES_OVERHEATED",NativeObjectChannels.splat(heat.overheated()?1:0));
                objects.put("MC_RENEGADES_VENTING",NativeObjectChannels.splat(heat.venting()?1:0));
                objects.put("MC_CURRENT_HELD",NativeObjectChannels.splat(drawn!=null||owner!=null&&NativeWeaponInstance.same(owner.getMainHandItem(),stack)?1:0));
            }
            if(layer.object_scope!=null)objects.putAll(owner==null||!NativeWeaponInstance.same(owner.getMainHandItem(),stack)?
                NativeMaterialObjectScope.samplePreview(layer.object_scope,stack,mc.level,seconds,rounds,aim):
                NativeMaterialObjectScope.sampleHeld(layer.object_scope,stack,owner,seconds,rounds,aim,firstPerson));
            // MC supplies normalized ADS charge. Both source VS programs
            // normalize the forwarded scalar by 4.5 before the three splines.
            if(layer.gear_variant==65&&layer.vertex_deformation!=null)
                objects.put("2B0592DB",NativeObjectChannels.splat(4.5f*com.atlanticpho.destiny2mod.combat.RenegadesExotics.aimCharge(stack)));
            var vertexObjects=objects;
            float[] surface=layer.vertex_deformation==null?vertices:layer.vertex_deformation.apply(bone,vertices,vertexObjects);
            if(firstPerson)AdsReticleMotion.captureOptic(bone,matrix,surface,layer.program,
                layer.aim_anchor!=null&&bone.equals(layer.aim_anchor.bone)?layer.aim_anchor.point:null,layer.eye_aligned);
            var tangents=layer.tangents==null?null:layer.tangents.get(bone);
            tangents=NativeThermalWeaponParts.tangents(bone,tangents);
            if(layer.vertex_deformation!=null)tangents=layer.vertex_deformation.applyTangents(tangents,vertexObjects);
            if(tangents!=null&&tangents.length!=surface.length/8)throw new IllegalStateException("Source tangent/vertex mismatch");
            if(atlasOpaque){
                SourceOpaquePbrAtlas.update(stack,bone,layer,surface,indices,tangents,matrix,new Matrix3f(matrix).invert().transpose(),
                    RenderSystem.getProjectionMatrix(),seconds,aim,rounds,objects);
                // The ordinary resident mesh consumes the atlas inside Iris's
                // actual hand/world pass; no late source scene draw is queued.
                continue;
            }
            ResourceLocation colorTexture=texture(layer.mask),normalTexture=layer.normal==null?null:texture(layer.normal);
            if(layer.gear_variant==87){
                var display=com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(stack).orElse(null);
                if(display!=null){
                    var view=firstPerson?net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                        :net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
                    var id=SourceOpaqueFallback.identity(stack,display.getBaseModelTexture(),display.getGeoLocation(),view,true);
                    if(!id.source().equals(id.selected()))colorTexture=id.source();
                }
            }
            if(layer.dye_base!=null){
                var geometry=com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(stack)
                    .map(com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance::getGeoLocation).orElse(null);
                var dyed=com.atlanticpho.destiny2mod.client.skin.GunSkins.materialFor(stack,texture(layer.dye_base),geometry);
                if(dyed!=null){
                    // Optical masks are not albedo. Only variant 15 consumes dyed RGB.
                    if(layer.gear_variant==15)colorTexture=dyed.color();
                    normalTexture=dyed.normal();
                }
            }
            var lightTransform=new Matrix4f(RenderSystem.getModelViewMatrix());
            // Deferred flush runs after GunHandRenderContext closes. Observe the
            // actual enqueued first-person pose; never re-read its vanished scope.
            // Iris captures its solid hand before AFTER_LEVEL, while vanilla
            // captures it afterwards. The eventual flush's worldPass flag and
            // clock therefore do not describe the owner of these vertices.
            var draw=new Draw(layer,matrix,new Matrix3f(matrix).invert().transpose(),new Matrix4f(RenderSystem.getProjectionMatrix()),surface,indices,gain,at,rounds,objects,tangents,colorTexture,normalTexture,light,lightTransform,!firstPerson&&worldPass,seconds,
                new Matrix4f().rotation(mc.gameRenderer.getMainCamera().rotation()),com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq());
            QUEUE.add(draw);
            if(drawn==null||drawn.material==null)prepareImages(draw);
            // A queued original opaque draw owns this bone. Its static primary
            // chart remains available to views without this live source pass.
            // The atlasOpaque branch above deliberately keeps the resident mesh.
            ownsOpaque|=layer.source_opaque;
        }
        return ownsOpaque;
    }
    private static Map<String,float[]> previewObjects(NativeObjectChannels.Graph graph,net.minecraft.world.item.ItemStack stack,double seconds,int rounds) {
        long now=(long)Math.floor(seconds*60);var preview=PREVIEWS.computeIfAbsent(stack,key->new PreviewState());
        if(preview.graph!=graph||now<preview.tick||now-preview.tick>600){
            preview.graph=graph;preview.state=new NativeObjectChannels.State(graph);preview.tick=now-1;
        }
        while(preview.tick<now){preview.values=preview.state.step(rounds,false,1f/60f,0,0,0);preview.tick++;}
        return preview.values;
    }
    /** GameRenderer.renderLevel RETURN: Iris has finalized, hand depth still exists. */
    public static void finishWorld(){
        // Native screen_area_global_lut3d_distort samples t0 at the displaced UV,
        // then composites t1 at the original UV. Lens transparency stays unwarped.
        NativeLensDistortion.finish();
        finishLenses();
    }
    private static ShaderInstance shaderFor(Layer layer){
        if(layer.gear_variant>=60)return currentShaders.get(layer.gear_variant);
        return switch(layer.gear_variant){
            case 54,55->trinityShader;
            case 16,48,52,53,56,57,58->bowForwardShader;
            default->shader;
        };
    }
    static boolean layerAvailable(Layer layer){return shader!=null&&shaderFor(layer)!=null;}
    private static void prepareImages(Draw draw){
        var images=frameImages;
        // Standalone calls outside a real frame retain the original reader.
        // A frame owner is created only at Pre, never inside an Iris child.
        if(images==null||!layerAvailable(draw.layer))return;
        var textures=Minecraft.getInstance().getTextureManager();
        NativeLensTextureReads.directReads(draw.layer,draw.colorTexture,draw.normalTexture,location->{
            if(textures.getTexture(location,null)==null)images.request(net.minecraft.Util.backgroundExecutor(),location);
        });
    }
    private static final float[] ZERO_LOD=new float[4];
    private static void finishLenses(){finishLenses(false);}
    private static void finishLenses(boolean opaqueOnly){
        if(QUEUE.isEmpty()||shader==null)return;
        QUEUE.sort(java.util.Comparator.comparing(d->!d.layer.source_opaque));
        int count=QUEUE.size();
        if(opaqueOnly){
            count=0;
            while(count<QUEUE.size()&&QUEUE.get(count).layer.source_opaque)count++;
            if(count==0)return;
        }
        var draws=count==QUEUE.size()?QUEUE:QUEUE.subList(0,count);
        var mc=Minecraft.getInstance();var previousShader=RenderSystem.getShader();
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();
        var mv=RenderSystem.getModelViewStack();mv.pushMatrix();mv.identity();RenderSystem.applyModelViewMatrix();
        int[] textures=new int[12];for(int i=0;i<textures.length;i++)textures[i]=RenderSystem.getShaderTexture(i);
        int handDepth=draws.stream().anyMatch(d->bodyMode(d.layer.program)==4||bodyMode(d.layer.program)==7)?NativeLensDistortion.captureHandDepth():0;
        boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),blend=GL11.glIsEnabled(GL11.GL_BLEND),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),write=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int depthFunc=GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        int src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),srcA=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstA=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        int eq=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB),eqA=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        try{
            RenderSystem.setShader(()->shader);
            NativeLensComposite.begin();
            mc.gameRenderer.lightTexture().turnOnLightLayer();
            int lightmapTexture=RenderSystem.getShaderTexture(2);
            RenderSystem.enableDepthTest();RenderSystem.depthFunc(GL11.GL_LEQUAL);RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();
            RenderSystem.blendEquation(GL14.GL_FUNC_ADD);RenderSystem.blendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShader(()->shader);
            var normal=new Vector3f();var direction=new Vector3f();var inverseHand=new Matrix4f();
            for(var d:draws){
                RenderSystem.setProjectionMatrix(d.projection,VertexSorting.DISTANCE_TO_ORIGIN);
                var l=d.layer;
                ShaderInstance shader=shaderFor(l);
                if(shader==null)continue;
                if(l.source_opaque&&!NativeIridescenceTexture.bind(11))continue;
                if(NativeLensTextureReads.nativeCube(l)&&!NativeBowCubeTexture.uploaded(l.cubeSource))continue;
                RenderSystem.setShader(()->shader);
                shader.safeGetUniform("CameraToWorld").set(d.cameraToWorld);
                shader.safeGetUniform("SourceGbufferAudit").set(0f);
                shader.safeGetUniform("NativeWorldPass").set(d.world?1f:0f);
                shader.safeGetUniform("NativeLightTransform").set(d.lightTransform);
                if(l.source_opaque)RenderSystem.setShaderTexture(10,lightmapTexture);
                shader.safeGetUniform("NativeLightUv").set(((d.light&0xffff)/16f+.5f)/16f,((d.light>>>16)/16f+.5f)/16f);
                shader.safeGetUniform("FlowBorder").set(l.flow_border!=null&&l.flow_border[0]?1f:0f,l.flow_border!=null&&l.flow_border[1]?1f:0f,l.flow_border!=null&&l.flow_border[2]?1f:0f);
                RenderSystem.depthMask(l.source_opaque);
                if(NativeLensTextureReads.usesTextures(l)){
                    RenderSystem.setShaderTexture(0,NativeLensTextureReads.linearMask(l)?linearMipTexture(l.mask,l.mask_srgb,l.pattern_wrap):l.mask_lod==null?d.colorTexture:sampledTexture(l.mask,l.mask_srgb,l.mask_lod,l.mask_anisotropy,l.pattern_wrap));
                    if(!NativeLensTextureReads.nativeCube(l))for(int i=0;i<l.faces.length;i++)RenderSystem.setShaderTexture(i+1,sampledTexture(l.faces[i]));
                }
                shader.safeGetUniform("SourceSampler").set(l.mask_anisotropy>0?1f:0f,l.gstack_anisotropy>0?1f:0f);
                shader.safeGetUniform("CubeLod").set(l.cube_lod==null?ZERO_LOD:l.cube_lod);
                shader.safeGetUniform("MaskLod").set(l.mask_lod==null?ZERO_LOD:l.mask_lod);
                // Legacy masks have no sampler metadata and retain clamp.
                // Do not inherit the previous layer's authored wrap mode.
                shader.safeGetUniform("FlowWrap1").set(0f,0f);
                shader.safeGetUniform("AuxLod").set(l.aux_lod==null?ZERO_LOD:l.aux_lod);
                for(int j=0;j<3;j++)shader.safeGetUniform(FLOW_LOD[j]).set(l.flow_lod==null?ZERO_LOD:l.flow_lod[j]);
                for(int index=0;index<CONSTANTS.length&&index<l.cbuffer.length;index++){var v=l.cbuffer[index];shader.safeGetUniform(CONSTANTS[index]).set(v[0],v[1],v[2],v[3]);}
                int step=Math.min(999,(int)d.aim);float f=d.aim-step;
                for(var entry:l.dynamic_constants.entrySet()){
                    var a=entry.getValue()[step];var b=entry.getValue()[step+1];
                    shader.safeGetUniform("Cb"+entry.getKey()).set(a[0]+(b[0]-a[0])*f,a[1]+(b[1]-a[1])*f,a[2]+(b[2]-a[2])*f,a[3]+(b[3]-a[3])*f);
                }
                if(l.rounds_loaded_constants!=null)for(var entry:l.rounds_loaded_constants.entrySet()){
                    int rounds=d.roundsLoaded;
                    var v=entry.getValue()[rounds];shader.safeGetUniform("Cb"+entry.getKey()).set(v[0],v[1],v[2],v[3]);
                }
                var objects=d.objects;
                if(l.object_constants!=null){
                    for(var entry:l.object_constants.entrySet()){
                        var v=entry.getValue().evaluate(objects);shader.safeGetUniform("Cb"+entry.getKey()).set(v[0],v[1],v[2],v[3]);
                    }
                }
                boolean gear="d2_lens_gear_cube_v1".equals(l.program),mask="d2_emissive_mask_v1".equals(l.program);
                boolean pattern="d2_lens_gear_pattern_v1".equals(l.program);
                boolean flow="d2_gear_flow_v1".equals(l.program);
                int body=bodyMode(l.program);
                if((pattern||mask)&&l.time_constants!=null)for(var e:l.time_constants.entrySet()){
                    var v=e.getValue().evaluate(d.seconds,d.aim/1000f,objects);
                    shader.safeGetUniform("Cb"+e.getKey()).set(v[0],v[1],v[2],v[3]);
                }
                shader.safeGetUniform("ProgramMode").set(pattern?7f+l.gear_variant:body>0?(float)body:flow?3f:mask?2f:gear?1f:0f);
                if(l.gear_variant>=60)shader.safeGetUniform("SceneSize").set((float)mc.getMainRenderTarget().width,(float)mc.getMainRenderTarget().height);
                if(NativeLensTextureReads.directGstack(l))RenderSystem.setShaderTexture(8,texture(l.gstack));
                if(body==4||body==7){
                    RenderSystem.setShaderTexture(9,NativeLensDistortion.worldDepthTexture());
                    RenderSystem.setShaderTexture(10,handDepth);
                    shader.safeGetUniform("InverseSceneProjection").set(NativeLensDistortion.inverseWorldProjection());
                    shader.safeGetUniform("InverseHandProjection").set(d.projection.invert(inverseHand));
                    shader.safeGetUniform("SourceDepthScale").set(16f/l.model_units_per_metre);
                    shader.safeGetUniform("SceneSize").set((float)mc.getMainRenderTarget().width,(float)mc.getMainRenderTarget().height);
                }
                if(flow){
                    double seconds=d.seconds;
                    for(var e:l.time_constants.entrySet()){
                        var v=e.getValue().evaluate(seconds);shader.safeGetUniform("Cb"+e.getKey()).set(v[0],v[1],v[2],v[3]);
                    }
                    for(int i=0;i<3;i++)RenderSystem.setShaderTexture(i+1,sampledTexture(l.flow_textures[i]));
                    for(int i=0;i<3;i++)shader.safeGetUniform(FLOW_WRAP[i]).set(l.flow_wrap[i][0]?1f:0f,l.flow_wrap[i][1]?1f:0f);
                    shader.safeGetUniform("FlowSrgb").set(l.flow_srgb[0]?1f:0f,l.flow_srgb[1]?1f:0f,l.flow_srgb[2]?1f:0f);
                }
                if(gear||pattern){
                    if(NativeLensTextureReads.gearNormals(l)&&!NativeLensTextureReads.detailNormals(l))RenderSystem.setShaderTexture(7,d.normalTexture);
                if(NativeLensTextureReads.gearNormals(l)&&!NativeLensTextureReads.gstack43(l)){RenderSystem.setShaderTexture(8,l.gstack_anisotropy>0?sampledTexture(l.gstack,false,l.gstack_lod,l.gstack_anisotropy,l.pattern_wrap):texture(l.gstack));}
                    if(NativeLensTextureReads.patternFlow(l)){
                        for(int j=0;j<3;j++){RenderSystem.setShaderTexture(j+1,NativeLensTextureReads.linearFlow(l)?linearMipTexture(l.flow_textures[j],l.flow_srgb[j],l.flow_wrap[j]):sampledTexture(l.flow_textures[j]));shader.safeGetUniform(FLOW_WRAP[j]).set(l.flow_wrap[j][0]?1f:0f,l.flow_wrap[j][1]?1f:0f);}
                        shader.safeGetUniform("FlowSrgb").set(l.flow_srgb[0]?1f:0f,l.flow_srgb[1]?1f:0f,l.flow_srgb[2]?1f:0f);
                    }
                    if(pattern&&(l.gear_variant==16||l.mask_lod!=null))shader.safeGetUniform("FlowWrap1").set(l.pattern_wrap[0]?1f:0f,l.pattern_wrap[1]?1f:0f);
                    if(pattern&&NativeLensTextureReads.usesTextures(l)&&l.pattern_aux!=null)RenderSystem.setShaderTexture(9,sampledTexture(l.pattern_aux));
                    var t=direction.set(l.tangent[0],l.tangent[1],l.tangent[2]).mul(d.normal).normalize();
                    shader.safeGetUniform("ViewTangent").set(t.x,t.y,t.z,l.tangent[3]);
                    shader.safeGetUniform("SourceTangentStream").set(d.tangents!=null?1f:0f);
                }
                if(NativeLensTextureReads.normal59(l)){RenderSystem.setShaderTexture(8,sampledTexture(l.gstack));RenderSystem.setShaderTexture(7,sampledTexture(l.normal));shader.safeGetUniform("AuxLod").set(l.gstack_lod);shader.safeGetUniform("NormalLod").set(l.normal_lod);shader.safeGetUniform("FlowSrgb").set(0f,0f,l.gstack_srgb?1f:0f);}
                if(NativeLensTextureReads.gstack43(l)){RenderSystem.setShaderTexture(8,sampledTexture(l.gstack));shader.safeGetUniform("AuxLod").set(l.gstack_lod);shader.safeGetUniform("FlowSrgb").set(0f,0f,l.gstack_srgb?1f:0f);}
                if(pattern&&l.gear_variant==48){RenderSystem.setShaderTexture(8,linearMipTexture(l.gstack,l.gstack_srgb,l.pattern_wrap));shader.safeGetUniform("AuxLod").set(l.gstack_lod);}
                if(pattern&&l.gear_variant==53){RenderSystem.setShaderTexture(1,linearMipTexture(l.flow_textures[0],l.flow_srgb[0],l.flow_wrap[0]));}
                if(NativeLensTextureReads.detailNormals(l)){
                    RenderSystem.setShaderTexture(7,sampledTexture(l.normal,false,l.normal_lod,l.normal_anisotropy,l.pattern_wrap));
                    RenderSystem.setShaderTexture(9,sampledTexture(l.detail_normal,l.detail_normal_srgb,l.detail_normal_lod,1,l.detail_normal_wrap));
                    shader.safeGetUniform("Gear1").set(l.source_gear_constants[1]);
                    shader.safeGetUniform("Gear2").set(l.source_gear_constants[2]);
                    shader.safeGetUniform("Gear11").set(l.source_gear_constants[11]);
                    shader.safeGetUniform("Gear15").set(l.source_gear_constants[15]);
                    shader.safeGetUniform("Gear17").set(l.source_gear_constants[17]);
                    shader.safeGetUniform("TrinityEnvironment").set(12);
                }
                if(NativeLensTextureReads.patternTextures(l)){for(int j=0;j<l.pattern_textures.length;j++){RenderSystem.setShaderTexture(j,sampledTexture(l.pattern_textures[j]));shader.safeGetUniform(l.patternSamples[j]).set(l.pattern_wraps[j][0]?1f:0f,l.pattern_wraps[j][1]?1f:0f,l.pattern_srgb[j]?1f:0f,0f);shader.safeGetUniform(l.patternLods[j]).set(l.pattern_lods[j]);}}
                if(l.gear_variant==87){
                    var skin=com.atlanticpho.destiny2mod.client.skin.ClientSkinManager.forColor(d.colorTexture);
                    var raw=skin==null?null:skin.dyeRawColor();
                    if(raw!=null){
                        RenderSystem.setShaderTexture(4,raw);
                        RenderSystem.setShaderTexture(5,skin.normal());
                        RenderSystem.setShaderTexture(6,skin.specular());
                        RenderSystem.setShaderTexture(7,skin.nativeMaterial());
                        int[] r=l.atlas_rect;
                        shader.safeGetUniform("Cb12").set((float)r[0],(float)r[1],(float)r[2],(float)r[3]);
                    }else shader.safeGetUniform("Cb12").set(0f,0f,0f,0f);
                }
                shader.safeGetUniform("SourceGain").set(d.gain);
                shader.safeGetUniform("Srgb").set(l.mask_srgb?1f:0f,l.cube_srgb?1f:0f);
                var buffer=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
                var uv=l.uv_transform;
                for(int index:d.indices){
                    int k=index*8;var v=d.vertices;
                    normal.set(v[k+5],v[k+6],v[k+7]).mul(d.normal).normalize();
                    int red=255,green=255,blue=255,alpha=255;
                    if(d.tangents!=null){var t=d.tangents[index];if(l.source_vertex_colors){red=Math.round(t[0]*255);green=Math.round(t[1]*255);blue=Math.round(t[2]*255);alpha=Math.round(t[3]*255);}else{direction.set(t[0],t[1],t[2]).mul(d.normal).normalize();red=Math.round((direction.x*.5f+.5f)*255);green=Math.round((direction.y*.5f+.5f)*255);blue=Math.round((direction.z*.5f+.5f)*255);alpha=t[3]>0?255:0;}}
                    buffer.addVertex(d.pose,v[k]/16f,v[k+1]/16f,v[k+2]/16f).setColor(red,green,blue,alpha)
                        .setUv(v[k+3]*uv[0]+uv[2],v[k+4]*uv[1]+uv[3]).setOverlay(0).setLight(0xf000f0).setNormal(normal.x,normal.y,normal.z);
                }
                NativeBowCubeTexture.Binding nativeCube=null;
                try{
                    if(NativeLensTextureReads.nativeCube(l))nativeCube=NativeBowCubeTexture.bind(l.cubeSource);
                    BufferUploader.drawWithShader(buffer.buildOrThrow());
                }finally{if(nativeCube!=null)nativeCube.close();}
            }
            NativeLensComposite.resolve();
        }finally{
            mc.getMainRenderTarget().bindWrite(true);
            NativeLensComposite.restoreSrgb();
            draws.clear();mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(projection,sorting);
            RenderSystem.setShader(()->previousShader);for(int i=0;i<textures.length;i++)RenderSystem.setShaderTexture(i,textures[i]);
            RenderSystem.depthMask(write);RenderSystem.depthFunc(depthFunc);RenderSystem.blendFuncSeparate(src,dst,srcA,dstA);GL20.glBlendEquationSeparate(eq,eqA);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
        }
    }
}
