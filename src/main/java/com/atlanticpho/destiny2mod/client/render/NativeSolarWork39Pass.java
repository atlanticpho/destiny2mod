package com.atlanticpho.destiny2mod.client.render;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Original scope69 -> material TFX -> paired stages, shared by all owned type24 passes. */
final class NativeSolarWork39Pass {
    record Material(NativeSolarMaterialGl.RasterPipeline pipeline,
                    NativeSolarOwnedParticleRuntime.StageSource vertex,
                    NativeSolarOwnedParticleRuntime.StageSource pixel,
                    NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer vertexBuffer,
                    NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer pixelBuffer,
                    int originalStateSelectors,ScopeInput[] scopeInputs) {
        Material {
            Objects.requireNonNull(pipeline); Objects.requireNonNull(vertex); Objects.requireNonNull(pixel);
            Objects.requireNonNull(vertexBuffer); Objects.requireNonNull(pixelBuffer);
            if (!vertex.material().equals(pixel.material()) || !pipeline.vertex().source().material().equals(vertex.material())
                    || !pipeline.pixel().source().material().equals(pixel.material()))
                throw new IllegalArgumentException("Original paired material identity differs");
        }
    }
    record Inputs(Map<String,float[]> scalarProviders, Map<String,float[]> vertexFrameBuffers,
                  Map<String,float[]> pixelFrameBuffers, Map<String,Object> resourceProviders,
                  NativeSolarGlRenderStates.Prepared originalStateTables, int originalPassDefaults,
                  NativeSolarGlRenderStates.SourceDynamic dynamicStates,
                  NativeSolarMaterialGl.Framebuffer target, NativeSolarOriginalMath math) {
        Inputs {
            Objects.requireNonNull(scalarProviders); Objects.requireNonNull(vertexFrameBuffers);
            Objects.requireNonNull(pixelFrameBuffers); Objects.requireNonNull(resourceProviders);
            Objects.requireNonNull(originalStateTables); Objects.requireNonNull(dynamicStates);
            Objects.requireNonNull(target); Objects.requireNonNull(math);
        }
    }
    private final NativeSolarWork39Gl renderer;
    private final Map<Integer,Material> materials;

    NativeSolarWork39Pass(NativeSolarWork39Gl actualRenderer, Map<Integer,Material> actualOriginalMaterials) {
        renderer = Objects.requireNonNull(actualRenderer); materials = Map.copyOf(actualOriginalMaterials);
        //Element materials are selected by the actual resource rows; both
        //query/auxiliary pipelines remain the shared original source passes.
        for (int tag : new int[]{0x80C0D541,0x80C0D558})
            if (!materials.containsKey(tag)) throw new IllegalArgumentException("Original type24 material is absent");
    }

    /** Supply only the scope69 lanes read by the selected stages. */
    void element(int originalType24Index, NativeSolarWork39Placement.PlacedElement element,
                 NativeSolarWork39Frame.Data frame, Inputs inputs) {
        var material = materials.get(element.source().material());
        var values = new HashMap<String,float[]>();
        for (var input : material.scopeInputs()) {
            var v = new float[Math.max(4,input.lanes())];
            if (input.lanes()==1) java.util.Arrays.fill(v,element.draw().scopeValue(input.offset()));
            else for(int i=0;i<v.length;i++) v[i]=element.draw().scopeValue(input.offset()+4*i);
            values.put(input.key(),v);
        }
        renderer.element(originalType24Index, element.source(), bind(material, values,
                0x81818182, frame, inputs)); //AD20 primitive0 selects source blend index2.
    }

    /**18EFF60: owned category0 selects pipeline408, material80C0D541. */
    void query(int originalType24Index, float originalRadius, float[] originalWorldPoint,
               boolean actualScene3E8FC, NativeSolarWork39Frame.Data frame, Inputs inputs) {
        var material = materials.get(0x80C0D541);
        var values = new HashMap<String,float[]>();
        for (var input : material.scopeInputs()) {
            // D541 reads vec4[2] and the two radius scalars at 0x40 and 0x44.
            var v = new float[Math.max(4,input.lanes())];
            for(int i=0;i<v.length;i++){
                int at=input.offset()+(input.lanes()==1 ? 0 : 4*i);
                if (at>=0x20 && at<0x30) v[i]=originalWorldPoint[(at-0x20)/4];
                else if(at==0x40 || at==0x44) v[i]=originalRadius;
            }
            values.put(input.key(),v);
        }
        renderer.query(originalType24Index, bind(material, values,
                actualScene3E8FC ? 0x81818F81 : 0x81818FCE, frame, inputs));
    }

    /**1EF560: separate pipeline414/material80C0D558 and its actual source auxiliary target. */
    void auxiliary(NativeSolarWork39.AuxiliaryDraw draw, NativeSolarWork39Frame.Data frame, Inputs inputs) {
        var material = materials.get(0x80C0D558);
        var values = new HashMap<String,float[]>();
        for (var input : material.scopeInputs()) {
            var v = new float[Math.max(4,input.lanes())];
            if (input.lanes()==1) java.util.Arrays.fill(v,draw.scopeValue(input.offset()));
            else for(int i=0;i<v.length;i++) v[i]=draw.scopeValue(input.offset()+4*i);
            values.put(input.key(),v);
        }
        renderer.auxiliary(bind(material, values, 0x81818182, frame, inputs));
    }

    private NativeSolarWork39Gl.BoundDraw bind(Material material, Map<String,float[]> scalars,
                                              int originalPassOverride, NativeSolarWork39Frame.Data frame, Inputs inputs) {
        publishObjectChannels("Vertex",material.vertex(),frame.originalObjectChannels(),scalars);
        publishObjectChannels("Pixel",material.pixel(),frame.originalObjectChannels(),scalars);
        scalars=NativeRenderBindings.duringBind(inputs.scalarProviders(),scalars);
        var vertex = bindStage("Vertex", material.vertex(), material.vertexBuffer(), scalars,
                inputs.vertexFrameBuffers(), inputs);
        var pixel = bindStage("Pixel", material.pixel(), material.pixelBuffer(), scalars,
                inputs.pixelFrameBuffers(), inputs);
        var states = NativeSolarRenderStates.resolve(inputs.originalPassDefaults(), material.originalStateSelectors(), originalPassOverride);
        return new NativeSolarWork39Gl.BoundDraw(material.pipeline(), vertex, pixel, inputs.target(),
                inputs.originalStateTables(), states, inputs.dynamicStates());
    }

    /** Material stages also consume this work's channel snapshot. In particular
     * E729F6E8 is a colour input in AD1D/E/F, separate from AD1C's two inputs.
     * An actual absent channel follows opcode92's zero result; it must not
     * inherit another work's key from the shared scene provider map.
     */
    private static void publishObjectChannels(String stage,NativeSolarOwnedParticleRuntime.StageSource source,
                   NativeSolarObjectChannels.Snapshot snapshot,Map<String,float[]> providers) {
        for(var channel:source.prepared(stage).objectChannels()) {
            String key=channel.providerKey();
            int hash=channel.hash();
            var value=snapshot==null
                    ?com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4.broadcastBits(0)
                    :snapshot.originalOp92(hash);
            providers.put(key,new float[]{Float.intBitsToFloat(value.xBits()),Float.intBitsToFloat(value.yBits()),
                    Float.intBitsToFloat(value.zBits()),Float.intBitsToFloat(value.wBits())});
        }
    }
    private static NativeSolarOwnedMaterialBindings.BoundStage bindStage(String stage,
                 NativeSolarOwnedParticleRuntime.StageSource source,
                 NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer actualBuffer,
                 Map<String,float[]> scalars, Map<String,float[]> frameBuffers, Inputs inputs) {
        return NativeSolarOwnedMaterialBindings.bindActual(source.prepared(stage), scalars, frameBuffers, inputs.resourceProviders(), inputs.math(), actualBuffer);
    }

    record ScopeInput(String key,int offset,int lanes){
        void progress(float progress,Map<String,float[]> result){
            var value=new float[Math.max(4,lanes)];
            int lane=(0x54-offset)/4;
            if(lane>=0&&lane<lanes){
                if(lanes==1)java.util.Arrays.fill(value,progress);else value[lane]=progress;
            }
            result.put(key,value);
        }
    }
    static ScopeInput[] drawInputs(NativeSolarOwnedParticleRuntime.StageSource vertex,NativeSolarOwnedParticleRuntime.StageSource pixel){
        var keys=new java.util.LinkedHashSet<String>();
        vertex.prepared("Vertex").collectScalarInputs(keys);
        pixel.prepared("Pixel").collectScalarInputs(keys);
        return scopeInputs(keys);
    }
    static ScopeInput[] scopeInputs(java.util.Set<String> keys){
        var inputs=new java.util.ArrayList<ScopeInput>();
        for(String key:keys)if(key.startsWith("69:")){
            int split=key.indexOf(':',3);
            int lanes=key.endsWith(":float")?1:key.endsWith(":vec4")?4:16;
            int offset=Integer.parseInt(key,3,split,10)*(lanes==1?4:16);
            inputs.add(new ScopeInput(key,offset,lanes));
        }
        return inputs.toArray(ScopeInput[]::new);
    }
}
