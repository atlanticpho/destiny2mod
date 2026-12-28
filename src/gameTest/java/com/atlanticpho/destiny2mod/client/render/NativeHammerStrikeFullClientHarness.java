package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Actual moving sprint, paid slot2 C2S, source stages and framebuffer ages.
 * All output is development evidence and requires human visual review. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeHammerStrikeFullClientHarness {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.hammerStrikeFullHarness");
    private static final String CHOICE=System.getProperty("destiny2mod.hammerStrikeDiagnosticCase",System.getProperty("destiny2mod.solarGrenadeDiagnosticCase","suite"));
    private static final String[] CASES=CHOICE.equals("suite")?new String[]{"normal","cover","miss","cancel","death","direction"}:new String[]{CHOICE};
    private static final Set<String> EXPECTED_PARTICLES=Set.of("80D8EB0E","80D8EB13","80D8EB16","80D8EB18","80D8EB1C","80D8FD0C","80D91D4D","80D91DE9","80D91DEE","80D91DF0","80D91DF4","80D91DF6","80D91DF9","80D91E03");
    private static final Set<String> NON_RASTER_ENVIRONMENT=Set.of("80D8EB0E","80D8EB13","80D8EB16","80D8EB18");
    private static final Set<String> EXPECTED_SCREENS=Set.of("80D906DF","80D906E1");
    private static final Set<String> EXPECTED_BODY=Set.of("80D906F2","80D906F8","80D906FE");
    private static int index;private static String scenario=CASES[0];private static Path output;
    private static final Set<String> CAPTURED=new HashSet<>(),ALLOCATED=new TreeSet<>(),CPU=new TreeSet<>(),RASTERS=new TreeSet<>(),SCREENS=new TreeSet<>(),BODY_ACTIVE=new TreeSet<>(),BODY_DRAWN=new TreeSet<>(),SCREEN_DRAWN=new TreeSet<>();
    private static final Set<Integer> PHASES=new TreeSet<>();private static final ArrayDeque<String> CAPTURES=new ArrayDeque<>();
    private static NativeSolarGrenadeOwner.Identity identity;
    private static long begin=-1,ready=-1,sprintReady=-1,request=-1,cast=-1,start=-1,death=-1,abort=-1,quiet=-1,lastTick=-1,lastFrame=-1,lastParticle=-1;
    private static int armSamples,actionSamples,cpuBirths,rasterFrames,screenFrames,bodyFrames;
    private static boolean configured,sprinting,stoppedInput,respawned,viewRequested,returned,checkSent,checkAck,complete,done;
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e){if(!ENABLED)return;var mc=Minecraft.getInstance();String s=e.getMessage().getString();
        if(checkSent&&!checkAck&&(s.equals("An unexpected error occurred trying to execute that command")||s.startsWith("Real swept contact")))fail("actual server fixture check rejected the flow: "+s);
        if(s.equals("[HammerStrikeFixture] READY "+scenario))ready=mc.level.getGameTime();
        if(s.startsWith("[HammerStrikeFixture] SPRINT_READY ")){sprintReady=Long.parseLong(s.substring("[HammerStrikeFixture] SPRINT_READY ".length()));journal("actual_server_moving_sprint_ready");}
        if(s.startsWith("[HammerStrikeFixture] PAID ")){var a=s.split(" ");cast=Long.parseLong(a[2]);start=Long.parseLong(a[3]);identity=new NativeSolarGrenadeOwner.Identity(mc.player.getId(),cast);journal("actual_paid_action178_A8F0_accepted");}
        if(s.startsWith("[HammerStrikeFixture] DEAD ")){death=Long.parseLong(s.substring("[HammerStrikeFixture] DEAD ".length()));journal("actual_server_owner_death");}
        if(s.startsWith("[HammerStrikeFixture] ABORTED ")){abort=Long.parseLong(s.substring("[HammerStrikeFixture] ABORTED ".length()));journal("actual_server_pre_release_cancel");}
        if(s.equals("[HammerStrikeFixture] VIEW_READY")){returned=true;journal("actual_respawn_view_returned");}
        if(s.equals("[HammerStrikeFixture] CHECK "+cast+" PASS")){checkAck=true;journal("actual_server_paid_contact_own_damage_and_lifecycle_checks_passed");}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){if(!ENABLED||done)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        long now=mc.level.getGameTime();if(now==lastTick)return;lastTick=now;if(begin<0)begin=now;if(now-begin>700)fail("watchdog");
        if(output==null)output=mc.gameDirectory.toPath().resolve("hammer-strike-development-diagnostic").resolve(System.getProperty("destiny2mod.solarGrenadeDiagnosticLabel","run1")).resolve(scenario);
        if(complete){if(CAPTURES.isEmpty()){journal("DEVELOPMENT_FLOW_COMPLETE_REVIEW_ACTUAL_AGE_PNG");if(index+1<CASES.length)next(now);else{stopMovement();done=true;}}return;}
        if(!configured){configured=true;stopMovement();mc.setCameraEntity(mc.player);mc.options.setCameraType(scenario.equals("direction")?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);mc.options.hideGui=false;mc.setScreen(null);mc.player.connection.sendCommand("d2hammerstrikefull "+scenario);return;}
        if(ready<0||now-ready<20)return;
        if(request<0){
            if(!com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled())fail("required real PlayerAnimator missing");
            aim();mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(true);mc.player.setSprinting(true);
            if(!sprinting){sprinting=true;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(mc.player,net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.START_SPRINTING));journal("actual_client_forward_and_sprint_inputs_started");}
            if(sprintReady>=0){NetworkHandler.sendToServer(new AbilityRequestPacket(2));request=now;journal("actual_paid_slot2_C2S_requested");}return;
        }
        if(cast<0){if(now-request>20)fail("real slot2 request was not accepted after actual sprint readiness");return;}
        if(!stoppedInput){stoppedInput=true;stopMovement();journal("movement_input_released_after_paid_acceptance");}
        long age=now-start;
        if(age<=12)aim();
        for(int at:new int[]{0,2,4,5,7,10,15,25,40,60})if(age>=at)capture("requested_action_threshold_"+at);
        if(scenario.equals("death")){
            if(!mc.player.isAlive()&&!respawned){respawned=true;mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));journal("actual_respawn_C2S_requested");}
            if(respawned&&mc.player.isAlive()&&!viewRequested){viewRequested=true;mc.setScreen(null);mc.setCameraEntity(mc.player);mc.player.connection.sendCommand("d2hammerstrikefull view");}
        }
        var live=live();if(live!=null){
            if(live.accepted.castIdentity()!=cast||live.id.owner()!=identity.owner())fail("own source cast identity mismatch");
            for(var phase:live.phases){if(phase.sequence!=0x80C32D85&&phase.sequence!=0x80D91E05&&phase.sequence!=0x80D91D4E)fail("unselected source action/scene was started");PHASES.add(phase.sequence);}
            if(live.release!=null)for(int at:new int[]{0,2,5,15,35})if(now-live.release.serverTick()>=at)capture("requested_release_threshold_"+at);
        }
        String reason=NativeHammerStrikePresentation.diagnosticRetirement(cast);
        if(live==null&&reason!=null&&age>26&&(!scenario.equals("death")||returned)){
            if(quiet<0){quiet=now;capture("source_scope_retired");journal("actual_source_scope_retired");}
            if(now-quiet>=20&&CAPTURES.isEmpty()){
                if(fullSourceCase())verifySourceStages(reason);
                if(scenario.equals("cancel")&&(abort<start||abort>=start+5||!(reason.equals("pre_release_cancel")||reason.equals("server_stop"))))fail("cancel did not retire before the actual release gate");
                if(scenario.equals("death")&&(death<start+5||!(reason.equals("server_stop")||reason.equals("owner_removed"))))fail("owner death did not retire its actual source scope");
                if(!checkSent){checkSent=true;mc.player.connection.sendCommand("d2hammerstrikefull check");return;}if(!checkAck)return;
                capture("quiet20");complete=true;journal("actual_paid_flow_checks_complete_MC_query_boundaries_retained");
            }
        }else if(live!=null&&quiet>=0)fail("source scope reappeared during quiet20");
    }
    private static NativeHammerStrikePresentation.Cast live(){return NativeHammerStrikePresentation.diagnosticCasts().stream().filter(c->c.id.cast()==cast).findFirst().orElse(null);}
    private static boolean fullSourceCase(){return !scenario.equals("cancel")&&!scenario.equals("death");}
    private static void verifySourceStages(String reason){
        if(!reason.equals("source_tail_retired"))fail("natural source scope used watchdog/STOP instead of draining");
        if(actionSamples==0||armSamples==0)fail("actual action178/A8F0 or posed hand sampling missing");
        if(!PHASES.containsAll(Set.of(0x80C32D85,0x80D91E05,0x80D91D4E)))fail("selected primary/two related visible scenes missing");
        if(!ALLOCATED.containsAll(EXPECTED_PARTICLES))fail("selected original particle allocations missing: "+missing(EXPECTED_PARTICLES,ALLOCATED));
        if(cpuBirths==0||rasterFrames==0||CPU.stream().allMatch(NON_RASTER_ENVIRONMENT::contains))fail("actual visible-category CPU/raster delivery missing");
        if(!SCREENS.containsAll(EXPECTED_SCREENS)||screenFrames==0)fail("two actual Work23 screen allocations/draw submissions missing");
        if(!BODY_ACTIVE.containsAll(EXPECTED_BODY)||!BODY_DRAWN.containsAll(EXPECTED_BODY)||bodyFrames==0)fail("three source Work5 body surface allocations/draw submissions missing");
    }
    private static Set<String> missing(Set<String> expected,Set<String> actual){var out=new TreeSet<>(expected);out.removeAll(actual);return out;}
    private static void aim(){var mc=Minecraft.getInstance();float yaw=scenario.equals("direction")?90:0;mc.player.setYRot(yaw);mc.player.setXRot(0);mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(yaw,0,mc.player.onGround()));}
    private static void stopMovement(){var mc=Minecraft.getInstance();mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);if(mc.player!=null)mc.player.setSprinting(false);}
    private static void capture(String label){if(CAPTURED.add(label))CAPTURES.add(label);}
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){if(!ENABLED||output==null)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        var live=live();
        if(live!=null){
            var fp=GuardianPoseSockets.current(mc.player,GuardianPoseSockets.View.FIRST_PERSON,GuardianPoseSockets.Socket.RIGHT_HAND);var tp=GuardianPoseSockets.current(mc.player,GuardianPoseSockets.View.THIRD_PERSON,GuardianPoseSockets.Socket.RIGHT_HAND);var bodyFP=NativeSolarMcMeshCapture.current(mc.player,GuardianPoseSockets.View.FIRST_PERSON);var bodyTP=NativeSolarMcMeshCapture.current(mc.player,GuardianPoseSockets.View.THIRD_PERSON);NativeHammerStrikeDiagnosticPoints.once(live,"first_actual_RenderFrame_Post","FPHand="+fp.map(p->p.frame()+":"+p.gameTime()).orElse("absent")+" TPHand="+tp.map(p->p.frame()+":"+p.gameTime()).orElse("absent")+" FPBody="+(bodyFP==null?"absent":bodyFP.frame()+":"+bodyFP.vertices().size())+" TPBody="+(bodyTP==null?"absent":bodyTP.frame()+":"+bodyTP.vertices().size()));
            // The cumulative allocator receipt is independent of whether a short
            // source Work survives until this particular rendered frame.
            ALLOCATED.addAll(live.batch.diagnosticAllocatedTags());
            for(var input:live.screens())SCREENS.add(String.format("%08X",input.source().sourceScreen()));
            for(var overlay:NativeHammerStrikePresentation.bodyOverlays(mc.player))if(overlay.cast()==live)BODY_ACTIVE.add(overlay.material());
            for(var phase:live.phases){PHASES.add(phase.sequence);if(mc.level.getGameTime()-start<=26&&NativeHammerStrikeSockets.hand(phase).isPresent())armSamples++;}
        }
        var motion=GuardianActionClient.motionFrame(mc.player,0);
        if(GuardianActionClient.actionInstance(mc.player)==cast&&GuardianActionClient.actionKind(mc.player)==178&&motion!=null){
            if(motion.definition().action()!=178||!motion.definition().clip().equals("native_245048_hammer_strike_a8f0"))fail("actual client action resolved a different source clip");actionSamples++;
        }
        for(var r:NativeSolarMcRenderer.particleReceipts())if(identity!=null&&r.cast().equals(identity)&&r.frameSerial()!=lastParticle){lastParticle=r.frameSerial();cpuBirths+=r.cpuBirths();if(r.rasterDraws()>0)rasterFrames++;CPU.addAll(r.cpuTags());RASTERS.addAll(r.rasterTags());}
        var frame=NativeSolarFrameReceipt.latest();if(frame!=null&&frame.serial()!=lastFrame){lastFrame=frame.serial();
            if(live!=null)for(var submitted:frame.submissions())if(submitted.stage().equals("Raster")&&submitted.commands()>0){
                if(submitted.domain().equals("screen_effects")){NativeHammerStrikeDiagnosticPoints.once(live,"first_screen_submission_"+submitted.material(),"receiptFrame="+frame.serial()+" receiptTick="+frame.gameTick());screenFrames++;SCREEN_DRAWN.add(submitted.material());}
                if(submitted.domain().startsWith("hammer_strike_surface_")){NativeHammerStrikeDiagnosticPoints.once(live,"first_body_submission_"+submitted.material(),"domain="+submitted.domain()+" receiptFrame="+frame.serial()+" receiptTick="+frame.gameTick());bodyFrames++;BODY_DRAWN.add(submitted.material());}
            }
            if(!CAPTURES.isEmpty()){
                long now=mc.level.getGameTime();String label=CAPTURES.removeFirst()+"_actual_tick_"+now+"_action_age_"+(start<0?-1:now-start)+"_receipt_tick_"+frame.gameTick()+"_frame_"+lastFrame;
                try{Files.createDirectories(output);try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(output.resolve(label+".png"));}journal("actual_frame_png:"+label);}catch(Exception error){throw new IllegalStateException(error);}
            }
        }
        if(done&&CAPTURES.isEmpty())mc.stop();
    }
    private static void next(long now){stopMovement();index++;scenario=CASES[index];output=null;identity=null;begin=now;ready=sprintReady=request=cast=start=death=abort=quiet=lastParticle=-1;
        configured=sprinting=stoppedInput=respawned=viewRequested=returned=checkSent=checkAck=complete=false;armSamples=actionSamples=cpuBirths=rasterFrames=screenFrames=bodyFrames=0;
        CAPTURED.clear();CAPTURES.clear();ALLOCATED.clear();CPU.clear();RASTERS.clear();SCREENS.clear();BODY_ACTIVE.clear();BODY_DRAWN.clear();SCREEN_DRAWN.clear();PHASES.clear();}
    private static void journal(String event){if(output==null)return;var mc=Minecraft.getInstance();var row=new JsonObject();long now=mc.level.getGameTime();
        row.addProperty("event",event);row.addProperty("scenario",scenario);row.addProperty("inventory_hash",852252788L);row.addProperty("cast",cast);row.addProperty("actual_game_tick",now);row.addProperty("actual_action_age_ticks",start<0?-1:now-start);row.addProperty("actual_sprint_ready_server_tick",sprintReady);row.addProperty("actual_server_cancel_tick",abort);row.addProperty("actual_server_death_tick",death);
        row.addProperty("actual_client_action",GuardianActionClient.actionKind(mc.player));row.addProperty("actual_client_action_identity",GuardianActionClient.actionInstance(mc.player));row.addProperty("actual_action178_A8F0_samples",actionSamples);row.addProperty("actual_posed_hand_samples",armSamples);
        row.addProperty("actual_camera_type",mc.options.getCameraType().name());row.addProperty("actual_camera_position",mc.gameRenderer.getMainCamera().getPosition().toString());row.addProperty("actual_camera_yaw",mc.gameRenderer.getMainCamera().getYRot());row.addProperty("actual_camera_pitch",mc.gameRenderer.getMainCamera().getXRot());row.addProperty("actual_MC_player_position",mc.player.position().toString());
        row.addProperty("cpu_births",cpuBirths);row.addProperty("raster_frames",rasterFrames);row.addProperty("screen_raster_frames",screenFrames);row.addProperty("body_surface_raster_frames",bodyFrames);
        var gson=new Gson();row.add("actual_allocated_original_particles",gson.toJsonTree(ALLOCATED));row.add("actual_cpu_particles",gson.toJsonTree(CPU));row.add("actual_raster_materials",gson.toJsonTree(RASTERS));row.add("actual_allocated_Work23_screens",gson.toJsonTree(SCREENS));row.add("actual_screen_draw_materials",gson.toJsonTree(SCREEN_DRAWN));row.add("actual_Work5_body_active_materials",gson.toJsonTree(BODY_ACTIVE));row.add("actual_Work5_body_draw_materials",gson.toJsonTree(BODY_DRAWN));row.add("non_raster_environment_categories",gson.toJsonTree(NON_RASTER_ENVIRONMENT));
        var live=live();if(live!=null){row.addProperty("source_simulation_seconds",live.simulationTime);row.addProperty("source_origin_MC",live.accepted.position().toString());row.addProperty("actual_release_age_ticks",live.release==null?-1:now-live.release.serverTick());row.addProperty("actual_contact_age_ticks",live.contact==null?-1:now-live.contact.serverTick());row.addProperty("actual_dash_end_age_ticks",live.dashEnd==null?-1:now-live.dashEnd.serverTick());row.addProperty("actual_action_end_age_ticks",live.end==null?-1:now-live.end.serverTick());var phases=new JsonArray();for(var phase:live.phases){var p=new JsonObject();p.addProperty("sequence",String.format("%08X",phase.sequence));p.addProperty("source_age_seconds",live.simulationTime-phase.born);p.addProperty("stopped",phase.stopped);phases.add(p);}row.add("source_phases",phases);}
        row.add("actual_processing_timepoints",NativeHammerStrikeDiagnosticPoints.snapshot(cast));row.addProperty("source_retirement_reason",NativeHammerStrikePresentation.diagnosticRetirement(cast));row.addProperty("physical_sprint_dash_cone_and_health_origin","MC_adapter");row.addProperty("complete_native_damage_query_recovered",false);row.addProperty("unselected_second_action_required",false);row.addProperty("development_diagnostic",true);row.addProperty("visual_acceptance_passed",false);
        try{Files.createDirectories(output);Files.writeString(output.resolve("timeline.jsonl"),row+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception error){throw new IllegalStateException(error);}
    }
    private static void fail(String reason){stopMovement();journal("FAIL:"+reason);done=true;Minecraft.getInstance().stop();throw new IllegalStateException(reason);}
    private NativeHammerStrikeFullClientHarness(){}
}
