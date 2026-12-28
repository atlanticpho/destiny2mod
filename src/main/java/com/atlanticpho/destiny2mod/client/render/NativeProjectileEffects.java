package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import com.atlanticpho.destiny2mod.network.ServerMessageTracer;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.util.function.Consumer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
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
import org.joml.Vector3f;
import java.io.IOException;
import java.util.*;

/** Source-owned original VFX. Entity motion and 20 Hz births are MC adapters.
 * World samples are immutable: no hand socket or camera offset can move a tail.
 * This does not execute the native effect-sequence scheduler or impact branches.
 */
public final class NativeProjectileEffects {
    private static final Vec3 AXIS_UP=new Vec3(0,1,0), AXIS_RIGHT=new Vec3(1,0,0);
    public static final class Layer implements Cloneable {
        public String[] blocks;
        ProjectileFlightLayer.Chain[] nativeChains;
        ProjectileFlightLayer.Mesh meshInput;
        transient ProjectileFlightLayer.Quad quad;
        private Layer rebind(ResourceManager manager,Map<ResourceLocation,BlockTexture> cache)throws IOException{
            if(blocks==null&&nativeChains==null)return this;
            try{
                Layer next=(Layer)super.clone();
                next.bindSamplers(manager,cache);
                return next;
            }catch(CloneNotSupportedException impossible){throw new AssertionError(impossible);}
        }
        private void bindSamplers(ResourceManager manager,Map<ResourceLocation,BlockTexture> cache)throws IOException{
            if(nativeChains!=null){
                if(mode<29||mode>33||nativeChains.length!=(mode==33?2:1)||textures.length!=0||
                   blocks!=null||(meshInput!=null)!=(mode==31))throw new IOException("Invalid BC flight bindings");
                if(meshInput!=null)quad=meshInput.prepare(manager);
                samplers=new NativeMipTexture.Sampler[nativeChains.length];
                samplerLocations=new ResourceLocation[nativeChains.length];
                for(int i=0;i<samplers.length;i++){
                    samplers[i]=nativeChains[i].prepare(manager,cache);
                    samplerLocations[i]=NativeMipTexture.location(samplers[i]);
                }
                return;
            }
            if(mode>=29)throw new IOException("Missing native flight textures");
            if(blocks!=null&&blocks.length!=textures.length)throw new IOException("Projectile block bindings");
            samplers=new NativeMipTexture.Sampler[textures.length];
            samplerLocations=new ResourceLocation[textures.length];
            for(int i=0;i<textures.length;i++){
                var t=textures[i];
                var ref=new NativeLensRenderer.Texture();ref.texture=t.texture;ref.mips=t.mips;
                int filter=mode==11||mode==15&&i==1?20:mode==27?85:21;
                var sampler=NativeMipTexture.authored(ref,t.srgb,t.lod,mode==27?4:1,t.wrap,filter);
                if(blocks!=null&&blocks[i]!=null)
                    sampler=sampler.blockResource(manager,cache,ResourceLocation.parse(blocks[i]),t.width,t.height);
                samplers[i]=sampler;
                samplerLocations[i]=NativeMipTexture.location(sampler);
            }
        }
        public int mode,node;public float mask_exponent,angle_start,angle_span;
        public float[] atlas_scale,atlas_offset;public float atlas_count;
        public float source_uv_scale;public boolean source_distance_fade,source_angular_fade;
        public boolean source_linear_head_fade;
        public int source_radial_slices;
        public boolean source_birth_angles_required,source_normalized_age,source_age_gate_in_samples;
        public float source_age_cutoff;
        public int source_trail_record_vectors,source_birth_angles_descriptor;
        public int source_geometry_mode,source_spatial_fraction_descriptor;
        public float[][] source_spatial_points;
        public SourceDrawStrength source_particle77;
        public float source_emitter_duration;
        public NativeParticleUniforms.Expression source_emitter_uv_expression;
        public OptionalQualification source_optional_qualification;
        public float[] source_palette_tint_a,source_palette_tint_b,source_palette_parameters;
        private transient double[] radialCos,radialSin;
        public NativeMuzzleFlash.Texture[] textures;public Track[] variants;
        private transient NativeMipTexture.Sampler[] samplers;
        private transient ResourceLocation[] samplerLocations;
    }
    public static final class SourceDrawStrength {
        public float value;public String sequence;public int work_index;
        public boolean independent_from_record2_w_age_gate;
        public boolean independent_from_age_gate;
    }
    /** Retained source eligibility, distinct from a false/zero runtime value.
     * An unbound publisher never admits the optional layer into active layers. */
    public static final class OptionalQualification {
        public String status,branch,namespace,key;
        public JsonObject alpha_expression;
        public boolean missing_value_is_not_zero;
    }
    public static final class Track { public float lifetime;public float[][] samples,position_samples,extra_samples;public NativeParticleUniforms.Expression[] uniform_expressions;public float[] source_visibility_distance; }
    public static final class Profile {
        public int schema;public String source,source_entity;public float units_per_metre,emission_interval;public Layer[] layers;public transient Layer[] optional_source_layers;
        private transient NativeProjectileBirthFrame birthFrameBuilder;
        private transient float[] activeLifetime;
        void prepareLifetimes(){
            activeLifetime=new float[8];
            for(var layer:layers){
                float longest=0;
                if(layer.mode>=29&&layer.mode<=31)
                    for(var variant:layer.variants)longest=Math.max(longest,variant.lifetime);
                for(int i=0;i<activeLifetime.length;i++)
                    activeLifetime[i]=Math.max(activeLifetime[i],Math.max(longest,layer.variants[i].lifetime));
            }
        }
    }
    record Point(Vec3 position,double birth,double distance,Vec3 direction,boolean terminal) {}
    static final class Path {
        Profile profile;ResourceLocation gun;final List<Point> points=new ArrayList<>();
        Vec3 last;Vec3 direction=new Vec3(0,0,1);double time,lastSeen,travelled,emitterBirth;int seed;
        ServerMessageTracer tracer;double tracerBirth;
        boolean finished,attached;
        long nextBirth;
        private double retention;
        private long secondaryGeneration=Long.MIN_VALUE;
        double lifetime(){
            long generation=NativeWeaponEffectDefinitions.generation();
            if(secondaryGeneration!=generation){
                var secondary=NativeWeaponEffectDefinitions.perk(gun);
                retention=Math.max(profile.activeLifetime[seed],secondary==null?0:secondary.flightSeconds);
                secondaryGeneration=generation;
            }
            return retention;
        }
        void prune(double now,double keep){
            int first=0;
            while(first+1<points.size()&&now-points.get(first+1).birth>keep)first++;
            if(first==1)points.removeFirst();
            else if(first>1)points.subList(0,first).clear();
        }
        // The straight MC trajectory keeps its initial owner orientation.
        // Source steering/factory lifecycle is separate; never derive this
        // frame again from the camera or once per ribbon quad.
        NativeProjectileBirthFrame.Frame birthFrame;
    }
    private static final Gson PROFILE_GSON = ResourceNumbers.arrays(new com.google.gson.GsonBuilder()).create();
    record Definitions(Map<ResourceLocation,Profile> profiles, Map<ResourceLocation,String> rejected,
                       Set<ResourceLocation> installed) {
        Definitions(Map<ResourceLocation,Profile> profiles, Map<ResourceLocation,String> rejected) {
            this(profiles, rejected, Set.of());
        }
        Definitions {
            profiles=Map.copyOf(profiles);
            rejected=Map.copyOf(rejected);
            installed=Set.copyOf(installed);
        }
    }

    // Only validated CPU layer tables are shared. Path, texture and birth state
    // remain owned by the new publication / individual projectile.
    private static Profile rebind(Profile old,ResourceManager manager,Map<ResourceLocation,BlockTexture> cache) throws IOException {
        var p=new Profile();
        p.schema=old.schema;
        p.source=old.source;
        p.source_entity=old.source_entity;
        p.units_per_metre=old.units_per_metre;
        p.emission_interval=old.emission_interval;
        p.layers=old.layers.clone();
        for(int i=0;i<p.layers.length;i++)p.layers[i]=p.layers[i].rebind(manager,cache);

        p.activeLifetime=old.activeLifetime;
        if(old.birthFrameBuilder!=null)p.birthFrameBuilder=NativeProjectileBirthFrame.load();
        return p;
    }
    private record Published(Definitions definitions,long generation) {}
    private static volatile Published current=new Published(new Definitions(Map.of(),Map.of()),0);
    /** CPU parsing, consistency checks and native builder preparation belong
     * to a real resource generation, independent of shader/world sessions. */
    public static final SimplePreparableReloadListener<?> DEFINITIONS=new SimplePreparableReloadListener<Definitions>() {
        @Override protected Definitions prepare(ResourceManager manager,ProfilerFiller profiler){return prepareProfiles(manager);}
        @Override protected void apply(Definitions prepared,ResourceManager manager,ProfilerFiller profiler){publish(prepared);}
    };
    private static final Map<Integer,Path> PATHS=new LinkedHashMap<>();
    private static final Map<ResourceLocation,RenderType> TYPES=new HashMap<>();
    private static net.minecraft.client.multiplayer.ClientLevel world;private static int serial;
    private static ShaderInstance shader;
    private static final NativeProjectileBatch BATCH=new NativeProjectileBatch();
    private static final NativeProjectileGeometry GEOMETRY=new NativeProjectileGeometry();
    private static final IdentityHashMap<Track,float[][]> FRAME_EXPRESSIONS=new IdentityHashMap<>();
    private static final float[] SAMPLE=new float[20],END_SAMPLE=new float[20],MOTION=new float[5],EXTRA=new float[9];
    private static final String[] PALETTE_UNIFORMS={"PaletteUV0","PaletteUV1","PaletteUV2","PaletteUV3","PaletteUV4","PaletteUV5",
        "PaletteBlend","PaletteRadial","PaletteThreshold","PaletteNoise","PaletteTintControl"};
    public static long renderedBillboards,renderedRibbonSegments,acceptedEntityPaths,acceptedTracerPaths;
    /** Actual submitted geometry, including each subdivided ribbon quad. Legacy
     * renderedRibbonSegments above continues to count source birth/layer draws. */
    /** Mode13 keeps one budgeted source birth and its actual expanded quads
     * distinct. These are CPU submissions, not pixel/visual acceptance. */
    public static long stretchedBirthSubmissions,stretchedQuadSubmissions;
    /** Admission diagnostics: a bounded renderer must not hide saturation as
     * a performance win. Reaching the budget is not proof of dropped births. */
    public static long pathEvictions,particleBudgetReachedFrames;
    public static int lastFrameSubmittedBirths;
    public static int geometryScratchCapacity(){return GEOMETRY.capacity();}
    private static final RenderStateShard.TransparencyStateShard PREMULTIPLIED=new RenderStateShard.TransparencyStateShard("source_projectile_premultiplied",()->{
        RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,GlStateManager.SourceFactor.ONE,GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    },()->{RenderSystem.disableBlend();RenderSystem.defaultBlendFunc();});
    private NativeProjectileEffects(){}
    static void shutdown(){BATCH.close();}
    static void register(RegisterShadersEvent event)throws IOException {
        PATHS.clear();TYPES.clear();shader=null;BATCH.reset();
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.withDefaultNamespace("d2_projectile_batch"),DefaultVertexFormat.NEW_ENTITY),s->shader=s);
        NativeProjectileHdr.register(event);
    }
    private static void changed(){
        var mc=Minecraft.getInstance();if(world!=mc.level){world=mc.level;PATHS.clear();}
    }
    public static Profile profile(ResourceLocation gun){return gun==null?null:current.definitions.profiles.get(gun);}
    static long generation(){return current.generation;}
    // Layer bindings, births and frame evaluation stay independent. Only the
    // validated, read-only curve data is shared across tracks and weapons.
    private static final class CurvePool {
        private record Samples(float[][] rows) {
            @Override public int hashCode(){return Arrays.deepHashCode(rows);}
            @Override public boolean equals(Object other){
                return other instanceof Samples key && Arrays.deepEquals(rows,key.rows);
            }
        }
        private final Map<Samples,float[][]> tables=new HashMap<>();
        private float[][] share(float[][] rows){
            if(rows==null)return null;
            var existing=tables.putIfAbsent(new Samples(rows),rows);
            return existing==null?rows:existing;
        }
        void prepare(Layer layer){
            for(var track:layer.variants){
                track.samples=share(track.samples);
                track.position_samples=share(track.position_samples);
                track.extra_samples=share(track.extra_samples);
            }
        }
    }
    static Definitions prepareProfiles(ResourceManager manager){
        var curves=new CurvePool();
        var blocks=new HashMap<ResourceLocation,BlockTexture>();
        var profiles=new LinkedHashMap<ResourceLocation,Profile>();var rejected=new LinkedHashMap<ResourceLocation,String>();
        var previous=current.definitions;
        var inputs=new HashSet<ResourceLocation>();
        String prefix="native/",suffix="_projectile_effects.json";
        for(var entry:NativeResourceIndex.json(manager,id->id.getPath().endsWith(suffix)).entrySet()){
            var source=entry.getKey();var path=source.getPath();
            var gun=ResourceLocation.fromNamespaceAndPath(source.getNamespace(),path.substring(prefix.length(),path.length()-suffix.length()));
            try {
                boolean fixed=ModelBlocks.installed(entry.getValue());
                if(fixed&&previous.installed.contains(gun)){
                        profiles.put(gun,rebind(previous.profiles.get(gun),manager,blocks));
                    inputs.add(gun);
                        continue;
                    }
                try(var reader=entry.getValue().openAsReader()){
                    var profile=readProfile(reader,manager,blocks);
                    for(var layer:profile.layers)curves.prepare(layer);

                    if(fixed)inputs.add(gun);
                    profiles.put(gun,profile);
                }
            }catch(Exception error){
                rejected.put(source,error.toString());
                Destiny2Mod.LOGGER.warn("Invalid original projectile VFX {}",gun,error);
            }
        }
        return new Definitions(profiles,rejected,inputs);
    }
    static void publish(Definitions definitions){
        current=new Published(definitions,current.generation+1);
        PATHS.clear();TYPES.clear();
        Destiny2Mod.LOGGER.info("[NativeProjectileEffects] profiles={}, rejected_optional={}",definitions.profiles.size(),definitions.rejected.size());
    }
    static Profile readProfile(Reader reader,ResourceManager manager)throws IOException{
        return readProfile(reader,manager,new HashMap<>());
    }
    private static Profile readProfile(Reader reader,ResourceManager manager,Map<ResourceLocation,BlockTexture> blocks)throws IOException{
        var p=PROFILE_GSON.fromJson(reader,Profile.class);
        prepareLayers(p,p.layers,manager,blocks);

        p.prepareLifetimes();
        return p;
    }

    private static void prepareLayers(Profile p,Layer[] layers,ResourceManager manager,Map<ResourceLocation,BlockTexture> blocks)throws IOException{
        for(var l:layers){
            if((l.mode==12||l.mode==15)&&p.birthFrameBuilder==null)p.birthFrameBuilder=NativeProjectileBirthFrame.load();
            if(l.mode==11||l.mode==12||l.mode==15){l.radialCos=new double[l.source_radial_slices];l.radialSin=new double[l.source_radial_slices];
                for(int i=0;i<l.source_radial_slices;i++){float fraction=(float)i*(1f/(float)l.source_radial_slices);float half=fraction*3.14100003f;
                    l.radialCos[i]=Math.cos(2*half);l.radialSin[i]=Math.sin(2*half);}}
            l.bindSamplers(manager,blocks);
        }
    }
    /** Every current native projectile slot samples its authored mip object;
     * no direct SimpleTexture is consumed by this renderer. */
    static void directReads(ResourceLocation gun,Consumer<ResourceLocation> read){}
    static void mipReads(ResourceLocation gun,Consumer<NativeMipTexture.Sampler> read){
        var profile=profile(gun);if(profile==null)return;
        for(var layer:profile.layers)for(var sampler:layer.samplers)read.accept(sampler);
    }
    /** True only when a decoded original profile actually replaces the fallback. */
    public static boolean addTracer(ServerMessageTracer shot){
        var p=profile(shot.gunId());var mc=Minecraft.getInstance();if(p==null||mc.level==null||!Float.isFinite(shot.speed())||shot.speed()<=0)return false;
        changed();WeaponResourcePreparation.requestEffects(shot.gunId());
        var path=new Path();path.profile=p;path.gun=shot.gunId();path.seed=Math.floorMod(++serial,8);path.tracer=shot;
        path.direction=shot.dir().normalize();
        if(p.birthFrameBuilder!=null)path.birthFrame=p.birthFrameBuilder.fromAcceptedMcDirection(path.direction);
        path.tracerBirth=mc.level.getGameTime()/20.;observe(path,shot.origin(),path.tracerBirth);PATHS.put(-serial-1,path);trim();acceptedTracerPaths++;return true;
    }
    public static long closedSweeps;
    public static void finish(com.atlanticpho.destiny2mod.network.ServerProjectileEnd hit){
        changed();
        var p=profile(hit.gun());
        if(world==null||p==null||hit.entity()<0)return;
        Vec3 delta=hit.hit().subtract(hit.from());
        if(!Double.isFinite(delta.lengthSqr())||delta.lengthSqr()<=1e-10)return;
        Path path=PATHS.get(hit.entity());
        if(path!=null&&(!path.gun.equals(hit.gun())||path.finished))return;
        double now=world.getGameTime()/20.;
        if(path==null){
            WeaponResourcePreparation.requestEffects(hit.gun());
            path=new Path();path.profile=p;path.gun=hit.gun();path.seed=Math.floorMod(hit.entity(),8);
            path.direction=delta.normalize();
            if(p.birthFrameBuilder!=null)path.birthFrame=p.birthFrameBuilder.fromAcceptedMcDirection(path.direction);
            observe(path,hit.from(),now-Math.min(.05,p.emission_interval));
            PATHS.put(hit.entity(),path);trim();
        }
        // The client can have extrapolated beyond cover. Keep only the
        // accepted side of the last sweep, including a sub-tick ribbon end.
        Vec3 axis=delta.normalize();
        while(!path.points.isEmpty()&&path.points.getLast().position.subtract(hit.hit()).dot(axis)>0)
            path.points.removeLast();
        if(path.points.isEmpty())path.points.add(new Point(hit.from(),now-Math.min(.05,p.emission_interval),0,axis,false));
        Point tail=path.points.getLast();
        path.direction=axis;path.finished=true;
        path.last=hit.hit();path.time=path.lastSeen=Math.max(now,tail.birth);
        path.travelled=tail.distance+tail.position.distanceTo(path.last);
        closedSweeps++;
    }
    // Use the same emission clock and accepted world paths as the main trail.
    // The endpoint used to close a short ribbon never emits an extra particle.
    static void drawSecondary(PoseStack pose, MultiBufferSource.BufferSource buffers, double now) {
        for (Path path : PATHS.values()) {
            var profile = NativeWeaponEffectDefinitions.perk(path.gun);
            if (profile == null || profile.flight == null) continue;
            for (var layer : profile.flight) {
                RenderType type = null;
                VertexConsumer out = null;
                for (int i = 0; i < path.points.size(); i++) {
                    Point point = path.points.get(i);
                    if (point.terminal) continue;
                    float age = (float) (now - point.birth);
                    if (age < 0 || age >= profile.flightSeconds) continue;
                    int emission = (int) Math.round((point.birth - path.emitterBirth) / path.profile.emission_interval);
                    var track = layer.variants[Math.floorMod(path.seed + emission, layer.variants.length)];
                    if (age >= track.seconds) continue;
                    if (out == null) {
                        type = NativePerkParticles.bind(layer, 30);
                        if (type == null) break;
                        out = buffers.getBuffer(type);
                    }
                    NativePerkParticles.drawFlightBirth(pose, out, track, point.position, age);
                }
                if (out != null) buffers.endBatch(type);
            }
        }
    }
    private static void trim(){while(PATHS.size()>128){PATHS.remove(PATHS.keySet().iterator().next());pathEvictions++;}}
    static void observe(Path path,Vec3 position,double now){
        if(path.last==null){
            path.last=position;
            path.time=path.lastSeen=path.emitterBirth=now;
            path.nextBirth=1;
            path.points.add(new Point(position,now,0,path.direction,false));
            return;
        }
        double span=now-path.time;
        if(span<=0)return;
        path.lastSeen=now;
        double movement=path.last.distanceTo(position);
        if(movement>1e-8)path.direction=position.subtract(path.last).normalize();
        // The integer emitter index survives pauses and history pruning.
        // Skip dead births without advancing the emitter phase or moving
        // old points to the current position on a later frame.
        double step=path.profile.emission_interval;
        long through=(long)Math.floor((now-path.emitterBirth+1e-7)/step);
        if(through>=path.nextBirth){
            double keep=path.lifetime();
            long first=(long)Math.ceil((now-path.emitterBirth-keep-1e-7)/step);
            path.nextBirth=Math.max(path.nextBirth,first);
            for(;path.nextBirth<=through;path.nextBirth++){
                double at=path.emitterBirth+path.nextBirth*step;
                double t=Math.clamp((at-path.time)/span,0,1);
                path.points.add(new Point(path.last.lerp(position,t),at,path.travelled+movement*t,path.direction,false));
            }
        }
        path.travelled+=movement;
        path.last=position;
        path.time=now;
    }
    private static RenderType type(ResourceLocation texture){return TYPES.computeIfAbsent(texture,id->RenderType.create("source_projectile",DefaultVertexFormat.NEW_ENTITY,VertexFormat.Mode.QUADS,256,false,true,
        RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(()->shader)).setTextureState(new RenderStateShard.TextureStateShard(id,true,true))
        .setTransparencyState(PREMULTIPLIED).setCullState(RenderStateShard.NO_CULL).setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false)));}
    static void render(RenderLevelStageEvent event){
        lastFrameSubmittedBirths=0;
        changed();var mc=Minecraft.getInstance();if(mc.level==null||shader==null)return;
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);double now=(mc.level.getGameTime()+(double)partial)/20.;
        for(var entity:com.atlanticpho.destiny2mod.client.RenderSubjects.of(mc.level).rockets())if(entity instanceof MountaintopGrenade projectile&&!entity.isRemoved()){
            var p=profile(projectile.gunId());if(p==null)continue;
            var path=PATHS.get(entity.getId());if(path==null||!path.gun.equals(projectile.gunId())){var direction=entity.getDeltaMovement();
                if(p.birthFrameBuilder!=null&&direction.lengthSqr()<=1e-8)continue;
                path=new Path();path.profile=p;path.gun=projectile.gunId();path.seed=Math.floorMod(entity.getId(),8);if(direction.lengthSqr()>1e-8)path.direction=direction.normalize();
                if(p.birthFrameBuilder!=null)path.birthFrame=p.birthFrameBuilder.fromAcceptedMcDirection(path.direction);
                PATHS.put(entity.getId(),path);acceptedEntityPaths++;}
            if(path.finished)continue;
            path.attached=projectile.isStuck();
            observe(path,new Vec3(entity.xOld,entity.yOld,entity.zOld).lerp(entity.position(),partial),now);
        }
        trim();
        for(var it=PATHS.values().iterator();it.hasNext();){var path=it.next();
            if(path.tracer!=null){var t=path.tracer;double age=Math.max(0,now-path.tracerBirth),distance=Math.min(t.maxDist(),age*t.speed()*20);
                double end=path.tracerBirth+t.maxDist()/(t.speed()*20.);
                if(path.lastSeen<end){observe(path,t.origin().add(t.dir().normalize().scale(distance)),Math.min(now,end));
                    // Sub-tick bullets still need an exact terminal ribbon
                    // vertex. It is not a new particle emission/billboard.
                    if(now>=end&&path.points.getLast().position.distanceToSqr(path.last)>1e-12)path.points.add(new Point(path.last,end,path.travelled,path.direction,true));
                }
            }
            double max=path.lifetime();
            if(now-path.lastSeen>max)it.remove();
            else path.prune(now,max);
        }
        if(PATHS.isEmpty())return;
        var camera=event.getCamera();var eye=camera.getPosition();var pose=new PoseStack();pose.translate(-eye.x,-eye.y,-eye.z);
        var saved=new Matrix4f(RenderSystem.getProjectionMatrix());var sorting=RenderSystem.getVertexSorting();var mv=RenderSystem.getModelViewStack();mv.pushMatrix().identity().mul(event.getModelViewMatrix());RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(event.getProjectionMatrix()),VertexSorting.DISTANCE_TO_ORIGIN);
        NativeProjectileHdr.begin();BATCH.begin(pose.last().pose());
        // Clock expressions are identical for every birth of the same track in
        // this frame; evaluate once, retaining the original expression/math.
        var expressions=FRAME_EXPRESSIONS;expressions.clear();
        java.util.function.Function<Track,float[][]> evaluateTrack=t->{
            var result=new float[t.uniform_expressions.length][];
            for(int e=0;e<result.length;e++)result[e]=NativeParticleUniforms.evaluate(t.uniform_expressions[e],(float)(now%28800));
            return result;
        };
        try {int budget=NativeProjectileBatch.CAPACITY;
            Vec3 cameraRight=new Vec3(new Vector3f(1,0,0).rotate(camera.rotation()));
            Vec3 cameraUp=new Vec3(new Vector3f(0,1,0).rotate(camera.rotation()));
            Vec3 cameraBack=cameraRight.cross(cameraUp);
            for(var path:PATHS.values()){
            // A render-frame terminal vertex is geometry, not a new particle.
            // Without it an 8-block/tick bullet's visible head trails by up to 8 blocks.
            var points=path.points;
            int stored=points.size();
            Point tip=path.last!=null&&stored>0&&points.getLast().position.distanceToSqr(path.last)>1e-12
                ?new Point(path.last,path.time,path.travelled,path.direction,true):null;
            int count=stored+(tip==null?0:1);
            boolean terminal=tip!=null||stored>0&&points.getLast().terminal;
            for(var layer:path.profile.layers){var emitterTrack=layer.variants[path.seed];
                // Only an actual synchronized attachment supplies FCE565B9.
                if(layer.mode==32&&path.attached)continue;
                float flightFactor=layer.mode>=32?ProjectileFlightLayer.life((float)(path.time-path.emitterBirth)):1;
                // Descriptor2 belongs to the emitter, not each short-lived
                // particle. Evaluate its UV once per path/layer/frame and
                // retain the birth epoch even when old path points expire.
                float[] emitterUV=null;
                if(layer.mode==14){
                    double emitterElapsed=now-path.emitterBirth;
                    // Every admitted birth is before the source's one-second
                    // emitter end. Once its last particle has expired, avoid
                    // evaluating UV and scanning history for this dead layer.
                    if(emitterElapsed>=(double)layer.source_emitter_duration+emitterTrack.lifetime)continue;
                    float emitterAge=(float)Math.clamp(emitterElapsed/layer.source_emitter_duration,0,1);
                    emitterUV=NativeParticleUniforms.evaluate(layer.source_emitter_uv_expression,(float)(now%28800),Map.of("normalized_emitter_age",emitterAge));
                }
                // Original ribbon VS transforms centers first, then adds a
                // normalized WORLD side * width. Weapon mesh scale is unrelated.
                float scale=layer.mode==1||layer.mode==3||layer.mode==24||layer.mode==26?path.profile.units_per_metre/16:1;
                for(int i=0;i<count;i++){
                    if(budget<=0)break;
                    var point=i==stored?tip:points.get(i);
                    // The head is attached to the moving source. Render its
                    // fractional endpoint, suppressing the newest discrete
                    // point so the head is never double-counted at a birth.
                    if(layer.mode==24){
                        if(i+2==count&&terminal)continue;
                    }else if(point.terminal)continue;
                    // Rotate birth seeds by the emitter clock, independent of FPS and pruning.
                    var track=layer.mode>=29&&layer.mode<=31
                        ?layer.variants[(path.seed+(int)Math.round((point.birth-path.emitterBirth)/path.profile.emission_interval))&7]
                        :emitterTrack;
                    float age=(float)(now-point.birth);
                    if(layer.mode==33&&path.attached)age/=.3f;
                    if(age<0||age>=track.lifetime)continue;
                    if(layer.mode==14&&point.birth-path.emitterBirth>=layer.source_emitter_duration)continue;
                    var s=sample(track.samples,age,SAMPLE);var pos=point.position;double sourceDistance=layer.mode==13?0:eye.distanceTo(pos)/scale;
                    // Source record2.w(mode12)/record1.w(mode13) is age, not an interpolated
                    // visibility curve. Keep its >.999 gate independent of77.
                    if(layer.mode==12||layer.mode==13||layer.mode==14||layer.mode==15)s[14]=(age/track.lifetime>layer.source_age_cutoff?0:1)*s[15];
                    if(layer.mode==3){var motion=sample(track.position_samples,age,MOTION);var axis=point.direction;var right=axis.cross(AXIS_UP);if(right.lengthSqr()<1e-8)right=AXIS_RIGHT;else right=right.normalize();var up=right.cross(axis).normalize();pos=pos.add(axis.scale(motion[1]*scale)).add(right.scale(motion[2]*scale)).add(up.scale(motion[3]*scale));var view=eye.subtract(pos);sourceDistance=view.length()/scale;if(view.lengthSqr()>1e-10)pos=pos.add(view.normalize().scale(motion[4]*scale));}
                    //Mode13 computes this at each actual expanded centre.
                    float visibility=layer.mode==13?0:(float)Math.clamp(Math.min(sourceDistance*4-2,10000-sourceDistance),0,1);
                    if(layer.mode==3){double distance=sourceDistance;visibility=(float)Math.clamp(Math.min(distance-track.source_visibility_distance[0],track.source_visibility_distance[1]-distance),0,1);}
                    if(layer.mode>=5&&layer.mode!=24)visibility=(layer.source_distance_fade?visibility:1)*s[14];
                    if((layer.mode==1||layer.mode==3||layer.mode==24||layer.mode==26)&&visibility<=0)continue;
                    double u0=0,u1=1;var pieces=GEOMETRY;pieces.clear();
                    int stretchedQuads=0;
                    if(layer.mode>=29&&layer.mode<=31){
                        ProjectileFlightLayer.expand(pieces,layer,s,pos,point.direction,eye,cameraBack);
                        if(layer.mode==29)s[13]=s[1];
                    }else if(layer.mode==13){
                        //Geometry5 expands this one birth at its exact source
                        //spatial fractions. Size is not an age curve; each
                        //point uses its own stage5 output and distance fade.
                        stretchedQuads=pieces.stretched(pos,point.direction,eye,layer.source_spatial_points,s[2],scale,s[14]);
                    }else if(layer.mode==1||layer.mode==3||layer.mode==24||layer.mode==26){
                        if(layer.mode==1)visibility*=s[16];if(visibility<=0)continue;
                        double cos=Math.cos(s[2]),sin=Math.sin(s[2]);
                        Vec3 x=cameraRight.scale(cos).add(cameraUp.scale(sin)).scale(s[1]*s[14]*scale),y=cameraUp.scale(cos).subtract(cameraRight.scale(sin)).scale(s[1]*s[15]*scale);
                        pieces.billboard(pos,x,y,visibility);
                    }else{
                        if(i+1>=count)continue;var next=i+1==stored?tip:points.get(i+1);var axis=next.position.subtract(pos);double span=axis.length();if(span<1e-6)continue;axis=axis.scale(1/span);
                        // In the six-vector moving-mask pass TEXCOORD3.z is a
                        // per-vertex UV phase. A single constant for a whole
                        // 20 Hz span can skip the narrow lit texels entirely.
                        // Fold linear endpoint interpolation into the batch's
                        // affine mask U transform, keeping distance U unchanged.
                        if(layer.mode==6){
                            double du=(next.distance-point.distance)*layer.source_uv_scale;
                            if(du>1e-8){
                                float endPhase=sample(track.samples,(float)(now-next.birth),END_SAMPLE)[12];
                                double slope=(endPhase-s[12])/du;
                                s[10]+=(float)slope;
                                s[12]-=(float)(slope*point.distance*layer.source_uv_scale);
                            }
                        }
                        // Source fades depend on each world-space vertex. A
                        // long 20-Hz span cannot inherit only its first endpoint's
                        // zero visibility. Subdivide its geometry in one draw,
                        // keeping source birth times, curves and angular gates.
                        int steps=ProjectileVisualGeometry.subdivisions(span);
                        for(int step=0;step<steps;step++){
                            double f0=(double)step/steps,f1=(double)(step+1)/steps;
                            var pa=pos.lerp(next.position,f0);var pb=pos.lerp(next.position,f1);var centre=pa.add(pb).scale(.5);
                            double eyeDistance=eye.distanceTo(centre);
                            float visible=(float)Math.clamp(Math.min(eyeDistance/scale*4-2,10000-eyeDistance/scale),0,1);
                            if(layer.mode==33)visible=(float)Math.clamp(Math.min(eyeDistance/3-1,10000-eyeDistance),0,1);
                            else if(layer.mode>=5&&layer.mode!=32)visible=(layer.source_distance_fade?visible:1)*s[14];
                            if(layer.mode==2||layer.source_angular_fade)visible*=ProjectileVisualGeometry.angularFade(eye,centre,axis,layer.angle_start,layer.angle_span);
                            if(visible<=0)continue;
                            var side=layer.mode==12||layer.mode==15?path.birthFrame.mcBirthAxisDirection():ProjectileVisualGeometry.ribbonSide(eye,pa,pb);
                            u0=(point.distance+(next.distance-point.distance)*f0)/scale;
                            u1=(point.distance+(next.distance-point.distance)*f1)/scale;
                            boolean radial=layer.mode==11||layer.mode==12||layer.mode==15;
                            int slices=radial?layer.source_radial_slices:1;
                            double ox=side.x,oy=side.y,oz=side.z,cx=0,cy=0,cz=0,axialDot=0;
                            if(radial){
                                if(layer.mode==11){ox*=-1;oy*=-1;oz*=-1;}
                                cx=axis.y*oz-axis.z*oy;cy=axis.z*ox-axis.x*oz;cz=axis.x*oy-axis.y*ox;
                                axialDot=axis.x*ox+axis.y*oy+axis.z*oz;
                            }
                            double width=s[1]*scale;
                            for(int slice=0;slice<slices;slice++){
                                // Original geometry3 repeats the whole strip with
                                // Particle69=i/program[150]. Its VS uses axis x view,
                                // opposite the legacy host helper's view x axis.
                                double rx=side.x,ry=side.y,rz=side.z;
                                if(radial){
                                    double cosine=layer.radialCos[slice],sine=layer.radialSin[slice];
                                    double dot=axialDot*(1-cosine);
                                    rx=(ox*cosine+cx*sine)+axis.x*dot;
                                    ry=(oy*cosine+cy*sine)+axis.y*dot;
                                    rz=(oz*cosine+cz*sine)+axis.z*dot;
                                }
                                pieces.ribbon(pa,pb,rx*width,ry*width,rz*width,(float)u0,(float)u1,visible);
                            }
                        }
                    }
                    if(pieces.isEmpty())continue;
                    float[][] values=null;
                    if(track.uniform_expressions!=null){
                        values=expressions.computeIfAbsent(track,evaluateTrack);
                    }
                    // Projectile lifetime and individual strip age are independent.
                    if(layer.mode==32)s[6]*=flightFactor;
                    if(layer.mode==33)s[8]*=flightFactor*(path.attached?.3f:1f);
                    if(layer.mode==2&&values!=null)System.arraycopy(values[0],0,s,16,4);
                    if(layer.mode==5)System.arraycopy(values[0],0,s,10,4);
                    if(layer.mode==11){System.arraycopy(values[0],0,s,10,4);System.arraycopy(values[1],0,s,16,4);}
                    if(layer.mode==14){System.arraycopy(emitterUV,0,s,10,4);s[6]*=values[0][0];}
                    float[] extra=null;
                    if(layer.mode==4||layer.mode==9||layer.mode==10){
                        extra=sample(track.extra_samples,age,EXTRA);
                        System.arraycopy(values[0],0,s,10,4);System.arraycopy(values[1],0,s,16,4);System.arraycopy(values[2],0,extra,1,4);
                    }
                    int state=layer.mode==15?BATCH.particle(layer,s,extra,values):BATCH.particle(layer,s,extra);
                    pieces.append(pose.last().pose(),BATCH,state);
                    budget--;
                    if(layer.mode==1||layer.mode==3||layer.mode==24||layer.mode==26||layer.mode==13||layer.mode>=29&&layer.mode<=31)renderedBillboards++;else renderedRibbonSegments++;
                    if(layer.mode==13){stretchedBirthSubmissions++;stretchedQuadSubmissions+=stretchedQuads;}
                }
            }
            }
            lastFrameSubmittedBirths=NativeProjectileBatch.CAPACITY-budget;
            if(budget==0)particleBudgetReachedFrames++;
            BATCH.finish();
            boolean depthPrepared=false;
            for(int i=0;i<BATCH.size();i++){
                var draw=BATCH.get(i);
                if(!depthPrepared&&readsFlightDepth(draw.layer.mode)){
                    NativeLensDistortion.captureWorldDepth();
                    var projection=event.getProjectionMatrix();
                    double ratio=NativeSkillSceneDepth.depthRatio(projection);
                    shader.safeGetUniform("FlightProjection").set((float)ratio,
                        (float)(projection.m32()-ratio*projection.m33()));
                    depthPrepared=true;
                }
                if(draw(draw))NativeProjectileHdr.addBatch(()->draw(draw),draw.particles,draw.quads,draw.left(),draw.bottom(),draw.right(),draw.top());
            }
            NativeProjectileHdr.finish();
        } finally {BATCH.endFrame();FRAME_EXPRESSIONS.clear();mv.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(saved,sorting);}
    }
    private static float[] sample(float[][] frames,float age,float[] out){int lo=1,hi=frames.length-1;
        while(lo<hi){
            int mid=(lo+hi)>>>1;
            if(frames[mid][0]<age)lo=mid+1;else hi=mid;
        }
        var a=frames[hi-1];var b=frames[hi];float f=Math.clamp((age-a[0])/(b[0]-a[0]),0,1);for(int i=0;i<out.length;i++)out[i]=a[i]+(b[i]-a[i])*f;return out;}
    private static boolean readsFlightDepth(int mode){return mode==29||mode==32||mode==33;}
    private static boolean draw(NativeProjectileBatch.Draw draw){
        var layer=draw.layer;
        var mc=Minecraft.getInstance();var locations=layer.samplerLocations;
        AbstractTexture base=NativeMuzzleFlash.residentTexture(locations[0]),
                mask=locations.length>1?NativeMuzzleFlash.residentTexture(locations[1]):base,
                shape=locations.length>2?NativeMuzzleFlash.residentTexture(locations[2]):mask,
                palette=locations.length>3?NativeMuzzleFlash.residentTexture(locations[3]):shape;
        if(base==null||mask==null||shape==null||palette==null)return false;
        var opacity=layer.mode==15?NativeMuzzleFlash.residentTexture(locations[4]):null;
        if(layer.mode==15&&opacity==null)return false;
        var type=type(locations[0]);
        shader.setSampler("SourceMask",mask.getId());
        shader.setSampler("SourceShape",readsFlightDepth(layer.mode)?NativeLensDistortion.worldDepthTexture():shape.getId());
        shader.setSampler("SourcePalette",palette.getId());
        if(layer.mode==15){
            // This material route is retained even while its optional native
            // qualifier is unresolved. Profile admission rejects it in active
            // layers, so neither a missing input nor an allocation zero can
            // reach this draw. Eleven vectors are shared by a source track;
            // batching separates differing material identities without adding
            // per-particle textures, allocations or synchronous GPU reads.
            if(draw.paletteUniforms==null||draw.paletteUniforms.length!=11)throw new IllegalStateException("Missing actual palette material state");
            shader.setSampler("SourceOpacity",opacity.getId());
            for(int i=0;i<PALETTE_UNIFORMS.length;i++){var v=draw.paletteUniforms[i];shader.safeGetUniform(PALETTE_UNIFORMS[i]).set(v[0],v[1],v[2],v[3]);}
            var a=layer.source_palette_tint_a;var b=layer.source_palette_tint_b;var c=layer.source_palette_parameters;
            shader.safeGetUniform("PaletteTintA").set(a[0],a[1],a[2],a[3]);shader.safeGetUniform("PaletteTintB").set(b[0],b[1],b[2],b[3]);
            shader.safeGetUniform("PaletteSettings0").set(c[0],c[1],c[2],c[3]);shader.safeGetUniform("PaletteSettings1").set(c[4],c[5],c[6],c[7]);
            shader.safeGetUniform("PaletteSettings2").set(c[8],0,0,0);
        }
        shader.safeGetUniform("SourceUVScale").set(layer.source_uv_scale);
        shader.safeGetUniform("SourceMaskMaxLod").set((float)(layer.samplers[layer.mode==9?3:Math.min(1,layer.samplers.length-1)].levels().size()-1));
        if(layer.mode==3){shader.safeGetUniform("SourceAtlas").set(layer.atlas_scale[0],layer.atlas_scale[1],layer.atlas_offset[0],layer.atlas_offset[1]);shader.safeGetUniform("SourceAtlasCount").set(layer.atlas_count);}
        shader.safeGetUniform("Mode").set((float)layer.mode);shader.safeGetUniform("MaskExponent").set(layer.mask_exponent);
        shader.safeGetUniform("SourceLinearHeadFade").set(layer.source_linear_head_fade?1:0);
        shader.safeGetUniform("SourceViewportWidth").set((float)Math.max(1,mc.getMainRenderTarget().width));
        draw.render(type,shader,BATCH.texture());
        return true;
    }
}
