package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;

/** Opt-in real resource/renderer/input acceptance in the disposable preview world. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceWeaponClientSmoke {
    private static final java.util.concurrent.atomic.AtomicInteger volleyProjectiles=new java.util.concurrent.atomic.AtomicInteger();
    private static final Set<UUID> volleyProjectileIds=java.util.concurrent.ConcurrentHashMap.newKeySet();
    @SubscribeEvent public static void volleyProjectile(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if(Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke") && Set.of("volley","native_charge","burst").contains(System.getProperty("destiny2mod.sourceSmokeScope",""))
            && !event.loadedFromDisk() && !event.getLevel().isClientSide() && event.getEntity() instanceof com.atlanticpho.destiny2mod.entity.DestinyBullet bullet
            && bullet.getOwner() instanceof net.minecraft.server.level.ServerPlayer) {
            volleyProjectiles.incrementAndGet();
            if(volleyProjectileIds.add(bullet.getUUID()))
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] VOLLEY_ENTITY {} id={} uuid={} level={}",volleyProjectileIds.size(),bullet.getId(),bullet.getUUID(),event.getLevel().dimension().location());
        }
    }
    private static void installVolleyTestProfile(com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData data) throws Exception {
        if(!"volley".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        var profile=new com.atlanticpho.destiny2mod.combat.WeaponVolleyProfile();profile.projectileCount=7;profile.intervalMillis=1000.0/30;
        var field=data.getClass().getDeclaredField("timedVolley");field.setAccessible(true);field.set(data,profile);
    }
    @SubscribeEvent public static void conditionalEffect(com.atlanticpho.destiny2mod.api.event.client.SourceEffectChannelEvent event){
        if(!Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")||!Set.of("flash","thermal").contains(System.getProperty("destiny2mod.sourceSmokeScope","")))return;
        if(!event.getChannel().equals("9F03B41A"))return;
        // Explicit test input only. Production has no implicit perk activation.
        if(!event.isBound()&&event.getValue()!=0)throw new AssertionError("Unbound effect channel was not disabled");
        if(ticks>=110)event.bind(ticks<120?0:1);
    }
    private static volatile int reloadBaseTicks, reloadFastTicks;
    private static double reloadBaseRate;
    private static boolean segmentedIntroSeen, segmentedLoopSeen, segmentedFireSeen;
    private static int segmentedLastAmmo, segmentedFeeds;

    private static com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner reloadRunner(Minecraft mc) {
        var runner=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
        while(runner!=null && runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
        if(runner==null || !clips.get("reload_full").contains(runner.getAnimation().name))throw new AssertionError("Original reload clip not active");
        return runner;
    }

    /** Run the real runner clock and source sound markers at two different action durations. */
    private static void verifyReloadClock(com.atlanticpho.destiny2mod.client.animation.ObjectAnimation source) {
        try {
            var advance=com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner.class.getDeclaredMethod("updateProgress",long.class);
            advance.setAccessible(true);
            var sound=source.getSoundChannel();
            if(sound==null || sound.content.keyframeTimeS.length<2)throw new AssertionError("Reload test has no source audio markers");
            var expected=Arrays.asList(sound.content.keyframeSoundName);
            for(double duration:new double[]{2.65,1.45}) {
                var runner=new com.atlanticpho.destiny2mod.client.animation.ObjectAnimationRunner(new com.atlanticpho.destiny2mod.client.animation.ObjectAnimation(source));
                runner.setPlaybackRate(source.getMaxEndTimeS()/duration);runner.run();
                var emitted=new ArrayList<ResourceLocation>();
                for(int i=0;i<(int)Math.ceil(duration*100)+1;i++) {
                    double from=runner.getProgressNs()/1e9;advance.invoke(runner,10_000_000L);
                    double to=runner.getProgressNs()/1e9;
                    sound.forEachSound(from,to,emitted::add);
                    long expectedCount=Arrays.stream(sound.content.keyframeTimeS).filter(t->t<=to).count();
                    if(emitted.size()!=expectedCount)throw new AssertionError("Scaled sound marker skipped or repeated");
                    double expectedProgress=Math.min(source.getMaxEndTimeS(),(i+1)*.01*runner.getPlaybackRate());
                    if(Math.abs(to-expectedProgress)>.00001)throw new AssertionError("Reload clock does not follow effective duration");
                }
                if(!emitted.equals(expected))throw new AssertionError("Source reload sound sequence changed");
            }
        } catch(ReflectiveOperationException e) {throw new AssertionError(e);}
    }
    private static float reticlePeak, reticlePeakY;
    private static float reticleRestX,reticleRestY;
    private static int reticleSamples;
    static double worldFov=Double.NaN,worldFovBefore=Double.NaN;
    static double handFov=Double.NaN,handFovBefore=Double.NaN;
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void beforeFov(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov event){
        if(Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&event.usedConfiguredFov())worldFovBefore=event.getFOV();
        if(Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&!event.usedConfiguredFov())handFovBefore=event.getFOV();
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void fov(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov event){
        if(Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&event.usedConfiguredFov())worldFov=event.getFOV();
        if(Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&!event.usedConfiguredFov())handFov=event.getFOV();
    }
    private static boolean prepared,shot,reloaded,fireClip,reloadClip,sprintAdvanced,adsAir;
    private static volatile boolean ready;
    private static boolean flashCaptured,adsFlashCaptured;
    private static long flashBeforeAds;
    private static long depthBeforeAds;
    private static boolean wallFlashCaptured;
    private static long flashBeforeWall;
    private static long depthBeforeWall;
    private static boolean smokeCaptured,remoteCaptured;
    private static volatile int remoteEntity=-1;
    private static long remoteWallDepth,remoteWallDraws;
    private static long remoteSmokeWallDepth,remoteSmokeWallDraws;
    private static long axialWallDepth,axialWallDraws;
    private static long thermalBeforeWall,thermalDrawsBeforeWall;
    private static int triggerShots;
    private static final java.util.List<Long> automaticShotTimes=new java.util.ArrayList<>();
    private static volatile int burstServerAmmo=-1,initialAmmo=5;
    private static int sourceBurstCount;
    @SubscribeEvent public static void triggerFire(com.atlanticpho.destiny2mod.api.event.common.GunFireEvent event) {
        if(Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
            && Set.of("trigger","automatic","burst","charge","volley","native_charge").contains(System.getProperty("destiny2mod.sourceSmokeScope",""))
            && event.getLogicalSide()==net.neoforged.fml.LogicalSide.CLIENT
            && event.getShooter()==Minecraft.getInstance().player) {
            triggerShots++;
            if("automatic".equals(System.getProperty("destiny2mod.sourceSmokeScope","")))automaticShotTimes.add(System.nanoTime());
            if(triggerShots==1&&"burst".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))) {
                // Reproduce shader/texture first-use stalls without changing the
                // weapon data. Later rounds must not bunch into the next frame.
                try { Thread.sleep(180); }
                catch(InterruptedException e) { Thread.currentThread().interrupt();throw new AssertionError(e); }
            }
        }
    }
    @SubscribeEvent public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event){
        if(Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")&&"reticle_frame".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){SourceReticleFrameClientSmoke.frame(Minecraft.getInstance());return;}
        if(!Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")||ticks<100)return;
        if("rocket_lock".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("all_imported".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("dyes".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("camera".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if(Set.of("projectile_vfx","beam_vfx","trace_muzzle","trace_arms","weapon_layer","material_inputs","trace_trajectory","action_timing","effigy_relic","sword_chain","divinity_cage","creative_bench","reload_deadline","reload_completion","reload_identity").contains(System.getProperty("destiny2mod.sourceSmokeScope","")))return;
        if("requested_batch".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("material_views".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("shell_emission".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("inventory".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("angular_recoil".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("recoil_continuity".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){NativeRecoilContinuitySmoke.frame(Minecraft.getInstance());return;}
        if("control_progressive".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("idle_motion".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){NativeIdleMotionSmoke.frame(Minecraft.getInstance());return;}
        if("fire_continuity".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){NativeFireContinuitySmoke.frame(Minecraft.getInstance());return;}
        if("fire_pose_blend".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){NativeFirePoseBlendSmoke.frame(Minecraft.getInstance());return;}
        if("segmented".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        if("reticle_motion".equals(System.getProperty("destiny2mod.sourceSmokeScope"))) {
            if(ticks>=130 && ticks<175 && com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.appliedThisFrame) {
                float x=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastX;
                float y=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastY;
                var optic=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.actualOpticNdc;
                var neutral=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.neutralOpticNdc;
                if(optic!=null && neutral!=null){
                    var w=Minecraft.getInstance().getWindow();
                    if(Math.abs(x-(optic.x-neutral.x)*w.getGuiScaledWidth()*.5f)>.05
                        || Math.abs(y+(optic.y-neutral.y)*w.getGuiScaledHeight()*.5f)>.05)
                        throw new AssertionError("HUD reticle detached from the rendered optical anchor");
                }
                float length=(float)Math.hypot(x-reticleRestX,y-reticleRestY);reticleSamples++;
                if(length>reticlePeak) {
                    reticlePeak=length;reticlePeakY=y;
                    capture(Minecraft.getInstance(),"ads-reticle-recoil");
                }
            }
            return;
        }
        if(!smokeCaptured&&com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.smokeRendered>3){
            smokeCaptured=true;capture(Minecraft.getInstance(),"world-smoke-casing");
        }
        if(!remoteCaptured&&com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteDepthSamples>0){
            remoteCaptured=true;capture(Minecraft.getInstance(),"remote-flash-casing");
        }
        if(!flashCaptured&&com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.passedDepthSamples>0){
            flashCaptured=true;capture(Minecraft.getInstance(),"native-flash");
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] native flash frame captured, layers={}",com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.renderedLayers);
        }
        if(ticks>=255&&!adsFlashCaptured&&com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.renderedLayers>flashBeforeAds
            &&com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.passedDepthSamples>depthBeforeAds){
            adsFlashCaptured=true;capture(Minecraft.getInstance(),"native-flash-ads");
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] ADS native flash frame captured");
        }
        if(ticks>=560&&!wallFlashCaptured&&com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.renderedLayers>flashBeforeWall){
            if(com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.passedDepthSamples!=depthBeforeWall)
                throw new AssertionError("Muzzle flash passed through the opaque wall");
            wallFlashCaptured=true;capture(Minecraft.getInstance(),"native-flash-wall");
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] occluded flash frame captured");
        }
    }
    private static int ticks,startup,sprintSamples,adsShotEnd=255;private static long sprintProgress=-1;
    private static final Map<String,Set<String>> clips=new HashMap<>();
    private static final String WEAPON=System.getProperty("destiny2mod.sourceSmokeWeapon","weapon_3504336176").split(",")[0];
    private static JsonObject json(Minecraft mc,String path){
        try(var reader=mc.getResourceManager().getResourceOrThrow(ResourceLocation.parse("destiny2_gunpack:"+path)).openAsReader()){
            return JsonParser.parseReader(reader).getAsJsonObject();
        }catch(Exception e){throw new IllegalStateException(path,e);}
    }
    private static void checkEquippedParts(Minecraft mc){
        var runtime=json(mc,"native/"+WEAPON+"_runtime.json");
        if(!runtime.has("mc_holding_parts"))return;
        var checked=new HashSet<String>();
        var model=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getGunModel();
        for(var value:runtime.getAsJsonArray("mc_holding_parts")){
            var row=value.getAsJsonObject();String name=row.get("bone").getAsString();if(!checked.add(name))continue;
            var node=model.getNode(name);var expected=row.getAsJsonObject("after").getAsJsonArray("position");
            float[] actual={node.offsetX*16,-node.offsetY*16,node.offsetZ*16};
            for(int i=0;i<3;i++)if(Math.abs(actual[i]-expected.get(i).getAsFloat())>.03)
                throw new AssertionError("Equipped part displaced: "+name+" axis="+i+" actual="+actual[i]+" expected="+expected.get(i));
        }
        Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] EQUIPPED_PARTS_PASS {} bones={}",WEAPON,checked);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke"))return;
        if("material14".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceMaterial14ClientSmoke.tick(Minecraft.getInstance());return;}
        if("weapon_switch_perks".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceWeaponSwitchPerkClientSmoke.tick(Minecraft.getInstance());return;}
        if("ntte_gameplay".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceNtteGameplayClientSmoke.tick(Minecraft.getInstance());return;}
        if("rocket_lock".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceRocketLockClientSmoke.tick(Minecraft.getInstance());return;}
        if("bow_cycle".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceBowCycleClientSmoke.tick(Minecraft.getInstance());return;}
        if("business_cycle".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceBusinessCycleClientSmoke.tick(Minecraft.getInstance());return;}
        if("ntte_material".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceNtteMaterialClientSmoke.tick(Minecraft.getInstance());return;}
        if("ntte_iris".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceNtteIrisClientSmoke.tick(Minecraft.getInstance());return;}
        if("counter_iris".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceCounterIrisClientSmoke.tick(Minecraft.getInstance());return;}
        if("dsc_material".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceDscMaterialClientSmoke.tick(Minecraft.getInstance());return;}
        if("dyes".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceDyeClientSmoke.tick(Minecraft.getInstance());return;}
        if("sword".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceSwordClientSmoke.tick(Minecraft.getInstance());return;}
        if("sword_chain".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceSwordChainSmoke.tick(Minecraft.getInstance());return;}
        if("divinity_cage".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceDivinityClientSmoke.tick(Minecraft.getInstance());return;}
        if("creative_bench".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceCreativeBenchClientSmoke.tick(Minecraft.getInstance());return;}
        if("reload_deadline".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceReloadDeadlineClientSmoke.tick(Minecraft.getInstance());return;}
        if("reload_completion".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceReloadCompletionClientSmoke.tick(Minecraft.getInstance());return;}
        if("heritage_reload".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceHeritageReloadClientSmoke.tick(Minecraft.getInstance());return;}
        if("reload_identity".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceReloadAckIdentityClientSmoke.tick(Minecraft.getInstance());return;}
        if("reload_input".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceReloadInputClientSmoke.tick(Minecraft.getInstance());return;}
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){if(++startup>2400)throw new AssertionError("Source weapon world startup timeout");return;}
        if(!prepared){
            prepared=true;mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);
            mc.options.fov().set(70);mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            if(!Set.of("reticle","material","reticle_motion","all_imported","angular_recoil","recoil_continuity","fire_continuity","fire_pose_blend","control_progressive","idle_motion","camera","material_views","inventory","shell_emission","requested_batch","projectile_vfx","beam_vfx","trace_muzzle","trace_arms","weapon_layer","material_inputs","trace_trajectory","action_timing","effigy_relic").contains(System.getProperty("destiny2mod.sourceSmokeScope",""))){
            var runtime=json(mc,"native/"+WEAPON+"_runtime.json");
            for(var e:runtime.getAsJsonObject("action_evidence").entrySet()){
                var names=new HashSet<String>();var proof=e.getValue().getAsJsonObject();
                for(var c:proof.getAsJsonArray("candidates"))names.add("native."+c.getAsJsonObject().get("clip").getAsString().toLowerCase(Locale.ROOT));
                clips.put(proof.get("action").getAsString(),names);
            }
            clips.put("sprint_loop",Set.of(runtime.getAsJsonObject("motion_overrides").get("sprint_loop").getAsString()));
            if(runtime.has("mc_ads_fire_clips"))runtime.getAsJsonObject("mc_ads_fire_clips").entrySet().forEach(e->clips.get("fire").add(e.getValue().getAsString()));
            var sourceAnimations=json(mc,"animations/"+WEAPON+".animation.json").getAsJsonObject("animations");
            for(String name:clips.get("fire"))adsShotEnd=Math.max(adsShotEnd,255+(int)Math.ceil(20*sourceAnimations.getAsJsonObject(name).get("animation_length").getAsDouble())+4);
            var audio=json(mc,"native/"+WEAPON+"_audio_runtime.json");
            for(String role:List.of("local_shot","remote_shot"))for(var e:audio.getAsJsonArray(role)){
                var sound=mc.getSoundManager().getSoundEvent(ResourceLocation.parse(e.getAsString()));
                if(sound==null||sound.getWeight()==0)throw new AssertionError("Missing source shot audio "+e);
            }
            }
            var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var level=p.serverLevel();
                level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                for(var stand:level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class,new net.minecraft.world.phys.AABB(-6,78,-35,6,86,6)))stand.discard();
                for(var entity:level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new net.minecraft.world.phys.AABB(-6,78,-35,6,86,6)))
                    if(entity.getTags().contains("D2RangeTarget"))entity.discard();
                // Remove leftovers from an interrupted camera/loot fixture in
                // this disposable test area before recording a settled scope.
                if(Set.of("camera","material_views").contains(System.getProperty("destiny2mod.sourceSmokeScope","")))
                    for(var item:level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(-6,78,-35,6,86,6)))item.discard();
                for(int x=-6;x<=6;x++)for(int z=-35;z<=6;z++){
                    level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                    for(int y=80;y<=85;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
                }
                p.setGameMode(GameType.CREATIVE);p.getAbilities().flying=false;p.onUpdateAbilities();
                p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
                p.getInventory().selected=0;var gun=new ItemStack("mountaintop".equals(WEAPON)?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(WEAPON).value());
                initialAmmo="burst".equals(System.getProperty("destiny2mod.sourceSmokeScope"))?12:
                    Math.min(5,com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun));
                gun.set(ModDataComponents.GUN_AMMO.get(),initialAmmo);p.getInventory().setItem(0,gun);
                p.teleportTo(level,0,80,4,180,0);p.inventoryMenu.broadcastChanges();ready=true;
            });return;
        }
        if(!ready)return;ticks++;
        if("reticle_frame".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceReticleFrameClientSmoke.tick(mc);return;}
        if("shell_emission".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceShellEmissionSmoke.tick(mc);return;}
        if("projectile_vfx".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceProjectileClientSmoke.tick(mc);return;}
        if("beam_vfx".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceBeamClientSmoke.tick(mc);return;}
        if("trace_muzzle".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceTraceMuzzleClientSmoke.tick(mc);return;}
        if("trace_arms".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceTraceArmsClientSmoke.tick(mc);return;}
        if("weapon_layer".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceWeaponLayerClientSmoke.tick(mc);return;}
        if("material_inputs".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){NativeMaterialInputsSmoke.tick(mc);return;}
        if("action_timing".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){NativeActionTimingSmoke.tick(mc);return;}
        if("trace_trajectory".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){NativeTraceTrajectorySmoke.tick(mc);return;}
        if("effigy_relic".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceEffigyClientSmoke.tick(mc);return;}
        if("requested_batch".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){RequestedWeaponClientSmoke.tick(mc);return;}
        if("idle_motion".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){NativeIdleMotionSmoke.tick(mc,ticks);return;}
        if("inventory".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceInventoryClientSmoke.tick(mc);return;}
        if(Set.of("camera","material_views").contains(System.getProperty("destiny2mod.sourceSmokeScope",""))){SourceCameraClientSmoke.tick(mc);return;}
        if("control_progressive".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){
            try {NativeControlProgressiveSmoke.tick(mc);}catch(Exception failure){throw new IllegalStateException(failure);}return;
        }
        if("fire_pose_blend".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){
            try {NativeFirePoseBlendSmoke.tick(mc,ticks);}catch(Exception failure){throw new IllegalStateException(failure);}return;
        }
        if("fire_continuity".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){
            try {NativeFireContinuitySmoke.tick(mc,ticks);}catch(Exception failure){throw new IllegalStateException(failure);}return;
        }
        if("recoil_continuity".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){NativeRecoilContinuitySmoke.tick(mc);return;}
        if("angular_recoil".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){
            try {NativeAngularRecoilSmoke.tick(mc);}catch(Exception failure){throw new IllegalStateException(failure);}return;
        }
        if("all_imported".equals(System.getProperty("destiny2mod.sourceSmokeScope",""))){AllImportedWeaponSmoke.tick(mc);return;}
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(ticks==80 && Set.of("automatic","trigger").contains(System.getProperty("destiny2mod.sourceSmokeScope",""))){checkEquippedParts(mc);capture(mc,"equipped-parts");}
        if("automatic".equals(System.getProperty("destiny2mod.sourceSmokeScope"))) {
            if(ticks==80) {
                var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                if(gun.getFireMode(stack)!=com.atlanticpho.destiny2mod.api.item.gun.FireMode.AUTO)
                    throw new AssertionError("Expected converted full-auto intrinsic");
                capture(mc,"automatic-idle");
            }
            if(ticks==100)mc.options.keyAttack.setDown(true);
            if(ticks==105)capture(mc,"automatic-fire");
            if(ticks==155) {
                mc.options.keyAttack.setDown(false);
                if(triggerShots<3)throw new AssertionError("Holding full auto failed to repeat: "+triggerShots);
                var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
                double expected=data.getShootInterval(mc.player,gun.getFireMode(stack));
                var intervals=new java.util.ArrayList<Double>();
                for(int i=1;i<automaticShotTimes.size();i++) {
                    double ms=(automaticShotTimes.get(i)-automaticShotTimes.get(i-1))/1e6;
                    if(ms<expected-25)throw new AssertionError("Automatic cadence faster than source: "+ms+" < "+expected);
                    intervals.add(ms);
                }
                intervals.sort(Double::compare);double median=intervals.get(intervals.size()/2);
                if(median>expected+100)throw new AssertionError("Automatic cadence too slow: "+median+" > "+expected);
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] AUTOMATIC_PASS {} shots={} sourceIntervalMs={} measuredMedianMs={}",WEAPON,triggerShots,expected,median);
                capture(mc,"automatic-returned-idle");mc.stop();
            }
            return;
        }
        if(Set.of("charge","volley","native_charge").contains(System.getProperty("destiny2mod.sourceSmokeScope",""))) {
            boolean nativeCharge="native_charge".equals(System.getProperty("destiny2mod.sourceSmokeScope"));
            if(nativeCharge && (ticks==90||ticks==145||ticks==180))capture(mc,"charge-"+ticks);
            if(ticks==80 && !nativeCharge) {
                var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                var profile=new com.atlanticpho.destiny2mod.combat.WeaponChargeProfile();
                profile.durationMillis=800;profile.repeat=false;
                try {
                    var field=com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData.class.getDeclaredField("chargeTrigger");field.setAccessible(true);
                    field.set(TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData(),profile);
                    field.set(TimelessAPI.getClientGunIndex(gun.getGunId(stack)).orElseThrow().getGunData(),profile);
                    installVolleyTestProfile(TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData());
                    installVolleyTestProfile(TimelessAPI.getClientGunIndex(gun.getGunId(stack)).orElseThrow().getGunData());
                    mc.getSingleplayerServer().execute(()->{
                        try{field.set(TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData(),profile);
                            installVolleyTestProfile(TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData());}
                        catch(Exception e){throw new AssertionError(e);}
                    });
                } catch(Exception e){throw new AssertionError(e);}
            }
            if(ticks==100||ticks==140||ticks==220||ticks==260)mc.options.keyAttack.setDown(true);
            if(ticks==103||ticks==185||ticks==226||ticks==310)mc.options.keyAttack.setDown(false);
            if(nativeCharge && (ticks==145||ticks==265)
                && !com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.audible(mc.player))
                throw new AssertionError("Production charge voice did not reach the sound engine");
            if(nativeCharge && (ticks==130||ticks==200||ticks==250||ticks==310)
                && com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.active(mc.player))
                throw new AssertionError("Production charge audio did not stop after cancellation/discharge");
            if(ticks==130&&triggerShots!=0)throw new AssertionError("Released partial charge fired");
            if(ticks==180||ticks==300) {
                var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    var stack=mc.getSingleplayerServer().getPlayerList().getPlayer(id).getMainHandItem();
                    burstServerAmmo=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack).getCurrentAmmoCount(stack);
                });
            }
            if(ticks==185&&(triggerShots!=1||burstServerAmmo!=initialAmmo-1))
                throw new AssertionError("Charge hold client/server mismatch: client="+triggerShots+", ammo="+burstServerAmmo);
            if(nativeCharge && ticks==190) {
                var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    var player=mc.getSingleplayerServer().getPlayerList().getPlayer(id);
                    var stand=new net.minecraft.world.entity.decoration.ArmorStand(player.serverLevel(),2,80,2);
                    stand.setNoGravity(true);stand.setInvulnerable(true);
                    var stack=player.getMainHandItem().copy();
                    stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,stack);
                    player.serverLevel().addFreshEntity(stand);remoteEntity=stand.getId();
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(
                        new com.atlanticpho.destiny2mod.network.message.ServerMessageChargeSound(stand.getId(),stack,"native-charge-smoke",1000),player);
                });
            }
            if(nativeCharge && ticks==199) {
                if(!(mc.level.getEntity(remoteEntity) instanceof net.minecraft.world.entity.LivingEntity e)
                    ||!com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.audible(e))
                    throw new AssertionError("Remote charge packet did not play spatial voice");
            }
            if(nativeCharge && ticks==205) {
                var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(
                        new com.atlanticpho.destiny2mod.network.message.ServerMessageChargeSound(remoteEntity,ItemStack.EMPTY,"native-charge-smoke",0),
                        mc.getSingleplayerServer().getPlayerList().getPlayer(id)));
            }
            if(nativeCharge && ticks==215 && mc.level.getEntity(remoteEntity) instanceof net.minecraft.world.entity.LivingEntity e
                && com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.active(e))
                throw new AssertionError("Remote charge stop packet left the session active");
            if(ticks==223)mc.player.getInventory().selected=1;
            if(ticks==230)mc.player.getInventory().selected=0;
            if(ticks==250&&triggerShots!=1)throw new AssertionError("Swap failed to cancel charge");
            if(ticks==310) {
                if(triggerShots!=2||burstServerAmmo!=initialAmmo-2)
                    throw new AssertionError("Charge re-press client/server mismatch: client="+triggerShots+", ammo="+burstServerAmmo);
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] CHARGE_PASS {} short release and swap cancelled, two holds produced two client/server shots",WEAPON);
                if("volley".equals(System.getProperty("destiny2mod.sourceSmokeScope"))) {
                    if(volleyProjectileIds.size()!=14)throw new AssertionError("Expected two seven-bolt volleys; entities="+volleyProjectileIds.size()+", join callbacks="+volleyProjectiles.get());
                    Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] VOLLEY_PASS {} two rounds produced 14 unique server projectiles; join callbacks={}",WEAPON,volleyProjectiles.get());
                }
                if(nativeCharge) {
                    var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                    var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
                    if(data.getChargeTrigger()==null||data.getTimedVolley()==null)throw new AssertionError("Missing production charge/volley data");
                    int expected=2*data.getTimedVolley().projectileCount;
                    if(volleyProjectileIds.size()!=expected)throw new AssertionError("Native volley entity count: expected="+expected+", actual="+volleyProjectileIds.size());
                    if(!fireClip)throw new AssertionError("Native charge discharge did not play owned fire animation");
                    Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] NATIVE_CHARGE_PASS {} production profile: {} projectiles, two ammo, charge audio lifecycle, release/swap cancellation",WEAPON,expected);
                }
                mc.stop();
            }
            if(nativeCharge && ticks>140) {
                var display=TimelessAPI.getGunDisplay(mc.player.getMainHandItem());
                if(display.isPresent()) {
                    var runner=display.get().getAnimationStateMachine().getAnimationController().getAnimation(0);
                    while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
                    fireClip|=runner!=null&&clips.get("fire").contains(runner.getAnimation().name);
                }
            }
            return;
        }
        if("segmented".equals(System.getProperty("destiny2mod.sourceSmokeScope"))) {
            var stack=mc.player.getMainHandItem();
            var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
            if(gun==null)return;
            var runtime=json(mc,"native/"+WEAPON+"_runtime.json");
            var stages=runtime.getAsJsonObject("segmented_reload").getAsJsonObject("actions");
            if(ticks==70) {
                var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                    p.getMainHandItem().set(ModDataComponents.GUN_AMMO.get(),0);
                    p.inventoryMenu.broadcastChanges();
                });
            }
            if(ticks==100) {
                if(gun.getCurrentAmmoCount(stack)!=0)throw new AssertionError("Empty shotgun fixture did not synchronize");
                op.reload();
            }
            var runner=TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
            while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
            if(runner!=null) {
                var name=runner.getAnimation().name;
                if(ticks>=100&&ticks<400) {
                    segmentedIntroSeen|=clips.get(stages.get("reload_intro").getAsString()).contains(name);
                    segmentedLoopSeen|=clips.get(stages.get("reload_loop").getAsString()).contains(name);
                }
                if(ticks>=410&&ticks<450)segmentedFireSeen|=clips.get("fire").contains(name);
            }
            int ammo=gun.getCurrentAmmoCount(stack);
            if(ticks>=100&&ticks<400) {
                if(ammo>segmentedLastAmmo)segmentedFeeds++;
                segmentedLastAmmo=ammo;
            }
            if(ticks==130)capture(mc,"segmented-loop");
            if(ticks==400 && (!segmentedIntroSeen||!segmentedLoopSeen||segmentedFeeds<2
                ||ammo!=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack)))
                throw new AssertionError("Original segmented stages or incremental ammo feed failed");
            if(ticks==410)op.shoot();
            if(ticks==450) {
                if(!segmentedFireSeen||ammo!=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack)-1)
                    throw new AssertionError("Shotgun source fire clip or round consumption failed");
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] SEGMENTED_PASS {} intro/loop/fire source clips and {} separate feeds",WEAPON,segmentedFeeds);
                mc.stop();
            }
            return;
        }
        if("reload_timing".equals(System.getProperty("destiny2mod.sourceSmokeScope"))) {
            if(ticks==70 || ticks==230) {
                boolean fast=ticks==230;var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var stack=p.getMainHandItem();
                    var perks=com.atlanticpho.destiny2mod.component.WeaponPerkData.empty();
                    if(fast)perks=new com.atlanticpho.destiny2mod.component.WeaponPerkData(null,null,ResourceLocation.parse("destiny2mod:tactical_mag"),
                        List.of(),0,List.of(),0,List.of(),0,10,0,0,com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.RELOAD,List.of());
                    stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),perks);stack.set(ModDataComponents.GUN_AMMO.get(),5);p.inventoryMenu.broadcastChanges();
                });
            }
            if(ticks==100 || ticks==260)op.reload();
            if(ticks==110 || ticks==270) {
                boolean fast=ticks==270;var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    var stack=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid).getMainHandItem();
                    int duration=stack.getOrDefault(ModDataComponents.GUN_RELOAD_DURATION.get(),0);
                    if(fast)reloadFastTicks=duration;else reloadBaseTicks=duration;
                });
            }
            if(ticks==120 || ticks==280) {
                boolean fast=ticks==280;int duration=fast?reloadFastTicks:reloadBaseTicks;var runner=reloadRunner(mc);
                if(duration<=0 || Math.abs(runner.getPlaybackRate()-runner.getAnimation().getMaxEndTimeS()*20.0/duration)>.00001)
                    throw new AssertionError("Animation did not receive authoritative modified reload duration");
                if(fast) {
                    if(reloadFastTicks>=reloadBaseTicks || runner.getPlaybackRate()<=reloadBaseRate)throw new AssertionError("Perk/stat change did not speed up the same weapon's reload");
                }else {reloadBaseRate=runner.getPlaybackRate();verifyReloadClock(runner.getAnimation());}
            }
            if(ticks==200 || ticks==360) {
                var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                if(gun.getCurrentAmmoCount(stack)<com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack))throw new AssertionError("Reload did not feed the magazine");
                var runner=TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
                while(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
                if(runner.getPlaybackRate()!=1)throw new AssertionError("Reload speed leaked into idle");
                if(ticks==360){Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] RELOAD_TIMING_PASS {} base={} ticks modified={} ticks; server packet, original clip, scaled sound markers, ammo feed, idle reset",WEAPON,reloadBaseTicks,reloadFastTicks);mc.stop();}
            }
            return;
        }
        if("burst".equals(System.getProperty("destiny2mod.sourceSmokeScope"))) {
            if(ticks==80) {
                var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                if(gun.getFireMode(stack)!=com.atlanticpho.destiny2mod.api.item.gun.FireMode.BURST)
                    throw new AssertionError("Burst test needs source-derived burst mode");
                var actual=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
                var expected=json(mc,"data/guns/"+WEAPON+"_data.json").getAsJsonObject("burst_data");
                sourceBurstCount=expected.get("count").getAsInt();
                if(sourceBurstCount<2||actual.getBurstData().getCount()!=sourceBurstCount
                    ||actual.getBurstData().getBpm()!=expected.get("bpm").getAsInt()
                    ||Math.abs(actual.getBurstData().getMinInterval()-expected.get("min_interval").getAsDouble())>.000001)
                    throw new AssertionError("Source burst constants did not reach runtime");
            }
            if(ticks>=100&&ticks<145) {
                var runner=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
                while(runner!=null&&runner.getTransitionTo()!=null)runner=runner.getTransitionTo();
                if(runner!=null&&clips.get("fire").contains(runner.getAnimation().name))fireClip=true;
            }
            if(ticks==100||ticks==175)mc.options.keyAttack.setDown(true);
            if(ticks==145||ticks==220) {
                var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    var stack=mc.getSingleplayerServer().getPlayerList().getPlayer(id).getMainHandItem();
                    burstServerAmmo=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack).getCurrentAmmoCount(stack);
                });
            }
            if(ticks==155||ticks==230) {
                mc.options.keyAttack.setDown(false);int rounds=(ticks==155?1:2)*sourceBurstCount;
                if(triggerShots!=rounds||burstServerAmmo!=12-rounds||volleyProjectileIds.size()!=rounds)
                    throw new AssertionError("Burst client/server mismatch: client="+triggerShots+", ammo="+burstServerAmmo+", entities="+volleyProjectileIds.size()+", expected shots="+rounds);
                if(ticks==230){
                    if(!fireClip)throw new AssertionError("Source burst fire animation did not play");
                    Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] BURST_PASS {} two presses, {} client/server shots and physical entities; source fire clip; hold did not repeat",WEAPON,rounds);
                    mc.stop();
                }
            }
            return;
        }
        if("trigger".equals(System.getProperty("destiny2mod.sourceSmokeScope"))) {
            if(ticks==80) {
                var stack=mc.player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
                if(gun.getFireMode(stack)!=com.atlanticpho.destiny2mod.api.item.gun.FireMode.SEMI)
                    throw new AssertionError("Trigger test needs the configured semi-auto source gun");
                var actual=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
                var expected=json(mc,"data/guns/"+WEAPON+"_data.json");
                if(Math.abs(actual.getBulletData().getDamageAmount()-expected.getAsJsonObject("bullet").get("damage").getAsFloat())>.0001)
                    throw new AssertionError("Server gun data did not load the converted damage");
            }
            if(ticks==100||ticks==175)mc.options.keyAttack.setDown(true);
            if(ticks==155) {
                mc.options.keyAttack.setDown(false);
                if(triggerShots!=1)throw new AssertionError("Holding semi-auto emitted "+triggerShots+" shots");
            }
            if(ticks==230) {
                mc.options.keyAttack.setDown(false);
                if(triggerShots!=2)throw new AssertionError("Second press failed or repeated: "+triggerShots);
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] TRIGGER_PASS {} two press edges, two shots; hold did not repeat; runtime damage matches resource",WEAPON);
                mc.stop();
            }
            return;
        }
        if("thermal".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){
            if(ticks==115){
                if(com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteBillboardPixelVerified(20))throw new AssertionError("Unbound/zero conditional layer rendered");
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] CONDITIONAL_GATE_PASS unbound and zero input disabled; controlled input enabled from tick 120");
            }
            if(ticks==60){var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=p.serverLevel();
                var stand=new net.minecraft.world.entity.decoration.ArmorStand(level,-1.2,80,0);
                stand.setShowArms(true);stand.setNoGravity(true);stand.setYRot(90);
                stand.setRightArmPose(new net.minecraft.core.Rotations(-90,0,0));
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,p.getMainHandItem().copy());
                level.addFreshEntity(stand);remoteEntity=stand.getId();
            });}
            if((ticks>=100&&ticks<=160&&ticks%10==0)||ticks==235){var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var entity=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid).serverLevel().getEntity(remoteEntity);
                if(entity instanceof net.minecraft.world.entity.LivingEntity living)com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntity(new com.atlanticpho.destiny2mod.network.message.ServerMessageGunShoot(living.getId(),living.getMainHandItem(),com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(living.getMainHandItem()).orElseThrow().getShootInterval(living,com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(living.getMainHandItem()).getFireMode(living.getMainHandItem()))),living);
            });}
            if(ticks==180){
                for(var value:json(mc,"native/"+WEAPON+"_muzzle_flash.json").getAsJsonArray("layers")){
                    var layer=value.getAsJsonObject();
                    if(layer.has("thermal")&&layer.get("thermal").getAsBoolean()&&"third".equals(layer.get("view").getAsString())&&!com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteThermalPixelVerified(layer.get("node").getAsInt()))throw new AssertionError("Source flame not visible from side: "+layer.get("node"));
                    if(layer.has("source_billboard")&&layer.get("source_billboard").getAsBoolean()&&"third".equals(layer.get("view").getAsString())&&!com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteBillboardPixelVerified(layer.get("node").getAsInt()))throw new AssertionError("Source billboard not visible from side: "+layer.get("node"));
                }
                capture(mc,"thermal-side");
                var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{var level=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid).serverLevel();
                    for(int x=-4;x<=3;x++)for(int y=80;y<=84;y++)level.setBlock(new BlockPos(x,y,2),Blocks.RED_CONCRETE.defaultBlockState(),3);
                });
            }
            if(ticks==230){remoteWallDepth=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteDepthSamples;remoteWallDraws=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteFlashRendered;}
            if(ticks==270){
                if(remoteWallDepth<=0||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteDepthSamples!=remoteWallDepth||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteFlashRendered<=remoteWallDraws)throw new AssertionError("Source flame side/wall test failed");
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] THERMAL_PASS {} all third-person source layers visible from side, wall occluded; tracked-entity shot dispatch; conditional layers use explicit test input",WEAPON);mc.stop();
            }
            return;
        }
        if("body".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){
            if(ticks==80)com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.requestPixelProbe("body-idle");
            if(ticks>=100&&ticks<=140&&ticks%10==0)Destiny2Mod.LOGGER.info("[BodyShot] {} {}",ticks,op.shoot());
            if(ticks==142)com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.requestPixelProbe("body-fired");
            if(ticks==160){capture(mc,"body-after-fire");mc.stop();}
            return;
        }
        if("reticle_motion".equals(System.getProperty("destiny2mod.sourceSmokeScope"))) {
            if(ticks==60)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            if(ticks==75)capture(mc,"thirdperson-grip");
            if(ticks==80)mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(ticks==90){verifyReticleProjection();op.aim(true);}
            if(ticks==120) {
                if(!com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.appliedThisFrame)
                    throw new AssertionError("ADS reticle has no current-frame animated capture");
                reticleRestX=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastX;
                reticleRestY=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastY;
                capture(mc,"ads-reticle-rest");
            }
            if(ticks==130)Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] ADS reticle shot={}",op.shoot());
            if(ticks==210) {
                float x=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastX;
                float y=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastY;
                // A rear-mounted sight can move down while the muzzle rises.
                // Co-motion with the rendered optical anchor is checked per
                // frame above; do not impose an invented recoil direction.
                if(reticleSamples<5 || reticlePeak<1 || Math.hypot(x-reticleRestX,y-reticleRestY)>reticlePeak*.3)
                    throw new AssertionError("Reticle did not move/recover: peak="+reticlePeak+" y="+reticlePeakY+" rest="+x+","+y+" frames="+reticleSamples);
                capture(mc,"ads-reticle-recovered");
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] RETICLE_MOTION_PASS {} peakGuiPixels={} peakY={} recovered=({}, {}) frames={}",WEAPON,reticlePeak,reticlePeakY,x,y,reticleSamples);
            }
            if(ticks==215){mc.player.setYRot(mc.player.getYRot()+55);mc.player.setXRot(-18);}
            if(ticks==225) {
                if(!com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.appliedThisFrame ||
                    Math.hypot(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastX-reticleRestX,
                        com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.lastY-reticleRestY)>1)
                    throw new AssertionError("Camera yaw/pitch contaminated resting reticle offset");
                var held=mc.player.getMainHandItem();var synchronizedCopy=held.copy();mc.player.getInventory().setItem(0,synchronizedCopy);
                if(!com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.hasCapture())
                    throw new AssertionError("Inventory synchronization dropped current weapon reticle capture");
                var other=held.copy();other.set(ModDataComponents.WEAPON_INSTANCE_ID.get(),java.util.UUID.randomUUID().toString());
                mc.player.getInventory().setItem(0,other);
                if(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.hasCapture())
                    throw new AssertionError("Different stack reused old reticle capture");
                mc.player.getInventory().setItem(0,held);op.aim(false);
            }
            if(ticks==235) {
                if(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.appliedThisFrame)
                    throw new AssertionError("Hip reticle incorrectly follows ADS motion");
                com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.beginFrame();
                if(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.offset(1.7f)!=null)
                    throw new AssertionError("Stale reticle capture survived frame reset");
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] RETICLE_MOTION_ISOLATION_PASS {}",WEAPON);
                NativeObjectSessionSmoke.verify(mc);
                mc.stop();
            }
            return;
        }
        if(Set.of("reticle","material").contains(System.getProperty("destiny2mod.sourceSmokeScope",""))){
            var set=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getCrosshairs();
            if("reticle".equals(System.getProperty("destiny2mod.sourceSmokeScope"))&&(set==null||set.select(false,0)==null||set.select(false,0).sourceProgram==null))
                throw new AssertionError("Source hip program was not loaded");
            if(ticks==80){verifySourceZoom(mc);capture(mc,"reticle-hip");}
            if(ticks==90)op.aim(true);
            if(ticks==100&&"material".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){
                capture(mc,"vertex-input-neutral");
                com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.vertexProbeMaximum=0;
                com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.vertexInputForTest=1;
            }
            if(ticks==104&&"material".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){
                capture(mc,"vertex-input-one");
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] VERTEX_PROBE controlled input only; maximum model displacement={}",com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.vertexProbeMaximum);
                com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.vertexInputForTest=Float.NaN;
            }
            if(ticks==105)com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.suppressForTest=true;
            if(ticks==110){capture(mc,"reticle-base-only");com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.suppressForTest=false;com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.suppressProgramForTest="d2_lens_gear_cube_v1";}
            if(ticks==115){capture(mc,"reticle-radial-only");com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.suppressProgramForTest="d2_lens_radial_cube_v1";}
            if(ticks==120){capture(mc,"reticle-gear-only");com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.suppressProgramForTest=null;}
            if(ticks==125)com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.requestPixelProbe("ads-distortion");
            if(ticks==130){
                var neutral=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.neutralOpticNdc;
                if(neutral!=null){
                    if(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.authoredEyeThisFrame){
                        if(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.alignmentX!=0
                            ||com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.alignmentY!=0)
                            throw new AssertionError("Authored eye overridden by artwork alignment");
                    }else if(neutral.length()>.004)throw new AssertionError("Fallback optical anchor is off-screen-center: "+neutral);
                    Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] OPTICAL_REFERENCE_PASS {} {}",WEAPON,neutral);
                }
                if("material".equals(System.getProperty("destiny2mod.sourceSmokeScope")) && mc.getResourceManager().getResource(ResourceLocation.parse("destiny2_gunpack:native/"+WEAPON+"_lens.json")).isPresent()){
                    var lens=json(mc,"native/"+WEAPON+"_lens.json");
                    if(!lens.getAsJsonArray("layers").isEmpty() && com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.passedDepthSamples==0)
                        throw new AssertionError("Declared source lens never passed depth: "+WEAPON);
                }
                double zoom=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getIronZoom(mc.player.getMainHandItem());
                double expected=com.atlanticpho.destiny2mod.client.render.NativeGunFov.magnify(worldFovBefore,zoom,1);
                if(!Double.isFinite(worldFov)||Math.abs(worldFov-expected)>.1)throw new AssertionError("World ADS zoom expected="+expected+" actual="+worldFov);
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] WORLD_ZOOM_PASS zoom={} fov={}",zoom,worldFov);
                var hand=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getNativeHandFov();
                if(hand!=null){
                    double handExpected=hand.resolve(handFovBefore,1);
                    if(!Double.isFinite(handFov)||Math.abs(handFov-handExpected)>.1)throw new AssertionError("Hand FOV expected="+handExpected+" actual="+handFov);
                    Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] SOURCE_HAND_FOV_PASS before={} hand={} world={} (native visual parity not asserted)",handFovBefore,handFov,worldFov);
                }
                if(set.select(true,1)!=set.select(false,1))throw new AssertionError("ADS priority");
                capture(mc,"reticle-ads");op.aim(false);
            }
            if(ticks>=150&&ticks<190){mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(true);mc.player.setSprinting(true);}
            if(ticks==175){
                if(!mc.player.isSprinting())throw new AssertionError("Sprint input did not reach MC");
                var sprint=set.select(true,0);
                if(sprint!=null && sprint.sourceProgram!=null && "80A9F02F".equals(sprint.sourceProgram.sourceTag))
                    throw new AssertionError("Rejected shared dot still assigned to sprint");
                capture(mc,"reticle-sprint-fallback");
            }
            if(ticks==190){mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);mc.player.setSprinting(false);}
            if(ticks==215)capture(mc,"reticle-return-hip");
            if(ticks==230){
                if("material".equals(System.getProperty("destiny2mod.sourceSmokeScope")))Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] MATERIAL_PASS {} forward pass / ADS / source FOV",WEAPON);
                else Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] RETICLE_PASS {} source hip / preserved ADS / MC sprint fallback (original sprint resource unresolved)",WEAPON);
                mc.stop();
            }
            return;
        }
        if(ticks==80){
            capture(mc,"idle");
            var gunId=ResourceLocation.parse("destiny2_gunpack:"+WEAPON);
            var rarity=((com.atlanticpho.destiny2mod.item.GunItem)mc.player.getMainHandItem().getItem()).getFixedRarity();
            var selected=com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.firstSlots(gunId,rarity);
            try(var stream=SourceWeaponClientSmoke.class.getResourceAsStream("/data/destiny2_gunpack/weapon_perk_pools/"+WEAPON+".json")){
                var pool=JsonParser.parseReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                if(pool.has("source_perks")){
                    var stored=mc.player.getMainHandItem().get(ModDataComponents.WEAPON_PERK_DATA.get());
                    if(stored==null)throw new AssertionError("Source perk definitions loaded but actual ITEM has no perk component");
                    for(var e:pool.getAsJsonArray("source_perks")){
                        var row=e.getAsJsonObject();var id=row.get("id").getAsString();
                        var definition=com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.getPerk(id);
                        if(definition==null||!"SOURCE_METADATA".equals(definition.type())||!definition.params().isEmpty())throw new AssertionError("Missing/inactive metadata contract "+id);
                        if(mc.getResourceManager().getResource(ResourceLocation.parse(definition.icon())).isEmpty())throw new AssertionError("Missing perk icon "+id);
                    }
                    if(pool.has("fixed_archetype")&&(selected==null||!pool.get("fixed_archetype").getAsString().equals(String.valueOf(selected.archetype()))))throw new AssertionError("Missing exotic intrinsic");
                    for(String key:List.of("barrel","magazine"))if(pool.getAsJsonObject("initial_plugs").has(key)){
                        var actual=key.equals("barrel")?selected.barrel():selected.magazine();
                        if(!pool.getAsJsonObject("initial_plugs").get(key).getAsString().equals(String.valueOf(actual)))throw new AssertionError("Missing fixed part "+key);
                    }
                    Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] PERK_METADATA_PASS {} definitions={} selected={}",WEAPON,pool.getAsJsonArray("source_perks").size(),selected);
                }
            }catch(java.io.IOException e){throw new IllegalStateException(e);}
        }
        if(ticks==100)Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] shoot={}",op.shoot());
        if(ticks==102)capture(mc,"shot");
        if(ticks==140)op.reload();
        if(ticks==158)capture(mc,"reload");
        if(ticks==220)op.aim(true);
        // A one-round weapon auto-reloads after the ADS shot. Exercise its ADS
        // airborne hold before that shot instead of asserting aim during reload.
        if(ticks==235&&initialAmmo==1)mc.player.jumpFromGround();
        if(ticks==240)com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.suppressForTest=true;
        if(ticks==245){capture(mc,"lens-disabled");com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.suppressForTest=false;}
        if(ticks==250)capture(mc,"ads");
        if(ticks==255){flashBeforeAds=com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.renderedLayers;depthBeforeAds=com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.passedDepthSamples;op.shoot();}
        if(ticks==265&&initialAmmo>1)mc.player.jumpFromGround();
        if(ticks==270)capture(mc,"ads-jump");
        if(ticks==295)op.aim(false);
        if(ticks>=320&&ticks<400){mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(true);mc.player.setSprinting(true);}
        if(ticks==348)capture(mc,"sprint");
        if(ticks==350)op.draw(ItemStack.EMPTY); // replace animation context while movement remains run
        if(ticks==398){
            var moved=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
            if(moved!=null&&moved.getTransitionTo()!=null)moved=moved.getTransitionTo();
            if(moved==null||!clips.get("sprint_loop").contains(moved.getAnimation().name))throw new AssertionError("Draw while sprinting lost run input");
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] SPRINT_REDRAW_PASS {}",WEAPON);
        }
        if(ticks==400){mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);mc.player.setSprinting(false);}
        var display=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow();
        var runner=display.getAnimationStateMachine().getAnimationController().getAnimation(0);
        if(runner!=null){
            if(runner.getTransitionTo()!=null)runner=runner.getTransitionTo();String name=runner.getAnimation().name;
            if(ticks>=100&&ticks<=120&&clips.get("fire").contains(name))fireClip=true;
            if(ticks>=140&&ticks<=195&&(clips.get("reload_full").contains(name)||clips.get("reload_empty").contains(name)))reloadClip=true;
            if(initialAmmo==1 ? ticks>=238&&ticks<=254 : ticks>=268&&ticks<=290){
                boolean aimIdle=clips.get("iron_sight_idle").contains(name);
                boolean finishingShot=clips.get("fire").contains(name)&&ticks<=adsShotEnd;
                if(!aimIdle&&!finishingShot)throw new AssertionError("ADS jump unexpectedly changed pose: "+name);
                if(!mc.player.onGround()&&aimIdle)adsAir=true;
            }
            if(ticks>=330&&ticks<400&&clips.get("sprint_loop").contains(name)){
                sprintSamples++;long progress=runner.getProgressNs();
                if(sprintProgress>=0&&progress!=sprintProgress)sprintAdvanced=true;sprintProgress=progress;
            }
            if(ticks%20==0)Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] tick={} clip={} progress={} ammo={}",ticks,name,runner.getProgressNs(),mc.player.getMainHandItem().get(ModDataComponents.GUN_AMMO.get()));
        }
        int ammo=mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
        if(ticks>=105&&ticks<140&&ammo<initialAmmo)shot=true;
        if(ticks>200&&ticks<255&&shot&&ammo==com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(mc.player.getMainHandItem()))reloaded=true;
        if(ticks==80||ticks==250){
            var muzzle=com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture.forShot(mc.player.getMainHandItem());
            if(!com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.valid(muzzle))throw new AssertionError("Invalid muzzle "+muzzle);
            // Side-mounted optics legitimately leave the barrel off the optical
            // axis. Test the owned muzzle and server convergence, not screen X=0.
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] muzzle tick={} offset={}",ticks,muzzle);
        }
        if(ticks==430)mc.player.jumpFromGround();
        if(ticks==438)capture(mc,"hip-jump");
        if(ticks==475){mc.player.getAbilities().flying=true;mc.player.onUpdateAbilities();}
        if(ticks==480)mc.player.setDeltaMovement(0,.2,0);
        if(ticks==495)capture(mc,"hip-flight");
        if(ticks==438||ticks==495){
            var offset=com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleCapture.forShot(mc.player.getMainHandItem());
            // Positive muzzle elevation admitted origin-centred response clips
            // as full holding poses. Both native hip hold and its response must
            // keep the muzzle in front of the player, below the view centre.
            if(offset==null||offset.y>.1||offset.y<-.5||offset.z>-.5)
                throw new AssertionError("Airborne camera displaced: "+offset);
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] AIR tick={} muzzle={}",ticks,offset);
        }
        if(ticks==500&&"base".equals(System.getProperty("destiny2mod.sourceSmokeScope")))mc.setScreen(new com.atlanticpho.destiny2mod.client.gui.GunRefitScreen(mc.player.getMainHandItem()));
        if(ticks==508&&"base".equals(System.getProperty("destiny2mod.sourceSmokeScope")))capture(mc,"perks");
        if(ticks==515){
            if(!shot||!reloaded||!fireClip||!reloadClip||!sprintAdvanced||sprintSamples<5||!adsAir)
                throw new AssertionError("shot="+shot+" reload="+reloaded+" fireClip="+fireClip+" reloadClip="+reloadClip+" sprint="+sprintAdvanced+" samples="+sprintSamples+" adsAir="+adsAir);
            if("base".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] BASE_PASS {}: ammo/fire/reload/native clips/sprint/ADS air/hip flight/muzzle; VFX and multiplayer untested",WEAPON);
                mc.stop();return;
            }
            if(!flashCaptured||!adsFlashCaptured)throw new AssertionError("Source muzzle layers missing in hip or ADS");
            mc.player.getAbilities().flying=false;mc.player.onUpdateAbilities();
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=player.serverLevel();
                player.teleportTo(level,0,80,4,180,0);
                for(int x=-2;x<=2;x++)for(int y=80;y<=84;y++)level.setBlock(new BlockPos(x,y,3),Blocks.RED_CONCRETE.defaultBlockState(),3);
            });
        }
        if(ticks==552)capture(mc,"wall-before");
        if(ticks==560){
            thermalBeforeWall=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.localThermalDepthSamples;
            thermalDrawsBeforeWall=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.localThermalRendered;
            flashBeforeWall=com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.renderedLayers;
            depthBeforeWall=com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.passedDepthSamples;
            if(depthBeforeWall<=0)throw new AssertionError("Unobstructed muzzle flash never passed depth test");
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] wall shot={}",op.shoot());
        }
        if(ticks==585){
            if(!wallFlashCaptured)throw new AssertionError("No wall shot frame");
            if("flash".equals(System.getProperty("destiny2mod.sourceSmokeScope"))){
                for(var value:json(mc,"native/"+WEAPON+"_muzzle_flash.json").getAsJsonArray("layers")){
                    var layer=value.getAsJsonObject();
                    if(layer.has("source_billboard")&&layer.get("source_billboard").getAsBoolean()&&"first".equals(layer.get("view").getAsString())&&!com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.localBillboardPixelVerified(layer.get("node").getAsInt()))throw new AssertionError("First-person source billboard not visible: "+layer.get("node"));
                    if(layer.has("thermal")&&layer.get("thermal").getAsBoolean()&&"first".equals(layer.get("view").getAsString())){
                        if(!com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.thermalPixelVerified(layer.get("node").getAsInt())&&!com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.thermalAngularRejected.contains(layer.get("node").getAsInt()))throw new AssertionError("Thermal layer neither visible nor rejected by source angle: "+layer.get("node"));
                        if(com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.localThermalDepthSamples!=thermalBeforeWall||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.localThermalRendered<=thermalDrawsBeforeWall)throw new AssertionError("Thermal layer wall occlusion failed");
                    }
                }
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] FLASH_PASS {} hip/ADS visible, opaque-wall depth rejection",WEAPON);
                mc.stop();return;
            }
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var level=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid).serverLevel();
                for(int x=-2;x<=2;x++)for(int y=80;y<=84;y++)level.setBlock(new BlockPos(x,y,3),Blocks.AIR.defaultBlockState(),3);
            });
        }
        if(ticks==605)op.aim(true);
        if(ticks==640)com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.requestPixelProbe("forward");
        if(ticks==645)capture(mc,"lens-forward");
        if(ticks==650)mc.player.setYRot(mc.player.getYRot()+50);
        if(ticks==675)com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.requestPixelProbe("turned");
        if(ticks==680)capture(mc,"lens-turned");
        if(ticks==700){
            var lens=mc.getResourceManager().getResource(ResourceLocation.parse("destiny2_gunpack:native/"+WEAPON+"_lens.json"));
            if(lens.isPresent()&&json(mc,"native/"+WEAPON+"_lens.json").getAsJsonArray("layers").size()>0
                &&com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.passedDepthSamples==0)throw new AssertionError("Native lens never passed depth test");
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] lens meshes={} visibleSamples={}",com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.renderedMeshes,com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.passedDepthSamples);
            if(mc.getResourceManager().getResource(ResourceLocation.parse("destiny2_gunpack:native/"+WEAPON+"_world_effects.json")).isEmpty()){
                Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] PASS {}: fire/reload/sprint/air, hip+ADS flash, wall shot, lens",WEAPON);mc.stop();
            }else{
                if(!smokeCaptured||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.casingsRendered==0)throw new AssertionError("Source smoke/casing never rendered");
                if(!com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.localSmokePixelVerified)throw new AssertionError("Local smoke changed no visible pixels");
                if(com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.brakeDepthSamples==0)throw new AssertionError("Brake flash never passed depth");
                Destiny2Mod.LOGGER.info("[LocalEffectsAcceptance] smokePixels=true brakeDraws={} brakeDepth={}",com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.brakeRendered,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.brakeDepthSamples);
                op.aim(false);var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var level=p.serverLevel();p.teleportTo(level,0,80,4,180,0);
                    var stand=new net.minecraft.world.entity.decoration.ArmorStand(level,-1.2,80,0);
                    stand.setShowArms(true);stand.setNoGravity(true);stand.setYRot(0);
                    stand.setRightArmPose(new net.minecraft.core.Rotations(-90,0,0));
                    stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,p.getMainHandItem().copy());
                    level.addFreshEntity(stand);remoteEntity=stand.getId();
                });
            }
        }
        if((ticks>=725&&ticks<=755&&ticks%10==5)||ticks==795){var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var level=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid).serverLevel();var entity=level.getEntity(remoteEntity);
            if(entity instanceof net.minecraft.world.entity.LivingEntity living)
                com.atlanticpho.destiny2mod.network.NetworkHandler.sendToTrackingEntity(new com.atlanticpho.destiny2mod.network.message.ServerMessageGunShoot(living.getId(),living.getMainHandItem(),com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(living.getMainHandItem()).orElseThrow().getShootInterval(living,com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(living.getMainHandItem()).getFireMode(living.getMainHandItem()))),living);
        });}
        if(ticks==765){var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var level=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid).serverLevel();
            for(int x=-3;x<=0;x++)for(int y=80;y<=84;y++)level.setBlock(new BlockPos(x,y,2),Blocks.RED_CONCRETE.defaultBlockState(),3);
        });}
        if(ticks==790){remoteWallDepth=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteDepthSamples;remoteWallDraws=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteFlashRendered;
            remoteSmokeWallDepth=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteSmokeDepthSamples;remoteSmokeWallDraws=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteSmokeRendered;
            axialWallDepth=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.axialDepthSamples;axialWallDraws=com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.axialRendered;}
        if(ticks==825){
            Destiny2Mod.LOGGER.info("[WorldEffectProbe] depth totals smoke={} casing={} remote={} calls={}",com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.smokeDepthSamples,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.casingDepthSamples,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteDepthSamples,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteFlashRendered);
            if(!remoteCaptured)throw new AssertionError("Remote source flash never rendered");
            if(com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.smokeDepthSamples==0||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.casingDepthSamples==0)throw new AssertionError("World smoke/casing never passed depth");
            if(com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteDepthSamples!=remoteWallDepth||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteFlashRendered<=remoteWallDraws)throw new AssertionError("Remote flash wall occlusion failed");
            if(remoteSmokeWallDepth==0||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteSmokeDepthSamples!=remoteSmokeWallDepth||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteSmokeRendered<=remoteSmokeWallDraws)throw new AssertionError("Remote smoke visibility/wall occlusion failed");
            Destiny2Mod.LOGGER.info("[RemoteSmokeAcceptance] draws={} depth={} wallPassed=true",com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteSmokeRendered,remoteSmokeWallDepth);
            if(axialWallDepth==0||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.axialDepthSamples!=axialWallDepth||com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.axialRendered<=axialWallDraws)throw new AssertionError("Axial flash visibility/wall occlusion failed");
            Destiny2Mod.LOGGER.info("[AxialFlashAcceptance] draws={} depth={} wallPassed=true",com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.axialRendered,axialWallDepth);
            capture(mc,"remote-casings");
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] world smoke={} casings={} remote={} starts={} missing={}",com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.smokeRendered,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.casingsRendered,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteFlashRendered,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.shotsStarted,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.missingSockets);
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] world depth smoke={} casings={} remote={}",com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.smokeDepthSamples,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.casingDepthSamples,com.atlanticpho.destiny2mod.client.render.NativeWeaponEffects.remoteDepthSamples);
            Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] PASS {}: source actions/lens/spatial flash, smoke/casings and tracked-entity shot packet",WEAPON);mc.stop();
        }
    }
    private static void verifySourceZoom(Minecraft mc){
        var config=json(mc,"display/guns/"+WEAPON+"_display.json");
        if(!config.has("source_zoom"))return;
        var profile=config.getAsJsonObject("source_zoom");
        var stack=mc.player.getMainHandItem();var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
        float expected=profile.get("base").getAsFloat();
        for(var row:profile.getAsJsonArray("slots")){
            var s=row.getAsJsonObject();expected+=s.getAsJsonObject("values").get(s.get("initial").getAsString()).getAsFloat();
        }
        float divisor=profile.get("divisor").getAsFloat();var defaults=stack.copy();
        defaults.remove(ModDataComponents.WEAPON_PERK_DATA.get());
        if(Math.abs(display.getIronZoom(defaults)-Math.clamp(expected/divisor,1,20))>1e-5)throw new AssertionError("Initial Zoom counted incorrectly");
        int alternatives=0;
        for(var row:profile.getAsJsonArray("slots")){
            var s=row.getAsJsonObject();if(!s.has("column")||s.get("column").isJsonNull()||!s.get("column").getAsString().equals("barrels"))continue;
            var values=s.getAsJsonObject("values");float initial=values.get(s.get("initial").getAsString()).getAsFloat();
            for(var entry:values.entrySet()){
                String id="source_"+entry.getKey();
                if(com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.getPerk(id)==null)continue;
                var test=defaults.copy();
                test.set(ModDataComponents.WEAPON_PERK_DATA.get(),new com.atlanticpho.destiny2mod.component.WeaponPerkData(
                    null,ResourceLocation.fromNamespaceAndPath("destiny2mod",id),null,
                    java.util.List.of(),0,java.util.List.of(),0,java.util.List.of(),0,0,0,0,
                    com.atlanticpho.destiny2mod.component.WeaponPerkData.MasterworkStat.RANGE,java.util.List.of()));
                float want=Math.clamp((expected-initial+entry.getValue().getAsFloat())/divisor,1,20);
                if(Math.abs(display.getIronZoom(test)-want)>1e-5)throw new AssertionError("Per-stack Zoom mismatch "+id);
                if(Math.abs(display.getIronZoom(defaults)-Math.clamp(expected/divisor,1,20))>1e-5)throw new AssertionError("Zoom leaked between items");
                alternatives++;
            }
        }
        Destiny2Mod.LOGGER.info("[SourceWeaponSmoke] PERK_ZOOM_PASS alternatives={} default={}",alternatives,display.getIronZoom(defaults));
    }

    private static void verifyReticleProjection() {
        var projection=new org.joml.Matrix4f().perspective((float)(Math.PI/2),1,.05f,100);
        var zero=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.projectOffset(new org.joml.Matrix4f(),projection,2);
        var shift=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.projectOffset(new org.joml.Matrix4f().translation(.2f,.4f,0),projection,2);
        var recoil=com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.projectOffset(new org.joml.Matrix4f().rotateX(.2f),projection,2);
        if(zero==null || zero.length()>1e-6 || shift==null || Math.abs(shift.x-.1)>1e-5 || Math.abs(shift.y-.2)>1e-5 || recoil==null || recoil.y<=0)
            throw new AssertionError("Reticle projection identity/translation/rotation failed");
        if(com.atlanticpho.destiny2mod.client.render.AdsReticleMotion.projectOffset(new org.joml.Matrix4f().translation(0,0,3),projection,2)!=null)
            throw new AssertionError("Behind-camera reticle accepted");
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,"source-"+WEAPON+"-"+name+".png",mc.getMainRenderTarget(),m->{});}
}
