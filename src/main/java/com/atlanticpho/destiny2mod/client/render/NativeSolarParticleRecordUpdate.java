package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/** The owned76F220 per-record update, before18F81B0 expands geometry and runs
 * stage5. This source operation does not choose MC allocation, emit particles,
 * or retire a record merely because its normalized age reaches one. */
final class NativeSolarParticleRecordUpdate {
    record Source(int forceSpace152,int forceSpace153,int geometry154,int flags44,float fallbackDuration128) {
        static Source of(byte[] originalCpu) {
            if(originalCpu==null||originalCpu.length<0x155)throw new IllegalArgumentException("Complete original6910 CPU source required");
            var source=ByteBuffer.wrap(originalCpu).order(ByteOrder.LITTLE_ENDIAN);
            return new Source(Byte.toUnsignedInt(source.get(0x152)),Byte.toUnsignedInt(source.get(0x153)),
                    Byte.toUnsignedInt(source.get(0x154)),source.getInt(0x44),source.getFloat(0x128));
        }
        Source {
            if(forceSpace152>1||forceSpace153>1||geometry154<0||geometry154>6)
                throw new IllegalArgumentException("New owned particle update branch requires its source consumer");
        }
        //1912760 immutable22ABEB4: [0,0,1,1,1,0,0].
        boolean sourceTailGeometry(){return geometry154==2||geometry154==3||geometry154==4;}
    }
    /** References are the actual CPU+41 and CPU+40 source-transform bindings.
     * sceneMotionScale9C is explicit host gravity strength in source units;
     * sourceRecordIndex/count preserve the original expanded-record indexing. */
    record Context(float deltaSeconds,NativeSolarWork33.Pose referencePose,
                   NativeSolarWork33.Pose tailAttachmentPose,NativeSolarParticleAttributes.View view,float sceneMotionScale9C,
                   boolean effectActive2A8,int sourceRecordIndex,int sourceRecordCount,
                   boolean skipCpuRuntimeBit19) {
        Context {
            if(!Float.isFinite(deltaSeconds)||deltaSeconds<0||sourceRecordIndex<0
                    ||sourceRecordCount<=sourceRecordIndex)
                throw new IllegalArgumentException("Actual source frame and record index required");
            Objects.requireNonNull(referencePose);Objects.requireNonNull(view);
        }
    }
    record Snapshot(float normalizedAge,boolean stage4Ran,float[] position6,float[] velocity7) {
        Snapshot {position6=position6==null?null:position6.clone();velocity7=velocity7==null?null:velocity7.clone();}
        @Override public float[] position6(){return position6==null?null:position6.clone();}
        @Override public float[] velocity7(){return velocity7==null?null:velocity7.clone();}
    }
    private NativeSolarParticleRecordUpdate() {}

    /**385B70 then3867B0/387830, before this frame's births and76F220 update.
     * One list entry owns the original bank0/bank1 record group. The caller
     * retains that group's geometry expansion; filtering never swaps records.
     * Ribbon neighbours are tested from the old ages, so retaining one dead
     * endpoint cannot cause a chain of other dead endpoints to survive. */
    static <T> List<T> compactBeforeBirth(List<T> records,Function<T,NativeSolarParticleCpu.State> stateOf,
                                        Source source) {
        Objects.requireNonNull(records);Objects.requireNonNull(stateOf);Objects.requireNonNull(source);
        var copy=new ArrayList<>(records);
        compactOwned(copy,stateOf,source,1);
        return List.copyOf(copy);
    }

    /** Stable compaction for an emitter's private mutable record bank. Each
     * endpoint group contributes only its head, just as before expansion.
     * Read ribbon ages before writing any repaired age (no propagation). */
    static <T> void compactOwned(List<T> records,Function<T,NativeSolarParticleCpu.State> stateOf,
                                 Source source,int stride) {
        if(stride<1)throw new IllegalArgumentException("Invalid particle group stride");
        int size=records.size();
        if(size==0)return;
        if(source.sourceTailGeometry()){
            boolean[] alive=new boolean[1+(size-1)/stride];
            for(int i=0;i<alive.length;i++)alive[i]=1.0f>scalar(stateOf.apply(records.get(i*stride)),42);
            for(int i=0;i<alive.length;i++)if(!alive[i]&&(i>0&&alive[i-1]||i+1<alive.length&&alive[i+1]))
                stateOf.apply(records.get(i*stride)).originalDescriptorScalar(42,Float.intBitsToFloat(0x3F7FFFFF));
        }
        int write=0;
        for(int read=0;read<size;read+=stride){
            T record=records.get(read);
            if(1.0f>scalar(stateOf.apply(record),42)){
                if(write!=read)records.set(write,record);
                write++;
            }
        }
        if(write<size)records.subList(write,size).clear();
    }

    static Snapshot update(NativeSolarParticleCpu.State state,Source source,Context context,
                           NativeSolarParticleCpu.Inputs inputs,NativeSolarOriginalMath math) {
        return update(state,source,context,inputs,math,true,null,null);
    }
    static void advance(NativeSolarParticleCpu.State state,Source source,Context context,
                        NativeSolarParticleCpu.Inputs inputs,NativeSolarOriginalMath math) {
        update(state,source,context,inputs,math,false,null,null);
    }
    static void advance(NativeSolarParticleCpu.State state,Source source,Context context,
                        NativeSolarParticleCpu.Inputs inputs,NativeSolarOriginalMath math,
                        float[] previousPosition,NativeSolarParticleCpu.State following) {
        update(state,source,context,inputs,math,false,previousPosition,following);
    }
    /** GPU records retain source age/retirement and tail-freeze semantics, but
     * do not consume CPU nodes, emitter banks, camera or transform bindings. */
    static float ageStep(float delta,float lifetime){
        return Float.intBitsToFloat(0x38D1B717)>lifetime?1.0f:delta/lifetime;
    }
    static float advanceBy(NativeSolarParticleCpu.State state,float increment){
        float age=increment+scalar(state,42);
        if(age-1.0f>=0.0f)age=1.0f;
        state.originalDescriptorScalar(42,age);
        return age;
    }
    private static float advanceAge(NativeSolarParticleCpu.State state,Source source,float delta,
                                    boolean effectActive,int recordIndex,int recordCount,boolean gpu) {
        boolean freeze=source.sourceTailGeometry()&&recordIndex+1==recordCount&&effectActive;
        float lifetime=gpu?source.fallbackDuration128():scalar(state,5);
        //76F7CE..809 /7701FF..239: threshold branch, then an upper-only clamp.
        return advanceBy(state,freeze?0.0f:ageStep(delta,lifetime));
    }
    private static Snapshot update(NativeSolarParticleCpu.State state,Source source,Context context,
                           NativeSolarParticleCpu.Inputs inputs,NativeSolarOriginalMath math,boolean capture,
                           float[] previousPosition,NativeSolarParticleCpu.State following) {
        Objects.requireNonNull(state);Objects.requireNonNull(source);Objects.requireNonNull(context);
        Objects.requireNonNull(inputs);Objects.requireNonNull(math);
        boolean tail=source.sourceTailGeometry()&&context.sourceRecordIndex()+1==context.sourceRecordCount();
        float delta=context.deltaSeconds();
        float age=advanceAge(state,source,delta,context.effectActive2A8(),
                context.sourceRecordIndex(),context.sourceRecordCount(),context.skipCpuRuntimeBit19());
        if(context.skipCpuRuntimeBit19())return capture?new Snapshot(age,false,null,null):null;
        state.originalDescriptorScalar(0,age); //76F828 before stage4.
        NativeSolarParticleCpu.stage(state,4,inputs);

        float[] position=state.originalUncheckedDescriptor(6,3),velocity=state.originalUncheckedDescriptor(7,3);
        var reference=context.referencePose();
        float[] inverse={reference.qx,reference.qy,reference.qz,0.0f-reference.qw};
        float[] force18=state.originalUncheckedDescriptor(18,3),force20=state.originalUncheckedDescriptor(20,3);
        if(source.forceSpace152()==0)force18=rotate(inverse,force18);
        if(source.forceSpace153()==0)force20=rotate(inverse,force20);
        // 76FA8F..76FB76. The window moves over pre-integration positions.
        // The first sample seeds it, the last never receives a correction.
        if(state.originalDescriptorPresent(55)&&context.sourceRecordIndex()+1<context.sourceRecordCount()){
            float rate=scalar(state,55)*20f;
            if(rate>0.01){
                float weight=Math.min(.5f,rate*delta);
                for(int lane=0;lane<3;lane++){
                    float before=position[lane];
                    if(context.sourceRecordIndex()>0){
                        float midpoint=(following.descriptorLane(6,lane)+previousPosition[lane])*.5f;
                        float correction=(midpoint-before)*weight;
                        position[lane]+=correction;
                        velocity[lane]+=correction;
                    }
                    previousPosition[lane]=before;
                }
            }
        }
        if(state.originalDescriptorPresent(31)) {
            float[] gravity=rotate(inverse,new float[]{0.0f,0.0f,-1.0f});
            float gain=scalar(state,31)*context.sceneMotionScale9C();gain*=delta;
            for(int i=0;i<3;i++)velocity[i]+=gain*gravity[i];
        }
        float gain18=scalar(state,19)*delta,gain20=scalar(state,21)*delta;
        float retention=1.0f-clampOriginal(scalar(state,22)*delta);
        for(int i=0;i<3;i++) {
            float integrated=gain18*force18[i]+velocity[i];integrated+=gain20*force20[i];
            velocity[i]=retention*integrated;
            position[i]+=velocity[i]*delta;
        }
        if(tail&&context.effectActive2A8()&&(source.flags44()&(1<<11))==0) {
            //76FD6E..FDB2 clears source offsets, reruns stage3 for the live
            //attachment, and only replaces position; integrated velocity survives.
            var attachment=Objects.requireNonNull(context.tailAttachmentPose(),"Live source-tail attachment required");
            state.originalDescriptorComponents(8,new float[3],3);
            state.originalDescriptorComponents(9,new float[3],3);
            NativeSolarParticleCpu.stage(state,3,inputs);
            position=state.originalUncheckedDescriptor(6,3);
            NativeSolarParticleBirthTransformMath.transform(context.referencePose(),attachment,position,null,0,0,0,0);
        }
        state.originalDescriptorComponents(6,position,3);
        state.originalDescriptorComponents(7,velocity,3);
        context.view().writeDistances(state,reference,position,math);
        float angular=delta*scalar(state,25)+scalar(state,23);
        angular=(1.0f-clampOriginal(scalar(state,26)*delta))*angular;
        state.originalDescriptorScalar(23,angular);
        float angleIncrement=angular*delta;angleIncrement+=angleIncrement;angleIncrement*=Float.intBitsToFloat(0x40490FDB);
        state.originalDescriptorScalar(27,angleIncrement+scalar(state,27));
        return capture?new Snapshot(age,true,position,velocity):null;
    }

    /**7702BB..579, after the geometry/stage5 loop; optional elapsed-seconds
     * export is source lifetime times the actual stage4 age field. */
    static void finishOriginalRenderRecord(NativeSolarParticleCpu.State state,boolean skipCpuRuntimeBit19) {
        if(!skipCpuRuntimeBit19&&state.originalDescriptorPresent(30))
            state.originalDescriptorScalar(30,scalar(state,5)*scalar(state,0));
    }
    private static float scalar(NativeSolarParticleCpu.State state,int descriptor){return state.originalUncheckedScalar(descriptor);}
    private static float clampOriginal(float value) {
        if(!(value-0.0f>=0.0f))value=0.0f;
        if(value-1.0f>=0.0f)value=1.0f;return value;
    }
    /** The exact source quaternion-vector multiply grouping, without FMA. */
    private static float[] rotate(float[] q,float[] v) {
        float dot=q[1]*v[1]+q[0]*v[0];dot+=q[2]*v[2];
        float scale=q[3]*q[3]-0.5f;float[] result=new float[3];
        for(int i=0;i<3;i++) {
            int j=(i+1)%3,k=(i+2)%3;
            float cross=v[k]*q[j]-v[j]*q[k];cross*=q[3];
            float value=dot*q[i]+scale*v[i];value+=cross;result[i]=value+value;
        }return result;
    }
}
