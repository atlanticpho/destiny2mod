package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import com.mojang.blaze3d.platform.NativeImage;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Full production profiles: full A -> omit one nonopaque material B -> full C.
 * Only a bit-identical A/C scene permits attributing A/B pixels to that material.
 * Clock/pose controls are test-only. No source constants, shaders or assets change.
 */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceDscMaterialClientSmoke {
    private record Weapon(String slug,String name,boolean ads,boolean fullSwordEnergy){
        Weapon(String slug,String name,boolean ads){this(slug,name,ads,false);}
        boolean bodyGlow(){return slug.equals("weapon_3366545721");}
        String testState(){return ads?"ads":bodyGlow()?"hip-bodyglow"+(fullSwordEnergy?"-full-energy":""):"hip";}
    }
    private static final boolean TARGETED=Boolean.getBoolean("destiny2mod.dscMaterialTargetedStates");
    private static final Weapon[] TARGETED_WEAPONS={
        new Weapon("weapon_2990047042","Succession HIP",false),new Weapon("weapon_3281285075","Posterity HIP",false),
        new Weapon("weapon_3366545721","Bequest",false),new Weapon("weapon_3366545721","Bequest full energy",false,true)};
    private static final Weapon[] BASELINE_WEAPONS={
        new Weapon("weapon_4248569242","Heritage",true),new Weapon("weapon_2990047042","Succession",true),
        new Weapon("weapon_3281285075","Posterity",true),new Weapon("weapon_4230965989","Commemoration",true),
        new Weapon("weapon_3366545721","Bequest",false),new Weapon("weapon_1392919471","Trustee control",true)};
    private static final Weapon[] WEAPONS=TARGETED?TARGETED_WEAPONS:BASELINE_WEAPONS;
    private static final Path OUTPUT=Path.of("E:/destiny2mod-workspace/research/runs/weapon-followup-20261007/"+
        (TARGETED?"dsc-material-targeted-runtime":"dsc-material-runtime"));
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final JsonArray weapons=new JsonArray(),contributions=new JsonArray();
    private static final JsonArray stackReplacements=new JsonArray();
    private static int index,stage,ticks,startup,materialIndex,frameWait,transitionFrames;
    private static int sourceWarmupFrames,serverFreezeFrames,clockTraceFrames,stableServerFreezeFrames;
    private static long lastServerFreezeTime;
    private static boolean freezeRequested;
    private static JsonArray swordClockTrace=new JsonArray();
    private static JsonObject lastLiveSwordClock,freezeSwordClock;
    private static final long FIXTURE_TIMEOUT_NANOS=600_000_000_000L,PROGRESS_TIMEOUT_NANOS=120_000_000_000L;
    private static long fixtureStarted,progressAt;
    private static String progressKey;
    private static boolean finished,failed;
    private static volatile boolean prepared,equipped,serverFrozen;
    private static volatile String expectedInstance;
    private static volatile boolean serverSwordInitialized;
    private static volatile double serverSwordCapacity;
    private static volatile String serverSwordError;
    private static NativeLensRenderer.Profile profile;
    private static NativeLensRenderer.Layer[] original;
    private static List<String> targets=List.of();
    private static Map<String,Integer> sourcePartFlags=Map.of();
    private static ItemStack stack=ItemStack.EMPTY;
    private static String pending,material;
    private static long drawsBefore,depthBefore,frozenGameTime,shellBefore;
    private static float frozenPartial;
    private static boolean renderClockFrozen,previousTimerPaused,timerModified;
    private static Field pausedField,pausedPartialField;
    private static NativeImage fullA,withoutB;
    private static JsonObject fullEvidence,withoutEvidence,currentWeapon;

    private static boolean active(){return !finished&&!failed&&Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"dsc_material".equals(System.getProperty("destiny2mod.sourceSmokeScope",""));}
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static void abortFixture(){
        failed=true;pending=null;renderClockFrozen=false;restoreTimer();
        if(profile!=null&&original!=null)profile.layers=original;
        if(fullA!=null){fullA.close();fullA=null;}if(withoutB!=null){withoutB.close();withoutB=null;}
        var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();
        if(server!=null)server.execute(()->{server.tickRateManager().setFrozen(false);serverFrozen=false;});
    }
    private static void watchdog(){
        long now=System.nanoTime();if(fixtureStarted==0){fixtureStarted=now;progressAt=now;}
        // Render events continue even when the test deliberately prevents game ticks.
        String key=index+":"+stage+":"+materialIndex+":"+prepared+":"+equipped+":"+stack.isEmpty()+":"+serverFrozen+":"+pending;
        if(!key.equals(progressKey)){progressKey=key;progressAt=now;}
        if(now-fixtureStarted<FIXTURE_TIMEOUT_NANOS&&now-progressAt<PROGRESS_TIMEOUT_NANOS)return;
        var failure=new JsonObject();failure.addProperty("reason",now-fixtureStarted>=FIXTURE_TIMEOUT_NANOS?"whole_fixture_timeout":"no_stage_progress_timeout");
        failure.addProperty("elapsed_seconds",(now-fixtureStarted)/1e9);failure.addProperty("without_progress_seconds",(now-progressAt)/1e9);
        failure.addProperty("weapon_index",index);failure.addProperty("stage",stage);failure.addProperty("material",material);failure.addProperty("pending",pending);
        failure.addProperty("game_ticks_in_stage",ticks);failure.addProperty("probe_render_frames",frameWait);failure.addProperty("transition_render_frames",transitionFrames);
        failure.addProperty("server_frozen",serverFrozen);failure.addProperty("render_clock_frozen",renderClockFrozen);
        failure.addProperty("last_probe_pixels",NativeLensRenderer.lastProbePixels);failure.addProperty("rendered_meshes",NativeLensRenderer.renderedMeshes-drawsBefore);
        try{Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("dsc-fixture-timeout.json"),JSON.toJson(failure));}
        catch(java.io.IOException e){Destiny2Mod.LOGGER.error("Cannot write DSC timeout evidence",e);}
        abortFixture();throw new AssertionError("DSC fixture stopped without completing: "+failure);
    }
    @SubscribeEvent public static void hideHud(net.neoforged.neoforge.client.event.RenderGuiEvent.Pre event){
        // Keep hideGui=false so Iris still draws the real first-person hand.
        if(active())event.setCanceled(true);
    }
    private static NativeLensRenderer.Profile loadedProfile(String slug){
        try{var method=NativeLensRenderer.class.getDeclaredMethod("profile",ResourceLocation.class);method.setAccessible(true);
            return (NativeLensRenderer.Profile)method.invoke(null,ResourceLocation.parse("destiny2_gunpack:"+slug));
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot inspect actual DSC profile",e);}
    }
    private static void pausePose(){
        var machine=TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine();
        if(machine.getContext()==null)return;
        for(int track:machine.getContext().getTrackArray()){
            var runner=machine.getAnimationController().getAnimation(track);
            while(runner!=null){runner.pause();runner=runner.getTransitionTo();}
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void beforeFrame(RenderFrameEvent.Pre event){
        if(!active())return;watchdog();if(!stack.isEmpty())refreshActualStack(Minecraft.getInstance(),"before_render_frame");if(!renderClockFrozen)return;
        holdTimer(Minecraft.getInstance());
    }
    private static void holdTimer(Minecraft mc){
        var timer=mc.getTimer();
        check(timer instanceof DeltaTracker.Timer,"Unexpected actual render clock");
        try{
            if(pausedField==null){pausedField=DeltaTracker.Timer.class.getDeclaredField("paused");pausedField.setAccessible(true);
                pausedPartialField=DeltaTracker.Timer.class.getDeclaredField("pausedDeltaTickResidual");pausedPartialField.setAccessible(true);}
            if(!timerModified)previousTimerPaused=pausedField.getBoolean(timer);
            ((DeltaTracker.Timer)timer).updatePauseState(true);pausedPartialField.setFloat(timer,frozenPartial);timerModified=true;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot hold actual render interpolation for scene identity",e);}
    }
    private static void restoreTimer(){
        if(timerModified){((DeltaTracker.Timer)Minecraft.getInstance().getTimer()).updatePauseState(previousTimerPaused);timerModified=false;}
    }
    private static void request(String part){
        pending="body-dsc-"+WEAPONS[index].slug+"-"+WEAPONS[index].testState()+"-"+material+"-"+part;
        try{
            var screenshots=Minecraft.getInstance().gameDirectory.toPath().resolve("screenshots");
            for(String suffix:List.of("-before.png","-after.png")){
                Files.deleteIfExists(screenshots.resolve("lens-"+pending+suffix));Files.deleteIfExists(OUTPUT.resolve(pending+suffix));
            }
        }catch(java.io.IOException e){throw new IllegalStateException("Cannot clear this probe's stale images",e);}
        NativeLensRenderer.lastProbePixels=-1;drawsBefore=NativeLensRenderer.renderedMeshes;
        shellBefore=com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.configuredEmissionDraws();
        depthBefore=NativeLensRenderer.passedDepthSamples;frameWait=0;NativeLensRenderer.requestPixelProbe(pending);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void afterFrame(RenderFrameEvent.Post event){
        if(!active())return;
        try{
            watchdog();
            var mc=Minecraft.getInstance();
            if(!stack.isEmpty()&&WEAPONS[index].bodyGlow())recordSwordClock(mc,renderClockFrozen?"frozen_render_post":"live_render_post",false);
            if(TARGETED&&!renderClockFrozen&&freezeRequested){
                if(WEAPONS[index].fullSwordEnergy&&sourceWarmupFrames<3)return;
                // Freeze the clock that this real rendered frame already consumed.
                // Do not first freeze level time and let the unpaused partial loop.
                frozenGameTime=mc.level.getGameTime();frozenPartial=mc.getTimer().getGameTimeDeltaPartialTick(true);
                if(WEAPONS[index].bodyGlow()){
                    freezeSwordClock=recordSwordClock(mc,"last_live_frame_before_freeze",true);
                    check(freezeSwordClock.get("held_tick_matches_render_clock").getAsBoolean(),"Cannot freeze a sword frame whose held tick differs from its actual rendered clock");
                    check(freezeSwordClock.get("held_stack_is_current_main_hand").getAsBoolean(),"Cannot freeze an obsolete sword held state");
                }
                renderClockFrozen=true;holdTimer(mc);freezeRequested=false;serverFreezeFrames=0;stableServerFreezeFrames=0;lastServerFreezeTime=frozenGameTime;stage=2;
                mc.getSingleplayerServer().execute(()->{mc.getSingleplayerServer().tickRateManager().setFrozen(true);serverFrozen=true;});
                return;
            }
            if(TARGETED&&renderClockFrozen&&stage==2&&pending==null){
                check(++serverFreezeFrames<=120,"Actual server/client freeze acknowledgement did not arrive within120 rendered frames");
                long current=mc.level.getGameTime();
                if(current<frozenGameTime)sceneClockFailure(mc,"Client source clock rewound while awaiting the real freeze acknowledgement");
                // Final server time synchronization may still advance the client
                // before its tick manager actually stops running game elements.
                frozenGameTime=current;
                if(!serverFrozen||!mc.level.tickRateManager().isFrozen()||mc.level.tickRateManager().runsNormally()){
                    stableServerFreezeFrames=0;lastServerFreezeTime=current;return;
                }
                stableServerFreezeFrames=current==lastServerFreezeTime?stableServerFreezeFrames+1:0;lastServerFreezeTime=current;
                if(stableServerFreezeFrames<24)return;
                if(WEAPONS[index].bodyGlow())recordSwordClock(mc,"server_freeze_acknowledged",true);
                material=targets.get(materialIndex);profile.layers=original;request("full-A");stage=3;return;
            }
            if(pending==null){advanceFrozenStage(mc);return;}
            if(++frameWait<2)return;
            long consumed=NativeLensRenderer.renderedMeshes-drawsBefore;
            // Succession HIP also leaves only its source ADS-only scope layer.
            // Check original view flags/gain before accepting an empty native pass.
            // Record the actual final framebuffer without pretending a GPU probe ran.
            boolean emptyExcludedPass=stage==5&&!nativePassExpected();
            if(emptyExcludedPass)check(consumed==0&&NativeLensRenderer.lastProbePixels<0,"Source view-filtered excluded pass unexpectedly rendered");
            if(!emptyExcludedPass&&(NativeLensRenderer.lastProbePixels<0||consumed<=0)){
                if(frameWait>120){
                    var failure=new JsonObject();failure.addProperty("label",pending);failure.addProperty("waited_render_frames",frameWait);
                    failure.addProperty("rendered_meshes",consumed);failure.addProperty("last_probe_pixels",NativeLensRenderer.lastProbePixels);
                    Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("dsc-probe-timeout.json"),JSON.toJson(failure));
                    throw new AssertionError("DSC actual renderer never consumed the requested material pass: "+failure);
                }
                return;
            }
            Files.createDirectories(OUTPUT);
            if(mc.level.getGameTime()!=frozenGameTime)sceneClockFailure(mc,"Scene tick changed during material attribution");
            check(Float.floatToRawIntBits(mc.getTimer().getGameTimeDeltaPartialTick(true))==Float.floatToRawIntBits(frozenPartial),"Shader partial clock changed");
            var evidence=new JsonObject();evidence.addProperty("label",pending);
            evidence.addProperty("empty_excluded_native_pass",emptyExcludedPass);
            evidence.addProperty("rendered_meshes",NativeLensRenderer.renderedMeshes-drawsBefore);
            evidence.addProperty("global_final_pass_changed_pixels",NativeLensRenderer.lastProbePixels);
            evidence.addProperty("global_depth_samples",NativeLensRenderer.passedDepthSamples-depthBefore);
            evidence.addProperty("waited_render_frames",frameWait);evidence.addProperty("frozen_progress_driver","RenderFrameEvent.Post");
            evidence.addProperty("game_time",frozenGameTime);evidence.addProperty("render_partial",frozenPartial);
            evidence.addProperty("test_state",WEAPONS[index].testState());
            evidence.addProperty("rounds",stack.getOrDefault(ModDataComponents.GUN_AMMO.get(),0));
            evidence.addProperty("aim",IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(1));
            evidence.addProperty("complete_profile",profile.layers==original);evidence.add("renderer_material_depth",materialDepth(mc,pending));
            var shell=new JsonObject();long uploads=com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.configuredEmissionDraws()-shellBefore;
            shell.addProperty("actual_dynamic_emission_uploads",uploads);
            if(uploads>0){
                shell.addProperty("snapshot_rounds",com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.lastEmissionRounds());
                shell.addProperty("snapshot_ads",com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.lastEmissionAim());
                shell.addProperty("snapshot_first_person",com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.lastEmissionFirstPerson());
                shell.add("original_expression_rgb_uploads",JSON.toJsonTree(com.atlanticpho.destiny2mod.client.render.NativeGearViewColor.lastEmissionColors()));
            }
            shell.addProperty("iris_early_fallback",com.atlanticpho.destiny2mod.client.render.MeshShaders.isIrisShaderPackInUse());
            evidence.add("shell_mrt_emission",shell);
            if(WEAPONS[index].bodyGlow())evidence.add("sword_material_inputs",swordMaterialInputs(mc,!emptyExcludedPass&&consumed>0));
            var image=Screenshot.takeScreenshot(mc.getMainRenderTarget());image.writeToFile(OUTPUT.resolve(pending+"-final.png"));
            for(String suffix:List.of("-before.png","-after.png")){
                var from=mc.gameDirectory.toPath().resolve("screenshots/lens-"+pending+suffix);
                if(Files.exists(from))Files.copy(from,OUTPUT.resolve(pending+suffix),StandardCopyOption.REPLACE_EXISTING);
            }
            if(stage==3){fullA=image;fullEvidence=evidence;stage=4;}
            else if(stage==5){withoutB=image;withoutEvidence=evidence;stage=6;}
            else if(stage==7){
                var a=fullA;var b=withoutB;fullA=null;withoutB=null;
                try(image;a;b){check(a!=null&&b!=null,"DSC A/B images missing");analyse(a,b,image,evidence);}stage=8;
            }
            else {image.close();throw new AssertionError("Unexpected DSC capture stage "+stage);}
            pending=null;ticks=0;transitionFrames=0;
        }catch(Exception|AssertionError e){abortFixture();if(e instanceof AssertionError assertion)throw assertion;
            throw new IllegalStateException("Cannot record DSC material contribution",e);}
        finally{if(!TARGETED||!renderClockFrozen)restoreTimer();}
    }
    private static boolean nativePassExpected(){
        int aim=WEAPONS[index].ads?1000:0;
        for(var layer:profile.layers)if(layer.ads_gain[aim]>0)for(String bone:layer.bones)
            if(com.atlanticpho.destiny2mod.client.render.NativePartVisibility.visible(sourcePartFlags.get(bone),true,WEAPONS[index].ads))return true;
        return false;
    }
    private static void sceneClockFailure(Minecraft mc,String reason)throws java.io.IOException{
        var failure=new JsonObject();failure.addProperty("reason",reason);failure.addProperty("pending",pending);failure.addProperty("stage",stage);
        failure.addProperty("expected_game_time",frozenGameTime);failure.addProperty("actual_game_time",mc.level.getGameTime());
        failure.addProperty("frozen_partial",frozenPartial);failure.addProperty("actual_partial",mc.getTimer().getGameTimeDeltaPartialTick(true));
        failure.addProperty("client_tick_manager_is_frozen",mc.level.tickRateManager().isFrozen());
        failure.addProperty("client_tick_manager_runs_normally",mc.level.tickRateManager().runsNormally());
        failure.addProperty("server_frozen",serverFrozen);failure.addProperty("freeze_wait_frames",serverFreezeFrames);
        failure.addProperty("stable_ack_frames",stableServerFreezeFrames);if(freezeSwordClock!=null)failure.add("last_live_sword_clock",freezeSwordClock);
        Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("dsc-scene-clock-failure.json"),JSON.toJson(failure));
        throw new AssertionError(reason+": "+failure);
    }
    private record HeldClock(ItemStack stack,long tick,Map<String,float[]> values){}
    private static HeldClock heldClock(Minecraft mc)throws ReflectiveOperationException{
        var field=com.atlanticpho.destiny2mod.client.render.NativeObjectChannels.class.getDeclaredField("HELD");field.setAccessible(true);
        var held=((Map<?,?>)field.get(null)).get(mc.player);if(held==null)return null;
        var stackField=held.getClass().getDeclaredField("stack");stackField.setAccessible(true);
        var tickField=held.getClass().getDeclaredField("tick");tickField.setAccessible(true);
        var valuesField=held.getClass().getDeclaredField("values");valuesField.setAccessible(true);
        @SuppressWarnings("unchecked") var values=(Map<String,float[]>)valuesField.get(held);
        var copy=new HashMap<String,float[]>();for(var e:values.entrySet())copy.put(e.getKey(),e.getValue().clone());
        return new HeldClock((ItemStack)stackField.get(held),tickField.getLong(held),copy);
    }
    private static JsonObject recordSwordClock(Minecraft mc,String where,boolean force)throws Exception{
        var held=heldClock(mc);var row=new JsonObject();float partial=mc.getTimer().getGameTimeDeltaPartialTick(true);
        // Keep the exact production Java expression, including long+float rounding.
        long renderTick=(long)Math.floor((mc.level.getGameTime()+partial)/20.0*60);
        row.addProperty("where",where);row.addProperty("test_state",WEAPONS[index].testState());row.addProperty("stage",stage);
        row.addProperty("game_time",mc.level.getGameTime());row.addProperty("render_partial",partial);row.addProperty("source_render_tick60",renderTick);
        row.addProperty("render_clock_frozen",renderClockFrozen);row.addProperty("server_frozen",serverFrozen);
        row.addProperty("client_tick_manager_is_frozen",mc.level.tickRateManager().isFrozen());row.addProperty("client_tick_manager_runs_normally",mc.level.tickRateManager().runsNormally());
        row.addProperty("client_energy_fraction",com.atlanticpho.destiny2mod.client.input.SourceSwordInput.energyFraction(mc.player,mc.player.getMainHandItem()));
        boolean same=held!=null&&held.stack==mc.player.getMainHandItem();row.addProperty("held_stack_is_current_main_hand",same);
        row.addProperty("held_tick_matches_render_clock",held!=null&&held.tick==renderTick);
        row.addProperty("current_stack_identity",System.identityHashCode(mc.player.getMainHandItem()));
        row.addProperty("current_weapon_uid",com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mc.player.getMainHandItem()));
        float gate=0;
        if(held!=null){
            row.addProperty("held_tick60",held.tick);row.addProperty("render_tick_minus_held_tick",renderTick-held.tick);
            row.addProperty("held_stack_identity",System.identityHashCode(held.stack));
            row.addProperty("held_weapon_uid",com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(held.stack));
            var channels=new JsonObject();for(String key:List.of("6A1C27EE","2814F006","D28DE980","0F148B54"))
                if(held.values.containsKey(key))channels.add(key,JSON.toJsonTree(held.values.get(key)));
            row.add("actual_source_channels",channels);if(held.values.containsKey("0F148B54"))gate=held.values.get("0F148B54")[0];
        }
        if(!renderClockFrozen){
            lastLiveSwordClock=row.deepCopy();
            sourceWarmupFrames=same&&held.tick==renderTick&&gate>=.999f?sourceWarmupFrames+1:0;
        }
        row.addProperty("actual_gate_stable_live_frames",sourceWarmupFrames);
        swordClockTrace.add(row);while(swordClockTrace.size()>400)swordClockTrace.remove(0);
        if(force||++clockTraceFrames%5==0){Files.createDirectories(OUTPUT);
            Files.writeString(OUTPUT.resolve("dsc-sword-clock-"+WEAPONS[index].testState()+".json"),JSON.toJson(swordClockTrace));
        }
        return row;
    }
    private static JsonObject stackIdentity(Minecraft mc,ItemStack value){
        var row=new JsonObject();row.addProperty("java_identity",System.identityHashCode(value));row.addProperty("empty",value.isEmpty());
        row.addProperty("weapon_uid",com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(value));
        row.addProperty("item",net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(value.getItem()).toString());
        row.addProperty("count",value.getCount());
        if(!value.isEmpty())row.addProperty("serialized_components",value.save(mc.level.registryAccess()).toString());
        var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(value);
        if(gun!=null){row.addProperty("gun_id",gun.getGunId(value).toString());row.addProperty("runtime_rounds",gun.getCurrentAmmoCount(value)+(gun.hasBulletInBarrel(value)?1:0));}
        var data=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(value).orElse(null);
        row.addProperty("runtime_local_data_present",data!=null);row.addProperty("runtime_local_data_java_identity",System.identityHashCode(data));
        var sword=com.atlanticpho.destiny2mod.combat.SourceSwordCombat.profile(value);
        row.addProperty("runtime_sword_profile_present",sword!=null);row.addProperty("runtime_sword_guard_capacity",sword==null||sword.guard==null?0:sword.guard.energyCapacity);
        return row;
    }
    /** Inventory synchronization may replace Java objects while preserving the exact server weapon UID. */
    private static void refreshActualStack(Minecraft mc,String where){
        var actual=mc.player.getMainHandItem();var expectedGun=ResourceLocation.parse("destiny2_gunpack:"+WEAPONS[index].slug);
        var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(actual);
        boolean valid=expectedInstance!=null&&expectedInstance.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(actual))
            &&actual.is(ModRegistry.GENERATED_GUNS.get(WEAPONS[index].slug).value())&&gun!=null&&expectedGun.equals(gun.getGunId(actual));
        if(stack!=actual||!valid){
            var diagnostic=new JsonObject();diagnostic.addProperty("where",where);diagnostic.addProperty("expected_weapon_uid",expectedInstance);
            diagnostic.addProperty("expected_gun_id",expectedGun.toString());diagnostic.addProperty("semantic_identity_valid",valid);
            diagnostic.add("fixture_cached_stack",stackIdentity(mc,stack));diagnostic.add("current_main_hand",stackIdentity(mc,actual));
            stackReplacements.add(diagnostic);Destiny2Mod.LOGGER.info("[DscStackIdentity] {}",diagnostic);
            try{Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("dsc-stack-identities.json"),JSON.toJson(stackReplacements));}
            catch(java.io.IOException e){throw new IllegalStateException("Cannot record actual DSC item identity",e);}
        }
        check(valid,"DSC current main hand no longer has the expected server weapon UID/item/runtime gun ID");
        stack=actual;
    }
    /** Read the exact held graph snapshot and uploaded GPU constant; never advance or override them. */
    private static JsonObject swordMaterialInputs(Minecraft mc,boolean consumed)throws ReflectiveOperationException{
        refreshActualStack(mc,"after_actual_sword_render");
        var result=new JsonObject();var combat=com.atlanticpho.destiny2mod.combat.SourceSwordCombat.profile(stack);
        if(lastLiveSwordClock!=null)result.add("last_live_render_clock",lastLiveSwordClock.deepCopy());
        if(freezeSwordClock!=null)result.add("frame_used_to_freeze_clock",freezeSwordClock.deepCopy());
        try{result.add("actual_frozen_render_clock",recordSwordClock(mc,"material_capture_"+pending,true));}
        catch(ReflectiveOperationException e){throw e;}catch(Exception e){throw new IllegalStateException("Cannot record actual sword source clock",e);}
        var packet=com.atlanticpho.destiny2mod.client.input.SourceSwordInput.state(mc.player);
        float energy=com.atlanticpho.destiny2mod.client.input.SourceSwordInput.energyFraction(mc.player,stack);
        result.addProperty("full_energy_requested",WEAPONS[index].fullSwordEnergy);result.addProperty("server_guard_api_initialized",serverSwordInitialized);
        result.addProperty("initialization_api","fresh source sword instance -> SourceSwordCombat.guard(serverPlayer,false) -> native combat State guard.capacity -> real idle state packet");
        result.addProperty("source_sword_profile_available",combat!=null);result.addProperty("guard_capacity",combat==null||combat.guard==null?0:combat.guard.energyCapacity);
        result.addProperty("server_requested_capacity",serverSwordCapacity);result.addProperty("client_energy_fraction",energy);
        result.addProperty("client_state_packet_present",packet!=null);if(packet!=null){result.addProperty("client_packet_energy",packet.energy());result.addProperty("client_packet_action",packet.action());}
        var heldField=com.atlanticpho.destiny2mod.client.render.NativeObjectChannels.class.getDeclaredField("HELD");heldField.setAccessible(true);
        var held=((Map<?,?>)heldField.get(null)).get(mc.player);check(held!=null,"Actual sword held-channel state missing");
        var stackField=held.getClass().getDeclaredField("stack");stackField.setAccessible(true);var renderedStack=(ItemStack)stackField.get(held);
        var identity=new JsonObject();identity.addProperty("expected_weapon_uid",expectedInstance);
        identity.add("fixture_current_stack",stackIdentity(mc,stack));identity.add("current_main_hand",stackIdentity(mc,mc.player.getMainHandItem()));
        identity.add("actual_renderer_held_stack",stackIdentity(mc,renderedStack));
        identity.addProperty("renderer_held_reference_is_current_main_hand",renderedStack==mc.player.getMainHandItem());
        identity.addProperty("renderer_held_reference_is_fixture_current_stack",renderedStack==stack);
        identity.addProperty("renderer_held_uid_is_expected",expectedInstance.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(renderedStack)));
        Destiny2Mod.LOGGER.info("[DscSwordIdentity] {}",identity);result.add("actual_item_identity",identity);
        try{Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("dsc-sword-identities.json"),JSON.toJson(identity));}
        catch(java.io.IOException e){throw new IllegalStateException("Cannot record actual renderer sword identity before assertion",e);}
        check(renderedStack==mc.player.getMainHandItem()&&renderedStack==stack
            &&expectedInstance.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(renderedStack)),"Sword renderer held snapshot does not match actual main-hand reference and expected UID");
        var valuesField=held.getClass().getDeclaredField("values");valuesField.setAccessible(true);
        @SuppressWarnings("unchecked") var values=(Map<String,float[]>)valuesField.get(held);
        var channels=new JsonObject();for(String key:List.of("6A1C27EE","2814F006","BB5A90E4","D28DE980","0F148B54")){
            check(values.containsKey(key),"Missing actual sword source channel "+key);channels.add(key,JSON.toJsonTree(values.get(key)));
        }
        result.add("actual_source_channel_snapshot",channels);
        var blade=Arrays.stream(original).filter(l->l.gear_variant==16).findFirst().orElseThrow();
        var expected=blade.object_constants.get("14").evaluate(values);result.add("original_cb14_from_held_snapshot",JSON.toJsonTree(expected));
        result.addProperty("native_layer_draw_consumed",consumed);result.addProperty("optional_BB5A90E4_producer_recovered",false);
        if(consumed){
            var shaderField=NativeLensRenderer.class.getDeclaredField("shader");shaderField.setAccessible(true);
            var shader=(net.minecraft.client.renderer.ShaderInstance)shaderField.get(null);
            float[] mode=new float[1],uploaded=new float[4];
            org.lwjgl.opengl.GL20.glGetUniformfv(shader.getId(),org.lwjgl.opengl.GL20.glGetUniformLocation(shader.getId(),"ProgramMode"),mode);
            org.lwjgl.opengl.GL20.glGetUniformfv(shader.getId(),org.lwjgl.opengl.GL20.glGetUniformLocation(shader.getId(),"Cb14"),uploaded);
            check(mode[0]==23,"Actual last native draw is not source blade variant16");
            for(int i=0;i<4;i++)check(Float.floatToRawIntBits(uploaded[i])==Float.floatToRawIntBits(expected[i]),"Actual uploaded sword CB14 differs from consumed graph snapshot");
            result.add("actual_gpu_cb14_upload",JSON.toJsonTree(uploaded));result.addProperty("gpu_cb14_matches_original_expression",true);
            if(WEAPONS[index].fullSwordEnergy)check(energy>=.999f&&expected[0]>=.999f,"Explicit full-energy sword case did not reach actual source gate");
        }
        return result;
    }
    private static void advanceFrozenStage(Minecraft mc)throws Exception{
        if(!renderClockFrozen||!(stage==4||stage==6||stage==8)||++transitionFrames<3)return;
        transitionFrames=0;
        if(stage==4){
            profile.layers=Arrays.stream(original).filter(l->!material.equals(l.material)).toArray(NativeLensRenderer.Layer[]::new);
            check(Arrays.stream(original).filter(l->l.source_opaque).allMatch(l->Arrays.asList(profile.layers).contains(l)),"Opaque source removed");
            request("excluded-B");stage=5;
        }else if(stage==6){profile.layers=original;request("full-C");stage=7;}
        else if(++materialIndex<targets.size()){material=targets.get(materialIndex);profile.layers=original;request("full-A");stage=3;}
        else{
            profile.layers=original;renderClockFrozen=false;restoreTimer();
            IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);materialIndex=0;index++;
            if(index==WEAPONS.length){
                writeReport(true);finished=true;
                mc.getSingleplayerServer().execute(()->{mc.getSingleplayerServer().tickRateManager().setFrozen(false);serverFrozen=false;});
                Destiny2Mod.LOGGER.info("[DscMaterialRuntime] CAPTURE COMPLETE {} original targets; consult final contribution rows, zero is not visibility proof",contributions.size());mc.stop();
            }else equip(mc);
        }
    }
    private static JsonObject materialDepth(Minecraft mc,String label){
        var result=new JsonObject();
        try{
            var path=mc.gameDirectory.toPath().resolve("logs/latest.log");if(!Files.exists(path))return result;
            var lines=Files.readAllLines(path,StandardCharsets.UTF_8);int start=-1;
            for(int i=lines.size()-1;i>=0;i--)if(lines.get(i).contains("[LensPixelAcceptance] "+label+" ")){start=i;break;}
            if(start>=0)for(int i=start+1;i<Math.min(start+5,lines.size());i++)if(lines.get(i).contains("[LensMaterialSamples]")){
                var matches=Pattern.compile("([0-9A-Fa-f]{8})=(\\d+)").matcher(lines.get(i));
                while(matches.find())result.addProperty(matches.group(1).toUpperCase(Locale.ROOT),Long.parseLong(matches.group(2)));break;
            }
        }catch(java.io.IOException e){result.addProperty("log_read_error",e.toString());}
        return result;
    }
    private static void analyse(NativeImage a,NativeImage b,NativeImage c,JsonObject restored)throws Exception{
        int changed=0,sceneChanges=0,nonblack=0,positive=0,negative=0,x0=a.getWidth(),y0=a.getHeight(),x1=-1,y1=-1;
        int peak=0;long magnitude=0;
        check(a.getWidth()==b.getWidth()&&a.getHeight()==b.getHeight(),"Viewport changed during DSC probe");
        try(var heat=new NativeImage(a.getWidth(),a.getHeight(),false)){
            for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){
                int p=a.getPixelRGBA(x,y),q=b.getPixelRGBA(x,y),r=c.getPixelRGBA(x,y);
                if(p!=r)sceneChanges++;
                int delta=0,signed=0;
                for(int shift:new int[]{0,8,16}){int d=((p>>>shift)&255)-((q>>>shift)&255);delta=Math.max(delta,Math.abs(d));signed+=d;}
                if(p!=q){changed++;x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);peak=Math.max(peak,delta);magnitude+=delta;
                    if((p&0xffffff)!=0)nonblack++;if(signed>0)positive++;if(signed<0)negative++;}
                heat.setPixelRGBA(x,y,0xff000000|(delta<<16)|(delta<<8)|delta);
            }
            heat.writeToFile(OUTPUT.resolve(WEAPONS[index].slug+(WEAPONS[index].ads?"":"-"+WEAPONS[index].testState())+"-"+material+"-contribution.png"));
        }
        var row=new JsonObject();row.addProperty("weapon",WEAPONS[index].slug);row.addProperty("name",WEAPONS[index].name);row.addProperty("material",material);
        row.addProperty("test_state",WEAPONS[index].testState());row.addProperty("role",WEAPONS[index].bodyGlow()?"body_glow_no_counter":"screen_or_frame");
        row.addProperty("same_pose_scene_rounds_verified",sceneChanges==0);row.addProperty("full_A_vs_restored_C_pixels",sceneChanges);
        row.addProperty("full_vs_excluded_final_pixels",changed);row.addProperty("nonblack_full_pixels_in_contribution",nonblack);
        row.addProperty("positive_rgb_sum_pixels",positive);row.addProperty("negative_rgb_sum_pixels",negative);
        row.addProperty("positive_final_colour_contribution",sceneChanges==0&&positive>0);
        row.addProperty("darkening_only_contribution",sceneChanges==0&&positive==0&&negative>0);
        row.addProperty("peak_absolute_rgb_byte_delta",peak);row.addProperty("mean_max_rgb_byte_delta_on_changed_pixels",changed==0?0:(double)magnitude/changed);
        var bounds=new JsonArray();for(int v:new int[]{x0,y0,x1,y1})bounds.add(v);row.add("final_pixel_bounds",bounds);
        row.add("full_A",fullEvidence);row.add("excluded_B",withoutEvidence);row.add("restored_full_C",restored);
        row.addProperty("visible_material_contribution",sceneChanges==0&&changed>0&&nonblack>0);
        row.addProperty("original_scene_parity",false);row.addProperty("native_opaque_layers_preserved",true);
        row.addProperty("source_emission_formula_parity_proved_by_this_test",false);
        contributions.add(row);writeReport(false);Destiny2Mod.LOGGER.info("[DscMaterialContribution] {}",row);
        check(sceneChanges==0,"DSC full A/C scene differs; A/B is not valid material attribution: "+row);
    }
    private static void writeReport(boolean complete)throws java.io.IOException{
        var report=new JsonObject();report.addProperty("status",complete?"captured":"in_progress");report.addProperty("actual_client_captured",complete);
        report.addProperty("all_original_assets_constants_preserved",true);report.addProperty("original_scene_parity",false);
        report.addProperty("full_profiles_preserved_for_baseline_and_final",true);report.add("weapons",weapons);report.add("material_contributions",contributions);
        report.addProperty("targeted_additional_states",TARGETED);
        report.addProperty("targeted_experimental_unverified",TARGETED);
        report.addProperty("freeze_driver",TARGETED?"experimental_render_clock_before_freeze_acknowledgement":"baseline_server_freeze_8_client_ticks_per_frame_partial_hold");
        report.addProperty("full_energy_bequest_verified",false);
        report.add("fixture_stack_replacements",stackReplacements);
        Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("dsc-material-client.json"),JSON.toJson(report));
    }
    private static JsonObject textureAudit(Minecraft mc,NativeLensRenderer.Texture texture)throws Exception{
        var row=new JsonObject();row.addProperty("texture",texture.texture);
        var id=ResourceLocation.parse(texture.texture);var path=ResourceLocation.fromNamespaceAndPath(id.getNamespace(),"textures/"+id.getPath()+".png");
        try(var stream=mc.getResourceManager().open(path);var image=NativeImage.read(stream)){
            int nonzero=0,nonzeroAlpha=0,peak=0;
            for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){
                int rgba=image.getPixelRGBA(x,y);if((rgba&0xffffff)!=0)nonzero++;if((rgba>>>24)!=0)nonzeroAlpha++;
                for(int shift:new int[]{0,8,16})peak=Math.max(peak,(rgba>>>shift)&255);
            }
            row.addProperty("width",image.getWidth());row.addProperty("height",image.getHeight());row.addProperty("nonzero_rgb_pixels",nonzero);
            row.addProperty("nonzero_alpha_pixels",nonzeroAlpha);row.addProperty("peak_rgb_byte",peak);
        }return row;
    }
    private static void inspectProfile(Minecraft mc)throws Exception{
        var weapon=WEAPONS[index];profile=loadedProfile(weapon.slug);check(profile!=null,"Missing actual DSC lens profile "+weapon.slug);original=profile.layers;
        var geometry=ResourceLocation.parse("destiny2_gunpack:geo_models/gun/"+weapon.slug+"_geo.json");var flags=new HashMap<String,Integer>();
        try(var stream=mc.getResourceManager().open(geometry);var reader=new java.io.InputStreamReader(stream,StandardCharsets.UTF_8)){
            for(var geo:JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("minecraft:geometry"))
                for(var bone:geo.getAsJsonObject().getAsJsonArray("bones")){var b=bone.getAsJsonObject();if(b.has("source_part_flags"))flags.put(b.get("name").getAsString(),b.get("source_part_flags").getAsInt());}
        }
        sourcePartFlags=Map.copyOf(flags);var materials=new LinkedHashSet<String>();var rows=new JsonArray();
        for(var l:original){
            boolean target=weapon.bodyGlow()?l.gear_variant==16:Set.of(26,27,28,29).contains(l.gear_variant);
            if(target){check(!l.source_opaque,"Do not attribute opaque fallback substitution to forward contribution");materials.add(l.material);}
            var row=new JsonObject();row.addProperty("material",l.material);row.addProperty("variant",l.gear_variant);row.addProperty("target",target);
            row.addProperty("source_opaque",l.source_opaque);row.addProperty("body_views",l.body_views);row.addProperty("held_world",l.held_world);
            row.add("source_bones",JSON.toJsonTree(l.bones));row.add("original_cbuffer",JSON.toJsonTree(l.cbuffer));
            var visibility=new JsonObject();for(String bone:l.bones){var v=new JsonObject();Integer value=sourcePartFlags.get(bone);if(value!=null)v.addProperty("original_flags",value);
                v.addProperty("visible_in_selected_original_view",com.atlanticpho.destiny2mod.client.render.NativePartVisibility.visible(value,true,weapon.ads));visibility.add(bone,v);}row.add("original_part_visibility",visibility);
            row.add("mask_image",textureAudit(mc,l.mask));
            if(l.gstack!=null)row.add("gstack_image",textureAudit(mc,l.gstack));
            var flow=new JsonArray();if(l.flow_textures!=null)for(var t:l.flow_textures)flow.add(textureAudit(mc,t));row.add("flow_images",flow);rows.add(row);
        }
        targets=new ArrayList<>(materials);check(!targets.isEmpty(),"DSC source screen/body target absent: "+weapon.slug);
        currentWeapon=new JsonObject();currentWeapon.addProperty("weapon",weapon.slug);currentWeapon.addProperty("name",weapon.name);
        currentWeapon.addProperty("ads_supported",!weapon.bodyGlow());currentWeapon.addProperty("has_screen_counter_target",!weapon.bodyGlow());
        currentWeapon.addProperty("test_state",weapon.testState());currentWeapon.addProperty("full_energy_requested",weapon.fullSwordEnergy);
        currentWeapon.addProperty("original_layer_count",original.length);currentWeapon.add("source_layers",rows);
        var location=ResourceLocation.parse("destiny2_gunpack:native/"+weapon.slug+"_lens.json");
        try(var stream=mc.getResourceManager().open(location)){currentWeapon.addProperty("actual_loaded_profile_sha256",HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(stream.readAllBytes())));}
        weapons.add(currentWeapon);writeReport(false);
    }
    private static void equip(Minecraft mc){
        equipped=false;expectedInstance=null;stack=ItemStack.EMPTY;serverSwordInitialized=false;serverSwordCapacity=0;serverSwordError=null;
        freezeRequested=false;sourceWarmupFrames=0;serverFreezeFrames=0;clockTraceFrames=0;swordClockTrace=new JsonArray();lastLiveSwordClock=null;freezeSwordClock=null;
        var uuid=mc.player.getUUID();var weapon=WEAPONS[index];
        mc.getSingleplayerServer().execute(()->{
            var server=mc.getSingleplayerServer();server.tickRateManager().setFrozen(false);serverFrozen=false;
            var player=server.getPlayerList().getPlayer(uuid);var gun=new ItemStack(ModRegistry.GENERATED_GUNS.get(weapon.slug).value());
            expectedInstance=com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(gun);
            gun.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun));
            player.getInventory().setItem(0,gun);player.getInventory().selected=0;player.inventoryMenu.broadcastChanges();
            if(weapon.fullSwordEnergy){
                var sword=com.atlanticpho.destiny2mod.combat.SourceSwordCombat.profile(gun);
                if(sword==null||sword.guard==null)serverSwordError="Full-energy source sword has no real guard profile";
                else {serverSwordCapacity=sword.guard.energyCapacity;com.atlanticpho.destiny2mod.combat.SourceSwordCombat.guard(player,false);serverSwordInitialized=true;}
            }
            equipped=true;
        });
    }
    static void tick(Minecraft mc){
        if(!active())return;watchdog();
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"DSC fixture startup timeout");return;}
        if(!prepared){
            prepared=true;mc.setScreen(null);mc.options.hideGui=false;mc.options.framerateLimit().set(60);mc.options.renderDistance().set(4);
            mc.options.fov().set(70);mc.options.bobView().set(false);mc.options.cloudStatus().set(CloudStatus.OFF);mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false,mc.getSingleplayerServer());
                for(var entity:level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,new net.minecraft.world.phys.AABB(-8,76,-10,8,88,10)))
                    if(!(entity instanceof net.minecraft.world.entity.player.Player))entity.discard();
                for(int x=-6;x<=6;x++)for(int z=-8;z<=6;z++){level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                    for(int y=80;y<=85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);}
                player.setGameMode(GameType.CREATIVE);player.getAbilities().flying=false;player.onUpdateAbilities();
                player.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                player.teleportTo(level,0,80,4,180,0);player.getInventory().clearContent();player.inventoryMenu.broadcastChanges();
            });equip(mc);return;
        }
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);mc.player.getInventory().selected=0;
        if(!equipped)return;
        check(serverSwordError==null,"DSC sword server initialization failed: "+serverSwordError);
        if(stack.isEmpty()){
            var held=mc.player.getMainHandItem();if(!held.is(ModRegistry.GENERATED_GUNS.get(WEAPONS[index].slug).value()))return;
            if(expectedInstance==null||!expectedInstance.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(held)))return;
            stack=held;try{inspectProfile(mc);}catch(Exception e){throw new IllegalStateException("Cannot inspect DSC originals",e);}stage=0;ticks=0;
        }
        refreshActualStack(mc,"client_tick");
        // Frozen capture and A/B/C transitions belong to render frames, never game ticks.
        if(renderClockFrozen||pending!=null)return;ticks++;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(stage==0&&ticks>=80){op.aim(WEAPONS[index].ads);stage=1;ticks=0;}
        else if(stage==1&&ticks>=50){
            float aim=op.getClientAimingProgress(1);
            check(WEAPONS[index].ads?aim>.999:aim<.001,"DSC actual selected ADS/HIP view did not settle");pausePose();
            if(WEAPONS[index].fullSwordEnergy&&com.atlanticpho.destiny2mod.client.input.SourceSwordInput.energyFraction(mc.player,stack)<.999f){
                check(ticks<200,"DSC real server sword full-energy state never synchronized");return;
            }
            if(WEAPONS[index].fullSwordEnergy&&sourceWarmupFrames<3){
                check(ticks<200,"DSC actual source sword gate never reached1 during unfrozen rendering; inspect sword clock trace");return;
            }
            if(TARGETED)freezeRequested=true;
            else{
                // Preserve the successful eight-material baseline: freeze the
                // server first, drain eight client ticks, then hold interpolation
                // only inside each rendered frame and restore it in Post.
                stage=2;ticks=0;
                mc.getSingleplayerServer().execute(()->{mc.getSingleplayerServer().tickRateManager().setFrozen(true);serverFrozen=true;});
            }
        }else if(!TARGETED&&stage==2&&ticks>=8&&serverFrozen&&mc.level.tickRateManager().isFrozen()){
            frozenGameTime=mc.level.getGameTime();frozenPartial=mc.getTimer().getGameTimeDeltaPartialTick(true);
            renderClockFrozen=true;material=targets.get(materialIndex);profile.layers=original;request("full-A");stage=3;
        }
    }
}
