package com.atlanticpho.destiny2mod.client.render;

import java.util.HashMap;
import java.util.Map;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

/** The MC world's atmosphere inputs for the retained grenade shaders. MC's
 * fog is spatially uniform and distance based. It has no separate Destiny
 * volumetric-obscurance or local-atmosphere registry; those actual absent
 * scene layers have unit transmission/visibility and zero local density.
 * Authored grenade light grids and volumetric particles are bound separately.
 */
final class NativeSolarMcAtmosphere {
    record Frame(Map<String,Object> resources,Map<String,float[]> transparentScalars,float[] advancedRows) {
        Frame { resources=Map.copyOf(resources);transparentScalars=Map.copyOf(transparentScalars); }
        // The scene owns these rows. All shader stages borrow them read-only.
    }
    private final NativeSolarMaterialGl.TextureView noLocalDensity,unobscured,emptyColour,noLocalScatter,unitTransmission;
    private final NativeSolarMaterialGl device;
    private final float[] lookup=new float[512*2*4],colour=new float[4];
    private NativeSolarMaterialGl.TextureView pending,uploaded,colourTarget;
    private float nextStart,nextRange,nextBase,previousStart,previousRange,previousBase;
    NativeSolarMcAtmosphere(NativeSolarMaterialGl device) {
        this.device=device;
        noLocalDensity=uniformVolume(device,new float[]{0,0,0,0});
        unobscured=uniformVolume(device,new float[]{1,1,1,1});
        emptyColour=uniformImage(device,new float[]{0,0,0,0});
        noLocalScatter=uniformImage(device,new float[]{0,0,0,1});
        unitTransmission=uniformImage(device,new float[]{1,1,1,1});
    }
    /** A display without a world atmosphere consumes prepared constant images.
     * Do not regenerate and upload the world's distance lookup every UI frame. */
    Frame withoutWorldAtmosphere(NativeSolarMcFrameTargets targets){
        Map<String,Object> resources=new HashMap<>(targets.resources());
        for(String key:new String[]{"40:0:texture","40:2:texture","7:32:texture"})resources.put(key,view(emptyColour));
        resources.put("40:9:texture",view(noLocalScatter));
        resources.put("40:4:texture",view(unitTransmission));
        resources.put("40:8:texture",view(unobscured));resources.put("40:10:texture",view(noLocalDensity));
        return frame(resources);
    }
    @NativeRenderLayout.FrameEntry
    Frame capture(NativeSolarMcFrameBindings.Frame frame,NativeSolarMcFrameTargets targets) {
        var fog=frame.environment().fogColour();
        var fogColour=targets.createTarget("mc_fog_colour",1,1,GL30.GL_RGBA16F);
        var attenuation=targets.createTarget("mc_distance_angle_transmission",512,2,GL30.GL_RGBA16F);
        if(colourTarget!=fogColour.view()||colour[0]!=fog[0]||colour[1]!=fog[1]||colour[2]!=fog[2]){
            colour[0]=fog[0];colour[1]=fog[1];colour[2]=fog[2];colour[3]=1;
            NativeSolarMaterialGl.uploadHostFloatTexture(fogColour.view(),1,1,1,colour);
            colourTarget=fogColour.view();
        }
        endFrame();
        nextStart=frame.environment().fogStart();nextRange=frame.environment().fogRange();
        nextBase=Math.max(frame.scalarProviders().get("global_channel:25")[0]*.75f,0);
        if(uploaded!=attenuation.view()||previousStart!=nextStart||previousRange!=nextRange||previousBase!=nextBase){
            pending=attenuation.view();
            device.pendingAtmosphere=this;
        }
        Map<String,Object> resources=new HashMap<>(targets.resources());
        //The shader blends the two sky records by its authored distance fog
        //factor. In the uniform MC atmosphere these are full fog and no fog.
        NativeSolarMcFrameTargets.put(resources,"40:0:texture",fogColour);
        resources.put("40:2:texture",view(emptyColour));
        NativeSolarMcFrameTargets.put(resources,"40:4:texture",attenuation);
        NativeSolarMcFrameTargets.put(resources,"7:32:texture",fogColour);
        resources.put("40:9:texture",view(noLocalScatter));
        resources.put("40:8:texture",view(unobscured));resources.put("40:10:texture",view(noLocalDensity));
        return frame(resources);
    }
    boolean supplies(Object texture){return pending==texture;}
    void endFrame(){
        pending=null;
        if(device.pendingAtmosphere==this)device.pendingAtmosphere=null;
    }
    void resolve(){
        // Both rows are identical in the host distance-only fog model.
        for(int x=0;x<512;x++){
            float u=(x+.5f)/512f,distance=u*u/Float.intBitsToFloat(0x37a7c5ac)+nextBase;
            float t=1-Math.min(1,Math.max(0,(distance-nextStart)/Math.max(.0001f,nextRange)));
            int at=x*4;for(int lane=0;lane<4;lane++)lookup[at+lane]=t;
        }
        System.arraycopy(lookup,0,lookup,2048,2048);
        NativeSolarMaterialGl.uploadHostFloatTexture(pending,512,2,1,lookup);
        uploaded=pending;previousStart=nextStart;previousRange=nextRange;previousBase=nextBase;
        endFrame();
    }

    private static Frame frame(Map<String,Object> resources){
        Map<String,float[]> scalars=new HashMap<>();
        scalars.put("40:7:vec4",new float[4]);
        scalars.put("40:8:vec4",new float[4]);
        scalars.put("40:9:vec4",new float[4]);
        scalars.put("40:10:vec4",new float[4]);
        scalars.put("40:11:vec4",new float[4]);
        //These fields control additional source atmosphere transforms. MC's
        //uniform fog needs none; depth-range data stays in actual Deferred0.
        float[] advanced=new float[32];
        advanced[18]=.5f;advanced[19]=.5f; //Actual center probe in the32x32 reservoir.
        advanced[20]=1;advanced[21]=1;advanced[22]=1; //Fog RGB multiplier.
        advanced[27]=1; //No additional volume-AO attenuation.
        for(int lane=0;lane<4;lane++)advanced[28+lane]=1; //Preserve authored particle RGB response.
        return new Frame(resources,scalars,advanced);
    }
    private static NativeSolarMaterialGl.TextureView uniformImage(NativeSolarMaterialGl device,float[] value){
        var texture=device.allocateOriginalTarget(new NativeSolarSceneTargets.Shape(1,1,1,1),NativeSolarSceneTargets.POST_LEVEL_2,new int[4]).shaderView();
        NativeSolarMaterialGl.uploadHostFloatTexture(texture,1,1,1,value);return texture;
    }
    private static NativeSolarOwnedMaterialBindings.SourceResourceView view(NativeSolarMaterialGl.TextureView texture) {
        return new NativeSolarOwnedMaterialBindings.SourceResourceView(texture.dimension(),texture.scalarKind(),texture);
    }
    private static NativeSolarMaterialGl.TextureView uniformVolume(NativeSolarMaterialGl device,float[] value) {
        var target=device.allocateOriginalTarget(new NativeSolarSceneTargets.Shape(2,2,2,1),NativeSolarSceneTargets.POST_LEVEL_2,new int[4]);
        var texture=target.shaderView();float[] data=new float[2*2*2*4];
        for(int i=0;i<8;i++)System.arraycopy(value,0,data,i*4,4);
        NativeSolarMaterialGl.uploadHostFloatTexture(texture,2,2,2,data);
        return texture;
    }
}
