package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeSolarLayerRuntime;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Selected-case host arguments observed after the one real source draw.
 * No shader sampling, GL query, buffer readback or additional draw. */
public final class FeedbackWarlockAVSharedObserver {
    private static final int LIMIT=16;
    private static final String DOMAIN="warlock_event_source_records";
    private static final IdentityHashMap<Object,Entry> DRAWS=new IdentityHashMap<>();
    private static final Map<String,JsonObject> COMPLETED=new LinkedHashMap<>();
    private static final Map<Long,Display> DISPLAYS=new LinkedHashMap<>();
    private static final int DISPLAY_LIMIT=8;
    private static final class Display {
        final Object targets,hdr;final long sourceFrame,poseFrame;final JsonObject row=new JsonObject();
        Object scene,output;
        Display(Object targets,Object hdr,long serial,long pose){
            this.targets=targets;this.hdr=hdr;sourceFrame=serial;poseFrame=pose;
            row.addProperty("sourceReceiptFrame",serial);row.addProperty("actual_pose_frame",pose);
            row.addProperty("actual_targets_object_identity",System.identityHashCode(targets));
            row.addProperty("clear_returned_normally",false);row.addProperty("resolve_returned_normally",false);
            row.addProperty("color_copy_returned_normally",false);row.addProperty("host_arguments_not_driver_state",true);
            row.addProperty("GPU_completion_or_pixel_proof",false);row.addProperty("new_GL_query_or_readback",false);
            row.addProperty("extra_draw",false);
        }
    }
    private record Entry(Object record,long sourceFrame,long poseFrame,String key,int liveIndex,int runFirst,int runCount) {}
    private static Object renderTargets,renderScene;private static long renderPose=-1;
    public static void renderBegin(Object targets,Object scene){
        renderEnd();if(!GuardianMotionFeedbackSegment.warlockAVActive())return;
        renderTargets=targets;renderScene=scene;renderPose=GuardianPoseSockets.frame();
    }
    public static void renderEnd(){renderTargets=renderScene=null;renderPose=-1;}
    private static Object activeDraw,pipeline,vertex,pixel;
    private static Entry active;
    private FeedbackWarlockAVSharedObserver() {}

    public static void clear(){endScope();renderEnd();COMPLETED.clear();DISPLAYS.clear();}
    public static void endScope(){DRAWS.clear();active=null;activeDraw=pipeline=vertex=pixel=null;}
    public static void begin(Object frame,List<?> live){
        endScope();COMPLETED.clear();if(!GuardianMotionFeedbackSegment.warlockAVActive())return;
        try {
            if(!(read(frame,"draws") instanceof List<?> draws)||draws.isEmpty()||draws.size()>LIMIT||live.size()>LIMIT||draws.size()>live.size())
                throw new IllegalStateException("Actual shared record/draw bounded count differs");
            if(renderScene==null||renderTargets==null||renderPose!=GuardianPoseSockets.frame())
                throw new IllegalStateException("Actual event renderer input scene/frame missing");
            int first=-1,matches=0;long offset=0;
            for(int start=0;start<live.size();start++){
                if(start+draws.size()<=live.size()){
                    boolean same=true;long candidateOffset=offset;
                    for(int j=0;j<draws.size()&&same;j++){
                        Object record=live.get(start+j);same=drawMatchesRecord(draws.get(j),record,candidateOffset);
                        candidateOffset=Math.addExact(candidateOffset,Math.multiplyExact((long)integer(record,"rows"),16L));
                    }
                    if(same){first=start;matches++;}
                }
                offset=Math.addExact(offset,Math.multiplyExact((long)integer(live.get(start),"rows"),16L));
            }
            if(matches!=1)throw new IllegalStateException("Actual draw stream does not select one unique continuous live-record interval");
            long serial=sourceFrame(),pose=GuardianPoseSockets.frame();
            if(!DOMAIN.equals(read(receipt(),"domain")))throw new IllegalStateException("Actual source receipt domain differs");
            for(int i=0;i<draws.size();i++){
                Object record=live.get(first+i),draw=draws.get(i);
                if(!read(record,"material").equals(read(draw,"material"))||read(record,"state")==null)
                    throw new IllegalStateException("Actual ordered record/draw material or state missing");
                DRAWS.put(draw,new Entry(record,serial,pose,key(record,serial,pose),first+i,first,draws.size()));
            }
        }catch(ReflectiveOperationException|RuntimeException failure){endScope();error("shared_scope: "+failure);}
    }
    private static boolean drawMatchesRecord(Object draw,Object record,long offset)throws ReflectiveOperationException {
        if(!read(record,"material").equals(read(draw,"material")))return false;
        int rows=integer(record,"rows");Object geometry=read(draw,"geometry");
        if(!(read(geometry,"vertices") instanceof List<?> attributes)||attributes.isEmpty()||attributes.size()>16)return false;
        for(Object attribute:attributes){
            String semantic=String.valueOf(read(attribute,"semantic"));if(!semantic.startsWith("TEXCOORD"))return false;
            int index=Integer.parseInt(semantic.substring(8));
            if(index<0||index>=rows||integer(attribute,"stride")!=rows*16||integer(attribute,"divisor")!=1
                ||integer(attribute,"components")!=4||((Number)read(attribute,"offset")).longValue()!=offset+index*16L)return false;
        }
        return true;
    }
    public static void drawBegin(Object draw){
        active=null;activeDraw=pipeline=vertex=pixel=null;
        if(!GuardianMotionFeedbackSegment.warlockAVActive())return;
        active=DRAWS.get(draw);if(active!=null)activeDraw=draw;
    }
    public static void bound(Object actualPipeline,Object actualVertex,Object actualPixel){
        if(active==null)return;pipeline=actualPipeline;vertex=actualVertex;pixel=actualPixel;
    }
    public static void drawReturned(Object draw){
        if(active==null||draw!=activeDraw)return;
        try {
            if(pipeline==null||vertex==null||pixel==null||sourceFrame()!=active.sourceFrame()
                    ||GuardianPoseSockets.frame()!=active.poseFrame()||!DOMAIN.equals(read(receipt(),"domain")))
                throw new IllegalStateException("Actual same-frame bind/draw scope incomplete");
            var row=new JsonObject();Object record=active.record();
            for(String name:List.of("owner","event","inventory","phase","particle","program","material","elapsed","lifetime","seed","rows"))
                value(row,name,read(record,name));
            row.addProperty("mcSeed",integer(record,"seed"));
            row.addProperty("sourceReceiptFrame",active.sourceFrame());row.addProperty("actual_pose_frame",active.poseFrame());
            row.addProperty("actual_source_record_identity",System.identityHashCode(record));
            row.addProperty("actual_record_state_identity",System.identityHashCode(read(record,"state")));
            row.addProperty("record_state_identity_is_MC_object_label_not_native_ID",true);
            row.addProperty("actual_draw_object_identity",System.identityHashCode(draw));
            row.addProperty("actual_live_record_index",active.liveIndex());row.addProperty("actual_contiguous_run_first",active.runFirst());row.addProperty("actual_contiguous_run_count",active.runCount());
            row.addProperty("actual_stream_offset_stride_selected_unique_live_interval",true);
            row.addProperty("actual_pass_defaults",integer(draw,"passDefaults"));row.addProperty("actual_pass_override",integer(draw,"passOverride"));
            row.addProperty("actual_pipeline",integer(pipeline,"pipeline"));
            row.addProperty("actual_vertex_program",integer(read(pipeline,"vertex"),"program"));
            row.addProperty("actual_pixel_program",integer(read(pipeline,"pixel"),"program"));
            Object actualFramebuffer=read(draw,"targets");row.add("actual_framebuffer",framebuffer(actualFramebuffer));
            if(((Number)read(record,"inventory")).longValue()==2274196884L&&"80C3470E".equals(read(record,"material"))){
                if(renderScene==null||renderPose!=active.poseFrame())throw new IllegalStateException("Actual Song input scene scope unavailable");
                row.add("actual_input_scene",displayTarget(renderScene));row.addProperty("actual_renderer_targets_object_identity",System.identityHashCode(renderTargets));
                Object colors=read(actualFramebuffer,"colors");boolean same=colors instanceof List<?> list&&list.size()==1
                    &&integer(read(list.get(0),"actualView"),"texture")==integer(read(renderScene,"view"),"texture")
                    &&integer(actualFramebuffer,"originalWidth")==integer(renderScene,"width")&&integer(actualFramebuffer,"originalHeight")==integer(renderScene,"height");
                row.addProperty("actual_direct_scene_color_attachment_matches_input_scene",same);
                row.addProperty("display_policy","SOURCE_ALPHA_DIRECT_SCENE");row.addProperty("HDR_clear_resolve_color_copy_required",false);
            }
            row.add("actual_geometry",geometry(read(draw,"geometry")));
            row.add("actual_bound_PS_resource_order",resources(pixel));
            row.add("actual_bound_VS_C_cb1_raw_bits",bufferBits(vertex,"C_cb1",32));
            row.add("actual_bound_VS_C_cb12_raw_bits",bufferBits(vertex,"C_cb12",64));
            row.add("actual_bound_PS_C_cb12_raw_bits",bufferBits(pixel,"C_cb12",64));
            row.addProperty("actual_original_draw_returned_normally",true);row.addProperty("shared_original_draw_returned_normally",true);
            row.addProperty("domain",DOMAIN);row.addProperty("host_arguments_not_driver_state",true);
            row.addProperty("new_GL_query_or_readback",false);row.addProperty("extra_draw",false);
            if(COMPLETED.size()>=LIMIT&&!COMPLETED.containsKey(active.key()))throw new IllegalStateException("Completed shared draw cap exceeded");
            COMPLETED.put(active.key(),row);
        }catch(ReflectiveOperationException|RuntimeException failure){error("shared_draw_return: "+failure);}
        finally{active=null;activeDraw=pipeline=vertex=pixel=null;}
    }
    /** Called only by the subsequent production post-normal-render callback. */
    public static JsonObject consumed(NativeSolarLayerRuntime.EventRecordDraw event){
        if(!GuardianMotionFeedbackSegment.warlockAVActive())return null;
        try {
            long pose=GuardianPoseSockets.frame();String joined=key(event,pose);var row=COMPLETED.remove(joined);
            if(row==null)throw new IllegalStateException("Post-render event has no same-owner/event/material/frame actual Draw RETURN");
            float[] inputs=event.shaderInputs();
            if(inputs.length!=row.get("rows").getAsInt()*4)throw new IllegalStateException("Actual uploaded shader row count differs");
            row.add("actual_uploaded_shader_inputs_raw_bits",bits(inputs,inputs.length));
            row.addProperty("post_normal_shared_render_callback",true);
            row.addProperty("callback_source_receipt_frame",event.sourceReceiptFrame());
            row.addProperty("callback_pose_frame",pose);
            row.addProperty("callback_same_owner_event_material_seed_and_frame",true);
            row.addProperty("GPU_output_or_pixel_proof",false);
            return row;
        }catch(RuntimeException failure){error("shared_post_render_join: "+failure);return null;}
    }
    /** Actual event-only host calls, observed only after their normal return. */
    public static void displayClearReturned(Object targets,Object hdr,float[] rgba){
        if(!GuardianMotionFeedbackSegment.warlockAVActive())return;
        try {
            var display=newDisplay(targets,hdr);display.row.add("hdr",displayTarget(hdr));
            if(rgba==null||rgba.length!=4)throw new IllegalStateException("Actual event colour clear arguments unavailable");
            display.row.add("clear_rgba_raw_bits",bits(rgba,4));display.row.addProperty("clear_returned_normally",true);
        }catch(ReflectiveOperationException|RuntimeException failure){error("shared_display_clear: "+failure);}
    }
    public static void displayResolveReturned(Object targets,Object mode,Object scene,Object hdr,Object second,Object output){
        if(!GuardianMotionFeedbackSegment.warlockAVActive())return;
        try {
            long pose=GuardianPoseSockets.frame();var display=DISPLAYS.get(pose);
            if(display==null)display=newDisplay(targets,hdr);
            if(display.targets!=targets||display.hdr!=hdr||display.sourceFrame!=sourceFrame())
                throw new IllegalStateException("Actual event resolve target/frame differs from clear");
            if(!(mode instanceof Enum<?> actual)||actual.ordinal()!=10||!actual.name().equals("EVENT_HDR_DISPLAY")||second!=null)
                throw new IllegalStateException("Actual event display composition mode or second input differs");
            display.scene=scene;display.output=output;
            display.row.addProperty("mode",actual.name());display.row.addProperty("mode_ordinal",actual.ordinal());
            display.row.add("base",displayTarget(scene));display.row.add("hdr",displayTarget(hdr));
            display.row.add("display",displayTarget(output));display.row.addProperty("second_input_is_null",true);
            display.row.addProperty("resolve_returned_normally",true);
        }catch(ReflectiveOperationException|RuntimeException failure){error("shared_display_resolve: "+failure);}
    }
    public static void displayCopyReturned(Object targets,Object source,Object destination){
        if(!GuardianMotionFeedbackSegment.warlockAVActive())return;
        try {
            var display=DISPLAYS.get(GuardianPoseSockets.frame());
            if(display==null||display.targets!=targets||display.output!=source||display.scene!=destination
                    ||display.sourceFrame!=sourceFrame()||!display.row.get("resolve_returned_normally").getAsBoolean())
                throw new IllegalStateException("Actual event colour copy has no matching same-frame resolve");
            display.row.add("copy_source",displayTarget(source));display.row.add("copy_destination",displayTarget(destination));
            display.row.addProperty("color_copy_returned_normally",true);
        }catch(ReflectiveOperationException|RuntimeException failure){error("shared_display_copy: "+failure);}
    }
    /** Bounded immutable JSON snapshot; reading does not advance or write observation state. */
    public static JsonObject displayReceipt(long poseFrame){
        if(!GuardianMotionFeedbackSegment.warlockAVActive())return null;
        var display=DISPLAYS.get(poseFrame);return display==null?null:display.row.deepCopy();
    }
    private static Display newDisplay(Object targets,Object hdr)throws ReflectiveOperationException {
        long pose=GuardianPoseSockets.frame();var display=new Display(targets,hdr,sourceFrame(),pose);
        DISPLAYS.put(pose,display);while(DISPLAYS.size()>DISPLAY_LIMIT)DISPLAYS.remove(DISPLAYS.keySet().iterator().next());
        return display;
    }
    private static JsonObject displayTarget(Object target)throws ReflectiveOperationException {
        var row=new JsonObject();for(String name:List.of("name","width","height","format"))value(row,name,read(target,name));
        row.addProperty("target_object_identity",System.identityHashCode(target));row.add("texture",texture(read(target,"view")));
        row.addProperty("framebuffer",integer(read(target,"framebuffer"),"framebuffer"));return row;
    }
    private static String key(Object record,long serial,long pose)throws ReflectiveOperationException {
        var out=new StringBuilder();for(String name:List.of("owner","event","inventory","phase","particle","program","material","seed"))out.append('/').append(read(record,name));
        return out.append('/').append(serial).append('/').append(pose).toString();
    }
    private static String key(NativeSolarLayerRuntime.EventRecordDraw e,long pose){
        return "/"+e.owner()+"/"+e.event()+"/"+e.inventory()+"/"+e.phase()+"/"+e.particle()+"/"+e.program()+"/"+e.material()+"/"+e.mcSeed()+"/"+e.sourceReceiptFrame()+"/"+pose;
    }
    private static JsonObject framebuffer(Object target)throws ReflectiveOperationException {
        var row=new JsonObject();for(String name:List.of("framebuffer","originalWidth","originalHeight"))value(row,name,read(target,name));
        Object colors=read(target,"colors");if(!(colors instanceof List<?> list)||list.size()>4)throw new IllegalStateException("Actual FBO color list unavailable");
        var result=new JsonArray();for(Object color:list)result.add(attachment(color));row.add("colors",result);
        Object depth=read(target,"depth");if(depth==null)throw new IllegalStateException("Actual shared raster depth absent");row.add("depth",attachment(depth));return row;
    }
    private static JsonObject attachment(Object attachment)throws ReflectiveOperationException {
        var row=texture(read(attachment,"actualView"));value(row,"level",read(attachment,"level"));value(row,"originalLayer",read(attachment,"originalLayer"));return row;
    }
    private static JsonObject texture(Object view)throws ReflectiveOperationException {
        var row=new JsonObject();for(String name:List.of("texture","target","mipCount","dimension","scalarKind"))value(row,name,read(view,name));return row;
    }
    private static JsonObject geometry(Object geometry)throws ReflectiveOperationException {
        var row=new JsonObject();for(String name:List.of("mode","first","count","instances","indexBuffer","indexType","indexOffset","baseVertex"))value(row,name,read(geometry,name));
        Object vertices=read(geometry,"vertices");if(!(vertices instanceof List<?> list)||list.size()>16)throw new IllegalStateException("Actual bounded vertex list unavailable");
        var array=new JsonArray();for(Object attribute:list){var item=new JsonObject();for(String name:List.of("semantic","sourceBuffer","components","glType","normalized","stride","offset","divisor","integer"))value(item,name,read(attribute,name));array.add(item);}row.add("vertices",array);return row;
    }
    private static JsonArray resources(Object stage)throws ReflectiveOperationException {
        Object bindings=read(stage,"originalResourceBindOrder");if(!(bindings instanceof List<?> list)||list.size()>32)throw new IllegalStateException("Actual bounded PS resource order unavailable");
        var out=new JsonArray();for(Object binding:list){
            String kind=String.valueOf(read(binding,"kind"));if(!kind.equals("texture")&&!kind.equals("native_buffer_SRV"))continue;
            var row=new JsonObject();for(String name:List.of("kind","encodedStage","slot"))value(row,name,read(binding,name));
            Object supplied=read(binding,"sourceResource");value(row,"dimension",read(supplied,"dimension"));value(row,"scalarKind",read(supplied,"scalarKind"));
            Object backing=read(supplied,"originalBacking");row.add("actual_texture_view",texture(backing));out.add(row);
        }return out;
    }
    private static JsonArray bufferBits(Object stage,String name,int maximum)throws ReflectiveOperationException {
        Object buffers=read(stage,"originalConstantBuffers");Object values=buffers instanceof Map<?,?> map?map.get(name):null;
        if(!(values instanceof float[] actual)||actual.length>maximum)throw new IllegalStateException("Actual bounded stage buffer unavailable: "+name);
        return bits(actual,actual.length);
    }
    private static JsonArray bits(float[] actual,int count){var result=new JsonArray();for(int i=0;i<count;i++)result.add(Integer.toUnsignedString(Float.floatToRawIntBits(actual[i]),16));return result;}
    private static Class<?> receipt()throws ClassNotFoundException{return Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSolarFrameReceipt");}
    private static long sourceFrame()throws ReflectiveOperationException {
        var type=receipt();if(read(type,"casts")==null)throw new IllegalStateException("No active real source frame receipt");return ((Number)read(type,"serial")).longValue()+1;
    }
    private static int integer(Object value,String name)throws ReflectiveOperationException{return ((Number)read(value,name)).intValue();}
    private static Object read(Object receiver,String name)throws ReflectiveOperationException {
        if(receiver==null)throw new IllegalStateException("Actual field receiver absent: "+name);Class<?> type=receiver instanceof Class<?> c?c:receiver.getClass();
        Field field=type.getDeclaredField(name);field.setAccessible(true);return field.get(receiver instanceof Class<?>?null:receiver);
    }
    private static void value(JsonObject row,String name,Object value){
        if(value==null)row.add(name,com.google.gson.JsonNull.INSTANCE);else if(value instanceof Number n)row.addProperty(name,n);else if(value instanceof Boolean b)row.addProperty(name,b);else row.addProperty(name,String.valueOf(value));
    }
    private static void error(String message){GuardianMotionFeedbackSegment.warlockAVProbeError(message);}
}
