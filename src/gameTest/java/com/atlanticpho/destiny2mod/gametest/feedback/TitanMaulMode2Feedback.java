package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.gametest.GuardianMotionFeedbackFixture.Spec;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** One normal paid Maul, its actual W41-43 draw identities, movement and
 * natural END. Existing pack/draw probes forward here; no subscriber or pose,
 * emitter, timeline, render or cast is manufactured by this observer. */
public final class TitanMaulMode2Feedback {
    private static final String ID="titan_maul_mode2_original_body_fire",KIND="titan_maul_mode2_fx";
    private static final long ITEM=2747500760L;
    private static final Set<Integer> WORKS=Set.of(41,42,43);
    private static final Map<Integer,String> MATERIALS=Map.of(41,"80C32D9D",42,"80C32DA9",43,"80C32DB4");
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static Path output;private static String candidate;private static Run current;private static volatile Facts latest;
    private record Facts(long tick,long parent,int remaining,int maximum,int charge,int busy,Vec3 position){}
    private record Origin(long serial,long frame,int work,int handle,long restart,long remaining,int clock,int flags,float fraction,int mode,Object cast){}
    private record Draw(Origin origin,String material,int vertices,int instances){}
    private static final class Run {
        final Spec spec;final int owner;final Set<String> failures=new LinkedHashSet<>();
        final Map<Object,Origin> geometry=new IdentityHashMap<>();final Map<Long,List<Draw>> draws=new LinkedHashMap<>();
        final Map<Integer,Set<String>> epochs=new LinkedHashMap<>();final Map<Integer,Integer> frames=new LinkedHashMap<>();
        final JsonArray rows=new JsonArray(),inputs=new JsonArray(),pictures=new JsonArray(),states=new JsonArray();
        long request=-1,parent,expectedEnd=-1,serverEnd=-1,geometryFrame=-1,lastSerial=-1,firstRelease=-1,lastState=-1;
        int quiet;float minimum=1,maximum;double travel;Vec3 movementOrigin;Object cast;boolean paid,ready,livePicture,cleanPicture;
        Run(Spec s,int owner){spec=s;this.owner=owner;}
    }
    public static List<Spec> cases(){return List.of(new Spec(ID,"minecraft:air",KIND,440,false,false,ITEM));}
    public static boolean matches(Spec spec){return spec.kind().equals(KIND);}
    public static void configure(Path directory,String sha){output=directory.resolve("titan-maul-mode2");candidate=sha;}
    public static void begin(Spec spec){current=null;latest=null;if(matches(spec))current=new Run(spec,Minecraft.getInstance().player.getId());}
    public static void serverTick(ServerPlayer p,Spec spec){if(!matches(spec))return;var s=NativeRoamingSupers.trackingState(p);
        latest=new Facts(p.level().getGameTime(),s!=null&&s.inventoryHash()==ITEM?s.castIdentity():0,
            s==null?0:s.remainingTicks(),s==null?0:s.maximumTicks(),p.getData(ModAttachmentTypes.SUPER_CHARGE.get()),
            p.getData(ModAttachmentTypes.ARC_BUSY.get()),p.position());}
    private static final ClassValue<Map<String,AccessibleObject>> MEMBERS=new ClassValue<>(){protected Map<String,AccessibleObject> computeValue(Class<?> t){
        var result=new HashMap<String,AccessibleObject>();for(Class<?> c=t;c!=null&&c!=Object.class;c=c.getSuperclass()){
            for(var f:c.getDeclaredFields()){f.setAccessible(true);result.putIfAbsent(f.getName(),f);}
            for(var m:c.getDeclaredMethods())if(m.getParameterCount()==0){m.setAccessible(true);result.putIfAbsent(m.getName(),m);}}
        return result;}};
    private static Object read(Object o,String key){try{var member=Objects.requireNonNull(MEMBERS.get(o.getClass()).get(key),key);return member instanceof Field f?f.get(o):((Method)member).invoke(o);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
    private static Object staticRead(String type,String key){try{var c=Class.forName("com.atlanticpho.destiny2mod.client.render."+type);var member=MEMBERS.get(c).get(key);return member instanceof Field f?f.get(null):((Method)member).invoke(null);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
    private static long n(Object o){return ((Number)o).longValue();}
    private static float scalar(Object channels,int key){for(var row:(List<?>)read(channels,"rows"))if(n(read(row,"name"))==key)return Float.intBitsToFloat((int)n(read(read(row,"value"),"xBits")));throw new IllegalStateException("Actual collected source input absent "+Integer.toHexString(key));}
    /** Actual collector.rasters RETURN: retain the exact returned geometry and
     * its original head restart writer, before the real renderer submits it. */
    public static void packed(Object work,List<?> rasters){var r=current;if(r==null||r.parent<=0)return;
        try{var cast=read(read(work,"view"),"cast");if(!cast.getClass().getName().equals("com.atlanticpho.destiny2mod.client.render.NativeBurningMaulPresentation$Cast"))return;
            var id=read(cast,"identity");if(n(read(id,"owner"))!=r.owner||n(read(id,"cast"))!=r.parent)return;
            var effect=read(read(read(work,"frame"),"collected"),"effect");
            for(var entry:((Map<?,?>)read(read(cast,"batch"),"entries")).values())if(read(entry,"effect")==effect){
                var request=read(entry,"request");int index=(int)n(read(request,"workIndex"));if(!WORKS.contains(index)||n(read(read(request,"definition"),"sequence"))!=0x80C3B374)return;
                long frame=GuardianPoseSockets.frame();if(r.geometryFrame!=frame){r.geometry.clear();r.geometryFrame=frame;}
                var phase=read(read(entry,"owner"),"phase");var clocks=read(read(read(phase,"timeline"),"owner"),"workState");var clock=Array.get(clocks,index);
                var channels=read(read(read(work,"frame"),"collected"),"channels");float fraction=scalar(channels,0x5033FF29);int mode=(int)scalar(channels,0x8B399753);
                if(!Float.isFinite(fraction)||fraction<0||fraction>1)throw new IllegalStateException("Actual MC remaining bridge outside0..1");
                if(r.cast!=null&&r.cast!=cast)r.failures.add("more_than_one_actual_Maul_source_owner");r.cast=cast;
                var origin=new Origin(n(staticRead("NativeSolarFrameReceipt","pendingSerial")),frame,index,(int)n(read(read(effect,"identity"),"poolHandle")),n(read(effect,"restartClock80")),n(read(clock,"remainingTicks")),(int)n(read(clock,"clockState")),(int)n(read(effect,"flagsAC")),fraction,mode,cast);
                for(var raster:rasters)if(n(read(raster,"sourcePass"))==7||n(read(raster,"sourcePass"))==8)r.geometry.put(read(raster,"geometry"),origin);return;
            }
        }catch(RuntimeException e){r.failures.add("actual_mode2_pack_observer: "+e);}}
    /** The existing original draw RETURN only, with the exact packed object. */
    public static void submitted(Object draw){var r=current;if(r==null)return;try{var origin=r.geometry.get(read(draw,"geometry"));if(origin==null||origin.frame()!=GuardianPoseSockets.frame())return;
        String material=String.valueOf(read(draw,"material"));var geometry=read(draw,"geometry");int count=(int)n(read(geometry,"count")),instances=(int)n(read(geometry,"instances"));
        if(!material.equals(MATERIALS.get(origin.work()))||count<=0||instances<=0)return;
        if(r.draws.size()>16)throw new IllegalStateException("Actual completed-frame forward absent");r.draws.computeIfAbsent(origin.serial(),k->new ArrayList<>()).add(new Draw(origin,material,count,instances));
    }catch(RuntimeException e){r.failures.add("actual_mode2_draw_observer: "+e);}}
    private static void input(Run r,String name,long tick){var row=new JsonObject();row.addProperty("input",name);row.addProperty("client_tick",tick);r.inputs.add(row);}
    public static void tick(Minecraft mc,Spec spec,int age,long tick){var r=current;if(r==null||!r.spec.id().equals(spec.id()))return;
        mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyJump.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);if(mc.getCameraEntity()!=mc.player)mc.setCameraEntity(mc.player);mc.player.setYRot(0);mc.player.setXRot(10);
        var f=latest;if(f==null)return;
        if(r.request<0&&age>=8&&mc.player.onGround()){NetworkHandler.sendToServer(new AbilityRequestPacket(3));r.request=tick;input(r,"one_normal_paid_Maul_slot3",tick);return;}
        if(f.parent()>0){if(r.parent!=0&&r.parent!=f.parent())r.failures.add("actual_paid_Maul_parent_changed");r.parent=f.parent();r.paid|=f.charge()<FistsRules.CHARGE;
            long end=f.tick()+f.remaining();if(r.expectedEnd<0){r.expectedEnd=end;r.firstRelease=tick;}else if(end!=r.expectedEnd||f.maximum()!=320)r.failures.add("existing_paid_countdown_changed");}
        if(r.firstRelease>=0&&tick-r.firstRelease>=50&&tick-r.firstRelease<90&&f.parent()==r.parent){if(r.movementOrigin==null){r.movementOrigin=f.position();input(r,"normal_forward_and_sprint_keys_for_body_effect_follow",tick);}mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(true);}
        if(r.movementOrigin!=null)r.travel=Math.max(r.travel,f.position().distanceTo(r.movementOrigin));
        if(r.parent>0&&f.parent()==0&&f.tick()>=r.expectedEnd){if(r.serverEnd<0){r.serverEnd=f.tick();input(r,"actual_natural_END_without_cancel",tick);}}
    }
    private static boolean raster(Object frame,String material){for(var s:(List<?>)read(frame,"submissions"))if(material.equals(read(s,"material"))&&"Raster".equals(read(s,"stage"))&&n(read(s,"commands"))>0&&n(read(s,"elements"))>0)return true;return false;}
    public static void frame(Minecraft mc){var r=current;if(r==null||mc.player==null||mc.level==null)return;
        try{var frame=staticRead("NativeSolarFrameReceipt","latest");if(frame==null||n(read(frame,"gameTick"))!=mc.level.getGameTime())return;long serial=n(read(frame,"serial"));if(serial==r.lastSerial)return;r.lastSerial=serial;
            var submitted=r.draws.remove(serial);r.draws.keySet().removeIf(k->k<serial);var active=new HashSet<Integer>();
            if(submitted!=null)for(var draw:submitted)if(raster(frame,draw.material())){var o=draw.origin();if((o.flags()&1)==0||o.clock()!=1||o.remaining()<=0||o.mode()!=2)continue;
                active.add(o.work());r.frames.merge(o.work(),1,Integer::sum);r.minimum=Math.min(r.minimum,o.fraction());r.maximum=Math.max(r.maximum,o.fraction());
                String epoch=o.handle()+"/"+Long.toUnsignedString(o.restart());if(r.epochs.computeIfAbsent(o.work(),k->new LinkedHashSet<>()).add(epoch)&&r.rows.size()<24){var row=new JsonObject();row.addProperty("parent",r.parent);row.addProperty("work",o.work());row.addProperty("material",draw.material());row.addProperty("actual_head",o.handle());row.addProperty("actual_restart_clock80",o.restart());row.addProperty("actual_work_remaining",o.remaining());row.addProperty("actual_mode6F0",o.mode());row.addProperty("actual_collected_MC_remaining_fraction",o.fraction());row.addProperty("completed_serial",serial);row.addProperty("actual_pose_frame",o.frame());row.addProperty("vertices",draw.vertices());row.addProperty("instances",draw.instances());r.rows.add(row);}}
            if(!r.livePicture&&active.containsAll(WORKS)&&r.travel>1){picture(mc,r,"live-moving-body-fire",serial);r.livePicture=true;}
            boolean cleared=r.serverEnd>=0&&r.cast!=null&&Boolean.TRUE.equals(read(r.cast,"drained"))&&NativeRoamingSuperClient.state(mc.player)==null&&GuardianActionClient.actionKind(mc.player)==0;
            var retired=(Map<?,?>)staticRead("NativeBurningMaulPresentation","RETIRED");cleared&=r.cast!=null&&"source_tail_retired".equals(retired.get(read(r.cast,"identity")));
            if(cleared&&MATERIALS.values().stream().noneMatch(m->raster(frame,m)))r.quiet++;else r.quiet=0;
            if(r.quiet>=12){if(!r.cleanPicture){picture(mc,r,"after-natural-END-clean",serial);r.cleanPicture=true;}r.ready=true;}
            if(r.cast!=null&&(r.lastState<0||mc.level.getGameTime()-r.lastState>=20||r.ready)&&r.states.size()<32){r.lastState=mc.level.getGameTime();var row=new JsonObject();row.addProperty("tick",r.lastState);row.addProperty("mode",n(read(r.cast,"mode6F0")));row.addProperty("drained",Boolean.TRUE.equals(read(r.cast,"drained")));row.addProperty("quiet_completed_frames",r.quiet);row.add("actual_input_binding",JSON.toJsonTree(read(read(r.cast,"mode2Inputs"),"diagnostic")));r.states.add(row);}
        }catch(RuntimeException e){r.failures.add("actual_mode2_completed_frame_observer: "+e);}}
    private static void picture(Minecraft mc,Run r,String purpose,long serial){try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){Files.createDirectories(output);Path p=output.resolve(purpose+".png");image.writeToFile(p);var row=new JsonObject();row.addProperty("purpose",purpose);row.addProperty("file",p.toString());row.addProperty("completed_serial",serial);row.addProperty("actual_pose_frame",GuardianPoseSockets.frame());row.addProperty("candidate_sha256",candidate);row.addProperty("visual_acceptance",false);r.pictures.add(row);}catch(Exception e){r.failures.add("actual_picture_failed: "+e);}}
    public static boolean ready(){return current!=null&&current.ready;}
    public static JsonObject finish(Spec spec){var r=current;var out=new JsonObject();out.addProperty("handled",r!=null&&matches(spec));if(r==null||!matches(spec))return out;
        if(!r.paid||r.request<0||r.parent<=0)r.failures.add("normal_paid_Maul_missing");for(int work:WORKS)if(r.epochs.getOrDefault(work,Set.of()).size()<3||r.frames.getOrDefault(work,0)<3)r.failures.add("own_Work"+work+"_three_actual_drawn_5s_restart_epochs_missing");
        if(r.minimum>=.3||r.maximum<=.75)r.failures.add("actual_remaining_fraction_curve_coverage_missing");if(r.travel<=1)r.failures.add("actual_server_movement_for_attachment_missing");
        if(r.serverEnd<0||r.serverEnd<r.expectedEnd||!r.ready||r.quiet<12)r.failures.add("natural_END_original_tail_cleanup_missing");if(!r.livePicture||!r.cleanPicture)r.failures.add("targeted_actual_live_or_clean_picture_missing");
        out.addProperty("case",spec.id());out.addProperty("candidate_sha256",candidate);out.addProperty("paid_parent",r.parent);out.addProperty("actual_paid",r.paid);out.addProperty("actual_unchanged_countdown_END",r.expectedEnd);out.addProperty("actual_server_natural_END_observed",r.serverEnd);out.addProperty("actual_server_travel",r.travel);out.addProperty("minimum_actual_MC_remaining_fraction",r.minimum);out.addProperty("maximum_actual_MC_remaining_fraction",r.maximum);out.addProperty("quiet_completed_frames",r.quiet);out.add("normal_inputs",r.inputs);out.add("actual_original_drawn_restart_epochs",r.rows);out.add("epochs_by_work",JSON.toJsonTree(r.epochs));out.add("actual_completed_source_frames_by_work",JSON.toJsonTree(r.frames));out.add("actual_mode_and_input_states",r.states);out.add("targeted_actual_pictures",r.pictures);out.add("failures",JSON.toJsonTree(r.failures));out.addProperty("native_2C0_writer_recovered",false);out.addProperty("observer_calls_pose_or_render",false);out.addProperty("grip_retested",false);out.addProperty("visual_acceptance",false);
        try{Files.createDirectories(output);Files.writeString(output.resolve("receipt.json"),JSON.toJson(out)+"\n");}catch(Exception e){r.failures.add("receipt_write_failed: "+e);out.add("failures",JSON.toJsonTree(r.failures));}cleanup();return out;}
    public static void cleanup(){current=null;latest=null;}
    private TitanMaulMode2Feedback(){}
}
