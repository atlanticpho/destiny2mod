package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/** Source billboard curves and mask math, with explicit MC shot/muzzle/SDR inputs.
 * Does not execute the native sequence VM. NativeWeaponEffects owns world
 * smoke/casings and remote flash; this class also bakes their source masks.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class NativeMuzzleFlash {
    public static final class Track { public float lifetime; public float[][] samples,spatial_samples; public Track[] trace_points; }
    public static final class Texture { public int width,height; public String texture; public NativeLensRenderer.Texture[] mips; public boolean srgb; public boolean[] wrap; public float[] lod; }
    public static final class Layer implements Cloneable {
        public String particle,material;
        public float delay,minimum_gain;
        public int core_mode;
        boolean acceptsGain(float value){return value>0 && value>=minimum_gain;}
        // Source arrays and sampler definitions are immutable for this reload.
        Layer atNode(int id){
            try{var bound=(Layer)super.clone();bound.node=id;return bound;}
            catch(CloneNotSupportedException e){throw new AssertionError(e);}
        }
        public Texture texture,atlas,distortion,palette,palette_input; public String view,anchor,gain_channel; public NativeParticleUniforms.Expression[] trace_noise_uniforms; public NativeParticleUniforms.Expression[][] prism_uniforms; public Map<String,float[]> prism_constants; public boolean source_world_metres,elliptic,uniform_opacity,smoke,axial,brake,additive,rectangle,thermal,modulated,prism,distorted_flare,moving_mask,fixed_birth,spatial,view_stretched,source_distance_fade,source_billboard,palette_srgb,palette_input_srgb,texture_srgb,distortion_srgb; public int trace_flash_mode,smoke_mode,node; public float trace_angle_start,trace_angle_span,mask_gamma,tile_count,axial_offset,angle_start,angle_span,camera_offset; public float[] tile_scale,tile_offset; public Track[][] aim_steps; }
    public static final class Profile { public int schema; public float units_per_metre; public Layer[] layers; }
    private static ShaderInstance shader,spatialShader;
    private static ResourceLocation firedGun;
    private static Object firedWorld;
    private static long firedAt;
    private static int variation;
    /** Filled only by the opt-in real-client depth acceptance, never read back in normal play. */
    private record Prepared(Layer layer,float[] sample,ResourceLocation texture){}
    private static final List<Prepared> FRAME=new ArrayList<>();
    private record HandFlash(ItemStack stack,PoseStack pose,Matrix4f view,Matrix4f projection,
                             VertexSorting sorting,List<Prepared> layers,long frame,long shot){}
    private static final List<HandFlash> HAND_FLASHES=new ArrayList<>();
    private static final Map<Layer,MaskPool> TARGETS=new IdentityHashMap<>();
    private static final Map<Layer,MaskLease> HAND_MASKS=new IdentityHashMap<>();
    private static int targetSerial;
    private static ResourceLocation preparedGun;
    private static long preparedShot;
    private static final Matrix4f WORLD_PROJECTION=new Matrix4f();
    private static boolean worldProjectionReady;
    /** Reusable output storage, separate from the immutable source images.
     * Each active shot owns a lease: different source ages never share pixels. */
    private static final class MaskTarget extends AbstractTexture {
        final int width,height,framebuffer;
        final ResourceLocation location;
        MaskTarget(int width,int height){
            this.width=width;this.height=height;
            location=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"dynamic/native_muzzle_"+targetSerial++);
            int read=GL11.glGetInteger(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER_BINDING);
            int write=GL11.glGetInteger(org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER_BINDING);
            int texture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            int unpack=GL11.glGetInteger(org.lwjgl.opengl.GL21.GL_PIXEL_UNPACK_BUFFER_BINDING);
            framebuffer=org.lwjgl.opengl.GL30.glGenFramebuffers();
            try{
                org.lwjgl.opengl.GL15.glBindBuffer(org.lwjgl.opengl.GL21.GL_PIXEL_UNPACK_BUFFER,0);
                GlStateManager._bindTexture(getId());
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,org.lwjgl.opengl.GL30.GL_RGBA16F,width,height,0,GL11.GL_RGBA,GL11.GL_FLOAT,(java.nio.ByteBuffer)null);
                GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);
                GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
                GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
                GlStateManager._texParameter(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE);
                GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER,framebuffer);
                org.lwjgl.opengl.GL30.glFramebufferTexture2D(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER,org.lwjgl.opengl.GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,getId(),0);
                if(org.lwjgl.opengl.GL30.glCheckFramebufferStatus(org.lwjgl.opengl.GL30.GL_FRAMEBUFFER)!=org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_COMPLETE)
                    throw new IllegalStateException("Incomplete native muzzle mask target");
            }catch(RuntimeException|Error failure){org.lwjgl.opengl.GL30.glDeleteFramebuffers(framebuffer);releaseId();throw failure;}
            finally{
                GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER,read);
                GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER,write);
                GlStateManager._bindTexture(texture);
                org.lwjgl.opengl.GL15.glBindBuffer(org.lwjgl.opengl.GL21.GL_PIXEL_UNPACK_BUFFER,unpack);
            }
        }
        void bindWrite(){GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER,framebuffer);RenderSystem.viewport(0,0,width,height);}
        @Override public void load(ResourceManager manager){}
        @Override public void close(){org.lwjgl.opengl.GL30.glDeleteFramebuffers(framebuffer);releaseId();}
    }
    private static final class MaskPool {
        final int width,height;
        final net.minecraft.client.renderer.texture.TextureManager textures;
        final List<MaskTarget> targets=new ArrayList<>();
        final ArrayDeque<MaskTarget> free=new ArrayDeque<>();
        boolean closed;
        MaskPool(net.minecraft.client.renderer.texture.TextureManager textures,int width,int height){this.textures=textures;this.width=width;this.height=height;free.add(create());}
        MaskTarget create(){
            var target=new MaskTarget(width,height);
            textures.register(target.location,target);targets.add(target);return target;
        }
        MaskLease acquire(){return new MaskLease(this,free.isEmpty()?create():free.removeFirst());}
        void close(){if(closed)return;closed=true;for(var target:targets)textures.release(target.location);targets.clear();free.clear();}
    }
    static final class MaskLease implements AutoCloseable {
        private final MaskPool pool;
        private MaskTarget target;
        private MaskLease(MaskPool pool,MaskTarget target){this.pool=pool;this.target=target;}
        @Override public void close(){if(target==null)return;if(!pool.closed)pool.free.addLast(target);target=null;}
    }
    /** Session preparation may grow output storage for real simultaneous shots;
     * ordinary draw/bake only consumes the leased final-size target. */
    static MaskLease acquireMask(Layer layer){var pool=TARGETS.get(layer);return pool==null?null:pool.acquire();}
    private static void clearHandMasks(){HAND_MASKS.values().forEach(MaskLease::close);HAND_MASKS.clear();}
    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
    public static final class FramePass {
        @SubscribeEvent public static void begin(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event){HAND_FLASHES.clear();worldProjectionReady=false;prepare();}
        @SubscribeEvent public static void world(net.neoforged.neoforge.client.event.RenderLevelStageEvent event){
            if(event.getStage()==net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage.AFTER_SKY){
                WORLD_PROJECTION.set(event.getProjectionMatrix());worldProjectionReady=WORLD_PROJECTION.isFinite();
            }
        }
    }

    @SubscribeEvent public static void register(RegisterShadersEvent event) throws IOException {
        NativeWeaponEffects.register(event);
        firedGun=null;firedWorld=null;shader=null;FRAME.clear();HAND_FLASHES.clear();
        clearHandMasks();TARGETS.values().forEach(MaskPool::close);TARGETS.clear();
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_muzzle_mask"),
            DefaultVertexFormat.POSITION_TEX),s->shader=s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_muzzle_spatial"),
            DefaultVertexFormat.POSITION_TEX),s->spatialShader=s);
    }
    private static ResourceLocation gun(ItemStack stack) {
        var item=IGun.getIGunOrNull(stack);return item==null?null:item.getGunId(stack);
    }
    public static void onShoot() {
        var mc=Minecraft.getInstance();if(mc.player==null)return;
        clearHandMasks();firedGun=gun(mc.player.getMainHandItem());firedWorld=mc.level;firedAt=System.nanoTime();variation++;
        NativeWeaponEffects.onShot(mc.player,mc.player.getMainHandItem());
    }
    static Profile profile(ResourceLocation id) {
        return NativeMuzzleDefinitions.profile(id);
    }

    /** Static source contract, evaluated only by the resource-generation owner. */
    public static boolean hasProfile(ItemStack stack){var id=gun(stack);return id!=null&&profile(id)!=null;}
    /** Capture during traversal; execute after all gun geometry has been flushed. */
    static boolean needsSceneDepth(){
        return spatialShader!=null && !FRAME.isEmpty();
    }

    public static void enqueue(ItemStack stack,PoseStack pose,com.atlanticpho.destiny2mod.client.bedrock.BedrockModel model){
        if(FRAME.isEmpty())return;
        var saved=new PoseStack();saved.last().pose().set(pose.last().pose());
        model.delegateRender((context,light,overlay)->{
            if(IrisGunHandCompat.isSolidPass()){
                HAND_FLASHES.add(new HandFlash(stack.copy(),saved,new Matrix4f(RenderSystem.getModelViewMatrix()),
                    new Matrix4f(RenderSystem.getProjectionMatrix()),RenderSystem.getVertexSorting(),List.copyOf(FRAME),
                    com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq(),preparedShot));
            }else render(stack,saved,FRAME);
        });
    }

    /** Consumed once inside Iris's late hand pass, before it restores projection.
     * Body/animation traversal is never repeated. Captures cannot outlive a frame. */
    public static void flushIrisHandEffects(){
        if(HAND_FLASHES.isEmpty())return;
        var pending=List.copyOf(HAND_FLASHES);HAND_FLASHES.clear();
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();
        var view=RenderSystem.getModelViewStack();view.pushMatrix();
        try(var context=GunHandRenderContext.begin()){
            for(var draw:pending){
                if(draw.frame()!=com.atlanticpho.destiny2mod.client.event.ClientEvent.frameSeq()||draw.shot()!=firedAt)continue;
                view.set(draw.view());RenderSystem.applyModelViewMatrix();
                RenderSystem.setProjectionMatrix(draw.projection(),draw.sorting());
                render(draw.stack(),draw.pose(),draw.layers());
            }
        }finally{
            view.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(projection,sorting);
        }
    }
    private static void render(ItemStack stack,PoseStack pose,List<Prepared> layers) {
        var mc=Minecraft.getInstance();var id=gun(stack);if(id==null)return;
        var p=profile(id);if(p==null||p.layers.length==0||shader==null)return;
        if(!id.equals(firedGun)||!id.equals(preparedGun)||preparedShot!=firedAt||firedWorld!=mc.level||mc.player==null)return;
        var matrix=new Matrix4f(pose.last().pose());
        float scale=p.units_per_metre/16f*(float)Math.sqrt(matrix.m00()*matrix.m00()+matrix.m01()*matrix.m01()+matrix.m02()*matrix.m02());
        // Model geometry is complete before these alpha layers. Stay inside the
        // hand projection and Iris hand-water pass, with its real depth buffer.
        var buffers=GunHandRenderContext.buffers();buffers.endBatch();
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();
        if(worldProjectionReady&&MeshShaders.isIrisShaderPackInUse()){
            // Keep hand-FOV X/Y so the flash remains on the visible muzzle, but
            // use scene depth. Iris compresses hand depth to keep the weapon in
            // front of walls; that intentional weapon bias must not leak to VFX.
            var spatial=new Matrix4f(projection).m02(WORLD_PROJECTION.m02()).m12(WORLD_PROJECTION.m12())
                .m22(WORLD_PROJECTION.m22()).m32(WORLD_PROJECTION.m32());
            RenderSystem.setProjectionMatrix(spatial,sorting);
        }
        try {
        for(var prepared:layers){
            if(!MeshShaders.isIrisShaderPackInUse()&&NativeLensDistortion.hasWorldDepth()&&spatialShader!=null){
                renderWithSceneDepth(prepared,matrix,scale);continue;
            }
            float[] sample=prepared.sample();
            float radius=sample[1]*scale,cos=(float)Math.cos(sample[2]),sin=(float)Math.sin(sample[2]);
            float height=prepared.layer().rectangle?sample[9]*scale:radius;
            // PS alpha=0 with ONE/INV_SRC_ALPHA is additive, not a translucent
            // opaque colour card. The baked RGB already includes its mask.
            var type=prepared.layer().additive?RenderType.eyes(prepared.texture()):RenderType.entityTranslucent(prepared.texture(),false);
            var buffer=buffers.getBuffer(type);
            for(int i=0;i<4;i++){
                int u=i<2?0:1,v=i==1||i==2?1:0;
                float x=u==0?-radius:radius,y=v==0?height:-height;
                buffer.addVertex(matrix.m30()+x*cos-y*sin,matrix.m31()+x*sin+y*cos,matrix.m32())
                    .setColor(0xffffffff).setUv(u,v).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                    .setLight(0xf000f0).setNormal(0,0,1);
            }
            buffers.endBatch(type);

        }
        }finally{RenderSystem.setProjectionMatrix(projection,sorting);}
    }
    /** Vanilla clears the scene depth for hands. Compare the saved scene depth
     * in the fragment shader while retaining the current gun depth test. */
    private static void renderWithSceneDepth(Prepared prepared,Matrix4f matrix,float scale){
        var previous=RenderSystem.getShader();int texture=RenderSystem.getShaderTexture(0);
        boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),blend=GL11.glIsEnabled(GL11.GL_BLEND),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),write=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int df=GL11.glGetInteger(GL11.GL_DEPTH_FUNC),src=GL11.glGetInteger(org.lwjgl.opengl.GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(org.lwjgl.opengl.GL14.GL_BLEND_DST_RGB),srcA=GL11.glGetInteger(org.lwjgl.opengl.GL14.GL_BLEND_SRC_ALPHA),dstA=GL11.glGetInteger(org.lwjgl.opengl.GL14.GL_BLEND_DST_ALPHA);
        try{
            var mc=Minecraft.getInstance();
            RenderSystem.enableDepthTest();RenderSystem.depthFunc(GL11.GL_LEQUAL);RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(prepared.layer.additive?GL11.GL_ONE:GL11.GL_SRC_ALPHA,prepared.layer.additive?GL11.GL_ONE:GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ZERO,GL11.GL_ONE);
            RenderSystem.setShader(()->spatialShader);RenderSystem.setShaderTexture(0,prepared.texture);
            spatialShader.setSampler("SceneDepth",NativeLensDistortion.worldDepthTexture());
            spatialShader.safeGetUniform("InverseSceneProjection").set(NativeLensDistortion.inverseWorldProjection());
            spatialShader.safeGetUniform("ScreenSize").set((float)mc.getMainRenderTarget().width,(float)mc.getMainRenderTarget().height);
            var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            var s=prepared.sample;float radius=s[1]*scale,height=prepared.layer.rectangle?s[9]*scale:radius,cos=(float)Math.cos(s[2]),sin=(float)Math.sin(s[2]);
            for(float[] v:new float[][]{{-1,1,0,0},{-1,-1,0,1},{1,-1,1,1},{1,1,1,0}})
                b.addVertex(matrix.m30()+radius*v[0]*cos-height*v[1]*sin,matrix.m31()+radius*v[0]*sin+height*v[1]*cos,matrix.m32()).setUv(v[2],v[3]);
            BufferUploader.drawWithShader(b.buildOrThrow());

        }finally{
            RenderSystem.setShader(()->previous);RenderSystem.setShaderTexture(0,texture);
            RenderSystem.depthMask(write);RenderSystem.depthFunc(df);RenderSystem.blendFuncSeparate(src,dst,srcA,dstA);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
        }
    }
    public static float[] sample(Track track,float age) {
        var frames=track.samples;int hi=1;
        while(hi<frames.length-1&&frames[hi][0]<age)hi++;
        var a=frames[hi-1];var b=frames[hi];float f=Math.clamp((age-a[0])/(b[0]-a[0]),0,1);
        var result=new float[a.length];for(int i=0;i<a.length;i++)result[i]=a[i]+(b[i]-a[i])*f;return result;
    }
    private static final String[] PRISM_ROWS={"PrismRow0","PrismRow1","PrismRow2","PrismRow3","PrismRow4","PrismRow5","PrismRow6","PrismRow7"};
    static ResourceLocation directLocation(Texture texture){
        var id=ResourceLocation.parse(texture.texture);
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/"+id.getPath()+".png");
    }
    static NativeMipTexture.Sampler sourceSampler(Texture texture){
        var ref=new NativeLensRenderer.Texture();ref.texture=texture.texture;ref.mips=texture.mips;
        return NativeMipTexture.authored(ref,texture.srgb,texture.lod,1,texture.wrap,21);
    }
    static AbstractTexture residentTexture(ResourceLocation location){
        if(location==null)return null;
        var texture=Minecraft.getInstance().getTextureManager().getTexture(location,null);
        return texture!=null&&PreparedTextureUploads.ready(texture)?texture:null;
    }
    static void maskLayers(ResourceLocation gun,Consumer<Layer> read){
        var profile=profile(gun);if(profile==null)return;
        for(var layer:profile.layers)if(!"third".equals(layer.view)&&!layer.axial&&!layer.source_billboard)read.accept(layer);
    }
    static void directReads(ResourceLocation gun,Consumer<ResourceLocation> read){maskLayers(gun,layer->directReads(layer,read));}
    /** Exactly the direct samplers consumed by bake; trace and moving-mask
     * families are drawn directly by NativeWeaponEffects instead. */
    static void directReads(Layer layer,Consumer<ResourceLocation> read){
        read.accept(directLocation(layer.texture));
        if(layer.core_mode!=0){
            read.accept(directLocation(layer.atlas));
            if(layer.core_mode==3)read.accept(directLocation(layer.distortion));
        }
        if(layer.modulated)read.accept(directLocation(layer.palette_input));
        if(layer.palette!=null&&!layer.prism){read.accept(directLocation(layer.palette));read.accept(directLocation(layer.palette_input));}
        if(layer.prism){read.accept(directLocation(layer.atlas));read.accept(directLocation(layer.palette));}
        if(layer.distorted_flare){read.accept(directLocation(layer.atlas));read.accept(directLocation(layer.distortion));}
        if(layer.smoke){read.accept(directLocation(layer.atlas));if(layer.smoke_mode==2)read.accept(directLocation(layer.distortion));}
    }
    /** Called by the weapon's resident preparation after its direct inputs have
     * uploaded. Initial output storage is final-size RGBA16F, never 1x1 RGBA8. */
    static void prepareTargets(ResourceLocation gun){
        maskLayers(gun,NativeMuzzleFlash::prepareTarget);
        NativeWeaponEffects.maskLayers(gun,NativeMuzzleFlash::prepareTarget);
    }
    private static void prepareTarget(Layer layer){
        if(TARGETS.containsKey(layer))return;
        var texture=residentTexture(directLocation(layer.texture));
        if(texture==null)throw new IllegalStateException("Muzzle source was not resident before target preparation");
        int previous=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try{
            texture.bind();
            int width=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH);
            int height=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT);
            TARGETS.put(layer,new MaskPool(Minecraft.getInstance().getTextureManager(),width,height));
        }finally{GlStateManager._bindTexture(previous);}
    }
    private static void prepare(){
        FRAME.clear();preparedGun=null;
        if(firedGun==null)return;
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level!=firedWorld||shader==null){releaseWorld(firedWorld);return;}
        var id=gun(mc.player.getMainHandItem());if(!firedGun.equals(id)){clearHandMasks();firedGun=null;firedWorld=null;return;}
        var p=profile(id);if(p==null){clearHandMasks();firedGun=null;firedWorld=null;return;}
        float age=(System.nanoTime()-firedAt)*1e-9f;
        float progress=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(1f);
        int aim=Math.clamp(Math.round(progress*10),0,10),variant=Math.floorMod(variation,8);
        boolean active=false,pending=false;
        for(var layer:p.layers){
            if("third".equals(layer.view)||layer.axial||layer.source_billboard)continue;
            float localAge=age-layer.delay;
            var track=layer.aim_steps[aim][variant];
            if(localAge<0){pending=true;continue;}
            if(localAge>=track.lifetime){
                if(!pending)for(var row:layer.aim_steps)if(localAge<row[variant].lifetime){pending=true;break;}
                continue;
            }
            active=true;
            var lease=HAND_MASKS.get(layer);
            if(lease==null){lease=acquireMask(layer);if(lease!=null)HAND_MASKS.put(layer,lease);}
            float[] s=sample(track,localAge);var target=bake(layer,s,lease);
            if(target!=null)FRAME.add(new Prepared(layer,s,target.location));
        }
        if(!active){clearHandMasks();if(!pending){firedGun=null;firedWorld=null;}return;}
        preparedGun=id;preparedShot=firedAt;
    }
    /** Evaluate the source pixel mask offscreen while Iris's world pipeline is
     * inactive; submit that material through its supported spatial hand shader. */
    static ResourceLocation bakeWorld(Layer layer,float[] s,MaskLease lease) {
        var target=shader==null?null:bake(layer,s,lease);return target==null?null:target.location;
    }
    static ResourceLocation residentSourceTexture(Texture texture,boolean nativeSampler){
        if(nativeSampler)return NativeMipTexture.resident(sourceSampler(texture));
        var location=directLocation(texture);return residentTexture(location)==null?null:location;
    }
    /** Existing non-weapon component contract. These consumers own separate
     * preparation lifecycles; weapon draw uses residentSourceTexture instead. */
    static ResourceLocation sourceTexture(Texture texture,boolean nativeSampler){
        if(!nativeSampler)return directLocation(texture);
        var ref=new NativeLensRenderer.Texture();ref.texture=texture.texture;ref.mips=texture.mips;
        return NativeMipTexture.resolve(ref,texture.srgb,texture.lod,1,texture.wrap);
    }
    private static MaskTarget bake(Layer layer,float[] s,MaskLease lease) {
        if(lease==null||lease.target==null)return null;
        var ready=new boolean[]{true};directReads(layer,id->{if(residentTexture(id)==null)ready[0]=false;});
        if(!ready[0])return null;
        if(layer.moving_mask)throw new IllegalArgumentException("Moving-mask source derivatives require direct world rendering");
        var mc=Minecraft.getInstance();
        var previous=RenderSystem.getShader();int texture=RenderSystem.getShaderTexture(0);
        int active=GL11.glGetInteger(org.lwjgl.opengl.GL13.GL_ACTIVE_TEXTURE);
        RenderSystem.activeTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
        int bound=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();
        var mv=RenderSystem.getModelViewStack();mv.pushMatrix();mv.identity();RenderSystem.applyModelViewMatrix();
        int read=GL11.glGetInteger(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER_BINDING),write=GL11.glGetInteger(org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),blend=GL11.glIsEnabled(GL11.GL_BLEND),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),mask=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        try {
            var source=directLocation(layer.texture);
            var target=lease.target;target.bindWrite();
            RenderSystem.disableBlend();RenderSystem.disableDepthTest();RenderSystem.disableCull();RenderSystem.depthMask(false);
            RenderSystem.setProjectionMatrix(new Matrix4f(),VertexSorting.ORTHOGRAPHIC_Z);
            RenderSystem.setShader(()->shader);RenderSystem.setShaderTexture(0,source);
            shader.safeGetUniform("Tint").set(s[3],s[4],s[5]);
            shader.safeGetUniform("AdditiveRect").set(layer.additive?1f:0f,layer.rectangle?s[10]:0f,layer.thermal?s[13]:layer.rectangle?s[11]:0f,layer.uniform_opacity?s[12]:1f);
            shader.safeGetUniform("ThermalPalette").set(layer.prism?4f:layer.distorted_flare?3f:layer.modulated?2f:layer.palette!=null?1f:0f,layer.thermal?s[14]:0f,layer.palette_input_srgb?1f:0f,layer.palette_srgb?1f:0f);
            if(layer.modulated){
                var loc=ResourceLocation.parse(layer.palette_input.texture);
                shader.setSampler("FlameInput",mc.getTextureManager().getTexture(ResourceLocation.fromNamespaceAndPath(loc.getNamespace(),"textures/"+loc.getPath()+".png"),null).getId());
                shader.safeGetUniform("ColorUV").set(s[18],s[19],s[20],s[21]);
            }
            if(layer.palette!=null&&!layer.prism){
                shader.setSampler("FlamePalette",mc.getTextureManager().getTexture(directLocation(layer.palette),null).getId());
                shader.setSampler("FlameInput",mc.getTextureManager().getTexture(directLocation(layer.palette_input),null).getId());
            }
            shader.safeGetUniform("Control").set(s[6],s[7],s[8],layer.axial?s[10]:layer.mask_gamma);
            shader.safeGetUniform("AxialAtlas").set(layer.axial?1f:0f,layer.axial||layer.core_mode!=0?s[9]:0,layer.tile_count,(float)layer.core_mode);
            if(layer.core_mode!=0){
                shader.setSampler("Atlas",residentTexture(directLocation(layer.atlas)).getId());
                if(layer.core_mode==3)shader.setSampler("Distortion",residentTexture(directLocation(layer.distortion)).getId());
                shader.safeGetUniform("AtlasTile").set(layer.tile_scale[0],layer.tile_scale[1],layer.tile_offset[0],layer.tile_offset[1]);
                shader.safeGetUniform("ColorUV").set(s[10],s[11],s[12],s[13]);
                shader.safeGetUniform("SmokeDetail").set(s[14],s[15],s[16],s[17]);
            }
            if(layer.axial)shader.safeGetUniform("AtlasTile").set(layer.tile_scale[0],layer.tile_scale[1],layer.tile_offset[0],layer.tile_offset[1]);
            shader.safeGetUniform("Smoke").set(layer.smoke?Math.max(1,layer.smoke_mode):0f,layer.texture_srgb?1f:0f,layer.smoke?s[9]:0,layer.tile_count);
            if(layer.prism){
                shader.setSampler("Atlas",mc.getTextureManager().getTexture(directLocation(layer.atlas),null).getId());
                shader.setSampler("FlamePalette",mc.getTextureManager().getTexture(directLocation(layer.palette),null).getId());
                for(int i=0;i<8;i++){
                    float[] v=NativeParticleUniforms.evaluate(layer.prism_uniforms[(int)s[17]][i],NativeWeaponEffects.effectTimeSeconds());
                    shader.safeGetUniform(PRISM_ROWS[i]).set(v[0],v[1],v[2],v[3]);
                }
                for(var e:layer.prism_constants.entrySet()){float[] v=e.getValue();shader.safeGetUniform(e.getKey()).set(v[0],v[1],v[2],v[3]);}
                shader.safeGetUniform("PrismParticle").set(s[9],s[10],s[11],s[12]);
            }
            if(layer.distorted_flare){
                shader.setSampler("Atlas",mc.getTextureManager().getTexture(directLocation(layer.atlas),null).getId());
                shader.setSampler("Distortion",mc.getTextureManager().getTexture(directLocation(layer.distortion),null).getId());
                shader.safeGetUniform("SmokeDetail").set(s[9],s[10],layer.distortion_srgb?1f:0f,0);
                shader.safeGetUniform("ColorUV").set(s[11],s[12],s[13],s[14]);
                shader.safeGetUniform("AxialAtlas").set(0,0,s[15],s[16]);
            }
            if(layer.smoke){
                var atlas=ResourceLocation.parse(layer.atlas.texture);
                shader.setSampler("Atlas",mc.getTextureManager().getTexture(ResourceLocation.fromNamespaceAndPath(atlas.getNamespace(),"textures/"+atlas.getPath()+".png"),null).getId());
                shader.safeGetUniform("AtlasTile").set(layer.tile_scale[0],layer.tile_scale[1],layer.tile_offset[0],layer.tile_offset[1]);
                if(layer.smoke_mode==2){
                    var noise=ResourceLocation.parse(layer.distortion.texture);
                    shader.setSampler("Distortion",mc.getTextureManager().getTexture(ResourceLocation.fromNamespaceAndPath(noise.getNamespace(),"textures/"+noise.getPath()+".png"),null).getId());
                    shader.safeGetUniform("SmokeDetail").set(s[10],s[11],layer.distortion_srgb?1f:0f,0);
                    shader.safeGetUniform("ColorUV").set(s[12],s[13],s[14],s[15]);
                }
            }
            var buffer=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            buffer.addVertex(-1,-1,0).setUv(0,0);buffer.addVertex(1,-1,0).setUv(1,0);
            buffer.addVertex(1,1,0).setUv(1,1);buffer.addVertex(-1,1,0).setUv(0,1);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
            return target;
        }finally{
            GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER,read);
            GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER,write);
            RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(projection,sorting);
            RenderSystem.setShader(()->previous);RenderSystem.setShaderTexture(0,texture);
            RenderSystem.activeTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);GlStateManager._bindTexture(bound);RenderSystem.activeTexture(active);
            RenderSystem.depthMask(mask);
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
        }
    }
    static void releaseWorld(Object world){if(firedWorld==world){firedGun=null;firedWorld=null;preparedGun=null;HAND_FLASHES.clear();clearHandMasks();worldProjectionReady=false;}}
}
