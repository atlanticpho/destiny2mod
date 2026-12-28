package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** Original category 17 ripples produce world data, not scene colour.
 * Targets preserve original height/slope formats. A produced field
 * is distinct from an actual world surface or simulation receiver. */
final class NativeSolarMcWorldParticleFields {
    record Water(NativeSolarMcFrameTargets.Target slope,NativeSolarWorldFieldProjection.View view){}
    private static final float[] SIZE={512f,512f,1f/512f,1f/512f};
    private static final Map<String,float[]> SLOPE_INPUTS=Map.of("38:5:vec4",SIZE,"38:6:vec4",SIZE);

    private final NativeSolarOriginalMath math;
    private final NativeSolarMcFrameBindings views;
    private final NativeSolarMcSourcePass post;

    NativeSolarMcWorldParticleFields(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
                                   NativeSolarOriginalMath math)throws IOException{
        this.math=math;
        views=assets.frameBindings(math);
        post=new NativeSolarMcSourcePass(assets,device,math);
        post.load("80C0D5B9");
    }

    Water render(List<NativeSolarMcParticleCollector.Raster> rasters,NativeSolarMcSharedBindings.Frame shared,
                 NativeSolarMcFrameTargets targets,NativeSolarMcParticleRenderer renderer)throws IOException{
        int first=0;
        while(first<rasters.size()&&rasters.get(first).sourcePass()!=17)first++;
        if(first==rasters.size())return null;
        var camera=shared.values().camera();
        float[] eye=camera.cameraSource();
        var view=NativeSolarWorldFieldProjection.water(eye,camera.inverseViewMatrix(),math);
        // Current9F6980 descriptors: height DXGI11, slope DXGI35.
        var height=targets.createTarget("particle_water_ripple_height",512,512,GL11.GL_RGBA16);
        targets.clear(height,NativeSolarMcFrameTargets.CLEAR_BLACK);

        for(int i=first;i<rasters.size();i++){
            var raster=rasters.get(i);
            if(raster.sourcePass()==17)draw(raster,view,eye,height.framebuffer(),targets,renderer);
        }
        var slope=targets.createTarget("particle_water_ripple_slope",512,512,GL30.GL_RG16);
        var heightView=new NativeSolarOwnedMaterialBindings.SourceResourceView("2D",height.view().scalarKind(),height.view());
        var resources=NativeRenderBindings.duringBind(shared.resources(),Map.of("38:0:texture",heightView));

        post.draw("80C0D5B9",shared.values(),targets,slope.framebuffer(),
                SLOPE_INPUTS,resources,0x81818181,0);
        return new Water(slope,view);
    }

    void prepareTargets(NativeSolarMcFrameTargets targets){
        targets.createTarget("particle_water_ripple_height",512,512,GL11.GL_RGBA16);
        targets.createTarget("particle_water_ripple_slope",512,512,GL30.GL_RG16);
    }

    private void draw(NativeSolarMcParticleCollector.Raster raster,
                      NativeSolarWorldFieldProjection.View view,float[] commonEye,
                      NativeSolarMaterialGl.Framebuffer output,NativeSolarMcFrameTargets targets,
                      NativeSolarMcParticleRenderer renderer)throws IOException{
        var inputs=views.fieldInputs(raster,output,view.viewMatrix(),view.projectionMatrix(),commonEye,false);
        // A9690/28F610 both select this source tuple; neither attaches a DSV.
        var draw=new NativeSolarMcParticleRenderer.Draw(raster.material(),inputs.vertex(),inputs.pixel(),raster.geometry(),output,
                0x81818188,0,NativeSolarMcSourcePass.dynamic(output,targets.depthFormat()));
        renderer.render(draw);
    }
}
