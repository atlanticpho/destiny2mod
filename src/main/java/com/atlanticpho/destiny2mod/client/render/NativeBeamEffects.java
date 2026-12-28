package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.network.ServerMessageTracer;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

/** Source beam materials with server-confirmed firing and render-frame geometry.
 * Local continuous-beam aim is a visual prediction; only the server applies hits.
 */
public final class NativeBeamEffects {
    public static final class Layer {
        public String particle;public int mode,node,source_record_vec4s;public String perspective;public float mask_mix,source_lifetime;
        public NativeMuzzleFlash.Texture texture;public NativeMuzzleFlash.Texture[] textures;public Map<String,NativeParticleUniforms.Expression> expressions;public Map<String,NativeParticleUniforms.Expression>[] expression_variants;
        transient NativeBeamUniforms[] uniformPlans;
        transient NativeMipTexture.Sampler[] samplers;
    }
    public static final class Profile {
        public int schema;public String source;public JsonObject source_components;
        public float units_per_metre,refresh_timeout_seconds;
        public boolean projectile_volley;
        public String field_mask_particle;
        public NativeOverloadField field_model;
        transient NativeMipTexture.Sampler fieldMask;
        transient NativePerkParticles.Layer fieldLayer;
        public float volley_seconds;
        public float world_metres_per_source_metre=1;public Layer[] layers;
    }
    private record Key(int shooter,ResourceLocation gun) {}
    private static final class Beam {
        Profile profile;
        ServerMessageTracer shot;
        Vec3 impact;
        double birth,updated;
        int seed;

        boolean expired(double now){
            // A timed discharge has one source duration. Inter-bolt spacing is not a stop event.
            return profile.projectile_volley ? now-birth>=profile.volley_seconds
                : now-updated>profile.refresh_timeout_seconds;
        }
    }
    private static final Map<Key,Beam> BEAMS=new LinkedHashMap<>();
    private static final Map<ResourceLocation,RenderType> TYPES=new HashMap<>();
    private static ShaderInstance shader;private static Object level;private static int serial;
    private static long definitionsGeneration=-1;
    private static final NativeBeamBatch BATCH=new NativeBeamBatch();
    private static RenderLevelStageEvent worldFrame;
    // Refraction needs RGBA8 as well as the late-hand depth snapshot.
    private static final FrameTarget WORLD=new FrameTarget(GL11.GL_RGBA8,GL11.GL_NEAREST);
    private static Object viewportWorld,viewportDemandWorld;
    private static long savedDepthFrame=-1;
    private static final BeamFrameRouting FRAME_ROUTING=new BeamFrameRouting();
    private static Vec3 currentMuzzle;
    private static Key currentCapture;
    public record FrameRoutingMetrics(long capturesBeforeWorld,long capturesAfterWorld,long currentDepthDraws,long savedDepthDraws,long uniqueEarlyCaptureFrames,long uniqueLateCaptureFrames,long capturedFramesExpiredAtWorldStage) {}
    private static long earlyCaptures,lateCaptures,currentDepthDraws,savedDepthDraws,uniqueEarlyCaptures,uniqueLateCaptures,expiredCaptureFrames;
    public static FrameRoutingMetrics frameRoutingMetrics(){return new FrameRoutingMetrics(earlyCaptures,lateCaptures,currentDepthDraws,savedDepthDraws,uniqueEarlyCaptures,uniqueLateCaptures,expiredCaptureFrames);}
    public record BatchMetrics(long geometryUploads,long uploadedVertices,long parameterUploads,long uniformEvaluations,long invariantCacheHits) {}
    public static BatchMetrics batchMetrics(){return new BatchMetrics(BATCH.uploads,BATCH.uploadedVertices,BATCH.parameterUploads,NativeBeamUniforms.evaluations,NativeBeamUniforms.cacheHits);}
    private static final RenderStateShard.TransparencyStateShard ADD=new RenderStateShard.TransparencyStateShard("native_beam_add",()->{
        RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE,GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE);
    },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    private NativeBeamEffects(){}
    static void shutdown(){BATCH.close();}
    static void register(RegisterShadersEvent e)throws IOException {
        BEAMS.clear();TYPES.clear();shader=null;
        BATCH.reset();
        releaseViewport();
        e.registerShader(new ShaderInstance(e.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_projectile_beam_batch"),DefaultVertexFormat.NEW_ENTITY),s->shader=s);
    }
    static void releaseViewport(){
        worldFrame=null;viewportWorld=viewportDemandWorld=null;savedDepthFrame=-1;
        WORLD.close();
    }
    private static void changed(){
        var mc=Minecraft.getInstance();
        if(level!=mc.level){level=mc.level;BEAMS.clear();}
        long generation=NativeWeaponEffectDefinitions.generation();
        if(definitionsGeneration!=generation){definitionsGeneration=generation;BEAMS.clear();}
    }
    public static Profile profile(ResourceLocation gun){
        changed();return NativeWeaponEffectDefinitions.beam(gun);
    }
    /** The original primary slot is layer.texture, even if textures[0] differs. */
    static void mipReads(ResourceLocation gun,Consumer<NativeMipTexture.Sampler> out){
        var profile=NativeWeaponEffectDefinitions.beam(gun);if(profile==null)return;
        for(var layer:profile.layers)for(var sampler:layer.samplers)out.accept(sampler);
        if(profile.field_model!=null){
            for(var sampler:profile.fieldLayer.samplers)out.accept(sampler);
            if(profile.field_model.secondary!=null)for(var work:profile.field_model.secondary)
                for(var sampler:work.layer.samplers)out.accept(sampler);
        }
    }
    /** A real carried/displayed weapon or confirmed packet owns demand. Static
     * image residency can survive a world; the scene-depth attachment cannot. */
    static void requestViewport(ResourceLocation gun){
        if(NativeWeaponEffectDefinitions.beam(gun)!=null)viewportDemandWorld=Minecraft.getInstance().level;
    }
    /** RenderFrame.Pre resource phase. Resize work belongs to the viewport
     * lifecycle, never to a beam draw or to a synthetic capture. */
    static void prepareViewport(){
        var mc=Minecraft.getInstance();var world=mc.level;var main=mc.getMainRenderTarget();
        boolean changed=viewportWorld!=world,needed=world!=null&&viewportDemandWorld==world;
        if(!changed&&(!needed||WORLD.matches(main.width,main.height,true,main.isStencilEnabled())))return;
        if(WORLD.current()==null&&!needed){viewportWorld=world;return;}
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int texture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST);float[] clearColor=new float[4];GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE,clearColor);
        double clearDepth=GL11.glGetDouble(GL11.GL_DEPTH_CLEAR_VALUE);
        try{
            if(changed){viewportWorld=world;savedDepthFrame=-1;WORLD.close();}
            if(needed&&main.width>0&&main.height>0){
                WORLD.get(main.width,main.height,true,main.isStencilEnabled());
            }
        }finally{
            FrameTarget.restore(read,draw);
            GlStateManager._bindTexture(texture);RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            RenderSystem.clearColor(clearColor[0],clearColor[1],clearColor[2],clearColor[3]);GlStateManager._clearDepth(clearDepth);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
        }
    }
    // The existing depth snapshot owns a separate color attachment. Refraction
    // copies only color from the active world pass, leaving saved depth intact.
    static int refractionColor(){
        if(!viewportReady())return -1;
        return WORLD.copyDrawColor();
    }
    private static boolean viewportReady(){
        var mc=Minecraft.getInstance();var target=mc.getMainRenderTarget();
        return viewportWorld==mc.level&&WORLD.matches(target.width,target.height,true,target.isStencilEnabled());
    }
    /** Match the source profile to the actual shot transport. Each volley bolt refreshes one ribbon. */
    public static boolean add(ServerMessageTracer shot){
        var mc=Minecraft.getInstance();var p=profile(shot.gunId());
        if(p==null||mc.level==null||p.projectile_volley!=(shot.speed()>0))return false;
        if(!Double.isFinite(shot.maxDist())||shot.maxDist()<=0||!Double.isFinite(shot.origin().lengthSqr())||!Double.isFinite(shot.dir().lengthSqr())||shot.dir().lengthSqr()<1e-12)return false;
        WeaponResourcePreparation.requestEffects(shot.gunId());
        double now=mc.level.getGameTime()/20.;var key=new Key(shot.shooterId(),shot.gunId());var beam=BEAMS.get(key);
        if(beam==null||beam.expired(now)){
            beam=new Beam();beam.profile=p;
            // Messages may precede the client's tick. Start the visual envelope at presentation.
            beam.birth=p.projectile_volley?Double.NaN:now;
            beam.seed=Math.floorMod(++serial,8);BEAMS.put(key,beam);
        }
        if(p.projectile_volley){
            beam.impact=shot.origin().add(shot.dir().normalize().scale(shot.maxDist()));
            if(mc.level.getEntity(shot.shooterId()) instanceof net.minecraft.world.entity.LivingEntity shooter)
                beam.impact=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.trace(shooter,shot.origin(),beam.impact).getLocation();
        }
        beam.shot=shot;beam.updated=now;while(BEAMS.size()>64)BEAMS.remove(BEAMS.keySet().iterator().next());return true;
    }
    public static int activeCount(ResourceLocation gun){changed();return (int)BEAMS.entrySet().stream().filter(e->e.getKey().gun.equals(gun)).count();}
    private static float channel(net.minecraft.world.entity.Entity owner,ResourceLocation gun,String key,float mcValue){
        if(!(owner instanceof net.minecraft.world.entity.LivingEntity living))return mcValue;
        var event=new com.atlanticpho.destiny2mod.api.event.client.SourceEffectChannelEvent(living,gun,key);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        return event.isBound()?event.getValue():mcValue;
    }
    private static boolean stillHeld(Key key){var entity=Minecraft.getInstance().level.getEntity(key.shooter);if(!(entity instanceof net.minecraft.world.entity.LivingEntity living))return false;var stack=living.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);return gun!=null&&key.gun.equals(gun.getGunId(stack));}
    private static RenderType type(ResourceLocation texture){return TYPES.computeIfAbsent(texture,id->RenderType.create("native_six_vector_beam",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.QUADS,256,false,true,RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(()->shader)).setTextureState(new RenderStateShard.TextureStateShard(id,true,true)).setTransparencyState(ADD).setCullState(RenderStateShard.NO_CULL).setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE).setOutputState(RenderStateShard.MAIN_TARGET).createCompositeState(false)));}
    static void beginFrame(){FRAME_ROUTING.begin();worldFrame=null;currentCapture=null;currentMuzzle=null;savedDepthFrame=-1;}
    /** Vanilla reaches this before the hand; Iris reaches it after the hand and
     * final composite. In Iris the main depth is still the actual shared scene
     * depth, including the hand, and must never be cleared by this effect.
     */
    static void render(RenderLevelStageEvent event){
        changed();var mc=Minecraft.getInstance();if(mc.level==null||shader==null)return;
        double now=(mc.level.getGameTime()+(double)event.getPartialTick().getGameTimeDeltaPartialTick(false))/20.;
        BEAMS.entrySet().removeIf(e->{
            var beam=e.getValue();
            if(Double.isNaN(beam.birth))beam.birth=now;
            boolean expired=beam.expired(now);
            if(expired&&e.getKey().equals(currentCapture))expiredCaptureFrames++;
            return expired||!stillHeld(e.getKey());
        });if(BEAMS.isEmpty())return;
        worldFrame=event;FRAME_ROUTING.worldReady();
        if(currentCapture==null&&mc.player!=null&&mc.getCameraEntity()==mc.player&&mc.options.getCameraType().isFirstPerson()&&BEAMS.keySet().stream().anyMatch(k->k.shooter==mc.player.getId())&&viewportReady()){
            int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
            try{
                WORLD.current().copyDepthFrom(mc.getMainRenderTarget());savedDepthFrame=FRAME_ROUTING.frame();
            }finally{FrameTarget.restore(read,draw);}
        }
        renderFrame(event,false,null);
        drawCapturedFirstPerson();
    }
    /** Called by the actual animated muzzle capture before this frame's gun draw.
     * A hand rendered early by Iris is retained for this frame's AFTER_LEVEL.
     * A vanilla hand rendered late uses the saved pre-hand world depth.
     */
    static void renderCapturedFirstPerson(int shooter,ResourceLocation gun,Vec3 muzzle){
        var mc=Minecraft.getInstance();var key=new Key(shooter,gun);
        if(mc.player==null||mc.player.getId()!=shooter||!BEAMS.containsKey(key))return;
        currentCapture=key;currentMuzzle=muzzle;
        boolean unique=FRAME_ROUTING.captureFrame()!=FRAME_ROUTING.frame();
        if(worldFrame==null){earlyCaptures++;if(unique)uniqueEarlyCaptures++;}
        else {lateCaptures++;if(unique)uniqueLateCaptures++;}
        FRAME_ROUTING.capture();drawCapturedFirstPerson();
    }
    private static void drawCapturedFirstPerson(){
        var mc=Minecraft.getInstance();var frame=worldFrame;
        if(frame==null||currentCapture==null||currentMuzzle==null||!BEAMS.containsKey(currentCapture))return;
        var route=FRAME_ROUTING.claim(savedDepthFrame==FRAME_ROUTING.frame()&&viewportReady());if(route==BeamFrameRouting.Route.WAIT)return;
        mc.renderBuffers().bufferSource().endBatch();
        if(route==BeamFrameRouting.Route.CURRENT_SCENE_DEPTH){
            // Iris already drew this frame's gun and finalized the color pass.
            // Its render targets share the main depth texture. Draw with that
            // existing depth so the completed hand and terrain both occlude.
            currentDepthDraws++;renderFrame(frame,true,currentMuzzle);return;
        }
        savedDepthDraws++;
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        boolean depthWrite=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        try{
            var source=WORLD.current();
            FrameTarget.blit(source.frameBufferId,draw,source.width,source.height,GL11.GL_DEPTH_BUFFER_BIT);
            renderFrame(frame,true,currentMuzzle);
        }finally{
            FrameTarget.restore(read,draw);
            RenderSystem.depthMask(true);RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT,Minecraft.ON_OSX);RenderSystem.depthMask(depthWrite);
        }
    }
    private static void renderFrame(RenderLevelStageEvent event,boolean firstOnly,Vec3 capturedMuzzle){
        var mc=Minecraft.getInstance();double partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now=(mc.level.getGameTime()+partial)/20.;
        var eye=event.getCamera().getPosition();var pose=new PoseStack();pose.translate(-eye.x,-eye.y,-eye.z);
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();var mv=RenderSystem.getModelViewStack();mv.pushMatrix().identity().mul(event.getModelViewMatrix());RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()),VertexSorting.DISTANCE_TO_ORIGIN);
        try{
            // Resolve other users of the shared buffer before direct VBO draws,
            // matching the old first source RenderType switch and layer order.
            mc.renderBuffers().bufferSource().endBatch();int budget=512;
            BATCH.begin(pose.last().pose());
            Vec3[] q=new Vec3[4];
            for(var entry:BEAMS.entrySet()){
                var beam=entry.getValue();
                var shot=beam.shot;
                boolean local=mc.player!=null&&shot.shooterId()==mc.player.getId();
                boolean first=local&&mc.getCameraEntity()==mc.player&&mc.options.getCameraType().isFirstPerson();
                if(first!=firstOnly)continue;
                if(first&&!entry.getKey().equals(currentCapture))continue;
                var b=shot.origin().add(shot.dir().normalize().scale(shot.maxDist()));
                var packetEndpoint=b;
                var socket=first?capturedMuzzle:NativeWeaponEffects.beamMuzzle(shot.shooterId(),shot.gunId(),false);
                var a=socket==null?shot.origin():socket;
                var owner=mc.level.getEntity(shot.shooterId());Vec3 liveTarget=null,aimEye=null,aimForward=null;
                // A launched bolt retains the packet bearing even during camera recoil.
                if(beam.profile.projectile_volley)b=beam.impact;
                else if(local&&owner instanceof net.minecraft.world.entity.LivingEntity living){
                    aimEye=first?eye:living.getEyePosition((float)partial);
                    aimForward=first?ProjectileVisualGeometry.frameForward(event.getProjectionMatrix(),event.getModelViewMatrix(),new Vec3(event.getCamera().getLookVector())):living.getViewVector((float)partial);
                    double range=com.atlanticpho.destiny2mod.item.GunDataAccess.range(living.getMainHandItem());
                    liveTarget=ProjectileVisualGeometry.frameTarget(aimEye,aimForward,range);
                    var aimHit=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.trace(living,aimEye,liveTarget);
                    b=aimHit.getLocation();
                    // A camera in front of cover cannot launch the visual beam through it.
                    var clearance=com.atlanticpho.destiny2mod.combat.WeaponShotGeometry.trace(living,aimEye,a);
                    if(clearance.getType()!=net.minecraft.world.phys.HitResult.Type.MISS)a=clearance.getLocation();
                }
                var difference=b.subtract(a);if(difference.lengthSqr()<1e-10)continue;
                var authoritativeEndpoint=b;double unclippedDistance=difference.length();var unclippedAxis=difference.scale(1/unclippedDistance);
                // Remote rays retain packet endpoints. Local rays predict only
                // their presentation, and never apply damage or change packets.
                var obstruction=mc.level.clip(new net.minecraft.world.level.ClipContext(a,b,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,owner));
                if(obstruction.getType()!=net.minecraft.world.phys.HitResult.Type.MISS)b=obstruction.getLocation();
                difference=b.subtract(a);double distance=difference.length();if(distance<1e-5)continue;

                // Source VS transforms each center with cb1, then expands the
                // normalized world-space side by width CB. Rig conversion is
                // already finished and must not scale this world-space width.
                var axis=difference.scale(1/distance);float scale=beam.profile.world_metres_per_source_metre;
                // The original strip supplies endpoint positions in its six
                // vectors. MC supplies the confirmed straight collision ray.
                var side=ProjectileVisualGeometry.ribbonSide(eye,a,b);
                float aim=local?com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress((float)partial):mc.level.getEntity(shot.shooterId()) instanceof net.minecraft.world.entity.LivingEntity living?com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(living).getSynAimingProgress():0;
                float length=(float)(distance/scale),clock=(float)(now%28800),age=beam.profile.projectile_volley
                    ?(float)Math.clamp((now-beam.birth)/beam.profile.volley_seconds,0.,1.)
                    :(float)((now-beam.birth)%1);
                if(beam.profile.projectile_volley)age=channel(owner,shot.gunId(),"4DB8E27D",age);
                int segments=Math.clamp((int)Math.ceil(length/.5),2,96);
                for(var l:beam.profile.layers){
                    if(!l.perspective.equals(first?"first_person":"third_person"))continue;
                    float prism=l.mode==4?channel(owner,shot.gunId(),"9F03B41A",Float.NaN):0;
                    if(l.mode==4&&!(prism>0))continue;
                    var uniforms=l.uniformPlans[l.expression_variants==null?0:beam.seed];
                    uniforms.begin(clock,aim,age,length);
                    boolean firstPrism=l.mode==4;
                if(firstPrism)uniforms.prism(prism);
                int lastBoundary=-1;double previousWidth=0;
                    for(int segment=0;segment<segments&&budget>0;segment++){
                    float start=(float)segment/segments,end=(float)(segment+1)/segments;
                    float middle=(start+end)*.5f;
                    var tint=uniforms.value(NativeBeamUniforms.COLOR,middle);
                    float bias=uniforms.value(NativeBeamUniforms.BIAS,middle)[0],gain=uniforms.value(NativeBeamUniforms.GAIN,middle)[0],intensity=uniforms.value(NativeBeamUniforms.INTENSITY,middle)[0];if(intensity<=0)continue;
                    var uv=uniforms.value(NativeBeamUniforms.UV,middle);
                    double sourceWa=lastBoundary==segment?previousWidth:Math.max(0,uniforms.value(NativeBeamUniforms.WIDTH,start)[0]),wa=sourceWa*scale;
                    double sourceWb=Math.max(0,uniforms.value(NativeBeamUniforms.WIDTH,end)[0]),wb=sourceWb*scale;
                    previousWidth=sourceWb;lastBoundary=segment+1;
                    if(wa<=0&&wb<=0)continue;
                    var pa=a.lerp(b,start);var pb=a.lerp(b,end);
                    var da=side.scale(wa);var db=side.scale(wb);
                    q[0]=pa.subtract(da);q[1]=pa.add(da);q[2]=pb.add(db);q[3]=pb.subtract(db);

                    var mask=l.mode>0?uniforms.value(NativeBeamUniforms.MASK_UV,middle):null;
                    float visible=l.mode==2?uniforms.value(NativeBeamUniforms.VISIBILITY,middle)[0]:1f;
                    float phase=l.mode==2?uniforms.value(NativeBeamUniforms.PHASE,middle)[0]:
                        l.mode==3?uniforms.value(NativeBeamUniforms.DISTORTION,middle)[0]:0f;
                    int state=BATCH.segment(l,scale,tint,visible,bias,gain,intensity,uv,mask,phase,firstPrism?uniforms:null);
                    firstPrism=false;
                    BATCH.quad(q,length*start,length*end,state);
                    budget--;
                    }
                }
            }
            BATCH.finish();
            for(int batch=0;batch<BATCH.size();batch++)renderBatch(BATCH.get(batch));
        }finally{mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(projection,sorting);}
    }

    private static void renderBatch(NativeBeamBatch.Draw draw){
        var mc=Minecraft.getInstance();var l=draw.layer;
        var source=NativeMipTexture.resident(l.samplers[0]);
        if(NativeMuzzleFlash.residentTexture(source)==null)return;
        var mask=l.mode>0?NativeMipTexture.resident(l.samplers[1]):null;
        var palette=l.mode>=2?NativeMipTexture.resident(l.samplers[2]):null;
        var maskTexture=NativeMuzzleFlash.residentTexture(mask);
        var paletteTexture=NativeMuzzleFlash.residentTexture(palette);
        if(l.mode>0&&maskTexture==null||l.mode>=2&&paletteTexture==null)return;
        shader.safeGetUniform("SourceScale").set(draw.scale);shader.safeGetUniform("MaskMix").set(l.mask_mix);
        shader.safeGetUniform("Mode").set((float)l.mode);
        if(l.mode>0)shader.setSampler("SourceMask",maskTexture.getId());
        if(l.mode>=2){
            shader.safeGetUniform("PaletteMaxLod").set((float)(l.textures[2].mips.length-1));
            shader.setSampler("SourcePalette",paletteTexture.getId());
        }
        if(l.mode==4){
            var detail=NativeMuzzleFlash.residentTexture(NativeMipTexture.resident(l.samplers[3]));
            if(detail==null)return;
            shader.setSampler("PrismDetail",detail.getId());
            for(int i=0;i<draw.prism.length;i++){
                float[] v=draw.prism[i];
                shader.safeGetUniform(NativeBeamUniforms.PRISM_SLOTS[i]).set(v[0],v[1],v[2],v[3]);
            }
        }
        draw.render(type(source),shader,BATCH.texture());
    }
}
