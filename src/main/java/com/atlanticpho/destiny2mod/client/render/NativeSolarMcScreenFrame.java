package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.joml.Vector4f;

/** The grenade's Work23 instances sampled against the same MC view as its
 * particles. No native scene registry is needed: source work clocks, routes,
 * channels, parameter programs and aggregation remain the actual inputs.
 */
final class NativeSolarMcScreenFrame {
    // Immutable float at mapped245048 RVA219FC04, read by76A5F5.
    private static final float SOURCE_EPSILON=Float.intBitsToFloat(0x38d1b717);
    record Effect(int instance,int sourceTag,int selectedActor,float age,float normalizedAge,
                  float weight,float[] worldPoint,float[] projected,float[] sourceParameters,
                  Map<String,float[]> scope77,int firstLut,int secondLut,
                  int firstMaterial,int secondMaterial,boolean customBeforePost,
                  NativeSolarObjectChannels.Snapshot channels,long inventory) {
        float blurY(){return sourceParameters[49];}
        float colourStrength(){return sourceParameters[48]>0?sourceParameters[48]*weight:0;}
        float radialStrength(){return sourceParameters[50]>0?sourceParameters[50]*weight:0;}
        Effect weighted(float value){return weight==value?this:new Effect(instance,sourceTag,selectedActor,age,normalizedAge,value,
                worldPoint,projected,sourceParameters,scope77,firstLut,secondLut,firstMaterial,secondMaterial,customBeforePost,channels,inventory);}
    }
    record Frame(List<Effect> effects,Effect colour,Effect radial) {
        static final Frame EMPTY=new Frame(List.of(),null,null);
    }
    /** Each cast keeps its precise local origin. Projection and distance use
     * that cast's view; only positions handed to the common screen draw shift.
     */
    interface Sample {
        int handle(); int selectedActor(); NativeSolarObjectChannels.Snapshot channels(); NativeSolarLightView.Routes routes();
        NativeSolarWork23.Definition source(); float selectedDuration(); NativeSolarWork23 work(); NativeSolarWorkClock.State clock();
    }
    record Input(int handle,NativeSolarWork23.Definition source,float selectedDuration,NativeSolarWork23 work,
                 NativeSolarWorkClock.State clock,NativeSolarObjectChannels.Snapshot channels,int selectedActor,
                 NativeSolarLightView.Routes routes) implements Sample {}
    record View(List<NativeSolarMcAuxScenes.Screen> instances,NativeSolarMcFrameBindings.Frame frame,
                int actualViewerActor,float[] commonOriginOffset,List<Input> direct,float scaleToCommon,long inventory) {
        View(List<NativeSolarMcAuxScenes.Screen> instances,NativeSolarMcFrameBindings.Frame frame,
             int actualViewerActor,float[] commonOriginOffset,List<Input> direct,float scaleToCommon) {
            this(instances,frame,actualViewerActor,commonOriginOffset,direct,scaleToCommon,0);
        }
        // Submission lists are constructed for this view and never appended to after handoff.
        View {
            if(commonOriginOffset.length!=3)throw new IllegalArgumentException("Cast origin offset required"); }
    }
    private record Programs(NativeSolarSourceTfx.Parameter weight,NativeSolarSourceTfx.Parameter effect,long resourceOrder) {}
    private final Map<Integer,Programs> programs=new LinkedHashMap<>();
    private final Set<String> materials=new LinkedHashSet<>();
    private final Set<String> lutTextures=new LinkedHashSet<>();
    private final NativeSolarOriginalMath math;
    Set<String> materials(){return materials;}
    Set<String> lutTextures(){return lutTextures;}

    NativeSolarMcScreenFrame(NativeSolarSourceAssets assets,NativeSolarOriginalMath math) throws IOException {
        this.math=Objects.requireNonNull(math);
        prepare(assets,NativeSolarWork23Sources.ALL);
        prepare(assets,NativeThermiteAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeFusionAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeIncendiaryAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeGrenadeAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeHealingAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeTripmineAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeSwarmAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeThrowingHammerAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeBarricadeAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeSolarWarlockMeleeAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeHammerStrikeAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeProximityKnifeAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeHunterSolarKnifeAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeHammerOfSolAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeBurningMaulAuxiliary.screenDefinitions(assets));
        prepare(assets,NativeBladeBarrageFxAuxiliary.screenDefinitions(assets));
    }
    private void prepare(NativeSolarSourceAssets assets,java.util.Collection<NativeSolarWork23.Definition> definitions)throws IOException {
        for(var work:definitions)if(!programs.containsKey(work.sourceScreen())){
            programs.put(work.sourceScreen(),new Programs(assets.parameterProgram(tag(work.weightProgram())),
                    assets.parameterProgram(tag(work.effectProgram())),programs.size()));
            if(work.firstLut()!=-1)lutTextures.add(tag(work.firstLut()));
            if(work.secondLut()!=-1)lutTextures.add(tag(work.secondLut()));
            if(work.firstMaterial()!=-1)materials.add(tag(work.firstMaterial()));
            if(work.secondMaterial()!=-1)materials.add(tag(work.secondMaterial()));
        }
    }

    Frame collect(List<View> views) {
        int capacity=0;
        for(int i=0;i<views.size();i++){
            var view=views.get(i);
            capacity+=view.direct().size()+view.instances().size();
        }
        if(capacity==0)return Frame.EMPTY;
        var records=new NativeSolarAd9eScreen.ScreenRecord[capacity];
        int active=0;
        for(var view:views) {
            int directCount=view.direct().size(), count=directCount+view.instances().size();
            if(count==0)continue;
        var camera=view.frame().camera();int actualViewerActor=view.actualViewerActor();
        float[] eye=camera.cameraSource();
            var inverse=camera.inverseViewMatrix();
        var clip=camera.clipMatrix();
            Vector4f projected=new Vector4f();
            for(int inputIndex=0;inputIndex<count;inputIndex++){
                Sample instance=inputIndex<directCount?view.direct().get(inputIndex):view.instances().get(inputIndex-directCount);
                var definition=instance.source();
            var source=Objects.requireNonNull(programs.get(instance.source().sourceScreen()));
            int selected=instance.selectedActor();
            if((definition.flags()&2)!=0&&selected!=actualViewerActor)continue;
            var route=instance.routes().resolve(instance.source().originalRoute(),0);
            // 76CAAD reads the transform written by 10EC450 directly, including a
            // named socket's zero-count actor pose. A missing MC pose has no sample.
            var pose=route.pose();
            if(pose==null)continue;
            float[] point=pose.positionScale();
            float dx=eye[0]-point[0],dy=eye[1]-point[1],dz=eye[2]-point[2];
            float distance=sourceLength(dx,dy,dz),inner=definition.inner(),falloff=definition.falloff();
            float range=0,facing=1;
            if(inner+falloff>0&&distance>=SOURCE_EPSILON) {
                // view+C0 is the view's backward axis; camera-effect points
                // toward it for an effect in front of the camera.
                float axisLength=sourceLength(inverse.m20(),inverse.m21(),inverse.m22());
                facing=((inverse.m20()*dx+inverse.m21()*dy)+inverse.m22()*dz)/(distance*axisLength)*0.5f+0.5f;
                if(distance>inner)range=falloff>=SOURCE_EPSILON?clamp((distance-inner)/falloff):1;
            }
            if(range>=1){

                continue;
            }
            float cylinder=cylinderGate(definition,pose,dx,dy,dz);
            float age=instance.work().originalElapsed(instance.clock());
            float normalized=instance.selectedDuration()>0?clamp(age/instance.selectedDuration()):0;
            // Parameter programs consume the same prepared frame scope as their material.
            // Keep the owning view/clock, then overlay only this Work23 instance.
            Map<String,float[]> providers=new HashMap<>();
            put(providers,"77:0:float",range);put(providers,"77:1:float",facing);put(providers,"77:2:float",normalized);put(providers,"77:3:float",age);
            put(providers,"77:5:float",cylinder);put(providers,"77:6:float",1); // Actual source work envelopes are constant one.
            NativeSolarSourceTfx.publishChannels(source.weight().channels(),instance.channels(),providers);
            NativeSolarSourceTfx.publishChannels(source.effect().channels(),instance.channels(),providers);
            providers=NativeRenderBindings.overlay(view.frame().scalarProviders(),providers);
            float[] weightRows=source.weight().bind(providers,math);
            float weight=NativeSolarAd9eScreen.instanceWeight(weightRows,cylinder,1,1);

            if(!(weight>SOURCE_EPSILON))continue;
            int category=definition.category()==-1?(inner+falloff>0?(instance.selectedDuration()>0?2:1)
                    :(instance.selectedDuration()>0?0:3)):definition.category();
            float[] rows=source.effect().bind(providers,math);
            boolean parameterMode=colourMode(rows);
            // Stable MC resource allocation order replaces the native pointer
            // tie-breaker only. Equal source tags still merge as one resource.
            var record=new NativeSolarAd9eScreen.ScreenRecord(instance.source().sourceScreen(),source.resourceOrder(),age,
                    parameterMode,category,definition.priority(),weight);
            clip.transform(projected.set(point[0],point[1],point[2],1));
            float[] commonPoint=point.clone();
            for(int lane=0;lane<3;lane++)commonPoint[lane]=commonPoint[lane]*view.scaleToCommon()+view.commonOriginOffset()[lane];
            var effect=new Effect(instance.handle(),instance.source().sourceScreen(),selected,age,normalized,weight,commonPoint,
                    new float[]{projected.x,projected.y,projected.z,projected.w},rows,providers,
                    definition.firstLut(),definition.secondLut(),definition.firstMaterial(),definition.secondMaterial(),
                    (definition.flags()&8)!=0,instance.channels(),view.inventory());
            record.effect=effect;records[active++]=record;
        }
        }
        if(active==0)return Frame.EMPTY;
        int count=NativeSolarAd9eScreen.aggregate(records,active);
        List<Effect> result=new ArrayList<>(count);
        Effect colour=null,radial=null;
        for(int i=0;i<count;i++) {
            Effect effect=records[i].effect.weighted(records[i].weight);result.add(effect);
            if(colour==null&&effect.colourStrength()>0)colour=effect;
            if(radial==null&&effect.radialStrength()>0)radial=effect;
        }
        return new Frame(java.util.Collections.unmodifiableList(result),colour,radial);
    }
    /** 76A7C1..76A932, actual cylinder definition+18/+1C/+20/+24.
     * 76CB10..CBBE publishes the routed quaternion's Z axis and pose scale.
     * Immutable21D61F0 ->CRT39820 ->302F9C0 supplies .5, not snapshot zero. */
    private float cylinderGate(NativeSolarWork23.Definition definition,NativeSolarWork33.Pose pose,float dx,float dy,float dz) {
        float scale=pose.positionScale()[3],inner=definition.cylinderInner()*scale;
        float outer=definition.cylinderOuter()*scale,cap=definition.cylinderCap()*scale;
        float height=(definition.cylinderHeight()+definition.cylinderCap())*scale;
        if(!(definition.cylinderOuter()>0&&height>0))return 1;
        float[] q=pose.rotation();float x=q[0],y=q[1],z=q[2],w=q[3];
        float ax=(x*z+y*w)*2,ay=(y*z-x*w)*2,az=((w*w-.5f)+z*z)*2;
        float axial=(ax*dx+ay*dy)+az*dz;
        float radial=sourceLength(dx-ax*axial,dy-ay*axial,dz-az*axial);
        if((definition.flags()&4)!=0)axial=Math.abs(axial);
        float lengthWeight=0;
        if(axial>0&&height>axial)lengthWeight=cap>=SOURCE_EPSILON?clamp((height-axial)/cap):1;
        float radialWeight=0;
        if(outer>radial)radialWeight=definition.cylinderOuter()>definition.cylinderInner()?clamp((outer-radial)/(outer-inner)):1;
        return radialWeight*lengthWeight;
    }
    /**775F20: the owned records have no external colour program; mode1
     * depends on their first three evaluated rows, not just row12's LUT gate.
     */
    private static boolean colourMode(float[] rows) {
        for(int i=0;i<3;i++)if(rows[i]!=1)return true;
        for(int i=4;i<12;i++)if(rows[i]!=0)return true;
        return false;
    }
    private float sourceLength(float x,float y,float z) {
        float squared=(y*y+x*x)+z*z,seed=math.reciprocalSqrtEstimate(squared);
        float refined=(0.5f-(0.5f*squared)*(seed*seed))*seed+seed;
        float reciprocal=Float.isNaN(refined)?seed:refined;
        return reciprocal==Float.POSITIVE_INFINITY?0:reciprocal*squared;
    }
    private static void put(Map<String,float[]> values,String key,float value){values.put(key,new float[]{value,value,value,value});}
    private static float clamp(float value){return Math.min(1,Math.max(0,value));}
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    private static String tag(int value){return HEX.toHexDigits(value);}
}
