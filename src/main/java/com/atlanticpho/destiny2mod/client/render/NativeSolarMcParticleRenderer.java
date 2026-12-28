package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonElement;

import com.google.gson.JsonObject;

import java.io.IOException;

import java.util.ArrayList;

import java.util.LinkedHashMap;

import java.util.List;

import java.util.Map;

import java.util.Objects;

import org.lwjgl.opengl.GL11;

import org.lwjgl.opengl.GL15;

import org.lwjgl.opengl.GL20;

import org.lwjgl.opengl.GL30;

import org.lwjgl.opengl.GL33;

import org.lwjgl.opengl.GL41;
import org.lwjgl.opengl.GL43;

/** Concrete shared-device sink for complete particle frames. Source CPU,

 * birth/update/prepare commands and raster geometry remain distinct. MC owns

 * buffer/VAO identities; this renderer never requires original engine pools.

 * A missing consumed binding or stream rejects the frame, not a particle layer.

 */

final class NativeSolarMcParticleRenderer implements AutoCloseable {

    record Inputs(Map<String,float[]> scalars,Map<String,float[]> buffers,Map<String,Object> resources,

                  NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer materialBuffer) {

        Inputs {scalars=NativeRenderBindings.snapshot(scalars);buffers=NativeRenderBindings.snapshot(buffers);resources=NativeRenderBindings.snapshot(resources);Objects.requireNonNull(materialBuffer);}

    }

    record Vertex(String semantic,int sourceBuffer,int components,int glType,boolean normalized,

                  int stride,long offset,int divisor,boolean integer) {

        Vertex {if(semantic==null||sourceBuffer<=0||components<1||components>4||stride<0||offset<0||divisor<0)throw new IllegalArgumentException("Complete actual particle vertex stream required");}

    }

    record Geometry(List<Vertex> vertices,int mode,int first,int count,int instances,

                    Integer indexBuffer,Integer indexType,long indexOffset,int baseVertex) {

        Geometry {vertices=List.copyOf(vertices);if(count<0||instances<1||first<0||indexOffset<0||(indexBuffer==null)!=(indexType==null))throw new IllegalArgumentException("Original particle draw arguments required");}

    }

    record Draw(String material,Inputs vertex,Inputs pixel,Geometry geometry,

                NativeSolarMaterialGl.Framebuffer targets,int passDefaults,int passOverride,

                NativeSolarGlRenderStates.SourceDynamic dynamic) {}

    record Frame(List<NativeSolarParticleGpuOrder.BoundCommand> GPUCommands,

                 Map<Integer,NativeSolarMaterialGl.OriginalBufferLookup> GPUViews,

                 List<NativeSolarOwnedParticleRuntime.Dispatch> prepares,List<Draw> draws) {

        Frame {GPUCommands=List.copyOf(GPUCommands);GPUViews=Map.copyOf(GPUViews);prepares=List.copyOf(prepares);draws=List.copyOf(draws);}

    }

    private final NativeSolarSourceAssets assets;

    private final NativeSolarMaterialGl device;

    private final NativeSolarOriginalMath math;

    private final NativeSolarGlRenderStates.Prepared renderStates;

    private final Map<String,NativeSolarMaterialGl.StageProgram> computes=new LinkedHashMap<>();

    private record RasterKey(String material,boolean fieldTransport) {}

    private final Map<String,NativeSolarMaterialGl.RasterPipeline> surfaces=new LinkedHashMap<>();
    private final Map<String,NativeSolarMaterialGl.RasterPipeline> fields=new LinkedHashMap<>();

    private Map<String,NativeSolarMaterialGl.RasterPipeline> pipelines(boolean fieldTransport) {
        return fieldTransport ? fields : surfaces;
    }

    // Format belongs to the shared VAO, the actual buffer belongs to the
    // current particle instance. Never cache references to instance streams.
    private static final class AttributeBinding {
        final String semantic;
        final int location;
        int components,type,divisor;
        boolean integer,normalized;
        AttributeBinding(String semantic,int location){this.semantic=semantic;this.location=location;}
        void attach(Vertex v){
            if(components==0)GL20.glEnableVertexAttribArray(location);
            if(components!=v.components()||type!=v.glType()||integer!=v.integer()||normalized!=v.normalized()){
                if(v.integer())GL43.glVertexAttribIFormat(location,v.components(),v.glType(),0);
                else GL43.glVertexAttribFormat(location,v.components(),v.glType(),v.normalized(),0);
                components=v.components();type=v.glType();integer=v.integer();normalized=v.normalized();
            }
            if(divisor!=v.divisor()){
                GL43.glVertexBindingDivisor(location,v.divisor());
                divisor=v.divisor();
            }
            // Legacy pointer stride zero means tightly packed. Preserve GL's
            // packed type rules when a stream omits an explicit byte stride.
            if(v.stride()==0){
                GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,v.sourceBuffer());
                if(integer)GL30.glVertexAttribIPointer(location,components,type,0,v.offset());
                else GL20.glVertexAttribPointer(location,components,type,normalized,0,v.offset());
            }else GL43.glBindVertexBuffer(location,v.sourceBuffer(),v.offset(),v.stride());
        }
    }
    private record VertexLayout(int vao,List<AttributeBinding> inputs) {}
    private final Map<Integer,VertexLayout> vertexLayouts=new LinkedHashMap<>();

    private NativeSolarMcParticleRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,NativeSolarOriginalMath math) throws IOException {

        this.assets=Objects.requireNonNull(assets);this.device=Objects.requireNonNull(device);this.math=Objects.requireNonNull(math);

        renderStates=assets.renderStates();

    }

    static NativeSolarMcParticleRenderer create(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,NativeSolarOriginalMath math) throws IOException {

        return new NativeSolarMcParticleRenderer(assets,device,math);

    }

    /** One ordered batch per target span, never shared between frames. Scene
     * reads and MRT resolves explicitly drain it before touching the target. */
    final class Batch {
        private final List<Draw> draws=new ArrayList<>();
        private final List<NativeSolarMaterialGl.RasterPipeline> pipelines=new ArrayList<>();
        private int units,buffers,images,cursor;
        private NativeSolarOwnedMaterialBindings.BoundStage nextVertex,nextPixel;
        private NativeSolarRenderStates.Indices applied;
        private NativeSolarGlRenderStates.SourceDynamic dynamic;
        NativeSolarGlRenderStates.SourceDynamic dynamic(NativeSolarMaterialGl.Framebuffer output,int depthFormat){
            if(!draws.isEmpty()&&draws.getLast().targets()==output&&draws.getLast().dynamic().actualDepthViewFormat()==depthFormat)
                return draws.getLast().dynamic();
            return NativeSolarMcSourcePass.dynamic(output,depthFormat);
        }
        void add(Draw draw)throws IOException{
            if(!draws.isEmpty()&&draws.getFirst().targets()!=draw.targets())flush();
            var pipe=raster(draw.material(),fieldTransport(draw));
            draws.add(draw);pipelines.add(pipe);
            units=Math.max(units,pipe.units());
            buffers=Math.max(buffers,pipe.buffers());
            images=Math.max(images,pipe.images());
        }
        void flush()throws IOException{
            if(draws.isEmpty())return;

            boolean nested=drawing;
            drawing=true;
            try(var scope=new NativeSolarGlScope(units,buffers,images)){
                for(cursor=0;cursor<draws.size();cursor++)
                    drawImmediate(draws.get(cursor),nested,pipelines.get(cursor),this);
            }finally{
                draws.clear();pipelines.clear();units=buffers=images=0;
                applied=null;dynamic=null;nextVertex=nextPixel=null;drawing=nested;
            }
        }
    }
    Batch batch(){return new Batch();}

    void render(Draw draw) throws IOException {

        var pipeline=raster(draw.material(),fieldTransport(draw));
        try(var scope=pipeline.drawScope()){draw(draw,pipeline);}
    }

    void render(Frame frame) throws IOException {

        Objects.requireNonNull(frame);
        if(frame.GPUCommands().isEmpty()&&frame.prepares().isEmpty()&&frame.draws().isEmpty())return;

        for(var prepare:frame.prepares())if(!computes.containsKey(prepare.source().material()))throw new IllegalArgumentException("Original prepare program not loaded");

        try(var scope=device.beginCompleteSourceScope()) {

            device.executeOriginalParticleFrame(frame.GPUCommands(),computes,frame.GPUViews());

            for(var prepare:frame.prepares())device.dispatch(computes.get(prepare.source().material()),prepare);

            for(Draw draw:frame.draws())draw(draw,raster(draw.material(),fieldTransport(draw)));

        }

    }

    // prepareFields publishes this only for original source category22.

    private static boolean fieldTransport(Draw draw) {

        return draw.pixel().resources().containsKey("mc:field_output_shift");

    }

    // Render only consumes the program installed by its particle or projection owner.
    private NativeSolarMaterialGl.RasterPipeline raster(String material,boolean fieldTransport) {
        var pipeline=pipelines(fieldTransport).get(material);
        if(pipeline==null)throw new IllegalStateException("Missing prepared particle raster "+material+" field="+fieldTransport);
        return pipeline;
    }

    void prepareRaster(String material,boolean fieldTransport) throws IOException {
        var registry=pipelines(fieldTransport);
        if(registry.containsKey(material))return;

        var vertex=assets.stageText(material,"Vertex");var pixel=assets.stageText(material,"Pixel");

        var result=fieldTransport?device.createFieldRaster(vertex,pixel):device.createRaster(vertex,pixel);int program=result.vertex().program();
        if(!vertexLayouts.containsKey(program)){
            var linked=new ArrayList<AttributeBinding>();
            for(var input:assets.stage(material,"Vertex").vertexInputs()){
                int location=GL20.glGetAttribLocation(program,"Attribute_"+input.semantic());
                if(location<0)continue; // The linked variant can optimize out an authored input.
                linked.add(new AttributeBinding(input.semantic(),location));
            }
            vertexLayouts.put(program,new VertexLayout(GL30.glGenVertexArrays(),List.copyOf(linked)));
        }
        assets.materialTextureProviders(device,assets.stage(material,"Vertex"));
        assets.materialTextureProviders(device,assets.stage(material,"Pixel"));
        registry.put(material,result);
    }

    final class Preparation implements AutoCloseable {
        private final NativeSolarMaterialGl.LinkBatch links=device.new LinkBatch();
        private final java.util.Set<String> computeMaterials=new java.util.LinkedHashSet<>();
        private final java.util.Set<RasterKey> rasterMaterials=new java.util.LinkedHashSet<>();

        void prepareCompute(String material)throws IOException {
            if(!computes.containsKey(material)&&computeMaterials.add(material))
                links.compute(assets.stageText(material,"Compute"));
        }
        void prepareRaster(String material,boolean fieldTransport)throws IOException{
            var key=new RasterKey(material,fieldTransport);
            if(!pipelines(fieldTransport).containsKey(material)&&rasterMaterials.add(key))
                links.raster(assets.stageText(material,"Vertex"),assets.stageText(material,"Pixel"),fieldTransport);
        }
        void finish()throws IOException{
            links.finish();
            for(var material:computeMaterials)NativeSolarMcParticleRenderer.this.prepareCompute(material);
            for(var key:rasterMaterials)NativeSolarMcParticleRenderer.this.prepareRaster(key.material(),key.fieldTransport());
        }
        @Override public void close(){links.close();}
    }

    private void prepareCompute(String material)throws IOException {
        if(computes.containsKey(material))return;
        var source=assets.stage(material,"Compute");
        var program=device.createCompute(assets.stageText(material,"Compute"));
        assets.materialTextureProviders(device,source);
        computes.put(material,program);
    }
    void prepareRaster(String material) throws IOException {prepareRaster(material,false);}

    private NativeSolarOwnedMaterialBindings.BoundStage bind(String material,String stage,Inputs actual,
            NativeSolarOwnedMaterialBindings.RasterRows scratch) throws IOException {

        var source=assets.stage(material,stage);
        var resources=NativeRenderBindings.duringBind(actual.resources(),assets.particleTextures(source));

        return NativeSolarOwnedMaterialBindings.bindRasterInputs(source.prepared(),

            assets.materialScalarProviders(source,actual.scalars()),actual.buffers(),resources,math,actual.materialBuffer(),scratch);

    }

    private final NativeSolarOwnedMaterialBindings.RasterRows vertexRows=new NativeSolarOwnedMaterialBindings.RasterRows();
    private final NativeSolarOwnedMaterialBindings.RasterRows pixelRows=new NativeSolarOwnedMaterialBindings.RasterRows();
    private boolean drawing;

    private void draw(Draw draw,NativeSolarMaterialGl.RasterPipeline pipeline) throws IOException {
        boolean nested=drawing;
        drawing=true;
        try{drawImmediate(draw,nested,pipeline,null);}finally{drawing=nested;}
    }

    private void drawImmediate(Draw draw,boolean nested,NativeSolarMaterialGl.RasterPipeline pipeline,Batch batch) throws IOException {

        var source=assets.stage(draw.material(),"Pixel");

        var selected=NativeSolarRenderStates.resolve(draw.passDefaults(),source.renderStateSelectors(),draw.passOverride());

        if(batch==null||!selected.equals(batch.applied)||draw.dynamic()!=batch.dynamic){
            device.applyOriginalRenderStates(renderStates,selected,draw.dynamic());
            if(batch!=null){batch.applied=selected;batch.dynamic=draw.dynamic();}
        }

        var vertex=batch!=null&&batch.nextVertex!=null?batch.nextVertex:bind(draw.material(),"Vertex",draw.vertex(),nested?null:vertexRows);
        var pixel=batch!=null&&batch.nextPixel!=null?batch.nextPixel:bind(draw.material(),"Pixel",draw.pixel(),nested?null:pixelRows);
        if(batch!=null)batch.nextVertex=batch.nextPixel=null;

        Geometry geometry=draw.geometry();
        int instances=geometry.instances();
        if(batch!=null&&batch.cursor+1<batch.draws.size()&&pipeline.buffers()==0&&pipeline.images()==0
                &&pipeline.vertex().source().wrapper().instanceLocal&&pipeline.pixel().source().wrapper().instanceLocal){
            while(batch.cursor+1<batch.draws.size()){
                var next=batch.draws.get(batch.cursor+1);
                if(batch.pipelines.get(batch.cursor+1)!=pipeline||!adjacent(draw,next,instances))break;
                var nextVertex=bind(next.material(),"Vertex",next.vertex(),null);
                if(!sameBindings(vertex,nextVertex)){batch.nextVertex=nextVertex;break;}
                var nextPixel=bind(next.material(),"Pixel",next.pixel(),null);
                if(!sameBindings(pixel,nextPixel)){batch.nextVertex=nextVertex;batch.nextPixel=nextPixel;break;}
                instances=Math.addExact(instances,next.geometry().instances());
                batch.cursor++;
            }
        }
        device.bindRaster(pipeline,vertex,pixel);

        device.solarSparkWidth(((Number)draw.vertex().resources().getOrDefault("mc:solar_spark_width",1f)).floatValue());

        device.squallLayer(draw.pixel().resources());
        device.fieldOriginShift((float[])draw.pixel().resources().get("mc:field_output_shift"));

        device.thermiteParticleGrade((float[])draw.pixel().resources().get("mc:thermite_particle_grade"));

        int vao=vertexArray(pipeline,geometry);

        try {

            device.beforeMcVertexReads(geometry.vertices(),geometry.indexBuffer());

            if(geometry.indexBuffer()==null)device.drawArrays(vao,draw.targets(),geometry.mode(),geometry.first(),geometry.count(),instances);

            else device.drawOriginalIndexed(vao,draw.targets(),geometry.mode(),geometry.count(),geometry.indexType(),geometry.indexOffset(),geometry.baseVertex(),instances);

        }finally{releaseStreams(vertexLayouts.get(pipeline.vertex().program()),geometry.indexBuffer()!=null);}

    }

    static boolean adjacent(Draw a,Draw b,int count){
        if(!a.material().equals(b.material())||a.targets()!=b.targets()||a.passDefaults()!=b.passDefaults()
                ||a.passOverride()!=b.passOverride()||a.dynamic()!=b.dynamic())return false;
        Geometry x=a.geometry(),y=b.geometry();
        if(x.mode()!=y.mode()||x.first()!=y.first()||x.count()!=y.count()||!Objects.equals(x.indexBuffer(),y.indexBuffer())
                ||!Objects.equals(x.indexType(),y.indexType())||x.indexOffset()!=y.indexOffset()||x.baseVertex()!=y.baseVertex()
                ||x.vertices().size()!=y.vertices().size())return false;
        boolean stream=false;
        for(int i=0;i<x.vertices().size();i++){
            var v=x.vertices().get(i);var w=y.vertices().get(i);
            if(v.divisor()==0){if(!v.equals(w))return false;continue;}
            if(v.divisor()!=1||w.divisor()!=1||v.stride()==0||v.stride()!=w.stride()||v.sourceBuffer()!=w.sourceBuffer()
                    ||v.offset()+(long)count*v.stride()!=w.offset()||!v.semantic().equals(w.semantic())
                    ||v.components()!=w.components()||v.glType()!=w.glType()||v.normalized()!=w.normalized()||v.integer()!=w.integer())return false;
            stream=true;
        }
        return stream&&Objects.equals(a.vertex().resources().get("mc:solar_spark_width"),b.vertex().resources().get("mc:solar_spark_width"))
                &&a.pixel().resources().get("mc:squall_layer")==b.pixel().resources().get("mc:squall_layer")
                &&a.pixel().resources().get("mc:field_output_shift")==b.pixel().resources().get("mc:field_output_shift")
                &&a.pixel().resources().get("mc:thermite_particle_grade")==b.pixel().resources().get("mc:thermite_particle_grade");
    }

    private static boolean sameBindings(NativeSolarOwnedMaterialBindings.BoundStage a,NativeSolarOwnedMaterialBindings.BoundStage b){
        var x=a.originalResourceBindOrder();var y=b.originalResourceBindOrder();
        if(x.size()!=y.size())return false;
        for(int i=0;i<x.size();i++){
            var l=x.get(i);var r=y.get(i);
            if(l.sourceResource()!=r.sourceResource()||l.slot()!=r.slot()||!l.kind().equals(r.kind())||l.encodedStage()!=r.encodedStage())return false;
        }
        var left=a.constantBuffersForUpload();var right=b.constantBuffersForUpload();
        if(left.size()!=right.size())return false;
        for(var e:left.entrySet()){
            float[] l=e.getValue(),r=right.get(e.getKey());
            if(l==r)continue;
            if(r==null||l.length!=r.length)return false;
            for(int i=0;i<l.length;i++)if(Float.floatToRawIntBits(l[i])!=Float.floatToRawIntBits(r[i]))return false;
        }
        return true;
    }

    private int vertexArray(NativeSolarMaterialGl.RasterPipeline pipeline,Geometry geometry) {

        var layout=vertexLayouts.get(pipeline.vertex().program());
        if(layout.inputs().isEmpty()&&geometry.indexBuffer()==null)return layout.vao();
        // The surrounding GL scope restores the previous VAO and array buffer.
        GL30.glBindVertexArray(layout.vao());
        try {
            for(var input:layout.inputs()){
                Vertex attribute=null;
                for(int i=0;i<geometry.vertices().size();i++){
                    var v=geometry.vertices().get(i);
                    if(v.semantic().equals(input.semantic)){attribute=v;break;}
                }
                if(attribute==null)throw new IllegalArgumentException("Consumed original vertex semantic missing: "+input.semantic);
                input.attach(attribute);
            }
            if(geometry.indexBuffer()!=null)GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER,geometry.indexBuffer());
            return layout.vao();
        }catch(RuntimeException error){releaseStreams(layout,geometry.indexBuffer()!=null);throw error;}
    }

    // Geometry owns its buffers. Release their references from the reusable VAO
    // when the draw ends, including when a cast or world retires its buffers.
    private static void releaseStreams(VertexLayout layout,boolean indexed){
        if(layout.inputs().isEmpty()&&!indexed)return;
        GL30.glBindVertexArray(layout.vao());
        for(var input:layout.inputs())GL43.glBindVertexBuffer(input.location,0,0L,0);
        if(indexed)GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER,0);
        GL30.glBindVertexArray(0);
    }
    @Override public void close(){for(var layout:vertexLayouts.values())GL30.glDeleteVertexArrays(layout.vao());vertexLayouts.clear();}

}

