package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.NativeHunterGoldenAim;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundAssets;
import com.atlanticpho.destiny2mod.client.animation.NativeGuardianSuperMotion;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenHeldSource;
import com.atlanticpho.destiny2mod.client.render.NativeHunterGoldenSourceGrip;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer;
import com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.ArmCameraSample;
import com.google.gson.*;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.core.util.Vec3f;
import java.nio.file.*;
import java.security.MessageDigest;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Existing real callbacks plus completed held-draw receipts only. No subscriber,
 * render call, production phase/pose sampler or GL readback. Two bounded actual
 * posture screenshots use MC's writer after the real frame join and a stable
 * camera/input window; one TP ADS image per actual variant, two in total. */
public final class NativeGoldenPoseSourceObserver {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private record Key(float time,Vector3f p,Quaternionf q){}
    private record Ref(String phase,float end,float closure,boolean loop,List<Key> keys,String pin){}
    /** Detached read-only copies of the actual package-private production records. */
    private record HeldData(int ownerId,long inventoryHash,long cast,int actionKind,float sourceTime,String bodyClip,
        NativeSkillMeshAssets.View view,Matrix4f heldLocalBlocksToWorldRelative,Matrix4f worldView,
        Matrix4f projection,net.minecraft.world.phys.Vec3 cameraOrigin,long frame,Object level){}
    private record DrawData(HeldData held,String model,int submittedPasses,boolean transparent){}
    private record Startup(long parent,int work,String particle,String cpu,String material,int sourcePass,
        int handle,int newBirths,int records,long frame,String view,int flags,boolean accepted){}
    private record StartupSpec(int work,String cpu,String material,int geometry){}
    private record SkinJoin(Map<String,float[]> returned,Map<String,Object> source,JsonObject identity){}
    private static final Map<String,StartupSpec> STARTUP=Map.ofEntries(
        Map.entry("80C38BC5",new StartupSpec(3,"80C38BC0","80C38BC3",0)),Map.entry("80C38BDC",new StartupSpec(5,"80C38BD3","80C38BDB",0)),
        Map.entry("80C38BBF",new StartupSpec(2,"80C38BB5","80C38BB6",2)),Map.entry("80C38BE2",new StartupSpec(10,"80C38BDF","80A5BE4F",0)),
        Map.entry("80C38BEA",new StartupSpec(13,"80C38BE5","80C38BE8",0)),Map.entry("80C38BFA",new StartupSpec(14,"80C38BE5","80C38BEE",0)),
        Map.entry("80C38C02",new StartupSpec(15,"80C38BE5","80C38BFD",0)),Map.entry("80C38C08",new StartupSpec(16,"80C38BE5","80C38C05",0)),
        Map.entry("80C38C12",new StartupSpec(17,"80C38C0F","80C38C10",0)),Map.entry("80C38C1A",new StartupSpec(18,"80C38C14","80C38C19",0)),
        Map.entry("80C38C21",new StartupSpec(19,"80C38C1B","80C38C20",0)));
    private static final class Photo {
        final JsonObject row=new JsonObject();final ConcurrentLinkedQueue<String> callbacks=new ConcurrentLinkedQueue<>();
    }
    private static final Map<String,Method> READERS=new HashMap<>();
    private static final Map<String,Field> FIELDS=new HashMap<>();
    private static final Set<String> BODY_BONES=Set.of("torso","head","leftArm","rightArm","leftLeg","rightLeg");
    private static final Set<String> UPPER_BONES=Set.of("torso","head","leftArm","rightArm"),LEG_BONES=Set.of("leftLeg","rightLeg");
    private static final class Run {
        final String id;final long inventory;final JsonArray rows=new JsonArray(),hudFrames=new JsonArray();final List<String> failures=new ArrayList<>();
        final Map<String,Integer> counts=new TreeMap<>(),stored=new HashMap<>();
        final Map<String,Photo> photos=new LinkedHashMap<>();
        final Map<String,JsonObject> bankInputs=new LinkedHashMap<>();
        final Map<GuardianMotionClips.Clip,Map<String,float[]>> bodies=new IdentityHashMap<>();
        final Map<GuardianMotionClips.Clip,Map<String,Object>> bodySources=new IdentityHashMap<>();
        final Map<Long,com.atlanticpho.destiny2mod.network.GuardianActionPacket> startupAccepted=new LinkedHashMap<>();
        final JsonArray startupBirths=new JsonArray(),startupDraws=new JsonArray();
        final JsonArray currentBodyJoins=new JsonArray();final Set<String> currentBodyKeys=new HashSet<>();
        final Set<Integer> startupBirthWorks=new HashSet<>(),startupDrawWorks=new HashSet<>();
        final Set<String> startupBirthKeys=new HashSet<>(),startupDrawKeys=new HashSet<>();
        final Map<Object,Startup> startupGeometry=new IdentityHashMap<>();
        long startupFrame=-1,photoLastFrame=-1,photoStableSince=-1;int photoStableFrames;
        String photoState="";Vector3f photoCamera;float photoYaw,photoPitch;
        ArmCameraSample arm,left;long armFrame=-1,inputFrame=-1,bodyFrame=-1,solarFrame=-1,lastFrame=-1;int owner=-1;
        NativeSkillMeshRenderer.SolarWristDraw solar;boolean finished;
        long hudSerial=-1,paidParent;
        float maxRoot,maxGrip,maxBasis;String error;
        Run(String id,long inventory){this.id=id;this.inventory=inventory;}
    }
    private static final Map<String,Run> RUNS=new LinkedHashMap<>();
    private static final Map<String,Ref> FP=new HashMap<>();
    private static final Map<String,String> STARTUP_CPU_SHA=new HashMap<>();
    private static final Map<Integer,JsonObject> BANKS=new HashMap<>();
    private static Run active;private static Path output;private static String candidate,referencePin,setupError;private static int photoRequests;
    public static void configure(Path directory,String sha){
        configure(directory,sha,Path.of("E:/destiny2mod-workspace/research/runs/solar-super-feedback-20261025/continuation-20261026d/golden/golden-original-pose-reference.json"));
    }
    public static void configure(Path directory,String sha,Path originalReference){
        RUNS.clear();FP.clear();BANKS.clear();STARTUP_CPU_SHA.clear();active=null;setupError=null;photoRequests=0;candidate=sha;output=directory.resolve("golden-pose-source/receipt.json");
        try {
            byte[] reference=Files.readAllBytes(originalReference);referencePin=sha(reference);
            var external=JsonParser.parseString(new String(reference,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            if(!external.get("independent_of_installed_animation_samples").getAsBoolean())throw new IllegalArgumentException("No independent original bank reference");
            for(var value:external.getAsJsonArray("points")){var row=value.getAsJsonObject();int bank=row.get("bank").getAsInt();BANKS.putIfAbsent(bank,row.deepCopy());
                if(row.get("phase").getAsString().equals("ads"))BANKS.get(bank).add("original_ADS_reference_layers",row.get("ordered_layers").deepCopy());}
            var mc=Minecraft.getInstance();GoldenCameraEyeComparison.configure(mc);var held=json(mc,"native_skills/hunter/golden_gun/held.json");
            for(String cpu:STARTUP.values().stream().map(StartupSpec::cpu).distinct().toList())try(var in=mc.getResourceManager().open(net.minecraft.resources.ResourceLocation.parse("destiny2mod:native_skills/hunter_golden/activation_source/cpu/"+cpu.toLowerCase(Locale.ROOT)+".bin"))){STARTUP_CPU_SHA.put(cpu,sha(in.readAllBytes()));}
            for(var value:held.getAsJsonArray("states")){
                var state=value.getAsJsonObject();String source=state.get("source_clip").getAsString();
                String path="guardian_skill_sockets/native_245114_golden_fp_"+source.toLowerCase(Locale.ROOT)+".json";
                byte[] bytes;try(var in=mc.getResourceManager().open(net.minecraft.resources.ResourceLocation.parse("destiny2mod:"+path))){bytes=in.readAllBytes();}
                var curve=JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();var keys=new ArrayList<Key>();
                for(var entry:curve.getAsJsonArray("frames")){var a=entry.getAsJsonArray();keys.add(new Key(a.get(0).getAsFloat(),new Vector3f(a.get(1).getAsFloat(),a.get(2).getAsFloat(),a.get(3).getAsFloat()),new Quaternionf(a.get(4).getAsFloat(),a.get(5).getAsFloat(),a.get(6).getAsFloat(),a.get(7).getAsFloat())));}
                FP.put(source,new Ref(state.get("phase").getAsString(),state.get("source_end_ticks").getAsFloat(),state.get("loop_closure_ticks").getAsFloat(),state.get("source_loop_raw").getAsInt()==1,List.copyOf(keys),sha(bytes)));
            }
            if(FP.size()!=11||BANKS.size()!=10)throw new IllegalArgumentException("Changed admitted original source reference domain");
        }catch(Exception error){setupError=error.toString();}
    }
    public static void begin(String id,long inventory){
        active=null;if(inventory!=375052468L&&inventory!=375052469L)return;
        var run=new Run(id,inventory);if(RUNS.putIfAbsent(id,run)!=null)throw new IllegalStateException("Duplicate Golden source observation case");active=run;
        if(setupError!=null)fail(run,"source_reference_setup: "+setupError);
    }
    /** Normal receive RETURN only. It does not create or replay an action. */
    public static void delivered(Object packet){
        var run=active;var mc=Minecraft.getInstance();if(run==null||run.finished||mc.player==null)return;
        if(packet instanceof com.atlanticpho.destiny2mod.network.GuardianActionPacket p
            &&p.entityId()==mc.player.getId()&&p.action()==144&&p.instance()>0)run.startupAccepted.put(p.instance(),p);
        if(packet instanceof com.atlanticpho.destiny2mod.network.GuardianActionPacket p)
            GuardianMotionFeedbackSegment.goldenActualActionDelivered(p);
    }
    /** Original packer RETURN: actual CPU birth/update groups and actual raster
     * geometry objects. No collect, advance, source setter or pose call. */
    public static void packed(Object work,List<?> rasters){
        var run=active;var mc=Minecraft.getInstance();if(run==null||run.finished||mc.player==null||IrisShadowPass.active())return;
        try{
            Object source=read(read(work,"view"),"cast");
            if(source.getClass().getEnclosingClass()==null||!source.getClass().getEnclosingClass().getSimpleName().equals("NativeHunterGoldenActivationPresentation"))return;
            Object id=read(source,"identity");int owner=((Number)read(id,"owner")).intValue();long parent=((Number)read(id,"cast")).longValue();if(owner!=mc.player.getId())return;
            Object updated=read(work,"frame"),collected=read(updated,"collected"),definition=read(collected,"source");
            String particle=(String)read(definition,"tag");var spec=STARTUP.get(particle);if(spec==null)return;int index=spec.work();
            Object effect=read(collected,"effect"),request=null;
            for(Object entry:((Map<?,?>)field(field(source,"batch"),"entries")).values())if(field(entry,"effect")==effect){request=field(entry,"request");break;}
            if(request==null)return;int actualWork=((Number)read(request,"workIndex")).intValue();
            int sequence=((Number)read(read(request,"definition"),"sequence")).intValue();
            if(actualWork!=index||sequence!=0x80C38C62){fail(run,"new_startup_particle_did_not_join_own_original_Work");return;}
            String cpu=(String)((Map<?,?>)read(definition,"slots")).get(0),material=spec.material();byte[] cpuBytes=(byte[])read(read(collected,"cpuSource"),"originalSource");
            if(!Objects.equals(cpu,spec.cpu())||!Objects.equals(STARTUP_CPU_SHA.get(cpu),sha(cpuBytes))||Byte.toUnsignedInt(cpuBytes[0x154])!=spec.geometry()
                ||!material.equals(((Map<?,?>)read(definition,"slots")).get(24))){fail(run,"new_startup_particle_did_not_use_own_original_CPU_raster_geometry");return;}
            int births=0,records=0;for(Object group:(List<?>)read(updated,"groups")){births+=((Number)field(group,"newBirths")).intValue();records+=((List<?>)field(group,"records")).size();}
            int flags=((Number)field(effect,"flagsAC")).intValue(),handle=((Number)read(field(effect,"identity"),"poolHandle")).intValue();
            if((flags&(1<<19))!=0){fail(run,"new_original_CPU_particle_unexpectedly_uses_GPU_birth");return;}
            long frame=GuardianPoseSockets.frame();if(run.startupFrame!=frame){run.startupGeometry.clear();run.startupFrame=frame;}
            boolean accepted=run.startupAccepted.containsKey(parent);String view=mc.options.getCameraType().isFirstPerson()?"FP":"TP";
            String birthKey=parent+"/"+index+"/"+handle+"/"+view;
            if(accepted&&births>0&&records>0){run.startupBirthWorks.add(index);if(run.startupBirthKeys.add(birthKey)&&run.startupBirths.size()<24){
                var row=new JsonObject();row.addProperty("paid144",parent);row.addProperty("work",index);row.addProperty("particle",particle);row.addProperty("CPU",cpu);
                row.addProperty("frame",frame);row.addProperty("view",view);row.addProperty("pool_handle",handle);row.addProperty("actual_new_births",births);row.addProperty("actual_live_CPU_records",records);
                row.addProperty("actual_creation_flags",flags);row.addProperty("actual_original_geometry_mode",spec.geometry());row.addProperty("accepted144_joined",true);run.startupBirths.add(row);}}
            for(Object raster:rasters){Object geometry=read(raster,"geometry");if(geometry!=null)run.startupGeometry.put(geometry,new Startup(parent,index,particle,cpu,material,
                ((Number)read(raster,"sourcePass")).intValue(),handle,births,records,frame,view,flags,accepted));}
        }catch(Exception error){fail(run,"new_startup_actual_CPU_reader: "+error);}
    }
    /** Called only after a real draw returns; category22 preparation does not count. */
    public static void submitted(Object draw){
        var run=active;if(run==null||run.finished||IrisShadowPass.active())return;
        try{
            Object geometry=read(draw,"geometry");var origin=run.startupGeometry.get(geometry);
            if(origin==null||origin.frame()!=GuardianPoseSockets.frame()||!Set.of(7,8).contains(origin.sourcePass()))return;
            String material=(String)read(draw,"material");int count=((Number)read(geometry,"count")).intValue(),instances=((Number)read(geometry,"instances")).intValue();
            if(!origin.accepted()||!material.equals(origin.material())||count<=0||instances<=0||origin.records()<=0)return;
            run.startupDrawWorks.add(origin.work());String key=origin.parent()+"/"+origin.work()+"/"+origin.view();
            if(run.startupDrawKeys.add(key)&&run.startupDraws.size()<24){var row=new JsonObject();row.addProperty("paid144",origin.parent());row.addProperty("work",origin.work());
                row.addProperty("particle",origin.particle());row.addProperty("CPU",origin.cpu());row.addProperty("material",material);row.addProperty("source_pass",origin.sourcePass());
                row.addProperty("frame",origin.frame());row.addProperty("view",origin.view());row.addProperty("vertices",count);row.addProperty("instances",instances);
                row.addProperty("actual_CPU_records",origin.records());row.addProperty("pool_handle",origin.handle());row.addProperty("actual_geometry_object",System.identityHashCode(geometry));
                row.addProperty("accepted144_joined",true);run.startupDraws.add(row);}
        }catch(Exception error){fail(run,"new_startup_actual_raster_reader: "+error);}
    }
    private static boolean owned(){
        var mc=Minecraft.getInstance();if(active==null||active.finished||mc.player==null||mc.level==null||IrisShadowPass.active()||mc.getCameraEntity()!=mc.player)return false;
        var actual=NativeGuardianSuperMotion.goldenPresentation(mc.player,Float.NaN);
        return actual!=null&&actual.inventoryHash()==active.inventory;
    }
    /** Forward from the existing callback after its prior callback was retained. */
    public static void arm(ArmCameraSample sample){
        if(!owned()||!Minecraft.getInstance().options.getCameraType().isFirstPerson()||!FP.containsKey(sample.sourceClip()))return;
        long frame=GuardianPoseSockets.frame();if(active.armFrame!=frame){active.arm=null;active.left=null;active.armFrame=frame;}
        active.owner=Minecraft.getInstance().player.getId();if(sample.left())active.left=sample;else active.arm=sample;
    }
    /** Actual selected original cycle RETURN, before completed-body palm fitting. */
    public static void source(Player player,NativeGuardianGroundAssets.Cycle cycle,float time,Map<String,float[]> actual){
        if(!owned()||player!=Minecraft.getInstance().player||actual==null||!cycle.clip().startsWith("super_layered/solar_"+active.inventory+"_row_"))return;
        long frame=GuardianPoseSockets.frame();if(active.inputFrame!=frame){active.bankInputs.clear();active.inputFrame=frame;}
        int bank=Integer.parseInt(cycle.clip().substring(cycle.clip().lastIndexOf('_')+1));var reference=BANKS.get(bank);
        if(reference==null){if(bank!=1492)fail(active,"actual_original_bank_not_in_independent_reference_"+bank);return;}
        var row=new JsonObject();row.addProperty("actual_source_clip",cycle.clip());row.addProperty("actual_bank",bank);row.addProperty("actual_source_time",time);
        row.addProperty("original_source",reference.get("source").getAsString());row.addProperty("original_route",reference.get("route").getAsInt());row.add("original_selected_layers",reference.get("ordered_layers").deepCopy());
        if(reference.has("original_ADS_reference_layers"))row.add("original_ADS_reference_layers",reference.get("original_ADS_reference_layers").deepCopy());
        row.addProperty("original_stance",reference.get("stance").getAsString());row.addProperty("actual_crouching",player.isCrouching());
        row.addProperty("actual_view_pitch",player.getXRot());row.addProperty("actual_view_yaw",player.getYRot());
        row.addProperty("actual_displacement_blocks",Math.hypot(player.getX()-player.xo,player.getZ()-player.zo));
        row.addProperty("actual_source_map_object",System.identityHashCode(actual));
        row.addProperty("source_RETURN_is_not_final_draw",true);
        var channels=new JsonObject();for(String key:List.of("rightArm.rotation","rightArm.joint_rotation","leftArm.rotation","leftArm.joint_rotation","weapon.rotation","weapon.position","weapon.left_wrist_position"))if(actual.containsKey(key))channels.add(key,JSON.toJsonTree(actual.get(key)));
        row.add("actual_before_fit_channels",channels);active.bankInputs.put(cycle.clip()+"/"+time,row);
        if(!reference.get("stance").getAsString().equals(player.isCrouching()?"crouch":"stand"))fail(active,"actual_source_bank_stance_differs_from_owner");
    }
    /** Compatibility only: clip identity without its actual returned values is not a skin witness. */
    public static void body(AbstractClientPlayer player,GuardianMotionClips.Clip clip){}
    /** Forward the existing actual get3DTransform RETURN; do not sample the clip again. */
    public static void body(AbstractClientPlayer player,GuardianMotionClips.Clip clip,String bone,TransformType type,Vec3f result){
        if(!owned()||player!=Minecraft.getInstance().player||clip==null||type!=TransformType.ROTATION||!BODY_BONES.contains(bone)||result==null)return;
        float[] value={result.getX(),result.getY(),result.getZ()};for(float v:value)if(!Float.isFinite(v)){fail(active,"nonfinite_actual_Golden_skin_return_"+bone);return;}
        long frame=GuardianPoseSockets.frame();if(active.bodyFrame!=frame){active.bodies.clear();active.bodySources.clear();active.bodyFrame=frame;}
        active.bodies.computeIfAbsent(clip,k->new TreeMap<>()).put(bone,value);
        // Read the already committed source beside this real consumer RETURN.
        // A later prop/socket query may legitimately change the latest pose.
        var source=NativeGuardianSuperMotion.goldenLookSnapshot(player);
        var presentation=NativeGuardianSuperMotion.goldenPresentation(player,Float.NaN);
        if(presentation!=null&&sourceMatches(clip,source,frame,presentation.castId(),player.level()))
            active.bodySources.put(clip,Map.copyOf(source));
    }
    public static void solar(NativeSkillMeshRenderer.SolarWristDraw draw){
        if(!owned()||draw.ownerId()!=Minecraft.getInstance().player.getId()||draw.inventoryHash()!=375052468L||draw.frame()!=GuardianPoseSockets.frame())return;
        active.solar=draw;active.solarFrame=draw.frame();
    }
    public static void frame(){
        if(active!=null&&!active.finished)hud(active);
        if(!owned())return;var mc=Minecraft.getInstance();var run=active;long frame=GuardianPoseSockets.frame();if(run.lastFrame==frame)return;run.lastFrame=frame;
        var presentation=NativeGuardianSuperMotion.goldenPresentation(mc.player,Float.NaN);
        List<DrawData> draws;try{draws=actualDraws();}catch(Exception error){fail(run,"actual_draw_receipt_reader: "+error);return;}
        for(var draw:draws){
            var held=draw.held();if(held.frame()!=frame||held.level()!=mc.level||held.ownerId()!=mc.player.getId()||held.cast()!=presentation.castId()
                ||held.inventoryHash()!=375052468L||!draw.model().equals("80C3342C")||draw.submittedPasses()<=0||draw.transparent())continue;
            try{if(held.view()==NativeSkillMeshAssets.View.FP)fp(run,held,draw);else tp(run,held,draw);}catch(Exception error){fail(run,"actual_frame_join: "+error);}
        }
    }
    private static void hud(Run run){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;
        var state=NativeRoamingSuperClient.state(mc.player);
        if(state!=null&&state.inventoryHash()==run.inventory){
            if(run.paidParent==0)run.paidParent=state.castId();
            else if(run.paidParent!=state.castId())fail(run,"actual_HUD_parent_changed_inside_case");
        }
        var actual=NativeSuperReticleObserver.lastFrame();
        if(actual==null||actual.serial()==run.hudSerial||actual.worldFrame()!=GuardianPoseSockets.frame()||actual.entityId()!=mc.player.getId())return;
        run.hudSerial=actual.serial();String mode=null;
        boolean fp=mc.options.getCameraType().isFirstPerson(),aim=NativeHunterGoldenAim.aiming(mc.player);
        if(actual.inventory()==run.inventory&&actual.phase().equals("released")){
            boolean hide=fp&&aim;
            if(!actual.takeover()||actual.adsHidden()!=hide)fail(run,"actual_Golden_HUD_ADS_visibility_or_layer_ownership_mismatch");
            if(hide){
                mode="HUD/FP_ADS_hidden";
                if(actual.originalPrimitives()!=0||actual.drawCalls()!=0)fail(run,"hip_reticle_submitted_during_actual_FP_Golden_ADS");
            }else if(fp&&!aim){
                mode="HUD/FP_hip_draw";
                if(actual.originalPrimitives()<=0||actual.drawCalls()<=0)fail(run,"actual_FP_Golden_hip_reticle_not_restored");
            }
        }else if(run.paidParent>0&&state==null&&!actual.takeover()&&actual.phase().equals("equipped_weapon"))mode="HUD/exit";
        if(mode==null)return;count(run,mode);int saved=run.stored.getOrDefault(mode,0);
        if(saved>=3||run.hudFrames.size()>=12)return;run.stored.put(mode,saved+1);
        var row=new JsonObject();row.addProperty("mode",mode);row.addProperty("actual_frame",actual.worldFrame());row.addProperty("actual_serial",actual.serial());
        row.addProperty("actual_paid_parent",run.paidParent);row.addProperty("inventory",actual.inventory());row.addProperty("actual_first_person",fp);
        row.addProperty("actual_Golden_aiming",aim);row.addProperty("takeover",actual.takeover());row.addProperty("ads_hidden",actual.adsHidden());
        row.addProperty("original_primitives",actual.originalPrimitives());row.addProperty("actual_CUI_draw_calls",actual.drawCalls());run.hudFrames.add(row);
    }
    private static void fp(Run run,HeldData held,DrawData draw){
        if(run.armFrame!=held.frame()||run.arm==null||!held.bodyClip().endsWith(run.arm.sourceClip().toLowerCase(Locale.ROOT))||Math.abs(held.sourceTime()-run.arm.sourceTick())>.002)return;
        var arm=run.arm;var ref=FP.get(arm.sourceClip());if(ref==null)return;var socket=curve(ref,arm.sourceTick());
        float scale=arm.sourceToTargetScale();var source=arm.sourcePose();
        var upper=new Quaternionf(source.upper());var lower=new Quaternionf(upper).mul(source.elbow());
        var root=new Vector3f(source.shoulder()).mul(scale/16).add(upper.transform(new Vector3f(0,source.upperLength()*scale/16,0)))
            .add(lower.transform(new Vector3f(0,source.lowerLength()*scale/16,0))).add(lower.transform(new Vector3f(socket.p()).mul(scale)));
        var rotation=new Quaternionf(lower).mul(socket.q());
        var binding=NativeSkillMeshAssets.bindings().stream().filter(b->b.view()==NativeSkillMeshAssets.View.FP&&b.inventoryHash()==375052468L&&b.bodyClip().equals(held.bodyClip())).findFirst().orElseThrow();
        var expected=new Matrix4f(arm.parentToCamera()).translate(root).rotate(rotation).mul(binding.meshToLocator());
        var actual=new Matrix4f(held.worldView()).mul(held.heldLocalBlocksToWorldRelative());
        float rootError=expected.getTranslation(new Vector3f()).distance(actual.getTranslation(new Vector3f()));
        float basis=0;for(int c=0;c<3;c++)for(int r=0;r<3;r++)basis=Math.max(basis,Math.abs(expected.get(c,r)-actual.get(c,r)));
        var target=arm.targetPose();var tUpper=new Quaternionf(target.upper());var tLower=new Quaternionf(tUpper).mul(target.elbow());
        var palm=new Vector3f(target.shoulder()).div(16).add(tUpper.transform(new Vector3f(0,target.upperLength()/16,0))).add(tLower.transform(new Vector3f(0,target.lowerLength()*1.25f/16,0)));
        arm.parentToCamera().transformPosition(palm);
        var nativeGrip=NativeHunterGoldenSourceGrip.sourceSU();var point=new Vector3f(nativeGrip.y,-nativeGrip.z,-nativeGrip.x).mul(scale);actual.transformPosition(point);
        float gripError=palm.distance(point);run.maxRoot=Math.max(run.maxRoot,rootError);run.maxBasis=Math.max(run.maxBasis,basis);run.maxGrip=Math.max(run.maxGrip,gripError);
        if(rootError>.0002f||basis>.0002f||gripError>.0002f)fail(run,"actual_FP_original_root_or_two_segment_grip_mismatch");
        String key=ref.phase().startsWith("iron_sight")?ref.phase():ref.phase().equals("idle")||ref.phase().equals("fire")?"hip":"other_"+ref.phase();count(run,"FP/"+key);
        var row=base(held,draw);row.addProperty("phase",ref.phase());row.addProperty("source_clip",arm.sourceClip());row.addProperty("source_socket_sha256",ref.pin());row.addProperty("actual_arm_and_draw_same_frame",true);
        var eye=GoldenCameraEyeComparison.compare(arm.parentToCamera(),held.frame(),held.ownerId(),held.cast());row.add("actual_original_eye_comparison",eye);
        if(!eye.get("matched").getAsBoolean())fail(run,"actual_FP_original_iron_sight_eye_or_common_parent_mismatch");
        else count(run,eye.get("aiming").getAsBoolean()?"FP_eye/ADS":"FP_eye/hip");
        row.addProperty("source_root_error_blocks",rootError);row.addProperty("source_rotation_basis_error",basis);row.addProperty("actual_two_segment_palm_grip_error_blocks",gripError);
        row.add("source_expected_root_camera",xyz(expected.getTranslation(new Vector3f())));row.add("actual_root_camera",xyz(actual.getTranslation(new Vector3f())));
        row.addProperty("actual_left_arm_callback_same_frame",run.left!=null);row.addProperty("actual_geometry",arm.geometry());row.addProperty("display_segments",2);
        boolean aiming=NativeHunterGoldenAim.aiming(Minecraft.getInstance().player);row.addProperty("actual_Golden_aiming",aiming);
        boolean standingStill=photoPosture(row);row.addProperty("photo_phase_basis","actual_FP_palette_idle_or_iron_sight_idle; TP_layer47_is_not_an_FP_consumer");
        row.addProperty("observer_called_firstPerson_or_place",false);store(run,"FP/"+key,row);
        if(run.inventory==375052468L&&standingStill&&held.actionKind()==0&&rootError<=.0002f&&basis<=.0002f&&gripError<=.0002f){
            if(!aiming&&ref.phase().equals("idle"))photograph(run,"marksman-fp-hip",row);
            else if(aiming&&ref.phase().equals("iron_sight_idle"))photograph(run,"marksman-fp-ads",row);
        }
    }
    private static void tp(Run run,HeldData held,DrawData draw){
        currentBodyJoin(run,held,draw);
        if(run.inputFrame!=held.frame()||run.bankInputs.isEmpty()||run.solarFrame!=held.frame()||run.solar==null)return;
        var joined=skinJoin(run,held);var returns=joined==null?run.bodyFrame==held.frame()?run.bodies.get(run.solar.poseClip()):null:joined.returned();
        boolean skin=joined!=null;
        boolean moving=run.bankInputs.values().stream().anyMatch(v->v.get("actual_displacement_blocks").getAsDouble()>.005);
        boolean crouch=Minecraft.getInstance().player.isCrouching();String key=crouch?"crouch":moving?"moving":"normal";
        count(run,"TP/"+key);var row=base(held,draw);row.addProperty("mode",key);row.addProperty("actual_final_pose_object",System.identityHashCode(run.solar.poseClip()));
        row.addProperty("same_final_pose_actual_skin_consumer",skin);row.addProperty("actual_final_prop_consumer",true);
        row.addProperty("required_actual_skin_rotation_bones",BODY_BONES.size());row.addProperty("actual_same_final_pose_skin_rotation_bones",returns==null?0:returns.size());
        if(returns!=null)row.add("actual_skin_RETURN_rotation_radians",JSON.toJsonTree(returns));
        if(joined!=null)row.add("actual_skin_consumer_identity",joined.identity());
        row.add("actual_held_worldView_column_major",matrix(held.worldView()));row.add("actual_held_local_blocks_to_world_relative_column_major",matrix(held.heldLocalBlocksToWorldRelative()));
        row.add("actual_held_projection_column_major",matrix(held.projection()));
        row.add("actual_held_camera_origin_MC",JSON.toJsonTree(held.cameraOrigin()));
        row.addProperty("actual_projection_vertical_fov_degrees",Math.toDegrees(2*Math.atan(1/Math.abs(held.projection().m11()))));
        row.add("actual_third_person_camera_profile",JSON.toJsonTree(com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera.lastApplied()));
        row.add("actual_geometry_solver_CPU_cost_since_clear",JSON.toJsonTree(com.atlanticpho.destiny2mod.client.animation.NativeHunterGoldenPoseClearance.diagnosticCost()));
        row.add("actual_same_frame_upper_skin_surface_returns",GuardianMotionFeedbackSegment.currentGoldenSkinSurfaces());
        for(String marker:List.of("weapon.mc_golden_contact_translation_pixels","weapon.mc_golden_contact_shoulder_shift_pixels",
                "weapon.mc_golden_head_clearance","weapon.mc_golden_head_clearance_vertices"))
            if(run.solar.poseClip().tracks().containsKey(marker))row.add(marker,JSON.toJsonTree(run.solar.poseClip().tracks().get(marker)));
        row.add("actual_held_local_blocks_to_camera_column_major",matrix(new Matrix4f(held.worldView()).mul(held.heldLocalBlocksToWorldRelative())));
        row.add("actual_original_bank_inputs",JSON.toJsonTree(run.bankInputs.values()));row.addProperty("actual_view_pitch",Minecraft.getInstance().player.getXRot());
        var selected=NativeHunterGoldenHeldSource.diagnosticDraws().stream().filter(d->d.frame()==held.frame()&&d.owner()==held.ownerId()&&d.castId()==held.cast()
            &&!d.firstPerson()&&d.parts()>0&&Math.abs(d.sourceTime()-held.sourceTime())<.002).findFirst().orElse(null);
        boolean aiming=NativeHunterGoldenAim.aiming(Minecraft.getInstance().player);row.addProperty("actual_Golden_aiming",aiming);
        if(selected!=null){row.addProperty("actual_phase",selected.phase());row.addProperty("actual_palette_source_clip",selected.sourceClip());}
        boolean standingStill=photoPosture(row);var filter=committedAds(held);row.add("actual_committed_TP_ADS_filter",filter);
        var look=joined==null?Map.<String,Object>of():joined.source();
        float actualPitch=Minecraft.getInstance().player.getXRot();
        if(skin&&actualPitch< -15)count(run,"TP_view/up");if(skin&&actualPitch>15)count(run,"TP_view/down");
        boolean actualLook=skin&&run.solar.poseClip().tracks().containsKey("weapon.golden_look_contract")
            &&Boolean.TRUE.equals(look.get("consumed"))&&Boolean.TRUE.equals(look.get("original_control_rig_auxiliary_before_MC_mapping"))
            &&look.get("frame") instanceof Number lookFrame&&lookFrame.longValue()==held.frame()
            &&look.get("cast_id") instanceof Number lookCast&&lookCast.longValue()==held.cast()
            &&look.get("level_identity") instanceof Number lookLevel&&lookLevel.intValue()==System.identityHashCode(held.level());
        row.addProperty("original_look_stack_same_skin_and_prop_frame",actualLook);
        if(actualLook){
            row.add("actual_original_look_stack",JSON.toJsonTree(look));count(run,"TP_look/"+key);
            if(actualPitch< -15)count(run,"TP_look/up");if(actualPitch>15)count(run,"TP_look/down");
        }
        row.addProperty("native_up_down_actor_input_closed",false);row.addProperty("all_postures_passed",false);store(run,"TP/"+(actualPitch< -15?"up":actualPitch>15?"down":key),row);
        if(skin)count(run,"TP_skin/"+key);
        boolean committedBodyIdle=selected!=null&&selected.phase().equals("idle")&&actualLook
            &&filter.has("status")&&filter.get("status").getAsString().equals("actual_current_body_committed_layer47");
        boolean idleAdsProp=selected!=null&&(selected.phase().equals("iron_sight_idle")||committedBodyIdle);
        row.addProperty("photo_TP_ADS_phase_basis",committedBodyIdle?"actual_committed_layer47_with_actual_idle_prop":"actual_iron_sight_idle_prop");
        boolean photoReady=skin&&standingStill&&held.actionKind()==0&&idleAdsProp&&aiming
            &&filter.get("settled_for_photo").getAsBoolean()&&Minecraft.getInstance().options.getCameraType()==CameraType.THIRD_PERSON_BACK;
        if(stablePhotograph(run,photoReady,held.frame(),row)){
            String pitchKey=actualPitch< -45?"-up":actualPitch>45?"-down":"";
            photograph(run,(run.inventory==375052468L?"marksman-tp-ads":"deadshot-tp-ads")+pitchKey,row);
        }
    }
    /** Same actual completed skin/prop frame, including airborne routes that
     * do not enter the ground-cycle probe. No sampler or renderer is called. */
    private static void currentBodyJoin(Run run,HeldData held,DrawData draw){
        if(run.bodyFrame!=held.frame()||run.solarFrame!=held.frame()||run.solar==null)return;
        var joined=skinJoin(run,held);if(joined==null)return;var returns=joined.returned();var look=joined.source();
        if(!Boolean.TRUE.equals(look.get("consumed"))||!(look.get("frame") instanceof Number f)||f.longValue()!=held.frame()
            ||!(look.get("cast_id") instanceof Number cast)||cast.longValue()!=held.cast()
            ||!(look.get("level_identity") instanceof Number level)||level.intValue()!=System.identityHashCode(held.level()))return;
        int bank=((Number)look.get("bank")).intValue();boolean air=Set.of(86,372,480,393,850).contains(bank);
        Object action=look.get("independent_action");int actionId=action instanceof Map<?,?> a&&a.get("action") instanceof Number n?n.intValue():0;
        if(!air&&actionId==0&&bank!=1492)return;
        boolean marker=actionId==0||run.solar.poseClip().tracks().containsKey("weapon.golden_action_contract");
        if(!marker){fail(run,"original_Golden_action_contract_lost_before_actual_skin");return;}
        if(air)count(run,"current_body_air/"+bank);if(actionId!=0)count(run,"current_body_action/"+actionId);if(bank==1492)count(run,"current_body_sprint/1492");
        String key=bank+"/"+actionId;if(!run.currentBodyKeys.add(key)||run.currentBodyJoins.size()>=16)return;
        var row=base(held,draw);row.addProperty("bank",bank);row.addProperty("airborne",!Minecraft.getInstance().player.onGround());
        row.addProperty("same_final_pose_actual_skin_consumer",true);row.addProperty("skin_rotation_bones",returns.size());row.addProperty("source_action_contract_survived",marker);
        row.add("actual_skin_consumer_identity",joined.identity());
        row.add("actual_skin_RETURN_rotation_radians",JSON.toJsonTree(returns));row.add("actual_original_current_body",JSON.toJsonTree(look));run.currentBodyJoins.add(row);
    }
    /** Ground upper actions really consume four bones at layer110 and the
     * linked base's two legs at Gait. Require those actual RETURN objects and
     * the real GroundPose cache edge; unrelated six-bone counts cannot join. */
    private static SkinJoin skinJoin(Run run,HeldData held){
        if(run.bodyFrame!=held.frame()||run.solarFrame!=held.frame()||run.solar==null)return null;
        var upper=run.solar.poseClip();var returned=run.bodies.get(upper);var source=run.bodySources.get(upper);
        if(returned==null||source==null||!sourceMatches(upper,source,held.frame(),held.cast(),held.level()))return null;
        var proof=new JsonObject();proof.addProperty("frame",held.frame());proof.addProperty("owner",held.ownerId());proof.addProperty("paid_parent",held.cast());
        proof.addProperty("level_identity",System.identityHashCode(held.level()));proof.addProperty("actual_prop_pose_object",System.identityHashCode(upper));
        if(returned.keySet().containsAll(BODY_BONES)){
            proof.addProperty("path","same_completed_clip_six_bones");proof.addProperty("actual_upper_and_lower_same_clip",true);
            return new SkinJoin(returned,source,proof);
        }
        if(!returned.keySet().containsAll(UPPER_BONES)||!Minecraft.getInstance().player.onGround())return null;
        try{
            Object states=field(com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.class,"STATES");
            Object state=states instanceof Map<?,?> m?m.get(Minecraft.getInstance().player):null;
            var level=Minecraft.getInstance().player.level();
            if(state==null||level!=held.level()||!level.dimension().equals(field(state,"dimension"))||field(state,"composed")!=upper)return null;
            Object base=field(state,"actionBase");if(!(base instanceof GuardianMotionClips.Clip lower)||lower==upper)return null;
            var legs=run.bodies.get(lower);var lowerSource=run.bodySources.get(lower);
            if(legs==null||!legs.keySet().containsAll(LEG_BONES)||lowerSource==null
                ||!sourceMatches(lower,lowerSource,held.frame(),held.cast(),held.level())||!sameCommittedSource(source,lowerSource))return null;
            Object action=source.get("independent_action");if(!(action instanceof Map<?,?> a)
                ||!(a.get("instance") instanceof Number instance)||com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(Minecraft.getInstance().player)!=instance.longValue()
                ||!(a.get("clip") instanceof String clip)||field(state,"actionSource")!=GuardianMotionClips.get(clip)
                ||!sameNumber(a.get("time_ticks"),field(state,"actionTime"))||!sameNumber(a.get("weight"),field(state,"actionWeight")))return null;
            var effective=new TreeMap<String,float[]>();for(String bone:UPPER_BONES)effective.put(bone,returned.get(bone));for(String bone:LEG_BONES)effective.put(bone,legs.get(bone));
            proof.addProperty("path","actual_upper_four_plus_linked_base_two_legs");proof.addProperty("actual_upper_and_lower_same_clip",false);
            proof.addProperty("actual_base_leg_pose_object",System.identityHashCode(lower));proof.addProperty("actual_GroundPose_composed_is_prop_pose",true);
            proof.addProperty("actual_GroundPose_actionBase_is_leg_consumer",true);proof.addProperty("same_committed_native_source_input",true);
            proof.addProperty("actual_upper_bones",4);proof.addProperty("actual_lower_bones",2);proof.add("actual_action",JSON.toJsonTree(a));
            return new SkinJoin(effective,source,proof);
        }catch(Exception error){fail(run,"actual_Golden_ground_skin_identity_reader: "+error);return null;}
    }
    private static boolean sourceMatches(GuardianMotionClips.Clip clip,Map<String,Object> source,long frame,long cast,Object level){
        if(!Boolean.TRUE.equals(source.get("consumed"))||!(source.get("frame") instanceof Number f)||f.longValue()!=frame
            ||!(source.get("cast_id") instanceof Number c)||c.longValue()!=cast||!(source.get("level_identity") instanceof Number l)||l.intValue()!=System.identityHashCode(level))return false;
        var look=clip.tracks().get("weapon.golden_look_contract");
        if(look==null||look.size()!=1||look.getFirst().x()!=1||!sameNumber(look.getFirst().y(),source.get("bank")))return false;
        var marker=clip.tracks().get("weapon.golden_action_contract");Object action=source.get("independent_action");
        if(marker==null)return action==null;
        if(marker.size()!=1||!(action instanceof Map<?,?> a))return false;var v=marker.getFirst();
        return sameNumber(v.x(),a.get("action"))&&sameNumber(v.y(),a.get("time_ticks"))&&sameNumber(v.z(),a.get("weight"));
    }
    private static boolean sameNumber(Object a,Object b){return a instanceof Number x&&b instanceof Number y&&Double.compare(x.doubleValue(),y.doubleValue())==0;}
    private static boolean sameCommittedSource(Map<String,Object> a,Map<String,Object> b){
        for(String key:List.of("frame","cast_id","level_identity","clip","time_ticks","bank","source_frame","source_layers","input_clock","independent_action"))
            if(!Objects.equals(a.get(key),b.get(key)))return false;
        return true;
    }
    private static boolean photoPosture(JsonObject row){
        var player=Minecraft.getInstance().player;double dx=player.getX()-player.xo,dy=player.getY()-player.yo,dz=player.getZ()-player.zo;
        double displacement=Math.sqrt(dx*dx+dy*dy+dz*dz);boolean eligible=player.onGround()&&!player.isCrouching()&&!player.isSprinting()&&displacement<.005;
        row.addProperty("actual_grounded",player.onGround());row.addProperty("actual_crouching",player.isCrouching());row.addProperty("actual_sprinting",player.isSprinting());
        row.addProperty("actual_xyz_displacement_blocks",displacement);row.addProperty("photo_standing_still",eligible);return eligible;
    }
    private static boolean stablePhotograph(Run run,boolean eligible,long frame,JsonObject row){
        var mc=Minecraft.getInstance();var camera=mc.gameRenderer.getMainCamera();var p=camera.getPosition();
        var point=new Vector3f((float)p.x,(float)p.y,(float)p.z);float yaw=camera.getYRot(),pitch=camera.getXRot();
        String state=mc.options.getCameraType()+"/"+mc.options.keyUse.isDown()+"/"+mc.options.keyAttack.isDown()+"/"+mc.options.keyUp.isDown()+"/"+mc.options.keyDown.isDown()+"/"+mc.options.keyLeft.isDown()+"/"+mc.options.keyRight.isDown()+"/"+mc.options.keyShift.isDown();
        boolean stable=eligible&&state.equals(run.photoState)&&run.photoCamera!=null&&run.photoCamera.distanceSquared(point)<1e-8f
            &&Math.abs(yaw-run.photoYaw)<.001f&&Math.abs(pitch-run.photoPitch)<.001f&&frame==run.photoLastFrame+1;
        if(!stable){run.photoStableFrames=0;run.photoStableSince=mc.level.getGameTime();}
        if(eligible)run.photoStableFrames++;run.photoLastFrame=frame;run.photoState=state;run.photoCamera=point;run.photoYaw=yaw;run.photoPitch=pitch;
        row.addProperty("actual_stable_camera_input_frames",run.photoStableFrames);row.addProperty("actual_stable_camera_input_ticks",mc.level.getGameTime()-run.photoStableSince);
        return eligible&&run.photoStableFrames>=16&&mc.level.getGameTime()-run.photoStableSince>=6;
    }
    /** Inspect only committed consumer fields. Never evaluate the original parameter program. */
    private static JsonObject committedAds(HeldData held){
        var row=new JsonObject();row.addProperty("zero_proven",false);row.addProperty("at_source_end_within_join_precision",false);row.addProperty("settled_for_photo",false);row.addProperty("photo_phase_and_weight_minimum",.99f);row.addProperty("parameter_evaluation_requested",false);
        try{
            var look=NativeGuardianSuperMotion.goldenLookSnapshot(Minecraft.getInstance().player);
            if(Boolean.TRUE.equals(look.get("consumed"))){
                var facts=JSON.toJsonTree(look).getAsJsonObject();row.add("actual_current_body_consumer",facts);
                double now=Minecraft.getInstance().level.getGameTime()+(double)Math.clamp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false),0,1);
                boolean owned=facts.get("cast_id").getAsLong()==held.cast()&&facts.get("frame").getAsLong()==held.frame()
                    &&facts.get("level_identity").getAsInt()==System.identityHashCode(held.level())
                    &&Math.abs(facts.get("input_clock").getAsDouble()-now)<.002;
                float time=facts.get("ADS_layer_time_ticks").getAsFloat(),end=facts.get("ADS_layer_end_ticks").getAsFloat(),weight=facts.get("ADS_layer_weight").getAsFloat();
                row.addProperty("zero_proven",owned&&time==0&&weight==0);
                row.addProperty("at_source_end_within_join_precision",owned&&end>0&&Math.abs(end-time)<.002&&weight>0);
                row.addProperty("settled_for_photo",owned&&settledForPhoto(time,end,weight));
                row.addProperty("status",owned?"actual_current_body_committed_layer47":"unproven_or_stale_current_body");return row;
            }
            var type=Class.forName("com.atlanticpho.destiny2mod.client.animation.NativeHunterGoldenMotion",false,NativeHunterGoldenHeldSource.class.getClassLoader());
            var state=((Map<?,?>)field(type,"STATES")).get(Minecraft.getInstance().player);
            if(state==null){row.addProperty("status","no_actual_TP_ADS_consumer_state");return row;}
            long cast=((Number)field(state,"cast")).longValue();double updated=((Number)field(state,"updated")).doubleValue();
            float time=((Number)field(state,"time")).floatValue(),weight=((Number)field(state,"weight")).floatValue(),end=((Number)field(type,"end")).floatValue();
            var mc=Minecraft.getInstance();double now=mc.level.getGameTime()+(double)Math.clamp(mc.getTimer().getGameTimeDeltaPartialTick(false),0,1);
            boolean sameOwner=field(state,"level")==held.level()&&cast==held.cast(),fresh=Double.isFinite(updated)&&Math.abs(updated-now)<.002;
            boolean finite=Float.isFinite(time)&&Float.isFinite(weight)&&Float.isFinite(end)&&end>0;
            row.addProperty("actual_cast",cast);row.addProperty("actual_committed_clock",updated);row.addProperty("actual_render_clock",now);row.addProperty("same_level_and_cast",sameOwner);row.addProperty("same_render_clock_within_join_precision",fresh);
            row.addProperty("actual_source_time",time);row.addProperty("actual_source_weight",weight);row.addProperty("actual_source_end",end);
            row.addProperty("zero_proven",sameOwner&&fresh&&finite&&time==0&&weight==0);
            row.addProperty("at_source_end_within_join_precision",sameOwner&&fresh&&finite&&Math.abs(end-time)<.002&&weight>0);
            row.addProperty("settled_for_photo",sameOwner&&fresh&&settledForPhoto(time,end,weight));
            row.addProperty("join_precision_ticks",.002);row.addProperty("status",sameOwner&&fresh&&finite?"actual_committed_consumer_state":"unproven_or_stale_consumer_state");
        }catch(Exception error){row.addProperty("status","readonly_state_unavailable");row.addProperty("error",error.toString());}
        return row;
    }
    /** Image eligibility only: the native half-life approaches its endpoint.
     * Numerical endpoint precision remains a separate unchanged diagnostic. */
    private static boolean settledForPhoto(float time,float end,float weight){
        return Float.isFinite(time)&&Float.isFinite(end)&&Float.isFinite(weight)&&end>0&&time>=.99f*end&&weight>=.99f;
    }
    private static void photograph(Run run,String key,JsonObject actualJoin){
        // FP eye/HUD pictures already belong to R42. This batch spends its
        // image budget on the changed original third-person body only.
        if(key.startsWith("marksman-fp-")||run.photos.containsKey(key)||photoRequests>=6)return;
        var mc=Minecraft.getInstance();var photo=new Photo();run.photos.put(key,photo);photoRequests++;
        var file=output.getParent().resolve("screenshots/"+key+".png");
        photo.row.addProperty("status","requested_after_actual_source_draw_join");photo.row.addProperty("requested",true);photo.row.addProperty("file",file.toString());
        photo.row.addProperty("actual_frame",GuardianPoseSockets.frame());photo.row.addProperty("actual_tick",mc.level.getGameTime());
        photo.row.addProperty("camera",mc.options.getCameraType().name());photo.row.addProperty("viewport_width",mc.getMainRenderTarget().width);photo.row.addProperty("viewport_height",mc.getMainRenderTarget().height);
        photo.row.add("actual_same_frame_source_draw_join",actualJoin.deepCopy());photo.row.addProperty("actual_frame_Post_callback",true);
        photo.row.addProperty("extra_draw_requested",false);photo.row.addProperty("pose_or_view_changed",false);photo.row.addProperty("retry_for_missing_image",false);photo.row.addProperty("visual_acceptance",false);
        try {
            Files.createDirectories(output.getParent());
            Screenshot.grab(output.getParent().toFile(),file.getFileName().toString(),mc.getMainRenderTarget(),message->{
                photo.callbacks.add(message.getString());
                mc.execute(()->{photoResult(photo);try{persist();}catch(Exception error){fail(run,"photo_async_receipt: "+error);}});
            });
        }catch(Exception error){photo.row.addProperty("status","write_request_failed");photo.row.addProperty("request_error",error.toString());}
    }
    private static void photoResult(Photo photo){
        JsonArray messages=photo.row.has("actual_write_callbacks")?photo.row.getAsJsonArray("actual_write_callbacks"):new JsonArray();String value;
        while((value=photo.callbacks.poll())!=null)messages.add(value);if(!messages.isEmpty())photo.row.add("actual_write_callbacks",messages);
        if(!photo.row.has("file"))return;
        try{var file=Path.of(photo.row.get("file").getAsString());boolean exists=Files.isRegularFile(file);long bytes=exists?Files.size(file):0;
            boolean written=exists&&bytes>0&&!messages.isEmpty();photo.row.addProperty("file_exists",exists);photo.row.addProperty("file_bytes",bytes);photo.row.addProperty("write_observed",written);
            if(written)photo.row.addProperty("status","written_from_actual_frame_join");
        }catch(Exception error){photo.row.addProperty("write_observed",false);photo.row.addProperty("write_error",error.toString());}
    }
    private static Key curve(Ref ref,float time){
        Key a=ref.keys().getFirst(),b=a;float f=0;
        if(time>ref.end()&&ref.loop()&&ref.closure()>0){a=ref.keys().getLast();b=ref.keys().getFirst();f=Math.clamp((time-ref.end())/ref.closure(),0,1);}
        else if(time>a.time())for(int i=1;i<ref.keys().size();i++){b=ref.keys().get(i);a=ref.keys().get(i-1);if(time<=b.time()){f=Math.clamp((time-a.time())/(b.time()-a.time()),0,1);break;}}
        return new Key(time,new Vector3f(a.p()).lerp(b.p(),f),new Quaternionf(a.q()).slerp(b.q(),f));
    }
    private static Object read(Object record,String name)throws Exception{
        var type=record instanceof Class<?> c?c:record.getClass();String key=type.getName()+"#"+name;
        var method=READERS.get(key);if(method==null){method=type.getDeclaredMethod(name);method.setAccessible(true);READERS.put(key,method);}
        return method.invoke(record instanceof Class<?>?null:record);
    }
    private static Object field(Object object,String name)throws Exception{
        var type=object instanceof Class<?> c?c:object.getClass();String key=type.getName()+"#"+name;
        var field=FIELDS.get(key);if(field==null){field=type.getDeclaredField(name);field.setAccessible(true);FIELDS.put(key,field);}return field.get(object instanceof Class<?>?null:object);
    }
    private static List<DrawData> actualDraws()throws Exception{
        var type=Class.forName("com.atlanticpho.destiny2mod.client.render.NativeSkillHeldSourceCapture",false,NativeHunterGoldenHeldSource.class.getClassLoader());
        var result=new ArrayList<DrawData>();
        for(var draw:(List<?>)read(type,"diagnosticDraws")){
            Object h=read(draw,"held");
            var held=new HeldData(((Number)read(h,"ownerId")).intValue(),((Number)read(h,"inventoryHash")).longValue(),((Number)read(h,"cast")).longValue(),
                ((Number)read(h,"actionKind")).intValue(),((Number)read(h,"sourceTime")).floatValue(),(String)read(h,"bodyClip"),(NativeSkillMeshAssets.View)read(h,"view"),
                new Matrix4f((Matrix4f)read(h,"heldLocalBlocksToWorldRelative")),new Matrix4f((Matrix4f)read(h,"worldView")),
                new Matrix4f((Matrix4f)read(h,"projection")),(net.minecraft.world.phys.Vec3)read(h,"cameraOrigin"),
                ((Number)read(h,"frame")).longValue(),read(h,"level"));
            result.add(new DrawData(held,(String)read(draw,"model"),((Number)read(draw,"submittedPasses")).intValue(),(Boolean)read(draw,"transparent")));
        }
        return result;
    }
    private static JsonObject base(HeldData held,DrawData draw){var r=new JsonObject();r.addProperty("frame",held.frame());r.addProperty("owner",held.ownerId());r.addProperty("cast",held.cast());r.addProperty("view",held.view().name());r.addProperty("source_tick",held.sourceTime());r.addProperty("actual_action",held.actionKind());r.addProperty("actual_model",draw.model());r.addProperty("actual_submitted_passes",draw.submittedPasses());r.addProperty("actual_completed_mesh_submission",true);return r;}
    private static void count(Run run,String key){run.counts.merge(key,1,Integer::sum);}
    private static void store(Run run,String key,JsonObject row){int n=run.stored.getOrDefault(key,0);if(n>=4||run.rows.size()>=40)return;run.stored.put(key,n+1);run.rows.add(row);}
    private static void fail(Run run,String error){if(run.failures.size()<16&&!run.failures.contains(error))run.failures.add(error);}
    public static JsonObject finish(String id){
        var run=RUNS.get(id);if(run==null)return new JsonObject();
        if(!run.finished){for(String key:List.of("FP/hip","FP/iron_sight_idle","FP/iron_sight_fire","FP_eye/ADS","FP_eye/hip","TP/normal","TP/crouch","TP/moving","TP_skin/normal","TP_skin/crouch","TP_skin/moving","HUD/FP_ADS_hidden","HUD/FP_hip_draw","HUD/exit"))if(run.counts.getOrDefault(key,0)==0)fail(run,"missing_actual_join_"+key);
            for(String key:List.of("TP_look/normal","TP_look/crouch","TP_look/moving","TP_look/up","TP_look/down"))if(run.counts.getOrDefault(key,0)==0)fail(run,"missing_original_current_body_join_"+key);
            for(String key:List.of("current_body_action/186","current_body_action/187","current_body_action/188","current_body_air/372","current_body_sprint/1492"))if(run.counts.getOrDefault(key,0)==0)fail(run,"missing_original_current_body_join_"+key);
            if(run.inventory==375052468L)for(String key:List.of("marksman-fp-hip","marksman-fp-ads")){
                var photo=new Photo();photo.row.addProperty("status","referenced_from_preserved_R42");photo.row.addProperty("requested",false);photo.row.addProperty("retry_for_missing_image",false);run.photos.put(key,photo);
            }
            for(String key:List.of(run.inventory==375052468L?"marksman-tp-ads":"deadshot-tp-ads"))if(!run.photos.containsKey(key)){
                var photo=new Photo();photo.row.addProperty("status","not_covered");photo.row.addProperty("requested",false);photo.row.addProperty("reason","standing_static_idle_actual_source_skin_draw_window_or_committed_TP_ADS_filter_not_proven");photo.row.addProperty("retry_for_missing_image",false);run.photos.put(key,photo);}
            for(int work:List.of(2,10,13,14,15,16,17,18,19)){if(!run.startupBirthWorks.contains(work))fail(run,"new_original_startup_work_"+work+"_actual_CPU_birth_missing");
                if(!run.startupDrawWorks.contains(work))fail(run,"new_original_startup_work_"+work+"_actual_colour_raster_missing");}
            run.finished=true;}
        var result=summary(run);try{persist();}catch(Exception error){fail(run,"persist: "+error);result=summary(run);}return result;
    }
    private static JsonObject summary(Run run){var r=new JsonObject();r.addProperty("inventory",run.inventory);r.addProperty("finished",run.finished);r.add("actual_joins",JSON.toJsonTree(run.counts));r.addProperty("maximum_FP_original_root_error_blocks",run.maxRoot);r.addProperty("maximum_FP_rotation_basis_error",run.maxBasis);r.addProperty("maximum_FP_palm_grip_error_blocks",run.maxGrip);r.add("failures",JSON.toJsonTree(run.failures));r.add("frames",run.rows);r.add("actual_HUD_frames",run.hudFrames);r.add("actual_current_body_air_and_action_joins",run.currentBodyJoins);r.add("new_startup_actual_CPU_births",run.startupBirths);r.add("new_startup_actual_colour_rasters",run.startupDraws);r.addProperty("both_views_required_to_draw",false);var photos=new JsonObject();run.photos.forEach((k,v)->{photoResult(v);photos.add(k,v.row.deepCopy());});r.add("photos",photos);r.addProperty("visual_acceptance",false);r.addProperty("all_postures_passed",false);r.addProperty("native_up_down_input_closed",false);return r;}
    private static void persist()throws Exception{var r=new JsonObject();r.addProperty("candidate_sha256",candidate);r.addProperty("independent_original_TP_reference_sha256",referencePin);r.addProperty("observer_requested_pose_or_draw",false);r.addProperty("screenshot_limit",2);r.addProperty("FP_photos_referenced_from_R42",true);r.addProperty("actual_screenshot_requests",photoRequests);var runs=new JsonObject();RUNS.forEach((k,v)->runs.add(k,summary(v)));r.add("cases",runs);Files.createDirectories(output.getParent());Files.writeString(output,JSON.toJson(r)+"\n");}
    private static JsonObject json(Minecraft mc,String path)throws Exception{try(var r=mc.getResourceManager().openAsReader(net.minecraft.resources.ResourceLocation.parse("destiny2mod:"+path))){return JsonParser.parseReader(r).getAsJsonObject();}}
    private static JsonElement xyz(Vector3f p){return JSON.toJsonTree(new float[]{p.x,p.y,p.z});}
    private static JsonElement matrix(Matrix4f value){return JSON.toJsonTree(value.get(new float[16]));}
    private static String sha(byte[] data)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));}
    private NativeGoldenPoseSourceObserver(){}
}
