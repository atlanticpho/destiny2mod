package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** The grenade's category7 resolution switch: source CPU151 -> B218D0 ->
 * B20480/B21570. Host quality0 selects the source two-plane format, with
 * D41C/D41F masks and D40D tiled composition. Four shader outputs alone never
 * select category19 or its unrelated volumetric history/filter pipeline.
 */
final class NativeSolarMcParticleMrtRenderer implements AutoCloseable {
    private static final float[] MASK_SIZE={16,12,1f/16,1f/12};
    private static final float[] CLEAR_ZERO={0,0,0,0}, CLEAR_BLACK={0,0,0,1}, CLEAR_WHITE={1,1,1,1};
    record Result(NativeSolarMcFrameTargets.Target scene,NativeSolarMcFrameTargets.Target distortion,
                  List<NativeSolarMcParticleCollector.Raster> post) {}
    record Fields(NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target position,
                  NativeSolarMcFrameTargets.Target parameters,float originX,float originY) {
        Map<String,Object> resources(int castOrdinal,float[] castOffsetToCommon,float scaleToCommon) {
            if(castOrdinal<0||castOffsetToCommon.length!=3)throw new IllegalArgumentException("Actual cast origin and frame ordinal required");
            var local=targets.createTarget("particle_attraction_local_"+castOrdinal,64,64,GL30.GL_RGBA32F);
            targets.compose(NativeSolarMcFrameTargets.Composition.FIELD_ORIGIN,position,parameters,null,local,castOffsetToCommon,1/scaleToCommon);
            return Map.of("1:18:texture",new NativeSolarOwnedMaterialBindings.SourceResourceView("2D",local.view().scalarKind(),local.view()),
                    "1:19:texture",new NativeSolarOwnedMaterialBindings.SourceResourceView("2D",parameters.view().scalarKind(),parameters.view()));
        }
        Map<String,float[]> scalarProviders(Map<String,float[]> original,float[] castOffsetToCommon,float scaleToCommon) {
            if(castOffsetToCommon.length!=3)throw new IllegalArgumentException("Actual cast offset required");
            float inverseSpan=(1f/128)*scaleToCommon;
            float[] local={(originX-castOffsetToCommon[0])/scaleToCommon,
                    (originY-castOffsetToCommon[1])/scaleToCommon,inverseSpan,inverseSpan};
            return NativeRenderBindings.overlay(original,Map.of("1:24:vec4",local));
        }
    }
    private static final int LOW_DEFAULTS=0x81828fd8,POST_DEFAULTS=0x81818181;
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMcSourcePass post;
    private final NativeSolarMcFrameBindings views;
    private final NativeSolarMcParticleDepth depth;
    private final NativeSolarMcWorldParticleFields worldFields;
    private final NativeSolarMcMeshRenderer.SurfaceProgram surfaceProgram;

    NativeSolarMcParticleMrtRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
                                      NativeSolarOriginalMath math) throws IOException {
        this.assets=assets;post=new NativeSolarMcSourcePass(assets,device,math);depth=new NativeSolarMcParticleDepth(device);
        views=assets.frameBindings(math);
        worldFields=new NativeSolarMcWorldParticleFields(assets,device,math);
        surfaceProgram=NativeSolarMcMeshRenderer.prepareSurfaceProgram(device);
        for(String tag:List.of("80C0D41C","80C0D41F","80C0D40D"))post.load(tag);
    }
    /** Prepare the same consumer selected by the source category at render. */
    void prepareRegisteredParticle(String material,int category,NativeSolarMcParticleRenderer.Preparation renderer)throws IOException{
        if(category!=12&&category!=15)renderer.prepareRaster(material,category==22);
    }
    /** Allocate only targets reached by this display's authored particle set.
     * Runs at viewport/resource preparation, never by playing a dummy effect. */
    void prepareTargets(NativeSolarMcFrameTargets targets,java.util.Collection<String> particles,int owners)throws IOException{
        var position=targets.createTarget("particle_attraction_position",64,64,GL30.GL_RGBA32F);
        var parameters=targets.createTarget("particle_attraction_parameters",64,64,GL30.GL_RGBA32F);
        targets.framebuffer(List.of(position,parameters),false);
        for(int i=0;i<owners;i++)targets.createTarget("particle_attraction_local_"+i,64,64,GL30.GL_RGBA32F);
        for(String tag:particles){
            var particle=assets.particle(tag);var cpu=assets.cpu(particle.requireSlot(0));
            int pass=Byte.toUnsignedInt(cpu.sourceByte(0x14E)),resolution=Byte.toUnsignedInt(cpu.sourceByte(0x151));
            String material=particle.requireSlot(24);
            switch(pass){
                case 0 -> {
                    var opaque=opaqueTargets(targets);targets.framebuffer(List.of(opaque.colour(),opaque.normal(),opaque.surface()),true);
                    targets.framebuffer(List.of(targets.scene(),targets.normals(),targets.surface(),targets.roughWorldNormals(),targets.diffuseFractionForWrite()),false);
                }
                case 7 -> {
                    if(resolution==0)targets.framebuffer(List.of(targets.scene()),true);
                    else if(resolution==1){
                        depth.prepareTargets(targets,true);
                        var low=lowTargets(targets);
                        targets.framebuffer(low,targets.createTarget("particle_quarter_raster_depth",low.getFirst().width(),low.getFirst().height(),GL30.GL_DEPTH32F_STENCIL8));
                        targets.createTarget("particle_low_mask_initial",64,39,GL30.GL_R8);
                        targets.createTarget("particle_low_mask_tiles",16,12,GL30.GL_R8);
                    }else throw new IllegalArgumentException("Unbound particle resolution group "+resolution);
                }
                case 8 -> {
                    depth.prepareTargets(targets,false);var distortion=distortionTarget(targets);
                    var raster=targets.createTarget("particle_half_raster_depth",distortion.width(),distortion.height(),GL30.GL_DEPTH32F_STENCIL8);
                    targets.framebuffer(List.of(distortion),raster);
                }
                case 17 -> worldFields.prepareTargets(targets);
                case 21 -> targets.framebuffer(List.of(targets.scene()),false);
                case 12,15,22 -> { }
                default -> throw new IllegalArgumentException("Unbound particle category "+pass);
            }
            if(pass!=12&&pass!=15&&pass!=17&&assets.stage(material,"Pixel").prepared().readsSceneColour())
                targets.createTarget("mc_particle_current_scene_colour_"+targets.scene().format(),targets.width(),targets.height(),targets.scene().format());
        }
    }
    private static NativeSolarMcFrameTargets.Target distortionTarget(NativeSolarMcFrameTargets targets){
        return targets.createTarget("particle_signed_distortion",Math.max(1,(targets.width()&0xffff)>>>1),Math.max(1,(targets.height()&0xffff)>>>1),GL11.GL_RGBA8);
    }
    private static List<NativeSolarMcFrameTargets.Target> lowTargets(NativeSolarMcFrameTargets targets){
        int w=Math.max(1,(targets.width()&0xffff)>>>2),h=Math.max(1,(targets.height()&0xffff)>>>2);
        return List.of(targets.createTarget("particle_low_colour0",w,h,GL30.GL_R11F_G11F_B10F),
                targets.createTarget("particle_low_colour1",w,h,GL30.GL_R11F_G11F_B10F),
                targets.createTarget("particle_low_alpha0",w,h,GL30.GL_R8),targets.createTarget("particle_low_alpha1",w,h,GL30.GL_R8));
    }
    /** Raster positions and the shared light-grid producer use one origin.
     * Keep native records and CPU/GPU update in cast space. Only the rigid
     * world transform and view change basis, so clip position, billboard size,
     * camera-relative varyings and original particle age remain unchanged.
     * Category21 is a screen pass and has no rigid world-position contract. */
    static Map<String,float[]> worldBuffers(Map<String,float[]> buffers,float[] shift,float[] grid,float[] view){
        float[] rigid=buffers.get("C_cb1").clone();
        for(int axis=0;axis<3;axis++)rigid[12+axis]+=shift[axis];
        return NativeRenderBindings.overlay(buffers,Map.of("C_cb1",rigid,"C_cb3",grid,"C_cb12",view));
    }
    /** 9731E0 -> 972BC0/category22 -> 3FE280 precedes 774F80 GPU
     * dispatch. Clear and publish this frame's authored field even if no
     * category22 records are active; no stale or permanently empty fallback.
     */
    Fields prepareFields(List<NativeSolarMcParticleCollector.Raster> rasters,NativeSolarMcSharedBindings.Frame shared,
                         NativeSolarMcFrameTargets targets,NativeSolarMcParticleRenderer renderer) throws IOException {
        var position=targets.createTarget("particle_attraction_position",64,64,GL30.GL_RGBA32F);
        var parameters=targets.createTarget("particle_attraction_parameters",64,64,GL30.GL_RGBA32F);
        targets.clear(position,CLEAR_ZERO);targets.clear(parameters,CLEAR_ZERO);
        var output=targets.framebuffer(List.of(position,parameters),false);
        float[] eye=shared.values().camera().cameraSource();
        var inverseView=shared.values().camera().inverseViewMatrix();
        float forwardX=-inverseView.m20(),forwardY=-inverseView.m21();
        float lengthSquared=forwardX*forwardX+forwardY*forwardY;
        if(lengthSquared>0.0001f){float length=(float)Math.sqrt(lengthSquared);forwardX/=length;forwardY/=length;}
        else{forwardX=1;forwardY=0;}
        float centerX=eye[0]+36*forwardX,centerY=eye[1]+36*forwardY;
        float topZ=eye[2]+10000;
        var view=new Matrix4f().lookAt(centerX,centerY,topZ,centerX,centerY,topZ-1,1,0,0);
        var projection=new Matrix4f().ortho(-64,64,-64,64,Float.intBitsToFloat(0x3e19999a),Float.intBitsToFloat(0x475ac000),true);
        var batch=renderer.batch();
        for(var raster:rasters)if(raster.sourcePass()==22) {
            var inputs=views.fieldInputs(raster,output,view,projection,eye,true);
            var draw=new NativeSolarMcParticleRenderer.Draw(raster.material(),inputs.vertex(),inputs.pixel(),raster.geometry(),output,
                    0x81818182,0,batch.dynamic(output,targets.depthFormat()));
            batch.add(draw);
        }
        batch.flush();
        return new Fields(targets,position,parameters,centerX+64,centerY+64);
    }
    NativeSolarMcWorldParticleFields.Water worldFields(List<NativeSolarMcParticleCollector.Raster> rasters,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
            NativeSolarMcParticleRenderer renderer)throws IOException{
        return worldFields.render(rasters,shared,targets,renderer);
    }
    @NativeRenderLayout.FrameEntry
    Result renderScene(List<NativeSolarMcParticleCollector.Raster> rasters,NativeSolarMcSharedBindings.Frame shared,
                  NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,
                  NativeSolarMcParticleRenderer renderer,NativeSolarMcFrameTargets.Target precedingDistortion) throws IOException {
        renderOpaque(rasters,shared,targets,scene,renderer);
        List<NativeSolarMcFrameTargets.Target> low=null;
        List<NativeSolarMcParticleCollector.Raster> latePost=null;
        NativeSolarMcFrameTargets.Target lowDepth=null,statistics=null;
        NativeSolarMcFrameTargets.Target distortion=precedingDistortion,distortionDepth=null,distortionSample=null;
        boolean lowPending=false;
        var batch=renderer.batch();
        for(var raster:rasters) {
            // Source category21 keeps its original shader, prepared geometry
            // and per-particle inputs until the MC hand/post phase. Category
            // identity, rather than a particular ability material, selects it.
            if(raster.sourcePass()==21) {
                if(latePost==null)latePost=new java.util.ArrayList<>();
                latePost.add(raster);continue;
            }
            // Category22 precedes GPU work. World15/17 were submitted to
            // their own actual data targets above. Category12 remains an
            // explicit depth-caster packet for an actual world recipient.
            if(raster.sourcePass()==0||raster.sourcePass()==22||raster.sourcePass()==17)continue;
            if(raster.sourcePass()==8) {
                if(lowPending){batch.flush();resolve(low,statistics,shared,targets,scene);lowPending=false;}
                if(distortion==null||distortionDepth==null)batch.flush();
                if(distortion==null) {
                    distortion=distortionTarget(targets);
                    targets.clear(distortion,CLEAR_ZERO);
                }
                if(distortionDepth==null){distortionDepth=depth.halfRaster(targets);distortionSample=depth.halfMinMax(targets);}
                submit(raster,targets.framebuffer(List.of(distortion),distortionDepth),distortionSample,
                        distortionDepth.format(),0x81828f81,0x82,batch,targets,scene);
                continue;
            }
            if(raster.sourcePass()!=7)throw new IllegalStateException("Original particle category target not assembled: "+raster.sourcePass());
            if(raster.resolutionGroup()==0) {
                if(lowPending){batch.flush();resolve(low,statistics,shared,targets,scene);lowPending=false;}
                var output=targets.framebuffer(List.of(scene),true);
                //The owned source resolves to depth64 or15. Both are
                //read-only LEQUAL in this forward-depth MC view;64 additionally
                //requires Destiny stencil classification bit4. MC has no such
                //classification provider, so select15 explicitly, as for the
                //owned translucent models, instead of relying on a zero stencil.
                int mcOverride=(raster.passOverride()&0xffff00ff)|0x00008f00;
                submit(raster,output,targets.hardwareDepth(),targets.depthFormat(),raster.passDefaults(),mcOverride,batch,targets,scene);
            } else {
                if(!lowPending)batch.flush();
                if(low==null) {
                    low=lowTargets(targets);
                    lowDepth=depth.quarterRaster(targets);statistics=depth.reduce(targets);
                }
                if(!lowPending) {
                    targets.clear(low.get(0),CLEAR_BLACK);targets.clear(low.get(1),CLEAR_BLACK);
                    targets.clear(low.get(2),CLEAR_WHITE);targets.clear(low.get(3),CLEAR_WHITE);lowPending=true;
                }
                submit(raster,targets.framebuffer(low,lowDepth),statistics,lowDepth.format(),LOW_DEFAULTS,raster.passOverride(),batch,targets,scene);
            }
        }
        batch.flush();
        if(lowPending)resolve(low,statistics,shared,targets,scene);
        return new Result(scene,distortion,latePost==null?List.of():latePost);
    }
    private void renderOpaque(List<NativeSolarMcParticleCollector.Raster> rasters,NativeSolarMcSharedBindings.Frame shared,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,NativeSolarMcParticleRenderer renderer)throws IOException{
        var batch=renderer.batch();
        NativeSolarMcMeshRenderer.Opaque source=null;
        for(var raster:rasters)if(raster.sourcePass()==0){
            if(source==null){
                source=opaqueTargets(targets);
                targets.clear(source.colour(),CLEAR_ZERO);targets.clear(source.normal(),CLEAR_ZERO);targets.clear(source.surface(),CLEAR_ZERO);
            }
            // 97E170 main category0: retain source material states and depth
            // writes. As for source meshes, MC replaces only the unavailable
            // native stencil classification (8 -> 2), not the material pass.
            submit(raster,targets.framebuffer(List.of(source.colour(),source.normal(),source.surface()),true),
                    targets.hardwareDepth(),targets.depthFormat(),0x81828881,0x00008200,batch,targets,scene);
        }
        batch.flush();
        if(source!=null){
            targets.refreshRasterDepth(shared.values().camera());
            NativeSolarMcMeshRenderer.composeSurface(surfaceProgram,targets,scene,source,true,true);
        }
    }
    private static NativeSolarMcMeshRenderer.Opaque opaqueTargets(NativeSolarMcFrameTargets targets){
        int w=targets.width(),h=targets.height();
        var colour=targets.createTarget("particle_opaque_colour",w,h,GL30.GL_RGBA16F);
        var normal=targets.createTarget("particle_opaque_normal",w,h,GL30.GL_RGBA16F);
        var surface=targets.createTarget("particle_opaque_surface",w,h,GL11.GL_RGBA8);
        // Encoded normal is the exact raster coverage; no invented mask pass.
        return new NativeSolarMcMeshRenderer.Opaque(colour,normal,surface,normal);
    }
    void renderPost(List<NativeSolarMcParticleCollector.Raster> rasters,NativeSolarMcFrameTargets targets,
                    NativeSolarMcFrameTargets.Target scene,NativeSolarMcParticleRenderer renderer)throws IOException {
        if(rasters.isEmpty())return;
        var output=targets.framebuffer(List.of(scene),false);
        var batch=renderer.batch();
        for(var raster:rasters) {
            if(raster.sourcePass()!=21)throw new IllegalArgumentException("Original category21 post particle required");
            var pair=inputs(raster,output,targets.hardwareDepth());
            var vertex=pair.vertex();var pixel=pair.pixel();
            // Retain the inherited explicit MC post environment tuple. With
            // its disabled w control, both original C34295 and Fists E6A7
            // select the unmodified brightness rather than polynomial output.
            // Material states remain original. MC has no world DSV here;
            // the native inherited depth index remains unresolved.
            var draw=new NativeSolarMcParticleRenderer.Draw(raster.material(),vertex,pixel,raster.geometry(),output,
                    POST_DEFAULTS,0x00008100,batch.dynamic(output,targets.depthFormat()));
            batch.add(draw);
        }
        batch.flush();
    }
    private void submit(NativeSolarMcParticleCollector.Raster source,NativeSolarMaterialGl.Framebuffer output,
                        NativeSolarMcFrameTargets.Target sampledDepth,int depthFormat,int defaults,int override,
                        NativeSolarMcParticleRenderer.Batch batch,NativeSolarMcFrameTargets targets,
                        NativeSolarMcFrameTargets.Target actualScene) throws IOException {
        var pair=inputs(source,output,sampledDepth);
        var vertex=pair.vertex();var pixel=pair.pixel();
        if(assets.stage(source.material(),"Pixel").prepared().readsSceneColour()){
            batch.flush();
            pixel=currentSceneColour(pixel,output,targets,actualScene);
        }
        var draw=new NativeSolarMcParticleRenderer.Draw(source.material(),vertex,pixel,source.geometry(),output,defaults,
                override,batch.dynamic(output,depthFormat));
        batch.add(draw);
    }
    private NativeSolarMcParticleRenderer.Inputs currentSceneColour(
            NativeSolarMcParticleRenderer.Inputs source,NativeSolarMaterialGl.Framebuffer output,
            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target actualScene)throws IOException {
        // A refresh occurs immediately before every actual consumer draw,
        // after prior resolution flushes. Reuse storage, never old frame data.
        var snapshot=targets.createTarget("mc_particle_current_scene_colour_"+actualScene.format(),
                actualScene.width(),actualScene.height(),actualScene.format());
        int texture=snapshot.view().texture();
        var colors=output.colors();
        boolean aliasesOutput=false;
        for(int i=0;i<colors.size();i++)if(colors.get(i).actualView().texture()==texture){aliasesOutput=true;break;}
        if(texture==actualScene.view().texture()||aliasesOutput
                ||output.depth()!=null&&output.depth().actualView().texture()==texture)
            throw new IllegalStateException("Actual scene colour snapshot aliases its source or draw output");
        targets.copy(actualScene,snapshot);
        var actualView=new NativeSolarOwnedMaterialBindings.SourceResourceView("2D",snapshot.view().scalarKind(),snapshot.view());
        var resources=NativeRenderBindings.overlay(source.resources(),Map.of("40:12:texture",actualView,"frame:Pixel:t23",actualView));
        return new NativeSolarMcParticleRenderer.Inputs(source.scalars(),source.buffers(),resources,source.materialBuffer());
    }
    private record PassInputs(NativeSolarMcParticleRenderer.Inputs vertex,NativeSolarMcParticleRenderer.Inputs pixel){}
    private PassInputs inputs(NativeSolarMcParticleCollector.Raster source,NativeSolarMaterialGl.Framebuffer output,
                              NativeSolarMcFrameTargets.Target sampledDepth){
        var vertex=source.vertex();var pixel=source.pixel();
        int w=output.originalWidth(),h=output.originalHeight();
        var vertexView=resize(vertex.scalars(),w,h);
        // A different stage provider (e.g. a post effect) must keep its own overrides.
        var pixelView=pixel.scalars()==vertex.scalars()?vertexView:resize(pixel.scalars(),w,h);
        var depthView=new NativeSolarOwnedMaterialBindings.SourceResourceView("2D",sampledDepth.view().scalarKind(),sampledDepth.view());
        var depth=Map.<String,Object>of("3:15:texture",depthView,"frame:Pixel:t10",depthView);
        var vs=NativeRenderBindings.overlay(vertex.resources(),depth);
        var ps=pixel.resources()==vertex.resources()?vs:NativeRenderBindings.overlay(pixel.resources(),depth);
        return new PassInputs(withView(vertex,vertexView,true,vs),withView(pixel,pixelView,false,ps));
    }
    private NativeSolarMcFrameBindings.Viewport resize(Map<String,float[]> scalars,int width,int height){
        return scalars.get("2:0:float")[0]==width&&scalars.get("2:1:float")[0]==height
                ?null:views.viewport(scalars,width,height);
    }
    private static NativeSolarMcParticleRenderer.Inputs withView(NativeSolarMcParticleRenderer.Inputs source,
            NativeSolarMcFrameBindings.Viewport view,boolean vertex,Map<String,Object> resources) {
        // Retain original Generic26, object27 and all material-specific buffers.
        if(view==null)return new NativeSolarMcParticleRenderer.Inputs(source.scalars(),source.buffers(),resources,source.materialBuffer());
        return view.apply(source,vertex,resources);
    }
    private void resolve(List<NativeSolarMcFrameTargets.Target> low,NativeSolarMcFrameTargets.Target statistics,
                         NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,
                         NativeSolarMcFrameTargets.Target scene) {
        // These are source logical descriptors, not screen-relative sizes.
        var first=targets.createTarget("particle_low_mask_initial",64,39,GL30.GL_R8);
        var mask=targets.createTarget("particle_low_mask_tiles",16,12,GL30.GL_R8);
        Map<String,Object> resources=new HashMap<>(10);
        var inputs=NativeRenderBindings.duringBind(shared.resources(),resources);
        Map<String,float[]> values=new HashMap<>();var lowSize=dimensions(low.get(0));values.put("38:6:vec4",lowSize);
        NativeSolarMcFrameTargets.put(resources,"38:0:texture",low.get(0));
        NativeSolarMcFrameTargets.put(resources,"38:1:texture",low.get(2));
        post.draw("80C0D41C",shared.values(),targets,first.framebuffer(),values,inputs,POST_DEFAULTS,0x81818181);
        values.put("38:6:vec4",dimensions(first));NativeSolarMcFrameTargets.put(resources,"38:0:texture",first);
        post.draw("80C0D41F",shared.values(),targets,mask.framebuffer(),values,inputs,POST_DEFAULTS,0x81818181);
        // B205F0 removes temporary view/depth overrides before group0 output.
        // t0 samples full raw MC depth; t5 samples quarter depth statistics.
        NativeSolarMcFrameTargets.put(resources,"3:15:texture",targets.hardwareDepth());
        NativeSolarMcFrameTargets.put(resources,"38:0:texture",low.get(0));
        NativeSolarMcFrameTargets.put(resources,"38:1:texture",low.get(1));
        NativeSolarMcFrameTargets.put(resources,"38:2:texture",mask);
        NativeSolarMcFrameTargets.put(resources,"38:3:texture",statistics);
        NativeSolarMcFrameTargets.put(resources,"38:4:texture",low.get(2));
        NativeSolarMcFrameTargets.put(resources,"38:5:texture",low.get(3));
        values.put("38:5:vec4",dimensions(scene));
        values.put("38:6:vec4",lowSize);values.put("38:7:vec4",lowSize);
        values.put("38:10:vec4",lowSize);values.put("38:11:vec4",lowSize);
        values.put("38:8:vec4",MASK_SIZE);
        values.put("38:9:vec4",dimensions(statistics));values.put("38:12:vec4",CLEAR_WHITE);
        post.drawOriginal("80C0D40D",shared.values(),targets,scene.framebuffer(),values,inputs,POST_DEFAULTS,
                0x81818185,GL11.GL_TRIANGLES,0x480);
    }
    private static float[] dimensions(NativeSolarMcFrameTargets.Target target) {
        return new float[]{target.width(),target.height(),1f/target.width(),1f/target.height()};
    }
    @Override public void close(){depth.close();}
}
