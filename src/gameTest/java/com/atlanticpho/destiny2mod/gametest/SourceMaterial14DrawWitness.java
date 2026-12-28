package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.ByteOrder;
import java.util.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** Read-only, test-only witness at the real submitted draw. */
public final class SourceMaterial14DrawWitness {
    private static final Gson JSON=new Gson();
    private static final JsonArray ROWS=new JsonArray();
    private static final Set<String> SEEN=new HashSet<>();
    private static JsonObject pending;
    private static Object pixelProbe;
    private static Method changedPixels;
    private static int program;
    private static Object value(Object draw,String name)throws Exception {var m=draw.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(draw);}
    public static JsonArray receipt(){return ROWS.deepCopy();}
    public static void before(MeshData mesh){
        String phase=SourceMaterial14ClientSmoke.pendingDrawPhase();
        if(phase==null||SEEN.contains(phase))return;
        try{
            var q=NativeLensRenderer.class.getDeclaredField("QUEUE");q.setAccessible(true);
            for(var draw:(List<?>)q.get(null)){
                var layer=(NativeLensRenderer.Layer)value(draw,"layer");if(!"80D0307F".equals(layer.material))continue;
                float[] source=(float[])value(draw,"vertices");int[] indices=(int[])value(draw,"indices");
                if(mesh.drawState().vertexCount()!=indices.length)continue;
                var pose=(Matrix4f)value(draw,"pose");var projection=(Matrix4f)value(draw,"projection");
                var bytes=mesh.vertexBuffer().duplicate().order(ByteOrder.nativeOrder());int stride=mesh.drawState().format().getVertexSize();
                float[][] submitted=new float[indices.length][5];boolean matches=true;
                for(int i=0;i<indices.length;i++){
                    int at=i*stride,k=indices[i]*8;var expected=pose.transformPosition(new Vector3f(source[k]/16,source[k+1]/16,source[k+2]/16));
                    for(int axis=0;axis<3;axis++){submitted[i][axis]=bytes.getFloat(at+axis*4);matches&=Math.abs(submitted[i][axis]-expected.get(axis))<.00002f;}
                    submitted[i][3]=bytes.getFloat(at+16);submitted[i][4]=bytes.getFloat(at+20);
                }
                if(!matches)continue;
                var row=new JsonObject();row.addProperty("phase",phase);row.addProperty("queue_matches_actual_vertices",true);
                row.addProperty("material",layer.material);row.add("bones",JSON.toJsonTree(layer.bones));row.addProperty("world",(boolean)value(draw,"world"));
                row.add("actual_submitted_position_uv",JSON.toJsonTree(submitted));row.add("source_vertices",JSON.toJsonTree(source));row.add("source_indices",JSON.toJsonTree(indices));
                row.add("layer_uv_transform",JSON.toJsonTree(layer.uv_transform));
                row.add("captured_pose",JSON.toJsonTree(pose.get(new float[16])));row.add("captured_projection",JSON.toJsonTree(projection.get(new float[16])));
                row.add("captured_objects",JSON.toJsonTree(value(draw,"objects")));row.addProperty("captured_seconds",(double)value(draw,"seconds"));
                int fbo=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);row.addProperty("draw_fbo",fbo);row.addProperty("depth_test",GL11.glIsEnabled(GL11.GL_DEPTH_TEST));
                row.addProperty("depth_function",GL11.glGetInteger(GL11.GL_DEPTH_FUNC));row.addProperty("depth_write",GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK));
                row.addProperty("depth_attachment_type",GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_DEPTH_ATTACHMENT,GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE));
                int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);row.add("viewport",JSON.toJsonTree(viewport));
                var samples=new JsonArray();int previousRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,fbo);
                try{for(int i=0;i+2<submitted.length&&samples.size()<32;i+=3){
                    var a=new Vector4f(submitted[i][0],submitted[i][1],submitted[i][2],1).mul(projection);
                    var b=new Vector4f(submitted[i+1][0],submitted[i+1][1],submitted[i+1][2],1).mul(projection);
                    var c=new Vector4f(submitted[i+2][0],submitted[i+2][1],submitted[i+2][2],1).mul(projection);
                    var t=new JsonObject();t.add("clip",JSON.toJsonTree(new float[][]{{a.x,a.y,a.z,a.w},{b.x,b.y,b.z,b.w},{c.x,c.y,c.z,c.w}}));
                    if(a.w>0&&b.w>0&&c.w>0){
                        float ax=a.x/a.w,bx=b.x/b.w,cx=c.x/c.w,ay=a.y/a.w,by=b.y/b.w,cy=c.y/c.w;
                        t.addProperty("projected_area_pixels",Math.abs((bx-ax)*(cy-ay)-(by-ay)*(cx-ax))*viewport[2]*viewport[3]/8f);
                        float nx=(ax+bx+cx)/3,ny=(ay+by+cy)/3;int x=viewport[0]+(int)((nx*.5f+.5f)*viewport[2]),y=viewport[1]+(int)((ny*.5f+.5f)*viewport[3]);
                        t.addProperty("centroid_x",x);t.addProperty("centroid_y",y);t.addProperty("centroid_vertex_depth",(a.z/a.w+b.z/b.w+c.z/c.w)/6f+.5f);
                        if(x>=viewport[0]&&y>=viewport[1]&&x<viewport[0]+viewport[2]&&y<viewport[1]+viewport[3]){var depth=BufferUtils.createFloatBuffer(1);GL11.glReadPixels(x,y,1,1,GL11.GL_DEPTH_COMPONENT,GL11.GL_FLOAT,depth);t.addProperty("actual_scene_depth",depth.get(0));}
                    }samples.add(t);
                }}finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,previousRead);}
                row.add("actual_triangle_depth_observations",samples);program=RenderSystem.getShader().getId();
                var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeBowPixelProbe");var begin=type.getDeclaredMethod("begin");begin.setAccessible(true);changedPixels=type.getDeclaredMethod("changedRgbPixels");changedPixels.setAccessible(true);
                pixelProbe=begin.invoke(null);pending=row;SEEN.add(phase);return;
            }
        }catch(Exception error){throw new IllegalStateException("Material14 submitted observer",error);}
    }
    public static void after(){
        if(pending==null)return;
        try{
            var uniforms=new JsonObject();for(String name:new String[]{"ProgramMode","Cb8","Cb9","Cb10","Cb11","Cb12","Cb13","Cb14","ModelViewMat","ProjMat"}){
                float[] v=new float[name.endsWith("Mat")?16:name.equals("ProgramMode")?1:4];int at=GL20.glGetUniformLocation(program,name);if(at>=0)GL20.glGetUniformfv(program,at,v);uniforms.add(name,JSON.toJsonTree(v));
            }
            pending.add("actual_gpu_uniforms_after_apply",uniforms);pending.addProperty("actual_direct_hdr_changed_rgb_pixels",(long)changedPixels.invoke(pixelProbe));
            float[] cb8=JSON.fromJson(uniforms.get("Cb8"),float[].class),cb9=JSON.fromJson(uniforms.get("Cb9"),float[].class);
            float[][] submitted=JSON.fromJson(pending.get("actual_submitted_position_uv"),float[][].class);
            var bands=new JsonArray();for(int i=0;i+2<submitted.length;i+=3){
                float u=(submitted[i][3]+submitted[i+1][3]+submitted[i+2][3])/3f,v=(submitted[i][4]+submitted[i+1][4]+submitted[i+2][4])/3f;
                bands.add(JSON.toJsonTree(new float[]{u,v,band(u,cb8),band(v,cb9)}));
            }
            pending.add("triangle_uv_centroid_original_bands",bands);
            ROWS.add(pending);
        }catch(Exception error){throw new IllegalStateException(error);}finally{pending=null;pixelProbe=null;}
    }
    private static float band(float v,float[] c){return Math.max(0,Math.min(1,c[1]*Math.abs(v+c[2])+c[0]));}
}
