package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.SuperClient;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.sound.GunSoundInstance;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.client.input.WeaponChargeInput;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.gametest.GuardianThermalHudFeedbackFixture;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.Consumer;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.joml.Matrix4f;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Six bounded cases owned by the existing combined-feedback controller. All
 * observations follow real consumers; no helper advances or samples source FX. */
public final class GuardianThermalHudFeedbackSegment {
    public static final int WATCHDOG_TICKS=2500;
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final List<String> RECLUSE_PARTS=List.of("native_c29360b3","native_d59da7d7","native_52ede88c");
    private static final Set<String> RECLUSE_MAG_MESHES=Set.of("mesh_80d03ef5_0_3","mesh_80d03ef5_3_3");
    private static final List<String> RECLUSE_HANDS=List.of("lefthand","righthand");
    // Five thermal frames plus the two distinct, consumer-backed Recluse views.
    private static final int CAPTURE_LIMIT=8;
    private static final Map<SoundInstance,SoundRequest> SOUND_REQUESTS=Collections.synchronizedMap(new IdentityHashMap<>());
    private static final ConcurrentLinkedQueue<SoundStarted> SOUND_STARTED=new ConcurrentLinkedQueue<>();
    private static boolean soundRegistered;private static long soundSequence;
    private record SoundRequest(Run run,String action,String weapon,String event,long tick,long sequence){}
    private record SoundStarted(SoundRequest request,int channel,boolean playing,String variant){}
    private static final class MeshStamp {
        final String bone,action,phase;final long frame;final int vertices;final double displacement;final float[] matrix;
        MeshStamp(String b,String a,String p,int n,double d,Matrix4f m){bone=b;action=a;phase=p;vertices=n;displacement=d;frame=ClientEvent.frameSeq();matrix=m.get(new float[16]);}
    }
    private static final class StreamStamp {
        final MeshStamp mesh;final Object source,type,consumer;int vertices;boolean flushed;
        StreamStamp(MeshStamp m,Object s,Object t,Object c){mesh=m;source=s;type=t;consumer=c;}
    }
    private static final class ReloadDraw {
        double maximumDisplacement;Double minimumReturned;
        final Set<String> departed=new LinkedHashSet<>(),returned=new LinkedHashSet<>();
        final Map<String,Integer> routes=new LinkedHashMap<>(),expectedSounds=new LinkedHashMap<>(),soundRequests=new LinkedHashMap<>(),soundStarts=new LinkedHashMap<>();
        final Set<String> soundChannels=new HashSet<>(),proofFrames=new HashSet<>();
        final JsonArray witnesses=new JsonArray(),audio=new JsonArray();
        int gpuReturns,streamFlushes;
    }
    private static final Map<Long,String> ICONS=Map.of(
        1863583117L,"80c24b26",2819552809L,"80c24ab1",1419158093L,"80c24a93",
        3146657388L,"80c24b41",3210792817L,"80c24a93",3354242550L,"80c24a93");
    private static final List<Run> RUNS=new ArrayList<>();
    private static final Set<String> HEALTH=new LinkedHashSet<>();
    private static final List<String> FAILURES=new ArrayList<>();
    private static boolean active,done,cleaned,oldHideGui;
    private static long began,lastTick=-1,lastFrame=-1;
    private static int index,captures;
    private static List<Integer> selected=List.of();
    private static Run current;private static Path output;private static String candidate;
    private static CameraType oldCamera;
    private static Consumer<BedrockGunModel> previousFp,ourFp;
    private static MaterialWork materialWork;
    private static ReticleWork reticleWork;
    private static final Set<Object> CAPTURED_LENSES=Collections.newSetFromMap(new IdentityHashMap<>());
    private static int lensCaptureStart=-1;
    private static long lensFrame=-1,pendingLensFrame=-1;
    private static Object pendingLensDraw;
    private static NativeLensRenderer.Layer pendingLensLayer;
    private static boolean lensFlushing;
    private static final class Range {
        float[] low,high;int samples;
        void add(float[] v){for(float value:v)if(!Float.isFinite(value)){current.fail("nonfinite_actual_consumer");return;}
            if(low==null){low=v.clone();high=v.clone();}for(int i=0;i<v.length;i++){
            low[i]=Math.min(low[i],v[i]);high[i]=Math.max(high[i],v[i]);}samples++;}
        double extent(){double out=0;if(low!=null)for(int i=0;i<low.length;i++)out=Math.max(out,high[i]-low[i]);return out;}
    }
    private static final class Geometry {
        float[] cold;final Map<String,Double> displacement=new LinkedHashMap<>();
        final Map<String,Integer> samples=new LinkedHashMap<>();final Map<String,Long> ticks=new HashMap<>();
    }
    private static final class MaterialWork {
        final ItemStack stack;final NativeLensRenderer.Layer layer;boolean constants;
        MaterialWork(ItemStack s,NativeLensRenderer.Layer l){stack=s;layer=l;}
    }
    private static final class ReticleWork {
        final Run run;final long frame;final String source,phase;final float bloom,fov,dx,dy;
        float[] values;int submissions;
        ReticleWork(net.minecraft.client.gui.GuiGraphics graphics,
                com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram program,float b,float f){
            run=current;frame=ClientEvent.frameSeq();source=program.sourceTag;phase=run.phase;bloom=b;fov=f;
            var center=graphics.pose().last().pose().transformPosition(new org.joml.Vector3f(graphics.guiWidth()/2f,graphics.guiHeight()/2f,0));
            dx=center.x-graphics.guiWidth()/2f;dy=center.y-graphics.guiHeight()/2f;
        }
    }
    private static final class ReloadSession {
        final String action,weapon;final long start,feed,ready,end;
        boolean fed,unlocked,cleared;int loaded;long lastObserved;
        ReloadSession(String a,GuardianThermalHudFeedbackFixture.Snapshot s){action=a;weapon=s.instance();var p=s.reload();start=p.start();feed=p.feed();ready=p.ready();end=p.end();}
        String key(){return action+"/"+weapon+"/"+start;}
    }
    private static final class Run {
        final GuardianThermalHudFeedbackFixture.Spec spec;final int index;final long requested;
        long ready=-1,renderReady=-1,ended=-1,phaseAt,closed=-1,lastSample=-1,lastPose=-1;String phase="await_render_release";
        boolean ventSeen,automaticPendingSeen,captured,departureCaptured,returnCaptured;float peakHeat;
        int shots,geometryCalls,materialSubmissions,lensSubmissions,posedFrames,barrierPoseBaseline,barrierHudBaseline;
        long cameraRequested=-1;
        final List<String> failures=new ArrayList<>(),sourceGaps=new ArrayList<>();
        final Set<String> serverStages=new LinkedHashSet<>(),clientStages=new LinkedHashSet<>(),ownedMeshes=new LinkedHashSet<>();
        final Map<String,Geometry> geometry=new LinkedHashMap<>();
        final Map<String,Map<String,float[]>> constants=new LinkedHashMap<>();
        final Map<String,Set<Integer>> heatSlots=new LinkedHashMap<>();
        final Map<String,Set<String>> materialBones=new LinkedHashMap<>();
        final Map<String,Integer> loadedPartFlags=new LinkedHashMap<>(),viewFrames=new LinkedHashMap<>(),materialViewSubmissions=new LinkedHashMap<>();
        final Map<String,Set<String>> eligibleMaterialBones=new LinkedHashMap<>(),passedMaterialBones=new LinkedHashMap<>();
        final Map<String,Map<String,float[]>> viewConstants=new LinkedHashMap<>();
        final Set<String> adsOnlyMaterials=new LinkedHashSet<>();
        final JsonArray visibilityWitnesses=new JsonArray();
        boolean coldAdsRequested,hotAdsRequested;long hotScopeReady=-1;
        long renderInputFrame=-1,modelInputFrame=-1;float renderInputPartial=Float.NaN,modelInputAim=Float.NaN;
        String renderInputItem="",renderInputInstance="";int previousWeaponRenderFrames;
        final Map<String,Long> actualHotAdsLensFrames=new LinkedHashMap<>();
        final Map<String,String> materialBackends=new LinkedHashMap<>();
        final Map<String,Integer> materialStages=new LinkedHashMap<>(),lensStages=new LinkedHashMap<>(),lensQueued=new LinkedHashMap<>(),hud=new LinkedHashMap<>();
        final Map<String,Integer> mechanicalInputCounts=new HashMap<>(),poseCounts=new HashMap<>();
        final Map<String,Map<String,Range>> partRanges=new LinkedHashMap<>();
        final Map<String,Range> runnerProgress=new LinkedHashMap<>();
        final Map<String,ReloadSession> reloadSessions=new LinkedHashMap<>();
        final Map<String,ReloadDraw> reloadDraws=new LinkedHashMap<>();
        final IdentityHashMap<Object,String> magazineMeshes=new IdentityHashMap<>();
        final IdentityHashMap<Object,MeshStamp> activeMeshes=new IdentityHashMap<>(),residentMeshes=new IdentityHashMap<>(),legacyMeshes=new IdentityHashMap<>();
        final IdentityHashMap<Object,IdentityHashMap<Object,StreamStamp>> streams=new IdentityHashMap<>();
        final List<StreamStamp> streamProofs=new ArrayList<>();
        final Map<String,Map<String,Range>> handRanges=new LinkedHashMap<>();
        final Map<String,float[]> previousHands=new LinkedHashMap<>();
        final Map<String,Double> maximumHandFrameStep=new LinkedHashMap<>();
        final JsonArray handBoundaries=new JsonArray();
        String previousHandPhase="",lastReloadAction="";long reclusePoseFrame=-1,departedSubmissionFrame=-1,returnedSubmissionFrame=-1;
        long departedMeshFrame=-1,returnedMeshFrame=-1;
        final Set<String> departedFrameMeshes=new HashSet<>(),returnedFrameMeshes=new HashSet<>();
        BedrockGunModel recluseModel;
        float[] magazineBaseline;double magazineDisplacement;JsonObject wholeContract;
        final Map<String,Integer> reticlePrograms=new LinkedHashMap<>(),reticleFrames=new LinkedHashMap<>();
        final Map<String,Range> reticleInputs=new LinkedHashMap<>(),reticleValues=new LinkedHashMap<>();
        int legacyHipFrames,movingHipFrames,turningHipFrames,firingHipFrames;float maximumHipCenterError;
        long reticleCameraFrame=-1;Float previousReticleCameraYaw;
        net.minecraft.world.phys.Vec3 previousReticlePosition;
        final Range reticleCameraAngles=new Range();
        final Map<String,Range> accuracyRanges=new LinkedHashMap<>();
        final JsonArray accuracyWitnesses=new JsonArray();
        final Set<Integer> accuracyShotBranches=new LinkedHashSet<>();
        int airborneAccuracyFrames,groundedRecoveryFrames,serverAirborneSamples;
        float maximumAirborneAdditive;
        final Set<String> completeThermalStages=new LinkedHashSet<>();
        final JsonArray completeThermalWitnesses=new JsonArray();
        boolean completeThermalOverheated;long completeThermalAppliedEpoch=-1,completeThermalModelFrame=-1;
        long accuracyTick=-1;ReticleBloomInput.Snapshot actualAccuracy;
        Float coldAccuracyAngle;boolean equalAccuracyEndpoints,accuracyColdCaptured,accuracyHotCaptured;
        final JsonArray snapshots=new JsonArray(),inputs=new JsonArray(),poses=new JsonArray(),mechanicalInputs=new JsonArray(),renderGates=new JsonArray(),lensWitnesses=new JsonArray();
        final JsonObject pins=new JsonObject();
        Run(int i,long now){index=i;requested=now;spec=GuardianThermalHudFeedbackFixture.CASES.get(i);}
        void fail(String s){if(!failures.contains(s))failures.add(s);}
    }
    public static boolean enabled(){return active&&!done&&current!=null&&current.ready>=0;}
    private static boolean actualFp(){var mc=Minecraft.getInstance();return enabled()&&mc.level!=null&&mc.player!=null
        &&mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==mc.player&&!IrisShadowPass.active();}
    private static Object read(Object receiver,String name){
        for(Class<?> c=receiver.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(receiver);}
            catch(NoSuchFieldException ignored){}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        throw new IllegalStateException("Read-only consumer field unavailable: "+receiver.getClass().getName()+"."+name);
    }
    private static String item(long hash){return "destiny2mod:weapon_"+hash+"_gun";}
    private static JsonObject resource(Minecraft mc,Run r,String suffix){
        String location="destiny2_gunpack:native/weapon_"+r.spec.hash()+suffix;
        var found=mc.getResourceManager().getResource(ResourceLocation.parse(location));if(found.isEmpty())return null;
        try(var stream=found.get().open()){
            byte[] bytes=stream.readAllBytes();r.pins.addProperty(location,HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
            return JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(Exception error){throw new IllegalStateException("Actual candidate resource unreadable: "+location,error);}
    }
    private static void sourcePins(Minecraft mc,Run r){
        if(r.spec.accuracyOnly())return;
        var mechanical=resource(mc,r,"_thermal_parts.json");
        if(r.spec.thermal()){
            if(r.spec.completeThermal()){
                var currentRuntime=resource(mc,r,"_runtime.json");
                if(currentRuntime==null||!currentRuntime.has("current_thermal_complete"))r.sourceGaps.add("no_own_complete_thermal_route_consumer");
            }else if(mechanical==null||mechanical.get("schema").getAsInt()!=2)r.sourceGaps.add("no_weapon_owned_schema2_mechanical_consumer");
            else for(var row:mechanical.getAsJsonArray("deformations"))r.ownedMeshes.addAll(row.getAsJsonObject().getAsJsonObject("meshes").keySet());
        }
        var lens=resource(mc,r,"_lens.json");if(lens!=null)for(var e:lens.getAsJsonArray("layers")){
            var layer=e.getAsJsonObject();if(!layer.has("time_constants"))continue;String material=layer.get("material").getAsString();
            for(var slot:layer.getAsJsonObject("time_constants").entrySet())if(slot.getValue().toString().contains("MC_RENEGADES_HEAT"))
                r.heatSlots.computeIfAbsent(material,k->new LinkedHashSet<>()).add(Integer.parseInt(slot.getKey()));
            if(r.heatSlots.containsKey(material)){
                r.materialBackends.put(material,layer.has("source_opaque")&&layer.get("source_opaque").getAsBoolean()?"opaque_atlas":"deferred_lens");
                if(!layer.has("bones")){r.fail("heat_material_has_no_declared_mesh_owners_"+material);continue;}
                for(var bone:layer.getAsJsonArray("bones"))r.materialBones.computeIfAbsent(material,k->new LinkedHashSet<>()).add(bone.getAsString());
            }
        }
        var runtime=resource(mc,r,"_runtime.json");
        if(!r.spec.thermal()){
            var own=runtime==null?null:runtime.getAsJsonObject("mc_whole_action_composition");r.wholeContract=own;
            if(own==null||!"80C34952".equals(own.get("source_actor").getAsString())||!"80C3E66C".equals(own.get("source_bank").getAsString())
                ||own.get("bank_row").getAsInt()!=57||own.get("route_index").getAsInt()!=44
                ||!own.get("original_primary_layers").toString().contains("80A8A185")||!own.get("original_primary_layers").toString().contains("80A8A18A")
                ||own.get("native_own_suffix_layer").getAsInt()!=6||!"8CE8ED52".equals(own.get("native_magazine_bone").getAsString())
                ||own.get("isolated_Guardian_part_adapter_applied").getAsBoolean())r.fail("wrong_actual_candidate_Recluse_whole_action_contract");
            String location="destiny2_gunpack:animations/weapon_"+r.spec.hash()+".animation.json";
            try(var stream=mc.getResourceManager().getResource(ResourceLocation.parse(location)).orElseThrow().open()){
                String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(stream.readAllBytes()));r.pins.addProperty(location,sha);
                if(runtime==null||!sha.equals(runtime.get("animation_sha256").getAsString()))r.fail("actual_Recluse_whole_animation_runtime_pin_mismatch");
            }catch(Exception error){r.fail("actual_Recluse_animation_pin_unavailable_"+error.getClass().getSimpleName());}
        }
    }
    private static void keys(Minecraft mc,boolean fire){
        mc.options.keyAttack.setDown(fire);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyJump.setDown(false);mc.options.keySprint.setDown(false);mc.options.keyShift.setDown(false);
    }
    public static void begin(Minecraft mc,long now,Path directory,String sha){
        if(active||done)throw new IllegalStateException("Thermal/HUD segment begins once");
        output=directory.resolve("thermal-hud-feedback");candidate=sha;began=now;active=true;oldCamera=mc.options.getCameraType();oldHideGui=mc.options.hideGui;mc.options.hideGui=false;
        selected=NativeGuardianFeedbackBatchClientHarness.selectedCaseIndices("thermal",GuardianThermalHudFeedbackFixture.CASES.stream().map(GuardianThermalHudFeedbackFixture.Spec::id).toList());
        previousFp=FirstPersonRenderGunEvent.posedModelProbe;ourFp=model->{if(previousFp!=null)previousFp.accept(model);posed(model);};FirstPersonRenderGunEvent.posedModelProbe=ourFp;
        NeoForge.EVENT_BUS.register(GuardianThermalHudFeedbackSegment.class);soundRegistered=true;
        next(mc,now);
    }
    private static void event(Run r,String name,long now){var e=new JsonObject();e.addProperty("event",name);e.addProperty("tick",now);r.inputs.add(e);}
    private static void phase(Run r,String name,long now){r.phase=name;r.phaseAt=now;event(r,"phase_"+name,now);}
    private static void next(Minecraft mc,long now){
        keys(mc,false);WeaponChargeInput.cancel();IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);materialWork=null;reticleWork=null;CAPTURED_LENSES.clear();lensFlushEnd();
        if(index>=selected.size()){current=null;done=true;active=false;persist();return;}
        current=new Run(selected.get(index),now);RUNS.add(current);sourcePins(mc,current);mc.setScreen(null);
        var previous=mc.player.getMainHandItem();boolean changed=mc.player.getInventory().selected!=0;mc.player.getInventory().selected=0;
        mc.player.connection.send(new ServerboundSetCarriedItemPacket(0));if(changed)IClientPlayerGunOperator.fromLocalPlayer(mc.player).draw(previous);
        event(current,"real_client_selected0_then_server_prepare",now);mc.player.connection.sendCommand("d2thermalhudfeedback prepare "+current.index);persist();
    }
    private static NativeSourceStateMachine machine(Minecraft mc){return TimelessAPI.getGunDisplay(mc.player.getMainHandItem())
        .map(d->d.getAnimationStateMachine()).filter(NativeSourceStateMachine.class::isInstance).map(NativeSourceStateMachine.class::cast).orElse(null);}
    private static int hudCount(Run r){return r.hud.values().stream().mapToInt(Integer::intValue).sum();}
    private static boolean hammerCameraOwned(Minecraft mc){
        try{var method=SuperClient.class.getDeclaredMethod("roamingCameraOwned",net.minecraft.client.player.AbstractClientPlayer.class);
            method.setAccessible(true);return (Boolean)method.invoke(null,mc.player);
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Read-only Hammer camera lease unavailable",error);}
    }
    /** Observe the real asynchronous stop packet and the camera lease's own release. */
    private static boolean renderBarrier(Minecraft mc,Run r,GuardianThermalHudFeedbackFixture.Snapshot s,long now){
        var roaming=NativeRoamingSuperClient.state(mc.player);boolean lease=NativeBurningMaulHeldSource.cameraOwned(mc.player);
        boolean hammerLease=hammerCameraOwned(mc);boolean released=!lease&&roaming==null&&!SuperClient.active(mc.player)&&!hammerLease
            &&!GuardianActionClient.hideHeld(mc.player)&&!AbilityClient.arcBusy()&&!s.roamingConsumesWeapons()&&s.roamingCast()==0&&s.superActive()==0&&s.arcBusy()==0&&s.abilityCast()==0;
        if(!released){r.cameraRequested=-1;r.barrierPoseBaseline=r.posedFrames;r.barrierHudBaseline=hudCount(r);}
        else if(!mc.options.getCameraType().isFirstPerson()||mc.getCameraEntity()!=mc.player||r.cameraRequested<0){
            // A legitimate late restore may change the camera. Only request FP
            // after the actual producer has released its ownership; never clear it.
            mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.FIRST_PERSON);r.cameraRequested=now;
            r.barrierPoseBaseline=r.posedFrames;r.barrierHudBaseline=hudCount(r);event(r,"request_FP_after_actual_camera_lease_release",now);
        }
        if(r.renderGates.size()<64){var row=new JsonObject();row.addProperty("tick",now);row.addProperty("camera",mc.options.getCameraType().name());
            row.addProperty("local_camera",mc.getCameraEntity()==mc.player);row.addProperty("maul_camera_lease",lease);
            row.addProperty("hammer_camera_lease",hammerLease);row.addProperty("client_super_active",SuperClient.active(mc.player));
            row.addProperty("client_roaming_cast",roaming==null?0:roaming.castId());row.addProperty("client_roaming_remaining",roaming==null?0:roaming.remaining());
            row.addProperty("client_action",GuardianActionClient.actionKind(mc.player));row.addProperty("client_action_instance",GuardianActionClient.actionInstance(mc.player));
            row.addProperty("client_hide_held",GuardianActionClient.hideHeld(mc.player));row.addProperty("arc_busy",AbilityClient.arcBusy());
            row.addProperty("server_roaming_cast",s.roamingCast());row.addProperty("server_consumes_weapons",s.roamingConsumesWeapons());row.addProperty("server_super_active",s.superActive());
            row.addProperty("server_arc_busy",s.arcBusy());row.addProperty("server_ability_cast",s.abilityCast());
            row.addProperty("actual_FP_posed_frames",r.posedFrames-r.barrierPoseBaseline);row.addProperty("actual_HUD_blits",hudCount(r)-r.barrierHudBaseline);
            row.addProperty("all_ownership_released",released);r.renderGates.add(row);}
        if(released&&r.cameraRequested>=0&&now-r.cameraRequested>=2&&r.posedFrames-r.barrierPoseBaseline>=2&&hudCount(r)-r.barrierHudBaseline>=2){
            r.renderReady=now;phase(r,"cold",now);event(r,"actual_FP_pose_and_HUD_render_barrier_ready",now);return true;}
        if(now-r.ready>=60){r.fail("actual_super_camera_FP_consumer_barrier_timeout");finish(mc,now);}return false;
    }
    private static ReloadSession observeReload(Run r,GuardianThermalHudFeedbackFixture.Snapshot s,String action){
        var plan=s.reload();var prior=r.reloadSessions.get(action);
        if(plan.plan()&&plan.weapon().equals(s.instance())){
            if(plan.start()>plan.feed()||plan.feed()>plan.ready()||plan.ready()>plan.end()||plan.until()<=0){r.fail("invalid_actual_native_magazine_session_clock");return prior;}
            if(prior==null){prior=new ReloadSession(action,s);r.reloadSessions.put(action,prior);event(r,"actual_native_magazine_session_started_"+action,s.tick());}
            else if(prior.start!=plan.start())r.fail("unexpected_second_actual_magazine_session_"+action);
            prior.fed|=plan.fed();prior.loaded=Math.max(prior.loaded,plan.loaded());prior.lastObserved=s.tick();
        }
        if(prior!=null&&s.tick()>=prior.ready&&plan.until()==0){prior.unlocked=true;
            // GunItem intentionally retains d2_reload_weapon as an inert marker;
            // live ownership is the plan plus UNTIL, both cleared by production.
            prior.cleared=!plan.plan();}
        return prior;
    }
    private static boolean reloadCompleted(Run r,GuardianThermalHudFeedbackFixture.Snapshot s,String action,String actualAction){
        var session=observeReload(r,s,action);return session!=null&&session.fed&&session.loaded>0&&session.unlocked&&session.cleared
            &&s.ammo()>1&&!action.equals(actualAction)&&r.runnerProgress.containsKey(session.key())&&r.runnerProgress.get(session.key()).extent()>.5;
    }
    private static boolean renderedHandsObserved(Run r,String phase){
        var hands=r.handRanges.get(phase);if(hands==null)return false;
        for(String bone:RECLUSE_HANDS){var range=hands.get(bone);if(range==null||range.samples<2)return false;}
        return true;
    }
    public static boolean tick(Minecraft mc,long now){
        if(done)return true;if(!active||now==lastTick)return false;lastTick=now;var r=current;
        drainSoundStarts();
        if(now-began>WATCHDOG_TICKS){r.fail("combined_thermal_hud_watchdog");r.ended=now;
            for(String failure:r.failures)FAILURES.add(r.spec.id()+":"+failure);keys(mc,false);done=true;active=false;persist();return true;}
        var s=GuardianThermalHudFeedbackFixture.snapshot();
        if(s!=null&&s.index()==r.index&&s.id().equals(r.spec.id())){
            if(r.ready<0&&s.selected()==0&&mc.player.getInventory().selected==0&&s.item().equals(item(r.spec.hash()))
                &&BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(s.item())
                &&ShotContext.weaponId(mc.player.getMainHandItem()).equals(s.instance())){r.ready=now;r.phaseAt=now;event(r,"exact_equipment_and_UUID_ready",now);}
            if(r.ready>=0){r.shots=s.accepted().size();r.peakHeat=Math.max(r.peakHeat,s.heat());
                String stage=new HeatWeaponState(s.heat(),s.heatMode(),0,0,s.heatPhaseTicks()).animationStage();if(stage!=null)r.serverStages.add(stage);
                if(s.tick()!=r.lastSample&&s.tick()%4==0&&r.snapshots.size()<100){r.lastSample=s.tick();r.snapshots.add(GSON.toJsonTree(s));}}
        }
        if(r.ready<0){if(now-r.requested>40){r.fail("exact_equipment_barrier_timeout");finish(mc,now);}return done;}
        if(s==null||s.index()!=r.index){r.fail("actual_server_fixture_disappeared");finish(mc,now);return done;}
        keys(mc,false);mc.setScreen(null);var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        boolean scopeInput=zealous(r)&&(r.phase.equals("hot_scope")||r.phase.equals("cold")&&now-r.phaseAt>=12&&now-r.phaseAt<25);
        // Keep the real ADS input held across its window; pulsing false/true
        // each tick would repeatedly restart the production aim transition.
        op.aim(scopeInput);
        if(r.phase.equals("await_render_release")){renderBarrier(mc,r,s,now);return done;}
        if(r.spec.accuracyOnly()){
            coldReticleInputs(mc,r,now);
            if(r.phase.equals("cold")&&now-r.phaseAt>=25&&r.reticleFrames.getOrDefault("cold",0)>=2){
                var data=TimelessAPI.getCommonGunIndex(ResourceLocation.parse("destiny2_gunpack:weapon_"+r.spec.hash())).orElseThrow().getGunData();
                var source=data.getSourceAccuracy();
                if(source==null)r.fail("owned_accuracy_profile_missing");
                else {var stack=mc.player.getMainHandItem();r.equalAccuracyEndpoints=
                    source.initial_error_angle.evaluate(stack,source.inputs())==source.final_error_angle.evaluate(stack,source.inputs());}
                phase(r,"heating",now);
            }
            if(r.phase.equals("heating")){
                long elapsed=now-r.phaseAt;
                mc.options.keyLeft.setDown(elapsed%12<6);mc.options.keyRight.setDown(elapsed%12>=6);
                mc.player.turn(elapsed%12<6?.8:-.8,0);
                boolean branchCovered=r.spec.hash()!=2819552809L||r.accuracyShotBranches.contains(1);
                boolean airCovered=!r.spec.airborneAccuracy()||r.actualAccuracy!=null
                    &&r.actualAccuracy.airborneDischarges()>0&&r.airborneAccuracyFrames>=3&&r.serverAirborneSamples>0;
                if(r.spec.airborneAccuracy()&&!s.onGround())r.serverAirborneSamples++;
                if(r.shots>=6&&branchCovered&&airCovered||elapsed>=45){keys(mc,false);phase(r,"closed",now);}
                else {keys(mc,true);mc.options.keyLeft.setDown(elapsed%12<6);mc.options.keyRight.setDown(elapsed%12>=6);
                    mc.options.keyShift.setDown(r.spec.airborneAccuracy()?elapsed>=10&&elapsed<16:elapsed>=12);
                    if(r.spec.airborneAccuracy())mc.options.keyJump.setDown(elapsed>=16&&elapsed<24);
                    op.shoot();}
            }
            if(r.phase.equals("closed")&&now-r.phaseAt>=60&&r.reticleFrames.getOrDefault("closed",0)>=3){finish(mc,now);return done;}
        }else if(r.spec.thermal()){
            coldReticleInputs(mc,r,now);
            if(zealous(r)&&r.phase.equals("cold")&&now-r.phaseAt>=12&&now-r.phaseAt<25){
                op.aim(true);if(!r.coldAdsRequested){r.coldAdsRequested=true;event(r,"real_cold_ADS_input_after_twelve_hip_movement_ticks",now);}}
            if(r.phase.equals("cold")&&now-r.phaseAt>=25
                &&(r.movingHipFrames>=2&&r.turningHipFrames>=2||now-r.phaseAt>=60))phase(r,"heating",now);
            if(r.phase.equals("heating")){
                op.aim(false);
                if(r.spec.forcedOverheat()){
                    if(s.heatMode()==HeatWeaponState.OVERHEAT_ENTER||s.heatMode()==HeatWeaponState.OVERHEATED){
                        keys(mc,false);r.ventSeen=true;phase(r,"vent",now);event(r,"actual_discharge_caused_forced_overheat_no_reload_input",now);
                    }else {keys(mc,true);op.shoot();}
                }else if(s.heat()>=.65f&&r.shots>=2){keys(mc,false);
                    if(zealous(r)){phase(r,"hot_scope",now);event(r,"real_hot_ADS_window_after_authoritative_hip_heat",now);}
                    else beginVent(op,r,now);}
                else{keys(mc,true);op.shoot();}
            }
            if(r.phase.equals("hot_scope")){
                op.aim(true);r.hotAdsRequested=true;
                if(hotScopeReady(r)&&HeatWeapons.state(mc.player.getMainHandItem()).heat()>=.5f){
                    if(r.hotScopeReady<0){r.hotScopeReady=now;event(r,"actual_hot_ADS_eligible_lens_submitted_twice",now);}
                    // Leave one real frame for this case's existing screenshot.
                    if(r.captured&&now>r.hotScopeReady)beginVent(op,r,now);
                }
                if(r.phase.equals("hot_scope")&&now-r.phaseAt>=30){
                    if(r.hotScopeReady<0)r.fail("bounded_real_hot_ADS_lens_consumer_timeout");
                    if(!r.captured)r.fail("required_hot_ADS_frame_not_captured_with_real_heat");beginVent(op,r,now);}
            }
            if(r.phase.equals("vent")){
                r.ventSeen|=s.heatMode()!=HeatWeaponState.READY;
                if(r.ventSeen&&s.heatMode()==HeatWeaponState.READY&&s.heat()<=.05f){r.closed=now;phase(r,"closed",now);}
            }
            if(r.phase.equals("closed")&&now-r.closed>=20){finish(mc,now);return done;}
        }else{
            coldReticleInputs(mc,r,now);
            var m=machine(mc);String action=m==null?"missing":m.currentSourceAction();
            if(r.phase.equals("cold")&&now-r.phaseAt>=25){op.reload();event(r,"real_tactical_reload_input_with_one_round",now);phase(r,"tactical_reload",now);}
            if(r.phase.equals("tactical_reload")&&reloadCompleted(r,s,"reload_full",action))phase(r,"tactical_settle",now);
            // R9 advanced six game ticks across a single rendered hand frame.
            // Wait for the actual consumers before issuing the next real input;
            // the bounded timeout still leaves the existing missing-hand failure.
            if(r.phase.equals("tactical_settle")&&now-r.phaseAt>=6
                &&(renderedHandsObserved(r,"tactical_settle")||now-r.phaseAt>=40))phase(r,"empty_fire",now);
            if(r.phase.equals("empty_fire")){
                if(s.ammo()==0&&r.shots>0){keys(mc,false);event(r,"wait_real_production_auto_reload_after_actual_magazine_expenditure",now);phase(r,"empty_reload",now);}
                else{keys(mc,true);op.shoot();}
            }
            if(r.phase.equals("empty_reload")){
                if(s.reload().automaticAt()>0&&s.reload().automaticWeapon().equals(s.instance()))r.automaticPendingSeen=true;
                if(reloadCompleted(r,s,"reload_empty",action)){r.closed=now;phase(r,"closed",now);}}
            if(r.phase.equals("closed")&&now-r.closed>=20
                &&(renderedHandsObserved(r,"closed")||now-r.closed>=40)){finish(mc,now);return done;}
        }
        if(now-r.ready>=r.spec.ticks()){r.fail("bounded_real_input_phase_timeout_"+r.phase);finish(mc,now);}return done;
    }
    /** Reuse the existing cold window: actual movement keys and the same turn
     * entry used by mouse input. No extra case, world or client launch. */
    private static void coldReticleInputs(Minecraft mc,Run r,long now){
        if(!r.phase.equals("cold"))return;long elapsed=now-r.phaseAt;
        if(elapsed<6){mc.options.keyLeft.setDown(true);mc.player.turn(1.5,0);}
        else if(elapsed<12){mc.options.keyRight.setDown(true);mc.player.turn(-1.5,0);}
        else if(!zealous(r)&&r.movingHipFrames<2){mc.options.keyLeft.setDown(true);mc.player.turn(.5,0);}
    }
    private static String observedPhase(){
        var r=current;if(!r.spec.thermal())return r.phase;
        String stage=HeatWeapons.state(Minecraft.getInstance().player.getMainHandItem()).animationStage();if(stage!=null){r.clientStages.add(stage);return stage;}
        return r.phase.equals("heating")||r.phase.equals("hot_scope")?"hot":r.phase.equals("closed")?"closed":"cold";
    }
    private static boolean zealous(Run r){return r.spec.hash()==1863583117L;}
    private static void beginVent(IClientPlayerGunOperator op,Run r,long now){
        op.aim(false);op.reload();event(r,"real_reload_requests_heat_vent",now);phase(r,"vent",now);
    }
    /** Only geometry/atlas callbacks run while the production FP surface scope is open. */
    private static String scopeView(){return GunSurfaceProfiles.aiming()?"ads":"hip";}
    private static String viewStage(){return observedPhase()+"/"+scopeView();}
    /** Actual RenderHandEvent input, before its handler restores the surface scope. */
    public static void renderInput(float partial,net.minecraft.world.item.ItemStack stack){
        if(!actualFp())return;HEALTH.add("actual_RenderHandEvent_partial_HEAD");
        if(!Float.isFinite(partial)){current.fail("actual_render_partial_nonfinite");return;}
        current.renderInputFrame=ClientEvent.frameSeq();current.renderInputPartial=partial;
        current.renderInputItem=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        current.renderInputInstance=ShotContext.weaponId(stack);
    }
    private static boolean hotScopeFrameWitness(Run r,long frame){
        return !r.adsOnlyMaterials.isEmpty()&&r.adsOnlyMaterials.stream().allMatch(material->
            r.actualHotAdsLensFrames.getOrDefault(material,-1L)==frame);
    }
    private static boolean hotScopeReady(Run r){
        return !r.adsOnlyMaterials.isEmpty()&&r.adsOnlyMaterials.stream().allMatch(material->
            r.materialViewSubmissions.getOrDefault(material+"/hot/ads",0)>=2
                &&r.viewConstants.containsKey(material+"/hot/ads")
                &&!r.passedMaterialBones.getOrDefault(material+"/hot/ads",Set.of()).isEmpty());
    }
    /** Read the already loaded and posed model, at most once per client tick.
     * The subsequent vertices callback is after the production visibility gate. */
    private static void visibility(BedrockGunModel model,Run r){
        long frame=ClientEvent.frameSeq();
        if(r.renderInputFrame!=frame){r.fail("actual_model_render_partial_same_frame_missing");return;}
        float aim=IClientPlayerGunOperator.fromLocalPlayer(Minecraft.getInstance().player).getClientAimingProgress(r.renderInputPartial);
        if(!Float.isFinite(aim)){r.fail("actual_model_IClient_aim_nonfinite");return;}
        r.modelInputFrame=frame;r.modelInputAim=aim;boolean ads=aim>=.5f;
        String stage=observedPhase()+"/"+(ads?"ads":"hip");r.viewFrames.merge(stage,1,Integer::sum);
        for(var entry:r.materialBones.entrySet())for(String bone:entry.getValue()){
            var node=model.getNode(bone);if(node==null){r.fail("actual_heat_material_mesh_missing_"+bone);continue;}
            Integer flags=null;boolean mesh=false;
            for(var cube:node.cubes)if(cube instanceof com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockPolyMesh){
                Object value=read(cube,"sourcePartFlags");if(!(value instanceof Integer)){r.fail("actual_heat_mesh_source_visibility_unknown_"+bone);continue;}
                int found=(Integer)value;if(flags!=null&&flags!=found)r.fail("actual_heat_mesh_source_flags_conflict_"+bone);flags=found;mesh=true;
            }
            if(!mesh||flags==null){r.fail("actual_heat_material_has_no_loaded_source_mesh_"+bone);continue;}
            var previous=r.loadedPartFlags.putIfAbsent(bone,flags);if(previous!=null&&!previous.equals(flags))r.fail("actual_source_visibility_flags_changed_"+bone);
            boolean shown=true;Object ancestor=node;int depth=0;
            while(ancestor!=null&&depth++<128){shown&=((com.atlanticpho.destiny2mod.client.bedrock.BedrockPart)ancestor).visible;ancestor=read(ancestor,"parent");}
            if(ancestor!=null){r.fail("actual_heat_mesh_parent_cycle_"+bone);continue;}
            boolean allowed=NativePartVisibility.visible(flags,true,ads);String key=entry.getKey()+"/"+stage;
            if((flags&1)==0&&(flags&4)!=0)r.adsOnlyMaterials.add(entry.getKey());
            if(shown&&allowed)r.eligibleMaterialBones.computeIfAbsent(key,k->new LinkedHashSet<>()).add(bone);
            if(r.visibilityWitnesses.size()<160&&r.viewFrames.get(stage)==1){var row=new JsonObject();row.addProperty("material",entry.getKey());row.addProperty("bone",bone);
                row.addProperty("view_stage",stage);row.addProperty("source_part_flags",flags);row.addProperty("actual_model_ancestors_visible",shown);
                row.addProperty("native_part_visibility_eligible",allowed);row.addProperty("actual_render_frame",frame);
                row.addProperty("actual_RenderHandEvent_partial",r.renderInputPartial);row.addProperty("actual_IClient_aim_progress",aim);
                row.addProperty("view_input_source","same-frame RenderHandEvent partial / real IClient aimingProgress >= 0.5");r.visibilityWitnesses.add(row);}
        }
    }
    /** RETURN of the real vertices call reached from BedrockPolyMesh.compile. */
    public static void geometry(String bone,float[] original,float[] result){
        HEALTH.add("thermal_vertices_RETURN");if(!actualFp()||!current.spec.thermal())return;
        for(var material:current.materialBones.entrySet())if(material.getValue().contains(bone))
            current.passedMaterialBones.computeIfAbsent(material.getKey()+"/"+viewStage(),k->new LinkedHashSet<>()).add(bone);
        if(!current.ownedMeshes.contains(bone))return;
        var r=current;String phase=observedPhase();var g=r.geometry.computeIfAbsent(bone,k->new Geometry());long tick=Minecraft.getInstance().level.getGameTime();
        if(Objects.equals(g.ticks.get(phase),tick))return;g.ticks.put(phase,tick);r.geometryCalls++;
        // A source gate of zero legitimately returns the immutable original
        // array. Require movement during vent, not an allocation while cold.
        if(phase.equals("cold")&&g.cold==null)g.cold=result.clone();
        if(g.cold!=null){if(g.cold.length!=result.length){r.fail("mechanical_mesh_shape_changed");return;}double max=0;
            for(int i=0;i<result.length;i+=8)for(int k=0;k<3;k++){if(!Float.isFinite(result[i+k])){r.fail("nonfinite_actual_mechanical_vertex");return;}max=Math.max(max,Math.abs(result[i+k]-g.cold[i+k]));}
            g.displacement.merge(phase,max,Math::max);g.samples.merge(phase,1,Integer::sum);}
        if(r.mechanicalInputs.size()<48&&r.mechanicalInputCounts.getOrDefault(phase,0)<6&&r.geometryCalls%3==0){
            try{var scopeField=NativeThermalWeaponParts.class.getDeclaredField("current");scopeField.setAccessible(true);Object scope=scopeField.get(null);
                var row=new JsonObject();row.addProperty("tick",tick);row.addProperty("phase",phase);row.addProperty("bone",bone);row.add("actual_scope_inputs",GSON.toJsonTree(read(scope,"inputs")));r.mechanicalInputs.add(row);r.mechanicalInputCounts.merge(phase,1,Integer::sum);
            }catch(Exception e){r.fail("mechanical_observer_unavailable_"+e.getClass().getSimpleName());}}
    }
    public static void materialBegin(ItemStack stack,NativeLensRenderer.Layer layer){
        HEALTH.add("opaque_atlas_update");materialWork=actualFp()&&NativeWeaponInstance.same(stack,Minecraft.getInstance().player.getMainHandItem())?new MaterialWork(stack,layer):null;
    }
    /** Called only by the actual SourceOpaquePbrAtlas.constants operation. */
    public static void materialConstants(NativeLensRenderer.Layer layer,float[][] fields){
        HEALTH.add("opaque_atlas_constants_RETURN");if(materialWork==null||materialWork.layer!=layer||!actualFp())return;materialWork.constants=true;
        var r=current;String phase=observedPhase();var slots=r.heatSlots.get(layer.material);if(slots==null)return;
        if(phase.equals("hot")&&HeatWeapons.state(Minecraft.getInstance().player.getMainHandItem()).heat()<.5f)return;
        var values=r.constants.computeIfAbsent(layer.material+"/"+phase,k->new LinkedHashMap<>());
        for(int slot:slots){if(slot<0||slot>=fields.length){r.fail("actual_heat_constant_slot_out_of_range");continue;}
            boolean finite=true;for(float value:fields[slot])finite&=Float.isFinite(value);
            if(!finite){r.fail("nonfinite_actual_heat_shader_constant");continue;}values.putIfAbsent(Integer.toString(slot),fields[slot].clone());
            r.viewConstants.computeIfAbsent(layer.material+"/"+viewStage(),k->new LinkedHashMap<>()).putIfAbsent(Integer.toString(slot),fields[slot].clone());}
    }
    public static void materialEnd(boolean success){
        var work=materialWork;materialWork=null;if(work==null||!actualFp()||!success||!work.constants)return;
        // Duplicate early-return updates have no constants call and cannot
        // count as actual glDrawElements submissions.
        current.materialSubmissions++;current.materialStages.merge(work.layer.material+"/"+observedPhase(),1,Integer::sum);
        current.materialViewSubmissions.merge(work.layer.material+"/"+viewStage(),1,Integer::sum);
    }
    @SuppressWarnings("unchecked") private static List<Object> lensQueue(){
        try{var field=NativeLensRenderer.class.getDeclaredField("QUEUE");field.setAccessible(true);return (List<Object>)field.get(null);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Actual lens draw queue unavailable",error);}
    }
    /** HEAD/RETURN of capture bracket only nodes queued by the actual held FP capture. */
    public static void lensCaptureBegin(){
        lensCaptureStart=-1;if(!actualFp()||!GunHandRenderContext.active())return;
        long frame=ClientEvent.frameSeq();if(lensFrame!=frame){CAPTURED_LENSES.clear();lensFrame=frame;}
        lensCaptureStart=lensQueue().size();
    }
    public static void lensCaptureEnd(){
        int first=lensCaptureStart;lensCaptureStart=-1;if(first<0||!actualFp())return;HEALTH.add("lens_actual_capture_queued");
        var queue=lensQueue();if(queue.size()>512){current.fail("bounded_actual_lens_queue_exceeded");return;}
        for(int i=first;i<queue.size();i++){
            Object draw=queue.get(i);var layer=(NativeLensRenderer.Layer)read(draw,"layer");
            if(!current.heatSlots.containsKey(layer.material)||layer.source_opaque||(Boolean)read(draw,"world"))continue;
            if(((Number)read(draw,"frame")).longValue()!=ClientEvent.frameSeq()){current.fail("actual_queued_lens_frame_mismatch");continue;}
            CAPTURED_LENSES.add(draw);current.lensQueued.merge(layer.material+"/"+observedPhase(),1,Integer::sum);
        }
    }
    private static void clearLensDraw(){pendingLensDraw=null;pendingLensLayer=null;pendingLensFrame=-1;}
    /** Do not infer a draw from queue order: a source suppression or missing shader can skip nodes. */
    public static void lensFlushBegin(){
        clearLensDraw();lensFlushing=actualFp();
    }
    /** Wrapper returns the original GETFIELD result once, then identifies that real loop node. */
    public static void lensLayerRead(Object draw,NativeLensRenderer.Layer layer){
        clearLensDraw();if(!lensFlushing||!actualFp())return;
        pendingLensDraw=draw;pendingLensLayer=layer;pendingLensFrame=ClientEvent.frameSeq();
    }
    /** Only invoked AFTER the actual BufferUploader.drawWithShader returns. */
    public static void lensDrawSubmitted(){
        Object draw=pendingLensDraw;var layer=pendingLensLayer;long readFrame=pendingLensFrame;clearLensDraw();
        if(!actualFp()||!lensFlushing)return;HEALTH.add("lens_actual_drawWithShader_RETURN");
        if(draw==null||layer==null){if(!current.heatSlots.isEmpty())current.fail("actual_lens_draw_without_GETFIELD_node");return;}
        if(!CAPTURED_LENSES.contains(draw)||!current.heatSlots.containsKey(layer.material))return;
        if(readFrame!=ClientEvent.frameSeq()){current.fail("actual_lens_GETFIELD_node_frame_mismatch");return;}
        var shader=RenderSystem.getShader();var mode=shader==null?null:shader.getUniform("ProgramMode");
        if(mode==null||mode.getFloatBuffer()==null){current.fail("actual_lens_program_uniform_missing");return;}
        // The real loop's current source-pattern node must match its submitted program.
        if(!"d2_lens_gear_pattern_v1".equals(layer.program)||mode.getFloatBuffer().get(0)!=7f+layer.gear_variant){
            current.fail("actual_lens_GETFIELD_node_to_submitted_program_mismatch");return;}
        if((Boolean)read(draw,"world")||((Number)read(draw,"frame")).longValue()!=ClientEvent.frameSeq()){
            current.fail("actual_lens_owner_frame_changed_before_submission");return;}
        float drawAim=((Number)read(draw,"aim")).floatValue();
        // NativeLensRenderer stores its clamped aim lookup coordinate as
        // progress*1000 in Draw.aim. Its FP surface scope has already closed.
        if(!Float.isFinite(drawAim)||drawAim<0||drawAim>1000){current.fail("actual_lens_captured_aim_invalid");return;}
        String drawView=drawAim>=500f?"ads":"hip";
        var slots=current.heatSlots.get(layer.material);String phase=observedPhase();String drawStage=phase+"/"+drawView;
        var values=new LinkedHashMap<String,float[]>();boolean valid=true;
        for(int slot:slots){var uniform=shader.getUniform("Cb"+slot);var buffer=uniform==null?null:uniform.getFloatBuffer();
            if(buffer==null||uniform.getCount()!=4||buffer.capacity()<4){current.fail("actual_lens_heat_uniform_missing_"+layer.material+"_"+slot);valid=false;continue;}
            float[] v={buffer.get(0),buffer.get(1),buffer.get(2),buffer.get(3)};
            for(float value:v)if(!Float.isFinite(value)){current.fail("nonfinite_actual_lens_heat_uniform");valid=false;}
            values.put(Integer.toString(slot),v);
        }
        if(!valid)return;current.lensSubmissions++;String key=layer.material+"/"+phase;current.lensStages.merge(key,1,Integer::sum);
        current.materialViewSubmissions.merge(layer.material+"/"+drawStage,1,Integer::sum);
        if(!phase.equals("hot")||HeatWeapons.state(Minecraft.getInstance().player.getMainHandItem()).heat()>=.5f){
            current.constants.putIfAbsent(key,values);current.viewConstants.putIfAbsent(layer.material+"/"+drawStage,values);
            if(phase.equals("hot")&&drawView.equals("ads"))current.actualHotAdsLensFrames.put(layer.material,readFrame);}
        if(current.lensWitnesses.size()<72&&current.lensStages.get(key)<=2){var row=new JsonObject();row.addProperty("material",layer.material);
            row.addProperty("backend","NativeLensRenderer.finishLenses/BufferUploader.drawWithShader_RETURN");row.addProperty("phase",phase);
            row.addProperty("frame",ClientEvent.frameSeq());row.addProperty("queued_node_identity",System.identityHashCode(draw));
            row.addProperty("weapon_instance",ShotContext.weaponId(Minecraft.getInstance().player.getMainHandItem()));row.addProperty("source_program",layer.program);
            row.addProperty("variant",layer.gear_variant);row.addProperty("actual_shader_ProgramMode",mode.getFloatBuffer().get(0));
            row.addProperty("actual_queued_seconds",((Number)read(draw,"seconds")).doubleValue());row.addProperty("actual_queued_gain",((Number)read(draw,"gain")).floatValue());
            row.addProperty("actual_queued_aim_lookup_0_to_1000",drawAim);row.addProperty("actual_queued_aim_progress",drawAim/1000f);row.addProperty("actual_source_view",drawView);
            row.add("actual_submitted_CPU_uniforms",GSON.toJsonTree(values));current.lensWitnesses.add(row);}
    }
    public static void lensFlushEnd(){clearLensDraw();lensFlushing=false;}
    public static void reticleBegin(net.minecraft.client.gui.GuiGraphics graphics,
            com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ReticleProgram program,float bloom,float fov){
        reticleWork=null;if(!actualFp())return;
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        if(IClientPlayerGunOperator.fromLocalPlayer(Minecraft.getInstance().player).getClientAimingProgress(partial)>.9f)return;
        reticleWork=new ReticleWork(graphics,program,bloom,fov);
    }
    public static void reticleEvaluated(float[] values){if(reticleWork!=null)reticleWork.values=values;}
    public static void reticleSubmitted(){if(reticleWork!=null)reticleWork.submissions++;}
    private static void hipCenter(Run r,float dx,float dy){
        if(!Float.isFinite(dx)||!Float.isFinite(dy)){r.fail("nonfinite_actual_hip_reticle_center");return;}
        r.maximumHipCenterError=Math.max(r.maximumHipCenterError,Math.max(Math.abs(dx),Math.abs(dy)));
        var player=Minecraft.getInstance().player;
        long frame=ClientEvent.frameSeq();if(frame==r.reticleCameraFrame)return;r.reticleCameraFrame=frame;
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();float yaw=camera.getYRot();
        r.reticleCameraAngles.add(new float[]{yaw,camera.getXRot()});
        var position=player.position();
        if(player.getDeltaMovement().horizontalDistanceSqr()>1e-5
            ||r.previousReticlePosition!=null&&position.subtract(r.previousReticlePosition).horizontalDistanceSqr()>1e-6)r.movingHipFrames++;
        r.previousReticlePosition=position;
        // Entity.turn advances yRotO together with yRot. Their difference is
        // therefore not a mouse-turn witness. Observe consecutive real views.
        if(r.previousReticleCameraYaw!=null&&Math.abs(net.minecraft.util.Mth.wrapDegrees(yaw-r.previousReticleCameraYaw))>.001f)r.turningHipFrames++;
        r.previousReticleCameraYaw=yaw;
    }
    public static void reticleEnd(){
        var work=reticleWork;reticleWork=null;
        if(work==null||!actualFp()||work.run!=current||work.frame!=ClientEvent.frameSeq()||work.submissions<1||work.values==null)return;
        HEALTH.add("source_hip_reticle_actual_primitive_draw_RETURN");var r=current;
        hipCenter(r,work.dx,work.dy);r.reticlePrograms.merge(String.valueOf(work.source),1,Integer::sum);
        if(r.shots>0&&(work.phase.equals("heating")||work.phase.equals("empty_fire")))r.firingHipFrames++;
        r.reticleFrames.merge(work.phase,1,Integer::sum);
        r.reticleInputs.computeIfAbsent(work.phase,k->new Range()).add(new float[]{work.bloom,work.fov});
        r.reticleValues.computeIfAbsent(work.source+"/"+work.phase,k->new Range()).add(work.values);
        var state=ReticleBloomInput.snapshot();r.actualAccuracy=state;
        if(state.owned()&&state.inventory()==r.spec.hash()){
            if(r.spec.airborneAccuracy()){
                if(!state.airborneInputBound()||!state.airborneAdapter().equals("mc_local_player_on_ground"))r.fail("owned_airborne_accuracy_binding_missing");
                if(state.airborne()!=!Minecraft.getInstance().player.onGround())r.fail("airborne_input_does_not_match_actual_local_support");
                if(state.airborne()){
                    r.airborneAccuracyFrames++;r.maximumAirborneAdditive=Math.max(r.maximumAirborneAdditive,state.airborneErrorRadians());
                    if(!(state.airborneErrorRadians()>0))r.fail("selected_owned_airborne_source_additive_not_consumed");
                }else if(work.phase.equals("closed")){
                    r.groundedRecoveryFrames++;
                    if(state.airborneErrorRadians()!=0)r.fail("source_airborne_additive_retained_after_actual_landing");
                }
            }
            if(work.phase.equals("heating")&&state.acceptedShots()>0)r.accuracyShotBranches.add(state.branch());
            r.accuracyRanges.computeIfAbsent(work.phase,k->new Range()).add(new float[]{state.fraction(),state.errorAngleRadians(),work.bloom});
            if(work.phase.equals("cold")&&state.acceptedShots()==0&&r.coldAccuracyAngle==null)r.coldAccuracyAngle=state.errorAngleRadians();
            long tick=Minecraft.getInstance().level.getGameTime();
            if(tick!=r.accuracyTick&&r.accuracyWitnesses.size()<180){r.accuracyTick=tick;var row=new JsonObject();
                row.addProperty("tick",tick);row.addProperty("frame",work.frame);row.addProperty("phase",work.phase);
                row.add("actual_native_accuracy_state",GSON.toJsonTree(state));row.addProperty("actual_submitted_CUI_bloom",work.bloom);
                row.addProperty("actual_submitted_CUI_FOV",work.fov);row.addProperty("authoritative_shots",r.shots);r.accuracyWitnesses.add(row);}
        }else if(r.spec.accuracyOnly())r.fail("actual_CUI_did_not_consume_matching_owned_accuracy_profile");
    }
    public static void legacyHipReticle(net.minecraft.client.gui.GuiGraphics graphics,ResourceLocation texture){
        if(!actualFp())return;var r=current;r.legacyHipFrames++;
        var center=graphics.pose().last().pose().transformPosition(new org.joml.Vector3f(graphics.guiWidth()/2f,graphics.guiHeight()/2f,0));
        hipCenter(r,center.x-graphics.guiWidth()/2f,center.y-graphics.guiHeight()/2f);
        HEALTH.add("legacy_hip_sprite_actual_blit_RETURN");
    }
    /** Injected after the real blit in GunHud's source-icon drawing branch. */
    public static void hud(Object icon,boolean selected){
        HEALTH.add("GunHud_native_icon_after_blit");if(!actualFp())return;String texture=read(icon,"texture").toString();
        String wanted="destiny2mod:textures/gui/combat/native_weapon/"+ICONS.get(current.spec.hash())+".png";
        String key=(selected?"active:":"inactive:")+texture;current.hud.merge(key,1,Integer::sum);
        if(!current.pins.has(texture)){
            try{var resource=Minecraft.getInstance().getResourceManager().getResource(ResourceLocation.parse(texture));
                if(resource.isEmpty())current.fail("actual_native_HUD_texture_missing_"+texture);
                else try(var stream=resource.get().open()){current.pins.addProperty(texture,HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(stream.readAllBytes())));}
            }catch(Exception error){current.fail("actual_native_HUD_texture_pin_failed_"+error.getClass().getSimpleName());}
        }
        if(selected&&!current.spec.accuracyOnly()&&!texture.equals(wanted))current.fail("wrong_actual_native_active_HUD_icon_"+texture);
        if(((Number)read(icon,"width")).intValue()!=137)current.fail("wrong_actual_source_HUD_icon_width");
    }
    private static ReloadDraw reloadDraw(Run r,String action){return r.reloadDraws.computeIfAbsent(action,k->new ReloadDraw());}
    private static boolean reloadAction(String action){return "reload_full".equals(action)||"reload_empty".equals(action);}
    private static float[] partChannels(BedrockPart p){var q=p.additionalQuaternion;return new float[]{p.x,p.y,p.z,p.offsetX,p.offsetY,p.offsetZ,p.xRot,p.yRot,p.zRot,q.x,q.y,q.z,q.w};}
    private static double distance(float[] a,float[] b){double sum=0;for(int i=0;i<3;i++){double d=a[i]-b[i];sum+=d*d;}return Math.sqrt(sum);}
    private static float[] magazineAnchor(BedrockPart mag){return new float[]{mag.x/16f+mag.offsetX,mag.y/16f+mag.offsetY,mag.z/16f+mag.offsetZ};}
    /** Only already-posed channels are read. These witnesses do not re-sample a
     * pose or turn a finite hand trajectory into a visual/contact approval. */
    private static void reclusePose(BedrockGunModel model,Run r,String action,long now){
        long frame=ClientEvent.frameSeq();if(r.reclusePoseFrame==frame)return;r.reclusePoseFrame=frame;r.recluseModel=model;
        r.activeMeshes.clear();r.streams.clear();r.streamProofs.clear();r.residentMeshes.clear();r.legacyMeshes.clear();
        for(String bone:RECLUSE_MAG_MESHES){var node=model.getNode(bone);if(node==null){r.fail("actual_magazine_child_mesh_missing_"+bone);continue;}
            for(var cube:node.cubes)if(cube instanceof com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockPolyMesh)r.magazineMeshes.put(cube,bone);}
        var mag=model.getNode("native_52ede88c");if(mag==null){r.fail("actual_native_magazine_bone_missing");return;}
        float[] anchor=magazineAnchor(mag);
        if(r.magazineBaseline==null&&r.phase.equals("cold"))r.magazineBaseline=anchor.clone();
        if(r.magazineBaseline!=null)r.magazineDisplacement=distance(anchor,r.magazineBaseline);
        String handPhase=reloadAction(action)?action:r.phase;boolean boundary=!handPhase.equals(r.previousHandPhase);
        var witness=new JsonObject();witness.addProperty("frame",frame);witness.addProperty("tick",now);witness.addProperty("phase",handPhase);witness.addProperty("actual_source_action",action);
        for(String bone:RECLUSE_HANDS){var hand=model.getNode(bone);if(hand==null){r.fail("actual_rendered_hand_missing_"+bone);continue;}float[] values=partChannels(hand);
            r.handRanges.computeIfAbsent(handPhase,k->new LinkedHashMap<>()).computeIfAbsent(bone,k->new Range()).add(values);
            var previous=r.previousHands.put(bone,values.clone());if(previous!=null){double step=0;for(int i=0;i<values.length;i++)step=Math.max(step,Math.abs(values[i]-previous[i]));r.maximumHandFrameStep.merge(bone,step,Math::max);}
            if(boundary)witness.add(bone,GSON.toJsonTree(values));}
        if(boundary&&r.handBoundaries.size()<40)r.handBoundaries.add(witness);r.previousHandPhase=handPhase;
    }
    /** The posedModelProbe runs AFTER render. Its model/mesh object identities
     * remain valid, but its frame cannot be used as a pre-render gate. Read the
     * current already-applied pose here inside the original real hand scope. */
    public static void recluseMeshBegin(Object mesh,String bone,int expected,Matrix4f pose){
        if(!actualFp()||current.spec.thermal()||!GunHandRenderContext.active())return;var r=current;
        var mc=Minecraft.getInstance();var stack=mc.player.getMainHandItem();
        if(r.renderInputFrame!=ClientEvent.frameSeq()||!r.renderInputItem.equals(item(r.spec.hash()))
            ||!r.renderInputInstance.equals(ShotContext.weaponId(stack))||r.recluseModel==null
            ||!TimelessAPI.getGunDisplay(stack).map(d->d.getGunModel()==r.recluseModel).orElse(false)
            ||!Objects.equals(r.magazineMeshes.get(mesh),bone))return;
        if(!pose.isFinite()){r.fail("actual_Recluse_magazine_mesh_matrix_nonfinite");return;}
        var m=machine(mc);if(m==null){r.fail("actual_Recluse_mesh_source_machine_missing");return;}
        var mag=r.recluseModel.getNode("native_52ede88c");if(mag==null||r.magazineBaseline==null){r.fail("actual_Recluse_mesh_magazine_baseline_missing");return;}
        float[] anchor=magazineAnchor(mag);for(float value:anchor)if(!Float.isFinite(value)){r.fail("actual_Recluse_mesh_magazine_anchor_nonfinite");return;}
        r.magazineDisplacement=distance(anchor,r.magazineBaseline);
        String action=m.currentSourceAction();if(!reloadAction(action))action=r.lastReloadAction;
        if(!reloadAction(action))return;r.activeMeshes.put(mesh,new MeshStamp(bone,action,r.phase,expected,r.magazineDisplacement,pose));
    }
    public static void recluseMeshEnd(Object mesh){var r=current;if(r==null)return;var stamp=r.activeMeshes.remove(mesh);if(stamp==null)return;
        for(String field:List.of("rigidSword","skinnedCache")){var cache=read(mesh,field);if(cache!=null)r.residentMeshes.put(cache,stamp);}}
    public static void recluseStreamConsumer(Object mesh,Object source,Object type,Object consumer){
        var r=current;if(r==null)return;var stamp=r.activeMeshes.get(mesh);if(stamp==null)return;
        // The body triangle consumer excludes the second emissive pass.
        if(type!=com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE)return;
        var stream=new StreamStamp(stamp,source,type,consumer);r.streams.computeIfAbsent(mesh,k->new IdentityHashMap<>()).put(consumer,stream);r.streamProofs.add(stream);
    }
    /** No reflection, allocation, JSON or context sampling per submitted vertex. */
    public static void recluseVertexSubmitted(Object mesh,Object consumer){
        var r=current;if(r==null)return;var consumers=r.streams.get(mesh);if(consumers==null)return;var stream=consumers.get(consumer);if(stream!=null&&!stream.flushed)stream.vertices++;
    }
    private static void recluseMeshReturned(Run r,MeshStamp stamp,String route,boolean gpu){
        if(!actualFp()||r!=current||stamp.frame!=ClientEvent.frameSeq())return;var proof=reloadDraw(r,stamp.action);
        if(!proof.proofFrames.add(stamp.frame+"/"+stamp.bone+"/"+route))return;
        HEALTH.add("Recluse_actual_"+route);proof.routes.merge(route,1,Integer::sum);if(gpu)proof.gpuReturns++;else proof.streamFlushes++;
        proof.maximumDisplacement=Math.max(proof.maximumDisplacement,stamp.displacement);
        if(stamp.displacement>.05&&stamp.phase.endsWith("reload")){proof.departed.add(stamp.bone);
            if(r.departedMeshFrame!=stamp.frame){r.departedMeshFrame=stamp.frame;r.departedFrameMeshes.clear();}r.departedFrameMeshes.add(stamp.bone);
            if(r.departedFrameMeshes.containsAll(RECLUSE_MAG_MESHES))r.departedSubmissionFrame=stamp.frame;}
        boolean recovery=stamp.action.equals("reload_full")&&stamp.phase.equals("tactical_settle")||stamp.action.equals("reload_empty")&&stamp.phase.equals("closed");
        if(recovery){proof.minimumReturned=proof.minimumReturned==null?stamp.displacement:Math.min(proof.minimumReturned,stamp.displacement);if(stamp.displacement<.02){proof.returned.add(stamp.bone);
            if(r.returnedMeshFrame!=stamp.frame){r.returnedMeshFrame=stamp.frame;r.returnedFrameMeshes.clear();}r.returnedFrameMeshes.add(stamp.bone);
            if(proof.departed.containsAll(RECLUSE_MAG_MESHES)&&r.returnedFrameMeshes.containsAll(RECLUSE_MAG_MESHES))r.returnedSubmissionFrame=stamp.frame;}}
        if(proof.witnesses.size()<24&&(proof.witnesses.size()<4||stamp.displacement>.05||recovery)){
            var row=new JsonObject();row.addProperty("frame",stamp.frame);row.addProperty("phase",stamp.phase);row.addProperty("action",stamp.action);row.addProperty("mesh",stamp.bone);
            row.addProperty("route",route);row.addProperty("actual_expected_triangle_vertices",stamp.vertices);row.addProperty("magazine_root_relative_displacement_MC_blocks",stamp.displacement);
            row.add("actual_compile_pose_matrix",GSON.toJsonTree(stamp.matrix));row.addProperty("gpu_drawWithShader_returned",gpu);row.addProperty("pixel_or_visual_acceptance",false);proof.witnesses.add(row);}
    }
    public static void recluseStreamFlushReturned(Object source,Object type){
        if(!actualFp()||current.spec.thermal())return;var r=current;for(var stream:r.streamProofs){
            if(stream.flushed||stream.source!=source||stream.type!=type||stream.vertices<stream.mesh.vertices||stream.vertices<3)continue;
            stream.flushed=true;recluseMeshReturned(r,stream.mesh,"stream_vertices_and_same_consumer_endBatch_return",false);}
    }
    public static void recluseModelQueued(Object mesh,Object key){
        var r=current;if(r==null)return;
        var stamp=r.activeMeshes.get(mesh);
        if(stamp!=null)r.legacyMeshes.put(key,stamp);
    }
    public static void recluseLegacyDrawReturned(Object buffer,Matrix4f view,Matrix4f projection){
        if(!actualFp()||current.spec.thermal())return;var stamp=current.legacyMeshes.remove(buffer);if(stamp==null)return;
        if(!view.isFinite()||!projection.isFinite()){current.fail("actual_Recluse_legacy_draw_matrix_nonfinite");return;}recluseMeshReturned(current,stamp,"legacy_drawWithShader_return",true);
    }
    public static void recluseResidentDrawReturned(Object scope,Object draw){
        if(!actualFp()||current.spec.thermal()||scope==null)return;var r=current;
        if(read(scope,"temporalOwner")!=Minecraft.getInstance().player||!NativeWeaponInstance.same((ItemStack)read(scope,"item"),Minecraft.getInstance().player.getMainHandItem())
            ||Boolean.TRUE.equals(read(draw,"emission")))return;
        var stamp=r.residentMeshes.get(read(draw,"temporalMesh"));if(stamp==null)return;
        if(!((Matrix4f)read(draw,"modelView")).isFinite()||!((Matrix4f)read(draw,"projection")).isFinite()){r.fail("actual_Recluse_resident_draw_matrix_nonfinite");return;}
        recluseMeshReturned(r,stamp,"scoped_resident_drawWithShader_return",true);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void soundRequested(PlaySoundEvent event){
        if(!actualFp()||current.spec.thermal()||!(event.getSound() instanceof GunSoundInstance sound))return;var mc=Minecraft.getInstance();
        if(read(sound,"entity")!=mc.player||!ShotContext.weaponId(mc.player.getMainHandItem()).equals(current.renderInputInstance))return;
        var m=machine(mc);if(m==null)return;String action=m.currentSourceAction();if(!reloadAction(action))return;
        var runner=m.getAnimationController().getAnimation(m.getContext().getTrack(0,0));if(runner==null)return;while(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
        if(!runner.getAnimation().name.equalsIgnoreCase("native.80a8a192"))return;
        String id=sound.getRegistryName().toString();var proof=reloadDraw(current,action);var channel=runner.getAnimation().getSoundChannel();
        if(channel==null||channel.content==null)return;
        if(proof.expectedSounds.isEmpty())for(var name:channel.content.keyframeSoundName)proof.expectedSounds.merge(name.toString(),1,Integer::sum);
        if(!proof.expectedSounds.containsKey(id))return;
        var request=new SoundRequest(current,action,current.renderInputInstance,id,mc.level.getGameTime(),++soundSequence);
        synchronized(SOUND_REQUESTS){if(SOUND_REQUESTS.putIfAbsent(sound,request)!=null)return;}
        proof.soundRequests.merge(id,1,Integer::sum);HEALTH.add("Recluse_owner_action_PlaySoundEvent_request");
    }
    @SubscribeEvent public static void soundSourceStarted(PlaySoundSourceEvent event){recordSoundStart(event.getSound(),event.getChannel());}
    @SubscribeEvent public static void streamingSourceStarted(PlayStreamingSourceEvent event){recordSoundStart(event.getSound(),event.getChannel());}
    /** SoundEngine posts on its audio executor; only an immutable queue crosses
     * to the client tick. Never read world/action state on that executor. */
    private static void recordSoundStart(SoundInstance sound,com.mojang.blaze3d.audio.Channel channel){
        var request=SOUND_REQUESTS.get(sound);if(request==null)return;
        SOUND_STARTED.add(new SoundStarted(request,System.identityHashCode(channel),channel.playing(),sound.getSound().getLocation().toString()));
    }
    private static void drainSoundStarts(){SoundStarted started;while((started=SOUND_STARTED.poll())!=null){
        var request=started.request();var proof=reloadDraw(request.run(),request.action());if(!proof.soundChannels.add(request.sequence()+"/"+started.channel()))continue;
        if(started.playing())proof.soundStarts.merge(request.event(),1,Integer::sum);
        var row=new JsonObject();row.addProperty("action",request.action());row.addProperty("weapon_instance",request.weapon());row.addProperty("request_tick",request.tick());
        row.addProperty("event",request.event());row.addProperty("request_sequence",request.sequence());row.addProperty("actual_channel_identity",started.channel());
        row.addProperty("actual_channel_playing",started.playing());row.addProperty("resolved_variant",started.variant());proof.audio.add(row);HEALTH.add("Recluse_owner_action_SoundEngine_Channel_play_return");}}
    private static void posed(BedrockGunModel model){
        HEALTH.add("actual_FP_posed_model_callback");if(!actualFp())return;var r=current;var mc=Minecraft.getInstance();
        // Drawing keeps the previous weapon on screen until its real put-away
        // completes. Inventory readiness cannot identify that rendered model.
        boolean ownsRenderedModel=r.renderInputFrame==ClientEvent.frameSeq()
            &&r.renderInputItem.equals(item(r.spec.hash()))
            &&r.renderInputInstance.equals(ShotContext.weaponId(mc.player.getMainHandItem()))
            &&TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).map(d->d.getGunModel()==model).orElse(false);
        if(!ownsRenderedModel){r.previousWeaponRenderFrames++;return;}
        long now=mc.level.getGameTime();if(r.spec.thermal()&&now==r.lastPose)return;r.lastPose=now;r.posedFrames++;
        if(r.renderReady<0||r.spec.accuracyOnly())return;
        if(r.spec.thermal()){visibility(model,r);if(r.spec.completeThermal())observeCompleteThermal(model,r,mc);return;}var m=machine(Minecraft.getInstance());if(m==null){r.fail("Recluse_missing_actual_native_source_machine");return;}
        String action=m.currentSourceAction();reclusePose(model,r,action,now);if(!reloadAction(action))return;r.lastReloadAction=action;
        // The client render can precede its asynchronous server snapshot. The
        // runner and draw proof remain action-bound; session lifecycle joins later.
        var session=r.reloadSessions.get(action);String sessionKey=session==null?action+"/await_server_session":session.key();
        var runner=m.getAnimationController().getAnimation(m.getContext().getTrack(0,0));if(runner==null)return;
        while(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();String clip=runner.getAnimation().name;
        if(!clip.equalsIgnoreCase("native.80a8a192"))r.fail("wrong_actual_Guardian_reload_clip_"+clip);
        var proof=reloadDraw(r,action);var sounds=runner.getAnimation().getSoundChannel();if(proof.expectedSounds.isEmpty()&&sounds!=null&&sounds.content!=null)
            for(var name:sounds.content.keyframeSoundName)proof.expectedSounds.merge(name.toString(),1,Integer::sum);
        r.runnerProgress.computeIfAbsent(sessionKey,k->new Range()).add(new float[]{runner.getProgressNs()/1e9f});
        var parts=r.partRanges.computeIfAbsent(sessionKey,k->new LinkedHashMap<>());
        for(String bone:RECLUSE_PARTS){var p=model.getNode(bone);if(p==null){r.fail("missing_actual_owned_Recluse_part_"+bone);continue;}
            var q=p.additionalQuaternion;parts.computeIfAbsent(bone,k->new Range()).add(new float[]{p.x,p.y,p.z,p.offsetX,p.offsetY,p.offsetZ,p.xRot,p.yRot,p.zRot,q.x,q.y,q.z,q.w});}
        if(r.poses.size()<60&&r.poseCounts.getOrDefault(sessionKey,0)<24){var row=new JsonObject();row.addProperty("tick",now);row.addProperty("action",action);row.addProperty("guardian_clip",clip);
            row.addProperty("actual_magazine_session",sessionKey);row.addProperty("actual_runner_identity",System.identityHashCode(runner));
            row.addProperty("actual_progress_ns",runner.getProgressNs());row.addProperty("actual_playback_rate",runner.getPlaybackRate());row.addProperty("duration_seconds",runner.getAnimation().getMaxEndTimeS());
            row.addProperty("actual_complete_route",44);row.addProperty("actual_bank_row",57);row.addProperty("original_body_layer","80A8A185");
            row.addProperty("original_weapon_magazine_layer","80A8A18A");row.addProperty("isolated_part_adapter_applied",false);
            row.addProperty("separate_weapon_runner_exists",false);r.poses.add(row);r.poseCounts.merge(sessionKey,1,Integer::sum);}
    }
    /** Observe the already applied complete route and the actual posed model;
     * never evaluate a second grid sample to manufacture an expected pose. */
    private static void observeCompleteThermal(BedrockGunModel model,Run r,Minecraft mc){
        var m=machine(mc);var controller=m==null?null:m.thermalCompleteController();
        if(controller==null){r.fail("actual_complete_thermal_controller_missing");return;}
        var state=controller.snapshot();String stage=HeatWeapons.state(mc.player.getMainHandItem()).animationStage();
        if(stage==null)return;
        if(!stage.equals(state.get("stage"))||!ShotContext.weaponId(mc.player.getMainHandItem()).equals(state.get("weapon_instance")))return;
        if(!Boolean.TRUE.equals(state.get("complete_source_stack_before_fk_aux_ik"))){r.fail("actual_thermal_complete_source_stack_contract_missing");return;}
        Object applied=state.get("applied_bones");
        if(!(applied instanceof List<?> bones)||bones.size()!=7||!bones.contains("lefthand")||!bones.contains("righthand")){
            r.fail("actual_complete_thermal_seven_bone_application_missing");return;
        }
        Object epoch=state.get("applied_epoch");if(!(epoch instanceof Number number))return;
        r.completeThermalAppliedEpoch=number.longValue();r.completeThermalModelFrame=ClientEvent.frameSeq();r.completeThermalStages.add(stage);
        r.completeThermalOverheated|=Boolean.TRUE.equals(state.get("overheated"));
        var actual=new JsonObject();for(var key:bones){
            String name=key.toString();var part=model.getNode(name);
            if(part==null){r.fail("actual_complete_thermal_model_part_missing_"+name);continue;}
            var channels=partChannels(part);for(float value:channels)if(!Float.isFinite(value))r.fail("actual_complete_thermal_model_nonfinite");
            actual.add(name,GSON.toJsonTree(channels));
        }
        if(r.completeThermalWitnesses.size()<160){var row=new JsonObject();row.addProperty("frame",ClientEvent.frameSeq());
            row.addProperty("tick",mc.level.getGameTime());row.add("already_applied_source_route",GSON.toJsonTree(state));
            row.add("actual_posed_model_channels",actual);r.completeThermalWitnesses.add(row);}
    }
    private static double reloadProgress(Run r,String action){var session=r.reloadSessions.get(action);var progress=session==null?null:r.runnerProgress.get(session.key());return progress==null?0:progress.extent();}
    public static void frame(Minecraft mc){
        if(!actualFp())return;long frame=GuardianPoseSockets.frame();if(frame==lastFrame)return;lastFrame=frame;var r=current;
        if(r.spec.accuracyOnly()){
            boolean cold=r.phase.equals("cold")&&!r.accuracyColdCaptured&&r.reticleFrames.getOrDefault("cold",0)>=2;
            boolean hot=r.phase.equals("heating")&&!r.accuracyHotCaptured&&r.actualAccuracy!=null&&r.actualAccuracy.acceptedShots()>=2
                &&(!r.spec.airborneAccuracy()||r.actualAccuracy.airborne()&&r.actualAccuracy.airborneDischarges()>0);
            if((cold||hot)&&r.reticleCameraFrame==ClientEvent.frameSeq()&&captures<CAPTURE_LIMIT)try{
                Files.createDirectories(output);Path image=output.resolve(r.spec.id()+(cold?"-cold.png":"-firing.png"));
                try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(image);}
                r.accuracyColdCaptured|=cold;r.accuracyHotCaptured|=hot;r.captured=r.accuracyColdCaptured&&r.accuracyHotCaptured;captures++;
                var row=new JsonObject();row.addProperty("event","actual_CUI_framebuffer_capture");row.addProperty("file",image.toString());
                row.addProperty("frame",ClientEvent.frameSeq());row.addProperty("phase",r.phase);row.add("actual_accuracy",GSON.toJsonTree(r.actualAccuracy));r.inputs.add(row);
            }catch(Exception error){r.fail("accuracy_actual_frame_capture_failed_"+error.getClass().getSimpleName());}
            return;
        }
        var server=GuardianThermalHudFeedbackFixture.snapshot();long shotTick=-1;
        if(server!=null&&server.index()==r.index&&!server.accepted().isEmpty())shotTick=server.accepted().getLast().tick();
        boolean compactLive=r.spec.hash()==2819552809L;
        boolean liveShot=compactLive&&r.phase.equals("heating")&&HeatWeapons.state(mc.player.getMainHandItem()).heat()>=.35f
            &&shotTick>=0&&mc.level.getGameTime()-shotTick>=0&&mc.level.getGameTime()-shotTick<=3;
        boolean zealousScope=zealous(r)&&r.phase.equals("hot_scope")&&hotScopeFrameWitness(r,ClientEvent.frameSeq())&&hotScopeReady(r)
            &&HeatWeapons.state(mc.player.getMainHandItem()).heat()>=.5f;
        boolean recluseDeparture=!r.spec.thermal()&&!r.departureCaptured&&r.departedSubmissionFrame==ClientEvent.frameSeq()&&r.magazineDisplacement>=.5;
        boolean recluseReturned=!r.spec.thermal()&&r.departureCaptured&&!r.returnCaptured&&r.returnedSubmissionFrame==ClientEvent.frameSeq();
        boolean completeThermalReady=!r.spec.completeThermal()||r.completeThermalAppliedEpoch>=0
            &&r.completeThermalModelFrame==ClientEvent.frameSeq()&&r.completeThermalStages.contains("vent_loop");
        boolean moment=completeThermalReady&&(zealous(r)?zealousScope:compactLive?liveShot:r.spec.thermal()?"vent_loop".equals(HeatWeapons.state(mc.player.getMainHandItem()).animationStage())
            :recluseDeparture||recluseReturned);
        if(moment&&!r.captured&&captures<CAPTURE_LIMIT){
            try{Files.createDirectories(output);String suffix=r.spec.thermal()?"":recluseReturned?"_magazine_returned":"_magazine_departed";
                Path image=output.resolve(r.spec.id()+suffix+".png");try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(image);}
                if(r.spec.thermal())r.captured=true;else{r.departureCaptured|=recluseDeparture;r.returnCaptured|=recluseReturned;r.captured=r.departureCaptured&&r.returnCaptured;}
                captures++;var shot=new JsonObject();shot.addProperty("event","actual_framebuffer_capture");shot.addProperty("file",image.toString());
                shot.addProperty("tick",mc.level.getGameTime());shot.addProperty("render_frame",frame);shot.addProperty("phase",observedPhase());shot.addProperty("candidate_sha256",candidate);
                shot.addProperty("actual_latest_authoritative_shot_tick",shotTick);shot.addProperty("compact_live_fire_precondition",liveShot);
                shot.addProperty("zealous_actual_hot_ADS_lens_precondition",zealousScope);
                shot.addProperty("Recluse_actual_both_mag_mesh_departure_consumer_precondition",recluseDeparture);
                shot.addProperty("Recluse_actual_both_mag_mesh_recovery_consumer_precondition",recluseReturned);
                shot.addProperty("Recluse_current_magazine_local_delta_MC_blocks",r.magazineDisplacement);
                shot.addProperty("actual_source_view",zealousScope?"ads":r.modelInputFrame==ClientEvent.frameSeq()?(r.modelInputAim>=.5f?"ads":"hip"):"not_observed_same_frame");
                shot.addProperty("actual_submission_frame",ClientEvent.frameSeq());shot.add("actual_hot_ADS_lens_submission_frames",GSON.toJsonTree(r.actualHotAdsLensFrames));
                shot.addProperty("actual_client_heat",HeatWeapons.state(mc.player.getMainHandItem()).heat());shot.addProperty("visual_acceptance",false);r.inputs.add(shot);persist();
            }catch(Exception error){r.fail("bounded_frame_capture_failed_"+error.getClass().getSimpleName());}}
    }
    private static void finish(Minecraft mc,long now){
        drainSoundStarts();var r=current;keys(mc,false);r.ended=now;
        if(r.ready<0||r.shots<1)r.fail("real_equipment_or_authoritative_shots_missing");
        if(r.renderReady<0)r.fail("actual_first_person_render_barrier_not_reached");
        if(r.maximumHipCenterError>1e-3f)r.fail("actual_hip_reticle_anchor_moved_from_screen_center");
        if(r.reticlePrograms.isEmpty())r.fail("actual_own_hip_reticle_program_draw_missing");
        if(r.legacyHipFrames>0)r.fail("actual_hip_reticle_used_legacy_sprite_branch");
        if(r.movingHipFrames<2||r.turningHipFrames<2)r.fail("actual_hip_reticle_movement_or_turn_coverage_missing");
        if(r.firingHipFrames<2||r.reticleFrames.getOrDefault("closed",0)<2)r.fail("actual_hip_reticle_fire_or_recovered_draw_coverage_missing");
        if(r.spec.accuracyOnly()){
            var actual=r.actualAccuracy;var hot=r.accuracyRanges.get("heating");
            if(actual==null||!actual.owned()||actual.inventory()!=r.spec.hash()||actual.acceptedShots()<2||actual.nativeFrames()<2)
                r.fail("actual_owned_accuracy_discharge_and_HUD_consumers_missing");
            if(r.spec.hash()==2819552809L&&!r.accuracyShotBranches.containsAll(Set.of(0,1)))
                r.fail("actual_standing_and_crouched_HIP_discharge_branches_missing");
            if(r.spec.airborneAccuracy()&&(actual==null||actual.airborneDischarges()<1||actual.groundedDischarges()<1
                    ||r.airborneAccuracyFrames<3||r.groundedRecoveryFrames<3||r.serverAirborneSamples<1||r.maximumAirborneAdditive<=0))
                r.fail("actual_ground_jump_paid_air_fire_and_landing_HIP_consumers_missing");
            if(r.coldAccuracyAngle==null||hot==null||hot.samples<2)r.fail("actual_accuracy_cold_and_shot_frames_missing");
            else {
                double extent=Math.max(Math.abs(hot.high[1]-r.coldAccuracyAngle),Math.abs(hot.low[1]-r.coldAccuracyAngle));
                if(r.equalAccuracyEndpoints&&extent>1e-6)r.fail("equal_source_endpoints_manufactured_HIP_expansion");
                if(!r.equalAccuracyEndpoints&&extent<1e-6)r.fail("different_source_endpoints_never_changed_actual_HIP_angle");
                if(actual==null||Math.abs(actual.errorAngleRadians()-r.coldAccuracyAngle)>1e-5||Math.abs(actual.fraction())>1e-5)
                    r.fail("actual_game_time_accuracy_recovery_did_not_reach_cold_endpoint");
            }
        }else{
        String activeIcon="active:destiny2mod:textures/gui/combat/native_weapon/"+ICONS.get(r.spec.hash())+".png";
        for(String icon:List.of(activeIcon,"inactive:destiny2mod:textures/gui/combat/native_weapon/80c0c3a8.png","inactive:destiny2mod:textures/gui/combat/native_weapon/80c24b34.png"))
            if(r.hud.getOrDefault(icon,0)<2)r.fail("actual_native_HUD_blit_missing_"+icon);
        if(r.spec.thermal()){
            if(r.peakHeat<.65||!r.serverStages.containsAll(Set.of("vent_enter","vent_loop","vent_exit"))||!r.clientStages.containsAll(Set.of("vent_enter","vent_loop","vent_exit"))||r.closed<0)
                r.fail("real_cold_heat_vent_close_lifecycle_incomplete");
            if(!r.sourceGaps.isEmpty())r.fail("known_source_gap_no_owned_mechanical_consumer");
            if(r.spec.completeThermal()&&!r.completeThermalStages.containsAll(Set.of("vent_enter","vent_loop","vent_exit")))
                r.fail("actual_complete_thermal_enter_loop_exit_consumers_missing");
            if(r.spec.forcedOverheat()&&!r.completeThermalOverheated)r.fail("actual_complete_thermal_forced_overheat_path_missing");
            if(!r.geometry.keySet().containsAll(r.ownedMeshes))r.fail("owned_mechanical_mesh_consumer_missing");
            double opening=0;for(var g:r.geometry.values()){
                opening=Math.max(opening,Math.max(g.displacement.getOrDefault("vent_enter",0d),g.displacement.getOrDefault("vent_loop",0d)));
                if(!g.samples.keySet().containsAll(Set.of("cold","vent_enter","vent_loop","vent_exit","closed")))r.fail("actual_mechanical_mesh_stage_consumer_missing");
                if(!g.samples.containsKey("closed")||g.displacement.getOrDefault("closed",Double.POSITIVE_INFINITY)>1e-4)r.fail("actual_mechanical_mesh_did_not_return_to_cold_baseline");}
            if(!r.ownedMeshes.isEmpty()&&opening<1e-5)r.fail("actual_owned_vent_mesh_never_opened");
            for(var e:r.heatSlots.entrySet()){
                String material=e.getKey();
                for(String stage:r.viewFrames.keySet()){
                    String key=material+"/"+stage;var eligible=r.eligibleMaterialBones.getOrDefault(key,Set.of());
                    // An ADS-only source part cannot submit a hip vent pass.
                    // Unknown ownership/flags already failed in visibility().
                    if(eligible.isEmpty())continue;
                    if(!r.passedMaterialBones.getOrDefault(key,Set.of()).containsAll(eligible))r.fail("actual_eligible_heat_mesh_consumer_missing_"+key);
                    if(r.materialViewSubmissions.getOrDefault(key,0)<1)r.fail("actual_eligible_heat_material_GL_submission_missing_"+key);
                }
                for(String view:List.of("hip","ads")){
                    String coldKey=material+"/cold/"+view,hotKey=material+"/hot/"+view;
                    if(r.eligibleMaterialBones.getOrDefault(coldKey,Set.of()).isEmpty()
                        ||r.eligibleMaterialBones.getOrDefault(hotKey,Set.of()).isEmpty())continue;
                    var cold=r.viewConstants.get(coldKey);var hot=r.viewConstants.get(hotKey);
                    if(cold==null||hot==null||r.materialViewSubmissions.getOrDefault(coldKey,0)<1||r.materialViewSubmissions.getOrDefault(hotKey,0)<1)
                        r.fail("real_eligible_heat_material_cold_hot_GL_submission_missing_"+material+"_"+view);
                    else if(cold.entrySet().stream().noneMatch(v->!Arrays.equals(v.getValue(),hot.get(v.getKey()))))
                        r.fail("actual_eligible_heat_dependent_constants_never_changed_"+material+"_"+view);
                }
            }
            if(zealous(r)&&(!r.coldAdsRequested||!r.hotAdsRequested||r.viewFrames.getOrDefault("cold/ads",0)<2
                ||r.hotScopeReady<0||!hotScopeReady(r)))r.fail("real_Zealous_cold_and_hot_ADS_consumer_coverage_incomplete");
            if(r.heatSlots.isEmpty())r.fail("no_declared_heat_material_bindings");
        }else for(String action:List.of("reload_full","reload_empty")){
            var session=r.reloadSessions.get(action);String key=session==null?"missing":session.key();var runner=r.runnerProgress.get(key);var parts=r.partRanges.get(key);
            if(session==null||!session.fed||session.loaded<1||!session.unlocked||!session.cleared)r.fail("actual_native_magazine_session_lifecycle_incomplete_"+action);
            if(runner==null||runner.samples<3||runner.extent()<.5)r.fail("actual_reload_runner_did_not_advance_"+action);
            if(parts==null||!parts.keySet().containsAll(RECLUSE_PARTS)||parts.values().stream().noneMatch(v->v.extent()>1e-4))r.fail("actual_owned_Recluse_child_parts_did_not_move_"+action);
            var draw=r.reloadDraws.get(action);
            if(draw==null||!draw.departed.containsAll(RECLUSE_MAG_MESHES))r.fail("actual_magazine_child_mesh_departure_consumer_missing_"+action);
            if(draw==null||!draw.returned.containsAll(RECLUSE_MAG_MESHES))r.fail("actual_magazine_child_mesh_recovery_consumer_missing_"+action);
            if(draw==null||draw.expectedSounds.isEmpty()||!draw.expectedSounds.equals(draw.soundRequests))r.fail("actual_owner_reload_audio_request_multiset_mismatch_"+action);
            if(draw==null||draw.expectedSounds.isEmpty()||!draw.expectedSounds.equals(draw.soundStarts))r.fail("actual_owner_reload_audio_started_multiset_mismatch_"+action);
            String recovered=action.equals("reload_full")?"tactical_settle":"closed";
            for(String stage:List.of("cold",action,recovered)){
                var hands=r.handRanges.get(stage);if(hands==null||!hands.keySet().containsAll(RECLUSE_HANDS)||hands.values().stream().anyMatch(v->v.samples<2))
                    r.fail("actual_left_right_hand_transition_consumer_missing_"+action+"_"+stage);}
        }
        if(!r.spec.thermal()&&!r.automaticPendingSeen)r.fail("actual_production_empty_auto_reload_pending_not_observed");
        if(!r.spec.thermal()&&(!r.departureCaptured||!r.returnCaptured))r.fail("required_distinct_magazine_departure_and_recovery_frame_captures_missing");
        }
        if(!r.captured)r.fail("required_useful_frame_capture_missing");
        for(String failure:r.failures)FAILURES.add(r.spec.id()+":"+failure);
        mc.player.connection.sendCommand("d2thermalhudfeedback cleanup");event(r,"server_fixture_cleanup_after_actual_consumers",now);index++;persist();next(mc,now);
    }
    private static JsonObject materialVisibilityReceipt(Run r){
        var result=new JsonObject();
        for(var material:r.materialBones.entrySet()){
            var entry=new JsonObject();entry.add("declared_actual_lens_meshes",GSON.toJsonTree(material.getValue()));
            var flags=new JsonObject();boolean known=true;
            for(String bone:material.getValue()){
                if(r.loadedPartFlags.containsKey(bone))flags.addProperty(bone,r.loadedPartFlags.get(bone));else{flags.add(bone,JsonNull.INSTANCE);known=false;}}
            entry.add("actual_loaded_mesh_source_part_flags",flags);var stages=new JsonObject();
            for(var stage:r.viewFrames.entrySet()){
                String key=material.getKey()+"/"+stage.getKey();var eligible=r.eligibleMaterialBones.getOrDefault(key,Set.of());
                var row=new JsonObject();row.addProperty("actual_posed_frames",stage.getValue());row.add("eligible_actual_meshes",GSON.toJsonTree(eligible));
                row.add("actual_meshes_after_native_visibility_gate",GSON.toJsonTree(r.passedMaterialBones.getOrDefault(key,Set.of())));
                int submissions=r.materialViewSubmissions.getOrDefault(key,0);row.addProperty("actual_GL_submissions",submissions);
                row.addProperty("status",!known?"source_visibility_unknown_fail":eligible.isEmpty()
                    ?"not_executed_native_visibility_or_animation_hidden":"actual_eligible_"+(submissions>0?"GL_submitted":"GL_missing_fail"));
                row.addProperty("ADS_pending",eligible.isEmpty()&&stage.getKey().endsWith("/hip")&&r.adsOnlyMaterials.contains(material.getKey()));
                stages.add(stage.getKey(),row);
            }
            entry.add("actual_view_stages",stages);entry.addProperty("pixel_flicker_or_user_visual_acceptance",false);result.add(material.getKey(),entry);
        }
        return result;
    }
    public static JsonObject receipt(){
        var root=new JsonObject();root.addProperty("schema","guardian_combined_thermal_hud_feedback_v2");root.addProperty("candidate_sha256",candidate);
        root.addProperty("done",done);root.addProperty("required_cases",selected.size());root.addProperty("completed_cases",RUNS.stream().filter(r->r.ended>=0).count());
        root.addProperty("all_logic_and_required_consumers_passed",done&&FAILURES.isEmpty()&&RUNS.size()==selected.size());root.addProperty("watchdog_ticks",WATCHDOG_TICKS);
        if(candidate!=null)root.add("selection_ledger",NativeGuardianFeedbackBatchClientHarness.selectionLedger("thermal",GuardianThermalHudFeedbackFixture.CASES.stream().map(GuardianThermalHudFeedbackFixture.Spec::id).toList()));
        root.addProperty("visual_acceptance",false);root.addProperty("native_actor_receiver_scheduler_reconstructed",false);root.addProperty("screenshots",captures);root.addProperty("screenshot_limit",CAPTURE_LIMIT);
        root.add("actual_probe_callbacks",GSON.toJsonTree(HEALTH));root.add("failures",GSON.toJsonTree(FAILURES));
        var cases=new JsonArray();for(var r:RUNS){var row=new JsonObject();row.addProperty("case",r.spec.id());row.addProperty("weapon",r.spec.hash());row.addProperty("complete",r.ended>=0);
            row.addProperty("required_consumers_passed",r.ended>=0&&r.failures.isEmpty());row.addProperty("actual_authoritative_shots",r.shots);row.addProperty("maximum_server_heat",r.peakHeat);
            row.addProperty("actual_mechanical_consumer_calls",r.geometryCalls);row.addProperty("actual_atlas_material_submissions",r.materialSubmissions);row.addProperty("actual_posed_FP_frames",r.posedFrames);
            row.addProperty("actual_deferred_lens_submissions",r.lensSubmissions);row.addProperty("render_barrier_ready_tick",r.renderReady);row.add("actual_super_camera_render_gates",r.renderGates);
            row.add("source_gaps",GSON.toJsonTree(r.sourceGaps));row.add("actual_candidate_resource_sha256",r.pins);row.add("server_stages",GSON.toJsonTree(r.serverStages));row.add("actual_render_stages",GSON.toJsonTree(r.clientStages));
            var meshes=new JsonObject();r.geometry.forEach((bone,g)->{var v=new JsonObject();v.add("actual_samples",GSON.toJsonTree(g.samples));v.add("max_vertex_delta_from_cold_model_units",GSON.toJsonTree(g.displacement));meshes.add(bone,v);});row.add("actual_mechanical_meshes",meshes);
            row.add("actual_mechanical_inputs",r.mechanicalInputs);row.add("actual_shader_heat_constants",GSON.toJsonTree(r.constants));row.add("actual_atlas_submissions_by_material_stage",GSON.toJsonTree(r.materialStages));row.add("actual_native_HUD_blits",GSON.toJsonTree(r.hud));
            row.add("declared_heat_material_backend",GSON.toJsonTree(r.materialBackends));row.add("actual_lens_queued_by_material_stage",GSON.toJsonTree(r.lensQueued));row.add("actual_lens_submissions_by_material_stage",GSON.toJsonTree(r.lensStages));row.add("actual_lens_draw_uniform_witnesses",r.lensWitnesses);
            row.add("actual_material_view_eligibility_and_submissions",materialVisibilityReceipt(r));row.add("actual_native_visibility_witnesses",r.visibilityWitnesses);
            row.add("actual_shader_heat_constants_by_view",GSON.toJsonTree(r.viewConstants));row.addProperty("cold_ADS_input_requested",r.coldAdsRequested);
            row.addProperty("previous_weapon_render_frames_before_identity_ready",r.previousWeaponRenderFrames);
            row.addProperty("hot_ADS_input_requested",r.hotAdsRequested);row.addProperty("hot_ADS_eligible_submission_ready_tick",r.hotScopeReady);
            row.add("actual_native_magazine_sessions",GSON.toJsonTree(r.reloadSessions));row.addProperty("actual_empty_auto_reload_pending_seen",r.automaticPendingSeen);
            if(r.spec.completeThermal()){
                row.add("actual_complete_thermal_route_witnesses",r.completeThermalWitnesses);
                row.add("actual_complete_thermal_stages",GSON.toJsonTree(r.completeThermalStages));
                row.addProperty("actual_complete_thermal_overheated",r.completeThermalOverheated);
                row.addProperty("separate_internal_radiator_opening_proven",false);
            }
            var reticle=new JsonObject();reticle.add("actual_source_program_submissions",GSON.toJsonTree(r.reticlePrograms));
            reticle.add("actual_draws_by_phase",GSON.toJsonTree(r.reticleFrames));reticle.addProperty("legacy_sprite_blits",r.legacyHipFrames);
            reticle.addProperty("maximum_screen_center_error_gui_pixels",r.maximumHipCenterError);reticle.addProperty("moving_draw_frames",r.movingHipFrames);
            reticle.addProperty("turning_draw_frames",r.turningHipFrames);reticle.add("actual_bloom_and_FOV_ranges",GSON.toJsonTree(r.reticleInputs));
            reticle.add("actual_consecutive_view_angles",GSON.toJsonTree(r.reticleCameraAngles));
            reticle.addProperty("authoritative_shot_phase_draw_frames",r.firingHipFrames);
            reticle.add("actual_evaluated_expression_ranges",GSON.toJsonTree(r.reticleValues));
            reticle.add("actual_native_accuracy_states",r.accuracyWitnesses);reticle.add("actual_native_accuracy_ranges",GSON.toJsonTree(r.accuracyRanges));
            reticle.addProperty("source_endpoints_equal",r.equalAccuracyEndpoints);
            reticle.add("actual_HIP_shot_branches",GSON.toJsonTree(r.accuracyShotBranches));
            if(r.spec.airborneAccuracy()){
                reticle.addProperty("actual_airborne_accuracy_draw_frames",r.airborneAccuracyFrames);
                reticle.addProperty("actual_grounded_recovery_draw_frames",r.groundedRecoveryFrames);
                reticle.addProperty("actual_server_airborne_samples",r.serverAirborneSamples);
                reticle.addProperty("maximum_source_airborne_additive_radians",r.maximumAirborneAdditive);
                reticle.addProperty("probe_wrote_velocity_or_support_flags",false);
            }
            reticle.addProperty("owned_source_accuracy_consumed",r.actualAccuracy!=null&&r.actualAccuracy.owned()&&r.actualAccuracy.inventory()==r.spec.hash());
            reticle.addProperty("boundary","Actual accepted MC discharge interval drives the owned source accumulator and unzoomed endpoints. Native C8 high-level source remains open; airborne uses the explicit MC support adapter; full ADS scaling remains separate. Submitted CUI origin/values and framebuffer captures do not imply user acceptance.");row.add("hip_reticle",reticle);
            row.add("actual_reload_runner_samples",r.poses);var ranges=new JsonObject();r.partRanges.forEach((action,parts)->{var a=new JsonObject();parts.forEach((bone,range)->a.addProperty(bone,range.extent()));ranges.add(action,a);});row.add("actual_owned_child_local_channel_ranges",ranges);
            if(!r.spec.thermal()&&!r.spec.accuracyOnly()){
                var reload=new JsonObject();reload.add("installed_whole_action_contract",r.wholeContract);reload.add("actual_magazine_mesh_consumers",GSON.toJsonTree(r.reloadDraws));
                reload.add("actual_hand_channels_by_phase",GSON.toJsonTree(r.handRanges));reload.add("actual_left_right_hand_transition_boundaries",r.handBoundaries);
                reload.add("maximum_consecutive_rendered_hand_channel_step",GSON.toJsonTree(r.maximumHandFrameStep));
                reload.addProperty("magazine_local_position_unit","MC blocks relative to its native weapon parent; model38/source metre,16pixels/MC block");
                reload.addProperty("departure_observation_threshold_MC_blocks",.05);reload.addProperty("recovery_observation_threshold_MC_blocks",.02);
                reload.addProperty("numeric_departure_is_visual_approval",false);reload.addProperty("hand_contact_or_continuity_visual_acceptance",false);
                reload.addProperty("actual_departure_framebuffer_captured",r.departureCaptured);reload.addProperty("actual_recovery_framebuffer_captured",r.returnCaptured);
                reload.addProperty("required_capture_precondition","both real magazine child meshes returned through actual consumer in the same capture frame; source pose alone cannot authorize capture");
                reload.addProperty("departure_capture_minimum_local_delta_MC_blocks",.5);
                reload.addProperty("stream_proof_boundary","actual emit/addVertex returns plus same-source/type endBatch return; does not establish GPU draw or pixels under Iris");
                reload.addProperty("resident_legacy_proof_boundary","actual drawWithShader normal return; does not establish visible fragments or appearance");
                reload.addProperty("audio_proof_boundary","actual local-player GunSoundInstance/action/weapon request joined to SoundEngine Channel.play return and playing state; no duplicate-layer playback; not audio quality approval");
                row.add("Recluse_whole_reload",reload);}
            row.add("real_server_samples",r.snapshots);row.add("inputs",r.inputs);row.add("failures",GSON.toJsonTree(r.failures));cases.add(row);}
        root.add("cases",cases);root.addProperty("boundaries","Actual submitted/drawn child meshes and audio starts are distinguished from source poses and pixel/user acceptance. Recluse primary plus original A185/A18A/secondary route is baked before native FK/aux/IK; no isolated B6E2 override or second runner is asserted. Vikala without an owned mechanical program remains an explicit source gap and cannot pass mechanics via glow.");return root;
    }
    public static boolean failed(){return !FAILURES.isEmpty();}
    private static void persist(){if(output==null)return;try{Files.createDirectories(output);Path pending=output.resolve("receipt.pending.json");Files.writeString(pending,GSON.toJson(receipt()));Files.move(pending,output.resolve("receipt.json"),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
        catch(Exception e){throw new IllegalStateException("External thermal/HUD receipt unavailable",e);}}
    public static void cleanup(Minecraft mc){
        if(cleaned)return;cleaned=true;if(output==null)return;keys(mc,false);WeaponChargeInput.cancel();materialWork=null;reticleWork=null;CAPTURED_LENSES.clear();lensFlushEnd();lensCaptureStart=-1;
        if(FirstPersonRenderGunEvent.posedModelProbe==ourFp)FirstPersonRenderGunEvent.posedModelProbe=previousFp;
        if(soundRegistered){NeoForge.EVENT_BUS.unregister(GuardianThermalHudFeedbackSegment.class);soundRegistered=false;}SOUND_REQUESTS.clear();SOUND_STARTED.clear();
        if(mc.player!=null){IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);mc.player.connection.sendCommand("d2thermalhudfeedback cleanup");mc.setCameraEntity(mc.player);}
        if(oldCamera!=null)mc.options.setCameraType(oldCamera);mc.options.hideGui=oldHideGui;active=false;persist();
    }
    private GuardianThermalHudFeedbackSegment(){}
}
