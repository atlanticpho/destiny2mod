package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Original type15 prepare path38A000/77BA80/212890/212A80/76ED90.
 * Source construction only: no event registration or GL/device invocation.
 */
final class NativeSolarParticlePrepare {
    static final boolean RUNTIME_ADMITTED=false;
    static final boolean WHOLE_SKILL_TEST_ALLOWED=false;
    static final int ORIGINAL_OUTPUT_CAPACITY=0x1800000;

    /** Source6920+14 is copied to type15 definition+0 then resource body+0.
     * Source6920+18 follows through+4. These are distinct from B0+6C/+70.
     */
    record OriginalMaterialIdentity(int prepare14,int raster18) {
        static OriginalMaterialIdentity from6920(ByteBuffer source) {
            if(source==null || source.remaining()<0x1C)
                throw new IllegalArgumentException("Complete original6920 header required");
            ByteBuffer data=source.slice().order(ByteOrder.LITTLE_ENDIAN);
            return new OriginalMaterialIdentity(data.getInt(0x14),data.getInt(0x18));
        }
    }

    /** A raw32-byte record from the descriptor+18 list;76ED90 consumes+8/+C.
     * Full source bytes are retained for the later raster path.
     */
    record OriginalBatch(byte[] source32,int count8,int sourceBaseByteC) {
        OriginalBatch {
            if(source32==null || source32.length!=32)
                throw new IllegalArgumentException("Original32-byte batch required");
            source32=source32.clone();
            ByteBuffer raw=ByteBuffer.wrap(source32).order(ByteOrder.LITTLE_ENDIAN);
            if(raw.getInt(8)!=count8 || raw.getInt(12)!=sourceBaseByteC)
                throw new IllegalArgumentException("Original batch field mismatch");
        }
        @Override public byte[] source32() { return source32.clone(); }
    }

    record OriginalDrawInputs(boolean descriptorPresent,boolean flagsPointerPresent,int sourceFlags,
                              boolean sourceDeviceSupportsCompute,int renderStride44,int firstCount45,int batchCount46,
                              List<OriginalBatch> batches,int originalCursor,
                              NativeSolarOwnedMaterialBindings.SourceResourceView sourceInput0,
                              NativeSolarOwnedMaterialBindings.SourceResourceView arena1,
                              NativeSolarOwnedMaterialBindings.SourceResourceView arena2,
                              NativeSolarOwnedMaterialBindings.SourceResourceView arena3,
                              NativeSolarOwnedMaterialBindings.SourceResourceView originalOutput7) {
        OriginalDrawInputs {
            if(renderStride44<0 || renderStride44>255 || firstCount45<0 || firstCount45>255
                    || batchCount46<0 || batchCount46>255 || batches==null)
                throw new IllegalArgumentException("Original unsigned-byte draw descriptor required");
            batches=List.copyOf(batches);
        }
    }
    record PreparedBatch(int originalBatchIndex,int sourceOutputByteOffset,int originalNextCursor,
                         NativeSolarOwnedParticleRuntime.Dispatch originalDispatch) {}
    record Result(int originalCursor,List<PreparedBatch> batches,boolean originalCapacityFailure) {
        Result { batches=List.copyOf(batches); }
    }

    private NativeSolarParticlePrepare() {}

    /** The caller supplies actual390180 scopes26/27/8 and frame CBs; no
     * transform, seed, resource or per-frame value is inferred from MC time.
     * Native32-bit overflow and unsigned capacity comparison are retained.
     */
    static Result assemble(OriginalMaterialIdentity identity,
                           NativeSolarOwnedParticleRuntime.StageSource actualPrepareStage,
                           OriginalDrawInputs original,
                           List<Map<String,float[]>> actualBatchScalars,
                           List<Map<String,float[]>> actualBatchFrameBuffers,
                           List<Map<String,Object>> actualBatchResources,
                           NativeSolarSourceTfx.OriginalMath originalMath) {
        if(identity==null || original==null || actualBatchScalars==null
                || actualBatchFrameBuffers==null || actualBatchResources==null)
            throw new IllegalArgumentException("Complete original prepare source required");
        int cursor=original.originalCursor();
        //76EDBD..76EDE8: absent descriptor, flags or material retain cursor.
        if(!original.descriptorPresent() || !original.flagsPointerPresent()
                || (original.sourceFlags()&2)==0 || identity.prepare14()==-1)
            return new Result(cursor,List.of(),false);
        if(actualPrepareStage==null || !actualPrepareStage.material().equals(String.format("%08X",identity.prepare14())))
            throw new IllegalArgumentException("Resolved source6920+14 prepare material differs");
        int first=(original.sourceFlags()&1)!=0 ? original.firstCount45()>>>1 : 0;
        int end=Math.addExact(first,original.batchCount46());
        if(end>original.batches().size() || end>actualBatchScalars.size()
                || end>actualBatchFrameBuffers.size() || end>actualBatchResources.size())
            throw new IllegalArgumentException("Original ordered batch inputs incomplete");
        List<PreparedBatch> prepared=new ArrayList<>();
        for(int index=first;index<end;index++) {
            OriginalBatch batch=original.batches().get(index);
            if(batch.count8()==0 || !original.sourceDeviceSupportsCompute())continue;
            //76F024..76F046: source uint32 multiply/shift/add, then JA.
            int next=cursor+((original.renderStride44()*batch.count8())<<4);
            if(Integer.compareUnsigned(next,ORIGINAL_OUTPUT_CAPACITY)>0)
                return new Result(-1,prepared,true);
            NativeSolarOwnedParticleRuntime.Scope80 scope=new NativeSolarOwnedParticleRuntime.Scope80(
                original.sourceInput0(),null,original.arena1(),original.arena2(),original.arena3(),null,null,
                original.originalOutput7(),null,batch.count8(),0,batch.sourceBaseByteC()>>>4,0,
                cursor>>>4,original.renderStride44(),null);
            var dispatch=NativeSolarOwnedParticleRuntime.sourceDispatch(actualPrepareStage,scope,
                actualBatchScalars.get(index),actualBatchFrameBuffers.get(index),actualBatchResources.get(index),originalMath);
            prepared.add(new PreparedBatch(index,cursor,next,dispatch));
            cursor=next;
        }
        return new Result(cursor,prepared,false);
    }
}
