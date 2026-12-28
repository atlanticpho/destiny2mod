package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.input.WeaponChargeInput;
import com.atlanticpho.destiny2mod.client.render.NativeProjectileEffects;
import com.atlanticpho.destiny2mod.client.render.NativeProjectileHdr;
import com.atlanticpho.destiny2mod.combat.HeatWeapons;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.gametest.GuardianProjectileFeedbackFixture;
import com.atlanticpho.destiny2mod.network.ServerMessageTracer;
import com.google.gson.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

/** One bounded segment in the existing real-client batch. No event subscriber,
 * alternate controller flag, synthetic tracer feed, or performance-window pixel probe.
 * Instrumentation overhead belongs to this test addon, not production. */
public final class GuardianProjectileFeedbackSegment {
    public static final int WATCHDOG_TICKS=3200;
    private static final int QUERY_SLOTS=32,MAX_SAMPLES=20000;
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String,Field> FIELDS=new HashMap<>();
    private static final ArrayList<Run> RUNS=new ArrayList<>();
    private static final ArrayList<String> FAILURES=new ArrayList<>();
    private static final int[] START=new int[QUERY_SLOTS],END=new int[QUERY_SLOTS];
    private static final ArrayDeque<Integer> FREE=new ArrayDeque<>();
    private record Pending(int slot,Window window,String scope,FrameSample frame){}
    private record Scope(Run run,Window window,long began,long body,long hdr,long bodyQuads,long hdrQuads,
                         long uploads,long vertices,long parameters,long stretchedBirths,long stretchedQuads,int gpu,FrameSample frame){}
    private static final ArrayDeque<Pending> PENDING=new ArrayDeque<>();
    private static Scope renderScope;
    private static boolean active,done,gpuInitialized,gpuSupported,frameOpen,cleaned;
    private static int selectionCursor,frameGpu=-1,pendingDiscarded,queryDropped;
    private static List<Integer> selectedIndices=List.of();
    private static long frameSerial;
    private static long began,lastTick=-1,lastTickNanos,lastFrameNanos,frameBegan;
    private static Run current;private static Window frameWindow;
    private static FrameSample frameSample;
    private static CameraType originalCamera;private static Entity originalCameraEntity;private static Path output;private static String candidate;
    /** One identity for renderer work, full-frame timing and both asynchronous
     * GPU scopes. Missing observations stay missing, rather than becoming zero. */
    private static final class FrameSample {
        final long serial,tick;final Window window;String view;
        boolean observed,fullFrameComplete;int renderCalls,paths,points;
        long projectileCpu,fullCpu=-1,projectileGpu=-1,fullGpu=-1,body,hdr,quads,hdrQuads,stretchedBirths,stretchedQuads;
        int submittedBirths;boolean screenshot;
        final long[] modeQuads=new long[16],angularCalls=new long[16],angularPositive=new long[16];
        final IdentityHashMap<NativeProjectileEffects.Layer,long[]> layers=new IdentityHashMap<>();
        FrameSample(Window w,long tick,String view){serial=++frameSerial;this.tick=tick;window=w;this.view=view;}
        JsonObject json(){
            var row=new JsonObject();row.addProperty("frame",serial);row.addProperty("world_tick",tick);row.addProperty("window",window.name);row.addProperty("view",view);
            row.addProperty("projectile_render_observed",observed);row.addProperty("render_calls",renderCalls);row.addProperty("full_frame_complete",fullFrameComplete);
            row.addProperty("actual_body_active",observed&&quads>0);row.addProperty("actual_hdr_active",observed&&hdrQuads>0);
            row.addProperty("body_draws",body);row.addProperty("hdr_draws",hdr);row.addProperty("body_quads",quads);row.addProperty("hdr_quads",hdrQuads);
            row.addProperty("paths",paths);row.addProperty("points",points);
            row.addProperty("submitted_source_births",submittedBirths);row.addProperty("mode13_budgeted_births",stretchedBirths);row.addProperty("mode13_expanded_quads",stretchedQuads);
            row.addProperty("screenshot_after_timing_scopes",screenshot);
            row.add("projectile_cpu_ms",observed?new JsonPrimitive(projectileCpu/1e6):JsonNull.INSTANCE);
            row.add("full_frame_cpu_ms",fullCpu<0?JsonNull.INSTANCE:new JsonPrimitive(fullCpu/1e6));
            row.add("projectile_gpu_ms",projectileGpu<0?JsonNull.INSTANCE:new JsonPrimitive(projectileGpu/1e6));
            row.add("full_frame_gpu_ms",fullGpu<0?JsonNull.INSTANCE:new JsonPrimitive(fullGpu/1e6));
            var modes=new JsonObject();for(int m=0;m<modeQuads.length;m++)if(modeQuads[m]>0)modes.addProperty(Integer.toString(m),modeQuads[m]);row.add("actual_body_quads_by_mode",modes);
            var angles=new JsonObject();for(int m=0;m<angularCalls.length;m++)if(angularCalls[m]>0){var a=new JsonObject();a.addProperty("calls",angularCalls[m]);a.addProperty("positive_before_and_after",angularPositive[m]);angles.add(Integer.toString(m),a);}row.add("actual_angular_gate_by_mode",angles);
            var witnesses=new JsonArray();layers.forEach((layer,counts)->{if(counts[1]>0&&counts[2]>0){var w=new JsonObject();w.addProperty("mode",layer.mode);w.addProperty("node",layer.node);w.addProperty("positive_original_gate_calls",counts[1]);w.addProperty("actual_same_layer_body_quads",counts[2]);witnesses.add(w);}});row.add("same_layer_gate_and_submission",witnesses);
            return row;
        }
    }
    /** Input tuples are bounded, while all real gate results contribute to
     * counters. Acos is restricted to the bounded tuples and receipt export. */
    private static final class AngleBin {
        final int mode,node;final float start,span;long calls,zero,positive,eligiblePositive,nonfinite;
        double minimumAbsDot=Double.POSITIVE_INFINITY,maximumAbsDot=Double.NEGATIVE_INFINITY;
        final JsonArray first=new JsonArray(),eligible=new JsonArray();
        AngleBin(NativeProjectileEffects.Layer layer,float start,float span){mode=layer.mode;node=layer.node;this.start=start;this.span=span;}
        void add(Vec3 eye,Vec3 point,Vec3 axis,float before,float returned){
            calls++;if(!Float.isFinite(returned)||!Float.isFinite(before)){nonfinite++;return;}
            if(returned>0)positive++;else zero++;if(before>0&&returned>0)eligiblePositive++;
            double x=eye.x-point.x,y=eye.y-point.y,z=eye.z-point.z;
            double viewLength=Math.sqrt(x*x+y*y+z*z),axisLength=Math.sqrt(axis.lengthSqr());
            // Match Vec3.normalize's tiny-vector branch for diagnostics only.
            // The original returned alpha is always the admission evidence.
            double dot=viewLength<1.0e-4||axisLength<1.0e-4?0:Math.clamp(Math.abs((x*axis.x+y*axis.y+z*axis.z)/(viewLength*axisLength)),0,1);
            if(Double.isFinite(dot)){minimumAbsDot=Math.min(minimumAbsDot,dot);maximumAbsDot=Math.max(maximumAbsDot,dot);}
            boolean firstSample=first.size()<4,eligibleSample=before>0&&returned>0&&eligible.size()<4;
            if(firstSample||eligibleSample){var row=new JsonObject();row.add("eye",GSON.toJsonTree(new double[]{eye.x,eye.y,eye.z}));row.add("centre",GSON.toJsonTree(new double[]{point.x,point.y,point.z}));row.add("axis",GSON.toJsonTree(new double[]{axis.x,axis.y,axis.z}));
                row.addProperty("visible_before_angular",before);row.addProperty("original_returned_alpha",returned);
                row.add("folded_view_angle_degrees",Double.isFinite(dot)?new JsonPrimitive(Math.toDegrees(Math.acos(dot))):JsonNull.INSTANCE);
                if(firstSample)first.add(row);if(eligibleSample)eligible.add(row.deepCopy());}
        }
        JsonObject json(){var row=new JsonObject();row.addProperty("source_mode",mode);row.addProperty("source_node",node);row.addProperty("original_angle_start",start);row.addProperty("original_angle_span",span);
            row.addProperty("actual_gate_calls",calls);row.addProperty("returned_zero",zero);row.addProperty("returned_positive",positive);row.addProperty("positive_before_and_after",eligiblePositive);row.addProperty("nonfinite",nonfinite);
            row.add("minimum_folded_angle_degrees",Double.isFinite(maximumAbsDot)?new JsonPrimitive(Math.toDegrees(Math.acos(maximumAbsDot))):JsonNull.INSTANCE);
            row.add("maximum_folded_angle_degrees",Double.isFinite(minimumAbsDot)?new JsonPrimitive(Math.toDegrees(Math.acos(minimumAbsDot))):JsonNull.INSTANCE);
            row.add("first_input_tuples",first);row.add("positive_input_tuples",eligible);return row;}
    }
    private static final class Series {
        final ArrayList<Long> values=new ArrayList<>();long total,dropped,maximum;
        void add(long value){total+=value;maximum=Math.max(maximum,value);if(values.size()<MAX_SAMPLES)values.add(value);else dropped++;}
        JsonObject json(double divisor){
            var row=new JsonObject();row.addProperty("samples",values.size());row.addProperty("sum",total/divisor);row.addProperty("omitted_samples",dropped);
            if(!values.isEmpty()){
                var sorted=new ArrayList<>(values);sorted.sort(Long::compareTo);
                row.addProperty("mean",(double)total/(values.size()+dropped)/divisor);
                row.addProperty("p50",sorted.get(sorted.size()/2)/divisor);
                row.addProperty("p95",sorted.get(Math.min(sorted.size()-1,(int)(sorted.size()*.95)))/divisor);
                row.addProperty("p99",sorted.get(Math.min(sorted.size()-1,(int)(sorted.size()*.99)))/divisor);row.addProperty("maximum",maximum/divisor);
            }return row;
        }
    }
    private static final class Window {
        final String name;final LinkedHashMap<String,Series> series=new LinkedHashMap<>();
        final TreeMap<Integer,Long> modes=new TreeMap<>();
        final IdentityHashMap<NativeProjectileEffects.Layer,AngleBin> angles=new IdentityHashMap<>();
        final TreeMap<Integer,Integer> angularAndDrawFrames=new TreeMap<>();
        int bodyActiveFrames,bodyZeroFrames,unobservedFrames,hdrActiveFrames;
        int shots,renderFrames,worldFrames;long body,hdr,bodyQuads,hdrQuads,uploads,vertices,parameters,stretchedBirths,stretchedQuads,stretchedTwoQuadBirths;
        Window(String name){this.name=name;}
        void sample(String key,long value){series.computeIfAbsent(key,k->new Series()).add(Math.max(0,value));}
        long sum(String key){var s=series.get(key);return s==null?0:s.total;}
        JsonObject json(){
            var row=new JsonObject();row.addProperty("window",name);row.addProperty("actual_server_shots",shots);
            row.addProperty("render_calls",renderFrames);row.addProperty("world_frames",worldFrames);
            row.addProperty("body_active_frames",bodyActiveFrames);row.addProperty("body_zero_frames",bodyZeroFrames);row.addProperty("unobserved_projectile_frames",unobservedFrames);row.addProperty("hdr_active_frames",hdrActiveFrames);
            series.forEach((k,v)->row.add(k,v.json(k.endsWith("_ms")?1e6:1)));
            row.addProperty("actual_body_draws",body);row.addProperty("actual_hdr_draws",hdr);
            row.addProperty("actual_body_quads",bodyQuads);row.addProperty("actual_hdr_quads",hdrQuads);
            row.addProperty("mode13_budgeted_births",stretchedBirths);row.addProperty("mode13_expanded_quads",stretchedQuads);row.addProperty("mode13_two_quad_births",stretchedTwoQuadBirths);
            row.addProperty("actual_vbo_uploads",uploads);row.addProperty("actual_uploaded_vertices",vertices);row.addProperty("actual_parameter_uploads",parameters);
            row.add("actual_body_quads_by_source_mode",GSON.toJsonTree(modes));
            var gate=new JsonArray();angles.values().stream().sorted(Comparator.comparingInt((AngleBin a)->a.mode).thenComparingInt(a->a.node)).forEach(a->gate.add(a.json()));row.add("original_angular_gate",gate);
            row.add("same_frame_positive_gate_and_submitted_mode",GSON.toJsonTree(angularAndDrawFrames));
            row.add("projectile_cpu_ms_per_actual_shot",shots==0?JsonNull.INSTANCE:new JsonPrimitive(sum("projectile_cpu_ms")/1e6/shots));
            row.add("projectile_cpu_ns_per_submitted_body_quad",bodyQuads==0?JsonNull.INSTANCE:new JsonPrimitive((double)sum("projectile_cpu_ms")/bodyQuads));
            row.add("projectile_gpu_ms_per_actual_shot",shots==0||!series.containsKey("projectile_gpu_ms")?JsonNull.INSTANCE:new JsonPrimitive(sum("projectile_gpu_ms")/1e6/shots));
            row.add("projectile_cpu_ns_per_mode13_birth",stretchedBirths==0?JsonNull.INSTANCE:new JsonPrimitive((double)sum("projectile_cpu_ms")/stretchedBirths));
            row.add("projectile_cpu_ns_per_mode13_quad",stretchedQuads==0?JsonNull.INSTANCE:new JsonPrimitive((double)sum("projectile_cpu_ms")/stretchedQuads));
            row.add("projectile_gpu_ns_per_mode13_quad",stretchedQuads==0||!series.containsKey("projectile_gpu_ms")?JsonNull.INSTANCE:new JsonPrimitive((double)sum("projectile_gpu_ms")/stretchedQuads));
            row.addProperty("normalization_scope","render CPU includes body+HDR; body quad denominator counts original geometry once");
            row.addProperty("mode13_normalization_is_isolated_layer_timing",false);
            return row;
        }
    }
    private static final class Bin {
        long frames,paths,points,cpuNanos,quads;
    }
    private static final class Run {
        final int index;final GuardianProjectileFeedbackFixture.Spec spec;final long requested;
        final LinkedHashMap<String,Window> windows=new LinkedHashMap<>();
        final TreeMap<Integer,Bin> bins=new TreeMap<>();final TreeMap<Integer,Long> modes=new TreeMap<>();
        final ArrayList<String> failures=new ArrayList<>();final JsonArray events=new JsonArray(),samples=new JsonArray(),screenshots=new JsonArray();
        final ArrayList<FrameSample> frames=new ArrayList<>();long omittedJointFrames;
        long ready=-1,ended=-1,lastServer=-1,lastAcceptedShot=-1;int seenShots,quietFrames;long lastNonzero=-1;
        boolean switched,stopped,serverReady,retiredOld;double oldExpiry=-1,cleanupExpiry=-1;
        boolean tailVentRequested,sideCameraRequested,sideCameraRendered,sideReleased;int observer=-1;long sideObservedFrames;Vec3 sideActualEye;
        GuardianProjectileFeedbackFixture.Snapshot equipmentServer;int equipmentClientSlot=-1;String equipmentClientItem="",equipmentClientInstance="";
        long oldRetiredTick=-1;int maximumPaths,maximumPoints,maximumSubmittedBirths;String growthReview="NOT_EVALUATED";
        long stretchedBirths,stretchedQuads,stretchedTwoQuadBirths;boolean stretchedProfileBound,colourHeadProfileBound;
        final long initialEvictions=NativeProjectileEffects.pathEvictions;
        final long initialBudgetFrames=NativeProjectileEffects.particleBudgetReachedFrames;
        long observedEvictions,observedBudgetFrames;
        Run(int i,long tick){index=i;spec=GuardianProjectileFeedbackFixture.CASES.get(i);requested=tick;}
        Window window(String key){return windows.computeIfAbsent(key,Window::new);}
        void fail(String text){if(!failures.contains(text))failures.add(text);}
    }
    public static boolean enabled(){return active&&!done&&current!=null&&current.ready>=0;}
    private static Object field(Object receiver,String name){
        Class<?> type=receiver instanceof Class<?> c?c:receiver.getClass();String key=type.getName()+"#"+name;
        try{var f=FIELDS.get(key);if(f==null){f=type.getDeclaredField(name);f.setAccessible(true);FIELDS.put(key,f);}return f.get(receiver instanceof Class<?>?null:receiver);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Read-only projectile observation unavailable: "+key,error);}
    }
    private static long number(Object receiver,String name){return ((Number)field(receiver,name)).longValue();}
    private static double decimal(Object receiver,String name){return ((Number)field(receiver,name)).doubleValue();}
    private static Map<?,?> paths(){return (Map<?,?>)field(NativeProjectileEffects.class,"PATHS");}
    private static Object batch(){return field(NativeProjectileEffects.class,"BATCH");}
    private static String gun(long hash){return "destiny2_gunpack:weapon_"+hash;}
    private static String item(long hash){return "destiny2mod:weapon_"+hash+"_gun";}
    private static void keys(Minecraft mc,boolean shoot){
        mc.options.keyAttack.setDown(shoot);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyJump.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyShift.setDown(false);
    }
    public static void begin(Minecraft mc,long now,Path directory,String sha){
        if(active||done)throw new IllegalStateException("Projectile performance segment begins once");
        if(NativeProjectileEffects.pixelProbeEnabled())throw new IllegalStateException("Synchronous production pixel probes must be disabled");
        output=directory.resolve("projectile-performance");candidate=sha;originalCamera=mc.options.getCameraType();originalCameraEntity=mc.getCameraEntity();
        selectedIndices=NativeGuardianFeedbackBatchClientHarness.selectedCaseIndices("projectile",catalogIds());
        began=now;active=true;next(mc,now);
    }
    private static List<String> catalogIds(){return GuardianProjectileFeedbackFixture.CASES.stream().map(GuardianProjectileFeedbackFixture.Spec::id).toList();}
    public static int plannedTicks(){return selectedIndices.stream().mapToInt(i->GuardianProjectileFeedbackFixture.CASES.get(i).totalTicks()+40).sum();}
    private static void event(String text,long tick){if(current==null)return;var row=new JsonObject();row.addProperty("event",text);row.addProperty("tick",tick);current.events.add(row);}
    private static void next(Minecraft mc,long now){
        keys(mc,false);WeaponChargeInput.cancel();IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
        if(selectionCursor>=selectedIndices.size()){current=null;done=true;active=false;persist();return;}
        current=new Run(selectedIndices.get(selectionCursor),now);RUNS.add(current);mc.setScreen(null);mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);
        var previous=mc.player.getMainHandItem();boolean changed=mc.player.getInventory().selected!=0;
        mc.player.getInventory().selected=0;mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));
        if(changed)IClientPlayerGunOperator.fromLocalPlayer(mc.player).draw(previous);
        event("real_client_hotbar0_sent_before_server_prepare",now);
        mc.player.connection.sendCommand("d2projectilefeedback prepare "+current.index);event("single_controller_real_server_prepare",now);persist();
    }
    private static String window(Run r,long now){
        long age=now-r.ready;
        if(r.spec.sideTicks()>0&&age>=r.spec.ticks())return "side_coverage";
        if(r.spec.visualFireTicks()>0&&age>=r.spec.firstFireEnd()&&age<r.spec.fireEnd())return "visual_capture";
        if(age>=r.spec.fireEnd())return "tail";
        if(age>=10&&age<r.spec.fireStart())return "idle";
        if(age<r.spec.steadyStart()||r.spec.switches()&&age>=r.spec.firstFireEnd()&&age<r.spec.secondFireStart()+40)return "initial_peak";
        return "steady";
    }
    private static boolean shooting(Run r,long age){
        if(r.spec.sideTicks()>0&&age>=r.spec.ticks())return r.sideCameraRendered&&age<r.spec.ticks()+r.spec.sideFireTicks();
        return age>=r.spec.fireStart()&&age<(r.spec.switches()?r.spec.firstFireEnd():r.spec.fireEnd())
            ||r.spec.secondFireStart()>=0&&age>=r.spec.secondFireStart()&&age<r.spec.fireEnd();
    }
    private static void select(Minecraft mc,int slot,long now){
        keys(mc,false);WeaponChargeInput.cancel();var previous=mc.player.getMainHandItem();mc.player.getInventory().selected=slot;
        mc.player.connection.send(new ServerboundSetCarriedItemPacket(slot));
        IClientPlayerGunOperator.fromLocalPlayer(mc.player).draw(previous);event("real_hotbar_selection_"+slot,now);
    }
    public static boolean tick(Minecraft mc,long now){
        if(done)return true;if(!active||now==lastTick)return false;
        long nano=System.nanoTime();if(current!=null&&current.ready>=0&&lastTickNanos>0)current.window(window(current,now)).sample("client_tick_interval_ms",nano-lastTickNanos);
        lastTick=now;lastTickNanos=nano;
        if(now-began>WATCHDOG_TICKS){
            current.fail("bounded_performance_segment_watchdog_"+WATCHDOG_TICKS+"_ticks");current.ended=now;
            for(String failure:current.failures)FAILURES.add(current.spec.id()+":"+failure);
            keys(mc,false);done=true;active=false;persist();return true;
        }
        var r=current;var server=GuardianProjectileFeedbackFixture.snapshot();
        // Case indices are one-shot within this controller; exact stack UUID
        // closes the equipment barrier without assuming equal client/server
        // tick-clock receipt latency.
        if(server!=null&&server.index()==r.index&&server.id().equals(r.spec.id())){
            r.observer=server.cameraObserver();
            if(r.ready<0){r.equipmentServer=server;r.equipmentClientSlot=mc.player.getInventory().selected;
                r.equipmentClientItem=BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString();r.equipmentClientInstance=ShotContext.weaponId(mc.player.getMainHandItem());}
            if(r.ready<0&&server.selected()==0&&mc.player.getInventory().selected==0&&server.item().equals(item(r.spec.primary()))&&BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(server.item())
                &&ShotContext.weaponId(mc.player.getMainHandItem()).equals(server.instance())){
                r.ready=now;r.serverReady=true;event("actual_equipment_and_instance_ready",now);
                for(long hash:new long[]{r.spec.primary(),r.spec.secondary()})if(hash>0&&NativeProjectileEffects.profile(ResourceLocation.parse(gun(hash)))==null)r.fail("missing_actual_native_profile_"+hash);
                if(r.spec.modes().contains(13)){
                    var profile=NativeProjectileEffects.profile(ResourceLocation.parse(gun(r.spec.primary())));
                    if(profile!=null)for(var layer:profile.layers)if(layer.mode==13&&layer.node==1
                        &&layer.source_geometry_mode==5&&layer.source_trail_record_vectors==3&&layer.source_spatial_fraction_descriptor==35
                        &&layer.source_spatial_points!=null&&layer.source_spatial_points.length==2
                        &&layer.source_particle77!=null&&"80CEE0F4".equals(layer.source_particle77.sequence)&&layer.source_particle77.work_index==1)r.stretchedProfileBound=true;
                    if(!r.stretchedProfileBound)r.fail("mode13_own_Work1_geometry5_two_point_loaded_profile_missing");
                }
                if(r.spec.modes().contains(14)){
                    var profile=NativeProjectileEffects.profile(ResourceLocation.parse(gun(r.spec.primary())));
                    if(profile!=null)for(var layer:profile.layers)if(layer.mode==14&&layer.source_geometry_mode==2
                        &&layer.source_trail_record_vectors==4&&layer.source_emitter_duration==1
                        &&layer.source_emitter_uv_expression!=null&&layer.source_particle77!=null
                        &&"80CEE0F4".equals(layer.source_particle77.sequence)&&layer.source_particle77.work_index==0)r.colourHeadProfileBound=true;
                    if(!r.colourHeadProfileBound)r.fail("mode14_own_Work0_colour_head_loaded_profile_missing");
                }
            }
            if(server.tick()!=r.lastServer){
                r.lastServer=server.tick();
                while(r.ready>=0&&r.seenShots<server.accepted().size()){
                    var shot=server.accepted().get(r.seenShots++);r.window(window(r,shot.tick())).shots++;
                    if(shot.slot()==0&&shot.gun().equals(gun(r.spec.primary())))r.lastAcceptedShot=shot.tick();
                }
                if(server.tick()%10==0&&r.samples.size()<100)r.samples.add(GSON.toJsonTree(server));
            }
        }
        if(r.ready<0){if(now-r.requested>40){r.fail("real_server_equipment_ack_timeout");finish(mc,now);}return done;}
        long age=now-r.ready;
        boolean side=r.spec.sideTicks()>0&&age>=r.spec.ticks();
        if(side){
            if(!r.sideCameraRequested){r.sideCameraRequested=true;r.quietFrames=0;event("side_coverage_camera_requested_after_original_FP_tail",now);}
            var observer=mc.level.getEntity(r.observer);
            if(observer!=null&&!observer.isRemoved()){mc.setCameraEntity(observer);mc.options.setCameraType(CameraType.FIRST_PERSON);}
        }else{mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);}
        if(r.spec.switches()&&age>=r.spec.firstFireEnd()&&!r.switched){r.switched=true;r.oldExpiry=expiryForGun(gun(r.spec.primary()));select(mc,1,now);}
        boolean fire=shooting(r,age);keys(mc,fire);mc.setScreen(null);var operator=IClientPlayerGunOperator.fromLocalPlayer(mc.player);operator.aim(false);
        if(r.spec.sideTicks()>0&&!side&&age>=r.spec.fireEnd()&&!r.tailVentRequested&&HeatWeapons.isHeat(mc.player.getMainHandItem())){
            r.tailVentRequested=true;operator.reload();event("real_heat_reload_input_only_in_original_FP_tail",now);
        }
        if(side&&fire){r.stopped=false;r.quietFrames=0;}
        if(fire){operator.shoot();var stack=mc.player.getMainHandItem();var igun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
            if(igun!=null&&!HeatWeapons.isHeat(stack)&&igun.getCurrentAmmoCount(stack)==0)operator.reload();}
        if(!fire&&age>=r.spec.fireEnd()&&!r.stopped){
            r.stopped=true;r.cleanupExpiry=expiryForGun(null);event("real_fire_input_released_no_container_clear",now);
            if(r.spec.emptiesOnStop())select(mc,2,now);
        }
        if(side&&age>=r.spec.ticks()+r.spec.sideFireTicks()&&!r.sideReleased){
            r.sideReleased=true;r.stopped=true;r.quietFrames=0;r.cleanupExpiry=expiryForGun(null);event("side_real_fire_input_released_natural_tail_begins",now);
        }
        if(age>=r.spec.totalTicks())finish(mc,now);return done;
    }
    private static double expiryForGun(String expected){
        double latest=-1;
        for(var entry:paths().entrySet()){
            var p=entry.getValue();if(expected!=null&&!expected.equals(field(p,"gun").toString()))continue;
            var profile=(NativeProjectileEffects.Profile)field(p,"profile");double life=0;
            for(var layer:profile.layers)for(var track:layer.variants)life=Math.max(life,track.lifetime);
            Object tracer=field(p,"tracer");
            double end=tracer instanceof ServerMessageTracer t?decimal(p,"tracerBirth")+t.maxDist()/(t.speed()*20.):decimal(p,"lastSeen");
            latest=Math.max(latest,end+life);
        }return latest;
    }
    private static void initGpu(){
        if(gpuInitialized)return;gpuInitialized=true;gpuSupported=GL.getCapabilities().OpenGL33||GL.getCapabilities().GL_ARB_timer_query;
        if(gpuSupported)for(int i=0;i<QUERY_SLOTS;i++){START[i]=GL15.glGenQueries();END[i]=GL15.glGenQueries();FREE.addLast(i);}
    }
    private static int gpuBegin(){
        initGpu();if(!gpuSupported)return -1;if(FREE.isEmpty()){queryDropped++;return -1;}
        int slot=FREE.removeFirst();GL33.glQueryCounter(START[slot],GL33.GL_TIMESTAMP);return slot;
    }
    private static void gpuEnd(int slot,Window window,String scope,FrameSample frame){
        if(slot<0)return;GL33.glQueryCounter(END[slot],GL33.GL_TIMESTAMP);PENDING.addLast(new Pending(slot,window,scope,frame));
    }
    private static void conditioned(Window window,FrameSample frame,String metric,long value){
        String classification=frame==null||!frame.observed?"unobserved_render_":frame.quads>0?"body_active_":"body_zero_";
        window.sample(classification+metric,value);
        if(frame!=null&&frame.observed&&frame.hdrQuads>0)window.sample("hdr_active_"+metric,value);
    }
    /** Only read already available start AND end timestamps. No result wait. */
    private static void pollGpu(){
        for(int n=0;n<QUERY_SLOTS&&!PENDING.isEmpty();n++){
            var p=PENDING.getFirst();
            if(GL15.glGetQueryObjecti(END[p.slot],GL15.GL_QUERY_RESULT_AVAILABLE)==0||GL15.glGetQueryObjecti(START[p.slot],GL15.GL_QUERY_RESULT_AVAILABLE)==0)break;
            long end=GL33.glGetQueryObjectui64(END[p.slot],GL15.GL_QUERY_RESULT),start=GL33.glGetQueryObjectui64(START[p.slot],GL15.GL_QUERY_RESULT);
            if(end<start)throw new IllegalStateException("GPU timestamp moved backwards");
            long elapsed=end-start;p.window.sample(p.scope+"_gpu_ms",elapsed);conditioned(p.window,p.frame,p.scope+"_gpu_ms",elapsed);
            if(p.frame!=null){if(p.scope.equals("projectile"))p.frame.projectileGpu=p.frame.projectileGpu<0?elapsed:p.frame.projectileGpu+elapsed;else if(p.scope.equals("full_frame"))p.frame.fullGpu=elapsed;}
            PENDING.removeFirst();FREE.addLast(p.slot);
        }
    }
    public static void frameBegin(Minecraft mc){
        if(!enabled()||mc.level==null)return;pollGpu();
        frameWindow=current.window(window(current,mc.level.getGameTime()));
        frameSample=newFrame(current,frameWindow,mc.level.getGameTime(),actualView(mc,current));
        frameGpu=gpuBegin();frameBegan=System.nanoTime();frameOpen=true;
    }
    private static FrameSample newFrame(Run r,Window window,long tick,String view){
        var sample=new FrameSample(window,tick,view);if(r.frames.size()<MAX_SAMPLES)r.frames.add(sample);else r.omittedJointFrames++;return sample;
    }
    private static String actualView(Minecraft mc,Run r){
        var camera=mc.gameRenderer.getMainCamera();
        if(mc.getCameraEntity()==mc.player&&camera.getEntity()==mc.player&&mc.options.getCameraType().isFirstPerson())return "actual_first_person_owner";
        if(r.observer>=0&&mc.getCameraEntity()!=null&&mc.getCameraEntity().getId()==r.observer&&camera.getEntity()==mc.getCameraEntity())return "actual_server_side_observer";
        return "camera_transition_or_unobserved";
    }
    public static void renderBegin(){
        if(!enabled())return;var r=current;var mc=Minecraft.getInstance();var w=r.window(window(r,mc.level.getGameTime()));var b=batch();
        var frame=frameOpen&&frameSample!=null&&frameSample.window==w?frameSample:newFrame(r,w,mc.level.getGameTime(),actualView(mc,r));
        frame.view=actualView(mc,r);
        // This is the actual camera consumed by the world renderer, after its
        // update, not the requested entity in the preceding game tick.
        if(w.name.equals("side_coverage")&&actualView(mc,r).equals("actual_server_side_observer")){
            if(!r.sideCameraRendered)event("actual_server_observer_reached_world_renderer",mc.level.getGameTime());
            r.sideCameraRendered=true;r.sideObservedFrames++;r.sideActualEye=mc.gameRenderer.getMainCamera().getPosition();
        }
        long body=NativeProjectileEffects.bodyDrawSubmissions,hdr=NativeProjectileEffects.hdrDrawSubmissions,
            quads=NativeProjectileEffects.bodyQuads,lightQuads=NativeProjectileEffects.hdrQuads,
            uploads=number(b,"uploads"),vertices=number(b,"uploadedVertices"),parameters=number(b,"parameterUploads");
        int query=gpuBegin();renderScope=new Scope(r,w,System.nanoTime(),body,hdr,quads,lightQuads,uploads,vertices,parameters,
            NativeProjectileEffects.stretchedBirthSubmissions,NativeProjectileEffects.stretchedQuadSubmissions,query,frame);
    }
    /** Sole observer called by WrapOperation. No alpha is recomputed or
     * substituted; only real post-age/span angular candidates are counted. */
    public static void angularFade(NativeProjectileEffects.Layer layer,Vec3 eye,Vec3 centre,Vec3 axis,float start,float span,float before,float returned){
        var scope=renderScope;if(scope==null)return;
        var bin=scope.window.angles.computeIfAbsent(layer,k->new AngleBin(k,start,span));bin.add(eye,centre,axis,before,returned);
        var sameLayer=scope.frame.layers.computeIfAbsent(layer,k->new long[3]);sameLayer[0]++;if(before>0&&returned>0)sameLayer[1]++;
        int mode=layer.mode;if(mode>=0&&mode<scope.frame.angularCalls.length){scope.frame.angularCalls[mode]++;if(before>0&&returned>0)scope.frame.angularPositive[mode]++;}
    }
    public static void renderEnd(){
        if(renderScope==null)return;long elapsed=System.nanoTime()-renderScope.began;var scope=renderScope;renderScope=null;
        gpuEnd(scope.gpu,scope.window,"projectile",scope.frame);var r=scope.run;var w=scope.window;w.renderFrames++;w.sample("projectile_cpu_ms",elapsed);
        long body=NativeProjectileEffects.bodyDrawSubmissions-scope.body,hdr=NativeProjectileEffects.hdrDrawSubmissions-scope.hdr;
        long quads=NativeProjectileEffects.bodyQuads-scope.bodyQuads,lightQuads=NativeProjectileEffects.hdrQuads-scope.hdrQuads;
        long stretchedBirths=NativeProjectileEffects.stretchedBirthSubmissions-scope.stretchedBirths,
            stretchedQuads=NativeProjectileEffects.stretchedQuadSubmissions-scope.stretchedQuads;
        var frame=scope.frame;frame.observed=true;frame.renderCalls++;frame.projectileCpu+=elapsed;frame.body+=body;frame.hdr+=hdr;frame.quads+=quads;frame.hdrQuads+=lightQuads;
        frame.stretchedBirths+=stretchedBirths;frame.stretchedQuads+=stretchedQuads;
        conditioned(w,frame,"projectile_cpu_ms",elapsed);
        w.body+=body;w.hdr+=hdr;w.bodyQuads+=quads;w.hdrQuads+=lightQuads;var b=batch();
        w.uploads+=number(b,"uploads")-scope.uploads;w.vertices+=number(b,"uploadedVertices")-scope.vertices;w.parameters+=number(b,"parameterUploads")-scope.parameters;
        w.sample("body_draws_per_render",body);w.sample("hdr_draws_per_render",hdr);w.sample("body_quads_per_render",quads);w.sample("hdr_quads_per_render",lightQuads);
        int pathCount=paths().size(),points=0,oldPaths=0;for(var p:paths().values()){
            points+=((List<?>)field(p,"points")).size();if(field(p,"gun").toString().equals(gun(r.spec.primary())))oldPaths++;
        }
        r.maximumPaths=Math.max(r.maximumPaths,pathCount);r.maximumPoints=Math.max(r.maximumPoints,points);
        frame.paths=pathCount;frame.points=points;
        w.sample("active_paths",pathCount);w.sample("resident_source_points",points);
        r.observedEvictions=NativeProjectileEffects.pathEvictions-r.initialEvictions;
        r.observedBudgetFrames=NativeProjectileEffects.particleBudgetReachedFrames-r.initialBudgetFrames;
        // Like BATCH metadata, this production field can retain its previous
        // value when the world renderer returns early with empty PATHS.
        int submittedBirths=body>0?NativeProjectileEffects.lastFrameSubmittedBirths:0;
        frame.submittedBirths+=submittedBirths;r.maximumSubmittedBirths=Math.max(r.maximumSubmittedBirths,submittedBirths);
        w.sample("submitted_source_births",submittedBirths);
        w.sample("geometry_scratch_capacity",NativeProjectileEffects.geometryScratchCapacity());
        // Empty PATHS returns before BATCH.begin/HDR.begin, so their private
        // last-frame metadata is stale. Never count it as current work.
        long actualMode13Quads=0;
        if(body>0){var pool=(List<?>)field(b,"pool");int used=((Number)field(b,"used")).intValue();
            for(int i=0;i<used;i++){var draw=pool.get(i);var layer=(NativeProjectileEffects.Layer)field(draw,"layer");long count=number(draw,"quads");
                if(count<=0)continue;r.modes.merge(layer.mode,count,Long::sum);w.modes.merge(layer.mode,count,Long::sum);
                if(layer.mode==13){actualMode13Quads+=count;if(r.spec.modes().contains(13)&&layer.node!=1)r.fail("mode13_actual_draw_is_not_own_Work1");}
                frame.layers.computeIfAbsent(layer,k->new long[3])[2]+=count;
                if(layer.mode>=0&&layer.mode<frame.modeQuads.length)frame.modeQuads[layer.mode]+=count;}}
        if(r.spec.modes().contains(13)){
            if(pathCount>128||submittedBirths>512)r.fail("actual_path_or_source_birth_budget_exceeded");
            if(stretchedBirths>submittedBirths)r.fail("mode13_births_are_not_accounted_in_shared_source_budget");
            if(stretchedBirths<0||stretchedQuads<stretchedBirths||stretchedQuads>stretchedBirths*2)r.fail("mode13_geometry5_budgeted_birth_to_expanded_quad_contract_broken");
            else{
                long twoQuadBirths=stretchedQuads-stretchedBirths;
                w.stretchedBirths+=stretchedBirths;w.stretchedQuads+=stretchedQuads;w.stretchedTwoQuadBirths+=twoQuadBirths;
                r.stretchedBirths+=stretchedBirths;r.stretchedQuads+=stretchedQuads;r.stretchedTwoQuadBirths+=twoQuadBirths;
            }
            if(actualMode13Quads!=stretchedQuads)r.fail("mode13_expanded_quads_and_actual_body_backend_disagree");
            w.sample("mode13_budgeted_births_per_render",stretchedBirths);w.sample("mode13_expanded_quads_per_render",stretchedQuads);
        }
        var hdrStats=NativeProjectileHdr.stats();w.sample("hdr_cpu_ms",hdr>0?hdrStats.totalCpuNanos():0);
        w.sample("hdr_radiance_cpu_ms",hdr>0?hdrStats.radianceCpuNanos():0);w.sample("hdr_post_cpu_ms",hdr>0?hdrStats.postCpuNanos():0);
        w.sample("hdr_clear_pixels",hdr>0?hdrStats.clearPixels():0);w.sample("hdr_blur_pixels",hdr>0?hdrStats.blurPixels():0);w.sample("hdr_composite_pixels",hdr>0?hdrStats.compositePixels():0);
        w.sample("hdr_depth_copies",hdr>0?hdrStats.depthCopies():0);
        long tick=Minecraft.getInstance().level.getGameTime();int age=(int)(tick-r.ready);
        var bin=r.bins.computeIfAbsent(age/20,k->new Bin());bin.frames++;bin.paths+=pathCount;bin.points+=points;bin.cpuNanos+=elapsed;bin.quads+=quads;
        if(r.switched&&age>=144&&oldPaths==0&&!r.retiredOld){r.retiredOld=true;r.oldRetiredTick=tick;event("old_weapon_paths_naturally_retired",tick);}
        if(r.switched&&r.oldExpiry>=0&&tick/20.>r.oldExpiry+.15&&oldPaths>0)r.fail("old_weapon_paths_survived_source_lifetime_after_switch");
    }
    public static void frame(Minecraft mc){
        if(frameOpen){long nano=System.nanoTime();gpuEnd(frameGpu,frameWindow,"full_frame",frameSample);frameWindow.worldFrames++;frameWindow.sample("full_frame_cpu_ms",nano-frameBegan);
            frameSample.fullCpu=nano-frameBegan;frameSample.fullFrameComplete=true;conditioned(frameWindow,frameSample,"full_frame_cpu_ms",nano-frameBegan);
            if(!frameSample.observed)frameWindow.unobservedFrames++;else if(frameSample.quads>0)frameWindow.bodyActiveFrames++;else frameWindow.bodyZeroFrames++;
            if(frameSample.observed&&frameSample.hdrQuads>0)frameWindow.hdrActiveFrames++;
            var witnessedModes=new TreeSet<Integer>();frameSample.layers.forEach((layer,counts)->{if(counts[1]>0&&counts[2]>0)witnessedModes.add(layer.mode);});
            witnessedModes.forEach(m->frameWindow.angularAndDrawFrames.merge(m,1,Integer::sum));
            // The render subscriber is called at multiple level stages. Ten
            // returns are not ten frames: cleanup is counted once here using
            // the full frame's actual aggregate work and final residents.
            if(current!=null&&current.stopped){
                if(frameSample.observed&&frameSample.paths==0&&frameSample.points==0&&frameSample.body==0&&frameSample.hdr==0
                    &&frameSample.quads==0&&frameSample.hdrQuads==0&&frameSample.stretchedBirths==0&&frameSample.stretchedQuads==0)current.quietFrames++;
                else{current.quietFrames=0;current.lastNonzero=frameSample.tick;}
            }
            if(lastFrameNanos>0)frameWindow.sample("frame_interval_ms",nano-lastFrameNanos);lastFrameNanos=nano;frameOpen=false;frameGpu=-1;}
        if(active)pollGpu();
        captureMode13(mc);
    }
    /** One useful actual framebuffer, after both timing scopes have ended and
     * only in the explicit visual window. No steady-frame readPixels/query wait. */
    private static void captureMode13(Minecraft mc){
        var r=current;var frame=frameSample;if(r==null||!r.spec.modes().contains(13)||!r.screenshots.isEmpty()||mc.level==null||frame==null)return;
        if(r.spec.modes().contains(14)){captureColourHead(mc,r,frame);return;}
        long now=mc.level.getGameTime();
        if(!frame.window.name.equals("visual_capture")||!window(r,now).equals("visual_capture")||!frame.fullFrameComplete
            ||!frame.view.equals("actual_first_person_owner")||r.lastAcceptedShot<0||now-r.lastAcceptedShot<0||now-r.lastAcceptedShot>3
            ||frame.modeQuads[13]<=0||frame.stretchedBirths<=0||frame.stretchedQuads<=frame.stretchedBirths
            ||r.spec.modes().contains(14)&&frame.modeQuads[14]<=0)return;
        var shot=new JsonObject();shot.addProperty("world_tick",now);shot.addProperty("render_frame",frame.serial);shot.addProperty("actual_latest_authoritative_shot_tick",r.lastAcceptedShot);
        shot.addProperty("mode13_budgeted_births",frame.stretchedBirths);shot.addProperty("mode13_expanded_quads",frame.stretchedQuads);shot.addProperty("actual_mode13_body_quads",frame.modeQuads[13]);
        shot.addProperty("actual_mode14_colour_head_body_quads",frame.modeQuads[14]);
        shot.addProperty("frozen_candidate_sha256",candidate);shot.addProperty("outside_initial_peak_steady_and_cleanup_windows",true);
        try{Files.createDirectories(output);Path image=output.resolve(r.spec.id()+"-native-trail-live.png");
            try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(image);}
            frame.screenshot=true;shot.addProperty("file",image.toString());shot.addProperty("status","captured_requires_visual_review");
        }catch(IOException error){shot.addProperty("status","capture_failed");shot.addProperty("error",error.toString());r.fail("mode13_actual_framebuffer_capture_failed");}
        r.screenshots.add(shot);
    }
    /** The source angular gate may hide a head-on strip. A real side camera
     * supplies its own bounded coverage, outside the FP timing workload. */
    private static void captureColourHead(Minecraft mc,Run r,FrameSample frame){
        long now=mc.level.getGameTime();boolean fp=frame.window.name.equals("visual_capture")&&frame.view.equals("actual_first_person_owner");
        boolean side=frame.window.name.equals("side_coverage")&&frame.view.equals("actual_server_side_observer");
        if((!fp&&!side)||!frame.fullFrameComplete||frame.modeQuads[14]<=0||r.lastAcceptedShot<0
            ||now-r.lastAcceptedShot<0||now-r.lastAcceptedShot>3)return;
        var shot=new JsonObject();shot.addProperty("world_tick",now);shot.addProperty("render_frame",frame.serial);
        shot.addProperty("actual_latest_authoritative_shot_tick",r.lastAcceptedShot);shot.addProperty("actual_view",frame.view);
        shot.addProperty("actual_mode14_colour_head_body_quads",frame.modeQuads[14]);shot.addProperty("outside_FP_performance_windows",true);
        try{Path image=output.resolve(r.spec.id()+"-colour-head-live.png");
            try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(image);}
            frame.screenshot=true;shot.addProperty("file",image.toString());shot.addProperty("status","captured_requires_visual_review");
        }catch(IOException error){r.fail("mode14_actual_framebuffer_capture_failed");shot.addProperty("error",error.toString());}
        r.screenshots.add(shot);
    }
    private static double mean(Window w,String metric){var s=w==null?null:w.series.get(metric);return s==null||s.values.isEmpty()?Double.NaN:(double)s.total/(s.values.size()+s.dropped);}
    private static void finish(Minecraft mc,long now){
        var r=current;if(r==null)return;keys(mc,false);r.ended=now;
        var steady=r.windows.get("steady");if(!r.serverReady||r.seenShots<2)r.fail("insufficient_real_authoritative_shots");
        if(steady==null||steady.renderFrames<20||steady.bodyQuads==0||steady.shots==0)r.fail("missing_warmed_actual_render_and_shot_window");
        if(steady==null||steady.hdrQuads==0)r.fail("no_actual_HDR_radiance_draw_in_warmed_window");
        var required=r.spec.modes();var missing=new TreeSet<>(required);missing.removeAll(r.modes.keySet());
        if(!missing.isEmpty())r.fail("required_actual_submitted_modes_not_exercised_"+missing);
        var missingSteady=new TreeSet<>(required);if(steady!=null)missingSteady.removeAll(steady.modes.keySet());
        // The source mode6 angular gate can legitimately reject the FP view.
        // Its coverage must then come from actual positive gate + submission
        // in the separate side view; never alter the original threshold.
        if(r.spec.sideTicks()>0){missingSteady.remove(6);missingSteady.remove(14);}
        if(!missingSteady.isEmpty())r.fail("required_warmed_actual_submitted_modes_not_exercised_"+missingSteady);
        if(steady==null||steady.bodyActiveFrames<20)r.fail("fewer_than_twenty_actual_body_active_steady_frames_performance_workload_not_exercised");
        if(r.spec.modes().contains(13)){
            if(!r.stretchedProfileBound||steady==null||steady.stretchedBirths==0||steady.stretchedTwoQuadBirths==0)r.fail("mode13_own_two_quad_actual_warmed_workload_not_exercised");
            if(gpuSupported&&(steady==null||!steady.series.containsKey("projectile_gpu_ms")||!steady.series.containsKey("full_frame_gpu_ms")))r.fail("mode13_actual_asynchronous_GPU_samples_missing");
            if(r.screenshots.isEmpty())r.fail(r.spec.modes().contains(14)?"mode14_live_source_qualified_trail_frame_not_captured"
                :"mode13_live_visual_window_actual_shot_and_two_quad_frame_not_captured");
        }
        if(r.spec.modes().contains(14)&&!r.colourHeadProfileBound)r.fail("mode14_own_colour_head_profile_not_consumed");
        if(r.spec.sideTicks()>0){
            var side=r.windows.get("side_coverage");
            if(!r.sideCameraRendered||r.sideObservedFrames<5)r.fail("real_side_camera_world_render_not_exercised");
            if(side==null||side.shots<1)r.fail("real_side_view_authoritative_shot_not_exercised");
            int angularMode=r.spec.modes().contains(14)?14:6;
            int witnesses=r.windows.values().stream().mapToInt(w->w.angularAndDrawFrames.getOrDefault(angularMode,0)).sum();
            if(witnesses<3)r.fail("source_mode"+angularMode+"_positive_angular_gate_and_actual_submission_same_frame_not_exercised");
            if(!r.sideReleased)r.fail("side_fire_release_not_observed");
        }
        if(r.spec.switches()&&(!r.switched||!r.retiredOld))r.fail("real_switch_or_natural_old_tail_retirement_missing");
        if(!r.stopped)r.fail("real_fire_release_not_observed");
        if(r.stopped&&r.quietFrames<10)r.fail("natural_path_point_and_draw_cleanup_did_not_reach_ten_frames_of_zero");
        // Report the longitudinal samples. A finite container cap alone does
        // not establish good performance or a flat steady-state workload.
        var eligible=r.bins.entrySet().stream().filter(e->e.getKey()>=r.spec.steadyStart()/20&&e.getKey()<r.spec.firstFireEnd()/20).map(Map.Entry::getValue).toList();
        if(eligible.size()>=3){double early=(double)eligible.getFirst().points/Math.max(1,eligible.getFirst().frames),late=(double)eligible.getLast().points/Math.max(1,eligible.getLast().frames);
            boolean rising=true;for(int i=1;i<eligible.size();i++)rising&=(double)eligible.get(i).points/Math.max(1,eligible.get(i).frames)>=(double)eligible.get(i-1).points/Math.max(1,eligible.get(i-1).frames);
            r.growthReview=rising&&late>Math.max(1,early)*1.5?"SUSTAINED_GROWTH_REQUIRES_INVESTIGATION":"BOUNDED_TRACE_REQUIRES_PERFORMANCE_REVIEW";
        }else r.growthReview="INSUFFICIENT_CONTIGUOUS_STEADY_BINS";
        for(String failure:r.failures)FAILURES.add(r.spec.id()+":"+failure);
        mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);event("actual_owner_camera_restored_before_server_observer_removal",now);
        mc.player.connection.sendCommand("d2projectilefeedback cleanup");event("server_fixture_cleanup_after_natural_renderer_observation",now);
        selectionCursor++;persist();next(mc,now);
    }
    private static JsonObject runJson(Run r){
        var row=new JsonObject();row.addProperty("case",r.spec.id());row.addProperty("primary",gun(r.spec.primary()));if(r.spec.secondary()>0)row.addProperty("secondary",gun(r.spec.secondary()));
        row.addProperty("fixture_index",r.index);row.addProperty("execution_status",r.ended>=0?"executed":"in_progress");
        row.addProperty("complete",r.ended>=0);row.addProperty("logic_passed",r.ended>=0&&r.failures.isEmpty());row.addProperty("performance_accepted",false);row.addProperty("source_effect_complete",false);
        row.addProperty("actual_authoritative_shots",r.seenShots);row.addProperty("maximum_actual_paths",r.maximumPaths);row.addProperty("maximum_resident_source_points",r.maximumPoints);
        row.addProperty("maximum_actual_submitted_source_births_per_render",r.maximumSubmittedBirths);
        if(r.spec.modes().contains(13)){
            var mode13=new JsonObject();mode13.addProperty("loaded_own_Work1_geometry5_two_point_profile",r.stretchedProfileBound);
            mode13.addProperty("budgeted_source_births",r.stretchedBirths);mode13.addProperty("expanded_quads",r.stretchedQuads);mode13.addProperty("actual_two_quad_births",r.stretchedTwoQuadBirths);
            mode13.addProperty("actual_body_backend_quads",r.modes.getOrDefault(13,0L));mode13.addProperty("source_spatial_points_per_birth",2);
            mode13.addProperty("allowed_visible_quads_per_submitted_birth","1..2; original per-point distance fade and undefined parallel basis may cull a point before submission");
            mode13.addProperty("shared_birth_budget",512);mode13.addProperty("path_budget",128);mode13.addProperty("maximum_mode13_quads_from_shared_birth_budget",1024);
            mode13.addProperty("actual_submissions_are_visual_acceptance",false);row.add("mode13_stretched_source_geometry",mode13);
        }
        row.addProperty("actual_path_evictions",r.observedEvictions);row.addProperty("source_particle_budget_reached_frames",r.observedBudgetFrames);
        row.addProperty("admission_review",r.observedEvictions>0||r.observedBudgetFrames>0?"SATURATION_REQUIRES_REVIEW_BEFORE_PERFORMANCE_ACCEPTANCE":"NO_OBSERVED_ADMISSION_SATURATION");
        row.addProperty("budget_reached_is_not_proof_of_dropped_births",true);
        row.addProperty("old_source_tail_retired",r.retiredOld);row.addProperty("old_tail_expected_latest_source_seconds",r.oldExpiry);row.addProperty("old_tail_observed_retired_world_tick",r.oldRetiredTick);
        row.addProperty("stop_expected_latest_source_seconds",r.cleanupExpiry);row.addProperty("final_zero_path_point_draw_frames",r.quietFrames);row.addProperty("last_nonzero_world_tick",r.lastNonzero);
        row.addProperty("resident_growth_review",r.growthReview);row.addProperty("growth_heuristic_is_performance_review_not_source_lifetime_proof",true);row.add("actual_body_quads_by_source_mode",GSON.toJsonTree(r.modes));
        var equipment=new JsonObject();equipment.addProperty("server_selected",r.equipmentServer==null?-1:r.equipmentServer.selected());
        equipment.addProperty("server_item",r.equipmentServer==null?"":r.equipmentServer.item());equipment.addProperty("server_instance",r.equipmentServer==null?"":r.equipmentServer.instance());
        equipment.addProperty("client_selected",r.equipmentClientSlot);equipment.addProperty("client_item",r.equipmentClientItem);equipment.addProperty("client_instance",r.equipmentClientInstance);equipment.addProperty("accepted",r.serverReady);
        row.add("actual_equipment_barrier",equipment);
        var side=new JsonObject();side.addProperty("planned_extra_ticks",r.spec.sideTicks());side.addProperty("planned_fire_ticks",r.spec.sideFireTicks());
        side.addProperty("server_observer_entity_id",r.observer);side.addProperty("actual_world_camera_observed",r.sideCameraRendered);side.addProperty("actual_world_camera_frames",r.sideObservedFrames);
        side.add("last_actual_camera_eye",r.sideActualEye==null?JsonNull.INSTANCE:GSON.toJsonTree(new double[]{r.sideActualEye.x,r.sideActualEye.y,r.sideActualEye.z}));
        side.addProperty("scope","source layer/angular coverage only; excluded from FP steady performance comparison; actual owner fire/aim direction unmodified");row.add("real_side_observer_coverage",side);
        var coverage=new JsonArray();for(int mode:r.spec.modes().stream().sorted().toList()){
            var m=new JsonObject();m.addProperty("mode",mode);m.addProperty("actual_submission",r.modes.getOrDefault(mode,0L)>0);
            var steady=r.windows.get("steady");m.addProperty("fp_steady_status",steady!=null&&steady.modes.getOrDefault(mode,0L)>0?"actual_submitted":"not_exercised");
            m.addProperty("same_frame_positive_original_gate_and_submission",r.windows.values().stream().mapToInt(w->w.angularAndDrawFrames.getOrDefault(mode,0)).sum());coverage.add(m);
        }row.add("source_mode_coverage",coverage);
        var windows=new JsonObject();r.windows.forEach((name,w)->windows.add(name,w.json()));row.add("windows",windows);
        var timeline=new JsonArray();r.bins.forEach((second,b)->{var item=new JsonObject();item.addProperty("second",second);item.addProperty("render_calls",b.frames);
            item.addProperty("mean_paths",(double)b.paths/Math.max(1,b.frames));item.addProperty("mean_points",(double)b.points/Math.max(1,b.frames));item.addProperty("mean_projectile_cpu_ms",(double)b.cpuNanos/Math.max(1,b.frames)/1e6);item.addProperty("mean_body_quads",(double)b.quads/Math.max(1,b.frames));timeline.add(item);});
        row.add("one_second_timeline",timeline);row.add("failures",GSON.toJsonTree(r.failures));row.add("inputs",r.events);row.add("actual_server_samples",r.samples);row.add("screenshots",r.screenshots);
        var joint=new JsonArray();r.frames.forEach(f->joint.add(f.json()));row.add("joint_frame_samples",joint);row.addProperty("omitted_joint_frame_samples",r.omittedJointFrames);return row;
    }
    public static JsonObject receipt(){
        var root=new JsonObject();root.addProperty("schema","guardian_feedback_actual_projectile_performance_v3");root.addProperty("frozen_candidate_sha256",candidate);
        root.addProperty("done",done);root.addProperty("catalog_cases",GuardianProjectileFeedbackFixture.CASES.size());root.addProperty("required_cases",selectedIndices.size());root.addProperty("completed_cases",RUNS.stream().filter(r->r.ended>=0).count());
        root.add("selection_ledger",NativeGuardianFeedbackBatchClientHarness.selectionLedger("projectile",catalogIds()));root.add("selected_original_fixture_indices",GSON.toJsonTree(selectedIndices));
        root.addProperty("all_logic_passed",done&&FAILURES.isEmpty()&&RUNS.size()==selectedIndices.size()&&RUNS.stream().allMatch(r->r.ended>=0));
        root.addProperty("performance_acceptance","PENDING_REVIEW_OF_DISTRIBUTIONS_WORKLOAD_AND_BOTTLENECKS");root.addProperty("visual_acceptance",false);root.addProperty("native_projectile_item7_complete",false);
        root.addProperty("input_workload","real single-player production shoot admission, native cadence/heat/reload, real hotbar changes; no synthetic tracer packets");
        root.addProperty("source_boundary","own barrel or proved selected-content profiles admitted; native sequence scheduler/impact remain separate source gaps; MC world motion and20Hz birth adapter are explicit");
        root.addProperty("initial_upload_windows_excluded_from_steady",true);root.addProperty("initial_peak_window_first_shot_ticks",40);root.addProperty("steady_starts_at_tick",80);
        root.addProperty("cleanup_case_window_exception","already warmed explicit early-stop case: shoot0..69; initial0..29, steady30..69; actual empty-slot stop70..239");
        root.addProperty("mode12_window","original FP fire40..139, steady80..139 and original tail retained; one real heat reload input only in original tail; side observer adds100/60/40/40ticks (total240), real fire first10/40/20/20ticks, followed by90/20/20/20ticks natural tail; missing angle/shot/draw coverage stays not_exercised");
        root.addProperty("mode13_window","existing MG index2; real continuous fire40..219; initial40..79/steady80..199 unchanged; visual_capture200..219 only; release220 then natural tail220..299; at most one actual owner framebuffer after timed scopes, requiring a recent authoritative shot and actual same-frame two-quad source birth");
        root.addProperty("mode14_window","colour-head case keeps the existing first-person workload; then actual server observer/fire40/tail60 coverage retains original angular rejection. One actual mode14-submitting framebuffer is permitted in the visual or side window only, after timing scopes. Mode15 prism is not admitted by this ordinary-shot case.");
        root.addProperty("cleanup_zero_observation","ten complete render frames, aggregate actual body/HDR/mode13 submissions and final PATHS/points; multiple render-level-stage returns never count as separate frames");
        root.addProperty("angular_scope","the real original angularFade return is observed once and unchanged; candidates already passed source age/span selection; distance/age/budget rejected candidates outside this call are not inferred");
        root.addProperty("side_view_is_FP_performance_workload",false);root.addProperty("active_distribution_classification","body_active/body_zero/unobserved_render derive from actual body quad submissions in the same FrameSample; HDR active is separate; original unsplit series include all observed frames");
        root.addProperty("actual_submissions_are_pixel_or_visual_proof",false);
        root.addProperty("same_workload_cross_revision_comparison",false);
        boolean mode13Selected=selectedIndices.stream().anyMatch(i->GuardianProjectileFeedbackFixture.CASES.get(i).modes().contains(13));
        root.addProperty("zero_screenshots_or_read_pixels",!mode13Selected);root.addProperty("zero_screenshots_or_read_pixels_in_performance_windows",true);
        root.addProperty("screenshot_limit",mode13Selected?1:0);root.addProperty("actual_screenshots",RUNS.stream().mapToInt(r->r.screenshots.size()).sum());
        root.addProperty("zero_gl_finish_or_query_waits",true);
        root.addProperty("gpu_timestamp_supported",gpuSupported);root.addProperty("gpu_query_ring_slots",QUERY_SLOTS);root.addProperty("gpu_query_dropped_when_full",queryDropped);root.addProperty("gpu_pending_not_waited",PENDING.size()+pendingDiscarded);
        root.addProperty("watchdog_ticks",WATCHDOG_TICKS);root.addProperty("planned_case_ticks",selectedIndices.stream().mapToInt(i->GuardianProjectileFeedbackFixture.CASES.get(i).totalTicks()).sum());
        root.addProperty("planned_max_equipment_wait_ticks",selectedIndices.size()*40);root.addProperty("planned_side_coverage_extra_ticks",selectedIndices.stream().mapToInt(i->GuardianProjectileFeedbackFixture.CASES.get(i).sideTicks()).sum());
        root.addProperty("observer_overhead","actual angular WrapOperation counters, vector diagnostics and up to8 input tuples/layer/window are within projectile CPU timing; reflection/statistics follow that interval and are inside full-frame CPU/GPU scopes. This addon overhead is present in this revision; cross-revision timing is descriptive. GPU availability polling never waits");
        var cases=new JsonArray();RUNS.forEach(r->cases.add(runJson(r)));root.add("cases",cases);root.add("failures",GSON.toJsonTree(FAILURES));
        var comparisons=new JsonArray();var control=RUNS.stream().filter(r->r.spec.id().equals("projectile_old_control")).findFirst().orElse(null);Window old=control==null?null:control.windows.get("steady");
        root.addProperty("old_control_status",control==null?"not_executed_no_current_baseline":"actual_current_projectile_old_control");
        for(var r:RUNS){var steady=r.windows.get("steady");var idle=r.windows.get("idle");var row=new JsonObject();row.addProperty("case",r.spec.id());
            for(String metric:List.of("projectile_cpu_ms","full_frame_cpu_ms","projectile_gpu_ms","full_frame_gpu_ms","hdr_cpu_ms","body_active_projectile_cpu_ms","body_active_full_frame_cpu_ms","body_active_projectile_gpu_ms","body_active_full_frame_gpu_ms")){
                double a=mean(steady,metric),b=mean(idle,metric),c=mean(old,metric);var data=new JsonObject();
                data.add("steady_minus_own_idle_ms",Double.isFinite(a)&&Double.isFinite(b)?new JsonPrimitive((a-b)/1e6):JsonNull.INSTANCE);
                data.add("steady_minus_old_weapon_ms",Double.isFinite(a)&&Double.isFinite(c)?new JsonPrimitive((a-c)/1e6):JsonNull.INSTANCE);row.add(metric,data);
            }row.addProperty("comparison_limit","different real weapons/cadences/source layers; descriptive, not equal-work speedup");comparisons.add(row);}
        root.add("relative_idle_and_old_control",comparisons);return root;
    }
    public static boolean failed(){return !FAILURES.isEmpty();}
    private static void persist(){if(output==null)return;try{Files.createDirectories(output);Path pending=output.resolve("receipt.pending.json");Files.writeString(pending,GSON.toJson(receipt()));Files.move(pending,output.resolve("receipt.json"),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
        catch(IOException error){throw new IllegalStateException("Cannot preserve external projectile performance evidence",error);}}
    public static void cleanup(Minecraft mc){
        if(cleaned)return;cleaned=true;
        keys(mc,false);WeaponChargeInput.cancel();if(mc.player!=null){IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);mc.player.connection.sendCommand("d2projectilefeedback cleanup");}
        if(frameOpen){gpuEnd(frameGpu,frameWindow,"partial_final_frame",frameSample);frameOpen=false;frameGpu=-1;}
        pollGpu();pendingDiscarded+=PENDING.size();PENDING.clear();FREE.clear();
        if(gpuInitialized&&gpuSupported)for(int i=0;i<QUERY_SLOTS;i++){GL15.glDeleteQueries(START[i]);GL15.glDeleteQueries(END[i]);}
        if(originalCamera!=null)mc.options.setCameraType(originalCamera);mc.setCameraEntity(originalCameraEntity!=null&&!originalCameraEntity.isRemoved()?originalCameraEntity:mc.player);active=false;persist();
    }
    private GuardianProjectileFeedbackSegment(){}
}
