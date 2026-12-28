package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.network.AbilityRequestPacket;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Complete-skill client harness; test sourceSet only, opt-in and never an
 * admission override. Uses the same packet as normal Z, actual server stages,
 * tracked projectile, final rendered frame and cast cleanup. Observer mode
 * issues no ability request and verifies the remote server's lifecycle. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeSolarGrenadeFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.solarGrenadeFullHarness");
    private static final boolean OBSERVER=System.getProperty("destiny2mod.solarGrenadeFullRole","caster").equals("observer");
    private static final boolean DIAGNOSTIC=Boolean.getBoolean("destiny2mod.solarGrenadeHarnessDiagnostic")||Boolean.getBoolean("destiny2mod.solarGrenadeDevelopmentDiagnostic");
    private static final boolean SHARED_DIAGNOSTIC=DIAGNOSTIC&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticShared");
    private static final boolean CANCEL_DIAGNOSTIC=DIAGNOSTIC&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticCancel");
    private static final boolean DEATH_DIAGNOSTIC=DIAGNOSTIC&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticDeath");
    private static final boolean INTERRUPT_DIAGNOSTIC=CANCEL_DIAGNOSTIC||DEATH_DIAGNOSTIC;
    private static final String[] CASES=DIAGNOSTIC&&!SHARED_DIAGNOSTIC?new String[]{System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","fp")}:new String[]{"fp","tp"};
    private record Capture(String name,NativeSolarGrenadeOwner.Identity requestedIdentity,long afterSerial) {}
    private static final ArrayDeque<Capture> screenshots=new ArrayDeque<>();
    private static jdk.jfr.Recording diagnosticProfile;
    private static final Set<String> captured=new HashSet<>();
    private static final java.util.Map<Long,Integer> serverCases=new java.util.HashMap<>();
    private static final Set<Long> acknowledged=new HashSet<>();
    private static final java.util.Map<String,long[]> actualCommands=new java.util.LinkedHashMap<>();
    private static NativeSolarGrenadeOwner.Identity identity;
    private static long began=-1,ready=-1,fieldTick=-1,lastCast=-1,lastTick=-1,requestTick=-1,lastReceiptSerial=-1;
    private static long completedCastFrames,particleRasterFrames,field20RasterFrames,field60RasterFrames;
    private static long screenshotSerial=-1;
    private static long collectorFrames,cpuBirths,cpuUpdates,gpuBirthDispatches,gpuUpdateDispatches,gpuPrepareDispatches,collectorRasterDraws;
    private static final Set<String> cpuTags=new HashSet<>(),gpuTags=new HashSet<>(),rasterTags=new HashSet<>();
    private static int scenario,phases;
    private static boolean commandSent,requested,complete,seenTracked,remoteReady,publishRequested,caseFinished,barrierSent;
    private static Path output;
    private static String lastStartupScreen="";
    private static int startupFrames;
    private static int flightCaptures;
    private static int castCaptures;
    private static long lastCastCapture=-1;
    private static long lastCastCaptureTick=Long.MIN_VALUE;
    private static long lastFlightCapture=-1;
    private static long cancelSent=-1,retiredQuiet=-1;
    private static int cancelChoice=-1;
    private static boolean cancelAcknowledged;
    private static boolean diagnosticRespawnRequested;
    private static boolean observerConfigured,observerReadySent;
    private static long lastVideoNanos,firstVideoNanos;
    private static int videoFrames;
    private static java.util.concurrent.CompletableFuture<Void> diagnosticReload;
    private static boolean reloadAcknowledged;
    private static final java.util.concurrent.atomic.AtomicInteger pendingImages=new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.ExecutorService imageWriter=java.util.concurrent.Executors.newSingleThreadExecutor(r->{
        var thread=new Thread(r,"Solar diagnostic PNG writer");thread.setDaemon(true);return thread;});
    private static volatile Throwable imageWriteFailure;
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System event) {
        if(!ENABLED)return;String message=event.getMessage().getString();
        if(message.startsWith("[SolarFullFixture] CAST_ID ")){var words=message.substring("[SolarFullFixture] CAST_ID ".length()).split(" ");serverCases.put(Long.parseLong(words[0]),java.util.Arrays.asList(CASES).indexOf(words[1]));}
        if(message.startsWith("[SolarFullFixture] CASE_ACK ")){var words=message.substring("[SolarFullFixture] CASE_ACK ".length()).split(" ");acknowledged.add(Long.parseLong(words[0]));}
        if(OBSERVER&&message.startsWith("[SolarFullFixture] OBSERVER_CONFIGURED "))observerConfigured=true;
        if(OBSERVER)return;
        if(message.startsWith("[SolarFullFixture] OBSERVER_READY "))remoteReady=true;
        if(message.startsWith("[SolarFullFixture] READY "+CASES[Math.min(scenario,CASES.length-1)]+" "))ready=Minecraft.getInstance().level.getGameTime();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(ClientTickEvent.Post event) {
        if(!ENABLED||complete)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        if(imageWriteFailure!=null)throw new IllegalStateException("Actual frame PNG write failed",imageWriteFailure);
        if(DIAGNOSTIC&&!requested&&!mc.player.isAlive()) {
            if(!diagnosticRespawnRequested){diagnosticRespawnRequested=true;mc.player.connection.send(
                    new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));}
            return;
        }
        long now=mc.level.getGameTime();if(now==lastTick)return;lastTick=now;
        if(diagnosticReload!=null&&diagnosticReload.isDone()&&!reloadAcknowledged){diagnosticReload.join();reloadAcknowledged=true;journal("actual_resource_reload_completed",null);}
        if(output==null)output=DIAGNOSTIC?mc.gameDirectory.toPath().resolve("solar-grenade-development-diagnostic")
                .resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")):
                mc.gameDirectory.toPath().resolve("solar-grenade-full-acceptance").resolve(OBSERVER?"observer":"caster");
        if(SHARED_DIAGNOSTIC&&!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("Full cast diagnostics require the existing third-person animation runtime; effects alone cannot prove complete action playback");
        if(OBSERVER&&observerConfigured&&!observerReadySent){mc.setScreen(null);observerReadySent=true;mc.player.connection.sendCommand("d2solarfull observer_ready");journal("observer_configuration_received_world_view_ready",null);}
        if((!DIAGNOSTIC||SHARED_DIAGNOSTIC)&&!OBSERVER&&!publishRequested&&mc.getSingleplayerServer()!=null) {
            publishRequested=true;var server=mc.getSingleplayerServer();
            //The isolated diagnostic clients use offline development names,
            //as the project's other loopback two-client fixtures do.
            if(SHARED_DIAGNOSTIC)server.setUsesAuthentication(false);
            //Same client-thread API as vanilla ShareToLanScreen, not a fake
            //observer or a second server-side ability activation.
            if(!server.isPublished()&&!server.publishServer(net.minecraft.world.level.GameType.SURVIVAL,false,25596))fail("Full Solar observer LAN publication failed");
            Destiny2Mod.LOGGER.info("[SolarFullClient] actual integrated server published on25596; waiting for SolarObserver ready");
        }
        if(began<0)began=now;if(now-began>3600)fail("Whole-skill harness timed out");
        if(caseFinished) {
            if(!screenshots.isEmpty()||pendingImages.get()!=0)return;
            if(DIAGNOSTIC&&!SHARED_DIAGNOSTIC) {
                if(diagnosticProfile!=null) {
                    diagnosticProfile.stop();try{diagnosticProfile.dump(output.resolve("actual-cast-profile.jfr"));}
                    catch(java.io.IOException error){throw new IllegalStateException("Cast profile dump failed",error);}
                    diagnosticProfile.close();diagnosticProfile=null;
                }
                complete=true;journal("DEVELOPMENT_DIAGNOSTIC_FLOW_CAPTURED_REVIEW_PNG",null);
                Destiny2Mod.LOGGER.info("[SolarFullClient] Development diagnostic captured one real cast; full visual acceptance remains unverified");
                mc.stop();return;
            }
            if(!barrierSent){barrierSent=true;mc.player.connection.sendCommand("d2solarfull done "+identity.cast()+" "+CASES[scenario]);journal("local_retired_png_written_barrier_wait",null);}
            if(!acknowledged.contains(identity.cast()))return;
            lastCast=identity.cast();scenario++;
            if(scenario>=CASES.length){complete=true;journal(SHARED_DIAGNOSTIC?"SHARED_DEVELOPMENT_DIAGNOSTIC_CAPTURED_REVIEW_PNG":"FULL_FLOW_COMMAND_AND_RECORD_EVIDENCE_COMPLETE_REVIEW_PNG",null);Destiny2Mod.LOGGER.info("[SolarFullClient] {} completed actual shared-cast FP/TP phases, final-frame PNGs, device submission and CPU/GPU record receipts; visual image review still required",OBSERVER?"observer":"caster");if(SHARED_DIAGNOSTIC)mc.stop();}
            else {identity=null;phases=0;fieldTick=-1;ready=-1;requestTick=-1;requested=false;seenTracked=false;commandSent=OBSERVER;caseFinished=false;barrierSent=false;retiredQuiet=-1;castCaptures=flightCaptures=0;actualCommands.clear();completedCastFrames=particleRasterFrames=field20RasterFrames=field60RasterFrames=0;collectorFrames=cpuBirths=cpuUpdates=gpuBirthDispatches=gpuUpdateDispatches=gpuPrepareDispatches=collectorRasterDraws=0;cpuTags.clear();gpuTags.clear();rasterTags.clear();}
            return;
        }
        if(!commandSent) {
            commandSent=true;mc.setScreen(null);
            if(OBSERVER){mc.options.setCameraType(CameraType.FIRST_PERSON);mc.player.connection.sendCommand("d2solarfull observer");journal("observer_wait",null);}
            else {mc.options.setCameraType(CASES[scenario].equals("fp")?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_BACK);mc.player.connection.sendCommand("d2solarfull "+CASES[scenario]);journal("fixture_request",null);}
        }
        if(!OBSERVER&&!requested&&ready>=0&&now-ready>=40&&(DIAGNOSTIC&&!SHARED_DIAGNOSTIC||remoteReady)) {
            if(DIAGNOSTIC&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticProfile")) {
                diagnosticProfile=new jdk.jfr.Recording();diagnosticProfile.enable("jdk.ExecutionSample").withPeriod(java.time.Duration.ofMillis(5));
                diagnosticProfile.setDumpOnExit(true);
                try{Files.createDirectories(output);diagnosticProfile.setDestination(output.resolve("actual-cast-profile.jfr"));}
                catch(java.io.IOException error){throw new IllegalStateException("Cast profile destination failed",error);}
                diagnosticProfile.start();
            }
            requested=true;requestTick=now;NetworkHandler.sendToServer(new AbilityRequestPacket(1));journal("normal_Z_equivalent_request",null);
        }
        if(CANCEL_DIAGNOSTIC&&cancelSent>=0) {
            var loadout=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;
            if(!cancelAcknowledged&&loadout!=null&&loadout.grenade()==cancelChoice){cancelAcknowledged=true;journal("cancel_actual_loadout_change_acknowledged",null);}
            if(now-cancelSent>10&&(!cancelAcknowledged||NativeSolarGrenadeFactory.liveCasts().stream().anyMatch(cast->cast.identity().equals(identity))))fail("Actual selection cancellation was not acknowledged and retired within10 ticks");
        }
        if(DEATH_DIAGNOSTIC&&cancelSent>=0) {
            if(!cancelAcknowledged&&!mc.player.isAlive()){cancelAcknowledged=true;journal("actual_caster_death_acknowledged",null);}
            if(now-cancelSent>10&&(!cancelAcknowledged||NativeSolarGrenadeFactory.liveCasts().stream().anyMatch(cast->cast.identity().equals(identity))))fail("Actual death was not acknowledged and retired within10 ticks");
        }
        var snapshots=NativeSolarGrenadeOwner.snapshots();NativeSolarGrenadeOwner.Snapshot current=null;
        for(var snapshot:snapshots) {
            if(snapshot.cast()==null||snapshot.identity().cast()<=lastCast)continue;
            if(!serverCases.containsKey(snapshot.identity().cast())||serverCases.get(snapshot.identity().cast())!=scenario)continue;
            if(OBSERVER&&snapshot.identity().owner()==mc.player.getId()||!OBSERVER&&snapshot.identity().owner()!=mc.player.getId())continue;
            if(OBSERVER) {String wanted=System.getProperty("destiny2mod.solarGrenadeFullCaster","SolarCaster");var owner=mc.level.getEntity(snapshot.identity().owner());if(owner==null||!owner.getName().getString().equals(wanted))continue;}
            if(identity==null)identity=snapshot.identity();if(identity.equals(snapshot.identity())){current=snapshot;break;}
        }
        if(current!=null) {
            if((phases&1)==0){phases|=1;stage("cast",current);}
            if(current.release()!=null&&(phases&2)==0){phases|=2;stage("release",current);}
            seenTracked|=current.projectileTracked();
            if(current.projectileTracked())stage("tracked_projectile",current);
            if(current.field()!=null) {
                if((phases&4)==0){phases|=4;fieldTick=current.field().serverTick();stage("collision_field_start",current);
                    //Entity impacts use the existing MC upward normal; only
                    //block/barricade contacts supply a geometric face normal.
                    //The prepared entity is above the floor and before the wall.
                    if(DIAGNOSTIC&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticEntityHit")&&(current.field().position().z>=4||current.field().position().y<=80.5))fail("Diagnostic did not reach the prepared direct entity collision region");
                    if(DIAGNOSTIC&&!OBSERVER&&CASES[scenario].equals("tp")){mc.player.connection.sendCommand("d2solarfull diagnostic_side_view");journal("development_diagnostic_side_view_after_real_collision",current);}}
                if(now-fieldTick>=20)stage("field_20",current);if(now-fieldTick>=60)stage("field_60",current);
                if(DIAGNOSTIC&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticReload")&&diagnosticReload==null&&now-fieldTick>=20) {
                    journal("actual_resource_reload_requested_during_field",current);diagnosticReload=mc.reloadResourcePacks();
                }
                if(now-fieldTick>=80)stage("field_80_ending",current);if(now-fieldTick>=95)stage("field_95_ending",current);
                if(CANCEL_DIAGNOSTIC&&cancelSent<0&&now-fieldTick>=40) {
                    var loadout=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;
                    if(loadout==null)fail("Cancellation needs the actual synchronized loadout");
                    cancelChoice=loadout.grenade()==0?1:0;cancelSent=now;
                    NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,cancelChoice));
                    journal("actual_grenade_selection_cancel_request_choice="+cancelChoice,current);
                }
                if(DEATH_DIAGNOSTIC&&cancelSent<0&&now-fieldTick>=40) {
                    cancelSent=now;mc.player.connection.sendCommand("d2solarfull diagnostic_death");
                    journal("actual_caster_lethal_damage_request",current);
                }
            }
            if(current.castEnded())stage("normal_cast_end_field_survives",current);
        } else if(identity!=null&&phases==7&&fieldTick>=0&&now-fieldTick>=(INTERRUPT_DIAGNOSTIC?40:100)) {
            if(NativeSolarGrenadeFactory.liveCasts().stream().anyMatch(cast->cast.identity().equals(identity)))return;
            if(DIAGNOSTIC) {
                if(retiredQuiet<0){retiredQuiet=now;stage("whole_cast_retired",null);journal("actual_cast_retired_begin_20_tick_quiet_check",null);}
                if(now-retiredQuiet<20)return;
                if(!NativeSolarMcRenderer.particleReceipts().isEmpty())fail("Particle collector retained records after20 retired ticks");
                stage("whole_cast_retired_quiet20",null);
            }
            stage("whole_cast_retired",null);journal("case_complete_tracked="+seenTracked,null);
            if(!seenTracked)fail("Client never observed this actual tracked projectile");
            if(completedCastFrames==0||particleRasterFrames==0||field20RasterFrames==0||!INTERRUPT_DIAGNOSTIC&&field60RasterFrames==0)
                fail("Same-cast complete rendered frames/particle raster submissions were absent during the persistent field");
            if(collectorFrames==0||cpuBirths==0||cpuUpdates==0||collectorRasterDraws==0||cpuTags.isEmpty()||rasterTags.isEmpty())
                fail("Same-cast actual CPU birth/update/raster collector receipts were absent");
            if(!gpuTags.isEmpty()&&(gpuBirthDispatches==0||gpuUpdateDispatches==0||gpuPrepareDispatches==0))
                fail("Admitted GPU particle sources lack their actual birth/update/prepare commands");
            if(SHARED_DIAGNOSTIC) {
                boolean hostile=OBSERVER&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticHostileObserver");
                String expected=hostile?"80C357B7":"80C357B2",other=hostile?"80C357B2":"80C357B7";
                if(!rasterTags.contains(expected)||rasterTags.contains(other))fail("Actual viewer relationship selected unexpected persistent material; expected "+expected+" actual="+rasterTags);
                journal("actual_viewer_branch_material_"+expected,null);
            }
            caseFinished=true;
        }
        if(!OBSERVER&&requested&&identity==null&&now-requestTick>80)fail("Normal server ability request produced no accepted CAST");
    }
    private static void stage(String label,NativeSolarGrenadeOwner.Snapshot snapshot) {
        String key=CASES[Math.min(scenario,CASES.length-1)]+"_"+label;if(!captured.add(key))return;
        var receipt=NativeSolarFrameReceipt.latest();screenshots.add(new Capture(key,identity,receipt==null?-1:receipt.serial()));journal(label,snapshot);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void frame(RenderFrameEvent.Post event) {
        if(!ENABLED)return;
        var client=Minecraft.getInstance();
        if(DIAGNOSTIC&&client.level==null) {
            if(client.screen==null||client.getOverlay()!=null)return;
            String name=client.screen.getClass().getSimpleName();
            if(++startupFrames>=60&&!name.equals(lastStartupScreen)) {
                lastStartupScreen=name;var folder=client.gameDirectory.toPath().resolve("solar-grenade-development-diagnostic")
                        .resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1"));
                try {Files.createDirectories(folder);try(var image=Screenshot.takeScreenshot(client.getMainRenderTarget())){image.writeToFile(folder.resolve("startup_"+name+".png"));}}
                catch(java.io.IOException error){throw new IllegalStateException("Solar diagnostic startup screenshot failed",error);}
                Destiny2Mod.LOGGER.info("[SolarDiagnostic] pre_world_screen={} actual framebuffer captured; no skill cast yet",name);
            }
            if(SHARED_DIAGNOSTIC&&OBSERVER&&startupFrames>=60&&name.equals("DisconnectedScreen"))fail("Development observer connection failed; actual disconnected framebuffer retained");
            return;
        }
        if(output==null)return;recordCompletedFrame();
        if(DIAGNOSTIC&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticVideo")&&!caseFinished&&ready>=0&&client.level.getGameTime()-ready>=20) {
            long now=System.nanoTime();
            if(now-lastVideoNanos>=33_333_333L&&pendingImages.get()<60) {
                lastVideoNanos=now;if(firstVideoNanos==0)firstVideoNanos=now;videoFrames++;
                String file=String.format(java.util.Locale.ROOT,"video_%s/frame_%06d.png",CASES[scenario],videoFrames);
                try{captureActualFrame(output.resolve(file));}
                catch(java.io.IOException error){throw new IllegalStateException("Actual whole-cast video frame capture failed",error);}
                var row=new JsonObject();row.addProperty("event","actual_video_frame");row.addProperty("file",file);row.addProperty("monotonicNanos",now-firstVideoNanos);
                row.addProperty("tick",client.level.getGameTime());row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);write(row);
            }
        }
        if(SHARED_DIAGNOSTIC&&identity!=null&&!caseFinished&&(client.screen!=null||client.getOverlay()!=null))fail("Shared active frame is covered by a screen/overlay; cannot credit its world pixels");
        if(SHARED_DIAGNOSTIC&&OBSERVER&&identity!=null&&!caseFinished) {
            var caster=client.level.getEntity(identity.owner());
            if(caster!=null&&client.player.distanceToSqr(caster)<1)fail("Observer camera overlaps the caster; cannot credit occluded world pixels");
        }
        if(DIAGNOSTIC&&identity!=null&&castCaptures<20) {
            var receipt=NativeSolarFrameReceipt.latest();
            var state=NativeSolarGrenadeOwner.snapshots().stream().filter(s->s.identity().equals(identity)&&!s.castEnded()).findFirst().orElse(null);
            //One actual completed frame per world tick spans the action rather
            //than spending the entire image budget in its first few ticks.
            if(state!=null&&receipt!=null&&receipt.serial()!=lastCastCapture&&client.level.getGameTime()!=lastCastCaptureTick&&receipt.casts().contains(identity)) {
                lastCastCapture=receipt.serial();lastCastCaptureTick=client.level.getGameTime();castCaptures++;
                try{captureActualFrame(output.resolve("actual_cast_"+castCaptures+"_frame_"+receipt.serial()+".png"));}
                catch(java.io.IOException error){throw new IllegalStateException("Actual pre-release cast capture failed",error);}
                journal("actual_action_png_age="+(client.level.getGameTime()-state.cast().serverTick())+" released="+(state.release()!=null),state);
            }
        }
        if(DIAGNOSTIC&&Boolean.getBoolean("destiny2mod.solarGrenadeDiagnosticFlight")&&identity!=null&&flightCaptures<12) {
            var receipt=NativeSolarFrameReceipt.latest();
            var state=NativeSolarGrenadeOwner.snapshots().stream().filter(s->s.identity().equals(identity)&&s.projectileTracked()).findFirst().orElse(null);
            if(state!=null&&receipt!=null&&receipt.serial()!=lastFlightCapture&&receipt.casts().contains(identity)) {
                lastFlightCapture=receipt.serial();flightCaptures++;
                try{captureActualFrame(output.resolve("actual_flight_"+flightCaptures+"_frame_"+receipt.serial()+".png"));}
                catch(java.io.IOException error){throw new IllegalStateException("Actual tracked flight capture failed",error);}
                journal("actual_tracked_flight_png_position="+state.currentProjectilePoint(),state);
            }
        }
        if(screenshots.isEmpty())return;var capture=screenshots.getFirst();var mc=Minecraft.getInstance();var receipt=NativeSolarFrameReceipt.latest();
        if(receipt==null||receipt.serial()<=capture.afterSerial()||receipt.gameTick()!=mc.level.getGameTime())return;
        boolean retired=capture.name().contains("whole_cast_retired");
        if(retired?!receipt.casts().isEmpty():!receipt.casts().contains(capture.requestedIdentity()))return;
        screenshots.removeFirst();screenshotSerial=receipt.serial();String name=capture.name()+"_frame_"+screenshotSerial;
        try {captureActualFrame(output.resolve(name+".png"));
            var actual=NativeSolarGrenadeOwner.snapshots().stream().filter(s->s.identity().equals(capture.requestedIdentity())).findFirst().orElse(null);
            journal("actual_frame_png:"+name+" requested_identity="+capture.requestedIdentity(),actual);}
        catch(java.io.IOException error){throw new IllegalStateException("Full Solar actual screenshot failed",error);}
    }
    /** Read the actual completed frame on its render thread, then encode off
     * thread. Synchronous PNG compression otherwise advances the server several
     * ticks between adjacent cast frames and distorts this diagnostic itself.
     */
    private static void captureActualFrame(Path path) throws java.io.IOException {
        Files.createDirectories(path.getParent());
        var pixels=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());pendingImages.incrementAndGet();
        imageWriter.execute(()->{try(pixels){pixels.writeToFile(path);}catch(Throwable error){imageWriteFailure=error;}
            finally{pendingImages.decrementAndGet();}});
    }
    private static void recordCompletedFrame() {
        var receipt=NativeSolarFrameReceipt.latest();
        if(identity==null||caseFinished||receipt==null||receipt.serial()==lastReceiptSerial||!receipt.casts().contains(identity))return;
        lastReceiptSerial=receipt.serial();
        //The two prepared scenarios issue exactly one cast at a time. Reject
        //ambiguous aggregate attribution instead of crediting another cast.
        if(receipt.casts().size()!=1)fail("Full fixture received an unrelated simultaneous cast in an aggregate frame receipt");
        completedCastFrames++;boolean particles=false;
        var submitted=new com.google.gson.JsonArray();
        var collector=NativeSolarMcRenderer.particleReceipts().stream().filter(row->row.cast().equals(identity)&&row.frameSerial()==receipt.serial()).findFirst().orElse(null);
        if(collector==null)fail("Completed device frame has no matching same-cast same-serial particle collector receipt");
        collectorFrames++;cpuBirths+=collector.cpuBirths();cpuUpdates+=collector.cpuUpdates();gpuBirthDispatches+=collector.gpuBirthDispatches();
        gpuUpdateDispatches+=collector.gpuUpdateDispatches();gpuPrepareDispatches+=collector.gpuPrepareDispatches();collectorRasterDraws+=collector.rasterDraws();
        cpuTags.addAll(collector.cpuTags());gpuTags.addAll(collector.gpuTags());rasterTags.addAll(collector.rasterTags());
        for(var command:receipt.submissions()) {
            String key=command.domain()+":"+command.stage();long[] count=actualCommands.computeIfAbsent(key,ignored->new long[2]);
            count[0]+=command.commands();count[1]+=command.elements();
            particles|=command.domain().equals("particles")&&command.stage().equals("Raster")&&command.commands()>0&&command.elements()>0;
            JsonObject row=new JsonObject();row.addProperty("domain",command.domain());row.addProperty("material",command.material());
            row.addProperty("stage",command.stage());row.addProperty("colourTargets",command.colourTargets());row.addProperty("commands",command.commands());row.addProperty("elements",command.elements());submitted.add(row);
        }
        if(particles){particleRasterFrames++;if(fieldTick>=0&&receipt.gameTick()-fieldTick>=20)field20RasterFrames++;if(fieldTick>=0&&receipt.gameTick()-fieldTick>=60)field60RasterFrames++;}
        JsonObject row=new JsonObject();row.addProperty("event","completed_actual_device_frame");row.addProperty("role",OBSERVER?"observer":"caster");
        row.addProperty("scenario",CASES[Math.min(scenario,CASES.length-1)]);row.addProperty("owner",identity.owner());row.addProperty("cast",identity.cast());
        row.addProperty("serial",receipt.serial());row.addProperty("gameTick",receipt.gameTick());row.add("submissions",submitted);
        row.addProperty("development_diagnostic",DIAGNOSTIC);
        JsonObject records=new JsonObject();records.addProperty("frameSerial",collector.frameSerial());records.addProperty("cpuBirths",collector.cpuBirths());
        records.addProperty("cpuUpdates",collector.cpuUpdates());records.addProperty("cpuLive",collector.cpuLive());records.addProperty("gpuBirthDispatches",collector.gpuBirthDispatches());
        records.addProperty("gpuUpdateDispatches",collector.gpuUpdateDispatches());records.addProperty("gpuPrepareDispatches",collector.gpuPrepareDispatches());records.addProperty("rasterDraws",collector.rasterDraws());
        records.add("cpuTags",strings(collector.cpuTags()));records.add("gpuTags",strings(collector.gpuTags()));records.add("rasterTags",strings(collector.rasterTags()));row.add("records",records);
        write(row);
    }
    private static void journal(String label,NativeSolarGrenadeOwner.Snapshot snapshot) {
        JsonObject row=new JsonObject();row.addProperty("event",label);row.addProperty("role",OBSERVER?"observer":"caster");row.addProperty("scenario",CASES[Math.min(scenario,CASES.length-1)]);row.addProperty("tick",lastTick);row.addProperty("frame",GuardianPoseSockets.frame());
        row.addProperty("development_diagnostic",DIAGNOSTIC);row.addProperty("visual_acceptance_passed",false);
        row.addProperty("runtime_diagnostic_override",NativeSolarMaterialGl.DEVELOPMENT_DIAGNOSTIC);
        row.addProperty("player_animator_installed",com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled());
        var mc=Minecraft.getInstance();if(mc.player!=null){row.addProperty("localPosition",mc.player.position().toString());row.addProperty("cameraPosition",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("cameraType",mc.options.getCameraType().name());row.addProperty("coveringScreen",mc.screen==null?"none":mc.screen.getClass().getSimpleName());}
        if(identity!=null){row.addProperty("owner",identity.owner());row.addProperty("cast",identity.cast());}
        if(identity!=null&&mc.level!=null&&mc.level.getEntity(identity.owner()) instanceof net.minecraft.client.player.AbstractClientPlayer actor) {
            row.addProperty("owner_action_kind",com.atlanticpho.destiny2mod.client.GuardianActionClient.actionKind(actor));
            row.addProperty("owner_action_time",com.atlanticpho.destiny2mod.client.GuardianActionClient.actionTime(actor,0));
            var motion=com.atlanticpho.destiny2mod.client.GuardianActionClient.motionFrame(actor,0);
            if(motion!=null)row.addProperty("owner_action_clip",motion.definition().clip());
        }
        if(snapshot!=null){row.addProperty("tracked",snapshot.projectileTracked());row.addProperty("castEnded",snapshot.castEnded());if(snapshot.field()!=null){row.addProperty("field",snapshot.field().fieldIdentity());row.addProperty("fieldDeadline",snapshot.field().deadline());row.addProperty("fieldPosition",snapshot.field().position().toString());row.addProperty("fieldNormal",snapshot.field().normal().toString());}}
        row.addProperty("same_cast_assemblies",identity==null?0:NativeSolarGrenadeFactory.liveCasts().stream().filter(cast->cast.identity().equals(identity)).mapToInt(cast->cast.originalNodes().size()).sum());
        row.addProperty("completed_device_frames",completedCastFrames);row.addProperty("particle_raster_frames",particleRasterFrames);
        row.addProperty("screenshot_completed_frame_serial",screenshotSerial);
        row.addProperty("field20_particle_raster_frames",field20RasterFrames);row.addProperty("field60_particle_raster_frames",field60RasterFrames);
        row.addProperty("collector_frames",collectorFrames);row.addProperty("cpu_births",cpuBirths);row.addProperty("cpu_updates",cpuUpdates);
        row.addProperty("gpu_birth_dispatches",gpuBirthDispatches);row.addProperty("gpu_update_dispatches",gpuUpdateDispatches);row.addProperty("gpu_prepare_dispatches",gpuPrepareDispatches);row.addProperty("collector_raster_draws",collectorRasterDraws);
        row.add("cpu_tags",strings(cpuTags));row.add("gpu_tags",strings(gpuTags));row.add("raster_tags",strings(rasterTags));
        var commands=new JsonObject();actualCommands.forEach((key,count)->{var totals=new JsonObject();totals.addProperty("commands",count[0]);totals.addProperty("elements",count[1]);commands.add(key,totals);});row.add("submitted",commands);
        write(row);
    }
    private static com.google.gson.JsonArray strings(java.util.Collection<String> values){var result=new com.google.gson.JsonArray();values.stream().sorted().forEach(result::add);return result;}
    private static void write(JsonObject row) {
        try {Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardCharsets.UTF_8,StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(java.io.IOException error){throw new IllegalStateException("Full Solar timeline write failed",error);}
        Destiny2Mod.LOGGER.info("[SolarFullClient] {}",row);
    }
    private static void fail(String reason){journal("FAIL:"+reason,null);throw new IllegalStateException(reason);}
    private NativeSolarGrenadeFullClientHarness(){}
}
