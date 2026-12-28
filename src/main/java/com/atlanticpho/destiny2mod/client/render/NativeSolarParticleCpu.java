package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;

/** Current C2EA0C particle namespace, eight source stages; unregistered.
 * This evaluator does not select stages, initialize missing banks, manufacture
 * actor/scene/host inputs, or execute the separate GPU particle programs.
 * CPU opcode13 uses base,target,weight; it is not the TFX AST convention.
 */
final class NativeSolarParticleCpu {
    static final boolean RUNTIME_ADMITTED = false;
    static final boolean WHOLE_SKILL_TEST_ALLOWED = false;
    private static final int[] READ_SHUFFLE = {0x1b,0x1a,0x11,0xbb,0,0x55,0xaa,0xff};
    private static final int[][] WRITE_LANES = {{0,1,2,3},{0,1,2},{0,1},{2,3},{0},{1},{2},{3}};

    record Transform(float[] position, float[] quaternion) {
        Transform { position=vector(position); quaternion=vector(quaternion); }
        @Override public float[] position() { return position.clone(); }
        @Override public float[] quaternion() { return quaternion.clone(); }
    }

    private static final java.util.HexFormat CHANNEL_HEX=java.util.HexFormat.of().withUpperCase();
    // These CPU hosts distinguish absent channels from explicit zero, unlike op92.
    static Map<String,Float> namedRows(NativeSolarObjectChannels.Snapshot channels){
        var rows=channels.rows();
        var named=HashMap.<String,Float>newHashMap(rows.size());
        for(var row:rows)named.put(CHANNEL_HEX.toHexDigits(row.name()),Float.intBitsToFloat(row.value().xBits()));
        return named;
    }

    /** These are resolved source lookups, including the original54 scratch rule. */
    record Inputs(Map<Integer,Float> hostScalars, Map<String,Float> channels,
                  Map<Integer,float[]> resolvedSceneVectors, NativeSolarFloatMath originalMath) {
        Inputs {
            if(hostScalars==null || channels==null || resolvedSceneVectors==null || originalMath==null)
                throw new IllegalArgumentException("Complete source CPU input snapshot required");
            // Input producers publish completed maps. Expressions read them,
            // and State.write transfers the requested lanes into the register bank.
        }
    }

    /** One read-only program is shared within its source resource generation.
     * Emitter/record register banks, written masks and RNG stay on State. */
    static final class Program {
        // Code contains no emitter, RNG or binding to a resource generation.
        // A new Program binds it to each independently verified asset set.
        private final Code code;
        static final class Code {
            private final float[][] constants,defaults;
            private final int[] descriptors;
            private final Instruction[][] stages;
            Code(JsonObject source){
                if(source.getAsJsonArray("stages").size()!=8)throw new IllegalArgumentException("Eight original stages required");
                constants=vectors(source.getAsJsonArray("constants"));defaults=vectors(source.getAsJsonArray("defaults"));
                var table=source.getAsJsonArray("descriptors");
                descriptors=new int[table==null?0:Math.multiplyExact(table.size(),2)];
                for(int i=0;i<descriptors.length/2;i++){
                    var pair=table.get(i).getAsJsonArray();
                    descriptors[i*2]=pair.get(0).getAsInt();descriptors[i*2+1]=pair.get(1).getAsInt();
                }
                var unused=NativeSolarParticleScratchReads.unconsumedCopies(source);
                stages=new Instruction[8][];
                for(int stage=0;stage<stages.length;stage++){
                    var instructions=new java.util.ArrayList<Instruction>();
                    for(var raw:source.getAsJsonArray("stages").get(stage).getAsJsonArray()){
                        var write=raw.getAsJsonObject();
                        if(write.has("offset")&&unused.get(stage).contains(write.get("offset").getAsInt()))continue;
                        var expression=compile(write.getAsJsonObject("expression"),0);
                        if(write.has("target_transform")){
                            int slot=write.get("target_transform").getAsInt();
                            instructions.add((state,inputs)->state.supplyOriginalTransform(slot,asTransform(expression.evaluate(state,inputs))));
                        }else{
                            var target=write.getAsJsonArray("target");
                            int bank=target.get(0).getAsInt(),row=target.get(1).getAsInt(),field=target.get(2).getAsInt();
                            instructions.add((state,inputs)->state.write(bank,row,field,asVector(expression.evaluate(state,inputs))));
                        }
                    }
                    stages[stage]=instructions.toArray(Instruction[]::new);
                }
            }
        }
        Program(JsonObject original) {
            if(original==null)throw new IllegalArgumentException("Original CPU program required");
            code=new Code(original);
        }
        Program(Code compiled) {
            code=compiled;
        }
        int descriptorBank(int index){return code.descriptors[index*2];}
        int descriptorScalar(int index){return code.descriptors[index*2+1];}
        private static float[][] vectors(JsonArray rows) {
            float[][] result=new float[rows.size()][];
            for(int row=0;row<result.length;row++)result[row]=jsonVector(rows.get(row).getAsJsonArray());
            return result;
        }
    }
    /** Banks 3-6 are a captured value, unlike per-record banks 0-1 or shared scratch bank 2.
     * Published rows are never mutated. A partial write replaces just that row. */
    private static final class EmitterBanks {
        private record Row(float[] value,int mask) {}
        private final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<Row> rows;
        private Object domain;
        private boolean shared;
        EmitterBanks(){rows=new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(4);domain=new Object();}
        private EmitterBanks(EmitterBanks other){rows=other.rows.clone();domain=other.domain;}
        EmitterBanks share(){shared=true;return this;}
        EmitterBanks put(int key,float[] value,int mask){
            var target=shared?new EmitterBanks(this):this;
            if(target.rows.put(key,new Row(value,mask))==null)target.domain=new Object();
            return target;
        }
        EmitterBanks importFrom(EmitterBanks next){
            if(this==next)return this;
            if(domain==next.domain||next.rows.keySet().containsAll(rows.keySet()))return next.share();
            // A record may have authored a row absent in the incoming emitter.
            var merged=new EmitterBanks(this);
            merged.rows.putAll(next.rows);
            merged.domain=new Object();
            return merged;
        }
    }
    /** Source rows are u8 indices. Keep the value and written-lane mask at the
     * same index instead of boxing and hashing both on every opcode/vertex.
     * Storage grows only when an actual writer addresses a row; spare capacity
     * never supplies a value or marks an unwritten lane as initialized. */
    private static final class MutableBank {
        private float[][] values=new float[0][];
        private byte[] masks=new byte[0];
        float[] value(int row){return row<values.length?values[row]:null;}
        int mask(int row){return row<masks.length?masks[row]:0;}
        void capacity(int row){
            if(row<values.length)return;
            int length=Math.max(row+1,Math.max(4,values.length*2));
            values=java.util.Arrays.copyOf(values,length);masks=java.util.Arrays.copyOf(masks,length);
        }
        float[] writable(int row){capacity(row);if(values[row]==null)values[row]=new float[4];return values[row];}
        void put(int row,float[] value,int mask){capacity(row);values[row]=value;masks[row]=(byte)mask;}
        void written(int row,int mask){masks[row]=(byte)mask;}
    }
    static final class State implements NativeSolarDistanceEmission.Banks {
        private final Program program;
        private EmitterBanks inherited;
        private final MutableBank bank0=new MutableBank(),bank1=new MutableBank();
        private final MutableBank scratch;
        // Shared immutable emitter snapshot; only authored record writes are private.
        private Map<Integer,Transform> transformBase,transformWrites,transformSnapshot;
        private State transformOwner;
        private int seed;

        State(JsonObject originalDecodedProgram, int originalSeed,
              Map<Integer,float[]> originalAllocatedRows, Map<Integer,Transform> originalTransforms) {
            this(new Program(originalDecodedProgram),originalSeed,originalAllocatedRows,originalTransforms);
        }
        State(Program preparedProgram, int originalSeed,
              Map<Integer,float[]> originalAllocatedRows, Map<Integer,Transform> originalTransforms) {
            this(preparedProgram,originalSeed,originalTransforms,new MutableBank(),new EmitterBanks());
            if(originalAllocatedRows==null)
                throw new IllegalArgumentException("Original CPU program and allocated banks required");
            originalAllocatedRows.forEach((key,value)->{
                if(key<0||key>=7*64)throw new IllegalArgumentException("Actual bank*64+row allocation address required");
                //Legacy host allocation keys retain their public format. The
                //source 4C/4D operands carry a full u8 row: bank*64 internally
                //aliased constants64+ with the next bank and rejected them.
                supplyOriginalRow(key>>>6,key&63,value);
            });
        }
        private State(Program program,int originalSeed,Map<Integer,Transform> originalTransforms,MutableBank scratch,EmitterBanks inherited) {
            this.scratch=scratch;this.inherited=inherited;
            if(originalTransforms==null)throw new IllegalArgumentException("Original CPU transforms required");
            this.program=program;seed=originalSeed;
            transformBase=Map.copyOf(originalTransforms);
        }

        // Only emitters with the 0x200-byte zeroed bank-5 prefix opt in.
        // EmitterBanks copies on first write, including partial lane updates.
        private static final EmitterBanks CLEARED_EMITTER=clearedEmitter();
        private static EmitterBanks clearedEmitter(){
            var banks=new EmitterBanks();
            for(int i=0;i<32;i++)banks.put(address(5,i),new float[4],15);
            return banks.share();
        }
        void initializeClearedEmitter(){inherited=CLEARED_EMITTER;}

        void supplyOriginalRow(int bank,int register,float[] actualRow) {
            int key=address(bank,register);
            if(bank>=3){inherited=inherited.put(key,vector(actualRow),15);return;}
            mutableBank(key).put(register,vector(actualRow),15);
        }
        /** Explicit MC allocation policy for selected fresh record lanes.
         * This is not an original bank/default reconstruction. Other lanes
         * retain their independent written masks and can still reject reads. */
        void initializeMcRecordLanes(int bank,int register,float[] values,int mask) {
            if((bank!=0&&bank!=1)||mask<=0||mask>15||values.length!=4)
                throw new IllegalArgumentException("Bounded MC record lane initialization required");
            int key=address(bank,register),written=mutableBank(key).mask(register);
            if((written&mask)!=0)throw new IllegalStateException("MC initialization would overwrite a supplied record lane");
            var value=mutableBank(key).writable(register);
            for(int lane=0;lane<4;lane++)if((mask&(1<<lane))!=0)value[lane]=values[lane];
            mutableBank(key).written(register,written|mask);
        }
        float[] originalRow(int bank,int register) {
            int key=address(bank,register);
            if(maskAt(key)!=15)throw new IllegalArgumentException("Original complete bank row missing: "+bank+":"+register);
            return valueAt(key).clone();
        }
        float descriptor(int descriptorIndex) {
            int bank=program.descriptorBank(descriptorIndex),scalar=program.descriptorScalar(descriptorIndex);
            if(bank==255)throw new IllegalArgumentException("Original descriptor is absent");
            return readScalar(bank,scalar);
        }
        void supplyOriginalDescriptor(int descriptorIndex,float actualValue) {
            int bank=program.descriptorBank(descriptorIndex),scalar=program.descriptorScalar(descriptorIndex);
            if(bank==255)return; // Original75B300 no-write sentinel.
            writeScalar(bank,scalar,actualValue);
        }
        int originalSeed() { return seed; }
        void originalSeed(int sourceSeed) { seed=sourceSeed; }
        boolean originalDescriptorPresent(int index) {
            return program.descriptorBank(index)!=255;
        }
        int originalDescriptorBank(int index) {
            return program.descriptorBank(index);
        }
        @Override public float scalar(int signedBank,int scalar) {
            if(signedBank<0)throw new IllegalArgumentException("Distance descriptors require their actual nonnegative bank");
            return readScalar(signedBank,scalar);
        }
        /** MC record allocation reuses the source emitter snapshot and its
         * written-lane mask. Fresh record banks stay unwritten until birth
         * stages supply them; allocation zeros never become formula inputs.
         */
        State allocateMcRecord(int recordSeed,Map<Integer,Transform> actualTransforms) {
            return new State(program,recordSeed,actualTransforms,scratch,inherited.share());
        }
        State allocateMcRecord(int recordSeed) {
            State record=allocateMcRecord(recordSeed,originalTransforms());
            record.transformOwner=this;
            return record;
        }
        /** 18F8620/8741 copy the first record's two source arenas before
         * writing each endpoint-strip sample. Preserve lane provenance too. */
        void copyOriginalRecordFrom(State first,int bank0Rows,int bank1Rows) {
            for(int bank=0;bank<2;bank++)for(int row=0;row<(bank==0?bank0Rows:bank1Rows);row++) {
                int key=address(bank,row);var value=first.mutableBank(key).value(row);
                mutableBank(key).put(row,value==null?null:value.clone(),first.mutableBank(key).mask(row));
            }
        }
        /** Stage1 updates emitter banks; record stages see that actual latest
         * snapshot while retaining bank0/bank1, the actual two record streams
         * bound at76F75B..76F76B. Bank2 is shared scratch, not a record arena.
         */
        void importMcEmitter(State emitter) {
            inherited=inherited.importFrom(emitter.inherited);
        }
        void supplyOriginalTransform(int index,Transform actual) {
            java.util.Objects.requireNonNull(actual);
            if(transformWrites==null)transformWrites=new HashMap<>();
            transformWrites.put(index,actual);transformSnapshot=null;
        }
        float[] originalBankPrefix(int bank,int rowCount) {
            if(rowCount<0||rowCount>64)throw new IllegalArgumentException("Original bank prefix required");
            float[] prefix=new float[rowCount*4];
            for(int row=0;row<rowCount;row++)copyOriginalTransportRow(bank,row,15,prefix,row*4);
            return prefix;
        }
        int originalWrittenMask(int bank,int row){return maskAt(address(bank,row));}
        /**Transport only. Callers must validate the consumed original lane mask
         * before treating storage as shader input; unwritten padding is not a
         * source formula value and cannot satisfy originalRow/read. */
        float[] originalTransportRow(int bank,int row,int consumedMask) {
            float[] value=transportRow(bank,row,consumedMask);
            return value==null?new float[4]:value.clone();
        }
        private float[] transportRow(int bank,int row,int consumedMask) {
            int key=address(bank,row),written=maskAt(key);
            if((written&consumedMask)!=consumedMask)throw new IllegalArgumentException("Consumed original stream lane missing: "+bank+":"+row);
            return valueAt(key);
        }
        void copyOriginalTransportRow(int bank,int row,int consumedMask,float[] destination,int offset) {
            float[] value=transportRow(bank,row,consumedMask);
            if(value==null)java.util.Arrays.fill(destination,offset,offset+4,0f);
            else System.arraycopy(value,0,destination,offset,4);
        }
        void putOriginalTransportRow(int bank,int row,int consumedMask,java.nio.ByteBuffer destination) {
            float[] value=transportRow(bank,row,consumedMask);
            for(int lane=0;lane<4;lane++)destination.putFloat(value==null?0f:value[lane]);
        }
        int originalNextUpper16() { seed=seed*0x19660d+0x3c6ef35f;return seed>>>16; }
        /** Native unchecked signed-bank descriptor read. BankFF addresses the
         * descriptor table itself; this differs from a caller's explicit FF gate. */
        float originalUncheckedScalar(int index) {
            return descriptorLane(index,0);
        }
        float descriptorLane(int index,int component) {
            int bank=program.descriptorBank(index),at=program.descriptorScalar(index)+component;
            if(bank!=255)return readScalar(bank,at);
            int first=at*2;
            if(first+1>=program.code.descriptors.length/2)
                throw new IllegalArgumentException("Unchecked descriptor reads beyond the preserved source table");
            int low=program.descriptorBank(first)|(program.descriptorScalar(first)<<8);
            int high=program.descriptorBank(first+1)|(program.descriptorScalar(first+1)<<8);
            return Float.intBitsToFloat(low|(high<<16));
        }
        float[] originalUncheckedDescriptor(int index,int components) {
            if(components<1||components>4)throw new IllegalArgumentException("Original scalar/vector descriptor required");
            float[] value=new float[components];
            for(int i=0;i<components;i++)value[i]=descriptorLane(index,i);
            return value;
        }
        /**776880 stores three native components without overwriting the fourth lane. */
        void originalDescriptorComponents(int index,float[] value,int components) {
            if(value==null||components<1||components>value.length)
                throw new IllegalArgumentException("Original descriptor component write required");
            int bank=program.descriptorBank(index),scalar=program.descriptorScalar(index);
            if(bank==255)throw new IllegalArgumentException("Unchecked output FF storage needs its actual output-table allocation");
            for(int i=0;i<components;i++)writeScalar(bank,scalar+i,value[i]);
        }
        Map<Integer,Transform> originalTransforms() {
            if(transformWrites==null||transformWrites.isEmpty())return transformBase;
            if(transformSnapshot==null){
                var merged=new HashMap<>(transformBase);merged.putAll(transformWrites);
                transformSnapshot=Map.copyOf(merged);
            }
            return transformSnapshot;
        }
        Transform originalTransform(int slot) {
            Transform own=transformWrites==null?null:transformWrites.get(slot);
            return own==null?transformBase.get(slot):own;
        }
        void importOriginalTransforms(State emitter) {
            var next=emitter.originalTransforms();
            // A change of owner (including endpoint copies) must preserve old
            // slots absent from the incoming emitter, as putAll did. An emitter
            // never deletes slots, so subsequent imports examine private writes only.
            if(transformOwner!=emitter)for(var entry:transformBase.entrySet())
                if(!next.containsKey(entry.getKey())&&(transformWrites==null||!transformWrites.containsKey(entry.getKey())))
                    supplyOriginalTransform(entry.getKey(),entry.getValue());
            if(transformWrites!=null){
                var keys=transformWrites.keySet().iterator();
                while(keys.hasNext())if(next.containsKey(keys.next()))keys.remove();
            }
            transformBase=next;transformOwner=emitter;transformSnapshot=null;
        }
        void originalDescriptorScalar(int index,float value) {
            int bank=program.descriptorBank(index);
            if(bank==255)throw new IllegalArgumentException("Unchecked output FF storage needs its actual output-table allocation");
            writeScalar(bank,program.descriptorScalar(index),value);
        }
        private float readScalar(int bank,int scalar) {
            int row=scalar/4,lane=scalar%4,key=address(bank,row);
            if((maskAt(key)&(1<<lane))==0)
                throw new IllegalArgumentException("Original CPU read before source initialization: "+bank+":"+row+":"+(4+lane));
            return valueAt(key)[lane];
        }
        private void writeScalar(int bank,int scalar,float value) {
            int row=scalar/4,lane=scalar%4,key=address(bank,row),mask=maskAt(key)|(1<<lane);
            if(bank>=3){
                float[] prior=valueAt(key),next=prior==null?new float[4]:prior.clone();
                next[lane]=value;inherited=inherited.put(key,next,mask);
            }else{mutableBank(key).writable(row)[lane]=value;mutableBank(key).written(row,mask);}
        }
        private float[] read(int bank,int register,int field) {
            int key=address(bank,register), imm=READ_SHUFFLE[field], mask=0;
            for(int i=0;i<4;i++)mask|=1<<((imm>>>(6-2*i))&3);
            if((maskAt(key)&mask)!=mask)
                throw new IllegalArgumentException("Original CPU read before source initialization: "+bank+":"+register+":"+field);
            float[] raw=valueAt(key),out=new float[4];
            for(int i=0;i<4;i++)out[i]=raw[(imm>>>(6-2*i))&3];return out;
        }
        private void write(int bank,int register,int field,float[] value) {
            int key=address(bank,register),mask=maskAt(key);
            // Unwritten storage is not a provider: its mask remains unset.
            float[] old;
            if(bank>=3){var prior=valueAt(key);old=prior==null?new float[4]:prior.clone();}
            else old=mutableBank(key).writable(register);
            int[] lanes=WRITE_LANES[field];
            for(int i=0;i<lanes.length;i++){old[lanes[i]]=value[i];mask|=1<<lanes[i];}
            if(bank>=3)inherited=inherited.put(key,old,mask);
            else mutableBank(key).written(register,mask);
        }
        // The source constant pool may exceed 256 vectors (e.g. 80C3C8C6).
        // Inline expressions index the full pool. A bank operand addresses a
        // single u8 row. Never flatten the pool into adjacent register banks.
        private float[] programRow(int key){
            int index=key&255;
            float[][] pool=switch(key>>>8){case 3->program.code.constants;case 6->program.code.defaults;default->null;};
            return pool!=null&&index<pool.length?pool[index]:null;
        }
        private int maskAt(int key){
            if(key<3*256)return mutableBank(key).mask(key&255);
            var row=inherited.rows.get(key);return row!=null?row.mask():programRow(key)!=null?15:0;
        }
        private float[] valueAt(int key){
            if(key<3*256)return mutableBank(key).value(key&255);
            var row=inherited.rows.get(key);return row!=null?row.value():programRow(key);
        }
        private MutableBank mutableBank(int key){return switch(key>>>8){case 0->bank0;case 1->bank1;case 2->scratch;default->throw new IllegalArgumentException("Not a mutable particle bank");};}
    }

    private NativeSolarParticleCpu() {}

    static void stage(State state,int sourceStage,Inputs inputs) {
        if(state==null || inputs==null || sourceStage<0 || sourceStage>=8)
            throw new IllegalArgumentException("Actual original CPU stage required");
        for(var instruction:state.program.code.stages[sourceStage])instruction.apply(state,inputs);
    }

    @FunctionalInterface private interface Instruction { void apply(State state,Inputs inputs); }
    @FunctionalInterface interface Expression { Object evaluate(State state,Inputs inputs); }

    /** Bind static operands at resource admission. The resulting program only
     * receives the live banks, transforms, random stream and frame inputs. */
    static Expression compile(JsonObject node,int depth){
        if(node==null||depth>256)throw new IllegalArgumentException("Invalid original CPU AST");
        String op=node.get("op").getAsString();
        switch(op){
            case "constant":{
                float[] value=jsonVector(node.getAsJsonArray("value"));
                return (state,inputs)->value;
            }
            case "read":{
                var address=node.getAsJsonArray("address");
                int bank=address.get(0).getAsInt(),row=address.get(1).getAsInt(),field=address.get(2).getAsInt();
                return (state,inputs)->state.read(bank,row,field);
            }
            case "random":return (state,inputs)->{
                state.seed=1664525*state.seed+1013904223;return splat((state.seed>>>16)*bits(0x37800080));
            };
            case "host_scalar":{
                int index=node.get("index").getAsInt();
                return (state,inputs)->{
                    Float value=inputs.hostScalars.get(index);
                    if(value==null)throw new IllegalArgumentException("Particle host scalar missing: index="+index);
                    return splat(value);
                };
            }
            case "channel":{
                String key=node.get("key").getAsString();
                return (state,inputs)->{
                    Float value=inputs.channels.get(key);
                    if(value==null)throw new IllegalArgumentException("Original named channel missing: "+key);
                    return splat(value);
                };
            }
            case "scene_vector":{
                int index=node.get("index").getAsInt();
                return (state,inputs)->{
                    float[] value=inputs.resolvedSceneVectors.get(index);
                    if(value==null)throw new IllegalArgumentException("Resolved original scene lookup missing");
                    return value;
                };
            }
            case "read_transform":{
                var arg=compile(node.getAsJsonObject("arg"),depth+1);
                return (state,inputs)->{
                    float value=asVector(arg.evaluate(state,inputs))[0];
                    if(!Float.isFinite(value))throw new IllegalArgumentException("Original transform index is nonfinite");
                    Transform transform=state.originalTransform((int)value);
                    if(transform==null)throw new IllegalArgumentException("Original transform missing");
                    return transform;
                };
            }
        }
        var constants=op.equals("gradient8")
                ?NativeSolarTfxGradient.prepare(node.getAsJsonArray("constants"),11)
                :node.has("constants")?constants(node):null;
        var args=node.getAsJsonArray("args");
        if(args!=null){
            var operands=new Expression[args.size()];
            for(int i=0;i<operands.length;i++)operands[i]=compile(args.get(i).getAsJsonObject(),depth+1);
            return (state,inputs)->{
                var values=new Object[operands.length];
                for(int i=0;i<values.length;i++)values[i]=operands[i].evaluate(state,inputs);
                return applyMulti(op,values,constants,inputs);
            };
        }
        var arg=compile(node.getAsJsonObject("arg"),depth+1);
        int[] components=null;
        if(op.equals("swizzle")){
            components=new int[4];var source=node.getAsJsonArray("components");
            for(int i=0;i<4;i++)components[i]=source.get(i).getAsInt();
        }
        int[] lanes=components;
        return (state,inputs)->applyUnary(op,asVector(arg.evaluate(state,inputs)),constants,lanes,inputs);
    }

    private static Object applyMulti(String op,Object[] values,float[][] constants,Inputs inputs){
        if(op.equals("offset_transform") || op.equals("world_offset_transform")) {
            Transform frame=asTransform(values[0]);float[] p=frame.position(),offset=asVector(values[1]);
            float[] delta=op.equals("offset_transform")?rotate(frame.quaternion,offset):offset;
            for(int i=0;i<3;i++)p[i]+=delta[i];return new Transform(p,frame.quaternion);
        }
        if(op.equals("rotate_transform_about_reference") || op.equals("rotate_transform_in_reference_axes")) {
            Transform frame=asTransform(values[0]),reference=asTransform(values[1]);
            float[] delta=axisAngle(asVector(values[2]),asVector(values[3])[0],inputs.originalMath);
            float[] q0=reference.quaternion,inverse=q0.clone();inverse[3]=0.0f-inverse[3];
            float[] q=hamilton(q0,hamilton(delta,hamilton(inverse,frame.quaternion))),p=frame.position();
            if(op.equals("rotate_transform_about_reference")) {
                float[] first=rotate(inverse,p),second=rotate(inverse,reference.position),local=new float[4];
                // C2DBB2..C2DC13 first computes 1/reference.w, then
                // subtracts it from zero and multiplies the rotated origin.
                float negativeInverse=0.0f-(1.0f/reference.position[3]);
                for(int i=0;i<3;i++)local[i]=first[i]+negativeInverse*second[i];
                local[3]=1.0f;
                float[] world=rotate(q0,rotate(delta,local));
                for(int i=0;i<3;i++)p[i]=world[i]+reference.position[i];p[3]=1.0f;
            }
            return new Transform(p,q);
        }
        float[] a=asVector(values[0]),b=asVector(values[1]);
        if(op.equals("rotate_vector_axis_angle")) {
            float[] result=rotate(axisAngle(b,b[3],inputs.originalMath),a);result[3]=0;return result;
        }
        if(op.equals("spline8_chain"))return b[0]>=constants[8][0]?spline8(b,constants):a;
        if(op.equals("merge13"))return new float[]{a[0],b[0],b[1],b[2]};
        if(op.equals("merge22"))return new float[]{a[0],a[1],b[0],b[1]};
        // Scalar replicated to four lanes. Match nativePairSum in the GPU translator.
        if(op.equals("dot"))return splat((a[0]*b[0]+a[2]*b[2])+(a[1]*b[1]+a[3]*b[3]));
        if(op.equals("merge31"))return new float[]{a[0],a[1],a[2],b[0]};
        float[] out=new float[4],c=values.length>2?asVector(values[2]):null;
        for(int i=0;i<4;i++)out[i]=switch(op) {
            case "add" -> b[i]+a[i]; case "subtract" -> a[i]-b[i]; case "multiply" -> b[i]*a[i];
            case "divide" -> guardedDivide(a[i],b[i]); case "min" -> min(a[i],b[i]); case "max" -> max(a[i],b[i]);
            case "cubic" -> (b[0]*a[i]+b[1])*(a[i]*a[i])+(b[2]*a[i]+b[3]);
            case "lerp" -> a[i]+(b[i]-a[i])*c[i]; case "mad" -> a[i]*b[i]+c[i];
            default -> throw new IllegalArgumentException("Unclosed particle CPU binary: "+op);
        };return out;
    }

    private static Object applyUnary(String op,float[] a,float[][] constants,int[] lanes,Inputs inputs){
        //Locked current handlers C2BA93 and C2C090. Constants are vec4 rows;
        //length4 includes W and retains the handler's pairwise sum order.
        if(op.equals("normalize_xyz")||op.equals("length4")) {
            float sum=op.equals("length4")?(a[0]*a[0]+a[2]*a[2])+(a[1]*a[1]+a[3]*a[3]):(a[0]*a[0]+a[1]*a[1])+a[2]*a[2];
            float estimate=inputs.originalMath.reciprocalSqrtEstimate(sum);
            float correction=(estimate*estimate)*(0.5f*sum),inverse=(0.5f-correction)*estimate+estimate;
            if(Float.isNaN(inverse))inverse=estimate;
            if(inverse==Float.POSITIVE_INFINITY)return new float[4];
            if(op.equals("length4"))return splat(inverse*sum);
            float[] out=new float[4];
            for(int i=0;i<4;i++)out[i]=inverse*a[i];return out;
        }
        if(op.equals("spline4"))return spline4(a,constants,0,4);
        if(op.equals("spline8"))return spline8(a,constants);
        if(op.equals("gradient4"))return gradient4(a,constants);
        if(op.equals("gradient8"))return NativeSolarTfxGradient.originalE038b0(a,constants);
        if(op.equals("indexed_random"))return NativeSolarTfxOperations.indexedRandom(a);
        if(op.equals("jitter") || op.equals("wander"))return noise(op,a[0],inputs.originalMath);
        float[] out=new float[4];
        if(op.equals("cos_rotations") || op.equals("sincos_rotations")) {
            for(int i=0;i<4;i++) {
                float value=op.equals("cos_rotations")?a[i]+0.25f:a[i/2]+((i&1)==0?0.0f:0.25f);
                float w=wave(reduce(value,inputs.originalMath));out[i]=(max(0.0f-w,w)*bits(0x3e666666)+bits(0x3f466666))*w;
            }return out;
        }
        float[][] c=op.equals("lerp_const")?constants:null;
        for(int i=0;i<4;i++)out[i]=switch(op) {
            case "swizzle" -> a[lanes[i]];
            case "saturate" -> min(max(a[i],0.0f),1.0f); case "negate" -> 0.0f-a[i];
            case "fraction" -> a[i]-floor(a[i]); case "splat_x" -> a[0];
            case "lerp_const" -> c[0][i]+(c[1][i]-c[0][i])*a[i];
            default -> throw new IllegalArgumentException("Unclosed particle CPU unary: "+op);
        };return out;
    }

    private static final int[] JITTER_F={0x409570a4,0x403f5c29,0x3f8a3d71,0x3faccccd};
    private static final int[] WANDER_F={0x40828f5c,0x3f828f5c,0x3f0f044b,0x3e9ed77f};
    private static final int[] JITTER_O={0x3f051eb8,0x3ebd70a4,0x3e23d70a,0x3f4a3d71};
    private static final int[] WANDER_O={0x3f6b851f,0x3ea8f5c3,0x3e851eb8,0x3f0a3d71};
    private static final int[] WANDER_FB={0x3fea3d71,0x4045c28f,0x3ec7ae14,0x3f5eb852};
    private static final int[] WANDER_OB={0x3df5c28f,0x3ebd70a4,0x3e23d70a,0x3f4a3d71};
    private static final int[] WANDER_WEIGHT={0x3ca3d70a,0x3ca3d70a,0x3e8f5c29,0x3e8f5c29};
    private static float[] noise(String op,float x,NativeSolarFloatMath math) {
        boolean jitter=op.equals("jitter");
        int[] fa=jitter?JITTER_F:WANDER_F,oa=jitter?JITTER_O:WANDER_O;
        float[] product=new float[4];
        for(int i=0;i<4;i++) {
            float a=x*bits(fa[i]);a+=bits(oa[i]);a=reduce(a,math);
            if(jitter)product[i]=(max(0.0f-a,a)*-16.0f+8.0f)*(0.25f*a);
            else {float b=x*bits(WANDER_FB[i]);b+=bits(WANDER_OB[i]);product[i]=(wave(reduce(b,math))*bits(WANDER_WEIGHT[i]))*wave(a);}
        }
        float f0=product[2]+product[0],f1=product[3]+product[1],f2=product[0]+product[2],f3=product[1]+product[3];
        float[] result=product;
        result[0]=f3+f0;result[1]=f0+f1;result[2]=f1+f2;result[3]=f2+f3;
        for(int i=0;i<4;i++) {result[i]+=0.5f;if(jitter)result[i]=(-2.0f*result[i]+3.0f)*(result[i]*result[i]);}
        return result;
    }
    private static float[] spline8(float[] x,float[][] c) {return x[0]>=c[9][0]?spline4(x,c,4,9):spline4(x,c,0,8);}
    private static float[] spline4(float[] x,float[][] c,int coefficient,int thresholds) {
        int selected=0;
        for(int i=0;i<4;i++) {
            boolean first=x[i]>=c[thresholds][i],second=i<3 && x[i+1]>=c[thresholds][i+1];
            float high=c[coefficient][i]*x[i]+c[coefficient+1][i];high*=x[i]*x[i];
            float low=c[coefficient+2][i]*x[i]+c[coefficient+3][i];high+=low;
            if(first!=second)selected^=Float.floatToRawIntBits(high);
        }return splat(Float.intBitsToFloat(selected));
    }
    private static float[] gradient4(float[] x,float[][] c) {
        float[] weights=new float[4];
        for(int i=0;i<4;i++) {
            float span=(i<3?c[5][i+1]:1.0f)-c[5][i],offset=x[i]-c[5][i];
            float weight=bits(0x38d1b717)<max(0.0f-span,span)?offset/span:(0.0f<=offset?1.0f:0.0f);
            weights[i]=min(max(weight,0.0f),1.0f);
        }
        float[] out=new float[4];
        for(int i=0;i<4;i++){
            var row=c[i+1];
            float a=weights[0]*row[0],b=weights[1]*row[1],d=weights[2]*row[2],e=weights[3]*row[3];
            out[i]=c[0][i]+switch(i){
                case 0 -> (b+e)+(d+a);
                case 1 -> (d+a)+(e+b);
                case 2 -> (e+b)+(a+d);
                default -> (a+d)+(b+e);
            };
        }
        return out;
    }
    private static float[] axisAngle(float[] axis,float turns,NativeSolarFloatMath math) {
        // CRT398D0 copies immutable21DE3F0 to302FA10, four original2*pi lanes.
        // C2C5D2 and163C4A0 both call sine before axis refinement, then cosine.
        float angle=turns*bits(0x40c90fdb);angle*=0.5f;float sine=math.sine(angle);
        float sum=(axis[1]*axis[1]+axis[0]*axis[0])+axis[2]*axis[2],inverse=refinedInverse(sum,math);
        float[] out=new float[4];for(int i=0;i<3;i++)out[i]=(inverse==Float.POSITIVE_INFINITY?0.0f:inverse*axis[i])*sine;
        out[3]=math.cosine(angle);return out;
    }
    private static float refinedInverse(float sum,NativeSolarFloatMath math) {
        float estimate=math.reciprocalSqrtEstimate(sum),product=estimate*estimate;product*=0.5f*sum;
        float refined=(0.5f-product)*estimate+estimate;return Float.isNaN(refined)?estimate:refined;
    }
    private static float[] rotate(float[] q,float[] v) {
        float dot=(q[1]*v[1]+q[0]*v[0])+q[2]*v[2],common=q[3]*q[3]-0.5f;
        float[] out={q[1]*v[2]-q[2]*v[1],q[2]*v[0]-q[0]*v[2],q[0]*v[1]-q[1]*v[0],0};
        for(int i=0;i<3;i++){float value=dot*q[i]+common*v[i];value+=q[3]*out[i];out[i]=value+value;}return out;
    }
    private static float[] hamilton(float[] a,float[] b) {
        // C2DCBD..C2DD3E, C2DD41..C2DDBB and C2DEF3..C2DF22
        // use the same lane shuffle, W-sign XOR and add/sub sequence as142E925.
        return NativeSolarSpawnTransform.composeUnnormalized(a,b);
    }
    private static float guardedDivide(float a,float b) {
        if(bits(0x1fec1e4a)<max(0.0f-b,b))return a/b;
        float selected=a<0.0f?-1.0f:a;if(0.0f<a)selected=1.0f;return selected*Float.POSITIVE_INFINITY;
    }
    private static float floor(float x) {
        if((Float.floatToRawIntBits(x)&0x7fffffff)>=0x4b000000)return x;
        float truncated=(float)(int)x;return truncated-(x<truncated?1.0f:0.0f);
    }
    private static float reduce(float x,NativeSolarFloatMath math) {
        return x-((Float.floatToRawIntBits(x)&0x7fffffff)<0x4b000000?math.roundIntegerToFloat(x):x);
    }
    private static float wave(float x) {return (max(0.0f-x,x)*-16.0f+8.0f)*x;}
    private static float min(float a,float b) {return a<b?a:b;}
    private static float max(float a,float b) {return a>b?a:b;}
    private static float bits(int bits) {return Float.intBitsToFloat(bits);}
    static int originalReadMask(int field){int shuffle=READ_SHUFFLE[field],mask=0;for(int i=0;i<4;i++)mask|=1<<((shuffle>>>(6-2*i))&3);return mask;}
    static int originalWriteMask(int field){int mask=0;for(int lane:WRITE_LANES[field])mask|=1<<lane;return mask;}

    private static int address(int bank,int row) {
        if(bank<0 || bank>=7 || row<0 || row>=256)throw new IllegalArgumentException("Original u8 bank address outside ABI");return bank*256+row;
    }
    private static float[] splat(float a) {return new float[]{a,a,a,a};}
    private static float[] vector(float[] a) {if(a==null || a.length!=4)throw new IllegalArgumentException("Original float4 required");return a.clone();}
    private static float[] jsonVector(JsonArray a) {if(a==null || a.size()!=4)throw new IllegalArgumentException("Original float4 required");return new float[]{a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat(),a.get(3).getAsFloat()};}
    private static float[][] constants(JsonObject node) {JsonArray rows=node.getAsJsonArray("constants");float[][] c=new float[rows.size()][];for(int i=0;i<c.length;i++)c[i]=jsonVector(rows.get(i).getAsJsonArray());return c;}
    private static float[] asVector(Object value) {if(!(value instanceof float[] a)||a.length!=4)throw new IllegalArgumentException("Original vector expression required");return a;}
    private static Transform asTransform(Object value) {if(!(value instanceof Transform t))throw new IllegalArgumentException("Original transform expression required");return t;}
}
