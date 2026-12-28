package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import java.lang.reflect.*;
import java.nio.FloatBuffer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

/** Independent Staff feature. Observes only the unchanged original GL call;
 * never samples body poses, advances source state, moves the camera or borrows
 * Storm Work3/8 pixel credit. All observer failures remain in this feature. */
public final class ArcStaffEnergyPixelObserver {
    public static final String FEATURE="arc_staff_native_constant_energy_Work5_Work6";
    private static final String MATERIAL="80C33630",CPU="80C3362E";
    private record FrameKey(long cast,long frame){}
    private record Producer(long cast,int owner,long frame,String particle,String cpu,String material,Object geometry,Map<String,Object> details){}
    private record Draw(Producer producer,int width,int height,int framebuffer,Map<String,Object> snapshot,List<Map<String,Object>> skin,Map<String,Object> allocation,Map<String,Object> camera){}
    private record Sample(Draw draw,FloatBuffer before,Map<String,Object> call){}
    private static final Map<Object,Producer> PRODUCERS=new IdentityHashMap<>();
    private static final Map<FrameKey,List<Map<String,Object>>> SKIN=new LinkedHashMap<>();
    private static final List<Map<String,Object>> PIXELS=new ArrayList<>(),SNAPSHOTS=new ArrayList<>();
    private static final Map<Long,Map<String,Object>> PUBLICATIONS=new LinkedHashMap<>();
    private static final Set<String> POSITIVE=new LinkedHashSet<>();
    private static final Map<String,Integer> ATTEMPTS=new LinkedHashMap<>();
    private static final Map<String,Integer> PUBLICATION_ATTEMPTS=new LinkedHashMap<>();
    private static Draw current;
    private static Object firstAllocationObject;
    private static long paidParent,paidIdentity,producerFrame=Long.MIN_VALUE,firstAllocation;
    private static double firstOrigin=Double.NaN,lastAge=-1;
    private static int tickAfterExpected;private static boolean running,expected,cleaned;
    private static String failure;private static final List<Long> expectedIdentities=new ArrayList<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.arcNativePixelChecks");}
    private static void failed(Throwable e){if(failure==null)failure=e.toString();}
    private static Object call(Object o,String name)throws ReflectiveOperationException{var m=o.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);}
    private static Object field(Object o,String name)throws ReflectiveOperationException{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static long n(Map<String,Object> m,String key){return m.get(key)instanceof Number x?x.longValue():Long.MIN_VALUE;}
    private static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    public static void beginRun(){
        ArcStaffSurfacePixelObserver.beginRun();
        PRODUCERS.clear();SKIN.clear();PIXELS.clear();SNAPSHOTS.clear();PUBLICATIONS.clear();POSITIVE.clear();ATTEMPTS.clear();PUBLICATION_ATTEMPTS.clear();expectedIdentities.clear();
        current=null;firstAllocationObject=null;paidParent=paidIdentity=firstAllocation=0;firstOrigin=Double.NaN;lastAge=-1;producerFrame=Long.MIN_VALUE;
        tickAfterExpected=0;running=enabled();expected=cleaned=false;failure=null;
    }
    /** The real seven-attack segment calls this only after its authoritative
     * server observation confirms F paid and published actual action27. */
    public static void paid(long identity){ArcStaffSurfacePixelObserver.paid(identity);if(!running)return;try{require(GuardianActionIdentity.valid(identity),"Invalid actual paid F witness");paidIdentity=identity;paidParent=GuardianActionIdentity.cast(identity);}catch(Throwable e){failed(e);}}
    @SuppressWarnings("unchecked") private static Map<String,Object> allocation(AbstractClientPlayer player)throws ReflectiveOperationException{
        Class<?> type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeArcStaffEnergyPresentation");
        var f=type.getDeclaredField("CASTS");f.setAccessible(true);var map=(Map<?,?>)f.get(null);
        for(var value:map.values())if(field(value,"owner")==player){
            var key=field(value,"key");long cast=((Number)call(key,"cast")).longValue();if(cast!=paidParent)continue;
            if(firstAllocationObject==null)firstAllocationObject=value;
            else require(firstAllocationObject==value,"Actual CASTS object reference changed for one paid Staff parent");
            var row=new LinkedHashMap<String,Object>();row.put("allocation_identity",System.identityHashCode(value));
            row.put("clock_origin_ordinal",((Number)field(value,"firstOrdinal")).doubleValue());row.put("elapsed_seconds",((Number)field(value,"age")).doubleValue());
            row.put("closed",field(value,"closed"));row.put("paid_parent",cast);return row;
        }return Map.of();
    }
    @SuppressWarnings("unchecked") private static Map<String,Object> snapshot(AbstractClientPlayer p)throws ReflectiveOperationException{
        var c=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeArcStaffEnergyPresentation");
        var method=c.getDeclaredMethod("snapshot",AbstractClientPlayer.class);method.setAccessible(true);return new LinkedHashMap<>((Map<String,Object>)method.invoke(null,p));
    }
    public static void tick(){
        ArcStaffSurfacePixelObserver.tick();
        if(!running||paidParent==0)return;try{
            var p=Minecraft.getInstance().player;if(p==null)return;
            var actual=allocation(p);if(expected)tickAfterExpected++;
            if(actual.isEmpty()){if(expected&&!SuperClient.active(p))cleaned=true;return;}
            require(!Boolean.TRUE.equals(actual.get("closed")),"Closed Staff allocation remained published");
            long identity=((Number)actual.get("allocation_identity")).longValue();double origin=((Number)actual.get("clock_origin_ordinal")).doubleValue(),age=((Number)actual.get("elapsed_seconds")).doubleValue();
            if(firstAllocation==0){firstAllocation=identity;firstOrigin=origin;}
            require(firstAllocation==identity&&firstOrigin==origin,"One paid parent recreated its Staff energy allocation/clock");
            require(Double.isFinite(age)&&age+1e-6>=lastAge,"Staff source clock restarted across a publication");lastAge=age;
            long publication=GuardianActionClient.actionInstance(p);
            if(GuardianActionIdentity.cast(publication)==paidParent){
                var row=new LinkedHashMap<>(actual);row.put("accepted_identity",publication);row.put("accepted_action",GuardianActionClient.actionKind(p));
                row.put("render_frame",GuardianPoseSockets.frame());row.put("budget_active",SuperClient.active(p));
                if(!PUBLICATIONS.containsKey(publication)){PUBLICATIONS.put(publication,row);SNAPSHOTS.add(row);}
            }
        }catch(Throwable e){failed(e);}
    }
    public static void expect(Map<String,Object> attackReceipt){
        ArcStaffSurfacePixelObserver.expect(attackReceipt);
        if(!running)return;expected=true;try{
            require(n(attackReceipt,"paid_F_identity")==paidIdentity,"Staff energy feature received a different paid attack segment");
            for(var row:(List<?>)attackReceipt.get("accepted"))expectedIdentities.add(((Number)call(row,"identity")).longValue());
            require(expectedIdentities.size()==9,"Staff energy feature requires the nine actual normal-input publications");
        }catch(Throwable e){failed(e);}
    }
    /** Called before the smoke's ordinary picture/tick dedup, only from the
     * actual original standing or seven-attack skin transform RETURN. */
    public static void skin(String kind,Map<String,Object> source,int actualClip){
        ArcStaffSurfacePixelObserver.skin(kind,source,actualClip);
        if(!running||paidParent==0||!Set.of("arc_staff_standing","arc_staff_attack").contains(kind)||!GuardianPoseSockets.worldPass())return;
        try{long cast=kind.equals("arc_staff_attack")?GuardianActionIdentity.cast(n(source,"identity")):n(source,"cast");
            long declared=n(source,kind.equals("arc_staff_attack")?"actual_completed_clip_identity":"completed_clip_identity");
            if(cast!=paidParent||declared!=actualClip)return;
            var key=new FrameKey(cast,GuardianPoseSockets.frame());var row=new LinkedHashMap<String,Object>();row.put("kind",kind);row.put("actual_clip_identity",actualClip);row.put("source",new LinkedHashMap<>(source));row.put("render_frame",key.frame());
            SKIN.computeIfAbsent(key,k->new ArrayList<>()).add(row);SKIN.keySet().removeIf(k->k.frame()<key.frame()-2);
        }catch(Throwable e){failed(e);}
    }
    /** Mixin at collector.rasters RETURN preserves the exact same geometry
     * object later passed by MRT to Draw and the actual CPU/particle owner. */
    public static void produced(Object work,List<?> rasters){
        if(!running||paidParent==0)return;try{
            long frame=GuardianPoseSockets.frame();if(producerFrame!=frame){PRODUCERS.clear();producerFrame=frame;}
            var view=call(work,"view");var cast=call(view,"cast");
            if(!cast.getClass().getName().equals("com.atlanticpho.destiny2mod.client.render.NativeArcStaffEnergyPresentation$Cast"))return;
            var identity=call(cast,"identity");long parent=((Number)call(identity,"cast")).longValue();int owner=((Number)call(identity,"owner")).intValue();if(parent!=paidParent)return;
            var collected=call(call(work,"frame"),"collected");var source=call(collected,"source");String particle=String.valueOf(call(source,"tag"));
            if(!Set.of("80C33633","80C33634").contains(particle))return;
            var slot=source.getClass().getDeclaredMethod("requireSlot",int.class);slot.setAccessible(true);
            require(CPU.equals(slot.invoke(source,0))&&MATERIAL.equals(slot.invoke(source,24)),"Different Staff native particle dependency chain");
            byte[] cpu=(byte[])call(call(collected,"cpuSource"),"originalSource");require(Byte.toUnsignedInt(cpu[0x154])==2&&Byte.toUnsignedInt(cpu[0x14E])==7&&Byte.toUnsignedInt(cpu[0x151])==0,"Different Staff geometry/category/resolution");
            for(var raster:rasters){if(!MATERIAL.equals(call(raster,"material")))continue;Object geometry=call(raster,"geometry");
                var detail=new LinkedHashMap<String,Object>();detail.put("actual_source_class",cast.getClass().getName());detail.put("source_geometry",2);detail.put("source_category",7);detail.put("source_resolution_group",0);
                detail.put("source_resource_version","245114");detail.put("source_reader_version","245048");detail.put("current245114_reader_verified",false);
                detail.put("collected_particle",particle);detail.put("collected_CPU",CPU);detail.put("slot24_material",MATERIAL);detail.put("same_geometry_object_identity",System.identityHashCode(geometry));
                PRODUCERS.put(geometry,new Producer(parent,owner,frame,particle,CPU,MATERIAL,geometry,detail));
            }
        }catch(Throwable e){failed(e);}
    }
    public static void begin(Object draw){
        current=null;if(!running||paidParent==0)return;try{
            if(!MATERIAL.equals(call(draw,"material")))return;var p=Minecraft.getInstance().player;if(p==null)return;
            var producer=PRODUCERS.get(call(draw,"geometry"));if(producer==null||producer.owner()!=p.getId()||producer.cast()!=paidParent||producer.frame()!=GuardianPoseSockets.frame())return;
            var body=SKIN.getOrDefault(new FrameKey(paidParent,producer.frame()),List.of());var snap=snapshot(p);var alloc=allocation(p);
            if(body.isEmpty()||alloc.isEmpty()||!Boolean.TRUE.equals(snap.get("actual_main_TP_capture"))||n(snap,"frame")!=producer.frame()
                    ||n(snap,"paid_cast")!=paidParent||n(snap,"accepted_parent_cast")!=paidParent||n(snap,"budget_selection")!=2
                    ||!SuperClient.active(p)||Minecraft.getInstance().options.getCameraType().isFirstPerson())return;
            var camera=NativeThirdPersonCamera.lastApplied();var position=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            if(camera==null||camera.frame()!=producer.frame()||camera.owner()!=p.getId()||camera.actual().distanceToSqr(position)>1e-10)return;
            var cameraWitness=new LinkedHashMap<String,Object>();cameraWitness.put("actual_source_camera_frame",camera.frame());cameraWitness.put("actual_source_camera_profile",camera.profile());
            cameraWitness.put("actual_source_camera_selection",camera.selection());cameraWitness.put("matches_actual_main_camera_position",true);cameraWitness.put("collision",camera.collision());
            cameraWitness.put("actual_source_camera_position_MC",List.of(camera.actual().x,camera.actual().y,camera.actual().z));
            // A failed idle sample must not exhaust the later nine attack
            // publications. Attempts begin only after all real witnesses join.
            String attemptKey=producer.particle()+":"+n(snap,"accepted_identity");
            if(POSITIVE.contains(producer.particle())||PUBLICATION_ATTEMPTS.getOrDefault(attemptKey,0)>=6)return;
            var target=call(draw,"targets");current=new Draw(producer,((Number)call(target,"originalWidth")).intValue(),((Number)call(target,"originalHeight")).intValue(),((Number)call(target,"framebuffer")).intValue(),snap,List.copyOf(body),alloc,cameraWitness);
        }catch(Throwable e){failed(e);}
    }
    public static void end(){current=null;}
    public static Object before(Object device,boolean indexed,int mode,int first,int count,int type,long offset,int base,int instances){
        var d=current;if(d==null)return null;try{
            var g=d.producer().geometry();require(!indexed&&mode==GL11.GL_TRIANGLE_STRIP&&count>=4&&(count&1)==0&&instances==1,"Staff geometry2 must use actual 2*N nonindexed source strip");
            require(((Number)call(g,"mode")).intValue()==mode&&((Number)call(g,"first")).intValue()==first&&((Number)call(g,"count")).intValue()==count
                    &&((Number)call(g,"instances")).intValue()==instances&&call(g,"indexBuffer")==null,"Staff real GL call differs from its original source geometry record");
            int fbo=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);require(fbo!=0&&fbo==d.framebuffer(),"Staff draw framebuffer differs from actual source target");
            var actual=new LinkedHashMap<String,Object>();actual.put("indexed",indexed);actual.put("mode",mode);actual.put("first",first);actual.put("count",count);actual.put("instances",instances);
            actual.put("matches_actual_geometry_record",true);actual.put("actual_bound_VAO",GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING));actual.put("framebuffer",fbo);
            var pipeline=field(device,"boundRaster");int pipelineId=((Number)call(pipeline,"pipeline")).intValue();
            require(pipelineId==GL11.glGetInteger(GL41.GL_PROGRAM_PIPELINE_BINDING),"Staff actual source pipeline is not bound at GL draw");
            var stages=new LinkedHashMap<String,Object>();
            for(String stage:List.of("vertex","pixel")){
                var program=call(pipeline,stage);var source=call(program,"source");require(MATERIAL.equals(call(source,"material")),"Staff GL source shader material differs");
                stages.put(stage,Map.of("program",call(program,"program"),"source_material",call(source,"material"),"source_stage",call(source,"stage"),"wrapper_sha256",call(source,"wrapperSha256")));
            }
            actual.put("actual_bound_source_pipeline",pipelineId);actual.put("actual_bound_source_stages",stages);
            int component=GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL30.GL_FRAMEBUFFER_ATTACHMENT_COMPONENT_TYPE);
            require(component==GL11.GL_FLOAT,"Staff contribution target must be an actual floating-point HDR attachment");
            actual.put("HDR_attachment_component_type",component);actual.put("HDR_attachment_RGB_bits",List.of(
                GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL30.GL_FRAMEBUFFER_ATTACHMENT_RED_SIZE),
                GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL30.GL_FRAMEBUFFER_ATTACHMENT_GREEN_SIZE),
                GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL30.GL_FRAMEBUFFER_ATTACHMENT_BLUE_SIZE)));
            ATTEMPTS.merge(d.producer().particle(),1,Integer::sum);
            PUBLICATION_ATTEMPTS.merge(d.producer().particle()+":"+n(d.snapshot(),"accepted_identity"),1,Integer::sum);
            return new Sample(d,read(d),actual);
        }catch(Throwable e){failed(e);return null;}
    }
    private static FloatBuffer read(Draw d){
        int oldRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),oldBuffer=GL11.glGetInteger(GL11.GL_READ_BUFFER),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);
        int[] parameters={GL11.GL_PACK_ALIGNMENT,GL11.GL_PACK_ROW_LENGTH,GL11.GL_PACK_SKIP_ROWS,GL11.GL_PACK_SKIP_PIXELS,GL11.GL_PACK_SWAP_BYTES};
        int[] pack=new int[parameters.length];for(int i=0;i<pack.length;i++)pack[i]=GL11.glGetInteger(parameters[i]);
        var pixels=MemoryUtil.memAllocFloat(Math.multiplyExact(Math.multiplyExact(d.width(),d.height()),4));
        try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);for(int i=0;i<pack.length;i++)GL11.glPixelStorei(parameters[i],i==0?4:0);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,d.framebuffer());GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);GL11.glReadPixels(0,0,d.width(),d.height(),GL11.GL_RGBA,GL11.GL_FLOAT,pixels);return pixels;}
        catch(Throwable e){MemoryUtil.memFree(pixels);throw e;}
        finally{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldRead);GL11.glReadBuffer(oldBuffer);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);for(int i=0;i<pack.length;i++)GL11.glPixelStorei(parameters[i],pack[i]);}
    }
    public static void discard(Object token){if(token instanceof Sample s)MemoryUtil.memFree(s.before());}
    public static void after(Object token){
        if(!(token instanceof Sample s))return;FloatBuffer after=null;try{
            after=read(s.draw());int changed=0,positive=0,nonfinite=0;float peak=0;
            for(int i=0;i<after.capacity();i+=4){boolean different=false,brighter=false;for(int c=0;c<3;c++){
                float a=after.get(i+c),b=s.before().get(i+c);if(!Float.isFinite(a)||!Float.isFinite(b)){nonfinite++;continue;}
                float delta=a-b;peak=Math.max(peak,Math.abs(delta));different|=Math.abs(delta)>1e-5f;brighter|=delta>1e-5f;
            }if(different)changed++;if(brighter)positive++;}
            var d=s.draw();var row=new LinkedHashMap<String,Object>(d.producer().details());row.put("paid_parent",d.producer().cast());row.put("render_frame",d.producer().frame());
            row.put("material",MATERIAL);row.put("normal_view",true);row.put("camera_modified_by_this_observer",false);row.put("changed_RGB_pixels",changed);row.put("brighter_RGB_pixels",positive);row.put("maximum_absolute_HDR_delta",peak);row.put("nonfinite_channels",nonfinite);
            row.put("actual_GL_draw",s.call());row.put("source_snapshot",d.snapshot());row.put("same_frame_original_skin",d.skin());row.put("actual_allocation",d.allocation());row.put("same_frame_normal_source_camera",d.camera());
            var camera=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();row.put("actual_camera_position_MC",List.of(camera.x,camera.y,camera.z));
            row.put("actual_camera_distance_to_owner_MC",camera.distanceTo(Minecraft.getInstance().player.position()));
            row.put("raw_float_HDR_comparison",true);row.put("visual_acceptance",false);PIXELS.add(row);
            if(changed>0&&positive>0&&nonfinite==0){POSITIVE.add(d.producer().particle());ArcIntegrationClientSmoke.nativePixelsChanged(d.producer().cast(),MATERIAL,d.producer().particle());}
        }catch(Throwable e){failed(e);}finally{MemoryUtil.memFree(s.before());if(after!=null)MemoryUtil.memFree(after);}
    }
    public static Map<String,Object> result(){
        var missing=expectedIdentities.stream().filter(i->!PUBLICATIONS.containsKey(i)).toList();String reason=failure;
        if(reason==null&&!expected)reason="Staff attack segment did not supply its actual terminal receipt";
        if(reason==null&&firstAllocation==0)reason="No actual Staff energy allocation observed";
        if(reason==null&&!missing.isEmpty())reason="No same-allocation source-clock snapshot for actual attack publications "+missing;
        if(reason==null&&!POSITIVE.containsAll(Set.of("80C33633","80C33634")))reason="Original particle33/34 normal-view HDR contribution is missing: "+POSITIVE;
        if(reason==null&&!cleaned)reason="Actual paid parent allocation did not clear after segment cancellation/budget end";
        var out=new LinkedHashMap<String,Object>();out.put("case",FEATURE);out.put("attempted",running);out.put("all_logic_passed",reason==null);out.put("failure",reason);out.put("paid_F_identity",paidIdentity);out.put("paid_parent",paidParent);
        out.put("expected_attack_publications",List.copyOf(expectedIdentities));out.put("allocation_publication_snapshots",List.copyOf(SNAPSHOTS));out.put("first_allocation_identity",firstAllocation);out.put("clock_origin_ordinal",Double.isNaN(firstOrigin)?null:firstOrigin);
        out.put("source_clock_monotonic",failure==null&&firstAllocation!=0);out.put("actual_cleanup_observed",cleaned);out.put("ticks_after_attack_receipt",tickAfterExpected);out.put("positive_original_particles",Set.copyOf(POSITIVE));out.put("pixel_readbacks",List.copyOf(PIXELS));
        out.put("readback_attempts_by_particle",Map.copyOf(ATTEMPTS));out.put("readback_attempts_by_publication",Map.copyOf(PUBLICATION_ATTEMPTS));
        out.put("source_material",MATERIAL);out.put("source_CPU",CPU);out.put("source_geometry",2);out.put("native_actor_lifecycle_verified",false);out.put("visual_acceptance",false);return out;
    }
    private ArcStaffEnergyPixelObserver(){}
}
