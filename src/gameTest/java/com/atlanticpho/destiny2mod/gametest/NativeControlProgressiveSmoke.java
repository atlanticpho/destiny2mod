package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.animation.statemachine.*;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.io.StringReader;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Review bundle injection exists only in this gameTest class. All input,
 * accepted-shot dispatch, control composition/FK and rendering are production. */
final class NativeControlProgressiveSmoke {
    static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    static final JsonArray results=new JsonArray();
    static List<String> weapons;static Path stageDirectory;static int index=-1,age,stage=-1,totalTicks;
    static String slug;static JsonObject row,bundle;static JsonArray ledger;
    static NativeSourceStateMachine machine;static NativeProgressiveController controller,oldController,preController;
    static long shotsBase,adsBase,sourceErrors,frameStart,oldFrameCount,preFrames,preEvaluations,maxFrameEvaluations;
    static double sourcePitchBase,playerPitchBase,peakAim,parameterMin,parameterMax;
    static int posed,renderFrames,halfFrames,adsFrames,hipFrames,onceFrames,period;
    static boolean tracking,failed,hasProgressive;static long latestShots;
    static boolean randomReview;static long randomCalls,randomHalfShots,observedShots,halfShotBase;
    static final Set<String> actionParameters=new HashSet<>();
    static Consumer<BedrockGunModel> previousProbe;
    static final Consumer<RenderFrameEvent.Pre> before=event->{
        var mc=Minecraft.getInstance();mc.mouseHandler.releaseMouse();posed=0;
        preController=machine==null?null:machine.progressiveController();preFrames=preController==null?0:preController.inputFrames();
        preEvaluations=preController==null?0:preController.poseEvaluations();
    };
    static final Consumer<RenderFrameEvent.Post> after=event->frame(Minecraft.getInstance());

    static void require(boolean condition,String message){
        if(condition)return;
        if(!failed&&row!=null){failed=true;row.addProperty("passed",false);row.addProperty("failure",message);row.addProperty("stage",stage);row.addProperty("age",age);results.add(row);save(Minecraft.getInstance());}
        throw new AssertionError(slug+": "+message);
    }
    static JsonObject read(Path path){try{return JsonParser.parseString(Files.readString(path)).getAsJsonObject();}catch(Exception e){throw new IllegalStateException(path.toString(),e);}}
    static boolean previousRandomClientPassed(String weapon){
        Path path=stageDirectory.getParent().getParent().resolve("control-progressive-client-v3-random.json");
        try{for(var item:JsonParser.parseString(Files.readString(path)).getAsJsonArray()){
            var result=item.getAsJsonObject();if(result.get("weapon").getAsString().equals(weapon)&&result.get("passed").getAsBoolean()
                &&result.get("confirmed_shots").getAsLong()==result.get("random_calls").getAsLong())return true;
        }}catch(Exception e){throw new IllegalStateException("Missing completed prior random client evidence",e);}return false;
    }
    static void save(Minecraft mc){try{Files.writeString(mc.gameDirectory.toPath().resolve("native-control-progressive.json"),GSON.toJson(results));}catch(Exception e){throw new IllegalStateException(e);}}
    static NativeSourceStateMachine current(Minecraft mc){
        var sm=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
        require(sm instanceof NativeSourceStateMachine,"Wrong production state machine");return (NativeSourceStateMachine)sm;
    }
    static float scope(){return ((GunAnimationStateContext)machine.getContext()).getAimingProgress();}
    static void rendered(BedrockGunModel model){
        if(previousProbe!=null)previousProbe.accept(model);
        if(!tracking||failed)return;var mc=Minecraft.getInstance();
        if(IGun.getIGunOrNull(mc.player.getMainHandItem())==null)return;
        require(model==TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getGunModel(),"Pose probe uses a foreign held model");
        for(String name:model.getIndexBones().keySet()){
            var part=model.getNode(name);require(part!=null,"Missing source bone "+name);
            for(float v:new float[]{part.x,part.y,part.z,part.offsetX,part.offsetY,part.offsetZ,part.xRot,part.yRot,part.zRot,part.xScale,part.yScale,part.zScale,
                    part.additionalQuaternion.x,part.additionalQuaternion.y,part.additionalQuaternion.z,part.additionalQuaternion.w})
                require(Float.isFinite(v),"Nonfinite actual rendered FK bone "+name);
        }
        posed++;
    }
    static void frame(Minecraft mc){
        if(!tracking||failed||mc.player==null)return;
        double applied=LocalPlayerRecoil.appliedPitchDegrees-sourcePitchBase;
        double actual=mc.player.getXRot()-playerPitchBase;
        require(Math.abs(actual-applied)<.002,"Progressive model playback changed gameplay camera aim: residual="+(actual-applied));
        require(LocalPlayerRecoil.angularFailures==sourceErrors,"Original angular solver fell back");
        peakAim=Math.max(peakAim,Math.abs(actual));
        var now=machine.progressiveController();
        if(now==null||stage==6||stage==7||stage==9||posed==0)return;
        if(now==preController){require(now.inputFrames()-preFrames==1,"Original live inputs updated other than once in displayed frame: "+(now.inputFrames()-preFrames));onceFrames++;}
        long evaluations=now==preController?now.poseEvaluations()-preEvaluations:now.poseEvaluations();maxFrameEvaluations=Math.max(maxFrameEvaluations,evaluations);
        controller=now;renderFrames++;
        require(now.confirmedShots()==LocalPlayerRecoil.angularShots-shotsBase,"Confirmed source shots differ from actual angular shot dispatch");
        float aim=scope();require(Float.isFinite(aim),"Nonfinite source scope input");
        if(randomReview){
            require(randomCalls==now.confirmedShots(),"Authored random event must consume MC RNG exactly once per confirmed shot: "+randomCalls+"/"+now.confirmedShots());
            if(now.confirmedShots()>observedShots&&aim>.001&&aim<.999)randomHalfShots+=now.confirmedShots()-observedShots;
            observedShots=now.confirmedShots();
        }
        if(aim<=.001)hipFrames++;else if(aim>=.999)adsFrames++;else halfFrames++;
        var parameters=new JsonObject();
        // Before the first source event, the original random channel does not
        // exist. Idle does not request the fire-only consumers: preserve that
        // lazy read boundary instead of forcing an invented fallback here.
        if(!randomReview||randomCalls>0)for(var key:bundle.getAsJsonObject("provenance").getAsJsonArray("required_parameters")){
            if(actionParameters.contains(key.getAsString()))continue; // Player's per-action phase context owns these reads.
            float value=now.parameter(key.getAsString());require(Float.isFinite(value),"Nonfinite original live parameter "+key);
            parameters.addProperty(key.getAsString(),value);
        }
        if(hasProgressive){float firing=now.parameter("1:28");parameterMin=Math.min(parameterMin,firing);parameterMax=Math.max(parameterMax,firing);}
        var sample=new JsonObject();sample.addProperty("stage",stage);sample.addProperty("age",age);sample.addProperty("scope",aim);
        sample.addProperty("input_frames",now.inputFrames());sample.addProperty("confirmed_shots",now.confirmedShots());sample.addProperty("angular_shots",LocalPlayerRecoil.angularShots-shotsBase);
        sample.addProperty("source_pose_evaluations",evaluations);
        if(randomReview)sample.addProperty("random_calls",randomCalls);
        sample.addProperty("pitch_delta",actual);sample.addProperty("source_pitch_delta",applied);sample.add("parameters",parameters);ledger.add(sample);
        // Fast ADS can finish between 20 Hz input ticks. Invoke the same real
        // player shoot operator during a measured rendered transition, instead
        // of pretending a shot made after the transition was a half-ADS shot.
        if(randomReview&&stage==11&&aim>.001&&aim<.6){
            var result=IClientPlayerGunOperator.fromLocalPlayer(mc.player).shoot();
            if(result==com.atlanticpho.destiny2mod.api.entity.ShootResult.SUCCESS){halfShotBase=LocalPlayerRecoil.angularShots-shotsBase;row.addProperty("partial_ads_trigger_scope",aim);nextStage(12);}
        }
    }
    static void install(Minecraft mc)throws Exception{
        machine=current(mc);var profile=NativeFirePoseBlendSmoke.profile(mc,slug);
        bundle=read(stageDirectory.resolve(slug+".json"));require(bundle.get("schema").getAsInt()==2,"Expected original control bundle");
        // Fresh exports may mix guns with and without owned random writers.
        // Per-gun evidence decides whether to exercise the event/RNG contract.
        randomReview=bundle.has("random_inputs");
        actionParameters.clear();if(bundle.has("action_inputs"))for(var item:bundle.getAsJsonArray("action_inputs")){
            var input=item.getAsJsonObject();require(input.has("action")&&input.has("clip")&&input.getAsJsonArray("values").size()>0,"Incomplete action-scoped input");
            actionParameters.add(input.get("parameter").getAsString());
        }
        row.addProperty("action_scoped_parameter_count",actionParameters.size());
        hasProgressive=false;for(var p:bundle.getAsJsonArray("plans"))if(!p.getAsJsonObject().getAsJsonArray("layers").isEmpty())hasProgressive=true;
        row.addProperty("source_progressive_layer_present",hasProgressive);
        require(!bundle.get("runtime_enabled").getAsBoolean(),"Review test must not hide an already-enabled production profile");
        require(bundle.getAsJsonObject("provenance").get("weapon").getAsString().equals(slug),"Foreign source bundle");
        if(randomReview){
            require(bundle.has("random_inputs"),"Random review lacks original event bindings");
            Map<String,Set<String>> eventWriters=new HashMap<>();
            for(var item:bundle.getAsJsonObject("random_inputs").getAsJsonArray("bindings")){
                var binding=item.getAsJsonObject();var sequence=binding.getAsJsonObject("sequence");
                require(binding.get("frame").getAsInt()==0&&binding.get("normalized_time").getAsFloat()==0,"Random fire review includes a nonzero event marker");
                String identity=sequence.get("component").getAsString()+":"+sequence.get("sha256").getAsString()+":"+sequence.get("channel").getAsString()+":0";
                eventWriters.computeIfAbsent(binding.get("clip").getAsString().toUpperCase(Locale.ROOT),ignored->new HashSet<>()).add(identity);
            }
            Set<String> shared=new HashSet<>();int firingPlans=0,hipPlans=0,adsPlans=0;var writerBranches=new JsonArray();
            for(var item:bundle.getAsJsonArray("plans")){
                var plan=item.getAsJsonObject();String action=plan.get("action").getAsString();if(!action.equals("fire")&&!action.equals("iron_sight_fire"))continue;
                var writers=eventWriters.getOrDefault(plan.get("base_clip").getAsString().toUpperCase(Locale.ROOT),Set.of());
                require(action.equals("fire")?writers.size()==1:writers.size()<=1,"Source fire choice has an ambiguous frame-zero random writer");
                var branch=new JsonObject();branch.addProperty("action",action);branch.addProperty("clip",plan.get("base_clip").getAsString());branch.addProperty("writers",writers.size());writerBranches.add(branch);
                if(action.equals("fire"))hipPlans++;else adsPlans++;shared.addAll(writers);firingPlans++;
            }
            require(hipPlans>0&&adsPlans>0&&shared.size()==1,"Actual shot HIP+ADS alternatives do not resolve one deduplicated original random writer");
            row.add("random_source_event_branches",writerBranches);
            row.addProperty("random_firing_plan_choices",firingPlans);row.addProperty("random_writers_per_shot",1);
        }
        for(var e:bundle.getAsJsonArray("clips")){
            var clip=e.getAsJsonObject();var location=ResourceLocation.parse(clip.get("resource").getAsString());
            try(var stream=mc.getResourceManager().getResource(location).orElseThrow().open()){
                String actual=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(stream.readAllBytes()));
                require(clip.has("resource_sha256"),"Packed source resource lacks the owned payload SHA");
                String expected=clip.get("resource_sha256").getAsString();
                require(actual.equals(expected),"Loaded control resource SHA differs from staged source: "+clip.get("tag"));
            }
        }
        var enabled=bundle.deepCopy();enabled.addProperty("runtime_enabled",true);profile.add("source_progressive",enabled);
        if(machine.isInitialized())machine.exit();
        var field=NativeSourceStateMachine.class.getDeclaredField("profile");field.setAccessible(true);field.set(machine,new NativeSourceProfile(new StringReader(profile.toString())));
        machine.initialize();
        row.addProperty("review_bundle_only",true);row.addProperty("bundle_sha256",HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(stageDirectory.resolve(slug+".json")))));
        var stack=mc.player.getMainHandItem();var data=GunDataAccess.gunData(stack).orElseThrow();var gun=IGun.getIGunOrNull(stack);
        long interval=data.getShootInterval(mc.player,gun.getFireMode(stack));
        long charge=data.getChargeTrigger()==null?0:data.getChargeTrigger().duration(stack);
        period=Math.max(12,(int)Math.ceil(Math.max(interval,charge)/50.)+5);row.addProperty("trigger_hold_period_ticks",period);
    }
    static void pulse(Minecraft mc){mc.options.keyAttack.setDown(age%period!=period-1);}
    static void refill(Minecraft mc){
        var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var stack=p.getMainHandItem();
            if(IGun.getIGunOrNull(stack)!=null){stack.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(stack));p.inventoryMenu.broadcastChanges();}});
    }
    static void nextStage(int next){stage=next;age=0;}
    static void tick(Minecraft mc)throws Exception{
        mc.mouseHandler.releaseMouse();mc.options.bobView().set(false);
        if(weapons==null){
            stageDirectory=Path.of(System.getProperty("destiny2mod.sourceControlStage"));Path reportPath=stageDirectory.resolve("report.json");
            if(!Files.exists(reportPath))reportPath=stageDirectory.getParent().resolve("report.json");var report=read(reportPath);randomReview=report.has("admitted");
            weapons=new ArrayList<>();for(var e:report.getAsJsonArray("weapons")){var r=e.getAsJsonObject();String status=r.get("status").getAsString();
                if(status.equals(randomReview?"staged_random_fire":"staged"))weapons.add(r.get("weapon").getAsString());
                else require(randomReview&&(status.equals("not_admitted")||status.equals("already_covered_state_input_route")&&previousRandomClientPassed(r.get("weapon").getAsString())),"Source inventory contains an unresolved weapon: "+r.get("weapon"));}
            int expected=randomReview?report.get("admitted").getAsInt():report.getAsJsonArray("weapons").size();
            require(weapons.size()==expected&&new HashSet<>(weapons).size()==weapons.size(),"Source inventory contains missing or duplicated weapons");
            long installed=mc.getResourceManager().listResources("native",id->id.getNamespace().equals("destiny2_gunpack")&&id.getPath().endsWith("_inventory.json")).size();
            require(!weapons.isEmpty()&&weapons.size()<=installed,"Invalid staged original control inventory");
            for(String weapon:weapons)require(ModRegistry.GENERATED_GUNS.containsKey(weapon)||weapon.equals("mountaintop"),"Unregistered staged weapon "+weapon);
            save(mc);
            previousProbe=FirstPersonRenderGunEvent.posedModelProbe;FirstPersonRenderGunEvent.posedModelProbe=NativeControlProgressiveSmoke::rendered;
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class,before);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class,after);
        }
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(index<0||stage==9){
            tracking=false;mc.options.keyAttack.setDown(false);op.aim(false);
            if(index>=0){row.addProperty("passed",true);results.add(row);save(mc);Destiny2Mod.LOGGER.info("[NativeControlProgressive] PASS {} shots={} rendered={}",slug,latestShots,renderFrames);}
            if(++index>=weapons.size()){
                FirstPersonRenderGunEvent.posedModelProbe=previousProbe;net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(before);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(after);
                Destiny2Mod.LOGGER.info("[NativeControlProgressive] COMPLETE all {}",results.size());mc.stop();return;
            }
            slug=weapons.get(index);machine=null;controller=null;oldController=null;totalTicks=0;failed=false;stage=-1;age=0;
            row=new JsonObject();row.addProperty("weapon",slug);ledger=new JsonArray();row.add("frames",ledger);
            var uuid=mc.player.getUUID();String id=slug;mc.player.getInventory().selected=0;
            mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var stack=new ItemStack(id.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(id).value());
                stack.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(stack));p.getInventory().selected=0;p.getInventory().setItem(0,stack);p.getInventory().setItem(1,ItemStack.EMPTY);p.inventoryMenu.broadcastChanges();});return;
        }
        age++;require(++totalTicks<600,"Weapon smoke exceeded 30-second bound");
        var held=IGun.getIGunOrNull(mc.player.getMainHandItem());
        if(stage==-1){if(held==null||!held.getGunId(mc.player.getMainHandItem()).getPath().equals(slug)||age<30)return;install(mc);nextStage(0);return;}
        if(stage==0&&age>=20){
            controller=machine.progressiveController();require(controller!=null,"Staged source controller not instantiated");require(controller.confirmedShots()==0,"New gun inherited previous confirmed shots");
            randomCalls=randomHalfShots=observedShots=0;
            if(randomReview){
                var sessionField=NativeProgressiveController.class.getDeclaredField("session");sessionField.setAccessible(true);var session=sessionField.get(controller);
                var randomField=NativeAnimationInputSession.class.getDeclaredField("random");randomField.setAccessible(true);var original=(DoubleSupplier)randomField.get(session);
                randomField.set(session,(DoubleSupplier)()->{randomCalls++;return original.getAsDouble();});
            }
            mc.player.setXRot(0);mc.player.xRotO=0;playerPitchBase=0;sourcePitchBase=LocalPlayerRecoil.appliedPitchDegrees;shotsBase=LocalPlayerRecoil.angularShots;sourceErrors=LocalPlayerRecoil.angularFailures;
            renderFrames=halfFrames=adsFrames=hipFrames=onceFrames=0;maxFrameEvaluations=0;parameterMin=Double.POSITIVE_INFINITY;parameterMax=Double.NEGATIVE_INFINITY;peakAim=0;tracking=true;nextStage(1);return;
        }
        if(stage>=1&&stage<=4){pulse(mc);if(age%20==0)refill(mc);}
        long shots=LocalPlayerRecoil.angularShots-shotsBase;
        if(stage==1&&age>=8&&shots>=2){row.addProperty("hip_shots",shots);
            if(randomReview){mc.options.keyAttack.setDown(false);nextStage(10);}else{op.aim(true);nextStage(2);}}
        else if(stage==10&&age>=period+2){op.aim(true);nextStage(11);}
        else if(stage==12&&shots>halfShotBase){nextStage(2);}
        else if(stage==2&&scope()>=.999f&&age>=6){adsBase=shots;nextStage(3);}
        else if(stage==3&&age>=8&&shots-adsBase>=2){row.addProperty("ads_shots",shots-adsBase);op.aim(false);nextStage(4);}
        else if(stage==4&&age>=10){mc.options.keyAttack.setDown(false);nextStage(5);}
        else if(stage==5&&age>=20){
            latestShots=shots;require(controller.confirmedShots()==shots,"Actual shots lost from source input");
            require(hipFrames>5&&adsFrames>5&&halfFrames>0,"Missing actual hip/ADS/continuous transition poses");
            if(hasProgressive)require(parameterMax>parameterMin,"Original firing parameter never changed");require(onceFrames>30,"Insufficient once-per-frame input checks");require(peakAim>.001,"Model animation erased actual angular recoil");
            require(controller.poseEvaluations()>0,"Actual renderer never called source control/FK sampler");row.addProperty("maximum_pose_evaluations_per_frame",maxFrameEvaluations);
            if(randomReview){require(randomHalfShots>0,"No actual confirmed shot occurred during partial ADS");require(randomCalls==shots,"Final random event count differs from shots");row.addProperty("random_calls",randomCalls);row.addProperty("random_half_ads_shots",randomHalfShots);}
            row.addProperty("confirmed_shots",shots);row.addProperty("hip_frames",hipFrames);row.addProperty("ads_frames",adsFrames);row.addProperty("half_frames",halfFrames);row.addProperty("once_per_render_checks",onceFrames);row.addProperty("peak_camera_degrees",peakAim);
            oldController=controller;mc.player.getInventory().selected=1;nextStage(6);
        } else if(stage==6){
            if(age==10)oldFrameCount=oldController.inputFrames();
            if(age>=20){require(oldController.inputFrames()==oldFrameCount,"Holstered source input continued ticking");mc.player.getInventory().selected=0;nextStage(7);}
        } else if(stage==7&&age>=20){
            var fresh=current(mc).progressiveController();require(fresh!=null&&fresh!=oldController&&fresh.confirmedShots()==0,"Switch did not reset original firing state");
            row.addProperty("switch_cleared",true);nextStage(9);
        }
    }
}
