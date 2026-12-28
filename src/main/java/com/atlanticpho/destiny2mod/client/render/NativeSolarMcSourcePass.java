package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengl.GL11;

/** Common fullscreen submission for the grenade's retained source passes.
 * Each pass still supplies its actual resources and source TFX inputs.
 */
final class NativeSolarMcSourcePass {
    private record Pass(NativeSolarSourceAssets.Stage vertex,NativeSolarSourceAssets.Stage pixel,
                        NativeSolarMaterialGl.RasterPipeline pipeline,Map<String,Object> textures) {}
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMaterialGl device;
    private final NativeSolarOriginalMath math;
    private final NativeSolarGlRenderStates.Prepared states;
    private final NativeSolarMcFrameBindings views;
    private final Map<String,Pass> passes=new HashMap<>();

    NativeSolarMcSourcePass(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,NativeSolarOriginalMath math) throws IOException {
        this.assets=assets;this.device=device;this.math=math;states=assets.renderStates();
        views=assets.frameBindings(math);
    }
    void load(String material) throws IOException {load(material,material);}
    void load(String pixelMaterial,String vertexMaterial) throws IOException {
        if(passes.containsKey(pixelMaterial))return;
        var vertex=assets.stage(vertexMaterial,"Vertex");var pixel=assets.stage(pixelMaterial,"Pixel");
        Map<String,Object> textures=new HashMap<>(assets.materialTextureProviders(device,vertex));
        textures.putAll(assets.materialTextureProviders(device,pixel));
        var pipeline=device.createOriginalRasterPair(assets.stageText(vertexMaterial,"Vertex"),assets.stageText(pixelMaterial,"Pixel"));
        passes.put(pixelMaterial,new Pass(vertex,pixel,pipeline,textures));
    }
    void draw(String material,NativeSolarMcFrameBindings.Frame frame,NativeSolarMcFrameTargets targets,
              NativeSolarMaterialGl.Framebuffer output,Map<String,float[]> scalarInputs,Map<String,Object> resourceInputs,
              int sourcePassDefaults,int sourcePassOverride) {
        // These retained fullscreen vertex bodies enumerate all four corners
        // using SV_VertexID. They are not oversized three-vertex triangles.
        drawOriginal(material,frame,targets,output,scalarInputs,resourceInputs,sourcePassDefaults,sourcePassOverride,
                GL11.GL_TRIANGLE_STRIP,4);
    }
    void drawOriginal(String material,NativeSolarMcFrameBindings.Frame frame,NativeSolarMcFrameTargets targets,
              NativeSolarMaterialGl.Framebuffer output,Map<String,float[]> scalarInputs,Map<String,Object> resourceInputs,
              int sourcePassDefaults,int sourcePassOverride,int originalGlTopology,int originalVertexCount) {
        var pass=java.util.Objects.requireNonNull(passes.get(material),"Source fullscreen material has not been loaded");
        frame=views.viewport(frame,output.originalWidth(),output.originalHeight());
        var scalars=NativeRenderBindings.duringBind(frame.scalarProviders(),scalarInputs);
        var resources=NativeRenderBindings.duringBind(
                NativeRenderBindings.duringBind(targets.resources(),pass.textures()),resourceInputs);
        var vertex=bind(pass.vertex(),scalars,frame.vertexBuffers(),resources);
        var pixel=bind(pass.pixel(),scalars,frame.pixelBuffers(),resources);
        int selectors=pass.pixel().renderStateSelectors();
        device.applyOriginalRenderStates(states,NativeSolarRenderStates.resolve(sourcePassDefaults,selectors,sourcePassOverride),
                dynamic(output,targets.depthFormat()));
        device.bindRaster(pass.pipeline(),vertex,pixel);
        device.drawArrays(targets.fullscreenVao(),output,originalGlTopology,0,originalVertexCount,1);
    }
    NativeSolarOwnedMaterialBindings.BoundStage bind(NativeSolarSourceAssets.Stage stage,Map<String,float[]> scalars,
                                                     Map<String,float[]> buffers,Map<String,Object> resources) {
        return NativeSolarOwnedMaterialBindings.bindActual(stage.prepared(),
                assets.materialScalarProviders(stage,scalars),buffers,resources,math,materialBuffer(stage));
    }
    /** Scope is a draw submission, with fixed scalars and resources. */
    final class Instances {
        private final Map<String,float[]> scalars;
        private final Map<String,Object> resources;
        private final Map<NativeSolarSourceAssets.Stage,NativeSolarOwnedMaterialBindings.Instances> stages=new java.util.IdentityHashMap<>();
        Instances(Map<String,float[]> scalars,Map<String,Object> resources){this.scalars=scalars;this.resources=resources;}
        NativeSolarOwnedMaterialBindings.BoundStage bind(NativeSolarSourceAssets.Stage stage,Map<String,float[]> buffers){
            var prepared=stages.get(stage);
            if(prepared==null){
                prepared=new NativeSolarOwnedMaterialBindings.Instances(stage.prepared(),assets.materialScalarProviders(stage,scalars),
                        buffers,resources,math,materialBuffer(stage));stages.put(stage,prepared);
            }
            return prepared.bind(buffers);
        }
    }
    Instances instances(Map<String,float[]> scalars,Map<String,Object> resources){return new Instances(scalars,resources);}
    private static final NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer CB0=new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(true,0);
    private static final NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer NO_MATERIAL=new NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer(false,-1);
    static NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer materialBuffer(NativeSolarSourceAssets.Stage stage) {
        return stage.prepared().hasOutputs()||stage.prepared().hasBuffer("C_cb0")?CB0:NO_MATERIAL;
    }
    static NativeSolarGlRenderStates.SourceDynamic dynamic(NativeSolarMaterialGl.Framebuffer target,int depthFormat) {
        return new NativeSolarGlRenderStates.SourceDynamic(target.originalWidth(),target.originalHeight(),true,depthFormat);
    }
}
