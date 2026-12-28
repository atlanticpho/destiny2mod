package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.event.common.GunShootEvent;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponLayers;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.atlanticpho.destiny2mod.client.sound.NativeWeaponSequenceAudio;
import com.atlanticpho.destiny2mod.client.sound.NativeSampleAccurateAudio;
import com.atlanticpho.destiny2mod.client.sound.NativeAudioRtpcMix;
import com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio;
import com.atlanticpho.destiny2mod.client.sound.NativeFutzBoxSound;
import com.atlanticpho.destiny2mod.client.sound.NativeFutzBoxStream;
import com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudioResources;
import com.atlanticpho.destiny2mod.client.sound.NativeSustainedAudio;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.message.ServerMessageGunShoot;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.lwjgl.opengl.GL11;

/** Real local input/accepted shots plus real tracking packets to an offscreen
 * remote presentation probe. The probe tests packet-driven rendering/audio,
 * not an NPC combat implementation. No source gates or source clocks injected. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class SourceBusinessCycleClientSmoke {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final JsonObject RESULT=new JsonObject();
    private static final Set<String> AUDIBLE=new TreeSet<>();
    private static final boolean[] GATES=new boolean[4];
    private static int stage,age,startup,glErrors,renderFrames,reloadCalls;
    private static volatile int acceptedShots,remoteId=-1;
    private static volatile boolean equipped;
    private static volatile String failure,identity;
    private static UUID owner;
    private static float maxHeat,maxSpin,maxRotor,stopSpeed,stopPhase;
    private static float maxMaterialSpin;
    private static float minSourcePitch=Float.POSITIVE_INFINITY,maxSourcePitch,maxAppliedPitch;
    private static long maxChannelParameterUpdates;
    private static final Map<String,NativeWeaponSequenceAudio.VoiceSnapshot> RTPC_VOICES=new TreeMap<>();
    private static final Map<String,NativeWeaponSequenceAudio.VoiceSnapshot> PCM_VOICES=new TreeMap<>();
    private static final Map<String,NativeWeaponSequenceAudio.VoiceSnapshot> LISTENER_VOICES=new TreeMap<>();
    private static final Map<String,NativeAudioRtpcMix> LISTENER_MIXES=new HashMap<>();
    private static final Map<String,NativeFutzBoxSound.Snapshot> TAIL_VOICES=new TreeMap<>();
    private static boolean localTailBypassed,remoteTailProcessed,remoteTailCrossedBypass;
    private static String tailFailure;
    private static boolean localListenerPositioned,remoteListenerPositioned,remoteEnemyRelation,remoteAlliedRelation;
    private static String listenerFailure;
    private static long maxQueuedGrains,maxCompletedGrains,maxProcessedFrames,maxPlayingChecks,maxUnderruns;
    private static long activeLocalPcmFrames;
    private static String pcmFailure;
    private static volatile float maxServerSpin,minServerRate=Float.POSITIVE_INFINITY,maxServerRate;
    private static boolean done;
    private static long serial,remoteSerial,remoteAudioSerial,frameBase,remoteFrames;
    private static boolean actualReloadSeen;
    private static int lastAmmo=-1,actualRefills;
    private static java.util.concurrent.CompletableFuture<Void> resourceReload;
    private static long[] sustainedClearBefore;
    private static Path output;
    private static boolean active(){return Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")
        &&"business_cycle".equals(System.getProperty("destiny2mod.sourceSmokeScope"));}
    private static void check(boolean ok,String why){if(!ok)throw new AssertionError("Business cycle: "+why);}
    private static void next(int value){stage=value;age=0;}
    @SubscribeEvent public static void shot(GunShootEvent event){
        if(active()&&event.getLogicalSide()==LogicalSide.SERVER&&!event.isCanceled()&&owner!=null
            &&owner.equals(event.getShooter().getUUID())&&Objects.equals(identity,ShotContext.weaponId(event.getShooter().getMainHandItem()))){
            acceptedShots++;
            var stack=event.getShooter().getMainHandItem();
            var profile=com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.profile(stack);
            check(profile!=null&&profile.native_producer_recovered,"actual server source spin profile");
            float fraction=com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.fraction(event.getShooter(),stack);
            float rate=com.atlanticpho.destiny2mod.combat.SourceSpinUpMath.ratePerSecond(profile,fraction);
            maxServerSpin=Math.max(maxServerSpin,fraction);minServerRate=Math.min(minServerRate,rate);maxServerRate=Math.max(maxServerRate,rate);
        }
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!active()||stage<2)return;
        var mc=Minecraft.getInstance();if(mc.player==null)return;renderFrames++;
        actualReloadSeen|=IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType().isReloading();
        actualReloadSeen|=com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator.fromLocalPlayer(mc.player).getDataHolder().clientReloading;
        var gun=IGun.getIGunOrNull(mc.player.getMainHandItem());
        if(gun!=null){int ammo=gun.getCurrentAmmoCount(mc.player.getMainHandItem());if(lastAmmo>=0&&ammo>lastAmmo)actualRefills++;lastAmmo=ammo;}
        while(GL11.glGetError()!=GL11.GL_NO_ERROR)glErrors++;
        for(var tail:NativeFutzBoxSound.snapshots()){
            var prior=TAIL_VOICES.get(tail.owner()+":"+tail.event());
            if(prior==null||tail.processedFrames()+tail.bypassedFrames()>=prior.processedFrames()+prior.bypassedFrames())
                TAIL_VOICES.put(tail.owner()+":"+tail.event(),tail);
            if(!tail.streamOpened())continue;
            if(!tail.staticPool())tailFailure="Original DSP tail did not use an owned effect channel";
            if(tail.owner().equals(owner.toString())){
                if(tail.sourceDistance()!=0||!tail.bypass()||tail.processedFrames()!=0)
                    tailFailure="Local owner tail bypass differs from original zero-distance branch: "+tail;
                localTailBypassed|=tail.bypassedFrames()>0;
            }else{
                if(tail.sourceDistance()>=2&&tail.sourceDistance()<500&&!tail.bypass())
                    remoteTailProcessed|=tail.processedFrames()>0;
                remoteTailCrossedBypass|=tail.processedFrames()>0&&tail.bypassedFrames()>0&&tail.resets()>1;
            }
        }
        var audio=NativeWeaponSequenceAudio.snapshot(mc.player);
        if(audio!=null){
            maxSpin=Math.max(maxSpin,audio.spinFraction());
            maxHeat=Math.max(maxHeat,audio.channels().getOrDefault("2D540D41",0f));
            for(int i=0;i<4;i++)GATES[i]|=audio.activeGates().get(i);
        }
        for(var voice:NativeWeaponSequenceAudio.voices(mc.player)){
            observePcm(voice,true);
            observeListener(voice,audio,true);
            if(!voice.soundManagerActive())continue;
            AUDIBLE.add(voice.event());
            if(voice.boundRtpcCurves()>0){
                minSourcePitch=Math.min(minSourcePitch,voice.sourcePitch());maxSourcePitch=Math.max(maxSourcePitch,voice.sourcePitch());
                maxChannelParameterUpdates=Math.max(maxChannelParameterUpdates,voice.channelParameterUpdates());
                if(voice.channelParameterUpdates()>0&&Float.isFinite(voice.appliedChannelPitch())&&Float.isFinite(voice.appliedChannelVolume())){
                    maxAppliedPitch=Math.max(maxAppliedPitch,voice.appliedChannelPitch());RTPC_VOICES.put(voice.event(),voice);
                }
            }
        }
        var remote=mc.level==null?null:mc.level.getEntity(remoteId);
        if(remote instanceof ArmorStand probe){var remoteAudio=NativeWeaponSequenceAudio.snapshot(probe);
            for(var voice:NativeWeaponSequenceAudio.voices(probe)){observePcm(voice,false);observeListener(voice,remoteAudio,false);}}
        var rotor=NativeWeaponLayers.snapshot(mc.player);if(rotor!=null)maxRotor=Math.max(maxRotor,rotor.speed());
        var material=NativeObjectChannels.renderSnapshot(mc.player,mc.player.getMainHandItem());
        maxMaterialSpin=Math.max(maxMaterialSpin,material.getOrDefault("BF74EA1A",new float[4])[0]);
    }
    /** Compare live source voices to their actual installed original mix while
     * a real scoreboard packet changes the remote actor/listener relationship. */
    private static void observeListener(NativeWeaponSequenceAudio.VoiceSnapshot voice,
                                        NativeWeaponSequenceAudio.Snapshot audio,boolean local){
        if(audio==null||!voice.soundManagerActive()||voice.channelParameterUpdates()==0||
                voice.sourcePositioningBlend()<0||voice.appliedChannelPositioningBlend()<0)return;
        float expectedBlend=local?0:100,relation=audio.channels().getOrDefault("D6FA8024",-1f);
        var mix=LISTENER_MIXES.get(voice.event());if(mix==null){listenerFailure="missing installed original mix: "+voice.event();return;}
        mix.update(hash->{var value=audio.channels().get(hash);if(value==null)throw new AssertionError("Missing actual audio channel "+hash);return value;});
        boolean correct=audio.channels().getOrDefault("39FD3B24",-1f)==(local?1:0)&&
            audio.channels().getOrDefault("E729F6E8",-1f)==relation&&
            voice.sourcePositioningBlend()==expectedBlend&&voice.appliedChannelPositioningBlend()==expectedBlend&&
            voice.relative()==local&&Math.abs(voice.sourceGain()-mix.gain())<.00001f;
        if(!correct){listenerFailure="live listener voice mismatch local="+local+" relation="+relation+" voice="+voice;return;}
        if(local)localListenerPositioned=true;else{remoteListenerPositioned=true;
            if(relation==0)remoteEnemyRelation=true;else if(relation==1)remoteAlliedRelation=true;}
        LISTENER_VOICES.put((local?"local:":relation==1?"remote_allied:":"remote_enemy:")+voice.event(),voice);
    }
    private static void loadListenerMixes(JsonObject value){
        if(value.has("sound")&&value.has("mix"))LISTENER_MIXES.put(value.get("sound").getAsString(),new NativeAudioRtpcMix(value.getAsJsonObject("mix")));
        for(var entry:value.entrySet())if(!entry.getKey().equals("source_xml")){
            if(entry.getValue().isJsonObject())loadListenerMixes(entry.getValue().getAsJsonObject());
            else if(entry.getValue().isJsonArray())for(var item:entry.getValue().getAsJsonArray())if(item.isJsonObject())loadListenerMixes(item.getAsJsonObject());
        }
    }
    /** Keep actual channel consumption evidence even when a voice is no longer
     * active. Prequeued grains never satisfy the playback assertions. */
    private static void observePcm(NativeWeaponSequenceAudio.VoiceSnapshot voice,boolean local){
        if(voice.sampleAccurate()){
            maxUnderruns=Math.max(maxUnderruns,voice.underruns());
            if(voice.underruns()>0&&pcmFailure==null)pcmFailure="actual PCM underrun: "+voice.event()+" count="+voice.underruns();
            var key=(local?"local:":"remote:")+voice.event();
            var before=PCM_VOICES.get(key);
            if(before==null||voice.processedFrames()>before.processedFrames()
                ||voice.processedFrames()==before.processedFrames()&&voice.playingChecks()>before.playingChecks())PCM_VOICES.put(key,voice);
            if(local){
                maxQueuedGrains=Math.max(maxQueuedGrains,voice.queuedGrains());
                maxCompletedGrains=Math.max(maxCompletedGrains,voice.completedGrains());
                maxProcessedFrames=Math.max(maxProcessedFrames,voice.processedFrames());
                maxPlayingChecks=Math.max(maxPlayingChecks,voice.playingChecks());
            }
        }
        // Original once and loop voices deliberately keep their normal host
        // path. The four-choice source playlist must use the continuous path.
        if(local&&voice.originalPlaylist()&&voice.soundManagerActive()){
            activeLocalPcmFrames++;
            if((!voice.sampleAccurate()||!voice.staticPool())&&pcmFailure==null)
                pcmFailure="active source playlist did not use PCM on static pool: "+voice.event();
        }
    }
    private static void checkPcmPlayback(){
        check(pcmFailure==null,pcmFailure==null?"continuous PCM lifecycle":pcmFailure);
        check(activeLocalPcmFrames>30,"actual local source playlist observed across sound-engine frames");
        // A normal magazine reaches reload after about nine original clips;
        // require at least eight actually completed grains, not ten queued.
        check(maxCompletedGrains>=8,"actual processed OpenAL buffers complete source grains");
        check(maxProcessedFrames>0&&maxPlayingChecks>30,"actual PCM source played and processed audio frames");
        check(maxUnderruns==0,"all observed local/remote PCM channels remain free of underruns");
    }
    private static void capture(Minecraft mc,String name){
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(name+".png"));}
        catch(Exception error){throw new IllegalStateException(error);}
    }
    private static void write(Minecraft mc,String status){
        try{RESULT.addProperty("status",status);RESULT.addProperty("accepted_server_shots",acceptedShots);RESULT.addProperty("actual_render_frames",renderFrames);
            RESULT.add("original_tail_voices",JSON.toJsonTree(TAIL_VOICES));
            RESULT.add("original_tail_stream_counters",JSON.toJsonTree(NativeFutzBoxStream.counters()));
            RESULT.addProperty("gl_errors",glErrors);RESULT.addProperty("max_original_heat",maxHeat);RESULT.addProperty("max_host_spin_fraction",maxSpin);
            RESULT.addProperty("max_original_rotor_speed",maxRotor);RESULT.add("source_gates_observed",JSON.toJsonTree(GATES));RESULT.add("sound_engine_active_events",JSON.toJsonTree(AUDIBLE));
            RESULT.addProperty("max_rendered_source_material_spin",maxMaterialSpin);
            if(Float.isFinite(minSourcePitch))RESULT.addProperty("min_original_voice_pitch",minSourcePitch);
            RESULT.addProperty("max_original_voice_pitch",maxSourcePitch);RESULT.addProperty("max_actual_channel_pitch",maxAppliedPitch);
            RESULT.addProperty("max_actual_channel_parameter_updates",maxChannelParameterUpdates);
            RESULT.add("original_rtpc_channel_voices",JSON.toJsonTree(RTPC_VOICES));
            RESULT.add("actual_pcm_channel_voices",JSON.toJsonTree(PCM_VOICES));
            RESULT.add("original_listener_channel_voices",JSON.toJsonTree(LISTENER_VOICES));
            RESULT.addProperty("actual_local_listener_relative_position",localListenerPositioned);
            RESULT.addProperty("actual_remote_listener_world_position",remoteListenerPositioned);
            RESULT.addProperty("actual_remote_enemy_relation",remoteEnemyRelation);
            RESULT.addProperty("actual_remote_allied_relation",remoteAlliedRelation);
            if(listenerFailure!=null)RESULT.addProperty("listener_failure",listenerFailure);
            RESULT.addProperty("active_local_pcm_voice_frames",activeLocalPcmFrames);
            RESULT.addProperty("max_local_pcm_queued_grains",maxQueuedGrains);
            RESULT.addProperty("max_local_pcm_completed_grains",maxCompletedGrains);
            RESULT.addProperty("max_local_pcm_processed_frames",maxProcessedFrames);
            RESULT.addProperty("max_local_pcm_playing_checks",maxPlayingChecks);
            RESULT.addProperty("max_observed_pcm_underruns",maxUnderruns);
            if(pcmFailure!=null)RESULT.addProperty("pcm_failure",pcmFailure);
            RESULT.addProperty("max_server_source_spin_fraction",maxServerSpin);
            if(Float.isFinite(minServerRate))RESULT.addProperty("min_server_source_rate_per_second",minServerRate);
            RESULT.addProperty("max_server_source_rate_per_second",maxServerRate);
            RESULT.addProperty("actual_reload_state_seen",actualReloadSeen);RESULT.addProperty("actual_ammo_refills",actualRefills);
            Files.writeString(output.resolve("acceptance.json"),JSON.toJson(RESULT));
            Files.writeString(mc.gameDirectory.toPath().resolve("business-cycle-acceptance.json"),JSON.toJson(RESULT));
        }catch(Exception error){throw new IllegalStateException(error);}
    }
    public static void tick(Minecraft mc){
        if(done)return;
        if(failure!=null)throw new AssertionError(failure);
        mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        try{
            if(output==null){String label=System.getProperty("destiny2mod.bowCycleLabel","current");check(label.matches("[a-zA-Z0-9_-]+"),"bounded label");
                output=mc.gameDirectory.toPath().resolve("business-cycle-runtime/"+label);Files.createDirectories(output);
                RESULT.addProperty("schema","actual_business_cycles_v1");RESULT.addProperty("actual_local_input",true);
                RESULT.addProperty("remote_probe","actual tracking notification, offscreen armor stand; presentation lifecycle only");
                try{RESULT.addProperty("actual_shaderpack_enabled",(boolean)Class.forName("net.irisshaders.iris.Iris").getMethod("isPackInUseQuick").invoke(null));}
                catch(ClassNotFoundException absent){RESULT.addProperty("actual_shaderpack_enabled",false);}write(mc,"RUNNING");}
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);age++;check(age<650,"stage timeout "+stage+" shots="+acceptedShots);
            switch(stage){
                case 0->{
                    mc.setScreen(null);mc.options.renderDistance().set(4);mc.options.framerateLimit().set(60);mc.options.setCameraType(CameraType.FIRST_PERSON);
                    mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                    owner=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{
                        var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
                        for(int x=-4;x<=4;x++)for(int z=-20;z<=5;z++)level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                        p.setGameMode(GameType.CREATIVE);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();p.getInventory().selected=0;
                        var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_1345867570").value());((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
                        stack.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(stack));stack.set(ModDataComponents.GUN_RESERVE.get(),2000);
                        identity=ShotContext.weaponId(stack);p.getInventory().setItem(0,stack);p.getAbilities().flying=false;p.onUpdateAbilities();p.connection.teleport(.5,80,.5,180,0);p.inventoryMenu.broadcastChanges();equipped=true;
                    }catch(Throwable error){failure=error.toString();}});next(1);
                }
                case 1->{mc.player.getInventory().selected=0;if(!equipped||age<60||!identity.equals(ShotContext.weaponId(mc.player.getMainHandItem())))return;
                    var profile=com.atlanticpho.destiny2mod.combat.SourceSpinUpRuntime.profile(mc.player.getMainHandItem());
                    check(profile!=null&&profile.native_producer_recovered,"installed current-native producer");
                    check(profile.rise_seconds==1.75f&&profile.fall_scale==1.5f,"original current-native rise/fall parameters");
                    RESULT.add("installed_native_spin_profile",JSON.toJsonTree(profile));
                    check(NativeWeaponAudioResources.tail(IGun.getIGunOrNull(mc.player.getMainHandItem()).getGunId(mc.player.getMainHandItem()))!=null,
                        "actually bound original FutzBox tail sidecar");
                    loadListenerMixes(NativeWeaponAudio.config(mc.player.getMainHandItem()).getAsJsonObject("sequence_gates"));next(2);}
                case 2->{
                    mc.options.keyAttack.setDown(true);if(age<245)return;
                    check(acceptedShots>120,"long accepted firing burst");check(maxSpin>.9799f,"actual full-speed host input");check(maxHeat>.5001f,"original heat interpolation crosses original gate");
                    check(maxServerSpin>.9799f&&maxServerRate>minServerRate*2,"actual server consumes original persistent fraction and RPM curve");
                    check(maxMaterialSpin>.9799f,"same full-speed input consumed by actual original material graph");
                    for(int i=0;i<4;i++)check(GATES[i],"original conditional voice "+i+" consumed");
                    check(AUDIBLE.size()>=4,"actual sound engine active voices");
                    check(maxChannelParameterUpdates>30&&maxAppliedPitch>1.2f,"original RTPC reaches actual audio channel");
                    check(maxSourcePitch>minSourcePitch*1.15f,"original fraction/persistent-time pitch curve changes during firing");
                    checkPcmPlayback();
                    check(listenerFailure==null&&localListenerPositioned,"actual local original type-blend0 reaches relative audio channel: "+listenerFailure);
                    var rotor=NativeWeaponLayers.snapshot(mc.player);check(rotor!=null&&rotor.shots()>100,"actual independent source rotor consumed accepted shots");
                    if(rotor.speed()<.5f||NativeWeaponSequenceAudio.snapshot(mc.player).firing()==0)return;
                    serial=rotor.serial();stopSpeed=rotor.speed();stopPhase=rotor.phase();capture(mc,"full-speed");mc.options.keyAttack.setDown(false);next(3);
                }
                case 3->{
                    if(age<20)return;var rotor=NativeWeaponLayers.snapshot(mc.player);check(rotor!=null&&rotor.serial()==serial,"release does not recreate source rotor");
                    check(rotor.speed()<stopSpeed*.4f,"original .450446844 half-life stop response");check(rotor.phase()!=stopPhase,"stop preserves continuous rotor phase");
                    var audio=NativeWeaponSequenceAudio.snapshot(mc.player);check(audio!=null&&!audio.activeGates().get(0)&&!audio.activeGates().get(3),"release stops firing/full-speed voices");next(4);
                }
                case 4->{mc.options.keyAttack.setDown(true);mc.options.keyUse.setDown(age>25);if(age<60)return;
                    check(IGunOperator.fromLivingEntity(mc.player).getSynAimingProgress()>.9,"real ADS while firing");
                    var rotor=NativeWeaponLayers.snapshot(mc.player);check(rotor!=null&&rotor.serial()==serial,"HIP/ADS share continuous original rotor clock");
                    mc.options.keyAttack.setDown(false);capture(mc,"ads-full-speed");next(5);
                }
                case 5->{if(age<130)return;var rotor=NativeWeaponLayers.snapshot(mc.player);check(rotor!=null&&rotor.speed()<.0002f,"original stop settles without invented stop clip");
                    var audio=NativeWeaponSequenceAudio.snapshot(mc.player);check(audio!=null&&!audio.activeGates().get(0)&&!audio.activeGates().get(2)&&!audio.activeGates().get(3),"heat/firing/full-speed gates exit");
                    // The original low-ammo gate deliberately remains active until
                    // an actual reload restores its ammo input; release is not it.
                    next(6);
                }
                case 6->{
                    var stack=mc.player.getMainHandItem();var op=IGunOperator.fromLivingEntity(mc.player);
                    if(IGun.getIGunOrNull(stack).getCurrentAmmoCount(stack)<GunDataAccess.magazineSize(stack)){
                        if(age==1||age%80==0){op.reload();reloadCalls++;}return;
                    }
                    if(op.getSynReloadState().getStateType().isReloading()||age<20)return;
                    var audio=NativeWeaponSequenceAudio.snapshot(mc.player);if(audio==null||audio.activeLoops()!=0)return;
                    check(actualReloadSeen&&actualRefills>0,"actual automatic/manual reload state and ammo feed occurred");
                    RESULT.addProperty("actual_reload_clears_low_ammo",true);RESULT.addProperty("reload_requests",reloadCalls);
                    mc.player.getInventory().selected=1;next(7);
                }
                case 7->{mc.player.getInventory().selected=1;if(age<15)return;
                    check(NativeWeaponSequenceAudio.snapshot(mc.player)==null,"switch clears audio session");check(NativeWeaponLayers.snapshot(mc.player)==null,"switch clears rotor session");
                    check(NativeWeaponSequenceAudio.voices(mc.player).isEmpty(),"no queued conditional voice survives switch");
                    mc.player.getInventory().selected=0;next(8);
                }
                case 8->{mc.player.getInventory().selected=0;if(age<30)return;mc.options.keyAttack.setDown(true);if(age<50)return;
                    var rotor=NativeWeaponLayers.snapshot(mc.player);check(rotor!=null&&rotor.serial()!=serial,"reequip creates independent fresh rotor session");
                    mc.options.keyAttack.setDown(false);mc.player.getInventory().selected=1;
                    mc.getSingleplayerServer().execute(()->{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(owner);var probe=new ArmorStand(p.serverLevel(),.5,80,-5.5);
                        var stack=p.getInventory().getItem(0).copy();ShotContext.ensureWeaponId(stack);probe.setItemSlot(EquipmentSlot.MAINHAND,stack);probe.setNoGravity(true);probe.setInvulnerable(true);p.serverLevel().addFreshEntity(probe);remoteId=probe.getId();});next(9);
                }
                case 9->{
                    mc.player.getInventory().selected=1;
                    var entity=mc.level.getEntity(remoteId);if(!(entity instanceof ArmorStand probe)||age<25)return;
                    // Look away so the source clock cannot depend on a draw call.
                    mc.player.setYRot(0);mc.player.setXRot(0);
                    if(age==50)mc.getSingleplayerServer().execute(()->{
                        var server=mc.getSingleplayerServer();var p=server.getPlayerList().getPlayer(owner);var remote=server.overworld().getEntity(remoteId);
                        if(remote!=null){var board=server.getScoreboard();var team=board.getPlayerTeam("d2_business_test");if(team==null)team=board.addPlayerTeam("d2_business_test");
                            board.addPlayerToTeam(p.getScoreboardName(),team);board.addPlayerToTeam(remote.getScoreboardName(),team);}
                    });
                    if(age<75){mc.getSingleplayerServer().execute(()->{var remote=(ArmorStand)mc.getSingleplayerServer().overworld().getEntity(remoteId);if(remote!=null){var stack=remote.getMainHandItem().copy();stack.set(ModDataComponents.GUN_AMMO.get(),150-age%10);
                        NetworkHandler.sendToTrackingEntity(new com.atlanticpho.destiny2mod.network.ServerWeaponTriggerPacket(remoteId,remote.getUUID(),true,IGun.getIGunOrNull(stack).getGunId(stack),0,ShotContext.weaponId(stack)),remote);
                        NetworkHandler.sendToTrackingEntity(new ServerMessageGunShoot(remoteId,stack,67),remote);}});return;}
                    var audio=NativeWeaponSequenceAudio.snapshot(probe);check(audio!=null&&audio.shots()>30&&audio.spinFraction()>.9799f,"actual remote notifications produce full-speed voice state");
                    check(listenerFailure==null&&remoteListenerPositioned&&remoteEnemyRelation&&remoteAlliedRelation,
                        "actual original remote type-blend100 and enemy/allied gain inputs reached audio channels: "+listenerFailure);
                    RESULT.addProperty("actual_remote_relation_scoreboard_packet_switch",true);
                    check(NativeWeaponSequenceAudio.voices(probe).stream().anyMatch(NativeWeaponSequenceAudio.VoiceSnapshot::soundManagerActive),"actual remote source sound active");
                    var stale=probe.getMainHandItem().copy();stale.set(ModDataComponents.WEAPON_INSTANCE_ID.get(),UUID.randomUUID().toString());
                    NativeWeaponSequenceAudio.interrupt(probe,stale);
                    var retained=NativeWeaponSequenceAudio.snapshot(probe);
                    check(retained!=null&&retained.serial()==audio.serial()&&retained.updates()==audio.updates()
                        &&retained.firing()==audio.firing(),"stale instance cannot interrupt current source audio session");
                    remoteAudioSerial=audio.serial();RESULT.addProperty("stale_instance_direct_interrupt_ignored",true);
                    var rotor=NativeWeaponLayers.snapshot(probe);check(rotor!=null,"remote original rotor session");remoteSerial=rotor.serial();frameBase=rotor.frames();
                    mc.getSingleplayerServer().execute(()->{var remote=(ArmorStand)mc.getSingleplayerServer().overworld().getEntity(remoteId);if(remote!=null){var stack=remote.getMainHandItem();NetworkHandler.sendToTrackingEntity(new com.atlanticpho.destiny2mod.network.ServerWeaponTriggerPacket(remoteId,remote.getUUID(),false,IGun.getIGunOrNull(stack).getGunId(stack),0,ShotContext.weaponId(stack)),remote);
                        var delayed=stack.copy();delayed.set(ModDataComponents.WEAPON_INSTANCE_ID.get(),UUID.randomUUID().toString());
                        NetworkHandler.sendToTrackingEntity(new com.atlanticpho.destiny2mod.network.message.ServerMessageGunReload(remoteId,delayed,1000,false),remote);
                    }});next(10);
                }
                case 10->{
                    if(age==6||age==20){boolean near=age==6;
                        mc.getSingleplayerServer().execute(()->{var target=mc.getSingleplayerServer().overworld().getEntity(remoteId);
                            if(target!=null)target.teleportTo(.5,near?81.62:80,near?1.5:-5.5);});}
                    mc.player.getInventory().selected=1;var probe=(ArmorStand)mc.level.getEntity(remoteId);if(age<40)return;
                    var rotor=NativeWeaponLayers.snapshot(probe);check(rotor!=null&&rotor.serial()==remoteSerial&&rotor.frames()>frameBase,"offscreen remote clock advances after packet stop");remoteFrames=rotor.frames()-frameBase;
                    var audio=NativeWeaponSequenceAudio.snapshot(probe);check(audio!=null&&!audio.activeGates().get(0)&&!audio.activeGates().get(3),"remote cadence-gap stops source firing/full-speed voices");
                    check(audio.serial()==remoteAudioSerial,"late remote reload packet preserves current instance session");
                    RESULT.addProperty("stale_instance_actual_tracking_reload_ignored",true);
                    mc.getSingleplayerServer().execute(()->{var board=mc.getSingleplayerServer().getScoreboard();var team=board.getPlayerTeam("d2_business_test");if(team!=null)board.removePlayerTeam(team);});
                    mc.getSingleplayerServer().execute(()->{var remote=mc.getSingleplayerServer().overworld().getEntity(remoteId);if(remote!=null)remote.discard();});next(11);
                }
                case 11->{if(age<20)return;check(NativeWeaponSequenceAudio.counters()[7]==0,"all local/removed-remote audio sessions cleaned");check(glErrors==0,"no GL errors");
                    RESULT.addProperty("offscreen_remote_clock_frames",remoteFrames);RESULT.addProperty("remote_removed_cleanup",true);RESULT.addProperty("actual_reload_and_switch_cleanup",true);
                    mc.player.getInventory().selected=0;next(12);
                }
                case 12->{mc.player.getInventory().selected=0;if(age<60)return;mc.options.keyAttack.setDown(true);if(age<95)return;
                    check(NativeWeaponSequenceAudio.snapshot(mc.player)!=null,"actual active conditional sound session before resource reload");
                    var cache=com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.profileCacheCounters();
                    check(cache[1]>acceptedShots/2,"actual automatic fire reuses decoded audio profile");RESULT.add("audio_cache_before_reload",JSON.toJsonTree(cache));
                    var pcmCache=NativeSampleAccurateAudio.counters();RESULT.add("pcm_playlists_before_reload",JSON.toJsonTree(pcmCache));
                    check(pcmCache.length==4&&pcmCache[0]==2&&pcmCache[1]>0&&pcmCache[2]==8&&pcmCache[3]>0,
                        "four local/four remote PCM clips decoded once and shared across sessions: "+Arrays.toString(pcmCache));
                    checkPcmPlayback();
                    check(NativeSustainedAudio.counters()[3]>0,"actual sustained session remains active while attack is held before resource reload");
                    sustainedClearBefore=NativeSustainedAudio.clearCounters();
                    RESULT.add("sustained_clear_before_reload",JSON.toJsonTree(sustainedClearBefore));
                    // Keep attack held through the real reload hooks. Releasing
                    // first would let the normal tick delete the session and
                    // conceal a stale-profile resource lifecycle bug.
                    resourceReload=mc.reloadResourcePacks();
                    resourceReload.thenRun(()->mc.execute(()->mc.options.keyAttack.setDown(false)));next(13);
                }
                case 13->{if(!resourceReload.isDone()||age<20)return;resourceReload.join();
                    var sustainedClear=NativeSustainedAudio.clearCounters();
                    check(sustainedClear[0]>sustainedClearBefore[0]&&sustainedClear[2]>sustainedClearBefore[2],
                        "actual resource reload clears a still-held sustained session and its old DSP profile");
                    check(NativeSustainedAudio.counters()[3]==0,"no sustained session survives actual resource reload/release");
                    RESULT.add("sustained_clear_after_reload",JSON.toJsonTree(sustainedClear));
                    RESULT.addProperty("actual_held_sustained_resource_reload_cleanup",true);
                    check(NativeWeaponSequenceAudio.snapshot(mc.player)==null,"actual resource reload clears old conditional voice session despite same resource manager");
                    check(NativeWeaponSequenceAudio.voices(mc.player).isEmpty(),"no old voices after resource reload");
                    RESULT.add("audio_cache_after_reload",JSON.toJsonTree(com.atlanticpho.destiny2mod.client.sound.NativeWeaponAudio.profileCacheCounters()));
                    var pcmCache=NativeSampleAccurateAudio.counters();RESULT.add("pcm_playlists_after_reload",JSON.toJsonTree(pcmCache));
                    check(pcmCache.length==4&&pcmCache[0]==2&&pcmCache[1]==0&&pcmCache[2]==8&&pcmCache[3]>0,
                        "actual reload publishes both PCM playlists without old voice starts: "+Arrays.toString(pcmCache));
                    checkPcmPlayback();
                    check(glErrors==0,"no GL errors after resource reload");RESULT.addProperty("actual_active_session_resource_reload_cleanup",true);
                    check(tailFailure==null,tailFailure==null?"actual tail effect channel binding":tailFailure);
                    check(localTailBypassed,"actual local original distance-zero tail bypass consumed PCM");
                    check(remoteTailProcessed,"actual remote original distance curve activated both DSP stages");
                    check(remoteTailCrossedBypass,"one actual remote tail crosses original distance threshold without replacing its PCM stream");
                    RESULT.addProperty("actual_local_original_tail_bypass",localTailBypassed);
                    RESULT.addProperty("actual_remote_original_tail_dsp",remoteTailProcessed);
                    RESULT.addProperty("actual_remote_tail_live_bypass_transition",remoteTailCrossedBypass);
                    RESULT.add("original_tail_voices",JSON.toJsonTree(TAIL_VOICES));
                    RESULT.add("original_tail_stream_counters",JSON.toJsonTree(NativeFutzBoxStream.counters()));
                    RESULT.add("final_audio_counters",JSON.toJsonTree(NativeWeaponSequenceAudio.counters()));write(mc,"PASS");Destiny2Mod.LOGGER.info("[BusinessCycleClient] PASS {}",RESULT);done=true;mc.stop();
                }
                default->throw new AssertionError("Unknown stage");
            }
        }catch(Throwable error){if(output!=null){RESULT.addProperty("failure",error.toString());write(mc,"FAIL");}throw error instanceof RuntimeException runtime?runtime:new IllegalStateException(error);}
    }
}
