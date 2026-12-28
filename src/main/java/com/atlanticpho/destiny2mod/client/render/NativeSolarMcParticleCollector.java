package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** One complete MC particle frame: original Work4 -> CPU records -> owned
 * category22 field -> original birth/update CS -> original prepare CS ->
 * original geometry/materials/MRT. MC owns storage and cast identities only.
 */
@NativeRenderLayout.Root
final class NativeSolarMcParticleCollector implements AutoCloseable {
    interface Source {
        NativeSolarGrenadeOwner.Identity identity();
        NativeSkillParticleBatch particles();
        void refreshParticlePlacements();
        default float frameDeltaSeconds(float sharedDeltaSeconds){return sharedDeltaSeconds;}
        default double frameSeconds(double sharedSeconds){return sharedSeconds;}
    }
    interface SequenceSource extends Source {
        int sequence();
    }
    record View(Source cast,NativeSolarMcSharedBindings.Frame shared,
                float[] originOffsetToCommon) {
        View {Objects.requireNonNull(cast);Objects.requireNonNull(shared);
            if(originOffsetToCommon.length!=3)throw new IllegalArgumentException("Actual cast-to-common translation required");}
        float scaleToCommon(){return ((Number)shared.resources().getOrDefault("mc:source_to_common_scale",1f)).floatValue();}
    }
    // One unsigned comparator per runtime. Equal keys keep publication order.
    private static final java.util.Comparator<Raster> BACK_TO_FRONT =
            (a,b)->a.sourcePass()!=7 ? (b.sourcePass()!=7?0:1)
                    : b.sourcePass()!=7 ? -1 : Integer.compareUnsigned(b.sourceSortKey(),a.sourceSortKey());
    record Raster(int sourcePass,int resolutionGroup,String material,
                  NativeSolarMcParticleRenderer.Inputs vertex,NativeSolarMcParticleRenderer.Inputs pixel,
                  NativeSolarMcParticleRenderer.Geometry geometry,int passDefaults,int passOverride,int sourceSortKey) {}
    private final class CastState implements AutoCloseable {
        final ByteBuffer history=ByteBuffer.allocateDirect(4*32).order(ByteOrder.LITTLE_ENDIAN);
        final NativeSolarMcParticleRecords records=new NativeSolarMcParticleRecords(math);
        NativeSolarMcParticleBuffers buffers;
        boolean compute;
        @Override public void close(){records.clear();if(buffers!=null)buffers.close();}
    }
    private record Work(View view,CastState owner,NativeSolarMcParticleRecords.Updated frame,int cpuOffset,
                        int gpuOffset,int preparedOffset,int recordCount,int historyOffset,boolean cpuPrepared,List<Map<String,float[]>> groupBuffers,
                        NativeSolarMcParticleScopes.GroupInputs[] inputs,float deltaSeconds) {}
    /** One source advance, whose prepared buffers remain live through the
     * world's field/lighting/colour passes. Rendering it never advances RNG. */
    static final class Prepared {
        private final List<View> views;
        private final List<Work> works;
        private final List<Raster> rasters;
        private Prepared(List<View> views,List<Work> works,List<Raster> rasters){
            this.views=views;this.works=works;this.rasters=rasters;
        }
    }
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMaterialGl device;
    private final NativeSolarOriginalMath math;
    private final NativeSolarFloatMath floatMath;
    private final NativeFistsParticleMaterialInputs fistsMaterialInputs;
    private final NativeSolarMcParticleRenderer renderer;
    private final NativeSolarMcParticleGeometry geometry;
    private final NativeSolarMcParticleMrtRenderer mrt;
    private final NativeSolarMcFrameBindings views;
    // One paid cast can publish multiple source components at the same time.
    // Source identity owns record lists and arenas; the paid identity remains
    // the external receipt/network/liveness key.
    private final Map<Source,CastState>casts=new java.util.IdentityHashMap<>();
    private CastState stateFor(Source source){var state=casts.get(source);if(state==null){state=new CastState();casts.put(source,state);}return state;}
    static List<View> distinctSources(List<View> views){
        var seen=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Source,Boolean>());
        var result=new ArrayList<View>();for(var view:views)if(seen.add(view.cast()))result.add(view);
        return result;
    }
    NativeSolarMcParticleRenderer sourceRaster(){return renderer;}

    NativeSolarMcParticleCollector(NativeSolarResourceGeneration generation) {
        var assets=generation.assets;var device=generation.device;
        var math=generation.math;var floatMath=generation.sourceMath;
        this.assets=Objects.requireNonNull(assets);this.device=Objects.requireNonNull(device);
        this.math=Objects.requireNonNull(math);this.floatMath=Objects.requireNonNull(floatMath);fistsMaterialInputs=new NativeFistsParticleMaterialInputs(floatMath);
        renderer=generation.particleRenderer;geometry=generation.particleGeometry;mrt=generation.particleMrt;
        views=assets.frameBindings(math);
    }

    NativeSolarMcParticleMrtRenderer.Result frame(List<View>views,NativeSolarMcSharedBindings.Frame commonShared,NativeSolarMcFrameTargets targets,
                 NativeSolarMcFrameTargets.Target scene,float deltaSeconds) throws IOException {
        return frame(views,commonShared,targets,scene,deltaSeconds,Set.of());
    }
    /** Deferred hand views retain live world allocations without advancing their records twice. */
    NativeSolarMcParticleMrtRenderer.Result frame(List<View>views,NativeSolarMcSharedBindings.Frame commonShared,NativeSolarMcFrameTargets targets,
                 NativeSolarMcFrameTargets.Target scene,float deltaSeconds,Set<NativeSolarGrenadeOwner.Identity> keepAlive) throws IOException {
        return frame(views,commonShared,targets,scene,deltaSeconds,keepAlive,null);
    }
    NativeSolarMcParticleMrtRenderer.Result frame(List<View>views,NativeSolarMcSharedBindings.Frame commonShared,NativeSolarMcFrameTargets targets,
                 NativeSolarMcFrameTargets.Target scene,float deltaSeconds,Set<NativeSolarGrenadeOwner.Identity> keepAlive,NativeSolarMcFrameTargets.Target precedingDistortion) throws IOException {
        var prepared=prepare(views,commonShared,targets,deltaSeconds,keepAlive);
        worldFields(prepared,commonShared,targets);
        return renderPrepared(prepared,commonShared,targets,scene,precedingDistortion);
    }
    // The collector is installed with the resource generation. Its frame
    // arguments and scratch records are local variables, not stored fields.
    @NativeRenderLayout.FrameEntry
    Prepared prepare(List<View>views,NativeSolarMcSharedBindings.Frame commonShared,NativeSolarMcFrameTargets targets,
                     float deltaSeconds,Set<NativeSolarGrenadeOwner.Identity> keepAlive)throws IOException{
        if(!Float.isFinite(deltaSeconds)||deltaSeconds<0)throw new IllegalArgumentException("Actual MC render delta required");
        views=distinctSources(views);
        Set<NativeSolarGrenadeOwner.Identity>live=new LinkedHashSet<>(keepAlive);for(var view:views)live.add(view.cast().identity());
        retireAbsent(live);List<Work>works=new ArrayList<>();
        int[] starts=new int[views.size()+1];int ordinalEnd=0;
        for(View view:views) {
            CastState owner=stateFor(view.cast());int cpuCursor=0,gpuCursor=0,preparedCursor=0;
            view.cast().refreshParticlePlacements();
            float castDelta=view.cast().frameDeltaSeconds(deltaSeconds);
            if(!Float.isFinite(castDelta)||castDelta<0)throw new IllegalArgumentException("Actual cast frame delta required");
            var updates=owner.records.advance(view.cast().particles(),view.shared().values().camera(),castDelta,NativeSkillSourceSpaceCompatibility.hostParticleGravitySourceUnitsPerSecondSquared());
            for(var updated:updates) {
                var cpu=updated.collected().cpuSource();int total=0;
                for(var group:updated.groups()){total+=group.records.size();}
                int cpuBytes=Math.multiplyExact(total,Byte.toUnsignedInt(cpu.sourceByte(0x14C))*16);
                boolean cpuPrepared=!updated.gpuBirth()&&geometry.cpuPrepare(updated);
                int preparedBytes=updated.gpuBirth()||cpuPrepared?Math.multiplyExact(total,Byte.toUnsignedInt(cpu.sourceByte(0x14D))*16):0;
                // Empty emitters still own their clock, history reservation and
                // finishFrame. Only their absent draw/dispatch inputs are skipped.
                List<Map<String,float[]>> groupBuffers=List.of();
                NativeSolarMcParticleScopes.GroupInputs[] inputs=null;
                if(total>0){
                    var sharedBuffers=buffers(updated,packTransforms(updated));
                    int groups=updated.groups().size();
                    groupBuffers=new ArrayList<>(groups);
                    inputs=new NativeSolarMcParticleScopes.GroupInputs[groups];
                    var common=emitterInputs(sharedBuffers.get("C_cb4"),view.shared().values());
                    for(int group=0;group<groups;group++){
                        if(updated.groups().get(group).records.isEmpty()){
                            groupBuffers.add(Map.of()); // retain source group indexing
                            continue;
                        }
                        var reference=NativeSolarMcParticleRecords.actualTransform(updated,group,Byte.toUnsignedInt(cpu.sourceByte(0x41)));
                        inputs[group]=NativeSolarMcParticleScopes.groupInputs(updated,group,reference,common,
                                NativeSkillSourceSpaceCompatibility.hostParticleGravitySourceUnitsPerSecondSquared());
                        var rigid=NativeSolarMcParticleScopes.rigid(inputs[group].render().get("8:0:mat4"));
                        groupBuffers.add(NativeRenderBindings.overlay(sharedBuffers,Map.of("C_cb1",rigid)));
                    }
                }
                // The history SRVs consume pairs of float4 rows. Reserve them outside
                // both the CPU record upload and the prepared vertex allocation.
                int historyOffset=-1;
                if(updated.gpuBirth()&&cpu.sourceByte(0x154)==2&&(updated.state().source.flags44()&0x100)!=0
                        &&(updated.state().source.flags44()&0x600)!=0
                        &&(updated.collected().effect().flagsAC&0x800)==0){
                    historyOffset=cpuCursor;
                    cpuCursor=Math.addExact(cpuCursor,Math.multiplyExact(updated.groups().size(),4*32));
                }
                works.add(new Work(view,owner,updated,cpuCursor,gpuCursor,preparedCursor,total,historyOffset,cpuPrepared,groupBuffers,inputs,castDelta));
                cpuCursor=Math.addExact(cpuCursor,cpuBytes);
                if(updated.gpuBirth())gpuCursor=Math.addExact(gpuCursor,cpuBytes);
                preparedCursor=Math.addExact(preparedCursor,preparedBytes);
            }
            starts[++ordinalEnd]=works.size();
            owner.compute=gpuCursor>0||preparedCursor>0;
            if(cpuCursor>0||owner.compute){
                if(owner.buffers==null)owner.buffers=new NativeSolarMcParticleBuffers(device,Math.max(16,gpuCursor),Math.max(16,cpuCursor),Math.max(16,preparedCursor));
                else owner.buffers.ensureCapacity(Math.max(16,gpuCursor),Math.max(16,cpuCursor),Math.max(16,preparedCursor));
            }
        }
        //CPU records carry the two actual owned force-field producers. They
        //must be drawn and published before any original GPU material binds.
        List<Raster>rasters=new ArrayList<>();
        for(int i=0;i<works.size();){
            var first=works.get(i);
            if(first.frame().gpuBirth()||first.recordCount()==0){i++;continue;}
            // Preserve history holes, per-cast ownership and draw order. There
            // are no consumers until field publication below.
            int j=i,end=first.cpuOffset();
            while(j<works.size()){
                var w=works.get(j);
                if(w.owner()!=first.owner()||w.frame().gpuBirth()||w.cpuOffset()!=end)break;
                end+=w.recordCount()*Byte.toUnsignedInt(w.frame().collected().cpuSource().sourceByte(0x14C))*16;
                j++;
            }
            geometry.beginRun(end-first.cpuOffset());
            try{
                for(;i<j;i++){
                    Work work=works.get(i);
                    if(work.recordCount()==0)continue;
                    if(work.cpuPrepared())geometry.cpuPrepareInput(work.frame());
                    else appendRasters(rasters,work,null);
                }
                device.uploadMcStorage(first.owner().buffers.arenaBuffer(0),first.cpuOffset(),geometry.completedRun());
            }finally{geometry.endRun();}
        }
        NativeSolarMcParticleMrtRenderer.Fields fields=null;
        for(int ordinal=0;ordinal<views.size();ordinal++) {
            View view=views.get(ordinal);CastState owner=casts.get(view.cast());
            if(!owner.compute)continue;
            if(fields==null)fields=mrt.prepareFields(rasters,commonShared,targets,renderer);
            var streamViews=owner.buffers.beginFrame(null,null);
            // Work is built in view order. Never rescan every other cast to
            // look up an emitter that is already known at command assembly.
            var local=works.subList(starts[ordinal],starts[ordinal+1]);
            var firstQueue=new ArrayList<NativeSolarParticleGpuOrder.Record>();
            var secondQueue=new ArrayList<NativeSolarParticleGpuOrder.Record>();
            Map<Integer,NativeSolarParticleGpuOrder.ActualFrameInputs>inputs=new LinkedHashMap<>();
            Map<Integer,NativeSolarOwnedParticleRuntime.StageSource>materials=new LinkedHashMap<>();
            Map<String,Object>fieldResources=fields.resources(ordinal,view.originOffsetToCommon(),view.scaleToCommon());
            int sparkSteps=1;
            Map<Work,NativeSolarSparkIntegration.FramePlan> sparkPlans=new java.util.IdentityHashMap<>();
            for(Work work:local)if(work.frame().gpuBirth()) {
                boolean stepped=NativeSolarSparkIntegration.integrationSelected(work.frame());
                var step=stepped?NativeSolarSparkIntegration.framePlan(work.view().cast(),work.frame(),work.deltaSeconds()):null;
                if(stepped){
                    sparkPlans.put(work,step);
                    sparkSteps=Math.max(sparkSteps,step.integration().steps());
                }
                int queue=Byte.toUnsignedInt(work.frame().collected().cpuSource().sourceByte(0x14F));
                if(queue!=1&&queue!=2)throw new IllegalArgumentException("New owned source GPU queue");
                var selected=queue==1?firstQueue:secondQueue;
                addGpuRecords(work,streamViews,fields,fieldResources,stepped?step.integration().stepSeconds():work.deltaSeconds(),selected,inputs,materials);
            }
            //9731E0 submits the source queue2 before queue1. Original mode
            //ordering remains inside each queue; it is not one merged pass.
            var ordered=new ArrayList<NativeSolarParticleGpuOrder.BoundCommand>();
            if(!secondQueue.isEmpty())NativeSolarParticleGpuOrder.assemble(ordered,secondQueue,materials,inputs);
            if(!firstQueue.isEmpty())NativeSolarParticleGpuOrder.assemble(ordered,firstQueue,materials,inputs);

            if(!ordered.isEmpty()){
                var unbindViews=owner.buffers.originalUnbindViews();
                renderer.render(new NativeSolarMcParticleRenderer.Frame(ordered,unbindViews,List.of(),List.of()));
                // Only the certified spark paths repeat their unchanged update
                // kernel. The first source birth/update order above runs once;
                // extra mode1 passes read completed state from distinct scratch.
                // Other programs keep their original frame delta and submission.

                if(sparkSteps>1)for(int step=1;step<sparkSteps;step++) {
                    List<NativeSolarParticleGpuOrder.Record>stepRecords=new ArrayList<>();
                    Map<Integer,NativeSolarParticleGpuOrder.ActualFrameInputs>stepInputs=new LinkedHashMap<>();
                    Map<Integer,NativeSolarOwnedParticleRuntime.StageSource>stepMaterials=new LinkedHashMap<>();
                    int from=Integer.MAX_VALUE,end=0;
                    for(Work work:local) {
                        var plan=sparkPlans.get(work);
                        if(plan==null||step>=plan.integration().steps())continue;
                        var sparkStep=plan.integration();
                        int destination=work.gpuOffset();int stride=Byte.toUnsignedInt(work.frame().collected().cpuSource().sourceByte(0x14C))*16;
                        for(int group=0;group<work.frame().groups().size();group++) {
                            int total=work.frame().groups().get(group).records.size();
                            if(total>0){from=Math.min(from,destination);end=Math.max(end,destination+total*stride);}
                            if(total>0)addGpuRecord(work,group,1,total,destination,destination,0,streamViews,fields,fieldResources,
                                    sparkStep.stepSeconds(),stepRecords,stepInputs,stepMaterials);
                            destination+=total*stride;
                        }
                    }
                    if(stepRecords.isEmpty())break;
                    owner.buffers.copyUpdatedToBirthScratch(from,end);
                    List<NativeSolarParticleGpuOrder.BoundCommand>stepCommands=new ArrayList<>(stepRecords.size()+2);
                    for(var record:stepRecords) {
                        var dispatch=new NativeSolarParticleGpuOrder.DispatchRecord(record,1,record.definitionUpdateC());
                        NativeSolarParticleGpuOrder.bind(stepCommands,dispatch,stepMaterials,stepInputs);
                }
                    // Retain the source allocation unbind boundary before copying
                    // or preparing the just-written stream on the next operation.
                    stepCommands.add(NativeSolarParticleGpuOrder.RELEASE_393050);
                    stepCommands.add(NativeSolarParticleGpuOrder.RELEASE_3926A0);
                    renderer.render(new NativeSolarMcParticleRenderer.Frame(stepCommands,unbindViews,List.of(),List.of()));
                }
            }
            for(var planned:sparkPlans.entrySet())NativeSolarSparkIntegration.completedFrame(
                    planned.getKey().view().cast(),planned.getKey().frame(),planned.getValue());
            List<NativeSolarOwnedParticleRuntime.Dispatch>prepares=new ArrayList<>();
            for(Work work:local)if(work.recordCount()>0&&(work.frame().gpuBirth()||work.cpuPrepared()))prepare(work,fields,fieldResources,prepares);
            if(!prepares.isEmpty())renderer.render(new NativeSolarMcParticleRenderer.Frame(List.of(),Map.of(),prepares,List.of()));
            for(Work work:local)if(work.recordCount()>0&&(work.frame().gpuBirth()||work.cpuPrepared()))appendRasters(rasters,work,owner.buffers.preparedVertexBuffer());
        }
        //The original sort key is applied here, after all cast-local bindings
        //are captured, and before resolution transitions flush the four MRTs.
        rasters=sortRasters(rasters);
        return new Prepared(views,works,rasters);
    }
    NativeSolarMcWorldParticleFields.Water worldFields(Prepared prepared,NativeSolarMcSharedBindings.Frame shared,
                                                       NativeSolarMcFrameTargets targets)throws IOException{
        return mrt.worldFields(prepared.rasters,shared,targets,renderer);
    }
    NativeSolarMcParticleMrtRenderer.Result renderPrepared(Prepared prepared,NativeSolarMcSharedBindings.Frame commonShared,NativeSolarMcFrameTargets targets,
                          NativeSolarMcFrameTargets.Target scene,NativeSolarMcFrameTargets.Target precedingDistortion)throws IOException{
        var result=mrt.renderScene(prepared.rasters,commonShared,targets,scene,renderer,precedingDistortion);
        for(Work work:prepared.works) {
            work.owner().records.finishFrame(work.frame(),work.deltaSeconds(),work.gpuOffset());
            int offset=work.gpuOffset();int stride=Byte.toUnsignedInt(work.frame().collected().cpuSource().sourceByte(0x14C))*16;
            for(var group:work.frame().groups())for(var record:group.records){if(work.frame().gpuBirth())record.previousGpuByteOffset=offset;offset+=stride;}
        }
        for(View view:prepared.views){var owner=casts.get(view.cast());if(owner.compute)owner.buffers.finishFrame();}
        return result;
    }
    void renderPost(List<Raster> rasters,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene)throws IOException {
        mrt.renderPost(rasters,targets,scene,renderer);
    }

    boolean hasAbsentOwners(Set<NativeSolarGrenadeOwner.Identity> live) {
        for(var cast:casts.keySet())if(!live.contains(cast.identity()))return true;
        return false;
    }
    void retireAbsent(Set<NativeSolarGrenadeOwner.Identity>live) {
        NativeSolarSparkIntegration.retireAbsent(live);
        var it=casts.entrySet().iterator();
        while(it.hasNext()){
            var entry=it.next();
            if(!live.contains(entry.getKey().identity())){var state=entry.getValue();it.remove();state.close();}
        }
    }

    private void appendRasters(List<Raster> result,Work work,Integer prepared) throws IOException {
        var actual=work.frame();String material=actual.collected().source().requireSlot(24);var source=actual.collected().cpuSource().sourceView();
        var packed=geometry.assemble(actual,material,work.owner().buffers.arenaBuffer(0),work.cpuOffset(),prepared,
                work.preparedOffset(),work.groupBuffers());

        if(prepared!=null){
            var stream=packed.stream();
            if(stream.hasRemaining())device.uploadMcStorage(work.owner().buffers.arenaBuffer(0),work.cpuOffset(),stream);
        }
        int pass=Byte.toUnsignedInt(source.get(0x14E)),resolution=Byte.toUnsignedInt(source.get(0x151));
        if(!actual.collected().visible()||packed.draws().isEmpty()||pass==12||pass==15)return;
        int sortKey=pass==7?NativeSolarMcParticleSort.key(source,actual.collected().bounds(),work.view().shared().values().camera().cameraSource(),math):0;
        for(var part:packed.draws()) {
            var scalars=work.inputs()[part.groupIndex()].render();
            scalars=fistsMaterialInputs.supply(assets.stage(material,"Vertex"),actual.collected(),work.view().shared().values(),scalars);
            scalars=fistsMaterialInputs.supply(assets.stage(material,"Pixel"),actual.collected(),work.view().shared().values(),scalars);
            scalars=NativeRenderBindings.overlay(scalars,part.particleScalars());
            Map<String,Object>resources=new HashMap<>();
            var drawGeometry=part.geometry();
            // GPU strips fetch rows by vertex ID. Their base and stride come from
            // the prepare allocation, unlike CPU strips addressing arena zero.
            boolean preparedStrip=actual.gpuBirth()&&source.get(0x154)==2;
            resources.put("27:0:texture",preparedStrip?work.owner().buffers.preparedOutput():work.owner().buffers.arena(0));
            if(work.view().cast() instanceof NativeArcGrenadeParticles phaseSource){
                // One shared shader may draw the cast, the storm and unrelated effects in one frame.
                if(phaseSource.sequence()==0x80C31FBB)resources.put("mc:squall_layer",Boolean.TRUE);
                else if(phaseSource.sequence()==0x80C31556)resources.put("mc:squall_layer",Boolean.FALSE);
            }
            resources.put("mc:solar_spark_width",NativeSolarSparkPresentation.width(work.view().cast(),actual.collected().source().tag()));
            if(work.view().cast() instanceof NativeThermiteGrenadePresentation.Cast thermite) {
                if(material.equals("80C338F5")&&work.view().cast().particles() instanceof NativeThermiteParticleScene.Batch batch) {
                    var phase=batch.modelPhase(actual.collected().effect());
                    if(phase!=null&&drawGeometry.count()>0&&drawGeometry.instances()>0)
                        thermite.waveModelsSubmitted.add(phase.actorId);
                }
                float[] grade=NativeThermiteParticlePresentation.grade(material);
                if(grade!=null)resources.put("mc:thermite_particle_grade",grade);

            }
            var vertexBuffers=NativeRenderBindings.overlay(work.view().shared().values().vertexBuffers(),part.actualConstantBuffers());
            var pixelBuffers=NativeRenderBindings.overlay(work.view().shared().values().pixelBuffers(),part.actualConstantBuffers());
            resources=NativeRenderBindings.overlay(work.view().shared().resources(),resources);
            // Both stages use this particle's transform and the same frame.
            // Build the two C_cb12 blocks together, once, before publishing inputs.
            if(pass!=21){
                var shared=work.view().shared();
                var shift=shared.originToWorld();
                var view=views.worldViewport(shared);
                scalars=NativeSolarMcFrameBindings.worldRasterScalars(scalars,shift,view.providers());
                vertexBuffers=NativeSolarMcParticleMrtRenderer.worldBuffers(vertexBuffers,shift,shared.worldGridBuffers().get("Vertex"),view.vertex());
                pixelBuffers=NativeSolarMcParticleMrtRenderer.worldBuffers(pixelBuffers,shift,shared.worldGridBuffers().get("Pixel"),view.pixel());
            }else scalars=NativeRenderBindings.snapshot(scalars);
            result.add(new Raster(pass,resolution,material,
                    new NativeSolarMcParticleRenderer.Inputs(scalars,vertexBuffers,resources,NativeSolarMcSourcePass.materialBuffer(assets.stage(material,"Vertex"))),
                    new NativeSolarMcParticleRenderer.Inputs(scalars,pixelBuffers,resources,NativeSolarMcSourcePass.materialBuffer(assets.stage(material,"Pixel"))),
                    drawGeometry,pass==7?0x8182C082:pass==22?0x81818182:0x81828F81,0,
                    sortKey));
        }
    }

    private void addGpuRecords(Work work,NativeSolarParticleGpuOrder.OriginalBuffers views,
            NativeSolarMcParticleMrtRenderer.Fields fields,Map<String,Object>fieldResources,float dt,
            List<NativeSolarParticleGpuOrder.Record>records,Map<Integer,NativeSolarParticleGpuOrder.ActualFrameInputs>inputs,
            Map<Integer,NativeSolarOwnedParticleRuntime.StageSource>materials) throws IOException {
        var actual=work.frame();int stride=Byte.toUnsignedInt(actual.collected().cpuSource().sourceByte(0x14C))*16;
        int destination=work.gpuOffset();
        for(int groupIndex=0;groupIndex<actual.groups().size();groupIndex++) {
            var group=actual.groups().get(groupIndex);int old=group.records.size()-group.newBirths,index=0;
            int tailBase=0,tailCount=0;
            while(index<old) {
                int first=group.records.get(index).previousGpuByteOffset;
                if(first<0)throw new IllegalStateException("Existing GPU particle has no completed previous stream");
                int end=index+1;while(end<old&&group.records.get(end).previousGpuByteOffset==first+(end-index)*stride)end++;
                if(work.historyOffset()>=0){
                    // Expiry can leave gaps. Only the last contiguous old span
                    // is addressable from one base and count in the birth call.
                    tailBase=first;
                    tailCount=end-index;
                }
                addGpuRecord(work,groupIndex,1,end-index,first,destination+index*stride,0,views,fields,fieldResources,dt,records,inputs,materials);index=end;
            }
            if(group.newBirths>0)addGpuRecord(work,groupIndex,0,group.newBirths,tailBase,destination+old*stride,tailCount,
                    views,fields,fieldResources,dt,records,inputs,materials);
            destination+=group.records.size()*stride;
        }
    }
    private NativeSolarSourceAssets.Stage computeStage(NativeSolarSourceAssets.Particle particle,int offset,int id,
            Map<Integer,NativeSolarOwnedParticleRuntime.StageSource> materials,Map<String,Object> resources) throws IOException {
        if(id==-1)return null;
        var stage=assets.stage(particle.requireSlot(offset),"Compute");
        materials.put(id,stage.source());
        resources.putAll(assets.particleTextures(stage));
        return stage;
    }
    private void addGpuRecord(Work work,int groupIndex,int kind,int count,int first,int second,int previousCount,
            NativeSolarParticleGpuOrder.OriginalBuffers views,NativeSolarMcParticleMrtRenderer.Fields fields,
            Map<String,Object>fieldResources,float dt,List<NativeSolarParticleGpuOrder.Record>records,
            Map<Integer,NativeSolarParticleGpuOrder.ActualFrameInputs>inputs,
            Map<Integer,NativeSolarOwnedParticleRuntime.StageSource>materials) throws IOException {
        var actual=work.frame();var particle=actual.collected().source();var state=actual.collected().effect().CPU.sourceState();
        int[] header=new int[4];
        boolean historyBirth=kind==0&&work.historyOffset()>=0;
        if(historyBirth){
            // MC storage for the source t1..t4 history. The birth shader
            // branches on group+C9 and performs the interpolation itself.
            var group=actual.groups().get(groupIndex);
            var data=work.owner().history.clear();
            int start=work.historyOffset()+groupIndex*data.capacity();
            int samples=1+group.previousPoses.size();
            for(int i=0;i<samples;i++){
                var pose=i==0?group.current:group.previousPoses.get(i-1);
                put(data,i*32,pose.rotation());
                put(data,i*32+16,pose.positionScale());
                header[i]=start/16+2*i;
            }
            data.limit(samples*32);
            device.uploadMcStorage(work.owner().buffers.arenaBuffer(0),start,data);
            var history=views.arena1();
            views=new NativeSolarParticleGpuOrder.OriginalBuffers(views.getter392480(),views.getter393050(),
                    views.getter3926A0(),views.getter392C50(),history,history,history,
                    views.ownerOptionalBuffer(),views.ownerOptionalBaseScalar());
        }
        float base=kind==0?Integer.remainderUnsigned(actual.groups().get(groupIndex).originalBirthBase21C,60000):0;
        float seed=kind==0?Integer.remainderUnsigned(state.originalSeed(),60000):0;
        int ordinal=inputs.size();
        var record=new NativeSolarParticleGpuOrder.Record(ordinal,particle.auxId(),particle.birthId(),particle.updateId(),
                actual.collected().effect().identity.poolHandle(),count,kind,actual.collected().effect().flagsAC,
                first,second,previousCount,groupIndex,header);
        records.add(record);Map<String,float[]>values=fields.scalarProviders(NativeSolarMcParticleScopes.dispatchInputs(actual,groupIndex,work.inputs()[groupIndex],dt,kind,base,seed),work.view().originOffsetToCommon(),work.view().scaleToCommon());
        var buffers=NativeRenderBindings.overlay(work.view().shared().values().computeBuffers(),work.groupBuffers().get(groupIndex));
        Map<String,Object>resources=new HashMap<>();
        resources.put("80:1:texture",historyBirth?views.arena1():work.owner().buffers.originalNullSrv());
        //The two owned update programs also publish an auxiliary particle
        //stream. MC retains it in actual storage; it is never a scene target.
        resources.put("80:8:uav",work.owner().buffers.auxiliaryOutput());
        // Bind the complete texture set in authored slot order, including
        // birth textures accessed by update. Resolve each stage just once.
        var aux=computeStage(particle,4,particle.auxId(),materials,resources);
        var birth=computeStage(particle,8,particle.birthId(),materials,resources);
        var update=computeStage(particle,12,particle.updateId(),materials,resources);
        if(kind==0&&record.auxiliary())values=fistsMaterialInputs.supply(Objects.requireNonNull(aux),actual.collected(),work.view().shared().values(),values);
        if(kind==0)values=fistsMaterialInputs.supply(Objects.requireNonNull(birth),actual.collected(),work.view().shared().values(),values);
        values=fistsMaterialInputs.supply(Objects.requireNonNull(update),actual.collected(),work.view().shared().values(),values);
        inputs.put(ordinal,new NativeSolarParticleGpuOrder.ActualFrameInputs(views,Byte.toUnsignedInt(actual.collected().cpuSource().sourceByte(0x14C)),values,buffers,
                NativeRenderBindings.overlay(NativeRenderBindings.overlay(work.view().shared().resources(),fieldResources),resources),math));
    }
    private void prepare(Work work,NativeSolarMcParticleMrtRenderer.Fields fields,Map<String,Object>fieldResources,
                         List<NativeSolarOwnedParticleRuntime.Dispatch>commands) throws IOException {
        var source=work.frame().collected().source();String material=source.requireSlot(20);var stage=assets.stage(material,"Compute");
        boolean cpuPrepared=work.cpuPrepared();
        int input=cpuPrepared?work.cpuOffset():work.gpuOffset(),output=work.preparedOffset(),stride=Byte.toUnsignedInt(work.frame().collected().cpuSource().sourceByte(0x14D));
        Map<String,Object> resources=null;
        for(int groupIndex=0;groupIndex<work.frame().groups().size();groupIndex++) {
            int count=work.frame().groups().get(groupIndex).records.size();if(count==0)continue;
            var scope=new NativeSolarOwnedParticleRuntime.Scope80(cpuPrepared?work.owner().buffers.arena(0):work.owner().buffers.updatedParticles(),null,
                    work.owner().buffers.arena(0),work.owner().buffers.arena(1),work.owner().buffers.arena(2),null,null,
                    work.owner().buffers.preparedOutput(),null,count,0,input/16,0,output/16,stride,null);
            var values=fields.scalarProviders(work.inputs()[groupIndex].render(),work.view().originOffsetToCommon(),work.view().scaleToCommon());
            if(resources==null){
                var shared=NativeRenderBindings.overlay(work.view().shared().resources(),fieldResources);
                var textures=NativeRenderBindings.overlay(shared,assets.particleTextures(stage));
                resources=NativeRenderBindings.overlay(textures,Map.of("80:1:texture",work.owner().buffers.originalNullSrv()));
            }
            var buffers=NativeRenderBindings.overlay(work.view().shared().values().computeBuffers(),work.groupBuffers().get(groupIndex));
            values=fistsMaterialInputs.supply(stage,work.frame().collected(),work.view().shared().values(),values);
            commands.add(NativeSolarOwnedParticleRuntime.sourceDispatch(stage.source(),scope,values,buffers,resources,math));
            input+=count*Byte.toUnsignedInt(work.frame().collected().cpuSource().sourceByte(0x14C))*16;output+=count*stride*16;
        }
    }
    @NativeRenderLayout.FrameEntry
    private NativeSolarParticleTransformPack.Packed packTransforms(NativeSolarMcParticleRecords.Updated actual) throws IOException {
        //A detached emitter no longer births from its current empty route, but
        //old records still render in their last actually sampled pose domain.
        var locations=actual.collected().locations();
        var last=actual.state().lastLocations;
        boolean doubled=(actual.collected().effect().flagsAC&(1<<14))!=0;
        short[] metadata=locations.offsetsAndCounts(last,doubled);
        int end=metadata.length;
        int size=end==0?0:metadata[end-2]+metadata[end-1]*(doubled?2:1);
        List<NativeSolarWork33.Pose>poses=new ArrayList<>(size);
        Set<Integer>unreadOffsets=new LinkedHashSet<>();
        for(int slot=0;slot<locations.source().totalCount();slot++) {
            int count=metadata[slot*2+1];
            if(slot<locations.source().initialCount()) {
                var input=last.get(slot);
                for(int i=0;i<count;i++)poses.add(input.get(i));
            }
            else if(count>0) {
                var transform=actual.collected().effect().CPU.sourceState().originalTransform(slot);
                if(transform==null) {
                    requireUnreadLocation(actual,metadata,slot);
                    for(int index=0;index<count;index++){unreadOffsets.add(poses.size());poses.add(null);}
                } else {
                    if(count!=1)throw new IllegalArgumentException("A derived multi-pose location requires its actual vectorized source writes");
                    poses.add(new NativeSolarWork33.Pose(transform.quaternion(),transform.position()));
                }
            }
            if(doubled) {
                int first=poses.size()-count;
                for(int index=0;index<count;index++) {
                    var pose=poses.get(first+index);
                    if(pose!=null) {
                        if(slot<locations.source().initialCount()&&slot<actual.state().previousLocations.size()
                                &&index<actual.state().previousLocations.get(slot).size())
                            pose=actual.state().previousLocations.get(slot).get(index);
                        else if(slot>=locations.source().initialCount()) {
                            var previous=actual.state().previousDerived.get(slot);
                            if(previous!=null)pose=new NativeSolarWork33.Pose(previous.quaternion(),previous.position());
                        }
                        //A newly sampled MC location begins its history at its
                        //actual first pose; it has no earlier MC frame sample.
                    }else unreadOffsets.add(poses.size());
                    poses.add(pose);
                }
            }
        }
        return NativeSolarParticleTransformPack.pack(poses,poses.size(),metadata,locations.source().totalCount(),unreadOffsets);
    }
    private void requireUnreadLocation(NativeSolarMcParticleRecords.Updated actual,
            short[] metadata,int slot) throws IOException {
        var proof=assets.unreadLocation(actual.collected().source().tag(),slot);
        // Metadata may retain the last sampled arrays after detach. Runtime2AC
        // remains the current real render span, exactly as the shader scopes.
        proof.requireUnread(metadata,actual.groups().size(),actual.collected().locations().renderCount(),
                (actual.collected().effect().flagsAC&(1<<14))!=0);
    }

    private Map<String,float[]>buffers(NativeSolarMcParticleRecords.Updated frame,NativeSolarParticleTransformPack.Packed transforms) {
        return Map.of("C_cb9",transforms.transformsCb9(),"C_cb10",transforms.locationCb10(),
                "C_cb4",frame.collected().effect().CPU.sourceState().originalBankPrefix(5,frame.collected().cpuSource().genericRows()));
    }
    private static Map<String,float[]> emitterInputs(float[] generic,
            NativeSolarMcFrameBindings.Frame shared){
        var base=shared.scalarProviders();
        Map<String,float[]> result=new HashMap<>();
        for(int row=0;row<generic.length/4;row++)result.put("26:"+row+":vec4",java.util.Arrays.copyOfRange(generic,row*4,row*4+4));
        //Explicit MC highest authored LOD policy: entry38=0 -> source71=0.
        result.put("27:71:float",new float[4]);
        //MC adds no extra draw-opacity fade. Authored CPU distance fade32 and
        //the original lifetime/alpha formulas remain separate source inputs.
        result.put("27:77:float",new float[]{1,1,1,1});
        return NativeRenderBindings.overlay(base,result);
    }
    @NativeRenderLayout.FrameEntry
    private static List<Raster>sortRasters(List<Raster>rasters){
        // Stable sort keeps non-pass-7 rows and equal unsigned keys in submission order.
        rasters.sort(BACK_TO_FRONT);
        return rasters;
    }
    private static void put(ByteBuffer target,int offset,float[]row){for(int lane=0;lane<4;lane++)target.putFloat(offset+lane*4,row[lane]);}
    @Override public void close(){retireAbsent(Set.of());}
}
