package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL41;
import org.lwjgl.opengl.GL42;
import org.lwjgl.opengl.GL43;
import org.lwjgl.opengl.GL44;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.EXTTextureFilterAnisotropic;
import org.lwjgl.BufferUtils;

/** Shared material/device source. Production admission and opt-in development
 * diagnostics are separate; running a diagnostic never grants acceptance. */
final class NativeSolarMaterialGl {

    record StageText(String material,String stage,NativeSolarSourceAssets.Wrapper wrapper,
                     NativeSolarOwnedParticleRuntime.RegisterAbi layout) {
        StageText(String material,String stage,String originalWrapper,String wrapperId,JsonObject originalAbi) {
            this(material,stage,originalWrapper,wrapperId,new NativeSolarOwnedParticleRuntime.RegisterAbi(originalAbi));
        }
        StageText(String material,String stage,String originalWrapper,String wrapperId,NativeSolarOwnedParticleRuntime.RegisterAbi layout) {
            this(material,stage,NativeSolarSourceAssets.Wrapper.of(originalWrapper,wrapperId),layout);
        }
        StageText {
            if(material==null||stage==null||wrapper==null||layout==null)
                throw new IllegalArgumentException("Pinned complete source-canvas wrapper required");
        }
        String originalWrapper(){return wrapper.text();}
        String wrapperId(){return wrapper.resourceId();}
        String bindingIdentity(){return layout.identity();}
        JsonObject originalAbi() { return layout.copy(); }
    }
    record StageProgram(int program,StageText source,ProgramBindings bindings,SkillMaterialParameters material,int route,int motionLane) {
        // Routes can share a program while reading count from different rows.
        StageProgram(int program,StageText source,ProgramBindings bindings,SkillMaterialParameters material,int route){
            this(program,source,bindings,material,route,source.stage().equals("Compute")
                    ?SkillParticleKernels.motionLane(source.originalWrapper()):-1);
        }
        StageProgram(int program,StageText source,ShaderKey key) {
            this(program,source,key,"");
        }
        StageProgram(int program,StageText source,ShaderKey key,String prefix) {
            this(program,source,new ProgramBindings(program,key.materialParameters()!=null,source.layout(),key.route()>=0,prefix,source.stage()),key.materialParameters(),key.route());
        }
    }
    /** Final GLSL includes every adapter and semantic-location replacement.
     * The resource path identifies the catalog entry; it cannot identify a
     * field/Song/diagnostic variant by itself. */
    record LinkConfiguration(boolean capturePosition,boolean retainAttachedShader) {}
    // Cold resource indexing and live draws share these keys. Keep component order and
    // null semantics without bootstrapping nested ObjectMethods call sites on first use.
    record ShaderKey(String material,String stage,String originalWrapperId,Object programSource,
                     String bindingIdentity,LinkConfiguration linking,boolean privateState,SkillMaterialParameters materialParameters,int route) {
        @Override public int hashCode(){
            int h=java.util.Objects.hashCode(material);
            h=31*h+java.util.Objects.hashCode(stage);
            h=31*h+java.util.Objects.hashCode(originalWrapperId);
            h=31*h+java.util.Objects.hashCode(programSource);
            h=31*h+java.util.Objects.hashCode(bindingIdentity);
            h=31*h+java.util.Objects.hashCode(linking);
            h=31*h+Boolean.hashCode(privateState);
            h=31*h+java.util.Objects.hashCode(materialParameters);
            return 31*h+route;
        }
        @Override public boolean equals(Object value){
            if(this==value)return true;
            return value instanceof ShaderKey other
                    &&java.util.Objects.equals(material,other.material)
                    &&java.util.Objects.equals(stage,other.stage)
                    &&java.util.Objects.equals(originalWrapperId,other.originalWrapperId)
                    &&java.util.Objects.equals(programSource,other.programSource)
                    &&java.util.Objects.equals(bindingIdentity,other.bindingIdentity)
                    &&java.util.Objects.equals(linking,other.linking)
                    &&privateState==other.privateState
                    &&java.util.Objects.equals(materialParameters,other.materialParameters)
                    &&route==other.route;
        }
        ShaderKey kernel(Object program,String abi,int lane){
            return new ShaderKey(material,stage,originalWrapperId,program,abi,linking,false,materialParameters,lane);
        }
        ShaderKey parameterized(Object program,SkillMaterialParameters values){
            return new ShaderKey(material,stage,originalWrapperId,program,bindingIdentity,linking,false,values,-1);
        }
        Executable executable(){
            return new Executable(stage,programSource,bindingIdentity,linking,privateState?this:null);
        }
    }
    // The driver executable can be shared within one GL generation. Source
    // identity still belongs to the material (including dispatch validation).
    private record Executable(String stage,Object finalSource,Object abi,LinkConfiguration linking,ShaderKey owner){
        @Override public int hashCode(){
            int h=java.util.Objects.hashCode(stage);
            h=31*h+java.util.Objects.hashCode(finalSource);
            h=31*h+java.util.Objects.hashCode(abi);
            h=31*h+java.util.Objects.hashCode(linking);
            return 31*h+java.util.Objects.hashCode(owner);
        }
        @Override public boolean equals(Object value){
            if(this==value)return true;
            return value instanceof Executable other
                    &&java.util.Objects.equals(stage,other.stage)
                    &&java.util.Objects.equals(finalSource,other.finalSource)
                    &&java.util.Objects.equals(abi,other.abi)
                    &&java.util.Objects.equals(linking,other.linking)
                    &&java.util.Objects.equals(owner,other.owner);
        }
    }
    private record Request(StageText source,ShaderKey key,ProgramSelection selection){}
    private record PipelineKey(int vertex,int pixel) {
        @Override public int hashCode(){
            int h=vertex;
            return 31*h+pixel;
        }
        @Override public boolean equals(Object value){
            if(this==value)return true;
            return value instanceof PipelineKey other
                    &&vertex==other.vertex
                    &&pixel==other.pixel;
        }
    }
    private record StageIdentity(String material,String stage,String wrapper,String abi){
        @Override public int hashCode(){
            int h=java.util.Objects.hashCode(material);
            h=31*h+java.util.Objects.hashCode(stage);
            h=31*h+java.util.Objects.hashCode(wrapper);
            return 31*h+java.util.Objects.hashCode(abi);
        }
        @Override public boolean equals(Object value){
            if(this==value)return true;
            return value instanceof StageIdentity other
                    &&java.util.Objects.equals(material,other.material)
                    &&java.util.Objects.equals(stage,other.stage)
                    &&java.util.Objects.equals(wrapper,other.wrapper)
                    &&java.util.Objects.equals(abi,other.abi);
        }
        StageIdentity(StageText source){this(source.material(),source.stage(),source.wrapperId(),source.bindingIdentity());}
    }
    private record ProgramSelection(StageIdentity source,Map<String,Integer> locations,boolean songSurface,boolean fieldTransport,LinkConfiguration linking){
        @Override public int hashCode(){
            int h=java.util.Objects.hashCode(source);
            h=31*h+java.util.Objects.hashCode(locations);
            h=31*h+Boolean.hashCode(songSurface);
            h=31*h+Boolean.hashCode(fieldTransport);
            return 31*h+java.util.Objects.hashCode(linking);
        }
        @Override public boolean equals(Object value){
            if(this==value)return true;
            return value instanceof ProgramSelection other
                    &&java.util.Objects.equals(source,other.source)
                    &&java.util.Objects.equals(locations,other.locations)
                    &&songSurface==other.songSurface
                    &&fieldTransport==other.fieldTransport
                    &&java.util.Objects.equals(linking,other.linking);
        }
        ProgramSelection { locations=Map.copyOf(locations); }
    }
    private record RasterSelection(StageIdentity vertex,StageIdentity pixel,boolean songSurface,boolean fieldTransport,
                                   LinkConfiguration vertexLink,LinkConfiguration pixelLink) {
        @Override public int hashCode(){
            int h=java.util.Objects.hashCode(vertex);
            h=31*h+java.util.Objects.hashCode(pixel);
            h=31*h+Boolean.hashCode(songSurface);
            h=31*h+Boolean.hashCode(fieldTransport);
            h=31*h+java.util.Objects.hashCode(vertexLink);
            return 31*h+java.util.Objects.hashCode(pixelLink);
        }
        @Override public boolean equals(Object value){
            if(this==value)return true;
            return value instanceof RasterSelection other
                    &&java.util.Objects.equals(vertex,other.vertex)
                    &&java.util.Objects.equals(pixel,other.pixel)
                    &&songSurface==other.songSurface
                    &&fieldTransport==other.fieldTransport
                    &&java.util.Objects.equals(vertexLink,other.vertexLink)
                    &&java.util.Objects.equals(pixelLink,other.pixelLink);
        }
    }
    record SourceBufferKey(String tag,String headerSha256,String payloadSha256,int stride,int payloadBytes) {}
    static ShaderKey shaderKey(StageText source,String actualSource,LinkConfiguration linking,Object programSource) {
        // Ordinary bind() replaces every declared CB, sampler and typed load.
        // Keep optional writes outside that contract local to their material.
        boolean privateState=linking.capturePosition()||linking.retainAttachedShader()
                ||actualSource.contains("McSquallLayer")
                ||actualSource.contains("McThermiteGrade")||actualSource.contains("McSolarSparkWidth")
                ||actualSource.contains("C_u");
        // Viewport height is written on every draw. The field adapter has its own
        // source and requires an explicit origin for every particle field draw.
        return new ShaderKey(source.material(),source.stage(),source.wrapperId(),programSource,source.layout().renderLayout(),linking,privateState,null,-1);
    }
    private record TextureSampler(String name,int texture,int sampler,int location,int yFlipped) {}
    private record TypedLoad(String name,int texture,int location,int yFlipped,int mipCount,int outOfBounds) {}
    /** Linked-program reflection has the same lifetime as its GL program. No
     * register parsing, JSON copying or uniform lookup is needed at draw time. */
    private static final class ProgramBindings {
        final int program;
        final String header;
        final boolean parameterized,routed;
        ProgramBindings pixel;
        boolean used;
        boolean matches(StageText source,ShaderKey key){
            return parameterized==(key.materialParameters()!=null)&&routed==(key.route()>=0)
                    &&header.equals(source.layout().renderLayout());
        }
        StageProgram attach(StageText source,ShaderKey key){
            return matches(source,key)?new StageProgram(program,source,this,key.materialParameters(),key.route())
                    :new StageProgram(program,source,key);
        }
        final Map<String,Integer> buffers;
        final SkillUniformStream.Plan parameters;
        int lastHeight;
        final List<TextureSampler> pairs;
        final List<TypedLoad> loads;
        final Map<Integer,Integer> typedUavLoads;
        final int fieldOriginShift,thermiteGrade,sparkWidth,targetHeight,squallLayer;
        final int materialWords,kernel;
        int installedRoute=-1;
        private int samplerBase=-1;
        boolean samples(int slot){
            for(int i=0;i<pairs.size();i++)if(pairs.get(i).texture()==slot&&pairs.get(i).location()>=0)return true;
            for(int i=0;i<loads.size();i++)if(loads.get(i).texture()==slot&&loads.get(i).location()>=0)return true;
            return false;
        }
        // Locations belong to this linked stage. Textures can change every
        // draw, but texture-unit indices change only with the stage pairing.
        int samplerUnits(int id,int first){
            if(first==samplerBase)return first+pairs.size()+loads.size();
            int unit=first;
            for(var pair:pairs)GL41.glProgramUniform1i(id,pair.location(),unit++);
            for(var load:loads)GL41.glProgramUniform1i(id,load.location(),unit++);
            samplerBase=first;
            return unit;
        }
        SkillMaterialParameters installed;
        private int bufferSlots,imageSlots;
        ProgramBindings(int program,boolean parameterized,NativeSolarOwnedParticleRuntime.RegisterAbi layout,boolean routed,String prefix,String stage) {
            this.program=program;
            header=layout.renderLayout();
            this.parameterized=parameterized;
            this.routed=routed;
            kernel=routed?GL20.glGetUniformLocation(program,prefix+SkillParticleKernels.SELECT):-1;
            layout.forEachUav((name,dimension)->{
                int end=register(name)+1;
                if(dimension.equals("Buffer"))bufferSlots=Math.max(bufferSlots,end);
                else imageSlots=Math.max(imageSlots,end);
            });
            materialWords=parameterized?GL20.glGetUniformLocation(program,prefix+SkillMaterialParameters.NAME+"[0]"):-1;
            var cb=new java.util.LinkedHashMap<String,Integer>();
            var bankSet=layout.bindingNames("cbuffers");
            parameters=!stage.equals("Compute")||bankSet.size()==0?null:SkillUniformStream.Plan.reflect(program,stage,prefix,bankSet);
            if(parameters==null)for(var name:bankSet)cb.put(name,GL20.glGetUniformLocation(program,prefix+name+"[0]"));
            // The shared executable may contain a bank absent in its first
            // route. Resolve its locations once, before any of the routes draw.
            if(routed)for(int i=0;i<16;i++){
                String name="C_cb"+i;
                if(!cb.containsKey(name)){
                    int loc=GL20.glGetUniformLocation(program,prefix+name+"[0]");
                    if(loc>=0)cb.put(name,loc);
                }
            }
            buffers=Map.copyOf(cb);
            var pairList=new ArrayList<TextureSampler>();
            for(var name:layout.bindingNames("texture_sampler_pairs")) {
                int texture=register(layout.pairRegister(name,"texture"));
                pairList.add(new TextureSampler(name,texture,register(layout.pairRegister(name,"sampler")),
                        GL20.glGetUniformLocation(program,prefix+name),GL20.glGetUniformLocation(program,prefix+"C_t"+texture+"_sourceYFlipped")));
            }
            pairs=List.copyOf(pairList);
            var loadList=new ArrayList<TypedLoad>();
            for(var tag:layout.bindingNames("loads")) {
                loadList.add(new TypedLoad(tag,register(tag),GL20.glGetUniformLocation(program,prefix+"C_"+tag+"_load"),
                        GL20.glGetUniformLocation(program,prefix+"C_"+tag+"_sourceYFlipped"),GL20.glGetUniformLocation(program,prefix+"C_"+tag+"_mipCount"),
                        GL20.glGetUniformLocation(program,prefix+"C_"+tag+"_outOfBounds")));
            }
            loads=List.copyOf(loadList);
            if(parameters!=null&&parameters.second()>=0)
                GL41.glProgramUniform1i(program,parameters.second(),pairs.size()+loads.size());
            var uav=new HashMap<Integer,Integer>();
            for(var name:layout.bindingNames("original_typed_UAV_loads"))
                uav.put(register(name),GL20.glGetUniformLocation(program,prefix+"C_"+name+"_outOfBounds"));
            typedUavLoads=Map.copyOf(uav);
            squallLayer=GL20.glGetUniformLocation(program,prefix+"McSquallLayer");
            fieldOriginShift=GL20.glGetUniformLocation(program,prefix+"SourceMcFieldOriginShift");
            thermiteGrade=GL20.glGetUniformLocation(program,prefix+"McThermiteGrade");
            sparkWidth=GL20.glGetUniformLocation(program,prefix+"McSolarSparkWidth");
            targetHeight=GL20.glGetUniformLocation(program,prefix+"SourceMcTargetHeight");
        }
    }
    record SourceComputeCommand(String material,NativeSolarOwnedMaterialBindings.BoundStage bindings,
                                int groupsX,int groupsY,int groupsZ) {
        SourceComputeCommand {
            if(material==null || bindings==null || groupsX<0 || groupsY<0 || groupsZ<0)
                throw new IllegalArgumentException("Actual material and original dispatch dimensions required");
        }
    }
    record RasterPipeline(int pipeline,StageProgram vertex,StageProgram pixel) {
        // A single particle pass binds VS then PS to consecutive units. It never
        // runs compute, framebuffer setup or resource retirement in this scope.
        int units(){var vs=vertex.bindings();var ps=pixel.bindings();
            return vs.pairs.size()+vs.loads.size()+ps.pairs.size()+ps.loads.size();}
        int buffers(){return Math.max(vertex.bindings().bufferSlots,pixel.bindings().bufferSlots);}
        int images(){return Math.max(vertex.bindings().imageSlots,pixel.bindings().imageSlots);}
        NativeSolarGlScope drawScope(){return new NativeSolarGlScope(units(),buffers(),images());}
    }
    /** OOB bits are explicit native typed-view semantics, not a dummy texture.
     * A buffer view may have a nonzero original SSBO range.
     */
    record StorageIdentity(String kind,int allocation) {
        StorageIdentity { if(!kind.equals("buffer") && !kind.equals("texture") || allocation<=0)throw new IllegalArgumentException("Actual GL allocation identity required"); }
    }
    record TextureView(int texture,int target,int mipCount,String dimension,String scalarKind,int[] originalOobBits,StorageIdentity storage,
                       boolean sourceYFlipped) {
        TextureView(int texture,int target,int mipCount,String dimension,String scalarKind,int[] originalOobBits,StorageIdentity storage) {
            this(texture,target,mipCount,dimension,scalarKind,originalOobBits,storage,false);
        }
        TextureView {
            if(texture<=0 || mipCount<1 || dimension==null || scalarKind==null
                    || originalOobBits==null || originalOobBits.length!=4 || storage==null)
                throw new IllegalArgumentException("Real typed original texture view required");
            originalOobBits=originalOobBits.clone();
            if(sourceYFlipped&&!dimension.equals("2D"))throw new IllegalArgumentException("Framebuffer Y orientation only applies to a 2D view");
        }
        TextureView withSourceYFlipped(boolean flip) {return new TextureView(texture,target,mipCount,dimension,scalarKind,originalOobBits,storage,flip);}
    }
    record BufferView(int buffer,long offset,long bytes) {
        BufferView { if(buffer<=0 || offset<0 || bytes<=0)throw new IllegalArgumentException("Original UAV buffer range required"); }
    }
    /** One MC buffer allocation can be read as a typed texture buffer and
     * written as an SSBO. Binding kind selects the view, not a second storage.
     */
    record BufferViews(TextureView shaderView,BufferView unorderedView) {
        BufferViews {
            if(shaderView==null||unorderedView==null||!shaderView.dimension().equals("Buffer")
                    ||!shaderView.storage().equals(new StorageIdentity("buffer",unorderedView.buffer())))
                throw new IllegalArgumentException("MC SRV/UAV views must alias the same buffer allocation");
        }
    }
    record ImageView(int texture,int level,boolean layered,int layer,int internalFormat,int[] originalOobBits,StorageIdentity storage) {
        ImageView {
            if(texture<=0 || level<0 || layer<0 || storage==null || originalOobBits==null || originalOobBits.length!=4)
                throw new IllegalArgumentException("Original typed image view and Load format defaults required");
            originalOobBits=originalOobBits.clone();
        }
    }
    record Attachment(TextureView actualView,int level,Integer originalLayer) {}
    record Framebuffer(int framebuffer,List<Attachment> colors,Attachment depth,int originalWidth,int originalHeight) {
        Framebuffer { colors=List.copyOf(colors); }
    }
    record SceneTarget(int storageTexture,NativeSolarSceneTargets.Shape originalShape,NativeSolarSceneTargets.Format originalFormat,
                       TextureView attachmentView,TextureView shaderView,ImageView unorderedView) {}
    record NativeMip(int level,int width,int height,int depth,int byteOffset,int byteCount) {}
    record NativeTexture(String tag,int originalDxgi,int originalMipCount,int depth,boolean sourceSrgb,
                         boolean decodedOriginalBc4,List<NativeMip> allOriginalMips,int[] originalOobBits) {
        NativeTexture {
            if(tag==null || originalMipCount<1 || depth<1 || allOriginalMips==null
                    || allOriginalMips.size()!=originalMipCount || originalOobBits==null || originalOobBits.length!=4)
                throw new IllegalArgumentException("Complete original native texture/mip layout required");
            allOriginalMips=List.copyOf(allOriginalMips);originalOobBits=originalOobBits.clone();
        }
    }

    private final Map<NativeSolarOwnedMaterialBindings.SamplerDescriptor,Integer> actualSamplers=new HashMap<>();
    private final Map<PipelineKey,RasterPipeline> sourcePipelines=new HashMap<>();
    private final Map<ProgramSelection,StageProgram> preparedPrograms=new HashMap<>();
    private final Map<RasterSelection,RasterPipeline> preparedRasters=new HashMap<>();
    private record HostRaster(String vertex,String pixel) {}
    private final Map<HostRaster,Integer> hostRasterPrograms=new HashMap<>();
    private final Map<String,Integer> hostComputePrograms=new HashMap<>();
    private final Map<SourceBufferKey,Integer> sourceModelBuffers=new HashMap<>();
    private final java.util.Set<Integer> resourceBuffers=new java.util.HashSet<>();
    private final Map<Integer, Long> mcStorageCapacities = new HashMap<>();
    private final List<Integer> ownedTextures=new ArrayList<>(),ownedBuffers=new ArrayList<>();
    private final Set<Integer> sourceTextures=new HashSet<>();
    private final Set<Integer> generationTextures=new HashSet<>(),generationFramebuffers=new HashSet<>();

    /** Called exactly at the end of generation construction, before any world
     * installer. Menu light volumes, atmosphere and buffer views have the
     * lifetime of their producers, even across disconnect or dimension change. */
    void finishGenerationStorage(){
        generationTextures.addAll(ownedTextures);
        generationFramebuffers.addAll(ownedFramebuffers);
        resourceBuffers.addAll(ownedBuffers);
        resourceBuffers.removeAll(sourceModelBuffers.values());
    }
    private final Map<Executable,StageProgram> ownedPrograms=new HashMap<>();
    private final List<Integer> ownedPipelines=new ArrayList<>();
    private final List<Integer> ownedFramebuffers=new ArrayList<>();
    private RasterPipeline boundRaster;
    NativeSolarMcSceneLight pendingAmbient;
    NativeSolarMcAtmosphere pendingAtmosphere;
    // Run producers before selecting a program, sampler base, SSBO or UAV.
    // Unused pass-through frame bindings alone do not require a texture.
    private void prepareScene(StageProgram stage,NativeSolarOwnedMaterialBindings.BoundStage bound){
        var layout=stage.bindings();
        if(layout.pairs.isEmpty()&&layout.loads.isEmpty())return;
        var order=bound.originalResourceBindOrder();
        for(int i=0;i<order.size();i++){
            var b=order.get(i);
            if(!(b.sourceResource() instanceof NativeSolarOwnedMaterialBindings.SourceResourceView view))continue;
            Object texture=view.originalBacking();
            if(pendingAmbient!=null&&pendingAmbient.supplies(texture)&&layout.samples(b.slot()))
                pendingAmbient.resolve();
            if(pendingAtmosphere!=null&&pendingAtmosphere.supplies(texture)&&layout.samples(b.slot()))
                pendingAtmosphere.resolve();
            if(pendingAmbient==null&&pendingAtmosphere==null)break;
        }
    }
    private int reservedTextureUnits,reservedBufferSlots,reservedImageSlots;
    private final WriteVisibility pendingShaderWrites=new WriteVisibility();
    private final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<TextureView> textures=
            new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
    private final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<NativeSolarOwnedMaterialBindings.SamplerDescriptor> samplers=
            new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
    private final int storageAlignment;
    private final Map<Integer,TextureView> boundTextureUnits=new HashMap<>();
    private final Map<Integer,StorageIdentity> boundStorageBuffers=new HashMap<>(),boundImages=new HashMap<>();
    record OriginalBufferLookup(boolean originalInvalid,StorageIdentity actualAllocation) {
        OriginalBufferLookup {
            if(originalInvalid!=(actualAllocation==null))
                throw new IllegalArgumentException("Original valid/invalid buffer lookup must be explicit");
        }
    }

    private final ShaderSources shaderSources;
    NativeSolarMaterialGl(){this(new ShaderSources());}
    private final org.lwjgl.opengl.GLCapabilities context;
    private ProgramTransfer transfer;
    private final SkillUniformStream parameters;
    private NativeSolarOwnedMaterialBindings.BoundStage secondRows;
    private TextureView secondInput;
    private int firstGroups,extraGroups;
    private final it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap previousSpans=new it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap();
    private final java.util.BitSet consumedSpans=new java.util.BitSet();

    NativeSolarMaterialGl(ShaderSources shaderSources) { this(shaderSources,null); }
    NativeSolarMaterialGl(ShaderSources shaderSources,ProgramTransfer transfer) {
        RenderSystem.assertOnRenderThread();
        this.shaderSources=shaderSources;
        parameters=new SkillUniformStream();
        parameters.prepare();
        context=GL.getCapabilities();
        storageAlignment=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_OFFSET_ALIGNMENT);
        if(transfer!=null&&transfer.context==context){
            this.transfer=transfer;
            transfer.receiver=this;
        }
    }

    /** Render-thread hand-off for a single reload. Keep only pristine program
     * names. Pipelines, reflection and source assets remain generation-local. */
    static final class ProgramTransfer implements AutoCloseable {
        private final org.lwjgl.opengl.GLCapabilities context=GL.getCapabilities();
        private final Map<Executable,ProgramBindings> available=new HashMap<>();
        private NativeSolarMaterialGl receiver;
        private int reused,compiled,skippedCompiles,restoredSelections;
        private long compileNanos,checkNanos;
        @Override public void close(){
            if(receiver!=null)receiver.transfer=null;
            receiver=null;
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info(
                "[SkillStages] reused={} compiled={} discarded={} compileMs={} issueMs={} checkMs={} parallel={} identicalCompilesSaved={}",
                reused,compiled,available.size(),(compileNanos+checkNanos)/1_000_000.0,
                compileNanos/1_000_000.0,checkNanos/1_000_000.0,context.GL_ARB_parallel_shader_compile,skippedCompiles);
            for(var binding:available.values())GL20.glDeleteProgram(binding.program);
            available.clear();
            if(restoredSelections!=0)com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug(
                    "[SkillStages] restored selections before source adaptation={}",restoredSelections);
        }
    }

    void detachUnused(ProgramTransfer next){
        if(context!=next.context)return;
        ownedPrograms.entrySet().removeIf(entry->{
            var key=entry.getKey();var stage=entry.getValue();
            var binding=stage.bindings();
            // Transfer locations with the linked GL object. Never carry a used uniform bank,
            // a previous source wrapper or a previous resource provider across the boundary.
            if(binding.used||(binding.pixel!=null&&binding.pixel.used)||key.linking().capturePosition()||key.linking().retainAttachedShader())return false;
            next.available.put(key,binding);
            return true;
        });
    }

    /** Reserve the complete catalog ABI before lazy raster creation. A source
     * material first reached later in a cast must not escape the outer saved
     * GL scope just because its pipeline did not exist on an earlier frame.
     */
    void reserveCompleteSourceBindings(java.util.Collection<NativeSolarSourceAssets.Stage> stages) {
        RenderSystem.assertOnRenderThread();for(var stage:stages) {
            reserveSourceBindingRange(stage.stage(),stage.source().layout());
        }
    }
    private void reserveSourceBindingRange(String stage,NativeSolarOwnedParticleRuntime.RegisterAbi layout) {
        int count=layout.sampledUnits();
        reservedTextureUnits=Math.max(reservedTextureUnits,stage.equals("Compute")?count+1:2*count);
        layout.forEachUav((name,dimension)->{
            int slots=register(name)+1;
            if(dimension.equals("Buffer"))reservedBufferSlots=Math.max(reservedBufferSlots,slots);
            else reservedImageSlots=Math.max(reservedImageSlots,slots);
        });
    }

    /** Actual shader ABIs determine the modified resource slots, rather than
     * assuming Minecraft had zero programs, textures, samplers or image views.
     */
    NativeSolarGlScope beginCompleteSourceScope() {
        RenderSystem.assertOnRenderThread();int textureUnits=reservedTextureUnits,bufferSlots=reservedBufferSlots,imageSlots=reservedImageSlots;
        //Ranges are immutable per source and accumulated when loaded. Walking
        //all programs here deep-copied every ABI for every individual draw.
        textureUnits=Math.max(textureUnits,Math.max(3,GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE)-GL13.GL_TEXTURE0+1));
        return new NativeSolarGlScope(textureUnits,bufferSlots,imageSlots);
    }

    /** Host-generated scene data still obeys the caller's pixel-unpack/PBO
     * contract. Original asset uploads retain their separate native layouts.
     */
    static void uploadHostFloatTexture(TextureView view,int width,int height,int depth,float[] rgba) {
        RenderSystem.assertOnRenderThread();if(rgba.length!=width*height*depth*4||!view.scalarKind().equals("float"))
            throw new IllegalArgumentException("A complete host RGBA float image is required");
        int target=view.dimension().equals("3D")?GL12.GL_TEXTURE_3D:GL11.GL_TEXTURE_2D;
        if(target==GL11.GL_TEXTURE_2D&&depth!=1)throw new IllegalArgumentException("2D host texture depth differs");
        int previous=GL11.glGetInteger(target==GL12.GL_TEXTURE_3D?GL12.GL_TEXTURE_BINDING_3D:GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(target,view.texture());
        try(var unpack=target==GL12.GL_TEXTURE_3D?UploadState.packed3D():UploadState.packed2D()) {
            if(target==GL12.GL_TEXTURE_3D)GL12.glTexSubImage3D(target,0,0,0,0,width,height,depth,GL11.GL_RGBA,GL11.GL_FLOAT,rgba);
            else GL11.glTexSubImage2D(target,0,0,0,width,height,GL11.GL_RGBA,GL11.GL_FLOAT,rgba);
        } finally {GL11.glBindTexture(target,previous);}
    }

    /** Separate programs retain D3D's independent VS/PS CB registers. A single
     * linked C_cb0 uniform would incorrectly merge different material values.
     */
    RasterPipeline createRaster(StageText vertex,StageText pixel) {
        if(!vertex.material().equals(pixel.material()))
            throw new IllegalArgumentException("An explicit original cross-material pairing is required");
        return createOriginalRasterPair(vertex,pixel);
    }
    RasterPipeline createOriginalRasterPair(StageText vertex,StageText pixel) {
        return createOriginalRasterPair(vertex,pixel,false,false);
    }
    /** Separate owned MC vertex transport; the original 64-byte pipeline is retained. */
    RasterPipeline createSongSurfaceRaster(StageText vertex,StageText pixel) {
        if(!"80A5A64E".equals(vertex.material())||!vertex.material().equals(pixel.material()))
            throw new IllegalArgumentException("Original Song paid-body material required");
        return createOriginalRasterPair(vertex,pixel,true,false);
    }
    /** Selected only by the actual category22 field draw, independently of
     * material identity or ordinary scene/body shader use. */
    RasterPipeline createFieldRaster(StageText vertex,StageText pixel) {
        if(!vertex.material().equals(pixel.material()))
            throw new IllegalArgumentException("An explicit original cross-material pairing is required");
        return createOriginalRasterPair(vertex,pixel,false,true);
    }
    private RasterPipeline createOriginalRasterPair(StageText vertex,StageText pixel,boolean songSurface,boolean fieldTransport) {
        RenderSystem.assertOnRenderThread();
        if(!vertex.stage().equals("Vertex") || !pixel.stage().equals("Pixel"))
            throw new IllegalArgumentException("Original paired material VS/PS required");
        var selection=new RasterSelection(new StageIdentity(vertex),new StageIdentity(pixel),songSurface,fieldTransport,linking(vertex),linking(pixel));
        var prepared=preparedRasters.get(selection);if(prepared!=null)return prepared;
        var semantics=semantics(vertex,pixel);
        StageProgram vs=createStage(vertex,semantics,songSurface,false),ps=createStage(pixel,semantics,false,fieldTransport);
        var key=new PipelineKey(vs.program(),ps.program());var existing=sourcePipelines.get(key);
        if(existing!=null){
            var alias=new RasterPipeline(existing.pipeline(),vs,ps);
            preparedRasters.put(selection,alias);return alias;
        }
        int pipeline=GL41.glGenProgramPipelines();ownedPipelines.add(pipeline);
        GL41.glUseProgramStages(pipeline,GL41.GL_VERTEX_SHADER_BIT,vs.program());
        GL41.glUseProgramStages(pipeline,GL41.GL_FRAGMENT_SHADER_BIT,ps.program());
        // Resolve sampler indices for this actual pairing before validation.
        // Shared stages can be paired with a different base later in bind().
        int base=vs.bindings().samplerUnits(vs.program(),0);
        ps.bindings().samplerUnits(ps.program(),base);
        GL41.glValidateProgramPipeline(pipeline);
        if(GL41.glGetProgramPipelinei(pipeline,GL20.GL_VALIDATE_STATUS)==GL11.GL_FALSE)
            throw new IllegalStateException("Invalid source pipeline "+vertex.material()+"/"+pixel.material()+": "+GL41.glGetProgramPipelineInfoLog(pipeline));
        var result=new RasterPipeline(pipeline,vs,ps);sourcePipelines.put(key,result);preparedRasters.put(selection,result);return result;
    }

    private static Map<String,Integer> semantics(StageText vertex,StageText pixel){
        Map<String,Integer> semantics=new LinkedHashMap<>();
        vertex.layout.linkOutputs(semantics);
        pixel.layout.checkInputs(semantics);
        return semantics;
    }

    /** Only immutable CPU products cross the reload barrier. A selection includes
     * the wrapper digest, ABI, varyings, transport options and link configuration.
     * No GL handles or references to the previous device, pack or scene escape. */
    static final class ShaderSources {
        private record Prepared(String text,ShaderKey key){}
        record Snapshot(Map<ProgramSelection,ShaderKey> entries){}
        private Map<ProgramSelection,Prepared> entries=new HashMap<>();
        private Map<ProgramSelection,ShaderKey> installed=new HashMap<>();
        // Only the particle batch enumerates its complete raster/compute set.
        // Mesh variants and external diagnostic wrappers can still need GLSL.
        private final Set<NativeSolarSourceAssets.Wrapper> particleInputs=new HashSet<>();
        private int adaptations;
        // References to the published selection index only during the hand-off.
        private Map<ProgramSelection,ShaderKey> prior=Map.of();
        private long characters;
        private Prepared prepare(StageText source,ProgramSelection selection){
            var prepared=entries.get(selection);
            if(prepared!=null)return prepared;
            // The requested selection already includes material, stage, wrapper, ABI and link options.
            var previous=prior.get(selection);
            if(previous!=null&&previous.route()<0)return new Prepared(null,previous);
            String text=adaptedSource(source,selection.locations(),selection.songSurface(),selection.fieldTransport());
            prepared=new Prepared(text,shaderKey(source,text,selection.linking(),selection));
            entries.put(selection,prepared);adaptations++;characters+=text.length();
            return prepared;
        }
        void prepareRaster(StageText vertex,StageText pixel){
            var locations=semantics(vertex,pixel);
            prepare(vertex,new ProgramSelection(new StageIdentity(vertex),locations,false,false,linking(vertex)));
            prepare(pixel,new ProgramSelection(new StageIdentity(pixel),locations,false,false,linking(pixel)));
        }
        void restore(Snapshot snapshot){
            prior=snapshot.entries();
        }
        Snapshot snapshot(){
            // Publication follows successful finish() of all the link batches.
            for(var input:particleInputs)input.finishParticleLink();
            particleInputs.clear();
            // Do not pin the builder tables for the rest of the world lifetime.
            // Late mesh selections get a fresh mutable index, outside this snapshot.
            var keys=installed;
            prior=Map.of();
            entries=new HashMap<>();
            installed=new HashMap<>();
            characters=0;
            return new Snapshot(keys);
        }
        int adaptations(){return adaptations;}
        long characters(){return characters;}
    }

    StageProgram createCompute(StageText compute) {
        RenderSystem.assertOnRenderThread();if(!compute.stage().equals("Compute"))throw new IllegalArgumentException("Original Compute stage required");
        return createStage(compute,Map.of());
    }

    private StageProgram createStage(StageText source,Map<String,Integer> locations) {
        return createStage(source,locations,false,false);
    }
    /** Pure preparation shared by actual GL compilation and identity checks. */
    static String adaptedSource(StageText source,Map<String,Integer> locations,boolean songSurface,boolean fieldTransport) {
        JsonObject abi=source.layout().fields("texture_sampler_pairs","loads","resources","cbuffers","function","signature");
        String code=source.originalWrapper();
        if(source.stage().equals("Compute"))code=SkillParticleKernels.motionWidth(code);
        String wrapper=NativeSolarTextureOriginAdapter.adapt(code,abi);
        wrapper=NativeSolarFieldOriginAdapter.adapt(wrapper,source.stage(),fieldTransport);
        wrapper=NativeThermiteParticlePresentation.adapt(wrapper,source.material(),source.stage());
        wrapper=NativeSolarSparkPresentation.adapt(wrapper,source.material(),source.stage());
        wrapper=NativeHammerOfSolBoneZeroPosition.adapt(wrapper,source.material(),source.stage());
        if(songSurface)wrapper=NativeSongOfFlameSurfaceVertexAdapter.adapt(wrapper,source);
        boolean vertex=source.stage().equals("Vertex");
        if(locations.isEmpty()&&!vertex)return wrapper;
        var result=new StringBuilder(wrapper.length()+64+32*locations.size()).append(wrapper);
        for(var e:locations.entrySet()){
            String token=(vertex?"out":"in")+" vec4 Native_"+e.getKey()+";";
            insertBefore(result,token,"layout(location="+e.getValue()+") ");
        }
        if(vertex)insertBefore(result,"void main()", "out gl_PerVertex { vec4 gl_Position; };\n");
        return result.toString();
    }
    private static void insertBefore(StringBuilder text,String token,String prefix){
        for(int i=text.indexOf(token);i>=0;i=text.indexOf(token,i+prefix.length()+token.length()))
            text.insert(i,prefix);
    }
    private StageProgram createStage(StageText source,Map<String,Integer> locations,boolean songSurface,boolean fieldTransport) {
        var selection=selection(source,locations,songSurface,fieldTransport);
        submit(source,selection,null);
        return preparedPrograms.get(selection);
    }
    static ProgramSelection selection(StageText source,Map<String,Integer> locations,boolean songSurface,boolean fieldTransport){
        return new ProgramSelection(new StageIdentity(source),locations,songSurface,fieldTransport,linking(source));
    }

    /** Queue only the particle stages requested by the current installation.
     * Issue links first so the driver can overlap them. No context changes or
     * driver-wide thread settings. Validate before reflecting or making a VAO. */
    final class LinkBatch implements AutoCloseable {
        private final int limit=Math.clamp(Runtime.getRuntime().availableProcessors()*2,4,16);
        private final Set<ProgramSelection> submitted=new HashSet<>();
        private final Map<ProgramSelection,StageText> requests=new LinkedHashMap<>();
        private final Map<Executable,PendingLink> pending=new LinkedHashMap<>();
        private final Map<RasterSelection,StagePair> pairs=new LinkedHashMap<>();
        private record StagePair(ProgramSelection vertex,ProgramSelection pixel) {}
        void compute(StageText source){
            requests.putIfAbsent(selection(source,Map.of(),false,false),source);
        }
        void raster(StageText vertex,StageText pixel,boolean fieldTransport){
            var locations=semantics(vertex,pixel);
            var vs=selection(vertex,locations,false,false);
            var ps=selection(pixel,locations,false,fieldTransport);
            pairs.put(new RasterSelection(vs.source(),ps.source(),false,fieldTransport,vs.linking(),ps.linking()),new StagePair(vs,ps));
            requests.putIfAbsent(vs,vertex);
            requests.putIfAbsent(ps,pixel);
        }
        private record ParameterBank(Object representative){}
        private record Shape(String stage,String layout,LinkConfiguration link,int size,int fingerprint){}
        private void factorMaterialParameters(){
            var groups=new HashMap<Shape,List<PendingLink>>();
            for(var item:pending.values()){
                var key=item.key;
                if(key.privateState()||key.materialParameters()!=null)continue;
                String text=item.wrapper;
                var shape=new Shape(key.stage(),key.bindingIdentity(),key.linking(),text.length(),SkillMaterialParameters.shape(text));
                groups.computeIfAbsent(shape,k->new ArrayList<>(2)).add(item);
            }
            for(var family:groups.values()){
                if(family.size()<2)continue;
                var variants=SkillMaterialParameters.match(family);
                if(variants==null)continue;
                String shared=variants[0].sharedSource(family.getFirst().wrapper);
                var first=family.getFirst();
                var bank=new ParameterBank(first.key.programSource());
                var key=first.key.parameterized(bank,variants[0]);
                if(pending.containsKey(key.executable())||ownedPrograms.containsKey(key.executable()))continue;
                var link=new PendingLink(first.source,key,first.selections.getFirst().selection(),shared);
                link.selections.clear();
                for(int i=0;i<variants.length;i++){
                    var item=family.get(i);
                    pending.remove(item.pendingKey);
                    for(var req:item.selections){
                        var actual=req.key().parameterized(bank,variants[i]);
                        // Keep the original selector, including the complete ABI and
                        // adapter identity. Only the executable is common.
                        link.selections.add(new Request(req.source(),actual,req.selection()));
                        shaderSources.installed.put(req.selection(),actual);
                    }
                }
                pending.put(key.executable(),link);
            }
        }
        private void groupKernels(){
            var groups=new HashMap<SkillParticleKernels.Signature,List<Candidate>>();
            for(var link:pending.values()){
                var key=link.key;
                if(key.privateState()||key.route()>=0||link.wrapper.length()>32768)continue;
                // In addition to matching declarations, compare reflected
                // resource names, register pairs, typed reads and write slots.
                var resources=link.source.layout().fields("texture_sampler_pairs","loads","original_typed_UAV_loads",
                        "original_typed_UAVs","resources");
                var part=SkillParticleKernels.parse(key.stage(),link.wrapper,resources.toString());
                if(part==null)continue;
                groups.computeIfAbsent(part.signature(),k->new ArrayList<>()).add(new Candidate(link,part));
            }
            for(var group:groups.values()){
                if(group.size()<2)continue;
                // A stage can have many material aliases. The first requester
                // varies with parallel definition discovery. Use the complete
                // alias set so a process restart keeps the same driver key.
                group.sort(java.util.Comparator.comparing(Candidate::anchor)
                        .thenComparing(c->c.link.wrapper)
                        .thenComparing(c->c.link.key.bindingIdentity()));
                for(int from=0;from<group.size();){
                    var signature=group.get(from).part.signature();
                    int end=from,chars=signature.header().length()+signature.ports().length();
                    // Charge the shared declarations once. Use a uniform route
                    // across the draw, never branch on a varying or particle ID.
                    while(end<group.size()&&end-from<8){
                        var part=group.get(end).part;
                        int n=part.sourceLength();
                        if(chars+n>81920)break;
                        chars+=n;end++;
                    }
                    if(end-from>=2)combine(group.subList(from,end));
                    from=end;
                }
            }
        }
        record Candidate(PendingLink link,SkillParticleKernels.Part part,String anchor){
            Candidate(PendingLink link,SkillParticleKernels.Part part){
                this(link,part,earliest(link));
            }
            private static String earliest(PendingLink link){
                String name=link.source.material();
                for(var req:link.selections)if(req.source().material().compareTo(name)<0)name=req.source().material();
                return name;
            }
        }
        private void combine(List<Candidate> group){
            var first=group.getFirst().link;
            var text=SkillParticleKernels.assemble(group);
            if(text==null)return;
            var kernel=new ArrayList<Object>(group.size());
            for(int i=0;i<group.size();i++)kernel.add(group.get(i).link.key.programSource());
            var abi=first.key.bindingIdentity();
            var key=first.key.kernel(kernel,abi,0);
            if(pending.containsKey(key.executable())||ownedPrograms.containsKey(key.executable()))return;
            var merged=new PendingLink(first.source,key,first.selections.getFirst().selection(),text);
            merged.selections.clear();
            for(int i=0;i<group.size();i++){
                var link=group.get(i).link;
                pending.remove(link.pendingKey);
                for(var request:link.selections){
                    var actual=request.key().kernel(kernel,abi,i);
                    merged.selections.add(new Request(request.source(),actual,request.selection()));
                    shaderSources.installed.put(request.selection(),actual);
                }
            }
            // Raster ownership is decided after both sides have been grouped.
            if(!key.stage().equals("Compute")){pending.put(key.executable(),merged);return;}
            var reuse=transfer==null?null:transfer.available.remove(key.executable());
            if(reuse==null){pending.put(key.executable(),merged);return;}
            var physical=reuse.attach(first.source,key);
            ownedPrograms.put(key.executable(),physical);
            transfer.reused++;
            for(var req:merged.selections)associate(physical,req);
        }
        // Plan connected components from actual raster selections. One full
        // program per edge only saves objects on sparse components (trees).
        // Dense graphs stay separate. Bound extra source as well as program
        // count, and never install part of a linked VS/PS on another pipeline.
        private void linkRasterPairs(){
            var links=new HashMap<ProgramSelection,PendingLink>();
            for(var link:pending.values())if(!link.key.stage().equals("Compute"))
                for(var req:link.selections)links.put(req.selection(),link);
            var peers=new LinkedHashMap<PendingLink,Set<PendingLink>>();
            var outside=new HashSet<PendingLink>();
            for(var pair:pairs.values()){
                var vs=links.get(pair.vertex());var ps=links.get(pair.pixel());
                if(vs==null||ps==null){if(vs!=null)outside.add(vs);if(ps!=null)outside.add(ps);continue;}
                peers.computeIfAbsent(vs,k->new HashSet<>()).add(ps);
                peers.computeIfAbsent(ps,k->new HashSet<>()).add(vs);
            }
            var seen=new HashSet<PendingLink>();
            var joint=new HashSet<PendingLink>();
            for(var root:peers.keySet()){
                if(!seen.add(root))continue;
                var group=new ArrayList<PendingLink>();group.add(root);
                long original=0,extra=0;int degree=0;boolean blocked=false;
                for(int i=0;i<group.size();i++){
                    var item=group.get(i);var neighbors=peers.get(item);
                    if(item.key.privateState()||outside.contains(item))blocked=true;
                    original+=item.wrapper.length();
                    extra+=(neighbors.size()-1L)*item.wrapper.length();degree+=neighbors.size();
                    for(var next:neighbors)if(seen.add(next))group.add(next);
                }
                if(!blocked&&degree==2*(group.size()-1)&&extra<=65536&&extra<=original)
                    joint.addAll(group);
            }
            for(var item:joint)pending.remove(item.pendingKey);
            var edges=new LinkedHashMap<PendingLink,Map<PendingLink,PendingLink>>();
            for(var entry:pairs.entrySet()){
                var pair=entry.getValue();
                var vs=links.get(pair.vertex());var ps=links.get(pair.pixel());
                if(!joint.contains(vs))continue;
                var destinations=edges.computeIfAbsent(vs,k->new HashMap<>());
                var linked=destinations.get(ps);
                if(linked==null){
                    linked=new PendingLink(vs.source,vs.key,vs.selections.getFirst().selection(),vs.wrapper);
                    linked.selections.clear();linked.selections.addAll(vs.selections);
                    linked.join(ps);
                    destinations.put(ps,linked);
                    if(pending.putIfAbsent(linked.identity,linked)!=null)
                        throw new IllegalStateException("Repeated raster edge");
                }
                linked.outputs.put(entry.getKey(),new JointSelection(pair.vertex(),pair.pixel()));
            }
            // Transfer by the full final pair. Never adopt half a program
            // when a resource pack changes only the other stage.
            if(transfer!=null)for(var it=pending.values().iterator();it.hasNext();){
                var link=it.next();
                if(link.key.stage().equals("Compute"))continue;
                var program=transfer.available.remove(link.identity);
                if(program!=null){
                    link.program=program.program;
                    link.install(program);
                    transfer.reused++;
                    it.remove();
                }
            }
        }
        // A program selection identifies the verified source, register ABI, varyings,
        // transport and link options. Adopt only intact, pristine executables.
        // A changed sibling must never turn half of a joined raster into a standalone stage.
        private void restorePrograms(){
            if(transfer==null||transfer.available.isEmpty()||shaderSources.prior.isEmpty())return;
            var candidates=new HashMap<Executable,PendingLink>();
            var matched=new HashSet<ProgramSelection>();
            for(var entry:requests.entrySet()){
                var sel=entry.getKey();
                var key=shaderSources.prior.get(sel);
                if(key==null||preparedPrograms.containsKey(sel))continue;
                // Routed raster programs are regrouped together before pair
                // linking. Keeping one route out can shift the remaining lanes.
                if(key.route()>=0&&!key.stage().equals("Compute"))continue;
                var identity=key.executable();
                if(!transfer.available.containsKey(identity))continue;
                var source=entry.getValue();
                var link=candidates.get(identity);
                if(link==null)candidates.put(identity,new PendingLink(source,key,sel,null));
                else link.selections.add(new Request(source,key,sel));
                matched.add(sel);
            }
            // Decide joint membership from the final two executable keys. A
            // selection can participate in several edges. Replay all those edges
            // together, otherwise let the ordinary planner rebuild the component.
            // Different material selectors can share the same executable
            // (kernel routes or a factored parameter bank). Keep the entire
            // executable together, not just matching selector objects.
            var blocked=new HashSet<Executable>();
            var joints=new LinkedHashMap<Executable,PendingLink>();
            for(var entry:pairs.entrySet()){
                var pair=entry.getValue();
                var v=pair.vertex();var p=pair.pixel();
                var vk=shaderSources.prior.get(v);var pk=shaderSources.prior.get(p);
                if(vk==null||pk==null||vk.route()>=0||pk.route()>=0||matched.contains(v)||matched.contains(p)
                        ||preparedPrograms.containsKey(v)||preparedPrograms.containsKey(p)){
                    if(vk!=null)blocked.add(vk.executable());
                    if(pk!=null)blocked.add(pk.executable());
                    continue;
                }
                var identity=paired(vk,pk);
                if(!transfer.available.containsKey(identity)){
                    blocked.add(vk.executable());
                    blocked.add(pk.executable());
                    continue;
                }
                var link=joints.get(identity);
                if(link==null){
                    link=new PendingLink(requests.get(v),vk,v,null);
                    link.join(new PendingLink(requests.get(p),pk,p,null));
                    joints.put(identity,link);
                }else{
                    link.selections.add(new Request(requests.get(v),vk,v));
                    link.fragment.selections.add(new Request(requests.get(p),pk,p));
                }
                link.outputs.put(entry.getKey(),new JointSelection(v,p));
            }
            boolean changed;
            do{
                changed=false;
                for(var it=joints.values().iterator();it.hasNext();){
                    var link=it.next();
                    var v=link.key.executable();
                    var p=link.fragment.key.executable();
                    if(!blocked.contains(v)&&!blocked.contains(p))continue;
                    it.remove();
                    changed|=blocked.add(v);
                    changed|=blocked.add(p);
                }
            }while(changed);
            for(var link:joints.values()){
                for(var edge:link.outputs.values()){matched.add(edge.vertex());matched.add(edge.pixel());}
                adopt(link);
            }
            for(var link:candidates.values())adopt(link);
            for(var sel:matched){
                var source=requests.remove(sel);
                reserveSourceBindingRange(source.stage(),source.layout());
                shaderSources.installed.put(sel,shaderSources.prior.get(sel));
                shaderSources.entries.remove(sel);
                shaderSources.particleInputs.add(source.wrapper());
            }
            transfer.restoredSelections+=matched.size();
        }
        private void adopt(PendingLink link){
            var binding=transfer.available.remove(link.identity);
            link.program=binding.program;
            try(link){link.install(binding);transfer.reused++;}
        }
        void finish(){
            restorePrograms();
            requests.forEach((selection,source)->submit(source,selection,this));
            requests.clear();
            // Group CPU requests by final source. The number of pending driver
            // objects is bounded even when thousands of materials are selected.
            factorMaterialParameters();
            groupKernels();
            linkRasterPairs();
            var work=new ArrayList<>(pending.values());
            work.sort(java.util.Comparator.comparing((PendingLink link)->link.key.stage())
                    .thenComparing(link->link.wrapper));
            for(int first=0;first<work.size();first+=limit){
                int end=Math.min(first+limit,work.size());
                long start=transfer==null?0:System.nanoTime();
                for(int i=first;i<end;i++){
                    var item=work.get(i);
                    item.issue(i==first?null:work.get(i-1));
                }
                if(transfer!=null)transfer.compileNanos+=System.nanoTime()-start;
                for(int i=first;i<end;i++)work.get(i).publish();
                // All shaders are detached or explicitly retained by their
                // individual program before releasing temporary names.
                for(int i=first;i<end;i++){
                    var link=work.set(i,null);
                    link.close();
                    pending.remove(link.pendingKey);
                }
            }
            pending.clear();
        }
        @Override public void close(){
            for(var link:pending.values())link.close();
            pending.clear();
        }
    }
    private record JointSelection(ProgramSelection vertex,ProgramSelection pixel) {}
    private static final java.util.regex.Pattern UNIFORM_NAME=java.util.regex.Pattern.compile(
            "\\buniform\\s+\\w+\\s+([A-Za-z_]\\w*)");
    // The two stages own distinct constant banks, selectors and samplers.
    // Namespace uniform tokens only; leave attributes and varyings intact.
    private static String vertexNamespace(String text){
        int at=text.indexOf('\n')+1;
        if(at==0||!text.startsWith("#version"))throw new IllegalArgumentException("Missing particle GLSL version");
        var declarations=UNIFORM_NAME.matcher(text);
        var code=new StringBuilder(text.length()+384).append(text,0,at);
        while(declarations.find()){
            String name=declarations.group(1);
            code.append("#define ").append(name).append(" McVS_").append(name).append('\n');
        }
        return code.append(text,at,text.length()).toString();
    }
    private static Executable paired(ShaderKey vertex,ShaderKey pixel){
        return new Executable("Raster",vertex.executable(),pixel.executable(),DEFAULT_LINK,null);
    }
    final class PendingLink implements AutoCloseable {
        final StageText source;
        final ShaderKey key;
        final List<Request> selections=new ArrayList<>(1);
        final String wrapper;
        int shader,fragmentShader,program;
        boolean ownsShader;
        Executable identity,pendingKey;
        PendingLink fragment;
        Map<RasterSelection,JointSelection> outputs;
        PendingLink(StageText source,ShaderKey key,ProgramSelection selection,String wrapper){
            this.wrapper=wrapper;
            identity=pendingKey=key.executable();
            this.source=source;
            this.key=key;
            selections.add(new Request(source,key,selection));
        }
        void join(PendingLink pixel){
            fragment=pixel;
            identity=pendingKey=paired(key,pixel.key);
            outputs=new LinkedHashMap<>();
        }
        void issue(PendingLink previous){
            int type=switch(source.stage()){
                case "Vertex"->GL20.GL_VERTEX_SHADER;
                case "Pixel"->GL20.GL_FRAGMENT_SHADER;
                case "Compute"->GL43.GL_COMPUTE_SHADER;
                default->throw new IllegalArgumentException("Unknown source stage");
            };
            // Even isolated executables can share a transient shader object.
            if(fragment==null&&previous!=null&&previous.fragment==null&&!key.linking().retainAttachedShader()&&!previous.key.linking().retainAttachedShader()
                    &&source.stage().equals(previous.source.stage())&&wrapper.equals(previous.wrapper)){
                shader=previous.shader;
                if(transfer!=null)transfer.skippedCompiles++;
            }else{
                ownsShader=true;
                shader=GL20.glCreateShader(type);
                GL20.glShaderSource(shader,SkillUniformStream.lower(fragment==null?wrapper:vertexNamespace(wrapper),
                        source.stage(),type==GL43.GL_COMPUTE_SHADER&&SkillParticleKernels.motionLane(source.originalWrapper())>=0));
                GL20.glCompileShader(shader);
            }
            program=GL20.glCreateProgram();
            if(fragment==null)GL41.glProgramParameteri(program,GL41.GL_PROGRAM_SEPARABLE,GL11.GL_TRUE);
            else{
                fragmentShader=GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
                GL20.glShaderSource(fragmentShader,fragment.wrapper);
                GL20.glCompileShader(fragmentShader);
                GL20.glAttachShader(program,fragmentShader);
            }
            GL20.glAttachShader(program,shader);
            GL20.glLinkProgram(program);
        }
        void publish(){
            long start=transfer==null?0:System.nanoTime();
            if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==GL11.GL_FALSE)
                throw new IllegalStateException(source.material()+"/"+source.stage()+": "+GL20.glGetShaderInfoLog(shader));
            if(fragment!=null&&GL20.glGetShaderi(fragmentShader,GL20.GL_COMPILE_STATUS)==GL11.GL_FALSE)
                throw new IllegalStateException(fragment.source.material()+"/Pixel: "+GL20.glGetShaderInfoLog(fragmentShader));
            if(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)==GL11.GL_FALSE)
                throw new IllegalStateException(source.material()+"/"+source.stage()+": "+GL20.glGetProgramInfoLog(program));
            if(!key.linking().retainAttachedShader())GL20.glDetachShader(program,shader);
            if(transfer!=null){transfer.compiled++;transfer.checkNanos+=System.nanoTime()-start;}
            if(fragment!=null)GL20.glDetachShader(program,fragmentShader);
            install(null);
        }
        void install(ProgramBindings previous){
            if(fragment!=null){
                boolean matched=previous!=null&&previous.matches(source,key)&&previous.pixel!=null
                        &&previous.pixel.matches(fragment.source,fragment.key);
                var vertex=matched?previous.attach(source,key):new StageProgram(program,source,key,"McVS_");
                var pixel=matched?previous.pixel.attach(fragment.source,fragment.key):new StageProgram(program,fragment.source,fragment.key);
                vertex.bindings().pixel=pixel.bindings();
                // One complete program owns both stages and their sampler bases.
                // Resolve mixed sampler types before first use, never during
                // a cast. A pristine transfer already passed driver validation.
                int base=vertex.bindings().samplerUnits(program,0);
                pixel.bindings().samplerUnits(program,base);
                if(fragmentShader!=0){
                    GL20.glValidateProgram(program);
                    if(GL20.glGetProgrami(program,GL20.GL_VALIDATE_STATUS)==GL11.GL_FALSE)
                        throw new IllegalStateException("Particle pair "+source.material()+": "+GL20.glGetProgramInfoLog(program));
                }
                if(ownedPrograms.putIfAbsent(identity,vertex)!=null)throw new IllegalStateException("Duplicate linked particle pair");
                program=0;
                var stages=new HashMap<ProgramSelection,StageProgram>();
                var required=new HashSet<ProgramSelection>();
                for(var pair:outputs.values()){required.add(pair.vertex());required.add(pair.pixel());}
                jointStages(stages,vertex,selections,required);
                jointStages(stages,pixel,fragment.selections,required);
                for(var entry:outputs.entrySet()){
                    var pair=entry.getValue();
                    var raster=new RasterPipeline(0,stages.get(pair.vertex()),stages.get(pair.pixel()));
                    sourcePipelines.putIfAbsent(new PipelineKey(vertex.program(),pixel.program()),raster);
                    preparedRasters.put(entry.getKey(),raster);
                }
                return;
            }
            var result=ownedPrograms.get(identity);
            if(result==null){
                result=previous!=null?previous.attach(source,key):new StageProgram(program,source,key);
                ownedPrograms.put(identity,result);
                program=0;
            }
            for(var request:selections)associate(result,request);
        }
        private void jointStages(Map<ProgramSelection,StageProgram> stages,StageProgram linked,List<Request> requests,Set<ProgramSelection> required){
            for(var req:requests){
                if(!required.contains(req.selection()))continue;
                var k=req.key();
                // Only preparedRasters consumes joint program stages. A separable
                // shader lookup must never retain a second key for this link.
                stages.put(req.selection(),new StageProgram(linked.program(),req.source(),
                        linked.bindings(),k.materialParameters(),k.route()));
            }
        }
        @Override public void close(){
            if(fragmentShader!=0)GL20.glDeleteShader(fragmentShader);
            fragmentShader=0;
            if(shader!=0&&ownsShader)GL20.glDeleteShader(shader);
            shader=0;
            if(program!=0){GL20.glDeleteProgram(program);program=0;}
        }
    }
    private void associate(StageProgram physical,Request request){
        var logical=physical.source()==request.source()?physical:
                new StageProgram(physical.program(),request.source(),physical.bindings(),request.key().materialParameters(),request.key().route());
        preparedPrograms.put(request.selection(),logical);
    }
    private void submit(StageText source,ProgramSelection selection,LinkBatch batch){
        if(preparedPrograms.containsKey(selection)||batch!=null&&!batch.submitted.add(selection))return;
        reserveSourceBindingRange(source.stage(),source.layout());
        var cpu=shaderSources.prepare(source,selection);
        shaderSources.installed.put(selection,cpu.key());
        shaderSources.entries.remove(selection);
        if(batch!=null)shaderSources.particleInputs.add(source.wrapper());
        var key=cpu.key();
        var identity=key.executable();
        var shared=ownedPrograms.get(identity);
        if(shared!=null){associate(shared,new Request(source,key,selection));return;}
        if(transfer!=null&&(batch==null||key.stage().equals("Compute"))){
            var program=transfer.available.get(identity);
            if(program!=null){
                var result=program.attach(source,key);
                ownedPrograms.put(identity,result);
                transfer.available.remove(identity);
                transfer.reused++;
                preparedPrograms.put(selection,result);
                return;
            }
        }
        // Rematerialize text only for selections without a live program.
        var text=cpu.text();
        if(text==null){
            text=adaptedSource(source,selection.locations(),selection.songSurface(),selection.fieldTransport());
            if(key.materialParameters()!=null)text=key.materialParameters().sharedSource(text);
        }
        if(batch!=null){
            // Only the open compiler batch groups identical stage inputs. Installed
            // programs retain the representative selection, never the GLSL.
            var input=new Executable(key.stage(),text,key.bindingIdentity(),key.linking(),key.privateState()?key:null);
            var other=batch.pending.get(input);
            if(other!=null){
                var alias=new ShaderKey(key.material(),key.stage(),key.originalWrapperId(),other.key.programSource(),
                        key.bindingIdentity(),key.linking(),key.privateState(),key.materialParameters(),key.route());
                other.selections.add(new Request(source,alias,selection));
                shaderSources.installed.put(selection,alias);
                return;
            }
            var link=new PendingLink(source,key,selection,text);
            link.pendingKey=input;
            batch.pending.put(input,link);
            return;
        }
        var link=new PendingLink(source,key,selection,text);
        try(link){
            long start=transfer==null?0:System.nanoTime();
            link.issue(null);
            if(transfer!=null)transfer.compileNanos+=System.nanoTime()-start;
            link.publish();
        }
    }
    private static final LinkConfiguration DEFAULT_LINK = new LinkConfiguration(false,false);
    private static LinkConfiguration linking(StageText source){
        return DEFAULT_LINK;
    }

    int hostRasterProgram(String vertex,String pixel){
        RenderSystem.assertOnRenderThread();var key=new HostRaster(vertex,pixel);var existing=hostRasterPrograms.get(key);if(existing!=null)return existing;
        int program=linkRasterProgram(vertex,pixel);hostRasterPrograms.put(key,program);return program;
    }
    int hostComputeProgram(String source){
        RenderSystem.assertOnRenderThread();var existing=hostComputePrograms.get(source);if(existing!=null)return existing;
        int shader=compileRasterShader(GL43.GL_COMPUTE_SHADER,source),program=0;
        try{
            program=GL20.glCreateProgram();GL20.glAttachShader(program,shader);GL20.glLinkProgram(program);
            if(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)==GL11.GL_FALSE)throw new IllegalStateException(GL20.glGetProgramInfoLog(program));
            GL20.glDetachShader(program,shader);hostComputePrograms.put(source,program);int result=program;program=0;return result;
        }finally{GL20.glDeleteShader(shader);if(program!=0)GL20.glDeleteProgram(program);}
    }
    /** Link one MC transport program. Keep both
     * shader allocations inside the same cleanup scope: a failed pixel
     * compile must also release the already compiled vertex shader. */
    static int linkRasterProgram(String vertex,String pixel) {
        int vs=0,ps=0,program=0;
        boolean linked=false;
        try {
            vs=compileRasterShader(GL20.GL_VERTEX_SHADER,vertex);
            ps=compileRasterShader(GL20.GL_FRAGMENT_SHADER,pixel);
            program=GL20.glCreateProgram();
            GL20.glAttachShader(program,vs);
            GL20.glAttachShader(program,ps);
            GL20.glLinkProgram(program);
            if(GL20.glGetProgrami(program,GL20.GL_LINK_STATUS)==GL11.GL_FALSE)
                throw new IllegalStateException(GL20.glGetProgramInfoLog(program));
            GL20.glDetachShader(program,vs);GL20.glDetachShader(program,ps);
            linked=true;
            return program;
        } finally {
            if(!linked&&program!=0)GL20.glDeleteProgram(program);
            if(vs!=0)GL20.glDeleteShader(vs);
            if(ps!=0)GL20.glDeleteShader(ps);
        }
    }
    private static int compileRasterShader(int kind,String source) {
        int shader=GL20.glCreateShader(kind);
        boolean compiled=false;
        try {
            GL20.glShaderSource(shader,source);
            GL20.glCompileShader(shader);
            if(GL20.glGetShaderi(shader,GL20.GL_COMPILE_STATUS)==GL11.GL_FALSE)
                throw new IllegalStateException(GL20.glGetShaderInfoLog(shader));
            compiled=true;
            return shader;
        } finally {
            if(!compiled)GL20.glDeleteShader(shader);
        }
    }

    /** Complete original mip upload, with no vertical flip or generated mip.
     * BC4 volume conversion is pinned by native_texture_upload_run1 because
     * RGTC cannot be uploaded directly to GL_TEXTURE_3D (GL4.6 section8.7).
     */
    TextureView uploadOriginalTexture(NativeTexture source,ByteBuffer originalUploadBytes) {
        RenderSystem.assertOnRenderThread();if(source==null || originalUploadBytes==null || !originalUploadBytes.isDirect())
            throw new IllegalArgumentException("Pinned complete native upload bytes required");
        if(source.originalDxgi()==35&&(source.sourceSrgb()||source.depth()!=1))throw new IllegalArgumentException("Original RG16_UNORM is a linear 2D texture");
        int target=source.depth()>1?GL12.GL_TEXTURE_3D:GL11.GL_TEXTURE_2D;
        int internal=source.decodedOriginalBc4()?GL30.GL_R32F:switch(source.originalDxgi()) {
            case 28,29->source.sourceSrgb()?GL21_SRGB8_ALPHA8:GL11.GL_RGBA8;
            case 34->GL30.GL_RG16F;
            case 35->GL30.GL_RG16;
            case 72->source.sourceSrgb()?0x8C4D:0x83F1; //BC1 alpha-preserving DXT1 view
            case 80->GL30.GL_COMPRESSED_RED_RGTC1;
            case 83->GL30.GL_COMPRESSED_RG_RGTC2;
            case 98,99->source.sourceSrgb()?0x8E8D:0x8E8C;
            default->throw new IllegalArgumentException("Unclosed original texture format"); };
        if(source.depth()>1 && source.originalDxgi()==80 && !source.decodedOriginalBc4())
            throw new IllegalArgumentException("Original BC4 volume needs its pinned scalar conversion");
        int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);GL13.glActiveTexture(GL13.GL_TEXTURE0);
        int previous=GL11.glGetInteger(target==GL11.GL_TEXTURE_2D?GL11.GL_TEXTURE_BINDING_2D:GL12.GL_TEXTURE_BINDING_3D);
        int texture=GL11.glGenTextures();
        try(var unpack=UploadState.blocks()) {
            GL11.glBindTexture(target,texture);
            int expectedOffset=0;
            for(int level=0;level<source.allOriginalMips().size();level++) {
                NativeMip mip=source.allOriginalMips().get(level);
                if(mip.level()!=level || mip.byteOffset()!=expectedOffset || mip.width()<1 || mip.height()<1 || mip.depth()<1
                        || mip.byteCount()<1 || mip.byteOffset()+mip.byteCount()>originalUploadBytes.remaining())
                    throw new IllegalArgumentException("Original full mip extent differs");
                ByteBuffer bytes=originalUploadBytes.slice();bytes.position(mip.byteOffset()).limit(mip.byteOffset()+mip.byteCount());bytes=bytes.slice();
                if(source.decodedOriginalBc4())
                    GL12.glTexImage3D(target,level,internal,mip.width(),mip.height(),mip.depth(),0,GL11.GL_RED,GL11.GL_FLOAT,bytes);
                else if(source.originalDxgi()==34){
                    if(mip.byteCount()!=4L*mip.width()*mip.height()*mip.depth())
                        throw new IllegalArgumentException("Incorrect native RG16F extent");
                    if(target==GL12.GL_TEXTURE_3D)
                        GL12.glTexImage3D(target,level,internal,mip.width(),mip.height(),mip.depth(),0,GL30.GL_RG,GL30.GL_HALF_FLOAT,bytes);
                    else GL11.glTexImage2D(target,level,internal,mip.width(),mip.height(),0,GL30.GL_RG,GL30.GL_HALF_FLOAT,bytes);
                }
                else if(source.originalDxgi()==35)
                    GL11.glTexImage2D(target,level,internal,mip.width(),mip.height(),0,GL30.GL_RG,GL11.GL_UNSIGNED_SHORT,bytes);
                else if(source.originalDxgi()==28 || source.originalDxgi()==29)
                    GL11.glTexImage2D(target,level,internal,mip.width(),mip.height(),0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);
                else if(target==GL12.GL_TEXTURE_3D)
                    GL13.glCompressedTexImage3D(target,level,internal,mip.width(),mip.height(),mip.depth(),0,bytes);
                else GL13.glCompressedTexImage2D(target,level,internal,mip.width(),mip.height(),0,bytes);
                expectedOffset+=mip.byteCount();
            }
            if(expectedOffset!=originalUploadBytes.remaining())throw new IllegalArgumentException("Unconsumed original texture payload bytes");
            GL11.glTexParameteri(target,GL12.GL_TEXTURE_BASE_LEVEL,0);
            GL11.glTexParameteri(target,GL12.GL_TEXTURE_MAX_LEVEL,source.originalMipCount()-1);
            ownedTextures.add(texture);sourceTextures.add(texture);
            return new TextureView(texture,target,source.originalMipCount(),source.depth()>1?"3D":"2D","float",source.originalOobBits(),new StorageIdentity("texture",texture));
        } catch(RuntimeException error) { GL11.glDeleteTextures(texture);throw error;
        } finally {
            GL11.glBindTexture(target,previous);GL13.glActiveTexture(active);
        }
    }
    /** Material-declared Cube SRV; native bytes are mip-major, six face-contiguous
     * slices per mip, as checked by the existing full native mip exporter.
     * No face is synthesized and no mip is generated. */
    TextureView uploadOriginalCube(NativeTexture source,ByteBuffer payload) {
        RenderSystem.assertOnRenderThread();if(source.depth()!=1||source.decodedOriginalBc4()||!payload.isDirect())throw new IllegalArgumentException("Pinned original cube payload required");
        int internal=switch(source.originalDxgi()){
            case 28,29->source.sourceSrgb()?GL21_SRGB8_ALPHA8:GL11.GL_RGBA8;
            case 72->source.sourceSrgb()?0x8C4D:0x83F1;
            case 80->GL30.GL_COMPRESSED_RED_RGTC1;case 83->GL30.GL_COMPRESSED_RG_RGTC2;
            case 98,99->source.sourceSrgb()?0x8E8D:0x8E8C;
            default->throw new IllegalArgumentException("Unclosed source cube format");};
        int active=GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);GL13.glActiveTexture(GL13.GL_TEXTURE0);
        int previous=GL11.glGetInteger(GL13.GL_TEXTURE_BINDING_CUBE_MAP),texture=GL11.glGenTextures();
        try(var unpack=UploadState.blocks()) {
            GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,texture);int offset=0;
            for(int level=0;level<source.allOriginalMips().size();level++){
                var mip=source.allOriginalMips().get(level);
                if(mip.level()!=level||mip.byteOffset()!=offset||mip.width()!=mip.height()||mip.depth()!=1||mip.byteCount()%6!=0||mip.byteOffset()+mip.byteCount()>payload.remaining())throw new IllegalArgumentException("Actual native cube mip/face extent differs");
                int faceBytes=mip.byteCount()/6;
                for(int face=0;face<6;face++){
                    var bytes=payload.slice();bytes.position(mip.byteOffset()+face*faceBytes);bytes.limit(bytes.position()+faceBytes);bytes=bytes.slice();
                    int target=GL13.GL_TEXTURE_CUBE_MAP_POSITIVE_X+face;
                    if(source.originalDxgi()==28||source.originalDxgi()==29)GL11.glTexImage2D(target,level,internal,mip.width(),mip.height(),0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,bytes);
                    else GL13.glCompressedTexImage2D(target,level,internal,mip.width(),mip.height(),0,bytes);
                }
                offset+=mip.byteCount();
            }
            if(offset!=payload.remaining())throw new IllegalArgumentException("Unconsumed source cube bytes");
            GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP,GL12.GL_TEXTURE_BASE_LEVEL,0);GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP,GL12.GL_TEXTURE_MAX_LEVEL,source.originalMipCount()-1);
            ownedTextures.add(texture);sourceTextures.add(texture);return new TextureView(texture,GL13.GL_TEXTURE_CUBE_MAP,source.originalMipCount(),"Cube","float",source.originalOobBits(),new StorageIdentity("texture",texture));
        }catch(RuntimeException error){GL11.glDeleteTextures(texture);throw error;}
        finally{GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP,previous);GL13.glActiveTexture(active);}
    }
    private static final int GL21_SRGB8_ALPHA8=0x8C43;

    /** Original buffer view uses an actual source format, offset and extent.
     * GLuint/float distinction is preserved by the shader ABI and provider.
     */
    TextureView createBufferSrv(int actualBuffer,int glInternalFormat,long byteOffset,long byteCount,String scalarKind,int[] oobBits) {
        RenderSystem.assertOnRenderThread();if(actualBuffer<=0 || byteOffset<0 || byteCount<=0)throw new IllegalArgumentException("Original buffer range required");
        int alignment=GL11.glGetInteger(GL43.GL_TEXTURE_BUFFER_OFFSET_ALIGNMENT);
        if(byteOffset%alignment!=0)throw new IllegalArgumentException("Actual typed-buffer range needs an aligned source allocation bridge");
        int previous=GL11.glGetInteger(GL31.GL_TEXTURE_BINDING_BUFFER),texture=GL11.glGenTextures();
        try { GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER,texture);
            GL43.glTexBufferRange(GL31.GL_TEXTURE_BUFFER,glInternalFormat,actualBuffer,byteOffset,byteCount);
        } finally { GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER,previous); }
        ownedTextures.add(texture);
        return new TextureView(texture,GL31.GL_TEXTURE_BUFFER,1,"Buffer",scalarKind,oobBits,new StorageIdentity("buffer",actualBuffer));
    }

    int uploadOriginalArena(ByteBuffer usedPrefix,long originalCapacityBytes) {
        RenderSystem.assertOnRenderThread();if(usedPrefix==null || !usedPrefix.isDirect() || originalCapacityBytes<usedPrefix.remaining())
            throw new IllegalArgumentException("Actual source arena prefix and capacity required");
        int buffer=GL15.glGenBuffers();ownedBuffers.add(buffer);
        int previous=GL11.glGetInteger(GL42.GL_COPY_WRITE_BUFFER_BINDING);
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,buffer);
        GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,originalCapacityBytes,GL15.GL_STREAM_DRAW);
        if(usedPrefix.hasRemaining())GL15.glBufferSubData(GL31.GL_COPY_WRITE_BUFFER,0,usedPrefix);
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,previous);return buffer;
    }
    /** A pinned original model buffer is immutable and can be shared by mesh
     * and particle consumers. Only this device generation owns its deletion. */
    int uploadSourceModelBuffer(SourceBufferKey key,byte[] originalPayload) {
        RenderSystem.assertOnRenderThread();var existing=sourceModelBuffers.get(key);if(existing!=null)return existing;
        if(originalPayload.length!=key.payloadBytes())throw new IllegalArgumentException("Pinned source buffer payload length differs: "+key.tag());
        int buffer=GL15.glGenBuffers(),previous=GL11.glGetInteger(GL42.GL_COPY_WRITE_BUFFER_BINDING);
        try {
            GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,buffer);
            GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,Math.max(16L,(originalPayload.length+15L)&~15L),GL15.GL_STATIC_DRAW);
            if(originalPayload.length!=0){
                // Client memory is borrowed only until glBufferSubData returns.
                var bytes=MemoryUtil.memAlloc(originalPayload.length);
                try{GL15.glBufferSubData(GL31.GL_COPY_WRITE_BUFFER,0,bytes.put(originalPayload).flip());}
                finally{MemoryUtil.memFree(bytes);}
            }
            ownedBuffers.add(buffer);sourceModelBuffers.put(key,buffer);return buffer;
        } catch(RuntimeException|Error error){GL15.glDeleteBuffers(buffer);throw error;}
        finally{GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,previous);}
    }
    /** Immutable host geometry belongs to the resource generation just like
     * source model buffers. World retirement must not invalidate retained VAOs
     * or geometry objects by deleting their index storage. */
    int uploadResourceStorage(ByteBuffer data) {
        RenderSystem.assertOnRenderThread();int buffer=GL15.glGenBuffers(),previous=GL11.glGetInteger(GL42.GL_COPY_WRITE_BUFFER_BINDING);
        try {
            GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,buffer);
            GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,data,GL15.GL_STATIC_DRAW);
            ownedBuffers.add(buffer);resourceBuffers.add(buffer);return buffer;
        } catch(RuntimeException error){GL15.glDeleteBuffers(buffer);throw error;}
        finally{GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,previous);}
    }
    /** MC-owned storage lifetime; capacities are host allocations rather than
     * reconstructed Destiny pool identities. Undefined GPU output is not seeded.
     */
    int allocateMcStorage(long bytes) {
        RenderSystem.assertOnRenderThread();if(bytes<16||bytes%16!=0)throw new IllegalArgumentException("Aligned MC particle storage required");
        int buffer=GL15.glGenBuffers(),previous=GL11.glGetInteger(GL42.GL_COPY_WRITE_BUFFER_BINDING);
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,buffer);
        try{GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER,bytes,GL15.GL_DYNAMIC_DRAW);ownedBuffers.add(buffer);mcStorageCapacities.put(buffer,bytes);}
        catch(RuntimeException error){GL15.glDeleteBuffers(buffer);throw error;}
        finally{GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,previous);}
        return buffer;
    }
    /** The buffer's owning cast or resource geometry releases its allocation.
     * World retirement preserves resource-owned storage. Source resource textures
     * are deliberately not accepted by this buffer-only entry point. */
    void releaseMcStorage(int buffer,TextureView shaderView) {
        RenderSystem.assertOnRenderThread();
        if(shaderView!=null) {
            if(!shaderView.storage().equals(new StorageIdentity("buffer",buffer)))
                throw new IllegalArgumentException("Buffer SRV belongs to another allocation");
            generationTextures.remove(shaderView.texture());
            if(ownedTextures.remove(Integer.valueOf(shaderView.texture())))GL11.glDeleteTextures(shaderView.texture());
        }
        if(ownedBuffers.remove(Integer.valueOf(buffer))) {
            mcStorageCapacities.remove(buffer);
            resourceBuffers.remove(buffer);
            pendingShaderWrites.remove(new StorageIdentity("buffer",buffer));
            GL15.glDeleteBuffers(buffer);
        }
    }
    /** MC capacity growth preserves the previous frame's authored GPU state.
     * It changes storage transport only and initializes no shader input. */
    void copyMcStorage(int source,int destination,long bytes) {
        copyMcStorage(source,destination,0,bytes);
    }
    void copyMcStorage(int source,int destination,long offset,long bytes) {
        RenderSystem.assertOnRenderThread();if(bytes<0||offset<0||!ownedBuffers.contains(source)||!ownedBuffers.contains(destination)
                ||offset>mcStorageCapacities.get(source)-bytes||offset>mcStorageCapacities.get(destination)-bytes)
            throw new IllegalArgumentException("Actual owned buffer copies required");
        if(pendingShaderWrites.needsBuffer(source,GL42.GL_BUFFER_UPDATE_BARRIER_BIT)
                ||pendingShaderWrites.needsBuffer(destination,GL42.GL_BUFFER_UPDATE_BARRIER_BIT))
            publishWrites(GL42.GL_BUFFER_UPDATE_BARRIER_BIT);
        int read=GL11.glGetInteger(GL31.GL_COPY_READ_BUFFER),write=GL11.glGetInteger(GL31.GL_COPY_WRITE_BUFFER);
        try {GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,source);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,destination);
            GL31.glCopyBufferSubData(GL31.GL_COPY_READ_BUFFER,GL31.GL_COPY_WRITE_BUFFER,offset,offset,bytes);
        }finally{GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER,read);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,write);}
    }
    void uploadMcStorage(int buffer,long offset,ByteBuffer writtenBytes) {
        RenderSystem.assertOnRenderThread();Long capacity=mcStorageCapacities.get(buffer);
        if(capacity==null||offset<0||writtenBytes==null||!writtenBytes.isDirect())
            throw new IllegalArgumentException("Owned MC storage and real written bytes required");
        if(offset>capacity-writtenBytes.remaining())throw new IllegalArgumentException("MC source upload exceeds storage");
        if(!writtenBytes.hasRemaining())return;
        if(pendingShaderWrites.needsBuffer(buffer,GL42.GL_BUFFER_UPDATE_BARRIER_BIT))
            publishWrites(GL42.GL_BUFFER_UPDATE_BARRIER_BIT);
        int previous=GL11.glGetInteger(GL42.GL_COPY_WRITE_BUFFER_BINDING);GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,buffer);
        try{GL15.glBufferSubData(GL31.GL_COPY_WRITE_BUFFER,offset,writtenBytes);}
        finally{GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER,previous);}
    }

    /** 7D20D0/499B40 creates source targets with null initialData; immutable GL
     * storage has the same undefined initial content. Actual source clears are
     * separate pass commands, never an automatic guessed zero image here.
     */
    SceneTarget allocateOriginalTarget(NativeSolarSceneTargets.Shape shape,NativeSolarSceneTargets.Format format,int[] originalOobBits) {
        RenderSystem.assertOnRenderThread();if(shape==null || format==null || shape.width()<1 || shape.height()<1 || shape.depth()<1 || shape.mipCount()<1)
            throw new IllegalArgumentException("Original scene target descriptor required");
        int view=format.renderViewDxgi();int internal=switch(view) {
            case 10->GL30.GL_RGBA16F;case 20->GL30.GL_DEPTH32F_STENCIL8;case 28->GL11.GL_RGBA8;
            case 34->GL30.GL_RG16F;case 42->GL30.GL_R32UI;default->throw new IllegalArgumentException("Unclosed actual scene target format"); };
        int originalResource=switch(view) { case 10->9;case 20->19;case 28->27;case 34->33;case 42->39;default->throw new IllegalArgumentException(); };
        if(format.resourceDxgi()!=originalResource)throw new IllegalArgumentException("Original resource/view format family differs");
        int target=shape.depth()>1?GL12.GL_TEXTURE_3D:GL11.GL_TEXTURE_2D;
        int previous=GL11.glGetInteger(target==GL11.GL_TEXTURE_2D?GL11.GL_TEXTURE_BINDING_2D:GL12.GL_TEXTURE_BINDING_3D);
        int texture=GL11.glGenTextures();ownedTextures.add(texture);GL11.glBindTexture(target,texture);
        try {
            if(target==GL12.GL_TEXTURE_3D)GL42.glTexStorage3D(target,shape.mipCount(),internal,shape.width(),shape.height(),shape.depth());
            else GL42.glTexStorage2D(target,shape.mipCount(),internal,shape.width(),shape.height());
            GL11.glTexParameteri(target,GL12.GL_TEXTURE_BASE_LEVEL,0);GL11.glTexParameteri(target,GL12.GL_TEXTURE_MAX_LEVEL,shape.mipCount()-1);
        } finally { GL11.glBindTexture(target,previous); }
        StorageIdentity allocation=new StorageIdentity("texture",texture);
        String kind=view==42?"uint":"float",dimension=shape.depth()>1?"3D":"2D";
        TextureView attachment=new TextureView(texture,target,shape.mipCount(),dimension,kind,originalOobBits,allocation);
        TextureView shader=attachment;
        if(format.shaderViewDxgi()==21 || format.shaderViewDxgi()==22) {
            if(view!=20 || target!=GL11.GL_TEXTURE_2D)throw new IllegalArgumentException("Actual depth/stencil view family differs");
            int alias=GL11.glGenTextures();ownedTextures.add(alias);
            GL43.glTextureView(alias,target,texture,internal,0,shape.mipCount(),0,1);
            GL11.glBindTexture(target,alias);
            try {
                boolean stencil=format.shaderViewDxgi()==22;
                GL11.glTexParameteri(target,GL43.GL_DEPTH_STENCIL_TEXTURE_MODE,stencil?GL11.GL_STENCIL_INDEX:GL11.GL_DEPTH_COMPONENT);
                if(stencil)GL11.glTexParameteriv(target,GL33.GL_TEXTURE_SWIZZLE_RGBA,new int[]{GL11.GL_ZERO,GL11.GL_RED,GL11.GL_ZERO,GL11.GL_ONE});
                shader=new TextureView(alias,target,shape.mipCount(),"2D",stencil?"uint":"float",originalOobBits,allocation);
            } finally { GL11.glBindTexture(target,previous); }
        } else if(format.shaderViewDxgi()!=view)throw new IllegalArgumentException("Actual source shader view reinterpretation unclosed");
        ImageView uav=format.unorderedViewDxgi()==null?null:new ImageView(texture,0,shape.depth()>1,0,internal,originalOobBits,allocation);
        if(format.unorderedViewDxgi()!=null && format.unorderedViewDxgi()!=view)
            throw new IllegalArgumentException("Original UAV view format reinterpretation unclosed");
        return new SceneTarget(texture,shape,format,attachment,shader,uav);
    }

    /** Bind original defaults/TFX/staticSRV results. Both raster stages use
     * separate programs; texture units are allocated jointly by their caller.
     */
    int bind(StageProgram program,NativeSolarOwnedMaterialBindings.BoundStage bound,int nextTextureUnit) {
        RenderSystem.assertOnRenderThread();if(program==null || bound==null || nextTextureUnit<0)throw new IllegalArgumentException("Complete bound source stage required");
        int id=program.program();ProgramBindings layout=program.bindings();
        layout.used=true; // From here uniforms may contain per-session values.
        if(layout.kernel>=0&&layout.installedRoute!=program.route()){
            GL41.glProgramUniform1i(id,layout.kernel,program.route());
            layout.installedRoute=program.route();
        }
        var material=program.material();
        if(material!=null&&layout.installed!=material){
            if(layout.materialWords>=0)GL41.glProgramUniform4uiv(id,layout.materialWords,material.words);
            layout.installed=material;
        }
        barrierBeforeBindings(bound);
        if(layout.parameters!=null){
            parameters.bind(layout.parameters,bound.constantBuffersForUpload(),secondRows==null?null:secondRows.constantBuffersForUpload(),firstGroups);
        }else for(var entry:bound.constantBuffersForUpload().entrySet()) {
            Integer location=layout.buffers.get(entry.getKey());
            if(location==null)throw new IllegalArgumentException("Bound constant buffer differs from linked source ABI: "+entry.getKey());
            if(location>=0)GL41.glProgramUniform4fv(id,location,entry.getValue());
        }
        // One device on the render thread. No callbacks into draw/dispatch while
        // walking the resolved bindings. Never hold a view beyond this call.
        try {
            return bindResources(program,bound,nextTextureUnit);
        } finally {
            textures.clear();
            samplers.clear();
        }
    }

    private int bindResources(StageProgram program,NativeSolarOwnedMaterialBindings.BoundStage bound,int nextTextureUnit){
        int id=program.program();
        ProgramBindings layout=program.bindings();
        for(var binding:bound.originalResourceBindOrder()) {
            if(binding.kind().equals("sampler")) {
                Object source=binding.sourceResource();
                var sampler=source instanceof NativeSolarOwnedMaterialBindings.SamplerDescriptor prepared?prepared:
                        source instanceof JsonObject json?NativeSolarOwnedMaterialBindings.SamplerDescriptor.prepare(json):null;
                if(sampler==null)throw new IllegalArgumentException("Actual source sampler descriptor required");
                samplers.put(binding.slot(),sampler);continue;
            }
            if(!(binding.sourceResource() instanceof NativeSolarOwnedMaterialBindings.SourceResourceView view))
                throw new IllegalArgumentException("Actual typed source view required");
            if(binding.kind().equals("texture") || binding.kind().equals("native_buffer_SRV")) {
                TextureView texture=view.originalBacking() instanceof BufferViews aliases?aliases.shaderView():
                    view.originalBacking() instanceof TextureView actual?actual:null;
                if(texture==null)throw new IllegalArgumentException("Real GL source SRV backing required");
                if(!texture.dimension().equals(view.dimension()) || !texture.scalarKind().equals(view.scalarKind()))
                    throw new IllegalArgumentException("Actual GL SRV backing type differs from original view");
                textures.put(binding.slot(),texture);
            } else if(binding.kind().equals("uav"))bindUav(binding.slot(),view,id,layout.typedUavLoads.get(binding.slot()));
            else throw new IllegalArgumentException("Unclosed original binding kind");
        }
        layout.samplerUnits(id,nextTextureUnit);
        for(var pair:layout.pairs) {
            TextureView texture=textures.get(pair.texture());var sampler=samplers.get(pair.sampler());
            if(texture==null || sampler==null)throw new IllegalArgumentException("Actual source texture/sampler pair missing: "
                    +program.source().material()+" "+program.source().stage()+" "+pair.name()
                    +" texture="+(texture!=null)+" sampler="+(sampler!=null));
            bindTexture(nextTextureUnit,texture,actualSampler(sampler));
            if(pair.yFlipped()>=0)GL41.glProgramUniform1i(id,pair.yFlipped(),texture.sourceYFlipped()?1:0);
            nextTextureUnit++;
        }
        for(var load:layout.loads) {
            TextureView texture=textures.get(load.texture());
            if(texture==null)throw new IllegalArgumentException("Actual typed Load source missing: "+load.name());
            bindTexture(nextTextureUnit++,texture,0);
            if(load.yFlipped()>=0)GL41.glProgramUniform1i(id,load.yFlipped(),texture.sourceYFlipped()?1:0);
            if(load.mipCount()>=0)GL41.glProgramUniform1i(id,load.mipCount(),texture.mipCount());
            int location=load.outOfBounds();if(location<0)continue;int[] bits=texture.originalOobBits();
            switch(texture.scalarKind()) {
                case "uint"->GL41.glProgramUniform4uiv(id,location,bits);
                case "sint"->GL41.glProgramUniform4iv(id,location,bits);
                case "float"->GL41.glProgramUniform4f(id,location,Float.intBitsToFloat(bits[0]),Float.intBitsToFloat(bits[1]),Float.intBitsToFloat(bits[2]),Float.intBitsToFloat(bits[3]));
                default->throw new IllegalArgumentException("Unclosed source Load scalar kind");
            }
        }
        if(secondInput!=null)bindTexture(nextTextureUnit++,secondInput,0);
        return nextTextureUnit;
    }

    private void bindUav(int slot,NativeSolarOwnedMaterialBindings.SourceResourceView view,int program,Integer originalTypedLoadLocation) {
        Object actual=view.originalBacking() instanceof BufferViews aliases?aliases.unorderedView():view.originalBacking();
        if(actual instanceof BufferView buffer) {
            if(buffer.offset()%storageAlignment!=0)throw new IllegalArgumentException("Actual UAV range needs an aligned source allocation bridge");
            GL30.glBindBufferRange(GL43.GL_SHADER_STORAGE_BUFFER,slot,buffer.buffer(),buffer.offset(),buffer.bytes());
            boundStorageBuffers.put(slot,new StorageIdentity("buffer",buffer.buffer()));
        } else if(actual instanceof ImageView image) {
            if(originalTypedLoadLocation!=null) {
                int location=originalTypedLoadLocation;
                if(view.scalarKind().equals("uint") && image.internalFormat()==GL30.GL_R32UI)
                    GL41.glProgramUniform4uiv(program,location,image.originalOobBits());
                else if(view.scalarKind().equals("sint") && image.internalFormat()==GL30.GL_R32I)
                    GL41.glProgramUniform4iv(program,location,image.originalOobBits());
                else throw new IllegalArgumentException("Original typed UAV Load needs its exact R32 image view");
            }
            GL42.glBindImageTexture(slot,image.texture(),image.level(),image.layered(),image.layer(),GL15.GL_READ_WRITE,image.internalFormat());
            boundImages.put(slot,image.storage());
        } else throw new IllegalArgumentException("Real typed source UAV backing required");
    }

    void prepareMaterialSamplers(NativeSolarOwnedMaterialBindings.PreparedStage stage) {
        for(var sampler:stage.materialSamplers())actualSampler(sampler);
    }
    private int actualSampler(NativeSolarOwnedMaterialBindings.SamplerDescriptor source) {
        Integer existing=actualSamplers.get(source);if(existing!=null)return existing;
        int filter=source.filter();
        int minFilter=sourceMinFilter(filter),magFilter=sourceMagFilter(filter);
        int wrapS=address(source.addressU()),wrapT=address(source.addressV()),wrapR=address(source.addressW());
        if(wrapS==GL44.GL_MIRROR_CLAMP_TO_EDGE||wrapT==GL44.GL_MIRROR_CLAMP_TO_EDGE||wrapR==GL44.GL_MIRROR_CLAMP_TO_EDGE){
            var caps=GL.getCapabilities();
            if(!(caps.OpenGL44||caps.GL_ARB_texture_mirror_clamp_to_edge||caps.GL_EXT_texture_mirror_clamp))
                throw new IllegalStateException("Original MIRROR_ONCE sampling requires mirror-clamp-to-edge support");
        }
        int anisotropy=1;
        if(filter==85) {
            // C34252 selects C3A2D0's actual52-byte sampler descriptor:
            // filter0x55/aniso8. At4962EF..2F2 this filter bypasses the
            // <=0x15 override;496369..377 passes that descriptor unchanged
            // to the device sampler call. Preserve its address/LOD below.
            anisotropy=source.maxAnisotropy();
            if(anisotropy<1||anisotropy>16)throw new IllegalArgumentException("Invalid original anisotropic sampler limit");
            var caps=GL.getCapabilities();
            if(!(caps.OpenGL46||caps.GL_ARB_texture_filter_anisotropic||caps.GL_EXT_texture_filter_anisotropic)
                    ||GL11.glGetFloat(EXTTextureFilterAnisotropic.GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT)<anisotropy)
                throw new IllegalStateException("Original anisotropic sampler unsupported by this GPU");
        }
        int sampler=GL33.glGenSamplers();
        GL33.glSamplerParameteri(sampler,GL11.GL_TEXTURE_MIN_FILTER,minFilter);
        GL33.glSamplerParameteri(sampler,GL11.GL_TEXTURE_MAG_FILTER,magFilter);
        if(filter==85)GL33.glSamplerParameterf(sampler,EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT,anisotropy);
        GL33.glSamplerParameteri(sampler,GL11.GL_TEXTURE_WRAP_S,wrapS);
        GL33.glSamplerParameteri(sampler,GL11.GL_TEXTURE_WRAP_T,wrapT);
        GL33.glSamplerParameteri(sampler,GL12.GL_TEXTURE_WRAP_R,wrapR);
        GL33.glSamplerParameterf(sampler,GL14_TEXTURE_LOD_BIAS,source.mipBias());
        GL33.glSamplerParameterf(sampler,GL12.GL_TEXTURE_MIN_LOD,source.minLod());
        GL33.glSamplerParameterf(sampler,GL12.GL_TEXTURE_MAX_LOD,source.maxLod());
        float[] border=source.borderColour();
        GL33.glSamplerParameterfv(sampler,GL11.GL_TEXTURE_BORDER_COLOR,border);
        actualSamplers.put(source,sampler);return sampler;
    }
    private static final int GL14_TEXTURE_LOD_BIAS=0x8501;
    // D3D11 uses bits 4, 2 and 0 for linear minification, magnification and mip filtering.
    static int sourceMinFilter(int filter) {
        if(filter!=0x55 && (filter & ~0x15)!=0)
            throw new IllegalArgumentException("Unsupported original sampler filter: "+filter);
        return switch(filter & 0x11) {
            case 0 -> GL11.GL_NEAREST_MIPMAP_NEAREST;
            case 1 -> GL11.GL_NEAREST_MIPMAP_LINEAR;
            case 0x10 -> GL11.GL_LINEAR_MIPMAP_NEAREST;
            default -> GL11.GL_LINEAR_MIPMAP_LINEAR;
        };
    }
    static int sourceMagFilter(int filter) { return (filter & 4)==0 ? GL11.GL_NEAREST : GL11.GL_LINEAR; }
    static int address(int source) {
        return switch(source) {
            case 1 -> GL11.GL_REPEAT;
            case 2 -> GL14_MIRRORED_REPEAT;
            case 3 -> GL12.GL_CLAMP_TO_EDGE;
            case 4 -> GL13.GL_CLAMP_TO_BORDER;
            case 5 -> GL44.GL_MIRROR_CLAMP_TO_EDGE;
            default -> throw new IllegalArgumentException("Unsupported original sampler address mode: "+source);
        };
    }
    private static final int GL14_MIRRORED_REPEAT=0x8370;
    private static int register(String name) { return Integer.parseInt(name.substring(1)); }
    private void bindTexture(int unit,TextureView view,int sampler) {
        GL13.glActiveTexture(GL13.GL_TEXTURE0+unit);
        TextureView previous=boundTextureUnits.get(unit);
        if(previous!=null && previous.target()!=view.target())GL11.glBindTexture(previous.target(),0);
        GL11.glBindTexture(view.target(),view.texture());GL33.glBindSampler(unit,sampler);
        boundTextureUnits.put(unit,view);
    }

    void dispatch(StageProgram compute,NativeSolarOwnedParticleRuntime.Dispatch original) {
        RenderSystem.assertOnRenderThread();if(!compute.source().stage().equals("Compute") || !compute.source().material().equals(original.source().material()))
            throw new IllegalArgumentException("Actual original Compute program differs");
        dispatchSourceCompute(compute,new SourceComputeCommand(original.source().material(),original.bindings(),
                original.groupsX(),original.groupsY(),original.groupsZ()));
    }

    /** Shared owned light, particle and depth Compute path. The actual source
     * pass supplies dimensions; this method does not derive them from pixels,
     * particle counts, field age or a default light-grid size.
     */
    void dispatchSourceCompute(StageProgram compute,SourceComputeCommand original) {
        RenderSystem.assertOnRenderThread();if(compute==null || original==null || !compute.source().stage().equals("Compute")
                || !compute.source().material().equals(original.material()))
            throw new IllegalArgumentException("Actual original Compute program differs");
        int groups=original.groupsX();
        if(compute.motionLane()>=0){
            groups=SkillParticleKernels.motionGroups(groups,original.bindings().constantBuffersForUpload().get("C_cb0"),compute.motionLane());
            if(groups==0)return;
        }
        if(pendingAmbient!=null||pendingAtmosphere!=null)prepareScene(compute,original.bindings());
        GL41.glBindProgramPipeline(0);GL20.glUseProgram(compute.program());bind(compute,original.bindings(),0);
        GL43.glDispatchCompute(groups+extraGroups,original.groupsY(),original.groupsZ());
        for(var binding:original.bindings().originalResourceBindOrder())if(binding.kind().equals("uav"))
            pendingShaderWrites.add(storage((NativeSolarOwnedMaterialBindings.SourceResourceView)binding.sourceResource()));
    }

    /**7742E0's complete already-assembled frame sequence reaches the shared
     * device in order, retaining18D5740 resource-identity unbind boundaries.
     * The map includes explicit invalid native getter results; a missing map
     * entry is an unresolved producer and cannot be interpreted as null.
     */
    void executeOriginalParticleFrame(List<NativeSolarParticleGpuOrder.BoundCommand> originalCommands,
                                Map<String,StageProgram> actualComputePrograms,
                                Map<Integer,OriginalBufferLookup> actualNativeBufferGetters) {
        RenderSystem.assertOnRenderThread();if(originalCommands==null || actualComputePrograms==null || actualNativeBufferGetters==null)
            throw new IllegalArgumentException("Complete original GPU frame and resolved buffers required");
        // Ordinals are unique across both queues of one collected cast.
        // A group emits its final old span immediately before its new span.
        previousSpans.clear();
        consumedSpans.clear();
        for(int i=0;i<originalCommands.size();i++){
            if(originalCommands.get(i) instanceof NativeSolarParticleGpuOrder.BoundDispatch old
                    &&old.original().nativeMode()==2&&!old.original().originalRecord().deferred())
                previousSpans.put(old.original().originalRecord().ordinal(),i);
        }
        for(int index=0;index<originalCommands.size();index++) {
            if(consumedSpans.get(index))continue;
            var command=originalCommands.get(index);
            if(command instanceof NativeSolarParticleGpuOrder.BoundDispatch dispatch) {
                StageProgram program=actualComputePrograms.get(dispatch.dispatch().source().material());
                if(program==null)throw new IllegalArgumentException("Actual original GPU material not loaded");
                if(dispatch.original().nativeMode()==1&&!dispatch.original().originalRecord().deferred()
                        &&program.motionLane()>=0&&program.bindings().parameters!=null&&program.bindings().parameters.second()>=0){
                    int old=previousSpans.getOrDefault(dispatch.original().originalRecord().ordinal()-1,-1);
                    if(old>index&&pairUpdates(program,dispatch,(NativeSolarParticleGpuOrder.BoundDispatch)originalCommands.get(old))){
                        consumedSpans.set(old);
                        continue;
                    }
                }
                dispatch(program,dispatch.dispatch());
            } else {
                var unbind=(NativeSolarParticleGpuOrder.BoundUnbind)command;
                OriginalBufferLookup lookup=actualNativeBufferGetters.get(unbind.original().sourceBufferGetter());
                if(lookup==null)throw new IllegalArgumentException("Original buffer getter producer unresolved");
                if(!lookup.originalInvalid())unbindOriginalAllocation(lookup.actualAllocation());
            }
        }
    }

    // Both non-deferred updates consume only immutable old/birth inputs
    // and write disjoint spans of this group's updated stream. All births
    // have completed. Leave the source unbinds and deferred queue untouched.
    private boolean pairUpdates(StageProgram program,NativeSolarParticleGpuOrder.BoundDispatch fresh,
                                NativeSolarParticleGpuOrder.BoundDispatch old){
        var x=fresh.original().originalRecord();var y=old.original().originalRecord();
        if(x.originalEmitterHandle74()!=y.originalEmitterHandle74()||x.group()!=y.group()
                ||x.definitionUpdateC()!=y.definitionUpdateC()||y.outputOffset()<0
                ||y.outputOffset()>=x.outputOffset()||x.originalKindA0()!=0||y.originalKindA0()!=1)return false;
        var a=fresh.dispatch();var b=old.dispatch();
        if(a.source()!=b.source()||a.groupsY()!=1||b.groupsY()!=1||a.groupsZ()!=1||b.groupsZ()!=1)return false;
        int lane=program.motionLane();
        int groups=SkillParticleKernels.motionGroups(a.groupsX(),a.bindings().constantBuffersForUpload().get("C_cb0"),lane);
        int next=SkillParticleKernels.motionGroups(b.groupsX(),b.bindings().constantBuffersForUpload().get("C_cb0"),lane);
        if(groups<=0||next<=0||groups>65535-next)return false;
        var left=a.bindings().originalResourceBindOrder();var right=b.bindings().originalResourceBindOrder();
        if(left.size()!=right.size())return false;
        TextureView alternate=null;
        boolean output=false;
        for(int i=0;i<left.size();i++){
            var l=left.get(i);var r=right.get(i);
            if(l.slot()!=r.slot()||!l.kind().equals(r.kind()))return false;
            if(l.slot()==0&&(l.kind().equals("texture")||l.kind().equals("native_buffer_SRV"))){
                if(!(l.sourceResource() instanceof NativeSolarOwnedMaterialBindings.SourceResourceView lv)
                    ||!(r.sourceResource() instanceof NativeSolarOwnedMaterialBindings.SourceResourceView rv)
                    ||!(lv.originalBacking() instanceof BufferViews primary)||!(rv.originalBacking() instanceof BufferViews other)
                    ||!java.util.Arrays.equals(primary.shaderView().originalOobBits,other.shaderView().originalOobBits))return false;
                alternate=other.shaderView();
            }else{
                if(!java.util.Objects.equals(l.sourceResource(),r.sourceResource()))return false;
                if(l.kind().equals("uav")){
                    if(output||l.slot()!=0)return false;
                    output=true;
                }
            }
        }
        if(!output||alternate==null)return false;
        barrierBeforeBindings(b.bindings());
        firstGroups=groups;extraGroups=next;secondRows=b.bindings();secondInput=alternate;
        try{ dispatch(program,a); }
        finally{secondRows=null;secondInput=null;firstGroups=extraGroups=0;}
        return true;
    }

    /** The native operation unbinds both SRV and UAV views of one actual
     * allocation. GL aliases use the same storage identity; no global clear
     * of unrelated world resources or authored sampler state is inserted.
     */
    void unbindOriginalAllocation(StorageIdentity actualAllocation) {
        RenderSystem.assertOnRenderThread();if(actualAllocation==null)throw new IllegalArgumentException("Actual source allocation required");
        for(var iterator=boundTextureUnits.entrySet().iterator();iterator.hasNext();) {
            var entry=iterator.next();
            if(!entry.getValue().storage().equals(actualAllocation))continue;
            GL13.glActiveTexture(GL13.GL_TEXTURE0+entry.getKey());GL11.glBindTexture(entry.getValue().target(),0);
            iterator.remove();
        }
        for(var iterator=boundStorageBuffers.entrySet().iterator();iterator.hasNext();) {
            var entry=iterator.next();
            if(!entry.getValue().equals(actualAllocation))continue;
            GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,entry.getKey(),0);iterator.remove();
        }
        for(var iterator=boundImages.entrySet().iterator();iterator.hasNext();) {
            var entry=iterator.next();
            if(!entry.getValue().equals(actualAllocation))continue;
            GL42.glBindImageTexture(entry.getKey(),0,0,false,0,GL15.GL_READ_WRITE,GL30.GL_R32UI);iterator.remove();
        }
    }

    /** Creates every declared MRT attachment, retaining original slot order
     * and independently supplied depth/stencil aspect. No color0-only path.
     */
    Framebuffer createFramebuffer(List<Attachment> originalColors,Attachment originalDepth,int originalDepthAspect,
                                  int originalWidth,int originalHeight) {
        RenderSystem.assertOnRenderThread();if(originalColors==null || originalColors.isEmpty() && originalDepth==null || originalColors.size()>4
                || originalWidth<1 || originalHeight<1)
            throw new IllegalArgumentException("Complete original MRT attachment layout required");
        int previous=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),previousRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),
            framebuffer=GL30.glGenFramebuffers();
        try {
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER,framebuffer);int[] slots=new int[originalColors.size()];
            for(int index=0;index<originalColors.size();index++) {
                slots[index]=GL30.GL_COLOR_ATTACHMENT0+index;attach(slots[index],originalColors.get(index));
            }
            if(originalDepth!=null) {
                if(originalDepthAspect!=GL30.GL_DEPTH_ATTACHMENT && originalDepthAspect!=GL30.GL_DEPTH_STENCIL_ATTACHMENT)
                    throw new IllegalArgumentException("Original depth/stencil aspect required");
                attach(originalDepthAspect,originalDepth);
            }
            GL20.glDrawBuffers(slots);
            GL11.glReadBuffer(slots.length==0?GL11.GL_NONE:GL30.GL_COLOR_ATTACHMENT0);
            if(GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER)!=GL30.GL_FRAMEBUFFER_COMPLETE)
                throw new IllegalStateException("Actual whole-skill MRT framebuffer incomplete");
            Framebuffer result=new Framebuffer(framebuffer,originalColors,originalDepth,originalWidth,originalHeight);
            ownedFramebuffers.add(framebuffer);return result;
        } catch(RuntimeException error) { GL30.glDeleteFramebuffers(framebuffer);throw error;
        } finally { GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,previous);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,previousRead); }
    }
    private static void attach(int slot,Attachment attachment) {
        if(attachment==null || attachment.actualView()==null || attachment.level()<0)
            throw new IllegalArgumentException("Actual source attachment required");
        TextureView view=attachment.actualView();
        if(attachment.originalLayer()!=null)
            GL30.glFramebufferTextureLayer(GL30.GL_DRAW_FRAMEBUFFER,slot,view.texture(),attachment.level(),attachment.originalLayer());
        else if(view.target()==GL11.GL_TEXTURE_2D)
            GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,slot,view.target(),view.texture(),attachment.level());
        else throw new IllegalArgumentException("Original layered attachment selection unresolved");
    }

    void bindRaster(RasterPipeline pipeline,NativeSolarOwnedMaterialBindings.BoundStage vertex,
                    NativeSolarOwnedMaterialBindings.BoundStage pixel) {
        RenderSystem.assertOnRenderThread();
        if(pendingAmbient!=null||pendingAtmosphere!=null){
            prepareScene(pipeline.vertex(),vertex);
            if(pendingAmbient!=null||pendingAtmosphere!=null)prepareScene(pipeline.pixel(),pixel);
        }
        if(pipeline.pipeline()==0){
            GL41.glBindProgramPipeline(0);
            GL20.glUseProgram(pipeline.vertex().program());
        }else{
            GL20.glUseProgram(0);
            GL41.glBindProgramPipeline(pipeline.pipeline());
        }
        int next=bind(pipeline.vertex(),vertex,0);bind(pipeline.pixel(),pixel,next);
        boundRaster=pipeline;
    }
    // The entry burst and the moving storm share two pixel programs. Set both
    // values explicitly so interleaving two casts cannot leak the field grade.
    void squallLayer(Map<String,Object> resources) {
        int location=boundRaster.pixel().bindings().squallLayer;
        if(location>=0)GL41.glProgramUniform1f(boundRaster.pixel().program(),location,
                resources.get("mc:squall_layer")==Boolean.TRUE?1f:
                resources.get("mc:squall_layer")==Boolean.FALSE?-1f:0f);
    }
    void fieldOriginShift(float[] actualShift) {
        int location=boundRaster.pixel().bindings().fieldOriginShift;
        if(location<0){if(actualShift!=null)throw new IllegalArgumentException("A non-field shader received a field origin");return;}
        if(actualShift==null||actualShift.length!=3)throw new IllegalArgumentException("Actual particle field origin required");
        GL41.glProgramUniform3fv(boundRaster.pixel().program(),location,actualShift);
    }
    void thermiteParticleGrade(float[] grade) {
        int location=boundRaster.pixel().bindings().thermiteGrade;
        if(location<0){if(grade!=null)throw new IllegalArgumentException("Thermite colour adapter missing");return;}
        if(grade==null)GL41.glProgramUniform4f(boundRaster.pixel().program(),location,0,1,1,0);
        else GL41.glProgramUniform4f(boundRaster.pixel().program(),location,grade[0],grade[1],grade[2],grade[3]);
    }
    void solarSparkWidth(float width) {
        if(!Float.isFinite(width)||width<=0)throw new IllegalArgumentException("Positive explicit MC spark width required");
        int program=boundRaster.vertex().program(),location=boundRaster.vertex().bindings().sparkWidth;
        if(location>=0)GL41.glProgramUniform1f(program,location,width);
        else if(width!=1)throw new IllegalArgumentException("Selected spark width adapter missing");
    }

    /** Actual source draw topology/count, VAO and all MRT attachments are
     * supplied by geometry/pass assembly; this does not select a quad.
     */
    void drawArrays(int originalVao,Framebuffer originalFramebuffer,int mode,int first,int count,int instances) {
        RenderSystem.assertOnRenderThread();if(originalVao<=0 || originalFramebuffer==null || count<0 || instances<1)
            throw new IllegalArgumentException("Complete original geometry and MRT targets required");
        barrierBeforeFramebuffer(originalFramebuffer);
        bindMcViewport(originalFramebuffer);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,originalFramebuffer.framebuffer());
        int[] originalDrawBuffers=new int[originalFramebuffer.colors().size()];
        for(int i=0;i<originalDrawBuffers.length;i++)originalDrawBuffers[i]=GL30.GL_COLOR_ATTACHMENT0+i;
        GL20.glDrawBuffers(originalDrawBuffers);GL11.glViewport(0,0,originalFramebuffer.originalWidth(),originalFramebuffer.originalHeight());
        GL30.glBindVertexArray(originalVao);
        GL31.glDrawArraysInstanced(mode,first,count,instances);
    }

    void drawOriginalIndexed(int originalVao,Framebuffer originalFramebuffer,int mode,int count,int sourceIndexType,
                             long originalIndexByteOffset,int originalBaseVertex,int instances) {
        RenderSystem.assertOnRenderThread();if(originalVao<=0 || originalFramebuffer==null || count<0 || instances<1 || originalIndexByteOffset<0
                || sourceIndexType!=GL11.GL_UNSIGNED_SHORT && sourceIndexType!=GL11.GL_UNSIGNED_INT)
            throw new IllegalArgumentException("Complete original indexed geometry draw required");
        barrierBeforeFramebuffer(originalFramebuffer);bindMcViewport(originalFramebuffer);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,originalFramebuffer.framebuffer());
        int[] slots=new int[originalFramebuffer.colors().size()];for(int i=0;i<slots.length;i++)slots[i]=GL30.GL_COLOR_ATTACHMENT0+i;
        GL20.glDrawBuffers(slots);GL11.glViewport(0,0,originalFramebuffer.originalWidth(),originalFramebuffer.originalHeight());
        GL30.glBindVertexArray(originalVao);
        GL32.glDrawElementsInstancedBaseVertex(mode,count,sourceIndexType,originalIndexByteOffset,instances,originalBaseVertex);
    }

    private void bindMcViewport(Framebuffer target) {
        if(boundRaster==null||target.originalWidth()<1||target.originalHeight()<1)
            throw new IllegalStateException("Actual raster pipeline and target viewport required");
        int pixel=boundRaster.pixel().program();
        int location=boundRaster.pixel().bindings().targetHeight;
        if(location>=0&&boundRaster.pixel().bindings().lastHeight!=target.originalHeight()){
            GL41.glProgramUniform1f(pixel,location,target.originalHeight());
            boundRaster.pixel().bindings().lastHeight=target.originalHeight();
        }
    }

    void applyOriginalRenderStates(NativeSolarGlRenderStates.Prepared actualCurrentStateTables,NativeSolarRenderStates.Indices selected,
                                    NativeSolarGlRenderStates.SourceDynamic originalDynamic) {
        RenderSystem.assertOnRenderThread();NativeSolarGlRenderStates.apply(actualCurrentStateTables,selected,originalDynamic);
    }
    // GL read barriers cover all preceding writes for the requested consumer
    // class, including aliases. A later dispatch invalidates only its outputs.
    // Do not elide synchronization before another writer (notably image stores).
    static final class WriteVisibility {
        private final it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap buffers=new it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap();
        private final it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap textures=new it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap();
        private final long[] published=new long[Integer.SIZE];
        private long serial;
        private it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap table(StorageIdentity s){
            return s.kind().equals("buffer")?buffers:textures;
        }
        void add(StorageIdentity s){table(s).put(s.allocation(),++serial);}
        void remove(StorageIdentity s){table(s).remove(s.allocation());}
        boolean contains(StorageIdentity s){return table(s).containsKey(s.allocation());}
        boolean needsBuffer(int buffer,int bit){return buffers.get(buffer)>published[Integer.numberOfTrailingZeros(bit)];}
        boolean needs(StorageIdentity s,int bit){return table(s).get(s.allocation())>published[Integer.numberOfTrailingZeros(bit)];}
        void publish(int mask){
            for(int bits=mask;bits!=0;bits&=bits-1)published[Integer.numberOfTrailingZeros(bits)]=serial;
        }
        void clear(){buffers.clear();textures.clear();serial=0;java.util.Arrays.fill(published,0);}
    }

    private void publishWrites(int bits){
        GL42.glMemoryBarrier(bits);
        pendingShaderWrites.publish(bits);
    }
    void beforeMcVertexReads(List<NativeSolarMcParticleRenderer.Vertex> vertices,Integer index){
        RenderSystem.assertOnRenderThread();int barriers=0;
        for(int i=0;i<vertices.size();i++){
            if(pendingShaderWrites.needsBuffer(vertices.get(i).sourceBuffer(),GL42.GL_VERTEX_ATTRIB_ARRAY_BARRIER_BIT)){
                barriers|=GL42.GL_VERTEX_ATTRIB_ARRAY_BARRIER_BIT;break;
            }
        }
        if(index!=null&&pendingShaderWrites.needsBuffer(index,GL42.GL_ELEMENT_ARRAY_BARRIER_BIT))
            barriers|=GL42.GL_ELEMENT_ARRAY_BARRIER_BIT;
        if(barriers!=0)publishWrites(barriers);
    }
    private static StorageIdentity storage(NativeSolarOwnedMaterialBindings.SourceResourceView view) {
        if(view.originalBacking() instanceof TextureView texture)return texture.storage();
        if(view.originalBacking() instanceof ImageView image)return image.storage();
        if(view.originalBacking() instanceof BufferView buffer)return new StorageIdentity("buffer",buffer.buffer());
        if(view.originalBacking() instanceof BufferViews aliases)return aliases.shaderView().storage();
        throw new IllegalArgumentException("Actual source resource allocation identity missing");
    }
    private void barrierBeforeBindings(NativeSolarOwnedMaterialBindings.BoundStage bound) {
        int bits=0;
        for(var binding:bound.originalResourceBindOrder()) {
            if(binding.kind().equals("sampler"))continue;
            var view=(NativeSolarOwnedMaterialBindings.SourceResourceView)binding.sourceResource();
            var allocation=storage(view);
            if(binding.kind().equals("uav")){
                int required=view.dimension().equals("Buffer")?GL43.GL_SHADER_STORAGE_BARRIER_BIT:GL42.GL_SHADER_IMAGE_ACCESS_BARRIER_BIT;
                if(pendingShaderWrites.needs(allocation,required))bits|=required;
            }else if(pendingShaderWrites.needs(allocation,GL42.GL_TEXTURE_FETCH_BARRIER_BIT)){
                bits|=GL42.GL_TEXTURE_FETCH_BARRIER_BIT;
            }
        }
        if(bits!=0)publishWrites(bits);
    }
    private void barrierBeforeFramebuffer(Framebuffer framebuffer) {
        int bit=GL42.GL_FRAMEBUFFER_BARRIER_BIT;
        for(int i=0;i<framebuffer.colors().size();i++){
            if(pendingShaderWrites.needs(framebuffer.colors().get(i).actualView().storage(),bit)){
                publishWrites(bit);return;
            }
        }
        if(framebuffer.depth()!=null&&pendingShaderWrites.needs(framebuffer.depth().actualView().storage(),bit))publishWrites(bit);
    }

    void sourceWriteReadBarrier(int actualConsumerBarrierMask) {
        RenderSystem.assertOnRenderThread();if(actualConsumerBarrierMask==0)throw new IllegalArgumentException("Actual source resource hazard required");
        publishWrites(actualConsumerBarrierMask);
    }

    /** Source ClearUnorderedAccessViewUint on the actual R32_UINT volume.
     * The original clear command and all four input words must be supplied;
     * allocation does not silently schedule or zero this resource.
     */
    void clearOriginalUnsignedGrid(ImageView actualImage,int[] originalClearUint4) {
        RenderSystem.assertOnRenderThread();if(actualImage==null || actualImage.internalFormat()!=GL30.GL_R32UI
                || originalClearUint4==null || originalClearUint4.length!=4)
            throw new IllegalArgumentException("Actual original R32_UINT clear command required");
        if(!GL.getCapabilities().OpenGL44 && !GL.getCapabilities().GL_ARB_clear_texture)
            throw new IllegalStateException("Original unsigned-grid clear requires the actual clear-texture device path");
        if(pendingShaderWrites.contains(actualImage.storage()))GL42.glMemoryBarrier(GL42.GL_TEXTURE_UPDATE_BARRIER_BIT);
        GL44.glClearTexImage(actualImage.texture(),actualImage.level(),GL30.GL_RED_INTEGER,GL11.GL_UNSIGNED_INT,originalClearUint4);
        pendingShaderWrites.remove(actualImage.storage());
    }

    /** D3D ClearRenderTargetView ignores render-state color masks and scissor.
     * Preserve those real MC states while clearing the original full view.
     */
    void clearOriginalFloatTarget(Framebuffer actualFramebuffer,int originalTargetIndex,float[] originalRgba) {
        RenderSystem.assertOnRenderThread();if(actualFramebuffer==null || originalTargetIndex<0 || originalTargetIndex>=actualFramebuffer.colors().size()
                || originalRgba==null || originalRgba.length!=4)
            throw new IllegalArgumentException("Actual original attachment clear required");
        int previous=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);boolean scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        ByteBuffer mask=BufferUtils.createByteBuffer(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,originalTargetIndex,mask);
        try {
            barrierBeforeFramebuffer(actualFramebuffer);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,actualFramebuffer.framebuffer());
            GL11.glDisable(GL11.GL_SCISSOR_TEST);GL30.glColorMaski(originalTargetIndex,true,true,true,true);
            GL30.glClearBufferfv(GL11.GL_COLOR,originalTargetIndex,originalRgba);
        } finally {
            GL30.glColorMaski(originalTargetIndex,mask.get(0)!=0,mask.get(1)!=0,mask.get(2)!=0,mask.get(3)!=0);
            if(scissor)GL11.glEnable(GL11.GL_SCISSOR_TEST);else GL11.glDisable(GL11.GL_SCISSOR_TEST);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,previous);
        }
    }

    void clearOriginalDepthStencil(Framebuffer actualFramebuffer,boolean originalDepthFlag,boolean originalStencilFlag,
                                   float originalClearDepth,int originalClearStencil) {
        RenderSystem.assertOnRenderThread();if(actualFramebuffer==null || actualFramebuffer.depth()==null)
            throw new IllegalArgumentException("Actual original depth/stencil attachment required");
        if(!originalDepthFlag && !originalStencilFlag)return;
        int previous=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),frontMask=GL11.glGetInteger(GL11.GL_STENCIL_WRITEMASK),
            backMask=GL11.glGetInteger(GL20.GL_STENCIL_BACK_WRITEMASK);
        boolean scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST),depthMask=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        try {
            barrierBeforeFramebuffer(actualFramebuffer);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,actualFramebuffer.framebuffer());
            GL11.glDisable(GL11.GL_SCISSOR_TEST);GL11.glDepthMask(true);
            GL20.glStencilMaskSeparate(GL11.GL_FRONT,-1);GL20.glStencilMaskSeparate(GL11.GL_BACK,-1);
            if(originalDepthFlag && originalStencilFlag)GL30.glClearBufferfi(GL30.GL_DEPTH_STENCIL,0,originalClearDepth,originalClearStencil);
            else if(originalDepthFlag)GL30.glClearBufferfv(GL11.GL_DEPTH,0,new float[]{originalClearDepth});
            else GL30.glClearBufferiv(GL11.GL_STENCIL,0,new int[]{originalClearStencil});
        } finally {
            GL11.glDepthMask(depthMask);GL20.glStencilMaskSeparate(GL11.GL_FRONT,frontMask);GL20.glStencilMaskSeparate(GL11.GL_BACK,backMask);
            if(scissor)GL11.glEnable(GL11.GL_SCISSOR_TEST);else GL11.glDisable(GL11.GL_SCISSOR_TEST);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,previous);
        }
    }

    Map<String,Object> resourceSnapshot(){
        return Map.of("source_programs",(int)ownedPrograms.values().stream().mapToInt(StageProgram::program).distinct().count(),"source_pipelines",sourcePipelines.size(),
            "source_textures",sourceTextures.size(),"source_model_buffers",sourceModelBuffers.size(),
            "scene_textures",ownedTextures.stream().filter(t->!generationTextures.contains(t)&&!sourceTextures.contains(t)).count(),"scene_buffers",ownedBuffers.size()-sourceModelBuffers.size()-resourceBuffers.size(),
            "scene_framebuffers",ownedFramebuffers.size()-generationFramebuffers.size(),"host_programs",hostRasterPrograms.size()+hostComputePrograms.size(),
            "prepared_stage_selections",preparedPrograms.size(),"prepared_raster_selections",preparedRasters.size());
    }
    /** World-owned targets, particle storage and typed views never retain a
     * previous scene. Original source inputs and linked programs stay resident. */
    void releaseWorldStorage(){
        RenderSystem.assertOnRenderThread();
        ownedFramebuffers.removeIf(fbo->{
            if(generationFramebuffers.contains(fbo))return false;
            GL30.glDeleteFramebuffers(fbo);return true;
        });
        ownedTextures.removeIf(texture->{
            if(sourceTextures.contains(texture)||generationTextures.contains(texture))return false;
            GL11.glDeleteTextures(texture);return true;
        });
        var sourceBuffers=new HashSet<>(sourceModelBuffers.values());
        sourceBuffers.addAll(resourceBuffers);
        ownedBuffers.removeIf(buffer->{if(sourceBuffers.contains(buffer))return false;GL15.glDeleteBuffers(buffer);return true;});
        mcStorageCapacities.keySet().retainAll(sourceBuffers);
        pendingShaderWrites.clear();boundTextureUnits.clear();boundStorageBuffers.clear();boundImages.clear();boundRaster=null;
    }
    void release() {
        RenderSystem.assertOnRenderThread();parameters.close();for(int p:ownedPipelines)GL41.glDeleteProgramPipelines(p);for(var p:ownedPrograms.values())GL20.glDeleteProgram(p.program());
        for(int program:hostRasterPrograms.values())GL20.glDeleteProgram(program);for(int program:hostComputePrograms.values())GL20.glDeleteProgram(program);
        for(int f:ownedFramebuffers)GL30.glDeleteFramebuffers(f);
        for(int t:ownedTextures)GL11.glDeleteTextures(t);for(int b:ownedBuffers)GL15.glDeleteBuffers(b);
        for(int s:actualSamplers.values())GL33.glDeleteSamplers(s);
        ownedPipelines.clear();ownedPrograms.clear();ownedTextures.clear();ownedBuffers.clear();ownedFramebuffers.clear();actualSamplers.clear();pendingShaderWrites.clear();
        sourcePipelines.clear();sourceModelBuffers.clear();resourceBuffers.clear();mcStorageCapacities.clear();
        preparedPrograms.clear();preparedRasters.clear();
        hostRasterPrograms.clear();hostComputePrograms.clear();
        sourceTextures.clear();
        boundTextureUnits.clear();boundStorageBuffers.clear();boundImages.clear();
        boundRaster=null;
    }

}
