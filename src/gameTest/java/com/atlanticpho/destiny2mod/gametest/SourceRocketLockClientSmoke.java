package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.ShootResult;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Real MC ADS / server LOS dwell / actual missile packets feed the production
 * source graph. No packet, source channel, animation clock or source CB is injected. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceRocketLockClientSmoke {
    private static int stage,age,startup,fireFrames,firingStepFrames,sourceFrames,partialFrames,zeroFrames,hipSettledTicks;
    private static UUID owner;
    private static volatile String instance,newInstance,failure;
    private static volatile boolean prepared,wallReady,replaced;
    private static volatile int targetId;
    private static volatile int secondTargetId;
    private static boolean independentProgress;
    private static int hudFrames;
    private static float secondAnchor;
    private static boolean offscreenObserved,movementObserved;
    private static volatile int formalServerMagazineBefore=-1,formalServerMinimumMagazine=Integer.MAX_VALUE;
    private static volatile long serverTick,wallTick;
    private static volatile List<UUID> serverLocks=List.of();
    private static volatile String serverAdmission="";
    private static ItemStack original=ItemStack.EMPTY;
    private static boolean retained,sawLoss,sawSwitch,sawReplacement;
    private static long drawsBefore,launches,launchBase;
    private static long muzzleBefore,muzzleStartedBefore,missingSocketsBefore,audioBefore,recoilBefore,animationBefore;
    private static int formalFireEvents;
    private static volatile int formalServerRequests;
    private static int formalConsumerBase,formalReceiptBase;
    private static com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine shotAnimation;
    private static int warmLaunchReceiptBase;
    private static final Set<Long> phaseLaunchesRendered=new HashSet<>();
    private static final JsonArray states=new JsonArray();
    private static final JsonArray firingTimeline=new JsonArray();
    private static final JsonArray prewarmTimeline=new JsonArray();
    private static final JsonObject result=new JsonObject();
    private static long opaqueSampledFrames;
    private static Map<String,Object> opaqueEvidence=Map.of();
    private static java.util.concurrent.CompletableFuture<JsonObject> resourceReload;
    private static final String FIXTURE_TAG="D2EyesLockSmokeTarget";
    private static final Map<String,Long> firingStepsByRoute=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"rocket_lock".equals(System.getProperty("destiny2mod.sourceSmokeScope",""));}
    private static void check(boolean yes,String why){if(!yes)throw new AssertionError("Eyes lock "+why+" stage="+stage+" age="+age+" server="+serverTick+" locks="+serverLocks+" admission="+serverAdmission);}
    private static void next(int value){stage=value;age=0;}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> action){
        mc.getSingleplayerServer().execute(()->{try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);
            check(p!=null,"owner exists");action.accept(p);
        }catch(Throwable t){failure=t.toString();Destiny2Mod.LOGGER.error("[SourceRocketLockClient] SERVER_FAIL",t);}});
    }
    private static ItemStack create(){var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_2399110176").value());
        ((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
        stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),20);return stack;}
    private static void select(Minecraft mc,int slot){mc.player.getInventory().selected=slot;
        mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));}
    @SubscribeEvent public static void observe(PlayerTickEvent.Post event){
        if(!enabled()||owner==null||!(event.getEntity() instanceof ServerPlayer p)||!owner.equals(p.getUUID()))return;
        serverTick=p.level().getGameTime();serverLocks=List.copyOf(SourceRocketTracking.lockedTargets(p));
        serverAdmission="aim="+com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynAimingProgress()
            +",synReload="+com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynReloadState().getStateType()
            +",reloadUntil="+p.getData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get())+",pending="+p.getPersistentData().getLong("d2_native_auto_reload_at")
            +",ammo="+p.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
        if(stage==6)formalServerMinimumMagazine=Math.min(formalServerMinimumMagazine,
            p.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0));
    }
    @SubscribeEvent public static void observeFire(com.atlanticpho.destiny2mod.api.event.common.GunFireEvent event){
        if(enabled()&&(stage==5||stage==6)&&event.getLogicalSide().isClient()&&event.getShooter()==Minecraft.getInstance().player
            &&instance.equals(ShotContext.weaponId(event.getGunItemStack())))formalFireEvents++;
    }
    @SubscribeEvent public static void observeRequest(com.atlanticpho.destiny2mod.api.event.common.GunShootEvent event){
        if(enabled()&&(stage==5||stage==6)&&event.getLogicalSide().isServer()&&owner.equals(event.getShooter().getUUID())
            &&instance.equals(ShotContext.weaponId(event.getGunItemStack())))formalServerRequests++;
    }
    private static void wall(Minecraft mc,boolean solid){wallReady=false;server(mc,p->{
        for(int x=-2;x<=2;x++)for(int y=80;y<=84;y++)p.serverLevel().setBlockAndUpdate(new BlockPos(x,y,6),
            (solid?Blocks.STONE:Blocks.AIR).defaultBlockState());wallTick=p.level().getGameTime();wallReady=true;});}
    private static SourceRocketVisualState.Snapshot current(Minecraft mc){return SourceRocketVisualState.snapshot(mc.player,mc.player.getMainHandItem());}
    private static void capture(Minecraft mc,String state){
        try{var path=mc.gameDirectory.toPath().resolve("screenshots/rocket-lock-"+state+".png");Files.createDirectories(path.getParent());
            try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(path);}
            var row=new JsonObject();row.addProperty("state",state);row.addProperty("server_tick",serverTick);
            row.add("authoritative",new Gson().toJsonTree(current(mc)));row.add("consumed_graph",new Gson().toJsonTree(NativeObjectChannels.renderSnapshot(mc.player,mc.player.getMainHandItem())));
            row.add("original_step_receipt",new Gson().toJsonTree(NativeObjectChannels.renderConsumptionSnapshot(mc.player,mc.player.getMainHandItem())));
            row.addProperty("screenshot",path.toAbsolutePath().toString());states.add(row);
            row.add("actual_target_hud",new Gson().toJsonTree(SourceTargetHudRenderer.witnessesForTest()));
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!enabled()||stage<2||stage==13||stage==14||stage==15)return;var mc=Minecraft.getInstance();if(mc.player==null)return;
        var hud=SourceTargetHudRenderer.witnessesForTest();
        if(!hud.isEmpty()){hudFrames++;for(var w:hud)check(Float.isFinite(w.x())&&Float.isFinite(w.y())&&(!w.acquired()||w.rectangles()>0),"finite actual target HUD geometry (authored onset is transparent)");}
        if(stage==18&&hud.stream().anyMatch(w->w.target()==targetId&&w.acquired())
            &&hud.stream().anyMatch(w->w.target()==secondTargetId&&!w.acquired()&&w.progress()>0&&w.progress()<1))independentProgress=true;
        check(org.lwjgl.opengl.GL11.glGetError()==0,"actual HUD/world GL state");
        var channels=NativeObjectChannels.renderSnapshot(mc.player,mc.player.getMainHandItem());
        var value=channels.get("CF0637C7");if(value==null)return;sourceFrames++;
        if(MeshShaders.isIrisShaderPackInUse()){
            opaqueEvidence=SourceOpaquePbrAtlas.snapshotForTest();opaqueSampledFrames++;
        }
        for(var entry:channels.values())for(float lane:entry)check(Float.isFinite(lane),"finite consumed source graph");
        if(value[0]>0&&value[0]<1)partialFrames++;if(value[0]==0)zeroFrames++;
        var receipt=NativeObjectChannels.renderConsumptionSnapshot(mc.player,mc.player.getMainHandItem());
        if(!receipt.isEmpty()){
            var route=(String)receipt.get("route");long firingSteps=((Number)receipt.get("firing_steps")).longValue();
            long previous=firingStepsByRoute.getOrDefault(route,0L);firingStepsByRoute.put(route,firingSteps);
            if(stage==6&&firingSteps>previous)firingStepFrames++;
        }
        var fired=channels.get("59E4FF8D");if(stage==6&&fired!=null&&fired[0]>0)fireFrames++;
        if(stage==5||stage==6||stage==16||stage==17){
            var row=new JsonObject();row.addProperty("server_tick",serverTick);row.addProperty("client_tick",mc.level.getGameTime());
            row.addProperty("render_nanos",System.nanoTime());row.add("rockets",new Gson().toJsonTree(current(mc)));
            row.add("native_phase",new Gson().toJsonTree(NativeMaterialFiringInput.snapshot(mc.player)));
            row.addProperty("server_reload",com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType().name());
            row.addProperty("client_reload",IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading);
            row.add("actual_consumed_59",new Gson().toJsonTree(fired));row.add("step_receipt",new Gson().toJsonTree(receipt));
            if(stage==16||stage==17)prewarmTimeline.add(row);else firingTimeline.add(row);
            if(stage==6){
                var phase=NativeMaterialFiringInput.snapshot(mc.player);var rockets=current(mc);
                if(phase!=null&&phase.phase()==1){
                    check(!com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player)
                        .getSynReloadState().getStateType().isReloading()&&!IClientPlayerGunOperator.fromLocalPlayer(mc.player)
                        .getDataHolder().clientReloading,"real volley phase precedes reload");
                    if(fired!=null&&fired[0]>0&&rockets!=null&&rockets.launches()>launchBase)
                        phaseLaunchesRendered.add(rockets.launches()-launchBase);
                }
            }
        }
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        if(stage==13){mc.stop();return;}age++;check(age<500,"stage timeout");
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        switch(stage){
            case 0->{mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.renderDistance().set(4);
                mc.options.framerateLimit().set(60);mc.options.fov().set(70);owner=mc.player.getUUID();
                check(!NativeProjectileEffects.pixelProbeEnabled(),"unrelated full-screen projectile pixel probes excluded");
                result.addProperty("full_screen_projectile_pixel_probe_excluded",true);
                server(mc,p->{var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                    // This scope runs only in a disposable client-smoke world.
                    // Old million-health fixtures must not add a second lock.
                    for(var old:level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class,
                            new net.minecraft.world.phys.AABB(-3,79,-3,4,86,16),
                            entity->entity.getTags().contains(FIXTURE_TAG)||entity.getTags().contains("D2RangeTarget")))old.discard();
                    for(int x=-3;x<=3;x++)for(int z=-3;z<=15;z++){level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                        for(int y=80;y<=85;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());}
                    p.setGameMode(GameType.CREATIVE);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();
                    var weapon=create();instance=ShotContext.weaponId(weapon);p.getInventory().setItem(0,weapon);p.getInventory().selected=0;
                    p.connection.teleport(.5,80,.5,0,0);p.connection.resetPosition();p.inventoryMenu.broadcastChanges();
                    var target=EntityType.ZOMBIE.create(level);target.setNoAi(true);target.setNoGravity(true);target.setInvulnerable(true);
                    // The real six-missile volley must not remove the target needed
                    // by the later replacement/reacquisition assertions.
                    target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1_000_000);
                    target.setHealth(1_000_000);
                    target.addTag("D2RangeTarget");target.addTag(FIXTURE_TAG);target.setPos(.5,80.7,12.5);level.addFreshEntity(target);targetId=target.getId();prepared=true;});next(1);}
            case 1->{if(!prepared||age<60||!instance.equals(ShotContext.weaponId(mc.player.getMainHandItem()))||mc.level.getEntity(targetId)==null)return;
                original=mc.player.getMainHandItem();check(SourceRocketTrackingProfile.of(original)!=null,"source tracking profile installed");
                drawsBefore=NativeLensRenderer.renderedMeshes;op.aim(false);
                warmLaunchReceiptBase=SourceRocketVisualState.launchReceiptsForTest().size();next(16);}
            case 16->{op.aim(false);check(op.shoot()==ShootResult.SUCCESS,"real prewarm trigger accepted");next(17);}
            case 17->{op.aim(false);
                int accepted=SourceRocketVisualState.launchReceiptsForTest().size()-warmLaunchReceiptBase;
                check(accepted<=6,"one prewarm receipt per real bolt");if(accepted!=6)return;
                var phase=NativeMaterialFiringInput.snapshot(mc.player);
                boolean loading=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player)
                    .getSynReloadState().getStateType().isReloading()||op.getDataHolder().clientReloading;
                if(loading||phase==null||phase.phase()==1||phase.pending()!=0
                    ||mc.player.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0)<=0)return;
                result.addProperty("real_prewarm_missile_packets",accepted);
                result.addProperty("real_prewarm_reload_finished",true);result.add("actual_prewarm_timeline",prewarmTimeline);
                op.aim(true);next(2);}
            case 2->{op.aim(true);var s=current(mc);if(s==null||s.progress()<1||!s.targets().contains(targetId)||age<15)return;
                check(!serverLocks.isEmpty(),"real server acquired target");
                check(SourceTargetHudRenderer.witnessesForTest().stream().anyMatch(w->w.target()==targetId&&w.acquired()&&!w.offscreen()),"original HUD actually draws acquired enemy");
                capture(mc,"acquired");server(mc,p->{var target=EntityType.ZOMBIE.create(p.serverLevel());target.setNoAi(true);target.setNoGravity(true);target.setInvulnerable(true);
                    target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1_000_000);target.setHealth(1_000_000);
                    target.addTag("D2RangeTarget");target.addTag(FIXTURE_TAG);target.setPos(1.5,80.7,12.5);p.serverLevel().addFreshEntity(target);secondTargetId=target.getId();});next(18);}
            case 18->{op.aim(true);var s=current(mc);if(s==null||!s.targets().contains(secondTargetId)||age<15)return;
                check(independentProgress,"second enemy acquisition has independent rendered progress while first remains acquired");
                check(SourceTargetHudRenderer.witnessesForTest().size()==2,"two actual enemy-attached HUD instances");
                capture(mc,"two-acquired");mc.player.setYRot(80);next(19);}
            case 19->{op.aim(true);mc.player.setYRot(80);if(age<8)return;
                check(SourceTargetHudRenderer.witnessesForTest().size()==2&&SourceTargetHudRenderer.witnessesForTest().stream().allMatch(w->w.offscreen()&&w.rectangles()==4),"original offscreen branch during retain window");
                offscreenObserved=true;capture(mc,"offscreen-retained");mc.player.setYRot(0);next(20);}
            case 20->{op.aim(true);mc.player.setYRot(0);if(age<8)return;
                var w=SourceTargetHudRenderer.witnessesForTest().stream().filter(v->v.target()==secondTargetId&&!v.offscreen()).findFirst();if(w.isEmpty())return;
                secondAnchor=w.get().x();server(mc,p->{var target=p.serverLevel().getEntity(secondTargetId);target.setPos(2,80.7,12.5);});next(21);}
            case 21->{op.aim(true);if(age<8)return;var w=SourceTargetHudRenderer.witnessesForTest().stream().filter(v->v.target()==secondTargetId&&!v.offscreen()).findFirst();
                check(w.isPresent()&&w.get().x()<secondAnchor-1,"HUD follows actual target movement through world projection");
                movementObserved=true;capture(mc,"moving-target");wall(mc,true);next(3);}
            case 3->{op.aim(true);if(!wallReady)return;var s=current(mc);
                if(serverTick-wallTick<20&&s!=null&&s.targets().contains(targetId))retained=true;
                if(serverTick-wallTick<45||s==null||s.progress()!=0||!s.targets().isEmpty())return;
                check(retained,"server retain window precedes LOS loss");check(serverLocks.isEmpty(),"actual collider LOS expires lock");
                check(SourceTargetHudRenderer.witnessesForTest().isEmpty(),"LOS expiry removes target HUD");
                sawLoss=true;capture(mc,"occluded-lost");wall(mc,false);next(4);}
            case 4->{op.aim(true);if(!wallReady)return;var s=current(mc);if(s==null||s.progress()!=1||!s.targets().contains(targetId)||age<15)return;
                capture(mc,"reacquired");SourceOpaquePbrRuntimeWitness.beginWarm(mc.player.getMainHandItem(),"ads_volley",Set.of("80CFB975"));
                server(mc,p->{formalServerMagazineBefore=p.getMainHandItem().getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
                    formalServerMinimumMagazine=formalServerMagazineBefore;});next(5);}
            case 5->{op.aim(true);if(formalServerMagazineBefore<0)return;var s=current(mc);launchBase=s==null?0:s.launches();
                muzzleBefore=NativeWeaponEffects.shotsQueued;
                muzzleStartedBefore=NativeWeaponEffects.shotsStarted;missingSocketsBefore=NativeWeaponEffects.missingSockets;
                audioBefore=com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.shotAnnouncements;
                recoilBefore=com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.appliedShots;
                var machine=com.atlanticpho.destiny2mod.api.TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getAnimationStateMachine();
                check(machine instanceof com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine,"owned original shot animation installed");
                shotAnimation=(com.atlanticpho.destiny2mod.client.animation.statemachine.NativeSourceStateMachine)machine;
                animationBefore=shotAnimation.confirmedLocalShots;
                formalConsumerBase=com.atlanticpho.destiny2mod.client.gameplay.SourceRocketShotPresentation.eventsForTest().size();
                formalReceiptBase=SourceRocketVisualState.launchReceiptsForTest().size();
                check(op.shoot()==ShootResult.SUCCESS,"real trigger accepted");next(6);}
            case 6->{op.aim(true);var s=current(mc);if(s==null)return;long accepted=s.launches()-launchBase;
                check(accepted>=0&&accepted<=6,"one launch event per actual missile");
                if(accepted!=6||age<35)return;launches=accepted;check(fireFrames>0,"original firing graph consumed real native volley phase");
                check(serverLocks.isEmpty()&&s.targets().isEmpty()&&SourceTargetHudRenderer.witnessesForTest().isEmpty(),"completed volley clears enemy HUD while actual reload prevents reacquisition");
                result.addProperty("post_volley_hud_clear",true);
                check(phaseLaunchesRendered.size()>=2,"distinct actual missile receives rendered during original phase1");
                var presentation=new JsonObject();presentation.addProperty("fire_events",formalFireEvents);
                presentation.addProperty("source_muzzle_queues",NativeWeaponEffects.shotsQueued-muzzleBefore);
                presentation.addProperty("original_audio_announcements",com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.shotAnnouncements-audioBefore);
                presentation.addProperty("actual_recoil_shots",com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.appliedShots-recoilBefore);
                presentation.addProperty("original_animation_confirmed_shots",shotAnimation.confirmedLocalShots-animationBefore);
                for(var entry:presentation.entrySet())check(entry.getValue().getAsLong()==6,"six actual bolt presentations: "+entry);
                long started=NativeWeaponEffects.shotsStarted-muzzleStartedBefore,missing=NativeWeaponEffects.missingSockets-missingSocketsBefore;
                check(started==6&&missing==0,"all six actual effects start at resolved weapon muzzle sockets");
                presentation.addProperty("source_muzzle_socket_starts",started);presentation.addProperty("missing_muzzle_sockets",missing);
                check(formalServerMagazineBefore==1&&formalServerMinimumMagazine==0,"six actual bolts spend one server magazine round");
                check(formalServerRequests==1,"one accepted server trigger request owns six distinct bolts");
                presentation.addProperty("authoritative_magazine_rounds_spent",formalServerMagazineBefore-formalServerMinimumMagazine);
                presentation.addProperty("authoritative_trigger_requests",formalServerRequests);
                var events=com.atlanticpho.destiny2mod.client.gameplay.SourceRocketShotPresentation.eventsForTest();
                var formalEvents=events.subList(formalConsumerBase,events.size());var runners=new HashSet<Integer>();
                for(String consumer:List.of("server_bolt","fire_event","muzzle","recoil","animation","audio","complete"))
                    check(formalEvents.stream().filter(event->event.consumer().equals(consumer)).count()==6,"six timed actual consumers "+consumer);
                for(var event:formalEvents)if(event.consumer().equals("animation")){
                    var animation=event.animation();check("fire".equals(animation.get("action")),"original fire action selected per bolt");
                    check(!((List<?>)animation.get("clips")).isEmpty(),"owned original hip/ADS clips selected per bolt");
                    check(((Number)animation.get("progress_ns")).longValue()==0,"actual destination fire runner starts at authored onset");
                    check(runners.add(((Number)animation.get("runner_identity")).intValue()),"each bolt creates a new original clip runner");
                }
                result.add("actual_per_consumer_timeline",new Gson().toJsonTree(formalEvents));
                var packets=SourceRocketVisualState.launchReceiptsForTest();var formalPackets=packets.subList(formalReceiptBase,packets.size());
                check(formalPackets.size()==6,"six separate actual source launch notifications");var intervals=new JsonArray();
                for(int index=1;index<formalPackets.size();index++){
                    long dt=formalPackets.get(index).serverTick()-formalPackets.get(index-1).serverTick();
                    check(dt>0,"six server launches occur on distinct authoritative ticks");intervals.add(dt);
                }
                result.add("actual_missile_server_tick_intervals",intervals);
                result.add("actual_per_bolt_presentations",presentation);
                result.add("actual_resident_pbr_window",SourceOpaquePbrRuntimeWitness.finishWarm(mc.player.getMainHandItem()));
                capture(mc,"six-missiles");op.aim(false);next(14);}
            case 14->{op.aim(false);
                // The actual volley automatically starts an empty reload. Do not
                // label that moving reload view as a stationary hip-fire sample.
                boolean loading=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player)
                    .getSynReloadState().getStateType().isReloading()||op.getDataHolder().clientReloading;
                if(loading||op.getClientAimingProgress(1)>.001f){hipSettledTicks=0;return;}
                if(++hipSettledTicks<15)return;
                result.addProperty("hip_steady_authoritative_reload_finished",true);
                SourceOpaquePbrRuntimeWitness.beginWarm(mc.player.getMainHandItem(),"hip_steady",Set.of("80CFB2D2","80CFB974","80CFB975"));next(15);}
            case 15->{op.aim(false);if(age<35)return;
                result.add("actual_hip_resident_pbr_window",SourceOpaquePbrRuntimeWitness.finishWarm(mc.player.getMainHandItem()));
                capture(mc,"hip-steady");select(mc,1);next(7);}
            case 7->{if(age<6)return;check(SourceRocketVisualState.snapshot(mc.player,original)==null,"switch clears old instance without render consumption");
                check(SourceTargetHudRenderer.witnessesForTest().isEmpty(),"slot switch clears HUD");
                sawSwitch=true;select(mc,0);next(8);}
            case 8->{if(age<12||!instance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                var s=current(mc);check(s==null||s.launches()==0,"re-equip cannot revive prior volley");
                server(mc,p->{var weapon=create();newInstance=ShotContext.weaponId(weapon);p.getInventory().setItem(0,weapon);
                    p.inventoryMenu.broadcastChanges();replaced=true;});next(9);}
            case 9->{if(!replaced||!newInstance.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                check(!instance.equals(newInstance),"fresh instance independent identity");var s=current(mc);
                check(s==null||s.launches()==0,"same ITEM replacement has no old missile state");sawReplacement=true;op.aim(true);next(10);}
            case 10->{op.aim(true);var s=current(mc);if(s==null||s.progress()!=1||!s.targets().contains(targetId)||age<15)return;
                check(s.launches()==0,"new weapon lock does not inherit old launch count");check(sourceFrames>0&&zeroFrames>0,"original consumer observed acquired and loss inputs");
                if(MeshShaders.isIrisShaderPackInUse())checkOpaque();
                check(NativeLensRenderer.renderedMeshes>drawsBefore,"production source layers rendered");capture(mc,"replacement-acquired");
                result.addProperty("status","PASS");result.addProperty("passed",true);result.addProperty("actual_client",true);
                result.addProperty("actual_shaderpack_enabled",MeshShaders.isIrisShaderPackInUse());result.addProperty("shaderpack",MeshShaders.isIrisShaderPackInUse());
                result.addProperty("server_los_loss",sawLoss);result.addProperty("retained_before_loss",retained);result.addProperty("slot_reset",sawSwitch);
                result.addProperty("same_item_instance_reset",sawReplacement);result.addProperty("missile_packets",launches);result.addProperty("firing_consumer_frames",fireFrames);
                result.addProperty("original_firing_step_frames",firingStepFrames);
                result.addProperty("formal_launch_base",launchBase);
                result.add("distinct_phase1_rendered_launch_counts",new Gson().toJsonTree(phaseLaunchesRendered));
                result.add("actual_firing_timeline",firingTimeline);result.add("actual_launch_receipts",new Gson().toJsonTree(SourceRocketVisualState.launchReceiptsForTest()));
                result.addProperty("source_consumer_frames",sourceFrames);result.addProperty("intermediate_acquisition_frames",partialFrames);result.addProperty("zero_input_frames",zeroFrames);
                result.addProperty("source_mesh_draws",NativeLensRenderer.renderedMeshes-drawsBefore);result.addProperty("native_target_hud_recovered",false);result.add("states",states);
                result.addProperty("actual_target_hud_rendered",hudFrames>0);result.addProperty("actual_target_hud_frames",hudFrames);
                result.addProperty("independent_target_progress",independentProgress);
                result.addProperty("offscreen_original_branch",offscreenObserved);result.addProperty("actual_target_movement_projection",movementObserved);
                result.addProperty("target_hud_mc_adapters","projection, normalized layout constraints, animation clock, offscreen viewport input; native full layout/scheduler parity unverified");
                result.add("original_opaque_pbr",new Gson().toJsonTree(opaqueEvidence));result.addProperty("opaque_observed_frames",opaqueSampledFrames);
                resourceReload=SourceOpaquePbrRuntimeWitness.requestReload();next(11);}
            case 11->{if(!resourceReload.isDone())return;
                result.add("actual_reload_cleared",resourceReload.join());op.aim(true);next(12);}
            case 12->{op.aim(true);if(age<60)return;
                if(SourceTargetHudRenderer.witnessesForTest().size()!=2)return;
                result.add("actual_reload_rebuilt",SourceOpaquePbrRuntimeWitness.verifyRebuilt(mc.player.getMainHandItem()));
                check(SourceTargetHudRenderer.witnessesForTest().size()==2,"HUD rebuilt after actual resource reload");
                server(mc,p->{var target=p.serverLevel().getEntity(targetId);
                    if(target!=null&&target.getTags().contains(FIXTURE_TAG))target.discard();
                    var second=p.serverLevel().getEntity(secondTargetId);if(second!=null&&second.getTags().contains(FIXTURE_TAG))second.discard();});
                try{Files.writeString(mc.gameDirectory.toPath().resolve("rocket-lock-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));}
                catch(Exception e){throw new IllegalStateException(e);}Destiny2Mod.LOGGER.info("[SourceRocketLockClient] PASS {}",result);next(13);}
        }
    }
    private static void checkOpaque(){
        check(Boolean.FALSE.equals(opaqueEvidence.get("failed")),"original opaque MRT producer succeeded");
        var materials=(Map<?,?>)opaqueEvidence.get("materials");check(materials!=null,"original opaque producer receipts");
        for(String tag:List.of("80CFB2D2","80CFB974","80CFB975")){
            var row=(Map<?,?>)materials.get(tag);check(row!=null,"actual source opaque material "+tag);
            check(((Number)row.get("updates")).longValue()>0,"actual original opaque MRT output "+tag);
            check(((Number)row.get("maximum_updates_per_frame")).intValue()==1,"at most one material update per frame "+tag);
            check(((Number)row.get("hot_geometry_uploads")).longValue()==0,"cached original opaque geometry on hot frames "+tag);
            var ids=(int[])row.get("companion_ids");check(ids!=null&&ids.length==3,"PBR companions "+tag);
            var seen=new HashSet<Integer>();for(int id:ids)check(id>0&&seen.add(id),"distinct valid color/normal/specular IDs "+tag);
        }
    }
    private SourceRocketLockClientSmoke(){}
}
