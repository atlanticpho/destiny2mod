package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.*;

/** Opt-in evidence for the actual held C33F24 indexed draw. CPU clip coverage,
 * comparison with the actual pre-draw host depth, and the isolated original
 * opaque GPU output are different observations. No pose/size/shader changes.
 * This class never draws, changes depth tests, or substitutes a hand model. */
final class NativeHunterHeldGeometryDiagnostic {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hunterHeldGeometryProbe")
        &&(Boolean.getBoolean("destiny2mod.hunterSolarKnifeFullHarness")||Boolean.getBoolean("destiny2mod.proximityKnifeFullHarness"));
    private record Key(long cast,NativeSkillMeshAssets.View view){}
    private record Context(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,String model,
            int width,int height,float[] actualHostDepth){}
    private record Geometry(ByteBuffer vertices,ByteBuffer indices){}
    private static final Map<Key,Integer> COUNTS=new LinkedHashMap<>();
    private static final Map<String,Geometry> GEOMETRY=new HashMap<>();
    private static final Map<Key,JsonObject> LATEST=new LinkedHashMap<>();
    private static Context current;

    static void begin(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,String model,
            NativeSolarMcFrameTargets targets,boolean transparent){
        if(!ENABLED||transparent||held.inventoryHash()!=4016776973L&&held.inventoryHash()!=4016776974L)return;
        // Skip the first draw: an opt-in GPU readback plus the harness's first
        // PNG must not consume the entire six-tick MC pre-release window.
        // Observe only a later actual same-cast hand; never move its clock.
        if(!(held.sourceTime()>=2))return;
        if(current!=null)throw new IllegalStateException("Nested actual Hunter held projection probe");
        int limit=2;
        var key=new Key(held.cast(),held.view());if(COUNTS.getOrDefault(key,0)>=limit)return;
        // Read the actual copied hand/world depth before this original opaque
        // model writes it. This is not the earlier world-only sampled depth.
        current=new Context(held,space,model,targets.width(),targets.height(),read(targets.rasterDepth().framebuffer(),GL11.GL_DEPTH_COMPONENT,1,GL11.GL_NONE));
    }
    static void end(){current=null;}
    static boolean wanted(JsonObject model,String material){
        return current!=null&&material.equals("80C33F24")&&model.get("model").getAsString().equals(current.model());
    }
    static JsonObject latest(long cast,NativeSkillMeshAssets.View view){var row=LATEST.get(new Key(cast,view));return row==null?null:row.deepCopy();}

    /** Called only after the actual indexed source draw, with its successful
     * binder constants and its original isolated opaque framebuffer. */
    static void record(NativeSolarSourceAssets assets,JsonObject mesh,JsonObject part,
            NativeSolarMcFrameBindings.Frame frame,NativeSolarOwnedMaterialBindings.BoundStage bound,
            NativeSolarMcFrameTargets targets,NativeSolarMaterialGl.Framebuffer output){
        var context=Objects.requireNonNull(current);try{
            if(!part.get("lod").getAsString().endsWith("0")||part.get("render_stage").getAsInt()!=0
                    ||part.get("primitive_type").getAsInt()!=3||output.colors().size()!=3)
                throw new IOException("Actual own knife opaque LOD0/three-output selection changed");
            var stage=assets.stageText("80C33F24","Vertex");
            String actual=NativeSolarTextureOriginAdapter.adapt(stage.originalWrapper(),stage.originalAbi());
            if(!actual.contains("gl_Position=vec4(o5.x,o5.y,2.0*o5.z-o5.w,o5.w)"))throw new IOException("Actual C33F24 clip adapter changed");
            var g=geometry(assets,mesh,context.model());var cb=bound.originalConstantBuffers();
            float[] model=Objects.requireNonNull(cb.get("C_cb1")),view=Objects.requireNonNull(cb.get("C_cb12"));
            if(model.length!=32||view.length!=60)throw new IOException("Actual C33F24 model/view ABI changed");
            int first=part.get("index_offset").getAsInt(),count=part.get("index_count").getAsInt();
            if(count%3!=0||(long)(first+count)*2>g.indices().capacity())throw new IOException("Knife index range changed");
            var indices=new int[count];var clips=new HashMap<Integer,double[]>();var worlds=new HashMap<Integer,double[]>();
            double[] ndcBounds=emptyBounds(3),worldBounds=emptyBounds(3);double relative=0;
            var expected=new org.joml.Matrix4f().set(frame.camera().mcClipFromSource());
            int projected=0,inside=0;for(int i=0;i<count;i++){
                int index=Short.toUnsignedInt(g.indices().getShort((first+i)*2));indices[i]=index;if(clips.containsKey(index))continue;
                if((long)index*24+8>g.vertices().capacity())throw new IOException("Knife vertex range changed");
                float[] local=new float[3],source=new float[3],offset=new float[3];
                for(int a=0;a<3;a++)local[a]=Math.fma(Math.max(-1,g.vertices().getShort(index*24+a*2)/32767f),model[16+a],model[20+a]);
                for(int a=0;a<3;a++){
                    source[a]=((model[a]*local[0]+model[4+a]*local[1])+model[8+a]*local[2])+model[12+a];
                    offset[a]=((model[a]*local[0]+model[4+a]*local[1])+model[8+a]*local[2])+(model[12+a]-view[28+a]);
                }
                float[] clip=new float[4];for(int lane=0;lane<4;lane++)clip[lane]=((view[lane]*offset[0]+view[4+lane]*offset[1])+view[8+lane]*offset[2])+view[56+lane];
                double[] gl={clip[0],clip[1],2.*clip[2]-clip[3],clip[3]};clips.put(index,gl);
                var e=expected.transform(new org.joml.Vector4f(source[0],source[1],source[2],1));double[] check={e.x,e.y,e.z,e.w};
                for(int lane=0;lane<4;lane++)relative=Math.max(relative,Math.abs(gl[lane]-check[lane])/(1+Math.abs(check[lane])));
                var mc=context.space().positionToMc(new Vec3(source[0],source[1],source[2]));double[] world={mc.x,mc.y,mc.z};worlds.put(index,world);include(worldBounds,world);
                if(gl[3]>0){projected++;double[] ndc={gl[0]/gl[3],gl[1]/gl[3],gl[2]/gl[3]};include(ndcBounds,ndc);if(Arrays.stream(ndc).allMatch(v->Math.abs(v)<=1))inside++;}
            }
            boolean cull=GL11.glIsEnabled(GL11.GL_CULL_FACE);int cullMode=GL11.glGetInteger(GL11.GL_CULL_FACE_MODE),front=GL11.glGetInteger(GL11.GL_FRONT_FACE);
            var cpuDepth=new double[context.width()*context.height()];Arrays.fill(cpuDepth,Double.POSITIVE_INFINITY);
            int clippedTriangles=0;for(int i=0;i<count;i+=3){
                List<double[]> polygon=new ArrayList<>(List.of(clips.get(indices[i]),clips.get(indices[i+1]),clips.get(indices[i+2])));
                polygon=clip(polygon);if(polygon.size()<3)continue;clippedTriangles++;
                for(int j=1;j+1<polygon.size();j++)raster(polygon.getFirst(),polygon.get(j),polygon.get(j+1),cpuDepth,context.width(),context.height(),cull,cullMode,front);
            }
            int covered=0,pass=0,failed=0;double[] coverageBounds=emptyBounds(2),passedBounds=emptyBounds(2);
            int depthFunc=GL11.glGetInteger(GL11.GL_DEPTH_FUNC);boolean depthEnabled=GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
            for(int i=0;i<cpuDepth.length;i++)if(Double.isFinite(cpuDepth[i])){
                covered++;include(coverageBounds,new double[]{i%context.width(),context.height()-1-i/context.width()});
                if(!depthEnabled||depthPass(cpuDepth[i],context.actualHostDepth()[i],depthFunc)){
                    pass++;include(passedBounds,new double[]{i%context.width(),context.height()-1-i/context.width()});
                }else failed++;
            }
            // Attachment1 was cleared toRGBA0 and contains only this actual
            // original opaque pass. Its encoded normal RGB is the same real
            // coverage discriminator used by composeSurface, not alpha guesses.
            float[] normal=read(output,GL11.GL_RGBA,4,GL30.GL_COLOR_ATTACHMENT1);
            int gpu=0,nonfinite=0;double[] gpuBounds=emptyBounds(2);for(int i=0;i<cpuDepth.length;i++){
                boolean finite=true;for(int lane=0;lane<4;lane++)finite&=Float.isFinite(normal[i*4+lane]);if(!finite){nonfinite++;continue;}
                if(normal[i*4]!=0||normal[i*4+1]!=0||normal[i*4+2]!=0){gpu++;include(gpuBounds,new double[]{i%context.width(),context.height()-1-i/context.width()});}
            }
            var held=context.held();var mc=Minecraft.getInstance();var row=new JsonObject();var gson=new Gson();
            row.addProperty("frame",held.frame());row.addProperty("cast",held.cast());row.addProperty("inventory_hash",held.inventoryHash());row.addProperty("owner",held.ownerId());row.addProperty("action",held.actionKind());row.addProperty("view",held.view().name());row.addProperty("actual_action_source_age_ticks",held.sourceTime());row.addProperty("actual_game_tick",mc.level.getGameTime());row.addProperty("model",context.model());row.addProperty("material","80C33F24");row.addProperty("viewport_width",context.width());row.addProperty("viewport_height",context.height());
            row.add("actual_bound_cb1",gson.toJsonTree(model));row.add("actual_bound_cb12",gson.toJsonTree(view));row.add("actual_captured_held_affine",gson.toJsonTree(held.heldLocalBlocksToWorldRelative().get(new float[16])));row.add("actual_captured_projection",gson.toJsonTree(held.projection().get(new float[16])));row.add("actual_world_bounds_MC",gson.toJsonTree(worldBounds));row.addProperty("actual_camera",held.cameraOrigin().toString());
            row.addProperty("indices",count);row.addProperty("unique_vertices",clips.size());row.addProperty("vertices_in_front",projected);row.addProperty("vertices_in_full_clip",inside);row.addProperty("clipped_nonempty_source_triangles",clippedTriangles);row.addProperty("bound_VS_vs_MC_reference_max_relative_clip_error",relative);row.add("bound_VS_NDC_bounds",finiteBounds(gson,ndcBounds));
            row.addProperty("CPU_reference_covered_pixels",covered);row.add("CPU_reference_pixel_bounds",finiteBounds(gson,coverageBounds));row.addProperty("CPU_reference_host_depth_pass_pixels",pass);row.addProperty("CPU_reference_host_depth_fail_pixels",failed);row.add("CPU_reference_host_depth_pass_bounds",finiteBounds(gson,passedBounds));row.addProperty("CPU_depth_reference_tolerance",2e-6);
            row.addProperty("actual_GPU_opaque_normal_nonzero_pixels",gpu);row.add("actual_GPU_opaque_pixel_bounds",finiteBounds(gson,gpuBounds));row.addProperty("actual_GPU_normal_nonfinite_pixels",nonfinite);row.addProperty("actual_GL_cull_enabled",cull);row.addProperty("actual_GL_cull_mode",cullMode);row.addProperty("actual_GL_front_face",front);row.addProperty("actual_GL_depth_enabled",depthEnabled);row.addProperty("actual_GL_depth_func",depthFunc);row.addProperty("actual_GL_polygon_offset_fill",GL11.glIsEnabled(GL11.GL_POLYGON_OFFSET_FILL));
            row.addProperty("CPU_reference_boundary","Original triangles clipped/rasterized at pixel centers using actual bound constants and GL culling. Diagnostic CPU reference lacks GL fixed-point/subpixel edge rules and polygon depth bias; it is not GPU coverage.");
            row.addProperty("GPU_boundary","Actual original isolated opaque normal output after the real host depth test. Nonzero proves GPU fragments, not final composition visibility or visual acceptance. This probe never disables depth or redraws source geometry.");
            var grip=NativeHunterSolarKnifeHeldSource.sourceGripEvidence(held);row.add("actual_source_grip",grip);
            row.addProperty("source_grip_recovered",grip.get("source_grip_recovered").getAsBoolean());row.addProperty("native_held_factory_recovered",false);row.addProperty("native_FP_locator_selection_recovered",false);row.addProperty("visual_acceptance_passed",false);
            var key=new Key(held.cast(),held.view());COUNTS.merge(key,1,Integer::sum);LATEST.put(key,row);while(LATEST.size()>16)LATEST.remove(LATEST.keySet().iterator().next());while(COUNTS.size()>32)COUNTS.remove(COUNTS.keySet().iterator().next());
            Path out=mc.gameDirectory.toPath().resolve("hunter-held-geometry-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));Files.createDirectories(out);Files.writeString(out.resolve("actual_bound_geometry.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        }catch(IOException error){throw new UncheckedIOException("Actual held knife geometry diagnostic failed",error);}
    }
    private static Geometry geometry(NativeSolarSourceAssets assets,JsonObject mesh,String model)throws IOException{
        var old=GEOMETRY.get(model);if(old!=null)return old;String vb=null,ib=null;
        for(var item:mesh.getAsJsonArray("buffers")){var b=item.getAsJsonObject();if(b.get("role").getAsString().equals("vertex0"))vb=b.get("tag").getAsString();if(b.get("role").getAsString().equals("indices"))ib=b.get("tag").getAsString();}
        if(vb==null||ib==null||assets.modelBufferStride(vb)!=24)throw new IOException("Actual knife layout7 stream absent");
        var value=new Geometry(ByteBuffer.wrap(assets.modelBuffer(vb)).order(ByteOrder.LITTLE_ENDIAN),ByteBuffer.wrap(assets.modelBuffer(ib)).order(ByteOrder.LITTLE_ENDIAN));GEOMETRY.put(model,value);return value;
    }
    private static float[] read(NativeSolarMaterialGl.Framebuffer fbo,int format,int lanes,int attachment){
        int oldFbo=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldRead=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int align=GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT),row=GL11.glGetInteger(GL11.GL_PACK_ROW_LENGTH),skipX=GL11.glGetInteger(GL11.GL_PACK_SKIP_PIXELS),skipY=GL11.glGetInteger(GL11.GL_PACK_SKIP_ROWS);
        try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,4);GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,0);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,0);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,fbo.framebuffer());if(attachment!=GL11.GL_NONE)GL11.glReadBuffer(attachment);
            float[] values=new float[fbo.originalWidth()*fbo.originalHeight()*lanes];GL11.glReadPixels(0,0,fbo.originalWidth(),fbo.originalHeight(),format,GL11.GL_FLOAT,values);return values;
        }finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldFbo);GL11.glReadBuffer(oldRead);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT,align);GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,row);GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS,skipX);GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS,skipY);}
    }
    private static JsonElement finiteBounds(Gson gson,double[] b){return Arrays.stream(b).allMatch(Double::isFinite)?gson.toJsonTree(b):JsonNull.INSTANCE;}
    private static double[] emptyBounds(int n){double[] v=new double[n*2];Arrays.fill(v,0,n,Double.POSITIVE_INFINITY);Arrays.fill(v,n,n*2,Double.NEGATIVE_INFINITY);return v;}
    private static void include(double[] b,double[] p){for(int i=0;i<p.length;i++){b[i]=Math.min(b[i],p[i]);b[i+p.length]=Math.max(b[i+p.length],p[i]);}}
    private static List<double[]> clip(List<double[]> p){
        for(int lane=0;lane<3;lane++)for(int sign:new int[]{1,-1}){if(p.isEmpty())return p;var q=new ArrayList<double[]>();var a=p.getLast();double da=a[3]+sign*a[lane];
            for(var b:p){double db=b[3]+sign*b[lane];if((da>=0)!=(db>=0)){double t=da/(da-db);var cut=new double[4];for(int k=0;k<4;k++)cut[k]=a[k]+(b[k]-a[k])*t;q.add(cut);}if(db>=0)q.add(b);a=b;da=db;}p=q;}
        return p;
    }
    private static double edge(double[] a,double[] b,double x,double y){return (b[0]-a[0])*(y-a[1])-(b[1]-a[1])*(x-a[0]);}
    private static void raster(double[] aa,double[] bb,double[] cc,double[] depth,int width,int height,boolean cull,int cullMode,int front){
        double[][] p={aa,bb,cc};for(int i=0;i<3;i++){if(p[i][3]<=0)return;p[i]=new double[]{(p[i][0]/p[i][3]+1)*width*.5,(p[i][1]/p[i][3]+1)*height*.5,(p[i][2]/p[i][3]+1)*.5};}
        var a=p[0];var b=p[1];var c=p[2];double area=edge(a,b,c[0],c[1]);if(Math.abs(area)<1e-12)return;
        boolean face=front==GL11.GL_CCW?area>0:area<0;if(cull&&(cullMode==GL11.GL_FRONT_AND_BACK||cullMode==GL11.GL_FRONT&&face||cullMode==GL11.GL_BACK&&!face))return;
        int x0=Math.max(0,(int)Math.floor(Math.min(a[0],Math.min(b[0],c[0])))),x1=Math.min(width-1,(int)Math.ceil(Math.max(a[0],Math.max(b[0],c[0]))));int y0=Math.max(0,(int)Math.floor(Math.min(a[1],Math.min(b[1],c[1])))),y1=Math.min(height-1,(int)Math.ceil(Math.max(a[1],Math.max(b[1],c[1]))));
        for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){double u=edge(b,c,x+.5,y+.5)/area,v=edge(c,a,x+.5,y+.5)/area,w=1-u-v;if(u>=0&&v>=0&&w>=0){double z=a[2]*u+b[2]*v+c[2]*w;int at=y*width+x;if(z<depth[at])depth[at]=z;}}
    }
    private static boolean depthPass(double candidate,float host,int function){return switch(function){case GL11.GL_LESS->candidate<host+2e-6;case GL11.GL_LEQUAL->candidate<=host+2e-6;case GL11.GL_GREATER->candidate>host-2e-6;case GL11.GL_GEQUAL->candidate>=host-2e-6;case GL11.GL_ALWAYS->true;case GL11.GL_NEVER->false;case GL11.GL_EQUAL->Math.abs(candidate-host)<=2e-6;case GL11.GL_NOTEQUAL->Math.abs(candidate-host)>2e-6;default->throw new IllegalArgumentException("Unknown actual GL depth test");};}
    private NativeHunterHeldGeometryDiagnostic(){}
}
