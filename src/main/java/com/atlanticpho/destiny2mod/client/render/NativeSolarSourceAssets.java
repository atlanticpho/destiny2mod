package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Pinned, classpath-backed source data for the complete grenade assembly.
 * Reading this catalog performs no formula, shader compilation, GL call or
 * registration. Device upload remains behind MaterialGl's whole-skill gate.
 */
final class NativeSolarSourceAssets {
    record VertexInput(String semantic,String mask) {}
    static final class Stage {
        private final String material, stage;
        private final int order;
        private final JsonObject renderStates, wrapper;
        private final NativeSolarOwnedMaterialBindings.PreparedStage prepared;
        private final NativeSolarOwnedParticleRuntime.StageSource source;
        private final List<VertexInput> vertexInputs;
        private final Set<String> pixelOutputs;
        // Address analysis depends only on this immutable stage and the CPU
        // stride. Never expose the cached array to a geometry generation.
        private final Map<Integer,int[]> segmentMasks=new HashMap<>();
        // These address programs depend solely on this authenticated stage.
        // The actual pose metadata and last successful check stay per particle.
        private NativeSolarUnreadParticleLocation.StageProof ordinaryProof,gpuProof;
        synchronized NativeSolarUnreadParticleLocation.StageProof addressProgram(boolean gpu){
            if(gpu){
                if(gpuProof==null)gpuProof=new NativeSolarUnreadParticleLocation.StageProof(this,true);
                return gpuProof;
            }
            if(ordinaryProof==null)ordinaryProof=new NativeSolarUnreadParticleLocation.StageProof(this,false);
            return ordinaryProof;
        }
        synchronized int[] segmentMasks(int rows){
            return segmentMasks.computeIfAbsent(rows,n->NativeSolarParticleSegmentAbi.consumedMasks(abi(),tfx(),n));
        }
        private Stage(String material,String stage,JsonObject materialStage,JsonObject tfx,JsonObject abi,
                      NativeSolarOwnedParticleRuntime.RegisterAbi layout,JsonObject metadata,
                      JsonObject wrapper,SourceJsonCopies copies,int order){
            this.material=material;this.stage=stage;this.order=order;
            renderStates=metadata!=null&&metadata.get("render_states") instanceof JsonObject states?states:null;
            this.wrapper=wrapper;
            var ownedMaterial=copies.adoptParsed(materialStage);
            var ownedTfx=copies.adoptParsed(tfx);
            prepared=NativeSolarOwnedMaterialBindings.prepareCatalogStage(stage,ownedMaterial,ownedTfx,abi);
            source=new NativeSolarOwnedParticleRuntime.StageSource(material,ownedMaterial,ownedTfx,layout,prepared);
            pixelOutputs=stage.equals("Pixel") ? Set.copyOf(abi.getAsJsonObject("outputs").keySet()) : Set.of();
            if(stage.equals("Vertex")){
                var inputs=new ArrayList<VertexInput>();
                var active=abi.getAsJsonObject("inputs");
                for(var element:abi.getAsJsonArray("signature")){
                    var row=element.getAsJsonObject();
                    String name=row.get("name").getAsString(),semantic=row.get("semantic").getAsString();
                    if(row.get("output").getAsBoolean()||semantic.startsWith("SV_")||!active.has(name))continue;
                    var input=active.getAsJsonObject(name);
                    inputs.add(new VertexInput(semantic,input.get("mask").getAsString()));
                }
                vertexInputs=List.copyOf(inputs);
            }else vertexInputs=List.of();
        }
        Set<String> pixelOutputs(){return pixelOutputs;}
        List<VertexInput> vertexInputs(){return vertexInputs;}
        String material(){return material;}
        String stage(){return stage;}
        JsonObject materialStage(){return source.originalMaterial();}
        JsonObject tfx(){return source.originalTfx();}
        JsonObject abi(){return source.registerAbi();}
        boolean noColorWrites(int count){
            var blend=renderStates.get("blend");
            if(blend==null||blend.isJsonNull())return false;
            var descriptions=blend.getAsJsonObject().getAsJsonArray("BlendDesc");
            if(descriptions==null||descriptions.size()<count)return false;
            for(int i=0;i<count;i++)
                if(descriptions.get(i).getAsJsonObject().get("RenderTargetWriteMask").getAsInt()!=0)return false;
            return true;
        }
        JsonObject wrapper(){return wrapper.deepCopy();}
        NativeSolarOwnedMaterialBindings.PreparedStage prepared(){return prepared;}
        boolean writesMaxRgba(){
            var blend=renderStates.get("blend");
            if(blend==null||blend.isJsonNull())return false;
            var target=blend.getAsJsonObject().getAsJsonArray("BlendDesc").get(0).getAsJsonObject();
            return target.get("BlendOperation").getAsInt()==5&&target.get("AlphaBlendOperation").getAsInt()==5
                    &&target.get("RenderTargetWriteMask").getAsInt()==15;
        }
        int renderStateSelectors(){
            var states=renderStates;
            if(states==null||!states.has("raw"))throw new IllegalArgumentException("Original material render-state selectors missing: "+material);
            return states.get("raw").getAsInt();
        }
        NativeSolarOwnedParticleRuntime.StageSource source() {
            return source;
        }
    }
    // Preserve authored stage emptiness separately: the compiler can remove unused writes.
    private record CpuInputs(byte[] original,String sourceSha256,boolean[] emptyStages,Set<String> objectKeys,
                             NativeSolarParticleCpu.Program.Code code,
                             List<Set<String>> stageChannels,Set<String> channels,Set<Integer> writtenTransforms) {
        CpuInputs(byte[] original,JsonObject ast){
            this(original,ast.get("source_sha256").getAsString(),emptyStages(ast),
                Set.copyOf(NativeTripmineRequiredInputs.objectKeys(ast)),new NativeSolarParticleCpu.Program.Code(ast),
                ast.getAsJsonArray("stages").asList().stream().map(Cpu::channelKeys).toList(),
                Cpu.channelKeys(ast),transformWrites(ast));
        }
        private static boolean[] emptyStages(JsonObject ast){
            var stages=ast.getAsJsonArray("stages");
            var empty=new boolean[stages.size()];
            for(int i=0;i<empty.length;i++)empty[i]=stages.get(i).getAsJsonArray().isEmpty();
            return empty;
        }
        private static Set<Integer> transformWrites(JsonObject ast){
            var written=new java.util.HashSet<Integer>();
            var stages=ast.getAsJsonArray("stages");
            for(int stage:new int[]{7,0,1})for(var value:stages.get(stage).getAsJsonArray()){
                var write=value.getAsJsonObject();
                if(write.has("target_transform"))written.add(write.get("target_transform").getAsInt());
            }
            return Set.copyOf(written);
        }
    }
    static final class Cpu {
        private final byte[] originalSource;
        private final NativeSolarParticleLocations.Source locations;
        private final NativeSolarParticleCpu.Program program;
        private final CpuInputs inputs;
        private final boolean[] stageEmpty;
        private final List<Set<String>> stageChannels;
        private final Set<String> channels;
        private final int[] channelIds;
        private final String sourceSha256;
        private final int flags, genericRows;
        private final float tailSeconds;
        float tailSeconds(){return tailSeconds;}
        private final NativeSolarParticleRecordUpdate.Source recordSource;
        private final NativeSolarSourceInputs.DistanceProgram distanceProgram;
        private final NativeSolarParticleBirthShapes.Modes birthModes;
        Cpu(byte[] originalSource,JsonObject originalAst) {
            this(new CpuInputs(originalSource.clone(),originalAst));
        }
        private Cpu(CpuInputs inputs) {
            this.inputs=inputs;
            originalSource=inputs.original();
            program=new NativeSolarParticleCpu.Program(inputs.code());
            locations=NativeSolarParticleLocations.Source.read(this.originalSource);
            recordSource=NativeSolarParticleRecordUpdate.Source.of(this.originalSource);distanceProgram=NativeSolarSourceInputs.DistanceProgram.prepare(originalSource);
            sourceSha256=inputs.sourceSha256();
            var header=sourceView();
            flags=header.getInt(0x44);
            tailSeconds=header.getFloat(0x128);
            int genericBytes=Short.toUnsignedInt(header.getShort(0x148));
            if(genericBytes%16!=0)throw new IllegalArgumentException("Original Generic26 copy size must retain whole rows");
            genericRows=genericBytes/16;
            // Source flag44:10 selects GPU birth. Its shape bytes are not CPU
            // shape operands and must not enter the CPU descriptor decoder.
            birthModes=(flags&0x10)==0?NativeSolarParticleBirthShapes.Modes.source(ByteBuffer.wrap(this.originalSource)):null;
            stageEmpty=inputs.emptyStages();
            stageChannels=inputs.stageChannels();
            channels=inputs.channels();
            channelIds=new int[channels.size()];int index=0;
            for(String key:channels)channelIds[index++]=Integer.parseUnsignedInt(key,16);
        }
        Set<Integer> writtenTransforms(){return inputs.writtenTransforms();}
        byte[] originalSource(){return originalSource.clone();}
        // Scalar header consumers borrow values, never a mutable array or a
        // full resource copy. Bulk readers use the existing read-only view.
        byte sourceByte(int offset){return originalSource[offset];}
        int genericRows(){return genericRows;}
        ByteBuffer sourceView(){return ByteBuffer.wrap(originalSource).asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);}
        NativeSolarSourceInputs.DistanceProgram distanceProgram(){return distanceProgram;}
        NativeSolarParticleRecordUpdate.Source recordSource(){return recordSource;}
        NativeSolarParticleBirthShapes.Modes birthModes(){return birthModes;}
        NativeSolarParticleLocations.Source locations(){return locations;}
        Set<String> objectKeys(){return inputs.objectKeys();}
        String sparkBoundsTag;
        boolean sparkBounds(String tag){return sparkBoundsTag!=null&&sparkBoundsTag.equals(tag);}
        String sourceSha256(){return sourceSha256;}
        int descriptorBank(int index){return program.descriptorBank(index);}
        int descriptorScalar(int index){return program.descriptorScalar(index);}
        boolean stageEmpty(int stage){return stageEmpty[stage];}
        int flags(){return flags;}
        Set<String> channelKeys(){return channels;}
        Map<String,Float> namedInputs(NativeSolarObjectChannels.Snapshot frame){
            if(channels.isEmpty())return Map.of();
            var result=new HashMap<String,Float>(channels.size()*2);
            int index=0;
            for(String key:channels)result.put(key,Float.intBitsToFloat(frame.originalOp92(channelIds[index++]).xBits()));
            return result;
        }
        Set<String> channelKeys(int stage){return stageChannels.get(stage);}
        NativeSolarParticleCpu.State newState(int seed,Map<Integer,float[]> banks,Map<Integer,NativeSolarParticleCpu.Transform> transforms){
            return new NativeSolarParticleCpu.State(program,seed,banks,transforms);
        }
        private static Set<String> channelKeys(JsonElement root){
            var keys=new java.util.LinkedHashSet<String>();collectChannels(root,keys);return java.util.Collections.unmodifiableSet(keys);
        }
        private static void collectChannels(JsonElement value,Set<String> keys){
            if(value.isJsonObject()){
                var object=value.getAsJsonObject();
                if(object.has("op")&&object.get("op").isJsonPrimitive()&&object.get("op").getAsString().equals("channel"))keys.add(object.get("key").getAsString());
                for(var child:object.entrySet())collectChannels(child.getValue(),keys);
            }else if(value.isJsonArray())for(var child:value.getAsJsonArray())collectChannels(child,keys);
        }
    }
    record Particle(String tag,byte[] original72,Map<Integer,String> slots,int auxId,int birthId,int updateId) {
        Particle(String tag,byte[] original72,Map<Integer,String> slots){
            this(tag,original72,slots,slotId(slots,4),slotId(slots,8),slotId(slots,12));
        }
        private static int slotId(Map<Integer,String> slots,int offset){
            String hex=slots.get(offset);
            return hex==null?-1:(int)Long.parseLong(hex,16);
        }
        Particle { original72=original72.clone();slots=Map.copyOf(slots); }
        @Override public byte[] original72(){return original72.clone();}
        String requireSlot(int offset){return Objects.requireNonNull(slots.get(offset),"Missing original particle slot");}
    }
    /** Takes ownership of verified bytes. Each reader gets an independent cursor. */
    static final class ModelBuffer {
        private final int stride;
        private final byte[] header,payload;
        private final String headerHash,payloadHash;
        private ModelBuffer(int stride,byte[] header,byte[] payload,String headerHash,String payloadHash){
            this.stride=stride;this.header=header;this.payload=payload;
            this.headerHash=headerHash;this.payloadHash=payloadHash;
        }
        int stride(){return stride;}
        int length(){return payload.length;}
        int headerLength(){return header.length;}
        String headerHash(){return headerHash;}
        String payloadHash(){return payloadHash;}
        boolean singleBone(){return payload.length==4&&view().getInt(0)==-1;}
        java.nio.ByteBuffer view(){return java.nio.ByteBuffer.wrap(payload).asReadOnlyBuffer().order(java.nio.ByteOrder.LITTLE_ENDIAN);}
        byte[] header(){return header.clone();}
        byte[] payload(){return payload.clone();}
    }
    private record ModelBufferResource(ModelBuffer data,NativeSolarMaterialGl.SourceBufferKey key) {}
    private final ResourceProvider resources;
    String tripmineMaterial;
    NativeProximityKnifeTargetSurface.Source knifeTarget;
    // Generation-local: sharing a layout never aliases program IDs, mutable
    // binding state, material identity or different shader wrapper variants.
    // Weak content indices own neither a pack nor a GPU binding. Every live
    // generation retains its own stage order, GL tables, CPUs and proof cache.

    private static final PreparedContent<ModelBuffer> MODEL_CONTENT=new PreparedContent<>();
    private static final PreparedContent<JsonObject> JSON_CONTENT=new PreparedContent<>();
    // Same ownership as verified JSON. Neither the compiled expressions nor
    // the weak content index retain a pack, GL device or runtime providers.
    private static final PreparedContent<NativeSolarSourceTfx.Parameter> PARAMETER_CONTENT=new PreparedContent<>();
    private static final PreparedContent<CpuInputs> CPU_CONTENT=new PreparedContent<>();
    
    private final List<Stage> stages;
    // Preserve catalogue order, including interleaved VS/PS entries from different additions.
    private final Map<String,List<Stage>> materialStages;
    private final NativeSolarUnreadParticleLocation.Readers readers=new NativeSolarUnreadParticleLocation.Readers();
    List<NativeSolarUnreadParticleLocation.StageProof> poseReaders(Particle particle)throws IOException{
        var selected=new ArrayList<Stage>();
        for(String material:new java.util.HashSet<>(particle.slots().values())){
            var members=materialStages.get(material);
            if(members!=null)selected.addAll(members);
        }
        selected.sort(java.util.Comparator.comparingInt(value->value.order));
        return readers.select(this,particle,selected);
    }
    private final Map<String,JsonObject> cpus,particles,textures;
    private final Map<String,JsonResource> parameters;
    private final Map<String,JsonObject> scene;
    private final Map<String,JsonObject> models,modelBuffers,skeletons;
    private final Map<String,JsonObject> originalResources;
    private final NativeSolarParticleDefinitions particleDefinitions=new NativeSolarParticleDefinitions();
    private final Set<String> registeredParticleGeometry=new java.util.HashSet<>();
    private final Map<Integer,Set<String>> posedSurfaceMaterials=new LinkedHashMap<>();
    private final Map<String,NativeSolarMaterialGl.TextureView> uploadedTextures=new HashMap<>();
    private final NativeSolarMaterialGl.StageText[] stageTexts;
    private final Map<String,ModelBufferResource> decodedModelBuffers=new HashMap<>();
    private final Map<String,Cpu> decodedCpus=new HashMap<>();
    private final Map<String,Map<Integer,NativeSolarUnreadParticleLocation.Proof>> locationProofs=new HashMap<>();
    void prepareLocationProofs(Particle particle,Cpu cpu)throws IOException{
        if(locationProofs.containsKey(particle.tag()))return;
        NativeSolarSparkSourceBounds.prepare(particle.tag(),cpu);
        NativeSolarSparkIntegration.prepareBurst(particle,cpu);
        locationProofs.put(particle.tag(),NativeSolarUnreadParticleLocation.prepare(this,particle,cpu,cpu.locations()));
    }
    NativeSolarUnreadParticleLocation.Proof unreadLocation(String particle,int slot){
        var proof=locationProofs.get(particle).get(slot);
        if(proof==null)throw new IllegalArgumentException("Original emitter transform writer did not supply its output: "+particle+":"+slot);
        return proof;
    }
    // One assets instance is one source generation; particle/cast state is allocated elsewhere.
    private final Map<String,Particle> decodedParticles=new HashMap<>();
    private final Map<String,byte[]> decodedOriginalResources=new HashMap<>();
    private record JsonResource(ResourceLocation location,String sha256,int bytes) {
        JsonResource(JsonObject source){
            this(ResourceLocation.parse(source.get("resource").getAsString()),source.get("sha256").getAsString(),source.get("bytes").getAsInt());
        }
    }
    final NativeSolarMaterialGl.ShaderSources shaderSources=new NativeSolarMaterialGl.ShaderSources();
    private final Map<JsonResource,JsonObject> decodedJson=new HashMap<>();
    NativeSolarFlareSources flareSources;
    Map<Integer,NativeThermiteGroundProjection.Template> groundProjections=Map.of();
    private final Map<List<String>,NativeSolarWork39Parameters> flareParameters=new LinkedHashMap<>();
    private final Map<NativeSolarMcFlareRenderer.Definition,NativeSolarMcFlareRenderer.Prepared> flareDefinitions=new LinkedHashMap<>();
    private final Map<Stage,Map<String,Object>> uploadedMaterialTextures=new java.util.IdentityHashMap<>();
    private Map<Stage,Map<String,float[]>> materialDimensions;
    private NativeSolarGlRenderStates.Prepared renderStates;
    NativeSolarGlRenderStates.Prepared renderStates(){return renderStates;}
    private long sourceReads,sourceBytes;
    Map<String,Object> resourceSnapshot(){return Map.of("source_payload_reads",sourceReads,"source_payload_bytes",sourceBytes,
        "adapted_shader_variants",shaderSources.adaptations(),"shader_characters",shaderSources.characters(),
        "particle_definitions",decodedParticles.size(),"json_definitions",decodedJson.size(),"flare_definitions",flareDefinitions.size());}

    private final Map<String,String> frameTextureTags;
    private static final class CatalogBuilder {
        private final Map<JsonObject,String> layouts=new java.util.IdentityHashMap<>();
        private final List<Stage> stages;
        private final Map<String,List<Stage>> materialStages;
        private final Map<String,JsonObject> cpus,particles,textures,scene,models,modelBuffers,skeletons,originalResources;
        private final Map<String,JsonResource> parameters;
        private CatalogBuilder(JsonObject catalog) throws IOException {
            stages=new ArrayList<>(catalog.getAsJsonArray("stages").size());materialStages=new HashMap<>();
            frameTextureTags=new LinkedHashMap<>();cpus=new LinkedHashMap<>();particles=new LinkedHashMap<>();
            parameters=new LinkedHashMap<>();textures=new LinkedHashMap<>();scene=new LinkedHashMap<>();
            models=new LinkedHashMap<>();modelBuffers=new LinkedHashMap<>();skeletons=new LinkedHashMap<>();
            originalResources=new LinkedHashMap<>();
            append(catalog);
        }
        // The index dies with the catalog builder, not with the installed catalog.
        private final SourceJsonCopies catalogCopies=new SourceJsonCopies();
        private void append(JsonObject catalog) throws IOException {
            for(JsonElement element:catalog.getAsJsonArray("stages")) {
                JsonObject row=element.getAsJsonObject();
                String tag=row.get("material").getAsString(),kind=row.get("stage").getAsString();
                if(findStage(materialStages.get(tag),kind)!=null)continue;
                var material=row.getAsJsonObject("material_stage");
                // Each parsed row is still private here, before catalog adoption.
                if(material.has("cbuffer_u32"))material.remove("cbuffer");
                for(var item:material.getAsJsonArray("textures")){
                    var texture=item.getAsJsonObject();
                    texture.remove("file");
                    if(texture.get("native_mips") instanceof JsonObject mips && mips.get("levels") instanceof JsonArray levels)
                        for(var level:levels)level.getAsJsonObject().remove("file");
                }
                var abi=row.getAsJsonObject("ABI");
                var layout=new NativeSolarOwnedParticleRuntime.RegisterAbi(abi,catalogCopies,layouts);
                var source=new Stage(tag,kind,material,
                    row.getAsJsonObject("TFX"),abi,layout,row.has("original_metadata")&&!row.get("original_metadata").isJsonNull()?row.getAsJsonObject("original_metadata"):null,
                    row.getAsJsonObject("wrapper"),catalogCopies,stages.size());
                stages.add(source);
                materialStages.computeIfAbsent(tag,ignored->new ArrayList<>(2)).add(source);
            }
            takeEntries(catalog.getAsJsonObject("CPU"),cpus);
            for(JsonElement element:catalog.getAsJsonArray("particles")) {
                JsonObject row=element.getAsJsonObject();
                particles.putIfAbsent(row.get("tag").getAsString(),row);
            }
            for(var entry:catalog.getAsJsonObject("parameters").entrySet())
                parameters.putIfAbsent(entry.getKey(),new JsonResource(entry.getValue().getAsJsonObject()));
            takeEntries(catalog.getAsJsonObject("textures"),textures);
            if(catalog.has("scene"))takeEntries(catalog.getAsJsonObject("scene"),scene);
            if(catalog.has("models"))takeEntries(catalog.getAsJsonObject("models"),models);
            if(catalog.has("model_buffers"))takeEntries(catalog.getAsJsonObject("model_buffers"),modelBuffers);
            if(catalog.has("skeletons"))takeEntries(catalog.getAsJsonObject("skeletons"),skeletons);
        }
        private final Map<String,String> frameTextureTags;
        private void appendSharedDefinitions(JsonObject catalog)throws IOException {
            var frames=catalog.getAsJsonObject("frame_textures");
            if(frames!=null)for(var e:frames.entrySet())frameTextureTags.putIfAbsent(e.getKey(),e.getValue().getAsString());
            append(catalog);
        }
        private void appendMenu(ResourceProvider resources)throws IOException {
            var entry=resources.getResource(ResourceLocation.parse("destiny2mod:native_skills/subclass_scenes/catalog.json"));
            if(entry.isEmpty())return;
            try(var input=entry.get().open()){
                appendSharedDefinitions(com.atlanticpho.destiny2mod.resource.manager.PinnedJson.catalog(input.readAllBytes()));
            }
        }
        private Catalog finish(ResourceProvider provider)throws IOException {
            // Loose menu entries are discovered anew. Record the original boundary
            // before appending them to this generation's ordered indexes.
            int ns=stages.size(),nc=cpus.size(),np=particles.size(),na=parameters.size(),nb=modelBuffers.size();
            appendMenu(provider);
            if(bundled(provider)){
                ns=stages.size();nc=cpus.size();np=particles.size();na=parameters.size();nb=modelBuffers.size();
            }
            return new Catalog(stages,materialStages,frameTextureTags,cpus,particles,parameters,textures,
                    scene,models,modelBuffers,skeletons,originalResources,ns,nc,np,na,nb);
        }
    }
    private record Catalog(List<Stage> stages,Map<String,List<Stage>> byMaterial,
                           Map<String,String> frameTextures,
            Map<String,JsonObject> cpus,Map<String,JsonObject> particles,Map<String,JsonResource> parameters,
            Map<String,JsonObject> textures,Map<String,JsonObject> scene,Map<String,JsonObject> models,
            Map<String,JsonObject> buffers,Map<String,JsonObject> skeletons,Map<String,JsonObject> originals,
                           int stageLimit,int cpuLimit,int particleLimit,int parameterLimit,int bufferLimit) {
    }
    private static java.lang.ref.WeakReference<Catalog> previous=new java.lang.ref.WeakReference<>(null);
    private final Catalog catalogOwner;
    private NativeSolarSourceAssets(ResourceProvider provider,Catalog catalog)throws IOException {
        resources=provider;
        catalogOwner=catalog;
        stages=catalog.stages();materialStages=catalog.byMaterial();
        frameTextureTags=catalog.frameTextures();cpus=catalog.cpus();particles=catalog.particles();
        parameters=catalog.parameters();textures=catalog.textures();scene=catalog.scene();
        models=catalog.models();modelBuffers=catalog.buffers();skeletons=catalog.skeletons();
        originalResources=catalog.originals();
        stageTexts=new NativeSolarMaterialGl.StageText[stages.size()];
    }
    private static boolean bundled(ResourceProvider provider){
        return provider instanceof SkillInputBundle archive && archive.bundled;
    }
    private static synchronized Catalog catalog(ResourceProvider provider)throws IOException {
        if(!bundled(provider))return buildCatalog(provider);
        var current=previous.get();
        if(current==null){
            current=buildCatalog(provider);
            previous=new java.lang.ref.WeakReference<>(current);
        }
        return current;
    }
    private static Catalog buildCatalog(ResourceProvider provider)throws IOException {
        var result=new CatalogBuilder(parse(readInput(provider,ResourceLocation.parse(NativeSolarSourceAssetPins.CATALOG))));
        // Merge active catalogs in dependency order. Frozen audit copies are not runtime inputs.
        if(NativeThermiteSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeThermiteSourceAssetPins.CATALOG));
        if(NativeFusionSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeFusionSourceAssetPins.CATALOG));
        if(NativeIncendiarySourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeIncendiarySourceAssetPins.CATALOG));
        if(NativeFireboltSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeFireboltSourceAssetPins.CATALOG));
        if(NativeHealingSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeHealingSourceAssetPins.CATALOG));
        if(NativeTripmineSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeTripmineSourceAssetPins.CATALOG));
        if(NativeSwarmSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeSwarmSourceAssetPins.CATALOG));
        if(NativeThrowingHammerSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeThrowingHammerSourceAssetPins.CATALOG));
        if(NativeBarricadeSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeBarricadeSourceAssetPins.CATALOG));
        if(NativeSolarWarlockMeleeSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeSolarWarlockMeleeSourceAssetPins.CATALOG));
        if(NativeHammerStrikeSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeHammerStrikeSourceAssetPins.CATALOG));
        if(NativeProximityKnifeSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeProximityKnifeSourceAssetPins.CATALOG));
        if(NativeHunterSolarKnifeSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeHunterSolarKnifeSourceAssetPins.CATALOG));
        if(NativeHammerOfSolCastHeldSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeHammerOfSolCastHeldSourceAssetPins.CATALOG));
        if(NativeHammerOfSolAttackSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeHammerOfSolAttackSourceAssetPins.CATALOG));
        if(NativeBurningMaulHeldSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeBurningMaulHeldSourceAssetPins.CATALOG));
        if(NativeBurningMaulSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeBurningMaulSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeBurningMaulSustainSourceAssetPins.CATALOG));
        if(NativeBurningMaulContactSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeBurningMaulContactSourceAssetPins.CATALOG));
        if(NativeBurningMaulWindupSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeBurningMaulWindupSourceAssetPins.CATALOG));
        if(NativeBurningMaulAttackFxSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeBurningMaulAttackFxSourceAssetPins.CATALOG));
        if(NativeBurningMaulTerminalSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeBurningMaulTerminalSourceAssetPins.CATALOG));
        if(NativeHunterDefaultHeldFactorySourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeHunterDefaultHeldFactorySourceAssetPins.CATALOG));
        if(NativeHunterGoldenSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeHunterGoldenSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeSolarWarlockEventSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeSongOfFlameEventSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeBladeBarrageHeldSource.CATALOG));
        result.append(catalogInput(provider,NativeDaybreakHeldSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeWellOfRadianceSourceAssetPins.CATALOG));
        if(NativeHunterGoldenFxSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeHunterGoldenFxSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeGoldenProjectileSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeGoldenContactSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeWellOfRadianceParticleSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeSongOfFlameParticleSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeBladeBarrageFxSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeDaybreakFxSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeDaybreakHeldSourceAssetPins.LIGHT_CATALOG));
        result.append(catalogInput(provider,NativeWellBdcaSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeHunterGoldenActivationSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeSongOfFlamePaidBodySourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeWellPersistentSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeWellFieldProjectionSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeWellFieldFlareSourceAssetPins.CATALOG));
        if(NativeSolarRiftSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeSolarRiftSourceAssetPins.CATALOG));
        if(NativeArcStaffEnergySourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeArcStaffEnergySourceAssetPins.CATALOG));
        if(NativeArcboltSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeArcboltSourceAssetPins.CATALOG));
        if(NativeArcLightningSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeArcLightningSourceAssetPins.CATALOG));
        if(NativeThundercrashStartSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeThundercrashStartSourceAssetPins.CATALOG));
        if(NativeFistsStartSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeFistsStartSourceAssetPins.CATALOG));
        if(NativeArcPulseSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeArcPulseSourceAssetPins.CATALOG));
        if(NativeFistsHandSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeFistsHandSourceAssetPins.CATALOG));
        if(NativeArcFlashbangSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeArcFlashbangSourceAssetPins.CATALOG));
        if(NativeStormsEdgeParticleSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeStormsEdgeParticleSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeStormsEdgeHeldSourceAssetPins.CATALOG));
        result.append(catalogInput(provider,NativeArcStaffHeldSourceAssetPins.CATALOG));
        if(NativeFistsWholeSourceAssetPins.RUNTIME_ADMITTED) result.append(catalogInput(provider,NativeFistsWholeSourceAssetPins.CATALOG));
        if(NativeFistsWholeSourceAssetPins.RUNTIME_ADMITTED){
            var linked=catalogInput(provider,NativeFistsModelLinkedSourceAssetPins.CATALOG);
            result.append(linked);
            takeEntries(linked.getAsJsonObject("original_sources"),result.originalResources);
        }
        result.append(catalogInput(provider,NativeSolarWorldFieldAssetPins.CATALOG));
        result.appendSharedDefinitions(catalogInput(provider,NativeThundercrashEffects.CATALOG));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/stormtrance_body/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/chaos_reach_work13/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/chaos_reach_endpoint/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/warlock_sustain_layers/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/grenades/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/small_abilities/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/aspects/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/solar/firesprite/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/solar/hellion/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/stasis/crystal/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/stasis/flight/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/solar/action_fx/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/solar/gamble/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/warlock_cast_screen/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/small_abilities/movement/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/small_abilities/air/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/arc/gathering_storm/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/void_grenades/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/void_supers/catalog.json"));
        result.appendSharedDefinitions(catalogInput(provider,"destiny2mod:native_skills/void_actors/catalog.json"));
        // Installed scenes use the same stage table and register headers.
        return result.finish(provider);
    }
    static NativeSolarSourceAssets read(ResourceProvider provider)throws IOException {
        provider=SkillInputBundle.open(provider);
        var result=new NativeSolarSourceAssets(provider,catalog(provider));
        var scopePin=Objects.requireNonNull(result.scene.get("frameScopes"));
        var scopes=result.definition(new JsonResource(scopePin));
        result.framePrograms=Map.of(
                "view",prepareFrameScope(scopes,"view"),
                "transparent",prepareFrameScope(scopes,"transparent"),
            "player_centered_cascaded_grid",prepareFrameScope(scopes,"player_centered_cascaded_grid"));
        result.prepareMaterialDimensions();
        result.renderStates=new NativeSolarGlRenderStates.Prepared(result.installationScene("renderStates"));
        result.flareSources=new NativeSolarFlareSources(result);
        result.groundProjections=NativeThermiteGroundProjection.prepare(result);
        if(NativeThermiteGrenadePresentation.enabled())result.prepareThermite();
        if(NativeTripmineSourceAssetPins.RUNTIME_ADMITTED)result.tripmineMaterial=NativeTripmineRecipientSurface.prepare(result);
        if(NativeProximityKnifeSourceAssetPins.RUNTIME_ADMITTED)result.knifeTarget=NativeProximityKnifeTargetSurface.prepare(result);
        return result;
    }
    private static Stage findStage(List<Stage> rows,String stage) {
        if(rows!=null)for(int i=0;i<rows.size();i++){
            var candidate=rows.get(i);
            if(candidate.stage.equals(stage))return candidate;
        }
        return null;
    }
    boolean hasStage(String material,String stage){return findStage(materialStages.get(material),stage)!=null;}
    Stage stage(String material,String stage) {
        Stage result=findStage(materialStages.get(material),stage);
        if(result==null)throw new NullPointerException("Original source stage was not staged: "+material+" "+stage);
        return result;
    }
    static final class Wrapper {
        private String text;
        private final String resourceId;
        private Boolean readsPose;
        final boolean instanceLocal;
        private Wrapper(String text,String resourceId){
            this.text=text;this.resourceId=resourceId;
            instanceLocal=!text.contains("gl_InstanceID")&&!text.contains("gl_BaseInstance")
                    &&!text.contains("gl_DrawID")&&!text.contains("gl_PrimitiveID");
        }
        private Wrapper(Wrapper source){
            text=source.text();
            resourceId=source.resourceId;
            instanceLocal=source.instanceLocal;
            readsPose=source.readsPose;
        }
        static Wrapper of(String text,String resourceId){
            return new Wrapper(text,resourceId);
        }
        String text(){return Objects.requireNonNull(text,"Particle GLSL requested after final link");}
        boolean readsPose(){
            if(readsPose==null)readsPose=NativeSolarUnreadParticleLocation.Readers.readsPose(text());
            return readsPose;
        }
        void finishParticleLink(){
            readsPose();
            text=null;
        }
        String resourceId(){return resourceId;}
    }
    record Installation(List<NativeSolarMaterialGl.StageText> wrappers,List<String> programs,List<String> emitters,
                        NativeSolarMaterialGl.ShaderSources.Snapshot shaders,
                        List<String> parameters,List<String> models,
                        List<String> proofs,List<String> parameterPrograms,boolean bundled) {}
    Installation installation(){
        if(resources instanceof SkillInputBundle bundle)bundle.release();
        decodedJson.keySet().removeAll(installationOnly);
        installationOnly.clear();
        rawParameters.clear();
        published=true;
        var shaders=shaderSources.snapshot();
        // Record only installed source stages. The linker already released consumed text.
        var wrappers=new ArrayList<NativeSolarMaterialGl.StageText>();
        for(int i=0;i<catalogOwner.stageLimit();i++)if(stageTexts[i]!=null)wrappers.add(stageTexts[i]);
        var inputs=new ArrayList<String>();
        int remaining=catalogOwner.parameterLimit();
        for(var entry:parameters.entrySet()){
            if(remaining--==0)break;
            if(decodedJson.containsKey(entry.getValue()))inputs.add(entry.getKey());
        }
        return new Installation(wrappers,
                installedTags(cpus,catalogOwner.cpuLimit(),decodedCpus),
                installedTags(particles,catalogOwner.particleLimit(),decodedParticles),shaders,inputs,
                installedTags(modelBuffers,catalogOwner.bufferLimit(),decodedModelBuffers),
                installedTags(particles,catalogOwner.particleLimit(),locationProofs),
                installedTags(parameters,catalogOwner.parameterLimit(),parameterPrograms),bundled(resources));
    }
    private static List<String> installedTags(Map<String,?> catalog,int limit,Map<String,?> used){
        if(limit==catalog.size())return List.copyOf(used.keySet());
        var tags=new ArrayList<String>(used.size());
        for(var tag:catalog.keySet()){
            if(limit--==0||tags.size()==used.size())break;
            if(used.containsKey(tag))tags.add(tag);
        }
        return tags;
    }
    void prepareInstallation(Installation usage)throws IOException {
        boolean installed=usage.bundled()&&bundled(resources);
        for(var entry:usage.wrappers()){
            var s=findStage(materialStages.get(entry.material()),entry.stage());
            if(s==null||stageTexts[s.order]!=null)continue;
            var previousText=installed?entry.wrapper():null;
            if(previousText==null||previousText.text==null){stageText(s.material(),s.stage());continue;}
            stageTexts[s.order]=new NativeSolarMaterialGl.StageText(s.material(),s.stage(),new Wrapper(previousText),s.source().layout());
        }
        if(installed)shaderSources.restore(usage.shaders());
        for(var id:usage.programs())cpu(id);
        for(var id:usage.emitters())particle(id);
        // Only replay dependencies from the frozen catalog. User-provided
        // scene extensions are discovered anew and cannot inherit stale tags.
        for(var id:usage.parameters())definition(parameters.get(id));
        for(var id:usage.parameterPrograms())parameterProgram(id);
        for(var id:usage.models())modelBufferResource(id);
        for(var id:usage.proofs()){
            var particle=particle(id);
            prepareLocationProofs(particle,cpu(particle.requireSlot(0)));
        }
    }

    NativeSolarMaterialGl.StageText stageText(String material,String stage) throws IOException {
        Stage source=stage(material,stage);var existing=stageTexts[source.order];if(existing!=null)return existing;
        byte[] bytes=read(source.wrapper);
        var text=new NativeSolarMaterialGl.StageText(material,stage,new Wrapper(new String(bytes,StandardCharsets.UTF_8),
            source.wrapper.get("resource").getAsString()),source.source().layout());
        stageTexts[source.order]=text;return text;
    }
    Cpu cpu(String tag) throws IOException {
        var existing=decodedCpus.get(tag);if(existing!=null)return existing;
        JsonObject source=Objects.requireNonNull(cpus.get(tag),"Original CPU source missing");
        var binary=source.getAsJsonObject("source");
        var ast=source.getAsJsonObject("AST");
        var programPin=new JsonResource(binary);
        var astPin=new JsonResource(ast);
        // The immutable inputs depend on both the binary header and AST.
        String identity=programPin.sha256()+":"+astPin.sha256();
        CpuInputs compiled;
        if(bundled(resources)){
            compiled=CPU_CONTENT.resolve(identity,()->new CpuInputs(read(programPin.location()),parse(read(astPin.location()))));
        }else{
            compiled=new CpuInputs(read(programPin.location()),parse(read(astPin.location())));
        }
        var decoded=new Cpu(compiled);
        decodedCpus.put(tag,decoded);return decoded;
    }
    Particle particle(String tag) throws IOException {
        var existing=decodedParticles.get(tag);if(existing!=null)return existing;
        JsonObject source=Objects.requireNonNull(particles.get(tag),"Owned particle missing");Map<Integer,String> slots=new LinkedHashMap<>();
        for(var entry:source.getAsJsonObject("slots").entrySet())slots.put(Integer.parseInt(entry.getKey()),entry.getValue().getAsString());
        var decoded=new Particle(tag,read(source.getAsJsonObject("source")),slots);
        decodedParticles.put(tag,decoded);return decoded;
    }
    // Parameter compiles immutable defaults, expressions and channel descriptors.
    // Keep its backing tree private. Callers asking for JSON still get a copy.
    // Record ownership only during installation. A raw reader wins even when a
    // second installer compiles the very same pin into a typed definition.
    private final Set<JsonResource> installationOnly=new java.util.HashSet<>();
    private final Set<JsonResource> rawParameters=new java.util.HashSet<>();
    private boolean published;
    private JsonObject installationInput(JsonResource key)throws IOException {
        if(!published&&!rawParameters.contains(key))installationOnly.add(key);
        return definition(key);
    }
    JsonObject installationParameter(String tag)throws IOException {
        return installationInput(Objects.requireNonNull(parameters.get(tag))).deepCopy();
    }
    JsonObject installationScene(String tag)throws IOException {
        return installationInput(new JsonResource(Objects.requireNonNull(scene.get(tag)))).deepCopy();
    }
    private final Map<String,NativeSolarSourceTfx.Parameter> parameterPrograms=new HashMap<>();
    NativeSolarSourceTfx.Parameter parameterProgram(String tag) throws IOException {
        var found=parameterPrograms.get(tag);
        if(found==null){
            var key=Objects.requireNonNull(parameters.get(tag));
            found=bundled(resources)?PARAMETER_CONTENT.resolve(key.sha256(),()->NativeSolarSourceTfx.Parameter.prepare(installationInput(key)))
                :NativeSolarSourceTfx.Parameter.prepare(installationInput(key));
            parameterPrograms.put(tag,found);
        }
        return found;
    }
    JsonObject parameter(String tag) throws IOException { return json(Objects.requireNonNull(parameters.get(tag))); }
    /** Called by actual scene installers, before device preparation. Geometry
     * arguments are the same source contracts those installed Works consume. */
    private final Map<Integer,Map<Integer,NativeSolarWork4.Definition>> arcGrenadeEmitters=new HashMap<>();
    private final Map<Integer,NativeFistsBodyMaterialStack.SourceDefinition> daybreakBodyMaterials=new HashMap<>();
    void prepareDaybreakBodyMaterials() throws IOException {
        for(var value:parameter("daybreak_fx_body_materials").getAsJsonArray("works")){
            var material=NativeFistsBodyMaterialStack.prepare(value.getAsJsonObject(),this);
            daybreakBodyMaterials.put(material.work(),material);
        }
    }
    NativeFistsBodyMaterialStack.SourceDefinition daybreakBodyMaterial(int work){return daybreakBodyMaterials.get(work);}

    private final Map<Long,NativeFistsBodyMaterialStack.SourceDefinition> arcBodyMaterials=new HashMap<>();
    NativeFistsBodyMaterialStack.SourceDefinition arcBodyMaterial(int sequence,int work){
        return arcBodyMaterials.get((long)sequence<<32|Integer.toUnsignedLong(work));
    }
    NativeFistsBodyMaterialStack.SourceDefinition arcRecipientMaterial(int sequence,int work){
        var material=arcBodyMaterial(sequence,work);
        if(material!=null)return material;
        return NativeFistsBodyMaterialSources.recipient(sequence,work);
    }
    private Map<Integer,NativeSolarDynamicParticles.Source> arcDynamic=Map.of();
    private Map<Integer,NativeFistsTopRootConditionStorage.Source> arcConditionRoots=Map.of();
    NativeSolarDynamicParticles grenadeParticleSelector(int sequence,Object owner){
        var source=arcDynamic.get(sequence);
        if(source==null)return null;
        var result=new NativeSolarDynamicParticles(source);
        result.initializeOriginal18F69F0(new NativeFistsTopRootConditionStorage.State(owner,arcConditionRoots.get(sequence)));
        return result;
    }
    void prepareArcGrenadeEmitters() throws IOException {
        var chain=NativeFistsBodyMaterialStack.prepare(parameter("arc_chain_primary_recipient_material"),this);
        arcBodyMaterials.put((long)chain.sequence()<<32|Integer.toUnsignedLong(chain.work()),chain);
        for(var entry:parameters.entrySet()){
            String group=entry.getKey();
            var location=entry.getValue().location();
            if(!group.endsWith("_body_materials")||!location.getNamespace().equals("destiny2mod")
                    ||!location.getPath().startsWith("native_skills/arc/small_abilities/"))continue;
            indexArcBodyMaterials(group);
        }
        var dynamic=parameter("arc_grenade_dynamic");
        arcDynamic=new HashMap<>(NativeFistsSurfaceDynamicSources.prepare(dynamic));
        arcConditionRoots=new HashMap<>(NativeFistsTopRootConditionStorage.prepare(dynamic));
        if(!arcDynamic.keySet().equals(arcConditionRoots.keySet()))throw new IOException("Grenade selector is missing its source root");
        arcDynamic.values().forEach(this::registerDynamicParticles);
        indexArcEmitterCatalog("arc_grenade_phase_emitters","arc_grenade_phase_geometry");
        indexArcEmitterCatalog("arc_minor_emitters",null);
        indexArcEmitterCatalog("arc_aspect_emitters",null);
        indexArcEmitterCatalog("solar_sprite_emitters",null);
        indexArcEmitterCatalog("solar_hellion_emitters",null);
        indexArcEmitterCatalog("solar_hunter_emitters",null);
        indexArcEmitterCatalog("solar_action_emitters",null);
        indexArcEmitterCatalog("stasis_flight_emitters",null);
        indexArcEmitterCatalog("stasis_crystal_emitters",null);
        indexArcEmitterCatalog("arc_chaos_particle_emitters",null);
        indexArcEmitterCatalog("arc_chaos_endpoint_emitters",null);
        indexArcEmitterCatalog("arc_storm_sustain_emitters",null);
        indexArcEmitterCatalog("arc_warlock_layer_emitters",null);
        indexArcEmitterCatalog("arc_gathering_storm_emitters",null);
        indexArcEmitterCatalog("arc_movement_emitters",null);
        indexArcEmitterCatalog("arc_air_emitters",null);
        indexArcEmitterCatalog("void_grenade_emitters",null);
        indexArcEmitterCatalog("void_super_emitters",null);
        indexArcEmitterCatalog("void_actor_emitters",null);
    }
    private final java.util.Set<String> arcProjectionMaterials=new java.util.LinkedHashSet<>();
    private void indexArcBodyMaterials(String parameterName)throws IOException {
        for(var value:parameter(parameterName).getAsJsonArray("works")){
            var material=NativeFistsBodyMaterialStack.prepare(value.getAsJsonObject(),this);
            arcBodyMaterials.put((long)material.sequence()<<32|Integer.toUnsignedLong(material.work()),material);
        }
    }
    Set<String> arcProjectionMaterials(){return java.util.Set.copyOf(arcProjectionMaterials);}
    private void indexArcEmitterCatalog(String catalog,String geometry)throws IOException {
        var source=installationInput(parameters.get(catalog));
        indexArcEmitters(source,null,geometry);
        if(source.has("body_materials"))indexArcBodyMaterials(source.get("body_materials").getAsString());
        if(source.has("surface_projections"))
            arcProjectionMaterials.addAll(NativeFistsSurfaceProjection.prepare(parameter(source.get("surface_projections").getAsString())).materials());
        var sharedSources=source.getAsJsonArray("shared_sources");
        if(sharedSources!=null)for(var value:sharedSources){
            var shared=value.getAsJsonObject();
            var used=new java.util.HashSet<Integer>();
            for(var tag:shared.getAsJsonArray("sequences"))used.add(Integer.parseUnsignedInt(tag.getAsString(),16));
            var sharedCatalog=shared.get("emitters").getAsString();
            var sharedGeometry=shared.get("geometry");
            indexArcEmitters(installationInput(parameters.get(sharedCatalog)),used,
                    sharedGeometry==null?null:sharedGeometry.getAsString());
            if(!shared.has("dynamic"))continue;
            var sharedRoots=NativeFistsTopRootConditionStorage.prepare(parameter(shared.get("roots").getAsString()));
            var sharedDynamic=NativeFistsSurfaceDynamicSources.prepare(parameter(shared.get("dynamic").getAsString()));
            for(int sequence:used){
                var selector=sharedDynamic.get(sequence);
                if(selector==null)continue;
                arcConditionRoots.put(sequence,Objects.requireNonNull(sharedRoots.get(sequence)));
                arcDynamic.put(sequence,selector);
                registerDynamicParticles(selector);
            }
        }
    }
    private void indexArcEmitters(JsonObject source,Set<Integer> selected,String geometry)throws IOException{
        var models=source.getAsJsonObject("particle_models");
        if(models!=null)registerParticleModels(models);
        for(var value:source.getAsJsonArray("works")){
            var row=value.getAsJsonObject();
            int sequence=Integer.parseUnsignedInt(row.get("sequence").getAsString(),16);
            if(selected!=null&&!selected.contains(sequence))continue;
            var definition=registerEmitter(row);
            arcGrenadeEmitters.computeIfAbsent(sequence,k->new HashMap<>()).put(definition.workIndex(),definition);
        }
        registerGeometry(geometry);
    }
    Map<Integer,NativeSolarWork4.Definition> arcGrenadeEmitters(int sequence){return arcGrenadeEmitters.getOrDefault(sequence,Map.of());}

    NativeThermiteGrenadePresentation.Prepared thermite;
    private void prepareThermite()throws IOException{
        var timeline=installationInput(parameters.get("thermite_timeline"));
        thermite=NativeThermiteGrenadePresentation.prepare(this,timeline,emitterDefinitions("thermite_emitters","thermite_geometry"));
    }
    @FunctionalInterface interface EmitterSelection { boolean admits(int sequence,int work); }
    List<NativeSolarWork4.Definition> emitterDefinitions(String parameter)throws IOException {
        return emitterDefinitions(parameter,null,null);
    }
    List<NativeSolarWork4.Definition> emitterDefinitions(String parameter,String geometry)throws IOException {
        return emitterDefinitions(parameter,null,geometry);
    }
    List<NativeSolarWork4.Definition> emitterDefinitions(String parameter,EmitterSelection selected,String geometry)throws IOException {
        var source=installationInput(parameters.get(parameter));
        var models=source.getAsJsonObject("particle_models");
        if(models!=null)registerParticleModels(models);
        var works=source.getAsJsonArray("works");
        var result=new ArrayList<NativeSolarWork4.Definition>(works.size());
        for(var value:works){
            var row=value.getAsJsonObject();
            if(selected==null||selected.admits(Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),row.get("work_index").getAsInt()))
                result.add(registerEmitter(row));
        }
        registerGeometry(geometry);
        return result;
    }
    void installEmitters(String parameter)throws IOException {installEmitters(parameter,null);}
    void installEmitters(String parameter,String geometry)throws IOException {installEmitters(parameter,null,geometry);}
    void installEmitters(String parameter,EmitterSelection selected,String geometry)throws IOException {
        var source=installationInput(parameters.get(parameter));
        var models=source.getAsJsonObject("particle_models");
        if(models!=null)registerParticleModels(models);
        for(var value:source.getAsJsonArray("works")){
            var row=value.getAsJsonObject();
            if(selected==null||selected.admits(Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),row.get("work_index").getAsInt()))
                registerEmitter(row);
        }
        registerGeometry(geometry);
    }
    private NativeSolarWork4.Definition registerEmitter(JsonObject row){
        var definition=particleDefinitions.register(row);
        for(var selected:definition.particles()){
            if(selected.dynamicIndex()==-1)continue;
            var particle=row.getAsJsonArray("particles").get(selected.ordinal()).getAsJsonObject();
            if(particle.has("dynamic_selection_proof"))registerDynamicParticleCandidates(
                    definition.sequence(),selected.dynamicIndex(),particle.getAsJsonObject("dynamic_selection_proof").getAsJsonArray("candidates"));
        }
        return definition;
    }
    private void registerGeometry(String geometry)throws IOException{
        if(geometry!=null&&registeredParticleGeometry.add(geometry))
            registerParticleModels(installationInput(parameters.get(geometry)).getAsJsonObject("particle_models"));
    }
    private void registerParticleModels(JsonObject models){
        for(var entry:models.entrySet())particleDefinitions.registerModel(entry.getKey(),entry.getValue().getAsString());
    }
    void registerParticleWork(JsonObject source){particleDefinitions.register(source);}
    void registerParticleWorks(java.util.Collection<List<NativeSolarWork4.Definition>> sources){particleDefinitions.registerWorks(sources);}
    NativeSolarWork4.Definition particleWorkDefinition(int sequence,int work){return particleDefinitions.require(sequence,work);}
    NativeSolarWork4.InitialState particleWorkInitialState(int sequence,int work){return particleDefinitions.initialState(sequence,work);}
    void registerDynamicParticles(NativeSolarDynamicParticles.Source source){particleDefinitions.registerDynamic(source);}
    void registerDynamicParticleCandidates(int sequence,int index,JsonArray candidates){
        particleDefinitions.registerDynamic(sequence,index,candidates);
    }
    void registerParticleModel(String tag,String model){particleDefinitions.registerModel(tag,model);}
    void registerParticleModels(Map<String,String> models){particleDefinitions.registerModels(models);}
    /** The selected Work5 definitions are the dependency inventory for posed surfaces.
     * Registration belongs to CPU preparation; the renderer consumes it before casts. */
    void registerPosedSurfaceMaterials(Map<Integer,String> selected){
        for(var entry:selected.entrySet())posedSurfaceMaterials.computeIfAbsent(entry.getKey(),key->new java.util.LinkedHashSet<>()).add(entry.getValue());
    }
    Map<Integer,Set<String>> posedSurfaceMaterials(){
        var result=new LinkedHashMap<Integer,Set<String>>();
        posedSurfaceMaterials.forEach((stage,tags)->result.put(stage,Set.copyOf(tags)));
        return Map.copyOf(result);
    }
    Set<String> registeredParticleTags(){return particleDefinitions.particleTags();}
    Map<String,String> registeredParticleModels(){return particleDefinitions.modelBindings();}
    NativeSolarMcFlareRenderer.Definition registerFlare(String[] parameters,NativeSolarWork39.Element[] elements)throws IOException {
        return registerFlare(new NativeSolarMcFlareRenderer.Definition(List.of(parameters),List.of(elements)));
    }
    NativeSolarMcFlareRenderer.Definition registerFlare(NativeSolarMcFlareRenderer.Definition definition)throws IOException {
        var tags=definition.parameters();
        if(!flareParameters.containsKey(tags))
            flareParameters.put(tags,new NativeSolarWork39Parameters(this,tags));
        flareDefinitions.putIfAbsent(definition,null);
        return definition;
    }
    void prepareFlareShaders()throws IOException {
        var selected=new java.util.LinkedHashSet<Integer>();
        for(var definition:flareDefinitions.keySet())for(var element:definition.elements())selected.add(element.material());
        if(selected.isEmpty())return;
        NativeSolarMcFlareRenderer.addPassMaterials(selected);
        for(int tag:selected){
            String id=java.util.HexFormat.of().withUpperCase().toHexDigits(tag);
            shaderSources.prepareRaster(stageText(id,"Vertex"),stageText(id,"Pixel"));
        }
    }
    void prepareRegisteredFlares(NativeSolarMaterialGl device,NativeSolarWork39Gl.GeometryStore geometry)throws IOException {
        for(var entry:flareDefinitions.entrySet()){
            if(entry.getValue()!=null)continue;
            var definition=entry.getKey();
            var prepared=NativeSolarMcFlareRenderer.prepare(this,device,definition,flareParameters.get(definition.parameters()));
            geometry.prepare(prepared);
            entry.setValue(prepared);
        }
    }
    NativeSolarMcFlareRenderer.Prepared flare(NativeSolarMcFlareRenderer.Definition definition){return Objects.requireNonNull(flareDefinitions.get(definition),"Flare source was not installed in this generation");}
    byte[] originalResource(String tag) throws IOException {
        var existing=decodedOriginalResources.get(tag);
        if(existing==null){existing=read(Objects.requireNonNull(originalResources.get(tag),"Pinned original source resource missing"));decodedOriginalResources.put(tag,existing);}
        return existing.clone();
    }
    JsonObject sceneData(String key) throws IOException { return json(Objects.requireNonNull(scene.get(key),"Required source scene attachment missing")); }
    // Borrowed only inside the immutable renderer binding. Public mutable readers keep their copy.
    JsonObject modelDefinition(String tag) throws IOException {
        var source=Objects.requireNonNull(models.get(tag),"Owned model missing");
        return published?definition(new JsonResource(source)):json(source);
    }
    JsonObject model(String tag) throws IOException {return json(Objects.requireNonNull(models.get(tag),"Owned model missing"));}
    JsonObject skeleton(String tag) throws IOException {return json(Objects.requireNonNull(skeletons.get(tag),"Owned skeleton missing"));}
    ModelBuffer modelBufferData(String tag) throws IOException {
        return modelBufferResource(tag).data();
    }
    int modelBufferBytes(String tag) throws IOException {return modelBufferResource(tag).data().payload.length;}
    private ModelBufferResource modelBufferResource(String tag) throws IOException {
        var existing=decodedModelBuffers.get(tag);if(existing!=null)return existing;
        JsonObject row=Objects.requireNonNull(modelBuffers.get(tag),"Owned model buffer missing");
        var header=row.getAsJsonObject("header");var payload=row.getAsJsonObject("payload");
        int stride=modelBufferStride(tag);
        var hp=new JsonResource(header);var pp=new JsonResource(payload);
        String identity=stride+":"+hp.sha256()+":"+hp.bytes()+":"+pp.sha256()+":"+pp.bytes();
        PreparedContent.Decoder<ModelBuffer,IOException> decode=()->new ModelBuffer(stride,read(hp.location()),read(pp.location()),hp.sha256(),pp.sha256());
        var data=bundled(resources)?MODEL_CONTENT.resolve(identity,decode):decode.decode();
        var key=new NativeSolarMaterialGl.SourceBufferKey(tag,hp.sha256(),pp.sha256(),data.stride(),data.payload.length);
        var prepared=new ModelBufferResource(data,key);decodedModelBuffers.put(tag,prepared);return prepared;
    }
    /** Immutable original model bytes belong to the device generation, not to
     * an individual mesh/particle renderer. Diagnostic byte getters still copy. */
    int uploadModelBuffer(NativeSolarMaterialGl device,String tag) throws IOException {
        var source=modelBufferResource(tag);
        return device.uploadSourceModelBuffer(source.key(),source.data().payload);
    }
    byte[] modelBuffer(String tag) throws IOException {return modelBufferData(tag).payload();}
    byte[] modelBufferHeader(String tag) throws IOException {return modelBufferData(tag).header();}
    int modelBufferStride(String tag) {
        JsonElement stride=Objects.requireNonNull(modelBuffers.get(tag),"Owned model buffer missing").get("stride");
        return stride==null||stride.isJsonNull()?0:stride.getAsInt(); //0 labels index data; its width remains in the actual header.
    }
    List<JsonObject> modelEntities() throws IOException {
        List<JsonObject> rows=new ArrayList<>();
        for(JsonElement row:sceneData("modelEntities").getAsJsonArray("entities"))rows.add(row.getAsJsonObject());
        return List.copyOf(rows);
    }
    List<Stage> allStages(){return stages;}

    NativeSolarMaterialGl.TextureView screenLut(String tag){
        return uploadedTextures.get(tag+":false");
    }
    /** The source-selected sRGB view is a separate key, even when payloads match.
     * All original mips and BC4 volume decoding are taken from the staged receipt.
     */
    NativeSolarMaterialGl.TextureView uploadTexture(NativeSolarMaterialGl device,String tag,boolean srgb) throws IOException {
        String key=tag+":"+srgb;var existing=uploadedTextures.get(key);if(existing!=null)return existing;
        JsonObject source=Objects.requireNonNull(textures.get(tag),"Original texture missing");
        List<NativeSolarMaterialGl.NativeMip> mips=new ArrayList<>();
        for(JsonElement element:source.getAsJsonArray("mips")) {
            JsonObject mip=element.getAsJsonObject();mips.add(new NativeSolarMaterialGl.NativeMip(mip.get("level").getAsInt(),
                mip.get("width").getAsInt(),mip.get("height").getAsInt(),mip.get("depth").getAsInt(),
                mip.get("upload_offset").getAsInt(),mip.get("upload_bytes").getAsInt()));
        }
        int format=source.get("original_DXGI_format").getAsInt();
        if(srgb&&(format==34||format==35||format==80||format==83))throw new IllegalArgumentException("This original normalized texture has no source sRGB view");
        var definition=new NativeSolarMaterialGl.NativeTexture(tag,format,source.get("original_mip_count").getAsInt(),
            source.get("depth").getAsInt(),srgb,source.get("upload_storage").getAsString().equals("decoded_original_BC4_to_R32_FLOAT"),mips,
            new int[]{0,0,0,0}); //D3D typed Load OOB is zero; this is not a missing-resource substitute.
        byte[] bytes=read(source.getAsJsonObject("upload_payload"));
        boolean cube=source.has("source_dimension")&&source.get("source_dimension").getAsString().equals("Cube");
        if(cube&&source.get("original_array_size").getAsInt()!=6)throw new IOException("Selected source cube face count differs");
        // Both upload paths consume the complete mip chain synchronously.
        // Only the texture view belongs to the generation.
        var payload=org.lwjgl.system.MemoryUtil.memAlloc(bytes.length);
        try{
            payload.put(bytes).flip();
            var view=cube?device.uploadOriginalCube(definition,payload):device.uploadOriginalTexture(definition,payload);
            uploadedTextures.put(key,view);
            return view;
        }finally{org.lwjgl.system.MemoryUtil.memFree(payload);}
    }
    Map<String,Object> particleTextures(Stage source){
        return uploadedMaterialTextures.get(source);
    }
    Map<String,Object> materialTextureProviders(NativeSolarMaterialGl device,Stage source) throws IOException {
        var existing=uploadedMaterialTextures.get(source);if(existing!=null)return existing;
        device.prepareMaterialSamplers(source.prepared());
        Map<String,Object> result=new LinkedHashMap<>();
        // Frame resources belong to the same prepared version as material views.
        for(var entry:frameTextureTags.entrySet())if(source.prepared().readsResource(entry.getKey())){
            var view=uploadTexture(device,entry.getValue(),false);
            result.put(entry.getKey(),new NativeSolarOwnedMaterialBindings.SourceResourceView(view.dimension(),view.scalarKind(),view));
        }
        for(var texture:source.prepared().materialTextures()) {
            if(texture.sourceSrgb()==null)throw new IOException("Original texture view metadata is unresolved: "+source.material()+" "+texture.tag());
            var view=uploadTexture(device,texture.tag(),texture.srgb());
            result.put(texture.providerKey(),new NativeSolarOwnedMaterialBindings.SourceResourceView(view.dimension(),view.scalarKind(),view));
        }
        var prepared=Map.copyOf(result);uploadedMaterialTextures.put(source,prepared);return prepared;
    }
    /** 524B50 op60 ->5274E8 indexes the material's 16-byte resource table,
     * not its final shader SRV register. 52750E..551 reads the resolved texture
     * header's width/height/depth/mip count (+22/+24/+26/+2D). */
    private Map<String,Map<String,NativeSolarSourceTfx.Prepared>> framePrograms=Map.of();

    private static Map<String,NativeSolarSourceTfx.Prepared> prepareFrameScope(JsonObject scopes,String name) {
        var scope=scopes.getAsJsonObject(name);
        var stages=scope.getAsJsonObject("source").getAsJsonObject("stages");
        var ast=scope.getAsJsonObject("AST");
        return Map.of(
                "Vertex",NativeSolarSourceTfx.prepare(stages.getAsJsonObject("Vertex").getAsJsonArray("cbuffer"),ast.getAsJsonObject("Vertex")),
                "Pixel",NativeSolarSourceTfx.prepare(stages.getAsJsonObject("Pixel").getAsJsonArray("cbuffer"),ast.getAsJsonObject("Pixel")));
    }
    Map<String,NativeSolarSourceTfx.Prepared> framePrograms(String scope){return framePrograms.get(scope);}

    // Render-thread factory. The evaluator owns only this generation's
    // programs and numeric operations. Per-view results live on Frame.
    private final Map<NativeSolarOriginalMath,NativeSolarMcFrameBindings> frameEvaluators=new java.util.IdentityHashMap<>();
    NativeSolarMcFrameBindings frameBindings(NativeSolarOriginalMath math){
        return frameEvaluators.computeIfAbsent(math,key->new NativeSolarMcFrameBindings(this,key));
    }

    private void prepareMaterialDimensions() {
        materialDimensions=new java.util.IdentityHashMap<>();
        for(Stage stage:stages) {
            var inputs=stage.prepared().textureDimensions();
            if(inputs.isEmpty())continue;
            Map<String,float[]> resolved=HashMap.newHashMap(inputs.size());
            for(var input:inputs) {
                var texture=textures.get(input.tag());
                resolved.put(input.providerKey(),new float[]{texture.get("width").getAsInt(),texture.get("height").getAsInt(),
                        texture.get("depth").getAsInt(),texture.get("original_mip_count").getAsInt()});
            }
            materialDimensions.put(stage,resolved);
        }
    }
    Map<String,float[]> materialScalarProviders(Stage stage,Map<String,float[]> actual) {
        var dimensions=materialDimensions.get(stage);
        if(dimensions==null)return actual;
        return NativeRenderBindings.duringBind(actual,dimensions);
    }
    /** Drop only cached device identities during resource reload. The device
     * owns deletion; source bytes and logical effects are recreated separately.
     */
    void forgetDeviceTextures(){uploadedTextures.clear();uploadedMaterialTextures.clear();}

    private JsonObject json(JsonObject source) throws IOException { return json(new JsonResource(source)); }
    private JsonObject json(JsonResource key) throws IOException {
        if(!published){
            rawParameters.add(key);
            installationOnly.remove(key);
        }
        return definition(key).deepCopy();
    }
    private JsonObject definition(JsonResource key) throws IOException {
        var decoded=decodedJson.get(key);
        if(decoded==null){
            decoded=bundled(resources)?JSON_CONTENT.resolve(key.sha256(),()->new SourceJsonCopies().adoptParsed(parse(read(key.location()))))
                :new SourceJsonCopies().adoptParsed(parse(read(key.location())));
            decodedJson.put(key,decoded);
        }
        return decoded;
    }
    private static JsonObject parse(byte[] data) {
        return com.atlanticpho.destiny2mod.resource.manager.PinnedJson.read(data);
    }
    private static JsonObject catalogInput(ResourceProvider provider,String path)throws IOException {
        return com.atlanticpho.destiny2mod.resource.manager.PinnedJson.catalog(readInput(provider,ResourceLocation.parse(path)));
    }
    private byte[] read(JsonObject source) throws IOException {
        return read(ResourceLocation.parse(source.get("resource").getAsString()));
    }
    private byte[] read(ResourceLocation location)throws IOException {
        var bytes=readInput(resources,location);
        sourceReads++;sourceBytes+=bytes.length;return bytes;
    }
    private static byte[] readInput(ResourceProvider provider,ResourceLocation name)throws IOException {
        if(provider instanceof SkillInputBundle bundle){
            byte[] data=bundle.read(name);
            if(data!=null)return data;
        }
        try(var in=provider.getResourceOrThrow(name).open()){
            return in.readAllBytes();
        }
    }
    // Installed definitions own shared names for the lifetime of this catalog.
    private static void takeEntries(JsonObject source,Map<String,JsonObject> target){
        for(var entry:source.entrySet())target.putIfAbsent(entry.getKey(),entry.getValue().getAsJsonObject());
    }
}
