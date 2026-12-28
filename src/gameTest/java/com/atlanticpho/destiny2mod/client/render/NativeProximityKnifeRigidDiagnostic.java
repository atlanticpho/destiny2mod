package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.*;
import java.nio.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Opt-in equation evidence for the actual indexed C3E523/C33F24 draw.
 * Uses the constants returned by the successful source binder. This is CPU
 * evaluation of that VS, not GPU transform feedback or proof of visible pixels. */
final class NativeProximityKnifeRigidDiagnostic {
    record Projection(long frame,long cast,int projectile,int indices,int uniqueVertices,int projectedVertices,
            double maxRelativeClipError,double maxNdcError,double[] glNdcBounds,double[] pixelBounds,
            double[] worldMcBounds,float[] actualModelRows,float[] actualViewRows,
            Vec3 actualCamera,float actualYaw,float actualPitch,int viewportWidth,int viewportHeight) {}
    private record Context(NativeProximityKnifePresentation.Cast cast,NativeProximityKnifePresentation.Phase phase) {}
    private record Geometry(ByteBuffer vertices,ByteBuffer indices) {}
    private static Context current;
    private static NativeSolarSourceAssets catalog;
    private static Geometry geometry;
    private static final Map<Long,ArrayDeque<Projection>> RECENT=new LinkedHashMap<>();
    static void begin(NativeProximityKnifePresentation.Cast cast,NativeProximityKnifePresentation.Phase phase){
        if(!Boolean.getBoolean("destiny2mod.proximityKnifeFullHarness"))return;
        if(current!=null)throw new IllegalStateException("Nested Proximity knife rigid diagnostic");current=new Context(cast,phase);
    }
    static void end(){current=null;}
    static boolean wanted(JsonObject model,String material){return current!=null&&material.equals("80C33F24")&&model.has("model")&&model.get("model").getAsString().equals("80C3E523");}
    static List<Projection> history(long cast){var rows=RECENT.get(cast);return rows==null?List.of():List.copyOf(rows);}
    private static Geometry geometry(NativeSolarSourceAssets assets,JsonObject mesh)throws IOException{
        if(catalog==assets&&geometry!=null)return geometry;
        String vertex=null,index=null;for(var v:mesh.getAsJsonArray("buffers")){var r=v.getAsJsonObject();if(r.get("role").getAsString().equals("vertex0"))vertex=r.get("tag").getAsString();if(r.get("role").getAsString().equals("indices"))index=r.get("tag").getAsString();}
        if(!"80C34633".equals(vertex)||!"80C34638".equals(index)||assets.modelBufferStride(vertex)!=24)throw new IOException("Actual C3E523 rigid stream ABI differs");
        var stage=assets.stageText("80C33F24","Vertex");var actual=NativeSolarTextureOriginAdapter.adapt(stage.originalWrapper(),stage.originalAbi());
        if(!actual.contains("gl_Position=vec4(o5.x,o5.y,2.0*o5.z-o5.w,o5.w)"))throw new IOException("Actual compiled C33F24 position wrapper differs from its checked MC adapter");
        geometry=new Geometry(ByteBuffer.wrap(assets.modelBuffer(vertex)).order(ByteOrder.LITTLE_ENDIAN),ByteBuffer.wrap(assets.modelBuffer(index)).order(ByteOrder.LITTLE_ENDIAN));catalog=assets;return geometry;
    }
    static void record(NativeSolarSourceAssets assets,JsonObject mesh,JsonObject part,NativeSolarMcFrameBindings.Frame frame,
            NativeSolarOwnedMaterialBindings.BoundStage bound,int width,int height){
        var context=Objects.requireNonNull(current);try{
            if(!part.get("lod").getAsString().equals("GripStock0")||part.get("primitive_type").getAsInt()!=3||part.get("render_stage").getAsInt()!=0)throw new IOException("Actual Proximity base draw selection differs");
            var g=geometry(assets,mesh);var cb=bound.originalConstantBuffers();float[] model=Objects.requireNonNull(cb.get("C_cb1")),view=Objects.requireNonNull(cb.get("C_cb12"));
            if(model.length!=32||view.length!=60)throw new IOException("C33F24 bound VS requires its actual8/15 row ABI");
            int count=part.get("index_count").getAsInt(),first=part.get("index_offset").getAsInt();if((long)(first+count)*2>g.indices.capacity())throw new IOException("C3E523 draw leaves actual index payload");
            double[] ndc=emptyBounds(),world=emptyBounds();double relative=0,ndcError=0;int projected=0;var unique=new HashSet<Integer>();var mcClip=new org.joml.Matrix4f().set(frame.camera().mcClipFromSource());
            for(int i=0;i<count;i++){
                int index=Short.toUnsignedInt(g.indices.getShort((first+i)*2));if((long)index*24+8>g.vertices.capacity())throw new IOException("C3E523 index leaves actual24-byte vertex stream");unique.add(index);
                float[] local=new float[3];for(int axis=0;axis<3;axis++){short s=g.vertices.getShort(index*24+axis*2);float normalized=Math.max(-1,s/32767f);local[axis]=Math.fma(normalized,model[16+axis],model[20+axis]);}
                float[] source=new float[3],offset=new float[3];for(int axis=0;axis<3;axis++){source[axis]=((model[axis]*local[0]+model[4+axis]*local[1])+model[8+axis]*local[2])+model[12+axis];offset[axis]=((model[axis]*local[0]+model[4+axis]*local[1])+model[8+axis]*local[2])+(model[12+axis]-view[28+axis]);}
                var mc=context.cast.space.positionToMc(new Vec3(source[0],source[1],source[2]));include(world,mc.x,mc.y,mc.z);
                float[] clip=new float[4];for(int lane=0;lane<4;lane++)clip[lane]=((view[lane]*offset[0]+view[4+lane]*offset[1])+view[8+lane]*offset[2])+view[56+lane];
                // MaterialGl actually compiles TextureOriginAdapter's entry:
                // retain clipY, and only remap source DX Z into GL Z. The
                // pinned packaged wrapper's old -Y is not the final shader.
                double[] gl={clip[0],clip[1],2.*clip[2]-clip[3],clip[3]};var expected=mcClip.transform(new org.joml.Vector4f(source[0],source[1],source[2],1));double[] e={expected.x,expected.y,expected.z,expected.w};
                for(int lane=0;lane<4;lane++)relative=Math.max(relative,Math.abs(gl[lane]-e[lane])/(1+Math.abs(e[lane])));
                if(gl[3]>1e-4&&e[3]>1e-4){projected++;include(ndc,gl[0]/gl[3],gl[1]/gl[3],gl[2]/gl[3]);for(int axis=0;axis<3;axis++)ndcError=Math.max(ndcError,Math.abs(gl[axis]/gl[3]-e[axis]/e[3]));}
            }
            if(projected==0)return;
            double[] pixels={(ndc[0]+1)*.5*width,(1-ndc[4])*.5*height,(ndc[3]+1)*.5*width,(1-ndc[1])*.5*height};var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
            var result=new Projection(GuardianPoseSockets.frame(),context.cast.id.cast(),Objects.requireNonNull(context.cast.release).projectileId(),count,unique.size(),projected,relative,ndcError,ndc,pixels,world,model.clone(),view.clone(),camera.getPosition(),camera.getYRot(),camera.getXRot(),width,height);
            var rows=RECENT.computeIfAbsent(result.cast(),k->new ArrayDeque<>());rows.addLast(result);while(rows.size()>16)rows.removeFirst();while(RECENT.size()>64)RECENT.remove(RECENT.keySet().iterator().next());
        }catch(IOException error){throw new UncheckedIOException("Actual indexed Proximity knife projection is required",error);}
    }
    private static double[] emptyBounds(){return new double[]{Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY};}
    private static void include(double[] b,double x,double y,double z){double[] v={x,y,z};for(int a=0;a<3;a++){b[a]=Math.min(b[a],v[a]);b[a+3]=Math.max(b[a+3],v[a]);}}
    private NativeProximityKnifeRigidDiagnostic(){}
}
