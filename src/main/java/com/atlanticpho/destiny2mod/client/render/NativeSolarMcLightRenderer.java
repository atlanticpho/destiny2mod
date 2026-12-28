package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL41;
import org.lwjgl.opengl.GL42;
import org.lwjgl.opengl.GL44;

/** Complete MC device path for this grenade's authored lights. The original
 * raster and Compute programs share one light snapshot; three uint grids are
 * accumulated, cascade-blended and encoded by the original D1F5/D1F1 shaders.
 * Host adaptation is limited to camera/grid allocation, surface reconstruction
 * and full-screen volume coverage. No native renderer registry is reproduced.
 * Construction and drawing remain behind the whole-skill admission gate.
 */
final class NativeSolarMcLightRenderer implements AutoCloseable {
    private static final float[] CLEAR_FLOAT=new float[4];
    private static final int[] CLEAR_UINT=new int[4];
    interface GridView {
        List<NativeSolarMaterialGl.TextureView> grids();
        float[] gridConstantBuffer();
        ByteBuffer probe96();
    }
    /** One immutable source-light sample and one accumulated/resolved grid.
     * Raster submission may consume an updated MC surface without repeating
     * source clocks, grid accumulation or cascade resolve. */
    record GridResult(NativeSolarMcLightFrame.Frame lights,List<NativeSolarMaterialGl.TextureView> grids,
                      ByteBuffer probe96,int width,int height) implements GridView {
        GridResult {
            probe96=probe96.asReadOnlyBuffer().order(java.nio.ByteOrder.LITTLE_ENDIAN);
        }
        @Override public ByteBuffer probe96(){return probe96.asReadOnlyBuffer().order(java.nio.ByteOrder.LITTLE_ENDIAN);}
        boolean hasLights(){return !lights.lights().isEmpty();}
        public float[] gridConstantBuffer(){return lights.gridConstantBuffer();}
    }
    record Result(NativeSolarMcFrameTargets.Target diffuse,NativeSolarMcFrameTargets.Target specular) {}
    private record Raster(NativeSolarMaterialGl.RasterPipeline pipeline,NativeSolarSourceAssets.Stage vertex,
                          NativeSolarSourceAssets.Stage pixel,int selectors) {}
    private final NativeSolarMaterialGl device;
    private final NativeSolarOriginalMath math;
    private final NativeSolarMcLightFrame collector;
    private final Map<String,Raster> rasterPrograms=new LinkedHashMap<>();
    private final Map<String,NativeSolarMaterialGl.StageProgram> computePrograms=new LinkedHashMap<>();
    private final Map<String,NativeSolarSourceAssets.Stage> computeSources=new LinkedHashMap<>();
    private final Map<String,NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer> materialBuffers=new HashMap<>();
    private final Map<String,Object> sourceTextures=new HashMap<>();
    private final NativeSolarLightGridFrame.Views gridViews;
    private final NativeSolarMcSceneLight sceneLight;
    private boolean floatingGridsAreEmpty;
    private final NativeSolarGlRenderStates.Prepared states;
    private final int rasterVao,rasterBuffer,probeProgram;
    private boolean closed;

    NativeSolarMcLightRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
                               NativeSolarOriginalMath math,NativeSolarFloatMath actorMath,Map<Integer,NativeSolarMcLightFrame.Definition> definitions) throws IOException {
        this(assets,device,math,actorMath,definitions,true);
    }
    NativeSolarMcLightRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
                               NativeSolarOriginalMath math,NativeSolarFloatMath actorMath,
                               Map<Integer,NativeSolarMcLightFrame.Definition> definitions,boolean worldIrradiance) throws IOException {
        this.device=Objects.requireNonNull(device);this.math=Objects.requireNonNull(math);
        collector=new NativeSolarMcLightFrame(assets,math,actorMath,definitions);states=assets.renderStates();
        // The original scene ambient pass is outside the skill. The shared MC
        // lightmap bridge supplies its host equivalent after owned-light resolve.
        var pipeline=assets.sceneData("lightGridPipeline");
        if(pipeline.get("item").getAsLong()!=2216698406L)
            throw new IOException("Light grid contract belongs to another skill");
        assets.sceneData("lightGridScope");
        // The caller supplies the actual resource dependency set. Re-scanning
        // every ability here both duplicated preparation and omitted scene
        // lights which are not Work33 instances.
        for(var definition:definitions.values()) {
            String raster=definition.vertex().material(),compute=definition.compute().material();
            if(!rasterPrograms.containsKey(raster)) {
                var vertex=definition.vertex();var pixel=definition.pixel();
                requireTwoTargets(pixel);int selectors=stateWord(pixel);
                if(stateWord(vertex)!=selectors)throw new IOException("Owned light stage states differ");
                rasterPrograms.put(raster,new Raster(device.createRaster(assets.stageText(raster,"Vertex"),
                        assets.stageText(raster,"Pixel")),vertex,pixel,selectors));
                sourceTextures.putAll(assets.materialTextureProviders(device,vertex));
                sourceTextures.putAll(assets.materialTextureProviders(device,pixel));
            }
            addCompute(assets,compute);
        }
        addCompute(assets,"80C0D1F5");addCompute(assets,"80C0D1F1");
        gridViews=allocateGrids();
        sceneLight=worldIrradiance?new NativeSolarMcSceneLight(device):null;
        // Original VS only transforms POSITION0. This host triangle covers the
        //same viewport; authored PS attenuation supplies the light boundary.
        rasterVao=GL30.glGenVertexArrays();rasterBuffer=GL15.glGenBuffers();
        int previousVao=GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int previousArray=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        try {
            GL30.glBindVertexArray(rasterVao);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,rasterBuffer);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER,new float[]{-1,-1,0.5f,3,-1,0.5f,-1,3,0.5f},GL15.GL_STATIC_DRAW);
            GL20.glEnableVertexAttribArray(0);GL20.glVertexAttribPointer(0,3,GL11.GL_FLOAT,false,12,0L);
        } finally {GL30.glBindVertexArray(previousVao);GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,previousArray);}
        probeProgram=device.hostRasterProgram(PROBE_VERTEX,PROBE_PIXEL);
    }

    /** Called inside the saved whole-frame GL scope after MC scene capture.
     * The returned two visible targets are additive lighting contributions,
     * while the three volumes retain signed SH coefficients for particle/scene
     * consumers. The compositor decides where those distinct products enter.
     */
    GridResult prepareGrid(List<NativeSolarMcLightFrame.Group> groups,NativeSolarMcFrameBindings.Frame frame,
                 boolean firstPerson,NativeSolarMcLightFrame.GridSettings settings,NativeSolarMcFrameTargets targets) {
        if(closed)throw new IllegalStateException("Retired MC light renderer");
        if(targets.width()!=frame.camera().width()||targets.height()!=frame.camera().height())
            throw new IllegalArgumentException("Light camera and captured MC target dimensions differ");
        var snapshot=collector.collect(groups,frame,firstPerson,settings);
        return prepareGrid(snapshot,frame,targets,settings);
    }
    /** Add the real post-hand lights without sampling/advancing world sources
     * twice. The shared grid contains both sets; raster contains only the new
     * lights, so composing it cannot add the world's lighting a second time. */
    GridResult prepareAdditionalGrid(List<NativeSolarMcLightFrame.Group> groups,NativeSolarMcFrameBindings.Frame frame,
            boolean firstPerson,NativeSolarMcLightFrame.GridSettings settings,NativeSolarMcFrameTargets targets,GridResult preceding){
        var added=collector.collect(groups,frame,firstPerson,settings);
        var original=preceding.lights();var all=new ArrayList<>(original.lights());all.addAll(added.lights());
        var combined=original.withLights(all);
        var prepared=prepareGrid(combined,frame,targets,settings);
        return new GridResult(added,prepared.grids(),prepared.probe96(),targets.width(),targets.height());
    }
    @NativeRenderLayout.FrameEntry
    GridResult prepareGrid(NativeSolarMcLightFrame.Frame snapshot,NativeSolarMcFrameBindings.Frame frame,NativeSolarMcFrameTargets targets,
                                   NativeSolarMcLightFrame.GridSettings settings){
        if(snapshot.lights().isEmpty()){
            // D1F5 filters the cleared integer accumulation, and D1F1 sums those
            // coefficients. With no Work33 writers all published SH lanes are zero.
            // The collector already publishes the terminal cascade (zero) in probe96.
            if(!floatingGridsAreEmpty){
                device.sourceWriteReadBarrier(GL42.GL_TEXTURE_UPDATE_BARRIER_BIT);
                for(var floating:gridViews.floatingGridUavs()){
                    device.unbindOriginalAllocation(floating.storage());
                    GL44.glClearTexImage(floating.texture(),0,GL11.GL_RGBA,GL11.GL_FLOAT,CLEAR_FLOAT);
                }
                device.sourceWriteReadBarrier(GL42.GL_TEXTURE_FETCH_BARRIER_BIT);
                floatingGridsAreEmpty=true;
            }
            return new GridResult(snapshot,withAmbient(snapshot,settings,gridViews.floatingGridSrvs()),snapshot.probe96(),targets.width(),targets.height());
        }
        floatingGridsAreEmpty=false;
        var probe=targets.createTarget("solar_light_surface_probe",32,32,GL30.GL_RGBA32F);
        captureSurfaceProbe(frame.camera(),targets,probe);
        Map<String,Object> resources=new HashMap<>(targets.resources());resources.putAll(sourceTextures);
        resources.put("67:22:texture",new NativeSolarOwnedMaterialBindings.SourceResourceView("2D","float",probe.view()));
        for(int i=0;i<3;i++) {
            var image=gridViews.unsignedGridUavs().get(i);
            device.unbindOriginalAllocation(image.storage());device.clearOriginalUnsignedGrid(image,CLEAR_UINT);
            // D1F1 deliberately skips cells behind the view. Each MC frame owns
            //a fresh empty contribution there, instead of retaining stale light.
            var floating=gridViews.floatingGridUavs().get(i);device.unbindOriginalAllocation(floating.storage());
            device.sourceWriteReadBarrier(GL42.GL_TEXTURE_UPDATE_BARRIER_BIT);
            GL44.glClearTexImage(floating.texture(),0,GL11.GL_RGBA,GL11.GL_FLOAT,CLEAR_FLOAT);
            resources.put(NativeSolarLightGridFrame.GRID_UAV.get(i),new NativeSolarOwnedMaterialBindings.SourceResourceView("3D","uint",image));
        }
        List<NativeSolarMaterialGl.SourceComputeCommand> compute=new ArrayList<>(snapshot.lights().size());
        var dispatch=NativeSolarGrenadeSourceLighting.originalInitialDispatch(snapshot.probe96());
        for(var light:snapshot.lights()) {
            //19009C9's first dispatch covers the z0 screen reservoir and every
            //cascade. No bounding-box approximation drops a source light.
            var stage=Objects.requireNonNull(computeSources.get(light.computeMaterial()));
            Map<String,float[]> scalars=NativeRenderBindings.duringBind(snapshot.scalarsForBinding(),light.forBinding());
            var bound=bind(stage,scalars,snapshot.buffersForBinding(),resources);
            compute.add(new NativeSolarMaterialGl.SourceComputeCommand(light.computeMaterial(),bound,dispatch.groupsX(),dispatch.groupsY(),dispatch.groupsZ()));
        }
        var inputs=new NativeSolarLightGridFrame.Inputs(snapshot,resources,math,materialBuffers);
        var grid=NativeSolarLightGridFrame.assemble(compute,true,gridViews,inputs,
                computeSources.get("80C0D1F5").source(),computeSources.get("80C0D1F1").source());
        for(var step:grid.steps()) {
            if(step instanceof NativeSolarLightGridFrame.Unbind unbind)device.unbindOriginalAllocation(unbind.allocation());
            else {
                var command=((NativeSolarLightGridFrame.Compute)step).command();
                device.dispatchSourceCompute(Objects.requireNonNull(computePrograms.get(command.material())),command);
            }
        }
        device.sourceWriteReadBarrier(GL42.GL_SHADER_IMAGE_ACCESS_BARRIER_BIT|GL42.GL_TEXTURE_FETCH_BARRIER_BIT|GL42.GL_FRAMEBUFFER_BARRIER_BIT);
        return new GridResult(snapshot,withAmbient(snapshot,settings,grid.originalPublishedFloatingGrids()),grid.originalProbe96AfterResolve(),targets.width(),targets.height());
    }

    void endFrame(){if(sceneLight!=null)sceneLight.cancel();}
    private List<NativeSolarMaterialGl.TextureView> withAmbient(NativeSolarMcLightFrame.Frame snapshot,
            NativeSolarMcLightFrame.GridSettings settings,List<NativeSolarMaterialGl.TextureView> owned){
        return sceneLight==null?owned:sceneLight.schedule(snapshot,settings,owned);
    }
    /** Reuses the exact collected lights and grid. targets.resources() is
     * deliberately read now, after the owned mesh stage0 surface publication. */
    Result raster(GridResult prepared,NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets) {
        if(closed)throw new IllegalStateException("Retired MC light renderer");
        var frame=shared.values();
        if(prepared.width()!=targets.width()||prepared.height()!=targets.height()
                ||targets.width()!=frame.camera().width()||targets.height()!=frame.camera().height())
            throw new IllegalArgumentException("Prepared light grid and current MC surface dimensions differ");
        var diffuse=targets.createTarget("solar_light_diffuse",targets.width(),targets.height(),GL30.GL_RGBA16F);
        var specular=targets.createTarget("solar_light_specular",targets.width(),targets.height(),GL30.GL_RGBA16F);
        var mrt=targets.framebuffer(List.of(diffuse,specular),false);
        device.clearOriginalFloatTarget(mrt,0,CLEAR_FLOAT);device.clearOriginalFloatTarget(mrt,1,CLEAR_FLOAT);
        Map<String,Object> resources=new HashMap<>(shared.resources());
        resources.putAll(targets.resources());resources.putAll(sourceTextures);
        var dynamic=new NativeSolarGlRenderStates.SourceDynamic(targets.width(),targets.height(),false,targets.depthFormat());
        for(var light:prepared.lights().lights()) {
            Map<String,Object> lightResources=resources;
            if(light.roughMcSurface()) {
                var normal=targets.roughWorldNormals().view();
                lightResources=NativeRenderBindings.duringBind(resources,Map.of("3:18:texture",new NativeSolarOwnedMaterialBindings.SourceResourceView(normal.dimension(),normal.scalarKind(),normal)));
            }
            var raster=Objects.requireNonNull(rasterPrograms.get(light.rasterMaterial()));
            var vertex=bind(raster.vertex(),light.forBinding(),frame.vertexBuffers(),lightResources);
            var pixel=bind(raster.pixel(),light.forBinding(),frame.pixelBuffers(),lightResources);
            var selected=NativeSolarRenderStates.resolve(0x00000002,raster.selectors(),0);
            device.applyOriginalRenderStates(states,selected,dynamic);
            device.bindRaster(raster.pipeline(),vertex,pixel);device.drawArrays(rasterVao,mrt,GL11.GL_TRIANGLES,0,3,1);
        }
        device.sourceWriteReadBarrier(GL42.GL_TEXTURE_FETCH_BARRIER_BIT|GL42.GL_FRAMEBUFFER_BARRIER_BIT);
        return new Result(diffuse,specular);
    }

    private NativeSolarOwnedMaterialBindings.BoundStage bind(NativeSolarSourceAssets.Stage stage,Map<String,float[]> scalars,
                                                            Map<String,float[]> buffers,Map<String,Object> resources) {
        return NativeSolarOwnedMaterialBindings.bindActual(stage.prepared(),
                scalars,buffers,resources,math,materialBuffer(stage));
    }
    private void addCompute(NativeSolarSourceAssets assets,String material) throws IOException {
        if(computeSources.containsKey(material))return;
        var source=assets.stage(material,"Compute");computeSources.put(material,source);
        computePrograms.put(material,device.createCompute(assets.stageText(material,"Compute")));
        materialBuffers.put(material,materialBuffer(source));sourceTextures.putAll(assets.materialTextureProviders(device,source));
    }
    private NativeSolarLightGridFrame.Views allocateGrids() {
        List<NativeSolarMaterialGl.ImageView> uintImages=new ArrayList<>(),floatImages=new ArrayList<>();
        List<NativeSolarMaterialGl.TextureView> uintTextures=new ArrayList<>(),floatTextures=new ArrayList<>();
        var uintShape=NativeSolarGrenadeSourceLighting.originalGridShape(3);
        for(int i=0;i<3;i++) {
            var unsigned=device.allocateOriginalTarget(new NativeSolarSceneTargets.Shape(uintShape.width(),uintShape.height(),uintShape.depth(),1),
                    NativeSolarSceneTargets.LIGHT_UINT_VOLUME,new int[4]);
            // All four D1F1 lanes are signed SH coefficients. RGB-only float
            //storage would discard the constant coefficient and negative lobes.
            var floating=device.allocateOriginalTarget(new NativeSolarSceneTargets.Shape(32,32,65,1),
                    new NativeSolarSceneTargets.Format(9,10,10,10),new int[4]);
            uintImages.add(unsigned.unorderedView());uintTextures.add(unsigned.shaderView());
            floatImages.add(floating.unorderedView());floatTextures.add(floating.shaderView());
        }
        return new NativeSolarLightGridFrame.Views(uintImages,uintTextures,floatImages,floatTextures);
    }
    private static NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer materialBuffer(NativeSolarSourceAssets.Stage source) {
        boolean has=source.prepared().hasBuffer("C_cb0");
        boolean writes=source.prepared().hasOutputs();
        if(has||writes) {
            if(source.prepared().materialBufferSlot()!=0)
                throw new IllegalArgumentException("Unexpected owned light material storage slot");
            return new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(true,0);
        }
        // D1F5/D1F1 only read CB3/12. Empty material reflection must not
        //overwrite either actual MC frame bank with zero-length storage.
        return new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(false,-1);
    }
    private static int stateWord(NativeSolarSourceAssets.Stage source) {
        return source.renderStateSelectors();
    }
    private static void requireTwoTargets(NativeSolarSourceAssets.Stage source) {
        var outputs=source.pixelOutputs();
        if(outputs.size()!=2||!outputs.contains("o0")||!outputs.contains("o1"))
            throw new IllegalArgumentException("Owned light MRT profile changed");
    }

    private void captureSurfaceProbe(NativeSolarMcFrame camera,NativeSolarMcFrameTargets targets,
                                     NativeSolarMcFrameTargets.Target probe) {
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,probe.framebuffer().framebuffer());GL11.glViewport(0,0,32,32);
        GL11.glDisable(GL11.GL_DEPTH_TEST);GL11.glDisable(GL11.GL_STENCIL_TEST);GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);GL11.glDepthMask(false);
        GL30.glDisablei(GL11.GL_BLEND,0);GL30.glColorMaski(0,true,true,true,true);
        GL41.glBindProgramPipeline(0);GL20.glUseProgram(probeProgram);GL30.glBindVertexArray(targets.fullscreenVao());
        GL13.glActiveTexture(GL13.GL_TEXTURE0);GL11.glBindTexture(GL11.GL_TEXTURE_2D,targets.hardwareDepth().view().texture());
        GL33.glBindSampler(0,0);GL20.glUniform1i(GL20.glGetUniformLocation(probeProgram,"mcDepth"),0);
        GL20.glUniformMatrix4fv(GL20.glGetUniformLocation(probeProgram,"inverseMcClip"),false,camera.mcInverseClipToSource());
        GL11.glDrawArrays(GL11.GL_TRIANGLES,0,3);
        device.sourceWriteReadBarrier(GL42.GL_TEXTURE_FETCH_BARRIER_BIT|GL42.GL_FRAMEBUFFER_BARRIER_BIT);
    }

    @Override public void close() {
        if(closed)return;closed=true;if(sceneLight!=null)sceneLight.close();GL30.glDeleteVertexArrays(rasterVao);GL15.glDeleteBuffers(rasterBuffer);
        // Source programs, six grid textures and material textures belong to
        //the shared MaterialGl device and are released once with that device.
    }
    private static String tag(int value){return String.format("%08X",value);}
    private static final String PROBE_VERTEX="""
        #version 430 core
        void main(){vec2 p=vec2((gl_VertexID<<1)&2,gl_VertexID&2);gl_Position=vec4(p*2.0-1.0,0.0,1.0);}
        """;
    private static final String PROBE_PIXEL="""
        #version 430 core
        layout(location=0) out vec4 sourcePointRadius;
        uniform sampler2D mcDepth;
        uniform mat4 inverseMcClip;
        vec3 point(vec2 uv,float d){vec4 p=inverseMcClip*vec4(uv*2.0-1.0,d*2.0-1.0,1.0);return p.xyz/p.w;}
        void main(){
            vec2 uv=gl_FragCoord.xy/32.0;float d=texture(mcDepth,uv).r;
            if(d>=1.0){sourcePointRadius=vec4(0,0,0,-1);return;}
            vec3 p=point(uv,d);vec3 beside=point(uv+vec2(0.5/32.0,0),d);
            // Source CS interprets floor(abs(W))*.01 as the sample radius.
            // Sky has negative W and therefore contributes no accumulated light.
            float encodedRadius=max(1.0,ceil(length(beside-p)*100.0));
            sourcePointRadius=vec4(p,encodedRadius);
        }
        """;
}
