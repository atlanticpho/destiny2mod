package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/** The owned Work23 draw chain: custom distortion, two-output prepass,
 * selected colour LUTs, phase-selected custom material and temporal radial
 * pass. MC supplies the live scene, depth and camera. The retained source
 * materials supply every authored pixel/TFX operation.
 */
final class NativeSolarMcScreenRenderer implements AutoCloseable {
    private static final String[] MOTION_KEYS={"57:40:float","57:41:float","57:42:float","57:43:float","57:44:float","57:45:float","57:46:float","57:47:float"};
    private static final float[] UNIT_EXPOSURE={0,0,1,0}, WHITE={1,1,1,1}, ZERO_PARAMETERS={0,0,0,0};
    private static final int PASS=0x81818181;
    record CameraSettings(float[] motion,float firstBlurX,float firstBlurZ,float secondBlurX) {
    }
    private final NativeSolarSourceAssets assets;
    private final NativeSolarMcSourcePass pass;
    private final NativeSolarMcScreenFrame records;
    private final NativeSolarMcParticleDepth depth;
    private final NativeSolarScreenHistory history=new NativeSolarScreenHistory();

    static final List<String> COMMON=List.of("80C0D470","80C0D473","80C0D476","80C0D479",
            "80C0D497","80C0D448","80C0D44B","80C0D3F5");
    NativeSolarMcScreenRenderer(NativeSolarSourceAssets assets,NativeSolarMaterialGl device,
                                NativeSolarOriginalMath math,NativeSolarMcScreenFrame programs) throws IOException {
        this.assets=assets;pass=new NativeSolarMcSourcePass(assets,device,math);depth=new NativeSolarMcParticleDepth(device);
        records=programs;
        for(String tag:COMMON)pass.load(tag);
        for(String tag:records.materials())pass.load(tag);
        for(String tag:records.lutTextures())assets.uploadTexture(device,tag,false);
    }
    NativeSolarMcScreenFrame.Frame collect(List<NativeSolarMcScreenFrame.View> views){return records.collect(views);}
    /** Scene history advances between casts as it does in the source post
     * chain. A later cast must not inherit the camera from the previous cast.
     */
    void advanceHistory(float[] clip,float seconds) {
        history.afterRead(true,seconds,clip);
    }

    NativeSolarMcFrameTargets.Target render(NativeSolarMcScreenFrame.Frame effects,
            NativeSolarMcFrameBindings.Frame frame,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target scene,NativeSolarMcFrameTargets.Target particleDistortion,
            CameraSettings cameraSettings,boolean displayAddition) throws IOException {
        Objects.requireNonNull(cameraSettings);
        // 77AFB0 selects the first two eligible submissions in aggregate order.
        NativeSolarMcScreenFrame.Effect first=null,second=null;
        for(int i=0;i<effects.effects().size();i++){
            var candidate=effects.effects().get(i);
            if(candidate.firstMaterial()==-1&&candidate.secondMaterial()==-1)continue;
            if(first==null)first=candidate;
            else {second=candidate.weighted((1-first.weight())*candidate.weight());break;}
        }
        var distortion=particleDistortion;
        if((first!=null&&first.secondMaterial()!=-1)||(second!=null&&second.secondMaterial()!=-1)) {
            var shape=NativeSolarSceneTargets.halfResolution(targets.width(),targets.height());
            distortion=targets.createTarget("screen_custom_distortion",shape.width(),shape.height(),GL11.GL_RGBA8);
            // A70E writes saturate(delta.xyxy * float4(1,1,-1,-1))
            // with additive blend2. The signed-pair accumulator starts at
            // zero; a half-grey bias would waste half its UNORM headroom.
            if(particleDistortion==null)targets.clear(distortion,NativeSolarMcFrameTargets.CLEAR_BLACK);
            else targets.copy(particleDistortion,distortion);
            if(first.secondMaterial()!=-1)customPass(first,HEX.toHexDigits(first.secondMaterial()),frame,targets,scene,distortion);
            if(second!=null&&second.secondMaterial()!=-1)customPass(second,HEX.toHexDigits(second.secondMaterial()),frame,targets,scene,distortion);
        }
        var current=scene;
        if(distortion!=null) {
            var warped=full(targets,"screen_distorted_scene");
            targets.compose(NativeSolarMcFrameTargets.Composition.DISTORTION,current,distortion,null,warped);
            current=warped;
        }
        // The source downsample pass reads the unwarped input and distortion
        // together. Full-resolution composition above is the MC scene branch.
        NativeSolarMcFrameTargets.Target downsample=null,motion=null;
        if(effects.colour()!=null||effects.radial()!=null) {
            var shape=NativeSolarSceneTargets.postLevel2(targets.width(),targets.height(),0);
            downsample=targets.createTarget("screen_post_level2",shape.width(),shape.height(),GL30.GL_RGBA16F);
            motion=targets.createTarget("screen_post_motion",shape.width(),shape.height(),GL30.GL_RGBA16F);
            var stencil=targets.createTarget("mc_screen_classification",targets.width(),targets.height(),GL30.GL_RGBA8UI);
            // MC has no Destiny viewmodel stencil classification. Its world
            // image is classified as ordinary scenery, including vanilla hand.
            targets.clearUnsigned(stencil,NativeSolarMcFrameTargets.CLEAR_UINT);
            var neutral=distortion;
            if(neutral==null) {
                neutral=targets.createTarget("screen_distortion_absent",1,1,GL11.GL_RGBA8);
                targets.clear(neutral,NativeSolarMcFrameTargets.CLEAR_BLACK);
            }
            Map<String,Object> resources=new HashMap<>();put(resources,"38:0:texture",scene);
            put(resources,"55:0:texture",neutral);put(resources,"55:1:texture",stencil);
            Map<String,float[]> values=post(downsample,scene);
            values.put("55:1:vec4",dimensions(stencil));
            values.put("55:2:vec4",NativeSolarScreenPasses.distortionScale(distortion!=null,targets.width(),targets.height()));
            values.put("55:3:vec4",NativeSolarScreenPasses.originalVector3());
            scalar(values,"55:16:float",effects.radial()!=null?1:0);
            // Unit scene exposure in this bridge: a constant-one luminance
            // polynomial. HDR/tonemapping remains owned by MC's scene renderer.
            values.put("38:12:vec4",UNIT_EXPOSURE);
            boolean resize=targets.width()!=shape.width()*2||targets.height()!=shape.height()*2;
            int selected=NativeSolarSceneTargets.motionPrepass(resize,true,targets.width(),targets.height(),shape)-0x1d0;
            String material=COMMON.get(selected);
            pass.draw(material,frame,targets,targets.framebuffer(List.of(downsample,motion),false),values,resources,PASS,0);
        }
        if(effects.colour()!=null) {
            var contribution=colour(effects.colour(),frame,targets,Objects.requireNonNull(downsample),cameraSettings);
            var output=full(targets,"screen_colour_scene");targets.copy(current,output);
            var values=post(output,contribution);values.put("38:12:vec4",WHITE);
            Map<String,Object> resources=new HashMap<>();put(resources,"38:0:texture",contribution);
            // Source 7BD04D -> pipeline131 uses the original additive blend2.
            pass.draw("80C0D3F5",frame,targets,output.framebuffer(),values,resources,PASS,0x82);
            current=displayAddition?targets.additiveScreenDisplay(current,output):output;
        }
        current=customPhase(first,second,true,frame,targets,current);
        float[] previous=history.beforeRead(true,frame.environment().seconds(),effects.radial()!=null);
        if(previous!=null&&effects.radial()!=null) {
            var effect=effects.radial();var radial=targets.createTarget("screen_radial",motion.width(),motion.height(),GL30.GL_RGBA16F);
            Map<String,float[]> values=post(radial,motion);
            values.put("38:12:vec4",WHITE);
            float[] clip=effect.projected();
            values.put("57:9:vec4",new float[]{projectX(clip),projectY(clip),effect.sourceParameters()[51],effect.radialStrength()});
            values.put("57:1:mat4",NativeSolarScreenHistory.historyTransform(previous,
                    NativeSolarScreenHistory.viewportMatrices(targets.width(),targets.height()).view880()));
            values.put("57:5:mat4",NativeSolarScreenHistory.originalRows5To8());
            float[] settings=NativeSolarScreenHistory.originalRows10To11(cameraSettings.motion(),frame.environment().deltaSeconds(),true);
            for(int lane=0;lane<8;lane++)scalar(values,MOTION_KEYS[lane],settings[lane]);
            Map<String,Object> resources=new HashMap<>();put(resources,"38:0:texture",motion);
            // F6B570/972D20 supplies the half-resolution R16G16 min/max
            // depth view. D497 reads its minimum red lane; a full-size R32
            // input changes the source tap footprint at surface boundaries.
            put(resources,"38:1:texture",depth.halfMinMax(targets));
            pass.draw("80C0D497",frame,targets,radial.framebuffer(),values,resources,PASS,0);
            var output=full(targets,"screen_radial_scene");
            targets.compose(NativeSolarMcFrameTargets.Composition.TRANSMISSION,current,radial,null,output);current=output;

        }
        history.afterRead(true,frame.environment().seconds(),frame.camera().sourceClipFromWorld());
        return customPhase(first,second,false,frame,targets,current);
    }

    private NativeSolarMcFrameTargets.Target colour(NativeSolarMcScreenFrame.Effect effect,
            NativeSolarMcFrameBindings.Frame frame,NativeSolarMcFrameTargets targets,
            NativeSolarMcFrameTargets.Target input,CameraSettings settings) throws IOException {
        float capturedY=effect.blurY();
        var blur=new NativeSolarAd9eScreen.BlurState(settings.firstBlurX(),settings.firstBlurZ(),settings.secondBlurX(),
                capturedY,capturedY,Float.intBitsToFloat(0x3ca3d70a),Float.intBitsToFloat(0x3d086595),1);
        float[] clip=effect.projected(),point=effect.worldPoint();
        // The source's colour gate takes forward view distance, independently
        // of projected homogeneous depth. MC's camera looks along negative Z.
        var view=frame.camera().viewMatrix();
        float forward=-org.joml.Math.fma(view.m02(),point[0],org.joml.Math.fma(view.m12(),point[1],
                org.joml.Math.fma(view.m22(),point[2],view.m32())));
        var sourcePasses=NativeSolarAd9eScreen.colourPasses(projectX(clip),projectY(clip),forward,effect.colourStrength(),effect.normalizedAge(),blur);
        var a=targets.createTarget("screen_colour_a",input.width(),input.height(),GL30.GL_RGBA16F);
        var b=targets.createTarget("screen_colour_b",input.width(),input.height(),GL30.GL_RGBA16F);
        var current=input;
        for(int i=0;i<sourcePasses.length;i++) {
            var source=sourcePasses[i];var output=i==1?b:a;
            Map<String,float[]> values=post(output,current);values.put("38:12:vec4",source.vector12());values.put("38:13:vec4",source.vector13());
            Map<String,Object> resources=new HashMap<>();put(resources,"38:0:texture",current);
            if(source.sourceLuts()) {
                texture(resources,"38:1:texture",effect.firstLut());texture(resources,"38:2:texture",effect.secondLut());
            }
            pass.draw(source.sourceLuts()?"80C0D44B":"80C0D448",frame,targets,output.framebuffer(),values,resources,PASS,0);current=output;
        }
        return current;
    }
    private NativeSolarMcFrameTargets.Target customPhase(NativeSolarMcScreenFrame.Effect first,NativeSolarMcScreenFrame.Effect second,boolean before,
            NativeSolarMcFrameBindings.Frame frame,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target input) {
        var current=input;int selected=0;
        for(int i=0;i<2;i++) {
            var effect=i==0?first:second;
            if(effect==null||effect.firstMaterial()==-1||effect.customBeforePost()!=before)continue;
            var output=full(targets,"screen_custom_"+before+"_"+selected++);targets.copy(current,output);
            customPass(effect,HEX.toHexDigits(effect.firstMaterial()),frame,targets,current,output);current=output;
        }
        return current;
    }
    private void customPass(NativeSolarMcScreenFrame.Effect effect,String material,NativeSolarMcFrameBindings.Frame frame,
                            NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,NativeSolarMcFrameTargets.Target output) {
        Map<String,float[]> values=post(output,scene);values.putAll(effect.scope77());
        values.put("70:2:vec4",effect.worldPoint());values.put("70:3:vec4",frame.camera().cameraSource());values.put("70:4:vec4",ZERO_PARAMETERS);
        scalar(values,"70:20:float",effect.weight());scalar(values,"70:21:float",effect.normalizedAge());scalar(values,"70:22:float",0);
        for(String stage:List.of("Vertex","Pixel"))for(var channel:assets.stage(material,stage).prepared().objectChannels()) {
            String name=channel.providerKey();var original=effect.channels().originalOp92(channel.hash());
            values.put(name,new float[]{Float.intBitsToFloat(original.xBits()),Float.intBitsToFloat(original.yBits()),
                    Float.intBitsToFloat(original.zBits()),Float.intBitsToFloat(original.wBits())});
        }
        Map<String,Object> resources=new HashMap<>();put(resources,"70:0:texture",scene);put(resources,"70:1:texture",scene);
        pass.draw(material,frame,targets,output.framebuffer(),values,resources,PASS,0);
    }
    private void texture(Map<String,Object> resources,String name,int tag) throws IOException {
        if(tag==-1)throw new IllegalStateException("An admitted source colour effect has no LUT");
        var view=assets.screenLut(HEX.toHexDigits(tag));
        resources.put(name,new NativeSolarOwnedMaterialBindings.SourceResourceView(view.dimension(),view.scalarKind(),view));
    }
    private static float projectX(float[] clip) {
        return Math.abs(clip[3])<=Float.intBitsToFloat(0x38d1b717)?0:clip[0]/clip[3]*.5f+.5f;
    }
    private static float projectY(float[] clip) {
        return Math.abs(clip[3])<=Float.intBitsToFloat(0x38d1b717)?0:-clip[1]/clip[3]*.5f+.5f;
    }
    private static NativeSolarMcFrameTargets.Target full(NativeSolarMcFrameTargets targets,String name) {
        return targets.createTarget(name,targets.width(),targets.height(),GL30.GL_RGBA16F);
    }
    private static Map<String,float[]> post(NativeSolarMcFrameTargets.Target output,NativeSolarMcFrameTargets.Target input) {
        Map<String,float[]> values=new HashMap<>();values.put("38:5:vec4",dimensions(output));values.put("38:6:vec4",dimensions(input));return values;
    }
    private static float[] dimensions(NativeSolarMcFrameTargets.Target t){return new float[]{t.width(),t.height(),1f/t.width(),1f/t.height()};}
    private static void put(Map<String,Object> resources,String key,NativeSolarMcFrameTargets.Target target){NativeSolarMcFrameTargets.put(resources,key,target);}
    private static void scalar(Map<String,float[]> values,String key,float value){NativeSolarMcFrameBindings.scalar(values,key,value);}
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    @Override public void close(){depth.close();}
}
