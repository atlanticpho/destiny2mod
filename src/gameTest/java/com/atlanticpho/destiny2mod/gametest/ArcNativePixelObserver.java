package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion;
import com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeSocketSource;
import com.mojang.blaze3d.platform.NativeImage;
import java.lang.reflect.Method;
import java.nio.FloatBuffer;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Opt-in readback immediately around the unchanged real GL draw.
 * Work3 normal-view records actual inputs only. Work8 normal-view measures
 * geometry1's actual HDR contribution; material identities never share credit. */
public final class ArcNativePixelObserver {
    private static final String WORK3="80C34A95",WORK8="80C34AB6";
    private record Key(long cast,String material){}
    private record BodyKey(long session,long cast,long frame,int clip){}
    private record Draw(Key key,int width,int height,Object geometry,boolean farObserver,
            Map<String,Object> body,Map<String,Object> socket,boolean skinConsumed){}
    private record Sample(Draw draw,int framebuffer,FloatBuffer before,Map<String,Object> actualInputs,Map<String,Object> actualCall){}
    private static Draw current;
    private static long appliedFarCast;
    private static net.minecraft.world.phys.Vec3 appliedFarPosition;
    private static final List<Map<String,Object>> ROWS=new ArrayList<>();
    private static final Map<Key,Integer> ATTEMPTS=new HashMap<>(),NORMAL_ATTEMPTS=new HashMap<>();
    private static final Set<Key> CHANGED=new HashSet<>();
    private static final Set<BodyKey> ACTUAL_SKIN=new HashSet<>();
    private static Object call(Object o,String name)throws ReflectiveOperationException {Method m=o.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);}
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.arcNativePixelChecks");}
    private static long number(Map<String,Object> row,String key){return row.get(key)instanceof Number n?n.longValue():Long.MIN_VALUE;}
    private static BodyKey bodyKey(Map<String,Object> source){return new BodyKey(number(source,"session"),number(source,"cast"),number(source,"render_frame"),(int)number(source,"actual_completed_clip_identity"));}
    /** Called only after the actual source clip produced a skin transform,
     * before the smoke's per-tick picture/sample deduplication. */
    public static void actualBodyConsumed(Map<String,Object> source,int clipIdentity){
        if(enabled()&&number(source,"actual_completed_clip_identity")==clipIdentity)ACTUAL_SKIN.add(bodyKey(source));
    }
    public static void begin(Object draw){
        current=null;if(!enabled())return;
        try{String material=String.valueOf(call(draw,"material"));if(!Set.of(WORK3,WORK8).contains(material))return;
            var p=Minecraft.getInstance().player;if(p==null)return;var source=NativeStormsEdgeMotion.snapshot(p);
            if(!Boolean.TRUE.equals(source.get("consumed"))||Boolean.TRUE.equals(source.get("stopped")))return;
            long cast=number(source,"cast");var key=new Key(cast,material);
            boolean applied=appliedFarCast==cast&&appliedFarPosition!=null&&appliedFarPosition.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition())<1e-10;
            if(CHANGED.contains(key)&&(!material.equals(WORK8)||normalWork8WithSocket(cast))||ATTEMPTS.getOrDefault(key,0)>=5||material.equals(WORK3)&&!applied&&NORMAL_ATTEMPTS.getOrDefault(key,0)>0)return;
            var target=call(draw,"targets");
            current=new Draw(key,((Number)call(target,"originalWidth")).intValue(),((Number)call(target,"originalHeight")).intValue(),call(draw,"geometry"),applied,
                new LinkedHashMap<>(source),material.equals(WORK8)?new LinkedHashMap<>(NativeStormsEdgeSocketSource.snapshot(p)):Map.of(),ACTUAL_SKIN.contains(bodyKey(source)));
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Actual Arc pixel observer ABI",e);}
    }
    public static void end(){current=null;}
    public static boolean farReady(long cast){return Boolean.getBoolean("destiny2mod.arcNativeFarObserver")&&NORMAL_ATTEMPTS.getOrDefault(new Key(cast,WORK3),0)>0;}
    public static void farApplied(long cast,net.minecraft.world.phys.Vec3 actual){appliedFarCast=cast;appliedFarPosition=actual;}
    public static Object before(Object device,boolean indexed,int mode,int first,int count,int type,long offset,int base,int instances){
        long observationStarted=System.nanoTime();
        var draw=current;if(draw==null)return null;
        int fbo=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);if(fbo==0)throw new IllegalStateException("Source draw must own a real FBO");
        ATTEMPTS.merge(draw.key(),1,Integer::sum);if(!draw.farObserver())NORMAL_ATTEMPTS.merge(draw.key(),1,Integer::sum);
        var actual=new LinkedHashMap<String,Object>();actual.put("indexed",indexed);actual.put("mode",mode);actual.put("first",first);actual.put("count",count);actual.put("instances",instances);
        actual.put("index_type",indexed?type:null);actual.put("index_offset",indexed?offset:null);actual.put("base_vertex",indexed?base:null);
        actual.put("actual_bound_VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));actual.put("actual_bound_index_buffer",GL11.glGetInteger(GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING));
        try{var g=draw.geometry();boolean same=((Number)call(g,"mode")).intValue()==mode&&((Number)call(g,"count")).intValue()==count&&((Number)call(g,"instances")).intValue()==instances;
            if(indexed)same&=Objects.equals(call(g,"indexType"),type)&&((Number)call(g,"indexOffset")).longValue()==offset&&((Number)call(g,"baseVertex")).intValue()==base
                &&Objects.equals(call(g,"indexBuffer"),actual.get("actual_bound_index_buffer"));
            else same&=call(g,"indexBuffer")==null&&((Number)call(g,"first")).intValue()==first;
            actual.put("matches_actual_geometry_record",same);if(!same)throw new IllegalStateException("Observed GL draw differs from actual source geometry");
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Actual Arc geometry ABI",e);}
        var inputs=actualInputs(draw,device);
        // Never manufacture RGB=0 for a normal-view Work3 input-only sample.
        boolean inputOnly=draw.key().material().equals(WORK3)&&!draw.farObserver();
        Object visibility=inputs.get("original_VS_visibility_scalar");
        boolean clippedWork8=draw.key().material().equals(WORK8)&&visibility instanceof Number v
            &&Float.isFinite(v.floatValue())&&v.floatValue()<Float.intBitsToFloat(0x358637bd);
        // Original Work8 VS explicitly moves a zero-visibility birth record
        // off-screen. Keep the actual inputs; a full HDR readback of that
        // guaranteed-clipped draw can only stall its original 0.4s window.
        inputOnly|=clippedWork8;inputs.put("framebuffer_readback_omitted_for_original_visibility_gate",clippedWork8);
        var before=inputOnly?null:read(draw,fbo);actual.put("observer_before_GL_nanos",System.nanoTime()-observationStarted);
        return new Sample(draw,fbo,before,inputs,actual);
    }
    public static void originalReturned(Object token,long nanos){if(token instanceof Sample s)s.actualCall().put("actual_original_GL_call_nanos",nanos);}
    private static float[] uniform(int program,String name){int location=GL20.glGetUniformLocation(program,name);if(location<0)return null;var value=new float[4];GL20.glGetUniformfv(program,location,value);return value;}
    private static Map<String,Object> actualInputs(Draw draw,Object device){
        try{var field=device.getClass().getDeclaredField("boundRaster");field.setAccessible(true);var pipeline=field.get(device);
            int program=((Number)call(call(pipeline,"vertex"),"program")).intValue();var uniforms=new LinkedHashMap<String,float[]>();
            var names=new ArrayList<>(List.of("C_cb1[0]","C_cb1[1]","C_cb1[2]","C_cb1[3]","C_cb12[7]"));
            if(draw.key().material().equals(WORK3))names.addAll(List.of("C_cb0[9]","C_cb0[116]"));
            else names.addAll(List.of("C_cb1[4]","C_cb1[5]","C_cb1[6]","C_cb0[11]","C_cb0[112]"));
            for(String name:names)uniforms.put(name,uniform(program,name));
            var packed=new LinkedHashMap<String,float[]>();var attributes=new ArrayList<Map<String,Object>>();int old=GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
            try{for(Object attribute:(List<?>)call(draw.geometry(),"vertices")){
                var metadata=new LinkedHashMap<String,Object>();for(String property:List.of("semantic","sourceBuffer","components","glType","normalized","stride","offset","divisor","integer"))metadata.put(property,call(attribute,property));attributes.add(metadata);
                String name=String.valueOf(metadata.get("semantic"));if(!Set.of("TEXCOORD0","TEXCOORD1","TEXCOORD2","TEXCOORD3").contains(name))continue;
                if(((Number)metadata.get("glType")).intValue()!=GL11.GL_FLOAT)continue;
                int components=((Number)metadata.get("components")).intValue();var value=new float[components];
                GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,((Number)metadata.get("sourceBuffer")).intValue());
                GL15.glGetBufferSubData(GL15.GL_ARRAY_BUFFER,((Number)metadata.get("offset")).longValue(),value);packed.put(name,value);
            }}finally{GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,old);}
            var geometry=new LinkedHashMap<String,Object>();for(String property:List.of("mode","first","count","instances","indexBuffer","indexType","indexOffset","baseVertex"))geometry.put(property,call(draw.geometry(),property));geometry.put("attributes",attributes);
            var out=new LinkedHashMap<String,Object>();out.put("actual_bound_vertex_program",program);out.put("actual_vertex_uniform_rows",uniforms);out.put("actual_packed_source_attributes",packed);out.put("actual_geometry",geometry);
            float[] age=packed.get("TEXCOORD0");
            if(age!=null&&age.length==4)out.put("original_VS_age_gate_passed",age[3]<=Float.intBitsToFloat(0x3f7fbe77));
            if(draw.key().material().equals(WORK8)){
                out.put("source_geometry",1);out.put("source_mesh","80D8A0B6");out.put("original_VS_has_Work3_near_gate",false);
                float[] visibility=packed.get("TEXCOORD3"),generic=uniforms.get("C_cb0[11]"),opacity=uniforms.get("C_cb0[112]");
                if(visibility!=null&&visibility.length>0){out.put("original_VS_visibility_scalar",visibility[0]);out.put("original_VS_visibility_gate_passed",visibility[0]>=1e-6f);}
                if(generic!=null&&opacity!=null)out.put("original_VS_opacity_before_age_gate",generic[1]*opacity[0]);
                return out;
            }
            // Work3's quad-specific size and near gate must never interpret
            // Work8's geometry1 TEXCOORD meanings.
            out.put("source_geometry",0);float[] size=packed.get("TEXCOORD2");
            if(size!=null&&size.length==4){out.put("original_VS_size_sum",size[2]+size[3]);out.put("original_VS_size_gate_passed",size[2]+size[3]>=Float.intBitsToFloat(0x358637bd));}
            float[] v=packed.get("TEXCOORD1"),camera=uniforms.get("C_cb12[7]");
            if(v!=null&&v.length>=3&&camera!=null&&java.util.stream.IntStream.range(0,4).allMatch(i->uniforms.get("C_cb1["+i+"]")!=null)){
                var center=new double[3];double squared=0;for(int i=0;i<3;i++){center[i]=uniforms.get("C_cb1[0]")[i]*v[0]+uniforms.get("C_cb1[1]")[i]*v[1]+uniforms.get("C_cb1[2]")[i]*v[2]+uniforms.get("C_cb1[3]")[i];double delta=center[i]-camera[i];squared+=delta*delta;}
                double distance=Math.sqrt(squared),gate=Math.clamp(Math.min(distance*Float.intBitsToFloat(0x3eaaaa9f)+Float.intBitsToFloat(0xc02aaaac),10000-distance),0,1);
                out.put("actual_particle_center_source_units",center);out.put("actual_distance_to_camera_source_units",distance);out.put("original_VS_near_gate_before_CPU_fade",gate);
                float[] generic=uniforms.get("C_cb0[9]"),opacity=uniforms.get("C_cb0[116]");if(generic!=null&&opacity!=null)out.put("original_VS_opacity_before_age_gate",gate*generic[1]*opacity[0]);
            }return out;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Actual source vertex readback ABI",e);}
    }
    private static FloatBuffer read(Draw draw,int fbo){
        int oldRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        var pixels=MemoryUtil.memAllocFloat(Math.multiplyExact(Math.multiplyExact(draw.width(),draw.height()),4));
        try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,fbo);GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
            GL11.glReadPixels(0,0,draw.width(),draw.height(),GL11.GL_RGBA,GL11.GL_FLOAT,pixels);return pixels;
        }catch(Throwable failure){MemoryUtil.memFree(pixels);throw failure;}
        finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldRead);GL11.glReadBuffer(oldBuffer);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);}
    }

    private static boolean matchingSocket(Draw draw){
        var s=draw.socket();var b=draw.body();
        return draw.key().material().equals(WORK8)&&Boolean.TRUE.equals(s.get("completed"))&&Boolean.TRUE.equals(s.get("actual_TP_draw"))
            &&number(s,"session")==number(b,"session")&&number(s,"cast")==draw.key().cast()&&number(s,"frame")==number(b,"render_frame")
            &&number(s,"actual_completed_clip_identity")==number(b,"actual_completed_clip_identity")
            &&s.get("source_time")instanceof Number t&&b.get("source_time_ticks")instanceof Number u&&t.floatValue()==u.floatValue();
    }
    private static Map<String,Object> row(Sample s){
        var row=new LinkedHashMap<String,Object>();row.put("cast",s.draw().key().cast());row.put("material",s.draw().key().material());row.put("framebuffer",s.framebuffer());
        row.put("attempt",ATTEMPTS.get(s.draw().key()));row.put("test_only_far_observer",s.draw().farObserver());row.put("actual_source_vertex_inputs",s.actualInputs());row.put("actual_GL_draw",s.actualCall());
        row.put("actual_source_body",s.draw().body());row.put("actual_same_frame_skin_consumed",s.draw().skinConsumed());
        if(s.draw().key().material().equals(WORK8)){row.put("actual_source_socket2",s.draw().socket());row.put("source_socket2_matches_actual_body",matchingSocket(s.draw()));}
        row.put("production_draw_arguments_changed",false);row.put("visual_acceptance",false);return row;
    }
    public static void discard(Object token){if(token instanceof Sample s&&s.before()!=null)MemoryUtil.memFree(s.before());}
    public static void after(Object token){
        if(!(token instanceof Sample s))return;FloatBuffer after=null;
        if(s.before()==null){var row=row(s);row.put("pixel_measurement_performed",false);row.put("normal_source_inputs_only",true);row.put("changed_RGB_pixels",null);
            row.put("forced_synchronous_framebuffer_readback",false);ROWS.add(row);return;}
        try{after=read(s.draw(),s.framebuffer());int changed=0,positive=0,nonfinite=0,minX=s.draw().width(),minY=s.draw().height(),maxX=-1,maxY=-1;float peak=0;
            for(int i=0;i<after.capacity();i+=4){boolean different=false,brighter=false;
                for(int c=0;c<3;c++){float a=after.get(i+c),b=s.before().get(i+c);if(!Float.isFinite(a)||!Float.isFinite(b)){nonfinite++;continue;}
                    float delta=a-b;peak=Math.max(peak,Math.abs(delta));different|=Math.abs(delta)>1e-5f;brighter|=delta>1e-5f;}
                if(different){changed++;int pixel=i/4,x=pixel%s.draw().width(),y=pixel/s.draw().width();minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}if(brighter)positive++;
            }
            var row=row(s);row.put("pixel_measurement_performed",true);row.put("normal_source_inputs_only",false);
            row.put("changed_RGB_pixels",changed);row.put("brighter_RGB_pixels",positive);row.put("maximum_absolute_HDR_delta",peak);row.put("nonfinite_channels",nonfinite);row.put("forced_synchronous_readback",true);
            if(changed>0&&nonfinite==0){CHANGED.add(s.draw().key());ArcIntegrationClientSmoke.nativePixelsChanged(s.draw().key().cast(),s.draw().key().material(),s.draw().key().material().equals(WORK8)?"80C34AB7":"80C34A99");row.put("bounds",List.of(minX,minY,maxX,maxY));
                Path folder=Path.of(System.getProperty("destiny2mod.arcIntegrationEvidence",System.getProperty("destiny2mod.guardianFeedbackOutput"))).resolve("source-pixel-readback");Files.createDirectories(folder);
                int x0=Math.max(0,minX-8),y0=Math.max(0,minY-8),x1=Math.min(s.draw().width()-1,maxX+8),y1=Math.min(s.draw().height()-1,maxY+8);
                String identity=s.draw().key().cast()+"-"+s.draw().key().material();Path a=folder.resolve(identity+"-before.png"),b=folder.resolve(identity+"-after.png");save(s.draw(),s.before(),a,x0,y0,x1,y1);save(s.draw(),after,b,x0,y0,x1,y1);
                row.put("before_png",a.toString());row.put("after_png",b.toString());row.put("PNG_transfer","Raw source HDR clamped for diagnostic PNG; float comparison above is unscaled.");
            }
            ROWS.add(row);
        }catch(Exception e){throw new IllegalStateException("Actual Arc source pixel readback",e);}
        finally{MemoryUtil.memFree(s.before());if(after!=null)MemoryUtil.memFree(after);}
    }
    private static int byteValue(float v){return Math.round(Math.clamp(v,0f,1f)*255f);}
    private static void save(Draw draw,FloatBuffer pixels,Path path,int x0,int y0,int x1,int y1)throws java.io.IOException {
        try(var image=new NativeImage(x1-x0+1,y1-y0+1,false)){for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){
            int i=(y*draw.width()+x)*4,r=byteValue(pixels.get(i)),g=byteValue(pixels.get(i+1)),b=byteValue(pixels.get(i+2));
            image.setPixelRGBA(x-x0,y1-y,0xff000000|b<<16|g<<8|r);
        }image.writeToFile(path);}
    }

    public static List<Map<String,Object>> rows(){return List.copyOf(ROWS);}
    /** Historical API retains Work3 meaning. */
    public static boolean changed(long cast){return changed(cast,WORK3);}
    public static boolean changed(long cast,String material){return CHANGED.contains(new Key(cast,material));}
    public static boolean normalWork8WithSocket(long cast){return ROWS.stream().anyMatch(row->number(row,"cast")==cast&&WORK8.equals(row.get("material"))
        &&Boolean.FALSE.equals(row.get("test_only_far_observer"))&&Boolean.TRUE.equals(row.get("pixel_measurement_performed"))
        &&number(row,"changed_RGB_pixels")>0&&number(row,"nonfinite_channels")==0
        &&Boolean.TRUE.equals(row.get("source_socket2_matches_actual_body"))&&Boolean.TRUE.equals(row.get("actual_same_frame_skin_consumed"))
        &&originalWork8Geometry(row));}
    @SuppressWarnings("unchecked") private static boolean originalWork8Geometry(Map<String,Object> row){
        var gl=(Map<String,Object>)row.get("actual_GL_draw");return Boolean.TRUE.equals(gl.get("indexed"))&&Boolean.TRUE.equals(gl.get("matches_actual_geometry_record"))
            &&number(gl,"mode")==GL11.GL_TRIANGLES&&number(gl,"count")==5184&&number(gl,"instances")>0&&number(gl,"index_type")==GL11.GL_UNSIGNED_SHORT
            &&number(gl,"index_offset")==0&&number(gl,"base_vertex")==0;
    }
    private ArcNativePixelObserver(){}
}
