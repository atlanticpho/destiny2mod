package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Work39 visibility, queries and draws for one live source group. */
final class NativeSolarMcFlareRenderer implements AutoCloseable {
    record Definition(java.util.List<String> parameters,java.util.List<NativeSolarWork39.Element> elements,int resourceFlags) {
        Definition(java.util.List<String> parameters,java.util.List<NativeSolarWork39.Element> elements){this(parameters,elements,15);}
        Definition { parameters=java.util.List.copyOf(parameters);elements=java.util.List.copyOf(elements); }
    }
    /** Immutable GPU inputs shared by all worlds in this resource generation. */
    record Prepared(NativeSolarWork39Parameters parameters,
                    Map<Integer,NativeSolarWork39Pass.Material> materials,
                    Map<String,Object> textures,NativeSolarWork39.Element[] elements,int resourceFlags) {
        Prepared {
            Objects.requireNonNull(parameters);materials=Map.copyOf(materials);
            textures=Map.copyOf(textures);elements=elements.clone();
        }
        @Override public NativeSolarWork39.Element[] elements(){return elements.clone();}
    }
    private final NativeSolarOcclusionGl queryDevice;
    private final NativeSolarOcclusionQueries queries;
    private final NativeSolarWork39Visibility visibility=new NativeSolarWork39Visibility();
    private final NativeSolarWork39Render render;
    private final NativeSolarMcWork39Scene.Batch batch;
    private final Map<String,Object> textures;

    NativeSolarMcFlareRenderer(NativeSolarResourceGeneration generation, Prepared source,
                              NativeSolarOcclusionQueries.SharedRandom random, NativeSolarOcclusionGl.Pool pool) {
        queryDevice=new NativeSolarOcclusionGl(pool);
        queries=new NativeSolarOcclusionQueries(queryDevice,random,pool.predicate);
        var draw=new NativeSolarWork39Gl(generation.device,queries,generation.flareGeometry);
        render=new NativeSolarWork39Render(source.parameters(),queries,visibility,generation.math,
            new NativeSolarWork39Pass(draw,source.materials()),source.elements(),source.resourceFlags());
        batch=new NativeSolarMcWork39Scene.Batch(index->{
            queries.retireMcEffect(index);visibility.retireMcEffect(index);
        });
        textures=source.textures();
    }
    NativeSolarMcWork39Scene.Batch batch(){return batch;}

    static void addPassMaterials(java.util.Set<Integer> selected){
        selected.add(0x80C0D541);selected.add(0x80C0D558);
    }
    static Prepared prepare(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,Definition definition,
                            NativeSolarWork39Parameters parameters)throws IOException {
        var elements=definition.elements().toArray(NativeSolarWork39.Element[]::new);
        Map<Integer,NativeSolarWork39Pass.Material> materials=new HashMap<>();
        Map<String,Object> textures=new HashMap<>();
        var selected=new java.util.LinkedHashSet<Integer>();for(var element:elements)selected.add(element.material());
        addPassMaterials(selected);
        for(int tag:selected) {
            String name=java.util.HexFormat.of().withUpperCase().toHexDigits(tag);
            var vertex=assets.stage(name,"Vertex");var pixel=assets.stage(name,"Pixel");
            var pipeline=device.createRaster(assets.stageText(name,"Vertex"),assets.stageText(name,"Pixel"));
            materials.put(tag,new NativeSolarWork39Pass.Material(pipeline,vertex.source(),pixel.source(),
                    NativeSolarMcSourcePass.materialBuffer(vertex),NativeSolarMcSourcePass.materialBuffer(pixel),0,
                    NativeSolarWork39Pass.drawInputs(vertex.source(),pixel.source())));
            textures.putAll(assets.materialTextureProviders(device,vertex));
            textures.putAll(assets.materialTextureProviders(device,pixel));
        }
        return new Prepared(parameters,materials,textures,elements,definition.resourceFlags());
    }

    /** All three passes use the same collected work snapshot and camera sample.
     * A null auxiliary target means the MC compositor has no gunk-mask pass.
     * queryInputs must reference the real scene depth, not a constant texture.
     */
    void frame(NativeSolarMcFrame camera,float mcSceneSeconds,float mcExposure,
               NativeSolarWork39Pass.Inputs normalInputs,NativeSolarWork39Pass.Inputs queryInputs,
               NativeSolarWork39Pass.Inputs auxiliaryInputs) {
        frame(camera,mcSceneSeconds,mcExposure,normalInputs,queryInputs,auxiliaryInputs,owner->new float[3]);
    }
    void frame(NativeSolarMcFrame camera,float mcSceneSeconds,float mcExposure,
               NativeSolarWork39Pass.Inputs normalInputs,NativeSolarWork39Pass.Inputs queryInputs,
               NativeSolarWork39Pass.Inputs auxiliaryInputs,
               java.util.function.Function<NativeSolarChildActors.Node,float[]> originOffset) {
        Objects.requireNonNull(camera);Objects.requireNonNull(normalInputs);Objects.requireNonNull(queryInputs);
        if(!Float.isFinite(mcSceneSeconds)||!Float.isFinite(mcExposure)||mcExposure<0)
            throw new IllegalArgumentException("Actual MC scene time and exposure required");
        var records=batch.collectFrame(originOffset);
        frameRecords(camera,mcSceneSeconds,mcExposure,normalInputs,queryInputs,auxiliaryInputs,records);
    }
    void frameRecords(NativeSolarMcFrame camera,float mcSceneSeconds,float mcExposure,
                      NativeSolarWork39Pass.Inputs normalInputs,NativeSolarWork39Pass.Inputs queryInputs,
                      NativeSolarWork39Pass.Inputs auxiliaryInputs,java.util.List<NativeSolarWork39Render.Collected> records) {
        if(records.isEmpty()){
            queries.beginFrame(2,camera.width(),camera.height());
            return;
        }
        var normal=frameInputs(camera,mcSceneSeconds,mcExposure,normalInputs);
        var query=queryInputs==normalInputs?normal:frameInputs(camera,mcSceneSeconds,mcExposure,queryInputs);
        var auxiliary=auxiliaryInputs==null?null:frameInputs(camera,mcSceneSeconds,mcExposure,auxiliaryInputs);
        var view=new NativeSolarWork39Render.View(camera.cameraSource(),camera.sourceView(),camera.sourceProjection(),
                camera.sourceView(),camera.sourceProjection(),new float[]{0,0,1},camera.horizontalFov(),camera.aspect(),
                1.0f,Float.intBitsToFloat(0x3f266666),false,false,auxiliary!=null,0,
                camera.width(),camera.height(),normal.scalarProviders());
        // Host policy: two asynchronous query frames. These counts represent
        // this batch, not reconstructed global Destiny scene-list counters.
        int count=records.size();
        render.originalQueries1Fea80(new NativeSolarWork39Render.QueryStage(2,camera.width(),camera.height(),
                count,count,count,count),view,records);
        for(var record:records)render.originalDraw1Ee5d0(record,view,1,0,query);
        if(auxiliary!=null)for(var record:records)render.originalDraw1Ee5d0(record,view,0,4,auxiliary);
        for(var record:records)render.originalDraw1Ee5d0(record,view,0,0,normal);
    }

    /** Host values are explicitly scoped: Frame0 is one scene clock, Frame9
     * is the MC HDR exposure multiplier. Source animation channels come from
     * the owning work in NativeSolarWork39Pass, never from these scene values.
     * The normal MC pass disables the optional source colour-polynomial flag;
     * its identity coefficients therefore do not change authored RGB.
     * All three owned element rotation coefficients are serialized zero.
     */
    private NativeSolarWork39Pass.Inputs frameInputs(NativeSolarMcFrame camera,float seconds,float exposure,
                                                           NativeSolarWork39Pass.Inputs inputs) {
        var scalar=NativeRenderBindings.overlay(inputs.scalarProviders(),Map.of(
            "1:0:float",new float[]{seconds,seconds,seconds,seconds},
            "1:9:float",new float[]{exposure,exposure,exposure,exposure}));
        var vertexBuffers=NativeRenderBindings.overlay(inputs.vertexFrameBuffers(),Map.of("C_cb12",camera.flareViewConstantBuffer(8)));
        var resources=NativeRenderBindings.overlay(inputs.resourceProviders(),textures);
        return new NativeSolarWork39Pass.Inputs(scalar,vertexBuffers,inputs.pixelFrameBuffers(),resources,
                inputs.originalStateTables(),inputs.originalPassDefaults(),inputs.dynamicStates(),
                inputs.target(),inputs.math());
    }
    @Override public void close() {
        batch.clear();queryDevice.close();
    }
}
