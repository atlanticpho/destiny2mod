package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Map;

/** Original7742E0 ordering over1911CE0's B0 records, unregistered.
 * The draw-side prepare shader belongs to a later212A80/76ED90 path; this
 * class never substitutes a third update call for that original prepare path.
 */
final class NativeSolarParticleGpuOrder {
    static final boolean RUNTIME_ADMITTED=false;
    record Record(int ordinal,int definitionAuxiliary4,int definitionBirth8,int definitionUpdateC,
                  int originalEmitterHandle74,int originalCount8C,int originalKindA0,int originalOwnerFlags2A4,
                  int firstOffset,int outputOffset,int previousCount,int group,int[] header) {
        boolean deferred() { return (originalOwnerFlags2A4&(1<<11))!=0; }
        boolean auxiliary() { return (originalOwnerFlags2A4&(1<<21))!=0; }
    }
    /** nativeMode-1 is the distinct scope98 auxiliary pass. Modes0/1/2 use
     *770E80:0 selects source6920+8;1 and2 select source6920+C with different
     * original input/output/base arguments. */
    sealed interface Command permits DispatchRecord,UnbindBufferViews {}
    record DispatchRecord(Record originalRecord,int nativeMode,int originalMaterialHandle) implements Command {}
    record UnbindBufferViews(int sourceBufferGetter) implements Command {}

    /** Resolved views returned by the named current native buffer getters.
     * The native optional-owner buffer is the actual owner2B0+A0 pointer.
     */
    record OriginalBuffers(NativeSolarOwnedMaterialBindings.SourceResourceView getter392480,
                           NativeSolarOwnedMaterialBindings.SourceResourceView getter393050,
                           NativeSolarOwnedMaterialBindings.SourceResourceView getter3926A0,
                           NativeSolarOwnedMaterialBindings.SourceResourceView getter392C50,
                           NativeSolarOwnedMaterialBindings.SourceResourceView arena1,
                           NativeSolarOwnedMaterialBindings.SourceResourceView arena2,
                           NativeSolarOwnedMaterialBindings.SourceResourceView arena3,
                           NativeSolarOwnedMaterialBindings.SourceResourceView ownerOptionalBuffer,
                           Integer ownerOptionalBaseScalar) {}
    record ActualFrameInputs(OriginalBuffers buffers,int originalRenderStride14C,
                             Map<String,float[]> scalarProviders,Map<String,float[]> frameConstantBuffers,
                             Map<String,Object> resourceProviders,NativeSolarSourceTfx.OriginalMath originalMath) {}
    sealed interface BoundCommand permits BoundDispatch,BoundUnbind {}
    record BoundDispatch(DispatchRecord original,NativeSolarOwnedParticleRuntime.Dispatch dispatch) implements BoundCommand {}
    record BoundUnbind(UnbindBufferViews original) implements BoundCommand {}

    private NativeSolarParticleGpuOrder() {}

    static final BoundUnbind RELEASE_393050=new BoundUnbind(new UnbindBufferViews(0x393050));
    static final BoundUnbind RELEASE_3926A0=new BoundUnbind(new UnbindBufferViews(0x3926A0));
    static final BoundUnbind RELEASE_392480=new BoundUnbind(new UnbindBufferViews(0x392480));
    static final BoundUnbind RELEASE_392C50=new BoundUnbind(new UnbindBufferViews(0x392C50));

    /**770E80@7711DD..771333 maps the exact B0 fields and source getters into
     *775E10. Scope26/27/8 providers come from the same actual record frame.
     */
    static NativeSolarOwnedParticleRuntime.Scope80 originalScope(DispatchRecord command,OriginalBuffers buffers,
                                                                int originalRenderStride14C) {
        if(command==null || buffers==null || originalRenderStride14C<0 || originalRenderStride14C>255)
            throw new IllegalArgumentException("Original GPU record, views and stride required");
        if(command.nativeMode()<0 || command.nativeMode()>2)
            throw new IllegalArgumentException("Auxiliary scope98 is a separate original path");
        Record record=command.originalRecord();
        int first=Math.max(0,record.firstOffset()),second=record.outputOffset(),extra=record.previousCount();
        boolean mode0=command.nativeMode()==0,mode1=command.nativeMode()==1;
        NativeSolarOwnedMaterialBindings.SourceResourceView input=mode1?buffers.getter393050():buffers.getter392480();
        NativeSolarOwnedMaterialBindings.SourceResourceView secondInput=mode0 && (record.originalOwnerFlags2A4()&(1<<11))!=0
                ?buffers.getter392C50():null;
        NativeSolarOwnedMaterialBindings.SourceResourceView secondOutput=!mode0 && (record.originalOwnerFlags2A4()&(1<<10))!=0
                ?buffers.getter392C50():null;
        return new NativeSolarOwnedParticleRuntime.Scope80(input,secondInput,buffers.arena1(),buffers.arena2(),buffers.arena3(),
            mode0?buffers.ownerOptionalBuffer():null,mode0?buffers.ownerOptionalBaseScalar():null,
            mode0?buffers.getter393050():buffers.getter3926A0(),secondOutput,
            record.originalCount8C(),mode1?0:extra,(mode1?second:first)>>>4,originalRenderStride14C,
            second>>>4,originalRenderStride14C,record.header());
    }

    // Append to the final queue in source order, including each SRV/UAV boundary.
    static void assemble(List<BoundCommand> out,List<Record> records,
                         Map<Integer,NativeSolarOwnedParticleRuntime.StageSource> materials,
                         Map<Integer,ActualFrameInputs> recordInputs) {
        for(Record row:records)if(row.originalKindA0()==0 && row.auxiliary()) {
            if(row.definitionAuxiliary4()==-1)throw new IllegalArgumentException("Native auxiliary flag requires the actual auxiliary shader");
            bind(out,new DispatchRecord(row,-1,row.definitionAuxiliary4()),materials,recordInputs);
        }
        out.add(RELEASE_3926A0);
        dispatch(out,records,materials,recordInputs,0,false,false);
        out.add(RELEASE_392480);out.add(RELEASE_393050);out.add(RELEASE_392C50);
        dispatch(out,records,materials,recordInputs,1,false,false);
        out.add(RELEASE_393050);out.add(RELEASE_3926A0);out.add(RELEASE_392C50);
        dispatch(out,records,materials,recordInputs,2,true,false);
        out.add(RELEASE_3926A0);out.add(RELEASE_392C50);
        dispatch(out,records,materials,recordInputs,0,false,true);
        out.add(RELEASE_392480);out.add(RELEASE_393050);out.add(RELEASE_392C50);
        dispatch(out,records,materials,recordInputs,1,false,true);
        out.add(RELEASE_393050);out.add(RELEASE_3926A0);out.add(RELEASE_392C50);
    }

    private static void dispatch(List<BoundCommand> out,List<Record> records,
                                 Map<Integer,NativeSolarOwnedParticleRuntime.StageSource> materials,
                                 Map<Integer,ActualFrameInputs> recordInputs,int mode,boolean kind1,boolean deferred) {
        for(Record row:records)if(kind1?row.originalKindA0()==1:row.originalKindA0()==0 && row.deferred()==deferred) {
            int shader=mode==0?row.definitionBirth8():row.definitionUpdateC();
            if(shader==-1)throw new IllegalArgumentException("Actual GPU record requires an absent source shader");
            bind(out,new DispatchRecord(row,mode,shader),materials,recordInputs);
        }
    }

    static void bind(List<BoundCommand> result,DispatchRecord dispatch,
                     Map<Integer,NativeSolarOwnedParticleRuntime.StageSource> materials,
                     Map<Integer,ActualFrameInputs> recordInputs) {
        ActualFrameInputs inputs=recordInputs.get(dispatch.originalRecord().ordinal());
        NativeSolarOwnedParticleRuntime.StageSource material=materials.get(dispatch.originalMaterialHandle());
        if(inputs==null || material==null)throw new IllegalArgumentException("Original record frame or material unresolved");
        var scope=originalScope(dispatch,inputs.buffers(),inputs.originalRenderStride14C());
        result.add(new BoundDispatch(dispatch,NativeSolarOwnedParticleRuntime.sourceDispatch(material,scope,
            inputs.scalarProviders(),inputs.frameConstantBuffers(),inputs.resourceProviders(),inputs.originalMath())));
    }
}
