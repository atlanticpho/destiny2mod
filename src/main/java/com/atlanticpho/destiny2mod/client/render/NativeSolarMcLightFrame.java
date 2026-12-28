package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.joml.Matrix4f;

/** The fifteen authored Work33 instances, sampled once for the MC frame.
 * Camera/grid placement and full-screen coverage are explicit MC facilities;
 * light definitions, routes, clocks, object channels and both E8/EC programs
 * remain the owned source inputs. This class performs no device operations.
 */
final class NativeSolarMcLightFrame {
    interface Sample {
        int handle(); int selectedActor(); NativeSolarObjectChannels.Snapshot channels(); NativeSolarLightView.Routes routes();
        NativeSolarWork33.Definition source(); NativeSolarWork33 state(); boolean visible();
    }
    record Input(int handle,NativeSolarWork33.Definition source,NativeSolarWork33 state,boolean visible,
                 int selectedActor,NativeSolarObjectChannels.Snapshot channels,NativeSolarLightView.Routes routes) implements Sample {}
    record Group(List<NativeSolarMcAuxScenes.Light> instances,NativeSolarActorState.Registry actors,
                 NativeSolarMcFrameBindings.Frame castFrame,int viewerActor,float[] offsetToCommon,List<Input> direct,float scaleToCommon,boolean roughMcSurface,Set<String> roughMcMaterials) {
        Group(List<NativeSolarMcAuxScenes.Light> instances,NativeSolarActorState.Registry actors,
                 NativeSolarMcFrameBindings.Frame castFrame,int viewerActor,float[] offsetToCommon,List<Input> direct,float scaleToCommon,boolean roughMcSurface) {
            this(instances,actors,castFrame,viewerActor,offsetToCommon,direct,scaleToCommon,roughMcSurface,Set.of());
        }
        Group(List<NativeSolarMcAuxScenes.Light> instances,NativeSolarActorState.Registry actors,
                 NativeSolarMcFrameBindings.Frame castFrame,int viewerActor,float[] offsetToCommon,List<Input> direct,float scaleToCommon) {
            this(instances,actors,castFrame,viewerActor,offsetToCommon,direct,scaleToCommon,false);
        }
        Group(List<NativeSolarMcAuxScenes.Light> instances,NativeSolarActorState.Registry actors,
                 NativeSolarMcFrameBindings.Frame castFrame,int viewerActor,float[] offsetToCommon) {
            this(instances,actors,castFrame,viewerActor,offsetToCommon,List.of(),1);
        }
        Group {
            Objects.requireNonNull(actors);Objects.requireNonNull(castFrame);
            if(offsetToCommon.length!=3)throw new IllegalArgumentException("Cast-to-common translation required");
            roughMcMaterials=Set.copyOf(roughMcMaterials);
            if(!roughMcSurface&&!roughMcMaterials.isEmpty())throw new IllegalArgumentException("A material-scoped MC normal policy must be enabled");
            if(!(scaleToCommon>0)||!Float.isFinite(scaleToCommon))throw new IllegalArgumentException("Positive cast-to-common scale required");
        }
    }
    record GridSettings(float sourceCellSize,NativeSolarMcActorGraphBridge.Space space) {
        GridSettings {
            if(!Float.isFinite(sourceCellSize)||sourceCellSize<=0)
                throw new IllegalArgumentException("Positive MC light-grid cell size required");
        }
        static GridSettings forMcSpace(NativeSolarMcActorGraphBridge.Space space) {
            // Host policy: the innermost cells span one MC block. The four
            // source cascades and six basis directions retain their ABI.
            return new GridSettings((float)space.vectorFromMc(NativeSolarMcFrame.X_AXIS).length(),space);
        }
    }
    static final float[] IDENTITY=new Matrix4f().get(new float[16]),ZERO=new float[4],ONE={1,1,1,1};
    record Light(int instance,int sourceTag,String rasterMaterial,String computeMaterial,
                 NativeSolarLightView.Instance sourceView,Map<String,float[]> scalarProviders,
                 NativeSolarGrenadeSourceLighting.OriginalParameterRows parameters,boolean roughMcSurface) {
        Light { scalarProviders=NativeRenderBindings.snapshot(scalarProviders); }
        @Override public Map<String,float[]> scalarProviders(){return NativeRenderBindings.copyRows(scalarProviders);}
        Map<String,float[]> forBinding(){return scalarProviders;}
    }
    static final class Frame {
        private final List<Light> lights;
        private final ByteBuffer probe96;
        private final NativeSolarSourceTfx.Prepared scope26;
        private final float[] gridConstantBuffer;
        private final Map<String,float[]> gridScalars,gridFrameBuffers;
        Frame(List<Light> lights,ByteBuffer probe,NativeSolarSourceTfx.Prepared scope,float[] constants,
              Map<String,float[]> scalars,Map<String,float[]> buffers){
            this(lights,probe,scope,constants,scalars,buffers,false);
        }
        private Frame(List<Light> lights,ByteBuffer probe,NativeSolarSourceTfx.Prepared scope,float[] constants,
                      Map<String,float[]> scalars,Map<String,float[]> buffers,boolean owned){
            this.lights=List.copyOf(lights);
            scope26=scope;
            probe96=owned?probe:copyProbe(probe);
            gridConstantBuffer=owned?constants:constants.clone();
            gridScalars=owned?scalars:NativeRenderBindings.copyRows(scalars);
            gridFrameBuffers=owned?buffers:NativeRenderBindings.copyRows(buffers);
        }
        Frame withLights(List<Light> combined){return new Frame(combined,probe96,scope26,gridConstantBuffer,gridScalars,gridFrameBuffers,true);}
        List<Light> lights(){return lights;}
        NativeSolarSourceTfx.Prepared scope26(){return scope26;}
        ByteBuffer probe96(){return probe96.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);}
        float[] gridConstantBuffer(){return gridConstantBuffer.clone();}
        Map<String,float[]> gridScalars(){return NativeRenderBindings.copyRows(gridScalars);}
        Map<String,float[]> gridFrameBuffers(){return NativeRenderBindings.copyRows(gridFrameBuffers);}
        Map<String,float[]> scalarsForBinding(){return gridScalars;}
        Map<String,float[]> buffersForBinding(){return gridFrameBuffers;}
    }
    record Definition(NativeSolarSourceTfx.Parameter shading,NativeSolarSourceTfx.Parameter visibility,NativeSolarSourceAssets.Stage vertex,
                              NativeSolarSourceAssets.Stage pixel,NativeSolarSourceAssets.Stage compute,org.joml.Matrix4fc authored) {}
    private final Map<Integer,Definition> definitions;
    private final NativeSolarOriginalMath math;
    private final NativeSolarFloatMath actorMath;
    private final NativeSolarSourceTfx.Prepared scope26;
    private float[] previousGridOrigin;

    NativeSolarMcLightFrame(NativeSolarSourceAssets assets,NativeSolarOriginalMath math,
                            NativeSolarFloatMath actorMath,Map<Integer,Definition> definitions) {
        this.definitions=definitions;
        this.math=Objects.requireNonNull(math);this.actorMath=Objects.requireNonNull(actorMath);
        scope26=assets.framePrograms("player_centered_cascaded_grid").get("Pixel");
    }
    // Source is a heap ByteBuffer. Read in source byte order without a native address.
    static org.joml.Matrix4fc authoredMatrix(ByteBuffer source) {
        return new Matrix4f(
            source.getFloat(0x60),source.getFloat(0x64),source.getFloat(0x68),source.getFloat(0x6c),
            source.getFloat(0x70),source.getFloat(0x74),source.getFloat(0x78),source.getFloat(0x7c),
            source.getFloat(0x80),source.getFloat(0x84),source.getFloat(0x88),source.getFloat(0x8c),
            source.getFloat(0x90),source.getFloat(0x94),source.getFloat(0x98),source.getFloat(0x9c));
    }

    static Map<Integer,Definition> prepareDefinitions(NativeSolarSourceAssets assets) throws IOException {
        var definitions=new LinkedHashMap<Integer,Definition>();
        var thermite=NativeThermiteAuxiliary.lightDefinitions(assets);
        prepareLights(assets,definitions,NativeSolarWork33Sources.ALL);
        prepareLights(assets,definitions,thermite);
        prepareLights(assets,definitions,NativeFusionAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeIncendiaryAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeGrenadeAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeHealingAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeTripmineAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeSwarmAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeThrowingHammerAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeBarricadeAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeSolarWarlockMeleeAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeProximityKnifeAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeHunterSolarKnifeAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeHammerOfSolAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeBurningMaulAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeHunterGoldenFxAuxiliary.lightDefinitions(assets));
        prepareLights(assets,definitions,NativeBladeBarrageFxAuxiliary.lightDefinitions(assets));
        return java.util.Collections.unmodifiableMap(definitions);
    }
    private static void prepareLights(NativeSolarSourceAssets assets,Map<Integer,Definition> definitions,
                                      java.util.Collection<NativeSolarWork33.Definition> works)throws IOException {
        for(var work:works)if(!definitions.containsKey(work.lightTag())) {
            var source=bytes(work.originalLight());String raster=tag(source.getInt(0xd0)),compute=tag(source.getInt(0xe0));
            definitions.put(work.lightTag(),new Definition(assets.parameterProgram(tag(source.getInt(0xe8))),
                    assets.parameterProgram(tag(source.getInt(0xec))),assets.stage(raster,"Vertex"),
                    assets.stage(raster,"Pixel"),assets.stage(compute,"Compute"),authoredMatrix(source)));
        }
    }

    /** Every cast owns its source identity/coordinate origin. Only the final
     * sampled pose is translated to the common camera/grid; clocks, namespaces
     * and viewer/parent admission continue to use that cast's actual registry.
     */
    Frame collect(List<Group> groups,NativeSolarMcFrameBindings.Frame frame,boolean mcFirstPerson,GridSettings grid) {
        Objects.requireNonNull(groups);Objects.requireNonNull(frame);Objects.requireNonNull(grid);
        var camera=frame.camera();float[] eye=camera.cameraSource();
        List<Light> lights=new ArrayList<>();
        // Original19000A0 writes camera-relative world transforms. Its PS
        // reconstructs that same space from depth; using absolute inverse VP
        // here would mix positions as soon as the camera leaves world origin.
        Matrix4f cameraRelative=new Matrix4f().translation(-eye[0],-eye[1],-eye[2]);
        var pixel=new Matrix4f().set(frame.scalarProviders().get("2:40:mat4"));
        float[] pixelToRelative=cameraRelative.mul(pixel,pixel).get(new float[16]);
        for(var group:groups) {
            int directCount=group.direct().size(), count=directCount+group.instances().size();
            if(count==0)continue;
        var viewer=new NativeSolarLightView.Viewer(group.viewerActor(),mcFirstPerson?0:1,group.castFrame().camera().cameraSource());
            for(int inputIndex=0;inputIndex<count;inputIndex++){
                Sample instance=inputIndex<directCount?group.direct().get(inputIndex):group.instances().get(inputIndex-directCount);
                if(!instance.visible())continue;
                int selectedActor=instance.selectedActor();
                var channels=instance.channels();
            var definition=Objects.requireNonNull(definitions.get(instance.source().lightTag()),"Non-owned MC light");
            // A newly selected Hammer PS must have its actual normal-length
            // consumer checked before inheriting this MC surface adaptation.
            if(group.roughMcSurface()&&!group.roughMcMaterials().isEmpty()
                &&!group.roughMcMaterials().contains(definition.pixel().material()))
                throw new IllegalArgumentException("Unreviewed rough-MC-normal light PS "+definition.pixel().material());
            var sampled=NativeSolarLightView.sample(instance.state(),group.actors(),selectedActor,viewer,instance.routes(),actorMath);
            if((sampled.flags()&1)!=0)continue;
            Map<String,float[]> providers=new HashMap<>();
            providers.put("2:40:mat4",pixelToRelative);
            float[] commonPosition=sampled.pose().positionScale();
            for(int i=0;i<4;i++)commonPosition[i]*=group.scaleToCommon();
            Matrix4f world=poseMatrix(sampled.pose().rotation(),commonPosition);
            float[] shift=group.offsetToCommon();world.m30(world.m30()+shift[0]);world.m31(world.m31()+shift[1]);world.m32(world.m32()+shift[2]);
            Matrix4f relative=cameraRelative.mul(world,new Matrix4f());
            providers.put("4:8:mat4",relative.get(new float[16]));
            //190063E..190087A: authored matrix+60 is composed with the
            //instance and camera-relative frame, then inverted for cookies.
            providers.put("4:4:mat4",relative.mul(definition.authored()).invert().get(new float[16]));
            scalar(providers,"4:68:float",1.0f); // MC view-distance fade: visible source lights are admitted in full.
            scalar(providers,"4:70:float",sampled.age());
            scalar(providers,"4:71:float",commonPosition[3]); //19005AB pose+1C, in the common distance unit.
            // 190F914 -> instance28 -> 1900590. MC daylight already contributes
            // to the LDR floor. Squall W3 and W5 overlap W21 then W22 at the
            // caster, so apportion one light budget across these three sources.
            // Leave the two release flashes (W6/W7) and other owners unchanged.
            float radiance=sampled.intensity();
            if(instance.source().sequence()==0x80C31556){
                radiance=switch(instance.source().workIndex()){
                    case 3,5,21,22 -> radiance/3f;
                    default -> radiance;
                };
            }
            scalar(providers,"4:72:float",radiance);
            // MC raster geometry is a full-screen triangle. Original PS still
            //performs the source sphere/cookie attenuation at every pixel.
            providers.put("15:0:mat4",IDENTITY);
            providers.put("67:14:vec4",ZERO);
                        NativeSolarSourceTfx.publishChannels(definition.shading().channels(),channels,providers);
            NativeSolarSourceTfx.publishChannels(definition.visibility().channels(),channels,providers);
            NativeSolarSourceTfx.publishChannels(definition.vertex().prepared().objectChannels(),channels,providers);
            NativeSolarSourceTfx.publishChannels(definition.pixel().prepared().objectChannels(),channels,providers);
            NativeSolarSourceTfx.publishChannels(definition.compute().prepared().objectChannels(),channels,providers);
            providers=NativeRenderBindings.overlay(frame.scalarProviders(),providers);
            var parameters=new NativeSolarGrenadeSourceLighting.OriginalParameterRows(
                    definition.shading().bind(providers,math),definition.visibility().bind(providers,math));
            lights.add(new Light(instance.handle(),instance.source().lightTag(),definition.pixel().material(),
                    definition.compute().material(),sampled,providers,parameters,group.roughMcSurface()));
        }
        }
        return layout(lights,frame,grid);
    }

    Frame layout(List<Light> lights,NativeSolarMcFrameBindings.Frame frame,GridSettings grid) {
        float[] eye=frame.camera().cameraSource();
        ByteBuffer probe=ByteBuffer.allocate(0x70).order(ByteOrder.LITTLE_ENDIAN);
        put4(probe,0,eye);put4(probe,0x10,previousGridOrigin==null?eye:previousGridOrigin);previousGridOrigin=eye;
        probe.putFloat(0x20,32).putFloat(0x24,32).putFloat(0x28,16).putFloat(0x2c,0);
        probe.putFloat(0x30,32).putFloat(0x34,32).putFloat(0x38,65).putFloat(0x3c,0);
        float cell=grid.sourceCellSize();probe.putFloat(0x40,cell).putFloat(0x44,cell).putFloat(0x48,cell).putFloat(0x4c,cell);
        probe.putFloat(0x50,4);probe.putFloat(0x54,1);probe.putFloat(0x58,0);
        float outer=16*cell*8;probe.putFloat(0x5c,outer);probe.putFloat(0x60,outer*0.9f);
        //64..6F are padding in this MC-owned allocation, never source defaults.
        var scalars=NativeRenderBindings.overlay(frame.scalarProviders(),NativeSolarLightGridFrame.probeRows(probe,1f));
        float[] constants=NativeSolarSourceTfx.bind(scope26,scalars,math);
        var parentBuffers=frame.computeBuffers();
        //The z0 reservoir has its own32x32 MC view. This also makes the
        //source shader's coordinate*viewSize/32 sampling address that view.
        float[] gridView=parentBuffers.get("C_cb12").clone();
        if(gridView.length<52)throw new IllegalStateException("Complete original light view CB required");
        gridView[48]=32;gridView[49]=32;gridView[50]=1.0f/32;gridView[51]=1.0f/32;
        var buffers=NativeRenderBindings.overlay(parentBuffers,Map.of("C_cb3",constants,"C_cb12",gridView));
        return new Frame(lights,probe,scope26,constants,scalars,buffers,true);
    }

    private static Matrix4f poseMatrix(float[] q,float[] p) {
        float[] result=new float[16];
        NativeSolarSpawnTransform.rotateInto(q,p[3],0,0,result,0);
        NativeSolarSpawnTransform.rotateInto(q,0,p[3],0,result,4);
        NativeSolarSpawnTransform.rotateInto(q,0,0,p[3],result,8);
        result[12]=p[0];result[13]=p[1];result[14]=p[2];result[15]=1;return new Matrix4f().set(result);
    }
    private static void scalar(Map<String,float[]> p,String key,float value){p.put(key,new float[]{value,value,value,value});}
    private static void put4(ByteBuffer target,int offset,float[] value){for(int i=0;i<4;i++)target.putFloat(offset+i*4,value[i]);}
    private static ByteBuffer bytes(byte[] data){return ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);}
    private static String tag(int value){return java.util.HexFormat.of().withUpperCase().toHexDigits(value);}
    private static ByteBuffer copyProbe(ByteBuffer source){ByteBuffer copy=ByteBuffer.allocate(0x70).order(ByteOrder.LITTLE_ENDIAN);copy.put(source.duplicate()).flip();return copy.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);}
}
