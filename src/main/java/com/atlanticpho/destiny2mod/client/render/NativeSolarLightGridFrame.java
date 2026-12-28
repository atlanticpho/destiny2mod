package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Original owned-light injection ->96D6A0 cascade blend ->RGB grid encoding.
 * Source-only collector, never registered or admitted to a device. Ambient
 * world lighting and actual camera data are explicit scene bridge inputs.
 */
final class NativeSolarLightGridFrame {
    record Views(List<NativeSolarMaterialGl.ImageView> unsignedGridUavs,
                 List<NativeSolarMaterialGl.TextureView> unsignedGridSrvs,
                 List<NativeSolarMaterialGl.ImageView> floatingGridUavs,
                 List<NativeSolarMaterialGl.TextureView> floatingGridSrvs) {
        Views {
            unsignedGridUavs=List.copyOf(unsignedGridUavs);unsignedGridSrvs=List.copyOf(unsignedGridSrvs);
            floatingGridUavs=List.copyOf(floatingGridUavs);floatingGridSrvs=List.copyOf(floatingGridSrvs);
            if(unsignedGridUavs.size()!=3 || unsignedGridSrvs.size()!=3
                    || floatingGridUavs.size()!=3 || floatingGridSrvs.size()!=3)
                throw new IllegalArgumentException("All three original uint and floating light-grid views required");
            for(int i=0;i<3;i++) {
                if(!unsignedGridUavs.get(i).storage().equals(unsignedGridSrvs.get(i).storage())
                        || !floatingGridUavs.get(i).storage().equals(floatingGridSrvs.get(i).storage())
                        || !unsignedGridSrvs.get(i).dimension().equals("3D") || !unsignedGridSrvs.get(i).scalarKind().equals("uint")
                        || !floatingGridSrvs.get(i).dimension().equals("3D") || !floatingGridSrvs.get(i).scalarKind().equals("float"))
                    throw new IllegalArgumentException("Actual source light-grid aliases or types differ");
            }
        }
    }
    /** Only the probe varies between resolve dispatches. Both paths retain
     * the same immutable base, with private output storage per command. */
    static final class Inputs {
        private final ByteBuffer probe;
        private final NativeSolarSourceTfx.Prepared scope;
        private final Map<String,float[]> scalars,buffers;
        private final Map<String,Object> resources;
        private final NativeSolarSourceTfx.OriginalMath math;
        private final Map<String,NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer> gates;

        Inputs(ByteBuffer probe,NativeSolarSourceTfx.Prepared scope,Map<String,float[]> scalars,Map<String,float[]> buffers,
               Map<String,Object> resources,NativeSolarSourceTfx.OriginalMath math,
               Map<String,NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer> gates){
            this(probe,scope,scalars,buffers,resources,math,gates,false);
        }
        Inputs(NativeSolarMcLightFrame.Frame frame,Map<String,Object> resources,NativeSolarSourceTfx.OriginalMath math,
               Map<String,NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer> gates){
            this(frame.probe96(),frame.scope26(),frame.scalarsForBinding(),frame.buffersForBinding(),resources,math,gates,true);
        }
        private Inputs(ByteBuffer probe,NativeSolarSourceTfx.Prepared scope,Map<String,float[]> scalars,Map<String,float[]> buffers,
               Map<String,Object> resources,NativeSolarSourceTfx.OriginalMath math,
               Map<String,NativeSolarOwnedMaterialBindings.OriginalMaterialCBuffer> gates,boolean captured){
            if(probe==null||probe.remaining()!=0x70||scope==null||scalars==null||buffers==null||resources==null||math==null||gates==null)
                throw new IllegalArgumentException("Complete original light scene snapshot and native material gates required");
            this.probe=captured?probe:copyProbe(probe);
            this.scope=scope;
            this.scalars=captured?scalars:NativeRenderBindings.copyRows(scalars);
            this.buffers=captured?buffers:NativeRenderBindings.copyRows(buffers);
            this.resources=NativeRenderBindings.snapshot(resources);
            this.math=math;
            this.gates=Map.copyOf(gates);
        }
        ByteBuffer originalProbe96(){return probe.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);}
        Map<String,float[]> actualScalarProviders(){return NativeRenderBindings.copyRows(scalars);}
        Map<String,float[]> actualFrameConstantBuffers(){return NativeRenderBindings.copyRows(buffers);}
    }
    sealed interface Step permits Compute,Unbind {}
    record Compute(NativeSolarMaterialGl.SourceComputeCommand command) implements Step {}
    record Unbind(NativeSolarMaterialGl.StorageIdentity allocation) implements Step {}
    record Frame(List<Step> steps,List<NativeSolarMaterialGl.TextureView> originalPublishedFloatingGrids,
                 ByteBuffer originalProbe96AfterResolve) {
        Frame {
            steps=List.copyOf(steps);originalPublishedFloatingGrids=List.copyOf(originalPublishedFloatingGrids);
            originalProbe96AfterResolve=copyProbe(originalProbe96AfterResolve).asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);
        }
        @Override public ByteBuffer originalProbe96AfterResolve() { return originalProbe96AfterResolve.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN); }
    }
    private NativeSolarLightGridFrame() {}

    /** The caller's owned commands already retain19000A0/110C290 source
     * transform, bounds, gate and original dispatch dimensions. They are not
     * replaced by a guessed world-space light or an extra full-grid dispatch.
     */
    static Frame assemble(List<NativeSolarMaterialGl.SourceComputeCommand> originalOwnedLightCommands,
                          boolean actual9815E0AllowsResolve,Views views,Inputs inputs,
                          NativeSolarOwnedParticleRuntime.StageSource sourceD1F5,
                          NativeSolarOwnedParticleRuntime.StageSource sourceD1F1) {
        if(originalOwnedLightCommands==null || views==null || inputs==null
                || sourceD1F5==null || sourceD1F1==null
                || !sourceD1F5.material().equals("80C0D1F5") || !sourceD1F1.material().equals("80C0D1F1"))
            throw new IllegalArgumentException("Actual original owned-light/8C/8B source graph required");
        List<Step> steps=new ArrayList<>();for(var command:originalOwnedLightCommands)steps.add(new Compute(command));
        ByteBuffer probe=copyProbe(inputs.originalProbe96());
        if(!actual9815E0AllowsResolve)return new Frame(steps,List.of(),probe.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN));
        int width=truncate(probe.getFloat(0x20)),height=truncate(probe.getFloat(0x24));
        int cellsZ=truncate(probe.getFloat(0x28)),cascades=truncate(probe.getFloat(0x50));
        //96E0C6..96E163: reverse native cascade order; +58 persists the last
        //actual write. An empty loop retains the supplied previous source value.
        var grid=probeRows(probe,1f);
        var scalars=NativeRenderBindings.duringBind(inputs.scalars,grid);
        // prepareGrid bound all three unsigned grids for the initial dispatch.
        for(int cascade=cascades-1;cascade>=0;cascade--) {
            probe.putFloat(0x58,(float)cascade);
            java.util.Arrays.fill(grid.get("96:22:float"),(float)cascade);
            steps.add(new Compute(bind(sourceD1F5,scalars,inputs,inputs.resources,(width*6)>>>3,height>>>3,cellsZ)));
        }
        //96E192 ->18D5360 precedes uint-grid SRV binding and floating UAVs.
        for(var image:views.unsignedGridUavs())steps.add(new Unbind(image.storage()));
        Map<String,Object> resources=new HashMap<>(inputs.resources);
        for(int i=0;i<3;i++) {
            resources.put(GRID_SRV.get(i),new NativeSolarOwnedMaterialBindings.SourceResourceView("3D","uint",views.unsignedGridSrvs().get(i)));
            resources.put(GRID_UAV.get(i),new NativeSolarOwnedMaterialBindings.SourceResourceView("3D","float",views.floatingGridUavs().get(i)));
        }
        //96E25C..96E292 retains the original extra z slice; it is not rounded
        //to a texture size or replaced with a particle-dependent count.
        steps.add(new Compute(bind(sourceD1F1,scalars,inputs,resources,width>>>3,height>>>3,cellsZ*cascades+1)));
        for(var image:views.floatingGridUavs())steps.add(new Unbind(image.storage()));
        return new Frame(steps,views.floatingGridSrvs(),probe.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN));
    }

    private static NativeSolarMaterialGl.SourceComputeCommand bind(NativeSolarOwnedParticleRuntime.StageSource material,
                     Map<String,float[]> scalars,Inputs inputs,Map<String,Object> resources,int x,int y,int z) {
        var gate=inputs.gates.get(material.material());
        if(gate==null)throw new IllegalArgumentException("Actual native light material CB gate producer unresolved");
        float[] gridConstants=NativeSolarSourceTfx.bind(inputs.scope,scalars,inputs.math);
        var buffers=NativeRenderBindings.duringBind(inputs.buffers,Map.of("C_cb3",gridConstants));
        var bound=NativeSolarOwnedMaterialBindings.bindActual(material.prepared("Compute"),scalars,buffers,resources,inputs.math,gate);
        return new NativeSolarMaterialGl.SourceComputeCommand(material.material(),bound,x,y,z);
    }
    private static ByteBuffer copyProbe(ByteBuffer source) {
        ByteBuffer copy=ByteBuffer.allocate(0x70).order(ByteOrder.LITTLE_ENDIAN);copy.put(source.duplicate()).flip();return copy;
    }
    // Scope 96 has five vectors and five replicated scalar lanes. The world
    // grid scales only coordinates, cell size and the two fade distances.
    static final List<String> GRID_UAV=List.of("67:25:uav","67:26:uav","67:27:uav");
    private static final List<String> GRID_SRV=List.of("38:0:texture","38:1:texture","38:2:texture");
    private static final String[] VECTORS={"96:0:vec4","96:1:vec4","96:2:vec4","96:3:vec4","96:4:vec4"};
    private static final String[] SCALARS={"96:20:float","96:21:float","96:22:float","96:23:float","96:24:float"};
    static Map<String,float[]> probeRows(ByteBuffer probe,float scale){
        Map<String,float[]> values=new HashMap<>(16);
        for(int row=0;row<5;row++){
            var lanes=new float[4];
            for(int i=0;i<4;i++){
                float value=probe.getFloat(row*16+i*4);
                lanes[i]=scale!=1f&&(row==4||row<2&&i<3)?value/scale:value;
            }
            values.put(VECTORS[row],lanes);
        }
        for(int i=0;i<5;i++){
            float value=probe.getFloat(80+4*i);
            NativeSolarMcFrameBindings.scalar(values,SCALARS[i],scale!=1f&&i>=3?value/scale:value);
        }
        return values;
    }
    private static int truncate(float value) {
        if(!Float.isFinite(value) || value<0.0f || value>=0x1.0p31f)
            throw new IllegalArgumentException("Original finite light grid bridge domain required");
        return (int)value;
    }
}
