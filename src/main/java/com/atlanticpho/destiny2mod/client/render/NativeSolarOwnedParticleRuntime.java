package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Whole-owned-particle assembly from original CPU stages and GPU bindings.
 * Unregistered: no Minecraft event, fixed birth count, identity attachment,
 * uniform zero bank or simplified grenade Compute implementation is selected.
 * Original renderer frame-record creation is still an explicit admission gap.
 */
final class NativeSolarOwnedParticleRuntime {
    static final boolean RUNTIME_ADMITTED=false;
    static final boolean WHOLE_SKILL_TEST_ALLOWED=false;

    /** One immutable ABI snapshot for both the owned particle and its GL stage.
     * Consumers needing a mutable tree get a private copy. */
    static final class RegisterAbi {
        private final JsonObject data;
        // A source stage owns its instructions. GL programs only need the
        // shared, immutable register header. Neither ID encodes JSON content.
        private static final java.util.concurrent.atomic.AtomicLong nextId=new java.util.concurrent.atomic.AtomicLong();
        private final String identity="abi/"+nextId.incrementAndGet();
        private final String renderLayout;
        RegisterAbi(JsonObject abi){this(abi,new SourceJsonCopies(),null);}
        // Share instruction rows inside the catalog without carrying a Gson
        // map, tree nodes and an ArrayList for each opcode into gameplay.
        static final class Instruction {
            private final JsonElement op,source;
            private final JsonElement[] operands;
            private final JsonObject extended;
            Instruction(JsonObject row,SourceJsonCopies copies){
                var keys=row.keySet().iterator();
                boolean standard=row.size()==3&&keys.next().equals("opcode")&&keys.next().equals("operands")
                        &&keys.next().equals("source")&&row.get("operands").isJsonArray();
                extended=standard?null:copies.copy(row);
                op=standard?copies.member(row.get("opcode")):extended.get("opcode");
                source=standard?copies.member(row.get("source")):extended.get("source");
                if(standard){
                    var args=row.getAsJsonArray("operands");
                    operands=new JsonElement[args.size()];
                    for(int i=0;i<operands.length;i++)operands[i]=copies.member(args.get(i));
                }else operands=null;
            }
            // Builder-local identity preserves numeric spellings and row order.
            @Override public int hashCode(){
                int hash=31*System.identityHashCode(op)+System.identityHashCode(source);
                if(operands!=null)for(var arg:operands)hash=31*hash+System.identityHashCode(arg);
                return hash;
            }
            @Override public boolean equals(Object obj){
                if(this==obj)return true;
                if(!(obj instanceof Instruction row)||extended!=row.extended||op!=row.op||source!=row.source)return false;
                if(extended!=null)return true;
                if(operands.length!=row.operands.length)return false;
                for(int i=0;i<operands.length;i++)if(operands[i]!=row.operands[i])return false;
                return true;
            }
            String opcode(){return op.getAsString();}
            int size(){return operands==null?extended.getAsJsonArray("operands").size():operands.length;}
            String argument(int i){return (operands==null?extended.getAsJsonArray("operands").get(i):operands[i]).getAsString();}
            JsonObject copy(){
                if(extended!=null)return extended.deepCopy();
                var args=new JsonArray(operands.length);
                for(var arg:operands)args.add(arg.deepCopy());
                var row=new JsonObject();row.add("opcode",op.deepCopy());row.add("operands",args);row.add("source",source.deepCopy());
                return row;
            }
        }
        private static final String CODE="original_instructions";
        private final List<Instruction> code;
        RegisterAbi(JsonObject abi,SourceJsonCopies copies,Map<JsonObject,String> layouts){
            if(!abi.has(CODE)||!abi.get(CODE).isJsonArray()){
                data=copies.copy(abi);code=null;
            }else{
                var rows=abi.getAsJsonArray(CODE);
                var program=new ArrayList<Instruction>(rows.size());
                for(var row:rows)program.add(copies.instruction(row.getAsJsonObject()));
                code=List.copyOf(program);
                var header=new JsonObject();
                for(var e:abi.entrySet())header.add(e.getKey(),CODE.equals(e.getKey())?null:e.getValue());
                data=copies.copy(header);
            }
            renderLayout=layouts==null?identity:layouts.computeIfAbsent(data,ignored->identity);
        }
        List<Instruction> instructions(){return code;}
        private JsonArray originalInstructions(){
            var result=new JsonArray(code.size());
            for(var row:code)result.add(row.copy());
            return result;
        }
        JsonObject copy(){
            var out=data.deepCopy();
            if(code!=null)out.add(CODE,originalInstructions());
            return out;
        }
        // Never clone the diagnostic instruction stream just to query a few
        // binding tables. The returned subset remains caller-owned.
        // Both link preparation consumers borrow these ABI fields read-only.
        JsonObject fields(String... names){
            var out=new JsonObject();
            for(String name:names)if(data.has(name))out.add(name,code!=null&&CODE.equals(name)?originalInstructions():data.get(name));
            return out;
        }
        // Read-only registration views retain source order without copying the JSON tables.
        java.util.Set<String> bindingNames(String table){
            if("original_typed_UAV_loads".equals(table)&&!data.has(table))return java.util.Set.of();
            return java.util.Collections.unmodifiableSet(data.getAsJsonObject(table).keySet());
        }
        String pairRegister(String name,String field){
            return data.getAsJsonObject("texture_sampler_pairs").getAsJsonObject(name).get(field).getAsString();
        }
        boolean hasLoads(){return !data.getAsJsonObject("loads").isEmpty();}
        int sampledUnits(){
            return data.getAsJsonObject("texture_sampler_pairs").size()+data.getAsJsonObject("loads").size();
        }
        void forEachUav(java.util.function.BiConsumer<String,String> consumer){
            if(data.has("original_typed_UAVs"))for(var entry:data.getAsJsonObject("original_typed_UAVs").entrySet())
                consumer.accept(entry.getKey(),entry.getValue().getAsJsonObject().get("dimension").getAsString());
        }
        String identity(){return identity;}
        String renderLayout(){return renderLayout;}
        com.google.gson.JsonArray signature(){return data.getAsJsonArray("signature").deepCopy();}
        boolean hasResources(){return !data.getAsJsonObject("resources").entrySet().isEmpty();}
        String resourceType(String name){
            var item=data.getAsJsonObject("resources").get(name);
            return item==null?null:item.getAsString();
        }
        int rows(String buffer){
            var item=data.getAsJsonObject("cbuffers").get(buffer);
            return item==null?-1:item.getAsInt();
        }
        boolean hasOperand(String opcode,String operand){
            for(var row:instructions())if(row.opcode().equals(opcode))
                for(int i=0;i<row.size();i++)if(row.argument(i).equals(operand))return true;
            return false;
        }
        boolean signedDistortionPair(){
            for(var row:instructions()){
                if(row.opcode().equals("mul_sat")&&row.size()==3&&row.argument(0).equals("o0.xyzw")
                        &&row.argument(2).replace(" ","").equals("l(0x3f800000,0x3f800000,0xbf800000,0xbf800000)"))return true;
            }
            return false;
        }
        boolean hasResource(String name){return data.getAsJsonObject("resources").has(name);}
        void linkOutputs(Map<String,Integer> semantics){
            for(var element:data.getAsJsonArray("signature")){
                var row=element.getAsJsonObject();
                String name=row.get("semantic").getAsString();
                if(row.get("output").getAsBoolean()&&!name.toUpperCase().startsWith("SV_POSITION"))
                    semantics.putIfAbsent(name,semantics.size());
            }
        }
        void checkInputs(Map<String,Integer> semantics){
            for(var element:data.getAsJsonArray("signature")){
                var row=element.getAsJsonObject();
                String name=row.get("semantic").getAsString();
                boolean used=hasInput(row.get("name").getAsString());
                if(!row.get("output").getAsBoolean()&&used&&!name.toUpperCase().startsWith("SV_")&&!semantics.containsKey(name))
                    throw new IllegalArgumentException("Original VS/PS semantic link incomplete: "+name);
            }
        }
        boolean hasInput(String name){return data.getAsJsonObject("inputs").has(name);}
    }

    record StageSource(String material,JsonObject originalMaterial,JsonObject originalTfx,
                       RegisterAbi layout,NativeSolarOwnedMaterialBindings.PreparedStage preparedStage) {
        StageSource(String material,JsonObject originalMaterial,JsonObject originalTfx,
                    JsonObject registerAbi) {
            this(material,originalMaterial,originalTfx,new RegisterAbi(registerAbi),null);
        }
        StageSource {
            // Prepared catalog stages already own private ordered snapshots.
            // Standalone source construction still accepts caller-owned JSON.
            if(preparedStage==null){
                originalMaterial=originalMaterial.deepCopy();originalTfx=originalTfx.deepCopy();
            }
        }
        NativeSolarOwnedMaterialBindings.PreparedStage prepared(String stage) {
            if(preparedStage==null)return NativeSolarOwnedMaterialBindings.prepare(stage,originalMaterial,originalTfx,layout.copy());
            if(!preparedStage.stage().equals(stage))throw new IllegalArgumentException("Source binding stage differs from original shader stage");
            return preparedStage;
        }
        // Only untouched rows have a compile-time address. Even a folded
        // output remains an authored write for the particle address proof.
        byte[] addressRows(boolean gpuRecordScope){
            var rows=originalMaterial.getAsJsonArray("cbuffer_u32");
            if(rows==null)rows=originalMaterial.getAsJsonArray("cbuffer");
            byte[] kinds=new byte[rows.size()];
            for(var entry:originalTfx.getAsJsonObject("outputs").entrySet()){
                int row=Integer.parseInt(entry.getKey());
                var output=entry.getValue().getAsJsonObject();
                int size="mat4".equals(output.get("type").getAsString())?4:1;
                java.util.Arrays.fill(kinds,row,row+size,(byte)-1);
                var expression=output.getAsJsonObject("expression");
                if(gpuRecordScope&&"input".equals(expression.get("op").getAsString())
                        &&expression.has("kind")&&"float".equals(expression.get("kind").getAsString())
                        &&expression.has("extern")&&expression.get("extern").getAsInt()==27&&expression.has("index")){
                    int input=expression.get("index").getAsInt();
                    if(input==83||input==84)kinds[row]=(byte)input;
                }
            }
            return kinds;
        }
        @Override public JsonObject originalMaterial() { return originalMaterial.deepCopy(); }
        @Override public JsonObject originalTfx() { return originalTfx.deepCopy(); }
        JsonObject registerAbi() { return layout.copy(); }
    }
    record Dispatch(StageSource source,NativeSolarOwnedMaterialBindings.BoundStage bindings,
                    int groupsX,int groupsY,int groupsZ,boolean nativeDispatchFlag) {}
    record CpuFrame(boolean emissionEnabled,boolean sourceBlocked,float sourceDeltaSeconds,
                    float originalEffectDuration,NativeSolarSourceInputs.Bounds bounds,NativeSolarSourceInputs.View view,
                    int originalEffectFlags,NativeSolarSourceInputs.OriginalLength originalLength,
                    float lodReduction,boolean visibilityRequired,boolean visibilityProviderPresent,
                    int sourceRecordLimit,List<NativeSolarSourceEmitter.RecordState> records,
                    NativeSolarParticleCpu.Inputs CPUInputs) {}

    /**7714A0's real caller inputs after resolved resource handles and byte/16 shifts.
     * sourceHeaderInt4 may be null only for the actual native null-header branch.
     * Each resource view retains its original type, dimension and backing.
     */
    record Scope80(NativeSolarOwnedMaterialBindings.SourceResourceView input0,
                   NativeSolarOwnedMaterialBindings.SourceResourceView input1,
                   NativeSolarOwnedMaterialBindings.SourceResourceView arena1,
                   NativeSolarOwnedMaterialBindings.SourceResourceView arena2,
                   NativeSolarOwnedMaterialBindings.SourceResourceView arena3,
                   NativeSolarOwnedMaterialBindings.SourceResourceView optionalInput5,
                   Integer optionalInputBaseScalar,
                   NativeSolarOwnedMaterialBindings.SourceResourceView output7,
                   NativeSolarOwnedMaterialBindings.SourceResourceView output8,
                   int count,int sourceExtraCountAtA0,int sourceFirstBaseVec4,int sourceFirstStrideVec4,
                   int sourceSecondBaseVec4,int sourceSecondStrideVec4,int[] sourceHeaderInt4) {
        Scope80 {
            if(count<0 || sourceExtraCountAtA0<0 || sourceFirstBaseVec4<0 || sourceFirstStrideVec4<0
                    || sourceSecondBaseVec4<0 || sourceSecondStrideVec4<0)
                throw new IllegalArgumentException("Original GPU scope integer domain differs");
            if(sourceHeaderInt4!=null) {
                if(sourceHeaderInt4.length!=4)throw new IllegalArgumentException("Original four-word header required");
                sourceHeaderInt4=sourceHeaderInt4.clone();
            }
            if(optionalInput5!=null && optionalInputBaseScalar==null)
                throw new IllegalArgumentException("Original optional-buffer offset missing");
        }
    }

    private final String particle;
    private final NativeSolarSourceInputs.DistanceProgram distanceProgram;
    private final int sourceFlags;
    private final NativeSolarParticleCpu.State cpu;
    private NativeSolarSourceEmitter emitter;
    private float normalizedAge;

    NativeSolarOwnedParticleRuntime(String originalParticle,byte[] originalCpuProgram,
                                    NativeSolarParticleCpu.State originalState,float originalAge) {
        if(originalParticle==null || originalCpuProgram==null || originalState==null || !Float.isFinite(originalAge))
            throw new IllegalArgumentException("Original particle, program, state and clock required");
        particle=originalParticle;distanceProgram=NativeSolarSourceInputs.DistanceProgram.prepare(originalCpuProgram);
        sourceFlags=ByteBuffer.wrap(originalCpuProgram).order(ByteOrder.LITTLE_ENDIAN).getInt(0x44);cpu=originalState;normalizedAge=originalAge;
    }
    NativeSolarOwnedParticleRuntime(String particle,NativeSolarSourceAssets.Cpu source,
                                   NativeSolarParticleCpu.State state,float age) {
        this.particle=java.util.Objects.requireNonNull(particle);this.cpu=java.util.Objects.requireNonNull(state);
        if(!Float.isFinite(age))throw new IllegalArgumentException("Actual initial source age required");
        distanceProgram=source.distanceProgram();sourceFlags=source.flags();normalizedAge=age;
    }

    /**3906D0: original stage7 then0, followed by descriptor+20 truncation. */
    void initialize(NativeSolarParticleCpu.Inputs originalInputs) {
        if(emitter!=null)throw new IllegalStateException("Original emitter already initialized");
        NativeSolarParticleCpu.stage(cpu,7,originalInputs);
        NativeSolarParticleCpu.stage(cpu,0,originalInputs);
        emitter=new NativeSolarSourceEmitter(cpu.descriptor(0x10));
    }

    /**38C1F0 queues kind3/+C=1 through38E470.392821 consumes that
     * publication with3906D0(restart=1): stage0 only, source44 bit2 controls
     * rearming +220 from descriptor16, then descriptor2 age becomes zero.
     * Stage7, live records and the emission fraction are deliberately retained. */
    void republishOriginal3906D0(NativeSolarParticleCpu.Inputs originalInputs) {
        if(emitter==null||originalInputs==null)throw new IllegalStateException("Actual initialized source publication required");
        NativeSolarParticleCpu.stage(cpu,0,originalInputs);
        int flags=sourceFlags;
        if((flags&4)!=0)emitter.originalRearmBurst(cpu.descriptor(0x10));
        normalizedAge=0.0f;cpu.supplyOriginalDescriptor(2,0.0f);
        if(cpu.originalDescriptorBank(46)==4)cpu.supplyOriginalDescriptor(46,0.0f);
    }

    /**38F0C0 writes distance/age before stage1;777C60 then consumes source counts.
     * Birth/update/prepare CPU per-record stages remain separately addressed
     * through sourceStage below, preserving their real producer call order.
     */
    NativeSolarSourceEmitter.Result advanceEmitter(CpuFrame frame) {
        prepareEmitterFrame(frame);return emitPreparedFrame(frame);
    }
    /**7781A0 distance births read descriptors after stage1. The collector
     * resolves that actual per-group count between these two source phases. */
    void prepareEmitterFrame(CpuFrame frame) {
        if(emitter==null || frame==null || frame.CPUInputs()==null)
            throw new IllegalArgumentException("Initialized source emitter frame required");
        NativeSolarSourceInputs.Distance distance=NativeSolarSourceInputs.distance(distanceProgram,frame.bounds(),frame.view(),
                frame.originalEffectFlags(),frame.originalLength());
        cpu.supplyOriginalDescriptor(0x20,distance.sourceFade());
        cpu.supplyOriginalDescriptor(0x33,distance.scaledSurfaceDistance());
        normalizedAge=NativeSolarSourceInputs.advanceNormalizedAge(normalizedAge,frame.sourceDeltaSeconds(),frame.originalEffectDuration());
        cpu.supplyOriginalDescriptor(2,normalizedAge);
        NativeSolarParticleCpu.stage(cpu,1,frame.CPUInputs());
    }
    NativeSolarSourceEmitter.Result emitPreparedFrame(CpuFrame frame) {
        if(emitter==null||frame==null)throw new IllegalArgumentException("Prepared actual source emitter frame required");
        return emitter.advance(new NativeSolarSourceEmitter.Frame(frame.emissionEnabled(),frame.sourceBlocked(),
                frame.sourceDeltaSeconds(),cpu.descriptor(0x0a),cpu.descriptor(0x11),frame.lodReduction(),
                frame.visibilityRequired(),frame.visibilityProviderPresent(),frame.sourceRecordLimit(),frame.records()));
    }

    /** MC-only stopped-short-Work handoff; it never changes CPU dt/age or
     * source descriptor values. The certified caller retains one real burst. */
    NativeSolarSourceEmitter.Result emitPreparedMcPendingBurstOnly(CpuFrame frame) {
        if(emitter==null||frame==null)throw new IllegalArgumentException("Prepared actual source emitter frame required");
        return emitter.advanceMcPendingBurstOnly(new NativeSolarSourceEmitter.Frame(frame.emissionEnabled(),frame.sourceBlocked(),
                frame.sourceDeltaSeconds(),cpu.descriptor(0x0a),cpu.descriptor(0x11),frame.lodReduction(),
                frame.visibilityRequired(),frame.visibilityProviderPresent(),frame.sourceRecordLimit(),frame.records()));
    }

    void sourceStage(int originalStage,NativeSolarParticleCpu.Inputs actualInputs) {
        NativeSolarParticleCpu.stage(cpu,originalStage,actualInputs);
    }

    /** Exact7714A0 scalar/resource snapshots, passed into the same material
     * assembler as actual raster stages. Unwritten fields are not defaulted.
     */
    static Dispatch sourceDispatch(StageSource stage,Scope80 originalScope,
                                    Map<String,float[]> originalOtherScalars,
                                    Map<String,float[]> originalFrameBuffers,
                                    Map<String,Object> originalOtherResources,
                                    NativeSolarSourceTfx.OriginalMath originalMath) {
        if(stage==null || originalScope==null || originalOtherScalars==null || originalOtherResources==null)
            throw new IllegalArgumentException("Complete original GPU stage input required");
        Map<String,float[]> scalars=new HashMap<>(8);
        //77167D..7717B2 writes all four lanes. The caller capacity argument
        // at775E10 arg17 is not read by7714A0; it is not this vector's w.
        scalars.put("80:5:vec4",new float[]{unsigned(originalScope.sourceFirstBaseVec4()),
            unsigned(originalScope.sourceFirstStrideVec4()),unsigned(originalScope.sourceSecondBaseVec4()),
            unsigned(originalScope.sourceSecondStrideVec4())});
        scalars.put("80:32:float",splat(unsigned(originalScope.count())));
        scalars.put("80:40:float",splat(unsigned(originalScope.sourceExtraCountAtA0())));
        int[] header=originalScope.sourceHeaderInt4();
        scalars.put("80:9:vec4",header==null?new float[4]:new float[]{header[0],header[1],header[2],header[3]});
        Map<String,Object> resources=new HashMap<>(16);
        put(resources,"80:0:texture",originalScope.input0());put(resources,"80:1:texture",originalScope.input1());
        put(resources,"80:2:texture",originalScope.arena1());put(resources,"80:3:texture",originalScope.arena2());
        put(resources,"80:4:texture",originalScope.arena3());
        if(originalScope.optionalInput5()!=null) {
            put(resources,"80:5:texture",originalScope.optionalInput5());
            scalars.put("80:12:float",splat(unsigned(originalScope.optionalInputBaseScalar())));
        }
        put(resources,"80:7:uav",originalScope.output7());put(resources,"80:8:uav",originalScope.output8());
        NativeSolarOwnedMaterialBindings.BoundStage bound=NativeSolarOwnedMaterialBindings.bind(stage.prepared("Compute"),
                NativeRenderBindings.duringBind(originalOtherScalars,scalars),originalFrameBuffers,
                NativeRenderBindings.duringBind(originalOtherResources,resources),originalMath);
        //775ED6..775EE1: deliberately floor(count/64)+1, even for count0 or64.
        return new Dispatch(stage,bound,(originalScope.count()>>>6)+1,1,1,true);
    }

    String sourceParticle() { return particle; }
    NativeSolarParticleCpu.State sourceState() { return cpu; }
    private static void put(Map<String,Object> destination,String key,Object value) {
        if(value!=null)destination.put(key,value); // Missing referenced fields fail material assembly.
    }
    private static float unsigned(int value) { return (float)Integer.toUnsignedLong(value); }
    private static float[] splat(float value) { return new float[]{value,value,value,value}; }
}
