package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.*;

/** Batch renderer for published original CPU streams, textures and shaders.
 * The profile separately records MC event/birth/scene adapters. No legacy
 * authored emitter or generic coloured particle fallback is consulted. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NativeSolarLayerRuntime {
    private static final ResourceLocation BUNDLE=ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"native_skills/vfx/solar_cpu_layers.json");
    public static final class Sample {public float normalized_age,age_seconds;public int[] bank1_registers;public float[][] render_vectors;public int[][] valid_lanes;}
    public static final class Variant {public int mc_birth_seed;public float lifetime_seconds;public Sample[] samples;public NativeSkillLiveFieldUniforms.Row[] render_rows,generic_rows;}
    public static final class Stream {public int schema;public String kind;public Variant[] variants;}
    public static final class Program {public String tag,resource;private transient Stream stream;private transient NativeSolarEventParticleRecord.Source eventRecordSource;}
    public static final class Texture {public String uniform;public NativeMuzzleFlash.Texture source;public int anisotropy,filter;private transient ResourceLocation resolved;}
    public static final class Material {
        public String tag,shader,output;public Map<String,Integer> register_arrays;public NativeSkillTfxRegisters.Profile adapter_profile;
        public Texture[] textures;public Map<Integer,int[]> bank1_read_lanes;
        transient int[] transportMasks;
        private transient float[] pixel8,pixel13;
        transient NativeSkillTfxRegisters.Stage[] stages;
        public boolean requires_scene_depth;public int sampler_count;
        public DistortionAdapter compositor;
        private transient NativeSkillDistortionCompositor.McAdapter preparedAdapter;
        /** Explicit MC primary-target composition; the original four outputs remain in the shader. */
        public JsonObject MC_compositor;
        public NativeSkillSourceMesh.Descriptor geometry;
        public Map<Integer,Map<Integer,Float>> mc_generic_lane_overrides;
        /** Original CPU render-transform local offset, when explicitly decoded. */
        public float[] source_frame_offset;
        private transient NativeSkillSourceShader instance;
        private transient NativeSkillSourceMesh mesh;
    }
    /** These values describe the MC host; none claims recovered native phase,
     * normal-provider semantics, compositor strength, or metadata consumption. */
    public static final class DistortionAdapter {
        public String source_encoding,metadata_mode,mc_normal_basis;
        public int[] targets;public float mc_viewport_height_scale,mc_depth_edge_guard_blocks;
    }
    public static final class Binding {
        public long inventory_hash;public String particle,program,material,event;
        public float mc_delay_seconds;public int mc_birth_count;
        public boolean mc_repeat_source_lifetime;
        /** Declared MC emission window selected from source work configuration;
         * a last particle keeps its original life, until a real field stop. */
        public float mc_birth_window_seconds;
        private transient Material layer;
        private transient Program execution;
    }
    public static final class Profile {public List<Material> materials;public List<Program> programs;public List<Binding> bindings;}
    private record Key(int owner,long event,int binding) {}
    private record Birth(Key key,Binding binding,Vec3 position,Vec3 direction,double started,Variant variant,Program program,
        NativeSolarEventParticleRecord.Particle eventRecord,NativeSolarEventParticleRecord.Clock clock,java.util.function.DoubleUnaryOperator serverTime) {}
    /** Only the exact admitted source-record bindings can enter here. */
    record SharedEventRecord(int owner,long event,long inventory,String phase,String particle,String program,String material,
            Vec3 position,Vec3 direction,float elapsed,float lifetime,int seed,
            int[] consumedLanes,int rows,NativeSolarEventParticleRecord.Particle state,
            net.minecraft.world.entity.Entity actualOwner,float partialTick) {}
    /** Already-published event layers which still use their original sampled
     * CPU stream. They share the completed MC scene instead of disappearing
     * behind the legacy ShaderInstance/Iris gate. */
    record SharedLegacyEvent(int owner,long event,long inventory,String phase,String particle,
            float ageSeconds,float fieldAgeSeconds,Material material,Birth birth) {}
    public record EventRecordDraw(int owner,long event,long inventory,String phase,String particle,String program,String material,
            float elapsed,float lifetime,int mcSeed,long sourceReceiptFrame,float[] shaderInputs) {
        public EventRecordDraw {shaderInputs=shaderInputs.clone();}
        @Override public float[] shaderInputs(){return shaderInputs.clone();}
    }
    /** Observation after the real shared-device submission; never a draw entry. */
    public record Draw(int owner,long event,String particle,String material,float ageSeconds) {}
    public record MrtDraw(int owner,long event,String particle,String material,float ageSeconds,
        boolean composed,String reason,int submittedVertices,int encodedOffsetTexture,int metadataTexture) {}
    /** Existing Draw remains the real field event with current particle age.
     * This optional observer also exposes the separate field clock/cycle. */
    public record MeshDraw(int owner,long event,String particle,String material,float fieldAgeSeconds,float particleAgeSeconds,
        long cycle,float lifetimeSeconds,int vertexCount,int submittedIndices) {}
    private static final Map<Key,Long> SEEN=new LinkedHashMap<>();
    private static final List<Birth> BIRTHS=new ArrayList<>();
    private static int samplerCount;
    private static Profile profile;
    private static final Map<Long,Map<String,List<Integer>>> bindingIndices=new HashMap<>();
    private static long lastExpiryTick=Long.MIN_VALUE;
    private static final Set<Key> frameKeys=new HashSet<>();
    private static Object world;
    private static long submitted,rejected,mrtSubmitted,mrtVertices,mrtRejected;
    private static long meshSubmitted,meshIndices;
    private static final NativeSkillSceneDepth DEPTH=new NativeSkillSceneDepth();
    private static final NativeSkillDistortionCompositor DISTORTION=new NativeSkillDistortionCompositor();

    @EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private static final PreparedShaderInputs<Profile> inputs=new PreparedShaderInputs<>(){
            @Override protected Profile load(net.minecraft.server.packs.resources.ResourceManager manager,
                                             net.minecraft.util.profiling.ProfilerFiller profiler){
                try(var reader=manager.openAsReader(BUNDLE)){
                    var p=new Gson().fromJson(reader,Profile.class);
                    // Decide static ownership once, before opening streams or meshes.
                    p.bindings.removeIf(b->wholeSkillOwns(b.inventory_hash)||replacedLegacyMaulBirth(b));
                    var materials=HashMap.<String,Material>newHashMap(p.bindings.size());
                    var programs=HashMap.<String,Program>newHashMap(p.bindings.size());
                    for(var b:p.bindings){
                        materials.put(b.material,null);
                        programs.put(b.program,null);
                    }
                    p.materials.removeIf(m->!materials.containsKey(m.tag));
                    p.programs.removeIf(v->!programs.containsKey(v.tag));
                    for(var material:p.materials){
                        materials.put(material.tag,material);
                        material.stages=NativeSkillTfxRegisters.prepare(material.adapter_profile,material.register_arrays);
                        material.adapter_profile=null;
            Integer rows8=material.register_arrays.get("P_cb8");
            if(rows8!=null){
                material.pixel8=new float[rows8*4];
                material.pixel8[28]=material.pixel8[29]=material.pixel8[30]=1;
            }
            Integer rows13=material.register_arrays.get("P_cb13");
            if(rows13!=null){
                material.pixel13=new float[rows13*4];
                material.pixel13[4]=material.pixel13[7]=1;
            }
                        var count=material.register_arrays.get("V_inputs");
                        if(count==null)continue;
                        var masks=new int[count];
                        if(material.bank1_read_lanes!=null){
                            for(var entry:material.bank1_read_lanes.entrySet()){
                                int row=entry.getKey();
                                if(row>=0&&row<masks.length)for(int lane:entry.getValue())masks[row]|=1<<lane;
                            }
                            material.bank1_read_lanes=null;
                        }
                        material.transportMasks=masks;
                    }
                    for(var program:p.programs)programs.put(program.tag,program);
                    for(var binding:p.bindings){
                        binding.layer=materials.get(binding.material);
                        binding.execution=programs.get(binding.program);
                    }
                    prepareStreams(p,manager);
                    p.programs=null;
                    return p;
                }catch(Exception failure){throw new IllegalStateException("Preparing solar layers",failure);}
            }
        };
        @SubscribeEvent public static void prepare(RegisterClientReloadListenersEvent event){
            // Register the custom vertex format on the client thread before
            // constructing any CPU mesh descriptors on reload workers.
            Objects.requireNonNull(NativeSkillSourceMesh.FORMAT);
            event.registerReloadListener(inputs);
        }
        @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOW) public static void shaders(RegisterShadersEvent event)throws IOException {
            clear();closeSourceMeshes();profile=null;bindingIndices.clear();samplerCount=0;
            NativeSkillDistortionCompositor.register(event);
            try {
                profile=inputs.take(event.getResourceProvider());
                var samplers=new LinkedHashSet<NativeMipTexture.Sampler>();
                for(var material:profile.materials){
                    samplerCount=Math.max(samplerCount,material.sampler_count);
                    collectSamplers(material,samplers);
                }
                for(int i=0;i<profile.bindings.size();i++){
                    var b=profile.bindings.get(i);
                    bindingIndices.computeIfAbsent(b.inventory_hash,k->new HashMap<>()).computeIfAbsent(b.event,k->new ArrayList<>()).add(i);
                }
                // CPU image preparation overlaps creation of the already admitted shader programs.
                var resources=event.getResourceProvider();
                var decoded=java.util.concurrent.CompletableFuture.supplyAsync(()->{
                    try{return NativeMipTexture.prepare(resources,samplers);}
                    catch(IOException failure){throw new java.io.UncheckedIOException(failure);}
                },net.minecraft.Util.backgroundExecutor());
                try {
                    for(var material:profile.materials)event.registerShader(new NativeSkillSourceShader(resources,
                            ResourceLocation.parse(material.shader),material,
                            material.mesh==null?DefaultVertexFormat.POSITION_TEX:NativeSkillSourceMesh.FORMAT),
                            shader->material.instance=(NativeSkillSourceShader)shader);
                } catch(Exception|Error failure) {
                    try(var discarded=decoded.join()){}catch(RuntimeException decodeFailure){failure.addSuppressed(decodeFailure);}
                    throw failure;
                }
                try(var images=decoded.join()){images.upload(Minecraft.getInstance().getTextureManager());}
                for(var material:profile.materials)if(material.mesh!=null)material.mesh.upload();
            }catch(Exception error){closeSourceMeshes();throw new IOException("Original Solar batch rejected",error);}
            catch(Error failure){closeSourceMeshes();throw failure;}
        }
    }
    private static final com.atlanticpho.destiny2mod.resource.manager.PreparedContent<Stream> STREAMS=
            new com.atlanticpho.destiny2mod.resource.manager.PreparedContent<>();

    // Only the input tables are shared. Event records can supply a different
    // lifetime for every seed, so retain a private descriptor for each variant.
    private static Stream bindStream(Stream source){
        var result=new Stream();
        result.kind=source.kind;
        result.schema=source.schema;
        if(source.variants==null||source.variants.length!=8)throw new IllegalArgumentException("Source seed set differs");
        result.variants=new Variant[source.variants.length];
        for(int i=0;i<result.variants.length;i++){
            var row=source.variants[i];
            var copy=new Variant();
            copy.mc_birth_seed=row.mc_birth_seed;
            copy.lifetime_seconds=row.lifetime_seconds;
            copy.samples=row.samples;
            copy.generic_rows=row.generic_rows;
            copy.render_rows=row.render_rows;
            result.variants[i]=copy;
        }
        return result;
    }

    private static void prepareMaterial(Material material,ResourceProvider provider)throws Exception {
        if(material.geometry!=null&&material.geometry.mode!=0)
            material.mesh=new NativeSkillSourceMesh(material.geometry,provider);
        if(distortion(material)){
            var adapter=material.compositor;
            material.preparedAdapter=new NativeSkillDistortionCompositor.McAdapter(
                    adapter.mc_viewport_height_scale,adapter.mc_depth_edge_guard_blocks);
        }
    }

    private static void prepareStreams(Profile p,ResourceProvider provider)throws Exception {
        for(var material:p.materials)prepareMaterial(material,provider);
        var gson=new Gson();
        for(var program:p.programs) {
            var resource=provider.getResourceOrThrow(ResourceLocation.parse(program.resource));
            com.atlanticpho.destiny2mod.resource.manager.PreparedContent.Decoder<Stream,IOException> decode=()->{
                try(var input=resource.openAsReader()){return gson.fromJson(input,Stream.class);}
            };
            program.stream="mod/destiny2mod".equals(resource.sourcePackId())?STREAMS.resolve(program.resource,decode):decode.decode();
            if("80C3D8D0".equals(program.tag)) {
                program.eventRecordSource=NativeSolarEventParticleRecord.Source.load(provider,
                    "destiny2mod:native_skills/vfx/phoenix/80c3d8d0_cpu.json");
            }
            if("80C3BDB0".equals(program.tag)) {
                program.eventRecordSource=NativeSolarEventParticleRecord.Source.load(provider,
                    "destiny2mod:native_skills/vfx/well/80c3bdb0_cpu.json");
            }
            if("80C3BD9C".equals(program.tag)) {
                program.eventRecordSource=NativeSolarEventParticleRecord.Source.load(provider,
                    "destiny2mod:native_skills/vfx/well/80c3bd9c_cpu.json");
            }
            if("80C3470D".equals(program.tag)) {
                program.eventRecordSource=NativeSolarEventParticleRecord.Source.load(provider,
                    "destiny2mod:native_skills/vfx/song/80c3470d_cpu.json");
            }
            if(program.eventRecordSource!=null){
                program.stream=bindStream(program.stream);
                for(var variant:program.stream.variants)
                    variant.lifetime_seconds=program.eventRecordSource.lifetimeSeconds(variant.mc_birth_seed);
            }
        }
    }
    private static boolean live(Program program){return "live_field_particle_expressions".equals(program.stream.kind);}
    private static boolean primaryColor(Material material){return "source_color_mc_primary_target".equals(material.output);}
    private static boolean nativeAlpha(Material material){return "source_color_native_alpha".equals(material.output);}
    private static boolean distortion(Material material){return "source_distortion_two_mrt".equals(material.output);}
    private static void clear(){BIRTHS.clear();SEEN.clear();frameKeys.clear();lastExpiryTick=Long.MIN_VALUE;world=null;submitted=rejected=mrtSubmitted=mrtVertices=mrtRejected=meshSubmitted=meshIndices=0;DEPTH.close();DISTORTION.close();}
    private static void closeSourceMeshes(){
        if(profile!=null)for(var material:profile.materials)if(material.mesh!=null)material.mesh.close();
    }
    private static void changed(){var current=Minecraft.getInstance().level;if(current!=world){clear();world=current;}}
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){clear();}
    private static boolean replacedByWholeSkill(long hash){
        return hash==2202441959L&&NativeFireboltGrenadePresentation.enabled()
            ||hash==4016776973L&&NativeProximityKnifePresentation.enabled()
            // C32510 Work20 is gated by89127EDC and8B399753. The old
            // unconditional impact birth did not establish those producers.
            ||(hash==2495523340L||hash==2495523341L)&&NativeBarricadePresentation.enabled();
    }
    private static boolean wholeSkillOwns(long hash){
        return hash==2216698406L
            ||hash==3969294337L&&NativeThermiteGrenadePresentation.enabled()
            ||replacedByWholeSkill(hash);
    }
    private static boolean replacedLegacyMaulBirth(Binding binding){
        // This exact old MC super_start birth overlaps C3B374's source work.
        // A partial new Maul source does not imply a whole-skill restoration.
        return binding.inventory_hash==2747500760L&&"80C3B371".equals(binding.particle)
            &&"super_start".equals(binding.event)&&NativeBurningMaulPresentation.enabled();
    }
    /** An accepted impact is a source birth, not a one-tick drawable. Deliver
     * it on receipt even if its short network transport window has elapsed;
     * the selected original stream still owns birth time, lifetime and stop. */
    public static void acceptedImpact(GuardianElementEffects.NativeEvent event){
        if(event==null||event.element()!=GuardianElement.SOLAR||!"impact".equals(event.phase()))return;
        changed();var mc=Minecraft.getInstance();if(mc.level==null||profile==null)return;
        float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        admit(event,mc.level.getGameTime(),mc.level.getGameTime()+(double)partial,NativeSkillClientClock.eventOrdinal(partial),null);
    }
    private static void admit(GuardianElementEffects.NativeEvent event,long now,double receiptTick,double receiptOrdinal,Set<Key> live){
        if(event.element()!=GuardianElement.SOLAR)return;
        var phases=bindingIndices.get(event.inventoryHash());
        if(phases==null)return;
        var selected=phases.get(event.phase());
        if(selected==null)return;
        for(int index:selected){
            var binding=profile.bindings.get(index);
            if(NativeWellOfRadianceParticles.ownsLegacyBirth(binding.inventory_hash,binding.event,binding.particle))continue;
            var key=new Key(event.ownerId(),event.eventId(),index);if(live!=null)live.add(key);if(SEEN.containsKey(key))continue;
            if(SEEN.size()>=2048||BIRTHS.size()>=256){rejected++;continue;}
            SEEN.put(key,now+1240);
            var program=binding.execution;var variant=program.stream.variants[Math.floorMod(event.eventId(),program.stream.variants.length)];
            var eventRecordSource=program.eventRecordSource;
            var eventRecord=eventRecordSource==null?null:eventRecordSource.birth(variant.mc_birth_seed);
            double started=event.serverStart()+binding.mc_delay_seconds*20.;
            // Owner-pose placement does not publish an action clock. Song's
            // independent FX event ID retains its measured receipt clock.
            boolean publishedCast=NativeSkillClientClock.bound(key.owner,key.event);
            BIRTHS.add(new Birth(key,binding,event.position(),event.direction(),started,variant,program,eventRecord,
                new NativeSolarEventParticleRecord.Clock(publishedCast,started,receiptTick,receiptOrdinal),
                publishedCast?NativeSkillClientClock.serverProvider(key.owner,key.event):null));
        }
    }
    private static void receive(List<GuardianElementEffects.NativeEvent> events) {
        var level=Minecraft.getInstance().level;if(level==null||profile==null)return;long now=level.getGameTime();
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        double receiptOrdinal=NativeSkillClientClock.eventOrdinal(partial);
        if(now!=lastExpiryTick){
            SEEN.values().removeIf(until->now>=until);
            lastExpiryTick=now;
        }
        if(events.isEmpty()&&BIRTHS.isEmpty())return;
        var live=frameKeys;
        for(var event:events)admit(event,now,now+(double)partial,receiptOrdinal,live);
        BIRTHS.removeIf(birth->NativeWellOfRadianceParticles.ownsLegacyBirth(birth.binding.inventory_hash,birth.binding.event,birth.binding.particle)
            ||GuardianElementEffects.nativeEventStopped(birth.key.owner,birth.key.event,birth.binding.event)
            ||!birth.binding.event.equals("impact")&&!live.contains(birth.key));
        live.clear();
    }
    /** NaN is a pending real cast publication, never an age supplied to a CPU.
     * Every submitted record and its expiry use this same birth-owned clock. */
    private static float sharedEventAge(Birth birth,float partial){
        if(birth.clock.publishedCast){
            return birth.clock.elapsedSeconds(birth.serverTime.applyAsDouble(partial));
        }
        return birth.clock.elapsedSeconds(NativeSkillClientClock.eventOrdinal(partial));
    }
    /** Shared production session calls this even when core shaders are skipped
     * by Iris. Receive/SEEN keeps the same real MC owner/event/binding identity. */
    static List<SharedEventRecord> sharedEventRecords(RenderLevelStageEvent event) {
        if(BIRTHS.isEmpty())return List.of();
        var mc=Minecraft.getInstance();if(mc.level==null||profile==null)return List.of();
        float partialTick=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        // Core rendering's Iris return precedes its legacy expiry pass. Retire
        // these exact shared-owned records here; no unrelated cast is required.
        BIRTHS.removeIf(birth->{
            if(birth.eventRecord==null)return false;
            var owner=mc.level.getEntity(birth.key.owner);
            float age=sharedEventAge(birth,partialTick);
            return age>=birth.variant.lifetime_seconds
                ||owner==null||!owner.isAlive()||owner.isRemoved();
        });
        var result=new ArrayList<SharedEventRecord>();
        for(var birth:BIRTHS)if(birth.eventRecord!=null){
            float elapsed=sharedEventAge(birth,partialTick);
            if(Float.isNaN(elapsed))continue;
            var actualOwner=mc.level.getEntity(birth.key.owner);
            if(actualOwner==null)continue;
            var placement=birth.eventRecord.requiresOwnerPose()?actualOwner.getPosition(partialTick):birth.position;
            if(elapsed<0||placement.distanceToSqr(event.getCamera().getPosition())>96*96)continue;
            var material=birth.binding.layer;
            result.add(new SharedEventRecord(birth.key.owner,birth.key.event,birth.binding.inventory_hash,
                birth.binding.event,birth.binding.particle,birth.binding.program,birth.binding.material,
                birth.position,birth.direction,elapsed,birth.variant.lifetime_seconds,birth.variant.mc_birth_seed,
                material.transportMasks,material.register_arrays.get("V_inputs"),birth.eventRecord,actualOwner,partialTick));
        }
        return result;
    }
    static void sharedEventSubmitted(SharedEventRecord record,float[] shaderInputs) {
        submitted++;
    }
    private static boolean sharedLegacy(Birth birth) {
        if(birth.eventRecord!=null)return false;
        var binding=birth.binding;
        if(NativeWarlockSuperLayers.owns(binding.inventory_hash,binding.particle,
                binding.program,binding.material,binding.event))return true;
        if(binding.inventory_hash==2274196887L&&"field_start".equals(binding.event))
            return switch(binding.material) {
                case "80C3BD8C","80C3BDA5","80C3BDAE","80A5B6A5"->true;
                default->false;
            };
        if((binding.inventory_hash==375052468L||binding.inventory_hash==375052469L)
                &&"super_start".equals(binding.event))return "80C38BDB".equals(binding.material);
        return binding.inventory_hash==375052471L&&"impact".equals(binding.event)
                &&"80C38B18".equals(binding.material);
    }
    static List<SharedLegacyEvent> sharedLegacyEvents(RenderLevelStageEvent event) {
        if(BIRTHS.isEmpty())return List.of();
        var mc=Minecraft.getInstance();if(mc.level==null||profile==null)return List.of();
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);
        BIRTHS.removeIf(birth->{
            if(!sharedLegacy(birth))return false;
            var owner=mc.level.getEntity(birth.key.owner);
            return sharedEventAge(birth,partial)>=birth.variant.lifetime_seconds
                    ||owner==null||!owner.isAlive()||owner.isRemoved();
        });
        var result=new ArrayList<SharedLegacyEvent>();
        for(var birth:BIRTHS)if(sharedLegacy(birth)) {
            float age=sharedEventAge(birth,partial);if(Float.isNaN(age))continue;
            if(age<0||birth.position.distanceToSqr(event.getCamera().getPosition())>96*96)continue;
            result.add(new SharedLegacyEvent(birth.key.owner,birth.key.event,birth.binding.inventory_hash,
                    birth.binding.event,birth.binding.particle,age,age,birth.binding.layer,birth));
        }
        return result;
    }
    static boolean admittedSharedLegacyColor(SharedLegacyEvent draw) {
        return "source_color_additive".equals(draw.material().output)&&sharedLegacy(draw.birth());
    }
    static int captureSharedLegacyDepth(RenderLevelStageEvent event) {
        return DEPTH.capture(event.getProjectionMatrix());
    }
    static NativeSkillSourceShader prepareSharedLegacy(SharedLegacyEvent draw,RenderLevelStageEvent event,int sceneDepth) {
        prepare(draw.birth(),draw.ageSeconds(),draw.fieldAgeSeconds(),draw.material(),event,sceneDepth);
        return draw.material().instance;
    }
    static void sharedLegacySubmitted(SharedLegacyEvent draw) {
        submitted++;
    }
    static void sharedLegacyMrtSubmitted() {
        mrtSubmitted++;mrtVertices+=6;
    }
    private static float[] inputs(Variant variant,float age,Material material) {
        int a=0;while(a+1<variant.samples.length&&variant.samples[a+1].age_seconds<=age)a++;
        int b=Math.min(a+1,variant.samples.length-1);var first=variant.samples[a];var second=variant.samples[b];
        float t=b==a?0:Math.clamp((age-first.age_seconds)/(second.age_seconds-first.age_seconds),0,1);
        var values=new float[material.transportMasks.length*4];
        for(int row=0;row<material.transportMasks.length;row++){
            int mask=material.transportMasks[row];
            if(mask==0)continue;
            int ia=-1,ib=-1;
            for(int i=0;i<first.bank1_registers.length;i++)if(first.bank1_registers[i]==row)ia=i;
            for(int i=0;i<second.bank1_registers.length;i++)if(second.bank1_registers[i]==row)ib=i;
            if(ia<0||ib<0||row*4+3>=values.length)throw new IllegalArgumentException("Missing shader-consumed bank1 register");
            for(;mask!=0;mask&=mask-1){
                int lane=Integer.numberOfTrailingZeros(mask);
                if(first.valid_lanes[ia][lane]!=1||second.valid_lanes[ib][lane]!=1)throw new IllegalArgumentException("Unwritten shader-consumed bank1 lane");
                float v=first.render_vectors[ia][lane]*(1-t)+second.render_vectors[ib][lane]*t;
                if(!Float.isFinite(v))throw new IllegalArgumentException("Nonfinite source CPU stream");values[row*4+lane]=v;
            }
        }
        return values;
    }
    private static float[] columns(Matrix4f matrix,int rows) {
        if(rows<1)throw new IllegalArgumentException("Empty source matrix rows");
        var values=new float[rows*4];
        for(int i=0;i<Math.min(4,rows);i++)for(int j=0;j<4;j++)values[i*4+j]=matrix.get(i,j);
        return values;
    }
    private static float[] viewConstants(Matrix4f projection,Matrix4f view,int rows,int width,int height) {
        // Original functions calculate distances/half sizes in source units.
        // Keep rigid axes unit length. Matching source near/far and view
        // translations preserves the actual MC NDC and depth image while
        // the original clip.w and reciprocal depth are source distances.
        float units=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
        var sourceView=new Matrix4f(view).m30(view.m30()*units).m31(view.m31()*units).m32(view.m32()*units);
        var sourceProjection=new Matrix4f(projection).m30(projection.m30()*units).m31(projection.m31()*units).m32(projection.m32()*units).m33(projection.m33()*units);
        var result=columns(sourceProjection.mul(sourceView),rows);
        for(int i=0;i<16;i+=4)result[i+2]=(result[i+2]+result[i+3])*.5f;
        var inverse=sourceView.invert();
        for(int axis=0;axis<3;axis++)for(int lane=0;lane<3;lane++){
            float v=inverse.get(axis,lane);
            result[(4+axis)*4+lane]=axis==2?-v:v;
        }
        if(rows>12){result[12*4]=width;result[12*4+1]=height;result[12*4+2]=1f/width;result[12*4+3]=1f/height;}return result;
    }
    private static Matrix4f frame(Birth birth,Vec3 eye) {
        double x=birth.direction.x,z=birth.direction.z;
        double lengthSquared=x*x+z*z;
        if(lengthSquared<1e-8){x=0;z=1;}
        else {double length=Math.sqrt(lengthSquared);x/=length;z/=length;}
        return new Matrix4f((float)x,0,(float)z,0, (float)z,0,(float)-x,0, 0,1,0,0,
                (float)(birth.position.x-eye.x),(float)(birth.position.y-eye.y),(float)(birth.position.z-eye.z),1);
    }
    /** Prepare original register arrays and source samplers without changing
     * the caller's framebuffer, raster/depth/blend state or source geometry. */
    private static void prepare(Birth birth,float age,float fieldAge,Material material,RenderLevelStageEvent event,int sceneDepth) {
        var sourceFrame=frame(birth,event.getCamera().getPosition());
        var providers=new HashMap<String,float[]>();
        providers.put("27:77:float",new float[]{1,1,1,1});
        float[] inputValues=null;
        if(live(birth.program)){
            inputValues=NativeSkillLiveFieldUniforms.evaluate(birth.variant.render_rows,birth.variant.generic_rows,
                    fieldAge,age/birth.variant.lifetime_seconds,birth.eventRecord==null?material.transportMasks:null,
                    material.mc_generic_lane_overrides,providers);
        }else{
            providers.put("26:0:vec4",new float[]{0,1,0,0});
            if(birth.eventRecord==null&&material.transportMasks!=null)inputValues=inputs(birth.variant,age,material);
        }
        if(distortion(material)) {
            // Explicit MC normal-to-view basis, no native RigidModel claim.
            // The source PS reads only first-three-column XY. TFX still receives
            // all sixteen values, evaluates its original four-row static buffer,
            // then bind(...,3,...) truncates the P_cb0 upload to declared rows.
            var normalBasis=new Matrix4f(event.getModelViewMatrix()).mul(sourceFrame).setTranslation(0,0,0);
            providers.put("8:0:mat4",columns(normalBasis,4));
        }
        if(birth.eventRecord!=null) {
            // Retain the existing MC horizontal event frame. Source positions
            // and velocities inside it stay in original source units.
            var inverseFrame=new Matrix4f(sourceFrame).invert();
            var localEye=inverseFrame.transformPosition(new Vector3f()).mul(NativeSkillMetric.SOURCE_UNITS_PER_BLOCK);
            var localForward=new Matrix4f(event.getModelViewMatrix()).invert().transformDirection(new Vector3f(0,0,-1));
            inverseFrame.transformDirection(localForward).normalize();
            var view=new NativeSolarParticleAttributes.View(localEye.x,localEye.y,localEye.z,localForward.x,localForward.y,localForward.z);
            inputValues=birth.eventRecord.shaderInputs(fieldAge,view,material.transportMasks,material.register_arrays.get("V_inputs"));
        }
        prepareMaterial(material,sourceFrame,event,sceneDepth,providers,inputValues);
    }
    /** Same original scene/TFX/mip pipeline for GPU-prepared source particles. */
    static void prepareMaterial(Material material,Matrix4f sourceFrame,RenderLevelStageEvent event,int sceneDepth,Map<String,float[]> providers,float[] inputValues) {
        var mc=Minecraft.getInstance();var shader=material.instance;shader.beginSourceDraw();
        // All three callers supply actual MC-relative origins and unit axes:
        // local CPU layers, legacy grenade compute and legacy A7BD compute.
        // Convert that origin once; source-local model/offset values below
        // remain untouched and are projected by matching source constants.
        sourceFrame=new Matrix4f(sourceFrame).m30(NativeSkillMetric.sourceUnits(sourceFrame.m30()))
            .m31(NativeSkillMetric.sourceUnits(sourceFrame.m31())).m32(NativeSkillMetric.sourceUnits(sourceFrame.m32()));
        if(material.source_frame_offset!=null)sourceFrame.translate(material.source_frame_offset[0],material.source_frame_offset[1],material.source_frame_offset[2]);
        for(var stage:material.stages)shader.registers(stage.uniform(),stage.bind(providers));
        for(var array:material.register_arrays.entrySet()) {
            int rows=array.getValue();String name=array.getKey();float[] values;
            switch(name) {
                case "V_inputs"->{if(inputValues==null||inputValues.length!=rows*4)throw new IllegalArgumentException("Missing original CPU shader inputs");values=inputValues;}
                case "V_cb1"->{values=columns(sourceFrame,rows);if(material.mesh!=null)material.mesh.modelRows(values);}
                case "V_cb12","P_cb12"->values=viewConstants(event.getProjectionMatrix(),event.getModelViewMatrix(),rows,mc.getMainRenderTarget().width,mc.getMainRenderTarget().height);
                case "P_cb8"->values=material.pixel8;
                case "P_cb13"->values=material.pixel13;
                case "P_cb2"->{
                    // The original shaders reconstruct clip-w from row0. The
                    // four-output color pair additionally declares six rows;
                    // rows1..4 are explicit unused MC scene zero inputs and
                    // row5.x=1 is the declared MC opaque-scene gate. Its native
                    // role is not recovered; sampled t10.w=1 cancels this term.
                    values=new float[rows*4];var depth=DEPTH.sourceDepthConstants();
                    depth[0]/=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;depth[1]/=NativeSkillMetric.SOURCE_UNITS_PER_BLOCK;
                    System.arraycopy(depth,0,values,0,4);
                    if(primaryColor(material))values[5*4]=1;
                }
                case "V_cb0","P_cb0"->{continue;}
                default->throw new IllegalArgumentException("Unbound source array: "+name);
            }
            shader.registers(name,values);
        }
        for(var texture:material.textures) {
            shader.sourceSampler(texture.uniform,mc.getTextureManager().getTexture(texture.resolved).getId());
        }
        if(material.requires_scene_depth)shader.sourceSampler("P_t10_load",sceneDepth);
    }
    private static void collectSamplers(Material material,Set<NativeMipTexture.Sampler> samplers){
        for(var texture:material.textures){
            if(texture.resolved!=null)continue;
            if(texture.anisotropy>1&&(!GL.getCapabilities().GL_EXT_texture_filter_anisotropic
                    ||GL11.glGetFloat(EXTTextureFilterAnisotropic.GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT)<texture.anisotropy))
                throw new IllegalStateException("Original anisotropic sampler unsupported by this GPU");
            var ref=new NativeLensRenderer.Texture();ref.texture=texture.source.texture;ref.mips=texture.source.mips;
            var sampler=NativeMipTexture.authored(ref,texture.source.srgb,texture.source.lod,texture.anisotropy,texture.source.wrap,texture.filter);
            texture.resolved=NativeMipTexture.location(sampler);
            samplers.add(sampler);
        }
    }
    private static int drawQuad(NativeSkillSourceShader shader) {
        RenderSystem.setShader(()->shader);var out=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_TEX);
        // POSITION.x is the source SV_VertexID adapter, not a replacement quad.
        // The original VS retains its fixed XY offsets, rotation and all gates.
        for(int corner:new int[]{0,1,2,2,1,3})out.addVertex(corner,0,0).setUv(0,0);
        BufferUploader.drawWithShader(out.buildOrThrow());return 6;
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;
        changed();
        if(profile!=null)receive(GuardianElementEffects.nativeEvents());
        var mc=Minecraft.getInstance();if(mc.level==null||profile==null||MeshShaders.isIrisShaderPackInUse())return;
        float partial=event.getPartialTick().getGameTimeDeltaPartialTick(false);double now=mc.level.getGameTime()+partial;
        BIRTHS.removeIf(birth->{var owner=mc.level.getEntity(birth.key.owner);
            boolean shared=birth.eventRecord!=null||sharedLegacy(birth);
            double clockNow=shared?birth.started+20.*sharedEventAge(birth,partial):now;
            return !birth.binding.mc_repeat_source_lifetime&&clockNow-birth.started>=birth.variant.lifetime_seconds*20.
                ||birthWindowCompleted(birth,clockNow)||owner==null||!owner.isAlive()||owner.isRemoved();});
        if(BIRTHS.isEmpty())return;
        boolean sharedHost=NativeSolarMcRenderer.hasSession();
        var draws=new ArrayList<Birth>(BIRTHS.size());
        boolean depthNeeded=false;
        for(var birth:BIRTHS){
            if(birth.eventRecord!=null&&(sharedHost||birth.eventRecord.requiresOwnerPose()))continue;
            if(sharedHost&&sharedLegacy(birth))continue;
            var material=birth.binding.layer;
            if(material.instance==null||birth.position.distanceToSqr(event.getCamera().getPosition())>96*96)continue;
            draws.add(birth);
            depthNeeded|=material.requires_scene_depth;
        }
        if(draws.isEmpty())return;
        var previous=RenderSystem.getShader();boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),blend=GL11.glIsEnabled(GL11.GL_BLEND),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),write=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int df=GL11.glGetInteger(GL11.GL_DEPTH_FUNC),src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),srcA=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstA=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        int eq=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB),eqA=GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        int program=GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int activeTexture=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int[] savedTextures=new int[samplerCount*2];
        for(int unit=0;unit<samplerCount;unit++) {
            GlStateManager._activeTexture(GL13.GL_TEXTURE0+unit);
            savedTextures[2*unit]=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            savedTextures[2*unit+1]=GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
            GL33.glBindSampler(unit,0);
        }
        GlStateManager._activeTexture(activeTexture);
        int sceneDepth=-1;
        try {
            if(depthNeeded) {
                try{sceneDepth=DEPTH.capture(event.getProjectionMatrix());}
                catch(IllegalArgumentException|IllegalStateException error) {
                    int before=draws.size();draws.removeIf(b->{if(!b.binding.layer.requires_scene_depth)return false;BIRTHS.remove(b);return true;});rejected+=before-draws.size();
                    Destiny2Mod.LOGGER.error("Original Solar scene-depth adapter rejected; no substitute",error);
                }
            }
            RenderSystem.enableDepthTest();RenderSystem.depthFunc(GL11.GL_LEQUAL);RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA);GL20.glBlendEquationSeparate(GL14.GL_FUNC_ADD,GL14.GL_FUNC_ADD);
            for(var birth:draws) {
                            double fieldSeconds=birth.eventRecord!=null||sharedLegacy(birth)?sharedEventAge(birth,partial):(now-birth.started)/20.;
                if(Double.isNaN(fieldSeconds)||fieldSeconds<0)continue;
                long cycle=birth.binding.mc_repeat_source_lifetime?(long)Math.floor(fieldSeconds/birth.variant.lifetime_seconds):0;
                float age=(float)(fieldSeconds-cycle*birth.variant.lifetime_seconds);
                // Preserve original cycle duration. A float round-up at the
                // exact boundary belongs to the next particle, not age1.
                if(birth.binding.mc_repeat_source_lifetime&&age>=birth.variant.lifetime_seconds){cycle++;age=0;}
                var material=birth.binding.layer;var shader=material.instance;
                try {
                    prepare(birth,age,(float)fieldSeconds,material,event,sceneDepth);
                    if(distortion(material)) {
                        var result=DISTORTION.drawPrepared(mc.getMainRenderTarget(),event.getProjectionMatrix(),material.preparedAdapter,
                            targets->drawQuad(shader));
                        if(!result.composed())throw new IllegalStateException("Original MRT compositor rejected: "+result.reason());
                        mrtSubmitted++;mrtVertices+=result.submittedVertices();
                    }else if(material.mesh!=null) {
                        int count=material.mesh.draw(shader);meshSubmitted++;meshIndices+=count;
                    }else drawQuad(shader);
                    submitted++;
                }catch(IllegalArgumentException|IllegalStateException error){rejected++;if(distortion(material))mrtRejected++;BIRTHS.remove(birth);Destiny2Mod.LOGGER.error("Original Solar layer rejected; no substitute",error);}
            }
        }finally {
            for(int unit=0;unit<samplerCount;unit++) {
                GlStateManager._activeTexture(GL13.GL_TEXTURE0+unit);GlStateManager._bindTexture(savedTextures[2*unit]);
                GL33.glBindSampler(unit,savedTextures[2*unit+1]);
            }
            GlStateManager._activeTexture(activeTexture);
            GL20.glUseProgram(program);
            RenderSystem.setShader(()->previous);RenderSystem.depthMask(write);RenderSystem.depthFunc(df);RenderSystem.blendFuncSeparate(src,dst,srcA,dstA);GL20.glBlendEquationSeparate(eq,eqA);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
        }
    }
    private static boolean birthWindowCompleted(Birth birth,double now){
        float window=birth.binding.mc_birth_window_seconds;if(window<=0)return false;
        double fieldAge=(now-birth.started)/20.;if(fieldAge<0)return false;
        // The boundary controls new births, not a particle's original life.
        // A cycle whose birth occurred before the configured window can drain;
        // the live event/owner cleanup still terminates it immediately on stop.
        double cycleStart=Math.floor(fieldAge/birth.variant.lifetime_seconds)*birth.variant.lifetime_seconds;
        return cycleStart>=window;
    }
    public static Map<String,Long> snapshot(){changed();var result=new LinkedHashMap<String,Long>();result.put("source_draws",submitted);result.put("rejected_layers",rejected);result.put("active_births",(long)BIRTHS.size());
        result.put("published_bindings",profile==null?0L:(long)profile.bindings.size());
        result.put("source_mrt_draws",mrtSubmitted);result.put("source_mrt_vertices",mrtVertices);result.put("rejected_mrt_layers",mrtRejected);result.put("source_mesh_draws",meshSubmitted);result.put("source_mesh_indices",meshIndices);return Collections.unmodifiableMap(result);}
    private NativeSolarLayerRuntime(){}
}
